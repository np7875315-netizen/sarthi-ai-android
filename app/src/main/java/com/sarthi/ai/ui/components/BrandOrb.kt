package com.sarthi.ai.ui.components
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun BrandOrb(size: Dp = 78.dp) {
    Box(
        modifier = Modifier.size(size).shadow(12.dp, CircleShape).clip(CircleShape)
            .background(Brush.radialGradient(listOf(
                Color(0xFFFFFFFF), Color(0xFFF8F7FF), Color(0xFFC3C5FF),
                Color(0xFF8D7BF3), Color(0xFFDEDBFF)
            ))),
        contentAlignment = Alignment.Center
    ) {
        Text("S", color = Color(0xFF6040E8),
            fontSize = (size.value * 0.72f).sp,
            fontWeight = FontWeight.ExtraBold,
            fontFamily = FontFamily.Serif, fontStyle = FontStyle.Italic)
    }
}
