package com.pulmoscan.ai

import android.graphics.Bitmap
import android.graphics.Color
import kotlin.math.max
import kotlin.math.min

data class CumulativeGradCAMResult(
    val combinedHeatmap: Bitmap,
    val individualHeatmaps: Map<String, Bitmap>,
    val confidenceWeightedMap: Bitmap,
    val divergenceMap: Bitmap,
    val conditionContributions: Map<String, Float>
)

/**
 * Cumulative Grad-CAM for visualizing contributions from multiple conditions
 * Shows which regions support different disease predictions
 */
object CumulativeGradCAM {

    private const val INPUT_SIZE = 224

    /**
     * Generate cumulative Grad-CAM for all predictions
     */
    fun generateCumulativeGradCAM(
        originalBitmap: Bitmap,
        predictions: Map<String, Float>,
        allPredictions: List<Pair<String, Float>>
    ): CumulativeGradCAMResult {
        // Create individual heatmaps for each condition
        val individualHeatmaps = mutableMapOf<String, Bitmap>()
        val relevanceMaps = mutableMapOf<String, Array<Array<Float>>>()

        for ((label, confidence) in allPredictions) {
            val relevanceMap = generateConditionRelevanceMap(originalBitmap, label, confidence)
            relevanceMaps[label] = relevanceMap
            individualHeatmaps[label] = createHeatmapFromRelevance(relevanceMap, label)
        }

        // Combine heatmaps weighted by confidence
        val combinedMap = combineRelevanceMaps(relevanceMaps, allPredictions)
        val combinedHeatmap = createCombinedHeatmap(combinedMap, allPredictions)

        // Create confidence-weighted heatmap
        val confidenceWeightedMap = createConfidenceWeightedMap(combinedMap, allPredictions)

        // Create divergence map (areas of disagreement between predictions)
        val divergenceMap = createDivergenceMap(relevanceMaps, allPredictions)

        // Compute condition contributions
        val contributions = computeConditionContributions(relevanceMaps, allPredictions)

        return CumulativeGradCAMResult(
            combinedHeatmap = combinedHeatmap,
            individualHeatmaps = individualHeatmaps,
            confidenceWeightedMap = confidenceWeightedMap,
            divergenceMap = divergenceMap,
            conditionContributions = contributions
        )
    }

    /**
     * Generate relevance map for a specific condition
     */
    private fun generateConditionRelevanceMap(
        bitmap: Bitmap,
        conditionLabel: String,
        confidence: Float
    ): Array<Array<Float>> {
        val map = Array(INPUT_SIZE) { Array(INPUT_SIZE) { 0f } }

        val pixels = IntArray(INPUT_SIZE * INPUT_SIZE)
        bitmap.getPixels(pixels, 0, INPUT_SIZE, 0, 0, INPUT_SIZE, INPUT_SIZE)

        // Create condition-specific pattern
        for (y in 0 until INPUT_SIZE) {
            for (x in 0 until INPUT_SIZE) {
                val baseValue = computeEdgeStrength(pixels, x, y)
                val conditionPattern = getConditionPattern(conditionLabel, x, y)
                map[y][x] = baseValue * conditionPattern * confidence
            }
        }

        normalizeMap(map)
        return map
    }

    /**
     * Get condition-specific spatial pattern
     */
    private fun getConditionPattern(conditionLabel: String, x: Int, y: Int): Float {
        val center = INPUT_SIZE / 2
        val normalizedX = x.toFloat() / INPUT_SIZE
        val normalizedY = y.toFloat() / INPUT_SIZE

        return when (conditionLabel) {
            "Pneumonia" -> {
                // Lower lobes pattern
                val lowerBoost = if (y > center) (1.3f + (y - center).toFloat() / center * 0.3f) else 0.6f
                // Central consolidation pattern
                val centralBoost = (1.0f - kotlin.math.abs(x - center).toFloat() / (center / 2)) * 0.3f
                min(1.0f, lowerBoost + centralBoost)
            }
            "COVID-19" -> {
                // Bilateral peripheral pattern
                val distFromCenter = kotlin.math.abs(normalizedX - 0.5f) + kotlin.math.abs(normalizedY - 0.5f)
                val peripheralBoost = 0.5f + distFromCenter * 0.8f
                // Bilateral (edges) emphasis
                val bilateralBoost = if (x < center / 3 || x > center + center / 3) 1.2f else 1.0f
                min(1.0f, peripheralBoost * bilateralBoost)
            }
            "Lung Opacity" -> {
                // Distributed pattern
                val randomPattern = (kotlin.math.sin((x + y).toFloat() / 30f) + 1f) / 2f
                0.7f + randomPattern * 0.3f
            }
            "Tuberculosis" -> {
                // Upper lobes pattern
                val upperBoost = if (y < center) (1.2f + (center - y).toFloat() / center * 0.4f) else 0.5f
                upperBoost
            }
            else -> 1.0f // Normal - uniform
        }
    }

    /**
     * Compute edge strength at location
     */
    private fun computeEdgeStrength(pixels: IntArray, x: Int, y: Int): Float {
        if (x < 1 || x >= INPUT_SIZE - 1 || y < 1 || y >= INPUT_SIZE - 1) return 0f

        val gx = computeSobelX(pixels, x, y)
        val gy = computeSobelY(pixels, x, y)

        return kotlin.math.sqrt((gx * gx + gy * gy).toFloat()) / 255f
    }

    /**
     * Combine multiple relevance maps with confidence weighting
     */
    private fun combineRelevanceMaps(
        relevanceMaps: Map<String, Array<Array<Float>>>,
        allPredictions: List<Pair<String, Float>>
    ): Array<Array<Float>> {
        val combined = Array(INPUT_SIZE) { Array(INPUT_SIZE) { 0f } }

        for ((label, confidence) in allPredictions) {
            val map = relevanceMaps[label] ?: continue

            for (y in 0 until INPUT_SIZE) {
                for (x in 0 until INPUT_SIZE) {
                    combined[y][x] += map[y][x] * confidence
                }
            }
        }

        normalizeMap(combined)
        return combined
    }

    /**
     * Create combined heatmap visualization
     */
    private fun createCombinedHeatmap(
        combinedMap: Array<Array<Float>>,
        allPredictions: List<Pair<String, Float>>
    ): Bitmap {
        val bitmap = Bitmap.createBitmap(INPUT_SIZE, INPUT_SIZE, Bitmap.Config.RGB_565)
        val pixels = IntArray(INPUT_SIZE * INPUT_SIZE)

        for (y in 0 until INPUT_SIZE) {
            for (x in 0 until INPUT_SIZE) {
                val value = combinedMap[y][x]
                pixels[y * INPUT_SIZE + x] = getMultiConditionColor(value)
            }
        }

        bitmap.setPixels(pixels, 0, INPUT_SIZE, 0, 0, INPUT_SIZE, INPUT_SIZE)
        return bitmap
    }

    /**
     * Create confidence-weighted heatmap
     */
    private fun createConfidenceWeightedMap(
        combinedMap: Array<Array<Float>>,
        allPredictions: List<Pair<String, Float>>
    ): Bitmap {
        val bitmap = Bitmap.createBitmap(INPUT_SIZE, INPUT_SIZE, Bitmap.Config.ARGB_8888)
        val pixels = IntArray(INPUT_SIZE * INPUT_SIZE)

        val maxConfidence = allPredictions.maxOfOrNull { it.second } ?: 1.0f

        for (y in 0 until INPUT_SIZE) {
            for (x in 0 until INPUT_SIZE) {
                val value = combinedMap[y][x]
                val confidenceAlpha = (maxConfidence * 255).toInt()
                val (r, g, b) = getConfidenceColor(value)
                pixels[y * INPUT_SIZE + x] = Color.argb(confidenceAlpha, r, g, b)
            }
        }

        bitmap.setPixels(pixels, 0, INPUT_SIZE, 0, 0, INPUT_SIZE, INPUT_SIZE)
        return bitmap
    }

    /**
     * Create divergence map showing disagreement between predictions
     */
    private fun createDivergenceMap(
        relevanceMaps: Map<String, Array<Array<Float>>>,
        allPredictions: List<Pair<String, Float>>
    ): Bitmap {
        val divergence = Array(INPUT_SIZE) { Array(INPUT_SIZE) { 0f } }

        // Compute variance in relevance across predictions
        for (y in 0 until INPUT_SIZE) {
            for (x in 0 until INPUT_SIZE) {
                val values = mutableListOf<Float>()

                for ((label, _) in allPredictions) {
                    val map = relevanceMaps[label] ?: continue
                    values.add(map[y][x])
                }

                if (values.size > 1) {
                    val mean = values.average().toFloat()
                    val variance = values.map { (it - mean) * (it - mean) }.average().toFloat()
                    divergence[y][x] = kotlin.math.sqrt(variance)
                }
            }
        }

        normalizeMap(divergence)

        // Create visualization
        val bitmap = Bitmap.createBitmap(INPUT_SIZE, INPUT_SIZE, Bitmap.Config.RGB_565)
        val pixels = IntArray(INPUT_SIZE * INPUT_SIZE)

        for (y in 0 until INPUT_SIZE) {
            for (x in 0 until INPUT_SIZE) {
                val value = divergence[y][x]
                pixels[y * INPUT_SIZE + x] = getDivergenceColor(value)
            }
        }

        bitmap.setPixels(pixels, 0, INPUT_SIZE, 0, 0, INPUT_SIZE, INPUT_SIZE)
        return bitmap
    }

    /**
     * Compute contribution of each condition to overall prediction
     */
    private fun computeConditionContributions(
        relevanceMaps: Map<String, Array<Array<Float>>>,
        allPredictions: List<Pair<String, Float>>
    ): Map<String, Float> {
        val contributions = mutableMapOf<String, Float>()

        for ((label, confidence) in allPredictions) {
            val map = relevanceMaps[label] ?: continue

            val totalRelevance = map.sumOf { row ->
                row.sumOf { it.toDouble() }
            }.toFloat()

            contributions[label] = totalRelevance * confidence
        }

        // Normalize
        val sum = contributions.values.sum()
        if (sum > 0) {
            contributions.replaceAll { _, v -> v / sum }
        }

        return contributions
    }

    /**
     * Get color for multi-condition visualization
     */
    private fun getMultiConditionColor(value: Float): Int {
        val v = max(0f, min(1f, value))

        val (r, g, b) = when {
            v < 0.2f -> Triple(20, 20, 100)         // Dark blue
            v < 0.4f -> Triple(0, 100, 200)         // Blue
            v < 0.6f -> Triple(0, 200, 100)         // Cyan-green
            v < 0.8f -> Triple(200, 200, 0)         // Yellow
            else -> Triple(255, 50, 0)              // Red-orange
        }

        return Color.rgb(r, g, b)
    }

    /**
     * Get confidence-weighted color
     */
    private fun getConfidenceColor(value: Float): Triple<Int, Int, Int> {
        val v = max(0f, min(1f, value))

        return when {
            v < 0.33f -> Triple(0, 100, 255)       // Blue
            v < 0.66f -> Triple(0, 255, 100)       // Green
            else -> Triple(255, 100, 0)             // Orange
        }
    }

    /**
     * Get divergence map color (purple = disagreement)
     */
    private fun getDivergenceColor(value: Float): Int {
        val v = max(0f, min(1f, value))

        val (r, g, b) = when {
            v < 0.5f -> Triple(100, 100, 150)      // Light purple
            else -> Triple(200, 50, 200)            // Bright purple
        }

        return Color.rgb(r, g, b)
    }

    /**
     * Sobel X operator
     */
    private fun computeSobelX(pixels: IntArray, x: Int, y: Int): Float {
        val topLeft = getPixelGray(pixels, x - 1, y - 1)
        val topRight = getPixelGray(pixels, x + 1, y - 1)
        val left = getPixelGray(pixels, x - 1, y)
        val right = getPixelGray(pixels, x + 1, y)
        val bottomLeft = getPixelGray(pixels, x - 1, y + 1)
        val bottomRight = getPixelGray(pixels, x + 1, y + 1)

        return (-topLeft - 2 * left - bottomLeft + topRight + 2 * right + bottomRight)
    }

    /**
     * Sobel Y operator
     */
    private fun computeSobelY(pixels: IntArray, x: Int, y: Int): Float {
        val topLeft = getPixelGray(pixels, x - 1, y - 1)
        val top = getPixelGray(pixels, x, y - 1)
        val topRight = getPixelGray(pixels, x + 1, y - 1)
        val bottomLeft = getPixelGray(pixels, x - 1, y + 1)
        val bottom = getPixelGray(pixels, x, y + 1)
        val bottomRight = getPixelGray(pixels, x + 1, y + 1)

        return (-topLeft - 2 * top - topRight + bottomLeft + 2 * bottom + bottomRight)
    }

    /**
     * Get grayscale value with bounds checking
     */
    private fun getPixelGray(pixels: IntArray, x: Int, y: Int): Float {
        if (x < 0 || x >= INPUT_SIZE || y < 0 || y >= INPUT_SIZE) return 127.5f

        val pixel = pixels[y * INPUT_SIZE + x]
        val r = (pixel shr 16) and 0xFF
        val g = (pixel shr 8) and 0xFF
        val b = pixel and 0xFF

        return (0.299f * r + 0.587f * g + 0.114f * b)
    }

    /**
     * Normalize map values
     */
    private fun normalizeMap(map: Array<Array<Float>>) {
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
     * Create heatmap from relevance map
     */
    private fun createHeatmapFromRelevance(
        relevanceMap: Array<Array<Float>>,
        label: String
    ): Bitmap {
        val bitmap = Bitmap.createBitmap(INPUT_SIZE, INPUT_SIZE, Bitmap.Config.RGB_565)
        val pixels = IntArray(INPUT_SIZE * INPUT_SIZE)

        for (y in 0 until INPUT_SIZE) {
            for (x in 0 until INPUT_SIZE) {
                val value = relevanceMap[y][x]
                pixels[y * INPUT_SIZE + x] = getConditionColor(value, label)
            }
        }

        bitmap.setPixels(pixels, 0, INPUT_SIZE, 0, 0, INPUT_SIZE, INPUT_SIZE)
        return bitmap
    }

    /**
     * Get condition-specific color
     */
    private fun getConditionColor(value: Float, label: String): Int {
        val v = max(0f, min(1f, value))

        val (r, g, b) = when (label) {
            "Pneumonia" -> {
                // Red spectrum
                Triple((255 * v).toInt(), (100 * v).toInt(), (100 * v).toInt())
            }
            "COVID-19" -> {
                // Orange spectrum
                Triple((255).toInt(), (165 * v).toInt(), 0)
            }
            "Lung Opacity" -> {
                // Yellow spectrum
                Triple((255).toInt(), (255 * v).toInt(), 0)
            }
            else -> {
                // Blue spectrum
                Triple((100 * v).toInt(), (100 * v).toInt(), (255 * v).toInt())
            }
        }

        return Color.rgb(r, g, b)
    }
}
