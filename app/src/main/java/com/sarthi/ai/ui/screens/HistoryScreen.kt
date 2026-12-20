package com.sarthi.ai.ui.screens
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Message
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sarthi.ai.data.ConversationEntity
import com.sarthi.ai.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun HistoryScreen(items: List<ConversationEntity>,
                  onOpen: (ConversationEntity) -> Unit, onClear: () -> Unit) {
    Column(Modifier.fillMaxSize().background(PageBg).padding(20.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Conversation History", fontSize = 21.sp, fontWeight = FontWeight.ExtraBold, color = InkDeep)
            Spacer(Modifier.weight(1f))
            if (items.isNotEmpty()) {
                Row(Modifier.clip(RoundedCornerShape(10.dp)).background(Color(0xFFFFF0F3))
                    .clickable { onClear() }.padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Delete, null, tint = Danger, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Clear", color = Danger, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        if (items.isEmpty()) {
            Text("No conversations saved yet.", color = InkMuted, fontSize = 13.sp)
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(items) { item ->
                    val date = SimpleDateFormat("d MMM yyyy HH:mm", Locale.ENGLISH).format(Date(item.savedAt))
                    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(CardBg)
                        .border(1.dp, BorderLavender.copy(alpha = 0.3f), RoundedCornerShape(14.dp))
                        .clickable { onOpen(item) }.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Message, null, tint = PurplePrimary, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(item.title, fontWeight = FontWeight.SemiBold, fontSize = 13.sp,
                                color = InkDeep, maxLines = 1)
                            Text(date, fontSize = 10.sp, color = InkMuted)
                        }
                    }
                }
            }
        }
    }
}
