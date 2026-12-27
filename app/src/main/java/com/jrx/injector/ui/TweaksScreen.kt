package com.jrx.injector.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jrx.injector.core.HeadlockModule
import com.jrx.injector.core.MinecraftAngleModule
import com.jrx.injector.core.StealthBypass
import com.jrx.injector.ui.theme.*

@Composable
fun TweaksScreen(onBack: () -> Unit = {}) {
    val ctx = LocalContext.current
    val items = listOf("Performance", "Aim", "Graphics", "Boost", "Smart Tracking")
    var active by remember { mutableStateOf<String?>(null) }

    Column(
        Modifier
            .fillMaxSize()
            .background(JrxBg)
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, null, tint = JrxText)
            }
            Column {
                Text(
                    "Tweaks",
                    color = JrxText,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black
                )
                Text(
                    "Penyesuaian sistem untuk performa optimal",
                    color = JrxMuted,
                    fontSize = 11.sp
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        items.forEach { name ->
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp)
                    .background(JrxCard, RoundedCornerShape(14.dp))
                    .border(1.dp, JrxCardEdge, RoundedCornerShape(14.dp))
                    .clickable { active = name }
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(name, color = JrxText, fontWeight = FontWeight.Bold)
                    Text(
                        if (active == name) "Active" else "Ready",
                        color = if (active == name) JrxGreen else JrxMuted,
                        fontSize = 11.sp
                    )
                }
                Box(
                    Modifier
                        .size(10.dp)
                        .background(
                            if (active == name) JrxGreen else JrxCardEdge,
                            RoundedCornerShape(5.dp)
                        )
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        HeadlockCard(ctx)
        Spacer(Modifier.height(10.dp))
        MinecraftAngleCard(ctx)
        Spacer(Modifier.height(10.dp))
        StealthCard(ctx)

        Spacer(Modifier.height(24.dp))
    }
}

@Composable
fun HeadlockCard(ctx: android.content.Context) {
    var on by remember { mutableStateOf(HeadlockModule.enabled) }
    Row(
        Modifier
            .fillMaxWidth()
            .background(JrxCard, RoundedCornerShape(14.dp))
            .border(1.dp, if (on) JrxRed else JrxCardEdge, RoundedCornerShape(14.dp))
            .clickable {
                on = !on
                if (on) HeadlockModule.enable(ctx) else HeadlockModule.disable()
            }
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text("Headlock 13%", color = JrxText, fontWeight = FontWeight.Bold)
            Text("Premium exclusive — lock head 13%", color = JrxMuted, fontSize = 11.sp)
        }
        Text(
            if (on) "ON" else "OFF",
            color = if (on) JrxGreen else JrxRed,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun MinecraftAngleCard(ctx: android.content.Context) {
    var on by remember { mutableStateOf(MinecraftAngleModule.enabled) }
    Row(
        Modifier
            .fillMaxWidth()
            .background(JrxCard, RoundedCornerShape(14.dp))
            .border(1.dp, if (on) JrxRed else JrxCardEdge, RoundedCornerShape(14.dp))
            .clickable {
                on = !on
                if (on) MinecraftAngleModule.enable(ctx) else MinecraftAngleModule.disable()
            }
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text("Minecraft Angle", color = JrxText, fontWeight = FontWeight.Bold)
            Text("Tekstur pixel + FPS boost", color = JrxMuted, fontSize = 11.sp)
        }
        Text(
            if (on) "ON" else "OFF",
            color = if (on) JrxGreen else JrxRed,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun StealthCard(ctx: android.content.Context) {
    var on by remember { mutableStateOf(StealthBypass.enabled) }
    Row(
        Modifier
            .fillMaxWidth()
            .background(JrxCard, RoundedCornerShape(14.dp))
            .border(1.dp, if (on) JrxRed else JrxCardEdge, RoundedCornerShape(14.dp))
            .clickable {
                on = !on
                if (on) StealthBypass.enable(ctx) else StealthBypass.disable()
            }
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text("Stealth Bypass", color = JrxText, fontWeight = FontWeight.Bold)
            Text("Anti-detect — cegah ban akun", color = JrxMuted, fontSize = 11.sp)
        }
        Text(
            if (on) "ON" else "OFF",
            color = if (on) JrxGreen else JrxRed,
            fontWeight = FontWeight.Bold
        )
    }
}