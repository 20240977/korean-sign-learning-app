package com.feeling.koreansigns.ui

import android.media.MediaPlayer
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.feeling.koreansigns.data.AppLanguage
import com.feeling.koreansigns.data.SignCard
import com.feeling.koreansigns.data.SignCategory
import com.feeling.koreansigns.data.SignRepository
import com.feeling.koreansigns.data.categoryName
import com.feeling.koreansigns.data.copyFor
import com.feeling.koreansigns.ui.theme.Ink
import com.feeling.koreansigns.ui.theme.Known
import com.feeling.koreansigns.ui.theme.Muted
import com.feeling.koreansigns.ui.theme.NotYet
import com.feeling.koreansigns.ui.theme.Sky
import com.feeling.koreansigns.ui.theme.SkyDark
import com.feeling.koreansigns.ui.theme.SkySoft
import kotlin.math.abs

private enum class Screen { WELCOME, INTERESTS, HOME, STUDY, REVEAL, SUMMARY }

@Composable
fun FeelingApp() {
    var screenName by rememberSaveable { mutableStateOf(Screen.WELCOME.name) }
    var languageName by rememberSaveable { mutableStateOf(AppLanguage.EN.name) }
    val selected = remember { mutableStateListOf(SignCategory.TRANSPORT, SignCategory.FOOD) }
    var session by remember { mutableStateOf(emptyList<SignCard>()) }
    var index by rememberSaveable { mutableIntStateOf(0) }
    var lastKnown by rememberSaveable { mutableStateOf(false) }
    val answers = remember { mutableStateMapOf<String, Boolean>() }
    val screen = Screen.valueOf(screenName)
    val language = AppLanguage.valueOf(languageName)
    val copy = copyFor(language)

    fun go(next: Screen) { screenName = next.name }
    fun start(category: SignCategory? = null) {
        val source = SignRepository.cards.filter { category == null && it.category in selected || it.category == category }
        session = source.shuffled().take(10)
        index = 0
        go(Screen.STUDY)
    }
    fun answer(known: Boolean) {
        session.getOrNull(index)?.let { answers[it.id] = known }
        lastKnown = known
        go(Screen.REVEAL)
    }
    fun next() {
        if (index >= session.lastIndex) go(Screen.SUMMARY) else {
            index += 1
            go(Screen.STUDY)
        }
    }

    BackHandler(enabled = screen != Screen.WELCOME && screen != Screen.HOME) {
        when (screen) {
            Screen.INTERESTS -> go(Screen.WELCOME)
            Screen.STUDY, Screen.REVEAL, Screen.SUMMARY -> go(Screen.HOME)
            else -> Unit
        }
    }

    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        AnimatedContent(targetState = screen, label = "screen") { target ->
            when (target) {
                Screen.WELCOME -> WelcomeScreen(language, { languageName = it.name }, { go(Screen.INTERESTS) })
                Screen.INTERESTS -> InterestScreen(language, selected, { category ->
                    if (category in selected) selected.remove(category) else selected.add(category)
                }, { go(Screen.HOME) }, { go(Screen.WELCOME) })
                Screen.HOME -> HomeScreen(language, answers.size, { start() }, { start(it) }, { go(Screen.WELCOME) })
                Screen.STUDY -> session.getOrNull(index)?.let { card ->
                    StudyScreen(card, index, session.size, language, ::answer) { go(Screen.HOME) }
                }
                Screen.REVEAL -> session.getOrNull(index)?.let { card ->
                    RevealScreen(card, index, session.size, language, lastKnown, ::next) { go(Screen.HOME) }
                }
                Screen.SUMMARY -> SummaryScreen(
                    language = language,
                    total = session.size,
                    known = session.count { answers[it.id] == true },
                    onAgain = { start() },
                    onHome = { go(Screen.HOME) }
                )
            }
        }
    }
}

@Composable
private fun WelcomeScreen(language: AppLanguage, onLanguage: (AppLanguage) -> Unit, onStart: () -> Unit) {
    val copy = copyFor(language)
    var open by remember { mutableStateOf(false) }
    Box(
        Modifier.fillMaxSize().background(Sky).windowInsetsPadding(WindowInsets.safeDrawing).padding(24.dp)
    ) {
        Box(Modifier.align(Alignment.TopStart)) {
            OutlinedButton(
                onClick = { open = true },
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                shape = RoundedCornerShape(14.dp)
            ) { Text("🌐 ${language.shortLabel}", fontWeight = FontWeight.Bold) }
            DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
                AppLanguage.entries.forEach { item ->
                    DropdownMenuItem(text = { Text(item.shortLabel) }, onClick = { onLanguage(item); open = false })
                }
            }
        }
        Text("Skip", color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.TopEnd))
        Column(Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                Modifier.size(150.dp).background(Color.White, RoundedCornerShape(48.dp)),
                contentAlignment = Alignment.Center
            ) { Text("ƒ.", color = SkyDark, fontSize = 92.sp, fontWeight = FontWeight.Black) }
            Spacer(Modifier.height(22.dp))
            Text("Feeling", color = Color.White, fontSize = 42.sp, fontWeight = FontWeight.Black)
            Spacer(Modifier.height(12.dp))
            Text(copy.tagline, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        }
        Column(Modifier.align(Alignment.BottomCenter).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(copy.features, color = Color.White, textAlign = TextAlign.Center, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(14.dp))
            Button(
                onClick = onStart,
                modifier = Modifier.fillMaxWidth().height(58.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = SkyDark),
                shape = RoundedCornerShape(18.dp)
            ) { Text(copy.getStarted, fontSize = 18.sp, fontWeight = FontWeight.Bold) }
        }
    }
}

@Composable
private fun InterestScreen(
    language: AppLanguage,
    selected: List<SignCategory>,
    onToggle: (SignCategory) -> Unit,
    onContinue: () -> Unit,
    onBack: () -> Unit
) {
    val copy = copyFor(language)
    Column(
        Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing).padding(20.dp)
    ) {
        TextButton(onClick = onBack, contentPadding = PaddingValues(0.dp)) { Text("← Back") }
        Spacer(Modifier.height(14.dp))
        Text(copy.choose, fontSize = 28.sp, lineHeight = 34.sp, fontWeight = FontWeight.Black)
        Text(copy.chooseHelp, color = Muted, modifier = Modifier.padding(top = 8.dp, bottom = 24.dp))
        SignCategory.entries.forEach { category ->
            val checked = category in selected
            Card(
                onClick = { onToggle(category) },
                modifier = Modifier.fillMaxWidth().padding(vertical = 7.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = if (checked) SkySoft else Color.White),
                border = androidx.compose.foundation.BorderStroke(2.dp, if (checked) SkyDark else MaterialTheme.colorScheme.outline)
            ) {
                Row(Modifier.fillMaxWidth().padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(category.emoji, fontSize = 30.sp)
                    Text(categoryName(category, language), Modifier.weight(1f).padding(start = 14.dp), fontWeight = FontWeight.Bold, fontSize = 17.sp)
                    Checkbox(checked = checked, onCheckedChange = { onToggle(category) })
                }
            }
        }
        Spacer(Modifier.weight(1f))
        PrimaryButton(copy.continueText, selected.isNotEmpty(), onContinue)
    }
}

@Composable
private fun HomeScreen(
    language: AppLanguage,
    practiced: Int,
    onStart: () -> Unit,
    onCategory: (SignCategory) -> Unit,
    onChangeLanguage: () -> Unit
) {
    val copy = copyFor(language)
    Column(
        Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing).verticalScroll(rememberScrollState()).padding(20.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("Feeling", fontSize = 27.sp, fontWeight = FontWeight.Black, color = SkyDark, modifier = Modifier.weight(1f))
            TextButton(onClick = onChangeLanguage) { Text("🌐 ${language.shortLabel}") }
        }
        Spacer(Modifier.height(18.dp))
        Text("안녕하세요 · annyeonghaseyo", color = SkyDark, fontWeight = FontWeight.Bold)
        Text(copy.homeQuestion, fontSize = 29.sp, lineHeight = 35.sp, fontWeight = FontWeight.Black, modifier = Modifier.padding(top = 8.dp, bottom = 20.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = SkySoft),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(Modifier.padding(20.dp)) {
                Text("TODAY'S KOREA SET", color = SkyDark, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Text("10 signs · About 3 min", fontSize = 21.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(vertical = 10.dp))
                Text(if (practiced == 0) "A fresh mix for your trip" else "$practiced signs practiced", color = Muted)
                Spacer(Modifier.height(18.dp))
                PrimaryButton(copy.startLearning, true, onStart)
            }
        }
        Text(copy.chooseCategory, fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 28.dp, bottom = 10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            SignCategory.entries.forEach { category ->
                Card(
                    onClick = { onCategory(category) },
                    modifier = Modifier.weight(1f).height(150.dp),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.SpaceBetween) {
                        Text(category.emoji, fontSize = 30.sp)
                        Column {
                            Text(categoryName(category, language), fontWeight = FontWeight.Black, fontSize = 18.sp)
                            Text("20 travel signs", color = Muted, fontSize = 13.sp)
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(28.dp))
        Text("All images and pronunciation audio are available offline.", color = Muted, fontSize = 13.sp)
    }
}

@Composable
private fun StudyScreen(
    card: SignCard,
    index: Int,
    total: Int,
    language: AppLanguage,
    onAnswer: (Boolean) -> Unit,
    onClose: () -> Unit
) {
    val copy = copyFor(language)
    Column(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing).padding(horizontal = 20.dp)) {
        LearningHeader(index, total, onClose)
        LinearProgressIndicator(
            progress = { index.toFloat() / total.coerceAtLeast(1) },
            modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
            color = SkyDark,
            trackColor = Color(0xFFDDECF2)
        )
        Text(copy.studyQuestion, fontSize = 20.sp, fontWeight = FontWeight.Black, modifier = Modifier.padding(top = 18.dp, bottom = 14.dp))
        SwipeSignCard(card, copy.know, copy.notYet, onAnswer, Modifier.weight(1f))
        Text(copy.swipeHint, color = Muted, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp))
        Row(Modifier.fillMaxWidth().padding(bottom = 14.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
            JudgeButton("←", copy.know, Known) { onAnswer(true) }
            JudgeButton("→", copy.notYet, NotYet) { onAnswer(false) }
        }
    }
}

@Composable
private fun SwipeSignCard(card: SignCard, know: String, notYet: String, onAnswer: (Boolean) -> Unit, modifier: Modifier = Modifier) {
    var dragX by remember(card.id) { mutableFloatStateOf(0f) }
    val animatedX by animateFloatAsState(dragX, label = "cardX")
    val threshold = with(LocalDensity.current) { 140.dp.toPx() }
    Card(
        modifier = modifier.fillMaxWidth().graphicsLayer {
            translationX = animatedX
            rotationZ = (animatedX / threshold).coerceIn(-1f, 1f) * 12f
        }.pointerInput(card.id) {
            detectDragGestures(
                onDragEnd = {
                    val answer = when {
                        dragX <= -threshold -> true
                        dragX >= threshold -> false
                        else -> null
                    }
                    dragX = 0f
                    answer?.let(onAnswer)
                },
                onDragCancel = { dragX = 0f },
                onDrag = { change, amount -> change.consume(); dragX += amount.x }
            )
        },
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Box(Modifier.fillMaxSize().padding(10.dp)) {
            Image(
                painter = painterResource(card.imageRes),
                contentDescription = "Korean sign practice image",
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(20.dp)).background(SkySoft)
            )
            SwipeStamp(know, Known, Alignment.TopStart, (-dragX / threshold).coerceIn(0f, 1f))
            SwipeStamp(notYet, NotYet, Alignment.TopEnd, (dragX / threshold).coerceIn(0f, 1f))
        }
    }
}

@Composable
private fun BoxScope.SwipeStamp(text: String, color: Color, alignment: Alignment, amount: Float) {
    Text(
        text,
        color = color,
        fontWeight = FontWeight.Black,
        modifier = Modifier.align(alignment).padding(18.dp).border(3.dp, color, RoundedCornerShape(10.dp)).padding(horizontal = 12.dp, vertical = 7.dp).alpha(amount),
        fontSize = 15.sp
    )
}

@Composable
private fun RevealScreen(
    card: SignCard,
    index: Int,
    total: Int,
    language: AppLanguage,
    known: Boolean,
    onNext: () -> Unit,
    onClose: () -> Unit
) {
    val copy = copyFor(language)
    val context = LocalContext.current
    var player by remember(card.id) { mutableStateOf<MediaPlayer?>(null) }
    DisposableEffect(card.id) { onDispose { player?.release() } }
    Column(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
        Column(Modifier.padding(horizontal = 20.dp)) { LearningHeader(index, total, onClose) }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)) {
            Image(
                painter = painterResource(card.imageRes),
                contentDescription = "Sign showing ${card.korean}",
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxWidth().aspectRatio(4f / 3f).clip(RoundedCornerShape(22.dp)).background(SkySoft)
            )
            Text(
                if (known) "✓ ${copy.know}" else "✕ ${copy.notYet}",
                color = if (known) Known else NotYet,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 18.dp).background(if (known) Color(0xFFDDF7EA) else Color(0xFFFFE5E5), CircleShape).padding(horizontal = 14.dp, vertical = 8.dp)
            )
            Text(card.korean, fontSize = 34.sp, fontWeight = FontWeight.Black, modifier = Modifier.padding(top = 16.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(card.romanization, color = Muted, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                OutlinedButton(
                    onClick = {
                        player?.release()
                        player = MediaPlayer.create(context, card.audioRes)?.also { it.start() }
                    },
                    modifier = Modifier.semantics { contentDescription = copy.play }
                ) { Text("🔊 ${copy.play}") }
            }
            Text(card.meaning, fontSize = 23.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 18.dp))
            Text(card.note, fontSize = 17.sp, lineHeight = 25.sp, color = Ink, modifier = Modifier.padding(top = 8.dp, bottom = 22.dp))
        }
        Box(Modifier.fillMaxWidth().background(Color.White).padding(20.dp).imePadding()) {
            PrimaryButton(if (index == total - 1) copy.results else copy.next, true, onNext)
        }
    }
}

@Composable
private fun SummaryScreen(language: AppLanguage, total: Int, known: Int, onAgain: () -> Unit, onHome: () -> Unit) {
    val copy = copyFor(language)
    Column(
        Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("🎉", fontSize = 64.sp)
        Text(copy.complete, fontSize = 32.sp, fontWeight = FontWeight.Black, modifier = Modifier.padding(top = 12.dp))
        Text("You practiced $total Korean signs.", color = Muted, modifier = Modifier.padding(top = 8.dp, bottom = 28.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            SummaryNumber(known.toString(), copy.know, Known, Modifier.weight(1f))
            SummaryNumber((total - known).toString(), copy.notYet, NotYet, Modifier.weight(1f))
        }
        Spacer(Modifier.height(30.dp))
        PrimaryButton(copy.startLearning, true, onAgain)
        TextButton(onClick = onHome, modifier = Modifier.padding(top = 8.dp)) { Text(copy.backHome) }
    }
}

@Composable
private fun LearningHeader(index: Int, total: Int, onClose: () -> Unit) {
    Row(Modifier.fillMaxWidth().height(62.dp), verticalAlignment = Alignment.CenterVertically) {
        TextButton(onClick = onClose, modifier = Modifier.size(48.dp), contentPadding = PaddingValues(0.dp)) { Text("✕", fontSize = 22.sp) }
        Spacer(Modifier.weight(1f))
        Text("${index + 1} / $total", fontWeight = FontWeight.Bold)
        Spacer(Modifier.width(48.dp))
    }
}

@Composable
private fun JudgeButton(symbol: String, label: String, color: Color, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        OutlinedButton(
            onClick = onClick,
            modifier = Modifier.size(64.dp),
            shape = CircleShape,
            contentPadding = PaddingValues(0.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = color)
        ) { Text(symbol, fontSize = 28.sp, fontWeight = FontWeight.Black) }
        Text(label, color = color, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 5.dp))
    }
}

@Composable
private fun SummaryNumber(value: String, label: String, color: Color, modifier: Modifier = Modifier) {
    Card(modifier, shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Column(Modifier.fillMaxWidth().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, fontSize = 34.sp, fontWeight = FontWeight.Black, color = color)
            Text(label, color = Muted, textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun PrimaryButton(label: String, enabled: Boolean, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.fillMaxWidth().height(56.dp),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(containerColor = SkyDark)
    ) { Text(label, fontWeight = FontWeight.Bold, fontSize = 16.sp) }
}
