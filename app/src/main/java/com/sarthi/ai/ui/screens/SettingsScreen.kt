package com.sarthi.ai.ui.screens
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sarthi.ai.data.SettingsStore
import com.sarthi.ai.ui.theme.*

@Composable
fun SettingsScreen(
    wifiOn: Boolean, esp32On: Boolean, geminiConfigured: Boolean,
    wakeEnabled: Boolean, onWakeToggle: (Boolean) -> Unit, onNavigate: (String) -> Unit
) {
    Column(Modifier.fillMaxSize().background(PageBg).verticalScroll(rememberScrollState()).padding(20.dp)) {
        Text("Settings", fontSize = 21.sp, fontWeight = FontWeight.ExtraBold, color = InkDeep)
        Spacer(Modifier.height(14.dp))
        SettingCard("Connection status") {
            Row(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                Text("Wi-Fi", color = InkMuted, fontSize = 12.sp, modifier = Modifier.weight(1f))
                Text(if (wifiOn) "Connected" else "Unconnected",
                    color = if (wifiOn) Success else Danger, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
            }
            Row(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                Text("ESP32", color = InkMuted, fontSize = 12.sp, modifier = Modifier.weight(1f))
                Text(when {
                    esp32On -> "Connected"
                    SettingsStore.esp32Simulation -> "Simulation mode"
                    else -> "Unconnected"
                }, color = if (esp32On) Success else Danger, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
            }
            Row(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                Text("Gemini API", color = InkMuted, fontSize = 12.sp, modifier = Modifier.weight(1f))
                Text(if (geminiConfigured) "Configured" else "Not configured",
                    color = if (geminiConfigured) Success else Danger, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
            }
        }
        Spacer(Modifier.height(12.dp))
        SettingCard("Always-on wake word") {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Listen for wake phrases", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = InkDeep)
                    Text("\"hey sarthi\", \"hello sarthi\", \"utho sarthi\", \"suno sarthi\"",
                        fontSize = 11.sp, color = InkMuted)
                }
                Switch(checked = wakeEnabled, onCheckedChange = onWakeToggle,
                    colors = SwitchDefaults.colors(checkedTrackColor = PurplePrimary))
            }
        }
        Spacer(Modifier.height(12.dp))
        listOf(
            "api_keys" to "API Keys",
            "voice_settings" to "Voice Settings",
            "esp32" to "ESP32 Settings",
            "profile" to "Profile & Activity Log"
        ).forEach { (route, label) ->
            SettingRow(label) { onNavigate(route) }
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun SettingCard(title: String, content: @Composable () -> Unit) {
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(17.dp)).background(CardBg)
        .border(1.dp, BorderLavender.copy(alpha = 0.27f), RoundedCornerShape(17.dp)).padding(16.dp)) {
        Text(title, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = InkDeep)
        Spacer(Modifier.height(10.dp))
        content()
    }
}

@Composable
private fun SettingRow(label: String, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(CardBg)
        .border(1.dp, BorderLavender.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
        .clickable { onClick() }.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = InkDeep, modifier = Modifier.weight(1f))
        Text("›", fontSize = 20.sp, color = PurplePrimary, fontWeight = FontWeight.Bold)
    }
}
