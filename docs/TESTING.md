> Latest extension: the municipal portal adds role-separated URLs, pending meter-link approvals, status controls, audit events and independent alert resolution. See [municipal acceptance checks](MUNICIPAL-PORTAL.md). Latest portal verification: **55 backend tests, 7 frontend tests, lint and production build pass**, with real MySQL migration/startup and demo browser approval/audit checks. The earlier baseline results below are historical; details are in the municipal guide and implementation log. New registrations require staff approval before a meter appears.

# Verification and acceptance

## Automated verification

Run from the repository root:

```sh
mvn -f emsystem/pom.xml verify
```

From `EM System FrontEnd`:

```sh
npm test
npm run lint
npm run build
```

The backend uses H2 in MySQL mode with all migrations and Hibernate schema validation. Each integration test creates valid relational fixtures and rolls them back. No test uses the user's persistent development database. Controller tests now use MockMvc with the actual security filter chain rather than unauthenticated, order-dependent CRUD tests. Consolidated test methods cover multiple assertions, so the test-method count differs from the previous suite.

A test-only Mockito subclass mock maker avoids JVM dynamic-attachment requirements; it does not disable Spring Security. Factory/repository/service tests remain part of the suite. GitHub Actions additionally configures MySQL 8.4 verification against an ephemeral service database.

Coverage includes:

- Existing factory validation, including rejecting a five-digit user ID.
- BCrypt password hashing and correct/incorrect credential authentication.
- Password/hash omission in serialized responses.
- Public areas and administrator-only CRUD.
- Anonymous 401 and resident-to-administrator 403 boundaries.
- Real session-bound CSRF token retrieval/login, rejection without CSRF and session ID rotation.
- Registration with a provisioned meter, rejection of invented/assigned numbers, and no account left behind on rejected claims.
- Role/identity/area spoofing resistance on resident profile updates.
- 13-digit string usage IDs and weighted daily averages for unequal-length periods.
- Invalid date ranges, overlapping usage and missing resources.
- Atomic reading history, cumulative deltas, duplicate/out-of-order/same-day rejection, decreasing/NaN counters and future timestamps.
- A fresh baseline after release/reassignment, including return to the same resident.
- The full register → ingest → monitor → acknowledge → logout workflow.
- Account isolation and 404 for acknowledgment of another resident's alert.
- Frontend service URLs, encoded registration parameters, credentialed requests, CSRF headers, structured errors, network failures and logout.

## Browser acceptance procedure

Start the demo using the project README. All data below is disposable in-memory demo data.

1. Sign in as demo resident `9001015800001` / `DemoResident123!`.
2. Confirm Home shows 100 kWh total, approximately 33.33 kWh per measured day, latest cumulative counter 1100 kWh, and one active alert.
3. Open Usage. Confirm three intervals of 20, 25 and 55 kWh, a visible interval chart/table and four cumulative readings from 1000 through 1100 kWh.
4. Apply a range containing only the latest complete interval. Confirm consumption is 55 kWh for one measured day. All-time latest counter/history remain visible. Reverse the dates or supply only one and confirm validation feedback.
5. Open Alerts and acknowledge the high-usage alert. Confirm its status changes to Acknowledged; Home active count becomes zero. Refresh and confirm the session is restored.
6. Open Account, edit profile fields and save. Confirm values persist after a refresh. Optional password changes are validated by the backend; leaving password blank preserves it. The assigned meter is visible and area/role are not editable by residents.
7. Sign out and confirm the sign-in screen returns.
8. Sign in as demo administrator `9001015800000` / `DemoAdmin123!`, then open Administration. Confirm areas, meter inventory, provisioning and reading controls are available.
9. Provision an unassigned meter in Bellville (or use `CT-DEMO-002`). Sign out and register a new synthetic resident in the same area with that meter. Confirm it signs in successfully and initially shows zero consumption and no readings. The ID is a format-only 13-digit test value, not verified identity.
10. As administrator, submit a baseline counter with a past timestamp, then a larger counter on a later past day. Confirm the resident sees the resulting consumption. Use more than 30 kWh/day to exercise alert generation.
11. Attempt a duplicate-day/decreasing/future reading and confirm a useful error; successful history and totals must remain unchanged.
12. Attempt another account registration with the assigned meter and confirm a conflict without ownership transfer. An administrator can release the assignment; the resident can then claim another provisioned meter in the same area from Account.

## Results recorded on 4 November 2026

- Backend `mvn verify`: **42 tests passing**, zero failures/errors; packaged executable JAR built successfully.
- Frontend `npm test`: **4 tests passing**.
- Frontend `npm run lint`: passes without warnings.
- Frontend `npm run build`: passes.
- Git whitespace check: passes.
- Packaged demo starts with Flyway V1–V3 and schema validation.
- Browser checked resident login, real dashboard figures, interval chart/table and reading history, alert acknowledgment, profile/meter controls, refresh/session restoration and sign-out. Administrator login, provisioning controls and successful reading ingestion were also checked in the browser: a counter of 1150 kWh updated inventory and returned “Reading recorded; usage and alerts updated.”

Screenshots: [resident usage](screenshots/resident-usage.png), [acknowledged alert](screenshots/acknowledged-alert.png) and [administrator ingestion](screenshots/admin-reading.png). These contain synthetic demo data only.

## Verification limits

Docker and the MySQL command-line client are unavailable here. In a subsequent startup-fix session, JDBC inspection confirmed local MySQL 8.0.46; the existing schema was backed up, safely baselined and migrated to V3, and application startup/schema validation succeeded. The complete test suite against MySQL, Compose image builds and GitHub Actions execution remain unverified; check CI after pushing. Legacy H2 files remain untouched. No hardware connection or hosted deployment was performed. Automated frontend checks exercise the service layer rather than a committed full browser automation suite; the UI acceptance procedure above should be repeated for release.
