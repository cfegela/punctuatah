package com.punctuatah.app.engine

enum class ErrorType(val label: String, val isContextHeavy: Boolean) {
    HOMOPHONE("Word Choice", true),
    GRAMMAR("Grammar", true),
    PUNCTUATION("Punctuation", true),
    SPELLING("Spelling", false)
}

enum class NewsCategory(val label: String) {
    WORLD("World"),
    SCIENCE("Science"),
    TECH("Tech"),
    BUSINESS("Business"),
    CLIMATE("Climate"),
    HEALTH("Health"),
    CULTURE("Culture")
}

data class ErrorSpec(
    val originalPhrase: String,
    val corruptedPhrase: String,
    val errorType: ErrorType,
    val distractors: List<String>,
    val explanation: String
)

data class BonusQuestion(
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int
)

data class PuzzleDefinition(
    val id: String,
    val number: Int,
    val playDate: String,
    val headline: String,
    val category: NewsCategory,
    val sourceName: String,
    val sourceUrl: String,
    val cleanSummary: String,
    val errors: List<ErrorSpec>,
    val bonusQuestion: BonusQuestion
)

data class TokenSpan(
    val index: Int,
    val cleanText: String,
    val corruptedText: String,
    val errorId: Int? = null
)

data class VerifiedError(
    val errorId: Int,
    val tokenIndices: List<Int>,
    val originalPhrase: String,
    val corruptedPhrase: String,
    val originalDisplayTokens: List<String>,
    val corruptedDisplayTokens: List<String>,
    val errorType: ErrorType,
    val options: List<String>,
    val explanation: String
)

data class CompiledPuzzle(
    val definition: PuzzleDefinition,
    val tokens: List<TokenSpan>,
    val errors: List<VerifiedError>
) {
    val errorCount: Int get() = errors.size
    val wordCount: Int get() = tokens.size

    fun errorForToken(tokenIndex: Int): VerifiedError? {
        val errorId = tokens.getOrNull(tokenIndex)?.errorId ?: return null
        return errors.firstOrNull { it.errorId == errorId }
    }
}

enum class RoundPhase {
    PLAYING,
    BONUS_CHECK,
    SUMMARY
}

data class ScoringResult(
    val basePoints: Int,
    val streakBonusPoints: Int,
    val falsePositivePenalty: Int,
    val bonusPoints: Int,
    val totalScore: Int
)
