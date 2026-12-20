package com.sarthi.ai.network

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.AlarmClock

sealed class IntentResult {
    data class Hardware(val command: String) : IntentResult()
    data class AndroidApp(val packageHint: String, val label: String) : IntentResult()
    data class Web(val url: String, val label: String) : IntentResult()
    data class Alarm(val hour: Int, val minute: Int, val label: String) : IntentResult()
    data class ScreenQuestion(val question: String) : IntentResult()
    object Chat : IntentResult()
}

object CommandInterpreter {
    private val wakeRegex = Regex(
        "\\b(hey sarthi|hello sarthi|okay sarthi|ok sarthi|utho sarthi|suno sarthi|sarthi)\\b",
        RegexOption.IGNORE_CASE
    )

    fun clean(text: String): String = wakeRegex.replace(text, "").trim().lowercase()
        .replace(Regex("[^a-z0-9 :]"), " ").replace(Regex("\\s+"), " ").trim()

    fun interpret(rawText: String): IntentResult {
        val s = clean(rawText)
        if (s.isBlank()) return IntentResult.Chat

        if (Regex("\\b(screen|display|what.s on my|read this|visible)\\b").containsMatchIn(s))
            return IntentResult.ScreenQuestion(rawText)

        val hw = listOf(
            "turn on all lights" to "ALL_LIGHTS_ON",
            "switch on all lights" to "ALL_LIGHTS_ON",
            "all lights on" to "ALL_LIGHTS_ON",
            "turn off all lights" to "ALL_LIGHTS_OFF",
            "switch off all lights" to "ALL_LIGHTS_OFF",
            "all lights off" to "ALL_LIGHTS_OFF",
            "turn on inside light" to "INSIDE_LIGHT_ON",
            "switch on inside light" to "INSIDE_LIGHT_ON",
            "inside light on" to "INSIDE_LIGHT_ON",
            "turn off inside light" to "INSIDE_LIGHT_OFF",
            "switch off inside light" to "INSIDE_LIGHT_OFF",
            "inside light off" to "INSIDE_LIGHT_OFF",
            "turn on outside light" to "OUTSIDE_LIGHT_ON",
            "switch on outside light" to "OUTSIDE_LIGHT_ON",
            "outside light on" to "OUTSIDE_LIGHT_ON",
            "turn off outside light" to "OUTSIDE_LIGHT_OFF",
            "switch off outside light" to "OUTSIDE_LIGHT_OFF",
            "outside light off" to "OUTSIDE_LIGHT_OFF",
            "turn on fan" to "FAN_ON",
            "switch on fan" to "FAN_ON",
            "fan on" to "FAN_ON",
            "turn off fan" to "FAN_OFF",
            "switch off fan" to "FAN_OFF",
            "fan off" to "FAN_OFF",
            "open door" to "DOOR_OPEN",
            "door open" to "DOOR_OPEN",
            "close door" to "DOOR_CLOSE",
            "shut door" to "DOOR_CLOSE",
            "door close" to "DOOR_CLOSE",
            "open window" to "WINDOW_OPEN",
            "window open" to "WINDOW_OPEN",
            "close window" to "WINDOW_CLOSE",
            "shut window" to "WINDOW_CLOSE",
            "window close" to "WINDOW_CLOSE"
        )
        hw.firstOrNull { s.contains(it.first) }?.let { return IntentResult.Hardware(it.second) }

        val appMap = mapOf(
            "whatsapp" to "com.whatsapp",
            "youtube" to "com.google.android.youtube",
            "chrome" to "com.android.chrome",
            "maps" to "com.google.android.apps.maps",
            "camera" to "com.android.camera2",
            "calculator" to "com.google.android.calculator",
            "calendar" to "com.google.android.calendar",
            "gmail" to "com.google.android.gm",
            "instagram" to "com.instagram.android",
            "spotify" to "com.spotify.music"
        )
        for ((name, pkg) in appMap) {
            if (Regex("\\b(open|launch|start)\\s+$name\\b").containsMatchIn(s))
                return IntentResult.AndroidApp(pkg, name)
        }

        if (s.startsWith("play ") || s.contains("youtube")) {
            val q = s.replace(Regex("^(play|search youtube for|search youtube)\\s+"), "").trim()
            if (q.isNotBlank())
                return IntentResult.Web("https://www.youtube.com/results?search_query=" + Uri.encode(q), "YouTube search")
        }
        if (s.contains("search")) {
            val q = s.replace(Regex(".*search( for)?\\s+"), "").replace(Regex("\\s+on google.*"), "").trim()
            if (q.isNotBlank())
                return IntentResult.Web("https://www.google.com/search?q=" + Uri.encode(q), "Google search")
        }

        Regex("(?:set|create) (?:an? )?alarm (?:for |at )?(\\d{1,2})(?::(\\d{2}))?\\s*(am|pm)?")
            .find(s)?.let { m ->
                var h = m.groupValues[1].toInt()
                val min = m.groupValues[2].toIntOrNull() ?: 0
                val ap = m.groupValues[3].lowercase()
                if (ap == "pm" && h < 12) h += 12
                if (ap == "am" && h == 12) h = 0
                return IntentResult.Alarm(h, min, "SARTHI alarm")
            }

        return IntentResult.Chat
    }

    fun execute(context: Context, result: IntentResult): String? {
        return when (result) {
            is IntentResult.AndroidApp -> {
                val intent = context.packageManager.getLaunchIntentForPackage(result.packageHint)
                if (intent != null) {
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    context.startActivity(intent)
                    "Opening ${result.label}."
                } else "I couldn't find ${result.label} on this device."
            }
            is IntentResult.Web -> {
                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(result.url))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                "Opening ${result.label}."
            }
            is IntentResult.Alarm -> {
                context.startActivity(Intent(AlarmClock.ACTION_SET_ALARM).apply {
                    putExtra(AlarmClock.EXTRA_HOUR, result.hour)
                    putExtra(AlarmClock.EXTRA_MINUTES, result.minute)
                    putExtra(AlarmClock.EXTRA_MESSAGE, result.label)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                })
                "Setting alarm for ${result.hour}:${result.minute.toString().padStart(2, '0')}."
            }
            else -> null
        }
    }
}
