package com.valo.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.googlefonts.Font
import androidx.compose.ui.text.googlefonts.GoogleFont
import androidx.compose.ui.unit.sp
import com.valo.app.R

/** Nocturne Volt hybrid — paper day + night rail accents */
val ValoBg = Color(0xFFF3F6FB)
val ValoBgDeep = Color(0xFF050810)
val ValoPaper = Color(0xFFE8EEF6)
val ValoSurface = Color(0xFFFFFFFF)
val ValoSurface2 = Color(0xFFEEF3F9)
val ValoLine = Color(0x1A0F2846)
val ValoText = Color(0xFF0B1220)
val ValoDim = Color(0xFF5A6B82)
val ValoSignal = Color(0xFF6BFF8C)
val ValoSignalHot = Color(0xFF059669)
val ValoChampagne = Color(0xFF0F1B2D)
val ValoWarn = Color(0xFFD97706)
val ValoDanger = Color(0xFFE11D48)
val ValoInfo = Color(0xFF0B7EC8)
val ValoCyan = Color(0xFF0B7EC8)
val ValoRail = Color(0xFF0A101C)

private val googleFontProvider = GoogleFont.Provider(
    providerAuthority = "com.google.android.gms.fonts",
    providerPackage = "com.google.android.gms",
    certificates = R.array.com_google_android_gms_fonts_certs,
)

val ValoDisplayFont = FontFamily(
    Font(GoogleFont("Syne"), googleFontProvider, FontWeight.Bold),
    Font(GoogleFont("Syne"), googleFontProvider, FontWeight.SemiBold),
    Font(GoogleFont("Syne"), googleFontProvider, FontWeight.Medium),
)

val ValoUiFont = FontFamily(
    Font(GoogleFont("Manrope"), googleFontProvider, FontWeight.Normal),
    Font(GoogleFont("Manrope"), googleFontProvider, FontWeight.Medium),
    Font(GoogleFont("Manrope"), googleFontProvider, FontWeight.SemiBold),
    Font(GoogleFont("Manrope"), googleFontProvider, FontWeight.Bold),
)

val ValoMonoFont = FontFamily(
    Font(GoogleFont("JetBrains Mono"), googleFontProvider, FontWeight.Normal),
    Font(GoogleFont("JetBrains Mono"), googleFontProvider, FontWeight.Medium),
    Font(GoogleFont("JetBrains Mono"), googleFontProvider, FontWeight.Bold),
)

private val colors = lightColorScheme(
    primary = ValoSignal,
    onPrimary = ValoBgDeep,
    background = ValoBg,
    surface = ValoSurface,
    onBackground = ValoText,
    onSurface = ValoText,
    secondary = ValoCyan,
    onSecondary = Color.White,
    error = ValoDanger,
    onError = Color.White,
)

private val valoTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = ValoDisplayFont,
        fontWeight = FontWeight.Bold,
        fontSize = 42.sp,
        color = ValoText,
        letterSpacing = (-1.2).sp,
    ),
    displayMedium = TextStyle(
        fontFamily = ValoDisplayFont,
        fontWeight = FontWeight.Bold,
        fontSize = 32.sp,
        color = ValoText,
        letterSpacing = (-0.8).sp,
    ),
    titleLarge = TextStyle(
        fontFamily = ValoDisplayFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 22.sp,
        color = ValoText,
        letterSpacing = (-0.4).sp,
    ),
    titleMedium = TextStyle(
        fontFamily = ValoUiFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        color = ValoText,
    ),
    bodyLarge = TextStyle(
        fontFamily = ValoUiFont,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        color = ValoText,
    ),
    bodyMedium = TextStyle(
        fontFamily = ValoUiFont,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        color = ValoText,
    ),
    labelLarge = TextStyle(
        fontFamily = ValoMonoFont,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        color = ValoDim,
    ),
    labelMedium = TextStyle(
        fontFamily = ValoMonoFont,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        color = ValoDim,
    ),
)

@Composable
fun ValoTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = colors,
        typography = valoTypography,
        content = content,
    )
}
