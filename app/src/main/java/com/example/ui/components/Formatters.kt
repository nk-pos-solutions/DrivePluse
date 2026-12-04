package com.example.ui.components

import com.example.data.model.UnitSystem
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale
import kotlin.math.roundToInt

object CockpitFormatters {

    private const val KM_TO_MILES = 0.621371
    private const val LITERS_TO_GALLONS = 0.264172
    private val currencyFormatSymbols = DecimalFormatSymbols(Locale.US)

    fun formatSpeed(speedKmh: Float, unitSystem: UnitSystem): String {
        val value = if (unitSystem == UnitSystem.IMPERIAL) speedKmh * KM_TO_MILES else speedKmh.toDouble()
        return value.roundToInt().toString()
    }

    fun formatSpeedWithUnit(speedKmh: Double, unitSystem: UnitSystem, decimals: Int = 1): String {
        val value = if (unitSystem == UnitSystem.IMPERIAL) speedKmh * KM_TO_MILES else speedKmh
        return String.format(Locale.US, "%.${decimals}f %s", value, unitSystem.speedLabel)
    }

    fun formatDistance(distanceKm: Double, unitSystem: UnitSystem, decimals: Int = 1): String {
        val value = if (unitSystem == UnitSystem.IMPERIAL) distanceKm * KM_TO_MILES else distanceKm
        return String.format(Locale.US, "%.${decimals}f %s", value, unitSystem.distanceLabel)
    }

    fun formatVolume(liters: Double, unitSystem: UnitSystem, decimals: Int = 1): String {
        val value = if (unitSystem == UnitSystem.IMPERIAL) liters * LITERS_TO_GALLONS else liters
        return String.format(Locale.US, "%.${decimals}f %s", value, unitSystem.volumeLabel)
    }

    fun formatEnergyKwh(kwh: Double, decimals: Int = 1): String =
        String.format(Locale.US, "%.${decimals}f kWh", kwh)

    fun formatEconomy(lPer100Km: Double, unitSystem: UnitSystem): String {
        if (lPer100Km <= 0.1) return "--"
        return if (unitSystem == UnitSystem.IMPERIAL) {
            val mpg = 235.214583 / lPer100Km
            String.format(Locale.US, "%.1f MPG", mpg)
        } else {
            String.format(Locale.US, "%.1f L/100km", lPer100Km)
        }
    }

    fun formatEvEconomy(kwhPer100Km: Double, unitSystem: UnitSystem): String {
        if (kwhPer100Km <= 0.1) return "--"
        return if (unitSystem == UnitSystem.IMPERIAL) {
            val miPerKwh = 62.1371 / kwhPer100Km
            String.format(Locale.US, "%.1f mi/kWh", miPerKwh)
        } else {
            String.format(Locale.US, "%.1f kWh/100km", kwhPer100Km)
        }
    }

    fun formatCurrency(amount: Double, currencySymbol: String): String {
        val formatter = DecimalFormat("#,##0.00", currencyFormatSymbols)
        val prefix = if (currencySymbol == "Rs." || currencySymbol == "LKR") "$currencySymbol " else currencySymbol
        return "$prefix${formatter.format(amount)}"
    }

    fun formatDuration(totalSeconds: Long): String {
        val hrs = totalSeconds / 3600
        val mins = (totalSeconds % 3600) / 60
        val secs = totalSeconds % 60
        return if (hrs > 0) {
            String.format(Locale.US, "%02d:%02d:%02d", hrs, mins, secs)
        } else {
            String.format(Locale.US, "%02d:%02d", mins, secs)
        }
    }

    fun formatBearingCardinal(bearing: Float?): String {
        if (bearing == null) return "--"
        val normalized = ((bearing % 360f) + 360f) % 360f
        val dirs = listOf("N", "NE", "E", "SE", "S", "SW", "W", "NW")
        val idx = ((normalized + 22.5f) / 45f).toInt() % 8
        return dirs[idx]
    }
}
