# IPO Share Comprehensive Codebase Audit Report

**Date:** March 2026 / Turnaround Review  
**Project:** IPO Share (`com.example.iposhare_v1`)  
**Scope:** Full codebase audit covering architecture, completed features, remaining work, security, file health, and agentic workflows.

---

## 1. Executive Summary

IPO Share is a specialized Android application designed for the Nepalese capital market, specifically focusing on the initial public offering (IPO) and corporate issue lifecycle. The application bridges public market data (ShareSansar, capital issue managers, CDSC) and private user portfolios/applications (MeroShare) into a unified, secure mobile experience.

### Core Value Proposition
1. **Pre-Login Utility:** Zero-friction discovery of active/upcoming IPOs, results lookup for arbitrary or locally saved BOIDs (16-digit Demat accounts), and batch result checking across multiple family accounts without requiring credentials.
2. **Post-Login Depth:** Secure, applicant-first MeroShare synchronization providing consolidated multi-account portfolio valuation, share balances, IPO/FPO application histories, progressive allotment detail tracking, and planned batch apply capabilities.

### Current Implementation Status
Across the five primary bottom-navigation destinations (`Dashboard`, `Issues`, `Results`, `Portfolio`, `Accounts`), approximately **65–70% of the complete V1 scope is implemented and repository-backed**:
- **Results:** 100% complete for V1 (States 1–17, batch checking, 3 direct capital adapters, CDSC native captcha fallback).
- **Accounts:** 95% complete for V1 (All 7 board states implemented, Room-backed, Keystore encrypted, MeroShare verified).
- **Portfolio:** 90% complete for V1 (All 20 implementation steps done: Room schema v6, progressive application detail queue, cache-first sync, multi-account aggregation).
- **Issues:** ~30% complete (State 1 catalog browsing and filtering complete; States 2–8 apply flows, review matrices, and submission remaining).
- **Dashboard:** ~50% complete (State 1 pre-login synthesis complete; State 2 logged-in daily home with portfolio trend and event timeline remaining).

---

## 2. Technology Stack & Architectural Standards

| Layer / Concern | Technology Choice | Current Status |
| :--- | :--- | :--- |
| **Language & Tooling** | Kotlin 2.3.21, AGP 9.2.0-rc01, KSP 2.3.9 | Modern, up to date |
| **UI Framework** | Jetpack Compose + Material 3 (Compose BOM 2026.05.01) | Fully reactive, Warm Native tokens |
| **Navigation** | Jetpack Navigation 3 (`navigation3-runtime:1.1.2`, `navigation3-ui`) | Serializable keys, independent tab back stacks |
| **Dependency Injection** | Koin 4.2.2 (`koin-bom`, `koin-android`, `koin-androidx-compose`) | Single appModule, clean interface bindings |
| **Local Persistence** | Room 2.8.4 (Database v6 with manual migrations 1→6) | Robust schema, cache metadata, DAO separation |
| **Networking** | Ktor 3.5.0 (OkHttp engine) + Kotlinx Serialization JSON | Custom TLS chain repair, timeout configs |
| **Security** | Android Keystore AES-GCM 256-bit field cipher | Hardware-backed key, per-record IV, backup excluded |
| **Logging** | Kermit 2.1.0 | Metadata/host-only logging, zero credentials logged |
| **Date / Time** | Kotlinx Datetime 0.8.0 | Nepal timezone & calendar calculations |
| **HTML Parsing** | Jsoup 1.22.2 | Company name extraction from ShareSansar HTML |

---

## 3. Feature-by-Feature Deep Audit

### 3.1 Dashboard (`ui/dashboard`)
- **Design Source of Truth:** `app/src/main/java/com/example/iposhare_v1/design_screens/a. dash_screen.html`
- **Completed Work:**
  - **State 1 (First-install / Pre-login discovery):**
    - `DashboardViewModel` observes shared Room `PublicIssueDao` and `ApplicantDao`.
    - Deterministic hero prioritization:
      1. Nearest-closing open issue (with countdown).
      2. Upcoming issue opening within 3 Nepal calendar days.
      3. Latest published result (regardless of age).
      4. Neutral discovery fallback.
    - Summary strip: Displays live counts for `Open` public issues, `Results` published within the rolling 7-day Nepal calendar window, and verified `Applicants` count.
    - Informational rows for quick overview and hero action routing to `Issues` and `Results`.
    - Stale-while-revalidate freshness policy (2-hour entry threshold, 15-minute reconnect threshold, manual pull cooldown).
- **Remaining Work:**
  - **State 2 (Full daily home for authenticated users):**
    - Dynamic event hero reflecting recent allotments or application submissions (e.g. "Himal Power result published: Allotted in 1 of 2 applicants").
    - Portfolio trend panel: Displays total portfolio value (previous close across holdings), daily value change, and the trend graph derived from `PortfolioDailyValuationEntity` snapshots.
    - Event timeline panel: Rail showing categorized events (`Result`, `Pending`, `Synced`) with monthly grouping.
    - Contextual switching between State 1 (0 applicants saved) and State 2 (≥1 applicant saved).

---

### 3.2 Issues (`ui/issues`)
- **Design Source of Truth:** `app/src/main/java/com/example/iposhare_v1/design_screens/b. issues_screen.html`
- **Completed Work:**
  - **State 1 (Public issue catalog):**
    - Backed by ShareSansar `/existing-issues` remote source and Room database cache.
    - Proper domain status mapping: `-2 → ComingSoon`, `0 → Open`.
    - Filter chips: `All`, `Open`, `Upcoming`.
    - Company and symbol search with integrated top bar.
    - Issue cards rendering symbol, issue type, price, units in compact Nepal notation (K, L, Cr), closing dates with Nepal-calendar relative urgency (`(today)`, `(in N days)`), and issue manager.
    - Offline fallback with cached data and network snackbars.
- **Remaining Work (States 2 through 8):**
  - **State 2 (Apply Requirement Sheet):** Issue detail modal bottom sheet showing company overview, minimum/maximum kitta limits, price per share, applicant readiness check, and "Continue" CTA.
  - **State 3 & 4 (Applicant Handoff):** Smooth redirection to Add Applicant form or DP picker when no applicant exists.
  - **State 5a (Single Applicant Review Matrix):** Form to select applied kitta, choose registered bank account, input/verify CRN, enter 4-digit MPIN, and Biometric prompt gate.
  - **State 5b (Multi-Applicant Batch Apply Review Matrix):** Batch configuration of kitta across multiple family applicants, aggregate cost calculation, and credential validation.
  - **State 6 (Apply Submission & Execution):** Progress dialog/sheet executing authenticated MeroShare apply requests, capturing ASBA charges, receipt numbers, and handling partial failures.
  - **State 7 (Post-Apply State):** Issue list cards updating to reflect "Applied" status badge and direct navigation to application details.

---

### 3.3 Results (`ui/results`)
- **Design Source of Truth:** `app/src/main/java/com/example/iposhare_v1/design_screens/c. results_screen.html`
- **Completed Work:**
  - **States 1–17 (Complete V1 Implementation):**
    - Closed issues catalog mapped from ShareSansar (`1 → Closed`, categorized into `Published`, `Expected soon`, `Pending`).
    - Status filtering, search, and advanced bottom sheet filters (status and issue type).
    - Result checking bottom sheet supporting manual 16-digit BOID entry and multi-select saved BOIDs.
    - Encrypted local saved BOIDs in Room with custom labels, inline editing, and deletion.
    - Multi-account sequential batch checking with progress indicator, cancellation, and summary breakdown.
    - Direct Capital Provider Adapters:
      - **Muktinath Capital:** Offering lookup, conservative audience matching, direct check.
      - **Prabhu Capital:** Company code lookup and allotment check.
      - **Global IME Capital:** Company resolution, POST allotment check, and automated Sectigo TLS intermediate certificate injection for broken server chains.
    - **CDSC Fallback Engine (State 17):**
      - 100% native Compose UI—never displays CDSC web pages.
      - Headless hidden WebView transport using desktop Chrome User Agent.
      - Scoped JavaScript bridge loading base64 PNG captcha, captcha reload, and company resolution.
      - One captcha check per account sequentially with instant native outcome feedback.
- **Remaining Work:**
  - Expansion of direct capital adapters as more HAR captures become available (e.g. NMB Capital, Sanima Capital, Siddhartha Capital, NIMB Ace Capital, NIC Asia Capital).
  - Pre-login result notification / reminder scheduling (considered post-V1).

---

### 3.4 Portfolio (`ui/portfolio`)
- **Design Source of Truth:** `app/src/main/java/com/example/iposhare_v1/design_screens/d. portfolio_screen.html`
- **Completed Work:**
  - **All 20 Implementation Plan Steps Completed:**
    - Pre-login state (State 1) with direct CTA to add MeroShare applicant.
    - Portfolio Home (State 2): Equal-height summary metrics (Previous close value, Application outcomes distribution, Recent activity timeline).
    - Multi-account switching: Supports individual applicant filtering or combined multi-account aggregated view.
    - Nested Holdings screen: Tab navigation, search, sort, filter sheet, and complete table of holdings (scrip, units, LTP, valuation).
    - Nested Applications screen: Tabbed by status (`All`, `Allotted`, `Not Allotted`, `Applied`, `Report`), search, and card view.
    - **Progressive Application Detail Queue (`PortfolioApplicationDetailQueue`):**
      - Background worker prioritizing visible on-screen cards.
      - Maximum 2 concurrent requests, throttled to 20 IDs per authenticated session.
      - Caches details immediately into Room (`PortfolioApplicationEntity`).
      - Permanent caching for terminal states; 15-minute retry for active/pending issues.
    - Cache-first repository synchronization with 15-minute stale check, manual force refresh, and empty HTTP 404 tolerance.
    - Rolling 33-day Nepal calendar activity window combining transaction and application events.
- **Remaining Work:**
  - Feed portfolio valuation daily snapshots (`PortfolioDailyValuationEntity`) into Dashboard State 2.
  - Draw the historical value SVG curve on the Dashboard trend panel.
  - Integration with live NEPSE market data (deferred to future milestone when external API is confirmed).

---

### 3.5 Accounts (`ui/accounts`)
- **Design Source of Truth:** `app/src/main/java/com/example/iposhare_v1/design_screens/e. accounts_screen.html`
- **Completed Work:**
  - **All 7 Board States Implemented & Repository-Backed:**
    - State 1: Empty accounts screen with illustration and Add button.
    - State 2: Full-screen Add Applicant form (DP picker, Username, Password, CRN, 4-digit MPIN).
    - State 3: Searchable Depository Participant (DP) bottom sheet backed by Room-cached public DP catalog.
    - State 4: Single applicant resting card with readiness badge.
    - State 5: Single applicant edit bottom sheet with credential updating.
    - State 6: Multiple applicants resting list.
    - State 7: Multiple applicants edit sheet.
    - **Live Verification on Save/Edit:** Authenticates against MeroShare `/api/meroShare/auth/` and fetches account holder's legal name (`ownDetail.name`) before saving.
    - Hardware-backed AES-GCM field encryption for all sensitive fields.
- **Remaining Work:**
  - Explicit delete confirmation modal sheet / dialog.
  - Secondary surfaces: Settings, Help & FAQ, App Information, and Security Settings.
  - Biometric authentication gate prior to displaying or editing sensitive applicant fields.

---

## 4. Code Quality, File Length & Architectural Health

### 4.1 Positive Architectural Strengths
1. **Clean Layer Separation:** Strict boundary between `data` (DTOs, Room entities, remote sources), `domain` (business models, repository interfaces, validators), and `ui` (ViewModels, Compose screens, UI mappers).
2. **KMP/CMP Port Readiness:** Domain models and repository contracts are platform-neutral, without imports from `android.*`.
3. **Robust Navigation 3 Usage:** Top-level destinations maintain isolated back stacks (`TopLevelBackStack.kt`), ensuring tabs retain scroll and state when toggled.
4. **Security Discipline:** Keystore keys are non-exportable, Room databases are excluded from backup via `backup_rules.xml`, and logging is strictly host-only.

### 4.2 Code Smells & File Length Deviations
Per project rules, composable and class files should ideally stay within **100–200 lines**. Several core files have grown substantially and represent technical debt:

| File Path | Lines | Issue & Refactoring Opportunity |
| :--- | :--- | :--- |
| `ui/results/ResultsViewModel.kt` | **1,119** | Monolithic state holder managing catalog, single check, batch queue, saved BOIDs, and CDSC sessions. Should be split into targeted delegates/use cases. |
| `ui/results/ResultCheckSheet.kt` | **535** | Contains multiple bottom sheet variants and input controls. Can be decomposed into smaller sub-composables. |
| `ui/results/ResultsScreen.kt` | **414** | Mixes route scaffolding, dialog orchestration, and list rendering. |
| `ui/portfolio/PortfolioUiStateMapper.kt` | **387** | Complex mapping logic across holdings, applications, and activity. |
| `ui/portfolio/PortfolioViewModel.kt` | **360** | Manages multi-account sync, queue orchestration, and filtering. |
| `ui/results/SavedAccountsSheetContent.kt`| **354** | Account list rendering, selection logic, and inline editing. |
| `ui/results/CdscFallbackSheet.kt` | **316** | CDSC captcha UI, queue controls, and webview bridge lifecycle. |
| `ui/accounts/AccountsViewModel.kt` | **311** | Add, edit, verify, DP selection, and validation in one file. |

---

## 5. Security, Privacy & Sensitive Data Audit

1. **HAR Captures:**
   - No `.har` files are committed in Git.
   - Directory `app/src/main/java/com/example/iposhare_v1/har files` is empty.
   - `.gitignore` explicitly filters out `*.har`.
2. **Credential Storage:**
   - Passwords, CRNs, MPINs, and BOIDs are never saved as plain text.
   - `AndroidKeystoreApplicantCipher` and `AndroidKeystoreBoidCipher` generate unique 12-byte IVs for every encryption operation using `AES/GCM/NoPadding`.
   - Android Keystore master keys are generated with `PURPOSE_ENCRYPT or PURPOSE_DECRYPT` inside Android's secure hardware.
3. **Network & Logging Hygiene:**
   - Kermit logging level is set to host/URL only. Request bodies, query parameters with BOIDs, passwords, and authorization tokens are strictly omitted from log statements.
   - MeroShare session tokens are request-scoped: generated temporarily in memory during sync/verification and discarded immediately after.

---

## 6. Prioritized Implementation Roadmap

### Phase 1: Dashboard State 2 (Full Daily Home)
- **Objective:** Complete the logged-in experience on Dashboard.
- **Tasks:**
  1. Add `DashboardState` switching in `DashboardViewModel` (PreLogin vs DailyHome based on `ApplicantDao` count).
  2. Implement `PortfolioTrendPanel` with previous close value, change indicator, and historical snapshot data.
  3. Implement `EventTimelinePanel` showing rolling activity events (`Result`, `Pending`, `Synced`).
  4. Implement dynamic `LatestEventCard` tailored to recent allotment results or submitted applications.

### Phase 2: Issues Apply Workflow (States 2–7)
- **Objective:** Enable IPO application through saved MeroShare profiles.
- **Tasks:**
  1. Implement `IssueDetailRequirementSheet` (State 2) with issue parameters and applicant status.
  2. Implement `SingleApplicantApplySheet` (State 5a) with kitta selector, bank picker, CRN, and MPIN input.
  3. Integrate `androidx.biometric:biometric` for biometric confirmation before submission.
  4. Implement `BatchApplyReviewSheet` (State 5b) for simultaneous multi-applicant application.
  5. Implement `ApplySubmissionWorker` & Result Sheet (State 6) executing authenticated MeroShare apply requests.
  6. Update Issues card states to reflect applied status (State 7).

### Phase 3: Architectural Refactoring & File De-bloating
- **Objective:** Bring all files under the 200-line guideline for agentic efficiency.
- **Tasks:**
  1. Decompose `ResultsViewModel.kt` (1,119 lines) into `ResultsCatalogDelegate`, `BatchCheckCoordinator`, and `CdscSessionCoordinator`.
  2. Split `ResultCheckSheet.kt` and `CdscFallbackSheet.kt` into modular components.
  3. Consolidate design screen HTML assets into a dedicated `design_specs/` folder outside the Java/Kotlin source package.

### Phase 4: Additional Capital Result Adapters
- **Objective:** Expand direct captcha-free result checking.
- **Tasks:**
  1. Implement NMB Capital adapter.
  2. Implement Sanima Capital adapter.
  3. Implement Siddhartha Capital adapter.
  4. Implement NIMB Ace / NIC Asia adapters.
