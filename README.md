# BlockNova — Block Puzzle · Brain Challenge

A polished, offline-first block puzzle game for Android, built with Flutter.

## Gameplay
- 8×8 board; choose one of three pieces and tap a starting cell to place it.
- Complete horizontal rows or vertical columns to clear them.
- Score, best score, multi-line clears, and game-over detection.
- New game, daily challenge progress, coins, settings, and local progress saving.

## Run locally
1. Install Flutter stable and Android Studio (Android SDK).
2. Run flutter pub get.
3. Run flutter run on an Android device or emulator.

## Build
- Debug APK: flutter build apk --debug
- Release APK: flutter build apk --release
- Google Play bundle: flutter build appbundle --release

GitHub Actions builds a debug APK on pushes. Signed release builds require Android signing secrets.

## Android signing secrets
- ANDROID_KEYSTORE_BASE64: base64-encoded upload keystore
- ANDROID_KEY_ALIAS
- ANDROID_KEY_PASSWORD
- ANDROID_STORE_PASSWORD

No API key is required for core gameplay. AdMob is not wired to fake IDs; configure real AdMob app/ad-unit IDs before enabling ads and publishing monetized builds.
