# GAMEBOX-NT

**GAMEBOX-NT is an independently branded, modified Android fork based on the PocketNT project.**

The goal is to provide a Windows-program environment on supported Android ARM64 devices, with a PocketNT-style Windows desktop, Start menu, taskbar, file windows, touch/mouse/keyboard/gamepad input, and the PocketNT user-mode NT runtime architecture.

## Runtime architecture

The Android runtime is built from the upstream PocketNT source at the exact commit pinned in scripts/build-pocketnt.sh. PocketNT is a user-mode NT kernel for Android ARM64. It runs ARM64 Windows programs natively and uses the Windows 11 for Arm Prism translator for x64 and 32-bit x86 programs. It is not Wine/Box64.

The upstream implementation includes:
- PocketNT user-mode NT kernel and Windows system-call handling.
- Windows desktop shell, Start menu, taskbar and window switching.
- Android-native Vulkan/GPU, audio, video and setup helper processes.
- Direct3D/OpenGL/Vulkan-related graphics components and Windows-side drivers.
- Windows image setup flow and program/file management.

Compatibility depends on the Android device, CPU, GPU/Vulkan driver, available memory, Windows image and the individual program. This is not a promise that every Windows game or Windows executable works.

## Build

The GitHub Actions workflow **GAMEBOX-NT PocketNT Runtime APK**:
1. Fetches the pinned PocketNT source revision.
2. Applies GAMEBOX-NT branding, package ID and repository links.
3. Builds the Android runtime using the upstream CMake/Ninja, Android NDK, Zig and llvm-mingw build process.
4. Uploads the APK and a corresponding source archive.

The app package ID is com.gamebox.nt; the displayed app name is GAMEBOX-NT.

## GPL-3.0 and attribution

PocketNT is licensed under GNU GPL version 3, with additional terms for the PocketNT name and icon. GAMEBOX-NT is a modified fork, not the official PocketNT app. It uses its own name, package ID and launcher icon. The upstream license and additional terms are retained in this repository as LICENSE and ADDITIONAL-TERMS.md.

The complete corresponding upstream source revision and GAMEBOX-NT build/branding script are available through the repository's pinned source reference and the workflow artifact GAMEBOX-NT-GPL-corresponding-source. The build script is part of this repository. Modified versions distributed by GAMEBOX-NT must remain under GPL-3.0 and provide their corresponding source as required by the license.

- Upstream source: https://github.com/everettjf/PocketNT
- Upstream commit: 38e45ef41648dc94b9eec4fc195b19626efd2572
- GAMEBOX-NT source: https://github.com/sameersk2808-max/GAMEBOX-NT

Windows is Microsoft's product and is not included in the APK. Users must comply with Microsoft's Windows license terms. GAMEBOX-NT is not affiliated with Microsoft, Google or the PocketNT maintainers.

Latest CI fix: the build script now creates the Android debug keystore on clean GitHub runners before APK signing.
