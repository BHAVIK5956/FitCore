package com.aurix.fitcore.domain.calculator

import com.aurix.fitcore.data.model.Gender

object StepDistanceCalculator {

    private const val STRIDE_MALE = 0.415f
    private const val STRIDE_FEMALE = 0.413f

    fun calculateDistanceKm(steps: Int, heightCm: Float, gender: Gender): Float {
        val strideFactor = when (gender) {
            Gender.MALE -> STRIDE_MALE
            Gender.FEMALE -> STRIDE_FEMALE
        }
        val strideLengthCm = heightCm * strideFactor
        return steps * strideLengthCm / 100000f // cm to km
    }
}
