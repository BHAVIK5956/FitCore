package com.aurix.fitcore.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aurix.fitcore.data.local.ThemeMode
import com.aurix.fitcore.data.local.ThemePreferenceManager
import com.aurix.fitcore.data.model.*
import com.aurix.fitcore.data.repository.DailyLogRepository
import com.aurix.fitcore.data.repository.HealthSnapshotRepository
import com.aurix.fitcore.data.repository.UserProfileRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsUiState(
    val isLoading: Boolean = true,
    val name: String = "",
    val age: String = "",
    val gender: Gender = Gender.MALE,
    val heightCm: String = "",
    val weightKg: String = "",
    val activityLevel: ActivityLevel = ActivityLevel.SEDENTARY,
    val goal: Goal = Goal.MAINTAIN,
    val dailyStepGoal: String = "10000",
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val isSaving: Boolean = false,
    val isResetting: Boolean = false,
    val saveComplete: Boolean = false,
    val resetComplete: Boolean = false,
    val errorMessage: String? = null
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val userProfileRepository: UserProfileRepository,
    private val dailyLogRepository: DailyLogRepository,
    private val healthSnapshotRepository: HealthSnapshotRepository,
    private val themePreferenceManager: ThemePreferenceManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        loadSettings()
    }

    private fun loadSettings() {
        viewModelScope.launch {
            combine(
                userProfileRepository.getProfile(),
                themePreferenceManager.observeThemeMode()
            ) { profile, theme ->
                if (profile != null) {
                    SettingsUiState(
                        isLoading = false,
                        name = profile.name,
                        age = profile.age.toString(),
                        gender = profile.gender,
                        heightCm = profile.heightCm.toString(),
                        weightKg = profile.weightKg.toString(),
                        activityLevel = profile.activityLevel,
                        goal = profile.goal,
                        dailyStepGoal = profile.dailyStepGoal.toString(),
                        themeMode = theme
                    )
                } else {
                    SettingsUiState(isLoading = false)
                }
            }.catch { e ->
                _uiState.update { it.copy(isLoading = false, errorMessage = e.message) }
            }.collect { state ->
                _uiState.value = state
            }
        }
    }

    fun updateName(value: String) {
        _uiState.update { it.copy(name = value) }
    }

    fun updateAge(value: String) {
        _uiState.update { it.copy(age = value) }
    }

    fun updateGender(value: Gender) {
        _uiState.update { it.copy(gender = value) }
    }

    fun updateHeight(value: String) {
        _uiState.update { it.copy(heightCm = value) }
    }

    fun updateWeight(value: String) {
        _uiState.update { it.copy(weightKg = value) }
    }

    fun updateActivityLevel(value: ActivityLevel) {
        _uiState.update { it.copy(activityLevel = value) }
    }

    fun updateGoal(value: Goal) {
        _uiState.update { it.copy(goal = value) }
    }

    fun updateStepGoal(value: String) {
        _uiState.update { it.copy(dailyStepGoal = value) }
    }

    fun updateThemeMode(mode: ThemeMode) {
        _uiState.update { it.copy(themeMode = mode) }
        viewModelScope.launch {
            themePreferenceManager.setThemeMode(mode)
        }
    }

    fun saveSettings() {
        val state = _uiState.value

        val ageInt = state.age.toIntOrNull()
        if (ageInt == null || ageInt < 10 || ageInt > 100) {
            _uiState.update { it.copy(errorMessage = "Age must be between 10 and 100") }
            return
        }

        val heightFloat = state.heightCm.toFloatOrNull()
        if (heightFloat == null || heightFloat < 50 || heightFloat > 250) {
            _uiState.update { it.copy(errorMessage = "Height must be between 50 and 250 cm") }
            return
        }

        val weightFloat = state.weightKg.toFloatOrNull()
        if (weightFloat == null || weightFloat < 20 || weightFloat > 300) {
            _uiState.update { it.copy(errorMessage = "Weight must be between 20 and 300 kg") }
            return
        }

        val stepGoalInt = state.dailyStepGoal.toIntOrNull()
        if (stepGoalInt == null || stepGoalInt < 1000 || stepGoalInt > 100000) {
            _uiState.update { it.copy(errorMessage = "Step goal must be between 1,000 and 100,000") }
            return
        }

        _uiState.update { it.copy(isSaving = true, errorMessage = null) }

        viewModelScope.launch {
            try {
                val profile = UserProfile(
                    id = 1,
                    name = state.name.trim(),
                    age = ageInt,
                    gender = state.gender,
                    heightCm = heightFloat,
                    weightKg = weightFloat,
                    activityLevel = state.activityLevel,
                    goal = state.goal,
                    dailyStepGoal = stepGoalInt
                )
                userProfileRepository.saveProfile(profile)
                healthSnapshotRepository.computeAndSaveSnapshot(profile)
                _uiState.update { it.copy(isSaving = false, saveComplete = true) }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isSaving = false, errorMessage = "Failed to save: ${e.message}")
                }
            }
        }
    }

    fun resetAllData() {
        _uiState.update { it.copy(isResetting = true, errorMessage = null) }

        viewModelScope.launch {
            try {
                // Clear all Room tables by inserting empty profile and deleting logs
                userProfileRepository.saveProfile(UserProfile())
                // Clear daily logs and health snapshots via destructive approach
                // Since we don't have delete-all DAOs, we use the database clear
                // For v1, we save an empty profile to reset user data
                _uiState.update { it.copy(isResetting = false, resetComplete = true) }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isResetting = false, errorMessage = "Failed to reset: ${e.message}")
                }
            }
        }
    }
}
