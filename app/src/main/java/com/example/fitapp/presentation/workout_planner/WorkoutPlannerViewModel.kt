package com.example.fitapp.presentation.workout_planner

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fitapp.data.model.Exercise
import com.example.fitapp.data.model.WorkoutPlan
import com.example.fitapp.data.repository.SyncRepository
import com.example.fitapp.data.repository.WorkoutRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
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

data class WorkoutPlannerUiState(
    val plan: WorkoutPlan? = null,
    val pendingExercise: Exercise? = null,
    val selectedDayNumber: Int = 1,
    val note: String = "",
    val isLoading: Boolean = true
)

@HiltViewModel
class WorkoutPlannerViewModel @Inject constructor(
    private val workoutRepository: WorkoutRepository,
    private val syncRepository: SyncRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val pendingExerciseId: Int = savedStateHandle["exerciseId"] ?: -1

    private val _uiState = MutableStateFlow(WorkoutPlannerUiState())
    val uiState: StateFlow<WorkoutPlannerUiState> = _uiState.asStateFlow()

    private val _snackbarEvents = MutableSharedFlow<String>()
    val snackbarEvents: SharedFlow<String> = _snackbarEvents.asSharedFlow()

    init {
        observePlan()
        ensurePlan()
        loadPendingExercise()
    }

    private fun observePlan() {
        workoutRepository.getAllPlans()
            .onEach { plans ->
                val plan = plans.firstOrNull()
                _uiState.update { state ->
                    val selectedDay = plan?.days?.firstOrNull { it.dayNumber == state.selectedDayNumber }
                        ?: plan?.days?.firstOrNull()
                    state.copy(
                        plan = plan,
                        selectedDayNumber = selectedDay?.dayNumber ?: state.selectedDayNumber,
                        isLoading = false
                    )
                }
            }
            .launchIn(viewModelScope)
    }

    private fun ensurePlan() {
        viewModelScope.launch {
            val plan = workoutRepository.getOrCreateDefaultPlan()
            clearLegacySuggestionsIfNeeded(plan)
        }
    }

    private fun loadPendingExercise() {
        if (pendingExerciseId <= 0) return
        viewModelScope.launch {
            val exercise = workoutRepository.getExerciseById(pendingExerciseId)
            _uiState.update { it.copy(pendingExercise = exercise) }
        }
    }

    fun onDaySelected(dayNumber: Int) {
        _uiState.update { it.copy(selectedDayNumber = dayNumber) }
    }

    fun onNoteChanged(note: String) {
        _uiState.update { it.copy(note = note) }
    }

    fun addPendingExerciseToSelectedDay() {
        viewModelScope.launch {
            val plan = _uiState.value.plan ?: workoutRepository.getOrCreateDefaultPlan()
            val exercise = _uiState.value.pendingExercise ?: run {
                _snackbarEvents.emit("Hay chon bai tap tu thu vien truoc.")
                return@launch
            }
            val selectedDayNumber = _uiState.value.selectedDayNumber
            val selectedDayName = plan.days.firstOrNull { it.dayNumber == selectedDayNumber }?.dayName ?: "lich tap"

            workoutRepository.addExerciseToPlanDay(
                planId = plan.id,
                exercise = exercise,
                dayNumber = selectedDayNumber,
                notes = _uiState.value.note
            )
            workoutRepository.updateExercise(exercise.copy(isBookmarked = true))
            syncRepository.syncPendingChanges()
            _uiState.update { it.copy(note = "", pendingExercise = null) }
            _snackbarEvents.emit("Da them ${exercise.nameVi.ifBlank { exercise.nameEn }} vao $selectedDayName")
        }
    }

    fun saveDayFocus(dayNumber: Int, focusArea: String) {
        viewModelScope.launch {
            val plan = _uiState.value.plan ?: return@launch
            workoutRepository.updatePlanDayFocus(
                planId = plan.id,
                dayNumber = dayNumber,
                focusArea = focusArea
            )
            syncRepository.syncPendingChanges()
            val dayName = plan.days.firstOrNull { it.dayNumber == dayNumber }?.dayName ?: "Ngay tap"
            _snackbarEvents.emit("Da cap nhat noi dung cho $dayName")
        }
    }

    fun removeExercise(dayNumber: Int, exerciseId: Int) {
        viewModelScope.launch {
            val plan = _uiState.value.plan ?: return@launch
            val dayName = plan.days.firstOrNull { it.dayNumber == dayNumber }?.dayName ?: "lich tap"
            val removedName = plan.days
                .firstOrNull { it.dayNumber == dayNumber }
                ?.exercises
                ?.firstOrNull { it.exerciseId == exerciseId }
                ?.exerciseName
                .orEmpty()
            workoutRepository.removeExerciseFromPlanDay(
                planId = plan.id,
                dayNumber = dayNumber,
                exerciseId = exerciseId
            )
            syncRepository.syncPendingChanges()
            _snackbarEvents.emit("Da xoa ${removedName.ifBlank { "bai tap" }} khoi $dayName")
        }
    }

    fun moveExercise(dayNumber: Int, exerciseId: Int, direction: Int) {
        viewModelScope.launch {
            val plan = _uiState.value.plan ?: return@launch
            workoutRepository.moveExerciseInPlanDay(
                planId = plan.id,
                dayNumber = dayNumber,
                exerciseId = exerciseId,
                direction = direction
            )
            syncRepository.syncPendingChanges()
        }
    }

    private suspend fun clearLegacySuggestionsIfNeeded(plan: WorkoutPlan) {
        val legacyFocuses = setOf(
            "Nguc - Vai",
            "Lung - Tay truoc",
            "Chan - Mong",
            "Core - Cardio",
            "Than tren",
            "Toan than",
            "Nghi ngoi"
        )
        val shouldClear = plan.days.isNotEmpty() && plan.days.all { day ->
            day.focusArea in legacyFocuses || day.focusArea.isBlank()
        }
        if (!shouldClear) return

        plan.days.forEach { day ->
            if (day.focusArea in legacyFocuses) {
                workoutRepository.updatePlanDayFocus(
                    planId = plan.id,
                    dayNumber = day.dayNumber,
                    focusArea = ""
                )
            }
        }
    }
}
