package com.afridi.feature.voiceagent

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.core.content.ContextCompat

class VoiceManager private constructor(
    private val context: Context
) {
    private var speechRecognizer: SpeechRecognizer? = null
    private var textToSpeech: TextToSpeech? = null
    private var isListening = false

    private var onResult: ((String) -> Unit)? = null
    private var onError: ((String) -> Unit)? = null
    private var onListeningChanged: ((Boolean) -> Unit)? = null
    private var onSpeakingChanged: ((Boolean) -> Unit)? = null
    private var ttsInitCallback: ((Boolean) -> Unit)? = null

    companion object {
        @Volatile private var instance: VoiceManager? = null

        fun init(context: Context): VoiceManager {
            return instance ?: synchronized(this) {
                instance ?: VoiceManager(context.applicationContext).also { instance = it }
            }
        }

        fun get(): VoiceManager? = instance
    }

    fun setCallbacks(
        onResult: ((String) -> Unit)? = null,
        onError: ((String) -> Unit)? = null,
        onListeningChanged: ((Boolean) -> Unit)? = null,
        onSpeakingChanged: ((Boolean) -> Unit)? = null
    ) {
        this.onResult = onResult
        this.onError = onError
        this.onListeningChanged = onListeningChanged
        this.onSpeakingChanged = onSpeakingChanged
    }

    fun initializeTts(callback: (Boolean) -> Unit) {
        this.ttsInitCallback = callback
        textToSpeech = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                setupTtsListener()
            }
            ttsInitCallback?.invoke(status == TextToSpeech.SUCCESS)
            ttsInitCallback = null
        }
    }

    private fun setupTtsListener() {
        textToSpeech?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
                onSpeakingChanged?.invoke(true)
            }

            override fun onDone(utteranceId: String?) {
                onSpeakingChanged?.invoke(false)
            }

            override fun onError(utteranceId: String?) {
                onSpeakingChanged?.invoke(false)
            }
        })
    }

    fun isSpeechRecognitionAvailable(): Boolean {
        return SpeechRecognizer.isRecognitionAvailable(context)
    }

    fun startListening(language: String = "en-US") {
        if (isListening) return

        speechRecognizer = SpeechRecognizer.createSpeechRecognizer(context)
        speechRecognizer?.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                isListening = true
                onListeningChanged?.invoke(true)
            }

            override fun onBeginningOfSpeech() {}

            override fun onRmsChanged(rmsdB: Float) {}

            override fun onBufferReceived(buffer: ByteArray?) {}

            override fun onEndOfSpeech() {
                isListening = false
                onListeningChanged?.invoke(false)
            }

            override fun onError(error: Int) {
                isListening = false
                speechRecognizer?.destroy()
                speechRecognizer = null
                onListeningChanged?.invoke(false)
                val errorMsg = when (error) {
                    SpeechRecognizer.ERROR_AUDIO -> "Audio recording error"
                    SpeechRecognizer.ERROR_CLIENT -> "Client error"
                    SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Microphone permission required"
                    SpeechRecognizer.ERROR_NO_MATCH -> "No speech recognized"
                    SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "No speech detected"
                    SpeechRecognizer.ERROR_SERVER -> "Server error"
                    SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "Recognizer busy"
                    SpeechRecognizer.ERROR_NETWORK -> "Network error"
                    SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "Network timeout"
                    else -> "Unknown error ($error)"
                }
                onError?.invoke(errorMsg)
            }

            override fun onEvent(eventType: Int, params: Bundle?) {}

            override fun onPartialResults(results: Bundle?) {
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                if (matches != null && matches.isNotEmpty()) {
                    onResult?.invoke(matches[0])
                }
            }

            override fun onResults(results: Bundle?) {
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                if (matches != null && matches.isNotEmpty()) {
                    onResult?.invoke(matches[0])
                }
                isListening = false
                speechRecognizer?.destroy()
                speechRecognizer = null
                onListeningChanged?.invoke(false)
            }
        })

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, language)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 5)
        }
        speechRecognizer?.startListening(intent)
    }

    fun stopListening() {
        speechRecognizer?.stopListening()
        speechRecognizer?.cancel()
        speechRecognizer?.destroy()
        speechRecognizer = null
        isListening = false
        onListeningChanged?.invoke(false)
    }

    fun speak(text: String, language: String = "en-US") {
        textToSpeech?.let { tts ->
            val locale = java.util.Locale.forLanguageTag(language)
            val availability = tts.isLanguageAvailable(locale)
            if (availability >= TextToSpeech.LANG_AVAILABLE) {
                tts.setLanguage(locale)
            }
            tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "afridi_tts_${text.hashCode()}")
        }
    }

    fun stopSpeaking() {
        textToSpeech?.stop()
        onSpeakingChanged?.invoke(false)
    }

    fun checkPermission(ctx: Context): Boolean {
        return ContextCompat.checkSelfPermission(ctx, android.Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
    }

    fun shutdown() {
        stopListening()
        stopSpeaking()
        textToSpeech?.shutdown()
        textToSpeech = null
    }
}
