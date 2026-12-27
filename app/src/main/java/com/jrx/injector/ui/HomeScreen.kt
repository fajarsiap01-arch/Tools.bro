package com.jrx.injector.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jrx.injector.core.DeviceStats
import com.jrx.injector.core.ShizukuBridge
import com.jrx.injector.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun HomeScreen(onOpen: (String) -> Unit, onLaunch: () -> Unit, onProfile: () -> Unit) {
    val ctx = LocalContext.current
    var engineOn by remember { mutableStateOf(false) }
    var stats by remember { mutableStateOf(DeviceStats.read(ctx)) }
    var shizukuReady by remember { mutableStateOf(ShizukuBridge.isReady) }

    LaunchedEffect(Unit) {
        while (true) {
            stats = DeviceStats.read(ctx)
            shizukuReady = ShizukuBridge.isReady
            delay(3000)
        }
    }

    Column(
        Modifier.fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF120000), JrxBg)))
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("JRX", color = JrxText, fontSize = 30.sp, fontWeight = FontWeight.Black)
                Text("System Injector", color = JrxMuted, fontSize = 13.sp)
            }
            Column(horizontalAlignment = Alignment.End) {
                Box(
                    Modifier.background(Color(0xFF3A0808), RoundedCornerShape(6.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) { Text("ID CRACK BY PUT", color = JrxRed, fontSize = 10.sp, fontWeight = FontWeight.Bold) }
                Spacer(Modifier.height(3.dp))
                Text("PutZxInjector", color = JrxText, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(Modifier.height(16.dp))

        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = JrxRedDeep),
            modifier = Modifier.fillMaxWidth().border(1.dp, JrxRed, RoundedCornerShape(18.dp))
        ) {
            Column(Modifier.padding(18.dp)) {
                Text(if (engineOn) "Engine On" else "Engine Off", color = Color.White, fontSize = 13.sp)
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = { engineOn = !engineOn; if (engineOn) onLaunch() },
                    shape = RoundedCornerShape(30.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2A0000), contentColor = Color.White),
                    modifier = Modifier.height(50.dp)
                ) { Text("Launcher  ▶", fontWeight = FontWeight.Bold, fontSize = 15.sp) }
            }
        }

        Spacer(Modifier.height(14.dp))
        ShizukuCard(shizukuReady)
        Spacer(Modifier.height(14.dp))

        Text("Device Manager", color = JrxText, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(10.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatCard("Battery", "${stats.batteryPct}%", "temperature ${stats.batteryTemp}°C", Modifier.weight(1f))
            StatCard("RAM", "${stats.ramUsedPct}%", "${stats.ramUsedGb}/${stats.ramTotalGb} GB used", Modifier.weight(1f))
        }
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatCard("Storage", "${stats.storagePct}%", "${stats.storageUsedGb}/${stats.storageTotalGb} GB", Modifier.weight(1f))
            StatCard("CPU Speed", "${stats.cpuGhz} GHz", stats.cpuState, Modifier.weight(1f))
        }

        Spacer(Modifier.height(18.dp))
        Text("Modules", color = JrxText, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(10.dp))

        ModuleButton("Tweaks", "Penyesuaian sistem untuk performa optimal", JrxRed, Modifier.fillMaxWidth()) { onOpen("tweaks") }
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ModuleButton("Display", "Custom Resolution & DPI", JrxRed, Modifier.weight(1f)) { onOpen("display") }
            ModuleButton("Touch Config", "Konfigurasi sensitivitas sentuh optimal", JrxRed, Modifier.weight(1f)) { onOpen("touch") }
        }
        Spacer(Modifier.height(10.dp))
        ModuleButton("N-Core AI", "JRX intelligent configuration system", JrxRedDeep, Modifier.fillMaxWidth()) { onOpen("kernel") }

        Spacer(Modifier.height(18.dp))
        Text("Boost System", color = JrxText, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ModuleButton("System Clean", "Cache & temp file cleaner", JrxRed, Modifier.weight(1f)) { onOpen("clean") }
            ModuleButton("Kernel Matrix", "Binary assembly patch engine", JrxRed, Modifier.weight(1f)) { onOpen("kernel") }
        }

        Spacer(Modifier.height(18.dp))
        Row(
            Modifier.fillMaxWidth()
                .background(JrxCard, RoundedCornerShape(14.dp))
                .border(1.dp, JrxCardEdge, RoundedCornerShape(14.dp))
                .clickable { onProfile() }
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.Person, null, tint = JrxRed)
            Spacer(Modifier.width(10.dp))
            Text("Profile", color = JrxText, fontWeight = FontWeight.Bold)
        }

        Spacer(Modifier.height(30.dp))
    }
}

@Composable
fun ShizukuCard(ready: Boolean) {
    Row(
        Modifier.fillMaxWidth()
            .background(JrxCard, RoundedCornerShape(14.dp))
            .border(1.dp, if (ready) JrxGreen else JrxRed, RoundedCornerShape(14.dp))
            .clickable { if (!ready) ShizukuBridge.requestPermission() }
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text("Shizuku Bridge", color = JrxText, fontWeight = FontWeight.Bold)
            Text(
                if (ready) "Connected — shell identity active" else "Tap to grant permission",
                color = if (ready) JrxGreen else JrxMuted,
                fontSize = 11.sp
            )
        }
        Text(if (ready) "READY" else "CONNECT", color = if (ready) JrxGreen else JrxRed, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun StatCard(title: String, value: String, sub: String, mod: Modifier = Modifier) {
    Column(
        mod.background(JrxCard, RoundedCornerShape(14.dp))
            .border(1.dp, JrxCardEdge, RoundedCornerShape(14.dp))
            .padding(14.dp)
    ) {
        Text(title, color = JrxMuted, fontSize = 11.sp)
        Text(value, color = JrxText, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Text(sub, color = JrxRed, fontSize = 10.sp)
    }
}

@Composable
fun ModuleButton(title: String, sub: String, color: Color, mod: Modifier, onClick: () -> Unit) {
    Column(
        mod.background(color, RoundedCornerShape(14.dp))
            .clickable { onClick() }
            .padding(16.dp)
    ) {
        Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        Text(sub, color = Color.White.copy(alpha = 0.8f), fontSize = 11.sp)
    }
}