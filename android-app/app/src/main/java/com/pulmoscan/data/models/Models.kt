package com.pulmoscan.data.models

data class LoginRequest(
    val email: String,
    val password: String,
    val role: String
)

data class LoginResponse(
    val id: String,
    val email: String,
    val name: String,
    val role: String,
    val token: String
)

data class User(
    val id: String,
    val email: String,
    val name: String,
    val role: String
)

data class DoctorProfile(
    val id: String,
    val name: String,
    val specialty: String,
    val hospital: String,
    val phone: String?,
    val profileImage: String?
)

data class PatientProfile(
    val id: String,
    val name: String,
    val age: Int,
    val gender: String,
    val phone: String?,
    val profileImage: String?
)

data class Report(
    val id: String,
    val patientId: String,
    val doctorId: String,
    val title: String,
    val description: String,
    val scanDate: String,
    val findings: String,
    val confidence: Double,
    val status: String,
    val createdAt: String
)

data class Message(
    val id: String,
    val senderId: String,
    val receiverId: String,
    val content: String,
    val timestamp: String,
    val read: Boolean
)

data class Appointment(
    val id: String,
    val doctorId: String,
    val patientId: String,
    val scheduledTime: String,
    val status: String,
    val reason: String?
)
