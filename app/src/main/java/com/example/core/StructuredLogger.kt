package com.example.core

import android.util.Log
import java.util.Locale

enum class LogLevel {
    DEBUG,
    INFO,
    WARN,
    ERROR
}

fun interface LogSink {
    fun log(level: LogLevel, tag: String, line: String)
}

object Redactor {
    private val EMAIL_REGEX = Regex("""[a-zA-Z0-9._%+\-]+@[a-zA-Z0-9.\-]+\.[a-zA-Z]{2,}""")
    private val GOOGLE_API_KEY_REGEX = Regex("""AIza[0-9A-Za-z\-_]{12,}""")
    private val OPENAI_KEY_REGEX = Regex("""sk-[0-9A-Za-z\-_]{12,}""")
    private val BEARER_REGEX = Regex("""(?i)\bbearer\s+[a-zA-Z0-9\-._~+/]+=*""")
    private val JWT_REGEX = Regex("""eyJ[a-zA-Z0-9_\-]+\.eyJ[a-zA-Z0-9_\-]+\.[a-zA-Z0-9_\-]*""")

    private val SENSITIVE_KEYS = setOf(
        "email", "user_email", "token", "id_token", "idtoken", "access_token",
        "refresh_token", "password", "secret", "apikey", "api_key",
        "authorization", "auth_header", "prompt", "raw_prompt", "resume",
        "resume_text", "jd_text", "transcript", "raw_text", "cookie"
    )

    fun maskUserId(uid: String?): String {
        val clean = uid?.trim().orEmpty()
        if (clean.isEmpty()) return "anon"
        if (clean.length <= 4) return "usr_***"
        return "usr_***${clean.takeLast(4)}"
    }

    fun sanitizeText(raw: String?, maxLength: Int = 240): String {
        if (raw.isNullOrBlank()) return ""
        var cleaned = raw
            .replace("\r", " ")
            .replace("\n", " ")
            .trim()
        cleaned = EMAIL_REGEX.replace(cleaned, "[REDACTED_EMAIL]")
        cleaned = GOOGLE_API_KEY_REGEX.replace(cleaned, "[REDACTED_API_KEY]")
        cleaned = OPENAI_KEY_REGEX.replace(cleaned, "[REDACTED_SECRET]")
        cleaned = BEARER_REGEX.replace(cleaned, "Bearer [REDACTED_TOKEN]")
        cleaned = JWT_REGEX.replace(cleaned, "[REDACTED_JWT]")
        return if (cleaned.length > maxLength) {
            cleaned.take(maxLength) + "...[truncated]"
        } else {
            cleaned
        }
    }

    fun redactFields(fields: Map<String, Any?>): Map<String, String> {
        val result = linkedMapOf<String, String>()
        for ((key, value) in fields) {
            val normalizedKey = key.trim().lowercase(Locale.ROOT)
            result[key] = when {
                normalizedKey in SENSITIVE_KEYS -> "[REDACTED]"
                normalizedKey == "userid" || normalizedKey == "uid" -> maskUserId(value?.toString())
                value == null -> "null"
                else -> sanitizeText(value.toString(), maxLength = 200)
            }
        }
        return result
    }
}

object StructuredLogger {
    private val androidLogcatSink = LogSink { level, tag, line ->
        val loggedToLogcat = runCatching {
            when (level) {
                LogLevel.DEBUG -> Log.d(tag, line)
                LogLevel.INFO -> Log.i(tag, line)
                LogLevel.WARN -> Log.w(tag, line)
                LogLevel.ERROR -> Log.e(tag, line)
            }
        }.isSuccess
        if (!loggedToLogcat) {
            println("[$level][$tag] $line")
        }
    }

    @Volatile
    private var sink: LogSink = androidLogcatSink

    fun setSinkForTesting(customSink: LogSink?) {
        sink = customSink ?: androidLogcatSink
    }

    fun formatLine(
        event: String,
        fields: Map<String, Any?> = emptyMap(),
        error: Throwable? = null
    ): String {
        val redacted = Redactor.redactFields(fields)
        val sb = StringBuilder()
        sb.append("event=").append(Redactor.sanitizeText(event, 80))
        redacted.forEach { (k, v) ->
            val safeKey = k.replace(Regex("[^a-zA-Z0-9_.]"), "_")
            sb.append(' ').append(safeKey).append("=\"").append(v.replace("\"", "'")).append('"')
        }
        if (error != null) {
            val errType = error::class.java.simpleName.ifBlank { "Exception" }
            val errMsg = Redactor.sanitizeText(error.message, maxLength = 160)
            sb.append(" error_type=\"").append(errType).append('"')
            if (errMsg.isNotEmpty()) {
                sb.append(" error_msg=\"").append(errMsg.replace("\"", "'")).append('"')
            }
        }
        return sb.toString()
    }

    fun debug(tag: String, event: String, fields: Map<String, Any?> = emptyMap()) {
        sink.log(LogLevel.DEBUG, tag, formatLine(event, fields))
    }

    fun info(tag: String, event: String, fields: Map<String, Any?> = emptyMap()) {
        sink.log(LogLevel.INFO, tag, formatLine(event, fields))
    }

    fun warn(tag: String, event: String, fields: Map<String, Any?> = emptyMap(), error: Throwable? = null) {
        sink.log(LogLevel.WARN, tag, formatLine(event, fields, error))
    }

    fun error(tag: String, event: String, fields: Map<String, Any?> = emptyMap(), error: Throwable? = null) {
        sink.log(LogLevel.ERROR, tag, formatLine(event, fields, error))
    }
}
