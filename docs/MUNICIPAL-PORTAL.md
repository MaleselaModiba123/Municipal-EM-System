# Municipal and resident portals

## Implementation decisions

One React application and one Spring Boot backend serve two role-separated workspaces. Shared sign-in redirects residents to `/resident` and administrators to `/municipal`. Municipal navigation contains Overview, Meter inventory, Approvals, Operations and Audit history. URL navigation and reload/back/forward are supported. Resident screens retain their bottom navigation and cannot access municipal APIs; municipal staff do not enter resident APIs.

New registrations create an account and a **pending meter-link request**. They do not transfer meter ownership until staff approve the request. Existing assignments remain valid. Staff review the resident's area/address against the provisioned property, and approve or reject with a recorded reason. A rejected resident can submit a new request from Account. One pending request per user and meter prevents competing claims; requests are not proof of property entitlement.

The first municipal phase includes date-filtered area consumption, resident/meter/alert/request counts, missing/stale reading indicators, searchable/filterable paginated meter inventory, meter history/status controls, approvals and an append-only audit view. Stale readings are not presented as verified device outages. Resident acknowledgment and municipal alert resolution are independent. Full maintenance work orders, investigation assignment and additional staff roles remain later phases.

All changes and verification results are appended as implementation progresses. MySQL remains the default database and migrations preserve existing assignments and readings.

## Routes and access

| Workspace | Browser pages | API |
|---|---|---|
| Shared | `/login`, `/register` | Existing `/auth/*`, `/users/login`, `/users/register`, public `/zones/getAll` |
| Resident | `/resident`, `/resident/usage`, `/resident/alerts`, `/resident/account` | `/api/resident/*`, role `RESIDENT` |
| Municipal | `/municipal`, `/municipal/meters`, `/municipal/meters/{id}`, `/municipal/approvals`, `/municipal/operations`, `/municipal/audit` | `/api/municipal/*`, role `ADMIN` |

The browser redirects an authenticated user entering the other portal to their own landing page. Backend role checks independently return 403 for cross-role API access. Page refresh and browser back/forward retain a permitted URL. Existing `/resident/*` API aliases remain available directly on the backend; new browser requests use `/api/resident/*` so portal URLs can be served as HTML by Vite/Nginx. Deploy the updated proxy configuration together with the frontend.

Municipal users no longer see the resident bottom navigation or an Administration toggle. Their header shows the staff identity and sign-out control, with a sidebar that wraps into compact navigation on smaller screens. Existing administrators retain their roles; residents are not automatically promoted. Use explicit administrator bootstrap settings if the database has no administrator, as documented in the operations guide. The demo still supplies its documented synthetic administrator.

## Municipal functions

### Overview

The default consumption period is the current municipal calendar month through today. Staff can supply both dates to compare consumption by area. Whole intervals contained within the dates are included; partial intervals are not estimated. Inventory, resident, queue and alert counts always describe the current state, independent of the consumption filter.

Usage records retain an area snapshot at ingestion/import, so moving a released meter to another area does not move its old consumption totals. V4 initializes historical snapshots from each meter's area at upgrade time; it cannot reconstruct undocumented moves predating this feature. Administrative corrections preserve an existing interval's area unless the interval is explicitly moved to another meter.

Reading attention counts active meters that have never reported and active meters whose last reading is older than `STALE_READING_DAYS` (default 2). These are data freshness indicators, not connectivity measurements or confirmed outages. Links open the corresponding inventory filters.

The overview shows the latest 20 unresolved municipal alerts and accepts a required resolution note. Resident acknowledgment does not resolve a municipal alert. Staff resolution records actor/time/note and does not change the resident's acknowledgment. Alert row locking and optimistic versions prevent concurrent decisions from silently overwriting one another.

### Inventory and operations

Inventory supports case-insensitive meter/property search, area/status/assignment/reading filters and pagination (default 20, maximum 100). Detail pages show current ownership/status, the latest 100 readings and latest 100 consumption intervals. All times are municipal local time. No password/hash is returned in staff view DTOs.

Statuses are `ACTIVE`, `INACTIVE`, `FAULTY` and `RETIRED`. Available unassigned meters are INACTIVE. Assignment (including approval) activates them atomically; release returns available meters to INACTIVE. Pending/rejected requests do not activate meters. INACTIVE meters accept assignment requests but reject readings. Faulty/retired meters remain blocked from assignments and readings, including after release. Repair/restoration requires an audited reason: restore to ACTIVE when assigned or INACTIVE when unassigned. An assigned meter must be released before retirement. Manual changes cannot activate an unassigned meter or deactivate an assigned one; the API returns 409. Status changes preserve historical readings and counters.

Operations retains area/meter provisioning and controlled reading ingestion. Assignment release lives on the meter detail screen and retains historic records. Existing administrative direct-assignment APIs remain privileged and audited maintenance tools; normal resident onboarding uses approvals. A manual override can make a pending request unapprovable; staff must reject that pending request rather than silently transfer ownership.

### Approvals

Registration creates a signed-in resident account and pending request atomically. The meter remains unassigned. Account shows request number/status/review feedback. Existing residents without a meter can submit a request there too. One pending request per resident and per meter is enforced using unique nullable reservation columns, backed by transactional meter locking.

Approval requires a reason and rechecks meter status, availability, resident area and single-meter ownership. It assigns the meter, finalizes the request and writes audit entries in one transaction. A second review returns 409. Rejection records a reason and releases the pending reservation without assigning the meter. The resident can then submit another request. A rejected competing registration rolls back its newly inserted account; it does not leave partial data.

Existing assigned users require no retrospective approval. No pending requests are manufactured for them by migration. Pending requests require municipal review; there is no automatic expiry or resident cancellation in this phase. Staff verify entitlement outside the system using their normal process and record the result; the application does not claim to perform national-ID/property verification.

### Audit history

Audit events record server-derived actor (`SYSTEM` for bootstrap/seeding), action, resource identity, detail and municipal timestamp. Staff can filter by exact actor/action and page through events. Events are append-only through the application: there is no update/delete audit API. This is not a cryptographically tamper-proof log against database administrators.

Transactional entries cover account creation/profile changes/deletion, initial administrator bootstrap, area provisioning/changes/deletion, meter provisioning/changes/deletion/assignment/release/status, reading ingestion, request submission/review, usage maintenance, manual alert maintenance and municipal resolution. Credentials, password hashes and profile contact/address contents are excluded from generated audit messages. Staff review/resolution notes are retained verbatim as authorized operational records; staff should never enter passwords into notes. Login telemetry and actions predating V4 are not reconstructed.

## API additions

| Method | Path | Behavior |
|---|---|---|
| GET | `/api/municipal/dashboard?startDate=...&endDate=...` | Current counts, filtered area consumption, latest unresolved alerts |
| GET | `/api/municipal/meters?q=...&zoneId=...&status=...&assignment=...&readingState=...&page=0&size=20` | Paginated inventory; assignment `assigned`/`unassigned`; readings `missing`/`stale`/`recent` |
| GET | `/api/municipal/meters/{id}` | Meter view and recent history |
| PUT | `/api/municipal/meters/{id}/status` | `{ "status": "FAULTY", "reason": "Inspection required" }` |
| GET | `/api/municipal/requests?status=PENDING&page=0&size=20` | Review queue; omit status for all |
| POST | `/api/municipal/requests/{id}/approve` | `{ "note": "Property entitlement verified" }` |
| POST | `/api/municipal/requests/{id}/reject` | `{ "note": "Property information does not match" }` |
| POST | `/api/municipal/alerts/{id}/resolve` | `{ "note": "Reviewed with resident" }` |
| GET | `/api/municipal/audit?action=...&actor=...&page=0&size=20` | Append-only audit view |
| GET | `/api/resident/meter-requests` | Only the signed-in resident's requests |
| POST | `/api/resident/meter` | `{ "meterNumber": "CT-0001001" }`, submits pending request |

Paginated responses use `{ items, page, totalPages, totalElements }`. All modifications retain session/CSRF protection. Review/resolution notes allow at most 1000 characters; status reasons allow 900 to retain room for the old/new status in the audit detail. Invalid input is 400, unauthorized roles 403, missing resources 404 and state conflicts 409. Dashboard and request DTOs never include account passwords.

## Migration and rollout

V4 adds meter status, alert resolution/version fields, consumption area snapshots, meter-link requests and audit events. Existing assignments, accounts, passwords and reading counters remain intact. V4 initially set existing meters ACTIVE; V5 now converts available unassigned meters to INACTIVE and enforces assignment/status consistency; existing alerts start unresolved independently of their acknowledgment state. Deploy the backend migration and new frontend together and restart the old backend process. MySQL remains the default; H2 is still limited to explicit demo/test usage.

## Acceptance checks

1. Sign in as a resident and confirm `/resident` with bottom navigation; opening `/municipal` returns to the resident landing page.
2. Sign in as an administrator and confirm `/municipal` with staff navigation; opening `/resident` returns to the municipal overview.
3. Reload an inventory/detail URL; use back/forward to verify navigation. Check layout on a narrow screen.
4. Register a synthetic resident against an unassigned meter in the correct area. Confirm Account shows PENDING and ownership is unchanged.
5. As staff, inspect resident address/property reference in Approvals. Approve with a reason; confirm the request leaves the pending queue and inventory shows the owner.
6. As resident, refresh Account and confirm assignment. Rejection should instead expose review feedback and permit another request.
7. Filter inventory, inspect history and mark an unassigned meter faulty with a reason. Confirm assignment/ingestion is blocked until restored to INACTIVE and assigned. Attempting to retire an assigned meter returns a conflict.
8. Acknowledge an alert as resident; it must remain open municipally. Resolve it with a staff note, retaining independent acknowledgment.
9. Inspect audit events for the above actions and actor IDs. Confirm no credential fields appear and residents cannot read the audit API.

Full maintenance work orders, technician/operator role management, hardware connectivity, exports and investigation assignment are not part of this first municipal phase.

## Recorded verification — 4 November 2026

- Backend `mvn verify`: **55 passing tests**, no failures/errors; executable JAR packaged.
- Frontend `npm test`: **7 passing tests** covering API sessions/CSRF and role/deep-link routing. Lint and production build pass. Git whitespace check passes.
- Real local MySQL V4 migration and normal schema validation/startup verified. Backup is `.local-backups/emsystem-before-municipal-v4-20261104.sql`, private and Git ignored. The temporary MySQL instance was stopped; restart the user's existing backend to load the updated code.
- Browser: administrator redirected to `/municipal`; inventory/detail pages and a refreshed detail deep link worked. Resident registration redirected to `/resident`, Account showed PENDING with no ownership, and direct navigation to `/municipal` returned the resident to their own portal. Staff approval saved a reason, removed the pending request and recorded both assignment and approval under the staff actor in Audit history. All browser mutations used disposable in-memory demo data; no real assignments were modified by the acceptance test. The default narrow browser viewport also verified the compact staff navigation layout.

Evidence: [municipal overview](screenshots/municipal-overview.png), [resident pending request](screenshots/resident-pending-approval.png), [approval completion](screenshots/municipal-approval-complete.png), [audit trail](screenshots/municipal-audit.png).

The demo is running at http://127.0.0.1:15173; its documented administrator credentials are in the project README. The local MySQL application remains separate. Docker/reverse-proxy container execution and the full MySQL integration suite in CI were not run locally; actual MySQL migration/startup was verified independently.
