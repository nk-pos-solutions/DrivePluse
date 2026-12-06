package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.AirlineSeatReclineExtra
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.Whatshot
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CabinClimateState
import com.example.data.model.UnitSystem
import com.example.ui.theme.LocalCockpitLookSpec
import com.example.ui.theme.LocalCockpitViewportSpec
import com.example.ui.theme.OryntiqDisplayFontFamily
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun ClimateHubScreen(
    climateState: CabinClimateState,
    unitSystem: UnitSystem,
    onDriverTempChange: (Float) -> Unit,
    onPassengerTempChange: (Float) -> Unit,
    onToggleAcPower: () -> Unit,
    onToggleAuto: () -> Unit,
    onToggleSync: () -> Unit,
    onToggleMaxAc: () -> Unit,
    onToggleRecirculation: () -> Unit,
    onToggleWindshieldDefrost: () -> Unit,
    onToggleRearDefrost: () -> Unit,
    onToggleHeatedSteeringWheel: () -> Unit,
    onFanSpeedChange: (Int) -> Unit,
    onDriverSeatHeatingChange: (Int) -> Unit,
    onPassengerSeatHeatingChange: (Int) -> Unit,
    onDriverSeatCoolingChange: (Int) -> Unit,
    onPassengerSeatCoolingChange: (Int) -> Unit,
    onAirflowDirectionChange: (String) -> Unit,
    onApplyPreset: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val viewport = LocalCockpitViewportSpec.current
    val padH = viewport.horizontalPadding
    val gap = if (viewport.isTightHeight) 8.dp else 12.dp

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = padH, vertical = if (viewport.isTightHeight) 4.dp else 8.dp)
            .testTag("climate_hub_screen"),
        verticalArrangement = Arrangement.spacedBy(gap)
    ) {
        ClimateHeaderBanner(
            climateState = climateState,
            unitSystem = unitSystem,
            onToggleAcPower = onToggleAcPower,
            onApplyPreset = onApplyPreset
        )

        if (viewport.isLandscapeSplit) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(gap)
            ) {
                Column(
                    modifier = Modifier
                        .weight(0.46f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(gap)
                ) {
                    ClimateTurbineAndModesCard(
                        climateState = climateState,
                        onToggleAcPower = onToggleAcPower,
                        onToggleAuto = onToggleAuto,
                        onToggleSync = onToggleSync,
                        onToggleMaxAc = onToggleMaxAc,
                        onToggleRecirculation = onToggleRecirculation,
                        onToggleWindshieldDefrost = onToggleWindshieldDefrost,
                        onToggleRearDefrost = onToggleRearDefrost,
                        onToggleHeatedSteeringWheel = onToggleHeatedSteeringWheel
                    )

                    ClimateFanAndAirflowCard(
                        climateState = climateState,
                        onFanSpeedChange = onFanSpeedChange,
                        onAirflowDirectionChange = onAirflowDirectionChange
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(0.54f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(gap)
                ) {
                    DualZoneTemperatureCard(
                        climateState = climateState,
                        unitSystem = unitSystem,
                        onDriverTempChange = onDriverTempChange,
                        onPassengerTempChange = onPassengerTempChange,
                        onToggleSync = onToggleSync
                    )

                    SeatThermalComfortCard(
                        climateState = climateState,
                        onDriverSeatHeatingChange = onDriverSeatHeatingChange,
                        onPassengerSeatHeatingChange = onPassengerSeatHeatingChange,
                        onDriverSeatCoolingChange = onDriverSeatCoolingChange,
                        onPassengerSeatCoolingChange = onPassengerSeatCoolingChange
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(gap)
            ) {
                DualZoneTemperatureCard(
                    climateState = climateState,
                    unitSystem = unitSystem,
                    onDriverTempChange = onDriverTempChange,
                    onPassengerTempChange = onPassengerTempChange,
                    onToggleSync = onToggleSync
                )

                ClimateTurbineAndModesCard(
                    climateState = climateState,
                    onToggleAcPower = onToggleAcPower,
                    onToggleAuto = onToggleAuto,
                    onToggleSync = onToggleSync,
                    onToggleMaxAc = onToggleMaxAc,
                    onToggleRecirculation = onToggleRecirculation,
                    onToggleWindshieldDefrost = onToggleWindshieldDefrost,
                    onToggleRearDefrost = onToggleRearDefrost,
                    onToggleHeatedSteeringWheel = onToggleHeatedSteeringWheel
                )

                ClimateFanAndAirflowCard(
                    climateState = climateState,
                    onFanSpeedChange = onFanSpeedChange,
                    onAirflowDirectionChange = onAirflowDirectionChange
                )

                SeatThermalComfortCard(
                    climateState = climateState,
                    onDriverSeatHeatingChange = onDriverSeatHeatingChange,
                    onPassengerSeatHeatingChange = onPassengerSeatHeatingChange,
                    onDriverSeatCoolingChange = onDriverSeatCoolingChange,
                    onPassengerSeatCoolingChange = onPassengerSeatCoolingChange
                )
            }
        }
    }
}

@Composable
private fun ClimateHeaderBanner(
    climateState: CabinClimateState,
    unitSystem: UnitSystem,
    onToggleAcPower: () -> Unit,
    onApplyPreset: (String) -> Unit
) {
    val lookSpec = LocalCockpitLookSpec.current
    val coolCyan = Color(0xFF38BDF8)
    val warmAmber = Color(0xFFF59E0B)
    val statusAccent by animateColorAsState(
        targetValue = when {
            !climateState.acPower -> MaterialTheme.colorScheme.onSurfaceVariant
            climateState.maxAcMode -> coolCyan
            climateState.windshieldDefrost -> warmAmber
            else -> MaterialTheme.colorScheme.primary
        },
        animationSpec = tween(260),
        label = "climateHeaderAccent"
    )

    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.42f),
        shape = RoundedCornerShape(lookSpec.cardCornerRadius),
        border = BorderStroke(1.dp, statusAccent.copy(alpha = 0.38f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Surface(
                    color = statusAccent.copy(alpha = 0.16f),
                    shape = CircleShape,
                    border = BorderStroke(1.dp, statusAccent.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onToggleAcPower)
                        .minimumInteractiveComponentSize()
                        .testTag("climate_master_power_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.PowerSettingsNew,
                            contentDescription = if (climateState.acPower) "Turn Climate Off" else "Turn Climate On",
                            tint = statusAccent,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Column {
                    Text(
                        text = "CABIN CLIMATE CONTROL",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    val modeSummary = buildString {
                        append(if (climateState.acPower) "A/C Active" else "Climate Off")
                        append(" • Fan ${climateState.fanSpeedLevel}/5")
                        if (climateState.syncZones) append(" • Synced") else append(" • Dual Zone")
                        append(" • ${formatTemp(climateState.targetTemperatureCelsius, unitSystem)}")
                    }
                    Text(
                        text = modeSummary,
                        style = MaterialTheme.typography.labelSmall,
                        color = statusAccent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ClimatePresetChip(
                    label = "Auto Comfort",
                    icon = Icons.Rounded.AutoAwesome,
                    onClick = { onApplyPreset("AUTO_COMFORT") },
                    testTag = "climate_preset_auto"
                )
                ClimatePresetChip(
                    label = "Eco Breeze",
                    icon = Icons.Rounded.Air,
                    onClick = { onApplyPreset("ECO_BREEZE") },
                    testTag = "climate_preset_eco"
                )
                ClimatePresetChip(
                    label = "Clear Defog",
                    icon = Icons.Rounded.Whatshot,
                    onClick = { onApplyPreset("CLEAR_DEFOG") },
                    testTag = "climate_preset_defog"
                )
            }
        }
    }
}

@Composable
private fun ClimatePresetChip(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    testTag: String
) {
    FilledTonalButton(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        colors = ButtonDefaults.filledTonalButtonColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.65f)
        ),
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
        modifier = Modifier
            .height(36.dp)
            .minimumInteractiveComponentSize()
            .testTag(testTag)
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.width(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1
        )
    }
}

@Composable
private fun DualZoneTemperatureCard(
    climateState: CabinClimateState,
    unitSystem: UnitSystem,
    onDriverTempChange: (Float) -> Unit,
    onPassengerTempChange: (Float) -> Unit,
    onToggleSync: () -> Unit
) {
    val lookSpec = LocalCockpitLookSpec.current
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.42f),
        shape = RoundedCornerShape(lookSpec.cardCornerRadius),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.30f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Thermostat,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Dual-Zone Cabin Temperature",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                ClimateModeTogglePill(
                    label = if (climateState.syncZones) "SYNCED" else "SPLIT",
                    icon = Icons.Rounded.Sync,
                    active = climateState.syncZones,
                    activeColor = MaterialTheme.colorScheme.primary,
                    onClick = onToggleSync,
                    testTag = "climate_sync_button"
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                TemperatureZoneControl(
                    zoneTitle = "DRIVER ZONE",
                    tempCelsius = climateState.targetTemperatureCelsius,
                    unitSystem = unitSystem,
                    onTempChange = onDriverTempChange,
                    testTagPrefix = "driver",
                    modifier = Modifier.weight(1f)
                )
                TemperatureZoneControl(
                    zoneTitle = if (climateState.syncZones) "PASSENGER (SYNC)" else "PASSENGER ZONE",
                    tempCelsius = if (climateState.syncZones) climateState.targetTemperatureCelsius else climateState.passengerTemperatureCelsius,
                    unitSystem = unitSystem,
                    onTempChange = onPassengerTempChange,
                    testTagPrefix = "passenger",
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun TemperatureZoneControl(
    zoneTitle: String,
    tempCelsius: Float,
    unitSystem: UnitSystem,
    onTempChange: (Float) -> Unit,
    testTagPrefix: String,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val coolColor = Color(0xFF38BDF8)
    val warmColor = Color(0xFFF97316)
    val thermalColor = when {
        tempCelsius <= 19.5f -> coolColor
        tempCelsius >= 24.5f -> warmColor
        else -> MaterialTheme.colorScheme.primary
    }

    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.45f),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, thermalColor.copy(alpha = 0.35f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = zoneTitle,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.65f),
                    shape = CircleShape,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.30f)),
                    modifier = Modifier
                        .size(40.dp)
                        .minimumInteractiveComponentSize()
                        .clip(CircleShape)
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onTempChange((tempCelsius - 0.5f).coerceIn(16.0f, 29.0f))
                        }
                        .testTag("climate_${testTagPrefix}_temp_down")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Remove,
                            contentDescription = "Decrease $zoneTitle Temperature",
                            tint = coolColor,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Text(
                    text = formatTemp(tempCelsius, unitSystem),
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontFamily = OryntiqDisplayFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = thermalColor,
                    maxLines = 1
                )

                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.65f),
                    shape = CircleShape,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.30f)),
                    modifier = Modifier
                        .size(40.dp)
                        .minimumInteractiveComponentSize()
                        .clip(CircleShape)
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onTempChange((tempCelsius + 0.5f).coerceIn(16.0f, 29.0f))
                        }
                        .testTag("climate_${testTagPrefix}_temp_up")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "Increase $zoneTitle Temperature",
                            tint = warmColor,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Slider(
                value = tempCelsius.coerceIn(16.0f, 29.0f),
                onValueChange = { raw ->
                    val snapped = ((raw * 2f).roundToInt() / 2f).coerceIn(16.0f, 29.0f)
                    onTempChange(snapped)
                },
                valueRange = 16.0f..29.0f,
                steps = 25,
                colors = SliderDefaults.colors(
                    thumbColor = thermalColor,
                    activeTrackColor = thermalColor,
                    inactiveTrackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("climate_${testTagPrefix}_temp_slider")
            )
        }
    }
}

@Composable
private fun ClimateTurbineAndModesCard(
    climateState: CabinClimateState,
    onToggleAcPower: () -> Unit,
    onToggleAuto: () -> Unit,
    onToggleSync: () -> Unit,
    onToggleMaxAc: () -> Unit,
    onToggleRecirculation: () -> Unit,
    onToggleWindshieldDefrost: () -> Unit,
    onToggleRearDefrost: () -> Unit,
    onToggleHeatedSteeringWheel: () -> Unit
) {
    val lookSpec = LocalCockpitLookSpec.current
    val coolCyan = Color(0xFF38BDF8)
    val warmAmber = Color(0xFFF59E0B)
    val activeAccent = when {
        !climateState.acPower -> MaterialTheme.colorScheme.onSurfaceVariant
        climateState.maxAcMode -> coolCyan
        climateState.windshieldDefrost -> warmAmber
        else -> MaterialTheme.colorScheme.primary
    }

    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.42f),
        shape = RoundedCornerShape(lookSpec.cardCornerRadius),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.30f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LiveHvacTurbineVisual(
                    isActive = climateState.acPower,
                    fanSpeedLevel = climateState.fanSpeedLevel,
                    accentColor = activeAccent,
                    modifier = Modifier.size(84.dp)
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "HVAC Air & Defrost Controls",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ClimateModeTogglePill(
                            label = "A/C",
                            icon = Icons.Rounded.AcUnit,
                            active = climateState.acPower,
                            activeColor = coolCyan,
                            onClick = onToggleAcPower,
                            testTag = "climate_toggle_ac",
                            modifier = Modifier.weight(1f)
                        )
                        ClimateModeTogglePill(
                            label = "AUTO",
                            icon = Icons.Rounded.AutoAwesome,
                            active = climateState.autoMode,
                            activeColor = MaterialTheme.colorScheme.primary,
                            onClick = onToggleAuto,
                            testTag = "climate_toggle_auto",
                            modifier = Modifier.weight(1f)
                        )
                        ClimateModeTogglePill(
                            label = "MAX A/C",
                            icon = Icons.Rounded.Bolt,
                            active = climateState.maxAcMode,
                            activeColor = coolCyan,
                            onClick = onToggleMaxAc,
                            testTag = "climate_toggle_max_ac",
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ClimateModeTogglePill(
                            label = if (climateState.airRecirculation) "RECIRC" else "FRESH",
                            icon = Icons.Rounded.Refresh,
                            active = climateState.airRecirculation,
                            activeColor = MaterialTheme.colorScheme.primary,
                            onClick = onToggleRecirculation,
                            testTag = "climate_toggle_recirc",
                            modifier = Modifier.weight(1f)
                        )
                        ClimateModeTogglePill(
                            label = "SYNC",
                            icon = Icons.Rounded.Sync,
                            active = climateState.syncZones,
                            activeColor = MaterialTheme.colorScheme.primary,
                            onClick = onToggleSync,
                            testTag = "climate_toggle_sync_inline",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ClimateModeTogglePill(
                    label = "FRONT DEFROST",
                    icon = Icons.Rounded.Whatshot,
                    active = climateState.windshieldDefrost,
                    activeColor = warmAmber,
                    onClick = onToggleWindshieldDefrost,
                    testTag = "climate_toggle_front_defrost",
                    modifier = Modifier.weight(1f)
                )
                ClimateModeTogglePill(
                    label = "REAR DEFROST",
                    icon = Icons.Rounded.Whatshot,
                    active = climateState.rearDefrost,
                    activeColor = warmAmber,
                    onClick = onToggleRearDefrost,
                    testTag = "climate_toggle_rear_defrost",
                    modifier = Modifier.weight(1f)
                )
                ClimateModeTogglePill(
                    label = "HEATED WHEEL",
                    icon = Icons.Rounded.Whatshot,
                    active = climateState.heatedSteeringWheel,
                    activeColor = Color(0xFFEF4444),
                    onClick = onToggleHeatedSteeringWheel,
                    testTag = "climate_toggle_heated_wheel",
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun LiveHvacTurbineVisual(
    isActive: Boolean,
    fanSpeedLevel: Int,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val speedDurationMs = when {
        !isActive -> 9000
        fanSpeedLevel >= 5 -> 900
        fanSpeedLevel == 4 -> 1300
        fanSpeedLevel == 3 -> 1900
        fanSpeedLevel == 2 -> 2800
        else -> 4000
    }
    val transition = rememberInfiniteTransition(label = "hvacTurbine")
    val spin = transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = speedDurationMs, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "hvacBladeAngle"
    )

    Box(
        modifier = modifier
            .drawWithCache {
                val cx = size.width * 0.5f
                val cy = size.height * 0.5f
                val radius = minOf(size.width, size.height) * 0.44f
                val ringBrush = Brush.radialGradient(
                    colors = listOf(
                        accentColor.copy(alpha = if (isActive) 0.28f else 0.08f),
                        Color.Transparent
                    ),
                    center = Offset(cx, cy),
                    radius = radius * 1.15f
                )
                val bladePath = Path().apply {
                    moveTo(0f, -radius * 0.14f)
                    quadraticTo(radius * 0.42f, -radius * 0.56f, radius * 0.80f, -radius * 0.18f)
                    quadraticTo(radius * 0.54f, radius * 0.14f, 0f, radius * 0.10f)
                    close()
                }
                onDrawBehind {
                    drawCircle(brush = ringBrush, radius = radius * 1.1f, center = Offset(cx, cy))
                    drawCircle(
                        color = accentColor.copy(alpha = if (isActive) 0.55f else 0.24f),
                        radius = radius,
                        center = Offset(cx, cy),
                        style = Stroke(width = 1.6.dp.toPx())
                    )
                    val angleDeg = if (isActive) spin.value else 0f
                    withTransform({
                        translate(left = cx, top = cy)
                        rotate(degrees = angleDeg, pivot = Offset.Zero)
                    }) {
                        for (b in 0 until 6) {
                            withTransform({ rotate(degrees = b * 60f, pivot = Offset.Zero) }) {
                                drawPath(
                                    path = bladePath,
                                    color = accentColor.copy(alpha = if (isActive) 0.78f else 0.28f)
                                )
                            }
                        }
                    }
                    drawCircle(
                        color = Color(0xFF0F172A),
                        radius = radius * 0.22f,
                        center = Offset(cx, cy)
                    )
                    drawCircle(
                        color = accentColor,
                        radius = radius * 0.22f,
                        center = Offset(cx, cy),
                        style = Stroke(width = 1.5.dp.toPx())
                    )
                }
            }
    )
}

@Composable
private fun ClimateFanAndAirflowCard(
    climateState: CabinClimateState,
    onFanSpeedChange: (Int) -> Unit,
    onAirflowDirectionChange: (String) -> Unit
) {
    val lookSpec = LocalCockpitLookSpec.current
    val haptic = LocalHapticFeedback.current
    val coolCyan = Color(0xFF38BDF8)

    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.42f),
        shape = RoundedCornerShape(lookSpec.cardCornerRadius),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.30f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Air,
                        contentDescription = null,
                        tint = coolCyan,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Blower Speed & Airflow",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = "LEVEL ${climateState.fanSpeedLevel}",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = coolCyan
                )
            }

            // 5-stage Blower Speed Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                for (lvl in 1..5) {
                    val active = climateState.fanSpeedLevel >= lvl && climateState.acPower
                    val isCurrent = climateState.fanSpeedLevel == lvl
                    Surface(
                        color = if (active) coolCyan.copy(alpha = 0.24f)
                        else MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.45f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(
                            width = if (isCurrent) 1.5.dp else 1.dp,
                            color = if (active) coolCyan else MaterialTheme.colorScheme.outline.copy(alpha = 0.28f)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onFanSpeedChange(lvl)
                            }
                            .testTag("climate_fan_level_$lvl")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "$lvl",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = if (active) coolCyan else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Airflow Direction Modes
            val directions = listOf(
                Triple("FACE", "Face Vents", Icons.Rounded.Air),
                Triple("FACE_FEET", "Dual Bi-Level", Icons.Rounded.Sync),
                Triple("FEET", "Footwell", Icons.Rounded.ArrowDownward),
                Triple("DEFROST", "Windshield", Icons.Rounded.ArrowUpward)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                directions.forEach { (dirKey, dirLabel, dirIcon) ->
                    val selected = climateState.airflowDirection == dirKey
                    ClimateModeTogglePill(
                        label = dirLabel,
                        icon = dirIcon,
                        active = selected,
                        activeColor = MaterialTheme.colorScheme.primary,
                        onClick = { onAirflowDirectionChange(dirKey) },
                        testTag = "climate_airflow_${dirKey.lowercase(Locale.ENGLISH)}",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun SeatThermalComfortCard(
    climateState: CabinClimateState,
    onDriverSeatHeatingChange: (Int) -> Unit,
    onPassengerSeatHeatingChange: (Int) -> Unit,
    onDriverSeatCoolingChange: (Int) -> Unit,
    onPassengerSeatCoolingChange: (Int) -> Unit
) {
    val lookSpec = LocalCockpitLookSpec.current
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.42f),
        shape = RoundedCornerShape(lookSpec.cardCornerRadius),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.30f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.AirlineSeatReclineExtra,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "Seat Heating & Ventilation",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SeatComfortColumn(
                    title = "Driver Seat",
                    heatLevel = climateState.driverSeatHeatingLevel,
                    coolLevel = climateState.driverSeatCoolingLevel,
                    onHeatChange = onDriverSeatHeatingChange,
                    onCoolChange = onDriverSeatCoolingChange,
                    testTagPrefix = "driver",
                    modifier = Modifier.weight(1f)
                )
                SeatComfortColumn(
                    title = "Passenger Seat",
                    heatLevel = climateState.passengerSeatHeatingLevel,
                    coolLevel = climateState.passengerSeatCoolingLevel,
                    onHeatChange = onPassengerSeatHeatingChange,
                    onCoolChange = onPassengerSeatCoolingChange,
                    testTagPrefix = "passenger",
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun SeatComfortColumn(
    title: String,
    heatLevel: Int,
    coolLevel: Int,
    onHeatChange: (Int) -> Unit,
    onCoolChange: (Int) -> Unit,
    testTagPrefix: String,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val heatColor = Color(0xFFF59E0B)
    val coolColor = Color(0xFF38BDF8)

    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.45f),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            // 3-step Seat Heater
            Surface(
                color = if (heatLevel > 0) heatColor.copy(alpha = 0.16f) else Color.Transparent,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, if (heatLevel > 0) heatColor.copy(alpha = 0.65f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onHeatChange((heatLevel + 1) % 4)
                    }
                    .testTag("climate_${testTagPrefix}_seat_heat")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Whatshot,
                            contentDescription = "$title Heating",
                            tint = if (heatLevel > 0) heatColor else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (heatLevel == 0) "Heat Off" else "Heat L$heatLevel",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = if (heatLevel > 0) heatColor else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        for (s in 1..3) {
                            Box(
                                modifier = Modifier
                                    .size(width = 8.dp, height = 14.dp)
                                    .background(
                                        if (heatLevel >= s) heatColor else MaterialTheme.colorScheme.outline.copy(alpha = 0.30f),
                                        RoundedCornerShape(3.dp)
                                    )
                            )
                        }
                    }
                }
            }

            // 3-step Seat Cooler / Ventilation
            Surface(
                color = if (coolLevel > 0) coolColor.copy(alpha = 0.16f) else Color.Transparent,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, if (coolLevel > 0) coolColor.copy(alpha = 0.65f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onCoolChange((coolLevel + 1) % 4)
                    }
                    .testTag("climate_${testTagPrefix}_seat_cool")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AcUnit,
                            contentDescription = "$title Ventilation",
                            tint = if (coolLevel > 0) coolColor else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (coolLevel == 0) "Vent Off" else "Cool L$coolLevel",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = if (coolLevel > 0) coolColor else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        for (s in 1..3) {
                            Box(
                                modifier = Modifier
                                    .size(width = 8.dp, height = 14.dp)
                                    .background(
                                        if (coolLevel >= s) coolColor else MaterialTheme.colorScheme.outline.copy(alpha = 0.30f),
                                        RoundedCornerShape(3.dp)
                                    )
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ClimateModeTogglePill(
    label: String,
    icon: ImageVector,
    active: Boolean,
    activeColor: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    Surface(
        color = if (active) activeColor.copy(alpha = 0.20f)
        else MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.45f),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(
            1.dp,
            if (active) activeColor.copy(alpha = 0.80f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.28f)
        ),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(12.dp))
            .clickable {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                onClick()
            }
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (active) activeColor else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(14.dp)
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = if (active) activeColor else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

private fun formatTemp(celsius: Float, unitSystem: UnitSystem): String {
    return if (unitSystem == UnitSystem.IMPERIAL) {
        val f = (celsius * 9f / 5f + 32f).roundToInt()
        "$f°F"
    } else {
        String.format(Locale.US, "%.1f°C", celsius)
    }
}
