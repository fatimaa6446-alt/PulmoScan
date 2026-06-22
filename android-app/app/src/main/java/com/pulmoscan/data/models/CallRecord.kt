package com.pulmoscan.data.models

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class CallRecord(
    val id: String = "",
    val doctorId: String = "",
    val patientId: String = "",
    val roomName: String = "",
    val startTime: Long = 0L,
    val endTime: Long? = null,
    val duration: Long? = null, // in seconds
    val status: String = "ongoing", // ongoing, completed, missed, failed
    val recordingUrl: String? = null,
    val notes: String? = null,
    val initiatedBy: String = "", // doctor or patient
    val audioEnabled: Boolean = true,
    val videoEnabled: Boolean = true,
    val participantCount: Int = 0
) {
    /**
     * Checks if the call is still ongoing
     */
    fun isOngoing(): Boolean {
        return status == "ongoing"
    }

    /**
     * Checks if the call is completed
     */
    fun isCompleted(): Boolean {
        return status == "completed"
    }

    /**
     * Formats the start time into a human-readable format
     */
    fun getFormattedStartTime(): String {
        return try {
            val sdf = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault())
            sdf.format(Date(startTime))
        } catch (e: Exception) {
            ""
        }
    }

    /**
     * Gets the formatted duration
     */
    fun getFormattedDuration(): String {
        return if (duration != null && duration > 0) {
            val hours = duration / 3600
            val minutes = (duration % 3600) / 60
            val seconds = duration % 60

            when {
                hours > 0 -> String.format(Locale.getDefault(), "%02d:%02d:%02d", hours, minutes, seconds)
                minutes > 0 -> String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds)
                else -> String.format(Locale.getDefault(), "00:%02d", seconds)
            }
        } else {
            "00:00"
        }
    }

    /**
     * Validates the call record data
     */
    fun isValid(): Boolean {
        return id.isNotEmpty() &&
                doctorId.isNotEmpty() &&
                patientId.isNotEmpty() &&
                roomName.isNotEmpty() &&
                startTime > 0 &&
                status.isNotEmpty()
    }

    /**
     * Gets the other participant ID
     */
    fun getOtherParticipantId(currentUserId: String): String? {
        return when {
            currentUserId == doctorId -> patientId
            currentUserId == patientId -> doctorId
            else -> null
        }
    }

    /**
     * Checks if the current user is the doctor
     */
    fun isUserDoctor(userId: String): Boolean {
        return userId == doctorId
    }

    /**
     * Checks if the current user is the patient
     */
    fun isUserPatient(userId: String): Boolean {
        return userId == patientId
    }
}
