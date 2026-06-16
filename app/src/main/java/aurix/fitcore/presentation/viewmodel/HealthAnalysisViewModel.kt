package com.aurix.fitcore.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import com.aurix.fitcore.data.model.*
import com.aurix.fitcore.data.repository.HealthSnapshotRepository
import com.aurix.fitcore.data.repository.UserProfileRepository
import com.aurix.fitcore.domain.calculator.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import javax.inject.Inject

data class HealthAnalysisUiState(
    val isLoading: Boolean = true,
    val bmi: Float = 0f,
    val bmiCategory: BmiCategory = BmiCategory.NORMAL,
    val bmr: Float = 0f,
    val tdee: Float = 0f,
    val idealWeightMin: Float = 0f,
    val idealWeightMax: Float = 0f,
    val bodyFatEstimate: Float = 0f,
    val calorieGoalLose: Int = 0,
    val calorieGoalMaintain: Int = 0,
    val calorieGoalGain: Int = 0,
    val waterIntakeMl: Int = 0,
    val healthRisks: List<String> = emptyList(),
    val userName: String = "",
    val errorMessage: String? = null
)

@HiltViewModel
class HealthAnalysisViewModel @Inject constructor(
    private val userProfileRepository: UserProfileRepository,
    private val healthSnapshotRepository: HealthSnapshotRepository
) : ViewModel() {

    val uiState: StateFlow<HealthAnalysisUiState> =
        combine(
                userProfileRepository.getProfile(),
                healthSnapshotRepository.getLatest()
            ) { profile, snapshot ->
                if (profile == null) {
                    HealthAnalysisUiState(isLoading = false)
                } else {
                    val bmi = snapshot?.bmi
                        ?: BmiCalculator.calculateBmi(profile.weightKg, profile.heightCm)
                    val bmiCategory = snapshot?.bmiCategory
                        ?: BmiCalculator.categorize(bmi)
                    val bmr = snapshot?.bmr
                        ?: BmrCalculator.calculateBmr(
                            profile.weightKg, profile.heightCm, profile.age, profile.gender
                        )
                    val tdee = snapshot?.tdee
                        ?: TdeeCalculator.calculateTdee(bmr, profile.activityLevel)
                    val bodyFat = snapshot?.bodyFatEstimate
                        ?: BodyFatEstimator.estimateBodyFat(bmi, profile.age, profile.gender)
                    val (idealMin, idealMax) = IdealWeightCalculator.calculateIdealWeightRange(
                        profile.heightCm
                    )
                    val waterIntake = WaterIntakeCalculator.calculateDailyWaterIntake(
                        profile.weightKg, profile.activityLevel
                    )
                    val risks = HealthRiskAnalyzer.analyze(bmiCategory)

                    val loseCal = (tdee - 500f).coerceAtLeast(1200f).toInt()
                    val gainCal = (tdee + 500f).toInt()

                    HealthAnalysisUiState(
                        isLoading = false,
                        bmi = bmi,
                        bmiCategory = bmiCategory,
                        bmr = bmr,
                        tdee = tdee,
                        idealWeightMin = idealMin,
                        idealWeightMax = idealMax,
                        bodyFatEstimate = bodyFat,
                        calorieGoalLose = loseCal,
                        calorieGoalMaintain = tdee.toInt(),
                        calorieGoalGain = gainCal,
                        waterIntakeMl = waterIntake,
                        healthRisks = risks,
                        userName = profile.name
                    )
                }
            }
            .catch { e -> emit(HealthAnalysisUiState(isLoading = false, errorMessage = e.message)) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = HealthAnalysisUiState(isLoading = true)
            )
}
