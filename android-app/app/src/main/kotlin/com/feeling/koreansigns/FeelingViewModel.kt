package com.feeling.koreansigns

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.feeling.koreansigns.core.data.ContentPackImporter
import com.feeling.koreansigns.core.domain.AnswerCardCommand
import com.feeling.koreansigns.core.domain.AnswerInput
import com.feeling.koreansigns.core.domain.AudioPlaybackStatus
import com.feeling.koreansigns.core.domain.CardCatalogPort
import com.feeling.koreansigns.core.domain.CardId
import com.feeling.koreansigns.core.domain.CardProgress
import com.feeling.koreansigns.core.domain.CategoryId
import com.feeling.koreansigns.core.domain.ChangeAnswerCommand
import com.feeling.koreansigns.core.domain.LearningCard
import com.feeling.koreansigns.core.domain.LearningProgressPort
import com.feeling.koreansigns.core.domain.LearningService
import com.feeling.koreansigns.core.domain.PronunciationController
import com.feeling.koreansigns.core.domain.PronunciationPlayerPort
import com.feeling.koreansigns.core.domain.RecallAnswer
import com.feeling.koreansigns.core.domain.ReviewFilter
import com.feeling.koreansigns.core.domain.SessionId
import com.feeling.koreansigns.core.domain.SessionPort
import com.feeling.koreansigns.core.domain.SessionStage
import com.feeling.koreansigns.core.domain.StartSessionCommand
import com.feeling.koreansigns.core.domain.StudySession
import com.feeling.koreansigns.core.domain.UserSettings
import com.feeling.koreansigns.core.domain.UserSettingsPort
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

enum class Screen {
    WELCOME,
    INTERESTS,
    TUTORIAL,
    PRACTICE_RESULT,
    HOME,
    STUDY,
    REVEAL,
    SUMMARY,
    REVIEW,
    PROGRESS,
    SETTINGS,
    ABOUT,
}

enum class Dialog { LEAVE, RESET, CATEGORY }

data class LibraryState(
    val cards: List<LearningCard> = emptyList(),
    val progress: List<CardProgress> = emptyList(),
    val history: List<StudySession> = emptyList(),
    val settings: UserSettings = UserSettings(),
    val interfaceCopy: Map<String, String> = emptyMap(),
)

data class NavigationState(
    val screen: Screen = Screen.WELCOME,
    val dialog: Dialog? = null,
    val category: CategoryId? = null,
    val reviewFilter: ReviewFilter = ReviewFilter.NOT_YET,
)

data class StudyState(
    val session: StudySession? = null,
    val selectedCard: CardId? = null,
    val practiceAnswer: RecallAnswer? = null,
)

data class AppState(
    val library: LibraryState = LibraryState(),
    val navigation: NavigationState = NavigationState(),
    val study: StudyState = StudyState(),
    val ready: Boolean = false,
    val busy: Boolean = false,
    val error: String? = null,
)

class LearningDependencies
    @Inject
    constructor(
        val catalog: CardCatalogPort,
        val sessions: SessionPort,
        val progress: LearningProgressPort,
        val settings: UserSettingsPort,
        val player: PronunciationPlayerPort,
        val importer: ContentPackImporter,
    )

/** UI command boundary; all database mutations stay behind domain ports/application services. */
@HiltViewModel
// UI event/error boundary for independently named user actions.
@Suppress("TooManyFunctions", "TooGenericExceptionCaught")
class FeelingViewModel
    @Inject
    constructor(
        private val dependencies: LearningDependencies,
        private val savedState: SavedStateHandle,
        private val application: android.app.Application,
    ) : ViewModel() {
        private val mutable =
            MutableStateFlow(
                AppState(
                    navigation =
                        NavigationState(
                            screen =
                                savedState
                                    .get<String>("screen")
                                    ?.let { runCatching { Screen.valueOf(it) }.getOrNull() } ?: Screen.WELCOME,
                        ),
                ),
            )
        val state = mutable.asStateFlow()
        val playback = dependencies.player.state
        private val pronunciation = PronunciationController(dependencies.player)
        private val service =
            LearningService(
                dependencies.catalog,
                dependencies.sessions,
                dependencies.progress,
                { System.currentTimeMillis() },
                { SessionId(UUID.randomUUID().toString()) },
            )

        init {
            viewModelScope.launch {
                playback.collect { status ->
                    if (status.status == AudioPlaybackStatus.ERROR) {
                        pronunciation.retryAfterError().onFailure {
                            mutable.update { it.copy(error = "Audio unavailable. Please retry pronunciation.") }
                        }
                    }
                }
            }
            viewModelScope.launch {
                try {
                    dependencies.importer.seed()
                    combine(
                        dependencies.catalog.observePublishedCards(),
                        dependencies.progress.observeProgress(),
                        dependencies.sessions.observeHistory(),
                        dependencies.settings.settings,
                    ) { cards, progress, history, settings ->
                        LibraryState(
                            cards,
                            progress,
                            history,
                            settings,
                            dependencies.importer.interfaceCopy(settings.locale.value),
                        )
                    }.collect { library ->
                        mutable.update { old ->
                            val restored =
                                savedState.get<String>("session")?.let { id ->
                                    library.history.find {
                                        it.id.value ==
                                            id
                                    }
                                }
                            old.copy(
                                library = library,
                                ready = true,
                                study =
                                    old.study.copy(
                                        session =
                                            restored ?: old.study.session,
                                        selectedCard =
                                            savedState.get<String>("selectedCard")?.let { id ->
                                                library.cards
                                                    .find { it.content.id.value == id }
                                                    ?.content
                                                    ?.id
                                            },
                                    ),
                            )
                        }
                    }
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (_: Exception) {
                    mutable.update {
                        it.copy(
                            error = "Could not load offline content. Close and reopen the app to retry.",
                        )
                    }
                }
            }
        }

        fun navigate(screen: Screen) {
            stopAudio()
            savedState["screen"] = screen.name
            mutable.update { it.copy(navigation = it.navigation.copy(screen = screen, dialog = null), error = null) }
        }

        fun dialog(
            value: Dialog?,
            category: CategoryId? = null,
        ) {
            mutable.update {
                it.copy(
                    navigation =
                        it.navigation.copy(
                            dialog = value,
                            category =
                                category ?: it.navigation.category,
                        ),
                )
            }
        }

        fun settings(transform: (UserSettings) -> UserSettings) = command { dependencies.settings.update(transform) }

        fun start(
            category: CategoryId? = null,
            review: Boolean = false,
        ) = command {
            val current = state.value
            val active =
                current.library.history.firstOrNull {
                    it.stage in
                        setOf(SessionStage.QUESTION, SessionStage.REVEAL)
                }
            if (active != null) {
                showSession(active)
            } else {
                val selected = if (review) reviewCards().map { it.content.id }.toSet() else null
                val session =
                    service.start(
                        StartSessionCommand(
                            current.library.settings.sessionSize,
                            category,
                            current.library.settings.interests,
                            current.library.history.isEmpty(),
                        ),
                        selected,
                    )
                showSession(session)
            }
        }

        fun answer(
            answer: RecallAnswer,
            input: AnswerInput = AnswerInput.BUTTON,
        ) = command {
            if (state.value.navigation.screen == Screen.TUTORIAL) {
                mutable.update { it.copy(study = it.study.copy(practiceAnswer = answer)) }
                navigate(Screen.PRACTICE_RESULT)
            } else {
                val session = requireNotNull(state.value.study.session)
                val result =
                    service.answer(
                        AnswerCardCommand(session.id, session.currentCard, answer, input, System.currentTimeMillis()),
                    )
                showSession(result.session)
            }
            val accessibility =
                application.getSystemService(android.view.accessibility.AccessibilityManager::class.java)
            // Never interrupt screen-reader speech. The named Play button remains available.
            if (state.value.library.settings.playback.autoplayEnabled && !accessibility.isTouchExplorationEnabled) {
                playCurrent()
            }
        }

        fun correct() =
            command {
                val session = requireNotNull(state.value.study.session)
                val previous = session.answers.getValue(session.currentCard).answer
                val answer = if (previous == RecallAnswer.I_KNOW) RecallAnswer.NOT_YET else RecallAnswer.I_KNOW
                showSession(
                    service
                        .correct(
                            ChangeAnswerCommand(session.id, session.currentCard, answer, System.currentTimeMillis()),
                        ).session,
                )
            }

        fun advance() = command { showSession(service.advance(requireNotNull(state.value.study.session).id)) }

        fun leave() =
            command {
                state.value.study.session
                    ?.let { service.leave(it.id) }
                savedState.remove<String>("session")
                navigate(Screen.HOME)
            }

        fun favorite() =
            command {
                val id = requireNotNull(currentCard()).content.id
                val previous =
                    state.value.library.progress
                        .find { it.cardId == id }
                        ?.favorite == true
                dependencies.progress.setFavorite(id, !previous)
            }

        fun selectCard(id: CardId) {
            savedState["selectedCard"] = id.value
            mutable.update { it.copy(study = it.study.copy(selectedCard = id)) }
            navigate(Screen.REVEAL)
        }

        fun reviewFilter(filter: ReviewFilter) {
            mutable.update { it.copy(navigation = it.navigation.copy(reviewFilter = filter)) }
        }

        fun reviewCards(): List<LearningCard> {
            val library = state.value.library
            val records =
                library.progress.filter {
                    when (state.value.navigation.reviewFilter) {
                        ReviewFilter.NOT_YET -> it.lastAnswer == RecallAnswer.NOT_YET
                        ReviewFilter.FAVORITES -> it.favorite
                        ReviewFilter.RECENT -> it.seenCount > 0
                    }
                }
            return records.take(RECENT_LIMIT).mapNotNull { record ->
                library.cards.find { it.content.id == record.cardId }
            }
        }

        fun currentCard(): LearningCard? {
            val value = state.value
            val id =
                when (value.navigation.screen) {
                    Screen.TUTORIAL, Screen.PRACTICE_RESULT ->
                        value.library.cards
                            .firstOrNull()
                            ?.content
                            ?.id
                    else -> value.study.selectedCard ?: value.study.session?.currentCard
                }
            return value.library.cards.find { it.content.id == id }
        }

        fun play() = command { playCurrent() }

        fun stopAudio() {
            viewModelScope.launch { pronunciation.stop() }
        }

        fun reset() =
            command {
                pronunciation.stop()
                dependencies.progress.reset()
                dependencies.settings.reset()
                savedState.remove<String>("session")
                savedState.remove<String>("selectedCard")
                savedState["screen"] = Screen.WELCOME.name
                mutable.update { AppState(library = it.library, ready = true) }
            }

        private suspend fun playCurrent() {
            pronunciation
                .play(
                    state.value.library.settings.playback.voiceProvider,
                    requireNotNull(currentCard()).audioSources,
                ).getOrThrow()
        }

        private fun showSession(session: StudySession) {
            savedState.remove<String>("selectedCard")
            savedState["session"] = session.id.value
            mutable.update { it.copy(study = StudyState(session = session)) }
            navigate(
                when (session.stage) {
                    SessionStage.QUESTION -> Screen.STUDY
                    SessionStage.REVEAL -> Screen.REVEAL
                    SessionStage.COMPLETED -> Screen.SUMMARY
                    SessionStage.ABANDONED -> Screen.HOME
                },
            )
        }

        private fun command(block: suspend () -> Unit) {
            if (state.value.busy) return
            mutable.update { it.copy(busy = true, error = null) }
            viewModelScope.launch {
                try {
                    block()
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (_: Exception) {
                    mutable.update { it.copy(error = "Could not complete the action. Please retry.") }
                } finally {
                    mutable.update { it.copy(busy = false) }
                }
            }
        }

        private companion object {
            const val RECENT_LIMIT = 100
        }
    }
