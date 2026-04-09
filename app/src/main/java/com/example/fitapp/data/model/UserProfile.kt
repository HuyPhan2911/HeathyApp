package com.example.fitapp.data.model

data class UserProfile(
    val displayName: String = "",
    val email: String = "",
    val heightCm: Float = 170f,
    val weightKg: Float = 70f,
    val targetWeightKg: Float = 65f,
    val age: Int = 25,
    val gender: String = "male",
    val goal: String = "muscle_gain",
    val level: String = "beginner",
    val workoutDaysPerWeek: Int = 3,
    val bmi: Float = 0f,
    val bodyFatPercent: Float = 0f,
    val tdee: Float = 0f,
    val updatedAt: Long = System.currentTimeMillis()
)

data class RealtimeWeightEntry(
    val firebaseKey: String = "",
    val weightKg: Float = 0f,
    val timestamp: Long = 0L
)
