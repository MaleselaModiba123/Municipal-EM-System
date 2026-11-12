# Presentation dataset

Prepared on 5 November 2026 in the existing local MySQL database. All new people, properties and consumption measurements are fictional. This is a coherent synthetic demonstration dataset, not observations from municipal infrastructure, research participants, IoT hardware or trained AI.

## Preserved existing records

Malesela Modiba and Thabiso retain their original user records, passwords, roles, addresses, meter assignments and linked history. Their two meters were preserved, including CT-0001001 despite its older development property reference. Existing areas and historical audit entries remain unchanged. Before/after comparisons of all protected user/meter rows and their linked readings, consumption, alerts and requests passed inside the replacement transaction.

Removed the eight known `Test Municipal Staff` / `Test Resident` fixtures, their associated current meter requests, readings, usage and alerts, and the nine removable legacy development meters. Historical audit entries still document earlier activity; they are not current accounts or current assignments. Unrecognised accounts are protected rather than classified as test users based on their names.

## Current dataset

| Item | Presentation fixtures | Database total after replacement |
|---|---:|---:|
| Municipal staff (ADMIN) | 3 | 3 |
| Residents | 24 | 26 |
| Meters | 32 | 34 |
| Assigned ACTIVE meters | 20 | 22 |
| Available unassigned INACTIVE meters | 9 | 9 |
| Unassigned FAULTY meters | 2 | 2 |
| Unassigned RETIRED meters | 1 | 1 |
| Pending assignment requests | 3 | 3 |
| Rejected requests | 1 | 1 |
| Daily cumulative readings | 1,715 | 1,715 |
| Daily consumption intervals | 1,696 | 1,696 |
| Open municipal alerts | 5 | 5 |
| Resolved high-usage alerts | 2 | 2 |

The profiles cover all eight existing areas. Seventeen residents have complete 90-day consumption histories. Two have histories that end early to demonstrate stale readings, and one assigned resident awaits a first reading. Three residents await approval, and one has a rejected request with feedback.

The baseline is 6 August 2026, with the newest readings on 4 November 2026 at 07:00 Africa/Johannesburg. Daily household use varies by household, weekday/weekend and a small seasonal pattern. Five deliberately selected days exceed the existing 30 kWh/day alert threshold. Every usage interval equals the difference between its adjacent cumulative readings. Two open staff-only inspection alerts describe fictional meter defects; they do not claim automatic hardware fault detection.

## Login sheet

The generated passwords and all 27 login IDs are in the private, Git-ignored file:

`.local-backups/presentation-logins-20261105-145916.md`

This file has permissions 600. Staff share one generated presentation password and residents another. Passwords are BCrypt hashes in MySQL. Existing users' passwords were neither read out nor reset. IDs use a reserved synthetic namespace and are not verified South African identity numbers; email addresses use reserved `.example` domains.

Recommended demo accounts:

| Name | Login ID | Scenario |
|---|---|---|
| Naledi Jacobs | 9900000101001 | Municipal overview, inventory, approvals and audit |
| Luthando Mbeki | 9900000101002 | Staff review and inspection examples |
| Ayesha Davids | 9900000101003 | Municipal reporting |
| Zanele Dlamini | 9900000102001 | Bellville household with 90 days of usage and a recent high-use alert |
| Luke Daniels | 9900000102018 | Stale reading history |
| Nadia Abrahams | 9900000102020 | Assigned meter awaiting its first reading |
| Sibusiso Zulu | 9900000102021 | Pending meter assignment |
| Nicole Meyer | 9900000102024 | Rejected request and municipal feedback |

All three staff currently have the implemented ADMIN role. Their names/scenarios do not introduce new granular permissions.

## Suggested presentation walkthrough

1. Sign in as Naledi. Show the municipal counts and area comparison. Default November consumption is **976.13 kWh**, while the inventory/queue cards describe the current state.
2. Open inventory. Compare ACTIVE, INACTIVE and FAULTY filters. Demonstration meter numbers run from CT-73241001 to CT-73241032.
3. Open Approvals. Show three pending requests and the rejection feedback. An actual approval changes the data, so leave these unchanged during rehearsal if you want the original presentation state.
4. Show the open usage and inspection alerts. Explain that the implemented alerts are rules or recorded inspection scenarios. AI prediction is future work.
5. Sign out and sign in as Zanele. Her all-time use is **839.27 kWh**, with **91 cumulative readings**. The default 30-day overview shows **298.85 kWh** across 29 measured days. Inspect the 3 November spike of **37.37 kWh** and the monthly history.
6. Optionally show a pending resident's Account page to explain why the meter remains inactive until approval.

Only the demonstration accounts were used during verification. No approvals, acknowledgments, repairs, profile changes or real-user logins were performed. Screenshots: [resident](screenshots/presentation-resident.png) and [municipal](screenshots/presentation-municipal.png).

These totals are a snapshot. Approving requests, changing status or recording new readings changes them. Reading freshness also changes as time passes. No background simulator continually refreshes this dataset.

## Backup and replacement procedure

Committed-run backup: `.local-backups/emsystem-before-presentation-20261105-145916.sql` (all MySQL tables, permissions 600, Git ignored). A separate backup exists for the prior rollback validation run.

The explicit maintenance job is `scripts/presentation/PresentationData.java`, launched from the repository root with Java 21 and the project's existing cached dependencies:

```sh
sh scripts/presentation/run.sh --validate-rollback
sh scripts/presentation/run.sh --apply
```

These are replacement commands, not normal application startup instructions. The first performs the full insertion/validation and rolls row changes back; MySQL auto-increment sequences may acquire gaps. The second writes a fresh backup and private credentials sheet, validates and commits atomically. Foreign keys remain enabled. A failure rolls changes back. The job locks relevant rows during the short maintenance transaction, so avoid simultaneous edits.

The job accepts the existing `DATABASE_URL`, `MYSQL_USER` and `MYSQL_PASSWORD` environment configuration, with the same local MySQL defaults as the application. It rejects non-loopback database hosts, changed legacy fixture accounts, conflicting presentation identifiers and legacy meters with another resident's historical data. It preserves unknown existing users. It deliberately refuses to rerun once the presentation namespace exists, preventing an accidental reset of rehearsal changes. It never runs automatically or changes Flyway migrations.

Do not enable the older account/meter seeds for this presentation, because they can recreate the superseded test fixtures. Restore a backup into a separate database for recovery inspection, then plan any live restoration explicitly. Historical SQL backups contain personal data and password hashes and must stay private.

## Verification

To repeat the HTTP verification while the backend is running on localhost:8080:

```sh
python3 scripts/presentation/verify.py --credentials-file .local-backups/presentation-logins-20261105-145916.md
```

This signs into fictional accounts and updates their normal last-login timestamps. Assertions describe the prepared snapshot and will need adjustment if you approve requests, change meters or rehearse other mutations.

- Full replacement validated once with rollback, then applied in one transaction with a fresh backup.
- Protected records compared before/after, unchanged.
- Database checks covered status/assignment consistency, exact cumulative differences, date/area validity and request ownership.
- HTTP checks authenticated all 27 new accounts, verified role-specific dashboards and cross-role denial, checked every resident's history/request state, verified logout, and reconciled area totals with the municipal total.
- Browser checks confirmed the named resident's charts and the municipal dashboard with the new dataset. No application server was started or stopped for this work; the user's existing processes remained in use.
