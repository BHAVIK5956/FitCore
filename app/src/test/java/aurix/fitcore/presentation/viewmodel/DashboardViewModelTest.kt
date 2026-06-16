package com.aurix.fitcore.presentation.viewmodel

import app.cash.turbine.test
import com.aurix.fitcore.data.model.*
import com.aurix.fitcore.data.repository.DailyLogRepository
import com.aurix.fitcore.data.repository.HealthSnapshotRepository
import com.aurix.fitcore.data.repository.UserProfileRepository
import com.aurix.fitcore.domain.calculator.*
import com.aurix.fitcore.sensor.StepSensorRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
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
class DashboardViewModelTest {

    @Mock
    private lateinit var userProfileRepository: UserProfileRepository

    @Mock
    private lateinit var dailyLogRepository: DailyLogRepository

    @Mock
    private lateinit var healthSnapshotRepository: HealthSnapshotRepository

    @Mock
    private lateinit var stepSensorRepository: StepSensorRepository

    private val testDispatcher = UnconfinedTestDispatcher()
    private lateinit var viewModel: DashboardViewModel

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

    private val testSteps = 5000

    @Before
    fun setup() {
        MockitoAnnotations.openMocks(this)
        Dispatchers.setMain(testDispatcher)

        whenever(userProfileRepository.getProfile()).thenReturn(flowOf(testProfile))
        whenever(stepSensorRepository.observeTodaySteps()).thenReturn(flowOf(testSteps))
        whenever(dailyLogRepository.getTodayLog()).thenReturn(flowOf(null))
        whenever(healthSnapshotRepository.getLatest()).thenReturn(flowOf(null))

        viewModel = DashboardViewModel(
            userProfileRepository,
            dailyLogRepository,
            healthSnapshotRepository,
            stepSensorRepository
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun dashboardUiState_matchesExpectedCalculatorOutputs() = runTest {
        viewModel.uiState.test {
            val state = awaitItem()
            while (state.isLoading) {
                awaitItem()
            }

            // Verify steps
            assertEquals(testSteps, state.steps)

            // Verify distance calculation
            val expectedDistance = StepDistanceCalculator.calculateDistanceKm(
                testSteps, testProfile.heightCm, testProfile.gender
            )
            assertEquals(expectedDistance, state.distanceKm, 0.01f)

            // Verify calories
            val expectedCalories = CalorieCalculator.caloriesFromSteps(
                testSteps, testProfile.weightKg
            )
            assertEquals(expectedCalories, state.caloriesBurned, 0.1f)

            // Verify BMI
            val expectedBmi = BmiCalculator.calculateBmi(
                testProfile.weightKg, testProfile.heightCm
            )
            assertEquals(expectedBmi, state.bmi, 0.1f)

            // Verify BMI category
            assertEquals(BmiCalculator.categorize(expectedBmi), state.bmiCategory)

            // Verify step progress
            val expectedProgress = testSteps.toFloat() / testProfile.dailyStepGoal
            assertEquals(expectedProgress, state.stepProgress, 0.01f)

            // Verify water goal
            val expectedWater = WaterIntakeCalculator.calculateDailyWaterIntake(
                testProfile.weightKg, testProfile.activityLevel
            )
            assertEquals(expectedWater, state.dailyWaterGoalMl)

            // Verify user name
            assertEquals("Bhavik", state.userName)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun dashboardUiState_stepProgress_clampsToMaxOne() = runTest {
        // Return steps higher than goal
        whenever(stepSensorRepository.observeTodaySteps()).thenReturn(flowOf(15000))

        val vm = DashboardViewModel(
            userProfileRepository,
            dailyLogRepository,
            healthSnapshotRepository,
            stepSensorRepository
        )

        vm.uiState.test {
            val state = awaitItem()
            while (state.isLoading) {
                awaitItem()
            }
            assertTrue("Step progress should not exceed 1.0", state.stepProgress <= 1.0f)
            assertEquals(1.0f, state.stepProgress, 0.01f)
            cancelAndIgnoreRemainingEvents()
        }
    }
}
