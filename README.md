# Horizon Map

**Technical Career Intelligence, Skill-Gap Analysis & Learning Roadmaps for Android**

Horizon Map is a native Android application designed to help software engineers, technical professionals, and students make informed career decisions in a rapidly evolving technology landscape.

Built with Kotlin and Jetpack Compose, Horizon Map combines career intelligence, skill-gap analysis, personalized learning roadmaps, AI-assisted career guidance, and technology market insights into a unified platform.

The application supports career exploration across **37+ specialized IT and engineering roles**, helping users identify relevant opportunities, understand their skill gaps, and build a structured path toward their target career.

<div align="center">

  <img src="app/src/main/res/drawable/app_logo.jpg" alt="Horizon Map logo" width="112" />

  <p>
    <img src="https://img.shields.io/badge/Platform-Android-3DDC84?style=flat-square&logo=android&logoColor=white" alt="Android" />
    <img src="https://img.shields.io/badge/Language-Kotlin%202.2-7F52FF?style=flat-square&logo=kotlin&logoColor=white" alt="Kotlin" />
    <img src="https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white" alt="Jetpack Compose" />
    <img src="https://img.shields.io/badge/Design-Material%203-757575?style=flat-square" alt="Material Design 3" />
    <img src="https://img.shields.io/badge/Min%20SDK-24-informational?style=flat-square" alt="Minimum SDK 24" />
  </p>

</div>

---

## Table of Contents

- [Overview](#overview)
- [Core Capabilities](#core-capabilities)
  - [Atlas Command Center](#1-atlas-command-center)
  - [Career Intelligence Engine](#2-career-intelligence-engine)
  - [Learning Roadmaps and Skill Verification](#3-learning-roadmaps-and-skill-verification)
  - [Ask Horizon AI and Mock Interviews](#4-ask-horizon-ai-and-mock-interviews)
  - [Market Oasis and Market Monitoring](#5-market-oasis-and-market-monitoring)
  - [Profile, Authentication, and Data Privacy](#6-profile-authentication-and-data-privacy)
- [Architecture](#architecture)
- [Technology Stack](#technology-stack)
- [Project Structure](#project-structure)
- [Security and Privacy](#security-and-privacy)
- [Getting Started](#getting-started)
- [Testing](#testing)
- [Documentation](#documentation)

---

## Overview

Career development is not simply about learning new technologies. It requires understanding where your existing skills fit, identifying the competencies required for your target role, and making consistent progress toward demonstrable technical proficiency.

Horizon Map addresses this challenge through an integrated career development workflow:

**Discover → Analyze → Learn → Build → Verify → Progress**

The platform brings together career discovery, competency analysis, personalized learning, practical project development, interview preparation, and market awareness.

Rather than treating these as isolated tools, Horizon Map connects them through a unified career profile and progress-tracking experience.

---

## Core Capabilities

### 1. Atlas Command Center

A centralized career dashboard that provides an overview of the user's current readiness, progress, and recommended next steps.

- **Career Readiness Score:** A 0–100 score derived from six dimensions: foundational skills, target-role proficiency, verified competencies, portfolio projects, completed coursework, and market alignment.
- **Recommended Next Action:** Identifies a high-impact learning or portfolio task, including estimated effort and potential readiness improvement.
- **Career Application Readiness:** Evaluates alignment between a user's profile and a specific job opportunity.
- **Goal Impact Simulator:** Explores how completing selected skills or projects could influence career readiness.
- **Market Pulse:** Provides access to relevant technology industry developments.
- **Saved Career Pipeline:** Keeps track of saved career opportunities and related progress.

### 2. Career Intelligence Engine

Tools for evaluating career options, understanding technical requirements, and identifying skill gaps.

#### Skill-Gap Analysis

- Compares existing skills against the requirements of 37+ technical and engineering roles.
- Identifies missing competencies and prioritizes them by relevance.
- Organizes skills according to prerequisite relationships.
- Recommends curated learning resources for identified gaps.

#### Career Discovery and Comparison

- Ranks potential career destinations based on existing skills and experience.
- Compares two career paths using skill overlap, estimated transition effort, and market outlook.
- Helps users evaluate alternative career directions before committing to a learning plan.

#### Resume Intelligence

- Accepts PDF resumes or manually supplied resume bullet points.
- Evaluates alignment with target-role requirements.
- Identifies opportunities to improve clarity, technical relevance, and measurable impact.
- Generates revised resume bullet points with stronger emphasis on quantified achievements.

#### Job Description Analysis

- Analyzes job postings to identify required and preferred competencies.
- Compares job requirements against the user's current profile.
- Generates a targeted preparation plan based on identified skill gaps.

### 3. Learning Roadmaps and Skill Verification

A structured progression system that connects learning activities with practical evidence of competency.

**Learn → Build → Prove**

- **Learn:** Complete recommended courses and technical learning activities.
- **Build:** Develop portfolio projects that demonstrate applied knowledge.
- **Prove:** Validate competencies through technical quizzes and assessments.

The platform tracks learning progress, completed coursework, and portfolio deliverables while supporting competency verification before skills are marked as verified.

### 4. Ask Horizon AI and Mock Interviews

An AI-assisted career guidance and interview preparation experience.

#### Career Advisor

- Provides context-aware career guidance using the user's target role, existing skills, and recorded projects.
- Supports streaming responses for interactive conversations.
- Helps users understand technical concepts, evaluate career decisions, and plan their next steps.

#### Mock Technical Interviews

- Supports multi-turn interview sessions.
- Covers technical, system design, and behavioral interview tracks.
- Evaluates responses using structured scoring rubrics.
- Provides a scorecard to help users identify areas for improvement.

#### Resilient AI Gateway

The AI integration layer incorporates:

- Prompt-injection sanitization.
- Per-user request rate limiting.
- LRU-based response caching.
- Automatic model failover.
- Deterministic offline fallbacks.

These mechanisms are designed to improve reliability, control request usage, and provide predictable behavior when AI services are unavailable.

### 5. Market Oasis and Market Monitoring

A dedicated space for exploring technology market opportunities and industry developments.

- **High-Vacancy Technical Specializations:** Explore specialized engineering fields, their core technology stacks, compensation ranges, and curated learning resources.
- **Market Signals:** Monitor relevant technology industry news and developments.
- **Layoff Alerts:** Receive notifications about relevant workforce and industry changes.
- **Background Monitoring:** Uses AndroidX WorkManager to schedule periodic market updates and notifications at approximately six-hour intervals.

### 6. Profile, Authentication, and Data Privacy

A user-centric profile and synchronization system designed to support authenticated access and control over personal data.

- **Google Sign-In:** Authentication through Jetpack Credential Manager and Firebase Authentication.
- **Cloud Synchronization:** Stores user-specific career profiles and progress in Cloud Firestore.
- **Offline Access:** Uses Room to cache local application data.
- **Profile Management:** Supports display photo updates through Android's system Photo Picker without requesting broad media-storage permissions.
- **Privacy and Billing Disclosures:** Provides access to relevant privacy and subscription information within the application.
- **Account Deletion:** Supports permanent account deletion and removal of associated cloud and local records.

---

## Architecture

Horizon Map follows a **Clean Architecture-inspired MVVM architecture**, separating presentation, business logic, and data access responsibilities.

The application uses ViewModels and Kotlin StateFlow to manage UI state, while repository abstractions coordinate access to local and remote data sources.

### Architectural Principles

- **Separation of concerns:** UI components, domain logic, and data operations have distinct responsibilities.
- **Unidirectional state flow:** ViewModels expose observable state to Compose screens.
- **Repository abstraction:** Data access is isolated from presentation and business logic.
- **Offline-first support:** Room provides local persistence and caching alongside cloud-backed data.
- **Centralized AI integration:** AI requests are routed through a dedicated gateway rather than being distributed across individual screens.
- **Background execution:** WorkManager handles scheduled tasks independently of the application's foreground lifecycle.

### High-Level Architecture

```text
┌──────────────────────────────────────────────┐
│            Presentation Layer                │
│                                              │
│       Jetpack Compose + Material 3           │
│                   ↓                          │
│          ViewModels + StateFlow              │
└──────────────────────┬───────────────────────┘
                       ↓
┌──────────────────────────────────────────────┐
│               Domain Layer                   │
│                                              │
│      Career Analysis & Domain Calculators     │
│      Skill-Gap Analysis & Readiness Logic     │
└──────────────────────┬───────────────────────┘
                       ↓
┌──────────────────────────────────────────────┐
│                 Data Layer                   │
│                                              │
│           Repository Implementations         │
│                  ↙       ↘                   │
│          Room Database   Cloud Firestore     │
└──────────────────────────────────────────────┘

┌──────────────────────────────────────────────┐
│              Supporting Services             │
│                                              │
│   Firebase Authentication / App Check        │
│   AI Gateway / Firebase AI Logic             │
│   WorkManager / Notifications                │
│   Google Play Billing                        │
└──────────────────────────────────────────────┘
```

---

## Technology Stack

| Layer | Technologies |
|---|---|
| Language | Kotlin |
| UI | Jetpack Compose, Material Design 3 |
| Typography | Satoshi, bundled locally |
| Architecture | MVVM, Clean Repository Pattern, StateFlow |
| Authentication | Firebase Authentication, Jetpack Credential Manager |
| Cloud Data | Cloud Firestore |
| Application Security | Firebase App Check, Firestore Security Rules |
| AI Integration | Firebase AI Logic, Gemini, structured JSON outputs, streaming |
| Local Persistence | Room, SQLite, KSP |
| Background Processing | AndroidX WorkManager |
| Networking | OkHttp, HTTPS-enforced connections |
| Monetization | Google Play Billing Library |
| Testing | JUnit-based JVM unit tests |

---

## Project Structure

```text
Horizon-Map/
├── app/
│   └── src/
│       ├── main/
│       │   ├── java/com/example/
│       │   │   ├── auth/          # Authentication and Credential Manager
│       │   │   ├── billing/       # Play Billing and verification contracts
│       │   │   ├── core/          # AI gateway, caching, rate limiting,
│       │   │   │                 # failover and security guards
│       │   │   ├── data/          # Domain calculators, repositories,
│       │   │   │                 # Room DAOs and Firestore integration
│       │   │   ├── firebase/      # Firebase App Check initialization
│       │   │   ├── ui/            # Compose screens, components,
│       │   │   │                 # theme, ViewModels and notifications
│       │   │   └── MainActivity.kt
│       │   └── res/               # Resources, fonts, strings,
│       │                           # adaptive icons and security config
│       └── test/                  # JVM unit tests
├── docs/                          # Security and operational documentation
├── firestore.rules                # Firestore access-control rules
└── gradle/
    └── libs.versions.toml         # Centralized dependency versions
```

---

## Security and Privacy

Security and privacy are treated as core application concerns.

H
