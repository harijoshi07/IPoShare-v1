# IPO Share V1

IPO Share is a Nepal-focused Android finance app for the IPO lifecycle: discovering issues, checking results, managing saved MeroShare applicants, viewing portfolio/application history, and using a Dashboard synthesis screen.

## Current Status

This repo is an Android Jetpack Compose project, but implementation is still at the starter-app stage. The V1 product design is complete as static HTML boards under:

`app/src/main/java/com/example/iposhare_v1/design_screens/`

Start here:

- `AGENTS.md`: first-read guidance for future agents.
- `docs/product-design-plan.md`: product scope, design direction, screen behavior, and current state.
- `docs/implementation-plan.md`: recommended Compose implementation sequence.
- `docs/repo-map.md`: current repo layout and expected future package structure.

## V1 Design Boards

- `a. dash_screen.html`
- `b. issues_screen.html`
- `c. results_screen.html`
- `d. portfolio_screen.html`
- `e. accounts_screen.html`

These files are the current source of truth for the V1 screen handoff.

## Android Commands

Build:

```sh
./gradlew build
```

Run local unit tests:

```sh
./gradlew test
```

Run instrumented tests from Android Studio or with a connected emulator/device:

```sh
./gradlew connectedAndroidTest
```

## Implementation Direction

Use Jetpack Compose with Material 3. Implement the static screen shells first using local UI models and fake data, then wire interactions and real data incrementally.

Settled bottom navigation:

- Dashboard
- Issues
- Results
- Portfolio
- Accounts
