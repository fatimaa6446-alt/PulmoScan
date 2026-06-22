package com.pulmoscan.data.models

data class DetectionResult(
    val diagnosis: String,
    val confidenceScore: Double,
    val findings: List<String>,
    val recommendations: List<String>,
    val gradcamPath: String = "",
    val processedAt: Long = System.currentTimeMillis(),
    val modelVersion: String = "1.0"
) {
    init {
        require(confidenceScore in 0.0..100.0) {
            "Confidence score must be between 0 and 100, got $confidenceScore"
        }
        require(diagnosis.isNotBlank()) {
            "Diagnosis cannot be blank"
        }
    }

    val isHighConfidence: Boolean get() = confidenceScore >= 85.0
    val isModeratConfidence: Boolean get() = confidenceScore in 60.0..84.9
    val isLowConfidence: Boolean get() = confidenceScore < 60.0

    fun toFormattedString(): String {
        return """
            Diagnosis: $diagnosis
            Confidence: ${String.format("%.1f", confidenceScore)}%
            Findings:
            ${findings.mapIndexed { index, finding -> "${index + 1}. $finding" }.joinToString("\n")}
            Recommendations:
            ${recommendations.mapIndexed { index, recommendation -> "${index + 1}. $recommendation" }.joinToString("\n")}
            Processed: ${java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(java.util.Date(processedAt))}
        """.trimIndent()
    }
}

enum class DiagnosisType(val label: String) {
    PNEUMONIA("Pneumonia Detected"),
    TUBERCULOSIS("Tuberculosis"),
    NORMAL("Normal"),
    ABNORMAL("Abnormal - Further Review Required");

    companion object {
        fun fromLabel(label: String): DiagnosisType? = values().find { it.label == label }
    }
}
