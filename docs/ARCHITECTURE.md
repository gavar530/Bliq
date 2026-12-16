# Architecture

```
MainActivity
  |- BliqViewModel  (state: config, history, onboarding, messages)
  |    |- BliqRepository
  |         |- Room: HistoryDao / HistoryEntity   (text encrypted by BliqCryptoManager)
  |         |- DataStore: BliqPreferences          (last settings, onboarding flag)
  |         |- HistoryBackup (JSON, optional passphrase AES-256-GCM)
  |- EditorScreen  (tabs: Style, Motion, Effects, Smart, Guide)
  |- FullScreenDisplay (gestures, touch-lock, brightness)

ui/components/DisplayStage     the one renderer used for the preview, full screen and every live demo
ui/components/LiveDemos        LiveDemoStage, animation grid, WITHOUT/WITH demo, FeatureToggleTile
ui/components/FeatureGuide     data + UI of the Guide tab
ui/components/Onboarding       first-run tour
ai/OfflineBliqAssistant        rule-based suggestions (no model, no network)
security/BliqCryptoManager     Keystore AES-GCM for local data, PBKDF2 + AES-GCM for backups
model/                         DisplayConfig, enums, presets, LiveTokens, QuickTexts
```

## Rules that keep data safe across updates
1. Room: bump `version`, add a `Migration`, commit the schema JSON. Never use destructive fallback.
2. Settings: every new key needs a default (`prefs[KEY] ?: default`).
3. Enums are stored by name and read with `fromNameSafe`, so unknown values fall back safely.
4. Anything encrypted with the Keystore must tolerate a missing key (rows are skipped, never blanked).

## One renderer
`DisplayStage` draws everything: shared frame clock, measured auto-fit, Canvas-drawn scrolling text.
A demo is just `DisplayStage` in a small box, so what users see in a demo is what they get.
