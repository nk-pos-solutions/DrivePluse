package com.example

import android.Manifest
import android.app.Activity
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.local.DriveDatabase
import com.example.data.local.DriveLocalRepository
import com.example.data.model.CockpitLook
import com.example.data.model.TimeOfDayPhase
import com.example.ui.components.InAppPortalOverlay
import com.example.ui.components.LuxuryCockpitBackground
import com.example.ui.components.VoiceCommandOverlay
import com.example.ui.screens.AppsLauncherScreen
import com.example.ui.screens.ClimateHubScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.FuelTrackerScreen
import com.example.ui.screens.GarageScreen
import com.example.ui.screens.InfotainmentBottomDock
import com.example.ui.screens.InfotainmentTab
import com.example.ui.screens.InfotainmentTopBar
import com.example.ui.screens.MediaConsoleScreen
import com.example.ui.screens.NavigationHubScreen
import com.example.ui.screens.PhoneDialerScreen
import com.example.ui.screens.TripStatisticsScreen
import com.example.ui.screens.VehicleStartupScreen
import com.example.ui.screens.resolveWallpaperDrawable
import com.example.ui.theme.OryntiqOneTheme
import com.example.ui.theme.LocalAnimatedVisibilityScope
import com.example.ui.theme.LocalCockpitViewportSpec
import com.example.ui.theme.LocalSharedTransitionScope
import com.example.ui.theme.computeCockpitViewportSpec
import com.example.ui.viewmodel.CockpitViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            InfotainmentRoot()
        }
    }
}

@Composable
fun InfotainmentRoot(
    startWithIgnitionSequence: Boolean = true
) {
    val viewModel: CockpitViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val db = DriveDatabase.getInstance(app.applicationContext)
                CockpitViewModel(
                    repository = DriveLocalRepository(db),
                    appContext = app.applicationContext
                )
            }
        }
    )

    val profile by viewModel.vehicleProfile.collectAsStateWithLifecycle()
    val driverProfile by viewModel.driverProfile.collectAsStateWithLifecycle()
    val displayAutomation by viewModel.displayAutomation.collectAsStateWithLifecycle()
    var showStartupScreen by rememberSaveable { mutableStateOf(startWithIgnitionSequence) }

    OryntiqOneTheme(
        darkTheme = displayAutomation.effectiveDarkMode,
        look = profile.resolvedLook
    ) {
        Crossfade(
            targetState = showStartupScreen,
            animationSpec = tween(durationMillis = 480),
            label = "infotainment_startup_crossfade"
        ) { showingStartup ->
            if (showingStartup) {
                VehicleStartupScreen(
                    profile = profile,
                    driverName = driverProfile.driverName,
                    darkTheme = displayAutomation.effectiveDarkMode,
                    onStartupComplete = { showStartupScreen = false }
                )
            } else {
                InfotainmentShell(
                    viewModel = viewModel,
                    displayAutomation = displayAutomation
                )
            }
        }
    }
}

@Composable
private fun InfotainmentShell(
    viewModel: CockpitViewModel,
    displayAutomation: com.example.data.model.DisplayAutomationStatus
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val navController = rememberNavController()

    val profile by viewModel.vehicleProfile.collectAsStateWithLifecycle()
    val driverProfile by viewModel.driverProfile.collectAsStateWithLifecycle()
    val fuelLogs by viewModel.fuelLogs.collectAsStateWithLifecycle()
    val destinations by viewModel.destinations.collectAsStateWithLifecycle()
    val trips by viewModel.trips.collectAsStateWithLifecycle()
    val telemetryState = viewModel.telemetry.collectAsStateWithLifecycle()
    val analyticsState = viewModel.fuelAnalytics.collectAsStateWithLifecycle()
    val weather by viewModel.weather.collectAsStateWithLifecycle()
    val connectivity by viewModel.connectivity.collectAsStateWithLifecycle()
    val unifiedMedia by viewModel.unifiedMedia.collectAsStateWithLifecycle()
    val mapSearchResults by viewModel.mapSearchResults.collectAsStateWithLifecycle()
    val selectedPlace by viewModel.selectedPlace.collectAsStateWithLifecycle()
    val activeRoute by viewModel.activeRoute.collectAsStateWithLifecycle()
    val isSearchingMap by viewModel.isSearchingMap.collectAsStateWithLifecycle()
    val isCalculatingRoute by viewModel.isCalculatingRoute.collectAsStateWithLifecycle()
    val radioStations by viewModel.radioStations.collectAsStateWithLifecycle()
    val selectedRadioTag by viewModel.selectedRadioTag.collectAsStateWithLifecycle()
    val isLoadingRadio by viewModel.isLoadingRadio.collectAsStateWithLifecycle()
    val installedCarApps by viewModel.installedCarApps.collectAsStateWithLifecycle()
    val selectedReviewTripId by viewModel.selectedReviewTripId.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()
    val inAppPortalRequest by viewModel.inAppPortalRequest.collectAsStateWithLifecycle()
    val inAppGuidanceModeLabel by viewModel.inAppGuidanceModeLabel.collectAsStateWithLifecycle()
    val voiceUiState by viewModel.voiceUiState.collectAsStateWithLifecycle()
    val hasAudioPermission by viewModel.hasAudioPermission.collectAsStateWithLifecycle()
    val phoneContacts by viewModel.phoneContacts.collectAsStateWithLifecycle()
    val recentCalls by viewModel.recentCalls.collectAsStateWithLifecycle()
    val activeCall by viewModel.activeCall.collectAsStateWithLifecycle()
    val climateState by viewModel.climateState.collectAsStateWithLifecycle()

    var showAddFuelSheet by remember { mutableStateOf(false) }
    var isBottomDockMinimized by rememberSaveable { mutableStateOf(false) }
    var customizeLayoutTrigger by remember { mutableIntStateOf(0) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        val granted = result[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            result[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        viewModel.onLocationPermissionResult(granted)
        if (!granted) {
            scope.launchSnackbar(snackbarHostState, "Location permission denied. Speedometer inactive.")
        }
    }

    val audioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        viewModel.onAudioPermissionResult(granted)
    }

    val requestLocation = {
        permissionLauncher.launch(
            arrayOf(
                Manifest.permission.ACCESS_COARSE_LOCATION,
                Manifest.permission.ACCESS_FINE_LOCATION
            )
        )
    }

    val triggerVoiceControl = {
        if (hasAudioPermission) {
            viewModel.openVoiceCommandOverlay(autoStartListening = true)
        } else {
            viewModel.openVoiceCommandOverlay(autoStartListening = false)
            audioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    DisposableEffect(lifecycleOwner, viewModel) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshSystemIntegrations()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    DisposableEffect(profile.keepScreenAwake) {
        val window = (context as? Activity)?.window
        if (profile.keepScreenAwake) {
            window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        } else {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        onDispose {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: InfotainmentTab.HOME.route

    val navigateToRoute: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val navigateToTab: (InfotainmentTab) -> Unit = { tab ->
        navigateToRoute(tab.route)
    }

    LaunchedEffect(viewModel) {
        viewModel.openTripReviewEvent.collect {
            navigateToTab(InfotainmentTab.TRIPS)
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.navigateToRouteEvent.collect { route ->
            navigateToRoute(route)
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.toggleDashboardCustomizeEvent.collect {
            customizeLayoutTrigger++
        }
    }

    var hasAutoLoadedDefaultRoute by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(driverProfile.autoLoadDefaultRoute) {
        if (driverProfile.autoLoadDefaultRoute && !hasAutoLoadedDefaultRoute) {
            viewModel.telemetry.first { it.hasGpsFix }
            if (activeRoute == null && !hasAutoLoadedDefaultRoute) {
                hasAutoLoadedDefaultRoute = true
                viewModel.launchDefaultDriverRoute()
            }
        }
    }

    val effectiveDark = displayAutomation.effectiveDarkMode
    val timePhase = displayAutomation.timeOfDayPhase
    val activeLook = profile.resolvedLook
    val wallpaperRes = resolveWallpaperDrawable(profile.resolvedWallpaper, effectiveDark, timePhase, activeLook)
    val bgColor = MaterialTheme.colorScheme.background

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(bgColor)
    ) {
        val viewportSpec = remember(maxWidth, maxHeight) {
            computeCockpitViewportSpec(maxWidth, maxHeight)
        }
        CompositionLocalProvider(LocalCockpitViewportSpec provides viewportSpec) {
            LuxuryCockpitBackground(
                look = activeLook,
                darkTheme = effectiveDark,
                timePhase = timePhase,
                wallpaperRes = wallpaperRes,
                modifier = Modifier.fillMaxSize()
            )
            Scaffold(
                containerColor = Color.Transparent,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                modifier = Modifier.fillMaxSize(),
            topBar = {
                InfotainmentTopBar(
                    currentRoute = currentRoute,
                    darkMode = effectiveDark,
                    themeMode = displayAutomation.mode,
                    timezoneId = profile.timezoneId,
                    connectivity = connectivity,
                    onHomeClick = { navigateToTab(InfotainmentTab.HOME) },
                    onSearchClick = { navigateToTab(InfotainmentTab.NAVIGATION) },
                    onVoiceClick = triggerVoiceControl,
                    onToggleDarkMode = viewModel::toggleDarkMode
                )
            },
            bottomBar = {
                InfotainmentBottomDock(
                    currentRoute = currentRoute,
                    powertrain = profile.resolvedPowertrain,
                    isMinimized = isBottomDockMinimized,
                    onToggleMinimized = { isBottomDockMinimized = !isBottomDockMinimized },
                    onSelectTab = navigateToTab,
                    onPhoneClick = { navigateToRoute("phone") }
                )
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                @OptIn(ExperimentalSharedTransitionApi::class)
                SharedTransitionLayout(modifier = Modifier.fillMaxSize()) {
                    CompositionLocalProvider(LocalSharedTransitionScope provides this) {
                        NavHost(
                            navController = navController,
                            startDestination = InfotainmentTab.HOME.route,
                            enterTransition = {
                                fadeIn(animationSpec = tween(220)) +
                                    scaleIn(initialScale = 0.97f, animationSpec = tween(220))
                            },
                            exitTransition = {
                                fadeOut(animationSpec = tween(180))
                            },
                            popEnterTransition = {
                                fadeIn(animationSpec = tween(220)) +
                                    scaleIn(initialScale = 0.97f, animationSpec = tween(220))
                            },
                            popExitTransition = {
                                fadeOut(animationSpec = tween(180))
                            },
                            modifier = Modifier.fillMaxSize()
                        ) {
                            composable(InfotainmentTab.HOME.route) {
                                CompositionLocalProvider(LocalAnimatedVisibilityScope provides this) {
                                    DashboardScreen(
                                        profile = profile,
                                        effectiveDarkMode = effectiveDark,
                                        analyticsProvider = { analyticsState.value },
                                        telemetryProvider = { telemetryState.value },
                                        weather = weather,
                                        mediaState = unifiedMedia,
                                        activeRoute = activeRoute,
                                        destinations = destinations,
                                        trips = trips,
                                        fuelLogs = fuelLogs,
                                        mapSearchResults = mapSearchResults,
                                        selectedMapPlace = selectedPlace,
                                        isSearchingMap = isSearchingMap,
                                        externalCustomizeTrigger = customizeLayoutTrigger,
                                        onRequestLocationPermission = requestLocation,
                                        onLockGpsPin = viewModel::lockGpsPin,
                                        onStartTrip = viewModel::startTrip,
                                        onTogglePauseTrip = viewModel::togglePauseTrip,
                                        onSaveTrip = viewModel::finishAndSaveTrip,
                                        onDiscardTrip = viewModel::discardTrip,
                                        onMediaPlayPause = viewModel::mediaPlayPause,
                                        onMediaPrev = viewModel::mediaSkipPrevious,
                                        onMediaNext = viewModel::mediaSkipNext,
                                        onMediaSeekTo = viewModel::mediaSeekTo,
                                        onSearchMapPlaces = viewModel::searchMapPlaces,
                                        onSelectMapPlace = viewModel::selectAndRouteToPlace,
                                        onClearActiveRoute = viewModel::clearActiveRoute,
                                        onRouteToDestination = viewModel::routeToSavedDestination,
                                        onFindFuelInMap = { viewModel.searchNearbyEssential("fuel", "Fuel Station") },
                                        onFindEvInMap = { viewModel.searchNearbyEssential("charging_station", "EV Charger") },
                                        onOpenFuelLogSheet = {
                                            showAddFuelSheet = true
                                            navigateToTab(InfotainmentTab.FUEL)
                                        },
                                        onOpenFuelTab = { navigateToTab(InfotainmentTab.FUEL) },
                                        onOpenTripsTab = { navigateToTab(InfotainmentTab.TRIPS) },
                                        onOpenNavTab = { navigateToTab(InfotainmentTab.NAVIGATION) },
                                        onStartInAppGuidance = {
                                            viewModel.startInAppNavigationGuidance("ORYNTIQ Navigation")
                                        },
                                        onOpenMediaTab = { navigateToTab(InfotainmentTab.MEDIA) },
                                        onOpenSettingsTab = { navigateToTab(InfotainmentTab.SETTINGS) },
                                        onOpenVoiceControl = triggerVoiceControl,
                                        onDismissVoiceTelemetryAlert = viewModel::clearVoiceTelemetryBanner,
                                        onSaveCardOrder = viewModel::updateDashboardCardOrder,
                                        onResetCardOrder = viewModel::resetDashboardCardOrder,
                                        onRefreshWeather = viewModel::refreshCurrentLocationWeather,
                                        onShowMessage = { msg -> scope.launchSnackbar(snackbarHostState, msg) }
                                    )
                                }
                            }
                            composable(InfotainmentTab.CLIMATE.route) {
                                CompositionLocalProvider(LocalAnimatedVisibilityScope provides this) {
                                    ClimateHubScreen(
                                        climateState = climateState,
                                        unitSystem = profile.resolvedUnitSystem,
                                        onDriverTempChange = viewModel::updateTargetTemperature,
                                        onPassengerTempChange = viewModel::updatePassengerTemperature,
                                        onToggleAcPower = viewModel::toggleAcPower,
                                        onToggleAuto = viewModel::toggleAutoClimate,
                                        onToggleSync = viewModel::toggleSyncClimate,
                                        onToggleMaxAc = viewModel::toggleMaxAc,
                                        onToggleRecirculation = viewModel::toggleAirRecirculation,
                                        onToggleWindshieldDefrost = viewModel::toggleWindshieldDefrost,
                                        onToggleRearDefrost = viewModel::toggleRearDefrost,
                                        onToggleHeatedSteeringWheel = viewModel::toggleHeatedSteeringWheel,
                                        onFanSpeedChange = viewModel::updateFanSpeed,
                                        onDriverSeatHeatingChange = viewModel::updateDriverSeatHeating,
                                        onPassengerSeatHeatingChange = viewModel::updatePassengerSeatHeating,
                                        onDriverSeatCoolingChange = viewModel::updateDriverSeatCooling,
                                        onPassengerSeatCoolingChange = viewModel::updatePassengerSeatCooling,
                                        onAirflowDirectionChange = viewModel::setAirflowDirection,
                                        onApplyPreset = viewModel::applyClimatePreset
                                    )
                                }
                            }
                            composable(InfotainmentTab.NAVIGATION.route) {
                                CompositionLocalProvider(LocalAnimatedVisibilityScope provides this) {
                                    NavigationHubScreen(
                                        profile = profile,
                                        effectiveDarkMode = effectiveDark,
                                        analytics = analyticsState.value,
                                        telemetry = telemetryState.value,
                                        searchResults = mapSearchResults,
                                        selectedPlace = selectedPlace,
                                        activeRoute = activeRoute,
                                        isSearchingMap = isSearchingMap,
                                        isCalculatingRoute = isCalculatingRoute,
                                        destinations = destinations,
                                        trips = trips,
                                        inAppGuidanceModeLabel = inAppGuidanceModeLabel,
                                        onStartInAppGuidance = viewModel::startInAppNavigationGuidance,
                                        onStopInAppGuidance = viewModel::stopInAppNavigationGuidance,
                                        onSearchPlaces = viewModel::searchMapPlaces,
                                        onSearchNearby = viewModel::searchNearbyEssential,
                                        onSelectPlace = viewModel::selectAndRouteToPlace,
                                        onClearRoute = viewModel::clearActiveRoute,
                                        onAddDestination = viewModel::addDestination,
                                        onTogglePin = viewModel::toggleDestinationPinned,
                                        onDeleteDestination = viewModel::deleteDestination,
                                        onDeleteTrip = viewModel::deleteTrip,
                                        onOpenTripStatistics = { tripId ->
                                            viewModel.selectReviewTrip(tripId)
                                            navigateToTab(InfotainmentTab.TRIPS)
                                        },
                                        onShowMessage = { msg -> scope.launchSnackbar(snackbarHostState, msg) }
                                    )
                                }
                            }
                            composable(InfotainmentTab.FUEL.route) {
                                CompositionLocalProvider(LocalAnimatedVisibilityScope provides this) {
                                    FuelTrackerScreen(
                                        profile = profile,
                                        analytics = analyticsState.value,
                                        fuelLogs = fuelLogs,
                                        trips = trips,
                                        showAddSheetExternal = showAddFuelSheet,
                                        onDismissAddSheetExternal = { showAddFuelSheet = false },
                                        onOpenAddSheet = { showAddFuelSheet = true },
                                        onAddEnergyLog = viewModel::addEnergyLog,
                                        onQuickAdjustFuel = viewModel::quickAdjustFuel,
                                        onQuickAdjustBattery = viewModel::quickAdjustBattery,
                                        onDeleteFuelLog = viewModel::deleteFuelLog,
                                        onShowMessage = { msg -> scope.launchSnackbar(snackbarHostState, msg) }
                                    )
                                }
                            }
                            composable(InfotainmentTab.TRIPS.route) {
                                CompositionLocalProvider(LocalAnimatedVisibilityScope provides this) {
                                    TripStatisticsScreen(
                                        profile = profile,
                                        trips = trips,
                                        fuelLogs = fuelLogs,
                                        telemetry = telemetryState.value,
                                        analytics = analyticsState.value,
                                        effectiveDarkMode = effectiveDark,
                                        selectedTripId = selectedReviewTripId,
                                        onSelectTrip = viewModel::selectReviewTrip,
                                        onDeleteTrip = viewModel::deleteTrip,
                                        onBackToCockpit = { navigateToTab(InfotainmentTab.HOME) },
                                        onOpenFuelTab = { navigateToTab(InfotainmentTab.FUEL) },
                                        onShowMessage = { msg -> scope.launchSnackbar(snackbarHostState, msg) }
                                    )
                                }
                            }
                            composable(InfotainmentTab.MEDIA.route) {
                                CompositionLocalProvider(LocalAnimatedVisibilityScope provides this) {
                                    MediaConsoleScreen(
                                        mediaState = unifiedMedia,
                                        radioStations = radioStations,
                                        selectedRadioTag = selectedRadioTag,
                                        isLoadingRadio = isLoadingRadio,
                                        installedCarApps = installedCarApps,
                                        onOpenPortalService = viewModel::openInAppPortal,
                                        onPlayPause = viewModel::mediaPlayPause,
                                        onSkipNext = viewModel::mediaSkipNext,
                                        onSkipPrevious = viewModel::mediaSkipPrevious,
                                        onSeekTo = viewModel::mediaSeekTo,
                                        onSelectSessionPackage = viewModel::selectMediaSessionPackage,
                                        onSelectRadioGenre = { tag -> viewModel.loadRadioStations(tag = tag) },
                                        onSearchRadio = { query -> viewModel.loadRadioStations(query = query) },
                                        onPlayRadioStation = viewModel::playRadioStation,
                                        onShowMessage = { msg -> scope.launchSnackbar(snackbarHostState, msg) }
                                    )
                                }
                            }
                            composable(InfotainmentTab.APPS.route) {
                                CompositionLocalProvider(LocalAnimatedVisibilityScope provides this) {
                                    AppsLauncherScreen(
                                        installedCarApps = installedCarApps,
                                        hasMediaSyncAccess = unifiedMedia.hasNotificationAccess,
                                        connectivity = connectivity,
                                        onOpenNavigation = { navigateToTab(InfotainmentTab.NAVIGATION) },
                                        onOpenFuel = { navigateToTab(InfotainmentTab.FUEL) },
                                        onOpenTrips = { navigateToTab(InfotainmentTab.TRIPS) },
                                        onOpenMedia = { navigateToTab(InfotainmentTab.MEDIA) },
                                        onOpenPhone = { navigateToRoute("phone") },
                                        onOpenPortalService = viewModel::openInAppPortal,
                                        onOpenSettings = { navigateToTab(InfotainmentTab.SETTINGS) },
                                        onShowMessage = { msg -> scope.launchSnackbar(snackbarHostState, msg) }
                                    )
                                }
                            }
                            composable("phone") {
                                CompositionLocalProvider(LocalAnimatedVisibilityScope provides this) {
                                    PhoneDialerScreen(
                                        contacts = phoneContacts,
                                        recentCalls = recentCalls,
                                        activeCall = activeCall,
                                        onPlaceCall = viewModel::placeInAppCall,
                                        onEndCall = viewModel::endInAppCall,
                                        onToggleMute = viewModel::toggleCallMute,
                                        onToggleSpeaker = viewModel::toggleCallSpeaker,
                                        onAddContact = viewModel::addPhoneContact
                                    )
                                }
                            }
                            composable(InfotainmentTab.SETTINGS.route) {
                                CompositionLocalProvider(LocalAnimatedVisibilityScope provides this) {
                                    GarageScreen(
                                        profile = profile,
                                        driverProfile = driverProfile,
                                        destinations = destinations,
                                        automationStatus = displayAutomation,
                                        isBusy = isBusy,
                                        hasMediaSyncAccess = unifiedMedia.hasNotificationAccess,
                                        onSelectLook = viewModel::selectCockpitLook,
                                        onSelectWallpaper = viewModel::selectWallpaper,
                                        onSelectGaugeStyle = viewModel::selectGaugeStyle,
                                        onSelectThemeMode = { mode, darkOverride ->
                                            if (darkOverride != null) {
                                                viewModel.setDisplayThemeModeWithOverride(mode, darkOverride)
                                            } else {
                                                viewModel.setDisplayThemeMode(mode)
                                            }
                                        },
                                        onShowMessage = { msg -> scope.launchSnackbar(snackbarHostState, msg) },
                                        onSaveDriverProfile = viewModel::updateDriverProfile,
                                        onLaunchDefaultRoute = {
                                            viewModel.launchDefaultDriverRoute()
                                            navigateToTab(InfotainmentTab.NAVIGATION)
                                        },
                                        onUpdateSpeedLimitAlert = viewModel::updateSpeedLimitAlert,
                                        onUpdateVehicleColor = viewModel::updateVehicleColor,
                                        onSimulateAmbientLux = viewModel::simulateAmbientLux,
                                        onSelectStyle = viewModel::selectCockpitStyle,
                                        onSaveProfile = viewModel::updateVehicleProfile,
                                        onBackToCockpit = { navigateToTab(InfotainmentTab.HOME) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
            InAppPortalOverlay(
                request = inAppPortalRequest,
                onSwitchService = { svc, query -> viewModel.openInAppPortal(svc, query) },
                onClose = viewModel::closeInAppPortal
            )
            VoiceCommandOverlay(
                voiceState = voiceUiState,
                hasAudioPermission = hasAudioPermission,
                onStartListening = {
                    if (hasAudioPermission) {
                        viewModel.startVoiceListening()
                    } else {
                        audioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    }
                },
                onStopListening = viewModel::stopVoiceListening,
                onSubmitCommandText = viewModel::processVoiceCommand,
                onDismiss = viewModel::closeVoiceCommandOverlay
            )
        }
    }
}

private fun CoroutineScope.launchSnackbar(
    host: SnackbarHostState,
    message: String
) {
    launch {
        host.showSnackbar(message)
    }
}
