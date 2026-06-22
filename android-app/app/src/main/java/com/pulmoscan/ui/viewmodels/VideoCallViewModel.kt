package com.pulmoscan.ui.viewmodels

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.pulmoscan.data.VideoCallRepository
import com.pulmoscan.data.models.CallRecord
import com.pulmoscan.services.TwilioVideoService
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class VideoCallViewModel(
    private val twilioVideoService: TwilioVideoService,
    private val videoCallRepository: VideoCallRepository,
    private val auth: FirebaseAuth
) : ViewModel() {
    companion object {
        private const val TAG = "VideoCallViewModel"
    }

    private val _isCallActive = MutableStateFlow(false)
    val isCallActive: StateFlow<Boolean> = _isCallActive.asStateFlow()

    private val _isAudioEnabled = MutableStateFlow(true)
    val isAudioEnabled: StateFlow<Boolean> = _isAudioEnabled.asStateFlow()

    private val _isVideoEnabled = MutableStateFlow(true)
    val isVideoEnabled: StateFlow<Boolean> = _isVideoEnabled.asStateFlow()

    private val _callDuration = MutableStateFlow(0L)
    val callDuration: StateFlow<Long> = _callDuration.asStateFlow()

    private val _participantCount = MutableStateFlow(1)
    val participantCount: StateFlow<Int> = _participantCount.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private var currentCallRecord: CallRecord? = null
    private var callStartTime = 0L

    /**
     * Initializes and joins a video call
     */
    fun initializeCall(
        roomName: String,
        userName: String,
        accessToken: String,
        doctorId: String,
        patientId: String,
        initiatedBy: String
    ) {
        val currentUserId = auth.currentUser?.uid
        if (currentUserId == null) {
            _error.value = "User not authenticated"
            Log.e(TAG, "User not authenticated")
            return
        }

        viewModelScope.launch {
            try {
                _isLoading.value = true
                _error.value = null

                Log.d(TAG, "Initializing call: $roomName as $userName")

                // Initialize Twilio service
                val initResult = twilioVideoService.initialize(
                    twilioVideoService::class.java.protectionDomain.codeSource.location.path as android.content.Context,
                    accessToken
                )

                initResult.onFailure { error ->
                    throw error
                }

                // Join room
                val joinResult = twilioVideoService.joinRoom(roomName, userName, accessToken)
                joinResult.onSuccess {
                    _isCallActive.value = true
                    callStartTime = System.currentTimeMillis()

                    // Create call record
                    currentCallRecord = CallRecord(
                        doctorId = doctorId,
                        patientId = patientId,
                        roomName = roomName,
                        startTime = callStartTime,
                        status = "ongoing",
                        initiatedBy = initiatedBy
                    )

                    // Save call record
                    val saveResult = videoCallRepository.saveCallHistory(currentCallRecord!!)
                    saveResult.onSuccess { callId ->
                        currentCallRecord = currentCallRecord!!.copy(id = callId)
                        Log.d(TAG, "Call record saved: $callId")
                    }

                    // Start duration timer
                    startDurationTimer()

                    Log.d(TAG, "Call initialized successfully")
                }

                joinResult.onFailure { error ->
                    throw error
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error initializing call", e)
                _error.value = e.message ?: "Failed to initialize call"
                _isCallActive.value = false
            } finally {
                _isLoading.value = false
            }
        }
    }

    /**
     * Toggles audio on/off
     */
    fun toggleAudio() {
        viewModelScope.launch {
            try {
                val newState = !_isAudioEnabled.value
                val result = twilioVideoService.toggleAudio(newState)
                result.onFailure { error ->
                    _error.value = error.message ?: "Failed to toggle audio"
                    Log.e(TAG, "Error toggling audio", error)
                }
            } catch (e: Exception) {
                _error.value = e.message ?: "Failed to toggle audio"
                Log.e(TAG, "Error toggling audio", e)
            }
        }
    }

    /**
     * Toggles video on/off
     */
    fun toggleVideo() {
        viewModelScope.launch {
            try {
                val newState = !_isVideoEnabled.value
                val result = twilioVideoService.toggleVideo(newState)
                result.onFailure { error ->
                    _error.value = error.message ?: "Failed to toggle video"
                    Log.e(TAG, "Error toggling video", error)
                }
            } catch (e: Exception) {
                _error.value = e.message ?: "Failed to toggle video"
                Log.e(TAG, "Error toggling video", e)
            }
        }
    }

    /**
     * Switches between front and back camera
     */
    fun switchCamera() {
        viewModelScope.launch {
            try {
                val result = twilioVideoService.switchCamera()
                result.onFailure { error ->
                    _error.value = error.message ?: "Failed to switch camera"
                    Log.e(TAG, "Error switching camera", error)
                }
            } catch (e: Exception) {
                _error.value = e.message ?: "Failed to switch camera"
                Log.e(TAG, "Error switching camera", e)
            }
        }
    }

    /**
     * Ends the current call
     */
    fun endCall() {
        viewModelScope.launch {
            try {
                _isLoading.value = true

                val result = twilioVideoService.endCall()
                result.onSuccess {
                    _isCallActive.value = false
                    _callDuration.value = 0L

                    // Save call record with end time and duration
                    currentCallRecord?.let { callRecord ->
                        val duration = (System.currentTimeMillis() - callStartTime) / 1000
                        val saveResult = videoCallRepository.endCallAndSave(
                            callRecord.id,
                            duration
                        )
                        saveResult.onFailure { error ->
                            Log.e(TAG, "Error saving call end", error)
                        }
                    }

                    Log.d(TAG, "Call ended")
                }

                result.onFailure { error ->
                    _error.value = error.message ?: "Failed to end call"
                    Log.e(TAG, "Error ending call", error)
                }
            } finally {
                _isLoading.value = false
            }
        }
    }

    /**
     * Updates participant count
     */
    fun updateParticipantCount(count: Int) {
        _participantCount.value = count
    }

    /**
     * Starts the call duration timer
     */
    private fun startDurationTimer() {
        viewModelScope.launch {
            while (isActive && _isCallActive.value) {
                val elapsed = System.currentTimeMillis() - callStartTime
                _callDuration.value = elapsed / 1000 // Convert to seconds

                delay(1000) // Update every second
            }
        }
    }

    /**
     * Clears the error message
     */
    fun clearError() {
        _error.value = null
    }

    /**
     * Gets the current call record
     */
    fun getCurrentCallRecord(): CallRecord? {
        return currentCallRecord
    }

    /**
     * Formats call duration as HH:mm:ss
     */
    fun getFormattedDuration(): String {
        val seconds = _callDuration.value
        val hours = seconds / 3600
        val minutes = (seconds % 3600) / 60
        val secs = seconds % 60

        return when {
            hours > 0 -> String.format("%02d:%02d:%02d", hours, minutes, secs)
            minutes > 0 -> String.format("%02d:%02d", minutes, secs)
            else -> String.format("00:%02d", secs)
        }
    }
}
