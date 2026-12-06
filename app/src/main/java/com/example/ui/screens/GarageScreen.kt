package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Navigation
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Sensors
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.data.model.CockpitLook
import com.example.data.model.CockpitStyle
import com.example.data.model.CockpitWallpaper
import com.example.data.model.DisplayAutomationStatus
import com.example.data.model.DisplayThemeMode
import com.example.data.model.DriveModePreference
import com.example.data.model.DriverProfile
import com.example.data.model.FuelGrade
import com.example.data.model.GaugeStyle
import com.example.data.model.PowertrainType
import com.example.data.model.QuickDestination
import com.example.data.model.SRI_LANKAN_VEHICLE_BRANDS
import com.example.data.model.TimeOfDayPhase
import com.example.data.model.UnitSystem
import com.example.data.model.VehiclePreset
import com.example.data.model.VehicleProfile
import com.example.data.model.marketColorsForVehicle
import com.example.data.model.modelsForBrand
import com.example.data.model.resolveVehiclePreset
import com.example.ui.components.CircularTelemetryClusterGauge
import com.example.ui.components.DigitalSpeedometerDisplay
import com.example.ui.components.VehicleCenterpieceStage
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.EmeraldEco
import com.example.ui.theme.LocalCockpitLookSpec
import com.example.ui.theme.LocalCockpitViewportSpec
import com.example.ui.theme.cockpitSharedBounds
import java.util.Locale
import kotlin.math.roundToInt

fun resolveWallpaperDrawable(
    wallpaper: CockpitWallpaper,
    darkMode: Boolean,
    timeOfDay: TimeOfDayPhase = if (darkMode) TimeOfDayPhase.NIGHT else TimeOfDayPhase.AFTERNOON,
    look: CockpitLook = CockpitLook.SKYLINE
): Int = when (wallpaper) {
    CockpitWallpaper.AUTO_SRI_LANKA -> when (timeOfDay) {
        TimeOfDayPhase.MORNING -> if (look == CockpitLook.SKYLINE) R.drawable.img_srilanka_coastal_day else R.drawable.img_srilanka_highlands
        TimeOfDayPhase.AFTERNOON -> R.drawable.img_srilanka_coastal_day
        TimeOfDayPhase.EVENING -> R.drawable.img_srilanka_skyline_night
        TimeOfDayPhase.NIGHT -> when (look) {
            CockpitLook.SKYLINE -> R.drawable.img_srilanka_skyline_night
            CockpitLook.SPORT, CockpitLook.CLASSIC -> R.drawable.img_cockpit_hero
        }
    }
    CockpitWallpaper.COLOMBO_SKYLINE -> R.drawable.img_srilanka_skyline_night
    CockpitWallpaper.COASTAL_HIGHWAY -> R.drawable.img_srilanka_coastal_day
    CockpitWallpaper.TEA_HIGHLANDS -> R.drawable.img_srilanka_highlands
    CockpitWallpaper.DARK_STUDIO -> R.drawable.img_cockpit_hero
}

@Composable
fun GarageScreen(
    profile: VehicleProfile,
    driverProfile: DriverProfile,
    destinations: List<QuickDestination>,
    automationStatus: DisplayAutomationStatus,
    isBusy: Boolean,
    hasMediaSyncAccess: Boolean,
    onSelectLook: (CockpitLook) -> Unit,
    onSelectWallpaper: (CockpitWallpaper) -> Unit,
    onSelectGaugeStyle: (GaugeStyle) -> Unit,
    onSelectThemeMode: (DisplayThemeMode, Boolean?) -> Unit,
    onShowMessage: (String) -> Unit,
    onSaveDriverProfile: (
        driverName: String,
        preferredDriveMode: DriveModePreference,
        preferredCruiseSpeedKmh: Int,
        preferredFuelGrade: FuelGrade,
        ecoCoachingEnabled: Boolean,
        defaultRouteLabel: String,
        defaultRouteQuery: String,
        autoLoadDefaultRoute: Boolean,
        totalDrivingHours: Double
    ) -> Unit,
    onLaunchDefaultRoute: () -> Unit,
    onSaveProfile: (
        vehicleName: String,
        powertrainType: PowertrainType,
        tankCapacityLiters: Double,
        currentFuelLiters: Double,
        batteryCapacityKwh: Double,
        currentBatteryKwh: Double,
        odometerKm: Double,
        baselineLPer100Km: Double,
        baselineKwhPer100Km: Double,
        defaultFuelPricePerLiter: Double,
        defaultElectricityPricePerKwh: Double,
        currencySymbol: String,
        countryCode: String,
        timezoneId: String,
        unitSystem: UnitSystem,
        cockpitLook: CockpitLook,
        wallpaper: CockpitWallpaper,
        gaugeStyle: GaugeStyle,
        displayThemeMode: DisplayThemeMode,
        darkMode: Boolean,
        keepScreenAwake: Boolean,
        headlightMode: String
    ) -> Unit,
    onUpdateSpeedLimitAlert: (enabled: Boolean, thresholdKmh: Int) -> Unit = { _, _ -> },
    onUpdateVehicleColor: (colorHex: Long) -> Unit = {},
    onSimulateAmbientLux: (Float) -> Unit = {},
    onSelectStyle: (CockpitStyle) -> Unit = {},
    onBackToCockpit: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var vehicleName by remember(profile.vehicleName) { mutableStateOf(profile.vehicleName) }
    var powertrainType by remember(profile.powertrainType) { mutableStateOf(profile.resolvedPowertrain) }

    var tankCapacityInput by remember(profile.tankCapacityLiters) {
        mutableStateOf(String.format(Locale.US, "%.1f", profile.tankCapacityLiters))
    }
    var currentFuelSlider by remember(profile.currentFuelLiters) {
        mutableFloatStateOf(profile.currentFuelLiters.toFloat())
    }
    var batteryCapacityInput by remember(profile.batteryCapacityKwh) {
        mutableStateOf(String.format(Locale.US, "%.1f", profile.batteryCapacityKwh))
    }
    var currentBatterySlider by remember(profile.currentBatteryKwh) {
        mutableFloatStateOf(profile.currentBatteryKwh.toFloat())
    }

    var odometerInput by remember(profile.odometerKm) {
        mutableStateOf(String.format(Locale.US, "%.0f", profile.odometerKm))
    }
    var baselineEconInput by remember(profile.baselineLPer100Km) {
        mutableStateOf(String.format(Locale.US, "%.1f", profile.baselineLPer100Km))
    }
    var baselineEvEconInput by remember(profile.baselineKwhPer100Km) {
        mutableStateOf(String.format(Locale.US, "%.1f", profile.baselineKwhPer100Km))
    }
    var defaultFuelPriceInput by remember(profile.defaultFuelPricePerLiter) {
        mutableStateOf(String.format(Locale.US, "%.2f", profile.defaultFuelPricePerLiter))
    }
    var defaultElecPriceInput by remember(profile.defaultElectricityPricePerKwh) {
        mutableStateOf(String.format(Locale.US, "%.2f", profile.defaultElectricityPricePerKwh))
    }

    var currencyInput by remember(profile.currencySymbol) { mutableStateOf(profile.currencySymbol.trim()) }
    var countryCode by remember(profile.countryCode) { mutableStateOf(profile.countryCode) }
    var timezoneId by remember(profile.timezoneId) { mutableStateOf(profile.timezoneId) }
    var unitSystem by remember(profile.unitSystem) { mutableStateOf(profile.resolvedUnitSystem) }
    var selectedLook by remember(profile.cockpitLook) { mutableStateOf(profile.resolvedLook) }
    var selectedStyle by remember(profile.cockpitStyle) { mutableStateOf(profile.resolvedStyle) }
    var selectedWallpaper by remember(profile.wallpaperId) { mutableStateOf(profile.resolvedWallpaper) }
    var selectedGaugeStyle by remember(profile.gaugeStyle) { mutableStateOf(profile.resolvedGaugeStyle) }
    var selectedThemeMode by remember(profile.displayThemeMode) { mutableStateOf(profile.resolvedDisplayThemeMode) }
    var darkMode by remember(profile.darkMode) { mutableStateOf(profile.darkMode) }
    var keepScreenAwake by remember(profile.keepScreenAwake) { mutableStateOf(profile.keepScreenAwake) }
    var headlightMode by remember(profile.headlightMode) { mutableStateOf(profile.headlightMode) }
    var selectedColorHex by remember(profile.vehicleColorHex) { mutableLongStateOf(profile.vehicleColorHex) }
    var validationError by remember { mutableStateOf<String?>(null) }

    val maxTankCap = (tankCapacityInput.toDoubleOrNull() ?: profile.tankCapacityLiters)
        .coerceIn(10.0, 200.0).toFloat()
    val maxBatCap = (batteryCapacityInput.toDoubleOrNull() ?: profile.batteryCapacityKwh)
        .coerceIn(5.0, 250.0).toFloat()

    LaunchedEffect(maxTankCap) {
        if (currentFuelSlider > maxTankCap) currentFuelSlider = maxTankCap
    }
    LaunchedEffect(maxBatCap) {
        if (currentBatterySlider > maxBatCap) currentBatterySlider = maxBatCap
    }

    val lookSpec = LocalCockpitLookSpec.current
    val viewport = LocalCockpitViewportSpec.current
    val cardInnerPad = if (viewport.isTightHeight || viewport.isCompactWidth) 12.dp else 18.dp
    val maxCardWidth = 1120.dp

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("garage_settings_list"),
        horizontalAlignment = Alignment.CenterHorizontally,
        contentPadding = PaddingValues(
            horizontal = viewport.horizontalPadding,
            vertical = if (viewport.isTightHeight) 6.dp else 10.dp
        ),
        verticalArrangement = Arrangement.spacedBy(viewport.panelSpacing)
    ) {
        if (onBackToCockpit != null) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = maxCardWidth),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Cockpit & Vehicle Settings",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    FilledTonalButton(
                        onClick = onBackToCockpit,
                        shape = RoundedCornerShape(lookSpec.buttonCornerRadius),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .cockpitSharedBounds("shared_settings_nav_pill")
                            .testTag("settings_back_to_cockpit_button")
                    ) {
                        Text("Cockpit", maxLines = 1)
                    }
                }
            }
        }
        // Vehicle Brand & Model Selector (Cascading Dropdowns)
        item {
            val matchedPreset = remember(vehicleName) { resolveVehiclePreset(vehicleName) }
            var selectedBrand by remember(matchedPreset) {
                mutableStateOf(matchedPreset?.brand ?: SRI_LANKAN_VEHICLE_BRANDS.first())
            }
            val brandModels = remember(selectedBrand) { modelsForBrand(selectedBrand) }
            var brandMenuExpanded by remember { mutableStateOf(false) }
            var modelMenuExpanded by remember { mutableStateOf(false) }

            fun applyVehiclePreset(preset: VehiclePreset) {
                vehicleName = preset.name
                powertrainType = preset.powertrain
                val newTankCap = if (preset.powertrain != PowertrainType.EV) preset.tankCapacity else (tankCapacityInput.toDoubleOrNull() ?: profile.tankCapacityLiters)
                val newFuel = if (preset.powertrain != PowertrainType.EV) preset.defaultFuel else currentFuelSlider.toDouble()
                val newBatCap = if (preset.powertrain != PowertrainType.FUEL && preset.batteryCap > 0.0) preset.batteryCap else (batteryCapacityInput.toDoubleOrNull() ?: profile.batteryCapacityKwh)
                val newBat = if (preset.powertrain != PowertrainType.FUEL && preset.batteryCap > 0.0) preset.defaultBattery else currentBatterySlider.toDouble()
                val newEconFuel = if (preset.powertrain != PowertrainType.EV) preset.baselineL else (baselineEconInput.toDoubleOrNull() ?: profile.baselineLPer100Km)
                val newEconEv = if (preset.powertrain != PowertrainType.FUEL) preset.baselineKwh else (baselineEvEconInput.toDoubleOrNull() ?: profile.baselineKwhPer100Km)

                if (preset.powertrain != PowertrainType.EV) {
                    tankCapacityInput = String.format(Locale.US, "%.1f", preset.tankCapacity)
                    currentFuelSlider = preset.defaultFuel.toFloat()
                    baselineEconInput = String.format(Locale.US, "%.1f", preset.baselineL)
                }
                if (preset.powertrain != PowertrainType.FUEL && preset.batteryCap > 0.0) {
                    batteryCapacityInput = String.format(Locale.US, "%.1f", preset.batteryCap)
                    currentBatterySlider = preset.defaultBattery.toFloat()
                    baselineEvEconInput = String.format(Locale.US, "%.1f", preset.baselineKwh)
                }

                onSaveProfile(
                    preset.name,
                    preset.powertrain,
                    newTankCap.coerceIn(10.0, 200.0),
                    newFuel.coerceIn(0.0, newTankCap.coerceIn(10.0, 200.0)),
                    newBatCap.coerceIn(5.0, 250.0),
                    newBat.coerceIn(0.0, newBatCap.coerceIn(5.0, 250.0)),
                    odometerInput.toDoubleOrNull() ?: profile.odometerKm,
                    newEconFuel.coerceIn(1.0, 40.0),
                    newEconEv.coerceIn(4.0, 60.0),
                    defaultFuelPriceInput.toDoubleOrNull() ?: profile.defaultFuelPricePerLiter,
                    defaultElecPriceInput.toDoubleOrNull() ?: profile.defaultElectricityPricePerKwh,
                    currencyInput.ifBlank { "Rs." },
                    countryCode,
                    timezoneId,
                    unitSystem,
                    selectedLook,
                    selectedWallpaper,
                    selectedGaugeStyle,
                    selectedThemeMode,
                    darkMode,
                    keepScreenAwake,
                    headlightMode
                )
                selectedColorHex = 0L
                onUpdateVehicleColor(0L)
                onShowMessage("Selected ${preset.name}")
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                shape = RoundedCornerShape(lookSpec.cardCornerRadius),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = lookSpec.cardBorderAlpha)),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = maxCardWidth)
                    .cockpitSharedBounds("shared_vehicle_profile_card")
                    .testTag("settings_vehicle_card")
            ) {
                Column(
                    modifier = Modifier.padding(cardInnerPad),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Select Vehicle Brand & Model",
                                style = MaterialTheme.typography.titleLarge
                            )
                            Text(
                                text = "Choose a Brand and Model (Toyota, Suzuki, Renault, Micro, Daihatsu & more) to update the Home 2D vehicle and specs.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (matchedPreset != null) {
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(50)
                            ) {
                                Text(
                                    text = matchedPreset.bodyStyle.label,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }

                    @OptIn(ExperimentalMaterial3Api::class)
                    @Composable
                    fun BrandAndModelDropdowns(rowMode: Boolean) {
                        val brandField: @Composable (Modifier) -> Unit = { mod ->
                            ExposedDropdownMenuBox(
                                expanded = brandMenuExpanded,
                                onExpandedChange = { brandMenuExpanded = !brandMenuExpanded },
                                modifier = mod
                            ) {
                                OutlinedTextField(
                                    value = selectedBrand,
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text("Vehicle Brand") },
                                    trailingIcon = {
                                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = brandMenuExpanded)
                                    },
                                    colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                                    singleLine = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                        .testTag("brand_dropdown")
                                )
                                ExposedDropdownMenu(
                                    expanded = brandMenuExpanded,
                                    onDismissRequest = { brandMenuExpanded = false }
                                ) {
                                    SRI_LANKAN_VEHICLE_BRANDS.forEach { brand ->
                                        DropdownMenuItem(
                                            text = { Text(brand) },
                                            onClick = {
                                                selectedBrand = brand
                                                brandMenuExpanded = false
                                                modelsForBrand(brand).firstOrNull()?.let { firstModel ->
                                                    applyVehiclePreset(firstModel)
                                                }
                                            },
                                            contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding
                                        )
                                    }
                                }
                            }
                        }

                        val currentModelDisplay = matchedPreset?.takeIf {
                            it.brand.equals(selectedBrand, ignoreCase = true)
                        }?.let { "${it.model} (${it.powertrain.shortLabel} · ${it.bodyStyle.label})" }
                            ?: brandModels.firstOrNull()?.let { "${it.model} (${it.powertrain.shortLabel})" }
                            ?: vehicleName

                        val modelField: @Composable (Modifier) -> Unit = { mod ->
                            ExposedDropdownMenuBox(
                                expanded = modelMenuExpanded,
                                onExpandedChange = { modelMenuExpanded = !modelMenuExpanded },
                                modifier = mod
                            ) {
                                OutlinedTextField(
                                    value = currentModelDisplay,
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text("Vehicle Model") },
                                    trailingIcon = {
                                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = modelMenuExpanded)
                                    },
                                    colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                                    singleLine = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                        .testTag("model_dropdown")
                                )
                                ExposedDropdownMenu(
                                    expanded = modelMenuExpanded,
                                    onDismissRequest = { modelMenuExpanded = false }
                                ) {
                                    brandModels.forEach { preset ->
                                        DropdownMenuItem(
                                            text = {
                                                Text("${preset.model} (${preset.powertrain.shortLabel} · ${preset.bodyStyle.label})")
                                            },
                                            onClick = {
                                                modelMenuExpanded = false
                                                applyVehiclePreset(preset)
                                            },
                                            contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding
                                        )
                                    }
                                }
                            }
                        }

                        if (rowMode) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                brandField(Modifier.weight(0.44f))
                                modelField(Modifier.weight(0.56f))
                            }
                        } else {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                brandField(Modifier.fillMaxWidth())
                                modelField(Modifier.fillMaxWidth())
                            }
                        }
                    }

                    BrandAndModelDropdowns(rowMode = viewport.isLandscapeSplit)

                    val marketColors = remember(vehicleName) { marketColorsForVehicle(vehicleName) }
                    val activeColorOption = remember(marketColors, selectedColorHex) {
                        marketColors.firstOrNull { it.hex == selectedColorHex } ?: marketColors.first()
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("vehicle_color_palette_section"),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Vehicle Market Color",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceContainerHighest,
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                            ) {
                                Text(
                                    text = activeColorOption.name,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            marketColors.forEach { option ->
                                val isSelected = option.hex == selectedColorHex ||
                                    (selectedColorHex == 0L && option.hex == 0L)
                                val ringColor = if (isSelected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                                }
                                val checkTint = if (option.color.luminance() > 0.55f) {
                                    Color(0xFF0F172A)
                                } else {
                                    Color.White
                                }
                                val safeTag = option.name.lowercase(Locale.ENGLISH).replace(" ", "_")

                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .clickable {
                                            selectedColorHex = option.hex
                                            onUpdateVehicleColor(option.hex)
                                        }
                                        .semantics { contentDescription = "Select ${option.name} paint color" }
                                        .testTag("vehicle_color_swatch_$safeTag")
                                ) {
                                    Surface(
                                        color = option.color,
                                        shape = CircleShape,
                                        border = BorderStroke(
                                            width = if (isSelected) 3.dp else 1.5.dp,
                                            color = ringColor
                                        ),
                                        shadowElevation = if (isSelected) 4.dp else 1.dp,
                                        modifier = Modifier.size(if (isSelected) 38.dp else 34.dp)
                                    ) {
                                        if (isSelected) {
                                            Box(
                                                contentAlignment = Alignment.Center,
                                                modifier = Modifier.fillMaxSize()
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Check,
                                                    contentDescription = "Selected ${option.name}",
                                                    tint = checkTint,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.72f),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(
                            1.dp,
                            MaterialTheme.colorScheme.outline.copy(alpha = 0.24f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(if (viewport.isTightHeight) 118.dp else 136.dp)
                            .testTag("settings_vehicle_preview")
                    ) {
                        VehicleCenterpieceStage(
                            look = selectedLook,
                            darkTheme = automationStatus.effectiveDarkMode,
                            vehicleName = vehicleName,
                            powertrainLabel = powertrainType.shortLabel,
                            paintColorHex = selectedColorHex,
                            compact = true,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }

        // Configurable Speed Limit Alert (Haptic Pulse & Visual Border Highlight)
        item {
            SpeedLimitAlertSettingsCard(
                enabled = profile.speedLimitAlertEnabled,
                thresholdKmh = profile.speedLimitThresholdKmh,
                unitSystem = unitSystem,
                cardInnerPad = cardInnerPad,
                maxCardWidth = maxCardWidth,
                onUpdateSpeedLimitAlert = onUpdateSpeedLimitAlert
            )
        }

        // Driver Profile (Room Database: Preferences, Default Routes & Driving Hours)
        item {
            DriverProfileSettingsCard(
                driverProfile = driverProfile,
                powertrainType = powertrainType,
                unitSystem = unitSystem,
                destinations = destinations,
                isBusy = isBusy,
                cardInnerPad = cardInnerPad,
                maxCardWidth = maxCardWidth,
                onSaveDriverProfile = onSaveDriverProfile,
                onLaunchDefaultRoute = onLaunchDefaultRoute
            )
        }

        // Infotainment Looks Selector (Skyline / Sport / Classic)
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                shape = RoundedCornerShape(lookSpec.cardCornerRadius),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = lookSpec.cardBorderAlpha)),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = maxCardWidth)
            ) {
                Column(
                    modifier = Modifier.padding(cardInnerPad),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Cockpit Style & Theme",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "Cockpit Style (Home Layout)",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )

                    if (viewport.isLandscapeSplit) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(if (viewport.isCompactWidth) 8.dp else 10.dp)
                        ) {
                            CockpitStyle.entries.forEach { style ->
                                CockpitStyleOptionCard(
                                    style = style,
                                    isSelected = selectedStyle == style,
                                    compact = viewport.isCompactWidth || viewport.isTightHeight,
                                    onClick = {
                                        selectedStyle = style
                                        onSelectStyle(style)
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    } else {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val styleEntries = CockpitStyle.entries
                            for (i in styleEntries.indices step 2) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    for (j in 0..1) {
                                        val style = styleEntries.getOrNull(i + j)
                                        if (style != null) {
                                            CockpitStyleOptionCard(
                                                style = style,
                                                isSelected = selectedStyle == style,
                                                compact = true,
                                                onClick = {
                                                    selectedStyle = style
                                                    onSelectStyle(style)
                                                },
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.22f))

                    Text(
                        text = "Cockpit Theme",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )

                    if (viewport.isLandscapeSplit) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(if (viewport.isCompactWidth) 8.dp else 12.dp)
                        ) {
                            CockpitLook.entries.forEachIndexed { index, look ->
                                CockpitLookOptionCard(
                                    index = index + 1,
                                    look = look,
                                    isSelected = selectedLook == look,
                                    compact = viewport.isCompactWidth || viewport.isTightHeight,
                                    onClick = {
                                        selectedLook = look
                                        onSelectLook(look)
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    } else {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CockpitLook.entries.forEachIndexed { index, look ->
                                CockpitLookOptionCard(
                                    index = index + 1,
                                    look = look,
                                    isSelected = selectedLook == look,
                                    compact = true,
                                    onClick = {
                                        selectedLook = look
                                        onSelectLook(look)
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }



                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Display Mode",
                                style = MaterialTheme.typography.titleLarge
                            )
                            Text(
                                text = "Switch between 'Day' (bright, high-contrast) and 'Night' (deep navy, dim red highlights) color palettes",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        val isNightMode = if (selectedThemeMode == DisplayThemeMode.MANUAL) darkMode else automationStatus.effectiveDarkMode
                        Switch(
                            checked = isNightMode,
                            onCheckedChange = { nightChecked ->
                                selectedThemeMode = DisplayThemeMode.MANUAL
                                darkMode = nightChecked
                                onSelectThemeMode(DisplayThemeMode.MANUAL, nightChecked)
                            },
                            thumbContent = {
                                Icon(
                                    imageVector = if (isNightMode) Icons.Rounded.DarkMode else Icons.Rounded.LightMode,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            modifier = Modifier.testTag("display_mode_toggle")
                        )
                    }

                    // Interactive Day & Night Palette Selection Cards
                    val currentIsNight = if (selectedThemeMode == DisplayThemeMode.MANUAL) darkMode else automationStatus.effectiveDarkMode
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Day Palette Card (Bright, High-Contrast)
                        Surface(
                            color = Color(0xFFFFFFFF),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(
                                width = if (!currentIsNight) 2.dp else 1.dp,
                                color = if (!currentIsNight) Color(0xFF0F172A) else Color(0xFFCBD5E1)
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    selectedThemeMode = DisplayThemeMode.MANUAL
                                    darkMode = false
                                    onSelectThemeMode(DisplayThemeMode.MANUAL, false)
                                }
                                .testTag("display_mode_day")
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.LightMode,
                                        contentDescription = "Day Mode",
                                        tint = Color(0xFFEA580C),
                                        modifier = Modifier.size(20.dp)
                                    )
                                    if (!currentIsNight) {
                                        Surface(
                                            color = Color(0xFF0F172A),
                                            shape = RoundedCornerShape(50)
                                        ) {
                                            Text(
                                                text = "ACTIVE",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White,
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = "Day",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF020617)
                                )
                                Text(
                                    text = "Bright · High-Contrast",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFF334155)
                                )
                            }
                        }

                        // Night Palette Card ('Premium Obsidian', Champagne Gold Highlights)
                        Surface(
                            color = Color(0xFF15171A),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(
                                width = if (currentIsNight) 2.dp else 1.dp,
                                color = if (currentIsNight) Color(0xFFC6A66B) else Color(0xFF252B32)
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    selectedThemeMode = DisplayThemeMode.MANUAL
                                    darkMode = true
                                    onSelectThemeMode(DisplayThemeMode.MANUAL, true)
                                }
                                .testTag("display_mode_night")
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.DarkMode,
                                        contentDescription = "Night Mode",
                                        tint = Color(0xFFE2C78E),
                                        modifier = Modifier.size(20.dp)
                                    )
                                    if (currentIsNight) {
                                        Surface(
                                            color = Color(0xFFC6A66B),
                                            shape = RoundedCornerShape(50)
                                        ) {
                                            Text(
                                                text = "ACTIVE",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFF15171A),
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = "Night",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFF3DFB7)
                                )
                                Text(
                                    text = "Obsidian · Champagne Gold",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFFCDB994)
                                )
                            }
                        }
                    }

                    // Optional Sensor Automation Controls
                    Text(
                        text = "Automation Schedule & Sensor Modes",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        DisplayThemeMode.entries.forEach { mode ->
                            val icon = when (mode) {
                                DisplayThemeMode.AUTO -> Icons.Rounded.BrightnessAuto
                                DisplayThemeMode.TIME_SCHEDULE -> Icons.Rounded.Schedule
                                DisplayThemeMode.HEADLIGHT_SENSOR -> Icons.Rounded.Sensors
                                DisplayThemeMode.MANUAL -> if (automationStatus.effectiveDarkMode) Icons.Rounded.DarkMode else Icons.Rounded.LightMode
                            }
                            FilterChip(
                                selected = selectedThemeMode == mode,
                                onClick = {
                                    selectedThemeMode = mode
                                    onSelectThemeMode(mode, null)
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                label = { Text(mode.shortLabel) },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("theme_mode_${mode.name.lowercase(Locale.ENGLISH)}")
                            )
                        }
                    }

                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ambient_light_sensor_banner")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Text(
                                        text = "Active Status: ${automationStatus.activeTriggerReason}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.primary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    val luxText = automationStatus.ambientLux?.let { "${it.roundToInt()} lx" }
                                        ?: if (automationStatus.hasLightSensor) "Reading cabin light…" else "Clock & Car mode"
                                    val headlightText = if (automationStatus.carNightModeActive) "Headlights ON" else "Headlights OFF"
                                    Text(
                                        text = "$headlightText • Light Sensor: $luxText • ${automationStatus.timeOfDayPhase.label} • Sunset ${automationStatus.sunsetLabel}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Surface(
                                    color = if (automationStatus.effectiveDarkMode) {
                                        MaterialTheme.colorScheme.primaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.secondaryContainer
                                    },
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Text(
                                        text = if (automationStatus.effectiveDarkMode) "NIGHT" else "DAY",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (automationStatus.effectiveDarkMode) {
                                            MaterialTheme.colorScheme.onPrimaryContainer
                                        } else {
                                            MaterialTheme.colorScheme.onSecondaryContainer
                                        },
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        maxLines = 1
                                    )
                                }
                            }

                            HorizontalDivider(
                                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.22f)
                            )

                            // Interactive Ambient Light Sensor Live Testing Slider
                            var simLux by remember(automationStatus.ambientLux) {
                                mutableFloatStateOf(
                                    automationStatus.ambientLux ?: if (automationStatus.effectiveDarkMode) 15f else 280f
                                )
                            }
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.18f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Ambient Light Sensor Testing",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            text = "${simLux.roundToInt()} lx • ${if (simLux < 40f) "Night (<40 lx)" else if (simLux >= 110f) "Day (>=110 lx)" else "Hysteresis"}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1
                                        )
                                    }
                                    Slider(
                                        value = simLux,
                                        onValueChange = { newVal ->
                                            simLux = newVal
                                            onSimulateAmbientLux(newVal)
                                        },
                                        valueRange = 0f..500f,
                                        colors = SliderDefaults.colors(
                                            thumbColor = MaterialTheme.colorScheme.primary,
                                            activeTrackColor = MaterialTheme.colorScheme.primary
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 36.dp)
                                            .testTag("garage_ambient_lux_slider")
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Headlight Illumination Override Settings Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                shape = RoundedCornerShape(lookSpec.cardCornerRadius),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = lookSpec.cardBorderAlpha)),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = maxCardWidth)
            ) {
                Column(
                    modifier = Modifier.padding(cardInnerPad),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Headlight Illumination Override",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = "Force enable or disable vehicle headlights, overriding automatic day/night sensors",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("AUTO" to "Auto Sensor", "FORCE_ON" to "Force ON", "FORCE_OFF" to "Force OFF").forEach { (modeVal, modeLabel) ->
                            val isSelected = headlightMode == modeVal
                            FilterChip(
                                selected = isSelected,
                                onClick = { headlightMode = modeVal },
                                label = { Text(modeLabel) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("headlight_mode_$modeVal")
                            )
                        }
                    }
                }
            }
        }

        // Circular Telemetry Gauge Visual Style Settings Menu
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                shape = RoundedCornerShape(lookSpec.cardCornerRadius),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = lookSpec.cardBorderAlpha)),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = maxCardWidth)
            ) {
                Column(
                    modifier = Modifier.padding(cardInnerPad),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Telemetry Gauge Style",
                                style = MaterialTheme.typography.titleLarge
                            )
                            Text(
                                text = "Switch home speedometer between Circular dials and Digit Telemetry",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = selectedGaugeStyle.label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }

                    if (viewport.isLandscapeSplit) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                shape = RoundedCornerShape(18.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
                                modifier = Modifier
                                    .width(if (viewport.isCompactWidth) 146.dp else 168.dp)
                                    .cockpitSharedBounds("shared_speed_gauge_cluster")
                                    .testTag("settings_gauge_preview_card")
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    if (selectedGaugeStyle.isCircular) {
                                        CircularTelemetryClusterGauge(
                                            speedKmh = 84f,
                                            rpm = 3850,
                                            maxRpm = 7000,
                                            gearLabel = "D4",
                                            unitSystem = unitSystem,
                                            look = selectedLook,
                                            gaugeStyle = selectedGaugeStyle,
                                            powertrain = powertrainType,
                                            maxDiameterOverride = if (viewport.isCompactWidth) 124.dp else 140.dp
                                        )
                                    } else {
                                        DigitalSpeedometerDisplay(
                                            speedKmh = 84f,
                                            unitSystem = unitSystem,
                                            powertrain = powertrainType,
                                            rpm = 3850,
                                            gearLabel = "D4",
                                            compactPreview = true,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(126.dp)
                                        )
                                    }
                                    Text(
                                        text = if (selectedGaugeStyle.isCircular) "Circular Preview" else "Digit Preview",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                val styles = GaugeStyle.entries
                                for (rowStart in styles.indices step 2) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        for (offset in 0..1) {
                                            val style = styles.getOrNull(rowStart + offset)
                                            if (style != null) {
                                                GaugeStyleOptionCard(
                                                    style = style,
                                                    isSelected = selectedGaugeStyle == style,
                                                    compact = viewport.isCompactWidth || viewport.isTightHeight,
                                                    onClick = {
                                                        selectedGaugeStyle = style
                                                        onSelectGaugeStyle(style)
                                                    },
                                                    modifier = Modifier.weight(1f)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                shape = RoundedCornerShape(18.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .cockpitSharedBounds("shared_speed_gauge_cluster")
                                    .testTag("settings_gauge_preview_card")
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (selectedGaugeStyle.isCircular) {
                                        CircularTelemetryClusterGauge(
                                            speedKmh = 84f,
                                            rpm = 3850,
                                            maxRpm = 7000,
                                            gearLabel = "D4",
                                            unitSystem = unitSystem,
                                            look = selectedLook,
                                            gaugeStyle = selectedGaugeStyle,
                                            powertrain = powertrainType,
                                            maxDiameterOverride = 136.dp
                                        )
                                    } else {
                                        DigitalSpeedometerDisplay(
                                            speedKmh = 84f,
                                            unitSystem = unitSystem,
                                            powertrain = powertrainType,
                                            rpm = 3850,
                                            gearLabel = "D4",
                                            compactPreview = true,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(128.dp)
                                        )
                                    }
                                }
                            }
                            GaugeStyle.entries.forEach { style ->
                                GaugeStyleOptionCard(
                                    style = style,
                                    isSelected = selectedGaugeStyle == style,
                                    compact = true,
                                    onClick = {
                                        selectedGaugeStyle = style
                                        onSelectGaugeStyle(style)
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }
            }
        }

        // Powertrain, Energy & Sri Lanka Localization Calibration
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                shape = RoundedCornerShape(lookSpec.cardCornerRadius),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = lookSpec.cardBorderAlpha)),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = maxCardWidth)
            ) {
                Column(
                    modifier = Modifier.padding(cardInnerPad),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Vehicle & Powertrain Setup",
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable {
                                    countryCode = "LK"
                                    currencyInput = "Rs."
                                    timezoneId = "Asia/Colombo"
                                    unitSystem = UnitSystem.METRIC
                                    defaultFuelPriceInput = "340.00"
                                    defaultElecPriceInput = "90.00"
                                    onShowMessage("Sri Lanka (LKR · SLST) defaults applied")
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.Public,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "Sri Lanka (LK • Rs. • SLST)",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        PowertrainType.entries.forEach { pt ->
                            FilterChip(
                                selected = powertrainType == pt,
                                onClick = { powertrainType = pt },
                                label = { Text(pt.label) }
                            )
                        }
                    }

                    if (viewport.isLandscapeSplit) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedTextField(
                                value = vehicleName,
                                onValueChange = { vehicleName = it.take(60) },
                                label = { Text("Vehicle Name / Model") },
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1.4f)
                                    .testTag("garage_vehicle_name_input")
                            )
                            OutlinedTextField(
                                value = odometerInput,
                                onValueChange = { odometerInput = it },
                                label = { Text("Odometer (km)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = currencyInput,
                                onValueChange = { currencyInput = it.take(6) },
                                label = { Text("Currency") },
                                singleLine = true,
                                modifier = Modifier.weight(0.65f)
                            )
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = vehicleName,
                                onValueChange = { vehicleName = it.take(60) },
                                label = { Text("Vehicle Name / Model") },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("garage_vehicle_name_input")
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = odometerInput,
                                    onValueChange = { odometerInput = it },
                                    label = { Text("Odometer (km)") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    singleLine = true,
                                    modifier = Modifier.weight(1.3f)
                                )
                                OutlinedTextField(
                                    value = currencyInput,
                                    onValueChange = { currencyInput = it.take(6) },
                                    label = { Text("Currency") },
                                    singleLine = true,
                                    modifier = Modifier.weight(0.7f)
                                )
                            }
                        }
                    }

                    if (powertrainType != PowertrainType.EV) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedTextField(
                                value = tankCapacityInput,
                                onValueChange = { tankCapacityInput = it },
                                label = { Text("Tank Capacity (L)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = baselineEconInput,
                                onValueChange = { baselineEconInput = it },
                                label = { Text("Avg L/100km") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = defaultFuelPriceInput,
                                onValueChange = { defaultFuelPriceInput = it },
                                label = { Text("Fuel Price / L ($currencyInput)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Current Fuel Tank Level", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = String.format(Locale.US, "%.1f / %.0f L", currentFuelSlider, maxTankCap),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Slider(
                                value = currentFuelSlider.coerceIn(0f, maxTankCap),
                                onValueChange = { currentFuelSlider = it },
                                valueRange = 0f..maxTankCap
                            )
                        }
                    }

                    if (powertrainType != PowertrainType.FUEL) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedTextField(
                                value = batteryCapacityInput,
                                onValueChange = { batteryCapacityInput = it },
                                label = { Text("Battery Pack (kWh)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = baselineEvEconInput,
                                onValueChange = { baselineEvEconInput = it },
                                label = { Text("Avg kWh/100km") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = defaultElecPriceInput,
                                onValueChange = { defaultElecPriceInput = it },
                                label = { Text("Charge Rate / kWh ($currencyInput)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Current EV Battery State", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = String.format(Locale.US, "%.1f / %.0f kWh", currentBatterySlider, maxBatCap),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Slider(
                                value = currentBatterySlider.coerceIn(0f, maxBatCap),
                                onValueChange = { currentBatterySlider = it },
                                valueRange = 0f..maxBatCap
                            )
                        }
                    }

                    if (viewport.isLandscapeSplit && !viewport.isCompactWidth) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                UnitSystem.entries.forEach { sys ->
                                    FilterChip(
                                        selected = unitSystem == sys,
                                        onClick = { unitSystem = sys },
                                        label = {
                                            Text(
                                                if (sys == UnitSystem.METRIC) "Metric (km/h, L)"
                                                else "Imperial (mph, gal)"
                                            )
                                        }
                                    )
                                }
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text("Keep Screen Awake", style = MaterialTheme.typography.titleMedium)
                                Switch(
                                    checked = keepScreenAwake,
                                    onCheckedChange = { keepScreenAwake = it }
                                )
                            }
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                UnitSystem.entries.forEach { sys ->
                                    FilterChip(
                                        selected = unitSystem == sys,
                                        onClick = { unitSystem = sys },
                                        label = {
                                            Text(
                                                if (sys == UnitSystem.METRIC) "Metric (km/h, L)"
                                                else "Imperial (mph, gal)"
                                            )
                                        }
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Keep Screen Awake", style = MaterialTheme.typography.titleMedium)
                                Switch(
                                    checked = keepScreenAwake,
                                    onCheckedChange = { keepScreenAwake = it }
                                )
                            }
                        }
                    }

                    if (validationError != null) {
                        Text(
                            text = validationError!!,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }

                    Button(
                        onClick = {
                            val name = vehicleName.trim()
                            val cap = tankCapacityInput.toDoubleOrNull() ?: profile.tankCapacityLiters
                            val batCap = batteryCapacityInput.toDoubleOrNull() ?: profile.batteryCapacityKwh
                            val odo = odometerInput.toDoubleOrNull()
                            val econFuel = baselineEconInput.toDoubleOrNull() ?: profile.baselineLPer100Km
                            val econEv = baselineEvEconInput.toDoubleOrNull() ?: profile.baselineKwhPer100Km
                            val fuelPrice = defaultFuelPriceInput.toDoubleOrNull() ?: 0.0
                            val elecPrice = defaultElecPriceInput.toDoubleOrNull() ?: 0.0
                            when {
                                name.isEmpty() -> validationError = "Vehicle name cannot be empty."
                                cap < 10.0 || cap > 200.0 ->
                                    validationError = "Tank capacity must be between 10 and 200 L."
                                batCap < 5.0 || batCap > 250.0 ->
                                    validationError = "Battery capacity must be between 5 and 250 kWh."
                                odo == null || odo < 0.0 || odo > 2000000.0 ->
                                    validationError = "Enter a valid odometer reading."
                                econFuel < 1.0 || econFuel > 40.0 ->
                                    validationError = "Fuel consumption must be 1 to 40 L/100km."
                                econEv < 4.0 || econEv > 60.0 ->
                                    validationError = "EV consumption must be 4 to 60 kWh/100km."
                                else -> {
                                    validationError = null
                                    onSaveProfile(
                                        name,
                                        powertrainType,
                                        cap,
                                        currentFuelSlider.toDouble().coerceIn(0.0, cap),
                                        batCap,
                                        currentBatterySlider.toDouble().coerceIn(0.0, batCap),
                                        odo,
                                        econFuel,
                                        econEv,
                                        fuelPrice.coerceIn(0.0, 50000.0),
                                        elecPrice.coerceIn(0.0, 10000.0),
                                        currencyInput.ifBlank { "Rs." },
                                        countryCode,
                                        timezoneId,
                                        unitSystem,
                                        selectedLook,
                                        selectedWallpaper,
                                        selectedGaugeStyle,
                                        selectedThemeMode,
                                        darkMode,
                                                                                 keepScreenAwake,
                                         headlightMode
                                    )
                                }
                            }
                        },
                        enabled = !isBusy,
                        shape = RoundedCornerShape(lookSpec.buttonCornerRadius),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("save_garage_button")
                    ) {
                        Icon(Icons.Rounded.Check, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Save Vehicle & Head-Unit Settings")
                    }
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                shape = RoundedCornerShape(lookSpec.cardCornerRadius),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = lookSpec.cardBorderAlpha)),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = maxCardWidth)
            ) {
                Column(
                    modifier = Modifier.padding(cardInnerPad),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Vehicle Head-Unit Integrations",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = "Configure ORYNTIQ ONE as your car's default Home launcher and sync live track info from Spotify and YouTube Music.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        FilledTonalButton(
                            onClick = {
                                onShowMessage("ORYNTIQ ONE in-app cockpit shell active — no external handoffs")
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Icon(Icons.Rounded.Home, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("Cockpit Launcher", maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        FilledTonalButton(
                            onClick = {
                                onShowMessage("Embedded Spotify, YouTube Music & YouTube deck active inside ORYNTIQ ONE")
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Icon(
                                Icons.Rounded.Link,
                                contentDescription = null,
                                tint = EmeraldEco
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                "Media Deck: ON",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                onShowMessage("Bluetooth & Hands-Free Call audio bridged inside ORYNTIQ ONE")
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f).height(46.dp)
                        ) {
                            Icon(Icons.Rounded.Bluetooth, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("Bluetooth Audio", maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        OutlinedButton(
                            onClick = {
                                onShowMessage("Connected head-unit Wi-Fi & Cellular link active")
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f).height(46.dp)
                        ) {
                            Icon(Icons.Rounded.Wifi, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("Wi-Fi Telemetry", maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CockpitStyleOptionCard(
    style: CockpitStyle,
    isSelected: Boolean,
    compact: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.42f)
    Surface(
        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer
        else MaterialTheme.colorScheme.surfaceContainerHigh,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(
            width = if (isSelected) 1.8.dp else 1.dp,
            color = if (isSelected) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
        ),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("cockpit_style_option_${style.name.lowercase(Locale.ENGLISH)}")
    ) {
        Column(
            modifier = Modifier.padding(if (compact) 10.dp else 12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = style.label,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (isSelected) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = "Selected Style",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            // Mini proportional 3-partition wireframe diagram
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(34.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.65f))
                    .padding(4.dp)
            ) {
                when (style) {
                    CockpitStyle.DYNAMIC -> {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(0.285f)
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(activeColor.copy(alpha = 0.32f))
                            )
                            Box(
                                modifier = Modifier
                                    .weight(0.43f)
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(activeColor.copy(alpha = 0.55f))
                            )
                            Column(
                                modifier = Modifier
                                    .weight(0.285f)
                                    .fillMaxSize(),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Box(Modifier.weight(1f).fillMaxWidth().clip(RoundedCornerShape(3.dp)).background(activeColor.copy(alpha = 0.32f)))
                                Box(Modifier.weight(1f).fillMaxWidth().clip(RoundedCornerShape(3.dp)).background(activeColor.copy(alpha = 0.32f)))
                                Box(Modifier.weight(1.3f).fillMaxWidth().clip(RoundedCornerShape(3.dp)).background(activeColor.copy(alpha = 0.42f)))
                            }
                        }
                    }
                    CockpitStyle.PREMIUM -> {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .weight(0.285f)
                                    .fillMaxSize(),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Box(Modifier.weight(1f).fillMaxWidth().clip(RoundedCornerShape(3.dp)).background(activeColor.copy(alpha = 0.25f)))
                                Box(Modifier.weight(1f).fillMaxWidth().clip(RoundedCornerShape(3.dp)).background(activeColor.copy(alpha = 0.38f)))
                            }
                            Box(
                                modifier = Modifier
                                    .weight(0.43f)
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(activeColor.copy(alpha = 0.55f))
                            )
                            Box(
                                modifier = Modifier
                                    .weight(0.285f)
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(activeColor.copy(alpha = 0.32f))
                            )
                        }
                    }
                    CockpitStyle.CALM -> {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(0.285f)
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(activeColor.copy(alpha = 0.35f))
                            )
                            Box(
                                modifier = Modifier
                                    .weight(0.43f)
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(activeColor.copy(alpha = 0.55f))
                            )
                            Box(
                                modifier = Modifier
                                    .weight(0.285f)
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(activeColor.copy(alpha = 0.24f))
                            )
                        }
                    }
                    CockpitStyle.CLASSIC -> {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(0.40f)
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(activeColor.copy(alpha = 0.45f))
                            )
                            Column(
                                modifier = Modifier
                                    .weight(0.60f)
                                    .fillMaxSize(),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f).fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Box(Modifier.weight(1f).fillMaxSize().clip(RoundedCornerShape(3.dp)).background(activeColor.copy(alpha = 0.32f)))
                                    Box(Modifier.weight(1f).fillMaxSize().clip(RoundedCornerShape(3.dp)).background(activeColor.copy(alpha = 0.32f)))
                                }
                                Row(
                                    modifier = Modifier.weight(1.3f).fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Box(Modifier.weight(0.32f).fillMaxSize().clip(RoundedCornerShape(3.dp)).background(activeColor.copy(alpha = 0.30f)))
                                    Box(Modifier.weight(0.68f).fillMaxSize().clip(RoundedCornerShape(3.dp)).background(activeColor.copy(alpha = 0.45f)))
                                }
                            }
                        }
                    }
                }
            }

            Text(
                text = style.subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun CockpitLookOptionCard(
    index: Int,
    look: CockpitLook,
    isSelected: Boolean,
    compact: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val swatches = when (look) {
        CockpitLook.SKYLINE -> listOf(Color(0xFF15171A), Color(0xFFF7F5F0), Color(0xFFD4AF37))
        CockpitLook.SPORT -> listOf(Color(0xFF0E1116), Color(0xFFE6E8EC), Color(0xFFE11D48), Color(0xFFD4AF37))
        CockpitLook.CLASSIC -> listOf(Color(0xFF0E1013), Color(0xFFF9F9F6), Color(0xFFD4AF37))
    }

    Surface(
        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer
        else MaterialTheme.colorScheme.surfaceContainerHigh,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(
            1.5.dp,
            if (isSelected) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
        ),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("cockpit_look_option_${look.name.lowercase(Locale.ENGLISH)}")
    ) {
        Column(
            modifier = Modifier.padding(if (compact) 10.dp else 14.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = String.format(Locale.US, "%02d. %s", index, look.label),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (isSelected) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    swatches.forEach { dotColor ->
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(dotColor)
                        )
                    }
                }
            }
            Text(
                text = "— ${look.tagline} —",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = look.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = if (compact) 2 else 3,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "Personality: ${look.personality}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.78f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun GaugeStyleOptionCard(
    style: GaugeStyle,
    isSelected: Boolean,
    compact: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer
        else MaterialTheme.colorScheme.surfaceContainerHigh,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(
            1.5.dp,
            if (isSelected) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
        ),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("gauge_style_${style.name.lowercase(Locale.ENGLISH)}")
    ) {
        Column(
            modifier = Modifier.padding(if (compact) 10.dp else 12.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = style.label,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (isSelected) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Surface(
                        color = if (style.isCircular) {
                            MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.72f)
                        } else {
                            MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.78f)
                        },
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = if (style.isCircular) "CIRCULAR" else "DIGIT",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                        )
                    }
                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = "Selected Gauge Style",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
            Text(
                text = style.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun DriverProfileSettingsCard(
    driverProfile: DriverProfile,
    powertrainType: PowertrainType,
    unitSystem: UnitSystem,
    destinations: List<QuickDestination>,
    isBusy: Boolean,
    cardInnerPad: androidx.compose.ui.unit.Dp,
    maxCardWidth: androidx.compose.ui.unit.Dp,
    onSaveDriverProfile: (
        driverName: String,
        preferredDriveMode: DriveModePreference,
        preferredCruiseSpeedKmh: Int,
        preferredFuelGrade: FuelGrade,
        ecoCoachingEnabled: Boolean,
        defaultRouteLabel: String,
        defaultRouteQuery: String,
        autoLoadDefaultRoute: Boolean,
        totalDrivingHours: Double
    ) -> Unit,
    onLaunchDefaultRoute: () -> Unit
) {
    val lookSpec = LocalCockpitLookSpec.current
    val viewport = LocalCockpitViewportSpec.current

    var driverName by remember(driverProfile.driverName) {
        mutableStateOf(driverProfile.driverName)
    }
    var driveMode by remember(driverProfile.preferredDriveMode) {
        mutableStateOf(driverProfile.resolvedDriveMode)
    }
    var cruiseSpeedSlider by remember(driverProfile.preferredCruiseSpeedKmh) {
        mutableFloatStateOf(driverProfile.preferredCruiseSpeedKmh.coerceIn(30, 150).toFloat())
    }
    var preferredGrade by remember(driverProfile.preferredFuelGrade) {
        mutableStateOf(driverProfile.resolvedPreferredFuelGrade)
    }
    var ecoCoachingEnabled by remember(driverProfile.ecoCoachingEnabled) {
        mutableStateOf(driverProfile.ecoCoachingEnabled)
    }
    var defaultRouteLabel by remember(driverProfile.defaultRouteLabel) {
        mutableStateOf(driverProfile.defaultRouteLabel)
    }
    var defaultRouteQuery by remember(driverProfile.defaultRouteQuery) {
        mutableStateOf(driverProfile.defaultRouteQuery)
    }
    var autoLoadDefaultRoute by remember(driverProfile.autoLoadDefaultRoute) {
        mutableStateOf(driverProfile.autoLoadDefaultRoute)
    }
    var totalHoursInput by remember(driverProfile.totalDrivingHours) {
        mutableStateOf(String.format(Locale.US, "%.2f", driverProfile.totalDrivingHours))
    }
    var profileError by remember { mutableStateOf<String?>(null) }

    val availableGrades = remember(powertrainType) {
        when (powertrainType) {
            PowertrainType.EV -> FuelGrade.evGrades()
            PowertrainType.HYBRID -> FuelGrade.fuelGrades() + FuelGrade.evGrades().filter { it != FuelGrade.OTHER }
            PowertrainType.FUEL -> FuelGrade.fuelGrades()
        }
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        shape = RoundedCornerShape(lookSpec.cardCornerRadius),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = lookSpec.cardBorderAlpha)),
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = maxCardWidth)
            .testTag("driver_profile_card")
    ) {
        Column(
            modifier = Modifier.padding(cardInnerPad),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = CircleShape,
                        modifier = Modifier.size(38.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Person,
                                contentDescription = "Driver Profile",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Column {
                        Text(
                            text = "Driver Profile",
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            text = "Personalized vehicle preferences, default routes & driving hours (Room DB)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Surface(
                    color = EmeraldEco.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, EmeraldEco.copy(alpha = 0.45f))
                ) {
                    Text(
                        text = String.format(Locale.US, "%.1f hrs", driverProfile.totalDrivingHours),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldEco,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            if (viewport.isLandscapeSplit) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = driverName,
                        onValueChange = { driverName = it.take(48) },
                        label = { Text("Driver Name") },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1.4f)
                            .testTag("driver_name_input")
                    )
                    OutlinedTextField(
                        value = totalHoursInput,
                        onValueChange = { totalHoursInput = it },
                        label = { Text("Total Driving Hours") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("driver_total_hours_input")
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = driverName,
                        onValueChange = { driverName = it.take(48) },
                        label = { Text("Driver Name") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("driver_name_input")
                    )
                    OutlinedTextField(
                        value = totalHoursInput,
                        onValueChange = { totalHoursInput = it },
                        label = { Text("Total Driving Hours (auto-updates on trips)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("driver_total_hours_input")
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Preferred Drive Mode & Telemetry Alerts",
                    style = MaterialTheme.typography.titleMedium
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DriveModePreference.entries.forEach { mode ->
                        FilterChip(
                            selected = driveMode == mode,
                            onClick = { driveMode = mode },
                            label = { Text(mode.label) },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("drive_mode_chip_${mode.name.lowercase(Locale.ENGLISH)}")
                        )
                    }
                }
                Text(
                    text = driveMode.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Column {
                val cruiseDisplay = if (unitSystem == UnitSystem.IMPERIAL) {
                    "${(cruiseSpeedSlider * 0.621371f).roundToInt()} mph"
                } else {
                    "${cruiseSpeedSlider.roundToInt()} km/h"
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Target Highway Cruise Speed", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = cruiseDisplay,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Slider(
                    value = cruiseSpeedSlider,
                    onValueChange = { cruiseSpeedSlider = it },
                    valueRange = 30f..150f,
                    modifier = Modifier.testTag("driver_cruise_speed_slider")
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = if (powertrainType == PowertrainType.EV) "Preferred Charger Type"
                    else "Preferred Fuel / Charger Grade",
                    style = MaterialTheme.typography.titleMedium
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    availableGrades.forEach { grade ->
                        FilterChip(
                            selected = preferredGrade == grade,
                            onClick = { preferredGrade = grade },
                            label = { Text(grade.label) },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Eco Coaching Alerts", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "Highlight high-efficiency RPM & fuel zones while driving",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = ecoCoachingEnabled,
                    onCheckedChange = { ecoCoachingEnabled = it },
                    modifier = Modifier.testTag("driver_eco_coaching_switch")
                )
            }

            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Default Navigation Route",
                        style = MaterialTheme.typography.titleMedium
                    )

                    if (destinations.isNotEmpty()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            destinations.forEach { dest ->
                                FilterChip(
                                    selected = defaultRouteQuery.equals(dest.addressQuery, ignoreCase = true),
                                    onClick = {
                                        defaultRouteLabel = dest.label
                                        defaultRouteQuery = dest.addressQuery
                                    },
                                    label = { Text(dest.label) },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                )
                            }
                        }
                    }

                    if (viewport.isLandscapeSplit) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedTextField(
                                value = defaultRouteLabel,
                                onValueChange = { defaultRouteLabel = it.take(40) },
                                label = { Text("Route Label (e.g. Office, Home)") },
                                singleLine = true,
                                modifier = Modifier
                                    .weight(0.4f)
                                    .testTag("driver_default_route_label_input")
                            )
                            OutlinedTextField(
                                value = defaultRouteQuery,
                                onValueChange = { defaultRouteQuery = it.take(120) },
                                label = { Text("Destination Address / Place Query") },
                                singleLine = true,
                                modifier = Modifier
                                    .weight(0.6f)
                                    .testTag("driver_default_route_query_input")
                            )
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = defaultRouteLabel,
                                onValueChange = { defaultRouteLabel = it.take(40) },
                                label = { Text("Route Label") },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("driver_default_route_label_input")
                            )
                            OutlinedTextField(
                                value = defaultRouteQuery,
                                onValueChange = { defaultRouteQuery = it.take(120) },
                                label = { Text("Destination Address / Place Query") },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("driver_default_route_query_input")
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Auto-Load Route on Startup", style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = "Automatically calculate your default route once GPS locks",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = autoLoadDefaultRoute,
                            onCheckedChange = { autoLoadDefaultRoute = it },
                            modifier = Modifier.testTag("driver_autoload_route_switch")
                        )
                    }
                }
            }

            if (profileError != null) {
                Text(
                    text = profileError!!,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FilledTonalButton(
                    onClick = onLaunchDefaultRoute,
                    shape = RoundedCornerShape(lookSpec.buttonCornerRadius),
                    modifier = Modifier
                        .weight(0.42f)
                        .height(48.dp)
                        .testTag("launch_default_route_button")
                ) {
                    Icon(Icons.Rounded.Navigation, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Launch Route", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Button(
                    onClick = {
                        val safeName = driverName.trim()
                        val hoursVal = totalHoursInput.toDoubleOrNull()
                        when {
                            safeName.isEmpty() -> profileError = "Driver name cannot be empty."
                            hoursVal == null || hoursVal < 0.0 || hoursVal > 200_000.0 ->
                                profileError = "Enter a valid total driving hours value."
                            else -> {
                                profileError = null
                                onSaveDriverProfile(
                                    safeName,
                                    driveMode,
                                    cruiseSpeedSlider.roundToInt().coerceIn(30, 150),
                                    preferredGrade,
                                    ecoCoachingEnabled,
                                    defaultRouteLabel.trim().ifBlank { "Default Route" },
                                    defaultRouteQuery.trim(),
                                    autoLoadDefaultRoute,
                                    hoursVal
                                )
                            }
                        }
                    },
                    enabled = !isBusy,
                    shape = RoundedCornerShape(lookSpec.buttonCornerRadius),
                    modifier = Modifier
                        .weight(0.58f)
                        .height(48.dp)
                        .testTag("save_driver_profile_button")
                ) {
                    Icon(Icons.Rounded.Check, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Save Driver Profile", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

@Composable
private fun SpeedLimitAlertSettingsCard(
    enabled: Boolean,
    thresholdKmh: Int,
    unitSystem: UnitSystem,
    cardInnerPad: androidx.compose.ui.unit.Dp,
    maxCardWidth: androidx.compose.ui.unit.Dp,
    onUpdateSpeedLimitAlert: (enabled: Boolean, thresholdKmh: Int) -> Unit
) {
    val lookSpec = LocalCockpitLookSpec.current
    var alertEnabled by remember(enabled) { mutableStateOf(enabled) }
    var thresholdSlider by remember(thresholdKmh) {
        mutableFloatStateOf(thresholdKmh.coerceIn(30, 180).toFloat())
    }
    val snappedKmh = ((thresholdSlider / 5f).roundToInt() * 5).coerceIn(30, 180)
    val formattedThreshold = if (unitSystem == UnitSystem.IMPERIAL) {
        "${(snappedKmh * 0.621371f).roundToInt()} mph"
    } else {
        "$snappedKmh km/h"
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        shape = RoundedCornerShape(lookSpec.cardCornerRadius),
        border = BorderStroke(
            1.dp,
            if (alertEnabled) CrimsonAlert.copy(alpha = 0.42f)
            else MaterialTheme.colorScheme.outline.copy(alpha = lookSpec.cardBorderAlpha)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = maxCardWidth)
            .testTag("speed_limit_settings_card")
    ) {
        Column(
            modifier = Modifier.padding(cardInnerPad),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        color = if (alertEnabled) CrimsonAlert.copy(alpha = 0.16f)
                        else MaterialTheme.colorScheme.surfaceContainerHigh,
                        shape = CircleShape,
                        modifier = Modifier.size(38.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (alertEnabled) Icons.Rounded.WarningAmber else Icons.Rounded.Speed,
                                contentDescription = "Speed Limit Alert",
                                tint = if (alertEnabled) CrimsonAlert else MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Column {
                        Text(
                            text = "Speed Limit Alert",
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            text = "Trigger haptic pulse & dashboard border highlight above threshold",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Switch(
                    checked = alertEnabled,
                    onCheckedChange = { checked ->
                        alertEnabled = checked
                        onUpdateSpeedLimitAlert(checked, snappedKmh)
                    },
                    modifier = Modifier.testTag("speed_limit_alert_switch")
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Alert Threshold",
                    style = MaterialTheme.typography.titleMedium
                )
                Surface(
                    color = if (alertEnabled) CrimsonAlert.copy(alpha = 0.16f)
                    else MaterialTheme.colorScheme.surfaceContainerHigh,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(
                        1.dp,
                        if (alertEnabled) CrimsonAlert.copy(alpha = 0.48f)
                        else MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                    )
                ) {
                    Text(
                        text = if (alertEnabled) "> $formattedThreshold" else "Disabled ($formattedThreshold)",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (alertEnabled) CrimsonAlert else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                            .testTag("speed_limit_threshold_value")
                    )
                }
            }

            Slider(
                value = thresholdSlider,
                onValueChange = { thresholdSlider = it },
                onValueChangeFinished = {
                    val savedKmh = ((thresholdSlider / 5f).roundToInt() * 5).coerceIn(30, 180)
                    thresholdSlider = savedKmh.toFloat()
                    onUpdateSpeedLimitAlert(alertEnabled, savedKmh)
                },
                valueRange = 30f..180f,
                steps = 29,
                enabled = alertEnabled,
                modifier = Modifier.testTag("speed_limit_threshold_slider")
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(50, 60, 80, 100, 120).forEach { presetKmh ->
                    val label = if (unitSystem == UnitSystem.IMPERIAL) {
                        "${(presetKmh * 0.621371f).roundToInt()} mph"
                    } else {
                        "$presetKmh km/h"
                    }
                    FilterChip(
                        selected = snappedKmh == presetKmh,
                        enabled = alertEnabled,
                        onClick = {
                            thresholdSlider = presetKmh.toFloat()
                            onUpdateSpeedLimitAlert(alertEnabled, presetKmh)
                        },
                        label = { Text(label) },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("speed_limit_preset_$presetKmh")
                    )
                }
            }
        }
    }
}
