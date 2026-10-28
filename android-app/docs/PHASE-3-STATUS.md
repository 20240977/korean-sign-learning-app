# Phase 3 storage implementation status

Phase 2 baseline: `f35599d` (domain contracts and policies).

## Implemented

- Room version 1 tables, exported schema, DAO relations, Hilt bindings.
- Transactional answer/progress/recent persistence and session completion/mastery calculation.
- Parent updates use Upsert, not SQLite REPLACE, to retain dependent answers and progress.
- Duplicate current-card input is idempotent; stale-card and stale-session updates are rejected.
- Restored domain snapshots validate answered prefixes and timestamps.
- DataStore settings default to five cards and autoplay disabled. Settings reset preserves the content seed version.
- Instrumented regression sources cover concurrent duplicate input, completion restoration, content refresh preservation, and settings reset isolation.

## Gate not yet satisfied

- Galaxy S25+ (SM-S936N, Android 17) is connected and authorized. The initial three instrumentation tests passed; the remaining gate tests below are still required.
- Add and execute disk database/DataStore reopen tests and Fake/Room contract tests.
- Explicit answer correction still needs a dedicated atomic persistence contract; generic session update deliberately rejects answer mutation.
- Phase 4 must implement actual asset verification before audio is marked verified, and transactional seed versioning/rollback. A syntactically valid hash alone is not verification.
- Keep Phase 4 and later phases pending until the Phase 3 gate is verified.

Validation uses `C:\Temp\korean-sign-phase2-validation`, outside OneDrive. Historical Git objects remain missing in the repository; do not equate successful new commits with repaired historical objects.

## Observed validation (2026-10-28)

- Domain JVM tests: 18 passed, zero failures/errors.
- Domain Detekt and ktlint checks passed.
- Data Detekt and ktlint checks passed.
- Data production and Android test Kotlin compilation passed.
- Galaxy S25+ is recognized by ADB. The first direct instrumentation attempt exposed a missing AndroidJUnitRunner dependency; an explicit test-runner dependency was added.
- The initial offline Gradle attempt lacked a UTP host plugin. After downloading official runner/UTP dependencies, `:core:data:connectedDebugAndroidTest` succeeded on SM-S936N (Android 17): 3 tests passed.
- Runtime coverage: content CRUD, concurrent duplicate-answer persistence/completion/content refresh preservation, and settings round-trip/reset isolation. This does not yet prove process recreation or the entire Phase 3 gate.
