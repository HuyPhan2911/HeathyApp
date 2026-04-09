package com.example.fitapp.presentation.calculator

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fitapp.data.repository.SyncRepository
import com.example.fitapp.data.repository.UserRepository
import com.example.fitapp.domain.usecase.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CalculatorUiState(
    val selectedTab: Int = 0, // 0=BMI, 1=BodyFat, 2=TDEE, 3=Macro

    // Common inputs
    val weightKg: Float = 70f,
    val heightCm: Float = 170f,
    val age: Int = 25,
    val isMale: Boolean = true,

    // Body Fat inputs
    val neckCm: Float = 37f,
    val waistCm: Float = 80f,
    val bellyWaistCm: Float = 80f,
    val hipCm: Float = 95f,

    // TDEE inputs
    val activityLevel: CalculateTDEEUseCase.ActivityLevel = CalculateTDEEUseCase.ActivityLevel.MODERATELY_ACTIVE,

    // Macro inputs
    val goal: String = "weight_loss",

    // Results
    val bmi: Float = 0f,
    val bmiCategory: String = "",
    val bodyFatPercent: Float = 0f,
    val bodyFatCategory: String = "",
    val bmr: Float = 0f,
    val tdee: Float = 0f,
    val proteinGrams: Float = 0f,
    val carbGrams: Float = 0f,
    val fatGrams: Float = 0f,
    val proteinPercent: Int = 30,
    val carbPercent: Int = 40,
    val fatPercent: Int = 30,

    val savedSuccess: Boolean = false
)

@HiltViewModel
class CalculatorViewModel @Inject constructor(
    private val calculateBMIUseCase: CalculateBMIUseCase,
    private val calculateBodyFatUseCase: CalculateBodyFatUseCase,
    private val calculateTDEEUseCase: CalculateTDEEUseCase,
    private val userRepository: UserRepository,
    private val syncRepository: SyncRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CalculatorUiState())
    val uiState: StateFlow<CalculatorUiState> = _uiState.asStateFlow()

    init {
        calculate()
    }

    fun onTabSelected(tab: Int) {
        _uiState.update { it.copy(selectedTab = tab, savedSuccess = false) }
    }

    fun onWeightChanged(weight: Float) {
        _uiState.update { it.copy(weightKg = weight, savedSuccess = false) }
        calculate()
    }

    fun onHeightChanged(height: Float) {
        _uiState.update { it.copy(heightCm = height, savedSuccess = false) }
        calculate()
    }

    fun onAgeChanged(age: Int) {
        _uiState.update { it.copy(age = age, savedSuccess = false) }
        calculate()
    }

    fun onGenderChanged(isMale: Boolean) {
        _uiState.update { it.copy(isMale = isMale, savedSuccess = false) }
        calculate()
    }

    fun onNeckChanged(neck: Float) {
        _uiState.update { it.copy(neckCm = neck, savedSuccess = false) }
        calculate()
    }

    fun onWaistChanged(waist: Float) {
        _uiState.update { it.copy(waistCm = waist, bellyWaistCm = waist, savedSuccess = false) }
        calculate()
    }

    fun onHipChanged(hip: Float) {
        _uiState.update { it.copy(hipCm = hip, savedSuccess = false) }
        calculate()
    }

    fun onActivityLevelChanged(level: CalculateTDEEUseCase.ActivityLevel) {
        _uiState.update { it.copy(activityLevel = level, savedSuccess = false) }
        calculate()
    }

    fun onGoalChanged(goal: String) {
        _uiState.update { it.copy(goal = goal, savedSuccess = false) }
        calculateMacros()
    }

    private fun calculate() {
        val state = _uiState.value

        // BMI
        val bmi = calculateBMIUseCase(state.weightKg, state.heightCm)

        // Body Fat
        val bodyFat = if (state.isMale) {
            calculateBodyFatUseCase.forMale(state.neckCm, state.bellyWaistCm, state.heightCm)
        } else {
            calculateBodyFatUseCase.forFemale(state.neckCm, state.waistCm, state.hipCm, state.heightCm)
        }

        // TDEE
        val bmr = calculateTDEEUseCase.calculateBMR(state.weightKg, state.heightCm, state.age, state.isMale)
        val tdee = calculateTDEEUseCase.calculateTDEE(bmr, state.activityLevel)

        _uiState.update { it.copy(
            bmi = bmi,
            bmiCategory = calculateBMIUseCase.getBMICategory(bmi),
            bodyFatPercent = bodyFat,
            bodyFatCategory = calculateBodyFatUseCase.getBodyFatCategory(bodyFat, state.isMale),
            bmr = bmr,
            tdee = tdee
        )}

        calculateMacros()
    }

    private fun calculateMacros() {
        val state = _uiState.value
        val tdee = state.tdee

        val (proteinPct, carbPct, fatPct) = when (state.goal) {
            "muscle_gain" -> Triple(30, 50, 20)
            "weight_loss" -> Triple(40, 30, 30)
            else -> Triple(25, 50, 25) // maintain
        }

        val proteinCal = tdee * proteinPct / 100
        val carbCal = tdee * carbPct / 100
        val fatCal = tdee * fatPct / 100

        _uiState.update { it.copy(
            proteinGrams = proteinCal / 4,   // 4 cal/g protein
            carbGrams = carbCal / 4,          // 4 cal/g carb
            fatGrams = fatCal / 9,            // 9 cal/g fat
            proteinPercent = proteinPct,
            carbPercent = carbPct,
            fatPercent = fatPct
        )}
    }

    fun saveToDatabase() {
        viewModelScope.launch {
            val state = _uiState.value
            userRepository.updateHealthMetrics(
                weightKg = state.weightKg,
                bmi = state.bmi,
                bodyFatPercent = state.bodyFatPercent,
                tdee = state.tdee,
                heightCm = state.heightCm,
                age = state.age,
                gender = if (state.isMale) "male" else "female"
            )
            syncRepository.syncPendingChanges()
            _uiState.update { it.copy(savedSuccess = true) }
        }
    }
}
