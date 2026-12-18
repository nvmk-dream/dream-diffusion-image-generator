package com.dreamdiffusion.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

object DreamColors {
    val DeepInk = Color(0xFF0E1B2B)
    val SlateInk = Color(0xFF33475B)
    val MutedInk = Color(0xFF5A6F82)

    val RoyalIndigo = Color(0xFF4B56E8)
    val PeacockBlue = Color(0xFF0891B2)
    val PeacockCyan = Color(0xFF22B8CF)
    val SoftLavender = Color(0xFFE8ECFF)
    val RoyalGold = Color(0xFFC99A3B)
    val SoftGoldBorder = Color(0x99E4C57A)

    val GlassSurface = Color(0xD4FFFFFF)       // ~83% luminous white glass
    val GlassSurfaceStrong = Color(0xEBF7FCFF) // ~92% for top/bottom bars
    val GlassBorder = Color(0xCCFFFFFF)
    val WallpaperScrim = Color(0x47EBF7FC)     // Lets peacock feathers shine cleanly

    val DangerRed = Color(0xFFDC2626)
    val DangerSoft = Color(0xE6FEE2E2)
    val SuccessTeal = Color(0xFF0D9488)
    val BustGreen = Color(0xFF15803D)
    val BustGreenSoft = Color(0x1F16A34A)
    val BustGreenOnDark = Color(0xFF4ADE80)
    val CloudBlue = Color(0xFF2563EB)
}

private val DreamLightScheme = lightColorScheme(
    primary = DreamColors.RoyalIndigo,
    onPrimary = Color.White,
    primaryContainer = DreamColors.SoftLavender,
    onPrimaryContainer = DreamColors.DeepInk,
    secondary = DreamColors.PeacockBlue,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD9F3F8),
    onSecondaryContainer = DreamColors.DeepInk,
    tertiary = DreamColors.RoyalGold,
    onTertiary = Color.White,
    background = Color(0xFFE9F5FA),
    onBackground = DreamColors.DeepInk,
    surface = Color(0xFFF5FBFE),
    onSurface = DreamColors.DeepInk,
    surfaceVariant = Color(0xFFDCEEF5),
    onSurfaceVariant = DreamColors.SlateInk,
    outline = Color(0xFF9EBAC7),
    error = DreamColors.DangerRed,
    onError = Color.White
)

private val DreamTypography = Typography(
    headlineSmall = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 23.sp,
        lineHeight = 29.sp,
        letterSpacing = (-0.3).sp,
        color = DreamColors.DeepInk
    ),
    titleMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        color = DreamColors.DeepInk
    ),
    titleSmall = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 19.sp,
        color = DreamColors.DeepInk
    ),
    bodyLarge = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp,
        color = DreamColors.DeepInk
    ),
    bodyMedium = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 13.5.sp,
        lineHeight = 19.sp
    ),
    labelMedium = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp
    )
)

@Composable
fun DreamDiffusionTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DreamLightScheme,
        typography = DreamTypography,
        content = content
    )
}
