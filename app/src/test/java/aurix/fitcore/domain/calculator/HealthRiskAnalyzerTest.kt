package com.aurix.fitcore.domain.calculator

import com.aurix.fitcore.data.model.BmiCategory
import org.junit.Assert.assertTrue
import org.junit.Test

class HealthRiskAnalyzerTest {

    @Test
    fun analyze_normalWeight() {
        val risks = HealthRiskAnalyzer.analyze(BmiCategory.NORMAL)
        assertTrue("Normal should have 1 positive message", risks.size == 1)
        assertTrue("Should mention healthy", risks[0].contains("Healthy"))
    }

    @Test
    fun analyze_underweight() {
        val risks = HealthRiskAnalyzer.analyze(BmiCategory.UNDERWEIGHT)
        assertTrue("Underweight should have multiple risks", risks.size >= 2)
        assertTrue("Should mention nutrient deficiency", risks.any { it.contains("nutrient") })
    }

    @Test
    fun analyze_obese3() {
        val risks = HealthRiskAnalyzer.analyze(BmiCategory.OBESE_3)
        assertTrue("Obese 3 should have many risks", risks.size >= 4)
        assertTrue("Should mention cardiovascular", risks.any { it.contains("cardiovascular") })
        assertTrue("Should recommend consultation", risks.any { it.contains("healthcare") })
    }
}
