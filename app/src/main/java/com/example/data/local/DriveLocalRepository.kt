package com.example.data.local

import androidx.room.withTransaction
import com.example.data.model.CockpitLook
import com.example.data.model.CockpitStyle
import com.example.data.model.CockpitWallpaper
import com.example.data.model.DEFAULT_DASHBOARD_CARD_ORDER
import com.example.data.model.DashboardCardType
import com.example.data.model.DestinationCategory
import com.example.data.model.DisplayThemeMode
import com.example.data.model.DriveModePreference
import com.example.data.model.DriverProfile
import com.example.data.model.EnergyCategory
import com.example.data.model.FuelGrade
import com.example.data.model.FuelLog
import com.example.data.model.GaugeStyle
import com.example.data.model.PowertrainType
import com.example.data.model.QuickDestination
import com.example.data.model.TelemetryCacheEntity
import com.example.data.model.TripRecord
import com.example.data.model.UnitSystem
import com.example.data.model.VehicleProfile
import com.example.data.model.serializeDashboardCardOrder
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class DriveLocalRepository(
    private val database: DriveDatabase
) {
    private val dao = database.driveDao()

    fun observeVehicleProfile(): Flow<VehicleProfile> =
        dao.observeVehicleProfile().map { it ?: VehicleProfile() }

    fun observeDriverProfile(): Flow<DriverProfile> =
        dao.observeDriverProfile().map { it ?: DriverProfile() }

    fun observeTelemetryCache(): Flow<TelemetryCacheEntity?> = dao.observeTelemetryCache()

    suspend fun getTelemetryCacheOnce(): TelemetryCacheEntity? = dao.getTelemetryCacheOnce()

    suspend fun saveTelemetryCache(cache: TelemetryCacheEntity) {
        dao.upsertTelemetryCache(cache)
    }

    fun observeFuelLogs(): Flow<List<FuelLog>> = dao.observeFuelLogs()

    fun observeDestinations(): Flow<List<QuickDestination>> = dao.observeDestinations()

    fun observeTrips(): Flow<List<TripRecord>> = dao.observeTrips()

    suspend fun ensureInitialized() {
        database.withTransaction {
            val existing = dao.getVehicleProfileOnce()
            if (existing == null) {
                dao.upsertVehicleProfile(
                    VehicleProfile(
                        vehicleName = "Renault Kwid",
                        tankCapacityLiters = 28.0,
                        currentFuelLiters = 22.0,
                        baselineLPer100Km = 4.9
                    )
                )
            } else if (existing.vehicleName == "Daily Crossover") {
                dao.upsertVehicleProfile(existing.copy(vehicleName = "Renault Kwid"))
            }
            val existingDriver = dao.getDriverProfileOnce()
            if (existingDriver == null) {
                val tripHours = dao.getTotalTripDurationSeconds().coerceAtLeast(0L) / 3600.0
                dao.upsertDriverProfile(DriverProfile(totalDrivingHours = tripHours))
            }
            if (dao.getDestinationsCount() == 0) {
                dao.insertDestination(
                    QuickDestination(
                        label = "Fuel Nearby",
                        addressQuery = "fuel station Colombo",
                        category = DestinationCategory.FUEL.name,
                        pinned = true
                    )
                )
                dao.insertDestination(
                    QuickDestination(
                        label = "EV Fast Charge",
                        addressQuery = "ev charging station Colombo",
                        category = DestinationCategory.EV_CHARGE.name,
                        pinned = true
                    )
                )
                dao.insertDestination(
                    QuickDestination(
                        label = "Colombo Fort",
                        addressQuery = "Colombo Fort, Sri Lanka",
                        category = DestinationCategory.CUSTOM.name,
                        pinned = true
                    )
                )
            }
        }
    }

    suspend fun updateDriverProfile(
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
        dao.upsertDriverProfile(
            DriverProfile(
                id = 1,
                driverName = driverName.trim().ifEmpty { "Primary Driver" }.take(48),
                preferredDriveMode = preferredDriveMode.name,
                preferredCruiseSpeedKmh = preferredCruiseSpeedKmh.coerceIn(30, 160),
                preferredFuelGrade = preferredFuelGrade.name,
                ecoCoachingEnabled = ecoCoachingEnabled,
                defaultRouteLabel = defaultRouteLabel.trim().ifEmpty { "Home / Default" }.take(48),
                defaultRouteQuery = defaultRouteQuery.trim().ifEmpty { "Colombo Fort, Sri Lanka" }.take(160),
                autoLoadDefaultRoute = autoLoadDefaultRoute,
                totalDrivingHours = totalDrivingHours.coerceIn(0.0, 200000.0),
                updatedAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun setDarkMode(darkMode: Boolean) {
        val current = dao.getVehicleProfileOnce() ?: VehicleProfile()
        dao.upsertVehicleProfile(
            current.copy(
                darkMode = darkMode,
                updatedAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun setDisplayThemeMode(mode: DisplayThemeMode, darkModeOverride: Boolean? = null) {
        val current = dao.getVehicleProfileOnce() ?: VehicleProfile()
        dao.upsertVehicleProfile(
            current.copy(
                displayThemeMode = mode.name,
                darkMode = darkModeOverride ?: current.darkMode,
                updatedAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun setCockpitLook(look: CockpitLook) {
        val current = dao.getVehicleProfileOnce() ?: VehicleProfile()
        dao.upsertVehicleProfile(
            current.copy(
                cockpitLook = look.name,
                updatedAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun setCockpitStyle(style: CockpitStyle) {
        val current = dao.getVehicleProfileOnce() ?: VehicleProfile()
        dao.upsertVehicleProfile(
            current.copy(
                cockpitStyle = style.name,
                updatedAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun setWallpaper(wallpaper: CockpitWallpaper) {
        val current = dao.getVehicleProfileOnce() ?: VehicleProfile()
        dao.upsertVehicleProfile(
            current.copy(
                wallpaperId = wallpaper.name,
                updatedAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun setGaugeStyle(gaugeStyle: GaugeStyle) {
        val current = dao.getVehicleProfileOnce() ?: VehicleProfile()
        dao.upsertVehicleProfile(
            current.copy(
                gaugeStyle = gaugeStyle.name,
                updatedAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun updateSpeedLimitAlert(enabled: Boolean, thresholdKmh: Int) {
        val current = dao.getVehicleProfileOnce() ?: VehicleProfile()
        dao.upsertVehicleProfile(
            current.copy(
                speedLimitAlertEnabled = enabled,
                speedLimitThresholdKmh = thresholdKmh.coerceIn(30, 180),
                updatedAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun updateVehicleProfile(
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
        val existing = dao.getVehicleProfileOnce()
        val safeCap = tankCapacityLiters.coerceIn(10.0, 200.0)
        val safeFuel = currentFuelLiters.coerceIn(0.0, safeCap)
        val safeBatCap = batteryCapacityKwh.coerceIn(5.0, 250.0)
        val safeBat = currentBatteryKwh.coerceIn(0.0, safeBatCap)
        dao.upsertVehicleProfile(
            VehicleProfile(
                id = 1,
                vehicleName = vehicleName.trim().ifEmpty { "Renault Kwid" }.take(60),
                powertrainType = powertrainType.name,
                tankCapacityLiters = safeCap,
                currentFuelLiters = safeFuel,
                batteryCapacityKwh = safeBatCap,
                currentBatteryKwh = safeBat,
                odometerKm = odometerKm.coerceIn(0.0, 2000000.0),
                baselineLPer100Km = baselineLPer100Km.coerceIn(1.0, 40.0),
                baselineKwhPer100Km = baselineKwhPer100Km.coerceIn(4.0, 60.0),
                defaultFuelPricePerLiter = defaultFuelPricePerLiter.coerceIn(0.0, 50000.0),
                defaultElectricityPricePerKwh = defaultElectricityPricePerKwh.coerceIn(0.0, 10000.0),
                currencySymbol = currencySymbol.trim().ifEmpty { "Rs." }.let {
                    if (it == "Rs." || it == "LKR") "$it " else it
                }.take(8),
                countryCode = countryCode.trim().ifEmpty { "LK" }.take(4),
                timezoneId = timezoneId.trim().ifEmpty { "Asia/Colombo" }.take(40),
                unitSystem = unitSystem.name,
                cockpitLook = cockpitLook.name,
                cockpitStyle = cockpitStyle?.name ?: existing?.cockpitStyle ?: CockpitStyle.CLASSIC.name,
                wallpaperId = wallpaper.name,
                gaugeStyle = gaugeStyle.name,
                displayThemeMode = displayThemeMode.name,
                darkMode = darkMode,
                keepScreenAwake = keepScreenAwake,
                headlightMode = headlightMode.trim().ifEmpty { "AUTO" },
                speedLimitAlertEnabled = existing?.speedLimitAlertEnabled ?: true,
                speedLimitThresholdKmh = existing?.speedLimitThresholdKmh ?: 80,
                vehicleColorHex = existing?.vehicleColorHex ?: 0L,
                dashboardCardOrder = existing?.dashboardCardOrder ?: DEFAULT_DASHBOARD_CARD_ORDER,
                updatedAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun updateDashboardCardOrder(order: List<DashboardCardType>) {
        database.withTransaction {
            val current = dao.getVehicleProfileOnce() ?: VehicleProfile()
            dao.upsertVehicleProfile(
                current.copy(
                    dashboardCardOrder = serializeDashboardCardOrder(order),
                    updatedAtMillis = System.currentTimeMillis()
                )
            )
        }
    }

    suspend fun updateVehicleColor(colorHex: Long) {
        database.withTransaction {
            val current = dao.getVehicleProfileOnce() ?: VehicleProfile()
            dao.upsertVehicleProfile(
                current.copy(
                    vehicleColorHex = colorHex,
                    updatedAtMillis = System.currentTimeMillis()
                )
            )
        }
    }

    suspend fun quickAdjustFuel(deltaLiters: Double) {
        database.withTransaction {
            val current = dao.getVehicleProfileOnce() ?: VehicleProfile()
            val updatedFuel = (current.currentFuelLiters + deltaLiters)
                .coerceIn(0.0, current.tankCapacityLiters)
            dao.upsertVehicleProfile(
                current.copy(
                    currentFuelLiters = updatedFuel,
                    updatedAtMillis = System.currentTimeMillis()
                )
            )
        }
    }

    suspend fun quickAdjustBattery(deltaKwh: Double) {
        database.withTransaction {
            val current = dao.getVehicleProfileOnce() ?: VehicleProfile()
            val updatedBat = (current.currentBatteryKwh + deltaKwh)
                .coerceIn(0.0, current.batteryCapacityKwh)
            dao.upsertVehicleProfile(
                current.copy(
                    currentBatteryKwh = updatedBat,
                    updatedAtMillis = System.currentTimeMillis()
                )
            )
        }
    }

    suspend fun addEnergyLogAndSync(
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
        database.withTransaction {
            val current = dao.getVehicleProfileOnce() ?: VehicleProfile()
            val safeQty = quantityAmount.coerceIn(0.1, 500.0)
            val safePrice = pricePerUnit.coerceIn(0.0, 50000.0)
            val safeTotal = totalCost.coerceIn(0.0, 5000000.0)
            val safeOdo = odometerKm.coerceIn(0.0, 2000000.0)

            val isEv = energyCategory == EnergyCategory.EV_CHARGE
            dao.insertFuelLog(
                FuelLog(
                    stationName = stationName.trim().take(80),
                    energyCategory = energyCategory.name,
                    fuelGrade = fuelGrade.name,
                    liters = if (isEv) 0.0 else safeQty,
                    kwhAdded = if (isEv) safeQty else 0.0,
                    chargeDurationMinutes = if (isEv) chargeDurationMinutes.coerceIn(0, 1440) else 0,
                    pricePerLiter = safePrice,
                    totalCost = safeTotal,
                    odometerKm = safeOdo,
                    fullTank = fullTankOrCharged,
                    notes = notes?.trim()?.take(200)?.takeIf { it.isNotEmpty() },
                    createdAtMillis = System.currentTimeMillis()
                )
            )

            val newFuel = if (!isEv) {
                if (fullTankOrCharged) current.tankCapacityLiters
                else (current.currentFuelLiters + safeQty).coerceIn(0.0, current.tankCapacityLiters)
            } else current.currentFuelLiters

            val newBattery = if (isEv) {
                if (fullTankOrCharged) current.batteryCapacityKwh
                else (current.currentBatteryKwh + safeQty).coerceIn(0.0, current.batteryCapacityKwh)
            } else current.currentBatteryKwh

            dao.upsertVehicleProfile(
                current.copy(
                    currentFuelLiters = newFuel,
                    currentBatteryKwh = newBattery,
                    odometerKm = maxOf(current.odometerKm, safeOdo),
                    defaultFuelPricePerLiter = if (!isEv && safePrice > 0.0) safePrice else current.defaultFuelPricePerLiter,
                    defaultElectricityPricePerKwh = if (isEv && safePrice > 0.0) safePrice else current.defaultElectricityPricePerKwh,
                    updatedAtMillis = System.currentTimeMillis()
                )
            )
        }
    }

    suspend fun deleteFuelLog(id: Long) {
        dao.deleteFuelLog(id)
    }

    suspend fun addDestination(
        label: String,
        addressQuery: String,
        category: DestinationCategory,
        pinned: Boolean
    ) {
        val cleanLabel = label.trim().take(40)
        val cleanQuery = addressQuery.trim().take(160)
        if (cleanLabel.isEmpty() || cleanQuery.isEmpty()) return
        dao.insertDestination(
            QuickDestination(
                label = cleanLabel,
                addressQuery = cleanQuery,
                category = category.name,
                pinned = pinned
            )
        )
    }

    suspend fun toggleDestinationPinned(id: Long, pinned: Boolean) {
        dao.updateDestinationPinned(id, pinned)
    }

    suspend fun deleteDestination(id: Long) {
        dao.deleteDestination(id)
    }

    suspend fun saveTripAndDeductEnergy(
        title: String,
        distanceKm: Double,
        durationSeconds: Long,
        avgSpeedKmh: Double,
        maxSpeedKmh: Double,
        estimatedFuelLiters: Double,
        estimatedEnergyKwh: Double,
        estimatedCost: Double
    ): Long {
        var insertedId = 0L
        database.withTransaction {
            val current = dao.getVehicleProfileOnce() ?: VehicleProfile()
            val safeDist = distanceKm.coerceIn(0.0, 50000.0)
            val safeFuel = estimatedFuelLiters.coerceIn(0.0, 500.0)
            val safeKwh = estimatedEnergyKwh.coerceIn(0.0, 500.0)

            insertedId = dao.insertTrip(
                TripRecord(
                    title = title.trim().ifEmpty { "Drive Session" }.take(60),
                    distanceKm = safeDist,
                    durationSeconds = durationSeconds.coerceIn(0L, 864000L),
                    avgSpeedKmh = avgSpeedKmh.coerceIn(0.0, 400.0),
                    maxSpeedKmh = maxSpeedKmh.coerceIn(0.0, 400.0),
                    estimatedFuelLiters = safeFuel,
                    estimatedEnergyKwh = safeKwh,
                    estimatedCost = estimatedCost.coerceIn(0.0, 10000000.0)
                )
            )

            dao.upsertVehicleProfile(
                current.copy(
                    currentFuelLiters = (current.currentFuelLiters - safeFuel)
                        .coerceIn(0.0, current.tankCapacityLiters),
                    currentBatteryKwh = (current.currentBatteryKwh - safeKwh)
                        .coerceIn(0.0, current.batteryCapacityKwh),
                    odometerKm = (current.odometerKm + safeDist).coerceIn(0.0, 2000000.0),
                    updatedAtMillis = System.currentTimeMillis()
                )
            )

            val driver = dao.getDriverProfileOnce() ?: DriverProfile()
            val addedHours = durationSeconds.coerceIn(0L, 864000L) / 3600.0
            dao.upsertDriverProfile(
                driver.copy(
                    totalDrivingHours = (driver.totalDrivingHours + addedHours).coerceIn(0.0, 200000.0),
                    updatedAtMillis = System.currentTimeMillis()
                )
            )
        }
        return insertedId
    }

    suspend fun deleteTrip(id: Long) {
        dao.deleteTrip(id)
    }
}
