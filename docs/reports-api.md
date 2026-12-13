# Reports API — Dev D contract

## Submit a report

`POST /api/reports` consumes `multipart/form-data`. The caller must have an authenticated session and send the CSRF cookie/header (`XSRF-TOKEN` / `X-XSRF-TOKEN`). Any authenticated role may submit. The server takes `reported_by` from the signed-in account; the client cannot supply an ID or status.

### Multipart fields

| Field | Part type | Required | Constraints and behavior |
|---|---|---:|---|
| `title` | text | yes | nonblank; max 160 characters |
| `location` | text | yes | nonblank free text; max 300 characters |
| `description` | text | no | max 5,000 characters; blank is saved as null |
| `category` | text | yes | nonblank; max 100 characters; accepts the form's category label (for example `Road`, `Electricity`, `Water Supply`, `Sanitation`, `Other`) |
| `latitude` | decimal text | no | range -90 through 90; must be supplied together with longitude |
| `longitude` | decimal text | no | range -180 through 180; must be supplied together with latitude |
| `photo` | file | no | JPEG (`image/jpeg`, `.jpg`/`.jpeg`), PNG (`image/png`, `.png`), or WebP (`image/webp`, `.webp`); max 5 MiB; declared MIME type, extension, and image signature must agree |

The photo is optional. An empty/missing photo stores `photo_url = NULL`. Unsupported type, mismatched MIME/extension/signature, and oversized photo return HTTP 400 with a field-specific error. The multipart request limit is 6 MiB to allow the text parts around a 5 MiB photo.

Do not set a multipart `Content-Type` boundary manually in Postman/curl; let the client generate it.

### cURL example

```sh
curl -X POST "http://localhost:8080/api/reports" \
  -b "JSESSIONID=$JSESSIONID; XSRF-TOKEN=$XSRF_TOKEN" \
  -H "X-XSRF-TOKEN: $XSRF_TOKEN" \
  -F "title=Large pothole on Main Road" \
  -F "location=Main Road, near the central bus stop" \
  -F "description=The pothole is deep and spans part of the left lane." \
  -F "category=Road" \
  -F "latitude=12.9716000" \
  -F "longitude=77.5946000" \
  -F "photo=@./pothole.jpg;type=image/jpeg"
```

Omit the `photo` part for a report without an image. Omit both coordinate fields if coordinates are unavailable.

### Success response

Returns HTTP `201 Created`, a `Location: /api/reports/{id}` header, and a `ReportResponse` DTO. The server generates the numeric ID, sets status to `Reported`, records the authenticated user, and sets `createdAt`.

```json
{
  "id": 11,
  "title": "Large pothole on Main Road",
  "location": "Main Road, near the central bus stop",
  "description": "The pothole is deep and spans part of the left lane.",
  "category": "Road",
  "latitude": 12.9716000,
  "longitude": 77.5946000,
  "status": "Reported",
  "photoUrl": "c975b588-9d1b-4b70-9677-563a2163dc0a.jpg",
  "createdAt": "2026-12-13T10:30:00"
}
```

When no photo is supplied, `photoUrl` is `null`.

### Error responses

All errors use the shared envelope `{ "timestamp": "...", "status": 400, "error": "Validation Failed", "message": "Request validation failed", "path": "/api/reports", "details": { "photo": "..." } }`.

| Status | Cases |
|---|---|
| `400` | Missing/blank/oversized text, invalid coordinates, only one coordinate supplied, invalid photo type/extension/content, photo over 5 MiB, request over multipart limit, malformed multipart body |
| `401` | No authenticated session |
| `403` | CSRF token missing/invalid |
| `404` | Authenticated principal has no matching user row |
| `500` | Unexpected persistence or local storage failure; response does not expose stack traces |

## Photo storage and deployment

Photos are stored on local disk under configurable `app.uploads.dir` (environment variable `APP_UPLOADS_DIR`; default `./uploads/reports/`). The server names each file `{UUID}.{validated-original-extension}` and stores only that generated filename in `reports.photo_url`; raw bytes are not stored in MySQL. The default uploads directory is gitignored. Local disk is for the current single-server MVP; revisit cloud object storage when horizontal scaling is needed, and mount a persistent volume with backups in deployment. The filename is a relative storage reference, not a public URL.

## Database migration

Flyway applies lowercase V1 schema, V2 development seed, then V3. V3 adds required `title` and `location` to `reports` and backfills existing seeded rows before enforcing NOT NULL. It also adds nullable `zone` and `location` fields to `assets` for the current form data.
