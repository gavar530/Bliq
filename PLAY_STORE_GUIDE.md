# Bliq — GitHub & Google Play Store Publishing Guide

## 0. Before you start (do this once)
1. **Package name**: in `app/build.gradle.kts` change only `applicationId` (NOT `namespace`) from `com.bliq.display` to your own unique ID, e.g. `io.github.yourusername.bliq`. Do this **before** the first Play upload. It can never be changed afterwards.
2. Open the project in Android Studio and run it once. Gradle will create `app/schemas/com.bliq.display.data.db.BliqDatabase/1.json`. **Commit this file to Git** (it is the proof for future database migrations).
3. Optional: run `gradle wrapper` once in the project folder to create `gradlew` for people who do not use Android Studio.

## 1. Safe Public GitHub Setup (App Key Security)
- **NEVER** commit `.jks`, `.keystore`, or `keystore.properties`. They are already in `.gitignore`.
- Before pushing run `git status` and make sure no key file is listed.
- Put `PRIVACY_POLICY.md` in your public repo and use its **raw** GitHub URL in Play Console → **App content → Privacy policy**.
- For automatic signed releases add the 4 repository secrets listed at the top of `.github/workflows/release.yml`, then push a tag such as `v1.1.0`.

## 2. Generate Your Upload Key (one time)
```bash
keytool -genkey -v -keystore bliq-upload-key.jks -keyalg RSA -keysize 2048 -validity 10000 -alias bliq-upload
```
Keep the `.jks` file and passwords backed up in at least two safe offline places. Then copy `keystore.properties.example` to `keystore.properties` and fill in your values (this file stays on your computer):

```properties
storeFile=/your/safe/local/path/bliq-upload-key.jks
storePassword=YOUR_STORE_PASSWORD
keyAlias=bliq-upload
keyPassword=YOUR_KEY_PASSWORD
```

## 3. Build the Play Store bundle (.aab) and a signed APK
- **Play Store**: `gradle bundleRelease` → `app/build/outputs/bundle/release/app-release.aab`
- **GitHub Releases / direct install**: `gradle assembleRelease` → `app/build/outputs/apk/release/app-release.apk`

(In Android Studio you can also use **Build → Generate Signed App Bundle / APK**.)

## 4. Play Console checklist (to avoid rejections)
1. **Target API**: Google Play requires new apps and updates to target **Android 16 (API 36)** from **31 Aug 2026**. Bliq already uses `targetSdk = 36`. Re-check Google's "Target API level requirements" page each summer; the number goes up by one every year.
2. **Play App Signing**: opt in when you upload the first `.aab`.
3. **Store listing text**: ready to paste from `playstore_assets/store_listing.md` (English + Hindi).
4. **Icon**: upload `playstore_assets/bliq_icon_512.png`. You also need a 1024×500 feature graphic and at least 2 phone screenshots (take them from the app).
5. **Data safety form**: "No data collected, no data shared" (the app has no `INTERNET` permission).
6. **Privacy policy**, **Content rating**, **Target audience**, **Ads = No**: see the end of `store_listing.md`.
7. **New personal developer accounts**: Google may require a closed test with a minimum number of testers for 14 days before you can publish to production. Check *Dashboard → "Finish setting up your app / Production access"* in Play Console for the current rule.
8. **Flashing content**: Flash background mode is OFF by default and shows a warning dialog before it is enabled.
9. **No permissions**: the manifest requests none. Backup/restore uses the system file picker.

## 5. Releasing a new version WITHOUT losing user data
For `1.2.0`, `2.0.0`, etc.:
1. Increase `versionCode` (`2` → `3` → ...) and update `versionName` in `app/build.gradle.kts`. `versionCode` must always go up.
2. Sign with the **same upload key** and keep the **same `applicationId`**.
3. If you change `HistoryEntity` (add/remove a column, new table):
   - increase `version` in `BliqDatabase.kt`,
   - add `Migration(1, 2)` to `ALL_MIGRATIONS` that keeps old rows,
   - commit the new schema JSON in `app/schemas/`.
   Never use `fallbackToDestructiveMigration()`.
4. Adding a new setting? Give it a default in `BliqPreferences` (`prefs[Keys.X] ?: default`). Old saved settings keep working.
5. New enum values (animations, fonts...) are safe: values are stored by name and unknown names fall back to a default.
