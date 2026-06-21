# ADR 0009: Results Offline-First Refresh

## Decision

Use Room as the immediate Results catalog source and refresh it with stale-while-revalidate behavior.

- Refresh on Results entry when the last successful fetch is at least two hours old.
- Refresh after validated connectivity recovery while Results is visible when the cache is at least 15 minutes old.
- Let pull-to-refresh force a request after a short repeat cooldown.
- Coalesce concurrent triggers and retain the existing cache after any refresh failure.
- Do not add periodic background synchronization.

Treat a network as online only when Android reports validated internet connectivity through a platform-neutral monitor.

## Rationale

Results remains useful with cached issue data when the network is unavailable. Freshness thresholds avoid unnecessary requests while still updating stale catalog data when users enter the screen or regain connectivity. A forced pull gives users explicit control without requiring background work.

## Consequences

- `PublicIssueRepository` exposes cache metadata plus stale-aware and forced refresh policies.
- The repository rechecks freshness while holding its refresh mutex before network work.
- Room replacement occurs only after complete fetching, mapping, and validation succeeds.
- Failed refreshes do not remove or replace the existing cache.
- Result checking, CDSC startup, and manual refresh require validated internet and report offline attempts through snackbar effects.
- Cached launches delay empty-cache loading UI briefly to avoid spinner flashes.
- Shared app pull-to-refresh and modal-scrim utilities are reusable outside Results.
- Conditional HTTP requests using `ETag` or `Last-Modified` remain future work until ShareSansar is verified to provide stable validators.
