# ADR 0002: Architecture And State

## Decision

Use layered Android app architecture with `data`, `domain`, and `ui` packages. Use MVVM-style state holders with AndroidX Lifecycle ViewModel and Koin ViewModel injection.

## Rationale

IPO Share has multi-step flows, sensitive data, result checking, applicants, portfolio snapshots, and future remote integrations. ViewModels with immutable `UiState` provide a pragmatic boundary for Compose screens while keeping domain and data code testable and portable later.

## Consequences

- Screens render UI models and send callbacks.
- ViewModels own screen state and coordinate use cases.
- Keep persistent UI state in immutable `UiState`; deliver single-consumer snackbar effects through buffered channel-backed flows.
- Domain models stay platform-neutral.
- Repositories hide remote, local, and platform-specific details.
- Android connectivity is exposed through a platform-neutral validated-internet contract.
