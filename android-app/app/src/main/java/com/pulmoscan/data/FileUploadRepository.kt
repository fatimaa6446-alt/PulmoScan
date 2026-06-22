package com.pulmoscan.data

import android.net.Uri
import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.storage.OnProgressListener
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.io.File
import java.util.concurrent.TimeUnit

sealed class Result<out T> {
    data class Success<T>(val data: T) : Result<T>()
    data class Error(val exception: Exception) : Result<Nothing>()
    object Loading : Result<Nothing>()
}

interface UploadProgressListener {
    fun onProgress(bytesTransferred: Long, totalBytes: Long)
    fun onSuccess(downloadUrl: String)
    fun onError(exception: Exception)
}

class FileUploadRepository(
    private val storage: FirebaseStorage = FirebaseStorage.getInstance()
) {

    suspend fun uploadXrayImage(
        file: File,
        patientId: String,
        progressListener: UploadProgressListener? = null
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            validateFile(file)
            
            val timestamp = System.currentTimeMillis()
            val storagePath = "scans/$patientId/$timestamp.jpg"
            val fileUri = Uri.fromFile(file)
            
            val uploadTask = storage.reference.child(storagePath)
                .putFile(fileUri)
            
            if (progressListener != null) {
                uploadTask.addOnProgressListener(OnProgressListener { taskSnapshot ->
                    val bytesTransferred = taskSnapshot.bytesTransferred
                    val totalBytes = taskSnapshot.totalByteCount
                    progressListener.onProgress(bytesTransferred, totalBytes)
                })
            }
            
            uploadTask.await()
            
            val downloadUrl = storage.reference.child(storagePath)
                .downloadUrl
                .await()
                .toString()
            
            progressListener?.onSuccess(downloadUrl)
            Result.Success(downloadUrl)
            
        } catch (e: Exception) {
            progressListener?.onError(e)
            Result.Error(Exception("File upload failed: ${e.message}", e))
        }
    }

    suspend fun deleteXrayImage(storagePath: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            if (storagePath.isBlank()) {
                return@withContext Result.Error(Exception("Storage path cannot be empty"))
            }
            
            storage.reference.child(storagePath).delete().await()
            Result.Success(Unit)
            
        } catch (e: Exception) {
            Result.Error(Exception("File deletion failed: ${e.message}", e))
        }
    }

    suspend fun downloadXrayImage(
        storagePath: String,
        outputFile: File
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            if (storagePath.isBlank()) {
                return@withContext Result.Error(Exception("Storage path cannot be empty"))
            }
            
            if (!outputFile.parentFile?.exists()!!) {
                outputFile.parentFile?.mkdirs()
            }
            
            storage.reference.child(storagePath)
                .getFile(outputFile)
                .await()
            
            Result.Success(outputFile.absolutePath)
            
        } catch (e: Exception) {
            Result.Error(Exception("File download failed: ${e.message}", e))
        }
    }

    suspend fun getDownloadUrl(storagePath: String): Result<String> = withContext(Dispatchers.IO) {
        try {
            if (storagePath.isBlank()) {
                return@withContext Result.Error(Exception("Storage path cannot be empty"))
            }
            
            val url = storage.reference.child(storagePath)
                .downloadUrl
                .await()
                .toString()
            
            Result.Success(url)
            
        } catch (e: Exception) {
            Result.Error(Exception("Failed to get download URL: ${e.message}", e))
        }
    }

    suspend fun deleteDirectory(patientId: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            if (patientId.isBlank()) {
                return@withContext Result.Error(Exception("Patient ID cannot be empty"))
            }
            
            val dirPath = "scans/$patientId"
            val listTask = storage.reference.child(dirPath).listAll().await()
            
            for (item in listTask.items) {
                item.delete().await()
            }
            
            Result.Success(Unit)
            
        } catch (e: Exception) {
            Result.Error(Exception("Directory deletion failed: ${e.message}", e))
        }
    }

    private fun validateFile(file: File) {
        if (!file.exists()) {
            throw IllegalArgumentException("File does not exist: ${file.path}")
        }
        
        if (!file.isFile) {
            throw IllegalArgumentException("Path is not a file: ${file.path}")
        }
        
        val supportedFormats = listOf("jpg", "jpeg", "png")
        val extension = file.extension.lowercase()
        if (extension !in supportedFormats) {
            throw IllegalArgumentException("Unsupported file format: $extension. Supported: $supportedFormats")
        }
        
        val maxSizeBytes = 50L * 1024 * 1024 // 50 MB
        if (file.length() > maxSizeBytes) {
            throw IllegalArgumentException("File size exceeds maximum limit of 50MB")
        }
        
        if (file.length() == 0L) {
            throw IllegalArgumentException("File is empty")
        }
    }
}
