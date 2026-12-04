package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EvStation
import androidx.compose.material.icons.rounded.LocalGasStation
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.PowertrainType
import com.example.data.model.VehicleProfile
import com.example.ui.audio.DEFAULT_STARTUP_DURATION_SEC
import com.example.ui.audio.playVehicleStartupSound
import com.example.ui.components.CockpitFormatters
import com.example.ui.components.StartupVehicleShowcase
import com.example.ui.components.resolveVehicleVisualSignature
import com.example.ui.theme.AmberFuel
import com.example.ui.theme.EmeraldEco
import kotlin.math.roundToInt
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

enum class IgnitionStage(val label: String) {
    ACCESSORY("ACCESSORY CHECK  •  ECU SYNC"),
    CRANKING("IGNITION ENGAGED  •  STARTING SYSTEM"),
    READY("VEHICLE READY  •  TELEMETRY LIVE")
}

@Composable
fun VehicleStartupScreen(
    profile: VehicleProfile,
    darkTheme: Boolean,
    autoLaunchEnabled: Boolean = true,
    onStartupComplete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val powertrain = profile.resolvedPowertrain
    val unitSystem = profile.resolvedUnitSystem
    val signature = remember(profile.vehicleName) { resolveVehicleVisualSignature(profile.vehicleName) }

    var soundEnabled by rememberSaveable { mutableStateOf(true) }
    var ignitionRunId by remember { mutableIntStateOf(0) }
    var stage by remember { mutableStateOf(IgnitionStage.ACCESSORY) }
    var headlightsOn by remember { mutableStateOf(false) }
    var ecuOnline by remember { mutableStateOf(false) }
    var gpsSynced by remember { mutableStateOf(false) }
    var audioSynced by remember { mutableStateOf(false) }
    var hasFinished by remember { mutableStateOf(false) }

    val glowAnim = remember { Animatable(0.15f) }
    val sweepAnim = remember { Animatable(0f) }
    val rpmOrPowerAnim = remember { Animatable(0f) }
    var crankVibrationPx by remember { mutableFloatStateOf(0f) }
    var activeSoundJob by remember { mutableStateOf<Job?>(null) }
    val latestPowertrain by rememberUpdatedState(powertrain)

    fun finishStartup() {
        if (!hasFinished) {
            hasFinished = true
            activeSoundJob?.cancel()
            activeSoundJob = null
            onStartupComplete()
        }
    }

    LaunchedEffect(soundEnabled) {
        if (!soundEnabled) {
            activeSoundJob?.cancel()
            activeSoundJob = null
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            crankVibrationPx = 0f
            activeSoundJob?.cancel()
            activeSoundJob = null
        }
    }

    LaunchedEffect(ignitionRunId) {
        hasFinished = false
        stage = IgnitionStage.ACCESSORY
        headlightsOn = false
        ecuOnline = false
        gpsSynced = false
        audioSynced = false
        crankVibrationPx = 0f
        activeSoundJob?.cancel()
        activeSoundJob = null
        glowAnim.snapTo(0.12f)
        sweepAnim.snapTo(0.05f)
        rpmOrPowerAnim.snapTo(0f)

        // Yield past initial SurfaceSyncGroup / WMS orientation commit before starting Choreographer animators
        delay(550)
        val activePowertrain = latestPowertrain

        // Phase 1: Accessory Check (0.55s -> 2.15s)
        ecuOnline = true
        launch {
            glowAnim.animateTo(0.42f, tween(1450, easing = FastOutSlowInEasing))
        }
        launch {
            sweepAnim.animateTo(0.28f, tween(1500, easing = LinearEasing))
        }
        delay(1600)

        // Phase 2: Ignition Crank / HV Contactor Prime (2.12s -> 5.62s)
        stage = IgnitionStage.CRANKING
        headlightsOn = true
        gpsSynced = true

        // Start synthesized vehicle startup sound right as ignition engages
        val soundJob = if (soundEnabled) {
            launch {
                playVehicleStartupSound(
                    powertrain = activePowertrain,
                    durationSec = 3.5f
                )
            }.also { activeSoundJob = it }
        } else {
            null
        }

        val peakValue = when (activePowertrain) {
            PowertrainType.FUEL -> 2650f
            PowertrainType.HYBRID -> 1450f
            PowertrainType.EV -> 88f
        }
        val idleValue = when (activePowertrain) {
            PowertrainType.FUEL -> 780f
            PowertrainType.HYBRID -> 0f
            PowertrainType.EV -> 100f
        }

        launch {
            glowAnim.animateTo(1.0f, tween(1100, easing = FastOutSlowInEasing))
        }
        launch {
            sweepAnim.animateTo(0.72f, tween(3300, easing = FastOutSlowInEasing))
        }
        launch {
            rpmOrPowerAnim.animateTo(peakValue, tween(1600, easing = FastOutSlowInEasing))
        }

        // Subtle tactile visual chassis vibration on combustion crank (~900ms)
        if (activePowertrain == PowertrainType.FUEL) {
            val offsets = floatArrayOf(-3.2f, 3.0f, -2.8f, 2.5f, -2.2f, 1.9f, -1.5f, 1.2f, -0.9f, 0.6f, -0.3f, 0f)
            for (v in offsets) {
                crankVibrationPx = v
                delay(75)
            }
        } else {
            delay(900)
        }

        delay(1600)
        audioSynced = true
        delay(1000)

        // Phase 3: Idle Settle & System Ready Showcase Hold (5.62s -> 10.50s)
        stage = IgnitionStage.READY
        launch {
            glowAnim.animateTo(0.84f, tween(1400, easing = FastOutSlowInEasing))
        }
        launch {
            sweepAnim.animateTo(1.0f, tween(4400, easing = LinearEasing))
        }
        rpmOrPowerAnim.animateTo(idleValue, tween(1500, easing = FastOutSlowInEasing))

        // Showcase settled READY vehicle telemetry before crossfading into Home cockpit (>= 10s total)
        delay(3380)
        soundJob?.join()
        if (autoLaunchEnabled) {
            finishStartup()
        }
    }

    val accent = MaterialTheme.colorScheme.primary
    val stageColor by animateColorAsState(
        targetValue = when (stage) {
            IgnitionStage.ACCESSORY -> AmberFuel
            IgnitionStage.CRANKING -> accent
            IgnitionStage.READY -> EmeraldEco
        },
        animationSpec = tween(320),
        label = "startup_stage_color"
    )

    val powertrainBadge = when (powertrain) {
        PowertrainType.EV -> "ALL-ELECTRIC EV"
        PowertrainType.HYBRID -> "HYBRID DRIVE"
        PowertrainType.FUEL -> "COMBUSTION ENGINE"
    }
    val powertrainIcon = when (powertrain) {
        PowertrainType.EV -> Icons.Rounded.EvStation
        PowertrainType.HYBRID -> Icons.Rounded.Bolt
        PowertrainType.FUEL -> Icons.Rounded.LocalGasStation
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.background,
                        MaterialTheme.colorScheme.surface,
                        MaterialTheme.colorScheme.background
                    )
                )
            )
            .testTag("vehicle_startup_screen")
    ) {
        val isCompactHeight = maxHeight < 520.dp
        val isWide = maxWidth >= 660.dp

        // Cached atmospheric horizon glow drawn without triggering recomposition per frame
        Spacer(
            modifier = Modifier
                .fillMaxSize()
                .drawWithCache {
                    val glowBrush = Brush.radialGradient(
                        colors = listOf(
                            stageColor.copy(alpha = 0.20f),
                            Color.Transparent
                        )
                    )
                    onDrawBehind {
                        drawRect(
                            brush = glowBrush,
                            alpha = glowAnim.value.coerceIn(0.08f, 1f)
                        )
                    }
                }
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(
                    horizontal = if (isWide) 24.dp else 16.dp,
                    vertical = if (isCompactHeight) 10.dp else 16.dp
                ),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Infotainment Boot Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        color = stageColor.copy(alpha = 0.16f),
                        shape = CircleShape,
                        border = BorderStroke(1.dp, stageColor.copy(alpha = 0.55f))
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PowerSettingsNew,
                            contentDescription = "Vehicle ignition status",
                            tint = stageColor,
                            modifier = Modifier
                                .padding(8.dp)
                                .size(20.dp)
                        )
                    }
                    Column {
                        Text(
                            text = stringResource(R.string.app_name).uppercase() + " INFOTAINMENT",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = powertrainIcon,
                                contentDescription = null,
                                tint = stageColor,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = "$powertrainBadge  •  ${signature.bodyStyle.label.uppercase()}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (isWide) {
                        StartupCheckChip("ECU", ecuOnline)
                        StartupCheckChip("GPS", gpsSynced)
                        StartupCheckChip("AUDIO", audioSynced)
                    }

                    IconButton(
                        onClick = { soundEnabled = !soundEnabled },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("startup_sound_toggle")
                    ) {
                        Icon(
                            imageVector = if (soundEnabled) {
                                Icons.AutoMirrored.Rounded.VolumeUp
                            } else {
                                Icons.AutoMirrored.Rounded.VolumeOff
                            },
                            contentDescription = if (soundEnabled) {
                                "Mute vehicle startup sound"
                            } else {
                                "Unmute vehicle startup sound"
                            },
                            tint = if (soundEnabled) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    TextButton(
                        onClick = { finishStartup() },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("startup_skip_button"),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = "Skip",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Centerpiece Real Vehicle Model Visualization Stage
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                StartupVehicleShowcase(
                    look = profile.resolvedLook,
                    darkTheme = darkTheme,
                    vehicleName = profile.vehicleName,
                    headlightsOnProvider = { headlightsOn },
                    ignitionGlowProvider = { glowAnim.value },
                    crankVibrationProvider = { crankVibrationPx },
                    modifier = Modifier.fillMaxSize()
                )

                // Top-center live model badge & ignition phase pill over showcase sky
                Column(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = if (isCompactHeight) 4.dp else 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = profile.vehicleName,
                        style = if (isCompactHeight) {
                            MaterialTheme.typography.headlineSmall
                        } else {
                            MaterialTheme.typography.headlineMedium
                        },
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.testTag("startup_vehicle_name")
                    )

                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.86f),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, stageColor.copy(alpha = 0.55f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (stage == IgnitionStage.READY) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = EmeraldEco,
                                    modifier = Modifier.size(16.dp)
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(stageColor)
                                )
                            }
                            Text(
                                text = stage.label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = stageColor,
                                letterSpacing = 0.6.sp,
                                modifier = Modifier.testTag("startup_stage_label")
                            )
                        }
                    }
                }
            }

            // Bottom Ignition Telemetry Sweep & Action Deck
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.88f),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 920.dp)
                    .align(Alignment.CenterHorizontally)
            ) {
                if (isWide) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "ODO ${CockpitFormatters.formatDistance(profile.odometerKm, unitSystem, 0)}  •  ${if (headlightsOn) "DRL BEAM ACTIVE" else "IGNITION STANDBY"}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                StartupTelemetryReadout(
                                    powertrain = powertrain,
                                    stage = stage,
                                    rpmOrPowerProvider = { rpmOrPowerAnim.value },
                                    stageColor = stageColor,
                                    compact = false
                                )
                            }
                            StartupProgressBar(
                                progressProvider = { sweepAnim.value },
                                stageColor = stageColor
                            )
                        }

                        OutlinedButton(
                            onClick = { ignitionRunId += 1 },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("startup_replay_button"),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Replay,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Re-Start", fontWeight = FontWeight.SemiBold)
                        }

                        Button(
                            onClick = { finishStartup() },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("startup_enter_button"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (stage == IgnitionStage.READY) EmeraldEco else MaterialTheme.colorScheme.primary
                            )
                        ) {
                            Text("Enter Cockpit", fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "ODO ${CockpitFormatters.formatDistance(profile.odometerKm, unitSystem, 0)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.SemiBold
                            )
                            StartupTelemetryReadout(
                                powertrain = powertrain,
                                stage = stage,
                                rpmOrPowerProvider = { rpmOrPowerAnim.value },
                                stageColor = stageColor,
                                compact = true
                            )
                        }

                        StartupProgressBar(
                            progressProvider = { sweepAnim.value },
                            stageColor = stageColor
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = { ignitionRunId += 1 },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("startup_replay_button"),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Replay,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Re-Start", fontWeight = FontWeight.SemiBold)
                            }

                            Button(
                                onClick = { finishStartup() },
                                modifier = Modifier
                                    .weight(1.3f)
                                    .heightIn(min = 48.dp)
                                    .testTag("startup_enter_button"),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (stage == IgnitionStage.READY) EmeraldEco else MaterialTheme.colorScheme.primary
                                )
                            ) {
                                Text("Enter Cockpit", fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StartupCheckChip(
    label: String,
    active: Boolean
) {
    val tint by animateColorAsState(
        targetValue = if (active) EmeraldEco else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
        animationSpec = tween(260),
        label = "check_chip_$label"
    )
    Surface(
        color = tint.copy(alpha = if (active) 0.16f else 0.06f),
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.dp, tint.copy(alpha = if (active) 0.55f else 0.25f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(tint)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = tint
            )
        }
    }
}

@Composable
private fun StartupTelemetryReadout(
    powertrain: PowertrainType,
    stage: IgnitionStage,
    rpmOrPowerProvider: () -> Float,
    stageColor: Color,
    compact: Boolean
) {
    val currentVal = rpmOrPowerProvider()
    val readoutText = when (powertrain) {
        PowertrainType.FUEL -> "${currentVal.roundToInt()} RPM"
        PowertrainType.HYBRID -> if (stage == IgnitionStage.READY) "EV READY" else "${currentVal.roundToInt()} RPM"
        PowertrainType.EV -> "${currentVal.roundToInt().coerceIn(0, 100)}% PWR"
    }
    Text(
        text = readoutText,
        style = if (compact) MaterialTheme.typography.titleSmall else MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.ExtraBold,
        color = stageColor,
        modifier = Modifier.testTag("startup_telemetry_readout")
    )
}

@Composable
private fun StartupProgressBar(
    progressProvider: () -> Float,
    stageColor: Color
) {
    val pct = (progressProvider().coerceIn(0f, 1f) * 100f).roundToInt()
    LinearProgressIndicator(
        progress = { progressProvider().coerceIn(0f, 1f) },
        color = stageColor,
        trackColor = MaterialTheme.colorScheme.surfaceVariant,
        strokeCap = StrokeCap.Round,
        modifier = Modifier
            .fillMaxWidth()
            .height(8.dp)
            .clip(RoundedCornerShape(50))
            .semantics {
                contentDescription = "Startup progress $pct percent"
            }
    )
}

