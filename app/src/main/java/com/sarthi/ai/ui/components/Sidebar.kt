package com.sarthi.ai.ui.components
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sarthi.ai.ui.theme.*

data class NavItem(val route: String, val label: String, val icon: ImageVector)

val mainNav = listOf(
    NavItem("dashboard", "Dashboard", Icons.Rounded.Home),
    NavItem("history", "Conversation History", Icons.Rounded.History),
    NavItem("smart_home", "Smart Home", Icons.Rounded.Lightbulb),
    NavItem("settings", "Settings", Icons.Rounded.Settings)
)
val settingsSubNav = listOf(
    NavItem("api_keys", "API Keys", Icons.Rounded.Key),
    NavItem("voice_settings", "Voice Settings", Icons.Rounded.Mic),
    NavItem("esp32", "ESP32 Settings", Icons.Rounded.Memory),
    NavItem("profile", "Profile & Activity", Icons.Rounded.Person)
)

@Composable
fun Sidebar(currentRoute: String, onNavigate: (String) -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.width(220.dp).fillMaxHeight().padding(8.dp)
            .clip(RoundedCornerShape(27.dp)).background(CardBg)
            .border(1.dp, BorderLavender.copy(alpha = 0.42f), RoundedCornerShape(27.dp))
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 10.dp, vertical = 14.dp)
    ) {
        Column(Modifier.fillMaxWidth().padding(bottom = 14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            BrandOrb(); Spacer(Modifier.height(6.dp))
            Text("SARTHI AI", fontSize = 19.sp, fontWeight = FontWeight.ExtraBold, color = InkDeep)
            Text("Your Intelligent Companion", fontSize = 11.sp, color = InkMuted)
        }
        HorizontalDivider(color = BorderLavender.copy(alpha = 0.2f))
        Spacer(Modifier.height(10.dp))
        mainNav.forEach { NavButton(it, currentRoute == it.route) { onNavigate(it.route) } }
        HorizontalDivider(color = BorderLavender.copy(alpha = 0.2f), modifier = Modifier.padding(vertical = 10.dp))
        Text("SETTINGS", fontSize = 10.sp, color = InkMuted, fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp))
        settingsSubNav.forEach { NavButton(it, currentRoute == it.route) { onNavigate(it.route) } }
        Spacer(Modifier.height(20.dp))
    }
}

@Composable
private fun NavButton(item: NavItem, active: Boolean, onClick: () -> Unit) {
    val bg = if (active) CardBgAlt else CardBg
    val borderColor = if (active) PurplePrimary.copy(alpha = 0.5f) else BorderLavender.copy(alpha = 0.15f)
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp).clip(RoundedCornerShape(25.dp))
            .background(bg).border(1.dp, borderColor, RoundedCornerShape(25.dp))
            .clickable { onClick() }.padding(horizontal = 12.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(item.icon, null, tint = if (active) PurplePrimary else InkDeep, modifier = Modifier.size(19.dp))
        Spacer(Modifier.width(10.dp))
        Text(item.label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold,
            color = if (active) PurplePrimary else InkDeep)
    }
}
