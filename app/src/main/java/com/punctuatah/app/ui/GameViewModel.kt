package com.punctuatah.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.punctuatah.app.data.LiveNewsRepository
import com.punctuatah.app.data.PlayRecord
import com.punctuatah.app.data.PlayerStats
import com.punctuatah.app.data.ProgressStore
import com.punctuatah.app.engine.CompiledPuzzle
import com.punctuatah.app.engine.NewsCategory
import com.punctuatah.app.engine.PuzzleCatalog
import com.punctuatah.app.engine.PuzzleEngine
import com.punctuatah.app.engine.RoundPhase
import com.punctuatah.app.engine.ScoringResult
import com.punctuatah.app.engine.VerifiedError
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate

enum class AppTab {
    PLAY,
    ARCHIVE,
    STATS
}

enum class FeedbackKind {
    SUCCESS,
    ERROR,
    INFO
}

data class FeedbackBanner(
    val title: String,
    val detail: String,
    val deltaText: String?,
    val kind: FeedbackKind,
    val id: Long = System.nanoTime()
)

data class GameUiState(
    val activeTab: AppTab = AppTab.PLAY,
    val dailyEdition: List<CompiledPuzzle> = emptyList(),
    val allPuzzles: List<CompiledPuzzle> = emptyList(),
    val liveNewsLoaded: Boolean = false,
    val isRefreshingNews: Boolean = false,
    val puzzle: CompiledPuzzle = PuzzleCatalog.dailyPuzzleFor(),
    val phase: RoundPhase = RoundPhase.PLAYING,
    val fixedErrorIds: Set<Int> = emptySet(),
    val revealedErrorIds: Set<Int> = emptySet(),
    val gaveUp: Boolean = false,
    val showGiveUpDialog: Boolean = false,
    val selectedErrorId: Int? = null,
    val hardMode: Boolean = false,
    val hardModeInput: String = "",
    val hardModeWrongAttempt: Boolean = false,
    val shakenTokenIndex: Int? = null,
    val shakeNonce: Int = 0,
    val currentStreak: Int = 0,
    val streakBonusesEarned: Int = 0,
    val falsePositives: Int = 0,
    val bonusSelectedIndex: Int? = null,
    val bonusCorrect: Boolean? = null,
    val scoring: ScoringResult = ScoringResult(0, 0, 0, 0, 0),
    val lastFeedback: FeedbackBanner? = null,
    val roundStartMs: Long = System.currentTimeMillis(),
    val selectedCategory: NewsCategory? = null,
    val records: Map<String, PlayRecord> = emptyMap(),
    val stats: PlayerStats = PlayerStats(),
    val showHowToPlay: Boolean = false
) {
    val isLiveDailyPuzzle: Boolean get() = dailyEdition.any { it.definition.id == puzzle.definition.id }
    val currentQueueIndex: Int get() = allPuzzles.indexOfFirst { it.definition.id == puzzle.definition.id }.coerceAtLeast(0)
    val currentEditionIndex: Int get() = dailyEdition.indexOfFirst { it.definition.id == puzzle.definition.id }
    val selectedError: VerifiedError? get() = selectedErrorId?.let { id -> puzzle.errors.firstOrNull { it.errorId == id } }
    val remainingErrors: Int get() = puzzle.errorCount - fixedErrorIds.size
}

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val store = ProgressStore(application)
    private val liveRepo = LiveNewsRepository(application)

    private val initialEdition: List<CompiledPuzzle>
    private val initialLiveLoaded: Boolean
    private val initialAll: List<CompiledPuzzle>

    init {
        val cached = liveRepo.loadCachedForToday(LocalDate.now())
        initialLiveLoaded = cached.isNotEmpty()
        initialEdition = if (cached.isNotEmpty()) cached else PuzzleCatalog.dailyEditionFor(LocalDate.now(), count = 7)
        initialAll = mergePuzzles(initialEdition, PuzzleCatalog.compiledPuzzles)
    }

    private val _uiState = MutableStateFlow(
        GameUiState(
            dailyEdition = initialEdition,
            allPuzzles = initialAll,
            liveNewsLoaded = initialLiveLoaded,
            puzzle = initialEdition.first(),
            hardMode = store.isHardModeDefault(),
            records = store.loadRecords(),
            stats = store.loadStats()
        )
    )
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    init {
        if (!initialLiveLoaded) {
            refreshLiveNews(forceRefresh = false)
        }
    }

    private fun mergePuzzles(
        daily: List<CompiledPuzzle>,
        curated: List<CompiledPuzzle>
    ): List<CompiledPuzzle> {
        val seen = LinkedHashSet<String>()
        val merged = mutableListOf<CompiledPuzzle>()
        (daily + curated).forEach { p ->
            if (seen.add(p.definition.id)) {
                merged.add(p)
            }
        }
        return merged
    }

    fun refreshLiveNews(forceRefresh: Boolean = true) {
        if (_uiState.value.isRefreshingNews) return
        _uiState.update { it.copy(isRefreshingNews = true) }
        viewModelScope.launch {
            val fetched = runCatching {
                liveRepo.fetchDailyEdition(LocalDate.now(), forceRefresh = forceRefresh)
            }.getOrElse { emptyList() }

            if (fetched.isNotEmpty()) {
                _uiState.update { state ->
                    val merged = mergePuzzles(fetched, PuzzleCatalog.compiledPuzzles)
                    val userUntouched = state.phase == RoundPhase.PLAYING &&
                        state.fixedErrorIds.isEmpty() &&
                        state.falsePositives == 0 &&
                        state.selectedErrorId == null

                    val nextActivePuzzle = if (userUntouched && (!state.liveNewsLoaded || forceRefresh)) {
                        fetched.firstOrNull { it.definition.id !in state.records } ?: fetched.first()
                    } else {
                        state.puzzle
                    }

                    state.copy(
                        dailyEdition = fetched,
                        allPuzzles = merged,
                        liveNewsLoaded = true,
                        isRefreshingNews = false,
                        puzzle = nextActivePuzzle,
                        lastFeedback = if (forceRefresh) {
                            FeedbackBanner(
                                title = "Fresh news loaded",
                                detail = "${fetched.size} stories ready in Today's Edition.",
                                deltaText = null,
                                kind = FeedbackKind.INFO
                            )
                        } else {
                            state.lastFeedback
                        }
                    )
                }
            } else {
                _uiState.update { state ->
                    state.copy(
                        isRefreshingNews = false,
                        lastFeedback = if (forceRefresh) {
                            FeedbackBanner(
                                title = "Offline mode",
                                detail = "Could not reach live news feeds — showing curated daily stories.",
                                deltaText = null,
                                kind = FeedbackKind.INFO
                            )
                        } else {
                            state.lastFeedback
                        }
                    )
                }
            }
        }
    }

    fun selectTab(tab: AppTab) {
        _uiState.update { it.copy(activeTab = tab, selectedErrorId = null) }
    }

    fun selectCategoryFilter(category: NewsCategory?) {
        _uiState.update { it.copy(selectedCategory = category) }
    }

    fun toggleHowToPlay(show: Boolean) {
        _uiState.update { it.copy(showHowToPlay = show) }
    }

    fun requestGiveUp() {
        val state = _uiState.value
        if (state.phase != RoundPhase.PLAYING) return
        _uiState.update { it.copy(showGiveUpDialog = true, selectedErrorId = null) }
    }

    fun dismissGiveUpDialog() {
        _uiState.update { it.copy(showGiveUpDialog = false) }
    }

    fun confirmGiveUp() {
        val state = _uiState.value
        if (state.phase != RoundPhase.PLAYING) return

        val allErrorIds = state.puzzle.errors.map { it.errorId }.toSet()
        val missedIds = allErrorIds - state.fixedErrorIds
        val finalScoring = PuzzleEngine.calculateScore(
            errorsFound = state.fixedErrorIds.size,
            streakBonusesEarned = state.streakBonusesEarned,
            falsePositives = state.falsePositives,
            bonusCorrect = false
        )

        _uiState.update {
            it.copy(
                phase = RoundPhase.SUMMARY,
                revealedErrorIds = missedIds,
                gaveUp = true,
                showGiveUpDialog = false,
                selectedErrorId = null,
                hardModeInput = "",
                hardModeWrongAttempt = false,
                currentStreak = 0,
                bonusSelectedIndex = null,
                bonusCorrect = false,
                scoring = finalScoring,
                lastFeedback = FeedbackBanner(
                    title = "Revealed ${missedIds.size} missed error${if (missedIds.size == 1) "" else "s"}",
                    detail = "Missed fixes are highlighted in red above. Tap any highlighted word or review the proofreading notes below.",
                    deltaText = null,
                    kind = FeedbackKind.INFO
                )
            )
        }
    }

    fun toggleHardMode(enabled: Boolean) {
        store.setHardModeDefault(enabled)
        _uiState.update {
            it.copy(
                hardMode = enabled,
                hardModeInput = "",
                hardModeWrongAttempt = false
            )
        }
    }

    fun openPuzzle(puzzleId: String) {
        val target = _uiState.value.allPuzzles.firstOrNull { it.definition.id == puzzleId }
            ?: PuzzleCatalog.byId(puzzleId)
            ?: _uiState.value.dailyEdition.first()
        startFreshRound(target)
    }

    fun openNextPuzzle() {
        val state = _uiState.value
        val list = state.allPuzzles
        if (list.isEmpty()) return
        val idx = state.currentQueueIndex
        val next = list[(idx + 1) % list.size]
        startFreshRound(next)
    }

    fun openPreviousPuzzle() {
        val state = _uiState.value
        val list = state.allPuzzles
        if (list.isEmpty()) return
        val idx = state.currentQueueIndex
        val prev = list[(idx - 1 + list.size) % list.size]
        startFreshRound(prev)
    }

    fun openNextUnsolvedPuzzle() {
        val state = _uiState.value
        val list = state.allPuzzles
        if (list.isEmpty()) return
        val currentIdx = state.currentQueueIndex
        val nextUnsolved = (1..list.size)
            .map { offset -> list[(currentIdx + offset) % list.size] }
            .firstOrNull { it.definition.id !in state.records }
            ?: list[(currentIdx + 1) % list.size]
        startFreshRound(nextUnsolved)
    }

    fun replayCurrentPuzzle() {
        startFreshRound(_uiState.value.puzzle)
    }

    private fun startFreshRound(target: CompiledPuzzle) {
        _uiState.update { state ->
            state.copy(
                activeTab = AppTab.PLAY,
                puzzle = target,
                phase = RoundPhase.PLAYING,
                fixedErrorIds = emptySet(),
                revealedErrorIds = emptySet(),
                gaveUp = false,
                showGiveUpDialog = false,
                selectedErrorId = null,
                hardModeInput = "",
                hardModeWrongAttempt = false,
                shakenTokenIndex = null,
                currentStreak = 0,
                streakBonusesEarned = 0,
                falsePositives = 0,
                bonusSelectedIndex = null,
                bonusCorrect = null,
                scoring = ScoringResult(0, 0, 0, 0, 0),
                lastFeedback = null,
                roundStartMs = System.currentTimeMillis()
            )
        }
    }

    fun onTokenTapped(tokenIndex: Int) {
        val state = _uiState.value
        if (state.phase != RoundPhase.PLAYING) {
            val err = state.puzzle.errorForToken(tokenIndex)
            if (err != null && (err.errorId in state.fixedErrorIds || err.errorId in state.revealedErrorIds)) {
                val prefix = if (err.errorId in state.revealedErrorIds) "Missed" else "Fixed"
                _uiState.update {
                    it.copy(
                        lastFeedback = FeedbackBanner(
                            title = "$prefix (${err.errorType.label}): \"${err.corruptedPhrase}\" → \"${err.originalPhrase}\"",
                            detail = err.explanation,
                            deltaText = null,
                            kind = FeedbackKind.INFO
                        )
                    )
                }
            }
            return
        }

        val err = state.puzzle.errorForToken(tokenIndex)
        if (err == null) {
            val newFalsePositives = state.falsePositives + 1
            val updatedScore = PuzzleEngine.calculateScore(
                errorsFound = state.fixedErrorIds.size,
                streakBonusesEarned = state.streakBonusesEarned,
                falsePositives = newFalsePositives,
                bonusCorrect = false
            )
            _uiState.update {
                it.copy(
                    selectedErrorId = null,
                    falsePositives = newFalsePositives,
                    currentStreak = 0,
                    scoring = updatedScore,
                    shakenTokenIndex = tokenIndex,
                    shakeNonce = it.shakeNonce + 1,
                    lastFeedback = FeedbackBanner(
                        title = "Clean word",
                        detail = "That word is already correct. Keep reading for context clues.",
                        deltaText = "-${PuzzleEngine.FALSE_POSITIVE_PENALTY}",
                        kind = FeedbackKind.ERROR
                    )
                )
            }
            return
        }

        if (err.errorId in state.fixedErrorIds) {
            _uiState.update {
                it.copy(
                    selectedErrorId = null,
                    lastFeedback = FeedbackBanner(
                        title = "Fixed (${err.errorType.label}): \"${err.originalPhrase}\"",
                        detail = err.explanation,
                        deltaText = null,
                        kind = FeedbackKind.INFO
                    )
                )
            }
            return
        }

        _uiState.update {
            it.copy(
                selectedErrorId = err.errorId,
                hardModeInput = "",
                hardModeWrongAttempt = false
            )
        }
    }

    fun dismissFixSheet() {
        _uiState.update {
            it.copy(
                selectedErrorId = null,
                hardModeInput = "",
                hardModeWrongAttempt = false
            )
        }
    }

    fun updateHardModeInput(value: String) {
        _uiState.update { it.copy(hardModeInput = value, hardModeWrongAttempt = false) }
    }

    fun submitStandardFix(choice: String) {
        val state = _uiState.value
        val err = state.selectedError ?: return
        if (choice == err.originalPhrase) {
            applyCorrectFix(err)
        } else {
            applyWrongFixChoice(err, choice)
        }
    }

    fun submitHardModeFix() {
        val state = _uiState.value
        val err = state.selectedError ?: return
        val input = state.hardModeInput
        if (input.isBlank()) return
        if (PuzzleEngine.checkHardModeAnswer(input, err)) {
            applyCorrectFix(err)
        } else {
            val newFalsePositives = state.falsePositives + 1
            val updatedScore = PuzzleEngine.calculateScore(
                errorsFound = state.fixedErrorIds.size,
                streakBonusesEarned = state.streakBonusesEarned,
                falsePositives = newFalsePositives,
                bonusCorrect = false
            )
            _uiState.update {
                it.copy(
                    falsePositives = newFalsePositives,
                    currentStreak = 0,
                    scoring = updatedScore,
                    hardModeWrongAttempt = true,
                    lastFeedback = FeedbackBanner(
                        title = "Not quite",
                        detail = "Check spelling, tense, or punctuation and try again.",
                        deltaText = "-${PuzzleEngine.FALSE_POSITIVE_PENALTY}",
                        kind = FeedbackKind.ERROR
                    )
                )
            }
        }
    }

    private fun applyCorrectFix(err: VerifiedError) {
        val state = _uiState.value
        val newFixed = state.fixedErrorIds + err.errorId
        val newStreak = state.currentStreak + 1
        val earnedStreakBonus = newStreak >= 2
        val newStreakBonuses = state.streakBonusesEarned + if (earnedStreakBonus) 1 else 0
        val delta = PuzzleEngine.POINTS_PER_FIX + if (earnedStreakBonus) PuzzleEngine.STREAK_BONUS_POINTS else 0

        val updatedScore = PuzzleEngine.calculateScore(
            errorsFound = newFixed.size,
            streakBonusesEarned = newStreakBonuses,
            falsePositives = state.falsePositives,
            bonusCorrect = false
        )

        val allFound = newFixed.size >= state.puzzle.errorCount
        val deltaLabel = if (earnedStreakBonus) "+$delta 🔥" else "+$delta"

        _uiState.update {
            it.copy(
                fixedErrorIds = newFixed,
                selectedErrorId = null,
                hardModeInput = "",
                hardModeWrongAttempt = false,
                currentStreak = newStreak,
                streakBonusesEarned = newStreakBonuses,
                scoring = updatedScore,
                phase = if (allFound) RoundPhase.BONUS_CHECK else RoundPhase.PLAYING,
                lastFeedback = FeedbackBanner(
                    title = "${err.errorType.label}: \"${err.corruptedPhrase}\" → \"${err.originalPhrase}\"",
                    detail = err.explanation,
                    deltaText = deltaLabel,
                    kind = FeedbackKind.SUCCESS
                )
            )
        }
    }

    private fun applyWrongFixChoice(err: VerifiedError, picked: String) {
        val state = _uiState.value
        val newFalsePositives = state.falsePositives + 1
        val updatedScore = PuzzleEngine.calculateScore(
            errorsFound = state.fixedErrorIds.size,
            streakBonusesEarned = state.streakBonusesEarned,
            falsePositives = newFalsePositives,
            bonusCorrect = false
        )
        _uiState.update {
            it.copy(
                falsePositives = newFalsePositives,
                currentStreak = 0,
                scoring = updatedScore,
                lastFeedback = FeedbackBanner(
                    title = "\"$picked\" doesn't fit here",
                    detail = "Re-read the surrounding clause and pick the fix that matches the meaning.",
                    deltaText = "-${PuzzleEngine.FALSE_POSITIVE_PENALTY}",
                    kind = FeedbackKind.ERROR
                )
            )
        }
    }

    fun submitBonusAnswer(selectedIndex: Int) {
        val state = _uiState.value
        if (state.phase != RoundPhase.BONUS_CHECK) return

        val isCorrect = selectedIndex == state.puzzle.definition.bonusQuestion.correctIndex
        val finalScoring = PuzzleEngine.calculateScore(
            errorsFound = state.fixedErrorIds.size,
            streakBonusesEarned = state.streakBonusesEarned,
            falsePositives = state.falsePositives,
            bonusCorrect = isCorrect
        )
        val durationMs = (System.currentTimeMillis() - state.roundStartMs).coerceAtLeast(1000L)

        val (updatedRecords, updatedStats) = store.recordCompletion(
            puzzleId = state.puzzle.definition.id,
            score = finalScoring.totalScore,
            errorsFound = state.fixedErrorIds.size,
            totalErrors = state.puzzle.errorCount,
            falsePositives = state.falsePositives,
            bonusCorrect = isCorrect,
            hardMode = state.hardMode,
            durationMs = durationMs
        )

        _uiState.update {
            it.copy(
                phase = RoundPhase.SUMMARY,
                bonusSelectedIndex = selectedIndex,
                bonusCorrect = isCorrect,
                scoring = finalScoring,
                records = updatedRecords,
                stats = updatedStats,
                lastFeedback = FeedbackBanner(
                    title = if (isCorrect) "Comprehension Bonus!" else "Good read!",
                    detail = if (isCorrect) {
                        "You nailed the story's main takeaway."
                    } else {
                        "Takeaway: ${state.puzzle.definition.bonusQuestion.options[state.puzzle.definition.bonusQuestion.correctIndex]}"
                    },
                    deltaText = if (isCorrect) "+${PuzzleEngine.COMPREHENSION_BONUS_POINTS} 🧠" else null,
                    kind = if (isCorrect) FeedbackKind.SUCCESS else FeedbackKind.INFO
                )
            )
        }
    }

    fun buildShareSummary(): String {
        val state = _uiState.value
        return PuzzleEngine.buildShareText(
            puzzle = state.puzzle,
            errorsFound = state.fixedErrorIds.size,
            falsePositives = state.falsePositives,
            bonusCorrect = state.bonusCorrect == true,
            totalScore = state.scoring.totalScore,
            hardMode = state.hardMode,
            gaveUp = state.gaveUp
        )
    }
}
