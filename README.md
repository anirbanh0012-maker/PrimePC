# Prime PC 0.2.0

Android launcher prototype for the Prime PC Windows-compatibility project.

## Included
- Dark gaming-inspired dashboard.
- Low, Balanced and High performance profiles saved in app preferences.
- Device information: Android version, manufacturer, model, supported ABIs, total/available RAM and CPU core count.
- About Prime PC information dialog.
- EXE/MSI selection with extension validation and a removable session library.

## Important limitations
This is still a launcher/catalogue prototype. It does not execute Windows programs.
Wine, Box64/FEX, graphics translation, audio, input mapping and a Windows runtime are not included.
The profiles are saved UI preferences only; they do not yet change CPU/GPU behavior.

## Build from an Android phone using GitHub Actions
1. Download and extract this ZIP.
2. In your GitHub repository, upload/replace the project files at the repository root.
3. Keep `.github/workflows/build-apk.yml` at that exact path.
4. Commit the changes to `main`.
5. Open Actions and run `Build Prime PC APK`.
6. Download the `Prime-PC-0.2.0-debug` artifact from the successful run.
7. Extract it and install `app-debug.apk`.

## Build configuration
JDK 17, Gradle 8.7, Android Gradle Plugin 8.6.1, Kotlin 2.0.21,
compileSdk 35, minSdk 26, targetSdk 35.
