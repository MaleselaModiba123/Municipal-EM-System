> Superseded locally on 5 November 2026: the generic test accounts below were replaced with the [presentation dataset](PRESENTATION-DATA.md). This page describes the older opt-in seed, not the current local logins. Do not re-enable it for the presentation.

# Local MySQL test accounts

Created on 4 November 2026 for local resident/municipal portal testing. These are synthetic test identities, not verified national IDs or real municipal staff. The accounts are added to the existing `emsystem` MySQL database, separately from the in-memory `demo` profile. Existing accounts and their passwords are preserved.

## Login details

Use the **User ID**, not the email address, on the shared login page. Staff automatically enter `/municipal`; residents enter `/resident`.

| Role | Name | User ID | Initial password | Email |
|---|---|---|---|---|
| Staff (`ADMIN`) | Test Municipal Staff 1 | `9900000001001` | `StaffTest1!` | `staff1@municipal.example.test` |
| Staff (`ADMIN`) | Test Municipal Staff 2 | `9900000001002` | `StaffTest2!` | `staff2@municipal.example.test` |
| Staff (`ADMIN`) | Test Municipal Staff 3 | `9900000001003` | `StaffTest3!` | `staff3@municipal.example.test` |
| Resident | Test Resident 1 | `9900000002001` | `ResidentTest1!` | `resident1@municipal.example.test` |
| Resident | Test Resident 2 | `9900000002002` | `ResidentTest2!` | `resident2@municipal.example.test` |
| Resident | Test Resident 3 | `9900000002003` | `ResidentTest3!` | `resident3@municipal.example.test` |
| Resident | Test Resident 4 | `9900000002004` | `ResidentTest4!` | `resident4@municipal.example.test` |
| Resident | Test Resident 5 | `9900000002005` | `ResidentTest5!` | `resident5@municipal.example.test` |

All three staff accounts have the currently implemented `ADMIN` permissions; separate operator/technician roles do not exist yet. All accounts belong to **Bellville (Northern Suburbs), area ID 7** in this local database.

These are documented initial test credentials. The database stores BCrypt hashes, not plaintext. Changing a password later does not change this document, and rerunning the seed does not reset a password. Normal startup does not create these accounts. Do not enable this development seed in a public deployment.

## Resident scenarios

The seed provisions dedicated meters, preserving the earlier `CT-0001001`–`CT-0001005` inventory and any existing real assignments.

| Resident | Meter | Initial state | Daily interval consumption | Total |
|---|---|---|---|---|
| Resident 1 | `CT-0002001` | Approved and assigned | 8, 10, 9 kWh | 27 kWh |
| Resident 2 | `CT-0002002` | Approved and assigned | 14, 12, 16 kWh | 42 kWh |
| Resident 3 | `CT-0002003` | Approved and assigned | 20, 35, 25 kWh | 80 kWh |
| Resident 4 | `CT-0002004` | Approved and assigned | 40, 45, 50 kWh | 135 kWh |
| Resident 5 | `CT-0002005` | Pending staff approval; unassigned | No readings yet | 0 kWh |

Residents 1–4 each have a baseline counter four days before the seed date and three subsequent readings ending the day before the seed. All timestamps are at 09:00 Africa/Johannesburg. The initial counters differ per meter. Meter/property names and profile addresses are synthetic; seeding approved requests explicitly records that no real property entitlement is asserted.

At the default 30 kWh/day threshold, Resident 3 receives one high-usage alert and Resident 4 receives three. Actual alert generation follows the configured threshold at seed time. Municipal alert resolution and resident acknowledgment remain independent.

Resident 5 supplies an approval-queue example. Sign in as any seeded staff account, open Approvals, inspect the request and approve/reject it with a reason. On approval, that resident can refresh Account to see the assigned meter. The meter still needs a baseline and later reading before it has consumption.

## How the seed works

`DevelopmentAccountSeedService` creates all eight accounts and related records in one transaction, through the existing user, meter, approval, reading and audit services. Staff elevation occurs only inside this explicit opt-in development seed and is recorded as `TEST_ACCOUNT_SEEDED`; ordinary registration always creates residents.

- The runner is disabled by default (`ACCOUNT_SEED_ENABLED=false`).
- An existing area ID is required (`ACCOUNT_SEED_ZONE_ID`).
- Existing matching seed IDs/emails/roles are skipped without changing profiles, passwords, assignments, readings or request status.
- Conflicting identities, roles, emails, meters or properties cause failure/rollback; an unrelated resident is never promoted to staff.
- Existing populated/assigned/conflicting meters are not repurposed for new sample residents.
- Repeating the seed does not recreate readings/alerts or reopen reviewed requests.
- Passwords are not written to startup or audit logs. They are listed here because these explicit test logins were requested.

For another local development database, select its actual Bellville area ID, stop any backend using the same port and run from the repository root:

```sh
mvn -f emsystem/pom.xml spring-boot:run \
  -Dspring-boot.run.arguments="--app.seed-accounts.enabled=true --app.seed-accounts.zone-id=7"
```

Alternatively enable `ACCOUNT_SEED_ENABLED=true` and `ACCOUNT_SEED_ZONE_ID=7` for that process. Remove these flags afterward. A direct Maven/IDE run does not automatically read the root `.env`. IDs and initial passwords are deterministic; they belong only in local development/test environments.

## Backup and verification

Before seeding, the local database was checked for account/meter conflicts and backed up to `.local-backups/emsystem-before-account-seed-20261104.sql` (private, Git ignored). It initially held two residents, six meters and eight zones; none of the planned IDs/emails/meter references existed.

Backend `mvn verify` passed with **59 tests**. New tests cover disabled-by-default behavior, exact role counts, BCrypt credentials, histories/alerts/pending requests, preservation after reruns, conflict protection and invalid-area rejection. Runtime seed and login verification results are recorded in the implementation log.

### Completed MySQL/API verification

All eight accounts were committed and authenticated through the actual MySQL-backed API. Each session restored via `/auth/me`, reached its own role's dashboard, received 403 for the other role's dashboard, and logged out successfully. Staff responses omitted password fields. Residents 1–4 had the expected 27/42/80/135 kWh totals and four readings each; Resident 5 had no assigned meter and a PENDING request.

After seeding, the municipal summary showed **7 residents** (the 5 new residents plus 2 existing accounts), **3 newly added staff accounts**, **11 meters**, **6 assigned meters**, **1 pending request**, **4 open alerts**, and **284 kWh** consumption for the current period. Existing users/meters were not reset. The temporary seeding server on port 18083 was stopped; records remain persisted in MySQL.
