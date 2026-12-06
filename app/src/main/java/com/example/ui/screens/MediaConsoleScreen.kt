package com.example.ui.screens

import android.media.AudioManager
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Radio
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.VolumeDown
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.model.CarAppCategory
import com.example.data.model.InAppPortalService
import com.example.data.model.InstalledCarApp
import com.example.data.model.RadioStation
import com.example.data.model.UnifiedMediaState
import com.example.system.MediaAndConnectivityHelper
import com.example.ui.theme.EmeraldEco
import com.example.ui.theme.LocalCockpitLookSpec
import com.example.ui.theme.LocalCockpitViewportSpec
import java.util.Locale

private val RadioGenres = listOf(
    "top" to "Top Hits",
    "pop" to "Pop",
    "chill" to "Chill",
    "rock" to "Rock",
    "jazz" to "Jazz",
    "electronic" to "Electronic",
    "news" to "News"
)

@Composable
fun MediaConsoleScreen(
    mediaState: UnifiedMediaState,
    radioStations: List<RadioStation>,
    selectedRadioTag: String,
    isLoadingRadio: Boolean,
    installedCarApps: List<InstalledCarApp>,
    onOpenPortalService: (InAppPortalService, String) -> Unit = { _, _ -> },
    onPlayPause: () -> Unit,
    onSkipNext: () -> Unit,
    onSkipPrevious: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onSelectSessionPackage: (String) -> Unit,
    onSelectRadioGenre: (String) -> Unit,
    onSearchRadio: (String) -> Unit,
    onPlayRadioStation: (RadioStation) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var musicQuery by remember { mutableStateOf("") }
    var showMediaSyncInfoDialog by remember { mutableStateOf(false) }
    var volumeFraction by remember {
        mutableFloatStateOf(MediaAndConnectivityHelper.getMusicVolumeNormalized(context))
    }

    val audioApps = remember(installedCarApps) {
        installedCarApps.filter { it.category == CarAppCategory.MEDIA }
    }

    val viewport = LocalCockpitViewportSpec.current

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        if (viewport.isLandscapeSplit) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(
                        horizontal = viewport.horizontalPadding,
                        vertical = if (viewport.isTightHeight) 3.dp else 6.dp
                    ),
                horizontalArrangement = Arrangement.spacedBy(viewport.panelSpacing)
            ) {
                // Left Pane: Unified Now Playing Deck + In-App Spotify/YT Music/YouTube Search
                Column(
                    modifier = Modifier
                        .weight(0.46f)
                        .fillMaxHeight()
                        .let { base ->
                            if (viewport.isTightHeight) base.verticalScroll(rememberScrollState()) else base
                        },
                    verticalArrangement = Arrangement.spacedBy(if (viewport.isTightHeight) 8.dp else 12.dp)
                ) {
                    NowPlayingDeckCard(
                        mediaState = mediaState,
                        volumeFraction = volumeFraction,
                        compactMode = viewport.isTightHeight || viewport.isCompactWidth,
                        onVolumeChange = {
                            volumeFraction = it
                            MediaAndConnectivityHelper.setMusicVolumeNormalized(context, it)
                        },
                        onVolumeStep = { dir ->
                            MediaAndConnectivityHelper.adjustMusicVolumeStep(context, dir)
                            volumeFraction = MediaAndConnectivityHelper.getMusicVolumeNormalized(context)
                        },
                        onPlayPause = onPlayPause,
                        onSkipPrev = onSkipPrevious,
                        onSkipNext = onSkipNext,
                        onSeekTo = onSeekTo,
                        onSelectSession = onSelectSessionPackage,
                        onRequestMediaSync = { showMediaSyncInfoDialog = true },
                        modifier = if (viewport.isTightHeight) Modifier.fillMaxWidth() else Modifier.weight(1f)
                    )

                    MediaQuickSearchCard(
                        query = musicQuery,
                        onQueryChange = { musicQuery = it.take(100) },
                        onPlaySpotify = {
                            onOpenPortalService(InAppPortalService.SPOTIFY, musicQuery)
                        },
                        onPlayYouTubeMusic = {
                            onOpenPortalService(InAppPortalService.YOUTUBE_MUSIC, musicQuery)
                        },
                        onSearchYouTube = {
                            onOpenPortalService(InAppPortalService.YOUTUBE, musicQuery)
                        },
                        onSearchCarRadio = { onSearchRadio(musicQuery) }
                    )
                }

                // Right Pane: In-App Audio Portal Strip + Live In-Car Radio Browser
                Column(
                    modifier = Modifier
                        .weight(0.54f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(if (viewport.isTightHeight) 6.dp else 10.dp)
                ) {
                    ConnectedMediaAppsStrip(
                        apps = audioApps,
                        onAppClick = { app ->
                            val portalService = mapMediaAppToPortalService(app.packageName, app.label)
                            if (portalService != null) {
                                onOpenPortalService(portalService, musicQuery)
                            } else {
                                onSearchRadio(musicQuery)
                                onShowMessage("${app.label}: playing inside ORYNTIQ In-Car Radio")
                            }
                        }
                    )

                    RadioBrowserCard(
                        stations = radioStations,
                        selectedTag = selectedRadioTag,
                        isLoading = isLoadingRadio,
                        activeStationUuid = mediaState.activeRadioStation?.stationUuid,
                        isPlayingRadio = mediaState.isInAppRadio && mediaState.isPlaying,
                        onSelectGenre = onSelectRadioGenre,
                        onRefresh = { onSelectRadioGenre(selectedRadioTag) },
                        onPlayStation = onPlayRadioStation,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    NowPlayingDeckCard(
                        mediaState = mediaState,
                        volumeFraction = volumeFraction,
                        onVolumeChange = {
                            volumeFraction = it
                            MediaAndConnectivityHelper.setMusicVolumeNormalized(context, it)
                        },
                        onVolumeStep = { dir ->
                            MediaAndConnectivityHelper.adjustMusicVolumeStep(context, dir)
                            volumeFraction = MediaAndConnectivityHelper.getMusicVolumeNormalized(context)
                        },
                        onPlayPause = onPlayPause,
                        onSkipPrev = onSkipPrevious,
                        onSkipNext = onSkipNext,
                        onSeekTo = onSeekTo,
                        onSelectSession = onSelectSessionPackage,
                        onRequestMediaSync = { showMediaSyncInfoDialog = true }
                    )
                }
                item {
                    MediaQuickSearchCard(
                        query = musicQuery,
                        onQueryChange = { musicQuery = it.take(100) },
                        onPlaySpotify = {
                            onOpenPortalService(InAppPortalService.SPOTIFY, musicQuery)
                        },
                        onPlayYouTubeMusic = {
                            onOpenPortalService(InAppPortalService.YOUTUBE_MUSIC, musicQuery)
                        },
                        onSearchYouTube = {
                            onOpenPortalService(InAppPortalService.YOUTUBE, musicQuery)
                        },
                        onSearchCarRadio = { onSearchRadio(musicQuery) }
                    )
                }
                items(radioStations.take(12), key = { it.stationUuid }) { station ->
                    RadioStationRow(
                        station = station,
                        isActive = mediaState.activeRadioStation?.stationUuid == station.stationUuid,
                        isPlaying = mediaState.isInAppRadio && mediaState.isPlaying,
                        onClick = { onPlayRadioStation(station) }
                    )
                }
            }
        }
    }

    if (showMediaSyncInfoDialog) {
        AlertDialog(
            onDismissRequest = { showMediaSyncInfoDialog = false },
            title = { Text("In-App Streaming & Media Deck") },
            text = {
                Text(
                    "Spotify, YouTube Music, YouTube, Apple Music, SoundCloud, and Live FM Radio all stream directly inside ORYNTIQ ONE so your cockpit dashboard stays active without switching apps."
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showMediaSyncInfoDialog = false
                    onOpenPortalService(InAppPortalService.SPOTIFY, musicQuery)
                }) {
                    Text("Open Spotify In-App")
                }
            },
            dismissButton = {
                TextButton(onClick = { showMediaSyncInfoDialog = false }) {
                    Text("Close")
                }
            }
        )
    }
}

private fun mapMediaAppToPortalService(packageName: String?, label: String): InAppPortalService? =
    when (packageName) {
        "com.spotify.music" -> InAppPortalService.SPOTIFY
        "com.google.android.apps.youtube.music" -> InAppPortalService.YOUTUBE_MUSIC
        "com.google.android.youtube" -> InAppPortalService.YOUTUBE
        "com.apple.android.music" -> InAppPortalService.APPLE_MUSIC
        "com.soundcloud.android" -> InAppPortalService.SOUNDCLOUD
        "tunein.player" -> InAppPortalService.TUNEIN
        "com.amazon.mp3" -> InAppPortalService.AMAZON_MUSIC
        else -> when {
            label.contains("Spotify", ignoreCase = true) -> InAppPortalService.SPOTIFY
            label.contains("YouTube Music", ignoreCase = true) -> InAppPortalService.YOUTUBE_MUSIC
            label.contains("YouTube", ignoreCase = true) -> InAppPortalService.YOUTUBE
            label.contains("Apple", ignoreCase = true) -> InAppPortalService.APPLE_MUSIC
            label.contains("SoundCloud", ignoreCase = true) -> InAppPortalService.SOUNDCLOUD
            label.contains("TuneIn", ignoreCase = true) -> InAppPortalService.TUNEIN
            label.contains("Amazon", ignoreCase = true) -> InAppPortalService.AMAZON_MUSIC
            else -> null
        }
    }

@Composable
private fun NowPlayingDeckCard(
    mediaState: UnifiedMediaState,
    volumeFraction: Float,
    compactMode: Boolean = false,
    onVolumeChange: (Float) -> Unit,
    onVolumeStep: (Int) -> Unit,
    onPlayPause: () -> Unit,
    onSkipPrev: () -> Unit,
    onSkipNext: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onSelectSession: (String) -> Unit,
    onRequestMediaSync: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lookSpec = LocalCockpitLookSpec.current
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        shape = RoundedCornerShape(lookSpec.cardCornerRadius),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = lookSpec.cardBorderAlpha)),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(if (compactMode) 12.dp else 16.dp),
            verticalArrangement = Arrangement.spacedBy(if (compactMode) 8.dp else 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(if (compactMode) 10.dp else 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.size(if (compactMode) 52.dp else 68.dp)
                ) {
                    when {
                        mediaState.albumArt != null -> Image(
                            bitmap = mediaState.albumArt.asImageBitmap(),
                            contentDescription = "Album Art",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        !mediaState.artworkUrl.isNullOrBlank() -> AsyncImage(
                            model = mediaState.artworkUrl,
                            contentDescription = "Station Artwork",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        else -> Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (mediaState.isInAppRadio) Icons.Rounded.Radio else Icons.Rounded.MusicNote,
                                contentDescription = "Media",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = mediaState.sourceAppLabel.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        if (mediaState.isBuffering) {
                            CircularProgressIndicator(modifier = Modifier.size(12.dp), strokeWidth = 2.dp)
                        }
                    }
                    Text(
                        text = mediaState.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = mediaState.artist,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (mediaState.activeSessions.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    mediaState.activeSessions.forEach { session ->
                        FilterChip(
                            selected = mediaState.activeSourcePackage == session.packageName && !mediaState.isInAppRadio,
                            onClick = { onSelectSession(session.packageName) },
                            label = { Text(session.appLabel) }
                        )
                    }
                }
            } else if (!mediaState.hasNotificationAccess) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onRequestMediaSync)
                        .testTag("enable_media_sync_banner")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            Icons.Rounded.Link,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Tap to sync live Spotify & YouTube Music titles",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            if (mediaState.durationMs > 0L && !mediaState.isInAppRadio) {
                Column {
                    Slider(
                        value = mediaState.positionMs.coerceIn(0L, mediaState.durationMs).toFloat(),
                        onValueChange = { onSeekTo(it.toLong()) },
                        valueRange = 0f..mediaState.durationMs.toFloat()
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(formatMillis(mediaState.positionMs), style = MaterialTheme.typography.labelSmall)
                        Text(formatMillis(mediaState.durationMs), style = MaterialTheme.typography.labelSmall)
                    }
                }
            }

            if (!mediaState.playerError.isNullOrBlank()) {
                Text(
                    text = mediaState.playerError,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onSkipPrev, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Rounded.SkipPrevious, contentDescription = "Previous", modifier = Modifier.size(30.dp))
                }
                Surface(
                    color = MaterialTheme.colorScheme.primary,
                    shape = CircleShape,
                    modifier = Modifier
                        .size(58.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onPlayPause)
                        .testTag("media_play_pause_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (mediaState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = "Play / Pause",
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }
                IconButton(onClick = onSkipNext, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Rounded.SkipNext, contentDescription = "Next", modifier = Modifier.size(30.dp))
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(onClick = { onVolumeStep(AudioManager.ADJUST_LOWER) }) {
                    Icon(Icons.Rounded.VolumeDown, contentDescription = "Volume Down")
                }
                Slider(
                    value = volumeFraction,
                    onValueChange = onVolumeChange,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = { onVolumeStep(AudioManager.ADJUST_RAISE) }) {
                    Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "Volume Up")
                }
            }
        }
    }
}

@Composable
private fun MediaQuickSearchCard(
    query: String,
    onQueryChange: (String) -> Unit,
    onPlaySpotify: () -> Unit,
    onPlayYouTubeMusic: () -> Unit,
    onSearchYouTube: () -> Unit,
    onSearchCarRadio: () -> Unit
) {
    val lookSpec = LocalCockpitLookSpec.current
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        shape = RoundedCornerShape(lookSpec.cardCornerRadius),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = lookSpec.cardBorderAlpha)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                placeholder = { Text("Search song, artist, playlist or radio...") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { onSearchCarRadio() }),
                shape = RoundedCornerShape(lookSpec.buttonCornerRadius),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("media_search_input")
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilledTonalButton(
                    onClick = onPlaySpotify,
                    shape = RoundedCornerShape(lookSpec.buttonCornerRadius),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                    modifier = Modifier.height(40.dp).testTag("media_quick_spotify_button")
                ) {
                    Icon(Icons.Rounded.MusicNote, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Spotify", maxLines = 1)
                }
                FilledTonalButton(
                    onClick = onPlayYouTubeMusic,
                    shape = RoundedCornerShape(lookSpec.buttonCornerRadius),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                    modifier = Modifier.height(40.dp).testTag("media_quick_yt_music_button")
                ) {
                    Icon(Icons.Rounded.PlayCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("YT Music", maxLines = 1)
                }
                OutlinedButton(
                    onClick = onSearchYouTube,
                    shape = RoundedCornerShape(lookSpec.buttonCornerRadius),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                    modifier = Modifier.height(40.dp).testTag("media_quick_youtube_button")
                ) {
                    Text("YouTube", maxLines = 1)
                }
                OutlinedButton(
                    onClick = onSearchCarRadio,
                    shape = RoundedCornerShape(lookSpec.buttonCornerRadius),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                    modifier = Modifier.height(40.dp).testTag("media_quick_radio_button")
                ) {
                    Text("Car Radio", maxLines = 1)
                }
            }
        }
    }
}

@Composable
private fun ConnectedMediaAppsStrip(
    apps: List<InstalledCarApp>,
    onAppClick: (InstalledCarApp) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        apps.forEach { app ->
            Surface(
                color = if (app.isInstalled) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                else MaterialTheme.colorScheme.surfaceContainer,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(
                    1.dp,
                    if (app.isInstalled) MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                    else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                ),
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { onAppClick(app) }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MusicNote,
                        contentDescription = null,
                        tint = if (app.isInstalled) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = app.label,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (app.isInstalled) {
                        Text(
                            text = "•",
                            style = MaterialTheme.typography.labelLarge,
                            color = EmeraldEco
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RadioBrowserCard(
    stations: List<RadioStation>,
    selectedTag: String,
    isLoading: Boolean,
    activeStationUuid: String?,
    isPlayingRadio: Boolean,
    onSelectGenre: (String) -> Unit,
    onRefresh: () -> Unit,
    onPlayStation: (RadioStation) -> Unit,
    modifier: Modifier = Modifier
) {
    val lookSpec = LocalCockpitLookSpec.current
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        shape = RoundedCornerShape(lookSpec.cardCornerRadius),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = lookSpec.cardBorderAlpha)),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.Radio, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text("In-Car Live Radio", style = MaterialTheme.typography.titleLarge)
                }
                IconButton(onClick = onRefresh) {
                    if (isLoading) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Refresh Stations")
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                RadioGenres.forEach { (tag, label) ->
                    FilterChip(
                        selected = selectedTag == tag,
                        onClick = { onSelectGenre(tag) },
                        label = { Text(label) }
                    )
                }
            }

            if (stations.isEmpty() && !isLoading) {
                Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text(
                        text = "Connect to Wi-Fi or cellular data to load live FM radio streams.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(stations, key = { it.stationUuid }) { station ->
                        RadioStationRow(
                            station = station,
                            isActive = activeStationUuid == station.stationUuid,
                            isPlaying = isPlayingRadio,
                            onClick = { onPlayStation(station) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RadioStationRow(
    station: RadioStation,
    isActive: Boolean,
    isPlaying: Boolean,
    onClick: () -> Unit
) {
    Surface(
        color = if (isActive) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
        else MaterialTheme.colorScheme.surfaceContainerHigh,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(
            1.dp,
            if (isActive) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.size(40.dp)
            ) {
                if (!station.faviconUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = station.faviconUrl,
                        contentDescription = station.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Radio, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    }
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = station.name,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = listOfNotNull(
                        station.country.takeIf { it.isNotBlank() },
                        station.tags.takeIf { it.isNotBlank() },
                        station.bitrate.takeIf { it > 0 }?.let { "${it}k" }
                    ).joinToString(" • ").ifBlank { "Live FM Stream" },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                imageVector = if (isActive && isPlaying) Icons.Rounded.GraphicEq else Icons.Rounded.PlayArrow,
                contentDescription = "Play Station",
                tint = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private fun formatMillis(ms: Long): String {
    val totalSec = (ms / 1000L).coerceAtLeast(0L)
    val min = totalSec / 60L
    val sec = totalSec % 60L
    return String.format(Locale.US, "%d:%02d", min, sec)
}
