# ADR 0004: Networking And Serialization

## Decision

Use Ktor Client for networking, the OkHttp engine on Android, and Kotlinx Serialization for JSON.

## Rationale

Ktor and Kotlinx Serialization align with the future KMP/CMP direction while still working well for Android V1. The OkHttp engine gives Android-friendly transport behavior, interceptors, logging hooks, and timeout control.

## Consequences

- DTOs live in `data`.
- Network DTOs are mapped before reaching domain or UI.
- Ktor configuration belongs in data/network setup.
- Sensitive values must not be logged or copied into docs, examples, or fake data.

