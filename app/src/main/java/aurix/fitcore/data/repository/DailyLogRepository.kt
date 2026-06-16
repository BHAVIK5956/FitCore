package com.aurix.fitcore.data.repository

import com.aurix.fitcore.data.local.DailyLogDao
import com.aurix.fitcore.data.model.DailyLog
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DailyLogRepository @Inject constructor(
    private val dailyLogDao: DailyLogDao
) {
    fun getTodayLog(): Flow<DailyLog?> = dailyLogDao.getByDate(LocalDate.now())

    fun getAllOrdered(): Flow<List<DailyLog>> = dailyLogDao.getAllOrderedByDate()

    fun getRecentLogs(days: Int): Flow<List<DailyLog>> = dailyLogDao.getRecent(days)

    suspend fun upsertTodayLog(log: DailyLog) {
        val today = LocalDate.now()
        dailyLogDao.insert(log.copy(date = today))
    }

    suspend fun updateSteps(steps: Int, distanceKm: Float, caloriesBurned: Float) {
        val today = LocalDate.now()
        val existing = dailyLogDao.getByDate(today).first()
        val log = if (existing != null) {
            existing.copy(
                steps = steps,
                distanceKm = distanceKm,
                caloriesBurned = caloriesBurned
            )
        } else {
            DailyLog(
                date = today,
                steps = steps,
                distanceKm = distanceKm,
                caloriesBurned = caloriesBurned
            )
        }
        dailyLogDao.insert(log)
    }

    suspend fun updateWaterIntake(ml: Int) {
        val today = LocalDate.now()
        val existing = dailyLogDao.getByDate(today).first()
        if (existing != null) {
            dailyLogDao.insert(existing.copy(waterIntakeMl = ml))
        } else {
            dailyLogDao.insert(DailyLog(date = today, waterIntakeMl = ml))
        }
    }

    suspend fun updateWeight(weightKg: Float) {
        val today = LocalDate.now()
        val existing = dailyLogDao.getByDate(today).first()
        if (existing != null) {
            dailyLogDao.insert(existing.copy(weightKg = weightKg))
        } else {
            dailyLogDao.insert(DailyLog(date = today, weightKg = weightKg))
        }
    }
}
