package com.jrx.injector.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val JrxRed       = Color(0xFFFF1A1A)
val JrxRedDeep   = Color(0xFFB30000)
val JrxBg        = Color(0xFF070202)
val JrxCard      = Color(0xFF1A0505)
val JrxCardEdge  = Color(0xFF3A0A0A)
val JrxText      = Color(0xFFF2E6E6)
val JrxMuted     = Color(0xFF9A7E7E)
val JrxGreen     = Color(0xFF29D67A)

private val scheme = darkColorScheme(
    primary = JrxRed,
    onPrimary = Color.White,
    background = JrxBg,
    surface = JrxCard,
    onSurface = JrxText,
    secondary = JrxRedDeep,
    error = JrxRed
)

@Composable
fun JrxTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = scheme, content = content)
}