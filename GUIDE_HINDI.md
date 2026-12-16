# Bliq — Hinglish Quick Guide (step by step)

## 1. App chalana (phone me test)
1. Computer par **Android Studio** install karo (latest stable).
2. `Bliq` folder open karo. Pehli baar Gradle sync me kuch minute lagte hain (internet chahiye, sirf build ke time).
3. Android Studio me **SDK Manager → Android SDK Platform 36** install hona chahiye.
4. Phone me USB debugging on karo ya emulator chalao, phir **Run ▶** dabao.

## 2. Pehle ye 3 kaam kar lo (sirf ek baar)
1. `app/build.gradle.kts` me `applicationId` badlo (jaise `io.github.tumharanaam.bliq`). Play Store par upload ke baad ye kabhi nahi badal sakta.
2. App ek baar run karo. `app/schemas/` folder me ek `1.json` file ban jayegi. Use GitHub par **zaroor** daalo.
3. Apna signing key banao (`PLAY_STORE_GUIDE.md` ka Step 2). `.jks` file ko **kabhi GitHub par mat daalo**. Do jagah backup rakho. Key kho gayi to app update nahi kar paoge.

## 3. GitHub par public karna
```bash
git init
git add .
git status        # dekh lo koi .jks / keystore.properties list me na ho
git commit -m "Bliq 3.0.0"
git branch -M main
git remote add origin https://github.com/TUMHARA-NAAM/bliq.git
git push -u origin main
```
`.gitignore` pehle se key files ko rok deta hai.

## 4. Play Store ke liye file banana
- Android Studio → **Build → Generate Signed App Bundle / APK → Android App Bundle** → apni key chuno → **release**.
- Play Store ko `.aab` file chahiye. `.apk` sirf GitHub Releases ya direct install ke liye hai.

## 5. Play Console me upload
1. Naya app banao, `.aab` upload karo, **Play App Signing** on rakho.
2. `playstore_assets/store_listing.md` se naam, description (English + Hindi) copy-paste karo.
3. Icon: `playstore_assets/bliq_icon_512.png`. Screenshots app se khud lo (kam se kam 2).
4. **Privacy policy URL**: GitHub me `PRIVACY_POLICY.md` ka raw link.
5. **Data safety**: "No data collected". Ads: No.
6. Naye personal developer account par Google kuch din ka closed testing maang sakta hai. Play Console ke dashboard me current rule dekh lo.

## 6. Naya version aaye to data na jaye
- `versionCode` hamesha badhao (2 → 3 → 4), `versionName` bhi badlo.
- Wahi `applicationId` aur wahi signing key.
- Agar database me naya column jode to `BliqDatabase.kt` me `version` badhao aur `Migration` likho (`PLAY_STORE_GUIDE.md` Step 5). Is se purani history safe rahegi.

## 7. App ke andar kya naya hai (v3.0)
- **Guide tab**: har feature ka live demo, kiske kaam ka hai, kaise use kare, aur **TRY IT** button.
- **Motion tab**: har animation card khud chal kar dikhata hai, to pehle dekho phir chuno.
- **Effects tab**: har effect ke liye WITHOUT / WITH side-by-side live demo.
- **{time} / {date}**: text me likho, screen par live ghadi dikhegi.
- **Naye phone par history**: Android cloud backup me history nahi jati (security ke liye). History sheet me **Backup** dabao, file nayi phone par **Restore** karo.
- **Release se pehle**: `python3 scripts/check_release_ready.py` chalao. Ye batata hai kya baki hai (applicationId, schemas, secrets).
