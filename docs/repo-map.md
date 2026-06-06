# IPO Share Repo Map

## Root

- `README.md`: project overview and quick-start entry point.
- `AGENTS.md`: required first-read guidance for future coding and design agents.
- `docs/product-design-plan.md`: long-form product and design continuity plan.
- `docs/architecture.md`: app-wide architecture, library, state, security, and KMP/CMP boundary rules.
- `docs/implementation-plan.md`: staged Android/Compose implementation plan.
- `docs/repo-map.md`: this file.
- `docs/adr/`: architecture decision records for locked technical choices.
- `settings.gradle.kts`, `build.gradle.kts`, `gradle/`, `gradlew`: Gradle project files.

## Android App

- `app/build.gradle.kts`: Android application module config.
- `app/src/main/AndroidManifest.xml`: app manifest.
- `app/src/main/java/com/example/iposhare_v1/MainActivity.kt`: current Compose entry point. This is still the default starter implementation.
- `app/src/main/java/com/example/iposhare_v1/ui/theme/`: current starter Material theme files. These should be updated to the IPO Share Warm Native design tokens during implementation.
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
- `domain`: app models, use cases, validation, status mapping.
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
- The app currently depends on Activity Compose, Compose UI, Material 3, Lifecycle runtime, and standard test dependencies.
- No navigation, lifecycle ViewModel, persistence, networking, or dependency injection libraries are currently configured.
- Architecture decisions for future dependencies are documented in `docs/architecture.md`; dependencies should be added only when implementation needs them.
