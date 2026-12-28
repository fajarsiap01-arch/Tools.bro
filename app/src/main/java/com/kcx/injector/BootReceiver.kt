package com.kcx.injector

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            if (LicenseStore(context).isLicensed()) {
                ContextCompat.startForegroundService(context,
                    Intent(context, LaunchService::class.java))
            }
        }
    }
}