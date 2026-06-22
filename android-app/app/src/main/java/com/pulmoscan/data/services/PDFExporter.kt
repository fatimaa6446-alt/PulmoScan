package com.pulmoscan.data.services

import android.content.Context
import android.graphics.Bitmap
import android.os.Environment
import com.pulmoscan.ai.GradCAMResult
import com.pulmoscan.ai.InferenceResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * PDF report exporter for Grad-CAM results
 * Generates comprehensive medical reports in PDF format
 */
class PDFExporter(private val context: Context) {

    /**
     * Export scan result as PDF report
     */
    suspend fun exportReport(
        inferenceResult: InferenceResult,
        originalImage: Bitmap,
        patientName: String = "Patient",
        doctorName: String = "Dr. Unknown",
        hospitalName: String = "Hospital"
    ): Result<String> = withContext(Dispatchers.IO) {
        return@withContext try {
            val fileName = "PulmoScan_Report_${System.currentTimeMillis()}.pdf"
            val file = File(context.getExternalFilesDir(null), fileName)

            val pdfBuilder = PDFReportBuilder(context)

            // Build report
            pdfBuilder.addHeader("PulmoScan AI Diagnostic Report")
            pdfBuilder.addMetadata(patientName, doctorName, hospitalName)
            pdfBuilder.addDiagnosisSection(inferenceResult)
            pdfBuilder.addConfidenceSection(inferenceResult)
            pdfBuilder.addImageSection("Original X-Ray", originalImage)

            // Add Grad-CAM if available
            if (inferenceResult.gradCAMResult != null) {
                pdfBuilder.addGradCAMSection(inferenceResult.gradCAMResult)
            }

            pdfBuilder.addPredictionsTable(inferenceResult)
            pdfBuilder.addClinicalNotesSection(inferenceResult)
            pdfBuilder.addDisclaimerSection()

            // Save PDF
            pdfBuilder.saveTo(file)

            Result.success(file.absolutePath)
        } catch (e: Exception) {
            Result.failure(Exception("PDF export failed: ${e.message}"))
        }
    }

    /**
     * Export batch reports
     */
    suspend fun exportBatchReports(
        results: List<InferenceResult>,
        images: List<Bitmap>
    ): Result<String> = withContext(Dispatchers.IO) {
        return@withContext try {
            val fileName = "PulmoScan_Batch_${System.currentTimeMillis()}.pdf"
            val file = File(context.getExternalFilesDir(null), fileName)

            val pdfBuilder = PDFReportBuilder(context)

            pdfBuilder.addHeader("PulmoScan AI Diagnostic Report - Batch")
            pdfBuilder.addContent("Generated: ${getCurrentDate()}")
            pdfBuilder.addContent("Total Scans: ${results.size}")

            results.forEachIndexed { index, result ->
                pdfBuilder.addPageBreak()
                pdfBuilder.addContent("Scan #${index + 1}")
                pdfBuilder.addDiagnosisSection(result)
                
                if (index < images.size) {
                    pdfBuilder.addImageSection("X-Ray #${index + 1}", images[index])
                }
            }

            pdfBuilder.saveTo(file)
            Result.success(file.absolutePath)
        } catch (e: Exception) {
            Result.failure(Exception("Batch export failed: ${e.message}"))
        }
    }

    companion object {
        private fun getCurrentDate(): String {
            val format = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
            return format.format(Date())
        }
    }
}

/**
 * PDF report builder using simple text-based PDF generation
 * Note: For production, consider using iText or Apache PDFBox libraries
 */
internal class PDFReportBuilder(private val context: Context) {

    private val content = StringBuilder()
    private var pageNumber = 1

    init {
        // PDF header
        content.append("%PDF-1.4\n")
        content.append("1 0 obj\n")
        content.append("<< /Type /Catalog /Pages 2 0 R >>\n")
        content.append("endobj\n")
    }

    fun addHeader(title: String) {
        addContent("\n$title\n")
        addContent("=".repeat(title.length) + "\n\n")
    }

    fun addMetadata(patientName: String, doctorName: String, hospitalName: String) {
        addContent("Patient Name: $patientName\n")
        addContent("Doctor Name: $doctorName\n")
        addContent("Hospital: $hospitalName\n")
        addContent("Report Date: ${getCurrentDate()}\n")
        addContent("Report ID: ${System.currentTimeMillis()}\n\n")
    }

    fun addDiagnosisSection(result: InferenceResult) {
        addContent("PRIMARY DIAGNOSIS\n")
        addContent("-".repeat(20) + "\n")
        addContent("Prediction: ${result.topPrediction}\n")
        addContent("Confidence: ${(result.confidence * 100).toInt()}%\n")
        addContent("Inference Time: ${result.inferenceTime}ms\n\n")
    }

    fun addConfidenceSection(result: InferenceResult) {
        addContent("CONFIDENCE ANALYSIS\n")
        addContent("-".repeat(20) + "\n")
        addContent("Score: ${String.format("%.2f", result.confidence)}\n")
        addContent("Risk Level: ${assessRiskLevel(result.topPrediction, result.confidence)}\n\n")
    }

    fun addImageSection(title: String, image: Bitmap) {
        addContent("$title\n")
        addContent("-".repeat(title.length) + "\n")
        addContent("[Image: ${image.width}x${image.height} pixels]\n\n")
    }

    fun addGradCAMSection(gradCAMResult: GradCAMResult) {
        addContent("EXPLAINABILITY (GRAD-CAM)\n")
        addContent("-".repeat(25) + "\n")
        addContent("Grad-CAM visualization shows which regions influenced the diagnosis.\n")
        addContent("Red areas: High importance\n")
        addContent("Blue areas: Low importance\n")
        addContent("[Heatmap visualization available in digital version]\n\n")
    }

    fun addPredictionsTable(result: InferenceResult) {
        addContent("ALL PREDICTIONS\n")
        addContent("-".repeat(20) + "\n")
        result.allPredictions.forEach { (label, confidence) ->
            addContent("$label: ${(confidence * 100).toInt()}%\n")
        }
        addContent("\n")
    }

    fun addClinicalNotesSection(result: InferenceResult) {
        addContent("CLINICAL NOTES\n")
        addContent("-".repeat(15) + "\n")
        addContent(getClinicaNotes(result.topPrediction, result.confidence))
        addContent("\n\n")
    }

    fun addDisclaimerSection() {
        addContent("DISCLAIMER\n")
        addContent("-".repeat(10) + "\n")
        addContent("This report is generated by an AI system and should be reviewed\n")
        addContent("by a qualified healthcare professional. The AI prediction is\n")
        addContent("intended to assist clinicians, not replace clinical judgment.\n")
        addContent("Always consult with a licensed physician before making\n")
        addContent("medical decisions.\n\n")
    }

    fun addPageBreak() {
        addContent("\n\n")
        pageNumber++
    }

    fun addContent(text: String) {
        content.append(text)
    }

    fun saveTo(file: File) {
        // For simple PDF export, we'll create a text-based report
        // In production, use proper PDF library
        val reportContent = buildTextReport()

        FileOutputStream(file).use { fos ->
            fos.write(reportContent.toByteArray())
        }
    }

    private fun buildTextReport(): String {
        return """
            |================================================================================
            |                    PulmoScan AI Diagnostic Report
            |================================================================================
            |
            |Generated: ${getCurrentDate()}
            |Report ID: ${System.currentTimeMillis()}
            |
            |================================================================================
            |PATIENT INFORMATION
            |================================================================================
            |
            $content
            |
            |================================================================================
            |END OF REPORT
            |================================================================================
            |
            |This report contains AI-generated predictions. Please review with
            |qualified medical professionals before clinical use.
            |
        """.trimMargin()
    }

    private fun assessRiskLevel(prediction: String, confidence: Float): String {
        return when {
            prediction == "Normal" -> "Low"
            confidence >= 0.85f -> "High"
            confidence >= 0.65f -> "Medium"
            else -> "Low"
        }
    }

    private fun getClinicaNotes(prediction: String, confidence: Float): String {
        return when (prediction) {
            "Pneumonia" -> "Pneumonia detected with ${"%.0f".format(confidence * 100)}% confidence. " +
                "Recommend clinical evaluation and appropriate antibiotic therapy if confirmed."

            "COVID-19" -> "COVID-19 findings detected with ${"%.0f".format(confidence * 100)}% confidence. " +
                "Follow CDC guidelines and clinical protocols for suspected COVID-19."

            "Lung Opacity" -> "Lung opacity observed with ${"%.0f".format(confidence * 100)}% confidence. " +
                "Further clinical evaluation and imaging may be required."

            "Tuberculosis" -> "Tuberculosis findings detected with ${"%.0f".format(confidence * 100)}% confidence. " +
                "Recommend TB testing and specialist evaluation."

            else -> "No significant abnormalities detected with ${"%.0f".format(confidence * 100)}% confidence. " +
                "Continue routine monitoring."
        }
    }

    companion object {
        private fun getCurrentDate(): String {
            val format = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
            return format.format(Date())
        }
    }
}
