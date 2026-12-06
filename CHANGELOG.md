# Changelog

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
