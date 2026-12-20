package com.sarthi.ai.ui

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.media.projection.MediaProjectionManager
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.sarthi.ai.data.*
import com.sarthi.ai.network.*
import com.sarthi.ai.services.*
import com.sarthi.ai.ui.components.Sidebar
import com.sarthi.ai.ui.components.TopBar
import com.sarthi.ai.ui.screens.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SarthiRoot() {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val repo = remember { ChatRepository(ctx) }
    val apiKeys = remember { ApiKeysRepository(ctx) }
    val gemini = remember { GeminiClient() }
    val profile = remember { ProfileRepository() }
    val nav = rememberNavController()
    val backStackEntry by nav.currentBackStackEntryAsState()
    val route = backStackEntry?.destination?.route ?: "dashboard"

    var messages by remember { mutableStateOf(listOf<ChatMessage>()) }
    var busy by remember { mutableStateOf(false) }
    var micState by remember { mutableStateOf("off") }
    var screenActive by remember { mutableStateOf(false) }
    var history by remember { mutableStateOf<List<ConversationEntity>>(emptyList()) }
    var activityLog by remember { mutableStateOf<List<String>>(emptyList()) }
    var esp32On by remember { mutableStateOf(false) }
    var geminiConfigured by remember { mutableStateOf(apiKeys.geminiKeys().isNotEmpty()) }
    var wakeEnabled by remember { mutableStateOf(SettingsStore.wakeEnabled) }
    var drawerOpen by remember { mutableStateOf(false) }

    fun addLog(entry: String) {
        val t = SimpleDateFormat("HH:mm:ss", Locale.ENGLISH).format(Date())
        activityLog = (listOf("[$t] $entry") + activityLog).take(80)
    }

    fun submitChat(text: String, uri: Uri?) {
        scope.launch {
            busy = true
            val userMsg = ChatMessage("user", text.ifBlank { "Please describe this image." }, uri?.toString())
            messages = messages + userMsg
            try {
                var imgB64: String? = null
                var mime = "image/jpeg"
                if (uri != null) {
                    val bytes = ctx.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                    if (bytes != null) {
                        imgB64 = gemini.toBase64(bytes)
                        mime = ctx.contentResolver.getType(uri) ?: "image/jpeg"
                    }
                } else if (ScreenCaptureManager.lastBitmap != null &&
                    Regex("\\b(screen|display|what.s on|visible|read this)\\b", RegexOption.IGNORE_CASE).containsMatchIn(text)) {
                    imgB64 = ScreenCaptureManager.captureAsBase64()
                }
                val reply = gemini.chat(apiKeys.geminiKeys(), text.ifBlank { "Describe this image." }, imgB64, mime)
                val updated = messages + ChatMessage("assistant", reply.text)
                messages = updated
                repo.save(updated)
                history = repo.list()
                TtsManager.speak(reply.text.take(300))
                addLog("Chat ok (${reply.keyId ?: "?"})")
            } catch (e: Exception) {
                messages = messages + ChatMessage("assistant", "Error: ${e.message}")
                addLog("Chat failed: ${e.message}")
            } finally { busy = false }
        }
    }

    val mpManager = remember {
        ctx.getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
    }
    val screenLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { res ->
        if (res.resultCode == Activity.RESULT_OK && res.data != null) {
            val svc = Intent(ctx, ScreenCaptureService::class.java).apply {
                action = ScreenCaptureService.ACTION_START
                putExtra(ScreenCaptureService.EXTRA_RESULT_CODE, res.resultCode)
                putExtra(ScreenCaptureService.EXTRA_RESULT_DATA, res.data)
            }
            ctx.startForegroundService(svc)
            screenActive = true; addLog("Screen capture ON")
        } else addLog("Screen capture denied")
    }

    LaunchedEffect(Unit) {
        history = repo.list()
        esp32On = Esp32Client.status()
        launch {
            WakeBus.wakeEvents.collect {
                micState = "wake-detected"
                addLog("Wake: $it")
                ctx.startService(Intent(ctx, FloatingAssistantService::class.java))
            }
        }
        launch {
            WakeBus.commandEvents.collect { cmd ->
                micState = "processing"
                addLog("Cmd: $cmd")
                when (val intent = CommandInterpreter.interpret(cmd)) {
                    is IntentResult.Hardware -> {
                        val msg = try { Esp32Client.send(intent.command) }
                                  catch (e: Exception) { "Hardware error: ${e.message}" }
                        messages = messages + ChatMessage("user", cmd) + ChatMessage("assistant", msg)
                        TtsManager.speak(msg)
                    }
                    is IntentResult.AndroidApp, is IntentResult.Web, is IntentResult.Alarm -> {
                        val msg = CommandInterpreter.execute(ctx, intent) ?: "Done."
                        messages = messages + ChatMessage("user", cmd) + ChatMessage("assistant", msg)
                        TtsManager.speak(msg)
                    }
                    is IntentResult.ScreenQuestion -> {
                        if (ScreenCaptureManager.lastBitmap != null) submitChat(cmd, null)
                        else TtsManager.speak("Enable screen capture first using the monitor icon.")
                    }
                    IntentResult.Chat -> submitChat(cmd, null)
                }
                micState = "wake"
            }
        }
    }

    fun toggleScreen() {
        if (screenActive) {
            ctx.startService(Intent(ctx, ScreenCaptureService::class.java).apply {
                action = ScreenCaptureService.ACTION_STOP
            })
            screenActive = false; addLog("Screen capture OFF")
        } else {
            screenLauncher.launch(mpManager.createScreenCaptureIntent())
        }
    }

    fun toggleMic() {
        if (micState == "off") {
            ctx.startForegroundService(Intent(ctx, WakeWordService::class.java))
            micState = "wake"
        } else {
            ctx.stopService(Intent(ctx, WakeWordService::class.java))
            micState = "off"
        }
    }

    fun setWake(enabled: Boolean) {
        SettingsStore.wakeEnabled = enabled
        wakeEnabled = enabled
        if (enabled) {
            ctx.startForegroundService(Intent(ctx, WakeWordService::class.java))
            micState = "wake"
        } else {
            ctx.stopService(Intent(ctx, WakeWordService::class.java))
            micState = "off"
        }
    }

    val wide = LocalConfiguration.current.screenWidthDp >= 700

    if (drawerOpen) {
        BackHandler { drawerOpen = false }
        Row(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.systemBars)) {
            Sidebar(route, { target -> drawerOpen = false; nav.navigate(target) { launchSingleTop = true } })
            Box(Modifier.weight(1f).fillMaxHeight().background(Color.Black.copy(alpha = 0.25f))
                .clickable { drawerOpen = false })
        }
    } else {
        Row(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.systemBars)) {
            if (wide) Sidebar(route, { target -> nav.navigate(target) { launchSingleTop = true } })
            Column(Modifier.weight(1f).fillMaxHeight()) {
                TopBar(
                    title = when (route) {
                        "dashboard" -> "Sarthi Home Assistant"
                        "history" -> "Conversation History"
                        "smart_home" -> "Smart Home"
                        "settings" -> "Settings"
                        "api_keys" -> "API Keys"
                        "voice_settings" -> "Voice Settings"
                        "esp32" -> "ESP32 Settings"
                        "profile" -> "Profile & Activity"
                        else -> "SARTHI AI"
                    },
                    profileInitial = profile.name.take(1).uppercase().firstOrNull() ?: 'A',
                    onMenuClick = { drawerOpen = true },
                    onProfileClick = { nav.navigate("profile") { launchSingleTop = true } }
                )
                NavHost(nav, "dashboard", Modifier.weight(1f)) {
                    composable("dashboard") {
                        DashboardScreen(messages, busy, micState, screenActive,
                            { text, uri -> submitChat(text, uri) },
                            { toggleMic() }, { toggleScreen() })
                    }
                    composable("history") {
                        HistoryScreen(history, { item ->
                            messages = repo.decode(item.messagesJson)
                            nav.navigate("dashboard") { launchSingleTop = true }
                        }, {
                            scope.launch { repo.clear(); history = emptyList(); addLog("History cleared") }
                        })
                    }
                    composable("smart_home") {
                        SmartHomeScreen(
                            SettingsStore.esp32Simulation || SettingsStore.esp32Ip.isBlank(),
                            { cmd -> scope.launch {
                                try { val m = Esp32Client.send(cmd); addLog("HW $cmd: $m"); TtsManager.speak(m) }
                                catch (e: Exception) { addLog("HW fail: ${e.message}") }
                            } }
                        )
                    }
                    composable("settings") {
                        SettingsScreen(true, esp32On, geminiConfigured, wakeEnabled,
                            { setWake(it) }, { nav.navigate(it) { launchSingleTop = true } })
                    }
                    composable("api_keys") { ApiKeysScreen(apiKeys) }
                    composable("voice_settings") { VoiceSettingsScreen() }
                    composable("esp32") {
                        Esp32SettingsScreen(esp32On,
                            { cb -> scope.launch { val ok = Esp32Client.status(); esp32On = ok; cb(ok) } },
                            { scope.launch { esp32On = Esp32Client.status(); addLog("ESP32 saved") } })
                    }
                    composable("profile") { ProfileScreen(activityLog) }
                }
            }
        }
    }
}
