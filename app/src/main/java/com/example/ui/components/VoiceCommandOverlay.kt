package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicNone
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.VoiceCommandUiState
import com.example.data.model.VoiceListeningState
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChampagneGoldLight
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.EmeraldEco
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.OryntiqDisplayFontFamily
import kotlin.math.abs
import kotlin.math.sin

private val QUICK_VOICE_PROMPTS = listOf(
    "Check tire pressure",
    "Set navigation to home",
    "Check fuel range",
    "Find nearby fuel station",
    "Open Spotify",
    "Play radio",
    "Start trip",
    "Customize dashboard"
)

@Composable
fun VoiceCommandOverlay(
    voiceState: VoiceCommandUiState,
    hasAudioPermission: Boolean,
    onStartListening: () -> Unit,
    onStopListening: () -> Unit,
    onSubmitCommandText: (String) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = voiceState.isOpen,
        enter = fadeIn(tween(180)) + scaleIn(initialScale = 0.94f, animationSpec = tween(220)),
        exit = fadeOut(tween(150)) + scaleOut(targetScale = 0.96f, animationSpec = tween(150)),
        modifier = modifier.fillMaxSize()
    ) {
        var typedCommand by remember { mutableStateOf("") }
        val scrimInteraction = remember { MutableInteractionSource() }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ObsidianBlack.copy(alpha = 0.72f))
                .clickable(
                    interactionSource = scrimInteraction,
                    indication = null,
                    onClick = onDismiss
                )
                .testTag("voice_command_overlay"),
            contentAlignment = Alignment.Center
        ) {
            val cardInteraction = remember { MutableInteractionSource() }
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(
                    width = 1.5.dp,
                    brush = Brush.linearGradient(
                        listOf(
                            ChampagneGold.copy(alpha = 0.78f),
                            ChampagneGoldLight.copy(alpha = 0.45f),
                            ChampagneGold.copy(alpha = 0.78f)
                        )
                    )
                ),
                shadowElevation = 18.dp,
                modifier = Modifier
                    .fillMaxWidth(0.92f)
                    .widthIn(max = 620.dp)
                    .clickable(
                        interactionSource = cardInteraction,
                        indication = null,
                        onClick = {}
                    )
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = CircleShape,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                                modifier = Modifier.size(38.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.GraphicEq,
                                        contentDescription = "Voice Assistant",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Column {
                                Text(
                                    text = "ORYNTIQ VOICE CONTROL",
                                    fontFamily = OryntiqDisplayFontFamily,
                                    fontSize = 12.sp,
                                    letterSpacing = 1.6.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = when (voiceState.state) {
                                        VoiceListeningState.LISTENING -> "Listening… Speak a cockpit command"
                                        VoiceListeningState.PROCESSING -> "Executing voice command…"
                                        VoiceListeningState.RESPONDING -> "Telemetry updated"
                                        VoiceListeningState.ERROR -> "Ready — Speak or tap a phrase below"
                                        VoiceListeningState.IDLE -> if (hasAudioPermission) "Tap mic or say a phrase" else "Tap mic to enable microphone"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("voice_overlay_close_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Close Voice Control",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // Waveform + Live Mic Pill
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(
                            1.dp,
                            when (voiceState.state) {
                                VoiceListeningState.LISTENING -> MaterialTheme.colorScheme.primary.copy(alpha = 0.72f)
                                VoiceListeningState.RESPONDING -> EmeraldEco.copy(alpha = 0.65f)
                                else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.28f)
                            }
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Surface(
                                color = if (voiceState.state == VoiceListeningState.LISTENING) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.primaryContainer
                                },
                                shape = CircleShape,
                                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary),
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(CircleShape)
                                    .clickable {
                                        if (voiceState.state == VoiceListeningState.LISTENING) {
                                            onStopListening()
                                        } else {
                                            onStartListening()
                                        }
                                    }
                                    .testTag("voice_mic_listen_button")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = if (voiceState.state == VoiceListeningState.LISTENING) {
                                            Icons.Rounded.Mic
                                        } else {
                                            Icons.Rounded.MicNone
                                        },
                                        contentDescription = if (voiceState.state == VoiceListeningState.LISTENING) {
                                            "Stop Listening"
                                        } else {
                                            "Start Voice Listening"
                                        },
                                        tint = if (voiceState.state == VoiceListeningState.LISTENING) {
                                            MaterialTheme.colorScheme.onPrimary
                                        } else {
                                            MaterialTheme.colorScheme.primary
                                        },
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                            }

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                VoiceWaveformVisualizer(
                                    isActive = voiceState.state == VoiceListeningState.LISTENING,
                                    rmsDb = voiceState.rmsDb,
                                    accentColor = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(26.dp)
                                )
                                val mainDisplayText = when {
                                    voiceState.responseText.isNotBlank() && voiceState.state == VoiceListeningState.RESPONDING ->
                                        voiceState.responseText
                                    voiceState.partialTranscript.isNotBlank() ->
                                        "\"${voiceState.partialTranscript}\""
                                    voiceState.finalTranscript.isNotBlank() ->
                                        "\"${voiceState.finalTranscript}\""
                                    !voiceState.errorMessage.isNullOrBlank() ->
                                        voiceState.errorMessage
                                    else -> "Try: \"Check tire pressure\" or \"Set navigation to home\""
                                }
                                Text(
                                    text = mainDisplayText,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = when {
                                        voiceState.state == VoiceListeningState.RESPONDING -> MaterialTheme.colorScheme.tertiary
                                        !voiceState.errorMessage.isNullOrBlank() && voiceState.state == VoiceListeningState.ERROR -> CrimsonAlert
                                        else -> MaterialTheme.colorScheme.onSurface
                                    },
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.testTag("voice_status_response_text")
                                )
                            }
                        }
                    }

                    // One-Tap Voice Command Phrases
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        QUICK_VOICE_PROMPTS.forEach { phrase ->
                            AssistChip(
                                onClick = { onSubmitCommandText(phrase) },
                                label = {
                                    Text(
                                        text = phrase,
                                        style = MaterialTheme.typography.labelMedium,
                                        maxLines = 1
                                    )
                                },
                                colors = AssistChipDefaults.assistChipColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                    labelColor = MaterialTheme.colorScheme.onSurface
                                ),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                                modifier = Modifier.testTag("voice_chip_${phrase.lowercase().replace(" ", "_")}")
                            )
                        }
                    }

                    // Hands-On Fallback Phrase Entry
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = typedCommand,
                            onValueChange = { typedCommand = it.take(120) },
                            placeholder = { Text("Speak above or enter phrase (e.g. Check tire pressure)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                            keyboardActions = KeyboardActions(
                                onSend = {
                                    if (typedCommand.isNotBlank()) {
                                        val cmd = typedCommand
                                        typedCommand = ""
                                        onSubmitCommandText(cmd)
                                    }
                                }
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("voice_command_text_input")
                        )
                        Button(
                            onClick = {
                                if (typedCommand.isNotBlank()) {
                                    val cmd = typedCommand
                                    typedCommand = ""
                                    onSubmitCommandText(cmd)
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .height(52.dp)
                                .testTag("voice_command_send_button")
                        ) {
                            Icon(Icons.Rounded.Send, contentDescription = "Execute Voice Command", modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Run")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VoiceWaveformVisualizer(
    isActive: Boolean,
    rmsDb: Float,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "voice_wave_anim")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (Math.PI * 2.0).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "voice_wave_phase"
    )

    val ampFactor = if (isActive) ((rmsDb + 2f) / 12f).coerceIn(0.28f, 1.0f) else 0.14f

    Canvas(modifier = modifier) {
        val barCount = 24
        val gap = size.width / (barCount * 2f)
        val barWidth = (size.width - gap * (barCount - 1)) / barCount
        val midY = size.height / 2f

        for (i in 0 until barCount) {
            val wave = abs(sin(phase + i * 0.45f))
            val envelope = 1f - abs((i - barCount / 2f) / (barCount / 2f)) * 0.45f
            val h = (size.height * (0.18f + 0.80f * wave * ampFactor) * envelope)
                .coerceIn(3f, size.height)
            val x = i * (barWidth + gap)
            drawRoundRect(
                color = accentColor.copy(alpha = if (isActive) 0.90f else 0.35f),
                topLeft = Offset(x, midY - h / 2f),
                size = Size(barWidth, h),
                cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
            )
        }
    }
}
