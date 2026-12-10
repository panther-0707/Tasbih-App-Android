# Shipping Tasbih Counter on Google Play

Last checked against Google's published requirements: December 2026.

## 0. What "free" means here

- **Your app can be free for users** (no price, no ads, no in-app purchases).
- **Publishing it is not free for you:** a Play Console developer account has a **one-time US$25 registration fee**,
  plus identity verification (government ID, 18+). Personal accounts must also verify access to an Android device
  with the Play Console mobile app.
- Pick **Free** when you create the app. A free app cannot later be switched to paid.

## 1. See and test the APK in Android Studio

### Open and sync
1. `File > Open`, choose the project folder, wait for the Gradle sync.
2. If Studio says an SDK is missing (Platform 36 / Build-Tools 35), click the link in the message to install it.

### Build a debug APK and look at it
1. `Build > Generate App Bundles or APKs > Generate APKs` (older menu name: `Build > Build Bundle(s) / APK(s) > Build APK(s)`).
2. When the "APK(s) generated" balloon appears, click **locate**. The file is
   `app/build/outputs/apk/debug/app-debug.apk`.
3. To inspect it: `Build > Analyze APK...` and pick that file. You can see the download size, every file,
   and under `AndroidManifest.xml` the `versionName`, `versionCode` and `targetSdkVersion` (should be 36).

### Run it on a virtual phone
1. `Tools > Device Manager > Create Device`, pick a Pixel, download a system image (API 36 is ideal), Finish.
2. Choose that device in the toolbar and press the green **Run** button. The app installs and opens.
3. The **Running Devices** window has a camera button: use it to take your Play Store screenshots.

### Run it on your own phone
1. Phone: `Settings > About phone`, tap **Build number** 7 times, then enable `Developer options > USB debugging`.
2. Plug it in, accept the prompt on the phone, select it in the device list, press **Run**.

### IMPORTANT: test the release build too
The release build turns on code shrinking (R8), which can break things that work in debug.
1. `Build > Generate Signed App Bundle / APK > APK > Next`, create or choose a key (step 2 below), choose the
   **release** variant, Create.
2. Install that release APK on a phone/emulator (drag the file onto the emulator, or `adb install -r app-release.apk`)
   and tap through every screen: counting, goal dialog, settings, themes, add/edit/delete a custom dhikr.

## 2. Create your upload key (once) and the .aab for Play

Play wants an **Android App Bundle (.aab)**, not an APK.

1. `Build > Generate Signed App Bundle / APK > Android App Bundle > Next`.
2. **Create new...** under Key store path. Choose a safe location **outside** the project (or keep the .jks
   in the project root, it is git-ignored). Set passwords, alias `upload`, validity 25+ years, fill in your name.
3. Choose the **release** variant and Create. The `.aab` appears under `app/release/`.
4. **Back up the .jks file and passwords somewhere safe** (password manager + offline copy). Never commit them.
   Play App Signing (on by default for new apps) keeps the real app-signing key; your key is only the *upload* key,
   and Google can reset it if lost, but it is a hassle.

Command-line alternative: copy `keystore.properties.example` to `keystore.properties`, fill it in, then run
`./gradlew bundleRelease` (output: `app/build/outputs/bundle/release/app-release.aab`).

## 3. Before your first upload

- **Package name** (`applicationId` in `app/build.gradle.kts`, currently `com.tasbih.counter`) must be unique on all of
  Google Play and **can never be changed after upload**. It is quite generic, so another app may already use it.
  If Play Console rejects it, or you want something distinctly yours (for example
  `io.github.panther0707.tasbih`), change only the `applicationId` line (leave `namespace` alone).
- Every upload needs a **higher `versionCode`** than the last one (`app/build.gradle.kts`).
- Host the privacy policy: on GitHub open `Settings > Pages`, source = *Deploy from a branch*, branch `main`,
  folder `/docs`. The URL becomes `https://panther-0707.github.io/Tasbih-App-Android/privacy-policy.html`.

## 4. Play Console

1. Create the developer account at https://play.google.com/console and finish identity verification.
2. `Create app`: name, language, **App**, **Free**, accept the declarations.
3. **Set up your app** (the dashboard checklist). Answers are in `store-listing/listing-text.md`:
   privacy policy URL, ads (No), app access, Data safety (no data collected or shared), content rating
   questionnaire, target audience, category, contact email.
4. **Main store listing:** short + full description, the 512x512 icon, the 1024x500 feature graphic
   (both in `store-listing/`), and **at least 2 phone screenshots**.
5. **Testing (required for new personal accounts):** accounts created after 13 Nov 2023 must run a **closed test
   with at least 12 testers who stay opted in for 14 continuous days**, and then apply for production access.
   Organization accounts are exempt. Plan on about two extra weeks. Start now: `Testing > Closed testing > Create
   track`, upload the .aab, add testers' Gmail addresses (or a Google Group), and share the opt-in link.
6. After the 14 days: `Dashboard > Apply for production`, answer the questionnaire, then `Production > Create
   release`, upload the same or a newer .aab, and `Send for review`. Review can take several days.
7. Check the Play Console home page for any **app registration / developer verification** prompt
   (Google's Android developer verification; most Play apps register automatically).

## 5. What was already fixed in the code for these rules

| Requirement | Status |
|---|---|
| Target API level 36 (required for new apps and updates since 31 Aug 2026) | Done: `targetSdk = 36`, `compileSdk = 36`, toolchain upgraded to match |
| Android App Bundle | Build supported (`bundleRelease`) |
| Edge-to-edge (mandatory when targeting 35+) | Done: content respects system bars; bar icon colours follow the in-app theme |
| Large-screen / resizable | Done: main screen scrolls instead of clipping when the window is short |
| Predictive back | Opted in (`enableOnBackInvokedCallback`) |
| Permissions | Only `VIBRATE` (normal permission, no declaration) |
| Privacy policy + Data safety | Policy provided in `docs/`; answers in `store-listing/listing-text.md` |
| Code shrinking / smaller download | R8 + resource shrinking on; 45 MB of unused launcher PNGs removed |
| Adaptive + themed icon | Done (icon moved inside the safe zone, monochrome layer added) |
