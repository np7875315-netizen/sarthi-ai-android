package com.sarthi.ai.ui.screens
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sarthi.ai.data.SettingsStore
import com.sarthi.ai.services.TtsManager
import com.sarthi.ai.ui.theme.*

@Composable
fun VoiceSettingsScreen() {
    var ttsEnabled by remember { mutableStateOf(SettingsStore.ttsEnabled) }
    var rate by remember { mutableStateOf(SettingsStore.ttsRate) }
    var pitch by remember { mutableStateOf(SettingsStore.ttsPitch) }
    var phrases by remember { mutableStateOf(SettingsStore.wakePhrases) }

    Column(Modifier.fillMaxSize().background(PageBg).verticalScroll(rememberScrollState()).padding(20.dp)) {
        Text("Voice Settings", fontSize = 21.sp, fontWeight = FontWeight.ExtraBold, color = InkDeep)
        Spacer(Modifier.height(14.dp))
        VoiceCard("Text-to-Speech") {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("Speak replies", fontWeight = FontWeight.SemiBold, fontSize = 13.sp,
                    color = InkDeep, modifier = Modifier.weight(1f))
                Switch(checked = ttsEnabled, onCheckedChange = {
                    ttsEnabled = it; SettingsStore.ttsEnabled = it; TtsManager.applyPrefs()
                }, colors = SwitchDefaults.colors(checkedTrackColor = PurplePrimary))
            }
            Spacer(Modifier.height(10.dp))
            Text("Speech rate: ${"%.2f".format(rate)}", fontSize = 11.sp, color = InkMuted)
            Slider(value = rate, onValueChange = { rate = it },
                onValueChangeFinished = { SettingsStore.ttsRate = rate; TtsManager.applyPrefs() },
                valueRange = 0.5f..2.0f,
                colors = SliderDefaults.colors(thumbColor = PurplePrimary, activeTrackColor = PurplePrimary))
            Text("Pitch: ${"%.2f".format(pitch)}", fontSize = 11.sp, color = InkMuted)
            Slider(value = pitch, onValueChange = { pitch = it },
                onValueChangeFinished = { SettingsStore.ttsPitch = pitch; TtsManager.applyPrefs() },
                valueRange = 0.5f..2.0f,
                colors = SliderDefaults.colors(thumbColor = PurplePrimary, activeTrackColor = PurplePrimary))
            Spacer(Modifier.height(10.dp))
            Button(onClick = { TtsManager.speak("Yes, sir. SARTHI is ready.") },
                colors = ButtonDefaults.buttonColors(containerColor = PurplePrimary)) { Text("Test voice") }
        }
        Spacer(Modifier.height(12.dp))
        VoiceCard("Wake phrases") {
            Text("Comma-separated, case-insensitive.", fontSize = 11.sp, color = InkMuted)
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(value = phrases, onValueChange = { phrases = it },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PurplePrimary,
                    unfocusedBorderColor = BorderLavender.copy(alpha = 0.4f),
                    focusedContainerColor = Color.White, unfocusedContainerColor = Color.White),
                textStyle = androidx.compose.ui.text.TextStyle(fontSize = 12.sp))
            Spacer(Modifier.height(8.dp))
            Button(onClick = { SettingsStore.wakePhrases = phrases },
                colors = ButtonDefaults.buttonColors(containerColor = PurplePrimary)) { Text("Save") }
        }
    }
}

@Composable
private fun VoiceCard(title: String, content: @Composable () -> Unit) {
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(17.dp)).background(CardBg)
        .border(1.dp, BorderLavender.copy(alpha = 0.27f), RoundedCornerShape(17.dp)).padding(16.dp)) {
        Text(title, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = InkDeep)
        Spacer(Modifier.height(10.dp))
        content()
    }
}
