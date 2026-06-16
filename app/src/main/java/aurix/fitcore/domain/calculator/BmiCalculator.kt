package com.aurix.fitcore.domain.calculator

import com.aurix.fitcore.data.model.BmiCategory
import kotlin.math.pow

object BmiCalculator {

    fun calculateBmi(weightKg: Float, heightCm: Float): Float {
        if (heightCm <= 0f) return 0f
        val heightM = heightCm / 100f
        return weightKg / (heightM * heightM)
    }

    fun categorize(bmi: Float): BmiCategory {
        return when {
            bmi < 18.5f -> BmiCategory.UNDERWEIGHT
            bmi < 25.0f -> BmiCategory.NORMAL
            bmi < 30.0f -> BmiCategory.OVERWEIGHT
            bmi < 35.0f -> BmiCategory.OBESE_1
            bmi < 40.0f -> BmiCategory.OBESE_2
            else -> BmiCategory.OBESE_3
        }
    }
}
