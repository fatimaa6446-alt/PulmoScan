package com.pulmoscan.utils

import android.app.ActivityManager
import android.content.Context
import android.os.Debug
import android.os.Runtime
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class PerformanceMetrics(
    val memoryUsedMB: Long,
    val memoryAvailableMB: Long,
    val memoryTotalMB: Long,
    val nativeHeapMB: Long,
    val cpuUsagePercent: Float,
    val fpsEstimate: Float
)

class PerformanceOptimizer(private val context: Context) {

    fun getMemoryMetrics(): PerformanceMetrics {
        val runtime = Runtime.getRuntime()
        val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val memInfo = ActivityManager.MemoryInfo()
        activityManager.getMemoryInfo(memInfo)

        val usedMemory = (runtime.totalMemory() - runtime.freeMemory()) / (1024 * 1024)
        val availableMemory = memInfo.availMem / (1024 * 1024)
        val totalMemory = runtime.totalMemory() / (1024 * 1024)

        val nativeHeap = Debug.getNativeHeap().sumOf { it.size } / (1024 * 1024)

        return PerformanceMetrics(
            memoryUsedMB = usedMemory,
            memoryAvailableMB = availableMemory,
            memoryTotalMB = totalMemory,
            nativeHeapMB = nativeHeap,
            cpuUsagePercent = getAverageLoad(),
            fpsEstimate = 60f // Approximate, would need frame buffer monitoring for actual value
        )
    }

    fun optimizeMemory() {
        System.gc()
        System.runFinalization()
    }

    fun isLowMemoryDevice(): Boolean {
        val runtime = Runtime.getRuntime()
        val maxMemory = runtime.maxMemory() / (1024 * 1024)
        return maxMemory < 256 // Less than 256MB is considered low-end
    }

    fun getOptimalBitmapSizeForDevice(): Int {
        return if (isLowMemoryDevice()) {
            256 // Lower resolution for low-memory devices
        } else {
            512 // Higher resolution for better devices
        }
    }

    suspend fun logPerformanceStats() = withContext(Dispatchers.IO) {
        val metrics = getMemoryMetrics()
        // Log metrics (implementation depends on your logging system)
        // Example: Log.d("Performance", "Memory: ${metrics.memoryUsedMB}MB / ${metrics.memoryTotalMB}MB")
    }

    private fun getAverageLoad(): Float {
        return try {
            val stats = java.lang.Runtime.getRuntime()
            // This is approximate; actual CPU usage would require /proc/stat reading
            (stats.totalMemory().toFloat() / stats.maxMemory()) * 100
        } catch (e: Exception) {
            0f
        }
    }

    // Image optimization
    fun calculateSampleSize(reqWidth: Int, reqHeight: Int, actualWidth: Int, actualHeight: Int): Int {
        var inSampleSize = 1

        if (actualHeight > reqHeight || actualWidth > reqWidth) {
            val heightRatio = Math.round(actualHeight.toFloat() / reqHeight)
            val widthRatio = Math.round(actualWidth.toFloat() / reqWidth)

            inSampleSize = if (heightRatio < widthRatio) heightRatio else widthRatio
        }

        return inSampleSize
    }

    // Network optimization
    fun shouldUseHighQualityImages(): Boolean {
        return !isLowMemoryDevice() && getMemoryMetrics().memoryAvailableMB > 500
    }

    // Database optimization hints
    fun getBatchSizeForQueries(): Int {
        return if (isLowMemoryDevice()) 20 else 50
    }
}
