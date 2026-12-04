package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.FuelAnalytics
import com.example.data.model.LiveTelemetry
import com.example.data.model.PowertrainType
import com.example.data.model.UnitSystem
import com.example.ui.theme.AmberFuel
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.EmeraldEco
import com.example.ui.theme.LocalCockpitLookSpec
import java.util.Locale
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.roundToInt

data class EngineEfficiencyZoneMetrics(
    val scorePercent: Int,
    val zoneLabel: String,
    val instantaneousUsageRate: Double,
    val usageUnitLabel: String
)

private data class HeatmapCellSample(
    val col: Int,
    val row: Int,
    val rpmVal: Int,
    val usageVal: Double,
    val effPercent: Int
)

fun computeEngineEfficiencyMetrics(
    rpm: Int,
    maxRpm: Int,
    speedKmh: Float,
    baselineUsagePer100Km: Double,
    powertrain: PowertrainType,
    unitSystem: UnitSystem = UnitSystem.METRIC
): EngineEfficiencyZoneMetrics {
    val safeMaxRpm = maxRpm.coerceAtLeast(4000)
    val rpmFrac = (rpm.toDouble() / safeMaxRpm.toDouble()).coerceIn(0.0, 1.0)
    val isEv = powertrain == PowertrainType.EV

    // Instantaneous consumption scales with engine load (RPM + acceleration/high-speed aero drag)
    val baseRate = baselineUsagePer100Km.coerceIn(if (isEv) 8.0 else 3.0, if (isEv) 38.0 else 22.0)
    val loadMultiplier = when {
        speedKmh < 1.5f -> if (isEv) 0.55 else 0.72
        rpmFrac < 0.25 -> 0.85
        rpmFrac < 0.52 -> 0.94 + (speedKmh / 240.0)
        rpmFrac < 0.76 -> 1.18 + (rpmFrac - 0.52) * 1.1
        else -> 1.48 + (rpmFrac - 0.76) * 1.6
    }
    val instUsage = (baseRate * loadMultiplier).coerceIn(
        if (isEv) 6.0 else 2.0,
        if (isEv) 36.0 else 20.0
    )

    val maxUsage = if (isEv) 36.0 else 20.0
    val minUsage = if (isEv) 6.0 else 2.0
    val usageFrac = ((instUsage - minUsage) / (maxUsage - minUsage)).coerceIn(0.0, 1.0)

    val score = if (isEv) {
        val rpmOptimal = exp(-((rpmFrac - 0.36) / 0.34).pow(2.0))
        val loadPenalty = usageFrac.pow(1.25) * 0.65
        val regenBonus = if (usageFrac < 0.25) 0.14 else 0.0
        ((rpmOptimal * 0.72 + (1.0 - loadPenalty) * 0.28 + regenBonus) * 100.0)
            .roundToInt().coerceIn(8, 99)
    } else {
        val idealRpm = if (powertrain == PowertrainType.HYBRID) 0.30 else 0.36
        val rpmScore = exp(-((rpmFrac - idealRpm) / 0.28).pow(2.0))
        val fuelPenalty = usageFrac.pow(1.18)
        val redlinePenalty = if (rpmFrac > 0.78) (rpmFrac - 0.78) * 1.9 else 0.0
        ((rpmScore * 0.56 + (1.0 - fuelPenalty) * 0.44 - redlinePenalty) * 100.0)
            .roundToInt().coerceIn(5, 98)
    }

    val zoneLabel = when {
        speedKmh < 1.5f -> if (isEv) "Standby / Regen Ready" else "Idle Warmup"
        rpmFrac >= 0.78 -> "Redline Rich Burn"
        score >= 76 -> "Optimal Eco Cruise"
        score >= 55 -> "Balanced Touring"
        score >= 36 -> "Moderate Load"
        else -> "High Fuel Load"
    }

    val unitLabel = when {
        isEv && unitSystem == UnitSystem.IMPERIAL -> "kWh/100mi"
        isEv -> "kWh/100km"
        unitSystem == UnitSystem.IMPERIAL -> "gal/100mi"
        else -> "L/100km"
    }

    return EngineEfficiencyZoneMetrics(
        scorePercent = score,
        zoneLabel = zoneLabel,
        instantaneousUsageRate = instUsage,
        usageUnitLabel = unitLabel
    )
}

private fun interpolateEfficiencyColor(effPercent: Int): Color {
    val t = ((effPercent - 10.0) / 85.0).toFloat().coerceIn(0f, 1f)
    return when {
        t < 0.28f -> lerp(Color(0xFFDC2626), Color(0xFFF97316), t / 0.28f)
        t < 0.52f -> lerp(Color(0xFFF97316), Color(0xFFEAB308), (t - 0.28f) / 0.24f)
        t < 0.76f -> lerp(Color(0xFFEAB308), Color(0xFF84CC16), (t - 0.52f) / 0.24f)
        else -> lerp(Color(0xFF84CC16), Color(0xFF10B981), (t - 0.76f) / 0.24f)
    }
}

private fun computeCellEfficiencyPercent(
    rpmFrac: Double,
    usageFrac: Double,
    powertrain: PowertrainType
): Int {
    return if (powertrain == PowertrainType.EV) {
        val rpmOptimal = exp(-((rpmFrac - 0.36) / 0.34).pow(2.0))
        val loadPenalty = usageFrac.pow(1.25) * 0.65
        val regenBonus = if (usageFrac < 0.25) 0.14 else 0.0
        ((rpmOptimal * 0.72 + (1.0 - loadPenalty) * 0.28 + regenBonus) * 100.0)
            .roundToInt().coerceIn(8, 99)
    } else {
        val idealRpm = if (powertrain == PowertrainType.HYBRID) 0.30 else 0.36
        val rpmScore = exp(-((rpmFrac - idealRpm) / 0.28).pow(2.0))
        val fuelPenalty = usageFrac.pow(1.18)
        val redlinePenalty = if (rpmFrac > 0.78) (rpmFrac - 0.78) * 1.9 else 0.0
        ((rpmScore * 0.56 + (1.0 - fuelPenalty) * 0.44 - redlinePenalty) * 100.0)
            .roundToInt().coerceIn(5, 98)
    }
}

@Composable
fun EngineEfficiencyHeatmapCard(
    telemetry: LiveTelemetry,
    analytics: FuelAnalytics,
    powertrain: PowertrainType,
    unitSystem: UnitSystem,
    darkTheme: Boolean,
    chartHeight: Dp = 210.dp,
    modifier: Modifier = Modifier
) {
    val lookSpec = LocalCockpitLookSpec.current

    val displayRpm = if (powertrain == PowertrainType.EV) {
        (telemetry.speedKmh * 58f).roundToInt().coerceIn(0, 10000)
    } else {
        telemetry.rpm
    }
    val displayMaxRpm = if (powertrain == PowertrainType.EV) 10000 else telemetry.maxRpm
    val baseConsumption = if (powertrain == PowertrainType.EV) {
        analytics.effectiveKwhPer100Km
    } else {
        analytics.effectiveLPer100Km
    }

    val metrics = remember(displayRpm, displayMaxRpm, telemetry.speedKmh, baseConsumption, powertrain, unitSystem) {
        computeEngineEfficiencyMetrics(
            rpm = displayRpm,
            maxRpm = displayMaxRpm,
            speedKmh = telemetry.speedKmh,
            baselineUsagePer100Km = baseConsumption,
            powertrain = powertrain,
            unitSystem = unitSystem
        )
    }

    val zoneColor = when {
        metrics.scorePercent >= 74 -> EmeraldEco
        metrics.scorePercent >= 48 -> AmberFuel
        else -> CrimsonAlert
    }

    val isEv = powertrain == PowertrainType.EV
    val minRpm = if (isEv) 0.0 else 700.0
    val safeMaxRpm = displayMaxRpm.coerceAtLeast(4000).toDouble()
    val minUsage = if (isEv) 6.0 else 2.0
    val maxUsage = if (isEv) 36.0 else 20.0

    val cols = 10
    val rows = 8
    val cells = remember(safeMaxRpm, powertrain) {
        buildList(cols * rows) {
            for (r in 0 until rows) {
                val usageFrac = r.toDouble() / (rows - 1)
                val usageVal = minUsage + usageFrac * (maxUsage - minUsage)
                for (c in 0 until cols) {
                    val rpmFrac = c.toDouble() / (cols - 1)
                    val rpmVal = (minRpm + rpmFrac * (safeMaxRpm - minRpm)).roundToInt()
                    add(
                        HeatmapCellSample(
                            col = c,
                            row = r,
                            rpmVal = rpmVal,
                            usageVal = usageVal,
                            effPercent = computeCellEfficiencyPercent(rpmFrac, usageFrac, powertrain)
                        )
                    )
                }
            }
        }
    }

    var inspectedCell by remember(powertrain) { mutableStateOf<HeatmapCellSample?>(null) }

    val xNormTarget = ((displayRpm - minRpm) / (safeMaxRpm - minRpm)).toFloat().coerceIn(0f, 1f)
    val yNormTarget = ((metrics.instantaneousUsageRate - minUsage) / (maxUsage - minUsage)).toFloat().coerceIn(0f, 1f)

    val xNormAnim = remember { Animatable(xNormTarget) }
    val yNormAnim = remember { Animatable(yNormTarget) }
    LaunchedEffect(xNormTarget) {
        xNormAnim.animateTo(
            targetValue = xNormTarget,
            animationSpec = tween(durationMillis = 150, easing = FastOutSlowInEasing)
        )
    }
    LaunchedEffect(yNormTarget) {
        yNormAnim.animateTo(
            targetValue = yNormTarget,
            animationSpec = tween(durationMillis = 150, easing = FastOutSlowInEasing)
        )
    }

    val textMeasurer = rememberTextMeasurer()
    val axisTextColor = MaterialTheme.colorScheme.onSurfaceVariant
    val primaryTextColor = MaterialTheme.colorScheme.onSurface
    val cellBorderColor = if (darkTheme) Color(0xB80F172A) else Color(0xD9FFFFFF)

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        shape = RoundedCornerShape(lookSpec.cardCornerRadius),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = lookSpec.cardBorderAlpha)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("telemetry_d3_heatmap_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoGraph,
                        contentDescription = "Engine Efficiency Heatmap",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Column {
                        Text(
                            text = "Engine Efficiency Heatmap",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "$displayRpm RPM • ${String.format(Locale.US, "%.1f", metrics.instantaneousUsageRate)} ${metrics.usageUnitLabel}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Surface(
                    color = zoneColor.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, zoneColor.copy(alpha = 0.55f))
                ) {
                    Text(
                        text = "${metrics.zoneLabel} · ${metrics.scorePercent}%",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = zoneColor,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(chartHeight)
                    .testTag("telemetry_d3_heatmap_canvas")
            ) {
                Spacer(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(cols, rows, safeMaxRpm, powertrain) {
                            detectTapGestures { offset ->
                                val leftMargin = 42.dp.toPx()
                                val rightMargin = 8.dp.toPx()
                                val topMargin = 8.dp.toPx()
                                val bottomMargin = 34.dp.toPx()
                                val plotW = (size.width - leftMargin - rightMargin).coerceAtLeast(1f)
                                val plotH = (size.height - topMargin - bottomMargin).coerceAtLeast(1f)
                                val relX = ((offset.x - leftMargin) / plotW).coerceIn(0f, 0.999f)
                                val relY = ((offset.y - topMargin) / plotH).coerceIn(0f, 0.999f)
                                val col = (relX * cols).toInt().coerceIn(0, cols - 1)
                                val row = (rows - 1 - (relY * rows).toInt()).coerceIn(0, rows - 1)
                                inspectedCell = cells.firstOrNull { it.col == col && it.row == row }
                            }
                        }
                        .drawWithCache {
                            val leftMargin = 42.dp.toPx()
                            val rightMargin = 8.dp.toPx()
                            val topMargin = 8.dp.toPx()
                            val bottomMargin = 34.dp.toPx()

                            val plotW = (size.width - leftMargin - rightMargin).coerceAtLeast(60f)
                            val plotH = (size.height - topMargin - bottomMargin).coerceAtLeast(40f)
                            val gap = 2.5.dp.toPx()
                            val cellW = (plotW - gap * (cols - 1)) / cols
                            val cellH = (plotH - gap * (rows - 1)) / rows
                            val radius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
                            val cellAlpha = if (darkTheme) 0.88f else 0.92f
                            val normalStroke = Stroke(width = 0.8.dp.toPx())
                            val selectedStroke = Stroke(width = 2.dp.toPx())

                            val precomputedCells = cells.map { cell ->
                                Triple(
                                    cell,
                                    Offset(
                                        leftMargin + cell.col * (cellW + gap),
                                        topMargin + (rows - 1 - cell.row) * (cellH + gap)
                                    ),
                                    interpolateEfficiencyColor(cell.effPercent).copy(alpha = cellAlpha)
                                )
                            }
                            val cellSize = Size(cellW, cellH)

                            val zoneStyle = TextStyle(fontSize = 8.sp, fontWeight = FontWeight.Bold)
                            val ecoLayout = textMeasurer.measure("ECO ISLAND", style = zoneStyle)
                            val ecoPos = Offset(
                                (leftMargin + 3 * (cellW + gap) + (cellW - ecoLayout.size.width) * 0.5f).coerceAtLeast(leftMargin),
                                topMargin + (rows - 2) * (cellH + gap) + (cellH - ecoLayout.size.height) * 0.5f
                            )
                            val burnLayout = textMeasurer.measure("HIGH BURN", style = zoneStyle)
                            val burnPos = Offset(
                                (leftMargin + (cols - 2) * (cellW + gap) + (cellW - burnLayout.size.width) * 0.5f)
                                    .coerceAtMost(leftMargin + plotW - burnLayout.size.width),
                                topMargin + (cellH - burnLayout.size.height) * 0.5f
                            )

                            val tickStyle = TextStyle(fontSize = 9.sp, fontWeight = FontWeight.SemiBold)
                            val yTicks = (0..3).map { i ->
                                val frac = i.toFloat() / 3f
                                val valNum = (minUsage + frac * (maxUsage - minUsage)).roundToInt()
                                val tickY = topMargin + (1f - frac) * plotH
                                val label = textMeasurer.measure(valNum.toString(), style = tickStyle)
                                label to Offset(
                                    (leftMargin - label.size.width - 6.dp.toPx()).coerceAtLeast(0f),
                                    (tickY - label.size.height * 0.5f).coerceIn(0f, size.height - label.size.height)
                                )
                            }

                            val yUnitLayout = textMeasurer.measure(if (isEv) "kWh" else "L/100", style = tickStyle)
                            val yUnitPos = Offset(0f, topMargin + plotH * 0.45f)

                            val xTicks = (0..4).map { i ->
                                val frac = i.toFloat() / 4f
                                val rpmTick = (minRpm + frac * (safeMaxRpm - minRpm)) / 1000.0
                                val measured = textMeasurer.measure(String.format(Locale.US, "%.1fk", rpmTick), style = tickStyle)
                                val tx = (leftMargin + frac * plotW - measured.size.width * 0.5f)
                                    .coerceIn(leftMargin, leftMargin + plotW - measured.size.width)
                                measured to Offset(tx, topMargin + plotH + 4.dp.toPx())
                            }

                            val rpmCaption = textMeasurer.measure("RPM", style = tickStyle)
                            val rpmCaptionPos = Offset(leftMargin, size.height - rpmCaption.size.height)

                            val legendW = (plotW * 0.36f).coerceIn(72f, 150f)
                            val legendH = 6.dp.toPx()
                            val ecoTxt = textMeasurer.measure("Eco", style = tickStyle)
                            val lowTxt = textMeasurer.measure("Low", style = tickStyle)
                            val legendRight = leftMargin + plotW - ecoTxt.size.width - 4.dp.toPx()
                            val legendLeft = (legendRight - legendW).coerceAtLeast(leftMargin + rpmCaption.size.width + 26.dp.toPx())
                            val legendY = size.height - legendH - 3.dp.toPx()
                            val legendBrush = Brush.horizontalGradient(
                                colors = listOf(
                                    Color(0xFFDC2626),
                                    Color(0xFFF97316),
                                    Color(0xFFEAB308),
                                    Color(0xFF84CC16),
                                    Color(0xFF10B981)
                                ),
                                startX = legendLeft,
                                endX = legendRight
                            )
                            val legendBarSize = Size((legendRight - legendLeft).coerceAtLeast(24f), legendH)
                            val legendCorner = CornerRadius(3.dp.toPx(), 3.dp.toPx())
                            val lowTxtPos = Offset(legendLeft - lowTxt.size.width - 4.dp.toPx(), size.height - lowTxt.size.height)
                            val ecoTxtPos = Offset(legendRight + 4.dp.toPx(), size.height - ecoTxt.size.height)

                            val dash = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)
                            val crosshairStroke = 1.3.dp.toPx()
                            val outerRingStroke = Stroke(width = 1.6.dp.toPx())
                            val outerRingR = 10.dp.toPx()
                            val innerDotR = 4.5.dp.toPx()

                            onDrawBehind {
                                for ((cell, topLeft, fillColor) in precomputedCells) {
                                    val isSelected = inspectedCell?.col == cell.col && inspectedCell?.row == cell.row
                                    drawRoundRect(
                                        color = fillColor,
                                        topLeft = topLeft,
                                        size = cellSize,
                                        cornerRadius = radius
                                    )
                                    drawRoundRect(
                                        color = if (isSelected) Color.White else cellBorderColor,
                                        topLeft = topLeft,
                                        size = cellSize,
                                        cornerRadius = radius,
                                        style = if (isSelected) selectedStroke else normalStroke
                                    )
                                }

                                drawText(ecoLayout, color = Color(0xFF052E16), topLeft = ecoPos)
                                drawText(burnLayout, color = Color.White, topLeft = burnPos)

                                yTicks.forEach { (layout, pos) ->
                                    drawText(layout, color = axisTextColor, topLeft = pos)
                                }
                                drawText(yUnitLayout, color = primaryTextColor, topLeft = yUnitPos)

                                xTicks.forEach { (layout, pos) ->
                                    drawText(layout, color = axisTextColor, topLeft = pos)
                                }
                                drawText(rpmCaption, color = primaryTextColor, topLeft = rpmCaptionPos)
                                drawText(lowTxt, color = axisTextColor, topLeft = lowTxtPos)
                                drawRoundRect(
                                    brush = legendBrush,
                                    topLeft = Offset(legendLeft, legendY),
                                    size = legendBarSize,
                                    cornerRadius = legendCorner
                                )
                                drawText(ecoTxt, color = axisTextColor, topLeft = ecoTxtPos)

                                val cx = leftMargin + xNormAnim.value * plotW
                                val cy = topMargin + (1f - yNormAnim.value) * plotH
                                drawLine(
                                    color = Color.White.copy(alpha = 0.85f),
                                    start = Offset(cx, topMargin),
                                    end = Offset(cx, topMargin + plotH),
                                    strokeWidth = crosshairStroke,
                                    pathEffect = dash
                                )
                                drawLine(
                                    color = Color.White.copy(alpha = 0.85f),
                                    start = Offset(leftMargin, cy),
                                    end = Offset(leftMargin + plotW, cy),
                                    strokeWidth = crosshairStroke,
                                    pathEffect = dash
                                )
                                drawCircle(
                                    color = Color.White.copy(alpha = 0.28f),
                                    radius = outerRingR,
                                    center = Offset(cx, cy)
                                )
                                drawCircle(
                                    color = Color.White,
                                    radius = outerRingR,
                                    center = Offset(cx, cy),
                                    style = outerRingStroke
                                )
                                drawCircle(
                                    color = Color(0xFF0F172A),
                                    radius = innerDotR,
                                    center = Offset(cx, cy)
                                )
                            }
                        }
                )
            }

            val cellNote = inspectedCell?.let { cell ->
                "Inspected Zone: ${cell.rpmVal} RPM · ${String.format(Locale.US, "%.1f", cell.usageVal)} ${metrics.usageUnitLabel} -> ${cell.effPercent}% Efficiency"
            } ?: "Tap any cell to inspect efficiency at a specific RPM & load"

            Text(
                text = cellNote,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
