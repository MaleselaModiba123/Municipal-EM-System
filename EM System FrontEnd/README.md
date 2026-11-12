# Municipal monitoring frontend

React resident portal and administration UI. See the [project README](../README.md) and [API documentation](../docs/API.md) for setup and behavior.

- `npm ci`: install the committed dependency tree.
- `npm run dev`: serve on port 5173 with a same-origin API proxy to localhost:8080.
- `npm test`: exercise request routing, CSRF handling and errors.
- `npm run format`: apply Prettier formatting.
- `npm run format:check`: verify formatting (also checked in CI).
- `npm run lint`: run Oxlint.
- `npm run build`: create `dist/`.

`VITE_API_BASE_URL` defaults to an empty string. Use a same-origin reverse proxy in deployment (provided Nginx configuration). `API_PROXY_TARGET` changes the development proxy destination; `PORT` changes the development server port. A changed browser origin must also be permitted in backend `FRONTEND_ORIGINS`. Production preview does not provide the development API proxy.

The browser stores no account/password/token in localStorage. Authentication is restored through `/auth/me` using the HttpOnly session cookie. Data pages expose refresh/retry controls and handle loading, empty results and server errors.

Resident URLs live under `/resident`; staff URLs live under `/municipal`. Both use shared sign-in, with role-based landing pages and server authorization. Resident API calls use `/api/resident`, staff calls `/api/municipal`; proxy `/api` to the backend and let frontend fallback serve portal URLs. See the [municipal portal guide](../docs/MUNICIPAL-PORTAL.md) for approvals, inventory and audit behavior.

See [code standards](../CONTRIBUTING.md) for the source structure and contribution conventions.
