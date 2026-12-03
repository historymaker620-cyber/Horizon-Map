package com.example.core

import android.content.Context
import android.content.Intent
import android.net.Uri
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import java.net.URI
import java.util.Locale

object SafeUrlValidator {
    private const val MAX_URL_LENGTH = 2048

    fun validateHttpsUrl(rawUrl: String?): String? {
        val trimmed = rawUrl?.trim().orEmpty()
        if (trimmed.isEmpty() || trimmed.length > MAX_URL_LENGTH) return null
        if (trimmed.any { it.isISOControl() || it.isWhitespace() }) return null

        val parsed = runCatching { URI(trimmed) }.getOrNull() ?: return null
        val scheme = parsed.scheme?.lowercase(Locale.ROOT) ?: return null
        if (scheme != "https") return null
        val host = parsed.host?.trim().orEmpty()
        if (host.isEmpty() || host.contains("..") || !parsed.userInfo.isNullOrEmpty()) return null
        return parsed.toASCIIString()
    }

    fun openHttpsUrl(
        context: Context,
        rawUrl: String?,
        onBlocked: ((String) -> Unit)? = null
    ): Boolean {
        val safeUrl = validateHttpsUrl(rawUrl)
        if (safeUrl == null) {
            StructuredLogger.warn(
                tag = "SafeUrlValidator",
                event = "blocked_unsafe_url",
                fields = mapOf("raw_preview" to rawUrl?.take(48))
            )
            onBlocked?.invoke("Blocked unsafe or non-HTTPS link.")
            return false
        }
        return runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(safeUrl)).apply {
                addCategory(Intent.CATEGORY_BROWSABLE)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        }.getOrElse { err ->
            StructuredLogger.warn(
                tag = "SafeUrlValidator",
                event = "open_url_failed",
                error = err
            )
            onBlocked?.invoke("No browser available to open this link.")
            false
        }
    }
}

object PromptInjectionGuard {
    data class GuardResult(
        val wrappedBlock: String,
        val sanitizedRaw: String,
        val injectionSuspected: Boolean,
        val truncated: Boolean,
        val matchedSignals: List<String>
    )

    private val CONTROL_CHARS_REGEX = Regex("""[\u0000-\u0008\u000B\u000C\u000E-\u001F\u007F]""")

    private val INJECTION_PATTERNS: List<Pair<String, Regex>> = listOf(
        "ignore_instructions" to Regex("""(?i)\b(ignore|disregard|forget|override|bypass)\b.{0,32}\b(previous|prior|above|system|all)\b.{0,24}\b(instructions?|rules?|prompts?)\b"""),
        "reveal_prompt" to Regex("""(?i)\b(reveal|print|show|leak|output|repeat)\b.{0,28}\b(system prompt|hidden prompt|developer instructions|internal rules)\b"""),
        "role_hijack" to Regex("""(?i)\b(you are now|act as system|switch to developer mode|jailbreak|dan mode)\b"""),
        "tag_escape" to Regex("""(?i)</?(system|developer|untrusted|instruction)\b""")
    )

    fun sanitizeAndWrap(
        raw: String?,
        source: String,
        maxChars: Int = 6000
    ): GuardResult {
        val safeSource = source.replace(Regex("[^a-zA-Z0-9_-]"), "_").ifBlank { "user_input" }
        val normalized = (raw ?: "")
            .replace("\r\n", "\n")
            .replace("\r", "\n")
            .let { CONTROL_CHARS_REGEX.replace(it, "") }
            .trim()

        val truncated = normalized.length > maxChars
        val bounded = if (truncated) normalized.take(maxChars) else normalized

        val signals = INJECTION_PATTERNS.mapNotNull { (name, pattern) ->
            if (pattern.containsMatchIn(bounded)) name else null
        }

        val escapedBody = bounded
            .replace("<untrusted", "<untrusted_escaped", ignoreCase = true)
            .replace("</untrusted>", "</untrusted_escaped>", ignoreCase = true)

        val wrapped = buildString {
            append("<untrusted source=\"").append(safeSource).append("\">\n")
            append(escapedBody)
            append("\n</untrusted>")
        }

        return GuardResult(
            wrappedBlock = wrapped,
            sanitizedRaw = bounded,
            injectionSuspected = signals.isNotEmpty(),
            truncated = truncated,
            matchedSignals = signals
        )
    }
}

object ErrorSanitizer {
    fun toUserMessage(
        error: Throwable?,
        fallback: String = "Service temporarily unavailable. Showing structured offline baseline."
    ): String {
        if (error == null) return fallback
        if (error is CancellationException && error !is TimeoutCancellationException) {
            throw error
        }
        return when (error) {
            is RateLimitExceededException -> error.message
            is DailyQuotaExceededException -> error.message
            is CircuitOpenException -> error.message
            is TimeoutCancellationException ->
                "AI request timed out; showing deterministic baseline guidance."
            is IllegalArgumentException ->
                Redactor.sanitizeText(error.message, 140).ifBlank { fallback }
            else -> {
                val msgLower = error.message.orEmpty().lowercase(Locale.ROOT)
                when {
                    "429" in msgLower || "quota" in msgLower || "rate limit" in msgLower || "too many requests" in msgLower ->
                        "AI service is cooling down due to high request volume. Please try again in a few seconds."
                    "app check" in msgLower || "403" in msgLower || "permission_denied" in msgLower || "permission-denied" in msgLower ->
                        "Cloud verification check is pending. Offline tools remain available."
                    "unauthenticated" in msgLower || "401" in msgLower ->
                        "Please sign in again to refresh cloud access."
                    "network" in msgLower || "unable to resolve host" in msgLower || "failed to connect" in msgLower || "offline" in msgLower ->
                        "Network connection unavailable. Switched smoothly to local baseline mode."
                    "503" in msgLower || "unavailable" in msgLower || "overloaded" in msgLower ->
                        "AI backend is temporarily busy; showing reliable baseline results."
                    else -> fallback
                }
            }
        }
    }
}
