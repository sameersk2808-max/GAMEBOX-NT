# GAMEBOX-NT

An Android game launcher and compatibility-environment research project.

## Current status

**Phase 1 — Android foundation.** The current app is a starter shell. It does not yet run Windows games or Android games inside a virtualized environment.

## Compatibility note

A Windows ARM64 desktop environment and an Android APK are different execution targets. A game being listed as compatible with PocketNT does not automatically mean its Android APK can run there. GAMEBOX-NT will distinguish Android games from Windows PC games, which need a compatible execution/translation layer and game-specific testing.

No game compatibility will be claimed until tested on a real device.

## Roadmap

1. Android project foundation and repeatable APK build.
2. Game library UI and local game catalogue.
3. Android game discovery and launch integration.
4. Research a lawful Windows compatibility backend and check upstream licenses before reusing code.
5. Device capability checks, per-game compatibility status, and real-device testing.

## Build

Use Android Studio, or run the GitHub Actions workflow **Android Debug APK**. It builds a debug APK and uploads it as an artifact.

## Tech

- Kotlin
- Android Gradle Plugin 8.7.3
- Gradle 8.9
- Java 17
- Minimum Android SDK 26; compile/target SDK 35
