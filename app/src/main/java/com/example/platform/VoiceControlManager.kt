package com.example.platform

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import androidx.core.content.ContextCompat
import com.example.model.VoiceRecognitionStatus
import com.example.model.VoiceState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.Locale

class VoiceControlManager(
    private val context: Context,
    private val onTranscriptReady: (String) -> Unit
) {
    private val mainHandler = Handler(Looper.getMainLooper())
    private var speechRecognizer: SpeechRecognizer? = null
    private var textToSpeech: TextToSpeech? = null
    private var ttsReady = false

    private val _state = MutableStateFlow(VoiceState())
    val state: StateFlow<VoiceState> = _state.asStateFlow()

    init {
        refreshCapabilityState()
        initTts()
    }

    fun refreshCapabilityState() {
        val available = SpeechRecognizer.isRecognitionAvailable(context)
        val hasPerm = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED

        _state.update { current ->
            val nextStatus = when {
                !available -> VoiceRecognitionStatus.UNAVAILABLE
                !hasPerm -> VoiceRecognitionStatus.PERMISSION_REQUIRED
                current.status == VoiceRecognitionStatus.LISTENING -> VoiceRecognitionStatus.LISTENING
                else -> VoiceRecognitionStatus.IDLE
            }
            current.copy(
                isSpeechServiceAvailable = available,
                hasMicPermission = hasPerm,
                status = nextStatus,
                errorMessage = when {
                    !available -> "Speech recognition service is unavailable on this device. Use the command console or tap commands directly."
                    !hasPerm -> "Microphone permission is required for hands-free voice control."
                    else -> current.errorMessage
                }
            )
        }
    }

    private fun initTts() {
        textToSpeech = TextToSpeech(context.applicationContext) { status ->
            ttsReady = (status == TextToSpeech.SUCCESS)
            if (ttsReady) {
                textToSpeech?.language = Locale.US
            }
        }
    }

    fun startListening(languageTag: String) {
        refreshCapabilityState()
        val snapshot = _state.value
        if (!snapshot.isSpeechServiceAvailable) {
            _state.update {
                it.copy(
                    status = VoiceRecognitionStatus.UNAVAILABLE,
                    errorMessage = "Speech recognition service is not installed or enabled on this device."
                )
            }
            return
        }
        if (!snapshot.hasMicPermission) {
            _state.update {
                it.copy(
                    status = VoiceRecognitionStatus.PERMISSION_REQUIRED,
                    errorMessage = "Please grant microphone permission to use voice commands."
                )
            }
            return
        }

        mainHandler.post {
            try {
                speechRecognizer?.destroy()
                val recognizer = SpeechRecognizer.createSpeechRecognizer(context)
                speechRecognizer = recognizer
                recognizer.setRecognitionListener(createListener())

                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                    putExtra(
                        RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                        RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
                    )
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, languageTag)
                    putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                    putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
                }

                _state.update {
                    it.copy(
                        status = VoiceRecognitionStatus.LISTENING,
                        partialTranscript = "",
                        errorMessage = null
                    )
                }
                recognizer.startListening(intent)
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        status = VoiceRecognitionStatus.ERROR,
                        errorMessage = "Failed to start microphone listener: ${e.message ?: "Unknown error"}"
                    )
                }
            }
        }
    }

    fun stopListening() {
        mainHandler.post {
            runCatching { speechRecognizer?.stopListening() }
            _state.update {
                if (it.status == VoiceRecognitionStatus.LISTENING) {
                    it.copy(status = VoiceRecognitionStatus.IDLE, rmsDb = 0f)
                } else {
                    it
                }
            }
        }
    }

    fun recordCommandResult(
        detectedCommand: String,
        executionResult: String,
        spokenFeedback: String?,
        voiceResponsesEnabled: Boolean,
        languageTag: String,
        isError: Boolean = false
    ) {
        _state.update {
            it.copy(
                status = if (isError) VoiceRecognitionStatus.ERROR else VoiceRecognitionStatus.IDLE,
                rmsDb = 0f,
                partialTranscript = "",
                lastDetectedCommand = detectedCommand,
                lastExecutionResult = executionResult,
                lastSpokenFeedback = if (voiceResponsesEnabled && !spokenFeedback.isNullOrBlank()) spokenFeedback else "",
                errorMessage = if (isError) executionResult else null
            )
        }
        if (voiceResponsesEnabled && !spokenFeedback.isNullOrBlank()) {
            speak(spokenFeedback, languageTag)
        }
    }

    fun speak(text: String, languageTag: String) {
        if (!ttsReady) return
        mainHandler.post {
            runCatching {
                val locale = Locale.forLanguageTag(languageTag)
                textToSpeech?.language = locale
                textToSpeech?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "sonic_${System.currentTimeMillis()}")
            }
        }
    }

    private fun createListener() = object : RecognitionListener {
        override fun onReadyForSpeech(params: Bundle?) {
            _state.update {
                it.copy(status = VoiceRecognitionStatus.LISTENING, errorMessage = null)
            }
        }

        override fun onBeginningOfSpeech() {}

        override fun onRmsChanged(rmsdB: Float) {
            _state.update { it.copy(rmsDb = rmsdB.coerceAtLeast(0f)) }
        }

        override fun onBufferReceived(buffer: ByteArray?) {}

        override fun onEndOfSpeech() {
            _state.update {
                it.copy(status = VoiceRecognitionStatus.PROCESSING, rmsDb = 0f)
            }
        }

        override fun onError(error: Int) {
            val message = when (error) {
                SpeechRecognizer.ERROR_AUDIO -> "Audio recording error on microphone."
                SpeechRecognizer.ERROR_CLIENT -> "Speech client stopped before finishing."
                SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Microphone permission was denied."
                SpeechRecognizer.ERROR_NETWORK -> "Network error while recognizing speech."
                SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "Speech recognition network request timed out."
                SpeechRecognizer.ERROR_NO_MATCH -> "No matching speech detected. Try speaking clearly closer to the mic."
                SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "Speech recognizer is busy. Wait a moment and try again."
                SpeechRecognizer.ERROR_SERVER -> "Speech recognition server returned an error."
                SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "No speech heard before timeout."
                else -> "Voice recognition failed (code $error)."
            }
            _state.update {
                it.copy(
                    status = VoiceRecognitionStatus.ERROR,
                    rmsDb = 0f,
                    partialTranscript = "",
                    errorMessage = message
                )
            }
        }

        override fun onResults(results: Bundle?) {
            val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
            val best = matches?.firstOrNull()?.trim().orEmpty()
            if (best.isEmpty()) {
                _state.update {
                    it.copy(
                        status = VoiceRecognitionStatus.ERROR,
                        rmsDb = 0f,
                        errorMessage = "Did not catch any words. Please try again."
                    )
                }
            } else {
                onTranscriptReady(best)
            }
        }

        override fun onPartialResults(partialResults: Bundle?) {
            val partial = partialResults
                ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                ?.firstOrNull()
                ?.trim()
                .orEmpty()
            if (partial.isNotEmpty()) {
                _state.update { it.copy(partialTranscript = partial) }
            }
        }

        override fun onEvent(eventType: Int, params: Bundle?) {}
    }

    fun release() {
        mainHandler.post {
            runCatching { speechRecognizer?.destroy() }
            speechRecognizer = null
        }
        runCatching {
            textToSpeech?.stop()
            textToSpeech?.shutdown()
        }
        textToSpeech = null
    }
}
