package com.pulmoscan.services

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.Task
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test
import org.junit.Assert.*
import org.mockito.kotlin.*
import kotlinx.coroutines.tasks.await

class VideoCallServiceTest {
    private lateinit var firestore: FirebaseFirestore
    private lateinit var auth: FirebaseAuth
    private lateinit var videoCallService: TwilioVideoCallService
    private lateinit var mockUser: FirebaseUser
    private lateinit var mockDocRef: DocumentReference
    private lateinit var mockCollRef: CollectionReference

    @Before
    fun setUp() {
        firestore = mock()
        auth = mock()
        videoCallService = TwilioVideoCallService(firestore, auth)

        mockUser = mock {
            on { uid }.thenReturn("doctor_123")
            on { displayName }.thenReturn("Dr. Smith")
        }
        mockDocRef = mock()
        mockCollRef = mock()

        whenever(auth.currentUser).thenReturn(mockUser)
        whenever(firestore.collection("call_sessions")).thenReturn(mockCollRef)
        whenever(mockCollRef.document(any())).thenReturn(mockDocRef)
    }

    @Test
    fun testInitiateCallSuccess() = runTest {
        // Mock successful write
        val mockTask = mock<Task<Void>> {
            on { await() }.thenReturn(null)
        }
        whenever(mockDocRef.set(any())).thenReturn(mockTask)

        // Execute
        val result = videoCallService.initiateCall("patient_123")

        // Verify
        assertTrue(result)
        verify(mockDocRef, times(1)).set(any())
    }

    @Test
    fun testInitiateCallWithoutUser() = runTest {
        // Mock no current user
        whenever(auth.currentUser).thenReturn(null)

        // Execute
        val result = videoCallService.initiateCall("patient_123")

        // Verify
        assertFalse(result)
    }

    @Test
    fun testAcceptCallSuccess() = runTest {
        val mockTask = mock<Task<Void>> {
            on { await() }.thenReturn(null)
        }
        whenever(mockDocRef.update(any<Map<String, Any>>())).thenReturn(mockTask)

        // Execute
        val result = videoCallService.acceptCall("session_123")

        // Verify
        verify(mockDocRef, times(1)).update(any<Map<String, Any>>())
    }

    @Test
    fun testRejectCallSuccess() = runTest {
        val mockTask = mock<Task<Void>> {
            on { await() }.thenReturn(null)
        }
        whenever(mockDocRef.update(any<Map<String, Any>>())).thenReturn(mockTask)

        // Execute
        val result = videoCallService.rejectCall("session_123")

        // Verify
        assertTrue(result)
    }

    @Test
    fun testEndCallSuccess() = runTest {
        val mockTask = mock<Task<Void>> {
            on { await() }.thenReturn(null)
        }
        whenever(mockDocRef.update(any<Map<String, Any>>())).thenReturn(mockTask)

        // Execute
        val result = videoCallService.endCall("session_123")

        // Verify
        assertTrue(result)
    }

    @Test
    fun testToggleMicrophone() = runTest {
        // Execute
        videoCallService.toggleMicrophone(false)

        // Verify state changed
        assertEquals(false, videoCallService.getCallState().value.isMicEnabled)

        videoCallService.toggleMicrophone(true)
        assertEquals(true, videoCallService.getCallState().value.isMicEnabled)
    }

    @Test
    fun testToggleVideo() = runTest {
        // Execute
        videoCallService.toggleVideo(false)

        // Verify state changed
        assertEquals(false, videoCallService.getCallState().value.isVideoEnabled)

        videoCallService.toggleVideo(true)
        assertEquals(true, videoCallService.getCallState().value.isVideoEnabled)
    }

    @Test
    fun testGetRoomName() = runTest {
        val mockTask = mock<Task<com.google.firebase.firestore.DocumentSnapshot>> {
            on { await() }.thenReturn(
                mock {
                    on { exists() }.thenReturn(true)
                }
            )
        }
        whenever(mockDocRef.get()).thenReturn(mockTask)

        // Execute
        val roomName = videoCallService.getRoomName("session_123")

        // Verify
        assertEquals("room_session_123", roomName)
    }

    @Test
    fun testGenerateAccessToken() = runTest {
        // Execute
        val token = videoCallService.generateAccessToken("session_123", "Dr. Smith")

        // Verify token is generated
        assertNotNull(token)
        assertTrue(token?.startsWith("twilio_token_") ?: false)
    }
}
