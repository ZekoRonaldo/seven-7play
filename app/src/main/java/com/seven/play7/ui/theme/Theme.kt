package com.seven.play7.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

enum class AuroraThemeName { AURORA, DARK_NEON, SUNSET }

@Immutable
data class AuroraColors(
    val theme: AuroraThemeName,
    val isDark: Boolean,
    val bgTop: Color,
    val bgBottom: Color,
    val glowA: Color,
    val glowB: Color,
    val glassFill: Color,
    val glassBorder: Color,
    val cardFill: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textTertiary: Color,
    val accent: Color,
    val selectedChip: Color,
    val gradientStart: Color,
    val gradientEnd: Color,
    val bannerStart: Color,
    val bannerEnd: Color,
    val playerTop: Color,
    val playerBottom: Color,
    val miniPlayer: Color,
    val navBarFill: Color,
    val sliderTrack: Color,
)

private fun auroraColors(accent: Color) = AuroraColors(
    theme = AuroraThemeName.AURORA,
    isDark = false,
    bgTop = Tokens.BgTop,
    bgBottom = Tokens.BgBottom,
    glowA = Tokens.GlowPink,
    glowB = Tokens.GlowBlue,
    glassFill = Tokens.GlassFill.copy(alpha = 0.42f),
    glassBorder = Tokens.GlassBorder,
    cardFill = Color.White.copy(alpha = 0.42f),
    textPrimary = Tokens.Navy,
    textSecondary = Tokens.Navy70,
    textTertiary = Tokens.Navy55,
    accent = accent,
    selectedChip = Tokens.SelectedChip,
    gradientStart = Tokens.GradientStart,
    gradientEnd = Tokens.GradientEnd,
    bannerStart = Tokens.LibraryBanner,
    bannerEnd = Color(0xFF3A3F7A),
    playerTop = Tokens.PlayerDarkTop,
    playerBottom = Tokens.PlayerDarkBottom,
    miniPlayer = Tokens.MiniPlayer,
    navBarFill = Color.White.copy(alpha = 0.55f),
    sliderTrack = Tokens.Navy.copy(alpha = 0.18f),
)

private fun darkNeonColors(accent: Color) = AuroraColors(
    theme = AuroraThemeName.DARK_NEON,
    isDark = true,
    bgTop = Color(0xFF0B0A1F),
    bgBottom = Color(0xFF1B1040),
    glowA = Color(0xFF7B2BFF),
    glowB = Color(0xFF00E5FF),
    glassFill = Color(0xFF1B1740).copy(alpha = 0.72f),
    glassBorder = Color(0x33FFFFFF),
    cardFill = Color(0xFF211C4D).copy(alpha = 0.72f),
    textPrimary = Color(0xFFF2EEFF),
    textSecondary = Color(0xCCF2EEFF),
    textTertiary = Color(0x99F2EEFF),
    accent = accent,
    selectedChip = Color(0xFF6C4BFF),
    gradientStart = Color(0xFF7B4BFF),
    gradientEnd = Color(0xFFB14BFF),
    bannerStart = Color(0xFF241B54),
    bannerEnd = Color(0xFF3B1E7A),
    playerTop = Color(0xFF08061A),
    playerBottom = Color(0xFF241458),
    miniPlayer = Color(0xFF2B2468),
    navBarFill = Color(0xFF14102E).copy(alpha = 0.85f),
    sliderTrack = Color.White.copy(alpha = 0.18f),
)

private fun sunsetColors(accent: Color) = AuroraColors(
    theme = AuroraThemeName.SUNSET,
    isDark = false,
    bgTop = Color(0xFFFFE6D2),
    bgBottom = Color(0xFFFFC7B4),
    glowA = Color(0xFFFF9A6B),
    glowB = Color(0xFFFFD08A),
    glassFill = Color(0xFFFFD9C7).copy(alpha = 0.5f),
    glassBorder = Color(0x99FFFFFF),
    cardFill = Color.White.copy(alpha = 0.45f),
    textPrimary = Color(0xFF3A1B2E),
    textSecondary = Color(0xB33A1B2E),
    textTertiary = Color(0x8C3A1B2E),
    accent = accent,
    selectedChip = Color(0xFFF0653B),
    gradientStart = Color(0xFFFF8A5B),
    gradientEnd = Color(0xFFFFB35C),
    bannerStart = Color(0xFF5A2340),
    bannerEnd = Color(0xFF8C3B45),
    playerTop = Color(0xFF2A1226),
    playerBottom = Color(0xFF5C2540),
    miniPlayer = Color(0xFF7A3B4E),
    navBarFill = Color.White.copy(alpha = 0.55f),
    sliderTrack = Color(0xFF3A1B2E).copy(alpha = 0.16f),
)

@Composable
fun colorsFor(theme: AuroraThemeName, accent: Color): AuroraColors = when (theme) {
    AuroraThemeName.AURORA -> auroraColors(accent)
    AuroraThemeName.DARK_NEON -> darkNeonColors(accent)
    AuroraThemeName.SUNSET -> sunsetColors(accent)
}

val LocalAuroraColors = staticCompositionLocalOf { auroraColors(Tokens.AccentViolet) }

val LocalRoundedCorners = staticCompositionLocalOf { true }
val LocalBlurEnabled = staticCompositionLocalOf { true }

/** Appearance > Show Album Art. False draws the plain tile instead of the cover. */
val LocalShowAlbumArt = staticCompositionLocalOf { true }

object AuroraTheme {
    val colors: AuroraColors
        @Composable get() = LocalAuroraColors.current
}

@Composable
fun Seven7PlayTheme(
    theme: AuroraThemeName = AuroraThemeName.AURORA,
    accent: Color = Tokens.AccentViolet,
    fontScale: Float = 1f,
    roundedCorners: Boolean = true,
    blurEnabled: Boolean = true,
    showAlbumArt: Boolean = true,
    content: @Composable () -> Unit,
) {
    val colors = colorsFor(theme, accent)
    val scheme = if (colors.isDark) {
        darkColorScheme(
            primary = colors.accent,
            onPrimary = Color.White,
            background = colors.bgTop,
            onBackground = colors.textPrimary,
            surface = colors.cardFill,
            onSurface = colors.textPrimary,
            surfaceVariant = colors.glassFill,
            onSurfaceVariant = colors.textSecondary,
        )
    } else {
        lightColorScheme(
            primary = colors.accent,
            onPrimary = Color.White,
            background = colors.bgTop,
            onBackground = colors.textPrimary,
            surface = colors.cardFill,
            onSurface = colors.textPrimary,
            surfaceVariant = colors.glassFill,
            onSurfaceVariant = colors.textSecondary,
        )
    }
    val radius = if (roundedCorners) 20.dp else 6.dp
    val shapes = Shapes(
        extraSmall = RoundedCornerShape(if (roundedCorners) 10.dp else 4.dp),
        small = RoundedCornerShape(if (roundedCorners) 14.dp else 4.dp),
        medium = RoundedCornerShape(radius),
        large = RoundedCornerShape(if (roundedCorners) 28.dp else 8.dp),
        extraLarge = RoundedCornerShape(if (roundedCorners) 32.dp else 10.dp),
    )
    CompositionLocalProvider(
        LocalAuroraColors provides colors,
        LocalRoundedCorners provides roundedCorners,
        LocalBlurEnabled provides blurEnabled,
        LocalShowAlbumArt provides showAlbumArt,
    ) {
        MaterialTheme(
            colorScheme = scheme,
            typography = auroraTypography(fontScale),
            shapes = shapes,
            content = content,
        )
    }
}
