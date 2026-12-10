# Asset CRUD API (placeholder schema)

## Authorization proposal — awaiting owner confirmation

| Operation | Proposed roles |
|---|---|
| View (list and detail) | ADMIN, OFFICER, CITIZEN, SUPERVISOR, WORKER |
| Create | OFFICER, CITIZEN |
| Edit | OFFICER, SUPERVISOR |
| Delete | ADMIN |

No role annotations have been applied to the CRUD endpoints while this mapping is pending confirmation. The current global security chain requires authentication for these routes. After approval, use method security consistently with `@PreAuthorize("hasAnyRole('OFFICER', 'CITIZEN')")`; for example, apply it to the service/controller operation as the approved policy specifies. Role checks remain server-side.

## Placeholder request and response

The Dev B asset entity/repository are not in the workspace. Current provisional request fields are `name` (required, up to 160 chars), `description` (optional, up to 2000 chars), and `location` (required, up to 300 chars). Create initializes status to `REPORTED`; PUT updates only the detail fields and preserves status. Provisional response fields are `id`, `name`, `description`, `location`, `status`, and `version`. These names, limits, status ownership, and optimistic version field require Dev B confirmation before integration.

## Endpoints for Dev C

| Method and path | Required role | Request shape | Success response | Error cases |
|---|---|---|---|---|
| `GET /api/assets` | Pending approval (proposal: any authenticated role) | No body | `200` JSON array of AssetResponse | `401` unauthenticated; `500` unexpected error |
| `GET /api/assets/{id}` | Pending approval (proposal: any authenticated role) | Positive numeric path ID; no body | `200` AssetResponse | `400` invalid ID; `401` unauthenticated; `404` asset absent; `500` unexpected error |
| `POST /api/assets` | Pending approval (proposal: OFFICER, CITIZEN) | JSON `AssetRequest`: `name`, `description`, `location` | `201` AssetResponse and `Location: /api/assets/{id}` | `400` malformed/invalid fields; `401` unauthenticated; `500` unexpected error |
| `PUT /api/assets/{id}` | Pending approval (proposal: OFFICER, SUPERVISOR) | Positive numeric path ID and full JSON AssetRequest | `200` updated AssetResponse | `400` invalid ID/body; `401` unauthenticated; `404` asset absent; `500` unexpected error |
| `DELETE /api/assets/{id}` | Pending approval (proposal: ADMIN) | Positive numeric path ID; no body | `204` no body | `400` invalid ID; `401` unauthenticated; `404` asset absent; `500` unexpected error |

### AssetRequest example

```json
{
  "name": "Northside pedestrian bridge",
  "description": "Routine inspection required",
  "location": "Northside, Ward 4"
}
```

### AssetResponse example

```json
{
  "id": 42,
  "name": "Northside pedestrian bridge",
  "description": "Routine inspection required",
  "location": "Northside, Ward 4",
  "status": "REPORTED",
  "version": 0
}
```

### Error response shape

Application error responses use `{ "timestamp": "...", "status": 404, "error": "Resource Not Found", "message": "Asset 42 was not found", "path": "/api/assets/42", "details": {} }`. Validation errors use status 400 and `details` maps invalid field names to messages. Authentication failures are returned by Spring Security before controller advice; their status is documented as 401 pending shared security error serialization.

### Role example convention

Use `@PreAuthorize("hasRole('ADMIN')")` for one role and `@PreAuthorize("hasAnyRole('OFFICER', 'SUPERVISOR')")` for an approved list. Spring's role helpers add the `ROLE_` prefix to authority names.
