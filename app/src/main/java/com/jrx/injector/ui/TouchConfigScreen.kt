package com.jrx.injector.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jrx.injector.core.TouchInjector
import com.jrx.injector.ui.theme.*

@Composable
fun TouchConfigScreen(onBack: () -> Unit = {}) {
    val items = listOf("Tracking", "Sensi High", "Anti Delay", "Flicking Pro", "Drag Precision")
    var selected by remember { mutableStateOf<String?>(null) }

    Column(
        Modifier
            .fillMaxSize()
            .background(JrxBg)
            .padding(20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, null, tint = JrxText)
            }
            Column {
                Text("Touch Config", color = JrxText, fontSize = 24.sp, fontWeight = FontWeight.Black)
                Text("Konfigurasi sensitivitas sentuh optimal", color = JrxMuted, fontSize = 11.sp)
            }
        }
        Spacer(Modifier.height(16.dp))
        items.forEach { name ->
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp)
                    .background(JrxCard, RoundedCornerShape(14.dp))
                    .border(1.dp, if (selected == name) JrxRed else JrxCardEdge, RoundedCornerShape(14.dp))
                    .clickable {
                        selected = name
                        TouchInjector.refresh()
                        TouchInjector.swipe(540f, 1200f, 540f, 800f)
                    }
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(name, color = JrxText, fontWeight = FontWeight.Bold)
                    Text(
                        if (selected == name) "Active" else "Ready",
                        color = if (selected == name) JrxGreen else JrxMuted,
                        fontSize = 11.sp
                    )
                }
                Box(
                    Modifier
                        .size(10.dp)
                        .background(
                            if (selected == name) JrxGreen else JrxCardEdge,
                            RoundedCornerShape(5.dp)
                        )
                )
            }
        }
    }
}
