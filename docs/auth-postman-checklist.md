# Authentication and role authorization: manual Postman checklist

## Setup

- On a fresh development database, Flyway applies V1/V2/V3 automatically at app startup. V2 contains one test account per role; its comment documents the shared test password. Do not use these test credentials in a deployed environment.
- Set `DB_URL`, `DB_USER`, and `DB_PASS`; start the app at `http://localhost:8080`.
- The app uses in-memory servlet HTTP sessions. Postman must retain cookies; login sets `JSESSIONID`, which expires when the server restarts.

## Obtain a CSRF token

- [ ] Send `GET {{baseUrl}}/api/auth/csrf`.
- [ ] Keep the returned `XSRF-TOKEN` cookie. For state-changing calls, send the response token in the response's `headerName` header (`X-XSRF-TOKEN`).
- [ ] Response shape: `{ "token": "...", "headerName": "X-XSRF-TOKEN" }`.

## Citizen self-registration

- [ ] With the CSRF cookie and header, send `POST {{baseUrl}}/api/auth/register` with JSON fields `name`, `email`, and `password`. Do not send a role; the server always assigns `CITIZEN`.
- [ ] Constraints: name required, max 100; email required, valid format, max 150; password required, 12–72 characters.
- [ ] Expect HTTP 201 and `{ "userId": 10, "email": "citizen@example.test", "role": "CITIZEN" }`. Duplicate email returns 409; invalid fields return 400.
- [ ] Log in separately through `/api/auth/login` to establish a session.

```http
POST /api/auth/register
Content-Type: application/json
X-XSRF-TOKEN: {{csrfToken}}

{"name":"Civic Reporter","email":"citizen@example.test","password":"<12-72 character password>"}
```

```json
{"userId":10,"email":"citizen@example.test","role":"CITIZEN"}
```

## Login success

- [ ] Send `POST {{baseUrl}}/api/auth/login` with JSON, a valid CSRF header, and correct credentials.
- [ ] Expect HTTP 200, `JSESSIONID`, and body `{ "userId": 1, "email": "admin@example.test", "role": "ADMIN" }`. No password/hash is returned.

```http
POST /api/auth/login
Content-Type: application/json
X-XSRF-TOKEN: {{csrfToken}}

{"email":"admin@example.test","password":"<provisioned password>"}
```

## Login failure

- [ ] Send an incorrect password or unknown email with a valid CSRF header.
- [ ] Expect HTTP 401 with the generic response below. Unknown email and wrong password are intentionally indistinguishable.

```json
{
  "timestamp": "2026-12-12T10:00:00Z",
  "status": 401,
  "error": "Unauthorized",
  "message": "Authentication failed",
  "path": "/api/auth/login",
  "details": {}
}
```

## Anonymous protected request

- [ ] Clear cookies; send `GET {{baseUrl}}/api/protected/admin`.
- [ ] Expect HTTP 401 with the standard error envelope.

## Authenticated role checks

Run each row with the matching role account and cookie jar. Try the same endpoint as a different role and expect HTTP 403.

Use the shared development test password documented in `V2__seed_data_corrected.sql` for these seeded emails:

| Role | Account | Request | Matching role | Other role |
|---|---|---|---|---|
| ADMIN | `admin@aegis.com` | `GET /api/protected/admin` | 200 `{"message":"Protected endpoint access granted","role":"ADMIN"}` | 403 |
| OFFICER | `officer@aegis.com` | `GET /api/protected/officer` | 200 `{"message":"Protected endpoint access granted","role":"OFFICER"}` | 403 |
| CITIZEN | `citizen@aegis.com` | `GET /api/protected/citizen` | 200 `{"message":"Protected endpoint access granted","role":"CITIZEN"}` | 403 |
| SUPERVISOR | `supervisor@aegis.com` | `GET /api/protected/supervisor` | 200 `{"message":"Protected endpoint access granted","role":"SUPERVISOR"}` | 403 |
| WORKER | `worker@aegis.com` | `GET /api/protected/worker` | 200 `{"message":"Protected endpoint access granted","role":"WORKER"}` | 403 |

## Logout

- [ ] Obtain a CSRF token if needed; send `POST {{baseUrl}}/api/auth/logout` with the CSRF cookie and header.
- [ ] Expect HTTP 204. Retry a protected endpoint and expect 401.

## Endpoint documentation

- `GET /api/auth/csrf` — public; no body; returns token and header name and sets the `XSRF-TOKEN` cookie.
- `POST /api/auth/register` — public; requires CSRF token; JSON `RegisterRequest` (`name`, `email`, `password`); assigns `CITIZEN` server-side; returns 201 `AuthResponse`; duplicate email 409; invalid fields 400. Caller logs in separately.
- `POST /api/auth/login` — public; requires CSRF token; JSON `LoginRequest` (`email`, `password`); returns `AuthResponse` (`userId`, `email`, `role`) and `JSESSIONID`; invalid credentials 401; invalid fields 400.
- `POST /api/auth/logout` — authenticated; requires CSRF token; no body; returns 204 and invalidates session.
- `POST /api/admin/users` — ADMIN only; requires CSRF token; JSON `CreateUserRequest` (`name`, `email`, `role`, `password`); assigns any of the five roles, hashes password with BCrypt, returns 201 `AuthResponse`; duplicate email 409; invalid fields 400; non-admin 403.
- `GET /api/protected/{admin|officer|citizen|supervisor|worker}` — authenticated and requires the matching role; no body; returns `message` and `role`; anonymous 401 and wrong role 403.

Example admin provisioning request:

```json
{"name":"New Field Officer","email":"new.officer@aegis.com","role":"OFFICER","password":"<12-72 character temporary password>"}
```

The system administrator must deliver the provisioned login ID and temporary password through the team's approved account-delivery process. The API response never returns the password/hash.

## Schema and provisioning

`AppUser` and `AppUserRepository` map the Flyway `users` table: `user_id`, `name`, `email`, `password_hash`, `role`, and `created_at`. Role mapping converts Java enum names to lowercase MySQL enum values. V2 seeds one test account per role. Outside development, ADMIN, OFFICER, SUPERVISOR, and WORKER accounts must be provisioned by the system with BCrypt hashes. CITIZEN accounts may self-register through the endpoint above.
