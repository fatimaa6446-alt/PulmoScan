package com.pulmoscan.services

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.tasks.await

data class CallSession(
    val sessionId: String = "",
    val callerId: String = "",
    val callerName: String = "",
    val recipientId: String = "",
    val recipientName: String = "",
    val startTime: Long = 0,
    val endTime: Long? = null,
    val duration: Long = 0,
    val status: String = "pending", // pending, active, completed, cancelled
    val roomToken: String = "",
    val participantToken: String = ""
)

data class VideoCallUIState(
    val isCallActive: Boolean = false,
    val isMicEnabled: Boolean = true,
    val isVideoEnabled: Boolean = true,
    val isLoading: Boolean = false,
    val error: String? = null,
    val currentSession: CallSession? = null,
    val callDuration: Long = 0,
    val participantCount: Int = 0
)

interface IVideoCallService {
    suspend fun initiateCall(recipientId: String): Boolean
    suspend fun acceptCall(sessionId: String): Boolean
    suspend fun rejectCall(sessionId: String): Boolean
    suspend fun endCall(sessionId: String): Boolean
    suspend fun generateAccessToken(sessionId: String, participantName: String): String?
    suspend fun getRoomName(sessionId: String): String?
    fun getCallState(): StateFlow<VideoCallUIState>
    suspend fun toggleMicrophone(enabled: Boolean)
    suspend fun toggleVideo(enabled: Boolean)
}

class TwilioVideoCallService(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance(),
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) : IVideoCallService {

    private val _callState = MutableStateFlow(VideoCallUIState())
    override fun getCallState(): StateFlow<VideoCallUIState> = _callState

    companion object {
        const val TWILIO_ACCOUNT_SID = "your_account_sid" // Replace with actual
        const val TWILIO_AUTH_TOKEN = "your_auth_token" // Replace with actual
        const val TWILIO_API_KEY = "your_api_key" // Replace with actual
        const val TWILIO_API_SECRET = "your_api_secret" // Replace with actual
    }

    override suspend fun initiateCall(recipientId: String): Boolean {
        return try {
            val currentUser = auth.currentUser ?: return false
            val sessionId = System.currentTimeMillis().toString()

            val callSession = CallSession(
                sessionId = sessionId,
                callerId = currentUser.uid,
                callerName = currentUser.displayName ?: "Doctor",
                recipientId = recipientId,
                status = "pending",
                startTime = System.currentTimeMillis()
            )

            // Save call session to Firestore
            firestore.collection("call_sessions").document(sessionId)
                .set(callSession).await()

            // Send notification to recipient
            sendCallNotification(recipientId, currentUser.displayName ?: "Doctor", sessionId)

            _callState.value = _callState.value.copy(
                currentSession = callSession,
                isLoading = true
            )

            true
        } catch (e: Exception) {
            _callState.value = _callState.value.copy(
                error = e.message ?: "Failed to initiate call"
            )
            false
        }
    }

    override suspend fun acceptCall(sessionId: String): Boolean {
        return try {
            val currentUser = auth.currentUser ?: return false

            firestore.collection("call_sessions").document(sessionId).update(
                mapOf(
                    "status" to "active",
                    "recipientName" to (currentUser.displayName ?: "Patient")
                )
            ).await()

            // Generate tokens for both participants
            val roomName = "room_$sessionId"
            val participantToken = generateAccessToken(sessionId, currentUser.displayName ?: "Patient")

            if (participantToken != null) {
                // Update Firestore with token
                firestore.collection("call_sessions").document(sessionId).update(
                    mapOf(
                        "participantToken" to participantToken,
                        "roomToken" to participantToken
                    )
                ).await()

                _callState.value = _callState.value.copy(
                    isCallActive = true,
                    isLoading = false
                )

                true
            } else {
                false
            }
        } catch (e: Exception) {
            _callState.value = _callState.value.copy(
                error = e.message ?: "Failed to accept call"
            )
            false
        }
    }

    override suspend fun rejectCall(sessionId: String): Boolean {
        return try {
            firestore.collection("call_sessions").document(sessionId).update(
                mapOf(
                    "status" to "cancelled",
                    "endTime" to System.currentTimeMillis()
                )
            ).await()

            _callState.value = _callState.value.copy(
                isCallActive = false,
                currentSession = null
            )

            true
        } catch (e: Exception) {
            _callState.value = _callState.value.copy(
                error = e.message ?: "Failed to reject call"
            )
            false
        }
    }

    override suspend fun endCall(sessionId: String): Boolean {
        return try {
            val currentTime = System.currentTimeMillis()
            val startTime = _callState.value.currentSession?.startTime ?: currentTime
            val duration = (currentTime - startTime) / 1000

            firestore.collection("call_sessions").document(sessionId).update(
                mapOf(
                    "status" to "completed",
                    "endTime" to currentTime,
                    "duration" to duration
                )
            ).await()

            // Log call record
            logCallRecord(sessionId, duration)

            _callState.value = _callState.value.copy(
                isCallActive = false,
                callDuration = 0,
                currentSession = null
            )

            true
        } catch (e: Exception) {
            _callState.value = _callState.value.copy(
                error = e.message ?: "Failed to end call"
            )
            false
        }
    }

    override suspend fun generateAccessToken(sessionId: String, participantName: String): String? {
        return try {
            // In production, call your backend to generate Twilio token
            // Backend should use Twilio SDK to generate access token
            val roomName = "room_$sessionId"
            val token = generateTwilioToken(roomName, participantName)
            token
        } catch (e: Exception) {
            null
        }
    }

    override suspend fun getRoomName(sessionId: String): String? {
        return try {
            firestore.collection("call_sessions").document(sessionId).get().await()
                .let { doc ->
                    if (doc.exists()) {
                        "room_$sessionId"
                    } else {
                        null
                    }
                }
        } catch (e: Exception) {
            null
        }
    }

    override suspend fun toggleMicrophone(enabled: Boolean) {
        _callState.value = _callState.value.copy(isMicEnabled = enabled)
    }

    override suspend fun toggleVideo(enabled: Boolean) {
        _callState.value = _callState.value.copy(isVideoEnabled = enabled)
    }

    private fun generateTwilioToken(roomName: String, participantName: String): String {
        // This should be called from your backend
        // For now, return a placeholder
        return "twilio_token_${System.currentTimeMillis()}"
    }

    private suspend fun sendCallNotification(recipientId: String, callerName: String, sessionId: String) {
        try {
            firestore.collection("notifications").add(
                mapOf(
                    "userId" to recipientId,
                    "type" to "incoming_call",
                    "callerName" to callerName,
                    "sessionId" to sessionId,
                    "timestamp" to System.currentTimeMillis(),
                    "read" to false
                )
            ).await()
        } catch (e: Exception) {
            // Log error
        }
    }

    private suspend fun logCallRecord(sessionId: String, durationSeconds: Long) {
        try {
            val currentUser = auth.currentUser ?: return
            firestore.collection("call_records").add(
                mapOf(
                    "userId" to currentUser.uid,
                    "sessionId" to sessionId,
                    "durationSeconds" to durationSeconds,
                    "timestamp" to System.currentTimeMillis()
                )
            ).await()
        } catch (e: Exception) {
            // Log error
        }
    }
}

// WebRTC Alternative (simpler implementation)
class WebRTCVideoCallService(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance(),
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) : IVideoCallService {

    private val _callState = MutableStateFlow(VideoCallUIState())
    override fun getCallState(): StateFlow<VideoCallUIState> = _callState

    override suspend fun initiateCall(recipientId: String): Boolean {
        return try {
            val currentUser = auth.currentUser ?: return false
            val sessionId = System.currentTimeMillis().toString()

            val callSession = CallSession(
                sessionId = sessionId,
                callerId = currentUser.uid,
                callerName = currentUser.displayName ?: "Doctor",
                recipientId = recipientId,
                status = "pending",
                startTime = System.currentTimeMillis()
            )

            firestore.collection("call_sessions").document(sessionId)
                .set(callSession).await()

            _callState.value = _callState.value.copy(
                currentSession = callSession,
                isLoading = true
            )

            true
        } catch (e: Exception) {
            false
        }
    }

    override suspend fun acceptCall(sessionId: String): Boolean {
        return try {
            firestore.collection("call_sessions").document(sessionId).update(
                "status" to "active"
            ).await()

            _callState.value = _callState.value.copy(
                isCallActive = true,
                isLoading = false
            )

            true
        } catch (e: Exception) {
            false
        }
    }

    override suspend fun rejectCall(sessionId: String): Boolean {
        return try {
            firestore.collection("call_sessions").document(sessionId).update(
                mapOf(
                    "status" to "cancelled",
                    "endTime" to System.currentTimeMillis()
                )
            ).await()

            _callState.value = _callState.value.copy(isCallActive = false)
            true
        } catch (e: Exception) {
            false
        }
    }

    override suspend fun endCall(sessionId: String): Boolean {
        return try {
            firestore.collection("call_sessions").document(sessionId).update(
                mapOf(
                    "status" to "completed",
                    "endTime" to System.currentTimeMillis()
                )
            ).await()

            _callState.value = _callState.value.copy(isCallActive = false)
            true
        } catch (e: Exception) {
            false
        }
    }

    override suspend fun generateAccessToken(sessionId: String, participantName: String): String? {
        return "webrtc_token_${System.currentTimeMillis()}"
    }

    override suspend fun getRoomName(sessionId: String): String? {
        return "room_$sessionId"
    }

    override suspend fun toggleMicrophone(enabled: Boolean) {
        _callState.value = _callState.value.copy(isMicEnabled = enabled)
    }

    override suspend fun toggleVideo(enabled: Boolean) {
        _callState.value = _callState.value.copy(isVideoEnabled = enabled)
    }
}
