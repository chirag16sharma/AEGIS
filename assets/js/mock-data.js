/**
 * InfraWatch — Mock Infrastructure Dataset
 * Structured for easy replacement with REST API responses (e.g., GET /api/assets).
 */

window.INFRAWATCH_DATA = {
  zones: [
    "North District",
    "Central Metro",
    "East Industrial",
    "Riverfront Corridor",
    "South Suburban"
  ],

  categories: [
    "Bridge & Overpass",
    "Water Pipeline",
    "Power Substation",
    "Traffic Signal",
    "Street Lighting",
    "Stormwater Drain"
  ],

  assets: [
    {
      id: "AST-1042",
      name: "Harborview Suspension Bridge",
      category: "Bridge & Overpass",
      zone: "Riverfront Corridor",
      location: "Route 9 & East Pier",
      status: "operational",
      health: 94,
      uptime: "99.8%",
      loadPct: 68,
      installedYear: 2016,
      lastInspection: "2026-11-18",
      nextInspection: "2027-02-18",
      inspector: "M. Alvarez",
      sensors: {
        primaryLabel: "Vibration RMS",
        primaryValue: "1.4 mm/s",
        secondaryLabel: "Deck Temp",
        secondaryValue: "19.2 °C",
        tertiaryLabel: "Strain Gauge",
        tertiaryValue: "312 µε"
      },
      telemetryTrend: [91, 92, 93, 93, 94, 94, 94],
      inspections: [
        { date: "2026-11-18", inspector: "M. Alvarez", score: 94, outcome: "Passed", notes: "Cable tension and expansion joints within tolerance." },
        { date: "2026-08-14", inspector: "R. Chen", score: 92, outcome: "Passed", notes: "Minor surface corrosion treated on Pier 3." },
        { date: "2026-05-10", inspector: "M. Alvarez", score: 91, outcome: "Passed", notes: "Routine structural ultrasound complete." }
      ],
      maintenance: [
        { date: "2026-10-02", title: "Bearing Lubrication & Seal Check", tech: "Civic Structural Team B", type: "Preventive" },
        { date: "2026-06-21", title: "Sensor Node Firmware v4.2 Update", tech: "Telemetry Ops", type: "System" }
      ]
    },
    {
      id: "AST-2088",
      name: "Central Trunk Water Main #4",
      category: "Water Pipeline",
      zone: "Central Metro",
      location: "5th Ave & Market St",
      status: "critical",
      health: 46,
      uptime: "94.1%",
      loadPct: 91,
      installedYear: 2004,
      lastInspection: "2026-11-29",
      nextInspection: "2026-12-08",
      inspector: "K. Patel",
      sensors: {
        primaryLabel: "Line Pressure",
        primaryValue: "41.2 PSI",
        secondaryLabel: "Flow Rate",
        secondaryValue: "1,420 L/m",
        tertiaryLabel: "Acoustic Leak",
        tertiaryValue: "Alert (78 dB)"
      },
      telemetryTrend: [78, 74, 70, 65, 58, 51, 46],
      inspections: [
        { date: "2026-11-29", inspector: "K. Patel", score: 46, outcome: "Action Required", notes: "Acoustic anomaly detected near Valve Chamber B; pressure drop 9%." },
        { date: "2026-09-12", inspector: "K. Patel", score: 72, outcome: "Watchlist", notes: "Valve seal wear observed during flow test." }
      ],
      maintenance: [
        { date: "2026-12-01", title: "Emergency Bypass & Clamp Dispatch", tech: "Waterworks Crew #1", type: "Urgent" },
        { date: "2026-04-15", title: "Cathodic Protection Anode Replacement", tech: "Corrosion Unit", type: "Preventive" }
      ]
    },
    {
      id: "AST-3105",
      name: "East Grid Substation Alpha",
      category: "Power Substation",
      zone: "East Industrial",
      location: "Sector 7 Industrial Pkwy",
      status: "warning",
      health: 71,
      uptime: "98.6%",
      loadPct: 84,
      installedYear: 2012,
      lastInspection: "2026-11-22",
      nextInspection: "2026-12-20",
      inspector: "D. Okafor",
      sensors: {
        primaryLabel: "Transformer Temp",
        primaryValue: "76.4 °C",
        secondaryLabel: "Bus Voltage",
        secondaryValue: "33.1 kV",
        tertiaryLabel: "Peak Load",
        tertiaryValue: "84%"
      },
      telemetryTrend: [84, 83, 80, 79, 75, 73, 71],
      inspections: [
        { date: "2026-11-22", inspector: "D. Okafor", score: 71, outcome: "Watchlist", notes: "Cooling fan #2 running above baseline temperature during evening peak." },
        { date: "2026-07-19", inspector: "D. Okafor", score: 85, outcome: "Passed", notes: "Thermal imaging clear across all switchgear bays." }
      ],
      maintenance: [
        { date: "2026-11-25", title: "Transformer Oil Dielectric Sampling", tech: "Grid HV Specialists", type: "Diagnostic" },
        { date: "2026-03-08", title: "Breaker Relay Calibration", tech: "Grid HV Specialists", type: "Preventive" }
      ]
    },
    {
      id: "AST-4190",
      name: "Civic Center Smart Signal Grid",
      category: "Traffic Signal",
      zone: "Central Metro",
      location: "1st St to 8th St Corridor",
      status: "operational",
      health: 96,
      uptime: "99.9%",
      loadPct: 54,
      installedYear: 2022,
      lastInspection: "2026-11-10",
      nextInspection: "2027-05-10",
      inspector: "L. Gomez",
      sensors: {
        primaryLabel: "Controller Sync",
        primaryValue: "0.4 ms",
        secondaryLabel: "Battery Backup",
        secondaryValue: "100%",
        tertiaryLabel: "Active Loops",
        tertiaryValue: "24 / 24"
      },
      telemetryTrend: [95, 95, 96, 96, 95, 96, 96],
      inspections: [
        { date: "2026-11-10", inspector: "L. Gomez", score: 96, outcome: "Passed", notes: "Adaptive timing and pedestrian beacons verified." }
      ],
      maintenance: [
        { date: "2026-09-18", title: "UPS Battery Load Test", tech: "Mobility Systems", type: "Preventive" }
      ]
    },
    {
      id: "AST-5214",
      name: "North Ridge LED Corridor",
      category: "Street Lighting",
      zone: "North District",
      location: "Highland Blvd (4.2 km)",
      status: "maintenance",
      health: 82,
      uptime: "96.4%",
      loadPct: 48,
      installedYear: 2019,
      lastInspection: "2026-11-28",
      nextInspection: "2027-01-15",
      inspector: "S. Novak",
      sensors: {
        primaryLabel: "Active Luminaires",
        primaryValue: "112 / 118",
        secondaryLabel: "Power Draw",
        secondaryValue: "14.2 kW",
        tertiaryLabel: "Photocell Lux",
        tertiaryValue: "Nominal"
      },
      telemetryTrend: [89, 88, 86, 85, 84, 83, 82],
      inspections: [
        { date: "2026-11-28", inspector: "S. Novak", score: 82, outcome: "Maintenance", notes: "6 pole drivers scheduled for swap along northbound median." }
      ],
      maintenance: [
        { date: "2026-12-03", title: "LED Driver & Surge Arrester Replacement", tech: "Electrical Crew 4", type: "Scheduled" }
      ]
    },
    {
      id: "AST-6033",
      name: "South Basin Stormwater Pump #2",
      category: "Stormwater Drain",
      zone: "South Suburban",
      location: "Meadow Creek Outfall",
      status: "warning",
      health: 68,
      uptime: "97.2%",
      loadPct: 77,
      installedYear: 2014,
      lastInspection: "2026-11-26",
      nextInspection: "2026-12-12",
      inspector: "R. Chen",
      sensors: {
        primaryLabel: "Basin Level",
        primaryValue: "2.4 m",
        secondaryLabel: "Impeller Current",
        secondaryValue: "44.8 A",
        tertiaryLabel: "Screen Blockage",
        tertiaryValue: "28%"
      },
      telemetryTrend: [80, 78, 76, 74, 71, 69, 68],
      inspections: [
        { date: "2026-11-26", inspector: "R. Chen", score: 68, outcome: "Watchlist", notes: "Debris accumulation on intake grate after storm event; cleaning queued." }
      ],
      maintenance: [
        { date: "2026-10-19", title: "Intake Grate & Float Switch Cleaning", tech: "Drainage Ops", type: "Preventive" }
      ]
    },
    {
      id: "AST-1129",
      name: "Oakwood Rail Overpass",
      category: "Bridge & Overpass",
      zone: "North District",
      location: "Oakwood Ave & Rail Mile 14",
      status: "operational",
      health: 89,
      uptime: "99.5%",
      loadPct: 61,
      installedYear: 2015,
      lastInspection: "2026-10-30",
      nextInspection: "2027-04-30",
      inspector: "M. Alvarez",
      sensors: {
        primaryLabel: "Vibration RMS",
        primaryValue: "1.9 mm/s",
        secondaryLabel: "Joint Gap",
        secondaryValue: "14.1 mm",
        tertiaryLabel: "Tilt Sensor",
        tertiaryValue: "0.02°"
      },
      telemetryTrend: [88, 88, 89, 89, 90, 89, 89],
      inspections: [
        { date: "2026-10-30", inspector: "M. Alvarez", score: 89, outcome: "Passed", notes: "Abutment drainage clear; guardrail anchors tight." }
      ],
      maintenance: [
        { date: "2026-08-05", title: "Deck Asphalt Resealing", tech: "Civic Structural Team A", type: "Preventive" }
      ]
    },
    {
      id: "AST-2194",
      name: "Riverfront Booster Station",
      category: "Water Pipeline",
      zone: "Riverfront Corridor",
      location: "Dockside Pump House",
      status: "operational",
      health: 92,
      uptime: "99.7%",
      loadPct: 63,
      installedYear: 2020,
      lastInspection: "2026-11-15",
      nextInspection: "2027-03-15",
      inspector: "K. Patel",
      sensors: {
        primaryLabel: "Discharge PSI",
        primaryValue: "64.0 PSI",
        secondaryLabel: "Pump Efficiency",
        secondaryValue: "91%",
        tertiaryLabel: "Chlorine Residual",
        tertiaryValue: "1.1 mg/L"
      },
      telemetryTrend: [90, 91, 91, 92, 92, 92, 92],
      inspections: [
        { date: "2026-11-15", inspector: "K. Patel", score: 92, outcome: "Passed", notes: "VFD drives balanced; zero seal leakage." }
      ],
      maintenance: [
        { date: "2026-09-02", title: "Flow Meter Calibration", tech: "Waterworks Crew #2", type: "Preventive" }
      ]
    }
  ],

  alerts: [
    {
      id: "ALT-901",
      assetId: "AST-2088",
      assetName: "Central Trunk Water Main #4",
      severity: "critical",
      message: "Acoustic leak signature > 75 dB & 9% pressure drop detected",
      time: "18 mins ago"
    },
    {
      id: "ALT-900",
      assetId: "AST-3105",
      assetName: "East Grid Substation Alpha",
      severity: "warning",
      message: "Transformer core temperature elevated to 76.4 °C",
      time: "1 hr ago"
    },
    {
      id: "ALT-899",
      assetId: "AST-6033",
      assetName: "South Basin Stormwater Pump #2",
      severity: "warning",
      message: "Intake screen blockage at 28% following heavy rainfall",
      time: "3 hrs ago"
    },
    {
      id: "ALT-898",
      assetId: "AST-5214",
      assetName: "North Ridge LED Corridor",
      severity: "maintenance",
      message: "Scheduled driver replacement window active (Crew 4)",
      time: "5 hrs ago"
    }
  ]
};
