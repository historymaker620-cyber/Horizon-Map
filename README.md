<div align="center">
  <img src="app/src/main/res/drawable/app_logo.jpg" alt="Horizon Map Logo" width="112" />
  <h1>Horizon Map</h1>
  <p><strong>Technical Career Intelligence, Skill-Gap Analysis &amp; Learning Roadmap Platform for Android</strong></p>

  <p>
    <img src="https://img.shields.io/badge/Platform-Android-3DDC84?style=flat-square&logo=android&logoColor=white" alt="Android" />
    <img src="https://img.shields.io/badge/Kotlin-2.2-7F52FF?style=flat-square&logo=kotlin&logoColor=white" alt="Kotlin" />
    <img src="https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white" alt="Jetpack Compose" />
    <img src="https://img.shields.io/badge/Min%20SDK-24-informational?style=flat-square" alt="Min SDK 24" />
  </p>
</div>

---

## Overview

**Horizon Map** is a native Android application built with Kotlin and Jetpack Compose that helps software engineers, technical professionals, and students navigate transitions across **37+ specialized IT and engineering career paths**. It combines real-time skill-gap diagnostics, AI-assisted resume and job-description intelligence, structured learning roadmaps, interactive mock technical interviews, and automated market pulse monitoring.

---

## Key Features

### Atlas Command Center
- **6-Area Career Readiness Score (0–100):** Evaluates foundational skills, target-role depth, verified competencies, portfolio projects, completed coursework, and market alignment.
- **Recommended Next Action:** Identifies the single highest-impact learning or portfolio build step with estimated effort and readiness lift.
- **Career Tools:** Quick access to *Am I Ready?* application checks, *Goal Impact Simulator*, *Market Pulse*, and your saved pipeline.

### Career Analysis Engine
- **Skill Gap Analyst:** Compares your verified skills against 37+ technical roles with prerequisite ordering, priority tiers, and curated learning resources.
- **Career Discovery:** Ranks best-fit technical destinations based on your current stack and experience level.
- **Compare Careers:** Side-by-side comparison of skill overlap, transition effort, and market outlook across two target roles.
- **Resume Intelligence:** Upload a PDF resume or paste bullet points for ATS alignment checks and quantified impact rewrites.
- **Job Description Matcher:** Analyzes job postings to separate required vs. preferred competencies and generate a tailored prep plan.

### Dynamic Roadmap & Verification
- **Phased Progression (*Learn → Build → Prove*):** Tracks courses, technical quizzes, and portfolio deliverables.
- **Skill Verification Quizzes:** Validates owned technical competencies before marking them verified on your profile.

### Ask Horizon AI & Mock Interviews
- **Career Advisor Chat:** Context-aware streaming guidance tailored to your target role, skills, and logged projects.
- **Mock Technical Interviews:** Multi-turn interview drills across technical, system design, and behavioral tracks, complete with a rubric scorecard.
- **Resilient AI Gateway:** Built-in prompt-injection sanitization, per-user rate limiting, LRU response caching, automatic model failover, and deterministic offline fallbacks.

### Market Oasis & Automated Alerts
- **High-Vacancy Tech Frontiers:** Explore scarce-supply engineering specializations with compensation ranges, core tech stacks, and curated courses.
- **Market Signals & Layoff Alerts:** Live industry news and automatic background notifications powered by `WorkManager` (every ~6 hours).

### Explorer Profile & Privacy
- **Google Sign-In & Cloud Sync:** Authenticated via Jetpack Credential Manager + Firebase Auth with strict per-user Firestore isolation and Room offline caching.
- **Full Data Control:** Update display photo via Android's zero-permission Photo Picker, review privacy & billing disclosures in-app, or permanently delete account and cloud/local records anytime.

---

## Tech Stack

| Layer | Technology |
| :--- | :--- |
| **Language** | Kotlin |
| **UI Framework** | Jetpack Compose + Material Design 3 |
| **Typography** | Satoshi (bundled locally) |
| **Architecture** | MVVM (`ViewModel` + `StateFlow`) & Clean Repository Pattern |
| **Cloud & Auth** | Firebase Authentication, Cloud Firestore, Firebase App Check, Jetpack Credential Manager |
| **AI & Intelligence** | Firebase AI Logic (Gemini) with structured JSON outputs & streaming |
| **Local Storage** | Room Database (SQLite + KSP) |
| **Background Jobs** | AndroidX WorkManager |
| **Networking** | OkHttp (HTTPS-enforced) |
| **Monetization** | Google Play Billing Library (`billing-ktx`) |

---

## Project Structure

```text
├── app/
│   ├── src/main/
│   │   ├── java/com/example/
│   │   │   ├── auth/            # Credential Manager & Firebase Auth helpers
│   │   │   ├── billing/         # Google Play Billing manager & verifier contract
│   │   │   ├── core/            # AI gateway, rate limiter, cache, circuit breaker, security guards
│   │   │   ├── data/            # Domain calculators, Firestore repositories, Room DAOs
│   │   │   ├── firebase/        # Firebase App Check initializer
│   │   │   ├── ui/              # Compose screens, components, theme, ViewModel, notifications
│   │   │   └── MainActivity.kt
│   │   └── res/                 # Adaptive icons, Satoshi fonts, strings, network security config
│   └── src/test/                # Pure-JVM unit test suites
├── docs/                        # Security & operational runbook documentation
├── firestore.rules              # Zero-trust per-user Firestore security rules
└── gradle/libs.versions.toml    # Version catalog
