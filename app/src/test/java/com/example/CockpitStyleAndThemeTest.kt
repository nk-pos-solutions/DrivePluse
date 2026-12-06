package com.example

import androidx.activity.ComponentActivity
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.dp
import com.example.data.model.CockpitLook
import com.example.data.model.CockpitStyle
import com.example.data.model.DisplayAutomationStatus
import com.example.data.model.DriverProfile
import com.example.data.model.FuelAnalytics
import com.example.data.model.LiveTelemetry
import com.example.data.model.PowertrainType
import com.example.data.model.UnifiedMediaState
import com.example.data.model.VehicleProfile
import com.example.data.model.WeatherInfo
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.GarageScreen
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.click
import androidx.compose.ui.test.performTouchInput
import com.example.data.model.TimeOfDayPhase
import com.example.ui.components.CockpitThemeGlyph
import com.example.ui.components.LuxuryCockpitBackground
import com.example.ui.components.resolveThemeGlyphVector
import com.example.ui.theme.CockpitBackgroundStyle
import com.example.ui.theme.CockpitIconStyle
import com.example.ui.theme.CormorantGaramondFontFamily
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalAnimatedVisibilityScope
import com.example.ui.theme.LocalCockpitViewportSpec
import com.example.ui.theme.LocalSharedTransitionScope
import com.example.ui.theme.OryntiqOneTheme
import com.example.ui.theme.OxaniumFontFamily
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.buildCockpitTypography
import com.example.ui.theme.computeCockpitViewportSpec
import com.example.ui.theme.resolveLookSpec
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w1024dp-h600dp-land")
class CockpitStyleAndThemeTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private fun sampleProfile(
        style: CockpitStyle = CockpitStyle.CLASSIC,
        look: CockpitLook = CockpitLook.SKYLINE,
        darkMode: Boolean = true
    ) = VehicleProfile(
        vehicleName = "Toyota Aqua",
        powertrainType = PowertrainType.HYBRID.name,
        tankCapacityLiters = 36.0,
        currentFuelLiters = 26.0,
        odometerKm = 51200.0,
        cockpitStyle = style.name,
        cockpitLook = look.name,
        darkMode = darkMode
    )

    private fun sampleAnalytics() = FuelAnalytics(
        effectiveLPer100Km = 4.2,
        remainingFuelLiters = 26.0,
        tankPercentage = 0.72f,
        estimatedRangeKm = 430.0,
        activeTripFuelBurnLiters = 0.0,
        activeTripFuelCost = 0.0,
        monthlySpend = 6800.0,
        totalLitersLogged = 20.0,
        averageCostPerKm = 14.2,
        economySeries = emptyList(),
        segmentEfficiencyByLogId = emptyMap()
    )

    @Test
    fun cockpitStyleAndLookMetadataRoundTripsCleanly() {
        assertEquals(CockpitStyle.CLASSIC, CockpitStyle.fromRaw(null))
        assertEquals(CockpitStyle.DYNAMIC, CockpitStyle.fromRaw("DYNAMIC"))
        assertEquals(CockpitStyle.PREMIUM, CockpitStyle.fromRaw("PREMIUM"))
        assertEquals(CockpitStyle.CALM, CockpitStyle.fromRaw("CALM"))

        assertEquals("ORYNTIQ SKYLINE", CockpitLook.SKYLINE.label)
        assertEquals("ORYNTIQ SPORT", CockpitLook.SPORT.label)
        assertEquals("ORYNTIQ CLASSIC", CockpitLook.CLASSIC.label)

        val skylineType = buildCockpitTypography(CockpitLook.SKYLINE)
        val sportType = buildCockpitTypography(CockpitLook.SPORT)
        val classicType = buildCockpitTypography(CockpitLook.CLASSIC)
        assertEquals(PlusJakartaSansFontFamily, skylineType.headlineLarge.fontFamily)
        assertEquals(JetBrainsMonoFontFamily, skylineType.displayLarge.fontFamily)
        assertEquals(OxaniumFontFamily, sportType.headlineLarge.fontFamily)
        assertEquals(CormorantGaramondFontFamily, classicType.headlineLarge.fontFamily)
        assertNotEquals(skylineType.bodyMedium.fontFamily, classicType.bodyMedium.fontFamily)
    }

    @OptIn(ExperimentalSharedTransitionApi::class)
    private fun setDashboardContent(
        style: CockpitStyle,
        look: CockpitLook = CockpitLook.SKYLINE,
        darkTheme: Boolean = true
    ) {
        composeRule.setContent {
            val viewport = computeCockpitViewportSpec(1024.dp, 600.dp)
            OryntiqOneTheme(darkTheme = darkTheme, look = look) {
                CompositionLocalProvider(LocalCockpitViewportSpec provides viewport) {
                    SharedTransitionLayout {
                        CompositionLocalProvider(LocalSharedTransitionScope provides this) {
                            AnimatedContent(targetState = style, label = "test_style") { target ->
                                CompositionLocalProvider(LocalAnimatedVisibilityScope provides this) {
                                    DashboardScreen(
                                        profile = sampleProfile(style = target, look = look, darkMode = darkTheme),
                                        effectiveDarkMode = darkTheme,
                                        analyticsProvider = { sampleAnalytics() },
                                        telemetryProvider = { LiveTelemetry() },
                                        weather = WeatherInfo(cityName = "Colombo", tempC = 30, conditionLabel = "Clear", isLoaded = true),
                                        mediaState = UnifiedMediaState(),
                                        activeRoute = null,
                                        destinations = emptyList(),
                                        onRequestLocationPermission = {},
                                        onStartTrip = {},
                                        onTogglePauseTrip = {},
                                        onSaveTrip = {},
                                        onDiscardTrip = {},
                                        onMediaPlayPause = {},
                                        onMediaPrev = {},
                                        onMediaNext = {},
                                        onRouteToDestination = {},
                                        onFindFuelInMap = {},
                                        onFindEvInMap = {},
                                        onOpenFuelLogSheet = {},
                                        onOpenFuelTab = {},
                                        onOpenTripsTab = {},
                                        onOpenNavTab = {},
                                        onOpenMediaTab = {},
                                        onOpenSettingsTab = {},
                                        onRefreshWeather = {},
                                        onShowMessage = {}
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    @Test
    fun dynamicStyleRendersThreePartitionsWithSeamlessNavigationAndSearch() {
        setDashboardContent(CockpitStyle.DYNAMIC, CockpitLook.SKYLINE, darkTheme = true)
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("dashboard_style_dynamic").assertIsDisplayed()
        composeRule.onNodeWithTag("dashboard_telemetry_tile").assertIsDisplayed()
        composeRule.onNodeWithTag("dashboard_seamless_nav_card").assertIsDisplayed()
        composeRule.onNodeWithTag("dashboard_nav_directions_banner").assertIsDisplayed()
        composeRule.onNodeWithTag("media_cockpit_card").assertIsDisplayed()
        composeRule.onNodeWithTag("weather_cockpit_card").assertIsDisplayed()
        composeRule.onNodeWithTag("dashboard_vehicle_tile").assertIsDisplayed()

        composeRule.onNodeWithTag("dashboard_nav_search_button").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("home_nav_search_dialog").assertIsDisplayed()
        composeRule.onNodeWithTag("home_nav_search_input").assertIsDisplayed()
    }

    @Test
    fun premiumStyleRendersWeatherMusicLeftBorderlessTelemetryCenterAndVehicleRight() {
        setDashboardContent(CockpitStyle.PREMIUM, CockpitLook.SPORT, darkTheme = false)
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("dashboard_style_premium").assertIsDisplayed()
        composeRule.onNodeWithTag("weather_cockpit_card").assertIsDisplayed()
        composeRule.onNodeWithTag("media_cockpit_card").assertIsDisplayed()
        composeRule.onNodeWithTag("dashboard_telemetry_tile").assertIsDisplayed()
        composeRule.onNodeWithTag("dashboard_vehicle_tile").assertIsDisplayed()
    }

    @Test
    fun calmStyleRendersMusicLeftSeamlessNavCenterAndWeatherRight() {
        setDashboardContent(CockpitStyle.CALM, CockpitLook.CLASSIC, darkTheme = true)
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("dashboard_style_calm").assertIsDisplayed()
        composeRule.onNodeWithTag("media_cockpit_card").assertIsDisplayed()
        composeRule.onNodeWithTag("dashboard_seamless_nav_card").assertIsDisplayed()
        composeRule.onNodeWithTag("dashboard_nav_search_button").assertIsDisplayed()
        composeRule.onNodeWithTag("weather_cockpit_card").assertIsDisplayed()
    }

    @Test
    fun classicStyleRendersDefaultLayout() {
        setDashboardContent(CockpitStyle.CLASSIC, CockpitLook.CLASSIC, darkTheme = false)
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("dashboard_style_classic").assertIsDisplayed()
        composeRule.onNodeWithTag("dashboard_telemetry_tile").assertIsDisplayed()
        composeRule.onNodeWithTag("media_cockpit_card").assertIsDisplayed()
        composeRule.onNodeWithTag("weather_cockpit_card").assertIsDisplayed()
        composeRule.onNodeWithTag("dashboard_vehicle_tile").assertIsDisplayed()
    }

    @OptIn(ExperimentalSharedTransitionApi::class)
    @Test
    fun garageScreenShowsCockpitStyleAndThemeAndUpdatesSelections() {
        val selectedStyles = mutableListOf<CockpitStyle>()
        val selectedLooks = mutableListOf<CockpitLook>()

        composeRule.setContent {
            val viewport = computeCockpitViewportSpec(1024.dp, 600.dp)
            OryntiqOneTheme(darkTheme = true, look = CockpitLook.SKYLINE) {
                CompositionLocalProvider(LocalCockpitViewportSpec provides viewport) {
                    SharedTransitionLayout {
                        CompositionLocalProvider(LocalSharedTransitionScope provides this) {
                            AnimatedContent(targetState = true, label = "test_garage") { _ ->
                                CompositionLocalProvider(LocalAnimatedVisibilityScope provides this) {
                                    GarageScreen(
                                        profile = sampleProfile(),
                                        driverProfile = DriverProfile(),
                                        destinations = emptyList(),
                                        automationStatus = DisplayAutomationStatus(),
                                        isBusy = false,
                                        hasMediaSyncAccess = false,
                                        onSelectLook = { selectedLooks.add(it) },
                                        onSelectWallpaper = {},
                                        onSelectGaugeStyle = {},
                                        onSelectThemeMode = { _, _ -> },
                                        onShowMessage = {},
                                        onSaveDriverProfile = { _, _, _, _, _, _, _, _, _ -> },
                                        onLaunchDefaultRoute = {},
                                        onSelectStyle = { selectedStyles.add(it) },
                                        onSaveProfile = { _, _, _, _, _, _, _, _, _, _, _, _, _, _, _, _, _, _, _, _, _, _ -> }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        composeRule.onNodeWithTag("garage_settings_list").performScrollToNode(hasText("Cockpit Style & Theme"))
        composeRule.onNodeWithText("Cockpit Style & Theme").assertIsDisplayed()

        CockpitStyle.entries.forEach { style ->
            val tag = "cockpit_style_option_${style.name.lowercase()}"
            composeRule.onNodeWithTag("garage_settings_list").performScrollToNode(hasTestTag(tag))
            composeRule.onNodeWithTag(tag)
                .assertIsDisplayed()
                .performClick()
        }
        assertEquals(CockpitStyle.entries, selectedStyles)

        CockpitLook.entries.forEach { look ->
            val tag = "cockpit_look_option_${look.name.lowercase()}"
            composeRule.onNodeWithTag("garage_settings_list").performScrollToNode(hasTestTag(tag))
            composeRule.onNodeWithTag(tag)
                .assertIsDisplayed()
                .performClick()
        }
        assertEquals(CockpitLook.entries, selectedLooks)
    }

    @Test
    fun themeEngineProvidesDistinctIconSetsAndBackgroundStylesPerLook() {
        val skylineSpec = resolveLookSpec(CockpitLook.SKYLINE)
        val sportSpec = resolveLookSpec(CockpitLook.SPORT)
        val classicSpec = resolveLookSpec(CockpitLook.CLASSIC)

        assertEquals(CockpitIconStyle.SKYLINE_GLASS, skylineSpec.iconStyle)
        assertEquals(CockpitIconStyle.SPORT_ANGULAR, sportSpec.iconStyle)
        assertEquals(CockpitIconStyle.CLASSIC_MINIMAL, classicSpec.iconStyle)

        assertEquals(CockpitBackgroundStyle.SKYLINE_ATMOSPHERIC, skylineSpec.backgroundStyle)
        assertEquals(CockpitBackgroundStyle.SPORT_PERFORMANCE, sportSpec.backgroundStyle)
        assertEquals(CockpitBackgroundStyle.CLASSIC_GALLERY, classicSpec.backgroundStyle)

        CockpitThemeGlyph.entries.forEach { glyph ->
            val skylineIcon = resolveThemeGlyphVector(glyph, CockpitIconStyle.SKYLINE_GLASS)
            val sportIcon = resolveThemeGlyphVector(glyph, CockpitIconStyle.SPORT_ANGULAR)
            val classicIcon = resolveThemeGlyphVector(glyph, CockpitIconStyle.CLASSIC_MINIMAL)
            assertNotEquals("Skyline and Sport icons should differ for $glyph", skylineIcon, sportIcon)
            assertNotEquals("Skyline and Classic icons should differ for $glyph", skylineIcon, classicIcon)
            assertNotEquals("Sport and Classic icons should differ for $glyph", sportIcon, classicIcon)
        }
    }

    @Test
    fun luxuryCockpitBackgroundRendersAcrossAllLooksInDayAndNightModes() {
        val lookState = mutableStateOf(CockpitLook.SKYLINE)
        val darkState = mutableStateOf(false)

        composeRule.setContent {
            val viewport = computeCockpitViewportSpec(1024.dp, 600.dp)
            OryntiqOneTheme(darkTheme = darkState.value, look = lookState.value) {
                CompositionLocalProvider(LocalCockpitViewportSpec provides viewport) {
                    LuxuryCockpitBackground(
                        look = lookState.value,
                        darkTheme = darkState.value,
                        timePhase = if (darkState.value) TimeOfDayPhase.NIGHT else TimeOfDayPhase.MORNING,
                        wallpaperRes = null
                    )
                }
            }
        }

        CockpitLook.entries.forEach { look ->
            listOf(false, true).forEach { isDark ->
                composeRule.runOnIdle {
                    lookState.value = look
                    darkState.value = isDark
                }
                composeRule.waitForIdle()
                composeRule.onNodeWithTag("luxury_cockpit_background").assertIsDisplayed()
            }
        }
    }

    @OptIn(ExperimentalSharedTransitionApi::class)
    @Test
    fun dynamicStyleFrameworkReconstructsHomeScreenLiveWhenStyleChanges() {
        val styleState = mutableStateOf(CockpitStyle.CLASSIC)

        composeRule.setContent {
            val viewport = computeCockpitViewportSpec(1024.dp, 600.dp)
            OryntiqOneTheme(darkTheme = true, look = CockpitLook.SKYLINE) {
                CompositionLocalProvider(LocalCockpitViewportSpec provides viewport) {
                    SharedTransitionLayout {
                        CompositionLocalProvider(LocalSharedTransitionScope provides this) {
                            AnimatedContent(targetState = styleState.value, label = "live_style_switch") { target ->
                                CompositionLocalProvider(LocalAnimatedVisibilityScope provides this) {
                                    DashboardScreen(
                                        profile = sampleProfile(style = target, look = CockpitLook.SKYLINE, darkMode = true),
                                        effectiveDarkMode = true,
                                        analyticsProvider = { sampleAnalytics() },
                                        telemetryProvider = { LiveTelemetry() },
                                        weather = WeatherInfo(cityName = "Colombo", tempC = 30, conditionLabel = "Clear", isLoaded = true),
                                        mediaState = UnifiedMediaState(),
                                        activeRoute = null,
                                        destinations = emptyList(),
                                        onRequestLocationPermission = {},
                                        onStartTrip = {},
                                        onTogglePauseTrip = {},
                                        onSaveTrip = {},
                                        onDiscardTrip = {},
                                        onMediaPlayPause = {},
                                        onMediaPrev = {},
                                        onMediaNext = {},
                                        onRouteToDestination = {},
                                        onFindFuelInMap = {},
                                        onFindEvInMap = {},
                                        onOpenFuelLogSheet = {},
                                        onOpenFuelTab = {},
                                        onOpenTripsTab = {},
                                        onOpenNavTab = {},
                                        onOpenMediaTab = {},
                                        onOpenSettingsTab = {},
                                        onRefreshWeather = {},
                                        onShowMessage = {}
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("dashboard_style_classic").assertIsDisplayed()

        composeRule.runOnIdle { styleState.value = CockpitStyle.DYNAMIC }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("dashboard_style_dynamic").assertIsDisplayed()
        composeRule.onNodeWithTag("dashboard_seamless_nav_card").assertIsDisplayed()

        composeRule.runOnIdle { styleState.value = CockpitStyle.PREMIUM }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("dashboard_style_premium").assertIsDisplayed()
        composeRule.onNodeWithTag("dashboard_telemetry_tile").assertIsDisplayed()

        composeRule.runOnIdle { styleState.value = CockpitStyle.CALM }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("dashboard_style_calm").assertIsDisplayed()
        composeRule.onNodeWithTag("dashboard_seamless_nav_card").assertIsDisplayed()
    }

    @OptIn(ExperimentalSharedTransitionApi::class)
    @Test
    fun classicStyleMusicControlRendersRefinedInnerFeaturesAndSupportsSeek() {
        var seekTargetMs = -1L
        var playPauseTaps = 0

        composeRule.setContent {
            val viewport = computeCockpitViewportSpec(1024.dp, 600.dp)
            OryntiqOneTheme(darkTheme = true, look = CockpitLook.CLASSIC) {
                CompositionLocalProvider(LocalCockpitViewportSpec provides viewport) {
                    SharedTransitionLayout {
                        CompositionLocalProvider(LocalSharedTransitionScope provides this) {
                            AnimatedContent(targetState = CockpitStyle.CLASSIC, label = "classic_music_test") { target ->
                                CompositionLocalProvider(LocalAnimatedVisibilityScope provides this) {
                                    DashboardScreen(
                                        profile = sampleProfile(style = target, look = CockpitLook.CLASSIC, darkMode = true),
                                        effectiveDarkMode = true,
                                        analyticsProvider = { sampleAnalytics() },
                                        telemetryProvider = { LiveTelemetry() },
                                        weather = WeatherInfo(cityName = "Colombo", tempC = 29, conditionLabel = "Clear", isLoaded = true),
                                        mediaState = UnifiedMediaState(
                                            title = "Midnight Skyline",
                                            artist = "Oryntiq Sound",
                                            album = "Grand Tour",
                                            sourceAppLabel = "Spotify",
                                            isPlaying = true,
                                            positionMs = 65_000L,
                                            durationMs = 200_000L,
                                            isInAppRadio = false
                                        ),
                                        activeRoute = null,
                                        destinations = emptyList(),
                                        onRequestLocationPermission = {},
                                        onStartTrip = {},
                                        onTogglePauseTrip = {},
                                        onSaveTrip = {},
                                        onDiscardTrip = {},
                                        onMediaPlayPause = { playPauseTaps++ },
                                        onMediaPrev = {},
                                        onMediaNext = {},
                                        onMediaSeekTo = { seekTargetMs = it },
                                        onRouteToDestination = {},
                                        onFindFuelInMap = {},
                                        onFindEvInMap = {},
                                        onOpenFuelLogSheet = {},
                                        onOpenFuelTab = {},
                                        onOpenTripsTab = {},
                                        onOpenNavTab = {},
                                        onOpenMediaTab = {},
                                        onOpenSettingsTab = {},
                                        onRefreshWeather = {},
                                        onShowMessage = {}
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("music_classic_header").assertIsDisplayed()
        composeRule.onNodeWithText("SPOTIFY").assertIsDisplayed()
        composeRule.onNodeWithTag("music_classic_time_badge").assertIsDisplayed()
        composeRule.onNodeWithText("1:05 / 3:20").assertIsDisplayed()
        composeRule.onNodeWithText("Midnight Skyline").assertIsDisplayed()
        composeRule.onNodeWithText("Oryntiq Sound · Grand Tour").assertIsDisplayed()
        composeRule.onNodeWithTag("music_prev_button").assertIsDisplayed()
        composeRule.onNodeWithTag("music_play_pause_button").assertIsDisplayed().performClick()
        assertEquals(1, playPauseTaps)
        composeRule.onNodeWithTag("music_next_button").assertIsDisplayed()
        composeRule.onNodeWithTag("music_classic_progress_track").assertIsDisplayed().performTouchInput {
            click(center)
        }
        assertTrue("Expected seek target around 100s, got $seekTargetMs", seekTargetMs in 80_000L..120_000L)
    }
}
