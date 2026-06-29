# IPO Share Architecture

This file is the app-wide engineering rulebook. `AGENTS.md` points here for the durable architecture decisions; ADRs in `docs/adr/` record why major choices were made.

## Current Architecture Direction

IPO Share is Android-only for V1 and stays in a single `:app` module for now. Code should still be written so a later Kotlin Multiplatform + Compose Multiplatform port can move domain, repository contracts, networking models, and shared UI patterns with minimal churn.

Use these top-level layers:

- `data`: repositories, local storage, remote clients, DTOs, persistence entities, data mappers.
- `domain`: platform-neutral models, use cases, validation, status mapping, repository interfaces.
- `ui`: Navigation 3 shell, Compose screens, reusable components, state holders, feature packages.

Recommended feature packages:

- `ui.dashboard`
- `ui.issues`
- `ui.results`
- `ui.portfolio`
- `ui.accounts`

Screens should render screen-specific UI models, not raw API DTOs or database entities.

## UI And Design System

Use Jetpack Compose with Material 3. Do not build a custom design system from scratch.

The app should use Material 3 components with IPO Share tokens and small reusable wrappers for repeated app patterns: app bars, bottom navigation, status chips, compact cards, metric rows, and bottom-sheet containers.

Core Warm Native tokens:

- Background: `#FBF8F1`
- Primary surface: `#FFFBF5`
- Secondary surface: `#F3EEE4`
- Primary: `#006B5E`
- Primary container: `#99C1C4`
- Warning: `#8A5F00`
- Success: `#0B6B3A`
- Outline: `#D5CFC5`
- Text: `#211F1A`
- Muted text: `#6E685F`

Prefer Material 3 behavior and accessibility first. Customize with tokens, spacing, shapes, and wrappers only where the V1 boards require it.

Reusable interaction rules:

- Use `AppPullToRefresh` for refreshable top-level lists so cached content remains interactive while a subtle Material 3 indicator shows refresh progress.
- Use the app modal scrim utilities for custom sheets and dialogs. Modal dimming must cover app content, status bar, and navigation bar, and restore when the final modal closes.
- Use numeric keyboards plus digit filtering for BOID and numeric captcha fields.

## State And ViewModels

Use AndroidX Lifecycle ViewModel with Koin ViewModel injection.

State holder rules:

- ViewModels expose immutable `UiState` through observable state.
- Screens send user intent through explicit callbacks or event functions.
- Keep one-shot effects separate from persistent screen state.
- Deliver single-consumer snackbar effects through a buffered channel-backed flow.
- Keep domain rules out of Composables.
- Keep navigation decisions at the screen/app shell boundary, not inside repositories.

For Compose screens, split stateful route wiring from plain UI rendering:

- Route composable: obtains ViewModel, collects state, handles effects and navigation callbacks.
- Content composable: receives `UiState` and callbacks, renders UI, supports previews with fake data.

## Navigation

Use Jetpack Navigation 3.

Navigation rules:

- Define serializable route keys implementing Navigation 3 route/key requirements.
- Use five top-level destinations: Dashboard, Issues, Results, Portfolio, Accounts.
- Preserve separate top-level back stacks for each bottom-nav destination.
- Keep route keys small and semantic. Do not pass large objects through navigation.
- For detail routes, pass stable IDs or compact arguments, then load data through state holders.
- Use bottom-sheet or dialog scenes for focused flows when the V1 boards model them as sheets.

The navigation layer should be compatible with Koin and should not require Android framework types in route definitions.

## Dependency Injection

Use Koin.

DI rules:

- Bind repositories and platform services behind interfaces.
- Use Koin ViewModel injection for state holders.
- Keep feature bindings near the feature when the codebase grows.
- Do not use service locators inside Composables.
- Avoid passing Android framework types into domain APIs.

## Networking And Serialization

Use Ktor Client with the OkHttp engine on Android.

Use Kotlinx Serialization for JSON.

Networking rules:

- Keep DTOs in `data`.
- Map DTOs into domain models before exposing data to `domain` or `ui`.
- Configure timeouts, logging, headers, and authentication in data/network setup, not inside screens.
- Treat captcha, result-source behavior, and MeroShare session handling as explicit data-layer concerns.
- Do not copy sensitive request/response values into docs, tests, logs, or sample data.
- The shared OkHttp client may repair known incomplete public certificate chains by
  appending a verified missing intermediate before delegating to Android system trust.
  Do not disable hostname verification or trust all certificates.

### MeroShare Portfolio Integration

ADR 0010 records the currently confirmed MeroShare capture boundary. The available
capture proves request-scoped authentication, profile lookup, portfolio valuation,
share balances, transactions, and current/migrated application summary and detail
contracts. Keep all authenticated wire identifiers internal to the data layer and
follow ADR 0010's pagination, exact-money, merge, and conservative status rules.

The production `PortfolioViewModel` now observes the Room-backed repository and
per-account sync state. Preview-only sample records remain isolated from production;
the home and Holdings screens render exact cached valuation and holding values.
Combined views aggregate normalized symbols and account totals without inventing
missing values. Holdings-dataset timestamps drive cache availability and last-sync
disclosure, cached rows remain visible during partial/offline failures, and validated
connectivity gates forced refresh.

Portfolio application summaries render from the current and migrated Room caches.
While Applications is composed, `PortfolioViewModel` owns one cancellable progressive
detail queue. Visible cards receive priority and remaining records continue
newest-first. The repository authenticates once for each one-account batch of at most
20 IDs, limits detail work to two concurrent requests, and writes every success to
Room immediately. Navigation cancels the queue; reopening reconstructs work from the
cache. Automatic transient retries replace row-level retry controls, and account
authentication failures are surfaced at screen level.

Cached terminal details are permanent. Pending detail may refresh after 15 minutes
while its issue is active or within 30 days after closing; older pending detail
refreshes only with manual Portfolio refresh. Unknown detail refreshes when the
summary status changes or with manual refresh. Room stores the summary status used
for each detail fetch so this policy survives process death. Positive received
quantity remains the only allotment upgrade.

Portfolio activity uses a rolling 33-day Nepal-calendar window. Transaction events
come from cached `myTransaction` rows; application events appear only when an
application detail has a confirmed applied timestamp. The UI does not synthesize
missing dates or interpret absent cache as zero activity.

Portfolio remote mapping treats `myShare` as authoritative for detailed balance when
the valuation endpoint differs. Blank credit/debit transaction sides map to zero, but
nonblank malformed quantities still reject replacement. Remote timestamp parsing
accepts ISO offsets with or without a colon. Portfolio requests must pass the
authenticated profile's demat identifier as a singleton filter list; an empty filter
can produce a misleading HTTP 404. Authenticated HTTP 404 responses from otherwise
valid portfolio-view collection requests represent successful empty datasets, not
sync failures.

## Connectivity And Offline-First Data

Expose connectivity through a platform-neutral `ConnectivityMonitor`. The Android implementation may use `ConnectivityManager`, but online means the active network has both internet and validated capabilities.

The shared public-issue catalog behavior is stale-while-revalidate in Dashboard,
Issues, and Results:

- Render Room data immediately in all three destinations.
- On Dashboard, Issues, or Results entry, refresh only when the last successful
  catalog fetch is at least two hours old.
- On validated connectivity recovery while any catalog screen is visible, refresh
  only when the cache is at least 15 minutes old.
- User-triggered refresh bypasses freshness checks and uses a short repeat cooldown.
- Coalesce concurrent triggers into one active request and recheck freshness under the repository refresh mutex.
- Keep the previous cache when fetching, pagination, mapping, or persistence fails.
- Delay empty-cache loading UI briefly so cached launches do not flash a spinner.
- Do not add periodic background synchronization.

Offline users may browse cached catalog data. Block result-check, CDSC startup, and network refresh requests when validated internet is unavailable, and report the failure through a snackbar.

The public-issue repository exposes cache metadata and stale-aware/forced refresh policies. Conditional HTTP validation remains future work until ShareSansar is verified to return stable `ETag` or `Last-Modified` headers.

ShareSansar status normalization is shared domain state: `-2` maps to
`ComingSoon`, `0` to `Open`, `1` to `Closed`, and other values to `Unknown`.
Issues renders only `Open` and `ComingSoon`; Results continues to render only
records with applicable result availability. Room stores the enum name as text,
so adding `ComingSoon` does not require a schema migration.

Dashboard maps the same domain catalog into screen-specific state. Its pre-login
summary counts open issues and results published during today plus the previous six
Nepal calendar dates. Hero selection is deterministic: nearest-closing open issue,
nearest upcoming issue opening within three Nepal calendar days, latest published
result regardless of age, then discovery fallback.
Dashboard now observes the applicant repository and renders the Room-backed saved
applicant count in both the summary metric and MeroShare feature row.

## Result Checking

Use verified capital-specific adapters as the primary direct result source. Resolve an adapter from normalized issue-manager aliases; each adapter owns its remote DTOs, offering lookup, conservative matching rules, and response mapping.

Result-check domain APIs must:

- Stay independent of Android framework and provider DTO types.
- Carry enough issue context to resolve the provider offering without relying on symbol alone.
- Distinguish allotted, not allotted, not found, unavailable, unsupported-provider, and cancelled outcomes.
- Require one unambiguous offering match before sending a BOID.
- Map validation, transport, timeout, and malformed-response failures to technical failures, not allotment outcomes.

Use CDSC only as a user-confirmed captcha fallback in native Compose UI. Before loading a captcha, show saved accounts plus an optional manually entered BOID and snapshot the selected queue in saved-account order. Check exactly one account per captcha, display its native result immediately, and require an explicit next-account action that creates a fresh hidden-WebView session. Do not create a combined CDSC summary. The proven transport loads the CDSC origin with the IPOManagerz desktop Chrome user agent, uses same-origin requests with included credentials, and returns response envelopes through a narrowly scoped JavaScript bridge. Destroy the WebView and remove its bridge on account advancement or close. Keep queue outcomes, captcha identifiers, images, entered text, and responses in memory only.

Result-source and error rules:

- Label automatic checks with the issue-manager source and manual checks as `Official CDSC`.
- Keep timeout, malformed-response, provider-unavailable, missing-match, and ambiguous-match states distinct.
- Preserve account selection during captcha reload and retry.
- Treat a deleted selected account as an explicit selection error rather than silently skipping it.
- Reset all CDSC selection, queue, captcha, submission, and outcome state when the flow closes.

Never log complete result-check URLs or query parameters. Never persist provider sessions, captcha state, or result-check history.

## Persistence

Use Room and DataStore for Android V1:

- Room: structured local data such as saved BOIDs, portfolio snapshots, application history, cached issue metadata, and sync records.
- DataStore: small settings, preferences, feature flags, and non-sensitive lightweight values.

Persistence rules:

- Hide Room/DataStore behind repository or storage interfaces.
- Keep domain models independent of Room annotations and Android types.
- Prefer explicit mappers between entities, DTOs, domain models, and UI models.
- Keep storage choices replaceable for a later KMP/CMP port.
- Update saved BOID and label fields atomically. Validate the 16-digit BOID, optional trimmed 40-character label, duplicate values, and missing records before reporting success.
- Re-encrypt edited BOIDs and labels with fresh AES-GCM IVs while preserving record ID, creation timestamp, ordering, and UI selection.
- Cache the public MeroShare DP catalog in Room. Refresh an empty or seven-day-old
  cache, replace it only after a complete successful response, and retain old rows on
  refresh failure.
- Persist verified applicants behind `ApplicantRepository`. Keep DP catalog metadata
  plain, encrypt name, username, password, CRN, and MPIN independently, and preserve
  UUID identity and creation order during edits.

## Security And Sensitive Data

Use direct Android Keystore-backed AES-GCM field encryption for sensitive Android V1 storage.

Sensitive values include:

- MeroShare username/password.
- CRN.
- MPIN.
- BOIDs and demat identifiers when stored with personal account context.
- Tokens, cookies, sessions, and account identifiers.

Security rules:

- Never store credentials or MPIN as plain text.
- Store encrypted values with their ciphertext and per-value IV; keep encryption keys non-exportable in Android Keystore.
- Exclude databases containing encrypted personal data from cloud backup and device transfer.
- Never log credentials, MPIN, BOIDs, tokens, cookies, sessions, names, or account identifiers.
- Do not put real sensitive values in docs, prototypes, sample code, fake data, screenshots, or tests.
- Require AndroidX Biometric for sensitive apply submission confirmation when saved MPIN is used.
- If encryption cannot be implemented safely, do not persist secrets until the implementation is ready.
- Applicant create and edit operations must authenticate with MeroShare and retrieve a
  nonblank `ownDetail.name` before writing. Authorization values are request-scoped and
  must never be stored, exposed through domain APIs, or logged.
- Future portfolio synchronization must authenticate each applicant independently,
  keep authorization in memory for that sync only, and discard it on completion or
  failure.

## KMP And CMP Readiness

The app remains Android-only for now, but future shared code should be protected by boundaries.

KMP/CMP rules:

- Keep domain APIs platform-neutral.
- Do not expose `Context`, `Activity`, `Uri`, `Bundle`, Android resource IDs, biometric classes, or other Android types from domain/common-facing APIs.
- Put Android-specific behavior behind small interfaces: encrypted secrets, biometrics, notifications, intents, connectivity, files, and platform clocks if needed.
- Prefer KMP-friendly libraries where already chosen: Koin, Ktor, Kotlinx Serialization, Kotlinx datetime, Kermit, and Coil.
- Keep Room/DataStore as Android implementation details behind storage interfaces.

Use `expect`/`actual` only for simple compile-time platform differences. Prefer interfaces when implementations need DI, fakes, lifecycle ownership, or runtime selection.

## Supporting Libraries

Standard choices:

- DI: Koin.
- Networking: Ktor Client with OkHttp engine on Android.
- JSON: Kotlinx Serialization.
- Persistence: Room and DataStore.
- Security: direct Android Keystore AES-GCM field encryption.
- Biometric confirmation: AndroidX Biometric.
- Images: Coil when remote/company images are needed.
- Dates/times: Kotlinx datetime for domain/data models.
- Logging: Kermit.

Do not add dependencies just because they are listed here. Add them when the implementation phase needs them.

## Verification

The current project preference is manual verification, not automated tests.

Manual checks should include:

- Build the app after implementation changes.
- Run the app manually on an emulator/device.
- Check the relevant screen against the V1 HTML board.
- Exercise the touched navigation path, bottom sheet, form, or list state manually.

Do not add automated test libraries or test suites unless this decision changes.
