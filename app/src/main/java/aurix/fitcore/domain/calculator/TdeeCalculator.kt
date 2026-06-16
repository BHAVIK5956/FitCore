package com.aurix.fitcore.domain.calculator

import com.aurix.fitcore.data.model.ActivityLevel

object TdeeCalculator {

    fun calculateTdee(bmr: Float, activityLevel: ActivityLevel): Float {
        val multiplier = when (activityLevel) {
            ActivityLevel.SEDENTARY -> 1.2f
            ActivityLevel.LIGHT -> 1.375f
            ActivityLevel.MODERATE -> 1.55f
            ActivityLevel.ACTIVE -> 1.725f
            ActivityLevel.EXTRA_ACTIVE -> 1.9f
        }
        return bmr * multiplier
    }
}
