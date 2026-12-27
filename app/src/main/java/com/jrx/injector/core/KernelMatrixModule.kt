package com.jrx.injector.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jrx.injector.core.KernelMatrixModule
import com.jrx.injector.ui.theme.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun KernelMatrixScreen(onBack: () -> Unit = {}) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var progress by remember { mutableStateOf(KernelMatrixModule.progress) }
    var patched by remember { mutableStateOf(KernelMatrixModule.isPatched) }
    var logs by remember { mutableStateOf(KernelMatrixModule.logs.toList()) }
    var running by remember { mutableStateOf(false) }
    var timestamp by remember { mutableStateOf(currentTimestamp()) }

    val infiniteTransition = rememberInfiniteTransition(label = "rain")
    val rainOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "offset"
    )

    Column(
        Modifier
            .fillMaxSize()
            .background(JrxBg)
            .verticalScroll(rememberScrollState())
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .background(Color(0xFF0D0202))
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text("Nexus", color = JrxText, fontSize = 26.sp, fontWeight = FontWeight.Black)
                Text("System Injector", color = JrxMuted, fontSize = 13.sp)
            }
            Column(horizontalAlignment = Alignment.End) {
                Box(
                    Modifier
                        .background(Color(0xFF3A0808), RoundedCornerShape(6.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text("ID CRACK BY PUT", color = JrxRed, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(3.dp))
                Text("PutZxInjector", color = JrxText, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(Modifier.height(10.dp))

        Row(
            Modifier.padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, null, tint = JrxText)
            }
            Column {
                Text("Kernel Matrix", color = JrxText, fontSize = 24.sp, fontWeight = FontWeight.Black)
                Text("Kernel Binary Assembly Patching Engine", color = JrxMuted, fontSize = 11.sp)
            }
        }

        Spacer(Modifier.height(16.dp))

        Box(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .height(240.dp)
                .background(Color(0xFF050A05), RoundedCornerShape(14.dp))
                .border(1.dp, Color(0xFF1A3A1A), RoundedCornerShape(14.dp))
        ) {
            Canvas(Modifier.fillMaxSize()) {
                drawBinaryRain(rainOffset)
            }
            Column(
                Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "$progress%",
                    color = Color(0xFF1ADB4B),
                    fontSize = 56.sp,
                    fontWeight = FontWeight.Black
                )
                Text(
                    if (patched) "KERNEL PATCHED!" else "READY TO PATCH",
                    color = Color(0xFF1ADB4B),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(Modifier.height(18.dp))

        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .background(Color(0xFF0A0202), RoundedCornerShape(12.dp))
                .border(1.dp, JrxCardEdge, RoundedCornerShape(12.dp))
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    ">_",
                    color = JrxRed,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace
                )
                Spacer(Modifier.width(12.dp))
                Text(
                    "KERNEL / ASSEMBLY LOGS",
                    color = JrxRed,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    modifier = Modifier.weight(1f)
                )
                Text(timestamp, color = JrxMuted, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
            }
            Spacer(Modifier.height(12.dp))
            HorizontalDivider(color = Color(0xFF2A0606))
            Spacer(Modifier.height(10.dp))

            if (logs.isEmpty()) {
                Text(
                    "Awaiting patch execution...",
                    color = JrxMuted,
                    fontSize = 12.sp,
                    fontFamily = FontFamily.Monospace
                )
            } else {
                logs.forEach { line ->
                    Row(Modifier.padding(vertical = 5.dp), verticalAlignment = Alignment.Top) {
                        Icon(
                            Icons.Default.CheckCircle,
                            null,
                            tint = if (line.success) Color(0xFF1ADB4B) else JrxRed,
                            modifier = Modifier.size(16.dp).padding(top = 1.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            buildAnnotatedString {
                                withStyle(
                                    SpanStyle(
                                        color = JrxRed,
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                ) {
                                    append(line.hex)
                                }
                                withStyle(
                                    SpanStyle(
                                        color = JrxText,
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 11.sp
                                    )
                                ) {
                                    append("  ${line.tag} ${line.message}")
                                }
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            if (patched) {
                Spacer(Modifier.height(10.dp))
                Text(
                    "⌄ Kernel assembly patching completed.",
                    color = JrxMuted,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace
                )
            }
        }

        Spacer(Modifier.height(18.dp))

        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier
                    .size(10.dp)
                    .background(
                        if (patched) Color(0xFF1ADB4B) else JrxRed,
                        RoundedCornerShape(5.dp)
                    )
            )
            Spacer(Modifier.width(10.dp))
            Column {
                Text("KERNEL STATUS", color = JrxMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Text(
                    if (patched) "Kernel Active & Patched" else "Ready to patch...",
                    color = if (patched) Color(0xFF1ADB4B) else JrxMuted,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        if (!patched) {
            Spacer(Modifier.height(10.dp))
            Button(
                onClick = {
                    if (!running) {
                        running = true
                        timestamp = currentTimestamp()
                        scope.launch {
                            KernelMatrixModule.executePatch(
                                ctx = ctx,
                                onProgress = { progress = it },
                                onLog = { logs = KernelMatrixModule.logs.toList() }
                            )
                            patched = KernelMatrixModule.isPatched
                            running = false
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .height(54.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = JrxRed,
                    disabledContainerColor = Color(0xFF3A0808)
                ),
                enabled = !running
            ) {
                Text(
                    if (running) "PATCHING..." else "</> EXECUTE PATCH  →",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
        }

        Spacer(Modifier.height(30.dp))
    }
}

private fun currentTimestamp(): String {
    val fmt = SimpleDateFormat("dd-MM-yyyy HH:mm:ss", Locale.getDefault())
    return fmt.format(Date())
}

private fun DrawScope.drawBinaryRain(offset: Float) {
    val columns = 22
    val rows = 14
    val charW = size.width / columns
    val charH = size.height / rows
    val random = Random(42)

    for (c in 0 until columns) {
        val colOffset = (offset + random.nextFloat()) % 1f
        for (r in 0 until rows) {
            val y = ((r + colOffset * rows) % rows) * charH
            val alpha = 0.25f + random.nextFloat() * 0.45f
            drawRect(
                color = Color(0xFF1ADB4B).copy(alpha = alpha * 0.15f),
                topLeft = Offset(c * charW + charW * 0.3f, y),
                size = Size(charW * 0.4f, charH * 0.3f)
            )
        }
    }
}
