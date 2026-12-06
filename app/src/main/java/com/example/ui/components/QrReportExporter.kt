package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.OpenInBrowser
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.example.data.export.QrLocalReportServer
import com.example.data.export.ReportServerHandle
import com.example.data.model.EnergyCategory
import com.example.data.model.FuelAnalytics
import com.example.data.model.FuelLog
import com.example.data.model.PowertrainType
import com.example.data.model.TripRecord
import com.example.data.model.VehicleProfile
import com.example.ui.theme.EmeraldEco
import com.example.ui.theme.LocalCockpitLookSpec
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel
import java.io.ByteArrayOutputStream
import java.io.File
import java.nio.charset.StandardCharsets
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.roundToInt

object QrReportExporter {

    private fun escapeHtml(text: String): String = buildString(text.length) {
        for (ch in text) {
            when (ch) {
                '&' -> append("&amp;")
                '<' -> append("&lt;")
                '>' -> append("&gt;")
                '"' -> append("&quot;")
                '\'' -> append("&#39;")
                else -> append(ch)
            }
        }
    }

    fun buildFuelReportText(
        profile: VehicleProfile,
        logs: List<FuelLog>,
        analytics: FuelAnalytics
    ): String {
        val tz = TimeZone.getTimeZone(profile.timezoneId.ifBlank { "Asia/Colombo" })
        val dateFmt = SimpleDateFormat("EEE, MMM dd, yyyy", Locale.ENGLISH).apply { timeZone = tz }
        val timeFmt = SimpleDateFormat("h:mm a", Locale.ENGLISH).apply { timeZone = tz }
        val unitSystem = profile.resolvedUnitSystem
        val powertrain = profile.resolvedPowertrain
        val currency = profile.currencySymbol.trim().ifBlank { "Rs." }

        val sb = StringBuilder()
        sb.appendLine("ORYNTIQ ONE FUEL & CHARGING REPORT")
        sb.appendLine("Vehicle: ${profile.vehicleName.ifBlank { "Vehicle" }} (${powertrain.label})")
        sb.appendLine("Generated: ${dateFmt.format(Date())} ${timeFmt.format(Date())}")
        sb.appendLine(
            "Odometer: ${CockpitFormatters.formatDistance(profile.odometerKm, unitSystem, 0)} | " +
                "Range: ${CockpitFormatters.formatDistance(analytics.estimatedRangeKm, unitSystem, 0)}"
        )

        val fuelLogsCount = logs.count { it.resolvedEnergyCategory == EnergyCategory.FUEL }
        val evLogsCount = logs.count { it.resolvedEnergyCategory == EnergyCategory.EV_CHARGE }
        val totalSpend = logs.sumOf { it.totalCost }

        sb.appendLine("SUMMARY")
        if (powertrain != PowertrainType.EV) {
            sb.appendLine(
                "- Fuel Tank: ${CockpitFormatters.formatVolume(analytics.remainingFuelLiters, unitSystem, 1)} / " +
                    "${CockpitFormatters.formatVolume(profile.tankCapacityLiters, unitSystem, 0)} " +
                    "(${(analytics.tankPercentage * 100f).roundToInt()}%)"
            )
            sb.appendLine(
                "- Fuel Logged ($fuelLogsCount): ${CockpitFormatters.formatVolume(analytics.totalLitersLogged, unitSystem, 1)} | " +
                    "Avg: ${CockpitFormatters.formatEconomy(analytics.effectiveLPer100Km, unitSystem)}"
            )
        }
        if (powertrain != PowertrainType.FUEL) {
            sb.appendLine(
                "- EV Battery: ${CockpitFormatters.formatEnergyKwh(analytics.remainingBatteryKwh, 1)} / " +
                    "${CockpitFormatters.formatEnergyKwh(profile.batteryCapacityKwh, 0)} " +
                    "(${(analytics.batteryPercentage * 100f).roundToInt()}%)"
            )
            sb.appendLine(
                "- EV Charged ($evLogsCount): ${CockpitFormatters.formatEnergyKwh(analytics.totalKwhLogged, 1)} | " +
                    "Avg: ${CockpitFormatters.formatEvEconomy(analytics.effectiveKwhPer100Km, unitSystem)}"
            )
        }
        sb.appendLine("- Total Energy Spend: ${CockpitFormatters.formatCurrency(totalSpend, currency)}")

        if (logs.isEmpty()) {
            sb.appendLine()
            sb.appendLine("No fuel or charging entries logged yet.")
            return sb.toString().trim()
        }

        val sortedLogs = logs.sortedByDescending { it.createdAtMillis }
        val groupedByDate = sortedLogs.groupBy { dateFmt.format(Date(it.createdAtMillis)) }

        sb.appendLine()
        sb.appendLine("LOGS BY DATE (${sortedLogs.size} total)")
        groupedByDate.forEach { (dateKey, dayLogs) ->
            val daySpend = dayLogs.sumOf { it.totalCost }
            sb.appendLine("[$dateKey] (${dayLogs.size} entries, ${CockpitFormatters.formatCurrency(daySpend, currency)})")
            dayLogs.forEach { log ->
                val timeStr = timeFmt.format(Date(log.createdAtMillis))
                val isEv = log.resolvedEnergyCategory == EnergyCategory.EV_CHARGE
                val qtyStr = if (isEv) {
                    CockpitFormatters.formatEnergyKwh(log.quantityAdded, 2)
                } else {
                    CockpitFormatters.formatVolume(log.quantityAdded, unitSystem, 2)
                }
                val unitPriceStr = "${CockpitFormatters.formatCurrency(log.pricePerLiter, currency)}/${if (isEv) "kWh" else unitSystem.volumeLabel}"
                val totalStr = CockpitFormatters.formatCurrency(log.totalCost, currency)
                val odoStr = CockpitFormatters.formatDistance(log.odometerKm, unitSystem, 0)
                val gradeLabel = log.resolvedGrade.label
                val fullTag = if (log.fullTank) (if (isEv) "100%" else "Full") else "Partial"
                val durTag = if (isEv && log.chargeDurationMinutes > 0) " | ${log.chargeDurationMinutes}m" else ""
                val econTag = analytics.segmentEfficiencyByLogId[log.id]?.let { eff ->
                    " | ${if (isEv) CockpitFormatters.formatEvEconomy(eff, unitSystem) else CockpitFormatters.formatEconomy(eff, unitSystem)}"
                }.orEmpty()
                val noteTag = log.notes?.takeIf { it.isNotBlank() }?.let { " | Note: $it" }.orEmpty()

                sb.appendLine(
                    "  * $timeStr | ${if (isEv) "EV" else "Fuel"}: ${log.stationName.ifBlank { "Station" }} ($gradeLabel) | " +
                        "$qtyStr @ $unitPriceStr = $totalStr | ODO $odoStr | $fullTag$durTag$econTag$noteTag"
                )
            }
        }
        return sb.toString().trim()
    }

    fun buildFuelReportHtml(
        profile: VehicleProfile,
        logs: List<FuelLog>,
        analytics: FuelAnalytics
    ): String {
        val tz = TimeZone.getTimeZone(profile.timezoneId.ifBlank { "Asia/Colombo" })
        val dateFmt = SimpleDateFormat("EEE, MMM dd, yyyy", Locale.ENGLISH).apply { timeZone = tz }
        val timeFmt = SimpleDateFormat("h:mm a", Locale.ENGLISH).apply { timeZone = tz }
        val unitSystem = profile.resolvedUnitSystem
        val powertrain = profile.resolvedPowertrain
        val currency = profile.currencySymbol.trim().ifBlank { "Rs." }
        val sortedLogs = logs.sortedByDescending { it.createdAtMillis }
        val groupedByDate = sortedLogs.groupBy { dateFmt.format(Date(it.createdAtMillis)) }
        val totalSpend = logs.sumOf { it.totalCost }

        val sectionsHtml = if (sortedLogs.isEmpty()) {
            """<div class="empty">No fuel or EV charging logs recorded yet.</div>"""
        } else {
            buildString {
                groupedByDate.forEach { (dateKey, dayLogs) ->
                    val daySpend = dayLogs.sumOf { it.totalCost }
                    append("""<section class="day-group">""")
                    append("""<div class="day-header"><span>${escapeHtml(dateKey)}</span><span>${dayLogs.size} entries · ${escapeHtml(CockpitFormatters.formatCurrency(daySpend, currency))}</span></div>""")
                    append("""<table><thead><tr><th>Time</th><th>Type & Station</th><th>Grade</th><th>Amount</th><th>Rate</th><th>Total</th><th>Odometer</th><th>Status / Efficiency</th></tr></thead><tbody>""")
                    dayLogs.forEach { log ->
                        val isEv = log.resolvedEnergyCategory == EnergyCategory.EV_CHARGE
                        val qtyStr = if (isEv) CockpitFormatters.formatEnergyKwh(log.quantityAdded, 2)
                        else CockpitFormatters.formatVolume(log.quantityAdded, unitSystem, 2)
                        val rateStr = "${CockpitFormatters.formatCurrency(log.pricePerLiter, currency)}/${if (isEv) "kWh" else unitSystem.volumeLabel}"
                        val fullTag = if (log.fullTank) (if (isEv) "100%" else "Full") else "Partial"
                        val econTag = analytics.segmentEfficiencyByLogId[log.id]?.let { eff ->
                            if (isEv) CockpitFormatters.formatEvEconomy(eff, unitSystem)
                            else CockpitFormatters.formatEconomy(eff, unitSystem)
                        } ?: "—"
                        val extraNotes = log.notes?.takeIf { it.isNotBlank() }?.let { "<div class='note'>${escapeHtml(it)}</div>" }.orEmpty()
                        append("<tr>")
                        append("<td>${escapeHtml(timeFmt.format(Date(log.createdAtMillis)))}</td>")
                        append("<td><strong>${if (isEv) "EV" else "Fuel"}</strong> · ${escapeHtml(log.stationName.ifBlank { "Station" })}$extraNotes</td>")
                        append("<td>${escapeHtml(log.resolvedGrade.label)}</td>")
                        append("<td>${escapeHtml(qtyStr)}</td>")
                        append("<td>${escapeHtml(rateStr)}</td>")
                        append("<td><strong>${escapeHtml(CockpitFormatters.formatCurrency(log.totalCost, currency))}</strong></td>")
                        append("<td>${escapeHtml(CockpitFormatters.formatDistance(log.odometerKm, unitSystem, 0))}</td>")
                        append("<td>${escapeHtml(fullTag)} · ${escapeHtml(econTag)}</td>")
                        append("</tr>")
                    }
                    append("""</tbody></table></section>""")
                }
            }
        }

        val summaryCards = buildString {
            append("""<div class="kpi"><span class="k-label">Vehicle</span><span class="k-val">${escapeHtml(profile.vehicleName)}</span><span class="k-sub">${escapeHtml(powertrain.label)}</span></div>""")
            append("""<div class="kpi"><span class="k-label">Est. Range</span><span class="k-val">${escapeHtml(CockpitFormatters.formatDistance(analytics.estimatedRangeKm, unitSystem, 0))}</span><span class="k-sub">ODO ${escapeHtml(CockpitFormatters.formatDistance(profile.odometerKm, unitSystem, 0))}</span></div>""")
            if (powertrain != PowertrainType.EV) {
                append("""<div class="kpi"><span class="k-label">Fuel Tank</span><span class="k-val">${(analytics.tankPercentage * 100f).roundToInt()}%</span><span class="k-sub">${escapeHtml(CockpitFormatters.formatEconomy(analytics.effectiveLPer100Km, unitSystem))}</span></div>""")
            }
            if (powertrain != PowertrainType.FUEL) {
                append("""<div class="kpi"><span class="k-label">EV Battery</span><span class="k-val">${(analytics.batteryPercentage * 100f).roundToInt()}%</span><span class="k-sub">${escapeHtml(CockpitFormatters.formatEvEconomy(analytics.effectiveKwhPer100Km, unitSystem))}</span></div>""")
            }
            append("""<div class="kpi"><span class="k-label">Total Logged Spend</span><span class="k-val">${escapeHtml(CockpitFormatters.formatCurrency(totalSpend, currency))}</span><span class="k-sub">${sortedLogs.size} total records</span></div>""")
        }

        return wrapReportHtml(
            pageTitle = "ORYNTIQ ONE Fuel & Charging Report",
            subtitle = "${profile.vehicleName.ifBlank { "Vehicle" }} (${powertrain.label}) • Generated ${dateFmt.format(Date())} ${timeFmt.format(Date())}",
            summaryCardsHtml = summaryCards,
            bodySectionsHtml = sectionsHtml
        )
    }

    fun buildTripsReportText(
        profile: VehicleProfile,
        trips: List<TripRecord>
    ): String {
        val tz = TimeZone.getTimeZone(profile.timezoneId.ifBlank { "Asia/Colombo" })
        val dateFmt = SimpleDateFormat("EEE, MMM dd, yyyy", Locale.ENGLISH).apply { timeZone = tz }
        val timeFmt = SimpleDateFormat("h:mm a", Locale.ENGLISH).apply { timeZone = tz }
        val unitSystem = profile.resolvedUnitSystem
        val powertrain = profile.resolvedPowertrain
        val currency = profile.currencySymbol.trim().ifBlank { "Rs." }

        val sb = StringBuilder()
        sb.appendLine("ORYNTIQ ONE TRIPS REPORT")
        sb.appendLine("Vehicle: ${profile.vehicleName.ifBlank { "Vehicle" }} (${powertrain.label})")
        sb.appendLine("Generated: ${dateFmt.format(Date())} ${timeFmt.format(Date())}")

        val totalDist = trips.sumOf { it.distanceKm.coerceAtLeast(0.0) }
        val totalDur = trips.sumOf { it.durationSeconds.coerceAtLeast(0L) }
        val totalFuel = trips.sumOf { it.estimatedFuelLiters.coerceAtLeast(0.0) }
        val totalKwh = trips.sumOf { it.estimatedEnergyKwh.coerceAtLeast(0.0) }
        val totalCost = trips.sumOf { it.estimatedCost.coerceAtLeast(0.0) }
        val peakSpeed = trips.maxOfOrNull { it.maxSpeedKmh } ?: 0.0
        val avgSpeed = if (totalDur > 0L && totalDist > 0.0) (totalDist / (totalDur / 3600.0)) else 0.0

        sb.appendLine("SUMMARY")
        sb.appendLine("- Trips: ${trips.size} | Total Dist: ${CockpitFormatters.formatDistance(totalDist, unitSystem, 1)}")
        sb.appendLine(
            "- Total Drive Time: ${CockpitFormatters.formatDuration(totalDur)} | " +
                "Avg: ${CockpitFormatters.formatSpeedWithUnit(avgSpeed, unitSystem, 0)} | " +
                "Peak: ${CockpitFormatters.formatSpeedWithUnit(peakSpeed, unitSystem, 0)}"
        )
        val energyUsed = when {
            totalFuel > 0.0 && totalKwh > 0.0 ->
                "${CockpitFormatters.formatVolume(totalFuel, unitSystem, 1)} + ${CockpitFormatters.formatEnergyKwh(totalKwh, 1)}"
            totalKwh > 0.0 || powertrain == PowertrainType.EV ->
                CockpitFormatters.formatEnergyKwh(totalKwh, 1)
            else ->
                CockpitFormatters.formatVolume(totalFuel, unitSystem, 1)
        }
        sb.appendLine("- Est. Energy Used: $energyUsed | Est. Total Cost: ${CockpitFormatters.formatCurrency(totalCost, currency)}")

        if (trips.isEmpty()) {
            sb.appendLine()
            sb.appendLine("No completed trips recorded yet.")
            return sb.toString().trim()
        }

        val sortedTrips = trips.sortedByDescending { it.createdAtMillis }
        val groupedByDate = sortedTrips.groupBy { dateFmt.format(Date(it.createdAtMillis)) }

        sb.appendLine()
        sb.appendLine("TRIPS BY DATE (${sortedTrips.size} total)")
        groupedByDate.forEach { (dateKey, dayTrips) ->
            val dayDist = dayTrips.sumOf { it.distanceKm }
            val dayCost = dayTrips.sumOf { it.estimatedCost }
            sb.appendLine(
                "[$dateKey] (${dayTrips.size} trips, ${CockpitFormatters.formatDistance(dayDist, unitSystem, 1)}, " +
                    "${CockpitFormatters.formatCurrency(dayCost, currency)})"
            )
            dayTrips.forEach { trip ->
                val timeStr = timeFmt.format(Date(trip.createdAtMillis))
                val distStr = CockpitFormatters.formatDistance(trip.distanceKm, unitSystem, 2)
                val durStr = CockpitFormatters.formatDuration(trip.durationSeconds)
                val avgStr = CockpitFormatters.formatSpeedWithUnit(trip.avgSpeedKmh, unitSystem, 0)
                val maxStr = CockpitFormatters.formatSpeedWithUnit(trip.maxSpeedKmh, unitSystem, 0)
                val burnStr = when {
                    trip.estimatedFuelLiters > 0.0 && trip.estimatedEnergyKwh > 0.0 ->
                        "${CockpitFormatters.formatVolume(trip.estimatedFuelLiters, unitSystem, 2)} + ${CockpitFormatters.formatEnergyKwh(trip.estimatedEnergyKwh, 1)}"
                    trip.estimatedEnergyKwh > 0.0 || powertrain == PowertrainType.EV ->
                        CockpitFormatters.formatEnergyKwh(trip.estimatedEnergyKwh, 2)
                    else ->
                        CockpitFormatters.formatVolume(trip.estimatedFuelLiters, unitSystem, 2)
                }
                val econStr = if (trip.distanceKm > 0.05) {
                    when {
                        trip.estimatedEnergyKwh > 0.0 && trip.estimatedFuelLiters <= 0.0 ->
                            CockpitFormatters.formatEvEconomy((trip.estimatedEnergyKwh / trip.distanceKm) * 100.0, unitSystem)
                        else ->
                            CockpitFormatters.formatEconomy((trip.estimatedFuelLiters / trip.distanceKm) * 100.0, unitSystem)
                    }
                } else "Short session"
                val costStr = CockpitFormatters.formatCurrency(trip.estimatedCost, currency)

                sb.appendLine(
                    "  * $timeStr | ${trip.title.ifBlank { "Drive Session" }} | $distStr ($durStr) | " +
                        "Avg $avgStr (Max $maxStr) | Used $burnStr ($econStr) | $costStr"
                )
            }
        }
        return sb.toString().trim()
    }

    fun buildTripsReportHtml(
        profile: VehicleProfile,
        trips: List<TripRecord>
    ): String {
        val tz = TimeZone.getTimeZone(profile.timezoneId.ifBlank { "Asia/Colombo" })
        val dateFmt = SimpleDateFormat("EEE, MMM dd, yyyy", Locale.ENGLISH).apply { timeZone = tz }
        val timeFmt = SimpleDateFormat("h:mm a", Locale.ENGLISH).apply { timeZone = tz }
        val unitSystem = profile.resolvedUnitSystem
        val powertrain = profile.resolvedPowertrain
        val currency = profile.currencySymbol.trim().ifBlank { "Rs." }
        val sortedTrips = trips.sortedByDescending { it.createdAtMillis }
        val groupedByDate = sortedTrips.groupBy { dateFmt.format(Date(it.createdAtMillis)) }

        val totalDist = trips.sumOf { it.distanceKm.coerceAtLeast(0.0) }
        val totalDur = trips.sumOf { it.durationSeconds.coerceAtLeast(0L) }
        val totalFuel = trips.sumOf { it.estimatedFuelLiters.coerceAtLeast(0.0) }
        val totalKwh = trips.sumOf { it.estimatedEnergyKwh.coerceAtLeast(0.0) }
        val totalCost = trips.sumOf { it.estimatedCost.coerceAtLeast(0.0) }
        val peakSpeed = trips.maxOfOrNull { it.maxSpeedKmh } ?: 0.0
        val avgSpeed = if (totalDur > 0L && totalDist > 0.0) (totalDist / (totalDur / 3600.0)) else 0.0

        val sectionsHtml = if (sortedTrips.isEmpty()) {
            """<div class="empty">No trips recorded yet.</div>"""
        } else {
            buildString {
                groupedByDate.forEach { (dateKey, dayTrips) ->
                    val dayDist = dayTrips.sumOf { it.distanceKm }
                    val dayCost = dayTrips.sumOf { it.estimatedCost }
                    append("""<section class="day-group">""")
                    append("""<div class="day-header"><span>${escapeHtml(dateKey)}</span><span>${dayTrips.size} trips · ${escapeHtml(CockpitFormatters.formatDistance(dayDist, unitSystem, 1))} · ${escapeHtml(CockpitFormatters.formatCurrency(dayCost, currency))}</span></div>""")
                    append("""<table><thead><tr><th>Time</th><th>Trip</th><th>Distance</th><th>Duration</th><th>Avg / Peak</th><th>Energy Used</th><th>Est. Cost</th></tr></thead><tbody>""")
                    dayTrips.forEach { trip ->
                        val burnStr = when {
                            trip.estimatedFuelLiters > 0.0 && trip.estimatedEnergyKwh > 0.0 ->
                                "${CockpitFormatters.formatVolume(trip.estimatedFuelLiters, unitSystem, 2)} + ${CockpitFormatters.formatEnergyKwh(trip.estimatedEnergyKwh, 1)}"
                            trip.estimatedEnergyKwh > 0.0 || powertrain == PowertrainType.EV ->
                                CockpitFormatters.formatEnergyKwh(trip.estimatedEnergyKwh, 2)
                            else ->
                                CockpitFormatters.formatVolume(trip.estimatedFuelLiters, unitSystem, 2)
                        }
                        append("<tr>")
                        append("<td>${escapeHtml(timeFmt.format(Date(trip.createdAtMillis)))}</td>")
                        append("<td><strong>${escapeHtml(trip.title.ifBlank { "Drive Session" })}</strong></td>")
                        append("<td>${escapeHtml(CockpitFormatters.formatDistance(trip.distanceKm, unitSystem, 2))}</td>")
                        append("<td>${escapeHtml(CockpitFormatters.formatDuration(trip.durationSeconds))}</td>")
                        append("<td>${escapeHtml(CockpitFormatters.formatSpeedWithUnit(trip.avgSpeedKmh, unitSystem, 0))} / ${escapeHtml(CockpitFormatters.formatSpeedWithUnit(trip.maxSpeedKmh, unitSystem, 0))}</td>")
                        append("<td>${escapeHtml(burnStr)}</td>")
                        append("<td><strong>${escapeHtml(CockpitFormatters.formatCurrency(trip.estimatedCost, currency))}</strong></td>")
                        append("</tr>")
                    }
                    append("""</tbody></table></section>""")
                }
            }
        }

        val energySummary = when {
            totalFuel > 0.0 && totalKwh > 0.0 ->
                "${CockpitFormatters.formatVolume(totalFuel, unitSystem, 1)} + ${CockpitFormatters.formatEnergyKwh(totalKwh, 1)}"
            totalKwh > 0.0 || powertrain == PowertrainType.EV ->
                CockpitFormatters.formatEnergyKwh(totalKwh, 1)
            else ->
                CockpitFormatters.formatVolume(totalFuel, unitSystem, 1)
        }

        val summaryCards = buildString {
            append("""<div class="kpi"><span class="k-label">Total Trips</span><span class="k-val">${trips.size}</span><span class="k-sub">${escapeHtml(CockpitFormatters.formatDuration(totalDur))} total</span></div>""")
            append("""<div class="kpi"><span class="k-label">Total Distance</span><span class="k-val">${escapeHtml(CockpitFormatters.formatDistance(totalDist, unitSystem, 1))}</span><span class="k-sub">Avg ${escapeHtml(CockpitFormatters.formatSpeedWithUnit(avgSpeed, unitSystem, 0))} · Peak ${escapeHtml(CockpitFormatters.formatSpeedWithUnit(peakSpeed, unitSystem, 0))}</span></div>""")
            append("""<div class="kpi"><span class="k-label">Energy Used</span><span class="k-val">${escapeHtml(energySummary)}</span><span class="k-sub">${escapeHtml(powertrain.label)}</span></div>""")
            append("""<div class="kpi"><span class="k-label">Est. Total Cost</span><span class="k-val">${escapeHtml(CockpitFormatters.formatCurrency(totalCost, currency))}</span><span class="k-sub">Saved locally in Room</span></div>""")
        }

        return wrapReportHtml(
            pageTitle = "ORYNTIQ ONE Trips Telemetry Report",
            subtitle = "${profile.vehicleName.ifBlank { "Vehicle" }} (${powertrain.label}) • Generated ${dateFmt.format(Date())} ${timeFmt.format(Date())}",
            summaryCardsHtml = summaryCards,
            bodySectionsHtml = sectionsHtml
        )
    }

    fun buildCombinedReportText(
        profile: VehicleProfile,
        trips: List<TripRecord>,
        logs: List<FuelLog>,
        analytics: FuelAnalytics
    ): String {
        val tz = TimeZone.getTimeZone(profile.timezoneId.ifBlank { "Asia/Colombo" })
        val dateFmt = SimpleDateFormat("EEE, MMM dd, yyyy", Locale.ENGLISH).apply { timeZone = tz }
        val timeFmt = SimpleDateFormat("h:mm a", Locale.ENGLISH).apply { timeZone = tz }
        val unitSystem = profile.resolvedUnitSystem
        val powertrain = profile.resolvedPowertrain
        val currency = profile.currencySymbol.trim().ifBlank { "Rs." }

        val sb = StringBuilder()
        sb.appendLine("========================================")
        sb.appendLine("ORYNTIQ ONE VEHICLE TELEMETRY REPORT")
        sb.appendLine("========================================")
        sb.appendLine("Vehicle: ${profile.vehicleName.ifBlank { "Vehicle" }} (${powertrain.label})")
        sb.appendLine("Generated: ${dateFmt.format(Date())} ${timeFmt.format(Date())}")
        sb.appendLine(
            "Odometer: ${CockpitFormatters.formatDistance(profile.odometerKm, unitSystem, 0)} | " +
                "Est. Range: ${CockpitFormatters.formatDistance(analytics.estimatedRangeKm, unitSystem, 0)}"
        )
        sb.appendLine()

        val totalDist = trips.sumOf { it.distanceKm.coerceAtLeast(0.0) }
        val totalDur = trips.sumOf { it.durationSeconds.coerceAtLeast(0L) }
        val peakSpeed = trips.maxOfOrNull { it.maxSpeedKmh.coerceAtLeast(0.0) } ?: 0.0
        val avgSpeed = if (totalDur > 0L && totalDist > 0.0) (totalDist / (totalDur / 3600.0)).coerceIn(0.0, 400.0) else 0.0
        val totalFuelBurn = trips.sumOf { it.estimatedFuelLiters.coerceAtLeast(0.0) }
        val totalEnergyKwh = trips.sumOf { it.estimatedEnergyKwh.coerceAtLeast(0.0) }
        val totalTripCost = trips.sumOf { it.estimatedCost.coerceAtLeast(0.0) }

        sb.appendLine("[TRIP SUMMARY REPORT]")
        sb.appendLine("• Recorded Trips: ${trips.size}")
        sb.appendLine("• Total Distance: ${CockpitFormatters.formatDistance(totalDist, unitSystem, 1)}")
        sb.appendLine("• Driving Time: ${CockpitFormatters.formatDuration(totalDur)}")
        sb.appendLine("• Avg / Peak Speed: ${CockpitFormatters.formatSpeedWithUnit(avgSpeed, unitSystem, 0)} / ${CockpitFormatters.formatSpeedWithUnit(peakSpeed, unitSystem, 0)}")
        val tripBurnSummary = when {
            totalFuelBurn > 0.0 && totalEnergyKwh > 0.0 ->
                "${CockpitFormatters.formatVolume(totalFuelBurn, unitSystem, 1)} + ${CockpitFormatters.formatEnergyKwh(totalEnergyKwh, 1)}"
            totalEnergyKwh > 0.0 || powertrain == PowertrainType.EV ->
                CockpitFormatters.formatEnergyKwh(totalEnergyKwh, 1)
            else ->
                CockpitFormatters.formatVolume(totalFuelBurn, unitSystem, 1)
        }
        sb.appendLine("• Energy Used: $tripBurnSummary")
        sb.appendLine("• Est. Trip Cost: ${CockpitFormatters.formatCurrency(totalTripCost, currency)}")
        sb.appendLine()

        val fuelLogsCount = logs.count { it.resolvedEnergyCategory == EnergyCategory.FUEL }
        val evLogsCount = logs.count { it.resolvedEnergyCategory == EnergyCategory.EV_CHARGE }
        val totalSpend = logs.sumOf { it.totalCost }

        sb.appendLine("[FUEL & ENERGY REPORT]")
        if (powertrain != PowertrainType.EV) {
            val tankPct = (analytics.tankPercentage * 100f).roundToInt()
            sb.appendLine(
                "• Fuel Tank: ${CockpitFormatters.formatVolume(analytics.remainingFuelLiters, unitSystem, 1)} / " +
                    "${CockpitFormatters.formatVolume(profile.tankCapacityLiters, unitSystem, 0)} ($tankPct%)"
            )
            sb.appendLine(
                "• Fuel Logged ($fuelLogsCount): ${CockpitFormatters.formatVolume(analytics.totalLitersLogged, unitSystem, 1)} | " +
                    "Avg: ${CockpitFormatters.formatEconomy(analytics.effectiveLPer100Km, unitSystem)}"
            )
        }
        if (powertrain != PowertrainType.FUEL) {
            val battPct = (analytics.batteryPercentage * 100f).roundToInt()
            sb.appendLine(
                "• EV Battery: ${CockpitFormatters.formatEnergyKwh(analytics.remainingBatteryKwh, 1)} / " +
                    "${CockpitFormatters.formatEnergyKwh(profile.batteryCapacityKwh, 0)} ($battPct%)"
            )
            sb.appendLine(
                "• EV Charged ($evLogsCount): ${CockpitFormatters.formatEnergyKwh(analytics.totalKwhLogged, 1)} | " +
                    "Avg: ${CockpitFormatters.formatEvEconomy(analytics.effectiveKwhPer100Km, unitSystem)}"
            )
        }
        sb.appendLine("• Total Energy Spend: ${CockpitFormatters.formatCurrency(totalSpend, currency)}")
        sb.appendLine()

        if (trips.isNotEmpty()) {
            sb.appendLine("[RECENT TRIPS]")
            trips.sortedByDescending { it.createdAtMillis }.take(4).forEachIndexed { idx, trip ->
                val tripDate = SimpleDateFormat("MMM dd, h:mm a", Locale.ENGLISH).apply { timeZone = tz }.format(Date(trip.createdAtMillis))
                sb.appendLine("${idx + 1}. ${trip.title.ifBlank { "Trip" }} ($tripDate)")
                sb.appendLine("   ${CockpitFormatters.formatDistance(trip.distanceKm, unitSystem, 1)} in ${CockpitFormatters.formatDuration(trip.durationSeconds)} | Avg: ${CockpitFormatters.formatSpeedWithUnit(trip.avgSpeedKmh, unitSystem, 0)} | ${CockpitFormatters.formatCurrency(trip.estimatedCost, currency)}")
            }
            sb.appendLine()
        }

        if (logs.isNotEmpty()) {
            sb.appendLine("[RECENT FILL-UPS]")
            logs.sortedByDescending { it.createdAtMillis }.take(3).forEachIndexed { idx, log ->
                val logDate = SimpleDateFormat("MMM dd", Locale.ENGLISH).apply { timeZone = tz }.format(Date(log.createdAtMillis))
                val volStr = if (log.resolvedEnergyCategory == EnergyCategory.EV_CHARGE) {
                    CockpitFormatters.formatEnergyKwh(log.quantityAdded, 1)
                } else {
                    CockpitFormatters.formatVolume(log.quantityAdded, unitSystem, 1)
                }
                sb.appendLine("${idx + 1}. $logDate (${log.stationName.ifBlank { "Station" }}): $volStr -> ${CockpitFormatters.formatCurrency(log.totalCost, currency)}")
            }
            sb.appendLine()
        }

        sb.appendLine("========================================")
        sb.appendLine("ORYNTIQ ONE Telemetry • Saved locally in Room")
        return sb.toString()
    }

    fun buildCombinedReportHtml(
        profile: VehicleProfile,
        trips: List<TripRecord>,
        logs: List<FuelLog>,
        analytics: FuelAnalytics
    ): String {
        val tz = TimeZone.getTimeZone(profile.timezoneId.ifBlank { "Asia/Colombo" })
        val dateFmt = SimpleDateFormat("EEE, MMM dd, yyyy", Locale.ENGLISH).apply { timeZone = tz }
        val timeFmt = SimpleDateFormat("h:mm a", Locale.ENGLISH).apply { timeZone = tz }
        val unitSystem = profile.resolvedUnitSystem
        val powertrain = profile.resolvedPowertrain
        val currency = profile.currencySymbol.trim().ifBlank { "Rs." }

        val totalDist = trips.sumOf { it.distanceKm.coerceAtLeast(0.0) }
        val totalDur = trips.sumOf { it.durationSeconds.coerceAtLeast(0L) }
        val peakSpeed = trips.maxOfOrNull { it.maxSpeedKmh.coerceAtLeast(0.0) } ?: 0.0
        val avgSpeed = if (totalDur > 0L && totalDist > 0.0) (totalDist / (totalDur / 3600.0)).coerceIn(0.0, 400.0) else 0.0
        val totalFuelBurn = trips.sumOf { it.estimatedFuelLiters.coerceAtLeast(0.0) }
        val totalEnergyKwh = trips.sumOf { it.estimatedEnergyKwh.coerceAtLeast(0.0) }
        val totalTripCost = trips.sumOf { it.estimatedCost.coerceAtLeast(0.0) }
        val totalSpend = logs.sumOf { it.totalCost }

        val energySummary = when {
            totalFuelBurn > 0.0 && totalEnergyKwh > 0.0 ->
                "${CockpitFormatters.formatVolume(totalFuelBurn, unitSystem, 1)} + ${CockpitFormatters.formatEnergyKwh(totalEnergyKwh, 1)}"
            totalEnergyKwh > 0.0 || powertrain == PowertrainType.EV ->
                CockpitFormatters.formatEnergyKwh(totalEnergyKwh, 1)
            else ->
                CockpitFormatters.formatVolume(totalFuelBurn, unitSystem, 1)
        }

        val summaryCards = buildString {
            append("""<div class="kpi"><span class="k-label">Total Trips</span><span class="k-val">${trips.size}</span><span class="k-sub">${escapeHtml(CockpitFormatters.formatDuration(totalDur))} driving</span></div>""")
            append("""<div class="kpi"><span class="k-label">Distance &amp; Speed</span><span class="k-val">${escapeHtml(CockpitFormatters.formatDistance(totalDist, unitSystem, 1))}</span><span class="k-sub">Avg ${escapeHtml(CockpitFormatters.formatSpeedWithUnit(avgSpeed, unitSystem, 0))} · Peak ${escapeHtml(CockpitFormatters.formatSpeedWithUnit(peakSpeed, unitSystem, 0))}</span></div>""")
            append("""<div class="kpi"><span class="k-label">Trip Energy</span><span class="k-val">${escapeHtml(energySummary)}</span><span class="k-sub">${escapeHtml(CockpitFormatters.formatCurrency(totalTripCost, currency))} est. cost</span></div>""")
            val tankOrBatt = if (powertrain == PowertrainType.EV) {
                "${(analytics.batteryPercentage * 100f).roundToInt()}% EV Battery"
            } else {
                "${(analytics.tankPercentage * 100f).roundToInt()}% Fuel Tank"
            }
            append("""<div class="kpi"><span class="k-label">Fuel &amp; Energy</span><span class="k-val">${escapeHtml(tankOrBatt)}</span><span class="k-sub">${escapeHtml(CockpitFormatters.formatCurrency(totalSpend, currency))} logged spend</span></div>""")
        }

        val bodyHtml = buildString {
            append("""<section class="day-group">""")
            append("""<div class="day-header"><span>Trip Sessions (${trips.size} total)</span><span>${escapeHtml(CockpitFormatters.formatDistance(totalDist, unitSystem, 1))} driven</span></div>""")
            if (trips.isEmpty()) {
                append("""<div class="empty">No trips recorded yet.</div>""")
            } else {
                append("""<table><thead><tr><th>Date/Time</th><th>Trip</th><th>Distance</th><th>Duration</th><th>Avg / Peak</th><th>Cost</th></tr></thead><tbody>""")
                trips.sortedByDescending { it.createdAtMillis }.take(10).forEach { trip ->
                    append("<tr>")
                    append("<td>${escapeHtml(dateFmt.format(Date(trip.createdAtMillis)))} ${escapeHtml(timeFmt.format(Date(trip.createdAtMillis)))}</td>")
                    append("<td><strong>${escapeHtml(trip.title.ifBlank { "Trip Session" })}</strong></td>")
                    append("<td>${escapeHtml(CockpitFormatters.formatDistance(trip.distanceKm, unitSystem, 1))}</td>")
                    append("<td>${escapeHtml(CockpitFormatters.formatDuration(trip.durationSeconds))}</td>")
                    append("<td>${escapeHtml(CockpitFormatters.formatSpeedWithUnit(trip.avgSpeedKmh, unitSystem, 0))} / ${escapeHtml(CockpitFormatters.formatSpeedWithUnit(trip.maxSpeedKmh, unitSystem, 0))}</td>")
                    append("<td><strong>${escapeHtml(CockpitFormatters.formatCurrency(trip.estimatedCost, currency))}</strong></td>")
                    append("</tr>")
                }
                append("""</tbody></table>""")
            }
            append("""</section>""")

            append("""<section class="day-group">""")
            append("""<div class="day-header"><span>Fuel &amp; Charging Fill-Ups (${logs.size} total)</span><span>${escapeHtml(CockpitFormatters.formatCurrency(totalSpend, currency))} logged</span></div>""")
            if (logs.isEmpty()) {
                append("""<div class="empty">No fuel logs recorded yet.</div>""")
            } else {
                append("""<table><thead><tr><th>Date</th><th>Station</th><th>Volume</th><th>Unit Price</th><th>Total Cost</th></tr></thead><tbody>""")
                logs.sortedByDescending { it.createdAtMillis }.take(10).forEach { log ->
                    val volStr = if (log.resolvedEnergyCategory == EnergyCategory.EV_CHARGE) {
                        CockpitFormatters.formatEnergyKwh(log.quantityAdded, 1)
                    } else {
                        CockpitFormatters.formatVolume(log.quantityAdded, unitSystem, 1)
                    }
                    append("<tr>")
                    append("<td>${escapeHtml(dateFmt.format(Date(log.createdAtMillis)))}</td>")
                    append("<td><strong>${escapeHtml(log.stationName.ifBlank { "Station" })}</strong></td>")
                    append("<td>${escapeHtml(volStr)}</td>")
                    append("<td>${escapeHtml(CockpitFormatters.formatCurrency(log.pricePerLiter, currency))}</td>")
                    append("<td><strong>${escapeHtml(CockpitFormatters.formatCurrency(log.totalCost, currency))}</strong></td>")
                    append("</tr>")
                }
                append("""</tbody></table>""")
            }
            append("""</section>""")
        }

        return wrapReportHtml(
            pageTitle = "ORYNTIQ ONE Complete Telemetry Report",
            subtitle = "${profile.vehicleName.ifBlank { "Vehicle" }} (${powertrain.label}) • Generated ${dateFmt.format(Date())} ${timeFmt.format(Date())}",
            summaryCardsHtml = summaryCards,
            bodySectionsHtml = bodyHtml
        )
    }

    private fun wrapReportHtml(
        pageTitle: String,
        subtitle: String,
        summaryCardsHtml: String,
        bodySectionsHtml: String
    ): String {
        return """
            <!DOCTYPE html>
            <html lang="en">
            <head>
              <meta charset="utf-8" />
              <meta name="viewport" content="width=device-width, initial-scale=1.0" />
              <title>${escapeHtml(pageTitle)}</title>
              <style>
                :root { color-scheme: dark light; }
                * { box-sizing: border-box; margin: 0; padding: 0; }
                body {
                  font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, sans-serif;
                  background: #0b101b;
                  color: #e2e8f0;
                  padding: 20px 14px 40px;
                  line-height: 1.45;
                }
                .wrap { max-width: 920px; margin: 0 auto; }
                .hero {
                  background: linear-gradient(135deg, #162238, #0f172a);
                  border: 1px solid rgba(56, 189, 248, 0.35);
                  border-radius: 16px;
                  padding: 18px 20px;
                  display: flex;
                  flex-wrap: wrap;
                  align-items: center;
                  justify-content: space-between;
                  gap: 12px;
                  margin-bottom: 16px;
                }
                .hero h1 { font-size: 1.28rem; color: #f8fafc; margin-bottom: 4px; }
                .hero p { font-size: 0.85rem; color: #94a3b8; }
                .actions { display: flex; gap: 8px; flex-wrap: wrap; }
                .btn {
                  display: inline-block;
                  padding: 10px 14px;
                  border-radius: 10px;
                  font-weight: 700;
                  font-size: 0.85rem;
                  text-decoration: none;
                  cursor: pointer;
                  border: none;
                }
                .btn-primary { background: #f97316; color: #0b101b; }
                .btn-secondary { background: #1e293b; color: #e2e8f0; border: 1px solid #334155; }
                .kpis {
                  display: grid;
                  grid-template-columns: repeat(auto-fit, minmax(175px, 1fr));
                  gap: 10px;
                  margin-bottom: 18px;
                }
                .kpi {
                  background: #111827;
                  border: 1px solid #1f2937;
                  border-radius: 12px;
                  padding: 12px 14px;
                  display: flex;
                  flex-direction: column;
                  gap: 3px;
                }
                .k-label { font-size: 0.72rem; text-transform: uppercase; letter-spacing: 0.05em; color: #94a3b8; font-weight: 700; }
                .k-val { font-size: 1.15rem; font-weight: 800; color: #38bdf8; }
                .k-sub { font-size: 0.78rem; color: #cbd5e1; }
                .day-group {
                  background: #111827;
                  border: 1px solid #1f2937;
                  border-radius: 14px;
                  margin-bottom: 14px;
                  overflow-x: auto;
                }
                .day-header {
                  background: #162033;
                  padding: 10px 14px;
                  display: flex;
                  justify-content: space-between;
                  align-items: center;
                  font-weight: 700;
                  font-size: 0.9rem;
                  color: #f8fafc;
                  border-bottom: 1px solid #1f2937;
                }
                table { width: 100%; border-collapse: collapse; min-width: 600px; font-size: 0.84rem; }
                th, td { text-align: left; padding: 9px 12px; border-bottom: 1px solid #1e293b; }
                th { font-size: 0.72rem; text-transform: uppercase; letter-spacing: 0.04em; color: #94a3b8; background: #0f172a; }
                tr:last-child td { border-bottom: none; }
                .note { font-size: 0.75rem; color: #94a3b8; margin-top: 2px; }
                .empty { background: #111827; padding: 24px; border-radius: 12px; text-align: center; color: #94a3b8; }
                @media print {
                  body { background: #ffffff; color: #0f172a; padding: 0; }
                  .actions { display: none; }
                  .hero, .kpi, .day-group { background: #ffffff; border-color: #cbd5e1; color: #0f172a; }
                  .day-header, th { background: #f1f5f9; color: #0f172a; }
                  .k-val { color: #0369a1; }
                }
              </style>
            </head>
            <body>
              <div class="wrap">
                <header class="hero">
                  <div>
                    <h1>${escapeHtml(pageTitle)}</h1>
                    <p>${escapeHtml(subtitle)}</p>
                  </div>
                  <div class="actions">
                    <a class="btn btn-primary" href="/report.pdf" download>Download PDF Report</a>
                    <button class="btn btn-secondary" onclick="window.print()">Print / Save PDF</button>
                  </div>
                </header>
                <div class="kpis">$summaryCardsHtml</div>
                $bodySectionsHtml
              </div>
            </body>
            </html>
        """.trimIndent()
    }

    fun generatePdfReportBytes(
        reportTitle: String,
        subtitle: String,
        reportText: String
    ): ByteArray {
        val nativeAttempt = runCatching {
            val doc = PdfDocument()
            try {
                val pageWidth = 595
                val pageHeight = 842
                val marginX = 36f
                val contentWidth = pageWidth - marginX * 2

                val headerBgPaint = Paint().apply { color = AndroidColor.rgb(15, 23, 42) }
                val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = AndroidColor.WHITE
                    textSize = 16f
                    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                }
                val subtitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = AndroidColor.rgb(148, 163, 184)
                    textSize = 9.5f
                }
                val sectionPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = AndroidColor.rgb(194, 65, 12)
                    textSize = 10.5f
                    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                }
                val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = AndroidColor.rgb(30, 41, 59)
                    textSize = 9.2f
                    typeface = Typeface.MONOSPACE
                }
                val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = AndroidColor.rgb(100, 116, 139)
                    textSize = 8.5f
                }

                val wrappedLines = wrapLinesForPdf(reportText)
                var pageNum = 1
                var lineIdx = 0
                while (lineIdx < wrappedLines.size || pageNum == 1) {
                    val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create()
                    val page = doc.startPage(pageInfo)
                    val canvas: Canvas = page.canvas

                    canvas.drawRect(0f, 0f, pageWidth.toFloat(), 66f, headerBgPaint)
                    canvas.drawText(reportTitle.take(64), marginX, 29f, titlePaint)
                    canvas.drawText(subtitle.take(92), marginX, 48f, subtitlePaint)

                    var y = 92f
                    val bottomLimit = pageHeight - 44f
                    while (lineIdx < wrappedLines.size && y < bottomLimit) {
                        val (isHeading, txt) = wrappedLines[lineIdx]
                        if (txt.isEmpty()) {
                            y += 8f
                        } else {
                            val paint = if (isHeading) sectionPaint else bodyPaint
                            canvas.drawText(txt, marginX, y, paint)
                            y += if (isHeading) 15f else 13f
                        }
                        lineIdx++
                    }

                    canvas.drawText(
                        "ORYNTIQ ONE Cockpit Report  •  Page $pageNum  •  Width ${contentWidth.toInt()}pt",
                        marginX,
                        pageHeight - 20f,
                        footerPaint
                    )
                    doc.finishPage(page)
                    pageNum++
                    if (lineIdx >= wrappedLines.size) break
                }

                val bos = ByteArrayOutputStream()
                doc.writeTo(bos)
                val out = bos.toByteArray()
                check(out.isNotEmpty()) { "Empty native PdfDocument output" }
                out
            } finally {
                runCatching { doc.close() }
            }
        }
        return nativeAttempt.getOrElse {
            buildMinimalPdf14Bytes(reportTitle, subtitle, reportText)
        }
    }

    private fun wrapLinesForPdf(reportText: String): List<Pair<Boolean, String>> {
        val wrappedLines = mutableListOf<Pair<Boolean, String>>()
        reportText.lines().forEach { rawLine ->
            val isHeading = rawLine.startsWith("[") || rawLine == "SUMMARY" ||
                rawLine.startsWith("LOGS BY DATE") || rawLine.startsWith("TRIPS BY DATE")
            val trimmed = rawLine.trimEnd()
            if (trimmed.isEmpty()) {
                wrappedLines.add(false to "")
            } else {
                var idx = 0
                val maxCharsPerLine = 84
                while (idx < trimmed.length) {
                    val end = (idx + maxCharsPerLine).coerceAtMost(trimmed.length)
                    wrappedLines.add(isHeading to trimmed.substring(idx, end))
                    idx = end
                }
            }
        }
        return wrappedLines
    }

    private fun escapePdfString(text: String): String = buildString(text.length) {
        for (ch in text) {
            when (ch) {
                '\\' -> append("\\\\")
                '(' -> append("\\(")
                ')' -> append("\\)")
                in '\u0020'..'\u007E' -> append(ch)
                else -> append(' ')
            }
        }
    }

    private fun buildMinimalPdf14Bytes(
        reportTitle: String,
        subtitle: String,
        reportText: String
    ): ByteArray {
        val lines = buildList {
            add(reportTitle.take(84))
            add(subtitle.take(84))
            add("")
            wrapLinesForPdf(reportText).take(46).forEach { (_, line) -> add(line) }
        }
        val streamContent = buildString {
            appendLine("BT")
            appendLine("/F1 10 Tf")
            appendLine("36 800 Td")
            appendLine("13 TL")
            lines.forEachIndexed { idx, line ->
                if (idx > 0) appendLine("T*")
                appendLine("(${escapePdfString(line)}) Tj")
            }
            appendLine("ET")
        }.toByteArray(StandardCharsets.US_ASCII)

        val objects = listOf(
            "1 0 obj\n<< /Type /Catalog /Pages 2 0 R >>\nendobj\n",
            "2 0 obj\n<< /Type /Pages /Kids [3 0 R] /Count 1 >>\nendobj\n",
            "3 0 obj\n<< /Type /Page /Parent 2 0 R /MediaBox [0 0 595 842] /Resources << /Font << /F1 4 0 R >> >> /Contents 5 0 R >>\nendobj\n",
            "4 0 obj\n<< /Type /Font /Subtype /Type1 /BaseFont /Courier >>\nendobj\n",
            "5 0 obj\n<< /Length ${streamContent.size} >>\nstream\n${String(streamContent, StandardCharsets.US_ASCII)}endstream\nendobj\n"
        )

        val bos = ByteArrayOutputStream()
        fun writeAscii(s: String) = bos.write(s.toByteArray(StandardCharsets.US_ASCII))
        writeAscii("%PDF-1.4\n")
        val offsets = mutableListOf(0)
        objects.forEach { obj ->
            offsets.add(bos.size())
            writeAscii(obj)
        }
        val xrefStart = bos.size()
        writeAscii("xref\n0 ${offsets.size}\n")
        writeAscii("0000000000 65535 f \n")
        for (i in 1 until offsets.size) {
            writeAscii(String.format(Locale.US, "%010d 00000 n \n", offsets[i]))
        }
        writeAscii("trailer\n<< /Size ${offsets.size} /Root 1 0 R >>\nstartxref\n$xrefStart\n%%EOF\n")
        return bos.toByteArray()
    }

    fun writeReportFiles(
        context: Context,
        baseFileName: String,
        htmlContent: String,
        pdfBytes: ByteArray
    ): Pair<File, File> {
        val dir = File(context.cacheDir, "reports").apply { mkdirs() }
        val safeBase = baseFileName.replace(Regex("[^A-Za-z0-9_-]"), "_").ifBlank { "oryntiq_one_report" }
        val htmlFile = File(dir, "$safeBase.html")
        val pdfFile = File(dir, "$safeBase.pdf")
        htmlFile.writeText(htmlContent, StandardCharsets.UTF_8)
        pdfFile.writeBytes(pdfBytes)
        return htmlFile to pdfFile
    }

    fun compactReportForQr(fullReport: String, maxChars: Int = 1450): String {
        if (fullReport.length <= maxChars) return fullReport
        val lines = fullReport.lines()
        val footer = "\n... (Older entries trimmed for QR scan. Tap Share Report in app for full log.)"
        val limit = (maxChars - footer.length).coerceAtLeast(250)
        val out = StringBuilder()
        for (line in lines) {
            if (out.length + line.length + 1 > limit) break
            if (out.isNotEmpty()) out.append('\n')
            out.append(line)
        }
        out.append(footer)
        return out.toString()
    }

    fun generateQrBitmapForUrl(url: String, sizePx: Int = 640): Bitmap? {
        val safeUrl = url.trim().ifBlank { return null }
        return encodeQrMatrix(safeUrl, sizePx, ErrorCorrectionLevel.M)
    }

    fun generateQrCodeBitmap(content: String, sizePx: Int = 640): Bitmap? {
        val safeContent = compactReportForQr(content).ifBlank { "ORYNTIQ ONE Empty Report" }
        return encodeQrMatrix(safeContent, sizePx, ErrorCorrectionLevel.L)
    }

    private fun encodeQrMatrix(
        payload: String,
        sizePx: Int,
        correctionLevel: ErrorCorrectionLevel
    ): Bitmap? {
        return runCatching {
            val hints = mapOf(
                EncodeHintType.CHARACTER_SET to "UTF-8",
                EncodeHintType.ERROR_CORRECTION to correctionLevel,
                EncodeHintType.MARGIN to 2
            )
            val matrix = QRCodeWriter().encode(payload, BarcodeFormat.QR_CODE, sizePx, sizePx, hints)
            val w = matrix.width
            val h = matrix.height
            val pixels = IntArray(w * h)
            for (y in 0 until h) {
                val offset = y * w
                for (x in 0 until w) {
                    pixels[offset + x] = if (matrix.get(x, y)) AndroidColor.BLACK else AndroidColor.WHITE
                }
            }
            Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888).apply {
                setPixels(pixels, 0, w, 0, 0, w, h)
            }
        }.getOrNull()
    }

    fun shareFileReport(
        context: Context,
        file: File,
        mimeType: String,
        subject: String
    ): String? {
        return runCatching {
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = mimeType
                putExtra(Intent.EXTRA_SUBJECT, subject)
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(
                Intent.createChooser(intent, subject).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
            null
        }.getOrElse { "Unable to share ${file.name} on this head unit." }
    }

    fun openFileReport(
        context: Context,
        file: File,
        mimeType: String
    ): String? {
        return runCatching {
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, mimeType)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            null
        }.getOrElse { "No compatible viewer app found for ${file.name}." }
    }

    fun openLocalBrowserUrl(context: Context, url: String): String? {
        return runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            null
        }.getOrElse { "No browser app available to open $url." }
    }

    fun shareTextReport(context: Context, subject: String, reportText: String): String? {
        return runCatching {
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, subject)
                putExtra(Intent.EXTRA_TEXT, reportText)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(Intent.createChooser(intent, subject).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            null
        }.getOrElse { "No share target app available on this unit." }
    }
}

enum class QrReportType(val label: String) {
    COMBINED("Full (Trips + Fuel)"),
    FUEL("Fuel & Energy"),
    TRIPS("Trip Summary")
}

private enum class QrPayloadMode {
    OFFLINE_REPORT,
    LAN_URL
}

@Composable
fun QrReportExportDialog(
    title: String,
    subtitle: String,
    fileBaseName: String,
    fullReportText: String,
    htmlReport: String,
    profile: VehicleProfile? = null,
    trips: List<TripRecord> = emptyList(),
    fuelLogs: List<FuelLog> = emptyList(),
    analytics: FuelAnalytics? = null,
    initialReportType: QrReportType = QrReportType.COMBINED,
    onDismiss: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val lookSpec = LocalCockpitLookSpec.current
    val config = LocalConfiguration.current
    val isLandscape = config.screenWidthDp > config.screenHeightDp

    val hasMultiReports = profile != null && analytics != null
    var selectedReportType by remember { mutableStateOf(initialReportType) }

    val activeReportText = remember(selectedReportType, fullReportText, profile, trips, fuelLogs, analytics) {
        if (profile == null || analytics == null) {
            fullReportText
        } else {
            when (selectedReportType) {
                QrReportType.COMBINED -> QrReportExporter.buildCombinedReportText(profile, trips, fuelLogs, analytics)
                QrReportType.FUEL -> QrReportExporter.buildFuelReportText(profile, fuelLogs, analytics)
                QrReportType.TRIPS -> QrReportExporter.buildTripsReportText(profile, trips)
            }
        }
    }

    val activeReportHtml = remember(selectedReportType, htmlReport, profile, trips, fuelLogs, analytics) {
        if (profile == null || analytics == null) {
            htmlReport
        } else {
            when (selectedReportType) {
                QrReportType.COMBINED -> QrReportExporter.buildCombinedReportHtml(profile, trips, fuelLogs, analytics)
                QrReportType.FUEL -> QrReportExporter.buildFuelReportHtml(profile, fuelLogs, analytics)
                QrReportType.TRIPS -> QrReportExporter.buildTripsReportHtml(profile, trips)
            }
        }
    }

    val activeTitle = remember(selectedReportType, title, hasMultiReports) {
        if (!hasMultiReports) title else when (selectedReportType) {
            QrReportType.COMBINED -> "Vehicle Telemetry Report"
            QrReportType.FUEL -> "Fuel & Energy Report"
            QrReportType.TRIPS -> "Trip Summary Report"
        }
    }

    var isPreparing by remember { mutableStateOf(true) }
    var serverHandle by remember { mutableStateOf<ReportServerHandle?>(null) }
    var serverHolder by remember { mutableStateOf<QrReportServerHolder?>(null) }
    var urlQrBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var offlineQrBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var generatedFiles by remember { mutableStateOf<Pair<File, File>?>(null) }
    var selectedMode by remember { mutableStateOf(QrPayloadMode.OFFLINE_REPORT) }

    LaunchedEffect(activeTitle, subtitle, fileBaseName, activeReportText, activeReportHtml) {
        isPreparing = true
        val prevHolder = serverHolder
        serverHolder = null
        prevHolder?.let { holder ->
            withContext(Dispatchers.IO) { holder.instance.stop() }
        }

        val prep = withContext(Dispatchers.IO) {
            val htmlBytes = activeReportHtml.toByteArray(StandardCharsets.UTF_8)
            val pdfBytes = QrReportExporter.generatePdfReportBytes(
                reportTitle = activeTitle,
                subtitle = subtitle,
                reportText = activeReportText
            )
            val files = runCatching {
                QrReportExporter.writeReportFiles(context, fileBaseName, activeReportHtml, pdfBytes)
            }.getOrNull()

            val server = QrReportServerHolder(
                QrLocalReportServer(
                    htmlProvider = { htmlBytes },
                    pdfProvider = { pdfBytes },
                    pdfFilename = "$fileBaseName.pdf"
                )
            )
            val handle = server.instance.start()
            val offlineBmp = QrReportExporter.generateQrCodeBitmap(activeReportText)
            val urlBmp = if (handle != null && handle.isLanReachable) {
                QrReportExporter.generateQrBitmapForUrl(handle.reportUrl)
            } else {
                handle?.localReportUrl?.let { QrReportExporter.generateQrBitmapForUrl(it) }
            }
            PreparedQrReport(
                files = files,
                holder = server,
                handle = handle,
                urlQrBitmap = urlBmp,
                offlineQrBitmap = offlineBmp
            )
        }

        generatedFiles = prep.files
        serverHolder = prep.holder
        serverHandle = prep.handle
        urlQrBitmap = prep.urlQrBitmap
        offlineQrBitmap = prep.offlineQrBitmap
        // CRITICAL: Always default to OFFLINE_REPORT so the QR code embeds the generated report directly!
        selectedMode = QrPayloadMode.OFFLINE_REPORT
        isPreparing = false
    }

    DisposableEffect(Unit) {
        onDispose {
            serverHolder?.instance?.stop()
            serverHolder = null
        }
    }

    val activeQrBitmap = when (selectedMode) {
        QrPayloadMode.LAN_URL -> urlQrBitmap ?: offlineQrBitmap
        QrPayloadMode.OFFLINE_REPORT -> offlineQrBitmap ?: urlQrBitmap
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainer,
            shape = RoundedCornerShape(lookSpec.cardCornerRadius),
            border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
            modifier = Modifier
                .fillMaxWidth(if (isLandscape) 0.90f else 0.95f)
                .widthIn(max = 880.dp)
                .padding(8.dp)
                .testTag("qr_report_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.QrCode2,
                            contentDescription = "QR Report",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                        Column {
                            Text(
                                text = activeTitle,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Scan this QR with any phone camera to view the generated report directly on your device",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    serverHandle?.let { handle ->
                        Surface(
                            color = if (handle.isLanReachable) EmeraldEco.copy(alpha = 0.16f)
                            else MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(50)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Wifi,
                                    contentDescription = null,
                                    tint = if (handle.isLanReachable) EmeraldEco else MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = if (handle.isLanReachable) "LAN Live" else "Offline QR",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (handle.isLanReachable) EmeraldEco else MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }
                    }
                }

                if (hasMultiReports) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        QrReportType.entries.forEach { rType ->
                            FilterChip(
                                selected = selectedReportType == rType,
                                onClick = { selectedReportType = rType },
                                label = { Text(rType.label, maxLines = 1) },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("qr_report_type_${rType.name.lowercase()}")
                            )
                        }
                    }
                }

                if (isLandscape) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 264.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        QrBitmapFrame(
                            qrBitmap = activeQrBitmap,
                            isPreparing = isPreparing,
                            modifier = Modifier.size(216.dp)
                        )
                        ReportDetailsColumn(
                            serverHandle = serverHandle,
                            selectedMode = selectedMode,
                            onSelectMode = { selectedMode = it },
                            fullReportText = activeReportText,
                            modifier = Modifier
                                .weight(1f)
                                .height(226.dp)
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        QrBitmapFrame(
                            qrBitmap = activeQrBitmap,
                            isPreparing = isPreparing,
                            modifier = Modifier.size(205.dp)
                        )
                        ReportDetailsColumn(
                            serverHandle = serverHandle,
                            selectedMode = selectedMode,
                            onSelectMode = { selectedMode = it },
                            fullReportText = activeReportText,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 140.dp, max = 230.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(lookSpec.buttonCornerRadius),
                        contentPadding = PaddingValues(horizontal = 10.dp),
                        modifier = Modifier
                            .weight(0.75f)
                            .height(48.dp)
                            .minimumInteractiveComponentSize()
                            .testTag("qr_report_close_button")
                    ) {
                        Text("Close", maxLines = 1)
                    }
                    FilledTonalButton(
                        enabled = !isPreparing,
                        onClick = {
                            val localUrl = serverHandle?.localReportUrl
                            val browserErr = if (!localUrl.isNullOrBlank()) {
                                QrReportExporter.openLocalBrowserUrl(context, localUrl)
                            } else {
                                "pending"
                            }
                            if (browserErr != null) {
                                val htmlFile = generatedFiles?.first
                                if (htmlFile != null) {
                                    QrReportExporter.openFileReport(context, htmlFile, "text/html")?.let(onShowMessage)
                                } else {
                                    onShowMessage("HTML report is still preparing.")
                                }
                            }
                        },
                        shape = RoundedCornerShape(lookSpec.buttonCornerRadius),
                        contentPadding = PaddingValues(horizontal = 10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .minimumInteractiveComponentSize()
                            .testTag("qr_report_open_html_button")
                    ) {
                        Icon(Icons.Rounded.OpenInBrowser, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("Open HTML", maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    FilledTonalButton(
                        enabled = !isPreparing,
                        onClick = {
                            val htmlFile = generatedFiles?.first
                            if (htmlFile != null) {
                                QrReportExporter.shareFileReport(context, htmlFile, "text/html", "$activeTitle (HTML)")
                                    ?.let(onShowMessage)
                            } else {
                                onShowMessage("HTML file unavailable.")
                            }
                        },
                        shape = RoundedCornerShape(lookSpec.buttonCornerRadius),
                        contentPadding = PaddingValues(horizontal = 10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .minimumInteractiveComponentSize()
                            .testTag("qr_report_share_html_button")
                    ) {
                        Icon(Icons.Rounded.Code, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("Share HTML", maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    Button(
                        enabled = !isPreparing,
                        onClick = {
                            val pdfFile = generatedFiles?.second
                            if (pdfFile != null) {
                                QrReportExporter.shareFileReport(context, pdfFile, "application/pdf", "$activeTitle (PDF)")
                                    ?.let(onShowMessage)
                            } else {
                                QrReportExporter.shareTextReport(context, activeTitle, activeReportText)
                                    ?.let(onShowMessage)
                            }
                        },
                        shape = RoundedCornerShape(lookSpec.buttonCornerRadius),
                        contentPadding = PaddingValues(horizontal = 10.dp),
                        modifier = Modifier
                            .weight(1.1f)
                            .height(48.dp)
                            .minimumInteractiveComponentSize()
                            .testTag("qr_report_share_button")
                    ) {
                        Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("Share PDF", maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
    }
}

private data class PreparedQrReport(
    val files: Pair<File, File>?,
    val holder: QrReportServerHolder,
    val handle: ReportServerHandle?,
    val urlQrBitmap: Bitmap?,
    val offlineQrBitmap: Bitmap?
)

private class QrReportServerHolder(val instance: QrLocalReportServer)

@Composable
private fun ReportDetailsColumn(
    serverHandle: ReportServerHandle?,
    selectedMode: QrPayloadMode,
    onSelectMode: (QrPayloadMode) -> Unit,
    fullReportText: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FilterChip(
                selected = selectedMode == QrPayloadMode.OFFLINE_REPORT,
                onClick = { onSelectMode(QrPayloadMode.OFFLINE_REPORT) },
                label = { Text("Offline Report QR", maxLines = 1) },
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("qr_mode_offline_chip")
            )
            FilterChip(
                selected = selectedMode == QrPayloadMode.LAN_URL,
                onClick = { onSelectMode(QrPayloadMode.LAN_URL) },
                enabled = serverHandle?.isLanReachable == true,
                label = {
                    Text(
                        text = if (serverHandle?.isLanReachable == true) "Wi-Fi HTML+PDF" else "No Wi-Fi LAN",
                        maxLines = 1
                    )
                },
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("qr_mode_lan_chip")
            )
        }

        serverHandle?.let { handle ->
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                    Text(
                        text = if (selectedMode == QrPayloadMode.LAN_URL && handle.isLanReachable) {
                            handle.reportUrl
                        } else {
                            "Embedded Offline Receipt (${handle.localReportUrl})"
                        },
                        style = MaterialTheme.typography.labelMedium.copy(fontFamily = FontFamily.Monospace),
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = when {
                            selectedMode == QrPayloadMode.LAN_URL && handle.isLanReachable ->
                                "Phone on same Wi-Fi/Hotspot opens live HTML report + PDF download directly."
                            handle.isEmulatorOrVirtualNat ->
                                "Offline QR embeds the date-grouped report directly; tap Open HTML to view locally."
                            else ->
                                "No phone Wi-Fi/Hotspot detected. Offline QR works immediately with zero connection."
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
        ReportPreviewBox(
            fullReportText = fullReportText,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        )
    }
}

@Composable
private fun QrBitmapFrame(
    qrBitmap: Bitmap?,
    isPreparing: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        color = Color.White,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
        modifier = modifier
    ) {
        Box(
            modifier = Modifier.padding(10.dp),
            contentAlignment = Alignment.Center
        ) {
            when {
                isPreparing -> {
                    CircularProgressIndicator(
                        modifier = Modifier.size(36.dp),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                qrBitmap != null -> {
                    Image(
                        bitmap = qrBitmap.asImageBitmap(),
                        contentDescription = "Scannable Report QR Code",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .matchParentSize()
                            .clip(RoundedCornerShape(8.dp))
                            .testTag("qr_code_image")
                    )
                }
                else -> {
                    Text(
                        text = "Unable to generate QR code",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Black
                    )
                }
            }
        }
    }
}

@Composable
private fun ReportPreviewBox(
    fullReportText: String,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .padding(10.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                text = fullReportText,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontFamily = FontFamily.Monospace,
                    fontSize = MaterialTheme.typography.bodySmall.fontSize
                ),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
