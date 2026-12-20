package com.sarthi.ai.ui.screens
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.sarthi.ai.data.ChatMessage
import com.sarthi.ai.ui.components.BrandOrb
import com.sarthi.ai.ui.theme.*

@Composable
fun DashboardScreen(
    messages: List<ChatMessage>, busy: Boolean, micState: String, screenActive: Boolean,
    onSend: (String, Uri?) -> Unit, onMicToggle: () -> Unit, onScreenToggle: () -> Unit
) {
    var input by remember { mutableStateOf("") }
    var pendingImage by remember { mutableStateOf<Uri?>(null) }
    val listState = rememberLazyListState()
    val imgPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { pendingImage = it }
    LaunchedEffect(messages.size, busy) {
        if (messages.isNotEmpty()) listState.animateScrollToItem(messages.lastIndex)
    }
    Column(Modifier.fillMaxSize().background(PageBg)) {
        LazyColumn(state = listState, modifier = Modifier.weight(1f).fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(messages) { msg -> MessageRow(msg) }
            if (busy) item {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                    BrandOrb(44.dp); Spacer(Modifier.width(10.dp))
                    Box(Modifier.clip(RoundedCornerShape(17.dp)).background(BubbleAssistant)
                        .padding(horizontal = 14.dp, vertical = 10.dp)) {
                        Text("Thinking…", color = InkMuted, fontSize = 13.sp)
                    }
                }
            }
        }
        Column(Modifier.fillMaxWidth().background(PageBg.copy(alpha = 0.95f))
            .padding(horizontal = 12.dp, vertical = 8.dp)) {
            pendingImage?.let { uri ->
                Row(Modifier.padding(bottom = 6.dp).clip(RoundedCornerShape(12.dp))
                    .background(Color.White).padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    AsyncImage(model = uri, contentDescription = "attachment",
                        modifier = Modifier.size(42.dp).clip(RoundedCornerShape(8.dp)),
                        contentScale = ContentScale.Crop)
                    Spacer(Modifier.width(8.dp))
                    Text("Image attached", fontSize = 11.sp, color = InkMuted)
                    Spacer(Modifier.weight(1f))
                    IconButton(onClick = { pendingImage = null }) {
                        Icon(Icons.Rounded.Close, null, tint = PurplePrimary)
                    }
                }
            }
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(25.dp))
                .background(Color(0xFFFAF9FF))
                .border(1.dp, BorderLavender.copy(alpha = 0.34f), RoundedCornerShape(25.dp))
                .padding(6.dp), verticalAlignment = Alignment.CenterVertically) {
                ComposerIconButton(Icons.Rounded.Add, PurplePrimary, { imgPicker.launch("image/*") }, big = true)
                OutlinedTextField(value = input, onValueChange = { input = it },
                    placeholder = { Text("Ask me anything…", fontSize = 14.sp, color = InkMuted) },
                    modifier = Modifier.weight(1f), maxLines = 4,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.Transparent, unfocusedBorderColor = Color.Transparent,
                        focusedContainerColor = Color.Transparent, unfocusedContainerColor = Color.Transparent))
                ComposerIconButton(Icons.Rounded.Monitor,
                    if (screenActive) PurplePrimary else InkDeep, onScreenToggle, active = screenActive)
                ComposerIconButton(
                    if (micState == "off") Icons.Rounded.Mic else Icons.Rounded.MicOff,
                    if (micState == "off") InkDeep else PurplePrimary, onMicToggle, active = micState != "off")
                Spacer(Modifier.width(4.dp))
                Box(Modifier.size(46.dp).clip(CircleShape).background(PurplePrimary)
                    .clickable(enabled = !busy && (input.isNotBlank() || pendingImage != null)) {
                        onSend(input.trim(), pendingImage); input = ""; pendingImage = null
                    }, contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.Send, null, tint = Color.White)
                }
            }
            Spacer(Modifier.height(4.dp))
            Text(text = when (micState) {
                "wake" -> "Listening for wake phrase"
                "wake-detected" -> "Wake phrase detected — say your command"
                "processing" -> "Processing voice command"
                "off" -> if (screenActive) "Screen capture active — screenshots only on request"
                         else "SARTHI can make mistakes. Verify important information."
                else -> micState
            }, fontSize = 10.sp, color = InkMuted, modifier = Modifier.fillMaxWidth(),
               textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun MessageRow(msg: ChatMessage) {
    val isUser = msg.role == "user"
    Row(Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.Top) {
        if (!isUser) { BrandOrb(44.dp); Spacer(Modifier.width(10.dp)) }
        Column(Modifier.widthIn(max = 360.dp).clip(
            if (isUser) RoundedCornerShape(22.dp, 22.dp, 8.dp, 22.dp) else RoundedCornerShape(17.dp))
            .background(if (isUser) BubbleUserA else BubbleAssistant)
            .border(1.dp, if (isUser) Color(0xFF879CF3).copy(alpha = 0.56f)
                     else BorderLavender.copy(alpha = 0.28f),
                if (isUser) RoundedCornerShape(22.dp, 22.dp, 8.dp, 22.dp) else RoundedCornerShape(17.dp))
            .padding(horizontal = 14.dp, vertical = 10.dp)) {
            msg.imageUri?.let { uri ->
                AsyncImage(model = uri, contentDescription = null,
                    modifier = Modifier.fillMaxWidth().heightIn(max = 200.dp).clip(RoundedCornerShape(10.dp)),
                    contentScale = ContentScale.Crop)
                Spacer(Modifier.height(6.dp))
            }
            Text(msg.content, fontSize = 13.sp, color = InkDeep, lineHeight = 19.sp)
        }
    }
}

@Composable
private fun ComposerIconButton(icon: androidx.compose.ui.graphics.vector.ImageVector,
                              tint: Color, onClick: () -> Unit,
                              active: Boolean = false, big: Boolean = false) {
    val size = if (big) 46.dp else 42.dp
    Box(Modifier.size(size).clip(CircleShape)
        .background(if (active) Color(0xFFE9E1FF) else Color(0xFFF3F1FF))
        .border(1.dp, BorderLavender.copy(alpha = 0.3f), CircleShape)
        .clickable { onClick() }, contentAlignment = Alignment.Center) {
        Icon(icon, null, tint = tint, modifier = Modifier.size(21.dp))
    }
}
