package com.example.fitapp.presentation.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fitapp.data.model.User
import com.example.fitapp.data.model.UserProfile
import com.example.fitapp.data.repository.AuthRepository
import com.example.fitapp.data.repository.RealtimeDbRepository
import com.example.fitapp.data.repository.SyncRepository
import com.example.fitapp.data.repository.UserPreferencesRepository
import com.example.fitapp.data.repository.UserRepository
import com.example.fitapp.data.repository.WorkoutRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject

data class EditProfileDraft(
    val displayName: String,
    val heightCm: Float,
    val weightKg: Float,
    val age: Int,
    val gender: String,
    val goal: String,
    val level: String,
    val workoutDaysPerWeek: Int
)

data class ProfileUiState(
    val user: User? = null,
    val email: String = "",
    val totalWorkouts: Int = 0,
    val totalPrs: Int = 0,
    val streakDays: Int = 0,
    val gymModeEnabled: Boolean = false,
    val useMetricSystem: Boolean = true,
    val notificationsEnabled: Boolean = true,
    val language: String = "vi",
    val isLoading: Boolean = true,
    val isSaving: Boolean = false
)

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val workoutRepository: WorkoutRepository,
    private val authRepository: AuthRepository,
    private val realtimeDbRepository: RealtimeDbRepository,
    private val userPreferencesRepository: UserPreferencesRepository,
    private val syncRepository: SyncRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    private val _snackbarEvents = MutableSharedFlow<String>()
    val snackbarEvents: SharedFlow<String> = _snackbarEvents.asSharedFlow()

    private val _saveEvents = MutableSharedFlow<Unit>()
    val saveEvents: SharedFlow<Unit> = _saveEvents.asSharedFlow()

    init {
        combine(
            userRepository.getUser(),
            workoutRepository.getAllSessions(),
            workoutRepository.getAllPRs(),
            userPreferencesRepository.preferencesFlow
        ) { user, sessions, prs, preferences ->
            ProfileUiState(
                user = user,
                email = authRepository.currentUser?.email.orEmpty(),
                totalWorkouts = sessions.size,
                totalPrs = prs.size,
                streakDays = calculateStreak(sessions.map { it.date }),
                gymModeEnabled = preferences.gymModeEnabled,
                useMetricSystem = preferences.useMetricSystem,
                notificationsEnabled = preferences.notificationsEnabled,
                language = preferences.language,
                isLoading = false,
                isSaving = _uiState.value.isSaving
            )
        }.onEach {
            _uiState.value = it
        }.launchIn(viewModelScope)

        if (authRepository.currentUser != null) {
            viewModelScope.launch {
                syncRepository.pullFromFirebase()
            }
            realtimeDbRepository.observeUserProfile()
                .catch { }
                .onEach { remoteProfile ->
                    remoteProfile?.let { syncRemoteProfile(it) }
                }
                .launchIn(viewModelScope)
        }
    }

    fun toggleGymMode(enabled: Boolean) {
        viewModelScope.launch {
            userPreferencesRepository.setGymModeEnabled(enabled)
        }
    }

    fun toggleMetricSystem(enabled: Boolean) {
        viewModelScope.launch {
            userPreferencesRepository.setMetricSystemEnabled(enabled)
        }
    }

    fun toggleNotifications(enabled: Boolean) {
        viewModelScope.launch {
            userPreferencesRepository.setNotificationsEnabled(enabled)
        }
    }

    fun updateLanguage(language: String) {
        viewModelScope.launch {
            userPreferencesRepository.setLanguage(language)
        }
    }

    fun saveProfile(draft: EditProfileDraft) {
        viewModelScope.launch {
            val current = _uiState.value.user
            _uiState.value = _uiState.value.copy(isSaving = true)

            val updatedUser = User(
                id = current?.id ?: 0,
                name = draft.displayName,
                gender = draft.gender,
                age = draft.age,
                heightCm = draft.heightCm,
                weightKg = draft.weightKg,
                targetWeightKg = current?.targetWeightKg ?: draft.weightKg,
                goal = draft.goal,
                fitnessLevel = draft.level,
                workoutDaysPerWeek = draft.workoutDaysPerWeek,
                bmi = calculateBmi(draft.heightCm, draft.weightKg),
                bodyFatPercent = current?.bodyFatPercent ?: 0f,
                tdee = calculateTdee(draft.weightKg, draft.heightCm, draft.age, draft.gender, draft.workoutDaysPerWeek),
                isOnboardingCompleted = true
            )

            userRepository.saveUser(updatedUser)
            val syncResult = runCatching {
                realtimeDbRepository.saveUserProfile(updatedUser.toRemoteProfile(_uiState.value.email))
                syncRepository.syncPendingChanges()
            }
            _uiState.value = _uiState.value.copy(isSaving = false)
            syncResult
                .onSuccess {
                    _snackbarEvents.emit("Da luu ho so len local va Firebase")
                    _saveEvents.emit(Unit)
                }
                .onFailure { error ->
                    _snackbarEvents.emit("Da luu local nhung dong bo Firebase that bai: ${error.message}")
                }
        }
    }

    fun logout() {
        authRepository.logout()
    }

    private suspend fun syncRemoteProfile(profile: UserProfile) {
        val current = userRepository.getUserOnce()
        if (current == null || shouldReplace(current, profile)) {
            userRepository.saveUser(
                User(
                    id = current?.id ?: 0,
                    name = profile.displayName,
                    gender = profile.gender,
                    age = profile.age,
                    heightCm = profile.heightCm,
                    weightKg = profile.weightKg,
                    targetWeightKg = profile.targetWeightKg,
                    goal = profile.goal,
                    fitnessLevel = profile.level,
                    workoutDaysPerWeek = profile.workoutDaysPerWeek,
                    bmi = profile.bmi.takeIf { it > 0f } ?: calculateBmi(profile.heightCm, profile.weightKg),
                    bodyFatPercent = profile.bodyFatPercent,
                    tdee = profile.tdee,
                    isOnboardingCompleted = true
                )
            )
        }
    }

    private fun shouldReplace(local: User, remote: UserProfile): Boolean {
        return local.name != remote.displayName ||
            local.heightCm != remote.heightCm ||
            local.weightKg != remote.weightKg ||
            local.targetWeightKg != remote.targetWeightKg ||
            local.age != remote.age ||
            local.goal != remote.goal ||
            local.fitnessLevel != remote.level ||
            local.workoutDaysPerWeek != remote.workoutDaysPerWeek ||
            local.bmi != remote.bmi ||
            local.bodyFatPercent != remote.bodyFatPercent
    }

    private fun User.toRemoteProfile(email: String): UserProfile {
        return UserProfile(
            displayName = name,
            email = email,
            heightCm = heightCm,
            weightKg = weightKg,
            targetWeightKg = targetWeightKg,
            age = age,
            gender = gender,
            goal = goal,
            level = fitnessLevel,
            workoutDaysPerWeek = workoutDaysPerWeek,
            bmi = bmi,
            bodyFatPercent = bodyFatPercent,
            tdee = tdee
        )
    }

    private fun calculateBmi(heightCm: Float, weightKg: Float): Float {
        val heightM = (heightCm / 100f).coerceAtLeast(0.1f)
        return weightKg / (heightM * heightM)
    }

    private fun calculateTdee(weightKg: Float, heightCm: Float, age: Int, gender: String, workoutDays: Int): Float {
        val bmr = if (gender == "female") {
            10f * weightKg + 6.25f * heightCm - 5f * age - 161f
        } else {
            10f * weightKg + 6.25f * heightCm - 5f * age + 5f
        }
        val activityMultiplier = when {
            workoutDays >= 6 -> 1.725f
            workoutDays >= 4 -> 1.55f
            workoutDays >= 2 -> 1.375f
            else -> 1.2f
        }
        return bmr * activityMultiplier
    }

    private fun calculateStreak(sessionDates: List<Long>): Int {
        if (sessionDates.isEmpty()) return 0
        val normalizedDates = sessionDates.map { it / 86_400_000L }.toSet()
        var streak = 0
        var day = System.currentTimeMillis() / 86_400_000L
        while (normalizedDates.contains(day)) {
            streak++
            day--
        }
        return streak
    }
}
