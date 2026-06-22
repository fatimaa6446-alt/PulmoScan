package com.pulmoscan.data

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.pulmoscan.data.models.Conversation
import com.pulmoscan.data.models.Message
import com.pulmoscan.data.models.UserInfo
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

/**
 * Repository responsible for all chat messaging operations backed by Firestore.
 *
 * Firestore collection layout:
 *   conversations/{conversationId}                   – Conversation metadata
 *   conversations/{conversationId}/messages/{msgId}  – Individual messages
 *
 * Conversation IDs are deterministic: the two participant UIDs are sorted and
 * joined with "_", so the same pair always resolves to the same document.
 */
class ChatRepository(
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth
) {

    // ─── Constants ────────────────────────────────────────────────────────────

    companion object {
        private const val TAG = "ChatRepository"
        const val CONVERSATIONS_COLLECTION = "conversations"
        const val MESSAGES_COLLECTION = "messages"
        private const val USERS_COLLECTION = "users"

        /** Sentinel value stored in conversation when a user blocks the other. */
        private const val STATUS_BLOCKED = "blocked"
    }

    // ─── Write operations ─────────────────────────────────────────────────────

    /**
     * Persists [message] to Firestore and updates the parent conversation's
     * last-message metadata atomically.
     *
     * @return Result containing the Firestore document ID of the new message.
     */
    suspend fun sendMessage(message: Message): Result<String> = runCatching {
        require(message.senderId.isNotBlank()) { "senderId must not be blank" }
        require(message.receiverId.isNotBlank()) { "receiverId must not be blank" }
        require(message.content.isNotBlank() || message.messageType != "text") {
            "text messages must have non-blank content"
        }

        val conversationId = generateConversationId(message.senderId, message.receiverId)
        val messagesRef = firestore
            .collection(CONVERSATIONS_COLLECTION)
            .document(conversationId)
            .collection(MESSAGES_COLLECTION)

        val messageId = messagesRef.document().id
        val persisted = message.copy(
            id = messageId,
            timestamp = System.currentTimeMillis()
        )

        // Use a batch so both writes succeed or fail together.
        firestore.runBatch { batch ->
            batch.set(messagesRef.document(messageId), persisted)
            batch.update(
                firestore.collection(CONVERSATIONS_COLLECTION).document(conversationId),
                mapOf(
                    "lastMessage" to persisted.content,
                    "lastMessageTime" to persisted.timestamp,
                    "lastMessageSenderId" to persisted.senderId,
                    // Increment unread count for the receiver.
                    "unreadCounts.${persisted.receiverId}" to FieldValue.increment(1)
                )
            )
        }.await()

        Log.d(TAG, "sendMessage: persisted $messageId in conversation $conversationId")
        messageId
    }.also { result ->
        if (result.isFailure) Log.e(TAG, "sendMessage: failed", result.exceptionOrNull())
    }

    /**
     * Marks the given message as read and resets the unread counter for the
     * current user in the parent conversation.
     *
     * @param messageId    Firestore document ID of the message.
     * @param conversationId The conversation this message belongs to.
     */
    suspend fun markAsRead(messageId: String, conversationId: String): Result<Unit> = runCatching {
        require(messageId.isNotBlank()) { "messageId must not be blank" }
        require(conversationId.isNotBlank()) { "conversationId must not be blank" }

        val currentUserId = requireCurrentUserId()

        firestore.runBatch { batch ->
            batch.update(
                firestore.collection(CONVERSATIONS_COLLECTION)
                    .document(conversationId)
                    .collection(MESSAGES_COLLECTION)
                    .document(messageId),
                "isRead", true
            )
            // Reset this user's unread counter.
            batch.update(
                firestore.collection(CONVERSATIONS_COLLECTION).document(conversationId),
                "unreadCounts.$currentUserId", 0
            )
        }.await()

        Log.d(TAG, "markAsRead: $messageId in $conversationId")
    }.also { result ->
        if (result.isFailure) Log.e(TAG, "markAsRead: failed", result.exceptionOrNull())
    }

    /**
     * Overload that looks up [conversationId] from the message pair, for
     * backwards compatibility with call sites that only have user IDs.
     */
    suspend fun markAsRead(messageId: String): Result<Unit> {
        val uid = auth.currentUser?.uid
            ?: return Result.failure(IllegalStateException("User not authenticated"))
        // Scan conversations this user is part of to find the right one.
        return runCatching {
            val conversations = firestore.collection(CONVERSATIONS_COLLECTION)
                .whereArrayContains("participantIds", uid)
                .get()
                .await()

            for (conv in conversations.documents) {
                val msg = conv.reference
                    .collection(MESSAGES_COLLECTION)
                    .document(messageId)
                    .get()
                    .await()
                if (msg.exists()) {
                    markAsRead(messageId, conv.id).getOrThrow()
                    return@runCatching
                }
            }
            throw IllegalArgumentException("Message $messageId not found in any conversation")
        }.also { if (it.isFailure) Log.e(TAG, "markAsRead(id-only): failed", it.exceptionOrNull()) }
    }

    /**
     * Soft-deletes a message by replacing its content with a tombstone.
     * Only the original sender may delete their own messages.
     */
    suspend fun deleteMessage(messageId: String, conversationId: String): Result<Unit> = runCatching {
        require(messageId.isNotBlank()) { "messageId must not be blank" }
        require(conversationId.isNotBlank()) { "conversationId must not be blank" }

        val currentUserId = requireCurrentUserId()
        val msgRef = firestore.collection(CONVERSATIONS_COLLECTION)
            .document(conversationId)
            .collection(MESSAGES_COLLECTION)
            .document(messageId)

        val snapshot = msgRef.get().await()
        check(snapshot.exists()) { "Message $messageId not found" }

        val senderId = snapshot.getString("senderId")
        check(senderId == currentUserId) { "Cannot delete another user's message" }

        msgRef.update(
            mapOf(
                "content" to "",
                "isDeleted" to true,
                "deletedAt" to System.currentTimeMillis()
            )
        ).await()

        Log.d(TAG, "deleteMessage: soft-deleted $messageId")
    }.also { if (it.isFailure) Log.e(TAG, "deleteMessage: failed", it.exceptionOrNull()) }

    /**
     * Legacy overload: searches all conversations the current user is in.
     */
    suspend fun deleteMessage(messageId: String): Result<Unit> {
        val uid = auth.currentUser?.uid
            ?: return Result.failure(IllegalStateException("User not authenticated"))
        return runCatching {
            val conversations = firestore.collection(CONVERSATIONS_COLLECTION)
                .whereArrayContains("participantIds", uid)
                .get()
                .await()

            for (conv in conversations.documents) {
                val msg = conv.reference
                    .collection(MESSAGES_COLLECTION)
                    .document(messageId)
                    .get()
                    .await()
                if (msg.exists()) {
                    deleteMessage(messageId, conv.id).getOrThrow()
                    return@runCatching
                }
            }
            throw IllegalArgumentException("Message $messageId not found")
        }.also { if (it.isFailure) Log.e(TAG, "deleteMessage(id-only): failed", it.exceptionOrNull()) }
    }

    /**
     * Blocks [blockedId] from sending messages in the shared conversation.
     * The block is stored on the conversation document so both participants
     * can observe it via their real-time listeners.
     */
    suspend fun blockUser(blockerId: String, blockedId: String): Result<Unit> = runCatching {
        require(blockerId.isNotBlank()) { "blockerId must not be blank" }
        require(blockedId.isNotBlank()) { "blockedId must not be blank" }
        require(blockerId != blockedId) { "Cannot block yourself" }

        val conversationId = generateConversationId(blockerId, blockedId)
        firestore.collection(CONVERSATIONS_COLLECTION)
            .document(conversationId)
            .update(
                mapOf(
                    "status" to STATUS_BLOCKED,
                    "blockedBy" to blockerId,
                    "blockedAt" to System.currentTimeMillis()
                )
            )
            .await()

        Log.d(TAG, "blockUser: $blockedId blocked by $blockerId")
    }.also { if (it.isFailure) Log.e(TAG, "blockUser: failed", it.exceptionOrNull()) }

    /**
     * Removes a block placed by [blockerId] on [blockedId].
     */
    suspend fun unblockUser(blockerId: String, blockedId: String): Result<Unit> = runCatching {
        val conversationId = generateConversationId(blockerId, blockedId)
        firestore.collection(CONVERSATIONS_COLLECTION)
            .document(conversationId)
            .update(
                mapOf(
                    "status" to "active",
                    "blockedBy" to null,
                    "blockedAt" to null
                )
            )
            .await()

        Log.d(TAG, "unblockUser: $blockedId unblocked by $blockerId")
    }.also { if (it.isFailure) Log.e(TAG, "unblockUser: failed", it.exceptionOrNull()) }

    /**
     * Creates or merges a conversation document for the two participants.
     * Safe to call multiple times — Firestore merge semantics prevent duplicates.
     *
     * @return the stable conversation ID.
     */
    suspend fun initializeConversation(
        userId1: String,
        userId2: String,
        userInfo1: UserInfo,
        userInfo2: UserInfo
    ): Result<String> = runCatching {
        require(userId1.isNotBlank() && userId2.isNotBlank()) { "User IDs must not be blank" }
        require(userId1 != userId2) { "Cannot create a conversation with yourself" }

        val conversationId = generateConversationId(userId1, userId2)
        val data = mapOf(
            "id" to conversationId,
            "participantIds" to listOf(userId1, userId2).sorted(),
            "participants" to mapOf(
                userId1 to userInfo1,
                userId2 to userInfo2
            ),
            "lastMessage" to "",
            "lastMessageTime" to System.currentTimeMillis(),
            "status" to "active",
            "unreadCounts" to mapOf(userId1 to 0, userId2 to 0),
            "createdAt" to FieldValue.serverTimestamp()
        )

        firestore.collection(CONVERSATIONS_COLLECTION)
            .document(conversationId)
            .set(data, com.google.firebase.firestore.SetOptions.merge())
            .await()

        Log.d(TAG, "initializeConversation: $conversationId")
        conversationId
    }.also { if (it.isFailure) Log.e(TAG, "initializeConversation: failed", it.exceptionOrNull()) }

    /**
     * Publishes or removes a typing indicator for [userId] in the conversation
     * between [userId] and [otherUserId].
     */
    suspend fun setTypingIndicator(
        userId: String,
        otherUserId: String,
        isTyping: Boolean
    ): Result<Unit> = runCatching {
        val conversationId = generateConversationId(userId, otherUserId)
        val update = if (isTyping) {
            mapOf("typingUsers.$userId" to true)
        } else {
            mapOf("typingUsers.$userId" to FieldValue.delete())
        }
        firestore.collection(CONVERSATIONS_COLLECTION)
            .document(conversationId)
            .update(update)
            .await()
    }.also { if (it.isFailure) Log.e(TAG, "setTypingIndicator: failed", it.exceptionOrNull()) }

    // ─── Real-time listeners (Flow) ───────────────────────────────────────────

    /**
     * Returns a [Flow] that emits the full message list for the conversation
     * between [userId1] and [userId2] in ascending timestamp order.
     * The flow stays active and emits on every remote change.
     */
    fun getConversation(userId1: String, userId2: String): Flow<List<Message>> = callbackFlow {
        require(userId1.isNotBlank() && userId2.isNotBlank()) { "User IDs must not be blank" }

        val conversationId = generateConversationId(userId1, userId2)
        val query = firestore
            .collection(CONVERSATIONS_COLLECTION)
            .document(conversationId)
            .collection(MESSAGES_COLLECTION)
            .orderBy("timestamp", Query.Direction.ASCENDING)

        val registration = query.addSnapshotListener { snapshot, error ->
            if (error != null) {
                Log.e(TAG, "getConversation: listener error", error)
                close(error)
                return@addSnapshotListener
            }

            val messages = snapshot?.documents?.mapNotNull { doc ->
                runCatching { doc.toObject(Message::class.java) }
                    .onFailure { Log.e(TAG, "getConversation: deserialise error for ${doc.id}", it) }
                    .getOrNull()
            } ?: emptyList()

            trySend(messages)
        }

        awaitClose { registration.remove() }
    }

    /**
     * Returns a [Flow] that emits all conversations for [userId], ordered by
     * last-message time descending (most-recent first).
     */
    fun getUserConversations(userId: String): Flow<List<Conversation>> = callbackFlow {
        require(userId.isNotBlank()) { "userId must not be blank" }

        val query = firestore
            .collection(CONVERSATIONS_COLLECTION)
            .whereArrayContains("participantIds", userId)
            .orderBy("lastMessageTime", Query.Direction.DESCENDING)

        val registration = query.addSnapshotListener { snapshot, error ->
            if (error != null) {
                Log.e(TAG, "getUserConversations: listener error", error)
                close(error)
                return@addSnapshotListener
            }

            val conversations = snapshot?.documents?.mapNotNull { doc ->
                runCatching {
                    doc.toObject(Conversation::class.java)?.copy(id = doc.id)
                }.onFailure { Log.e(TAG, "getUserConversations: deserialise error for ${doc.id}", it) }
                    .getOrNull()
            } ?: emptyList()

            trySend(conversations)
        }

        awaitClose { registration.remove() }
    }

    /**
     * Returns a [Flow] that emits the typing state map for the conversation
     * between [userId] and [otherUserId].
     * Map keys are user IDs; value is always `true` when present.
     */
    fun getTypingIndicators(userId: String, otherUserId: String): Flow<Map<String, Boolean>> =
        callbackFlow {
            val conversationId = generateConversationId(userId, otherUserId)
            val docRef = firestore.collection(CONVERSATIONS_COLLECTION).document(conversationId)

            val registration = docRef.addSnapshotListener { snapshot, error ->
                if (error != null) { close(error); return@addSnapshotListener }
                @Suppress("UNCHECKED_CAST")
                val typingMap = snapshot?.get("typingUsers") as? Map<String, Boolean> ?: emptyMap()
                trySend(typingMap)
            }

            awaitClose { registration.remove() }
        }

    // ─── Helpers ──────────────────────────────────────────────────────────────

    /**
     * Builds a stable, order-independent conversation ID from two user IDs.
     */
    fun generateConversationId(userId1: String, userId2: String): String =
        listOf(userId1, userId2).sorted().joinToString("_")

    private fun requireCurrentUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be authenticated to perform this operation")
}
