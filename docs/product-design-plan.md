# IPO Share Product Design Plan

## Project Goal

IPO Share is a Nepal-focused finance app for the full IPO lifecycle:

- Discover active and upcoming IPOs and other public issues.
- Apply through saved MeroShare applicant profiles when authenticated flows are ready.
- Check IPO results for multiple saved BOID/demat accounts at once.
- Track portfolio holdings, application history, allotments, and rejections.
- Use the finalized Dashboard/Home screen to synthesize urgent next actions, readiness, portfolio movement from stored sync snapshots, and recent IPO lifecycle activity.

The completed design work started with the `Results` tab: a closed-issues list where users can quickly see which results are published, expected soon, or still pending, then check one or many accounts. The broader app now has working design sources for `Issues` discovery/apply direction, an applicant-first `Accounts` area for saved MeroShare profiles, and a HAR-grounded `Portfolio` area with nested Applications.

The product direction is now a full IPO lifecycle app. `Dashboard`, `Issues`, `Results`, `Portfolio`, and `Accounts` have V1 finalized boards in `app/src/main/java/com/example/iposhare_v1/design_screens/`.

## Product Strategy

IPO Share should provide useful value before asking for MeroShare credentials. Before login, users can:

- Check IPO results by entering one or more BOIDs/demat accounts.
- Optionally save BOIDs locally for faster future result checks.
- Browse active IPOs and upcoming IPOs.
- Inspect enough issue detail to decide whether an offering is relevant.

Top-level app areas:

- `Dashboard`: first-install discovery and logged-in daily activity synthesis.
- `Issues`: active and upcoming IPOs and the entry point for future apply flows.
- `Results`: closed issues and result checking.
- `Portfolio`: HAR-grounded holdings, transactions, and applications.
- `Accounts`: saved MeroShare applicants, account readiness, credential maintenance, and secondary settings/help entry points.

`More` should not be treated as a primary bottom-navigation destination.

## Source Of Truth

Canonical V1 screen handoff files:

- `app/src/main/java/com/example/iposhare_v1/design_screens/a. dash_screen.html`
- `app/src/main/java/com/example/iposhare_v1/design_screens/b. issues_screen.html`
- `app/src/main/java/com/example/iposhare_v1/design_screens/c. results_screen.html`
- `app/src/main/java/com/example/iposhare_v1/design_screens/d. portfolio_screen.html`
- `app/src/main/java/com/example/iposhare_v1/design_screens/e. accounts_screen.html`

The app now contains an implemented Results vertical slice plus early shells for the other destinations. The HTML boards remain design handoff artifacts and should continue guiding Compose screen contracts, state models, and reusable components.

## Design Direction

The direction is Warm Native: practical, dense, and clear like native mobile finance and booking flows, softened with warm surfaces. The app should feel useful before it feels expressive.

Design principles:

- Keep main lists clean and scan-friendly.
- Prefer native Material 3 patterns over custom novelty.
- Ask for sensitive input only inside focused sheets or flows.
- Use status color sparingly and consistently.
- Preserve list position, filters, and relevant state when returning from sheets.
- Use personality later for success and empty states, not for the core financial workflow.

Core visual tokens:

- Background: warm ivory `#FBF8F1`.
- Primary surface: `#FFFBF5`.
- Secondary surface: `#F3EEE4`.
- Primary: deep sage teal `#006B5E`.
- Primary container: muted teal `#99C1C4`.
- Warning/expected soon: amber `#8A5F00`.
- Success/published: green `#0B6B3A`.
- Outline: `#D5CFC5`.
- Text: near-black warm neutral `#211F1A`.
- Muted text: `#6E685F`.
- Typography: Android Material 3 defaults.
- Shapes: 16dp cards, pill chips/buttons, rounded modal bottom sheets.

## Screen Architecture

Settled bottom navigation:

- `Dashboard`
- `Issues`
- `Results`
- `Portfolio`
- `Accounts`

### Dashboard

Dashboard/Home is the finalized synthesis screen for V1. It has two canonical states:

- First install: latest event hero, compact status strip, Issues/Results entry points, and MeroShare guidance.
- Logged-in daily home: latest-event card, open/results/applicants strip, portfolio trend from stored sync snapshots, and event timeline.

The current pre-login Dashboard is backed by the shared Room public-issue catalog:

- Cached catalog content renders immediately and follows the same two-hour entry,
  15-minute reconnect, forced-refresh, connectivity, and snackbar behavior as Issues
  and Results.
- `Open` counts open public issues. `Results` counts published results dated today
  or within the previous six Nepal calendar dates. `Applicants` shows the Room-backed
  count of verified saved applicants.
- Hero priority is the open issue with the nearest closing date, then the nearest
  upcoming issue opening within three Nepal calendar days, then the latest published
  result regardless of age, then a neutral discovery fallback.
- Only the two hero actions and top-right refresh are interactive. Summary metrics
  and the Issues, Results, and Add MeroShare rows are informational; Add MeroShare
  shows the current saved-applicant count.
- Hero actions switch to the Issues or Results top-level destination. The bottom bar
  remains the only general navigation surface.

Dashboard must not imply live market data, profit/loss, recommendations, watchlists, or unsupported finance insights.

### Issues

Issues supports active/upcoming IPO discovery and saved-applicant apply preparation.

Current direction:

- The list is backed by the shared Room public-issue catalog and displays only
  ShareSansar `Open` and `ComingSoon` records.
- Cached issues appear immediately; entry, reconnect, and pull-to-refresh follow
  the same stale-aware policy as Results.
- `All`, `Open`, and `Upcoming` chips plus company-or-symbol search filter the
  visible catalog. Header counts come from the open/upcoming catalog.
- Open issues show `Apply now`. Upcoming issues show a Nepal-calendar day count
  only when the opening date is in the future; otherwise they show `Apply soon`.
- Open closing dates include Nepal-calendar urgency such as `(today)`,
  `(in 1 day)`, or `(in N days)`. Missing confirmed card values use an em dash.
- Cards use confirmed symbol, issue type, price, units, relevant date, and issue
  manager data without inventing an audience label.
- Unit counts use compact Nepal-market notation: `K` below one lakh, `L` below
  one crore, and `Cr` from one crore upward, truncated to at most two decimals.
- Issue cards route to detail.
- Upcoming issues do not expose reminder CTAs.
- Open issue details use `Apply`.
- Closed issues route toward Results when surfaced.
- Captcha, BOID entry, saved accounts, and batch checking stay out of the main list and appear only in focused bottom-sheet flows.

Apply direction is saved-applicant-first. Tapping `Apply` routes into applicant setup when no applicants are saved, or into applicant and issue selection when profiles exist.

### Results

Results is complete for V1. It uses:

- Compact closed-issue list cards.
- Status chips: `All`, `Published`, `Expected soon`, `Pending`.
- Search and an advanced filter sheet for status and issue type.
- Published card actions that open result checking.
- BOID/demat entry in a focused bottom sheet.
- Optional saved BOIDs for faster future checks, with optional local labels.
- Saved BOIDs display a label above the masked number and can be edited atomically
  (BOID and label) or deleted with confirmation inside Results.
- Multiple saved accounts selected by default for batch checking.
- Cached issues remain available offline. Result checking requires validated internet
  and gives snackbar feedback without opening the checker when offline.
- Results uses stale-while-revalidate: cached content appears immediately, automatic
  refresh respects freshness thresholds, and pull-to-refresh forces an update while
  leaving cached content usable.
- Focused Results overlays dim content and both system bars until the final modal closes.

Supported result-check states include validating, checking, allotted, not allotted, unavailable, not found, retry/error, and captcha-required fallback.

Direct checking uses only verified issue-manager adapters. Muktinath Capital, Prabhu Capital, and Global IME Capital are confirmed captcha-free providers. Unsupported providers, ambiguous offering matches, and technical failures may offer a CDSC captcha fallback.

The CDSC fallback follows Results board state 17 and never displays CDSC website UI. Opening it replaces the active result sheet rather than stacking over it. Before captcha loading, users choose from saved accounts and an optional manually entered BOID; fallback-triggering accounts are preselected, and starting the flow snapshots the chosen accounts in saved-account order. CDSC then checks exactly one account per captcha, shows that account's native result immediately, and uses `Check next account` to create a fresh captcha session. The final account uses `Done` and closes the result checker without creating a combined CDSC summary. Captcha identifiers, images, and entered text are ephemeral and must not be persisted or logged.

Automatic outcomes identify the issue manager as their source; captcha-backed outcomes identify `Official CDSC`. Retry and captcha reload preserve the selected queue. Empty saved-account, deleted selection, unavailable company match, timeout, malformed response, and provider-unavailable states remain explicit.

### Portfolio

Portfolio V1 is HAR-grounded and should stay limited to confirmed MeroShare holdings, share balance, transaction, and application-history data.

Portfolio V1 supports:

- Pre-login setup state with no portfolio data and a compact prompt to add a MeroShare applicant.
- Multi-account switching and combined view.
- Previous-close and last-transaction-value totals from MeroShare fields.
- Holdings with balance and share breakdowns.
- Recent transaction history.
- Active and migrated IPO/FPO application history.
- Analytics based only on confirmed holdings, transaction, and application-history data.

Portfolio V1 does not support profit/loss, daily change, live movement, recommendations, watchlists, or external analytics without a future reliable data source.

Portfolio home has no three-way Overview/Holdings/Applications switcher. Its three
summary cards are equal-height and informational. The Holdings action on Value
concentration and Apps action on Application outcomes open the corresponding nested
screens. Application outcomes use a stacked distribution with count cards, the
application timeline uses a connected status rail with outcome badges, and Recent
activity lists recent application summaries below its calendar grid.

The Compose home and Holdings screens now render repository-backed MeroShare values,
including combined-account aggregation, account filtering, oldest-relevant last-sync
disclosure, pull/toolbar refresh, and cache-preserving offline or partial-failure
states. Synthetic records are preview-only. Applications render cached summaries
immediately, then fill missing or stale detail progressively while the nested screen
is open. Visible cards move ahead of background rows; queued, loading, retrying, and
unavailable states remain inline without manual row retry. Successful detail remains
available offline, while account authentication failure is disclosed at screen level.

### Accounts

Accounts is applicant-first. It includes:

- Empty setup state.
- Add applicant flow.
- Searchable depository participant selection.
- MeroShare ID/username.
- Password.
- CRN.
- 4-digit MPIN.
- One/multiple applicant lists.
- Applicant edit bottom sheets.

The Compose implementation covers all seven Accounts board states with
`AccountsViewModel` and repository wiring. Add and edit operations validate locally,
authenticate with MeroShare, retrieve the account-holder name, encrypt applicant
fields, and persist them in Room. The searchable DP picker uses the cached public
catalog, and saved applicant counts feed Dashboard. Authorization remains
request-scoped and is not persisted as an app login session.

Saved BOIDs are useful for result checks, but they are secondary and should be created and selected from Results flows rather than shown as a primary Accounts home section.

## MeroShare Data And HAR Handling

MeroShare login is not required for the first useful pre-login experience, but authenticated MeroShare data is central to Portfolio and Dashboard synthesis.

Treat HARs as sensitive. Before future HAR analysis, inspect for tokens, cookies, passwords, session IDs, BOIDs, names, and account identifiers.

Use HAR files only to understand available endpoints, response fields, data shapes, and product possibilities. Do not copy sensitive values into docs or prototypes.

The updated MeroShare capture confirms authentication, profile lookup, portfolio
valuation, share balances, transactions, and current/migrated application reports.
The production Portfolio flow is repository-backed end to end. Preview fixtures stay
isolated to Compose previews; production subtitles no longer label data as samples.
Home activity combines confirmed transaction timestamps with applied dates from
cached application detail in a rolling Nepal-calendar window.

Current prices, daily value change, percentage change, recommendations, and broader insights should be designed only when supported by reliable data sources.

## Current State

- The repo is an Android/Compose project.
- Results has a ViewModel-backed Compose implementation with Room catalog caching,
  encrypted saved BOIDs, verified capital adapters, CDSC fallback, connectivity guards,
  account editing, and stale-aware refresh.
- Issues has a ViewModel-backed open/upcoming catalog using the same Room cache,
  refresh policies, connectivity feedback, search, and status filtering.
- Dashboard has a ViewModel-backed pre-login synthesis of the shared Room catalog,
  with seven-day result counts, prioritized hero content, and focused hero navigation.
- HTML/CSS prototypes are the current design artifacts.
- The canonical finalized V1 screen handoff folder is `app/src/main/java/com/example/iposhare_v1/design_screens/`.
- IPO Share's product scope covers V1 `Dashboard`, `Issues`, `Results`, `Portfolio`, and `Accounts`.
- Top-level navigation is settled as `Dashboard`, `Issues`, `Results`, `Portfolio`, `Accounts`.
- Reminder/subscribed notification work is out of current app scope.
- Closed issues should not become a first-class Issues list scope; if search or filters surface one, route the user to Results.

## Next Steps

Recommended implementation targets:

1. Translate static HTML boards into Compose screen contracts, state models, and navigation destinations.
2. Define saved applicant, portfolio snapshot, and logged-in dashboard timeline UI models.
3. Implement static Compose shells first.
4. Wire search/filter, result-check, applicant setup, portfolio sync, and dashboard synthesis flows incrementally.

Future refinements:

- Backend/API integration details.
- Conditional catalog requests if ShareSansar is verified to expose stable `ETag` or
  `Last-Modified` headers.
- Additional verified capital result adapters and provider-specific edge cases.
- Portfolio trend persistence.
- Production security decisions for stored MeroShare credentials and MPIN.
- Accounts edge states such as delete confirmation, failed credential update, locked account, and add-another success return.
