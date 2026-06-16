package com.aurix.fitcore.sensor

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class StepCounterManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val sensorManager: SensorManager =
        context.getSystemService(Context.SENSOR_SERVICE) as SensorManager

    private val stepCounterSensor: Sensor? =
        sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)

    private val stepDetectorSensor: Sensor? =
        sensorManager.getDefaultSensor(Sensor.TYPE_STEP_DETECTOR)

    /**
     * Emits raw cumulative step count since boot (STEP_COUNTER) or
     * single-step events (STEP_DETECTOR fallback).
     */
    fun observeSteps(): Flow<Int> = callbackFlow {
        if (stepCounterSensor == null && stepDetectorSensor == null) {
            close(Exception("No step sensor available on this device"))
            return@callbackFlow
        }

        if (stepCounterSensor != null) {
            // TYPE_STEP_COUNTER: cumulative since boot
            val listener = object : SensorEventListener {
                override fun onSensorChanged(event: SensorEvent) {
                    trySend(event.values[0].toInt())
                }

                override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
            }
            sensorManager.registerListener(
                listener,
                stepCounterSensor,
                SensorManager.SENSOR_DELAY_UI
            )
            awaitClose {
                sensorManager.unregisterListener(listener)
            }
        } else {
            // TYPE_STEP_DETECTOR: fires once per step, accumulate locally
            var accumulatedSteps = 0
            val listener = object : SensorEventListener {
                override fun onSensorChanged(event: SensorEvent) {
                    if (event.values[0] == 1.0f) {
                        accumulatedSteps++
                        trySend(accumulatedSteps)
                    }
                }

                override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
            }
            sensorManager.registerListener(
                listener,
                stepDetectorSensor,
                SensorManager.SENSOR_DELAY_UI
            )
            awaitClose {
                sensorManager.unregisterListener(listener)
            }
        }
    }

    fun hasStepSensor(): Boolean {
        return stepCounterSensor != null || stepDetectorSensor != null
    }
}
