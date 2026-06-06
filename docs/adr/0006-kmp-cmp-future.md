# ADR 0006: KMP And CMP Future

## Decision

Keep the app Android-only for V1 in a single `:app` module, but write architecture boundaries with a future Kotlin Multiplatform and Compose Multiplatform port in mind.

## Rationale

The immediate goal is to ship an Android Compose app. Starting full KMP now would add setup cost before the Android screens exist. Using KMP-friendly libraries and platform-neutral interfaces keeps the future port feasible.

## Consequences

- Domain models and repository interfaces should avoid Android framework types.
- Android-only services should sit behind small interfaces.
- Koin, Ktor, Kotlinx Serialization, Kotlinx datetime, Kermit, and Coil are preferred where relevant.
- Room/DataStore are acceptable for Android V1 but should stay swappable behind storage abstractions.

