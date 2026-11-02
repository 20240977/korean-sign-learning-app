package com.feeling.koreansigns

import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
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

// Upward swipe saves the card as a favorite; a short or downward drag does nothing.
fun Modifier.favoriteSwipe(
    card: CardId,
    enabled: Boolean,
    threshold: () -> Float,
    onFavorite: () -> Unit,
): Modifier =
    if (!enabled) {
        this
    } else {
        pointerInput(card) {
            var travel = 0f
            detectVerticalDragGestures(
                onDragStart = { travel = 0f },
                onDragEnd = { if (-travel >= threshold()) onFavorite() },
                onDragCancel = { travel = 0f },
                onVerticalDrag = { change, amount ->
                    change.consume()
                    travel += amount
                },
            )
        }
    }
