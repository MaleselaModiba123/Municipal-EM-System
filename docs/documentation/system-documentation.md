# 1 System overview

## Purpose and scope

The Municipal Electricity Monitoring System provides a working resident portal and a separate municipal staff portal for monitoring recorded household electricity consumption. Residents can inspect their usage, acknowledge alerts, maintain their profile and track a meter-link request. Municipal staff can compare consumption by area, manage meter inventory, approve requests, record readings, review alerts and inspect an audit trail.

This report documents the implemented system at the 5 November 2026 baseline. It covers the development method, requirements, architecture, interface, business rules, database, APIs, security, installation, operation, testing and future work. It is intended for the project examiner, a developer taking over the code and a staff member demonstrating or operating the application.

The system is a functioning software prototype backed by MySQL. Its presentation measurements are synthetic. It has no connected IoT hardware, trained AI model or verified municipal network feed. Its current municipal view aggregates household meter records by area; it does not yet model the complete distribution grid. This distinction determines how its results should be interpreted.

## Project aim and delivery status

The research proposal aims to develop an electricity monitoring system using IoT and AI to support more reliable municipal distribution. The current application establishes the account, meter, data-ingestion and monitoring foundation for that aim. Full distribution monitoring and predictive maintenance remain subsequent development phases.

| Capability | Current position |
| --- | --- |
| Resident consumption monitoring | Implemented using cumulative meter readings and derived intervals |
| Separate municipal workspace | Implemented with ADMIN access, area reporting and operational queues |
| Meter onboarding and ownership | Implemented through provisioned inventory and staff approvals |
| Alerts | Implemented threshold alerts and manually recorded inspection notices |
| Reading collection | Controlled ADMIN form and HTTP API; no automatic hardware feed |
| Data persistence and traceability | MySQL, five Flyway migrations, historical ownership and application audit events |
| Whole-grid visibility | Planned asset register, topology, equipment telemetry and event correlation |
| Predictive maintenance | Planned model development and field validation; no prediction output currently exists |

## Users and responsibilities

RESIDENT and ADMIN are the only implemented roles. A public visitor can view available municipal areas, register or sign in. A resident can access only their own dashboard, readings, profile, requests and alerts. An administrator can access the municipal workspace and privileged maintenance APIs. Staff names such as inspector or reporting officer in the demonstration data do not create additional permission levels.

Staff must verify property entitlement through an appropriate external process before approving a meter link. A 13-digit user ID and knowledge of a printed meter number are not proof of identity or ownership. The application checks identifier format and the consistency of the request, rather than performing national-ID verification.

## Reading the report

Sections 2 to 4 explain the development approach and architecture. Sections 5 to 9 document the interface, business rules, database, API and security. Sections 10 and 11 provide operating and verification procedures. Sections 12 and 13 explain the results, learning and outstanding work. Section 14 provides troubleshooting and handover references. Appendix A is the physical data dictionary and Appendix B is the API catalogue.

Evidence basis: the supplied documentation and research proposal, current application source, database migrations, repository guides, recorded browser checks and the verification run described in Section 11. The source register in Section 14 identifies these materials.

## Key terms

| Term | Meaning in this system |
| --- | --- |
| Cumulative counter | Total recorded meter energy in kWh up to a reading |
| Consumption interval | Difference between eligible cumulative readings over the stored dates |
| Measured days | Days represented by an accepted interval, used in the weighted average |
| Assignment generation | Counter distinguishing successive ownership periods of a meter |
| Zone or area | Municipal reporting area; not a connected electrical feeder topology |
| Active resident alert | Unacknowledged notice; separate from municipal unresolved status |
| Stale reading | Last recorded data older than the configured cutoff; not a confirmed outage |
| IoT | Connected device telemetry, planned rather than currently attached hardware |
| Predictive maintenance | Condition-based advance warning and maintenance planning, still future work |

# 2 Methodology and system requirements

## Relationship to the research proposal

The proposal describes a mixed-method case study with planned document analysis, interviews, questionnaires and observations. Software verification supports claims about implemented behaviour and synthetic scenarios. It does not establish completed municipal interviews, participant testing, field deployment or predictive-model evaluation.

The first objective concerns existing municipal practices, which still require field evidence to validate local requirements. The second concerns IoT and AI: the reading boundary and data model provide their integration foundation. The third concerns system development: the portals, database and controlled workflow are delivered; live devices and evaluated AI are outstanding.

## Development method

Development proceeded incrementally. The initial domain, factory, repository and service layers were extended with REST controllers and a connected React interface. Security, transactional reading calculations, migrations and automated tests were then added. Municipal workflows introduced approvals, independent alert resolution and auditing. Meter status was subsequently tied to assignment, followed by synthetic presentation data and simpler portal layouts.

Each feature was checked at the relevant boundary: domain and service tests for validation and calculations, secured controller tests for authorization and transactions, frontend tests for requests and date calculations, and browser checks for navigation and usability. Feedback on visual density led to a restrained light-blue design, compact summaries and fewer competing dashboard elements.

## Functional requirements

| ID | Requirement and acceptance condition |
| --- | --- |
| FR01 | Register a resident with a unique 13-digit string ID, email, full address, area and provisioned meter; create a pending request atomically |
| FR02 | Authenticate through a server session; restore the session after refresh and invalidate it on sign-out |
| FR03 | Route residents and staff to separate workspaces and independently enforce the same separation at the API |
| FR04 | Let staff provision areas and unassigned meters with unique meter and property references |
| FR05 | Let staff approve or reject requests with a reason; approval assigns and activates an eligible meter |
| FR06 | Keep available unassigned meters INACTIVE; preserve FAULTY and RETIRED operational blocks |
| FR07 | Accept validated chronological cumulative readings through an ADMIN-only interface |
| FR08 | Derive consumption only between eligible readings in the same ownership generation; retain original history after reassignment |
| FR09 | Display consumption, weighted daily averages, exact intervals and cumulative history without inventing missing measurements |
| FR10 | Create a HIGH_USAGE alert when average measured daily use exceeds the configured threshold |
| FR11 | Allow resident acknowledgment and separate municipal resolution, retaining both histories |
| FR12 | Support date-filtered municipal area totals, inventory filters, meter details, approvals and audit pagination |
| FR13 | Allow residents to update permitted profile fields and an optional password, while protecting identity, area and role |
| FR14 | Record supported administrative and data-changing actions in an application audit trail |

## Quality requirements and evidence limits

| Concern | Implemented measure | Remaining validation |
| --- | --- | --- |
| Correctness | Baseline and interval rules, weighted averages, ownership snapshots, overlap checks | Validate against an authorized real meter feed |
| Security | Session authentication, CSRF, role checks, BCrypt and scoped resident queries | Independent security review, rate limiting and recovery workflow |
| Integrity | Foreign keys, uniqueness, transactions, locks, versions and assignment CHECK | Concurrent-load and deployment-specific failure testing |
| Usability | Responsive portals, visible errors, native controls, keyboard chart inspection | Formal accessibility and representative participant evaluation |
| Maintainability | Layered code, migrations, automated checks and written runbooks | Dependency lifecycle review and operational ownership |
| Performance | Paginated inventory, requests and audit; bounded detail views | Load benchmarks and database-level dashboard aggregation |
| Availability | Persistent MySQL and supplied container configuration | Hosted monitoring, restore drills and shared-session scaling |

These are implemented measures and evaluation tasks, not measured service-level guarantees. No latency target, uptime percentage, AI accuracy or usability score is asserted.

## Data collection and preparation

The fictional presentation dataset covers complete, stale and missing histories, request decisions and selected high-use days. Two staff inspection notices are recorded concerns, not automatic fault detections. Preparation preserved protected users, replaced identified fixtures transactionally after backup/rollback validation, and checked counter differences, dates, ownership, areas and reservations. Section 12 describes the snapshot. These synthetic checks do not validate live municipal telemetry.

# 3 System architecture

## Application structure

One React single-page application presents two role-separated workspaces. The browser uses a shared Fetch client for JSON requests, session cookies, CSRF headers and errors. Vite forwards API requests during development. The supplied deployment configuration uses Nginx to serve the built frontend and forward API requests to Spring Boot.

The backend applies Spring Security before controller execution. Controllers validate transport input and delegate to services. Transactional services implement account, approval, assignment, reading, usage, alert and audit rules. Eight Spring Data JPA repositories persist the domain. Flyway applies versioned schema changes at startup; Hibernate validates the resulting schema rather than changing it automatically.

![Implemented system architecture](assets/architecture-document.png)

Figure 1. Implemented application layers. The local development database is MySQL; isolated H2 is reserved for tests and the explicit demo profile. The diagram is a compact report view of the maintained architecture diagrams.

## Transaction and trust boundaries

The browser is an untrusted client. It cannot choose the authenticated resident identity or grant itself a role. The API derives identity from the authenticated session and rechecks business state on every write. Frontend navigation improves usability but is not an authorization boundary.

Registration, meter-link approval and reading ingestion each use database transactions. Conflicting or invalid state rolls back the operation. Pessimistic meter locks serialize assignment and reading changes; uniqueness constraints provide a final ownership check. Optimistic versions protect supported updates from silently overwriting concurrent edits.

## Registration and approval sequence

An eligible meter must exist before registration. A request reserves an unassigned meter without assigning it. Approval rechecks the request, meter, resident area and single-meter rule, then writes the assignment, ACTIVE status, request decision and audit events together. Rejection records feedback and clears the reservation.

![Meter request and approval sequence](assets/approval-sequence-document.png)

Figure 2. Registration and approval sequence. Staff are already signed in as ADMIN. Modifying calls carry a session-bound CSRF token. A second decision or conflicting claim fails rather than replacing an existing owner.

## Reading ingestion sequence

Staff submit a cumulative kWh counter and municipal timestamp. The service locks the active meter, reads its latest history and validates ordering and counter behaviour. The first reading establishes a baseline. A later eligible reading creates an interval, may create a high-use alert and updates the current counter. These writes and the ingestion audit entry commit together.

![Reading and monitoring sequence](assets/reading-sequence-document.png)

Figure 3. Reading ingestion and resident monitoring. The resident subsequently retrieves data scoped to their session. Current ingestion supports at most one reading per meter per municipal calendar day.

## Deployment boundaries

The usual local development endpoints are the frontend at localhost:5173, backend at localhost:8080 and MySQL at localhost:3306. The supplied Compose stack exposes the frontend at localhost:8081 and keeps backend and database access internal to the stack. Nginx and Compose are supplied deployment options, rather than evidence of a running hosted service.

No device gateway, message broker, time-series database, GIS topology service or model-serving service is currently part of the runtime. Adding them requires explicit interfaces and data contracts, as described in Section 13. The architecture and sequence source files are maintained under docs/diagrams.

# 4 System development

## Technology stack

| Layer | Current technology and use |
| --- | --- |
| Frontend | React 19.2.7 dependency range; JavaScript, HTML and CSS |
| Frontend tooling | Vite 8, React plugin, React compiler configuration and Oxlint; the verified build used Vite 8.1.4 |
| Backend | Spring Boot 3.2.3, Spring MVC and Java 21 |
| Persistence | Spring Data JPA, Hibernate, MySQL Connector/J and MySQL |
| Schema management | Flyway migrations V1 through V5; Hibernate ddl-auto=validate |
| Security | Spring Security, server sessions, CSRF and BCrypt cost 12 |
| Code generation | Lombok 1.18.46 with explicitly configured annotation processing |
| Verification | JUnit, Spring Boot Test, MockMvc, Spring Security Test, H2 and Node test runner |
| Packaging | Maven executable JAR; Vite static build; supplied Docker and Nginx files |

The repository retains Spring Boot 3.2.3. Recording that version does not imply a current security-support assessment. Dependencies need a separate compatibility and security review before a public rollout. The lockfile and Maven dependency resolution determine the exact installed transitive versions.

## Repository structure

| Location | Responsibility |
| --- | --- |
| emsystem/src/main/java/za/ac/cput/domain | Entities, embedded values and meter status |
| emsystem/src/main/java/za/ac/cput/factory | Validated construction helpers |
| emsystem/src/main/java/za/ac/cput/repository | Eight persistence repositories |
| emsystem/src/main/java/za/ac/cput/service | Business rules and transaction boundaries |
| emsystem/src/main/java/za/ac/cput/controller | JSON APIs and consistent error handling |
| emsystem/src/main/java/za/ac/cput/config | Security, CORS, bootstrap and opt-in seeding |
| emsystem/src/main/resources/db/migration | Immutable versioned SQL migrations |
| emsystem/src/test | Isolated backend verification |
| EM System FrontEnd/src | Portal pages, components, hooks, API client and calculation helpers |
| EM System FrontEnd/tests | Request, routing and energy calculation tests |
| docs | Architecture, operations, design, migrations, test evidence and diagrams |
| scripts/presentation | Explicit synthetic data preparation and HTTP verification tools |

## Important implementation decisions

User identifiers are strings rather than generated integers so leading zeroes survive. Address and DateRange are embedded values rather than independent tables. A meter has both a unique meter number and a unique municipal property reference. The property reference is not inferred from the resident's typed address.

The original static factories remain useful for validated entity construction, but they are not the sole validation boundary. DTO validation, transactional services and database constraints also enforce correctness. The factory convention returns null for invalid construction arguments; services and controllers instead return explicit API errors where appropriate.

The repository layer uses JpaRepository and derived queries. It does not implement a competing generic CRUD repository with erasure-conflicting delete signatures. Services use constructor injection. Cross-entity workflows live in services such as MeterLinkService and ReadingService, rather than relying on simple entity helper methods.

## Development challenges and resolutions

Lombok-generated methods were previously missing during compilation with newer JDKs. The Maven compiler now explicitly enables annotation processing and lists the pinned Lombok processor. Java 21 is the project runtime baseline.

Earlier database configuration depended on automatically updated schemas and ambiguous local credentials. The current default is MySQL with environment overrides, Flyway migrations and schema validation. H2 is an explicit isolated test or demo option. It does not replace the persistent MySQL application database.

The first frontend used local screen state and placeholder values. Current navigation uses URLs with reload and browser history support. A shared client restores authentication and obtains real dashboard data. Resident and municipal APIs use separate prefixes, avoiding collisions between browser page routes and JSON routes through the proxy.

# 5 Frontend and user guide

## Interface design

The application is a responsive web application, not a native Android or iOS application. Both portals use a light-blue accent, pale background, white panels, restrained borders and readable numerical summaries. The resident portal retains bottom navigation; municipal staff use a sidebar that becomes compact navigation on smaller screens.

The current design removes the large energy illustration, liquid gauge and repeated distribution graphics. It uses one resident consumption chart and one municipal area table. Data meaning is retained: the interface does not invent solar yield, battery state, voltage, live power or connectivity indicators.

## Sign in and registration

Sign in with the 13-digit user ID and password. A resident lands at /resident; staff land at /municipal. Refresh restores a valid server session. A session expiry returns the user to sign-in. Keep the same browser hostname because localhost and 127.0.0.1 do not share cookies.

To register, enter the user ID, name, email, password, complete address, municipal area and a provisioned available meter number. The selected area must match the meter. Registration signs in the new resident and creates a pending request; it does not immediately assign or activate the meter. Account displays the request decision and municipal feedback.

| Input | Validation |
| --- | --- |
| User ID | Exactly 13 digits, stored as a string; format validation only |
| Password | At least 8 characters with a letter and a number; backend also enforces BCrypt input-byte limits |
| Email | Required valid format, trimmed and lowercased, unique |
| Name | Required nonblank value |
| Address | Street number, street name, suburb, city and four-digit postal code required |
| Area and meter | Existing provisioned records; matching area, availability and eligibility checked on the server |

Validation feedback appears beside relevant fields or in the form response. Password fields support showing and hiding the value. Client checks improve feedback; server checks remain authoritative.

:::page
## Resident overview

Overview shows consumption, the weighted daily average, the all-time meter counter and alerts to acknowledge. Select 7 days, 30 days or all recorded intervals to change consumption and the chart. The counter remains cumulative and all-time. Missing measurements appear as dashes rather than an apparent measured zero.

The main chart supports Line and Bars. Select a point or use Arrow keys, Home and End to inspect an interval. Up to 14 recent intervals are plotted; the Usage page supplies the complete exact history. The meter panel shows the meter number, status and last-reading date, with a disclosure for property and timestamp details. The recent-alert list links to the full Alerts page.

![Current resident dashboard](../screenshots/clean-resident-desktop.png)

Figure 4. Current resident Overview using Zanele Dlamini's fictional presentation account. The 30-day total is 298.85 kWh and the cumulative meter counter is 6,012.54 kWh at the captured snapshot.

:::page
## Usage and exact history

Open Usage for the shared summary strip, chart, monthly breakdown and cumulative reading history. Change dates reveals the start/end editor; Apply requires both dates in chronological order. All time clears the consumption filter. Only complete intervals contained in the range are included. Expanding a month shows the actual interval dates and values. Reading history remains all-time and distinguishes the counter from consumption.

Monthly groups use the interval end month. A multi-day interval that spans a month boundary is not divided into invented daily measurements. This matters when interpreting month totals from sparse readings.

## Alerts and Account

Alerts can be filtered to All alerts, To acknowledge or Acknowledged. Acknowledge alert marks the resident's notice as read while retaining it. Municipal review and resolution feedback are separate; acknowledgment does not close the staff investigation.

Account shows identity, editable profile fields and the meter or request state. To change a profile, edit the allowed fields and save. Leave the optional password blank to retain it. Residents cannot edit their ID, role or municipal area through this form. A resident without an assigned meter can request an eligible meter; pending requests suppress duplicate submissions. A rejected resident can read the feedback and submit another eligible request.

## Municipal overview

The staff summary shows residents, meters, pending approvals and unresolved municipal alerts. Assignment counts appear with the meter total. The area consumption table combines exact kWh values, meter counts and small blue bars; sorting changes the comparison. Selecting an area opens the corresponding inventory filter.

Change dates edits the report period; This month restores the default month-to-date report. Consumption respects whole-interval filtering. Inventory, request and alert counts remain current, independent of the chosen consumption period.

:::page
## Municipal dashboard view

![Current municipal dashboard](../screenshots/clean-municipal-desktop.png)

Figure 5. Current municipal Overview with the prepared synthetic dataset. Meter attention indicates recorded faults or data freshness concerns, not a confirmed view of cable continuity or network connectivity.

:::page
## Municipal operational workflow

1. Open Meter inventory to search by meter/property reference and filter by area, status, assignment or reading state. Pagination defaults to 20 records, with an API maximum of 100.
2. Open a meter to inspect owner, status, recent readings and usage. Detail responses contain the latest 100 readings and latest 100 consumption intervals.
3. Open Approvals, inspect the resident address and provisioned property, verify entitlement externally, and approve or reject with a reason. Do not approve solely because the numbers match.
4. Use Operations to provision areas/meters and submit controlled readings. Enter municipal local timestamps and cumulative kWh, rather than interval consumption.
5. Use meter detail to release an assignment or change a permitted status with a reason. Release preserves history. Repair must restore an assigned meter to ACTIVE or an unassigned meter to INACTIVE.
6. Expand a municipal alert to read the full message and provide a resolution note. Resolution and resident acknowledgment remain independent.
7. Open Audit history to filter by exact actor/action and inspect recorded changes. Sign out when the review is complete.

Only ADMIN is currently available for staff, so all staff accounts share these privileges. A production municipal workflow needs more granular roles and separation of duties.

## Responsive behaviour and accessibility

Desktop checks used 1280 by 900 pixels and phone checks used 390 by 844 pixels. Summaries become two columns and work areas stack on phones. Wide inventory tables scroll within their container. Native disclosures and date controls, labelled form fields, visible focus styles and keyboard chart inspection support basic accessibility. These checks are not a formal accessibility certification or a participant usability study.

# 6 Backend and business rules

## Meter assignment lifecycle

| State | Assignment and permitted behaviour |
| --- | --- |
| INACTIVE | Available unassigned meter; can receive an eligible request; rejects readings |
| ACTIVE | Assigned to a resident; accepts validated readings |
| FAULTY | Operational block; rejects new assignment and readings; may retain an owner while under investigation |
| RETIRED | Removed from use; rejects assignment and readings; service requires release before retirement |

Provisioning starts unassigned and INACTIVE. A pending or rejected request does not activate a meter. Assignment, including approved onboarding, changes an eligible meter to ACTIVE atomically. Releasing an available meter makes it INACTIVE. Releasing a blocked meter preserves FAULTY or RETIRED rather than silently clearing the block.

Manual status controls cannot set an unassigned meter ACTIVE or an assigned meter INACTIVE. Repair/restoration requires a reason and must choose the status consistent with ownership. Database migration V5 additionally enforces ACTIVE with an owner and INACTIVE without an owner. FAULTY and RETIRED are separate operational exceptions; the service applies the additional retirement rule.

Meter numbers are trimmed and uppercased. The database enforces distinct meter/property references, one owner per meter and at most one assigned meter per user. Assigned meters cannot move area before release. Assigned meters and meters with reading history cannot be deleted through normal service operations.

## Meter-link requests

Requests have PENDING, APPROVED or REJECTED status. Only one pending request per resident and meter is allowed, enforced through nullable unique reservation columns and locks. Approval revalidates all state before assignment. A second review returns a conflict. Rejection retains the reason and frees the reservation. Existing assignments do not need retrospective approvals.

There is no automatic request expiry or resident cancellation in this phase. A direct administrative override may make an older pending request impossible to approve; staff should reject that request with an explanation. It must not be used to transfer ownership silently.

## Reading validation

Each reading contains a meter ID, finite nonnegative cumulative kWh and a timestamp interpreted as Africa/Johannesburg local wall-clock time. A timestamp more than one minute in the future is rejected. The meter must be ACTIVE. There may be at most one reading per calendar day, and every later reading must have a later date and a counter no lower than the previous reading.

Same-day duplicates and out-of-order readings return a conflict. Decreasing counters require an explicit administrative reconciliation or meter replacement process; the ingestion service does not manufacture negative consumption. A new resident assignment establishes a fresh baseline even when the meter returns to a former resident.

## Consumption and average calculations

For consecutive readings in the same ownership generation, consumption is the current cumulative counter minus the previous counter. The interval begins the day after the previous reading date and ends on the current reading date. Measured days are the inclusive length of that interval. The first reading produces no usage record.

For example, 100 kWh on 1 June followed by 160 kWh on 4 June produces 60 kWh for 2 to 4 June. The measured interval is three days and the daily average is 20 kWh. The system cannot identify which of those days consumed more electricity.

For a collection of intervals, the daily average is total consumption divided by total measured days. It is not the mean of interval totals or an unweighted mean of interval averages. Missing days are not treated as measured zeros. An accepted equal counter can produce a measured zero-consumption interval; an absence of readings is a different state.

Date filters include only complete intervals within both boundaries. They do not prorate a partial interval. Historical readings, current cumulative counter and alerts remain all-time when a consumption filter is active. Administrative usage corrections must have valid ownership, dates and finite values, and must not overlap another interval for the meter. Ingestion also rejects overlap with such maintained records.

## Alert behaviour

Reading ingestion creates HIGH_USAGE when the interval's average daily consumption is strictly greater than DAILY_KWH_THRESHOLD, which defaults to 30 kWh/day. A value equal to 30 does not exceed the default threshold. Each qualifying interval can create an alert; there is no cross-interval suppression.

Resident acknowledgment is idempotent and retains the notice and acknowledgment time. Staff resolution records a separate actor, time and required note. Resolving an alert does not acknowledge it for a resident, and acknowledgment does not resolve it for staff. Legacy alerts without a recipient remain staff-visible rather than being broadcast to residents. New manual alerts require an existing recipient; an optional meter reference must be valid.

## Municipal aggregation and freshness

Usage records store an area snapshot. Moving a released meter does not move previously recorded consumption to a different area. The V4 migration initialized old snapshots using each meter's area at upgrade; undocumented earlier moves cannot be reconstructed.

The default municipal report covers the current month through today. Missing-reading attention counts active meters without a reading. Stale attention counts active meters whose last reading predates the configured cutoff, default two days. These are data freshness indicators. They do not identify a cable break, equipment fault, communications failure or outage cause.

# 7 Database documentation

## Persistence model

MySQL is the default persistent database. The recorded local development server is MySQL 8.0.46; the supplied Compose and CI configurations specify MySQL 8.4. H2 in MySQL mode is used for isolated automated tests and the explicitly selected disposable demo profile. No H2 replacement of the persistent application database is required.

There are eight application tables: zones, users, smart_meters, meter_readings, usage_records, alerts, meter_link_requests and audit_events. Flyway also maintains its own schema-history table. Address columns live inside users; DateRange is stored as period_start and period_end inside usage_records. Appendix A lists the physical columns and types after V5.

![Database relationship overview](assets/data-model-document.png)

Figure 6. Principal relationships. A resident has at most one currently assigned meter, while a meter can accumulate historical readings, intervals and requests across assignments. Nullable alert/reading recipients preserve applicable historical records. Audit resource references are descriptive identifiers rather than foreign keys to every resource type.

## Integrity and history

Foreign keys reject orphaned users, areas, meters, readings, usage, alerts and requests. Unique constraints protect account emails, meter numbers, property references, assigned users, meter/day readings and pending reservations. No automatic delete cascade is configured. Referenced history must not be removed simply to make a parent deletion succeed.

MeterReading stores the resident and assignment generation at ingestion. UsageRecord stores its resident, meter, dates and area snapshot. Releasing a meter increments the assignment generation and preserves old measurements. These snapshots prevent the next resident from inheriting consumption generated under the former owner.

Quantities currently use DOUBLE, matching the Java double fields. Calculations validate finite values and display rounded figures. Financial billing would require a separate precision, tariff and reconciliation design; this prototype does not calculate invoices.

## Schema migrations

| Version | Purpose |
| --- | --- |
| V1 | Initial users, zones, meters, usage and alerts schema |
| V2 | String usage user IDs, role/version fields, historical readings, ownership generations and alert acknowledgment |
| V3 | Relational foreign keys across the existing domain |
| V4 | Usage area snapshots, meter status, approval requests, independent resolution and audit events |
| V5 | Assignment-driven status defaults, data normalization and status/assignment CHECK constraint |

New empty databases receive the full migration chain before JPA validation. Do not edit an applied migration; add the next version. Automatic Flyway baselining is disabled. A nonempty unversioned legacy schema requires inspection and an explicitly reviewed upgrade procedure.

## Existing-data upgrade and recovery

Before an upgrade, stop writes, back up the target database and restore a copy to a separate migration database. Compare its schema to V1 and run scripts/legacy-data-audit.sql. Resolve orphan references, invalid dates, overlapping usage and identifier collisions through a reviewed mapping. An old integer ID cannot recover lost leading zeroes or a missing 13-digit identity automatically.

Baseline only after confirming the actual legacy schema. Apply and verify migrations on the clone before repeating the approved procedure on the target. Preserve existing BCrypt hashes. Legacy plaintext passwords require a controlled reset or reviewed conversion process. MySQL DDL may commit independently, so a failed migration requires inspecting schema and Flyway history before restoring a tested backup or adding a corrective migration. Do not blindly enable Hibernate update or run Flyway repair.

# 8 API documentation

## Transport and authentication contract

APIs use JSON at paths relative to the application origin. Protected calls require the server session cookie. The client first retrieves GET /auth/csrf and sends the returned token using the returned header name for POST, PUT and DELETE requests, including registration and login. The frontend uses credentialed Fetch requests and keeps its CSRF cache in memory. It does not store a reusable authentication token in localStorage.

Login rotates the session identifier and returns a profile without its password/hash. GET /auth/me restores the signed-in profile. POST /auth/logout invalidates the session; obtain a fresh CSRF token before another sign-in. After a CSRF rejection the client clears its cached token. It does not automatically replay a failed mutation.

Browser resident calls use /api/resident. Direct backend /resident aliases remain available for compatibility, but browser page paths such as /resident/usage must be served as HTML through the frontend proxy. Staff APIs use /api/municipal. Appendix B lists the remaining privileged maintenance endpoints.

## Authentication and public onboarding

| Method and path | Access and behaviour |
| --- | --- |
| GET /auth/csrf | Public token retrieval tied to the session |
| POST /users/login | Public route, CSRF required; userId and password |
| POST /users/register?meterNumber=... | Public route, CSRF required; creates RESIDENT and pending request |
| GET /zones/getAll | Public municipal area list |
| GET /auth/me | Authenticated profile |
| POST /auth/logout | Authenticated, CSRF required; invalidate session |

Registration body example, using fictional identifiers and no embedded credential:

```json
{
  "userId": "9900000199001",
  "name": "Example Resident",
  "email": "resident@example.test",
  "password": "<user-chosen password>",
  "zoneId": 7,
  "address": {
    "streetNumber": "14",
    "streetName": "Example Street",
    "suburb": "Bellville",
    "city": "Cape Town",
    "postalCode": "7530"
  }
}
```

The area ID and meter query parameter must refer to eligible existing inventory. The example password placeholder is explanatory and is not an accepted application password. Duplicate identity/email, an owned meter or a conflicting pending reservation fails without leaving a partially registered account.

## Resident API

| Method and path | Result |
| --- | --- |
| GET /api/resident/dashboard | Own meter, requests, intervals, readings, totals and alerts |
| GET /api/resident/dashboard?startDate=...&endDate=... | Same dashboard, with complete consumption intervals filtered by both dates |
| GET /api/resident/meter-requests | Only the session resident's request history |
| POST /api/resident/meter | Submit a request using a meterNumber body |
| PUT /api/resident/profile | Update name, email, address and optional password |
| POST /api/resident/alerts/{id}/acknowledge | Idempotently acknowledge an owned alert |

The dashboard contains meter, meterRequests, records, readings, totalKwh, averageDailyKwh, alerts, activeAlerts and weeklyAlerts. Empty record sets produce numeric zero aggregates at the API. The frontend uses the presence of measurements to display a dash where no measured value exists. activeAlerts means unacknowledged notices for the resident; the staff open-alert count uses unresolved notices instead.

The profile API derives identity from the session. It does not accept a role or new area from the resident. A blank or omitted password retains the current hash. A missing or non-owned alert returns 404 rather than exposing another resident's record.

## Municipal API

| Method and path | Result or request |
| --- | --- |
| GET /api/municipal/dashboard | Current counts, filtered area totals and latest 20 unresolved alerts |
| GET /api/municipal/meters | Paginated inventory with q, zoneId, status, assignment and readingState filters |
| GET /api/municipal/meters/{id} | Meter and latest 100 readings/100 usage intervals |
| PUT /api/municipal/meters/{id}/status | Body contains status and required reason |
| GET /api/municipal/requests | Review queue, optionally filtered by status |
| POST /api/municipal/requests/{id}/approve | Required note; review and assignment transaction |
| POST /api/municipal/requests/{id}/reject | Required note; release pending reservation |
| POST /api/municipal/alerts/{id}/resolve | Required resolution note |
| GET /api/municipal/audit | Paginated exact actor/action filtering |

All require ADMIN. Paginated responses use items, page, totalPages and totalElements. Pages are zero-based; the default size is 20 and maximum is 100. assignment accepts assigned or unassigned; readingState accepts missing, stale or recent. Review/resolution notes allow up to 1000 characters; status reasons allow up to 900. See Appendix B for provisioning and release routes.

## Reading ingestion

POST /admin/readings requires ADMIN and CSRF. Its body is:

```json
{
  "meterId": 1,
  "cumulativeKwh": 1200.5,
  "recordedAt": "2026-11-03T09:00:00"
}
```

Use the intended eligible meter ID and a time later than its prior reading date. The timestamp is Africa/Johannesburg local time without an offset. The response is the updated meter. The compatibility route POST /meters/reading/{meterId}?kwh=... uses the current municipal timestamp and the same rules; the explicit timestamp endpoint is preferable for controlled historical simulation.

This is a staff ingestion API, not a device authentication protocol or a streaming telemetry endpoint. Device credentials, replay handling and sub-daily ingestion remain future work.

## Error handling

| Status | Meaning |
| --- | --- |
| 400 | Invalid fields, JSON, dates, nonfinite/decreasing counters or other invalid input |
| 401 | No authenticated session or incorrect login credentials |
| 403 | Forbidden role or missing/invalid CSRF token |
| 404 | Missing resource or non-owned resident alert |
| 409 | Duplicate identity/assignment, conflicting state, ordering/overlap or integrity/version conflict |

An anonymous modifying request can fail CSRF before authentication. Most errors return a message property; Bean Validation can return field-to-message mappings. SQL details and stack traces are not returned. Successful legacy CRUD routes retain their original 200 convention. Empty collections return an empty array; a latest interval can be null.

# 9 Security and data governance

## Implemented controls

Passwords use BCrypt cost 12 and are excluded from user string output and response serialization. Stored hashes cannot reveal existing plaintext passwords. Self-service recovery/reset is not implemented.

Public registrations always become RESIDENT. Supplied roles, timestamps and version fields cannot grant privilege. Administrator bootstrap is explicit. Roles are captured at sign-in; an external role change requires a fresh login.

Server sessions expire after 30 minutes of inactivity. Cookies are HttpOnly and SameSite=Lax; Secure is configurable and must be enabled with HTTPS. Sign-in and registration rotate the session identifier; sign-out invalidates the session. CSRF applies to modifying calls and CORS allows only configured credentialed origins.

Resident queries derive identity from the session and are separate from ADMIN APIs. Transactions, locks and constraints protect assignments and decisions. Audit captures supported changes with server-derived actor/time. There is no audit update/delete API; direct database administrator access is outside that protection.

## Sensitive data handling

The database contains identifiers, names, email, addresses, password hashes and consumption history. Keep database backups and credential sheets private, access-controlled and outside version control. Demonstration credentials are maintained separately; they are not reproduced in this report. VITE-prefixed variables are public build values and must never contain secrets.

Audit messages avoid credentials, hashes and profile contact/address contents generated by the application. Authorized staff notes are retained verbatim, so staff must not put passwords or unnecessary personal information in reasons. Earlier actions and login telemetry are not reconstructed as audit events.

Presentation accounts and measurements are fictional and should remain labelled as such in demonstrations. Real users were preserved during data preparation and were not used for the recorded browser scenarios. Use synthetic accounts for repeatable demonstrations and screenshots.

## Production controls still required

A public deployment needs a documented property-entitlement process, secure recovery, email verification if required, login throttling, dependency review, least-privilege staff roles and operational monitoring. Configure TLS, secure cookies, database TLS where applicable and secret management. Define data access, retention, deletion and incident-response responsibilities with the municipality before collecting live personal data.

The implemented controls do not constitute an independent penetration test or a formal privacy/legal compliance assessment. Security review, retention decisions and production authorization remain rollout work.

# 10 Installation deployment and operations

## Prerequisites and environments

Use Java 21, Maven 3.9 or later, and a Node version accepted by the installed Vite 8 toolchain; the documented project baseline is Node 22.12 or later in the Node 22 line. The persistent mode requires a reachable MySQL server and an eligible schema. Do not run tests by pointing them at the development or presentation database.

The default profile uses MySQL. The explicit demo profile uses disposable in-memory H2 and the test resources isolate automated tests. The presentation dataset lives in the prepared local MySQL database and is distinct from the small built-in H2 demo. Neither the older sample-account seed nor the presentation replacement job runs as part of ordinary startup.

## Start with MySQL

Create an empty emsystem database and a dedicated application database user with the permissions needed by the chosen migration procedure. Set credentials explicitly rather than depending on local fallback values. For bash or zsh, run from the repository root:

```sh
DATABASE_ENDPOINT='jdbc:mysql://localhost:3306/emsystem'
export DATABASE_URL="${DATABASE_ENDPOINT}?serverTimezone=Africa/Johannesburg"
export MYSQL_USER='emsystem'
read -s MYSQL_PASSWORD
export MYSQL_PASSWORD
mvn -f emsystem/pom.xml spring-boot:run
```

Enter the database password when read waits for input. The backend does not automatically load a root .env file during a direct Maven run. On an existing database, follow the migration procedure in Section 7 before startup. Once configured, Flyway applies migrations and Hibernate validates them.

In a second terminal, start the frontend:

```sh
cd "EM System FrontEnd"
npm ci
npm run dev
```

Open http://localhost:5173 and retain that hostname throughout the session. Vite forwards API requests to the backend. If the database has no administrator, temporarily configure the explicit bootstrap settings before starting the backend. Bootstrap creates an absent administrator; it does not promote an existing resident or reset an existing account's password. Disable bootstrap after first creation and restart.

## Disposable demo mode

```sh
mvn -f emsystem/pom.xml spring-boot:run \
  -Dspring-boot.run.profiles=demo
```

Run the frontend as above. The small demo profile seeds separate documented demo accounts and simple usage intervals, then resets when the backend stops. Obtain those disposable credentials from the repository README. Do not enable demo mode for a hosted service or confuse it with the persistent presentation snapshot.

## Configuration reference

| Variable | Purpose and current default |
| --- | --- |
| DATABASE_URL | MySQL JDBC URL; local default targets emsystem at localhost:3306 |
| MYSQL_USER and MYSQL_PASSWORD | Direct-run fallback is root/password; explicitly override for normal operation |
| PORT | Backend defaults to 8080; Vite also reads PORT in its own process |
| API_PROXY_TARGET | Vite server-only API target, defaults to http://localhost:8080 |
| FRONTEND_ORIGINS | Exact credentialed CORS origins; localhost:5173 and 127.0.0.1:5173 by default |
| COOKIE_SECURE | false for local HTTP; true for an HTTPS deployment |
| DAILY_KWH_THRESHOLD | Positive finite daily alert threshold; default 30 |
| STALE_READING_DAYS | Data freshness threshold; default 2 and minimum 1 |
| BOOTSTRAP_ADMIN_ENABLED | false; enable only for controlled first administrator creation |
| BOOTSTRAP_ADMIN_ID | Required unique 13-digit ID when bootstrap is enabled |
| BOOTSTRAP_ADMIN_PASSWORD | Required valid initial password when bootstrap is enabled |
| BOOTSTRAP_ADMIN_EMAIL | Required valid initial email when bootstrap is enabled |
| VITE_API_BASE_URL | Build-time public API base; empty uses current origin |
| METER_SEED_ENABLED and METER_SEED_ZONE_ID | Opt-in older inventory seed; disabled by default |
| ACCOUNT_SEED_ENABLED and ACCOUNT_SEED_ZONE_ID | Opt-in older 3-staff/5-resident seed; disabled by default |
| MYSQL_ROOT_PASSWORD | Compose database initialization; choose privately in .env |

Do not activate the older account or meter seeds against the presentation snapshot, because they can recreate superseded fixtures. The application and test resources are the final authority for configuration values.

## Build and container deployment

```sh
mvn -f emsystem/pom.xml verify
npm --prefix "EM System FrontEnd" run build
```

The backend artifact is emsystem/target/emsystem-1.0-SNAPSHOT.jar and the frontend output is EM System FrontEnd/dist. Serve the frontend through a host that supports SPA fallback and forwards the documented API prefixes. Vite preview alone is not a production API proxy.

For the supplied container option, copy .env.example to a private .env, choose database/bootstrap settings, then run docker compose up --build. The browser endpoint is http://localhost:8081. The named municipal-data volume persists between ordinary stops. Do not delete it as a restart or troubleshooting step. Container configuration is provided; its full execution remains a deployment verification task.

## Routine operation and backup

Before a data-changing maintenance operation, identify the environment and take a database backup. Use protected storage and verify restoration into a separate database. Schedule backups and retention according to municipal operational requirements; no application backup scheduler is implemented. Preserve migration history with each backup.

Before an upgrade, stop writes, validate the upgrade on a restored clone, deploy compatible backend/frontend/proxy changes, and execute the acceptance workflow. Resume writes after successful checks. A rollback may require the tested database backup because code rollback alone cannot undo schema changes or later writes.

Normal shutdown is Ctrl+C in each application terminal, or docker compose stop for the stack. Stop only the processes belonging to this system. Stopping a persistent MySQL application does not erase its data. A restart invalidates in-memory backend sessions; users sign in again.

# 11 Testing and evaluation

## Current verification result

Verification was refreshed against the current working tree on 5 November 2026. Maven was run with Java 21 and cached dependencies in offline mode. The backend suite used isolated H2 with migrations V1 through V5 and the actual Spring Security filter chain. It did not connect to or modify the persistent MySQL presentation database.

| Check | Result | Scope |
| --- | --- | --- |
| Backend Maven verify | 63 tests, zero failures/errors/skips; JAR packaged | Factory, repository, service, secured controller, lifecycle, migration and seed scenarios |
| Frontend tests | 13 passed, zero failures | API client 4, routing 3 and energy calculations 6 |
| Frontend lint | Passed | Oxlint against the current source |
| Frontend production build | Passed | Vite 8.1.4 build |
| Recorded browser checks | Passed for the documented scenarios | Synthetic accounts; desktop 1280 by 900 and phone 390 by 844 |

These counts replace the earlier document's 20-test description. Test-method totals are not a code-coverage percentage. No throughput, availability, prediction accuracy or production-readiness score was measured.

## Automated coverage

Backend checks include valid/invalid factories, duplicate accounts, password hashing and password omission from responses; session rotation and real CSRF handling; resident/staff isolation; transactional registration and approval; meter status and V5 migration; reading ordering, nonfinite values and future dates; ownership baselines, complete intervals, overlaps and weighted averages; request conflicts, independent resolution and audit behaviour; and opt-in seed safety.

Frontend checks cover credentialed requests and structured errors, encoded registration parameters, sign-out, role landing routes and permitted deep links. Energy checks cover Johannesburg calendar dates, complete intervals, weighted averages, empty histories, monthly grouping and totals. They do not replace a full automated browser regression suite.

To repeat:

```sh
mvn -f emsystem/pom.xml verify
npm --prefix "EM System FrontEnd" test
npm --prefix "EM System FrontEnd" run lint
npm --prefix "EM System FrontEnd" run build
```

If dependencies are already cached, Maven can use -o. Do not override the test datasource with the presentation database. The configured CI pipeline also defines an ephemeral MySQL 8.4 job; a successful local H2 run is not evidence that this external job or Compose deployment has executed.

## Browser acceptance procedure

Use a disposable demo or a separate test database for write scenarios. Snapshot figures in the persistent presentation database will change if approvals, acknowledgments, readings or profile edits are submitted.

| Scenario | Expected outcome |
| --- | --- |
| Resident login, refresh and deep link | Resident pages restore the permitted URL and session |
| Staff login and cross-role API call | Staff land in municipal workspace; cross-role APIs return 403 |
| Eligible registration | Account signs in with PENDING request; meter stays INACTIVE |
| Conflicting registration | Conflict and no partial new account or ownership transfer |
| Staff approval or rejection | Required reason retained; approval assigns/activates, rejection retains inactivity |
| Baseline then later reading | First produces no usage; second creates exact cumulative difference |
| Invalid reading | Duplicate day, decrease, future time or overlap rejected without partial writes |
| Consumption filter | Only complete intervals included; counter/history stay all-time |
| Reassignment | Old history remains with old owner; new assignment starts a baseline |
| Acknowledge then resolve | Resident and staff states change independently and persist |
| Missing data and pending request | Neutral empty state and unavailable-measurement dashes |
| Mobile forms and inventory | No page-level overflow; internal table scrolling remains usable |

## Recorded presentation checks and limits

The prior dataset verification authenticated all 27 fictional new accounts, checked role dashboards and isolation, reconciled area totals, inspected histories/requests and verified sign-out. Normal authentication updated last-login telemetry. The dashboard redesign checks used fictional accounts without submitting profile/password changes, claims, approvals, acknowledgments or resolutions.

Resident checks reconciled 7-day, 30-day and all-time summaries; selected the 3 November chart spike; expanded 31 October intervals and all 91 cumulative readings; and exercised invalid date order and reset controls. Municipal checks covered October/November reporting, sorting, attention links, alert disclosures and the date editor. Pending accounts showed no invented consumption.

Local MySQL migration/startup was previously verified. The full test suite against MySQL, external CI results, container builds, hosted operation, load testing, formal accessibility evaluation and real hardware/model validation remain outside the completed verification evidence.

# 12 System results and learning

## Delivered behaviour

The system now completes the controlled workflow from a provisioned meter to registration, staff approval, active assignment, reading ingestion, consumption display, alert acknowledgment and municipal resolution. Both portals retrieve persisted data and present role-specific information. They are no longer disconnected placeholder screens.

The municipal dashboard supports area-level household monitoring and operational follow-up. Inventory, approvals and audit provide the administrative foundation for a future grid platform. Household consumption alone does not expose every stage of electricity distribution or prove the condition of network equipment.

## Synthetic demonstration snapshot

The local MySQL dataset was prepared on 5 November 2026. All new people, properties and measurements are fictional. Two protected pre-existing residents and their linked records were preserved. The following totals describe the prepared snapshot, rather than live counts guaranteed after rehearsal actions.

| Item | Snapshot total |
| --- | --- |
| Municipal staff | 3 ADMIN accounts |
| Residents | 26 total, including 24 new fictional residents |
| Municipal areas | 8 existing areas represented |
| Meters | 34 total; 32 newly prepared presentation meters |
| Assigned ACTIVE meters | 22 |
| Unassigned INACTIVE meters | 9 |
| Unassigned FAULTY and RETIRED meters | 2 FAULTY and 1 RETIRED |
| Requests | 3 PENDING and 1 REJECTED |
| Cumulative readings and consumption intervals | 1,715 readings and 1,696 intervals |
| Municipal alerts | 5 open and 2 resolved |

Seventeen fictional residents have complete 90-day consumption histories. Two have histories ending early to demonstrate stale data and one assigned resident awaits a first reading. Three await approval and one has a rejected request. The baseline date is 6 August 2026; the newest prepared readings are 4 November at 07:00 municipal time. No background simulator continuously refreshes this dataset.

## Reconciled demonstration values

For Zanele Dlamini's synthetic account, all-time consumption is 839.27 kWh across 90 measured days with 91 cumulative readings. The all-time daily average rounds to 9.33 kWh/day. The captured 30-day period shows 298.85 kWh across 29 measured days, averaging 10.31 kWh/day. The 7-day period shows 84.41 kWh across six measured days. October totals 292.08 kWh across 31 intervals. The latest cumulative counter is 6,012.54 kWh; it is not the period's consumption.

The 3 November interval is 37.37 kWh and exceeds the default daily threshold. The municipal November snapshot total is 976.13 kWh and October totals 7,721.23 kWh. These are scenario checks of internal consistency, not estimates of actual Cape Town demand. Date-relative selectors and stale flags change as time passes.

## Learning from implementation

Defining measurement semantics was essential. A cumulative counter, interval consumption and instantaneous power are different quantities. A weighted daily average is necessary when reading intervals have unequal lengths. Preserving missing data prevents a reassuring zero from hiding an absent measurement.

Ownership changes require explicit history rules. An assignment-generation field prevents a returning or new resident from inheriting the interval between two different occupancies. Area snapshots similarly prevent historical reports from moving when a meter changes area.

Role separation must be implemented at the server as well as in navigation. A separate municipal layout improves usability, while session-derived identity and API checks protect records. Resident acknowledgment and staff resolution also represent different responsibilities and must not share one boolean state.

Versioned migrations make changes reviewable, but legacy data needs deliberate reconciliation. Synthetic data is effective for demonstrations and edge cases when it preserves realistic relationships. It cannot validate detection of real outages or equipment failure. Simpler dashboard layouts made operational priorities easier to find without changing the underlying data model.

## Evaluation conclusion

The prototype is verified for its implemented software workflows and synthetic scenarios. Its next research and engineering milestone is validated data integration and a distribution-asset model. Predictive maintenance should follow reliable telemetry, equipment history and evaluated models rather than being inferred from threshold alerts.

# 13 Limitations and future implementation

## Current limitations

The system has no direct municipal feed, physical meter integration or autonomous ingestion schedule. It accepts at most one reading per meter per day. It cannot provide instantaneous kW, voltage, current, frequency, power quality, switch state or fault waveforms. Missing data is not a confirmed outage.

There is no grid topology, cable/transformer asset register, network map, automatic fault localization, remaining-life estimate, work-order system or remote network control. The alert rule is deterministic and is not machine learning. Billing, tariffs, SMS/email, password recovery, identity verification and granular staff permissions are also outside the implementation.

Sessions are held in a single backend process. Resident histories and municipal aggregate calculations need further paging and database optimization at scale. Audit is application-append-only, not cryptographically protected against database administrators. Formal performance, security, accessibility and field validation remain necessary.

## Phase 1 Data integration and provenance

Add a documented adapter for an authorized dataset or device feed. Preserve source, unit, timestamp/timezone, sampling interval, quality flags and external identifiers. Distinguish replayed, simulated and real measurements throughout the UI and exports. Obtain permission and confirm dataset licence and coverage before importing any third-party records.

For replay, map source cumulative counters carefully or build cumulative counters from interval energy with explicit provenance. Validate units and distinguish kW from kWh. Do not insert sub-daily samples through the existing daily-only endpoint. A high-frequency telemetry contract needs its own timestamp keys, idempotency, ordering, storage and quality rules.

For hardware, add device identity, credential rotation, authenticated transport, replay protection, retry/deduplication and offline buffering. Keep staff session/CSRF controls for browser operations and design a separate authenticated machine ingestion surface. Begin with a read-only pilot; control actions are a separate safety-critical scope.

## Phase 2 Distribution assets and grid visibility

Model substations, feeders, transformers, switches, cables and downstream meters, including stable asset IDs and connectivity relationships. Add location, installation date, manufacturer/model, ratings, inspections, maintenance history and relevant sensor channels. A geographic location alone is not electrical topology.

Monitor signals appropriate to each asset, such as loading and temperature for transformers, protection/switch events and voltage/current where instrumentation is available. Correlate upstream and downstream evidence to distinguish communications gaps, supply interruptions and suspected equipment faults. Describe uncertainty and require staff confirmation where evidence is incomplete. Household consumption cannot establish the precise location of a broken cable by itself.

## Phase 3 Analytics and predictive maintenance

Start with auditable baselines for demand forecasting and anomaly detection. Split training and evaluation by time to reduce leakage and compare against simple persistence or seasonal models. Record model version, input coverage, confidence or uncertainty, false alerts and operational usefulness. Do not display invented confidence percentages.

Equipment failure prediction and remaining useful life need asset-level condition histories and reliable failure/maintenance labels. Synthetic household usage can test the integration pipeline but cannot establish predictive accuracy for cable or transformer failures. Evaluate time-to-warning, missed failures and false alerts with municipal specialists before using recommendations operationally.

Keep model alerts distinguishable from threshold and staff-recorded alerts. Store evidence and model version with each recommendation. Staff should review a maintenance recommendation and record its outcome; prediction should not automatically operate network equipment.

## Phase 4 Maintenance workflow and pilot rollout

Introduce investigation assignment, severity, due dates, work orders, inspections, spare parts and closure evidence. Link events and predictions to specific assets and resulting maintenance actions. Add suitable roles for operators, inspectors and supervisors instead of giving all staff ADMIN.

Complete recovery and identity processes, security review, backup restore exercises, observability, load testing and deployment verification. Use a limited municipal pilot with agreed ownership and success measures before expanding coverage. Planned acceptance should include verified asset mappings, data completeness, useful warning lead time, manageable false alerts and confirmed maintenance outcomes.

| Order | Deliverable | Gate before the next phase |
| --- | --- | --- |
| 1 | Provenance-aware dataset/device ingestion | Correct units, ordering, quality and source labels |
| 2 | Asset register and electrical topology | Verified asset links and representative sensor channels |
| 3 | Evaluated analytics | Reproducible baselines, time-based evaluation and reviewed errors |
| 4 | Maintenance and controlled pilot | Human review, work-order evidence and rollout acceptance |

# 14 Maintenance troubleshooting and handover

## Troubleshooting guide

| Symptom | Checks and corrective action |
| --- | --- |
| MySQL Access denied using password NO | The connection sent no password. Check MYSQL_USER and MYSQL_PASSWORD in the actual backend process environment, restart that process and confirm the intended host/account. A browser login password is separate from the database password. |
| MySQL Access denied using password YES | A password was supplied but rejected. Check the chosen database account, secret and host grants; do not replace MySQL to bypass the configuration issue. |
| Nonempty schema with no Flyway history | Stop and use the legacy migration runbook on a backup clone. Do not enable automatic baseline or Hibernate update as a guess. |
| Port already in use | Identify the system's process or choose an explicit port. Match API_PROXY_TARGET and permitted frontend origins to the chosen ports. |
| Sign-in or write returns 403 | Check the role, session hostname, CSRF retrieval and returned header. Obtain a fresh token after logout/session changes. |
| Page works until refresh | Verify SPA fallback and API-prefix forwarding. Browser resident routes must return HTML; /api/resident routes must reach the backend. |
| Meter remains INACTIVE | An unassigned or pending-request meter must remain inactive. Staff approval or eligible assignment activates it. |
| Reading rejected | Check ACTIVE status, date ordering, one-per-day limit, counter monotonicity, future time and overlapping maintained usage. |
| No consumption after first reading | Expected baseline behaviour. A later eligible day in the same assignment produces the first interval. |
| Old/stale indicators increase | The snapshot is static and time passes. This is not evidence of a newly detected physical outage. |

## Handover checklist

Before another developer operates the system, confirm the repository revision/working tree, database environment and migration history; provide secrets privately; identify the administrator and backup owner; and demonstrate one read-only workflow in each portal. Run the verification commands and record the actual result for that baseline.

Before a release, repeat write acceptance on a disposable database, validate MySQL and container execution, review dependencies and security configuration, restore a backup to a separate database and document rollback. Deploy the frontend, backend and proxy together when route contracts change. Keep private backups and credential sheets out of source control and document retention responsibilities.

The presentation replacement job is an explicit local maintenance tool, not a startup step. Its validate-rollback and apply modes are documented in docs/PRESENTATION-DATA.md. It refuses an existing presentation namespace to avoid an accidental reset. Do not rerun it to refresh dates or clear rehearsal changes without a reviewed recovery plan.

## Documentation source register

The following materials establish this report's implementation baseline. Repository paths are relative to Municipal-EM-System. The proposal supplies the research intent; source code and migrations establish current behaviour. Some earlier repository guides contain historical test counts or superseded screenshots, so the refreshed Section 11 result and current clean dashboard captures take precedence for this report.

| Source | Use |
| --- | --- |
| Supplied EMS Documentation.docx | Original report structure, implementation history and sections requiring completion |
| PGDip Research dated 9 July 2026 | Research aim, objectives and proposed mixed-method approach |
| README.md and docs/ARCHITECTURE.md | Runtime overview, boundaries and domain semantics |
| docs/MUNICIPAL-PORTAL.md and docs/API.md | Portals, approvals, authorization and endpoint contract |
| docs/OPERATIONS.md and docs/MIGRATIONS.md | Setup, environment, migration and recovery procedures |
| docs/FRONTEND-DESIGN.md | Current simplified portals and recorded browser verification |
| docs/PRESENTATION-DATA.md | Synthetic dataset, snapshot totals and private credential handling |
| docs/IMPLEMENTATION-LOG.md and docs/TESTING.md | Development history and earlier verification context |
| Backend domain, services, controllers and SecurityConfig | Authoritative implemented rules and request protection |
| Flyway V1 to V5 SQL | Physical schema, constraints and upgrade sequence |
| Frontend pages, services and tests | URL navigation, interface state, calculations and request handling |
| Maven and frontend check results on 5 November 2026 | Refreshed 63 backend tests, 13 frontend tests, lint and build |
| docs/diagrams and docs/screenshots/clean-* | Maintained diagrams and latest resident/municipal captures |

# Appendix A Physical data dictionary

The dictionary describes the final schema after V5. PK means primary key, FK means foreign key, UQ means unique and nullable means a database null is allowed. Application validation can be stricter than legacy-compatible column nullability. TIMESTAMP(6) values represent the application's municipal local-time convention; they are not evidence of stored UTC offsets.

## Zones

| Columns | Type and constraint | Meaning |
| --- | --- | --- |
| zone_id | INTEGER, PK, generated | Area identity |
| district, area | VARCHAR(255), required | Municipal reporting labels |

## Users

| Columns | Type and constraint | Meaning |
| --- | --- | --- |
| user_id | VARCHAR(13), PK | 13-digit account identifier |
| name | VARCHAR(255), required | Profile name |
| email | VARCHAR(255), required, UQ | Normalized account email |
| password | VARCHAR(255), required | BCrypt hash; never a response field |
| zone_id | INTEGER, required, FK zones | Account area |
| street_number, street_name, suburb, city, postal_code | VARCHAR(255), nullable in schema | Embedded address; complete on new public registration/profile validation |
| registered_at, last_login_at | TIMESTAMP(6), nullable | Account creation and login telemetry |
| version | BIGINT, nullable, default 0 | Optimistic update version |
| role | VARCHAR(255), required, default RESIDENT | Implemented RESIDENT or ADMIN role |

:::page
## Smart meters

| Columns | Type and constraint | Meaning |
| --- | --- | --- |
| meter_id | INTEGER, PK, generated | Internal meter identity |
| meter_number | VARCHAR(255), required, UQ | Normalized external meter number |
| zone_id | INTEGER, required, FK zones | Current municipal area |
| house_id | VARCHAR(255), required, UQ | Municipal property reference |
| user_id | VARCHAR(13), nullable, UQ, FK users | Current owner; at most one meter per user |
| last_reading_kwh | DOUBLE, required, default 0 | Latest cumulative counter; absence of history is not a measured zero |
| last_reading_at | TIMESTAMP(6), nullable | Latest accepted timestamp |
| row_version | BIGINT, nullable, default 0 | Optimistic update version |
| assignment_version | INTEGER, required, default 0 | Ownership generation |
| status | VARCHAR(32), required, default INACTIVE | Assignment/operational state with V5 CHECK |

## Meter readings

| Columns | Type and constraint | Meaning |
| --- | --- | --- |
| reading_id | BIGINT, PK, generated | Historical reading identity |
| meter_id | INTEGER, required, FK smart_meters | Source meter |
| user_id | VARCHAR(13), nullable, FK users | Resident snapshot at ingestion |
| assignment_version | INTEGER, required, default 0 | Ownership generation snapshot |
| cumulative_kwh | DOUBLE, required | Validated cumulative counter |
| recorded_at | TIMESTAMP(6), required | Municipal local timestamp |
| reading_date | DATE, required | Calendar date; UQ with meter_id |

:::page
## Usage records

| Columns | Type and constraint | Meaning |
| --- | --- | --- |
| usage_id | INTEGER, PK, generated | Consumption interval identity |
| user_id | VARCHAR(13), required, FK users | Historical consumption owner |
| meter_id | INTEGER, required, FK smart_meters | Source meter |
| period_start, period_end | DATE, nullable in schema | Inclusive interval boundaries; required by service validation |
| usage_kwh | DOUBLE, required | Interval consumption |
| zone_id | INTEGER, required, FK zones | Area snapshot, added by V4 |

## Alerts

| Columns | Type and constraint | Meaning |
| --- | --- | --- |
| alert_id | INTEGER, PK, generated | Notice identity |
| type, message | VARCHAR(255), required | Category and notice text |
| timestamp | TIMESTAMP(6), required | Creation time |
| user_id | VARCHAR(13), nullable, FK users | Recipient; null allowed for legacy staff-only visibility |
| meter_id | INTEGER, nullable, FK smart_meters | Related meter |
| acknowledged | BOOLEAN, required, default false | Resident acknowledgment flag |
| acknowledged_at | TIMESTAMP(6), nullable | Resident acknowledgment time |
| version | BIGINT, nullable, default 0 | Optimistic version |
| resolved | BOOLEAN, required, default false | Independent staff resolution flag |
| resolved_at | TIMESTAMP(6), nullable | Resolution time |
| resolved_by | VARCHAR(255), nullable | Staff actor |
| resolution_note | VARCHAR(1000), nullable | Required when resolving through the staff API |

:::page
## Meter link requests

| Columns | Type and constraint | Meaning |
| --- | --- | --- |
| request_id | BIGINT, PK, generated | Request identity |
| user_id | VARCHAR(13), required, FK users | Requesting resident |
| meter_id | INTEGER, required, FK smart_meters | Requested meter |
| status | VARCHAR(32), required | PENDING, APPROVED or REJECTED |
| requested_at | TIMESTAMP(6), required | Submission time |
| reviewed_at | TIMESTAMP(6), nullable | Decision time |
| reviewed_by | VARCHAR(255), nullable | Reviewing staff actor |
| review_note | VARCHAR(1000), nullable | Decision reason |
| pending_user_id | VARCHAR(13), nullable, UQ | Reservation enforcing one pending request per resident |
| pending_meter_id | INTEGER, nullable, UQ | Reservation enforcing one pending request per meter |
| version | BIGINT, nullable, default 0 | Optimistic version |

## Audit events

| Columns | Type and constraint | Meaning |
| --- | --- | --- |
| event_id | BIGINT, PK, generated | Audit identity |
| actor | VARCHAR(255), required | Server actor or SYSTEM |
| action, resource_type | VARCHAR(100), required | Event category and resource category |
| resource_id | VARCHAR(255), required | Descriptive resource identity |
| detail | VARCHAR(1000), required | Recorded change detail or authorized reason |
| occurred_at | TIMESTAMP(6), required | Municipal event time |

## Query indexes

In addition to primary/unique indexes, migrations add usage user/period, alert user/time, reading user/time, request status/time, audit time and audit action indexes. Review query plans and real-volume access patterns before adding further indexes. Current aggregate queries and complete resident-history responses still need scale testing.

# Appendix B Privileged API catalogue

Every route below requires ADMIN, except the already documented public GET /zones/getAll. POST, PUT and DELETE also require CSRF. create uses POST, update uses PUT, delete uses DELETE and read/list/query routes use GET. These are maintenance surfaces; not every endpoint is exposed as a dedicated municipal screen.

## Account and area maintenance

| Method and path | Behaviour |
| --- | --- |
| POST /users/create | Privileged account creation with service validation |
| GET /users/read/{userId} | Read user without password/hash |
| PUT /users/update/{userId} | Supported account maintenance |
| DELETE /users/delete/{userId} | Delete only when relationships permit |
| GET /users/getAll | List users |
| GET /users/email/{email} | Query normalized email |
| GET /users/zone/{zoneId} | Query accounts by area |
| POST /zones/create | Provision district/area |
| GET /zones/read/{zoneId} | Read area |
| PUT /zones/update/{zoneId} | Update area |
| DELETE /zones/delete/{zoneId} | Delete only when unreferenced |
| GET /zones/district/{district} | Query areas by district |
| GET /zones/area/{area} | Query areas by name |

:::page
## Meter maintenance

| Method and path | Behaviour |
| --- | --- |
| POST /meters/create | Provision unique meterNumber, houseId and zoneId; starts unassigned INACTIVE |
| GET /meters/read/{meterId} | Read meter |
| PUT /meters/update/{meterId} | Supported non-ownership meter maintenance |
| DELETE /meters/delete/{meterId} | Reject assigned meter or meter with history; other references remain protected |
| GET /meters/getAll | List meters |
| GET /meters/number/{meterNumber} | Query meter number |
| GET /meters/house/{houseId} | Query property reference |
| GET /meters/zone/{zoneId} | Query by area |
| GET /meters/user/{userId} | Query current assignment |
| GET /meters/unassigned | Query unassigned inventory; status still determines eligibility |
| POST /meters/assign/{meterId}?userId=... | Audited privileged assignment; normal onboarding uses approvals |
| POST /meters/unassign/{meterId} | Release, increment generation and preserve history |
| POST /meters/reading/{meterId}?kwh=... | Compatibility ingestion using current municipal time |
| POST /admin/readings | Explicit-timestamp controlled ingestion |

:::page
## Usage maintenance

| Method and path | Behaviour |
| --- | --- |
| POST /usage/create | Validated historical interval; owner/date/overlap checks |
| GET /usage/read/{usageId} | Read interval |
| PUT /usage/update/{usageId} | Validated correction with area attribution rules |
| DELETE /usage/delete/{usageId} | Remove an interval through controlled maintenance |
| GET /usage/getAll | List intervals |
| GET /usage/user/{userId} | User's intervals |
| GET /usage/meter/{meterId} | Meter's intervals |
| GET /usage/user/{userId}/period | Complete intervals with startDate and endDate |
| GET /usage/user/{userId}/total | Total recorded usage |
| GET /usage/user/{userId}/average | Weighted daily average |
| GET /usage/user/{userId}/latest | Latest interval or null |

## Alert maintenance

| Method and path | Behaviour |
| --- | --- |
| POST /alerts/create | Manual notice with existing recipient and optional valid meter |
| GET /alerts/read/{alertId} | Read notice |
| PUT /alerts/update/{alertId} | Supported notice maintenance |
| DELETE /alerts/delete/{alertId} | Privileged notice deletion |
| GET /alerts/getAll | List notices, including legacy staff-visible records |
| GET /alerts/type/{type} | Query notice category |
| GET /alerts/recent | Query recent notices |

Provisioning example: a meter body contains meterNumber, houseId and zoneId. Server-controlled owner, counter, assignment generation and status are not an invitation for arbitrary client updates. Use the dedicated assignment, ingestion and status workflows. Audit events are append-only through the application and have no corresponding update or delete route.
