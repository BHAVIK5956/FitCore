package com.aurix.fitcore.domain.calculator

import com.aurix.fitcore.data.model.Gender
import org.junit.Assert.assertEquals
import org.junit.Test

class StepDistanceCalculatorTest {

    @Test
    fun calculateDistanceKm_male() {
        // stride = 175 * 0.415 = 72.625cm, distance = 10000 * 72.625 / 100000 = 7.2625km
        val dist = StepDistanceCalculator.calculateDistanceKm(10000, 175f, Gender.MALE)
        assertEquals(7.2625f, dist, 0.01f)
    }

    @Test
    fun calculateDistanceKm_female() {
        // stride = 165 * 0.413 = 68.145cm, distance = 5000 * 68.145 / 100000 = 3.40725km
        val dist = StepDistanceCalculator.calculateDistanceKm(5000, 165f, Gender.FEMALE)
        assertEquals(3.40725f, dist, 0.01f)
    }

    @Test
    fun calculateDistanceKm_zeroSteps() {
        val dist = StepDistanceCalculator.calculateDistanceKm(0, 175f, Gender.MALE)
        assertEquals(0f, dist, 0.01f)
    }
}
