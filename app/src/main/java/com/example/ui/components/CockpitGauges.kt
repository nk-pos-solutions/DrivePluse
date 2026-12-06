package com.example.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Paint as AndroidPaint
import android.graphics.RectF
import android.graphics.Typeface
import android.util.LruCache
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.EvStation
import androidx.compose.material.icons.rounded.LocalGasStation
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.CockpitLook
import com.example.data.model.EconomyPoint
import com.example.data.model.FuelAnalytics
import com.example.data.model.GaugeStyle
import com.example.data.model.PowertrainType
import com.example.data.model.TripRecord
import com.example.data.model.UnitSystem
import com.example.data.model.VehicleProfile
import com.example.ui.theme.AmberFuel
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.EmeraldEco
import com.example.ui.theme.LocalCockpitLookSpec
import com.example.ui.theme.LocalCockpitViewportSpec
import com.example.ui.theme.OryntiqDisplayFontFamily
import kotlinx.coroutines.flow.collectLatest
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private const val TOTAL_GAUGE_SEGMENTS = 36
private const val RETRO_OUTER_BLOCKS = 24
private const val RETRO_INNER_BLOCKS = 18
private const val RACING_TICKS = 40

@Composable
fun SegmentedSpeedometerGauge(
    speedKmh: Float,
    unitSystem: UnitSystem,
    look: CockpitLook = CockpitLook.SKYLINE,
    gaugeStyle: GaugeStyle = GaugeStyle.CLASSIC_CLUSTER,
    rpm: Int = 800,
    maxRpm: Int = 7000,
    gearLabel: String = "P",
    powertrain: PowertrainType = PowertrainType.FUEL,
    maxDiameterOverride: Dp? = null,
    speedKmhProvider: (() -> Float)? = null,
    rpmProvider: (() -> Int)? = null,
    gearLabelProvider: (() -> String)? = null,
    modifier: Modifier = Modifier
) {
    CircularTelemetryClusterGauge(
        speedKmh = speedKmh,
        rpm = rpm,
        maxRpm = maxRpm,
        gearLabel = gearLabel,
        unitSystem = unitSystem,
        look = look,
        gaugeStyle = gaugeStyle,
        powertrain = powertrain,
        maxDiameterOverride = maxDiameterOverride,
        speedKmhProvider = speedKmhProvider,
        rpmProvider = rpmProvider,
        gearLabelProvider = gearLabelProvider,
        modifier = modifier
    )
}

@Composable
fun CircularTelemetryClusterGauge(
    speedKmh: Float,
    rpm: Int,
    maxRpm: Int,
    gearLabel: String,
    unitSystem: UnitSystem,
    look: CockpitLook = CockpitLook.SKYLINE,
    gaugeStyle: GaugeStyle = GaugeStyle.CLASSIC_CLUSTER,
    powertrain: PowertrainType = PowertrainType.FUEL,
    maxDiameterOverride: Dp? = null,
    speedKmhProvider: (() -> Float)? = null,
    rpmProvider: (() -> Int)? = null,
    gearLabelProvider: (() -> String)? = null,
    modifier: Modifier = Modifier
) {
    val maxSpeedDisplay = if (unitSystem == UnitSystem.IMPERIAL) 120f else 180f
    val safeMaxRpm = maxRpm.coerceAtLeast(1000)

    val initialSpeedFrac = ((if (unitSystem == UnitSystem.IMPERIAL) speedKmh * 0.621371f else speedKmh) / maxSpeedDisplay)
        .coerceIn(0f, 1f)
    val initialRpmFrac = (rpm.toFloat() / safeMaxRpm.toFloat()).coerceIn(0f, 1f)

    // Animatables read exclusively inside Canvas onDrawBehind so locked 60fps updates skip composition & layout
    val speedAnim = remember { Animatable(initialSpeedFrac) }
    val rpmAnim = remember { Animatable(initialRpmFrac) }

    if (speedKmhProvider != null) {
        LaunchedEffect(speedKmhProvider, maxSpeedDisplay, unitSystem) {
            snapshotFlow { speedKmhProvider() }.collect { liveSpeed ->
                val disp = if (unitSystem == UnitSystem.IMPERIAL) liveSpeed * 0.621371f else liveSpeed
                val targetFrac = (disp / maxSpeedDisplay).coerceIn(0f, 1f)
                speedAnim.snapTo(targetFrac)
            }
        }
    } else {
        LaunchedEffect(initialSpeedFrac) {
            speedAnim.snapTo(initialSpeedFrac)
        }
    }

    if (rpmProvider != null) {
        LaunchedEffect(rpmProvider, safeMaxRpm) {
            snapshotFlow { rpmProvider() }.collect { liveRpm ->
                val targetFrac = (liveRpm.toFloat() / safeMaxRpm.toFloat()).coerceIn(0f, 1f)
                rpmAnim.snapTo(targetFrac)
            }
        }
    } else {
        LaunchedEffect(initialRpmFrac) {
            rpmAnim.snapTo(initialRpmFrac)
        }
    }

    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryAccent = MaterialTheme.colorScheme.tertiary
    val onSurfaceColor = MaterialTheme.colorScheme.onSurface
    val surfaceHighColor = MaterialTheme.colorScheme.surfaceContainerHigh
    val surfaceHighestColor = MaterialTheme.colorScheme.surfaceContainerHighest
    val rpmHighlightColor = when {
        look == CockpitLook.SPORT -> Color(0xFFE11D48)
        powertrain == PowertrainType.EV -> Color(0xFF06B6D4)
        else -> Color(0xFFE2C78E)
    }
    val inactiveColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(
        alpha = if (look == CockpitLook.CLASSIC) 0.16f else 0.22f
    )
    val scaleTextColor = when (gaugeStyle) {
        GaugeStyle.DIGITAL_RETRO -> Color(0xFF6EE7B7)
        GaugeStyle.HIGH_CONTRAST_RACING -> Color(0xFFE2E8F0)
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    val textMeasurer = rememberTextMeasurer()

    val startAngle = when (gaugeStyle) {
        GaugeStyle.HIGH_CONTRAST_RACING -> 135f
        GaugeStyle.DIGITAL_RETRO -> 138f
        GaugeStyle.FLAT_DESIGN -> 140f
        GaugeStyle.CLASSIC_CLUSTER, GaugeStyle.DIGITAL_MINIMAL -> if (look == CockpitLook.SPORT) 135f else 140f
    }
    val sweepTotal = when (gaugeStyle) {
        GaugeStyle.HIGH_CONTRAST_RACING -> 270f
        GaugeStyle.DIGITAL_RETRO -> 264f
        GaugeStyle.FLAT_DESIGN -> 260f
        GaugeStyle.CLASSIC_CLUSTER, GaugeStyle.DIGITAL_MINIMAL -> if (look == CockpitLook.SPORT) 270f else 260f
    }

    val trigTable = remember(startAngle, sweepTotal) {
        Array(TOTAL_GAUGE_SEGMENTS) { i ->
            val frac = i.toFloat() / (TOTAL_GAUGE_SEGMENTS - 1)
            val rad = (startAngle + sweepTotal * frac) * (PI / 180.0)
            cos(rad).toFloat() to sin(rad).toFloat()
        }
    }
    val retroOuterTrig = remember(startAngle, sweepTotal) {
        Array(RETRO_OUTER_BLOCKS) { i ->
            val frac = i.toFloat() / (RETRO_OUTER_BLOCKS - 1)
            val rad = (startAngle + sweepTotal * frac) * (PI / 180.0)
            cos(rad).toFloat() to sin(rad).toFloat()
        }
    }
    val retroInnerTrig = remember(startAngle, sweepTotal) {
        Array(RETRO_INNER_BLOCKS) { i ->
            val frac = i.toFloat() / (RETRO_INNER_BLOCKS - 1)
            val rad = (startAngle + sweepTotal * frac) * (PI / 180.0)
            cos(rad).toFloat() to sin(rad).toFloat()
        }
    }
    val racingTrig = remember(startAngle, sweepTotal) {
        Array(RACING_TICKS) { i ->
            val frac = i.toFloat() / (RACING_TICKS - 1)
            val rad = (startAngle + sweepTotal * frac) * (PI / 180.0)
            cos(rad).toFloat() to sin(rad).toFloat()
        }
    }

    val scaleLabels = remember(unitSystem, look, gaugeStyle) {
        if (look == CockpitLook.SPORT || gaugeStyle == GaugeStyle.HIGH_CONTRAST_RACING) {
            listOf("0", "2", "4", "6", "7")
        } else {
            if (unitSystem == UnitSystem.IMPERIAL) listOf("0", "40", "80", "120")
            else listOf("0", "60", "120", "180")
        }
    }
    val scaleStyle = MaterialTheme.typography.labelSmall.copy(
        fontSize = 9.5.sp,
        fontFamily = when {
            gaugeStyle == GaugeStyle.DIGITAL_RETRO -> FontFamily.Monospace
            look == CockpitLook.CLASSIC -> FontFamily.Serif
            else -> FontFamily.Default
        },
        fontWeight = if (gaugeStyle == GaugeStyle.HIGH_CONTRAST_RACING) FontWeight.Bold else FontWeight.Medium,
        color = scaleTextColor.copy(alpha = if (gaugeStyle == GaugeStyle.HIGH_CONTRAST_RACING) 0.92f else 0.78f)
    )

    val centerTextColor = when (gaugeStyle) {
        GaugeStyle.DIGITAL_RETRO -> Color(0xFF00E676)
        GaugeStyle.HIGH_CONTRAST_RACING -> Color.White
        GaugeStyle.FLAT_DESIGN, GaugeStyle.CLASSIC_CLUSTER, GaugeStyle.DIGITAL_MINIMAL -> secondaryAccent
    }
    val centerUnitColor = when (gaugeStyle) {
        GaugeStyle.DIGITAL_RETRO -> Color(0xFF00E5FF)
        GaugeStyle.HIGH_CONTRAST_RACING -> Color(0xFFFACC15)
        GaugeStyle.FLAT_DESIGN, GaugeStyle.CLASSIC_CLUSTER, GaugeStyle.DIGITAL_MINIMAL -> primaryColor
    }
    val pillContainerColor = when (gaugeStyle) {
        GaugeStyle.DIGITAL_RETRO -> Color(0xFF061A14).copy(alpha = 0.52f)
        GaugeStyle.HIGH_CONTRAST_RACING -> Color(0xFF11161F).copy(alpha = 0.52f)
        GaugeStyle.FLAT_DESIGN -> surfaceHighestColor.copy(alpha = 0.46f)
        GaugeStyle.CLASSIC_CLUSTER, GaugeStyle.DIGITAL_MINIMAL -> surfaceHighColor.copy(alpha = 0.46f)
    }
    val pillBorderColor = when (gaugeStyle) {
        GaugeStyle.FLAT_DESIGN -> primaryColor.copy(alpha = 0.40f)
        GaugeStyle.DIGITAL_RETRO -> Color(0xFF00E676).copy(alpha = 0.7f)
        GaugeStyle.HIGH_CONTRAST_RACING -> Color(0xFFFACC15).copy(alpha = 0.85f)
        GaugeStyle.CLASSIC_CLUSTER, GaugeStyle.DIGITAL_MINIMAL -> (if (look == CockpitLook.SPORT) primaryColor else rpmHighlightColor).copy(alpha = 0.55f)
    }
    val pillTextColor = when (gaugeStyle) {
        GaugeStyle.DIGITAL_RETRO -> Color(0xFF00E676)
        GaugeStyle.HIGH_CONTRAST_RACING -> Color.White
        GaugeStyle.FLAT_DESIGN, GaugeStyle.CLASSIC_CLUSTER, GaugeStyle.DIGITAL_MINIMAL -> secondaryAccent
    }
    val unitLabelUpper = unitSystem.speedLabel.uppercase()

    val viewport = LocalCockpitViewportSpec.current
    val resolvedMaxHeight = maxDiameterOverride ?: viewport.gaugeMaxSize

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(max = resolvedMaxHeight),
        contentAlignment = Alignment.Center
    ) {
        val dialHeight = minOf(maxWidth / 1.08f, maxHeight, resolvedMaxHeight).coerceAtLeast(88.dp)
        val dialWidth = dialHeight * 1.08f
        val ultraCompact = dialHeight < 126.dp
        val compact = dialHeight < 156.dp

        // Pure single-Canvas custom view: dial graphics + digital numerals + gear/RPM pill drawn with zero Compose children
        Spacer(
            modifier = Modifier
                .size(width = dialWidth, height = dialHeight)
                .padding(1.dp)
                .testTag("speedometer_canvas_gauge")
                .semantics {
                    contentDescription = "Speedometer Telemetry Gauge"
                }
                .drawWithCache {
                    val diameter = minOf(size.width, size.height)
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val outerR = diameter * 0.475f
                    val innerR = when (gaugeStyle) {
                        GaugeStyle.FLAT_DESIGN -> diameter * 0.37f
                        GaugeStyle.DIGITAL_RETRO -> diameter * 0.355f
                        GaugeStyle.HIGH_CONTRAST_RACING -> diameter * 0.35f
                        GaugeStyle.CLASSIC_CLUSTER, GaugeStyle.DIGITAL_MINIMAL -> when (look) {
                            CockpitLook.SPORT -> diameter * 0.355f
                            CockpitLook.CLASSIC -> diameter * 0.38f
                            CockpitLook.SKYLINE -> diameter * 0.365f
                        }
                    }
                    val tickStroke = when (look) {
                        CockpitLook.SPORT -> diameter * 0.033f
                        CockpitLook.CLASSIC -> diameter * 0.023f
                        CockpitLook.SKYLINE -> diameter * 0.029f
                    }
                    val bezelStroke = Stroke(width = if (look == CockpitLook.SPORT) 2.4f else 1.6f)
                    val bezelTopLeft = Offset(center.x - outerR * 1.06f, center.y - outerR * 1.06f)
                    val bezelSize = Size(outerR * 2.12f, outerR * 2.12f)

                    // Classic / OEM Cluster geometry
                    val innerRingR = innerR * 0.87f
                    val innerRingTopLeft = Offset(center.x - innerRingR, center.y - innerRingR)
                    val innerRingSize = Size(innerRingR * 2f, innerRingR * 2f)
                    val innerTrackStroke = Stroke(
                        width = if (look == CockpitLook.CLASSIC) diameter * 0.018f else diameter * 0.026f,
                        cap = StrokeCap.Round
                    )

                    val startPts = Array(TOTAL_GAUGE_SEGMENTS) { i ->
                        val (cx, sy) = trigTable[i]
                        Offset(center.x + innerR * cx, center.y + innerR * sy)
                    }
                    val endPts = Array(TOTAL_GAUGE_SEGMENTS) { i ->
                        val (cx, sy) = trigTable[i]
                        Offset(center.x + outerR * cx, center.y + outerR * sy)
                    }

                    // Flat Design geometry
                    val flatOuterR = diameter * 0.425f
                    val flatOuterTopLeft = Offset(center.x - flatOuterR, center.y - flatOuterR)
                    val flatOuterSize = Size(flatOuterR * 2f, flatOuterR * 2f)
                    val flatOuterStroke = Stroke(width = diameter * 0.062f, cap = StrokeCap.Round)
                    val flatInnerR = diameter * 0.335f
                    val flatInnerTopLeft = Offset(center.x - flatInnerR, center.y - flatInnerR)
                    val flatInnerSize = Size(flatInnerR * 2f, flatInnerR * 2f)
                    val flatInnerStroke = Stroke(width = diameter * 0.028f, cap = StrokeCap.Round)
                    val flatCardinalNotches = Array(5) { idx ->
                        val frac = idx / 4f
                        val rad = (startAngle + sweepTotal * frac) * (PI / 180.0)
                        val cx = cos(rad).toFloat()
                        val sy = sin(rad).toFloat()
                        Offset(center.x + (flatOuterR + diameter * 0.044f) * cx, center.y + (flatOuterR + diameter * 0.044f) * sy) to
                            Offset(center.x + (flatOuterR + diameter * 0.064f) * cx, center.y + (flatOuterR + diameter * 0.064f) * sy)
                    }

                    // Digital Retro VFD geometry
                    val retroOuterStartPts = Array(RETRO_OUTER_BLOCKS) { i ->
                        val (cx, sy) = retroOuterTrig[i]
                        Offset(center.x + (diameter * 0.375f) * cx, center.y + (diameter * 0.375f) * sy)
                    }
                    val retroOuterEndPts = Array(RETRO_OUTER_BLOCKS) { i ->
                        val (cx, sy) = retroOuterTrig[i]
                        Offset(center.x + (diameter * 0.455f) * cx, center.y + (diameter * 0.455f) * sy)
                    }
                    val retroInnerStartPts = Array(RETRO_INNER_BLOCKS) { i ->
                        val (cx, sy) = retroInnerTrig[i]
                        Offset(center.x + (diameter * 0.295f) * cx, center.y + (diameter * 0.295f) * sy)
                    }
                    val retroInnerEndPts = Array(RETRO_INNER_BLOCKS) { i ->
                        val (cx, sy) = retroInnerTrig[i]
                        Offset(center.x + (diameter * 0.342f) * cx, center.y + (diameter * 0.342f) * sy)
                    }
                    val retroOuterBlockWidth = diameter * 0.044f
                    val retroInnerBlockWidth = diameter * 0.028f

                    // High-Contrast Racing geometry
                    val racingTrackR = diameter * 0.41f
                    val racingTrackTopLeft = Offset(center.x - racingTrackR, center.y - racingTrackR)
                    val racingTrackSize = Size(racingTrackR * 2f, racingTrackR * 2f)
                    val racingTrackStroke = Stroke(width = diameter * 0.042f, cap = StrokeCap.Butt)
                    val racingTickStarts = Array(RACING_TICKS) { i ->
                        val (cx, sy) = racingTrig[i]
                        val r = if (i % 5 == 0) diameter * 0.348f else diameter * 0.372f
                        Offset(center.x + r * cx, center.y + r * sy)
                    }
                    val racingTickEnds = Array(RACING_TICKS) { i ->
                        val (cx, sy) = racingTrig[i]
                        Offset(center.x + (diameter * 0.455f) * cx, center.y + (diameter * 0.455f) * sy)
                    }
                    val racingCollarR = diameter * 0.245f

                    val labelRadius = when (gaugeStyle) {
                        GaugeStyle.HIGH_CONTRAST_RACING -> diameter * 0.285f
                        GaugeStyle.FLAT_DESIGN -> diameter * 0.265f
                        GaugeStyle.DIGITAL_RETRO -> diameter * 0.235f
                        GaugeStyle.CLASSIC_CLUSTER, GaugeStyle.DIGITAL_MINIMAL -> innerR * 0.72f
                    }
                    val measuredLabels = if (!compact) {
                        scaleLabels.mapIndexed { idx, txt ->
                            val frac = idx.toFloat() / (scaleLabels.size - 1)
                            val rad = (startAngle + sweepTotal * frac) * (PI / 180.0)
                            val measured = textMeasurer.measure(txt, style = scaleStyle)
                            val lx = center.x + (labelRadius * cos(rad)).toFloat() - measured.size.width / 2f
                            val ly = center.y + (labelRadius * sin(rad)).toFloat() - measured.size.height / 2f
                            measured to Offset(lx, ly)
                        }
                    } else emptyList()

                    val radialGlowBrush = Brush.radialGradient(
                        colors = listOf(
                            primaryColor.copy(alpha = if (look == CockpitLook.SPORT) 0.16f else 0.10f),
                            Color.Transparent
                        ),
                        center = center,
                        radius = outerR
                    )

                    // Pre-allocated nativeCanvas Skia paints for zero-allocation 60fps text & badge drawing
                    val speedSizePx = when {
                        ultraCompact -> 22.sp.toPx()
                        compact -> 29.sp.toPx()
                        dialHeight > 220.dp -> 48.sp.toPx()
                        else -> 40.sp.toPx()
                    }
                    val unitSizePx = if (ultraCompact) 8.sp.toPx() else 10.sp.toPx()
                    val pillTextSizePx = if (ultraCompact) 8.sp.toPx() else 9.5.sp.toPx()

                    val isItalicNum = gaugeStyle == GaugeStyle.HIGH_CONTRAST_RACING ||
                        (gaugeStyle == GaugeStyle.CLASSIC_CLUSTER && look == CockpitLook.SPORT)
                    val baseFamily = when {
                        gaugeStyle == GaugeStyle.DIGITAL_RETRO -> Typeface.MONOSPACE
                        look == CockpitLook.CLASSIC -> Typeface.SERIF
                        else -> Typeface.DEFAULT
                    }
                    val tfStyle = if (isItalicNum) Typeface.BOLD_ITALIC else Typeface.BOLD

                    val speedPaint = AndroidPaint(AndroidPaint.ANTI_ALIAS_FLAG).apply {
                        color = centerTextColor.toArgb()
                        textSize = speedSizePx
                        textAlign = AndroidPaint.Align.CENTER
                        typeface = Typeface.create(baseFamily, tfStyle)
                        fontFeatureSettings = "tnum"
                    }
                    val unitPaint = AndroidPaint(AndroidPaint.ANTI_ALIAS_FLAG).apply {
                        color = centerUnitColor.toArgb()
                        textSize = unitSizePx
                        textAlign = AndroidPaint.Align.CENTER
                        typeface = Typeface.create(baseFamily, Typeface.BOLD)
                    }
                    val pillBgPaint = AndroidPaint(AndroidPaint.ANTI_ALIAS_FLAG).apply {
                        style = AndroidPaint.Style.FILL
                        color = pillContainerColor.toArgb()
                    }
                    val pillBorderPaint = AndroidPaint(AndroidPaint.ANTI_ALIAS_FLAG).apply {
                        style = AndroidPaint.Style.STROKE
                        strokeWidth = 1.1.dp.toPx()
                        color = pillBorderColor.toArgb()
                    }
                    val pillTextPaint = AndroidPaint(AndroidPaint.ANTI_ALIAS_FLAG).apply {
                        color = pillTextColor.toArgb()
                        textSize = pillTextSizePx
                        textAlign = AndroidPaint.Align.CENTER
                        typeface = Typeface.create(baseFamily, Typeface.BOLD)
                        fontFeatureSettings = "tnum"
                    }
                    val pillRect = RectF()
                    val pillCornerPx = when (gaugeStyle) {
                        GaugeStyle.DIGITAL_RETRO -> 6.dp.toPx()
                        GaugeStyle.HIGH_CONTRAST_RACING -> 10.dp.toPx()
                        else -> 50.dp.toPx()
                    }
                    val speedBaselineY = center.y - (dialHeight * 0.04f).toPx()
                    val unitBaselineY = speedBaselineY + unitSizePx * 1.38f
                    val pillCenterY = size.height - (dialHeight * 0.155f).toPx()
                    val pillPadH = if (ultraCompact) 7.dp.toPx() else 10.dp.toPx()
                    val pillHalfH = if (ultraCompact) 8.5.dp.toPx() else 11.dp.toPx()

                    val sharedBackgroundLayer: DrawScope.() -> Unit = {
                        if (look != CockpitLook.CLASSIC) {
                            drawRect(brush = radialGlowBrush)
                        }
                        when (gaugeStyle) {
                            GaugeStyle.FLAT_DESIGN -> {
                                drawArc(
                                    color = inactiveColor.copy(alpha = 0.28f),
                                    startAngle = startAngle,
                                    sweepAngle = sweepTotal,
                                    useCenter = false,
                                    topLeft = flatOuterTopLeft,
                                    size = flatOuterSize,
                                    style = flatOuterStroke
                                )
                                flatCardinalNotches.forEach { (p1, p2) ->
                                    drawLine(
                                        color = scaleTextColor.copy(alpha = 0.55f),
                                        start = p1,
                                        end = p2,
                                        strokeWidth = diameter * 0.012f,
                                        cap = StrokeCap.Round
                                    )
                                }
                                drawArc(
                                    color = inactiveColor.copy(alpha = 0.22f),
                                    startAngle = startAngle,
                                    sweepAngle = sweepTotal,
                                    useCenter = false,
                                    topLeft = flatInnerTopLeft,
                                    size = flatInnerSize,
                                    style = flatInnerStroke
                                )
                            }
                            GaugeStyle.DIGITAL_RETRO -> {
                                for (i in 0 until RETRO_OUTER_BLOCKS) {
                                    drawLine(
                                        color = inactiveColor.copy(alpha = 0.20f),
                                        start = retroOuterStartPts[i],
                                        end = retroOuterEndPts[i],
                                        strokeWidth = retroOuterBlockWidth,
                                        cap = StrokeCap.Square
                                    )
                                }
                                for (i in 0 until RETRO_INNER_BLOCKS) {
                                    drawLine(
                                        color = inactiveColor.copy(alpha = 0.20f),
                                        start = retroInnerStartPts[i],
                                        end = retroInnerEndPts[i],
                                        strokeWidth = retroInnerBlockWidth,
                                        cap = StrokeCap.Square
                                    )
                                }
                            }
                            GaugeStyle.HIGH_CONTRAST_RACING -> {
                                drawArc(
                                    color = inactiveColor.copy(alpha = 0.24f),
                                    startAngle = startAngle,
                                    sweepAngle = sweepTotal,
                                    useCenter = false,
                                    topLeft = racingTrackTopLeft,
                                    size = racingTrackSize,
                                    style = racingTrackStroke
                                )
                                for (i in 0 until RACING_TICKS) {
                                    drawLine(
                                        color = scaleTextColor.copy(alpha = if (i % 5 == 0) 0.85f else 0.40f),
                                        start = racingTickStarts[i],
                                        end = racingTickEnds[i],
                                        strokeWidth = if (i % 5 == 0) diameter * 0.010f else diameter * 0.005f,
                                        cap = StrokeCap.Butt
                                    )
                                }
                            }
                            GaugeStyle.CLASSIC_CLUSTER, GaugeStyle.DIGITAL_MINIMAL -> {
                                drawCircle(
                                    color = surfaceHighColor.copy(alpha = if (look == CockpitLook.CLASSIC) 0.36f else 0.24f),
                                    radius = outerR,
                                    center = center
                                )
                                drawCircle(
                                    color = primaryColor.copy(alpha = if (look == CockpitLook.SPORT) 0.35f else 0.22f),
                                    radius = outerR,
                                    center = center,
                                    style = bezelStroke
                                )
                                for (i in 0 until TOTAL_GAUGE_SEGMENTS) {
                                    val isMajor = i % 6 == 0
                                    val tickColor = if (isMajor) scaleTextColor.copy(alpha = 0.85f) else inactiveColor
                                    drawLine(
                                        color = tickColor,
                                        start = startPts[i],
                                        end = endPts[i],
                                        strokeWidth = if (isMajor) tickStroke * 1.25f else tickStroke,
                                        cap = StrokeCap.Round
                                    )
                                }
                                drawArc(
                                    color = inactiveColor.copy(alpha = 0.25f),
                                    startAngle = startAngle,
                                    sweepAngle = sweepTotal,
                                    useCenter = false,
                                    topLeft = innerRingTopLeft,
                                    size = innerRingSize,
                                    style = innerTrackStroke
                                )
                            }
                        }
                        measuredLabels.forEach { (measured, offset) ->
                            drawText(measured, topLeft = offset)
                        }
                    }

                    onDrawBehind {
                        sharedBackgroundLayer()
                        val curSpeedFrac = speedAnim.value
                        val curRpmFrac = rpmAnim.value
                        val liveRpmInt = rpmProvider?.invoke() ?: rpm
                        val liveGearStr = gearLabelProvider?.invoke() ?: gearLabel

                        when (gaugeStyle) {
                            GaugeStyle.FLAT_DESIGN -> {
                                drawArc(
                                    color = inactiveColor.copy(alpha = 0.28f),
                                    startAngle = startAngle,
                                    sweepAngle = sweepTotal,
                                    useCenter = false,
                                    topLeft = flatOuterTopLeft,
                                    size = flatOuterSize,
                                    style = flatOuterStroke
                                )
                                val speedSweep = (sweepTotal * curSpeedFrac).coerceAtLeast(2f)
                                drawArc(
                                    color = primaryColor,
                                    startAngle = startAngle,
                                    sweepAngle = speedSweep,
                                    useCenter = false,
                                    topLeft = flatOuterTopLeft,
                                    size = flatOuterSize,
                                    style = flatOuterStroke
                                )
                                flatCardinalNotches.forEach { (p1, p2) ->
                                    drawLine(
                                        color = scaleTextColor.copy(alpha = 0.55f),
                                        start = p1,
                                        end = p2,
                                        strokeWidth = diameter * 0.012f,
                                        cap = StrokeCap.Round
                                    )
                                }
                                drawArc(
                                    color = inactiveColor.copy(alpha = 0.22f),
                                    startAngle = startAngle,
                                    sweepAngle = sweepTotal,
                                    useCenter = false,
                                    topLeft = flatInnerTopLeft,
                                    size = flatInnerSize,
                                    style = flatInnerStroke
                                )
                                val flatInnerColor = if (curRpmFrac > 0.82f) CrimsonAlert else secondaryAccent
                                drawArc(
                                    color = flatInnerColor,
                                    startAngle = startAngle,
                                    sweepAngle = (sweepTotal * curRpmFrac).coerceAtLeast(2f),
                                    useCenter = false,
                                    topLeft = flatInnerTopLeft,
                                    size = flatInnerSize,
                                    style = flatInnerStroke
                                )
                                measuredLabels.forEach { (layout, offset) ->
                                    drawText(textLayoutResult = layout, topLeft = offset)
                                }
                            }

                            GaugeStyle.DIGITAL_RETRO -> {
                                drawCircle(color = Color(0xFF07110E).copy(alpha = 0.48f), radius = outerR * 1.03f, center = center)
                                drawCircle(color = Color(0xFF14532D), radius = outerR * 1.03f, center = center, style = Stroke(width = 2.2f))
                                drawCircle(color = Color(0xFF064E3B).copy(alpha = 0.65f), radius = diameter * 0.268f, center = center, style = Stroke(width = 1.4f))

                                val litSpeedBlocks = (curSpeedFrac * RETRO_OUTER_BLOCKS).roundToInt()
                                for (i in 0 until RETRO_OUTER_BLOCKS) {
                                    val isLit = i < litSpeedBlocks || (curSpeedFrac > 0.01f && i == 0)
                                    val zoneColor = when {
                                        i >= RETRO_OUTER_BLOCKS - 4 -> Color(0xFFFF3D00)
                                        i >= RETRO_OUTER_BLOCKS - 9 -> Color(0xFFFFB300)
                                        else -> Color(0xFF00E676)
                                    }
                                    drawLine(
                                        color = if (isLit) zoneColor else Color(0xFF122620),
                                        start = retroOuterStartPts[i],
                                        end = retroOuterEndPts[i],
                                        strokeWidth = retroOuterBlockWidth,
                                        cap = StrokeCap.Butt
                                    )
                                }

                                val litRpmBlocks = (curRpmFrac * RETRO_INNER_BLOCKS).roundToInt()
                                for (i in 0 until RETRO_INNER_BLOCKS) {
                                    val isLit = i < litRpmBlocks || (curRpmFrac > 0.01f && i == 0)
                                    val rpmBlockColor = if (i >= RETRO_INNER_BLOCKS - 3) Color(0xFFFF3D00) else Color(0xFF00E5FF)
                                    drawLine(
                                        color = if (isLit) rpmBlockColor else Color(0xFF0F2229),
                                        start = retroInnerStartPts[i],
                                        end = retroInnerEndPts[i],
                                        strokeWidth = retroInnerBlockWidth,
                                        cap = StrokeCap.Butt
                                    )
                                }
                                measuredLabels.forEach { (layout, offset) ->
                                    drawText(textLayoutResult = layout, topLeft = offset)
                                }
                            }

                            GaugeStyle.HIGH_CONTRAST_RACING -> {
                                drawCircle(color = Color(0xFF090B0E).copy(alpha = 0.48f), radius = outerR * 1.05f, center = center)
                                drawCircle(color = Color(0xFFE2E8F0).copy(alpha = 0.85f), radius = outerR * 1.05f, center = center, style = Stroke(width = 2.6f))
                                drawArc(
                                    color = Color(0xFF1E293B),
                                    startAngle = startAngle,
                                    sweepAngle = sweepTotal,
                                    useCenter = false,
                                    topLeft = racingTrackTopLeft,
                                    size = racingTrackSize,
                                    style = racingTrackStroke
                                )
                                val redlineStart = startAngle + sweepTotal * 0.76f
                                drawArc(
                                    color = Color(0xFFEF4444).copy(alpha = 0.50f),
                                    startAngle = redlineStart,
                                    sweepAngle = sweepTotal * 0.24f,
                                    useCenter = false,
                                    topLeft = racingTrackTopLeft,
                                    size = racingTrackSize,
                                    style = racingTrackStroke
                                )
                                val rpmSweep = (sweepTotal * curRpmFrac).coerceAtLeast(2f)
                                drawArc(
                                    color = Color(0xFFFACC15),
                                    startAngle = startAngle,
                                    sweepAngle = (sweepTotal * 0.76f).coerceAtMost(rpmSweep),
                                    useCenter = false,
                                    topLeft = racingTrackTopLeft,
                                    size = racingTrackSize,
                                    style = racingTrackStroke
                                )
                                if (rpmSweep > sweepTotal * 0.76f) {
                                    drawArc(
                                        color = Color(0xFFFF2D20),
                                        startAngle = redlineStart,
                                        sweepAngle = (rpmSweep - sweepTotal * 0.76f).coerceAtLeast(1f),
                                        useCenter = false,
                                        topLeft = racingTrackTopLeft,
                                        size = racingTrackSize,
                                        style = racingTrackStroke
                                    )
                                }
                                for (i in 0 until RACING_TICKS) {
                                    val isMajor = i % 5 == 0
                                    val isRedZone = i >= (RACING_TICKS * 0.76f).roundToInt()
                                    drawLine(
                                        color = when {
                                            isRedZone -> Color(0xFFFF453A)
                                            isMajor -> Color.White
                                            else -> Color(0xFF94A3B8)
                                        },
                                        start = racingTickStarts[i],
                                        end = racingTickEnds[i],
                                        strokeWidth = if (isMajor) diameter * 0.016f else diameter * 0.008f,
                                        cap = StrokeCap.Butt
                                    )
                                }
                                drawCircle(color = Color(0xFF334155), radius = racingCollarR, center = center, style = Stroke(width = 2.0f))
                                measuredLabels.forEach { (layout, offset) ->
                                    drawText(textLayoutResult = layout, topLeft = offset)
                                }
                                val needleAngle = (startAngle + sweepTotal * curRpmFrac) * (PI / 180.0)
                                val nCos = cos(needleAngle).toFloat()
                                val nSin = sin(needleAngle).toFloat()
                                val needleInner = Offset(center.x + (racingCollarR * 1.01f) * nCos, center.y + (racingCollarR * 1.01f) * nSin)
                                val needleOuter = Offset(center.x + (outerR * 1.04f) * nCos, center.y + (outerR * 1.04f) * nSin)
                                drawLine(color = Color(0xFFFF2D20), start = needleInner, end = needleOuter, strokeWidth = diameter * 0.028f, cap = StrokeCap.Round)
                                drawLine(color = Color.White, start = needleInner, end = needleOuter, strokeWidth = diameter * 0.014f, cap = StrokeCap.Round)
                            }

                            GaugeStyle.CLASSIC_CLUSTER, GaugeStyle.DIGITAL_MINIMAL -> {
                                val outerFrac = if (look == CockpitLook.SPORT) curRpmFrac else curSpeedFrac
                                val innerFrac = if (look == CockpitLook.SPORT) curSpeedFrac else curRpmFrac
                                val litSegments = (outerFrac * TOTAL_GAUGE_SEGMENTS).roundToInt()

                                val drawCluster: DrawScope.() -> Unit = {
                                    if (look != CockpitLook.CLASSIC) {
                                        drawCircle(brush = radialGlowBrush, radius = outerR, center = center)
                                        drawArc(
                                            color = inactiveColor.copy(alpha = 0.45f),
                                            startAngle = startAngle,
                                            sweepAngle = sweepTotal,
                                            useCenter = false,
                                            topLeft = bezelTopLeft,
                                            size = bezelSize,
                                            style = bezelStroke
                                        )
                                    }
                                    for (i in 0 until TOTAL_GAUGE_SEGMENTS) {
                                        val isLit = i < litSegments || (outerFrac > 0.005f && i == 0)
                                        val inRedlineZone = look == CockpitLook.SPORT && i >= TOTAL_GAUGE_SEGMENTS - 8
                                        val segColor = when {
                                            isLit && inRedlineZone -> Color(0xFFFF3B30)
                                            isLit -> primaryColor
                                            inRedlineZone -> Color(0xFFFF3B30).copy(alpha = 0.25f)
                                            else -> inactiveColor
                                        }
                                        drawLine(
                                            color = segColor,
                                            start = startPts[i],
                                            end = endPts[i],
                                            strokeWidth = tickStroke,
                                            cap = if (look == CockpitLook.SPORT) StrokeCap.Round else StrokeCap.Butt
                                        )
                                    }
                                    drawArc(
                                        color = inactiveColor.copy(alpha = 0.35f),
                                        startAngle = startAngle,
                                        sweepAngle = sweepTotal,
                                        useCenter = false,
                                        topLeft = innerRingTopLeft,
                                        size = innerRingSize,
                                        style = innerTrackStroke
                                    )
                                    val innerColor = if (look == CockpitLook.SPORT) rpmHighlightColor else rpmHighlightColor
                                    drawArc(
                                        color = innerColor,
                                        startAngle = startAngle,
                                        sweepAngle = (sweepTotal * innerFrac).coerceAtLeast(1.5f),
                                        useCenter = false,
                                        topLeft = innerRingTopLeft,
                                        size = innerRingSize,
                                        style = innerTrackStroke
                                    )
                                    val tipFrac = if (look == CockpitLook.SPORT) curSpeedFrac else curRpmFrac
                                    val tipAngleRad = (startAngle + sweepTotal * tipFrac) * (PI / 180.0)
                                    val tipPos = Offset(
                                        center.x + (innerRingR * cos(tipAngleRad)).toFloat(),
                                        center.y + (innerRingR * sin(tipAngleRad)).toFloat()
                                    )
                                    drawCircle(color = innerColor.copy(alpha = 0.38f), radius = diameter * 0.036f, center = tipPos)
                                    drawCircle(color = Color.White, radius = diameter * 0.015f, center = tipPos)

                                    if (look == CockpitLook.SPORT) {
                                        val rpmRad = (startAngle + sweepTotal * curRpmFrac) * (PI / 180.0)
                                        drawLine(
                                            color = Color.White,
                                            start = Offset(center.x + (innerR * 0.90f * cos(rpmRad)).toFloat(), center.y + (innerR * 0.90f * sin(rpmRad)).toFloat()),
                                            end = Offset(center.x + (outerR * 1.04f * cos(rpmRad)).toFloat(), center.y + (outerR * 1.04f * sin(rpmRad)).toFloat()),
                                            strokeWidth = diameter * 0.018f,
                                            cap = StrokeCap.Round
                                        )
                                    }
                                    measuredLabels.forEach { (layout, offset) ->
                                        drawText(textLayoutResult = layout, topLeft = offset)
                                    }
                                }
                                if (look == CockpitLook.SPORT) {
                                    withTransform({ rotate(degrees = -5.0f, pivot = center) }) {
                                        drawCluster()
                                    }
                                } else {
                                    drawCluster()
                                }
                            }
                        }

                        // Native Skia Canvas drawing for Speed Readout, Unit Label, and Gear/RPM Pill (zero recompositions)
                        val animatedDispSpeed = (curSpeedFrac * maxSpeedDisplay).roundToInt()
                        val canvas = drawContext.canvas.nativeCanvas
                        canvas.drawText(animatedDispSpeed.toString(), center.x, speedBaselineY, speedPaint)
                        canvas.drawText(unitLabelUpper, center.x, unitBaselineY, unitPaint)

                        val rpmFormatted = if (liveRpmInt >= 1000) {
                            String.format(java.util.Locale.US, "%.1fk", liveRpmInt / 1000f)
                        } else {
                            liveRpmInt.toString()
                        }
                        val pillStr = when {
                            gaugeStyle == GaugeStyle.DIGITAL_RETRO -> "[$liveGearStr|$rpmFormatted]"
                            ultraCompact -> "$liveGearStr · $rpmFormatted"
                            else -> "$liveGearStr • $rpmFormatted RPM"
                        }
                        val pillHalfW = (pillTextPaint.measureText(pillStr) * 0.5f) + pillPadH
                        pillRect.set(
                            center.x - pillHalfW,
                            pillCenterY - pillHalfH,
                            center.x + pillHalfW,
                            pillCenterY + pillHalfH
                        )
                        canvas.drawRoundRect(pillRect, pillCornerPx, pillCornerPx, pillBgPaint)
                        if (pillBorderColor != Color.Transparent) {
                            canvas.drawRoundRect(pillRect, pillCornerPx, pillCornerPx, pillBorderPaint)
                        }
                        val textY = pillCenterY - (pillTextPaint.descent() + pillTextPaint.ascent()) * 0.5f
                        canvas.drawText(pillStr, center.x, textY, pillTextPaint)
                    }
                }
        )
    }
}

@Composable
fun DigitalSpeedometerDisplay(
    speedKmh: Float = 0f,
    unitSystem: UnitSystem,
    powertrain: PowertrainType,
    rpm: Int = 800,
    gearLabel: String = "P",
    speedKmhProvider: (() -> Float)? = null,
    gearLabelProvider: (() -> String)? = null,
    rpmProvider: (() -> Int)? = null,
    compactPreview: Boolean = false,
    modifier: Modifier = Modifier
) {
    val lookSpec = LocalCockpitLookSpec.current
    val liveSpeedKmh = speedKmhProvider?.invoke() ?: speedKmh
    val liveGearLabel = gearLabelProvider?.invoke() ?: gearLabel
    val liveRpm = rpmProvider?.invoke() ?: rpm
    val dispSpeed = if (unitSystem == UnitSystem.IMPERIAL) (liveSpeedKmh * 0.621371f).roundToInt() else liveSpeedKmh.roundToInt()
    val speedUnit = unitSystem.speedLabel.uppercase(java.util.Locale.ENGLISH)

    val rpmFormatted = if (powertrain == PowertrainType.EV) {
        "${(liveSpeedKmh * 58f).roundToInt().coerceIn(0, 10000)} RPM"
    } else if (liveRpm >= 1000) {
        String.format(java.util.Locale.US, "%.1fk RPM", liveRpm / 1000f)
    } else {
        "$liveRpm RPM"
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("digital_speedometer_gauge")
            .semantics { contentDescription = "Digital Speedometer Gauge" },
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = dispSpeed.toString(),
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = if (compactPreview) 44.sp else 78.sp,
                        lineHeight = if (compactPreview) 48.sp else 84.sp,
                        fontWeight = if (lookSpec.look == CockpitLook.CLASSIC) FontWeight.SemiBold else FontWeight.Bold,
                        fontFamily = lookSpec.telemetryFontFamily
                    ),
                    color = if (lookSpec.useSportRedAccents) Color.White else MaterialTheme.colorScheme.tertiary,
                    maxLines = 1
                )
                Spacer(Modifier.width(if (compactPreview) 4.dp else 8.dp))
                Text(
                    text = speedUnit,
                    style = if (compactPreview) MaterialTheme.typography.labelLarge else MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(bottom = if (compactPreview) 6.dp else 12.dp),
                    maxLines = 1
                )
            }

            Spacer(Modifier.height(if (compactPreview) 4.dp else 6.dp))

            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = if (lookSpec.minimalGlow) 0.30f else 0.44f),
                shape = RoundedCornerShape(50),
                border = BorderStroke(
                    lookSpec.cardBorderWidth,
                    if (lookSpec.useSportRedAccents && liveSpeedKmh > 60f) {
                        lookSpec.sportAccentColor.copy(alpha = 0.72f)
                    } else {
                        MaterialTheme.colorScheme.primary.copy(alpha = lookSpec.cardBorderAlpha)
                    }
                )
            ) {
                Row(
                    modifier = Modifier.padding(
                        horizontal = if (compactPreview) 10.dp else 16.dp,
                        vertical = if (compactPreview) 4.dp else 6.dp
                    ),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(if (compactPreview) 5.dp else 8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(if (compactPreview) 6.dp else 8.dp)
                            .clip(CircleShape)
                            .background(
                                when {
                                    lookSpec.useSportRedAccents && liveSpeedKmh > 1.5f -> lookSpec.sportAccentColor
                                    liveSpeedKmh > 1.5f -> EmeraldEco
                                    else -> MaterialTheme.colorScheme.primary
                                }
                            )
                    )
                    Text(
                        text = if (compactPreview) "$liveGearLabel · $rpmFormatted" else "GEAR $liveGearLabel  •  $rpmFormatted",
                        style = if (compactPreview) MaterialTheme.typography.labelSmall else MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

private val studioVehicleBitmapCache = object : LruCache<String, ImageBitmap>(10) {}

internal fun recolorStudioVehicleBitmap(
    source: Bitmap,
    spec: StudioVehicleRenderSpec,
    paintColorHex: Long
): Bitmap {
    if (paintColorHex == 0L) return source
    val w = source.width
    val h = source.height
    if (w <= 0 || h <= 0) return source

    val pixels = IntArray(w * h)
    source.getPixels(pixels, 0, w, 0, 0, w, h)

    val tr = ((paintColorHex ushr 16) and 0xFF).toFloat()
    val tg = ((paintColorHex ushr 8) and 0xFF).toFloat()
    val tb = (paintColorHex and 0xFF).toFloat()
    val targetLum = (0.299f * tr + 0.587f * tg + 0.114f * tb) / 255f

    val rwX = spec.rearWheelX * w
    val fwX = spec.frontWheelX * w
    val wy = spec.wheelY * h
    val tireRadius = h * spec.rimRadiusFraction * 1.56f
    val tireRadiusSq = tireRadius * tireRadius

    val hlX = spec.headlightX * w
    val hlY = spec.headlightY * h
    val hlRx = w * 0.055f
    val hlRy = h * 0.085f

    val cabinYMax = h * 0.46f
    val cabinXMin = w * 0.18f
    val cabinXMax = w * 0.72f

    var idx = 0
    for (y in 0 until h) {
        val inCabinY = y < cabinYMax
        val dyW = y - wy
        val dyWSq = dyW * dyW
        val dyHl = (y - hlY) / hlRy
        for (x in 0 until w) {
            val c = pixels[idx]
            val a = (c ushr 24) and 0xFF
            if (a >= 18) {
                val dxR = x - rwX
                val dxF = x - fwX
                val insideWheel = (dxR * dxR + dyWSq <= tireRadiusSq) || (dxF * dxF + dyWSq <= tireRadiusSq)
                val dxHl = (x - hlX) / hlRx
                val insideHeadlight = (dxHl * dxHl + dyHl * dyHl <= 1.0f)

                if (!insideWheel && !insideHeadlight) {
                    val r = (c ushr 16) and 0xFF
                    val g = (c ushr 8) and 0xFF
                    val b = c and 0xFF

                    val isWarmLight = (r - g > 24 && r - b > 24)
                    if (!isWarmLight) {
                        val lum = (0.299f * r + 0.587f * g + 0.114f * b) / 255f
                        val lumWeight = ((lum - 0.31f) / 0.08f).coerceIn(0f, 1f)
                        if (lumWeight > 0.01f) {
                            val glassGreen = if (inCabinY && x > cabinXMin && x < cabinXMax && g > r + 6 && g >= b) {
                                ((g - r - 6f) / 8f).coerceIn(0f, 1f)
                            } else 0f
                            val paintWeight = lumWeight * (1f - glassGreen)
                            if (paintWeight > 0.01f) {
                                val s = ((lum - 0.30f) / 0.65f).coerceIn(0.06f, 1.15f)
                                val gain = when {
                                    targetLum > 0.88f -> 0.72f + 0.30f * s
                                    targetLum < 0.16f -> 0.44f + 0.92f * s
                                    else -> 0.28f + 0.86f * s
                                }
                                val specGlow = ((lum - 0.84f) / 0.16f).coerceIn(0f, 1f) * if (targetLum < 0.16f) 0.24f else 0.28f
                                val nr = (tr * gain * (1f - specGlow) + 255f * specGlow).coerceIn(0f, 255f)
                                val ng = (tg * gain * (1f - specGlow) + 255f * specGlow).coerceIn(0f, 255f)
                                val nb = (tb * gain * (1f - specGlow) + 255f * specGlow).coerceIn(0f, 255f)

                                val finalR = (r + (nr - r) * paintWeight).roundToInt().coerceIn(0, 255)
                                val finalG = (g + (ng - g) * paintWeight).roundToInt().coerceIn(0, 255)
                                val finalB = (b + (nb - b) * paintWeight).roundToInt().coerceIn(0, 255)
                                pixels[idx] = (a shl 24) or (finalR shl 16) or (finalG shl 8) or finalB
                            }
                        }
                    }
                }
            }
            idx++
        }
    }

    val out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
    out.setPixels(pixels, 0, w, 0, 0, w, h)
    return out
}

private fun loadStudioVehicleBitmap(
    context: Context,
    spec: StudioVehicleRenderSpec,
    paintColorHex: Long = 0L
): ImageBitmap? = runCatching {
    val cacheKey = "${spec.drawableRes}_${paintColorHex}"
    studioVehicleBitmapCache.get(cacheKey)?.let { return@runCatching it }
    val raw = BitmapFactory.decodeResource(context.resources, spec.drawableRes) ?: return@runCatching null
    val finalBmp = if (paintColorHex != 0L) recolorStudioVehicleBitmap(raw, spec, paintColorHex) else raw
    val img = finalBmp.asImageBitmap()
    studioVehicleBitmapCache.put(cacheKey, img)
    img
}.getOrNull()

private fun DrawScope.drawStudioPhotoVehicleRender(
    vehicleBitmap: ImageBitmap,
    spec: StudioVehicleRenderSpec,
    carLeft: Float,
    carWidth: Float,
    carHeight: Float,
    groundY: Float,
    darkTheme: Boolean,
    speedKmh: Float,
    wheelPhase: Float
) {
    val carTop = groundY - carHeight * 0.992f
    val rearWheelCenter = Offset(carLeft + carWidth * spec.rearWheelX, carTop + carHeight * spec.wheelY)
    val frontWheelCenter = Offset(carLeft + carWidth * spec.frontWheelX, carTop + carHeight * spec.wheelY)
    val headlightPos = Offset(carLeft + carWidth * spec.headlightX, carTop + carHeight * spec.headlightY)
    val taillightPos = Offset(carLeft + carWidth * spec.taillightX, carTop + carHeight * spec.taillightY)

    // Soft tire/chassis contact shadow on studio floor
    val contactShadowWidth = carWidth * 0.92f
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(
                Color.Black.copy(alpha = if (darkTheme) 0.78f else 0.44f),
                Color.Black.copy(alpha = 0.22f),
                Color.Transparent
            ),
            center = Offset(carLeft + carWidth * 0.49f, groundY + carHeight * 0.015f),
            radius = contactShadowWidth * 0.52f
        ),
        topLeft = Offset(carLeft + carWidth * 0.03f, groundY - carHeight * 0.045f),
        size = Size(contactShadowWidth, carHeight * 0.11f)
    )

    // Night / ignition headlight beam wash extending right from the matched vehicle's headlamp
    if (darkTheme) {
        val beamLen = carWidth * 0.28f
        val beamPath = Path().apply {
            moveTo(headlightPos.x, headlightPos.y - carHeight * 0.055f)
            lineTo(headlightPos.x + beamLen, headlightPos.y + carHeight * 0.14f)
            lineTo(headlightPos.x + beamLen * 0.76f, groundY + carHeight * 0.02f)
            lineTo(headlightPos.x - carWidth * 0.015f, headlightPos.y + carHeight * 0.055f)
            close()
        }
        drawPath(
            path = beamPath,
            brush = Brush.horizontalGradient(
                colors = listOf(
                    Color(0xFFFEF9C3).copy(alpha = 0.36f),
                    Color(0xFFFEF08A).copy(alpha = 0.10f),
                    Color.Transparent
                ),
                startX = headlightPos.x,
                endX = headlightPos.x + beamLen
            )
        )
    }

    // Extracted transparent studio side-profile render (already bodywork-recolored with 0 square bounding artifacts)
    drawImage(
        image = vehicleBitmap,
        dstOffset = IntOffset(carLeft.roundToInt(), carTop.roundToInt()),
        dstSize = IntSize(carWidth.roundToInt().coerceAtLeast(1), carHeight.roundToInt().coerceAtLeast(1)),
        filterQuality = FilterQuality.High
    )

    // Dynamic alloy wheel motion highlights when driving (> 1.5 km/h)
    if (speedKmh > 1.5f) {
        val rimRadius = carHeight * spec.rimRadiusFraction
        val rotDeg = wheelPhase * 360f
        val spokeCount = spec.wheelSpokeCount.coerceIn(4, 8)
        listOf(rearWheelCenter, frontWheelCenter).forEach { hub ->
            drawCircle(
                color = Color(0xFFCBD5E1).copy(alpha = 0.16f),
                radius = rimRadius,
                center = hub
            )
            withTransform({ rotate(degrees = rotDeg, pivot = hub) }) {
                for (spoke in 0 until spokeCount) {
                    val ang = spoke * (2.0 * PI / spokeCount)
                    val sx = hub.x + cos(ang).toFloat() * rimRadius * 0.90f
                    val sy = hub.y + sin(ang).toFloat() * rimRadius * 0.90f
                    drawLine(
                        color = Color.White.copy(alpha = 0.24f),
                        start = hub,
                        end = Offset(sx, sy),
                        strokeWidth = (rimRadius * 0.20f).coerceAtLeast(1.4f),
                        cap = StrokeCap.Round
                    )
                }
            }
        }
    }

    // Subtle ruby taillight & LED DRL accent glow in Night / Headlights-on mode
    if (darkTheme) {
        val tlR = (carHeight * 0.095f).coerceAtLeast(4f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFEF4444).copy(alpha = 0.42f), Color.Transparent),
                center = taillightPos,
                radius = tlR
            ),
            radius = tlR,
            center = taillightPos
        )
        val drlCenter = Offset(carLeft + carWidth * spec.drlX, carTop + carHeight * spec.drlY)
        val drlR = (carHeight * 0.085f).coerceAtLeast(4f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFEF9C3).copy(alpha = 0.55f), Color.Transparent),
                center = drlCenter,
                radius = drlR
            ),
            radius = drlR,
            center = drlCenter
        )
    }
}

@Composable
fun VehicleCenterpieceStage(
    look: CockpitLook,
    darkTheme: Boolean,
    vehicleName: String = "Renault Kwid",
    odometerText: String = "",
    powertrainLabel: String = "",
    economyText: String = "",
    speedKmh: Float = 0f,
    gearLabel: String = "P",
    rpm: Int = 800,
    paintColorHex: Long = 0L,
    compact: Boolean = false,
    statusProvider: (() -> Pair<Float, String>)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val accent = MaterialTheme.colorScheme.primary
    val studioSpec = remember(vehicleName) { resolveStudioVehicleRenderSpec(vehicleName) }
    val studioBitmap = remember(studioSpec, paintColorHex, context) {
        studioSpec?.let { loadStudioVehicleBitmap(context, it, paintColorHex) }
    }
    val currentStudioBitmap by rememberUpdatedState(studioBitmap)
    val signature = remember(vehicleName) { resolveVehicleVisualSignature(vehicleName) }
    val currentPaintColorHex by rememberUpdatedState(paintColorHex)
    val stageAspectRatio = if (studioBitmap != null) {
        studioBitmap.width.toFloat() / studioBitmap.height.coerceAtLeast(1)
    } else {
        signature.aspectRatio
    }
    val wheelPhaseState = remember { mutableFloatStateOf(0f) }

    // Locked 60fps wheel rotation ONLY when moving (> 1.5 km/h); 0% idle frame cost when parked
    if (statusProvider != null) {
        LaunchedEffect(statusProvider) {
            snapshotFlow { statusProvider().first }.collectLatest { liveSpd ->
                if (liveSpd > 1.5f) {
                    var lastNanos = 0L
                    while (true) {
                        withFrameNanos { now ->
                            if (lastNanos != 0L) {
                                val dtSec = (now - lastNanos) / 1_000_000_000f
                                val revPerSec = (liveSpd / 16f).coerceIn(0.4f, 6.5f)
                                wheelPhaseState.floatValue = (wheelPhaseState.floatValue + dtSec * revPerSec) % 1f
                            }
                            lastNanos = now
                        }
                    }
                }
            }
        }
    } else {
        LaunchedEffect(speedKmh) {
            if (speedKmh > 1.5f) {
                var lastNanos = 0L
                while (true) {
                    withFrameNanos { now ->
                        if (lastNanos != 0L) {
                            val dtSec = (now - lastNanos) / 1_000_000_000f
                            val revPerSec = (speedKmh / 16f).coerceIn(0.4f, 6.5f)
                            wheelPhaseState.floatValue = (wheelPhaseState.floatValue + dtSec * revPerSec) % 1f
                        }
                        lastNanos = now
                    }
                }
            }
        }
    }

    val staticMeta = remember(vehicleName, powertrainLabel, odometerText, economyText) {
        buildList {
            add(vehicleName.ifBlank { "Renault Kwid" })
            if (powertrainLabel.isNotBlank()) add(powertrainLabel.uppercase())
            val cleanOdo = odometerText.removePrefix("ODO ").trim()
            if (cleanOdo.isNotBlank()) add(cleanOdo)
            if (economyText.isNotBlank()) add(economyText)
        }.joinToString("  •  ")
    }

    // Cardless Studio Vehicle Stage — geometry & photo render cached in drawWithCache for locked 60fps
    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("vehicle_centerpiece_stage")
    ) {
        Spacer(
            modifier = Modifier
                .fillMaxSize()
                .testTag(if (studioSpec != null && studioBitmap != null) studioSpec.testTag else "vector_vehicle_render")
                .semantics { contentDescription = vehicleName }
                .drawWithCache {
                    val w = size.width
                    val h = size.height
                    val groundY = h * 0.915f
                    val topClearance = if (compact) 14.dp.toPx() else 18.dp.toPx()
                    val availH = (groundY - topClearance).coerceAtLeast(48f)
                    val carHeight = minOf(availH * 0.98f, (w * 0.98f) / stageAspectRatio).coerceAtLeast(36f)
                    val carWidth = (carHeight * stageAspectRatio).coerceAtMost(w * 0.98f)
                    val carLeft = (w - carWidth) * 0.5f

                    val cachedGeom = if (studioBitmap == null) {
                        prepareVehicleSilhouetteGeometry(
                            carWidth = carWidth,
                            carHeight = carHeight,
                            carLeft = carLeft,
                            groundY = groundY,
                            vehicleName = vehicleName
                        )
                    } else null

                    val floorGlowBrush = Brush.verticalGradient(
                        colors = listOf(
                            accent.copy(alpha = if (darkTheme) 0.16f else 0.08f),
                            Color.Transparent
                        ),
                        startY = groundY,
                        endY = h
                    )
                    val horizonBrush = Brush.horizontalGradient(
                        colors = listOf(
                            Color.Transparent,
                            accent.copy(alpha = if (darkTheme) 0.88f else 0.65f),
                            accent.copy(alpha = if (darkTheme) 0.88f else 0.65f),
                            Color.Transparent
                        ),
                        startX = w * 0.03f,
                        endX = w * 0.97f
                    )
                    val stageRadialGlow = Brush.radialGradient(
                        colors = listOf(
                            accent.copy(alpha = if (darkTheme) 0.14f else 0.07f),
                            Color.Transparent
                        ),
                        center = Offset(w * 0.50f, h * 0.58f),
                        radius = maxOf(w, h) * 0.56f
                    )

                    onDrawBehind {
                        drawRect(brush = stageRadialGlow)
                        drawRect(
                            brush = floorGlowBrush,
                            topLeft = Offset(0f, groundY),
                            size = Size(w, h - groundY)
                        )
                        drawLine(
                            brush = horizonBrush,
                            start = Offset(w * 0.03f, groundY),
                            end = Offset(w * 0.97f, groundY),
                            strokeWidth = 1.6.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                        val liveSpd = statusProvider?.invoke()?.first ?: speedKmh
                        val activeStudioBitmap = currentStudioBitmap
                        if (studioSpec != null && activeStudioBitmap != null) {
                            drawStudioPhotoVehicleRender(
                                vehicleBitmap = activeStudioBitmap,
                                spec = studioSpec,
                                carLeft = carLeft,
                                carWidth = carWidth,
                                carHeight = carHeight,
                                groundY = groundY,
                                darkTheme = darkTheme,
                                speedKmh = liveSpd,
                                wheelPhase = wheelPhaseState.floatValue
                            )
                        } else if (cachedGeom != null) {
                            drawStudioVehicleModel(
                                geom = cachedGeom,
                                carWidth = carWidth,
                                carHeight = carHeight,
                                carLeft = carLeft,
                                groundY = groundY,
                                look = look,
                                darkTheme = darkTheme,
                                speedKmh = liveSpd,
                                wheelPhase = wheelPhaseState.floatValue,
                                accent = accent,
                                paintColorHex = currentPaintColorHex
                            )
                        }
                    }
                }
        )

        VehicleFloatingDetailsPill(
            staticMeta = staticMeta,
            accent = accent,
            darkTheme = darkTheme,
            compact = compact,
            statusProvider = statusProvider ?: { speedKmh to gearLabel },
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}

@Composable
fun StartupVehicleShowcase(
    look: CockpitLook,
    darkTheme: Boolean,
    vehicleName: String,
    headlightsOnProvider: () -> Boolean,
    ignitionGlowProvider: () -> Float,
    crankVibrationProvider: () -> Float = { 0f },
    paintColorHex: Long = 0L,
    dockOnLeft: Boolean = true,
    horizontalOffsetFractionProvider: () -> Float = { 0f },
    wheelPhaseProvider: () -> Float = { 0f },
    wheelSpeedKmhProvider: () -> Float = { 0f },
    ignitionPulseProvider: () -> Float = { 0f },
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val accent = MaterialTheme.colorScheme.primary
    val studioSpec = remember(vehicleName) { resolveStudioVehicleRenderSpec(vehicleName) }
    val studioBitmap = remember(studioSpec, paintColorHex, context) {
        studioSpec?.let { loadStudioVehicleBitmap(context, it, paintColorHex) }
    }
    val currentStudioBitmap by rememberUpdatedState(studioBitmap)
    val signature = remember(vehicleName) { resolveVehicleVisualSignature(vehicleName) }
    val currentPaintColorHex by rememberUpdatedState(paintColorHex)
    val stageAspectRatio = if (studioBitmap != null) {
        studioBitmap.width.toFloat() / studioBitmap.height.coerceAtLeast(1)
    } else {
        signature.aspectRatio
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("startup_vehicle_showcase")
    ) {
        Spacer(
            modifier = Modifier
                .fillMaxSize()
                .testTag(if (studioSpec != null && studioBitmap != null) studioSpec.startupTestTag else "startup_vector_render")
                .semantics { contentDescription = "Vehicle startup model: $vehicleName" }
                .graphicsLayer {
                    val vib = crankVibrationProvider()
                    val hFrac = horizontalOffsetFractionProvider()
                    translationY = vib
                    translationX = vib * 0.45f + hFrac * size.width
                }
                .drawWithCache {
                    val w = size.width
                    val h = size.height
                    val groundY = h * 0.84f
                    val topClearance = 16.dp.toPx()
                    val availH = (groundY - topClearance).coerceAtLeast(64f)
                    val carHeight = minOf(availH * 0.90f, (w * 0.78f) / stageAspectRatio).coerceAtLeast(48f)
                    val carWidth = (carHeight * stageAspectRatio).coerceAtMost(w * 0.80f)
                    val carLeft = if (dockOnLeft) {
                        (w * 0.06f).coerceAtMost((w - carWidth).coerceAtLeast(0f) * 0.35f)
                    } else {
                        (w - carWidth) * 0.5f
                    }
                    val carTop = groundY - carHeight * 0.992f

                    val cachedGeom = if (studioBitmap == null) {
                        prepareVehicleSilhouetteGeometry(
                            carWidth = carWidth,
                            carHeight = carHeight,
                            carLeft = carLeft,
                            groundY = groundY,
                            vehicleName = vehicleName
                        )
                    } else null

                    val spotlightBrush = Brush.radialGradient(
                        colors = listOf(
                            accent.copy(alpha = if (darkTheme) 0.28f else 0.18f),
                            Color.Transparent
                        ),
                        center = Offset(carLeft + carWidth * 0.52f, h * 0.54f),
                        radius = maxOf(w, h) * 0.52f
                    )
                    val floorBrush = Brush.verticalGradient(
                        colors = listOf(
                            accent.copy(alpha = 0.20f),
                            Color.Transparent
                        ),
                        startY = groundY,
                        endY = h
                    )
                    val horizonBrush = Brush.horizontalGradient(
                        colors = listOf(
                            Color.Transparent,
                            accent.copy(alpha = 0.92f),
                            accent.copy(alpha = 0.92f),
                            Color.Transparent
                        ),
                        startX = w * 0.02f,
                        endX = w * 0.98f
                    )
                    val hlCenter = if (studioSpec != null && studioBitmap != null) {
                        Offset(carLeft + carWidth * studioSpec.headlightX, carTop + carHeight * studioSpec.headlightY)
                    } else {
                        cachedGeom!!.headlightPos
                    }
                    val hlRadius = (carWidth * 0.17f).coerceAtLeast(8f)
                    val headlightFlareBrush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFFFEF9C3).copy(alpha = 0.84f),
                            Color(0xFFE2C78E).copy(alpha = 0.30f),
                            Color.Transparent
                        ),
                        center = hlCenter,
                        radius = hlRadius
                    )
                    val tlCenter = if (studioSpec != null && studioBitmap != null) {
                        Offset(carLeft + carWidth * studioSpec.taillightX, carTop + carHeight * studioSpec.taillightY)
                    } else {
                        cachedGeom!!.taillightPos
                    }
                    val tlRadius = (carWidth * 0.105f).coerceAtLeast(6f)
                    val taillightFlareBrush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFFEF4444).copy(alpha = 0.68f),
                            Color(0xFFDC2626).copy(alpha = 0.20f),
                            Color.Transparent
                        ),
                        center = tlCenter,
                        radius = tlRadius
                    )

                    onDrawBehind {
                        val clampedGlow = ignitionGlowProvider().coerceIn(0f, 1f)
                        val lightsOn = headlightsOnProvider()
                        val liveWheelSpeed = wheelSpeedKmhProvider()
                        val liveWheelPhase = wheelPhaseProvider()
                        val pulseProgress = ignitionPulseProvider().coerceIn(0f, 1f)

                        drawRect(
                            brush = spotlightBrush,
                            alpha = (0.20f + 0.80f * clampedGlow).coerceIn(0f, 1f)
                        )
                        drawRect(
                            brush = floorBrush,
                            topLeft = Offset(0f, groundY),
                            size = Size(w, h - groundY),
                            alpha = (0.20f + 0.80f * clampedGlow).coerceIn(0f, 1f)
                        )
                        drawLine(
                            brush = horizonBrush,
                            start = Offset(w * 0.02f, groundY),
                            end = Offset(w * 0.98f, groundY),
                            strokeWidth = 2.dp.toPx(),
                            cap = StrokeCap.Round,
                            alpha = (0.28f + 0.72f * clampedGlow).coerceIn(0f, 1f)
                        )

                        // Engine ignition shockwave ring & Champagne Gold energy burst around front engine bay
                        if (pulseProgress > 0.01f && pulseProgress < 0.99f) {
                            val ringAlpha = ((1f - pulseProgress) * 0.85f).coerceIn(0f, 1f)
                            val engineCenter = Offset(carLeft + carWidth * 0.66f, carTop + carHeight * 0.56f)
                            val outerPulseR = carWidth * (0.14f + pulseProgress * 0.68f)
                            val innerPulseR = carWidth * (0.08f + pulseProgress * 0.42f)
                            drawCircle(
                                color = accent.copy(alpha = ringAlpha * 0.52f),
                                radius = outerPulseR,
                                center = engineCenter,
                                style = Stroke(width = (3.4f * (1f - pulseProgress * 0.5f)).dp.toPx())
                            )
                            drawCircle(
                                color = Color(0xFFF3DFB7).copy(alpha = ringAlpha * 0.72f),
                                radius = innerPulseR,
                                center = engineCenter,
                                style = Stroke(width = (2.0f * (1f - pulseProgress * 0.4f)).dp.toPx())
                            )
                        }

                        // Champagne gold aero motion trails behind chassis during left-entry or right drive-off
                        if (liveWheelSpeed > 8f) {
                            val trailAlpha = ((liveWheelSpeed - 8f) / 70f).coerceIn(0.15f, 0.72f)
                            val trailYs = floatArrayOf(
                                carTop + carHeight * 0.34f,
                                carTop + carHeight * 0.56f,
                                carTop + carHeight * 0.76f
                            )
                            trailYs.forEachIndexed { idx, ty ->
                                val len = carWidth * (0.28f + idx * 0.09f)
                                drawLine(
                                    brush = Brush.horizontalGradient(
                                        colors = listOf(
                                            Color.Transparent,
                                            accent.copy(alpha = trailAlpha)
                                        ),
                                        startX = carLeft - len,
                                        endX = carLeft + carWidth * 0.08f
                                    ),
                                    start = Offset(carLeft - len, ty),
                                    end = Offset(carLeft + carWidth * 0.08f, ty),
                                    strokeWidth = (1.6f - idx * 0.25f).dp.toPx(),
                                    cap = StrokeCap.Round
                                )
                            }
                        }

                        val activeStudioBitmap = currentStudioBitmap
                        if (studioSpec != null && activeStudioBitmap != null) {
                            drawStudioPhotoVehicleRender(
                                vehicleBitmap = activeStudioBitmap,
                                spec = studioSpec,
                                carLeft = carLeft,
                                carWidth = carWidth,
                                carHeight = carHeight,
                                groundY = groundY,
                                darkTheme = lightsOn,
                                speedKmh = liveWheelSpeed,
                                wheelPhase = liveWheelPhase
                            )
                        } else if (cachedGeom != null) {
                            drawStudioVehicleModel(
                                geom = cachedGeom,
                                carWidth = carWidth,
                                carHeight = carHeight,
                                carLeft = carLeft,
                                groundY = groundY,
                                look = look,
                                darkTheme = lightsOn,
                                speedKmh = liveWheelSpeed,
                                wheelPhase = liveWheelPhase,
                                accent = accent,
                                paintColorHex = currentPaintColorHex
                            )
                        }

                        if (lightsOn && clampedGlow > 0.05f) {
                            drawCircle(
                                brush = headlightFlareBrush,
                                radius = hlRadius,
                                center = hlCenter,
                                alpha = clampedGlow
                            )
                            drawCircle(
                                brush = taillightFlareBrush,
                                radius = tlRadius,
                                center = tlCenter,
                                alpha = clampedGlow
                            )
                        }
                    }
                }
        )
    }
}

@Composable
private fun VehicleFloatingDetailsPill(
    staticMeta: String,
    accent: Color,
    darkTheme: Boolean,
    compact: Boolean,
    statusProvider: () -> Pair<Float, String>,
    modifier: Modifier = Modifier
) {
    val (liveSpeed, liveGear) = statusProvider()
    val isMoving = liveSpeed > 1.5f
    val statusText = when {
        isMoving -> "$liveGear · ${liveSpeed.roundToInt()} km/h"
        liveGear == "P" -> "PARKED"
        else -> "READY · $liveGear"
    }
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = if (darkTheme) 0.34f else 0.44f),
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.24f)),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(if (isMoving) EmeraldEco else accent)
            )
            Text(
                text = "$staticMeta  •  $statusText",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = if (compact) 8.5.sp else 9.5.sp
                ),
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.92f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

fun fuelLevelProgressColor(fraction: Float): Color {
    val clamped = fraction.coerceIn(0f, 1f)
    return when {
        clamped >= 0.70f -> EmeraldEco
        clamped >= 0.35f -> {
            val t = (clamped - 0.35f) / 0.35f
            lerp(AmberFuel, EmeraldEco, t)
        }
        clamped >= 0.15f -> {
            val t = (clamped - 0.15f) / 0.20f
            lerp(CrimsonAlert, AmberFuel, t)
        }
        else -> CrimsonAlert
    }
}

@Composable
fun SquareEnergyGaugeCard(
    profile: VehicleProfile,
    analytics: FuelAnalytics,
    compact: Boolean = false,
    onLogFillUp: () -> Unit,
    onCardClick: () -> Unit,
    onOpenQrReport: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val lookSpec = LocalCockpitLookSpec.current
    val unitSystem = profile.resolvedUnitSystem
    val powertrain = profile.resolvedPowertrain
    val isEv = powertrain == PowertrainType.EV
    val isHybrid = powertrain == PowertrainType.HYBRID

    val targetFuelPct = analytics.tankPercentage.coerceIn(0f, 1f)
    val targetEvPct = analytics.batteryPercentage.coerceIn(0f, 1f)
    val primaryTargetPct = if (isEv) targetEvPct else targetFuelPct

    val fuelAnim = remember { Animatable(targetFuelPct) }
    val evAnim = remember { Animatable(targetEvPct) }
    LaunchedEffect(targetFuelPct) {
        fuelAnim.animateTo(
            targetValue = targetFuelPct,
            animationSpec = spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessMediumLow)
        )
    }
    LaunchedEffect(targetEvPct) {
        evAnim.animateTo(
            targetValue = targetEvPct,
            animationSpec = spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessMediumLow)
        )
    }

    val fuelStatusColor = fuelLevelProgressColor(fuelAnim.value)
    val batteryStatusColor = if (evAnim.value > 0.30f) Color(0xFF06B6D4) else fuelLevelProgressColor(evAnim.value)
    val cardPrimaryColor = if (isEv) Color(0xFF06B6D4) else if (isHybrid) fuelStatusColor else fuelStatusColor

    val statusColor = animateColorAsState(
        targetValue = cardPrimaryColor,
        animationSpec = tween(durationMillis = 360),
        label = "squareGaugeStatusColor"
    ).value

    val fuelPctInt = (fuelAnim.value * 100f).roundToInt()
    val evPctInt = (evAnim.value * 100f).roundToInt()
    val primaryPctInt = if (isEv) evPctInt else fuelPctInt
    val tickColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.50f)

    val capacitySummary = when (powertrain) {
        PowertrainType.EV -> "${CockpitFormatters.formatEnergyKwh(analytics.remainingBatteryKwh, 1)} / ${CockpitFormatters.formatEnergyKwh(profile.batteryCapacityKwh, 0)}"
        PowertrainType.HYBRID -> "Fuel: ${CockpitFormatters.formatVolume(analytics.remainingFuelLiters, unitSystem, 1)} • Bat: ${CockpitFormatters.formatEnergyKwh(analytics.remainingBatteryKwh, 1)}"
        PowertrainType.FUEL -> "${CockpitFormatters.formatVolume(analytics.remainingFuelLiters, unitSystem, 1)} / ${CockpitFormatters.formatVolume(profile.tankCapacityLiters, unitSystem, 0)}"
    }
    val economySummary = when (powertrain) {
        PowertrainType.EV -> CockpitFormatters.formatEvEconomy(analytics.effectiveKwhPer100Km, unitSystem)
        else -> CockpitFormatters.formatEconomy(analytics.effectiveLPer100Km, unitSystem)
    }
    val rangeSummary = "${CockpitFormatters.formatDistance(analytics.estimatedRangeKm, unitSystem, 0)} range"

    Surface(
        color = Color.Transparent,
        shape = RoundedCornerShape(lookSpec.cardCornerRadius),
        border = BorderStroke(1.2.dp, statusColor.copy(alpha = 0.42f)),
        modifier = modifier
            .clip(RoundedCornerShape(lookSpec.cardCornerRadius))
            .clickable(onClick = onCardClick)
            .testTag("fuel_cockpit_card")
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val narrowCard = maxWidth < 176.dp
            val isTightCard = compact || narrowCard

            val trimPad = remember { PlatformTextStyle(includeFontPadding = false) }
            val trimLineHeight = remember {
                LineHeightStyle(
                    alignment = LineHeightStyle.Alignment.Center,
                    trim = LineHeightStyle.Trim.Both
                )
            }
            val surfaceTint = MaterialTheme.colorScheme.surfaceContainer
            val readabilityScrim = remember(surfaceTint) {
                Brush.verticalGradient(
                    colors = listOf(
                        surfaceTint.copy(alpha = 0.16f),
                        surfaceTint.copy(alpha = 0.02f),
                        surfaceTint.copy(alpha = 0.18f)
                    )
                )
            }

            // Background Live Liquid Vessels (Full card for Fuel/EV, or partitioned 2 vessels for Hybrid)
            // Percentage sits directly inside the animated liquid vessel
            if (isHybrid) {
                Row(modifier = Modifier.fillMaxSize()) {
                    LiveLiquidFuelVessel(
                        levelProvider = { fuelAnim.value },
                        liquidColor = fuelStatusColor,
                        tickColor = tickColor,
                        overlayLabel = "FUEL",
                        overlayPercentText = "$fuelPctInt%",
                        compactText = isTightCard,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .testTag("fuel_liquid_visual_partition")
                    )
                    Box(
                        modifier = Modifier
                            .width(1.5.dp)
                            .fillMaxHeight()
                            .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                    )
                    LiveLiquidFuelVessel(
                        levelProvider = { evAnim.value },
                        liquidColor = batteryStatusColor,
                        tickColor = tickColor,
                        overlayLabel = "BAT",
                        overlayPercentText = "$evPctInt%",
                        compactText = isTightCard,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .testTag("battery_liquid_visual_partition")
                    )
                }
            } else {
                LiveLiquidFuelVessel(
                    levelProvider = { if (isEv) evAnim.value else fuelAnim.value },
                    liquidColor = if (isEv) batteryStatusColor else fuelStatusColor,
                    tickColor = tickColor,
                    overlayLabel = null,
                    overlayPercentText = "$primaryPctInt%",
                    compactText = isTightCard,
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("fuel_liquid_visual")
                )
            }

            Spacer(
                modifier = Modifier
                    .fillMaxSize()
                    .background(readabilityScrim)
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = if (isTightCard) 7.dp else 9.dp, vertical = if (isTightCard) 4.dp else 5.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // 1. Compact Header: Powertrain label + Quick "+" fill & QR report buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = when (powertrain) {
                                PowertrainType.EV -> Icons.Rounded.EvStation
                                PowertrainType.HYBRID -> Icons.Rounded.Bolt
                                PowertrainType.FUEL -> Icons.Rounded.LocalGasStation
                            },
                            contentDescription = "Fuel Gauge",
                            tint = statusColor,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = when (powertrain) {
                                PowertrainType.EV -> if (narrowCard) "EV" else "EV CHARGE"
                                PowertrainType.HYBRID -> if (narrowCard) "HYBRID" else "FUEL & BAT"
                                PowertrainType.FUEL -> if (narrowCard) "FUEL" else "FUEL LEVEL"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 9.sp,
                                lineHeight = 11.sp,
                                platformStyle = trimPad,
                                lineHeightStyle = trimLineHeight
                            ),
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    val actionBtnSize = if (isTightCard) 20.dp else 23.dp
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(if (narrowCard) 3.dp else 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (onOpenQrReport != null) {
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.56f),
                                shape = CircleShape,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                                modifier = Modifier
                                    .size(actionBtnSize)
                                    .clip(CircleShape)
                                    .clickable(onClick = onOpenQrReport)
                                    .testTag("energy_gauge_qr_button")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.QrCode2,
                                        contentDescription = "QR Report",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(if (narrowCard) 11.dp else 13.dp)
                                    )
                                }
                            }
                        }

                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.62f),
                            shape = CircleShape,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)),
                            modifier = Modifier
                                .size(actionBtnSize)
                                .clip(CircleShape)
                                .clickable(onClick = onLogFillUp)
                                .testTag("quick_log_fuel_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = if (isEv) "Log EV Charge" else "Log Fuel Fill-Up",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(if (narrowCard) 11.dp else 13.dp)
                                )
                            }
                        }
                    }
                }

                // 3. Compact Footer: Capacity + Range & Economy
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "$capacitySummary · $rangeSummary",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = if (isTightCard) 7.8.sp else 8.6.sp,
                            lineHeight = 10.sp,
                            platformStyle = trimPad,
                            lineHeightStyle = trimLineHeight
                        ),
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = economySummary,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = if (isTightCard) 7.4.sp else 8.4.sp,
                            lineHeight = 10.sp,
                            platformStyle = trimPad,
                            lineHeightStyle = trimLineHeight
                        ),
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

private data class LiquidBubbleSeed(
    val xFrac: Float,
    val phaseOffset: Float,
    val speedMul: Float,
    val radiusMul: Float
)

private val FuelBubbleSeeds = List(10) { idx ->
    LiquidBubbleSeed(
        xFrac = 0.08f + ((idx * 37) % 84) / 100f,
        phaseOffset = (idx * 0.19f) % 1f,
        speedMul = 2f + (idx % 3),
        radiusMul = 0.65f + (idx % 3) * 0.30f
    )
}

@Composable
private fun LiveLiquidFuelVessel(
    levelProvider: () -> Float,
    liquidColor: Color,
    tickColor: Color,
    overlayLabel: String? = null,
    overlayPercentText: String = "",
    compactText: Boolean = false,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "liveLiquidFuel")
    val cyclePhase = transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "liquidCyclePhase"
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.drawWithCache {
            val w = size.width
            val h = size.height
            val twoPi = (2.0 * PI).toFloat()
            val vesselClipPath = Path().apply {
                addRoundRect(
                    androidx.compose.ui.geometry.RoundRect(
                        left = 0f,
                        top = 0f,
                        right = w,
                        bottom = h,
                        cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
                    )
                )
            }
            val backWavePath = Path()
            val frontWavePath = Path()
            val meniscusPath = Path()

            val liquidBodyBrush = Brush.verticalGradient(
                colors = listOf(
                    liquidColor.copy(alpha = 0.88f),
                    lerp(liquidColor, Color.Black, 0.28f).copy(alpha = 0.92f)
                )
            )
            val backWaveColor = lerp(liquidColor, Color.Black, 0.14f).copy(alpha = 0.44f)
            val meniscusColor = Color.White.copy(alpha = 0.66f)
            val shimmerBubbleColor = Color.White.copy(alpha = 0.36f)
            val glassSheenBrush = Brush.verticalGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.12f),
                    Color.Transparent
                ),
                startY = 0f,
                endY = h * 0.42f
            )

            onDrawBehind {
                if (w <= 2f || h <= 2f) return@onDrawBehind
                val level = levelProvider().coerceIn(0f, 1f)
                val p = cyclePhase.value
                val waveAngle = p * 2f * twoPi

                val edgeTaper = when {
                    level < 0.06f -> level / 0.06f
                    level > 0.94f -> (1f - level) / 0.06f
                    else -> 1f
                }
                val waveAmp = (h * 0.095f).coerceIn(1.2.dp.toPx(), 3.8.dp.toPx()) * edgeTaper
                val surfaceY = (h * (1f - level)).coerceIn(0f, h)

                clipPath(vesselClipPath) {
                    if (level > 0.01f) {
                        val steps = 24
                        val stepW = w / steps

                        backWavePath.rewind()
                        backWavePath.moveTo(0f, h)
                        for (i in 0..steps) {
                            val x = i * stepW
                            val xNorm = i.toFloat() / steps
                            val wy = (surfaceY + sin(-waveAngle * 0.85f + xNorm * 5.2f + 1.1f) * (waveAmp * 0.85f))
                                .coerceIn(0f, h)
                            backWavePath.lineTo(x, wy)
                        }
                        backWavePath.lineTo(w, h)
                        backWavePath.close()

                        frontWavePath.rewind()
                        meniscusPath.rewind()
                        frontWavePath.moveTo(0f, h)
                        for (i in 0..steps) {
                            val x = i * stepW
                            val xNorm = i.toFloat() / steps
                            val wy = (surfaceY + sin(waveAngle + xNorm * 4.5f) * waveAmp)
                                .coerceIn(0f, h)
                            frontWavePath.lineTo(x, wy)
                            if (i == 0) {
                                meniscusPath.moveTo(x, wy)
                            } else {
                                meniscusPath.lineTo(x, wy)
                            }
                        }
                        frontWavePath.lineTo(w, h)
                        frontWavePath.close()

                        drawPath(path = backWavePath, color = backWaveColor)
                        drawPath(path = frontWavePath, brush = liquidBodyBrush)

                        if (level > 0.08f) {
                            clipPath(frontWavePath) {
                                val travelH = (h - surfaceY).coerceAtLeast(4f)
                                val baseR = (h * 0.045f).coerceIn(1.dp.toPx(), 2.2.dp.toPx())
                                for (i in FuelBubbleSeeds.indices) {
                                    val bubble = FuelBubbleSeeds[i]
                                    val rise = (p * bubble.speedMul + bubble.phaseOffset) % 1f
                                    val by = h - rise * travelH
                                    val bx = w * bubble.xFrac + sin((p * 3f + bubble.phaseOffset) * twoPi) * 2.dp.toPx()
                                    drawCircle(
                                        color = shimmerBubbleColor,
                                        radius = baseR * bubble.radiusMul,
                                        center = Offset(bx, by)
                                    )
                                }
                            }
                        }

                        if (level in 0.02f..0.98f) {
                            drawPath(
                                path = meniscusPath,
                                color = meniscusColor,
                                style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round)
                            )
                        }
                    }

                    // Graduated tank gauge ticks inside glass
                    val tickStroke = 1.dp.toPx()
                    val leftTickLen = 6.dp.toPx()
                    val midTickLen = 9.dp.toPx()
                    drawLine(
                        color = tickColor,
                        start = Offset(0f, h * 0.25f),
                        end = Offset(leftTickLen, h * 0.25f),
                        strokeWidth = tickStroke
                    )
                    drawLine(
                        color = tickColor.copy(alpha = 0.72f),
                        start = Offset(0f, h * 0.50f),
                        end = Offset(midTickLen, h * 0.50f),
                        strokeWidth = tickStroke
                    )
                    drawLine(
                        color = tickColor,
                        start = Offset(0f, h * 0.75f),
                        end = Offset(leftTickLen, h * 0.75f),
                        strokeWidth = tickStroke
                    )

                    // Subtle top glass reflection sheen
                    drawRect(brush = glassSheenBrush)
                }
            }
        }
    ) {
        if (overlayPercentText.isNotEmpty()) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                if (!overlayLabel.isNullOrBlank()) {
                    Text(
                        text = overlayLabel,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = if (compactText) 7.5.sp else 8.5.sp,
                            fontWeight = FontWeight.Bold,
                            shadow = Shadow(
                                color = Color.Black.copy(alpha = 0.75f),
                                offset = Offset(0f, 1f),
                                blurRadius = 3f
                            )
                        ),
                        color = Color.White.copy(alpha = 0.92f),
                        maxLines = 1
                    )
                }
                Text(
                    text = overlayPercentText,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = when {
                            overlayLabel != null && compactText -> 13.sp
                            overlayLabel != null -> 15.sp
                            compactText -> 15.sp
                            else -> 18.sp
                        },
                        fontWeight = FontWeight.ExtraBold,
                        fontFamily = OryntiqDisplayFontFamily,
                        shadow = Shadow(
                            color = Color.Black.copy(alpha = 0.80f),
                            offset = Offset(0f, 1.5f),
                            blurRadius = 4f
                        )
                    ),
                    color = Color.White,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun FuelLevelBarGauge(
    tankPercentage: Float,
    isEv: Boolean = false,
    modifier: Modifier = Modifier
) {
    val targetPct = tankPercentage.coerceIn(0f, 1f)
    val barAnim = remember { Animatable(targetPct) }
    LaunchedEffect(targetPct) {
        barAnim.animateTo(
            targetValue = targetPct,
            animationSpec = spring(stiffness = Spring.StiffnessMediumLow)
        )
    }
    val targetFillColor = if (isEv && targetPct > 0.30f) {
        Color(0xFF06B6D4)
    } else {
        fuelLevelProgressColor(targetPct)
    }
    val fillColor = animateColorAsState(
        targetValue = targetFillColor,
        animationSpec = tween(durationMillis = 360),
        label = "fuelLevelBarColor"
    ).value
    val trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.28f)

    LinearProgressIndicator(
        progress = { barAnim.value },
        color = fillColor,
        trackColor = trackColor,
        gapSize = 0.dp,
        drawStopIndicator = {},
        modifier = modifier
            .fillMaxWidth()
            .height(9.dp)
            .clip(RoundedCornerShape(50))
    )
}

@Composable
fun FuelEconomyTrendChart(
    points: List<EconomyPoint>,
    unitSystem: UnitSystem,
    isEv: Boolean = false,
    modifier: Modifier = Modifier
) {
    if (points.isEmpty()) {
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.5f),
            shape = RoundedCornerShape(16.dp),
            modifier = modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.LocalGasStation,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = if (isEv) "Log 2+ full EV charges to plot real kWh/100km efficiency"
                    else "Log 2+ full-tank fill-ups to plot real fuel economy",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        return
    }

    val barColor = if (isEv) Color(0xFF06B6D4) else MaterialTheme.colorScheme.primary
    val accentColor = MaterialTheme.colorScheme.secondary
    val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
    val maxVal = remember(points) { (points.maxOf { it.litersPer100Km } * 1.2).coerceAtLeast(10.0) }

    Column(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(128.dp)
                .padding(vertical = 6.dp)
                .drawWithCache {
                    val h = size.height
                    val w = size.width
                    val barBrush = Brush.verticalGradient(
                        colors = listOf(barColor, accentColor.copy(alpha = 0.75f))
                    )
                    val corner = CornerRadius(10f, 10f)
                    val slotWidth = w / points.size.coerceAtLeast(1)
                    val barWidth = (slotWidth * 0.48f).coerceIn(14f, 44f)

                    onDrawBehind {
                        for (step in 1..3) {
                            val y = h * (step / 4f)
                            drawLine(
                                color = gridColor,
                                start = Offset(0f, y),
                                end = Offset(w, y),
                                strokeWidth = 1.5f
                            )
                        }
                        points.forEachIndexed { idx, pt ->
                            val ratio = (pt.litersPer100Km / maxVal).toFloat().coerceIn(0.08f, 1f)
                            val barHeight = h * ratio
                            val left = idx * slotWidth + (slotWidth - barWidth) / 2f
                            val top = h - barHeight
                            drawRoundRect(
                                brush = barBrush,
                                topLeft = Offset(left, top),
                                size = Size(barWidth, barHeight),
                                cornerRadius = corner
                            )
                        }
                    }
                }
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            points.forEach { pt ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (isEv) {
                            CockpitFormatters.formatEvEconomy(pt.litersPer100Km, unitSystem).substringBefore(" ")
                        } else {
                            CockpitFormatters.formatEconomy(pt.litersPer100Km, unitSystem).substringBefore(" ")
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = pt.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

// Studio vehicle vector rendering moved to VehicleVectorRenderer.kt

@Composable
fun DriveSessionTrendLineChart(
    trip: TripRecord,
    unitSystem: UnitSystem,
    isEv: Boolean,
    modifier: Modifier = Modifier
) {
    val speedColor = MaterialTheme.colorScheme.primary
    val efficiencyColor = if (isEv) Color(0xFF06B6D4) else MaterialTheme.colorScheme.tertiary
    val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.22f)
    val cardBg = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.7f)

    val pointsCount = 6
    val avgSpd = trip.avgSpeedKmh.toFloat().coerceAtLeast(10f)
    val maxSpd = trip.maxSpeedKmh.toFloat().coerceAtLeast(avgSpd * 1.25f)
    val speedPoints = remember(trip.id) {
        listOf(
            avgSpd * 0.4f,
            avgSpd * 0.75f,
            avgSpd * 1.1f,
            maxSpd * 0.9f,
            avgSpd * 0.95f,
            avgSpd * 0.5f
        ).map { if (unitSystem == UnitSystem.IMPERIAL) it * 0.621371f else it }
    }

    val baseEff = if (isEv) 18.0 else 7.5
    val efficiencyPoints = remember(trip.id) {
        listOf(
            baseEff * 1.15,
            baseEff * 0.95,
            baseEff * 1.05,
            baseEff * 1.25,
            baseEff * 0.98,
            baseEff * 1.0
        )
    }

    Surface(
        color = cardBg,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Session Trends (Speed vs Efficiency)",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(speedColor))
                        Text("Speed", style = MaterialTheme.typography.labelSmall, color = speedColor)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(efficiencyColor))
                        Text(if (isEv) "kWh/100km" else "L/100km", style = MaterialTheme.typography.labelSmall, color = efficiencyColor)
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
                    .drawWithCache {
                        val w = size.width
                        val h = size.height
                        val maxSpdVal = (speedPoints.maxOrNull() ?: 100f).coerceAtLeast(20f) * 1.15f
                        val maxEffVal = (efficiencyPoints.maxOrNull() ?: 15.0).coerceAtLeast(5.0) * 1.25f

                        onDrawBehind {
                            for (i in 1..3) {
                                val y = h * (i / 4f)
                                drawLine(
                                    color = gridColor,
                                    start = Offset(0f, y),
                                    end = Offset(w, y),
                                    strokeWidth = 1f
                                )
                            }

                            val speedPath = Path()
                            speedPoints.forEachIndexed { idx, v ->
                                val x = w * (idx.toFloat() / (pointsCount - 1).coerceAtLeast(1))
                                val y = h * (1f - (v / maxSpdVal).toFloat().coerceIn(0.05f, 0.95f))
                                if (idx == 0) speedPath.moveTo(x, y) else speedPath.lineTo(x, y)
                            }
                            drawPath(
                                path = speedPath,
                                color = speedColor,
                                style = Stroke(width = 2.5f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                            )

                            val effPath = Path()
                            efficiencyPoints.forEachIndexed { idx, v ->
                                val x = w * (idx.toFloat() / (pointsCount - 1).coerceAtLeast(1))
                                val y = h * (1f - (v / maxEffVal).toFloat().coerceIn(0.05f, 0.95f))
                                if (idx == 0) effPath.moveTo(x, y) else effPath.lineTo(x, y)
                            }
                            drawPath(
                                path = effPath,
                                color = efficiencyColor,
                                style = Stroke(width = 2.5f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                            )

                            speedPoints.forEachIndexed { idx, v ->
                                val x = w * (idx.toFloat() / (pointsCount - 1).coerceAtLeast(1))
                                val y = h * (1f - (v / maxSpdVal).toFloat().coerceIn(0.05f, 0.95f))
                                drawCircle(color = speedColor, radius = 3.5f, center = Offset(x, y))
                            }
                            efficiencyPoints.forEachIndexed { idx, v ->
                                val x = w * (idx.toFloat() / (pointsCount - 1).coerceAtLeast(1))
                                val y = h * (1f - (v / maxEffVal).toFloat().coerceIn(0.05f, 0.95f))
                                drawCircle(color = efficiencyColor, radius = 3.5f, center = Offset(x, y))
                            }
                        }
                    }
            )
        }
    }
}

@Composable
fun FuelLevelHistory50KmChart(
    analytics: FuelAnalytics,
    unitSystem: UnitSystem,
    isEv: Boolean = false,
    modifier: Modifier = Modifier
) {
    val primaryColor = if (isEv) Color(0xFF06B6D4) else MaterialTheme.colorScheme.primary
    val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.22f)
    val cardBg = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.7f)

    val currentTankPct = analytics.tankPercentage.coerceIn(0f, 1f)
    val lPer100Km = if (analytics.effectiveLPer100Km > 0.0) analytics.effectiveLPer100Km else 7.0
    val capacity = if (analytics.remainingFuelLiters > 0 && currentTankPct > 0) analytics.remainingFuelLiters / currentTankPct else 50.0
    val burned50 = (lPer100Km * 50.0) / 100.0
    val startTankPct = (analytics.remainingFuelLiters + burned50).coerceAtMost(capacity) / capacity

    val checkpoints = listOf(0.0f, 10.0f, 20.0f, 30.0f, 40.0f, 50.0f)
    val fuelLevels = remember(analytics.tankPercentage, analytics.effectiveLPer100Km) {
        checkpoints.map { km ->
            val fractionOf50 = km / 50.0
            val pct = startTankPct - (startTankPct - currentTankPct) * fractionOf50
            pct.toFloat().coerceIn(0f, 1f) * 100f
        }
    }

    Surface(
        color = cardBg,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isEv) "Battery Level History (Last 50 km)" else "Fuel Consumption & Level History (Last 50 km)",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${String.format("%.1f", currentTankPct * 100f)}% remaining",
                    style = MaterialTheme.typography.labelMedium,
                    color = primaryColor
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
                    .drawWithCache {
                        val w = size.width
                        val h = size.height
                        val pointsCount = checkpoints.size

                        onDrawBehind {
                            for (step in 1..3) {
                                val y = h * (step / 4f)
                                drawLine(
                                    color = gridColor,
                                    start = Offset(0f, y),
                                    end = Offset(w, y),
                                    strokeWidth = 1f
                                )
                            }

                            val fuelPath = Path()
                            fuelLevels.forEachIndexed { idx, pct ->
                                val x = w * (idx.toFloat() / (pointsCount - 1).coerceAtLeast(1))
                                val y = h * (1f - (pct / 100f).coerceIn(0.05f, 0.95f))
                                if (idx == 0) fuelPath.moveTo(x, y) else fuelPath.lineTo(x, y)
                            }

                            val fillPath = Path().apply {
                                addPath(fuelPath)
                                lineTo(w, h)
                                lineTo(0f, h)
                                close()
                            }
                            drawPath(
                                path = fillPath,
                                brush = Brush.verticalGradient(
                                    colors = listOf(primaryColor.copy(alpha = 0.35f), primaryColor.copy(alpha = 0.02f)),
                                    startY = 0f,
                                    endY = h
                                )
                            )

                            drawPath(
                                path = fuelPath,
                                color = primaryColor,
                                style = Stroke(width = 2.5f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                            )

                            fuelLevels.forEachIndexed { idx, pct ->
                                val x = w * (idx.toFloat() / (pointsCount - 1).coerceAtLeast(1))
                                val y = h * (1f - (pct / 100f).coerceIn(0.05f, 0.95f))
                                drawCircle(color = primaryColor, radius = 4f, center = Offset(x, y))
                                drawCircle(color = Color.White, radius = 2f, center = Offset(x, y))
                            }
                        }
                    }
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                checkpoints.forEach { km ->
                    Text(
                        text = "${km.toInt()}km",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
