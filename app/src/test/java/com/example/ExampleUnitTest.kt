package com.example

import com.example.data.model.TriageEngine
import com.example.data.model.TriageRisk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun triageEngine_healthyVitals_returnsNormal() {
        val result = TriageEngine.evaluate(
            temperatureF = 98.4f,
            spo2Percent = 99,
            heartRateBpm = 74,
            systolicBp = 118
        )
        assertEquals(0, result.mewsScore)
        assertEquals(TriageRisk.NORMAL, result.risk)
    }

    @Test
    fun triageEngine_feverVitals_returnsConsult() {
        val result = TriageEngine.evaluate(
            temperatureF = 101.8f,
            spo2Percent = 96,
            heartRateBpm = 104,
            systolicBp = 128
        )
        assertEquals(TriageRisk.CONSULT, result.risk)
        assertTrue(result.tempAlert)
        assertTrue(result.heartRateAlert)
    }

    @Test
    fun triageEngine_criticalLowOxygen_returnsCritical() {
        val result = TriageEngine.evaluate(
            temperatureF = 103.6f,
            spo2Percent = 87,
            heartRateBpm = 138,
            systolicBp = 184
        )
        assertEquals(TriageRisk.CRITICAL, result.risk)
        assertTrue(result.mewsScore >= 5)
    }
}
