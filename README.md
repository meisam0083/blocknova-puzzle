# BlockNova — Block Puzzle · Brain Challenge

Native Android puzzle game written in **Kotlin** with **Jetpack Compose**. Open the repository folder directly in Android Studio.

## Gameplay
- 8×8 board; choose one of three pieces and tap a starting cell to place it.
- Complete horizontal rows or vertical columns to clear them.
- Score, best score, multi-line clears, coins, and game-over detection.
- New game, line-clear challenge, sound/vibration/theme settings.
- Best score, coins, and settings are saved locally with Android SharedPreferences.
- Offline gameplay; no API key or internet connection is required.

## Open in Android Studio
1. Open Android Studio and choose **Open**.
2. Select the repository folder containing settings.gradle.kts.
3. Allow Gradle sync to finish.
4. Connect an Android phone or start an emulator, then press Run.

## Build
- Windows: gradlew.bat assembleDebug
- macOS/Linux: bash gradlew assembleDebug
- Unit tests: bash gradlew testDebugUnitTest
- APK output: app/build/outputs/apk/debug/app-debug.apk

The Gradle launcher downloads Gradle 8.9 automatically on first use. GitHub Actions builds and uploads a debug APK on pushes to main.
A signed Play Store release AAB and AdMob setup are separate follow-up tasks. A signed release requires a valid upload keystore.
