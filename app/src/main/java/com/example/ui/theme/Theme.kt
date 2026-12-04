package com.example.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.model.CockpitLook

@Immutable
data class CockpitLookSpec(
    val look: CockpitLook = CockpitLook.SKYLINE,
    val cardCornerRadius: Dp = 20.dp,
    val buttonCornerRadius: Dp = 14.dp,
    val cardBorderAlpha: Float = 0.55f,
    val forwardLeaningGauge: Boolean = false,
    val showAccentStripe: Boolean = true,
    val useHorizonGlow: Boolean = true,
    val studioMinimalMode: Boolean = false
)

val LocalCockpitLookSpec = staticCompositionLocalOf { CockpitLookSpec() }

private fun buildLookSpec(look: CockpitLook): CockpitLookSpec = when (look) {
    CockpitLook.SKYLINE -> CockpitLookSpec(
        look = CockpitLook.SKYLINE,
        cardCornerRadius = 20.dp,
        buttonCornerRadius = 14.dp,
        cardBorderAlpha = 0.58f,
        forwardLeaningGauge = false,
        showAccentStripe = true,
        useHorizonGlow = true,
        studioMinimalMode = false
    )
    CockpitLook.SPORT -> CockpitLookSpec(
        look = CockpitLook.SPORT,
        cardCornerRadius = 16.dp,
        buttonCornerRadius = 12.dp,
        cardBorderAlpha = 0.68f,
        forwardLeaningGauge = true,
        showAccentStripe = true,
        useHorizonGlow = true,
        studioMinimalMode = false
    )
    CockpitLook.CLASSIC -> CockpitLookSpec(
        look = CockpitLook.CLASSIC,
        cardCornerRadius = 22.dp,
        buttonCornerRadius = 14.dp,
        cardBorderAlpha = 0.42f,
        forwardLeaningGauge = false,
        showAccentStripe = false,
        useHorizonGlow = false,
        studioMinimalMode = true
    )
}

private fun buildDarkColorScheme(look: CockpitLook) = when (look) {
    CockpitLook.SKYLINE -> darkColorScheme(
        primary = DimRedHighlight,
        onPrimary = Color.White,
        primaryContainer = DimRedContainer,
        onPrimaryContainer = DimRedOnContainer,
        secondary = EmeraldEco,
        onSecondary = NightObsidian,
        secondaryContainer = EmeraldContainerDark,
        onSecondaryContainer = Color(0xFF6EE7B7),
        tertiary = SkylineAmber,
        onTertiary = NightObsidian,
        error = CrimsonAlert,
        onError = Color.White,
        background = NightDeepNavy,
        onBackground = TextPrimaryDark,
        surface = NightNavySurface,
        onSurface = TextPrimaryDark,
        surfaceVariant = NightNavyPanel,
        onSurfaceVariant = TextSecondaryDark,
        surfaceContainerLow = Color(0xC00A0F1D),
        surfaceContainer = Color(0xC8101A2E),
        surfaceContainerHigh = Color(0xDB16233D),
        outline = NightNavyBorder
    )
    CockpitLook.SPORT -> darkColorScheme(
        primary = DimRedHighlight,
        onPrimary = Color.White,
        primaryContainer = DimRedContainer,
        onPrimaryContainer = DimRedOnContainer,
        secondary = EmeraldEco,
        onSecondary = NightObsidian,
        secondaryContainer = EmeraldContainerDark,
        onSecondaryContainer = Color(0xFF6EE7B7),
        tertiary = DimRedPrimary,
        onTertiary = Color.White,
        error = CrimsonAlert,
        onError = Color.White,
        background = NightDeepNavy,
        onBackground = TextPrimaryDark,
        surface = NightNavySurface,
        onSurface = TextPrimaryDark,
        surfaceVariant = NightNavyPanel,
        onSurfaceVariant = TextSecondaryDark,
        surfaceContainerLow = Color(0xC0090E1C),
        surfaceContainer = Color(0xC80F182C),
        surfaceContainerHigh = Color(0xDB15213C),
        outline = NightNavyBorder
    )
    CockpitLook.CLASSIC -> darkColorScheme(
        primary = DimRedHighlight,
        onPrimary = Color.White,
        primaryContainer = DimRedContainer,
        onPrimaryContainer = DimRedOnContainer,
        secondary = EmeraldEco,
        onSecondary = NightObsidian,
        secondaryContainer = EmeraldContainerDark,
        onSecondaryContainer = Color(0xFF6EE7B7),
        tertiary = IgnitionOrangeGlow,
        onTertiary = NightObsidian,
        error = CrimsonAlert,
        onError = Color.White,
        background = NightDeepNavy,
        onBackground = TextPrimaryDark,
        surface = NightNavySurface,
        onSurface = TextPrimaryDark,
        surfaceVariant = NightNavyPanel,
        onSurfaceVariant = TextSecondaryDark,
        surfaceContainerLow = Color(0xC00A0F1D),
        surfaceContainer = Color(0xC8101A2E),
        surfaceContainerHigh = Color(0xDB16233D),
        outline = NightNavyBorder
    )
}

private fun buildLightColorScheme(look: CockpitLook) = when (look) {
    CockpitLook.SPORT -> lightColorScheme(
        primary = Color(0xFFDC2626),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFFEE2E2),
        onPrimaryContainer = Color(0xFF7F1D1D),
        secondary = Color(0xFF059669),
        onSecondary = Color.White,
        secondaryContainer = EmeraldContainerLight,
        onSecondaryContainer = Color(0xFF065F46),
        tertiary = Color(0xFFEA580C),
        onTertiary = Color.White,
        error = CrimsonAlert,
        onError = Color.White,
        background = DayBrightCanvas,
        onBackground = DayContrastTextPrimary,
        surface = DayBrightSurface,
        onSurface = DayContrastTextPrimary,
        surfaceVariant = DayBrightPanel,
        onSurfaceVariant = DayContrastTextSecondary,
        surfaceContainerLow = Color(0xDCF8FAFC),
        surfaceContainer = Color(0xEEFFFFFF),
        surfaceContainerHigh = DayBrightPanelElevated,
        outline = DayBrightBorder
    )
    CockpitLook.SKYLINE -> lightColorScheme(
        primary = Color(0xFFEA580C),
        onPrimary = Color.White,
        primaryContainer = IgnitionOrangeContainerLight,
        onPrimaryContainer = Color(0xFF7C2D12),
        secondary = Color(0xFF059669),
        onSecondary = Color.White,
        secondaryContainer = EmeraldContainerLight,
        onSecondaryContainer = Color(0xFF065F46),
        tertiary = Color(0xFFDC2626),
        onTertiary = Color.White,
        error = CrimsonAlert,
        onError = Color.White,
        background = DayBrightCanvas,
        onBackground = DayContrastTextPrimary,
        surface = DayBrightSurface,
        onSurface = DayContrastTextPrimary,
        surfaceVariant = DayBrightPanel,
        onSurfaceVariant = DayContrastTextSecondary,
        surfaceContainerLow = Color(0xDAF8FAFC),
        surfaceContainer = Color(0xEEFFFFFF),
        surfaceContainerHigh = DayBrightPanelElevated,
        outline = DayBrightBorder
    )
    CockpitLook.CLASSIC -> lightColorScheme(
        primary = Color(0xFFEA580C),
        onPrimary = Color.White,
        primaryContainer = IgnitionOrangeContainerLight,
        onPrimaryContainer = Color(0xFF7C2D12),
        secondary = Color(0xFF059669),
        onSecondary = Color.White,
        secondaryContainer = EmeraldContainerLight,
        onSecondaryContainer = Color(0xFF065F46),
        tertiary = Color(0xFFDC2626),
        onTertiary = Color.White,
        error = CrimsonAlert,
        onError = Color.White,
        background = DayBrightCanvas,
        onBackground = DayContrastTextPrimary,
        surface = DayBrightSurface,
        onSurface = DayContrastTextPrimary,
        surfaceVariant = DayBrightPanel,
        onSurfaceVariant = DayContrastTextSecondary,
        surfaceContainerLow = Color(0xE8F8F9FB),
        surfaceContainer = Color(0xEEFFFFFF),
        surfaceContainerHigh = DayBrightPanelElevated,
        outline = DayBrightBorder
    )
}

@Composable
private fun animColor(target: Color, key: String): Color =
    animateColorAsState(
        targetValue = target,
        animationSpec = tween(durationMillis = 450),
        label = key
    ).value

@Composable
private fun rememberAnimatedColorScheme(target: ColorScheme): ColorScheme = target.copy(
    primary = animColor(target.primary, "primary"),
    onPrimary = animColor(target.onPrimary, "onPrimary"),
    primaryContainer = animColor(target.primaryContainer, "primaryContainer"),
    onPrimaryContainer = animColor(target.onPrimaryContainer, "onPrimaryContainer"),
    secondary = animColor(target.secondary, "secondary"),
    onSecondary = animColor(target.onSecondary, "onSecondary"),
    secondaryContainer = animColor(target.secondaryContainer, "secondaryContainer"),
    onSecondaryContainer = animColor(target.onSecondaryContainer, "onSecondaryContainer"),
    tertiary = animColor(target.tertiary, "tertiary"),
    onTertiary = animColor(target.onTertiary, "onTertiary"),
    background = animColor(target.background, "background"),
    onBackground = animColor(target.onBackground, "onBackground"),
    surface = animColor(target.surface, "surface"),
    onSurface = animColor(target.onSurface, "onSurface"),
    surfaceVariant = animColor(target.surfaceVariant, "surfaceVariant"),
    onSurfaceVariant = animColor(target.onSurfaceVariant, "onSurfaceVariant"),
    surfaceContainerLow = animColor(target.surfaceContainerLow, "surfaceContainerLow"),
    surfaceContainer = animColor(target.surfaceContainer, "surfaceContainer"),
    surfaceContainerHigh = animColor(target.surfaceContainerHigh, "surfaceContainerHigh"),
    outline = animColor(target.outline, "outline")
)

@Composable
fun DrivePulseTheme(
    darkTheme: Boolean = true,
    look: CockpitLook = CockpitLook.SKYLINE,
    content: @Composable () -> Unit
) {
    val targetScheme = if (darkTheme) buildDarkColorScheme(look) else buildLightColorScheme(look)
    val animatedColorScheme = rememberAnimatedColorScheme(targetScheme)
    val lookSpec = buildLookSpec(look)
    val shapes = Shapes(
        small = RoundedCornerShape(10.dp),
        medium = RoundedCornerShape(lookSpec.buttonCornerRadius),
        large = RoundedCornerShape(lookSpec.cardCornerRadius),
        extraLarge = RoundedCornerShape(lookSpec.cardCornerRadius + 4.dp)
    )

    CompositionLocalProvider(LocalCockpitLookSpec provides lookSpec) {
        MaterialTheme(
            colorScheme = animatedColorScheme,
            typography = Typography,
            shapes = shapes,
            content = content
        )
    }
}
