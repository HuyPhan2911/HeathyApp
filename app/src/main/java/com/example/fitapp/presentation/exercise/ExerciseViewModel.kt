package com.example.fitapp.presentation.exercise

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fitapp.data.model.Exercise
import com.example.fitapp.data.repository.SyncRepository
import com.example.fitapp.data.repository.WorkoutRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ExerciseUiState(
    val exercises: List<Exercise> = emptyList(),
    val filteredExercises: List<Exercise> = emptyList(),
    val searchQuery: String = "",
    val selectedMuscle: String = "all",
    val selectedLevel: String = "all",
    val selectedEquipment: String = "all",
    val isLoading: Boolean = true,
    val selectedExercise: Exercise? = null
)

@HiltViewModel
class ExerciseViewModel @Inject constructor(
    private val workoutRepository: WorkoutRepository,
    private val syncRepository: SyncRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ExerciseUiState())
    val uiState: StateFlow<ExerciseUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            workoutRepository.seedExercisesIfEmpty()
        }
        loadExercises()
    }

    private fun loadExercises() {
        viewModelScope.launch {
            workoutRepository.getAllExercises()
                .onEach { exercises ->
                    _uiState.update { state ->
                        state.copy(
                            exercises = exercises,
                            filteredExercises = applyFilters(exercises, state.searchQuery, state.selectedMuscle, state.selectedLevel, state.selectedEquipment),
                            isLoading = false
                        )
                    }
                }
                .launchIn(this)
        }
    }

    fun onSearchChanged(query: String) {
        _uiState.update { state ->
            val filtered = applyFilters(state.exercises, query, state.selectedMuscle, state.selectedLevel, state.selectedEquipment)
            state.copy(searchQuery = query, filteredExercises = filtered)
        }
    }

    fun onMuscleFilterChanged(muscle: String) {
        _uiState.update { state ->
            val filtered = applyFilters(state.exercises, state.searchQuery, muscle, state.selectedLevel, state.selectedEquipment)
            state.copy(selectedMuscle = muscle, filteredExercises = filtered)
        }
    }

    fun onLevelFilterChanged(level: String) {
        _uiState.update { state ->
            val filtered = applyFilters(state.exercises, state.searchQuery, state.selectedMuscle, level, state.selectedEquipment)
            state.copy(selectedLevel = level, filteredExercises = filtered)
        }
    }

    fun onEquipmentFilterChanged(equipment: String) {
        _uiState.update { state ->
            val filtered = applyFilters(state.exercises, state.searchQuery, state.selectedMuscle, state.selectedLevel, equipment)
            state.copy(selectedEquipment = equipment, filteredExercises = filtered)
        }
    }

    fun onExerciseSelected(exercise: Exercise) {
        _uiState.update { it.copy(selectedExercise = exercise) }
    }

    fun onBookmarkToggle(exercise: Exercise) {
        viewModelScope.launch {
            workoutRepository.updateExercise(exercise.copy(isBookmarked = !exercise.isBookmarked))
            syncRepository.syncPendingChanges()
        }
    }

    private fun applyFilters(
        exercises: List<Exercise>,
        query: String,
        muscle: String,
        level: String,
        equipment: String
    ): List<Exercise> {
        return exercises.filter { ex ->
            val matchesQuery = query.isBlank() ||
                    ex.nameEn.contains(query, ignoreCase = true) ||
                    ex.nameVi.contains(query, ignoreCase = true)
            val matchesMuscle = muscle == "all" || ex.primaryMuscle == muscle
            val matchesLevel = level == "all" || ex.level == level
            val matchesEquipment = equipment == "all" || ex.equipment == equipment
            matchesQuery && matchesMuscle && matchesLevel && matchesEquipment
        }
    }
}
