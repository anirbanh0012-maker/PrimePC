# Prime PC 0.4.0 — Dual-mode foundation

## Target device context
The supplied device report showed Android 16/API 36, OPPO CPH2737, arm64-v8a, about 7.5 GB total RAM and 8 CPU cores. Available RAM was about 2.4 GB at the time of capture. These are a snapshot, not guaranteed free memory.

## What this release implements
- Mode selection: Windows Apps & Games, Full Windows Desktop VM, or Both.
- Saved Low/Balanced/High preference.
- EXE/MSI file catalogue and extension filtering.
- Device information.
- Native C++ diagnostics for ABI, kernel and whether common virtualization device nodes are visible to the app sandbox.

## Critical limitations
This release is a planning/diagnostics foundation only. It does NOT include or run Wine, Box64/Box86, FEX, QEMU, a Windows guest image, GPU translation, or Windows programs. The mode selector does not make those runtimes available.

A real Windows apps/games path generally uses a compatibility stack such as Wine plus CPU translation and graphics translation. A full Windows desktop is a separate virtual-machine path, typically requiring QEMU and hardware acceleration for useful performance. QEMU can emulate without acceleration, but that can be very slow. Hardware VM access on Android depends on device firmware, kernel support, permissions and available hypervisor interfaces. Merely seeing a device node is not proof that an app can use it.

The screenshot's 2.4 GB available RAM snapshot is a warning for a full desktop VM; actual requirements depend on guest OS, workload and memory pressure. Do not promise smooth gaming or crash-free operation.

For a Windows guest, users must supply a properly licensed Windows image. This project does not bundle Windows.

## Next engineering steps
1. Test native diagnostics and record whether /dev/kvm, /dev/gunyah or /dev/gzvm is visible.
2. Identify exact SoC and GPU; check Vulkan support.
3. Choose a compatible app/game runtime distribution and comply with its licenses.
4. Separately prototype QEMU VM support only if the device exposes a supported acceleration interface and memory budget.
5. Add actual runtime binaries and installation/verification only after ABI, licensing, security and device tests.

## Build on GitHub from an Android phone
1. Extract this ZIP.
2. Replace the repository project files, preserving `.github/workflows/build-apk.yml`.
3. Commit to main.
4. Open GitHub Actions and run `Build Prime PC APK`.
5. Download artifact `Prime-PC-0.4.0-debug`.
6. Extract it and install `app-debug.apk`.

## Toolchain
JDK 17, Gradle 8.7, Android Gradle Plugin 8.6.1, Kotlin 2.0.21,
Android NDK 27.2.12479018, CMake 3.22.1, compileSdk 35, minSdk 26.
