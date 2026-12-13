# Work Orders and report status lifecycle

## Lifecycle state machine

```text
Reported -> Under Review -> Assigned -> In Progress -> Completed -> Verified
```

Only adjacent forward transitions accepted. Skip, repeat, backward, or terminal-state transitions return HTTP 409 with a clear `Invalid Status Transition` error. `Assigned` cannot be requested through the status endpoint; create a work order to assign the report.

| Transition/action | Authorization |
|---|---|
| Reported → Under Review | ADMIN, OFFICER, SUPERVISOR |
| Under Review → Assigned | ADMIN, OFFICER, SUPERVISOR through `POST /api/work-orders` only |
| Assigned → In Progress | WORKER assigned to that report |
| In Progress → Completed | WORKER assigned to that report |
| Completed → Verified | ADMIN, SUPERVISOR |

Role and assignment violations return HTTP 403. IDs and target status are resolved server-side; callers cannot supply `fromStatus`, actor ID, or a history row.

## Assign worker, priority, deadline

`POST /api/work-orders` — authenticated ADMIN, OFFICER, or SUPERVISOR; requires CSRF cookie/header.

Request JSON:

```json
{
  "reportId": 12,
  "workerId": 4,
  "priority": "HIGH",
  "dueDate": "2026-12-20"
}
```

| Field | Type | Constraints |
|---|---|---|
| `reportId` | positive integer | required; report must be Under Review |
| `workerId` | positive integer | required; must exist in `workers` |
| `priority` | enum | required: `LOW`, `MEDIUM`, `HIGH`, `CRITICAL` |
| `dueDate` | ISO date | required; today or future |

Returns `201 Created`, `Location: /api/work-orders/{id}`, and `WorkOrderResponse` containing `id`, `reportId`, `workerId`, `priority`, `dueDate`, `assignedByUserId`, `assignedAt`.

Assignment creates WorkOrder, transitions Report Under Review → Assigned, and writes StatusHistory in one database transaction. Failure in any write rolls back all changes.

## Change report status

`PATCH /api/reports/{id}/status` — ADMIN, OFFICER, SUPERVISOR, or WORKER with transition-specific authorization; requires CSRF cookie/header.

Request JSON:

```json
{
  "toStatus": "In Progress",
  "notes": "Crew started repair at site"
}
```

`toStatus` required; accepts lifecycle labels (for example `Under Review`, `In Progress`) or enum tokens (`UNDER_REVIEW`, `IN_PROGRESS`). `notes` optional, max 2,000 characters. Client does not send current status. Server locks report row, reads current status, verifies next edge and actor authorization, updates report, then writes history in same transaction.

Returns `200` `ReportStatusResponse`: `reportId`, `fromStatus`, `toStatus`, `historyId`, `changedAt`.

## Read status history

`GET /api/reports/{id}/status-history` — any authenticated role; no request body. Returns ordered `StatusHistoryResponse[]` with `id`, `reportId`, `fromStatus`, `toStatus`, `updatedByUserId`, `updatedByEmail`, `changedAt`, and `notes`.

New status changes always write `from_status`, target `status`, actor, time, and notes. The initial report creation also records `null → Reported`. V4 adds nullable `from_status`; legacy seeded history rows retain `null` because their prior state cannot be reconstructed safely.

## Error behavior

| Status | Meaning |
|---|---|
| `400` | Invalid request body, path ID, or enum/date value |
| `401` | Missing/invalid session |
| `403` | Role is not allowed; worker is not assigned; CSRF token missing/invalid |
| `404` | Report, worker, or authenticated user not found |
| `409` | Invalid lifecycle edge or attempted direct assignment without WorkOrder |
| `500` | Unexpected failure; no stack trace returned |

Errors use shared `ApiErrorResponse` envelope.

## Automated test cases

- `ReportStatusStateMachineTest.acceptsEveryAdjacentTransitionInLifecycleOrder`: all five valid edges accepted.
- `ReportStatusStateMachineTest.rejectsSkippingBackwardAndRepeatedTransitions`: skip, reverse, repeat, and post-Verified transitions rejected.
- `ReportLifecycleServiceTest.validTransitionUpdatesReportAndWritesFromToActorAndTimestamp`: verifies state update and full matching history row.
- `ReportLifecycleServiceTest.invalidSkipLeavesReportAndHistoryUntouched`: invalid edge leaves both repositories unchanged.
- `ReportLifecycleServiceTest.citizenCannotForceReviewTransition`: unauthorized role rejected before writes.
- `ReportLifecycleServiceTest.workerMustOwnLatestAssignmentToAdvanceWork`: unassigned worker cannot start work.

Run with `mvn test`. These are unit/service tests; DB-backed rollback behavior still requires running against MySQL.
