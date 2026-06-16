package com.aurix.fitcore.domain.calculator

import com.aurix.fitcore.data.model.BmiCategory
import org.junit.Assert.assertEquals
import org.junit.Test

class BmiCalculatorTest {

    @Test
    fun calculateBmi_normalValue() {
        // 70kg, 175cm -> BMI = 70 / (1.75^2) = 22.86
        val bmi = BmiCalculator.calculateBmi(70f, 175f)
        assertEquals(22.86f, bmi, 0.1f)
    }

    @Test
    fun calculateBmi_edgeCase_zeroHeight() {
        val bmi = BmiCalculator.calculateBmi(70f, 0f)
        assertEquals(0f, bmi, 0.01f)
    }

    @Test
    fun categorize_underweight() {
        assertEquals(BmiCategory.UNDERWEIGHT, BmiCalculator.categorize(16.0f))
    }

    @Test
    fun categorize_normal() {
        assertEquals(BmiCategory.NORMAL, BmiCalculator.categorize(22.0f))
    }

    @Test
    fun categorize_overweight() {
        assertEquals(BmiCategory.OVERWEIGHT, BmiCalculator.categorize(27.0f))
    }

    @Test
    fun categorize_obese1() {
        assertEquals(BmiCategory.OBESE_1, BmiCalculator.categorize(32.0f))
    }

    @Test
    fun categorize_obese2() {
        assertEquals(BmiCategory.OBESE_2, BmiCalculator.categorize(37.0f))
    }

    @Test
    fun categorize_obese3() {
        assertEquals(BmiCategory.OBESE_3, BmiCalculator.categorize(42.0f))
    }

    @Test
    fun categorize_boundary_normalToOverweight() {
        assertEquals(BmiCategory.NORMAL, BmiCalculator.categorize(24.9f))
        assertEquals(BmiCategory.OVERWEIGHT, BmiCalculator.categorize(25.0f))
    }
}
