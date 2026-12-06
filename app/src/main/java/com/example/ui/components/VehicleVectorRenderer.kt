package com.example.ui.components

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
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.lerp
import com.example.data.model.CockpitLook
import com.example.data.model.PowertrainType
import com.example.data.model.VehicleBodyStyle
import com.example.data.model.resolveVehicleBodyStyle
import com.example.data.model.resolveVehiclePreset
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class VehicleHeadlightStyle {
    LED_BLADE,
    ROUND_PROJECTOR,
    SPLIT_CROSSOVER,
    BLOCK_CHROME
}

enum class VehicleTaillightStyle {
    LED_LIGHTBAR,
    C_BOOMERANG,
    VERTICAL_PILLAR,
    CLASSIC_HORIZONTAL
}

data class VehicleVisualSignature(
    val bodyStyle: VehicleBodyStyle,
    val paintHex: Long?,
    val powertrain: PowertrainType,
    val headlightStyle: VehicleHeadlightStyle,
    val taillightStyle: VehicleTaillightStyle,
    val hasBlackCladding: Boolean,
    val hasRearSpoiler: Boolean,
    val hasRoofRails: Boolean,
    val hasRearSpareTire: Boolean,
    val hasPickupRollBar: Boolean,
    val aspectRatio: Float
)

data class StudioVehicleRenderSpec(
    val modelKey: String,
    @androidx.annotation.DrawableRes val drawableRes: Int,
    val testTag: String,
    val startupTestTag: String,
    val rearWheelX: Float,
    val frontWheelX: Float,
    val wheelY: Float,
    val rimRadiusFraction: Float,
    val wheelSpokeCount: Int,
    val taillightX: Float,
    val taillightY: Float,
    val headlightX: Float,
    val headlightY: Float,
    val drlX: Float,
    val drlY: Float
)

private val RENAULT_KWID_SPEC = StudioVehicleRenderSpec(
    modelKey = "renault_kwid",
    drawableRes = com.example.R.drawable.vehicle_renault_kwid,
    testTag = "renault_kwid_render",
    startupTestTag = "startup_renault_kwid_render",
    rearWheelX = 0.1596f,
    frontWheelX = 0.8077f,
    wheelY = 0.8119f,
    rimRadiusFraction = 0.108f,
    wheelSpokeCount = 4,
    taillightX = 0.0683f,
    taillightY = 0.4226f,
    headlightX = 0.9650f,
    headlightY = 0.5509f,
    drlX = 0.9460f,
    drlY = 0.5020f
)

private val HONDA_FIT_SPEC = StudioVehicleRenderSpec(
    modelKey = "honda_fit",
    drawableRes = com.example.R.drawable.vehicle_honda_fit,
    testTag = "honda_fit_render",
    startupTestTag = "startup_honda_fit_render",
    rearWheelX = 0.1412f,
    frontWheelX = 0.8277f,
    wheelY = 0.7701f,
    rimRadiusFraction = 0.132f,
    wheelSpokeCount = 5,
    taillightX = 0.0424f,
    taillightY = 0.3435f,
    headlightX = 0.9520f,
    headlightY = 0.4950f,
    drlX = 0.9420f,
    drlY = 0.4850f
)

private val SUZUKI_WAGONR_SPEC = StudioVehicleRenderSpec(
    modelKey = "suzuki_wagonr",
    drawableRes = com.example.R.drawable.vehicle_suzuki_wagonr,
    testTag = "suzuki_wagonr_render",
    startupTestTag = "startup_suzuki_wagonr_render",
    rearWheelX = 0.1368f,
    frontWheelX = 0.8542f,
    wheelY = 0.7871f,
    rimRadiusFraction = 0.120f,
    wheelSpokeCount = 8,
    taillightX = 0.0233f,
    taillightY = 0.4487f,
    headlightX = 0.9550f,
    headlightY = 0.5050f,
    drlX = 0.9450f,
    drlY = 0.4850f
)

private val SUZUKI_SPACIA_SPEC = StudioVehicleRenderSpec(
    modelKey = "suzuki_spacia",
    drawableRes = com.example.R.drawable.vehicle_suzuki_spacia,
    testTag = "suzuki_spacia_render",
    startupTestTag = "startup_suzuki_spacia_render",
    rearWheelX = 0.1245f,
    frontWheelX = 0.8462f,
    wheelY = 0.8038f,
    rimRadiusFraction = 0.112f,
    wheelSpokeCount = 7,
    taillightX = 0.0371f,
    taillightY = 0.2800f,
    headlightX = 0.9580f,
    headlightY = 0.4680f,
    drlX = 0.9480f,
    drlY = 0.4550f
)

fun resolveStudioVehicleRenderSpec(vehicleName: String): StudioVehicleRenderSpec? {
    val lower = vehicleName.trim().lowercase()
    return when {
        "kwid" in lower -> RENAULT_KWID_SPEC
        "fit" in lower -> HONDA_FIT_SPEC
        "wagonr" in lower || "wagon r" in lower || "wagon-r" in lower -> SUZUKI_WAGONR_SPEC
        "spacia" in lower -> SUZUKI_SPACIA_SPEC
        else -> null
    }
}

fun isRenaultKwidModel(vehicleName: String): Boolean =
    resolveStudioVehicleRenderSpec(vehicleName)?.modelKey == "renault_kwid"


fun resolveVehicleVisualSignature(vehicleName: String): VehicleVisualSignature {
    val lower = vehicleName.trim().lowercase()
    val preset = resolveVehiclePreset(vehicleName)
    val bodyStyle = preset?.bodyStyle ?: resolveVehicleBodyStyle(vehicleName)
    val powertrain = preset?.powertrain ?: when {
        "ev" in lower || "leaf" in lower || "atto" in lower || "dolphin" in lower || "seal" in lower -> PowertrainType.EV
        "hybrid" in lower || "aqua" in lower || "prius" in lower || "vezel" in lower || "c-hr" in lower -> PowertrainType.HYBRID
        else -> PowertrainType.FUEL
    }

    val hasBlackCladding = bodyStyle == VehicleBodyStyle.CROSSOVER ||
        bodyStyle == VehicleBodyStyle.SUV_4X4 ||
        bodyStyle == VehicleBodyStyle.PICKUP ||
        "kwid" in lower || "hustler" in lower || "panda cross" in lower || "spacia gear" in lower

    val headlightStyle = when {
        "panda" in lower || "hustler" in lower || "mira" in lower || "march" in lower || "alto" in lower ->
            VehicleHeadlightStyle.ROUND_PROJECTOR
        "kwid" in lower || "kona" in lower || "raize" in lower || "sorento" in lower ->
            VehicleHeadlightStyle.SPLIT_CROSSOVER
        bodyStyle == VehicleBodyStyle.TALL_WAGON ||
            bodyStyle == VehicleBodyStyle.VAN ||
            bodyStyle == VehicleBodyStyle.SUV_4X4 ||
            bodyStyle == VehicleBodyStyle.PICKUP ->
            VehicleHeadlightStyle.BLOCK_CHROME
        else -> VehicleHeadlightStyle.LED_BLADE
    }

    val taillightStyle = when {
        powertrain == PowertrainType.EV || "atto" in lower || "dolphin" in lower || "seal" in lower || "kona" in lower ->
            VehicleTaillightStyle.LED_LIGHTBAR
        "vezel" in lower || "civic" in lower || "c-hr" in lower || "prius" in lower || "fit" in lower || "grace" in lower ->
            VehicleTaillightStyle.C_BOOMERANG
        bodyStyle == VehicleBodyStyle.TALL_WAGON || bodyStyle == VehicleBodyStyle.VAN || "cr-v" in lower || "x-trail" in lower ->
            VehicleTaillightStyle.VERTICAL_PILLAR
        else -> VehicleTaillightStyle.CLASSIC_HORIZONTAL
    }

    val hasRearSpoiler = bodyStyle == VehicleBodyStyle.HATCHBACK ||
        "vezel" in lower || "c-hr" in lower || "sportage" in lower ||
        "civic" in lower || "axela" in lower || "seal" in lower || "prius" in lower

    val hasRoofRails = bodyStyle == VehicleBodyStyle.CROSSOVER ||
        bodyStyle == VehicleBodyStyle.SUV_4X4 ||
        "hustler" in lower || "spacia" in lower || "panda cross" in lower || "kwid" in lower

    val hasRearSpareTire = "prado" in lower || "terios" in lower || "montero" in lower || "pajero" in lower
    val hasPickupRollBar = bodyStyle == VehicleBodyStyle.PICKUP

    val aspectRatio = when (bodyStyle) {
        VehicleBodyStyle.TALL_WAGON -> 2.08f
        VehicleBodyStyle.VAN -> 2.15f
        VehicleBodyStyle.HATCHBACK -> 2.38f
        VehicleBodyStyle.CROSSOVER -> 2.42f
        VehicleBodyStyle.SUV_4X4 -> 2.34f
        VehicleBodyStyle.SEDAN -> 2.58f
        VehicleBodyStyle.PICKUP -> 2.56f
    }

    return VehicleVisualSignature(
        bodyStyle = bodyStyle,
        paintHex = preset?.paintHex,
        powertrain = powertrain,
        headlightStyle = headlightStyle,
        taillightStyle = taillightStyle,
        hasBlackCladding = hasBlackCladding,
        hasRearSpoiler = hasRearSpoiler,
        hasRoofRails = hasRoofRails,
        hasRearSpareTire = hasRearSpareTire,
        hasPickupRollBar = hasPickupRollBar,
        aspectRatio = aspectRatio
    )
}

internal data class VehicleSilhouetteGeometry(
    val signature: VehicleVisualSignature,
    val bodyPath: Path,
    val cabinGlossPath: Path,
    val glassPath: Path,
    val lowerTrimPath: Path,
    val rearCladdingPath: Path?,
    val frontCladdingPath: Path?,
    val spoilerPath: Path?,
    val grilleRectTopLeft: Offset,
    val grilleSize: Size,
    val rearWheelCenter: Offset,
    val frontWheelCenter: Offset,
    val wheelRadius: Float,
    val headlightPos: Offset,
    val taillightPos: Offset,
    val pillarLines: List<Pair<Offset, Offset>>,
    val doorSeamLines: List<Pair<Offset, Offset>>,
    val handlePositions: List<Offset>,
    val mirrorPos: Offset,
    val shoulderLineStart: Offset,
    val shoulderLineEnd: Offset,
    val roofRailPoints: Pair<Offset, Offset>?,
    val spareTireCenter: Offset?,
    val rollBarPoints: List<Pair<Offset, Offset>>,
    val headlightBeamPath: Path? = null
)

internal fun prepareVehicleSilhouetteGeometry(
    carWidth: Float,
    carHeight: Float,
    carLeft: Float,
    groundY: Float,
    vehicleName: String
): VehicleSilhouetteGeometry {
    val signature = resolveVehicleVisualSignature(vehicleName)
    val carTop = groundY - carHeight
    fun rx(u: Float): Float = carLeft + u * carWidth
    fun ry(v: Float): Float = carTop + v * carHeight
    val base = buildVehicleGeometry(signature, carWidth, carHeight, ::rx, ::ry)
    val beamLen = carWidth * 0.28f
    val beamPath = Path().apply {
        moveTo(base.headlightPos.x, base.headlightPos.y - carHeight * 0.025f)
        lineTo(base.headlightPos.x + beamLen, base.headlightPos.y + carHeight * 0.16f)
        lineTo(base.headlightPos.x + beamLen * 0.78f, groundY + carHeight * 0.02f)
        lineTo(base.headlightPos.x - carWidth * 0.01f, base.headlightPos.y + carHeight * 0.035f)
        close()
    }
    return base.copy(headlightBeamPath = beamPath)
}

internal fun DrawScope.drawStudioVehicleModel(
    geom: VehicleSilhouetteGeometry,
    carWidth: Float,
    carHeight: Float,
    carLeft: Float,
    groundY: Float,
    look: CockpitLook,
    darkTheme: Boolean,
    speedKmh: Float,
    wheelPhase: Float,
    accent: Color,
    paintColorHex: Long = 0L
) {
    val signature = geom.signature
    val carTop = groundY - carHeight
    fun ry(v: Float): Float = carTop + v * carHeight
    fun rx(u: Float): Float = carLeft + u * carWidth

    // Cel-shaded cartoon metallic paint palette tailored to real-world model + market color
    val baseColor = when {
        paintColorHex != 0L -> Color(paintColorHex)
        signature.paintHex != null -> Color(signature.paintHex)
        look == CockpitLook.SPORT -> Color(0xFFDC2626)
        else -> Color(0xFFCBD5E1)
    }
    val paintHighlight = lerp(baseColor, Color.White, if (darkTheme) 0.45f else 0.58f)
    val paintMid = lerp(baseColor, Color(0xFF475569), 0.12f)
    val paintShadow = lerp(baseColor, Color(0xFF0F172A), 0.52f)
    val cartoonOutlineColor = if (darkTheme) Color(0xFF090D16) else Color(0xFF1E293B)

    val bodyBrush = Brush.verticalGradient(
        0.0f to paintHighlight,
        0.38f to paintMid,
        0.78f to paintShadow,
        1.0f to Color(0xFF0F172A),
        startY = ry(0.08f),
        endY = ry(0.84f)
    )

    // Soft tire/chassis contact shadow on studio floor
    val contactShadowWidth = carWidth * 0.92f
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(
                Color.Black.copy(alpha = if (darkTheme) 0.78f else 0.42f),
                Color.Black.copy(alpha = 0.22f),
                Color.Transparent
            ),
            center = Offset(carLeft + carWidth * 0.50f, groundY + carHeight * 0.015f),
            radius = contactShadowWidth * 0.52f
        ),
        topLeft = Offset(carLeft + carWidth * 0.04f, groundY - carHeight * 0.045f),
        size = Size(contactShadowWidth, carHeight * 0.11f)
    )

    // Headlight beam wash facing right (active only in night time / darkTheme)
    if (darkTheme) {
        val beamLen = carWidth * 0.28f
        val beamPath = geom.headlightBeamPath ?: Path().apply {
            moveTo(geom.headlightPos.x, geom.headlightPos.y - carHeight * 0.025f)
            lineTo(geom.headlightPos.x + beamLen, geom.headlightPos.y + carHeight * 0.16f)
            lineTo(geom.headlightPos.x + beamLen * 0.78f, groundY + carHeight * 0.02f)
            lineTo(geom.headlightPos.x - carWidth * 0.01f, geom.headlightPos.y + carHeight * 0.035f)
            close()
        }
        drawPath(
            path = beamPath,
            brush = Brush.horizontalGradient(
                colors = listOf(
                    Color(0xFFFEF9C3).copy(alpha = 0.35f),
                    Color(0xFFFEF08A).copy(alpha = 0.10f),
                    Color.Transparent
                ),
                startX = geom.headlightPos.x,
                endX = geom.headlightPos.x + beamLen
            )
        )
    }

    // Rear tailgate spare tire for rugged 4x4 models (Prado / Montero / Terios)
    geom.spareTireCenter?.let { stCenter ->
        val stR = geom.wheelRadius * 0.88f
        drawCircle(color = Color(0xFF1E293B), radius = stR, center = stCenter)
        drawCircle(color = paintMid, radius = stR * 0.72f, center = stCenter)
        drawCircle(
            color = cartoonOutlineColor,
            radius = stR,
            center = stCenter,
            style = Stroke(width = (carHeight * 0.014f).coerceAtLeast(1.6f))
        )
    }

    // Pickup truck roll bar behind cab
    if (geom.rollBarPoints.isNotEmpty()) {
        val barColor = if (darkTheme) Color(0xFF94A3B8) else Color(0xFF334155)
        geom.rollBarPoints.forEach { (p1, p2) ->
            drawLine(
                color = cartoonOutlineColor,
                start = p1,
                end = p2,
                strokeWidth = (carWidth * 0.024f).coerceAtLeast(3.2f),
                cap = StrokeCap.Round
            )
            drawLine(
                color = barColor,
                start = p1,
                end = p2,
                strokeWidth = (carWidth * 0.014f).coerceAtLeast(2.0f),
                cap = StrokeCap.Round
            )
        }
    }

    // Deep dark wheel arches behind the alloy tires
    val wellR = geom.wheelRadius * 1.18f
    drawCircle(color = Color(0xFF06090F), radius = wellR, center = geom.rearWheelCenter)
    drawCircle(color = Color(0xFF06090F), radius = wellR, center = geom.frontWheelCenter)

    // Main sculpted cartoon car body + bold cel-shaded contour
    drawPath(path = geom.bodyPath, brush = bodyBrush)

    // Upper cel-shaded roof & hood specular reflection highlight band
    drawPath(
        path = geom.cabinGlossPath,
        color = Color.White.copy(alpha = if (darkTheme) 0.24f else 0.42f)
    )

    // Lower rocker sill / protective bumper cladding
    drawPath(
        path = geom.lowerTrimPath,
        color = if (signature.hasBlackCladding) Color(0xFF181C24) else paintShadow.copy(alpha = 0.92f)
    )
    geom.rearCladdingPath?.let { path ->
        drawPath(
            path = path,
            color = Color(0xFF181C24),
            style = Stroke(width = (carHeight * 0.036f).coerceAtLeast(3.5f), cap = StrokeCap.Round)
        )
    }
    geom.frontCladdingPath?.let { path ->
        drawPath(
            path = path,
            color = Color(0xFF181C24),
            style = Stroke(width = (carHeight * 0.036f).coerceAtLeast(3.5f), cap = StrokeCap.Round)
        )
    }

    // Rear sporty roof spoiler
    geom.spoilerPath?.let { spoiler ->
        drawPath(path = spoiler, color = paintShadow)
        drawPath(
            path = spoiler,
            color = cartoonOutlineColor,
            style = Stroke(width = (carHeight * 0.012f).coerceAtLeast(1.4f), join = StrokeJoin.Round)
        )
    }

    // Front grille & bumper intake styling (aero smooth EV nose vs open chrome/mesh grille)
    val grilleColor = when (signature.powertrain) {
        PowertrainType.EV -> paintShadow
        PowertrainType.HYBRID -> Color(0xFF1E293B)
        PowertrainType.FUEL -> Color(0xFF111827)
    }
    drawRoundRect(
        color = grilleColor,
        topLeft = geom.grilleRectTopLeft,
        size = geom.grilleSize,
        cornerRadius = CornerRadius(carHeight * 0.02f, carHeight * 0.02f)
    )
    if (signature.powertrain == PowertrainType.EV || signature.powertrain == PowertrainType.HYBRID) {
        // Subtle cyan/blue eco accent line across EV/Hybrid grille
        drawLine(
            color = Color(0xFF06B6D4).copy(alpha = 0.85f),
            start = Offset(geom.grilleRectTopLeft.x + 2f, geom.grilleRectTopLeft.y + geom.grilleSize.height * 0.4f),
            end = Offset(
                geom.grilleRectTopLeft.x + geom.grilleSize.width - 2f,
                geom.grilleRectTopLeft.y + geom.grilleSize.height * 0.4f
            ),
            strokeWidth = (carHeight * 0.014f).coerceAtLeast(1.5f),
            cap = StrokeCap.Round
        )
    } else if (signature.headlightStyle == VehicleHeadlightStyle.BLOCK_CHROME) {
        // Bold horizontal chrome grille bar for SUV / Pickup / Van
        drawLine(
            color = Color(0xFFE2E8F0).copy(alpha = 0.82f),
            start = Offset(geom.grilleRectTopLeft.x, geom.grilleRectTopLeft.y + geom.grilleSize.height * 0.35f),
            end = Offset(
                geom.grilleRectTopLeft.x + geom.grilleSize.width,
                geom.grilleRectTopLeft.y + geom.grilleSize.height * 0.35f
            ),
            strokeWidth = (carHeight * 0.016f).coerceAtLeast(1.8f),
            cap = StrokeCap.Round
        )
    }

    // Crisp outer cartoon contour stroke around main body silhouette
    drawPath(
        path = geom.bodyPath,
        color = cartoonOutlineColor,
        style = Stroke(width = (carHeight * 0.015f).coerceAtLeast(1.8f), join = StrokeJoin.Round)
    )

    // Metallic shoulder crease highlight
    drawLine(
        brush = Brush.horizontalGradient(
            colors = listOf(
                Color.Transparent,
                paintHighlight.copy(alpha = 0.78f),
                paintHighlight.copy(alpha = 0.50f),
                Color.Transparent
            ),
            startX = geom.shoulderLineStart.x,
            endX = geom.shoulderLineEnd.x
        ),
        start = geom.shoulderLineStart,
        end = geom.shoulderLineEnd,
        strokeWidth = (carHeight * 0.014f).coerceAtLeast(1.5f),
        cap = StrokeCap.Round
    )

    // Roof rails
    geom.roofRailPoints?.let { (start, end) ->
        drawLine(
            color = Color(0xFFE2E8F0).copy(alpha = 0.85f),
            start = start,
            end = end,
            strokeWidth = (carHeight * 0.020f).coerceAtLeast(2.2f),
            cap = StrokeCap.Round
        )
    }

    // Tinted cartoon greenhouse glass + sleek diagonal sheen
    drawPath(
        path = geom.glassPath,
        brush = Brush.linearGradient(
            colors = listOf(
                Color(0xFF0F172A),
                Color(0xFF334155),
                Color(0xFF1E293B)
            ),
            start = Offset(rx(0.24f), ry(0.14f)),
            end = Offset(rx(0.74f), ry(0.42f))
        )
    )
    drawPath(
        path = geom.glassPath,
        color = cartoonOutlineColor,
        style = Stroke(width = (carHeight * 0.012f).coerceAtLeast(1.4f), join = StrokeJoin.Round)
    )

    // B/C/D Pillars & door panel seams
    geom.pillarLines.forEach { (p1, p2) ->
        drawLine(
            color = cartoonOutlineColor,
            start = p1,
            end = p2,
            strokeWidth = (carWidth * 0.016f).coerceAtLeast(2.4f),
            cap = StrokeCap.Butt
        )
    }
    geom.doorSeamLines.forEach { (p1, p2) ->
        drawLine(
            color = cartoonOutlineColor.copy(alpha = 0.45f),
            start = p1,
            end = p2,
            strokeWidth = (carHeight * 0.009f).coerceAtLeast(1.1f)
        )
    }

    // Flush door handles
    val handleW = carWidth * 0.036f
    val handleH = carHeight * 0.020f
    geom.handlePositions.forEach { hPos ->
        drawRoundRect(
            color = cartoonOutlineColor.copy(alpha = 0.7f),
            topLeft = Offset(hPos.x - handleW / 2f, hPos.y - handleH / 2f),
            size = Size(handleW, handleH),
            cornerRadius = CornerRadius(handleH / 2f, handleH / 2f)
        )
        drawRoundRect(
            color = paintHighlight.copy(alpha = 0.90f),
            topLeft = Offset(hPos.x - handleW * 0.44f, hPos.y - handleH * 0.36f),
            size = Size(handleW * 0.88f, handleH * 0.72f),
            cornerRadius = CornerRadius(handleH / 2f, handleH / 2f)
        )
    }

    // Side wing mirror
    drawRoundRect(
        color = if (signature.hasBlackCladding) Color(0xFF1E293B) else paintMid,
        topLeft = Offset(geom.mirrorPos.x - carWidth * 0.020f, geom.mirrorPos.y - carHeight * 0.022f),
        size = Size(carWidth * 0.042f, carHeight * 0.044f),
        cornerRadius = CornerRadius(carHeight * 0.018f, carHeight * 0.018f)
    )
    drawRoundRect(
        color = cartoonOutlineColor,
        topLeft = Offset(geom.mirrorPos.x - carWidth * 0.020f, geom.mirrorPos.y - carHeight * 0.022f),
        size = Size(carWidth * 0.042f, carHeight * 0.044f),
        cornerRadius = CornerRadius(carHeight * 0.018f, carHeight * 0.018f),
        style = Stroke(width = (carHeight * 0.01f).coerceAtLeast(1.2f))
    )

    // Model-accurate Headlight cluster (Right / Front)
    drawCartoonHeadlight(geom.headlightPos, carWidth, carHeight, signature.headlightStyle, accent, darkTheme)

    // Model-accurate Taillight cluster (Left / Rear)
    drawCartoonTaillight(geom.taillightPos, carWidth, carHeight, signature.taillightStyle)

    // Alloy wheels (spin smoothly ONLY when speedKmh > 1.5f)
    val rotDeg = if (speedKmh > 1.5f) wheelPhase * 360f else 0f
    drawDetailedAlloyWheel(
        center = geom.rearWheelCenter,
        radius = geom.wheelRadius,
        rotationDeg = rotDeg,
        caliperAccent = accent,
        rimColor = Color(0xFFE2E8F0)
    )
    drawDetailedAlloyWheel(
        center = geom.frontWheelCenter,
        radius = geom.wheelRadius,
        rotationDeg = rotDeg,
        caliperAccent = accent,
        rimColor = Color(0xFFE2E8F0)
    )
}

private fun DrawScope.drawCartoonHeadlight(
    pos: Offset,
    carW: Float,
    carH: Float,
    style: VehicleHeadlightStyle,
    accent: Color,
    darkTheme: Boolean
) {
    val lightColor = if (darkTheme) Color(0xFFFEF9C3) else Color(0xFF94A3B8)
    val innerColor = if (darkTheme) Color.White else Color(0xFFCBD5E1)
    when (style) {
        VehicleHeadlightStyle.ROUND_PROJECTOR -> {
            val r = carH * 0.042f
            drawCircle(color = lightColor, radius = r, center = pos)
            drawCircle(color = innerColor, radius = r * 0.56f, center = pos)
            drawCircle(
                color = Color(0xFF1E293B),
                radius = r,
                center = pos,
                style = Stroke(width = (carH * 0.010f).coerceAtLeast(1.2f))
            )
        }
        VehicleHeadlightStyle.SPLIT_CROSSOVER -> {
            // Sleek upper LED brow + lower projector
            drawRoundRect(
                color = if (darkTheme) Color(0xFFE0F2FE) else Color(0xFF94A3B8),
                topLeft = Offset(pos.x - carW * 0.024f, pos.y - carH * 0.048f),
                size = Size(carW * 0.052f, carH * 0.020f),
                cornerRadius = CornerRadius(carH * 0.01f, carH * 0.01f)
            )
            drawOval(
                color = lightColor,
                topLeft = Offset(pos.x - carW * 0.018f, pos.y - carH * 0.008f),
                size = Size(carW * 0.036f, carH * 0.038f)
            )
        }
        VehicleHeadlightStyle.BLOCK_CHROME -> {
            drawRoundRect(
                color = lightColor,
                topLeft = Offset(pos.x - carW * 0.026f, pos.y - carH * 0.035f),
                size = Size(carW * 0.052f, carH * 0.068f),
                cornerRadius = CornerRadius(carH * 0.015f, carH * 0.015f)
            )
            drawCircle(
                color = innerColor,
                radius = carH * 0.020f,
                center = pos
            )
        }
        VehicleHeadlightStyle.LED_BLADE -> {
            // Swept sharp boomerang DRL + xenon lens
            drawOval(
                color = lightColor,
                topLeft = Offset(pos.x - carW * 0.030f, pos.y - carH * 0.024f),
                size = Size(carW * 0.060f, carH * 0.046f)
            )
            drawLine(
                color = innerColor,
                start = Offset(pos.x - carW * 0.028f, pos.y - carH * 0.016f),
                end = Offset(pos.x + carW * 0.024f, pos.y + carH * 0.006f),
                strokeWidth = (carH * 0.014f).coerceAtLeast(1.6f),
                cap = StrokeCap.Round
            )
            drawCircle(
                color = accent.copy(alpha = if (darkTheme) 0.25f else 0.10f),
                radius = carH * 0.030f,
                center = pos
            )
        }
    }
}

private fun DrawScope.drawCartoonTaillight(
    pos: Offset,
    carW: Float,
    carH: Float,
    style: VehicleTaillightStyle
) {
    drawCircle(
        color = Color(0xFFEF4444).copy(alpha = 0.30f),
        radius = carH * 0.07f,
        center = pos
    )
    when (style) {
        VehicleTaillightStyle.LED_LIGHTBAR -> {
            drawRoundRect(
                color = Color(0xFFFF2D20),
                topLeft = Offset(pos.x - carW * 0.022f, pos.y - carH * 0.022f),
                size = Size(carW * 0.064f, carH * 0.044f),
                cornerRadius = CornerRadius(carH * 0.018f, carH * 0.018f)
            )
            drawLine(
                color = Color(0xFFFCA5A5),
                start = Offset(pos.x - carW * 0.016f, pos.y),
                end = Offset(pos.x + carW * 0.038f, pos.y),
                strokeWidth = (carH * 0.012f).coerceAtLeast(1.4f),
                cap = StrokeCap.Round
            )
        }
        VehicleTaillightStyle.VERTICAL_PILLAR -> {
            drawRoundRect(
                color = Color(0xFFEF4444),
                topLeft = Offset(pos.x - carW * 0.015f, pos.y - carH * 0.068f),
                size = Size(carW * 0.032f, carH * 0.135f),
                cornerRadius = CornerRadius(carW * 0.012f, carW * 0.012f)
            )
        }
        VehicleTaillightStyle.C_BOOMERANG -> {
            drawOval(
                color = Color(0xFFEF4444),
                topLeft = Offset(pos.x - carW * 0.024f, pos.y - carH * 0.038f),
                size = Size(carW * 0.048f, carH * 0.072f)
            )
            drawOval(
                color = Color(0xFFFCA5A5),
                topLeft = Offset(pos.x - carW * 0.014f, pos.y - carH * 0.018f),
                size = Size(carW * 0.024f, carH * 0.032f)
            )
        }
        VehicleTaillightStyle.CLASSIC_HORIZONTAL -> {
            drawRoundRect(
                color = Color(0xFFEF4444),
                topLeft = Offset(pos.x - carW * 0.024f, pos.y - carH * 0.028f),
                size = Size(carW * 0.048f, carH * 0.056f),
                cornerRadius = CornerRadius(carH * 0.016f, carH * 0.016f)
            )
            drawRoundRect(
                color = Color(0xFFFBBF24),
                topLeft = Offset(pos.x - carW * 0.016f, pos.y + carH * 0.002f),
                size = Size(carW * 0.026f, carH * 0.018f),
                cornerRadius = CornerRadius(carH * 0.008f, carH * 0.008f)
            )
        }
    }
}

private fun buildArchCladdingPath(center: Offset, wheelR: Float): Path {
    val archR = wheelR * 1.19f
    return Path().apply {
        moveTo(center.x - archR, center.y + wheelR * 0.04f)
        cubicTo(
            center.x - archR * 0.86f, center.y - archR * 1.04f,
            center.x + archR * 0.86f, center.y - archR * 1.04f,
            center.x + archR, center.y + wheelR * 0.04f
        )
    }
}

private fun buildVehicleGeometry(
    signature: VehicleVisualSignature,
    carW: Float,
    carH: Float,
    rx: (Float) -> Float,
    ry: (Float) -> Float
): VehicleSilhouetteGeometry {
    return when (signature.bodyStyle) {
        VehicleBodyStyle.TALL_WAGON -> {
            val rearWC = Offset(rx(0.205f), ry(0.80f))
            val frontWC = Offset(rx(0.795f), ry(0.80f))
            val wheelR = carH * 0.195f
            val body = Path().apply {
                moveTo(rx(0.06f), ry(0.75f))
                cubicTo(rx(0.045f), ry(0.56f), rx(0.055f), ry(0.32f), rx(0.10f), ry(0.14f))
                cubicTo(rx(0.26f), ry(0.09f), rx(0.50f), ry(0.09f), rx(0.65f), ry(0.13f))
                lineTo(rx(0.78f), ry(0.37f))
                cubicTo(rx(0.88f), ry(0.40f), rx(0.945f), ry(0.46f), rx(0.955f), ry(0.60f))
                cubicTo(rx(0.96f), ry(0.71f), rx(0.94f), ry(0.77f), rx(0.90f), ry(0.79f))
                lineTo(rx(0.885f), ry(0.80f))
                cubicTo(rx(0.875f), ry(0.62f), rx(0.715f), ry(0.62f), rx(0.705f), ry(0.81f))
                lineTo(rx(0.295f), ry(0.81f))
                cubicTo(rx(0.285f), ry(0.62f), rx(0.125f), ry(0.62f), rx(0.115f), ry(0.80f))
                close()
            }
            val gloss = Path().apply {
                moveTo(rx(0.13f), ry(0.145f))
                lineTo(rx(0.62f), ry(0.14f))
                lineTo(rx(0.64f), ry(0.168f))
                lineTo(rx(0.12f), ry(0.172f))
                close()
            }
            val glass = Path().apply {
                moveTo(rx(0.135f), ry(0.40f))
                lineTo(rx(0.15f), ry(0.17f))
                lineTo(rx(0.61f), ry(0.165f))
                lineTo(rx(0.73f), ry(0.39f))
                close()
            }
            val trim = Path().apply {
                moveTo(rx(0.305f), ry(0.76f))
                lineTo(rx(0.695f), ry(0.76f))
                lineTo(rx(0.695f), ry(0.82f))
                lineTo(rx(0.305f), ry(0.82f))
                close()
            }
            VehicleSilhouetteGeometry(
                signature = signature,
                bodyPath = body,
                cabinGlossPath = gloss,
                glassPath = glass,
                lowerTrimPath = trim,
                rearCladdingPath = if (signature.hasBlackCladding) buildArchCladdingPath(rearWC, wheelR) else null,
                frontCladdingPath = if (signature.hasBlackCladding) buildArchCladdingPath(frontWC, wheelR) else null,
                spoilerPath = null,
                grilleRectTopLeft = Offset(rx(0.92f), ry(0.60f)),
                grilleSize = Size(carW * 0.036f, carH * 0.11f),
                rearWheelCenter = rearWC,
                frontWheelCenter = frontWC,
                wheelRadius = wheelR,
                headlightPos = Offset(rx(0.918f), ry(0.52f)),
                taillightPos = Offset(rx(0.068f), ry(0.54f)),
                pillarLines = listOf(
                    Offset(rx(0.36f), ry(0.165f)) to Offset(rx(0.36f), ry(0.40f)),
                    Offset(rx(0.54f), ry(0.165f)) to Offset(rx(0.54f), ry(0.40f))
                ),
                doorSeamLines = listOf(
                    Offset(rx(0.37f), ry(0.41f)) to Offset(rx(0.37f), ry(0.75f)),
                    Offset(rx(0.56f), ry(0.41f)) to Offset(rx(0.56f), ry(0.75f))
                ),
                handlePositions = listOf(Offset(rx(0.41f), ry(0.49f)), Offset(rx(0.61f), ry(0.49f))),
                mirrorPos = Offset(rx(0.68f), ry(0.41f)),
                shoulderLineStart = Offset(rx(0.11f), ry(0.44f)),
                shoulderLineEnd = Offset(rx(0.88f), ry(0.44f)),
                roofRailPoints = if (signature.hasRoofRails) Offset(rx(0.17f), ry(0.095f)) to Offset(rx(0.58f), ry(0.098f)) else null,
                spareTireCenter = null,
                rollBarPoints = emptyList()
            )
        }

        VehicleBodyStyle.HATCHBACK -> {
            val rearWC = Offset(rx(0.22f), ry(0.79f))
            val frontWC = Offset(rx(0.775f), ry(0.79f))
            val wheelR = carH * 0.205f
            val body = Path().apply {
                moveTo(rx(0.055f), ry(0.74f))
                cubicTo(rx(0.04f), ry(0.60f), rx(0.055f), ry(0.45f), rx(0.125f), ry(0.32f))
                lineTo(rx(0.21f), ry(0.16f))
                cubicTo(rx(0.34f), ry(0.125f), rx(0.49f), ry(0.13f), rx(0.61f), ry(0.22f))
                lineTo(rx(0.74f), ry(0.39f))
                cubicTo(rx(0.85f), ry(0.41f), rx(0.935f), ry(0.46f), rx(0.955f), ry(0.57f))
                cubicTo(rx(0.965f), ry(0.68f), rx(0.945f), ry(0.76f), rx(0.895f), ry(0.78f))
                lineTo(rx(0.875f), ry(0.79f))
                cubicTo(rx(0.865f), ry(0.59f), rx(0.685f), ry(0.59f), rx(0.675f), ry(0.80f))
                lineTo(rx(0.32f), ry(0.80f))
                cubicTo(rx(0.31f), ry(0.59f), rx(0.13f), ry(0.59f), rx(0.12f), ry(0.78f))
                close()
            }
            val gloss = Path().apply {
                moveTo(rx(0.23f), ry(0.155f))
                cubicTo(rx(0.36f), ry(0.135f), rx(0.48f), ry(0.14f), rx(0.58f), ry(0.205f))
                lineTo(rx(0.56f), ry(0.225f))
                cubicTo(rx(0.46f), ry(0.165f), rx(0.35f), ry(0.16f), rx(0.22f), ry(0.175f))
                close()
            }
            val glass = Path().apply {
                moveTo(rx(0.205f), ry(0.38f))
                lineTo(rx(0.255f), ry(0.195f))
                cubicTo(rx(0.37f), ry(0.17f), rx(0.49f), ry(0.18f), rx(0.585f), ry(0.245f))
                lineTo(rx(0.69f), ry(0.39f))
                close()
            }
            val trim = Path().apply {
                moveTo(rx(0.33f), ry(0.75f))
                lineTo(rx(0.665f), ry(0.75f))
                lineTo(rx(0.665f), ry(0.805f))
                lineTo(rx(0.33f), ry(0.805f))
                close()
            }
            val spoiler = if (signature.hasRearSpoiler) {
                Path().apply {
                    moveTo(rx(0.21f), ry(0.16f))
                    lineTo(rx(0.135f), ry(0.145f))
                    lineTo(rx(0.15f), ry(0.205f))
                    lineTo(rx(0.215f), ry(0.21f))
                    close()
                }
            } else null

            VehicleSilhouetteGeometry(
                signature = signature,
                bodyPath = body,
                cabinGlossPath = gloss,
                glassPath = glass,
                lowerTrimPath = trim,
                rearCladdingPath = if (signature.hasBlackCladding) buildArchCladdingPath(rearWC, wheelR) else null,
                frontCladdingPath = if (signature.hasBlackCladding) buildArchCladdingPath(frontWC, wheelR) else null,
                spoilerPath = spoiler,
                grilleRectTopLeft = Offset(rx(0.922f), ry(0.61f)),
                grilleSize = Size(carW * 0.036f, carH * 0.10f),
                rearWheelCenter = rearWC,
                frontWheelCenter = frontWC,
                wheelRadius = wheelR,
                headlightPos = Offset(rx(0.91f), ry(0.53f)),
                taillightPos = Offset(rx(0.08f), ry(0.48f)),
                pillarLines = listOf(Offset(rx(0.45f), ry(0.18f)) to Offset(rx(0.455f), ry(0.39f))),
                doorSeamLines = listOf(Offset(rx(0.46f), ry(0.40f)) to Offset(rx(0.46f), ry(0.75f))),
                handlePositions = listOf(Offset(rx(0.37f), ry(0.48f)), Offset(rx(0.56f), ry(0.48f))),
                mirrorPos = Offset(rx(0.65f), ry(0.40f)),
                shoulderLineStart = Offset(rx(0.12f), ry(0.45f)),
                shoulderLineEnd = Offset(rx(0.89f), ry(0.48f)),
                roofRailPoints = if (signature.hasRoofRails) Offset(rx(0.24f), ry(0.125f)) to Offset(rx(0.52f), ry(0.132f)) else null,
                spareTireCenter = null,
                rollBarPoints = emptyList()
            )
        }

        VehicleBodyStyle.SEDAN -> {
            val rearWC = Offset(rx(0.215f), ry(0.795f))
            val frontWC = Offset(rx(0.785f), ry(0.795f))
            val wheelR = carH * 0.20f
            val body = Path().apply {
                moveTo(rx(0.035f), ry(0.72f))
                cubicTo(rx(0.03f), ry(0.59f), rx(0.04f), ry(0.45f), rx(0.075f), ry(0.395f))
                lineTo(rx(0.185f), ry(0.365f))
                cubicTo(rx(0.255f), ry(0.225f), rx(0.32f), ry(0.17f), rx(0.43f), ry(0.165f))
                cubicTo(rx(0.52f), ry(0.165f), rx(0.59f), ry(0.22f), rx(0.705f), ry(0.39f))
                cubicTo(rx(0.82f), ry(0.40f), rx(0.92f), ry(0.44f), rx(0.955f), ry(0.54f))
                cubicTo(rx(0.968f), ry(0.65f), rx(0.955f), ry(0.75f), rx(0.905f), ry(0.78f))
                lineTo(rx(0.88f), ry(0.79f))
                cubicTo(rx(0.87f), ry(0.60f), rx(0.70f), ry(0.60f), rx(0.69f), ry(0.80f))
                lineTo(rx(0.31f), ry(0.80f))
                cubicTo(rx(0.30f), ry(0.60f), rx(0.13f), ry(0.60f), rx(0.12f), ry(0.785f))
                close()
            }
            val gloss = Path().apply {
                moveTo(rx(0.32f), ry(0.18f))
                cubicTo(rx(0.40f), ry(0.168f), rx(0.50f), ry(0.17f), rx(0.58f), ry(0.21f))
                lineTo(rx(0.56f), ry(0.23f))
                cubicTo(rx(0.49f), ry(0.195f), rx(0.40f), ry(0.192f), rx(0.31f), ry(0.205f))
                close()
            }
            val glass = Path().apply {
                moveTo(rx(0.235f), ry(0.375f))
                cubicTo(rx(0.295f), ry(0.245f), rx(0.35f), ry(0.205f), rx(0.435f), ry(0.205f))
                cubicTo(rx(0.515f), ry(0.205f), rx(0.575f), ry(0.245f), rx(0.66f), ry(0.39f))
                close()
            }
            val trim = Path().apply {
                moveTo(rx(0.32f), ry(0.76f))
                lineTo(rx(0.68f), ry(0.76f))
                lineTo(rx(0.68f), ry(0.805f))
                lineTo(rx(0.32f), ry(0.805f))
                close()
            }
            val spoiler = if (signature.hasRearSpoiler) {
                Path().apply {
                    moveTo(rx(0.08f), ry(0.39f))
                    lineTo(rx(0.048f), ry(0.355f))
                    lineTo(rx(0.105f), ry(0.362f))
                    lineTo(rx(0.125f), ry(0.388f))
                    close()
                }
            } else null

            VehicleSilhouetteGeometry(
                signature = signature,
                bodyPath = body,
                cabinGlossPath = gloss,
                glassPath = glass,
                lowerTrimPath = trim,
                rearCladdingPath = null,
                frontCladdingPath = null,
                spoilerPath = spoiler,
                grilleRectTopLeft = Offset(rx(0.922f), ry(0.60f)),
                grilleSize = Size(carW * 0.038f, carH * 0.11f),
                rearWheelCenter = rearWC,
                frontWheelCenter = frontWC,
                wheelRadius = wheelR,
                headlightPos = Offset(rx(0.915f), ry(0.53f)),
                taillightPos = Offset(rx(0.06f), ry(0.48f)),
                pillarLines = listOf(Offset(rx(0.455f), ry(0.205f)) to Offset(rx(0.455f), ry(0.39f))),
                doorSeamLines = listOf(Offset(rx(0.46f), ry(0.40f)) to Offset(rx(0.46f), ry(0.75f))),
                handlePositions = listOf(Offset(rx(0.38f), ry(0.47f)), Offset(rx(0.56f), ry(0.47f))),
                mirrorPos = Offset(rx(0.64f), ry(0.40f)),
                shoulderLineStart = Offset(rx(0.08f), ry(0.44f)),
                shoulderLineEnd = Offset(rx(0.89f), ry(0.47f)),
                roofRailPoints = null,
                spareTireCenter = null,
                rollBarPoints = emptyList()
            )
        }

        VehicleBodyStyle.SUV_4X4 -> {
            val rearWC = Offset(rx(0.215f), ry(0.785f))
            val frontWC = Offset(rx(0.785f), ry(0.785f))
            val wheelR = carH * 0.215f
            val body = Path().apply {
                moveTo(rx(0.055f), ry(0.71f))
                cubicTo(rx(0.045f), ry(0.52f), rx(0.055f), ry(0.30f), rx(0.095f), ry(0.145f))
                lineTo(rx(0.58f), ry(0.13f))
                lineTo(rx(0.695f), ry(0.34f))
                cubicTo(rx(0.82f), ry(0.35f), rx(0.925f), ry(0.39f), rx(0.955f), ry(0.49f))
                cubicTo(rx(0.965f), ry(0.61f), rx(0.945f), ry(0.73f), rx(0.895f), ry(0.77f))
                lineTo(rx(0.885f), ry(0.78f))
                cubicTo(rx(0.875f), ry(0.57f), rx(0.695f), ry(0.57f), rx(0.685f), ry(0.79f))
                lineTo(rx(0.315f), ry(0.79f))
                cubicTo(rx(0.305f), ry(0.57f), rx(0.125f), ry(0.57f), rx(0.115f), ry(0.775f))
                close()
            }
            val gloss = Path().apply {
                moveTo(rx(0.11f), ry(0.15f))
                lineTo(rx(0.56f), ry(0.14f))
                lineTo(rx(0.58f), ry(0.165f))
                lineTo(rx(0.105f), ry(0.175f))
                close()
            }
            val glass = Path().apply {
                moveTo(rx(0.125f), ry(0.36f))
                lineTo(rx(0.145f), ry(0.18f))
                lineTo(rx(0.56f), ry(0.175f))
                lineTo(rx(0.655f), ry(0.355f))
                close()
            }
            val trim = Path().apply {
                moveTo(rx(0.31f), ry(0.74f))
                lineTo(rx(0.69f), ry(0.74f))
                lineTo(rx(0.69f), ry(0.80f))
                lineTo(rx(0.31f), ry(0.80f))
                close()
            }
            VehicleSilhouetteGeometry(
                signature = signature,
                bodyPath = body,
                cabinGlossPath = gloss,
                glassPath = glass,
                lowerTrimPath = trim,
                rearCladdingPath = buildArchCladdingPath(rearWC, wheelR),
                frontCladdingPath = buildArchCladdingPath(frontWC, wheelR),
                spoilerPath = null,
                grilleRectTopLeft = Offset(rx(0.922f), ry(0.52f)),
                grilleSize = Size(carW * 0.036f, carH * 0.14f),
                rearWheelCenter = rearWC,
                frontWheelCenter = frontWC,
                wheelRadius = wheelR,
                headlightPos = Offset(rx(0.92f), ry(0.47f)),
                taillightPos = Offset(rx(0.068f), ry(0.46f)),
                pillarLines = listOf(
                    Offset(rx(0.28f), ry(0.175f)) to Offset(rx(0.275f), ry(0.36f)),
                    Offset(rx(0.475f), ry(0.175f)) to Offset(rx(0.475f), ry(0.36f))
                ),
                doorSeamLines = listOf(
                    Offset(rx(0.31f), ry(0.37f)) to Offset(rx(0.31f), ry(0.74f)),
                    Offset(rx(0.49f), ry(0.37f)) to Offset(rx(0.49f), ry(0.74f))
                ),
                handlePositions = listOf(Offset(rx(0.38f), ry(0.44f)), Offset(rx(0.57f), ry(0.44f))),
                mirrorPos = Offset(rx(0.64f), ry(0.37f)),
                shoulderLineStart = Offset(rx(0.07f), ry(0.40f)),
                shoulderLineEnd = Offset(rx(0.90f), ry(0.42f)),
                roofRailPoints = Offset(rx(0.12f), ry(0.115f)) to Offset(rx(0.55f), ry(0.11f)),
                spareTireCenter = if (signature.hasRearSpareTire) Offset(rx(0.048f), ry(0.51f)) else null,
                rollBarPoints = emptyList()
            )
        }

        VehicleBodyStyle.PICKUP -> {
            val rearWC = Offset(rx(0.205f), ry(0.785f))
            val frontWC = Offset(rx(0.79f), ry(0.785f))
            val wheelR = carH * 0.21f
            val body = Path().apply {
                moveTo(rx(0.035f), ry(0.72f))
                lineTo(rx(0.045f), ry(0.41f))
                lineTo(rx(0.385f), ry(0.41f))
                lineTo(rx(0.40f), ry(0.16f))
                lineTo(rx(0.605f), ry(0.155f))
                lineTo(rx(0.715f), ry(0.36f))
                cubicTo(rx(0.84f), ry(0.37f), rx(0.935f), ry(0.41f), rx(0.955f), ry(0.51f))
                cubicTo(rx(0.965f), ry(0.63f), rx(0.945f), ry(0.74f), rx(0.895f), ry(0.77f))
                lineTo(rx(0.885f), ry(0.78f))
                cubicTo(rx(0.875f), ry(0.57f), rx(0.70f), ry(0.57f), rx(0.69f), ry(0.79f))
                lineTo(rx(0.305f), ry(0.79f))
                cubicTo(rx(0.295f), ry(0.57f), rx(0.12f), ry(0.57f), rx(0.11f), ry(0.775f))
                close()
            }
            val gloss = Path().apply {
                moveTo(rx(0.41f), ry(0.168f))
                lineTo(rx(0.59f), ry(0.162f))
                lineTo(rx(0.60f), ry(0.184f))
                lineTo(rx(0.405f), ry(0.188f))
                close()
            }
            val glass = Path().apply {
                moveTo(rx(0.42f), ry(0.37f))
                lineTo(rx(0.425f), ry(0.195f))
                lineTo(rx(0.59f), ry(0.19f))
                lineTo(rx(0.675f), ry(0.365f))
                close()
            }
            val trim = Path().apply {
                moveTo(rx(0.31f), ry(0.74f))
                lineTo(rx(0.69f), ry(0.74f))
                lineTo(rx(0.69f), ry(0.80f))
                lineTo(rx(0.31f), ry(0.80f))
                close()
            }
            VehicleSilhouetteGeometry(
                signature = signature,
                bodyPath = body,
                cabinGlossPath = gloss,
                glassPath = glass,
                lowerTrimPath = trim,
                rearCladdingPath = buildArchCladdingPath(rearWC, wheelR),
                frontCladdingPath = buildArchCladdingPath(frontWC, wheelR),
                spoilerPath = null,
                grilleRectTopLeft = Offset(rx(0.922f), ry(0.53f)),
                grilleSize = Size(carW * 0.036f, carH * 0.14f),
                rearWheelCenter = rearWC,
                frontWheelCenter = frontWC,
                wheelRadius = wheelR,
                headlightPos = Offset(rx(0.92f), ry(0.49f)),
                taillightPos = Offset(rx(0.055f), ry(0.49f)),
                pillarLines = listOf(Offset(rx(0.525f), ry(0.19f)) to Offset(rx(0.525f), ry(0.37f))),
                doorSeamLines = listOf(
                    Offset(rx(0.39f), ry(0.41f)) to Offset(rx(0.39f), ry(0.74f)),
                    Offset(rx(0.53f), ry(0.38f)) to Offset(rx(0.53f), ry(0.74f))
                ),
                handlePositions = listOf(Offset(rx(0.44f), ry(0.45f)), Offset(rx(0.59f), ry(0.45f))),
                mirrorPos = Offset(rx(0.65f), ry(0.38f)),
                shoulderLineStart = Offset(rx(0.05f), ry(0.42f)),
                shoulderLineEnd = Offset(rx(0.90f), ry(0.44f)),
                roofRailPoints = null,
                spareTireCenter = null,
                rollBarPoints = if (signature.hasPickupRollBar) {
                    listOf(
                        Offset(rx(0.375f), ry(0.18f)) to Offset(rx(0.375f), ry(0.41f)),
                        Offset(rx(0.375f), ry(0.18f)) to Offset(rx(0.22f), ry(0.41f))
                    )
                } else emptyList()
            )
        }

        VehicleBodyStyle.VAN -> {
            val rearWC = Offset(rx(0.21f), ry(0.80f))
            val frontWC = Offset(rx(0.80f), ry(0.80f))
            val wheelR = carH * 0.195f
            val body = Path().apply {
                moveTo(rx(0.05f), ry(0.75f))
                cubicTo(rx(0.04f), ry(0.55f), rx(0.045f), ry(0.26f), rx(0.085f), ry(0.135f))
                lineTo(rx(0.73f), ry(0.13f))
                lineTo(rx(0.885f), ry(0.42f))
                cubicTo(rx(0.935f), ry(0.47f), rx(0.955f), ry(0.58f), rx(0.945f), ry(0.73f))
                lineTo(rx(0.905f), ry(0.79f))
                lineTo(rx(0.885f), ry(0.79f))
                cubicTo(rx(0.875f), ry(0.62f), rx(0.72f), ry(0.62f), rx(0.71f), ry(0.80f))
                lineTo(rx(0.295f), ry(0.80f))
                cubicTo(rx(0.285f), ry(0.62f), rx(0.13f), ry(0.62f), rx(0.12f), ry(0.79f))
                close()
            }
            val gloss = Path().apply {
                moveTo(rx(0.10f), ry(0.14f))
                lineTo(rx(0.71f), ry(0.138f))
                lineTo(rx(0.725f), ry(0.165f))
                lineTo(rx(0.095f), ry(0.168f))
                close()
            }
            val glass = Path().apply {
                moveTo(rx(0.11f), ry(0.41f))
                lineTo(rx(0.12f), ry(0.18f))
                lineTo(rx(0.705f), ry(0.18f))
                lineTo(rx(0.84f), ry(0.42f))
                close()
            }
            val trim = Path().apply {
                moveTo(rx(0.30f), ry(0.75f))
                lineTo(rx(0.705f), ry(0.75f))
                lineTo(rx(0.705f), ry(0.805f))
                lineTo(rx(0.30f), ry(0.805f))
                close()
            }
            VehicleSilhouetteGeometry(
                signature = signature,
                bodyPath = body,
                cabinGlossPath = gloss,
                glassPath = glass,
                lowerTrimPath = trim,
                rearCladdingPath = null,
                frontCladdingPath = null,
                spoilerPath = null,
                grilleRectTopLeft = Offset(rx(0.91f), ry(0.61f)),
                grilleSize = Size(carW * 0.035f, carH * 0.11f),
                rearWheelCenter = rearWC,
                frontWheelCenter = frontWC,
                wheelRadius = wheelR,
                headlightPos = Offset(rx(0.915f), ry(0.55f)),
                taillightPos = Offset(rx(0.06f), ry(0.56f)),
                pillarLines = listOf(
                    Offset(rx(0.35f), ry(0.18f)) to Offset(rx(0.35f), ry(0.415f)),
                    Offset(rx(0.64f), ry(0.18f)) to Offset(rx(0.64f), ry(0.42f))
                ),
                doorSeamLines = listOf(
                    Offset(rx(0.36f), ry(0.42f)) to Offset(rx(0.36f), ry(0.75f)),
                    Offset(rx(0.65f), ry(0.42f)) to Offset(rx(0.65f), ry(0.75f))
                ),
                handlePositions = listOf(Offset(rx(0.41f), ry(0.50f)), Offset(rx(0.69f), ry(0.51f))),
                mirrorPos = Offset(rx(0.82f), ry(0.45f)),
                shoulderLineStart = Offset(rx(0.08f), ry(0.45f)),
                shoulderLineEnd = Offset(rx(0.91f), ry(0.48f)),
                roofRailPoints = null,
                spareTireCenter = null,
                rollBarPoints = emptyList()
            )
        }

        VehicleBodyStyle.CROSSOVER -> {
            val rearWC = Offset(rx(0.225f), ry(0.79f))
            val frontWC = Offset(rx(0.775f), ry(0.79f))
            val wheelR = carH * 0.21f
            val body = Path().apply {
                moveTo(rx(0.045f), ry(0.74f))
                cubicTo(rx(0.032f), ry(0.62f), rx(0.038f), ry(0.49f), rx(0.068f), ry(0.41f))
                lineTo(rx(0.12f), ry(0.24f))
                lineTo(rx(0.145f), ry(0.20f))
                cubicTo(rx(0.28f), ry(0.135f), rx(0.44f), ry(0.125f), rx(0.56f), ry(0.165f))
                cubicTo(rx(0.62f), ry(0.21f), rx(0.675f), ry(0.295f), rx(0.725f), ry(0.375f))
                cubicTo(rx(0.82f), ry(0.39f), rx(0.91f), ry(0.425f), rx(0.952f), ry(0.495f))
                cubicTo(rx(0.975f), ry(0.58f), rx(0.965f), ry(0.70f), rx(0.915f), ry(0.76f))
                lineTo(rx(0.882f), ry(0.78f))
                cubicTo(rx(0.872f), ry(0.575f), rx(0.682f), ry(0.575f), rx(0.672f), ry(0.795f))
                lineTo(rx(0.328f), ry(0.795f))
                cubicTo(rx(0.318f), ry(0.575f), rx(0.128f), ry(0.575f), rx(0.118f), ry(0.775f))
                close()
            }
            val gloss = Path().apply {
                moveTo(rx(0.20f), ry(0.17f))
                cubicTo(rx(0.32f), ry(0.135f), rx(0.45f), ry(0.135f), rx(0.55f), ry(0.175f))
                lineTo(rx(0.535f), ry(0.195f))
                cubicTo(rx(0.44f), ry(0.16f), rx(0.32f), ry(0.16f), rx(0.19f), ry(0.195f))
                close()
            }
            val glass = Path().apply {
                moveTo(rx(0.175f), ry(0.365f))
                lineTo(rx(0.215f), ry(0.20f))
                cubicTo(rx(0.33f), ry(0.165f), rx(0.45f), ry(0.165f), rx(0.545f), ry(0.205f))
                lineTo(rx(0.678f), ry(0.375f))
                cubicTo(rx(0.52f), ry(0.39f), rx(0.33f), ry(0.39f), rx(0.175f), ry(0.365f))
                close()
            }
            val trim = Path().apply {
                moveTo(rx(0.325f), ry(0.745f))
                lineTo(rx(0.675f), ry(0.745f))
                lineTo(rx(0.675f), ry(0.802f))
                lineTo(rx(0.325f), ry(0.802f))
                close()
            }
            val spoiler = if (signature.hasRearSpoiler) {
                Path().apply {
                    moveTo(rx(0.145f), ry(0.20f))
                    lineTo(rx(0.082f), ry(0.185f))
                    lineTo(rx(0.098f), ry(0.24f))
                    lineTo(rx(0.14f), ry(0.24f))
                    close()
                }
            } else null

            VehicleSilhouetteGeometry(
                signature = signature,
                bodyPath = body,
                cabinGlossPath = gloss,
                glassPath = glass,
                lowerTrimPath = trim,
                rearCladdingPath = buildArchCladdingPath(rearWC, wheelR),
                frontCladdingPath = buildArchCladdingPath(frontWC, wheelR),
                spoilerPath = spoiler,
                grilleRectTopLeft = Offset(rx(0.928f), ry(0.58f)),
                grilleSize = Size(carW * 0.036f, carH * 0.12f),
                rearWheelCenter = rearWC,
                frontWheelCenter = frontWC,
                wheelRadius = wheelR,
                headlightPos = Offset(rx(0.922f), ry(0.50f)),
                taillightPos = Offset(rx(0.068f), ry(0.45f)),
                pillarLines = listOf(Offset(rx(0.435f), ry(0.168f)) to Offset(rx(0.44f), ry(0.388f))),
                doorSeamLines = listOf(Offset(rx(0.445f), ry(0.395f)) to Offset(rx(0.445f), ry(0.745f))),
                handlePositions = listOf(Offset(rx(0.33f), ry(0.46f)), Offset(rx(0.56f), ry(0.465f))),
                mirrorPos = Offset(rx(0.64f), ry(0.385f)),
                shoulderLineStart = Offset(rx(0.10f), ry(0.42f)),
                shoulderLineEnd = Offset(rx(0.88f), ry(0.45f)),
                roofRailPoints = Offset(rx(0.22f), ry(0.135f)) to Offset(rx(0.52f), ry(0.142f)),
                spareTireCenter = null,
                rollBarPoints = emptyList()
            )
        }
    }
}

private fun DrawScope.drawDetailedAlloyWheel(
    center: Offset,
    radius: Float,
    rotationDeg: Float,
    caliperAccent: Color,
    rimColor: Color
) {
    // Outer tire rubber + sidewall groove + cartoon rim outline
    drawCircle(color = Color(0xFF0A0D12), radius = radius, center = center)
    drawCircle(
        color = Color(0xFF222B38),
        radius = radius * 0.89f,
        center = center,
        style = Stroke(width = (radius * 0.08f).coerceAtLeast(1.5f))
    )

    // Brake disc rotor & colored caliper behind spokes
    val rimR = radius * 0.67f
    drawCircle(color = Color(0xFF293241), radius = rimR * 0.78f, center = center)
    drawCircle(
        color = Color(0xFF475569).copy(alpha = 0.55f),
        radius = rimR * 0.62f,
        center = center,
        style = Stroke(width = (radius * 0.04f).coerceAtLeast(1f))
    )
    drawArc(
        color = caliperAccent.copy(alpha = 0.82f),
        startAngle = 15f,
        sweepAngle = 55f,
        useCenter = false,
        topLeft = Offset(center.x - rimR * 0.64f, center.y - rimR * 0.64f),
        size = Size(rimR * 1.28f, rimR * 1.28f),
        style = Stroke(width = (radius * 0.14f).coerceAtLeast(2f), cap = StrokeCap.Round)
    )

    // Machined metallic rim lip
    drawCircle(
        color = rimColor,
        radius = rimR,
        center = center,
        style = Stroke(width = (radius * 0.095f).coerceAtLeast(1.8f))
    )

    // 5-split-spoke rotating alloy design
    withTransform({ rotate(degrees = rotationDeg, pivot = center) }) {
        for (i in 0 until 5) {
            val baseAngle = i * 72.0
            for (offsetDeg in listOf(-7.5, 7.5)) {
                val rad = (baseAngle + offsetDeg) * (PI / 180.0)
                val cosA = cos(rad).toFloat()
                val sinA = sin(rad).toFloat()
                drawLine(
                    color = rimColor.copy(alpha = 0.94f),
                    start = Offset(center.x + rimR * 0.24f * cosA, center.y + rimR * 0.24f * sinA),
                    end = Offset(center.x + rimR * 0.93f * cosA, center.y + rimR * 0.93f * sinA),
                    strokeWidth = (radius * 0.068f).coerceAtLeast(1.4f),
                    cap = StrokeCap.Round
                )
            }
        }
    }

    // Center hub cap
    drawCircle(color = Color(0xFF0F172A), radius = rimR * 0.24f, center = center)
    drawCircle(
        color = rimColor.copy(alpha = 0.7f),
        radius = rimR * 0.24f,
        center = center,
        style = Stroke(width = (radius * 0.03f).coerceAtLeast(1f))
    )
}
