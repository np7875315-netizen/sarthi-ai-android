package com.sarthi.ai.ui.components
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sarthi.ai.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun TopBar(title: String, profileInitial: Char, onMenuClick: () -> Unit,
           onProfileClick: () -> Unit, online: Boolean = true, modifier: Modifier = Modifier) {
    val dateLabel = SimpleDateFormat("d MMM yyyy", Locale.ENGLISH).format(Date())
    Row(
        modifier = modifier.fillMaxWidth().height(62.dp)
            .background(CardBg.copy(alpha = 0.55f)).padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onMenuClick) { Icon(Icons.Rounded.Menu, null, tint = InkDeep) }
        Text("✦", color = PurplePrimary, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
        Spacer(Modifier.width(8.dp))
        Text(title, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, color = InkDeep)
        Spacer(Modifier.weight(1f))
        if (online) {
            Box(Modifier.size(9.dp).clip(CircleShape).background(Success))
            Spacer(Modifier.width(6.dp))
            Text("Online", fontSize = 11.sp, color = Success, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.width(14.dp))
        }
        Icon(Icons.Rounded.CalendarMonth, null, tint = PurpleDark, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(5.dp))
        Text(dateLabel, fontSize = 11.sp, color = InkDeep, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.width(14.dp))
        Box(Modifier.size(38.dp).clip(CircleShape).background(PurplePrimary)
            .border(1.dp, Color.White.copy(alpha = 0.85f), CircleShape).clickable(onClick = onProfileClick),
            contentAlignment = Alignment.Center) {
            Text(profileInitial.toString(), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
    }
}
