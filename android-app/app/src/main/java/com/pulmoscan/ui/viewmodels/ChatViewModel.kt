package com.pulmoscan.ui.viewmodels

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.pulmoscan.data.ChatRepository
import com.pulmoscan.data.models.Conversation
import com.pulmoscan.data.models.Message
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.launch

/**
 * ViewModel for the chat screens.
 *
 * Exposes:
 *  - [messages]      – real-time stream of messages for the active conversation.
 *  - [conversations] – real-time stream of all conversations for the current user.
 *  - [isLoading]     – true while a send/delete/block operation is in progress.
 *  - [error]         – one-shot error message; clear with [clearError].
 *  - [currentMessage]– the text currently typed by the user (two-way bound to UI).
 *
 * Call [loadConversation] when the user opens a chat screen, then [sendMessage]
 * to dispatch the currently-typed text.
 */
class ChatViewModel(
    private val chatRepository: ChatRepository,
    private val auth: FirebaseAuth
) : ViewModel() {

    companion object {
        private const val TAG = "ChatViewModel"

        /** Debounce delay for clearing the typing indicator after the user stops typing. */
        private const val TYPING_DEBOUNCE_MS = 2_000L
    }

    // ─── State ────────────────────────────────────────────────────────────────

    /**
     * Real-time stream of [Message] objects for the active conversation.
     * Backed by a Firestore snapshot listener; stays empty until
     * [loadConversation] is called.
     */
    private val _messages = MutableStateFlow<Flow<List<Message>>>(emptyFlow())
    val messages: StateFlow<Flow<List<Message>>> = _messages.asStateFlow()

    /**
     * Real-time stream of all conversations for the current user.
     * Populated after [loadConversations] is called.
     */
    private val _conversations = MutableStateFlow<Flow<List<Conversation>>>(emptyFlow())
    val conversations: StateFlow<Flow<List<Conversation>>> = _conversations.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    /** The text currently being composed by the user. */
    private val _currentMessage = MutableStateFlow("")
    val currentMessage: StateFlow<String> = _currentMessage.asStateFlow()

    /** Real-time typing indicators emitted by the other participant. */
    private val _isOtherUserTyping = MutableStateFlow(false)
    val isOtherUserTyping: StateFlow<Boolean> = _isOtherUserTyping.asStateFlow()

    // ─── Internal state ───────────────────────────────────────────────────────

    /** UID of the user we are currently chatting with. */
    private var activePartnerId: String = ""

    /** Job used to debounce the "stop typing" indicator. */
    private var typingClearJob: Job? = null

    // ─── Public API ───────────────────────────────────────────────────────────

    /**
     * Begins listening to the conversation between the current user and
     * [otherUserId]. Also subscribes to the other user's typing indicator.
     */
    fun loadConversation(otherUserId: String) {
        val currentUserId = currentUid ?: run {
            _error.value = "User not authenticated"
            return
        }

        activePartnerId = otherUserId
        Log.d(TAG, "loadConversation: uid=$currentUserId partner=$otherUserId")

        _messages.value = chatRepository.getConversation(currentUserId, otherUserId)

        // Observe the other user's typing state.
        viewModelScope.launch {
            chatRepository.getTypingIndicators(currentUserId, otherUserId)
                .collect { typingMap ->
                    _isOtherUserTyping.value = typingMap.containsKey(otherUserId)
                }
        }
    }

    /**
     * Sends the text in [currentMessage] as a text message to [activePartnerId].
     * Clears the input field on success.
     */
    fun sendMessage(content: String = _currentMessage.value) {
        val trimmed = content.trim()
        if (trimmed.isBlank()) { _error.value = "Message cannot be empty"; return }

        val currentUserId = currentUid ?: run { _error.value = "User not authenticated"; return }
        if (activePartnerId.isBlank()) { _error.value = "No active conversation"; return }

        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            clearTypingIndicator(currentUserId)

            val message = Message(
                senderId = currentUserId,
                receiverId = activePartnerId,
                content = trimmed,
                messageType = Message.MessageType.TEXT
            )

            chatRepository.sendMessage(message)
                .onSuccess {
                    Log.d(TAG, "sendMessage: dispatched $it")
                    _currentMessage.value = ""
                }
                .onFailure {
                    Log.e(TAG, "sendMessage: failed", it)
                    _error.value = it.message ?: "Failed to send message"
                }

            _isLoading.value = false
        }
    }

    /**
     * Sends a message to an explicit [receiverId], useful when [loadConversation]
     * has not been called yet (e.g. from a notification action).
     */
    fun sendMessageTo(receiverId: String, content: String) {
        activePartnerId = receiverId
        sendMessage(content)
    }

    /**
     * Starts listening to all conversations for the current user.
     */
    fun loadConversations() {
        val currentUserId = currentUid ?: run { _error.value = "User not authenticated"; return }
        Log.d(TAG, "loadConversations: uid=$currentUserId")
        _conversations.value = chatRepository.getUserConversations(currentUserId)
    }

    /**
     * Marks [messageId] in the active conversation as read.
     */
    fun markAsRead(messageId: String) {
        viewModelScope.launch {
            val conversationId = chatRepository.generateConversationId(
                currentUid ?: return@launch,
                activePartnerId
            )
            chatRepository.markAsRead(messageId, conversationId)
                .onFailure {
                    Log.e(TAG, "markAsRead: failed", it)
                    _error.value = it.message ?: "Failed to mark message as read"
                }
        }
    }

    /**
     * Soft-deletes [messageId] (current user must be the sender).
     */
    fun deleteMessage(messageId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            chatRepository.deleteMessage(messageId)
                .onSuccess { Log.d(TAG, "deleteMessage: $messageId") }
                .onFailure {
                    Log.e(TAG, "deleteMessage: failed", it)
                    _error.value = it.message ?: "Failed to delete message"
                }
            _isLoading.value = false
        }
    }

    /**
     * Blocks [blockedUserId] in the shared conversation.
     */
    fun blockUser(blockedUserId: String) {
        val currentUserId = currentUid ?: run { _error.value = "User not authenticated"; return }
        viewModelScope.launch {
            _isLoading.value = true
            chatRepository.blockUser(currentUserId, blockedUserId)
                .onSuccess { Log.d(TAG, "blockUser: $blockedUserId") }
                .onFailure {
                    Log.e(TAG, "blockUser: failed", it)
                    _error.value = it.message ?: "Failed to block user"
                }
            _isLoading.value = false
        }
    }

    /**
     * Unblocks [blockedUserId].
     */
    fun unblockUser(blockedUserId: String) {
        val currentUserId = currentUid ?: run { _error.value = "User not authenticated"; return }
        viewModelScope.launch {
            _isLoading.value = true
            chatRepository.unblockUser(currentUserId, blockedUserId)
                .onSuccess { Log.d(TAG, "unblockUser: $blockedUserId") }
                .onFailure {
                    Log.e(TAG, "unblockUser: failed", it)
                    _error.value = it.message ?: "Failed to unblock user"
                }
            _isLoading.value = false
        }
    }

    /**
     * Called from the UI whenever the user changes the message input field.
     * Publishes a typing indicator and debounces its removal.
     */
    fun updateCurrentMessage(text: String) {
        _currentMessage.value = text
        val currentUserId = currentUid ?: return
        if (activePartnerId.isBlank()) return

        viewModelScope.launch {
            chatRepository.setTypingIndicator(currentUserId, activePartnerId, isTyping = true)
        }

        typingClearJob?.cancel()
        typingClearJob = viewModelScope.launch {
            delay(TYPING_DEBOUNCE_MS)
            clearTypingIndicator(currentUserId)
        }
    }

    /** Clears any error stored in [error]. */
    fun clearError() { _error.value = null }

    // ─── Helpers ──────────────────────────────────────────────────────────────

    private val currentUid: String?
        get() = auth.currentUser?.uid

    private suspend fun clearTypingIndicator(currentUserId: String) {
        if (activePartnerId.isNotBlank()) {
            chatRepository.setTypingIndicator(currentUserId, activePartnerId, isTyping = false)
        }
    }

    override fun onCleared() {
        super.onCleared()
        // Best-effort: remove the typing indicator when the screen is destroyed.
        val uid = currentUid ?: return
        viewModelScope.launch { clearTypingIndicator(uid) }
    }
}
