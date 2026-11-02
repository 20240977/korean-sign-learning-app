@file:Suppress("FunctionNaming", "ktlint:standard:function-naming")

package com.feeling.koreansigns

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import com.feeling.koreansigns.LocalizedText as Text

@Composable
fun StudyActions(
    state: AppState,
    model: FeelingViewModel,
) {
    val screen = state.navigation.screen
    if (screen !in setOf(Screen.STUDY, Screen.TUTORIAL, Screen.REVEAL, Screen.PRACTICE_RESULT)) return
    val view = LocalView.current
    Surface(shadowElevation = 4.dp) {
        Column(
            Modifier.fillMaxWidth().navigationBarsPadding().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (screen == Screen.STUDY || screen == Screen.TUTORIAL) {
                AnswerButtons(state.busy) {
                    if (state.library.settings.playback.hapticsEnabled) {
                        view.performHapticFeedback(android.view.HapticFeedbackConstants.VIRTUAL_KEY)
                    }
                    model.answer(it)
                }
            } else {
                val selected = state.study.selectedCard != null
                val practice = screen == Screen.PRACTICE_RESULT
                val session = state.study.session
                Button(
                    enabled = !state.busy,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        when {
                            practice -> model.start()
                            selected -> model.navigate(state.navigation.detailReturn)
                            else -> model.advance()
                        }
                    },
                ) {
                    Text(
                        when {
                            practice -> "Start my first set"
                            selected && state.navigation.detailReturn == Screen.CAMERA -> "Back to sign camera"
                            selected -> "Back to Review"
                            session?.index == session?.cardIds?.lastIndex -> "See results"
                            else -> "Next sign"
                        },
                    )
                }
            }
        }
    }
}
