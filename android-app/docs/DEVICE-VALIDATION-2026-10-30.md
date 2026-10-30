# Galaxy S25+ local development validation — 2026-10-30

Later exception-check results are recorded in EXCEPTION-VALIDATION-2026-10-30.md. They supersede this checkpoint's pending airplane-mode and interrupted-reset statements, with explicit limits.

## Scope and design decision

The user clarified that the six supplied HTML screenshots are early drafts and must NOT be implemented as the Android layout. Preserve the current Android layout, apply a pale blue background, and prioritize functioning controls. Prototype pixel matching is no longer a gate for this local handoff. The temporary logo/splash and wider interest-chip changes were reverted before validation. The proposed 220dp reveal image frame was also reverted.

No OneDrive writes or Play distribution. AI self-review remains the chosen language-review scope; it is not native-speaker approval or commercial asset-rights clearance.

## Device and isolation

Galaxy S25+ SM-S936N, Android 17. All reset fixtures and force-stop commands target `com.feeling.koreansigns.uitest`, built with `-PdeviceTest`. The normal debug app's learning data is not reset. No system font, TalkBack, airplane-mode or other global settings were changed.

## Observed device results before the final background revision

- Storage instrumentation: 9 tests passed in 1.448 seconds, including content-v2 seed, rollback/retry, idempotence, migration and storage reopening.
- Initial UI instrumentation: two failures were reproduced: concurrent Compose state changes during rapid card navigation and missing custom accessibility actions on the image semantics node.
- Fixes: key the photo composition by card ID; put image description and custom actions on the same semantics node. The question description does not expose the answer.
- Expanded UI instrumentation: 9 tests passed in 40.324 seconds, including both physical swipe directions, a five-card button-only session, correction/recreation, 200% font in three languages, audio background stop and accessibility actions.
- All 76 packaged recordings reached PLAYING with their selected provider, without fallback. This checks decoder/playback startup, not a full-duration linguistic listening review.
- Actual process restart: the two ProcessRestartTest stages passed in separate instrumentation invocations with `am force-stop` between them. A committed answer, favorite and active session survived. Restart intentionally opens Welcome before resuming the saved session.
- Debug cold launch: `am start -W` reported 370ms TotalTime; application ready diagnostic was 240ms. These are single debug observations, not Macrobenchmark percentiles or a release performance pass.
- 64-card navigation: 5,433ms, total PSS 364,280KB including debug/test overhead. Cache bounds and explicit trim were checked; this is not a leak measurement or proof each image fully decoded before navigation.

## Final functional follow-up

- Pale blue background applied; current Android layout retained. Screenshot inspection confirmed the background, accessible start/next actions and scrollable settings. The early-draft splash, logo and photo-size redesign are absent.
- Full quality gate and test APK build passed. Reports contain 40 JVM tests with zero failures/errors; the content verifier passed 15 tests. Detekt, ktlint and Lint passed. Later test-only corrections passed ktlint and compilation.
- Storage suite rerun: 9/9 passed in 1.867 seconds.
- UI scenarios: all 12 have passing device results across the full run and targeted reruns. Nine original scenarios passed together; three added navigation/control scenarios passed after fixing the test helper to avoid scrolling fixed headers and waiting for asynchronous settings persistence. These were test-driver failures, not product fixes. An earlier attempt while the phone was locked was stopped and excluded.
- Added control coverage: Get started, interest selection, Continue, category selection, 10-card selection and start, leave Cancel/Confirm, Learn/Progress tabs; EN/ja/zh language choices, autoplay and analytics switches, About, reset Cancel/Confirm; favorite add/remove, answer correction, pronunciation, Review tab, Favorites/Recent/Not yet filters, selected-card return, review-set start and Review now.
- Button-only five-card learning covers both answer buttons, Next, See results and summary restoration. This is a named control-flow inventory, not a claim that every possible state of every button has been exhaustively tested.
- Process restart stages passed again (0.855s preparation, 0.586s verification) with actual test-app force-stop between them.
- Latest 64-card navigation observation: 5,357ms, total PSS 355,902KB. All 76 recordings again reached PLAYING with the selected provider. Measurement limitations above still apply.

## Remaining original-plan acceptance

Automated accessibility semantics are not manual TalkBack traversal. Phone-size screenshots do not prove tablet or 360x640 layouts. No actual airplane-mode run, audio-focus interruption matrix, low-memory OS kill, interrupted-reset OS kill, release benchmark or Baseline Profile is claimed. The 115-case traceability inventory remains an evidence map, not 115 passed tests.

The requested functional checks and the original 24-phase release plan have different scope: Play release remains excluded, and unexecuted original acceptance items must stay explicit rather than being marked complete.

## Installed local handoff

The regular development package `com.feeling.koreansigns.debug` (0.1.0-debug) was built separately, installed successfully and launched on the phone. `am start -W` returned Status ok / COLD / TotalTime 458ms; first-install content preparation reported ready_ms=724. No AndroidRuntime error was present in the inspected process log. No INTERNET permission is declared.

Initial handoff artifact: `android-app/build/local-handoff/Feeling-debug.apk` (ignored build output, not committed). Initial SHA-256: `5CD37EFBD38DFFEDDF59CD56E5E782DB41A9C994B0D2974BFAA0CD5D6507BCEF`. Source and validation changes: `06cf5bb`. This artifact is replaced by subsequent local UI updates; the initial hash is historical. No upload or Play signing performed.

## Follow-up: answer button order and inline pronunciation

Requested button order is now NOT YET on the left and I KNOW on the right. The visible Left/Right instruction was removed. Swipe policy is unchanged; this request concerned button placement. The Korean word and a 48dp speaker button share a row, replacing the separate text playback button. The icon has a localized accessibility label and uses the existing offline playback controller.

Quality gate and both test APK builds passed. Three targeted Galaxy S25+ scenarios passed in 6.194s: physical swipes, five-card button completion/restoration, and favorite/correction/review flow with actual playback started by the new speaker icon. A device screenshot confirmed the speaker immediately to the right of 지하철.
