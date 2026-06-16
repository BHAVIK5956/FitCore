package com.aurix.fitcore.data.repository

import com.aurix.fitcore.data.local.HealthSnapshotDao
import com.aurix.fitcore.data.model.*
import com.aurix.fitcore.domain.calculator.*
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class HealthSnapshotRepository @Inject constructor(
    private val healthSnapshotDao: HealthSnapshotDao
) {
    fun getAllOrdered(): Flow<List<HealthSnapshot>> = healthSnapshotDao.getAllOrderedByDate()

    fun getLatest(): Flow<HealthSnapshot?> = healthSnapshotDao.getLatest()

    suspend fun computeAndSaveSnapshot(profile: UserProfile) {
        val bmi = BmiCalculator.calculateBmi(profile.weightKg, profile.heightCm)
        val bmiCategory = BmiCalculator.categorize(bmi)
        val bmr = BmrCalculator.calculateBmr(
            profile.weightKg, profile.heightCm, profile.age, profile.gender
        )
        val tdee = TdeeCalculator.calculateTdee(bmr, profile.activityLevel)
        val bodyFat = BodyFatEstimator.estimateBodyFat(bmi, profile.age, profile.gender)

        val snapshot = HealthSnapshot(
            date = LocalDate.now(),
            bmi = bmi,
            bmiCategory = bmiCategory,
            bmr = bmr,
            tdee = tdee,
            bodyFatEstimate = bodyFat
        )
        healthSnapshotDao.insert(snapshot)
    }
}
