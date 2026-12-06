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
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.DashboardCustomize
import androidx.compose.material.icons.rounded.Directions
import androidx.compose.material.icons.rounded.DragIndicator
import androidx.compose.material.icons.rounded.EvStation
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.GpsOff
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocalGasStation
import androidx.compose.material.icons.rounded.LocalParking
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Navigation
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Radio
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Route
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.Thunderstorm
import androidx.compose.material.icons.rounded.TireRepair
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
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.zIndex
import coil.compose.AsyncImage
import com.example.data.model.ActiveRouteInfo
import com.example.data.model.CockpitStyle
import com.example.data.model.DashboardCardType
import com.example.data.model.DestinationCategory
import com.example.data.model.FuelAnalytics
import com.example.data.model.FuelLog
import com.example.data.model.LiveTelemetry
import com.example.data.model.MapSearchPlace
import com.example.data.model.PowertrainType
import com.example.data.model.QuickDestination
import com.example.data.model.TripRecord
import com.example.data.model.UnifiedMediaState
import com.example.data.model.UnitSystem
import com.example.data.model.VehicleProfile
import com.example.data.model.WeatherInfo
import com.example.ui.components.CockpitFormatters
import com.example.ui.components.CockpitThemeGlyph
import com.example.ui.components.CockpitThemeIcon
import com.example.ui.components.DigitalSpeedometerDisplay
import com.example.ui.components.EmbeddedCockpitMap
import com.example.ui.components.EngineEfficiencyHeatmapCard
import com.example.ui.components.LiveWeatherBackdrop
import com.example.ui.components.QrReportExportDialog
import com.example.ui.components.QrReportExporter
import com.example.ui.components.QrReportType
import com.example.ui.components.SegmentedSpeedometerGauge
import com.example.ui.components.SquareEnergyGaugeCard
import com.example.ui.components.VehicleCenterpieceStage
import com.example.ui.theme.AmberFuel
import com.example.ui.theme.CockpitIconStyle
import com.example.ui.theme.CockpitLookSpec
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.EmeraldEco
import com.example.ui.theme.LocalCockpitLookSpec
import com.example.ui.theme.LocalCockpitViewportSpec
import com.example.ui.theme.cockpitSharedBounds
import kotlinx.coroutines.delay
import java.util.Locale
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
    mapSearchResults: List<MapSearchPlace> = emptyList(),
    selectedMapPlace: MapSearchPlace? = null,
    isSearchingMap: Boolean = false,
    externalCustomizeTrigger: Int = 0,
    onRequestLocationPermission: () -> Unit,
    onLockGpsPin: () -> Unit = {},
    onStartTrip: () -> Unit,
    onTogglePauseTrip: () -> Unit,
    onSaveTrip: (String) -> Unit,
    onDiscardTrip: () -> Unit,
    onMediaPlayPause: () -> Unit,
    onMediaPrev: () -> Unit,
    onMediaNext: () -> Unit,
    onMediaSeekTo: (Long) -> Unit = {},
    onRouteToDestination: (QuickDestination) -> Unit,
    onFindFuelInMap: () -> Unit,
    onFindEvInMap: () -> Unit,
    onSearchMapPlaces: (String) -> Unit = {},
    onSelectMapPlace: (MapSearchPlace) -> Unit = {},
    onClearActiveRoute: () -> Unit = {},
    onOpenFuelLogSheet: () -> Unit,
    onOpenFuelTab: () -> Unit,
    onOpenTripsTab: () -> Unit,
    onOpenNavTab: () -> Unit,
    onStartInAppGuidance: () -> Unit = onOpenNavTab,
    onOpenMediaTab: () -> Unit,
    onOpenSettingsTab: () -> Unit = {},
    onOpenVoiceControl: () -> Unit = {},
    onDismissVoiceTelemetryAlert: () -> Unit = {},
    onSaveCardOrder: (List<DashboardCardType>) -> Unit = {},
    onResetCardOrder: () -> Unit = {},
    onRefreshWeather: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val unitSystem = profile.resolvedUnitSystem
    val powertrain = profile.resolvedPowertrain
    val cockpitStyle = profile.resolvedStyle
    val lookSpec = LocalCockpitLookSpec.current
    val hapticFeedback = LocalHapticFeedback.current
    var showSaveTripDialog by remember { mutableStateOf(false) }
    var showWeatherDetailsDialog by remember { mutableStateOf(false) }
    var showHeatmapDialog by remember { mutableStateOf(false) }
    var showQrReportDialog by remember { mutableStateOf(false) }
    var showHomeNavSearchDialog by remember { mutableStateOf(false) }

    var isCustomizingLayout by remember { mutableStateOf(false) }
    var workingCardOrder by remember(profile.dashboardCardOrder) {
        mutableStateOf(profile.resolvedDashboardCardOrder)
    }
    LaunchedEffect(externalCustomizeTrigger) {
        if (externalCustomizeTrigger > 0) {
            isCustomizingLayout = true
        }
    }

    val slotBounds = remember { mutableStateMapOf<Int, Rect>() }
    var draggingSlotIndex by remember { mutableStateOf<Int?>(null) }
    var hoveredTargetSlot by remember { mutableStateOf<Int?>(null) }
    var dragOriginCenter by remember { mutableStateOf(Offset.Zero) }
    var dragTranslation by remember { mutableStateOf(Offset.Zero) }

    val beginDrag: (Int) -> Unit = { slotIndex ->
        draggingSlotIndex = slotIndex
        hoveredTargetSlot = slotIndex
        dragOriginCenter = slotBounds[slotIndex]?.center ?: Offset.Zero
        dragTranslation = Offset.Zero
        hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
    }

    val updateDrag: (Offset) -> Unit = { delta ->
        dragTranslation += delta
        val curSlot = draggingSlotIndex
        if (curSlot != null) {
            val pointerPos = dragOriginCenter + dragTranslation
            val hit = slotBounds.entries.firstOrNull { (idx, rect) ->
                idx != curSlot && rect.contains(pointerPos)
            }?.key
            if (hit != null && hit != hoveredTargetSlot) {
                hoveredTargetSlot = hit
                hapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            } else if (hit == null && slotBounds[curSlot]?.contains(pointerPos) == true) {
                hoveredTargetSlot = curSlot
            }
        }
    }

    val finishDrag: () -> Unit = {
        val from = draggingSlotIndex
        val to = hoveredTargetSlot
        if (from != null && to != null && from != to && from in workingCardOrder.indices && to in workingCardOrder.indices) {
            val updated = workingCardOrder.toMutableList()
            val tmp = updated[from]
            updated[from] = updated[to]
            updated[to] = tmp
            workingCardOrder = updated
            onSaveCardOrder(updated)
            hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
        }
        draggingSlotIndex = null
        hoveredTargetSlot = null
        dragTranslation = Offset.Zero
    }

    val swapSlots: (Int, Int) -> Unit = { from, to ->
        if (from in workingCardOrder.indices && to in workingCardOrder.indices && from != to) {
            val updated = workingCardOrder.toMutableList()
            val tmp = updated[from]
            updated[from] = updated[to]
            updated[to] = tmp
            workingCardOrder = updated
            onSaveCardOrder(updated)
            hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
        }
    }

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
    val resolvedHeadlights = remember(profile.headlightMode, effectiveDarkMode) {
        when (profile.headlightMode) {
            "FORCE_ON" -> true
            "FORCE_OFF" -> false
            else -> effectiveDarkMode
        }
    }

    @Composable
    fun RenderDashboardCard(
        cardType: DashboardCardType,
        slotIndex: Int,
        isWideHeroSlot: Boolean,
        modifier: Modifier = Modifier
    ) {
        val isDraggingThis = draggingSlotIndex == slotIndex
        val isHoveredTarget = hoveredTargetSlot == slotIndex && draggingSlotIndex != null && draggingSlotIndex != slotIndex

        DraggableDashboardSlot(
            slotIndex = slotIndex,
            cardType = cardType,
            isCustomizing = isCustomizingLayout,
            isDragSource = isDraggingThis,
            isDropTarget = isHoveredTarget,
            dragTranslation = if (isDraggingThis) dragTranslation else Offset.Zero,
            onBoundsChanged = { idx, rect -> slotBounds[idx] = rect },
            onDragStart = beginDrag,
            onDragMove = updateDrag,
            onDragEnd = finishDrag,
            onSwapWithNext = { swapSlots(slotIndex, (slotIndex + 1) % workingCardOrder.size) },
            modifier = modifier.testTag("dashboard_card_slot_${cardType.id}")
        ) {
            when (cardType) {
                DashboardCardType.TELEMETRY -> {
                    SpeedTelemetryPanel(
                        profile = profile,
                        telemetryProvider = telemetryProvider,
                        analyticsProvider = analyticsProvider,
                        isLandscapeSplit = isWideHeroSlot,
                        fillHeight = true,
                        onRequestLocationPermission = onRequestLocationPermission,
                        onLockGpsPin = onLockGpsPin,
                        onStartTrip = onStartTrip,
                        onTogglePauseTrip = onTogglePauseTrip,
                        onFinishClick = { showSaveTripDialog = true },
                        onOpenTrips = onOpenTripsTab,
                        onOpenHeatmap = { showHeatmapDialog = true },
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("dashboard_telemetry_tile")
                            .graphicsLayer { }
                    )
                }

                DashboardCardType.WEATHER -> {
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
                        fillContainerHeight = true,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer { }
                    )
                }

                DashboardCardType.FUEL -> {
                    SquareEnergyGaugeCard(
                        profile = profile,
                        analytics = analyticsProvider(),
                        compact = true,
                        onLogFillUp = onOpenFuelLogSheet,
                        onCardClick = onOpenFuelTab,
                        onOpenQrReport = { showQrReportDialog = true },
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
    }

    val liveTelemetryForAlert = telemetryProvider()

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val tightStage = maxHeight < 250.dp
        val sectionGap = if (viewport.isTightHeight) 6.dp else 10.dp
        val verticalPad = if (viewport.isTightHeight) 4.dp else 8.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = viewport.horizontalPadding, vertical = verticalPad)
                .testTag("dashboard_fitted_root"),
            verticalArrangement = Arrangement.spacedBy(if (viewport.isTightHeight) 4.dp else 6.dp)
        ) {
            if (isCustomizingLayout) {
                DashboardCustomizeBar(
                    onReset = {
                        workingCardOrder = DashboardCardType.entries
                        onResetCardOrder()
                    },
                    onDone = { isCustomizingLayout = false }
                )
            } else if (!liveTelemetryForAlert.lastTelemetryAlertDetail.isNullOrBlank()) {
                VoiceTelemetryAlertBanner(
                    title = liveTelemetryForAlert.lastTelemetryAlertTitle ?: "ORYNTIQ Voice Telemetry",
                    detail = liveTelemetryForAlert.lastTelemetryAlertDetail.orEmpty(),
                    onDismiss = onDismissVoiceTelemetryAlert
                )
            }

            val styleHorizontalGap = if (lookSpec.studioMinimalMode) viewport.panelSpacing + 4.dp else viewport.panelSpacing
            val styleVerticalGap = if (lookSpec.studioMinimalMode) sectionGap + 2.dp else sectionGap
            val homeModules = CockpitHomeModules(
                telemetryTile = { borderless, isLandscapeSplit, slotModifier ->
                    SpeedTelemetryPanel(
                        profile = profile,
                        telemetryProvider = telemetryProvider,
                        analyticsProvider = analyticsProvider,
                        isLandscapeSplit = isLandscapeSplit,
                        fillHeight = true,
                        borderless = borderless,
                        effectiveDarkMode = effectiveDarkMode,
                        onRequestLocationPermission = onRequestLocationPermission,
                        onLockGpsPin = onLockGpsPin,
                        onStartTrip = onStartTrip,
                        onTogglePauseTrip = onTogglePauseTrip,
                        onFinishClick = { showSaveTripDialog = true },
                        onOpenTrips = onOpenTripsTab,
                        onOpenHeatmap = { showHeatmapDialog = true },
                        modifier = slotModifier
                    )
                },
                navigationTile = { slotModifier ->
                    HomeSeamlessNavigationCard(
                        profile = profile,
                        effectiveDarkMode = effectiveDarkMode,
                        telemetryProvider = telemetryProvider,
                        selectedPlace = selectedMapPlace,
                        searchResults = mapSearchResults,
                        activeRoute = activeRoute,
                        onPlaceSelected = onSelectMapPlace,
                        onClearRoute = onClearActiveRoute,
                        onStartGuidance = onStartInAppGuidance,
                        onOpenSearch = { showHomeNavSearchDialog = true },
                        onOpenFullMap = onOpenNavTab,
                        modifier = slotModifier
                    )
                },
                musicTile = { fillContainerHeight, spaciousVerticalLayout, classicCockpitMode, slotModifier ->
                    MusicHeroCard(
                        mediaState = mediaState,
                        onPrev = onMediaPrev,
                        onPlayPause = onMediaPlayPause,
                        onNext = onMediaNext,
                        onSeekTo = onMediaSeekTo,
                        onOpenMedia = onOpenMediaTab,
                        fillContainerHeight = fillContainerHeight,
                        spaciousVerticalLayout = spaciousVerticalLayout,
                        classicCockpitMode = classicCockpitMode,
                        modifier = slotModifier
                    )
                },
                weatherTile = { fillContainerHeight, borderless, spaciousVerticalLayout, slotModifier ->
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
                        fillContainerHeight = fillContainerHeight,
                        borderless = borderless,
                        spaciousVerticalLayout = spaciousVerticalLayout,
                        modifier = slotModifier
                    )
                },
                vehicleStageTile = { compactStage, slotModifier ->
                    VehicleCenterpieceStage(
                        look = profile.resolvedLook,
                        darkTheme = resolvedHeadlights,
                        vehicleName = profile.vehicleName,
                        odometerText = CockpitFormatters.formatDistance(profile.odometerKm, unitSystem, 0),
                        powertrainLabel = powertrain.shortLabel,
                        economyText = staticVehicleEconomy,
                        paintColorHex = profile.vehicleColorHex,
                        compact = compactStage,
                        statusProvider = {
                            val live = telemetryProvider()
                            live.speedKmh to live.gearLabel
                        },
                        modifier = slotModifier
                    )
                },
                classicSlotCard = { cardType, slotIndex, isWideHeroSlot, slotModifier ->
                    RenderDashboardCard(
                        cardType = cardType,
                        slotIndex = slotIndex,
                        isWideHeroSlot = isWideHeroSlot,
                        modifier = slotModifier
                    )
                },
                activeRouteBanner = activeRoute?.let { route ->
                    { bannerModifier ->
                        ActiveRouteStageBanner(
                            route = route,
                            profile = profile,
                            analyticsProvider = analyticsProvider,
                            onOpenMap = onOpenNavTab,
                            onStartInAppGuidance = onStartInAppGuidance,
                            modifier = bannerModifier
                        )
                    }
                },
                quickAccessOverlay = { showCustomizeButton, overlayModifier ->
                    DashboardQuickAccessButtons(
                        isCustomizing = isCustomizingLayout,
                        showCustomizeButton = showCustomizeButton,
                        onVoiceClick = onOpenVoiceControl,
                        onCustomizeClick = { isCustomizingLayout = !isCustomizingLayout },
                        onSettingsClick = onOpenSettingsTab,
                        modifier = overlayModifier
                    )
                }
            )

            CockpitHomeStyleHost(
                style = cockpitStyle,
                viewport = viewport,
                workingCardOrder = workingCardOrder,
                horizontalGap = styleHorizontalGap,
                verticalGap = styleVerticalGap,
                tightStage = tightStage,
                modules = homeModules,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            )
        }

        SpeedLimitAlertOverlay(
            profile = profile,
            telemetryProvider = telemetryProvider
        )
    }

    if (showHomeNavSearchDialog) {
        HomeNavSearchDialog(
            searchResults = mapSearchResults,
            destinations = destinations,
            isSearching = isSearchingMap,
            onSearch = onSearchMapPlaces,
            onFindFuel = onFindFuelInMap,
            onFindEv = onFindEvInMap,
            onSelectPlace = { place ->
                onSelectMapPlace(place)
                showHomeNavSearchDialog = false
            },
            onSelectDestination = { dest ->
                onRouteToDestination(dest)
                showHomeNavSearchDialog = false
            },
            onOpenFullMap = {
                showHomeNavSearchDialog = false
                onOpenNavTab()
            },
            onDismiss = { showHomeNavSearchDialog = false }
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
        val primary = MaterialTheme.colorScheme.primary
        val tertiary = MaterialTheme.colorScheme.tertiary
        Box(
            modifier = modifier
                .width(28.dp)
                .height(3.dp)
                .clip(RoundedCornerShape(50))
                .background(Brush.horizontalGradient(listOf(primary, tertiary)))
        )
    }
}

@Composable
private fun ActiveRouteStageBanner(
    route: ActiveRouteInfo,
    profile: VehicleProfile,
    analyticsProvider: () -> FuelAnalytics,
    onOpenMap: () -> Unit,
    onStartInAppGuidance: () -> Unit,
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
        color = Color.Transparent,
        shape = RoundedCornerShape(lookSpec.cardCornerRadius),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.38f)),
        modifier = modifier
            .clip(RoundedCornerShape(lookSpec.cardCornerRadius))
            .clickable(onClick = onOpenMap)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.size(34.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.TurnRight,
                        contentDescription = "Route",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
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
                onClick = onStartInAppGuidance,
                shape = RoundedCornerShape(lookSpec.buttonCornerRadius),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                modifier = Modifier
                    .height(36.dp)
                    .testTag("route_banner_in_app_maps_button")
            ) {
                Icon(Icons.Rounded.Navigation, contentDescription = null, modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(4.dp))
                Text("Navigate", style = MaterialTheme.typography.labelMedium, maxLines = 1)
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
    borderless: Boolean = false,
    effectiveDarkMode: Boolean = true,
    onRequestLocationPermission: () -> Unit,
    onLockGpsPin: () -> Unit,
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
    val gaugeStyle = profile.resolvedGaugeStyle
    val buttonHeight = if (viewport.isTightHeight) 36.dp else 42.dp
    val enlargedMaxDiameter = if (isLandscapeSplit) {
        val boost = if (borderless) 1.24f else 1.18f
        (viewport.gaugeMaxSize * boost).coerceAtMost(310.dp)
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
            MaterialTheme.colorScheme.outline.copy(alpha = (lookSpec.cardBorderAlpha * 0.78f).coerceIn(0.18f, 0.58f))
        },
        animationSpec = tween(durationMillis = 220),
        label = "speedPanelAlertBorder"
    )
    val cardFillColor = when {
        borderless -> Color.Transparent
        lookSpec.homeCardUseDarkPanelInDay -> MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.78f)
        lookSpec.studioMinimalMode -> MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.08f)
        else -> MaterialTheme.colorScheme.surfaceContainer.copy(alpha = lookSpec.homeCardFillAlpha)
    }
    val onCanvasInDaySport = borderless && lookSpec.homeCardUseDarkPanelInDay && !effectiveDarkMode
    val headerSecondaryTint = if (onCanvasInDaySport) {
        MaterialTheme.colorScheme.onBackground
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = cardFillColor),
        shape = RoundedCornerShape(lookSpec.cardCornerRadius),
        border = if (borderless) {
            if (overSpeedLimit) BorderStroke(2.2.dp, speedCardBorderColor) else null
        } else {
            BorderStroke(
                width = if (overSpeedLimit) 2.2.dp else lookSpec.cardBorderWidth,
                color = speedCardBorderColor
            )
        },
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
                labelTint = headerSecondaryTint,
                onOpenHeatmap = onOpenHeatmap,
                onRequestLocationPermission = onRequestLocationPermission,
                onLockGpsPin = onLockGpsPin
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
                })
                    .then(
                        if (onCanvasInDaySport) {
                            Modifier.background(
                                Brush.radialGradient(
                                    colors = listOf(
                                        MaterialTheme.colorScheme.surface.copy(alpha = 0.78f),
                                        MaterialTheme.colorScheme.surface.copy(alpha = 0.34f),
                                        Color.Transparent
                                    )
                                )
                            )
                        } else {
                            Modifier
                        }
                    )
                    .testTag("speedometer_gauge_container"),
                contentAlignment = Alignment.Center
            ) {
                if (gaugeStyle.isCircular) {
                    SegmentedSpeedometerGauge(
                        speedKmh = 0f,
                        unitSystem = unitSystem,
                        look = profile.resolvedLook,
                        gaugeStyle = gaugeStyle,
                        rpm = 800,
                        maxRpm = 7000,
                        gearLabel = "P",
                        powertrain = powertrain,
                        maxDiameterOverride = enlargedMaxDiameter,
                        speedKmhProvider = { telemetryProvider().speedKmh },
                        rpmProvider = {
                            val live = telemetryProvider()
                            if (powertrain == PowertrainType.EV) {
                                (live.speedKmh * 58f).roundToInt().coerceIn(0, 7000)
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
                } else {
                    DigitalSpeedometerDisplay(
                        speedKmhProvider = { telemetryProvider().speedKmh },
                        unitSystem = unitSystem,
                        powertrain = powertrain,
                        gearLabelProvider = {
                            val live = telemetryProvider()
                            if (powertrain == PowertrainType.EV) {
                                if (live.speedKmh < 1.5f) "P" else "EV"
                            } else {
                                live.gearLabel
                            }
                        },
                        rpmProvider = {
                            val live = telemetryProvider()
                            if (powertrain == PowertrainType.EV) {
                                (live.speedKmh * 58f).roundToInt().coerceIn(0, 10000)
                            } else {
                                live.rpm
                            }
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            SpeedPanelFooter(
                profile = profile,
                telemetryProvider = telemetryProvider,
                analyticsProvider = analyticsProvider,
                buttonHeight = buttonHeight,
                statLabelTint = headerSecondaryTint,
                statValueTint = if (onCanvasInDaySport) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.tertiary,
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
    labelTint: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    onOpenHeatmap: () -> Unit,
    onRequestLocationPermission: () -> Unit,
    onLockGpsPin: () -> Unit
) {
    val telemetry = telemetryProvider()
    val auxBatPct = telemetry.vehicleBatteryPercent
    val auxBatTint = when {
        auxBatPct == null -> labelTint
        auxBatPct <= 20 -> CrimsonAlert
        auxBatPct <= 45 -> AmberFuel
        else -> EmeraldEco
    }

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
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                if (telemetry.hasLocationPermission) {
                    CockpitThemeIcon(
                        glyph = CockpitThemeGlyph.SPEED,
                        contentDescription = "Speedometer",
                        tint = if (telemetry.hasGpsFix) MaterialTheme.colorScheme.primary else labelTint,
                        modifier = Modifier.size(15.dp)
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.GpsOff,
                        contentDescription = "Speedometer",
                        tint = labelTint,
                        modifier = Modifier.size(15.dp)
                    )
                }
                Text(
                    text = "SPEED",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = labelTint,
                    maxLines = 1
                )

                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.36f),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, auxBatTint.copy(alpha = 0.45f)),
                    modifier = Modifier.testTag("vehicle_battery_badge")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Icon(
                            imageVector = if ((auxBatPct ?: 0) >= 85) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd,
                            contentDescription = "Vehicle Battery",
                            tint = auxBatTint,
                            modifier = Modifier.size(11.dp)
                        )
                        Text(
                            text = auxBatPct?.let { "$it%" } ?: "--%",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            fontWeight = FontWeight.Bold,
                            color = auxBatTint,
                            maxLines = 1
                        )
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.36f),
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
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.50f)),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable(onClick = onRequestLocationPermission)
                            .testTag("enable_gps_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.GpsFixed,
                                contentDescription = "Lock GPS Pin",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = "GPS PIN",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1
                            )
                        }
                    }
                } else {
                    val accSuffix = telemetry.accuracyMeters?.let { " ±${it.roundToInt()}m" } ?: ""
                    val statusLabel = when {
                        telemetry.hasGpsFix && !telemetry.isCachedSnapshot -> "LOCK$accSuffix"
                        telemetry.hasGpsFix && telemetry.isCachedSnapshot -> "HOLD"
                        else -> "PIN WAIT"
                    }
                    val statusColor = when {
                        telemetry.hasGpsFix && !telemetry.isCachedSnapshot -> EmeraldEco
                        telemetry.hasGpsFix && telemetry.isCachedSnapshot -> AmberFuel
                        else -> MaterialTheme.colorScheme.primary
                    }
                    Surface(
                        color = statusColor.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, statusColor.copy(alpha = 0.52f)),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable(onClick = onLockGpsPin)
                            .testTag("gps_pin_lock_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.GpsFixed,
                                contentDescription = "Lock GPS Pin",
                                tint = statusColor,
                                modifier = Modifier.size(11.dp)
                            )
                            Text(
                                text = statusLabel,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                fontWeight = FontWeight.Bold,
                                color = statusColor,
                                maxLines = 1
                            )
                        }
                    }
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
    statLabelTint: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    statValueTint: Color = MaterialTheme.colorScheme.tertiary,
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
                labelTint = statLabelTint,
                valueTint = statValueTint,
                modifier = Modifier.weight(1f)
            )
            SmallGaugeStat(
                icon = Icons.Rounded.Schedule,
                label = "DRIVE",
                value = CockpitFormatters.formatDuration(telemetry.tripDurationSeconds),
                compact = viewport.isTightHeight || viewport.isCompactWidth,
                labelTint = statLabelTint,
                valueTint = statValueTint,
                modifier = Modifier.weight(1f)
            )
            SmallGaugeStat(
                icon = Icons.Rounded.Explore,
                label = "HEADING",
                value = CockpitFormatters.formatBearingCardinal(telemetry.bearingDegrees),
                compact = viewport.isTightHeight || viewport.isCompactWidth,
                labelTint = statLabelTint,
                valueTint = statValueTint,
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
private fun DashboardQuickAccessButtons(
    isCustomizing: Boolean,
    showCustomizeButton: Boolean = true,
    onVoiceClick: () -> Unit,
    onCustomizeClick: () -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(4.dp),
        horizontalAlignment = Alignment.End
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.42f),
            shape = CircleShape,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .clickable {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onVoiceClick()
                }
                .minimumInteractiveComponentSize()
                .testTag("dashboard_voice_button")
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                CockpitThemeIcon(
                    glyph = CockpitThemeGlyph.VOICE,
                    contentDescription = "Voice Command",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        if (showCustomizeButton) {
            Surface(
                color = if (isCustomizing) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                else MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.42f),
                shape = CircleShape,
                border = BorderStroke(
                    1.dp,
                    MaterialTheme.colorScheme.primary.copy(alpha = if (isCustomizing) 0.95f else 0.45f)
                ),
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .clickable {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onCustomizeClick()
                    }
                    .minimumInteractiveComponentSize()
                    .testTag("dashboard_customize_layout_button")
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                    CockpitThemeIcon(
                        glyph = CockpitThemeGlyph.CUSTOMIZE,
                        contentDescription = "Customize Dashboard Layout",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        Surface(
            color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.42f),
            shape = CircleShape,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .clickable {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onSettingsClick()
                }
                .minimumInteractiveComponentSize()
                .cockpitSharedBounds("shared_settings_nav_pill")
                .testTag("dashboard_open_settings_button")
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                CockpitThemeIcon(
                    glyph = CockpitThemeGlyph.SETTINGS,
                    contentDescription = "Open Cockpit Settings",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun DashboardCustomizeBar(
    onReset: () -> Unit,
    onDone: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.92f),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("dashboard_customize_bar")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Rounded.DragIndicator,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "Customize Layout — Drag any card onto another slot to swap",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                TextButton(
                    onClick = onReset,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                    modifier = Modifier
                        .height(32.dp)
                        .testTag("dashboard_layout_reset_button")
                ) {
                    Text("Reset", fontWeight = FontWeight.Bold)
                }
                Button(
                    onClick = onDone,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .height(32.dp)
                        .testTag("dashboard_layout_done_button")
                ) {
                    Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Done", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun VoiceTelemetryAlertBanner(
    title: String,
    detail: String,
    onDismiss: () -> Unit
) {
    Surface(
        color = Color.Transparent,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.42f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("dashboard_telemetry_voice_banner")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Rounded.TireRepair,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "$title: $detail",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.tertiary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.testTag("dashboard_telemetry_voice_detail")
                )
            }
            IconButton(
                onClick = onDismiss,
                modifier = Modifier
                    .size(28.dp)
                    .testTag("dismiss_telemetry_voice_banner")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Dismiss Telemetry Alert",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
private fun DraggableDashboardSlot(
    slotIndex: Int,
    cardType: DashboardCardType,
    isCustomizing: Boolean,
    isDragSource: Boolean,
    isDropTarget: Boolean,
    dragTranslation: Offset,
    onBoundsChanged: (Int, Rect) -> Unit,
    onDragStart: (Int) -> Unit,
    onDragMove: (Offset) -> Unit,
    onDragEnd: () -> Unit,
    onSwapWithNext: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val scale = when {
        isDragSource -> 1.03f
        isDropTarget -> 0.97f
        else -> 1f
    }

    Box(
        modifier = modifier
            .zIndex(if (isDragSource) 20f else if (isDropTarget) 10f else 0f)
            .onGloballyPositioned { coords ->
                onBoundsChanged(slotIndex, coords.boundsInRoot())
            }
            .graphicsLayer {
                translationX = dragTranslation.x
                translationY = dragTranslation.y
                scaleX = scale
                scaleY = scale
            }
            .then(
                if (isCustomizing) {
                    Modifier.pointerInput(slotIndex, isCustomizing) {
                        detectDragGestures(
                            onDragStart = { onDragStart(slotIndex) },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                onDragMove(dragAmount)
                            },
                            onDragEnd = { onDragEnd() },
                            onDragCancel = { onDragEnd() }
                        )
                    }
                } else {
                    Modifier
                }
            )
            .then(
                when {
                    isDragSource -> Modifier.border(
                        width = 2.dp,
                        color = MaterialTheme.colorScheme.primary,
                        shape = RoundedCornerShape(18.dp)
                    )
                    isDropTarget -> Modifier.border(
                        width = 2.dp,
                        color = EmeraldEco,
                        shape = RoundedCornerShape(18.dp)
                    )
                    isCustomizing -> Modifier.border(
                        width = 1.5.dp,
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(18.dp)
                    )
                    else -> Modifier
                }
            )
    ) {
        content()

        if (isCustomizing) {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.94f),
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(6.dp)
                    .clip(RoundedCornerShape(50))
                    .clickable(onClick = onSwapWithNext)
                    .testTag("customize_swap_slot_$slotIndex")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DragIndicator,
                        contentDescription = "Drag ${cardType.label}",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = cardType.label,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1
                    )
                    Icon(
                        imageVector = Icons.Rounded.SwapHoriz,
                        contentDescription = "Swap ${cardType.label} position",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(13.dp)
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
    labelTint: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    valueTint: Color = MaterialTheme.colorScheme.tertiary,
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
                color = labelTint,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Text(
            text = value,
            style = if (compact) MaterialTheme.typography.labelLarge else MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = valueTint,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

private fun formatMediaDuration(ms: Long): String {
    val totalSeconds = (ms.coerceAtLeast(0L) / 1000L)
    val mins = totalSeconds / 60L
    val secs = totalSeconds % 60L
    return String.format(Locale.ENGLISH, "%d:%02d", mins, secs)
}

@Composable
private fun MusicMiniEqualizer(
    isPlaying: Boolean,
    tint: Color,
    modifier: Modifier = Modifier
) {
    if (!isPlaying) {
        CockpitThemeIcon(
            glyph = CockpitThemeGlyph.EQUALIZER,
            contentDescription = null,
            tint = tint.copy(alpha = 0.55f),
            modifier = modifier.size(14.dp)
        )
        return
    }
    val pulse = rememberInfiniteTransition(label = "music_mini_eq")
    val b1 by pulse.animateFloat(
        initialValue = 0.35f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(420), RepeatMode.Reverse),
        label = "eq1"
    )
    val b2 by pulse.animateFloat(
        initialValue = 0.95f,
        targetValue = 0.3f,
        animationSpec = infiniteRepeatable(tween(360), RepeatMode.Reverse),
        label = "eq2"
    )
    val b3 by pulse.animateFloat(
        initialValue = 0.45f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(tween(480), RepeatMode.Reverse),
        label = "eq3"
    )
    Row(
        modifier = modifier.height(12.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        listOf(b1, b2, b3, b1 * 0.85f).forEach { frac ->
            Box(
                modifier = Modifier
                    .width(2.2.dp)
                    .fillMaxHeight(frac.coerceIn(0.25f, 1f))
                    .clip(RoundedCornerShape(50))
                    .background(tint)
            )
        }
    }
}

@Composable
private fun MusicHeroCard(
    mediaState: UnifiedMediaState,
    onPrev: () -> Unit,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onSeekTo: (Long) -> Unit = {},
    onOpenMedia: () -> Unit,
    fillContainerHeight: Boolean = false,
    spaciousVerticalLayout: Boolean = false,
    classicCockpitMode: Boolean = false,
    modifier: Modifier = Modifier
) {
    val lookSpec = LocalCockpitLookSpec.current
    val viewport = LocalCockpitViewportSpec.current
    val isCompact = viewport.isTightHeight || viewport.isCompactWidth
    val progressFraction = if (mediaState.durationMs > 0L && !mediaState.isInAppRadio) {
        (mediaState.positionMs.toFloat() / mediaState.durationMs.toFloat()).coerceIn(0f, 1f)
    } else 0f
    val cardFill = when {
        lookSpec.homeCardUseDarkPanelInDay -> MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.78f)
        lookSpec.studioMinimalMode -> MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.08f)
        else -> MaterialTheme.colorScheme.surfaceContainer.copy(alpha = lookSpec.homeCardFillAlpha)
    }
    val statusBadgeText = remember(
        mediaState.isInAppRadio,
        mediaState.isBuffering,
        mediaState.isPlaying,
        mediaState.positionMs,
        mediaState.durationMs,
        mediaState.activeRadioStation
    ) {
        when {
            mediaState.isBuffering -> "BUFFERING"
            mediaState.isInAppRadio -> {
                val br = mediaState.activeRadioStation?.bitrate ?: 0
                if (br > 0) "LIVE · ${br}k" else "LIVE RADIO"
            }
            mediaState.durationMs > 0L ->
                "${formatMediaDuration(mediaState.positionMs)} / ${formatMediaDuration(mediaState.durationMs)}"
            mediaState.isPlaying -> "PLAYING"
            else -> "READY"
        }
    }

    val compactStylePad = remember { PlatformTextStyle(includeFontPadding = false) }
    val compactLineHeightStyle = remember {
        LineHeightStyle(
            alignment = LineHeightStyle.Alignment.Center,
            trim = LineHeightStyle.Trim.Both
        )
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = cardFill),
        shape = RoundedCornerShape(lookSpec.cardCornerRadius),
        border = BorderStroke(
            lookSpec.cardBorderWidth,
            MaterialTheme.colorScheme.outline.copy(alpha = (lookSpec.cardBorderAlpha * 0.78f).coerceIn(0.18f, 0.58f))
        ),
        modifier = modifier
            .then(if (fillContainerHeight) Modifier.fillMaxHeight() else Modifier.height(viewport.heroCardHeight))
            .clip(RoundedCornerShape(lookSpec.cardCornerRadius))
            .clickable(onClick = onOpenMedia)
            .testTag("media_cockpit_card")
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val tightCard = maxHeight < 96.dp
            if (spaciousVerticalLayout && maxHeight >= 210.dp) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = viewport.cardInnerPadding, vertical = 14.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.CenterHorizontally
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
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = statusBadgeText,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                            MusicMiniEqualizer(
                                isPlaying = mediaState.isPlaying,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        MediaMiniArtwork(
                            bitmap = mediaState.albumArt,
                            artworkUrl = mediaState.artworkUrl,
                            isRadio = mediaState.isInAppRadio,
                            isPlaying = mediaState.isPlaying,
                            sizeDp = if (this@BoxWithConstraints.maxHeight >= 290.dp) 84.dp else 64.dp
                        )
                        Text(
                            text = mediaState.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = mediaState.artist,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (progressFraction > 0f) {
                            LinearProgressIndicator(
                                progress = { progressFraction },
                                color = MaterialTheme.colorScheme.primary,
                                trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(4.dp)
                                    .clip(RoundedCornerShape(50))
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        IconButton(
                            onClick = onPrev,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("music_prev_button")
                        ) {
                            CockpitThemeIcon(
                                glyph = CockpitThemeGlyph.PREVIOUS,
                                contentDescription = "Previous Track",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = CircleShape,
                            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary),
                            modifier = Modifier
                                .size(54.dp)
                                .clip(CircleShape)
                                .clickable(onClick = onPlayPause)
                                .testTag("music_play_pause_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                if (mediaState.isBuffering) {
                                    CircularProgressIndicator(
                                        color = MaterialTheme.colorScheme.primary,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(22.dp)
                                    )
                                } else {
                                    CockpitThemeIcon(
                                        glyph = if (mediaState.isPlaying) CockpitThemeGlyph.PAUSE else CockpitThemeGlyph.PLAY,
                                        contentDescription = "Play or Pause",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                            }
                        }
                        IconButton(
                            onClick = onNext,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("music_next_button")
                        ) {
                            CockpitThemeIcon(
                                glyph = CockpitThemeGlyph.NEXT,
                                contentDescription = "Next Track",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                }
            } else if (classicCockpitMode) {
                // Refined Classic Cockpit Style Inner Music Experience:
                // 1) Top Source Pill + Animated Equalizer + Live/Elapsed Time Badge
                // 2) Middle Framed Artwork + Crisp 2-line Metadata + Balanced Transport Pill
                // 3) Bottom Interactive Seek/Progress Track
                val showProgressTrack = this@BoxWithConstraints.maxHeight >= 86.dp
                val artSize = when {
                    this@BoxWithConstraints.maxHeight < 92.dp -> 34.dp
                    isCompact -> 40.dp
                    else -> 46.dp
                }
                val ctrlBtnSize = if (tightCard || isCompact) 30.dp else 34.dp
                val playBtnSize = if (tightCard) 34.dp else if (isCompact) 36.dp else 40.dp
                val subtitleLine = remember(mediaState.artist, mediaState.album) {
                    if (mediaState.album.isNotBlank() && !mediaState.artist.contains(mediaState.album, ignoreCase = true)) {
                        "${mediaState.artist} · ${mediaState.album}"
                    } else {
                        mediaState.artist
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(
                            horizontal = viewport.cardInnerPadding,
                            vertical = if (tightCard) 5.dp else 7.dp
                        ),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    // 1. Source Pill & Live Status / Timer
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("music_classic_header"),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = if (lookSpec.studioMinimalMode) 0.42f else 0.62f),
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.34f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                CockpitThemeIcon(
                                    glyph = if (mediaState.isInAppRadio) CockpitThemeGlyph.RADIO else CockpitThemeGlyph.MUSIC_NOTE,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(11.dp)
                                )
                                Text(
                                    text = mediaState.sourceAppLabel.uppercase(),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 9.sp,
                                        lineHeight = 11.sp,
                                        platformStyle = compactStylePad,
                                        lineHeightStyle = compactLineHeightStyle
                                    ),
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.testTag("music_classic_time_badge")
                        ) {
                            MusicMiniEqualizer(
                                isPlaying = mediaState.isPlaying,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = statusBadgeText,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 9.sp,
                                    lineHeight = 11.sp,
                                    platformStyle = compactStylePad,
                                    lineHeightStyle = compactLineHeightStyle
                                ),
                                fontWeight = FontWeight.SemiBold,
                                color = if (mediaState.isPlaying) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                    }

                    // 2. Framed Artwork + Rich Metadata + Transport Pill
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(if (tightCard || isCompact) 7.dp else 10.dp)
                    ) {
                        MediaMiniArtwork(
                            bitmap = mediaState.albumArt,
                            artworkUrl = mediaState.artworkUrl,
                            isRadio = mediaState.isInAppRadio,
                            isPlaying = mediaState.isPlaying,
                            sizeDp = artSize
                        )

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = mediaState.title,
                                style = (if (tightCard || isCompact) MaterialTheme.typography.titleSmall else MaterialTheme.typography.titleMedium).copy(
                                    lineHeight = if (tightCard || isCompact) 16.sp else 18.sp,
                                    platformStyle = compactStylePad,
                                    lineHeightStyle = compactLineHeightStyle
                                ),
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = subtitleLine,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontSize = if (tightCard) 10.sp else 11.sp,
                                    lineHeight = 13.sp,
                                    platformStyle = compactStylePad,
                                    lineHeightStyle = compactLineHeightStyle
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = if (lookSpec.studioMinimalMode) 0.24f else 0.44f),
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(
                                0.8.dp,
                                MaterialTheme.colorScheme.outline.copy(alpha = 0.28f)
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 3.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                IconButton(
                                    onClick = onPrev,
                                    modifier = Modifier
                                        .size(ctrlBtnSize)
                                        .testTag("music_prev_button")
                                ) {
                                    CockpitThemeIcon(
                                        glyph = CockpitThemeGlyph.PREVIOUS,
                                        contentDescription = "Previous Track",
                                        tint = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.size(if (tightCard || isCompact) 16.dp else 18.dp)
                                    )
                                }
                                Surface(
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    shape = if (lookSpec.iconStyle == CockpitIconStyle.SPORT_ANGULAR) RoundedCornerShape(10.dp) else CircleShape,
                                    border = BorderStroke(1.3.dp, MaterialTheme.colorScheme.primary),
                                    modifier = Modifier
                                        .size(playBtnSize)
                                        .clip(if (lookSpec.iconStyle == CockpitIconStyle.SPORT_ANGULAR) RoundedCornerShape(10.dp) else CircleShape)
                                        .clickable(onClick = onPlayPause)
                                        .testTag("music_play_pause_button")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        if (mediaState.isBuffering) {
                                            CircularProgressIndicator(
                                                color = MaterialTheme.colorScheme.primary,
                                                strokeWidth = 1.8.dp,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        } else {
                                            CockpitThemeIcon(
                                                glyph = if (mediaState.isPlaying) CockpitThemeGlyph.PAUSE else CockpitThemeGlyph.PLAY,
                                                contentDescription = "Play or Pause",
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(if (tightCard || isCompact) 18.dp else 21.dp)
                                            )
                                        }
                                    }
                                }
                                IconButton(
                                    onClick = onNext,
                                    modifier = Modifier
                                        .size(ctrlBtnSize)
                                        .testTag("music_next_button")
                                ) {
                                    CockpitThemeIcon(
                                        glyph = CockpitThemeGlyph.NEXT,
                                        contentDescription = "Next Track",
                                        tint = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.size(if (tightCard || isCompact) 16.dp else 18.dp)
                                    )
                                }
                            }
                        }
                    }

                    // 3. Interactive Progress / Live Stream Track
                    if (showProgressTrack) {
                        val trackBrush = Brush.horizontalGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.primary,
                                MaterialTheme.colorScheme.tertiary
                            )
                        )
                        val fillFraction = when {
                            mediaState.isInAppRadio -> if (mediaState.isPlaying) 1f else 0.25f
                            mediaState.durationMs > 0L -> progressFraction.coerceAtLeast(0.02f)
                            else -> 0f
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .testTag("music_classic_progress_track")
                                .then(
                                    if (mediaState.durationMs > 0L && !mediaState.isInAppRadio) {
                                        Modifier.pointerInput(mediaState.durationMs) {
                                            detectTapGestures { offset ->
                                                val w = size.width.toFloat().coerceAtLeast(1f)
                                                val fraction = (offset.x / w).coerceIn(0f, 1f)
                                                onSeekTo((fraction * mediaState.durationMs).toLong())
                                            }
                                        }
                                    } else {
                                        Modifier
                                    }
                                ),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(3.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.24f))
                            ) {
                                if (fillFraction > 0f) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(fillFraction)
                                            .fillMaxHeight()
                                            .clip(RoundedCornerShape(50))
                                            .background(trackBrush)
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(
                            horizontal = viewport.cardInnerPadding,
                            vertical = if (tightCard || isCompact) 5.dp else 9.dp
                        ),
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
                        MusicMiniEqualizer(
                            isPlaying = mediaState.isPlaying,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(if (tightCard || isCompact) 6.dp else 10.dp)
                    ) {
                        MediaMiniArtwork(
                            bitmap = mediaState.albumArt,
                            artworkUrl = mediaState.artworkUrl,
                            isRadio = mediaState.isInAppRadio,
                            isPlaying = mediaState.isPlaying,
                            sizeDp = if (tightCard) 34.dp else if (isCompact) 40.dp else 50.dp
                        )

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(1.dp)
                        ) {
                            Text(
                                text = mediaState.title,
                                style = if (tightCard || isCompact) MaterialTheme.typography.titleSmall else MaterialTheme.typography.titleMedium,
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
                            if (progressFraction > 0f && !tightCard && !isCompact) {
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
                                modifier = Modifier
                                    .size(if (tightCard || isCompact) 32.dp else 38.dp)
                                    .testTag("music_prev_button")
                            ) {
                                CockpitThemeIcon(
                                    glyph = CockpitThemeGlyph.PREVIOUS,
                                    contentDescription = "Previous Track",
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(if (tightCard || isCompact) 18.dp else 21.dp)
                                )
                            }
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = CircleShape,
                                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary),
                                modifier = Modifier
                                    .size(if (tightCard) 34.dp else if (isCompact) 36.dp else 42.dp)
                                    .clip(CircleShape)
                                    .clickable(onClick = onPlayPause)
                                    .testTag("music_play_pause_button")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    CockpitThemeIcon(
                                        glyph = if (mediaState.isPlaying) CockpitThemeGlyph.PAUSE else CockpitThemeGlyph.PLAY,
                                        contentDescription = "Play or Pause",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(if (tightCard || isCompact) 18.dp else 22.dp)
                                    )
                                }
                            }
                            IconButton(
                                onClick = onNext,
                                modifier = Modifier
                                    .size(if (tightCard || isCompact) 32.dp else 38.dp)
                                    .testTag("music_next_button")
                            ) {
                                CockpitThemeIcon(
                                    glyph = CockpitThemeGlyph.NEXT,
                                    contentDescription = "Next Track",
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(if (tightCard || isCompact) 18.dp else 21.dp)
                                )
                            }
                        }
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
    isPlaying: Boolean = false,
    sizeDp: androidx.compose.ui.unit.Dp = 52.dp
) {
    val lookSpec = LocalCockpitLookSpec.current
    val artShape = RoundedCornerShape(
        if (lookSpec.iconStyle == CockpitIconStyle.SPORT_ANGULAR) 9.dp else 12.dp
    )
    Surface(
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
        shape = artShape,
        border = BorderStroke(
            width = if (isPlaying) 1.2.dp else 0.8.dp,
            color = if (isPlaying) MaterialTheme.colorScheme.primary.copy(alpha = 0.78f)
            else MaterialTheme.colorScheme.outline.copy(alpha = 0.30f)
        ),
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
                CockpitThemeIcon(
                    glyph = if (isRadio) CockpitThemeGlyph.RADIO else CockpitThemeGlyph.MUSIC_NOTE,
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
    fillContainerHeight: Boolean = false,
    borderless: Boolean = false,
    spaciousVerticalLayout: Boolean = false,
    modifier: Modifier = Modifier
) {
    val lookSpec = LocalCockpitLookSpec.current
    val viewport = LocalCockpitViewportSpec.current
    val isCompact = viewport.isTightHeight || viewport.isCompactWidth
    val surfaceColor = MaterialTheme.colorScheme.surfaceContainer
    val borderlessDaySport = borderless && lookSpec.homeCardUseDarkPanelInDay && !isNight
    val primaryTextColor = if (borderlessDaySport) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.onSurface
    val secondaryTextColor = if (borderlessDaySport) MaterialTheme.colorScheme.onBackground.copy(alpha = 0.74f) else MaterialTheme.colorScheme.onSurfaceVariant
    val highlightAccentColor = if (borderlessDaySport) Color(0xFF9E7A2B) else MaterialTheme.colorScheme.primary
    val tempColor = if (borderlessDaySport) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.tertiary

    val scrimBrush = remember(surfaceColor, borderless, borderlessDaySport) {
        val alphaTop = when {
            borderlessDaySport -> 0.04f
            borderless -> 0.08f
            else -> 0.20f
        }
        Brush.horizontalGradient(
            colors = listOf(
                surfaceColor.copy(alpha = alphaTop),
                surfaceColor.copy(alpha = alphaTop * 0.45f),
                Color.Transparent
            )
        )
    }

    val cardFill = when {
        borderless -> Color.Transparent
        lookSpec.homeCardUseDarkPanelInDay -> MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.78f)
        lookSpec.studioMinimalMode -> MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.08f)
        else -> MaterialTheme.colorScheme.surfaceContainer.copy(alpha = lookSpec.homeCardFillAlpha)
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = cardFill),
        shape = RoundedCornerShape(lookSpec.cardCornerRadius),
        border = if (borderless) null else BorderStroke(
            lookSpec.cardBorderWidth,
            MaterialTheme.colorScheme.outline.copy(alpha = (lookSpec.cardBorderAlpha * 0.78f).coerceIn(0.18f, 0.58f))
        ),
        modifier = modifier
            .then(if (fillContainerHeight) Modifier.fillMaxHeight() else Modifier.height(viewport.heroCardHeight))
            .clip(RoundedCornerShape(lookSpec.cardCornerRadius))
            .clickable(onClick = onOpenDetails)
            .testTag("weather_cockpit_card")
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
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

            if (spaciousVerticalLayout && maxHeight >= 210.dp) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = viewport.cardInnerPadding, vertical = 14.dp),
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
                                tint = if (weather.isUsingGps) EmeraldEco else highlightAccentColor,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = weather.cityName,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = primaryTextColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (weather.isUsingGps) {
                                Surface(
                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f),
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Text(
                                        text = "GPS",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                    )
                                }
                            }
                        }
                        Icon(
                            imageVector = weatherIconForCode(weather.weatherCode),
                            contentDescription = weather.conditionLabel,
                            tint = highlightAccentColor,
                            modifier = Modifier.size(28.dp)
                        )
                    }

                    if (weather.isLoaded && weather.tempC != null) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "${weather.tempC}°C",
                                style = MaterialTheme.typography.displayMedium.copy(
                                    fontSize = 40.sp,
                                    lineHeight = 44.sp
                                ),
                                fontWeight = FontWeight.Bold,
                                color = tempColor,
                                maxLines = 1
                            )
                            Text(
                                text = weather.conditionLabel,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = primaryTextColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            val hiLoText = buildString {
                                if (weather.maxTempC != null && weather.minTempC != null) {
                                    append("High ${weather.maxTempC}° · Low ${weather.minTempC}°")
                                }
                                weather.feelsLikeC?.let {
                                    if (isNotEmpty()) append(" · ")
                                    append("Feels $it°")
                                }
                            }
                            if (hiLoText.isNotBlank()) {
                                Text(
                                    text = hiLoText,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = secondaryTextColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(end = 44.dp)
                                .testTag("weather_details_strip"),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Rounded.WaterDrop, contentDescription = "Humidity", tint = highlightAccentColor, modifier = Modifier.size(14.dp))
                                    Text(
                                        text = weather.humidityPercent?.let { "$it% RH" } ?: "--%",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = secondaryTextColor,
                                        maxLines = 1
                                    )
                                }
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Rounded.Air, contentDescription = "Wind Speed", tint = highlightAccentColor, modifier = Modifier.size(14.dp))
                                    Text(
                                        text = weather.windSpeedKmh?.let { "$it km/h" } ?: "--",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = secondaryTextColor,
                                        maxLines = 1
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = weather.precipitationProbPercent?.let { "Rain $it%" }
                                        ?: weather.cloudCoverPercent?.let { "Cloud $it%" }
                                        ?: "Clear air",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = secondaryTextColor,
                                    maxLines = 1,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = weather.pressureHpa?.let { "$it hPa" } ?: "",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = secondaryTextColor,
                                    maxLines = 1,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "--°C",
                                style = MaterialTheme.typography.displaySmall,
                                color = primaryTextColor
                            )
                            Text(
                                text = if (hasPermissionProvider()) "Tap for local weather…" else "Tap to enable GPS weather",
                                style = MaterialTheme.typography.bodySmall,
                                color = secondaryTextColor
                            )
                        }
                    }
                }
            } else {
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
                                tint = if (weather.isUsingGps) EmeraldEco else highlightAccentColor,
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
                                color = primaryTextColor,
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
                            tint = highlightAccentColor,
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
                                color = tempColor,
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
                                color = secondaryTextColor,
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
                                    tint = highlightAccentColor,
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
                                    color = secondaryTextColor,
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
                                    tint = highlightAccentColor,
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
                                    color = secondaryTextColor,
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
                                    color = secondaryTextColor,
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
                                color = primaryTextColor
                            )
                            Text(
                                text = if (hasPermissionProvider()) "Tap for local weather…" else "Tap to enable GPS weather",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    lineHeight = 11.sp,
                                    platformStyle = compactStylePad,
                                    lineHeightStyle = compactLineHeightStyle
                                ),
                                color = secondaryTextColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeSeamlessNavigationCard(
    profile: VehicleProfile,
    effectiveDarkMode: Boolean,
    telemetryProvider: () -> LiveTelemetry,
    selectedPlace: MapSearchPlace?,
    searchResults: List<MapSearchPlace>,
    activeRoute: ActiveRouteInfo?,
    onPlaceSelected: (MapSearchPlace) -> Unit,
    onClearRoute: () -> Unit,
    onStartGuidance: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenFullMap: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lookSpec = LocalCockpitLookSpec.current
    val unitSystem = profile.resolvedUnitSystem
    val liveTel = telemetryProvider()
    val cornerRadius = lookSpec.cardCornerRadius
    val firstStep = activeRoute?.steps?.firstOrNull()?.instruction
    val bannerTitle = when {
        !firstStep.isNullOrBlank() -> firstStep
        activeRoute != null -> "Route to ${activeRoute.destinationName}"
        else -> "Google Maps Navigation"
    }
    val bannerSub = when {
        activeRoute != null -> "${activeRoute.destinationName} · ${CockpitFormatters.formatDistance(activeRoute.distanceKm, unitSystem)} · ${activeRoute.durationMinutes} min"
        else -> "Tap search icon to set destination"
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(cornerRadius))
            .testTag("dashboard_seamless_nav_card")
    ) {
        EmbeddedCockpitMap(
            carLatitude = liveTel.latitude,
            carLongitude = liveTel.longitude,
            searchPlaces = searchResults,
            selectedPlace = selectedPlace,
            activeRoute = activeRoute,
            darkTheme = effectiveDarkMode,
            onPlaceSelected = onPlaceSelected,
            onClearRoute = onClearRoute,
            onStartGoogleMaps = onStartGuidance,
            compactSeamlessMode = true,
            modifier = Modifier.fillMaxSize()
        )

        // Top sleek borderless directions banner + search button
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.84f),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp)
                .clip(RoundedCornerShape(16.dp))
                .clickable(onClick = onOpenFullMap)
                .testTag("dashboard_nav_directions_banner")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 10.dp, end = 4.dp, top = 5.dp, bottom = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.size(34.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (activeRoute != null) Icons.Rounded.TurnRight else Icons.Rounded.Directions,
                            contentDescription = "Directions",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = bannerTitle,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = bannerSub,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (activeRoute != null) {
                    IconButton(
                        onClick = onStartGuidance,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("dashboard_nav_start_guidance_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Navigation,
                            contentDescription = "Start Navigation",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }

                IconButton(
                    onClick = onOpenSearch,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("dashboard_nav_search_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = "Search Location",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeNavSearchDialog(
    searchResults: List<MapSearchPlace>,
    destinations: List<QuickDestination>,
    isSearching: Boolean,
    onSearch: (String) -> Unit,
    onFindFuel: () -> Unit,
    onFindEv: () -> Unit,
    onSelectPlace: (MapSearchPlace) -> Unit,
    onSelectDestination: (QuickDestination) -> Unit,
    onOpenFullMap: () -> Unit,
    onDismiss: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    val lookSpec = LocalCockpitLookSpec.current

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            shape = RoundedCornerShape(lookSpec.cardCornerRadius),
            border = BorderStroke(lookSpec.cardBorderWidth, MaterialTheme.colorScheme.primary.copy(alpha = 0.50f)),
            modifier = Modifier
                .fillMaxWidth(0.90f)
                .widthIn(max = 560.dp)
                .padding(12.dp)
                .testTag("home_nav_search_dialog")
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
                    Text(
                        text = "Search Destination",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close Search",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it.take(80) },
                    placeholder = { Text("Search address, city, or landmark…") },
                    singleLine = true,
                    trailingIcon = {
                        IconButton(
                            onClick = { if (query.isNotBlank()) onSearch(query.trim()) },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            if (isSearching) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                            } else {
                                Icon(Icons.Rounded.Search, contentDescription = "Search")
                            }
                        }
                    },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(
                        onSearch = { if (query.isNotBlank()) onSearch(query.trim()) }
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_nav_search_input")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilledTonalButton(
                        onClick = onFindFuel,
                        shape = RoundedCornerShape(lookSpec.buttonCornerRadius),
                        modifier = Modifier
                            .weight(1f)
                            .height(42.dp)
                    ) {
                        Icon(Icons.Rounded.LocalGasStation, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("Fuel Nearby", maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    FilledTonalButton(
                        onClick = onFindEv,
                        shape = RoundedCornerShape(lookSpec.buttonCornerRadius),
                        modifier = Modifier
                            .weight(1f)
                            .height(42.dp)
                    ) {
                        Icon(Icons.Rounded.EvStation, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("EV Charger", maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }

                if (searchResults.isNotEmpty()) {
                    Text(
                        text = "Search Results",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 180.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(searchResults.take(6), key = { "${it.id}_${it.lat}_${it.lon}" }) { place ->
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceContainer,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onSelectPlace(place) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Place,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = place.name,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (place.address.isNotBlank()) {
                                            Text(
                                                text = place.address,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                    Icon(
                                        imageVector = Icons.Rounded.TurnRight,
                                        contentDescription = "Route",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                } else if (destinations.isNotEmpty()) {
                    Text(
                        text = "Saved Destinations",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 160.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(destinations.take(5), key = { it.id }) { dest ->
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceContainer,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onSelectDestination(dest) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = categoryIcon(dest.resolvedCategory),
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = dest.label,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = dest.addressQuery,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.Rounded.History,
                                        contentDescription = "Route",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onOpenFullMap) {
                        Text("Open Full Map")
                    }
                    Button(
                        onClick = {
                            if (query.isNotBlank()) onSearch(query.trim()) else onDismiss()
                        },
                        shape = RoundedCornerShape(lookSpec.buttonCornerRadius)
                    ) {
                        Text(if (query.isNotBlank()) "Search" else "Done")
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

