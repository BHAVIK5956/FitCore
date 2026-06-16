package com.aurix.fitcore.domain.calculator

import com.aurix.fitcore.data.model.Gender

object BmrCalculator {

    fun calculateBmr(weightKg: Float, heightCm: Float, age: Int, gender: Gender): Float {
        return when (gender) {
            Gender.MALE -> 10f * weightKg + 6.25f * heightCm - 5f * age + 5f
            Gender.FEMALE -> 10f * weightKg + 6.25f * heightCm - 5f * age - 161f
        }
    }
}
