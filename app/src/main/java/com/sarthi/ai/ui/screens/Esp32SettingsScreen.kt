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
import com.sarthi.ai.ui.theme.*

@Composable
fun Esp32SettingsScreen(status: Boolean, onTest: (onResult: (Boolean) -> Unit) -> Unit, onConnect: () -> Unit) {
    var ip by remember { mutableStateOf(SettingsStore.esp32Ip) }
    var port by remember { mutableStateOf(SettingsStore.esp32Port) }
    var token by remember { mutableStateOf(SettingsStore.esp32Token) }
    var sim by remember { mutableStateOf(SettingsStore.esp32Simulation) }
    var testResult by remember { mutableStateOf<String?>(null) }

    Column(Modifier.fillMaxSize().background(PageBg).verticalScroll(rememberScrollState()).padding(20.dp)) {
        Text("ESP32 Settings", fontSize = 21.sp, fontWeight = FontWeight.ExtraBold, color = InkDeep)
        Spacer(Modifier.height(14.dp))
        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(17.dp)).background(CardBg)
            .border(1.dp, BorderLavender.copy(alpha = 0.27f), RoundedCornerShape(17.dp)).padding(16.dp)) {
            Text("Connection", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = InkDeep)
            Spacer(Modifier.height(10.dp))
            SettingsField("IP address", ip) { ip = it }
            SettingsField("Port", port) { port = it }
            SettingsField("API token", token) { token = it }
            Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("Simulation mode", fontWeight = FontWeight.SemiBold, fontSize = 13.sp,
                    color = InkDeep, modifier = Modifier.weight(1f))
                Switch(checked = sim, onCheckedChange = { sim = it },
                    colors = SwitchDefaults.colors(checkedTrackColor = PurplePrimary))
            }
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(onClick = {
                    SettingsStore.esp32Ip = ip.trim(); SettingsStore.esp32Port = port.trim()
                    SettingsStore.esp32Token = token.trim(); SettingsStore.esp32Simulation = sim
                    onTest { ok -> testResult = if (ok) "✓ Connected to ESP32" else "✗ Not reachable" }
                }, colors = ButtonDefaults.buttonColors(containerColor = PurplePrimary)) { Text("Test") }
                OutlinedButton(onClick = {
                    SettingsStore.esp32Ip = ip.trim(); SettingsStore.esp32Port = port.trim()
                    SettingsStore.esp32Token = token.trim(); SettingsStore.esp32Simulation = sim
                    onConnect()
                }) { Text("Connect & Save") }
            }
            testResult?.let {
                Spacer(Modifier.height(8.dp))
                Text(it, fontSize = 12.sp, color = if (it.startsWith("✓")) Success else Danger,
                    fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun SettingsField(label: String, value: String, onChange: (String) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, fontSize = 11.sp, color = InkMuted, modifier = Modifier.width(96.dp))
        OutlinedTextField(value = value, onValueChange = onChange, singleLine = true,
            modifier = Modifier.weight(1f),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = PurplePrimary,
                unfocusedBorderColor = BorderLavender.copy(alpha = 0.4f),
                focusedContainerColor = Color.White, unfocusedContainerColor = Color.White),
            textStyle = androidx.compose.ui.text.TextStyle(fontSize = 12.sp))
    }
}
