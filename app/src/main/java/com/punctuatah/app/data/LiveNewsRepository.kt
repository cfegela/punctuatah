package com.punctuatah.app.data

import android.content.Context
import android.text.Html
import android.util.Xml
import com.punctuatah.app.engine.BonusQuestion
import com.punctuatah.app.engine.CompiledPuzzle
import com.punctuatah.app.engine.DynamicPuzzleGenerator
import com.punctuatah.app.engine.ErrorSpec
import com.punctuatah.app.engine.ErrorType
import com.punctuatah.app.engine.NewsCategory
import com.punctuatah.app.engine.PuzzleDefinition
import com.punctuatah.app.engine.PuzzleEngine
import com.punctuatah.app.engine.RawNewsArticle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import org.xmlpull.v1.XmlPullParser
import java.io.StringReader
import java.net.HttpURLConnection
import java.net.URL
import java.time.LocalDate

class LiveNewsRepository(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private data class FeedConfig(
        val url: String,
        val sourceName: String,
        val category: NewsCategory
    )

    private val feeds = listOf(
        FeedConfig("https://www.theguardian.com/world/rss", "The Guardian", NewsCategory.WORLD),
        FeedConfig("https://www.theguardian.com/science/rss", "The Guardian", NewsCategory.SCIENCE),
        FeedConfig("https://feeds.arstechnica.com/arstechnica/index", "Ars Technica", NewsCategory.TECH),
        FeedConfig("https://www.theguardian.com/technology/rss", "The Guardian", NewsCategory.TECH),
        FeedConfig("https://www.theguardian.com/business/rss", "The Guardian", NewsCategory.BUSINESS),
        FeedConfig("https://www.theguardian.com/environment/rss", "The Guardian", NewsCategory.CLIMATE),
        FeedConfig("https://www.theguardian.com/society/health/rss", "The Guardian", NewsCategory.HEALTH),
        FeedConfig("https://www.theguardian.com/culture/rss", "The Guardian", NewsCategory.CULTURE)
    )

    fun loadCachedForToday(today: LocalDate = LocalDate.now()): List<CompiledPuzzle> {
        val cachedDate = prefs.getString(KEY_CACHE_DATE, null)
        if (cachedDate != today.toString()) return emptyList()
        val raw = prefs.getString(KEY_CACHE_JSON, null) ?: return emptyList()
        return deserializePuzzles(raw)
    }

    suspend fun fetchDailyEdition(
        today: LocalDate = LocalDate.now(),
        forceRefresh: Boolean = false
    ): List<CompiledPuzzle> = withContext(Dispatchers.IO) {
        if (!forceRefresh) {
            val cached = loadCachedForToday(today)
            if (cached.size >= MIN_DAILY_STORIES) {
                return@withContext cached
            }
        }

        val todayStr = today.toString()
        val fetchedByFeed: List<List<RawNewsArticle>> = coroutineScope {
            feeds.map { feed ->
                async {
                    runCatching { fetchAndParseFeed(feed, todayStr) }.getOrElse { emptyList() }
                }
            }.awaitAll()
        }

        val allRaw = fetchedByFeed.flatten().distinctBy { it.sourceUrl }
        if (allRaw.isEmpty()) {
            return@withContext loadCachedForToday(today)
        }

        val allTakeaways = allRaw.map { it.takeawaySnippet }

        // Compile up to 4 stories per category so Today's Edition has rich multi-story breadth (up to 21+ live articles)
        val perCategory = LinkedHashMap<NewsCategory, MutableList<CompiledPuzzle>>()
        NewsCategory.entries.forEach { perCategory[it] = mutableListOf() }

        var nextNumber = 101
        for (raw in allRaw) {
            val bucket = perCategory[raw.category] ?: continue
            if (bucket.size >= 4) continue
            val distractors = allRaw
                .asSequence()
                .filter { it.id != raw.id }
                .map { it.takeawaySnippet }
                .toList()
            val compiled = DynamicPuzzleGenerator.generate(
                article = raw,
                puzzleNumber = nextNumber,
                otherTakeaways = if (distractors.size >= 2) distractors else allTakeaways
            )
            if (compiled != null) {
                bucket.add(compiled)
                nextNumber++
            }
        }

        // Interleave across categories round-robin so Today's Edition #1..#7 spans all 7 beats!
        val interleaved = mutableListOf<CompiledPuzzle>()
        var round = 0
        while (true) {
            var addedThisRound = false
            for (cat in NewsCategory.entries) {
                val list = perCategory[cat] ?: continue
                if (round < list.size) {
                    interleaved.add(list[round])
                    addedThisRound = true
                }
            }
            if (!addedThisRound) break
            round++
        }

        // Renumber cleanly 1..N for today's live edition
        val numbered = interleaved.mapIndexed { idx, compiled ->
            val def = compiled.definition.copy(number = idx + 1)
            PuzzleEngine.compile(def)
        }

        if (numbered.isNotEmpty()) {
            saveCache(todayStr, numbered)
        }

        numbered
    }

    private fun fetchAndParseFeed(feed: FeedConfig, todayStr: String): List<RawNewsArticle> {
        val conn = (URL(feed.url).openConnection() as HttpURLConnection).apply {
            connectTimeout = 6000
            readTimeout = 7000
            requestMethod = "GET"
            setRequestProperty("User-Agent", "Punctuatah/1.0 (Android)")
            instanceFollowRedirects = true
        }
        return try {
            if (conn.responseCode !in 200..299) return emptyList()
            val xml = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            parseRssXml(xml, feed, todayStr)
        } finally {
            conn.disconnect()
        }
    }

    private fun parseRssXml(xml: String, feed: FeedConfig, todayStr: String): List<RawNewsArticle> {
        val parser = Xml.newPullParser()
        parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false)
        parser.setInput(StringReader(xml))

        val results = mutableListOf<RawNewsArticle>()
        var inItem = false
        var title = ""
        var link = ""
        var description = ""
        var contentEncoded = ""
        var currentTag = ""

        var eventType = parser.eventType
        while (eventType != XmlPullParser.END_DOCUMENT) {
            when (eventType) {
                XmlPullParser.START_TAG -> {
                    currentTag = parser.name.lowercase()
                    if (currentTag == "item") {
                        inItem = true
                        title = ""
                        link = ""
                        description = ""
                        contentEncoded = ""
                    }
                }
                XmlPullParser.TEXT -> {
                    if (inItem) {
                        val txt = parser.text ?: ""
                        when (currentTag) {
                            "title" -> title += txt
                            "link" -> link += txt
                            "description" -> description += txt
                            "content:encoded", "encoded" -> contentEncoded += txt
                        }
                    }
                }
                XmlPullParser.END_TAG -> {
                    if (parser.name.equals("item", ignoreCase = true) && inItem) {
                        inItem = false
                        val rawArticle = buildRawArticle(
                            title = title,
                            link = link,
                            descriptionHtml = description,
                            encodedHtml = contentEncoded,
                            feed = feed,
                            todayStr = todayStr
                        )
                        if (rawArticle != null) {
                            results.add(rawArticle)
                        }
                        if (results.size >= 10) break
                    }
                    currentTag = ""
                }
            }
            eventType = parser.next()
        }
        return results
    }

    private fun buildRawArticle(
        title: String,
        link: String,
        descriptionHtml: String,
        encodedHtml: String,
        feed: FeedConfig,
        todayStr: String
    ): RawNewsArticle? {
        val cleanTitle = cleanPlainText(stripHtml(title))
        val cleanLink = link.trim()
        if (cleanTitle.length < 15 || !cleanLink.startsWith("http")) return null

        val primaryHtml = if (encodedHtml.length > descriptionHtml.length + 120) encodedHtml else descriptionHtml
        val paragraphs = extractParagraphs(primaryHtml)
        if (paragraphs.isEmpty()) return null

        // Guardian descriptions often start with a short standfirst paragraph without a period, then full body paragraphs
        val firstPara = paragraphs.first()
        val bodyParagraphs = if (paragraphs.size >= 2 && firstPara.split(" ").size <= 35) {
            paragraphs.drop(1)
        } else {
            paragraphs
        }

        val combinedBody = bodyParagraphs.joinToString(" ") { ensureSentenceEnd(it) }
        val trimmedSummary = trimToWordWindow(combinedBody, minWords = 80, maxWords = 135)
            ?: trimToWordWindow(paragraphs.joinToString(" ") { ensureSentenceEnd(it) }, minWords = 80, maxWords = 135)
            ?: return null

        val takeaway = if (paragraphs.size >= 2 && firstPara.length in 35..150) {
            firstPara
        } else {
            extractFirstSentence(trimmedSummary)
        }

        val idHash = (cleanLink.hashCode().toLong() and 0xFFFFFFFFL).toString(16)
        return RawNewsArticle(
            id = "live-$todayStr-$idHash",
            headline = cleanTitle,
            category = feed.category,
            sourceName = feed.sourceName,
            sourceUrl = cleanLink,
            playDate = todayStr,
            cleanSummary = trimmedSummary,
            takeawaySnippet = takeaway
        )
    }

    private fun extractParagraphs(html: String): List<String> {
        val cleanedHtml = html
            .replace(Regex("(?i)<a[^>]*>\\s*Continue reading\\.{0,3}\\s*</a>"), "")
            .replace(Regex("(?i)Continue reading\\.{0,3}"), "")
            .replace(Regex("(?i)<figure[\\s\\S]*?</figure>"), "")
            .replace(Regex("(?i)<aside[\\s\\S]*?</aside>"), "")

        val parts = cleanedHtml.split(Regex("(?i)</p>|<br\\s*/?>"))
        return parts.mapNotNull { chunk ->
            val plain = cleanPlainText(stripHtml(chunk))
            if (plain.length < 25) null
            else if (plain.startsWith("Read full article", ignoreCase = true)) null
            else if (plain.startsWith("Comments", ignoreCase = true)) null
            else plain
        }
    }

    private fun stripHtml(html: String): String {
        return Html.fromHtml(html, Html.FROM_HTML_MODE_LEGACY).toString()
    }

    private fun cleanPlainText(text: String): String {
        return text
            .replace('\u00A0', ' ')
            .replace("\u2060", "")
            .replace("\u200B", "")
            .replace('’', '\'')
            .replace('‘', '\'')
            .replace('“', '"')
            .replace('”', '"')
            .replace("–", "-")
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    private fun ensureSentenceEnd(paragraph: String): String {
        val p = paragraph.trim()
        if (p.isEmpty()) return p
        val last = p.last()
        return if (last == '.' || last == '!' || last == '?' || last == '"') p else "$p."
    }

    private fun trimToWordWindow(text: String, minWords: Int, maxWords: Int): String? {
        val sentences = text.split(Regex("(?<=[.!?])\\s+")).filter { it.isNotBlank() }
        val acc = StringBuilder()
        var wordCount = 0
        for (sentence in sentences) {
            val sWords = sentence.split(Regex("\\s+")).size
            if (wordCount + sWords > maxWords && wordCount >= minWords) break
            if (acc.isNotEmpty()) acc.append(' ')
            acc.append(sentence)
            wordCount += sWords
            if (wordCount >= maxWords) break
        }
        val result = acc.toString().trim()
        val finalCount = result.split(Regex("\\s+")).filter { it.isNotEmpty() }.size
        return if (finalCount in minWords..(maxWords + 20)) result else null
    }

    private fun extractFirstSentence(text: String): String {
        val idx = text.indexOf(". ")
        return if (idx in 35..140) text.substring(0, idx + 1) else text.take(125)
    }

    private fun saveCache(dateStr: String, puzzles: List<CompiledPuzzle>) {
        val arr = JSONArray()
        puzzles.forEach { compiled ->
            val def = compiled.definition
            val obj = JSONObject().apply {
                put("id", def.id)
                put("number", def.number)
                put("playDate", def.playDate)
                put("headline", def.headline)
                put("category", def.category.name)
                put("sourceName", def.sourceName)
                put("sourceUrl", def.sourceUrl)
                put("cleanSummary", def.cleanSummary)
                put(
                    "errors",
                    JSONArray().apply {
                        def.errors.forEach { err ->
                            put(
                                JSONObject().apply {
                                    put("originalPhrase", err.originalPhrase)
                                    put("corruptedPhrase", err.corruptedPhrase)
                                    put("errorType", err.errorType.name)
                                    put("distractors", JSONArray(err.distractors))
                                    put("explanation", err.explanation)
                                }
                            )
                        }
                    }
                )
                put(
                    "bonus",
                    JSONObject().apply {
                        put("prompt", def.bonusQuestion.prompt)
                        put("options", JSONArray(def.bonusQuestion.options))
                        put("correctIndex", def.bonusQuestion.correctIndex)
                    }
                )
            }
            arr.put(obj)
        }
        prefs.edit()
            .putString(KEY_CACHE_DATE, dateStr)
            .putString(KEY_CACHE_JSON, arr.toString())
            .apply()
    }

    private fun deserializePuzzles(raw: String): List<CompiledPuzzle> {
        return runCatching {
            val arr = JSONArray(raw)
            val result = mutableListOf<CompiledPuzzle>()
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val errArr = obj.getJSONArray("errors")
                val errors = mutableListOf<ErrorSpec>()
                for (j in 0 until errArr.length()) {
                    val eo = errArr.getJSONObject(j)
                    val distArr = eo.getJSONArray("distractors")
                    val distractors = List(distArr.length()) { k -> distArr.getString(k) }
                    errors.add(
                        ErrorSpec(
                            originalPhrase = eo.getString("originalPhrase"),
                            corruptedPhrase = eo.getString("corruptedPhrase"),
                            errorType = ErrorType.valueOf(eo.getString("errorType")),
                            distractors = distractors,
                            explanation = eo.getString("explanation")
                        )
                    )
                }
                val bObj = obj.getJSONObject("bonus")
                val optArr = bObj.getJSONArray("options")
                val bonus = BonusQuestion(
                    prompt = bObj.getString("prompt"),
                    options = List(optArr.length()) { k -> optArr.getString(k) },
                    correctIndex = bObj.getInt("correctIndex")
                )
                val def = PuzzleDefinition(
                    id = obj.getString("id"),
                    number = obj.getInt("number"),
                    playDate = obj.getString("playDate"),
                    headline = obj.getString("headline"),
                    category = NewsCategory.valueOf(obj.getString("category")),
                    sourceName = obj.getString("sourceName"),
                    sourceUrl = obj.getString("sourceUrl"),
                    cleanSummary = obj.getString("cleanSummary"),
                    errors = errors,
                    bonusQuestion = bonus
                )
                runCatching { PuzzleEngine.compile(def) }.getOrNull()?.let { result.add(it) }
            }
            result
        }.getOrElse { emptyList() }
    }

    companion object {
        private const val PREFS_NAME = "punctuatah_live_news_v1"
        private const val KEY_CACHE_DATE = "cache_date"
        private const val KEY_CACHE_JSON = "cache_puzzles_json"
        private const val MIN_DAILY_STORIES = 5
    }
}
