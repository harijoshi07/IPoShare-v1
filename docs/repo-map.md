# IPO Share Repo Map

## Root

- `README.md`: project overview and quick-start entry point.
- `AGENTS.md`: required first-read guidance for future coding and design agents.
- `docs/product-design-plan.md`: long-form product and design continuity plan.
- `docs/architecture.md`: app-wide architecture, library, state, security, and KMP/CMP boundary rules.
- `docs/implementation-plan.md`: staged Android/Compose implementation plan.
- `docs/repo-map.md`: this file.
- `docs/adr/`: architecture decision records for locked technical choices, including the capital-adapter/CDSC result-source strategy.
- `settings.gradle.kts`, `build.gradle.kts`, `gradle/`, `gradlew`: Gradle project files.

## Android App

- `app/build.gradle.kts`: Android application module config.
- `app/src/main/AndroidManifest.xml`: app manifest.
- `app/src/main/res/drawable/ic_*.xml`: Reusable vector drawable app icons exported or translated from the design boards and rendered from Compose with `Icon(painterResource(...))`.
- `app/src/main/java/com/example/iposhare_v1/MainActivity.kt`: Compose entry point that enables edge-to-edge and hosts `IpoShareApp`.
- `app/src/main/java/com/example/iposhare_v1/ui/navigation/`: Navigation 3 top-level shell, HTML-aligned bottom bar, serializable route keys, five-tab destination list, and top-level back stack state.
- `app/src/main/java/com/example/iposhare_v1/ui/dashboard/`: Dashboard first-run shell, compact components, and local fake UI models.
- `app/src/main/java/com/example/iposhare_v1/ui/issues/`: Issues state 1 list shell, issue card components, and local fake UI models.
- `app/src/main/java/com/example/iposhare_v1/ui/results/`: Results catalog UI, encrypted labeled saved-BOID management, ViewModel-backed capital checks, explicit result-source/error states, and a saved/manual CDSC queue that runs one fresh hidden-WebView captcha session per account without a combined CDSC summary.
- `app/src/main/java/com/example/iposhare_v1/ui/portfolio/`: Portfolio state 1 pre-login shell.
- `app/src/main/java/com/example/iposhare_v1/ui/accounts/`: Accounts state 1 empty applicant shell.
- `app/src/main/java/com/example/iposhare_v1/ui/theme/`: IPO Share Warm Native Material 3 theme tokens, typography, shapes, and theme preview.
- `app/src/main/java/com/example/iposhare_v1/domain/`: Platform-neutral issue, saved-BOID, and result-check models, repository contracts, and provider alias registry.
- `app/src/main/java/com/example/iposhare_v1/data/remote/result/`: Internal adapter contract shared by verified capital result providers.
- `app/src/main/java/com/example/iposhare_v1/data/remote/muktinath/`: Muktinath provider aliases, offering resolution, result DTOs/source, and domain response adapter.
- `app/src/main/java/com/example/iposhare_v1/data/remote/prabhu/`: Prabhu provider aliases, company resolution, result DTOs/source, and domain response adapter.
- `app/src/test/`: local unit test source set.
- `app/src/androidTest/`: instrumented Android test source set.

## Design Boards

Current canonical V1 HTML design boards:

- `app/src/main/java/com/example/iposhare_v1/design_screens/a. dash_screen.html`
- `app/src/main/java/com/example/iposhare_v1/design_screens/b. issues_screen.html`
- `app/src/main/java/com/example/iposhare_v1/design_screens/c. results_screen.html`
- `app/src/main/java/com/example/iposhare_v1/design_screens/d. portfolio_screen.html`
- `app/src/main/java/com/example/iposhare_v1/design_screens/e. accounts_screen.html`

These are prototype handoff artifacts, not Kotlin source files. They should remain the design source of truth until a later cleanup intentionally moves them to a dedicated design or docs folder.

## Expected Future Code Layout

Recommended Kotlin package direction:

- `data`: repositories, local persistence, remote clients, DTOs.
- `domain`: app models, repository contracts, result-provider registry, validation, and status mapping.
- `ui`: app shell, navigation, screens, state holders, reusable Compose components.

Recommended screen packages:

- `ui.dashboard`
- `ui.issues`
- `ui.results`
- `ui.portfolio`
- `ui.accounts`

Prefer mapping remote/local data into screen-specific UI models before rendering. Avoid letting Composables depend directly on raw API response shapes.

The app remains Android-only in a single `:app` module for now, but domain models and repository interfaces should avoid Android framework types for a future KMP/CMP port.

## Current Build Facts

- Android Gradle Plugin version is declared in `gradle/libs.versions.toml`.
- Compose is enabled in `app/build.gradle.kts`.
- The app currently depends on Activity Compose, Compose UI, Material 3, Lifecycle runtime, Navigation 3 runtime/ui, Kotlinx Serialization core, and standard test dependencies.
- No lifecycle ViewModel Navigation 3 add-on, persistence, networking, or dependency injection libraries are currently configured.
- Architecture decisions for future dependencies are documented in `docs/architecture.md`; dependencies should be added only when implementation needs them.
