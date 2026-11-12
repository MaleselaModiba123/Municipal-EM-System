# Municipal Electricity Monitoring System

A resident portal and municipal administration application built with React, Spring Boot, Java 21 and MySQL. Residents request a provisioned meter for municipal approval, inspect consumption calculated from cumulative readings, manage their profile and acknowledge high-usage alerts. Administrators use a separate municipal portal to monitor areas, review requests, inspect/audit meters, manage statuses and ingest readings through a controlled simulator/API.

## Run the demonstration

Requirements: Java 21, Maven 3.9+, Node.js 22.12+ and npm. No MySQL installation is needed for this mode.

In one terminal, from the repository root:

```sh
mvn -f emsystem/pom.xml spring-boot:run -Dspring-boot.run.profiles=demo
```

In another terminal:

```sh
cd "EM System FrontEnd"
npm ci
npm run dev
```

Open <http://localhost:5173>. Vite forwards API requests to port 8080. Keep the same hostname throughout the session; localhost and 127.0.0.1 have different cookies.

| Demo account | User ID | Password |
|---|---|---|
| Resident | `9001015800001` | `DemoResident123!` |
| Administrator | `9001015800000` | `DemoAdmin123!` |

The resident has three consumption intervals (20, 25 and 55 kWh) and one high-usage alert. Meter `CT-DEMO-002` is available for a new resident request in the seeded Bellville area; staff must approve it before assignment. Residents land at `/resident`, administrators at `/municipal`. The demo database is in memory and resets when the backend stops. These credentials and records are enabled only by the explicit `demo` profile.

## Run with MySQL

Use an empty MySQL database and a dedicated database user. Set `DATABASE_URL`, `MYSQL_USER` and `MYSQL_PASSWORD`; see [configuration](docs/OPERATIONS.md). Flyway creates the schema and Hibernate validates it. For an existing database, follow the [migration procedure](docs/MIGRATIONS.md) first—automatic baselining is deliberately disabled.

To run the whole stack in Docker:

```sh
cp .env.example .env
# Edit .env to choose database and bootstrap administrator credentials.
docker compose up --build
```

Open <http://localhost:8081>. MySQL data persists in the named Docker volume. No resident data is automatically seeded in this deployment. Sign in as the configured bootstrap administrator, provision areas/meters, then register a resident. Disable `BOOTSTRAP_ADMIN_ENABLED` and restart after initial administrator creation. The local Compose configuration serves HTTP; configure TLS and secure cookies for a hosted deployment.

## Verify

```sh
mvn -f emsystem/pom.xml verify
cd "EM System FrontEnd"
npm test
npm run lint
npm run build
```

Backend tests use an isolated in-memory H2 database with all Flyway migrations and Spring Security enabled. They never use the configured development MySQL database. CI also defines a separate MySQL 8.4 verification job. Frontend service tests use Node's built-in test runner.

## Documentation

- [Complete system report and operating documentation (Word)](<docs/documentation/EMS Documentation Updated.docx>)
- [Presentation dataset and demo walkthrough](docs/PRESENTATION-DATA.md)
- [Frontend design, interactions and responsive verification](docs/FRONTEND-DESIGN.md)
- [Local MySQL test account logins](docs/TEST-ACCOUNTS.md)
- [Municipal/resident portals, approvals and audit](docs/MUNICIPAL-PORTAL.md)
- [Development meter numbers and seeding](docs/DEVELOPMENT-METERS.md)
- [Implementation log and changes](docs/IMPLEMENTATION-LOG.md)
- [Architecture, data model and calculation rules](docs/ARCHITECTURE.md)
- [API contract and authorization](docs/API.md)
- [Setup, configuration and operations](docs/OPERATIONS.md)
- [Database migrations and existing-data handling](docs/MIGRATIONS.md)
- [Acceptance procedure and verification results](docs/TESTING.md)

Hardware ingestion, billing, password recovery and outbound email/SMS are outside this implementation. The controlled reading API supplies the input for the completed monitoring workflow; see documented operational limitations before a public rollout.

## Code standards

See [CONTRIBUTING.md](CONTRIBUTING.md) for source layout, responsibility boundaries, formatting and verification commands.
