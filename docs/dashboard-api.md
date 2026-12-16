# Dashboard, search, and map API

All endpoints require an authenticated session (`JSESSIONID`) and the CSRF token workflow applies only to state-changing requests. Read access below is available to all five roles: `ADMIN`, `OFFICER`, `CITIZEN`, `SUPERVISOR`, `WORKER`. JSON enum values in query parameters use uppercase names.

## Dashboard

### `GET /api/dashboard/summary`

No request body or query parameters.

Response `200`:

```json
{
  "openReports": 12,
  "overdueReports": 3,
  "unassignedReports": 4,
  "averageResponseSeconds": 2520.0,
  "averageResolutionSeconds": 86400.0
}
```

`openReports`: reports whose status is neither `COMPLETED` nor `VERIFIED`.
`overdueReports`: distinct open reports with at least one work order whose `due_date` is before the database current date.
`unassignedReports`: reports in `REPORTED` or `UNDER_REVIEW` with no work order.
Average response is the mean seconds from `reports.created_at` to the earliest `status_history.updated_at` for a non-`reported` status. Average resolution is mean seconds from `reports.created_at` to the earliest `verified` history event. An average is JSON `null` if there are no qualifying history events. Counts are whole numbers.

## Report filters

### `GET /api/reports`

Optional combinable query parameters: `status` (`REPORTED`, `UNDER_REVIEW`, `ASSIGNED`, `IN_PROGRESS`, `COMPLETED`, `VERIFIED`), `priority` (`LOW`, `MEDIUM`, `HIGH`, `CRITICAL`), `category` (free-text category, case-insensitive exact match). Omitted filters do not constrain results. Example: `GET /api/reports?status=ASSIGNED&category=road`.

Response `200`: array of report DTOs:

```json
[
  {
    "id": 41,
    "title": "Pothole on Main Road",
    "location": "Ward 4, Main Road",
    "description": "Large pothole near crossing",
    "category": "road",
    "latitude": 12.9716,
    "longitude": 77.5946,
    "status": "Assigned",
    "priority": "HIGH",
    "photoUrl": null,
    "createdAt": "2026-12-16T09:30:00"
  }
]
```

Invalid enum or malformed parameter returns `400`; anonymous returns `401`.

## Asset filters

### `GET /api/assets?category=ROAD`

Optional `category`: `ROAD`, `STREETLIGHT`, `BRIDGE`, `PARK`, `DRAIN`, `PIPELINE`, `BUILDING`. Omit to return all assets. Assets schema has category but no report status or priority columns, so only category applies to assets.

Response `200`: array of asset DTOs `{id,name,zone,location,category,latitude,longitude,condition,photoUrl}`. Invalid category returns `400`; anonymous returns `401`.

## Leaflet map reports

### `GET /api/reports/map`

No parameters. Returns only reports with both coordinates populated, sorted by ID. Shape matches fields consumed by `frontend/map.html` (`id`, `title`, `category`, `latitude`, `longitude`, `status`):

```json
[
  {"id":41,"title":"Pothole on Main Road","status":"Assigned","category":"road","latitude":12.9716,"longitude":77.5946}
]
```

The page currently reads browser `localStorage`; this endpoint supplies the equivalent server-side collection for the Leaflet integration. `401` when unauthenticated.

## Query implementation

Dashboard aggregate SQL (MySQL):

```sql
SELECT COUNT(*) FROM reports r WHERE r.status NOT IN ('completed','verified');

SELECT COUNT(DISTINCT r.report_id)
FROM reports r JOIN work_orders w ON w.report_id=r.report_id
WHERE w.due_date < CURRENT_DATE AND r.status NOT IN ('completed','verified');

SELECT COUNT(*) FROM reports r
WHERE r.status IN ('reported','under_review')
AND NOT EXISTS (SELECT 1 FROM work_orders w WHERE w.report_id=r.report_id);

SELECT AVG(TIMESTAMPDIFF(SECOND,r.created_at,h.first_response))
FROM reports r JOIN (
  SELECT report_id,MIN(updated_at) first_response FROM status_history
  WHERE status <> 'reported' GROUP BY report_id
) h ON h.report_id=r.report_id;

SELECT AVG(TIMESTAMPDIFF(SECOND,r.created_at,h.resolved_at))
FROM reports r JOIN (
  SELECT report_id,MIN(updated_at) resolved_at FROM status_history
  WHERE status='verified' GROUP BY report_id
) h ON h.report_id=r.report_id;
```

Report filtering uses JPQL predicates for optional `status`, `priority`, and case-insensitive exact `category`. Asset category uses `findByCategoryOrderByIdAsc`. Map query uses `latitude IS NOT NULL AND longitude IS NOT NULL`.

Flyway migration `V5__add_dashboard_search_indexes.sql` adds indexes for `reports(status)`, `reports(priority)`, `assets(category)`, and `work_orders(due_date)`. Production availability depends on applying Flyway migrations before serving these routes.
