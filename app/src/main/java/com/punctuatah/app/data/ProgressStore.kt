package com.punctuatah.app.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.time.temporal.ChronoUnit

data class PlayRecord(
    val puzzleId: String,
    val bestScore: Int,
    val lastScore: Int,
    val errorsFound: Int,
    val totalErrors: Int,
    val falsePositives: Int,
    val bonusCorrect: Boolean,
    val hardMode: Boolean,
    val durationMs: Long,
    val completedDate: String,
    val playsCount: Int = 1
)

data class PlayerStats(
    val currentStreak: Int = 0,
    val bestStreak: Int = 0,
    val storiesRead: Int = 0,
    val totalFixes: Int = 0,
    val totalFalsePositives: Int = 0,
    val bonusCorrectCount: Int = 0,
    val totalBestScore: Int = 0,
    val hardModeWins: Int = 0
) {
    val averageAccuracyPercent: Int
        get() {
            val attempts = totalFixes + totalFalsePositives
            if (attempts == 0) return 100
            return ((totalFixes.toDouble() / attempts.toDouble()) * 100.0).toInt()
        }

    val bonusRatePercent: Int
        get() {
            if (storiesRead == 0) return 0
            return ((bonusCorrectCount.toDouble() / storiesRead.toDouble()) * 100.0).toInt()
        }
}

class ProgressStore(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadRecords(): Map<String, PlayRecord> {
        val raw = prefs.getString(KEY_RECORDS, null) ?: return emptyMap()
        return try {
            val arr = JSONArray(raw)
            val result = LinkedHashMap<String, PlayRecord>()
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val record = PlayRecord(
                    puzzleId = obj.getString("puzzleId"),
                    bestScore = obj.getInt("bestScore"),
                    lastScore = obj.optInt("lastScore", obj.getInt("bestScore")),
                    errorsFound = obj.getInt("errorsFound"),
                    totalErrors = obj.getInt("totalErrors"),
                    falsePositives = obj.getInt("falsePositives"),
                    bonusCorrect = obj.getBoolean("bonusCorrect"),
                    hardMode = obj.optBoolean("hardMode", false),
                    durationMs = obj.optLong("durationMs", 0L),
                    completedDate = obj.optString("completedDate", ""),
                    playsCount = obj.optInt("playsCount", 1)
                )
                result[record.puzzleId] = record
            }
            result
        } catch (_: Exception) {
            emptyMap()
        }
    }

    fun recordCompletion(
        puzzleId: String,
        score: Int,
        errorsFound: Int,
        totalErrors: Int,
        falsePositives: Int,
        bonusCorrect: Boolean,
        hardMode: Boolean,
        durationMs: Long,
        today: LocalDate = LocalDate.now()
    ): Pair<Map<String, PlayRecord>, PlayerStats> {
        val current = loadRecords().toMutableMap()
        val existing = current[puzzleId]
        val todayStr = today.toString()

        val updated = if (existing == null) {
            PlayRecord(
                puzzleId = puzzleId,
                bestScore = score,
                lastScore = score,
                errorsFound = errorsFound,
                totalErrors = totalErrors,
                falsePositives = falsePositives,
                bonusCorrect = bonusCorrect,
                hardMode = hardMode,
                durationMs = durationMs,
                completedDate = todayStr,
                playsCount = 1
            )
        } else {
            existing.copy(
                bestScore = maxOf(existing.bestScore, score),
                lastScore = score,
                errorsFound = maxOf(existing.errorsFound, errorsFound),
                falsePositives = minOf(existing.falsePositives, falsePositives),
                bonusCorrect = existing.bonusCorrect || bonusCorrect,
                hardMode = existing.hardMode || hardMode,
                durationMs = if (existing.durationMs == 0L) durationMs else minOf(existing.durationMs, durationMs),
                completedDate = todayStr,
                playsCount = existing.playsCount + 1
            )
        }

        current[puzzleId] = updated
        saveRecords(current)
        updateStreak(today)
        return current to computeStats(current, today)
    }

    fun loadStats(today: LocalDate = LocalDate.now()): PlayerStats {
        return computeStats(loadRecords(), today)
    }

    fun isHardModeDefault(): Boolean = prefs.getBoolean(KEY_HARD_MODE_DEFAULT, false)

    fun setHardModeDefault(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_HARD_MODE_DEFAULT, enabled).apply()
    }

    private fun saveRecords(records: Map<String, PlayRecord>) {
        val arr = JSONArray()
        records.values.forEach { rec ->
            arr.put(
                JSONObject().apply {
                    put("puzzleId", rec.puzzleId)
                    put("bestScore", rec.bestScore)
                    put("lastScore", rec.lastScore)
                    put("errorsFound", rec.errorsFound)
                    put("totalErrors", rec.totalErrors)
                    put("falsePositives", rec.falsePositives)
                    put("bonusCorrect", rec.bonusCorrect)
                    put("hardMode", rec.hardMode)
                    put("durationMs", rec.durationMs)
                    put("completedDate", rec.completedDate)
                    put("playsCount", rec.playsCount)
                }
            )
        }
        prefs.edit().putString(KEY_RECORDS, arr.toString()).apply()
    }

    private fun updateStreak(today: LocalDate) {
        val lastDateStr = prefs.getString(KEY_LAST_STREAK_DATE, null)
        val storedCurrent = prefs.getInt(KEY_CURRENT_STREAK, 0)
        val storedBest = prefs.getInt(KEY_BEST_STREAK, 0)

        val newStreak = if (lastDateStr == null) {
            1
        } else {
            val lastDate = runCatching { LocalDate.parse(lastDateStr) }.getOrNull()
            when {
                lastDate == null -> 1
                lastDate == today -> maxOf(1, storedCurrent)
                ChronoUnit.DAYS.between(lastDate, today) == 1L -> storedCurrent + 1
                else -> 1
            }
        }

        prefs.edit()
            .putString(KEY_LAST_STREAK_DATE, today.toString())
            .putInt(KEY_CURRENT_STREAK, newStreak)
            .putInt(KEY_BEST_STREAK, maxOf(storedBest, newStreak))
            .apply()
    }

    private fun computeStats(records: Map<String, PlayRecord>, today: LocalDate): PlayerStats {
        val lastDateStr = prefs.getString(KEY_LAST_STREAK_DATE, null)
        val storedCurrent = prefs.getInt(KEY_CURRENT_STREAK, 0)
        val storedBest = prefs.getInt(KEY_BEST_STREAK, 0)

        val activeStreak = if (lastDateStr != null) {
            val lastDate = runCatching { LocalDate.parse(lastDateStr) }.getOrNull()
            if (lastDate != null && ChronoUnit.DAYS.between(lastDate, today) <= 1L) {
                storedCurrent
            } else {
                0
            }
        } else {
            0
        }

        val values = records.values
        return PlayerStats(
            currentStreak = activeStreak,
            bestStreak = storedBest,
            storiesRead = values.size,
            totalFixes = values.sumOf { it.errorsFound },
            totalFalsePositives = values.sumOf { it.falsePositives },
            bonusCorrectCount = values.count { it.bonusCorrect },
            totalBestScore = values.sumOf { it.bestScore },
            hardModeWins = values.count { it.hardMode }
        )
    }

    companion object {
        private const val PREFS_NAME = "punctuatah_progress_v1"
        private const val KEY_RECORDS = "records_json"
        private const val KEY_LAST_STREAK_DATE = "last_streak_date"
        private const val KEY_CURRENT_STREAK = "current_streak"
        private const val KEY_BEST_STREAK = "best_streak"
        private const val KEY_HARD_MODE_DEFAULT = "hard_mode_default"
    }
}
