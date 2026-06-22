package com.pulmoscan.ai

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF

/**
 * Visualizer for heatmap overlays and annotations
 */
object HeatmapVisualizer {

    /**
     * Add colorbar legend to heatmap image
     */
    fun addColorbar(
        heatmapBitmap: Bitmap,
        legendWidth: Int = 50,
        legendHeight: Int = 200
    ): Bitmap {
        val newWidth = heatmapBitmap.width + legendWidth + 20
        val newHeight = heatmapBitmap.height
        val result = Bitmap.createBitmap(newWidth, newHeight, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(result)

        // Draw white background
        canvas.drawColor(Color.WHITE)

        // Draw original heatmap
        canvas.drawBitmap(heatmapBitmap, 0f, 0f, null)

        // Draw colorbar
        val barLeft = heatmapBitmap.width + 10f
        val barTop = (heatmapBitmap.height - legendHeight) / 2f
        val barRight = barLeft + legendWidth
        val barBottom = barTop + legendHeight

        drawColorbar(canvas, barLeft, barTop, barRight, barBottom)

        // Draw labels
        val paint = Paint().apply {
            color = Color.BLACK
            textSize = 12f
        }

        canvas.drawText("Hot", barRight + 5, barTop, paint)
        canvas.drawText("Cold", barRight + 5, barBottom, paint)

        return result
    }

    /**
     * Draw vertical colorbar
     */
    private fun drawColorbar(
        canvas: Canvas,
        left: Float,
        top: Float,
        right: Float,
        bottom: Float
    ) {
        val height = (bottom - top).toInt()
        val paint = Paint()

        for (i in 0 until height) {
            val ratio = i.toFloat() / height
            val color = getColorForValue(ratio)
            paint.color = color

            canvas.drawLine(
                left,
                top + i,
                right,
                top + i,
                paint
            )
        }

        // Draw border
        paint.color = Color.BLACK
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 2f
        canvas.drawRect(RectF(left, top, right, bottom), paint)
    }

    /**
     * Add region of interest (ROI) annotations
     */
    fun drawROIAnnotations(
        bitmap: Bitmap,
        activationMap: Array<Array<Float>>,
        threshold: Float = 0.6f
    ): Bitmap {
        val result = Bitmap.createBitmap(bitmap)
        val canvas = Canvas(result)
        val paint = Paint().apply {
            color = Color.RED
            style = Paint.Style.STROKE
            strokeWidth = 2f
            isAntiAlias = true
        }

        // Find regions above threshold
        val regions = identifyRegions(activationMap, threshold)

        // Draw bounding boxes for high-activation regions
        for (region in regions) {
            canvas.drawRect(
                region.left.toFloat(),
                region.top.toFloat(),
                region.right.toFloat(),
                region.bottom.toFloat(),
                paint
            )
        }

        return result
    }

    /**
     * Identify connected regions above threshold
     */
    private fun identifyRegions(
        activationMap: Array<Array<Float>>,
        threshold: Float
    ): List<RegionBox> {
        val regions = mutableListOf<RegionBox>()
        val visited = Array(activationMap.size) { BooleanArray(activationMap[0].size) }

        for (y in activationMap.indices) {
            for (x in activationMap[y].indices) {
                if (!visited[y][x] && activationMap[y][x] > threshold) {
                    val region = floodFill(activationMap, visited, x, y, threshold)
                    if (region != null) {
                        regions.add(region)
                    }
                }
            }
        }

        return regions
    }

    /**
     * Flood fill algorithm to find connected regions
     */
    private fun floodFill(
        activationMap: Array<Array<Float>>,
        visited: Array<BooleanArray>,
        startX: Int,
        startY: Int,
        threshold: Float
    ): RegionBox? {
        var minX = startX
        var maxX = startX
        var minY = startY
        var maxY = startY

        val queue = mutableListOf(Pair(startX, startY))
        visited[startY][startX] = true

        while (queue.isNotEmpty()) {
            val (x, y) = queue.removeAt(0)

            minX = kotlin.math.min(minX, x)
            maxX = kotlin.math.max(maxX, x)
            minY = kotlin.math.min(minY, y)
            maxY = kotlin.math.max(maxY, y)

            // Check 4-connected neighbors
            listOf(
                Pair(x + 1, y),
                Pair(x - 1, y),
                Pair(x, y + 1),
                Pair(x, y - 1)
            ).forEach { (nx, ny) ->
                if (nx >= 0 && nx < activationMap[0].size &&
                    ny >= 0 && ny < activationMap.size &&
                    !visited[ny][nx] &&
                    activationMap[ny][nx] > threshold
                ) {
                    visited[ny][nx] = true
                    queue.add(Pair(nx, ny))
                }
            }
        }

        return if (maxX - minX > 5 && maxY - minY > 5) {
            RegionBox(minX, minY, maxX, maxY)
        } else null
    }

    /**
     * Draw feature importance score
     */
    fun drawImportanceScore(
        bitmap: Bitmap,
        score: Float
    ): Bitmap {
        val result = Bitmap.createBitmap(bitmap)
        val canvas = Canvas(result)
        val paint = Paint().apply {
            color = Color.WHITE
            textSize = 24f
            isAntiAlias = true
        }

        val text = "Importance: %.0f%%".format(score * 100)
        val bounds = android.graphics.Rect()
        paint.getTextBounds(text, 0, text.length, bounds)

        // Draw semi-transparent background
        val bgPaint = Paint().apply {
            color = Color.argb(180, 0, 0, 0)
        }
        canvas.drawRect(
            10f,
            10f,
            bounds.width() + 20f,
            bounds.height() + 20f,
            bgPaint
        )

        canvas.drawText(text, 15f, 10f + bounds.height() + 5f, paint)

        return result
    }

    /**
     * Create comparison image (side-by-side)
     */
    fun createComparison(
        original: Bitmap,
        heatmap: Bitmap
    ): Bitmap {
        val width = original.width + heatmap.width + 10
        val height = maxOf(original.height, heatmap.height)
        val result = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(result)

        // Draw white background
        canvas.drawColor(Color.WHITE)

        // Draw original
        canvas.drawBitmap(original, 0f, 0f, null)

        // Draw divider line
        val paint = Paint().apply {
            color = Color.BLACK
            strokeWidth = 2f
        }
        canvas.drawLine(original.width + 5f, 0f, original.width + 5f, height.toFloat(), paint)

        // Draw heatmap
        canvas.drawBitmap(heatmap, (original.width + 10).toFloat(), 0f, null)

        // Draw labels
        paint.color = Color.BLACK
        paint.textSize = 16f
        canvas.drawText("Original", 10f, 30f, paint)
        canvas.drawText("Grad-CAM", (original.width + 20).toFloat(), 30f, paint)

        return result
    }

    /**
     * Get color for heatmap value (same as GradCAMService)
     */
    private fun getColorForValue(value: Float): Int {
        val v = kotlin.math.max(0f, kotlin.math.min(1f, value))

        val (r, g, b) = when {
            v < 0.25f -> {
                val t = v / 0.25f
                Triple((0 + 127 * t).toInt(), (50 + 100 * t).toInt(), 255)
            }
            v < 0.5f -> {
                val t = (v - 0.25f) / 0.25f
                Triple((127 - 127 * t).toInt(), 150, (255 - 100 * t).toInt())
            }
            v < 0.75f -> {
                val t = (v - 0.5f) / 0.25f
                Triple((0 + 255 * t).toInt(), (150 + 105 * t).toInt(), 0)
            }
            else -> {
                val t = (v - 0.75f) / 0.25f
                Triple(255, (255 - 155 * t).toInt(), 0)
            }
        }

        return Color.rgb(r, g, b)
    }

    /**
     * Region box for annotation
     */
    data class RegionBox(
        val left: Int,
        val top: Int,
        val right: Int,
        val bottom: Int
    )
}
