package com.pulmoscan.data

import com.google.firebase.auth.FirebaseAuthException
import com.pulmoscan.data.models.LoginResponse
import com.pulmoscan.data.models.User
import com.pulmoscan.firebase.FirebaseConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

class AuthRepository(private val preferencesManager: PreferencesManager) {

    /**
     * Sign up a new user with email, password, and additional profile info
     */
    suspend fun signup(
        email: String,
        password: String,
        name: String,
        role: String,
        specialty: String? = null,
        hospital: String? = null,
        licenseId: String? = null,
        country: String? = null
    ): Result<LoginResponse> = withContext(Dispatchers.IO) {
        try {
            // Create user with Firebase Auth
            val authResult = FirebaseConfig.auth.createUserWithEmailAndPassword(email, password).await()
            val user = authResult.user ?: throw Exception("Failed to create user")

            // Create user profile in Firestore
            val userData = hashMapOf(
                "id" to user.uid,
                "email" to email,
                "name" to name,
                "role" to role,
                "createdAt" to System.currentTimeMillis(),
                "updatedAt" to System.currentTimeMillis()
            )

            // Add doctor-specific fields if applicable
            if (role == "doctor") {
                userData["specialty"] = specialty
                userData["hospital"] = hospital
                userData["licenseId"] = licenseId
                userData["country"] = country
            }

            FirebaseConfig.firestore.collection("users")
                .document(user.uid)
                .set(userData)
                .await()

            // Save to local preferences
            val token = user.uid // Using UID as token
            preferencesManager.saveAuthToken(token)
            preferencesManager.saveUser(user.uid, name, email, role)

            val loginResponse = LoginResponse(
                id = user.uid,
                email = email,
                name = name,
                role = role,
                token = token
            )

            Result.success(loginResponse)
        } catch (e: FirebaseAuthException) {
            val errorMessage = when (e.errorCode) {
                "ERROR_WEAK_PASSWORD" -> "Password is too weak"
                "ERROR_INVALID_EMAIL" -> "Invalid email address"
                "ERROR_EMAIL_ALREADY_IN_USE" -> "Email is already in use"
                else -> e.message ?: "Signup failed"
            }
            Result.failure(Exception(errorMessage))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Login with email and password
     */
    suspend fun login(email: String, password: String, role: String = ""): Result<LoginResponse> =
        withContext(Dispatchers.IO) {
            try {
                // Sign in with Firebase Auth
                val authResult = FirebaseConfig.auth.signInWithEmailAndPassword(email, password).await()
                val user = authResult.user ?: throw Exception("Failed to sign in")

                // Fetch user profile from Firestore
                val userDoc = FirebaseConfig.firestore.collection("users")
                    .document(user.uid)
                    .get()
                    .await()

                val userData = userDoc.data
                val userRole = userData?.get("role") as? String ?: role
                val userName = userData?.get("name") as? String ?: user.displayName ?: email

                // Save to local preferences
                val token = user.uid // Using UID as token
                preferencesManager.saveAuthToken(token)
                preferencesManager.saveUser(user.uid, userName, email, userRole)

                val loginResponse = LoginResponse(
                    id = user.uid,
                    email = email,
                    name = userName,
                    role = userRole,
                    token = token
                )

                Result.success(loginResponse)
            } catch (e: FirebaseAuthException) {
                val errorMessage = when (e.errorCode) {
                    "ERROR_INVALID_EMAIL" -> "Invalid email address"
                    "ERROR_WRONG_PASSWORD" -> "Wrong password"
                    "ERROR_USER_NOT_FOUND" -> "User not found"
                    "ERROR_USER_DISABLED" -> "User account is disabled"
                    "ERROR_TOO_MANY_REQUESTS" -> "Too many login attempts. Try again later."
                    else -> e.message ?: "Login failed"
                }
                Result.failure(Exception(errorMessage))
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    /**
     * Set user role (for first-time login)
     */
    suspend fun setUserRole(role: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val userId = FirebaseConfig.getCurrentUserId() ?: throw Exception("User not authenticated")

            FirebaseConfig.firestore.collection("users")
                .document(userId)
                .update("role", role)
                .await()

            preferencesManager.saveUserRole(role)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Update user profile
     */
    suspend fun updateProfile(updates: Map<String, Any?>): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val userId = FirebaseConfig.getCurrentUserId() ?: throw Exception("User not authenticated")

            val updateData = updates.toMutableMap()
            updateData["updatedAt"] = System.currentTimeMillis()

            FirebaseConfig.firestore.collection("users")
                .document(userId)
                .update(updateData)
                .await()

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Get user profile from Firestore
     */
    suspend fun getUserProfile(userId: String): Result<User> = withContext(Dispatchers.IO) {
        try {
            val userDoc = FirebaseConfig.firestore.collection("users")
                .document(userId)
                .get()
                .await()

            val data = userDoc.data ?: throw Exception("User profile not found")

            val user = User(
                id = data["id"] as? String ?: userId,
                email = data["email"] as? String ?: "",
                name = data["name"] as? String ?: "",
                role = data["role"] as? String ?: ""
            )

            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Logout the current user
     */
    suspend fun logout(): Result<Unit> = withContext(Dispatchers.IO) {
        return@withContext try {
            FirebaseConfig.signOut()
            preferencesManager.clearSession()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Preference-based getters (for quick access without network)
    fun getAuthToken() = preferencesManager.authToken
    fun getUserId() = preferencesManager.userId
    fun getUserName() = preferencesManager.userName
    fun getUserEmail() = preferencesManager.userEmail
    fun getUserRole() = preferencesManager.userRole
}
