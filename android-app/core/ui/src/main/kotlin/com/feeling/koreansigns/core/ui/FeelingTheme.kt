package com.feeling.koreansigns.core.ui

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

// Soft lavender palette for the 20–30s audience. Deep purple keeps white labels readable (contrast > 7:1);
// the peach accent marks secondary actions such as favorites and quiz rewards.
private const val PRIMARY_COLOR = 0xFF5B3A9E
private const val PRIMARY_CONTAINER = 0xFFEDE5FA
private const val BACKGROUND_COLOR = 0xFFF6F2FC
private const val CONTENT_COLOR = 0xFF2D2242
private const val MUTED_CONTENT = 0xFF6E6487
private const val ACCENT_COLOR = 0xFFE59B85
private const val ACCENT_CONTAINER = 0xFFFBE7E0
private const val OUTLINE_COLOR = 0xFFCFC4E6

private const val HEADER_COLOR = 0xFF4B2C8C

val FeelingHeader = Color(HEADER_COLOR)
val FeelingAccent = Color(ACCENT_COLOR)

private val FeelingColors =
    lightColorScheme(
        primary = Color(PRIMARY_COLOR),
        onPrimary = Color.White,
        primaryContainer = Color(PRIMARY_CONTAINER),
        onPrimaryContainer = Color(CONTENT_COLOR),
        secondary = Color(ACCENT_COLOR),
        onSecondary = Color(CONTENT_COLOR),
        secondaryContainer = Color(ACCENT_CONTAINER),
        onSecondaryContainer = Color(CONTENT_COLOR),
        tertiary = Color(PRIMARY_COLOR),
        background = Color(BACKGROUND_COLOR),
        onBackground = Color(CONTENT_COLOR),
        surface = Color.White,
        onSurface = Color(CONTENT_COLOR),
        surfaceVariant = Color(PRIMARY_CONTAINER),
        onSurfaceVariant = Color(MUTED_CONTENT),
        surfaceContainer = Color.White,
        surfaceContainerHigh = Color.White,
        outline = Color(OUTLINE_COLOR),
        outlineVariant = Color(PRIMARY_CONTAINER),
    )

private val FeelingShapes =
    Shapes(
        small = RoundedCornerShape(12.dp),
        medium = RoundedCornerShape(20.dp),
        large = RoundedCornerShape(28.dp),
    )

@Composable
@Suppress("FunctionNaming", "ktlint:standard:function-naming")
fun FeelingTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = FeelingColors,
        shapes = FeelingShapes,
        content = content,
    )
}
