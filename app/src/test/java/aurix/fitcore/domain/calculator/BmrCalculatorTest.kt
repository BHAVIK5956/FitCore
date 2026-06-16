package com.aurix.fitcore.domain.calculator

import com.aurix.fitcore.data.model.Gender
import org.junit.Assert.assertEquals
import org.junit.Test

class BmrCalculatorTest {

    @Test
    fun calculateBmr_male() {
        // Male: 10*70 + 6.25*175 - 5*25 + 5 = 700 + 1093.75 - 125 + 5 = 1673.75
        val bmr = BmrCalculator.calculateBmr(70f, 175f, 25, Gender.MALE)
        assertEquals(1673.75f, bmr, 0.1f)
    }

    @Test
    fun calculateBmr_female() {
        // Female: 10*60 + 6.25*165 - 5*30 - 161 = 600 + 1031.25 - 150 - 161 = 1320.25
        val bmr = BmrCalculator.calculateBmr(60f, 165f, 30, Gender.FEMALE)
        assertEquals(1320.25f, bmr, 0.1f)
    }

    @Test
    fun calculateBmr_edgeCase_zeroValues() {
        val bmr = BmrCalculator.calculateBmr(0f, 0f, 0, Gender.MALE)
        assertEquals(5f, bmr, 0.01f)
    }
}
