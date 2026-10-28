# Local development scope and evidence

User decision: implement locally; no Play Store publication and no OneDrive writes. Defer all Galaxy S25+ testing until implementation phases are finished. Native-language reviewers and commercial rights evidence are not assigned. Do not treat draft content as approved or bypass release checks.

## Baseline reconciliation

The recovered prototype contains 44 cards (20 transport, 20 food, 3 daily, 1 safety). SRS section 5.2 explicitly lists the remaining 20 IDs. The local generated travel images and Typecast/Gemini files cover those IDs. `tools/export-content.mjs` creates a separate Android pack without changing the prototype: 64 cards (20/20/17/6/1), 192 draft translations, 76 audio files (44 legacy, 20 Typecast, 12 Gemini). IDs, including source spelling `jontong-market`, are preserved. `source-map.json` records provenance.

## Verified so far

- Phase 2: pure domain baseline, 18 JVM tests passed.
- Phase 3: Room/DataStore storage and answer correction implemented. Five instrumented tests passed on Galaxy S25+; Detekt/ktlint passed. Disk reopening was tested; OS process-death tests and broader contracts are still pending.
- Phase 4/5/6 development work: pack exported, 64 JPEGs fully decoded with ImageIO, hashes and metadata verified. Twelve content-verifier tests pass, including missing UI language and invalid interpolation placeholders. Runtime seed and migration tests compile but have not run. Translations are drafts, not native-reviewed.
- Domain regression: 27 JVM tests pass across configuration, policies, sessions, learning service, statistics, consent analytics, and interface localization.
- Application development: onboarding, tutorial, home, study/reveal, summary, review, progress, settings and about routes are connected. Debug APK compilation has passed; this is not visual or device validation.
- Lifecycle hardening: selected review card restoration, reset navigation cleanup, audio focus and headphone-disconnection handling are implemented. Device behavior is still unverified.

## Next implementation and review work

- Latest local checkpoint (2026-10-29): `qualityGate`, `:app:assembleDebug`, and `:core:data:compileDebugAndroidTestKotlin` passed. JVM tests: 29 total (27 domain, one app baseline, one data baseline); content-verifier tests: 12. Instrumentation compilation is not device execution.
- Validation uses JDK 17 and an ASCII mirror outside OneDrive. Lint initially failed parsing the installed preview SDK `37.1`; rerunning with an isolated SDK view containing API 36 passed, without removing or modifying the installed SDK platforms.
- Code review corrections include splitting long Compose functions, restoring selected review cards, clearing saved navigation on reset, and validating UI copy key/placeholder parity. Targeted exception-boundary suppressions preserve cancellation; static rule thresholds were not relaxed.
- Add lifecycle/UI regression coverage, image/audio failure feedback and fallback, persistent onboarding completion, and complete localization/accessibility coverage.
- Audit Phase 19 analytics wiring: consent/schema tests exist, but no event sink is connected. No analytics transmission is claimed.
- Complete Phase 20/21 accessibility and performance implementation; queue device measurements for the final batch.
- Map all 115 acceptance cases to automated evidence or explicitly pending device/manual evidence. No Phase 22 completion claim yet.

## Remaining development gates

- Transactional seed, migration preservation, and all-device asset verification.
- Complete and review application services, 14-screen flow requirements, gestures, playback, statistics, settings, lifecycle restoration.
- Automated UI/regression tests, screenshot comparison to the HTML, accessibility, offline E2E, performance measurements.
- Requirement traceability and local debug APK handoff.
- No release approval, signed release artifact, store upload, or final completion claim until applicable evidence exists. Original Phase 23 publication activities are out of scope; Phase 24 is adapted to a local development handoff, not a release candidate.
