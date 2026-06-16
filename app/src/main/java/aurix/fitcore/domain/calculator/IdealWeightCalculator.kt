package com.aurix.fitcore.domain.calculator

object IdealWeightCalculator {

    private const val LOW_BMI = 18.5f
    private const val HIGH_BMI = 24.9f

    fun calculateIdealWeightRange(heightCm: Float): Pair<Float, Float> {
        val heightM = heightCm / 100f
        val low = LOW_BMI * heightM * heightM
        val high = HIGH_BMI * heightM * heightM
        return Pair(low, high)
    }
}
