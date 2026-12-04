package com.example.system

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.view.KeyEvent
import com.example.data.model.MediaSessionInfo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class ExternalMediaSnapshot(
    val hasNotificationAccess: Boolean = false,
    val activePackageName: String? = null,
    val appLabel: String = "",
    val title: String = "",
    val artist: String = "",
    val album: String = "",
    val albumArt: android.graphics.Bitmap? = null,
    val isPlaying: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val sessions: List<MediaSessionInfo> = emptyList()
)

object CarMediaRegistry {
    private val listeners = mutableSetOf<() -> Unit>()

    fun register(onChanged: () -> Unit) {
        synchronized(listeners) { listeners.add(onChanged) }
    }

    fun unregister(onChanged: () -> Unit) {
        synchronized(listeners) { listeners.remove(onChanged) }
    }

    fun notifyListenerStateChanged() {
        val snapshot = synchronized(listeners) { listeners.toList() }
        snapshot.forEach { it.invoke() }
    }
}

class CarMediaSessionBridge(
    private val context: Context
) {
    private val appContext = context.applicationContext
    private val mainHandler = Handler(Looper.getMainLooper())
    private val componentName = ComponentName(appContext, CarMediaListenerService::class.java)
    private val mediaSessionManager: MediaSessionManager? by lazy(LazyThreadSafetyMode.NONE) {
        appContext.getSystemService(Context.MEDIA_SESSION_SERVICE) as? MediaSessionManager
    }

    private val _snapshot = MutableStateFlow(ExternalMediaSnapshot())
    val snapshot: StateFlow<ExternalMediaSnapshot> = _snapshot.asStateFlow()

    private var activeControllers: List<MediaController> = emptyList()
    private var primaryController: MediaController? = null
    private var preferredPackageName: String? = null
    private var sessionListenerRegistered = false

    private val registryHook: () -> Unit = {
        mainHandler.post { refreshSessions() }
    }

    private val activeSessionsListener =
        MediaSessionManager.OnActiveSessionsChangedListener { controllers ->
            updateControllers(controllers.orEmpty())
        }

    private val controllerCallback = object : MediaController.Callback() {
        override fun onPlaybackStateChanged(state: PlaybackState?) {
            emitCurrentControllerState()
        }

        override fun onMetadataChanged(metadata: MediaMetadata?) {
            emitCurrentControllerState()
        }

        override fun onSessionDestroyed() {
            refreshSessions()
        }
    }

    fun start() {
        CarMediaRegistry.register(registryHook)
        mainHandler.post { refreshSessions() }
    }

    fun stop() {
        CarMediaRegistry.unregister(registryHook)
        primaryController?.unregisterCallback(controllerCallback)
        primaryController = null
        if (sessionListenerRegistered) {
            try {
                mediaSessionManager?.removeOnActiveSessionsChangedListener(activeSessionsListener)
            } catch (_: Exception) {
            }
            sessionListenerRegistered = false
        }
    }

    fun hasNotificationListenerAccess(): Boolean {
        val enabled = Settings.Secure.getString(
            appContext.contentResolver,
            "enabled_notification_listeners"
        ) ?: return false
        return enabled.contains(componentName.flattenToString()) ||
            enabled.contains(componentName.flattenToShortString())
    }

    fun refreshSessions() {
        val granted = hasNotificationListenerAccess()
        val manager = mediaSessionManager
        if (!granted || manager == null) {
            primaryController?.unregisterCallback(controllerCallback)
            primaryController = null
            activeControllers = emptyList()
            _snapshot.value = ExternalMediaSnapshot(hasNotificationAccess = granted)
            return
        }

        if (!sessionListenerRegistered) {
            try {
                manager.addOnActiveSessionsChangedListener(
                    activeSessionsListener,
                    componentName,
                    mainHandler
                )
                sessionListenerRegistered = true
            } catch (_: SecurityException) {
                _snapshot.value = ExternalMediaSnapshot(hasNotificationAccess = false)
                return
            }
        }

        try {
            val controllers = manager.getActiveSessions(componentName)
            updateControllers(controllers)
        } catch (_: SecurityException) {
            _snapshot.value = ExternalMediaSnapshot(hasNotificationAccess = false)
        }
    }

    fun selectSessionPackage(packageName: String) {
        preferredPackageName = packageName
        updateControllers(activeControllers)
    }

    fun playPause() {
        val ctrl = primaryController
        if (ctrl != null) {
            val state = ctrl.playbackState?.state
            if (state == PlaybackState.STATE_PLAYING || state == PlaybackState.STATE_BUFFERING) {
                ctrl.transportControls.pause()
            } else {
                ctrl.transportControls.play()
            }
        } else {
            MediaAndConnectivityHelper.dispatchMediaKey(appContext, KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE)
        }
    }

    fun skipNext() {
        val ctrl = primaryController
        if (ctrl != null) {
            ctrl.transportControls.skipToNext()
        } else {
            MediaAndConnectivityHelper.dispatchMediaKey(appContext, KeyEvent.KEYCODE_MEDIA_NEXT)
        }
    }

    fun skipPrevious() {
        val ctrl = primaryController
        if (ctrl != null) {
            ctrl.transportControls.skipToPrevious()
        } else {
            MediaAndConnectivityHelper.dispatchMediaKey(appContext, KeyEvent.KEYCODE_MEDIA_PREVIOUS)
        }
    }

    fun seekTo(positionMs: Long) {
        primaryController?.transportControls?.seekTo(positionMs.coerceAtLeast(0L))
    }

    private fun updateControllers(controllers: List<MediaController>) {
        // Ignore our own Media3 session if external player sessions exist or filter self for external view
        val externalControllers = controllers.filter { it.packageName != appContext.packageName }
        activeControllers = externalControllers

        val picked = externalControllers.firstOrNull { it.packageName == preferredPackageName }
            ?: externalControllers.firstOrNull { it.playbackState?.state == PlaybackState.STATE_PLAYING }
            ?: externalControllers.firstOrNull()

        if (primaryController?.sessionToken != picked?.sessionToken) {
            primaryController?.unregisterCallback(controllerCallback)
            primaryController = picked
            primaryController?.registerCallback(controllerCallback, mainHandler)
        }
        emitCurrentControllerState()
    }

    private fun emitCurrentControllerState() {
        val granted = hasNotificationListenerAccess()
        val sessions = activeControllers.map { ctrl ->
            MediaSessionInfo(
                packageName = ctrl.packageName,
                appLabel = resolveAppLabel(ctrl.packageName),
                isPlaying = ctrl.playbackState?.state == PlaybackState.STATE_PLAYING
            )
        }

        val ctrl = primaryController
        if (ctrl == null) {
            _snapshot.value = ExternalMediaSnapshot(
                hasNotificationAccess = granted,
                sessions = sessions
            )
            return
        }

        val meta = ctrl.metadata
        val playback = ctrl.playbackState
        val title = meta?.getString(MediaMetadata.METADATA_KEY_TITLE)
            ?: meta?.getString(MediaMetadata.METADATA_KEY_DISPLAY_TITLE)
            ?: ""
        val artist = meta?.getString(MediaMetadata.METADATA_KEY_ARTIST)
            ?: meta?.getString(MediaMetadata.METADATA_KEY_ALBUM_ARTIST)
            ?: meta?.getString(MediaMetadata.METADATA_KEY_DISPLAY_SUBTITLE)
            ?: ""
        val album = meta?.getString(MediaMetadata.METADATA_KEY_ALBUM) ?: ""
        val art = meta?.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART)
            ?: meta?.getBitmap(MediaMetadata.METADATA_KEY_ART)
            ?: meta?.getBitmap(MediaMetadata.METADATA_KEY_DISPLAY_ICON)
        val duration = meta?.getLong(MediaMetadata.METADATA_KEY_DURATION)?.coerceAtLeast(0L) ?: 0L
        val pos = playback?.position?.coerceAtLeast(0L) ?: 0L
        val playing = playback?.state == PlaybackState.STATE_PLAYING ||
            playback?.state == PlaybackState.STATE_BUFFERING

        _snapshot.value = ExternalMediaSnapshot(
            hasNotificationAccess = granted,
            activePackageName = ctrl.packageName,
            appLabel = resolveAppLabel(ctrl.packageName),
            title = title,
            artist = artist,
            album = album,
            albumArt = art,
            isPlaying = playing,
            positionMs = pos,
            durationMs = duration,
            sessions = sessions
        )
    }

    private fun resolveAppLabel(pkg: String): String {
        return when (pkg) {
            "com.spotify.music" -> "Spotify"
            "com.google.android.apps.youtube.music" -> "YouTube Music"
            "com.google.android.youtube" -> "YouTube"
            "com.apple.android.music" -> "Apple Music"
            "com.amazon.mp3" -> "Amazon Music"
            "com.soundcloud.android" -> "SoundCloud"
            "tunein.player" -> "TuneIn"
            "org.videolan.vlc" -> "VLC"
            else -> try {
                val pm = appContext.packageManager
                val appInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    pm.getApplicationInfo(pkg, PackageManager.ApplicationInfoFlags.of(0))
                } else {
                    @Suppress("DEPRECATION")
                    pm.getApplicationInfo(pkg, 0)
                }
                pm.getApplicationLabel(appInfo).toString()
            } catch (_: Throwable) {
                pkg.substringAfterLast('.')
            }
        }
    }
}
