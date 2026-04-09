package com.example.fitapp.data.repository

import android.util.Log
import com.example.fitapp.data.local.entity.BodyMetricsEntity
import com.example.fitapp.data.local.entity.ChatMessageEntity
import com.example.fitapp.data.local.entity.PersonalRecordEntity
import com.example.fitapp.data.local.entity.WorkoutPlanEntity
import com.example.fitapp.data.local.entity.WorkoutSessionEntity
import com.example.fitapp.data.model.RealtimeWeightEntry
import com.example.fitapp.data.model.UserProfile
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RealtimeDbRepository @Inject constructor(
    private val auth: FirebaseAuth,
    private val database: FirebaseDatabase,
    private val gson: Gson
) {
    companion object {
        private const val TAG = "RealtimeDbRepository"
    }

    private val uid: String
        get() = auth.currentUser?.uid ?: throw IllegalStateException("User is not logged in")

    suspend fun saveUserProfile(profile: UserProfile) {
        Log.d(TAG, "Saving profile for uid=$uid to ${database.reference}")
        database.reference
            .child("users")
            .child(uid)
            .child("profile")
            .setValue(profile.copy(updatedAt = System.currentTimeMillis()))
            .await()
    }

    fun observeUserProfile(): Flow<UserProfile?> = callbackFlow {
        val ref = database.reference.child("users").child(uid).child("profile")
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                trySend(snapshot.getValue(UserProfile::class.java))
            }

            override fun onCancelled(error: DatabaseError) {
                close(error.toException())
            }
        }
        ref.addValueEventListener(listener)
        awaitClose { ref.removeEventListener(listener) }
    }

    suspend fun getUserProfile(): UserProfile? {
        return database.reference
            .child("users")
            .child(uid)
            .child("profile")
            .get()
            .await()
            .getValue(UserProfile::class.java)
    }

    suspend fun saveWeightEntry(
        weightKg: Float,
        timestamp: Long,
        existingFirebaseKey: String? = null
    ): String {
        val ref = existingFirebaseKey
            ?.takeIf { it.isNotBlank() }
            ?.let {
                database.reference
                    .child("users")
                    .child(uid)
                    .child("weightHistory")
                    .child(it)
            }
            ?: database.reference
                .child("users")
                .child(uid)
                .child("weightHistory")
                .push()

        val firebaseKey = ref.key.orEmpty()
        Log.d(TAG, "Saving weight for uid=$uid key=$firebaseKey weight=$weightKg")
        ref.setValue(
            RealtimeWeightEntry(
                firebaseKey = firebaseKey,
                weightKg = weightKg,
                timestamp = timestamp
            )
        ).await()
        return firebaseKey
    }

    fun observeWeightHistory(): Flow<List<RealtimeWeightEntry>> = callbackFlow {
        val ref = database.reference
            .child("users")
            .child(uid)
            .child("weightHistory")

        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val items = snapshot.children.mapNotNull { child ->
                    child.getValue(RealtimeWeightEntry::class.java)?.copy(
                        firebaseKey = child.key.orEmpty()
                    )
                }
                trySend(items.sortedBy { it.timestamp }.takeLast(90))
            }

            override fun onCancelled(error: DatabaseError) {
                close(error.toException())
            }
        }

        ref.addValueEventListener(listener)
        awaitClose { ref.removeEventListener(listener) }
    }

    suspend fun getWeightHistory(): List<RealtimeWeightEntry> {
        val snapshot = database.reference
            .child("users")
            .child(uid)
            .child("weightHistory")
            .get()
            .await()

        return snapshot.children.mapNotNull { child ->
            child.getValue(RealtimeWeightEntry::class.java)?.copy(
                firebaseKey = child.key.orEmpty()
            )
        }.sortedBy { it.timestamp }.takeLast(90)
    }

    suspend fun saveBodyMetrics(metrics: List<BodyMetricsEntity>) {
        saveJsonNode("bodyMetrics", metrics)
    }

    suspend fun getBodyMetrics(): List<BodyMetricsEntity> {
        val type = object : TypeToken<List<BodyMetricsEntity>>() {}.type
        return readJsonNode("bodyMetrics", type) ?: emptyList()
    }

    suspend fun saveWorkoutPlans(plans: List<WorkoutPlanEntity>) {
        saveJsonNode("workoutPlans", plans)
    }

    suspend fun getWorkoutPlans(): List<WorkoutPlanEntity> {
        val type = object : TypeToken<List<WorkoutPlanEntity>>() {}.type
        return readJsonNode("workoutPlans", type) ?: emptyList()
    }

    suspend fun saveWorkoutSessions(sessions: List<WorkoutSessionEntity>) {
        saveJsonNode("workoutSessions", sessions)
    }

    suspend fun getWorkoutSessions(): List<WorkoutSessionEntity> {
        val type = object : TypeToken<List<WorkoutSessionEntity>>() {}.type
        return readJsonNode("workoutSessions", type) ?: emptyList()
    }

    suspend fun savePersonalRecords(records: List<PersonalRecordEntity>) {
        saveJsonNode("personalRecords", records)
    }

    suspend fun getPersonalRecords(): List<PersonalRecordEntity> {
        val type = object : TypeToken<List<PersonalRecordEntity>>() {}.type
        return readJsonNode("personalRecords", type) ?: emptyList()
    }

    suspend fun saveBookmarkedExerciseIds(exerciseIds: List<Int>) {
        saveJsonNode("bookmarkedExerciseIds", exerciseIds)
    }

    suspend fun getBookmarkedExerciseIds(): List<Int> {
        val type = object : TypeToken<List<Int>>() {}.type
        return readJsonNode("bookmarkedExerciseIds", type) ?: emptyList()
    }

    suspend fun saveChatMessages(messages: List<ChatMessageEntity>) {
        saveJsonNode("chatMessages", messages)
    }

    suspend fun getChatMessages(): List<ChatMessageEntity> {
        val type = object : TypeToken<List<ChatMessageEntity>>() {}.type
        return readJsonNode("chatMessages", type) ?: emptyList()
    }

    private suspend fun saveJsonNode(nodeName: String, value: Any) {
        database.reference
            .child("users")
            .child(uid)
            .child(nodeName)
            .setValue(gson.toJson(value))
            .await()
    }

    private suspend fun <T> readJsonNode(
        nodeName: String,
        type: java.lang.reflect.Type
    ): T? {
        val json = database.reference
            .child("users")
            .child(uid)
            .child(nodeName)
            .get()
            .await()
            .getValue(String::class.java)
            ?.takeIf { it.isNotBlank() }
            ?: return null

        return runCatching { gson.fromJson<T>(json, type) }.getOrNull()
    }
}
