package com.pulmoscan.data.models

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * Represents a single chat message exchanged between two users.
 *
 * All fields have no-arg defaults so Firestore's [toObject] can deserialise
 * documents without reflection errors.
 *
 * @property id          Firestore document ID (empty on a new, unsaved message).
 * @property senderId    UID of the user who sent the message.
 * @property receiverId  UID of the intended recipient.
 * @property content     Message body. Empty when [messageType] is "image" or "file".
 * @property timestamp   Unix epoch in milliseconds. Set server-side before persistence.
 * @property isRead      Whether the recipient has opened/read the message.
 * @property isDeleted   Soft-delete flag; content is cleared when true.
 * @property messageType One of "text", "image", "file".
 * @property imageUrl    Signed download URL for image messages; null otherwise.
 * @property fileUrl     Signed download URL for file messages; null otherwise.
 * @property fileName    Original filename for file messages; null otherwise.
 */
data class Message(
    val id: String = "",
    val senderId: String = "",
    val receiverId: String = "",
    val content: String = "",
    val timestamp: Long = 0L,
    val isRead: Boolean = false,
    val isDeleted: Boolean = false,
    val messageType: String = MessageType.TEXT,
    val imageUrl: String? = null,
    val fileUrl: String? = null,
    val fileName: String? = null
) {

    object MessageType {
        const val TEXT = "text"
        const val IMAGE = "image"
        const val FILE = "file"
    }

    // ─── Display helpers ──────────────────────────────────────────────────────

    /**
     * Returns a human-readable timestamp:
     * - Same day  → "HH:mm"
     * - Same year → "MMM dd, HH:mm"
     * - Other     → "MMM dd, yyyy HH:mm"
     */
    fun getFormattedTime(): String = runCatching {
        val msgDate = Date(timestamp)
        val now = Date()
        val msgCal = Calendar.getInstance().apply { time = msgDate }
        val nowCal = Calendar.getInstance().apply { time = now }

        val pattern = when {
            msgCal.get(Calendar.YEAR) == nowCal.get(Calendar.YEAR) &&
                    msgCal.get(Calendar.DAY_OF_YEAR) == nowCal.get(Calendar.DAY_OF_YEAR) ->
                "HH:mm"

            msgCal.get(Calendar.YEAR) == nowCal.get(Calendar.YEAR) ->
                "MMM dd, HH:mm"

            else -> "MMM dd, yyyy HH:mm"
        }
        SimpleDateFormat(pattern, Locale.getDefault()).format(msgDate)
    }.getOrDefault("")

    /**
     * Returns true when [currentUserId] is the sender of this message.
     */
    fun isFromCurrentUser(currentUserId: String): Boolean = senderId == currentUserId

    /**
     * Returns the UID of the other participant from the perspective of [currentUserId].
     */
    fun getOtherParticipantId(currentUserId: String): String =
        if (isFromCurrentUser(currentUserId)) receiverId else senderId

    /**
     * Returns the text to display in conversation-list previews.
     * Deleted messages show a placeholder; image/file messages show a caption.
     */
    fun getPreviewText(): String = when {
        isDeleted -> "This message was deleted"
        messageType == MessageType.IMAGE -> "📷 Photo"
        messageType == MessageType.FILE -> "📎 ${fileName ?: "File"}"
        else -> content
    }

    // ─── Validation ───────────────────────────────────────────────────────────

    /**
     * Returns true when the message is valid and ready to be persisted.
     * New messages (id = "") are considered valid because the ID is assigned
     * by the repository just before writing.
     */
    fun isValid(): Boolean =
        senderId.isNotBlank() &&
                receiverId.isNotBlank() &&
                senderId != receiverId &&
                messageType in setOf(MessageType.TEXT, MessageType.IMAGE, MessageType.FILE) &&
                when (messageType) {
                    MessageType.TEXT -> content.isNotBlank()
                    MessageType.IMAGE -> !imageUrl.isNullOrBlank()
                    MessageType.FILE -> !fileUrl.isNullOrBlank()
                    else -> false
                }
}
