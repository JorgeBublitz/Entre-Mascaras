package com.jogodeducao.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Identidade visual própria: Castelo do Drácula (Sangue Carmesim Profundo & Obsidiana)
val ClipIndigoTop = Color(0xFF141624)
val ClipIndigoLight = Color(0xFF23273D)
val ClipIndigoDark = Color(0xFF0B0D16)
val ClipPink = Color(0xFF7B111E)
val ClipPinkDark = Color(0xFF560A13)
val GoldAccent = Color(0xFFE0B44A)

val MidnightBg = ClipIndigoDark
val MidnightSurface = Color(0xFF181B2C)
val MidnightTopBar = ClipIndigoTop
val CrimsonAccent = ClipPink
val CrimsonDark = ClipPinkDark
val TextMuted = Color(0xFFA0A8C2)
val CardLight = Color(0xFF181B2C)
val CardTextDark = Color(0xFFF4EFEA)

private val BaseGameColorScheme = darkColorScheme(
    primary = ClipPink,
    secondary = GoldAccent,
    background = ClipIndigoDark,
    surface = ClipIndigoTop,
    surfaceVariant = ClipIndigoLight,
    onPrimary = Color.White,
    onSecondary = Color(0xFF141624),
    onBackground = CardTextDark,
    onSurface = CardTextDark,
    error = Color(0xFFEF5350)
)

@Composable
fun JogoDeducaoTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = BaseGameColorScheme,
        content = content
    )
}
