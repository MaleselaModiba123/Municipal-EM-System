# Database migration runbook

## New databases

Flyway runs automatically before JPA initializes. `ddl-auto=validate` prevents Hibernate from making undocumented schema changes. Four immutable versioned migrations define the completed schema:

1. `V1__initial_schema.sql`: legacy-compatible users, zones, meters, usage and alerts.
2. `V2__secure_monitoring.sql`: string usage user IDs, resident role, user/meter optimistic versions, assignment generations, recipient/acknowledgment fields, reading history and query indexes.
3. `V3__relational_integrity.sql`: foreign keys linking users/zones, meters/users/zones, usage/users/meters, alerts/users/meters and readings/users/meters.

4. `V4__municipal_workspace.sql`: area snapshots, meter status, independent alert resolution, approval requests and audit history; existing assignments remain valid.
5. `V5__assignment_driven_meter_status.sql`: converts unassigned ACTIVE meters to INACTIVE, defaults new inventory to INACTIVE and adds a CHECK preventing ACTIVE without an owner or INACTIVE with an owner. FAULTY/RETIRED blocks, assignments, accounts and history are retained. Deploy with the updated backend; older assignment logic is incompatible with this constraint. Back up first and restart the backend as part of deployment.

H2 demo/test uses MySQL compatibility mode and the same migrations. Empty MySQL databases use the MySQL driver. Schema creation, migration and Hibernate validation are part of the backend test startup. A dedicated CI job is configured to run the suite against MySQL 8.4.

## Existing databases

The previous project used Hibernate `update` and included local H2 files; schemas and data may vary. **No existing local database was migrated or deleted during the initial implementation.** A later user startup-fix session backed up and upgraded the verified local MySQL schema to V3; see the implementation log. The procedure below remains necessary for other existing databases. Automatic Flyway baselining is disabled. A nonempty database without Flyway history fails startup deliberately rather than guessing its version.

1. Stop writes and create a database backup. Restore it to a separate migration clone and verify that the restore can be read.
2. Compare the clone's actual tables, columns and types with V1. In particular, earlier user IDs may be integers or strings, addresses may be absent, and stored passwords may predate BCrypt. V1 is a baseline only when its schema matches; resolve differences explicitly on the clone before baselining.
3. Run `scripts/legacy-data-audit.sql` against the clone. Review orphan zones/users/meters, invalid IDs/date ranges, overlapping periods, case-insensitive meter/email collisions and invalid records. Repair each through a reviewed mapping/import. Do not silently discard records.
4. Resolve the old integer usage user IDs **before V3**. V2 casts the old integer to text; it cannot recover a lost 13-digit identity or leading zeroes. Supply a verified old-ID-to-account mapping in a reviewed data migration; never guess. A fresh database plus a validated import is often simpler than adapting a partially populated development schema.
5. Normalize meter numbers to trimmed uppercase and emails to trimmed lowercase after resolving collisions. Existing BCrypt hashes remain usable; legacy plaintext passwords require a controlled password reset or one-time reviewed hashing migration. Never log/export credentials into the repository.
6. Using Flyway CLI or an equivalent controlled Flyway connection on the clone, explicitly baseline at version 1 **only after confirming the V1 schema matches**. Add the reviewed data correction migration before relational constraints if the dataset needs one; do not run V3 against known orphans. The shipped migrations target clean/new databases; customized historical data needs this reviewed upgrade path.
7. Apply V2/V3 on the clone, validate row counts/ownership/date ranges, run the integration suite, create an administrator with explicit bootstrap settings and execute the acceptance workflow. Only then repeat the reviewed procedure against the target database after another backup.
8. Disable bootstrap, restart and confirm normal login. Retain the backup and migration log until acceptance is complete.

If the schema already contains some V2 columns, do not baseline as V1 and rerun column additions. Determine the actual schema and use a separately reviewed reconciliation migration. Do not edit a migration after it has been applied to a real environment; add a new version instead.

## Historical semantics

Existing meter latest-counter fields are retained. New ingestion's first historical reading becomes the baseline; it does not reconstruct unknown prior consumption. Legacy alerts without recipients stay administrator-visible and are not assigned arbitrarily. Newly created alerts must have a recipient. No delete cascades are installed: referenced records cannot be removed accidentally through CRUD.

## Failure and rollback

MySQL DDL may commit independently of the transaction. On migration failure, stop the application, inspect the actual schema and Flyway history, and restore the tested backup or apply a reviewed corrective migration. Do not blindly run Flyway repair or enable Hibernate `update` to suppress failures. The Docker named volume is persistent data, not a rollback mechanism.
