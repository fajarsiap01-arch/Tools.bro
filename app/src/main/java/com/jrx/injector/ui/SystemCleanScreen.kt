package com.jrx.injector.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jrx.injector.core.TouchInjector
import com.jrx.injector.ui.theme.*

@Composable
fun DisplayScreen() {
    Column(Modifier.fillMaxSize().background(JrxBg).padding(20.dp)) {
        Text("← Display", color = JrxText, fontSize = 24.sp, fontWeight = FontWeight.Black)
        Spacer(Modifier.height(16.dp))
        Text("Preset Resolusi", color = JrxText, fontWeight = FontWeight.Bold)
        Text("Pantofi resolusi stabil dan ringan", color = JrxMuted, fontSize = 11.sp)
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            listOf("R-1", "R-2", "R-3").forEach {
                Box(
                    Modifier.weight(1f).background(JrxCard, RoundedCornerShape(12.dp))
                        .border(1.dp, JrxCardEdge, RoundedCornerShape(12.dp))
                        .clickable { }.padding(14.dp),
                    contentAlignment = Alignment.Center
                ) { Text(it, color = JrxText, fontWeight = FontWeight.Bold) }
            }
        }
        Spacer(Modifier.height(18.dp))
        Text("Kustom Resolusi", color = JrxText, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            OBox("1080", "W", Modifier.weight(1f))
            Text("X", color = JrxMuted)
            OBox("2400", "H", Modifier.weight(1f))
        }
        Spacer(Modifier.height(10.dp))
        Button(
            onClick = { },
            modifier = Modifier.fillMaxWidth().height(50.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = JrxRed)
        ) { Text("Terapkan", color = Color.White, fontWeight = FontWeight.Bold) }

        Spacer(Modifier.height(18.dp))
        Text("Kustom Lebar Terkecil (DPI)", color = JrxText, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            Button(
                onClick = { },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = JrxRed),
                modifier = Modifier.weight(1f).height(50.dp)
            ) { Text("Terapkan", color = Color.White, fontWeight = FontWeight.Bold) }
            OBox("393", "dp", Modifier.weight(1f))
        }
    }
}

@Composable
private fun OBox(value: String, unit: String, mod: Modifier) {
    Column(
        mod.background(JrxCard, RoundedCornerShape(12.dp))
            .border(1.dp, JrxCardEdge, RoundedCornerShape(12.dp)).padding(14.dp)
    ) {
        Text(value, color = JrxText, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Text(unit, color = JrxMuted, fontSize = 11.sp)
    }
}

@Composable
fun TouchConfigScreen() {
    val ctx = LocalContext.current
    val items = listOf("Tracking", "Sensi High", "Anti Delay", "Flicking Pro", "Drag Precision")
    Column(Modifier.fillMaxSize().background(JrxBg).padding(20.dp)) {
        Text("← Touch Config", color = JrxText, fontSize = 24.sp, fontWeight = FontWeight.Black)
        Spacer(Modifier.height(16.dp))
        items.forEach {
            Row(
                Modifier.fillMaxWidth().padding(bottom = 10.dp)
                    .background(JrxCard, RoundedCornerShape(14.dp))
                    .border(1.dp, JrxCardEdge, RoundedCornerShape(14.dp))
                    .clickable {
                        TouchInjector.refresh()
                        TouchInjector.swipe(540f, 1200f, 540f, 800f)
                    }
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(it, color = JrxText, fontWeight = FontWeight.Bold)
                Text("Ready", color = JrxMuted, fontSize = 11.sp)
            }
        }
    }
}

@Composable
fun KernelMatrixScreen() {
    var progress by remember { mutableStateOf(0) }
    Column(
        Modifier.fillMaxSize().background(JrxBg).padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("← Kernel Matrix", color = JrxText, fontSize = 24.sp, fontWeight = FontWeight.Black, modifier = Modifier.align(Alignment.Start))
        Text("Kernel Binary Assembly Patching Engine", color = JrxMuted, fontSize = 11.sp, modifier = Modifier.align(Alignment.Start))
        Spacer(Modifier.height(24.dp))
        Box(
            Modifier.fillMaxWidth().height(180.dp)
                .background(Color(0xFF061006), RoundedCornerShape(14.dp))
                .border(1.dp, JrxCardEdge, RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("$progress%", color = JrxGreen, fontSize = 40.sp, fontWeight = FontWeight.Black)
                Text("READY TO PATCH", color = JrxGreen.copy(alpha = 0.7f), fontSize = 12.sp)
            }
        }
        Spacer(Modifier.height(20.dp))
        Button(
            onClick = { progress = (progress + 25).coerceAtMost(100) },
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = JrxRed),
            modifier = Modifier.fillMaxWidth().height(52.dp)
        ) { Text("</> EXECUTE PATCH", color = Color.White, fontWeight = FontWeight.Bold) }
    }
}

@Composable
fun SystemCleanScreen() {
    val ctx = LocalContext.current
    var progress by remember { mutableStateOf(0) }
    Column(
        Modifier.fillMaxSize().background(JrxBg).padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("← System Clean", color = JrxText, fontSize = 24.sp, fontWeight = FontWeight.Black, modifier = Modifier.align(Alignment.Start))
        Text("System Cache & Temporary File Cleaner", color = JrxMuted, fontSize = 11.sp, modifier = Modifier.align(Alignment.Start))
        Spacer(Modifier.height(40.dp))
        Box(
            Modifier.size(160.dp).border(6.dp, JrxCardEdge, RoundedCornerShape(80.dp)),
            contentAlignment = Alignment.Center
        ) { Text("$progress%", color = JrxText, fontSize = 28.sp, fontWeight = FontWeight.Bold) }
        Spacer(Modifier.height(24.dp))
        Button(
            onClick = {
                ctx.cacheDir.deleteRecursively()
                ctx.externalCacheDir?.deleteRecursively()
                progress = 100
            },
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = JrxRed),
            modifier = Modifier.fillMaxWidth().height(52.dp)
        ) { Text("CLEAN NOW", color = Color.White, fontWeight = FontWeight.Bold) }
    }
}