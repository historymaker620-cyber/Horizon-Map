package com.example.core

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class CircuitState(val label: String) {
    CLOSED("Healthy"),
    OPEN("Cooling Down"),
    HALF_OPEN("Probing")
}

class CircuitOpenException(
    val retryAfterSeconds: Int,
    override val message: String = "AI provider is temporarily resting after repeated errors. Offline baseline is active; retry in $retryAfterSeconds seconds."
) : RuntimeException(message)

class AiCircuitBreaker(
    val failureThreshold: Int = 4,
    val openCooldownMs: Long = 45_000L,
    private val clockMillis: () -> Long = { System.currentTimeMillis() }
) {
    private val lock = Any()
    private var consecutiveFailures = 0
    private var openUntilMillis = 0L
    private var currentState: CircuitState = CircuitState.CLOSED
    private var halfOpenProbeInFlight = false

    fun state(): CircuitState {
        val now = clockMillis()
        synchronized(lock) {
            if (currentState == CircuitState.OPEN && now >= openUntilMillis) {
                currentState = CircuitState.HALF_OPEN
                halfOpenProbeInFlight = false
            }
            return currentState
        }
    }

    fun ensureAllowed() {
        val now = clockMillis()
        synchronized(lock) {
            when (currentState) {
                CircuitState.CLOSED -> Unit
                CircuitState.OPEN -> {
                    if (now >= openUntilMillis) {
                        currentState = CircuitState.HALF_OPEN
                        halfOpenProbeInFlight = true
                    } else {
                        val sec = (((openUntilMillis - now) + 999L) / 1000L).toInt().coerceAtLeast(1)
                        throw CircuitOpenException(sec)
                    }
                }
                CircuitState.HALF_OPEN -> {
                    if (halfOpenProbeInFlight) {
                        throw CircuitOpenException(retryAfterSeconds = 5)
                    }
                    halfOpenProbeInFlight = true
                }
            }
        }
    }

    fun recordSuccess() {
        synchronized(lock) {
            consecutiveFailures = 0
            openUntilMillis = 0L
            currentState = CircuitState.CLOSED
            halfOpenProbeInFlight = false
        }
    }

    fun recordFailure() {
        val now = clockMillis()
        synchronized(lock) {
            halfOpenProbeInFlight = false
            if (currentState == CircuitState.HALF_OPEN) {
                currentState = CircuitState.OPEN
                openUntilMillis = now + openCooldownMs
                return
            }
            consecutiveFailures += 1
            if (consecutiveFailures >= failureThreshold) {
                currentState = CircuitState.OPEN
                openUntilMillis = now + openCooldownMs
            }
        }
    }

    fun reset() {
        synchronized(lock) {
            consecutiveFailures = 0
            openUntilMillis = 0L
            currentState = CircuitState.CLOSED
            halfOpenProbeInFlight = false
        }
    }
}

data class SystemReadinessSnapshot(
    val isOnline: Boolean = true,
    val authSignedIn: Boolean = false,
    val cloudSyncActive: Boolean = false,
    val localDbReady: Boolean = true,
    val aiCircuitState: CircuitState = CircuitState.CLOSED,
    val degradedReason: String? = null,
    val lastUpdatedMillis: Long = System.currentTimeMillis()
) {
    val isFullyReady: Boolean
        get() = isOnline && authSignedIn && localDbReady && aiCircuitState == CircuitState.CLOSED
}

object ReadinessMonitor {
    private val _status = MutableStateFlow(SystemReadinessSnapshot())
    val status: StateFlow<SystemReadinessSnapshot> = _status.asStateFlow()

    fun update(
        isOnline: Boolean? = null,
        authSignedIn: Boolean? = null,
        cloudSyncActive: Boolean? = null,
        localDbReady: Boolean? = null,
        aiCircuitState: CircuitState? = null,
        degradedReason: String? = _status.value.degradedReason
    ) {
        val prev = _status.value
        _status.value = prev.copy(
            isOnline = isOnline ?: prev.isOnline,
            authSignedIn = authSignedIn ?: prev.authSignedIn,
            cloudSyncActive = cloudSyncActive ?: prev.cloudSyncActive,
            localDbReady = localDbReady ?: prev.localDbReady,
            aiCircuitState = aiCircuitState ?: prev.aiCircuitState,
            degradedReason = degradedReason,
            lastUpdatedMillis = System.currentTimeMillis()
        )
    }
}
