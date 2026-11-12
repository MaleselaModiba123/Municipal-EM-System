# Setup and operations

## Environments

- **Demo:** `mvn -f emsystem/pom.xml spring-boot:run -Dspring-boot.run.profiles=demo`; in-memory H2, seeded accounts/readings, resets on stop.
- **Test:** Maven automatically loads test resources, isolated in-memory H2 in MySQL compatibility mode. Spring Security and migrations remain enabled; tests roll back fixtures.
- **MySQL:** default application configuration; empty database required unless following migration instructions. Local fallback credentials are `root` / `password`; override them with environment variables when needed. Administrator bootstrap remains disabled by default.
- **Compose:** MySQL + backend + Nginx frontend at port 8081; database volume persists. Backend/database are not exposed directly by the provided Compose file.

## Configuration

| Variable | Default / purpose |
|---|---|
| `PORT` | Backend 8080; Vite also supports this variable in its own process |
| `DATABASE_URL` | Local MySQL JDBC URL for `emsystem`; supply TLS connection options for hosted MySQL |
| `MYSQL_USER` | `root` for a direct backend run; Compose explicitly uses `emsystem` |
| `MYSQL_PASSWORD` | `password` for a direct backend run; Compose requires an explicit value in `.env` |
| `MYSQL_ROOT_PASSWORD` | Compose database initialization only |
| `FRONTEND_ORIGINS` | `http://localhost:5173,http://127.0.0.1:5173`; comma-separated exact credentialed CORS origins |
| `COOKIE_SECURE` | `false` for local HTTP; set `true` for HTTPS deployment |
| `DAILY_KWH_THRESHOLD` | 30; alert threshold in kWh per measured day |
| `BOOTSTRAP_ADMIN_ENABLED` | `false`; enable only for initial administrator creation |
| `BOOTSTRAP_ADMIN_ID` | Required 13-digit ID when bootstrap enabled |
| `BOOTSTRAP_ADMIN_PASSWORD` | Required valid password when bootstrap enabled |
| `BOOTSTRAP_ADMIN_EMAIL` | Required valid email when bootstrap enabled |
| `VITE_API_BASE_URL` | Frontend build-time value; empty uses current origin |
| `ACCOUNT_SEED_ENABLED` | `false`; explicit local sample-account seed (3 ADMIN staff, 5 residents) |
| `ACCOUNT_SEED_ZONE_ID` | `0`; requires an existing positive area ID when account seeding is enabled |
| `METER_SEED_ENABLED` | `false`; explicitly enable synthetic development meter provisioning |
| `METER_SEED_ZONE_ID` | `0`; must be an existing positive area ID when seeding is enabled |
| `API_PROXY_TARGET` | Vite server-only destination, default `http://localhost:8080` |

For a non-Compose Maven run, export variables in the shell or use your environment manager; the backend does not automatically read a root `.env`. Compose reads `.env` itself. `VITE_` variables are compiled into public JavaScript: never put secrets there.

Bootstrap creates a default area only when none exists and creates the administrator only when its ID is absent. It does not promote an existing resident with the same ID and does not reset an existing password. Disable bootstrap after creation; invalid configuration fails startup rather than silently creating a weak account. Demo uses its explicit credentials from the project README.

## Local workflow

1. Start the backend, then run `npm ci` and `npm run dev` in `EM System FrontEnd`.
2. Keep the browser on a consistent hostname. Vite's strict port prevents silent changes that invalidate configured CORS origins.
3. Use the resident demo credentials to inspect usage and acknowledge alerts.
4. Use the administrator credentials and Administration button to provision another meter or submit readings.
5. Register a new resident against a provisioned unassigned meter in the matching area.

If port 8080 is occupied, choose a backend `PORT` and set frontend `API_PROXY_TARGET` accordingly. If changing Vite `PORT`, permit that exact browser origin in backend `FRONTEND_ORIGINS`.

## Building and serving

`mvn -f emsystem/pom.xml verify` produces `emsystem/target/emsystem-1.0-SNAPSHOT.jar`. Run with Java 21 and explicit environment variables. `npm run build` produces `EM System FrontEnd/dist`. Serve it behind a reverse proxy forwarding the documented API prefixes to the backend. The provided Nginx configuration does this for Compose; Vite preview alone is not a production API proxy.

For a hosted deployment, configure TLS, `COOKIE_SECURE=true`, exact frontend origins, MySQL TLS/credentials, backups and log retention. Avoid activating `demo` on a hosted environment. The application stores sessions in one backend instance; configure shared sessions before scaling to multiple instances.

## Data maintenance

Meter release preserves historic readings, usage and alerts. Reassignment resets the consumption baseline by incrementing the assignment generation. Meter counter resets/replacements are intentionally rejected by normal ingestion; reconcile or replace the meter under a controlled maintenance process. Never subtract a decreasing counter to manufacture consumption.

Administrative usage CRUD is available for corrected/imported periods. It requires an existing owner/meter and disallows overlap. Reconcile conflicting usage before submitting a reading that would cover the same interval. Deletes are limited by foreign keys to preserve referenced history. No automatic cascade or destructive migration is configured.

For backups and upgrades, use the [migration runbook](MIGRATIONS.md). Stopping Compose retains its named volume. Deleting that volume deletes the database and is not part of normal restart instructions.

## Repository and automation

Generated `target/`, `node_modules/`, `dist/`, local H2 database files, Finder metadata and environment secrets are ignored. Previously tracked build artifacts/database files were removed from the Git index while preserving local files. Only these generated-file removals were staged; application edits remain reviewable in the working tree.

GitHub Actions defines backend H2 tests/package verification, frontend tests/lint/build, and a MySQL 8.4 integration run using an ephemeral service database. It runs on pushes and pull requests. No deployment is automated.

## Remaining rollout work

The monitoring workflow is implemented; municipal production integration remains context-specific. Connect an authenticated hardware/device ingestion channel, verify residents' entitlement to claim a property, configure password recovery/email verification if required, review framework dependencies, add operational audit/monitoring and a backup restore drill, and load-test real volumes. Hardware, SMS/email, tariffs and billing are not simulated as completed integrations. The existing local MySQL 8.0.46 schema upgrade and backend startup were subsequently verified through JDBC; the full CI MySQL suite and Compose deployment still need execution before relying on them for deployment.

## Seeded development meters

The local MySQL database has five test meter numbers, `CT-0001001` through `CT-0001005`, initially unassigned in Bellville (Northern Suburbs), area ID 7. Registration must select the matching area. See [inventory and repeatable opt-in seed](DEVELOPMENT-METERS.md); availability changes after accounts claim meters.

## Municipal workspace

Residents use `/resident`; administrators use `/municipal`. Sign-in redirects by role and backend roles protect both API surfaces. Registration now creates pending meter-link requests requiring staff approval. See [municipal portal and rollout guide](MUNICIPAL-PORTAL.md). `STALE_READING_DAYS` defaults to 2 and controls active-meter data freshness indicators. Restart the backend and deploy the updated frontend/proxy together for V4.

## Local test accounts

Three staff and five resident logins are documented in [test accounts](TEST-ACCOUNTS.md), together with their meters, initial passwords, reading histories and pending approval scenario. These MySQL accounts are separate from the in-memory demo. Normal startup leaves the account seed disabled; repeat runs preserve changed credentials and reviewed requests.
