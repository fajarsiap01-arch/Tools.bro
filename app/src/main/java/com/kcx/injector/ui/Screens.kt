package com.kcx.injector.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.StopCircle
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kcx.injector.DisplayApplier
import com.kcx.injector.FpsMonitor
import com.kcx.injector.ServerProbe
import com.kcx.injector.TouchApplier
import com.kcx.injector.TweaksApplier

enum class Screen { License, Home, Kernel, Touch, Display, Tweaks, Profile, Server, Texture, Fps }

@Composable
fun KcxRoot(
    initiallyLicensed: Boolean,
    onLicense: (String) -> Boolean,
    onRequestOverlay: () -> Unit,
    onStartService: () -> Unit,
    onStopService: () -> Unit,
    onLaunch: () -> Unit
) {
    var licensed by remember { mutableStateOf(initiallyLicensed) }
    var screen by remember { mutableStateOf(if (initiallyLicensed) Screen.Home else Screen.License) }
    var key by remember { mutableStateOf("") }
    var err by remember { mutableStateOf("") }

    if (!licensed) {
        LicenseScreen(key, { key = it }, err,
            onSubmit = {
                if (onLicense(key)) { licensed = true; screen = Screen.Home }
                else err = "Invalid license key"
            })
        return
    }

    Scaffold(
        containerColor = Bg,
        bottomBar = {
            BottomBar(screen, { screen = it }, onRequestOverlay, onStartService, onStopService)
        }
    ) { pad ->
        Box(modifier = Modifier.fillMaxSize().padding(pad).background(Bg)) {
            when (screen) {
                Screen.Home -> HomeScreen({ screen = it }, onLaunch)
                Screen.Kernel -> KernelMatrixScreen()
                Screen.Touch -> TouchConfigScreen()
                Screen.Display -> DisplayScreen()
                Screen.Tweaks -> TweaksScreen()
                Screen.Profile -> ProfileScreen(onLogout = { licensed = false; screen = Screen.License })
                Screen.Server -> ServerScreen()
                Screen.Texture -> TextureScreen()
                Screen.Fps -> FpsScreen()
                Screen.License -> LicenseScreen(key, { key = it }, err,
                    onSubmit = { if (onLicense(key)) { licensed = true; screen = Screen.Home } })
            }
        }
    }
}

@Composable
fun LicenseScreen(key: String, onKey: (String) -> Unit, error: String, onSubmit: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().background(Bg).padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier.size(120.dp).clip(CircleShape)
                .background(Brush.radialGradient(listOf(Accent, Color.Black)))
                .border(2.dp, Accent, CircleShape),
            contentAlignment = Alignment.Center
        ) { Text("KCX", color = Txt, fontWeight = FontWeight.Black, fontSize = 32.sp) }
        Spacer(Modifier.height(8.dp))
        Text("Nexus System Injector V2.0", color = Muted, fontSize = 13.sp)
        Spacer(Modifier.height(28.dp))
        Text("KEY LICENSE", color = Txt, fontWeight = FontWeight.Bold, fontSize = 12.sp,
            modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = key, onValueChange = onKey,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("KCX-XXXX-XXXX", color = Muted) },
            visualTransformation = PasswordVisualTransformation(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Accent,
                unfocusedBorderColor = CardHi,
                focusedTextColor = Txt,
                unfocusedTextColor = Txt
            ),
            singleLine = true
        )
        if (error.isNotEmpty()) {
            Spacer(Modifier.height(6.dp))
            Text(error, color = Accent, fontSize = 12.sp, modifier = Modifier.fillMaxWidth())
        }
        Spacer(Modifier.height(20.dp))
        Button(
            onClick = onSubmit,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Accent)
        ) { Text("MASUK ▶", color = Txt, fontWeight = FontWeight.Bold) }
        Spacer(Modifier.height(14.dp))
        Text("Don't have a license yet? Get it now", color = Muted, fontSize = 11.sp)
    }
}

@Composable
fun BottomBar(
    current: Screen,
    onSelect: (Screen) -> Unit,
    onRequestOverlay: () -> Unit,
    onStart: () -> Unit,
    onStop: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().background(Card).padding(8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        NavBtn("Profil", Icons.Default.Person, current == Screen.Profile) { onSelect(Screen.Profile) }
        NavBtn("Display", Icons.Default.PhoneAndroid, current == Screen.Display) { onSelect(Screen.Display) }
        NavBtn("Touch", Icons.Default.TouchApp, current == Screen.Touch) { onSelect(Screen.Touch) }
        NavBtn("Kernel", Icons.Default.Memory, current == Screen.Kernel) { onSelect(Screen.Kernel) }
        NavBtn("Overlay", Icons.Default.Layers, false) { onRequestOverlay() }
        NavBtn("Stop", Icons.Default.StopCircle, false) { onStop() }
    }
}

@Composable
fun NavBtn(label: String, icon: ImageVector, active: Boolean, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable { onClick() }
            .padding(horizontal = 6.dp, vertical = 6.dp)
    ) {
        Icon(
            icon,
            contentDescription = label,
            tint = if (active) Accent else Muted,
            modifier = Modifier.size(20.dp)
        )
        Text(label, color = if (active) Accent else Muted, fontSize = 10.sp)
    }
}

@Composable
fun Header(title: String, sub: String = "System Injector") {
    Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(36.dp).clip(RoundedCornerShape(8.dp)).background(Accent),
                contentAlignment = Alignment.Center
            ) { Text("K", color = Txt, fontWeight = FontWeight.Black, fontSize = 18.sp) }
            Spacer(Modifier.width(10.dp))
            Column {
                Text(title, color = Txt, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text(sub, color = Muted, fontSize = 11.sp)
            }
            Spacer(Modifier.weight(1f))
            Text(
                "D3 CHECK BY PUTZI",
                color = Accent,
                fontSize = 9.sp,
                modifier = Modifier
                    .border(1.dp, Accent, RoundedCornerShape(4.dp))
                    .padding(4.dp)
            )
        }
    }
}

@Composable
fun SectionLabel(t: String) {
    Text(
        t,
        color = Muted,
        fontSize = 11.sp,
        fontWeight = FontWeight.Medium,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
    )
}

@Composable
fun RedRow(title: String, sub: String = "Selected", onClick: () -> Unit = {}) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 5.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Accent)
            .clickable { onClick() }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(Txt))
        Spacer(Modifier.width(12.dp))
        Column {
            Text(title, color = Txt, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text(sub, color = Color(0xFFFFD0D0), fontSize = 11.sp)
        }
    }
}

@Composable
fun OutlineRow(title: String, sub: String, onClick: () -> Unit = {}) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 5.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Card)
            .border(1.dp, CardHi, RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(title, color = Txt, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text(sub, color = Muted, fontSize = 11.sp)
        }
    }
}

@Composable
fun HomeScreen(onNav: (Screen) -> Unit, onLaunch: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Header("KCX", "System Injector")
        SectionLabel("INFORMASI APLIKASI")
        OutlineRow("Proteksi Keamanan Sistem", "TERPROTEKSI")
        OutlineRow("Status Mesin Injector", "ONLINE")
        OutlineRow("Versi Aplikasi", "V2.0.0")
        SectionLabel("MODULES")
        RedRow("Tweaks", "Performance mode") { onNav(Screen.Tweaks) }
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
        ) {
            Box(Modifier.weight(1f)) { RedRow("Display", "Custom resolution") { onNav(Screen.Display) } }
            Box(Modifier.weight(1f)) { RedRow("Touch", "Aim + drag") { onNav(Screen.Touch) } }
        }
        SectionLabel("ROOT SYSTEM")
        OutlineRow("System Clean", "Clean cache + ram") {}
        OutlineRow("Kernel Matrix", "Bypass + patch engine") { onNav(Screen.Kernel) }
        Spacer(Modifier.height(12.dp))
        Button(
            onClick = onLaunch,
            modifier = Modifier.fillMaxWidth().padding(16.dp).height(56.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Accent)
        ) {
            Icon(Icons.Default.PlayArrow, null, tint = Txt)
            Spacer(Modifier.width(8.dp))
            Text("LAUNCH & AUTO-INJECT", color = Txt, fontWeight = FontWeight.Black)
        }
        Spacer(Modifier.height(60.dp))
    }
}

@Composable
fun KernelMatrixScreen() {
    var pct by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(Unit) {
        while (pct < 1f) {
            kotlinx.coroutines.delay(40)
            pct = (pct + 0.02f).coerceAtMost(1f)
        }
    }
    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Header("Kernel Matrix", "Kernel Binary Assembly Patching Engine")
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .height(180.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF061206))
                .border(1.dp, Color(0xFF1A3A1A), RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                "${(pct * 100).toInt()}%",
                color = Green,
                fontWeight = FontWeight.Black,
                fontSize = 42.sp
            )
        }
        SectionLabel("KERNEL ASSEMBLY PATCHED")
        OutlineRow("Anti-Cheat Driver Bypass", "Hook ready")
        OutlineRow("Garena Integrity Bypass", "Hook ready")
        OutlineRow("Frida Server Hide", "Hook ready")
        OutlineRow("proc/self/maps Clean", "Hook ready")
        OutlineRow("ptrace Spoof", "Hook ready")
        OutlineRow("Logcat Filter", "Hook ready")
        SectionLabel("KERNEL STATUS")
        RedRow("Kernel Active & Patched", "7 patch aktif")
    }
}

@Composable
fun TouchConfigScreen() {
    var tracking by remember { mutableStateOf(true) }
    var sensi by remember { mutableStateOf(true) }
    var antiDelay by remember { mutableStateOf(true) }
    var flick by remember { mutableStateOf(true) }
    var drag by remember { mutableStateOf(true) }

    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Header("Touch Config", "Touch Control & Precision")
        SectionLabel("TOUCH ENGINE")
        if (tracking) RedRow("Tracking", "Selected") { tracking = !tracking; TouchApplier.tracking(tracking) }
        else OutlineRow("Tracking", "Off") { tracking = !tracking; TouchApplier.tracking(tracking) }
        if (sensi) RedRow("Sensi High", "Selected") { sensi = !sensi; TouchApplier.sensiHigh(sensi) }
        else OutlineRow("Sensi High", "Off") { sensi = !sensi; TouchApplier.sensiHigh(sensi) }
        if (antiDelay) RedRow("Anti Delay", "Selected") { antiDelay = !antiDelay; TouchApplier.antiDelay(antiDelay) }
        else OutlineRow("Anti Delay", "Off") { antiDelay = !antiDelay; TouchApplier.antiDelay(antiDelay) }
        if (flick) RedRow("Flicking Pro", "Selected") { flick = !flick; TouchApplier.flickingPro(flick) }
        else OutlineRow("Flicking Pro", "Off") { flick = !flick; TouchApplier.flickingPro(flick) }
        if (drag) RedRow("Drag Precision", "Selected") { drag = !drag; TouchApplier.dragPrecision(drag) }
        else OutlineRow("Drag Precision", "Off") { drag = !drag; TouchApplier.dragPrecision(drag) }
        SectionLabel("AIM NECK")
        RedRow("Aim Neck 7%", "Auto aktif saat FF launch") { TouchApplier.aimNeck(0.07f) }
        OutlineRow("Aim Neck Offset", "0.07 Y (center → neck)")
    }
}

@Composable
fun DisplayScreen() {
    var w by remember { mutableStateOf("1080") }
    var h by remember { mutableStateOf("2400") }
    var dpi by remember { mutableStateOf("393") }
    var status by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Header("Display", "Resolution + DPI")
        SectionLabel("PRESET RESOLUSI")
        RedRow("R1 1080x2400", "Default") { w = "1080"; h = "2400"; dpi = "393" }
        OutlineRow("R2", "Samsung FHD+") { w = "1440"; h = "3200"; dpi = "560" }
        OutlineRow("R3", "Low-res performance") { w = "720"; h = "1600"; dpi = "320" }
        SectionLabel("KUSTOM RESOLUSI")
        Row(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                w, { w = it },
                modifier = Modifier.weight(1f),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Accent,
                    unfocusedBorderColor = CardHi,
                    focusedTextColor = Txt,
                    unfocusedTextColor = Txt
                )
            )
            Text(" X ", color = Txt)
            OutlinedTextField(
                h, { h = it },
                modifier = Modifier.weight(1f),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Accent,
                    unfocusedBorderColor = CardHi,
                    focusedTextColor = Txt,
                    unfocusedTextColor = Txt
                )
            )
        }
        Spacer(Modifier.height(8.dp))
        Button(
            onClick = {
                val r = DisplayApplier.apply(
                    w.toIntOrNull() ?: 1080,
                    h.toIntOrNull() ?: 2400,
                    dpi.toIntOrNull() ?: 393
                )
                status = if (r.code == 0) "Applied ${w}x${h} @${dpi}dpi" else "Need root/Shizuku (${r.err})"
            },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Accent)
        ) { Text("Terapkan") }
        SectionLabel("KUSTOM LEBAR-TINGGI")
        Row(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("DPI", color = Txt, modifier = Modifier.padding(end = 8.dp))
            OutlinedTextField(
                dpi, { dpi = it },
                modifier = Modifier.weight(1f),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Accent,
                    unfocusedBorderColor = CardHi,
                    focusedTextColor = Txt,
                    unfocusedTextColor = Txt
                )
            )
        }
        Spacer(Modifier.height(8.dp))
        Button(
            onClick = {
                val r = DisplayApplier.reset()
                status = if (r.code == 0) "Reset OK" else "Reset failed"
            },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = CardHi)
        ) { Text("Reset") }
        if (status.isNotEmpty()) {
            Text(status, color = Accent, fontSize = 12.sp, modifier = Modifier.padding(16.dp))
        }
    }
}

@Composable
fun TweaksScreen() {
    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Header("Tweaks", "System tweak")
        SectionLabel("PERFORMA")
        RedRow("Performance", "tap to apply") { TweaksApplier.applyPerformance() }
        RedRow("Aim", "tap to apply") { TweaksApplier.applyAim() }
        RedRow("Graphics", "tap to apply") { TweaksApplier.applyGraphics() }
        RedRow("Boost", "tap to apply") { TweaksApplier.applyBoost() }
        RedRow("Smart Tracking", "tap to apply") { TweaksApplier.applySmartTracking() }
        SectionLabel("N-CORE AI")
        OutlineRow("N-Core AI", "Neural auto config") {
            TweaksApplier.applyPerformance()
            TweaksApplier.applyBoost()
            TweaksApplier.applySmartTracking()
        }
    }
}

@Composable
fun ProfileScreen(onLogout: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Header("Profil", "User KCX")
        SectionLabel("INFORMASI APLIKASI")
        OutlineRow("Proteksi Keamanan Sistem", "TERPROTEKSI")
        OutlineRow("Status Mesin Injector", "ONLINE")
        OutlineRow("Versi Aplikasi", "V2.0.0")
        SectionLabel("SOSIAL MEDIA OFFICIAL")
        OutlineRow("Saluran PutziInjector", "WhatsApp")
        OutlineRow("TikTok Official", "@putzymc")
        OutlineRow("YouTube Official", "@PutraZID")
        SectionLabel("WEBSITE OFFICIAL STORE")
        OutlineRow("Website Official Store", "privy.top")
        Spacer(Modifier.height(12.dp))
        Button(
            onClick = onLogout,
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = CardHi)
        ) { Text("Logout", color = Txt) }
    }
}

@Composable
fun ServerScreen() {
    var probe by remember { mutableStateOf(mapOf<String, Boolean>()) }
    LaunchedEffect(Unit) { probe = ServerProbe.probe() }
    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Header("Server Connection", "Required Activation")
        SectionLabel("AKTIVASI")
        OutlineRow("Aktivasi via Shizuku", if (probe["shizuku"] == true) "ONLINE" else "OFFLINE")
        OutlineRow("Aktivasi via Root", if (probe["root"] == true) "ONLINE" else "OFFLINE")
        OutlineRow("Aktivasi via Wireless Debug", if (probe["adb"] == true) "ONLINE" else "OFFLINE")
        OutlineRow("SELinux Status", if (probe["selinux"] == true) "Permissive" else "Enforcing")
        Spacer(Modifier.height(8.dp))
        Button(
            onClick = { probe = ServerProbe.probe() },
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Accent)
        ) { Text("Re-probe") }
    }
}

@Composable
fun TextureScreen() {
    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Header("TextUre Tuning", "Graphics + FPS")
        SectionLabel("PRESET")
        RedRow("Smooth", "1080p 60FPS")
        OutlineRow("Balanced", "720p 90FPS")
        OutlineRow("Performance", "480p 120FPS")
    }
}

@Composable
fun FpsScreen() {
    val fps by FpsMonitor.fps.collectAsState()
    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Header("FPS Overlay", "Monitor")
        SectionLabel("DEVICE")
        OutlineRow("Temperature", "—")
        OutlineRow("Battery", "—")
        OutlineRow("CPU", "—")
        OutlineRow("FPS", fps.toString())
        Spacer(Modifier.height(8.dp))
        Button(
            onClick = { FpsMonitor.start() },
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Accent)
        ) { Text("Start FPS monitor") }
    }
}
