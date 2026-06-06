# ADR 0003: Navigation

## Decision

Use Jetpack Navigation 3 with serializable route keys and separate top-level back stacks for Dashboard, Issues, Results, Portfolio, and Accounts.

## Rationale

The app has five settled top-level destinations and several nested flows. Navigation 3 supports type-safe route keys, saveable back stacks, bottom navigation patterns, and scene-style destinations such as dialogs and bottom sheets.

## Consequences

- Route keys should be small, serializable, and semantic.
- Bottom navigation should preserve each top-level destination's history.
- Large models should not be passed through navigation.
- Bottom-sheet flows should be modeled as focused navigation scenes where appropriate.

