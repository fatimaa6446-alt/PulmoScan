package com.pulmoscan.data

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.pulmoscan.data.models.CallRecord
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.io.OutputStream
import java.net.HttpURLConnection
import java.net.URL

class VideoCallRepository(
    private val firestore: FirebaseFirestore,
    private val backendApiUrl: String
) {
    companion object {
        private const val TAG = "VideoCallRepository"
        private const val CALL_HISTORY_COLLECTION = "callHistory"
        private const val ENDPOINT_TOKEN = "/api/video-token"
        private const val ENDPOINT_CALL = "/api/call"
    }

    /**
     * Generates an access token from the backend API
     */
    suspend fun generateAccessToken(
        identity: String,
        roomName: String
    ): Result<String> = try {
        if (identity.isBlank() || roomName.isBlank()) {
            return Result.failure(IllegalArgumentException("Invalid parameters"))
        }

        val url = URL("$backendApiUrl$ENDPOINT_TOKEN")
        val connection = url.openConnection() as HttpURLConnection
        connection.requestMethod = "POST"
        connection.setRequestProperty("Content-Type", "application/json")
        connection.doOutput = true

        val payload = """
            {
                "identity": "$identity",
                "room": "$roomName"
            }
        """.trimIndent()

        connection.outputStream.use { os: OutputStream ->
            os.write(payload.toByteArray())
            os.flush()
        }

        val responseCode = connection.responseCode
        if (responseCode == HttpURLConnection.HTTP_OK) {
            val response = connection.inputStream.bufferedReader().use { it.readText() }
            val token = parseTokenFromResponse(response)
            Log.d(TAG, "Access token generated successfully")
            Result.success(token)
        } else {
            val errorMessage = connection.errorStream?.bufferedReader()?.use { it.readText() } ?: "Unknown error"
            Log.e(TAG, "Error generating token: $errorMessage")
            Result.failure(Exception(errorMessage))
        }
    } catch (e: Exception) {
        Log.e(TAG, "Error generating access token", e)
        Result.failure(e)
    }

    /**
     * Saves a call record to Firestore
     */
    suspend fun saveCallHistory(callRecord: CallRecord): Result<String> = try {
        if (!callRecord.isValid()) {
            return Result.failure(IllegalArgumentException("Invalid call record"))
        }

        val documentId = firestore.collection(CALL_HISTORY_COLLECTION).document().id
        val recordWithId = callRecord.copy(id = documentId)

        firestore.collection(CALL_HISTORY_COLLECTION)
            .document(documentId)
            .set(recordWithId)
            .await()

        Log.d(TAG, "Call history saved: $documentId")
        Result.success(documentId)
    } catch (e: Exception) {
        Log.e(TAG, "Error saving call history", e)
        Result.failure(e)
    }

    /**
     * Gets call history for a user
     */
    fun getCallHistory(userId: String): Flow<List<CallRecord>> = callbackFlow {
        if (userId.isBlank()) {
            close(IllegalArgumentException("Invalid user ID"))
            return@callbackFlow
        }

        val listener = firestore.collection(CALL_HISTORY_COLLECTION)
            .whereEqualTo("participantIds", arrayOf(userId))
            .orderBy("startTime", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e(TAG, "Error listening to call history", error)
                    close(error)
                    return@addSnapshotListener
                }

                val callRecords = snapshot?.documents?.mapNotNull { doc ->
                    try {
                        val record = doc.toObject(CallRecord::class.java)
                        record?.copy(id = doc.id)
                    } catch (e: Exception) {
                        Log.e(TAG, "Error deserializing call record", e)
                        null
                    }
                } ?: emptyList()

                trySend(callRecords)
            }

        awaitClose {
            listener.remove()
        }
    }

    /**
     * Gets call history for doctor
     */
    fun getDoctorCallHistory(doctorId: String): Flow<List<CallRecord>> = callbackFlow {
        if (doctorId.isBlank()) {
            close(IllegalArgumentException("Invalid doctor ID"))
            return@callbackFlow
        }

        val listener = firestore.collection(CALL_HISTORY_COLLECTION)
            .whereEqualTo("doctorId", doctorId)
            .orderBy("startTime", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e(TAG, "Error listening to doctor call history", error)
                    close(error)
                    return@addSnapshotListener
                }

                val callRecords = snapshot?.documents?.mapNotNull { doc ->
                    try {
                        val record = doc.toObject(CallRecord::class.java)
                        record?.copy(id = doc.id)
                    } catch (e: Exception) {
                        Log.e(TAG, "Error deserializing call record", e)
                        null
                    }
                } ?: emptyList()

                trySend(callRecords)
            }

        awaitClose {
            listener.remove()
        }
    }

    /**
     * Gets call history for patient
     */
    fun getPatientCallHistory(patientId: String): Flow<List<CallRecord>> = callbackFlow {
        if (patientId.isBlank()) {
            close(IllegalArgumentException("Invalid patient ID"))
            return@callbackFlow
        }

        val listener = firestore.collection(CALL_HISTORY_COLLECTION)
            .whereEqualTo("patientId", patientId)
            .orderBy("startTime", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e(TAG, "Error listening to patient call history", error)
                    close(error)
                    return@addSnapshotListener
                }

                val callRecords = snapshot?.documents?.mapNotNull { doc ->
                    try {
                        val record = doc.toObject(CallRecord::class.java)
                        record?.copy(id = doc.id)
                    } catch (e: Exception) {
                        Log.e(TAG, "Error deserializing call record", e)
                        null
                    }
                } ?: emptyList()

                trySend(callRecords)
            }

        awaitClose {
            listener.remove()
        }
    }

    /**
     * Ends a call and updates the call record with end time and duration
     */
    suspend fun endCallAndSave(callId: String, duration: Long): Result<Unit> = try {
        if (callId.isBlank()) {
            return Result.failure(IllegalArgumentException("Invalid call ID"))
        }

        firestore.collection(CALL_HISTORY_COLLECTION)
            .document(callId)
            .update(
                mapOf(
                    "endTime" to System.currentTimeMillis(),
                    "duration" to duration,
                    "status" to "completed"
                )
            )
            .await()

        Log.d(TAG, "Call ended and saved: $callId, duration: $duration seconds")
        Result.success(Unit)
    } catch (e: Exception) {
        Log.e(TAG, "Error ending call", e)
        Result.failure(e)
    }

    /**
     * Marks a call as missed
     */
    suspend fun markCallAsMissed(callId: String): Result<Unit> = try {
        if (callId.isBlank()) {
            return Result.failure(IllegalArgumentException("Invalid call ID"))
        }

        firestore.collection(CALL_HISTORY_COLLECTION)
            .document(callId)
            .update(
                mapOf(
                    "status" to "missed",
                    "endTime" to System.currentTimeMillis()
                )
            )
            .await()

        Log.d(TAG, "Call marked as missed: $callId")
        Result.success(Unit)
    } catch (e: Exception) {
        Log.e(TAG, "Error marking call as missed", e)
        Result.failure(e)
    }

    /**
     * Updates call notes
     */
    suspend fun updateCallNotes(callId: String, notes: String): Result<Unit> = try {
        if (callId.isBlank()) {
            return Result.failure(IllegalArgumentException("Invalid call ID"))
        }

        firestore.collection(CALL_HISTORY_COLLECTION)
            .document(callId)
            .update("notes", notes)
            .await()

        Log.d(TAG, "Call notes updated: $callId")
        Result.success(Unit)
    } catch (e: Exception) {
        Log.e(TAG, "Error updating call notes", e)
        Result.failure(e)
    }

    /**
     * Parses the token from the API response
     */
    private fun parseTokenFromResponse(response: String): String {
        return try {
            val startIndex = response.indexOf("\"token\":\"") + 9
            val endIndex = response.indexOf("\"", startIndex)
            if (startIndex > 8 && endIndex > startIndex) {
                response.substring(startIndex, endIndex)
            } else {
                throw Exception("Invalid response format")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error parsing token response", e)
            throw e
        }
    }
}
