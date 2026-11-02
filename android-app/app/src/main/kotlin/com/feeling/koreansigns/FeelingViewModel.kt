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
import com.feeling.koreansigns.core.domain.QuizProgress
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
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

enum class Screen {
    INTRO,
    WELCOME,
    LANGUAGE,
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
    QUIZ,
    CAMERA,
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
    // Where the single-card view returns to: Review by default, the sign camera for OCR matches.
    val detailReturn: Screen = Screen.REVIEW,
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
    val resetPending: Boolean = false,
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
        private val resetCoordinator: com.feeling.koreansigns.core.data.LearningResetCoordinator,
    ) : ViewModel() {
        private val mutable =
            MutableStateFlow(
                AppState(
                    navigation =
                        NavigationState(
                            screen =
                                savedState
                                    .get<String>("screen")
                                    ?.let { runCatching { Screen.valueOf(it) }.getOrNull() } ?: Screen.INTRO,
                        ),
                ),
            )
        val state = mutable.asStateFlow()
        val playback = dependencies.player.state
        private val quizStore = application.getSharedPreferences(QUIZ_PREFERENCES, android.content.Context.MODE_PRIVATE)
        private val quizState = MutableStateFlow(loadQuizProgress())
        private val onboarding =
            application.getSharedPreferences(
                ONBOARDING_PREFERENCES,
                android.content.Context.MODE_PRIVATE,
            )
        val quizProgress = quizState.asStateFlow()
        private val pronunciation = PronunciationController(dependencies.player)
        private val analytics = LocalAnalytics(dependencies.settings, viewModelScope)

        internal fun analyticsSnapshot() = analytics.snapshot()

        private var presentedAtMillis = 0L
        private var pendingPronunciation: Pair<CardId, String>? = null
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
                    if (status.status == AudioPlaybackStatus.PLAYING) recordPlayback(status.provider)
                }
            }
            viewModelScope.launch {
                try {
                    if (resetCoordinator.recover()) {
                        savedState.remove<String>("session")
                        savedState.remove<String>("selectedCard")
                        navigate(Screen.WELCOME)
                    }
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
                            // Restore only when there is no command result; history emissions may lag behind writes.
                            val restored =
                                savedState.get<String>("session")?.let { id ->
                                    library.history.find {
                                        it.id.value ==
                                            id
                                    }
                                }
                            old.copy(
                                library = library,
                                ready = !old.resetPending,
                                study =
                                    old.study.copy(
                                        session =
                                            old.study.session ?: restored,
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
            if (screen in setOf(Screen.WELCOME, Screen.LANGUAGE, Screen.INTERESTS, Screen.TUTORIAL)) {
                viewModelScope.launch {
                    analytics.track(
                        "onboarding_viewed",
                        "step" to screen.name,
                        "locale" to state.value.library.settings.locale.value,
                    )
                }
            }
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

        fun settings(transform: (UserSettings) -> UserSettings) =
            command {
                val before = dependencies.settings.settings.first()
                dependencies.settings.update(transform)
                analytics.settingsChanged(before, dependencies.settings.settings.first())
            }

        fun start(
            category: CategoryId? = null,
            review: Boolean = false,
        ) = command {
            val current = state.value
            val active = dependencies.sessions.observeActive().first()
            // Only the generic "start / resume" entry resumes; a chosen category or review set starts that set.
            if (active != null && category == null && !review) {
                showSession(active)
            } else {
                if (active != null) service.leave(active.id)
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
                analytics.track(
                    "session_started",
                    "set_size" to session.cardIds.size.toString(),
                    "source" to if (review) "review" else "learn",
                    "category_id" to (category?.name ?: "ALL"),
                )
                if (review) {
                    analytics.track(
                        "review_started",
                        "filter" to current.navigation.reviewFilter.name,
                        "card_count" to session.cardIds.size.toString(),
                    )
                }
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
                if (!result.inserted) return@command
                showSession(result.session)
                analytics.track(
                    "card_answered",
                    "card_id" to session.currentCard.value,
                    "answer" to answer.name,
                    "input_method" to input.name,
                    "response_ms" to responseMillis().toString(),
                )
            }
            val accessibility =
                application.getSystemService(android.view.accessibility.AccessibilityManager::class.java)
            // Never interrupt screen-reader speech. The named Play button remains available.
            if (state.value.library.settings.playback.autoplayEnabled && !accessibility.isTouchExplorationEnabled) {
                playCurrent("autoplay")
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
                analytics.track(
                    "answer_changed",
                    "card_id" to session.currentCard.value,
                    "from" to previous.name,
                    "to" to answer.name,
                )
            }

        fun advance() =
            command {
                if (state.value.study.session
                        ?.stage == SessionStage.COMPLETED
                ) {
                    return@command
                }
                val session = service.advance(requireNotNull(state.value.study.session).id)
                showSession(session)
                if (session.stage == SessionStage.COMPLETED) {
                    analytics.track(
                        "session_completed",
                        "set_size" to session.cardIds.size.toString(),
                        "known_count" to
                            session.answers.values
                                .count { it.answer == RecallAnswer.I_KNOW }
                                .toString(),
                        "not_yet_count" to
                            session.answers.values
                                .count { it.answer == RecallAnswer.NOT_YET }
                                .toString(),
                        "duration_ms" to
                            ((session.endedAtMillis ?: session.startedAtMillis) - session.startedAtMillis).toString(),
                    )
                }
            }

        fun leave() =
            command {
                state.value.study.session
                    ?.let { session ->
                        val abandoned = service.leave(session.id)
                        mutable.update { it.copy(study = it.study.copy(session = abandoned)) }
                    }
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
                analytics.track("favorite_changed", "card_id" to id.value, "selected" to (!previous).toString())
            }

        fun selectCard(
            id: CardId,
            returnTo: Screen = Screen.REVIEW,
        ) {
            savedState["selectedCard"] = id.value
            mutable.update {
                it.copy(
                    study = it.study.copy(selectedCard = id),
                    navigation = it.navigation.copy(detailReturn = returnTo),
                )
            }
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
            pendingPronunciation = null
            viewModelScope.launch { pronunciation.stop() }
        }

        fun reset() =
            command(recoverReset = true) {
                mutable.update { it.copy(resetPending = true, ready = false) }
                analytics.track("learning_data_reset")
                pronunciation.stop()
                resetCoordinator.reset()
                analytics.clear()
                mutable.update { it.copy(resetPending = false, ready = true) }
                savedState.remove<String>("session")
                savedState.remove<String>("selectedCard")
                savedState["screen"] = Screen.WELCOME.name
                mutable.update { AppState(library = it.library, ready = true) }
                quizStore.edit().clear().apply()
                quizState.value = QuizProgress()
                onboarding.edit().clear().apply()
            }

        // After the intro, first-time users choose a language; returning users go straight to the main menu.
        fun finishIntro() = navigate(if (onboarding.getBoolean(ONBOARDED, false)) Screen.HOME else Screen.WELCOME)

        fun completeOnboarding() {
            onboarding.edit().putBoolean(ONBOARDED, true).apply()
            navigate(Screen.HOME)
        }

        // Quiz XP is a lightweight game score kept apart from the learning records in Room.
        fun recordQuizRound(
            earnedXp: Int,
            bestCombo: Int,
            dailyEpochDay: Long?,
        ) {
            val current = quizState.value
            val next =
                current.copy(
                    totalXp = current.totalXp + earnedXp,
                    bestCombo = maxOf(current.bestCombo, bestCombo),
                    lastDailyEpochDay = dailyEpochDay ?: current.lastDailyEpochDay,
                )
            quizState.value = next
            quizStore
                .edit()
                .putInt("xp", next.totalXp)
                .putInt("bestCombo", next.bestCombo)
                .putLong("daily", next.lastDailyEpochDay ?: -1)
                .apply()
        }

        private fun loadQuizProgress() =
            QuizProgress(
                totalXp = quizStore.getInt("xp", 0),
                bestCombo = quizStore.getInt("bestCombo", 0),
                lastDailyEpochDay = quizStore.getLong("daily", -1).takeIf { it >= 0 },
            )

        private suspend fun recordPlayback(provider: com.feeling.koreansigns.core.domain.VoiceProvider?) {
            val pending = pendingPronunciation ?: return
            pendingPronunciation = null
            val preferred = state.value.library.settings.playback.voiceProvider
            analytics.track(
                "pronunciation_played",
                "card_id" to pending.first.value,
                "provider" to (provider?.name ?: "UNKNOWN"),
                "trigger" to pending.second,
                "fallback_used" to (provider != preferred).toString(),
            )
        }

        private fun responseMillis(): Long =
            if (presentedAtMillis == 0L) 0L else (System.currentTimeMillis() - presentedAtMillis).coerceAtLeast(0)

        private suspend fun playCurrent(trigger: String = "manual") {
            pendingPronunciation = requireNotNull(currentCard()).content.id to trigger
            pronunciation
                .play(
                    state.value.library.settings.playback.voiceProvider,
                    requireNotNull(currentCard()).audioSources,
                ).getOrThrow()
        }

        private fun showSession(session: StudySession) {
            if (session.stage == SessionStage.QUESTION && session != state.value.study.session) {
                presentedAtMillis = System.currentTimeMillis()
                viewModelScope.launch {
                    analytics.track(
                        "card_presented",
                        "card_id" to session.currentCard.value,
                        "position" to session.index.toString(),
                        "session_id" to session.id.value,
                    )
                }
            }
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

        private fun command(
            recoverReset: Boolean = false,
            block: suspend () -> Unit,
        ) {
            if (state.value.busy || (state.value.resetPending && !recoverReset)) return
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
            const val QUIZ_PREFERENCES = "feeling_quiz"
            const val ONBOARDING_PREFERENCES = "feeling_onboarding"
            const val ONBOARDED = "completed"
        }
    }
