package com.example

import com.example.data.model.MapDetailsBundle
import com.example.data.model.MapLayerConfig
import com.example.data.model.TrafficLevel
import com.example.data.model.WeatherInfo
import com.example.data.navigation.NavigationApiService
import com.example.data.weather.WeatherService
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WeatherAndMapDetailsTest {

    @Test
    fun localityFormatterPrefersLocalNeighbourhoodAndIncludesCityInRegion() {
        val parsed = WeatherService.formatLocalityFromParts(
            localArea = "Kollupitiya",
            city = "Colombo",
            stateOrDistrict = "Western Province",
            country = "Sri Lanka"
        )
        assertNotNull(parsed)
        assertEquals("Kollupitiya", parsed?.first)
        assertEquals("Colombo, Western Province, Sri Lanka", parsed?.second)
    }

    @Test
    fun localityFormatterFallsBackToCityWithoutDuplication() {
        val parsed = WeatherService.formatLocalityFromParts(
            localArea = null,
            city = "Kandy",
            stateOrDistrict = "Central Province",
            country = "Sri Lanka"
        )
        assertNotNull(parsed)
        assertEquals("Kandy", parsed?.first)
        assertEquals("Central Province, Sri Lanka", parsed?.second)
    }

    @Test
    fun wmoWeatherCodeDecodesExpectedLabels() {
        assertEquals("Clear sky", WeatherService.decodeWmoCode(0))
        assertEquals("Partly cloudy", WeatherService.decodeWmoCode(2))
        assertEquals("Rain showers", WeatherService.decodeWmoCode(81))
        assertEquals("Thunderstorms", WeatherService.decodeWmoCode(95))
    }

    @Test
    fun buildingHeightCalculationHonorsExplicitHeightAndLevels() {
        assertEquals(
            42f,
            NavigationApiService.resolveBuildingHeightMetersFromValues("42 m", "10", "commercial"),
            0.01f
        )
        assertEquals(
            28f,
            NavigationApiService.resolveBuildingHeightMetersFromValues("", "8", "commercial"),
            0.01f
        )
        assertEquals(
            6.5f,
            NavigationApiService.resolveBuildingHeightMetersFromValues("", "", "residential"),
            0.01f
        )
    }

    @Test
    fun trafficLevelEstimationIsDeterministicAndValid() {
        val first = NavigationApiService.estimateTrafficLevel(
            wayId = 123456L,
            roadClass = "primary",
            hourOfDay = 8
        )
        val second = NavigationApiService.estimateTrafficLevel(
            wayId = 123456L,
            roadClass = "primary",
            hourOfDay = 8
        )
        assertEquals(first, second)
        assertTrue(first in TrafficLevel.entries)
    }

    @Test
    fun mapLayerConfigDefaultsToAllDetailsOnDefaultMap() {
        val config = MapLayerConfig()
        assertTrue(config.showTraffic)
        assertTrue(config.showTransit)
        assertTrue(config.showRaisedBuildings)

        val bundle = MapDetailsBundle(centerLat = 6.9271, centerLon = 79.8612)
        assertTrue(bundle.trafficSegments.isEmpty())

        val weather = WeatherInfo(
            isLoaded = true,
            isUsingGps = true,
            windGustsKmh = 25,
            cloudCoverPercent = 40,
            pressureHpa = 1010,
            locationAccuracyMeters = 10
        )
        assertEquals(25, weather.windGustsKmh)
        assertEquals(1010, weather.pressureHpa)
    }
}
