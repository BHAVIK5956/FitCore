package com.aurix.fitcore.domain.calculator

import org.junit.Assert.assertTrue
import org.junit.Test

class IdealWeightCalculatorTest {

    @Test
    fun calculateIdealWeightRange_normalHeight() {
        // 175cm: low = 18.5 * 1.75^2 = 56.66, high = 24.9 * 1.75^2 = 76.26
        val (low, high) = IdealWeightCalculator.calculateIdealWeightRange(175f)
        assertTrue("Low should be ~56.7", low in 56f..58f)
        assertTrue("High should be ~76.3", high in 75f..77f)
    }

    @Test
    fun calculateIdealWeightRange_shortHeight() {
        val (low, high) = IdealWeightCalculator.calculateIdealWeightRange(150f)
        assertTrue("Low should be ~41.6", low in 41f..43f)
        assertTrue("High should be ~56.0", high in 55f..57f)
    }
}
