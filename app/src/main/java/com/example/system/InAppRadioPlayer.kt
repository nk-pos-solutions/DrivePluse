package com.example.system

import android.content.Context
import androidx.annotation.OptIn
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.MimeTypes
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.session.MediaSession
import com.example.data.model.RadioStation
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

data class InAppRadioState(
    val activeStation: RadioStation? = null,
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val nowPlayingTitle: String? = null,
    val errorMessage: String? = null
)

private data class ResolvedStream(
    val url: String,
    val mimeType: String?
)

class InAppRadioPlayer(
    context: Context
) {
    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var resolveJob: Job? = null
    private var exoPlayer: ExoPlayer? = null
    private var mediaSession: MediaSession? = null

    private val _state = MutableStateFlow(InAppRadioState())
    val state: StateFlow<InAppRadioState> = _state.asStateFlow()

    private val playerListener = object : Player.Listener {
        override fun onIsPlayingChanged(isPlaying: Boolean) {
            _state.value = _state.value.copy(isPlaying = isPlaying)
        }

        override fun onPlaybackStateChanged(playbackState: Int) {
            _state.value = _state.value.copy(
                isBuffering = playbackState == Player.STATE_BUFFERING,
                isPlaying = exoPlayer?.isPlaying == true
            )
        }

        override fun onMediaMetadataChanged(mediaMetadata: MediaMetadata) {
            val icy = mediaMetadata.title?.toString()?.takeIf { it.isNotBlank() }
            _state.value = _state.value.copy(nowPlayingTitle = icy)
        }

        override fun onPlayerError(error: PlaybackException) {
            _state.value = _state.value.copy(
                isPlaying = false,
                isBuffering = false,
                errorMessage = "Stream unavailable for ${_state.value.activeStation?.name ?: "station"}. Select another station."
            )
        }
    }

    @OptIn(UnstableApi::class)
    private fun ensurePlayer(): ExoPlayer {
        val existing = exoPlayer
        if (existing != null) return existing

        val httpDataSourceFactory = DefaultHttpDataSource.Factory()
            .setUserAgent(USER_AGENT)
            .setAllowCrossProtocolRedirects(true)
            .setConnectTimeoutMs(8000)
            .setReadTimeoutMs(8000)

        val mediaSourceFactory = DefaultMediaSourceFactory(appContext)
            .setDataSourceFactory(httpDataSourceFactory)

        val audioAttrs = AudioAttributes.Builder()
            .setUsage(C.USAGE_MEDIA)
            .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
            .build()

        val created = ExoPlayer.Builder(appContext)
            .setMediaSourceFactory(mediaSourceFactory)
            .setAudioAttributes(audioAttrs, true)
            .setHandleAudioBecomingNoisy(true)
            .build()
            .apply {
                addListener(playerListener)
            }
        exoPlayer = created
        mediaSession = MediaSession.Builder(appContext, created)
            .setId("DrivePulseRadioSession")
            .build()
        return created
    }

    fun playStation(station: RadioStation) {
        resolveJob?.cancel()
        _state.value = InAppRadioState(
            activeStation = station,
            isPlaying = true,
            isBuffering = true,
            nowPlayingTitle = null,
            errorMessage = null
        )

        resolveJob = scope.launch {
            val resolved = withContext(Dispatchers.IO) {
                resolveStream(station.streamUrl)
            }
            if (resolved == null) {
                _state.value = _state.value.copy(
                    isPlaying = false,
                    isBuffering = false,
                    errorMessage = "Stream offline for ${station.name}. Try another station."
                )
                return@launch
            }

            val player = ensurePlayer()
            val metadata = MediaMetadata.Builder()
                .setTitle(station.name)
                .setArtist(station.tags.ifBlank { "Live Car Radio" })
                .build()

            val itemBuilder = MediaItem.Builder()
                .setUri(resolved.url)
                .setMediaMetadata(metadata)
            if (resolved.mimeType != null) {
                itemBuilder.setMimeType(resolved.mimeType)
            }

            player.setMediaItem(itemBuilder.build())
            player.prepare()
            player.playWhenReady = true
        }
    }

    fun togglePlayPause() {
        val player = exoPlayer ?: return
        if (player.isPlaying) {
            player.pause()
        } else {
            player.play()
        }
    }

    fun pause() {
        resolveJob?.cancel()
        exoPlayer?.pause()
    }

    fun stopAndClear() {
        resolveJob?.cancel()
        exoPlayer?.stop()
        _state.value = InAppRadioState()
    }

    fun release() {
        resolveJob?.cancel()
        scope.cancel()
        mediaSession?.release()
        mediaSession = null
        exoPlayer?.removeListener(playerListener)
        exoPlayer?.release()
        exoPlayer = null
    }

    private fun resolveStream(initialUrl: String, depth: Int = 0): ResolvedStream? {
        if (depth > 3) return null

        var currentUrl = initialUrl
        var contentType = ""
        var conn: HttpURLConnection? = null
        try {
            // Follow redirects manually (including cross-protocol https <-> http)
            for (hop in 0 until 5) {
                conn?.disconnect()
                val connection = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                    instanceFollowRedirects = false
                    connectTimeout = 6000
                    readTimeout = 6000
                    requestMethod = "GET"
                    setRequestProperty("User-Agent", USER_AGENT)
                    setRequestProperty("Icy-MetaData", "1")
                }
                conn = connection
                val code = connection.responseCode
                if (code in 300..399) {
                    val location = connection.getHeaderField("Location")?.trim()
                    if (!location.isNullOrEmpty()) {
                        currentUrl = URL(URL(currentUrl), location).toString()
                        continue
                    }
                }
                contentType = connection.contentType?.lowercase()?.substringBefore(";")?.trim().orEmpty()
                if (code >= 400) return null
                if (contentType == "text/html" || contentType == "application/xhtml+xml") {
                    return null
                }

                val currentLower = currentUrl.lowercase().substringBefore("?")
                val isPlaylistMime = contentType in setOf(
                    "audio/x-scpls",
                    "application/pls+xml",
                    "audio/mpegurl",
                    "audio/x-mpegurl",
                    "application/vnd.apple.mpegurl",
                    "application/x-mpegurl",
                    "text/plain"
                )
                val isPlaylistExt = currentLower.endsWith(".pls") ||
                    currentLower.endsWith(".m3u") ||
                    currentLower.endsWith(".m3u8") ||
                    currentLower.endsWith(".xspf")

                if (isPlaylistMime || isPlaylistExt) {
                    val snippet = connection.inputStream.bufferedReader().use { reader ->
                        val buf = CharArray(4096)
                        val count = reader.read(buf)
                        if (count > 0) String(buf, 0, count) else ""
                    }
                    if (snippet.contains("#EXT-X-", ignoreCase = true) || currentLower.endsWith(".m3u8")) {
                        return ResolvedStream(currentUrl, MimeTypes.APPLICATION_M3U8)
                    }
                    val extracted = extractUrlFromPlaylist(snippet)
                    if (!extracted.isNullOrBlank() && extracted != currentUrl) {
                        return resolveStream(extracted, depth + 1)
                    }
                    return null
                }
                break
            }
        } catch (_: Exception) {
            // Fall back to direct URL if network probe timed out on streaming socket
            return ResolvedStream(currentUrl, inferMimeTypeFromUrl(currentUrl))
        } finally {
            conn?.disconnect()
        }

        val mime = inferMimeType(contentType, currentUrl)
        return ResolvedStream(currentUrl, mime)
    }

    private fun extractUrlFromPlaylist(body: String): String? {
        val lines = body.lineSequence().map { it.trim() }.filter { it.isNotEmpty() }
        for (line in lines) {
            if (line.startsWith("File", ignoreCase = true) && line.contains("=")) {
                val candidate = line.substringAfter("=").trim()
                if (candidate.startsWith("http")) return candidate
            }
        }
        for (line in lines) {
            if (!line.startsWith("#") && line.startsWith("http")) {
                return line
            }
        }
        val regex = Regex("https?://[^\\s\"'<>]+")
        return regex.find(body)?.value
    }

    private fun inferMimeType(contentType: String, url: String): String? {
        return when {
            contentType.contains("mpegurl") -> MimeTypes.APPLICATION_M3U8
            contentType == "audio/mpeg" || contentType == "audio/mp3" -> MimeTypes.AUDIO_MPEG
            contentType == "audio/aac" || contentType == "audio/aacp" || contentType == "audio/mp4" -> MimeTypes.AUDIO_AAC
            contentType == "audio/ogg" || contentType == "application/ogg" -> MimeTypes.AUDIO_OGG
            contentType == "audio/flac" -> MimeTypes.AUDIO_FLAC
            contentType == "audio/wav" || contentType == "audio/x-wav" -> MimeTypes.AUDIO_WAV
            else -> inferMimeTypeFromUrl(url)
        }
    }

    private fun inferMimeTypeFromUrl(url: String): String? {
        val lower = url.lowercase().substringBefore("?")
        return when {
            lower.endsWith(".m3u8") -> MimeTypes.APPLICATION_M3U8
            lower.endsWith(".mp3") -> MimeTypes.AUDIO_MPEG
            lower.endsWith(".aac") || lower.endsWith(".aacp") -> MimeTypes.AUDIO_AAC
            lower.endsWith(".ogg") || lower.endsWith(".oga") || lower.endsWith(".opus") -> MimeTypes.AUDIO_OGG
            lower.endsWith(".flac") -> MimeTypes.AUDIO_FLAC
            else -> null
        }
    }

    companion object {
        private const val USER_AGENT = "DrivePulseVehicleInfotainment/1.0"
    }
}
