# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Build & Run

```bash
# Sync and build (from Android Studio or after generating the Gradle wrapper)
./gradlew assembleDebug

# Install on connected device/emulator
./gradlew installDebug

# Run unit tests
./gradlew test
```

> **Note:** `gradle-wrapper.jar` is not committed. Before first use, either open the project in Android Studio (it will generate it automatically) or run `gradle wrapper --gradle-version 8.7` with a globally installed Gradle.

Analytics events are logged to Logcat under the `Analytics` tag — no external SDK needed to verify the flow.

## Project Overview

This is a runnable Android/Kotlin app demonstrating how analytics should be structured in a streaming app. It uses **Jetpack Compose**, **Hilt**, and **Kotlin Coroutines**.

## Architecture

The project follows clean architecture with four packages:

- **`core/`** — shared value types with no dependencies: `VideoId`, `ContentSource`, `PlaybackQuality`, `Screen`
- **`domain/`** — contracts and business logic: `Analytics` interface, `AnalyticsEvent` sealed class, domain models, UseCases, repository interfaces
- **`data/`** — implementations: `AnalyticsTrackerImpl`, provider impls, `StubRepositories` (demo stand-ins for real persistence)
- **`ui/`** — presentation: `PlayerViewModel`, `PlayerScreen` (Compose), `MainActivity`
- **`di/`** — Hilt modules: `AnalyticsModule`, `RepositoryModule`

### Core Design Decisions

**Analytics is a cross-cutting concern, not a UseCase.** The `Analytics` interface lives in `domain` but is not a UseCase. Calling it a "UseCase" would be ritual programming — analytics is more like logging than a business scenario.

**Two-tier event tracking:**
- *UI events* (screen views, button clicks) → ViewModel builds `AnalyticsEvent` and calls `analytics.track()` directly
- *Business outcomes* (video playback actually started) → UseCase calls `analytics.track()` after its business logic succeeds

**`AnalyticsTrackerImpl` internals:**
- Uses a `Channel<EnrichedAnalyticsEvent>` (capacity 256) for non-blocking fire-and-forget `track()` calls
- A single coroutine drains the channel and fans out to all `AnalyticsProvider` instances that `accept()` the event
- `identify()` and `flush()` use `supervisorScope` so one provider failure doesn't cancel others
- Event enrichment (userId, sessionId, timestamp, device info) is a private implementation detail — no separate enricher class

**Providers:** `AnalyticsProvider` is the extension point for third-party SDKs (Mixpanel, Firebase, etc.). Each provider implements `accepts(event)` to opt in to specific event types.

## Key Types

| Type | Layer | Purpose |
|------|-------|---------|
| `Analytics` | domain | Public contract for tracking |
| `AnalyticsEvent` | domain | Sealed class of all trackable events |
| `EnrichedAnalyticsEvent` | domain | Event + context (userId, session, device) |
| `AnalyticsProvider` | domain | Extension point per third-party SDK |
| `AnalyticsTrackerImpl` | data | Queue, enrichment, fan-out |
| `PlayVideoUseCase` | domain | Example of analytics as side-effect of business logic |
| `PlayerViewModel` | ui | Example of direct analytics calls for UI events |

## Dependency Injection

The project uses **Hilt**. `PlayerViewModel` is `@HiltViewModel` with `@Inject constructor`. `AnalyticsTrackerImpl` is expected to be provided as an `Analytics` binding via a Hilt module.
