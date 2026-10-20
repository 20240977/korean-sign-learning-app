package com.feeling.koreansigns.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Sky = Color(0xFF8FD0EE)
val SkyDark = Color(0xFF357DB4)
val SkySoft = Color(0xFFEAF7FC)
val Ink = Color(0xFF17212B)
val Muted = Color(0xFF66717F)
val Known = Color(0xFF18845B)
val NotYet = Color(0xFFBF4E4E)

private val FeelingColors = lightColorScheme(
    primary = SkyDark,
    onPrimary = Color.White,
    primaryContainer = SkySoft,
    onPrimaryContainer = Ink,
    secondary = Known,
    error = NotYet,
    background = Color(0xFFF7FBFD),
    surface = Color.White,
    onBackground = Ink,
    onSurface = Ink,
    outline = Color(0xFFD6E5EB)
)

@Composable
fun FeelingTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = FeelingColors, content = content)
}
