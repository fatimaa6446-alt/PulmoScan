package com.pulmoscan.ai

import android.content.Context
import android.graphics.Bitmap
import org.tensorflow.lite.Interpreter
import org.tensorflow.lite.gpu.CompatibilityList
import org.tensorflow.lite.gpu.GpuDelegate
import org.tensorflow.lite.support.common.FileUtil
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.nio.ByteBuffer
import java.nio.ByteOrder

data class InferenceResult(
    val predictions: Map<String, Float>,
    val topPrediction: String,
    val confidence: Float,
    val allPredictions: List<Pair<String, Float>>,
    val inferenceTime: Long,
    val gradCAMResult: GradCAMResult? = null
)

/**
 * TensorFlow Lite model inference service
 * Handles model loading and running predictions on X-ray images
 */
class ModelInferenceService(private val context: Context) {

    private var interpreter: Interpreter? = null
    private var gpuDelegate: GpuDelegate? = null
    private val lock = Any()

    companion object {
        private const val MODEL_FILE = "pulmoscan_mobilenet_v2.tflite"
        private const val INPUT_SIZE = 224
        private val DISEASE_LABELS = arrayOf(
            "Pneumonia",
            "Normal",
            "COVID-19",
            "Lung Opacity"
        )
    }

    /**
     * Initialize the TensorFlow Lite interpreter
     * Load model from assets
     */
    fun initialize(): Result<Unit> {
        return try {
            synchronized(lock) {
                if (interpreter != null) {
                    return@synchronized Result.success(Unit)
                }

                // Load model from assets
                val modelData = FileUtil.loadMappedFile(context, "models/$MODEL_FILE")

                // Check if GPU acceleration is available
                val compatibilityList = CompatibilityList()
                val options = Interpreter.Options()

                if (compatibilityList.isDelegateSupportedOnThisDevice) {
                    gpuDelegate = GpuDelegate(compatibilityList.bestOptionsForThisDevice)
                    options.addDelegate(gpuDelegate)
                } else {
                    // Use NNAPI for better performance
                    options.useNNAPI = true
                }

                options.numThreads = 4

                interpreter = Interpreter(modelData, options)
                Result.success(Unit)
            }
        } catch (e: Exception) {
            Result.failure(Exception("Failed to initialize model: ${e.message}"))
        }
    }

    /**
     * Run inference on an image
     */
    suspend fun runInference(bitmap: Bitmap): Result<InferenceResult> {
        return withContext(Dispatchers.Default) {
            try {
                synchronized(lock) {
                    val interpreter = interpreter
                        ?: return@withContext Result.failure(Exception("Model not initialized"))

                    // Preprocess image
                    val startTime = System.currentTimeMillis()
                    val preprocessedBitmap = ImagePreprocessor.preprocessImage(bitmap)
                    val inputArray = ImagePreprocessor.bitmapToFloatArray(preprocessedBitmap)

                    // Prepare input buffer
                    val input = Array(1) { inputArray }

                    // Prepare output buffer (4 output classes)
                    val output = Array(1) { FloatArray(DISEASE_LABELS.size) }

                    // Run inference
                    interpreter.run(input, output)

                    val inferenceTime = System.currentTimeMillis() - startTime

                    // Process results
                    val predictions = output[0]
                    val results = mutableMapOf<String, Float>()
                    val allPredictions = mutableListOf<Pair<String, Float>>()

                    for (i in predictions.indices) {
                        val label = DISEASE_LABELS[i]
                        val confidence = predictions[i]
                        results[label] = confidence
                        allPredictions.add(label to confidence)
                    }

                    // Sort by confidence descending
                    allPredictions.sortByDescending { it.second }

                    // Get top prediction
                    val topPrediction = allPredictions[0].first
                    val topConfidence = allPredictions[0].second

                    // Convert confidence to percentage
                    val confidencePercent = (topConfidence * 100).toInt().toFloat() / 100

                    // Generate Grad-CAM visualization
                    val gradCAMResult = GradCAMService.generateGradCAM(
                        preprocessedBitmap,
                        results,
                        topPrediction
                    )

                    preprocessedBitmap.recycle()

                    Result.success(
                        InferenceResult(
                            predictions = results,
                            topPrediction = topPrediction,
                            confidence = confidencePercent,
                            allPredictions = allPredictions,
                            inferenceTime = inferenceTime,
                            gradCAMResult = gradCAMResult
                        )
                    )
                }
            } catch (e: Exception) {
                Result.failure(Exception("Inference failed: ${e.message}"))
            }
        }
    }

    /**
     * Get risk level based on prediction and confidence
     */
    fun getRiskLevel(prediction: String, confidence: Float): String {
        return when {
            prediction == "Normal" -> "Low"
            confidence >= 0.85f -> "High"
            confidence >= 0.65f -> "Medium"
            else -> "Low"
        }
    }

    /**
     * Get clinical notes for diagnosis
     */
    fun getClinicalNotes(prediction: String, confidence: Float): String {
        return when (prediction) {
            "Pneumonia" -> "Bacterial or viral pneumonia detected with ${"%.0f".format(confidence * 100)}% confidence. Recommend chest X-ray confirmation and clinical evaluation."
            "COVID-19" -> "COVID-19 findings detected with ${"%.0f".format(confidence * 100)}% confidence. Follow CDC guidelines and clinical protocols."
            "Lung Opacity" -> "Lung opacity observed with ${"%.0f".format(confidence * 100)}% confidence. Further evaluation may be required."
            "Normal" -> "No significant abnormalities detected with ${"%.0f".format(confidence * 100)}% confidence. Continue routine monitoring."
            else -> "Inconclusive result. Please consult with a physician."
        }
    }

    /**
     * Clean up resources
     */
    fun close() {
        synchronized(lock) {
            interpreter?.close()
            interpreter = null
            gpuDelegate?.close()
            gpuDelegate = null
        }
    }
}
