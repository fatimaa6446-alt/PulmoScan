package com.pulmoscan.data.models

data class ScanRecord(
    val id: String = "",
    val patientId: String = "",
    val doctorId: String = "",
    val patientName: String = "",
    val patientAge: Int = 0,
    val imageUrl: String = "",
    val detectionResult: DetectionResult? = null,
    val status: String = "pending",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val doctorNotes: String = ""
) {
    init {
        require(patientId.isNotBlank()) { "Patient ID cannot be blank" }
        require(patientName.isNotBlank()) { "Patient name cannot be blank" }
        require(patientAge in 1..150) { "Patient age must be between 1 and 150" }
        require(imageUrl.isNotBlank()) { "Image URL cannot be blank" }
        require(status in listOf("pending", "analyzed", "reviewed", "assigned")) {
            "Status must be one of: pending, analyzed, reviewed, assigned"
        }
    }

    val isAnalyzed: Boolean get() = status == "analyzed" || status == "reviewed"
    val isPending: Boolean get() = status == "pending"
    val isReviewed: Boolean get() = status == "reviewed"
    val isAssigned: Boolean get() = status == "assigned"
    val hasAssignedDoctor: Boolean get() = doctorId.isNotBlank()

    val createdAtFormatted: String
        get() {
            val sdf = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.getDefault())
            return sdf.format(java.util.Date(createdAt))
        }

    val updatedAtFormatted: String
        get() {
            val sdf = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.getDefault())
            return sdf.format(java.util.Date(updatedAt))
        }

    val timeSinceCreation: String
        get() {
            val now = System.currentTimeMillis()
            val diff = now - createdAt
            
            return when {
                diff < 60000 -> "Just now"
                diff < 3600000 -> "${diff / 60000} minutes ago"
                diff < 86400000 -> "${diff / 3600000} hours ago"
                diff < 604800000 -> "${diff / 86400000} days ago"
                else -> "${diff / 604800000} weeks ago"
            }
        }

    fun toDisplayString(): String {
        return """
            Scan ID: $id
            Patient: $patientName (Age: $patientAge)
            Status: $status
            Created: $createdAtFormatted
            Updated: $updatedAtFormatted
            ${if (hasAssignedDoctor) "Doctor ID: $doctorId" else "Not yet assigned to doctor"}
            ${if (detectionResult != null) "Detection: ${detectionResult.diagnosis} (${detectionResult.confidenceScore}%)" else "Not yet analyzed"}
        """.trimIndent()
    }
}
