package com.aurix.fitcore.sensor

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * Restarts step tracking automatically after the device reboots,
 * so the user never has to reopen the app to resume background counting.
 */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action == Intent.ACTION_BOOT_COMPLETED ||
            intent?.action == "android.intent.action.QUICKBOOT_POWERON"
        ) {
            StepTrackingService.start(context)
        }
    }
}
