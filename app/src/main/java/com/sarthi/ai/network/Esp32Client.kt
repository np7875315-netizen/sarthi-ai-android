package com.sarthi.ai.network

import com.google.gson.JsonParser
import com.sarthi.ai.data.SettingsStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit

object Esp32Client {
    val ALLOWED = setOf(
        "INSIDE_LIGHT_ON","INSIDE_LIGHT_OFF","OUTSIDE_LIGHT_ON","OUTSIDE_LIGHT_OFF",
        "ALL_LIGHTS_ON","ALL_LIGHTS_OFF","FAN_ON","FAN_OFF",
        "DOOR_OPEN","DOOR_CLOSE","WINDOW_OPEN","WINDOW_CLOSE"
    )
    private val http = OkHttpClient.Builder()
        .connectTimeout(3, TimeUnit.SECONDS).readTimeout(3, TimeUnit.SECONDS).build()

    suspend fun send(command: String): String = withContext(Dispatchers.IO) {
        if (command !in ALLOWED) throw IllegalArgumentException("Unsupported hardware command.")
        val sim = SettingsStore.esp32Simulation || SettingsStore.esp32Ip.isBlank()
        if (sim) return@withContext "Simulation: $command accepted. No hardware changed."
        val ip = SettingsStore.esp32Ip
        val port = SettingsStore.esp32Port.toIntOrNull() ?: 80
        val token = SettingsStore.esp32Token
        val body = "{\"command\":\"$command\"}".toRequestBody("application/json".toMediaType())
        val req = Request.Builder().url("http://$ip:$port/command")
            .apply { if (token.isNotBlank()) header("X-SARTHI-TOKEN", token) }
            .post(body).build()
        http.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) throw RuntimeException("ESP32 HTTP ${resp.code}")
            val txt = resp.body?.string() ?: "{}"
            JsonParser.parseString(txt).asJsonObject.get("acknowledged")?.asString ?: "Command sent."
        }
    }

    suspend fun status(): Boolean = withContext(Dispatchers.IO) {
        if (SettingsStore.esp32Simulation || SettingsStore.esp32Ip.isBlank()) return@withContext false
        try {
            val ip = SettingsStore.esp32Ip
            val port = SettingsStore.esp32Port.toIntOrNull() ?: 80
            val token = SettingsStore.esp32Token
            val req = Request.Builder().url("http://$ip:$port/status")
                .apply { if (token.isNotBlank()) header("X-SARTHI-TOKEN", token) }.build()
            http.newCall(req).execute().use { it.isSuccessful }
        } catch (e: Exception) { false }
    }
}
