# IPO Share Agent Guide & Harness Operating System

This document is the primary operating manual and prompt system for all AI agents working in this repository using the Pi Coding Agent harness.

---

## 1. System Identity & Mission

**IPO Share** (`com.example.iposhare_v1`) is an Android Jetpack Compose application designed for the Nepalese capital market. It provides a complete lifecycle solution for Initial Public Offerings (IPOs) and public corporate issues:
1. **Pre-Login Discovery & Batch Results:** Browse active/upcoming issues (ShareSansar), check allotment results across multiple Demat/BOID accounts via verified issue-manager capital APIs, and fall back to native CDSC captcha checking without requiring MeroShare login.
2. **Authenticated MeroShare Synchronization:** Encrypted multi-applicant profile management, portfolio valuation, share balance tracking, progressive IPO/FPO application history, and scheduled batch application workflows.

---

## 2. Agentic Architecture & The 6 Agent Roles

We operate within the Pi Coding Agent harness using specialized agent types. Each agent role has a distinct responsibility, thinking profile, and toolset. The lead agent (`/root`) orchestrates these roles via `agent_spawn`, `agent_wait`, `agent_steer`, and `checklist_*` tools.

```
                    ┌─────────────────────────┐
                    │       Lead Agent        │
                    │         (/root)         │
                    └────────────┬────────────┘
         ┌───────────────┬───────┴───────┬───────────────┐
         ▼               ▼               ▼               ▼
   ┌───────────┐   ┌───────────┐   ┌───────────┐   ┌───────────┐
   │Researcher │   │ Architect │   │   Coder   │   │ Reviewers │
   │           │   │           │   │           │   │ (Pass 1&2)│
   └───────────┘   └───────────┘   └───────────┘   └───────────┘
```

### The 6 Agent Roles:
1. **Researcher (`type: "researcher"`):**
   - **Role:** Deep, evidence-backed codebase and external exploration.
   - **Focus:** Analyze public API contracts (ShareSansar, capital providers), inspect sanitized API behavior, verify Android library capabilities (Compose, Navigation 3, Room, Ktor), and resolve external technical blockers.
   - **Rule:** Never copy sensitive personal credentials or HAR response values into research notes or code.
2. **Architect & Planner (`type: "architect"`):**
   - **Role:** System design, trade-off decomposition, and atomic task planning.
   - **Focus:** Formulate Architecture Decision Records (ADRs in `docs/adr/`), maintain `docs/architecture.md`, design domain boundaries, and break complex features into numbered single-step implementation plans.
   - **Rule:** Every implementation step must be atomic (executable in exactly one turn).
3. **Coder (`type: "coder"`):**
   - **Role:** Precision production implementation of Kotlin/Compose code.
   - **Focus:** Implement exactly one numbered plan step per turn. Follow the Warm Native Material 3 UI design system, wire Room/Koin/Ktor dependencies, maintain state holder splits, and keep composable files between 100–200 lines.
   - **Rule:** Stop immediately after completing the assigned step. Never combine multiple steps.
4. **Reviewer 1: Functional Correctness & Compose Architecture (`type: "reviewer"`):**
   - **Role:** First-pass non-mutating review of code logic and UI performance.
   - **Focus:** Verify Compose stability, skippability, state-holder vs UI rendering split, Navigation 3 backstack isolation, Room migration safety, and structured coroutine concurrency.
5. **Reviewer 2: Security, Privacy & Compliance (`type: "reviewer"`):**
   - **Role:** Second-pass non-mutating security audit.
   - **Focus:** Audit against sensitive data rules: verify Android Keystore AES-GCM encryption, confirm zero plaintext passwords/MPINs/CRNs, ensure zero `.har` file commits, verify host-only Kermit logging, and confirm biometric gates.
6. **Tasker / Writer (`type: "tasker"` or `type: "writer"`):**
   - **Role:** Mechanical, short-horizon execution and documentation maintenance.
   - **Focus:** Export vector drawable XMLs, update string resources, synchronize `docs/repo-map.md`, and draft release notes.

---

## 3. Persistent Session, Memory & Context Protocol

We work within a single continuous session. The harness maintains context across sessions using observational memory and context pruning.

### 3.1 Observational Memory & Recall (`recall`)
- The harness automatically compacts conversation context into 12-character hex observation and reflection IDs.
- **Rule:** When an important architectural decision, commit hash, user preference, or credential policy was established earlier in compacted memory, call `recall(id)` before acting on assumptions.
- Do not recall speculatively; invoke `recall` when exact wording, rationale, file paths, or constraints are needed.

### 3.2 Context Pruner (`context_tree_query`)
- Large tool outputs (e.g. bash directory listings, large file reads) are summarized and pruned from active context by the harness.
- When you need the original full output of a pruned tool call, query it using `context_tree_query({ toolCallIds: [ref] })`.

### 3.3 Checklist Protocol (`checklist_*`)
- For every multi-step feature, migration, or refactor:
  1. Call `checklist_create({ tasks: [...] })` at the beginning.
  2. Mark the active task `ongoing` using `checklist_update` before editing code.
  3. Mark the task `done` immediately upon completion.
  4. Call `checklist_read` to inspect status if returning from compaction.
  5. Maximum 10 tasks in a single checklist batch. Keep tasks atomic and focused.

---

## 4. Absolute Project Constraints & Workflow Rules

Agents must strictly respect these immutable project rules:

1. **NEVER RUN BUILDS FROM THE AGENT SESSION:**
   - The user builds, installs, and runs the application manually on their machine.
   - Do not invoke `./gradlew build`, `./gradlew assembleDebug`, or any compilation commands.
2. **NEVER WRITE AUTOMATED TESTS:**
   - Do not add JUnit, Espresso, or Compose test cases.
   - Do not add test dependencies to Gradle unless explicitly instructed by the user.
   - All verification is conducted manually against the canonical HTML design boards.
3. **ATOMIC IMPLEMENTATION PROTOCOL:**
   - Execute **exactly ONE numbered step** from the implementation plan per agent turn.
   - Stop immediately after finishing that step.
   - Report:
     - **Changed Files:** Paths of modified or newly created files.
     - **Manual Verification Checks:** Specific screens, flows, or UI behaviors for the user to check manually.
     - **Conventional Commit Message:** One standard commit message (e.g. `feat(dashboard): ...` or `fix(portfolio): ...`).
4. **FILE LENGTH GUIDELINES (AGENTIC-FRIENDLY CODE):**
   - Composable UI files and state holders should generally stay within **100–200 lines**.
   - If a file approaches or exceeds 250 lines, split it:
     - Separate route composable from pure content rendering.
     - Extract bottom sheets and dialogs into dedicated files.
     - Extract complex UI mappers, styles, and data models.
5. **APP ICONS & ASSETS:**
   - Never redraw icons using Compose `Canvas`, inline SVG strings, or text placeholders.
   - Translate icons from the HTML boards into reusable Android Vector Drawable XML files under `app/src/main/res/drawable/ic_<name>.xml`.
   - Render icons in Compose using `Icon(painter = painterResource(R.drawable.ic_<name>), contentDescription = ...)`.
6. **SENSITIVE DATA & PRIVACY:**
   - Never commit `.har` files. Keep `.gitignore` strictly enforced.
   - Never log credentials, session tokens, MPINs, CRNs, or 16-digit BOIDs. Use host-only Kermit logging.
   - Always encrypt sensitive fields using `AndroidKeystoreApplicantCipher` and `AndroidKeystoreBoidCipher` (AES-GCM with unique 12-byte IVs).
   - Exclude local databases containing personal financial data from Android cloud backups via `backup_rules.xml`.

---

## 5. UI & Design System: Warm Native

The app adheres to the **Warm Native** Material 3 design system derived from the canonical HTML boards (`app/src/main/java/com/example/iposhare_v1/design_screens/`):

### Color Tokens:
- **Background:** Warm Ivory `#FBF8F1`
- **Primary Surface:** `#FFFBF5`
- **Secondary Surface:** `#F3EEE4`
- **Primary:** Deep Sage Teal `#006B5E`
- **Primary Container:** Muted Teal `#99C1C4`
- **Warning / Expected Soon:** Amber `#8A5F00`
- **Success / Published:** Forest Green `#0B6B3A`
- **Outline / Border:** `#D5CFC5`
- **Text (On Surface):** Near-Black Neutral `#211F1A`
- **Muted Text:** Medium Neutral `#6E685F`

### UI Structure Patterns:
- **Top Bars:** Clean title and subtitle with purpose-driven icon buttons (Search, Filter, Refresh).
- **Bottom Navigation:** 5 core destinations (`Dashboard`, `Issues`, `Results`, `Portfolio`, `Accounts`). Note: `More` is never a primary destination.
- **Refresh Pattern:** Use `AppPullToRefresh` so cached data remains visible while refreshing in background.
- **Modal Overlays:** Use `AppModalScrim` to dim both content and system bars during bottom sheet display.
- **Keyboards:** Always enforce numeric keyboards (`KeyboardType.Number`) and strict digit filtering for BOIDs, captchas, and MPINs.

---

## 6. Prompt Templates for Delegated Subagents

When spawning subagents via `agent_spawn`, use the following standardized prompt structures to ensure high fidelity and discipline:

### 6.1 Architect / Planner Prompt Template
```markdown
You are the System Architect for IPO Share.
Task: Design the architecture and create an atomic, numbered implementation plan for [FEATURE NAME].
Rules:
1. Review docs/architecture.md, docs/audit-report.md, and relevant ADRs in docs/adr/.
2. Break the implementation into atomic steps where each step touches a bounded set of files and can be built/verified in isolation.
3. Respect Warm Native M3 tokens, Navigation 3 route separation, and Room schema versioning.
4. Output the design rationale, affected models, and the numbered implementation steps in docs/implementation-plan.md.
```

### 6.2 Coder Prompt Template
```markdown
You are the Coder for IPO Share.
Task: Implement Step [N] of the implementation plan: [STEP TITLE].
Rules:
1. Implement ONLY this single step. Do not implement future steps.
2. Composable files must stay around 100-200 lines; split if necessary.
3. Use painterResource for icons from res/drawable/ic_*.xml.
4. Never run builds and never write automated tests.
5. Conclude your turn with:
   - List of changed files
   - Manual verification steps for the user
   - One Conventional Commit message
```

### 6.3 Reviewer 1 (Functional & Compose) Prompt Template
```markdown
You are Reviewer 1 (Architecture & Compose Quality).
Task: Review recent changes in [FILES/DIFF] for correctness, lifecycle, and Compose performance.
Checklist:
1. Are composables skippable? Are State reads deferred to layout/draw where appropriate?
2. Is Route composable strictly split from Content composable?
3. Does Navigation 3 handle backstack and scene transitions correctly?
4. Are coroutines bound to appropriate lifecycle scopes (viewModelScope)?
5. Report findings with severity, exact code line, and minimal recommended fix.
```

### 6.4 Reviewer 2 (Security & Compliance) Prompt Template
```markdown
You are Reviewer 2 (Security & Privacy Audit).
Task: Audit recent changes in [FILES/DIFF] for sensitive data security and privacy compliance.
Checklist:
1. Are any passwords, MPINs, CRNs, or BOIDs logged or stored in plain text?
2. Is AES-GCM encryption with hardware Keystore keys applied to all personal financial records?
3. Are session tokens request-scoped and discarded immediately?
4. Are any .har files or raw API capture dumps present or exposed?
5. Report any vulnerability or compliance violation immediately.
```

---

## 7. Current Project Baseline & Source of Truth

- **Design Specifications:** Static HTML boards in `app/src/main/java/com/example/iposhare_v1/design_screens/`:
  - `a. dash_screen.html` (Dashboard State 1 & State 2)
  - `b. issues_screen.html` (Issues catalog & States 2–8 apply flows)
  - `c. results_screen.html` (Results complete flow map)
  - `d. portfolio_screen.html` (Portfolio home, holdings, applications)
  - `e. accounts_screen.html` (Accounts applicant setup & edit flows)
- **Architecture & Rules:** `docs/architecture.md`
- **Audit & Current Gaps:** `docs/audit-report.md`
- **Architecture Decision Records:** `docs/adr/` (0001 through 0010)
- **Active Implementation Plan:** `docs/implementation-plan.md`
- **Repository Map:** `docs/repo-map.md`
