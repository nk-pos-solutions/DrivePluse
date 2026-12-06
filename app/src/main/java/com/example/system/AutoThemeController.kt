package com.example.system

import android.app.UiModeManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.res.Configuration
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.SystemClock
import androidx.core.content.ContextCompat
import com.example.data.model.DisplayAutomationStatus
import com.example.data.model.DisplayThemeMode
import com.example.data.model.TimeOfDayPhase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.roundToInt

data class ThemeEnvironmentState(
    val ambientLux: Float? = null,
    val hasLightSensor: Boolean = false,
    val sensorRequestsDark: Boolean? = null,
    val carNightModeActive: Boolean = false,
    val systemNightMaskActive: Boolean = false,
    val clockTickMillis: Long = System.currentTimeMillis()
)

/**
 * Observes vehicle headlight / car night mode signals, cabin ambient light sensor (with hysteresis),
 * and local sunset/sunrise schedule to automatically prevent cabin glare during night driving.
 */
class AutoThemeController(
    context: Context,
    private val scope: CoroutineScope
) {
    private val appContext = context.applicationContext
    private val sensorManager: SensorManager? by lazy(LazyThreadSafetyMode.NONE) {
        appContext.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
    }
    private val lightSensor: Sensor? by lazy(LazyThreadSafetyMode.NONE) {
        sensorManager?.getDefaultSensor(Sensor.TYPE_LIGHT)
    }
    private val uiModeManager: UiModeManager? by lazy(LazyThreadSafetyMode.NONE) {
        appContext.getSystemService(Context.UI_MODE_SERVICE) as? UiModeManager
    }

    private val _environment = MutableStateFlow(
        ThemeEnvironmentState(clockTickMillis = System.currentTimeMillis())
    )
    val environment: StateFlow<ThemeEnvironmentState> = _environment.asStateFlow()

    private var started = false
    private var receiverRegistered = false
    private var sensorRegistered = false
    private var clockJob: Job? = null

    private var latchedSensorDark: Boolean? = null
    private var pendingDarkTarget: Boolean? = null
    private var pendingTargetSinceElapsedMs: Long = 0L

    private val configReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            refreshSystemState()
        }
    }

    private val lightListener = object : SensorEventListener {
        override fun onSensorChanged(event: SensorEvent?) {
            val lux = event?.values?.firstOrNull() ?: return
            val nowElapsed = SystemClock.elapsedRealtime()

            val targetDark: Boolean? = when {
                lux <= DARK_LUX_THRESHOLD -> true
                lux >= BRIGHT_LUX_THRESHOLD -> false
                else -> latchedSensorDark // Deadband hysteresis zone
            }

            if (latchedSensorDark == null && targetDark != null) {
                // Initial reading settles immediately so cabin glare is avoided right at boot
                latchedSensorDark = targetDark
                pendingDarkTarget = null
            } else if (targetDark != null && targetDark != latchedSensorDark) {
                if (pendingDarkTarget != targetDark) {
                    pendingDarkTarget = targetDark
                    pendingTargetSinceElapsedMs = nowElapsed
                } else if (nowElapsed - pendingTargetSinceElapsedMs >= SENSOR_STABILITY_MS) {
                    latchedSensorDark = targetDark
                    pendingDarkTarget = null
                }
            } else {
                pendingDarkTarget = null
            }

            val current = _environment.value
            val prevLux = current.ambientLux
            val luxChangedSignificantly = prevLux == null || kotlin.math.abs(prevLux - lux) >= 4f
            if (luxChangedSignificantly || current.sensorRequestsDark != latchedSensorDark) {
                _environment.value = current.copy(
                    ambientLux = lux,
                    hasLightSensor = true,
                    sensorRequestsDark = latchedSensorDark
                )
            }
        }

        override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
    }

    fun start() {
        if (started) return
        started = true
        refreshSystemState()

        if (!receiverRegistered) {
            val filter = IntentFilter().apply {
                addAction(Intent.ACTION_CONFIGURATION_CHANGED)
                addAction(UiModeManager.ACTION_ENTER_CAR_MODE)
                addAction(UiModeManager.ACTION_EXIT_CAR_MODE)
            }
            try {
                ContextCompat.registerReceiver(
                    appContext,
                    configReceiver,
                    filter,
                    ContextCompat.RECEIVER_NOT_EXPORTED
                )
                receiverRegistered = true
            } catch (_: Exception) {
                receiverRegistered = false
            }
        }

        if (lightSensor != null && !sensorRegistered) {
            try {
                sensorRegistered = sensorManager?.registerListener(
                    lightListener,
                    lightSensor,
                    SensorManager.SENSOR_DELAY_NORMAL
                ) == true
            } catch (_: Exception) {
                sensorRegistered = false
            }
        }

        clockJob?.cancel()
        clockJob = scope.launch(Dispatchers.Default) {
            while (isActive) {
                delay(30_000L)
                _environment.value = _environment.value.copy(
                    clockTickMillis = System.currentTimeMillis()
                )
            }
        }
    }

    fun refreshSystemState() {
        val sys = readSystemModeFlags()
        val prev = _environment.value
        _environment.value = prev.copy(
            carNightModeActive = sys.carNightModeActive,
            systemNightMaskActive = sys.systemNightMaskActive,
            hasLightSensor = lightSensor != null,
            clockTickMillis = System.currentTimeMillis()
        )
    }

    fun stop() {
        started = false
        clockJob?.cancel()
        clockJob = null
        if (receiverRegistered) {
            try {
                appContext.unregisterReceiver(configReceiver)
            } catch (_: Exception) {
                // Already unregistered
            }
            receiverRegistered = false
        }
        if (sensorRegistered) {
            try {
                sensorManager?.unregisterListener(lightListener)
            } catch (_: Exception) {
                // Ignore
            }
            sensorRegistered = false
        }
    }

    fun simulateLux(lux: Float) {
        val targetDark: Boolean = when {
            lux <= DARK_LUX_THRESHOLD -> true
            lux >= BRIGHT_LUX_THRESHOLD -> false
            else -> latchedSensorDark ?: false
        }
        latchedSensorDark = targetDark
        val current = _environment.value
        _environment.value = current.copy(
            ambientLux = lux,
            hasLightSensor = true,
            sensorRequestsDark = targetDark
        )
    }

    private fun readSystemModeFlags(): ThemeEnvironmentState {
        val uiMode = appContext.resources.configuration.uiMode
        val nightMaskYes = (uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
        val carModeActive = uiModeManager?.currentModeType == Configuration.UI_MODE_TYPE_CAR ||
            (uiMode and Configuration.UI_MODE_TYPE_MASK) == Configuration.UI_MODE_TYPE_CAR
        val carNight = carModeActive && (nightMaskYes || uiModeManager?.nightMode == UiModeManager.MODE_NIGHT_YES)
        return ThemeEnvironmentState(
            carNightModeActive = carNight,
            systemNightMaskActive = nightMaskYes
        )
    }

    companion object {
        private const val DARK_LUX_THRESHOLD = 40f
        private const val BRIGHT_LUX_THRESHOLD = 110f
        private const val SENSOR_STABILITY_MS = 1000L
        private const val DEFAULT_SUNSET_MINUTES = 18 * 60 // 18:00 SLST
        private const val SUNRISE_MINUTES = 6 * 60 // 06:00 SLST

        fun resolveStatus(
            mode: DisplayThemeMode,
            manualDarkMode: Boolean,
            timezoneId: String,
            weatherSunsetTime: String?,
            env: ThemeEnvironmentState
        ): DisplayAutomationStatus {
            val tz = TimeZone.getTimeZone(timezoneId.ifBlank { "Asia/Colombo" })
            val cal = Calendar.getInstance(tz).apply {
                timeInMillis = env.clockTickMillis
            }
            val nowMinutes = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
            val sunsetMinutes = parseSunsetMinutes(weatherSunsetTime) ?: DEFAULT_SUNSET_MINUTES
            val sunsetLabel = String.format(Locale.US, "%02d:%02d", sunsetMinutes / 60, sunsetMinutes % 60)

            val isAfterSunset = nowMinutes >= sunsetMinutes
            val isBeforeSunrise = nowMinutes < SUNRISE_MINUTES
            val isClockNight = isAfterSunset || isBeforeSunrise

            val (effectiveDark, reason) = when (mode) {
                DisplayThemeMode.MANUAL -> {
                    manualDarkMode to if (manualDarkMode) "Manual Night Lock" else "Manual Day Lock"
                }

                DisplayThemeMode.TIME_SCHEDULE -> {
                    if (isClockNight) {
                        true to if (isAfterSunset) "After Sunset ($sunsetLabel)" else "Night Hours (< 06:00)"
                    } else {
                        false to "Daylight (Sunset $sunsetLabel)"
                    }
                }

                DisplayThemeMode.HEADLIGHT_SENSOR -> {
                    val lux = env.ambientLux
                    when {
                        env.carNightModeActive -> true to "Headlights / Car Night"
                        env.hasLightSensor && lux != null && env.sensorRequestsDark != null -> {
                            if (env.sensorRequestsDark == true) {
                                true to "Light Sensor (${lux.roundToInt()} lx · Soft Night)"
                            } else {
                                false to "Light Sensor (${lux.roundToInt()} lx · High-Contrast Day)"
                            }
                        }
                        env.sensorRequestsDark == true -> true to "Low Cabin Light (Soft Night)"
                        !env.hasLightSensor && env.systemNightMaskActive ->
                            true to "Headlight / System Night"
                        lux != null -> false to "Daylight (${lux.roundToInt()} lx · High-Contrast Day)"
                        else -> false to "Headlights Off · Day"
                    }
                }

                DisplayThemeMode.AUTO -> {
                    val lux = env.ambientLux
                    when {
                        env.carNightModeActive -> true to "Headlights / Car Night"
                        env.hasLightSensor && lux != null && env.sensorRequestsDark == true ->
                            true to "Light Sensor (${lux.roundToInt()} lx · Soft Night)"
                        env.sensorRequestsDark == true -> true to "Low Cabin Light (Soft Night)"
                        isClockNight -> true to if (isAfterSunset) {
                            "After Sunset ($sunsetLabel)"
                        } else {
                            "Night Hours (< 06:00)"
                        }
                        env.hasLightSensor && lux != null && env.sensorRequestsDark == false ->
                            false to "Light Sensor (${lux.roundToInt()} lx · High-Contrast Day)"
                        lux != null -> false to "Daylight · ${lux.roundToInt()} lx (High-Contrast Day)"
                        else -> false to "Daylight (Sunset $sunsetLabel)"
                    }
                }
            }

            val hourOfDay = cal.get(Calendar.HOUR_OF_DAY)
            val timeOfDayPhase = when (hourOfDay) {
                in 5..11 -> TimeOfDayPhase.MORNING
                in 12..16 -> TimeOfDayPhase.AFTERNOON
                in 17..19 -> TimeOfDayPhase.EVENING
                else -> TimeOfDayPhase.NIGHT
            }

            return DisplayAutomationStatus(
                mode = mode,
                effectiveDarkMode = effectiveDark,
                activeTriggerReason = reason,
                ambientLux = env.ambientLux,
                hasLightSensor = env.hasLightSensor,
                carNightModeActive = env.carNightModeActive,
                sunsetLabel = sunsetLabel,
                timeOfDayPhase = timeOfDayPhase
            )
        }

        private fun parseSunsetMinutes(raw: String?): Int? {
            val clean = raw?.trim()?.takeIf { it.contains(":") } ?: return null
            val parts = clean.split(":")
            val hour = parts.getOrNull(0)?.toIntOrNull() ?: return null
            val min = parts.getOrNull(1)?.take(2)?.toIntOrNull() ?: return null
            if (hour !in 0..23 || min !in 0..59) return null
            return hour * 60 + min
        }
    }
}
