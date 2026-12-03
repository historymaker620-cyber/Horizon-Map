package com.example.core

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.ArrayDeque
import java.util.Calendar
import java.util.TimeZone
import kotlin.math.min
import kotlin.random.Random

class RateLimitExceededException(
    val retryAfterSeconds: Int,
    override val message: String = "Too many AI requests. Please try again in $retryAfterSeconds seconds."
) : RuntimeException(message)

class DailyQuotaExceededException(
    override val message: String = "Daily AI fair-use quota reached. Deterministic skill tools and cached analyses remain available."
) : RuntimeException(message)

data class AiUsageSnapshot(
    val userIdMasked: String = "anon",
    val callsToday: Int = 0,
    val dailyCallLimit: Int = 80,
    val tokensToday: Int = 0,
    val dailyTokenLimit: Int = 120_000,
    val cacheHitsToday: Int = 0,
    val rpmUsed: Int = 0,
    val rpmLimit: Int = 12,
    val cooldownSecondsRemaining: Int = 0,
    val circuitOpen: Boolean = false
)

class AiRateLimiter(
    val rpmLimit: Int = 12,
    val dailyCallLimit: Int = 80,
    val dailyTokenLimit: Int = 120_000,
    val windowMillis: Long = 60_000L,
    private val clockMillis: () -> Long = { System.currentTimeMillis() }
) {
    private data class UserBucket(
        var dayKey: Int,
        val recentTimestamps: ArrayDeque<Long> = ArrayDeque(),
        var callsToday: Int = 0,
        var tokensToday: Int = 0,
        var cacheHitsToday: Int = 0
    )

    private val lock = Any()
    private val buckets = HashMap<String, UserBucket>()
    private val _usageFlow = MutableStateFlow(
        AiUsageSnapshot(
            dailyCallLimit = dailyCallLimit,
            dailyTokenLimit = dailyTokenLimit,
            rpmLimit = rpmLimit
        )
    )
    val usageFlow: StateFlow<AiUsageSnapshot> = _usageFlow.asStateFlow()

    @Volatile
    private var circuitOpenFlag: Boolean = false

    fun setCircuitOpenStatus(open: Boolean, activeUserId: String? = null) {
        synchronized(lock) {
            circuitOpenFlag = open
            if (activeUserId != null) {
                _usageFlow.value = buildSnapshotLocked(activeUserId)
            } else {
                _usageFlow.value = _usageFlow.value.copy(circuitOpen = open)
            }
        }
    }

    fun checkAndReserve(userId: String, estimatedTokens: Int = 600) {
        val now = clockMillis()
        val safeUser = userId.ifBlank { "local_user" }
        synchronized(lock) {
            val bucket = getOrResetBucketLocked(safeUser, now)
            pruneWindowLocked(bucket, now)

            if (bucket.callsToday >= dailyCallLimit || bucket.tokensToday >= dailyTokenLimit) {
                _usageFlow.value = buildSnapshotLocked(safeUser, now)
                throw DailyQuotaExceededException()
            }

            if (bucket.recentTimestamps.size >= rpmLimit) {
                val oldest = bucket.recentTimestamps.first()
                val remainingMs = (oldest + windowMillis - now).coerceAtLeast(1_000L)
                val retryAfterSec = ((remainingMs + 999L) / 1000L).toInt().coerceAtLeast(1)
                _usageFlow.value = buildSnapshotLocked(safeUser, now, retryAfterSec)
                throw RateLimitExceededException(
                    retryAfterSeconds = retryAfterSec,
                    message = "Too many AI requests right now. Please try again in $retryAfterSec seconds."
                )
            }

            bucket.recentTimestamps.addLast(now)
            bucket.callsToday += 1
            bucket.tokensToday += estimatedTokens.coerceAtLeast(1)
            _usageFlow.value = buildSnapshotLocked(safeUser, now)
        }
    }

    fun recordCacheHit(userId: String) {
        val now = clockMillis()
        val safeUser = userId.ifBlank { "local_user" }
        synchronized(lock) {
            val bucket = getOrResetBucketLocked(safeUser, now)
            pruneWindowLocked(bucket, now)
            bucket.cacheHitsToday += 1
            _usageFlow.value = buildSnapshotLocked(safeUser, now)
        }
    }

    fun adjustTokenUsage(userId: String, deltaTokens: Int) {
        if (deltaTokens == 0) return
        val now = clockMillis()
        val safeUser = userId.ifBlank { "local_user" }
        synchronized(lock) {
            val bucket = getOrResetBucketLocked(safeUser, now)
            bucket.tokensToday = (bucket.tokensToday + deltaTokens).coerceAtLeast(0)
            _usageFlow.value = buildSnapshotLocked(safeUser, now)
        }
    }

    fun snapshotFor(userId: String): AiUsageSnapshot {
        val now = clockMillis()
        val safeUser = userId.ifBlank { "local_user" }
        synchronized(lock) {
            val snap = buildSnapshotLocked(safeUser, now)
            _usageFlow.value = snap
            return snap
        }
    }

    fun clearUser(userId: String) {
        synchronized(lock) {
            buckets.remove(userId.ifBlank { "local_user" })
            _usageFlow.value = AiUsageSnapshot(
                dailyCallLimit = dailyCallLimit,
                dailyTokenLimit = dailyTokenLimit,
                rpmLimit = rpmLimit,
                circuitOpen = circuitOpenFlag
            )
        }
    }

    private fun getOrResetBucketLocked(userId: String, now: Long): UserBucket {
        val currentDay = utcDayKey(now)
        val existing = buckets[userId]
        return if (existing == null || existing.dayKey != currentDay) {
            UserBucket(dayKey = currentDay).also { buckets[userId] = it }
        } else {
            existing
        }
    }

    private fun pruneWindowLocked(bucket: UserBucket, now: Long) {
        val cutoff = now - windowMillis
        while (bucket.recentTimestamps.isNotEmpty() && bucket.recentTimestamps.first() <= cutoff) {
            bucket.recentTimestamps.removeFirst()
        }
    }

    private fun buildSnapshotLocked(
        userId: String,
        now: Long = clockMillis(),
        cooldownSecOverride: Int = 0
    ): AiUsageSnapshot {
        val bucket = getOrResetBucketLocked(userId, now)
        pruneWindowLocked(bucket, now)
        val cooldown = if (cooldownSecOverride > 0) {
            cooldownSecOverride
        } else if (bucket.recentTimestamps.size >= rpmLimit) {
            val oldest = bucket.recentTimestamps.first()
            (((oldest + windowMillis - now).coerceAtLeast(1_000L) + 999L) / 1000L).toInt()
        } else {
            0
        }
        return AiUsageSnapshot(
            userIdMasked = Redactor.maskUserId(userId),
            callsToday = bucket.callsToday,
            dailyCallLimit = dailyCallLimit,
            tokensToday = bucket.tokensToday,
            dailyTokenLimit = dailyTokenLimit,
            cacheHitsToday = bucket.cacheHitsToday,
            rpmUsed = bucket.recentTimestamps.size,
            rpmLimit = rpmLimit,
            cooldownSecondsRemaining = cooldown,
            circuitOpen = circuitOpenFlag
        )
    }

    private fun utcDayKey(timeMillis: Long): Int {
        val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
        cal.timeInMillis = timeMillis
        return cal.get(Calendar.YEAR) * 1000 + cal.get(Calendar.DAY_OF_YEAR)
    }
}

suspend fun <T> withExponentialBackoff(
    maxAttempts: Int = 2,
    baseDelayMs: Long = 350L,
    maxDelayMs: Long = 2_500L,
    shouldRetry: (Throwable) -> Boolean,
    delayFn: suspend (Long) -> Unit = { delay(it) },
    block: suspend (attempt: Int) -> T
): T {
    var lastError: Throwable? = null
    val totalAttempts = maxAttempts.coerceAtLeast(1)
    for (attempt in 1..totalAttempts) {
        try {
            return block(attempt)
        } catch (ce: CancellationException) {
            if (ce !is TimeoutCancellationException) {
                throw ce
            }
            lastError = ce
            if (attempt >= totalAttempts || !shouldRetry(ce)) throw ce
        } catch (t: Throwable) {
            lastError = t
            if (attempt >= totalAttempts || !shouldRetry(t)) throw t
        }
        val exp = baseDelayMs * (1L shl (attempt - 1).coerceAtMost(6))
        val jitter = Random.nextLong(0L, (baseDelayMs / 2).coerceAtLeast(1L) + 1L)
        val waitMs = min(maxDelayMs, exp + jitter)
        delayFn(waitMs)
    }
    throw lastError ?: IllegalStateException("Retry loop terminated unexpectedly")
}
