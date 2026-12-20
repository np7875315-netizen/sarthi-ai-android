package com.sarthi.ai.ui.screens
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sarthi.ai.data.ApiKeysRepository
import com.sarthi.ai.ui.theme.*

@Composable
fun ApiKeysScreen(repo: ApiKeysRepository) {
    var refreshKey by remember { mutableStateOf(0) }
    Column(Modifier.fillMaxSize().background(PageBg).verticalScroll(rememberScrollState()).padding(20.dp)) {
        Text("API Keys", fontSize = 21.sp, fontWeight = FontWeight.ExtraBold, color = InkDeep)
        Spacer(Modifier.height(6.dp))
        Text("16 masked slots. Stored locally in app-private prefs.", fontSize = 11.sp, color = InkMuted)
        Spacer(Modifier.height(14.dp))
        repo.slots.forEach { (group, count) ->
            KeyGroupCard(group, count, repo, refreshKey) { refreshKey++ }
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun KeyGroupCard(group: String, count: Int, repo: ApiKeysRepository,
                        refreshKey: Int, onChanged: () -> Unit) {
    val label = group.replace("_", " ").lowercase().split(" ")
        .joinToString(" ") { it.replaceFirstChar(Char::uppercase) }
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(17.dp)).background(CardBg)
        .border(1.dp, BorderLavender.copy(alpha = 0.27f), RoundedCornerShape(17.dp)).padding(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(32.dp).clip(RoundedCornerShape(12.dp)).background(PurplePrimary),
                contentAlignment = Alignment.Center) {
                Text(group.take(1), color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
            }
            Spacer(Modifier.width(8.dp))
            Text(label, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = InkDeep)
        }
        Spacer(Modifier.height(10.dp))
        for (i in 0 until count) {
            var value by remember(refreshKey, i) { mutableStateOf(repo.get(group, i)) }
            var revealed by remember { mutableStateOf(false) }
            Row(Modifier.fillMaxWidth().padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Text("Slot ${i + 1}", fontSize = 11.sp, color = InkMuted, modifier = Modifier.width(60.dp))
                OutlinedTextField(value = value, onValueChange = { value = it }, singleLine = true,
                    visualTransformation = if (revealed) VisualTransformation.None else PasswordVisualTransformation(),
                    modifier = Modifier.weight(1f).height(48.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PurplePrimary,
                        unfocusedBorderColor = BorderLavender.copy(alpha = 0.4f),
                        focusedContainerColor = Color.White, unfocusedContainerColor = Color.White),
                    textStyle = androidx.compose.ui.text.TextStyle(fontSize = 12.sp))
                Spacer(Modifier.width(6.dp))
                Box(Modifier.clip(RoundedCornerShape(8.dp)).background(CardBgAlt)
                    .border(1.dp, BorderLavender.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                    .clickable { revealed = !revealed; repo.set(group, i, value); onChanged() }
                    .padding(horizontal = 8.dp, vertical = 6.dp)) {
                    Text(if (revealed) "Hide" else "Show", fontSize = 10.sp,
                        color = PurplePrimary, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
