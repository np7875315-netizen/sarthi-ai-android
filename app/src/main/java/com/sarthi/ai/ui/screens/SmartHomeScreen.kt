package com.sarthi.ai.ui.screens
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sarthi.ai.ui.theme.*

data class Device(val name: String, val key: String, val icon: ImageVector,
                  val actions: List<Pair<String, String>>, val kind: String)

val devices = listOf(
    Device("Inside Light", "INSIDE_LIGHT", Icons.Rounded.Lightbulb,
        listOf("ON" to "INSIDE_LIGHT_ON", "OFF" to "INSIDE_LIGHT_OFF"), "Output control"),
    Device("Outside Light", "OUTSIDE_LIGHT", Icons.Rounded.Lightbulb,
        listOf("ON" to "OUTSIDE_LIGHT_ON", "OFF" to "OUTSIDE_LIGHT_OFF"), "Output control"),
    Device("Fan", "FAN", Icons.Rounded.Air,
        listOf("ON" to "FAN_ON", "OFF" to "FAN_OFF"), "Output control"),
    Device("Door", "DOOR", Icons.Rounded.DoorFront,
        listOf("OPEN" to "DOOR_OPEN", "CLOSE" to "DOOR_CLOSE"), "Servo actuator"),
    Device("Window", "WINDOW", Icons.Rounded.Window,
        listOf("OPEN" to "WINDOW_OPEN", "CLOSE" to "WINDOW_CLOSE"), "Servo actuator")
)

@Composable
fun SmartHomeScreen(simulation: Boolean, onCommand: (String) -> Unit) {
    Column(Modifier.fillMaxSize().background(PageBg).padding(20.dp)) {
        Text("Smart Home", fontSize = 21.sp, fontWeight = FontWeight.ExtraBold, color = InkDeep)
        Spacer(Modifier.height(6.dp))
        Text("Control your low-voltage ESP32 model.", fontSize = 12.sp, color = InkMuted)
        Spacer(Modifier.height(10.dp))
        Box(Modifier.clip(RoundedCornerShape(30.dp))
            .background(if (simulation) Color(0xFFFFF8E8) else Color(0xFFF4EFFF))
            .border(1.dp, if (simulation) Color(0xFFDFC58E) else Color(0xFFC6B6F5), RoundedCornerShape(30.dp))
            .padding(horizontal = 12.dp, vertical = 6.dp)) {
            Text(if (simulation) "Simulation mode" else "ESP32 live connection",
                fontSize = 11.sp, fontWeight = FontWeight.SemiBold,
                color = if (simulation) Color(0xFF886324) else Color(0xFF5A3BB0))
        }
        Spacer(Modifier.height(18.dp))
        LazyVerticalGrid(columns = GridCells.Fixed(2),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f)) {
            items(devices) { dev -> DeviceCard(dev, onCommand) }
        }
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
            .background(Color(0xFFF4F1FF)).border(1.dp, Color(0xFFC9C1F2), RoundedCornerShape(14.dp))
            .padding(12.dp), verticalAlignment = Alignment.Top) {
            Icon(Icons.Rounded.Shield, null, tint = PurplePrimary, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Prototype safety: use a low-voltage supply and a driver for the fan. Never power motors directly from ESP32 GPIO.",
                fontSize = 11.sp, color = Color(0xFF565C91), lineHeight = 16.sp)
        }
    }
}

@Composable
private fun DeviceCard(dev: Device, onCommand: (String) -> Unit) {
    Column(Modifier.clip(RoundedCornerShape(17.dp)).background(CardBg)
        .border(1.dp, BorderLavender.copy(alpha = 0.27f), RoundedCornerShape(17.dp)).padding(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(42.dp).clip(RoundedCornerShape(13.dp)).background(Color(0xFFEEE9FF))
                .border(1.dp, Color(0xFFD0C7FA), RoundedCornerShape(13.dp)),
                contentAlignment = Alignment.Center) {
                Icon(dev.icon, null, tint = PurplePrimary, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.width(10.dp))
            Column {
                Text(dev.name, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = InkDeep)
                Text(dev.kind, fontSize = 10.sp, color = InkMuted)
            }
        }
        Spacer(Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            dev.actions.forEach { (label, cmd) ->
                Box(Modifier.weight(1f).clip(RoundedCornerShape(9.dp)).background(Color(0xFFF2EEFF))
                    .border(1.dp, Color(0xFFC5B8F1), RoundedCornerShape(9.dp))
                    .clickable { onCommand(cmd) }.padding(vertical = 9.dp),
                    contentAlignment = Alignment.Center) {
                    Text(label, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = PurplePrimary)
                }
            }
        }
    }
}
