package com.kcx.injector

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import androidx.core.app.NotificationCompat
import java.util.concurrent.Executors

class LaunchService : Service() {
    private val handler = Handler(Looper.getMainLooper())
    private val exec = Executors.newSingleThreadExecutor()
    @Volatile private var running = true
    private var lastAttached: String? = null
    private val targets = listOf("com.dts.freefireth", "com.dts.freefiremax")

    private val poller = object : Runnable {
        override fun run() {
            if (!running) return
            try {
                val active = foregroundPackage()
                if (active != null && targets.contains(active) && active != lastAttached) {
                    lastAttached = active
                    exec.execute { FridaLauncher(this@LaunchService).spawnAndAttach(active) }
                }
            } catch (_: Throwable) {}
            handler.postDelayed(this, 1500)
        }
    }

    override fun onCreate() {
        super.onCreate()
        startForegroundNotification()
        handler.post(poller)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int = START_STICKY

    override fun onDestroy() {
        running = false
        handler.removeCallbacks(poller)
        exec.shutdownNow()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun startForegroundNotification() {
        val ch = "kcx_watch"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = getSystemService(NotificationManager::class.java)
            if (nm.getNotificationChannel(ch) == null) {
                nm.createNotificationChannel(
                    NotificationChannel(ch, "KCX Watchdog", NotificationManager.IMPORTANCE_LOW))
            }
        }
        val n: Notification = NotificationCompat.Builder(this, ch)
            .setContentTitle("KCX")
            .setContentText("Watching Free Fire launch")
            .setSmallIcon(R.drawable.kcx_logo)
            .setOngoing(true)
            .build()
        startForeground(1001, n)
    }

    private fun foregroundPackage(): String? {
        val usm = getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
        val now = System.currentTimeMillis()
        val events: UsageEvents = usm.queryEvents(now - 10_000, now)
        var lastPkg: String? = null
        val ev = UsageEvents.Event()
        while (events.hasNextEvent()) {
            events.getNextEvent(ev)
            if (ev.eventType == UsageEvents.Event.MOVE_TO_FOREGROUND) lastPkg = ev.packageName
        }
        if (lastPkg != null) return lastPkg
        val stats = usm.queryUsageStats(UsageStatsManager.INTERVAL_DAILY, now - 60_000, now)
        return stats?.sortedByDescending { it.lastTimeUsed }?.firstOrNull()?.packageName
    }
}