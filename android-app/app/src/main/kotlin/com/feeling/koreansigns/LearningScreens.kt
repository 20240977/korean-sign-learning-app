@file:Suppress("FunctionNaming", "ktlint:standard:function-naming")

package com.feeling.koreansigns

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.compose.SubcomposeAsyncImage
import com.feeling.koreansigns.core.domain.AnswerInput
import com.feeling.koreansigns.core.domain.CategoryId
import com.feeling.koreansigns.core.domain.InterfaceLocalization
import com.feeling.koreansigns.core.domain.LearningCard
import com.feeling.koreansigns.core.domain.LocaleResolutionPolicy
import com.feeling.koreansigns.core.domain.RecallAnswer
import kotlin.math.roundToInt
import com.feeling.koreansigns.LocalizedText as Text

private const val HERO_ASPECT = 1.4f
private const val STACK_ASPECT = 1.05f
private const val CARD_ASPECT = 1.1f
private const val CARD_ROTATION = 16f
private const val STACK_OFFSET = 9
private const val STACK_SCALE = .03f
private const val STACK_ALPHA = .5f
private const val MILLIS_PER_SECOND = 1000
private const val LARGE_FONT_SCALE = 1.5f
private const val CARD_RETURN_MILLIS = 150
private const val FAVORITE_SWIPE = .2f

@Composable
fun OnboardingScreen(
    state: AppState,
    model: FeelingViewModel,
) {
    LanguageChoices(state, model)
    if (state.navigation.screen == Screen.WELCOME) {
        Text("Read Korea. Feel at home.", style = MaterialTheme.typography.headlineLarge)
        Text("Real signs · Quick swipes · Offline audio")
        state.library.cards.firstOrNull()?.let {
            AsyncImage(
                "file:///android_asset/${it.content.imagePath}",
                InterfaceLocalization.translate("Korean sign preview", LocalInterfaceCopy.current),
                Modifier.fillMaxWidth().aspectRatio(HERO_ASPECT).clip(RoundedCornerShape(24.dp)),
                contentScale = ContentScale.Fit,
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Button(
                onClick = { model.navigate(Screen.INTERESTS) },
                modifier = Modifier.weight(1f),
            ) { Text("Get started") }
            TextButton(onClick = { model.navigate(Screen.TUTORIAL) }) { Text("Skip") }
        }
    } else {
        Text("What signs do you want to recognize first?", style = MaterialTheme.typography.headlineMedium)
        Text("Choose at least one. You can change this later.")
        InterestChoices(state, model)
        Button(
            enabled =
                state.library.settings.interests
                    .isNotEmpty() &&
                    !state.busy,
            onClick = { model.navigate(Screen.TUTORIAL) },
            modifier = Modifier.fillMaxWidth(),
        ) { Text("Continue") }
    }
}

@Composable
fun InterestChoices(
    state: AppState,
    model: FeelingViewModel,
) {
    CategoryId.entries.forEach { category ->
        val selected = category in state.library.settings.interests
        FilterChip(selected, onClick = {
            model.settings {
                it.copy(interests = if (selected) it.interests - category else it.interests + category)
            }
        }, label = { Text(category.name.lowercase().replaceFirstChar { it.uppercase() }) })
    }
}

@Composable
fun HomeScreen(
    state: AppState,
    model: FeelingViewModel,
) {
    HomeHero(state, model)
    Text("Choose a category", style = MaterialTheme.typography.titleLarge)
    CategoryId.entries.forEach { category ->
        val cards = state.library.cards.filter { it.content.category == category }
        val mastered =
            state.library.progress.count {
                it.mastered &&
                    cards.any { c -> c.content.id == it.cardId }
            }
        Card(
            onClick = { model.dialog(Dialog.CATEGORY, category) },
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        ) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(category.name, style = MaterialTheme.typography.titleMedium)
                LinearProgressIndicator(
                    progress = { if (cards.isEmpty()) 0f else mastered.toFloat() / cards.size },
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(4.dp)),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.primaryContainer,
                    drawStopIndicator = {},
                )
                Text(
                    "${cards.size} signs · $mastered mastered",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
    }
    val due = state.library.progress.count { it.lastAnswer == RecallAnswer.NOT_YET }
    if (due > 0) TextButton(onClick = { model.navigate(Screen.REVIEW) }) { Text("Review due · $due signs") }
}

@Composable
fun StudyScreen(
    state: AppState,
    model: FeelingViewModel,
) {
    val card = model.currentCard() ?: return
    val reveal = state.navigation.screen in setOf(Screen.REVEAL, Screen.PRACTICE_RESULT)
    val session = state.study.session
    val tutorial = state.navigation.screen in setOf(Screen.TUTORIAL, Screen.PRACTICE_RESULT)
    val view = LocalView.current

    fun answer(
        value: RecallAnswer,
        input: AnswerInput = AnswerInput.BUTTON,
    ) {
        if (!state.busy) {
            if (state.library.settings.playback.hapticsEnabled) {
                view.performHapticFeedback(
                    android.view.HapticFeedbackConstants.VIRTUAL_KEY,
                )
            }
            model.answer(value, input)
        }
    }
    if (!tutorial && state.study.selectedCard == null && session != null) {
        TextButton(onClick = { model.dialog(Dialog.LEAVE) }) { Text("Close session") }
        Text("${session.index + 1} / ${session.cardIds.size}")
        LinearProgressIndicator(
            progress = { (session.index + 1f) / session.cardIds.size },
            modifier = Modifier.fillMaxWidth(),
        )
    }
    Text(
        if (reveal) "Let's read this sign" else "Do you know what this sign means?",
        style = MaterialTheme.typography.headlineSmall,
    )
    val favorite = state.library.progress.any { it.cardId == card.content.id && it.favorite }
    key(card.content.id) { StudyPhoto(state, card, reveal, favorite, { model.favorite() }, ::answer) }
    if (reveal) {
        RevealContent(state, model, card)
    }
}

@Composable
@Suppress("LongParameterList")
private fun StudyPhoto(
    state: AppState,
    card: LearningCard,
    reveal: Boolean,
    favorite: Boolean,
    onFavorite: () -> Unit,
    answer: (RecallAnswer, AnswerInput) -> Unit,
) {
    val latestAnswer by rememberUpdatedState(answer)
    val latestFavorite by rememberUpdatedState(onFavorite)
    var height by remember { mutableFloatStateOf(1f) }
    val motionEnabled = android.animation.ValueAnimator.areAnimatorsEnabled()
    var drag by remember(card.content.id) { mutableFloatStateOf(0f) }
    var width by remember { mutableFloatStateOf(1f) }
    val visualDrag by animateFloatAsState(
        targetValue = if (motionEnabled) drag else 0f,
        animationSpec = tween(if (drag == 0f && motionEnabled) CARD_RETURN_MILLIS else 0),
        label = "cardReturn",
    )
    val gesture =
        Modifier.studySwipe(card.content.id, !reveal && !state.busy, { drag += it }) { cancelled ->
            com.feeling.koreansigns.core.domain.SwipeDecisionPolicy.resolve(drag, width, cancelled)?.let {
                latestAnswer(it, AnswerInput.SWIPE)
            }
            drag = 0f
        }
    Box(
        Modifier
            .fillMaxWidth()
            .aspectRatio(STACK_ASPECT)
            .onSizeChanged { height = it.height.toFloat() }
            .favoriteSwipe(card.content.id, !reveal && !state.busy, { height * FAVORITE_SWIPE }) {
                if (!favorite) latestFavorite()
            },
        contentAlignment = Alignment.Center,
    ) {
        if (!reveal) CardStack(state)
        val rotated =
            gesture.graphicsLayer {
                rotationZ =
                    if (motionEnabled) {
                        (visualDrag / width * CARD_ROTATION).coerceIn(-CARD_ROTATION, CARD_ROTATION)
                    } else {
                        0f
                    }
            }
        ActivePhoto(
            card,
            reveal,
            Modifier
                .testTag(if (motionEnabled) "study-photo-motion" else "study-photo-reduced-motion")
                .offset { IntOffset(visualDrag.roundToInt(), 0) }
                .then(rotated),
            { width = it },
            answer,
        )
        if (!reveal) FavoriteStar(favorite, !state.busy, onFavorite, Modifier.align(Alignment.TopEnd))
        if (!reveal && drag != 0f) DragBadge(drag < 0, Modifier.align(Alignment.TopCenter))
    }
}

@Composable
private fun CardStack(state: AppState) {
    val session = state.study.session
    if (session != null) {
        val remaining = (session.cardIds.size - session.index - 1).coerceAtMost(2)
        for (depth in remaining downTo 1) {
            val preview = state.library.cards.find { it.content.id == session.cardIds[session.index + depth] }
            AsyncImage(
                "file:///android_asset/${preview?.content?.imagePath}",
                null,
                Modifier
                    .testTag("stack-card-$depth")
                    .fillMaxWidth()
                    .aspectRatio(CARD_ASPECT)
                    .offset(y = (depth * STACK_OFFSET).dp)
                    .graphicsLayer {
                        scaleX = 1f - depth * STACK_SCALE
                        scaleY = scaleX
                        alpha = STACK_ALPHA
                    }.clip(RoundedCornerShape(24.dp))
                    .background(MaterialTheme.colorScheme.secondaryContainer),
                contentScale = ContentScale.Fit,
            )
        }
    }
}

@Composable
private fun ActivePhoto(
    card: LearningCard,
    reveal: Boolean,
    modifier: Modifier,
    onWidth: (Float) -> Unit,
    answer: (RecallAnswer, AnswerInput) -> Unit,
) {
    val copy = LocalInterfaceCopy.current
    SubcomposeAsyncImage(
        "file:///android_asset/${card.content.imagePath}",
        null,
        modifier =
            Modifier
                .fillMaxWidth()
                .aspectRatio(CARD_ASPECT)
                .onSizeChanged { onWidth(it.width.toFloat()) }
                .shadow(10.dp, RoundedCornerShape(24.dp))
                .clip(RoundedCornerShape(24.dp))
                .background(Color.White)
                .then(modifier)
                .clearAndSetSemantics {
                    contentDescription =
                        if (reveal) {
                            card.content.korean
                        } else {
                            InterfaceLocalization.translate(
                                "Korean sign to recognize",
                                copy,
                            )
                        }
                    if (!reveal) {
                        customActions =
                            listOf(
                                CustomAccessibilityAction(InterfaceLocalization.translate("✓ I KNOW", copy)) {
                                    answer(RecallAnswer.I_KNOW, AnswerInput.ACCESSIBILITY)
                                    true
                                },
                                CustomAccessibilityAction(InterfaceLocalization.translate("✕ NOT YET", copy)) {
                                    answer(RecallAnswer.NOT_YET, AnswerInput.ACCESSIBILITY)
                                    true
                                },
                            )
                    }
                },
        contentScale = ContentScale.Fit,
        loading = { Text("Loading image…") },
        error = { Text("Image unavailable. You can still study the sign text.") },
    )
}

@Composable
@OptIn(ExperimentalLayoutApi::class)
fun AnswerButtons(
    busy: Boolean,
    answer: (RecallAnswer) -> Unit,
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        maxItemsInEachRow = if (LocalDensity.current.fontScale >= LARGE_FONT_SCALE) 1 else 2,
    ) {
        OutlinedButton(
            onClick = { answer(RecallAnswer.NOT_YET) },
            enabled = !busy,
            modifier = Modifier.weight(1f),
        ) { Text("✕ NOT YET") }
        Button(onClick = {
            answer(RecallAnswer.I_KNOW)
        }, enabled = !busy, modifier = Modifier.weight(1f)) { Text("✓ I KNOW") }
    }
}

@Composable
private fun RevealContent(
    state: AppState,
    model: FeelingViewModel,
    card: LearningCard,
) {
    val tutorial = state.navigation.screen == Screen.PRACTICE_RESULT
    val session = state.study.session
    val recorded = if (tutorial) state.study.practiceAnswer else session?.answers?.get(card.content.id)?.answer
    recorded?.let { Text(if (it == RecallAnswer.I_KNOW) "✓ I KNOW" else "✕ NOT YET") }
    val copy = LocaleResolutionPolicy.resolve(state.library.settings.locale, card.translations)
    val source =
        com.feeling.koreansigns.core.domain.AudioSourceResolutionPolicy.resolve(
            state.library.settings.playback.voiceProvider,
            card.audioSources,
        )
    PronunciationButton(model, source?.provider, card.content.korean)
    Text(card.content.romanization)
    Text(copy.meaning, style = MaterialTheme.typography.titleLarge)
    Text(copy.explanation)
    val favorite =
        state.library.progress
            .find { it.cardId == card.content.id }
            ?.favorite == true
    TextButton(onClick = { model.favorite() }) { Text(if (favorite) "★ Saved favorite" else "☆ Add favorite") }
    if (!tutorial && state.study.selectedCard == null) {
        TextButton(onClick = { model.correct() }, enabled = !state.busy) { Text("Change answer") }
    }
    PhraseCard(card.content.category, state.library.settings.locale.value)
}

@Composable
fun SummaryScreen(
    state: AppState,
    model: FeelingViewModel,
) {
    val session = state.study.session ?: return
    Text("Set complete!", style = MaterialTheme.typography.headlineLarge)
    Text("You practiced ${session.answers.size} Korean signs.")
    Text("I know: ${session.answers.values.count { it.answer == RecallAnswer.I_KNOW }}")
    Text("Not yet: ${session.answers.values.count { it.answer == RecallAnswer.NOT_YET }}")
    val durationSeconds =
        ((session.endedAtMillis ?: session.startedAtMillis) - session.startedAtMillis) / MILLIS_PER_SECOND
    Text("Practice time: $durationSeconds seconds")
    Button(onClick = { model.navigate(Screen.REVIEW) }) { Text("Review now") }
    OutlinedButton(onClick = { model.start() }) { Text("Practice another set") }
    TextButton(onClick = { model.navigate(Screen.HOME) }) { Text("Back to Learn") }
}
