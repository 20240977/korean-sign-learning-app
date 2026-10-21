package com.feeling.koreansigns.core.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private const val PRIMARY_COLOR = 0xFFAE3115
private const val BACKGROUND_COLOR = 0xFFF9F9FF
private const val CONTENT_COLOR = 0xFF141B2B

private val FeelingColors =
    lightColorScheme(
        primary = Color(PRIMARY_COLOR),
        onPrimary = Color.White,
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
