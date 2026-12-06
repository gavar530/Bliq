# Bliq — Offline Big Text & LED Display for Android

**Bliq** is a fast, 100% offline, open-source Android app that turns any phone or tablet into a giant text display, big number board, or animated LED signboard.

<p align="center">
  <img src="playstore_assets/bliq_icon_512.png" alt="Bliq App Logo" width="128" />
</p>

## Key Features
- **Giant Text & Big Numbers**: Auto-fit measures the real text, so it fits any phone, tablet or foldable without cut-off words. Or set an exact size (`28sp`–`340sp`). Supports English, Hindi/Devanagari, Unicode and emojis. Ignores the system font-size setting, so it looks the same everywhere.
- **Colors & Backgrounds**: 16 text colors, 16 background colors, 14 gradients, full HSV + Hex color picker, and optional Flash mode (with a safety warning).
- **15 Animations**: Static, Scroll Left/Right/Up/Down, Bounce, Pulse, Blink, Wave, Typewriter, Rainbow, Shake, Zoom In, Fade and Disco background, with `0.25x`–`4.0x` speed.
- **Pro Effects**: Neon glow, LED dot-matrix overlay, neon border, mirror/flip (windshield mode), uppercase, 8 font styles.
- **Persistent History**: Everything you type or show is saved automatically in a local Room database (newest 1000 entries + unlimited pinned favorites). Search, pin, undo delete.
- **Backup & Restore**: Export / import history as a JSON file with the system file picker. No permission needed.
- **Full-screen controls**: pause, speed, brightness, mirror, rotate.
- **Upgrade-Safe Data**: Room schema migrations (`exportSchema = true`, no destructive fallback) + Jetpack DataStore + Android Auto Backup. User data survives app updates.
- **100% Offline & Zero Permissions**: No `INTERNET` permission, no ads, no analytics, no tracking.

## Tech Stack
- **Language**: Kotlin 2.2
- **UI**: Jetpack Compose + Material 3 (edge-to-edge, predictive back)
- **Persistence**: Room + Jetpack DataStore
- **Target**: Android 7.0+ (`minSdk 24`, `targetSdk 36` — required by Google Play from 31 Aug 2026)
- **Build**: AGP 8.12.2, Gradle 8.14.3, JDK 17

## Building Locally
1. Install **Android Studio** (latest stable). Make sure **Android SDK Platform 36** is installed (SDK Manager).
2. Open the `Bliq` folder and wait for Gradle Sync.
3. Click **Run** to install the debug build on your device or emulator.
4. For signed Play Store builds (`.aab` / `.apk`), follow [`PLAY_STORE_GUIDE.md`](PLAY_STORE_GUIDE.md).

Tests: `gradle testDebugUnitTest` (or run them from Android Studio).

## Privacy & License
- Privacy Policy: [`PRIVACY_POLICY.md`](PRIVACY_POLICY.md)
- License: [`LICENSE`](LICENSE) (MIT)
- Changes: [`CHANGELOG.md`](CHANGELOG.md)
