package com.example.core

import java.security.MessageDigest

data class AiCacheStats(
    val hits: Long,
    val misses: Long,
    val entries: Int
)

class AiResponseCache(
    private val maxEntries: Int = 96,
    private val clockMillis: () -> Long = { System.currentTimeMillis() }
) {
    private data class CacheEntry(
        val value: String,
        val expiresAtMillis: Long,
        val userId: String,
        val feature: String
    )

    private val lock = Any()
    private val store = object : LinkedHashMap<String, CacheEntry>(32, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, CacheEntry>?): Boolean {
            return size > maxEntries
        }
    }
    private var hitCount = 0L
    private var missCount = 0L

    fun buildKey(
        userId: String,
        feature: String,
        promptVersion: String,
        modelName: String,
        normalizedInput: String
    ): String {
        val safeUser = userId.ifBlank { "local_user" }
        val canonicalInput = normalizedInput
            .trim()
            .replace(Regex("\\s+"), " ")
        val digest = sha256Hex("$safeUser|$feature|$promptVersion|$modelName|$canonicalInput")
        return "$safeUser:$feature:$promptVersion:$modelName:$digest"
    }

    fun get(key: String): String? {
        val now = clockMillis()
        synchronized(lock) {
            val entry = store[key]
            if (entry == null) {
                missCount++
                return null
            }
            if (entry.expiresAtMillis <= now) {
                store.remove(key)
                missCount++
                return null
            }
            hitCount++
            return entry.value
        }
    }

    fun put(
        key: String,
        value: String,
        userId: String,
        feature: String,
        ttlMillis: Long = DEFAULT_TTL_MS
    ) {
        if (value.isBlank() || ttlMillis <= 0L) return
        val now = clockMillis()
        synchronized(lock) {
            store[key] = CacheEntry(
                value = value,
                expiresAtMillis = now + ttlMillis,
                userId = userId.ifBlank { "local_user" },
                feature = feature
            )
        }
    }

    fun invalidateUser(userId: String) {
        val target = userId.ifBlank { "local_user" }
        synchronized(lock) {
            val iter = store.entries.iterator()
            while (iter.hasNext()) {
                if (iter.next().value.userId == target) {
                    iter.remove()
                }
            }
        }
    }

    fun invalidateFeature(feature: String) {
        synchronized(lock) {
            val iter = store.entries.iterator()
            while (iter.hasNext()) {
                if (iter.next().value.feature == feature) {
                    iter.remove()
                }
            }
        }
    }

    fun clearAll() {
        synchronized(lock) {
            store.clear()
            hitCount = 0L
            missCount = 0L
        }
    }

    fun stats(): AiCacheStats {
        synchronized(lock) {
            return AiCacheStats(hits = hitCount, misses = missCount, entries = store.size)
        }
    }

    companion object {
        const val DEFAULT_TTL_MS = 10 * 60_000L // 10 minutes
        const val SHORT_TTL_MS = 3 * 60_000L // 3 minutes for live market news briefing

        private fun sha256Hex(raw: String): String {
            val bytes = MessageDigest.getInstance("SHA-256").digest(raw.toByteArray(Charsets.UTF_8))
            val sb = StringBuilder(bytes.size * 2)
            for (b in bytes) {
                sb.append(String.format("%02x", b.toInt() and 0xFF))
            }
            return sb.toString()
        }
    }
}
