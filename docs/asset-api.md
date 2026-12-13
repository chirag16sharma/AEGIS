# Asset CRUD API

The API consumes the canonical `assets` table. All response bodies use `AssetResponse`; JPA entities are not returned.

## Final authorization

| Operation | Method/path | Required roles |
|---|---|---|
| List assets | `GET /api/assets` | ADMIN, OFFICER, CITIZEN, SUPERVISOR, WORKER |
| Get one asset | `GET /api/assets/{id}` | ADMIN, OFFICER, CITIZEN, SUPERVISOR, WORKER |
| Create asset | `POST /api/assets` | CITIZEN, OFFICER |
| Update asset | `PUT /api/assets/{id}` | OFFICER, SUPERVISOR |
| Delete asset | `DELETE /api/assets/{id}` | ADMIN |

All paths require a valid authenticated session. Wrong role returns 403; missing/invalid session returns 401. Role checks use `@PreAuthorize` on every controller method.

## Request and response fields

`AssetRequest` JSON fields:

| Field | Type | Requirement/constraints |
|---|---|---|
| `name` | string | required, 1–150 characters |
| `zone` | string | required, max 100 characters; preserved separately from category |
| `location` | string | required, max 300 characters; temporary free-text location |
| `category` | enum string | required: `ROAD`, `STREETLIGHT`, `BRIDGE`, `PARK`, `DRAIN`, `PIPELINE`, `BUILDING` |
| `latitude` | decimal | optional, -90 through 90 |
| `longitude` | decimal | optional, -180 through 180 |
| `condition` | enum string | optional: `GOOD`, `FAIR`, `POOR`, `CRITICAL` |

`AssetResponse` fields: `id`, `name`, `zone`, `location`, `category`, `latitude`, `longitude`, `condition`, `photoUrl`.

```json
{
  "name": "Northside pedestrian bridge",
  "zone": "Riverfront Corridor",
  "location": "Route 9 and East Pier",
  "category": "BRIDGE",
  "latitude": 12.9716,
  "longitude": 77.5946,
  "condition": "FAIR"
}
```

## Frontend field mapping

- The screen's `zone` values (North District, Central Metro, East Industrial, Riverfront Corridor, South Suburban) do not represent asset categories. V3 preserves them in nullable `assets.zone`; they are not coerced into the category enum.
- `location` is kept in nullable `assets.location` as the temporary free-text field. Coordinates are independently stored in `location_lat` and `location_lng`. Replace free text with coordinate/map selection when geocoding is wired up.
- Remove the form's initial operational status and baseline health inputs. Neither is accepted by AssetRequest. Health is computed from inspections; the report lifecycle status `REPORTED` is server-assigned when a Report is created, not an Asset condition.
- Map category labels only where meaning is direct: Bridge & Overpass → `BRIDGE`; Water Pipeline → `PIPELINE`; Street Lighting → `STREETLIGHT`; Stormwater Drain → `DRAIN`; Road → `ROAD`.
- `Power Substation` and `Traffic Signal` have no equivalent in the current category enum. The form must not map these to an unrelated category. Dev C should use canonical category options or coordinate a schema change before submitting those types.
- API category and condition values are uppercase Java enum strings; converters store the lowercase MySQL enum values.

## Endpoint contract

| Method/path | Request | Success | Error cases |
|---|---|---|---|
| `GET /api/assets` | no body | `200` `AssetResponse[]` | `401`, `403`, `500` |
| `GET /api/assets/{id}` | positive numeric ID; no body | `200` `AssetResponse` | `400` invalid ID, `401`, `403`, `404`, `500` |
| `POST /api/assets` | JSON `AssetRequest` | `201` `AssetResponse`, `Location: /api/assets/{id}` | `400` invalid JSON/fields, `401`, `403`, `500` |
| `PUT /api/assets/{id}` | positive numeric ID and full JSON `AssetRequest` | `200` `AssetResponse` | `400` invalid ID/body, `401`, `403`, `404`, `500` |
| `DELETE /api/assets/{id}` | positive numeric ID; no body | `204` no body | `400` invalid ID, `401`, `403`, `404`, `500` |

Errors use the shared envelope `{ "timestamp": "...", "status": 400, "error": "Validation Failed", "message": "Request validation failed", "path": "/api/assets", "details": {} }`.
