package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EvStation
import androidx.compose.material.icons.rounded.LocalGasStation
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.EnergyCategory
import com.example.data.model.FuelAnalytics
import com.example.data.model.FuelGrade
import com.example.data.model.FuelLog
import com.example.data.model.PowertrainType
import com.example.data.model.TripRecord
import com.example.data.model.UnitSystem
import com.example.data.model.VehicleProfile
import com.example.ui.components.CockpitFormatters
import com.example.ui.components.FuelEconomyTrendChart
import com.example.ui.components.FuelLevelHistory50KmChart
import com.example.ui.components.FuelLevelBarGauge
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
import kotlin.math.roundToInt

private enum class EnergyHistoryFilter(val label: String) {
    ALL("All Logs"),
    FUEL("Fuel"),
    EV_CHARGE("EV Charging")
}

@Composable
fun FuelTrackerScreen(
    profile: VehicleProfile,
    analytics: FuelAnalytics,
    fuelLogs: List<FuelLog>,
    trips: List<TripRecord> = emptyList(),
    showAddSheetExternal: Boolean,
    onDismissAddSheetExternal: () -> Unit,
    onOpenAddSheet: () -> Unit,
    onAddEnergyLog: (
        stationName: String,
        energyCategory: EnergyCategory,
        fuelGrade: FuelGrade,
        quantityAmount: Double,
        pricePerUnit: Double,
        totalCost: Double,
        odometerKm: Double,
        fullTankOrCharged: Boolean,
        chargeDurationMinutes: Int,
        notes: String?
    ) -> Unit,
    onQuickAdjustFuel: (Double) -> Unit,
    onQuickAdjustBattery: (Double) -> Unit,
    onDeleteFuelLog: (Long) -> Unit,
    onShowMessage: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val unitSystem = profile.resolvedUnitSystem
    val powertrain = profile.resolvedPowertrain
    var showQrExportDialog by remember { mutableStateOf(false) }
    var historyFilter by remember(powertrain) {
        mutableStateOf(
            when (powertrain) {
                PowertrainType.EV -> EnergyHistoryFilter.EV_CHARGE
                PowertrainType.FUEL -> EnergyHistoryFilter.FUEL
                PowertrainType.HYBRID -> EnergyHistoryFilter.ALL
            }
        )
    }

    val filteredLogs = remember(fuelLogs, historyFilter) {
        when (historyFilter) {
            EnergyHistoryFilter.ALL -> fuelLogs
            EnergyHistoryFilter.FUEL -> fuelLogs.filter { it.resolvedEnergyCategory == EnergyCategory.FUEL }
            EnergyHistoryFilter.EV_CHARGE -> fuelLogs.filter { it.resolvedEnergyCategory == EnergyCategory.EV_CHARGE }
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        floatingActionButton = {
            FloatingActionButton(
                onClick = onOpenAddSheet,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.testTag("add_fuel_fab")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = stringResource(R.string.log_fill_up))
            }
        }
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            val viewport = LocalCockpitViewportSpec.current
            val isWidescreen = viewport.isLandscapeSplit
            val lookSpec = LocalCockpitLookSpec.current
            val monthSpendLabel = when (powertrain) {
                PowertrainType.FUEL -> "MONTH FUEL SPEND"
                PowertrainType.EV -> "MONTH EV CHARGING"
                PowertrainType.HYBRID -> "MONTH ENERGY SPEND"
            }
            val monthSpendSubtitle = when (powertrain) {
                PowertrainType.HYBRID ->
                    "Fuel ${CockpitFormatters.formatCurrency(analytics.monthlyFuelSpend, profile.currencySymbol)} • EV ${CockpitFormatters.formatCurrency(analytics.monthlyChargingSpend, profile.currencySymbol)}"
                PowertrainType.EV ->
                    "${CockpitFormatters.formatEnergyKwh(analytics.totalKwhLogged, 1)} total charged"
                PowertrainType.FUEL ->
                    "${CockpitFormatters.formatVolume(analytics.totalLitersLogged, unitSystem, 1)} total logged"
            }
            val monthSpendValue = CockpitFormatters.formatCurrency(
                when (powertrain) {
                    PowertrainType.EV -> analytics.monthlyChargingSpend
                    PowertrainType.FUEL -> analytics.monthlyFuelSpend
                    PowertrainType.HYBRID -> analytics.monthlySpend
                },
                profile.currencySymbol
            )
            val costPerDistValue = CockpitFormatters.formatCurrency(
                if (unitSystem == UnitSystem.IMPERIAL) analytics.averageCostPerKm / 0.621371
                else analytics.averageCostPerKm,
                profile.currencySymbol
            )
            val costPerDistSubtitle = when (powertrain) {
                PowertrainType.EV -> CockpitFormatters.formatEvEconomy(analytics.effectiveKwhPer100Km, unitSystem)
                PowertrainType.FUEL -> CockpitFormatters.formatEconomy(analytics.effectiveLPer100Km, unitSystem)
                PowertrainType.HYBRID ->
                    "${CockpitFormatters.formatEconomy(analytics.effectiveLPer100Km, unitSystem)} • ${CockpitFormatters.formatEvEconomy(analytics.effectiveKwhPer100Km, unitSystem)}"
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = viewport.horizontalPadding,
                    end = viewport.horizontalPadding,
                    top = 6.dp,
                    bottom = 84.dp
                ),
                verticalArrangement = Arrangement.spacedBy(viewport.panelSpacing)
            ) {
                if (isWidescreen) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            EnergySummaryHeroCard(
                                profile = profile,
                                analytics = analytics,
                                onQuickAddFuel10 = { onQuickAdjustFuel(10.0) },
                                onQuickFullFuel = { onQuickAdjustFuel(profile.tankCapacityLiters) },
                                onQuickAddEv10 = { onQuickAdjustBattery(10.0) },
                                onQuickFullEv = { onQuickAdjustBattery(profile.batteryCapacityKwh) },
                                modifier = Modifier.weight(0.56f)
                            )
                            Column(
                                modifier = Modifier.weight(0.44f),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                FuelKpiCard(
                                    title = monthSpendLabel,
                                    value = monthSpendValue,
                                    subtitle = monthSpendSubtitle,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                FuelKpiCard(
                                    title = "COST / ${unitSystem.distanceLabel.uppercase()}",
                                    value = costPerDistValue,
                                    subtitle = costPerDistSubtitle,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                } else {
                    item {
                        EnergySummaryHeroCard(
                            profile = profile,
                            analytics = analytics,
                            onQuickAddFuel10 = { onQuickAdjustFuel(10.0) },
                            onQuickFullFuel = { onQuickAdjustFuel(profile.tankCapacityLiters) },
                            onQuickAddEv10 = { onQuickAdjustBattery(10.0) },
                            onQuickFullEv = { onQuickAdjustBattery(profile.batteryCapacityKwh) }
                        )
                    }
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            FuelKpiCard(
                                title = monthSpendLabel,
                                value = monthSpendValue,
                                subtitle = monthSpendSubtitle,
                                modifier = Modifier.weight(1f)
                            )
                            FuelKpiCard(
                                title = "COST / ${unitSystem.distanceLabel.uppercase()}",
                                value = costPerDistValue,
                                subtitle = costPerDistSubtitle,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                item {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainer
                        ),
                        shape = RoundedCornerShape(lookSpec.cardCornerRadius),
                        border = BorderStroke(
                            1.dp,
                            MaterialTheme.colorScheme.outline.copy(alpha = lookSpec.cardBorderAlpha)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = if (powertrain == PowertrainType.EV) "EV Efficiency Trend" else "Economy Trend",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            FuelEconomyTrendChart(
                                points = analytics.economySeries,
                                unitSystem = unitSystem,
                                isEv = powertrain == PowertrainType.EV
                            )
                        }
                    }
                }

                item {
                    FuelLevelHistory50KmChart(
                        analytics = analytics,
                        unitSystem = unitSystem,
                        isEv = powertrain == PowertrainType.EV,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

            item {
                if (viewport.isCompactWidth || !isWidescreen) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Fuel & Charging History",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            FilledTonalButton(
                                onClick = { showQrExportDialog = true },
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                                shape = RoundedCornerShape(lookSpec.buttonCornerRadius),
                                modifier = Modifier
                                    .height(38.dp)
                                    .testTag("export_fuel_qr_button")
                            ) {
                                Icon(Icons.Rounded.QrCode2, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(5.dp))
                                Text("Export QR", style = MaterialTheme.typography.labelMedium, maxLines = 1)
                            }
                        }
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            EnergyHistoryFilter.entries.forEach { filter ->
                                FilterChip(
                                    selected = historyFilter == filter,
                                    onClick = { historyFilter = filter },
                                    label = { Text(filter.label) }
                                )
                            }
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Fuel & Charging History",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            EnergyHistoryFilter.entries.forEach { filter ->
                                FilterChip(
                                    selected = historyFilter == filter,
                                    onClick = { historyFilter = filter },
                                    label = { Text(filter.label) }
                                )
                            }
                            FilledTonalButton(
                                onClick = { showQrExportDialog = true },
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                                shape = RoundedCornerShape(lookSpec.buttonCornerRadius),
                                modifier = Modifier
                                    .height(38.dp)
                                    .testTag("export_fuel_qr_button")
                            ) {
                                Icon(Icons.Rounded.QrCode2, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(5.dp))
                                Text("Export QR", style = MaterialTheme.typography.labelMedium, maxLines = 1)
                            }
                        }
                    }
                }
            }

            if (filteredLogs.isEmpty()) {
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = if (powertrain == PowertrainType.EV) Icons.Rounded.EvStation else Icons.Rounded.LocalGasStation,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "No energy logs recorded yet",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Tap + to log a petrol/diesel fill-up or EV charging session in ${profile.currencySymbol.trim()}.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                } else {
                    items(filteredLogs, key = { it.id }) { log ->
                        FuelLogHistoryItem(
                            log = log,
                            unitSystem = unitSystem,
                            currencySymbol = profile.currencySymbol,
                            timezoneId = profile.timezoneId,
                            segmentEfficiency = analytics.segmentEfficiencyByLogId[log.id],
                            onDelete = { onDeleteFuelLog(log.id) }
                        )
                    }
                }
            }
        }
    }

    if (showAddSheetExternal) {
        AddFuelLogBottomSheet(
            profile = profile,
            onDismiss = onDismissAddSheetExternal,
            onSave = { station, category, grade, qty, price, total, odo, full, durationMin, notes ->
                onDismissAddSheetExternal()
                onAddEnergyLog(station, category, grade, qty, price, total, odo, full, durationMin, notes)
            }
        )
    }

    if (showQrExportDialog) {
        val fullReport = remember(profile, trips, filteredLogs, analytics) {
            QrReportExporter.buildCombinedReportText(profile, trips, filteredLogs, analytics)
        }
        val htmlReport = remember(profile, trips, filteredLogs, analytics) {
            QrReportExporter.buildCombinedReportHtml(profile, trips, filteredLogs, analytics)
        }
        QrReportExportDialog(
            title = "Fuel & Trip Summary Report",
            subtitle = "${profile.vehicleName.ifBlank { "Vehicle" }} (${profile.resolvedPowertrain.label})",
            fileBaseName = "drivepulse_fuel_trip_report",
            fullReportText = fullReport,
            htmlReport = htmlReport,
            profile = profile,
            trips = trips,
            fuelLogs = filteredLogs,
            analytics = analytics,
            initialReportType = QrReportType.COMBINED,
            onDismiss = { showQrExportDialog = false },
            onShowMessage = onShowMessage
        )
    }
}

@Composable
private fun EnergySummaryHeroCard(
    profile: VehicleProfile,
    analytics: FuelAnalytics,
    onQuickAddFuel10: () -> Unit,
    onQuickFullFuel: () -> Unit,
    onQuickAddEv10: () -> Unit,
    onQuickFullEv: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lookSpec = LocalCockpitLookSpec.current
    val unitSystem = profile.resolvedUnitSystem
    val powertrain = profile.resolvedPowertrain
    val fuelPct = (analytics.tankPercentage * 100f).roundToInt()
    val batPct = (analytics.batteryPercentage * 100f).roundToInt()

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        shape = RoundedCornerShape(lookSpec.cardCornerRadius),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = lookSpec.cardBorderAlpha)),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (powertrain != PowertrainType.EV) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "LIVE FUEL LEVEL",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${CockpitFormatters.formatVolume(analytics.remainingFuelLiters, unitSystem)} / ${CockpitFormatters.formatVolume(profile.tankCapacityLiters, unitSystem, 0)}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Text(
                        text = "$fuelPct%",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                FuelLevelBarGauge(tankPercentage = analytics.tankPercentage, isEv = false)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Fuel Range: ${CockpitFormatters.formatDistance(analytics.fuelEstimatedRangeKm, unitSystem, 0)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Avg: ${CockpitFormatters.formatEconomy(analytics.effectiveLPer100Km, unitSystem)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onQuickAddFuel10,
                        shape = RoundedCornerShape(lookSpec.buttonCornerRadius),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(38.dp)
                            .testTag("quick_add_10l_button")
                    ) {
                        Text("+10 L Quick", style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    OutlinedButton(
                        onClick = onQuickFullFuel,
                        shape = RoundedCornerShape(lookSpec.buttonCornerRadius),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(38.dp)
                            .testTag("quick_full_tank_button")
                    ) {
                        Text("Mark Full", style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }

            if (powertrain != PowertrainType.FUEL) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "LIVE EV BATTERY",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${CockpitFormatters.formatEnergyKwh(analytics.remainingBatteryKwh)} / ${CockpitFormatters.formatEnergyKwh(profile.batteryCapacityKwh, 0)}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Text(
                        text = "$batPct%",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF06B6D4)
                    )
                }

                FuelLevelBarGauge(tankPercentage = analytics.batteryPercentage, isEv = true)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "EV Range: ${CockpitFormatters.formatDistance(analytics.evEstimatedRangeKm, unitSystem, 0)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Avg: ${CockpitFormatters.formatEvEconomy(analytics.effectiveKwhPer100Km, unitSystem)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF06B6D4)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onQuickAddEv10,
                        shape = RoundedCornerShape(lookSpec.buttonCornerRadius),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(38.dp)
                            .testTag("quick_add_10kwh_button")
                    ) {
                        Text("+10 kWh Quick", style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    OutlinedButton(
                        onClick = onQuickFullEv,
                        shape = RoundedCornerShape(lookSpec.buttonCornerRadius),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(38.dp)
                            .testTag("quick_full_ev_button")
                    ) {
                        Text("Mark 100%", style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
    }
}

@Composable
private fun FuelKpiCard(
    title: String,
    value: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    val lookSpec = LocalCockpitLookSpec.current
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        shape = RoundedCornerShape(lookSpec.cardCornerRadius),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = lookSpec.cardBorderAlpha)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun FuelLogHistoryItem(
    log: FuelLog,
    unitSystem: UnitSystem,
    currencySymbol: String,
    timezoneId: String,
    segmentEfficiency: Double?,
    onDelete: () -> Unit
) {
    val isEv = log.resolvedEnergyCategory == EnergyCategory.EV_CHARGE
    val dateLabel = remember(log.createdAtMillis, timezoneId) {
        SimpleDateFormat("MMM dd, yyyy • HH:mm", Locale.ENGLISH).apply {
            timeZone = TimeZone.getTimeZone(timezoneId.ifBlank { "Asia/Colombo" })
        }.format(Date(log.createdAtMillis))
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = if (isEv) Icons.Rounded.Bolt else Icons.Rounded.LocalGasStation,
                        contentDescription = null,
                        tint = if (isEv) Color(0xFF06B6D4) else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = log.stationName.ifBlank { if (isEv) "EV Charge Session" else "Fuel Fill-Up" },
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = log.resolvedGrade.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    if (log.fullTank) {
                        Surface(
                            color = EmeraldEco.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = if (isEv) "100%" else "FULL",
                                style = MaterialTheme.typography.labelSmall,
                                color = EmeraldEco,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Text(
                    text = "$dateLabel  •  ODO ${CockpitFormatters.formatDistance(log.odometerKm, unitSystem, 0)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = if (isEv) {
                            CockpitFormatters.formatEnergyKwh(log.kwhAdded, 2)
                        } else {
                            CockpitFormatters.formatVolume(log.liters, unitSystem, 2)
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (isEv && log.chargeDurationMinutes > 0) {
                        Text(
                            text = "${log.chargeDurationMinutes} min",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = CockpitFormatters.formatCurrency(log.totalCost, currencySymbol),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    if (segmentEfficiency != null) {
                        Text(
                            text = if (isEv) {
                                CockpitFormatters.formatEvEconomy(segmentEfficiency, unitSystem)
                            } else {
                                CockpitFormatters.formatEconomy(segmentEfficiency, unitSystem)
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = EmeraldEco
                        )
                    }
                }
                if (!log.notes.isNullOrBlank()) {
                    Text(
                        text = log.notes,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            IconButton(
                onClick = onDelete,
                modifier = Modifier.testTag("delete_fuel_log_${log.id}")
            ) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = "Delete Energy Log",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddFuelLogBottomSheet(
    profile: VehicleProfile,
    onDismiss: () -> Unit,
    onSave: (
        stationName: String,
        energyCategory: EnergyCategory,
        fuelGrade: FuelGrade,
        quantityAmount: Double,
        pricePerUnit: Double,
        totalCost: Double,
        odometerKm: Double,
        fullTankOrCharged: Boolean,
        chargeDurationMinutes: Int,
        notes: String?
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedCategory by remember {
        mutableStateOf(
            if (profile.resolvedPowertrain == PowertrainType.EV) EnergyCategory.EV_CHARGE
            else EnergyCategory.FUEL
        )
    }
    val isEv = selectedCategory == EnergyCategory.EV_CHARGE

    var stationName by remember { mutableStateOf("") }
    var quantityInput by remember { mutableStateOf(if (isEv) "25.0" else "30.0") }
    var pricePerUnitInput by remember {
        mutableStateOf(
            String.format(
                Locale.US,
                "%.2f",
                if (isEv) profile.defaultElectricityPricePerKwh else profile.defaultFuelPricePerLiter
            )
        )
    }
    var durationInput by remember { mutableStateOf("40") }
    var odometerInput by remember {
        mutableStateOf(String.format(Locale.US, "%.0f", profile.odometerKm))
    }
    var notesInput by remember { mutableStateOf("") }
    var selectedGrade by remember {
        mutableStateOf(if (isEv) FuelGrade.EV_DC_FAST else FuelGrade.PETROL_92)
    }
    var fullTank by remember { mutableStateOf(true) }
    var validationError by remember { mutableStateOf<String?>(null) }

    val qtyVal = quantityInput.toDoubleOrNull() ?: 0.0
    val priceVal = pricePerUnitInput.toDoubleOrNull() ?: 0.0
    val computedTotal = (qtyVal * priceVal).coerceAtLeast(0.0)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = if (isEv) "Log EV Charging Session" else "Log Fuel Fill-Up",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                EnergyCategory.entries.forEach { category ->
                    FilterChip(
                        selected = selectedCategory == category,
                        onClick = {
                            if (selectedCategory != category) {
                                selectedCategory = category
                                val switchEv = category == EnergyCategory.EV_CHARGE
                                selectedGrade = if (switchEv) FuelGrade.EV_DC_FAST else FuelGrade.PETROL_92
                                quantityInput = if (switchEv) "25.0" else "30.0"
                                pricePerUnitInput = String.format(
                                    Locale.US,
                                    "%.2f",
                                    if (switchEv) profile.defaultElectricityPricePerKwh else profile.defaultFuelPricePerLiter
                                )
                            }
                        },
                        label = { Text(category.label) }
                    )
                }
            }

            OutlinedTextField(
                value = stationName,
                onValueChange = { stationName = it.take(80) },
                label = {
                    Text(if (isEv) "Charging Network / Location (Optional)" else "Fuel Station (Optional)")
                },
                placeholder = {
                    Text(if (isEv) "e.g. ChargeNET Colombo, Home Wallbox" else "e.g. Ceypetco, Lanka IOC, Sinopec")
                },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("fuel_station_input")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = quantityInput,
                    onValueChange = { quantityInput = it },
                    label = { Text(if (isEv) "Energy (kWh)" else "Volume (L)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("fuel_liters_input")
                )
                OutlinedTextField(
                    value = pricePerUnitInput,
                    onValueChange = { pricePerUnitInput = it },
                    label = {
                        Text(
                            if (isEv) "Rate / kWh (${profile.currencySymbol.trim()})"
                            else "Price / L (${profile.currencySymbol.trim()})"
                        )
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("fuel_price_input")
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = odometerInput,
                    onValueChange = { odometerInput = it },
                    label = { Text("Odometer Reading (km)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("fuel_odometer_input")
                )
                if (isEv) {
                    OutlinedTextField(
                        value = durationInput,
                        onValueChange = { durationInput = it },
                        label = { Text("Duration (min)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(0.75f)
                    )
                }
            }

            val grades = if (isEv) FuelGrade.evGrades() else FuelGrade.fuelGrades()
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                grades.forEach { grade ->
                    FilterChip(
                        selected = selectedGrade == grade,
                        onClick = { selectedGrade = grade },
                        label = { Text(grade.label) }
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isEv) "Charged to 100%" else "Filled to Full Tank",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = if (isEv) "Syncs battery to 100% and computes kWh/100km"
                        else "Syncs tank to 100% and computes L/100km",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = fullTank,
                    onCheckedChange = { fullTank = it },
                    modifier = Modifier.testTag("fuel_full_tank_switch")
                )
            }

            OutlinedTextField(
                value = notesInput,
                onValueChange = { notesInput = it.take(200) },
                label = { Text("Notes (Optional)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Surface(
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isEv) "Total Charging Cost" else "Total Fuel Cost",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = CockpitFormatters.formatCurrency(computedTotal, profile.currencySymbol),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            if (validationError != null) {
                Text(
                    text = validationError!!,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Button(
                onClick = {
                    val qty = quantityInput.toDoubleOrNull()
                    val p = pricePerUnitInput.toDoubleOrNull() ?: 0.0
                    val odo = odometerInput.toDoubleOrNull()
                    val dur = durationInput.toIntOrNull() ?: 0
                    when {
                        qty == null || qty <= 0.1 || qty > 500.0 ->
                            validationError = if (isEv) "Enter valid energy between 0.1 and 500 kWh."
                            else "Enter a valid fuel volume between 0.1 and 500 L."
                        p < 0.0 || p > 50000.0 ->
                            validationError = "Enter a valid unit tariff."
                        odo == null || odo < 0.0 || odo > 2000000.0 ->
                            validationError = "Enter a valid odometer reading."
                        else -> {
                            validationError = null
                            onSave(
                                stationName,
                                selectedCategory,
                                selectedGrade,
                                qty,
                                p,
                                qty * p,
                                odo,
                                fullTank,
                                if (isEv) dur.coerceIn(0, 1440) else 0,
                                notesInput.takeIf { it.isNotBlank() }
                            )
                        }
                    }
                },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("save_fuel_log_button")
            ) {
                Text(if (isEv) "Save Charge & Sync Battery" else "Save Fill-Up & Sync Tank")
            }

            Spacer(Modifier.height(18.dp))
        }
    }
}
