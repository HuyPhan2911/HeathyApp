package com.example.fitapp.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fitapp.data.model.*
import com.example.fitapp.data.repository.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.*
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val workoutRepository: WorkoutRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            workoutRepository.getOrCreateDefaultPlan()
        }
        loadHomeData()
    }

    private fun loadHomeData() {
        viewModelScope.launch {
            // Load user data
            userRepository.getUser()
                .onEach { user ->
                    _uiState.update { state ->
                        state.copy(
                            user = user,
                            currentWeight = user?.weightKg ?: 0f,
                            currentBmi = user?.bmi ?: 0f,
                            currentBodyFat = user?.bodyFatPercent ?: 0f,
                            greeting = getGreeting(user?.name ?: ""),
                            isLoading = false
                        )
                    }
                }
                .launchIn(this)

            // Load workout sessions for stats
            val sevenDaysAgo = System.currentTimeMillis() - (7 * 24 * 60 * 60 * 1000L)
            workoutRepository.getSessionsSince(sevenDaysAgo)
                .onEach { sessions ->
                    val weeklyData = (0..6).map { dayOffset ->
                        val dayStart = sevenDaysAgo + (dayOffset * 24 * 60 * 60 * 1000L)
                        val dayEnd = dayStart + (24 * 60 * 60 * 1000L)
                        sessions.count { it.date in dayStart..dayEnd }.toFloat()
                    }
                    val totalCalories = sessions.sumOf { it.caloriesBurned }
                    _uiState.update { state ->
                        state.copy(
                            weeklyWorkouts = sessions.size,
                            weeklyCalories = totalCalories,
                            weeklyData = weeklyData,
                            streakDays = calculateStreak(sessions)
                        )
                    }
                }
                .launchIn(this)

            // Load recent exercises
            workoutRepository.getAllExercises()
                .onEach { exercises ->
                    _uiState.update { state ->
                        state.copy(
                            recentExercises = exercises.take(10)
                        )
                    }
                }
                .launchIn(this)

            // Load workout plans
            workoutRepository.getAllPlans()
                .onEach { plans ->
                    _uiState.update { state ->
                        state.copy(todayWorkout = plans.firstOrNull())
                    }
                }
                .launchIn(this)

            // Set AI tip
            _uiState.update { state ->
                state.copy(aiTip = getRandomTip())
            }
        }
    }

    private fun getGreeting(name: String): String {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        val timeGreeting = when {
            hour < 12 -> "Chào buổi sáng"
            hour < 18 -> "Chào buổi chiều"
            else -> "Chào buổi tối"
        }
        return if (name.isNotBlank()) "$timeGreeting, $name! 💪" else "$timeGreeting! 💪"
    }

    private fun calculateStreak(sessions: List<WorkoutSession>): Int {
        if (sessions.isEmpty()) return 0
        var streak = 0
        var currentDay = System.currentTimeMillis()
        val oneDayMs = 24 * 60 * 60 * 1000L

        while (true) {
            val dayStart = currentDay - (currentDay % oneDayMs)
            val dayEnd = dayStart + oneDayMs
            val hasSession = sessions.any { it.date in dayStart..dayEnd }
            if (hasSession) {
                streak++
                currentDay -= oneDayMs
            } else {
                break
            }
        }
        return streak
    }

    private fun getRandomTip(): String {
        val tips = listOf(
            "💡 Protein là vật liệu xây dựng cơ bắp. Đảm bảo ăn đủ 1.6-2.2g/kg cân nặng mỗi ngày.",
            "💡 Sleep is when your muscles grow! Ngủ đủ 7-9 tiếng để tối ưu phục hồi cơ.",
            "💡 Progressive overload - Tăng dần tải trọng mỗi tuần để liên tục phát triển cơ bắp.",
            "💡 Uống đủ nước! Mất 2% nước có thể giảm 20% hiệu suất tập luyện.",
            "💡 Warm-up 5-10 phút trước khi tập để giảm nguy cơ chấn thương.",
            "💡 Compound exercises (Squat, Deadlift, Bench) là nền tảng của mọi chương trình tập.",
            "💡 Consistency quan trọng hơn intensity. Tập đều đặn tốt hơn tập quá sức.",
            "💡 Mind-muscle connection - Tập trung vào cơ đang tập để tăng hiệu quả."
        )
        return tips.random()
    }

    fun refresh() {
        _uiState.update { it.copy(isLoading = true) }
        loadHomeData()
    }
}
