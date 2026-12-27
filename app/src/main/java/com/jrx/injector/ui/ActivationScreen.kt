package com.jrx.injector.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jrx.injector.core.ActivationMode
import com.jrx.injector.core.PrivilegeBridge
import com.jrx.injector.core.RootMode
import com.jrx.injector.core.ShizukuBridge
import com.jrx.injector.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun ActivationScreen(onDone: () -> Unit) {
    val ctx = LocalContext.current
    var mode by remember { mutableStateOf(ActivationMode.NONE) }
    var rootInfo by remember { mutableStateOf<RootMode.RootInfo?>(null) }
    var shizukuReady by remember { mutableStateOf(ShizukuBridge.isReady) }
    var rootReady by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        while (true) {
            shizukuReady = ShizukuBridge.isReady
            rootReady = PrivilegeBridge.detectRoot()
            delay(1500)
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF1A0000), JrxBg, Color.Black)))
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("ACTIVATION", color = JrxText, fontSize = 28.sp, fontWeight = FontWeight.Black)
        Text("Pilih jalur akses sistem", color = JrxMuted, fontSize = 12.sp)
        Spacer(Modifier.height(32.dp))

        // Path 1 — Shizuku
        PathCard(
            title = "Shizuku",
            subtitle = if (shizukuReady) "Connected — shell UID 2000" else "Tap untuk request permission",
            ready = shizukuReady,
            badge = "PATH 1",
            onClick = {
                if (!shizukuReady) ShizukuBridge.requestPermission()
                else {
                    PrivilegeBridge.activate(ctx, preferRoot = false)
                    mode = ActivationMode.SHIZUKU
                    onDone()
                }
            }
        )

        Spacer(Modifier.height(14.dp))

        // Path 2 — Root
        PathCard(
            title = "Root Superuser",
            subtitle = if (rootReady) "su detected — full kernel access" else "su tidak tersedia",
            ready = rootReady,
            badge = "PATH 2",
            onClick = {
                if (rootReady) {
                    PrivilegeBridge.activate(ctx, preferRoot = true)
                    rootInfo = RootMode.probe(ctx)
                    mode = ActivationMode.ROOT
                    onDone()
                }
            }
        )

        Spacer(Modifier.height(20.dp))

        if (mode != ActivationMode.NONE) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .background(JrxCard, RoundedCornerShape(14.dp))
                    .border(1.dp, JrxGreen, RoundedCornerShape(14.dp))
                    .padding(16.dp)
            ) {
                Text("Active: ${mode.name}", color = JrxGreen, fontWeight = FontWeight.Bold)
                rootInfo?.let {
                    Text("uid=${it.uid}  selinux=${it.selinux}", color = JrxMuted, fontSize = 11.sp)
                    Text("kernel=${it.kernelRelease}", color = JrxMuted, fontSize = 11.sp)
                    it.magiskVersion?.let { v -> Text("magisk=$v", color = JrxMuted, fontSize = 11.sp) }
                }
            }
        }
    }
}

@Composable
private fun PathCard(
    title: String,
    subtitle: String,
    ready: Boolean,
    badge: String,
    onClick: () -> Unit
) {
    Row(
        Modifier
            .fillMaxWidth()
            .background(JrxCard, RoundedCornerShape(14.dp))
            .border(1.dp, if (ready) JrxGreen else JrxCardEdge, RoundedCornerShape(14.dp))
            .clickable { onClick() }
            .padding(18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .background(JrxRed, RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(badge, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.width(8.dp))
                Text(title, color = JrxText, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(6.dp))
            Text(subtitle, color = if (ready) JrxGreen else JrxMuted, fontSize = 11.sp)
        }
        Text(
            if (ready) "→" else "○",
            color = if (ready) JrxGreen else JrxRed,
            fontSize = 24.sp,
            fontWeight = FontWeight.Black
        )
    }
}