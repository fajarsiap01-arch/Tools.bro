package com.jrx.injector.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jrx.injector.ui.theme.*

@Composable
fun SystemCleanScreen(onBack: () -> Unit = {}) {
    val ctx = LocalContext.current
    var progress by remember { mutableStateOf(0) }
    var status by remember { mutableStateOf("System Cache & Temporary File Cleaner") }

    Column(
        Modifier
            .fillMaxSize()
            .background(JrxBg)
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, null, tint = JrxText)
            }
            Column {
                Text("System Clean", color = JrxText, fontSize = 24.sp, fontWeight = FontWeight.Black)
                Text(status, color = JrxMuted, fontSize = 11.sp)
            }
        }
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
                status = "Cache & temporary files cleaned"
            },
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = JrxRed),
            modifier = Modifier.fillMaxWidth().height(52.dp)
        ) { Text("CLEAN NOW", color = Color.White, fontWeight = FontWeight.Bold) }
    }
}
