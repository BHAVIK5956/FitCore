package com.aurix.fitcore.sensor

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.aurix.fitcore.MainActivity
import com.aurix.fitcore.R
import com.aurix.fitcore.data.repository.DailyLogRepository
import com.aurix.fitcore.data.repository.UserProfileRepository
import com.aurix.fitcore.domain.calculator.CalorieCalculator
import com.aurix.fitcore.domain.calculator.StepDistanceCalculator
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Foreground service that keeps step tracking alive even when the app UI is closed.
 * Observes the step sensor, persists today's steps (+ derived distance/calories) to the
 * Room DB continuously, and shows a persistent notification with the live count.
 */
@AndroidEntryPoint
class StepTrackingService : Service() {

    @Inject lateinit var stepSensorRepository: StepSensorRepository
    @Inject lateinit var dailyLogRepository: DailyLogRepository
    @Inject lateinit var userProfileRepository: UserProfileRepository

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var trackingJob: Job? = null
    private var lastNotifiedSteps = -100
    private var dailyGoal = 10000
    private lateinit var milestoneHelper: MilestoneNotificationHelper

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        milestoneHelper = MilestoneNotificationHelper(this)
        createChannel()
        milestoneHelper.ensureChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startForeground(NOTIF_ID, buildNotification(0))
        startTracking()
        // START_STICKY: Android restarts the service if it gets killed.
        return START_STICKY
    }

    private fun startTracking() {
        if (trackingJob?.isActive == true) return
        trackingJob = serviceScope.launch {
            stepSensorRepository.observeTodaySteps().collect { steps ->
                val profile = userProfileRepository.getProfile().first()
                if (profile != null) {
                    dailyGoal = profile.dailyStepGoal.coerceAtLeast(1)
                    val distance = StepDistanceCalculator.calculateDistanceKm(
                        steps, profile.heightCm, profile.gender
                    )
                    val calories = CalorieCalculator.caloriesFromSteps(
                        steps, profile.weightKg
                    )
                    dailyLogRepository.updateSteps(steps, distance, calories)
                }
                // Only refresh the ongoing notification when steps move by >= 10,
                // to keep overhead low.
                if (steps - lastNotifiedSteps >= 10 || steps < lastNotifiedSteps) {
                    lastNotifiedSteps = steps
                    val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                    manager.notify(NOTIF_ID, buildNotification(steps))
                }
                milestoneHelper.checkAndFireMilestones(steps, dailyGoal)
            }
        }
    }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Step Tracking",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Keeps your step count updating in the background"
                setShowBadge(false)
            }
            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    private fun buildNotification(steps: Int): Notification {
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pending = PendingIntent.getActivity(
            this, 0, intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val progress = (steps.toFloat() / dailyGoal * 100).toInt().coerceIn(0, 100)
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("$steps / $dailyGoal steps")
            .setContentText(motivationalText(progress))
            .setSmallIcon(R.drawable.fitarena_logo)
            .setProgress(100, progress, false)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setContentIntent(pending)
            .build()
    }

    private fun motivationalText(progressPercent: Int): String {
        return when {
            progressPercent >= 100 -> "Goal crushed! Keep moving 💪"
            progressPercent >= 75 -> "Almost there! Final stretch 🔥"
            progressPercent >= 50 -> "Halfway through your goal!"
            progressPercent >= 25 -> "Great start, keep it up!"
            else -> "Let's get moving today"
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        trackingJob?.cancel()
        serviceScope.cancel()
    }

    companion object {
        private const val CHANNEL_ID = "fitcore_step_tracking"
        private const val NOTIF_ID = 1001

        fun start(context: Context) {
            val intent = Intent(context, StepTrackingService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }
    }
}
