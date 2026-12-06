package com.example.ui.screens

import android.media.AudioManager
import android.media.ToneGenerator
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CallEnd
import androidx.compose.material.icons.rounded.Dialpad
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ActiveInAppCallState
import com.example.data.model.InAppCallRecord
import com.example.data.model.InAppPhoneContact
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.EmeraldEco
import com.example.ui.theme.LocalCockpitLookSpec
import com.example.ui.theme.LocalCockpitViewportSpec
import com.example.ui.theme.OryntiqDisplayFontFamily
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val DIAL_PAD_ROWS = listOf(
    listOf("1" to "", "2" to "ABC", "3" to "DEF"),
    listOf("4" to "GHI", "5" to "JKL", "6" to "MNO"),
    listOf("7" to "PQRS", "8" to "TUV", "9" to "WXYZ"),
    listOf("*" to "", "0" to "+", "#" to "")
)

@Composable
fun PhoneDialerScreen(
    contacts: List<InAppPhoneContact>,
    recentCalls: List<InAppCallRecord>,
    activeCall: ActiveInAppCallState,
    onPlaceCall: (displayName: String, number: String) -> Unit,
    onEndCall: () -> Unit,
    onToggleMute: () -> Unit,
    onToggleSpeaker: () -> Unit,
    onAddContact: (name: String, number: String, role: String) -> Unit,
    modifier: Modifier = Modifier
) {
    var dialedDigits by remember { mutableStateOf("") }
    var rightTab by remember { mutableIntStateOf(0) } // 0 = Speed Dial Contacts, 1 = Recent Calls
    var showAddContactDialog by remember { mutableStateOf(false) }

    val toneGenerator = remember {
        runCatching { ToneGenerator(AudioManager.STREAM_DTMF, 65) }.getOrNull()
    }
    DisposableEffect(toneGenerator) {
        onDispose { runCatching { toneGenerator?.release() } }
    }

    val playDigitTone: (String) -> Unit = { d ->
        val tone = when (d) {
            "0" -> ToneGenerator.TONE_DTMF_0
            "1" -> ToneGenerator.TONE_DTMF_1
            "2" -> ToneGenerator.TONE_DTMF_2
            "3" -> ToneGenerator.TONE_DTMF_3
            "4" -> ToneGenerator.TONE_DTMF_4
            "5" -> ToneGenerator.TONE_DTMF_5
            "6" -> ToneGenerator.TONE_DTMF_6
            "7" -> ToneGenerator.TONE_DTMF_7
            "8" -> ToneGenerator.TONE_DTMF_8
            "9" -> ToneGenerator.TONE_DTMF_9
            "*" -> ToneGenerator.TONE_DTMF_S
            "#" -> ToneGenerator.TONE_DTMF_P
            else -> ToneGenerator.TONE_DTMF_0
        }
        runCatching { toneGenerator?.startTone(tone, 90) }
    }

    val viewport = LocalCockpitViewportSpec.current
    val lookSpec = LocalCockpitLookSpec.current

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .testTag("in_app_phone_screen")
    ) {
        if (viewport.isLandscapeSplit) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = viewport.horizontalPadding, vertical = if (viewport.isTightHeight) 4.dp else 8.dp),
                horizontalArrangement = Arrangement.spacedBy(viewport.panelSpacing)
            ) {
                // Left Pane: Dialer / Active Call Console
                Box(
                    modifier = Modifier
                        .weight(0.46f)
                        .fillMaxHeight()
                ) {
                    if (activeCall.isInCall) {
                        ActiveInAppCallCard(
                            activeCall = activeCall,
                            onToggleMute = onToggleMute,
                            onToggleSpeaker = onToggleSpeaker,
                            onEndCall = onEndCall,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        DialPadCard(
                            digits = dialedDigits,
                            compact = viewport.isTightHeight,
                            onDigitPress = { digit ->
                                playDigitTone(digit)
                                if (dialedDigits.length < 18) dialedDigits += digit
                            },
                            onBackspace = {
                                if (dialedDigits.isNotEmpty()) dialedDigits = dialedDigits.dropLast(1)
                            },
                            onClear = { dialedDigits = "" },
                            onCall = {
                                val target = dialedDigits.trim()
                                if (target.isNotEmpty()) {
                                    val match = contacts.firstOrNull { it.number == target }
                                    onPlaceCall(match?.name ?: target, target)
                                }
                            },
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }

                // Right Pane: Speed Dial & Call Log
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                    shape = RoundedCornerShape(lookSpec.cardCornerRadius),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = lookSpec.cardBorderAlpha)),
                    modifier = Modifier
                        .weight(0.54f)
                        .fillMaxHeight()
                ) {
                    ContactsAndHistoryPane(
                        contacts = contacts,
                        recentCalls = recentCalls,
                        selectedTab = rightTab,
                        onSelectTab = { rightTab = it },
                        onCallContact = { name, number -> onPlaceCall(name, number) },
                        onOpenAddContact = { showAddContactDialog = true },
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    if (activeCall.isInCall) {
                        ActiveInAppCallCard(
                            activeCall = activeCall,
                            onToggleMute = onToggleMute,
                            onToggleSpeaker = onToggleSpeaker,
                            onEndCall = onEndCall,
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else {
                        DialPadCard(
                            digits = dialedDigits,
                            compact = true,
                            onDigitPress = { digit ->
                                playDigitTone(digit)
                                if (dialedDigits.length < 18) dialedDigits += digit
                            },
                            onBackspace = {
                                if (dialedDigits.isNotEmpty()) dialedDigits = dialedDigits.dropLast(1)
                            },
                            onClear = { dialedDigits = "" },
                            onCall = {
                                val target = dialedDigits.trim()
                                if (target.isNotEmpty()) {
                                    val match = contacts.firstOrNull { it.number == target }
                                    onPlaceCall(match?.name ?: target, target)
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "QUICK CONTACTS",
                            fontFamily = OryntiqDisplayFontFamily,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                        FilledTonalButton(onClick = { showAddContactDialog = true }) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Add")
                        }
                    }
                }
                items(contacts, key = { it.id }) { contact ->
                    PhoneContactRow(
                        contact = contact,
                        onCall = { onPlaceCall(contact.name, contact.number) }
                    )
                }
            }
        }
    }

    if (showAddContactDialog) {
        AddPhoneContactDialog(
            onDismiss = { showAddContactDialog = false },
            onSave = { name, number, role ->
                showAddContactDialog = false
                onAddContact(name, number, role)
            }
        )
    }
}

@Composable
private fun DialPadCard(
    digits: String,
    compact: Boolean,
    onDigitPress: (String) -> Unit,
    onBackspace: () -> Unit,
    onClear: () -> Unit,
    onCall: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lookSpec = LocalCockpitLookSpec.current
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        shape = RoundedCornerShape(lookSpec.cardCornerRadius),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = lookSpec.cardBorderAlpha)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(if (compact) 10.dp else 14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Rounded.Dialpad, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                    Text(
                        text = "IN-CAR PHONE DIALER",
                        fontFamily = OryntiqDisplayFontFamily,
                        fontSize = 11.sp,
                        letterSpacing = 1.2.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                if (digits.isNotEmpty()) {
                    TextButton(onClick = onClear) { Text("Clear") }
                }
            }

            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = if (compact) 8.dp else 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = digits.ifEmpty { "Enter phone number" },
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (digits.isEmpty()) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                        else MaterialTheme.colorScheme.tertiary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("phone_dialed_number_text")
                    )
                    IconButton(
                        onClick = onBackspace,
                        enabled = digits.isNotEmpty(),
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Backspace, contentDescription = "Delete Digit")
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(if (compact) 5.dp else 8.dp)) {
                DIAL_PAD_ROWS.forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        row.forEach { (digit, letters) ->
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(if (compact) 44.dp else 52.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { onDigitPress(digit) }
                                    .testTag("dial_key_$digit")
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxSize(),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        text = digit,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    if (letters.isNotEmpty() && !compact) {
                                        Text(
                                            text = letters,
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Button(
                onClick = onCall,
                enabled = digits.isNotBlank(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = EmeraldEco,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (compact) 46.dp else 52.dp)
                    .testTag("phone_dial_button")
            ) {
                Icon(Icons.Rounded.Call, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Call Inside ORYNTIQ", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun ActiveInAppCallCard(
    activeCall: ActiveInAppCallState,
    onToggleMute: () -> Unit,
    onToggleSpeaker: () -> Unit,
    onEndCall: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lookSpec = LocalCockpitLookSpec.current
    val mins = activeCall.durationSeconds / 60
    val secs = activeCall.durationSeconds % 60
    val timerText = String.format(Locale.US, "%02d:%02d", mins, secs)

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        shape = RoundedCornerShape(lookSpec.cardCornerRadius),
        border = BorderStroke(1.5.dp, EmeraldEco.copy(alpha = 0.72f)),
        modifier = modifier.testTag("in_app_active_call_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = activeCall.statusLabel.uppercase(),
                fontFamily = OryntiqDisplayFontFamily,
                fontSize = 11.sp,
                letterSpacing = 1.4.sp,
                color = EmeraldEco
            )

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = CircleShape,
                    border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary),
                    modifier = Modifier.size(72.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Rounded.Person,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(36.dp)
                        )
                    }
                }
                Text(
                    text = activeCall.displayName,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${activeCall.number}  •  $timerText",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.tertiary
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                FilledTonalButton(
                    onClick = onToggleMute,
                    modifier = Modifier.height(50.dp)
                ) {
                    Icon(
                        if (activeCall.isMuted) Icons.Rounded.MicOff else Icons.Rounded.Mic,
                        contentDescription = null
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(if (activeCall.isMuted) "Muted" else "Mute")
                }
                FilledTonalButton(
                    onClick = onToggleSpeaker,
                    modifier = Modifier.height(50.dp)
                ) {
                    Icon(
                        if (activeCall.isSpeakerOn) Icons.AutoMirrored.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
                        contentDescription = null
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(if (activeCall.isSpeakerOn) "Car Audio" else "Handset")
                }
            }

            Button(
                onClick = onEndCall,
                colors = ButtonDefaults.buttonColors(
                    containerColor = CrimsonAlert,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("phone_end_call_button")
            ) {
                Icon(Icons.Rounded.CallEnd, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("End Call", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun ContactsAndHistoryPane(
    contacts: List<InAppPhoneContact>,
    recentCalls: List<InAppCallRecord>,
    selectedTab: Int,
    onSelectTab: (Int) -> Unit,
    onCallContact: (String, String) -> Unit,
    onOpenAddContact: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                    color = if (selectedTab == 0) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(
                        1.dp,
                        if (selectedTab == 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.28f)
                    ),
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable { onSelectTab(0) }
                        .minimumInteractiveComponentSize()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Rounded.Phone, contentDescription = null, modifier = Modifier.size(15.dp), tint = MaterialTheme.colorScheme.primary)
                        Text("Speed Dial (${contacts.size})", style = MaterialTheme.typography.labelLarge)
                    }
                }
                Surface(
                    color = if (selectedTab == 1) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(
                        1.dp,
                        if (selectedTab == 1) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.28f)
                    ),
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable { onSelectTab(1) }
                        .minimumInteractiveComponentSize()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Rounded.History, contentDescription = null, modifier = Modifier.size(15.dp), tint = MaterialTheme.colorScheme.primary)
                        Text("Recents (${recentCalls.size})", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            FilledTonalButton(
                onClick = onOpenAddContact,
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                modifier = Modifier.height(38.dp)
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Add Contact", modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Add")
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (selectedTab == 0) {
                items(contacts, key = { it.id }) { contact ->
                    PhoneContactRow(
                        contact = contact,
                        onCall = { onCallContact(contact.name, contact.number) }
                    )
                }
            } else {
                items(recentCalls, key = { it.id }) { call ->
                    RecentCallRow(
                        record = call,
                        onCall = { onCallContact(call.displayName, call.number) }
                    )
                }
            }
        }
    }
}

@Composable
private fun PhoneContactRow(
    contact: InAppPhoneContact,
    onCall: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onCall)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = CircleShape,
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.Person, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(contact.name, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    text = "${contact.role} • ${contact.number}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
            Surface(
                color = EmeraldEco.copy(alpha = 0.16f),
                shape = CircleShape,
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.Call, contentDescription = "Call ${contact.name}", tint = EmeraldEco, modifier = Modifier.size(20.dp))
                }
            }
        }
    }
}

@Composable
private fun RecentCallRow(
    record: InAppCallRecord,
    onCall: () -> Unit
) {
    val timeLabel = remember(record.timestampMillis) {
        SimpleDateFormat("MMM d • HH:mm", Locale.ENGLISH).format(Date(record.timestampMillis))
    }
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onCall)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(Icons.Rounded.Call, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Column(modifier = Modifier.weight(1f)) {
                Text(record.displayName, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    text = "${record.number} • $timeLabel",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
            Text("Redial", style = MaterialTheme.typography.labelLarge, color = EmeraldEco)
        }
    }
}

@Composable
private fun AddPhoneContactDialog(
    onDismiss: () -> Unit,
    onSave: (String, String, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var number by remember { mutableStateOf("") }
    var role by remember { mutableStateOf("Speed Dial") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Speed Dial Contact") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(40) },
                    label = { Text("Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = number,
                    onValueChange = { number = it.take(20) },
                    label = { Text("Phone Number") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = role,
                    onValueChange = { role = it.take(24) },
                    label = { Text("Label (e.g. Home, Roadside)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank() && number.isNotBlank()) {
                        onSave(name.trim(), number.trim(), role.ifBlank { "Speed Dial" })
                    }
                }
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
