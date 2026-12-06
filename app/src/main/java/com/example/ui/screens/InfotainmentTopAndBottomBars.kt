package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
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
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.LocalGasStation
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Navigation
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
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ConnectivityStatus
import com.example.data.model.DisplayThemeMode
import com.example.data.model.PowertrainType
import com.example.ui.components.CockpitThemeGlyph
import com.example.ui.components.CockpitThemeIcon
import com.example.ui.components.OryntiqHexOneLogo
import com.example.ui.components.OryntiqMenuIcon
import com.example.ui.components.OryntiqNavIconType
import com.example.ui.components.resolveOryntiqEnergyIconType
import com.example.ui.theme.ChampagneGoldLight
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
    val menuIconType: OryntiqNavIconType,
    val testTag: String
) {
    HOME("home", "Home", Icons.Rounded.Home, OryntiqNavIconType.HOME, "dock_home"),
    NAVIGATION("navigation", "Map", Icons.Rounded.Navigation, OryntiqNavIconType.NAVIGATION, "dock_navigation"),
    CLIMATE("climate", "Climate", Icons.Rounded.AcUnit, OryntiqNavIconType.CLIMATE, "dock_climate"),
    FUEL("fuel", "Fuel", Icons.Rounded.LocalGasStation, OryntiqNavIconType.FUEL, "dock_fuel"),
    TRIPS("trips", "Trips", Icons.Rounded.Route, OryntiqNavIconType.TRIPS, "dock_trips"),
    MEDIA("media", "Music", Icons.Rounded.MusicNote, OryntiqNavIconType.MEDIA, "dock_media"),
    APPS("apps", "Apps", Icons.Rounded.Apps, OryntiqNavIconType.APPS, "dock_apps"),
    SETTINGS("settings", "Settings", Icons.Rounded.Settings, OryntiqNavIconType.SETTINGS, "dock_settings")
}

@Composable
private fun GreetingAndDateBlock(
    timezoneId: String,
    compactMode: Boolean,
    darkMode: Boolean,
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
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            val lookSpec = LocalCockpitLookSpec.current
            if (!compactMode) {
                Text(
                    text = buildAnnotatedString {
                        withStyle(SpanStyle(color = MaterialTheme.colorScheme.onBackground)) {
                            append("ORYNTIQ ")
                        }
                        withStyle(SpanStyle(color = MaterialTheme.colorScheme.primary)) {
                            append("ONE")
                        }
                    },
                    fontFamily = lookSpec.displayFontFamily,
                    fontSize = 10.sp,
                    letterSpacing = 1.1.sp,
                    maxLines = 1
                )
                Text(
                    text = "•",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (lookSpec.useSportRedAccents) lookSpec.sportAccentColor else MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)
                )
            }
            Text(
                text = greetingString,
                style = if (compactMode) MaterialTheme.typography.titleSmall else MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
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
            color = MaterialTheme.colorScheme.tertiary,
            maxLines = 1
        )
        Spacer(Modifier.width(4.dp))
        Text(
            text = amPmString,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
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
    onVoiceClick: () -> Unit = {},
    onToggleDarkMode: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lookSpec = LocalCockpitLookSpec.current
    val viewport = LocalCockpitViewportSpec.current
    val isCompact = viewport.isCompactWidth || viewport.isTightHeight
    val isHome = currentRoute == InfotainmentTab.HOME.route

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
        // Left: ORYNTIQ ONE Hex-1 Brand Submark Home Button + Greeting & Date
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(if (isCompact) 8.dp else 10.dp),
            modifier = Modifier.weight(1f)
        ) {
            Surface(
                color = if (isHome) {
                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f)
                } else {
                    MaterialTheme.colorScheme.surfaceContainer
                },
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(
                    1.dp,
                    if (isHome) MaterialTheme.colorScheme.primary.copy(alpha = 0.72f)
                    else MaterialTheme.colorScheme.outline.copy(alpha = lookSpec.cardBorderAlpha)
                ),
                modifier = Modifier
                    .size(viewport.topBarButtonSize)
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onHomeClick)
                    .testTag("topbar_home_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    OryntiqHexOneLogo(
                        size = if (isCompact) 24.dp else 28.dp,
                        showCircularSubmark = true,
                        darkTheme = darkMode
                    )
                }
            }
            GreetingAndDateBlock(
                timezoneId = timezoneId,
                compactMode = isCompact,
                darkMode = darkMode
            )
        }

        // Center: Precision Luxury Digital Clock
        DigitalClockText(
            timezoneId = timezoneId,
            clockSize = viewport.topBarClockSize
        )

        // Right: Connectivity Status + Search + Night/Day Luxury Pill Switch
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.End,
            modifier = Modifier.weight(1f)
        ) {
            IconButton(
                onClick = onVoiceClick,
                modifier = Modifier
                    .size(viewport.topBarButtonSize)
                    .testTag("topbar_voice_button")
            ) {
                CockpitThemeIcon(
                    glyph = CockpitThemeGlyph.VOICE,
                    contentDescription = "Voice Command Control",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(if (isCompact) 18.dp else 20.dp)
                )
            }
            IconButton(
                onClick = onSearchClick,
                modifier = Modifier
                    .size(viewport.topBarButtonSize)
                    .testTag("topbar_search_button")
            ) {
                CockpitThemeIcon(
                    glyph = CockpitThemeGlyph.SEARCH,
                    contentDescription = "Quick Navigation Search",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(if (isCompact) 18.dp else 20.dp)
                )
            }

            CockpitThemeIcon(
                glyph = if (connectivity.wifiConnected) CockpitThemeGlyph.WIFI else CockpitThemeGlyph.WIFI_OFF,
                contentDescription = "Wi-Fi Status",
                tint = if (connectivity.wifiConnected) MaterialTheme.colorScheme.onBackground
                else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f),
                modifier = Modifier.size(16.dp)
            )
            if (!viewport.isCompactWidth) {
                Spacer(Modifier.width(7.dp))
                CockpitThemeIcon(
                    glyph = CockpitThemeGlyph.CELLULAR,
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
                    CockpitThemeIcon(
                        glyph = if (darkMode) CockpitThemeGlyph.NIGHT_MODE else CockpitThemeGlyph.DAY_MODE,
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
    val activeLabel = if (currentRoute == "phone") "Phone" else tabLabelForPowertrain(activeTab, powertrain)
    val activeMenuType = if (currentRoute == "phone") OryntiqNavIconType.PHONE else menuIconTypeForPowertrain(activeTab, powertrain)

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
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .height(36.dp)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(50))
                            .clickable(onClick = onToggleMinimized)
                            .testTag("dock_maximize_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            OryntiqMenuIcon(
                                type = activeMenuType,
                                selected = true,
                                contentDescription = activeLabel,
                                size = 15.dp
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
                                modifier = Modifier.size(16.dp)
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
                    color = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.72f),
                    shape = RoundedCornerShape(22.dp),
                    border = BorderStroke(
                        width = 1.dp,
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.outline.copy(alpha = 0.28f),
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.58f),
                                MaterialTheme.colorScheme.outline.copy(alpha = 0.28f)
                            )
                        )
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            horizontal = viewport.horizontalPadding,
                            vertical = if (viewport.isTightHeight) 2.dp else 4.dp
                        )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp, vertical = if (viewport.isTightHeight) 2.dp else 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        InfotainmentTab.entries.forEach { tab ->
                            val selected = currentRoute == tab.route
                            DockItem(
                                label = tabLabelForPowertrain(tab, powertrain),
                                iconType = menuIconTypeForPowertrain(tab, powertrain),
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
                            iconType = OryntiqNavIconType.PHONE,
                            selected = currentRoute == "phone",
                            itemHeight = viewport.bottomDockItemHeight,
                            iconSize = viewport.bottomDockIconSize,
                            compact = viewport.isCompactWidth,
                            onClick = onPhoneClick,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("dock_phone")
                        )
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.65f),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .size(width = if (viewport.isCompactWidth) 34.dp else 40.dp, height = viewport.bottomDockItemHeight - 4.dp)
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable(onClick = onToggleMinimized)
                                .testTag("dock_minimize_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.KeyboardArrowDown,
                                    contentDescription = "Minimize Menu Bar",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(19.dp)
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

private fun menuIconTypeForPowertrain(tab: InfotainmentTab, powertrain: PowertrainType): OryntiqNavIconType =
    if (tab == InfotainmentTab.FUEL) resolveOryntiqEnergyIconType(powertrain) else tab.menuIconType

@Composable
private fun DockItem(
    label: String,
    iconType: OryntiqNavIconType,
    selected: Boolean,
    itemHeight: androidx.compose.ui.unit.Dp,
    iconSize: androidx.compose.ui.unit.Dp,
    compact: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lookSpec = LocalCockpitLookSpec.current
    val activeColor = MaterialTheme.colorScheme.primary
    val inactiveColor = MaterialTheme.colorScheme.onSurfaceVariant
    val pillBg by animateColorAsState(
        targetValue = if (selected) activeColor.copy(alpha = 0.16f) else Color.Transparent,
        animationSpec = tween(220),
        label = "dock_pill_bg_$label"
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) activeColor.copy(alpha = lookSpec.cardBorderAlpha) else Color.Transparent,
        animationSpec = tween(220),
        label = "dock_pill_border_$label"
    )

    Surface(
        color = pillBg,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(lookSpec.cardBorderWidth, borderColor),
        modifier = modifier
            .height(itemHeight)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 2.dp, vertical = 2.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            OryntiqMenuIcon(
                type = iconType,
                selected = selected,
                contentDescription = label,
                size = iconSize,
                activeColor = activeColor,
                inactiveColor = inactiveColor
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = if (compact) 8.8.sp else 10.sp
                ),
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) activeColor else inactiveColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(1.dp))
            val stripeEndColor = if (lookSpec.useSportRedAccents) lookSpec.sportAccentColor else ChampagneGoldLight
            Box(
                modifier = Modifier
                    .width(if (selected && !lookSpec.minimalGlow) (if (compact) 16.dp else 22.dp) else if (selected) 10.dp else 0.dp)
                    .height(if (lookSpec.minimalGlow) 1.5.dp else 2.dp)
                    .background(
                        brush = Brush.horizontalGradient(listOf(activeColor, stripeEndColor)),
                        shape = RoundedCornerShape(50)
                    )
            )
        }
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
