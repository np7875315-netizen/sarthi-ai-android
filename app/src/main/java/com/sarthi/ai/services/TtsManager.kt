package com.sarthi.ai.services

import android.content.Context
import android.speech.tts.TextToSpeech
import com.sarthi.ai.data.SettingsStore
import java.util.Locale

object TtsManager : TextToSpeech.OnInitListener {
    private var tts: TextToSpeech? = null
    private var ready = false

    fun init(context: Context) {
        tts = TextToSpeech(context.applicationContext, this)
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            tts?.language = Locale("en", "IN")
            ready = true
            applyPrefs()
        }
    }

    fun applyPrefs() {
        if (ready && SettingsStore.ttsEnabled) {
            tts?.setSpeechRate(SettingsStore.ttsRate)
            tts?.setPitch(SettingsStore.ttsPitch)
        }
    }

    fun speak(text: String) {
        if (!SettingsStore.ttsEnabled) return
        if (!ready) return
        tts?.stop()
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "sarthi-${System.currentTimeMillis()}")
    }

    fun stop() { tts?.stop() }
    fun shutdown() { tts?.shutdown(); tts = null; ready = false }
}
