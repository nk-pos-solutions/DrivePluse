package com.example.system

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import com.example.data.model.InAppPortalService
import java.util.Locale

sealed interface ParsedVoiceCommand {
    data object CheckTirePressure : ParsedVoiceCommand
    data object NavigateHome : ParsedVoiceCommand
    data class NavigatePlace(val destinationQuery: String) : ParsedVoiceCommand
    data class FindNearby(val amenityType: String, val label: String) : ParsedVoiceCommand
    data object ClearNavigation : ParsedVoiceCommand
    data object CheckFuelOrRange : ParsedVoiceCommand
    data object StartTrip : ParsedVoiceCommand
    data object PauseTrip : ParsedVoiceCommand
    data object ResumeTrip : ParsedVoiceCommand
    data object FinishTrip : ParsedVoiceCommand
    data class PlayMedia(val query: String, val service: InAppPortalService) : ParsedVoiceCommand
    data object PlayRadio : ParsedVoiceCommand
    data object ToggleMediaPlayPause : ParsedVoiceCommand
    data object NextTrack : ParsedVoiceCommand
    data object PrevTrack : ParsedVoiceCommand
    data class CallTarget(val target: String) : ParsedVoiceCommand
    data class OpenTab(val routeName: String) : ParsedVoiceCommand
    data class SetDarkMode(val dark: Boolean) : ParsedVoiceCommand
    data object ToggleCustomizeLayout : ParsedVoiceCommand
    data class SetTemperature(val degreesCelsius: Float) : ParsedVoiceCommand
    data class SetSeatHeating(val level: Int) : ParsedVoiceCommand
    data class SetAcPower(val on: Boolean) : ParsedVoiceCommand
    data object ToggleDefrost : ParsedVoiceCommand
    data class Unknown(val rawText: String) : ParsedVoiceCommand
}

object VoiceCommandParser {

    fun parse(utterance: String): ParsedVoiceCommand {
        val raw = utterance.trim()
        val lower = raw.lowercase(Locale.ENGLISH)
            .replace("hey oryntiq", "")
            .replace("oryntiq", "")
            .replace("okay", "")
            .replace("please", "")
            .trim()

        if (lower.isEmpty()) return ParsedVoiceCommand.Unknown(raw)

        // 1. Tire Pressure / TPMS telemetry check
        if (("tire" in lower || "tyre" in lower || "tpms" in lower) &&
            ("pressure" in lower || "check" in lower || "status" in lower || "psi" in lower)
        ) {
            return ParsedVoiceCommand.CheckTirePressure
        }

        // 2. Navigation commands
        if (lower.contains("clear route") ||
            lower.contains("cancel route") ||
            lower.contains("cancel navigation") ||
            lower.contains("stop navigation")
        ) {
            return ParsedVoiceCommand.ClearNavigation
        }

        if ((lower.contains("home") && (lower.contains("navigat") || lower.contains("route") || lower.contains("go") || lower.contains("drive") || lower.contains("take me")))
        ) {
            return ParsedVoiceCommand.NavigateHome
        }

        if (lower.contains("fuel") || lower.contains("petrol") || lower.contains("gas station")) {
            if (lower.contains("find") || lower.contains("near") || lower.contains("navigate") || lower.contains("search")) {
                return ParsedVoiceCommand.FindNearby("fuel", "Fuel Station")
            }
            if (lower.contains("check") || lower.contains("level") || lower.contains("range") || lower.contains("how much")) {
                return ParsedVoiceCommand.CheckFuelOrRange
            }
        }

        if (lower.contains("charger") || lower.contains("charging station") || lower.contains("ev charge")) {
            return ParsedVoiceCommand.FindNearby("charging_station", "EV Charger")
        }

        if (lower.contains("parking")) {
            return ParsedVoiceCommand.FindNearby("parking", "Parking")
        }

        val navPrefixes = listOf(
            "set navigation to ",
            "navigate to ",
            "directions to ",
            "route to ",
            "drive to ",
            "go to ",
            "take me to "
        )
        for (prefix in navPrefixes) {
            val idx = lower.indexOf(prefix)
            if (idx >= 0) {
                val place = raw.substring(raw.lowercase(Locale.ENGLISH).indexOf(prefix) + prefix.length).trim()
                if (place.equals("home", ignoreCase = true)) {
                    return ParsedVoiceCommand.NavigateHome
                }
                if (place.isNotBlank()) {
                    return ParsedVoiceCommand.NavigatePlace(place)
                }
            }
        }

        // 3. Fuel & Battery Range inquiry
        if (lower.contains("battery") || lower.contains("range") || lower.contains("fuel level")) {
            return ParsedVoiceCommand.CheckFuelOrRange
        }

        // 4. Trip controls
        if ("start trip" in lower || "begin trip" in lower || "record trip" in lower) {
            return ParsedVoiceCommand.StartTrip
        }
        if ("pause trip" in lower) {
            return ParsedVoiceCommand.PauseTrip
        }
        if ("resume trip" in lower) {
            return ParsedVoiceCommand.ResumeTrip
        }
        if ("stop trip" in lower || "finish trip" in lower || "save trip" in lower || "end trip" in lower) {
            return ParsedVoiceCommand.FinishTrip
        }

        // 5. Media & Music inside the app
        if ("next song" in lower || "next track" in lower || "skip song" in lower || "skip track" in lower) {
            return ParsedVoiceCommand.NextTrack
        }
        if ("previous song" in lower || "previous track" in lower || "last track" in lower) {
            return ParsedVoiceCommand.PrevTrack
        }
        if ("pause music" in lower || "stop music" in lower || "resume music" in lower || lower == "play music") {
            return ParsedVoiceCommand.ToggleMediaPlayPause
        }
        if ("radio" in lower) {
            return ParsedVoiceCommand.PlayRadio
        }

        val detectedService = when {
            "youtube music" in lower || "yt music" in lower -> InAppPortalService.YOUTUBE_MUSIC
            "youtube" in lower -> InAppPortalService.YOUTUBE
            "spotify" in lower -> InAppPortalService.SPOTIFY
            "apple music" in lower -> InAppPortalService.APPLE_MUSIC
            "soundcloud" in lower -> InAppPortalService.SOUNDCLOUD
            else -> null
        }
        if (detectedService != null) {
            val extractedQuery = lower
                .replace("open youtube music", "")
                .replace("open yt music", "")
                .replace("open youtube", "")
                .replace("open spotify", "")
                .replace("open apple music", "")
                .replace("open soundcloud", "")
                .replace("on youtube music", "")
                .replace("on yt music", "")
                .replace("on youtube", "")
                .replace("on spotify", "")
                .replace("on apple music", "")
                .replace("on soundcloud", "")
                .replace("play", "")
                .replace("search", "")
                .trim()
            return ParsedVoiceCommand.PlayMedia(extractedQuery, detectedService)
        }

        // 6. Phone dialer inside the app
        val callPrefixes = listOf("call ", "dial ", "phone ")
        for (prefix in callPrefixes) {
            if (lower.startsWith(prefix)) {
                val target = raw.drop(raw.lowercase(Locale.ENGLISH).indexOf(prefix) + prefix.length).trim()
                if (target.isNotBlank()) {
                    return ParsedVoiceCommand.CallTarget(target)
                }
            }
        }

        // 7. Layout customization, theme & tab routing
        if ("customize" in lower || "rearrange" in lower || "reorder" in lower || "edit dashboard" in lower) {
            return ParsedVoiceCommand.ToggleCustomizeLayout
        }
        if ("night mode" in lower || "dark mode" in lower) {
            return ParsedVoiceCommand.SetDarkMode(true)
        }
        if ("day mode" in lower || "light mode" in lower) {
            return ParsedVoiceCommand.SetDarkMode(false)
        }
        if ("open settings" in lower || "open garage" in lower) {
            return ParsedVoiceCommand.OpenTab("settings")
        }
        if ("open trips" in lower || "trip history" in lower || "drive history" in lower) {
            return ParsedVoiceCommand.OpenTab("trips")
        }
        if ("open fuel" in lower || "fuel tracker" in lower) {
            return ParsedVoiceCommand.OpenTab("fuel")
        }
        if ("open phone" in lower || "open dialer" in lower || "phone pad" in lower) {
            return ParsedVoiceCommand.OpenTab("phone")
        }
        if ("open media" in lower || "open music" in lower) {
            return ParsedVoiceCommand.OpenTab("media")
        }
        if ("open map" in lower || "open navigation" in lower) {
            return ParsedVoiceCommand.OpenTab("navigation")
        }
        if ("open climate" in lower || "climate control" in lower || "open ac" in lower) {
            return ParsedVoiceCommand.OpenTab("climate")
        }
        if ("open home" in lower || "go dashboard" in lower || lower == "dashboard") {
            return ParsedVoiceCommand.OpenTab("home")
        }

        // 8. Climate & Seat Heating commands
        if ("seat heating" in lower || "warm seat" in lower || "seat warmer" in lower || "heat seat" in lower) {
            val level = when {
                "high" in lower || "max" in lower || "level 3" in lower || " 3" in lower -> 3
                "low" in lower || "level 1" in lower || " 1" in lower -> 1
                "off" in lower || "stop" in lower || " 0" in lower -> 0
                else -> 2
            }
            return ParsedVoiceCommand.SetSeatHeating(level)
        }
        if ("defrost" in lower || "windshield defrost" in lower) {
            return ParsedVoiceCommand.ToggleDefrost
        }
        if ("turn on ac" in lower || "ac on" in lower || "air conditioning on" in lower) {
            return ParsedVoiceCommand.SetAcPower(true)
        }
        if ("turn off ac" in lower || "ac off" in lower || "air conditioning off" in lower) {
            return ParsedVoiceCommand.SetAcPower(false)
        }
        if ("temperature" in lower || "temp" in lower || "cabin temp" in lower || "degrees" in lower) {
            val digits = Regex("\\b(\\d{2}(?:\\.\\d)?)\\b").find(lower)?.groupValues?.getOrNull(1)?.toFloatOrNull()
            if (digits != null && digits in 16.0f..30.0f) {
                return ParsedVoiceCommand.SetTemperature(digits)
            }
        }

        return ParsedVoiceCommand.Unknown(raw)
    }
}

class VoiceRecognizerController(
    context: Context,
    private val onPartialResult: (String) -> Unit,
    private val onRmsChanged: (Float) -> Unit,
    private val onFinalResult: (String) -> Unit,
    private val onError: (String) -> Unit
) {
    private val appContext = context.applicationContext
    private var speechRecognizer: SpeechRecognizer? = null
    private var tts: TextToSpeech? = null
    private var ttsReady = false

    init {
        runCatching {
            tts = TextToSpeech(appContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    tts?.language = Locale.ENGLISH
                    ttsReady = true
                }
            }
        }
    }

    fun isSpeechRecognitionAvailable(): Boolean {
        return runCatching {
            SpeechRecognizer.isRecognitionAvailable(appContext)
        }.getOrDefault(false)
    }

    fun startListening() {
        stopListening()
        if (!isSpeechRecognitionAvailable()) {
            onError("On-device voice recognition service unavailable — tap a quick voice command below.")
            return
        }
        try {
            val recognizer = SpeechRecognizer.createSpeechRecognizer(appContext)
            speechRecognizer = recognizer
            recognizer.setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) = Unit
                override fun onBeginningOfSpeech() = Unit
                override fun onRmsChanged(rmsdB: Float) {
                    onRmsChanged(rmsdB)
                }

                override fun onBufferReceived(buffer: ByteArray?) = Unit
                override fun onEndOfSpeech() = Unit
                override fun onError(error: Int) {
                    val msg = when (error) {
                        SpeechRecognizer.ERROR_AUDIO -> "Microphone audio error."
                        SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Microphone permission required."
                        SpeechRecognizer.ERROR_NETWORK,
                        SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "Voice network timeout."
                        SpeechRecognizer.ERROR_NO_MATCH -> "Didn't catch that. Try again or tap a command."
                        SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "Listening timed out. Speak clearly."
                        else -> "Voice recognizer unavailable ($error)."
                    }
                    onError(msg)
                }

                override fun onResults(results: Bundle?) {
                    val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    val top = matches?.firstOrNull()?.trim().orEmpty()
                    if (top.isNotEmpty()) {
                        onFinalResult(top)
                    } else {
                        onError("No speech recognized. Try again or tap a quick command.")
                    }
                }

                override fun onPartialResults(partialResults: Bundle?) {
                    val matches = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    val partial = matches?.firstOrNull()?.trim().orEmpty()
                    if (partial.isNotEmpty()) {
                        onPartialResult(partial)
                    }
                }

                override fun onEvent(eventType: Int, params: Bundle?) = Unit
            })

            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(
                    RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                    RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
                )
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
            }
            recognizer.startListening(intent)
        } catch (_: Exception) {
            onError("Could not start microphone recognition on this device.")
        }
    }

    fun stopListening() {
        runCatching {
            speechRecognizer?.stopListening()
            speechRecognizer?.destroy()
        }
        speechRecognizer = null
    }

    fun speak(message: String) {
        if (!ttsReady) return
        runCatching {
            tts?.speak(message, TextToSpeech.QUEUE_FLUSH, null, "oryntiq_voice_resp")
        }
    }

    fun release() {
        stopListening()
        runCatching {
            tts?.stop()
            tts?.shutdown()
        }
        tts = null
        ttsReady = false
    }
}
