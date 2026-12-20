package com.sarthi.ai.services

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer

interface WakeWordListener {
    fun onWakeDetected(phrase: String)
    fun onCommandCaptured(command: String)
    fun onError(message: String)
}

interface WakeWordProvider {
    fun start(listener: WakeWordListener)
    fun stop()
    fun isRunning(): Boolean
}

class SpeechRecognizerProvider(
    private val context: Context,
    private val wakePhrases: List<String>
) : WakeWordProvider {
    private var recognizer: SpeechRecognizer? = null
    private var running = false
    private var listener: WakeWordListener? = null
    private var awaitingCommand = false

    override fun isRunning() = running

    override fun start(listener: WakeWordListener) {
        if (running) return
        this.listener = listener
        running = true
        loop()
    }

    private fun loop() {
        if (!running) return
        if (!SpeechRecognizer.isRecognitionAvailable(context)) {
            listener?.onError("Speech recognition unavailable on this device.")
            running = false
            return
        }
        recognizer?.destroy()
        recognizer = SpeechRecognizer.createSpeechRecognizer(context).apply {
            setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) {}
                override fun onBeginningOfSpeech() {}
                override fun onRmsChanged(rmsdB: Float) {}
                override fun onBufferReceived(buffer: ByteArray?) {}
                override fun onEndOfSpeech() {}
                override fun onError(error: Int) {
                    if (running) Thread { Thread.sleep(600); loop() }.start()
                }
                override fun onResults(results: Bundle?) {
                    val list = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    val text = list?.firstOrNull()?.trim().orEmpty()
                    if (text.isNotEmpty()) handleText(text)
                    if (running) Thread { Thread.sleep(200); loop() }.start()
                }
                override fun onPartialResults(partialResults: Bundle?) {
                    val list = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    val text = list?.firstOrNull()?.trim().orEmpty()
                    if (text.isNotEmpty()) handleText(text)
                }
                override fun onEvent(eventType: Int, params: Bundle?) {}
            })
            startListening(makeIntent())
        }
    }

    private fun makeIntent(): Intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
        putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-IN")
        putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
        putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
        putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, false)
    }

    private fun handleText(raw: String) {
        val lower = raw.lowercase()
        val matched = wakePhrases.firstOrNull { lower.contains(it) }
        if (matched != null && !awaitingCommand) {
            awaitingCommand = true
            listener?.onWakeDetected(matched)
            val rest = lower.substringAfter(matched).trim()
            if (rest.length >= 3) {
                awaitingCommand = false
                listener?.onCommandCaptured(rest)
            }
            return
        }
        if (awaitingCommand) {
            awaitingCommand = false
            listener?.onCommandCaptured(raw.trim())
        }
    }

    override fun stop() {
        running = false
        try { recognizer?.stopListening() } catch (_: Throwable) {}
        try { recognizer?.destroy() } catch (_: Throwable) {}
        recognizer = null
        awaitingCommand = false
    }
}
