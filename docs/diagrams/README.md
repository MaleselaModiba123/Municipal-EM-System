# System diagrams

These diagrams describe the implemented Municipal EM System as at 5 November 2026. They show MySQL, the separate resident and municipal React portals, Spring Security, transactional services and the current assignment/reading lifecycle.

| Diagram | Image for insertion | Vector for scaling | Editable Mermaid |
|---|---|---|---|
| System architecture | [PNG](system-architecture.png) | [SVG](system-architecture.svg) | [Mermaid](system-architecture.mmd) |
| Registration, approval and usage sequence | [PNG](resident-meter-sequence.png) | [SVG](resident-meter-sequence.svg) | [Mermaid](resident-meter-sequence.mmd) |

Use PNG for simple insertion into Word or PowerPoint. SVG preserves sharp text when scaled. The sequence is intentionally tall to retain readable detail; use its SVG or view it separately when presenting. The `.mmd` files contain the same logical flows for Mermaid editors. `render-diagrams.mjs` builds the styled SVG/PNG layouts using the bundled Node runtime and Sharp; it does not execute the Mermaid files.

## Interpretation

- Architecture: solid application layers are implemented. The dashed future panel separates IoT/dataset telemetry, connected grid assets and evaluated AI/maintenance capabilities that are not implemented. Nginx represents the provided deployment option, not a claim that it is running locally. The shared Fetch client belongs to the React application; the proxy forwards its requests.
- Sequence: the happy path begins with an existing inactive meter and an already authenticated staff member. Registration creates a resident and pending request without activating the meter. Staff approval assigns and activates it in a transaction. Rejection keeps an available meter inactive. Faulty and retired meters cannot be assigned.
- Reading ingestion currently requires ADMIN access through manual/API tooling. It is not shown as automated IoT. The first reading is a baseline; subsequent eligible readings produce consumption. An interval average above the configured threshold produces a HIGH_USAGE alert. The diagram condenses repository interactions under the MySQL lifeline.
- Writes require CSRF and appropriate session access. Registration and CSRF retrieval are public routes. Resident dashboard access scopes data to the session identity. Conflicting or invalid writes roll back.
- Current ingestion accepts one reading per meter per calendar day. Predicted faults, lifespan estimates and automatic network control are not current system outputs.

The diagrams were checked against `SecurityConfig`, `UserController`, `UserService`, `MeterLinkService`, `SmartMeterService`, `ReadingController`, `ReadingService`, `ResidentController`, `MunicipalService` and the Flyway migrations. No application or database behavior changed when creating them.
