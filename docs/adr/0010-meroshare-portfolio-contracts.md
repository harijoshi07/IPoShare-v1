# ADR 0010: Confirmed MeroShare Portfolio Contracts

## Decision

Use the confirmed MeroShare contracts below for Portfolio V1. Keep wire DTOs and
authenticated sessions internal to the data layer. Domain and UI APIs must never
receive credentials, client codes, BOIDs/demat values, or authorization values.

Authenticate each saved applicant independently for a synchronization request. Keep
the returned authorization value in memory only, attach it to that applicant's
authenticated requests, and discard it when the request completes or fails.

The capture contains only successful responses. Generic HTTP-status,
authentication-expiry, timeout, connectivity, serialization, and malformed-response
handling must cover failure cases without interpreting them as valid portfolio data.

## Capture Safety

The supplied capture was inspected after a sensitive-data scan. It contains
credentials, an authorization value, BOID/demat identifiers, account identifiers, and
personal profile fields. No captured values are recorded here or committed. HAR files
are ignored repository-wide and the supplied capture was removed from the source tree.

## Authentication And Profile

- `POST /api/meroShare/auth/` accepts JSON fields `clientId` (number), `username`
  (string), and `password` (string).
- A successful authentication response exposes an `Authorization` response header and
  a JSON status object with password/account/demat expiry and transaction-PIN blocker
  flags.
- `GET /api/meroShare/ownDetail/` returns profile identity and account metadata,
  including `id`, `name`, `username`, `clientCode`, `boid`, `demat`, and expiry fields.
- `GET /api/meroShare/navigation/` returns hierarchical navigation capabilities.
  Captured labels include My Shares, My Transaction History, My Portfolio, Application
  Report, Old Application Report, and My Holdings.
- No cookies were present in the supplied capture.

The exported authenticated follow-up requests omit authorization from their recorded
headers. The existing verified Android flow sends the authorization response header
value as the `Authorization` request header; retain this request-scoped behavior and
map authorization failures through generic authentication-expiry handling.

## Valuation And Share Balances

`POST /api/meroShareView/myPortfolio/` accepts `sortBy`, `demat`, `clientCode`,
`page`, `size`, and `sortAsc`. `demat` must contain the authenticated profile's
16-digit demat identifier as a singleton list; an empty list is not an unfiltered
portfolio request and can return HTTP 404. Its response contains:

- `meroShareMyPortfolio`: rows with `script`, `scriptDesc`, `currentBalance`,
  `lastTransactionPrice`, `previousClosingPrice`,
  `valueAsOfLastTransactionPrice`, `valueAsOfPreviousClosingPrice`,
  `valueOfLastTransPrice`, and `valueOfPrevClosingPrice`.
- `totalItems`.
- Aggregate current and previous values in both display-string and numeric forms.

`POST /api/meroShareView/myShare/` accepts `sortBy`, `demat`, `clientCode`, `page`,
`size`, and `sortAsc`. Its response contains:

- `meroShareDematShare`: rows with `script`, `scriptDesc`, `isin`,
  `currentBalance`, `freeBalance`, `freezeBalance`, `pledgeBalance`,
  `dematPending`, `lockingBalance`, and `remarks`.
- `totalItems`.

Merge the two datasets by a normalized `script`. Matches must be unique. Preserve a
valuation row when no balance-detail row exists. Treat `myShare.currentBalance` as the
detailed-balance value when both sources contain a script; do not reject a complete
response solely because the valuation endpoint reports a different balance. Replace
holdings only after both complete responses succeed.

After a request has supplied its required account filters, MeroShare can return HTTP
404 for an authenticated account with no collection rows on these portfolio-view
endpoints. Treat 404 from `myPortfolio`, `myShare`, or `myTransaction` as a successful
empty dataset; retain normal 404/not-found behavior for application-detail requests.

## Transactions

`POST /api/meroShareView/myTransaction/` accepts `boid`, `clientCode`, `page`, and
`size`. Its response contains:

- `transactionView`: rows with `script`, `scriptDesc`, `transactionDate`,
  `transCode`, `historyDesc`, `tranactionQty`, `creditQty`, `debitQty`, and
  `balAfterTrans`.
- `totalItems`.

The wire spelling `tranactionQty` is intentional and must remain confined to the DTO.
An absent, blank, or dash-only credit/debit side represents zero; a nonblank malformed
quantity still invalidates the complete transaction response. Accept ISO offsets both
with and without a colon.

## Current And Migrated Applications

Current summaries use `POST /api/meroShare/applicantForm/active/search/`. Migrated
summaries use `POST /api/meroShare/migrated/applicantForm/search/`. Both accept
`filterFieldParams`, `filterDateParams`, `page`, `size`, and
`searchRoleViewConstants`, and return:

- `object`: rows with `applicantFormId`, `companyShareId`, `companyName`, `scrip`,
  `shareGroupName`, `shareTypeName`, `subGroup`, and `statusName`.
- `totalCount`.

Current detail uses
`GET /api/meroShare/applicantForm/report/detail/{applicantFormId}`. Migrated detail
uses `GET /api/meroShare/migrated/applicantForm/report/{applicantFormId}`. Detail
responses contain application identity, applied date and quantity, amount, account and
branch labels, stage/status descriptions, remarks/reasons, issue close date, and an
optional received quantity. Some current details also expose account type, company
share, and demat fields; these sensitive identifiers stay inside the data layer.

Load application summaries during synchronization. Fetch and cache detail on demand
for visible cards rather than expanding every summary during refresh.

## Pagination And Mapping

- Request page `1` with size `200`, then continue until `totalItems` or `totalCount`
  is satisfied. Do not replace a dataset from an incomplete page sequence.
- Parse monetary values exactly into `Long` minor units; do not use floating-point
  domain money.
- Parse remote dates into `Instant` at the data boundary.
- Map positive received quantity to `Allotted`.
- Map explicit rejection or cancellation to `Rejected`.
- Map active or in-process states to `Pending`.
- Map every other application state to `Unknown` with neutral UI treatment.
- Keep raw status text only as supporting display information; never infer an
  allotment from ambiguous wording.

## Consequences

- The confirmed contracts unblock domain modeling, remote DTOs/sources, persistence,
  and cache-first repository implementation in separate atomic steps.
- Portfolio production state now renders the confirmed cached contracts; static
  records remain limited to Compose previews.
- Token refresh and logout remain unconfirmed. An expired or rejected session fails
  that applicant's refresh without deleting previously cached data.
- New captures require the same sensitive-data scan and must never be committed.
