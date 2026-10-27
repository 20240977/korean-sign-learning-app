# Feeling Android

Kotlin/Jetpack Compose implementation of the Feeling Korean sign-learning app.

## Architecture

- `:app`: Android entry point, navigation, and Hilt composition root
- `:core:domain`: pure Kotlin domain models and ports
- `:core:data`: Android adapters for persistence, settings, and media
- `:core:ui`: shared Compose theme and UI primitives

Dependencies point inward. `:core:domain` must not import Android, Compose, Room, Hilt, or Media3 APIs.

Phase 2 keeps learning rules, commands, use-case boundaries, and adapter ports in `:core:domain`. See `docs/adr/ADR-003-domain-contracts.md`.

## Local verification

Use JDK 17 or newer and Android SDK 36.

```powershell
.\gradlew.bat qualityGate
.\gradlew.bat assembleDebug
```

The connected Compose smoke test can be run when an emulator or device is available:

```powershell
.\gradlew.bat connectedDebugAndroidTest
```
