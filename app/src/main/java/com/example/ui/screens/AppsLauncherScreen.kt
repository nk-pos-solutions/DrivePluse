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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.CarAppCategory
import com.example.data.model.InstalledCarApp
import com.example.ui.components.NavigationIntents
import com.example.ui.theme.EmeraldEco
import com.example.ui.theme.LocalCockpitViewportSpec

private data class HeadUnitTile(
    val id: String,
    val title: String,
    val subtitle: String,
    val category: CarAppCategory,
    val icon: ImageVector,
    val badgeText: String?,
    val badgePositive: Boolean,
    val onClick: () -> Unit
)

@Composable
fun AppsLauncherScreen(
    installedCarApps: List<InstalledCarApp>,
    hasMediaSyncAccess: Boolean,
    onOpenNavigation: () -> Unit,
    onOpenFuel: () -> Unit,
    onOpenTrips: () -> Unit,
    onOpenMedia: () -> Unit,
    onOpenSettings: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedCategory by remember { mutableStateOf<CarAppCategory?>(null) }

    val allTiles = remember(installedCarApps, hasMediaSyncAccess, context) {
        val builtIn = listOf(
            HeadUnitTile(
                id = "builtin_nav",
                title = "DrivePulse Map",
                subtitle = "Live Map & Turn-by-Turn",
                category = CarAppCategory.NAVIGATION,
                icon = Icons.Rounded.Navigation,
                badgeText = "Built-In",
                badgePositive = true,
                onClick = onOpenNavigation
            ),
            HeadUnitTile(
                id = "builtin_fuel",
                title = "Fuel Telemetry",
                subtitle = "Range, Tank & Logs",
                category = CarAppCategory.SYSTEM,
                icon = Icons.Rounded.LocalGasStation,
                badgeText = "Built-In",
                badgePositive = true,
                onClick = onOpenFuel
            ),
            HeadUnitTile(
                id = "builtin_trips",
                title = "Trip Statistics",
                subtitle = "Distance, Speed & Burn",
                category = CarAppCategory.SYSTEM,
                icon = Icons.Rounded.Route,
                badgeText = "Built-In",
                badgePositive = true,
                onClick = onOpenTrips
            ),
            HeadUnitTile(
                id = "builtin_radio",
                title = "Media & Radio",
                subtitle = "Live FM + Session Deck",
                category = CarAppCategory.MEDIA,
                icon = Icons.Rounded.Radio,
                badgeText = "Built-In",
                badgePositive = true,
                onClick = onOpenMedia
            )
        )

        val externalApps = installedCarApps.map { app ->
            val icon = when (app.packageName) {
                NavigationIntents.PKG_GOOGLE_MAPS, NavigationIntents.PKG_OSMAND -> Icons.Rounded.Map
                NavigationIntents.PKG_WAZE -> Icons.Rounded.DirectionsCar
                NavigationIntents.PKG_YOUTUBE, NavigationIntents.PKG_YOUTUBE_MUSIC -> Icons.Rounded.PlayCircle
                else -> Icons.Rounded.MusicNote
            }
            HeadUnitTile(
                id = app.id,
                title = app.label,
                subtitle = app.subtitle,
                category = app.category,
                icon = icon,
                badgeText = if (app.isInstalled) "Installed" else "Not Installed",
                badgePositive = app.isInstalled,
                onClick = {
                    val pkg = app.packageName ?: return@HeadUnitTile
                    NavigationIntents.launchPackageApp(context, pkg, app.label)?.let(onShowMessage)
                }
            )
        }

        val commAndSystem = listOf(
            HeadUnitTile(
                id = "sys_phone",
                title = "Phone Dialer",
                subtitle = "Hands-free Calls",
                category = CarAppCategory.COMMUNICATION,
                icon = Icons.Rounded.Phone,
                badgeText = "System",
                badgePositive = true,
                onClick = { NavigationIntents.launchDialer(context)?.let(onShowMessage) }
            ),
            HeadUnitTile(
                id = "sys_browser",
                title = "Web Browser",
                subtitle = "In-Dash Browser",
                category = CarAppCategory.COMMUNICATION,
                icon = Icons.Rounded.Public,
                badgeText = "System",
                badgePositive = true,
                onClick = { NavigationIntents.launchBrowser(context)?.let(onShowMessage) }
            ),
            HeadUnitTile(
                id = "sys_home_launcher",
                title = "Set Home Launcher",
                subtitle = "Auto-start on Head Unit",
                category = CarAppCategory.SYSTEM,
                icon = Icons.Rounded.Home,
                badgeText = "Head Unit",
                badgePositive = true,
                onClick = { NavigationIntents.openHomeLauncherSettings(context)?.let(onShowMessage) }
            ),
            HeadUnitTile(
                id = "sys_media_sync",
                title = "Spotify/YT Sync",
                subtitle = "Live Track Metadata",
                category = CarAppCategory.SYSTEM,
                icon = Icons.Rounded.Link,
                badgeText = if (hasMediaSyncAccess) "Connected" else "Enable",
                badgePositive = hasMediaSyncAccess,
                onClick = { NavigationIntents.openNotificationListenerSettings(context)?.let(onShowMessage) }
            ),
            HeadUnitTile(
                id = "sys_bluetooth",
                title = "Bluetooth Audio",
                subtitle = "Pair Car Stereo & Phone",
                category = CarAppCategory.SYSTEM,
                icon = Icons.Rounded.Bluetooth,
                badgeText = "System",
                badgePositive = true,
                onClick = { NavigationIntents.openBluetoothSettings(context)?.let(onShowMessage) }
            ),
            HeadUnitTile(
                id = "sys_wifi",
                title = "Wi-Fi & Hotspot",
                subtitle = "Head-Unit Network",
                category = CarAppCategory.SYSTEM,
                icon = Icons.Rounded.Wifi,
                badgeText = "System",
                badgePositive = true,
                onClick = { NavigationIntents.openWifiSettings(context)?.let(onShowMessage) }
            ),
            HeadUnitTile(
                id = "sys_settings",
                title = "Cockpit Settings",
                subtitle = "Looks, Vehicle & Units",
                category = CarAppCategory.SYSTEM,
                icon = Icons.Rounded.Settings,
                badgeText = "Built-In",
                badgePositive = true,
                onClick = onOpenSettings
            )
        )

        builtIn + externalApps + commAndSystem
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
                            modifier = Modifier.size(42.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = tile.icon,
                                    contentDescription = tile.title,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(22.dp)
                                )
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
}
