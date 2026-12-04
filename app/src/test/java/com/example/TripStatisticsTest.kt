package com.example

import com.example.data.model.TripRecord
import com.example.data.model.UnitSystem
import com.example.ui.components.CockpitFormatters
import com.example.ui.screens.computeTripAggregateSummary
import org.junit.Assert.assertEquals
import org.junit.Test

class TripStatisticsTest {

    @Test
    fun aggregateSummaryComputesTotalsAndWeightedAverageSpeed() {
        val trips = listOf(
            TripRecord(
                id = 1L,
                title = "Colombo to Kandy",
                distanceKm = 120.0,
                durationSeconds = 7200L, // 2h -> 60 km/h
                avgSpeedKmh = 60.0,
                maxSpeedKmh = 95.0,
                estimatedFuelLiters = 8.4,
                estimatedEnergyKwh = 0.0,
                estimatedCost = 2856.0
            ),
            TripRecord(
                id = 2L,
                title = "Southern Expressway EV",
                distanceKm = 60.0,
                durationSeconds = 3600L, // 1h -> 60 km/h
                avgSpeedKmh = 60.0,
                maxSpeedKmh = 104.0,
                estimatedFuelLiters = 0.0,
                estimatedEnergyKwh = 9.3,
                estimatedCost = 837.0
            )
        )

        val summary = computeTripAggregateSummary(trips)

        assertEquals(2, summary.tripCount)
        assertEquals(180.0, summary.totalDistanceKm, 0.01)
        assertEquals(10800L, summary.totalDurationSeconds)
        assertEquals(60.0, summary.overallAvgSpeedKmh, 0.01)
        assertEquals(104.0, summary.peakSpeedKmh, 0.01)
        assertEquals(8.4, summary.totalFuelLiters, 0.01)
        assertEquals(9.3, summary.totalEnergyKwh, 0.01)
        assertEquals(3693.0, summary.totalEstimatedCost, 0.01)
    }

    @Test
    fun emptyTripListReturnsZeroSummary() {
        val summary = computeTripAggregateSummary(emptyList())
        assertEquals(0, summary.tripCount)
        assertEquals(0.0, summary.totalDistanceKm, 0.001)
        assertEquals(0.0, summary.overallAvgSpeedKmh, 0.001)
        assertEquals(0.0, summary.totalFuelLiters, 0.001)
        assertEquals(0.0, summary.totalEnergyKwh, 0.001)
    }

    @Test
    fun speedWithUnitFormatsMetricAndImperial() {
        assertEquals("64.5 km/h", CockpitFormatters.formatSpeedWithUnit(64.5, UnitSystem.METRIC, 1))
        assertEquals("62.1 mph", CockpitFormatters.formatSpeedWithUnit(100.0, UnitSystem.IMPERIAL, 1))
    }
}
