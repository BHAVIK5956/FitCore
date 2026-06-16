package com.aurix.fitcore.presentation.viewmodel

import app.cash.turbine.test
import com.aurix.fitcore.data.model.*
import com.aurix.fitcore.data.repository.HealthSnapshotRepository
import com.aurix.fitcore.data.repository.UserProfileRepository
import com.aurix.fitcore.domain.calculator.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.mockito.Mock
import org.mockito.MockitoAnnotations
import org.mockito.kotlin.whenever

@OptIn(ExperimentalCoroutinesApi::class)
class HealthAnalysisViewModelTest {

    @Mock
    private lateinit var userProfileRepository: UserProfileRepository

    @Mock
    private lateinit var healthSnapshotRepository: HealthSnapshotRepository

    private val testDispatcher = UnconfinedTestDispatcher()
    private lateinit var viewModel: HealthAnalysisViewModel

    private val testProfile = UserProfile(
        id = 1,
        name = "Bhavik",
        age = 18,
        gender = Gender.MALE,
        heightCm = 175f,
        weightKg = 70f,
        activityLevel = ActivityLevel.MODERATE,
        goal = Goal.MAINTAIN,
        dailyStepGoal = 10000
    )

    @Before
    fun setup() {
        MockitoAnnotations.openMocks(this)
        Dispatchers.setMain(testDispatcher)

        whenever(userProfileRepository.getProfile()).thenReturn(flowOf(testProfile))
        whenever(healthSnapshotRepository.getLatest()).thenReturn(flowOf(null))

        viewModel = HealthAnalysisViewModel(
            userProfileRepository,
            healthSnapshotRepository
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun healthAnalysisUiState_matchesCalculatorOutputs() = runTest {
        viewModel.uiState.test {
            val state = awaitItem()
            while (state.isLoading) {
                awaitItem()
            }

            // Verify BMI
            val expectedBmi = BmiCalculator.calculateBmi(70f, 175f)
            assertEquals(expectedBmi, state.bmi, 0.1f)

            // Verify BMR (Mifflin-St Jeor for male)
            val expectedBmr = BmrCalculator.calculateBmr(70f, 175f, 18, Gender.MALE)
            assertEquals(expectedBmr, state.bmr, 0.1f)

            // Verify TDEE
            val expectedTdee = TdeeCalculator.calculateTdee(expectedBmr, ActivityLevel.MODERATE)
            assertEquals(expectedTdee, state.tdee, 0.1f)

            // Verify ideal weight range
            val (expectedMin, expectedMax) = IdealWeightCalculator.calculateIdealWeightRange(175f)
            assertEquals(expectedMin, state.idealWeightMin, 0.5f)
            assertEquals(expectedMax, state.idealWeightMax, 0.5f)

            // Verify body fat estimate
            val expectedBf = BodyFatEstimator.estimateBodyFat(expectedBmi, 18, Gender.MALE)
            assertEquals(expectedBf, state.bodyFatEstimate, 0.1f)

            // Verify calorie goals
            assertEquals((expectedTdee - 500f).coerceAtLeast(1200f).toInt(), state.calorieGoalLose)
            assertEquals(expectedTdee.toInt(), state.calorieGoalMaintain)
            assertEquals((expectedTdee + 500f).toInt(), state.calorieGoalGain)

            // Verify water intake
            val expectedWater = WaterIntakeCalculator.calculateDailyWaterIntake(
                70f, ActivityLevel.MODERATE
            )
            assertEquals(expectedWater, state.waterIntakeMl)

            // Verify health risks are populated
            assertTrue("Health risks should not be empty", state.healthRisks.isNotEmpty())

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun healthAnalysisUiState_obeseProfile_showsRisks() = runTest {
        val obeseProfile = testProfile.copy(weightKg = 120f)
        whenever(userProfileRepository.getProfile()).thenReturn(flowOf(obeseProfile))

        val vm = HealthAnalysisViewModel(
            userProfileRepository,
            healthSnapshotRepository
        )

        vm.uiState.test {
            val state = awaitItem()
            while (state.isLoading) {
                awaitItem()
            }

            // BMI should be in obese range
            val bmi = BmiCalculator.calculateBmi(120f, 175f)
            assertEquals(bmi, state.bmi, 0.1f)
            assertTrue("BMI category should be obese", state.bmiCategory in listOf(
                BmiCategory.OBESE_1, BmiCategory.OBESE_2, BmiCategory.OBESE_3
            ))

            // Should have multiple risk flags
            assertTrue("Obese should have multiple risks", state.healthRisks.size >= 3)

            // Calorie goal for lose should have floor of 1200
            assertTrue("Lose calories should be >= 1200", state.calorieGoalLose >= 1200)

            cancelAndIgnoreRemainingEvents()
        }
    }
}
