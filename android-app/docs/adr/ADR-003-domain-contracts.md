# ADR-003: Pure Kotlin domain contracts

## Status

Accepted — 2026-10-28

## Decision

The domain module owns validated identifiers, session sizes, learning policies, the study-session state machine, application commands, inbound use-case interfaces, and outbound port interfaces.

Read streams use `Flow`, playback state uses `StateFlow`, and mutations use `suspend` functions. Time crosses the boundary as epoch milliseconds, and platform-specific types are converted by adapters before entering the domain.

The domain module may depend on `kotlinx-coroutines-core` but must not import Android, AndroidX, Room, Hilt, or media-player types.

## Consequences

- UI, persistence, audio, analytics, haptics, time, and ID generation remain replaceable adapters.
- Session sizes can only be 5, 10, or 20 through `SessionSize`.
- Phase 3 adapters must preserve idempotent answer recording and expose only domain models.
- Domain tests run as pure JVM tests without an emulator.
