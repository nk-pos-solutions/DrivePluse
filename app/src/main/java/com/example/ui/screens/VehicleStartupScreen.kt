package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.rounded.Person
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
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.PowertrainType
import com.example.data.model.VehicleProfile
import com.example.ui.audio.playVehicleStartupSound
import com.example.ui.components.CockpitFormatters
import com.example.ui.components.OryntiqWordmarkLockup
import com.example.ui.components.StartupVehicleShowcase
import com.example.ui.components.VehicleBrandLogo
import com.example.ui.components.resolveVehicleVisualSignature
import com.example.ui.components.splitVehicleBrandAndModel
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChampagneGoldBright
import com.example.ui.theme.ChampagneGoldLight
import com.example.ui.theme.EmeraldEco
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.OryntiqDisplayFontFamily
import kotlin.math.roundToInt
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

const val STARTUP_SEQUENCE_DURATION_MS = 15_000

enum class IgnitionStage(val label: String) {
    BRAND_SPLASH("STARTING SYSTEM..."),
    ACCESSORY("VEHICLE PARKED  •  LIGHTS OFF"),
    CRANKING("ENGINE STARTUP  •  IGNITING SYSTEMS"),
    READY("LIGHTS ON  •  VEHICLE READY"),
    DRIVE_OUT("RIDING OUT  •  WELCOME ABOARD")
}

@Composable
fun VehicleStartupScreen(
    profile: VehicleProfile,
    darkTheme: Boolean,
    driverName: String = "Primary Driver",
    autoLaunchEnabled: Boolean = true,
    onStartupComplete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val powertrain = profile.resolvedPowertrain
    val unitSystem = profile.resolvedUnitSystem
    val signature = remember(profile.vehicleName) { resolveVehicleVisualSignature(profile.vehicleName) }
    val resolvedOwnerName = remember(driverName) { driverName.trim().ifBlank { "Primary Driver" } }

    var soundEnabled by rememberSaveable { mutableStateOf(true) }
    var ignitionRunId by remember { mutableIntStateOf(0) }
    var stage by remember { mutableStateOf(IgnitionStage.BRAND_SPLASH) }
    var headlightsOn by remember { mutableStateOf(false) }
    var ecuOnline by remember { mutableStateOf(false) }
    var gpsSynced by remember { mutableStateOf(false) }
    var audioSynced by remember { mutableStateOf(false) }
    var hasFinished by remember { mutableStateOf(false) }

    val splashProgressAnim = remember { Animatable(0f) }
    val glowAnim = remember { Animatable(0.18f) }
    val sweepAnim = remember { Animatable(0f) }
    val rpmOrPowerAnim = remember { Animatable(0f) }
    val vehicleOffsetFracAnim = remember { Animatable(0f) }
    val ignitionPulseAnim = remember { Animatable(0f) }
    val driverRevealAnim = remember { Animatable(0f) }
    var wheelSpeedKmh by remember { mutableFloatStateOf(0f) }
    var wheelPhase by remember { mutableFloatStateOf(0f) }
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

    // Drive smooth 60fps wheel rotation only when vehicle rides out to the right
    LaunchedEffect(wheelSpeedKmh) {
        if (wheelSpeedKmh > 1.5f) {
            var lastNanos = 0L
            while (true) {
                withFrameNanos { now ->
                    if (lastNanos != 0L) {
                        val dtSec = (now - lastNanos) / 1_000_000_000f
                        val revPerSec = (wheelSpeedKmh / 14f).coerceIn(0.6f, 7.5f)
                        wheelPhase = (wheelPhase + dtSec * revPerSec) % 1f
                    }
                    lastNanos = now
                }
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            crankVibrationPx = 0f
            wheelSpeedKmh = 0f
            activeSoundJob?.cancel()
            activeSoundJob = null
        }
    }

    // 15-Second (15,000ms) ORYNTIQ ONE Startup Video Choreography:
    //      0ms -  4,500ms: Official ORYNTIQ ONE Splash Screen
    //  4,500ms -  6,000ms: Vehicle placed stationary on LEFT side with lights OFF
    //  6,000ms - 10,200ms: Engine startup sequence -> cranks/primes, then Lights turn ON + ignition pulse + RPM flare
    // 10,200ms - 11,600ms: Lights ON, engine settles at READY on left side
    // 11,600ms - 15,000ms: Vehicle rides right while Slide-Up Left-to-Right Banner reveals Brand & Model - Driver Name -> Home
    LaunchedEffect(ignitionRunId) {
        hasFinished = false
        stage = IgnitionStage.BRAND_SPLASH
        headlightsOn = false
        ecuOnline = false
        gpsSynced = false
        audioSynced = false
        crankVibrationPx = 0f
        wheelSpeedKmh = 0f
        wheelPhase = 0f
        activeSoundJob?.cancel()
        activeSoundJob = null

        splashProgressAnim.snapTo(0.03f)
        glowAnim.snapTo(0.18f)
        sweepAnim.snapTo(0.04f)
        rpmOrPowerAnim.snapTo(0f)
        ignitionPulseAnim.snapTo(0f)
        driverRevealAnim.snapTo(0f)
        vehicleOffsetFracAnim.snapTo(0f) // Placed directly on left side; never enters from off-screen left

        // Phase 0 (0ms .. 4,500ms): Official ORYNTIQ ONE System Splash Screen
        splashProgressAnim.animateTo(
            targetValue = 1.0f,
            animationSpec = tween(durationMillis = 4200, easing = FastOutSlowInEasing)
        )
        delay(300)

        // Phase 1 (4,500ms .. 6,000ms): Vehicle placed stationary on left side with lights OFF
        stage = IgnitionStage.ACCESSORY
        ecuOnline = true
        headlightsOn = false
        launch {
            glowAnim.animateTo(0.32f, tween(1200, easing = FastOutSlowInEasing))
        }
        launch {
            sweepAnim.animateTo(0.38f, tween(1500, easing = LinearEasing))
        }
        delay(1500)

        // Phase 2 (6,000ms .. 10,200ms): Engine Startup -> Cranking, then Lights Turn ON & Ignition Surge
        val activePowertrain = latestPowertrain
        stage = IgnitionStage.CRANKING
        gpsSynced = true

        if (soundEnabled) {
            activeSoundJob = launch {
                playVehicleStartupSound(
                    powertrain = activePowertrain,
                    durationSec = 4.0f
                )
            }
        }

        val peakValue = when (activePowertrain) {
            PowertrainType.FUEL -> 2850f
            PowertrainType.HYBRID -> 1550f
            PowertrainType.EV -> 94f
        }
        val idleValue = when (activePowertrain) {
            PowertrainType.FUEL -> 780f
            PowertrainType.HYBRID -> 0f
            PowertrainType.EV -> 100f
        }

        launch {
            sweepAnim.animateTo(0.74f, tween(4200, easing = LinearEasing))
        }

        // Initial cranking / HV prime (1,050ms) with lights still OFF before engine catches
        if (activePowertrain == PowertrainType.FUEL) {
            launch {
                rpmOrPowerAnim.animateTo(450f, tween(950, easing = FastOutSlowInEasing))
            }
            val offsets = floatArrayOf(-3.2f, 3.0f, -2.6f, 2.2f, -1.9f, 1.5f, -1.1f, 0.8f, -0.4f, 0f)
            for (v in offsets) {
                crankVibrationPx = v
                delay(75)
            }
            delay(300)
        } else {
            launch {
                rpmOrPowerAnim.animateTo(38f, tween(950, easing = FastOutSlowInEasing))
            }
            val pulseOffsets = floatArrayOf(-1.2f, 1.0f, -0.6f, 0f)
            for (v in pulseOffsets) {
                crankVibrationPx = v
                delay(90)
            }
            delay(690)
        }

        // Engine catches! Lights switch ON, Champagne Gold shockwave pulse & RPM flare (3,150ms remaining)
        headlightsOn = true
        launch {
            glowAnim.animateTo(1.0f, tween(1100, easing = FastOutSlowInEasing))
        }
        launch {
            ignitionPulseAnim.animateTo(1.0f, tween(1500, easing = FastOutSlowInEasing))
        }
        launch {
            rpmOrPowerAnim.animateTo(peakValue, tween(1250, easing = FastOutSlowInEasing))
        }
        delay(1450)
        audioSynced = true
        delay(1700)

        // Phase 3 (10,200ms .. 11,600ms): Lights ON, Warm Idle Settle & Ready State
        stage = IgnitionStage.READY
        launch {
            glowAnim.animateTo(0.92f, tween(900, easing = FastOutSlowInEasing))
        }
        launch {
            sweepAnim.animateTo(0.82f, tween(1300, easing = LinearEasing))
        }
        rpmOrPowerAnim.animateTo(idleValue, tween(1050, easing = FastOutSlowInEasing))
        delay(350)

        // Phase 4 (11,600ms .. 15,000ms): Ride to Right Side + Slide-Up Left-to-Right Vehicle & Driver Name Reveal -> Home
        if (autoLaunchEnabled) {
            stage = IgnitionStage.DRIVE_OUT
            wheelSpeedKmh = 92f
            launch {
                sweepAnim.animateTo(1.0f, tween(3200, easing = LinearEasing))
            }
            launch {
                rpmOrPowerAnim.animateTo(
                    targetValue = when (activePowertrain) {
                        PowertrainType.FUEL -> 3400f
                        PowertrainType.HYBRID -> 2200f
                        PowertrainType.EV -> 100f
                    },
                    animationSpec = tween(1900, easing = FastOutSlowInEasing)
                )
            }
            launch {
                driverRevealAnim.animateTo(
                    targetValue = 1.0f,
                    animationSpec = tween(durationMillis = 1450, easing = FastOutSlowInEasing)
                )
            }
            vehicleOffsetFracAnim.animateTo(
                targetValue = 1.32f,
                animationSpec = tween(durationMillis = 3300, easing = FastOutLinearInEasing)
            )
            wheelSpeedKmh = 0f
            delay(100)
            finishStartup()
        }
    }

    val showingBrandSplash = stage == IgnitionStage.BRAND_SPLASH
    val goldPrimary = MaterialTheme.colorScheme.primary
    val goldTelemetry = MaterialTheme.colorScheme.tertiary
    val stageColor by animateColorAsState(
        targetValue = when (stage) {
            IgnitionStage.BRAND_SPLASH -> ChampagneGold
            IgnitionStage.ACCESSORY -> ChampagneGold.copy(alpha = 0.85f)
            IgnitionStage.CRANKING -> goldTelemetry
            IgnitionStage.READY -> EmeraldEco
            IgnitionStage.DRIVE_OUT -> ChampagneGoldLight
        },
        animationSpec = tween(260),
        label = "startup_stage_color"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack)
            .testTag("vehicle_startup_screen")
    ) {
        AnimatedContent(
            targetState = showingBrandSplash,
            transitionSpec = {
                fadeIn(tween(480)) togetherWith fadeOut(tween(480))
            },
            label = "oryntiq_startup_phase_crossfade"
        ) { isBrandSplash ->
            if (isBrandSplash) {
                OryntiqBrandSplashStage(
                    progressProvider = { splashProgressAnim.value },
                    onSkip = { finishStartup() }
                )
            } else {
                VehicleIgnitionAndDriveOutStage(
                    profile = profile,
                    driverName = resolvedOwnerName,
                    darkTheme = darkTheme,
                    signatureBodyLabel = signature.bodyStyle.label,
                    stage = stage,
                    stageColor = stageColor,
                    goldPrimary = goldPrimary,
                    headlightsOn = headlightsOn,
                    ecuOnline = ecuOnline,
                    gpsSynced = gpsSynced,
                    audioSynced = audioSynced,
                    soundEnabled = soundEnabled,
                    glowProvider = { glowAnim.value },
                    sweepProvider = { sweepAnim.value },
                    rpmOrPowerProvider = { rpmOrPowerAnim.value },
                    crankVibrationProvider = { crankVibrationPx },
                    horizontalOffsetFractionProvider = { vehicleOffsetFracAnim.value },
                    wheelPhaseProvider = { wheelPhase },
                    wheelSpeedKmhProvider = { wheelSpeedKmh },
                    ignitionPulseProvider = { ignitionPulseAnim.value },
                    driverRevealProvider = { driverRevealAnim.value },
                    onToggleSound = { soundEnabled = !soundEnabled },
                    onReplay = { ignitionRunId += 1 },
                    onSkipOrEnter = { finishStartup() }
                )
            }
        }
    }
}

@Composable
private fun OryntiqBrandSplashStage(
    progressProvider: () -> Float,
    onSkip: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
            .testTag("startup_brand_splash")
    ) {
        Image(
            painter = painterResource(R.drawable.img_oryntiq_splash_design),
            contentDescription = "ORYNTIQ ONE system startup screen",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            ObsidianBlack.copy(alpha = 0.24f),
                            Color.Transparent,
                            ObsidianBlack.copy(alpha = 0.72f)
                        )
                    )
                )
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .safeDrawingPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "AUTOMOTIVE TECHNOLOGY",
                fontFamily = OryntiqDisplayFontFamily,
                fontSize = 9.5.sp,
                letterSpacing = 1.8.sp,
                color = ChampagneGold.copy(alpha = 0.85f)
            )
            Surface(
                color = ObsidianBlack.copy(alpha = 0.62f),
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.48f))
            ) {
                TextButton(
                    onClick = onSkip,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("startup_splash_skip_button"),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "Skip",
                        style = MaterialTheme.typography.labelLarge,
                        color = ChampagneGoldBright,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .safeDrawingPadding()
                .padding(horizontal = 32.dp, vertical = 22.dp)
                .widthIn(max = 380.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val frac = progressProvider().coerceIn(0f, 1f)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color.White.copy(alpha = 0.14f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(frac)
                        .height(4.dp)
                        .clip(RoundedCornerShape(50))
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(ChampagneGold.copy(alpha = 0.75f), ChampagneGoldLight)
                            )
                        )
                )
            }
            Text(
                text = "STARTING SYSTEM  •  ${(frac * 100).roundToInt()}%",
                style = MaterialTheme.typography.labelSmall,
                letterSpacing = 1.6.sp,
                color = ChampagneGoldLight.copy(alpha = 0.92f)
            )
        }
    }
}

@Composable
private fun VehicleIgnitionAndDriveOutStage(
    profile: VehicleProfile,
    driverName: String,
    darkTheme: Boolean,
    signatureBodyLabel: String,
    stage: IgnitionStage,
    stageColor: Color,
    goldPrimary: Color,
    headlightsOn: Boolean,
    ecuOnline: Boolean,
    gpsSynced: Boolean,
    audioSynced: Boolean,
    soundEnabled: Boolean,
    glowProvider: () -> Float,
    sweepProvider: () -> Float,
    rpmOrPowerProvider: () -> Float,
    crankVibrationProvider: () -> Float,
    horizontalOffsetFractionProvider: () -> Float,
    wheelPhaseProvider: () -> Float,
    wheelSpeedKmhProvider: () -> Float,
    ignitionPulseProvider: () -> Float,
    driverRevealProvider: () -> Float,
    onToggleSound: () -> Unit,
    onReplay: () -> Unit,
    onSkipOrEnter: () -> Unit
) {
    val powertrain = profile.resolvedPowertrain
    val unitSystem = profile.resolvedUnitSystem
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
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val isCompactHeight = maxHeight < 520.dp
        val isWide = maxWidth >= 660.dp

        Image(
            painter = painterResource(R.drawable.img_oryntiq_splash_design),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .alpha(if (darkTheme) 0.16f else 0.06f)
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.background.copy(alpha = 0.88f),
                            MaterialTheme.colorScheme.surface.copy(alpha = 0.78f),
                            MaterialTheme.colorScheme.background.copy(alpha = 0.94f)
                        )
                    )
                )
        )

        Spacer(
            modifier = Modifier
                .fillMaxSize()
                .drawWithCache {
                    val glowBrush = Brush.radialGradient(
                        colors = listOf(
                            stageColor.copy(alpha = 0.22f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.34f, size.height * 0.56f),
                        radius = maxOf(size.width, size.height) * 0.65f
                    )
                    onDrawBehind {
                        drawRect(
                            brush = glowBrush,
                            alpha = glowProvider().coerceIn(0.10f, 1f)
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    OryntiqWordmarkLockup(
                        logoSize = 28.dp,
                        fontSize = if (isWide) 14.sp else 12.sp,
                        showSubmarkCircle = true,
                        darkTheme = darkTheme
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
                            text = "$powertrainBadge  •  ${signatureBodyLabel.uppercase()}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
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
                        onClick = onToggleSound,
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
                            tint = if (soundEnabled) goldPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    TextButton(
                        onClick = onSkipOrEnter,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("startup_skip_button"),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = "Skip",
                            style = MaterialTheme.typography.labelLarge,
                            color = goldPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Centerpiece Stage: Vehicle starts stationary on Left with Lights OFF -> Engine Starts -> Lights ON -> Rides Right + Left-to-Right Ownership Reveal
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
                    ignitionGlowProvider = glowProvider,
                    crankVibrationProvider = crankVibrationProvider,
                    paintColorHex = profile.vehicleColorHex,
                    dockOnLeft = true,
                    horizontalOffsetFractionProvider = horizontalOffsetFractionProvider,
                    wheelPhaseProvider = wheelPhaseProvider,
                    wheelSpeedKmhProvider = wheelSpeedKmhProvider,
                    ignitionPulseProvider = ignitionPulseProvider,
                    modifier = Modifier.fillMaxSize()
                )

                // Slide-up + Left-to-Right open reveal (no banner): Vehicle Logo, Brand name, Model (below Brand) / Driver Name
                val revealFrac = driverRevealProvider().coerceIn(0f, 1f)
                if (revealFrac > 0.01f) {
                    DriverOwnershipOpenReveal(
                        vehicleName = profile.vehicleName,
                        driverName = driverName,
                        darkTheme = darkTheme,
                        revealFraction = revealFrac,
                        compact = isCompactHeight || !isWide,
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .padding(
                                start = if (isWide) 24.dp else 12.dp,
                                end = if (isWide) 24.dp else 12.dp,
                                bottom = if (isCompactHeight) 14.dp else 28.dp
                            )
                    )
                }

                Column(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(
                            top = if (isCompactHeight) 4.dp else 10.dp,
                            end = if (isWide) 12.dp else 4.dp
                        ),
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = profile.vehicleName,
                        style = if (isCompactHeight) {
                            MaterialTheme.typography.headlineSmall
                        } else {
                            MaterialTheme.typography.headlineMedium
                        },
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.testTag("startup_vehicle_name")
                    )

                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.90f),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, stageColor.copy(alpha = 0.60f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (stage == IgnitionStage.READY || stage == IgnitionStage.DRIVE_OUT) {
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

            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.92f),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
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
                                    text = "ODO ${CockpitFormatters.formatDistance(profile.odometerKm, unitSystem, 0)}  •  ${if (headlightsOn) "HEADLIGHTS ON" else "LIGHTS OFF · PARKED"}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                StartupTelemetryReadout(
                                    powertrain = powertrain,
                                    stage = stage,
                                    rpmOrPowerProvider = rpmOrPowerProvider,
                                    stageColor = stageColor,
                                    compact = false
                                )
                            }
                            StartupProgressBar(
                                progressProvider = sweepProvider,
                                stageColor = stageColor
                            )
                        }

                        OutlinedButton(
                            onClick = onReplay,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("startup_replay_button"),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f))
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
                            onClick = onSkipOrEnter,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("startup_enter_button"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (stage == IgnitionStage.READY || stage == IgnitionStage.DRIVE_OUT) {
                                    EmeraldEco
                                } else {
                                    goldPrimary
                                }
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
                                rpmOrPowerProvider = rpmOrPowerProvider,
                                stageColor = stageColor,
                                compact = true
                            )
                        }

                        StartupProgressBar(
                            progressProvider = sweepProvider,
                            stageColor = stageColor
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = onReplay,
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("startup_replay_button"),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f))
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
                                onClick = onSkipOrEnter,
                                modifier = Modifier
                                    .weight(1.3f)
                                    .heightIn(min = 48.dp)
                                    .testTag("startup_enter_button"),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (stage == IgnitionStage.READY || stage == IgnitionStage.DRIVE_OUT) {
                                        EmeraldEco
                                    } else {
                                        goldPrimary
                                    }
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
private fun DriverOwnershipOpenReveal(
    vehicleName: String,
    driverName: String,
    darkTheme: Boolean,
    revealFraction: Float,
    compact: Boolean,
    modifier: Modifier = Modifier
) {
    val clamped = revealFraction.coerceIn(0f, 1f)
    val (brandName, modelName) = remember(vehicleName) { splitVehicleBrandAndModel(vehicleName) }
    val modelPlusDriver = if (modelName.isNotBlank()) "$modelName  /  $driverName" else driverName
    val accessibilityLine = "$brandName $modelPlusDriver"
    val textShadow = Shadow(
        color = ObsidianBlack.copy(alpha = if (darkTheme) 0.85f else 0.28f),
        offset = Offset(0f, 2f),
        blurRadius = 10f
    )

    Row(
        modifier = modifier
            .graphicsLayer {
                alpha = clamped
                translationY = (1f - clamped) * 28.dp.toPx()
            }
            .drawWithContent {
                // Smooth left-to-right sweep reveal tracking the vehicle's rightward drive-out (no box/banner)
                clipRect(
                    left = 0f,
                    top = 0f,
                    right = size.width * clamped,
                    bottom = size.height
                ) {
                    this@drawWithContent.drawContent()
                }
            }
            .semantics { contentDescription = accessibilityLine }
            .testTag("startup_driver_reveal_overlay"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(if (compact) 12.dp else 16.dp)
    ) {
        VehicleBrandLogo(
            brandName = brandName,
            size = if (compact) 46.dp else 60.dp,
            darkTheme = darkTheme,
            modifier = Modifier.testTag("startup_vehicle_brand_logo")
        )

        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = brandName.uppercase(),
                fontFamily = OryntiqDisplayFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = if (compact) 20.sp else 28.sp,
                letterSpacing = 2.2.sp,
                color = MaterialTheme.colorScheme.onBackground,
                style = MaterialTheme.typography.headlineMedium.copy(shadow = textShadow),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.testTag("startup_vehicle_brand_text")
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (modelName.isNotBlank()) {
                    Text(
                        text = modelName,
                        style = (if (compact) MaterialTheme.typography.titleMedium else MaterialTheme.typography.titleLarge)
                            .copy(shadow = textShadow),
                        fontWeight = FontWeight.SemiBold,
                        color = ChampagneGoldLight,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.testTag("startup_vehicle_model_text")
                    )
                    Text(
                        text = "/",
                        style = (if (compact) MaterialTheme.typography.titleMedium else MaterialTheme.typography.titleLarge)
                            .copy(shadow = textShadow),
                        fontWeight = FontWeight.Bold,
                        color = ChampagneGold.copy(alpha = 0.85f)
                    )
                }
                Text(
                    text = driverName,
                    style = (if (compact) MaterialTheme.typography.titleMedium else MaterialTheme.typography.titleLarge)
                        .copy(shadow = textShadow),
                    fontWeight = FontWeight.Bold,
                    color = ChampagneGoldBright,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.testTag("startup_driver_reveal_text")
                )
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
        animationSpec = tween(220),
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
