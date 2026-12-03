# Horizon Map Security & Privacy Architecture

## 1. Identity, Authentication & Access Control
- **Sign-In**: Google Sign-In via Jetpack `CredentialManager` (`GetSignInWithGoogleOption`) federated into Firebase Authentication. Anonymous and password-based sign-in are disabled.
- **Zero-Trust Database Rules (`firestore.rules`)**:
  - Default-deny root rule (`match /{document=**} { allow read, write: if false; }`).
  - Owner-only access (`request.auth.uid == userId`) across `/users/{userId}` and all subcollections (`expeditions`, `projects`, `saved_roles`, `job_analyses`, `applications`, `progress_history`).
  - Immutable `userId` and `createdAt`, bounded list/string lengths, strict key allowlists (`hasOnly`).

## 2. Client Secrets & App Integrity
- **No Client LLM Keys**: All Gemini requests run through Firebase AI Logic (`Firebase.ai`) attested by Firebase App Check (`DebugAppCheckProviderFactory` in debug builds with persisted `.commit()` tokens; `RecaptchaAppCheckProviderFactory` in release builds).
- **Network & Backup Hardening (`AndroidManifest.xml`)**:
  - `android:allowBackup="false"`
  - `android:usesCleartextTraffic="false"` with explicit `network_security_config.xml`.

## 3. Input, Prompt & Storage Safety
- **Prompt Injection Defense (`PromptInjectionGuard`)**: All user-authored inputs (resumes, job descriptions, bullets, goals, chat turns) and external RSS/HN headlines are bounded, control-char stripped, tag-escaped, and isolated inside `<untrusted source="...">...</untrusted>` blocks. Suspicious instruction-override phrases are flagged in telemetry.
- **URL Safety (`SafeUrlValidator`)**: External resource links must pass strict `https://` scheme, non-blank host, and credential-free URI validation before opening via `Intent.ACTION_VIEW`.
- **Internal Storage Confinement (`ProfilePhotoStorage`)**: Only `content://` / `android.resource://` URIs from Android's zero-permission Photo Picker are decoded and compressed into internal filesDir with canonical path prefix verification.
- **Redacted Observability (`StructuredLogger` / `Redactor`)**: Emails, Bearer tokens, JWTs, API key prefixes, raw resumes, raw prompts, and full UIDs are automatically scrubbed before emission.
