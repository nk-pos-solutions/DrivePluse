package com.example

import com.example.data.model.DisplayThemeMode
import com.example.system.AutoThemeController
import com.example.system.ThemeEnvironmentState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class AutoThemeControllerTest {

    private fun colomboMillis(hour: Int, minute: Int): Long {
        val cal = Calendar.getInstance(TimeZone.getTimeZone("Asia/Colombo"))
        cal.set(Calendar.YEAR, 2026)
        cal.set(Calendar.MONTH, Calendar.NOVEMBER)
        cal.set(Calendar.DAY_OF_MONTH, 12)
        cal.set(Calendar.HOUR_OF_DAY, hour)
        cal.set(Calendar.MINUTE, minute)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    @Test
    fun autoModeUsesDayPaletteInColomboDaylightWhenHeadlightsOff() {
        val status = AutoThemeController.resolveStatus(
            mode = DisplayThemeMode.AUTO,
            manualDarkMode = true,
            timezoneId = "Asia/Colombo",
            weatherSunsetTime = "17:55",
            env = ThemeEnvironmentState(
                ambientLux = 420f,
                hasLightSensor = true,
                sensorRequestsDark = false,
                carNightModeActive = false,
                clockTickMillis = colomboMillis(13, 15)
            )
        )
        assertFalse(status.effectiveDarkMode)
        assertEquals("17:55", status.sunsetLabel)
    }

    @Test
    fun autoModeSwitchesToNightAfterLocalSunset() {
        val status = AutoThemeController.resolveStatus(
            mode = DisplayThemeMode.AUTO,
            manualDarkMode = false,
            timezoneId = "Asia/Colombo",
            weatherSunsetTime = "17:51",
            env = ThemeEnvironmentState(
                ambientLux = 250f,
                hasLightSensor = true,
                sensorRequestsDark = false,
                carNightModeActive = false,
                clockTickMillis = colomboMillis(18, 10)
            )
        )
        assertTrue(status.effectiveDarkMode)
        assertTrue(status.activeTriggerReason.contains("17:51"))
    }

    @Test
    fun autoModeSwitchesToNightWhenHeadlightsOnDuringDay() {
        val status = AutoThemeController.resolveStatus(
            mode = DisplayThemeMode.AUTO,
            manualDarkMode = false,
            timezoneId = "Asia/Colombo",
            weatherSunsetTime = "18:00",
            env = ThemeEnvironmentState(
                ambientLux = 300f,
                hasLightSensor = true,
                sensorRequestsDark = false,
                carNightModeActive = true,
                clockTickMillis = colomboMillis(11, 30)
            )
        )
        assertTrue(status.effectiveDarkMode)
        assertTrue(status.activeTriggerReason.contains("Headlights"))
    }

    @Test
    fun autoModeSwitchesToNightWhenLightSensorDetectsTunnelOrDusk() {
        val status = AutoThemeController.resolveStatus(
            mode = DisplayThemeMode.AUTO,
            manualDarkMode = false,
            timezoneId = "Asia/Colombo",
            weatherSunsetTime = "18:00",
            env = ThemeEnvironmentState(
                ambientLux = 22f,
                hasLightSensor = true,
                sensorRequestsDark = true,
                carNightModeActive = false,
                clockTickMillis = colomboMillis(14, 0)
            )
        )
        assertTrue(status.effectiveDarkMode)
        assertTrue(status.activeTriggerReason.contains("22 lx"))
    }

    @Test
    fun manualModeRespectsExplicitLock() {
        val status = AutoThemeController.resolveStatus(
            mode = DisplayThemeMode.MANUAL,
            manualDarkMode = false,
            timezoneId = "Asia/Colombo",
            weatherSunsetTime = "17:50",
            env = ThemeEnvironmentState(
                carNightModeActive = true,
                clockTickMillis = colomboMillis(22, 0)
            )
        )
        assertFalse(status.effectiveDarkMode)
        assertEquals("Manual Day Lock", status.activeTriggerReason)
    }

    @Test
    fun displayModeSwitchToDayActivatesDayPalette() {
        val status = AutoThemeController.resolveStatus(
            mode = DisplayThemeMode.MANUAL,
            manualDarkMode = false,
            timezoneId = "Asia/Colombo",
            weatherSunsetTime = "17:50",
            env = ThemeEnvironmentState(
                ambientLux = 10f,
                carNightModeActive = true,
                clockTickMillis = colomboMillis(23, 30)
            )
        )
        assertFalse(status.effectiveDarkMode)
        assertEquals("Manual Day Lock", status.activeTriggerReason)
    }

    @Test
    fun displayModeSwitchToNightActivatesNightPalette() {
        val status = AutoThemeController.resolveStatus(
            mode = DisplayThemeMode.MANUAL,
            manualDarkMode = true,
            timezoneId = "Asia/Colombo",
            weatherSunsetTime = "17:50",
            env = ThemeEnvironmentState(
                ambientLux = 1200f,
                carNightModeActive = false,
                clockTickMillis = colomboMillis(12, 0)
            )
        )
        assertTrue(status.effectiveDarkMode)
        assertEquals("Manual Night Lock", status.activeTriggerReason)
    }
}
