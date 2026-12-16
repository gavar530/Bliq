# Manual test checklist (run before every release)

Unit tests: `gradle testDebugUnitTest`

## Install and update
- [ ] Fresh install: first-run tour appears once, never again after Start/Skip
- [ ] Install previous version, add history + pin one item, update to the new APK: history, pins and settings are all still there
- [ ] Rotate the phone in the editor and in full screen: nothing is lost

## Editor
- [ ] Type English, Hindi, emoji, 500 characters: no crash, text fits
- [ ] `{time}` and `{date}` update on screen; UPPERCASE on does not break them
- [ ] Quick-text and token chips change the text
- [ ] Every tab opens; Motion tab cards all animate; Effects demos show WITHOUT / WITH
- [ ] Guide tab: TRY IT works for each entry
- [ ] Flash background shows the warning first
- [ ] Smart tab: "dukaan open board", "airport pickup", "दुकान खुला है" give designs

## Full screen
- [ ] Tap shows controls, double-tap pauses, swipe changes brightness
- [ ] Touch-Lock: taps ignored, Back shows a hint, long-press unlocks
- [ ] Exit restores brightness, rotation and system bars

## Data
- [ ] History: search, pin, delete + undo, clear unpinned
- [ ] Backup plain and with passphrase; Restore both; wrong passphrase shows a clear message
- [ ] Restoring the same file twice adds nothing new

## Devices
- [ ] Small phone (5"), large phone, tablet/foldable, font size at maximum, dark and light system theme
