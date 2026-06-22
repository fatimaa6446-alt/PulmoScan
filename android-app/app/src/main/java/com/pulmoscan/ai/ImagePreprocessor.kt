package com.pulmoscan.ai

import android.graphics.Bitmap
import android.graphics.Matrix
import kotlin.math.min

/**
 * Image preprocessor for TensorFlow Lite model
 * Handles resizing and normalization to -1 to 1 range
 */
object ImagePreprocessor {

    private const val INPUT_SIZE = 224
    private const val MEAN = 127.5f
    private const val SCALE = 127.5f

    /**
     * Preprocess image for model inference
     * - Resize to 224x224
     * - Convert to RGB if needed
     * - Normalize pixels to -1 to 1 range
     */
    fun preprocessImage(bitmap: Bitmap): Bitmap {
        // Resize to model input size (224x224)
        return resizeBitmap(bitmap, INPUT_SIZE, INPUT_SIZE)
    }

    /**
     * Convert bitmap to float array for TensorFlow Lite
     * Normalizes pixel values to -1 to 1 range
     */
    fun bitmapToFloatArray(bitmap: Bitmap): FloatArray {
        val pixels = IntArray(INPUT_SIZE * INPUT_SIZE)
        bitmap.getPixels(pixels, 0, INPUT_SIZE, 0, 0, INPUT_SIZE, INPUT_SIZE)

        val floatArray = FloatArray(INPUT_SIZE * INPUT_SIZE * 3)
        var index = 0

        for (pixel in pixels) {
            // Extract RGB channels
            val r = (pixel shr 16) and 0xFF
            val g = (pixel shr 8) and 0xFF
            val b = pixel and 0xFF

            // Normalize to -1 to 1 range: (value - 127.5) / 127.5
            floatArray[index++] = (r - MEAN) / SCALE
            floatArray[index++] = (g - MEAN) / SCALE
            floatArray[index++] = (b - MEAN) / SCALE
        }

        return floatArray
    }

    /**
     * Resize bitmap to target dimensions
     */
    private fun resizeBitmap(bitmap: Bitmap, targetWidth: Int, targetHeight: Int): Bitmap {
        if (bitmap.width == targetWidth && bitmap.height == targetHeight) {
            return bitmap
        }

        // Calculate scale to maintain aspect ratio
        val scale = min(
            targetWidth.toFloat() / bitmap.width,
            targetHeight.toFloat() / bitmap.height
        )

        val scaledWidth = (bitmap.width * scale).toInt()
        val scaledHeight = (bitmap.height * scale).toInt()

        // Create scaled bitmap
        val scaledBitmap = Bitmap.createScaledBitmap(bitmap, scaledWidth, scaledHeight, true)

        // Create final bitmap with padding if needed
        val finalBitmap = Bitmap.createBitmap(targetWidth, targetHeight, Bitmap.Config.RGB_565)
        val canvas = android.graphics.Canvas(finalBitmap)

        // Fill with white background
        canvas.drawColor(android.graphics.Color.WHITE)

        // Draw scaled bitmap centered
        val offsetX = (targetWidth - scaledWidth) / 2f
        val offsetY = (targetHeight - scaledHeight) / 2f
        canvas.drawBitmap(scaledBitmap, offsetX, offsetY, null)

        scaledBitmap.recycle()
        return finalBitmap
    }

    /**
     * Rotate bitmap if needed
     */
    fun rotateBitmap(bitmap: Bitmap, degrees: Int): Bitmap {
        if (degrees == 0) return bitmap

        val matrix = Matrix()
        matrix.postRotate(degrees.toFloat())
        val rotated = Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
        bitmap.recycle()
        return rotated
    }
}
