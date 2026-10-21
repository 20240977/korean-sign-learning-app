# ADR-002: Preserve the existing application ID

- Status: Accepted for implementation
- Date: 2026-10-21

## Context

Previous Android build artifacts use `com.feeling.koreansigns`. Changing an application ID after Play registration creates a separate application.

## Decision

Use `com.feeling.koreansigns` as the release application ID and append `.debug` only for debug builds.

## Consequences

- Existing build continuity is preserved.
- The release ID must not be changed without a superseding ADR and explicit product-owner approval.
