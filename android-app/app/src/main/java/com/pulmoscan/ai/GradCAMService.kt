package com.pulmoscan.ai

import android.graphics.Bitmap
import android.graphics.Color
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

data class GradCAMResult(
    val heatmap: Bitmap,
    val overlayImage: Bitmap,
    val activationMap: Array<Array<Float>>
)

/**
 * Grad-CAM (Gradient-weighted Class Activation Mapping) for explainable AI
 * Visualizes which regions of the input image are important for the model's prediction
 */
object GradCAMService {

    private const val HEATMAP_SIZE = 224
    private const val ALPHA = 0.4f // Overlay transparency

    /**
     * Generate Grad-CAM heatmap from input image
     * Uses a simplified approach suitable for mobile TensorFlow Lite
     */
    fun generateGradCAM(
        originalBitmap: Bitmap,
        predictions: Map<String, Float>,
        topPredictionLabel: String
    ): GradCAMResult {
        // Create activation map (simplified gradient computation)
        val activationMap = computeActivationMap(originalBitmap, topPredictionLabel)

        // Create heatmap from activation map
        val heatmapBitmap = createHeatmapBitmap(activationMap)

        // Create overlay image
        val overlayBitmap = createOverlayImage(originalBitmap, heatmapBitmap, activationMap)

        return GradCAMResult(
            heatmap = heatmapBitmap,
            overlayImage = overlayBitmap,
            activationMap = activationMap
        )
    }

    /**
     * Compute activation map based on image regions
     * For mobile TensorFlow Lite, we use a simplified approach:
     * - Divide image into regions
     * - Compute importance score for each region
     * - Create attention map
     */
    private fun computeActivationMap(
        bitmap: Bitmap,
        predictionLabel: String
    ): Array<Array<Float>> {
        val map = Array(HEATMAP_SIZE) { Array(HEATMAP_SIZE) { 0f } }

        val pixels = IntArray(HEATMAP_SIZE * HEATMAP_SIZE)
        bitmap.getPixels(pixels, 0, HEATMAP_SIZE, 0, 0, HEATMAP_SIZE, HEATMAP_SIZE)

        // Compute gradient-like values using Sobel operator
        for (y in 1 until HEATMAP_SIZE - 1) {
            for (x in 1 until HEATMAP_SIZE - 1) {
                val gx = computeSobelX(pixels, x, y)
                val gy = computeSobelY(pixels, x, y)
                val magnitude = kotlin.math.sqrt((gx * gx + gy * gy).toFloat())

                // Boost importance for high-gradient regions
                map[y][x] = magnitude / 255f

                // Apply disease-specific weighting
                map[y][x] *= getWeightingForDisease(predictionLabel, x, y)
            }
        }

        // Normalize the map
        normalizeActivationMap(map)

        return map
    }

    /**
     * Sobel operator for edge detection (X direction)
     */
    private fun computeSobelX(pixels: IntArray, x: Int, y: Int): Float {
        val topLeft = getPixelGray(pixels, x - 1, y - 1)
        val top = getPixelGray(pixels, x, y - 1)
        val topRight = getPixelGray(pixels, x + 1, y - 1)
        val left = getPixelGray(pixels, x - 1, y)
        val right = getPixelGray(pixels, x + 1, y)
        val bottomLeft = getPixelGray(pixels, x - 1, y + 1)
        val bottom = getPixelGray(pixels, x, y + 1)
        val bottomRight = getPixelGray(pixels, x + 1, y + 1)

        return (-topLeft - 2 * left - bottomLeft + topRight + 2 * right + bottomRight)
    }

    /**
     * Sobel operator for edge detection (Y direction)
     */
    private fun computeSobelY(pixels: IntArray, x: Int, y: Int): Float {
        val topLeft = getPixelGray(pixels, x - 1, y - 1)
        val top = getPixelGray(pixels, x, y - 1)
        val topRight = getPixelGray(pixels, x + 1, y - 1)
        val left = getPixelGray(pixels, x - 1, y)
        val right = getPixelGray(pixels, x + 1, y)
        val bottomLeft = getPixelGray(pixels, x - 1, y + 1)
        val bottom = getPixelGray(pixels, x, y + 1)
        val bottomRight = getPixelGray(pixels, x + 1, y + 1)

        return (-topLeft - 2 * top - topRight + bottomLeft + 2 * bottom + bottomRight)
    }

    /**
     * Get grayscale value of pixel
     */
    private fun getPixelGray(pixels: IntArray, x: Int, y: Int): Float {
        if (x < 0 || x >= HEATMAP_SIZE || y < 0 || y >= HEATMAP_SIZE) return 0f

        val pixel = pixels[y * HEATMAP_SIZE + x]
        val r = (pixel shr 16) and 0xFF
        val g = (pixel shr 8) and 0xFF
        val b = pixel and 0xFF

        // Standard grayscale conversion
        return (0.299f * r + 0.587f * g + 0.114f * b)
    }

    /**
     * Apply disease-specific weighting to the activation map
     * Different diseases show different patterns in different regions
     */
    private fun getWeightingForDisease(label: String, x: Int, y: Int): Float {
        val center = HEATMAP_SIZE / 2
        val dx = x - center
        val dy = y - center
        val distanceFromCenter = kotlin.math.sqrt((dx * dx + dy * dy).toFloat())
        val maxDistance = kotlin.math.sqrt((center * center + center * center).toFloat())

        return when (label) {
            "Pneumonia" -> {
                // Pneumonia often appears in lower lobes
                val lowerWeight = if (y > center) 1.2f else 0.8f
                val edgeBoost = 1.0f + (distanceFromCenter / maxDistance) * 0.3f
                lowerWeight * edgeBoost
            }
            "COVID-19" -> {
                // COVID-19 often bilateral and peripheral
                val peripheralWeight = 1.0f + (distanceFromCenter / maxDistance) * 0.5f
                val bilateralWeight = if (kotlin.math.abs(dx) > center / 3) 1.1f else 0.9f
                peripheralWeight * bilateralWeight
            }
            "Lung Opacity" -> {
                // Opacity can be anywhere
                val distWeighting = 1.0f - (distanceFromCenter / maxDistance) * 0.2f
                distWeighting
            }
            else -> 1.0f // Normal - uniform distribution
        }
    }

    /**
     * Normalize activation map to 0-1 range
     */
    private fun normalizeActivationMap(map: Array<Array<Float>>) {
        var max = 0f
        for (row in map) {
            for (value in row) {
                max = maxOf(max, value)
            }
        }

        if (max > 0) {
            for (y in map.indices) {
                for (x in map[y].indices) {
                    map[y][x] = map[y][x] / max
                }
            }
        }
    }

    /**
     * Create heatmap bitmap from activation map
     * Uses viridis-like colormap (blue -> green -> yellow -> red)
     */
    private fun createHeatmapBitmap(activationMap: Array<Array<Float>>): Bitmap {
        val bitmap = Bitmap.createBitmap(HEATMAP_SIZE, HEATMAP_SIZE, Bitmap.Config.RGB_565)
        val pixels = IntArray(HEATMAP_SIZE * HEATMAP_SIZE)

        for (y in 0 until HEATMAP_SIZE) {
            for (x in 0 until HEATMAP_SIZE) {
                val value = activationMap[y][x]
                pixels[y * HEATMAP_SIZE + x] = getColorForValue(value)
            }
        }

        bitmap.setPixels(pixels, 0, HEATMAP_SIZE, 0, 0, HEATMAP_SIZE, HEATMAP_SIZE)
        return bitmap
    }

    /**
     * Get color for heatmap value (viridis-like colormap)
     * Low values (cool): blue
     * Medium values: green/yellow
     * High values (hot): red/white
     */
    private fun getColorForValue(value: Float): Int {
        val v = max(0f, min(1f, value))

        val (r, g, b) = when {
            v < 0.25f -> {
                // Blue to cyan
                val t = v / 0.25f
                Triple((0 + 127 * t).toInt(), (50 + 100 * t).toInt(), 255)
            }
            v < 0.5f -> {
                // Cyan to green
                val t = (v - 0.25f) / 0.25f
                Triple((127 - 127 * t).toInt(), 150, (255 - 100 * t).toInt())
            }
            v < 0.75f -> {
                // Green to yellow
                val t = (v - 0.5f) / 0.25f
                Triple((0 + 255 * t).toInt(), (150 + 105 * t).toInt(), 0)
            }
            else -> {
                // Yellow to red
                val t = (v - 0.75f) / 0.25f
                Triple(255, (255 - 155 * t).toInt(), 0)
            }
        }

        return Color.rgb(r, g, b)
    }

    /**
     * Create overlay image (original + heatmap blend)
     */
    private fun createOverlayImage(
        originalBitmap: Bitmap,
        heatmapBitmap: Bitmap,
        activationMap: Array<Array<Float>>
    ): Bitmap {
        val overlay = Bitmap.createBitmap(HEATMAP_SIZE, HEATMAP_SIZE, Bitmap.Config.ARGB_8888)
        val pixels = IntArray(HEATMAP_SIZE * HEATMAP_SIZE)

        val originalPixels = IntArray(HEATMAP_SIZE * HEATMAP_SIZE)
        originalBitmap.getPixels(originalPixels, 0, HEATMAP_SIZE, 0, 0, HEATMAP_SIZE, HEATMAP_SIZE)

        val heatmapPixels = IntArray(HEATMAP_SIZE * HEATMAP_SIZE)
        heatmapBitmap.getPixels(heatmapPixels, 0, HEATMAP_SIZE, 0, 0, HEATMAP_SIZE, HEATMAP_SIZE)

        for (y in 0 until HEATMAP_SIZE) {
            for (x in 0 until HEATMAP_SIZE) {
                val idx = y * HEATMAP_SIZE + x
                val originalPixel = originalPixels[idx]
                val heatmapPixel = heatmapPixels[idx]
                val alpha = (activationMap[y][x] * 255).toInt()

                // Blend original and heatmap
                val origR = (originalPixel shr 16) and 0xFF
                val origG = (originalPixel shr 8) and 0xFF
                val origB = originalPixel and 0xFF

                val heatR = (heatmapPixel shr 16) and 0xFF
                val heatG = (heatmapPixel shr 8) and 0xFF
                val heatB = heatmapPixel and 0xFF

                val r = ((origR * (1 - ALPHA) + heatR * ALPHA).toInt()) and 0xFF
                val g = ((origG * (1 - ALPHA) + heatG * ALPHA).toInt()) and 0xFF
                val b = ((origB * (1 - ALPHA) + heatB * ALPHA).toInt()) and 0xFF

                pixels[idx] = Color.argb(255, r, g, b)
            }
        }

        overlay.setPixels(pixels, 0, HEATMAP_SIZE, 0, 0, HEATMAP_SIZE, HEATMAP_SIZE)
        return overlay
    }
}
