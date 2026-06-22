package com.pulmoscan.services

import android.content.Context
import android.graphics.Bitmap
import androidx.collection.LruCache
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.*
import java.util.concurrent.TimeUnit

interface ICacheManager {
    fun putMemoryCache(key: String, value: Any, ttlMinutes: Long = 30)
    fun getMemoryCache(key: String): Any?
    fun removeMemoryCache(key: String)
    fun clearMemoryCache()

    suspend fun putDiskCache(key: String, value: ByteArray)
    suspend fun getDiskCache(key: String): ByteArray?
    suspend fun removeDiskCache(key: String)
    suspend fun clearDiskCache()

    fun putBitmapCache(key: String, bitmap: Bitmap)
    fun getBitmapCache(key: String): Bitmap?
}

class CacheManager(private val context: Context) : ICacheManager {
    // Memory cache for small objects (using LruCache for automatic eviction)
    private val memoryCache: LruCache<String, CachedValue> = LruCache(maxSize = 10 * 1024 * 1024) // 10MB
    
    // Bitmap cache (using LruCache for automatic memory management)
    private val bitmapCache: LruCache<String, Bitmap> = LruCache(maxSize = 50 * 1024 * 1024) // 50MB
    
    private val diskCacheDir = File(context.cacheDir, "disk_cache")
    
    init {
        if (!diskCacheDir.exists()) {
            diskCacheDir.mkdirs()
        }
    }

    // Data class to store value with TTL
    private data class CachedValue(
        val value: Any,
        val expiryTime: Long = System.currentTimeMillis() + TimeUnit.MINUTES.toMillis(30)
    ) {
        fun isExpired(): Boolean = System.currentTimeMillis() > expiryTime
    }

    override fun putMemoryCache(key: String, value: Any, ttlMinutes: Long) {
        val expiryTime = System.currentTimeMillis() + TimeUnit.MINUTES.toMillis(ttlMinutes)
        memoryCache.put(key, CachedValue(value, expiryTime))
    }

    override fun getMemoryCache(key: String): Any? {
        val cachedValue = memoryCache.get(key)
        return if (cachedValue != null && !cachedValue.isExpired()) {
            cachedValue.value
        } else {
            memoryCache.remove(key)
            null
        }
    }

    override fun removeMemoryCache(key: String) {
        memoryCache.remove(key)
    }

    override fun clearMemoryCache() {
        memoryCache.evictAll()
    }

    override suspend fun putDiskCache(key: String, value: ByteArray) = withContext(Dispatchers.IO) {
        val cacheFile = File(diskCacheDir, sanitizeKey(key))
        try {
            cacheFile.outputStream().use { output ->
                output.write(value)
                output.flush()
            }
        } catch (e: IOException) {
            // Log error
        }
    }

    override suspend fun getDiskCache(key: String): ByteArray? = withContext(Dispatchers.IO) {
        val cacheFile = File(diskCacheDir, sanitizeKey(key))
        return@withContext if (cacheFile.exists()) {
            try {
                cacheFile.inputStream().use { input ->
                    input.readBytes()
                }
            } catch (e: IOException) {
                null
            }
        } else {
            null
        }
    }

    override suspend fun removeDiskCache(key: String) = withContext(Dispatchers.IO) {
        val cacheFile = File(diskCacheDir, sanitizeKey(key))
        cacheFile.delete()
    }

    override suspend fun clearDiskCache() = withContext(Dispatchers.IO) {
        diskCacheDir.deleteRecursively()
        diskCacheDir.mkdirs()
    }

    override fun putBitmapCache(key: String, bitmap: Bitmap) {
        bitmapCache.put(key, bitmap)
    }

    override fun getBitmapCache(key: String): Bitmap? {
        return bitmapCache.get(key)
    }

    // Utility function to sanitize cache key for file system
    private fun sanitizeKey(key: String): String {
        return key.replace("[^a-zA-Z0-9._-]".toRegex(), "_")
    }

    // Cache statistics
    fun getCacheStats(): CacheStats {
        return CacheStats(
            memoryCacheSize = memoryCache.size(),
            memoryHitCount = memoryCache.hitCount(),
            memoryMissCount = memoryCache.missCount(),
            bitmapCacheSize = bitmapCache.size(),
            diskCacheSize = diskCacheDir.listFiles()?.sumOf { it.length() } ?: 0L
        )
    }

    // Evict least recently used items
    fun evictMemoryCache(percentage: Float = 0.25f) {
        val itemsToRemove = (memoryCache.size() * percentage).toInt()
        // LruCache automatically handles this, but we can trigger it
        memoryCache.evictAll()
    }

    data class CacheStats(
        val memoryCacheSize: Int,
        val memoryHitCount: Int,
        val memoryMissCount: Int,
        val bitmapCacheSize: Int,
        val diskCacheSize: Long
    )
}
