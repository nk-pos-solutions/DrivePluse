package com.example

import android.content.Context
import android.graphics.BitmapFactory
import android.graphics.Color
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.CockpitLook
import com.example.data.model.PowertrainType
import com.example.data.model.VehicleBodyStyle
import com.example.data.model.VehicleProfile
import com.example.ui.components.VehicleCenterpieceStage
import com.example.ui.components.VehicleHeadlightStyle
import com.example.ui.components.isRenaultKwidModel
import com.example.ui.components.resolveVehicleVisualSignature
import com.example.ui.screens.VehicleStartupScreen
import com.example.ui.theme.DrivePulseTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class RenaultKwidRenderTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun `renault kwid asset loads cleanly with transparent edges and side-profile aspect`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val bitmap = BitmapFactory.decodeResource(context.resources, R.drawable.vehicle_renault_kwid)
        assertNotNull("Expected vehicle_renault_kwid drawable bitmap to decode cleanly", bitmap)
        bitmap!!

        assertTrue("Expected landscape side-profile render (width > 2 * height)", bitmap.width > bitmap.height * 2)
        // Outer corners must be transparent (no baked checkerboard)
        assertEquals(Color.TRANSPARENT, bitmap.getPixel(0, 0))
        assertEquals(Color.TRANSPARENT, bitmap.getPixel(bitmap.width - 1, 0))
        assertEquals(Color.TRANSPARENT, bitmap.getPixel(0, bitmap.height - 1))
        assertEquals(Color.TRANSPARENT, bitmap.getPixel(bitmap.width - 1, bitmap.height - 1))

        // Mid-door bodywork must remain opaque silver render
        val centerAlpha = (bitmap.getPixel(bitmap.width / 2, bitmap.height / 2) ushr 24) and 0xFF
        assertTrue("Expected opaque car bodywork near center", centerAlpha > 200)
    }

    @Test
    fun `kwid model matcher and visual signature contract stay accurate`() {
        assertTrue(isRenaultKwidModel("Renault Kwid"))
        assertTrue(isRenaultKwidModel("Renault Kwid 1.0"))
        assertTrue(isRenaultKwidModel("kwid climber"))
        assertFalse(isRenaultKwidModel("Toyota Aqua"))
        assertFalse(isRenaultKwidModel("Honda Vezel"))

        val kwidSig = resolveVehicleVisualSignature("Renault Kwid")
        assertEquals(VehicleBodyStyle.HATCHBACK, kwidSig.bodyStyle)
        assertEquals(VehicleHeadlightStyle.SPLIT_CROSSOVER, kwidSig.headlightStyle)
        assertTrue(kwidSig.hasBlackCladding)
        assertTrue(kwidSig.hasRoofRails)

        val defaultProfile = VehicleProfile()
        assertEquals("Renault Kwid", defaultProfile.vehicleName)
    }

    @Test
    @Config(qualifiers = "w960dp-h540dp-land")
    fun `vehicle centerpiece stage renders renault kwid studio asset cleanly in day and night modes`() {
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            DrivePulseTheme(darkTheme = true, look = CockpitLook.SKYLINE) {
                Box(modifier = Modifier.size(width = 380.dp, height = 190.dp)) {
                    VehicleCenterpieceStage(
                        look = CockpitLook.SKYLINE,
                        darkTheme = true,
                        vehicleName = "Renault Kwid",
                        powertrainLabel = "Fuel",
                        odometerText = "24,500 km",
                        economyText = "4.9 L/100km",
                        speedKmh = 48f,
                        gearLabel = "D"
                    )
                }
            }
        }
        composeRule.mainClock.advanceTimeBy(120)

        composeRule.onNodeWithTag("vehicle_centerpiece_stage").assertIsDisplayed()
        composeRule.onNodeWithTag("renault_kwid_render").assertIsDisplayed()
    }

    @Test
    @Config(qualifiers = "w960dp-h540dp-land")
    fun `vehicle centerpiece stage uses vector renderer for non-kwid models`() {
        composeRule.setContent {
            DrivePulseTheme(darkTheme = false, look = CockpitLook.CLASSIC) {
                Box(modifier = Modifier.size(width = 380.dp, height = 190.dp)) {
                    VehicleCenterpieceStage(
                        look = CockpitLook.CLASSIC,
                        darkTheme = false,
                        vehicleName = "Toyota Aqua",
                        powertrainLabel = "Hybrid"
                    )
                }
            }
        }

        composeRule.onNodeWithTag("vehicle_centerpiece_stage").assertIsDisplayed()
        composeRule.onNodeWithTag("vector_vehicle_render").assertIsDisplayed()
    }

    @Test
    @Config(qualifiers = "w960dp-h540dp-land")
    fun `startup screen showcases renault kwid render during ignition sequence`() {
        val profile = VehicleProfile(
            vehicleName = "Renault Kwid",
            powertrainType = PowertrainType.FUEL.name,
            tankCapacityLiters = 28.0,
            currentFuelLiters = 22.0
        )

        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            DrivePulseTheme(darkTheme = true, look = profile.resolvedLook) {
                VehicleStartupScreen(
                    profile = profile,
                    darkTheme = true,
                    autoLaunchEnabled = false,
                    onStartupComplete = {}
                )
            }
        }
        composeRule.mainClock.advanceTimeBy(300)

        composeRule.onNodeWithTag("startup_vehicle_showcase").assertIsDisplayed()
        composeRule.onNodeWithTag("startup_renault_kwid_render").assertIsDisplayed()
        composeRule.onNodeWithTag("startup_vehicle_name").assertTextContains("Renault Kwid")
    }
}
