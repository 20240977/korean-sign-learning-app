# Local development scope and evidence

## 2026-11-02 Korean UI follow-up

- Content v5 adds Korean to the language selector, all 125 interface entries and all 64 card meaning/explanation pairs. The pack now contains 256 translations across en/ko/ja/zh-Hans.
- Content verification has 18 passing tests and rejects missing Korean UI, placeholder drift and accidental English fallback. Full `qualityGate`, debug APK assembly and instrumentation compilation passed in the stable API 36 English-path mirror.
- Galaxy S25+ checks passed 2/2 for immediate Korean switching and welcome/settings reachability at 200% font. This is AI self-review for local development, not native-speaker or distribution approval.

## Current checkpoint — 2026-10-30

Exception follow-up: airplane-mode learning/review/audio (3 tests), four device fault/interruption tests, interrupted-reset process recovery (2 stages), and background-process record recovery passed. See EXCEPTION-VALIDATION-2026-10-30.md for exact injection methods and limitations. No production UI or swipe changes were made in this follow-up. Real disk exhaustion, cellular calls and actual low-memory pressure remain unverified.

The user explicitly rejected implementing the draft screenshot layout. The Android layout is retained with a pale blue background. The photo-composition crash and inaccessible custom actions found on the phone were fixed. The proposed splash/interest/reveal-size redesign was reverted.

Validated: 40 JVM tests, 15 content-verifier tests, quality gate, 9 device storage tests, 12 device UI scenarios (full run plus targeted reruns) and two separate process-restart stages. Added button coverage includes category/session-size selection, leave cancel/confirm, settings/languages/reset, favorites/correction/audio and review filters. See DEVICE-VALIDATION-2026-10-30.md for failure history, measurements, exact scope and limitations.

Original-plan acceptance still open: manual TalkBack, wider device-size/error/interruption matrices, airplane-mode run, release benchmarks/Baseline Profile and the remaining unverified rows of the 115-case inventory. Draft HTML fidelity is excluded by the latest user decision; Play distribution remains excluded. This checkpoint does not certify every original phase complete.

User decision (updated 2026-10-30): implement locally; no Play Store publication and no OneDrive writes. Phone-connected testing has resumed. Keep the existing Android layout with a blue background; the supplied HTML screenshots are drafts, not a layout target. Replace external native-language review with documented AI self-review for local development. Commercial rights remain unverified; do not bypass release checks. See `CONTENT-SELF-REVIEW.md` and `DEVICE-VALIDATION-2026-10-30.md`. Historical checkpoints below are retained as history.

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
- Lifecycle/UI regression coverage, image/audio failure feedback and fallback have been added; device execution remains pending. Welcome on app restart is intentional under FR-005, so persistent onboarding completion is not a missing requirement. Complete remaining localization/accessibility coverage.
- Audit Phase 19 analytics wiring: consent/schema tests exist, but no event sink is connected. No analytics transmission is claimed.
- Complete Phase 20/21 accessibility and performance implementation; queue device measurements for the final batch.
- Map all 115 acceptance cases to automated evidence or explicitly pending device/manual evidence. No Phase 22 completion claim yet.

## Remaining development gates

- Transactional seed, migration preservation, and all-device asset verification.
- Complete and review application services, 14-screen flow requirements, gestures, playback, statistics, settings, lifecycle restoration.
- Automated UI/regression tests, screenshot comparison to the HTML, accessibility, offline E2E, performance measurements.
- Requirement traceability and local debug APK handoff.
- No release approval, signed release artifact, store upload, or final completion claim until applicable evidence exists. Original Phase 23 publication activities are out of scope; Phase 24 is adapted to a local development handoff, not a release candidate.

## Follow-up work and corrected evidence (2026-10-29)

The historical bullets above describe earlier checkpoints, not the current completion count.

- Final offline validation for this follow-up passed: `qualityGate`, `:app:assembleDebug`, and `:core:data:compileDebugAndroidTestKotlin` using the isolated API 36 SDK and English-path mirror. JVM tests: 33 (31 domain, one app baseline, one data baseline), zero failures. Content-verifier tests: 15, zero failures. Detekt, ktlint, Lint, domain isolation and credential scans passed. App/data instrumentation compiled only; no phone was contacted in this follow-up.

- The last connected Galaxy S25+ session passed eight storage tests, including seed/migration tests. The UI suite failed because of Android 17 test-input compatibility; an Android-only localization regex crash was also found. Both received code fixes, but the updated UI suite has NOT been executed on a phone.
- Added device regression coverage for settings semantics, answer correction/restoration, large-font locales, audio background stop and image-cache bounds. These are pending execution, not passes.
- Content v2 now contains 192 AI-self-reviewed translations. All 15 content-verifier tests passed after export. External/native approval and commercial-rights approval are not claimed.
- Added bounded offline-audio fallback for synchronous and asynchronous failures, cancellation tests, visible audio state/error messages, and image-loading/error feedback.
- Removed the spoken answer from question-image accessibility descriptions; reveal images retain the Korean text. TalkBack is still awaiting device validation.
- Added large-font wrapping, reduced-motion handling, dark system-bar icons on the light theme, bounded image cache, startup diagnostics and low-memory cache clearing. These are implementation changes, NOT measured performance or visual acceptance evidence.
- Still open: fixed-position primary actions, full gesture feedback/animation and category-sheet fidelity, analytics integration, cross-store reset consistency, full 115-case traceability, screenshot comparison, process-death coverage, device accessibility/offline E2E and measured performance. No claim that all 24 phases are complete.

## Second follow-up — local completion work

This section supersedes the previous open-work list for the items implemented below.

- Final validation passed: `qualityGate`, debug APK assembly, app/data instrumentation compilation; 40 JVM tests (35 domain, three data, two app) and 15 content-verifier tests, zero failures. All Detekt/ktlint/Lint checks passed. The formatter initially reported a long test line, reformatted it, and the subsequent full quality gate passed. No phone/emulator execution is claimed.

- Study/tutorial answer buttons and reveal next/result actions now live in the fixed bottom action area with system navigation insets. Long image/explanation content scrolls independently. Header shortcuts no longer bypass an active learning session's leave confirmation.
- Category selection uses a scrollable bottom sheet, shows the actual available count and the capped set size, and blocks starting an empty category.
- Drag feedback includes explicit Know/Not yet text and a short return animation; reduced-motion mode keeps rotation/translation disabled. A pure SwipeDecisionPolicy handles 36% thresholds, direction, cancellation and invalid dimensions.
- Reset writes a durable pending intent, clears Room/settings, then removes the intent. Startup finishes an interrupted reset before exposing data. A failed in-app reset blocks new learning commands and provides a retry button. This is recoverable completion, not a single atomic transaction spanning two stores.
- Optional development analytics now connects all 13 schema event types to a bounded in-memory sink, including language/interests, card presentation, actual pronunciation playback start and reset. Consent gates collection; revocation/reset clears it. No network or disk export. Full device event-ordering acceptance remains pending.
- ACCEPTANCE-TRACEABILITY.md inventories all 115 cases, distinguishes policy evidence from UI/OS acceptance, and records excluded release work and AI-review scope changes. LOCAL-HANDOFF.md documents local checks, content/version updates, migration, privacy and device-test isolation.
- Remaining acceptance work: additional automated error-path coverage and full prototype/requirement fidelity; screenshots, gestures, TalkBack, real audio, OS process death, offline end-to-end and measured performance. No all-phase completion claim.
