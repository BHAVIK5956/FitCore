package com.aurix.fitcore.sensor

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.aurix.fitcore.MainActivity
import com.aurix.fitcore.R
import kotlinx.coroutines.flow.first
import java.time.LocalDate

private val Context.milestoneDataStore by preferencesDataStore(name = "step_milestones")

/**
 * Fires celebratory step-goal milestone notifications at 25/50/75/100%,
 * each at most once per day. Fired-state is tracked in DataStore as a bitmask
 * and reset when the date changes.
 */
class MilestoneNotificationHelper(private val context: Context) {

    private val firedDateKey = stringPreferencesKey("milestones_fired_date")
    private val firedFlagsKey = intPreferencesKey("milestones_fired_flags")

    fun ensureChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Step Milestones",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Celebratory alerts when you hit step-goal milestones"
            }
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    suspend fun checkAndFireMilestones(currentSteps: Int, goalSteps: Int) {
        if (goalSteps <= 0) return
        val today = LocalDate.now().toString()

        val prefs = context.milestoneDataStore.data.first()
        val savedDate = prefs[firedDateKey]
        var flags = if (savedDate == today) (prefs[firedFlagsKey] ?: 0) else 0

        val percent = currentSteps * 100 / goalSteps

        val milestones = listOf(
            Triple(0, 25, "You're 25% there! 🚶" to "$currentSteps steps done, keep the momentum!"),
            Triple(1, 50, "Halfway to your goal! ⚡" to "Great work — $currentSteps steps and counting"),
            Triple(2, 75, "75% complete! 🔥" to "Almost there — just ${(goalSteps - currentSteps).coerceAtLeast(0)} steps to go"),
            Triple(3, 100, "Goal achieved! 🏆" to "You hit $goalSteps steps today. Outstanding!")
        )

        var changed = false
        for ((bit, threshold, content) in milestones) {
            val alreadyFired = (flags shr bit) and 1 == 1
            if (percent >= threshold && !alreadyFired) {
                fireNotification(200 + bit + 1, content.first, content.second)
                flags = flags or (1 shl bit)
                changed = true
            }
        }

        if (changed || savedDate != today) {
            context.milestoneDataStore.edit { editor ->
                editor[firedDateKey] = today
                editor[firedFlagsKey] = flags
            }
        }
    }

    private fun fireNotification(id: Int, title: String, body: String) {
        val intent = android.content.Intent(context, MainActivity::class.java)
        val pending = android.app.PendingIntent.getActivity(
            context, id, intent,
            android.app.PendingIntent.FLAG_IMMUTABLE or android.app.PendingIntent.FLAG_UPDATE_CURRENT
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.fitarena_logo)
            .setContentTitle(title)
            .setContentText(body)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pending)
            .build()
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(id, notification)
    }

    companion object {
        const val CHANNEL_ID = "fitcore_milestones"
    }
}
