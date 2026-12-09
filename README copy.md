# InfraWatch — Public Infrastructure Asset Monitoring System (Frontend)

A clean, responsive **Bootstrap 5** frontend featuring a **Civic Slate & Deep Navy** theme for monitoring municipal public infrastructure assets (bridges, water pipelines, power substations, traffic signals, street lighting, and stormwater systems).

## Pages Included

- **`login.html`** — Split-screen operator sign-in page with role selection, password visibility toggle, Bootstrap validation, and one-click demo credential fill.
- **`index.html`** — Operations Dashboard layout with a collapsible Deep Navy sidebar, sticky top navigation bar, 4 KPI summary cards, category health progress bars, municipal zone status list, recent telemetry alerts feed, and priority assets table.
- **`assets.html`** — Asset Directory / Inventory screen with live search, category/zone/status filters, sorting, health progress indicators, and a working **Register Asset** modal.
- **`asset-detail.html`** — Asset Inspector screen (supports `?id=AST-1042`, etc.) featuring asset header metadata, 4 key metric cards, 7-week SVG health trend chart, live sensor telemetry readout, specifications card, inspection logs table, maintenance timeline, and a working **Log Inspection** modal.

## Project Structure

```text
├── login.html
├── index.html
├── assets.html
├── asset-detail.html
└── assets/
    ├── css/
    │   └── theme.css        # Civic Slate & Deep Navy Bootstrap 5 overrides & shell styles
    └── js/
        ├── mock-data.js     # Structured sample infrastructure dataset
        └── app.js           # Shared shell, auth demo flow, filters & detail renderer
```

## Running Locally

Open `login.html` or `index.html` directly in any modern browser, or serve the folder with any static server (e.g., VS Code Live Server or `python -m http.server 8080`).

## Backend Integration Notes

- Replace the `INFRAWATCH_DATA` reads in `assets/js/app.js` with `fetch()` calls to your backend REST endpoints (e.g., `GET /api/assets`, `GET /api/assets/:id`, `POST /api/assets`, `POST /api/assets/:id/inspections`).
- Theme colors and Bootstrap variables are centralized under `:root` in `assets/css/theme.css`.
