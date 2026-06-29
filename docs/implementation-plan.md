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
- Next foundation checkpoint: continue translating the static HTML boards into Compose
  screen shells. Dashboard and Issues are catalog-backed, Results states 1-17 are
  implemented, Accounts states 1-7 are repository-backed, and Portfolio is connected
  to its confirmed MeroShare cache and refresh flows.
- Dashboard's pre-login shell now reads the shared Room public-issue catalog through
  `DashboardViewModel`; `PortfolioViewModel` now observes saved applicants and the
  Room-backed MeroShare portfolio cache.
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

- Results: states 1-17 are implemented as a local Compose prototype, including search/filter, manual BOID checking, saved BOID selection, batch progress/summary, and CDSC captcha fallback.
- Issues: list/detail navigation, open/upcoming/closed routing, applicant-first apply handoff, multi-issue selection, review matrix, confirmation, progress, and partial-failure result states.
- Accounts: add applicant, DP picker, one/multiple applicant list, edit sheet, missing-detail states, and credential maintenance states.
- Portfolio: pre-login setup, account switching, holdings, applications, transaction history, and stored-snapshot trend display.
- Dashboard: first-install synthesis, logged-in daily synthesis, latest event card, status strip, portfolio trend from stored snapshots, and event timeline.

## Phase 4: Data Integration

Use ShareSansar as the sole V1 public issue catalog. Keep Nepalipaisa as a possible future fallback; merging providers is out of scope.

Map ShareSansar catalog status as follows:

- Status `-2`: `ComingSoon`.
- Status `0`: `Open`.
- Status `1`: `Closed`.
- Open issues remain in the shared catalog but are excluded from Results.
- Coming-soon issues remain in the shared catalog but are excluded from Results.
- Closed issue with `final_date <= today` in Nepal time: `Published`.
- Closed issue with a future `final_date`: `ExpectedSoon`.
- Closed issue without `final_date`: `Pending`.
- Unknown or malformed status: `Unknown`.

Implement the Results data integration in exactly one numbered step per agent turn:

1. Add Koin, Lifecycle Compose, Ktor, Room/KSP, Kotlinx datetime/JSON, Kermit, and Jsoup dependencies. Done.
2. Record the atomic workflow in `AGENTS.md` and this implementation checklist. Done.
3. Add only the Android `INTERNET` permission.
4. Bootstrap the application class and initially empty Koin module.
5. Define platform-neutral public catalog domain models and repository contract.
6. Configure one Ktor `HttpClient` with OkHttp, Kotlinx JSON, timeouts, and metadata-only Kermit logging.
7. Model confirmed ShareSansar `/existing-issues` response fields and pagination metadata.
8. Add the paginated ShareSansar remote source and extract company text from HTML with Jsoup.
9. Map ShareSansar DTOs into normalized domain models using the agreed status rules.
10. Add the Room public-issue cache, DAO, transactional replacement, and refresh metadata.
11. Implement the cache-first catalog repository with complete-response replacement.
12. Register the database, DAO, remote source, mapper, and repository in Koin.
13. Add immutable `ResultsUiState` and a `ResultsViewModel` for catalog state, refresh, search, and filters.
14. Connect cached real issues to a ViewModel-backed Results route while preserving existing visuals.
15. Add Android Keystore AES-GCM BOID encryption and exclude the database from backup/device transfer.
16. Add encrypted saved-BOID Room persistence, validation, duplicate detection, and repository.
17. Move BOID input, saved selection, and persistence into `ResultsViewModel`.
18. Analyze the user-supplied result-check HAR for provider contracts without storing sensitive values. Done; the sanitized findings are recorded below and in ADR 0008.
19. Add the result-check domain foundation: repository contract, request context, outcome models, and an issue-manager alias registry. Done.
20. Implement Muktinath offering resolution with conservative company/audience matching and an unambiguous-match requirement. Done.
21. Implement Muktinath single-result checks and map provider responses and technical failures into domain outcomes. Done.
22. Wire real single checking into `ResultsViewModel`, replacing fake delays/outcomes and requiring confirmation before CDSC fallback. Done.
23. Implement sequential saved-BOID batch checking with cancellation, partial results, and unresolved-account fallback. Done.
24. Add the native Results state-17 CDSC fallback with exclusive sheet presentation, live captcha/reload, result submission, and return to single or batch result sheets. Done.
25. Add the verified Prabhu Capital adapter from the supplied captures. Done.
26. Add the verified Global IME Capital adapter from the supplied capture, including
    its incomplete TLS-chain repair. Done.
27. Add further verified capital adapters one capital per atomic turn after the revised
    Results completion sequence; unsupported providers continue to use CDSC fallback.

Complete the revised Results account and CDSC flow in exactly one numbered step per
agent turn:

1. Add optional encrypted saved-BOID labels, Room migration `2 → 3`, and label-aware
   save, rename, and delete repository operations. Done.
2. Show labels and masked BOIDs throughout Results, add label input, and add rename
   and confirmed-delete controls. Done.
3. Move CDSC account selection and queue state into `ResultsViewModel`. Done.
4. Implement one-captcha-per-account sequential CDSC checks without a combined CDSC
   summary. Done.
5. Finish Results error/source states, reset behavior, and documentation, then resume
   additional capital adapters. Done.

Complete Results UX and refresh hardening in exactly one numbered step per agent turn:

1. Add numeric keyboards and digit filtering for BOID and captcha inputs. Done.
2. Add reusable app-wide modal dimming across content and both system bars. Done.
3. Add validated connectivity monitoring, offline network guards, and buffered snackbar effects. Done.
4. Replace label-only rename with atomic saved-account BOID and label editing. Done.
5. Add cache timestamps, two-hour entry freshness, 15-minute reconnect freshness,
   request coalescing, manual cooldown, stale-cache retention, and delayed empty-cache loading. Done.
6. Add reusable Material 3 `AppPullToRefresh` and wire forced Results refresh. Done.
7. Update architecture, ADR, product, implementation, and repository documentation. Done.

Next Results work resumes step 26: add one verified capital adapter per atomic turn.

Implement the Issues data integration in exactly one numbered step per agent turn:

1. Wire the shared Room-backed public issue catalog into Issues, including
   `-2 → ComingSoon`, open/upcoming filtering and sorting, Nepal-date actions,
   company/symbol search, status chips, header counts, stale-aware refresh,
   offline feedback, loading/error/empty states, and shell search coordination.
   Done.

Implement the pre-login Dashboard data integration in exactly one numbered step per
agent turn:

1. Replace Dashboard fake data with a Room-backed `DashboardViewModel`; add open and
   seven-day Nepal-calendar result counts, deterministic open/imminent/result hero
   priority, stale-aware entry/reconnect/manual refresh, offline snackbar feedback,
   explicit hero navigation to Issues and Results, and informational non-clickable
   summary/feature rows. Applicant persistence now supplies the MeroShare count. Done.
2. Prioritize nearest-closing open issues, then issues opening within three Nepal
   calendar days, then the latest published result for Dashboard hero content. Done.

Implement the Accounts board states in exactly one numbered step per agent turn before
adding persistence, repositories, or a ViewModel:

1. Preserve the existing empty Accounts state and add the full-screen state 2 applicant
   setup form, including Add entry points, Back handling, bottom-bar coordination,
   exact Login/Apply field grouping, and the fixed save action area. Done.
2. Add state 3, the tall searchable DP picker sheet with static participant rows,
   local selection, scrim dismissal, Back handling, and system-bar dimming. Done.
3. Add state 4, the one-applicant resting list. Done.
4. Add state 5, the one-applicant Ready edit sheet. Done.
5. Add state 6, the multiple-applicant resting list. Done.
6. Add state 7, the multiple-applicant Update edit sheet. Done.
7. Replace local prototype state with applicant persistence, repository contracts,
   immutable `AccountsUiState`, and `AccountsViewModel` wiring. Done. Saves now
   authenticate with MeroShare, retrieve `ownDetail.name`, encrypt applicant fields,
   use the cached public DP catalog, and feed saved applicant counts into Dashboard.

Implement the finalized Portfolio boards in exactly one numbered step per agent turn:

1. Record the atomic Portfolio checklist, align stale Accounts documentation, and add
   Portfolio UI models and immutable state contracts for accounts, supported values,
   holdings, applications, activity, filters, and nested destinations. Done.
2. Preserve the pre-login state and implement the static Portfolio home with synthetic
   board data, account switching, summary metrics, overview sections, and refresh UI.
   Done.
3. Add the nested Applications screen, tab navigation, Back handling, and bottom-bar
   coordination. Done.
4. Add the nested Holdings screen, tab navigation, Back handling, and bottom-bar
   coordination. Done.
5. Add Applications and Holdings filter sheets with account/status/sort selection,
   reset/apply/cancel behavior, scrim dismissal, and system Back handling. Done.
6. Replace prototype state with `PortfolioViewModel`, immutable `PortfolioUiState`,
   saved-applicant observation, and deterministic local filtering/account aggregation.
   Done.
7. Analyze sanitized MeroShare captures and record only confirmed portfolio endpoints,
   request fields, response shapes, and session constraints. Done. The initial capture
   confirmed only authentication/profile/bootstrap behavior; the updated capture adds
   all Portfolio V1 contracts recorded in ADR 0010.
8. Update ADR 0010 with the confirmed portfolio contracts, ignore `*.har`, and remove
   the sensitive capture from the source tree. Done.
9. Add domain portfolio models, refresh policy/results, and `PortfolioRepository`.
   Done.
10. Refactor authentication into a request-scoped internal session provider; reuse it
    for applicant verification without exposing or persisting secrets. Done.
11. Implement paginated `myPortfolio`, `myShare`, and `myTransaction` DTOs and remote
    sources. Done.
12. Implement current/migrated application summary and source-specific detail remote
    sources. Done.
13. Add Room version 5 migration, DAOs, and entities for holdings, transactions,
    applications, sync metadata, and daily valuation snapshots. Done.
14. Implement cache-first repository synchronization: sequential applicants,
    per-dataset replacement, partial-failure preservation, 15-minute stale refresh,
    manual force refresh, and 90-day daily snapshot retention. Done.
15. Register repository dependencies and replace synthetic `PortfolioViewModel`
    generation with cached repository state and per-account sync status. Done.
16. Connect real Portfolio home and Holdings data, including combined-account
    aggregation, no-cache/loading/offline/error states, last-sync disclosure, and
    refresh. Done.
17. Connect application summaries and visible-card detail loading with placeholders,
    row-level retry, cached details, account labels, and conservative status mapping.
    Done.
18. Connect transaction/application activity, remove synthetic production data and
    “Sample data” labeling, and update all continuity documentation. Done.
19. Align the nested Applications and Holdings screens with the finalized Portfolio
    HTML boards, including tabs, cards, summary movement, table structure, spacing,
    shapes, and typography while retaining only confirmed portfolio data. Done.
20. Replace per-card application-detail authentication/jobs with a Room-first,
    lifecycle-bound progressive queue: one account and at most 20 IDs per session,
    two concurrent detail requests, visible-card priority, bounded automatic retry
    and reauthentication, durable per-detail writes, status-aware freshness, Room
    version 6 migration, and screen-level authentication failure. Done.

### Confirmed Result-Check Contracts

The supplied captures were inspected only for endpoint behavior, response shape, and provider constraints. Captured BOIDs, tokens, captcha identifiers, cookies, and response values must not be copied into the repository.

Muktinath Capital:

- Recognize normalized aliases for `Muktinath Capital Limited`.
- Load available offerings with `GET /frontapi/en/ipo-allotment`.
- Resolve an offering conservatively from company name, audience, symbol, and ShareSansar announcement metadata.
- Normalize punctuation, `Color`/`Colour`, and legal suffixes when comparing company names.
- Treat symbols only as supporting evidence because provider and ShareSansar symbols may differ.
- Require exactly one credible offering match. Ambiguous or absent matches are unavailable for direct checking and should offer CDSC fallback.
- Check a validated 16-digit BOID with `GET /frontapi/en/ipo-allotment/filter`, passing `companyId` and the BOID as query parameters.
- Map `data.allotted` to allotted/not-allotted outcomes and read optional `allotment_detail.alloted_kitta` as allotted quantity.
- Treat validation failures, malformed JSON, timeouts, and provider outages as technical failures rather than allotment outcomes.

Prabhu Capital:

- Recognize normalized aliases for `Prabhu Capital Limited`.
- Load available company codes with `GET /adminapi/v1/public/ipo-allotment-company`.
- Resolve one company code conservatively from company-name similarity, issue audience, and symbol support.
- Require one credible company-code match before sending a BOID.
- Check a validated 16-digit BOID with `GET /adminapi/v1/public/ipo-allotment`, passing `companyCode` and `boid` as query parameters.
- Map one matching allotment row and its positive `qty` to an allotted outcome.
- Map an empty allotment list to not found. The provider does not prove a not-allotted outcome.
- Treat mismatched rows, duplicate rows, invalid quantities, malformed JSON, timeouts, and provider outages as technical failures.

Global IME Capital:

- Recognize normalized aliases for `Global IME Capital Limited`, including `Global I.M.E.` punctuation variants.
- Load available companies with `GET /api/v1/public/companies`, passing `type=share-allotment-check`.
- Resolve one company ID conservatively from company-name similarity, issue audience, and symbol support.
- Normalize provider spelling variants such as `pains`/`panits` to `paints`, and allow close word matches for minor company-name typos.
- Use the verified public Sarvottam Paints company IDs as a narrow fallback if the company-list request fails before checking.
- Check a validated 16-digit BOID with `POST /api/v1/public/share-allotment-check`, sending JSON fields `company_id` and `boid`.
- Map one matching response row and positive `allotted_kitta` to an allotted outcome.
- Map one matching response row with empty or non-positive `allotted_kitta` to a not-allotted outcome.
- Map captured BOID-not-matched responses to not allotted.
- Repair Global IME's incomplete TLS chain by appending the verified Sectigo Public
  Server Authentication CA DV R36 intermediate before normal Android trust validation.
- Treat mismatched rows, duplicate rows, malformed JSON, timeouts, and provider outages as technical failures.

CDSC:

- The three supplied CDSC captures describe the same contract.
- The supplied contract returns a base64 PNG captcha, captcha identifier, company list, and captcha-backed result response.
- State 17 is native UI only: saved/manual account selection, captcha entry, provider captcha image, and reload. Do not show CDSC website UI.
- Use the proven IPOManagerz hidden-WebView transport: load the CDSC origin with its desktop Chrome user agent, send same-origin requests with included credentials, and return sanitized response envelopes through a narrowly scoped JavaScript bridge.
- Generate a captcha UUID before the first reload request and resolve one CDSC company-share entry inside the same captcha script using symbol, audience, and normalized company name.
- Check one queued account per captcha, show its outcome immediately, and never create a combined CDSC summary.
- Keep captcha identifiers, image data, entered captcha text, and result responses in memory only.

Provider selection and privacy:

- Capital-specific adapters own aliases, offering lookup, DTOs, matching rules, and result mapping.
- Select an adapter from normalized issue-manager aliases.
- Repository requests carry issue ID, company, symbol, announcement URL, issue manager, and BOID.
- Save a newly entered BOID only after a valid provider response.
- Keep existing host-only Ktor logging; never log complete URLs, query parameters, BOIDs, provider bodies, captcha data, cookies, or result history.
- Never persist provider session state, captcha state, or result-check history.

Repository and security constraints:

- Keep remote DTOs inside the data package and expose repositories through domain contracts.
- Replace cached catalog records only after every required page succeeds; retain old cache on failure.
- Render cached catalog data immediately and refresh it with the documented two-hour
  entry and 15-minute reconnect thresholds.
- Coalesce refresh requests; pull-to-refresh forces a request after a short cooldown.
- Conditional `ETag` or `Last-Modified` validation remains future work until stable
  ShareSansar response headers are verified.
- Never log bodies, credentials, authorization values, cookies, BOIDs, captcha values, or encrypted payloads.
- Never persist captcha text, provider session state, or result-check history.
- Keep Portfolio limited to confirmed MeroShare fields unless a reliable external data source is added.

## Manual Verification

The current project preference is no automated testing. Verify implementation by manually building, running, and checking touched screens/flows against the V1 HTML boards.

## Open Decisions

- Contracts, throttling, and captcha behavior for capital providers other than Muktinath.
- Whether ShareSansar provides stable `ETag` or `Last-Modified` validators suitable
  for conditional catalog requests.
- Portfolio sync cadence and stored snapshot schema.
- Whether settings/help live directly under Accounts or behind a separate secondary route.
