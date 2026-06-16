package com.aurix.fitcore.domain.calculator

import com.aurix.fitcore.data.model.ActivityLevel

object WaterIntakeCalculator {

    private const val ML_PER_KG = 35f
    private const val ACTIVE_BONUS = 500

    fun calculateDailyWaterIntake(weightKg: Float, activityLevel: ActivityLevel): Int {
        val base = (weightKg * ML_PER_KG).toInt()
        val bonus = if (activityLevel == ActivityLevel.ACTIVE || activityLevel == ActivityLevel.EXTRA_ACTIVE) {
            ACTIVE_BONUS
        } else {
            0
        }
        return base + bonus
    }
}
