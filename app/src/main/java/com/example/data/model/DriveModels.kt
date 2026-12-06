package com.example.data.model

import android.graphics.Bitmap
import androidx.room.Entity
import androidx.room.PrimaryKey

enum class UnitSystem(val speedLabel: String, val distanceLabel: String, val volumeLabel: String) {
    METRIC("km/h", "km", "L"),
    IMPERIAL("mph", "mi", "gal");

    companion object {
        fun fromRaw(raw: String?): UnitSystem =
            entries.firstOrNull { it.name == raw } ?: METRIC
    }
}

enum class PowertrainType(val label: String, val shortLabel: String) {
    FUEL("Petrol / Diesel", "Fuel"),
    EV("Electric (EV)", "EV"),
    HYBRID("Hybrid / PHEV", "Hybrid");

    companion object {
        fun fromRaw(raw: String?): PowertrainType =
            entries.firstOrNull { it.name == raw } ?: FUEL
    }
}

enum class EnergyCategory(val label: String) {
    FUEL("Fuel Fill-Up"),
    EV_CHARGE("EV Charging");

    companion object {
        fun fromRaw(raw: String?): EnergyCategory =
            entries.firstOrNull { it.name == raw } ?: FUEL
    }
}

enum class CockpitStyle(
    val label: String,
    val subtitle: String,
    val description: String
) {
    DYNAMIC(
        label = "Dynamic",
        subtitle = "Telemetry • Map • Tri-Stack",
        description = "3-partition split: left telemetry, wide borderless navigation center, music, weather & vehicle stacked right."
    ),
    PREMIUM(
        label = "Premium",
        subtitle = "Weather + Music • Telemetry • Vehicle",
        description = "3-partition showcase: borderless weather & music left, seamless center telemetry, full vehicle render right."
    ),
    CALM(
        label = "Calm",
        subtitle = "Music • Seamless Map • Weather",
        description = "Relaxed 3-partition layout: music control left, wide borderless navigation center, seamless weather right."
    ),
    CLASSIC(
        label = "Classic",
        subtitle = "Default Signature Layout",
        description = "Our signature balanced layout with telemetry, music, weather, energy gauge & centerpiece vehicle stage."
    );

    companion object {
        fun fromRaw(raw: String?): CockpitStyle =
            entries.firstOrNull { it.name == raw } ?: CLASSIC
    }
}

enum class CockpitLook(
    val label: String,
    val tagline: String,
    val description: String,
    val personality: String
) {
    SKYLINE(
        label = "ORYNTIQ SKYLINE",
        tagline = "Atmospheric & premium",
        description = "A modern city-inspired interface with elegant gold accents, glass-like panels and cinematic automotive backgrounds.",
        personality = "Premium, modern, cinematic"
    ),
    SPORT(
        label = "ORYNTIQ SPORT",
        tagline = "Dynamic & performance",
        description = "A performance-oriented interface with bold panels, strong contrast, graphite surfaces and controlled champagne-gold highlights.",
        personality = "Sporty, energetic, powerful"
    ),
    CLASSIC(
        label = "ORYNTIQ CLASSIC",
        tagline = "Minimal & sophisticated",
        description = "A clean luxury interface with refined typography, spacious layouts, subtle borders and premium gold detailing.",
        personality = "Elegant, timeless, sophisticated"
    );

    companion object {
        fun fromRaw(raw: String?): CockpitLook =
            entries.firstOrNull { it.name == raw } ?: SKYLINE
    }
}

enum class CockpitWallpaper(val label: String, val description: String) {
    AUTO_SRI_LANKA("Sri Lanka Auto", "Colombo skyline at night, coast by day"),
    COLOMBO_SKYLINE("Colombo Dusk", "Lotus Tower & waterfront skyline"),
    COASTAL_HIGHWAY("Coastal Drive", "Southern palm coast morning"),
    TEA_HIGHLANDS("Hill Country", "Ella tea hills misty twilight"),
    DARK_STUDIO("Dark Studio", "Minimal smoked carbon horizon");

    companion object {
        fun fromRaw(raw: String?): CockpitWallpaper =
            entries.firstOrNull { it.name == raw } ?: AUTO_SRI_LANKA
    }
}

enum class GaugeStyle(
    val label: String,
    val description: String,
    val isCircular: Boolean = true
) {
    CLASSIC_CLUSTER(
        label = "OEM Cluster",
        description = "Multi-ring ticks with glowing pointer tip",
        isCircular = true
    ),
    FLAT_DESIGN(
        label = "Flat Design",
        description = "Clean matte dual arcs with crisp minimal ticks",
        isCircular = true
    ),
    DIGITAL_RETRO(
        label = "Digital Retro",
        description = "80s segmented LCD blocks & phosphor monospace dial",
        isCircular = true
    ),
    HIGH_CONTRAST_RACING(
        label = "High-Contrast Racing",
        description = "Motorsport dark dial, shift-light redline & white needle",
        isCircular = true
    ),
    DIGITAL_MINIMAL(
        label = "Digit Telemetry",
        description = "Large crisp digital speed readout with live gear & RPM pill",
        isCircular = false
    );

    companion object {
        fun fromRaw(raw: String?): GaugeStyle =
            entries.firstOrNull { it.name == raw } ?: CLASSIC_CLUSTER
    }
}

enum class DisplayThemeMode(
    val label: String,
    val shortLabel: String,
    val description: String
) {
    AUTO("Auto (Time & Headlights)", "Auto", "Switches using sunset clock, car headlights & light sensor"),
    TIME_SCHEDULE("Sunset Schedule", "Schedule", "Switches automatically between sunset and sunrise"),
    HEADLIGHT_SENSOR("Headlights / Sensor", "Sensor", "Follows vehicle night signal & ambient light sensor"),
    MANUAL("Manual Lock", "Manual", "Stays on your chosen Day or Night palette");

    companion object {
        fun fromRaw(raw: String?): DisplayThemeMode =
            entries.firstOrNull { it.name == raw } ?: AUTO
    }
}

enum class TimeOfDayPhase(val label: String) {
    MORNING("Morning"),
    AFTERNOON("Afternoon"),
    EVENING("Evening"),
    NIGHT("Night")
}

data class DisplayAutomationStatus(
    val mode: DisplayThemeMode = DisplayThemeMode.AUTO,
    val effectiveDarkMode: Boolean = true,
    val activeTriggerReason: String = "Sunset Schedule",
    val ambientLux: Float? = null,
    val hasLightSensor: Boolean = false,
    val carNightModeActive: Boolean = false,
    val sunsetLabel: String = "18:00",
    val timeOfDayPhase: TimeOfDayPhase = TimeOfDayPhase.NIGHT
)

enum class FuelGrade(val label: String, val isEvCharger: Boolean = false) {
    PETROL_92("Petrol 92", false),
    PETROL_95("Petrol 95", false),
    AUTO_DIESEL("Auto Diesel", false),
    SUPER_DIESEL("Super Diesel", false),
    EV_DC_FAST("DC Fast (CCS2)", true),
    EV_AC_PUBLIC("AC Public (Type 2)", true),
    EV_HOME("Home Wallbox", true),
    EV_SOLAR("Solar / Off-Peak", true),
    OTHER("Other", false);

    companion object {
        fun fuelGrades(): List<FuelGrade> = listOf(PETROL_92, PETROL_95, AUTO_DIESEL, SUPER_DIESEL, OTHER)
        fun evGrades(): List<FuelGrade> = listOf(EV_DC_FAST, EV_AC_PUBLIC, EV_HOME, EV_SOLAR, OTHER)

        fun fromRaw(raw: String?): FuelGrade = when (raw) {
            "REGULAR" -> PETROL_92
            "PREMIUM" -> PETROL_95
            "DIESEL" -> AUTO_DIESEL
            else -> entries.firstOrNull { it.name == raw } ?: PETROL_92
        }
    }
}

enum class DestinationCategory(val label: String) {
    HOME("Home"),
    WORK("Work"),
    FUEL("Fuel"),
    EV_CHARGE("EV Charger"),
    PARKING("Parking"),
    SERVICE("Service"),
    CUSTOM("Place");

    companion object {
        fun fromRaw(raw: String?): DestinationCategory =
            entries.firstOrNull { it.name == raw } ?: CUSTOM
    }
}

@Entity(tableName = "vehicle_profile")
data class VehicleProfile(
    @PrimaryKey val id: Int = 1,
    val vehicleName: String = "Renault Kwid",
    val powertrainType: String = PowertrainType.FUEL.name,
    val tankCapacityLiters: Double = 50.0,
    val currentFuelLiters: Double = 36.5,
    val batteryCapacityKwh: Double = 60.0,
    val currentBatteryKwh: Double = 46.8,
    val odometerKm: Double = 24500.0,
    val baselineLPer100Km: Double = 7.2,
    val baselineKwhPer100Km: Double = 15.5,
    val defaultFuelPricePerLiter: Double = 340.0,
    val defaultElectricityPricePerKwh: Double = 90.0,
    val currencySymbol: String = "Rs. ",
    val countryCode: String = "LK",
    val timezoneId: String = "Asia/Colombo",
    val unitSystem: String = UnitSystem.METRIC.name,
    val cockpitLook: String = CockpitLook.SKYLINE.name,
    val cockpitStyle: String = CockpitStyle.CLASSIC.name,
    val wallpaperId: String = CockpitWallpaper.AUTO_SRI_LANKA.name,
    val gaugeStyle: String = GaugeStyle.CLASSIC_CLUSTER.name,
    val displayThemeMode: String = DisplayThemeMode.AUTO.name,
    val darkMode: Boolean = true,
    val keepScreenAwake: Boolean = true,
    val headlightMode: String = "AUTO",
    val speedLimitAlertEnabled: Boolean = true,
    val speedLimitThresholdKmh: Int = 80,
    val vehicleColorHex: Long = 0L,
    val dashboardCardOrder: String = DEFAULT_DASHBOARD_CARD_ORDER,
    val updatedAtMillis: Long = System.currentTimeMillis()
) {
    val resolvedDashboardCardOrder: List<DashboardCardType>
        get() = parseDashboardCardOrder(dashboardCardOrder)

    val resolvedUnitSystem: UnitSystem
        get() = UnitSystem.fromRaw(unitSystem)

    val resolvedLook: CockpitLook
        get() = CockpitLook.fromRaw(cockpitLook)

    val resolvedStyle: CockpitStyle
        get() = CockpitStyle.fromRaw(cockpitStyle)

    val resolvedWallpaper: CockpitWallpaper
        get() = CockpitWallpaper.fromRaw(wallpaperId)

    val resolvedGaugeStyle: GaugeStyle
        get() = GaugeStyle.fromRaw(gaugeStyle)

    val resolvedDisplayThemeMode: DisplayThemeMode
        get() = DisplayThemeMode.fromRaw(displayThemeMode)

    val resolvedPowertrain: PowertrainType
        get() = PowertrainType.fromRaw(powertrainType)
}

@Entity(tableName = "fuel_logs")
data class FuelLog(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val stationName: String = "",
    val energyCategory: String = EnergyCategory.FUEL.name,
    val fuelGrade: String = FuelGrade.PETROL_92.name,
    val liters: Double = 0.0,
    val kwhAdded: Double = 0.0,
    val chargeDurationMinutes: Int = 0,
    val pricePerLiter: Double = 0.0,
    val totalCost: Double = 0.0,
    val odometerKm: Double = 0.0,
    val fullTank: Boolean = true,
    val notes: String? = null,
    val createdAtMillis: Long = System.currentTimeMillis()
) {
    val resolvedGrade: FuelGrade
        get() = FuelGrade.fromRaw(fuelGrade)

    val resolvedEnergyCategory: EnergyCategory
        get() = EnergyCategory.fromRaw(energyCategory)

    val quantityAdded: Double
        get() = if (resolvedEnergyCategory == EnergyCategory.EV_CHARGE) kwhAdded else liters
}

@Entity(tableName = "quick_destinations")
data class QuickDestination(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val label: String = "",
    val addressQuery: String = "",
    val category: String = DestinationCategory.CUSTOM.name,
    val pinned: Boolean = true,
    val createdAtMillis: Long = System.currentTimeMillis()
) {
    val resolvedCategory: DestinationCategory
        get() = DestinationCategory.fromRaw(category)
}

@Entity(tableName = "trip_records")
data class TripRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String = "",
    val distanceKm: Double = 0.0,
    val durationSeconds: Long = 0L,
    val avgSpeedKmh: Double = 0.0,
    val maxSpeedKmh: Double = 0.0,
    val estimatedFuelLiters: Double = 0.0,
    val estimatedEnergyKwh: Double = 0.0,
    val estimatedCost: Double = 0.0,
    val createdAtMillis: Long = System.currentTimeMillis()
)

enum class DriveModePreference(val label: String, val description: String) {
    ECO("Eco", "Lower RPM shift guidance & efficiency alerts"),
    COMFORT("Comfort", "Balanced daily cruise & smooth feedback"),
    SPORT("Sport", "High-RPM shift zone & responsive telemetry");

    companion object {
        fun fromRaw(raw: String?): DriveModePreference =
            entries.firstOrNull { it.name == raw } ?: COMFORT
    }
}

@Entity(tableName = "driver_profile")
data class DriverProfile(
    @PrimaryKey val id: Int = 1,
    val driverName: String = "Primary Driver",
    val preferredDriveMode: String = DriveModePreference.COMFORT.name,
    val preferredCruiseSpeedKmh: Int = 80,
    val preferredFuelGrade: String = FuelGrade.PETROL_92.name,
    val ecoCoachingEnabled: Boolean = true,
    val defaultRouteLabel: String = "Colombo Fort",
    val defaultRouteQuery: String = "Colombo Fort, Sri Lanka",
    val autoLoadDefaultRoute: Boolean = false,
    val totalDrivingHours: Double = 0.0,
    val updatedAtMillis: Long = System.currentTimeMillis()
) {
    val resolvedDriveMode: DriveModePreference
        get() = DriveModePreference.fromRaw(preferredDriveMode)

    val resolvedPreferredFuelGrade: FuelGrade
        get() = FuelGrade.fromRaw(preferredFuelGrade)
}

@Entity(tableName = "telemetry_cache")
data class TelemetryCacheEntity(
    @PrimaryKey val id: Int = 1,
    val speedKmh: Float = 0f,
    val rpm: Int = 800,
    val maxRpm: Int = 7000,
    val gearLabel: String = "P",
    val bearingDegrees: Float? = null,
    val altitudeMeters: Double? = null,
    val accuracyMeters: Float? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val remainingFuelLiters: Double = 36.5,
    val remainingBatteryKwh: Double = 46.8,
    val tankPercentage: Float = 0.73f,
    val batteryPercentage: Float = 0.78f,
    val tripActive: Boolean = false,
    val tripPaused: Boolean = false,
    val tripDistanceKm: Double = 0.0,
    val tripDurationSeconds: Long = 0L,
    val tripMaxSpeedKmh: Float = 0f,
    val tripAvgSpeedKmh: Float = 0f,
    val cachedAtMillis: Long = System.currentTimeMillis()
)

data class LiveTelemetry(
    val hasLocationPermission: Boolean = false,
    val isGpsActive: Boolean = false,
    val hasGpsFix: Boolean = false,
    val isCachedSnapshot: Boolean = false,
    val lastLiveSensorAtMillis: Long = 0L,
    val speedKmh: Float = 0f,
    val rpm: Int = 800,
    val maxRpm: Int = 7000,
    val gearLabel: String = "P",
    val bearingDegrees: Float? = null,
    val altitudeMeters: Double? = null,
    val accuracyMeters: Float? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val tripActive: Boolean = false,
    val tripPaused: Boolean = false,
    val tripDistanceKm: Double = 0.0,
    val tripDurationSeconds: Long = 0L,
    val tripMaxSpeedKmh: Float = 0f,
    val tripAvgSpeedKmh: Float = 0f,
    val tirePressureFrontLeftPsi: Float = 32.5f,
    val tirePressureFrontRightPsi: Float = 32.4f,
    val tirePressureRearLeftPsi: Float = 31.8f,
    val tirePressureRearRightPsi: Float = 32.0f,
    val tirePressureLastCheckedMillis: Long = 0L,
    val vehicleBatteryPercent: Int? = null,
    val lastVoiceCommandSummary: String? = null,
    val lastTelemetryAlertTitle: String? = null,
    val lastTelemetryAlertDetail: String? = null
)

data class EconomyPoint(
    val label: String,
    val litersPer100Km: Double,
    val totalCost: Double
)

data class FuelAnalytics(
    val powertrain: PowertrainType = PowertrainType.FUEL,
    val effectiveLPer100Km: Double,
    val effectiveKwhPer100Km: Double = 15.5,
    val remainingFuelLiters: Double,
    val remainingBatteryKwh: Double = 0.0,
    val tankPercentage: Float,
    val batteryPercentage: Float = 0f,
    val fuelEstimatedRangeKm: Double = 0.0,
    val evEstimatedRangeKm: Double = 0.0,
    val estimatedRangeKm: Double,
    val activeTripFuelBurnLiters: Double,
    val activeTripEnergyKwh: Double = 0.0,
    val activeTripFuelCost: Double,
    val monthlyFuelSpend: Double = 0.0,
    val monthlyChargingSpend: Double = 0.0,
    val monthlySpend: Double,
    val totalLitersLogged: Double,
    val totalKwhLogged: Double = 0.0,
    val averageCostPerKm: Double,
    val economySeries: List<EconomyPoint>,
    val segmentEfficiencyByLogId: Map<Long, Double>
)

data class WeatherInfo(
    val isLoaded: Boolean = false,
    val cityName: String = "Colombo",
    val regionLabel: String = "",
    val isUsingGps: Boolean = false,
    val isRefreshing: Boolean = false,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val locationAccuracyMeters: Int? = null,
    val conditionLabel: String = "Loading weather…",
    val weatherCode: Int = -1,
    val tempC: Int? = null,
    val feelsLikeC: Int? = null,
    val maxTempC: Int? = null,
    val minTempC: Int? = null,
    val humidityPercent: Int? = null,
    val windSpeedKmh: Int? = null,
    val windGustsKmh: Int? = null,
    val cloudCoverPercent: Int? = null,
    val pressureHpa: Int? = null,
    val precipitationMm: Double? = null,
    val precipitationProbPercent: Int? = null,
    val sunriseTime: String? = null,
    val sunsetTime: String? = null,
    val updatedAtMillis: Long? = null
)

data class ConnectivityStatus(
    val wifiConnected: Boolean = false,
    val cellularConnected: Boolean = false
)

// --- In-Car Map, Geocoding & Turn-by-Turn Route Models ---

data class GeoCoord(
    val lat: Double,
    val lon: Double
)

enum class TrafficLevel {
    FREE_FLOW,
    MODERATE,
    HEAVY
}

data class TrafficRoadSegment(
    val roadName: String,
    val points: List<GeoCoord>,
    val level: TrafficLevel,
    val roadClass: String
)

enum class TransitStopKind {
    BUS,
    RAIL
}

data class TransitStopPoint(
    val id: String,
    val name: String,
    val lat: Double,
    val lon: Double,
    val kind: TransitStopKind
)

data class TransitCorridor(
    val name: String,
    val points: List<GeoCoord>,
    val kind: TransitStopKind
)

data class BuildingFootprint(
    val points: List<GeoCoord>,
    val heightMeters: Float,
    val name: String? = null
)

data class MapDetailsBundle(
    val centerLat: Double,
    val centerLon: Double,
    val buildings: List<BuildingFootprint> = emptyList(),
    val transitStops: List<TransitStopPoint> = emptyList(),
    val transitCorridors: List<TransitCorridor> = emptyList(),
    val trafficSegments: List<TrafficRoadSegment> = emptyList()
)

data class MapLayerConfig(
    val showTraffic: Boolean = true,
    val showTransit: Boolean = true,
    val showRaisedBuildings: Boolean = true
)

data class MapSearchPlace(
    val id: String,
    val name: String,
    val address: String,
    val lat: Double,
    val lon: Double,
    val categoryLabel: String,
    val distanceKm: Double? = null
)

data class RouteManeuver(
    val instruction: String,
    val roadName: String,
    val distanceMeters: Double
)

data class ActiveRouteInfo(
    val destinationName: String,
    val destLat: Double,
    val destLon: Double,
    val distanceKm: Double,
    val durationMinutes: Int,
    val polyline: List<GeoCoord>,
    val steps: List<RouteManeuver>
)

// --- In-Car Media Session & Live Radio Models ---

data class RadioStation(
    val stationUuid: String,
    val name: String,
    val streamUrl: String,
    val faviconUrl: String?,
    val country: String,
    val tags: String,
    val bitrate: Int
)

data class MediaSessionInfo(
    val packageName: String,
    val appLabel: String,
    val isPlaying: Boolean
)

data class UnifiedMediaState(
    val hasNotificationAccess: Boolean = false,
    val activeSourcePackage: String? = null,
    val sourceAppLabel: String = "Ready",
    val title: String = "No active media",
    val artist: String = "Tap Spotify, YouTube Music, or In-Car Radio",
    val album: String = "",
    val albumArt: Bitmap? = null,
    val artworkUrl: String? = null,
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val isInAppRadio: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val activeSessions: List<MediaSessionInfo> = emptyList(),
    val activeRadioStation: RadioStation? = null,
    val playerError: String? = null
)

enum class CarAppCategory(val label: String) {
    NAVIGATION("Navigation"),
    MEDIA("Music & Audio"),
    COMMUNICATION("Phone & Web"),
    SYSTEM("Vehicle & System")
}

data class InstalledCarApp(
    val id: String,
    val packageName: String?,
    val label: String,
    val subtitle: String,
    val category: CarAppCategory,
    val isInstalled: Boolean
)

enum class VehicleBodyStyle(val label: String) {
    TALL_WAGON("Kei Wagon"),
    HATCHBACK("Hatchback"),
    SEDAN("Sedan"),
    CROSSOVER("Crossover SUV"),
    SUV_4X4("4x4 SUV"),
    PICKUP("Double Cab"),
    VAN("Commuter Van")
}

data class VehiclePreset(
    val brand: String,
    val model: String,
    val powertrain: PowertrainType,
    val bodyStyle: VehicleBodyStyle,
    val paintHex: Long,
    val tankCapacity: Double,
    val defaultFuel: Double,
    val batteryCap: Double,
    val defaultBattery: Double,
    val baselineL: Double,
    val baselineKwh: Double
) {
    val name: String get() = "$brand $model"
}

val SRI_LANKAN_VEHICLE_MARKET_PRESETS = listOf(
    // Toyota
    VehiclePreset("Toyota", "Aqua", PowertrainType.HYBRID, VehicleBodyStyle.HATCHBACK, 0xFF38BDF8, 36.0, 30.0, 0.9, 0.7, 3.8, 12.0),
    VehiclePreset("Toyota", "Vitz", PowertrainType.FUEL, VehicleBodyStyle.HATCHBACK, 0xFF94A3B8, 42.0, 34.0, 0.0, 0.0, 5.5, 15.0),
    VehiclePreset("Toyota", "Axio Hybrid", PowertrainType.HYBRID, VehicleBodyStyle.SEDAN, 0xFFCBD5E1, 43.0, 35.0, 1.0, 0.8, 4.0, 12.0),
    VehiclePreset("Toyota", "Prius", PowertrainType.HYBRID, VehicleBodyStyle.SEDAN, 0xFFE2E8F0, 43.0, 34.0, 1.3, 1.0, 4.1, 12.0),
    VehiclePreset("Toyota", "Premio", PowertrainType.FUEL, VehicleBodyStyle.SEDAN, 0xFFF8FAFC, 60.0, 48.0, 0.0, 0.0, 7.8, 15.0),
    VehiclePreset("Toyota", "Allion", PowertrainType.FUEL, VehicleBodyStyle.SEDAN, 0xFF475569, 60.0, 46.0, 0.0, 0.0, 7.6, 15.0),
    VehiclePreset("Toyota", "Yaris", PowertrainType.FUEL, VehicleBodyStyle.SEDAN, 0xFFCBD5E1, 42.0, 34.0, 0.0, 0.0, 5.8, 14.5),
    VehiclePreset("Toyota", "C-HR", PowertrainType.HYBRID, VehicleBodyStyle.CROSSOVER, 0xFFE11D48, 43.0, 34.0, 1.2, 0.9, 4.6, 13.5),
    VehiclePreset("Toyota", "Raize", PowertrainType.FUEL, VehicleBodyStyle.CROSSOVER, 0xFF0EA5E9, 36.0, 29.0, 0.0, 0.0, 5.4, 14.5),
    VehiclePreset("Toyota", "Land Cruiser", PowertrainType.FUEL, VehicleBodyStyle.SUV_4X4, 0xFFF1F5F9, 93.0, 75.0, 0.0, 0.0, 12.5, 18.0),
    VehiclePreset("Toyota", "Prado", PowertrainType.FUEL, VehicleBodyStyle.SUV_4X4, 0xFF334155, 87.0, 70.0, 0.0, 0.0, 11.4, 17.5),
    VehiclePreset("Toyota", "Hilux", PowertrainType.FUEL, VehicleBodyStyle.PICKUP, 0xFF64748B, 80.0, 64.0, 0.0, 0.0, 9.8, 17.0),
    VehiclePreset("Toyota", "KDH", PowertrainType.FUEL, VehicleBodyStyle.VAN, 0xFFE2E8F0, 70.0, 56.0, 0.0, 0.0, 10.2, 17.5),
    // Suzuki
    VehiclePreset("Suzuki", "WagonR", PowertrainType.HYBRID, VehicleBodyStyle.TALL_WAGON, 0xFFCBD5E1, 32.0, 26.0, 0.8, 0.6, 4.2, 12.0),
    VehiclePreset("Suzuki", "Alto", PowertrainType.FUEL, VehicleBodyStyle.HATCHBACK, 0xFFE2E8F0, 35.0, 28.0, 0.0, 0.0, 4.8, 14.0),
    VehiclePreset("Suzuki", "Spacia", PowertrainType.HYBRID, VehicleBodyStyle.TALL_WAGON, 0xFFBAE6FD, 27.0, 22.0, 0.8, 0.6, 4.0, 12.0),
    VehiclePreset("Suzuki", "Swift", PowertrainType.FUEL, VehicleBodyStyle.HATCHBACK, 0xFFDC2626, 37.0, 30.0, 0.0, 0.0, 5.6, 14.5),
    VehiclePreset("Suzuki", "Hustler", PowertrainType.HYBRID, VehicleBodyStyle.TALL_WAGON, 0xFFF97316, 27.0, 22.0, 0.8, 0.6, 4.2, 12.5),
    VehiclePreset("Suzuki", "Vitara", PowertrainType.FUEL, VehicleBodyStyle.CROSSOVER, 0xFF64748B, 47.0, 38.0, 0.0, 0.0, 6.7, 15.0),
    VehiclePreset("Suzuki", "Every", PowertrainType.FUEL, VehicleBodyStyle.VAN, 0xFFE2E8F0, 37.0, 30.0, 0.0, 0.0, 6.5, 15.0),
    // Honda
    VehiclePreset("Honda", "Vezel", PowertrainType.HYBRID, VehicleBodyStyle.CROSSOVER, 0xFFB91C1C, 40.0, 32.0, 1.2, 0.9, 5.0, 14.0),
    VehiclePreset("Honda", "Fit", PowertrainType.HYBRID, VehicleBodyStyle.HATCHBACK, 0xFFF8FAFC, 40.0, 32.0, 1.0, 0.8, 4.3, 13.0),
    VehiclePreset("Honda", "Civic", PowertrainType.FUEL, VehicleBodyStyle.SEDAN, 0xFF64748B, 47.0, 38.0, 0.0, 0.0, 6.8, 15.0),
    VehiclePreset("Honda", "Grace", PowertrainType.HYBRID, VehicleBodyStyle.SEDAN, 0xFF94A3B8, 40.0, 32.0, 1.0, 0.8, 4.2, 12.5),
    VehiclePreset("Honda", "CR-V", PowertrainType.HYBRID, VehicleBodyStyle.CROSSOVER, 0xFF475569, 57.0, 46.0, 1.4, 1.0, 6.2, 15.0),
    // Renault
    VehiclePreset("Renault", "Kwid", PowertrainType.FUEL, VehicleBodyStyle.HATCHBACK, 0xFFCBD5E1, 28.0, 22.0, 0.0, 0.0, 4.9, 13.5),
    VehiclePreset("Renault", "Duster", PowertrainType.FUEL, VehicleBodyStyle.CROSSOVER, 0xFF78716C, 50.0, 40.0, 0.0, 0.0, 7.4, 15.5),
    // Micro
    VehiclePreset("Micro", "Panda", PowertrainType.FUEL, VehicleBodyStyle.HATCHBACK, 0xFFEF4444, 35.0, 28.0, 0.0, 0.0, 6.2, 14.5),
    VehiclePreset("Micro", "Panda Cross", PowertrainType.FUEL, VehicleBodyStyle.CROSSOVER, 0xFFF97316, 35.0, 28.0, 0.0, 0.0, 6.5, 14.5),
    VehiclePreset("Micro", "Kyron", PowertrainType.FUEL, VehicleBodyStyle.SUV_4X4, 0xFF334155, 75.0, 60.0, 0.0, 0.0, 9.8, 17.0),
    VehiclePreset("Micro", "Rexton", PowertrainType.FUEL, VehicleBodyStyle.SUV_4X4, 0xFF475569, 78.0, 62.0, 0.0, 0.0, 10.4, 17.5),
    // Daihatsu
    VehiclePreset("Daihatsu", "Mira", PowertrainType.FUEL, VehicleBodyStyle.HATCHBACK, 0xFFE2E8F0, 30.0, 24.0, 0.0, 0.0, 4.1, 12.5),
    VehiclePreset("Daihatsu", "Tanto", PowertrainType.FUEL, VehicleBodyStyle.TALL_WAGON, 0xFFCBD5E1, 30.0, 24.0, 0.0, 0.0, 4.5, 13.0),
    VehiclePreset("Daihatsu", "Terios", PowertrainType.FUEL, VehicleBodyStyle.SUV_4X4, 0xFF64748B, 50.0, 40.0, 0.0, 0.0, 8.2, 16.0),
    // Nissan
    VehiclePreset("Nissan", "Leaf EV", PowertrainType.EV, VehicleBodyStyle.HATCHBACK, 0xFFF8FAFC, 0.0, 0.0, 40.0, 32.0, 7.5, 14.5),
    VehiclePreset("Nissan", "X-Trail", PowertrainType.HYBRID, VehicleBodyStyle.CROSSOVER, 0xFF475569, 60.0, 48.0, 1.5, 1.1, 6.5, 15.0),
    VehiclePreset("Nissan", "Dayz", PowertrainType.FUEL, VehicleBodyStyle.TALL_WAGON, 0xFF94A3B8, 30.0, 24.0, 0.0, 0.0, 4.4, 12.5),
    VehiclePreset("Nissan", "March", PowertrainType.FUEL, VehicleBodyStyle.HATCHBACK, 0xFF38BDF8, 41.0, 32.0, 0.0, 0.0, 5.6, 14.0),
    VehiclePreset("Nissan", "Caravan", PowertrainType.FUEL, VehicleBodyStyle.VAN, 0xFFF1F5F9, 65.0, 52.0, 0.0, 0.0, 10.0, 17.0),
    // Perodua
    VehiclePreset("Perodua", "Axia", PowertrainType.FUEL, VehicleBodyStyle.HATCHBACK, 0xFFF1F5F9, 36.0, 29.0, 0.0, 0.0, 4.9, 14.0),
    VehiclePreset("Perodua", "Bezza", PowertrainType.FUEL, VehicleBodyStyle.SEDAN, 0xFF64748B, 36.0, 29.0, 0.0, 0.0, 5.1, 14.0),
    // Mitsubishi
    VehiclePreset("Mitsubishi", "Montero", PowertrainType.FUEL, VehicleBodyStyle.SUV_4X4, 0xFF334155, 88.0, 70.0, 0.0, 0.0, 11.2, 18.0),
    VehiclePreset("Mitsubishi", "L200", PowertrainType.FUEL, VehicleBodyStyle.PICKUP, 0xFF94A3B8, 75.0, 60.0, 0.0, 0.0, 9.5, 17.0),
    VehiclePreset("Mitsubishi", "Outlander", PowertrainType.HYBRID, VehicleBodyStyle.CROSSOVER, 0xFFCBD5E1, 45.0, 36.0, 13.8, 10.5, 5.2, 15.5),
    // Hyundai
    VehiclePreset("Hyundai", "Tucson", PowertrainType.FUEL, VehicleBodyStyle.CROSSOVER, 0xFF475569, 54.0, 44.0, 0.0, 0.0, 8.4, 16.0),
    VehiclePreset("Hyundai", "Grand i10", PowertrainType.FUEL, VehicleBodyStyle.HATCHBACK, 0xFFDC2626, 43.0, 34.0, 0.0, 0.0, 5.7, 14.5),
    VehiclePreset("Hyundai", "Kona EV", PowertrainType.EV, VehicleBodyStyle.CROSSOVER, 0xFF0EA5E9, 0.0, 0.0, 64.0, 52.0, 7.5, 14.8),
    // Kia
    VehiclePreset("Kia", "Sorento", PowertrainType.FUEL, VehicleBodyStyle.SUV_4X4, 0xFF1D4ED8, 67.0, 54.0, 0.0, 0.0, 9.0, 16.5),
    VehiclePreset("Kia", "Sportage", PowertrainType.FUEL, VehicleBodyStyle.CROSSOVER, 0xFF64748B, 54.0, 44.0, 0.0, 0.0, 8.2, 16.0),
    VehiclePreset("Kia", "Picanto", PowertrainType.FUEL, VehicleBodyStyle.HATCHBACK, 0xFFF8FAFC, 35.0, 28.0, 0.0, 0.0, 5.2, 14.0),
    // Mazda
    VehiclePreset("Mazda", "Axela", PowertrainType.FUEL, VehicleBodyStyle.SEDAN, 0xFFB91C1C, 51.0, 40.0, 0.0, 0.0, 6.8, 15.0),
    VehiclePreset("Mazda", "Demio", PowertrainType.FUEL, VehicleBodyStyle.HATCHBACK, 0xFFDC2626, 44.0, 35.0, 0.0, 0.0, 5.5, 14.5),
    VehiclePreset("Mazda", "CX-5", PowertrainType.FUEL, VehicleBodyStyle.CROSSOVER, 0xFF991B1B, 56.0, 45.0, 0.0, 0.0, 7.9, 15.5),
    // BYD
    VehiclePreset("BYD", "Atto 1 EV", PowertrainType.EV, VehicleBodyStyle.CROSSOVER, 0xFF0284C7, 0.0, 0.0, 38.0, 30.0, 7.5, 14.0),
    VehiclePreset("BYD", "Atto 2 EV", PowertrainType.EV, VehicleBodyStyle.CROSSOVER, 0xFF0284C7, 0.0, 0.0, 45.0, 36.0, 7.5, 14.5),
    VehiclePreset("BYD", "Atto 3 EV", PowertrainType.EV, VehicleBodyStyle.CROSSOVER, 0xFF0284C7, 0.0, 0.0, 60.5, 48.0, 7.5, 15.5),
    VehiclePreset("BYD", "Dolphin EV", PowertrainType.EV, VehicleBodyStyle.HATCHBACK, 0xFF94A3B8, 0.0, 0.0, 44.9, 36.0, 7.5, 13.8),
    VehiclePreset("BYD", "Seal EV", PowertrainType.EV, VehicleBodyStyle.SEDAN, 0xFF334155, 0.0, 0.0, 82.5, 68.0, 7.5, 15.0),
    VehiclePreset("BYD", "Seal", PowertrainType.EV, VehicleBodyStyle.SEDAN, 0xFF334155, 0.0, 0.0, 82.5, 68.0, 7.5, 15.0),
    // MG
    VehiclePreset("MG", "ZS EV", PowertrainType.EV, VehicleBodyStyle.CROSSOVER, 0xFF0EA5E9, 0.0, 0.0, 50.3, 40.0, 7.5, 16.2),
    VehiclePreset("MG", "HS", PowertrainType.FUEL, VehicleBodyStyle.CROSSOVER, 0xFFDC2626, 55.0, 44.0, 0.0, 0.0, 8.1, 15.8)
)

val SRI_LANKAN_VEHICLE_BRANDS: List<String> by lazy {
    SRI_LANKAN_VEHICLE_MARKET_PRESETS.map { it.brand }.distinct()
}

fun modelsForBrand(brand: String): List<VehiclePreset> =
    SRI_LANKAN_VEHICLE_MARKET_PRESETS.filter { it.brand.equals(brand.trim(), ignoreCase = true) }

fun resolveVehiclePreset(vehicleName: String): VehiclePreset? {
    val trimmed = vehicleName.trim()
    if (trimmed.isEmpty()) return null
    val sortedBySpecificity = SRI_LANKAN_VEHICLE_MARKET_PRESETS.sortedByDescending { it.name.length }
    return sortedBySpecificity.firstOrNull {
        it.name.equals(trimmed, ignoreCase = true)
    } ?: sortedBySpecificity.firstOrNull {
        trimmed.contains(it.name, ignoreCase = true)
    } ?: sortedBySpecificity.firstOrNull {
        it.model.length >= 2 && trimmed.contains(it.model, ignoreCase = true)
    }
}

fun resolveVehicleBodyStyle(vehicleName: String): VehicleBodyStyle {
    resolveVehiclePreset(vehicleName)?.let { return it.bodyStyle }
    val lower = vehicleName.lowercase()
    return when {
        "wagon" in lower || "spacia" in lower || "hustler" in lower || "tanto" in lower || "dayz" in lower -> VehicleBodyStyle.TALL_WAGON
        "hilux" in lower || "l200" in lower || "ranger" in lower || "navara" in lower || "cab" in lower -> VehicleBodyStyle.PICKUP
        "kdh" in lower || "caravan" in lower || "hiace" in lower || "van" in lower || "noah" in lower || "every" in lower -> VehicleBodyStyle.VAN
        "cruiser" in lower || "prado" in lower || "montero" in lower || "pajero" in lower || "fortuner" in lower || "sorento" in lower || "kyron" in lower || "rexton" in lower || "terios" in lower -> VehicleBodyStyle.SUV_4X4
        "premio" in lower || "allion" in lower || "axio" in lower || "civic" in lower || "grace" in lower || "prius" in lower || "yaris" in lower || "bezza" in lower || "axela" in lower || "seal" in lower || "camry" in lower || "corolla" in lower || "sedan" in lower -> VehicleBodyStyle.SEDAN
        "aqua" in lower || "vitz" in lower || "alto" in lower || "swift" in lower || "fit" in lower || "leaf" in lower || "dolphin" in lower || "axia" in lower || "mira" in lower || "kwid" in lower || "march" in lower || "i10" in lower || "picanto" in lower || "demio" in lower || ("panda" in lower && "cross" !in lower) -> VehicleBodyStyle.HATCHBACK
        else -> VehicleBodyStyle.CROSSOVER
    }
}

// --- Customizable Dashboard Layout Order ---

enum class DashboardCardType(val id: String, val label: String) {
    TELEMETRY("telemetry", "Telemetry"),
    WEATHER("weather", "Weather"),
    FUEL("fuel", "Fuel")
}

const val DEFAULT_DASHBOARD_CARD_ORDER = "TELEMETRY,WEATHER,FUEL"

data class CabinClimateState(
    val acPower: Boolean = true,
    val autoMode: Boolean = true,
    val syncZones: Boolean = true,
    val maxAcMode: Boolean = false,
    val targetTemperatureCelsius: Float = 21.5f,
    val passengerTemperatureCelsius: Float = 21.5f,
    val driverSeatHeatingLevel: Int = 2, // 0 = Off, 1 = Low, 2 = Medium, 3 = High
    val passengerSeatHeatingLevel: Int = 1, // 0 = Off, 1 = Low, 2 = Medium, 3 = High
    val driverSeatCoolingLevel: Int = 0, // 0 = Off, 1 = Low, 2 = Medium, 3 = High
    val passengerSeatCoolingLevel: Int = 0, // 0 = Off, 1 = Low, 2 = Medium, 3 = High
    val fanSpeedLevel: Int = 3, // 1..5
    val airRecirculation: Boolean = true,
    val windshieldDefrost: Boolean = false,
    val rearDefrost: Boolean = false,
    val heatedSteeringWheel: Boolean = false,
    val airflowDirection: String = "FACE_FEET" // FACE, FACE_FEET, FEET, DEFROST
)

fun parseDashboardCardOrder(raw: String?): List<DashboardCardType> {
    val parsed = raw.orEmpty()
        .split(",")
        .mapNotNull { token ->
            val clean = token.trim()
            DashboardCardType.entries.firstOrNull {
                it.name.equals(clean, ignoreCase = true) || it.id.equals(clean, ignoreCase = true)
            }
        }
        .distinct()
    val remaining = DashboardCardType.entries.filterNot { it in parsed }
    return (parsed + remaining).take(DashboardCardType.entries.size)
}

fun serializeDashboardCardOrder(order: List<DashboardCardType>): String =
    parseDashboardCardOrder(order.joinToString(",") { it.name }).joinToString(",") { it.name }

// --- In-App Streaming & Web Portal Models (100% Inside ORYNTIQ ONE) ---

enum class InAppPortalService(
    val id: String,
    val label: String,
    val homeUrl: String,
    val searchUrlTemplate: String
) {
    SPOTIFY("spotify", "Spotify", "https://open.spotify.com", "https://open.spotify.com/search/%s"),
    YOUTUBE_MUSIC("ytmusic", "YouTube Music", "https://music.youtube.com", "https://music.youtube.com/search?q=%s"),
    YOUTUBE("youtube", "YouTube", "https://m.youtube.com", "https://m.youtube.com/results?search_query=%s"),
    APPLE_MUSIC("applemusic", "Apple Music", "https://music.apple.com", "https://music.apple.com/search?term=%s"),
    SOUNDCLOUD("soundcloud", "SoundCloud", "https://soundcloud.com", "https://soundcloud.com/search?q=%s"),
    TUNEIN("tunein", "TuneIn Radio", "https://tunein.com", "https://tunein.com/search/?query=%s"),
    AMAZON_MUSIC("amazonmusic", "Amazon Music", "https://music.amazon.com", "https://music.amazon.com/search/%s"),
    BROWSER("browser", "In-Dash Browser", "https://www.google.com", "https://www.google.com/search?q=%s");

    fun buildUrl(query: String): String {
        val trimmed = query.trim()
        return if (trimmed.isEmpty()) homeUrl
        else searchUrlTemplate.format(android.net.Uri.encode(trimmed))
    }
}

data class InAppPortalRequest(
    val service: InAppPortalService,
    val url: String = service.homeUrl,
    val query: String = "",
    val requestId: Long = System.currentTimeMillis()
)

// --- Voice Command System State ---

enum class VoiceListeningState {
    IDLE,
    LISTENING,
    PROCESSING,
    RESPONDING,
    ERROR
}

data class VoiceCommandUiState(
    val isOpen: Boolean = false,
    val state: VoiceListeningState = VoiceListeningState.IDLE,
    val partialTranscript: String = "",
    val finalTranscript: String = "",
    val responseText: String = "",
    val rmsDb: Float = 0f,
    val errorMessage: String? = null
)

// --- In-App Phone Dialer Models (No external app handoff) ---

data class InAppPhoneContact(
    val id: String,
    val name: String,
    val number: String,
    val role: String = "Speed Dial"
)

data class InAppCallRecord(
    val id: Long,
    val displayName: String,
    val number: String,
    val timestampMillis: Long,
    val durationSeconds: Int,
    val outgoing: Boolean = true
)

data class ActiveInAppCallState(
    val isInCall: Boolean = false,
    val displayName: String = "",
    val number: String = "",
    val statusLabel: String = "Calling via Car Audio…",
    val durationSeconds: Int = 0,
    val isMuted: Boolean = false,
    val isSpeakerOn: Boolean = true
)

