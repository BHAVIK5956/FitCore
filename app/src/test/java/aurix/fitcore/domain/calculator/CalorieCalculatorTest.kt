package com.aurix.fitcore.domain.calculator

import org.junit.Assert.assertEquals
import org.junit.Test

class CalorieCalculatorTest {

    @Test
    fun caloriesFromSteps_normalWalk() {
        // 10000 steps, 70kg -> timeHours = 10000/(100*60) = 1.667h
        // calories = 3.5 * 70 * 1.667 = 408.3
        val cal = CalorieCalculator.caloriesFromSteps(10000, 70f)
        assertEquals(408.3f, cal, 1f)
    }

    @Test
    fun caloriesFromSteps_zeroSteps() {
        val cal = CalorieCalculator.caloriesFromSteps(0, 70f)
        assertEquals(0f, cal, 0.01f)
    }
}
