package com.sarthi.ai.ui.theme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val SarthiColors = lightColorScheme(
    primary = PurplePrimary, onPrimary = Color.White,
    background = PageBg, onBackground = InkDeep,
    surface = CardBg, onSurface = InkDeep, secondary = PurpleDark
)

@Composable
fun SarthiTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = SarthiColors, typography = SarthiType, content = content)
}
