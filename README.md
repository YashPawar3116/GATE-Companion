# GATE Companion 3.0 – Yash & Saee

This is an **uncompiled Android source project**, not an APK. It bundles the offline web application, 3,000 generated practice variants, 233 plain-English explanations, and official PYQ answer-key scoring. Profiles remain local to each phone. Native Android text-to-speech requires an installed English voice; voice input uses the keyboard microphone. Official question PDFs open externally and need internet access. Local PDF preview may not work in the Android wrapper.

## Build using Android Studio
1. Extract the ZIP. Open this project folder in Android Studio (File > Open).
2. Use JDK 17, Android SDK platform 35, Android Gradle Plugin 8.7.3, Gradle 8.9. If necessary, install Gradle 8.9 or select that local distribution in Android Studio. There is no Gradle wrapper binary in this archive.
3. Sync, then Build > Build App Bundle(s) / APK(s) > Build APK(s), or run `gradle assembleDebug` with Gradle 8.9 installed.
4. The debug-signed APK is `app/build/outputs/apk/debug/app-debug.apk`. Share it with both learners and install using Android's install-from-unknown-apps prompt if required.

## Alternative: GitHub Actions (no local Android SDK)
Upload the extracted project contents to the root of a GitHub repository, including the hidden `.github` folder. The included workflow runs on pushes to main/master or manually via Actions > Build GATE Companion APK > Run workflow. Download the artifact `GATE-Companion-3.0-APK` after the build succeeds, unzip it and install `app-debug.apk`. GitHub Actions usage limits may apply. A build has not been run in the creation environment, so compilation and Android testing are outstanding. Debug signatures on separate ephemeral CI runners may differ; export progress before reinstalling or use a persistent signing key for future updates.

## Existing progress
Export a JSON backup from the existing HTML app's Progress screen and import it in the Android app. The browser and native app use distinct storage. The source project has no login, cloud sync or external AI service.
