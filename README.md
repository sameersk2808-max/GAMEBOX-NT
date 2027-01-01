# GAMEBOX-NT

GAMEBOX-NT is moving from a mock PC-desktop shell to a real Android Windows-compatibility runtime architecture.

## Runtime architecture

The APK build now uses the upstream [Winlator](https://github.com/brunodev85/winlator) Android runtime source as its execution foundation. Winlator combines Windows compatibility through Wine and Box86/Box64 with graphics backends and related native components. GAMEBOX-NT's CI fetches that source, initializes its Git submodules, applies the GAMEBOX-NT Android application ID/launcher label, and builds the runtime APK.

**This is a runtime-source migration, not a claim that every Windows game will work.** Compatibility and performance depend on the phone's CPU, GPU, Vulkan support, drivers, memory, Windows app/game requirements, and runtime configuration. DirectX translation paths such as DXVK/VKD3D are runtime components with hardware-dependent support.

## Build

The **GAMEBOX-NT Windows Runtime APK** GitHub Actions workflow:
1. Checks out this repository.
2. Installs JDK 17, Android SDK 35, NDK 24.0.8215888 and CMake 3.22.1.
3. Fetches Winlator at pinned upstream commit `21fb449e9792825dfbaa220c307c0da7f18d074d`, including its submodules.
4. Builds the debug APK and uploads `GAMEBOX-NT-Windows-Runtime-debug-apk`.

Run the workflow from the Actions tab or push a commit to `main`.

## Important source note

The legacy GAMEBOX-NT desktop-shell Kotlin screen is retained temporarily as project history and is **not** the runtime implementation used by the new CI build. The next integration step is to customize the Winlator runtime UI and add GAMEBOX-NT-specific game library flows on top of the actual runtime, rather than presenting placeholder controls as working Windows execution.

## Upstream licensing and attribution

The Winlator source is licensed under **LGPL-2.1**. Its upstream project and third-party component notices are retained in the fetched source tree used for the build. Review the upstream license and all bundled component licenses before redistributing modified APKs or source:
- [Winlator source and license](https://github.com/brunodev85/winlator)
- [Winlator Android app source](https://github.com/brunodev85/winlator-app)

Credits include Wine, Box86/Box64, Mesa (Turnip/Zink/VirGL), DXVK, VKD3D, and other upstream components. GAMEBOX-NT is an independent project and is not the official Winlator release.
