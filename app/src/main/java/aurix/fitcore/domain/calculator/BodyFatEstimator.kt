package com.aurix.fitcore.domain.calculator

import com.aurix.fitcore.data.model.Gender

object BodyFatEstimator {

    fun estimateBodyFat(bmi: Float, age: Int, gender: Gender): Float {
        val genderFactor = when (gender) {
            Gender.MALE -> 1f
            Gender.FEMALE -> 0f
        }
        return 1.20f * bmi + 0.23f * age - 10.8f * genderFactor - 5.4f
    }
}
