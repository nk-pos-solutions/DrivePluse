package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.model.DriverProfile
import com.example.data.model.FuelLog
import com.example.data.model.QuickDestination
import com.example.data.model.TelemetryCacheEntity
import com.example.data.model.TripRecord
import com.example.data.model.VehicleProfile
import kotlinx.coroutines.flow.Flow

@Dao
interface DriveDao {

    @Query("SELECT * FROM vehicle_profile WHERE id = 1 LIMIT 1")
    fun observeVehicleProfile(): Flow<VehicleProfile?>

    @Query("SELECT * FROM vehicle_profile WHERE id = 1 LIMIT 1")
    suspend fun getVehicleProfileOnce(): VehicleProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertVehicleProfile(profile: VehicleProfile)

    @Query("SELECT * FROM driver_profile WHERE id = 1 LIMIT 1")
    fun observeDriverProfile(): Flow<DriverProfile?>

    @Query("SELECT * FROM driver_profile WHERE id = 1 LIMIT 1")
    suspend fun getDriverProfileOnce(): DriverProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDriverProfile(profile: DriverProfile)

    @Query("SELECT * FROM telemetry_cache WHERE id = 1 LIMIT 1")
    fun observeTelemetryCache(): Flow<TelemetryCacheEntity?>

    @Query("SELECT * FROM telemetry_cache WHERE id = 1 LIMIT 1")
    suspend fun getTelemetryCacheOnce(): TelemetryCacheEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTelemetryCache(cache: TelemetryCacheEntity)

    @Query("SELECT * FROM fuel_logs ORDER BY createdAtMillis DESC")
    fun observeFuelLogs(): Flow<List<FuelLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFuelLog(log: FuelLog): Long

    @Query("DELETE FROM fuel_logs WHERE id = :id")
    suspend fun deleteFuelLog(id: Long)

    @Query("SELECT * FROM quick_destinations ORDER BY createdAtMillis ASC")
    fun observeDestinations(): Flow<List<QuickDestination>>

    @Query("SELECT COUNT(*) FROM quick_destinations")
    suspend fun getDestinationsCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDestination(destination: QuickDestination): Long

    @Query("UPDATE quick_destinations SET pinned = :pinned WHERE id = :id")
    suspend fun updateDestinationPinned(id: Long, pinned: Boolean)

    @Query("DELETE FROM quick_destinations WHERE id = :id")
    suspend fun deleteDestination(id: Long)

    @Query("SELECT * FROM trip_records ORDER BY createdAtMillis DESC LIMIT 40")
    fun observeTrips(): Flow<List<TripRecord>>

    @Query("SELECT COALESCE(SUM(durationSeconds), 0) FROM trip_records")
    suspend fun getTotalTripDurationSeconds(): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTrip(trip: TripRecord): Long

    @Query("DELETE FROM trip_records WHERE id = :id")
    suspend fun deleteTrip(id: Long)
}
