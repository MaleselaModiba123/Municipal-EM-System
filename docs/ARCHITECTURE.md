# Architecture and domain rules

See the [current architecture and sequence diagrams](diagrams/README.md) for downloadable PNG, SVG and editable Mermaid versions.

## Structure

The React app uses a shared Fetch client, session restoration and URL-based role-separated navigation. See [municipal portal](MUNICIPAL-PORTAL.md) for the current staff features and approval workflow. Session and browser navigation hooks support a small app shell, with portal route selection in `src/routing`. A shared resource hook provides consistent loading/error/retry behavior. API operations live in `src/services` and pure calculations in `src/lib`. Spring MVC controllers delegate to transactional services and Spring Data repositories. `ResidentController` maps HTTP inputs and authenticated identity; `ResidentService` owns dashboard assembly and resident mutations, using typed contracts in `dto/resident`. Flyway owns schema changes; Hibernate is set to `validate`. Spring Security filters every request. The same-origin Vite/Nginx proxy keeps cookie handling consistent between environments.

```mermaid
flowchart LR
    Resident[Resident UI] --> Proxy[Vite / Nginx]
    Admin[Administration UI] --> Proxy
    Proxy --> Security[Session + CSRF + role checks]
    Security --> API[Spring MVC controllers]
    API --> Services[Transactional services]
    Services --> DB[(MySQL / isolated H2)]
    Services --> Calculations[Consumption and high-usage rule]
```

## Identity and authorization

User IDs are 13-digit strings everywhere, preserving leading zeroes. This checks format, not national identity validity or ownership. New accounts always receive `RESIDENT`; client-supplied role, version and authentication timestamps cannot assign privileged state. An explicit bootstrap configuration creates the first administrator. Passwords use BCrypt cost 12 and are write-only in JSON. Optimistic versions protect user and meter updates.

Login and registration rotate the session ID and persist the authentication context in the server session. Sessions expire after 30 minutes of inactivity. Cookies are HttpOnly and SameSite=Lax; enable Secure with HTTPS. CSRF tokens are required for every modifying request, including login and registration. `/auth/csrf` exposes the session-bound token; the client sends its returned header name and value. Logout invalidates the session. Roles are captured at sign-in; an externally changed role takes effect on a fresh login.

Resident APIs require the RESIDENT role and derive identity from the session, never a supplied user ID; staff use separate ADMIN APIs. Dashboard/history/alerts are scoped to that identity; acknowledgment of another resident's alert returns 404. Generic CRUD and all ingestion routes are administrator-only. Public access is limited to registration, login, CSRF retrieval and the municipal area list. CORS permits explicitly configured credentialed origins.

## Data model

| Table | Purpose and relationships |
|---|---|
| `zones` | Municipal district and area |
| `users` | String user ID, profile, embedded address, BCrypt hash, role, optimistic version; references a zone |
| `smart_meters` | Unique meter number/property reference; optional unique user ID; current counter, assignment generation and optimistic version; references zone/user |
| `meter_readings` | Append-only ingestion history: meter, owner at ingestion, assignment generation, cumulative kWh and municipal timestamp/date; unique meter/day |
| `usage_records` | Consumption for a closed, inclusive calendar-day interval; references user/meter |
| `alerts` | Recipient, optional meter, type/message, creation time, acknowledgment state/time |

Foreign keys reject orphan links. Unique constraints enforce one meter per user, one owner per meter, distinct meter/property references, and distinct account emails. Pessimistic meter locks serialize claims, releases and reading ingestion. Database uniqueness is the final protection for competing claims across meters. Registration, meter assignment and reading-to-consumption/alert writes are transactional.

## Meter onboarding

Administrators create an unassigned meter with a unique property reference and municipal area. Meter numbers are trimmed and uppercased. A resident registers with a provisioned unassigned number and its matching area; registration creates a pending request, and staff approval assigns the meter. Registration does not create arbitrary meters. Existing residents without a meter can request one through Account and track the review. To switch, an administrator releases the previous assignment; a resident cannot silently transfer ownership. Release increments the assignment generation. Historic usage and readings remain associated with their original account.

Provisioning and claiming are suitable for a controlled demonstration. A real municipality must verify the claimant's entitlement to the property before making a meter claimable; knowing a printed number alone is not proof of ownership.

## Reading and usage semantics

All submitted times represent local wall-clock time in **Africa/Johannesburg**, without a UTC offset. Values must be finite, nonnegative cumulative kWh counters. The first reading is a baseline and produces no usage. Later readings must occur on a later calendar day, cannot be more than one minute in the future, and cannot decrease the cumulative counter. Duplicate, same-day and out-of-order readings are rejected. Meter replacement/reset requires administrative reconciliation, not a negative consumption record.

For successive readings belonging to the same resident and assignment generation:

```
consumption = current cumulative kWh - previous cumulative kWh
period start = day after previous reading date
period end = current reading date
measured days = inclusive length of that interval
average daily kWh = consumption / measured days
```

Example: 100 kWh on 1 June and 160 kWh on 4 June creates 60 kWh for 2–4 June, averaging 20 kWh/day. Reassignment establishes a new baseline, even when a meter returns to the same person. Following V5, available unassigned meters are INACTIVE and ingestion rejects their readings. FAULTY/RETIRED meters also reject ingestion. Interval writes and alerts commit atomically with the reading and latest counter.

Dashboard average is **sum of consumption divided by sum of measured interval days**, rather than the mean of interval averages. Unmeasured days are not imputed as zero. The latest cumulative counter is shown separately from interval consumption. Date filters include whole intervals fully contained within both selected dates; partial intervals are not prorated. Reading history and latest counter remain all-time when a consumption filter is active. The graph shows interval totals; its table supplies exact values.

Administrative historical usage writes validate ownership, dates and finite consumption and reject overlapping intervals for a meter. Ingestion also rejects overlap with existing administrative records. These CRUD endpoints are maintenance tools; ordinary ingestion always uses the reading service.

## Alerts

If interval average daily consumption is strictly greater than `DAILY_KWH_THRESHOLD` (default 30 kWh/day), ingestion creates one `HIGH_USAGE` alert for that interval's resident and meter. A multi-day interval represents average use, not a measured daily peak. Each successful interval can create an alert; there is no cross-interval suppression. Acknowledgment is idempotent and removes the alert from the active count while retaining history. “This week” means the rolling previous seven days. Manual alerts require an existing recipient. Legacy unscoped alerts are retained for administrators and are not broadcast to residents.

## Boundaries

This implementation supplies local/manual ingestion, not a hardware protocol, tariff/billing engine, outage predictor, email/SMS service or identity-verification service. URL navigation supports resident and municipal deep links. Sessions are in-memory in one backend instance; multi-instance deployment needs shared session storage. Large datasets need paging and database-level dashboard aggregation; current resident histories are returned together. The repository's existing framework versions are retained; dependency lifecycle upgrades require a separate compatibility/security review.
