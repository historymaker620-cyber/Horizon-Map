# Horizon Map Operational Runbook

## 1. Reliability Targets & Durability
- **AI Gateway Targets**:
  - Primary model: `gemini-4-hydrogen` (`ThinkingLevel.LOW`, `25s` split timeout).
  - Automatic transient failover: `gemini-3.5-flash-lite` (`ThinkingLevel.MINIMAL`, `35s` timeout) on timeout, HTTP 429 quota, or 503/504 overload.
  - Per-user burst rate limit (`12 RPM`) and daily fair-use allowance (`80 calls / 120k tokens`), with `0` cost on versioned cache hits (`AiResponseCache`).
  - Circuit breaker trips `OPEN` after consecutive provider timeouts/overload failures and probes `HALF_OPEN` after cooldown, switching seamlessly to deterministic local engines (`calculateGap`, `CareerReadinessCalculator`, `SkillVerificationCatalog`, `getLocalCounselorResponse`, `heuristicBriefing`).
- **Storage Durability (RPO / RTO)**:
  - **Cloud Firestore + Local Room Dual Persistence**: Offline edits and skill gap analyses survive network outages locally in Room (`horizon_map_db`) and sync cleanly when online.
  - **Account Deletion**: `deleteAccountAndData` removes all Firestore user subcollections, local Room records for that `userId`, local profile photo files, cached AI responses, and Firebase Auth user credentials.

## 2. Background Scheduling
- **Market Pulse & Layoff Alerts (`DailyNotificationScheduler`)**:
  - Scheduled via Android `WorkManager` every 6 hours (`ExistingPeriodicWorkPolicy.KEEP`) with `NetworkType.CONNECTED` constraints and exponential backoff.

## 3. Incident Playbooks
1. **AI Circuit Open / High Latency / 429 Spikes**:
   - Observe `AiGateway` trace logs (`event="ai_trace"`) and Profile **System & AI Gateway Status** card.
   - App stays functional via cached responses and deterministic local skill calculators until the half-open probe restores `CLOSED` state.
2. **App Check 403 Attestation Errors**:
   - Debug builds: inspect `adb logcat -s FirebaseAppCheck` or `AppCheckInit` for the debug token secret; verify `firebase-ai-logic-android` provisioning.
   - Release builds: confirm valid `recaptcha_site_key` and SHA-256 Play signing certificate registration.
3. **Firestore Sync / Permission Denied**:
   - Inspect `FirestoreError` structured log for `operationType` and path; compare client write payload keys against `firestore.rules` `hasOnly(...)` allowlists.
