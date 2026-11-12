> Presentation update, 5 November 2026: unassigned legacy development inventory was replaced. CT-0001001 remains because it belongs to an existing resident. Use the [presentation dataset](PRESENTATION-DATA.md) for current inventory and logins.

# Development meter inventory

## Seeded local MySQL inventory

On 4 November 2026, five synthetic meters were added to the existing local MySQL `emsystem` database in **Bellville**, district **Northern Suburbs**, area ID **7**.

| Meter number | Unique property reference | Municipal area |
|---|---|---|
| `CT-0001001` | `DEV-PROPERTY-0001001` | Bellville (Northern Suburbs), ID 7 |
| `CT-0001002` | `DEV-PROPERTY-0001002` | Bellville (Northern Suburbs), ID 7 |
| `CT-0001003` | `DEV-PROPERTY-0001003` | Bellville (Northern Suburbs), ID 7 |
| `CT-0001004` | `DEV-PROPERTY-0001004` | Bellville (Northern Suburbs), ID 7 |
| `CT-0001005` | `DEV-PROPERTY-0001005` | Bellville (Northern Suburbs), ID 7 |

All five were initially unassigned, with no readings. Registration can request each meter once; staff must approve before ownership changes. Select **Bellville (Northern Suburbs)** in the registration form and enter one of these numbers. An assigned meter cannot be used by another account until an administrator releases it. Availability changes as users request meters and staff approve; this table records the inventory created, not a live availability list.

No existing users, meter assignments, readings or municipal areas were modified by the seed.

## Repeatable opt-in seed

The records are supplied by `MeterSeedService`, invoked on startup only when `app.seed-meters.enabled=true`. Normal startup leaves this disabled. No test meter data was added to Flyway migrations.

To seed another local development database, first identify the existing area ID using the registration area's API (`GET /zones/getAll`) or administrative database tools. Stop any backend using the same port, then run from the repository root, replacing `7` with the desired existing area ID:

```sh
mvn -f emsystem/pom.xml spring-boot:run \
  -Dspring-boot.run.arguments="--app.seed-meters.enabled=true --app.seed-meters.zone-id=7"
```

Alternatively set `METER_SEED_ENABLED=true` and `METER_SEED_ZONE_ID=7` in the backend process environment. Remove these variables after the one-time seed and start normally. A root `.env` is not automatically read by a direct Maven/IDE run. This seed does not require administrator account bootstrap and does not create users or credentials.

The seed always uses the five fixed meter numbers above. On another database, newly created meters use the explicitly selected area ID; IDs are not portable between databases. Existing records with those numbers are preserved in their original area, even if a repeat run requests another area. The startup log reports the actual area and assignment state for each meter.

## Safety and repeat behavior

- An existing number is skipped without changing its owner, area, property, counter or history.
- Missing numbers are created as unassigned meters, using the normal provisioning service and unique database constraints.
- An absent/invalid area is rejected before inserting meters.
- The operation is transactional. A conflicting property reference or another database error rolls back newly inserted records from that run rather than replacing existing records.
- Simultaneous seed runs are protected by database uniqueness; one can fail safely on a race. Rerunning afterward is idempotent.
- This is synthetic development inventory, not a source of real municipality-issued meter numbers.

## Verification

Backend `mvn verify` passed with 45 tests, including three focused seed tests: disabled by default, creation/repetition without resetting an assigned meter or its readings, and rejection of a missing area without inserts. The local MySQL startup seed committed successfully and reported all five numbers as unassigned in area 7. The temporary seeding instance was stopped afterward; normal startup does not need the seed flags.

## Assignment status (V5)

New seeded/provisioned inventory is INACTIVE. Residents can request an available inactive meter; it becomes ACTIVE only when assigned after approval. Release makes an available meter inactive again. Repeated seeds preserve ownership, status and history. FAULTY and RETIRED remain separate blocked states.
