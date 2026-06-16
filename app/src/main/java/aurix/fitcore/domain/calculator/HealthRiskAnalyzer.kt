package com.aurix.fitcore.domain.calculator

import com.aurix.fitcore.data.model.BmiCategory

object HealthRiskAnalyzer {

    fun analyze(bmiCategory: BmiCategory): List<String> {
        return when (bmiCategory) {
            BmiCategory.UNDERWEIGHT -> listOf(
                "Risk of nutrient deficiency",
                "Potential bone density loss",
                "Weakened immune system"
            )
            BmiCategory.NORMAL -> listOf(
                "Healthy weight range — keep it up!"
            )
            BmiCategory.OVERWEIGHT -> listOf(
                "Increased risk of cardiovascular disease",
                "Higher chance of type 2 diabetes",
                "Joint stress from excess weight"
            )
            BmiCategory.OBESE_1 -> listOf(
                "Elevated cardiovascular risk",
                "High risk of type 2 diabetes",
                "Sleep apnea risk",
                "Joint and back problems"
            )
            BmiCategory.OBESE_2 -> listOf(
                "High cardiovascular risk",
                "Very high risk of type 2 diabetes",
                "Increased stroke risk",
                "Severe joint stress",
                "Metabolic syndrome risk"
            )
            BmiCategory.OBESE_3 -> listOf(
                "Very high cardiovascular risk",
                "Critical risk of type 2 diabetes",
                "Severe sleep apnea",
                "Heart disease risk",
                "Reduced life expectancy",
                "Consult a healthcare professional"
            )
        }
    }
}
