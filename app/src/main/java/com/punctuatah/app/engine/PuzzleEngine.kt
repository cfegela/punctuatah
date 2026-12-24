package com.punctuatah.app.engine

import kotlin.random.Random

object PuzzleEngine {

    const val POINTS_PER_FIX = 100
    const val STREAK_BONUS_POINTS = 25
    const val FALSE_POSITIVE_PENALTY = 25
    const val COMPREHENSION_BONUS_POINTS = 50

    private val LEADING_PUNCT = setOf('"', '“', '(', '[')
    private val TRAILING_PUNCT = setOf('.', ',', ';', ':', '!', '?', '"', '”', ')', ']')

    /**
     * Deterministically tokenizes [definition.cleanSummary], verifies every [ErrorSpec] matches
     * a unique non-overlapping span, programmatically applies corruptions, and builds shuffled
     * tap-to-fix choices without mutating untouched words.
     */
    fun compile(definition: PuzzleDefinition): CompiledPuzzle {
        val rawTokens = definition.cleanSummary
            .trim()
            .split(Regex("\\s+"))
            .filter { it.isNotEmpty() }

        require(rawTokens.size in 70..165) {
            "Puzzle ${definition.id} word count (${rawTokens.size}) should stay near 80–150 words."
        }
        require(definition.errors.size in 4..6) {
            "Puzzle ${definition.id} must have 4–6 errors, found ${definition.errors.size}."
        }
        require(definition.bonusQuestion.options.size == 3) {
            "Puzzle ${definition.id} bonus question must have exactly 3 options."
        }
        require(definition.bonusQuestion.correctIndex in 0..2) {
            "Puzzle ${definition.id} bonus question correctIndex out of range."
        }

        val usedIndices = mutableSetOf<Int>()
        data class MatchPlacement(
            val spec: ErrorSpec,
            val startIndex: Int,
            val tokenCount: Int,
            val leadingPrefix: String,
            val trailingSuffix: String
        )

        val placements = mutableListOf<MatchPlacement>()

        for (spec in definition.errors) {
            require(spec.originalPhrase != spec.corruptedPhrase) {
                "Puzzle ${definition.id}: corruptedPhrase must differ from originalPhrase ('${spec.originalPhrase}')."
            }
            require(spec.distractors.size == 2) {
                "Puzzle ${definition.id}: error '${spec.originalPhrase}' must provide 2 distractors."
            }
            val optionSet = (listOf(spec.originalPhrase) + spec.distractors).toSet()
            require(optionSet.size == 3) {
                "Puzzle ${definition.id}: error '${spec.originalPhrase}' options must be 3 distinct choices."
            }

            val phraseParts = spec.originalPhrase.trim().split(Regex("\\s+"))
            val corruptedParts = spec.corruptedPhrase.trim().split(Regex("\\s+"))
            require(phraseParts.size == corruptedParts.size) {
                "Puzzle ${definition.id}: originalPhrase and corruptedPhrase must have equal token counts ('${spec.originalPhrase}' vs '${spec.corruptedPhrase}')."
            }

            val matches = findMatches(rawTokens, phraseParts, spec.errorType == ErrorType.PUNCTUATION)
            require(matches.size == 1) {
                "Puzzle ${definition.id}: originalPhrase '${spec.originalPhrase}' must match exactly once, found ${matches.size}."
            }

            val (startIdx, prefix, suffix) = matches.first()
            val spanIndices = (startIdx until startIdx + phraseParts.size).toList()
            require(spanIndices.none { it in usedIndices }) {
                "Puzzle ${definition.id}: error '${spec.originalPhrase}' overlaps another error."
            }
            usedIndices.addAll(spanIndices)
            placements.add(MatchPlacement(spec, startIdx, phraseParts.size, prefix, suffix))
        }

        val sortedPlacements = placements.sortedBy { it.startIndex }

        val tokenErrorMap = mutableMapOf<Int, Pair<Int, String>>() // tokenIndex -> (errorId, corruptedToken)
        val verifiedErrors = mutableListOf<VerifiedError>()

        sortedPlacements.forEachIndexed { errorId, placement ->
            val spec = placement.spec
            val origParts = spec.originalPhrase.trim().split(Regex("\\s+"))
            val corrParts = spec.corruptedPhrase.trim().split(Regex("\\s+"))
            val indices = (placement.startIndex until placement.startIndex + placement.tokenCount).toList()

            val originalDisplay = mutableListOf<String>()
            val corruptedDisplay = mutableListOf<String>()

            indices.forEachIndexed { localIdx, tokenIdx ->
                val lead = if (localIdx == 0) placement.leadingPrefix else ""
                val trail = if (localIdx == indices.lastIndex) placement.trailingSuffix else ""
                val cleanTok = lead + origParts[localIdx] + trail
                val corrTok = lead + corrParts[localIdx] + trail
                require(cleanTok == rawTokens[tokenIdx]) {
                    "Puzzle ${definition.id}: reconstructed token '$cleanTok' != '${rawTokens[tokenIdx]}'."
                }
                originalDisplay.add(cleanTok)
                corruptedDisplay.add(corrTok)
                tokenErrorMap[tokenIdx] = errorId to corrTok
            }

            val rng = Random(definition.id.hashCode() * 31 + errorId * 97 + 13)
            val shuffledOptions = (listOf(spec.originalPhrase) + spec.distractors).shuffled(rng)

            verifiedErrors.add(
                VerifiedError(
                    errorId = errorId,
                    tokenIndices = indices,
                    originalPhrase = spec.originalPhrase,
                    corruptedPhrase = spec.corruptedPhrase,
                    originalDisplayTokens = originalDisplay,
                    corruptedDisplayTokens = corruptedDisplay,
                    errorType = spec.errorType,
                    options = shuffledOptions,
                    explanation = spec.explanation
                )
            )
        }

        val tokens = rawTokens.mapIndexed { idx, cleanTok ->
            val mapped = tokenErrorMap[idx]
            TokenSpan(
                index = idx,
                cleanText = cleanTok,
                corruptedText = mapped?.second ?: cleanTok,
                errorId = mapped?.first
            )
        }

        return CompiledPuzzle(
            definition = definition,
            tokens = tokens,
            errors = verifiedErrors
        )
    }

    private fun findMatches(
        rawTokens: List<String>,
        phraseParts: List<String>,
        exactPunctuationMatch: Boolean
    ): List<Triple<Int, String, String>> {
        val exactMatches = mutableListOf<Triple<Int, String, String>>()
        val strippedMatches = mutableListOf<Triple<Int, String, String>>()
        val n = phraseParts.size

        for (i in 0..(rawTokens.size - n)) {
            // Check exact match first
            var allExact = true
            for (k in 0 until n) {
                if (rawTokens[i + k] != phraseParts[k]) {
                    allExact = false
                    break
                }
            }
            if (allExact) {
                exactMatches.add(Triple(i, "", ""))
                continue
            }

            // If not exact punctuation match, allow outer punctuation around the phrase boundaries
            val firstToken = rawTokens[i]
            val lastToken = rawTokens[i + n - 1]

            var leadEnd = 0
            while (leadEnd < firstToken.length && firstToken[leadEnd] in LEADING_PUNCT) {
                leadEnd++
            }
            val prefix = firstToken.substring(0, leadEnd)

            var trailStart = lastToken.length
            while (trailStart > 0 && lastToken[trailStart - 1] in TRAILING_PUNCT) {
                trailStart--
            }
            val suffix = lastToken.substring(trailStart)

            // For punctuation errors, only strip outer punctuation if the error phrase itself doesn't end with it
            if (exactPunctuationMatch && prefix.isEmpty() && suffix.isEmpty()) continue

            var allMatch = true
            for (k in 0 until n) {
                var tok = rawTokens[i + k]
                if (k == 0 && prefix.isNotEmpty()) tok = tok.removePrefix(prefix)
                if (k == n - 1 && suffix.isNotEmpty()) tok = tok.removeSuffix(suffix)
                if (tok != phraseParts[k]) {
                    allMatch = false
                    break
                }
            }
            if (allMatch) {
                strippedMatches.add(Triple(i, prefix, suffix))
            }
        }

        return if (exactMatches.isNotEmpty() && exactPunctuationMatch) {
            exactMatches
        } else {
            exactMatches + strippedMatches
        }
    }

    fun checkHardModeAnswer(input: String, error: VerifiedError): Boolean {
        val normalizedInput = normalizeAnswer(input)
        if (normalizedInput.isEmpty()) return false
        val expectedBase = normalizeAnswer(error.originalPhrase)
        val expectedDisplay = normalizeAnswer(error.originalDisplayTokens.joinToString(" "))
        return normalizedInput == expectedBase || normalizedInput == expectedDisplay
    }

    private fun normalizeAnswer(text: String): String {
        return text
            .trim()
            .replace('’', '\'')
            .replace('‘', '\'')
            .replace('“', '"')
            .replace('”', '"')
            .replace(Regex("\\s+"), " ")
            .lowercase()
    }

    fun calculateScore(
        errorsFound: Int,
        streakBonusesEarned: Int,
        falsePositives: Int,
        bonusCorrect: Boolean
    ): ScoringResult {
        val base = errorsFound * POINTS_PER_FIX
        val streak = streakBonusesEarned * STREAK_BONUS_POINTS
        val penalty = falsePositives * FALSE_POSITIVE_PENALTY
        val bonus = if (bonusCorrect) COMPREHENSION_BONUS_POINTS else 0
        val total = (base + streak + bonus - penalty).coerceAtLeast(0)
        return ScoringResult(
            basePoints = base,
            streakBonusPoints = streak,
            falsePositivePenalty = penalty,
            bonusPoints = bonus,
            totalScore = total
        )
    }

    fun buildShareText(
        puzzle: CompiledPuzzle,
        errorsFound: Int,
        falsePositives: Int,
        bonusCorrect: Boolean,
        totalScore: Int,
        hardMode: Boolean,
        gaveUp: Boolean = false
    ): String {
        val statusPart = if (gaveUp) {
            "🏳️ Gave up"
        } else {
            val bonusMark = if (bonusCorrect) "✓" else "✗"
            "🧠 Bonus $bonusMark"
        }
        val modeTag = if (hardMode) " | 🔥 Hard Mode" else ""
        val blocks = (0 until puzzle.errorCount).joinToString("") { idx ->
            if (idx < errorsFound) "🟩" else "⬜"
        }
        val slipsLabel = if (falsePositives == 1) "1 slip" else "$falsePositives slips"
        return buildString {
            append("Punctuatah #${puzzle.definition.number} — $errorsFound/${puzzle.errorCount} fixes | $statusPart | $totalScore pts$modeTag\n")
            append("$blocks ($slipsLabel)\n")
            append("\"${puzzle.definition.headline}\"")
        }
    }
}
