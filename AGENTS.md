# AGENTS.md -- AI Agent Instructions for Singer Companion

Mandatory instructions for AI coding agents working on this codebase.

## Project Overview

Singer Companion is a **free, fully offline** Android app for singers who want real-time pitch feedback. A core user base includes **blind and visually impaired musicians** who rely on TalkBack. Every code change must preserve accessibility.

**Origin:** This project was extracted from [Ukulele Companion](file:///Users/bmuthuka/baijum/ukulele-companion). The two projects share heritage in audio processing, accessibility patterns, and overall architecture.

**Hard constraints -- never violate these:**
- No network dependencies -- the app must remain fully offline
- No analytics, tracking, or telemetry
- No ads or monetization code
- No third-party SDKs without prior discussion
- Never commit `keystore.properties`, API keys, or secrets

## Tech Stack

| Component | Details |
|-----------|---------|
| Language | Kotlin 2.3.10 (JVM target 11) |
| UI | Jetpack Compose (BOM 2026.02.00), Material 3 |
| Architecture | Single Activity, Single Screen, MVVM, StateFlow |
| Min / Target / Compile SDK | 26 / 35 / 36 |
| Persistence | SharedPreferences |
| Audio ML | ONNX Runtime (neural pitch supervision) |
| Build | Gradle 9.3.1, AGP 8.9.1, Kotlin DSL, version catalog |

## Package Structure

All source code lives under `app/src/main/java/com/baijum/singercompanion/`:

| Package | Contents |
|---------|----------|
| `audio/` | `AudioCaptureEngine` (44.1kHz PCM capture) |
| `domain/` | Pure Kotlin business logic -- pitch detection, chord detection, FFT, chromagram, arpeggio detection. **No Android imports allowed.** |
| `data/` | Data models (Notes, ChordFormulas, AppSettings) |
| `ui/` | Compose screens/components, theme |
| `viewmodel/` | ViewModels exposing `StateFlow` |
| `MainActivity.kt` | Single-activity entry point |

## Audio Processing

- **Pitch detection**: YIN algorithm (pure Kotlin, FFT-based cross-correlation). Frequency range 65--1100 Hz.
- **Neural pitch**: Optional ONNX Runtime supervisor (SwiftF0) for enhanced accuracy.
- **Chord detection**: FFT -> Chromagram -> interval matching against chord formulas.
- **Arpeggio detection**: 3-second sliding window of sequential pitch classes.
- **Audio capture**: `AudioRecord` at 44.1 kHz, PCM 16-bit mono, 4096-sample frames with 75% overlap.

## Architecture Rules

- ViewModels expose state via `StateFlow` -- do not use `LiveData`
- Domain logic must not import Android framework classes
- All async work uses Kotlin coroutines

## Accessibility Requirements

Same accessibility rules as the Ukulele Companion project apply:
- Icons need contentDescription
- Screen titles need heading semantics
- Canvas needs text alternatives via clearAndSetSemantics
- Dynamic content needs liveRegion
- Interactive elements must be focusable and described
- Never remove existing accessibility attributes

## Code Style

- Kotlin with official code style
- Compose-only UI -- no XML layouts
- Material 3 components and theming
- Prefer immutable data

## Build and CI

```bash
./gradlew assembleDebug   # Build debug APK
./gradlew lintDebug       # Run Android Lint
```

**Commit format:**
```
Type: short description

Optional body explaining what and why
```
Types: `Add`, `Fix`, `Update`, `Refactor`, `Test`, `Docs`, `Chore`
