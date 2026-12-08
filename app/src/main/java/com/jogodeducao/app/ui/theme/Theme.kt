package com.jogodeducao.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.jogodeducao.app.R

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

private val CinzelFontFamily = FontFamily(
    Font(R.font.cinzel_bold, FontWeight.Bold),
    Font(R.font.cinzel_extrabold, FontWeight.ExtraBold)
)

private val JakartaFontFamily = FontFamily(
    Font(R.font.jakarta_regular, FontWeight.Normal),
    Font(R.font.jakarta_medium, FontWeight.Medium),
    Font(R.font.jakarta_bold, FontWeight.Bold)
)

private val NoiteCarmesimTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = CinzelFontFamily,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 48.sp,
        lineHeight = 54.sp,
        letterSpacing = 1.sp
    ),
    headlineLarge = TextStyle(
        fontFamily = CinzelFontFamily,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 32.sp,
        lineHeight = 38.sp,
        letterSpacing = 0.6.sp
    ),
    headlineMedium = TextStyle(
        fontFamily = CinzelFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        lineHeight = 32.sp,
        letterSpacing = 0.4.sp
    ),
    headlineSmall = TextStyle(
        fontFamily = CinzelFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 21.sp,
        lineHeight = 27.sp,
        letterSpacing = 0.3.sp
    ),
    titleLarge = TextStyle(
        fontFamily = CinzelFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 19.sp,
        lineHeight = 25.sp,
        letterSpacing = 0.25.sp
    ),
    titleMedium = TextStyle(
        fontFamily = JakartaFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    titleSmall = TextStyle(
        fontFamily = JakartaFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = JakartaFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 23.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = JakartaFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    bodySmall = TextStyle(
        fontFamily = JakartaFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 17.sp
    ),
    labelLarge = TextStyle(
        fontFamily = JakartaFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.4.sp
    ),
    labelMedium = TextStyle(
        fontFamily = JakartaFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp
    ),
    labelSmall = TextStyle(
        fontFamily = JakartaFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 15.sp,
        letterSpacing = 0.3.sp
    )
)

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
        typography = NoiteCarmesimTypography,
        content = content
    )
}
