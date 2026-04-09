package com.example.fitapp.presentation.progress

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fitapp.data.model.Achievement
import com.example.fitapp.data.model.BodyMetrics
import com.example.fitapp.data.model.PersonalRecord
import com.example.fitapp.data.model.WorkoutSession
import com.example.fitapp.data.repository.SyncRepository
import com.example.fitapp.data.repository.UserRepository
import com.example.fitapp.data.repository.WorkoutRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProgressUiState(
    val recentMetrics: List<BodyMetrics> = emptyList(),
    val weightHistory: List<Pair<Long, Float>> = emptyList(),
    val sessions: List<WorkoutSession> = emptyList(),
    val personalRecords: List<PersonalRecord> = emptyList(),
    val achievements: List<Achievement> = emptyList(),
    val streakDays: Int = 0,
    val totalWorkouts: Int = 0,
    val isLoading: Boolean = true,
    val weightInput: Float = 70f,
    val lastSavedAt: Long = 0L
)

@HiltViewModel
class ProgressViewModel @Inject constructor(
    private val workoutRepository: WorkoutRepository,
    private val syncRepository: SyncRepository,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProgressUiState())
    val uiState: StateFlow<ProgressUiState> = _uiState.asStateFlow()

    private val _snackbarEvents = MutableSharedFlow<String>()
    val snackbarEvents: SharedFlow<String> = _snackbarEvents.asSharedFlow()

    init {
        observeData()
    }

    private fun observeData() {
        workoutRepository.getRecentMetrics(90)
            .onEach { metrics ->
                val sorted = metrics.sortedBy { it.date }
                _uiState.update {
                    it.copy(
                        recentMetrics = metrics,
                        weightHistory = sorted.map { entry -> entry.date to entry.weightKg }
                    )
                }
            }
            .launchIn(viewModelScope)

        val thirtyDaysAgo = System.currentTimeMillis() - (30L * 24 * 60 * 60 * 1000)
        workoutRepository.getSessionsSince(thirtyDaysAgo)
            .onEach { sessions ->
                _uiState.update {
                    it.copy(
                        sessions = sessions,
                        totalWorkouts = sessions.size,
                        streakDays = calculateStreak(sessions),
                        achievements = buildAchievements(sessions, calculateStreak(sessions)),
                        isLoading = false
                    )
                }
            }
            .launchIn(viewModelScope)

        workoutRepository.getAllPRs()
            .onEach { prs ->
                _uiState.update { it.copy(personalRecords = prs) }
            }
            .launchIn(viewModelScope)
    }

    fun onWeightInputChanged(weight: Float) {
        _uiState.update { it.copy(weightInput = weight) }
    }

    fun logWeight() {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val currentUser = userRepository.getUserOnce()
            val bmi = currentUser?.heightCm
                ?.takeIf { it > 0f }
                ?.let { heightCm ->
                    val heightM = (heightCm / 100f).coerceAtLeast(0.1f)
                    _uiState.value.weightInput / (heightM * heightM)
                }
                ?: 0f
            val metrics = BodyMetrics(
                weightKg = _uiState.value.weightInput,
                bmi = bmi,
                bodyFatPercent = currentUser?.bodyFatPercent ?: 0f,
                date = now
            )
            workoutRepository.saveMetrics(metrics)
            userRepository.updateHealthMetrics(
                weightKg = metrics.weightKg,
                bmi = metrics.bmi.takeIf { it > 0f }
            )

            _uiState.update { state ->
                val updatedHistory = (state.weightHistory + (now to metrics.weightKg))
                    .sortedBy { it.first }
                    .takeLast(90)
                val updatedMetrics = (state.recentMetrics + metrics)
                    .sortedByDescending { it.date }
                    .take(90)
                state.copy(
                    recentMetrics = updatedMetrics,
                    weightHistory = updatedHistory,
                    lastSavedAt = now
                )
            }

            _snackbarEvents.emit("Da luu ${metrics.weightKg}kg")
            syncRepository.syncPendingChanges()
        }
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

    private fun buildAchievements(sessions: List<WorkoutSession>, streak: Int): List<Achievement> {
        val count = sessions.size
        return listOf(
            Achievement("first_workout", "Buoi dau tien", "Hoan thanh buoi dau", "1", count >= 1),
            Achievement("week_streak", "7 ngay", "Tap 7 ngay lien tuc", "7", streak >= 7),
            Achievement("month_streak", "30 ngay", "Tap 30 ngay lien tuc", "30", streak >= 30),
            Achievement("ten_workouts", "10 buoi", "Hoan thanh 10 buoi", "10", count >= 10),
            Achievement("fifty_workouts", "50 buoi", "Hoan thanh 50 buoi", "50", count >= 50),
            Achievement("hundred_workouts", "100 buoi", "Hoan thanh 100 buoi", "100", count >= 100)
        )
    }
}
