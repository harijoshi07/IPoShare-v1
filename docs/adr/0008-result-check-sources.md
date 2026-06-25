# ADR 0008: Result-Check Sources

## Decision

Use verified capital-specific adapters for direct IPO result checks. Select adapters through normalized issue-manager aliases and require an unambiguous provider offering match before sending a BOID.

Use native Compose UI for the explicit CDSC captcha fallback. Do not embed the CDSC website UI.

## Rationale

The verified Muktinath, Prabhu, and Global IME contracts support captcha-free offering lookup and result checking. Prabhu exposes only positive allotment rows, so an empty response is treated as not found rather than proof of non-allotment. Global IME returns IPO/FPO allotment rows for successful matches and a BOID-not-matched response for non-allotted checks. The CDSC contract returns a base64 PNG captcha and identifier. A hidden same-origin browser session satisfies browser enforcement while keeping provider website UI out of the product surface.

## Consequences

- The domain repository request includes issue identity, company, symbol, announcement URL, issue manager, and BOID.
- Each capital adapter owns its aliases, DTOs, offering lookup, matching rules, and response mapping.
- Direct checks are enabled only for verified adapters and unambiguous offering matches.
- Unsupported, ambiguous, or technically unavailable checks may offer CDSC fallback after user confirmation.
- The CDSC fallback uses a native saved/manual account picker followed by native captcha fields and the provider captcha image.
- CDSC website UI is never embedded.
- Captcha loading and result submission use the proven IPOManagerz hidden-WebView transport with included credentials, a desktop Chrome user agent, and a narrowly scoped response bridge.
- CDSC snapshots selected accounts in saved-account order and checks one account per fresh captcha session.
- Each CDSC outcome is shown immediately with `Check next account`; the final account uses `Done`.
- CDSC never creates or updates a combined batch summary.
- Automatic results are labeled with their issue-manager source; manual results are labeled `Official CDSC`.
- Missing company matches, timeouts, malformed responses, unavailable transport, and deleted selected accounts remain distinct UI states.
- Captcha identifiers, images, entered text, and responses remain in memory only.
- BOIDs, query strings, captcha data, cookies, provider bodies, and result history are neither logged nor persisted.
