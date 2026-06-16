package com.aurix.fitcore.domain.calculator

object CalorieCalculator {

    private const val MET_WALKING = 3.5f
    private const val STEPS_PER_MINUTE = 100f

    fun caloriesFromSteps(steps: Int, weightKg: Float): Float {
        val timeHours = steps / (STEPS_PER_MINUTE * 60f)
        return MET_WALKING * weightKg * timeHours
    }
}
