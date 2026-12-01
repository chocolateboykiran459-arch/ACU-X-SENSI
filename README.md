# SENSI X — Android starter app

SENSI X is a native Kotlin Android app starter with:
- Sensitivity Lab: adjustable Free Fire-style sensitivity sliders and selectable starting profiles.
- FPS Booster: safe, actionable Android/game settings guidance and shortcuts to system settings.
- Device Monitor: device model, Android version, chipset identifiers, ABI, CPU core count, RAM availability, display refresh rate, OpenGL GPU renderer (when available), and Android thermal status.

## Build
1. Open this folder in Android Studio (Hedgehog or newer).
2. Allow Gradle sync. Android Gradle Plugin 8.7.3 requires a compatible JDK (17) and Android SDK 35.
3. Connect an Android phone with USB debugging enabled, or create an APK with **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
4. The debug APK is normally generated at `app/build/outputs/apk/debug/app-debug.apk`.

## Important technical limits
- An ordinary third-party Android app cannot safely overclock CPU/GPU or force higher game FPS.
- Exact per-game FPS and CPU/GPU utilization are not consistently available to regular apps across Android vendors. This starter shows device metrics that Android exposes and clearly labels limitations.
- Sensitivity values are starting presets only. They are not injected into games and must be tuned in the game's own settings.
- The GPU renderer is queried through an OpenGL ES context; availability varies by device/driver.

## Compatibility
- Minimum Android 8.0 (API 26), target SDK 35.
- Designed to adapt to multiple Android manufacturers and screen sizes.

## Build an APK from your phone using GitHub Actions (no PC)
1. Create/sign in to a GitHub account in your phone browser.
2. Create a new **public or private** repository named `sensi-x-android`.
3. Upload the contents of this project ZIP to the repository (make sure `.github/workflows/android-apk.yml` is included).
4. Open the repository's **Actions** tab. If prompted, enable workflows.
5. Run **Build SENSI X APK** using **Run workflow**, or push/upload the files to `main`.
6. When the workflow completes, open its run and download the `SENSI-X-debug-APK` artifact.
7. Extract the downloaded artifact ZIP; install `app-debug.apk` on your Android phone. You may need to allow installs from your browser/files app.

The workflow builds a debug APK for testing. A Play Store release requires a separately signed release build and signing key.
