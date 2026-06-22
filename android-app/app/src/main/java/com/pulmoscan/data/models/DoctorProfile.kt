package com.pulmoscan.data.models

data class DoctorProfile(
    val id: String = "",
    val name: String = "",
    val email: String = "",
    val specialty: String = "",
    val hospital: String = "",
    val licenseId: String = "",
    val country: String = "",
    val rating: Double = 0.0,
    val consultationsCompleted: Int = 0,
    val profileImageUrl: String = "",
    val bio: String = "",
    val availability: List<String> = emptyList(),
    val phone: String = "",
    val joinedDate: Long = System.currentTimeMillis(),
    val isVerified: Boolean = false,
    val totalRatings: Int = 0
) {
    init {
        require(name.isNotBlank()) { "Doctor name cannot be blank" }
        require(email.isNotBlank()) { "Doctor email cannot be blank" }
        require(specialty.isNotBlank()) { "Doctor specialty cannot be blank" }
        require(licenseId.isNotBlank()) { "License ID cannot be blank" }
        require(rating in 0.0..5.0) { "Rating must be between 0.0 and 5.0" }
        require(consultationsCompleted >= 0) { "Consultations completed cannot be negative" }
        require(totalRatings >= 0) { "Total ratings cannot be negative" }
    }

    val joinedDateFormatted: String
        get() {
            val sdf = java.text.SimpleDateFormat("MMMM yyyy", java.util.Locale.getDefault())
            return sdf.format(java.util.Date(joinedDate))
        }

    val ratingDisplayString: String
        get() = String.format("%.1f", rating)

    val isHighRated: Boolean get() = rating >= 4.5
    val isMediumRated: Boolean get() = rating in 3.5..4.4
    val isLowRated: Boolean get() = rating < 3.5

    val displayName: String get() = if (name.isNotBlank()) name else "Dr. Unknown"
    val displaySpecialty: String get() = if (specialty.isNotBlank()) specialty else "Specialist"

    fun getAvailabilityString(): String {
        return if (availability.isEmpty()) "Availability not set" else availability.joinToString(", ")
    }

    fun toProfileSummary(): String {
        return """
            $displayName
            $displaySpecialty
            Hospital: $hospital
            Rating: $ratingDisplayString/5.0 ($totalRatings ratings)
            Consultations: $consultationsCompleted
            Location: $country
            Joined: $joinedDateFormatted
            ${if (isVerified) "✓ Verified" else "Not verified"}
        """.trimIndent()
    }

    companion object {
        fun createEmpty(): DoctorProfile = DoctorProfile()
    }
}

enum class Specialty(val label: String, val displayName: String) {
    PULMONOLOGIST("pulmonologist", "Pulmonology"),
    CARDIOLOGIST("cardiologist", "Cardiology"),
    RADIOLOGIST("radiologist", "Radiology"),
    GENERAL_PRACTITIONER("general_practitioner", "General Practice"),
    THORACIC_SURGEON("thoracic_surgeon", "Thoracic Surgery"),
    INFECTIOUS_DISEASE("infectious_disease", "Infectious Disease"),
    INTERNAL_MEDICINE("internal_medicine", "Internal Medicine");

    companion object {
        fun fromLabel(label: String): Specialty? = values().find { it.label == label }
    }
}
