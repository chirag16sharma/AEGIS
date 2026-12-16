# AEGIS API reference

Base path: `/api`. JSON uses UTF-8. Authenticated calls use the session cookie (`JSESSIONID`) created by login. Spring Security CSRF protection applies to state-changing calls: first fetch `/api/auth/csrf`, retain `XSRF-TOKEN`, and echo its token in the returned header (normally `X-XSRF-TOKEN`).

Roles: `ADMIN`, `OFFICER`, `CITIZEN`, `SUPERVISOR`, `WORKER`. Role names are serialized uppercase. Report status values are `REPORTED`, `UNDER_REVIEW`, `ASSIGNED`, `IN_PROGRESS`, `COMPLETED`, `VERIFIED` (accepted also as lower-case DB values or display labels). Asset category values: `ROAD`, `STREETLIGHT`, `BRIDGE`, `PARK`, `DRAIN`, `PIPELINE`, `BUILDING`; condition: `GOOD`, `FAIR`, `POOR`, `CRITICAL`; work-order priority: `LOW`, `MEDIUM`, `HIGH`, `CRITICAL`.

Errors use `{timestamp,status,error,message,path,details}`. `details` maps invalid field names to messages. Common statuses: 400 invalid JSON, enum, validation, or multipart; 401 missing/invalid session; 403 authenticated role denied; 404 resource absent; 409 invalid state transition or conflicting unique value; 413 upload exceeds multipart limit; 500 unexpected server error.

## Authentication and health

| Method and path | Role | Request | Success |
|---|---|---|---|
| `GET /api/health` | Public | none | `200 {"status":"UP"}`; process liveness only |
| `GET /api/auth/csrf` | Public | none | `200 {"token":"…","headerName":"X-XSRF-TOKEN"}` and CSRF cookie |
| `POST /api/auth/register` | Public | JSON `{name,email,password}`. Name 1–100 chars; valid email ≤150; password 12–72 chars. Creates CITIZEN only. | `201 {userId,email,role}`; caller logs in separately |
| `POST /api/auth/login` | Public | JSON `{email,password}` | `200 {userId,email,role}` plus `JSESSIONID`; bad credentials `401` |
| `POST /api/auth/logout` | Any authenticated role | CSRF header; no body | `204`; invalidates session |

## Assets

`AssetResponse`: `{id,name,zone,location,category,latitude,longitude,condition,photoUrl}`. Coordinates nullable; if provided must be latitude -90…90 and longitude -180…180.

| Method and path | Role | Request | Success / errors |
|---|---|---|---|
| `GET /api/assets` | All five | none | `200 AssetResponse[]` |
| `GET /api/assets/{id}` | All five | positive integer ID | `200 AssetResponse`; `404` absent; `400` invalid ID |
| `POST /api/assets` | CITIZEN, OFFICER | JSON `{name,zone,location,category,latitude,longitude,condition}`. Name ≤150, zone nonblank ≤100, location nonblank ≤300; enum values above. | `201 AssetResponse`, `Location: /api/assets/{id}`; `400` invalid fields |
| `PUT /api/assets/{id}` | OFFICER, SUPERVISOR | Same full request as create | `200 AssetResponse`; `400`, `404` |
| `DELETE /api/assets/{id}` | ADMIN | positive integer ID | `204`; `400`, `404`, `409` if referenced data prevents deletion |

## Reports and lifecycle

`ReportResponse`: `{id,title,location,description,category,latitude,longitude,status,photoUrl,createdAt}`. `title` required ≤160; `location` required ≤300; `description` optional ≤5000; `category` required ≤100; coordinates optional but must be supplied together and within geographic ranges. Photo is optional. Allowed photo formats are JPEG (`image/jpeg`, `.jpg`/`.jpeg`), PNG (`image/png`, `.png`), WebP (`image/webp`, `.webp`), maximum 5 MiB. Extension, declared MIME type, and file signature must agree. Stored photo path is returned as `photoUrl`; client must not assume it is an absolute URL.

| Method and path | Role | Request | Success / errors |
|---|---|---|---|
| `POST /api/reports` | Any authenticated role | `multipart/form-data`: text parts `title`, `location`, `description` (optional), `category`, `latitude` and `longitude` together (optional); file part `photo` (optional). | `201 ReportResponse`, initial status `REPORTED`, `Location: /api/reports/{id}`; `400` field/coordinate/photo errors; `413` oversized request |
| `PATCH /api/reports/{id}/status` | ADMIN, OFFICER, SUPERVISOR; WORKER only when assigned | JSON `{toStatus,notes?}`; notes ≤2000 | `200 {reportId,fromStatus,toStatus,historyId,changedAt}`; `400` invalid target/body; `403` role/ownership denied; `404` absent; `409` invalid transition. `ASSIGNED` must be produced by creating a work order, not this route. |
| `GET /api/reports/{id}/status-history` | Any authenticated role | positive integer ID | `200` array ordered oldest first: `{id,reportId,fromStatus,toStatus,updatedByUserId,updatedByEmail,changedAt,notes}`; first `fromStatus` may be null; `404` absent; `400` invalid ID |

Valid flow: `REPORTED → UNDER_REVIEW → ASSIGNED → IN_PROGRESS → COMPLETED → VERIFIED`. Assignment is made through work-order creation. Only assigned worker may advance `ASSIGNED → IN_PROGRESS → COMPLETED`; authorized ADMIN/OFFICER/SUPERVISOR manage other permitted transitions as enforced by lifecycle service.

## Work orders and user provisioning

`POST /api/work-orders` requires JSON `{reportId,workerId,priority,dueDate}`. IDs positive; `dueDate` ISO date `YYYY-MM-DD`, today or future. ADMIN, OFFICER, SUPERVISOR only. Returns `201 {id,reportId,workerId,priority,dueDate,assignedByUserId,assignedAt}` and `Location`; `400` malformed/invalid request, `403` role denied, `404` missing worker/report, `409` report cannot be assigned in its current state.

`POST /api/admin/users` requires ADMIN and JSON `{name,email,role,password}`; name 1–100, valid email ≤150, role one of five roles, password 12–72. Returns `201 {userId,email,role}`. Errors: `400` invalid request, `401` unauthenticated, `403` non-admin, `409` duplicate email.

## Role probes

`GET /api/protected/{role}` is an authenticated diagnostic endpoint. Supported paths are `/admin`, `/officer`, `/citizen`, `/supervisor`, `/worker`; matching role gets `200 {message,role}`, other roles `403`, anonymous `401`.

## Not implemented in this API

Dashboard aggregates, report status/priority/category search, and map-specific report collection endpoints are absent. Existing asset responses include asset coordinates; report creation response includes report coordinates. Do not treat these as list/map APIs.

## Production configuration

Set `DB_URL`, `DB_USER`, `DB_PASS`, and `APP_UPLOADS_DIR` in deployment. `DB_URL` must be a MySQL JDBC URL; Flyway applies `src/main/resources/db/migration` and Hibernate validates schema. `APP_UPLOADS_DIR` must point to persistent storage with write permissions, backup coverage, and capacity for uploaded photos. Multipart file limit is 5 MiB and request limit is 6 MiB. Photo storage currently uses local disk; cloud bucket and DB BLOB are not implemented.
