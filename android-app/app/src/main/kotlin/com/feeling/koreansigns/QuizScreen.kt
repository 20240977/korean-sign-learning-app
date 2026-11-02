@file:Suppress("FunctionNaming", "ktlint:standard:function-naming")

package com.feeling.koreansigns

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.feeling.koreansigns.core.domain.CategoryId
import com.feeling.koreansigns.core.domain.InterfaceLocalization
import com.feeling.koreansigns.core.domain.LocaleResolutionPolicy
import com.feeling.koreansigns.core.domain.QuizPolicy
import com.feeling.koreansigns.core.ui.FeelingHeader
import java.time.LocalDate
import com.feeling.koreansigns.LocalizedText as Text

private const val NO_SEED = Long.MIN_VALUE
private const val NO_CHOICE = -1
private const val QUIZ_IMAGE_ASPECT = 1.33f

@Composable
fun QuizScreen(
    state: AppState,
    model: FeelingViewModel,
) {
    val progress by model.quizProgress.collectAsState()
    var seed by rememberSaveable { mutableLongStateOf(NO_SEED) }
    var daily by rememberSaveable { mutableStateOf(false) }
    var categoryName by rememberSaveable { mutableStateOf<String?>(null) }
    var index by rememberSaveable { mutableIntStateOf(0) }
    var choice by rememberSaveable { mutableIntStateOf(NO_CHOICE) }
    var combo by rememberSaveable { mutableIntStateOf(0) }
    var bestCombo by rememberSaveable { mutableIntStateOf(0) }
    var correct by rememberSaveable { mutableIntStateOf(0) }
    var earned by rememberSaveable { mutableIntStateOf(0) }
    val category = categoryName?.let { CategoryId.valueOf(it) }
    val today = LocalDate.now().toEpochDay()
    val questions =
        remember(seed, category, state.library.cards) {
            if (seed == NO_SEED) {
                emptyList()
            } else {
                QuizPolicy.questions(state.library.cards.map { it.content }, category = category, seed = seed)
            }
        }

    fun begin(
        newSeed: Long,
        isDaily: Boolean,
    ) {
        seed = newSeed
        daily = isDaily
        index = 0
        choice = NO_CHOICE
        combo = 0
        bestCombo = 0
        correct = 0
        earned = 0
    }

    LevelCard(progress.level, progress.xpIntoLevel, progress.totalXp, progress.bestCombo)
    when {
        questions.isEmpty() ->
            QuizStart(category, progress.lastDailyEpochDay == today, { categoryName = it?.name }) { isDaily ->
                begin(if (isDaily) QuizPolicy.dailySeed(today) else System.nanoTime(), isDaily)
            }
        index >= questions.size ->
            QuizResult(correct, questions.size, earned, { begin(System.nanoTime(), false) }) {
                seed = NO_SEED
                model.navigate(Screen.HOME)
            }
        else ->
            QuizQuestionView(state, questions, index, choice, combo, onNext = {
                index += 1
                choice = NO_CHOICE
            }) { selected ->
                choice = selected
                val question = questions[index]
                if (selected == question.answerIndex) {
                    combo += 1
                    correct += 1
                    earned += QuizPolicy.xpFor(combo)
                    bestCombo = maxOf(bestCombo, combo)
                } else {
                    combo = 0
                }
                if (index == questions.lastIndex) {
                    model.recordQuizRound(earned, bestCombo, if (daily) today else null)
                }
            }
    }
}

@Composable
private fun LevelCard(
    level: Int,
    xpIntoLevel: Int,
    totalXp: Int,
    bestCombo: Int,
) {
    Card(
        Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = FeelingHeader, contentColor = Color.White),
    ) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Sign quiz", color = Color.White, style = MaterialTheme.typography.headlineSmall)
            Text("Level $level", color = Color.White, style = MaterialTheme.typography.titleMedium)
            LinearProgressIndicator(
                progress = { xpIntoLevel / QuizPolicy.XP_PER_LEVEL.toFloat() },
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(4.dp)),
                color = MaterialTheme.colorScheme.secondary,
                trackColor = Color.White.copy(alpha = .3f),
                drawStopIndicator = {},
            )
            Text(
                "$totalXp XP · Best combo $bestCombo",
                color = Color.White,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

@Composable
@OptIn(ExperimentalLayoutApi::class)
private fun QuizStart(
    category: CategoryId?,
    dailyDone: Boolean,
    onCategory: (CategoryId?) -> Unit,
    onStart: (daily: Boolean) -> Unit,
) {
    Text("Pick a category challenge", style = MaterialTheme.typography.titleLarge)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(category == null, onClick = { onCategory(null) }, label = { Text("All categories") })
        CategoryId.entries.forEach { entry ->
            val label = entry.name.lowercase().replaceFirstChar { it.uppercase() }
            FilterChip(category == entry, onClick = { onCategory(entry) }, label = { Text(label) })
        }
    }
    if (dailyDone) {
        Text("Today's quiz done ✓", color = MaterialTheme.colorScheme.primary)
    } else {
        Button(onClick = { onStart(true) }, modifier = Modifier.fillMaxWidth()) { Text("Start today's 5 questions") }
    }
    OutlinedButton(onClick = { onStart(false) }, modifier = Modifier.fillMaxWidth()) { Text("Play another round") }
}

@Composable
@Suppress("LongParameterList")
private fun QuizQuestionView(
    state: AppState,
    questions: List<com.feeling.koreansigns.core.domain.QuizQuestion>,
    index: Int,
    choice: Int,
    combo: Int,
    onNext: () -> Unit,
    onChoose: (Int) -> Unit,
) {
    val question = questions[index]
    val cards = state.library.cards.associateBy { it.content.id }
    val answer = cards.getValue(question.cardId)
    val copy = LocalInterfaceCopy.current
    Text("Question ${index + 1} / ${questions.size}", style = MaterialTheme.typography.labelLarge)
    LinearProgressIndicator(
        progress = { (index + 1f) / questions.size },
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(4.dp)),
        drawStopIndicator = {},
    )
    if (combo >= 2) {
        Text("Combo ×$combo", color = MaterialTheme.colorScheme.secondary, style = MaterialTheme.typography.titleMedium)
    }
    AsyncImage(
        "file:///android_asset/${answer.content.imagePath}",
        InterfaceLocalization.translate("Korean sign to recognize", copy),
        Modifier.fillMaxWidth().aspectRatio(QUIZ_IMAGE_ASPECT).clip(RoundedCornerShape(24.dp)),
        contentScale = ContentScale.Fit,
    )
    Text("What does this sign mean?", style = MaterialTheme.typography.titleLarge)
    // Korean meanings repeat the sign text, so Korean-language learners choose among English meanings.
    val optionLocale =
        state.library.settings.locale.let {
            if (it.value == "ko") {
                com.feeling.koreansigns.core.domain
                    .LocaleTag("en")
            } else {
                it
            }
        }
    question.options.forEachIndexed { optionIndex, id ->
        val meaning =
            LocaleResolutionPolicy
                .resolve(optionLocale, cards.getValue(id).translations)
                .meaning
        QuizOption(meaning, optionIndex, question.answerIndex, choice) { onChoose(optionIndex) }
    }
    if (choice != NO_CHOICE) {
        val feedback =
            if (choice == question.answerIndex) {
                "Correct! +${QuizPolicy.xpFor(combo)} XP"
            } else {
                "Not quite. Answer: ${answer.content.korean}"
            }
        Text(
            feedback,
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            style = MaterialTheme.typography.titleMedium,
        )
        androidx.compose.material3.Text("${answer.content.korean} · ${answer.content.romanization}")
        Button(onClick = onNext, modifier = Modifier.fillMaxWidth()) {
            Text(if (index == questions.lastIndex) "See results" else "Next question")
        }
    }
}

@Composable
private fun QuizOption(
    meaning: String,
    optionIndex: Int,
    answerIndex: Int,
    choice: Int,
    onClick: () -> Unit,
) {
    val answered = choice != NO_CHOICE
    val isAnswer = answered && optionIndex == answerIndex
    val isWrongChoice = answered && optionIndex == choice && !isAnswer
    val mark =
        when {
            isAnswer -> "✓ "
            isWrongChoice -> "✕ "
            else -> ""
        }
    val container =
        when {
            isAnswer -> MaterialTheme.colorScheme.primaryContainer
            isWrongChoice -> MaterialTheme.colorScheme.errorContainer
            else -> Color.White
        }
    OutlinedButton(
        onClick = { if (!answered) onClick() },
        modifier = Modifier.fillMaxWidth(),
        colors = ButtonDefaults.outlinedButtonColors(containerColor = container),
    ) { androidx.compose.material3.Text("$mark$meaning") }
}

@Composable
private fun QuizResult(
    correct: Int,
    total: Int,
    earned: Int,
    onAgain: () -> Unit,
    onHome: () -> Unit,
) {
    Text("Quiz complete!", style = MaterialTheme.typography.headlineMedium)
    Text("$correct / $total correct", style = MaterialTheme.typography.titleLarge)
    Text("+$earned XP earned", color = MaterialTheme.colorScheme.primary)
    Button(onClick = onAgain, modifier = Modifier.fillMaxWidth()) { Text("Play another round") }
    TextButton(onClick = onHome) { Text("Back to Learn") }
}
