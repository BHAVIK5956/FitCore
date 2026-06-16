package com.aurix.fitcore.debug

import com.aurix.fitcore.data.model.*
import com.aurix.fitcore.data.repository.DailyLogRepository
import com.aurix.fitcore.data.repository.HealthSnapshotRepository
import com.aurix.fitcore.data.repository.UserProfileRepository
import kotlinx.coroutines.flow.first
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.random.Random

/**
 * Debug-only helper to seed 30 days of realistic test data.
 * Accessible via long-press on Settings "About" row when BuildConfig.DEBUG = true.
 */
@Singleton
class SeedDataHelper @Inject constructor(
    private val userProfileRepository: UserProfileRepository,
    private val dailyLogRepository: DailyLogRepository,
    private val healthSnapshotRepository: HealthSnapshotRepository
) {
    suspend fun seed30Days() {
        val today = LocalDate.now()
        val random = Random(42) // Fixed seed for reproducibility

        // Ensure profile exists
        val profile = userProfileRepository.getProfile().first()
        if (profile == null) {
            userProfileRepository.saveProfile(
                UserProfile(
                    id = 1,
                    name = "Test User",
                    age = 25,
                    gender = Gender.MALE,
                    heightCm = 175f,
                    weightKg = 72f,
                    activityLevel = ActivityLevel.MODERATE,
                    goal = Goal.MAINTAIN,
                    dailyStepGoal = 10000
                )
            )
        }

        // Generate 30 days of daily logs
        for (i in 29 downTo 0) {
            val date = today.minusDays(i.toLong())
            val steps = random.nextInt(4000, 14000)
            val distance = steps * 0.0007f // rough km
            val calories = steps * 0.04f // rough kcal
            val water = random.nextInt(1500, 3500)
            val weight = 72f + random.nextFloat() * 2f - 1f // 71-73 kg range

            dailyLogRepository.upsertTodayLog(
                DailyLog(
                    date = date,
                    steps = steps,
                    distanceKm = distance,
                    weightKg = weight,
                    waterIntakeMl = water,
                    caloriesBurned = calories
                )
            )

            // Generate health snapshot for each day
            val bmi = com.aurix.fitcore.domain.calculator.BmiCalculator.calculateBmi(weight, 175f)
            val bmiCat = com.aurix.fitcore.domain.calculator.BmiCalculator.categorize(bmi)
            val bmr = com.aurix.fitcore.domain.calculator.BmrCalculator.calculateBmr(weight, 175f, 25, Gender.MALE)
            val tdee = com.aurix.fitcore.domain.calculator.TdeeCalculator.calculateTdee(bmr, ActivityLevel.MODERATE)
            val bodyFat = com.aurix.fitcore.domain.calculator.BodyFatEstimator.estimateBodyFat(bmi, 25, Gender.MALE)

            healthSnapshotRepository.computeAndSaveSnapshot(
                UserProfile(
                    id = 1,
                    name = "Test User",
                    age = 25,
                    gender = Gender.MALE,
                    heightCm = 175f,
                    weightKg = weight,
                    activityLevel = ActivityLevel.MODERATE,
                    goal = Goal.MAINTAIN,
                    dailyStepGoal = 10000
                )
            )
        }
    }

    suspend fun clearAllData() {
        userProfileRepository.saveProfile(UserProfile())
    }
}
