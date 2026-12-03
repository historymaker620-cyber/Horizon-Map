<div align="center">
  <img src="app/src/main/res/drawable/app_logo.jpg" alt="Horizon Map logo" width="112" />

  # Horizon Map

  **Technical career intelligence, skill-gap analysis and learning roadmaps for Android.**

  Know where you stand. See the gap. Close it with a plan.

  <p>
    <img src="https://img.shields.io/badge/Platform-Android-3DDC84?style=flat-square&logo=android&logoColor=white" alt="Android" />
    <img src="https://img.shields.io/badge/Kotlin-2.2-7F52FF?style=flat-square&logo=kotlin&logoColor=white" alt="Kotlin" />
    <img src="https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white" alt="Jetpack Compose" />
    <img src="https://img.shields.io/badge/Firebase-Auth%20%7C%20Firestore%20%7C%20App%20Check-FFCA28?style=flat-square&logo=firebase&logoColor=black" alt="Firebase" />
    <img src="https://img.shields.io/badge/Min%20SDK-24-informational?style=flat-square" alt="Min SDK 24" />
    <img src="https://img.shields.io/badge/Architecture-MVVM-blueviolet?style=flat-square" alt="MVVM" />
    <img src="https://img.shields.io/badge/PRs-welcome-brightgreen?style=flat-square" alt="PRs welcome" />
  </p>

  <p>
    <a href="#-quick-start"><b>Quick Start</b></a> ·
    <a href="#-features"><b>Features</b></a> ·
    <a href="#-architecture"><b>Architecture</b></a> ·
    <a href="#-security--privacy"><b>Security</b></a> ·
    <a href="#-roadmap"><b>Roadmap</b></a> ·
    <a href="#-contributing"><b>Contributing</b></a>
  </p>
</div>

---

## Table of Contents

- [Why Horizon Map](#-why-horizon-map)
- [Screenshots](#-screenshots)
- [Features](#-features)
- [How It Works](#-how-it-works)
- [Architecture](#-architecture)
- [Tech Stack](#-tech-stack)
- [Project Structure](#-project-structure)
- [Quick Start](#-quick-start)
- [Configuration](#-configuration)
- [Testing](#-testing)
- [Security & Privacy](#-security--privacy)
- [Roadmap](#-roadmap)
- [FAQ](#-faq)
- [Contributing](#-contributing)
- [License](#-license)

---

## 🧭 Why Horizon Map

Switching into a new technical role usually means guessing: which skills matter, in what order, and whether you are actually ready to apply. Horizon Map replaces the guesswork with a measurable plan.

| Problem | What Horizon Map does |
| :--- | :--- |
| "What am I missing for this role?" | Compares your **verified** skills against 37+ technical career paths and ranks the gaps by priority. |
| "Where do I start?" | Orders learning by prerequisites and recommends the single highest-impact next action. |
| "Is my resume good enough?" | Runs ATS alignment checks and rewrites bullets with quantified impact. |
| "Am I ready to apply?" | Scores readiness from 0 to 100 across six areas and matches you against real job descriptions. |
| "Can I handle the interview?" | Runs multi-turn mock interviews with a rubric scorecard. |

---

## 📱 Screenshots

> Replace the placeholders below with real captures (recommended width: 240px).

<div align="center">

| Atlas Command Center | Skill Gap Analyst | Roadmap | Ask Horizon AI | Mock Interview |
| :---: | :---: | :---: | :---: | :---: |
| <img src="docs/screenshots/atlas.png" width="160" alt="Atlas" /> | <img src="docs/screenshots/skill-gap.png" width="160" alt="Skill gap" /> | <img src="docs/screenshots/roadmap.png" width="160" alt="Roadmap" /> | <img src="docs/screenshots/chat.png" width="160" alt="Chat" /> | <img src="docs/screenshots/interview.png" width="160" alt="Interview" /> |

</div>

---

## ✨ Features

Expand any section for details.

<details open>
<summary><b>🎯 Atlas Command Center</b> — your career dashboard</summary>

<br />

- **6-area Career Readiness Score (0–100):** foundational skills, target-role depth, verified competencies, portfolio projects, completed coursework and market alignment.
- **Recommended Next Action:** the single highest-impact learning or portfolio step, with estimated effort and expected readiness lift.
- **Career Tools:** *Am I Ready?* application checks, *Goal Impact Simulator*, *Market Pulse* and your saved pipeline.

</details>

<details>
<summary><b>🔍 Career Analysis Engine</b></summary>

<br />

- **Skill Gap Analyst:** verified skills vs. 37+ roles, with prerequisite ordering, priority tiers and curated resources.
- **Career Discovery:** ranks best-fit destinations from your current stack and experience level.
- **Compare Careers:** side-by-side skill overlap, transition effort and market outlook for two target roles.
- **Resume Intelligence:** upload a PDF or paste bullets for ATS alignment checks and quantified rewrites.
- **Job Description Matcher:** splits required from preferred competencies and generates a tailored prep plan.

</details>

<details>
<summary><b>🗺️ Dynamic Roadmap & Verification</b></summary>

<br />

- **Learn → Build → Prove:** track courses, technical quizzes and portfolio deliverables in one phased plan.
- **Skill Verification Quizzes:** a skill is marked verified on your profile only after you pass its quiz.

</details>

<details>
<summary><b>🤖 Ask Horizon AI & Mock Interviews</b></summary>

<br />

- **Career Advisor Chat:** streaming, context-aware guidance based on your target role, skills and logged projects.
- **Mock Technical Interviews:** multi-turn drills across technical, system design and behavioral tracks, ending in a rubric scorecard.
- **Resilient AI Gateway:** prompt-injection sanitization, per-user rate limiting, LRU response caching, automatic model failover and deterministic offline fallbacks.

</details>

<details>
<summary><b>📈 Market Oasis & Automated Alerts</b></summary>

<br />

- **High-Vacancy Tech Frontiers:** scarce-supply specializations with compensation ranges, core stacks and curated courses.
- **Market Signals & Layoff Alerts:** live industry news plus background notifications via `WorkManager` (roughly every 6 hours).

</details>

<details>
<summary><b>👤 Explorer Profile & Privacy</b></summary>

<br />

- **Google Sign-In & Cloud Sync:** Jetpack Credential Manager + Firebase Auth, strict per-user Firestore isolation, Room offline cache.
- **Full data control:** change your photo with the zero-permission Android Photo Picker, review privacy and billing disclosures in-app, or permanently delete your account and all cloud and local records.

</details>

---

## 🔄 How It Works

```mermaid
flowchart LR
    A[Sign in with Google] --> B[Set target role and current skills]
    B --> C[Skill Gap Analyst]
    C --> D[Personalized roadmap<br/>Learn → Build → Prove]
    D --> E[Verification quizzes]
    E --> F[Readiness Score updates]
    F --> G{Ready?}
    G -- No --> C
    G -- Yes --> H[JD Matcher, Resume Intelligence<br/>and Mock Interviews]
    H --> I[Apply with confidence]
```

---

## 🏗️ Architecture

Horizon Map follows **MVVM** with a clean repository layer. UI state flows down as `StateFlow`; user events flow up as ViewModel calls.

```mermaid
flowchart TB
    subgraph UI["UI layer (Jetpack Compose)"]
        S[Screens and components]
        VM[ViewModel<br/>StateFlow]
    end

    subgraph Domain["Data / domain layer"]
        CALC[Domain calculators<br/>readiness, gaps, roadmap]
        REPO[Repositories]
    end

    subgraph Core["Core services"]
        GW[AI Gateway]
        SEC[Security guards<br/>prompt sanitizer]
        RL[Rate limiter]
        CACHE[LRU cache]
        CB[Circuit breaker<br/>and model failover]
    end

    subgraph Storage["Persistence"]
        ROOM[(Room<br/>offline cache)]
        FS[(Cloud Firestore<br/>per-user isolation)]
    end

    S --> VM --> REPO
    REPO --> CALC
    REPO --> ROOM
    REPO --> FS
    REPO --> GW
    GW --> SEC --> RL --> CACHE --> CB
    CB --> GEMINI[[Firebase AI Logic<br/>Gemini]]
```

### AI Gateway request path

```mermaid
sequenceDiagram
    participant U as User
    participant VM as ViewModel
    participant GW as AI Gateway
    participant G as Gemini

    U->>VM: Prompt
    VM->>GW: Request
    GW->>GW: Sanitize (prompt-injection guard)
    GW->>GW: Rate limit (per user)
    alt Cache hit
        GW-->>VM: Cached response
    else Cache miss
        GW->>G: Primary model
        alt Primary fails
            GW->>G: Fallback model
        end
        alt All models fail
            GW-->>VM: Deterministic offline fallback
        else Success
            G-->>GW: Streamed or structured JSON
            GW-->>VM: Response and cache write
        end
    end
    VM-->>U: Updated UI state
```

<details>
<summary><b>Design decisions</b></summary>

<br />

| Decision | Rationale |
| :--- | :--- |
| Single AI gateway | One choke point for sanitization, quotas, caching and failover instead of scattered calls. |
| Deterministic offline fallbacks | Core flows stay usable without network or model availability. |
| Pure-Kotlin domain calculators | Scoring logic is testable on the JVM with no Android dependencies. |
| Room as offline cache, Firestore as source of truth | Fast startup and offline reads without compromising sync. |
| Zero-trust Firestore rules | Every read and write is scoped to the authenticated user. |

</details>

---

## 🧰 Tech Stack

| Layer | Technology |
| :--- | :--- |
| **Language** | Kotlin 2.2 |
| **UI** | Jetpack Compose + Material Design 3 |
| **Typography** | Satoshi (bundled locally) |
| **Architecture** | MVVM (`ViewModel` + `StateFlow`), repository pattern |
| **Auth & cloud** | Firebase Authentication, Cloud Firestore, Firebase App Check, Jetpack Credential Manager |
| **AI** | Firebase AI Logic (Gemini), structured JSON output and streaming |
| **Local storage** | Room (SQLite, KSP) |
| **Background work** | AndroidX WorkManager |
| **Networking** | OkHttp (HTTPS enforced) |
| **Monetization** | Google Play Billing Library (`billing-ktx`) |

---

## 📂 Project Structure

```text
├── app/
│   ├── src/main/
│   │   ├── java/com/example/
│   │   │   ├── auth/        # Credential Manager and Firebase Auth helpers
│   │   │   ├── billing/     # Play Billing manager and verifier contract
│   │   │   ├── core/        # AI gateway, rate limiter, cache, circuit breaker, security guards
│   │   │   ├── data/        # Domain calculators, Firestore repositories, Room DAOs
│   │   │   ├── firebase/    # Firebase App Check initializer
│   │   │   ├── ui/          # Compose screens, components, theme, ViewModel, notifications
│   │   │   └── MainActivity.kt
│   │   └── res/             # Adaptive icons, Satoshi fonts, strings, network security config
│   └── src/test/            # Pure-JVM unit test suites
├── docs/                    # Security and operational runbooks
├── firestore.rules          # Zero-trust per-user Firestore security rules
└── gradle/libs.versions.toml  # Version catalog
```

---

## 🚀 Quick Start

### Prerequisites

| Requirement | Version |
| :--- | :--- |
| Android Studio | Latest stable (Koala or newer recommended) |
| JDK | 17 |
| Android SDK | Min 24, compile and target as set in `app/build.gradle.kts` |
| Firebase project | With Auth, Firestore, App Check and AI Logic enabled |

### 1. Clone

```bash
git clone https://github.com/<your-username>/horizon-map.git
cd horizon-map
```

### 2. Add Firebase config

1. Create a project in the [Firebase Console](https://console.firebase.google.com/).
2. Add an Android app with your application ID.
3. Enable **Google** as a sign-in provider under Authentication.
4. Download `google-services.json` and place it at `app/google-services.json`.
5. Add your debug SHA-1 and SHA-256 fingerprints:

```bash
./gradlew signingReport
```

### 3. Deploy Firestore rules

```bash
firebase deploy --only firestore:rules
```

### 4. Build and run

```bash
./gradlew assembleDebug
./gradlew installDebug
```

Or open the project in Android Studio and press **Run ▶**.

<details>
<summary><b>Troubleshooting</b></summary>

<br />

| Symptom | Likely cause and fix |
| :--- | :--- |
| Google Sign-In fails with a developer error | SHA-1 or SHA-256 missing in Firebase. Re-run `./gradlew signingReport` and add both. |
| `google-services.json` not found | File must be at `app/google-services.json`. |
| AI responses always use fallback text | Firebase AI Logic is not enabled or App Check is rejecting the debug build. Register the debug App Check token in the console. |
| Firestore permission denied | Rules not deployed, or the user is not authenticated. |

</details>

---

## ⚙️ Configuration

| Item | Location | Notes |
| :--- | :--- | :--- |
| Firebase config | `app/google-services.json` | Never commit production credentials to public forks. |
| Version catalog | `gradle/libs.versions.toml` | Single place to bump dependency versions. |
| Network policy | `res/xml/network_security_config.xml` | Cleartext traffic is disabled. |
| Firestore rules | `firestore.rules` | Deploy with the Firebase CLI. |
| Background alerts | `WorkManager` periodic job | About every 6 hours; Android may batch it. |

---

## 🧪 Testing

Domain logic lives in pure Kotlin, so the core suites run on the JVM without an emulator.

```bash
# Unit tests
./gradlew testDebugUnitTest

# Lint
./gradlew lintDebug

# Full verification
./gradlew check
```

| Suite | Covers |
| :--- | :--- |
| Domain calculators | Readiness score, skill-gap ordering, roadmap generation |
| AI gateway | Sanitization, rate limiting, cache eviction, failover, offline fallback |
| Security guards | Prompt-injection patterns and input limits |

---

## 🔐 Security & Privacy

Security is a design input here, not an afterthought.

| Control | Implementation |
| :--- | :--- |
| Authentication | Jetpack Credential Manager + Firebase Auth (Google Sign-In) |
| Authorization | Zero-trust `firestore.rules`: users can only access their own documents |
| Attestation | Firebase App Check |
| Transport | HTTPS-only via OkHttp and network security config |
| AI abuse protection | Prompt-injection sanitization, per-user rate limits, circuit breaker |
| Photo access | Android Photo Picker, no storage permissions requested |
| Data deletion | In-app account deletion removes cloud and local records |
| Billing | Play Billing with a verifier contract for server-side purchase validation |

Operational and incident runbooks are in [`docs/`](docs/).

**Found a vulnerability?** Please do not open a public issue. Email **security@your-domain.com** with details and reproduction steps; you will get an acknowledgement within 72 hours.

---

## 🛣️ Roadmap

- [x] Career Readiness Score and Atlas dashboard
- [x] Skill Gap Analyst, Career Discovery, Compare Careers
- [x] Resume Intelligence and JD Matcher
- [x] Mock interviews with rubric scorecards
- [x] Market Pulse alerts via WorkManager
- [x] Account deletion and data controls
- [ ] Tablet and foldable adaptive layouts
- [ ] Localization (more languages)
- [ ] Instrumented UI tests and screenshot tests
- [ ] CI pipeline (build, lint, unit tests on every PR)
- [ ] Export roadmap as PDF
- [ ] Wear OS progress glance

Have an idea? [Open a feature request](../../issues/new?labels=enhancement).

---

## ❓ FAQ

<details>
<summary><b>Does the app work offline?</b></summary>

<br />
Yes, for cached data and the deterministic fallbacks. Live AI responses, market news and cloud sync need a connection.
</details>

<details>
<summary><b>What happens to my data?</b></summary>

<br />
Data is isolated per user in Firestore and cached locally in Room. You can permanently delete your account and all associated records from inside the app.
</details>

<details>
<summary><b>Why a single AI gateway?</b></summary>

<br />
It gives one place to enforce sanitization, quotas, caching and failover, so every AI feature gets the same protections.
</details>

<details>
<summary><b>How is the readiness score calculated?</b></summary>

<br />
It combines six weighted areas: foundational skills, target-role depth, verified competencies, portfolio projects, completed coursework and market alignment. The calculators are pure Kotlin and unit tested.
</details>

---

## 🤝 Contributing

Contributions are welcome.

1. Fork the repository.
2. Create a branch: `git checkout -b feat/short-description`
3. Make your change and add tests where logic is involved.
4. Run `./gradlew check`.
5. Commit using [Conventional Commits](https://www.conventionalcommits.org/) (`feat:`, `fix:`, `docs:`, `refactor:`, `test:`).
6. Open a pull request describing what changed and why.

**Code guidelines**

- Keep business logic in the data layer as pure Kotlin so it stays JVM-testable.
- Route every AI call through the AI gateway.
- Never log user content or tokens.
- Follow the existing Compose and Material 3 patterns.

---

## 📄 License

Distributed under the **MIT License** (replace if different). See [`LICENSE`](LICENSE) for details.

---

<div align="center">
  <sub>Built with Kotlin and Jetpack Compose. If Horizon Map helps you, consider giving the repo a ⭐</sub>
</div>
