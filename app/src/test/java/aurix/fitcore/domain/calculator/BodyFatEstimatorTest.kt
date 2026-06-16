package com.aurix.fitcore.domain.calculator

import com.aurix.fitcore.data.model.Gender
import org.junit.Assert.assertTrue
import org.junit.Test

class BodyFatEstimatorTest {

    @Test
    fun estimateBodyFat_male() {
        // BF% = 1.20*22 + 0.23*25 - 10.8*1 - 5.4 = 26.4 + 5.75 - 10.8 - 5.4 = 15.95
        val bf = BodyFatEstimator.estimateBodyFat(22f, 25, Gender.MALE)
        assertTrue("Male BF% should be ~16%", bf in 15f..17f)
    }

    @Test
    fun estimateBodyFat_female() {
        // BF% = 1.20*22 + 0.23*30 - 10.8*0 - 5.4 = 26.4 + 6.9 - 0 - 5.4 = 27.9
        val bf = BodyFatEstimator.estimateBodyFat(22f, 30, Gender.FEMALE)
        assertTrue("Female BF% should be ~28%", bf in 27f..29f)
    }
}
