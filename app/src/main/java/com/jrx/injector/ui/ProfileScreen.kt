package com.jrx.injector.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jrx.injector.BuildConfig
import com.jrx.injector.ui.theme.*

@Composable
fun ProfileScreen(onBack: () -> Unit = {}) {
    Column(
        Modifier.fillMaxSize().background(JrxBg)
            .verticalScroll(rememberScrollState()).padding(20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null, tint = JrxText) }
            Column {
                Text("Profil User", color = JrxText, fontSize = 24.sp, fontWeight = FontWeight.Black)
                Text("Informasi aplikasi & sosial media", color = JrxMuted, fontSize = 11.sp)
            }
        }

        Spacer(Modifier.height(16.dp))

        Row(
            Modifier.fillMaxWidth().background(JrxCard, RoundedCornerShape(14.dp))
                .border(1.dp, JrxCardEdge, RoundedCornerShape(14.dp)).padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.Person, null, tint = JrxRed, modifier = Modifier.size(40.dp))
            Spacer(Modifier.width(12.dp))
            Column {
                Text("User JRX", color = JrxText, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text("ID CRACK BY PUT", color = JrxRed, fontSize = 11.sp)
            }
        }

        Spacer(Modifier.height(16.dp))
        Text("INFORMASI APLIKASI", color = JrxMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))

        InfoRow("Produk Keamanan Sistem", "TERPROTEKSI", JrxGreen)
        Spacer(Modifier.height(8.dp))
        InfoRow("Status Mesin Injector", "ONLINE", JrxGreen)
        Spacer(Modifier.height(8.dp))
        InfoRow("Versi Aplikasi", BuildConfig.VERSION_NAME, JrxText)

        Spacer(Modifier.height(16.dp))
        Text("SOSIAL MEDIA OFFICIAL", color = JrxMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        InfoRow("Saluran PutZxInjector (WhatsApp)", ">", JrxRed)
        Spacer(Modifier.height(8.dp))
        InfoRow("TikTok Official @putzymc", ">", JrxRed)
        Spacer(Modifier.height(8.dp))
        InfoRow("YouTube Official @PutraZID", ">", JrxRed)

        Spacer(Modifier.height(16.dp))
        Text("WEBSITE OFFICIAL STORE", color = JrxMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        InfoRow("Website Official Store", "Prabowo", JrxRed)
    }
}

@Composable
private fun InfoRow(label: String, value: String, valueColor: Color) {
    Row(
        Modifier.fillMaxWidth().background(JrxCard, RoundedCornerShape(14.dp))
            .border(1.dp, JrxCardEdge, RoundedCornerShape(14.dp)).padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = JrxText, fontSize = 13.sp)
        Text(value, color = valueColor, fontWeight = FontWeight.Bold, fontSize = 12.sp)
    }
}