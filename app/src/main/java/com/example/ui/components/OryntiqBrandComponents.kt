package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.DashboardCustomize
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Radio
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SignalCellularAlt
import androidx.compose.material.icons.outlined.SkipNext
import androidx.compose.material.icons.outlined.SkipPrevious
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.material.icons.outlined.WifiOff
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DashboardCustomize
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Radio
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SignalCellularAlt
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material.icons.sharp.DarkMode
import androidx.compose.material.icons.sharp.DashboardCustomize
import androidx.compose.material.icons.sharp.GraphicEq
import androidx.compose.material.icons.sharp.LightMode
import androidx.compose.material.icons.sharp.Mic
import androidx.compose.material.icons.sharp.MusicNote
import androidx.compose.material.icons.sharp.Pause
import androidx.compose.material.icons.sharp.PlayArrow
import androidx.compose.material.icons.sharp.Radio
import androidx.compose.material.icons.sharp.Search
import androidx.compose.material.icons.sharp.Settings
import androidx.compose.material.icons.sharp.SignalCellularAlt
import androidx.compose.material.icons.sharp.SkipNext
import androidx.compose.material.icons.sharp.SkipPrevious
import androidx.compose.material.icons.sharp.Speed
import androidx.compose.material.icons.sharp.Wifi
import androidx.compose.material.icons.sharp.WifiOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.PowertrainType
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChampagneGoldLight
import com.example.ui.theme.ChampagneGoldMuted
import com.example.ui.theme.CockpitIconStyle
import com.example.ui.theme.GraphitePanel
import com.example.ui.theme.LocalCockpitLookSpec
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PlatinumSilver
import com.example.ui.theme.PlatinumWhite

enum class OryntiqNavIconType {
    HOME,
    NAVIGATION,
    CLIMATE,
    FUEL,
    EV_CHARGE,
    HYBRID_ENERGY,
    TRIPS,
    MEDIA,
    APPS,
    SETTINGS,
    PHONE
}

fun resolveOryntiqEnergyIconType(powertrain: PowertrainType): OryntiqNavIconType = when (powertrain) {
    PowertrainType.EV -> OryntiqNavIconType.EV_CHARGE
    PowertrainType.HYBRID -> OryntiqNavIconType.HYBRID_ENERGY
    PowertrainType.FUEL -> OryntiqNavIconType.FUEL
}

/**
 * Vector recreation of the official ORYNTIQ ONE Hexagonal + "1" emblem & optional circular submark disc.
 * Scales sharply across every DPI while adapting bezel craftsmanship to the active ORYNTIQ theme.
 */
@Composable
fun OryntiqHexOneLogo(
    modifier: Modifier = Modifier,
    size: Dp = 32.dp,
    showCircularSubmark: Boolean = true,
    darkTheme: Boolean = true
) {
    val lookSpec = LocalCockpitLookSpec.current
    val goldAccent = MaterialTheme.colorScheme.primary
    val platinumColor = if (darkTheme) PlatinumWhite else ObsidianBlack
    val silverMid = if (darkTheme) PlatinumSilver else Color(0xFF475569)

    Canvas(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = "ORYNTIQ ONE brand emblem" }
    ) {
        val w = this.size.width
        val h = this.size.height
        val cx = w * 0.5f
        val cy = h * 0.5f
        val r = minOf(w, h) * 0.48f

        if (showCircularSubmark) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        if (darkTheme) GraphitePanel else Color(0xFFE7E7E2),
                        if (darkTheme) ObsidianBlack else Color(0xFFD6D6CF)
                    ),
                    center = Offset(cx, cy),
                    radius = r
                ),
                radius = r,
                center = Offset(cx, cy)
            )
            when (lookSpec.iconStyle) {
                CockpitIconStyle.CLASSIC_MINIMAL -> {
                    drawCircle(
                        color = goldAccent.copy(alpha = 0.72f),
                        radius = r * 0.96f,
                        center = Offset(cx, cy),
                        style = Stroke(width = (w * 0.026f).coerceAtLeast(0.9f))
                    )
                    drawCircle(
                        color = goldAccent.copy(alpha = 0.24f),
                        radius = r * 0.84f,
                        center = Offset(cx, cy),
                        style = Stroke(width = (w * 0.016f).coerceAtLeast(0.7f))
                    )
                }
                CockpitIconStyle.SPORT_ANGULAR -> {
                    drawCircle(
                        brush = Brush.linearGradient(
                            colors = listOf(lookSpec.sportAccentColor, ChampagneGoldLight, ChampagneGoldMuted),
                            start = Offset(0f, 0f),
                            end = Offset(w, h)
                        ),
                        radius = r * 0.95f,
                        center = Offset(cx, cy),
                        style = Stroke(width = (w * 0.052f).coerceAtLeast(1.5f))
                    )
                }
                CockpitIconStyle.SKYLINE_GLASS -> {
                    drawCircle(
                        brush = Brush.linearGradient(
                            colors = listOf(ChampagneGoldLight, ChampagneGold, ChampagneGoldMuted),
                            start = Offset(0f, 0f),
                            end = Offset(w, h)
                        ),
                        radius = r * 0.96f,
                        center = Offset(cx, cy),
                        style = Stroke(width = (w * 0.042f).coerceAtLeast(1.2f))
                    )
                }
            }
        }

        val hr = r * (if (showCircularSubmark) 0.58f else 0.78f)
        val strokeW = (w * if (showCircularSubmark) 0.088f else 0.115f * lookSpec.iconStrokeMultiplier).coerceAtLeast(2.0f)
        val vTop = Offset(cx, cy - hr)
        val vTopRight = Offset(cx + hr * 0.866f, cy - hr * 0.48f)
        val vRightStop = Offset(cx + hr * 0.866f, cy + hr * 0.34f)
        val vBottom = Offset(cx, cy + hr * 0.98f)
        val vBottomStop = Offset(cx + hr * 0.06f, cy + hr * 0.95f)
        val vBottomLeft = Offset(cx - hr * 0.866f, cy + hr * 0.48f)
        val vTopLeft = Offset(cx - hr * 0.866f, cy - hr * 0.48f)

        val hexPath = Path().apply {
            moveTo(vBottomStop.x, vBottomStop.y)
            lineTo(vBottom.x, vBottom.y)
            lineTo(vBottomLeft.x, vBottomLeft.y)
            lineTo(vTopLeft.x, vTopLeft.y)
            lineTo(vTop.x, vTop.y)
            lineTo(vTopRight.x, vTopRight.y)
            lineTo(vRightStop.x, vRightStop.y)
        }

        drawPath(
            path = hexPath,
            brush = Brush.linearGradient(
                colors = listOf(platinumColor, silverMid, platinumColor),
                start = Offset(cx - hr, cy - hr),
                end = Offset(cx + hr, cy + hr)
            ),
            style = Stroke(width = strokeW, cap = StrokeCap.Butt, join = StrokeJoin.Miter)
        )

        drawPath(
            path = hexPath,
            color = goldAccent.copy(alpha = 0.28f),
            style = Stroke(width = strokeW * 0.34f, cap = StrokeCap.Butt, join = StrokeJoin.Miter)
        )

        val oneX = cx + hr * 0.36f
        val oneTopY = cy + hr * 0.05f
        val oneBotY = cy + hr * 0.84f
        val onePath = Path().apply {
            moveTo(oneX - hr * 0.20f, oneTopY + hr * 0.20f)
            lineTo(oneX + hr * 0.08f, oneTopY)
            lineTo(oneX + hr * 0.08f, oneBotY)
        }
        drawPath(
            path = onePath,
            brush = Brush.linearGradient(
                colors = listOf(ChampagneGoldLight, ChampagneGold, ChampagneGoldMuted),
                start = Offset(oneX - hr * 0.2f, oneTopY),
                end = Offset(oneX + hr * 0.2f, oneBotY)
            ),
            style = Stroke(width = strokeW * 0.88f, cap = StrokeCap.Square, join = StrokeJoin.Miter)
        )
    }
}

/**
 * Official ORYNTIQ ONE horizontal lockup: Hex-1 icon + "ORYNTIQ" (Platinum) + "ONE" (Champagne Gold).
 */
@Composable
fun OryntiqWordmarkLockup(
    modifier: Modifier = Modifier,
    logoSize: Dp = 24.dp,
    fontSize: TextUnit = 13.sp,
    showSubmarkCircle: Boolean = true,
    darkTheme: Boolean = true
) {
    val lookSpec = LocalCockpitLookSpec.current
    val whiteTone = if (darkTheme) PlatinumWhite else ObsidianBlack
    val goldTone = if (darkTheme) ChampagneGold else MaterialTheme.colorScheme.primary

    Row(
        modifier = modifier.testTag("oryntiq_brand_lockup"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Start
    ) {
        OryntiqHexOneLogo(
            size = logoSize,
            showCircularSubmark = showSubmarkCircle,
            darkTheme = darkTheme
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = buildAnnotatedString {
                withStyle(SpanStyle(color = whiteTone)) {
                    append("ORYNTIQ ")
                }
                withStyle(SpanStyle(color = goldTone)) {
                    append("ONE")
                }
            },
            fontFamily = lookSpec.displayFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = fontSize,
            letterSpacing = lookSpec.headerLetterSpacingSp.sp,
            maxLines = 1
        )
    }
}

/**
 * Theme-engineered automotive cockpit icon set:
 * - SKYLINE_GLASS: Sleek architectural rounded strokes with translucent luminous inner halo & gold jewel dot.
 * - SPORT_ANGULAR: Sharp mitered performance chamfers, heavier structural strokes, and controlled red/gold apex accents.
 * - CLASSIC_MINIMAL: Refined editorial hairline strokes, serene balanced proportions, and subtle concentric gold rings.
 */
@Composable
fun OryntiqMenuIcon(
    type: OryntiqNavIconType,
    selected: Boolean,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    size: Dp = 20.dp,
    activeColor: Color = MaterialTheme.colorScheme.primary,
    inactiveColor: Color = MaterialTheme.colorScheme.onSurfaceVariant
) {
    val lookSpec = LocalCockpitLookSpec.current
    val iconStyle = lookSpec.iconStyle
    val primaryInk = if (selected) activeColor else inactiveColor
    val goldDetail = when {
        iconStyle == CockpitIconStyle.SPORT_ANGULAR && selected -> lookSpec.sportAccentColor
        selected -> ChampagneGoldLight
        else -> activeColor.copy(alpha = 0.72f)
    }
    val strokeCap = when (iconStyle) {
        CockpitIconStyle.SPORT_ANGULAR -> StrokeCap.Square
        CockpitIconStyle.SKYLINE_GLASS, CockpitIconStyle.CLASSIC_MINIMAL -> StrokeCap.Round
    }
    val strokeJoin = when (iconStyle) {
        CockpitIconStyle.SPORT_ANGULAR -> StrokeJoin.Miter
        CockpitIconStyle.SKYLINE_GLASS, CockpitIconStyle.CLASSIC_MINIMAL -> StrokeJoin.Round
    }

    Canvas(
        modifier = modifier
            .size(size)
            .let { base ->
                if (contentDescription != null) {
                    base.semantics { this.contentDescription = contentDescription }
                } else {
                    base
                }
            }
    ) {
        val w = this.size.width
        val h = this.size.height
        val stroke = (minOf(w, h) * 0.088f * lookSpec.iconStrokeMultiplier).coerceAtLeast(1.25f)
        val cx = w * 0.5f
        val cy = h * 0.5f

        // Theme-specific subtle ambient framing on selected state
        if (selected) {
            when (iconStyle) {
                CockpitIconStyle.SKYLINE_GLASS -> drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(activeColor.copy(alpha = 0.22f), Color.Transparent),
                        center = Offset(cx, cy),
                        radius = w * 0.52f
                    ),
                    radius = w * 0.52f,
                    center = Offset(cx, cy)
                )
                CockpitIconStyle.SPORT_ANGULAR -> {
                    // Sharp upper-right motorsport corner tick
                    drawLine(
                        color = lookSpec.sportAccentColor.copy(alpha = 0.85f),
                        start = Offset(w * 0.76f, h * 0.10f),
                        end = Offset(w * 0.92f, h * 0.10f),
                        strokeWidth = stroke * 0.75f,
                        cap = StrokeCap.Square
                    )
                    drawLine(
                        color = lookSpec.sportAccentColor.copy(alpha = 0.85f),
                        start = Offset(w * 0.92f, h * 0.10f),
                        end = Offset(w * 0.92f, h * 0.26f),
                        strokeWidth = stroke * 0.75f,
                        cap = StrokeCap.Square
                    )
                }
                CockpitIconStyle.CLASSIC_MINIMAL -> {
                    // Subtle hairline baseline dot
                    drawCircle(
                        color = activeColor.copy(alpha = 0.30f),
                        radius = w * 0.45f,
                        center = Offset(cx, cy),
                        style = Stroke(width = (stroke * 0.35f).coerceAtLeast(0.75f))
                    )
                }
            }
        }

        when (type) {
            OryntiqNavIconType.HOME -> {
                val path = Path().apply {
                    if (iconStyle == CockpitIconStyle.SPORT_ANGULAR) {
                        moveTo(w * 0.14f, h * 0.48f)
                        lineTo(cx, h * 0.14f)
                        lineTo(w * 0.86f, h * 0.48f)
                        lineTo(w * 0.78f, h * 0.84f)
                        lineTo(w * 0.22f, h * 0.84f)
                        close()
                    } else {
                        moveTo(w * 0.15f, h * 0.46f)
                        lineTo(cx, h * 0.15f)
                        lineTo(w * 0.85f, h * 0.46f)
                        lineTo(w * 0.85f, h * 0.82f)
                        lineTo(w * 0.15f, h * 0.82f)
                        close()
                    }
                }
                drawPath(
                    path = path,
                    color = primaryInk,
                    style = Stroke(width = stroke, cap = strokeCap, join = strokeJoin)
                )
                if (iconStyle == CockpitIconStyle.CLASSIC_MINIMAL) {
                    drawLine(
                        color = goldDetail,
                        start = Offset(cx, h * 0.46f),
                        end = Offset(cx, h * 0.80f),
                        strokeWidth = stroke * 0.95f,
                        cap = StrokeCap.Round
                    )
                } else {
                    drawRoundRect(
                        color = if (selected) activeColor else goldDetail,
                        topLeft = Offset(cx - w * 0.09f, h * 0.50f),
                        size = Size(w * 0.18f, h * 0.22f),
                        cornerRadius = if (iconStyle == CockpitIconStyle.SPORT_ANGULAR) CornerRadius.Zero else CornerRadius(w * 0.05f, w * 0.05f)
                    )
                }
            }

            OryntiqNavIconType.NAVIGATION -> {
                val arrow = Path().apply {
                    moveTo(cx, h * 0.14f)
                    lineTo(w * 0.82f, h * 0.82f)
                    lineTo(cx, if (iconStyle == CockpitIconStyle.SPORT_ANGULAR) h * 0.60f else h * 0.66f)
                    lineTo(w * 0.18f, h * 0.82f)
                    close()
                }
                drawPath(
                    path = arrow,
                    color = primaryInk,
                    style = Stroke(width = stroke, cap = strokeCap, join = strokeJoin)
                )
                drawCircle(
                    color = if (selected) goldDetail else activeColor.copy(alpha = 0.72f),
                    radius = if (iconStyle == CockpitIconStyle.CLASSIC_MINIMAL) w * 0.065f else w * 0.088f,
                    center = Offset(cx, h * 0.44f)
                )
            }

            OryntiqNavIconType.CLIMATE -> {
                val armR = w * 0.34f
                for (i in 0 until 3) {
                    val rad = Math.toRadians((i * 60).toDouble())
                    val dx = (armR * kotlin.math.cos(rad)).toFloat()
                    val dy = (armR * kotlin.math.sin(rad)).toFloat()
                    drawLine(
                        color = primaryInk,
                        start = Offset(cx - dx, cy - dy),
                        end = Offset(cx + dx, cy + dy),
                        strokeWidth = stroke * 0.95f,
                        cap = strokeCap
                    )
                }
                drawCircle(
                    color = goldDetail,
                    radius = if (iconStyle == CockpitIconStyle.CLASSIC_MINIMAL) w * 0.095f else w * 0.125f,
                    center = Offset(cx, cy)
                )
                if (iconStyle != CockpitIconStyle.SPORT_ANGULAR) {
                    drawCircle(
                        color = primaryInk.copy(alpha = 0.85f),
                        radius = w * 0.22f,
                        center = Offset(cx, cy),
                        style = Stroke(width = stroke * 0.65f)
                    )
                }
            }

            OryntiqNavIconType.FUEL -> {
                drawRoundRect(
                    color = primaryInk,
                    topLeft = Offset(w * 0.18f, h * 0.20f),
                    size = Size(w * 0.44f, h * 0.64f),
                    cornerRadius = if (iconStyle == CockpitIconStyle.SPORT_ANGULAR) CornerRadius(w * 0.03f) else CornerRadius(w * 0.08f),
                    style = Stroke(width = stroke)
                )
                drawLine(
                    color = goldDetail,
                    start = Offset(w * 0.28f, h * 0.37f),
                    end = Offset(w * 0.52f, h * 0.37f),
                    strokeWidth = stroke * 1.1f,
                    cap = strokeCap
                )
                val hose = Path().apply {
                    moveTo(w * 0.62f, h * 0.34f)
                    lineTo(w * 0.78f, h * 0.34f)
                    lineTo(w * 0.78f, h * 0.70f)
                    lineTo(w * 0.66f, h * 0.70f)
                }
                drawPath(
                    path = hose,
                    color = primaryInk,
                    style = Stroke(width = stroke, cap = strokeCap, join = strokeJoin)
                )
                drawLine(
                    color = primaryInk,
                    start = Offset(w * 0.12f, h * 0.84f),
                    end = Offset(w * 0.68f, h * 0.84f),
                    strokeWidth = stroke,
                    cap = strokeCap
                )
            }

            OryntiqNavIconType.EV_CHARGE -> {
                val bolt = Path().apply {
                    moveTo(w * 0.56f, h * 0.14f)
                    lineTo(w * 0.24f, h * 0.54f)
                    lineTo(w * 0.48f, h * 0.54f)
                    lineTo(w * 0.42f, h * 0.86f)
                    lineTo(w * 0.76f, h * 0.44f)
                    lineTo(w * 0.52f, h * 0.44f)
                    close()
                }
                drawPath(
                    path = bolt,
                    color = primaryInk,
                    style = Stroke(width = stroke, cap = strokeCap, join = strokeJoin)
                )
                drawCircle(color = goldDetail, radius = w * 0.065f, center = Offset(cx, cy))
            }

            OryntiqNavIconType.HYBRID_ENERGY -> {
                val hex = Path().apply {
                    val r = w * 0.36f
                    moveTo(cx, cy - r)
                    lineTo(cx + r * 0.86f, cy - r * 0.5f)
                    lineTo(cx + r * 0.86f, cy + r * 0.5f)
                    lineTo(cx, cy + r)
                    lineTo(cx - r * 0.86f, cy + r * 0.5f)
                    lineTo(cx - r * 0.86f, cy - r * 0.5f)
                    close()
                }
                drawPath(
                    path = hex,
                    color = primaryInk,
                    style = Stroke(width = stroke, join = strokeJoin)
                )
                val spark = Path().apply {
                    moveTo(cx + w * 0.04f, h * 0.30f)
                    lineTo(cx - w * 0.11f, h * 0.52f)
                    lineTo(cx + w * 0.01f, h * 0.52f)
                    lineTo(cx - w * 0.04f, h * 0.70f)
                    lineTo(cx + w * 0.11f, h * 0.48f)
                    lineTo(cx - w * 0.01f, h * 0.48f)
                    close()
                }
                drawPath(path = spark, color = goldDetail)
            }

            OryntiqNavIconType.TRIPS -> {
                val route = Path().apply {
                    moveTo(w * 0.24f, h * 0.76f)
                    if (iconStyle == CockpitIconStyle.SPORT_ANGULAR) {
                        lineTo(w * 0.38f, h * 0.48f)
                        lineTo(w * 0.62f, h * 0.52f)
                        lineTo(w * 0.76f, h * 0.24f)
                    } else {
                        cubicTo(w * 0.24f, h * 0.46f, w * 0.76f, h * 0.54f, w * 0.76f, h * 0.24f)
                    }
                }
                drawPath(
                    path = route,
                    color = primaryInk,
                    style = Stroke(width = stroke, cap = strokeCap, join = strokeJoin)
                )
                drawCircle(
                    color = primaryInk,
                    radius = w * 0.105f,
                    center = Offset(w * 0.24f, h * 0.76f),
                    style = Stroke(width = stroke)
                )
                drawCircle(
                    color = goldDetail,
                    radius = w * 0.11f,
                    center = Offset(w * 0.76f, h * 0.24f)
                )
            }

            OryntiqNavIconType.MEDIA -> {
                val bars = listOf(
                    Triple(0.22f, 0.38f, 0.64f),
                    Triple(0.40f, 0.20f, 0.80f),
                    Triple(0.58f, 0.30f, 0.70f),
                    Triple(0.76f, 0.24f, 0.76f)
                )
                bars.forEachIndexed { idx, (xF, yTopF, yBotF) ->
                    drawLine(
                        color = if (idx == 1) goldDetail else primaryInk,
                        start = Offset(w * xF, h * yTopF),
                        end = Offset(w * xF, h * yBotF),
                        strokeWidth = stroke * (if (iconStyle == CockpitIconStyle.CLASSIC_MINIMAL) 0.98f else 1.18f),
                        cap = strokeCap
                    )
                }
            }

            OryntiqNavIconType.APPS -> {
                val boxSize = w * 0.26f
                val cr = if (iconStyle == CockpitIconStyle.SPORT_ANGULAR) {
                    CornerRadius(w * 0.02f, w * 0.02f)
                } else {
                    CornerRadius(w * 0.06f, w * 0.06f)
                }
                drawRoundRect(
                    color = primaryInk,
                    topLeft = Offset(w * 0.18f, h * 0.18f),
                    size = Size(boxSize, boxSize),
                    cornerRadius = cr,
                    style = Stroke(width = stroke)
                )
                drawRoundRect(
                    color = goldDetail,
                    topLeft = Offset(w * 0.56f, h * 0.18f),
                    size = Size(boxSize, boxSize),
                    cornerRadius = cr
                )
                drawRoundRect(
                    color = primaryInk,
                    topLeft = Offset(w * 0.18f, h * 0.56f),
                    size = Size(boxSize, boxSize),
                    cornerRadius = cr,
                    style = Stroke(width = stroke)
                )
                drawRoundRect(
                    color = primaryInk,
                    topLeft = Offset(w * 0.56f, h * 0.56f),
                    size = Size(boxSize, boxSize),
                    cornerRadius = cr,
                    style = Stroke(width = stroke)
                )
            }

            OryntiqNavIconType.SETTINGS -> {
                val r = w * 0.38f
                val hex = Path().apply {
                    for (i in 0 until 6) {
                        val angle = Math.toRadians((i * 60 - 90).toDouble())
                        val px = cx + (r * kotlin.math.cos(angle)).toFloat()
                        val py = cy + (r * kotlin.math.sin(angle)).toFloat()
                        if (i == 0) moveTo(px, py) else lineTo(px, py)
                    }
                    close()
                }
                drawPath(
                    path = hex,
                    color = primaryInk,
                    style = Stroke(width = stroke, join = strokeJoin)
                )
                drawCircle(
                    color = goldDetail,
                    radius = w * 0.135f,
                    center = Offset(cx, cy),
                    style = Stroke(width = stroke * 0.95f)
                )
            }

            OryntiqNavIconType.PHONE -> {
                val phone = Path().apply {
                    moveTo(w * 0.28f, h * 0.22f)
                    lineTo(w * 0.40f, h * 0.22f)
                    lineTo(w * 0.44f, h * 0.38f)
                    lineTo(w * 0.34f, h * 0.46f)
                    quadraticTo(w * 0.40f, h * 0.62f, w * 0.56f, h * 0.68f)
                    lineTo(w * 0.64f, h * 0.58f)
                    lineTo(w * 0.80f, h * 0.62f)
                    lineTo(w * 0.80f, h * 0.74f)
                    quadraticTo(w * 0.78f, h * 0.84f, w * 0.66f, h * 0.82f)
                    quadraticTo(w * 0.22f, h * 0.72f, w * 0.18f, h * 0.32f)
                    quadraticTo(w * 0.18f, h * 0.22f, w * 0.28f, h * 0.22f)
                    close()
                }
                drawPath(
                    path = phone,
                    color = primaryInk,
                    style = Stroke(width = stroke * 0.92f, cap = strokeCap, join = strokeJoin)
                )
                drawArc(
                    color = goldDetail,
                    startAngle = -85f,
                    sweepAngle = 75f,
                    useCenter = false,
                    topLeft = Offset(w * 0.54f, h * 0.18f),
                    size = Size(w * 0.26f, h * 0.26f),
                    style = Stroke(width = stroke * 0.88f, cap = strokeCap)
                )
            }
        }
    }
}

enum class CockpitThemeGlyph {
    VOICE,
    SEARCH,
    SETTINGS,
    CUSTOMIZE,
    DAY_MODE,
    NIGHT_MODE,
    WIFI,
    WIFI_OFF,
    CELLULAR,
    PLAY,
    PAUSE,
    PREVIOUS,
    NEXT,
    MUSIC_NOTE,
    RADIO,
    EQUALIZER,
    SPEED
}

fun resolveThemeGlyphVector(
    glyph: CockpitThemeGlyph,
    iconStyle: CockpitIconStyle
): ImageVector = when (iconStyle) {
    CockpitIconStyle.SKYLINE_GLASS -> when (glyph) {
        CockpitThemeGlyph.VOICE -> Icons.Rounded.Mic
        CockpitThemeGlyph.SEARCH -> Icons.Rounded.Search
        CockpitThemeGlyph.SETTINGS -> Icons.Rounded.Settings
        CockpitThemeGlyph.CUSTOMIZE -> Icons.Rounded.DashboardCustomize
        CockpitThemeGlyph.DAY_MODE -> Icons.Rounded.LightMode
        CockpitThemeGlyph.NIGHT_MODE -> Icons.Rounded.DarkMode
        CockpitThemeGlyph.WIFI -> Icons.Rounded.Wifi
        CockpitThemeGlyph.WIFI_OFF -> Icons.Rounded.WifiOff
        CockpitThemeGlyph.CELLULAR -> Icons.Rounded.SignalCellularAlt
        CockpitThemeGlyph.PLAY -> Icons.Rounded.PlayArrow
        CockpitThemeGlyph.PAUSE -> Icons.Rounded.Pause
        CockpitThemeGlyph.PREVIOUS -> Icons.Rounded.SkipPrevious
        CockpitThemeGlyph.NEXT -> Icons.Rounded.SkipNext
        CockpitThemeGlyph.MUSIC_NOTE -> Icons.Rounded.MusicNote
        CockpitThemeGlyph.RADIO -> Icons.Rounded.Radio
        CockpitThemeGlyph.EQUALIZER -> Icons.Rounded.GraphicEq
        CockpitThemeGlyph.SPEED -> Icons.Rounded.Speed
    }
    CockpitIconStyle.SPORT_ANGULAR -> when (glyph) {
        CockpitThemeGlyph.VOICE -> Icons.Sharp.Mic
        CockpitThemeGlyph.SEARCH -> Icons.Sharp.Search
        CockpitThemeGlyph.SETTINGS -> Icons.Sharp.Settings
        CockpitThemeGlyph.CUSTOMIZE -> Icons.Sharp.DashboardCustomize
        CockpitThemeGlyph.DAY_MODE -> Icons.Sharp.LightMode
        CockpitThemeGlyph.NIGHT_MODE -> Icons.Sharp.DarkMode
        CockpitThemeGlyph.WIFI -> Icons.Sharp.Wifi
        CockpitThemeGlyph.WIFI_OFF -> Icons.Sharp.WifiOff
        CockpitThemeGlyph.CELLULAR -> Icons.Sharp.SignalCellularAlt
        CockpitThemeGlyph.PLAY -> Icons.Sharp.PlayArrow
        CockpitThemeGlyph.PAUSE -> Icons.Sharp.Pause
        CockpitThemeGlyph.PREVIOUS -> Icons.Sharp.SkipPrevious
        CockpitThemeGlyph.NEXT -> Icons.Sharp.SkipNext
        CockpitThemeGlyph.MUSIC_NOTE -> Icons.Sharp.MusicNote
        CockpitThemeGlyph.RADIO -> Icons.Sharp.Radio
        CockpitThemeGlyph.EQUALIZER -> Icons.Sharp.GraphicEq
        CockpitThemeGlyph.SPEED -> Icons.Sharp.Speed
    }
    CockpitIconStyle.CLASSIC_MINIMAL -> when (glyph) {
        CockpitThemeGlyph.VOICE -> Icons.Outlined.Mic
        CockpitThemeGlyph.SEARCH -> Icons.Outlined.Search
        CockpitThemeGlyph.SETTINGS -> Icons.Outlined.Settings
        CockpitThemeGlyph.CUSTOMIZE -> Icons.Outlined.DashboardCustomize
        CockpitThemeGlyph.DAY_MODE -> Icons.Outlined.LightMode
        CockpitThemeGlyph.NIGHT_MODE -> Icons.Outlined.DarkMode
        CockpitThemeGlyph.WIFI -> Icons.Outlined.Wifi
        CockpitThemeGlyph.WIFI_OFF -> Icons.Outlined.WifiOff
        CockpitThemeGlyph.CELLULAR -> Icons.Outlined.SignalCellularAlt
        CockpitThemeGlyph.PLAY -> Icons.Outlined.PlayArrow
        CockpitThemeGlyph.PAUSE -> Icons.Outlined.Pause
        CockpitThemeGlyph.PREVIOUS -> Icons.Outlined.SkipPrevious
        CockpitThemeGlyph.NEXT -> Icons.Outlined.SkipNext
        CockpitThemeGlyph.MUSIC_NOTE -> Icons.Outlined.MusicNote
        CockpitThemeGlyph.RADIO -> Icons.Outlined.Radio
        CockpitThemeGlyph.EQUALIZER -> Icons.Outlined.GraphicEq
        CockpitThemeGlyph.SPEED -> Icons.Outlined.Speed
    }
}

@Composable
fun CockpitThemeIcon(
    glyph: CockpitThemeGlyph,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tint: Color = MaterialTheme.colorScheme.primary
) {
    val lookSpec = LocalCockpitLookSpec.current
    Icon(
        imageVector = resolveThemeGlyphVector(glyph, lookSpec.iconStyle),
        contentDescription = contentDescription,
        tint = tint,
        modifier = modifier
    )
}


fun splitVehicleBrandAndModel(vehicleName: String): Pair<String, String> {
    val trimmed = vehicleName.trim()
    if (trimmed.isEmpty()) return "ORYNTIQ" to "ONE"
    val preset = com.example.data.model.resolveVehiclePreset(trimmed)
    if (preset != null) {
        val modelPart = if (trimmed.startsWith(preset.brand, ignoreCase = true)) {
            trimmed.substring(preset.brand.length).trim().ifEmpty { preset.model }
        } else {
            preset.model
        }
        return preset.brand to modelPart
    }
    return if (' ' in trimmed) {
        trimmed.substringBefore(' ').trim() to trimmed.substringAfter(' ').trim()
    } else {
        trimmed to ""
    }
}

@Composable
fun VehicleBrandLogo(
    brandName: String,
    modifier: Modifier = Modifier,
    size: Dp = 54.dp,
    darkTheme: Boolean = true
) {
    val key = brandName.trim().lowercase()
    val primaryMetal = if (darkTheme) PlatinumWhite else ObsidianBlack
    val goldAccent = ChampagneGoldLight
    val silverAccent = if (darkTheme) PlatinumSilver else Color(0xFF475569)

    Canvas(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = "$brandName vehicle logo" }
    ) {
        val w = this.size.width
        val h = this.size.height
        val cx = w * 0.5f
        val cy = h * 0.5f
        val stroke = (minOf(w, h) * 0.068f).coerceAtLeast(1.8f)

        val metallicBrush = Brush.linearGradient(
            colors = listOf(primaryMetal, silverAccent, primaryMetal),
            start = Offset(0f, 0f),
            end = Offset(w, h)
        )
        val goldBrush = Brush.linearGradient(
            colors = listOf(ChampagneGoldLight, ChampagneGold, ChampagneGoldMuted),
            start = Offset(0f, 0f),
            end = Offset(w, h)
        )

        when {
            "renault" in key -> {
                // Iconic Renault interlocking geometric diamond lozenge
                val outer = Path().apply {
                    moveTo(cx, h * 0.10f)
                    lineTo(w * 0.80f, cy)
                    lineTo(cx, h * 0.90f)
                    lineTo(w * 0.20f, cy)
                    close()
                }
                val inner = Path().apply {
                    moveTo(cx, h * 0.28f)
                    lineTo(w * 0.64f, cy)
                    lineTo(cx, h * 0.72f)
                    lineTo(w * 0.36f, cy)
                    close()
                }
                drawPath(outer, metallicBrush, style = Stroke(width = stroke * 1.15f, join = StrokeJoin.Miter))
                drawPath(inner, goldBrush, style = Stroke(width = stroke * 0.85f, join = StrokeJoin.Miter))
            }

            "toyota" in key -> {
                // Overlapping triple elliptical emblem
                drawOval(
                    brush = metallicBrush,
                    topLeft = Offset(w * 0.10f, h * 0.20f),
                    size = Size(w * 0.80f, h * 0.60f),
                    style = Stroke(width = stroke)
                )
                drawOval(
                    brush = goldBrush,
                    topLeft = Offset(w * 0.23f, h * 0.22f),
                    size = Size(w * 0.54f, h * 0.22f),
                    style = Stroke(width = stroke * 0.88f)
                )
                drawOval(
                    brush = metallicBrush,
                    topLeft = Offset(w * 0.38f, h * 0.21f),
                    size = Size(w * 0.24f, h * 0.58f),
                    style = Stroke(width = stroke * 0.88f)
                )
            }

            "suzuki" in key -> {
                // Angular beveled Suzuki S-monogram
                val sPath = Path().apply {
                    moveTo(w * 0.24f, h * 0.28f)
                    lineTo(w * 0.56f, h * 0.14f)
                    lineTo(w * 0.78f, h * 0.34f)
                    lineTo(w * 0.44f, h * 0.48f)
                    lineTo(w * 0.78f, h * 0.68f)
                    lineTo(w * 0.44f, h * 0.86f)
                    lineTo(w * 0.22f, h * 0.66f)
                    lineTo(w * 0.54f, h * 0.52f)
                    close()
                }
                drawPath(sPath, metallicBrush, style = Stroke(width = stroke * 1.05f, join = StrokeJoin.Miter))
                drawLine(goldAccent, Offset(w * 0.34f, h * 0.44f), Offset(w * 0.66f, h * 0.56f), strokeWidth = stroke * 0.9f, cap = StrokeCap.Square)
            }

            "honda" in key -> {
                // Sculpted trapezoidal shield + wide H
                val frame = Path().apply {
                    moveTo(w * 0.18f, h * 0.16f)
                    lineTo(w * 0.82f, h * 0.16f)
                    lineTo(w * 0.76f, h * 0.78f)
                    lineTo(cx, h * 0.86f)
                    lineTo(w * 0.24f, h * 0.78f)
                    close()
                }
                drawPath(frame, metallicBrush, style = Stroke(width = stroke, join = StrokeJoin.Round))
                val hMark = Path().apply {
                    moveTo(w * 0.33f, h * 0.26f)
                    lineTo(w * 0.37f, h * 0.72f)
                    moveTo(w * 0.67f, h * 0.26f)
                    lineTo(w * 0.63f, h * 0.72f)
                    moveTo(w * 0.35f, h * 0.49f)
                    lineTo(w * 0.65f, h * 0.49f)
                }
                drawPath(hMark, goldBrush, style = Stroke(width = stroke * 1.15f, cap = StrokeCap.Round))
            }

            "byd" in key -> {
                // Sleek wide oval + tri-blade geometric BYD mark
                drawOval(
                    brush = metallicBrush,
                    topLeft = Offset(w * 0.08f, h * 0.24f),
                    size = Size(w * 0.84f, h * 0.52f),
                    style = Stroke(width = stroke)
                )
                drawLine(goldAccent, Offset(w * 0.26f, h * 0.40f), Offset(w * 0.26f, h * 0.60f), strokeWidth = stroke * 1.1f, cap = StrokeCap.Round)
                drawLine(primaryMetal, Offset(w * 0.44f, h * 0.38f), Offset(w * 0.50f, h * 0.50f), strokeWidth = stroke * 1.1f, cap = StrokeCap.Round)
                drawLine(primaryMetal, Offset(w * 0.56f, h * 0.38f), Offset(w * 0.50f, h * 0.50f), strokeWidth = stroke * 1.1f, cap = StrokeCap.Round)
                drawLine(primaryMetal, Offset(w * 0.50f, h * 0.50f), Offset(w * 0.50f, h * 0.62f), strokeWidth = stroke * 1.1f, cap = StrokeCap.Round)
                drawArc(goldAccent, -90f, 180f, false, Offset(w * 0.62f, h * 0.39f), Size(w * 0.14f, h * 0.22f), style = Stroke(width = stroke * 1.05f, cap = StrokeCap.Round))
            }

            "nissan" in key -> {
                // Open ring + precision horizontal crossbar
                drawArc(metallicBrush, 22f, 136f, false, Offset(w * 0.16f, h * 0.16f), Size(w * 0.68f, h * 0.68f), style = Stroke(width = stroke, cap = StrokeCap.Round))
                drawArc(metallicBrush, 202f, 136f, false, Offset(w * 0.16f, h * 0.16f), Size(w * 0.68f, h * 0.68f), style = Stroke(width = stroke, cap = StrokeCap.Round))
                drawLine(goldAccent, Offset(w * 0.10f, cy), Offset(w * 0.90f, cy), strokeWidth = stroke * 1.15f, cap = StrokeCap.Round)
            }

            "mitsubishi" in key -> {
                // Three-diamond triad
                val topD = Path().apply {
                    moveTo(cx, h * 0.14f); lineTo(cx + w * 0.12f, h * 0.34f); lineTo(cx, h * 0.52f); lineTo(cx - w * 0.12f, h * 0.34f); close()
                }
                val leftD = Path().apply {
                    moveTo(cx, h * 0.52f); lineTo(cx - w * 0.14f, h * 0.74f); lineTo(cx - w * 0.36f, h * 0.74f); lineTo(cx - w * 0.22f, h * 0.52f); close()
                }
                val rightD = Path().apply {
                    moveTo(cx, h * 0.52f); lineTo(cx + w * 0.22f, h * 0.52f); lineTo(cx + w * 0.36f, h * 0.74f); lineTo(cx + w * 0.14f, h * 0.74f); close()
                }
                drawPath(topD, goldBrush)
                drawPath(leftD, metallicBrush)
                drawPath(rightD, metallicBrush)
            }

            "hyundai" in key -> {
                // Oval with dynamic slanted H
                drawOval(
                    brush = metallicBrush,
                    topLeft = Offset(w * 0.10f, h * 0.24f),
                    size = Size(w * 0.80f, h * 0.52f),
                    style = Stroke(width = stroke)
                )
                val slantedH = Path().apply {
                    moveTo(w * 0.40f, h * 0.32f); lineTo(w * 0.31f, h * 0.68f)
                    moveTo(w * 0.69f, h * 0.32f); lineTo(w * 0.60f, h * 0.68f)
                    moveTo(w * 0.36f, h * 0.50f); lineTo(w * 0.64f, h * 0.48f)
                }
                drawPath(slantedH, goldBrush, style = Stroke(width = stroke * 1.15f, cap = StrokeCap.Round))
            }

            "mazda" in key -> {
                // Winged M inside elliptical badge
                drawOval(
                    brush = metallicBrush,
                    topLeft = Offset(w * 0.12f, h * 0.20f),
                    size = Size(w * 0.76f, h * 0.60f),
                    style = Stroke(width = stroke)
                )
                val wings = Path().apply {
                    moveTo(w * 0.22f, h * 0.34f)
                    quadraticTo(cx, h * 0.58f, w * 0.78f, h * 0.34f)
                    lineTo(cx, h * 0.66f)
                    close()
                }
                drawPath(wings, goldBrush, style = Stroke(width = stroke * 0.95f, join = StrokeJoin.Round))
            }

            "kia" in key -> {
                // Crisp continuous modern angular KIA stroke
                val kia = Path().apply {
                    moveTo(w * 0.16f, h * 0.34f); lineTo(w * 0.16f, h * 0.66f)
                    moveTo(w * 0.36f, h * 0.34f); lineTo(w * 0.18f, h * 0.50f); lineTo(w * 0.42f, h * 0.66f)
                    lineTo(w * 0.56f, h * 0.34f); lineTo(w * 0.56f, h * 0.66f)
                    lineTo(w * 0.72f, h * 0.34f); lineTo(w * 0.84f, h * 0.66f)
                }
                drawPath(kia, metallicBrush, style = Stroke(width = stroke * 1.15f, cap = StrokeCap.Square, join = StrokeJoin.Miter))
                drawLine(goldAccent, Offset(w * 0.68f, h * 0.55f), Offset(w * 0.80f, h * 0.55f), strokeWidth = stroke * 0.85f)
            }

            "mg" in key -> {
                // Classic octagonal MG crest
                val oct = Path().apply {
                    moveTo(w * 0.34f, h * 0.14f); lineTo(w * 0.66f, h * 0.14f)
                    lineTo(w * 0.86f, h * 0.34f); lineTo(w * 0.86f, h * 0.66f)
                    lineTo(w * 0.66f, h * 0.86f); lineTo(w * 0.34f, h * 0.86f)
                    lineTo(w * 0.14f, h * 0.66f); lineTo(w * 0.14f, h * 0.34f)
                    close()
                }
                drawPath(oct, metallicBrush, style = Stroke(width = stroke, join = StrokeJoin.Miter))
                val mStroke = Path().apply {
                    moveTo(w * 0.27f, h * 0.64f); lineTo(w * 0.27f, h * 0.36f)
                    lineTo(w * 0.38f, h * 0.52f); lineTo(w * 0.48f, h * 0.36f); lineTo(w * 0.48f, h * 0.64f)
                }
                drawPath(mStroke, goldBrush, style = Stroke(width = stroke * 0.9f, cap = StrokeCap.Round, join = StrokeJoin.Round))
                drawArc(goldBrush, 30f, 300f, false, Offset(w * 0.54f, h * 0.36f), Size(w * 0.20f, h * 0.28f), style = Stroke(width = stroke * 0.9f, cap = StrokeCap.Round))
            }

            else -> {
                // Bespoke luxury automotive winged crest for Micro, Perodua, Daihatsu & custom makes
                val crest = Path().apply {
                    moveTo(w * 0.16f, h * 0.24f)
                    lineTo(cx, h * 0.14f)
                    lineTo(w * 0.84f, h * 0.24f)
                    lineTo(w * 0.76f, h * 0.74f)
                    lineTo(cx, h * 0.88f)
                    lineTo(w * 0.24f, h * 0.74f)
                    close()
                }
                drawPath(crest, metallicBrush, style = Stroke(width = stroke, join = StrokeJoin.Round))
                val wings = Path().apply {
                    moveTo(w * 0.28f, h * 0.42f)
                    lineTo(cx, h * 0.58f)
                    lineTo(w * 0.72f, h * 0.42f)
                }
                drawPath(wings, goldBrush, style = Stroke(width = stroke * 1.1f, cap = StrokeCap.Round, join = StrokeJoin.Round))
                drawCircle(goldAccent, radius = w * 0.06f, center = Offset(cx, h * 0.35f))
            }
        }
    }
}

