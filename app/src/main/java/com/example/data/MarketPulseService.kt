package com.example.data

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.util.Xml
import com.example.core.AiGateway
import com.example.core.AiPrompts
import com.example.core.AiResponseCache
import com.example.core.ErrorSanitizer
import com.example.core.PromptInjectionGuard
import com.example.core.ReadinessMonitor
import com.example.core.SafeUrlValidator
import com.example.core.StructuredLogger
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import org.xmlpull.v1.XmlPullParser
import java.io.StringReader
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.TimeUnit

enum class MarketPulseCategory(val label: String) {
    ALL("All"),
    AI("AI & Models"),
    TRENDS("Hiring & Market"),
    LAYOFFS("Layoffs"),
    SKILLS_TECH("Skills & Tech")
}

data class MarketNewsItem(
    val id: String,
    val title: String,
    val source: String,
    val publishedLabel: String,
    val timestampMillis: Long,
    val summary: String,
    val url: String,
    val category: MarketPulseCategory,
    val signalBadge: String = ""
)

sealed class MarketPulseState {
    data object Checking : MarketPulseState()
    data class Offline(val reason: String) : MarketPulseState()
    data object Loading : MarketPulseState()
    data class Loaded(
        val items: List<MarketNewsItem>,
        val briefing: String,
        val fetchedAtLabel: String,
        val usedAiBriefing: Boolean
    ) : MarketPulseState()
    data class Error(val message: String) : MarketPulseState()
}

data class DailyNewsDigest(
    val title: String,
    val body: String,
    val careerHeadline: String? = null,
    val layoffsHeadline: String? = null,
    val isLive: Boolean = false
)

object MarketPulseService {
    private const val TAG = "MarketPulseService"

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    private val digestClient = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(12, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    private val briefingModel by lazy {
        Firebase.ai.generativeModel(
            modelName = AiPrompts.FALLBACK_MODEL,
            systemInstruction = content { text(AiPrompts.BASE_CAREER_SYSTEM_PREFIX) },
            generationConfig = generationConfig {
                temperature = 0.3f
                maxOutputTokens = 360
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.MINIMAL
                }
            }
        )
    }

    fun isInternetAvailable(context: Context): Boolean {
        return try {
            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
                ?: return false
            val activeNetwork = cm.activeNetwork ?: return false
            val caps = cm.getNetworkCapabilities(activeNetwork) ?: return false
            val hasInternet = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            val hasValidatedOrTransport =
                caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED) ||
                    caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
                    caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) ||
                    caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)
            val online = hasInternet && hasValidatedOrTransport
            ReadinessMonitor.update(isOnline = online)
            online
        } catch (e: Exception) {
            StructuredLogger.warn(TAG, "connectivity_check_failed", error = e)
            ReadinessMonitor.update(isOnline = false)
            false
        }
    }

    suspend fun fetchLiveMarketPulse(
        context: Context,
        targetCareer: String = "Software & AI Engineering"
    ): MarketPulseState = withContext(Dispatchers.IO) {
        if (!isInternetAvailable(context)) {
            return@withContext MarketPulseState.Offline(
                "No active Wi-Fi or mobile data connection detected. Turn on internet to load live AI, tech layoffs, skills, and market trend news."
            )
        }

        try {
            val allFetched = coroutineScope {
                val aiRssTask = async {
                    fetchGoogleNewsRss(
                        url = "https://news.google.com/rss/search?q=artificial+intelligence+OR+AI+models+OR+OpenAI+OR+Google+Gemini+when:7d&hl=en-US&gl=US&ceid=US:en",
                        defaultCategory = MarketPulseCategory.AI
                    )
                }
                val layoffsRssTask = async {
                    fetchGoogleNewsRss(
                        url = "https://news.google.com/rss/search?q=tech+layoffs+OR+software+layoffs+OR+workforce+reduction+when:14d&hl=en-US&gl=US&ceid=US:en",
                        defaultCategory = MarketPulseCategory.LAYOFFS
                    )
                }
                val trendsRssTask = async {
                    fetchGoogleNewsRss(
                        url = "https://news.google.com/rss/search?q=tech+job+market+hiring+engineering+careers+when:14d&hl=en-US&gl=US&ceid=US:en",
                        defaultCategory = MarketPulseCategory.TRENDS
                    )
                }
                val skillsRssTask = async {
                    fetchGoogleNewsRss(
                        url = "https://news.google.com/rss/search?q=kubernetes+OR+cloud+security+OR+pytorch+OR+rust+developer+skills+when:14d&hl=en-US&gl=US&ceid=US:en",
                        defaultCategory = MarketPulseCategory.SKILLS_TECH
                    )
                }
                val hnTask = async {
                    fetchHackerNewsStories()
                }
                awaitAll(aiRssTask, layoffsRssTask, trendsRssTask, skillsRssTask, hnTask).flatten()
            }

            if (allFetched.isEmpty()) {
                return@withContext if (!isInternetAvailable(context)) {
                    MarketPulseState.Offline(
                        "Internet connection was lost while fetching live feeds. Turn on Wi-Fi or mobile data and retry."
                    )
                } else {
                    MarketPulseState.Error(
                        "Could not reach live news sources right now. Check your internet connection and tap Retry."
                    )
                }
            }

            val deduped = allFetched
                .filter { it.title.isNotBlank() && SafeUrlValidator.validateHttpsUrl(it.url) != null }
                .distinctBy { it.title.lowercase().replace(Regex("[^a-z0-9]"), "").take(48) }
                .sortedByDescending { it.timestampMillis }
                .take(45)

            val (briefing, usedAi) = buildLiveMarketBriefing(deduped, targetCareer)
            val fetchedAt = SimpleDateFormat("MMM d, h:mm a", Locale.getDefault()).format(Date())

            MarketPulseState.Loaded(
                items = deduped,
                briefing = briefing,
                fetchedAtLabel = fetchedAt,
                usedAiBriefing = usedAi
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            StructuredLogger.error(TAG, "fetch_live_market_pulse_failed", error = e)
            if (!isInternetAvailable(context)) {
                MarketPulseState.Offline(
                    "Internet connection is turned off. Enable Wi-Fi or mobile data to fetch real-time tech market news."
                )
            } else {
                MarketPulseState.Error(
                    ErrorSanitizer.toUserMessage(
                        e,
                        fallback = "Failed to fetch live online updates right now. Please tap Retry."
                    )
                )
            }
        }
    }

    fun buildCareerSignalInsight(
        item: MarketNewsItem,
        targetCareer: String
    ): String {
        val safeTarget = targetCareer.ifBlank { "technical engineering" }
        val titleLower = item.title.lowercase()
        return when (item.category) {
            MarketPulseCategory.LAYOFFS ->
                "Signal for $safeTarget: Teams cutting general headcount still prioritize engineers with measurable reliability, cloud cost optimization, and production proof."
            MarketPulseCategory.AI ->
                if (titleLower.contains("agent") || titleLower.contains("eval") || titleLower.contains("model")) {
                    "Signal for $safeTarget: Growing AI capability shifts hiring toward engineers who can evaluate outputs, integrate APIs safely, and harden systems."
                } else {
                    "Signal for $safeTarget: Pair core domain fundamentals with applied AI tooling and verification practices to stay resilient."
                }
            MarketPulseCategory.SKILLS_TECH ->
                "Signal for $safeTarget: Prioritize hands-on projects using the core technologies highlighted here rather than surface-level familiarity."
            else ->
                "Signal for $safeTarget: Watch which competencies recurringly appear in active requisitions and align your next Roadmap project accordingly."
        }
    }

    fun buildDailyDigestFromItems(
        targetCareer: String,
        layoffsHeadline: String?,
        careerHeadline: String?
    ): DailyNewsDigest {
        val safeTarget = targetCareer.ifBlank { "Tech Careers" }
        val cleanCareer = careerHeadline?.trim()?.takeIf { it.isNotBlank() }
        val cleanLayoffs = layoffsHeadline?.trim()?.takeIf { it.isNotBlank() }

        val title = "Daily Pulse: $safeTarget"
        val body = when {
            cleanCareer != null && cleanLayoffs != null ->
                "Field: ${cleanCareer.take(85)} • Layoffs: ${cleanLayoffs.take(85)}"
            cleanCareer != null ->
                "Career update: ${cleanCareer.take(150)}"
            cleanLayoffs != null ->
                "Layoff watch: ${cleanLayoffs.take(150)}"
            else ->
                "Check today's $safeTarget hiring shifts and layoff news in Market Pulse."
        }
        return DailyNewsDigest(
            title = title,
            body = body,
            careerHeadline = cleanCareer,
            layoffsHeadline = cleanLayoffs,
            isLive = cleanCareer != null || cleanLayoffs != null
        )
    }

    suspend fun fetchDailyNotificationDigest(
        context: Context,
        targetCareer: String
    ): DailyNewsDigest = withContext(Dispatchers.IO) {
        val safeTarget = targetCareer.ifBlank { "Software & AI Engineering" }
        if (!isInternetAvailable(context)) {
            return@withContext buildDailyDigestFromItems(safeTarget, null, null)
        }
        try {
            val encodedCareer = java.net.URLEncoder.encode(
                "$safeTarget hiring OR career OR skills when:7d",
                "UTF-8"
            )
            val (careerHeadlines, layoffHeadlines) = coroutineScope {
                val careerTask = async {
                    fetchGoogleNewsRss(
                        url = "https://news.google.com/rss/search?q=$encodedCareer&hl=en-US&gl=US&ceid=US:en",
                        defaultCategory = MarketPulseCategory.TRENDS,
                        httpClient = digestClient
                    )
                }
                val layoffTask = async {
                    fetchGoogleNewsRss(
                        url = "https://news.google.com/rss/search?q=tech+layoffs+OR+workforce+reduction+when:7d&hl=en-US&gl=US&ceid=US:en",
                        defaultCategory = MarketPulseCategory.LAYOFFS,
                        httpClient = digestClient
                    )
                }
                careerTask.await() to layoffTask.await()
            }
            buildDailyDigestFromItems(
                targetCareer = safeTarget,
                layoffsHeadline = layoffHeadlines.firstOrNull()?.title,
                careerHeadline = careerHeadlines.firstOrNull()?.title
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            StructuredLogger.warn(TAG, "daily_digest_fetch_failed", error = e)
            buildDailyDigestFromItems(safeTarget, null, null)
        }
    }

    private fun fetchGoogleNewsRss(
        url: String,
        defaultCategory: MarketPulseCategory,
        httpClient: OkHttpClient = client
    ): List<MarketNewsItem> {
        val results = mutableListOf<MarketNewsItem>()
        try {
            val request = Request.Builder()
                .url(url)
                .header("User-Agent", "HorizonMapAndroid/1.0")
                .build()

            httpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return emptyList()
                val xml = response.body?.string().orEmpty()
                if (xml.isBlank()) return emptyList()

                val parser = Xml.newPullParser()
                parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false)
                parser.setInput(StringReader(xml))

                var insideItem = false
                var title = ""
                var link = ""
                var pubDate = ""
                var source = ""
                var description = ""
                var eventType = parser.eventType

                while (eventType != XmlPullParser.END_DOCUMENT && results.size < 12) {
                    when (eventType) {
                        XmlPullParser.START_TAG -> {
                            when (parser.name.lowercase()) {
                                "item" -> {
                                    insideItem = true
                                    title = ""
                                    link = ""
                                    pubDate = ""
                                    source = ""
                                    description = ""
                                }
                                "title" -> if (insideItem) title = safeNextText(parser)
                                "link" -> if (insideItem) link = safeNextText(parser)
                                "pubdate" -> if (insideItem) pubDate = safeNextText(parser)
                                "source" -> if (insideItem) source = safeNextText(parser)
                                "description" -> if (insideItem) description = safeNextText(parser)
                            }
                        }
                        XmlPullParser.END_TAG -> {
                            if (parser.name.equals("item", ignoreCase = true) && insideItem) {
                                insideItem = false
                                val cleanTitle = cleanHeadlineTitle(title, source)
                                val cleanSummary = stripHtml(description).let { desc ->
                                    if (desc.isBlank() || desc.equals(cleanTitle, ignoreCase = true)) {
                                        "Live report via ${source.ifBlank { "Google News" }} covering ${defaultCategory.label.lowercase()} developments."
                                    } else {
                                        desc.take(180)
                                    }
                                }
                                val millis = parseRssDate(pubDate)
                                if (cleanTitle.isNotBlank() && link.startsWith("https://", ignoreCase = true)) {
                                    results.add(
                                        MarketNewsItem(
                                            id = "${defaultCategory.name}_${cleanTitle.hashCode()}",
                                            title = cleanTitle,
                                            source = source.ifBlank { "Tech News" },
                                            publishedLabel = formatRelativeTime(millis),
                                            timestampMillis = millis,
                                            summary = cleanSummary,
                                            url = link,
                                            category = classifyHeadline(cleanTitle, defaultCategory),
                                            signalBadge = "LIVE FEED"
                                        )
                                    )
                                }
                            }
                        }
                    }
                    eventType = parser.next()
                }
            }
        } catch (e: Exception) {
            StructuredLogger.warn(
                TAG,
                "rss_fetch_failed",
                fields = mapOf("category" to defaultCategory.name),
                error = e
            )
        }
        return results
    }

    private fun fetchHackerNewsStories(): List<MarketNewsItem> {
        val results = mutableListOf<MarketNewsItem>()
        try {
            val url = "https://hn.algolia.com/api/v1/search?query=AI%20OR%20layoffs%20OR%20hiring%20OR%20LLM%20OR%20Kubernetes%20OR%20Rust&tags=story&hitsPerPage=18"
            val request = Request.Builder()
                .url(url)
                .header("User-Agent", "HorizonMapAndroid/1.0")
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return emptyList()
                val body = response.body?.string().orEmpty()
                if (body.isBlank()) return emptyList()

                val json = JSONObject(body)
                val hits = json.optJSONArray("hits") ?: return emptyList()
                for (i in 0 until hits.length()) {
                    val hit = hits.optJSONObject(i) ?: continue
                    val title = hit.optString("title").trim()
                    val objectId = hit.optString("objectID")
                    val storyUrl = hit.optString("url").takeIf { it.startsWith("https://", ignoreCase = true) }
                        ?: "https://news.ycombinator.com/item?id=$objectId"
                    val points = hit.optInt("points", 0)
                    val comments = hit.optInt("num_comments", 0)
                    val createdSec = hit.optLong("created_at_i", 0L)
                    val millis = if (createdSec > 0L) createdSec * 1000L else System.currentTimeMillis()
                    val cat = classifyHeadline(title, MarketPulseCategory.TRENDS)

                    if (title.isNotBlank()) {
                        results.add(
                            MarketNewsItem(
                                id = "hn_$objectId",
                                title = title,
                                source = "Hacker News",
                                publishedLabel = formatRelativeTime(millis),
                                timestampMillis = millis,
                                summary = "Engineering discussion • $points points and $comments comments on technical market shifts.",
                                url = storyUrl,
                                category = cat,
                                signalBadge = if (points >= 100) "TRENDING ($points pts)" else "$points pts"
                            )
                        )
                    }
                }
            }
        } catch (e: Exception) {
            StructuredLogger.warn(TAG, "hn_fetch_failed", error = e)
        }
        return results
    }

    private suspend fun buildLiveMarketBriefing(
        items: List<MarketNewsItem>,
        targetCareer: String
    ): Pair<String, Boolean> {
        val aiCount = items.count { it.category == MarketPulseCategory.AI }
        val layoffCount = items.count { it.category == MarketPulseCategory.LAYOFFS }
        val trendCount = items.count { it.category == MarketPulseCategory.TRENDS }
        val skillsCount = items.count { it.category == MarketPulseCategory.SKILLS_TECH }
        val safeTarget = targetCareer.ifBlank { "Technical Engineering" }

        val heuristicBriefing = buildString {
            append("Tracking ${items.size} live online signals for your $safeTarget destination: ")
            append("$aiCount AI & models, $trendCount hiring & market, $skillsCount skills & stack, and $layoffCount layoff alerts. ")
            val topHeadline = items.firstOrNull()?.title
            if (!topHeadline.isNullOrBlank()) {
                append("Latest headline: \"$topHeadline\".")
            }
        }

        return try {
            val headlinesText = items.take(16).joinToString("\n") { "- [${it.category.label}] ${it.title} (${it.source})" }
            val guardedHeadlines = PromptInjectionGuard.sanitizeAndWrap(
                raw = headlinesText,
                source = "market_feeds",
                maxChars = 3500
            )
            val guardedTarget = PromptInjectionGuard.sanitizeAndWrap(
                raw = safeTarget,
                source = "target_career",
                maxChars = 150
            )
            val prompt = """
                Task: Technical career market analyst briefing.
                Write exactly 3 crisp sentences in plain prose (no markdown bullets, never invent statistics or hiring guarantees):
                (1) Key AI/technology momentum from the headlines below,
                (2) Hiring/layoff posture in the market right now, and
                (3) One grounded action a candidate should prioritize next.

                Target career:
                ${guardedTarget.wrappedBlock}

                Live headlines:
                ${guardedHeadlines.wrappedBlock}
            """.trimIndent()

            val result = AiGateway.shared.executeUnary(
                feature = "market_briefing",
                cacheInputKey = "$safeTarget|${guardedHeadlines.sanitizedRaw}",
                untrustedInputs = listOf(headlinesText, safeTarget),
                primaryModelName = AiPrompts.FALLBACK_MODEL,
                fallbackModelName = null,
                cacheTtlMillis = AiResponseCache.SHORT_TTL_MS,
                estimatedTokens = 450
            ) { _, _ ->
                AiGateway.collectStreamedText(briefingModel, prompt)
            }
            val text = result.text.trim()
            if (text.isNotBlank()) {
                text to true
            } else {
                heuristicBriefing to false
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            StructuredLogger.warn(TAG, "market_briefing_ai_fallback", error = e)
            heuristicBriefing to false
        }
    }

    private fun safeNextText(parser: XmlPullParser): String {
        return try {
            parser.nextText().trim()
        } catch (_: Exception) {
            ""
        }
    }

    private fun cleanHeadlineTitle(rawTitle: String, source: String): String {
        var cleaned = rawTitle.trim()
        if (source.isNotBlank() && cleaned.endsWith(" - $source")) {
            cleaned = cleaned.removeSuffix(" - $source").trim()
        }
        return cleaned
    }

    private fun stripHtml(html: String): String {
        return html
            .replace(Regex("<[^>]*>"), " ")
            .replace("&amp;", "&")
            .replace("&quot;", "\"")
            .replace("&#39;", "'")
            .replace("&nbsp;", " ")
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    private fun classifyHeadline(title: String, fallback: MarketPulseCategory): MarketPulseCategory {
        val lower = title.lowercase()
        return when {
            lower.contains("layoff") || lower.contains("laid off") || lower.contains("job cuts") ||
                lower.contains("workforce reduction") || lower.contains("downsizing") || lower.contains("severance") -> MarketPulseCategory.LAYOFFS
            lower.contains("kubernetes") || lower.contains("rust") || lower.contains("pytorch") ||
                lower.contains("docker") || lower.contains("terraform") || lower.contains("cybersecurity") ||
                lower.contains("python") || lower.contains("typescript") || lower.contains("postgres") -> MarketPulseCategory.SKILLS_TECH
            lower.contains("ai") || lower.contains("llm") || lower.contains("gemini") || lower.contains("openai") ||
                lower.contains("anthropic") || lower.contains("claude") || lower.contains("nvidia") ||
                lower.contains("model") || lower.contains("agentic") -> MarketPulseCategory.AI
            lower.contains("hiring") || lower.contains("job market") || lower.contains("salary") ||
                lower.contains("shortage") || lower.contains("skills") || lower.contains("engineer") -> MarketPulseCategory.TRENDS
            else -> fallback
        }
    }

    private fun parseRssDate(dateStr: String): Long {
        if (dateStr.isBlank()) return System.currentTimeMillis()
        val formats = listOf(
            "EEE, dd MMM yyyy HH:mm:ss zzz",
            "EEE, dd MMM yyyy HH:mm:ss Z"
        )
        for (pattern in formats) {
            try {
                val sdf = SimpleDateFormat(pattern, Locale.ENGLISH).apply {
                    timeZone = TimeZone.getTimeZone("GMT")
                }
                val parsed = sdf.parse(dateStr)
                if (parsed != null) return parsed.time
            } catch (_: Exception) {
            }
        }
        return System.currentTimeMillis()
    }

    private fun formatRelativeTime(timestampMillis: Long): String {
        val diffMinutes = ((System.currentTimeMillis() - timestampMillis) / 60_000L).coerceAtLeast(0L)
        return when {
            diffMinutes < 60L -> "${diffMinutes.coerceAtLeast(1)}m ago"
            diffMinutes < 1_440L -> "${diffMinutes / 60L}h ago"
            diffMinutes < 10_080L -> "${diffMinutes / 1_440L}d ago"
            else -> SimpleDateFormat("MMM d", Locale.getDefault()).format(Date(timestampMillis))
        }
    }
}
