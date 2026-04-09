package com.example.fitapp.presentation.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fitapp.data.model.User
import com.example.fitapp.data.repository.SyncRepository
import com.example.fitapp.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class OnboardingUiState(
    val currentPage: Int = 0,
    val currentStep: Int = 0, // 0-4 for profile setup steps

    // Profile fields
    val name: String = "",
    val gender: String = "male",
    val age: Int = 25,
    val heightCm: Float = 170f,
    val weightKg: Float = 70f,
    val targetWeightKg: Float = 65f,
    val goal: String = "weight_loss",
    val fitnessLevel: String = "beginner",
    val workoutDaysPerWeek: Int = 3,

    val isSetupMode: Boolean = false,
    val isCompleted: Boolean = false
)

data class OnboardingPage(
    val title: String,
    val subtitle: String,
    val emoji: String,
    val description: String
)

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val syncRepository: SyncRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(OnboardingUiState())
    val uiState: StateFlow<OnboardingUiState> = _uiState.asStateFlow()

    val onboardingPages = listOf(
        OnboardingPage(
            title = "HÀNH TRÌNH BẮT ĐẦU",
            subtitle = "Hành trình của bạn bắt đầu từ đây",
            emoji = "🏋️",
            description = "IronFit giúp bạn xây dựng thói quen tập luyện khoa học và đạt mục tiêu nhanh nhất"
        ),
        OnboardingPage(
            title = "AI COACH CÁ NHÂN",
            subtitle = "AI Coach cá nhân của bạn",
            emoji = "🤖",
            description = "IronBot - Coach AI thông minh tạo lịch tập riêng biệt cho từng người, từng mục tiêu"
        ),
        OnboardingPage(
            title = "THEO DÕI TIẾN TRÌNH",
            subtitle = "Theo dõi mọi tiến trình",
            emoji = "📊",
            description = "Ghi lại từng buổi tập, theo dõi chỉ số cơ thể và xem sự tiến bộ của bạn từng ngày"
        )
    )

    fun onPageChanged(page: Int) {
        _uiState.update { it.copy(currentPage = page) }
    }

    fun startProfileSetup() {
        _uiState.update { it.copy(isSetupMode = true, currentStep = 0) }
    }

    fun onNextStep() {
        val current = _uiState.value.currentStep
        if (current < 4) {
            _uiState.update { it.copy(currentStep = current + 1) }
        } else {
            saveProfile()
        }
    }

    fun onPrevStep() {
        val current = _uiState.value.currentStep
        if (current > 0) _uiState.update { it.copy(currentStep = current - 1) }
    }

    fun onNameChanged(name: String) = _uiState.update { it.copy(name = name) }
    fun onGenderChanged(gender: String) = _uiState.update { it.copy(gender = gender) }
    fun onAgeChanged(age: Int) = _uiState.update { it.copy(age = age) }
    fun onHeightChanged(height: Float) = _uiState.update { it.copy(heightCm = height) }
    fun onWeightChanged(weight: Float) = _uiState.update { it.copy(weightKg = weight) }
    fun onTargetWeightChanged(target: Float) = _uiState.update { it.copy(targetWeightKg = target) }
    fun onGoalChanged(goal: String) = _uiState.update { it.copy(goal = goal) }
    fun onFitnessLevelChanged(level: String) = _uiState.update { it.copy(fitnessLevel = level) }
    fun onWorkoutDaysChanged(days: Int) = _uiState.update { it.copy(workoutDaysPerWeek = days) }

    private fun saveProfile() {
        viewModelScope.launch {
            val state = _uiState.value
            val bmi = calculateBmi(state.heightCm, state.weightKg)
            val tdee = calculateTdee(
                weightKg = state.weightKg,
                heightCm = state.heightCm,
                age = state.age,
                gender = state.gender,
                workoutDaysPerWeek = state.workoutDaysPerWeek
            )
            val user = User(
                name = state.name,
                gender = state.gender,
                age = state.age,
                heightCm = state.heightCm,
                weightKg = state.weightKg,
                targetWeightKg = state.targetWeightKg,
                goal = state.goal,
                fitnessLevel = state.fitnessLevel,
                workoutDaysPerWeek = state.workoutDaysPerWeek,
                bmi = bmi,
                tdee = tdee,
                isOnboardingCompleted = true
            )
            userRepository.saveUser(user)
            syncRepository.syncPendingChanges()
            _uiState.update { it.copy(isCompleted = true) }
        }
    }

    private fun calculateBmi(heightCm: Float, weightKg: Float): Float {
        val heightM = (heightCm / 100f).coerceAtLeast(0.1f)
        return weightKg / (heightM * heightM)
    }

    private fun calculateTdee(
        weightKg: Float,
        heightCm: Float,
        age: Int,
        gender: String,
        workoutDaysPerWeek: Int
    ): Float {
        val bmr = if (gender == "female") {
            10f * weightKg + 6.25f * heightCm - 5f * age - 161f
        } else {
            10f * weightKg + 6.25f * heightCm - 5f * age + 5f
        }
        val activityMultiplier = when {
            workoutDaysPerWeek >= 6 -> 1.725f
            workoutDaysPerWeek >= 4 -> 1.55f
            workoutDaysPerWeek >= 2 -> 1.375f
            else -> 1.2f
        }
        return bmr * activityMultiplier
    }
}
