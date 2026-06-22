package com.pulmoscan.data

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.pulmoscan.data.models.DoctorProfile
import com.pulmoscan.data.models.PatientProfile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

class UserProfileRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {

    companion object {
        private const val DOCTORS_COLLECTION = "doctors"
        private const val PATIENTS_COLLECTION = "patients"
    }

    suspend fun updateDoctorProfile(
        doctorId: String,
        profile: DoctorProfile
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            validateDoctorId(doctorId)
            validateDoctorProfile(profile)
            
            firestore.collection(DOCTORS_COLLECTION)
                .document(doctorId)
                .set(profile)
                .await()
            
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(Exception("Failed to update doctor profile: ${e.message}", e))
        }
    }

    suspend fun updatePatientProfile(
        patientId: String,
        profile: PatientProfile
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            validatePatientId(patientId)
            validatePatientProfile(profile)
            
            firestore.collection(PATIENTS_COLLECTION)
                .document(patientId)
                .set(profile)
                .await()
            
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(Exception("Failed to update patient profile: ${e.message}", e))
        }
    }

    suspend fun getDoctorProfile(doctorId: String): Result<DoctorProfile> = withContext(Dispatchers.IO) {
        try {
            validateDoctorId(doctorId)
            
            val snapshot = firestore.collection(DOCTORS_COLLECTION)
                .document(doctorId)
                .get()
                .await()
            
            val profile = snapshot.toObject(DoctorProfile::class.java)
            
            if (profile != null) {
                Result.Success(profile)
            } else {
                Result.Error(Exception("Doctor profile not found for ID: $doctorId"))
            }
        } catch (e: Exception) {
            Result.Error(Exception("Failed to retrieve doctor profile: ${e.message}", e))
        }
    }

    suspend fun getPatientProfile(patientId: String): Result<PatientProfile> = withContext(Dispatchers.IO) {
        try {
            validatePatientId(patientId)
            
            val snapshot = firestore.collection(PATIENTS_COLLECTION)
                .document(patientId)
                .get()
                .await()
            
            val profile = snapshot.toObject(PatientProfile::class.java)
            
            if (profile != null) {
                Result.Success(profile)
            } else {
                Result.Error(Exception("Patient profile not found for ID: $patientId"))
            }
        } catch (e: Exception) {
            Result.Error(Exception("Failed to retrieve patient profile: ${e.message}", e))
        }
    }

    suspend fun searchDoctors(specialty: String): Result<List<DoctorProfile>> = withContext(Dispatchers.IO) {
        try {
            if (specialty.isBlank()) {
                return@withContext Result.Error(Exception("Specialty cannot be blank"))
            }
            
            val querySnapshot = firestore.collection(DOCTORS_COLLECTION)
                .whereEqualTo("specialty", specialty.trim())
                .orderBy("rating", Query.Direction.DESCENDING)
                .get()
                .await()
            
            val doctors = querySnapshot.toObjects(DoctorProfile::class.java)
            Result.Success(doctors)
        } catch (e: Exception) {
            Result.Error(Exception("Failed to search doctors: ${e.message}", e))
        }
    }

    suspend fun searchDoctorsByName(name: String): Result<List<DoctorProfile>> = withContext(Dispatchers.IO) {
        try {
            if (name.isBlank()) {
                return@withContext Result.Error(Exception("Name cannot be blank"))
            }
            
            val querySnapshot = firestore.collection(DOCTORS_COLLECTION)
                .whereGreaterThanOrEqualTo("name", name.trim())
                .whereLessThan("name", name.trim() + "\uf8ff")
                .get()
                .await()
            
            val doctors = querySnapshot.toObjects(DoctorProfile::class.java)
            Result.Success(doctors)
        } catch (e: Exception) {
            Result.Error(Exception("Failed to search doctors by name: ${e.message}", e))
        }
    }

    suspend fun searchDoctorsByCountry(country: String): Result<List<DoctorProfile>> = withContext(Dispatchers.IO) {
        try {
            if (country.isBlank()) {
                return@withContext Result.Error(Exception("Country cannot be blank"))
            }
            
            val querySnapshot = firestore.collection(DOCTORS_COLLECTION)
                .whereEqualTo("country", country.trim())
                .orderBy("rating", Query.Direction.DESCENDING)
                .get()
                .await()
            
            val doctors = querySnapshot.toObjects(DoctorProfile::class.java)
            Result.Success(doctors)
        } catch (e: Exception) {
            Result.Error(Exception("Failed to search doctors by country: ${e.message}", e))
        }
    }

    suspend fun getTopRatedDoctors(limit: Long = 10): Result<List<DoctorProfile>> = withContext(Dispatchers.IO) {
        try {
            val querySnapshot = firestore.collection(DOCTORS_COLLECTION)
                .orderBy("rating", Query.Direction.DESCENDING)
                .limit(limit)
                .get()
                .await()
            
            val doctors = querySnapshot.toObjects(DoctorProfile::class.java)
            Result.Success(doctors)
        } catch (e: Exception) {
            Result.Error(Exception("Failed to retrieve top rated doctors: ${e.message}", e))
        }
    }

    suspend fun deleteDoctorProfile(doctorId: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            validateDoctorId(doctorId)
            
            firestore.collection(DOCTORS_COLLECTION)
                .document(doctorId)
                .delete()
                .await()
            
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(Exception("Failed to delete doctor profile: ${e.message}", e))
        }
    }

    suspend fun deletePatientProfile(patientId: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            validatePatientId(patientId)
            
            firestore.collection(PATIENTS_COLLECTION)
                .document(patientId)
                .delete()
                .await()
            
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(Exception("Failed to delete patient profile: ${e.message}", e))
        }
    }

    suspend fun updateDoctorRating(
        doctorId: String,
        newRating: Double,
        reviewCount: Int
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            validateDoctorId(doctorId)
            if (newRating < 0.0 || newRating > 5.0) {
                return@withContext Result.Error(Exception("Rating must be between 0 and 5"))
            }
            
            firestore.collection(DOCTORS_COLLECTION)
                .document(doctorId)
                .update(
                    mapOf(
                        "rating" to newRating,
                        "consultationsCompleted" to reviewCount
                    )
                )
                .await()
            
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(Exception("Failed to update doctor rating: ${e.message}", e))
        }
    }

    private fun validateDoctorId(doctorId: String) {
        if (doctorId.isBlank()) {
            throw IllegalArgumentException("Doctor ID cannot be blank")
        }
    }

    private fun validatePatientId(patientId: String) {
        if (patientId.isBlank()) {
            throw IllegalArgumentException("Patient ID cannot be blank")
        }
    }

    private fun validateDoctorProfile(profile: DoctorProfile) {
        if (profile.name.isBlank()) {
            throw IllegalArgumentException("Doctor name cannot be blank")
        }
        if (profile.email.isBlank()) {
            throw IllegalArgumentException("Doctor email cannot be blank")
        }
        if (profile.specialty.isBlank()) {
            throw IllegalArgumentException("Doctor specialty cannot be blank")
        }
        if (profile.licenseId.isBlank()) {
            throw IllegalArgumentException("Doctor license ID cannot be blank")
        }
    }

    private fun validatePatientProfile(profile: PatientProfile) {
        if (profile.name.isBlank()) {
            throw IllegalArgumentException("Patient name cannot be blank")
        }
        if (profile.email.isBlank()) {
            throw IllegalArgumentException("Patient email cannot be blank")
        }
        if (profile.age <= 0 || profile.age > 150) {
            throw IllegalArgumentException("Patient age must be between 1 and 150")
        }
    }
}
