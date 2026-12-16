# Contributing to Bliq

Thanks for helping! Bliq is offline-first and privacy-first, so please keep it that way.

## Ground rules
- No `INTERNET` permission, no ads, no analytics or tracking libraries.
- Every new setting needs a safe default; every database change needs a migration (see `docs/ARCHITECTURE.md`).
- Every new option should show a live preview (use `LiveDemoStage`) and a one-line "what is this for".

## Setup
1. Android Studio (latest stable), Android SDK Platform 36, JDK 17.
2. Open the project, let Gradle sync, run `gradle testDebugUnitTest`.

## Pull requests
- One change per PR, with a short description and screenshots for UI changes.
- Run `python3 scripts/check_release_ready.py` and the checklist in `docs/TESTING_CHECKLIST.md`.
