package com.pulmoscan.data.models

data class PatientProfile(
    val id: String = "",
    val name: String = "",
    val email: String = "",
    val age: Int = 0,
    val gender: String = "",
    val phone: String = "",
    val medicalHistory: List<String> = emptyList(),
    val profileImageUrl: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val address: String = "",
    val bloodType: String = "",
    val allergies: List<String> = emptyList(),
    val emergencyContact: String = "",
    val emergencyPhone: String = ""
) {
    init {
        require(name.isNotBlank()) { "Patient name cannot be blank" }
        require(email.isNotBlank()) { "Patient email cannot be blank" }
        require(age in 0..150) { "Patient age must be between 0 and 150" }
    }

    val createdAtFormatted: String
        get() {
            val sdf = java.text.SimpleDateFormat("MMMM dd, yyyy", java.util.Locale.getDefault())
            return sdf.format(java.util.Date(createdAt))
        }

    val updatedAtFormatted: String
        get() {
            val sdf = java.text.SimpleDateFormat("MMMM dd, yyyy HH:mm", java.util.Locale.getDefault())
            return sdf.format(java.util.Date(updatedAt))
        }

    val hasProfileImage: Boolean get() = profileImageUrl.isNotBlank()
    val hasMedicalHistory: Boolean get() = medicalHistory.isNotEmpty()
    val hasAllergies: Boolean get() = allergies.isNotEmpty()
    val hasBloodType: Boolean get() = bloodType.isNotBlank()
    val hasEmergencyContact: Boolean get() = emergencyContact.isNotBlank()

    fun getDisplayName(): String = if (name.isNotBlank()) name else "Unknown Patient"

    fun getMedicalHistoryString(): String {
        return if (medicalHistory.isEmpty()) {
            "No medical history recorded"
        } else {
            medicalHistory.mapIndexed { index, history -> "${index + 1}. $history" }
                .joinToString("\n")
        }
    }

    fun getAllergiesString(): String {
        return if (allergies.isEmpty()) {
            "No known allergies"
        } else {
            allergies.joinToString(", ")
        }
    }

    fun toProfileSummary(): String {
        return """
            Name: $name
            Age: $age years
            Gender: ${if (gender.isNotBlank()) gender else "Not specified"}
            Email: $email
            Phone: ${if (phone.isNotBlank()) phone else "Not provided"}
            Blood Type: ${if (bloodType.isNotBlank()) bloodType else "Not specified"}
            Address: ${if (address.isNotBlank()) address else "Not provided"}
            Allergies: ${getAllergiesString()}
            Member Since: $createdAtFormatted
            Last Updated: $updatedAtFormatted
        """.trimIndent()
    }

    companion object {
        fun createEmpty(): PatientProfile = PatientProfile()
    }
}

enum class Gender(val label: String) {
    MALE("Male"),
    FEMALE("Female"),
    OTHER("Other"),
    PREFER_NOT_TO_SAY("Prefer not to say");

    companion object {
        fun fromLabel(label: String): Gender? = values().find { it.label == label }
    }
}

enum class BloodType(val label: String) {
    O_POSITIVE("O+"),
    O_NEGATIVE("O-"),
    A_POSITIVE("A+"),
    A_NEGATIVE("A-"),
    B_POSITIVE("B+"),
    B_NEGATIVE("B-"),
    AB_POSITIVE("AB+"),
    AB_NEGATIVE("AB-"),
    UNKNOWN("Unknown");

    companion object {
        fun fromLabel(label: String): BloodType? = values().find { it.label == label }
    }
}
