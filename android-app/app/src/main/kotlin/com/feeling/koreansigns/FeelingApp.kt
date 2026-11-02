@file:Suppress("FunctionNaming", "ktlint:standard:function-naming")

package com.feeling.koreansigns

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.saveable.SaveableStateHolder
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.feeling.koreansigns.core.domain.LocaleTag
import com.feeling.koreansigns.core.domain.SessionSize
import com.feeling.koreansigns.LocalizedText as Text

@Composable
fun FeelingApp(
    state: AppState,
    model: FeelingViewModel,
) {
    CompositionLocalProvider(LocalInterfaceCopy provides state.library.interfaceCopy) {
        FeelingAppContent(state, model)
    }
}

private val MAIN_SCREENS =
    setOf(Screen.HOME, Screen.REVIEW, Screen.PROGRESS, Screen.SETTINGS, Screen.ABOUT, Screen.QUIZ, Screen.CAMERA)

@Composable
@OptIn(ExperimentalLayoutApi::class)
private fun FeelingAppContent(
    state: AppState,
    model: FeelingViewModel,
) {
    val screen = state.navigation.screen
    val scrollStates = rememberSaveableStateHolder()
    BackHandler(screen != Screen.WELCOME && screen != Screen.INTRO) {
        if (screen in setOf(Screen.STUDY, Screen.REVEAL) && state.study.selectedCard == null) {
            model.dialog(Dialog.LEAVE)
        } else if (screen == Screen.REVEAL) {
            model.navigate(state.navigation.detailReturn)
        } else {
            model.navigate(if (screen == Screen.INTERESTS || screen == Screen.LANGUAGE) Screen.WELCOME else Screen.HOME)
        }
    }
    Scaffold(
        topBar = { if (screen != Screen.INTRO) AppHeader(state, model) },
        bottomBar = {
            if (state.ready) StudyActions(state, model)
            if (screen in MAIN_SCREENS) {
                NavigationBar(containerColor = androidx.compose.ui.graphics.Color.White) {
                    MainNavigation(screen, model)
                }
            }
        },
    ) { inset ->
        if (screen == Screen.INTRO) {
            IntroScreen(state, model)
        } else {
            ScreenHost(state, model, screen, scrollStates, Modifier.padding(inset))
        }
    }
    AppDialog(state, model)
}

@Composable
private fun ScreenHost(
    state: AppState,
    model: FeelingViewModel,
    screen: Screen,
    scrollStates: SaveableStateHolder,
    modifier: Modifier,
) {
    val hostView = LocalView.current
    LaunchedEffect(screen) { hostView.postInvalidateOnAnimation() }
    Column(
        modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).clipToBounds(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        scrollStates.SaveableStateProvider(screen.name) {
            key(screen) {
                Column(
                    Modifier
                        .widthIn(max = 600.dp)
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    if (!state.ready) {
                        CircularProgressIndicator()
                        Text("Preparing verified offline content…")
                    } else {
                        ScreenContent(state, model)
                    }
                    state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                    if (state.busy) CircularProgressIndicator()
                    if (state.resetPending && !state.busy) {
                        Button(onClick = { model.reset() }) { Text("Retry reset") }
                    }
                    Text(
                        "Development preview · AI self-reviewed translations",
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }
        }
    }
}

@Composable
@OptIn(ExperimentalLayoutApi::class)
private fun AppHeader(
    state: AppState,
    model: FeelingViewModel,
) {
    val active = state.navigation.screen in setOf(Screen.STUDY, Screen.REVEAL)
    FlowRow(
        Modifier
            .fillMaxWidth()
            .background(com.feeling.koreansigns.core.ui.FeelingHeader)
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        TextButton(
            enabled = !active || state.study.selectedCard != null,
            onClick = { model.navigate(Screen.HOME) },
            colors = headerButtonColors(),
        ) { Text("Feeling", style = MaterialTheme.typography.titleLarge) }
        TextButton(
            enabled = !active,
            onClick = { model.navigate(Screen.SETTINGS) },
            colors = headerButtonColors(),
        ) { Text("Settings") }
    }
}

@Composable
private fun headerButtonColors() =
    androidx.compose.material3.ButtonDefaults.textButtonColors(
        contentColor = androidx.compose.ui.graphics.Color.White,
        disabledContentColor =
            androidx.compose.ui.graphics.Color.White
                .copy(alpha = .45f),
    )

@Composable
private fun androidx.compose.foundation.layout.RowScope.MainNavigation(
    screen: Screen,
    model: FeelingViewModel,
) {
    val destinations =
        listOf(Screen.HOME to "Learn", Screen.REVIEW to "Review", Screen.QUIZ to "Quiz", Screen.PROGRESS to "Progress")
    destinations.forEach { (route, label) ->
        NavigationBarItem(
            selected = screen == route,
            onClick = { model.navigate(route) },
            icon = {
                Text(
                    when (route) {
                        Screen.HOME -> "▣"
                        Screen.REVIEW -> "↻"
                        Screen.QUIZ -> "✎"
                        else -> "▥"
                    },
                    modifier = Modifier.clearAndSetSemantics { },
                )
            },
            label = { Text(label) },
            colors =
                androidx.compose.material3.NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                ),
        )
    }
}

@Composable
private fun ScreenContent(
    state: AppState,
    model: FeelingViewModel,
) {
    when (state.navigation.screen) {
        Screen.INTRO -> Unit
        Screen.WELCOME -> WelcomeScreen(model)
        Screen.LANGUAGE -> LanguageScreen(state, model)
        Screen.INTERESTS -> OnboardingScreen(state, model)
        Screen.TUTORIAL, Screen.PRACTICE_RESULT, Screen.STUDY, Screen.REVEAL -> StudyScreen(state, model)
        Screen.SUMMARY -> SummaryScreen(state, model)
        Screen.HOME -> HomeScreen(state, model)
        Screen.REVIEW -> ReviewScreen(state, model)
        Screen.PROGRESS -> ProgressScreen(state)
        Screen.SETTINGS -> SettingsScreen(state, model)
        Screen.QUIZ -> QuizScreen(state, model)
        Screen.CAMERA -> SignCameraScreen(state, model)
        Screen.ABOUT -> {
            Text("Feeling — local development build", style = MaterialTheme.typography.headlineSmall)
            Text("App ${BuildConfig.VERSION_NAME} · Content pack ${BuildConfig.CONTENT_VERSION}")
            Text("100 signs · Offline pronunciation")
            Text("No accounts, ads or analytics transmission.")
            Text(
                "Translations were AI self-reviewed. Commercial asset rights remain unverified. Not for distribution.",
            )
        }
    }
}

@Composable
private fun AppDialog(
    state: AppState,
    model: FeelingViewModel,
) {
    val dialog = state.navigation.dialog ?: return
    if (dialog == Dialog.CATEGORY) {
        CategorySheet(state, model)
        return
    }
    AlertDialog(
        onDismissRequest = { model.dialog(null) },
        title = {
            Text(
                when (dialog) {
                    Dialog.LEAVE -> "Leave this session?"
                    Dialog.RESET -> "Reset learning data?"
                    Dialog.CATEGORY -> "Choose a set"
                },
            )
        },
        text = {
            if (dialog == Dialog.CATEGORY) {
                Column {
                    Text("${state.navigation.category} · Beginner")
                    listOf(SessionSize.SHORT, SessionSize.STANDARD, SessionSize.EXTENDED).forEach { size ->
                        TextButton(onClick = { model.settings { it.copy(sessionSize = size) } }) {
                            Text("${if (state.library.settings.sessionSize == size) "✓ " else ""}${size.value} cards")
                        }
                    }
                }
            } else {
                Text(
                    if (dialog ==
                        Dialog.LEAVE
                    ) {
                        "Your recorded answers will be kept."
                    } else {
                        "This deletes learning history, favorites and settings. Offline content stays installed."
                    },
                )
            }
        },
        confirmButton = {
            Button(enabled = !state.busy, onClick = {
                when (dialog) {
                    Dialog.LEAVE -> model.leave()
                    Dialog.RESET -> model.reset()
                    Dialog.CATEGORY -> model.start(state.navigation.category)
                }
            }) { Text(if (dialog == Dialog.CATEGORY) "Start learning" else "Confirm") }
        },
        dismissButton = { TextButton(onClick = { model.dialog(null) }) { Text("Cancel") } },
    )
}

@Composable
@OptIn(ExperimentalLayoutApi::class)
fun LanguageChoices(
    state: AppState,
    model: FeelingViewModel,
) {
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        maxItemsInEachRow = 4,
    ) {
        listOf("en" to "EN", "ko" to "한국어", "ja" to "日本語", "zh-Hans" to "中文").forEach { (tag, label) ->
            val chosen = state.library.settings.locale.value == tag
            TextButton(
                onClick = { model.settings { it.copy(locale = LocaleTag(tag)) } },
                modifier = Modifier.semantics { selected = chosen },
                contentPadding = PaddingValues(horizontal = 4.dp),
            ) {
                Text(if (chosen) "✓ $label" else label)
            }
        }
    }
}
