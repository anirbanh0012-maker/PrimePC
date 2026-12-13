# Prime PC — Step 1 prototype

This is the first Android launcher prototype. It is **not yet a Windows emulator**.
It provides a dashboard, a basic file picker, and placeholder runtime status.

## Build from an Android phone using GitHub Actions

1. Create a new GitHub repository named `PrimePC`.
2. Upload the contents of this ZIP to the repository root (keep the `.github` folder).
3. Open the repository's **Actions** tab.
4. If prompted, enable GitHub Actions.
5. Select **Build Prime PC APK** and tap **Run workflow**. A push to `main` also starts a build.
6. Open the completed workflow run, scroll to **Artifacts**, and download `Prime-PC-debug`.
7. Extract the artifact ZIP and install `app-debug.apk` on your Android phone. You may need to allow installation from your browser or file manager.

## Requirements

- Android 8.0 (API 26) or newer for the prototype.
- The cloud build uses JDK 17 and Gradle.
- Internet access is needed for the first build.

## What works in this milestone

- Prime PC Android app shell.
- Dashboard and placeholder status.
- File picker for selecting files.

## What does not work yet

- Running EXE/MSI files.
- Wine, Box64/FEX, DXVK/VKD3D integration.
- Windows drivers, DirectX compatibility, or game execution.

Do not treat selecting an EXE as permission or capability to execute it. The runtime will be developed and tested separately.
