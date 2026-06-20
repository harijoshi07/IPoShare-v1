# ADR 0008: Result-Check Sources

## Decision

Use verified capital-specific adapters for direct IPO result checks. Select adapters through normalized issue-manager aliases and require an unambiguous provider offering match before sending a BOID.

Use the official CDSC result site as an explicit manual fallback in a restricted WebView. Do not call or scrape CDSC's private captcha-backed APIs.

## Rationale

The verified Muktinath and Prabhu contracts support captcha-free offering lookup and result checking. Prabhu exposes only positive allotment rows, so an empty response is treated as not found rather than proof of non-allotment. CDSC exposes browser APIs, but its browser-origin and WAF enforcement makes a private non-browser integration unreliable. A restricted WebView preserves the official captcha flow without fabricating an app-owned API contract.

## Consequences

- The domain repository request includes issue identity, company, symbol, announcement URL, issue manager, and BOID.
- Each capital adapter owns its aliases, DTOs, offering lookup, matching rules, and response mapping.
- Direct checks are enabled only for verified adapters and unambiguous offering matches.
- Unsupported, ambiguous, or technically unavailable checks may offer CDSC fallback after user confirmation.
- The CDSC WebView enables JavaScript and DOM storage for the official Angular site, allows only its HTTPS host, and blocks file access, downloads, popups, mixed content, and non-HTTPS requests.
- The CDSC WebView has no JavaScript bridge, DOM injection, response interception, or API scraping.
- Closing CDSC fallback clears WebView history, cache, form data, cookies, and web storage.
- Manual CDSC completion does not create or import a result outcome.
- BOIDs, query strings, captcha data, cookies, provider bodies, and result history are neither logged nor persisted.
