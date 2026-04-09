package com.example.fitapp.data.model

import com.example.fitapp.data.local.entity.ExerciseLog

data class Exercise(
    val id: Int = 0,
    val nameEn: String = "",
    val nameVi: String = "",
    val primaryMuscle: String = "",
    val secondaryMuscles: List<String> = emptyList(),
    val level: String = "beginner", // beginner, intermediate, advanced
    val equipment: String = "none",
    val gifUrl: String = "",
    val description: String = "",
    val commonMistakes: String = "",
    val tips: String = "",
    val isBookmarked: Boolean = false
)

data class WorkoutPlan(
    val id: Int = 0,
    val name: String = "",
    val goal: String = "",
    val level: String = "",
    val daysPerWeek: Int = 3,
    val createdAt: Long = System.currentTimeMillis(),
    val days: List<WorkoutDay> = emptyList()
)

data class WorkoutDay(
    val id: Int = 0,
    val planId: Int = 0,
    val dayNumber: Int = 1,
    val dayName: String = "",
    val focusArea: String = "",
    val exercises: List<WorkoutExercise> = emptyList()
)

data class WorkoutExercise(
    val exerciseId: Int = 0,
    val exerciseName: String = "",
    val sets: Int = 3,
    val reps: String = "10-12",
    val restSeconds: Int = 60,
    val notes: String = ""
)

data class BodyMetrics(
    val id: Int = 0,
    val date: Long = System.currentTimeMillis(),
    val weightKg: Float = 0f,
    val chestCm: Float = 0f,
    val waistCm: Float = 0f,
    val hipCm: Float = 0f,
    val armCm: Float = 0f,
    val thighCm: Float = 0f,
    val bmi: Float = 0f,
    val bodyFatPercent: Float = 0f
)

data class WorkoutSession(
    val id: Int = 0,
    val date: Long = System.currentTimeMillis(),
    val planName: String = "",
    val durationMinutes: Int = 0,
    val totalVolumeKg: Float = 0f,
    val caloriesBurned: Int = 0,
    val exercises: List<ExerciseLog> = emptyList()
)

data class PersonalRecord(
    val id: Int = 0,
    val exerciseId: Int = 0,
    val exerciseName: String = "",
    val weightKg: Float = 0f,
    val reps: Int = 0,
    val date: Long = System.currentTimeMillis()
)

data class ChatMessage(
    val id: Long = 0L,
    val content: String = "",
    val isFromUser: Boolean = true,
    val timestamp: Long = System.currentTimeMillis()
)

data class Achievement(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val iconEmoji: String = "🏆",
    val isUnlocked: Boolean = false,
    val unlockedDate: Long? = null
)
