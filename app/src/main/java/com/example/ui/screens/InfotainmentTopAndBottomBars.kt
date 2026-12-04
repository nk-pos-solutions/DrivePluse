package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.EvStation
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.LocalGasStation
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Navigation
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Route
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SignalCellularAlt
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.minimumInteractiveComponentSize
import com.example.data.model.ConnectivityStatus
import com.example.data.model.DisplayThemeMode
import com.example.data.model.PowertrainType
import com.example.ui.theme.LocalCockpitLookSpec
import com.example.ui.theme.LocalCockpitViewportSpec
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

enum class InfotainmentTab(
    val route: String,
    val label: String,
    val icon: ImageVector,
    val testTag: String
) {
    HOME("home", "Home", Icons.Rounded.Home, "dock_home"),
    NAVIGATION("navigation", "Navigation", Icons.Rounded.Navigation, "dock_navigation"),
    FUEL("fuel", "Fuel", Icons.Rounded.LocalGasStation, "dock_fuel"),
    TRIPS("trips", "Trips", Icons.Rounded.Route, "dock_trips"),
    MEDIA("media", "Music", Icons.Rounded.MusicNote, "dock_media"),
    APPS("apps", "Apps", Icons.Rounded.Apps, "dock_apps"),
    SETTINGS("settings", "Settings", Icons.Rounded.Settings, "dock_settings")
}

@Composable
private fun GreetingAndDateBlock(
    timezoneId: String,
    compactMode: Boolean,
    modifier: Modifier = Modifier
) {
    val tz = remember(timezoneId) {
        TimeZone.getTimeZone(timezoneId.ifBlank { "Asia/Colombo" })
    }
    val dateFormatter = remember(tz) {
        SimpleDateFormat("EEEE, d MMMM", Locale.ENGLISH).apply { timeZone = tz }
    }
    var greetingString by remember(tz) { mutableStateOf(formatGreeting(tz)) }
    var dateString by remember(tz) { mutableStateOf(dateFormatter.format(Date())) }

    LaunchedEffect(tz) {
        while (true) {
            greetingString = formatGreeting(tz)
            dateString = dateFormatter.format(Date())
            delay(30_000L)
        }
    }

    Column(modifier = modifier) {
        Text(
            text = greetingString,
            style = if (compactMode) MaterialTheme.typography.titleSmall else MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (!compactMode) {
            Text(
                text = dateString,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun DigitalClockText(
    timezoneId: String,
    clockSize: androidx.compose.ui.unit.TextUnit,
    modifier: Modifier = Modifier
) {
    val tz = remember(timezoneId) {
        TimeZone.getTimeZone(timezoneId.ifBlank { "Asia/Colombo" })
    }
    val timeFormatter = remember(tz) {
        SimpleDateFormat("h:mm", Locale.ENGLISH).apply { timeZone = tz }
    }
    val amPmFormatter = remember(tz) {
        SimpleDateFormat("a", Locale.ENGLISH).apply { timeZone = tz }
    }
    var timeString by remember(tz) { mutableStateOf(timeFormatter.format(Date())) }
    var amPmString by remember(tz) { mutableStateOf(amPmFormatter.format(Date()).uppercase(Locale.ENGLISH)) }

    LaunchedEffect(tz) {
        while (true) {
            val now = Date()
            timeString = timeFormatter.format(now)
            amPmString = amPmFormatter.format(now).uppercase(Locale.ENGLISH)
            delay(15_000L)
        }
    }

    Row(
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.Center,
        modifier = modifier.padding(horizontal = 8.dp)
    ) {
        Text(
            text = timeString,
            style = MaterialTheme.typography.headlineLarge.copy(
                fontSize = clockSize,
                lineHeight = clockSize * 1.08f
            ),
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1
        )
        Spacer(Modifier.width(4.dp))
        Text(
            text = amPmString,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 2.dp),
            maxLines = 1
        )
    }
}

@Composable
fun InfotainmentTopBar(
    currentRoute: String,
    darkMode: Boolean,
    themeMode: DisplayThemeMode,
    timezoneId: String,
    connectivity: ConnectivityStatus,
    onHomeClick: () -> Unit,
    onSearchClick: () -> Unit,
    onToggleDarkMode: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lookSpec = LocalCockpitLookSpec.current
    val viewport = LocalCockpitViewportSpec.current
    val isCompact = viewport.isCompactWidth || viewport.isTightHeight

    Row(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(
                horizontal = viewport.horizontalPadding,
                vertical = if (viewport.isTightHeight) 3.dp else 6.dp
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Left: Home button + Greeting & Date
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(if (isCompact) 8.dp else 10.dp),
            modifier = Modifier.weight(1f)
        ) {
            Surface(
                color = if (currentRoute == InfotainmentTab.HOME.route)
                    MaterialTheme.colorScheme.primaryContainer
                else MaterialTheme.colorScheme.surfaceContainer,
                shape = RoundedCornerShape(11.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = lookSpec.cardBorderAlpha)),
                modifier = Modifier
                    .size(viewport.topBarButtonSize)
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(11.dp))
                    .clickable(onClick = onHomeClick)
                    .testTag("topbar_home_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Home,
                        contentDescription = "Cockpit Home",
                        tint = if (currentRoute == InfotainmentTab.HOME.route)
                            MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(if (isCompact) 18.dp else 20.dp)
                    )
                }
            }
            GreetingAndDateBlock(
                timezoneId = timezoneId,
                compactMode = isCompact
            )
        }

        // Center: Large Infotainment Digital Clock (Sri Lanka SLST / Configured Timezone)
        DigitalClockText(
            timezoneId = timezoneId,
            clockSize = viewport.topBarClockSize
        )

        // Right: Connectivity Icons + Search + Night/Day Pill Switch
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.End,
            modifier = Modifier.weight(1f)
        ) {
            IconButton(
                onClick = onSearchClick,
                modifier = Modifier
                    .size(viewport.topBarButtonSize)
                    .testTag("topbar_search_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = "Quick Navigation Search",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(if (isCompact) 18.dp else 20.dp)
                )
            }

            Icon(
                imageVector = if (connectivity.wifiConnected) Icons.Rounded.Wifi else Icons.Rounded.WifiOff,
                contentDescription = "Wi-Fi Status",
                tint = if (connectivity.wifiConnected) MaterialTheme.colorScheme.onBackground
                else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f),
                modifier = Modifier.size(16.dp)
            )
            if (!viewport.isCompactWidth) {
                Spacer(Modifier.width(7.dp))
                Icon(
                    imageVector = Icons.Rounded.SignalCellularAlt,
                    contentDescription = "Cellular Status",
                    tint = if (connectivity.cellularConnected) MaterialTheme.colorScheme.onBackground
                    else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f),
                    modifier = Modifier.size(16.dp)
                )
            }
            Spacer(Modifier.width(if (isCompact) 6.dp else 10.dp))

            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = lookSpec.cardBorderAlpha)),
                modifier = Modifier
                    .height(if (isCompact) 32.dp else 36.dp)
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(50))
                    .clickable(onClick = onToggleDarkMode)
                    .testTag("topbar_theme_pill")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = if (isCompact) 9.dp else 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = if (darkMode) Icons.Rounded.DarkMode else Icons.Rounded.LightMode,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = buildString {
                            if (themeMode != DisplayThemeMode.MANUAL && !viewport.isCompactWidth) {
                                append("AUTO · ")
                            }
                            append(if (darkMode) "NIGHT" else "DAY")
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
fun InfotainmentBottomDock(
    currentRoute: String,
    powertrain: PowertrainType,
    isMinimized: Boolean,
    onToggleMinimized: () -> Unit,
    onSelectTab: (InfotainmentTab) -> Unit,
    onPhoneClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lookSpec = LocalCockpitLookSpec.current
    val viewport = LocalCockpitViewportSpec.current
    val activeTab = InfotainmentTab.entries.firstOrNull { it.route == currentRoute } ?: InfotainmentTab.HOME
    val activeLabel = tabLabelForPowertrain(activeTab, powertrain)
    val activeIcon = tabIconForPowertrain(activeTab, powertrain)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .pointerInput(isMinimized) {
                var totalDrag = 0f
                detectVerticalDragGestures(
                    onDragStart = { totalDrag = 0f },
                    onVerticalDrag = { _, dragAmount ->
                        totalDrag += dragAmount
                    },
                    onDragEnd = {
                        if (!isMinimized && totalDrag > 32f) {
                            onToggleMinimized()
                        } else if (isMinimized && totalDrag < -32f) {
                            onToggleMinimized()
                        }
                    }
                )
            },
        contentAlignment = Alignment.BottomCenter
    ) {
        AnimatedContent(
            targetState = isMinimized,
            transitionSpec = {
                (fadeIn(tween(180)) + slideInVertically(tween(200)) { it / 3 }) togetherWith
                    (fadeOut(tween(140)) + slideOutVertically(tween(160)) { it / 3 })
            },
            label = "bottom_dock_minimize_anim"
        ) { minimized ->
            if (minimized) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(end = 12.dp, bottom = 4.dp),
                    contentAlignment = Alignment.BottomEnd
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = lookSpec.cardBorderAlpha)),
                        modifier = Modifier
                            .height(34.dp)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(50))
                            .clickable(onClick = onToggleMinimized)
                            .testTag("dock_maximize_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = activeIcon,
                                contentDescription = activeLabel,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = activeLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Box(
                                modifier = Modifier
                                    .width(1.dp)
                                    .height(14.dp)
                                    .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
                            )
                            Icon(
                                imageVector = Icons.Rounded.KeyboardArrowUp,
                                contentDescription = "Maximize Menu Bar",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "Menu",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            } else {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = RoundedCornerShape(lookSpec.cardCornerRadius),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = lookSpec.cardBorderAlpha)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            horizontal = viewport.horizontalPadding,
                            vertical = if (viewport.isTightHeight) 3.dp else 6.dp
                        )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 6.dp, vertical = if (viewport.isTightHeight) 2.dp else 4.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        InfotainmentTab.entries.forEach { tab ->
                            val selected = currentRoute == tab.route
                            DockItem(
                                label = tabLabelForPowertrain(tab, powertrain),
                                icon = tabIconForPowertrain(tab, powertrain),
                                selected = selected,
                                itemHeight = viewport.bottomDockItemHeight,
                                iconSize = viewport.bottomDockIconSize,
                                compact = viewport.isCompactWidth,
                                onClick = { onSelectTab(tab) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag(tab.testTag)
                            )
                        }
                        DockItem(
                            label = "Phone",
                            icon = Icons.Rounded.Phone,
                            selected = false,
                            itemHeight = viewport.bottomDockItemHeight,
                            iconSize = viewport.bottomDockIconSize,
                            compact = viewport.isCompactWidth,
                            onClick = onPhoneClick,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("dock_phone")
                        )
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.7f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .size(width = if (viewport.isCompactWidth) 38.dp else 44.dp, height = viewport.bottomDockItemHeight - 4.dp)
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable(onClick = onToggleMinimized)
                                .testTag("dock_minimize_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.KeyboardArrowDown,
                                    contentDescription = "Minimize Menu Bar",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun tabLabelForPowertrain(tab: InfotainmentTab, powertrain: PowertrainType): String =
    if (tab == InfotainmentTab.FUEL) {
        when (powertrain) {
            PowertrainType.FUEL -> "Fuel"
            PowertrainType.EV -> "Charge"
            PowertrainType.HYBRID -> "Energy"
        }
    } else tab.label

private fun tabIconForPowertrain(tab: InfotainmentTab, powertrain: PowertrainType): ImageVector =
    if (tab == InfotainmentTab.FUEL) {
        when (powertrain) {
            PowertrainType.FUEL -> Icons.Rounded.LocalGasStation
            PowertrainType.EV -> Icons.Rounded.EvStation
            PowertrainType.HYBRID -> Icons.Rounded.Bolt
        }
    } else tab.icon

@Composable
private fun DockItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    itemHeight: androidx.compose.ui.unit.Dp,
    iconSize: androidx.compose.ui.unit.Dp,
    compact: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeColor = MaterialTheme.colorScheme.primary
    val inactiveColor = MaterialTheme.colorScheme.onSurfaceVariant

    Column(
        modifier = modifier
            .height(itemHeight)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (selected) activeColor else inactiveColor,
            modifier = Modifier.size(iconSize)
        )
        Spacer(Modifier.height(1.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = if (compact) 9.5.sp else 11.sp
            ),
            color = if (selected) activeColor else inactiveColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(1.dp))
        Box(
            modifier = Modifier
                .width(if (compact) 16.dp else 22.dp)
                .height(2.5.dp)
                .background(
                    color = if (selected) activeColor else Color.Transparent,
                    shape = RoundedCornerShape(50)
                )
        )
    }
}

private fun formatGreeting(timeZone: TimeZone): String {
    val hour = Calendar.getInstance(timeZone).get(Calendar.HOUR_OF_DAY)
    return when (hour) {
        in 5..11 -> "Good morning"
        in 12..16 -> "Good afternoon"
        in 17..20 -> "Good evening"
        else -> "Good night"
    }
}
