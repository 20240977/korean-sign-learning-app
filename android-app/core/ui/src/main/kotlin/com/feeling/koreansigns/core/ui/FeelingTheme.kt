package com.feeling.koreansigns.core.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Dark blue keeps white button labels readable against the requested pale blue background.
private const val PRIMARY_COLOR = 0xFF006B96
private const val BACKGROUND_COLOR = 0xFFE8F7FF
private const val CONTENT_COLOR = 0xFF173247
private const val PRIMARY_CONTAINER = 0xFFE8F7FF
private const val SECONDARY_CONTAINER = 0xFFDCF7EF

private val FeelingColors =
    lightColorScheme(
        primary = Color(PRIMARY_COLOR),
        onPrimary = Color.White,
        primaryContainer = Color(PRIMARY_CONTAINER),
        onPrimaryContainer = Color(CONTENT_COLOR),
        secondaryContainer = Color(SECONDARY_CONTAINER),
        onSecondaryContainer = Color(CONTENT_COLOR),
        background = Color(BACKGROUND_COLOR),
        onBackground = Color(CONTENT_COLOR),
        surface = Color.White,
        onSurface = Color(CONTENT_COLOR),
    )

@Composable
@Suppress("FunctionNaming", "ktlint:standard:function-naming")
fun FeelingTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = FeelingColors,
        content = content,
    )
}
