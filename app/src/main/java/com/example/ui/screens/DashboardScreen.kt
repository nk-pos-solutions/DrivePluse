package com.example.ui.screens

import android.graphics.Bitmap
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.EvStation
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.GpsOff
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocalGasStation
import androidx.compose.material.icons.rounded.LocalParking
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Navigation
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Radio
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Route
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.Thunderstorm
import androidx.compose.material.icons.rounded.TurnRight
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.data.model.ActiveRouteInfo
import com.example.data.model.DestinationCategory
import com.example.data.model.FuelAnalytics
import com.example.data.model.LiveTelemetry
import com.example.data.model.PowertrainType
import com.example.data.model.QuickDestination
import com.example.data.model.FuelLog
import com.example.data.model.TripRecord
import com.example.data.model.UnifiedMediaState
import com.example.data.model.VehicleProfile
import com.example.data.model.WeatherInfo
import com.example.ui.components.CockpitFormatters
import com.example.ui.components.EngineEfficiencyHeatmapCard
import com.example.ui.components.LiveWeatherBackdrop
import com.example.ui.components.NavigationIntents
import com.example.ui.components.QrReportExportDialog
import com.example.ui.components.QrReportExporter
import com.example.ui.components.QrReportType
import com.example.ui.components.SegmentedSpeedometerGauge
import com.example.ui.components.SquareEnergyGaugeCard
import com.example.ui.components.VehicleCenterpieceStage
import com.example.ui.theme.AmberFuel
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.EmeraldEco
import com.example.ui.theme.LocalCockpitLookSpec
import com.example.ui.theme.LocalCockpitViewportSpec
import com.example.ui.theme.cockpitSharedBounds
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

fun isSpeedLimitExceeded(speedKmh: Float, profile: VehicleProfile): Boolean {
    if (!profile.speedLimitAlertEnabled) return false
    val threshold = profile.speedLimitThresholdKmh.coerceIn(30, 180).toFloat()
    return speedKmh > threshold
}

@Composable
fun DashboardScreen(
    profile: VehicleProfile,
    effectiveDarkMode: Boolean,
    analyticsProvider: () -> FuelAnalytics,
    telemetryProvider: () -> LiveTelemetry,
    weather: WeatherInfo,
    mediaState: UnifiedMediaState,
    activeRoute: ActiveRouteInfo?,
    destinations: List<QuickDestination>,
    trips: List<TripRecord> = emptyList(),
    fuelLogs: List<FuelLog> = emptyList(),
    onRequestLocationPermission: () -> Unit,
    onStartTrip: () -> Unit,
    onTogglePauseTrip: () -> Unit,
    onSaveTrip: (String) -> Unit,
    onDiscardTrip: () -> Unit,
    onMediaPlayPause: () -> Unit,
    onMediaPrev: () -> Unit,
    onMediaNext: () -> Unit,
    onRouteToDestination: (QuickDestination) -> Unit,
    onFindFuelInMap: () -> Unit,
    onFindEvInMap: () -> Unit,
    onOpenFuelLogSheet: () -> Unit,
    onOpenFuelTab: () -> Unit,
    onOpenTripsTab: () -> Unit,
    onOpenNavTab: () -> Unit,
    onOpenMediaTab: () -> Unit,
    onOpenSettingsTab: () -> Unit = {},
    onRefreshWeather: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val unitSystem = profile.resolvedUnitSystem
    val powertrain = profile.resolvedPowertrain
    var showSaveTripDialog by remember { mutableStateOf(false) }
    var showWeatherDetailsDialog by remember { mutableStateOf(false) }
    var showHeatmapDialog by remember { mutableStateOf(false) }
    var showQrReportDialog by remember { mutableStateOf(false) }

    val viewport = LocalCockpitViewportSpec.current
    val staticVehicleEconomy = remember(
        powertrain,
        unitSystem,
        profile.baselineLPer100Km,
        profile.baselineKwhPer100Km
    ) {
        when (powertrain) {
            PowertrainType.EV -> CockpitFormatters.formatEvEconomy(profile.baselineKwhPer100Km, unitSystem)
            else -> CockpitFormatters.formatEconomy(profile.baselineLPer100Km, unitSystem)
        }
    }
    val pinnedDestinations = remember(destinations) {
        destinations.filter { it.pinned }
    }
    val resolvedHeadlights = remember(profile.headlightMode, effectiveDarkMode) {
        when (profile.headlightMode) {
            "FORCE_ON" -> true
            "FORCE_OFF" -> false
            else -> effectiveDarkMode
        }
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val tightStage = maxHeight < 250.dp
        val sectionGap = if (viewport.isTightHeight) 6.dp else 10.dp
        val verticalPad = if (viewport.isTightHeight) 4.dp else 8.dp
        val rightWeight = (1f - viewport.speedPaneWeight).coerceAtLeast(0.45f)

        if (viewport.isLandscapeSplit) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = viewport.horizontalPadding, vertical = verticalPad)
                    .testTag("dashboard_fitted_root"),
                horizontalArrangement = Arrangement.spacedBy(viewport.panelSpacing)
            ) {
                SpeedTelemetryPanel(
                    profile = profile,
                    telemetryProvider = telemetryProvider,
                    analyticsProvider = analyticsProvider,
                    isLandscapeSplit = true,
                    fillHeight = true,
                    onRequestLocationPermission = onRequestLocationPermission,
                    onStartTrip = onStartTrip,
                    onTogglePauseTrip = onTogglePauseTrip,
                    onFinishClick = { showSaveTripDialog = true },
                    onOpenTrips = onOpenTripsTab,
                    onOpenHeatmap = { showHeatmapDialog = true },
                    modifier = Modifier
                        .weight(viewport.speedPaneWeight)
                        .fillMaxHeight()
                        .testTag("dashboard_telemetry_tile")
                        .graphicsLayer { }
                )

                Column(
                    modifier = Modifier
                        .weight(rightWeight)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(sectionGap)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(viewport.panelSpacing)
                    ) {
                        MusicHeroCard(
                            mediaState = mediaState,
                            onPrev = onMediaPrev,
                            onPlayPause = onMediaPlayPause,
                            onNext = onMediaNext,
                            onOpenMedia = onOpenMediaTab,
                            modifier = Modifier
                                .weight(0.58f)
                                .graphicsLayer { }
                        )
                        WeatherHeroCard(
                            weather = weather,
                            isNight = effectiveDarkMode,
                            hasPermissionProvider = { telemetryProvider().hasLocationPermission },
                            onOpenDetails = {
                                showWeatherDetailsDialog = true
                                if (telemetryProvider().hasLocationPermission) {
                                    onRefreshWeather()
                                }
                            },
                            modifier = Modifier
                                .weight(0.42f)
                                .graphicsLayer { }
                        )
                    }

                    if (activeRoute != null) {
                        ActiveRouteStageBanner(
                            route = activeRoute,
                            profile = profile,
                            analyticsProvider = analyticsProvider,
                            onOpenMap = onOpenNavTab,
                            onLaunchExternalMaps = {
                                NavigationIntents.launchGoogleMapsNavigation(
                                    context,
                                    activeRoute.destinationName,
                                    activeRoute.destLat,
                                    activeRoute.destLon
                                )?.let(onShowMessage)
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(if (viewport.isCompactWidth) 6.dp else 10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        SquareEnergyGaugeCard(
                            profile = profile,
                            analytics = analyticsProvider(),
                            compact = viewport.isTightHeight || viewport.isCompactWidth,
                            onLogFillUp = onOpenFuelLogSheet,
                            onCardClick = onOpenFuelTab,
                            onOpenQrReport = { showQrReportDialog = true },
                            modifier = Modifier
                                .weight(0.29f)
                                .align(Alignment.Top)
                                .heightIn(min = 90.dp, max = 114.dp)
                                .padding(top = 2.dp)
                        )

                        Box(
                            modifier = Modifier
                                .weight(0.71f)
                                .fillMaxHeight()
                                .cockpitSharedBounds("shared_vehicle_profile_card")
                                .testTag("dashboard_vehicle_tile")
                        ) {
                            VehicleCenterpieceStage(
                                look = profile.resolvedLook,
                                darkTheme = resolvedHeadlights,
                                vehicleName = profile.vehicleName,
                                odometerText = CockpitFormatters.formatDistance(profile.odometerKm, unitSystem, 0),
                                powertrainLabel = powertrain.shortLabel,
                                economyText = staticVehicleEconomy,
                                compact = tightStage || viewport.isTightHeight || viewport.isCompactWidth,
                                statusProvider = {
                                    val live = telemetryProvider()
                                    live.speedKmh to live.gearLabel
                                },
                                modifier = Modifier.fillMaxSize()
                            )

                            Surface(
                                color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.90f),
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(4.dp)
                                    .clip(RoundedCornerShape(50))
                                    .clickable(onClick = onOpenSettingsTab)
                                    .minimumInteractiveComponentSize()
                                    .cockpitSharedBounds("shared_settings_nav_pill")
                                    .testTag("dashboard_open_settings_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Settings,
                                        contentDescription = "Open Cockpit Settings",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "Settings",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp, vertical = 4.dp)
                    .testTag("dashboard_fitted_root"),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                SpeedTelemetryPanel(
                    profile = profile,
                    telemetryProvider = telemetryProvider,
                    analyticsProvider = analyticsProvider,
                    isLandscapeSplit = false,
                    fillHeight = true,
                    onRequestLocationPermission = onRequestLocationPermission,
                    onStartTrip = onStartTrip,
                    onTogglePauseTrip = onTogglePauseTrip,
                    onFinishClick = { showSaveTripDialog = true },
                    onOpenTrips = onOpenTripsTab,
                    onOpenHeatmap = { showHeatmapDialog = true },
                    modifier = Modifier
                        .weight(0.42f)
                        .fillMaxWidth()
                        .testTag("dashboard_telemetry_tile")
                        .graphicsLayer { }
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MusicHeroCard(
                        mediaState = mediaState,
                        onPrev = onMediaPrev,
                        onPlayPause = onMediaPlayPause,
                        onNext = onMediaNext,
                        onOpenMedia = onOpenMediaTab,
                        modifier = Modifier
                            .weight(0.57f)
                            .graphicsLayer { }
                    )
                    WeatherHeroCard(
                        weather = weather,
                        isNight = effectiveDarkMode,
                        hasPermissionProvider = { telemetryProvider().hasLocationPermission },
                        onOpenDetails = {
                            showWeatherDetailsDialog = true
                            if (telemetryProvider().hasLocationPermission) {
                                onRefreshWeather()
                            }
                        },
                        modifier = Modifier
                            .weight(0.43f)
                            .graphicsLayer { }
                    )
                }

                if (activeRoute != null) {
                    ActiveRouteStageBanner(
                        route = activeRoute,
                        profile = profile,
                        analyticsProvider = analyticsProvider,
                        onOpenMap = onOpenNavTab,
                        onLaunchExternalMaps = {
                            NavigationIntents.launchGoogleMapsNavigation(
                                context,
                                activeRoute.destinationName,
                                activeRoute.destLat,
                                activeRoute.destLon
                            )?.let(onShowMessage)
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                SquareEnergyGaugeCard(
                    profile = profile,
                    analytics = analyticsProvider(),
                    compact = true,
                    onLogFillUp = onOpenFuelLogSheet,
                    onCardClick = onOpenFuelTab,
                    onOpenQrReport = { showQrReportDialog = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(92.dp)
                )

                Box(
                    modifier = Modifier
                        .weight(0.30f)
                        .fillMaxWidth()
                        .cockpitSharedBounds("shared_vehicle_profile_card")
                        .testTag("dashboard_vehicle_tile")
                ) {
                    VehicleCenterpieceStage(
                        look = profile.resolvedLook,
                        darkTheme = resolvedHeadlights,
                        vehicleName = profile.vehicleName,
                        odometerText = CockpitFormatters.formatDistance(profile.odometerKm, unitSystem, 0),
                        powertrainLabel = powertrain.shortLabel,
                        economyText = staticVehicleEconomy,
                        compact = true,
                        statusProvider = {
                            val live = telemetryProvider()
                            live.speedKmh to live.gearLabel
                        },
                        modifier = Modifier.fillMaxSize()
                    )

                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.90f),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(4.dp)
                            .clip(RoundedCornerShape(50))
                            .clickable(onClick = onOpenSettingsTab)
                            .minimumInteractiveComponentSize()
                            .cockpitSharedBounds("shared_settings_nav_pill")
                            .testTag("dashboard_open_settings_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = "Open Cockpit Settings",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "Settings",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        SpeedLimitAlertOverlay(
            profile = profile,
            telemetryProvider = telemetryProvider
        )
    }

    if (showWeatherDetailsDialog) {
        WeatherDetailsDialog(
            weather = weather,
            hasPermission = telemetryProvider().hasLocationPermission,
            timezoneId = profile.timezoneId,
            onRequestPermission = onRequestLocationPermission,
            onRefresh = onRefreshWeather,
            onDismiss = { showWeatherDetailsDialog = false }
        )
    }

    if (showSaveTripDialog) {
        val live = telemetryProvider()
        val analytics = analyticsProvider()
        val burnLabel = when (powertrain) {
            PowertrainType.EV -> CockpitFormatters.formatEnergyKwh(analytics.activeTripEnergyKwh, 2)
            PowertrainType.FUEL -> CockpitFormatters.formatVolume(analytics.activeTripFuelBurnLiters, unitSystem, 2)
            PowertrainType.HYBRID -> "${CockpitFormatters.formatVolume(analytics.activeTripFuelBurnLiters, unitSystem, 1)} + ${CockpitFormatters.formatEnergyKwh(analytics.activeTripEnergyKwh, 1)}"
        }
        SaveTripDialog(
            distanceLabel = CockpitFormatters.formatDistance(live.tripDistanceKm, unitSystem),
            durationLabel = CockpitFormatters.formatDuration(live.tripDurationSeconds),
            energyBurnLabel = "$burnLabel (${CockpitFormatters.formatCurrency(analytics.activeTripFuelCost, profile.currencySymbol)})",
            onDismiss = { showSaveTripDialog = false },
            onSave = { title ->
                showSaveTripDialog = false
                onSaveTrip(title)
            },
            onDiscard = {
                showSaveTripDialog = false
                onDiscardTrip()
            }
        )
    }

    if (showHeatmapDialog) {
        Dialog(
            onDismissRequest = { showHeatmapDialog = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth(0.92f)
                    .widthIn(max = 760.dp)
                    .padding(12.dp)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    EngineEfficiencyHeatmapCard(
                        telemetry = telemetryProvider(),
                        analytics = analyticsProvider(),
                        powertrain = powertrain,
                        unitSystem = unitSystem,
                        darkTheme = effectiveDarkMode,
                        chartHeight = 235.dp
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = { showHeatmapDialog = false }) {
                            Text("Close")
                        }
                        Spacer(Modifier.width(6.dp))
                        Button(
                            onClick = {
                                showHeatmapDialog = false
                                onOpenTripsTab()
                            }
                        ) {
                            Text("Full Telemetry")
                        }
                    }
                }
            }
        }
    }

    if (showQrReportDialog) {
        val currentAnalytics = analyticsProvider()
        val fullCombinedText = remember(profile, trips, fuelLogs, currentAnalytics) {
            QrReportExporter.buildCombinedReportText(profile, trips, fuelLogs, currentAnalytics)
        }
        val fullCombinedHtml = remember(profile, trips, fuelLogs, currentAnalytics) {
            QrReportExporter.buildCombinedReportHtml(profile, trips, fuelLogs, currentAnalytics)
        }
        QrReportExportDialog(
            title = "Vehicle Telemetry Report",
            subtitle = "${profile.vehicleName.ifBlank { "Vehicle" }} • Fuel & Trips Summary",
            fileBaseName = "vehicle_report_${System.currentTimeMillis()}",
            fullReportText = fullCombinedText,
            htmlReport = fullCombinedHtml,
            profile = profile,
            trips = trips,
            fuelLogs = fuelLogs,
            analytics = currentAnalytics,
            initialReportType = QrReportType.COMBINED,
            onDismiss = { showQrReportDialog = false },
            onShowMessage = onShowMessage
        )
    }
}

@Composable
private fun LookAccentBar(modifier: Modifier = Modifier) {
    val lookSpec = LocalCockpitLookSpec.current
    if (lookSpec.showAccentStripe) {
        Box(
            modifier = modifier
                .width(24.dp)
                .height(3.dp)
                .clip(RoundedCornerShape(50))
                .background(MaterialTheme.colorScheme.primary)
        )
    }
}

@Composable
private fun ActiveRouteStageBanner(
    route: ActiveRouteInfo,
    profile: VehicleProfile,
    analyticsProvider: () -> FuelAnalytics,
    onOpenMap: () -> Unit,
    onLaunchExternalMaps: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lookSpec = LocalCockpitLookSpec.current
    val unitSystem = profile.resolvedUnitSystem
    val powertrain = profile.resolvedPowertrain
    val analytics = analyticsProvider()
    val firstStep = route.steps.firstOrNull()?.instruction ?: "Follow route to ${route.destinationName}"

    val estUsageText = when (powertrain) {
        PowertrainType.EV -> {
            val kwh = route.distanceKm * analytics.effectiveKwhPer100Km / 100.0
            val cost = kwh * profile.defaultElectricityPricePerKwh
            "${CockpitFormatters.formatEnergyKwh(kwh, 1)} (${CockpitFormatters.formatCurrency(cost, profile.currencySymbol)})"
        }
        PowertrainType.FUEL -> {
            val liters = route.distanceKm * analytics.effectiveLPer100Km / 100.0
            val cost = liters * profile.defaultFuelPricePerLiter
            "${CockpitFormatters.formatVolume(liters, unitSystem, 1)} (${CockpitFormatters.formatCurrency(cost, profile.currencySymbol)})"
        }
        PowertrainType.HYBRID -> {
            val cost = route.distanceKm * analytics.averageCostPerKm
            "Est. ${CockpitFormatters.formatCurrency(cost, profile.currencySymbol)}"
        }
    }

    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(lookSpec.cardCornerRadius),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.60f)),
        modifier = modifier
            .clip(RoundedCornerShape(lookSpec.cardCornerRadius))
            .clickable(onClick = onOpenMap)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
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
                        imageVector = Icons.Rounded.TurnRight,
                        contentDescription = "Route",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = firstStep,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${route.destinationName} • ${CockpitFormatters.formatDistance(route.distanceKm, unitSystem)} • ${route.durationMinutes} min • $estUsageText",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            FilledTonalButton(
                onClick = onLaunchExternalMaps,
                shape = RoundedCornerShape(lookSpec.buttonCornerRadius),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                modifier = Modifier.height(38.dp)
            ) {
                Icon(Icons.Rounded.Navigation, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Maps", style = MaterialTheme.typography.labelMedium, maxLines = 1)
            }
        }
    }
}

@Composable
private fun SpeedTelemetryPanel(
    profile: VehicleProfile,
    telemetryProvider: () -> LiveTelemetry,
    analyticsProvider: () -> FuelAnalytics,
    isLandscapeSplit: Boolean,
    fillHeight: Boolean = isLandscapeSplit,
    onRequestLocationPermission: () -> Unit,
    onStartTrip: () -> Unit,
    onTogglePauseTrip: () -> Unit,
    onFinishClick: () -> Unit,
    onOpenTrips: () -> Unit,
    onOpenHeatmap: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lookSpec = LocalCockpitLookSpec.current
    val viewport = LocalCockpitViewportSpec.current
    val unitSystem = profile.resolvedUnitSystem
    val powertrain = profile.resolvedPowertrain
    val buttonHeight = if (viewport.isTightHeight) 36.dp else 42.dp
    val enlargedMaxDiameter = if (isLandscapeSplit) {
        (viewport.gaugeMaxSize * 1.18f).coerceAtMost(296.dp)
    } else {
        192.dp
    }
    val overSpeedLimit by remember(profile.speedLimitAlertEnabled, profile.speedLimitThresholdKmh, telemetryProvider) {
        derivedStateOf { isSpeedLimitExceeded(telemetryProvider().speedKmh, profile) }
    }
    val speedCardBorderColor by animateColorAsState(
        targetValue = if (overSpeedLimit) {
            CrimsonAlert
        } else {
            MaterialTheme.colorScheme.outline.copy(alpha = lookSpec.cardBorderAlpha)
        },
        animationSpec = tween(durationMillis = 220),
        label = "speedPanelAlertBorder"
    )

    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        ),
        shape = RoundedCornerShape(lookSpec.cardCornerRadius),
        border = BorderStroke(
            width = if (overSpeedLimit) 2.2.dp else 1.dp,
            color = speedCardBorderColor
        ),
        modifier = modifier
    ) {
        Column(
            modifier = (if (fillHeight) Modifier.fillMaxSize() else Modifier.fillMaxWidth())
                .padding(
                    horizontal = if (viewport.isCompactWidth) 8.dp else 10.dp,
                    vertical = if (viewport.isTightHeight || !isLandscapeSplit) 5.dp else 8.dp
                ),
            verticalArrangement = if (fillHeight) Arrangement.spacedBy(4.dp) else Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            SpeedPanelHeader(
                telemetryProvider = telemetryProvider,
                onOpenHeatmap = onOpenHeatmap,
                onRequestLocationPermission = onRequestLocationPermission
            )

            Box(
                modifier = (if (fillHeight) {
                    Modifier
                        .weight(1f)
                        .fillMaxWidth()
                } else {
                    Modifier
                        .fillMaxWidth()
                        .height(176.dp)
                }).cockpitSharedBounds("shared_speed_gauge_cluster"),
                contentAlignment = Alignment.Center
            ) {
                val initialLive = remember { telemetryProvider() }
                val initialRpm = if (powertrain == PowertrainType.EV) {
                    (initialLive.speedKmh * 58f).roundToInt().coerceIn(0, 10000)
                } else {
                    initialLive.rpm
                }
                val displayMaxRpm = if (powertrain == PowertrainType.EV) 10000 else initialLive.maxRpm
                val initialGear = if (powertrain == PowertrainType.EV) {
                    if (initialLive.speedKmh < 1.5f) "P" else "EV"
                } else {
                    initialLive.gearLabel
                }
                SegmentedSpeedometerGauge(
                    speedKmh = initialLive.speedKmh,
                    unitSystem = unitSystem,
                    look = profile.resolvedLook,
                    gaugeStyle = profile.resolvedGaugeStyle,
                    rpm = initialRpm,
                    maxRpm = displayMaxRpm,
                    gearLabel = initialGear,
                    powertrain = powertrain,
                    maxDiameterOverride = enlargedMaxDiameter,
                    speedKmhProvider = { telemetryProvider().speedKmh },
                    rpmProvider = {
                        val live = telemetryProvider()
                        if (powertrain == PowertrainType.EV) {
                            (live.speedKmh * 58f).roundToInt().coerceIn(0, 10000)
                        } else {
                            live.rpm
                        }
                    },
                    gearLabelProvider = {
                        val live = telemetryProvider()
                        if (powertrain == PowertrainType.EV) {
                            if (live.speedKmh < 1.5f) "P" else "EV"
                        } else {
                            live.gearLabel
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }

            SpeedPanelFooter(
                profile = profile,
                telemetryProvider = telemetryProvider,
                analyticsProvider = analyticsProvider,
                buttonHeight = buttonHeight,
                onStartTrip = onStartTrip,
                onTogglePauseTrip = onTogglePauseTrip,
                onFinishClick = onFinishClick,
                onOpenTrips = onOpenTrips
            )
        }
    }
}

@Composable
private fun SpeedPanelHeader(
    telemetryProvider: () -> LiveTelemetry,
    onOpenHeatmap: () -> Unit,
    onRequestLocationPermission: () -> Unit
) {
    val telemetry = telemetryProvider()
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = if (telemetry.hasLocationPermission) Icons.Rounded.Speed else Icons.Rounded.GpsOff,
                    contentDescription = "Speedometer",
                    tint = if (telemetry.hasGpsFix) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "SPEED",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable(onClick = onOpenHeatmap)
                        .testTag("open_d3_heatmap_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoGraph,
                            contentDescription = "Open Efficiency Heatmap",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = "Eco",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1
                        )
                    }
                }

                if (!telemetry.hasLocationPermission) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable(onClick = onRequestLocationPermission)
                            .testTag("enable_gps_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.GpsFixed,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = "GPS",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1
                            )
                        }
                    }
                } else {
                    val statusLabel = when {
                        telemetry.hasGpsFix && !telemetry.isCachedSnapshot -> "LIVE"
                        telemetry.hasGpsFix && telemetry.isCachedSnapshot -> "HOLD"
                        else -> "WAIT"
                    }
                    val statusColor = when {
                        telemetry.hasGpsFix && !telemetry.isCachedSnapshot -> EmeraldEco
                        telemetry.hasGpsFix && telemetry.isCachedSnapshot -> AmberFuel
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    }
                    Text(
                        text = statusLabel,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = statusColor
                    )
                }
            }
        }
        LookAccentBar()
    }
}

@Composable
private fun SpeedPanelFooter(
    profile: VehicleProfile,
    telemetryProvider: () -> LiveTelemetry,
    analyticsProvider: () -> FuelAnalytics,
    buttonHeight: androidx.compose.ui.unit.Dp,
    onStartTrip: () -> Unit,
    onTogglePauseTrip: () -> Unit,
    onFinishClick: () -> Unit,
    onOpenTrips: () -> Unit
) {
    val lookSpec = LocalCockpitLookSpec.current
    val viewport = LocalCockpitViewportSpec.current
    val unitSystem = profile.resolvedUnitSystem
    val powertrain = profile.resolvedPowertrain
    val telemetry = telemetryProvider()

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(if (viewport.isTightHeight) 5.dp else 7.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .clickable(onClick = onOpenTrips)
                .padding(vertical = 2.dp)
                .testTag("open_trip_stats_row"),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            SmallGaugeStat(
                icon = Icons.Rounded.Route,
                label = "TRIP",
                value = CockpitFormatters.formatDistance(telemetry.tripDistanceKm, unitSystem),
                compact = viewport.isTightHeight || viewport.isCompactWidth,
                modifier = Modifier.weight(1f)
            )
            SmallGaugeStat(
                icon = Icons.Rounded.Schedule,
                label = "DRIVE",
                value = CockpitFormatters.formatDuration(telemetry.tripDurationSeconds),
                compact = viewport.isTightHeight || viewport.isCompactWidth,
                modifier = Modifier.weight(1f)
            )
            SmallGaugeStat(
                icon = Icons.Rounded.Explore,
                label = "HEADING",
                value = CockpitFormatters.formatBearingCardinal(telemetry.bearingDegrees),
                compact = viewport.isTightHeight || viewport.isCompactWidth,
                modifier = Modifier.weight(0.85f)
            )
        }

        if (!telemetry.tripActive) {
            FilledTonalButton(
                onClick = onStartTrip,
                shape = RoundedCornerShape(lookSpec.buttonCornerRadius),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(buttonHeight)
                    .testTag("start_trip_button")
            ) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(5.dp))
                Text("Start Trip", style = MaterialTheme.typography.labelLarge, maxLines = 1)
            }
        } else {
            val analytics = analyticsProvider()
            val tripStatLabel = when (powertrain) {
                PowertrainType.EV -> CockpitFormatters.formatEnergyKwh(analytics.activeTripEnergyKwh, 1)
                else -> CockpitFormatters.formatCurrency(analytics.activeTripFuelCost, profile.currencySymbol)
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilledTonalButton(
                    onClick = onTogglePauseTrip,
                    shape = RoundedCornerShape(lookSpec.buttonCornerRadius),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                    modifier = Modifier
                        .weight(0.65f)
                        .height(buttonHeight)
                        .testTag("pause_trip_button")
                ) {
                    Icon(
                        imageVector = if (telemetry.tripPaused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                        contentDescription = if (telemetry.tripPaused) "Resume Trip" else "Pause Trip",
                        modifier = Modifier.size(18.dp)
                    )
                }
                Button(
                    onClick = onFinishClick,
                    shape = RoundedCornerShape(lookSpec.buttonCornerRadius),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                    modifier = Modifier
                        .weight(1.35f)
                        .height(buttonHeight)
                        .testTag("save_trip_button")
                ) {
                    Icon(Icons.Rounded.Stop, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "Stop · $tripStatLabel",
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun SmallGaugeStat(
    icon: ImageVector,
    label: String,
    value: String,
    compact: Boolean = false,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(if (compact) 11.dp else 12.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = if (compact) 9.sp else 10.sp
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Text(
            text = value,
            style = if (compact) MaterialTheme.typography.labelLarge else MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun MusicHeroCard(
    mediaState: UnifiedMediaState,
    onPrev: () -> Unit,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onOpenMedia: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lookSpec = LocalCockpitLookSpec.current
    val viewport = LocalCockpitViewportSpec.current
    val isCompact = viewport.isTightHeight || viewport.isCompactWidth
    val progressFraction = if (mediaState.durationMs > 0L && !mediaState.isInAppRadio) {
        (mediaState.positionMs.toFloat() / mediaState.durationMs.toFloat()).coerceIn(0f, 1f)
    } else 0f

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        shape = RoundedCornerShape(lookSpec.cardCornerRadius),
        border = BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outline.copy(alpha = lookSpec.cardBorderAlpha)
        ),
        modifier = modifier
            .height(viewport.heroCardHeight)
            .clip(RoundedCornerShape(lookSpec.cardCornerRadius))
            .clickable(onClick = onOpenMedia)
            .testTag("media_cockpit_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = viewport.cardInnerPadding, vertical = if (isCompact) 7.dp else 10.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    LookAccentBar()
                    Text(
                        text = mediaState.sourceAppLabel.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1
                    )
                }
                Icon(
                    imageVector = Icons.Rounded.GraphicEq,
                    contentDescription = null,
                    tint = if (mediaState.isPlaying) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
                    modifier = Modifier.size(15.dp)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(if (isCompact) 8.dp else 12.dp)
            ) {
                MediaMiniArtwork(
                    bitmap = mediaState.albumArt,
                    artworkUrl = mediaState.artworkUrl,
                    isRadio = mediaState.isInAppRadio,
                    sizeDp = if (isCompact) 40.dp else 52.dp
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(1.dp)
                ) {
                    Text(
                        text = mediaState.title,
                        style = if (isCompact) MaterialTheme.typography.titleSmall else MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = mediaState.artist,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (progressFraction > 0f && !isCompact) {
                        Spacer(Modifier.height(2.dp))
                        LinearProgressIndicator(
                            progress = { progressFraction },
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(3.dp)
                                .clip(RoundedCornerShape(50))
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(1.dp)
                ) {
                    IconButton(
                        onClick = onPrev,
                        modifier = Modifier.size(if (isCompact) 32.dp else 40.dp)
                    ) {
                        Icon(
                            Icons.Rounded.SkipPrevious,
                            contentDescription = "Previous Track",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(if (isCompact) 18.dp else 22.dp)
                        )
                    }
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = CircleShape,
                        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary),
                        modifier = Modifier
                            .size(if (isCompact) 36.dp else 44.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onPlayPause)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (mediaState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = "Play or Pause",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(if (isCompact) 20.dp else 24.dp)
                            )
                        }
                    }
                    IconButton(
                        onClick = onNext,
                        modifier = Modifier.size(if (isCompact) 32.dp else 40.dp)
                    ) {
                        Icon(
                            Icons.Rounded.SkipNext,
                            contentDescription = "Next Track",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(if (isCompact) 18.dp else 22.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MediaMiniArtwork(
    bitmap: Bitmap?,
    artworkUrl: String?,
    isRadio: Boolean,
    sizeDp: androidx.compose.ui.unit.Dp = 52.dp
) {
    Surface(
        color = MaterialTheme.colorScheme.primaryContainer,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.size(sizeDp)
    ) {
        when {
            bitmap != null -> Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = "Album Art",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            !artworkUrl.isNullOrBlank() -> AsyncImage(
                model = artworkUrl,
                contentDescription = "Station Artwork",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            else -> Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = if (isRadio) Icons.Rounded.Radio else Icons.Rounded.MusicNote,
                    contentDescription = "Media",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(sizeDp * 0.46f)
                )
            }
        }
    }
}

@Composable
private fun WeatherHeroCard(
    weather: WeatherInfo,
    isNight: Boolean = false,
    hasPermissionProvider: () -> Boolean,
    onOpenDetails: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lookSpec = LocalCockpitLookSpec.current
    val viewport = LocalCockpitViewportSpec.current
    val isCompact = viewport.isTightHeight || viewport.isCompactWidth
    val surfaceColor = MaterialTheme.colorScheme.surfaceContainer
    val scrimBrush = remember(surfaceColor) {
        Brush.horizontalGradient(
            colors = listOf(
                surfaceColor.copy(alpha = 0.88f),
                surfaceColor.copy(alpha = 0.56f),
                surfaceColor.copy(alpha = 0.16f)
            )
        )
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = surfaceColor),
        shape = RoundedCornerShape(lookSpec.cardCornerRadius),
        border = BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outline.copy(alpha = lookSpec.cardBorderAlpha)
        ),
        modifier = modifier
            .height(viewport.heroCardHeight)
            .clip(RoundedCornerShape(lookSpec.cardCornerRadius))
            .clickable(onClick = onOpenDetails)
            .testTag("weather_cockpit_card")
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            LiveWeatherBackdrop(
                weatherCode = weather.weatherCode,
                isNight = isNight,
                windSpeedKmh = weather.windSpeedKmh ?: 0,
                cloudCoverPercent = weather.cloudCoverPercent,
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("weather_live_visual_canvas")
            )

            Spacer(
                modifier = Modifier
                    .fillMaxSize()
                    .background(scrimBrush)
            )

            val compactStylePad = remember {
                PlatformTextStyle(includeFontPadding = false)
            }
            val compactLineHeightStyle = remember {
                LineHeightStyle(
                    alignment = LineHeightStyle.Alignment.Center,
                    trim = LineHeightStyle.Trim.Both
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = viewport.cardInnerPadding, vertical = if (isCompact) 5.dp else 7.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        LookAccentBar()
                        Icon(
                            imageVector = Icons.Rounded.LocationOn,
                            contentDescription = null,
                            tint = if (weather.isUsingGps) EmeraldEco else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(if (isCompact) 11.dp else 13.dp)
                        )
                        Text(
                            text = weather.cityName,
                            style = MaterialTheme.typography.labelSmall.copy(
                                lineHeight = 12.sp,
                                platformStyle = compactStylePad,
                                lineHeightStyle = compactLineHeightStyle
                            ),
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (weather.isUsingGps) {
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.90f),
                                shape = RoundedCornerShape(50)
                            ) {
                                Text(
                                    text = "GPS",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 8.sp,
                                        lineHeight = 10.sp,
                                        platformStyle = compactStylePad,
                                        lineHeightStyle = compactLineHeightStyle
                                    ),
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                )
                            }
                        }
                    }
                    Icon(
                        imageVector = weatherIconForCode(weather.weatherCode),
                        contentDescription = weather.conditionLabel,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(if (isCompact) 16.dp else 20.dp)
                    )
                }

                if (weather.isLoaded && weather.tempC != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${weather.tempC}°C",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontSize = if (isCompact) 16.sp else 20.sp,
                                lineHeight = if (isCompact) 18.sp else 22.sp,
                                platformStyle = compactStylePad,
                                lineHeightStyle = compactLineHeightStyle
                            ),
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1
                        )
                        Text(
                            text = buildString {
                                append(weather.conditionLabel)
                                if (weather.maxTempC != null && weather.minTempC != null) {
                                    append(" · ${weather.maxTempC}°/${weather.minTempC}°")
                                }
                                weather.feelsLikeC?.let { append(" · Feels $it°") }
                            },
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = if (isCompact) 8.8.sp else 10.sp,
                                lineHeight = 11.sp,
                                platformStyle = compactStylePad,
                                lineHeightStyle = compactLineHeightStyle
                            ),
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("weather_details_strip"),
                        horizontalArrangement = Arrangement.spacedBy(if (isCompact) 6.dp else 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.WaterDrop,
                                contentDescription = "Humidity",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(if (isCompact) 10.dp else 11.dp)
                            )
                            Text(
                                text = weather.humidityPercent?.let { "$it%" } ?: "--%",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = if (isCompact) 8.5.sp else 9.8.sp,
                                    lineHeight = 11.sp,
                                    platformStyle = compactStylePad,
                                    lineHeightStyle = compactLineHeightStyle
                                ),
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Air,
                                contentDescription = "Wind Speed",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(if (isCompact) 10.dp else 11.dp)
                            )
                            Text(
                                text = weather.windSpeedKmh?.let { "$it km/h" } ?: "-- km/h",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = if (isCompact) 8.5.sp else 9.8.sp,
                                    lineHeight = 11.sp,
                                    platformStyle = compactStylePad,
                                    lineHeightStyle = compactLineHeightStyle
                                ),
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }

                        val secondaryDetail = weather.precipitationProbPercent?.let { "Rain $it%" }
                            ?: weather.cloudCoverPercent?.let { "Cloud $it%" }
                            ?: weather.pressureHpa?.let { "$it hPa" }
                        if (!secondaryDetail.isNullOrBlank()) {
                            Text(
                                text = secondaryDetail,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = if (isCompact) 8.2.sp else 9.5.sp,
                                    lineHeight = 11.sp,
                                    platformStyle = compactStylePad,
                                    lineHeightStyle = compactLineHeightStyle
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "--° / --°",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontSize = if (isCompact) 16.sp else 19.sp,
                                lineHeight = 20.sp,
                                platformStyle = compactStylePad,
                                lineHeightStyle = compactLineHeightStyle
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (hasPermissionProvider()) "Tap for local weather…" else "Tap to enable GPS weather",
                            style = MaterialTheme.typography.labelSmall.copy(
                                lineHeight = 11.sp,
                                platformStyle = compactStylePad,
                                lineHeightStyle = compactLineHeightStyle
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WeatherDetailsDialog(
    weather: WeatherInfo,
    hasPermission: Boolean,
    timezoneId: String,
    onRequestPermission: () -> Unit,
    onRefresh: () -> Unit,
    onDismiss: () -> Unit
) {
    val updatedLabel = remember(weather.updatedAtMillis, timezoneId) {
        weather.updatedAtMillis?.let { ts ->
            java.text.SimpleDateFormat("h:mm a", java.util.Locale.ENGLISH).apply {
                timeZone = java.util.TimeZone.getTimeZone(timezoneId.ifBlank { "Asia/Colombo" })
            }.format(java.util.Date(ts))
        } ?: "--"
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = weatherIconForCode(weather.weatherCode),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
        },
        title = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = weather.cityName,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val sub = buildString {
                    if (weather.regionLabel.isNotBlank()) append("${weather.regionLabel} • ")
                    append(if (weather.isUsingGps) "Current GPS Location" else "Default Location (Colombo)")
                }
                Text(
                    text = sub,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val summaryBg = MaterialTheme.colorScheme.surfaceContainerHigh
                val dialogIsNight = summaryBg.luminance() < 0.5f
                Surface(
                    color = summaryBg,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        LiveWeatherBackdrop(
                            weatherCode = weather.weatherCode,
                            isNight = dialogIsNight,
                            windSpeedKmh = weather.windSpeedKmh ?: 0,
                            cloudCoverPercent = weather.cloudCoverPercent,
                            modifier = Modifier.matchParentSize()
                        )
                        Spacer(
                            modifier = Modifier
                                .matchParentSize()
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(
                                            summaryBg.copy(alpha = 0.85f),
                                            summaryBg.copy(alpha = 0.48f),
                                            summaryBg.copy(alpha = 0.25f)
                                        )
                                    )
                                )
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = weather.tempC?.let { "$it°C" } ?: "--°C",
                                    style = MaterialTheme.typography.displaySmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = weather.conditionLabel,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = weather.feelsLikeC?.let { "Feels like $it°C" } ?: "Feels like --",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (weather.maxTempC != null && weather.minTempC != null) {
                                        "High ${weather.maxTempC}° / Low ${weather.minTempC}°"
                                    } else "--",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    WeatherDetailChip(
                        icon = Icons.Rounded.WaterDrop,
                        label = "HUMIDITY",
                        value = weather.humidityPercent?.let { "$it%" } ?: "--",
                        modifier = Modifier.weight(1f)
                    )
                    WeatherDetailChip(
                        icon = Icons.Rounded.Air,
                        label = "WIND",
                        value = weather.windSpeedKmh?.let { "$it km/h" } ?: "--",
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    WeatherDetailChip(
                        icon = Icons.Rounded.Thermostat,
                        label = "RAIN CHANCE",
                        value = buildString {
                            append(weather.precipitationProbPercent?.let { "$it%" } ?: "--")
                            weather.precipitationMm?.takeIf { it > 0.0 }?.let {
                                append(" (${String.format(java.util.Locale.US, "%.1f", it)} mm)")
                            }
                        },
                        modifier = Modifier.weight(1f)
                    )
                    WeatherDetailChip(
                        icon = Icons.Rounded.WbTwilight,
                        label = "SUNRISE / SET",
                        value = "${weather.sunriseTime ?: "--"} / ${weather.sunsetTime ?: "--"}",
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    WeatherDetailChip(
                        icon = Icons.Rounded.Air,
                        label = "GUSTS / CLOUD",
                        value = buildString {
                            append(weather.windGustsKmh?.let { "$it km/h" } ?: "--")
                            weather.cloudCoverPercent?.let { append(" · $it%") }
                        },
                        modifier = Modifier.weight(1f)
                    )
                    WeatherDetailChip(
                        icon = Icons.Rounded.Speed,
                        label = "PRESSURE",
                        value = weather.pressureHpa?.let { "$it hPa" } ?: "--",
                        modifier = Modifier.weight(1f)
                    )
                }

                val coordsText = if (weather.latitude != null && weather.longitude != null) {
                    val accSuffix = weather.locationAccuracyMeters?.let { " (±${it}m)" } ?: ""
                    String.format(
                        java.util.Locale.US,
                        "Coords %.5f, %.5f%s  •  Updated %s",
                        weather.latitude,
                        weather.longitude,
                        accSuffix,
                        updatedLabel
                    )
                } else {
                    "Updated $updatedLabel"
                }
                Text(
                    text = coordsText,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (!hasPermission) {
                    FilledTonalButton(
                        onClick = onRequestPermission,
                        modifier = Modifier.testTag("weather_enable_gps_button")
                    ) {
                        Icon(Icons.Rounded.GpsFixed, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Enable GPS")
                    }
                }
                Button(
                    onClick = onRefresh,
                    enabled = !weather.isRefreshing,
                    modifier = Modifier.testTag("weather_refresh_button")
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(if (weather.isRefreshing) "Updating…" else "Refresh")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}

@Composable
private fun WeatherDetailChip(
    icon: ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}



@Composable
private fun SaveTripDialog(
    distanceLabel: String,
    durationLabel: String,
    energyBurnLabel: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit,
    onDiscard: () -> Unit
) {
    var tripTitle by remember { mutableStateOf("Drive Session") }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Rounded.Flag, contentDescription = null) },
        title = { Text("Finish & Sync Trip") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Distance: $distanceLabel  •  Time: $durationLabel\nEstimated energy cost: $energyBurnLabel",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = tripTitle,
                    onValueChange = { tripTitle = it.take(60) },
                    label = { Text("Trip Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(tripTitle.ifBlank { "Drive Session" }) },
                modifier = Modifier.testTag("confirm_save_trip_button")
            ) {
                Text("Save & Sync")
            }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = onDiscard) { Text("Discard") }
                TextButton(onClick = onDismiss) { Text("Cancel") }
            }
        }
    )
}

private fun weatherIconForCode(code: Int): ImageVector = when {
    code == 0 || code == 1 -> Icons.Rounded.WbSunny
    code in 51..67 || code in 80..82 -> Icons.Rounded.WaterDrop
    code >= 95 -> Icons.Rounded.Thunderstorm
    else -> Icons.Rounded.Cloud
}

fun categoryIcon(category: DestinationCategory): ImageVector = when (category) {
    DestinationCategory.HOME -> Icons.Rounded.Home
    DestinationCategory.WORK -> Icons.Rounded.Work
    DestinationCategory.FUEL -> Icons.Rounded.LocalGasStation
    DestinationCategory.EV_CHARGE -> Icons.Rounded.EvStation
    DestinationCategory.PARKING -> Icons.Rounded.LocalParking
    DestinationCategory.SERVICE -> Icons.Rounded.Build
    DestinationCategory.CUSTOM -> Icons.Rounded.Place
}

@Composable
private fun SpeedLimitAlertOverlay(
    profile: VehicleProfile,
    telemetryProvider: () -> LiveTelemetry
) {
    val unitSystem = profile.resolvedUnitSystem
    val isOverLimit by remember(
        profile.speedLimitAlertEnabled,
        profile.speedLimitThresholdKmh,
        telemetryProvider
    ) {
        derivedStateOf { isSpeedLimitExceeded(telemetryProvider().speedKmh, profile) }
    }

    val hapticFeedback = LocalHapticFeedback.current
    LaunchedEffect(isOverLimit) {
        if (isOverLimit) {
            hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
            while (true) {
                delay(2400L)
                hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
            }
        }
    }

    if (isOverLimit) {
        val pulseTransition = rememberInfiniteTransition(label = "speedLimitAlertPulse")
        val pulseAlpha = pulseTransition.animateFloat(
            initialValue = 0.55f,
            targetValue = 1.0f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 650),
                repeatMode = RepeatMode.Reverse
            ),
            label = "speedLimitBorderAlpha"
        ).value
        val thresholdDisplay = CockpitFormatters.formatSpeedWithUnit(
            profile.speedLimitThresholdKmh.toDouble(),
            unitSystem,
            decimals = 0
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(2.dp)
                .border(
                    width = 3.5.dp,
                    color = CrimsonAlert.copy(alpha = pulseAlpha),
                    shape = RoundedCornerShape(18.dp)
                )
                .padding(4.dp)
                .border(
                    width = 1.5.dp,
                    color = CrimsonAlert.copy(alpha = pulseAlpha * 0.42f),
                    shape = RoundedCornerShape(14.dp)
                )
                .testTag("speed_limit_alert_border")
        ) {
            Surface(
                color = CrimsonAlert.copy(alpha = 0.94f),
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 6.dp)
                    .testTag("speed_limit_alert_badge")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WarningAmber,
                        contentDescription = "Speed Limit Exceeded",
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "SPEED ALERT · OVER $thresholdDisplay",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

