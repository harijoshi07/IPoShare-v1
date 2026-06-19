# IPO Share Implementation Plan

## Summary

Implement the V1 design boards as a Jetpack Compose app in small, testable steps. Start with theme and navigation, then static screen shells with fake UI data, then add interactive state and real data flows.

Follow `docs/architecture.md` for locked library and architecture choices.

## Phase 1: Foundation

- Work in small, commit-ready slices that can be reviewed and reverted independently.
- Keep files focused; split UI theme, navigation, reusable components, and screen content before a file becomes hard to scan.
- Add Compose previews for new reusable UI pieces and screen content whenever practical.
- Do not write tests or run builds from agent sessions; the user handles manual builds.
- Keep implementation files short and split composables before they become hard to scan.
- Implement app icons as reusable vector drawable XML assets in `app/src/main/res/drawable/`, then render them from Compose with `Icon(painterResource(...))`.
- Record rationale in docs and commit messages; keep code comments reserved for non-obvious implementation choices.
- Replace the default Material theme colors with the Warm Native palette from `docs/product-design-plan.md`. Done.
- Keep Material 3 as the UI system. Done.
- Add a Navigation 3 top-level shell with five destinations: Dashboard, Issues, Results, Portfolio, Accounts. Done for the first shell slice with serializable top-level route keys, separate top-level stacks, and short placeholder screens.
- Next foundation checkpoint: continue translating the static HTML boards into Compose screen shells with local fake data. Dashboard first-run shell, Issues state 1, Results states 1-9 search/filter/result-check flow, Portfolio state 1, and Accounts state 1 are started.
- Add Koin setup when the first ViewModel/repository dependency is introduced.
- Create simple UI model types for each destination before wiring repositories.
- Keep the first implementation local/fake-data driven so screen structure can be validated quickly.

Suggested package layout:

- `com.example.iposhare_v1.data`
- `com.example.iposhare_v1.domain`
- `com.example.iposhare_v1.ui`
- `com.example.iposhare_v1.ui.components`
- `com.example.iposhare_v1.ui.dashboard`
- `com.example.iposhare_v1.ui.issues`
- `com.example.iposhare_v1.ui.results`
- `com.example.iposhare_v1.ui.portfolio`
- `com.example.iposhare_v1.ui.accounts`

## Phase 2: Static Compose Shells

- Build reusable primitives for app bars, bottom navigation, status chips, compact cards, metric rows, and bottom-sheet content containers.
- Implement the five top-level screens from the HTML boards using local sample data.
- Match density, hierarchy, status language, and color usage from the boards before adding deeper behavior.
- Keep unsupported finance insights out of Portfolio and Dashboard.

Initial state holders should own only UI state needed by static interaction:

- Selected destination.
- Selected status chip or segment.
- Search mode/query where the board requires it.
- Active sheet route where a flow uses sheets.
- Selected account/applicant mode where the board requires switching.

Use AndroidX Lifecycle ViewModel plus immutable `UiState` once state moves beyond local Compose state.

## Phase 3: Core Interactions

- Results: search, status/type filtering, BOID/demat entry, captcha fallback, and checking state are started; next add single-account result states, saved BOID selection, and batch progress summary.
- Issues: list/detail navigation, open/upcoming/closed routing, applicant-first apply handoff, multi-issue selection, review matrix, confirmation, progress, and partial-failure result states.
- Accounts: add applicant, DP picker, one/multiple applicant list, edit sheet, missing-detail states, and credential maintenance states.
- Portfolio: pre-login setup, account switching, holdings, applications, transaction history, and stored-snapshot trend display.
- Dashboard: first-install synthesis, logged-in daily synthesis, latest event card, status strip, portfolio trend from stored snapshots, and event timeline.

## Phase 4: Data Integration

- Add repositories behind the existing UI models instead of letting screens depend on remote DTOs.
- Use Ktor Client with the OkHttp engine and Kotlinx Serialization for remote APIs.
- Use Room for structured local data and DataStore for small preferences/settings.
- Store MeroShare credentials, CRN, MPIN, and sensitive applicant data only through AndroidX Security Crypto / Android Keystore-backed encryption.
- Use AndroidX Biometric for sensitive apply submission confirmation when saved MPIN is used.
- Add real result-source behavior and captcha handling only after source behavior is confirmed.
- Keep Portfolio limited to confirmed MeroShare fields unless a reliable external data source is added.

## Manual Verification

The current project preference is no automated testing. Verify implementation by manually building, running, and checking touched screens/flows against the V1 HTML boards.

## Open Decisions

- Real result-check providers, response shapes, throttling, and captcha rules.
- Portfolio sync cadence and stored snapshot schema.
- Whether settings/help live directly under Accounts or behind a separate secondary route.
