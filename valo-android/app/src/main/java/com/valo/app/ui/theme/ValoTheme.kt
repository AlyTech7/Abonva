package com.valo.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val ValoBg = Color(0xFF0B0F14)
val ValoSurface = Color(0xFF161D27)
val ValoLine = Color(0xFF243041)
val ValoText = Color(0xFFE8EEF6)
val ValoDim = Color(0xFF8B9BB0)
val ValoSignal = Color(0xFFB6FF3B)
val ValoWarn = Color(0xFFFFB020)
val ValoDanger = Color(0xFFFF4D4D)
val ValoInfo = Color(0xFF5AD1FF)

private val colors = darkColorScheme(
    primary = ValoSignal,
    onPrimary = ValoBg,
    background = ValoBg,
    surface = ValoSurface,
    onBackground = ValoText,
    onSurface = ValoText,
    secondary = ValoInfo,
    error = ValoDanger,
)

@Composable
fun ValoTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = colors,
        typography = MaterialTheme.typography.copy(
            displayLarge = TextStyle(
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Bold,
                fontSize = 40.sp,
                color = ValoText,
            ),
            titleLarge = TextStyle(
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.SemiBold,
                fontSize = 22.sp,
                color = ValoText,
            ),
            bodyLarge = TextStyle(
                fontFamily = FontFamily.SansSerif,
                fontSize = 16.sp,
                color = ValoText,
            ),
            labelLarge = TextStyle(
                fontFamily = FontFamily.Monospace,
                fontSize = 14.sp,
                color = ValoDim,
            ),
        ),
        content = content,
    )
}
