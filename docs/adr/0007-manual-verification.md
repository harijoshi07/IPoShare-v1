# ADR 0007: Manual Verification

## Decision

Do not add automated test libraries or automated test suites for now. Verify implementation work manually by building, running, and checking touched flows against the V1 boards.

## Rationale

The current project preference is to avoid spending time and tokens on automated tests during the early implementation phase. Manual app verification is the accepted workflow for now.

## Consequences

- Do not add Turbine, MockK, Kotest, or other test dependencies unless this decision changes.
- Existing default test files may remain, but new work should not expand automated testing by default.
- Final implementation notes should say what was manually verified and whether a build was run.

