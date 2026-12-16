# Bliq — Offline Big Text & LED Display for Android

**Bliq** is a fast, 100% offline, open-source Android app that turns any phone or tablet into a giant text display, big number board, or animated LED signboard.

<p align="center">
  <img src="playstore_assets/bliq_icon_512.png" alt="Bliq App Logo" width="128" />
</p>

## Key Features
Every option in the app shows a **live, animated preview** of what it does, so you can see a feature working before you use it.

- **Giant Text & Big Numbers**: Auto-fit measures the real text, so it fits any phone, tablet or foldable with no cut-off words. English, Hindi/Devanagari, Unicode and emoji. Ignores the system font-size setting, so it looks the same everywhere.
- **Live Clock & Date**: type `{time}`, `{time12}`, `{date}` or `{day}` inside any text; it updates on screen every second.
- **Colors & Backgrounds**: 16 text colors, 16 backgrounds, 14 gradients, full HSV + Hex picker, optional Flash mode (with a safety warning).
- **15 Animations**: Static, Scroll Left/Right/Up/Down, Bounce, Pulse, Blink, Wave, Typewriter, Rainbow, Shake, Zoom, Fade, Disco. Speed `0.25x`-`4x`, changeable live in full screen.
- **Pro Effects**: neon glow, LED dot-matrix, neon border, mirror (car windshield HUD), UPPERCASE, 8 fonts. Each one has a WITHOUT / WITH live demo.
- **Real-Use Presets**: shop sign, taxi pickup, car HUD, scoreboard, emergency, party, credits and more.
- **Smart Designer (offline, rule-based)**: describe a board in English, Hinglish or Hindi and get a ready design with a preview. Plus live readability and battery badges.
- **Guide tab + first-run tour**: every feature explained with a live demo, who it is for, how to use it, and a TRY IT button.
- **Full-screen gestures**: tap = controls, double-tap = pause, swipe = brightness, optional Touch-Lock (long-press to unlock).
- **Private History**: saved automatically, encrypted on the device (AES-256-GCM, Android Keystore). Search, pin favorites, undo delete, newest 1000 kept (pinned are unlimited).
- **Backup & Restore**: export / import history as a file, optionally locked with your own passphrase. No permission needed.
- **Update-Safe Data**: Room schema migrations (`exportSchema = true`, no destructive fallback) + Jetpack DataStore. Your data survives app updates.
- **100% Offline & Zero Permissions**: no `INTERNET` permission, no ads, no analytics, no tracking.

More detail: [`docs/FEATURES.md`](docs/FEATURES.md), [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md), [`docs/TESTING_CHECKLIST.md`](docs/TESTING_CHECKLIST.md).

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
- Contributing: [`CONTRIBUTING.md`](CONTRIBUTING.md) | Security: [`SECURITY.md`](SECURITY.md)
