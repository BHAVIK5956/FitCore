package com.aurix.fitcore.sensor

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

private val Context.stepDataStore: DataStore<Preferences> by preferencesDataStore(name = "step_baseline")

@Singleton
class StepSensorRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val stepCounterManager: StepCounterManager
) {
    private val baselineKey = longPreferencesKey("daily_step_baseline")
    private val baselineDateKey = longPreferencesKey("daily_baseline_date")

    /**
     * Exposes today's step count as Flow<Int>.
     * Handles the cumulative-sensor baseline logic:
     * - On first read of the day, records current sensor value as baseline.
     * - Daily steps = currentSensorValue - baseline.
     * - At midnight (date change), baseline resets automatically.
     */
    fun observeTodaySteps(): Flow<Int> {
        return stepCounterManager.observeSteps().map { rawSteps ->
            val prefs = context.stepDataStore.data.first()
            val savedBaselineDate = prefs[baselineDateKey]?.let {
                LocalDate.ofEpochDay(it)
            }
            val today = LocalDate.now()

            if (savedBaselineDate == null || savedBaselineDate != today) {
                // New day or first ever read — set new baseline
                context.stepDataStore.edit { editor ->
                    editor[baselineKey] = rawSteps.toLong()
                    editor[baselineDateKey] = today.toEpochDay()
                }
                0 // First reading of the day, no steps counted yet
            } else {
                val baseline = prefs[baselineKey] ?: 0L
                (rawSteps.toLong() - baseline).coerceAtLeast(0L).toInt()
            }
        }
    }

    suspend fun resetBaseline() {
        context.stepDataStore.edit { editor ->
            editor.remove(baselineKey)
            editor.remove(baselineDateKey)
        }
    }
}
