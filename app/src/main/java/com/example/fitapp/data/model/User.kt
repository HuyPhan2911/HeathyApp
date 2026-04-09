package com.example.fitapp.data.model

data class User(
    val id: Int = 0,
    val name: String = "",
    val gender: String = "male",
    val age: Int = 25,
    val heightCm: Float = 170f,
    val weightKg: Float = 70f,
    val targetWeightKg: Float = 65f,
    val goal: String = "weight_loss", // weight_loss, muscle_gain, maintain, health
    val fitnessLevel: String = "beginner", // beginner, intermediate, advanced
    val workoutDaysPerWeek: Int = 3,
    val bmi: Float = 0f,
    val bodyFatPercent: Float = 0f,
    val tdee: Float = 0f,
    val isOnboardingCompleted: Boolean = false
)
