package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.LocalGasStation
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Navigation
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Radio
import androidx.compose.material.icons.rounded.Route
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.CarAppCategory
import com.example.data.model.ConnectivityStatus
import com.example.data.model.InAppPortalService
import com.example.data.model.InstalledCarApp
import com.example.ui.components.OryntiqMenuIcon
import com.example.ui.components.OryntiqNavIconType
import com.example.ui.theme.EmeraldEco
import com.example.ui.theme.LocalCockpitViewportSpec

private data class HeadUnitTile(
    val id: String,
    val title: String,
    val subtitle: String,
    val category: CarAppCategory,
    val icon: ImageVector,
    val customMenuIcon: OryntiqNavIconType? = null,
    val badgeText: String?,
    val badgePositive: Boolean,
    val onClick: () -> Unit
)

@Composable
fun AppsLauncherScreen(
    installedCarApps: List<InstalledCarApp>,
    hasMediaSyncAccess: Boolean,
    connectivity: ConnectivityStatus = ConnectivityStatus(),
    onOpenNavigation: () -> Unit,
    onOpenFuel: () -> Unit,
    onOpenTrips: () -> Unit,
    onOpenMedia: () -> Unit,
    onOpenPhone: () -> Unit = {},
    onOpenPortalService: (InAppPortalService, String) -> Unit = { _, _ -> },
    onOpenSettings: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedCategory by remember { mutableStateOf<CarAppCategory?>(null) }
    var statusDialogTitle by remember { mutableStateOf<String?>(null) }
    var statusDialogBody by remember { mutableStateOf<String?>(null) }

    val allTiles = remember(installedCarApps, hasMediaSyncAccess, connectivity) {
        val builtIn = listOf(
            HeadUnitTile(
                id = "builtin_nav",
                title = "ORYNTIQ Map",
                subtitle = "Live Map & Turn-by-Turn",
                category = CarAppCategory.NAVIGATION,
                icon = Icons.Rounded.Navigation,
                customMenuIcon = OryntiqNavIconType.NAVIGATION,
                badgeText = "In-App",
                badgePositive = true,
                onClick = onOpenNavigation
            ),
            HeadUnitTile(
                id = "builtin_fuel",
                title = "Fuel Telemetry",
                subtitle = "Range, Tank & Logs",
                category = CarAppCategory.SYSTEM,
                icon = Icons.Rounded.LocalGasStation,
                customMenuIcon = OryntiqNavIconType.FUEL,
                badgeText = "In-App",
                badgePositive = true,
                onClick = onOpenFuel
            ),
            HeadUnitTile(
                id = "builtin_trips",
                title = "Trip Statistics",
                subtitle = "Distance, Speed & Burn",
                category = CarAppCategory.SYSTEM,
                icon = Icons.Rounded.Route,
                customMenuIcon = OryntiqNavIconType.TRIPS,
                badgeText = "In-App",
                badgePositive = true,
                onClick = onOpenTrips
            ),
            HeadUnitTile(
                id = "builtin_radio",
                title = "Media & Radio",
                subtitle = "Live FM + Streaming Deck",
                category = CarAppCategory.MEDIA,
                icon = Icons.Rounded.Radio,
                customMenuIcon = OryntiqNavIconType.MEDIA,
                badgeText = "In-App",
                badgePositive = true,
                onClick = onOpenMedia
            )
        )

        val inAppServiceTiles = installedCarApps.map { app ->
            val icon = when (app.packageName) {
                "com.google.android.apps.maps", "net.osmand" -> Icons.Rounded.Map
                "com.waze" -> Icons.Rounded.DirectionsCar
                "com.android.youtube", "com.google.android.youtube", "com.google.android.apps.youtube.music" -> Icons.Rounded.PlayCircle
                else -> Icons.Rounded.MusicNote
            }
            val portalService = when (app.packageName) {
                "com.spotify.music" -> InAppPortalService.SPOTIFY
                "com.google.android.apps.youtube.music" -> InAppPortalService.YOUTUBE_MUSIC
                "com.google.android.youtube" -> InAppPortalService.YOUTUBE
                "com.apple.android.music" -> InAppPortalService.APPLE_MUSIC
                "com.soundcloud.android" -> InAppPortalService.SOUNDCLOUD
                "tunein.player" -> InAppPortalService.TUNEIN
                "com.amazon.mp3" -> InAppPortalService.AMAZON_MUSIC
                else -> null
            }
            HeadUnitTile(
                id = app.id,
                title = app.label,
                subtitle = app.subtitle,
                category = app.category,
                icon = icon,
                badgeText = "In-App",
                badgePositive = true,
                onClick = {
                    when {
                        app.category == CarAppCategory.NAVIGATION -> onOpenNavigation()
                        portalService != null -> onOpenPortalService(portalService, "")
                        else -> onOpenMedia()
                    }
                }
            )
        }

        val commAndSystem = listOf(
            HeadUnitTile(
                id = "sys_phone",
                title = "Phone Dialer",
                subtitle = "In-App Hands-Free Calls",
                category = CarAppCategory.COMMUNICATION,
                icon = Icons.Rounded.Phone,
                customMenuIcon = OryntiqNavIconType.PHONE,
                badgeText = "In-App",
                badgePositive = true,
                onClick = onOpenPhone
            ),
            HeadUnitTile(
                id = "sys_browser",
                title = "Web Browser",
                subtitle = "Embedded In-Dash Browser",
                category = CarAppCategory.COMMUNICATION,
                icon = Icons.Rounded.Public,
                badgeText = "In-App",
                badgePositive = true,
                onClick = { onOpenPortalService(InAppPortalService.BROWSER, "") }
            ),
            HeadUnitTile(
                id = "sys_home_launcher",
                title = "Cockpit Launcher Mode",
                subtitle = "ORYNTIQ ONE Persistent Shell",
                category = CarAppCategory.SYSTEM,
                icon = Icons.Rounded.Home,
                badgeText = "Active",
                badgePositive = true,
                onClick = {
                    statusDialogTitle = "ORYNTIQ ONE Launcher Active"
                    statusDialogBody = "All navigation, streaming media, phone calling, and browser windows run directly inside ORYNTIQ ONE without leaving the cockpit."
                }
            ),
            HeadUnitTile(
                id = "sys_media_sync",
                title = "Spotify/YT Streaming",
                subtitle = "Open Embedded Audio Deck",
                category = CarAppCategory.SYSTEM,
                icon = Icons.Rounded.Link,
                badgeText = "In-App",
                badgePositive = true,
                onClick = { onOpenPortalService(InAppPortalService.SPOTIFY, "") }
            ),
            HeadUnitTile(
                id = "sys_bluetooth",
                title = "Car Audio & Bluetooth",
                subtitle = "Audio Output Bridge Ready",
                category = CarAppCategory.SYSTEM,
                icon = Icons.Rounded.Bluetooth,
                badgeText = "Ready",
                badgePositive = true,
                onClick = {
                    statusDialogTitle = "In-Car Audio & Bluetooth Status"
                    statusDialogBody = "In-app media deck, DTMF phone calls, and voice feedback route automatically through your active vehicle audio connection."
                }
            ),
            HeadUnitTile(
                id = "sys_wifi",
                title = "Wi-Fi & Cellular Link",
                subtitle = if (connectivity.wifiConnected) "Wi-Fi Online" else if (connectivity.cellularConnected) "Cellular Online" else "Offline Cache Active",
                category = CarAppCategory.SYSTEM,
                icon = Icons.Rounded.Wifi,
                badgeText = if (connectivity.wifiConnected || connectivity.cellularConnected) "Online" else "Offline",
                badgePositive = connectivity.wifiConnected || connectivity.cellularConnected,
                onClick = {
                    statusDialogTitle = "Network Telemetry"
                    statusDialogBody = "Wi-Fi: ${if (connectivity.wifiConnected) "Connected" else "Disconnected"} • Cellular: ${if (connectivity.cellularConnected) "Connected" else "Offline"}. Maps, radio, and embedded browser share this live connection."
                }
            ),
            HeadUnitTile(
                id = "sys_settings",
                title = "Cockpit Settings",
                subtitle = "Looks, Vehicle & Units",
                category = CarAppCategory.SYSTEM,
                icon = Icons.Rounded.Settings,
                customMenuIcon = OryntiqNavIconType.SETTINGS,
                badgeText = "In-App",
                badgePositive = true,
                onClick = onOpenSettings
            )
        )

        builtIn + inAppServiceTiles + commAndSystem
    }

    val filteredTiles = remember(allTiles, selectedCategory) {
        if (selectedCategory == null) allTiles
        else allTiles.filter { it.category == selectedCategory }
    }

    val viewport = LocalCockpitViewportSpec.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = viewport.horizontalPadding, vertical = if (viewport.isTightHeight) 4.dp else 8.dp),
        verticalArrangement = Arrangement.spacedBy(if (viewport.isTightHeight) 6.dp else 10.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = selectedCategory == null,
                onClick = { selectedCategory = null },
                label = { Text("All Apps (${allTiles.size})") }
            )
            CarAppCategory.entries.forEach { cat ->
                FilterChip(
                    selected = selectedCategory == cat,
                    onClick = { selectedCategory = cat },
                    label = { Text(cat.label) }
                )
            }
        }

        val lookSpec = com.example.ui.theme.LocalCockpitLookSpec.current

        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = viewport.appGridMinTileWidth),
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(bottom = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(filteredTiles, key = { it.id }) { tile ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                    shape = RoundedCornerShape(lookSpec.cardCornerRadius),
                    border = BorderStroke(
                        1.dp,
                        if (tile.badgePositive) MaterialTheme.colorScheme.outline.copy(alpha = lookSpec.cardBorderAlpha)
                        else MaterialTheme.colorScheme.outline.copy(alpha = 0.28f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(viewport.appGridTileHeight)
                        .clip(RoundedCornerShape(lookSpec.cardCornerRadius))
                        .clickable(onClick = tile.onClick)
                        .testTag("app_tile_${tile.id}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                val menuType = tile.customMenuIcon
                                if (menuType != null) {
                                    OryntiqMenuIcon(
                                        type = menuType,
                                        selected = true,
                                        contentDescription = tile.title,
                                        size = 22.dp
                                    )
                                } else {
                                    Icon(
                                        imageVector = tile.icon,
                                        contentDescription = tile.title,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = tile.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                if (tile.badgeText != null) {
                                    Text(
                                        text = tile.badgeText,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (tile.badgePositive) EmeraldEco
                                        else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Text(
                                text = tile.subtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }

    if (statusDialogTitle != null && statusDialogBody != null) {
        AlertDialog(
            onDismissRequest = {
                statusDialogTitle = null
                statusDialogBody = null
            },
            title = { Text(statusDialogTitle!!) },
            text = { Text(statusDialogBody!!) },
            confirmButton = {
                TextButton(
                    onClick = {
                        statusDialogTitle = null
                        statusDialogBody = null
                        onOpenSettings()
                    }
                ) {
                    Text("Cockpit Settings")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        statusDialogTitle = null
                        statusDialogBody = null
                    }
                ) {
                    Text("Done")
                }
            }
        )
    }
}
