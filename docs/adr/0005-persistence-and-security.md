# ADR 0005: Persistence And Security

## Decision

Use Room for structured local data and DataStore for small preferences/settings in Android V1. Use direct Android Keystore AES-GCM field encryption for sensitive stored values. Use AndroidX Biometric for sensitive apply submission confirmation.

## Rationale

Room and DataStore are strong Android defaults for the current single-module app. Security-sensitive MeroShare credentials, CRN, MPIN, BOIDs, and applicant identifiers require Keystore-backed protection. Direct AES-GCM keeps the key non-exportable while allowing each stored field to use a fresh authenticated-encryption IV. Biometric confirmation gives a native gate before using saved MPIN for submission.

## Consequences

- Room/DataStore remain Android implementation details behind interfaces.
- Credentials and MPIN must never be stored in plain text.
- Persist ciphertext and IV only; never persist or export the Keystore key.
- Saved BOID edits update BOID and label atomically, use fresh AES-GCM IVs, and preserve record identity and creation order.
- Databases containing encrypted personal values are excluded from cloud backup and device transfer.
- Real sensitive values must not appear in logs, docs, prototypes, screenshots, or sample data.
- If encryption is not ready, secret persistence must be deferred.
