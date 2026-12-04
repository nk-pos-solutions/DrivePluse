package com.example.data.weather

import android.content.Context
import android.location.Address
import android.location.Geocoder
import android.os.Build
import com.example.data.model.WeatherInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale
import kotlin.coroutines.resume
import kotlin.math.roundToInt

object WeatherService {

    const val COLOMBO_LAT = 6.9271
    const val COLOMBO_LON = 79.8612
    private const val USER_AGENT = "DrivePulseVehicleInfotainment/1.0"

    suspend fun fetchForCoordinates(
        latitude: Double,
        longitude: Double,
        isGpsLocation: Boolean,
        fallbackCityName: String = "Colombo",
        accuracyMeters: Int? = null,
        context: Context? = null
    ): WeatherInfo? = withContext(Dispatchers.IO) {
        coroutineScope {
            val weatherDeferred = async {
                httpGet(
                    String.format(
                        Locale.US,
                        "https://api.open-meteo.com/v1/forecast?latitude=%.5f&longitude=%.5f&current=temperature_2m,relative_humidity_2m,apparent_temperature,precipitation,weather_code,cloud_cover,surface_pressure,wind_speed_10m,wind_gusts_10m&daily=temperature_2m_max,temperature_2m_min,sunrise,sunset,precipitation_probability_max&models=best_match&timezone=auto&forecast_days=1",
                        latitude,
                        longitude
                    )
                )
            }
            val placeDeferred = async {
                if (isGpsLocation) {
                    reverseGeocodePlace(latitude, longitude, context)
                } else {
                    null
                }
            }

            val weatherJson = weatherDeferred.await() ?: return@coroutineScope null
            val resolvedPlace = placeDeferred.await()
            val city = resolvedPlace?.first ?: fallbackCityName
            val region = resolvedPlace?.second ?: if (!isGpsLocation) "Sri Lanka" else ""

            parseOpenMeteoResponse(
                weatherJson = weatherJson,
                cityName = city,
                regionLabel = region,
                isGpsLocation = isGpsLocation,
                latitude = latitude,
                longitude = longitude,
                accuracyMeters = accuracyMeters
            )
        }
    }

    internal fun parseOpenMeteoResponse(
        weatherJson: String,
        cityName: String,
        regionLabel: String,
        isGpsLocation: Boolean,
        latitude: Double,
        longitude: Double,
        accuracyMeters: Int? = null
    ): WeatherInfo? {
        return try {
            val root = JSONObject(weatherJson)
            val current = root.optJSONObject("current") ?: return null
            val temp = current.optDouble("temperature_2m", Double.NaN)
            val feelsLike = current.optDouble("apparent_temperature", Double.NaN)
            val humidity = current.optDouble("relative_humidity_2m", Double.NaN)
            val wind = current.optDouble("wind_speed_10m", Double.NaN)
            val gusts = current.optDouble("wind_gusts_10m", Double.NaN)
            val cloud = current.optDouble("cloud_cover", Double.NaN)
            val pressure = current.optDouble("surface_pressure", Double.NaN)
            val precip = current.optDouble("precipitation", Double.NaN)
            val code = current.optInt("weather_code", -1)

            val daily = root.optJSONObject("daily")
            val maxArr = daily?.optJSONArray("temperature_2m_max")
            val minArr = daily?.optJSONArray("temperature_2m_min")
            val sunriseArr = daily?.optJSONArray("sunrise")
            val sunsetArr = daily?.optJSONArray("sunset")
            val precipProbArr = daily?.optJSONArray("precipitation_probability_max")

            val maxTemp = if (maxArr != null && maxArr.length() > 0 && !maxArr.isNull(0)) {
                maxArr.optDouble(0).roundToInt()
            } else null
            val minTemp = if (minArr != null && minArr.length() > 0 && !minArr.isNull(0)) {
                minArr.optDouble(0).roundToInt()
            } else null
            val sunriseShort = if (sunriseArr != null && sunriseArr.length() > 0) {
                sunriseArr.optString(0).substringAfter("T", "").take(5).ifBlank { null }
            } else null
            val sunsetShort = if (sunsetArr != null && sunsetArr.length() > 0) {
                sunsetArr.optString(0).substringAfter("T", "").take(5).ifBlank { null }
            } else null
            val precipProb = if (precipProbArr != null && precipProbArr.length() > 0 && !precipProbArr.isNull(0)) {
                precipProbArr.optInt(0)
            } else null

            WeatherInfo(
                isLoaded = !temp.isNaN(),
                cityName = cityName,
                regionLabel = regionLabel,
                isUsingGps = isGpsLocation,
                isRefreshing = false,
                latitude = latitude,
                longitude = longitude,
                locationAccuracyMeters = accuracyMeters,
                conditionLabel = decodeWmoCode(code),
                weatherCode = code,
                tempC = if (temp.isNaN()) null else temp.roundToInt(),
                feelsLikeC = if (feelsLike.isNaN()) null else feelsLike.roundToInt(),
                maxTempC = maxTemp,
                minTempC = minTemp,
                humidityPercent = if (humidity.isNaN()) null else humidity.roundToInt().coerceIn(0, 100),
                windSpeedKmh = if (wind.isNaN()) null else wind.roundToInt().coerceAtLeast(0),
                windGustsKmh = if (gusts.isNaN()) null else gusts.roundToInt().coerceAtLeast(0),
                cloudCoverPercent = if (cloud.isNaN()) null else cloud.roundToInt().coerceIn(0, 100),
                pressureHpa = if (pressure.isNaN()) null else pressure.roundToInt().coerceAtLeast(0),
                precipitationMm = if (precip.isNaN()) null else precip.coerceAtLeast(0.0),
                precipitationProbPercent = precipProb?.coerceIn(0, 100),
                sunriseTime = sunriseShort,
                sunsetTime = sunsetShort,
                updatedAtMillis = System.currentTimeMillis()
            )
        } catch (_: Exception) {
            null
        }
    }

    private suspend fun reverseGeocodePlace(
        lat: Double,
        lon: Double,
        context: Context?
    ): Pair<String, String>? {
        val url = String.format(
            Locale.US,
            "https://nominatim.openstreetmap.org/reverse?lat=%.5f&lon=%.5f&format=jsonv2&zoom=16&addressdetails=1",
            lat,
            lon
        )
        val body = httpGet(url)
        if (body != null) {
            try {
                val addr = JSONObject(body).optJSONObject("address")
                if (addr != null) {
                    parseReverseGeocodeAddress(addr)?.let { return it }
                }
            } catch (_: Exception) {
                // Fall through to Android Geocoder fallback
            }
        }

        if (context != null && Geocoder.isPresent()) {
            val first = queryAndroidGeocoder(context, lat, lon)
            if (first != null) {
                val primary = first.subLocality?.takeIf { it.isNotBlank() }
                    ?: first.locality?.takeIf { it.isNotBlank() }
                    ?: first.subAdminArea?.takeIf { it.isNotBlank() }
                    ?: first.adminArea?.takeIf { it.isNotBlank() }
                val region = listOfNotNull(
                    first.locality?.takeIf { it.isNotBlank() && !it.equals(primary, ignoreCase = true) },
                    first.adminArea?.takeIf { it.isNotBlank() && !it.equals(primary, ignoreCase = true) },
                    first.countryName?.takeIf { it.isNotBlank() }
                ).distinct().joinToString(", ")
                if (!primary.isNullOrBlank()) {
                    return primary to region
                }
            }
        }

        return null
    }

    internal fun parseReverseGeocodeAddress(addr: JSONObject): Pair<String, String>? {
        val localArea = addr.optString("neighbourhood").takeIf { it.isNotBlank() }
            ?: addr.optString("suburb").takeIf { it.isNotBlank() }
            ?: addr.optString("quarter").takeIf { it.isNotBlank() }
            ?: addr.optString("village").takeIf { it.isNotBlank() }
            ?: addr.optString("town").takeIf { it.isNotBlank() }
            ?: addr.optString("city_district").takeIf { it.isNotBlank() }

        val city = addr.optString("city").takeIf { it.isNotBlank() }
            ?: addr.optString("municipality").takeIf { it.isNotBlank() }
            ?: addr.optString("state_district").takeIf { it.isNotBlank() }
            ?: addr.optString("county").takeIf { it.isNotBlank() }

        val stateOrDistrict = addr.optString("state_district").takeIf { it.isNotBlank() }
            ?: addr.optString("state").takeIf { it.isNotBlank() }
        val country = addr.optString("country").takeIf { it.isNotBlank() }

        return formatLocalityFromParts(localArea, city, stateOrDistrict, country)
    }

    internal fun formatLocalityFromParts(
        localArea: String?,
        city: String?,
        stateOrDistrict: String?,
        country: String?
    ): Pair<String, String>? {
        val primary = localArea?.takeIf { it.isNotBlank() }
            ?: city?.takeIf { it.isNotBlank() }
            ?: return null

        val secondaryParts = listOfNotNull(
            city?.takeIf { it.isNotBlank() && !it.equals(primary, ignoreCase = true) },
            stateOrDistrict?.takeIf {
                it.isNotBlank() &&
                    !it.equals(primary, ignoreCase = true) &&
                    !it.equals(city, ignoreCase = true)
            },
            country?.takeIf { it.isNotBlank() }
        ).distinct()

        return primary to secondaryParts.joinToString(", ")
    }

    private suspend fun queryAndroidGeocoder(
        context: Context,
        lat: Double,
        lon: Double
    ): Address? {
        return try {
            val geocoder = Geocoder(context, Locale.ENGLISH)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                withTimeoutOrNull(2500L) {
                    suspendCancellableCoroutine { cont ->
                        geocoder.getFromLocation(
                            lat,
                            lon,
                            1,
                            object : Geocoder.GeocodeListener {
                                override fun onGeocode(addresses: MutableList<Address>) {
                                    if (cont.isActive) cont.resume(addresses.firstOrNull())
                                }

                                override fun onError(errorMessage: String?) {
                                    if (cont.isActive) cont.resume(null)
                                }
                            }
                        )
                    }
                }
            } else {
                @Suppress("DEPRECATION")
                geocoder.getFromLocation(lat, lon, 1)?.firstOrNull()
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun httpGet(urlStr: String): String? {
        var connection: HttpURLConnection? = null
        return try {
            connection = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                connectTimeout = 5000
                readTimeout = 5000
                requestMethod = "GET"
                setRequestProperty("User-Agent", USER_AGENT)
            }
            if (connection.responseCode == HttpURLConnection.HTTP_OK) {
                connection.inputStream.bufferedReader().use { it.readText() }
            } else null
        } catch (_: Exception) {
            null
        } finally {
            connection?.disconnect()
        }
    }

    internal fun decodeWmoCode(code: Int): String = when (code) {
        0 -> "Clear sky"
        1, 2 -> "Partly cloudy"
        3 -> "Overcast"
        45, 48 -> "Foggy"
        51, 53, 55 -> "Drizzle"
        61, 63, 65 -> "Rain"
        66, 67 -> "Freezing rain"
        71, 73, 75, 77 -> "Snow"
        80, 81, 82 -> "Rain showers"
        85, 86 -> "Snow showers"
        95, 96, 99 -> "Thunderstorms"
        else -> "Live conditions"
    }
}
