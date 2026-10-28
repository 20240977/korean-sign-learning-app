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

- No Android device or AVD is available. Instrumentation has not run; compilation is not runtime verification.
- Add and execute disk database/DataStore reopen tests and Fake/Room contract tests.
- Explicit answer correction still needs a dedicated atomic persistence contract; generic session update deliberately rejects answer mutation.
- Phase 4 must implement actual asset verification before audio is marked verified, and transactional seed versioning/rollback. A syntactically valid hash alone is not verification.
- Keep Phase 4 and later phases pending until the Phase 3 gate is verified.

Validation uses `C:\Temp\korean-sign-phase2-validation`, outside OneDrive. Historical Git objects remain missing in the repository; do not equate successful new commits with repaired historical objects.

## Observed validation (2026-10-28)

- Domain JVM tests: 18 passed, zero failures/errors.
- Domain Detekt and ktlint checks passed.
- Data Detekt and ktlint checks passed.
- Data production and Android test Kotlin compilation passed (instrumentation not executed).
- User selected a physical USB-debugging device for runtime verification; the latest ADB device list was empty.
