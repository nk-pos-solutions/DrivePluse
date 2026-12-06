package com.example

import android.content.Intent
import androidx.activity.ComponentActivity
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.dp
import com.example.data.model.ActiveRouteInfo
import com.example.data.model.DisplayAutomationStatus
import com.example.data.model.DriverProfile
import com.example.data.model.EnergyCategory
import com.example.data.model.FuelAnalytics
import com.example.data.model.FuelGrade
import com.example.data.model.FuelLog
import com.example.data.model.LiveTelemetry
import com.example.data.model.PowertrainType
import com.example.data.model.TripRecord
import com.example.data.model.UnifiedMediaState
import com.example.data.model.VehicleProfile
import com.example.data.model.WeatherInfo
import com.example.ui.components.fuelLevelProgressColor
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.GarageScreen
import com.example.ui.screens.TripStatisticsScreen
import com.example.ui.screens.isSpeedLimitExceeded
import com.example.ui.theme.AmberFuel
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.DrivePulseTheme
import com.example.ui.theme.EmeraldEco
import com.example.ui.theme.LocalAnimatedVisibilityScope
import com.example.ui.theme.LocalCockpitViewportSpec
import com.example.ui.theme.LocalSharedTransitionScope
import com.example.ui.theme.computeCockpitViewportSpec
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class DashboardAndExportEnhancementsTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private fun sampleProfile() = VehicleProfile(
        vehicleName = "Toyota Aqua",
        powertrainType = PowertrainType.HYBRID.name,
        tankCapacityLiters = 36.0,
        currentFuelLiters = 26.0,
        odometerKm = 51200.0
    )

    private fun sampleAnalytics(tankPct: Float = 0.72f) = FuelAnalytics(
        effectiveLPer100Km = 4.2,
        remainingFuelLiters = 36.0 * tankPct,
        tankPercentage = tankPct,
        estimatedRangeKm = 590.0 * tankPct,
        activeTripFuelBurnLiters = 0.0,
        activeTripFuelCost = 0.0,
        monthlySpend = 6800.0,
        totalLitersLogged = 20.0,
        averageCostPerKm = 14.2,
        economySeries = emptyList(),
        segmentEfficiencyByLogId = emptyMap()
    )

    private fun sampleTrips() = listOf(
        TripRecord(
            id = 1L,
            title = "Colombo Morning Commute",
            distanceKm = 22.4,
            durationSeconds = 2100L,
            avgSpeedKmh = 38.4,
            maxSpeedKmh = 74.0,
            estimatedFuelLiters = 0.94,
            estimatedCost = 320.0
        )
    )

    private fun sampleLogs() = listOf(
        FuelLog(
            id = 1L,
            stationName = "Ceypetco Kollupitiya",
            liters = 20.0,
            pricePerLiter = 340.0,
            totalCost = 6800.0,
            odometerKm = 51200.0,
            fullTank = true,
            fuelGrade = FuelGrade.PETROL_92.name,
            energyCategory = EnergyCategory.FUEL.name
        )
    )

    @Test
    fun fuelLevelProgressColorShiftsGreenToAmberToRedAsFuelDrops() {
        val fullColor = fuelLevelProgressColor(0.85f)
        val midColor = fuelLevelProgressColor(0.35f)
        val lowColor = fuelLevelProgressColor(0.10f)

        assertEquals(EmeraldEco, fullColor)
        assertEquals(AmberFuel, midColor)
        assertEquals(CrimsonAlert, lowColor)
        assertTrue(fullColor.green > fullColor.red)
        assertTrue(lowColor.red > lowColor.green)
    }

    @Test
    @Config(sdk = [36], qualifiers = "w960dp-h600dp-land")
    fun homeScreenFitsCompletelyInLandscapeWithoutVerticalScroll() {
        val viewport = computeCockpitViewportSpec(960.dp, 600.dp)
        composeRule.setContent {
            DrivePulseTheme(darkTheme = true) {
                CompositionLocalProvider(LocalCockpitViewportSpec provides viewport) {
                    DashboardScreen(
                        profile = sampleProfile(),
                        effectiveDarkMode = true,
                        analyticsProvider = { sampleAnalytics(0.24f) },
                        telemetryProvider = { LiveTelemetry(speedKmh = 0f, rpm = 800, gearLabel = "P") },
                        weather = WeatherInfo(cityName = "Colombo", tempC = 29, isLoaded = true),
                        mediaState = UnifiedMediaState(),
                        activeRoute = ActiveRouteInfo(
                            destinationName = "Kandy Lake",
                            destLat = 7.2936,
                            destLon = 80.6413,
                            distanceKm = 115.0,
                            durationMinutes = 148,
                            polyline = emptyList(),
                            steps = emptyList()
                        ),
                        destinations = emptyList(),
                        trips = sampleTrips(),
                        fuelLogs = sampleLogs(),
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

        composeRule.onNodeWithTag("dashboard_fitted_root").assertIsDisplayed()
        composeRule.onNode(hasScrollAction()).assertDoesNotExist()
        composeRule.onNodeWithTag("dashboard_telemetry_tile").assertIsDisplayed()
        composeRule.onNodeWithTag("speedometer_canvas_gauge").assertIsDisplayed()
        composeRule.onNodeWithTag("media_cockpit_card").assertIsDisplayed()
        composeRule.onNodeWithTag("weather_cockpit_card").assertIsDisplayed()
        composeRule.onNodeWithTag("fuel_cockpit_card").assertIsDisplayed()
        composeRule.onNodeWithTag("fuel_liquid_visual_partition", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag("battery_liquid_visual_partition", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag("vehicle_centerpiece_stage").assertIsDisplayed()
        composeRule.onNodeWithTag("dashboard_open_settings_button").assertIsDisplayed()
    }

    @Test
    @Config(sdk = [36], qualifiers = "w412dp-h892dp-port")
    fun homeScreenFitsCompletelyInPortraitWithoutVerticalScroll() {
        val viewport = computeCockpitViewportSpec(412.dp, 892.dp)
        composeRule.setContent {
            DrivePulseTheme(darkTheme = false) {
                CompositionLocalProvider(LocalCockpitViewportSpec provides viewport) {
                    DashboardScreen(
                        profile = sampleProfile(),
                        effectiveDarkMode = false,
                        analyticsProvider = { sampleAnalytics(0.82f) },
                        telemetryProvider = { LiveTelemetry(speedKmh = 0f, rpm = 800, gearLabel = "P") },
                        weather = WeatherInfo(cityName = "Colombo", tempC = 31, isLoaded = true),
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
                        onRefreshWeather = {},
                        onShowMessage = {}
                    )
                }
            }
        }

        composeRule.onNodeWithTag("dashboard_fitted_root").assertIsDisplayed()
        composeRule.onNode(hasScrollAction()).assertDoesNotExist()
        composeRule.onNodeWithTag("speedometer_canvas_gauge").assertIsDisplayed()
        composeRule.onNodeWithTag("media_cockpit_card").assertIsDisplayed()
        composeRule.onNodeWithTag("weather_cockpit_card").assertIsDisplayed()
        composeRule.onNodeWithTag("fuel_cockpit_card").assertIsDisplayed()
        composeRule.onNodeWithTag("fuel_liquid_visual_partition", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag("battery_liquid_visual_partition", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag("vehicle_centerpiece_stage").assertIsDisplayed()
        composeRule.onNodeWithTag("dashboard_open_settings_button").assertIsDisplayed()
    }

    @Test
    @Config(sdk = [36], qualifiers = "w960dp-h600dp-land")
    fun tripSummaryExportTabGeneratesAndSharesPdfViaSystemIntent() {
        val context = composeRule.activity
        val reportsDir = File(context.cacheDir, "reports")
        reportsDir.deleteRecursively()

        var lastMessage: String? = null
        val viewport = computeCockpitViewportSpec(960.dp, 600.dp)
        composeRule.setContent {
            DrivePulseTheme(darkTheme = true) {
                CompositionLocalProvider(LocalCockpitViewportSpec provides viewport) {
                    TripStatisticsScreen(
                        profile = sampleProfile(),
                        trips = sampleTrips(),
                        fuelLogs = sampleLogs(),
                        selectedTripId = 1L,
                        telemetry = LiveTelemetry(),
                        analytics = sampleAnalytics(),
                        effectiveDarkMode = true,
                        onSelectTrip = {},
                        onDeleteTrip = {},
                        onBackToCockpit = {},
                        onOpenFuelTab = {},
                        onShowMessage = { lastMessage = it }
                    )
                }
            }
        }

        composeRule.onNodeWithTag("trip_tab_export").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("trip_export_tab_content").assertIsDisplayed()
        composeRule.onNodeWithTag("export_tab_report_preview").assertIsDisplayed()
        composeRule.onNodeWithTag("export_tab_share_pdf_button").performClick()

        val activityShadow = Shadows.shadowOf(context)
        composeRule.waitUntil(timeoutMillis = 5_000) {
            activityShadow.peekNextStartedActivity() != null || lastMessage != null
        }

        val launchedIntent = activityShadow.nextStartedActivity
        assertNotNull("Expected system share chooser intent, lastMessage=$lastMessage", launchedIntent)
        assertEquals(Intent.ACTION_CHOOSER, launchedIntent!!.action)

        @Suppress("DEPRECATION")
        val targetIntent = launchedIntent.getParcelableExtra<Intent>(Intent.EXTRA_INTENT)
        assertNotNull(targetIntent)
        assertEquals(Intent.ACTION_SEND, targetIntent!!.action)
        assertEquals("application/pdf", targetIntent.type)

        val pdfFile = File(reportsDir, "drivepulse_full_report.pdf")
        assertTrue("Expected generated PDF file to exist", pdfFile.exists() && pdfFile.length() > 100L)
        assertTrue(pdfFile.readText(Charsets.US_ASCII).startsWith("%PDF-"))
    }

    @OptIn(ExperimentalSharedTransitionApi::class)
    @Test
    @Config(sdk = [36], qualifiers = "w960dp-h600dp-land")
    fun sharedElementTransitionNavigatesSmoothlyBetweenDashboardAndSettings() {
        val viewport = computeCockpitViewportSpec(960.dp, 600.dp)
        var showSettings by mutableStateOf(false)

        composeRule.setContent {
            DrivePulseTheme(darkTheme = true) {
                CompositionLocalProvider(LocalCockpitViewportSpec provides viewport) {
                    SharedTransitionLayout {
                        CompositionLocalProvider(LocalSharedTransitionScope provides this) {
                            AnimatedContent(
                                targetState = showSettings,
                                label = "dashboardSettingsSharedTest"
                            ) { isSettings ->
                                CompositionLocalProvider(LocalAnimatedVisibilityScope provides this) {
                                    if (!isSettings) {
                                        DashboardScreen(
                                            profile = sampleProfile(),
                                            effectiveDarkMode = true,
                                            analyticsProvider = { sampleAnalytics() },
                                            telemetryProvider = { LiveTelemetry() },
                                            weather = WeatherInfo(),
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
                                            onOpenSettingsTab = { showSettings = true },
                                            onRefreshWeather = {},
                                            onShowMessage = {}
                                        )
                                    } else {
                                        GarageScreen(
                                            profile = sampleProfile(),
                                            driverProfile = DriverProfile(),
                                            destinations = emptyList(),
                                            automationStatus = DisplayAutomationStatus(),
                                            isBusy = false,
                                            hasMediaSyncAccess = false,
                                            onSelectLook = {},
                                            onSelectWallpaper = {},
                                            onSelectGaugeStyle = {},
                                            onSelectThemeMode = { _, _ -> },
                                            onShowMessage = {},
                                            onSaveDriverProfile = { _, _, _, _, _, _, _, _, _ -> },
                                            onLaunchDefaultRoute = {},
                                            onSaveProfile = { _, _, _, _, _, _, _, _, _, _, _, _, _, _, _, _, _, _, _, _, _, _ -> },
                                            onBackToCockpit = { showSettings = false }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        composeRule.onNodeWithTag("dashboard_fitted_root").assertIsDisplayed()
        composeRule.onNodeWithTag("dashboard_open_settings_button").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("settings_back_to_cockpit_button").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("dashboard_fitted_root").assertIsDisplayed()
    }

    @Test
    fun speedLimitAlertLogicRespectsEnabledFlagAndThreshold() {
        val enabledProfile = sampleProfile().copy(
            speedLimitAlertEnabled = true,
            speedLimitThresholdKmh = 80
        )
        assertFalse(isSpeedLimitExceeded(65f, enabledProfile))
        assertFalse(isSpeedLimitExceeded(80f, enabledProfile))
        assertTrue(isSpeedLimitExceeded(82f, enabledProfile))

        val disabledProfile = enabledProfile.copy(speedLimitAlertEnabled = false)
        assertFalse(isSpeedLimitExceeded(120f, disabledProfile))
    }

    @Test
    @Config(sdk = [36], qualifiers = "w960dp-h600dp-land")
    fun speedLimitAlertTriggersHapticPulseAndBorderHighlightWhenExceeded() {
        val viewport = computeCockpitViewportSpec(960.dp, 600.dp)
        val recordedHaptics = mutableListOf<HapticFeedbackType>()
        val spyHaptic = object : HapticFeedback {
            override fun performHapticFeedback(hapticFeedbackType: HapticFeedbackType) {
                recordedHaptics.add(hapticFeedbackType)
            }
        }
        var currentSpeed by mutableStateOf(60f)

        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            DrivePulseTheme(darkTheme = true) {
                CompositionLocalProvider(
                    LocalCockpitViewportSpec provides viewport,
                    LocalHapticFeedback provides spyHaptic
                ) {
                    DashboardScreen(
                        profile = sampleProfile().copy(
                            speedLimitAlertEnabled = true,
                            speedLimitThresholdKmh = 80
                        ),
                        effectiveDarkMode = true,
                        analyticsProvider = { sampleAnalytics(0.65f) },
                        telemetryProvider = { LiveTelemetry(speedKmh = currentSpeed, rpm = 2200, gearLabel = "D") },
                        weather = WeatherInfo(cityName = "Colombo", tempC = 29, isLoaded = true),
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
                        onRefreshWeather = {},
                        onShowMessage = {}
                    )
                }
            }
        }

        composeRule.mainClock.advanceTimeBy(150)
        composeRule.onNodeWithTag("speed_limit_alert_border").assertDoesNotExist()
        assertEquals(0, recordedHaptics.size)

        composeRule.runOnUiThread { currentSpeed = 96f }
        composeRule.mainClock.advanceTimeBy(200)

        composeRule.onNodeWithTag("speed_limit_alert_border").assertIsDisplayed()
        composeRule.onNodeWithTag("speed_limit_alert_badge").assertIsDisplayed()
        assertTrue("Expected subtle haptic pulse when exceeding threshold", recordedHaptics.isNotEmpty())
    }

    @Test
    @Config(sdk = [36], qualifiers = "w960dp-h600dp-land")
    fun speedLimitSettingsCardUpdatesToggleAndThresholdPreset() {
        val viewport = computeCockpitViewportSpec(960.dp, 600.dp)
        val updates = mutableListOf<Pair<Boolean, Int>>()

        composeRule.setContent {
            DrivePulseTheme(darkTheme = true) {
                CompositionLocalProvider(LocalCockpitViewportSpec provides viewport) {
                    GarageScreen(
                        profile = sampleProfile().copy(
                            speedLimitAlertEnabled = true,
                            speedLimitThresholdKmh = 80
                        ),
                        driverProfile = DriverProfile(),
                        destinations = emptyList(),
                        automationStatus = DisplayAutomationStatus(),
                        isBusy = false,
                        hasMediaSyncAccess = false,
                        onSelectLook = {},
                        onSelectWallpaper = {},
                        onSelectGaugeStyle = {},
                        onSelectThemeMode = { _, _ -> },
                        onShowMessage = {},
                        onSaveDriverProfile = { _, _, _, _, _, _, _, _, _ -> },
                        onLaunchDefaultRoute = {},
                        onSaveProfile = { _, _, _, _, _, _, _, _, _, _, _, _, _, _, _, _, _, _, _, _, _, _ -> },
                        onUpdateSpeedLimitAlert = { enabled, threshold -> updates.add(enabled to threshold) },
                        onBackToCockpit = {}
                    )
                }
            }
        }

        composeRule.onNodeWithTag("speed_limit_settings_card").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("speed_limit_preset_100").performScrollTo().performClick()
        assertEquals(true to 100, updates.last())

        composeRule.onNodeWithTag("speed_limit_alert_switch").performScrollTo().performClick()
        assertEquals(false to 100, updates.last())
    }
}
