package com.aurix.fitcore.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aurix.fitcore.data.model.*
import com.aurix.fitcore.data.repository.UserProfileRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class OnboardingUiState(
    val name: String = "",
    val age: String = "",
    val gender: Gender = Gender.MALE,
    val heightCm: String = "",
    val weightKg: String = "",
    val activityLevel: ActivityLevel = ActivityLevel.SEDENTARY,
    val goal: Goal = Goal.MAINTAIN,
    val dailyStepGoal: String = "10000",
    val isSaving: Boolean = false,
    val isComplete: Boolean = false,
    val errorMessage: String? = null
)

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val userProfileRepository: UserProfileRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(OnboardingUiState())
    val uiState: StateFlow<OnboardingUiState> = _uiState.asStateFlow()

    fun updateName(value: String) {
        _uiState.update { it.copy(name = value, errorMessage = null) }
    }

    fun updateAge(value: String) {
        _uiState.update { it.copy(age = value, errorMessage = null) }
    }

    fun updateGender(value: Gender) {
        _uiState.update { it.copy(gender = value) }
    }

    fun updateHeight(value: String) {
        _uiState.update { it.copy(heightCm = value, errorMessage = null) }
    }

    fun updateWeight(value: String) {
        _uiState.update { it.copy(weightKg = value, errorMessage = null) }
    }

    fun updateActivityLevel(value: ActivityLevel) {
        _uiState.update { it.copy(activityLevel = value) }
    }

    fun updateGoal(value: Goal) {
        _uiState.update { it.copy(goal = value) }
    }

    fun updateStepGoal(value: String) {
        _uiState.update { it.copy(dailyStepGoal = value, errorMessage = null) }
    }

    fun saveProfile() {
        val state = _uiState.value

        // Validation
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

        if (state.name.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Name cannot be empty") }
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
                _uiState.update { it.copy(isSaving = false, isComplete = true) }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isSaving = false, errorMessage = "Failed to save profile: ${e.message}")
                }
            }
        }
    }
}
