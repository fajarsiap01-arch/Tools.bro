package com.kcx.injector

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.core.content.ContextCompat
import com.kcx.injector.ui.KcxRoot
import com.kcx.injector.ui.Screen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val store = LicenseStore(this)
        setContent {
            Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFF0A0A0A)) {
                KcxRoot(
                    initiallyLicensed = store.isLicensed(),
                    onLicense = { key -> store.attemptLicense(key) },
                    onRequestOverlay = { requestOverlay() },
                    onStartService = { startLaunchService() },
                    onStopService = { stopAll() },
                    onLaunch = { launchAndAttach() }
                )
            }
        }
    }

    private fun requestOverlay() {
        if (!Settings.canDrawOverlays(this)) {
            startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:$packageName")))
        } else {
            ContextCompat.startForegroundService(this, Intent(this, OverlayService::class.java))
        }
    }

    private fun startLaunchService() {
        val i = Intent(this, LaunchService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) startForegroundService(i) else startService(i)
    }

    private fun stopAll() {
        stopService(Intent(this, LaunchService::class.java))
        stopService(Intent(this, OverlayService::class.java))
        Toast.makeText(this, "KCX stopped", Toast.LENGTH_SHORT).show()
    }

    private fun launchAndAttach() {
        requestOverlay()
        startLaunchService()
        val ff = packageManager.getLaunchIntentForPackage("com.dts.freefireth")
            ?: packageManager.getLaunchIntentForPackage("com.dts.freefiremax")
        if (ff != null) {
            ff.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(ff)
        } else {
            Toast.makeText(this, "Free Fire not installed", Toast.LENGTH_SHORT).show()
        }
    }
}