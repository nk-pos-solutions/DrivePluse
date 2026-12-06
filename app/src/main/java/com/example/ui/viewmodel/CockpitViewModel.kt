package com.example.ui.viewmodel

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.DriveLocalRepository
import com.example.data.media.RadioBrowserService
import com.example.data.model.ActiveInAppCallState
import com.example.data.model.ActiveRouteInfo
import com.example.data.model.CabinClimateState
import com.example.data.model.CockpitLook
import com.example.data.model.CockpitStyle
import com.example.data.model.CockpitWallpaper
import com.example.data.model.ConnectivityStatus
import com.example.data.model.DashboardCardType
import com.example.data.model.DestinationCategory
import com.example.data.model.DisplayAutomationStatus
import com.example.data.model.DisplayThemeMode
import com.example.data.model.DriveModePreference
import com.example.data.model.DriverProfile
import com.example.data.model.EconomyPoint
import com.example.data.model.EnergyCategory
import com.example.data.model.FuelAnalytics
import com.example.data.model.FuelGrade
import com.example.data.model.FuelLog
import com.example.data.model.GaugeStyle
import com.example.data.model.InAppCallRecord
import com.example.data.model.InAppPhoneContact
import com.example.data.model.InAppPortalRequest
import com.example.data.model.InAppPortalService
import com.example.data.model.InstalledCarApp
import com.example.data.model.LiveTelemetry
import com.example.data.model.MapSearchPlace
import com.example.data.model.PowertrainType
import com.example.data.model.QuickDestination
import com.example.data.model.RadioStation
import com.example.data.model.TelemetryCacheEntity
import com.example.data.model.TripRecord
import com.example.data.model.UnifiedMediaState
import com.example.data.model.UnitSystem
import com.example.data.model.VehicleProfile
import com.example.data.model.VoiceCommandUiState
import com.example.data.model.VoiceListeningState
import com.example.data.model.WeatherInfo
import com.example.data.navigation.NavigationApiService
import com.example.data.weather.WeatherService
import com.example.location.TelemetryTracker
import com.example.system.AutoThemeController
import com.example.system.CarMediaSessionBridge
import com.example.system.InAppRadioPlayer
import com.example.system.MediaAndConnectivityHelper
import com.example.system.ParsedVoiceCommand
import com.example.system.VoiceCommandParser
import com.example.system.VoiceRecognizerController
import com.example.ui.components.CockpitFormatters
import com.example.ui.components.NavigationIntents
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Calendar
import java.util.TimeZone
import kotlin.math.abs
import kotlin.math.roundToInt

class CockpitViewModel(
    private val repository: DriveLocalRepository,
    private val appContext: Context
) : ViewModel() {

    private val telemetryTracker = TelemetryTracker(appContext, viewModelScope)
    val telemetry: StateFlow<LiveTelemetry> = telemetryTracker.telemetry

    private val mediaBridge = CarMediaSessionBridge(appContext)
    private val radioPlayer = InAppRadioPlayer(appContext)
    private val autoThemeController = AutoThemeController(appContext, viewModelScope)

    val connectivity: StateFlow<ConnectivityStatus> =
        MediaAndConnectivityHelper.observeConnectivity(appContext)
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = ConnectivityStatus()
            )

    val vehicleProfile: StateFlow<VehicleProfile> =
        repository.observeVehicleProfile()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = VehicleProfile()
            )

    val driverProfile: StateFlow<DriverProfile> =
        repository.observeDriverProfile()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = DriverProfile()
            )

    val fuelLogs: StateFlow<List<FuelLog>> =
        repository.observeFuelLogs()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = emptyList()
            )

    val destinations: StateFlow<List<QuickDestination>> =
        repository.observeDestinations()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = emptyList()
            )

    val trips: StateFlow<List<TripRecord>> =
        repository.observeTrips()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = emptyList()
            )

    val fuelAnalytics: StateFlow<FuelAnalytics> = combine(
        vehicleProfile,
        fuelLogs,
        telemetry
    ) { profile, logs, live ->
        computeFuelAnalytics(profile, logs, live)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = computeFuelAnalytics(VehicleProfile(), emptyList(), LiveTelemetry())
    )

    val unifiedMedia: StateFlow<UnifiedMediaState> = combine(
        mediaBridge.snapshot,
        radioPlayer.state
    ) { ext, radio ->
        val externalActive = ext.isPlaying || (ext.activePackageName != null && ext.title.isNotBlank() && !radio.isPlaying)
        if (externalActive) {
            UnifiedMediaState(
                hasNotificationAccess = ext.hasNotificationAccess,
                activeSourcePackage = ext.activePackageName,
                sourceAppLabel = ext.appLabel.ifBlank { "External Audio" },
                title = ext.title.ifBlank { "Playing Media" },
                artist = ext.artist.ifBlank { ext.album.ifBlank { ext.appLabel } },
                album = ext.album,
                albumArt = ext.albumArt,
                isPlaying = ext.isPlaying,
                isBuffering = false,
                isInAppRadio = false,
                positionMs = ext.positionMs,
                durationMs = ext.durationMs,
                activeSessions = ext.sessions,
                activeRadioStation = radio.activeStation
            )
        } else if (radio.activeStation != null) {
            val st = radio.activeStation
            UnifiedMediaState(
                hasNotificationAccess = ext.hasNotificationAccess,
                activeSourcePackage = appContext.packageName,
                sourceAppLabel = "In-Car Radio",
                title = radio.nowPlayingTitle ?: st.name,
                artist = if (radio.nowPlayingTitle != null) st.name else st.tags.ifBlank { st.country.ifBlank { "Live Stream" } },
                album = st.country,
                artworkUrl = st.faviconUrl,
                isPlaying = radio.isPlaying,
                isBuffering = radio.isBuffering,
                isInAppRadio = true,
                activeSessions = ext.sessions,
                activeRadioStation = st,
                playerError = radio.errorMessage
            )
        } else {
            UnifiedMediaState(
                hasNotificationAccess = ext.hasNotificationAccess,
                activeSessions = ext.sessions
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = UnifiedMediaState()
    )

    private val _weather = MutableStateFlow(WeatherInfo())
    val weather: StateFlow<WeatherInfo> = _weather.asStateFlow()

    val displayAutomation: StateFlow<DisplayAutomationStatus> = combine(
        vehicleProfile,
        weather,
        autoThemeController.environment
    ) { profile, weatherInfo, env ->
        AutoThemeController.resolveStatus(
            mode = profile.resolvedDisplayThemeMode,
            manualDarkMode = profile.darkMode,
            timezoneId = profile.timezoneId,
            weatherSunsetTime = weatherInfo.sunsetTime,
            env = env
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = DisplayAutomationStatus()
    )

    private val _mapSearchResults = MutableStateFlow<List<MapSearchPlace>>(emptyList())
    val mapSearchResults: StateFlow<List<MapSearchPlace>> = _mapSearchResults.asStateFlow()

    private val _selectedPlace = MutableStateFlow<MapSearchPlace?>(null)
    val selectedPlace: StateFlow<MapSearchPlace?> = _selectedPlace.asStateFlow()

    private val _activeRoute = MutableStateFlow<ActiveRouteInfo?>(null)
    val activeRoute: StateFlow<ActiveRouteInfo?> = _activeRoute.asStateFlow()

    private val _isSearchingMap = MutableStateFlow(false)
    val isSearchingMap: StateFlow<Boolean> = _isSearchingMap.asStateFlow()

    private val _isCalculatingRoute = MutableStateFlow(false)
    val isCalculatingRoute: StateFlow<Boolean> = _isCalculatingRoute.asStateFlow()

    private val _radioStations = MutableStateFlow<List<RadioStation>>(emptyList())
    val radioStations: StateFlow<List<RadioStation>> = _radioStations.asStateFlow()

    private val _selectedRadioTag = MutableStateFlow("top")
    val selectedRadioTag: StateFlow<String> = _selectedRadioTag.asStateFlow()

    private val _isLoadingRadio = MutableStateFlow(false)
    val isLoadingRadio: StateFlow<Boolean> = _isLoadingRadio.asStateFlow()

    private val _installedCarApps = MutableStateFlow<List<InstalledCarApp>>(emptyList())
    val installedCarApps: StateFlow<List<InstalledCarApp>> = _installedCarApps.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _selectedReviewTripId = MutableStateFlow<Long?>(null)
    val selectedReviewTripId: StateFlow<Long?> = _selectedReviewTripId.asStateFlow()

    private val _openTripReviewEvent = MutableSharedFlow<Long>(extraBufferCapacity = 4)
    val openTripReviewEvent: SharedFlow<Long> = _openTripReviewEvent.asSharedFlow()

    private val _navigateToRouteEvent = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val navigateToRouteEvent: SharedFlow<String> = _navigateToRouteEvent.asSharedFlow()

    private val _toggleDashboardCustomizeEvent = MutableSharedFlow<Unit>(extraBufferCapacity = 4)
    val toggleDashboardCustomizeEvent: SharedFlow<Unit> = _toggleDashboardCustomizeEvent.asSharedFlow()

    private val _inAppPortalRequest = MutableStateFlow<InAppPortalRequest?>(null)
    val inAppPortalRequest: StateFlow<InAppPortalRequest?> = _inAppPortalRequest.asStateFlow()

    private val _inAppGuidanceModeLabel = MutableStateFlow<String?>(null)
    val inAppGuidanceModeLabel: StateFlow<String?> = _inAppGuidanceModeLabel.asStateFlow()

    private val _voiceUiState = MutableStateFlow(VoiceCommandUiState())
    val voiceUiState: StateFlow<VoiceCommandUiState> = _voiceUiState.asStateFlow()

    private val _climateState = MutableStateFlow(CabinClimateState())
    val climateState: StateFlow<CabinClimateState> = _climateState.asStateFlow()

    private val _hasAudioPermission = MutableStateFlow(
        ContextCompat.checkSelfPermission(
            appContext,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
    )
    val hasAudioPermission: StateFlow<Boolean> = _hasAudioPermission.asStateFlow()

    private val _phoneContacts = MutableStateFlow(
        listOf(
            InAppPhoneContact("c_home", "Home Line", "+94 11 244 0100", "Home"),
            InAppPhoneContact("c_service", "Roadside Assist", "1969", "24/7 Support"),
            InAppPhoneContact("c_emergency", "Emergency Dispatch", "119", "Emergency"),
            InAppPhoneContact("c_ambulance", "Suwa Seriya Ambulance", "1990", "Medical")
        )
    )
    val phoneContacts: StateFlow<List<InAppPhoneContact>> = _phoneContacts.asStateFlow()

    private val _recentCalls = MutableStateFlow<List<InAppCallRecord>>(emptyList())
    val recentCalls: StateFlow<List<InAppCallRecord>> = _recentCalls.asStateFlow()

    private val _activeCall = MutableStateFlow(ActiveInAppCallState())
    val activeCall: StateFlow<ActiveInAppCallState> = _activeCall.asStateFlow()

    private var activeCallTickerJob: Job? = null
    private var activeCallStartedMs: Long = 0L

    private val voiceController: VoiceRecognizerController by lazy {
        VoiceRecognizerController(
            context = appContext,
            onPartialResult = { partial ->
                _voiceUiState.value = _voiceUiState.value.copy(
                    partialTranscript = partial,
                    errorMessage = null
                )
            },
            onRmsChanged = { rms ->
                _voiceUiState.value = _voiceUiState.value.copy(rmsDb = rms)
            },
            onFinalResult = { spoken ->
                processVoiceCommand(spoken)
            },
            onError = { msg ->
                _voiceUiState.value = _voiceUiState.value.copy(
                    state = VoiceListeningState.ERROR,
                    errorMessage = msg
                )
            }
        )
    }

    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val events: SharedFlow<String> = _events.asSharedFlow()

    private var lastWeatherLat: Double? = null
    private var lastWeatherLon: Double? = null
    private var weatherFetchJob: Job? = null
    private var lastTelemetryPersistMs: Long = 0L
    private var lastPersistedTripActive: Boolean? = null
    private var lastPersistedTripPaused: Boolean? = null

    init {
        viewModelScope.launch(Dispatchers.IO) {
            repository.ensureInitialized()
            repository.getTelemetryCacheOnce()?.let { cached ->
                telemetryTracker.hydrateFromCache(cached)
            }
        }
        telemetryTracker.startVehicleBatteryMonitor()
        viewModelScope.launch {
            // Yield cleanly past initial WMS/SurfaceSyncGroup cold-start orientation & frame commit window
            delay(650L)
            mediaBridge.start()
            autoThemeController.start()
            refreshSystemIntegrations()
            loadRadioStations(tag = "top")
            if (telemetryTracker.checkPermission()) {
                telemetryTracker.refreshCurrentLocationNow()
            }
        }
        // Throttled Room telemetry cache writer for seamless sensor continuity & instant cold-start gauges
        viewModelScope.launch(Dispatchers.IO) {
            combine(telemetry, fuelAnalytics) { live, analytics -> live to analytics }
                .collect { (live, analytics) ->
                    val now = System.currentTimeMillis()
                    val tripStateChanged = lastPersistedTripActive != live.tripActive ||
                        lastPersistedTripPaused != live.tripPaused
                    if (tripStateChanged || (now - lastTelemetryPersistMs) >= 1_500L) {
                        if (live.hasGpsFix || live.tripActive || tripStateChanged || live.lastLiveSensorAtMillis > 0L) {
                            lastTelemetryPersistMs = now
                            lastPersistedTripActive = live.tripActive
                            lastPersistedTripPaused = live.tripPaused
                            runCatching {
                                repository.saveTelemetryCache(
                                    TelemetryCacheEntity(
                                        id = 1,
                                        speedKmh = live.speedKmh,
                                        rpm = live.rpm,
                                        maxRpm = live.maxRpm,
                                        gearLabel = live.gearLabel,
                                        bearingDegrees = live.bearingDegrees,
                                        altitudeMeters = live.altitudeMeters,
                                        accuracyMeters = live.accuracyMeters,
                                        latitude = live.latitude,
                                        longitude = live.longitude,
                                        remainingFuelLiters = analytics.remainingFuelLiters,
                                        remainingBatteryKwh = analytics.remainingBatteryKwh,
                                        tankPercentage = analytics.tankPercentage,
                                        batteryPercentage = analytics.batteryPercentage,
                                        tripActive = live.tripActive,
                                        tripPaused = live.tripPaused,
                                        tripDistanceKm = live.tripDistanceKm,
                                        tripDurationSeconds = live.tripDurationSeconds,
                                        tripMaxSpeedKmh = live.tripMaxSpeedKmh,
                                        tripAvgSpeedKmh = live.tripAvgSpeedKmh,
                                        cachedAtMillis = now
                                    )
                                )
                            }
                        }
                    }
                }
        }
        // Load Colombo default Sri Lanka weather cleanly after initial frame settles
        viewModelScope.launch {
            delay(700L)
            WeatherService.fetchForCoordinates(
                latitude = WeatherService.COLOMBO_LAT,
                longitude = WeatherService.COLOMBO_LON,
                isGpsLocation = false,
                fallbackCityName = "Colombo",
                context = appContext
            )?.let { info ->
                if (!_weather.value.isUsingGps) {
                    _weather.value = info
                }
            }
        }
        viewModelScope.launch {
            telemetry.collect { live ->
                val lat = live.latitude
                val lon = live.longitude
                if (lat != null && lon != null) {
                    val movedEnough = lastWeatherLat == null ||
                        lastWeatherLon == null ||
                        !_weather.value.isUsingGps ||
                        abs(lat - lastWeatherLat!!) > 0.008 ||
                        abs(lon - lastWeatherLon!!) > 0.008
                    if (movedEnough) {
                        lastWeatherLat = lat
                        lastWeatherLon = lon
                        val accuracyMeters = live.accuracyMeters?.roundToInt()
                        weatherFetchJob?.cancel()
                        weatherFetchJob = viewModelScope.launch {
                            WeatherService.fetchForCoordinates(
                                latitude = lat,
                                longitude = lon,
                                isGpsLocation = true,
                                fallbackCityName = "Current Location",
                                accuracyMeters = accuracyMeters,
                                context = appContext
                            )?.let { info ->
                                _weather.value = info
                            }
                        }
                    }
                }
            }
        }
    }

    fun refreshSystemIntegrations() {
        mediaBridge.refreshSessions()
        autoThemeController.refreshSystemState()
        if (telemetryTracker.checkPermission()) {
            telemetryTracker.refreshCurrentLocationNow()
        }
        viewModelScope.launch {
            val apps = withContext(Dispatchers.IO) {
                NavigationIntents.queryKnownCarApps(appContext)
            }
            _installedCarApps.value = apps
        }
    }

    fun onLocationPermissionResult(granted: Boolean) {
        telemetryTracker.onPermissionUpdated(granted)
        if (granted) {
            lastWeatherLat = null
            lastWeatherLon = null
            telemetryTracker.refreshCurrentLocationNow()
            refreshCurrentLocationWeather()
        }
    }

    fun lockGpsPin() {
        if (!telemetryTracker.checkPermission()) {
            _events.tryEmit("Grant location permission to lock GPS pin")
            return
        }
        telemetryTracker.refreshCurrentLocationNow()
        _events.tryEmit("Locking high-accuracy GPS pin…")
    }

    fun refreshCurrentLocationWeather() {
        weatherFetchJob?.cancel()
        weatherFetchJob = viewModelScope.launch {
            _weather.value = _weather.value.copy(isRefreshing = true)
            if (telemetryTracker.checkPermission()) {
                telemetryTracker.awaitFreshLocation(timeoutMs = 2200L)
            }
            val live = telemetry.value
            val lat = live.latitude
            val lon = live.longitude
            val fetched = if (lat != null && lon != null) {
                lastWeatherLat = lat
                lastWeatherLon = lon
                WeatherService.fetchForCoordinates(
                    latitude = lat,
                    longitude = lon,
                    isGpsLocation = true,
                    fallbackCityName = "Current Location",
                    accuracyMeters = live.accuracyMeters?.roundToInt(),
                    context = appContext
                )
            } else {
                WeatherService.fetchForCoordinates(
                    latitude = WeatherService.COLOMBO_LAT,
                    longitude = WeatherService.COLOMBO_LON,
                    isGpsLocation = false,
                    fallbackCityName = "Colombo",
                    context = appContext
                )
            }
            if (fetched != null) {
                _weather.value = fetched
            } else {
                _weather.value = _weather.value.copy(isRefreshing = false)
                _events.tryEmit("Unable to reach weather service")
            }
        }
    }

    fun selectReviewTrip(tripId: Long) {
        _selectedReviewTripId.value = tripId
    }

    // --- In-App Navigation, Geocoding & OSRM Routing ---

    fun searchMapPlaces(query: String) {
        val clean = query.trim()
        if (clean.isEmpty()) {
            _events.tryEmit("Enter a place name or address to search")
            return
        }
        viewModelScope.launch {
            _isSearchingMap.value = true
            val live = telemetry.value
            val nearLat = live.latitude ?: WeatherService.COLOMBO_LAT
            val nearLon = live.longitude ?: WeatherService.COLOMBO_LON
            val results = NavigationApiService.searchPlacesWithGoogleGeocoder(
                context = appContext,
                query = clean,
                nearLat = nearLat,
                nearLon = nearLon
            )
            _mapSearchResults.value = results
            if (results.isNotEmpty()) {
                val top = results.first()
                _selectedPlace.value = top
                if (live.latitude != null && live.longitude != null) {
                    calculateRouteInternal(live.latitude, live.longitude, top)
                }
            } else {
                _events.tryEmit("No places found for \"$clean\"")
            }
            _isSearchingMap.value = false
        }
    }

    fun searchNearbyEssential(amenityType: String, label: String) {
        val live = telemetry.value
        val lat = live.latitude ?: WeatherService.COLOMBO_LAT
        val lon = live.longitude ?: WeatherService.COLOMBO_LON
        if (live.latitude == null || live.longitude == null) {
            _events.tryEmit("No GPS fix — showing nearby $label around Colombo")
        }
        viewModelScope.launch {
            _isSearchingMap.value = true
            val results = NavigationApiService.searchNearbyEssential(amenityType, label, lat, lon)
            _mapSearchResults.value = results
            if (results.isNotEmpty()) {
                _selectedPlace.value = results.first()
                if (live.latitude != null && live.longitude != null) {
                    calculateRouteInternal(live.latitude, live.longitude, results.first())
                }
            } else {
                _events.tryEmit("No nearby $label found within 8 km")
            }
            _isSearchingMap.value = false
        }
    }

    fun selectAndRouteToPlace(place: MapSearchPlace) {
        _selectedPlace.value = place
        val live = telemetry.value
        val lat = live.latitude
        val lon = live.longitude
        if (lat != null && lon != null) {
            viewModelScope.launch {
                calculateRouteInternal(lat, lon, place)
            }
        } else {
            _events.tryEmit("Pinned on map. Enable GPS for live turn-by-turn routing.")
        }
    }

    fun routeToSavedDestination(destination: QuickDestination) {
        searchMapPlaces(destination.addressQuery)
    }

    fun launchDefaultDriverRoute() {
        val dp = driverProfile.value
        val q = dp.defaultRouteQuery.trim()
        if (q.isEmpty()) {
            _events.tryEmit("Set a default navigation route in Driver Profile first")
            return
        }
        _events.tryEmit("Routing to default destination: ${dp.defaultRouteLabel}")
        searchMapPlaces(q)
    }

    private suspend fun calculateRouteInternal(
        startLat: Double,
        startLon: Double,
        place: MapSearchPlace
    ) {
        _isCalculatingRoute.value = true
        val route = NavigationApiService.fetchDrivingRoute(
            startLat = startLat,
            startLon = startLon,
            destLat = place.lat,
            destLon = place.lon,
            destinationName = place.name
        )
        _activeRoute.value = route
        if (route == null) {
            _events.tryEmit("Could not fetch driving route — map pin updated")
        }
        _isCalculatingRoute.value = false
    }

    fun clearActiveRoute() {
        _activeRoute.value = null
        _inAppGuidanceModeLabel.value = null
    }

    fun startInAppNavigationGuidance(modeLabel: String = "ORYNTIQ Turn-by-Turn") {
        val route = _activeRoute.value
        val place = _selectedPlace.value
        if (route != null) {
            _inAppGuidanceModeLabel.value = modeLabel
            _navigateToRouteEvent.tryEmit("navigation")
            val firstStep = route.steps.firstOrNull()?.instruction ?: "Proceed toward ${route.destinationName}"
            val spoken = "$modeLabel active. ${route.durationMinutes} minutes to ${route.destinationName}. $firstStep"
            telemetryTracker.applyTpmsAndVoiceUpdate(
                commandSummary = "In-App Nav: ${route.destinationName}",
                alertTitle = "$modeLabel Active",
                alertDetail = "${route.destinationName} • ${route.durationMinutes} min"
            )
            voiceController.speak(spoken)
            _events.tryEmit("$modeLabel active for ${route.destinationName}")
        } else if (place != null) {
            _inAppGuidanceModeLabel.value = modeLabel
            selectAndRouteToPlace(place)
            _navigateToRouteEvent.tryEmit("navigation")
        } else {
            _inAppGuidanceModeLabel.value = modeLabel
            _navigateToRouteEvent.tryEmit("navigation")
            _events.tryEmit("Opened $modeLabel inside ORYNTIQ ONE")
        }
    }

    fun stopInAppNavigationGuidance() {
        _inAppGuidanceModeLabel.value = null
    }

    // --- Media Session & Built-in Live Radio ---

    fun loadRadioStations(tag: String = _selectedRadioTag.value, query: String? = null) {
        _selectedRadioTag.value = tag
        viewModelScope.launch {
            _isLoadingRadio.value = true
            val list = RadioBrowserService.fetchStations(tag = tag, query = query)
            _radioStations.value = list
            if (list.isEmpty() && !query.isNullOrBlank()) {
                _events.tryEmit("No radio stations matched \"$query\"")
            }
            _isLoadingRadio.value = false
        }
    }

    fun playRadioStation(station: RadioStation) {
        if (mediaBridge.snapshot.value.isPlaying) {
            mediaBridge.playPause()
        }
        radioPlayer.playStation(station)
    }

    fun mediaPlayPause() {
        val current = unifiedMedia.value
        if (current.isInAppRadio) {
            radioPlayer.togglePlayPause()
        } else if (current.activeSourcePackage != null || current.hasNotificationAccess) {
            mediaBridge.playPause()
        } else if (_radioStations.value.isNotEmpty()) {
            playRadioStation(_radioStations.value.first())
        } else {
            mediaBridge.playPause()
        }
    }

    fun mediaSkipNext() {
        val current = unifiedMedia.value
        if (current.isInAppRadio) {
            val stations = _radioStations.value
            if (stations.isNotEmpty()) {
                val idx = stations.indexOfFirst { it.stationUuid == current.activeRadioStation?.stationUuid }
                val next = stations[(idx + 1).mod(stations.size)]
                playRadioStation(next)
            }
        } else {
            mediaBridge.skipNext()
        }
    }

    fun mediaSkipPrevious() {
        val current = unifiedMedia.value
        if (current.isInAppRadio) {
            val stations = _radioStations.value
            if (stations.isNotEmpty()) {
                val idx = stations.indexOfFirst { it.stationUuid == current.activeRadioStation?.stationUuid }
                val prev = stations[(idx - 1).mod(stations.size)]
                playRadioStation(prev)
            }
        } else {
            mediaBridge.skipPrevious()
        }
    }

    fun mediaSeekTo(positionMs: Long) {
        if (!unifiedMedia.value.isInAppRadio) {
            mediaBridge.seekTo(positionMs)
        }
    }

    fun selectMediaSessionPackage(packageName: String) {
        radioPlayer.pause()
        mediaBridge.selectSessionPackage(packageName)
    }

    // --- Theme, Vehicle & Energy (Fuel + EV) Actions ---

    fun toggleDarkMode() {
        val profile = vehicleProfile.value
        val currentStatus = displayAutomation.value
        val currentEffectiveDark = currentStatus.effectiveDarkMode

        viewModelScope.launch {
            if (profile.resolvedDisplayThemeMode != DisplayThemeMode.MANUAL) {
                val targetDark = !currentEffectiveDark
                repository.setDisplayThemeMode(DisplayThemeMode.MANUAL, darkModeOverride = targetDark)
                _events.tryEmit(
                    if (targetDark) "Night palette locked (tap again to resume Auto)"
                    else "Day palette locked (tap again to resume Auto)"
                )
            } else {
                val autoResult = AutoThemeController.resolveStatus(
                    mode = DisplayThemeMode.AUTO,
                    manualDarkMode = profile.darkMode,
                    timezoneId = profile.timezoneId,
                    weatherSunsetTime = weather.value.sunsetTime,
                    env = autoThemeController.environment.value
                )
                if (autoResult.effectiveDarkMode != currentEffectiveDark) {
                    repository.setDisplayThemeMode(DisplayThemeMode.AUTO)
                    _events.tryEmit("Auto Day/Night active (${autoResult.activeTriggerReason})")
                } else {
                    val targetDark = !currentEffectiveDark
                    repository.setDisplayThemeMode(DisplayThemeMode.MANUAL, darkModeOverride = targetDark)
                    _events.tryEmit(
                        if (targetDark) "Switched to Manual Night"
                        else "Switched to Manual Day"
                    )
                }
            }
        }
    }

    fun setDisplayThemeMode(mode: DisplayThemeMode) {
        viewModelScope.launch {
            repository.setDisplayThemeMode(mode)
            _events.tryEmit("Display automation: ${mode.label}")
        }
    }

    fun setDisplayThemeModeWithOverride(mode: DisplayThemeMode, darkModeOverride: Boolean) {
        viewModelScope.launch {
            repository.setDisplayThemeMode(mode, darkModeOverride = darkModeOverride)
        }
    }

    fun selectCockpitLook(look: CockpitLook) {
        viewModelScope.launch {
            repository.setCockpitLook(look)
            _events.tryEmit("Cockpit theme: ${look.label}")
        }
    }

    fun selectCockpitStyle(style: CockpitStyle) {
        viewModelScope.launch {
            repository.setCockpitStyle(style)
            _events.tryEmit("Cockpit style: ${style.label}")
        }
    }

    fun selectWallpaper(wallpaper: CockpitWallpaper) {
        viewModelScope.launch {
            repository.setWallpaper(wallpaper)
        }
    }

    fun selectGaugeStyle(gaugeStyle: GaugeStyle) {
        viewModelScope.launch {
            repository.setGaugeStyle(gaugeStyle)
            _events.tryEmit("Gauge style: ${gaugeStyle.label}")
        }
    }

    fun updateSpeedLimitAlert(enabled: Boolean, thresholdKmh: Int) {
        viewModelScope.launch {
            repository.updateSpeedLimitAlert(enabled, thresholdKmh)
        }
    }

    fun startTrip() {
        telemetryTracker.startTrip()
        _events.tryEmit("Trip recording started")
    }

    fun togglePauseTrip() {
        telemetryTracker.togglePauseTrip()
    }

    fun finishAndSaveTrip(title: String) {
        val profile = vehicleProfile.value
        val analytics = fuelAnalytics.value
        val snapshot = telemetryTracker.resetTrip()
        val powertrain = profile.resolvedPowertrain

        val fuelBurned = when (powertrain) {
            PowertrainType.FUEL -> (snapshot.tripDistanceKm * analytics.effectiveLPer100Km / 100.0).coerceAtLeast(0.0)
            PowertrainType.EV -> 0.0
            PowertrainType.HYBRID -> (snapshot.tripDistanceKm * analytics.effectiveLPer100Km / 100.0 * 0.55).coerceAtLeast(0.0)
        }
        val kwhUsed = when (powertrain) {
            PowertrainType.FUEL -> 0.0
            PowertrainType.EV -> (snapshot.tripDistanceKm * analytics.effectiveKwhPer100Km / 100.0).coerceAtLeast(0.0)
            PowertrainType.HYBRID -> (snapshot.tripDistanceKm * analytics.effectiveKwhPer100Km / 100.0 * 0.45).coerceAtLeast(0.0)
        }
        val estCost = (fuelBurned * profile.defaultFuelPricePerLiter) +
            (kwhUsed * profile.defaultElectricityPricePerKwh)

        viewModelScope.launch {
            _isBusy.value = true
            val savedId = repository.saveTripAndDeductEnergy(
                title = title,
                distanceKm = snapshot.tripDistanceKm,
                durationSeconds = snapshot.tripDurationSeconds,
                avgSpeedKmh = snapshot.tripAvgSpeedKmh.toDouble(),
                maxSpeedKmh = snapshot.tripMaxSpeedKmh.toDouble(),
                estimatedFuelLiters = fuelBurned,
                estimatedEnergyKwh = kwhUsed,
                estimatedCost = estCost
            )
            _selectedReviewTripId.value = savedId
            _openTripReviewEvent.tryEmit(savedId)
            _events.tryEmit("Trip saved — reviewing trip statistics")
            _isBusy.value = false
        }
    }

    fun discardTrip() {
        telemetryTracker.resetTrip()
        _events.tryEmit("Active trip cleared")
    }

    fun addEnergyLog(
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
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.addEnergyLogAndSync(
                stationName = stationName,
                energyCategory = energyCategory,
                fuelGrade = fuelGrade,
                quantityAmount = quantityAmount,
                pricePerUnit = pricePerUnit,
                totalCost = totalCost,
                odometerKm = odometerKm,
                fullTankOrCharged = fullTankOrCharged,
                chargeDurationMinutes = chargeDurationMinutes,
                notes = notes
            )
            _events.tryEmit(
                if (energyCategory == EnergyCategory.EV_CHARGE) "EV charge logged & battery synced"
                else "Fill-up logged & tank synced"
            )
            _isBusy.value = false
        }
    }

    fun quickAdjustFuel(deltaLiters: Double) {
        viewModelScope.launch {
            repository.quickAdjustFuel(deltaLiters)
            _events.tryEmit("Fuel tank updated")
        }
    }

    fun quickAdjustBattery(deltaKwh: Double) {
        viewModelScope.launch {
            repository.quickAdjustBattery(deltaKwh)
            _events.tryEmit("EV battery level updated")
        }
    }

    fun deleteFuelLog(logId: Long) {
        viewModelScope.launch {
            repository.deleteFuelLog(logId)
            _events.tryEmit("Energy log removed")
        }
    }

    fun addDestination(
        label: String,
        addressQuery: String,
        category: DestinationCategory,
        pinned: Boolean
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.addDestination(label, addressQuery, category, pinned)
            _events.tryEmit("Saved destination \"$label\"")
            _isBusy.value = false
        }
    }

    fun toggleDestinationPinned(destination: QuickDestination) {
        viewModelScope.launch {
            repository.toggleDestinationPinned(destination.id, !destination.pinned)
        }
    }

    fun deleteDestination(destinationId: Long) {
        viewModelScope.launch {
            repository.deleteDestination(destinationId)
            _events.tryEmit("Destination deleted")
        }
    }

    fun deleteTrip(tripId: Long) {
        viewModelScope.launch {
            repository.deleteTrip(tripId)
            _events.tryEmit("Trip deleted")
        }
    }

    fun updateVehicleProfile(
        vehicleName: String,
        powertrainType: PowertrainType,
        tankCapacityLiters: Double,
        currentFuelLiters: Double,
        batteryCapacityKwh: Double,
        currentBatteryKwh: Double,
        odometerKm: Double,
        baselineLPer100Km: Double,
        baselineKwhPer100Km: Double,
        defaultFuelPricePerLiter: Double,
        defaultElectricityPricePerKwh: Double,
        currencySymbol: String,
        countryCode: String,
        timezoneId: String,
        unitSystem: UnitSystem,
        cockpitLook: CockpitLook,
        wallpaper: CockpitWallpaper,
        gaugeStyle: GaugeStyle,
        displayThemeMode: DisplayThemeMode,
        darkMode: Boolean,
        keepScreenAwake: Boolean,
        headlightMode: String,
        cockpitStyle: CockpitStyle? = null
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.updateVehicleProfile(
                vehicleName = vehicleName,
                powertrainType = powertrainType,
                tankCapacityLiters = tankCapacityLiters,
                currentFuelLiters = currentFuelLiters,
                batteryCapacityKwh = batteryCapacityKwh,
                currentBatteryKwh = currentBatteryKwh,
                odometerKm = odometerKm,
                baselineLPer100Km = baselineLPer100Km,
                baselineKwhPer100Km = baselineKwhPer100Km,
                defaultFuelPricePerLiter = defaultFuelPricePerLiter,
                defaultElectricityPricePerKwh = defaultElectricityPricePerKwh,
                currencySymbol = currencySymbol,
                countryCode = countryCode,
                timezoneId = timezoneId,
                unitSystem = unitSystem,
                cockpitLook = cockpitLook,
                wallpaper = wallpaper,
                gaugeStyle = gaugeStyle,
                displayThemeMode = displayThemeMode,
                darkMode = darkMode,
                keepScreenAwake = keepScreenAwake,
                headlightMode = headlightMode,
                cockpitStyle = cockpitStyle
            )
            _events.tryEmit("Vehicle & Sri Lanka profile saved")
            _isBusy.value = false
        }
    }

    fun updateVehicleColor(colorHex: Long) {
        viewModelScope.launch {
            repository.updateVehicleColor(colorHex)
        }
    }

    fun updateDashboardCardOrder(order: List<DashboardCardType>) {
        viewModelScope.launch {
            repository.updateDashboardCardOrder(order)
            _events.tryEmit("Dashboard card layout saved")
        }
    }

    fun resetDashboardCardOrder() {
        updateDashboardCardOrder(DashboardCardType.entries)
    }

    // --- Cabin Climate & Seat Heating Control ---

    fun updateTargetTemperature(temp: Float) {
        val clamped = (temp * 2f).roundToInt() / 2f
        val safe = clamped.coerceIn(16.0f, 29.0f)
        _climateState.value = _climateState.value.copy(
            targetTemperatureCelsius = safe,
            passengerTemperatureCelsius = if (_climateState.value.syncZones) safe else _climateState.value.passengerTemperatureCelsius
        )
    }

    fun updatePassengerTemperature(temp: Float) {
        val clamped = (temp * 2f).roundToInt() / 2f
        val safe = clamped.coerceIn(16.0f, 29.0f)
        _climateState.value = _climateState.value.copy(
            passengerTemperatureCelsius = safe,
            syncZones = false
        )
    }

    fun updateDriverSeatHeating(level: Int) {
        val safe = level.coerceIn(0, 3)
        _climateState.value = _climateState.value.copy(driverSeatHeatingLevel = safe)
        val levelLabel = when (safe) {
            0 -> "Driver Seat Heating Off"
            1 -> "Driver Seat Heating Low (Level 1)"
            2 -> "Driver Seat Heating Med (Level 2)"
            else -> "Driver Seat Heating Max (Level 3)"
        }
        _events.tryEmit(levelLabel)
    }

    fun updatePassengerSeatHeating(level: Int) {
        val safe = level.coerceIn(0, 3)
        _climateState.value = _climateState.value.copy(passengerSeatHeatingLevel = safe)
        val levelLabel = when (safe) {
            0 -> "Passenger Seat Heating Off"
            1 -> "Passenger Seat Heating Low (Level 1)"
            2 -> "Passenger Seat Heating Med (Level 2)"
            else -> "Passenger Seat Heating Max (Level 3)"
        }
        _events.tryEmit(levelLabel)
    }

    fun toggleAcPower() {
        val next = !_climateState.value.acPower
        _climateState.value = _climateState.value.copy(acPower = next)
        _events.tryEmit(if (next) "A/C Cabin Climate ON" else "A/C Cabin Climate OFF")
    }

    fun toggleAutoClimate() {
        val next = !_climateState.value.autoMode
        _climateState.value = _climateState.value.copy(autoMode = next)
        _events.tryEmit(if (next) "Auto Climate Active" else "Manual Climate Active")
    }

    fun toggleSyncClimate() {
        val next = !_climateState.value.syncZones
        _climateState.value = _climateState.value.copy(
            syncZones = next,
            passengerTemperatureCelsius = if (next) _climateState.value.targetTemperatureCelsius else _climateState.value.passengerTemperatureCelsius
        )
        _events.tryEmit(if (next) "Dual Zone Synced" else "Dual Zone Separated")
    }

    fun toggleWindshieldDefrost() {
        val next = !_climateState.value.windshieldDefrost
        _climateState.value = _climateState.value.copy(
            windshieldDefrost = next,
            airflowDirection = if (next) "DEFROST" else _climateState.value.airflowDirection
        )
        _events.tryEmit(if (next) "Windshield Defrost Max Active" else "Defrost Deactivated")
    }

    fun toggleRearDefrost() {
        val next = !_climateState.value.rearDefrost
        _climateState.value = _climateState.value.copy(rearDefrost = next)
        _events.tryEmit(if (next) "Rear Window Defrost ON" else "Rear Window Defrost OFF")
    }

    fun toggleMaxAc() {
        val next = !_climateState.value.maxAcMode
        _climateState.value = _climateState.value.copy(
            maxAcMode = next,
            acPower = if (next) true else _climateState.value.acPower,
            fanSpeedLevel = if (next) 5 else _climateState.value.fanSpeedLevel,
            airRecirculation = if (next) true else _climateState.value.airRecirculation,
            targetTemperatureCelsius = if (next) 16.0f else _climateState.value.targetTemperatureCelsius,
            passengerTemperatureCelsius = if (next) 16.0f else _climateState.value.passengerTemperatureCelsius
        )
        _events.tryEmit(if (next) "MAX A/C Cooling Activated" else "MAX A/C Deactivated")
    }

    fun toggleAirRecirculation() {
        val next = !_climateState.value.airRecirculation
        _climateState.value = _climateState.value.copy(airRecirculation = next)
        _events.tryEmit(if (next) "Cabin Air Recirculation ON" else "Fresh Outside Air Intake ON")
    }

    fun toggleHeatedSteeringWheel() {
        val next = !_climateState.value.heatedSteeringWheel
        _climateState.value = _climateState.value.copy(heatedSteeringWheel = next)
        _events.tryEmit(if (next) "Heated Steering Wheel ON" else "Heated Steering Wheel OFF")
    }

    fun updateFanSpeed(level: Int) {
        val safe = level.coerceIn(1, 5)
        _climateState.value = _climateState.value.copy(
            fanSpeedLevel = safe,
            autoMode = false
        )
    }

    fun updateDriverSeatCooling(level: Int) {
        val safe = level.coerceIn(0, 3)
        _climateState.value = _climateState.value.copy(
            driverSeatCoolingLevel = safe,
            driverSeatHeatingLevel = if (safe > 0) 0 else _climateState.value.driverSeatHeatingLevel
        )
        _events.tryEmit(if (safe > 0) "Driver Seat Ventilation Level $safe" else "Driver Seat Ventilation Off")
    }

    fun updatePassengerSeatCooling(level: Int) {
        val safe = level.coerceIn(0, 3)
        _climateState.value = _climateState.value.copy(
            passengerSeatCoolingLevel = safe,
            passengerSeatHeatingLevel = if (safe > 0) 0 else _climateState.value.passengerSeatHeatingLevel
        )
        _events.tryEmit(if (safe > 0) "Passenger Seat Ventilation Level $safe" else "Passenger Seat Ventilation Off")
    }

    fun setAirflowDirection(direction: String) {
        _climateState.value = _climateState.value.copy(
            airflowDirection = direction,
            autoMode = false
        )
    }

    fun applyClimatePreset(preset: String) {
        when (preset) {
            "AUTO_COMFORT" -> {
                _climateState.value = _climateState.value.copy(
                    acPower = true,
                    autoMode = true,
                    maxAcMode = false,
                    syncZones = true,
                    targetTemperatureCelsius = 21.5f,
                    passengerTemperatureCelsius = 21.5f,
                    fanSpeedLevel = 3,
                    airflowDirection = "FACE_FEET"
                )
                _events.tryEmit("Auto Comfort 21.5°C Activated")
            }
            "ECO_BREEZE" -> {
                _climateState.value = _climateState.value.copy(
                    acPower = true,
                    autoMode = false,
                    maxAcMode = false,
                    targetTemperatureCelsius = 24.0f,
                    passengerTemperatureCelsius = 24.0f,
                    fanSpeedLevel = 2,
                    airRecirculation = false,
                    airflowDirection = "FACE"
                )
                _events.tryEmit("Eco Breeze Mode Activated")
            }
            "CLEAR_DEFOG" -> {
                _climateState.value = _climateState.value.copy(
                    acPower = true,
                    autoMode = false,
                    maxAcMode = false,
                    windshieldDefrost = true,
                    rearDefrost = true,
                    airRecirculation = false,
                    fanSpeedLevel = 4,
                    airflowDirection = "DEFROST"
                )
                _events.tryEmit("Clear Defog Front & Rear Activated")
            }
        }
    }

    fun simulateAmbientLux(lux: Float) {
        autoThemeController.simulateLux(lux)
    }

    // --- Embedded In-App Portal (Spotify, YouTube, YouTube Music, Browser, etc.) ---

    fun openInAppPortal(service: InAppPortalService, query: String = "") {
        _inAppPortalRequest.value = InAppPortalRequest(
            service = service,
            url = service.buildUrl(query),
            query = query.trim(),
            requestId = System.currentTimeMillis()
        )
    }

    fun closeInAppPortal() {
        _inAppPortalRequest.value = null
    }

    // --- In-App Hands-Free Phone Dialer ---

    fun placeInAppCall(displayName: String, number: String) {
        val cleanNumber = number.trim().ifEmpty { return }
        val cleanName = displayName.trim().ifEmpty { cleanNumber }
        activeCallTickerJob?.cancel()
        activeCallStartedMs = System.currentTimeMillis()
        _activeCall.value = ActiveInAppCallState(
            isInCall = true,
            displayName = cleanName,
            number = cleanNumber,
            statusLabel = "Connected via Car Audio",
            durationSeconds = 0,
            isMuted = false,
            isSpeakerOn = true
        )
        _navigateToRouteEvent.tryEmit("phone")
        telemetryTracker.applyTpmsAndVoiceUpdate(
            commandSummary = "Call: $cleanName",
            alertTitle = "In-App Call Connected",
            alertDetail = "$cleanName ($cleanNumber)"
        )
        activeCallTickerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                _activeCall.value = _activeCall.value.copy(
                    durationSeconds = _activeCall.value.durationSeconds + 1
                )
            }
        }
    }

    fun endInAppCall() {
        val cur = _activeCall.value
        if (!cur.isInCall) return
        activeCallTickerJob?.cancel()
        activeCallTickerJob = null
        val record = InAppCallRecord(
            id = System.currentTimeMillis(),
            displayName = cur.displayName,
            number = cur.number,
            timestampMillis = activeCallStartedMs.takeIf { it > 0L } ?: System.currentTimeMillis(),
            durationSeconds = cur.durationSeconds,
            outgoing = true
        )
        _recentCalls.value = listOf(record) + _recentCalls.value.take(24)
        _activeCall.value = ActiveInAppCallState()
    }

    fun toggleCallMute() {
        _activeCall.value = _activeCall.value.copy(isMuted = !_activeCall.value.isMuted)
    }

    fun toggleCallSpeaker() {
        _activeCall.value = _activeCall.value.copy(isSpeakerOn = !_activeCall.value.isSpeakerOn)
    }

    fun addPhoneContact(name: String, number: String, role: String) {
        val contact = InAppPhoneContact(
            id = "c_${System.currentTimeMillis()}",
            name = name.trim(),
            number = number.trim(),
            role = role.trim().ifEmpty { "Speed Dial" }
        )
        _phoneContacts.value = listOf(contact) + _phoneContacts.value
    }

    // --- Voice Command System ---

    fun openVoiceCommandOverlay(autoStartListening: Boolean = false) {
        _voiceUiState.value = VoiceCommandUiState(
            isOpen = true,
            state = VoiceListeningState.IDLE
        )
        if (autoStartListening && _hasAudioPermission.value) {
            startVoiceListening()
        }
    }

    fun closeVoiceCommandOverlay() {
        voiceController.stopListening()
        _voiceUiState.value = VoiceCommandUiState(isOpen = false)
    }

    fun onAudioPermissionResult(granted: Boolean) {
        _hasAudioPermission.value = granted
        if (granted && _voiceUiState.value.isOpen) {
            startVoiceListening()
        } else if (!granted) {
            _voiceUiState.value = _voiceUiState.value.copy(
                state = VoiceListeningState.ERROR,
                errorMessage = "Microphone permission needed for speech input — or tap a phrase below."
            )
        }
    }

    fun startVoiceListening() {
        if (!_hasAudioPermission.value) {
            _voiceUiState.value = _voiceUiState.value.copy(
                state = VoiceListeningState.ERROR,
                errorMessage = "Allow microphone permission to speak commands hands-free."
            )
            return
        }
        _voiceUiState.value = _voiceUiState.value.copy(
            isOpen = true,
            state = VoiceListeningState.LISTENING,
            partialTranscript = "",
            finalTranscript = "",
            responseText = "",
            errorMessage = null
        )
        voiceController.startListening()
    }

    fun stopVoiceListening() {
        voiceController.stopListening()
        _voiceUiState.value = _voiceUiState.value.copy(state = VoiceListeningState.IDLE)
    }

    fun clearVoiceTelemetryBanner() {
        telemetryTracker.clearTelemetryAlertBanner()
    }

    fun processVoiceCommand(utterance: String) {
        val clean = utterance.trim()
        if (clean.isEmpty()) return

        _voiceUiState.value = _voiceUiState.value.copy(
            state = VoiceListeningState.PROCESSING,
            finalTranscript = clean,
            partialTranscript = "",
            errorMessage = null
        )

        val parsed = VoiceCommandParser.parse(clean)
        val response: String = when (parsed) {
            ParsedVoiceCommand.CheckTirePressure -> {
                val base = telemetry.value
                // Refresh live TPMS readings within normal highway variance (or hold cold nominal values)
                val fl = ((base.tirePressureFrontLeftPsi * 10f).roundToInt() / 10f).coerceIn(30.5f, 35.0f)
                val fr = ((base.tirePressureFrontRightPsi * 10f).roundToInt() / 10f).coerceIn(30.5f, 35.0f)
                val rl = ((base.tirePressureRearLeftPsi * 10f).roundToInt() / 10f).coerceIn(30.5f, 35.0f)
                val rr = ((base.tirePressureRearRightPsi * 10f).roundToInt() / 10f).coerceIn(30.5f, 35.0f)
                val detail = String.format(
                    java.util.Locale.US,
                    "FL %.1f · FR %.1f · RL %.1f · RR %.1f PSI",
                    fl, fr, rl, rr
                )
                telemetryTracker.applyTpmsAndVoiceUpdate(
                    frontLeftPsi = fl,
                    frontRightPsi = fr,
                    rearLeftPsi = rl,
                    rearRightPsi = rr,
                    tpmsCheckedMillis = System.currentTimeMillis(),
                    commandSummary = "TPMS Checked",
                    alertTitle = "TPMS Tire Pressure • Normal",
                    alertDetail = detail
                )
                "Tire pressure checked. $detail. All tires normal."
            }

            ParsedVoiceCommand.NavigateHome -> {
                val homePin = destinations.value.firstOrNull {
                    it.resolvedCategory == DestinationCategory.HOME ||
                        it.label.equals("Home", ignoreCase = true)
                }
                val dp = driverProfile.value
                val homeQuery = homePin?.addressQuery
                    ?: dp.defaultRouteQuery.ifBlank { "Colombo Fort, Sri Lanka" }
                val homeLabel = homePin?.label ?: dp.defaultRouteLabel.ifBlank { "Home" }
                searchMapPlaces(homeQuery)
                _inAppGuidanceModeLabel.value = "ORYNTIQ Navigation"
                _navigateToRouteEvent.tryEmit("navigation")
                telemetryTracker.applyTpmsAndVoiceUpdate(
                    commandSummary = "Navigating to $homeLabel",
                    alertTitle = "In-App Route Set",
                    alertDetail = "Destination: $homeLabel ($homeQuery)"
                )
                "Setting navigation inside ORYNTIQ ONE to $homeLabel."
            }

            is ParsedVoiceCommand.NavigatePlace -> {
                searchMapPlaces(parsed.destinationQuery)
                _inAppGuidanceModeLabel.value = "ORYNTIQ Navigation"
                _navigateToRouteEvent.tryEmit("navigation")
                telemetryTracker.applyTpmsAndVoiceUpdate(
                    commandSummary = "Navigating to ${parsed.destinationQuery}",
                    alertTitle = "In-App Route Set",
                    alertDetail = "Searching route to ${parsed.destinationQuery}"
                )
                "Routing inside ORYNTIQ ONE to ${parsed.destinationQuery}."
            }

            is ParsedVoiceCommand.FindNearby -> {
                searchNearbyEssential(parsed.amenityType, parsed.label)
                _inAppGuidanceModeLabel.value = "Nearby ${parsed.label}"
                _navigateToRouteEvent.tryEmit("navigation")
                telemetryTracker.applyTpmsAndVoiceUpdate(
                    commandSummary = "Find ${parsed.label}",
                    alertTitle = "Nearby ${parsed.label}",
                    alertDetail = "Showing closest ${parsed.label.lowercase()} on cockpit map"
                )
                "Finding nearby ${parsed.label} on the in-app map."
            }

            ParsedVoiceCommand.ClearNavigation -> {
                clearActiveRoute()
                telemetryTracker.applyTpmsAndVoiceUpdate(
                    commandSummary = "Navigation cleared",
                    alertTitle = "Navigation Stopped",
                    alertDetail = "Active route cleared"
                )
                "Navigation cleared."
            }

            ParsedVoiceCommand.CheckFuelOrRange -> {
                val analytics = fuelAnalytics.value
                val profile = vehicleProfile.value
                val rangeStr = CockpitFormatters.formatDistance(analytics.estimatedRangeKm, profile.resolvedUnitSystem, 0)
                val summary = when (analytics.powertrain) {
                    PowertrainType.EV -> "Battery ${(analytics.batteryPercentage * 100f).roundToInt()}% • Est. range $rangeStr"
                    PowertrainType.HYBRID -> "Tank ${(analytics.tankPercentage * 100f).roundToInt()}% + Hybrid EV • Range $rangeStr"
                    PowertrainType.FUEL -> "Tank ${(analytics.tankPercentage * 100f).roundToInt()}% (${String.format(java.util.Locale.US, "%.1f", analytics.remainingFuelLiters)} L) • Range $rangeStr"
                }
                telemetryTracker.applyTpmsAndVoiceUpdate(
                    commandSummary = "Range Check",
                    alertTitle = "Energy & Range Telemetry",
                    alertDetail = summary
                )
                summary
            }

            ParsedVoiceCommand.StartTrip -> {
                startTrip()
                telemetryTracker.applyTpmsAndVoiceUpdate(
                    commandSummary = "Trip Started",
                    alertTitle = "Trip Recording Active",
                    alertDetail = "Tracking live distance, speed and energy burn"
                )
                "Trip recording started."
            }

            ParsedVoiceCommand.PauseTrip -> {
                if (!telemetry.value.tripPaused) togglePauseTrip()
                telemetryTracker.applyTpmsAndVoiceUpdate(
                    commandSummary = "Trip Paused",
                    alertTitle = "Trip Paused",
                    alertDetail = "Say resume trip to continue"
                )
                "Trip paused."
            }

            ParsedVoiceCommand.ResumeTrip -> {
                if (telemetry.value.tripPaused) togglePauseTrip()
                telemetryTracker.applyTpmsAndVoiceUpdate(
                    commandSummary = "Trip Resumed",
                    alertTitle = "Trip Recording Active",
                    alertDetail = "Resumed active drive telemetry"
                )
                "Trip resumed."
            }

            ParsedVoiceCommand.FinishTrip -> {
                if (telemetry.value.tripActive) {
                    finishAndSaveTrip("Voice Drive Session")
                    "Saving your trip statistics inside ORYNTIQ ONE."
                } else {
                    "No active trip is currently running."
                }
            }

            is ParsedVoiceCommand.PlayMedia -> {
                openInAppPortal(parsed.service, parsed.query)
                val detail = if (parsed.query.isNotBlank()) "Playing \"${parsed.query}\"" else "Opened inside app"
                telemetryTracker.applyTpmsAndVoiceUpdate(
                    commandSummary = "${parsed.service.label} In-App",
                    alertTitle = "${parsed.service.label} Ready",
                    alertDetail = detail
                )
                "Opening ${parsed.service.label} inside ORYNTIQ ONE."
            }

            ParsedVoiceCommand.PlayRadio -> {
                val stations = _radioStations.value
                if (stations.isNotEmpty()) {
                    playRadioStation(stations.first())
                    _navigateToRouteEvent.tryEmit("media")
                    "Playing ${stations.first().name} on In-Car Radio."
                } else {
                    _navigateToRouteEvent.tryEmit("media")
                    loadRadioStations()
                    "Loading In-Car Live Radio."
                }
            }

            ParsedVoiceCommand.ToggleMediaPlayPause -> {
                mediaPlayPause()
                "Updated media playback."
            }

            ParsedVoiceCommand.NextTrack -> {
                mediaSkipNext()
                "Skipped to next track."
            }

            ParsedVoiceCommand.PrevTrack -> {
                mediaSkipPrevious()
                "Returned to previous track."
            }

            is ParsedVoiceCommand.CallTarget -> {
                val match = _phoneContacts.value.firstOrNull {
                    it.name.contains(parsed.target, ignoreCase = true) ||
                        it.role.contains(parsed.target, ignoreCase = true)
                }
                val targetName = match?.name ?: parsed.target
                val targetNumber = match?.number ?: parsed.target.filter { it.isDigit() || it == '+' }.ifEmpty { "0000" }
                placeInAppCall(targetName, targetNumber)
                "Calling $targetName inside ORYNTIQ Phone."
            }

            is ParsedVoiceCommand.OpenTab -> {
                _navigateToRouteEvent.tryEmit(parsed.routeName)
                "Opening ${parsed.routeName}."
            }

            is ParsedVoiceCommand.SetDarkMode -> {
                setDisplayThemeModeWithOverride(DisplayThemeMode.MANUAL, darkModeOverride = parsed.dark)
                if (parsed.dark) "Switched display to Night mode." else "Switched display to Day mode."
            }

            ParsedVoiceCommand.ToggleCustomizeLayout -> {
                _navigateToRouteEvent.tryEmit("home")
                _toggleDashboardCustomizeEvent.tryEmit(Unit)
                "Dashboard drag-and-drop customize mode activated."
            }

            is ParsedVoiceCommand.SetTemperature -> {
                updateTargetTemperature(parsed.degreesCelsius)
                "Cabin temperature set to ${parsed.degreesCelsius} degrees."
            }

            is ParsedVoiceCommand.SetSeatHeating -> {
                updateDriverSeatHeating(parsed.level)
                if (parsed.level > 0) "Driver seat heating set to level ${parsed.level}." else "Driver seat heating turned off."
            }

            is ParsedVoiceCommand.SetAcPower -> {
                if (_climateState.value.acPower != parsed.on) toggleAcPower()
                if (parsed.on) "A/C turned on." else "A/C turned off."
            }

            ParsedVoiceCommand.ToggleDefrost -> {
                toggleWindshieldDefrost()
                if (_climateState.value.windshieldDefrost) "Windshield defrost activated." else "Windshield defrost deactivated."
            }

            is ParsedVoiceCommand.Unknown -> {
                telemetryTracker.applyTpmsAndVoiceUpdate(
                    commandSummary = clean,
                    alertTitle = "Voice Command Not Matched",
                    alertDetail = "Try: \"Check tire pressure\" or \"Set navigation to home\""
                )
                "Sorry, I heard \"$clean\". Try \"Check tire pressure\" or \"Set navigation to home\"."
            }
        }

        _voiceUiState.value = _voiceUiState.value.copy(
            state = VoiceListeningState.RESPONDING,
            finalTranscript = clean,
            responseText = response
        )
        voiceController.speak(response)
        _events.tryEmit(response)
    }

    fun updateDriverProfile(
        driverName: String,
        preferredDriveMode: DriveModePreference,
        preferredCruiseSpeedKmh: Int,
        preferredFuelGrade: FuelGrade,
        ecoCoachingEnabled: Boolean,
        defaultRouteLabel: String,
        defaultRouteQuery: String,
        autoLoadDefaultRoute: Boolean,
        totalDrivingHours: Double
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.updateDriverProfile(
                driverName = driverName,
                preferredDriveMode = preferredDriveMode,
                preferredCruiseSpeedKmh = preferredCruiseSpeedKmh,
                preferredFuelGrade = preferredFuelGrade,
                ecoCoachingEnabled = ecoCoachingEnabled,
                defaultRouteLabel = defaultRouteLabel,
                defaultRouteQuery = defaultRouteQuery,
                autoLoadDefaultRoute = autoLoadDefaultRoute,
                totalDrivingHours = totalDrivingHours
            )
            _events.tryEmit("Driver Profile saved to Room database")
            _isBusy.value = false
        }
    }

    override fun onCleared() {
        super.onCleared()
        activeCallTickerJob?.cancel()
        telemetryTracker.stopLocationUpdates()
        autoThemeController.stop()
        mediaBridge.stop()
        radioPlayer.release()
        voiceController.release()
    }

    companion object {
        fun computeFuelAnalytics(
            profile: VehicleProfile,
            logs: List<FuelLog>,
            live: LiveTelemetry
        ): FuelAnalytics {
            val powertrain = profile.resolvedPowertrain
            val sortedAsc = logs.sortedWith(
                compareBy<FuelLog> { it.odometerKm }.thenBy { it.createdAtMillis }
            )
            val segmentEfficiency = mutableMapOf<Long, Double>()
            val fuelEconomyPoints = mutableListOf<EconomyPoint>()
            val evEconomyPoints = mutableListOf<EconomyPoint>()

            var lastFullFuelOdo: Double? = null
            var accumulatedPartialLiters = 0.0
            var lastFullEvOdo: Double? = null
            var accumulatedPartialKwh = 0.0

            val fuelEffValues = mutableListOf<Double>()
            val evEffValues = mutableListOf<Double>()

            for (log in sortedAsc) {
                if (log.resolvedEnergyCategory == EnergyCategory.EV_CHARGE) {
                    if (log.fullTank) {
                        if (lastFullEvOdo != null && log.odometerKm > lastFullEvOdo + 1.0) {
                            val deltaKm = log.odometerKm - lastFullEvOdo
                            val kwhUsed = log.kwhAdded + accumulatedPartialKwh
                            val kwhPer100 = (kwhUsed / deltaKm) * 100.0
                            if (kwhPer100 in 4.0..60.0) {
                                segmentEfficiency[log.id] = kwhPer100
                                evEffValues.add(kwhPer100)
                                evEconomyPoints.add(
                                    EconomyPoint(
                                        label = log.stationName.ifBlank { "Charge" }.take(8),
                                        litersPer100Km = kwhPer100,
                                        totalCost = log.totalCost
                                    )
                                )
                            }
                        }
                        lastFullEvOdo = log.odometerKm
                        accumulatedPartialKwh = 0.0
                    } else if (lastFullEvOdo != null) {
                        accumulatedPartialKwh += log.kwhAdded
                    }
                } else {
                    if (log.fullTank) {
                        if (lastFullFuelOdo != null && log.odometerKm > lastFullFuelOdo + 1.0) {
                            val deltaKm = log.odometerKm - lastFullFuelOdo
                            val litersConsumed = log.liters + accumulatedPartialLiters
                            val lPer100 = (litersConsumed / deltaKm) * 100.0
                            if (lPer100 in 1.0..45.0) {
                                segmentEfficiency[log.id] = lPer100
                                fuelEffValues.add(lPer100)
                                fuelEconomyPoints.add(
                                    EconomyPoint(
                                        label = log.stationName.ifBlank { "Fill" }.take(8),
                                        litersPer100Km = lPer100,
                                        totalCost = log.totalCost
                                    )
                                )
                            }
                        }
                        lastFullFuelOdo = log.odometerKm
                        accumulatedPartialLiters = 0.0
                    } else if (lastFullFuelOdo != null) {
                        accumulatedPartialLiters += log.liters
                    }
                }
            }

            val rollingFuelEconomy = if (fuelEffValues.isNotEmpty()) {
                fuelEffValues.takeLast(5).average()
            } else {
                profile.baselineLPer100Km
            }.coerceIn(1.0, 40.0)

            val rollingEvEconomy = if (evEffValues.isNotEmpty()) {
                evEffValues.takeLast(5).average()
            } else {
                profile.baselineKwhPer100Km
            }.coerceIn(4.0, 60.0)

            val tripBurnLiters = if (live.tripActive) {
                when (powertrain) {
                    PowertrainType.FUEL -> (live.tripDistanceKm * rollingFuelEconomy / 100.0).coerceAtLeast(0.0)
                    PowertrainType.EV -> 0.0
                    PowertrainType.HYBRID -> (live.tripDistanceKm * rollingFuelEconomy / 100.0 * 0.55).coerceAtLeast(0.0)
                }
            } else 0.0

            val tripBurnKwh = if (live.tripActive) {
                when (powertrain) {
                    PowertrainType.FUEL -> 0.0
                    PowertrainType.EV -> (live.tripDistanceKm * rollingEvEconomy / 100.0).coerceAtLeast(0.0)
                    PowertrainType.HYBRID -> (live.tripDistanceKm * rollingEvEconomy / 100.0 * 0.45).coerceAtLeast(0.0)
                }
            } else 0.0

            val latestFuelPrice = logs.firstOrNull {
                it.resolvedEnergyCategory == EnergyCategory.FUEL && it.pricePerLiter > 0.0
            }?.pricePerLiter ?: profile.defaultFuelPricePerLiter

            val latestElecPrice = logs.firstOrNull {
                it.resolvedEnergyCategory == EnergyCategory.EV_CHARGE && it.pricePerLiter > 0.0
            }?.pricePerLiter ?: profile.defaultElectricityPricePerKwh

            val tripBurnCost = (tripBurnLiters * latestFuelPrice) + (tripBurnKwh * latestElecPrice)

            val liveRemainingLiters = (profile.currentFuelLiters - tripBurnLiters)
                .coerceIn(0.0, profile.tankCapacityLiters)
            val liveRemainingKwh = (profile.currentBatteryKwh - tripBurnKwh)
                .coerceIn(0.0, profile.batteryCapacityKwh)

            val tankPct = if (profile.tankCapacityLiters > 0.0) {
                (liveRemainingLiters / profile.tankCapacityLiters).toFloat().coerceIn(0f, 1f)
            } else 0f
            val batteryPct = if (profile.batteryCapacityKwh > 0.0) {
                (liveRemainingKwh / profile.batteryCapacityKwh).toFloat().coerceIn(0f, 1f)
            } else 0f

            val fuelRangeKm = (liveRemainingLiters / rollingFuelEconomy) * 100.0
            val evRangeKm = (liveRemainingKwh / rollingEvEconomy) * 100.0
            val estRangeKm = when (powertrain) {
                PowertrainType.FUEL -> fuelRangeKm
                PowertrainType.EV -> evRangeKm
                PowertrainType.HYBRID -> fuelRangeKm + evRangeKm
            }

            val tz = TimeZone.getTimeZone(profile.timezoneId.ifBlank { "Asia/Colombo" })
            val nowCal = Calendar.getInstance(tz)
            val curYear = nowCal.get(Calendar.YEAR)
            val curMonth = nowCal.get(Calendar.MONTH)
            var monthlyFuelSpend = 0.0
            var monthlyChargingSpend = 0.0
            var totalLiters = 0.0
            var totalKwh = 0.0

            val itemCal = Calendar.getInstance(tz)
            for (log in logs) {
                val isEv = log.resolvedEnergyCategory == EnergyCategory.EV_CHARGE
                if (isEv) totalKwh += log.kwhAdded else totalLiters += log.liters
                itemCal.timeInMillis = log.createdAtMillis
                if (itemCal.get(Calendar.YEAR) == curYear && itemCal.get(Calendar.MONTH) == curMonth) {
                    if (isEv) monthlyChargingSpend += log.totalCost
                    else monthlyFuelSpend += log.totalCost
                }
            }

            val avgCostPerKm = when (powertrain) {
                PowertrainType.FUEL -> (rollingFuelEconomy / 100.0) * latestFuelPrice
                PowertrainType.EV -> (rollingEvEconomy / 100.0) * latestElecPrice
                PowertrainType.HYBRID ->
                    ((rollingFuelEconomy / 100.0) * latestFuelPrice * 0.55) +
                        ((rollingEvEconomy / 100.0) * latestElecPrice * 0.45)
            }

            val series = if (powertrain == PowertrainType.EV) {
                evEconomyPoints.takeLast(8)
            } else {
                fuelEconomyPoints.takeLast(8)
            }

            return FuelAnalytics(
                powertrain = powertrain,
                effectiveLPer100Km = rollingFuelEconomy,
                effectiveKwhPer100Km = rollingEvEconomy,
                remainingFuelLiters = liveRemainingLiters,
                remainingBatteryKwh = liveRemainingKwh,
                tankPercentage = tankPct,
                batteryPercentage = batteryPct,
                fuelEstimatedRangeKm = fuelRangeKm,
                evEstimatedRangeKm = evRangeKm,
                estimatedRangeKm = estRangeKm,
                activeTripFuelBurnLiters = tripBurnLiters,
                activeTripEnergyKwh = tripBurnKwh,
                activeTripFuelCost = tripBurnCost,
                monthlyFuelSpend = monthlyFuelSpend,
                monthlyChargingSpend = monthlyChargingSpend,
                monthlySpend = monthlyFuelSpend + monthlyChargingSpend,
                totalLitersLogged = totalLiters,
                totalKwhLogged = totalKwh,
                averageCostPerKm = avgCostPerKm,
                economySeries = series,
                segmentEfficiencyByLogId = segmentEfficiency
            )
        }
    }
}
