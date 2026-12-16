# Changelog

## 3.0.0
**Data-safety fixes**
- Encrypted history could become unreadable after a restore or phone transfer, because the Keystore key does not move to another device. History and settings are now excluded from Android cloud backup / device transfer (use Backup and Restore instead), and rows that cannot be decrypted are skipped instead of showing blank entries.
- Fullscreen "Touch Lock" button no longer silently changes your saved setting; it locks only for the current session.
- Pressing Back while Touch-Locked no longer closes the app (it shows a hint instead).
- Assistant now matches whole words ("birthday card" no longer triggers the car HUD) and understands Hindi keywords.
- Fixed Gradle plugin entry `kotlin-android` in `libs.versions.toml`.

**New**
- Live demo everywhere: animation cards, preset cards and every effect now play a real animation (effects show WITHOUT / WITH side by side).
- Guide tab: every feature with live demo, who it is for, how to use it, and TRY IT.
- First-run tour (also available from the (i) button).
- Live clock tokens `{time}`, `{time12}`, `{date}`, `{day}`.
- Quick-text chips (English + Hindi).
- Scrollable tab bar (Style, Motion, Effects, Smart, Guide).
- Docs: FEATURES, ARCHITECTURE, TESTING_CHECKLIST, CONTRIBUTING, SECURITY, issue and PR templates, Dependabot, EditorConfig, release-readiness script.

**Changed**
- "AI" wording replaced by "Smart Designer (offline, rule-based)" so store listing claims stay accurate.
- Version 3.0.0 (versionCode 4).

**From 2.0 (kept)**: Smart assistant, readability and battery badges, OLED saver, Touch-Lock, encrypted backups, Keystore encryption, themed visuals.

## 1.1.0
**Fixes**
- Fixed 3 build-breaking string errors in `DisplayStage.kt` (the project did not compile before).
- "Show Full Screen" button is no longer hidden behind the system navigation bar.
- Text typed in the last second before leaving the app is now always saved (saved on `onStop`).
- Opening a history item no longer switches "Keep screen awake" back to its default.
- Quick presets no longer reset your screen options.
- Long scrolling text can no longer crash layout (it is drawn on a Canvas with a safe width limit).
- Scrolling speed is now based on screen width, so long text no longer races past unreadably.
- Brightness slider no longer jumps back when rotating in full screen.

**Improvements**
- Auto-fit now measures real text: no cut-off words, correct for Hindi, emoji, any font and any screen.
- Display ignores the system font-size setting, so it looks identical on every phone.
- Animations pause/resume exactly where they stopped; the animation clock stops when nothing moves (saves battery).
- Typewriter text no longer shifts while typing.

**New**
- 6 new animations: Scroll Up, Scroll Down, Shake, Zoom In, Fade, Disco BG.
- 2 new fonts, 6 new gradients, 8 new text/background colors, 4 new presets.
- Backup (Export) and Restore (Import) of history as a JSON file (no permission needed, offline).
- History keeps the newest 1000 unpinned entries; pinned favorites are unlimited.
- Speed slider inside the full-screen control panel + "tap for controls" hint.
- Flashing-lights warning before enabling Flash mode.
- "Reset Style to Default" button.
- Database and settings are protected against corruption (no crash, app starts with defaults).

**Play Store / build**
- `targetSdk` and `compileSdk` raised to **36** (required by Google Play from 31 Aug 2026).
- Updated toolchain: AGP 8.12.2, Gradle 8.14.3, Kotlin 2.2.10, Compose BOM 2025.08.00, Room 2.7.2.
- Predictive back enabled, dark window background (no white flash on start).
- Database uses a single-file journal so Android Auto Backup always copies a complete database.
- GitHub Actions: CI builds + tests, and a tag-triggered signed release workflow (uses repo secrets).

## 1.0.0
- First version.
