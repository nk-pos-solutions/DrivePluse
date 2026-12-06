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
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.model.CockpitLook

enum class CockpitIconStyle {
    SKYLINE_GLASS,
    SPORT_ANGULAR,
    CLASSIC_MINIMAL
}

enum class CockpitBackgroundStyle {
    SKYLINE_ATMOSPHERIC,
    SPORT_PERFORMANCE,
    CLASSIC_GALLERY
}

@Immutable
data class CockpitLookSpec(
    val look: CockpitLook = CockpitLook.SKYLINE,
    val iconStyle: CockpitIconStyle = CockpitIconStyle.SKYLINE_GLASS,
    val backgroundStyle: CockpitBackgroundStyle = CockpitBackgroundStyle.SKYLINE_ATMOSPHERIC,
    val cardCornerRadius: Dp = 20.dp,
    val buttonCornerRadius: Dp = 14.dp,
    val cardBorderWidth: Dp = 1.dp,
    val cardBorderAlpha: Float = 0.42f,
    val homeCardFillAlpha: Float = 0.14f,
    val surfaceGlassAlpha: Float = 0.20f,
    val dividerAlpha: Float = 0.24f,
    val homeCardUseDarkPanelInDay: Boolean = false,
    val forwardLeaningGauge: Boolean = false,
    val showAccentStripe: Boolean = true,
    val useHorizonGlow: Boolean = true,
    val studioMinimalMode: Boolean = false,
    val minimalGlow: Boolean = false,
    val useSportRedAccents: Boolean = false,
    val sportAccentColor: Color = SportCrimson,
    val backdropAccentColor: Color = ChampagneGold,
    val backdropSecondaryColor: Color = HorizonSapphire,
    val headerLetterSpacingSp: Float = 1.2f,
    val displayFontFamily: FontFamily = MichromaFontFamily,
    val uiFontFamily: FontFamily = PlusJakartaSansFontFamily,
    val telemetryFontFamily: FontFamily = JetBrainsMonoFontFamily,
    val iconStrokeMultiplier: Float = 1.0f
)

val LocalCockpitLookSpec = staticCompositionLocalOf { CockpitLookSpec() }

fun resolveLookSpec(look: CockpitLook): CockpitLookSpec = buildLookSpec(look)

private fun buildLookSpec(look: CockpitLook): CockpitLookSpec = when (look) {
    CockpitLook.SKYLINE -> CockpitLookSpec(
        look = CockpitLook.SKYLINE,
        iconStyle = CockpitIconStyle.SKYLINE_GLASS,
        backgroundStyle = CockpitBackgroundStyle.SKYLINE_ATMOSPHERIC,
        cardCornerRadius = 22.dp,
        buttonCornerRadius = 14.dp,
        cardBorderWidth = 1.dp,
        cardBorderAlpha = 0.42f,
        homeCardFillAlpha = 0.18f,
        surfaceGlassAlpha = 0.24f,
        dividerAlpha = 0.26f,
        homeCardUseDarkPanelInDay = false,
        forwardLeaningGauge = false,
        showAccentStripe = true,
        useHorizonGlow = true,
        studioMinimalMode = false,
        minimalGlow = false,
        useSportRedAccents = false,
        sportAccentColor = SportCrimson,
        backdropAccentColor = ChampagneGoldLight,
        backdropSecondaryColor = HorizonSapphire,
        headerLetterSpacingSp = 1.3f,
        displayFontFamily = MichromaFontFamily,
        uiFontFamily = PlusJakartaSansFontFamily,
        telemetryFontFamily = JetBrainsMonoFontFamily,
        iconStrokeMultiplier = 1.0f
    )
    CockpitLook.SPORT -> CockpitLookSpec(
        look = CockpitLook.SPORT,
        iconStyle = CockpitIconStyle.SPORT_ANGULAR,
        backgroundStyle = CockpitBackgroundStyle.SPORT_PERFORMANCE,
        cardCornerRadius = 16.dp,
        buttonCornerRadius = 12.dp,
        cardBorderWidth = 1.25.dp,
        cardBorderAlpha = 0.58f,
        homeCardFillAlpha = 0.62f,
        surfaceGlassAlpha = 0.68f,
        dividerAlpha = 0.34f,
        homeCardUseDarkPanelInDay = true,
        forwardLeaningGauge = true,
        showAccentStripe = true,
        useHorizonGlow = true,
        studioMinimalMode = false,
        minimalGlow = false,
        useSportRedAccents = true,
        sportAccentColor = SportCrimson,
        backdropAccentColor = SportCrimson,
        backdropSecondaryColor = ChampagneGold,
        headerLetterSpacingSp = 1.5f,
        displayFontFamily = OxaniumFontFamily,
        uiFontFamily = SpaceGroteskFontFamily,
        telemetryFontFamily = OxaniumFontFamily,
        iconStrokeMultiplier = 1.18f
    )
    CockpitLook.CLASSIC -> CockpitLookSpec(
        look = CockpitLook.CLASSIC,
        iconStyle = CockpitIconStyle.CLASSIC_MINIMAL,
        backgroundStyle = CockpitBackgroundStyle.CLASSIC_GALLERY,
        cardCornerRadius = 24.dp,
        buttonCornerRadius = 16.dp,
        cardBorderWidth = 0.75.dp,
        cardBorderAlpha = 0.34f,
        homeCardFillAlpha = 0.10f,
        surfaceGlassAlpha = 0.14f,
        dividerAlpha = 0.20f,
        homeCardUseDarkPanelInDay = false,
        forwardLeaningGauge = false,
        showAccentStripe = false,
        useHorizonGlow = false,
        studioMinimalMode = true,
        minimalGlow = true,
        useSportRedAccents = false,
        sportAccentColor = SportCrimson,
        backdropAccentColor = ChampagneGold,
        backdropSecondaryColor = ChampagneGoldMuted,
        headerLetterSpacingSp = 1.8f,
        displayFontFamily = CormorantGaramondFontFamily,
        uiFontFamily = InterFontFamily,
        telemetryFontFamily = InterFontFamily,
        iconStrokeMultiplier = 0.84f
    )
}

val PremiumObsidianColorScheme = darkColorScheme(
    primary = ChampagneGold,
    onPrimary = ObsidianBlack,
    primaryContainer = ChampagneGoldContainer,
    onPrimaryContainer = ChampagneGoldBright,
    secondary = ChampagneGoldLight,
    onSecondary = ObsidianBlack,
    secondaryContainer = GraphitePanel,
    onSecondaryContainer = PlatinumWhite,
    tertiary = ChampagneGoldLight,
    onTertiary = ObsidianBlack,
    error = CrimsonAlert,
    onError = PlatinumWhite,
    background = ObsidianBlack,
    onBackground = ObsidianTextGold,
    surface = ObsidianSurface,
    onSurface = ObsidianTextGold,
    surfaceVariant = GraphitePanel,
    onSurfaceVariant = PlatinumSilver,
    surfaceContainerLowest = ObsidianDeep,
    surfaceContainerLow = Color(0xBD15171A),
    surfaceContainer = Color(0xC7252B32),
    surfaceContainerHigh = Color(0xDC2C333B),
    surfaceContainerHighest = GraphiteElevated,
    outline = ChampagneGoldMuted,
    outlineVariant = GraphiteOutline
)

private fun buildDarkColorScheme(look: CockpitLook) = when (look) {
    // 01. ORYNTIQ SKYLINE Night: Obsidian-black bg, graphite glass panels, champagne-gold highlights, platinum-white text
    CockpitLook.SKYLINE -> PremiumObsidianColorScheme.copy(
        onBackground = PlatinumWhite,
        onSurface = PlatinumWhite
    )

    // 02. ORYNTIQ SPORT Night: Obsidian-black bg, dark graphite panels, gold speedometer details, controlled red performance indicators, bright white typography
    CockpitLook.SPORT -> PremiumObsidianColorScheme.copy(
        primary = ChampagneGoldLight,
        onPrimary = ObsidianDeep,
        primaryContainer = Color(0xFF332815),
        onPrimaryContainer = ChampagneGoldBright,
        secondary = SportCrimson,
        onSecondary = Color.White,
        secondaryContainer = SportCrimsonContainerDark,
        onSecondaryContainer = Color(0xFFFFD6DF),
        tertiary = ChampagneGoldBright,
        background = ObsidianDeep,
        onBackground = Color(0xFFFAFAFA),
        surface = SportDarkPanel,
        onSurface = Color(0xFFFFFFFF),
        surfaceVariant = SportDarkPanelHigh,
        onSurfaceVariant = Color(0xFFD0D5DD),
        surfaceContainerLowest = Color(0xFF0A0C0F),
        surfaceContainerLow = Color(0xE014181E),
        surfaceContainer = Color(0xEB1C2128),
        surfaceContainerHigh = Color(0xF2252C36),
        surfaceContainerHighest = Color(0xFF313946),
        outline = ChampagneGold,
        outlineVariant = Color(0xFF3B4350)
    )

    // 03. ORYNTIQ CLASSIC Night: Predominantly obsidian-black, graphite cards, fine champagne-gold borders, platinum-white typography, minimal glow
    CockpitLook.CLASSIC -> PremiumObsidianColorScheme.copy(
        primary = ChampagneGold,
        onPrimary = ClassicNightBlack,
        primaryContainer = Color(0xFF282115),
        onPrimaryContainer = ChampagneGoldLight,
        secondary = ChampagneGoldMuted,
        onSecondary = PlatinumWhite,
        tertiary = ChampagneGoldLight,
        background = ClassicNightBlack,
        onBackground = PlatinumWhite,
        surface = ObsidianSurface,
        onSurface = PlatinumWhite,
        surfaceVariant = GraphitePanel,
        onSurfaceVariant = PlatinumSilver,
        surfaceContainerLowest = Color(0xFF0B0D0F),
        surfaceContainerLow = Color(0xD4161A1E),
        surfaceContainer = Color(0xDE1E2329),
        surfaceContainerHigh = Color(0xE8252B32),
        surfaceContainerHighest = GraphiteElevated,
        outline = ChampagneGold.copy(alpha = 0.72f),
        outlineVariant = GraphiteOutline
    )
}

private fun buildLightColorScheme(look: CockpitLook) = when (look) {
    // 01. ORYNTIQ SKYLINE Day: Warm platinum-white glass panels, soft graphite text, champagne-gold highlights, transparent glass cards
    CockpitLook.SKYLINE -> lightColorScheme(
        primary = DayBronzeGoldPrimary,
        onPrimary = PlatinumWhite,
        primaryContainer = DayGoldContainer,
        onPrimaryContainer = DayGoldOnContainer,
        secondary = DaySoftGraphiteText,
        onSecondary = PlatinumWhite,
        secondaryContainer = DayStonePanel,
        onSecondaryContainer = DayObsidianTextPrimary,
        tertiary = DayBronzeGoldDark,
        onTertiary = Color.White,
        error = CrimsonAlert,
        onError = Color.White,
        background = DayPlatinumCanvas,
        onBackground = DaySoftGraphiteText,
        surface = DayWarmPlatinumSurface,
        onSurface = DaySoftGraphiteText,
        surfaceVariant = DayStonePanel,
        onSurfaceVariant = DayGraphiteTextSecondary,
        surfaceContainerLowest = Color(0xFFFDFCF9),
        surfaceContainerLow = Color(0xCCFAF9F5),
        surfaceContainer = Color(0xD6F7F5F0),
        surfaceContainerHigh = Color(0xE8EFECE5),
        surfaceContainerHighest = DayStoneElevated,
        outline = DayStoneBorder
    )

    // 02. ORYNTIQ SPORT Day: Platinum-white & light graphite surfaces, bold dark panels, champagne-gold indicators, restrained red accents, high-contrast numbers
    CockpitLook.SPORT -> lightColorScheme(
        primary = ChampagneGold,
        onPrimary = ObsidianBlack,
        primaryContainer = Color(0xFF342A18),
        onPrimaryContainer = ChampagneGoldBright,
        secondary = SportCrimson,
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFFCE7EC),
        onSecondaryContainer = Color(0xFF881337),
        tertiary = Color(0xFFFFFFFF),
        onTertiary = ObsidianBlack,
        error = SportCrimson,
        onError = Color.White,
        background = SportDayCanvas,
        onBackground = DayObsidianTextPrimary,
        surface = SportDarkPanel,
        onSurface = Color(0xFFFFFFFF),
        surfaceVariant = SportDarkPanelHigh,
        onSurfaceVariant = Color(0xFFD0D5DD),
        surfaceContainerLowest = Color(0xFFEFF1F4),
        surfaceContainerLow = Color(0xDF1B2027),
        surfaceContainer = Color(0xEA20262E),
        surfaceContainerHigh = Color(0xF5272F39),
        surfaceContainerHighest = Color(0xFF333C48),
        outline = ChampagneGoldMuted
    )

    // 03. ORYNTIQ CLASSIC Day: Predominantly platinum-white, light graphite borders, champagne-gold icons, minimal shadows, clean spacious layout
    CockpitLook.CLASSIC -> lightColorScheme(
        primary = DayBronzeGoldPrimary,
        onPrimary = PlatinumWhite,
        primaryContainer = DayGoldContainer,
        onPrimaryContainer = DayGoldOnContainer,
        secondary = DayGraphiteTextSecondary,
        onSecondary = PlatinumWhite,
        secondaryContainer = Color(0xFFEDEDEA),
        onSecondaryContainer = DayObsidianTextPrimary,
        tertiary = DayBronzeGoldDark,
        onTertiary = PlatinumWhite,
        error = CrimsonAlert,
        onError = Color.White,
        background = ClassicDayCanvas,
        onBackground = DayObsidianTextPrimary,
        surface = ClassicDaySurface,
        onSurface = DayObsidianTextPrimary,
        surfaceVariant = Color(0xFFECECE7),
        onSurfaceVariant = DayGraphiteTextSecondary,
        surfaceContainerLowest = Color(0xFFFFFFFF),
        surfaceContainerLow = Color(0xE8FBFBF8),
        surfaceContainer = Color(0xF0F6F6F2),
        surfaceContainerHigh = Color(0xF5EDEDEA),
        surfaceContainerHighest = Color(0xFFE2E2DC),
        outline = ClassicDayGraphiteBorder
    )
}

@Composable
private fun animColor(target: Color, key: String): Color =
    animateColorAsState(
        targetValue = target,
        animationSpec = tween(durationMillis = 420),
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
    surfaceContainerHighest = animColor(target.surfaceContainerHighest, "surfaceContainerHighest"),
    outline = animColor(target.outline, "outline")
)

@Composable
fun PremiumObsidianTheme(
    darkTheme: Boolean = true,
    look: CockpitLook = CockpitLook.SKYLINE,
    content: @Composable () -> Unit
) {
    val targetScheme = if (darkTheme) buildDarkColorScheme(look) else buildLightColorScheme(look)
    val animatedColorScheme = rememberAnimatedColorScheme(targetScheme)
    val lookSpec = remember(look) { buildLookSpec(look) }
    val themeTypography = remember(look) { buildCockpitTypography(look) }
    val shapes = Shapes(
        small = RoundedCornerShape(10.dp),
        medium = RoundedCornerShape(lookSpec.buttonCornerRadius),
        large = RoundedCornerShape(lookSpec.cardCornerRadius),
        extraLarge = RoundedCornerShape(lookSpec.cardCornerRadius + 4.dp)
    )

    CompositionLocalProvider(LocalCockpitLookSpec provides lookSpec) {
        MaterialTheme(
            colorScheme = animatedColorScheme,
            typography = themeTypography,
            shapes = shapes,
            content = content
        )
    }
}

@Composable
fun OryntiqOneTheme(
    darkTheme: Boolean = true,
    look: CockpitLook = CockpitLook.SKYLINE,
    content: @Composable () -> Unit
) = PremiumObsidianTheme(darkTheme = darkTheme, look = look, content = content)

@Composable
fun DrivePulseTheme(
    darkTheme: Boolean = true,
    look: CockpitLook = CockpitLook.SKYLINE,
    content: @Composable () -> Unit
) = PremiumObsidianTheme(darkTheme = darkTheme, look = look, content = content)
