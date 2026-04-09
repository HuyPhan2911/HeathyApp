package com.example.fitapp.presentation.home

import com.example.fitapp.data.model.*

data class HomeUiState(
    val isLoading: Boolean = true,
    val user: User? = null,
    val todayWorkout: WorkoutPlan? = null,
    val weeklyWorkouts: Int = 0,
    val weeklyCalories: Int = 0,
    val currentWeight: Float = 0f,
    val currentBmi: Float = 0f,
    val currentBodyFat: Float = 0f,
    val streakDays: Int = 0,
    val recentExercises: List<Exercise> = emptyList(),
    val weeklyData: List<Float> = emptyList(), // 7 days workout data
    val aiTip: String = "",
    val error: String? = null,
    val greeting: String = "Chào bạn"
)
