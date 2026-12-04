package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class DisplayTier {
    PORTRAIT,
    COMPACT_MINI,     // ~5" - 6" screens (narrow width or < 400dp height)
    MEDIUM_7_INCH,    // ~6.8" - 8" standard car stereo (640..840dp wide)
    EXPANDED_10_INCH, // ~9" - 10"+ HD / tablet displays (>= 840dp wide)
    ULTRAWIDE_BAR     // 10.25" - 12.3"+ ultrawide bar head units (aspectRatio >= 2.15)
}

@Immutable
data class CockpitViewportSpec(
    val tier: DisplayTier = DisplayTier.MEDIUM_7_INCH,
    val availableWidth: Dp = 800.dp,
    val availableHeight: Dp = 480.dp,
    val isLandscapeSplit: Boolean = true,
    val isTightHeight: Boolean = false,
    val isCompactWidth: Boolean = false,
    val horizontalPadding: Dp = 16.dp,
    val panelSpacing: Dp = 12.dp,
    val cardInnerPadding: Dp = 12.dp,
    val heroCardHeight: Dp = 104.dp,
    val speedPaneWeight: Float = 0.33f,
    val gaugeMaxSize: Dp = 210.dp,
    val topBarClockSize: TextUnit = 25.sp,
    val topBarButtonSize: Dp = 38.dp,
    val bottomDockItemHeight: Dp = 48.dp,
    val bottomDockIconSize: Dp = 19.dp,
    val appGridMinTileWidth: Dp = 185.dp,
    val appGridTileHeight: Dp = 82.dp
)

val LocalCockpitViewportSpec = staticCompositionLocalOf { CockpitViewportSpec() }

fun computeCockpitViewportSpec(maxWidth: Dp, maxHeight: Dp): CockpitViewportSpec {
    val safeH = if (maxHeight > 1.dp) maxHeight else 1.dp
    val aspect = maxWidth / safeH
    val isPortrait = maxWidth < 500.dp || maxWidth < maxHeight * 1.05f
    val isTightH = maxHeight < 410.dp
    val isCompactW = maxWidth < 640.dp

    val tier = when {
        isPortrait -> DisplayTier.PORTRAIT
        aspect >= 2.15f -> DisplayTier.ULTRAWIDE_BAR
        maxWidth >= 840.dp && maxHeight >= 450.dp -> DisplayTier.EXPANDED_10_INCH
        maxWidth >= 620.dp && maxHeight >= 380.dp -> DisplayTier.MEDIUM_7_INCH
        else -> DisplayTier.COMPACT_MINI
    }

    val heroHeight = when {
        maxHeight < 340.dp -> 78.dp
        isTightH -> 88.dp
        tier == DisplayTier.EXPANDED_10_INCH -> 118.dp
        tier == DisplayTier.PORTRAIT && maxHeight >= 680.dp -> 108.dp
        tier == DisplayTier.ULTRAWIDE_BAR -> 96.dp
        tier == DisplayTier.MEDIUM_7_INCH -> 104.dp
        else -> 92.dp
    }

    val gaugeMax = when {
        maxHeight < 340.dp -> 124.dp
        isTightH -> 152.dp
        tier == DisplayTier.EXPANDED_10_INCH -> 252.dp
        tier == DisplayTier.ULTRAWIDE_BAR -> 178.dp
        tier == DisplayTier.MEDIUM_7_INCH -> 205.dp
        else -> 165.dp
    }

    return CockpitViewportSpec(
        tier = tier,
        availableWidth = maxWidth,
        availableHeight = maxHeight,
        isLandscapeSplit = !isPortrait,
        isTightHeight = isTightH,
        isCompactWidth = isCompactW,
        horizontalPadding = when (tier) {
            DisplayTier.COMPACT_MINI, DisplayTier.PORTRAIT -> 10.dp
            DisplayTier.MEDIUM_7_INCH -> 14.dp
            DisplayTier.EXPANDED_10_INCH, DisplayTier.ULTRAWIDE_BAR -> 18.dp
        },
        panelSpacing = when (tier) {
            DisplayTier.COMPACT_MINI -> 8.dp
            DisplayTier.PORTRAIT, DisplayTier.MEDIUM_7_INCH -> 12.dp
            DisplayTier.EXPANDED_10_INCH, DisplayTier.ULTRAWIDE_BAR -> 14.dp
        },
        cardInnerPadding = when {
            isTightH || tier == DisplayTier.COMPACT_MINI -> 10.dp
            tier == DisplayTier.EXPANDED_10_INCH -> 15.dp
            else -> 12.dp
        },
        heroCardHeight = heroHeight,
        speedPaneWeight = when (tier) {
            DisplayTier.ULTRAWIDE_BAR -> 0.27f
            DisplayTier.EXPANDED_10_INCH -> 0.30f
            DisplayTier.MEDIUM_7_INCH -> 0.33f
            DisplayTier.COMPACT_MINI -> 0.36f
            DisplayTier.PORTRAIT -> 1f
        },
        gaugeMaxSize = gaugeMax,
        topBarClockSize = when {
            isCompactW -> 20.sp
            tier == DisplayTier.EXPANDED_10_INCH -> 29.sp
            else -> 25.sp
        },
        topBarButtonSize = if (isCompactW || isTightH) 34.dp else 40.dp,
        bottomDockItemHeight = if (isTightH || isCompactW) 44.dp else 50.dp,
        bottomDockIconSize = if (isCompactW) 18.dp else 20.dp,
        appGridMinTileWidth = when (tier) {
            DisplayTier.COMPACT_MINI, DisplayTier.PORTRAIT -> 155.dp
            DisplayTier.MEDIUM_7_INCH -> 185.dp
            DisplayTier.EXPANDED_10_INCH, DisplayTier.ULTRAWIDE_BAR -> 215.dp
        },
        appGridTileHeight = if (isTightH || tier == DisplayTier.COMPACT_MINI) 74.dp else 86.dp
    )
}
