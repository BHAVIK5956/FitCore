package com.aurix.fitcore.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate

@Entity(tableName = "daily_log")
data class DailyLog(
    @PrimaryKey
    val date: LocalDate,
    val steps: Int = 0,
    val distanceKm: Float = 0f,
    val weightKg: Float? = null,
    val waterIntakeMl: Int = 0,
    val caloriesBurned: Float = 0f
)
