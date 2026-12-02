# AGENTS.md: Masroufati

## Overview
Offline-first daily expense tracker (Arabic RTL primary + English LTR) built with Kotlin, Jetpack Compose, Material 3, Hilt, Room, DataStore, Splash Screen API, and Navigation3 in a single `:app` module.

## Commands
- Debug APK: `./gradlew assembleDebug --console=plain -q`
- Unit tests: `./gradlew testDebugUnitTest --console=plain -q`
- Lint: `./gradlew lintDebug --console=plain -q`
- Detekt: `./gradlew detekt --console=plain -q`

## Structure
- `docs/`: Source of truth (`PRD.md`, `DESIGN.md`, `TASKS.md`, `FINDINGS.md`, `PROGRESS.md`, `preview.html`).
- `config/detekt/detekt.yml`: Detekt + Compose static analysis rules.
- `app/src/main/java/com/masroufati/`: `core/`, `data/`, `feature/`, `navigation/`.
- `.github/workflows/android-ci.yml`: Phone-first CI build, unit tests, Android Lint, Detekt, and Debug APK upload.

## Non-Negotiable Rules
- Read `docs/DESIGN.md` and `docs/PROGRESS.md` before touching UI or architecture.
- Zero hardcoded colors, dimensions, or user-facing strings; keep RTL (`start`/`end`), `AutoMirrored` icons, and `enableEdgeToEdge()`.
- Store amounts as `Long` minor units; format with tabular numerals (`tnum`).
- Versions live only in `gradle/libs.versions.toml`; mark unverified versions `# VERIFY` and track in `docs/FINDINGS.md`.
- Update `docs/TASKS.md` and `docs/PROGRESS.md` after every task.
