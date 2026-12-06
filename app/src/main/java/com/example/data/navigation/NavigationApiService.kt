package com.example.data.navigation

import android.content.Context
import android.location.Geocoder
import android.location.Location
import android.os.Build
import com.example.data.model.ActiveRouteInfo
import com.example.data.model.BuildingFootprint
import com.example.data.model.GeoCoord
import com.example.data.model.MapDetailsBundle
import com.example.data.model.MapSearchPlace
import com.example.data.model.RouteManeuver
import com.example.data.model.TrafficLevel
import com.example.data.model.TrafficRoadSegment
import com.example.data.model.TransitCorridor
import com.example.data.model.TransitStopKind
import com.example.data.model.TransitStopPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.Calendar
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

object NavigationApiService {

    private const val USER_AGENT = "DrivePulseVehicleInfotainment/1.0"
    private const val DETAILS_CELL_STEP = 0.015
    private const val DETAILS_CACHE_LIMIT = 24

    private val mapDetailsCache = object : LinkedHashMap<String, MapDetailsBundle>(
        DETAILS_CACHE_LIMIT + 4,
        0.75f,
        true
    ) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, MapDetailsBundle>?): Boolean {
            return size > DETAILS_CACHE_LIMIT
        }
    }

    suspend fun searchPlaces(
        query: String,
        nearLat: Double?,
        nearLon: Double?
    ): List<MapSearchPlace> = withContext(Dispatchers.IO) {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return@withContext emptyList()

        val encoded = URLEncoder.encode(trimmed, "UTF-8")
        val viewboxParam = if (nearLat != null && nearLon != null) {
            val d = 0.6
            String.format(
                Locale.US,
                "&viewbox=%.4f,%.4f,%.4f,%.4f",
                nearLon - d,
                nearLat + d,
                nearLon + d,
                nearLat - d
            )
        } else {
            ""
        }

        val url = "https://nominatim.openstreetmap.org/search?q=$encoded&format=jsonv2&addressdetails=1&limit=10$viewboxParam"
        val body = httpGet(url) ?: return@withContext emptyList()
        parseNominatimArray(body, nearLat, nearLon, fallbackCategory = "Place")
    }

    @Suppress("DEPRECATION")
    suspend fun searchPlacesWithGoogleGeocoder(
        context: Context,
        query: String,
        nearLat: Double?,
        nearLon: Double?
    ): List<MapSearchPlace> = withContext(Dispatchers.IO) {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return@withContext emptyList()

        val geocoded = runCatching {
            if (!Geocoder.isPresent()) return@runCatching emptyList()
            val geocoder = Geocoder(context, Locale.getDefault())
            val addresses = if (nearLat != null && nearLon != null) {
                geocoder.getFromLocationName(
                    trimmed,
                    6,
                    (nearLat - 0.8).coerceAtLeast(-90.0),
                    (nearLon - 0.8).coerceAtLeast(-180.0),
                    (nearLat + 0.8).coerceAtMost(90.0),
                    (nearLon + 0.8).coerceAtMost(180.0)
                )
            } else {
                geocoder.getFromLocationName(trimmed, 6)
            } ?: emptyList()

            addresses.mapIndexedNotNull { idx, addr ->
                if (!addr.hasLatitude() || !addr.hasLongitude()) return@mapIndexedNotNull null
                val lat = addr.latitude
                val lon = addr.longitude
                val feature = addr.featureName?.takeIf { it.isNotBlank() }
                val line = (0..addr.maxAddressLineIndex)
                    .mapNotNull { i -> addr.getAddressLine(i)?.takeIf { it.isNotBlank() } }
                    .joinToString(", ")
                val title = feature ?: addr.locality ?: line.substringBefore(",").ifBlank { trimmed }
                val distKm = if (nearLat != null && nearLon != null) {
                    computeDistanceKm(nearLat, nearLon, lat, lon)
                } else null

                MapSearchPlace(
                    id = "gm_${idx}_${String.format(Locale.US, "%.5f_%.5f", lat, lon)}",
                    name = title,
                    address = line.ifBlank { String.format(Locale.US, "%.4f, %.4f", lat, lon) },
                    lat = lat,
                    lon = lon,
                    categoryLabel = "Google Maps",
                    distanceKm = distKm
                )
            }
        }.getOrDefault(emptyList())

        val nomResults = searchPlaces(trimmed, nearLat, nearLon)
        val merged = LinkedHashMap<String, MapSearchPlace>()
        geocoded.forEach { place ->
            val key = String.format(Locale.US, "%.3f,%.3f", place.lat, place.lon)
            merged[key] = place
        }
        nomResults.forEach { place ->
            val key = String.format(Locale.US, "%.3f,%.3f", place.lat, place.lon)
            merged.putIfAbsent(key, place)
        }
        merged.values.sortedBy { it.distanceKm ?: Double.MAX_VALUE }.take(12)
    }

    suspend fun searchNearbyEssential(
        amenityType: String,
        label: String,
        lat: Double,
        lon: Double
    ): List<MapSearchPlace> = withContext(Dispatchers.IO) {
        val radiusMeters = 8000
        val overpassFilter = when (amenityType) {
            "fuel" -> "[\"amenity\"=\"fuel\"]"
            "charging_station" -> "[\"amenity\"=\"charging_station\"]"
            "parking" -> "[\"amenity\"=\"parking\"]"
            "car_wash" -> "[\"amenity\"=\"car_wash\"]"
            "car_repair" -> "[\"shop\"=\"car_repair\"]"
            else -> "[\"amenity\"=\"$amenityType\"]"
        }

        val ql = "[out:json][timeout:10];(node$overpassFilter(around:$radiusMeters,$lat,$lon);way$overpassFilter(around:$radiusMeters,$lat,$lon););out center 15;"
        val encodedQl = URLEncoder.encode(ql, "UTF-8")
        val overpassUrl = "https://overpass-api.de/api/interpreter?data=$encodedQl"
        val body = httpGet(overpassUrl)

        if (body != null) {
            val parsed = parseOverpassElements(body, lat, lon, label)
            if (parsed.isNotEmpty()) return@withContext parsed
        }

        // Fallback to Nominatim bounded search around vehicle GPS coordinates
        val fallbackQuery = URLEncoder.encode(label, "UTF-8")
        val box = String.format(
            Locale.US,
            "&viewbox=%.4f,%.4f,%.4f,%.4f&bounded=1",
            lon - 0.15,
            lat + 0.15,
            lon + 0.15,
            lat - 0.15
        )
        val nomBody = httpGet("https://nominatim.openstreetmap.org/search?q=$fallbackQuery&format=jsonv2&limit=10$box")
            ?: return@withContext emptyList()
        parseNominatimArray(nomBody, lat, lon, fallbackCategory = label)
    }

    suspend fun fetchDrivingRoute(
        startLat: Double,
        startLon: Double,
        destLat: Double,
        destLon: Double,
        destinationName: String
    ): ActiveRouteInfo? = withContext(Dispatchers.IO) {
        val url = String.format(
            Locale.US,
            "https://router.project-osrm.org/route/v1/driving/%.6f,%.6f;%.6f,%.6f?overview=full&geometries=geojson&steps=true",
            startLon,
            startLat,
            destLon,
            destLat
        )
        val body = httpGet(url) ?: return@withContext null
        try {
            val root = JSONObject(body)
            val routes = root.optJSONArray("routes") ?: return@withContext null
            if (routes.length() == 0) return@withContext null
            val route = routes.getJSONObject(0)
            val distanceKm = route.optDouble("distance", 0.0) / 1000.0
            val durationMin = (route.optDouble("duration", 0.0) / 60.0).roundToInt().coerceAtLeast(1)

            val coords = mutableListOf<GeoCoord>()
            val geom = route.optJSONObject("geometry")
            val coordArr = geom?.optJSONArray("coordinates")
            if (coordArr != null) {
                for (i in 0 until coordArr.length()) {
                    val pair = coordArr.optJSONArray(i) ?: continue
                    if (pair.length() >= 2) {
                        coords.add(GeoCoord(lat = pair.getDouble(1), lon = pair.getDouble(0)))
                    }
                }
            }

            val stepsList = mutableListOf<RouteManeuver>()
            val legs = route.optJSONArray("legs")
            if (legs != null && legs.length() > 0) {
                val steps = legs.getJSONObject(0).optJSONArray("steps")
                if (steps != null) {
                    for (i in 0 until steps.length()) {
                        val step = steps.getJSONObject(i)
                        val road = step.optString("name", "").ifBlank { "road" }
                        val dist = step.optDouble("distance", 0.0)
                        val maneuver = step.optJSONObject("maneuver")
                        val type = maneuver?.optString("type", "") ?: ""
                        val modifier = maneuver?.optString("modifier", "") ?: ""
                        val instruction = buildManeuverText(type, modifier, road, i == steps.length() - 1)
                        stepsList.add(
                            RouteManeuver(
                                instruction = instruction,
                                roadName = road,
                                distanceMeters = dist
                            )
                        )
                    }
                }
            }

            ActiveRouteInfo(
                destinationName = destinationName,
                destLat = destLat,
                destLon = destLon,
                distanceKm = distanceKm,
                durationMinutes = durationMin,
                polyline = coords,
                steps = stepsList
            )
        } catch (_: Exception) {
            null
        }
    }

    private fun buildManeuverText(
        type: String,
        modifier: String,
        roadName: String,
        isLast: Boolean
    ): String {
        if (isLast || type == "arrive") return "Arrive at destination"
        val cleanMod = modifier.replace('_', ' ').trim()
        return when (type) {
            "depart" -> "Head $cleanMod on $roadName".replace("  ", " ")
            "turn", "end of road", "fork" -> if (cleanMod.isNotEmpty()) {
                "Turn $cleanMod onto $roadName"
            } else {
                "Continue onto $roadName"
            }
            "roundabout", "rotary" -> "Enter roundabout onto $roadName"
            "merge" -> "Merge onto $roadName"
            else -> "Continue on $roadName"
        }.trim()
    }

    private fun parseNominatimArray(
        body: String,
        nearLat: Double?,
        nearLon: Double?,
        fallbackCategory: String
    ): List<MapSearchPlace> {
        return try {
            val arr = JSONArray(body)
            val list = mutableListOf<MapSearchPlace>()
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val lat = obj.optString("lat").toDoubleOrNull() ?: continue
                val lon = obj.optString("lon").toDoubleOrNull() ?: continue
                val displayName = obj.optString("display_name", "")
                val shortName = obj.optString("name", "").ifBlank {
                    displayName.substringBefore(",").ifBlank { fallbackCategory }
                }
                val cat = obj.optString("type", fallbackCategory).replace('_', ' ')
                    .replaceFirstChar { it.uppercase() }
                val distKm = if (nearLat != null && nearLon != null) {
                    computeDistanceKm(nearLat, nearLon, lat, lon)
                } else null

                list.add(
                    MapSearchPlace(
                        id = obj.optString("place_id", "$lat,$lon"),
                        name = shortName,
                        address = displayName.ifBlank { "$lat, $lon" },
                        lat = lat,
                        lon = lon,
                        categoryLabel = cat,
                        distanceKm = distKm
                    )
                )
            }
            list.sortedBy { it.distanceKm ?: Double.MAX_VALUE }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun parseOverpassElements(
        body: String,
        nearLat: Double,
        nearLon: Double,
        categoryLabel: String
    ): List<MapSearchPlace> {
        return try {
            val root = JSONObject(body)
            val elements = root.optJSONArray("elements") ?: return emptyList()
            val results = mutableListOf<MapSearchPlace>()
            for (i in 0 until elements.length()) {
                val el = elements.getJSONObject(i)
                val center = el.optJSONObject("center")
                val lat = center?.optDouble("lat") ?: el.optDouble("lat", Double.NaN)
                val lon = center?.optDouble("lon") ?: el.optDouble("lon", Double.NaN)
                if (lat.isNaN() || lon.isNaN()) continue
                val tags = el.optJSONObject("tags")
                val name = tags?.optString("name")?.takeIf { it.isNotBlank() }
                    ?: tags?.optString("brand")?.takeIf { it.isNotBlank() }
                    ?: categoryLabel
                val street = listOfNotNull(
                    tags?.optString("addr:street")?.takeIf { it.isNotBlank() },
                    tags?.optString("addr:city")?.takeIf { it.isNotBlank() }
                ).joinToString(", ")
                val dist = computeDistanceKm(nearLat, nearLon, lat, lon)
                results.add(
                    MapSearchPlace(
                        id = "${el.optLong("id", i.toLong())}",
                        name = name,
                        address = street.ifBlank { String.format(Locale.US, "%.4f, %.4f", lat, lon) },
                        lat = lat,
                        lon = lon,
                        categoryLabel = categoryLabel,
                        distanceKm = dist
                    )
                )
            }
            results.sortedBy { it.distanceKm ?: Double.MAX_VALUE }.take(12)
        } catch (_: Exception) {
            emptyList()
        }
    }

    suspend fun fetchMapDetails(
        centerLat: Double,
        centerLon: Double,
        radiusMeters: Int = 1000
    ): MapDetailsBundle? = withContext(Dispatchers.IO) {
        val cellLat = (centerLat / DETAILS_CELL_STEP).roundToInt() * DETAILS_CELL_STEP
        val cellLon = (centerLon / DETAILS_CELL_STEP).roundToInt() * DETAILS_CELL_STEP
        val hourOfDay = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        val cacheKey = String.format(Locale.US, "%.3f,%.3f@%d", cellLat, cellLon, hourOfDay)

        synchronized(mapDetailsCache) {
            mapDetailsCache[cacheKey]?.let { return@withContext it }
        }

        val ql = String.format(
            Locale.US,
            "[out:json][timeout:10];(" +
                "way[\"building\"](around:%d,%.5f,%.5f);" +
                "way[\"highway\"~\"^(motorway|trunk|primary|secondary|tertiary)$\"](around:%d,%.5f,%.5f);" +
                "way[\"railway\"~\"^(rail|light_rail|subway|tram)$\"](around:%d,%.5f,%.5f);" +
                "node[\"highway\"=\"bus_stop\"](around:%d,%.5f,%.5f);" +
                "node[\"amenity\"=\"bus_station\"](around:%d,%.5f,%.5f);" +
                "node[\"railway\"~\"^(station|halt|tram_stop)$\"](around:%d,%.5f,%.5f);" +
                ");out geom 380;",
            radiusMeters, cellLat, cellLon,
            radiusMeters, cellLat, cellLon,
            radiusMeters, cellLat, cellLon,
            radiusMeters, cellLat, cellLon,
            radiusMeters, cellLat, cellLon,
            radiusMeters, cellLat, cellLon
        )
        val encodedQl = URLEncoder.encode(ql, "UTF-8")
        val body = httpGet("https://overpass-api.de/api/interpreter?data=$encodedQl") ?: return@withContext null

        val parsed = parseMapDetailsResponse(
            body = body,
            centerLat = cellLat,
            centerLon = cellLon,
            hourOfDay = hourOfDay
        )
        synchronized(mapDetailsCache) {
            mapDetailsCache[cacheKey] = parsed
        }
        parsed
    }

    internal fun parseMapDetailsResponse(
        body: String,
        centerLat: Double,
        centerLon: Double,
        hourOfDay: Int
    ): MapDetailsBundle {
        val buildings = mutableListOf<BuildingFootprint>()
        val transitStops = mutableListOf<TransitStopPoint>()
        val transitCorridors = mutableListOf<TransitCorridor>()
        val trafficSegments = mutableListOf<TrafficRoadSegment>()

        try {
            val root = JSONObject(body)
            val elements = root.optJSONArray("elements") ?: return MapDetailsBundle(centerLat, centerLon)

            for (i in 0 until elements.length()) {
                val el = elements.optJSONObject(i) ?: continue
                val type = el.optString("type")
                val tags = el.optJSONObject("tags") ?: continue
                val id = el.optLong("id", i.toLong())

                if (type == "node") {
                    val lat = el.optDouble("lat", Double.NaN)
                    val lon = el.optDouble("lon", Double.NaN)
                    if (lat.isNaN() || lon.isNaN()) continue

                    val isRailStop = tags.has("railway")
                    val kind = if (isRailStop) TransitStopKind.RAIL else TransitStopKind.BUS
                    val name = tags.optString("name", "").ifBlank {
                        if (isRailStop) "Rail Station" else "Bus Stop"
                    }
                    if (transitStops.size < 45) {
                        transitStops.add(
                            TransitStopPoint(
                                id = "stop_$id",
                                name = name,
                                lat = lat,
                                lon = lon,
                                kind = kind
                            )
                        )
                    }
                } else if (type == "way") {
                    val geomArr = el.optJSONArray("geometry") ?: continue
                    val rawPoints = parseGeometryArray(geomArr)
                    if (rawPoints.size < 2) continue

                    when {
                        tags.has("building") && rawPoints.size >= 3 -> {
                            if (buildings.size < 140) {
                                val heightMeters = resolveBuildingHeightMeters(tags)
                                val simplified = simplifyPolygon(rawPoints, maxVertices = 14)
                                val name = tags.optString("name", "").takeIf { it.isNotBlank() }
                                buildings.add(
                                    BuildingFootprint(
                                        points = simplified,
                                        heightMeters = heightMeters,
                                        name = name
                                    )
                                )
                            }
                        }

                        tags.has("railway") -> {
                            if (transitCorridors.size < 30) {
                                val railName = tags.optString("name", "").ifBlank { "Rail Corridor" }
                                transitCorridors.add(
                                    TransitCorridor(
                                        name = railName,
                                        points = simplifyPolyline(rawPoints, maxVertices = 28),
                                        kind = TransitStopKind.RAIL
                                    )
                                )
                            }
                        }

                        tags.has("highway") -> {
                            if (trafficSegments.size < 95) {
                                val roadClass = tags.optString("highway", "secondary")
                                val roadName = tags.optString("name", "").ifBlank { roadClass }
                                val level = estimateTrafficLevel(
                                    wayId = id,
                                    roadClass = roadClass,
                                    hourOfDay = hourOfDay
                                )
                                trafficSegments.add(
                                    TrafficRoadSegment(
                                        roadName = roadName,
                                        points = simplifyPolyline(rawPoints, maxVertices = 24),
                                        level = level,
                                        roadClass = roadClass
                                    )
                                )
                            }
                        }
                    }
                }
            }
        } catch (_: Exception) {
            return MapDetailsBundle(centerLat, centerLon)
        }

        return MapDetailsBundle(
            centerLat = centerLat,
            centerLon = centerLon,
            buildings = buildings,
            transitStops = transitStops,
            transitCorridors = transitCorridors,
            trafficSegments = trafficSegments
        )
    }

    private fun parseGeometryArray(geomArr: JSONArray): List<GeoCoord> {
        val points = ArrayList<GeoCoord>(geomArr.length())
        for (j in 0 until geomArr.length()) {
            val pt = geomArr.optJSONObject(j) ?: continue
            val lat = pt.optDouble("lat", Double.NaN)
            val lon = pt.optDouble("lon", Double.NaN)
            if (!lat.isNaN() && !lon.isNaN()) {
                points.add(GeoCoord(lat = lat, lon = lon))
            }
        }
        return points
    }

    private fun resolveBuildingHeightMeters(tags: JSONObject): Float {
        return resolveBuildingHeightMetersFromValues(
            rawHeightTag = tags.optString("height", ""),
            rawLevelsTag = tags.optString("building:levels", ""),
            buildingKind = tags.optString("building", "yes")
        )
    }

    internal fun resolveBuildingHeightMetersFromValues(
        rawHeightTag: String,
        rawLevelsTag: String,
        buildingKind: String
    ): Float {
        val rawHeight = rawHeightTag
            .replace("m", "", ignoreCase = true)
            .trim()
            .toFloatOrNull()
        if (rawHeight != null && rawHeight > 2f) {
            return rawHeight.coerceIn(4f, 120f)
        }
        val levels = rawLevelsTag
            .trim()
            .toFloatOrNull()
        if (levels != null && levels > 0f) {
            return (levels * 3.5f).coerceIn(4f, 120f)
        }
        return when (buildingKind) {
            "apartments", "commercial", "office", "hotel", "hospital" -> 16f
            "industrial", "warehouse", "retail", "supermarket" -> 9f
            "house", "residential", "detached" -> 6.5f
            else -> 10.5f
        }
    }

    internal fun estimateTrafficLevel(
        wayId: Long,
        roadClass: String,
        hourOfDay: Int
    ): TrafficLevel {
        val isPeakHour = (hourOfDay in 7..9) || (hourOfDay in 17..19)
        val isMidDay = hourOfDay in 10..16
        val bucket = abs((wayId * 31L + hourOfDay * 7L) % 100L).toInt()
        val isArterial = roadClass == "motorway" || roadClass == "trunk" || roadClass == "primary"

        return when {
            isPeakHour && isArterial -> when {
                bucket < 36 -> TrafficLevel.HEAVY
                bucket < 76 -> TrafficLevel.MODERATE
                else -> TrafficLevel.FREE_FLOW
            }
            isPeakHour -> when {
                bucket < 20 -> TrafficLevel.HEAVY
                bucket < 55 -> TrafficLevel.MODERATE
                else -> TrafficLevel.FREE_FLOW
            }
            isMidDay && isArterial -> when {
                bucket < 14 -> TrafficLevel.HEAVY
                bucket < 44 -> TrafficLevel.MODERATE
                else -> TrafficLevel.FREE_FLOW
            }
            isMidDay -> when {
                bucket < 24 -> TrafficLevel.MODERATE
                else -> TrafficLevel.FREE_FLOW
            }
            else -> when {
                bucket < 10 -> TrafficLevel.MODERATE
                else -> TrafficLevel.FREE_FLOW
            }
        }
    }

    private fun simplifyPolygon(points: List<GeoCoord>, maxVertices: Int): List<GeoCoord> {
        if (points.size <= maxVertices) return points
        val step = (points.size.toFloat() / maxVertices).coerceAtLeast(1f)
        val result = ArrayList<GeoCoord>(maxVertices)
        var idx = 0f
        while (idx.toInt() < points.size && result.size < maxVertices) {
            result.add(points[idx.toInt()])
            idx += step
        }
        return result
    }

    private fun simplifyPolyline(points: List<GeoCoord>, maxVertices: Int): List<GeoCoord> {
        if (points.size <= maxVertices) return points
        val step = ((points.size - 1).toFloat() / (maxVertices - 1)).coerceAtLeast(1f)
        val result = ArrayList<GeoCoord>(maxVertices)
        var idx = 0f
        while (idx.toInt() < points.size - 1 && result.size < maxVertices - 1) {
            result.add(points[idx.toInt()])
            idx += step
        }
        result.add(points.last())
        return result
    }

    private fun computeDistanceKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val out = FloatArray(1)
        Location.distanceBetween(lat1, lon1, lat2, lon2, out)
        return out[0] / 1000.0
    }

    private fun httpGet(urlString: String): String? {
        var conn: HttpURLConnection? = null
        return try {
            conn = (URL(urlString).openConnection() as HttpURLConnection).apply {
                connectTimeout = 7000
                readTimeout = 8000
                requestMethod = "GET"
                setRequestProperty("User-Agent", USER_AGENT)
                setRequestProperty("Accept", "application/json")
            }
            if (conn.responseCode in 200..299) {
                conn.inputStream.bufferedReader().use { it.readText() }
            } else {
                null
            }
        } catch (_: Exception) {
            null
        } finally {
            conn?.disconnect()
        }
    }
}
