package com.aurix.fitcore.domain.calculator

import com.aurix.fitcore.data.model.ActivityLevel
import org.junit.Assert.assertEquals
import org.junit.Test

class TdeeCalculatorTest {

    @Test
    fun calculateTdee_sedentary() {
        val tdee = TdeeCalculator.calculateTdee(1673.75f, ActivityLevel.SEDENTARY)
        assertEquals(2008.5f, tdee, 0.1f)
    }

    @Test
    fun calculateTdee_active() {
        val tdee = TdeeCalculator.calculateTdee(1673.75f, ActivityLevel.ACTIVE)
        assertEquals(1673.75f * 1.725f, tdee, 0.1f)
    }

    @Test
    fun calculateTdee_extraActive() {
        val tdee = TdeeCalculator.calculateTdee(1500f, ActivityLevel.EXTRA_ACTIVE)
        assertEquals(2850f, tdee, 0.1f)
    }
}
