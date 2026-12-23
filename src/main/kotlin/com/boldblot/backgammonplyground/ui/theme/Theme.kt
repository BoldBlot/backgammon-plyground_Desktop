package com.boldblot.backgammonplyground.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.boldblot.backgammonplyground.generated.resources.archivo_extrabold

// Bold Blot brand: ink, warm white and greys; red (the checker) is the only accent and is kept for
// the main call to action (see [BrandRed]).
private val Dark = darkColorScheme(
    primary = Color(0xFFF1F0EC),
    onPrimary = Color(0xFF1D1F21),
    primaryContainer = Color(0xFF3A3E41),
    onPrimaryContainer = Color(0xFFF1F0EC),
    secondary = Color(0xFF9EA1A4),
    onSecondary = Color(0xFF1D1F21),
    secondaryContainer = Color(0xFF2E3234),
    onSecondaryContainer = Color(0xFFE2E1DD),
    tertiary = Color(0xFFE5645F),
    background = Color(0xFF121414),
    onBackground = Color(0xFFF1F0EC),
    surface = Color(0xFF121414),
    onSurface = Color(0xFFF1F0EC),
    surfaceVariant = Color(0xFF2A2D2F),
    onSurfaceVariant = Color(0xFFB4B7BA),
    surfaceContainerLowest = Color(0xFF0D0F0F),
    surfaceContainerLow = Color(0xFF181B1C),
    surfaceContainer = Color(0xFF1D1F21),
    surfaceContainerHigh = Color(0xFF25282A),
    surfaceContainerHighest = Color(0xFF2E3133),
    outline = Color(0xFF8A8D90),
    outlineVariant = Color(0xFF3B3F42),
    inverseSurface = Color(0xFFF1F0EC),
    inverseOnSurface = Color(0xFF1D1F21),
    inversePrimary = Color(0xFF1D1F21),
    tertiaryContainer = Color(0xFF4A2624),
    onTertiaryContainer = Color(0xFFFFDAD6),
    surfaceTint = Color(0xFFF1F0EC),
    surfaceBright = Color(0xFF2E3133),
    surfaceDim = Color(0xFF121414),
)

private val Light = lightColorScheme(
    primary = Color(0xFF1D1F21),
    onPrimary = Color(0xFFF1F0EC),
    primaryContainer = Color(0xFFE2E1DD),
    onPrimaryContainer = Color(0xFF1D1F21),
    secondary = Color(0xFF5F6266),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE6E6E3),
    onSecondaryContainer = Color(0xFF1D1F21),
    tertiary = Color(0xFFD0302B),
    background = Color(0xFFFFFFFF),
    onBackground = Color(0xFF1D1F21),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF1D1F21),
    surfaceVariant = Color(0xFFE9E8E4),
    onSurfaceVariant = Color(0xFF5F6266),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF7F6F3),
    surfaceContainer = Color(0xFFF1F0EC),
    surfaceContainerHigh = Color(0xFFEAE9E5),
    surfaceContainerHighest = Color(0xFFE3E2DE),
    outline = Color(0xFF8A8D90),
    outlineVariant = Color(0xFFD5D4D0),
    inverseSurface = Color(0xFF2E3133),
    inverseOnSurface = Color(0xFFF1F0EC),
    inversePrimary = Color(0xFFF1F0EC),
    tertiaryContainer = Color(0xFFFFDAD6),
    onTertiaryContainer = Color(0xFF4A2624),
    surfaceTint = Color(0xFF1D1F21),
    surfaceBright = Color(0xFFFFFFFF),
    surfaceDim = Color(0xFFE3E2DE),
)

/** The brand's red, for the one main action on a screen. */
val BrandRed = Color(0xFFD0302B)

/** Archivo ExtraBold, the brand's display face (titles only). */
val Archivo: androidx.compose.ui.text.font.FontFamily
    @Composable get() = androidx.compose.ui.text.font.FontFamily(
        org.jetbrains.compose.resources.Font(com.boldblot.backgammonplyground.generated.resources.Res.font.archivo_extrabold),
    )

/** No text in the app is smaller than this. */
val MIN_TEXT = 14.sp

/** Material's sizes, with its styles under [MIN_TEXT] brought up to it. */
val DesktopTypography: Typography = Typography().let {
    it.copy(
        labelSmall = it.labelSmall.copy(fontSize = MIN_TEXT, lineHeight = 20.sp),
        labelMedium = it.labelMedium.copy(fontSize = MIN_TEXT, lineHeight = 20.sp),
        bodySmall = it.bodySmall.copy(fontSize = MIN_TEXT, lineHeight = 20.sp),
        // What a text has when nothing is said: the size of the rest.
        bodyLarge = it.bodyMedium,
    )
}

/** The colours of shared pictures (Display, "Shared pictures"): white, or dark grey (0x303030, as the share cards). */
@Composable
fun ShareTheme(dark: Boolean, content: @Composable () -> Unit) {
    MaterialTheme(
        typography = DesktopTypography.copy(bodyLarge = Typography().bodyLarge),
        colorScheme = if (dark) Dark.copy(surface = Color(0xFF303030), background = Color(0xFF303030), surfaceVariant = Color(0xFF424242)) else Light,
        content = content,
    )
}

@Composable
fun GammonTheme(theme: com.boldblot.backgammonplyground.data.AppTheme = com.boldblot.backgammonplyground.data.AppTheme.SYSTEM, content: @Composable () -> Unit) {
    val dark = when (theme) {
        com.boldblot.backgammonplyground.data.AppTheme.SYSTEM -> isSystemInDarkTheme()
        com.boldblot.backgammonplyground.data.AppTheme.LIGHT -> false
        com.boldblot.backgammonplyground.data.AppTheme.DARK -> true
    }
    androidx.compose.runtime.CompositionLocalProvider(LocalDarkTheme provides dark) {
        MaterialTheme(colorScheme = if (dark) Dark else Light, typography = DesktopTypography, content = content)
    }
}

/** Whether the app is in its dark colours (Preferences → Display, or View → Theme); use this, not isSystemInDarkTheme. */
val LocalDarkTheme = androidx.compose.runtime.staticCompositionLocalOf { false }

/** The same as a call, where isSystemInDarkTheme() was used. */
@Composable
fun isDarkTheme(): Boolean = LocalDarkTheme.current
