package dev.windhauk.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Ink = Color(0xFFFFFFFF)
val Void = Color(0xFF000000)

private val WindhaukScheme = darkColorScheme(
    primary = Ink,
    onPrimary = Void,
    secondary = Ink,
    onSecondary = Void,
    background = Void,
    onBackground = Ink,
    surface = Void,
    onSurface = Ink
)

@Composable
fun WindhaukTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = WindhaukScheme, content = content)
}
