> Meter lifecycle (V5): available unassigned meters are `INACTIVE`; assignment activates them and release makes them inactive. Pending requests remain inactive. `FAULTY`/`RETIRED` are preserved operational blocks. See [meter lifecycle rules](MUNICIPAL-PORTAL.md#municipal-functions) for staff controls.

> Current portal extension: browser resident APIs use `/api/resident/*`; `/resident/*` remains a backend alias. New registration and Account meter linking create **pending requests**, not immediate assignments. ADMIN staff approve/reject through `/api/municipal/*`. Staff cannot use resident APIs. See the [municipal API additions and workflow](MUNICIPAL-PORTAL.md) for the authoritative V4 contract.

# API contract

All routes are relative to the application origin. Requests and responses are JSON unless indicated. Protected routes require a valid server session cookie. All POST/PUT/DELETE requests require a session-bound CSRF header, including login and registration. Passwords/hashes are never serialized in responses.

## Browser/session sequence

1. `GET /auth/csrf`, retaining the session cookie. Response: `{ "token": "...", "headerName": "X-CSRF-TOKEN" }`. Send the returned token in the returned header name on modifications; do not assume its format.
2. `POST /users/login` with `{ "userId": "9001015800001", "password": "..." }`. Success returns the profile and rotates the session ID. Invalid credentials return 401.
3. `GET /auth/me` restores the current profile after a browser refresh. Anonymous sessions receive 401.
4. `POST /auth/logout` invalidates the session. Get a fresh CSRF token before the next sign-in.

The frontend uses `credentials: include` and stores CSRF only in memory. Authentication data is not persisted in browser storage. After a CSRF rejection it clears its cached token so a retry obtains a new one. No mutation is automatically replayed.

## Public onboarding

`GET /zones/getAll` returns municipal areas as `{ zoneId, district, area }[]`.

`POST /users/register?meterNumber=CT-DEMO-002` creates an account, submits a pending request for the existing unassigned meter, and signs in. The area must match the provisioned meter. The operation is transactional. Existing meter ownership, duplicate email/ID and simultaneous claims cannot partially create an account or transfer a meter.

```json
{
  "userId": "9001015800003",
  "name": "Resident Name",
  "email": "resident3@example.test",
  "password": "ChooseAStrongPassword123!",
  "zoneId": 1,
  "address": {
    "streetNumber": "14",
    "streetName": "Long Street",
    "suburb": "Bellville",
    "city": "Cape Town",
    "postalCode": "7530"
  }
}
```

IDs require exactly 13 digits. Name, email and full address are required. Postal code requires four digits. Passwords require at least eight characters, a letter and a number; BCrypt's input byte limit also applies. Emails are trimmed and lowercased before uniqueness checks. Client-supplied roles and authentication timestamps are ignored.

## Resident routes

| Method and route | Behavior |
|---|---|
| `GET /resident/dashboard` | Current meter or null, consumption intervals, owned historical readings, totals, weighted daily average, alerts and counts |
| `GET /resident/dashboard?startDate=2026-06-01&endDate=2026-06-30` | Both dates required together; consumption filters to whole intervals contained within the dates |
| `POST /resident/alerts/{id}/acknowledge` | Acknowledge an owned alert; idempotent; non-owned/missing alerts return 404 |
| `PUT /resident/profile` | Update name, email, address and optional password; cannot change identity, area or role |
| `POST /resident/meter` | Request a provisioned unassigned meter in the account's area for municipal approval, body `{ "meterNumber": "CT-DEMO-002" }`; one meter per resident |

The dashboard shape is:

```json
{
  "meter": { "meterId": 1, "meterNumber": "CT-DEMO-001", "lastReadingKwh": 1100 },
  "records": [{ "usageId": 1, "userId": "9001015800001", "meterId": 1,
    "period": { "startDate": "2026-06-02", "endDate": "2026-06-04" }, "usageKwh": 60 }],
  "readings": [{ "readingId": 1, "meterId": 1, "cumulativeKwh": 1100,
    "recordedAt": "2026-06-04T09:00:00", "readingDate": "2026-06-04" }],
  "totalKwh": 60,
  "averageDailyKwh": 20,
  "alerts": [],
  "activeAlerts": 0,
  "weeklyAlerts": 0
}
```

Objects include additional persisted fields; the example focuses on fields used by the UI. With no readings, consumption is zero, records/readings are empty and the meter has no latest-reading timestamp. Filtering does not hide all-time readings/alerts or alter the latest counter.

Profile updates use the registration name/email/address shape plus optional `password`. Identity is always taken from the session. An empty/omitted password preserves the existing password. Cross-account acknowledgment uses 404 to avoid disclosing another account's alert.

## Administrator routes

Every route below requires `ADMIN`. The UI exposes area/meter provisioning, inventory/release and reading submission. Additional CRUD endpoints are maintenance APIs rather than resident UI controls.

| Resource | Routes |
|---|---|
| Users | `/users/create`, `/users/read/{userId}`, `/users/update/{userId}`, `/users/delete/{userId}`, `/users/getAll`, `/users/email/{email}`, `/users/zone/{zoneId}` |
| Zones | `/zones/create`, `/zones/read/{zoneId}`, `/zones/update/{zoneId}`, `/zones/delete/{zoneId}`, `/zones/getAll` (GET is public), `/zones/district/{district}`, `/zones/area/{area}` |
| Meters | `/meters/create`, `/meters/read/{meterId}`, `/meters/update/{meterId}`, `/meters/delete/{meterId}`, `/meters/getAll`, `/meters/number/{meterNumber}`, `/meters/house/{houseId}`, `/meters/zone/{zoneId}`, `/meters/user/{userId}`, `/meters/unassigned` |
| Assignments | `POST /meters/assign/{meterId}?userId=...`, `POST /meters/unassign/{meterId}` |
| Usage | `/usage/create`, `/usage/read/{usageId}`, `/usage/update/{usageId}`, `/usage/delete/{usageId}`, `/usage/getAll`, `/usage/user/{userId}`, `/usage/meter/{meterId}` |
| Usage statistics | `/usage/user/{userId}/period?startDate=...&endDate=...`, `/total`, `/average`, `/latest` under `/usage/user/{userId}` |
| Alerts | `/alerts/create`, `/alerts/read/{alertId}`, `/alerts/update/{alertId}`, `/alerts/delete/{alertId}`, `/alerts/getAll`, `/alerts/type/{type}`, `/alerts/recent` |

For CRUD suffixes, `create` is POST, `update` is PUT, `delete` is DELETE and reads/queries are GET. The original successful CRUD response convention (200) is retained for compatibility. Missing individual resources return 404; empty collection queries return `[]`. Latest usage can be null when there are no intervals.

Provision a meter with `{ "meterNumber": "CT-0001234", "houseId": "PROPERTY-001", "zoneId": 1 }`. Provisioning always starts with an unassigned owner and no readings. The property reference is a unique municipal identifier, not an address generated from registration. Assigned meters cannot change area without release; assigned meters or meters with reading history cannot be deleted. Foreign keys also prevent deleting referenced records.

### Reading ingestion

`POST /admin/readings` accepts:

```json
{ "meterId": 1, "cumulativeKwh": 1200.5, "recordedAt": "2026-11-03T09:00:00" }
```

Timestamp is municipal local time (Africa/Johannesburg), not the browser's time zone. The response is the updated meter. Ingestion retains a reading and, when a valid prior reading exists in the same assignment, creates consumption and any high-usage alert atomically. Same-day/duplicate/out-of-order dates return 409; decreasing/nonfinite counters and future timestamps return 400. There is no user-writable ingestion endpoint.

The compatibility route `POST /meters/reading/{meterId}?kwh=...` uses current municipal time and the same ingestion rules. Use the explicit timestamp API for controlled historical simulation.

Manual alert creation requires `type`, `message` and an existing `userId`; optional `meterId` is a foreign key. Created alerts start active with a server-generated timestamp. Legacy alerts without a recipient remain administrator-visible only.

## Errors

- `400`: invalid fields, malformed JSON/date/type, invalid business input.
- `401`: no authenticated session, or incorrect login credentials.
- `403`: forbidden role or missing/invalid CSRF token. An anonymous modifying request may fail CSRF before authentication.
- `404`: missing resource or non-owned resident alert.
- `409`: duplicate identity/assignment, reading ordering conflict, overlapping consumption, optimistic update conflict or database integrity conflict.

Most errors are `{ "message": "..." }`. Bean-validation responses map field paths to messages. Internal SQL and stack traces are not returned. An unauthorized session causes the frontend to return to sign-in; network errors retain an explicit retry path.
