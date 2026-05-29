package com.owais.minimalcalendar.presentation.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private val LightColors = lightColorScheme(
    primary = Color(0xFF1B1A18),
    onPrimary = Color(0xFFF6F1E8),
    secondary = Color(0xFF726B64),
    background = Color(0xFFF7F3EC),
    surface = Color(0xFFFFFBF6),
    surfaceVariant = Color(0xFFE6DED3),
    outline = Color(0xFFC8C0B5)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFF5EFE4),
    onPrimary = Color(0xFF1A1816),
    secondary = Color(0xFFD0C6B9),
    background = Color(0xFF141311),
    surface = Color(0xFF1C1B19),
    surfaceVariant = Color(0xFF2B2926),
    outline = Color(0xFF4F4A44)
)

private val AppTypography = Typography(
    headlineLarge = TextStyle(fontSize = 34.sp, lineHeight = 38.sp, fontWeight = FontWeight.Bold),
    headlineMedium = TextStyle(fontSize = 28.sp, lineHeight = 32.sp, fontWeight = FontWeight.SemiBold),
    titleLarge = TextStyle(fontSize = 22.sp, lineHeight = 28.sp, fontWeight = FontWeight.SemiBold),
    titleMedium = TextStyle(fontSize = 18.sp, lineHeight = 24.sp, fontWeight = FontWeight.Medium),
    bodyLarge = TextStyle(fontSize = 16.sp, lineHeight = 24.sp),
    bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 20.sp),
    labelLarge = TextStyle(fontSize = 14.sp, lineHeight = 18.sp, fontWeight = FontWeight.Medium, fontFamily = FontFamily.SansSerif)
)

@Composable
fun MinimalCalendarTheme(content: @Composable () -> Unit) {
    val colors: ColorScheme = if (isSystemInDarkTheme()) DarkColors else LightColors
    MaterialTheme(
        colorScheme = colors,
        typography = AppTypography,
        content = content
    )
}
