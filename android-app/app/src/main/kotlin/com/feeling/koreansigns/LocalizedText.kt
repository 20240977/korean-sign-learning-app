package com.feeling.koreansigns

import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import com.feeling.koreansigns.core.domain.InterfaceLocalization

val LocalInterfaceCopy = staticCompositionLocalOf<Map<String, String>> { emptyMap() }

@Composable
@Suppress("FunctionNaming", "ktlint:standard:function-naming")
fun LocalizedText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    style: TextStyle = LocalTextStyle.current,
) {
    Text(InterfaceLocalization.translate(text, LocalInterfaceCopy.current), modifier, color, style = style)
}
