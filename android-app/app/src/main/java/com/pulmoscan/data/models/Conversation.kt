package com.pulmoscan.data.models

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * Lightweight user summary embedded inside [Conversation.participants].
 */
data class UserInfo(
    val userId: String = "",
    val name: String = "",
    val avatarUrl: String = "",
    val isOnline: Boolean = false,
    val role: String = "" // "doctor" | "patient"
)

/**
 * Represents a conversation thread between exactly two users.
 *
 * Firestore path: conversations/{id}
 * Sub-collection:  conversations/{id}/messages/{messageId}
 *
 * @property id                  Deterministic ID: sorted(uid1, uid2).joinToString("_").
 * @property participantIds      Sorted list of the two participant UIDs (enables
 *                               array-contains Firestore queries).
 * @property lastMessage         Preview text of the most-recent message.
 * @property lastMessageTime     Epoch-ms of the last message (used for sorting).
 * @property lastMessageSenderId UID of who sent the last message.
 * @property unreadCounts        Per-user unread counter: { uid → count }.
 * @property participants        Lightweight user profiles keyed by UID.
 * @property status              "active" | "blocked".
 * @property blockedBy           UID of the user who initiated the block; null if not blocked.
 * @property typingUsers         Map of UID → true for users currently typing.
 */
data class Conversation(
    val id: String = "",
    val participantIds: List<String> = emptyList(),
    val lastMessage: String = "",
    val lastMessageTime: Long = 0L,
    val lastMessageSenderId: String = "",
    val unreadCounts: Map<String, Int> = emptyMap(),
    val participants: Map<String, UserInfo> = emptyMap(),
    val status: String = "active",
    val blockedBy: String? = null,
    val typingUsers: Map<String, Boolean> = emptyMap()
) {

    // ─── Participant helpers ──────────────────────────────────────────────────

    /** Returns the UID of the other participant relative to [currentUserId]. */
    fun getOtherParticipantId(currentUserId: String): String? =
        participantIds.firstOrNull { it != currentUserId }

    /** Returns the [UserInfo] of the other participant. */
    fun getOtherParticipant(currentUserId: String): UserInfo? =
        participants[getOtherParticipantId(currentUserId)]

    // ─── Unread / read state ─────────────────────────────────────────────────

    /** Returns the number of unread messages for [currentUserId]. */
    fun getUnreadCount(currentUserId: String): Int =
        unreadCounts[currentUserId] ?: 0

    /** True when [currentUserId] has at least one unread message. */
    fun hasUnreadMessages(currentUserId: String): Boolean =
        getUnreadCount(currentUserId) > 0

    // ─── Block helpers ────────────────────────────────────────────────────────

    val isBlocked: Boolean get() = status == "blocked"

    /** True when [currentUserId] is the one who initiated the block. */
    fun isBlockedByCurrentUser(currentUserId: String): Boolean =
        isBlocked && blockedBy == currentUserId

    // ─── Typing indicator ─────────────────────────────────────────────────────

    /** True when [otherUserId] is actively typing. */
    fun isOtherUserTyping(otherUserId: String): Boolean =
        typingUsers[otherUserId] == true

    // ─── Display helpers ──────────────────────────────────────────────────────

    /**
     * Returns a human-readable last-message timestamp:
     * - Same day  → "HH:mm"
     * - Same year → "MMM dd"
     * - Other     → "MMM dd, yyyy"
     */
    fun getFormattedLastMessageTime(): String = runCatching {
        val msgDate = Date(lastMessageTime)
        val now = Date()
        val msgCal = Calendar.getInstance().apply { time = msgDate }
        val nowCal = Calendar.getInstance().apply { time = now }

        val pattern = when {
            msgCal.get(Calendar.YEAR) == nowCal.get(Calendar.YEAR) &&
                    msgCal.get(Calendar.DAY_OF_YEAR) == nowCal.get(Calendar.DAY_OF_YEAR) ->
                "HH:mm"

            msgCal.get(Calendar.YEAR) == nowCal.get(Calendar.YEAR) ->
                "MMM dd"

            else -> "MMM dd, yyyy"
        }
        SimpleDateFormat(pattern, Locale.getDefault()).format(msgDate)
    }.getOrDefault("")

    // ─── Validation ───────────────────────────────────────────────────────────

    fun isValid(): Boolean =
        id.isNotBlank() &&
                participantIds.size == 2 &&
                participantIds.all { it.isNotBlank() }
}
