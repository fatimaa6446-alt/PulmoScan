package com.pulmoscan.ai

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import com.pulmoscan.data.Result
import com.pulmoscan.data.models.DetectionResult
import com.pulmoscan.data.models.DiagnosisType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.tensorflow.lite.Interpreter
import org.tensorflow.lite.support.common.ops.NormalizeOp
import org.tensorflow.lite.support.image.ImageProcessor
import org.tensorflow.lite.support.image.TensorImage
import org.tensorflow.lite.support.image.ops.ResizeOp
import java.io.File
import java.net.URL
import kotlin.math.max

class AIDetectionService(private val context: Context) {
    
    private var interpreter: Interpreter? = null
    private val modelFileName = "pneumonia_detection_model.tflite"
    private val inputSize = 224 // Model input size
    private val confidenceThresholds = mapOf(
        DiagnosisType.NORMAL to 0.7,
        DiagnosisType.PNEUMONIA to 0.6,
        DiagnosisType.TUBERCULOSIS to 0.5
    )

    init {
        loadModel()
    }

    private fun loadModel() {
        try {
            val assetFileDescriptor = context.assets.openFd(modelFileName)
            val fileInputStream = assetFileDescriptor.createInputStream()
            val modelBytes = fileInputStream.readBytes()
            fileInputStream.close()
            
            val modelBuffer = java.nio.MappedByteBuffer.allocate(modelBytes.size)
            modelBuffer.put(modelBytes)
            modelBuffer.rewind()
            
            interpreter = Interpreter(modelBuffer)
        } catch (e: Exception) {
            throw RuntimeException("Failed to load TensorFlow Lite model: ${e.message}", e)
        }
    }

    suspend fun detectPneumonia(imagePath: String): Result<DetectionResult> = withContext(Dispatchers.Default) {
        try {
            val bitmap = loadImage(imagePath)
            val processedArray = preprocessImage(bitmap)
            val result = runInference(processedArray)
            Result.Success(result)
        } catch (e: Exception) {
            Result.Error(Exception("Detection failed: ${e.message}", e))
        }
    }

    suspend fun detectPneumoniaFromUrl(imageUrl: String): Result<DetectionResult> = withContext(Dispatchers.Default) {
        try {
            val bitmap = downloadImage(imageUrl)
            val processedArray = preprocessImage(bitmap)
            val result = runInference(processedArray)
            Result.Success(result)
        } catch (e: Exception) {
            Result.Error(Exception("Detection from URL failed: ${e.message}", e))
        }
    }

    fun preprocessImage(bitmap: Bitmap): FloatArray {
        val resizedBitmap = Bitmap.createScaledBitmap(bitmap, inputSize, inputSize, true)
        val input = FloatArray(inputSize * inputSize * 3)
        val pixels = IntArray(inputSize * inputSize)
        resizedBitmap.getPixels(pixels, 0, inputSize, 0, 0, inputSize, inputSize)
        
        for (i in pixels.indices) {
            val pixel = pixels[i]
            input[i * 3] = ((pixel shr 16) and 0xFF) / 255.0f
            input[i * 3 + 1] = ((pixel shr 8) and 0xFF) / 255.0f
            input[i * 3 + 2] = (pixel and 0xFF) / 255.0f
        }
        
        return input
    }

    fun preprocessImageWithNormalization(bitmap: Bitmap): FloatArray {
        val imageProcessor = ImageProcessor.Builder()
            .add(ResizeOp(inputSize, inputSize, ResizeOp.ResizeMethod.BILINEAR))
            .add(NormalizeOp(127.5f, 127.5f))
            .build()
        
        var tensorImage = TensorImage(org.tensorflow.lite.DataType.FLOAT32)
        tensorImage.load(bitmap)
        tensorImage = imageProcessor.process(tensorImage)
        
        return tensorImage.floatArray
    }

    private fun runInference(inputArray: FloatArray): DetectionResult {
        val interpreter = interpreter ?: throw RuntimeException("Model not loaded")
        
        val input = Array(1) { inputArray }
        val output = Array(1) { FloatArray(3) } // Assuming 3 output classes
        
        interpreter.run(input, output)
        
        val predictions = output[0]
        val softmaxOutput = softmax(predictions)
        
        val (diagnosisType, confidence) = determineDiagnosis(softmaxOutput)
        
        val findings = generateFindings(diagnosisType, confidence)
        val recommendations = generateRecommendations(diagnosisType, confidence)
        
        return DetectionResult(
            diagnosis = diagnosisType.label,
            confidenceScore = (confidence * 100).coerceIn(0.0, 100.0),
            findings = findings,
            recommendations = recommendations,
            gradcamPath = "",
            processedAt = System.currentTimeMillis()
        )
    }

    private fun softmax(input: FloatArray): FloatArray {
        val output = FloatArray(input.size)
        val maxValue = input.maxOrNull() ?: 0f
        
        var sum = 0f
        for (i in input.indices) {
            output[i] = kotlin.math.exp(input[i] - maxValue)
            sum += output[i]
        }
        
        for (i in output.indices) {
            output[i] /= sum
        }
        
        return output
    }

    private fun determineDiagnosis(softmaxOutput: FloatArray): Pair<DiagnosisType, Double> {
        val maxIndex = softmaxOutput.indices.maxByOrNull { softmaxOutput[it] } ?: 0
        val maxConfidence = softmaxOutput[maxIndex].toDouble().coerceIn(0.0, 1.0)
        
        val diagnosisType = when {
            maxIndex == 0 && maxConfidence > confidenceThresholds[DiagnosisType.NORMAL]!! -> DiagnosisType.NORMAL
            maxIndex == 1 && maxConfidence > confidenceThresholds[DiagnosisType.PNEUMONIA]!! -> DiagnosisType.PNEUMONIA
            maxIndex == 2 && maxConfidence > confidenceThresholds[DiagnosisType.TUBERCULOSIS]!! -> DiagnosisType.TUBERCULOSIS
            else -> DiagnosisType.ABNORMAL
        }
        
        return Pair(diagnosisType, maxConfidence)
    }

    private fun generateFindings(diagnosisType: DiagnosisType, confidence: Double): List<String> {
        return when (diagnosisType) {
            DiagnosisType.PNEUMONIA -> listOf(
                "Infiltrates detected in lung tissue",
                "Increased opacity in affected regions",
                "Possible consolidation areas observed",
                "Confidence score: ${String.format("%.1f", confidence * 100)}%"
            )
            DiagnosisType.TUBERCULOSIS -> listOf(
                "Cavitary lesions detected",
                "Upper lobe involvement noted",
                "Fibroid changes observed",
                "Confidence score: ${String.format("%.1f", confidence * 100)}%"
            )
            DiagnosisType.NORMAL -> listOf(
                "Lungs appear normal",
                "No significant infiltrates detected",
                "Clear airway passages",
                "Confidence score: ${String.format("%.1f", confidence * 100)}%"
            )
            DiagnosisType.ABNORMAL -> listOf(
                "Abnormalities detected requiring further review",
                "Additional imaging may be needed",
                "Confidence score: ${String.format("%.1f", confidence * 100)}%"
            )
        }
    }

    private fun generateRecommendations(diagnosisType: DiagnosisType, confidence: Double): List<String> {
        return when (diagnosisType) {
            DiagnosisType.PNEUMONIA -> listOf(
                "Consult with a pulmonologist for confirmation",
                "Consider chest CT scan for detailed imaging",
                "Start appropriate antibiotic therapy",
                "Monitor oxygen saturation levels"
            )
            DiagnosisType.TUBERCULOSIS -> listOf(
                "Immediate referral to TB specialist required",
                "Sputum samples recommended for confirmation",
                "Initiate TB screening protocol",
                "Contact tracing may be necessary"
            )
            DiagnosisType.NORMAL -> listOf(
                "No immediate medical intervention required",
                "Schedule routine follow-up as per protocol",
                "Continue regular health monitoring"
            )
            DiagnosisType.ABNORMAL -> listOf(
                "Schedule immediate review with specialist",
                "Additional diagnostic tests recommended",
                "Avoid self-diagnosis pending specialist review"
            )
        }
    }

    private fun loadImage(imagePath: String): Bitmap {
        val file = File(imagePath)
        if (!file.exists()) {
            throw IllegalArgumentException("Image file not found: $imagePath")
        }
        
        return BitmapFactory.decodeFile(imagePath)
            ?: throw RuntimeException("Failed to decode image at $imagePath")
    }

    private suspend fun downloadImage(imageUrl: String): Bitmap = withContext(Dispatchers.IO) {
        try {
            val url = URL(imageUrl)
            val connection = url.openConnection()
            connection.connectTimeout = 5000
            connection.readTimeout = 5000
            
            val inputStream = connection.getInputStream()
            val bitmap = BitmapFactory.decodeStream(inputStream)
            inputStream.close()
            
            bitmap ?: throw RuntimeException("Failed to decode image from URL")
        } catch (e: Exception) {
            throw RuntimeException("Failed to download image: ${e.message}", e)
        }
    }

    fun release() {
        interpreter?.close()
        interpreter = null
    }
}
