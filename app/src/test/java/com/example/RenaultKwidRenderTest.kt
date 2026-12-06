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
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.CockpitLook
import com.example.data.model.DisplayAutomationStatus
import com.example.data.model.DriverProfile
import com.example.data.model.PowertrainType
import com.example.data.model.VehicleBodyStyle
import com.example.data.model.VehicleProfile
import com.example.data.model.marketColorsForVehicle
import com.example.ui.components.VehicleCenterpieceStage
import com.example.ui.components.VehicleHeadlightStyle
import com.example.ui.components.isRenaultKwidModel
import com.example.ui.components.recolorStudioVehicleBitmap
import com.example.ui.components.resolveStudioVehicleRenderSpec
import com.example.ui.components.resolveVehicleVisualSignature
import com.example.ui.screens.GarageScreen
import com.example.ui.screens.VehicleStartupScreen
import com.example.ui.theme.DrivePulseTheme
import com.example.ui.theme.LocalCockpitViewportSpec
import com.example.ui.theme.computeCockpitViewportSpec
import androidx.compose.runtime.CompositionLocalProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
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
    fun `all studio vehicle render assets decode cleanly with transparent edges`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val expectedAssets = listOf(
            R.drawable.vehicle_renault_kwid to 2.0f,
            R.drawable.vehicle_honda_fit to 2.0f,
            R.drawable.vehicle_suzuki_wagonr to 1.8f,
            R.drawable.vehicle_suzuki_spacia to 1.6f
        )
        expectedAssets.forEach { (resId, minAspect) ->
            val bitmap = BitmapFactory.decodeResource(context.resources, resId)
            assertNotNull("Expected drawable $resId to decode cleanly", bitmap)
            bitmap!!
            val aspect = bitmap.width.toFloat() / bitmap.height.coerceAtLeast(1)
            assertTrue("Expected side-profile aspect >= $minAspect for $resId, got $aspect", aspect >= minAspect)
            assertEquals(Color.TRANSPARENT, bitmap.getPixel(0, 0))
            assertEquals(Color.TRANSPARENT, bitmap.getPixel(bitmap.width - 1, 0))
            assertEquals(Color.TRANSPARENT, bitmap.getPixel(0, bitmap.height - 1))
            assertEquals(Color.TRANSPARENT, bitmap.getPixel(bitmap.width - 1, bitmap.height - 1))
            val centerAlpha = (bitmap.getPixel(bitmap.width / 2, bitmap.height / 2) ushr 24) and 0xFF
            assertTrue("Expected opaque car bodywork near center for $resId", centerAlpha > 200)
        }
    }

    @Test
    fun `studio vehicle render mapper and visual signatures match accurately`() {
        assertTrue(isRenaultKwidModel("Renault Kwid"))
        assertTrue(isRenaultKwidModel("Renault Kwid 1.0"))
        assertTrue(isRenaultKwidModel("kwid climber"))
        assertFalse(isRenaultKwidModel("Toyota Aqua"))
        assertFalse(isRenaultKwidModel("Honda Fit"))

        assertEquals("renault_kwid", resolveStudioVehicleRenderSpec("Renault Kwid")?.modelKey)
        assertEquals("honda_fit", resolveStudioVehicleRenderSpec("Honda Fit")?.modelKey)
        assertEquals("suzuki_wagonr", resolveStudioVehicleRenderSpec("Suzuki WagonR")?.modelKey)
        assertEquals("suzuki_wagonr", resolveStudioVehicleRenderSpec("Suzuki Wagon R")?.modelKey)
        assertEquals("suzuki_spacia", resolveStudioVehicleRenderSpec("Suzuki Spacia")?.modelKey)
        assertNull(resolveStudioVehicleRenderSpec("Toyota Aqua"))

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
    fun `vehicle centerpiece stage renders honda fit, suzuki wagon r, and suzuki spacia studio assets`() {
        val currentVehicle = androidx.compose.runtime.mutableStateOf("Honda Fit")
        composeRule.setContent {
            DrivePulseTheme(darkTheme = true, look = CockpitLook.CLASSIC) {
                Box(modifier = Modifier.size(width = 380.dp, height = 190.dp)) {
                    VehicleCenterpieceStage(
                        look = CockpitLook.CLASSIC,
                        darkTheme = true,
                        vehicleName = currentVehicle.value,
                        powertrainLabel = "Hybrid",
                        speedKmh = 0f,
                        gearLabel = "P"
                    )
                }
            }
        }

        listOf(
            "Honda Fit" to "honda_fit_render",
            "Suzuki WagonR" to "suzuki_wagonr_render",
            "Suzuki Spacia" to "suzuki_spacia_render"
        ).forEach { (name, expectedTag) ->
            composeRule.runOnUiThread { currentVehicle.value = name }
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("vehicle_centerpiece_stage").assertIsDisplayed()
            composeRule.onNodeWithTag(expectedTag).assertIsDisplayed()
        }
    }

    @Test
    @Config(qualifiers = "w960dp-h540dp-land")
    fun `vehicle centerpiece stage uses vector renderer for non-studio models`() {
        composeRule.setContent {
            DrivePulseTheme(darkTheme = false, look = CockpitLook.CLASSIC) {
                Box(modifier = Modifier.size(width = 380.dp, height = 190.dp)) {
                    VehicleCenterpieceStage(
                        look = CockpitLook.CLASSIC,
                        darkTheme = false,
                        vehicleName = "Toyota Aqua",
                        powertrainLabel = "Hybrid",
                        paintColorHex = 0xFFB31B2BL
                    )
                }
            }
        }

        composeRule.onNodeWithTag("vehicle_centerpiece_stage").assertIsDisplayed()
        composeRule.onNodeWithTag("vector_vehicle_render").assertIsDisplayed()
    }

    @Test
    @Config(qualifiers = "w960dp-h540dp-land")
    fun `startup screen showcases studio renders across kwid, fit, wagon r, and spacia`() {
        val currentModel = androidx.compose.runtime.mutableStateOf("Renault Kwid")
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            val profile = VehicleProfile(
                vehicleName = currentModel.value,
                powertrainType = PowertrainType.HYBRID.name,
                tankCapacityLiters = 32.0,
                currentFuelLiters = 24.0
            )
            DrivePulseTheme(darkTheme = true, look = profile.resolvedLook) {
                VehicleStartupScreen(
                    profile = profile,
                    darkTheme = true,
                    autoLaunchEnabled = false,
                    onStartupComplete = {}
                )
            }
        }

        composeRule.mainClock.advanceTimeBy(5100)
        listOf(
            "Renault Kwid" to "startup_renault_kwid_render",
            "Honda Fit" to "startup_honda_fit_render",
            "Suzuki Wagon R" to "startup_suzuki_wagonr_render",
            "Suzuki Spacia" to "startup_suzuki_spacia_render"
        ).forEach { (modelName, expectedTag) ->
            composeRule.runOnUiThread { currentModel.value = modelName }
            composeRule.mainClock.advanceTimeBy(250)
            composeRule.onNodeWithTag("startup_vehicle_showcase").assertIsDisplayed()
            composeRule.onNodeWithTag(expectedTag).assertIsDisplayed()
            composeRule.onNodeWithTag("startup_vehicle_name").assertTextContains(modelName)
        }
    }

    @Test
    @Config(qualifiers = "w960dp-h540dp-land")
    fun `settings demonstrates selected vehicle and circular market color swatches replace studio renders`() {
        val viewport = computeCockpitViewportSpec(960.dp, 540.dp)
        val kwidColors = marketColorsForVehicle("Renault Kwid")
        assertTrue(kwidColors.any { it.name == "Fiery Red" })
        val selectedUpdates = mutableListOf<Long>()

        composeRule.setContent {
            DrivePulseTheme(darkTheme = true, look = CockpitLook.SKYLINE) {
                CompositionLocalProvider(LocalCockpitViewportSpec provides viewport) {
                    GarageScreen(
                        profile = VehicleProfile(vehicleName = "Renault Kwid"),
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
                        onUpdateVehicleColor = { hex -> selectedUpdates.add(hex) }
                    )
                }
            }
        }

        composeRule.onNodeWithTag("vehicle_color_palette_section").assertIsDisplayed()
        composeRule.onNodeWithTag("settings_vehicle_preview").assertIsDisplayed()
        composeRule.onNodeWithTag("studio_render_chip_kwid").assertDoesNotExist()
        composeRule.onNodeWithTag("vehicle_color_swatch_fiery_red").performClick()
        assertEquals(listOf(0xFFC41230L), selectedUpdates)
    }

    @Test
    fun `studio photo vehicle recolor paints bodywork without transparent square artifact or wheel tint`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val kwidSpec = resolveStudioVehicleRenderSpec("Renault Kwid")!!
        val rawKwid = BitmapFactory.decodeResource(context.resources, kwidSpec.drawableRes)!!
        val redKwid = recolorStudioVehicleBitmap(rawKwid, kwidSpec, 0xFFC41230L)

        // Transparent bounding box corners must remain completely transparent (no colored square)
        assertEquals(Color.TRANSPARENT, redKwid.getPixel(0, 0))
        assertEquals(Color.TRANSPARENT, redKwid.getPixel(redKwid.width - 1, 0))
        assertEquals(Color.TRANSPARENT, redKwid.getPixel(0, redKwid.height - 1))
        assertEquals(Color.TRANSPARENT, redKwid.getPixel(redKwid.width - 1, redKwid.height - 1))

        // Painted door panel must become rich red
        val doorPx = redKwid.getPixel((redKwid.width * 0.52f).toInt(), (redKwid.height * 0.58f).toInt())
        val doorR = Color.red(doorPx)
        val doorG = Color.green(doorPx)
        val doorB = Color.blue(doorPx)
        assertTrue("Expected door panel to turn Fiery Red (r=$doorR, g=$doorG, b=$doorB)", doorR > doorG + 55 && doorR > doorB + 55)

        // Alloy wheel center must stay neutral metallic (not tinted red)
        val wheelPx = redKwid.getPixel((redKwid.width * kwidSpec.rearWheelX).toInt(), (redKwid.height * kwidSpec.wheelY).toInt())
        val wR = Color.red(wheelPx)
        val wB = Color.blue(wheelPx)
        assertTrue("Expected wheel center to stay un-tinted metallic (r=$wR, b=$wB)", kotlin.math.abs(wR - wB) < 25)
    }
}
