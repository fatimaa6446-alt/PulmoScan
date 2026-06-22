package com.pulmoscan.data

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.pulmoscan.data.models.ScanRecord
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

class ScanRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {

    companion object {
        private const val SCANS_COLLECTION = "scans"
    }

    suspend fun saveScan(scan: ScanRecord): Result<String> = withContext(Dispatchers.IO) {
        try {
            validateScanRecord(scan)
            
            val documentRef = if (scan.id.isBlank()) {
                firestore.collection(SCANS_COLLECTION).document()
            } else {
                firestore.collection(SCANS_COLLECTION).document(scan.id)
            }
            
            val updatedScan = scan.copy(id = documentRef.id)
            documentRef.set(updatedScan).await()
            
            Result.Success(documentRef.id)
        } catch (e: Exception) {
            Result.Error(Exception("Failed to save scan: ${e.message}", e))
        }
    }

    suspend fun getScan(scanId: String): Result<ScanRecord> = withContext(Dispatchers.IO) {
        try {
            validateScanId(scanId)
            
            val snapshot = firestore.collection(SCANS_COLLECTION)
                .document(scanId)
                .get()
                .await()
            
            val scan = snapshot.toObject(ScanRecord::class.java)
            
            if (scan != null) {
                Result.Success(scan)
            } else {
                Result.Error(Exception("Scan not found for ID: $scanId"))
            }
        } catch (e: Exception) {
            Result.Error(Exception("Failed to retrieve scan: ${e.message}", e))
        }
    }

    suspend fun getPatientScans(patientId: String): Result<List<ScanRecord>> = withContext(Dispatchers.IO) {
        try {
            validatePatientId(patientId)
            
            val querySnapshot = firestore.collection(SCANS_COLLECTION)
                .whereEqualTo("patientId", patientId)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .await()
            
            val scans = querySnapshot.toObjects(ScanRecord::class.java)
            Result.Success(scans)
        } catch (e: Exception) {
            Result.Error(Exception("Failed to retrieve patient scans: ${e.message}", e))
        }
    }

    suspend fun getDoctorScans(doctorId: String): Result<List<ScanRecord>> = withContext(Dispatchers.IO) {
        try {
            validateDoctorId(doctorId)
            
            val querySnapshot = firestore.collection(SCANS_COLLECTION)
                .whereEqualTo("doctorId", doctorId)
                .orderBy("updatedAt", Query.Direction.DESCENDING)
                .get()
                .await()
            
            val scans = querySnapshot.toObjects(ScanRecord::class.java)
            Result.Success(scans)
        } catch (e: Exception) {
            Result.Error(Exception("Failed to retrieve doctor scans: ${e.message}", e))
        }
    }

    suspend fun updateScanStatus(scanId: String, status: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            validateScanId(scanId)
            validateStatus(status)
            
            firestore.collection(SCANS_COLLECTION)
                .document(scanId)
                .update(
                    mapOf(
                        "status" to status,
                        "updatedAt" to System.currentTimeMillis()
                    )
                )
                .await()
            
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(Exception("Failed to update scan status: ${e.message}", e))
        }
    }

    suspend fun assignDoctorToScan(scanId: String, doctorId: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            validateScanId(scanId)
            validateDoctorId(doctorId)
            
            firestore.collection(SCANS_COLLECTION)
                .document(scanId)
                .update(
                    mapOf(
                        "doctorId" to doctorId,
                        "status" to "assigned",
                        "updatedAt" to System.currentTimeMillis()
                    )
                )
                .await()
            
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(Exception("Failed to assign doctor to scan: ${e.message}", e))
        }
    }

    suspend fun addDoctorNotes(scanId: String, notes: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            validateScanId(scanId)
            if (notes.isBlank()) {
                return@withContext Result.Error(Exception("Notes cannot be blank"))
            }
            
            val currentTimestamp = System.currentTimeMillis()
            val snapshot = firestore.collection(SCANS_COLLECTION)
                .document(scanId)
                .get()
                .await()
            
            val currentNotes = snapshot.getString("doctorNotes") ?: ""
            val updatedNotes = if (currentNotes.isBlank()) notes else "$currentNotes\n\n---\n$notes"
            
            firestore.collection(SCANS_COLLECTION)
                .document(scanId)
                .update(
                    mapOf(
                        "doctorNotes" to updatedNotes,
                        "updatedAt" to currentTimestamp
                    )
                )
                .await()
            
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(Exception("Failed to add doctor notes: ${e.message}", e))
        }
    }

    suspend fun getRecentScans(limit: Long = 20): Result<List<ScanRecord>> = withContext(Dispatchers.IO) {
        try {
            val querySnapshot = firestore.collection(SCANS_COLLECTION)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(limit)
                .get()
                .await()
            
            val scans = querySnapshot.toObjects(ScanRecord::class.java)
            Result.Success(scans)
        } catch (e: Exception) {
            Result.Error(Exception("Failed to retrieve recent scans: ${e.message}", e))
        }
    }

    suspend fun getScansByStatus(status: String): Result<List<ScanRecord>> = withContext(Dispatchers.IO) {
        try {
            validateStatus(status)
            
            val querySnapshot = firestore.collection(SCANS_COLLECTION)
                .whereEqualTo("status", status)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .await()
            
            val scans = querySnapshot.toObjects(ScanRecord::class.java)
            Result.Success(scans)
        } catch (e: Exception) {
            Result.Error(Exception("Failed to retrieve scans by status: ${e.message}", e))
        }
    }

    suspend fun deleteScan(scanId: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            validateScanId(scanId)
            
            firestore.collection(SCANS_COLLECTION)
                .document(scanId)
                .delete()
                .await()
            
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(Exception("Failed to delete scan: ${e.message}", e))
        }
    }

    suspend fun updateScanImageUrl(scanId: String, newImageUrl: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            validateScanId(scanId)
            if (newImageUrl.isBlank()) {
                return@withContext Result.Error(Exception("Image URL cannot be blank"))
            }
            
            firestore.collection(SCANS_COLLECTION)
                .document(scanId)
                .update("imageUrl", newImageUrl)
                .await()
            
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(Exception("Failed to update scan image URL: ${e.message}", e))
        }
    }

    suspend fun getDoctorScansByStatus(doctorId: String, status: String): Result<List<ScanRecord>> = withContext(Dispatchers.IO) {
        try {
            validateDoctorId(doctorId)
            validateStatus(status)
            
            val querySnapshot = firestore.collection(SCANS_COLLECTION)
                .whereEqualTo("doctorId", doctorId)
                .whereEqualTo("status", status)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .await()
            
            val scans = querySnapshot.toObjects(ScanRecord::class.java)
            Result.Success(scans)
        } catch (e: Exception) {
            Result.Error(Exception("Failed to retrieve doctor scans by status: ${e.message}", e))
        }
    }

    private fun validateScanRecord(scan: ScanRecord) {
        if (scan.patientId.isBlank()) {
            throw IllegalArgumentException("Patient ID cannot be blank")
        }
        if (scan.patientName.isBlank()) {
            throw IllegalArgumentException("Patient name cannot be blank")
        }
        if (scan.patientAge <= 0 || scan.patientAge > 150) {
            throw IllegalArgumentException("Patient age must be between 1 and 150")
        }
        if (scan.imageUrl.isBlank()) {
            throw IllegalArgumentException("Image URL cannot be blank")
        }
    }

    private fun validateScanId(scanId: String) {
        if (scanId.isBlank()) {
            throw IllegalArgumentException("Scan ID cannot be blank")
        }
    }

    private fun validatePatientId(patientId: String) {
        if (patientId.isBlank()) {
            throw IllegalArgumentException("Patient ID cannot be blank")
        }
    }

    private fun validateDoctorId(doctorId: String) {
        if (doctorId.isBlank()) {
            throw IllegalArgumentException("Doctor ID cannot be blank")
        }
    }

    private fun validateStatus(status: String) {
        val validStatuses = listOf("pending", "analyzed", "reviewed", "assigned")
        if (status !in validStatuses) {
            throw IllegalArgumentException("Invalid status: $status. Must be one of: $validStatuses")
        }
    }
}
