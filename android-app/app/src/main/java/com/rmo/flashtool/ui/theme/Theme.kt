package com.rmo.flashtool.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

object RmoColors {
    val Background = Color(0xFF061214)
    val Surface = Color(0xFF0B1D21)
    val SurfaceElevated = Color(0xFF10282D)
    val EmeraldGlow = Color(0xFF00E5B4)
    val Turquoise = Color(0xFF14B8A6)
    val CyanAccent = Color(0xFF2DD4BF)
    val SuccessGreen = Color(0xFF22C55E)
    val WarningAmber = Color(0xFFF59E0B)
    val DangerRed = Color(0xFFEF4444)
    val TextPrimary = Color(0xFFE6FFF9)
    val TextSecondary = Color(0xFF8ABAB0)
    val BorderGlow = Color(0x4D00E5B4)
    val BorderSubtle = Color(0x2614B8A6)
}

private val RmoDarkColorScheme = darkColorScheme(
    primary = RmoColors.EmeraldGlow,
    onPrimary = Color(0xFF00211A),
    primaryContainer = Color(0xFF004D3D),
    onPrimaryContainer = RmoColors.TextPrimary,
    secondary = RmoColors.Turquoise,
    onSecondary = Color(0xFF00201C),
    secondaryContainer = Color(0xFF0E3A36),
    onSecondaryContainer = RmoColors.TextPrimary,
    tertiary = RmoColors.CyanAccent,
    background = RmoColors.Background,
    onBackground = RmoColors.TextPrimary,
    surface = RmoColors.Surface,
    onSurface = RmoColors.TextPrimary,
    surfaceVariant = RmoColors.SurfaceElevated,
    onSurfaceVariant = RmoColors.TextSecondary,
    error = RmoColors.DangerRed,
    outline = RmoColors.BorderGlow
)

private val RmoTypography = Typography(
    headlineSmall = TextStyle(
        fontSize = 22.sp,
        fontWeight = FontWeight.Bold,
        color = RmoColors.TextPrimary
    ),
    titleMedium = TextStyle(
        fontSize = 16.sp,
        fontWeight = FontWeight.SemiBold,
        color = RmoColors.TextPrimary
    ),
    bodyMedium = TextStyle(
        fontSize = 14.sp,
        fontWeight = FontWeight.Normal,
        color = RmoColors.TextPrimary
    ),
    bodySmall = TextStyle(
        fontSize = 12.sp,
        fontWeight = FontWeight.Normal,
        color = RmoColors.TextSecondary
    ),
    labelMedium = TextStyle(
        fontSize = 12.sp,
        fontWeight = FontWeight.Medium,
        color = RmoColors.EmeraldGlow
    )
)

@Composable
fun RmoFlashToolTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = RmoDarkColorScheme,
        typography = RmoTypography,
        content = content
    )
}
