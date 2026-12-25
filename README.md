# BlockNova — Block Puzzle · Brain Challenge

Native Android puzzle game written in **Kotlin** with **Jetpack Compose**. Open the project directly in Android Studio.

## Gameplay
- 8×8 board; choose one of three pieces and tap a starting cell to place it.
- Complete horizontal rows or vertical columns to clear them.
- Score, best score, multi-line clears, coins, and game-over detection.
- New game, daily line-clear challenge, sound/vibration/theme settings.
- Local persistence with Android SharedPreferences; no API key or internet connection required.

## Open in Android Studio
1. Open Android Studio.
2. Choose Open and select this repository folder.
3. Allow Gradle sync to finish.
4. Run the app configuration on an Android device or emulator.

## Build
- Debug APK: gradle assembleDebug
- Unit tests: gradle testDebugUnitTest
- APK output: app/build/outputs/apk/debug/app-debug.apk

GitHub Actions builds and uploads a debug APK on pushes to main.
A signed Play Store release AAB and AdMob setup are follow-up tasks. A signed release requires a valid upload keystore.
