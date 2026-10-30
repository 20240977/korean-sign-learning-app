# Local development handoff

## Scope

Develop and validate outside OneDrive. Do not publish, sign a distribution build, upload assets, or grant unverified commercial rights. AI self-review replaces external native-speaker review for this local build only. Phone-connected testing resumed on 2026-10-30; see DEVICE-VALIDATION-2026-10-30.md. The user excludes matching the draft HTML layout: retain Android layout, use a blue background, and validate controls.

## Reproducible checks

Use JDK 17 and stable Android API 36. On this Windows machine use an ASCII validation mirror excluding build, .gradle, .kotlin, .kotlin(1), local.properties and private toolchains. Do not overwrite newer source files with an older mirror. The preview SDK 37.1 must not be in the SDK view used by Lint.

From android-app:

```text
node tools/export-content.mjs
node --test tools/verify-content.test.mjs
gradlew.bat qualityGate :app:assembleDebug :core:data:compileDebugAndroidTestKotlin --offline --no-daemon
```

The debug APK is app/build/outputs/apk/debug/app-debug.apk in the validated checkout. Instrumentation compilation is not device execution. Use `-PdeviceTest` only for a separate `.uitest` build when device tests are authorized; regression fixtures reset that test app, not the normal `.debug` app.

## Content updates

- Keep stable card IDs. Update canonical source content, then use tools/export-content.mjs; never silently replace an asset without updating its manifest hash.
- Increment contentVersion for a changed card/translation/asset pack. The importer refuses same-version changed content and downgrades.
- Keep all three locale dictionaries complete, with matching placeholders. Record AI self-review limitations in review.json and CONTENT-SELF-REVIEW.md; this does not approve pronunciation or asset rights.
- Add a voice recording through the export manifest with MIME/header/hash validation. Never package API credentials or generate remote audio on the device.
- Add a language only after registering fallback, complete translations/UI keys and tests; language names must remain recognizable in every locale.

## Storage changes

Increment Room schema version, export the schema, provide a non-destructive migration and test old user progress. Never use destructive migration as a workaround. A reset writes a durable pending marker before clearing Room and settings, then removes the marker. Startup completes a pending reset before exposing learning data. This is recoverable cross-store completion, not a distributed database transaction. Actual OS-kill testing is still required.

## Local diagnostics and privacy

Optional analytics records learning actions only after consent, in a bounded 100-event debug-memory buffer. All 13 schema event names have call sites, including language/interests, presentation, actual playback start and reset. No network sink, file export or personal identifiers are used. Disabling consent and resetting clear the buffer (including the reset event). Schema/consent/bounds tests do not prove full device event ordering; do not claim complete Phase 19 acceptance.

## Acceptance limits

See ACCEPTANCE-TRACEABILITY.md for all 115 cases and DEVICE-VALIDATION-2026-10-30.md for actual phone evidence. Gestures, button-only learning, 200% font onboarding/settings in three locales, playback startup for 76 sources, background audio stop and committed-state restoration after force-stop have device evidence. Manual TalkBack order, airplane-mode E2E, interruption/error matrices, release performance benchmarks and broader device sizes remain unverified. The user removed draft HTML matching from this local scope. This handoff is not a Phase 24 release approval.
