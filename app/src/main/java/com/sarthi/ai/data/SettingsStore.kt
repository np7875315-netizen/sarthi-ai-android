package com.sarthi.ai.data

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

private val Context.dataStore by preferencesDataStore("sarthi_prefs")

object SettingsStore {
    private lateinit var app: Context
    private val store get() = app.dataStore

    private val KEY_PROFILE_NAME = stringPreferencesKey("profile_name")
    private val KEY_REGION = stringPreferencesKey("region")
    private val KEY_ESP32_IP = stringPreferencesKey("esp32_ip")
    private val KEY_ESP32_PORT = stringPreferencesKey("esp32_port")
    private val KEY_ESP32_TOKEN = stringPreferencesKey("esp32_token")
    private val KEY_ESP32_SIM = booleanPreferencesKey("esp32_sim")
    private val KEY_WAKE_ENABLED = booleanPreferencesKey("wake_enabled")
    private val KEY_WAKE_PHRASES = stringPreferencesKey("wake_phrases")
    private val KEY_TTS_ENABLED = booleanPreferencesKey("tts_enabled")
    private val KEY_TTS_RATE = stringPreferencesKey("tts_rate")
    private val KEY_TTS_PITCH = stringPreferencesKey("tts_pitch")
    private val KEY_LOW_END = booleanPreferencesKey("low_end_mode")

    fun init(context: Context) { app = context.applicationContext }

    private fun put(key: Preferences.Key<String>, value: String) =
        runBlocking { store.edit { it[key] = value } }
    private fun put(key: Preferences.Key<Boolean>, value: Boolean) =
        runBlocking { store.edit { it[key] = value } }
    private fun getString(key: Preferences.Key<String>, def: String = "") =
        runBlocking { store.data.first()[key] ?: def }
    private fun getBool(key: Preferences.Key<Boolean>, def: Boolean = false) =
        runBlocking { store.data.first()[key] ?: def }

    var profileName: String
        get() = getString(KEY_PROFILE_NAME, "Abhishek")
        set(v) = put(KEY_PROFILE_NAME, v)
    var region: String
        get() = getString(KEY_REGION, "India")
        set(v) = put(KEY_REGION, v)
    var esp32Ip: String
        get() = getString(KEY_ESP32_IP, "")
        set(v) = put(KEY_ESP32_IP, v)
    var esp32Port: String
        get() = getString(KEY_ESP32_PORT, "80")
        set(v) = put(KEY_ESP32_PORT, v)
    var esp32Token: String
        get() = getString(KEY_ESP32_TOKEN, "")
        set(v) = put(KEY_ESP32_TOKEN, v)
    var esp32Simulation: Boolean
        get() = getBool(KEY_ESP32_SIM, true)
        set(v) = put(KEY_ESP32_SIM, v)
    var wakeEnabled: Boolean
        get() = getBool(KEY_WAKE_ENABLED, false)
        set(v) = put(KEY_WAKE_ENABLED, v)
    var wakePhrases: String
        get() = getString(KEY_WAKE_PHRASES, "hey sarthi,hello sarthi,utho sarthi,suno sarthi")
        set(v) = put(KEY_WAKE_PHRASES, v)
    var ttsEnabled: Boolean
        get() = getBool(KEY_TTS_ENABLED, true)
        set(v) = put(KEY_TTS_ENABLED, v)
    var ttsRate: Float
        get() = getString(KEY_TTS_RATE, "1.0").toFloatOrNull() ?: 1.0f
        set(v) = put(KEY_TTS_RATE, v.toString())
    var ttsPitch: Float
        get() = getString(KEY_TTS_PITCH, "1.0").toFloatOrNull() ?: 1.0f
        set(v) = put(KEY_TTS_PITCH, v.toString())
    var lowEndMode: Boolean
        get() = getBool(KEY_LOW_END, false)
        set(v) = put(KEY_LOW_END, v)
}
