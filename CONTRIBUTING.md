# Code standards

## Project layout

The repository contains two applications. Keep the existing directory names so deployment,
IDE settings and CI continue to work.

| Location | Responsibility |
| --- | --- |
| `EM System FrontEnd/src/pages/` | Resident and municipal screens |
| `EM System FrontEnd/src/components/` | Reusable presentation and layout |
| `EM System FrontEnd/src/hooks/` | Session, navigation and asynchronous resource lifecycles |
| `EM System FrontEnd/src/routing/` | URL policies and portal route selection |
| `EM System FrontEnd/src/services/` | HTTP transport and API operations |
| `EM System FrontEnd/src/lib/` | Pure formatting, validation and energy calculations |
| `EM System FrontEnd/src/styles/` | Shared, responsive and portal styles |
| `emsystem/src/main/java/za/ac/cput/controller/` | HTTP mapping, validation and authenticated identity |
| `emsystem/src/main/java/za/ac/cput/dto/` | Request and response contracts, grouped by feature |
| `emsystem/src/main/java/za/ac/cput/service/` | Business rules and transaction boundaries |
| `emsystem/src/main/java/za/ac/cput/repository/` | Database access and locking queries |
| `emsystem/src/main/java/za/ac/cput/domain/` | Persistent entities and domain values |
| `emsystem/src/main/resources/db/migration/` | Append-only Flyway schema migrations |

## Frontend

Use function components and hooks. Keep routing, session restoration and network lifecycles
out of page rendering where a shared hook already covers them. Use `services/api.js` for
credentialed requests, CSRF and consistent HTTP errors. Put resident operations in
`ResidentService.js` and account operations in `UserService.js`.

Use `useResource` for loading, error and retry handling. It ignores results after unmount or
path changes; `useDashboard` retains the last successful dashboard while refreshing. Keep pure
calculations in `lib/` so they can be tested without a browser. Use PascalCase for components
and API service modules, camelCase for hooks and pure helper modules.

Prettier defines JavaScript, JSX and CSS formatting: two spaces, single quotes and no
semicolons. Run these commands from `EM System FrontEnd/`:

```sh
npm run format
npm run format:check
npm run lint
npm test
npm run build
```

CI checks formatting, lint, tests and the production build. `src/index.css` is the stylesheet
entry point. Its imports preserve the cascade: shared rules precede theme and portal
refinements. Keep that order when editing styles; moving an override earlier can alter layouts.

## Backend

Use four spaces, explicit imports in new or refactored classes, braces around conditionals,
and one statement per line. Use constructor injection with final dependencies. Name methods
for the business operation, and extract coherent steps when a method combines validation,
calculation and persistence.

Controllers validate transport inputs and pass the authenticated identity into services.
Services own transactions, ownership checks and repository orchestration. Prefer typed records
for new API contracts; preserve JSON field names when replacing existing map responses.
Legacy municipal response records and map responses remain in `MunicipalService` for now.

Keep writes that must succeed together inside a public `@Transactional` service method.
Use read-only transactions for query services. Preserve repository locks, assignment generation
checks, resident scoping and Johannesburg date semantics during refactors. Tests must cover
observable behavior, particularly authorization, persisted profile changes, reading intervals,
reassignment and idempotent actions.

Run from `emsystem/`:

```sh
mvn --batch-mode verify
```

The default test configuration uses isolated H2 databases; CI also verifies against MySQL.
Java formatting is currently a review convention rather than an automated build check.

## Change discipline

Keep generated build output, local databases and credentials out of commits. Add migrations
instead of editing an applied migration. Explain behavior changes and relevant validation in
pull requests. Keep dependency upgrades separate from structural refactors unless the change
requires a new development tool.
