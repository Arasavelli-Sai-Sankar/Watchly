package com.watchly.tv.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Colors = darkColorScheme(
    primary = Violet,
    background = DeepBlack,
    surface = Navy,
    onBackground = Color.White,
    onSurface = Color.White,
    onSurfaceVariant = TextGrey
)

@Composable
fun WatchlyTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = Colors, typography = Typography, content = content)
}
