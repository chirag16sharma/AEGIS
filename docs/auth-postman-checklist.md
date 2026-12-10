# Authentication and role authorization: manual Postman checklist

## Setup

- Ensure the placeholder `app_users` table has one enabled user per role. User rows must store a BCrypt hash in `password_hash`; plaintext passwords are never stored.
- Set `DB_URL`, `DB_USER`, and `DB_PASS`; start the app and use `http://localhost:8080` as the base URL.
- In Postman, enable cookie handling. Login responses set `JSESSIONID`; subsequent requests in that Postman session send it automatically.
- Request contract: JSON content type. `POST /api/auth/login` accepts `{ "email": "...", "password": "..." }` and returns `{ "userId": 1, "email": "...", "role": "ADMIN" }` with HTTP 200.

## Login success

- [ ] Send `POST {{baseUrl}}/api/auth/login` with a provisioned user and correct password.
- [ ] Expect HTTP 200, a `JSESSIONID` cookie, and body fields `userId`, `email`, and `role`; verify no password/hash is returned.

```http
POST /api/auth/login
Content-Type: application/json

{"email":"admin@example.test","password":"CorrectHorse9!"}
```

```json
{"userId":1,"email":"admin@example.test","role":"ADMIN"}
```

## Login failure

- [ ] Send the same request with an incorrect password or unknown email.
- [ ] Expect HTTP 401 and `{"error":"Invalid email or password"}`; response must not distinguish unknown email from wrong password.

```json
{"error":"Invalid email or password"}
```

## Anonymous protected request

- [ ] Clear cookies; send `GET {{baseUrl}}/api/protected/admin`.
- [ ] Expect HTTP 401.

## Authenticated role checks

Run each row with the matching user, preserving that login's cookie jar. Then try the same URL as a different role and expect HTTP 403.

| Role | Login account role | Request | Matching role expected | Other role expected |
|---|---|---|---|---|
| ADMIN | `admin@example.test` | `GET /api/protected/admin` | 200 `{"message":"Protected endpoint access granted","role":"ADMIN"}` | 403 |
| OFFICER | `officer@example.test` | `GET /api/protected/officer` | 200 `{"message":"Protected endpoint access granted","role":"OFFICER"}` | 403 |
| CITIZEN | `citizen@example.test` | `GET /api/protected/citizen` | 200 `{"message":"Protected endpoint access granted","role":"CITIZEN"}` | 403 |
| SUPERVISOR | `supervisor@example.test` | `GET /api/protected/supervisor` | 200 `{"message":"Protected endpoint access granted","role":"SUPERVISOR"}` | 403 |
| WORKER | `worker@example.test` | `GET /api/protected/worker` | 200 `{"message":"Protected endpoint access granted","role":"WORKER"}` | 403 |

## Logout

- [ ] With a logged-in cookie, send `POST {{baseUrl}}/api/auth/logout`; expect HTTP 204.
- [ ] Retry that role's protected URL; expect HTTP 401.

## Endpoint documentation

- `POST /api/auth/login` — public; request is `LoginRequest` (`email`, `password`), response is `AuthResponse` (`userId`, `email`, `role`), session cookie set; invalid credentials 401; invalid fields 400.
- `POST /api/auth/logout` — authenticated; no body; response 204; invalidates session.
- `GET /api/protected/{admin|officer|citizen|supervisor|worker}` — authenticated and requires the matching role; no request body; returns `message` and `role`; anonymous 401, wrong role 403. These five routes are temporary authorization stubs to demonstrate the consistent `@PreAuthorize("hasRole('ROLE')")` pattern.

## Pending schema handoff

`AppUser` and `AppUserRepository` are temporary placeholders, not Dev B's finalized schema. Assumed fields: generated numeric `id`, unique case-insensitive email (repository lookup ignores case), BCrypt `passwordHash`, one `UserRole`, and `enabled`. No seed users are included. Replace/map this adapter to Dev B's entity and repository before treating login as integrated with the team's real database. Self-registration is not implemented pending the role policy decision.
