package com.sarthi.ai

import android.app.Application
import com.sarthi.ai.data.SettingsStore
import com.sarthi.ai.services.TtsManager

class SarthiApp : Application() {
    override fun onCreate() {
        super.onCreate()
        SettingsStore.init(this)
        TtsManager.init(this)
    }
}
