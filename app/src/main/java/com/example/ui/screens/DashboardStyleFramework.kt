package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.model.CockpitStyle
import com.example.data.model.DashboardCardType
import com.example.ui.theme.CockpitViewportSpec
import com.example.ui.theme.cockpitSharedBounds

object CockpitStylePartitions {
    const val SIDE_PARTITION_WEIGHT = 0.285f
    const val CENTER_PARTITION_WEIGHT = 0.43f
}

data class CockpitHomeModules(
    val telemetryTile: @Composable (borderless: Boolean, isLandscapeSplit: Boolean, modifier: Modifier) -> Unit,
    val navigationTile: @Composable (modifier: Modifier) -> Unit,
    val musicTile: @Composable (
        fillContainerHeight: Boolean,
        spaciousVerticalLayout: Boolean,
        classicCockpitMode: Boolean,
        modifier: Modifier
    ) -> Unit,
    val weatherTile: @Composable (
        fillContainerHeight: Boolean,
        borderless: Boolean,
        spaciousVerticalLayout: Boolean,
        modifier: Modifier
    ) -> Unit,
    val vehicleStageTile: @Composable (compact: Boolean, modifier: Modifier) -> Unit,
    val classicSlotCard: @Composable (
        cardType: DashboardCardType,
        slotIndex: Int,
        isWideHeroSlot: Boolean,
        modifier: Modifier
    ) -> Unit,
    val activeRouteBanner: (@Composable (Modifier) -> Unit)? = null,
    val quickAccessOverlay: @Composable (showCustomizeButton: Boolean, modifier: Modifier) -> Unit
)

/**
 * Dynamic 4-Style Cockpit Home Reconstruction Host.
 * Smoothly reconstructs telemetry, seamless navigation, media, weather, and vehicle showcase
 * partitions according to the active CockpitStyle while leaving Top Bar & Menu unchanged.
 */
@Composable
fun CockpitHomeStyleHost(
    style: CockpitStyle,
    viewport: CockpitViewportSpec,
    workingCardOrder: List<DashboardCardType>,
    horizontalGap: Dp,
    verticalGap: Dp,
    tightStage: Boolean,
    modules: CockpitHomeModules,
    modifier: Modifier = Modifier
) {
    AnimatedContent(
        targetState = style,
        transitionSpec = {
            (fadeIn(animationSpec = tween(240)) +
                scaleIn(initialScale = 0.985f, animationSpec = tween(240))) togetherWith
                fadeOut(animationSpec = tween(180))
        },
        label = "cockpit_style_framework",
        modifier = modifier
    ) { activeStyle ->
        when (activeStyle) {
            CockpitStyle.DYNAMIC -> DynamicCockpitLayout(
                viewport = viewport,
                horizontalGap = horizontalGap,
                verticalGap = verticalGap,
                modules = modules,
                modifier = Modifier.fillMaxSize()
            )
            CockpitStyle.PREMIUM -> PremiumCockpitLayout(
                viewport = viewport,
                horizontalGap = horizontalGap,
                verticalGap = verticalGap,
                tightStage = tightStage,
                modules = modules,
                modifier = Modifier.fillMaxSize()
            )
            CockpitStyle.CALM -> CalmCockpitLayout(
                viewport = viewport,
                horizontalGap = horizontalGap,
                modules = modules,
                modifier = Modifier.fillMaxSize()
            )
            CockpitStyle.CLASSIC -> ClassicCockpitLayout(
                viewport = viewport,
                workingCardOrder = workingCardOrder,
                horizontalGap = horizontalGap,
                verticalGap = verticalGap,
                tightStage = tightStage,
                modules = modules,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Composable
private fun DynamicCockpitLayout(
    viewport: CockpitViewportSpec,
    horizontalGap: Dp,
    verticalGap: Dp,
    modules: CockpitHomeModules,
    modifier: Modifier = Modifier
) {
    if (viewport.isLandscapeSplit) {
        Row(
            modifier = modifier.testTag("dashboard_style_dynamic"),
            horizontalArrangement = Arrangement.spacedBy(horizontalGap)
        ) {
            // 1st partition (Left - equal to right): Telemetry
            modules.telemetryTile(
                false,
                true,
                Modifier
                    .weight(CockpitStylePartitions.SIDE_PARTITION_WEIGHT)
                    .fillMaxHeight()
                    .testTag("dashboard_telemetry_tile")
            )

            // 2nd partition (Middle - slightly wider): Borderless Seamless Navigation Card
            modules.navigationTile(
                Modifier
                    .weight(CockpitStylePartitions.CENTER_PARTITION_WEIGHT)
                    .fillMaxHeight()
            )

            // 3rd partition (Right - equal to left): 1. Music Control, 2. Weather, 3. Vehicle Render
            Box(
                modifier = Modifier
                    .weight(CockpitStylePartitions.SIDE_PARTITION_WEIGHT)
                    .fillMaxHeight()
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(verticalGap)
                ) {
                    modules.musicTile(
                        true,
                        false,
                        false,
                        Modifier
                            .weight(0.29f)
                            .fillMaxWidth()
                    )
                    modules.weatherTile(
                        true,
                        false,
                        false,
                        Modifier
                            .weight(0.29f)
                            .fillMaxWidth()
                    )
                    Box(
                        modifier = Modifier
                            .weight(0.42f)
                            .fillMaxWidth()
                            .cockpitSharedBounds("shared_vehicle_profile_card")
                            .testTag("dashboard_vehicle_tile")
                    ) {
                        modules.vehicleStageTile(true, Modifier.fillMaxSize())
                    }
                }
                modules.quickAccessOverlay(
                    false,
                    Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 2.dp, bottom = 0.dp)
                )
            }
        }
    } else {
        Column(
            modifier = modifier.testTag("dashboard_style_dynamic"),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            modules.telemetryTile(
                false,
                false,
                Modifier
                    .weight(0.31f)
                    .fillMaxWidth()
                    .testTag("dashboard_telemetry_tile")
            )
            modules.navigationTile(
                Modifier
                    .weight(0.39f)
                    .fillMaxWidth()
            )
            Box(
                modifier = Modifier
                    .weight(0.30f)
                    .fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .weight(0.54f)
                            .fillMaxHeight(),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        modules.musicTile(
                            true,
                            false,
                            false,
                            Modifier
                                .weight(1f)
                                .fillMaxWidth()
                        )
                        modules.weatherTile(
                            true,
                            false,
                            false,
                            Modifier
                                .weight(1f)
                                .fillMaxWidth()
                        )
                    }
                    Box(
                        modifier = Modifier
                            .weight(0.46f)
                            .fillMaxHeight()
                            .testTag("dashboard_vehicle_tile")
                    ) {
                        modules.vehicleStageTile(true, Modifier.fillMaxSize())
                    }
                }
                modules.quickAccessOverlay(
                    false,
                    Modifier.align(Alignment.BottomEnd)
                )
            }
        }
    }
}

@Composable
private fun PremiumCockpitLayout(
    viewport: CockpitViewportSpec,
    horizontalGap: Dp,
    verticalGap: Dp,
    tightStage: Boolean,
    modules: CockpitHomeModules,
    modifier: Modifier = Modifier
) {
    if (viewport.isLandscapeSplit) {
        Row(
            modifier = modifier.testTag("dashboard_style_premium"),
            horizontalArrangement = Arrangement.spacedBy(horizontalGap)
        ) {
            // 1st partition (Left - equal to right): Top = Borderless Weather, Bottom = Music Control
            Column(
                modifier = Modifier
                    .weight(CockpitStylePartitions.SIDE_PARTITION_WEIGHT)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(verticalGap)
            ) {
                modules.weatherTile(
                    true,
                    true,
                    false,
                    Modifier
                        .weight(0.48f)
                        .fillMaxWidth()
                )
                modules.musicTile(
                    true,
                    false,
                    false,
                    Modifier
                        .weight(0.52f)
                        .fillMaxWidth()
                )
            }

            // 2nd partition (Middle - slightly wider): Borderless Telemetry (Seamless)
            modules.telemetryTile(
                true,
                true,
                Modifier
                    .weight(CockpitStylePartitions.CENTER_PARTITION_WEIGHT)
                    .fillMaxHeight()
                    .testTag("dashboard_telemetry_tile")
            )

            // 3rd partition (Right - equal to left): Vehicle Render
            Box(
                modifier = Modifier
                    .weight(CockpitStylePartitions.SIDE_PARTITION_WEIGHT)
                    .fillMaxHeight()
                    .cockpitSharedBounds("shared_vehicle_profile_card")
                    .testTag("dashboard_vehicle_tile")
            ) {
                modules.vehicleStageTile(
                    tightStage || viewport.isTightHeight || viewport.isCompactWidth,
                    Modifier.fillMaxSize()
                )
                modules.quickAccessOverlay(
                    false,
                    Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 2.dp, bottom = 0.dp)
                )
            }
        }
    } else {
        Column(
            modifier = modifier.testTag("dashboard_style_premium"),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier
                    .weight(CockpitStylePartitions.SIDE_PARTITION_WEIGHT)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                modules.weatherTile(
                    true,
                    true,
                    false,
                    Modifier
                        .weight(0.46f)
                        .fillMaxHeight()
                )
                modules.musicTile(
                    true,
                    false,
                    false,
                    Modifier
                        .weight(0.54f)
                        .fillMaxHeight()
                )
            }
            modules.telemetryTile(
                true,
                true,
                Modifier
                    .weight(CockpitStylePartitions.CENTER_PARTITION_WEIGHT)
                    .fillMaxWidth()
                    .testTag("dashboard_telemetry_tile")
            )
            Box(
                modifier = Modifier
                    .weight(CockpitStylePartitions.SIDE_PARTITION_WEIGHT)
                    .fillMaxWidth()
                    .testTag("dashboard_vehicle_tile")
            ) {
                modules.vehicleStageTile(true, Modifier.fillMaxSize())
                modules.quickAccessOverlay(
                    false,
                    Modifier.align(Alignment.BottomEnd)
                )
            }
        }
    }
}

@Composable
private fun CalmCockpitLayout(
    viewport: CockpitViewportSpec,
    horizontalGap: Dp,
    modules: CockpitHomeModules,
    modifier: Modifier = Modifier
) {
    if (viewport.isLandscapeSplit) {
        Row(
            modifier = modifier.testTag("dashboard_style_calm"),
            horizontalArrangement = Arrangement.spacedBy(horizontalGap)
        ) {
            // 1st partition (Left - equal to right): Music Control
            modules.musicTile(
                true,
                true,
                false,
                Modifier
                    .weight(CockpitStylePartitions.SIDE_PARTITION_WEIGHT)
                    .fillMaxHeight()
            )

            // 2nd partition (Middle - slightly wider): Borderless Seamless Navigation Card
            modules.navigationTile(
                Modifier
                    .weight(CockpitStylePartitions.CENTER_PARTITION_WEIGHT)
                    .fillMaxHeight()
            )

            // 3rd partition (Right - equal to left): Borderless Seamless Weather Card
            Box(
                modifier = Modifier
                    .weight(CockpitStylePartitions.SIDE_PARTITION_WEIGHT)
                    .fillMaxHeight()
            ) {
                modules.weatherTile(
                    true,
                    true,
                    true,
                    Modifier.fillMaxSize()
                )
                modules.quickAccessOverlay(
                    false,
                    Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 2.dp, bottom = 0.dp)
                )
            }
        }
    } else {
        Column(
            modifier = modifier.testTag("dashboard_style_calm"),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            modules.musicTile(
                true,
                false,
                false,
                Modifier
                    .weight(CockpitStylePartitions.SIDE_PARTITION_WEIGHT)
                    .fillMaxWidth()
            )
            modules.navigationTile(
                Modifier
                    .weight(CockpitStylePartitions.CENTER_PARTITION_WEIGHT)
                    .fillMaxWidth()
            )
            Box(
                modifier = Modifier
                    .weight(CockpitStylePartitions.SIDE_PARTITION_WEIGHT)
                    .fillMaxWidth()
            ) {
                modules.weatherTile(
                    true,
                    true,
                    false,
                    Modifier.fillMaxSize()
                )
                modules.quickAccessOverlay(
                    false,
                    Modifier.align(Alignment.BottomEnd)
                )
            }
        }
    }
}

@Composable
private fun ClassicCockpitLayout(
    viewport: CockpitViewportSpec,
    workingCardOrder: List<DashboardCardType>,
    horizontalGap: Dp,
    verticalGap: Dp,
    tightStage: Boolean,
    modules: CockpitHomeModules,
    modifier: Modifier = Modifier
) {
    val rightWeight = (1f - viewport.speedPaneWeight).coerceAtLeast(0.45f)
    if (viewport.isLandscapeSplit) {
        Row(
            modifier = modifier.testTag("dashboard_style_classic"),
            horizontalArrangement = Arrangement.spacedBy(horizontalGap)
        ) {
            modules.classicSlotCard(
                workingCardOrder[0],
                0,
                true,
                Modifier
                    .weight(viewport.speedPaneWeight)
                    .fillMaxHeight()
            )

            Box(
                modifier = Modifier
                    .weight(rightWeight)
                    .fillMaxHeight()
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(verticalGap)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(horizontalGap)
                    ) {
                        modules.musicTile(
                            false,
                            false,
                            true,
                            Modifier
                                .weight(0.55f)
                                .graphicsLayer { }
                        )
                        modules.classicSlotCard(
                            workingCardOrder[1],
                            1,
                            false,
                            Modifier
                                .weight(0.45f)
                                .height(viewport.heroCardHeight)
                        )
                    }

                    modules.activeRouteBanner?.invoke(Modifier.fillMaxWidth())

                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(if (viewport.isCompactWidth) 6.dp else 8.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        modules.classicSlotCard(
                            workingCardOrder[2],
                            2,
                            false,
                            Modifier
                                .weight(if (workingCardOrder[2] == DashboardCardType.FUEL) 0.28f else 0.34f)
                                .fillMaxHeight()
                                .padding(top = 2.dp)
                        )

                        Box(
                            modifier = Modifier
                                .weight(if (workingCardOrder[2] == DashboardCardType.FUEL) 0.72f else 0.66f)
                                .fillMaxHeight()
                                .cockpitSharedBounds("shared_vehicle_profile_card")
                                .testTag("dashboard_vehicle_tile")
                        ) {
                            modules.vehicleStageTile(
                                tightStage || viewport.isTightHeight || viewport.isCompactWidth,
                                Modifier.fillMaxSize()
                            )
                        }
                    }
                }

                modules.quickAccessOverlay(
                    true,
                    Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 2.dp, bottom = 0.dp)
                )
            }
        }
    } else {
        Column(
            modifier = modifier.testTag("dashboard_style_classic"),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            modules.classicSlotCard(
                workingCardOrder[0],
                0,
                false,
                Modifier
                    .weight(0.36f)
                    .fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                modules.musicTile(
                    false,
                    false,
                    true,
                    Modifier
                        .weight(0.56f)
                        .graphicsLayer { }
                )
                modules.classicSlotCard(
                    workingCardOrder[1],
                    1,
                    false,
                    Modifier
                        .weight(0.44f)
                        .height(viewport.heroCardHeight)
                )
            }

            modules.activeRouteBanner?.invoke(Modifier.fillMaxWidth())

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    modules.classicSlotCard(
                        workingCardOrder[2],
                        2,
                        false,
                        Modifier
                            .fillMaxWidth(if (workingCardOrder[2] == DashboardCardType.FUEL) 0.62f else 1f)
                            .height(90.dp)
                    )

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .cockpitSharedBounds("shared_vehicle_profile_card")
                            .testTag("dashboard_vehicle_tile")
                    ) {
                        modules.vehicleStageTile(true, Modifier.fillMaxSize())
                    }
                }

                modules.quickAccessOverlay(
                    true,
                    Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 2.dp, bottom = 0.dp)
                )
            }
        }
    }
}
