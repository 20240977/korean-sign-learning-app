# ADR-001: Lightweight hexagonal module boundaries

- Status: Accepted
- Date: 2026-10-21

## Decision

Use four Gradle modules: `:app`, `:core:domain`, `:core:data`, and `:core:ui`.

`core:domain` owns pure Kotlin models, policies, use cases, and ports. `core:data` implements outbound ports using Android libraries. `core:ui` owns reusable Compose presentation code. `app` is the composition root and Android entry point.

## Consequences

- Domain tests run without an emulator.
- Android and vendor changes remain behind adapters.
- The initial project avoids feature-module overhead while package boundaries remain enforceable.
- A build-time isolation task rejects framework imports in the domain module.
