# ADR 0001: UI Stack

## Decision

Use Jetpack Compose with Material 3 and IPO Share Warm Native design tokens.

## Rationale

The V1 boards are Android Material-style screens with dense financial workflows, bottom navigation, chips, cards, and bottom sheets. Material 3 gives the app native behavior, accessibility, and predictable Compose APIs while still allowing IPO Share colors, shapes, and spacing.

## Consequences

- Do not build a custom design system from scratch.
- Use small reusable wrappers only for repeated app patterns.
- Use the shared Material 3 pull-to-refresh wrapper for refreshable lists.
- Custom modal surfaces must use the app scrim utilities so content and both system bars dim together.
- Match the finalized HTML boards through tokens and layout choices, not by recreating HTML/CSS mechanics.
