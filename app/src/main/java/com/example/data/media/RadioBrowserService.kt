package com.example.data.media

import com.example.data.model.RadioStation
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

object RadioBrowserService {

    private const val USER_AGENT = "DrivePulseVehicleInfotainment/1.0"
    private val mirrors = listOf(
        "https://de1.api.radio-browser.info",
        "https://fi1.api.radio-browser.info",
        "https://at1.api.radio-browser.info"
    )

    suspend fun fetchStations(
        tag: String? = null,
        query: String? = null,
        limit: Int = 30
    ): List<RadioStation> = withContext(Dispatchers.IO) {
        val cleanQuery = query?.trim().orEmpty()
        val cleanTag = tag?.trim().orEmpty()

        val path = when {
            cleanQuery.isNotEmpty() -> {
                val q = URLEncoder.encode(cleanQuery, "UTF-8")
                "/json/stations/byname/$q?limit=$limit&hidebroken=true&order=votes&reverse=true"
            }
            cleanTag.isNotEmpty() && !cleanTag.equals("top", ignoreCase = true) -> {
                val t = URLEncoder.encode(cleanTag, "UTF-8")
                "/json/stations/bytag/$t?limit=$limit&hidebroken=true&order=votes&reverse=true"
            }
            else -> "/json/stations/topvote/$limit?hidebroken=true"
        }

        for (base in mirrors) {
            val body = httpGet("$base$path") ?: continue
            val parsed = parseStations(body)
            if (parsed.isNotEmpty()) return@withContext parsed
        }
        emptyList()
    }

    private fun parseStations(body: String): List<RadioStation> {
        return try {
            val arr = JSONArray(body)
            val list = mutableListOf<RadioStation>()
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                if (obj.optInt("lastcheckok", 1) != 1) continue

                val streamUrl = obj.optString("url_resolved", "")
                    .ifBlank { obj.optString("url", "") }
                    .trim()
                if (streamUrl.isEmpty() || !streamUrl.startsWith("http")) continue
                val name = obj.optString("name", "").trim()
                if (name.isEmpty()) continue

                val codec = obj.optString("codec", "").uppercase()
                val tagsText = obj.optString("tags", "")
                    .split(",")
                    .map { it.trim() }
                    .filter { it.isNotEmpty() }
                    .take(2)
                    .joinToString(" • ")

                val metaLabel = listOfNotNull(
                    codec.takeIf { it.isNotBlank() && it != "UNKNOWN" },
                    tagsText.takeIf { it.isNotBlank() }
                ).joinToString(" • ")

                list.add(
                    RadioStation(
                        stationUuid = obj.optString("stationuuid", "$i-$name"),
                        name = name,
                        streamUrl = streamUrl,
                        faviconUrl = obj.optString("favicon", "").trim().takeIf { it.startsWith("http") },
                        country = obj.optString("countrycode", "").ifBlank { obj.optString("country", "") },
                        tags = metaLabel,
                        bitrate = obj.optInt("bitrate", 0)
                    )
                )
            }
            list.take(24)
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun httpGet(urlString: String): String? {
        var conn: HttpURLConnection? = null
        return try {
            conn = (URL(urlString).openConnection() as HttpURLConnection).apply {
                connectTimeout = 6000
                readTimeout = 7000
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
