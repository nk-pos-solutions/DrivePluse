package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.model.DriverProfile
import com.example.data.model.FuelLog
import com.example.data.model.QuickDestination
import com.example.data.model.TelemetryCacheEntity
import com.example.data.model.TripRecord
import com.example.data.model.VehicleProfile

@Database(
    entities = [
        VehicleProfile::class,
        DriverProfile::class,
        TelemetryCacheEntity::class,
        FuelLog::class,
        QuickDestination::class,
        TripRecord::class
    ],
    version = 12,
    exportSchema = false
)
abstract class DriveDatabase : RoomDatabase() {
    abstract fun driveDao(): DriveDao

    companion object {
        @Volatile
        private var INSTANCE: DriveDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE vehicle_profile ADD COLUMN powertrainType TEXT NOT NULL DEFAULT 'FUEL'")
                db.execSQL("ALTER TABLE vehicle_profile ADD COLUMN batteryCapacityKwh REAL NOT NULL DEFAULT 60.0")
                db.execSQL("ALTER TABLE vehicle_profile ADD COLUMN currentBatteryKwh REAL NOT NULL DEFAULT 46.8")
                db.execSQL("ALTER TABLE vehicle_profile ADD COLUMN baselineKwhPer100Km REAL NOT NULL DEFAULT 15.5")
                db.execSQL("ALTER TABLE vehicle_profile ADD COLUMN defaultElectricityPricePerKwh REAL NOT NULL DEFAULT 90.0")
                db.execSQL("ALTER TABLE vehicle_profile ADD COLUMN countryCode TEXT NOT NULL DEFAULT 'LK'")
                db.execSQL("ALTER TABLE vehicle_profile ADD COLUMN timezoneId TEXT NOT NULL DEFAULT 'Asia/Colombo'")

                db.execSQL("ALTER TABLE fuel_logs ADD COLUMN energyCategory TEXT NOT NULL DEFAULT 'FUEL'")
                db.execSQL("ALTER TABLE fuel_logs ADD COLUMN kwhAdded REAL NOT NULL DEFAULT 0.0")
                db.execSQL("ALTER TABLE fuel_logs ADD COLUMN chargeDurationMinutes INTEGER NOT NULL DEFAULT 0")

                db.execSQL("ALTER TABLE trip_records ADD COLUMN estimatedEnergyKwh REAL NOT NULL DEFAULT 0.0")
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE vehicle_profile ADD COLUMN wallpaperId TEXT NOT NULL DEFAULT 'AUTO_SRI_LANKA'")
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE vehicle_profile ADD COLUMN displayThemeMode TEXT NOT NULL DEFAULT 'AUTO'")
            }
        }

        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE vehicle_profile ADD COLUMN gaugeStyle TEXT NOT NULL DEFAULT 'CLASSIC_CLUSTER'")
            }
        }

        private val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `driver_profile` (
                        `id` INTEGER NOT NULL,
                        `driverName` TEXT NOT NULL,
                        `preferredDriveMode` TEXT NOT NULL,
                        `preferredCruiseSpeedKmh` INTEGER NOT NULL,
                        `preferredFuelGrade` TEXT NOT NULL,
                        `ecoCoachingEnabled` INTEGER NOT NULL,
                        `defaultRouteLabel` TEXT NOT NULL,
                        `defaultRouteQuery` TEXT NOT NULL,
                        `autoLoadDefaultRoute` INTEGER NOT NULL,
                        `totalDrivingHours` REAL NOT NULL,
                        `updatedAtMillis` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
            }
        }

        private val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `telemetry_cache` (
                        `id` INTEGER NOT NULL,
                        `speedKmh` REAL NOT NULL,
                        `rpm` INTEGER NOT NULL,
                        `maxRpm` INTEGER NOT NULL,
                        `gearLabel` TEXT NOT NULL,
                        `bearingDegrees` REAL,
                        `altitudeMeters` REAL,
                        `accuracyMeters` REAL,
                        `latitude` REAL,
                        `longitude` REAL,
                        `remainingFuelLiters` REAL NOT NULL,
                        `remainingBatteryKwh` REAL NOT NULL,
                        `tankPercentage` REAL NOT NULL,
                        `batteryPercentage` REAL NOT NULL,
                        `tripActive` INTEGER NOT NULL,
                        `tripPaused` INTEGER NOT NULL,
                        `tripDistanceKm` REAL NOT NULL,
                        `tripDurationSeconds` INTEGER NOT NULL,
                        `tripMaxSpeedKmh` REAL NOT NULL,
                        `tripAvgSpeedKmh` REAL NOT NULL,
                        `cachedAtMillis` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
            }
        }

        private val MIGRATION_7_8 = object : Migration(7, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE vehicle_profile ADD COLUMN headlightMode TEXT NOT NULL DEFAULT 'AUTO'")
            }
        }

        private val MIGRATION_8_9 = object : Migration(8, 9) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE vehicle_profile ADD COLUMN speedLimitAlertEnabled INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE vehicle_profile ADD COLUMN speedLimitThresholdKmh INTEGER NOT NULL DEFAULT 80")
            }
        }

        private val MIGRATION_9_10 = object : Migration(9, 10) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE vehicle_profile ADD COLUMN vehicleColorHex INTEGER NOT NULL DEFAULT 0")
            }
        }

        private val MIGRATION_10_11 = object : Migration(10, 11) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE vehicle_profile ADD COLUMN dashboardCardOrder TEXT NOT NULL DEFAULT 'TELEMETRY,WEATHER,FUEL,HISTORY'")
            }
        }

        private val MIGRATION_11_12 = object : Migration(11, 12) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE vehicle_profile ADD COLUMN cockpitStyle TEXT NOT NULL DEFAULT 'CLASSIC'")
            }
        }

        fun getInstance(context: Context): DriveDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    DriveDatabase::class.java,
                    "drivepulse_infotainment.db"
                )
                    .addMigrations(
                        MIGRATION_1_2,
                        MIGRATION_2_3,
                        MIGRATION_3_4,
                        MIGRATION_4_5,
                        MIGRATION_5_6,
                        MIGRATION_6_7,
                        MIGRATION_7_8,
                        MIGRATION_8_9,
                        MIGRATION_9_10,
                        MIGRATION_10_11,
                        MIGRATION_11_12
                    )
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
