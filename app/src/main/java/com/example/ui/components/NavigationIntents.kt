package com.example.ui.components

import android.app.SearchManager
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.provider.Settings
import com.example.R
import com.example.data.model.CarAppCategory
import com.example.data.model.InstalledCarApp
import java.util.Locale

object NavigationIntents {

    const val PKG_GOOGLE_MAPS = "com.google.android.apps.maps"
    const val PKG_WAZE = "com.waze"
    const val PKG_OSMAND = "net.osmand"
    const val PKG_SPOTIFY = "com.spotify.music"
    const val PKG_YOUTUBE_MUSIC = "com.google.android.apps.youtube.music"
    const val PKG_YOUTUBE = "com.google.android.youtube"
    const val PKG_APPLE_MUSIC = "com.apple.android.music"
    const val PKG_AMAZON_MUSIC = "com.amazon.mp3"
    const val PKG_SOUNDCLOUD = "com.soundcloud.android"
    const val PKG_TUNEIN = "tunein.player"
    const val PKG_VLC = "org.videolan.vlc"

    fun isPackageInstalled(context: Context, packageName: String): Boolean {
        return try {
            val pm = context.packageManager
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getPackageInfo(packageName, PackageManager.PackageInfoFlags.of(0))
            } else {
                @Suppress("DEPRECATION")
                pm.getPackageInfo(packageName, 0)
            }
            true
        } catch (_: Exception) {
            false
        }
    }

    fun queryKnownCarApps(context: Context): List<InstalledCarApp> {
        val specs = listOf(
            Quad(PKG_GOOGLE_MAPS, "Google Maps", "Turn-by-turn GPS", CarAppCategory.NAVIGATION),
            Quad(PKG_WAZE, "Waze", "Community Traffic & Nav", CarAppCategory.NAVIGATION),
            Quad(PKG_OSMAND, "OsmAnd", "Offline Maps", CarAppCategory.NAVIGATION),
            Quad(PKG_SPOTIFY, "Spotify", "Music & Podcasts", CarAppCategory.MEDIA),
            Quad(PKG_YOUTUBE_MUSIC, "YouTube Music", "Streaming Audio & Mixes", CarAppCategory.MEDIA),
            Quad(PKG_YOUTUBE, "YouTube", "Video & Channels", CarAppCategory.MEDIA),
            Quad(PKG_APPLE_MUSIC, "Apple Music", "Streaming Library", CarAppCategory.MEDIA),
            Quad(PKG_AMAZON_MUSIC, "Amazon Music", "Streaming Audio", CarAppCategory.MEDIA),
            Quad(PKG_SOUNDCLOUD, "SoundCloud", "Independent Audio", CarAppCategory.MEDIA),
            Quad(PKG_TUNEIN, "TuneIn Radio", "Live Radio & Sports", CarAppCategory.MEDIA),
            Quad(PKG_VLC, "VLC Player", "Local USB & SD Media", CarAppCategory.MEDIA)
        )
        return specs.map { (pkg, label, sub, cat) ->
            InstalledCarApp(
                id = pkg,
                packageName = pkg,
                label = label,
                subtitle = sub,
                category = cat,
                isInstalled = isPackageInstalled(context, pkg)
            )
        }
    }

    fun launchPackageApp(
        context: Context,
        packageName: String,
        fallbackLabel: String = "App"
    ): String? {
        val launchIntent = context.packageManager.getLaunchIntentForPackage(packageName)?.apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        if (launchIntent != null) {
            return try {
                context.startActivity(launchIntent)
                null
            } catch (_: Exception) {
                "$fallbackLabel could not be started"
            }
        }
        return "$fallbackLabel is not installed on this head unit"
    }

    fun launchGoogleMapsNavigation(
        context: Context,
        query: String,
        lat: Double? = null,
        lon: Double? = null
    ): String? {
        val navString = if (lat != null && lon != null) {
            String.format(Locale.US, "google.navigation:q=%.6f,%.6f&mode=d", lat, lon)
        } else {
            "google.navigation:q=${Uri.encode(query)}&mode=d"
        }
        val mapsIntent = Intent(Intent.ACTION_VIEW, Uri.parse(navString)).apply {
            setPackage(PKG_GOOGLE_MAPS)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return try {
            context.startActivity(mapsIntent)
            null
        } catch (_: ActivityNotFoundException) {
            launchNavigation(context, if (lat != null && lon != null) "$lat,$lon" else query)
        }
    }

    fun launchWazeNavigation(
        context: Context,
        query: String,
        lat: Double? = null,
        lon: Double? = null
    ): String? {
        val wazeUri = if (lat != null && lon != null) {
            String.format(Locale.US, "https://waze.com/ul?ll=%.6f,%.6f&navigate=yes", lat, lon)
        } else {
            "https://waze.com/ul?q=${Uri.encode(query)}&navigate=yes"
        }
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(wazeUri)).apply {
            setPackage(PKG_WAZE)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return try {
            context.startActivity(intent)
            null
        } catch (_: ActivityNotFoundException) {
            "Waze is not installed on this head unit"
        }
    }

    fun launchNavigation(context: Context, query: String): String? {
        val encoded = Uri.encode(query)
        val navIntent = Intent(Intent.ACTION_VIEW, Uri.parse("google.navigation:q=$encoded")).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return try {
            context.startActivity(navIntent)
            null
        } catch (_: ActivityNotFoundException) {
            val geoIntent = Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=$encoded")).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            try {
                context.startActivity(geoIntent)
                null
            } catch (_: ActivityNotFoundException) {
                context.getString(R.string.no_maps_app)
            }
        }
    }

    fun launchNearbySearch(context: Context, query: String): String? {
        val encoded = Uri.encode(query)
        val geoIntent = Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=$encoded")).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return try {
            context.startActivity(geoIntent)
            null
        } catch (_: ActivityNotFoundException) {
            context.getString(R.string.no_maps_app)
        }
    }

    fun playSearchInSpotify(context: Context, query: String): String? {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return launchPackageApp(context, PKG_SPOTIFY, "Spotify")

        val searchPlayIntent = Intent(MediaStore.INTENT_ACTION_MEDIA_PLAY_FROM_SEARCH).apply {
            setPackage(PKG_SPOTIFY)
            putExtra(MediaStore.EXTRA_MEDIA_FOCUS, "vnd.android.cursor.item/*")
            putExtra(SearchManager.QUERY, trimmed)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return try {
            context.startActivity(searchPlayIntent)
            null
        } catch (_: ActivityNotFoundException) {
            val deepLink = Intent(
                Intent.ACTION_VIEW,
                Uri.parse("spotify:search:${Uri.encode(trimmed)}")
            ).apply {
                setPackage(PKG_SPOTIFY)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            try {
                context.startActivity(deepLink)
                null
            } catch (_: ActivityNotFoundException) {
                "Spotify is not installed on this head unit"
            }
        }
    }

    fun playSearchInYouTubeMusic(context: Context, query: String): String? {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return launchPackageApp(context, PKG_YOUTUBE_MUSIC, "YouTube Music")

        val searchPlayIntent = Intent(MediaStore.INTENT_ACTION_MEDIA_PLAY_FROM_SEARCH).apply {
            setPackage(PKG_YOUTUBE_MUSIC)
            putExtra(MediaStore.EXTRA_MEDIA_FOCUS, "vnd.android.cursor.item/*")
            putExtra(SearchManager.QUERY, trimmed)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return try {
            context.startActivity(searchPlayIntent)
            null
        } catch (_: ActivityNotFoundException) {
            val webMusic = Intent(
                Intent.ACTION_VIEW,
                Uri.parse("https://music.youtube.com/search?q=${Uri.encode(trimmed)}")
            ).apply {
                setPackage(PKG_YOUTUBE_MUSIC)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            try {
                context.startActivity(webMusic)
                null
            } catch (_: ActivityNotFoundException) {
                "YouTube Music is not installed on this head unit"
            }
        }
    }

    fun searchInYouTube(context: Context, query: String): String? {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return launchPackageApp(context, PKG_YOUTUBE, "YouTube")

        val ytIntent = Intent(Intent.ACTION_SEARCH).apply {
            setPackage(PKG_YOUTUBE)
            putExtra("query", trimmed)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return try {
            context.startActivity(ytIntent)
            null
        } catch (_: ActivityNotFoundException) {
            val urlIntent = Intent(
                Intent.ACTION_VIEW,
                Uri.parse("https://www.youtube.com/results?search_query=${Uri.encode(trimmed)}")
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            try {
                context.startActivity(urlIntent)
                null
            } catch (_: ActivityNotFoundException) {
                "YouTube is not installed on this head unit"
            }
        }
    }

    fun launchMusicApp(context: Context): String? {
        val musicIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_APP_MUSIC)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return try {
            context.startActivity(musicIntent)
            null
        } catch (_: ActivityNotFoundException) {
            context.getString(R.string.no_music_app)
        }
    }

    fun launchDialer(context: Context): String? {
        val dialIntent = Intent(Intent.ACTION_DIAL).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return try {
            context.startActivity(dialIntent)
            null
        } catch (_: ActivityNotFoundException) {
            context.getString(R.string.no_dialer_app)
        }
    }

    fun launchBrowser(context: Context): String? {
        val browserIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_APP_BROWSER)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return try {
            context.startActivity(browserIntent)
            null
        } catch (_: ActivityNotFoundException) {
            val webIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com")).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            try {
                context.startActivity(webIntent)
                null
            } catch (_: ActivityNotFoundException) {
                context.getString(R.string.no_browser_app)
            }
        }
    }

    fun openNotificationListenerSettings(context: Context): String? {
        val action = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP_MR1) {
            Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS
        } else {
            "android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS"
        }
        return openSystemSettings(context, action)
    }

    fun openHomeLauncherSettings(context: Context): String? =
        openSystemSettings(context, Settings.ACTION_HOME_SETTINGS)

    fun openBluetoothSettings(context: Context): String? =
        openSystemSettings(context, Settings.ACTION_BLUETOOTH_SETTINGS)

    fun openWifiSettings(context: Context): String? =
        openSystemSettings(context, Settings.ACTION_WIFI_SETTINGS)

    private fun openSystemSettings(context: Context, action: String): String? {
        val intent = Intent(action).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return try {
            context.startActivity(intent)
            null
        } catch (_: Exception) {
            try {
                context.startActivity(Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                null
            } catch (_: Exception) {
                "Settings screen unavailable on this unit"
            }
        }
    }

    private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
}
