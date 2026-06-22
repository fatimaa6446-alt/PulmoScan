package com.pulmoscan.data.services

import com.pulmoscan.data.models.Report
import com.pulmoscan.firebase.FirebaseConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Service for handling report storage and retrieval from Firestore
 */
object ReportStorageService {

    /**
     * Save a new scan report to Firestore
     */
    suspend fun saveReport(
        patientId: String,
        doctorId: String,
        title: String,
        description: String,
        findings: String,
        confidence: Double,
        imageUrl: String? = null
    ): Result<String> = withContext(Dispatchers.IO) {
        return@withContext try {
            val reportId = FirebaseConfig.firestore.collection("reports").document().id

            val reportData = hashMapOf(
                "id" to reportId,
                "patientId" to patientId,
                "doctorId" to doctorId,
                "title" to title,
                "description" to description,
                "findings" to findings,
                "confidence" to confidence,
                "imageUrl" to imageUrl,
                "status" to "completed",
                "createdAt" to System.currentTimeMillis(),
                "updatedAt" to System.currentTimeMillis()
            )

            FirebaseConfig.firestore.collection("reports")
                .document(reportId)
                .set(reportData)
                .await()

            Result.success(reportId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Get all reports for a patient
     */
    suspend fun getPatientReports(patientId: String): Result<List<Report>> = withContext(Dispatchers.IO) {
        return@withContext try {
            val snapshot = FirebaseConfig.firestore.collection("reports")
                .whereEqualTo("patientId", patientId)
                .orderBy("createdAt", com.google.firebase.firestore.Query.Direction.DESCENDING)
                .get()
                .await()

            val reports = snapshot.documents.mapNotNull { doc ->
                try {
                    Report(
                        id = doc.getString("id") ?: "",
                        patientId = doc.getString("patientId") ?: "",
                        doctorId = doc.getString("doctorId") ?: "",
                        title = doc.getString("title") ?: "",
                        description = doc.getString("description") ?: "",
                        scanDate = formatTimestamp(doc.getLong("createdAt") ?: 0),
                        findings = doc.getString("findings") ?: "",
                        confidence = doc.getDouble("confidence") ?: 0.0,
                        status = doc.getString("status") ?: "pending",
                        createdAt = doc.getString("createdAt") ?: ""
                    )
                } catch (e: Exception) {
                    null
                }
            }

            Result.success(reports)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Get all reports created by a doctor
     */
    suspend fun getDoctorReports(doctorId: String): Result<List<Report>> = withContext(Dispatchers.IO) {
        return@withContext try {
            val snapshot = FirebaseConfig.firestore.collection("reports")
                .whereEqualTo("doctorId", doctorId)
                .orderBy("createdAt", com.google.firebase.firestore.Query.Direction.DESCENDING)
                .get()
                .await()

            val reports = snapshot.documents.mapNotNull { doc ->
                try {
                    Report(
                        id = doc.getString("id") ?: "",
                        patientId = doc.getString("patientId") ?: "",
                        doctorId = doc.getString("doctorId") ?: "",
                        title = doc.getString("title") ?: "",
                        description = doc.getString("description") ?: "",
                        scanDate = formatTimestamp(doc.getLong("createdAt") ?: 0),
                        findings = doc.getString("findings") ?: "",
                        confidence = doc.getDouble("confidence") ?: 0.0,
                        status = doc.getString("status") ?: "pending",
                        createdAt = doc.getString("createdAt") ?: ""
                    )
                } catch (e: Exception) {
                    null
                }
            }

            Result.success(reports)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Get a specific report by ID
     */
    suspend fun getReportById(reportId: String): Result<Report> = withContext(Dispatchers.IO) {
        return@withContext try {
            val doc = FirebaseConfig.firestore.collection("reports")
                .document(reportId)
                .get()
                .await()

            val report = Report(
                id = doc.getString("id") ?: "",
                patientId = doc.getString("patientId") ?: "",
                doctorId = doc.getString("doctorId") ?: "",
                title = doc.getString("title") ?: "",
                description = doc.getString("description") ?: "",
                scanDate = formatTimestamp(doc.getLong("createdAt") ?: 0),
                findings = doc.getString("findings") ?: "",
                confidence = doc.getDouble("confidence") ?: 0.0,
                status = doc.getString("status") ?: "pending",
                createdAt = doc.getString("createdAt") ?: ""
            )

            Result.success(report)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Update a report
     */
    suspend fun updateReport(
        reportId: String,
        updates: Map<String, Any?>
    ): Result<Unit> = withContext(Dispatchers.IO) {
        return@withContext try {
            val updateData = updates.toMutableMap()
            updateData["updatedAt"] = System.currentTimeMillis()

            FirebaseConfig.firestore.collection("reports")
                .document(reportId)
                .update(updateData)
                .await()

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Delete a report
     */
    suspend fun deleteReport(reportId: String): Result<Unit> = withContext(Dispatchers.IO) {
        return@withContext try {
            FirebaseConfig.firestore.collection("reports")
                .document(reportId)
                .delete()
                .await()

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Share a report with another user (add to shared_reports collection)
     */
    suspend fun shareReport(
        reportId: String,
        sharedWithUserId: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        return@withContext try {
            val shareData = hashMapOf(
                "reportId" to reportId,
                "sharedWithUserId" to sharedWithUserId,
                "sharedAt" to System.currentTimeMillis(),
                "expiresAt" to System.currentTimeMillis() + (30 * 24 * 60 * 60 * 1000) // 30 days
            )

            FirebaseConfig.firestore.collection("shared_reports")
                .document()
                .set(shareData)
                .await()

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Get reports shared with current user
     */
    suspend fun getSharedReports(userId: String): Result<List<Report>> = withContext(Dispatchers.IO) {
        return@withContext try {
            val sharedSnapshot = FirebaseConfig.firestore.collection("shared_reports")
                .whereEqualTo("sharedWithUserId", userId)
                .get()
                .await()

            val reportIds = sharedSnapshot.documents.mapNotNull { it.getString("reportId") }

            val reports = mutableListOf<Report>()
            reportIds.forEach { reportId ->
                val doc = FirebaseConfig.firestore.collection("reports")
                    .document(reportId)
                    .get()
                    .await()

                if (doc.exists()) {
                    reports.add(
                        Report(
                            id = doc.getString("id") ?: "",
                            patientId = doc.getString("patientId") ?: "",
                            doctorId = doc.getString("doctorId") ?: "",
                            title = doc.getString("title") ?: "",
                            description = doc.getString("description") ?: "",
                            scanDate = formatTimestamp(doc.getLong("createdAt") ?: 0),
                            findings = doc.getString("findings") ?: "",
                            confidence = doc.getDouble("confidence") ?: 0.0,
                            status = doc.getString("status") ?: "pending",
                            createdAt = doc.getString("createdAt") ?: ""
                        )
                    )
                }
            }

            Result.success(reports)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Format timestamp to readable date string
     */
    private fun formatTimestamp(timestamp: Long): String {
        return try {
            val sdf = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
            sdf.format(Date(timestamp))
        } catch (e: Exception) {
            ""
        }
    }
}
