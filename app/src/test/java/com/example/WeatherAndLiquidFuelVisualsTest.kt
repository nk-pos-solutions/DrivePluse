package com.example

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import com.example.data.model.FuelAnalytics
import com.example.data.model.LiveTelemetry
import com.example.data.model.PowertrainType
import com.example.data.model.UnifiedMediaState
import com.example.data.model.VehicleProfile
import com.example.data.model.WeatherInfo
import com.example.ui.components.LiveWeatherVisualKind
import com.example.ui.components.SquareEnergyGaugeCard
import com.example.ui.components.resolveWeatherVisualKind
import com.example.ui.screens.DashboardScreen
import com.example.ui.theme.DrivePulseTheme
import com.example.ui.theme.LocalCockpitViewportSpec
import com.example.ui.theme.computeCockpitViewportSpec
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class WeatherAndLiquidFuelVisualsTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun resolveWeatherVisualKindCoversAllWeatherSituations() {
        assertEquals(LiveWeatherVisualKind.CLEAR_DAY, resolveWeatherVisualKind(0, isNight = false))
        assertEquals(LiveWeatherVisualKind.CLEAR_NIGHT, resolveWeatherVisualKind(0, isNight = true))
        assertEquals(LiveWeatherVisualKind.PARTLY_CLOUDY, resolveWeatherVisualKind(2, isNight = false))
        assertEquals(LiveWeatherVisualKind.OVERCAST, resolveWeatherVisualKind(3, isNight = false))
        assertEquals(LiveWeatherVisualKind.FOG, resolveWeatherVisualKind(45, isNight = false))
        assertEquals(LiveWeatherVisualKind.RAIN, resolveWeatherVisualKind(63, isNight = false))
        assertEquals(LiveWeatherVisualKind.RAIN, resolveWeatherVisualKind(81, isNight = true))
        assertEquals(LiveWeatherVisualKind.SNOW, resolveWeatherVisualKind(73, isNight = false))
        assertEquals(LiveWeatherVisualKind.THUNDERSTORM, resolveWeatherVisualKind(95, isNight = true))
    }

    @Test
    @Config(sdk = [36], qualifiers = "w960dp-h540dp-land")
    fun dashboardRendersLiveWeatherVisualsAndDetailsPlusLiquidFuelVisualInLandscape() {
        val viewport = computeCockpitViewportSpec(960.dp, 540.dp)
        val profile = VehicleProfile(
            vehicleName = "Honda Civic RS",
            powertrainType = PowertrainType.FUEL.name,
            tankCapacityLiters = 47.0,
            currentFuelLiters = 31.0,
            odometerKm = 34200.0
        )
        val analytics = FuelAnalytics(
            effectiveLPer100Km = 6.8,
            remainingFuelLiters = 31.0,
            tankPercentage = 0.66f,
            estimatedRangeKm = 455.0,
            activeTripFuelBurnLiters = 0.0,
            activeTripFuelCost = 0.0,
            monthlySpend = 12000.0,
            totalLitersLogged = 40.0,
            averageCostPerKm = 18.0,
            economySeries = emptyList(),
            segmentEfficiencyByLogId = emptyMap()
        )
        val stormWeather = WeatherInfo(
            cityName = "Kollupitiya",
            regionLabel = "Colombo, Western Province",
            tempC = 27,
            feelsLikeC = 31,
            maxTempC = 30,
            minTempC = 24,
            humidityPercent = 86,
            windSpeedKmh = 28,
            precipitationProbPercent = 75,
            weatherCode = 95,
            conditionLabel = "Thunderstorms",
            isUsingGps = true,
            isLoaded = true
        )

        composeRule.setContent {
            DrivePulseTheme(darkTheme = true) {
                CompositionLocalProvider(LocalCockpitViewportSpec provides viewport) {
                    DashboardScreen(
                        profile = profile,
                        effectiveDarkMode = true,
                        analyticsProvider = { analytics },
                        telemetryProvider = { LiveTelemetry(speedKmh = 0f, rpm = 800, gearLabel = "P") },
                        weather = stormWeather,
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

        composeRule.onNode(hasScrollAction()).assertDoesNotExist()
        composeRule.onNodeWithTag("weather_cockpit_card").assertIsDisplayed()
        composeRule.onNodeWithTag("weather_live_visual_canvas", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag("weather_details_strip", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithText("27°C", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithText("86%", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithText("28 km/h", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithText("Rain 75%", useUnmergedTree = true).assertIsDisplayed()

        composeRule.onNodeWithTag("fuel_cockpit_card").assertIsDisplayed()
        composeRule.onNodeWithTag("fuel_liquid_visual", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag("fuel_status_progress_bar", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithText("66%", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithText("31.0 L / 47 L · 455 km range", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithText("6.8 L/100km", useUnmergedTree = true).assertIsDisplayed()

        composeRule.onNodeWithTag("weather_cockpit_card").performClick()
        composeRule.onNodeWithText("HUMIDITY").assertIsDisplayed()
        composeRule.onNodeWithText("WIND").assertIsDisplayed()
    }

    @Test
    @Config(sdk = [36], qualifiers = "w412dp-h892dp-port")
    fun compactPortraitWeatherCardShowsLiveVisualAndDetailsCleanly() {
        val viewport = computeCockpitViewportSpec(412.dp, 892.dp)
        val rainWeather = WeatherInfo(
            cityName = "Galle",
            tempC = 26,
            feelsLikeC = 29,
            maxTempC = 29,
            minTempC = 24,
            humidityPercent = 82,
            windSpeedKmh = 19,
            precipitationProbPercent = 60,
            weatherCode = 63,
            conditionLabel = "Moderate rain",
            isUsingGps = true,
            isLoaded = true
        )

        composeRule.setContent {
            DrivePulseTheme(darkTheme = false) {
                CompositionLocalProvider(LocalCockpitViewportSpec provides viewport) {
                    DashboardScreen(
                        profile = VehicleProfile(vehicleName = "Toyota Yaris", tankCapacityLiters = 40.0),
                        effectiveDarkMode = false,
                        analyticsProvider = {
                            FuelAnalytics(
                                effectiveLPer100Km = 5.4,
                                remainingFuelLiters = 5.0,
                                tankPercentage = 0.12f,
                                estimatedRangeKm = 92.0,
                                activeTripFuelBurnLiters = 0.0,
                                activeTripFuelCost = 0.0,
                                monthlySpend = 0.0,
                                totalLitersLogged = 10.0,
                                averageCostPerKm = 12.0,
                                economySeries = emptyList(),
                                segmentEfficiencyByLogId = emptyMap()
                            )
                        },
                        telemetryProvider = { LiveTelemetry(speedKmh = 0f, rpm = 800, gearLabel = "P") },
                        weather = rainWeather,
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

        composeRule.onNode(hasScrollAction()).assertDoesNotExist()
        composeRule.onNodeWithTag("weather_live_visual_canvas", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag("weather_details_strip", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithText("82%", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithText("19 km/h", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag("fuel_liquid_visual", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithText("12%", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithText("5.0 L / 40 L · 92 km range", useUnmergedTree = true).assertIsDisplayed()
    }

    @Test
    fun hybridSquareEnergyCardRendersLiquidFuelVesselEvBarAndAllDetails() {
        val profile = VehicleProfile(
            vehicleName = "Toyota Aqua",
            powertrainType = PowertrainType.HYBRID.name,
            tankCapacityLiters = 36.0,
            batteryCapacityKwh = 1.6,
            currentFuelLiters = 26.0,
            currentBatteryKwh = 1.15
        )
        val analytics = FuelAnalytics(
            effectiveLPer100Km = 4.1,
            remainingFuelLiters = 26.0,
            tankPercentage = 0.72f,
            remainingBatteryKwh = 1.15,
            batteryPercentage = 0.72f,
            estimatedRangeKm = 520.0,
            activeTripFuelBurnLiters = 0.0,
            activeTripFuelCost = 0.0,
            monthlySpend = 5000.0,
            totalLitersLogged = 26.0,
            averageCostPerKm = 10.0,
            economySeries = emptyList(),
            segmentEfficiencyByLogId = emptyMap()
        )

        composeRule.setContent {
            DrivePulseTheme(darkTheme = true) {
                SquareEnergyGaugeCard(
                    profile = profile,
                    analytics = analytics,
                    compact = true,
                    onLogFillUp = {},
                    onCardClick = {},
                    onOpenQrReport = {},
                    modifier = Modifier
                        .width(220.dp)
                        .height(94.dp)
                )
            }
        }

        composeRule.onNodeWithTag("fuel_cockpit_card").assertIsDisplayed()
        composeRule.onNodeWithTag("fuel_gauge_canvas", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag("fuel_liquid_visual", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag("fuel_status_progress_bar", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag("ev_status_progress_bar", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithText("72%", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithText("E", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithText("1/2", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithText("F", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithText("4.1 L/100km", useUnmergedTree = true).assertIsDisplayed()
    }
}
