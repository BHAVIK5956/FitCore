package com.aurix.fitcore.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate

@Entity(tableName = "health_snapshot")
data class HealthSnapshot(
    @PrimaryKey
    val date: LocalDate,
    val bmi: Float = 0f,
    val bmiCategory: BmiCategory = BmiCategory.NORMAL,
    val bmr: Float = 0f,
    val tdee: Float = 0f,
    val bodyFatEstimate: Float = 0f
)
