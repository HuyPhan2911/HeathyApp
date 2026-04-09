package com.example.fitapp.data.repository

import android.util.Log
import androidx.room.withTransaction
import com.example.fitapp.data.local.AppDatabase
import com.example.fitapp.data.local.entity.BodyMetricsEntity
import com.example.fitapp.data.local.entity.UserEntity
import com.example.fitapp.data.model.UserProfile
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SyncRepository @Inject constructor(
    private val appDatabase: AppDatabase,
    private val realtimeDbRepository: RealtimeDbRepository,
    private val connectivityObserver: ConnectivityObserver,
    private val authRepository: AuthRepository
) {
    companion object {
        private const val TAG = "SyncRepository"
    }

    suspend fun syncPendingChanges() {
        if (authRepository.currentUser == null || !connectivityObserver.isConnected()) return

        val pendingWeights = appDatabase.bodyMetricsDao().getUnsynced()
        pendingWeights.forEach { entry ->
            runCatching {
                val firebaseKey = realtimeDbRepository.saveWeightEntry(
                    weightKg = entry.weightKg,
                    timestamp = entry.date,
                    existingFirebaseKey = entry.firebaseKey
                )
                appDatabase.bodyMetricsDao().markAsSynced(entry.id, firebaseKey)
            }.onFailure { error ->
                Log.e(TAG, "Failed to sync weight id=${entry.id}", error)
            }
        }

        appDatabase.userDao().getUser().first()?.let { user ->
            realtimeDbRepository.saveUserProfile(user.toUserProfile(authRepository.currentUser?.email.orEmpty()))
        }

        runCatching {
            realtimeDbRepository.saveBodyMetrics(
                appDatabase.bodyMetricsDao().getAllMetrics().first()
            )
            realtimeDbRepository.saveWorkoutPlans(
                appDatabase.workoutPlanDao().getAllPlans().first()
            )
            realtimeDbRepository.saveWorkoutSessions(
                appDatabase.workoutSessionDao().getAllSessions().first()
            )
            realtimeDbRepository.savePersonalRecords(
                appDatabase.personalRecordDao().getAllPRs().first()
            )
            realtimeDbRepository.saveBookmarkedExerciseIds(
                appDatabase.exerciseDao().getBookmarkedExercises().first().map { it.id }
            )
            realtimeDbRepository.saveChatMessages(
                appDatabase.chatMessageDao().getAllMessages().first()
            )
        }.onFailure { error ->
            Log.e(TAG, "Failed to sync user collections", error)
        }
    }

    suspend fun pullFromFirebase() {
        if (authRepository.currentUser == null || !connectivityObserver.isConnected()) return

        runCatching {
            realtimeDbRepository.getUserProfile()?.let { profile ->
                appDatabase.userDao().insertUser(profile.toUserEntity())
            }
        }.onFailure { error ->
            Log.e(TAG, "Failed to pull profile from Firebase", error)
        }

        runCatching {
            val remoteBodyMetrics = realtimeDbRepository.getBodyMetrics()
                .map { it.copy(isSynced = true) }
                .ifEmpty {
                    realtimeDbRepository.getWeightHistory().map { entry ->
                        BodyMetricsEntity(
                            date = entry.timestamp,
                            weightKg = entry.weightKg,
                            isSynced = true,
                            firebaseKey = entry.firebaseKey
                        )
                    }
                }
            val remotePlans = realtimeDbRepository.getWorkoutPlans()
            val remoteSessions = realtimeDbRepository.getWorkoutSessions()
            val remotePrs = realtimeDbRepository.getPersonalRecords()
            val remoteBookmarks = realtimeDbRepository.getBookmarkedExerciseIds()
            val remoteChatMessages = realtimeDbRepository.getChatMessages()

            appDatabase.withTransaction {
                appDatabase.bodyMetricsDao().deleteAll()
                if (remoteBodyMetrics.isNotEmpty()) {
                    appDatabase.bodyMetricsDao().insertAll(remoteBodyMetrics)
                }

                appDatabase.workoutPlanDao().deleteAll()
                if (remotePlans.isNotEmpty()) {
                    appDatabase.workoutPlanDao().insertAll(remotePlans)
                }

                appDatabase.workoutSessionDao().deleteAll()
                if (remoteSessions.isNotEmpty()) {
                    appDatabase.workoutSessionDao().insertAll(remoteSessions)
                }

                appDatabase.personalRecordDao().deleteAll()
                if (remotePrs.isNotEmpty()) {
                    appDatabase.personalRecordDao().insertAll(remotePrs)
                }

                appDatabase.chatMessageDao().clearAllMessages()
                if (remoteChatMessages.isNotEmpty()) {
                    appDatabase.chatMessageDao().insertAll(remoteChatMessages)
                }

                appDatabase.exerciseDao().resetBookmarks()
                if (remoteBookmarks.isNotEmpty()) {
                    appDatabase.exerciseDao().setBookmarks(remoteBookmarks)
                }
            }
        }.onFailure { error ->
            Log.e(TAG, "Failed to pull user collections from Firebase", error)
        }
    }

    fun observeConnectivity() = connectivityObserver.observe()

    private fun UserEntity.toUserProfile(email: String): UserProfile {
        return UserProfile(
            displayName = name,
            email = email,
            heightCm = heightCm,
            weightKg = weightKg,
            targetWeightKg = targetWeightKg,
            age = age,
            gender = gender,
            goal = goal,
            level = fitnessLevel,
            workoutDaysPerWeek = workoutDaysPerWeek,
            bmi = bmi,
            bodyFatPercent = bodyFatPercent,
            tdee = tdee
        )
    }

    private fun UserProfile.toUserEntity(): UserEntity {
        return UserEntity(
            name = displayName,
            gender = gender,
            age = age,
            heightCm = heightCm,
            weightKg = weightKg,
            targetWeightKg = targetWeightKg,
            goal = goal,
            fitnessLevel = level,
            workoutDaysPerWeek = workoutDaysPerWeek,
            bmi = bmi,
            bodyFatPercent = bodyFatPercent,
            tdee = tdee,
            isOnboardingCompleted = true
        )
    }
}
