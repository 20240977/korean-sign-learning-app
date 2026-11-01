@file:Suppress("FunctionNaming", "ktlint:standard:function-naming")

package com.feeling.koreansigns

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.feeling.koreansigns.core.domain.LocaleResolutionPolicy
import com.feeling.koreansigns.core.domain.ReviewFilter
import com.feeling.koreansigns.core.domain.StatisticsPolicy
import com.feeling.koreansigns.core.domain.VoiceProvider
import java.time.ZoneId
import com.feeling.koreansigns.LocalizedText as Text

@Composable
@OptIn(ExperimentalLayoutApi::class)
fun ReviewScreen(
    state: AppState,
    model: FeelingViewModel,
) {
    Text("Review", style = MaterialTheme.typography.headlineLarge)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        ReviewFilter.entries.forEach { filter ->
            FilterChip(state.navigation.reviewFilter == filter, onClick = {
                model.reviewFilter(filter)
            }, label = { Text(filter.name.replace('_', ' ')) })
        }
    }
    val cards = model.reviewCards()
    if (cards.isEmpty()) {
        Text("Nothing here yet. Learn signs or save a favorite to see it here.")
        Button(onClick = { model.start() }) { Text("Start learning") }
    } else {
        Button(onClick = { model.start(review = true) }) { Text("Review a set (${cards.size} available)") }
        cards.forEach { card ->
            OutlinedButton(onClick = { model.selectCard(card.content.id) }, modifier = Modifier.fillMaxWidth()) {
                AsyncImage(
                    model = "file:///android_asset/${card.content.imagePath}",
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(56.dp),
                )
                Column(Modifier.weight(1f).padding(8.dp)) {
                    Text(card.content.korean, style = MaterialTheme.typography.titleLarge)
                    Text(LocaleResolutionPolicy.resolve(state.library.settings.locale, card.translations).meaning)
                    Text(card.content.category.name, style = MaterialTheme.typography.labelLarge)
                    if (state.library.progress.any { it.cardId == card.content.id && it.favorite }) {
                        Text("★ Saved favorite")
                    }
                }
            }
        }
    }
}

@Composable
fun ProgressScreen(state: AppState) {
    val summary = StatisticsPolicy.summarize(state.library.history, System.currentTimeMillis(), ZoneId.systemDefault())
    Text("Your progress", style = MaterialTheme.typography.headlineLarge)
    Text("Today: ${summary.todayCards} signs · Last 7 days: ${summary.weekCards} unique signs")
    Text("Streak: ${summary.streakDays} days · Completed sessions: ${summary.completedSessions}")
    Text("Mastered: ${state.library.progress.count { it.mastered }} / ${state.library.cards.size}")
    val maximum = summary.days.maxOfOrNull { it.answers }?.coerceAtLeast(1) ?: 1
    summary.days.forEach { day ->
        Text("${day.date}: ${day.answers} answers")
        LinearProgressIndicator(progress = { day.answers.toFloat() / maximum }, modifier = Modifier.fillMaxWidth())
    }
    StatisticsPolicy.categories(state.library.cards.map { it.content }, state.library.progress).forEach { category ->
        Text(category.category.name, style = MaterialTheme.typography.titleLarge)
        Text("${category.total} signs · ${category.mastered} mastered")
        LinearProgressIndicator(progress = { category.fraction }, modifier = Modifier.fillMaxWidth())
    }
}

@Composable
fun SettingsScreen(
    state: AppState,
    model: FeelingViewModel,
) {
    val settings = state.library.settings
    Text("Settings", style = MaterialTheme.typography.headlineLarge)
    LanguageChoices(state, model)
    Text("Offline pronunciation", style = MaterialTheme.typography.titleLarge)
    VoiceProvider.entries.filter { it != VoiceProvider.LEGACY }.forEach { provider ->
        val count =
            state.library.cards.count { card ->
                card.audioSources.any { it.provider == provider && it.verified }
            }
        FilterChip(
            settings.playback.voiceProvider == provider,
            enabled = count > 0,
            onClick = { model.settings { it.copy(playback = it.playback.copy(voiceProvider = provider)) } },
            label = { Text("$provider · $count downloaded") },
        )
    }
    Text("Missing voices fall back to another verified offline recording.")
    SettingToggle("Auto-play pronunciation", settings.playback.autoplayEnabled) { value ->
        model.settings { it.copy(playback = it.playback.copy(autoplayEnabled = value)) }
    }
    SettingToggle("Haptic feedback", settings.playback.hapticsEnabled) { value ->
        model.settings { it.copy(playback = it.playback.copy(hapticsEnabled = value)) }
    }
    SettingToggle("Anonymous analytics (no transmission in this build)", settings.analyticsConsent) { value ->
        model.settings { it.copy(analyticsConsent = value) }
    }
    Text("Interests", style = MaterialTheme.typography.titleLarge)
    InterestChoices(state, model)
    TextButton(onClick = { model.navigate(Screen.ABOUT) }) { Text("About Feeling") }
    OutlinedButton(onClick = { model.dialog(Dialog.RESET) }) { Text("Reset learning data") }
}

@Composable
private fun SettingToggle(
    label: String,
    value: Boolean,
    onChange: (Boolean) -> Unit,
) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = 48.dp).toggleable(
            value = value,
            role = Role.Switch,
            onValueChange = onChange,
        ),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
    ) {
        Text(label, modifier = Modifier.weight(1f))
        Switch(checked = value, onCheckedChange = null)
    }
}
