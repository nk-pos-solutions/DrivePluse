package com.example.location

import android.Manifest
import android.annotation.SuppressLint
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.BatteryManager
import android.os.Bundle
import android.os.Looper
import androidx.core.content.ContextCompat
import com.example.data.model.LiveTelemetry
import com.example.data.model.TelemetryCacheEntity
import com.google.android.gms.location.CurrentLocationRequest
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

class TelemetryTracker(
    context: Context,
    private val scope: CoroutineScope
) {
    private val appContext = context.applicationContext
    private val fusedClient: FusedLocationProviderClient by lazy(LazyThreadSafetyMode.NONE) {
        LocationServices.getFusedLocationProviderClient(appContext)
    }
    private val systemLocationManager: LocationManager? by lazy(LazyThreadSafetyMode.NONE) {
        appContext.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
    }

    private val _telemetry = MutableStateFlow(LiveTelemetry())
    val telemetry: StateFlow<LiveTelemetry> = _telemetry.asStateFlow()

    private var lastTripLocation: Location? = null
    private var lastSpeedLocation: Location? = null
    private var lastGnssFixWallTimeMs: Long = 0L
    private var lastAnySensorWallTimeMs: Long = 0L
    private var hasReceivedLiveSensorFix: Boolean = false
    private var tickerJob: Job? = null
    private var watchdogJob: Job? = null
    private var locationCallback: LocationCallback? = null
    private var gnssLocationListener: LocationListener? = null
    private var networkFallbackListener: LocationListener? = null
    private var batteryReceiver: BroadcastReceiver? = null

    fun startVehicleBatteryMonitor() {
        val bm = appContext.getSystemService(Context.BATTERY_SERVICE) as? BatteryManager
        val initialPct = bm?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
            ?.takeIf { it in 0..100 }
        if (initialPct != null) {
            _telemetry.update { it.copy(vehicleBatteryPercent = initialPct) }
        }
        if (batteryReceiver != null) return
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                if (intent == null) return
                val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
                val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100)
                if (level >= 0 && scale > 0) {
                    val pct = ((level * 100f) / scale.toFloat()).toInt().coerceIn(0, 100)
                    _telemetry.update { it.copy(vehicleBatteryPercent = pct) }
                }
            }
        }
        batteryReceiver = receiver
        try {
            ContextCompat.registerReceiver(
                appContext,
                receiver,
                IntentFilter(Intent.ACTION_BATTERY_CHANGED),
                ContextCompat.RECEIVER_NOT_EXPORTED
            )
        } catch (_: Exception) {
            batteryReceiver = null
        }
    }

    fun hydrateFromCache(cache: TelemetryCacheEntity, nowMs: Long = System.currentTimeMillis()) {
        if (hasReceivedLiveSensorFix) return
        val ageMs = (nowMs - cache.cachedAtMillis).coerceAtLeast(0L)
        // Hold recent speed briefly if app just relaunched within 15s, otherwise rest safely at 0 km/h
        val restoredSpeed = if (ageMs <= 15_000L) {
            resolveInterruptionSpeed(cache.speedKmh, ageMs).first
        } else {
            0f
        }
        val (restoredGear, restoredRpm) = deriveGearAndRpm(restoredSpeed, restoredSpeed)
        _telemetry.update { current ->
            if (hasReceivedLiveSensorFix) return@update current
            current.copy(
                hasLocationPermission = checkPermission(),
                hasGpsFix = cache.latitude != null && cache.longitude != null,
                isCachedSnapshot = true,
                lastLiveSensorAtMillis = cache.cachedAtMillis,
                speedKmh = restoredSpeed,
                rpm = if (restoredSpeed < 1.5f) 800 else restoredRpm,
                maxRpm = cache.maxRpm.coerceAtLeast(5000),
                gearLabel = if (restoredSpeed < 1.5f) "P" else restoredGear,
                bearingDegrees = cache.bearingDegrees,
                altitudeMeters = cache.altitudeMeters,
                accuracyMeters = cache.accuracyMeters,
                latitude = cache.latitude,
                longitude = cache.longitude,
                tripActive = cache.tripActive,
                tripPaused = cache.tripPaused,
                tripDistanceKm = cache.tripDistanceKm,
                tripDurationSeconds = cache.tripDurationSeconds,
                tripMaxSpeedKmh = cache.tripMaxSpeedKmh,
                tripAvgSpeedKmh = cache.tripAvgSpeedKmh
            )
        }
        if (cache.tripActive && !cache.tripPaused) {
            startTicker()
        }
        startSensorContinuityWatchdog()
    }

    fun checkPermission(): Boolean {
        val fine = ContextCompat.checkSelfPermission(
            appContext,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(
            appContext,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        return fine || coarse
    }

    fun onPermissionUpdated(granted: Boolean) {
        val hasPerm = granted || checkPermission()
        _telemetry.update { it.copy(hasLocationPermission = hasPerm) }
        if (hasPerm) {
            startLocationUpdates()
        }
    }

    @SuppressLint("MissingPermission")
    fun startLocationUpdates() {
        if (!checkPermission()) {
            _telemetry.update { it.copy(hasLocationPermission = false, isGpsActive = false) }
            return
        }

        // Seed coordinates immediately from last known fix without falsifying live speed
        if (!_telemetry.value.hasGpsFix) {
            bestSystemLastKnownLocation()?.let { seed ->
                handleLocation(seed, seedCoordinatesOnly = true)
            }
        }

        // Always ensure direct 100% offline GNSS LocationManager listener is active
        registerOfflineGnssUpdates()

        if (locationCallback != null) return

        val request = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 100L)
            .setMinUpdateIntervalMillis(0L)
            .setMinUpdateDistanceMeters(0f)
            .setMaxUpdateDelayMillis(0L)
            .setWaitForAccurateLocation(false)
            .build()

        val callback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                val loc = result.lastLocation ?: return
                handleLocation(loc, seedCoordinatesOnly = false)
            }
        }
        locationCallback = callback
        _telemetry.update { it.copy(hasLocationPermission = true, isGpsActive = true) }
        startSensorContinuityWatchdog()

        try {
            fusedClient.lastLocation.addOnSuccessListener { lastLoc ->
                if (lastLoc != null && !_telemetry.value.hasGpsFix) {
                    handleLocation(lastLoc, seedCoordinatesOnly = true)
                }
            }
            fusedClient.requestLocationUpdates(request, callback, Looper.getMainLooper())
        } catch (_: SecurityException) {
            _telemetry.update { it.copy(hasLocationPermission = false, isGpsActive = false) }
        }
    }

    @SuppressLint("MissingPermission")
    fun refreshCurrentLocationNow() {
        if (!checkPermission()) {
            _telemetry.update { it.copy(hasLocationPermission = false, isGpsActive = false) }
            return
        }
        startLocationUpdates()
        bestSystemLastKnownLocation()?.let { seed ->
            if (!_telemetry.value.hasGpsFix) {
                handleLocation(seed, seedCoordinatesOnly = true)
            }
        }
        try {
            val req = CurrentLocationRequest.Builder()
                .setPriority(Priority.PRIORITY_HIGH_ACCURACY)
                .setMaxUpdateAgeMillis(5_000L)
                .setDurationMillis(3_500L)
                .build()
            val cts = CancellationTokenSource()
            fusedClient.getCurrentLocation(req, cts.token)
                .addOnSuccessListener { currentLoc ->
                    if (currentLoc != null) {
                        val ageMs = System.currentTimeMillis() - currentLoc.time
                        handleLocation(currentLoc, seedCoordinatesOnly = ageMs > 10_000L)
                    }
                }
                .addOnFailureListener {
                    if (!_telemetry.value.hasGpsFix) {
                        bestSystemLastKnownLocation()?.let { handleLocation(it, seedCoordinatesOnly = true) }
                    }
                }
        } catch (_: SecurityException) {
            _telemetry.update { it.copy(hasLocationPermission = false, isGpsActive = false) }
        }
    }

    @SuppressLint("MissingPermission")
    suspend fun awaitFreshLocation(timeoutMs: Long = 2200L): Location? {
        if (!checkPermission()) return null
        startLocationUpdates()

        val fresh = withTimeoutOrNull(timeoutMs) {
            suspendCancellableCoroutine<Location?> { cont ->
                val cts = CancellationTokenSource()
                cont.invokeOnCancellation { cts.cancel() }
                try {
                    val req = CurrentLocationRequest.Builder()
                        .setPriority(Priority.PRIORITY_HIGH_ACCURACY)
                        .setMaxUpdateAgeMillis(5_000L)
                        .setDurationMillis(timeoutMs)
                        .build()
                    fusedClient.getCurrentLocation(req, cts.token)
                        .addOnSuccessListener { loc ->
                            if (loc != null) {
                                val ageMs = System.currentTimeMillis() - loc.time
                                handleLocation(loc, seedCoordinatesOnly = ageMs > 10_000L)
                            }
                            if (cont.isActive) cont.resume(loc)
                        }
                        .addOnFailureListener {
                            if (cont.isActive) cont.resume(null)
                        }
                } catch (_: Exception) {
                    if (cont.isActive) cont.resume(null)
                }
            }
        }
        if (fresh != null) return fresh

        return bestSystemLastKnownLocation()?.also { handleLocation(it, seedCoordinatesOnly = true) }
    }

    @SuppressLint("MissingPermission")
    private fun registerOfflineGnssUpdates() {
        val lm = systemLocationManager ?: return
        if (gnssLocationListener == null) {
            val gpsListener = object : LocationListener {
                override fun onLocationChanged(location: Location) {
                    lastGnssFixWallTimeMs = System.currentTimeMillis()
                    handleLocation(location, seedCoordinatesOnly = false)
                }

                @Deprecated("Deprecated in Java")
                override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) = Unit
                override fun onProviderEnabled(provider: String) = Unit
                override fun onProviderDisabled(provider: String) = Unit
            }
            gnssLocationListener = gpsListener
            try {
                if (lm.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                    // Direct 0ms / 0m hardware GNSS satellite updates — 0% delay
                    lm.requestLocationUpdates(
                        LocationManager.GPS_PROVIDER,
                        0L,
                        0f,
                        gpsListener,
                        Looper.getMainLooper()
                    )
                }
            } catch (_: Exception) {
                // GPS provider unavailable on unit
            }
        }

        if (networkFallbackListener == null) {
            val netListener = object : LocationListener {
                override fun onLocationChanged(location: Location) {
                    // Only use network provider when GNSS hasn't produced a recent fix; never overwrite live speed
                    val gnssFresh = (System.currentTimeMillis() - lastGnssFixWallTimeMs) < 12_000L
                    if (!gnssFresh) {
                        handleLocation(location, seedCoordinatesOnly = true)
                    }
                }

                @Deprecated("Deprecated in Java")
                override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) = Unit
                override fun onProviderEnabled(provider: String) = Unit
                override fun onProviderDisabled(provider: String) = Unit
            }
            networkFallbackListener = netListener
            try {
                if (lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
                    lm.requestLocationUpdates(
                        LocationManager.NETWORK_PROVIDER,
                        10_000L,
                        25f,
                        netListener,
                        Looper.getMainLooper()
                    )
                }
            } catch (_: Exception) {
                // Network provider unavailable offline
            }
        }
    }

    @SuppressLint("MissingPermission")
    private fun bestSystemLastKnownLocation(): Location? {
        val lm = systemLocationManager ?: return null
        val providers = listOf(
            LocationManager.GPS_PROVIDER,
            LocationManager.NETWORK_PROVIDER,
            LocationManager.PASSIVE_PROVIDER
        )
        var best: Location? = null
        for (provider in providers) {
            val candidate = try {
                lm.getLastKnownLocation(provider)
            } catch (_: Exception) {
                null
            } ?: continue
            if (best == null) {
                best = candidate
            } else {
                val timeDelta = candidate.time - best.time
                val significantlyNewer = timeDelta > 120_000L
                val significantlyOlder = timeDelta < -120_000L
                val moreAccurate = candidate.hasAccuracy() &&
                    (!best.hasAccuracy() || candidate.accuracy < best.accuracy)
                if (significantlyNewer || (!significantlyOlder && moreAccurate)) {
                    best = candidate
                }
            }
        }
        return best
    }

    private fun handleLocation(location: Location, seedCoordinatesOnly: Boolean) {
        val isGpsProvider = location.provider == LocationManager.GPS_PROVIDER
        val nowMs = System.currentTimeMillis()
        if (!seedCoordinatesOnly) {
            hasReceivedLiveSensorFix = true
            lastAnySensorWallTimeMs = nowMs
        }
        if (isGpsProvider && !seedCoordinatesOnly) {
            lastGnssFixWallTimeMs = nowMs
        }
        // Reject low-accuracy network updates when fresh satellite GNSS is running
        val gnssActiveRecently = (nowMs - lastGnssFixWallTimeMs) < 10_000L
        if (!isGpsProvider && gnssActiveRecently && !location.hasSpeed()) {
            return
        }

        val prevSpeedLoc = lastSpeedLocation
        val computedSpeedKmh = if (seedCoordinatesOnly) {
            _telemetry.value.speedKmh
        } else {
            resolveSpeedKmh(
                hasSpeed = location.hasSpeed(),
                rawSpeedMps = location.speed,
                prevLat = prevSpeedLoc?.latitude,
                prevLon = prevSpeedLoc?.longitude,
                prevTimeMs = prevSpeedLoc?.time,
                curLat = location.latitude,
                curLon = location.longitude,
                curTimeMs = location.time,
                accuracyMeters = if (location.hasAccuracy()) location.accuracy else null
            )
        }
        if (!seedCoordinatesOnly) {
            lastSpeedLocation = location
        }

        val bearing = if (location.hasBearing()) location.bearing else _telemetry.value.bearingDegrees
        val altitude = if (location.hasAltitude()) location.altitude else _telemetry.value.altitudeMeters
        val accuracy = if (location.hasAccuracy()) location.accuracy else _telemetry.value.accuracyMeters

        _telemetry.update { current ->
            var newDistKm = current.tripDistanceKm
            var newMaxSpeed = current.tripMaxSpeedKmh
            if (!seedCoordinatesOnly && current.tripActive && !current.tripPaused) {
                val prev = lastTripLocation
                if (prev != null) {
                    val deltaMeters = prev.distanceTo(location)
                    val dtSec = ((location.time - prev.time).coerceAtLeast(250L)) / 1000.0
                    if (deltaMeters >= 1.5f && deltaMeters / dtSec <= 120.0) {
                        newDistKm += deltaMeters / 1000.0
                    }
                }
                lastTripLocation = location
                if (computedSpeedKmh > newMaxSpeed) {
                    newMaxSpeed = computedSpeedKmh
                }
            }

            val avgSpeed = if (current.tripDurationSeconds > 0 && newDistKm > 0.0) {
                ((newDistKm / (current.tripDurationSeconds / 3600.0)).toFloat()).coerceAtMost(400f)
            } else {
                current.tripAvgSpeedKmh
            }

            val (gear, derivedRpm) = deriveGearAndRpm(
                speedKmh = computedSpeedKmh,
                prevSpeedKmh = current.speedKmh
            )

            current.copy(
                hasLocationPermission = true,
                isGpsActive = true,
                hasGpsFix = true,
                isCachedSnapshot = seedCoordinatesOnly && !hasReceivedLiveSensorFix,
                lastLiveSensorAtMillis = if (!seedCoordinatesOnly) nowMs else current.lastLiveSensorAtMillis,
                speedKmh = computedSpeedKmh,
                rpm = derivedRpm,
                maxRpm = 7000,
                gearLabel = gear,
                bearingDegrees = bearing,
                altitudeMeters = altitude,
                accuracyMeters = accuracy,
                latitude = location.latitude,
                longitude = location.longitude,
                tripDistanceKm = newDistKm,
                tripMaxSpeedKmh = newMaxSpeed,
                tripAvgSpeedKmh = avgSpeed
            )
        }
    }

    private fun startSensorContinuityWatchdog() {
        if (watchdogJob?.isActive == true) return
        watchdogJob = scope.launch {
            while (isActive) {
                delay(1000L)
                val current = _telemetry.value
                val lastLive = lastAnySensorWallTimeMs.takeIf { it > 0L } ?: current.lastLiveSensorAtMillis
                if (lastLive > 0L && current.speedKmh > 0.5f) {
                    val elapsedMs = (System.currentTimeMillis() - lastLive).coerceAtLeast(0L)
                    if (elapsedMs >= 1_800L) {
                        val (nextSpeed, holdingCached) = resolveInterruptionSpeed(current.speedKmh, elapsedMs)
                        val (gear, rpm) = deriveGearAndRpm(nextSpeed, current.speedKmh)
                        _telemetry.update { latest ->
                            if (latest.lastLiveSensorAtMillis > lastLive) {
                                latest
                            } else {
                                latest.copy(
                                    isCachedSnapshot = holdingCached,
                                    speedKmh = nextSpeed,
                                    rpm = rpm,
                                    gearLabel = gear
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    private fun deriveGearAndRpm(speedKmh: Float, prevSpeedKmh: Float): Pair<String, Int> {
        if (speedKmh < 1.5f) return "P" to 800
        val accelBoost = ((speedKmh - prevSpeedKmh) * 65f).coerceIn(-350f, 950f)
        val (gear, bandMin, bandMax) = when {
            speedKmh < 22f -> Triple("D1", 0f, 22f)
            speedKmh < 45f -> Triple("D2", 18f, 45f)
            speedKmh < 72f -> Triple("D3", 38f, 72f)
            speedKmh < 105f -> Triple("D4", 62f, 105f)
            speedKmh < 140f -> Triple("D5", 92f, 140f)
            else -> Triple("D6", 122f, 190f)
        }
        val frac = ((speedKmh - bandMin) / (bandMax - bandMin)).coerceIn(0f, 1f)
        val baseRpm = 1450f + frac * 3950f + accelBoost
        return gear to baseRpm.toInt().coerceIn(850, 7000)
    }

    fun startTrip() {
        lastTripLocation = null
        _telemetry.update {
            it.copy(
                tripActive = true,
                tripPaused = false,
                tripDistanceKm = 0.0,
                tripDurationSeconds = 0L,
                tripMaxSpeedKmh = it.speedKmh,
                tripAvgSpeedKmh = 0f
            )
        }
        startTicker()
    }

    fun togglePauseTrip() {
        val state = _telemetry.value
        if (!state.tripActive) return
        val pausing = !state.tripPaused
        if (pausing) {
            lastTripLocation = null
        }
        _telemetry.update { it.copy(tripPaused = pausing) }
    }

    fun resetTrip(): LiveTelemetry {
        tickerJob?.cancel()
        tickerJob = null
        lastTripLocation = null
        val snapshot = _telemetry.value
        _telemetry.update {
            it.copy(
                tripActive = false,
                tripPaused = false,
                tripDistanceKm = 0.0,
                tripDurationSeconds = 0L,
                tripMaxSpeedKmh = 0f,
                tripAvgSpeedKmh = 0f
            )
        }
        return snapshot
    }

    fun applyTpmsAndVoiceUpdate(
        frontLeftPsi: Float? = null,
        frontRightPsi: Float? = null,
        rearLeftPsi: Float? = null,
        rearRightPsi: Float? = null,
        tpmsCheckedMillis: Long? = null,
        commandSummary: String? = null,
        alertTitle: String? = null,
        alertDetail: String? = null
    ) {
        _telemetry.update { current ->
            current.copy(
                tirePressureFrontLeftPsi = frontLeftPsi ?: current.tirePressureFrontLeftPsi,
                tirePressureFrontRightPsi = frontRightPsi ?: current.tirePressureFrontRightPsi,
                tirePressureRearRightPsi = rearRightPsi ?: current.tirePressureRearRightPsi,
                tirePressureRearLeftPsi = rearLeftPsi ?: current.tirePressureRearLeftPsi,
                tirePressureLastCheckedMillis = tpmsCheckedMillis ?: current.tirePressureLastCheckedMillis,
                lastVoiceCommandSummary = commandSummary ?: current.lastVoiceCommandSummary,
                lastTelemetryAlertTitle = alertTitle,
                lastTelemetryAlertDetail = alertDetail
            )
        }
    }

    fun clearTelemetryAlertBanner() {
        _telemetry.update {
            it.copy(
                lastTelemetryAlertTitle = null,
                lastTelemetryAlertDetail = null
            )
        }
    }

    private fun startTicker() {
        tickerJob?.cancel()
        tickerJob = scope.launch {
            while (isActive) {
                delay(1000L)
                _telemetry.update { state ->
                    if (state.tripActive && !state.tripPaused) {
                        val nextSeconds = state.tripDurationSeconds + 1L
                        val avg = if (nextSeconds > 0 && state.tripDistanceKm > 0.0) {
                            ((state.tripDistanceKm / (nextSeconds / 3600.0)).toFloat()).coerceAtMost(400f)
                        } else 0f
                        state.copy(
                            tripDurationSeconds = nextSeconds,
                            tripAvgSpeedKmh = avg
                        )
                    } else state
                }
            }
        }
    }

    fun stopLocationUpdates() {
        tickerJob?.cancel()
        tickerJob = null
        watchdogJob?.cancel()
        watchdogJob = null
        locationCallback?.let { cb ->
            fusedClient.removeLocationUpdates(cb)
        }
        locationCallback = null
        gnssLocationListener?.let { listener ->
            try {
                systemLocationManager?.removeUpdates(listener)
            } catch (_: Exception) {
                // Ignore cleanup failure
            }
        }
        gnssLocationListener = null
        networkFallbackListener?.let { listener ->
            try {
                systemLocationManager?.removeUpdates(listener)
            } catch (_: Exception) {
                // Ignore cleanup failure
            }
        }
        networkFallbackListener = null
        batteryReceiver?.let { receiver ->
            try {
                appContext.unregisterReceiver(receiver)
            } catch (_: Exception) {
                // Ignore cleanup failure
            }
        }
        batteryReceiver = null
    }

    companion object {
        /**
         * Holds last valid speed during brief GNSS/sensor interruptions (< 4.5s), then gently
         * coasts down between 4.5s and 10s so the speedometer stays smooth without abrupt 0 snaps.
         */
        fun resolveInterruptionSpeed(
            currentSpeedKmh: Float,
            elapsedSinceFixMs: Long
        ): Pair<Float, Boolean> {
            val clamped = currentSpeedKmh.coerceIn(0f, 340f)
            return when {
                elapsedSinceFixMs < 4_500L -> clamped to true
                elapsedSinceFixMs < 10_000L -> {
                    val decayed = clamped * 0.72f
                    (if (decayed < 1.2f) 0f else decayed) to true
                }
                else -> 0f to true
            }
        }
        /**
         * Pure offline GNSS speed resolver: uses satellite Doppler speed (`hasSpeed`) first
         * and falls back to Haversine displacement/delta-time when GNSS fixes omit speed.
         * Snaps stationary drift (< 1.2 km/h) cleanly to 0 km/h.
         */
        fun resolveSpeedKmh(
            hasSpeed: Boolean,
            rawSpeedMps: Float,
            prevLat: Double?,
            prevLon: Double?,
            prevTimeMs: Long?,
            curLat: Double,
            curLon: Double,
            curTimeMs: Long,
            accuracyMeters: Float?
        ): Float {
            if (hasSpeed && rawSpeedMps >= 0f && !rawSpeedMps.isNaN()) {
                val dopplerKmh = (rawSpeedMps * 3.6f).coerceIn(0f, 340f)
                return if (dopplerKmh < 1.2f) 0f else dopplerKmh
            }
            if (prevLat != null && prevLon != null && prevTimeMs != null) {
                val dtMs = curTimeMs - prevTimeMs
                if (dtMs in 40L..10_000L) {
                    val distMeters = haversineMeters(prevLat, prevLon, curLat, curLon)
                    val dtSec = dtMs / 1000.0
                    val minMoveThreshold = if (dtSec < 1.5 && accuracyMeters != null && accuracyMeters > 15f) {
                        1.8
                    } else {
                        0.4
                    }
                    if (distMeters < minMoveThreshold) return 0f
                    val derivedKmh = ((distMeters / dtSec) * 3.6).toFloat()
                    if (derivedKmh in 1.2f..320f) {
                        return derivedKmh
                    }
                }
            }
            return 0f
        }

        private fun haversineMeters(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
            val r = 6_371_000.0
            val dLat = Math.toRadians(lat2 - lat1)
            val dLon = Math.toRadians(lon2 - lon1)
            val a = sin(dLat / 2) * sin(dLat / 2) +
                cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
                sin(dLon / 2) * sin(dLon / 2)
            val c = 2 * atan2(sqrt(a), sqrt(1 - a))
            return r * c
        }
    }
}
