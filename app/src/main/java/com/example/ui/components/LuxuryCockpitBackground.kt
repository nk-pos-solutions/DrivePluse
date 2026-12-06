package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.data.model.CockpitLook
import com.example.data.model.TimeOfDayPhase
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChampagneGoldLight
import com.example.ui.theme.CockpitBackgroundStyle
import com.example.ui.theme.HorizonSapphire
import com.example.ui.theme.LocalCockpitLookSpec
import com.example.ui.theme.ObsidianDeep
import com.example.ui.theme.SportCrimson

/**
 * Multi-layered luxury theme-reactive automotive cockpit background.
 * Blends time-of-day photography with theme-engineered radial studio lighting,
 * glass horizon blooms, subtle motorsport textures, and fine champagne-gold detailing.
 */
@Composable
fun LuxuryCockpitBackground(
    look: CockpitLook,
    darkTheme: Boolean,
    timePhase: TimeOfDayPhase,
    @DrawableRes wallpaperRes: Int?,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lookSpec = LocalCockpitLookSpec.current
    val bgColor = MaterialTheme.colorScheme.background
    val primaryColor = MaterialTheme.colorScheme.primary
    val surfaceColor = MaterialTheme.colorScheme.surface

    val wallpaperOpacity = when (lookSpec.backgroundStyle) {
        CockpitBackgroundStyle.SKYLINE_ATMOSPHERIC -> if (darkTheme) 0.92f else 0.88f
        CockpitBackgroundStyle.SPORT_PERFORMANCE -> if (darkTheme) 0.48f else 0.34f
        CockpitBackgroundStyle.CLASSIC_GALLERY -> if (darkTheme) 0.28f else 0.20f
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(bgColor)
            .testTag("luxury_cockpit_background")
    ) {
        if (wallpaperRes != null) {
            AsyncImage(
                model = remember(wallpaperRes) {
                    ImageRequest.Builder(context)
                        .data(wallpaperRes)
                        .size(1280, 720)
                        .allowRgb565(true)
                        .crossfade(250)
                        .build()
                },
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alpha = wallpaperOpacity,
                modifier = Modifier.fillMaxSize()
            )
        }

        Spacer(
            modifier = Modifier
                .fillMaxSize()
                .drawWithCache {
                    val w = size.width
                    val h = size.height
                    val cx = w * 0.5f
                    val cy = h * 0.45f

                    val verticalScrim = when (lookSpec.backgroundStyle) {
                        CockpitBackgroundStyle.SKYLINE_ATMOSPHERIC -> {
                            if (!darkTheme) {
                                val topTint = when (timePhase) {
                                    TimeOfDayPhase.MORNING -> Color(0xFFF6F1E6).copy(alpha = 0.42f)
                                    TimeOfDayPhase.AFTERNOON -> Color(0xFFF3F4F6).copy(alpha = 0.34f)
                                    TimeOfDayPhase.EVENING -> Color(0xFFEDE4DA).copy(alpha = 0.46f)
                                    TimeOfDayPhase.NIGHT -> bgColor.copy(alpha = 0.48f)
                                }
                                Brush.verticalGradient(
                                    colors = listOf(
                                        topTint,
                                        bgColor.copy(alpha = 0.22f),
                                        bgColor.copy(alpha = 0.48f)
                                    )
                                )
                            } else {
                                val topTint = when (timePhase) {
                                    TimeOfDayPhase.MORNING -> Color(0xFF1C2736).copy(alpha = 0.48f)
                                    TimeOfDayPhase.AFTERNOON -> Color(0xFF19222C).copy(alpha = 0.44f)
                                    TimeOfDayPhase.EVENING -> Color(0xFF261829).copy(alpha = 0.54f)
                                    TimeOfDayPhase.NIGHT -> ObsidianDeep.copy(alpha = 0.58f)
                                }
                                Brush.verticalGradient(
                                    colors = listOf(
                                        topTint,
                                        bgColor.copy(alpha = 0.30f),
                                        bgColor.copy(alpha = 0.72f)
                                    )
                                )
                            }
                        }
                        CockpitBackgroundStyle.SPORT_PERFORMANCE -> {
                            if (!darkTheme) {
                                Brush.verticalGradient(
                                    colors = listOf(
                                        bgColor.copy(alpha = 0.78f),
                                        bgColor.copy(alpha = 0.60f),
                                        Color(0xFFD5D9E0).copy(alpha = 0.76f)
                                    )
                                )
                            } else {
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color(0xFF150C11).copy(alpha = 0.78f),
                                        bgColor.copy(alpha = 0.62f),
                                        ObsidianDeep.copy(alpha = 0.88f)
                                    )
                                )
                            }
                        }
                        CockpitBackgroundStyle.CLASSIC_GALLERY -> {
                            if (!darkTheme) {
                                Brush.verticalGradient(
                                    colors = listOf(
                                        bgColor.copy(alpha = 0.84f),
                                        bgColor.copy(alpha = 0.72f),
                                        bgColor.copy(alpha = 0.88f)
                                    )
                                )
                            } else {
                                Brush.verticalGradient(
                                    colors = listOf(
                                        bgColor.copy(alpha = 0.82f),
                                        bgColor.copy(alpha = 0.68f),
                                        ObsidianDeep.copy(alpha = 0.90f)
                                    )
                                )
                            }
                        }
                    }

                    val centerBloom = when (lookSpec.backgroundStyle) {
                        CockpitBackgroundStyle.SKYLINE_ATMOSPHERIC -> Brush.radialGradient(
                            colors = listOf(
                                ChampagneGoldLight.copy(alpha = if (darkTheme) 0.14f else 0.18f),
                                HorizonSapphire.copy(alpha = if (darkTheme) 0.09f else 0.06f),
                                Color.Transparent
                            ),
                            center = Offset(cx, h * 0.24f),
                            radius = maxOf(w, h) * 0.62f
                        )
                        CockpitBackgroundStyle.SPORT_PERFORMANCE -> Brush.radialGradient(
                            colors = listOf(
                                ChampagneGold.copy(alpha = if (darkTheme) 0.12f else 0.08f),
                                SportCrimson.copy(alpha = if (darkTheme) 0.10f else 0.05f),
                                Color.Transparent
                            ),
                            center = Offset(cx, cy),
                            radius = maxOf(w, h) * 0.56f
                        )
                        CockpitBackgroundStyle.CLASSIC_GALLERY -> Brush.radialGradient(
                            colors = listOf(
                                (if (darkTheme) surfaceColor else Color.White).copy(alpha = if (darkTheme) 0.28f else 0.42f),
                                ChampagneGold.copy(alpha = if (darkTheme) 0.04f else 0.05f),
                                Color.Transparent
                            ),
                            center = Offset(cx, cy),
                            radius = maxOf(w, h) * 0.66f
                        )
                    }

                    val edgeVignette = Brush.radialGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.Transparent,
                            (if (darkTheme) Color.Black else Color(0xFFCBD0D8)).copy(
                                alpha = when (look) {
                                    CockpitLook.SPORT -> if (darkTheme) 0.45f else 0.22f
                                    CockpitLook.SKYLINE -> if (darkTheme) 0.34f else 0.12f
                                    CockpitLook.CLASSIC -> if (darkTheme) 0.30f else 0.08f
                                }
                            )
                        ),
                        center = Offset(cx, h * 0.5f),
                        radius = maxOf(w, h) * 0.85f
                    )

                    val hairlineBorderStroke = Stroke(width = 1.dp.toPx())
                    val horizonHairlineBrush = Brush.horizontalGradient(
                        colors = listOf(
                            Color.Transparent,
                            primaryColor.copy(alpha = if (look == CockpitLook.SPORT) 0.32f else 0.22f),
                            if (look == CockpitLook.SPORT) SportCrimson.copy(alpha = 0.28f) else ChampagneGoldLight.copy(alpha = 0.28f),
                            primaryColor.copy(alpha = if (look == CockpitLook.SPORT) 0.32f else 0.22f),
                            Color.Transparent
                        )
                    )

                    onDrawBehind {
                        drawRect(brush = verticalScrim)
                        drawRect(brush = centerBloom)

                        when (lookSpec.backgroundStyle) {
                            CockpitBackgroundStyle.SKYLINE_ATMOSPHERIC -> {
                                // Subtle illuminated architectural horizon sheen
                                drawLine(
                                    brush = horizonHairlineBrush,
                                    start = Offset(w * 0.08f, h * 0.135f),
                                    end = Offset(w * 0.92f, h * 0.135f),
                                    strokeWidth = 1.dp.toPx()
                                )
                            }
                            CockpitBackgroundStyle.SPORT_PERFORMANCE -> {
                                // Subtle diagonal carbon-graphite precision ribs
                                val stripeTint = if (darkTheme) {
                                    Color.White.copy(alpha = 0.025f)
                                } else {
                                    Color.Black.copy(alpha = 0.028f)
                                }
                                val step = 28.dp.toPx()
                                val span = w + h
                                var x = -h
                                while (x < span) {
                                    drawLine(
                                        color = stripeTint,
                                        start = Offset(x, h),
                                        end = Offset(x + h * 0.58f, 0f),
                                        strokeWidth = 1.dp.toPx()
                                    )
                                    x += step
                                }
                                drawLine(
                                    brush = horizonHairlineBrush,
                                    start = Offset(w * 0.12f, h * 0.14f),
                                    end = Offset(w * 0.88f, h * 0.14f),
                                    strokeWidth = 1.4.dp.toPx()
                                )
                            }
                            CockpitBackgroundStyle.CLASSIC_GALLERY -> {
                                // Gallery-grade architectural fine champagne-gold perimeter framing
                                val inset = 10.dp.toPx()
                                drawRoundRect(
                                    color = primaryColor.copy(alpha = if (darkTheme) 0.18f else 0.15f),
                                    topLeft = Offset(inset, inset),
                                    size = Size(w - inset * 2f, h - inset * 2f),
                                    cornerRadius = CornerRadius(24.dp.toPx(), 24.dp.toPx()),
                                    style = hairlineBorderStroke
                                )
                            }
                        }

                        drawRect(brush = edgeVignette)
                    }
                }
        )
    }
}
