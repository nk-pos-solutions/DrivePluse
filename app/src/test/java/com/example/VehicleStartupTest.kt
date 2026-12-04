package com.example

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import com.example.data.model.PowertrainType
import com.example.data.model.VehicleProfile
import com.example.ui.audio.STARTUP_SAMPLE_RATE
import com.example.ui.audio.generateStartupPcmSamples
import com.example.ui.screens.IgnitionStage
import com.example.ui.screens.VehicleStartupScreen
import com.example.ui.theme.DrivePulseTheme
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
    fun startupSoundSynthesizer_producesDistinctNormalizedWaveformsPerPowertrain() {
        val fuel = generateStartupPcmSamples(PowertrainType.FUEL, durationSec = 2.85f, sampleRate = STARTUP_SAMPLE_RATE)
        val hybrid = generateStartupPcmSamples(PowertrainType.HYBRID, durationSec = 2.85f, sampleRate = STARTUP_SAMPLE_RATE)
        val ev = generateStartupPcmSamples(PowertrainType.EV, durationSec = 2.85f, sampleRate = STARTUP_SAMPLE_RATE)

        val expectedSize = (2.85f * STARTUP_SAMPLE_RATE).roundToInt()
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

        // Different powertrains must generate distinct audio profiles
        assertNotEquals(fuel.take(20000), hybrid.take(20000))
        assertNotEquals(hybrid.take(20000), ev.take(20000))
        assertNotEquals(fuel.take(20000), ev.take(20000))
    }

    @Test
    @Config(qualifiers = "w960dp-h540dp-land")
    fun vehicleStartupScreen_landscapeShowsRealVehicleModel_andSkipEntersCockpit() {
        var completed = false
        val profile = VehicleProfile(
            vehicleName = "Honda Vezel",
            powertrainType = PowertrainType.HYBRID.name,
            odometerKm = 42350.0
        )

        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            DrivePulseTheme(darkTheme = true, look = profile.resolvedLook) {
                VehicleStartupScreen(
                    profile = profile,
                    darkTheme = true,
                    onStartupComplete = { completed = true }
                )
            }
        }
        composeRule.mainClock.advanceTimeBy(120)

        composeRule.onNodeWithTag("vehicle_startup_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("startup_vehicle_showcase").assertIsDisplayed()
        composeRule.onNodeWithTag("startup_vehicle_name").assertTextContains("Honda Vezel")
        assertFalse(completed)

        composeRule.onNodeWithTag("startup_skip_button").performClick()
        composeRule.mainClock.advanceTimeByFrame()
        assertTrue(completed)
    }

    @Test
    @Config(qualifiers = "w412dp-h892dp-port")
    fun vehicleStartupScreen_portraitProgressesToReady_andAutoLaunchesHome() {
        var completed = false
        val profile = VehicleProfile(
            vehicleName = "BYD Atto 3",
            powertrainType = PowertrainType.EV.name,
            odometerKm = 18400.0
        )

        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            DrivePulseTheme(darkTheme = false, look = profile.resolvedLook) {
                VehicleStartupScreen(
                    profile = profile,
                    darkTheme = false,
                    onStartupComplete = { completed = true }
                )
            }
        }

        // Accessory check start
        composeRule.mainClock.advanceTimeBy(200)
        composeRule.onNodeWithTag("startup_vehicle_name").assertTextContains("BYD Atto 3")
        composeRule.onNodeWithTag("startup_stage_label").assertTextContains(IgnitionStage.ACCESSORY.label)

        // Ignition / HV prime (at 2.5s total)
        composeRule.mainClock.advanceTimeBy(2300)
        composeRule.onNodeWithTag("startup_stage_label").assertTextContains(IgnitionStage.CRANKING.label)

        // System READY showcase hold must still be visible past 9.0s (< 10s threshold)
        composeRule.mainClock.advanceTimeBy(6500)
        composeRule.onNodeWithTag("startup_stage_label").assertTextContains(IgnitionStage.READY.label)
        assertFalse("Startup screen should remain visible for at least 10 seconds", completed)

        // Advance past 10.5s to confirm auto-launch to Home cockpit
        composeRule.mainClock.advanceTimeBy(2000)
        assertTrue("Expected startup screen to auto-complete after 10+ second showcase", completed)
    }

    @Test
    @Config(qualifiers = "w960dp-h540dp-land")
    fun vehicleStartupScreen_enterCockpitButtonAndSoundToggleWork() {
        var completed = false
        val profile = VehicleProfile(
            vehicleName = "Toyota Hilux",
            powertrainType = PowertrainType.FUEL.name,
            odometerKm = 88900.0
        )

        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            DrivePulseTheme(darkTheme = true, look = profile.resolvedLook) {
                VehicleStartupScreen(
                    profile = profile,
                    darkTheme = true,
                    autoLaunchEnabled = false,
                    onStartupComplete = { completed = true }
                )
            }
        }
        composeRule.mainClock.advanceTimeBy(250)

        composeRule.onNodeWithTag("startup_sound_toggle").performClick()
        composeRule.onNodeWithTag("startup_replay_button").performClick()
        composeRule.mainClock.advanceTimeBy(150)
        assertFalse(completed)

        composeRule.onNodeWithTag("startup_enter_button").performClick()
        composeRule.mainClock.advanceTimeByFrame()
        assertTrue(completed)
    }
}
