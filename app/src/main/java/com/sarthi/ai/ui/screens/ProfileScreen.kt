package com.sarthi.ai.ui.screens
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
fun ProfileScreen(activityLog: List<String>) {
    var name by remember { mutableStateOf(SettingsStore.profileName) }
    var region by remember { mutableStateOf(SettingsStore.region) }

    Column(Modifier.fillMaxSize().background(PageBg).verticalScroll(rememberScrollState()).padding(20.dp)) {
        Text("Profile & Activity Log", fontSize = 21.sp, fontWeight = FontWeight.ExtraBold, color = InkDeep)
        Spacer(Modifier.height(14.dp))
        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(17.dp)).background(CardBg)
            .border(1.dp, BorderLavender.copy(alpha = 0.27f), RoundedCornerShape(17.dp)).padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.size(72.dp).clip(CircleShape).background(PurplePrimary),
                contentAlignment = Alignment.Center) {
                Text(name.take(1).uppercase(), color = Color.White,
                    fontWeight = FontWeight.ExtraBold, fontSize = 28.sp)
            }
            Spacer(Modifier.height(10.dp))
            Text(name, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = InkDeep)
            Text("SARTHI AI local profile", fontSize = 11.sp, color = InkMuted)
        }
        Spacer(Modifier.height(14.dp))
        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(17.dp)).background(CardBg)
            .border(1.dp, BorderLavender.copy(alpha = 0.27f), RoundedCornerShape(17.dp)).padding(16.dp)) {
            Text("Account / Profile", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = InkDeep)
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(value = name, onValueChange = { if (it.length <= 40) name = it },
                label = { Text("Display name") }, modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PurplePrimary,
                    unfocusedBorderColor = BorderLavender.copy(alpha = 0.4f),
                    focusedContainerColor = Color.White, unfocusedContainerColor = Color.White))
            Spacer(Modifier.height(8.dp))
            Text("Region", fontSize = 11.sp, color = InkMuted)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                listOf("India", "USA", "Pakistan").forEach { r ->
                    val selected = region == r
                    Box(Modifier.weight(1f).clip(RoundedCornerShape(10.dp))
                        .background(if (selected) PurplePrimary else Color.White)
                        .border(1.dp, BorderLavender.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                        .padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
                        TextButton(onClick = { region = r }) {
                            Text(r, color = if (selected) Color.White else InkDeep,
                                fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                        }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            Button(onClick = { SettingsStore.profileName = name; SettingsStore.region = region },
                colors = ButtonDefaults.buttonColors(containerColor = PurplePrimary)) { Text("Save profile") }
        }
        Spacer(Modifier.height(14.dp))
        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(17.dp)).background(CardBg)
            .border(1.dp, BorderLavender.copy(alpha = 0.27f), RoundedCornerShape(17.dp)).padding(16.dp)) {
            Text("Activity log", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = InkDeep)
            Spacer(Modifier.height(10.dp))
            if (activityLog.isEmpty()) {
                Text("No activity yet.", fontSize = 12.sp, color = InkMuted)
            } else {
                activityLog.take(40).forEach { entry ->
                    Text("• $entry", fontSize = 11.sp, color = InkDeep,
                        modifier = Modifier.padding(vertical = 3.dp))
                }
            }
        }
    }
}
