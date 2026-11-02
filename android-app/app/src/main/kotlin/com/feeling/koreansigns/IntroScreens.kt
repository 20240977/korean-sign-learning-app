@file:Suppress("FunctionNaming", "ktlint:standard:function-naming")

package com.feeling.koreansigns

import android.os.SystemClock
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.feeling.koreansigns.core.domain.LocaleTag
import kotlinx.coroutines.delay
import com.feeling.koreansigns.LocalizedText as Text

private const val INTRO_MILLIS = 1_000L

// Papago-style launch intro: the magpie mascot and the rounded "Feeling" wordmark, then on to the app.
@Composable
fun IntroScreen(
    state: AppState,
    model: FeelingViewModel,
) {
    // Wait for the first drawn frame; a cold start can take a while to draw.
    var shownAt by remember { mutableLongStateOf(0L) }
    LaunchedEffect(Unit) {
        withFrameNanos { }
        withFrameNanos { }
        shownAt = SystemClock.elapsedRealtime()
    }
    LaunchedEffect(state.ready, shownAt) {
        if (state.ready && shownAt > 0) {
            // Start-up work can skip frames, so always give the visible intro a full second once content is ready.
            delay(INTRO_MILLIS)
            model.finishIntro()
        }
    }
    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Image(painterResource(R.drawable.intro_mascot), null, Modifier.size(200.dp))
            Image(painterResource(R.drawable.intro_wordmark), "Feeling", Modifier.width(190.dp))
        }
    }
}

@Composable
fun WelcomeScreen(model: FeelingViewModel) {
    Column(
        Modifier.fillMaxWidth().padding(top = 160.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        Text(
            "Learn Korean the easy way!",
            modifier = Modifier.fillMaxWidth(),
            style = MaterialTheme.typography.headlineMedium.copy(textAlign = TextAlign.Center),
        )
        Spacer(Modifier.height(8.dp))
        Button(onClick = { model.navigate(Screen.LANGUAGE) }, modifier = Modifier.fillMaxWidth().height(56.dp)) {
            Text("Get started", style = MaterialTheme.typography.titleMedium)
        }
    }
}

private val LANGUAGES = listOf("en" to "English", "ko" to "한국어", "ja" to "日本語", "zh-Hans" to "中文 (简体)")

@Composable
fun LanguageScreen(
    state: AppState,
    model: FeelingViewModel,
) {
    Text("Choose your language", style = MaterialTheme.typography.headlineMedium)
    LANGUAGES.forEach { (tag, label) ->
        val chosen = state.library.settings.locale.value == tag
        Card(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .selectable(chosen, role = Role.RadioButton) {
                        model.settings { it.copy(locale = LocaleTag(tag)) }
                    },
            shape = RoundedCornerShape(20.dp),
            colors =
                CardDefaults.cardColors(
                    containerColor = if (chosen) MaterialTheme.colorScheme.primaryContainer else Color.White,
                ),
            border =
                if (chosen) {
                    androidx.compose.foundation.BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
                } else {
                    null
                },
        ) {
            Row(Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                androidx.compose.material3.Text(label, Modifier.weight(1f), style = MaterialTheme.typography.titleLarge)
                if (chosen) androidx.compose.material3.Text("✓", color = MaterialTheme.colorScheme.primary)
            }
        }
    }
    Button(
        onClick = { model.completeOnboarding() },
        enabled = !state.busy,
        modifier = Modifier.fillMaxWidth().height(56.dp),
    ) { Text("Next", style = MaterialTheme.typography.titleMedium) }
}
