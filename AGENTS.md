# IPO Share Agent Guide

Read this file before changing designs, docs, or Android code in this repo.

## Current State

IPO Share is a Nepal-focused IPO lifecycle app. The V1 product direction covers:

- Dashboard
- Issues
- Results
- Portfolio
- Accounts

The repo is now an Android Jetpack Compose project, but the app implementation is still mostly the default starter screen. The current source of truth for product design is the static HTML board set in:

- `app/src/main/java/com/example/iposhare_v1/design_screens/a. dash_screen.html`
- `app/src/main/java/com/example/iposhare_v1/design_screens/b. issues_screen.html`
- `app/src/main/java/com/example/iposhare_v1/design_screens/c. results_screen.html`
- `app/src/main/java/com/example/iposhare_v1/design_screens/d. portfolio_screen.html`
- `app/src/main/java/com/example/iposhare_v1/design_screens/e. accounts_screen.html`

Do not assume production Android code already exists beyond the Compose starter unless the code has been added after this document.

## Product Direction

IPO Share should provide useful value before MeroShare login:

- Browse active and upcoming IPOs.
- Check IPO results by entering one or more BOIDs/demat accounts.
- Optionally save BOIDs locally for faster result checks.

Authenticated MeroShare flows later support:

- Saved applicant profiles.
- Apply preparation and batch apply review.
- Portfolio holdings, transaction history, application history, allotments, and rejections.
- Dashboard synthesis from Issues, Results, Portfolio, and Accounts state.

The settled bottom navigation direction is:

- Dashboard
- Issues
- Results
- Portfolio
- Accounts

`More` is not a primary destination. Settings, help, notices, and app info should live under Accounts or a secondary settings surface unless future shell work proves otherwise.

## Design Direction

The visual direction is Warm Native: practical, dense, Material 3 Android UI with warm surfaces.

Core tokens from the V1 design boards:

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

Use Material 3 Compose patterns first. Keep financial workflows clear and compact. Ask for sensitive input inside focused sheets or flows, not on broad list screens.

App icons from the design boards must be implemented as reusable Android vector drawable XML files under `app/src/main/res/drawable/` and rendered from Compose with `Icon(painterResource(...))`. Do not redraw these icons with Compose `Canvas`, ad hoc SVG code, or text placeholders. Name generic icons by purpose, for example `ic_search.xml`, `ic_filter.xml`, `ic_refresh.xml`, and reuse them across screens.

## Sensitive Data Rules

MeroShare HAR files and related API captures are sensitive. Before analyzing any future HAR, inspect it for:

- Tokens
- Cookies
- Passwords
- Session IDs
- BOIDs
- Names
- Account identifiers

Use HARs only to understand endpoints, response fields, data shapes, and product capabilities. Do not copy sensitive values into code, docs, prototypes, tests, or examples.

Portfolio and Dashboard must stay grounded in confirmed MeroShare data. Do not invent live market data, profit/loss, daily movement, recommendations, watchlists, or unsupported finance insights without a reliable data source.

## Implementation Guidance

Follow `docs/architecture.md` for app-wide engineering rules and `docs/adr/` for locked architecture decisions.

Project workflow constraints:

- Never write test cases.
- Keep files as short as practical; composable files should generally stay around 100-200 lines or be split.
- Never build from the agent session. The user will build manually.

Atomic implementation protocol:

- Implement exactly one numbered implementation-plan step per agent turn.
- Stop after that step so the user can inspect, build, and commit manually.
- Never combine later steps, even when they are closely related.
- After each step, report changed files, manual checks, and one Conventional Commit message.
- Never commit HAR files or copy captured response values into the repo.

Current locked choices:

- UI: Jetpack Compose with Material 3 and IPO Share Warm Native tokens.
- Navigation: Jetpack Navigation 3 with serializable route keys and separate top-level back stacks.
- State: AndroidX Lifecycle ViewModel with immutable `UiState`.
- DI: Koin.
- Networking: Ktor Client with OkHttp engine on Android.
- JSON: Kotlinx Serialization.
- Persistence: Room and DataStore.
- Security: AndroidX Security Crypto, backed by Android Keystore, plus AndroidX Biometric for sensitive submission gates.
- Images: Coil when image loading is needed.
- Dates/times: Kotlinx datetime.
- Logging: Kermit.
- Verification: manual build/run and manual screen checks for now; do not add automated test dependencies unless the decision changes.

Suggested package direction:

- `data`: repositories, local storage, remote sources, DTOs.
- `domain`: use cases, business models, validation, status mapping.
- `ui`: navigation, screens, reusable components, state holders/ViewModels.

The app is Android-only for V1 in a single `:app` module, but code should keep domain APIs and repository contracts platform-neutral for a future KMP/CMP port.

Start with static Compose screen shells and local fake data that maps directly to the HTML boards. Wire real search, filters, result checking, applicant setup, portfolio sync, and dashboard synthesis incrementally.

## Update Protocol

After meaningful product, design, architecture, or implementation work:

- Update `docs/product-design-plan.md` when scope, screen behavior, or design source of truth changes.
- Update `docs/architecture.md` and `docs/adr/` when architecture decisions change.
- Update `docs/implementation-plan.md` when the implementation sequence or architecture changes.
- Update `docs/repo-map.md` when important files, packages, or docs move.
- Keep documentation concise and point to source files instead of duplicating every prototype detail.
