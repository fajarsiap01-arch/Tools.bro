package com.jrx.injector.overlay

import android.app.*
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import com.jrx.injector.R
import com.jrx.injector.core.HeadlockModule
import com.jrx.injector.core.PrivilegeBridge
import com.jrx.injector.core.StealthBypass
import kotlinx.coroutines.*

class GameWatchService : Service() {
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private var lastRunning = false
    private val ffPackages = listOf("com.dts.freefireth", "com.dts.freefiremax")

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        startForeground(2, buildNotification())
        scope.launch {
            while (isActive) {
                val running = detectFreeFire()
                if (running && !lastRunning) {
                    StealthBypass.enable(this@GameWatchService)
                    HeadlockModule.enable(this@GameWatchService)
                    lastRunning = true
                } else if (!running && lastRunning) {
                    HeadlockModule.disable()
                    lastRunning = false
                }
                delay(1500)
            }
        }
    }

    private fun detectFreeFire(): Boolean {
        for (pkg in ffPackages) {
            val out = PrivilegeBridge.shell("pidof $pkg").trim()
            if (out.isNotEmpty() && out != "not found") return true
        }
        return false
    }

    private fun buildNotification(): Notification {
        val channelId = "jrx_watch"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.createNotificationChannel(
                NotificationChannel(channelId, "JRX Watcher", NotificationManager.IMPORTANCE_LOW)
            )
        }
        return Notification.Builder(this, channelId)
            .setContentTitle("JRX Watcher")
            .setContentText("Auto-bypass saat Free Fire dibuka")
            .setSmallIcon(R.drawable.jrx_logo)
            .build()
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }
}