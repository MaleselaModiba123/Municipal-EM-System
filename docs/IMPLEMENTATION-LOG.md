# Completion implementation log

## Scope and method

Requested on 4 November 2026: implement the review recommendations and document the work. Existing working-tree edits are retained. Changes are made in place; no commits or deployment are performed automatically.

## Decisions

- Retain React, Spring Boot, Java 21 and MySQL; H2 is limited to demo/test profiles.
- Use server-side Spring Security sessions, CSRF tokens, BCrypt and explicit resident/admin authorization. No passwords or bearer tokens are stored in browser storage.
- Residents claim an existing, unassigned municipal meter. Administrators provision meters; residents cannot invent meter identities. Registration and assignment are transactional.
- Keep the existing single-meter-per-resident constraint. Switching requires explicit release by an administrator to avoid silent ownership transfer.
- Treat readings as cumulative kWh counters. The first reading is a baseline; later readings must have increasing timestamps and nondecreasing counters. Historical readings and interval consumption are retained atomically.
- Usage intervals cover the days after the previous reading through the new reading date. One reading per meter per municipal calendar day prevents ambiguous daily totals. Day boundaries use Africa/Johannesburg.
- Generate a high-usage alert when interval consumption per day exceeds a configurable threshold; acknowledgment resolves an alert. Alerts belong to the resident who owned the meter at ingestion.
- Provide an administrator simulator rather than assume a hardware integration exists.

## Work stages

1. Restore API/build consistency and validation.
2. Secure APIs and complete onboarding.
3. Persist readings and calculate consumption; wire resident screens and alerts.
4. Add reproducible migrations, demo data, test configuration and CI.
5. Verify checks and document setup, APIs, acceptance steps and limitations.

Verification outcomes and deviations will be recorded below as work completes.

## Implementation completed

### Baseline/API consistency

- Repaired moved validation imports, function/object mismatches and registration area loading.
- Replaced the undeclared Axios dependency with a shared Fetch client. Standardized request paths to the backend's existing routes and added session credentials, CSRF, structured/network errors and session-expiry handling.
- Converted usage user IDs from Java integers to 13-digit strings across entity, factory, repository, service, controller and tests. Fixed the factory ID rule and nonfinite-number validation.
- Removed obsolete plaintext domain login and password-query paths; authentication goes through BCrypt.

### Security and onboarding

- Added Spring Security with server-side sessions, session fixation protection, CSRF on mutations, explicit exact-origin credentialed CORS and resident/admin boundaries. No generic CRUD endpoint is resident-readable.
- New roles and authentication timestamps are server-controlled; new accounts cannot self-promote. User/meter optimistic versions protect concurrent updates; fresh account creation uses new-entity semantics rather than merging an existing identity.
- Registration claims an existing unassigned meter in the matching area transactionally. Meter locks and database uniqueness prevent ownership transfer or multiple active assignments. Provisioning normalizes numbers and starts counters/ownership at server defaults.
- Added session restoration and sign-out. Resident profile DTOs preserve identity, role and area; address/password updates are validated.

### Monitoring and alerts

- Added retained `MeterReading` history with per-meter/day uniqueness, finite nonnegative cumulative counters, chronological timestamps and rejected future/decreasing/same-day readings.
- Added atomic consumption and threshold alerts from successive readings, weighted measured-day averages, validated date filters and nonoverlapping usage maintenance.
- Added assignment generations so release/reassignment creates a new baseline even for the same owner. Historical data remains with the original account.
- Added session-scoped resident dashboard, owned-alert acknowledgment, profile and meter-claim APIs; generic APIs remain administrative.
- Replaced all dashboard/usage/alert placeholders with live states, a chart and accessible exact-value tables. Account supports profile updates and meter linking. Administration supplies area/meter provisioning, inventory, explicit release confirmation and reading simulation.

### Persistence, setup and delivery

- Added Flyway schema/version migrations, indexes, foreign keys and Hibernate validation instead of automatic schema updates.
- Added isolated test resources and an explicit in-memory seeded demo profile. Added environment-controlled administrator bootstrap with no enabled/default production credentials.
- Added Dockerfiles, a Compose stack, same-origin Nginx forwarding and environment examples. No deployment or existing-data mutation was performed.
- Added GitHub Actions backend H2 verification, frontend tests/lint/build and a MySQL 8.4 service job.
- Expanded repository ignores. Removed previously tracked compiled classes/reports, H2 databases and Finder metadata from the Git index, preserving all local files. These removals are staged; no user application edits were staged or committed.
- Replaced template READMEs and added architecture, API, operations, migration and testing guides plus a read-only legacy-data audit script.

### Verification and fixes found during implementation

- Initial review baseline: frontend build failed; 55/56 backend tests passed on H2 overrides.
- Updated controller tests exercise the actual security chain rather than retaining unauthenticated legacy expectations. Integration fixtures now satisfy foreign keys and isolated transactions replace method-order dependency.
- H2 repository tests initially replaced the configured database with a non-MySQL-mode database; explicitly retaining the isolated configured database fixed migration compatibility.
- Early workflow tests exposed case-sensitive fixture lookup versus normalized meter numbers; fixtures now follow the same normalized contract.
- A test-only Mockito subclass mock maker removes the sandbox-incompatible dynamic attachment requirement.
- Final backend verification, frontend test/lint/build and whitespace results are in `TESTING.md`.
- Packaged demo browser checks confirmed login, calculated consumption, retained history, generated-alert acknowledgment, profile/meter controls, session restoration and logout. Only synthetic in-memory demo data was changed.

### Explicit limits

MySQL/Docker and hosted deployment were not executed locally because the required services are not installed. CI configuration covers MySQL, but successful remote execution is not claimed. Existing data needs the documented backup/audit/mapping procedure; old integer IDs cannot be guessed into valid identities. Hardware protocols, billing, recovery/email/SMS, municipal identity verification and multi-instance session storage remain explicit integration boundaries rather than implied completed features.

### Final browser refinements

- Browser QA exposed sibling flex layout on the administrator switch; a shared page-content column now keeps navigation, errors and content aligned. Form controls now use the same readable sizing as authentication forms.
- Added a 15-second request timeout with explicit retryable feedback.
- The test server was restarted after final packaging; rebuilding an executable JAR while that same JAR is running can invalidate lazily loaded classes. No application/data migration issue was inferred from that transient test-process failure.

- Finalized demo administration browser test succeeded: submitting 1150 kWh at 09:00 on 4 November 2026 for CT-DEMO-001 updated inventory from 1100 to 1150 and returned the expected success message. Evidence is saved under `docs/screenshots/`. The demo is left running at http://127.0.0.1:15173 with only synthetic in-memory data.
- Final checks: 42 backend tests with no failures/errors and a packaged JAR; 4 frontend tests; clean lint; successful production build; clean Git whitespace check.

## Follow-up: restore local MySQL credentials

At the user's request, restored the original direct-run MySQL fallback username/password (`root` / `password`) after the empty-password default caused an access-denied error. Environment variable overrides remain supported, MySQL remains the default database, and the optional demo profile and Compose configuration are unchanged. Updated the operations configuration reference. No database contents were modified.

## Follow-up: existing MySQL schema migration

The user's startup log showed Flyway rejecting the populated `emsystem` schema because it had no history table. A read-only JDBC inspection identified MySQL 8.0.46, confirmed the V1 column layout, and found 1 user, 8 zones, 1 meter, 0 usage records and 0 alerts. Relationship, ID-format, normalization and empty-usage preflight checks all passed.

Before changing the database, a private SQL backup of all five original tables and rows was created. The durable local copy is `.local-backups/emsystem-before-flyway-20261104.sql` (file mode 600, directory mode 700, ignored by Git). It contains private account data and must not be committed or shared.

With approval, the existing schema was baselined at version 1 using a one-time command-line override. Flyway successfully applied V2 and V3 without deleting rows. Hibernate schema validation completed and the packaged backend started against MySQL on temporary port 18081. The verification instance was then stopped. Automatic baseline-on-migrate remains disabled in source configuration; ordinary future starts use the recorded schema history.

This verifies the actual existing-database upgrade and application startup on MySQL 8.0.46. It does not claim execution of the entire integration test suite against MySQL or of Docker/CI.

## Follow-up: seed unassigned development meters

Approved by the user after discussing a repeatable, explicitly enabled development seed. Read-only MySQL inspection confirmed none of CT-0001001 through CT-0001005 existed and identified the existing Bellville area as ID 7 (Northern Suburbs).

Added `MeterSeedService` and the conditional `DevelopmentMeterSeed` startup runner. The flag defaults off, requires an existing area ID and creates five fixed meter/property references transactionally. Existing numbers are preserved regardless of owner, area or readings; no seed data is embedded in schema migrations. No account credentials are created.

Added three integration tests exercising default-disabled behavior, initial inventory and repeated seeding after assignment/readings, and invalid-area rejection. `mvn verify` passed with 45 tests and no failures/errors. Ran the finalized seed against local MySQL with explicit area 7 and a temporary backend port. All five rows committed as unassigned meters; existing user/meter data was preserved. The temporary seed server was stopped after verification.

Documented the five numbers, property references, area, registration instructions and repeat command in `docs/DEVELOPMENT-METERS.md`, linked from the README and operations guide. Normal backend startup remains MySQL with the seed disabled.

## Municipal portal phase: design and implementation

Approved following the discussion of separate resident/municipal workspaces and the first municipal feature set. Retained the single React/Spring Boot system and MySQL defaults; no user roles were automatically changed. Existing user edits, including launch configuration and Actuator dependency, were preserved.

- Added shared sign-in with role-aware landing pages, history/back/forward navigation and protected deep links. Residents use `/resident` with bottom navigation; ADMIN staff use `/municipal` with a dedicated responsive sidebar/header and sign-out. The previous Administration toggle/resident landing for staff is removed.
- Added `/api/resident` aliases for browser traffic and `/api/municipal` staff APIs; restricted resident APIs to RESIDENT and staff APIs to ADMIN independently of UI routing. Updated Vite/Nginx to proxy `/api` and serve both portal URL trees as frontend routes.
- Added a date-filtered municipal overview, area comparison, resident/meter/queue counts, active/faulty/unassigned inventory and missing/stale reading attention. Data freshness is not represented as verified connectivity.
- Added server-filtered paginated inventory, meter detail/history, status controls with reasons, and assignment release. Faulty/retired meters reject ingestion and assignment; assigned meters cannot be retired without release.
- New registration now atomically creates an account and PENDING meter-link request, retaining signed-in access to request status. Existing residents can submit requests from Account. Staff review address/property/area and approve/reject with a required reason. Unique pending reservations and locks prevent competing requests and repeated reviews; rejected registration rolls back its account insert. Existing assignments were not converted or revoked.
- Added independently resolved municipal alerts. Resident acknowledgment remains unchanged; row locks/optimistic alert versions prevent concurrent state loss.
- Added transactional append-only application audit events for account/profile, provisioning, assignment/release/status, readings, request reviews, usage maintenance, manual alerts and municipal resolution. Credentials and profile contact/address values are excluded from generated audit messages.
- V4 adds approval/audit tables, statuses and resolution fields, and preserves consumption's area at ingestion. Historical snapshots are initialized from the current meter area at upgrade; undocumented older moves cannot be reconstructed.

### Verification and database handling

The local MySQL database was backed up read-only to `.local-backups/emsystem-before-municipal-v4-20261104.sql` before migration (private mode 600, Git ignored). At backup it contained 2 users, 6 meters, 8 zones and no readings/usage/alerts. V4 applied successfully, preserving existing records. Initial MySQL schema validation exposed Hibernate's native enum expectation versus portable VARCHAR migration columns; explicit VARCHAR enum mappings corrected this without editing the already applied migration. Subsequent normal MySQL startup validated the recorded migration and started successfully on temporary port 18082; that verification process was stopped. The user's original backend process was not replaced and must be restarted for the new routes/workflow.

The complete backend suite and frontend routing/service checks are run against the new workflow. Browser verification uses a separate disposable demo database, never production accounts/assignments. The executable demo JAR was copied outside the build directory so packaging cannot invalidate a running test process. Detailed results and screenshots are appended after final acceptance checks.

### Final municipal verification

`mvn verify` completed with 55 passing tests and executable packaging. Frontend service/routing tests passed (7), lint passed, production build passed and `git diff --check` was clean. The final schema/status Java mappings were validated against the real MySQL schema; no Flyway history repair, edited applied migration or disabled schema validation was used.

Browser checks confirmed dedicated staff navigation, URL refresh, inventory detail/history, new resident registration landing in its own portal, pending request feedback, and cross-portal resident redirection. A synthetic request for CT-DEMO-002 was approved in the disposable demo with a reason. It disappeared from Pending and both METER_ASSIGNED and METER_LINK_APPROVED appeared in Audit history under the demo administrator ID. Screenshots are linked from the municipal guide. No real MySQL user role or meter assignment was changed by these browser checks.

The original backend process remains the user's responsibility to restart to load the new controllers/approval logic; the temporary MySQL verification server was stopped. A separate demo server/frontend were left available for review. Maintenance work orders, investigation assignment, additional staff roles, reports and hardware connectivity remain explicitly outside this first municipal phase.

## Follow-up: three staff and five resident test accounts

At the user's explicit request, populated the existing local MySQL database with three synthetic ADMIN staff accounts and five RESIDENT accounts. Login IDs, names, emails and initial passwords are listed in `docs/TEST-ACCOUNTS.md`. Existing user credentials and roles were preserved.

Added an opt-in `DevelopmentAccountSeed` runner backed by a transactional `DevelopmentAccountSeedService`. Normal startup defaults to disabled; an existing area ID is required. New accounts use the normal BCrypt hashing service; only explicitly created synthetic staff accounts are promoted to ADMIN in this seed and audited. Matching existing seed accounts are skipped without resets, while conflicting IDs/emails/roles/provisioning cause rollback. The new TEST_ACCOUNT_SEEDED action is available in the audit filter.

Read-only preflight confirmed Bellville / Northern Suburbs, area 7, and no conflicts with reserved account IDs, emails or meter references. Before mutation, all existing MySQL tables were backed up to `.local-backups/emsystem-before-account-seed-20261104.sql` (private mode 600, ignored by Git). The database initially had two resident users, six meters, eight areas and no usage/readings/alerts/pending requests.

Seeded dedicated meters CT-0002001–CT-0002005, preserving earlier inventory. Residents 1–4 have explicitly approved synthetic requests, four cumulative readings and three consumption intervals each; Resident 5 has a pending approval request and an unassigned meter. This produces 284 kWh of sample usage and four high-usage alerts at the configured default threshold. All sample data committed in one transaction.

Verification: backend `mvn verify` passed **59 tests** (four new account-seed integration tests), frontend lint/build passed, and whitespace checks passed. Real HTTP/API verification authenticated all eight MySQL accounts using CSRF/session cookies, checked restored identity/role, correct dashboard access, cross-role 403 protection and logout. Resident usage totals matched 27, 42, 80 and 135 kWh; the fifth resident remained pending. The municipal summary reported seven total residents including the two existing users, eleven meters, six assignments, one pending request, four alerts and 284 kWh. No secrets were printed in runtime/audit logs.

The temporary seeding/verification server was stopped. Normal MySQL startup does not require seed flags and will not reset these accounts. The credentials sheet and repeat-seed instructions are linked from the README and operations guide.

## Frontend redesign and light-blue revision — 5 November 2026

Redesigned both portals using the supplied screenshots as visual references, then revised the first iteration after the user requested a more distinct system identity, light blue instead of green, and a blend with the original interface. Restored the practical statistics-first hierarchy, full-width resident bottom navigation and navy municipal sidebar with light-blue selections. Removed the dominant house illustration and liquid gauge from dashboards. Kept restrained rounded cards, interactive charts, smaller distribution graphics and a simple flat meter schematic in supporting views.

Created reusable local SVG icons, metric cards, accessible segmented controls, animated values with reduced-motion support, assignment gauge, distribution ring and keyboard-operable line/bar chart. Resident Overview, Usage, Alerts and Account and the municipal Overview use these components; shared styling also covers existing municipal forms/tables. No additional runtime dependencies were added.

Added tested energy calculations for Johannesburg calendar dates, complete-interval filters, weighted daily averages, monthly groups and distribution totals. Consumption and cumulative counter meanings remain explicit. Reference-image solar/battery/live electrical figures were not fabricated. Backend APIs and MySQL configuration/schema were unchanged in this frontend work.

Verification: 13 frontend tests passed, lint passed, production build passed and whitespace checks passed. Real browser checks with synthetic MySQL accounts covered resident meter-detail navigation, chart mode/keyboard selection, monthly expansion, municipal energy/meter comparison and inventory presentation. Both dashboards and inventory fit a 390 × 844 viewport without page-level horizontal overflow; desktop dashboards were checked at 1280 × 900. Temporary viewport overrides were reset. No profile, approval, alert-resolution or assignment mutations were performed during these checks.

The design rationale, file map, calculation rules, accessibility behavior, repeat-check commands and final blue-theme screenshots are documented in `docs/FRONTEND-DESIGN.md` and linked from the README.

## Assignment-driven meter status — 5 November 2026

Implemented the requested inactive-to-active lifecycle. Newly provisioned meters default to INACTIVE. Both direct administrative assignment and approval of a resident request set the owner and ACTIVE status in the same locked transaction. Release clears the owner and returns an available meter to INACTIVE. Pending/rejected requests leave meters inactive, and request submission now accepts available inactive inventory. INACTIVE meters cannot ingest readings. Existing assignment versions still establish a new reading baseline after release/reassignment, preserving historical billing isolation.

FAULTY and RETIRED remain explicit operational blocks rather than being silently cleared by release or assignment. Staff repair/restoration selects ACTIVE for an assigned meter or INACTIVE for an unassigned meter, with the existing required reason/audit. API guards reject manual activation without an assignment and manual inactivation while assigned. Inventory filtering and detail controls expose INACTIVE and its neutral badge. Existing seed services follow the new lifecycle without resetting seeded owners/history.

Added Flyway V5 without modifying applied migrations. It converts available unassigned ACTIVE rows to INACTIVE, changes the database default and adds an assignment/status CHECK constraint. Backed up all local MySQL tables first to `.local-backups/emsystem-before-meter-lifecycle-20261105.sql` (private mode 600 and Git ignored). Restarted the local backend with the tested executable; V5 applied successfully on MySQL and Hibernate schema validation passed. The updated backend is running on port 8080. Accounts, passwords, assignments, readings and usage history were retained.

Verification: **63 backend tests** passed with executable packaging, including new lifecycle and V4-to-V5 migration regression tests. Tests cover provisioning, pending/approved/rejected requests, release/reassignment and baseline isolation, status bypass rejection, retained operational blocks, migration backfill/default and database rejection of contradictory states. All 13 frontend tests, lint, production build and whitespace checks passed. Browser verification confirmed five unassigned INACTIVE meters, six assigned ACTIVE meters and working INACTIVE inventory filtering. Never-reported active meters now correctly exclude inactive inventory (2 rather than 7); recorded usage remains 284 kWh. Browser verification was read-only except synthetic account sign-in; no real assignment was changed. Screenshot: `docs/screenshots/inactive-meter-inventory.png`.

Updated the API, municipal workflow, migration and development-meter guides with the new rules and deployment requirement. V5 must run with the updated backend; older assignment logic cannot satisfy its new database constraint.


## Presentation dataset replacement — 5 November 2026

At the user's request, replaced known generic test fixtures with realistic fictional accounts and coherent daily usage. Read-only MySQL preflight identified Malesela Modiba and Thabiso as the two existing non-fixture residents. Both user rows, their two meters, passwords, assignments and all linked history were protected and compared byte-for-field before/after within the replacement transaction. Existing areas and append-only audit history were retained. Removed the eight known old fixture accounts and nine removable legacy meters with their dependent current requests/readings/usage/alerts. The development-looking meter assigned to Thabiso was deliberately preserved.

Added an explicit local maintenance script under `scripts/presentation/`, outside application startup and schema migrations. It uses prepared SQL, BCrypt, loopback-only MySQL, row locks, strict fixture identity/ownership checks, a complete private SQL backup, transaction rollback on failure and a protected-record snapshot check. It refuses to reset an existing presentation namespace. Credentials are newly generated, stored in a private mode-600 Git-ignored sheet and excluded from logs/source. No real user's credential was changed.

First executed a full validation with rollback, then applied the dataset in a fresh transaction. Committed-run backup: `.local-backups/emsystem-before-presentation-20261105-145916.sql`. Private login sheet: `.local-backups/presentation-logins-20261105-145916.md`.

Added 3 named fictional ADMIN staff and 24 fictional residents across all eight existing areas, with 32 presentation meters. Nineteen households have cumulative histories (17 complete, 2 stale), one assigned household awaits a first reading, three await approval and one has rejection feedback. Generated 1,715 cumulative readings and 1,696 exact daily usage intervals spanning the baseline of 6 August through 4 November 2026. Five high-use days produce three open and two resolved alerts; two staff-only inspection examples produce two additional open alerts. Those inspection examples are synthetic records, not claims of IoT/AI detection.

Final database totals: 26 residents, 3 staff, 34 meters, 22 assigned ACTIVE, 9 unassigned INACTIVE, 2 FAULTY, 1 RETIRED, 3 pending requests and 5 open municipal alerts. Default November consumption: 976.13 kWh. API verification authenticated all 27 new accounts and checked roles, cross-role protection, histories, request status, totals and logout. Protected users were not logged into. Browser verification used only fictional accounts and did not mutate approvals, alerts or profiles. Existing user-run backend/frontend processes were left running without restart.

Documented the current data, login-sheet location, demonstration walkthrough, date/freshness limits, maintenance safeguards and recovery procedure in `docs/PRESENTATION-DATA.md`. Marked the older test account/development meter guides as superseded locally.


## Architecture and sequence diagrams — 5 November 2026

Created current-system architecture and registration/approval/reading sequence diagrams in `docs/diagrams/`, with SVG and PNG exports and editable Mermaid definitions. The architecture distinguishes implemented React/Spring Boot/MySQL layers from the planned IoT, connected-grid and AI/maintenance extensions. The sequence follows CSRF retrieval, resident registration with a pending inactive meter, staff approval/activation, ADMIN reading ingestion and resident-scoped dashboard retrieval. Reviewed against the actual controllers, security rules, services and schema. Added interpretation/source notes and corrected the architecture guide's superseded pre-V5 statement about reading unassigned meters. No runtime, schema, application behavior or user data changed.


## Municipal frontend simplification — 5 November 2026

Responding to the user's request for a cleaner, less crowded interface, replaced the municipal Overview's repeated card/gauge/chart arrangements with one compact four-value summary, one sortable area consumption table with subtle bars and a narrow operational column. Exact area values and current meter counts now share the same table. Meter-attention links remain directly accessible. Date selection and alert review appear on demand rather than adding permanent form/card clutter. The existing resolution endpoint, reason requirement, error reporting and disabled-save behavior remain in use. Staff-only inspection alerts no longer show an irrelevant resident-acknowledgment message.

Removed the municipal sidebar slogan/support panel, extra portal badge, avatar and active-link dot. Introduced a white sidebar with light-blue selection, modest headings, flatter borders and smaller panel radii across municipal screens. Styles are scoped to the municipal shell and `ops-` classes, preserving the resident layout and shared functions. No backend, data/schema, approval, meter lifecycle or authentication change was made.

The date form reads submitted FormData to apply the actual date fields consistently, preserves invalid selections for correction and reports chronological errors. Area table headers retain meter/energy sorting with accessible sort state. Alert details use native disclosures; a Show all toggle reveals the remaining returned alerts, with the backend limit disclosed if applicable.

Verification: frontend lint, production build, all 13 existing tests and `git diff --check` passed. Browser checks with the fictional staff account covered October filtering (7,721.23 kWh), invalid dates, current-month reset (976.13 kWh), both area sort orders, expanded alerts and the review form, faulty-meter navigation and the alerts anchor. Tested 1280 × 900 and 390 × 844 with no page-level horizontal overflow, including the phone date editor. Temporary viewport override reset. No business-data mutations were performed during verification. Updated `docs/FRONTEND-DESIGN.md`; final images are `docs/screenshots/clean-municipal-desktop.png` and `clean-municipal-mobile.png`.


## Resident frontend simplification — 5 November 2026

Applied the user-approved municipal visual direction to the resident portal. Overview now uses a shared compact summary strip, a single interactive consumption chart and a small meter/recent-alert column. Removed the duplicate usage ring, interval-share graphic, second alert-count panel and meter illustration. Replaced the separate meter-tab view with an inline native disclosure preserving property reference, timestamp and reading-history access. Empty and pending accounts show appropriate guidance and unavailable measurement markers rather than implied measured zeros.

Added `ResidentSummary.jsx` for Overview/Usage, simplified chart fills and empty-state text while retaining line/bar and keyboard selection, and moved Usage date filters behind an explicit editor. Submitted dates use FormData with chronology validation and an All time reset. Monthly and cumulative histories retain their full data. Alerts and Account use quiet panels, straightforward copy and the same light-blue accents. Removed decorative avatar/illustration/privacy-card treatments while preserving acknowledgment, profile/password, meter request and logout controls. No endpoint, authentication, schema, database or meter-lifecycle behavior changed.

Styles are scoped to `.resident-app` and `resident-` classes. Kept full-width bottom navigation, reduced headings and panel radii, and corrected phone flex alignment so both stacked side panels stretch to the available width. Account and date inputs keep 16px text on phones. The municipal layout remains unchanged by the resident selectors.

Verification: frontend lint, production build, all 13 existing tests and whitespace checks passed. Browser checks used fictional residents Zanele Dlamini and Sibusiso Zulu. Verified 7-/30-day/all-time totals (84.41 / 298.85 / 839.27 kWh), chart mode and keyboard selection (3 November, 37.37 kWh), meter disclosure, October filtering (292.08 kWh), chronology error, all-time reset, 31 October interval rows and all 91 cumulative readings. Checked acknowledged-alert empty state and unchanged account/request fields. Pending approval retains the empty chart and unavailable measurement markers. No business-data mutations were performed apart from normal synthetic-account sign-in/out telemetry.

Checked 1280 × 900 desktop and 390 × 844 phone layouts. Overview, date form and Account had no page-level horizontal overflow. Both phone side panels measured 358px, matching their content column. Reset the temporary viewport and left the populated resident preview available. Updated `docs/FRONTEND-DESIGN.md`; final captures are `docs/screenshots/clean-resident-desktop.png` and `clean-resident-mobile.png`.


## Complete system documentation — 5 November 2026 baseline

Completed the supplied `EMS Documentation.docx` as an updated copy under `docs/documentation/`, retaining the original document outside the repository. Reviewed the existing report, research proposal, source code, configuration, migrations and project guides. Replaced outdated prototype statements about disconnected screens, local-only screen state, Java 17, the old entity set and 20 tests with the current implementation. Added methodology/requirements, architecture and two sequence figures, current portal screenshots and user guides, business rules, database integrity/migrations, a physical data dictionary, session/CSRF/API contracts, security, setup/deployment, backup/recovery, troubleshooting, test evidence, synthetic results, learning and handover references.

The report explicitly separates delivered household-meter monitoring and deterministic alerts from proposed live IoT, distribution topology, equipment condition monitoring and evaluated predictive maintenance. It does not invent completed interviews, field observations, participant evaluation, model accuracy, hardware integration or hosted deployment. Real credentials and password hashes are not included. The synthetic snapshot and the actual verification limits remain explicit.

Refreshed verification using Java 21: offline Maven verify passed **63 backend tests** with no failures/errors/skips and packaged the JAR. Tests used isolated H2 with the migrations and security chain, not persistent MySQL. All **13 frontend tests**, lint and the production build passed; Vite reported 8.1.4. No application source, persistent database, accounts or server lifecycle changed for this documentation task.

Authored the Word report with the bundled document runtime and retained the source content, repeatable builder, report-sized diagrams and page map. The final report has **42 physical pages**, 14 main sections, two appendices, 32 tables and six figures. Three native Word comments identify substantial corrections. Removed the old unused screenshots from the Word package. Rendered with bundled LibreOffice and visually inspected every page; corrected a table pagination issue, diagram label wrapping and code-font fallback, then re-rendered and rechecked the changed pages. The remaining 35 page images matched the inspected render exactly. Verified every table cell against the final PDF text, all 16 chapter page references/bookmark links, archive integrity, six image descriptions and the unchanged original-document hash. The document accessibility audit reported zero high, medium or low findings. Temporary PDF/PNG review artifacts remain outside the deliverable folder. Added a root README link to the completed report.


## Presentation architecture slide — 7 November 2026

Added one brief System Architecture slide after Current Prototype in a new copy of the completed presentation. It explains the React portals, secured Spring Boot API and MySQL persistence with Flyway, and identifies the controlled reading API as current input. Matched the existing Impact/Arial typography, beige background and original blue stripe. The new slide is editable text. Preserved all eleven existing slide XML parts and their assets unchanged. Split the existing prototype speaker slot into 35 seconds for the prototype and 25 seconds for architecture, retaining the seven-minute target and subsequent timing cues. The older standalone speaker-script files remain the original eleven-slide versions.

Authored the new slide with the bundled Artifact Tool and inserted it into the original OOXML package to preserve the existing design. Package integrity, first-party import, twelve-slide count and reference-font checks passed. Rendered all slides, checked the new slide at full size and scanned the whole deck for unintended changes. Validator boundary warnings concern existing template geometry and did not require changing the original slides. Saved the updated deck as `docs/presentation/output/Capstone presentation - with architecture.pptx`. No application or database change.


## Presentation significance and benefits — 12 November 2026

Filled the supplied deck's empty slide 8 immediately before Thank you. Added concise significance and benefits for residents, municipal staff and accountability, with IoT/predictive-maintenance benefits explicitly conditional on future integration. Matched the supplied beige background, blue stripe and Impact/Arial typography. Saved an updated copy under `docs/presentation/output/Capestone Presenation - benefits added.pptx`. The original source remains intact.

Authored editable slide content with the bundled Artifact Tool and merged only the new slide content into the original package. Confirmed slide8.xml is the only changed package entry; all other slides, notes, relationships and assets are byte-identical. The final nine-slide package passed structural, layout and font checks and first-party import. Rendered every slide, inspected the changed slide at full size and scanned the deck. Existing template/image boundary warnings did not require changes outside the requested slide. No runtime or database changes.


## Latest presentation speaker script — 13 November 2026

Created a new Word and Markdown script for the latest nine-slide deck with the benefits slide. The spoken script is 850 words, with seven-minute timing allocations and separate non-spoken cues for all nine slides. Explained the resident and municipal screenshots and kept research collection, live IoT and evaluated AI as planned activities. Flagged the slide 2 revenue-loss citation discrepancy against the earlier proposal; the spoken text avoids that figure. Preserved the presentation and older scripts. Rendered and visually inspected all four Word pages, removed the inherited title border, and re-rendered. The revised first page was rechecked and the remaining page images matched the inspected render. No application or database change.
