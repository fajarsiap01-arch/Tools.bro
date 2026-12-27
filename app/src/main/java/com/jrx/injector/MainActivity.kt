package com.jrx.injector

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.LaunchedEffect
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.jrx.injector.core.*
import com.jrx.injector.overlay.FloatingOverlayService
import com.jrx.injector.ui.*
import com.jrx.injector.ui.theme.JrxTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        PrivilegeBridge.init(this)

        setContent {
            JrxTheme {
                val nav = rememberNavController()

                LaunchedEffect(Unit) {
                    if (!Settings.canDrawOverlays(this@MainActivity)) {
                        startActivity(
                            Intent(
                                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                Uri.parse("package:$packageName")
                            )
                        )
                    }
                }

                NavHost(nav, startDestination = "activate") {
                    composable("activate") {
                        ActivationScreen(onDone = {
                            nav.navigate("home") { popUpTo("activate") { inclusive = true } }
                        })
                    }
                    composable("home") {
                        HomeScreen(
                            onOpen = { nav.navigate(it) },
                            onLaunch = {
                                val i = Intent(this@MainActivity, FloatingOverlayService::class.java)
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) startForegroundService(i)
                                else startService(i)
                                HeadlockModule.enable(this@MainActivity)
                                MinecraftAngleModule.enable(this@MainActivity)
                                StealthBypass.enable(this@MainActivity)
                            }
                        )
                    }
                    composable("tweaks") { TweaksScreen(onBack = { nav.popBackStack() }) }
                    composable("display") { DisplayScreen() }
                    composable("touch") { TouchConfigScreen() }
                    composable("kernel") { KernelMatrixScreen(onBack = { nav.popBackStack() }) }
                    composable("clean") { SystemCleanScreen() }
                }
            }
        }
    }
}