@file:Suppress("FunctionNaming", "ktlint:standard:function-naming")

package com.feeling.koreansigns

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import com.feeling.koreansigns.core.domain.CategoryId
import com.feeling.koreansigns.core.domain.ReviewFilter
import com.feeling.koreansigns.core.ui.FeelingAccent
import com.feeling.koreansigns.core.ui.FeelingHeader
import com.feeling.koreansigns.LocalizedText as Text

private const val LARGE_FONT = 1.5f

@Composable
@OptIn(ExperimentalLayoutApi::class)
internal fun HomeTiles(
    state: AppState,
    model: FeelingViewModel,
) {
    val favorites = state.library.progress.count { it.favorite }
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        maxItemsInEachRow = if (LocalDensity.current.fontScale >= LARGE_FONT) 1 else 2,
    ) {
        HomeTile("★", "My favorites", "$favorites cards", Modifier.weight(1f)) {
            model.reviewFilter(ReviewFilter.FAVORITES)
            model.navigate(Screen.REVIEW)
        }
        HomeTile("✎", "Sign quiz", "Daily 5 questions", Modifier.weight(1f)) { model.navigate(Screen.QUIZ) }
        HomeTile("◎", "Sign camera", "Read a sign offline", Modifier.weight(1f)) { model.navigate(Screen.CAMERA) }
    }
}

@Composable
private fun HomeTile(
    symbol: String,
    title: String,
    detail: String,
    modifier: Modifier,
    onClick: () -> Unit,
) {
    Card(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            androidx.compose.material3.Text(
                symbol,
                color = FeelingAccent,
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.clearAndSetSemantics { },
            )
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(detail, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
internal fun PhraseCard(
    category: CategoryId,
    locale: String,
) {
    Card(
        Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Useful Korean here", style = MaterialTheme.typography.titleMedium)
            TravelPhrases.forCategory(category).forEach { phrase ->
                Column {
                    androidx.compose.material3.Text(phrase.korean, style = MaterialTheme.typography.titleSmall)
                    androidx.compose.material3.Text(
                        listOfNotNull(phrase.romanization, phrase.translations[locale]).joinToString(" · "),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        }
    }
}

@Composable
internal fun FavoriteStar(
    favorite: Boolean,
    enabled: Boolean,
    onFavorite: () -> Unit,
    modifier: Modifier,
) {
    TextButton(onClick = onFavorite, enabled = enabled, modifier = modifier.padding(8.dp)) {
        Text(
            if (favorite) "★ Saved favorite" else "☆ Add favorite",
            modifier =
                Modifier
                    .background(Color.White.copy(alpha = .9f), RoundedCornerShape(16.dp))
                    .padding(horizontal = 10.dp, vertical = 4.dp),
        )
    }
}

@Composable
internal fun HomeHero(
    state: AppState,
    model: FeelingViewModel,
) {
    Card(
        Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = FeelingHeader, contentColor = Color.White),
    ) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("안녕하세요 · annyeonghaseyo", color = Color.White, style = MaterialTheme.typography.labelLarge)
            Text("What will you recognize today?", color = Color.White, style = MaterialTheme.typography.headlineSmall)
            Card(
                Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "TODAY'S KOREA SET",
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.labelLarge,
                    )
                    Text("${state.library.settings.sessionSize.value} signs · A fresh mix for your trip")
                    Button(enabled = !state.busy, onClick = { model.start() }, modifier = Modifier.fillMaxWidth()) {
                        Text("Start / resume learning")
                    }
                }
            }
            HomeTiles(state, model)
        }
    }
}

@Composable
internal fun DragBadge(
    known: Boolean,
    modifier: Modifier,
) {
    Text(
        if (known) "✓ I KNOW" else "✕ NOT YET",
        modifier = modifier.background(MaterialTheme.colorScheme.surface).padding(8.dp),
        style = MaterialTheme.typography.titleLarge,
    )
}
