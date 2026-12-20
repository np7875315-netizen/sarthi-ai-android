package com.sarthi.ai.data

class ProfileRepository {
    var name: String
        get() = SettingsStore.profileName
        set(v) { SettingsStore.profileName = v }
    var region: String
        get() = SettingsStore.region
        set(v) { SettingsStore.region = v }
}
