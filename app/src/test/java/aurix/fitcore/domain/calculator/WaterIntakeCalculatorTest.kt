package com.aurix.fitcore.domain.calculator

import com.aurix.fitcore.data.model.ActivityLevel
import org.junit.Assert.assertEquals
import org.junit.Test

class WaterIntakeCalculatorTest {

    @Test
    fun calculateDailyWaterIntake_sedentary() {
        // 70kg * 35ml = 2450ml, no bonus
        val water = WaterIntakeCalculator.calculateDailyWaterIntake(70f, ActivityLevel.SEDENTARY)
        assertEquals(2450, water)
    }

    @Test
    fun calculateDailyWaterIntake_active() {
        // 70kg * 35ml = 2450ml + 500ml bonus = 2950ml
        val water = WaterIntakeCalculator.calculateDailyWaterIntake(70f, ActivityLevel.ACTIVE)
        assertEquals(2950, water)
    }

    @Test
    fun calculateDailyWaterIntake_extraActive() {
        val water = WaterIntakeCalculator.calculateDailyWaterIntake(80f, ActivityLevel.EXTRA_ACTIVE)
        assertEquals(80 * 35 + 500, water)
    }
}
