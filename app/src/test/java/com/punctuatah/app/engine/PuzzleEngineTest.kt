package com.punctuatah.app.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class PuzzleEngineTest {

    @Test
    fun allCatalogPuzzlesCompileAndPassDesignRules() {
        val puzzles = PuzzleCatalog.compiledPuzzles
        assertEquals(21, puzzles.size)

        var totalErrors = 0
        var contextHeavyErrors = 0
        val ids = mutableSetOf<String>()
        val numbers = mutableSetOf<Int>()

        for (puzzle in puzzles) {
            val def = puzzle.definition
            assertTrue("Duplicate puzzle id: ${def.id}", ids.add(def.id))
            assertTrue("Duplicate puzzle number: ${def.number}", numbers.add(def.number))
            assertTrue(
                "Puzzle ${def.id} word count (${puzzle.wordCount}) outside 95..140",
                puzzle.wordCount in 95..140
            )
            assertTrue(
                "Puzzle ${def.id} error count (${puzzle.errorCount}) outside 4..6",
                puzzle.errorCount in 4..6
            )

            // Every error must have 3 unique options including originalPhrase
            for (err in puzzle.errors) {
                assertEquals(3, err.options.size)
                assertEquals(3, err.options.toSet().size)
                assertTrue(
                    "Puzzle ${def.id} error ${err.originalPhrase} missing from options",
                    err.originalPhrase in err.options
                )
                assertTrue(
                    "Puzzle ${def.id} error ${err.originalPhrase} missing explanation",
                    err.explanation.length > 15
                )
                totalErrors++
                if (err.errorType.isContextHeavy) contextHeavyErrors++
            }

            // Reconstructed clean text must match original summary tokens
            val cleanJoined = puzzle.tokens.joinToString(" ") { it.cleanText }
            assertEquals(def.cleanSummary.trim().replace(Regex("\\s+"), " "), cleanJoined)

            // Corrupted text must differ from clean text
            val corruptedJoined = puzzle.tokens.joinToString(" ") { it.corruptedText }
            assertFalse(cleanJoined == corruptedJoined)
        }

        // Verify ~70/30 context-heavy error mix across catalog (at least 65% context-heavy)
        val contextRatio = contextHeavyErrors.toDouble() / totalErrors.toDouble()
        assertTrue(
            "Expected >= 65% context-heavy errors, got ${(contextRatio * 100).toInt()}%",
            contextRatio >= 0.65
        )
    }

    @Test
    fun scoringRulesMatchSpecification() {
        // 5 fixes, 4 consecutive streak bonuses, 0 false positives, bonus correct
        val perfect = PuzzleEngine.calculateScore(
            errorsFound = 5,
            streakBonusesEarned = 4,
            falsePositives = 0,
            bonusCorrect = true
        )
        assertEquals(500, perfect.basePoints)
        assertEquals(100, perfect.streakBonusPoints)
        assertEquals(0, perfect.falsePositivePenalty)
        assertEquals(50, perfect.bonusPoints)
        assertEquals(650, perfect.totalScore)

        // 5 fixes, 3 streak bonuses, 1 false positive, bonus correct => 600
        val oneSlip = PuzzleEngine.calculateScore(
            errorsFound = 5,
            streakBonusesEarned = 3,
            falsePositives = 1,
            bonusCorrect = true
        )
        assertEquals(600, oneSlip.totalScore)

        // Score floors at 0
        val floored = PuzzleEngine.calculateScore(
            errorsFound = 0,
            streakBonusesEarned = 0,
            falsePositives = 5,
            bonusCorrect = false
        )
        assertEquals(0, floored.totalScore)
    }

    @Test
    fun hardModeAnswerNormalizesPunctuationAndCase() {
        val puzzle = PuzzleCatalog.compiledPuzzles.first()
        val apostropheError = puzzle.errors.first { it.originalPhrase == "its" }
        assertTrue(PuzzleEngine.checkHardModeAnswer("its", apostropheError))
        assertTrue(PuzzleEngine.checkHardModeAnswer("  ITS ", apostropheError))
        assertFalse(PuzzleEngine.checkHardModeAnswer("it's", apostropheError))

        val commaError = PuzzleCatalog.compiledPuzzles[1].errors.first { it.originalPhrase == "protocols, yet" }
        assertTrue(PuzzleEngine.checkHardModeAnswer("protocols, yet", commaError))
        assertTrue(PuzzleEngine.checkHardModeAnswer("Protocols,   yet", commaError))
        assertFalse(PuzzleEngine.checkHardModeAnswer("protocols yet", commaError))
    }

    @Test
    fun dailyEditionProvidesSevenDistinctStoriesAndRotates() {
        val editionDay0 = PuzzleCatalog.dailyEditionFor(LocalDate.of(2026, 12, 24), count = 7)
        val editionDay1 = PuzzleCatalog.dailyEditionFor(LocalDate.of(2026, 12, 25), count = 7)
        assertEquals(7, editionDay0.size)
        assertEquals(7, editionDay0.map { it.definition.id }.toSet().size)
        assertEquals(7, editionDay1.size)
        assertFalse(editionDay0.first().definition.id == editionDay1.first().definition.id)
    }

    @Test
    fun dynamicGeneratorCreatesValidPuzzleFromLiveNewsText() {
        val sampleArticle = RawNewsArticle(
            id = "live-test-001",
            headline = "How AI Bad Bots Are Threatening Public Access to Cultural Archives",
            category = NewsCategory.TECH,
            sourceName = "The Guardian",
            sourceUrl = "https://www.theguardian.com/technology/example",
            playDate = "2026-12-24",
            cleanSummary = "Museums, libraries and archives have warned that aggressive automated scrapers are driving website outages and rising maintenance costs across cultural institutions. When the university's digital archive went offline last month, researchers could not access their historic collections for three days. Officials say the problem has grown sharply over the past year, yet smaller public institutions do not have the financial resources to defend their servers without blocking legitimate students. Administrators now argue that international technology companies must accept clear crawling limits before essential community knowledge disappears behind costly paywalls.",
            takeawaySnippet = "Automated scrapers are causing outages and rising costs for museums, libraries, and public archives."
        )
        val otherTakeaways = listOf(
            "European rail operators announced three overnight sleeper routes linking Alpine cities with ports.",
            "Marine biologists in the Pacific Northwest are reseeding kelp forests along rocky reefs."
        )

        val compiled = DynamicPuzzleGenerator.generate(
            article = sampleArticle,
            puzzleNumber = 1,
            otherTakeaways = otherTakeaways
        )
        assertTrue("Expected dynamic puzzle to compile cleanly", compiled != null)
        compiled!!
        assertTrue("Expected 4..5 errors, got ${compiled.errorCount}", compiled.errorCount in 4..5)
        assertTrue(
            "Expected at least half context-heavy errors",
            compiled.errors.count { it.errorType.isContextHeavy } >= 2
        )
        assertEquals(3, compiled.definition.bonusQuestion.options.size)
        assertEquals(
            sampleArticle.cleanSummary,
            compiled.tokens.joinToString(" ") { it.cleanText }
        )
    }

    @Test
    fun shareTextIncludesKeyMetrics() {
        val puzzle = PuzzleCatalog.compiledPuzzles.first()
        val text = PuzzleEngine.buildShareText(
            puzzle = puzzle,
            errorsFound = 5,
            falsePositives = 1,
            bonusCorrect = true,
            totalScore = 625,
            hardMode = true
        )
        assertTrue(text.contains("Punctuatah #1"))
        assertTrue(text.contains("5/5 fixes"))
        assertTrue(text.contains("Bonus ✓"))
        assertTrue(text.contains("625 pts"))
        assertTrue(text.contains("Hard Mode"))

        val gaveUpText = PuzzleEngine.buildShareText(
            puzzle = puzzle,
            errorsFound = 2,
            falsePositives = 1,
            bonusCorrect = false,
            totalScore = 200,
            hardMode = false,
            gaveUp = true
        )
        assertTrue(gaveUpText.contains("2/5 fixes"))
        assertTrue(gaveUpText.contains("Gave up"))
        assertTrue(gaveUpText.contains("🟩🟩⬜⬜⬜"))
    }
}
