package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Directions
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.EvStation
import androidx.compose.material.icons.rounded.LocalCarWash
import androidx.compose.material.icons.rounded.LocalGasStation
import androidx.compose.material.icons.rounded.LocalParking
import androidx.compose.material.icons.rounded.Navigation
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.TurnRight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.ActiveRouteInfo
import com.example.data.model.DestinationCategory
import com.example.data.model.FuelAnalytics
import com.example.data.model.LiveTelemetry
import com.example.data.model.MapSearchPlace
import com.example.data.model.PowertrainType
import com.example.data.model.QuickDestination
import com.example.data.model.TripRecord
import com.example.data.model.VehicleProfile
import com.example.ui.components.CockpitFormatters
import com.example.ui.components.EmbeddedCockpitMap
import com.example.ui.theme.LocalCockpitLookSpec
import com.example.ui.theme.LocalCockpitViewportSpec
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@Composable
fun NavigationHubScreen(
    profile: VehicleProfile,
    effectiveDarkMode: Boolean,
    analytics: FuelAnalytics,
    telemetry: LiveTelemetry,
    searchResults: List<MapSearchPlace>,
    selectedPlace: MapSearchPlace?,
    activeRoute: ActiveRouteInfo?,
    isSearchingMap: Boolean,
    isCalculatingRoute: Boolean,
    destinations: List<QuickDestination>,
    trips: List<TripRecord>,
    inAppGuidanceModeLabel: String? = null,
    onStartInAppGuidance: (String) -> Unit = {},
    onStopInAppGuidance: () -> Unit = {},
    onSearchPlaces: (String) -> Unit,
    onSearchNearby: (amenityType: String, label: String) -> Unit,
    onSelectPlace: (MapSearchPlace) -> Unit,
    onClearRoute: () -> Unit,
    onAddDestination: (String, String, DestinationCategory, Boolean) -> Unit,
    onTogglePin: (QuickDestination) -> Unit,
    onDeleteDestination: (Long) -> Unit,
    onDeleteTrip: (Long) -> Unit,
    onOpenTripStatistics: (Long) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var showAddDialog by remember { mutableStateOf(false) }
    var selectedSubTab by remember { mutableIntStateOf(0) } // 0=Results/Route, 1=Saved, 2=Trips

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
                // Left Pane: Search, Nearby Essentials, Route Steps / Pins / Trips
                Column(
                    modifier = Modifier
                        .weight(if (viewport.isCompactWidth) 0.46f else 0.42f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(if (viewport.isTightHeight) 6.dp else 10.dp)
                ) {
                    SearchAndNearbyHeader(
                        searchQuery = searchQuery,
                        isSearching = isSearchingMap,
                        onQueryChange = { searchQuery = it.take(160) },
                        onSearchSubmit = {
                            selectedSubTab = 0
                            onSearchPlaces(searchQuery)
                        },
                        onOpenSavePin = { showAddDialog = true },
                        onSearchNearby = { type, label ->
                            selectedSubTab = 0
                            onSearchNearby(type, label)
                        }
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SubNavChip("Map & Route", selectedSubTab == 0, Modifier.weight(1f)) {
                            selectedSubTab = 0
                        }
                        SubNavChip("Pins (${destinations.size})", selectedSubTab == 1, Modifier.weight(1f)) {
                            selectedSubTab = 1
                        }
                        SubNavChip("Trips (${trips.size})", selectedSubTab == 2, Modifier.weight(1f)) {
                            selectedSubTab = 2
                        }
                    }

                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(bottom = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        when (selectedSubTab) {
                            0 -> {
                                if (isCalculatingRoute) {
                                    item {
                                        Surface(
                                            color = MaterialTheme.colorScheme.surfaceContainer,
                                            shape = RoundedCornerShape(16.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(14.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                                Text("Calculating driving route…", style = MaterialTheme.typography.bodyMedium)
                                            }
                                        }
                                    }
                                }
                                if (activeRoute != null) {
                                    item {
                                        ActiveRouteDetailsCard(
                                            route = activeRoute,
                                            profile = profile,
                                            analytics = analytics,
                                            activeGuidanceModeLabel = inAppGuidanceModeLabel,
                                            onStartGuidance = { onStartInAppGuidance("ORYNTIQ Navigation") },
                                            onStartTrafficMode = { onStartInAppGuidance("Traffic Guidance") },
                                            onStopGuidance = onStopInAppGuidance,
                                            onClear = onClearRoute
                                        )
                                    }
                                }
                                if (searchResults.isEmpty() && activeRoute == null) {
                                    item {
                                        EmptyMapPromptCard()
                                    }
                                } else {
                                    items(searchResults, key = { it.id }) { place ->
                                        SearchPlaceCard(
                                            place = place,
                                            isSelected = selectedPlace?.id == place.id,
                                            profile = profile,
                                            onRouteInApp = { onSelectPlace(place) },
                                            onStartGuidance = {
                                                onSelectPlace(place)
                                                onStartInAppGuidance("ORYNTIQ Navigation")
                                            }
                                        )
                                    }
                                }
                            }
                            1 -> {
                                items(destinations, key = { it.id }) { dest ->
                                    DestinationListItem(
                                        destination = dest,
                                        onRouteInApp = {
                                            selectedSubTab = 0
                                            onSearchPlaces(dest.addressQuery)
                                        },
                                        onStartGuidance = {
                                            selectedSubTab = 0
                                            onSearchPlaces(dest.addressQuery)
                                            onStartInAppGuidance("ORYNTIQ Navigation")
                                        },
                                        onTogglePin = { onTogglePin(dest) },
                                        onDelete = { onDeleteDestination(dest.id) }
                                    )
                                }
                            }
                            else -> {
                                items(trips, key = { it.id }) { trip ->
                                    TripHistoryCard(
                                        trip = trip,
                                        profile = profile,
                                        onOpenDetails = { onOpenTripStatistics(trip.id) },
                                        onDelete = { onDeleteTrip(trip.id) }
                                    )
                                }
                            }
                        }
                    }
                }

                // Right Pane: Live Interactive Map Inside Setup
                Box(
                    modifier = Modifier
                        .weight(0.57f)
                        .fillMaxHeight()
                ) {
                    EmbeddedCockpitMap(
                        carLatitude = telemetry.latitude,
                        carLongitude = telemetry.longitude,
                        searchPlaces = searchResults,
                        selectedPlace = selectedPlace,
                        activeRoute = activeRoute,
                        darkTheme = effectiveDarkMode,
                        onPlaceSelected = onSelectPlace,
                        onClearRoute = onClearRoute,
                        onStartGoogleMaps = {
                            if (activeRoute != null) {
                                onStartInAppGuidance("ORYNTIQ Navigation")
                            }
                        },
                        modifier = Modifier.fillMaxSize()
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
                    SearchAndNearbyHeader(
                        searchQuery = searchQuery,
                        isSearching = isSearchingMap,
                        onQueryChange = { searchQuery = it.take(160) },
                        onSearchSubmit = { onSearchPlaces(searchQuery) },
                        onOpenSavePin = { showAddDialog = true },
                        onSearchNearby = onSearchNearby
                    )
                }
                if (activeRoute != null) {
                    item {
                        ActiveRouteDetailsCard(
                            route = activeRoute,
                            profile = profile,
                            analytics = analytics,
                            activeGuidanceModeLabel = inAppGuidanceModeLabel,
                            onStartGuidance = { onStartInAppGuidance("ORYNTIQ Navigation") },
                            onStartTrafficMode = { onStartInAppGuidance("Traffic Guidance") },
                            onStopGuidance = onStopInAppGuidance,
                            onClear = onClearRoute
                        )
                    }
                }
                item {
                    Box(modifier = Modifier.fillMaxWidth().height(260.dp)) {
                        EmbeddedCockpitMap(
                            carLatitude = telemetry.latitude,
                            carLongitude = telemetry.longitude,
                            searchPlaces = searchResults,
                            selectedPlace = selectedPlace,
                            activeRoute = activeRoute,
                            darkTheme = effectiveDarkMode,
                            onPlaceSelected = onSelectPlace,
                            onClearRoute = onClearRoute,
                            onStartGoogleMaps = {
                                if (activeRoute != null) {
                                    onStartInAppGuidance("ORYNTIQ Navigation")
                                }
                            }
                        )
                    }
                }
                items(searchResults, key = { it.id }) { place ->
                    SearchPlaceCard(
                        place = place,
                        isSelected = selectedPlace?.id == place.id,
                        profile = profile,
                        onRouteInApp = { onSelectPlace(place) },
                        onStartGuidance = {
                            onSelectPlace(place)
                            onStartInAppGuidance("ORYNTIQ Navigation")
                        }
                    )
                }
            }
        }
    }

    if (showAddDialog) {
        AddDestinationDialog(
            initialAddress = selectedPlace?.address ?: searchQuery,
            onDismiss = { showAddDialog = false },
            onSave = { label, query, cat, pinned ->
                showAddDialog = false
                onAddDestination(label, query, cat, pinned)
            }
        )
    }
}

@Composable
private fun SearchAndNearbyHeader(
    searchQuery: String,
    isSearching: Boolean,
    onQueryChange: (String) -> Unit,
    onSearchSubmit: () -> Unit,
    onOpenSavePin: () -> Unit,
    onSearchNearby: (String, String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onQueryChange,
                placeholder = { Text("Search place, street, city...") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { onSearchSubmit() }),
                trailingIcon = {
                    if (isSearching) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                    } else {
                        IconButton(onClick = onSearchSubmit) {
                            Icon(Icons.Rounded.Search, contentDescription = "Search")
                        }
                    }
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("nav_search_input")
            )
            OutlinedButton(
                onClick = onOpenSavePin,
                shape = RoundedCornerShape(LocalCockpitLookSpec.current.buttonCornerRadius),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("open_add_destination_button")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Save Pin")
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            NearbyEssentialChip("Fuel", Icons.Rounded.LocalGasStation) {
                onSearchNearby("fuel", "Gas Station")
            }
            NearbyEssentialChip("EV", Icons.Rounded.EvStation) {
                onSearchNearby("charging_station", "EV Charger")
            }
            NearbyEssentialChip("Parking", Icons.Rounded.LocalParking) {
                onSearchNearby("parking", "Parking")
            }
            NearbyEssentialChip("Wash", Icons.Rounded.LocalCarWash) {
                onSearchNearby("car_wash", "Car Wash")
            }
            NearbyEssentialChip("Service", Icons.Rounded.Build) {
                onSearchNearby("car_repair", "Auto Repair")
            }
        }
    }
}

@Composable
private fun SubNavChip(
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        modifier = modifier
    )
}

@Composable
private fun NearbyEssentialChip(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    FilledTonalButton(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
        modifier = Modifier.height(38.dp)
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(5.dp))
        Text(label, style = MaterialTheme.typography.labelMedium)
    }
}

@Composable
private fun ActiveRouteDetailsCard(
    route: ActiveRouteInfo,
    profile: VehicleProfile,
    analytics: FuelAnalytics,
    activeGuidanceModeLabel: String? = null,
    onStartGuidance: () -> Unit,
    onStartTrafficMode: () -> Unit,
    onStopGuidance: () -> Unit,
    onClear: () -> Unit
) {
    val unitSystem = profile.resolvedUnitSystem
    val powertrain = profile.resolvedPowertrain
    val estSummary = when (powertrain) {
        PowertrainType.EV -> {
            val kwh = route.distanceKm * analytics.effectiveKwhPer100Km / 100.0
            val cost = kwh * profile.defaultElectricityPricePerKwh
            "Est. ${CockpitFormatters.formatEnergyKwh(kwh, 1)} (${CockpitFormatters.formatCurrency(cost, profile.currencySymbol)})"
        }
        PowertrainType.FUEL -> {
            val liters = route.distanceKm * analytics.effectiveLPer100Km / 100.0
            val cost = liters * profile.defaultFuelPricePerLiter
            "Est. ${CockpitFormatters.formatVolume(liters, unitSystem, 1)} (${CockpitFormatters.formatCurrency(cost, profile.currencySymbol)})"
        }
        PowertrainType.HYBRID -> {
            val cost = route.distanceKm * analytics.averageCostPerKm
            "Est. ${CockpitFormatters.formatCurrency(cost, profile.currencySymbol)}"
        }
    }

    val lookSpec = LocalCockpitLookSpec.current
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        shape = RoundedCornerShape(lookSpec.cardCornerRadius),
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.65f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "ACTIVE ROUTE",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = route.destinationName,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                TextButton(onClick = onClear) {
                    Text("Clear")
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${route.durationMinutes} min  •  ${CockpitFormatters.formatDistance(route.distanceKm, unitSystem)}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = estSummary,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            route.steps.take(4).forEach { step ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.TurnRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = step.instruction,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (step.distanceMeters >= 1000) String.format(Locale.US, "%.1f km", step.distanceMeters / 1000.0)
                        else "${step.distanceMeters.toInt()} m",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (activeGuidanceModeLabel != null) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.65f)),
                    modifier = Modifier.fillMaxWidth().testTag("nav_active_guidance_banner")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "$activeGuidanceModeLabel Active Inside App",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(
                            onClick = onStopGuidance,
                            modifier = Modifier.testTag("nav_stop_guidance_button")
                        ) {
                            Text("Stop")
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onStartGuidance,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).height(42.dp).testTag("nav_in_app_guidance_button")
                ) {
                    Icon(Icons.Rounded.Navigation, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("In-App Guidance")
                }
                OutlinedButton(
                    onClick = onStartTrafficMode,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(0.8f).height(42.dp).testTag("nav_traffic_mode_button")
                ) {
                    Text("Traffic Mode")
                }
            }
        }
    }
}

@Composable
private fun SearchPlaceCard(
    place: MapSearchPlace,
    isSelected: Boolean,
    profile: VehicleProfile,
    onRouteInApp: () -> Unit,
    onStartGuidance: () -> Unit
) {
    val unitSystem = profile.resolvedUnitSystem
    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
            else MaterialTheme.colorScheme.surfaceContainer
        ),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(
            1.dp,
            if (isSelected) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onRouteInApp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Place,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = place.name,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = place.address,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (place.distanceKm != null) {
                    Text(
                        text = "${place.categoryLabel} • ${CockpitFormatters.formatDistance(place.distanceKm, unitSystem)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            FilledTonalButton(
                onClick = onRouteInApp,
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Icon(Icons.Rounded.Directions, contentDescription = "Route", modifier = Modifier.size(16.dp))
            }
            IconButton(onClick = onStartGuidance) {
                Icon(Icons.Rounded.Navigation, contentDescription = "Start In-App Guidance", tint = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

@Composable
private fun EmptyMapPromptCard() {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text("ORYNTIQ ONE Navigation Ready", style = MaterialTheme.typography.titleMedium)
            Text(
                text = "Search any address above or tap Fuel, EV, or Parking to plot live turn-by-turn routes and traffic layers right inside the cockpit.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun DestinationListItem(
    destination: QuickDestination,
    onRouteInApp: () -> Unit,
    onStartGuidance: () -> Unit,
    onTogglePin: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onRouteInApp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = categoryIcon(destination.resolvedCategory),
                        contentDescription = destination.label,
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = destination.label,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = destination.addressQuery,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(onClick = onStartGuidance) {
                Icon(Icons.Rounded.Navigation, contentDescription = "Start In-App Guidance", tint = MaterialTheme.colorScheme.primary)
            }
            IconButton(
                onClick = onTogglePin,
                modifier = Modifier.testTag("pin_dest_${destination.id}")
            ) {
                Icon(
                    imageVector = Icons.Rounded.PushPin,
                    contentDescription = "Toggle Pin",
                    tint = if (destination.pinned) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
                )
            }
            IconButton(
                onClick = onDelete,
                modifier = Modifier.testTag("delete_dest_${destination.id}")
            ) {
                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete")
            }
        }
    }
}

@Composable
private fun TripHistoryCard(
    trip: TripRecord,
    profile: VehicleProfile,
    onOpenDetails: () -> Unit,
    onDelete: () -> Unit
) {
    val unitSystem = profile.resolvedUnitSystem
    val dateLabel = remember(trip.createdAtMillis, profile.timezoneId) {
        SimpleDateFormat("MMM dd • HH:mm", Locale.ENGLISH).apply {
            timeZone = TimeZone.getTimeZone(profile.timezoneId.ifBlank { "Asia/Colombo" })
        }.format(Date(trip.createdAtMillis))
    }
    val energySummary = when {
        trip.estimatedFuelLiters > 0.0 && trip.estimatedEnergyKwh > 0.0 ->
            "${CockpitFormatters.formatVolume(trip.estimatedFuelLiters, unitSystem, 1)} + ${CockpitFormatters.formatEnergyKwh(trip.estimatedEnergyKwh, 1)}"
        trip.estimatedEnergyKwh > 0.0 || profile.resolvedPowertrain == PowertrainType.EV ->
            CockpitFormatters.formatEnergyKwh(trip.estimatedEnergyKwh, 1)
        else -> CockpitFormatters.formatVolume(trip.estimatedFuelLiters, unitSystem, 1)
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onOpenDetails)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.DirectionsCar,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(trip.title, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    text = "$dateLabel • ${CockpitFormatters.formatDuration(trip.durationSeconds)} • ${CockpitFormatters.formatDistance(trip.distanceKm, unitSystem)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Avg ${CockpitFormatters.formatSpeedWithUnit(trip.avgSpeedKmh, unitSystem, 0)} • $energySummary • ${CockpitFormatters.formatCurrency(trip.estimatedCost, profile.currencySymbol)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete Trip")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddDestinationDialog(
    initialAddress: String,
    onDismiss: () -> Unit,
    onSave: (String, String, DestinationCategory, Boolean) -> Unit
) {
    var label by remember { mutableStateOf("") }
    var query by remember { mutableStateOf(initialAddress) }
    var selectedCategory by remember { mutableStateOf(DestinationCategory.HOME) }
    var pinned by remember { mutableStateOf(true) }
    var errorText by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Save Quick Destination") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = label,
                    onValueChange = { label = it.take(40) },
                    label = { Text("Short Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("dest_label_input")
                )
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it.take(160) },
                    label = { Text("Address or Place Query") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("dest_address_input")
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    DestinationCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat.label) }
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Pin to Cockpit Dock", style = MaterialTheme.typography.bodyLarge)
                    Switch(checked = pinned, onCheckedChange = { pinned = it })
                }
                if (errorText != null) {
                    Text(errorText!!, color = MaterialTheme.colorScheme.error)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val l = label.trim()
                    val q = query.trim()
                    if (l.isEmpty() || q.isEmpty()) {
                        errorText = "Enter both a short name and address."
                    } else {
                        onSave(l, q, selectedCategory, pinned)
                    }
                },
                modifier = Modifier.testTag("confirm_save_dest_button")
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
