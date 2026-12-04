package com.example

import androidx.compose.ui.unit.dp
import com.example.ui.theme.DisplayTier
import com.example.ui.theme.computeCockpitViewportSpec
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AdaptiveLayoutTest {

    @Test
    fun compactFiveInchDisplayUsesCompactMiniSpec() {
        val spec = computeCockpitViewportSpec(maxWidth = 533.dp, maxHeight = 300.dp)

        assertEquals(DisplayTier.COMPACT_MINI, spec.tier)
        assertTrue(spec.isLandscapeSplit)
        assertTrue(spec.isTightHeight)
        assertTrue(spec.isCompactWidth)
        assertEquals(124.dp, spec.gaugeMaxSize)
        assertEquals(10.dp, spec.horizontalPadding)
        assertEquals(155.dp, spec.appGridMinTileWidth)
    }

    @Test
    fun standardSevenInchDisplayUsesMediumSpec() {
        val spec = computeCockpitViewportSpec(maxWidth = 760.dp, maxHeight = 440.dp)

        assertEquals(DisplayTier.MEDIUM_7_INCH, spec.tier)
        assertTrue(spec.isLandscapeSplit)
        assertFalse(spec.isTightHeight)
        assertFalse(spec.isCompactWidth)
        assertEquals(205.dp, spec.gaugeMaxSize)
        assertEquals(0.33f, spec.speedPaneWeight, 0.001f)
    }

    @Test
    fun expandedTenPlusInchDisplayUsesExpandedSpec() {
        val spec = computeCockpitViewportSpec(maxWidth = 1000.dp, maxHeight = 600.dp)

        assertEquals(DisplayTier.EXPANDED_10_INCH, spec.tier)
        assertTrue(spec.isLandscapeSplit)
        assertFalse(spec.isTightHeight)
        assertEquals(252.dp, spec.gaugeMaxSize)
        assertEquals(215.dp, spec.appGridMinTileWidth)
        assertEquals(0.30f, spec.speedPaneWeight, 0.001f)
    }

    @Test
    fun ultrawideDashBarUsesUltrawideSpec() {
        val spec = computeCockpitViewportSpec(maxWidth = 1080.dp, maxHeight = 360.dp)

        assertEquals(DisplayTier.ULTRAWIDE_BAR, spec.tier)
        assertTrue(spec.isLandscapeSplit)
        assertTrue(spec.isTightHeight)
        assertEquals(0.27f, spec.speedPaneWeight, 0.001f)
    }

    @Test
    fun portraitScreenUsesStackedPortraitSpec() {
        val spec = computeCockpitViewportSpec(maxWidth = 380.dp, maxHeight = 720.dp)

        assertEquals(DisplayTier.PORTRAIT, spec.tier)
        assertFalse(spec.isLandscapeSplit)
        assertTrue(spec.isCompactWidth)
    }
}
