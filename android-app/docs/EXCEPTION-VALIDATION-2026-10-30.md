# Exception validation — Galaxy S25+, 2026-10-30

Scope: exception checks only. No production UI or swipe-direction changes. All database fault injection, resets and process termination target `com.feeling.koreansigns.uitest`; regular development app data is not reset.

## Observed results

| Scenario | Method and observation | Result |
|---|---|---|
| Offline learning/review/audio | Airplane mode enabled, Wi-Fi disabled. Five-card completion/recreation, favorite/correction/review flow, all 76 recordings reaching PLAYING | 3 tests passed, 26.758s |
| Failed answer write | SQLite trigger aborts card_progress insertion after session/answer writes in the same transaction. UI stays on the same question; session_answer count is zero; retry records one answer and seenCount=1 | Passed |
| Failed reset and retry | SQLite trigger aborts progress deletion. App blocks new learning while reset is pending. Retry reset returns to Welcome, clears progress and retains all 64 content cards | Passed |
| Missing audio / exhausted fallback | Actual ExoPlayer reports ERROR for a nonexistent asset; PronunciationController advances to a valid packaged recording. Exhausting all candidates returns failure, and a later valid request plays | Passed |
| Transient audio focus loss | While pronunciation is PLAYING, a competing AudioManager transient-focus request is granted; pronunciation becomes IDLE without a model error | Passed |
| Interrupted reset across process exit | Prepare a persisted reset intent and fail Room deletion, remove only the injected trigger, then force-stop the test app. A separate instrumentation invocation confirms startup completes reset, clears progress/history/consent, retains 64 cards and allows a new session | Both stages passed, 1.257s / 0.971s |
| Background process termination | Save answer/favorite, launch test app, send it to background and use am kill. PID 27110 disappeared; a separate run recovered the committed answer, favorite and active session | Verification passed, 0.588s |

The final ExceptionRegressionTest suite passed all four tests together in 9.799s. An earlier run lost its UI hierarchy because the phone locked: those UI failures were excluded and rerun after unlocking. Test-only FLAG_KEEP_SCREEN_ON now keeps the test Activity awake without changing the phone's screen-timeout setting. The first background kill check ran before the process exited; it was not counted as a pass. The later check confirmed no PID before verification.

## Restoration and validation

Airplane mode/Wi-Fi/Bluetooth were read before the test as disabled/1/1 and checked afterward as disabled/1/1. Network settings were restored in a finally block. SQL triggers are removed in finally blocks, and temporary audio players/focus requests are released. Production source files are unchanged.

Quality gate and test APK compilation passed after adding the exception tests. The subsequent test-only screen-awake adjustment was formatted and compiled, then the four-test suite passed on the phone. No need to rebuild or replace the regular development app for these test-only changes.

## Limits

- A DB transaction write failure was injected; the phone's disk was not filled, and this does not prove every SQLITE_FULL/DataStore storage failure path.
- Competing audio focus was tested, not a real incoming cellular call, every Bluetooth route, or headphone disconnection.
- Background process termination was real, but induced with am kill, not the low-memory killer under real RAM pressure.
- Reset recovery was tested with a durable pending intent before Room reset completes. The existing JVM test covers interruption after Room commit; this run does not claim a precisely timed OS kill between Room and DataStore commits.
- Missing-file playback failure was exercised; every possible malformed codec/recording is not covered. Recording startup is not full-duration listening approval.

These results supersede the earlier statement that no airplane-mode run or reset-process recovery had been executed. They do not certify all original acceptance cases or all exception combinations.
