package com.example.fitapp.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class StringListConverter {
    private val gson = Gson()

    @TypeConverter
    fun fromStringList(list: List<String>?): String {
        return gson.toJson(list ?: emptyList<String>())
    }

    @TypeConverter
    fun toStringList(value: String): List<String> {
        val type = object : TypeToken<List<String>>() {}.type
        return gson.fromJson(value, type) ?: emptyList()
    }

    @TypeConverter
    fun fromExerciseLogList(list: List<ExerciseLog>?): String {
        return gson.toJson(list ?: emptyList<ExerciseLog>())
    }

    @TypeConverter
    fun toExerciseLogList(value: String): List<ExerciseLog> {
        val type = object : TypeToken<List<ExerciseLog>>() {}.type
        return gson.fromJson(value, type) ?: emptyList()
    }
}

data class SetLog(
    val setNumber: Int,
    val weightKg: Float,
    val reps: Int,
    val completedAt: Long,
    val restTimeSeconds: Int
)

data class ExerciseLog(
    val exerciseName: String,
    val sets: List<SetLog>
)

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String = "",
    val gender: String = "male",
    val age: Int = 25,
    val heightCm: Float = 170f,
    val weightKg: Float = 70f,
    val targetWeightKg: Float = 65f,
    val goal: String = "weight_loss",
    val fitnessLevel: String = "beginner",
    val workoutDaysPerWeek: Int = 3,
    val bmi: Float = 0f,
    val bodyFatPercent: Float = 0f,
    val tdee: Float = 0f,
    val isOnboardingCompleted: Boolean = false
)

@Entity(tableName = "exercises")
@TypeConverters(StringListConverter::class)
data class ExerciseEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val nameEn: String = "",
    val nameVi: String = "",
    val primaryMuscle: String = "",
    val secondaryMuscles: List<String> = emptyList(),
    val level: String = "beginner",
    val equipment: String = "none",
    val gifUrl: String = "",
    val description: String = "",
    val commonMistakes: String = "",
    val tips: String = "",
    val isBookmarked: Boolean = false
)

@Entity(
    tableName = "body_metrics",
    indices = [Index(value = ["firebaseKey"], unique = true)]
)
data class BodyMetricsEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val date: Long = System.currentTimeMillis(),
    val weightKg: Float = 0f,
    val chestCm: Float = 0f,
    val waistCm: Float = 0f,
    val hipCm: Float = 0f,
    val armCm: Float = 0f,
    val thighCm: Float = 0f,
    val bmi: Float = 0f,
    val bodyFatPercent: Float = 0f,
    val isSynced: Boolean = false,
    val firebaseKey: String? = null
)

@Entity(tableName = "workout_plans")
data class WorkoutPlanEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String = "",
    val goal: String = "",
    val level: String = "",
    val daysPerWeek: Int = 3,
    val createdAt: Long = System.currentTimeMillis(),
    val planJson: String = "" // Serialized plan data
)

@Entity(tableName = "workout_sessions")
@TypeConverters(StringListConverter::class)
data class WorkoutSessionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val date: Long = System.currentTimeMillis(),
    val planName: String = "",
    val durationMinutes: Int = 0,
    val totalVolumeKg: Float = 0f,
    val caloriesBurned: Int = 0,
    val exercises: List<ExerciseLog> = emptyList()
)

@Entity(tableName = "personal_records")
data class PersonalRecordEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val exerciseId: Int = 0,
    val exerciseName: String = "",
    val weightKg: Float = 0f,
    val reps: Int = 0,
    val date: Long = System.currentTimeMillis()
)

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val content: String = "",
    val isFromUser: Boolean = true,
    val timestamp: Long = System.currentTimeMillis()
)
