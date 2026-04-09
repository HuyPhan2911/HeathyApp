package com.example.fitapp.data.repository

import android.util.Log
import androidx.room.withTransaction
import com.example.fitapp.data.local.AppDatabase
import com.example.fitapp.data.model.User
import com.example.fitapp.data.model.UserProfile
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepository @Inject constructor(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore,
    private val realtimeDatabase: FirebaseDatabase,
    private val userRepository: UserRepository,
    private val appDatabase: AppDatabase,
    private val userPreferencesRepository: UserPreferencesRepository
) {
    companion object {
        private const val TAG = "AuthRepository"
    }

    val currentUser: FirebaseUser?
        get() = auth.currentUser

    suspend fun loginWithEmail(email: String, password: String): Result<FirebaseUser> {
        return try {
            val result = auth.signInWithEmailAndPassword(email, password).await()
            result.user?.let {
                prepareLocalStateForUid(it.uid)
                hydrateLocalUser(it)
            }
            Result.success(result.user!!)
        } catch (e: Exception) {
            Log.e(TAG, "Login failed", e)
            Result.failure(Exception(handleAuthException(e)))
        }
    }

    suspend fun register(name: String, email: String, password: String): Result<FirebaseUser> {
        return try {
            val result = auth.createUserWithEmailAndPassword(email, password).await()
            val user = result.user!!
            Log.d(TAG, "REGISTER_OK uid=${user.uid} email=${user.email}")
            runCatching {
                saveUserRecords(user.uid, name, email)
            }.onFailure { error ->
                Log.e(TAG, "Failed to save user profile after register", error)
            }
            prepareLocalStateForUid(user.uid)
            auth.signOut()
            Result.success(user)
        } catch (e: Exception) {
            Log.e(TAG, "Register failed", e)
            Result.failure(Exception(handleAuthException(e)))
        }
    }

    private suspend fun saveUserRecords(uid: String, name: String, email: String) {
        val userMap = hashMapOf(
            "displayName" to name,
            "email" to email,
            "createdAt" to System.currentTimeMillis(),
            "height" to 0f,
            "weight" to 0f,
            "age" to 20,
            "gender" to "male",
            "goal" to "weight_loss",
            "level" to "beginner",
            "workoutDaysPerWeek" to 3
        )
        firestore.collection("users").document(uid).set(userMap).await()
        Log.d(TAG, "FIRESTORE_PROFILE_OK uid=$uid")

        val realtimeProfile = UserProfile(
            displayName = name,
            email = email,
            heightCm = 170f,
            weightKg = 70f,
            targetWeightKg = 65f,
            age = 20,
            gender = "male",
            goal = "weight_loss",
            level = "beginner",
            workoutDaysPerWeek = 3,
            bmi = 24.22f,
            bodyFatPercent = 0f
        )
        realtimeDatabase.reference
            .child("users")
            .child(uid)
            .child("profile")
            .setValue(realtimeProfile)
            .await()
        Log.d(TAG, "REALTIME_PROFILE_OK uid=$uid")
    }

    private suspend fun hydrateLocalUser(user: FirebaseUser) {
        val remoteProfile = runCatching {
            realtimeDatabase.reference
                .child("users")
                .child(user.uid)
                .child("profile")
                .get()
                .await()
                .getValue(UserProfile::class.java)
        }.getOrNull()

        if (remoteProfile != null) {
            userRepository.saveUser(
                User(
                    name = remoteProfile.displayName.ifBlank { user.displayName.orEmpty() },
                    gender = remoteProfile.gender,
                    age = remoteProfile.age,
                    heightCm = remoteProfile.heightCm,
                    weightKg = remoteProfile.weightKg,
                    targetWeightKg = remoteProfile.targetWeightKg,
                    goal = remoteProfile.goal,
                    fitnessLevel = remoteProfile.level,
                    workoutDaysPerWeek = remoteProfile.workoutDaysPerWeek,
                    bmi = remoteProfile.bmi,
                    bodyFatPercent = remoteProfile.bodyFatPercent,
                    tdee = remoteProfile.tdee,
                    isOnboardingCompleted = true
                )
            )
        } else if (userRepository.getUserOnce() == null) {
            saveLocalUser(
                name = user.displayName ?: user.email?.substringBefore("@").orEmpty(),
                email = user.email.orEmpty()
            )
        }
    }

    private suspend fun saveLocalUser(name: String, email: String) {
        userRepository.saveUser(
            User(
                name = name.ifBlank { email.substringBefore("@") },
                gender = "male",
                age = 20,
                heightCm = 170f,
                weightKg = 70f,
                targetWeightKg = 65f,
                goal = "weight_loss",
                fitnessLevel = "beginner",
                workoutDaysPerWeek = 3,
                bmi = 24.22f,
                bodyFatPercent = 0f,
                tdee = 0f,
                isOnboardingCompleted = false
            )
        )
    }

    suspend fun sendPasswordReset(email: String): Result<Unit> {
        return try {
            auth.sendPasswordResetEmail(email).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Password reset failed", e)
            Result.failure(Exception(handleAuthException(e)))
        }
    }

    fun logout() {
        auth.signOut()
    }

    private suspend fun prepareLocalStateForUid(uid: String) {
        val lastUid = userPreferencesRepository.getLastAuthenticatedUid()
        val shouldClearLocalData = lastUid.isBlank() || lastUid != uid
        if (shouldClearLocalData) {
            clearLocalUserScopedData()
        }
        userPreferencesRepository.setLastAuthenticatedUid(uid)
    }

    private suspend fun clearLocalUserScopedData() {
        appDatabase.withTransaction {
            appDatabase.userDao().deleteAllUsers()
            appDatabase.bodyMetricsDao().deleteAll()
            appDatabase.workoutPlanDao().deleteAll()
            appDatabase.workoutSessionDao().deleteAll()
            appDatabase.personalRecordDao().deleteAll()
            appDatabase.chatMessageDao().clearAllMessages()
            appDatabase.exerciseDao().resetBookmarks()
        }
    }

    private fun handleAuthException(e: Exception): String {
        if (e is FirebaseFirestoreException) {
            return "Tai khoan da tao nhung luu ho so cloud gap loi: ${e.message}"
        }
        if (e !is FirebaseAuthException) {
            return e.message ?: "Ket noi loi hoac su co may chu. Vui long thu lai."
        }
        return when (e) {
            is FirebaseAuthInvalidUserException -> "Tai khoan khong ton tai hoac da bi xoa."
            is FirebaseAuthInvalidCredentialsException -> "Email hoac mat khau khong chinh xac."
            is FirebaseAuthUserCollisionException -> "Email nay da duoc su dung."
            is FirebaseAuthWeakPasswordException -> "Mat khau qua yeu, can it nhat 6 ky tu."
            else -> {
                when (e.errorCode) {
                    "ERROR_NETWORK_REQUEST_FAILED" -> "Khong co ket noi mang. Kiem tra WiFi/4G nhe."
                    "ERROR_TOO_MANY_REQUESTS" -> "Qua nhieu yeu cau. Vui long thu lai sau."
                    "ERROR_OPERATION_NOT_ALLOWED" -> "Email/Password auth chua duoc bat trong Firebase Authentication."
                    else -> "Loi xac thuc: ${e.message}"
                }
            }
        }
    }
}
