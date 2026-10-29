package com.feeling.koreansigns

import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import com.feeling.koreansigns.core.domain.CardId

fun Modifier.studySwipe(
    card: CardId,
    enabled: Boolean,
    onDrag: (Float) -> Unit,
    onFinish: (Boolean) -> Unit,
): Modifier =
    if (!enabled) {
        this
    } else {
        pointerInput(card) {
            detectHorizontalDragGestures(
                onDragEnd = { onFinish(false) },
                onDragCancel = { onFinish(true) },
                onHorizontalDrag = { change, amount ->
                    change.consume()
                    onDrag(amount)
                },
            )
        }
    }
