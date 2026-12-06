package com.example

import androidx.activity.ComponentActivity
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.example.data.model.CockpitLook
import com.example.data.model.PowertrainType
import com.example.data.model.VehicleProfile
import com.example.ui.audio.STARTUP_SAMPLE_RATE
import com.example.ui.audio.generateStartupPcmSamples
import com.example.ui.screens.IgnitionStage
import com.example.ui.screens.STARTUP_SEQUENCE_DURATION_MS
import com.example.ui.screens.VehicleStartupScreen
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.ObsidianTelemetryGold
import com.example.ui.theme.ObsidianTextGold
import com.example.ui.theme.PremiumObsidianColorScheme
import com.example.ui.theme.PremiumObsidianTheme
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sqrt
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class VehicleStartupTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun premiumObsidianTheme_definesObsidianBackgroundsAndChampagneGoldTextAndTelemetry() {
        assertEquals(ObsidianBlack, PremiumObsidianColorScheme.background)
        assertEquals(ChampagneGold, PremiumObsidianColorScheme.primary)
        assertEquals(ObsidianTextGold, PremiumObsidianColorScheme.onBackground)
        assertEquals(ObsidianTextGold, PremiumObsidianColorScheme.onSurface)
        assertEquals(ObsidianTelemetryGold, PremiumObsidianColorScheme.tertiary)

        var resolvedPrimary: androidx.compose.ui.graphics.Color? = null
        var resolvedTelemetry: androidx.compose.ui.graphics.Color? = null
        var resolvedBackground: androidx.compose.ui.graphics.Color? = null

        composeRule.setContent {
            PremiumObsidianTheme(darkTheme = true, look = CockpitLook.SKYLINE) {
                resolvedPrimary = MaterialTheme.colorScheme.primary
                resolvedTelemetry = MaterialTheme.colorScheme.tertiary
                resolvedBackground = MaterialTheme.colorScheme.background
            }
        }
        composeRule.waitForIdle()

        assertEquals(ChampagneGold, resolvedPrimary)
        assertEquals(ObsidianTelemetryGold, resolvedTelemetry)
        assertEquals(ObsidianBlack, resolvedBackground)
    }

    @Test
    fun startupSoundSynthesizer_producesDistinctNormalizedWaveformsPerPowertrain() {
        val fuel = generateStartupPcmSamples(PowertrainType.FUEL, durationSec = 4.0f, sampleRate = STARTUP_SAMPLE_RATE)
        val hybrid = generateStartupPcmSamples(PowertrainType.HYBRID, durationSec = 4.0f, sampleRate = STARTUP_SAMPLE_RATE)
        val ev = generateStartupPcmSamples(PowertrainType.EV, durationSec = 4.0f, sampleRate = STARTUP_SAMPLE_RATE)

        val expectedSize = (4.0f * STARTUP_SAMPLE_RATE).roundToInt()
        assertEquals(expectedSize, fuel.size)
        assertEquals(expectedSize, hybrid.size)
        assertEquals(expectedSize, ev.size)

        listOf(fuel, hybrid, ev).forEach { samples ->
            val maxAmp = samples.maxOf { abs(it.toInt()) }
            val rms = sqrt(samples.map { it.toDouble() * it.toDouble() }.average())
            assertTrue("Expected audible peak amplitude", maxAmp in 15000..28000)
            assertTrue("Expected meaningful RMS energy", rms > 1200.0)
            assertEquals("Expected clean zero-crossing tail end", 0, samples.last().toInt())
        }

        assertNotEquals(fuel.take(20000), hybrid.take(20000))
        assertNotEquals(hybrid.take(20000), ev.take(20000))
        assertNotEquals(fuel.take(20000), ev.take(20000))
    }

    @Test
    @Config(qualifiers = "w960dp-h540dp-land")
    fun vehicleStartupScreen_showsBrandSplash_thenLeftEntryVehicle_andSkipEntersCockpit() {
        var completed = false
        val profile = VehicleProfile(
            vehicleName = "Honda Vezel",
            powertrainType = PowertrainType.HYBRID.name,
            odometerKm = 42350.0
        )

        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            PremiumObsidianTheme(darkTheme = true, look = profile.resolvedLook) {
                VehicleStartupScreen(
                    profile = profile,
                    darkTheme = true,
                    onStartupComplete = { completed = true }
                )
            }
        }
        composeRule.mainClock.advanceTimeBy(300)
        composeRule.onNodeWithTag("vehicle_startup_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("startup_brand_splash").assertIsDisplayed()
        assertFalse(completed)

        // Advance past 4.5s brand splash + crossfade into left-entry vehicle showcase
        composeRule.mainClock.advanceTimeBy(4800) // total 5100ms
        composeRule.onNodeWithTag("startup_vehicle_showcase").assertIsDisplayed()
        composeRule.onNodeWithTag("startup_vehicle_name").assertTextContains("Honda Vezel")
        assertFalse(completed)

        composeRule.onNodeWithTag("startup_skip_button").performClick()
        composeRule.mainClock.advanceTimeByFrame()
        assertTrue(completed)
    }

    @Test
    @Config(qualifiers = "w412dp-h892dp-port")
    fun vehicleStartupScreen_completes15SecondSplashLeftEntryIgnitionAndDashboardTransition() {
        assertEquals(15_000, STARTUP_SEQUENCE_DURATION_MS)
        var completed = false
        val profile = VehicleProfile(
            vehicleName = "BYD Atto 3",
            powertrainType = PowertrainType.EV.name,
            odometerKm = 18400.0
        )

        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            PremiumObsidianTheme(darkTheme = true, look = profile.resolvedLook) {
                VehicleStartupScreen(
                    profile = profile,
                    darkTheme = true,
                    driverName = "Nipun Kavinda",
                    onStartupComplete = { completed = true }
                )
            }
        }

        // 0..4.5s: ORYNTIQ ONE splash screen
        composeRule.mainClock.advanceTimeBy(400)
        composeRule.onNodeWithTag("startup_brand_splash").assertIsDisplayed()
        assertFalse(completed)

        // 4.5..6.0s: Vehicle placed stationary on the left side with lights OFF
        composeRule.mainClock.advanceTimeBy(4700) // total 5100ms
        composeRule.onNodeWithTag("startup_vehicle_name").assertTextContains("BYD Atto 3")
        composeRule.onNodeWithTag("startup_stage_label").assertTextContains(IgnitionStage.ACCESSORY.label)
        assertFalse(completed)

        // 6.0..10.2s: Engine startup initiates, lights switch ON & telemetry surges
        composeRule.mainClock.advanceTimeBy(2200) // total 7300ms
        composeRule.onNodeWithTag("startup_stage_label").assertTextContains(IgnitionStage.CRANKING.label)
        assertFalse(completed)

        // 10.2..11.6s: Lights ON, Ready state confirmation on left side
        composeRule.mainClock.advanceTimeBy(3500) // total 10800ms
        composeRule.onNodeWithTag("startup_stage_label").assertTextContains(IgnitionStage.READY.label)
        assertFalse(completed)

        // 11.6..15.0s: Vehicle rides right with slide-up left-to-right Brand & Model - Driver Name reveal
        composeRule.mainClock.advanceTimeBy(1800) // total 12600ms
        composeRule.onNodeWithTag("startup_stage_label").assertTextContains(IgnitionStage.DRIVE_OUT.label)
        composeRule.onNodeWithTag("startup_driver_reveal_overlay").assertIsDisplayed()
        composeRule.onNodeWithTag("startup_vehicle_brand_text", useUnmergedTree = true).assertTextContains("BYD")
        composeRule.onNodeWithTag("startup_vehicle_model_text", useUnmergedTree = true).assertTextContains("Atto 3")
        composeRule.onNodeWithTag("startup_driver_reveal_text", useUnmergedTree = true).assertTextContains("Nipun Kavinda")
        assertFalse(completed)

        // Completes cleanly into Home dashboard at 15.0s
        composeRule.mainClock.advanceTimeBy(2800) // total 15400ms
        assertTrue("Expected 15-second startup sequence to complete into Home dashboard", completed)
    }

    @Test
    @Config(qualifiers = "w960dp-h540dp-land")
    fun vehicleStartupScreen_enterCockpitButtonAndSoundToggleWorkInPreviewMode() {
        var completed = false
        val profile = VehicleProfile(
            vehicleName = "Toyota Hilux",
            powertrainType = PowertrainType.FUEL.name,
            odometerKm = 88900.0
        )

        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            PremiumObsidianTheme(darkTheme = true, look = profile.resolvedLook) {
                VehicleStartupScreen(
                    profile = profile,
                    darkTheme = true,
                    autoLaunchEnabled = false,
                    onStartupComplete = { completed = true }
                )
            }
        }
        composeRule.mainClock.advanceTimeBy(5100)

        composeRule.onNodeWithTag("startup_sound_toggle").performClick()
        composeRule.onNodeWithTag("startup_replay_button").performClick()
        composeRule.mainClock.advanceTimeBy(5100)
        assertFalse(completed)

        composeRule.onNodeWithTag("startup_enter_button").performClick()
        composeRule.mainClock.advanceTimeByFrame()
        assertTrue(completed)
    }
}
