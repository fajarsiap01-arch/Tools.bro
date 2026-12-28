package com.kcx.injector

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.provider.Settings
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class OverlayService : Service() {
    private var wm: WindowManager? = null
    private var view: View? = null
    private var params: WindowManager.LayoutParams? = null
    private var toggled = true
    private var fpsLabel: TextView? = null

    override fun onCreate() {
        super.onCreate()
        startForeground(1002, buildNotification())
        if (Settings.canDrawOverlays(this)) {
            addOverlay()
            FpsMonitor.start()
            CoroutineScope(Dispatchers.Main).launch {
                FpsMonitor.fps.collect { fps ->
                    fpsLabel?.text = "KCX • AIM NECK 7% • FPS $fps"
                }
            }
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int = START_STICKY

    override fun onDestroy() {
        FpsMonitor.stop()
        try { view?.let { wm?.removeView(it) } } catch (_: Throwable) {}
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun buildNotification(): Notification {
        val ch = "kcx_overlay"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = getSystemService(NotificationManager::class.java)
            if (nm.getNotificationChannel(ch) == null) {
                nm.createNotificationChannel(
                    NotificationChannel(ch, "KCX Overlay", NotificationManager.IMPORTANCE_LOW))
            }
        }
        return NotificationCompat.Builder(this, ch)
            .setContentTitle("KCX Overlay")
            .setContentText("Tap to toggle aim neck")
            .setSmallIcon(R.drawable.kcx_logo)
            .setOngoing(true)
            .build()
    }

    private fun addOverlay() {
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(0xCC0A0A0A.toInt())
            setPadding(24, 24, 24, 24)
        }
        val label = TextView(this).apply {
            text = "KCX • AIM NECK 7% • FPS 0"
            setTextColor(0xFFFF1A1A.toInt())
            textSize = 12f
        }
        fpsLabel = label
        val toggle = Button(this).apply {
            text = "ON"
            setOnClickListener {
                toggled = !toggled
                text = if (toggled) "ON" else "OFF"
                if (toggled) {
                    TouchApplier.aimNeck(0.07f)
                    ContextCompat.startForegroundService(applicationContext,
                        Intent(applicationContext, LaunchService::class.java))
                } else {
                    TouchApplier.aimNeck(0f)
                    applicationContext.stopService(Intent(applicationContext, LaunchService::class.java))
                }
            }
        }
        root.addView(label); root.addView(toggle)

        params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply { gravity = Gravity.TOP or Gravity.START; x = 40; y = 200 }

        root.setOnTouchListener(object : View.OnTouchListener {
            private var ix = 0; private var iy = 0
            private var fx = 0; private var fy = 0
            override fun onTouch(v: View, e: MotionEvent): Boolean {
                when (e.action) {
                    MotionEvent.ACTION_DOWN -> { ix = e.rawX.toInt(); iy = e.rawY.toInt(); fx = params!!.x; fy = params!!.y }
                    MotionEvent.ACTION_MOVE -> {
                        params!!.x = fx + (e.rawX.toInt() - ix)
                        params!!.y = fy + (e.rawY.toInt() - iy)
                        wm?.updateViewLayout(v, params)
                    }
                }
                return true
            }
        })

        view = root
        wm?.addView(root, params)
    }
}