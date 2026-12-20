package com.sarthi.ai.services

import android.app.*
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.sarthi.ai.MainActivity
import com.sarthi.ai.R
import com.sarthi.ai.data.SettingsStore
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

object WakeBus {
    val wakeEvents = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val commandEvents = MutableSharedFlow<String>(extraBufferCapacity = 4)
    private val state = MutableStateFlow(WakeState.OFF)
    fun setState(s: WakeState) { state.value = s }
    val stateFlow = state.asStateFlow()
}

enum class WakeState { OFF, LISTENING, WAKE_DETECTED, PROCESSING, ERROR }

class WakeWordService : Service() {
    private var provider: WakeWordProvider? = null
    private val channelId = "sarthi_wake"
    private val notifId = 0x5A17

    override fun onCreate() {
        super.onCreate()
        createChannel()
        startForeground(notifId, buildNotification())
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (provider == null) {
            val phrases = SettingsStore.wakePhrases.split(",")
                .map { it.trim().lowercase() }.filter { it.isNotEmpty() }
            provider = SpeechRecognizerProvider(this, phrases).also { p ->
                p.start(object : WakeWordListener {
                    override fun onWakeDetected(phrase: String) {
                        WakeBus.setState(WakeState.WAKE_DETECTED)
                        WakeBus.wakeEvents.tryEmit(phrase)
                        startService(Intent(this@WakeWordService, FloatingAssistantService::class.java))
                    }
                    override fun onCommandCaptured(command: String) {
                        WakeBus.setState(WakeState.PROCESSING)
                        WakeBus.commandEvents.tryEmit(command)
                    }
                    override fun onError(message: String) {
                        WakeBus.setState(WakeState.ERROR)
                    }
                })
                WakeBus.setState(WakeState.LISTENING)
            }
        }
        return START_STICKY
    }

    override fun onDestroy() {
        provider?.stop(); provider = null
        WakeBus.setState(WakeState.OFF)
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val ch = NotificationChannel(channelId, "SARTHI wake word", NotificationManager.IMPORTANCE_LOW)
            getSystemService(NotificationManager::class.java).createNotificationChannel(ch)
        }
    }

    private fun buildNotification(): Notification {
        val stopIntent = PendingIntent.getBroadcast(
            this, 0, Intent(this, StopWakeReceiver::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        val openIntent = PendingIntent.getActivity(
            this, 1, Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        return NotificationCompat.Builder(this, channelId)
            .setContentTitle("SARTHI AI is listening")
            .setContentText("Say \"Hey Sarthi\" to begin")
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentIntent(openIntent)
            .addAction(0, "Stop", stopIntent)
            .setOngoing(true).build()
    }
}

class StopWakeReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context?, intent: Intent?) {
        context?.stopService(Intent(context, WakeWordService::class.java))
    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context?, intent: Intent?) {
        if (context != null && intent?.action == Intent.ACTION_BOOT_COMPLETED) {
            if (SettingsStore.wakeEnabled)
                context.startForegroundService(Intent(context, WakeWordService::class.java))
        }
    }
}
