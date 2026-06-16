package com.aurix.fitcore.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aurix.fitcore.data.model.*
import com.aurix.fitcore.data.repository.DailyLogRepository
import com.aurix.fitcore.data.repository.HealthSnapshotRepository
import com.aurix.fitcore.data.repository.UserProfileRepository
import com.aurix.fitcore.domain.calculator.*
import com.aurix.fitcore.sensor.StepSensorRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

data class DashboardUiState(
    val isLoading: Boolean = true,
    val steps: Int = 0,
    val dailyStepGoal: Int = 10000,
    val stepProgress: Float = 0f,
    val distanceKm: Float = 0f,
    val caloriesBurned: Float = 0f,
    val bmi: Float = 0f,
    val bmiCategory: BmiCategory = BmiCategory.NORMAL,
    val waterIntakeMl: Int = 0,
    val dailyWaterGoalMl: Int = 2450,
    val waterProgress: Float = 0f,
    val userName: String = "",
    val errorMessage: String? = null
)

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val userProfileRepository: UserProfileRepository,
    private val dailyLogRepository: DailyLogRepository,
    private val healthSnapshotRepository: HealthSnapshotRepository,
    private val stepSensorRepository: StepSensorRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    init {
        observeDashboard()
    }

    @OptIn(FlowPreview::class)
    private fun observeDashboard() {
        viewModelScope.launch {
            // Trigger daily snapshot computation if missing
            val today = LocalDate.now()
            val latestSnap = healthSnapshotRepository.getLatest()
            // Snapshot computation is handled reactively below
            
            combine(
                userProfileRepository.getProfile(),
                stepSensorRepository.observeTodaySteps()
                    .distinctUntilChanged()
                    .debounce(500L),
                dailyLogRepository.getTodayLog(),
                healthSnapshotRepository.getLatest()
            ) { profile, todaySteps, todayLog, latestSnapshot ->
                // Compute snapshot if profile exists and no snapshot for today
                if (profile != null && latestSnapshot?.date != today) {
                    healthSnapshotRepository.computeAndSaveSnapshot(profile)
                }
                if (profile == null) {
                    DashboardUiState(isLoading = false, userName = "User")
                } else {
                    val distance = StepDistanceCalculator.calculateDistanceKm(
                        todaySteps, profile.heightCm, profile.gender
                    )
                    val calories = CalorieCalculator.caloriesFromSteps(
                        todaySteps, profile.weightKg
                    )
                    val waterGoal = WaterIntakeCalculator.calculateDailyWaterIntake(
                        profile.weightKg, profile.activityLevel
                    )

                    val bmi = latestSnapshot?.bmi
                        ?: BmiCalculator.calculateBmi(profile.weightKg, profile.heightCm)
                    val bmiCategory = latestSnapshot?.bmiCategory
                        ?: BmiCalculator.categorize(bmi)

                    val currentWater = todayLog?.waterIntakeMl ?: 0

                    DashboardUiState(
                        isLoading = false,
                        steps = todaySteps,
                        dailyStepGoal = profile.dailyStepGoal,
                        stepProgress = (todaySteps.toFloat() / profile.dailyStepGoal)
                            .coerceIn(0f, 1f),
                        distanceKm = distance,
                        caloriesBurned = calories,
                        bmi = bmi,
                        bmiCategory = bmiCategory,
                        waterIntakeMl = currentWater,
                        dailyWaterGoalMl = waterGoal,
                        waterProgress = (currentWater.toFloat() / waterGoal)
                            .coerceIn(0f, 1f),
                        userName = profile.name
                    )
                }
            }.catch { e ->
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = e.message)
                }
            }.collect { state ->
                _uiState.value = state
            }
        }
    }

    fun addWater(ml: Int) {
        viewModelScope.launch {
            val current = _uiState.value.waterIntakeMl
            dailyLogRepository.updateWaterIntake(current + ml)
        }
    }

    fun refresh() {
        _uiState.update { it.copy(isLoading = true) }
        observeDashboard()
    }
}
