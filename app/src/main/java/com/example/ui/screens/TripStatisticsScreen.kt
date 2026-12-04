package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.EvStation
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.LocalGasStation
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Route
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.example.data.model.FuelAnalytics
import com.example.data.model.FuelLog
import com.example.data.model.LiveTelemetry
import com.example.data.model.PowertrainType
import com.example.data.model.TripRecord
import com.example.data.model.UnitSystem
import com.example.data.model.VehicleProfile
import com.example.ui.components.CockpitFormatters
import com.example.ui.components.EngineEfficiencyHeatmapCard
import com.example.ui.components.QrReportExportDialog
import com.example.ui.components.QrReportExporter
import com.example.ui.components.QrReportType
import com.example.ui.theme.EmeraldEco
import com.example.ui.theme.LocalCockpitLookSpec
import com.example.ui.theme.LocalCockpitViewportSpec
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

data class TripAggregateSummary(
    val tripCount: Int = 0,
    val totalDistanceKm: Double = 0.0,
    val totalDurationSeconds: Long = 0L,
    val overallAvgSpeedKmh: Double = 0.0,
    val peakSpeedKmh: Double = 0.0,
    val totalFuelLiters: Double = 0.0,
    val totalEnergyKwh: Double = 0.0,
    val totalEstimatedCost: Double = 0.0
)

fun computeTripAggregateSummary(trips: List<TripRecord>): TripAggregateSummary {
    if (trips.isEmpty()) return TripAggregateSummary()
    val totalDist = trips.sumOf { it.distanceKm.coerceAtLeast(0.0) }
    val totalDur = trips.sumOf { it.durationSeconds.coerceAtLeast(0L) }
    val weightedAvg = when {
        totalDur > 0L && totalDist > 0.0 -> (totalDist / (totalDur / 3600.0)).coerceIn(0.0, 400.0)
        else -> trips.map { it.avgSpeedKmh.coerceAtLeast(0.0) }.average()
    }
    return TripAggregateSummary(
        tripCount = trips.size,
        totalDistanceKm = totalDist,
        totalDurationSeconds = totalDur,
        overallAvgSpeedKmh = weightedAvg,
        peakSpeedKmh = trips.maxOf { it.maxSpeedKmh.coerceAtLeast(0.0) },
        totalFuelLiters = trips.sumOf { it.estimatedFuelLiters.coerceAtLeast(0.0) },
        totalEnergyKwh = trips.sumOf { it.estimatedEnergyKwh.coerceAtLeast(0.0) },
        totalEstimatedCost = trips.sumOf { it.estimatedCost.coerceAtLeast(0.0) }
    )
}

private enum class TripSummaryTab(val label: String) {
    OVERVIEW("Overview"),
    EXPORT("Export")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TripStatisticsScreen(
    profile: VehicleProfile,
    trips: List<TripRecord>,
    fuelLogs: List<FuelLog> = emptyList(),
    selectedTripId: Long?,
    telemetry: LiveTelemetry,
    analytics: FuelAnalytics,
    effectiveDarkMode: Boolean,
    onSelectTrip: (Long) -> Unit,
    onDeleteTrip: (Long) -> Unit,
    onBackToCockpit: () -> Unit,
    onOpenFuelTab: () -> Unit,
    onShowMessage: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val viewport = LocalCockpitViewportSpec.current
    val lookSpec = LocalCockpitLookSpec.current
    val unitSystem = profile.resolvedUnitSystem
    val summary = remember(trips) { computeTripAggregateSummary(trips) }
    val selectedTrip = remember(trips, selectedTripId) {
        trips.firstOrNull { it.id == selectedTripId } ?: trips.firstOrNull()
    }
    var activeTab by rememberSaveable { mutableStateOf(TripSummaryTab.OVERVIEW) }
    var showQrExportDialog by remember { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxSize()) {
        PrimaryTabRow(
            selectedTabIndex = activeTab.ordinal,
            containerColor = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.92f),
            contentColor = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = viewport.horizontalPadding)
                .clip(RoundedCornerShape(14.dp))
        ) {
            Tab(
                selected = activeTab == TripSummaryTab.OVERVIEW,
                onClick = { activeTab = TripSummaryTab.OVERVIEW },
                text = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Assessment,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Overview",
                            fontWeight = if (activeTab == TripSummaryTab.OVERVIEW) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1
                        )
                    }
                },
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("trip_tab_overview")
            )
            Tab(
                selected = activeTab == TripSummaryTab.EXPORT,
                onClick = { activeTab = TripSummaryTab.EXPORT },
                text = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PictureAsPdf,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Export",
                            fontWeight = if (activeTab == TripSummaryTab.EXPORT) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1
                        )
                    }
                },
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("trip_tab_export")
            )
        }

        Spacer(Modifier.height(if (viewport.isTightHeight) 4.dp else 6.dp))

        if (activeTab == TripSummaryTab.EXPORT) {
            TripExportTabContent(
                profile = profile,
                trips = trips,
                fuelLogs = fuelLogs,
                analytics = analytics,
                summary = summary,
                onOpenQrDialog = { showQrExportDialog = true },
                onShowMessage = onShowMessage,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            )
        } else if (trips.isEmpty()) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(
                        horizontal = viewport.horizontalPadding,
                        vertical = if (viewport.isTightHeight) 6.dp else 10.dp
                    ),
                verticalArrangement = Arrangement.spacedBy(viewport.panelSpacing)
            ) {
                EngineEfficiencyHeatmapCard(
                    telemetry = telemetry,
                    analytics = analytics,
                    powertrain = profile.resolvedPowertrain,
                    unitSystem = unitSystem,
                    darkTheme = effectiveDarkMode,
                    chartHeight = if (viewport.isTightHeight) 170.dp else 210.dp
                )
                EmptyTripStatisticsState(
                    onBackToCockpit = onBackToCockpit,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        } else if (viewport.isLandscapeSplit) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(
                        horizontal = viewport.horizontalPadding,
                        vertical = if (viewport.isTightHeight) 3.dp else 6.dp
                    ),
                horizontalArrangement = Arrangement.spacedBy(viewport.panelSpacing)
            ) {
            // Left Pane: Post-Trip / Selected Trip Detailed Review
            Column(
                modifier = Modifier
                    .weight(if (viewport.isCompactWidth) 0.48f else 0.45f)
                    .fillMaxHeight()
                    .let { base ->
                        if (viewport.isTightHeight) base.verticalScroll(rememberScrollState()) else base
                    },
                verticalArrangement = Arrangement.spacedBy(viewport.panelSpacing)
            ) {
                if (selectedTrip != null) {
                    TripReviewDetailCard(
                        trip = selectedTrip,
                        isLatestTrip = selectedTrip.id == trips.firstOrNull()?.id,
                        profile = profile,
                        compact = viewport.isTightHeight || viewport.isCompactWidth,
                        onDeleteTrip = { onDeleteTrip(selectedTrip.id) },
                        onBackToCockpit = onBackToCockpit,
                        onOpenFuelTab = onOpenFuelTab,
                        modifier = if (viewport.isTightHeight) Modifier.fillMaxWidth() else Modifier.weight(1f)
                    )
                }
            }

            // Right Pane: Cumulative Fleet KPIs + Live D3 Efficiency Heatmap + History List
            if (viewport.isTightHeight) {
                Column(
                    modifier = Modifier
                        .weight(if (viewport.isCompactWidth) 0.52f else 0.55f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    TripSummaryKpiRow(
                        summary = summary,
                        profile = profile,
                        compact = true
                    )
                    EngineEfficiencyHeatmapCard(
                        telemetry = telemetry,
                        analytics = analytics,
                        powertrain = profile.resolvedPowertrain,
                        unitSystem = unitSystem,
                        darkTheme = effectiveDarkMode,
                        chartHeight = 155.dp
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 2.dp, bottom = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Completed Trips (${trips.size})",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        FilledTonalButton(
                            onClick = { showQrExportDialog = true },
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                            shape = RoundedCornerShape(lookSpec.buttonCornerRadius),
                            modifier = Modifier
                                .height(36.dp)
                                .testTag("export_trips_qr_button")
                        ) {
                            Icon(Icons.Rounded.QrCode2, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(5.dp))
                            Text("Export QR", style = MaterialTheme.typography.labelMedium, maxLines = 1)
                        }
                    }
                    trips.forEach { trip ->
                        TripStatListItem(
                            trip = trip,
                            isSelected = trip.id == selectedTrip?.id,
                            isLatest = trip.id == trips.firstOrNull()?.id,
                            maxDistanceKm = summary.totalDistanceKm.coerceAtLeast(1.0),
                            profile = profile,
                            unitSystem = unitSystem,
                            onSelect = { onSelectTrip(trip.id) },
                            onDelete = { onDeleteTrip(trip.id) }
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                }
            } else {
                Column(
                    modifier = Modifier
                        .weight(if (viewport.isCompactWidth) 0.52f else 0.55f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TripSummaryKpiRow(
                        summary = summary,
                        profile = profile,
                        compact = viewport.isCompactWidth
                    )
                    EngineEfficiencyHeatmapCard(
                        telemetry = telemetry,
                        analytics = analytics,
                        powertrain = profile.resolvedPowertrain,
                        unitSystem = unitSystem,
                        darkTheme = effectiveDarkMode,
                        chartHeight = 175.dp
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 2.dp, bottom = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Completed Trips (${trips.size})",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        FilledTonalButton(
                            onClick = { showQrExportDialog = true },
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                            shape = RoundedCornerShape(lookSpec.buttonCornerRadius),
                            modifier = Modifier
                                .height(36.dp)
                                .testTag("export_trips_qr_button")
                        ) {
                            Icon(Icons.Rounded.QrCode2, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(5.dp))
                            Text("Export QR", style = MaterialTheme.typography.labelMedium, maxLines = 1)
                        }
                    }
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(bottom = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(trips, key = { it.id }) { trip ->
                            TripStatListItem(
                                trip = trip,
                                isSelected = trip.id == selectedTrip?.id,
                                isLatest = trip.id == trips.firstOrNull()?.id,
                                maxDistanceKm = summary.totalDistanceKm.coerceAtLeast(1.0),
                                profile = profile,
                                unitSystem = unitSystem,
                                onSelect = { onSelectTrip(trip.id) },
                                onDelete = { onDeleteTrip(trip.id) }
                            )
                        }
                    }
                }
            }
            }
        } else {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(
                        horizontal = viewport.horizontalPadding,
                        vertical = 8.dp
                    ),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (selectedTrip != null) {
                    TripReviewDetailCard(
                        trip = selectedTrip,
                        isLatestTrip = selectedTrip.id == trips.firstOrNull()?.id,
                        profile = profile,
                        compact = false,
                        onDeleteTrip = { onDeleteTrip(selectedTrip.id) },
                        onBackToCockpit = onBackToCockpit,
                        onOpenFuelTab = onOpenFuelTab
                    )
                }
                TripSummaryKpiRow(
                    summary = summary,
                    profile = profile,
                    compact = true
                )
                EngineEfficiencyHeatmapCard(
                    telemetry = telemetry,
                    analytics = analytics,
                    powertrain = profile.resolvedPowertrain,
                    unitSystem = unitSystem,
                    darkTheme = effectiveDarkMode,
                    chartHeight = 195.dp
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Completed Trips (${trips.size})",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    FilledTonalButton(
                        onClick = { showQrExportDialog = true },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                        shape = RoundedCornerShape(lookSpec.buttonCornerRadius),
                        modifier = Modifier
                            .height(36.dp)
                            .testTag("export_trips_qr_button")
                    ) {
                        Icon(Icons.Rounded.QrCode2, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("Export QR", style = MaterialTheme.typography.labelMedium, maxLines = 1)
                    }
                }
                trips.forEach { trip ->
                    TripStatListItem(
                        trip = trip,
                        isSelected = trip.id == selectedTrip?.id,
                        isLatest = trip.id == trips.firstOrNull()?.id,
                        maxDistanceKm = summary.totalDistanceKm.coerceAtLeast(1.0),
                        profile = profile,
                        unitSystem = unitSystem,
                        onSelect = { onSelectTrip(trip.id) },
                        onDelete = { onDeleteTrip(trip.id) }
                    )
                }
                Spacer(Modifier.height(8.dp))
            }
        }
    }

    if (showQrExportDialog) {
        val fullReport = remember(profile, trips, fuelLogs, analytics) {
            QrReportExporter.buildCombinedReportText(profile, trips, fuelLogs, analytics)
        }
        val htmlReport = remember(profile, trips, fuelLogs, analytics) {
            QrReportExporter.buildCombinedReportHtml(profile, trips, fuelLogs, analytics)
        }
        QrReportExportDialog(
            title = "Fuel & Trip Summary Report",
            subtitle = "${profile.vehicleName.ifBlank { "Vehicle" }} (${profile.resolvedPowertrain.label})",
            fileBaseName = "drivepulse_fuel_trip_report",
            fullReportText = fullReport,
            htmlReport = htmlReport,
            profile = profile,
            trips = trips,
            fuelLogs = fuelLogs,
            analytics = analytics,
            initialReportType = QrReportType.COMBINED,
            onDismiss = { showQrExportDialog = false },
            onShowMessage = onShowMessage
        )
    }
}

@Composable
private fun TripExportTabContent(
    profile: VehicleProfile,
    trips: List<TripRecord>,
    fuelLogs: List<FuelLog>,
    analytics: FuelAnalytics,
    summary: TripAggregateSummary,
    onOpenQrDialog: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val viewport = LocalCockpitViewportSpec.current
    val lookSpec = LocalCockpitLookSpec.current
    val unitSystem = profile.resolvedUnitSystem
    val powertrain = profile.resolvedPowertrain

    var selectedType by remember { mutableStateOf(QrReportType.COMBINED) }
    var isExportingPdf by remember { mutableStateOf(false) }

    val reportTitle = remember(selectedType, profile.vehicleName) {
        val vehicle = profile.vehicleName.ifBlank { "Vehicle" }
        when (selectedType) {
            QrReportType.COMBINED -> "$vehicle — Complete Trips & Fuel PDF Report"
            QrReportType.TRIPS -> "$vehicle — Trip Logs PDF Report"
            QrReportType.FUEL -> "$vehicle — Fuel & Charging History PDF Report"
        }
    }

    val reportText = remember(selectedType, profile, trips, fuelLogs, analytics) {
        when (selectedType) {
            QrReportType.COMBINED -> QrReportExporter.buildCombinedReportText(profile, trips, fuelLogs, analytics)
            QrReportType.TRIPS -> QrReportExporter.buildTripsReportText(profile, trips)
            QrReportType.FUEL -> QrReportExporter.buildFuelReportText(profile, fuelLogs, analytics)
        }
    }

    val reportHtml = remember(selectedType, profile, trips, fuelLogs, analytics) {
        when (selectedType) {
            QrReportType.COMBINED -> QrReportExporter.buildCombinedReportHtml(profile, trips, fuelLogs, analytics)
            QrReportType.TRIPS -> QrReportExporter.buildTripsReportHtml(profile, trips)
            QrReportType.FUEL -> QrReportExporter.buildFuelReportHtml(profile, fuelLogs, analytics)
        }
    }

    fun exportPdf(openOnly: Boolean) {
        if (isExportingPdf) return
        isExportingPdf = true
        scope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val subtitle = "${profile.vehicleName.ifBlank { "Vehicle" }} (${powertrain.label}) • ${trips.size} trips · ${fuelLogs.size} fuel logs"
                    val pdfBytes = QrReportExporter.generatePdfReportBytes(
                        reportTitle = reportTitle,
                        subtitle = subtitle,
                        reportText = reportText
                    )
                    val baseName = when (selectedType) {
                        QrReportType.COMBINED -> "drivepulse_full_report"
                        QrReportType.TRIPS -> "drivepulse_trips_report"
                        QrReportType.FUEL -> "drivepulse_fuel_report"
                    }
                    QrReportExporter.writeReportFiles(
                        context = context,
                        baseFileName = baseName,
                        htmlContent = reportHtml,
                        pdfBytes = pdfBytes
                    ).second
                }
            }
            isExportingPdf = false
            result.onSuccess { pdfFile ->
                val msg = if (openOnly) {
                    QrReportExporter.openFileReport(context, pdfFile, "application/pdf")
                } else {
                    QrReportExporter.shareFileReport(
                        context = context,
                        file = pdfFile,
                        mimeType = "application/pdf",
                        subject = reportTitle
                    )
                }
                if (msg != null) {
                    onShowMessage(msg)
                } else {
                    onShowMessage(if (openOnly) "Opened ${pdfFile.name}" else "PDF ready to share: ${pdfFile.name}")
                }
            }.onFailure { err ->
                onShowMessage("Failed to generate PDF: ${err.message ?: "Unknown error"}")
            }
        }
    }

    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(
                horizontal = viewport.horizontalPadding,
                vertical = if (viewport.isTightHeight) 6.dp else 10.dp
            )
            .testTag("trip_export_tab_content"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Archive Header & Scope Selector Card
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            shape = RoundedCornerShape(lookSpec.cardCornerRadius),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.40f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(if (viewport.isCompactWidth) 12.dp else 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.PictureAsPdf,
                                    contentDescription = "PDF Export",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Column {
                            Text(
                                text = "Archive & Share PDF Report",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Generate a multi-page PDF of your trip logs and fuel fill-ups for quick sharing",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = "${trips.size} trips • ${fuelLogs.size} logs",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }

                // Scope Selector FilterChips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    QrReportType.entries.forEach { reportType ->
                        FilterChip(
                            selected = selectedType == reportType,
                            onClick = { selectedType = reportType },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Description,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            label = { Text(reportType.label) },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("export_scope_${reportType.name.lowercase(Locale.ENGLISH)}")
                        )
                    }
                }

                // Summary Strip
                val totalSpend = fuelLogs.sumOf { it.totalCost }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SummaryMiniKpi(
                        label = "TRIPS LOGGED",
                        value = "${trips.size} (${CockpitFormatters.formatDistance(summary.totalDistanceKm, unitSystem, 1)})",
                        corner = 14.dp,
                        compact = true,
                        modifier = Modifier.weight(1f)
                    )
                    SummaryMiniKpi(
                        label = "FUEL & EV LOGS",
                        value = "${fuelLogs.size} (${CockpitFormatters.formatCurrency(totalSpend, profile.currencySymbol)})",
                        corner = 14.dp,
                        compact = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                // Primary Actions: Share PDF, Open PDF, QR Code
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = { exportPdf(openOnly = false) },
                        enabled = !isExportingPdf,
                        shape = RoundedCornerShape(lookSpec.buttonCornerRadius),
                        modifier = Modifier
                            .weight(1.4f)
                            .height(48.dp)
                            .minimumInteractiveComponentSize()
                            .testTag("export_tab_share_pdf_button")
                    ) {
                        if (isExportingPdf) {
                            CircularProgressIndicator(
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.Share,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (isExportingPdf) "Preparing PDF…" else "Export & Share PDF",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    FilledTonalButton(
                        onClick = { exportPdf(openOnly = true) },
                        enabled = !isExportingPdf,
                        shape = RoundedCornerShape(lookSpec.buttonCornerRadius),
                        modifier = Modifier
                            .weight(0.9f)
                            .height(48.dp)
                            .minimumInteractiveComponentSize()
                            .testTag("export_tab_open_pdf_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.OpenInNew,
                            contentDescription = null,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(Modifier.width(5.dp))
                        Text("Open PDF", maxLines = 1)
                    }

                    OutlinedButton(
                        onClick = onOpenQrDialog,
                        shape = RoundedCornerShape(lookSpec.buttonCornerRadius),
                        modifier = Modifier
                            .height(48.dp)
                            .minimumInteractiveComponentSize()
                            .testTag("export_tab_qr_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.QrCode2,
                            contentDescription = "QR Export",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(5.dp))
                        Text("QR", maxLines = 1)
                    }
                }
            }
        }

        // 2. Document Content Preview Card
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
            shape = RoundedCornerShape(lookSpec.cardCornerRadius),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = lookSpec.cardBorderAlpha)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Report Preview (${selectedType.label})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${reportText.lines().size} lines",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 140.dp, max = 320.dp)
                ) {
                    Text(
                        text = reportText,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = FontFamily.Monospace
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier
                            .verticalScroll(rememberScrollState())
                            .padding(12.dp)
                            .testTag("export_tab_report_preview")
                    )
                }
            }
        }
    }
}

@Composable
private fun TripReviewDetailCard(
    trip: TripRecord,
    isLatestTrip: Boolean,
    profile: VehicleProfile,
    compact: Boolean,
    onDeleteTrip: () -> Unit,
    onBackToCockpit: () -> Unit,
    onOpenFuelTab: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lookSpec = LocalCockpitLookSpec.current
    val unitSystem = profile.resolvedUnitSystem
    val powertrain = profile.resolvedPowertrain
    val pad = if (compact) 12.dp else 16.dp

    val dateLabel = remember(trip.createdAtMillis, profile.timezoneId) {
        SimpleDateFormat("EEE, MMM dd · h:mm a", Locale.ENGLISH).apply {
            timeZone = TimeZone.getTimeZone(profile.timezoneId.ifBlank { "Asia/Colombo" })
        }.format(Date(trip.createdAtMillis))
    }

    val consumptionValue = formatTripConsumption(trip, profile, unitSystem)
    val consumptionRate = formatTripEconomyRate(trip, powertrain, unitSystem)

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        shape = RoundedCornerShape(lookSpec.cardCornerRadius),
        border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("trip_review_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(pad),
            verticalArrangement = Arrangement.spacedBy(if (compact) 8.dp else 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = if (isLatestTrip) MaterialTheme.colorScheme.primaryContainer
                    else MaterialTheme.colorScheme.surfaceContainerHigh,
                    shape = RoundedCornerShape(50)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Flag,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = if (isLatestTrip) "LATEST TRIP REVIEW" else "TRIP REVIEW",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                IconButton(
                    onClick = onDeleteTrip,
                    modifier = Modifier.testTag("delete_selected_trip_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Delete Trip",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = trip.title.ifBlank { "Drive Session" },
                    style = if (compact) MaterialTheme.typography.titleLarge else MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "$dateLabel  •  Duration ${CockpitFormatters.formatDuration(trip.durationSeconds)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // 2x2 Primary Review Metric Grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ReviewMetricTile(
                    icon = Icons.Rounded.Route,
                    label = "DISTANCE TRAVELED",
                    value = CockpitFormatters.formatDistance(trip.distanceKm, unitSystem),
                    subtitle = "Drive ${CockpitFormatters.formatDuration(trip.durationSeconds)}",
                    compact = compact,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("trip_stat_distance")
                )
                ReviewMetricTile(
                    icon = Icons.Rounded.Speed,
                    label = "AVERAGE SPEED",
                    value = CockpitFormatters.formatSpeedWithUnit(trip.avgSpeedKmh, unitSystem),
                    subtitle = "Peak ${CockpitFormatters.formatSpeedWithUnit(trip.maxSpeedKmh, unitSystem, 0)}",
                    compact = compact,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("trip_stat_avg_speed")
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ReviewMetricTile(
                    icon = when {
                        trip.estimatedEnergyKwh > 0.0 && trip.estimatedFuelLiters > 0.0 -> Icons.Rounded.Bolt
                        trip.estimatedEnergyKwh > 0.0 || powertrain == PowertrainType.EV -> Icons.Rounded.EvStation
                        else -> Icons.Rounded.LocalGasStation
                    },
                    label = "EST. CONSUMPTION",
                    value = consumptionValue,
                    subtitle = consumptionRate,
                    accentTint = if (trip.estimatedEnergyKwh > 0.0 && trip.estimatedFuelLiters <= 0.0) {
                        Color(0xFF06B6D4)
                    } else MaterialTheme.colorScheme.primary,
                    compact = compact,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("trip_stat_consumption")
                )
                ReviewMetricTile(
                    icon = Icons.Rounded.Schedule,
                    label = "EST. TRIP COST",
                    value = CockpitFormatters.formatCurrency(trip.estimatedCost, profile.currencySymbol),
                    subtitle = if (trip.distanceKm > 0.05) {
                        "${CockpitFormatters.formatCurrency(trip.estimatedCost / trip.distanceKm, profile.currencySymbol)}/${unitSystem.distanceLabel}"
                    } else "Logged locally",
                    accentTint = EmeraldEco,
                    compact = compact,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("trip_stat_cost")
                )
            }

            com.example.ui.components.DriveSessionTrendLineChart(
                trip = trip,
                unitSystem = unitSystem,
                isEv = powertrain == PowertrainType.EV
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onBackToCockpit,
                    shape = RoundedCornerShape(lookSpec.buttonCornerRadius),
                    modifier = Modifier
                        .weight(1f)
                        .height(if (compact) 42.dp else 48.dp)
                        .minimumInteractiveComponentSize()
                        .testTag("trip_review_done_button")
                ) {
                    Text("Back to Cockpit", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                FilledTonalButton(
                    onClick = onOpenFuelTab,
                    shape = RoundedCornerShape(lookSpec.buttonCornerRadius),
                    modifier = Modifier
                        .weight(0.9f)
                        .height(if (compact) 42.dp else 48.dp)
                        .minimumInteractiveComponentSize()
                ) {
                    Text(
                        text = if (powertrain == PowertrainType.EV) "EV Log" else "Energy Log",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun ReviewMetricTile(
    icon: ImageVector,
    label: String,
    value: String,
    subtitle: String,
    compact: Boolean,
    accentTint: Color = MaterialTheme.colorScheme.primary,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.28f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 11.dp, vertical = if (compact) 8.dp else 11.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentTint,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = value,
                style = if (compact) MaterialTheme.typography.titleMedium else MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = accentTint,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun TripSummaryKpiRow(
    summary: TripAggregateSummary,
    profile: VehicleProfile,
    compact: Boolean
) {
    val lookSpec = LocalCockpitLookSpec.current
    val unitSystem = profile.resolvedUnitSystem
    val powertrain = profile.resolvedPowertrain
    val energySummaryText = when {
        summary.totalFuelLiters > 0.0 && summary.totalEnergyKwh > 0.0 ->
            "${CockpitFormatters.formatVolume(summary.totalFuelLiters, unitSystem, 1)} + ${CockpitFormatters.formatEnergyKwh(summary.totalEnergyKwh, 1)}"
        summary.totalEnergyKwh > 0.0 || powertrain == PowertrainType.EV ->
            CockpitFormatters.formatEnergyKwh(summary.totalEnergyKwh, 1)
        else ->
            CockpitFormatters.formatVolume(summary.totalFuelLiters, unitSystem, 1)
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        SummaryMiniKpi(
            label = "TOTAL DIST",
            value = CockpitFormatters.formatDistance(summary.totalDistanceKm, unitSystem),
            corner = lookSpec.cardCornerRadius,
            compact = compact,
            modifier = Modifier.weight(1f)
        )
        SummaryMiniKpi(
            label = "AVG SPEED",
            value = CockpitFormatters.formatSpeedWithUnit(summary.overallAvgSpeedKmh, unitSystem, 0),
            corner = lookSpec.cardCornerRadius,
            compact = compact,
            modifier = Modifier.weight(1f)
        )
        SummaryMiniKpi(
            label = "TOTAL USED",
            value = energySummaryText,
            corner = lookSpec.cardCornerRadius,
            compact = compact,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun SummaryMiniKpi(
    label: String,
    value: String,
    corner: androidx.compose.ui.unit.Dp,
    compact: Boolean,
    modifier: Modifier = Modifier
) {
    val lookSpec = LocalCockpitLookSpec.current
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        shape = RoundedCornerShape(corner),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = lookSpec.cardBorderAlpha)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = if (compact) 8.dp else 10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = value,
                style = if (compact) MaterialTheme.typography.titleSmall else MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun TripStatListItem(
    trip: TripRecord,
    isSelected: Boolean,
    isLatest: Boolean,
    maxDistanceKm: Double,
    profile: VehicleProfile,
    unitSystem: UnitSystem,
    onSelect: () -> Unit,
    onDelete: () -> Unit
) {
    val lookSpec = LocalCockpitLookSpec.current
    val dateLabel = remember(trip.createdAtMillis, profile.timezoneId) {
        SimpleDateFormat("MMM dd • HH:mm", Locale.ENGLISH).apply {
            timeZone = TimeZone.getTimeZone(profile.timezoneId.ifBlank { "Asia/Colombo" })
        }.format(Date(trip.createdAtMillis))
    }
    val consumptionLabel = formatTripConsumption(trip, profile, unitSystem)
    val barFraction = (trip.distanceKm / maxDistanceKm).toFloat().coerceIn(0.06f, 1f)

    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.38f)
            else MaterialTheme.colorScheme.surfaceContainer
        ),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(
            1.dp,
            if (isSelected) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.outline.copy(alpha = lookSpec.cardBorderAlpha)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onSelect)
            .testTag("trip_item_${trip.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.size(36.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.DirectionsCar,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = trip.title.ifBlank { "Drive Session" },
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (isLatest) {
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = "LATEST",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                )
                            }
                        }
                    }
                    Text(
                        text = "$dateLabel • ${CockpitFormatters.formatDistance(trip.distanceKm, unitSystem)} • Avg ${CockpitFormatters.formatSpeedWithUnit(trip.avgSpeedKmh, unitSystem, 0)} • $consumptionLabel",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Delete Trip",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(50))
                    .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(barFraction)
                        .height(4.dp)
                        .clip(RoundedCornerShape(50))
                        .background(MaterialTheme.colorScheme.primary)
                )
            }
        }
    }
}

@Composable
private fun EmptyTripStatisticsState(
    onBackToCockpit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lookSpec = LocalCockpitLookSpec.current
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            shape = RoundedCornerShape(lookSpec.cardCornerRadius),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = lookSpec.cardBorderAlpha))
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Route,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(40.dp)
                )
                Text(
                    text = "No Trips Recorded Yet",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Tap Start Trip on the cockpit speedometer. When you finish a drive, distance traveled, average speed, and estimated fuel or EV energy consumption appear here for review.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(4.dp))
                OutlinedButton(
                    onClick = onBackToCockpit,
                    shape = RoundedCornerShape(lookSpec.buttonCornerRadius),
                    modifier = Modifier.height(48.dp)
                ) {
                    Text("Go to Cockpit")
                }
            }
        }
    }
}

private fun formatTripConsumption(
    trip: TripRecord,
    profile: VehicleProfile,
    unitSystem: UnitSystem
): String = when {
    trip.estimatedFuelLiters > 0.0 && trip.estimatedEnergyKwh > 0.0 ->
        "${CockpitFormatters.formatVolume(trip.estimatedFuelLiters, unitSystem, 2)} + ${CockpitFormatters.formatEnergyKwh(trip.estimatedEnergyKwh, 1)}"
    trip.estimatedEnergyKwh > 0.0 || profile.resolvedPowertrain == PowertrainType.EV ->
        CockpitFormatters.formatEnergyKwh(trip.estimatedEnergyKwh, 2)
    else ->
        CockpitFormatters.formatVolume(trip.estimatedFuelLiters, unitSystem, 2)
}

private fun formatTripEconomyRate(
    trip: TripRecord,
    powertrain: PowertrainType,
    unitSystem: UnitSystem
): String {
    if (trip.distanceKm <= 0.05) return "Short / idle session"
    return when {
        trip.estimatedEnergyKwh > 0.0 && trip.estimatedFuelLiters > 0.0 -> {
            val lPer100 = (trip.estimatedFuelLiters / trip.distanceKm) * 100.0
            val kwhPer100 = (trip.estimatedEnergyKwh / trip.distanceKm) * 100.0
            "${CockpitFormatters.formatEconomy(lPer100, unitSystem)} • ${CockpitFormatters.formatEvEconomy(kwhPer100, unitSystem)}"
        }
        trip.estimatedEnergyKwh > 0.0 || powertrain == PowertrainType.EV -> {
            val kwhPer100 = (trip.estimatedEnergyKwh / trip.distanceKm) * 100.0
            CockpitFormatters.formatEvEconomy(kwhPer100, unitSystem)
        }
        else -> {
            val lPer100 = (trip.estimatedFuelLiters / trip.distanceKm) * 100.0
            CockpitFormatters.formatEconomy(lPer100, unitSystem)
        }
    }
}
