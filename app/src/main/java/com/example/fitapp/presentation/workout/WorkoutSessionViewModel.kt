package com.example.fitapp.presentation.workout

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fitapp.data.local.dao.PersonalRecordDao
import com.example.fitapp.data.local.dao.WorkoutSessionDao
import com.example.fitapp.data.local.entity.ExerciseLog
import com.example.fitapp.data.local.entity.PersonalRecordEntity
import com.example.fitapp.data.local.entity.SetLog
import com.example.fitapp.data.local.entity.WorkoutSessionEntity
import com.example.fitapp.data.repository.SyncRepository
import com.example.fitapp.ui.components.SnackbarManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class SessionState { IDLE, EXERCISING, RESTING, COMPLETED }

data class WorkoutSessionUiState(
    val state: SessionState = SessionState.IDLE,
    val planName: String = "Lich tap nhanh",
    val startTime: Long = 0,
    val elapsedTimeSeconds: Int = 0,
    val restTimeRemaining: Int = 0,
    val restTimeTotal: Int = 60,
    val currentExerciseName: String = "Bench Press",
    val currentExerciseIndex: Int = 0,
    val logs: List<ExerciseLog> = emptyList(),
    val currentSetKg: String = "",
    val currentSetReps: String = "",
    val totalVolumeKg: Float = 0f,
    val prEvent: PREvent? = null
)

@HiltViewModel
class WorkoutSessionViewModel @Inject constructor(
    private val workoutSessionDao: WorkoutSessionDao,
    private val personalRecordDao: PersonalRecordDao,
    private val syncRepository: SyncRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(WorkoutSessionUiState())
    val uiState: StateFlow<WorkoutSessionUiState> = _uiState.asStateFlow()

    private var workoutTimerJob: Job? = null
    private var restTimerJob: Job? = null

    fun startSession(planName: String) {
        val startTime = System.currentTimeMillis()
        _uiState.update {
            it.copy(
                state = SessionState.EXERCISING,
                planName = planName,
                startTime = startTime,
                logs = listOf(ExerciseLog("Bench Press", emptyList())),
                currentExerciseName = "Bench Press"
            )
        }
        startWorkoutTimer()
    }

    private fun startWorkoutTimer() {
        workoutTimerJob?.cancel()
        workoutTimerJob = viewModelScope.launch {
            while (isActive) {
                delay(1000)
                if (_uiState.value.state != SessionState.COMPLETED) {
                    _uiState.update { it.copy(elapsedTimeSeconds = it.elapsedTimeSeconds + 1) }
                }
            }
        }
    }

    fun completeSet() {
        val kg = _uiState.value.currentSetKg.toFloatOrNull() ?: 0f
        val reps = _uiState.value.currentSetReps.toIntOrNull() ?: 0
        if (reps <= 0) return

        viewModelScope.launch {
            val logs = _uiState.value.logs.toMutableList()
            val currentExerciseIndex = _uiState.value.currentExerciseIndex
            val currentExercise = logs.getOrNull(currentExerciseIndex) ?: return@launch

            val newSetNumber = currentExercise.sets.size + 1
            val setLog = SetLog(
                setNumber = newSetNumber,
                weightKg = kg,
                reps = reps,
                completedAt = System.currentTimeMillis(),
                restTimeSeconds = _uiState.value.restTimeTotal
            )

            val updatedExercise = currentExercise.copy(sets = currentExercise.sets + setLog)
            logs[currentExerciseIndex] = updatedExercise

            val newVolume = kg * reps
            val previousBest = personalRecordDao.getBestPR(1)
            val previousVolume = (previousBest?.weightKg ?: 0f) * (previousBest?.reps ?: 0)
            val prEvent = if (newVolume > previousVolume) {
                personalRecordDao.insertPR(
                    PersonalRecordEntity(
                        exerciseId = 1,
                        exerciseName = updatedExercise.exerciseName,
                        weightKg = kg,
                        reps = reps
                    )
                )
                SnackbarManager.showSuccess("Da dat ky luc moi!")
                PREvent(
                    exerciseName = updatedExercise.exerciseName,
                    weightKg = kg,
                    reps = reps,
                    improvement = newVolume - previousVolume
                )
            } else {
                SnackbarManager.showSuccess("Da hoan thanh set $newSetNumber")
                null
            }

            _uiState.update {
                it.copy(
                    logs = logs,
                    totalVolumeKg = it.totalVolumeKg + newVolume,
                    state = SessionState.RESTING,
                    restTimeRemaining = it.restTimeTotal,
                    currentSetKg = "",
                    currentSetReps = "",
                    prEvent = prEvent
                )
            }

            startRestTimer()
        }
    }

    private fun startRestTimer() {
        restTimerJob?.cancel()
        restTimerJob = viewModelScope.launch {
            while (isActive && _uiState.value.restTimeRemaining > 0) {
                delay(1000)
                _uiState.update { it.copy(restTimeRemaining = it.restTimeRemaining - 1) }
            }
            if (_uiState.value.restTimeRemaining == 0) {
                _uiState.update { it.copy(state = SessionState.EXERCISING) }
            }
        }
    }

    fun modifyRestTime(delta: Int) {
        val newTime = (_uiState.value.restTimeRemaining + delta).coerceAtLeast(0)
        _uiState.update { it.copy(restTimeRemaining = newTime) }
        if (newTime == 0) {
            skipRest()
        }
    }

    fun skipRest() {
        restTimerJob?.cancel()
        _uiState.update { it.copy(state = SessionState.EXERCISING, restTimeRemaining = 0) }
    }

    fun updateInput(kg: String, reps: String) {
        _uiState.update { it.copy(currentSetKg = kg, currentSetReps = reps) }
    }

    fun dismissPrDialog() {
        _uiState.update { it.copy(prEvent = null) }
    }

    fun finishSession() {
        viewModelScope.launch {
            workoutTimerJob?.cancel()
            restTimerJob?.cancel()

            val session = WorkoutSessionEntity(
                date = _uiState.value.startTime,
                planName = _uiState.value.planName,
                durationMinutes = _uiState.value.elapsedTimeSeconds / 60,
                totalVolumeKg = _uiState.value.totalVolumeKg,
                exercises = _uiState.value.logs
            )
            workoutSessionDao.insertSession(session)
            syncRepository.syncPendingChanges()

            _uiState.update { it.copy(state = SessionState.COMPLETED) }
        }
    }
}
