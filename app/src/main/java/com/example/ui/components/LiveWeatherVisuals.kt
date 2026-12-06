package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class LiveWeatherVisualKind {
    CLEAR_DAY,
    CLEAR_NIGHT,
    PARTLY_CLOUDY,
    OVERCAST,
    FOG,
    RAIN,
    SNOW,
    THUNDERSTORM
}

fun resolveWeatherVisualKind(weatherCode: Int, isNight: Boolean): LiveWeatherVisualKind = when {
    weatherCode >= 95 -> LiveWeatherVisualKind.THUNDERSTORM
    weatherCode in 71..77 || weatherCode in 85..86 -> LiveWeatherVisualKind.SNOW
    weatherCode in 51..67 || weatherCode in 80..82 -> LiveWeatherVisualKind.RAIN
    weatherCode == 45 || weatherCode == 48 -> LiveWeatherVisualKind.FOG
    weatherCode == 3 -> LiveWeatherVisualKind.OVERCAST
    weatherCode in 1..2 -> LiveWeatherVisualKind.PARTLY_CLOUDY
    isNight -> LiveWeatherVisualKind.CLEAR_NIGHT
    else -> LiveWeatherVisualKind.CLEAR_DAY
}

private data class StarSeed(
    val xFrac: Float,
    val yFrac: Float,
    val radiusMul: Float,
    val phaseOffset: Float
)

private data class PrecipitationSeed(
    val xFrac: Float,
    val phaseOffset: Float,
    val speedMul: Float,
    val lengthMul: Float,
    val alphaMul: Float
)

private data class CloudSeed(
    val baseXFrac: Float,
    val yFrac: Float,
    val widthFrac: Float,
    val heightFrac: Float,
    val driftSpeed: Float,
    val alpha: Float
)

private val StarSeeds = List(16) { idx ->
    StarSeed(
        xFrac = 0.28f + ((idx * 37) % 69) / 100f,
        yFrac = 0.12f + ((idx * 53) % 72) / 100f,
        radiusMul = 0.7f + (idx % 3) * 0.35f,
        phaseOffset = (idx * 0.19f) % 1f
    )
}

private val RainSeeds = List(18) { idx ->
    PrecipitationSeed(
        xFrac = 0.24f + ((idx * 43) % 74) / 100f,
        phaseOffset = (idx * 0.13f) % 1f,
        speedMul = 9f + (idx % 4) * 2f,
        lengthMul = 0.8f + (idx % 3) * 0.25f,
        alphaMul = 0.55f + (idx % 4) * 0.11f
    )
}

private val SnowSeeds = List(16) { idx ->
    PrecipitationSeed(
        xFrac = 0.26f + ((idx * 47) % 70) / 100f,
        phaseOffset = (idx * 0.17f) % 1f,
        speedMul = 2f + (idx % 3),
        lengthMul = 0.75f + (idx % 3) * 0.35f,
        alphaMul = 0.58f + (idx % 3) * 0.14f
    )
}

private val CloudSeeds = listOf(
    CloudSeed(baseXFrac = 0.58f, yFrac = 0.28f, widthFrac = 0.34f, heightFrac = 0.26f, driftSpeed = 1f, alpha = 0.34f),
    CloudSeed(baseXFrac = 0.82f, yFrac = 0.42f, widthFrac = 0.28f, heightFrac = 0.22f, driftSpeed = 2f, alpha = 0.26f),
    CloudSeed(baseXFrac = 0.40f, yFrac = 0.20f, widthFrac = 0.26f, heightFrac = 0.19f, driftSpeed = 1f, alpha = 0.22f)
)

/**
 * Draw-phase live weather ambient animation optimized with zero per-frame allocations.
 * Driven by a single normalized InfiniteTransition cycle read strictly inside onDrawBehind.
 */
@Composable
fun LiveWeatherBackdrop(
    weatherCode: Int,
    isNight: Boolean,
    windSpeedKmh: Int = 0,
    cloudCoverPercent: Int? = null,
    modifier: Modifier = Modifier
) {
    val kind = resolveWeatherVisualKind(weatherCode = weatherCode, isNight = isNight)
    val transition = rememberInfiniteTransition(label = "liveWeatherBackdrop")
    val cyclePhase = transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "weatherCyclePhase"
    )

    Box(
        modifier = modifier.drawWithCache {
            val w = size.width
            val h = size.height
            val twoPi = (2.0 * PI).toFloat()
            val windTiltPx = ((windSpeedKmh.coerceIn(0, 80) / 80f) * 14f + 4f) * density

            val skyColors = when (kind) {
                LiveWeatherVisualKind.CLEAR_DAY -> if (isNight) {
                    listOf(Color(0xFF0F2647).copy(alpha = 0.22f), Color(0xFF1E3A5F).copy(alpha = 0.16f))
                } else {
                    listOf(Color(0xFF0EA5E9).copy(alpha = 0.16f), Color(0xFFF59E0B).copy(alpha = 0.14f))
                }
                LiveWeatherVisualKind.CLEAR_NIGHT -> listOf(
                    Color(0xFF0B1528).copy(alpha = 0.26f),
                    Color(0xFF1E293B).copy(alpha = 0.20f)
                )
                LiveWeatherVisualKind.PARTLY_CLOUDY -> if (isNight) {
                    listOf(Color(0xFF13233A).copy(alpha = 0.24f), Color(0xFF334155).copy(alpha = 0.16f))
                } else {
                    listOf(Color(0xFF38BDF8).copy(alpha = 0.14f), Color(0xFF94A3B8).copy(alpha = 0.12f))
                }
                LiveWeatherVisualKind.OVERCAST -> listOf(
                    Color(0xFF475569).copy(alpha = 0.16f),
                    Color(0xFF334155).copy(alpha = 0.14f)
                )
                LiveWeatherVisualKind.FOG -> listOf(
                    Color(0xFF64748B).copy(alpha = 0.16f),
                    Color(0xFF94A3B8).copy(alpha = 0.12f)
                )
                LiveWeatherVisualKind.RAIN -> listOf(
                    Color(0xFF0F2942).copy(alpha = 0.22f),
                    Color(0xFF0284C7).copy(alpha = 0.16f)
                )
                LiveWeatherVisualKind.SNOW -> listOf(
                    Color(0xFF1E3A5F).copy(alpha = 0.18f),
                    Color(0xFFBAE6FD).copy(alpha = 0.14f)
                )
                LiveWeatherVisualKind.THUNDERSTORM -> listOf(
                    Color(0xFF111827).copy(alpha = 0.26f),
                    Color(0xFF4338CA).copy(alpha = 0.18f)
                )
            }
            val skyBrush = Brush.horizontalGradient(
                colors = listOf(Color.Transparent, skyColors[0], skyColors[1])
            )

            val sunCenter = Offset(w * 0.84f, h * 0.28f)
            val sunRadius = (h * 0.18f).coerceIn(10.dp.toPx(), 22.dp.toPx())
            val sunGlowBrush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFFFDE047).copy(alpha = 0.58f),
                    Color(0xFFF59E0B).copy(alpha = 0.24f),
                    Color.Transparent
                ),
                center = sunCenter,
                radius = sunRadius * 2.9f
            )

            val moonGlowBrush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFFE0F2FE).copy(alpha = 0.40f),
                    Color(0xFF60A5FA).copy(alpha = 0.14f),
                    Color.Transparent
                ),
                center = sunCenter,
                radius = sunRadius * 2.5f
            )

            val fogBrush = Brush.horizontalGradient(
                colors = listOf(
                    Color.Transparent,
                    Color(0xFFE2E8F0).copy(alpha = 0.26f),
                    Color(0xFFCBD5E1).copy(alpha = 0.14f)
                )
            )

            val stormFlashBrush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFFE0E7FF).copy(alpha = 0.55f),
                    Color(0xFF818CF8).copy(alpha = 0.18f),
                    Color.Transparent
                ),
                center = Offset(w * 0.78f, h * 0.34f),
                radius = (w * 0.45f).coerceAtLeast(32f)
            )

            val lightningPath = Path().apply {
                val lx = w * 0.79f
                val topY = h * 0.18f
                val midY = h * 0.46f
                val botY = h * 0.80f
                moveTo(lx + 4.dp.toPx(), topY)
                lineTo(lx - 6.dp.toPx(), midY)
                lineTo(lx + 2.dp.toPx(), midY + 2.dp.toPx())
                lineTo(lx - 7.dp.toPx(), botY)
            }

            val cloudColor = when (kind) {
                LiveWeatherVisualKind.THUNDERSTORM -> Color(0xFF475569)
                LiveWeatherVisualKind.RAIN -> Color(0xFF64748B)
                else -> if (isNight) Color(0xFF94A3B8) else Color(0xFFF1F5F9)
            }
            val rainColor = Color(0xFF38BDF8)
            val snowColor = Color(0xFFE0F2FE)
            val starColor = Color(0xFFF8FAFC)
            val rayColor = Color(0xFFFDE047)
            val flashColor = Color(0xFFE0E7FF)
            val cloudDensityBoost = ((cloudCoverPercent ?: 50).coerceIn(20, 100) / 100f)

            onDrawBehind {
                if (w <= 2f || h <= 2f) return@onDrawBehind
                val p = cyclePhase.value
                drawRect(brush = skyBrush)

                when (kind) {
                    LiveWeatherVisualKind.CLEAR_DAY -> {
                        val pulse = 0.88f + 0.12f * sin(p * twoPi * 3f)
                        drawCircle(
                            brush = sunGlowBrush,
                            radius = sunRadius * 2.9f * pulse,
                            center = sunCenter
                        )
                        val rayCount = 8
                        val baseAngle = p * twoPi
                        val innerR = sunRadius * 1.18f
                        val outerR = sunRadius * 1.78f
                        for (i in 0 until rayCount) {
                            val angle = baseAngle + i * (twoPi / rayCount)
                            val cosA = cos(angle)
                            val sinA = sin(angle)
                            drawLine(
                                color = rayColor.copy(alpha = 0.58f),
                                start = Offset(sunCenter.x + cosA * innerR, sunCenter.y + sinA * innerR),
                                end = Offset(sunCenter.x + cosA * outerR, sunCenter.y + sinA * outerR),
                                strokeWidth = 1.8.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                        }
                        drawCircle(
                            color = Color(0xFFFACC15).copy(alpha = 0.92f),
                            radius = sunRadius * 0.72f,
                            center = sunCenter
                        )
                    }

                    LiveWeatherVisualKind.CLEAR_NIGHT -> {
                        drawCircle(
                            brush = moonGlowBrush,
                            radius = sunRadius * 2.3f,
                            center = sunCenter
                        )
                        drawTwinklingStars(p = p, twoPi = twoPi, starColor = starColor)
                        drawCrescentMoon(center = sunCenter, radius = sunRadius * 0.68f)
                    }

                    LiveWeatherVisualKind.PARTLY_CLOUDY -> {
                        if (isNight) {
                            drawTwinklingStars(p = p, twoPi = twoPi, starColor = starColor, count = 8)
                            drawCrescentMoon(center = sunCenter, radius = sunRadius * 0.58f)
                        } else {
                            drawCircle(
                                brush = sunGlowBrush,
                                radius = sunRadius * 2.4f,
                                center = sunCenter
                            )
                            drawCircle(
                                color = Color(0xFFFACC15).copy(alpha = 0.88f),
                                radius = sunRadius * 0.62f,
                                center = sunCenter
                            )
                        }
                        drawDriftingClouds(
                            p = p,
                            twoPi = twoPi,
                            cloudColor = cloudColor,
                            cloudDensity = cloudDensityBoost,
                            count = 2
                        )
                    }

                    LiveWeatherVisualKind.OVERCAST -> {
                        drawDriftingClouds(
                            p = p,
                            twoPi = twoPi,
                            cloudColor = cloudColor,
                            cloudDensity = cloudDensityBoost.coerceAtLeast(0.75f),
                            count = CloudSeeds.size
                        )
                    }

                    LiveWeatherVisualKind.FOG -> {
                        val bandCount = 4
                        for (i in 0 until bandCount) {
                            val driftX = sin((p * 2f + i * 0.25f) * twoPi) * (w * 0.06f)
                            val bandY = h * (0.18f + i * 0.20f)
                            val bandH = (h * 0.11f).coerceAtLeast(6.dp.toPx())
                            drawRoundRect(
                                brush = fogBrush,
                                topLeft = Offset(w * 0.22f + driftX, bandY),
                                size = Size(w * 0.74f, bandH),
                                cornerRadius = CornerRadius(bandH * 0.5f, bandH * 0.5f),
                                alpha = 0.52f + 0.28f * sin((p * 3f + i * 0.3f) * twoPi)
                            )
                        }
                    }

                    LiveWeatherVisualKind.RAIN -> {
                        drawDriftingClouds(
                            p = p,
                            twoPi = twoPi,
                            cloudColor = cloudColor,
                            cloudDensity = 0.85f,
                            count = 2,
                            yScale = 0.62f
                        )
                        drawRainStreaks(
                            p = p,
                            windTiltPx = windTiltPx,
                            rainColor = rainColor
                        )
                    }

                    LiveWeatherVisualKind.SNOW -> {
                        drawDriftingClouds(
                            p = p,
                            twoPi = twoPi,
                            cloudColor = cloudColor.copy(alpha = 0.75f),
                            cloudDensity = 0.70f,
                            count = 2,
                            yScale = 0.60f
                        )
                        drawSnowFlakes(
                            p = p,
                            twoPi = twoPi,
                            snowColor = snowColor
                        )
                    }

                    LiveWeatherVisualKind.THUNDERSTORM -> {
                        val flashCycle = (p * 3f) % 1f
                        val flashIntensity = when {
                            flashCycle in 0.06f..0.12f -> 1f - ((flashCycle - 0.06f) / 0.06f)
                            flashCycle in 0.54f..0.60f -> 0.85f * (1f - ((flashCycle - 0.54f) / 0.06f))
                            else -> 0f
                        }
                        if (flashIntensity > 0.02f) {
                            drawRect(brush = stormFlashBrush, alpha = flashIntensity * 0.85f)
                        }
                        drawDriftingClouds(
                            p = p,
                            twoPi = twoPi,
                            cloudColor = cloudColor,
                            cloudDensity = 0.95f,
                            count = CloudSeeds.size,
                            yScale = 0.62f
                        )
                        drawRainStreaks(
                            p = p,
                            windTiltPx = windTiltPx * 1.25f,
                            rainColor = rainColor
                        )
                        if (flashIntensity > 0.12f) {
                            drawPath(
                                path = lightningPath,
                                color = flashColor.copy(alpha = flashIntensity),
                                style = Stroke(
                                    width = 2.4.dp.toPx(),
                                    cap = StrokeCap.Round,
                                    join = StrokeJoin.Round
                                )
                            )
                        }
                    }
                }
            }
        }
    ) {}
}

private fun DrawScope.drawTwinklingStars(
    p: Float,
    twoPi: Float,
    starColor: Color,
    count: Int = StarSeeds.size
) {
    val limit = count.coerceAtMost(StarSeeds.size)
    val baseR = 1.25.dp.toPx()
    for (i in 0 until limit) {
        val seed = StarSeeds[i]
        val twinkle = 0.32f + 0.68f * (0.5f + 0.5f * sin((p * 5f + seed.phaseOffset) * twoPi))
        drawCircle(
            color = starColor.copy(alpha = twinkle),
            radius = baseR * seed.radiusMul,
            center = Offset(size.width * seed.xFrac, size.height * seed.yFrac)
        )
    }
}

private fun DrawScope.drawCrescentMoon(center: Offset, radius: Float) {
    drawCircle(
        color = Color(0xFFE0F2FE).copy(alpha = 0.92f),
        radius = radius,
        center = center
    )
    drawCircle(
        color = Color(0xFF0F172A).copy(alpha = 0.85f),
        radius = radius * 0.82f,
        center = Offset(center.x + radius * 0.42f, center.y - radius * 0.24f)
    )
}

private fun DrawScope.drawDriftingClouds(
    p: Float,
    twoPi: Float,
    cloudColor: Color,
    cloudDensity: Float,
    count: Int,
    yScale: Float = 1f
) {
    val w = size.width
    val h = size.height
    val limit = count.coerceAtMost(CloudSeeds.size)
    for (i in 0 until limit) {
        val cloud = CloudSeeds[i]
        val wrapSpan = 1.0f + cloud.widthFrac
        val shifted = ((cloud.baseXFrac + p * cloud.driftSpeed * 0.28f) % wrapSpan)
        val cx = w * shifted
        val cy = h * cloud.yFrac * yScale + sin((p * 2f + i * 0.35f) * twoPi) * 2.dp.toPx()
        val cw = (w * cloud.widthFrac).coerceAtLeast(28.dp.toPx())
        val ch = (h * cloud.heightFrac).coerceAtLeast(12.dp.toPx())
        val alpha = (cloud.alpha * cloudDensity).coerceIn(0.14f, 0.58f)

        drawRoundRect(
            color = cloudColor.copy(alpha = alpha),
            topLeft = Offset(cx - cw * 0.5f, cy),
            size = Size(cw, ch * 0.62f),
            cornerRadius = CornerRadius(ch * 0.31f, ch * 0.31f)
        )
        drawCircle(
            color = cloudColor.copy(alpha = alpha * 1.1f),
            radius = ch * 0.44f,
            center = Offset(cx - cw * 0.16f, cy + ch * 0.06f)
        )
        drawCircle(
            color = cloudColor.copy(alpha = alpha * 1.15f),
            radius = ch * 0.52f,
            center = Offset(cx + cw * 0.10f, cy - ch * 0.02f)
        )
    }
}

private fun DrawScope.drawRainStreaks(
    p: Float,
    windTiltPx: Float,
    rainColor: Color
) {
    val w = size.width
    val h = size.height
    val baseLen = (h * 0.15f).coerceIn(7.dp.toPx(), 15.dp.toPx())
    val strokeW = 1.35.dp.toPx()
    for (i in RainSeeds.indices) {
        val drop = RainSeeds[i]
        val progress = (p * drop.speedMul + drop.phaseOffset) % 1f
        val startY = -baseLen + progress * (h + baseLen * 1.6f)
        val startX = w * drop.xFrac - progress * windTiltPx * 0.35f
        val len = baseLen * drop.lengthMul
        val tiltX = len * (windTiltPx / (h * 0.45f).coerceAtLeast(24f)).coerceIn(0.10f, 0.36f)
        drawLine(
            color = rainColor.copy(alpha = drop.alphaMul),
            start = Offset(startX, startY),
            end = Offset(startX - tiltX, startY + len),
            strokeWidth = strokeW,
            cap = StrokeCap.Round
        )
    }
}

private fun DrawScope.drawSnowFlakes(
    p: Float,
    twoPi: Float,
    snowColor: Color
) {
    val w = size.width
    val h = size.height
    val baseR = 1.7.dp.toPx()
    for (i in SnowSeeds.indices) {
        val flake = SnowSeeds[i]
        val progress = (p * flake.speedMul + flake.phaseOffset) % 1f
        val cy = progress * h
        val sway = sin((p * 4f + flake.phaseOffset) * twoPi) * 5.dp.toPx()
        val cx = w * flake.xFrac + sway
        drawCircle(
            color = snowColor.copy(alpha = flake.alphaMul),
            radius = baseR * flake.lengthMul,
            center = Offset(cx, cy)
        )
    }
}
