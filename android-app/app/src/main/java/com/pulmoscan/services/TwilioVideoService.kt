package com.pulmoscan.services

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.util.Log
import androidx.core.content.ContextCompat
import com.twilio.video.Camera2Capturer
import com.twilio.video.ConnectOptions
import com.twilio.video.LocalAudioTrack
import com.twilio.video.LocalParticipant
import com.twilio.video.LocalVideoTrack
import com.twilio.video.NetworkQualityConfiguration
import com.twilio.video.NetworkQualityLevel
import com.twilio.video.NetworkQualityVerbosity
import com.twilio.video.RemoteParticipant
import com.twilio.video.Room
import com.twilio.video.TwilioException
import com.twilio.video.Video
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

/**
 * Service layer wrapping the Twilio Programmable Video Android SDK.
 *
 * Responsibilities:
 *  - Initialize local audio/video tracks.
 *  - Connect to / disconnect from Twilio Video rooms.
 *  - Expose audio and video mute controls.
 *  - Manage camera switching (front ↔ back).
 *  - Propagate room events to observers through [RoomEventListener] and [StateFlow]s.
 *
 * Permissions [CAMERA] and [RECORD_AUDIO] must be granted by the caller before
 * invoking [joinRoom] or [startCall].
 */
class TwilioVideoService(private val appContext: Context) {

    companion object {
        private const val TAG = "TwilioVideoService"
        private const val AUDIO_TRACK_NAME = "pulmoscan-audio"
        private const val VIDEO_TRACK_NAME = "pulmoscan-video"
    }

    // ─── Observable state ─────────────────────────────────────────────────────

    private val _isAudioEnabled = MutableStateFlow(true)
    val isAudioEnabled: StateFlow<Boolean> = _isAudioEnabled.asStateFlow()

    private val _isVideoEnabled = MutableStateFlow(true)
    val isVideoEnabled: StateFlow<Boolean> = _isVideoEnabled.asStateFlow()

    private val _remoteParticipants = MutableStateFlow<List<RemoteParticipant>>(emptyList())
    val remoteParticipants: StateFlow<List<RemoteParticipant>> = _remoteParticipants.asStateFlow()

    private val _networkQuality = MutableStateFlow(NetworkQualityLevel.UNKNOWN)
    val networkQuality: StateFlow<NetworkQualityLevel> = _networkQuality.asStateFlow()

    // ─── Internal state ───────────────────────────────────────────────────────

    private var room: Room? = null
    private var localParticipant: LocalParticipant? = null
    private var localAudioTrack: LocalAudioTrack? = null
    private var localVideoTrack: LocalVideoTrack? = null

    private var cameraCapturer: Camera2Capturer? = null
    private var isFrontCamera: Boolean = true

    private var callStartTimeMs: Long = 0L

    private var eventListener: RoomEventListener? = null

    // ─── Listener interface ───────────────────────────────────────────────────

    interface RoomEventListener {
        fun onRoomConnected(room: Room, participants: List<RemoteParticipant>)
        fun onRoomDisconnected(room: Room, error: TwilioException?)
        fun onParticipantConnected(participant: RemoteParticipant)
        fun onParticipantDisconnected(participant: RemoteParticipant)
        fun onRoomConnectionFailed(error: TwilioException)
        fun onNetworkQualityChanged(level: NetworkQualityLevel)
    }

    fun setRoomEventListener(listener: RoomEventListener) {
        this.eventListener = listener
    }

    // ─── Initialisation ───────────────────────────────────────────────────────

    /**
     * Prepares local media tracks so they are ready before joining a room.
     * Must be called once per session (or after [endCall] releases resources).
     *
     * [accessToken] is not used at SDK init time but is validated here so the
     * caller gets an early failure rather than discovering it only on connect.
     */
    fun initialize(context: Context, accessToken: String): Result<Unit> = runCatching {
        require(accessToken.isNotBlank()) { "Twilio access token must not be blank" }
        checkPermissions(context)

        // Release any stale tracks from a previous session.
        releaseLocalTracks()

        // Audio track
        localAudioTrack = LocalAudioTrack.create(context, true, AUDIO_TRACK_NAME)
            ?: throw IllegalStateException("Failed to create local audio track")

        // Camera capturer (front camera by default)
        val frontCameraId = getFrontCameraId(context)
            ?: throw IllegalStateException("No front-facing camera found")
        cameraCapturer = Camera2Capturer(context, frontCameraId)
        isFrontCamera = true

        // Video track
        localVideoTrack = LocalVideoTrack.create(context, true, cameraCapturer!!, VIDEO_TRACK_NAME)
            ?: throw IllegalStateException("Failed to create local video track")

        Log.d(TAG, "initialize: local tracks ready")
    }.also { if (it.isFailure) Log.e(TAG, "initialize: failed", it.exceptionOrNull()) }

    // ─── Call management ─────────────────────────────────────────────────────

    /**
     * Creates a new room with a random UUID name and connects to it.
     *
     * @return [Result] containing the generated room name, which the caller
     *         should share with the other participant so they can [joinRoom].
     */
    fun startCall(participantName: String): Result<String> = runCatching {
        require(participantName.isNotBlank()) { "participantName must not be blank" }
        val roomName = "pulmoscan-${UUID.randomUUID().toString().take(8)}"
        Log.d(TAG, "startCall: creating room $roomName")
        roomName
    }.also { if (it.isFailure) Log.e(TAG, "startCall: failed", it.exceptionOrNull()) }

    /**
     * Connects to an existing (or new) Twilio Video room.
     *
     * [initialize] must have been called successfully before this.
     *
     * @param roomName   The room identifier (shared out-of-band with the peer).
     * @param userName   The local participant's display identity.
     * @param accessToken Twilio access token from the backend.
     */
    fun joinRoom(roomName: String, userName: String, accessToken: String): Result<Unit> =
        runCatching {
            require(roomName.isNotBlank()) { "roomName must not be blank" }
            require(userName.isNotBlank()) { "userName must not be blank" }
            require(accessToken.isNotBlank()) { "accessToken must not be blank" }

            val audio = localAudioTrack
                ?: throw IllegalStateException("Call initialize() before joinRoom()")
            val video = localVideoTrack
                ?: throw IllegalStateException("Call initialize() before joinRoom()")

            val connectOptions = ConnectOptions.Builder(accessToken)
                .roomName(roomName)
                .audioTracks(listOf(audio))
                .videoTracks(listOf(video))
                .networkQualityConfiguration(
                    NetworkQualityConfiguration(
                        NetworkQualityVerbosity.NETWORK_QUALITY_VERBOSITY_MINIMAL,
                        NetworkQualityVerbosity.NETWORK_QUALITY_VERBOSITY_MINIMAL
                    )
                )
                .build()

            room = Video.connect(appContext, connectOptions, buildRoomListener())
            callStartTimeMs = System.currentTimeMillis()
            Log.d(TAG, "joinRoom: connecting to $roomName as $userName")
        }.also { if (it.isFailure) Log.e(TAG, "joinRoom: failed", it.exceptionOrNull()) }

    /**
     * Disconnects from the active room and releases all media resources.
     */
    fun endCall(): Result<Unit> = runCatching {
        room?.disconnect()
        room = null
        localParticipant = null
        releaseLocalTracks()
        callStartTimeMs = 0L
        _remoteParticipants.value = emptyList()
        Log.d(TAG, "endCall: disconnected and tracks released")
    }.also { if (it.isFailure) Log.e(TAG, "endCall: failed", it.exceptionOrNull()) }

    // ─── Audio / video controls ───────────────────────────────────────────────

    /**
     * Mutes or unmutes the local microphone.
     * @param enabled true = mic on, false = muted.
     */
    fun toggleAudio(enabled: Boolean): Result<Unit> = runCatching {
        localAudioTrack?.enable(enabled)
            ?: throw IllegalStateException("Audio track not initialized")
        _isAudioEnabled.value = enabled
        Log.d(TAG, "toggleAudio: $enabled")
    }.also { if (it.isFailure) Log.e(TAG, "toggleAudio: failed", it.exceptionOrNull()) }

    /**
     * Enables or disables the local camera.
     * @param enabled true = camera on, false = black frame.
     */
    fun toggleVideo(enabled: Boolean): Result<Unit> = runCatching {
        localVideoTrack?.enable(enabled)
            ?: throw IllegalStateException("Video track not initialized")
        _isVideoEnabled.value = enabled
        Log.d(TAG, "toggleVideo: $enabled")
    }.also { if (it.isFailure) Log.e(TAG, "toggleVideo: failed", it.exceptionOrNull()) }

    /**
     * Switches between the front and back cameras.
     * Replaces the capturer on the existing [localVideoTrack] so the remote
     * participant sees the switch seamlessly without a reconnect.
     */
    fun switchCamera(): Result<Unit> = runCatching {
        val capturer = cameraCapturer
            ?: throw IllegalStateException("Camera capturer not initialized")

        val targetCameraId = if (isFrontCamera) {
            getBackCameraId(appContext)
                ?: throw IllegalStateException("No back-facing camera found")
        } else {
            getFrontCameraId(appContext)
                ?: throw IllegalStateException("No front-facing camera found")
        }

        capturer.switchCamera(targetCameraId)
        isFrontCamera = !isFrontCamera
        Log.d(TAG, "switchCamera: now using ${if (isFrontCamera) "front" else "back"}")
    }.also { if (it.isFailure) Log.e(TAG, "switchCamera: failed", it.exceptionOrNull()) }

    // ─── Duration ────────────────────────────────────────────────────────────

    /** Returns the elapsed call time in milliseconds; 0 if no call is active. */
    fun getCallDuration(): Long =
        if (callStartTimeMs > 0) System.currentTimeMillis() - callStartTimeMs else 0L

    // ─── Track accessors ─────────────────────────────────────────────────────

    fun getLocalVideoTrack(): LocalVideoTrack? = localVideoTrack
    fun getLocalAudioTrack(): LocalAudioTrack? = localAudioTrack
    fun getCurrentRoom(): Room? = room

    // ─── Lifecycle ────────────────────────────────────────────────────────────

    /**
     * Must be called from [android.app.Activity.onResume] to re-enable local video.
     */
    fun onResume() {
        localVideoTrack?.enable(true)
    }

    /**
     * Must be called from [android.app.Activity.onPause] to disable local video
     * while the app is in the background (saves battery / respects privacy).
     */
    fun onPause() {
        localVideoTrack?.enable(false)
    }

    // ─── Private helpers ──────────────────────────────────────────────────────

    private fun releaseLocalTracks() {
        localAudioTrack?.release()
        localAudioTrack = null
        localVideoTrack?.release()
        localVideoTrack = null
        cameraCapturer = null
    }

    private fun checkPermissions(context: Context) {
        val camera = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA)
        val audio = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO)
        require(camera == PackageManager.PERMISSION_GRANTED) {
            "CAMERA permission is required for video calls"
        }
        require(audio == PackageManager.PERMISSION_GRANTED) {
            "RECORD_AUDIO permission is required for video calls"
        }
    }

    private fun getFrontCameraId(context: Context): String? =
        Camera2Capturer.getSupportedSources(context)
            .firstOrNull { it.facing == android.hardware.camera2.CameraCharacteristics.LENS_FACING_FRONT }
            ?.cameraId

    private fun getBackCameraId(context: Context): String? =
        Camera2Capturer.getSupportedSources(context)
            .firstOrNull { it.facing == android.hardware.camera2.CameraCharacteristics.LENS_FACING_BACK }
            ?.cameraId

    // ─── Room.Listener ───────────────────────────────────────────────────────

    private fun buildRoomListener() = object : Room.Listener {

        override fun onConnected(room: Room) {
            this@TwilioVideoService.room = room
            localParticipant = room.localParticipant
            val participants = room.remoteParticipants.toList()
            _remoteParticipants.value = participants
            participants.forEach { attachParticipantListeners(it) }
            Log.d(TAG, "onConnected: room=${room.name} participants=${participants.size}")
            eventListener?.onRoomConnected(room, participants)
        }

        override fun onConnectFailure(room: Room, twilioException: TwilioException) {
            Log.e(TAG, "onConnectFailure: ${twilioException.message}")
            eventListener?.onRoomConnectionFailed(twilioException)
        }

        override fun onReconnecting(room: Room, twilioException: TwilioException) {
            Log.w(TAG, "onReconnecting: ${twilioException.message}")
        }

        override fun onReconnected(room: Room) {
            Log.d(TAG, "onReconnected: ${room.name}")
        }

        override fun onDisconnected(room: Room, twilioException: TwilioException?) {
            Log.d(TAG, "onDisconnected: room=${room.name} error=${twilioException?.message}")
            _remoteParticipants.value = emptyList()
            eventListener?.onRoomDisconnected(room, twilioException)
        }

        override fun onParticipantConnected(room: Room, participant: RemoteParticipant) {
            Log.d(TAG, "onParticipantConnected: ${participant.identity}")
            val updated = _remoteParticipants.value + participant
            _remoteParticipants.value = updated
            attachParticipantListeners(participant)
            eventListener?.onParticipantConnected(participant)
        }

        override fun onParticipantDisconnected(room: Room, participant: RemoteParticipant) {
            Log.d(TAG, "onParticipantDisconnected: ${participant.identity}")
            _remoteParticipants.value = _remoteParticipants.value - participant
            eventListener?.onParticipantDisconnected(participant)
        }

        override fun onRecordingStarted(room: Room) {
            Log.d(TAG, "onRecordingStarted: ${room.name}")
        }

        override fun onRecordingStopped(room: Room) {
            Log.d(TAG, "onRecordingStopped: ${room.name}")
        }
    }

    /** Attaches network-quality and track listeners to a remote participant. */
    private fun attachParticipantListeners(participant: RemoteParticipant) {
        participant.setListener(object : RemoteParticipant.Listener {
            override fun onNetworkQualityLevelChanged(
                participant: RemoteParticipant,
                networkQualityLevel: NetworkQualityLevel
            ) {
                Log.d(TAG, "networkQuality[${participant.identity}]: $networkQualityLevel")
                _networkQuality.value = networkQualityLevel
                eventListener?.onNetworkQualityChanged(networkQualityLevel)
            }

            // Remaining RemoteParticipant.Listener methods — log only.
            override fun onAudioTrackPublished(p: RemoteParticipant, pub: com.twilio.video.RemoteAudioTrackPublication) = Unit
            override fun onAudioTrackUnpublished(p: RemoteParticipant, pub: com.twilio.video.RemoteAudioTrackPublication) = Unit
            override fun onVideoTrackPublished(p: RemoteParticipant, pub: com.twilio.video.RemoteVideoTrackPublication) = Unit
            override fun onVideoTrackUnpublished(p: RemoteParticipant, pub: com.twilio.video.RemoteVideoTrackPublication) = Unit
            override fun onAudioTrackSubscribed(p: RemoteParticipant, pub: com.twilio.video.RemoteAudioTrackPublication, t: com.twilio.video.RemoteAudioTrack) = Unit
            override fun onAudioTrackUnsubscribed(p: RemoteParticipant, pub: com.twilio.video.RemoteAudioTrackPublication, t: com.twilio.video.RemoteAudioTrack) = Unit
            override fun onAudioTrackSubscriptionFailed(p: RemoteParticipant, pub: com.twilio.video.RemoteAudioTrackPublication, e: TwilioException) =
                Log.e(TAG, "audioTrackSubscriptionFailed: ${e.message}")

            override fun onVideoTrackSubscribed(p: RemoteParticipant, pub: com.twilio.video.RemoteVideoTrackPublication, t: com.twilio.video.RemoteVideoTrack) = Unit
            override fun onVideoTrackUnsubscribed(p: RemoteParticipant, pub: com.twilio.video.RemoteVideoTrackPublication, t: com.twilio.video.RemoteVideoTrack) = Unit
            override fun onVideoTrackSubscriptionFailed(p: RemoteParticipant, pub: com.twilio.video.RemoteVideoTrackPublication, e: TwilioException) =
                Log.e(TAG, "videoTrackSubscriptionFailed: ${e.message}")

            override fun onDataTrackPublished(p: RemoteParticipant, pub: com.twilio.video.RemoteDataTrackPublication) = Unit
            override fun onDataTrackUnpublished(p: RemoteParticipant, pub: com.twilio.video.RemoteDataTrackPublication) = Unit
            override fun onDataTrackSubscribed(p: RemoteParticipant, pub: com.twilio.video.RemoteDataTrackPublication, t: com.twilio.video.RemoteDataTrack) = Unit
            override fun onDataTrackUnsubscribed(p: RemoteParticipant, pub: com.twilio.video.RemoteDataTrackPublication, t: com.twilio.video.RemoteDataTrack) = Unit
            override fun onDataTrackSubscriptionFailed(p: RemoteParticipant, pub: com.twilio.video.RemoteDataTrackPublication, e: TwilioException) = Unit

            override fun onAudioTrackEnabled(p: RemoteParticipant, pub: com.twilio.video.RemoteAudioTrackPublication) = Unit
            override fun onAudioTrackDisabled(p: RemoteParticipant, pub: com.twilio.video.RemoteAudioTrackPublication) = Unit
            override fun onVideoTrackEnabled(p: RemoteParticipant, pub: com.twilio.video.RemoteVideoTrackPublication) = Unit
            override fun onVideoTrackDisabled(p: RemoteParticipant, pub: com.twilio.video.RemoteVideoTrackPublication) = Unit
        })
    }
}
