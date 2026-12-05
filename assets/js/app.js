/**
 * InfraWatch — Frontend Application Logic
 * Handles shared shell behavior, auth demo flow, dashboard rendering,
 * asset directory filtering, and dynamic asset detail views.
 */

(function () {
  'use strict';

  const STORAGE_KEYS = {
    USER: 'infrawatch_user',
    CUSTOM_ASSETS: 'infrawatch_custom_assets',
    EXTRA_INSPECTIONS: 'infrawatch_extra_inspections'
  };

  const STATUS_META = {
    operational: { label: 'Operational', badgeClass: 'iw-badge-operational', barClass: 'bg-success' },
    warning: { label: 'Warning', badgeClass: 'iw-badge-warning', barClass: 'bg-warning' },
    critical: { label: 'Critical', badgeClass: 'iw-badge-critical', barClass: 'bg-danger' },
    maintenance: { label: 'Maintenance', badgeClass: 'iw-badge-maintenance', barClass: 'bg-info' }
  };

  /* --------------------------------------------------------------------------
     Data Access Helpers
     -------------------------------------------------------------------------- */

  function getAssets() {
    const base = (window.INFRAWATCH_DATA && window.INFRAWATCH_DATA.assets) || [];
    let custom = [];
    let extraInspections = {};

    try {
      custom = JSON.parse(localStorage.getItem(STORAGE_KEYS.CUSTOM_ASSETS) || '[]');
      extraInspections = JSON.parse(localStorage.getItem(STORAGE_KEYS.EXTRA_INSPECTIONS) || '{}');
    } catch (_) {
      custom = [];
      extraInspections = {};
    }

    return [...custom, ...base].map((asset) => {
      const added = extraInspections[asset.id] || [];
      if (!added.length) return asset;
      return {
        ...asset,
        health: added[0].score,
        lastInspection: added[0].date,
        inspections: [...added, ...(asset.inspections || [])]
      };
    });
  }

  function getAlerts() {
    return (window.INFRAWATCH_DATA && window.INFRAWATCH_DATA.alerts) || [];
  }

  function statusBadgeHTML(status) {
    const meta = STATUS_META[status] || STATUS_META.operational;
    return `<span class="iw-badge ${meta.badgeClass}"><span class="iw-badge-dot"></span>${meta.label}</span>`;
  }

  function healthBarColor(score) {
    if (score >= 85) return 'bg-success';
    if (score >= 65) return 'bg-warning';
    return 'bg-danger';
  }

  function escapeHTML(str) {
    return String(str)
      .replace(/&/g, '&amp;')
      .replace(/</g, '&lt;')
      .replace(/>/g, '&gt;')
      .replace(/"/g, '&quot;')
      .replace(/'/g, '&#39;');
  }

  /* --------------------------------------------------------------------------
     Shell, Navigation & Auth State
     -------------------------------------------------------------------------- */

  function initShell() {
    const sidebar = document.getElementById('iwSidebar');
    const backdrop = document.getElementById('iwSidebarBackdrop');
    const toggleBtn = document.getElementById('iwSidebarToggle');

    if (toggleBtn && sidebar && backdrop) {
      const closeSidebar = () => {
        sidebar.classList.remove('show');
        backdrop.classList.remove('show');
      };

      toggleBtn.addEventListener('click', () => {
        sidebar.classList.toggle('show');
        backdrop.classList.toggle('show');
      });

      backdrop.addEventListener('click', closeSidebar);
    }

    // Populate user badge from localStorage if signed in
    let user = { name: 'Elena Vance', role: 'Lead Infrastructure Engineer' };
    try {
      const saved = JSON.parse(localStorage.getItem(STORAGE_KEYS.USER) || 'null');
      if (saved && saved.name) user = saved;
    } catch (_) {}

    document.querySelectorAll('[data-user-name]').forEach((el) => {
      el.textContent = user.name;
    });
    document.querySelectorAll('[data-user-role]').forEach((el) => {
      el.textContent = user.role;
    });

    // Logout buttons
    document.querySelectorAll('[data-action="logout"]').forEach((btn) => {
      btn.addEventListener('click', (e) => {
        e.preventDefault();
        localStorage.removeItem(STORAGE_KEYS.USER);
        window.location.href = 'login.html';
      });
    });

    // Global topbar search redirect (when not on assets.html)
    const topSearch = document.getElementById('iwTopSearch');
    if (topSearch && document.body.dataset.page !== 'assets') {
      topSearch.addEventListener('keydown', (e) => {
        if (e.key === 'Enter' && topSearch.value.trim()) {
          window.location.href = `assets.html?q=${encodeURIComponent(topSearch.value.trim())}`;
        }
      });
    }
  }

  /* --------------------------------------------------------------------------
     Login Page
     -------------------------------------------------------------------------- */

  function initLoginPage() {
    const form = document.getElementById('iwLoginForm');
    const emailInput = document.getElementById('loginEmail');
    const passwordInput = document.getElementById('loginPassword');
    const roleSelect = document.getElementById('loginRole');
    const togglePwdBtn = document.getElementById('togglePasswordBtn');
    const demoFillBtn = document.getElementById('demoFillBtn');
    const errorAlert = document.getElementById('loginError');

    if (!form) return;

    if (togglePwdBtn && passwordInput) {
      togglePwdBtn.addEventListener('click', () => {
        const isPassword = passwordInput.type === 'password';
        passwordInput.type = isPassword ? 'text' : 'password';
        const icon = togglePwdBtn.querySelector('i');
        if (icon) {
          icon.className = isPassword ? 'bi bi-eye-slash' : 'bi bi-eye';
        }
      });
    }

    if (demoFillBtn) {
      demoFillBtn.addEventListener('click', () => {
        emailInput.value = 'e.vance@metro-infra.gov';
        passwordInput.value = 'InfraWatch#2026';
        if (roleSelect) roleSelect.value = 'Lead Infrastructure Engineer';
        form.classList.remove('was-validated');
        if (errorAlert) errorAlert.classList.add('d-none');
      });
    }

    form.addEventListener('submit', (e) => {
      e.preventDefault();
      form.classList.add('was-validated');

      if (!form.checkValidity()) {
        if (errorAlert) {
          errorAlert.textContent = 'Please enter a valid municipal email and password (min 6 characters).';
          errorAlert.classList.remove('d-none');
        }
        return;
      }

      const rawName = emailInput.value.split('@')[0].replace(/[._]/g, ' ');
      const formattedName = rawName
        .split(' ')
        .filter(Boolean)
        .map((w) => w.charAt(0).toUpperCase() + w.slice(1))
        .join(' ') || 'Municipal Operator';

      localStorage.setItem(
        STORAGE_KEYS.USER,
        JSON.stringify({
          email: emailInput.value.trim(),
          name: emailInput.value.includes('e.vance') ? 'Elena Vance' : formattedName,
          role: roleSelect ? roleSelect.value : 'Infrastructure Operator'
        })
      );

      window.location.href = 'index.html';
    });
  }

  /* --------------------------------------------------------------------------
     Dashboard Overview Page
     -------------------------------------------------------------------------- */

  function initDashboardPage() {
    const assets = getAssets();
    const alerts = getAlerts();

    const total = assets.length;
    const operationalCount = assets.filter((a) => a.status === 'operational').length;
    const criticalOrWarnCount = assets.filter((a) => a.status === 'critical' || a.status === 'warning').length;
    const maintenanceCount = assets.filter((a) => a.status === 'maintenance').length;
    const avgHealth = total ? Math.round(assets.reduce((sum, a) => sum + a.health, 0) / total) : 0;
    const operationalPct = total ? ((operationalCount / total) * 100).toFixed(1) : '0.0';

    setText('kpiTotalAssets', total);
    setText('kpiOperationalPct', `${operationalPct}%`);
    setText('kpiActiveAlerts', criticalOrWarnCount);
    setText('kpiMaintenanceCount', maintenanceCount);
    setText('kpiAvgHealth', `${avgHealth}/100`);

    // Category health breakdown
    const categoryHost = document.getElementById('categoryHealthList');
    if (categoryHost) {
      const byCategory = {};
      assets.forEach((a) => {
        if (!byCategory[a.category]) byCategory[a.category] = { sum: 0, count: 0 };
        byCategory[a.category].sum += a.health;
        byCategory[a.category].count += 1;
      });

      categoryHost.innerHTML = Object.entries(byCategory)
        .map(([cat, stats]) => {
          const avg = Math.round(stats.sum / stats.count);
          return `
            <div class="mb-3">
              <div class="d-flex justify-content-between align-items-center mb-1">
                <span class="fw-medium small text-dark">${escapeHTML(cat)} <span class="text-muted">(${stats.count})</span></span>
                <span class="fw-semibold small">${avg}%</span>
              </div>
              <div class="iw-progress">
                <div class="progress-bar ${healthBarColor(avg)}" style="width: ${avg}%"></div>
              </div>
            </div>
          `;
        })
        .join('');
    }

    // Zone summary
    const zoneHost = document.getElementById('zoneStatusList');
    if (zoneHost) {
      const zones = (window.INFRAWATCH_DATA && window.INFRAWATCH_DATA.zones) || [];
      zoneHost.innerHTML = zones
        .map((zone) => {
          const zAssets = assets.filter((a) => a.zone === zone);
          const issues = zAssets.filter((a) => a.status === 'critical' || a.status === 'warning').length;
          const badge = issues > 0
            ? `<span class="iw-badge iw-badge-warning">${issues} Attention</span>`
            : `<span class="iw-badge iw-badge-operational">All Clear</span>`;
          return `
            <div class="d-flex align-items-center justify-content-between py-2 border-bottom">
              <div>
                <div class="fw-medium small text-dark">${escapeHTML(zone)}</div>
                <div class="text-muted" style="font-size: 0.75rem;">${zAssets.length} monitored assets</div>
              </div>
              ${badge}
            </div>
          `;
        })
        .join('');
    }

    // Recent alerts feed
    const alertsHost = document.getElementById('recentAlertsList');
    if (alertsHost) {
      alertsHost.innerHTML = alerts
        .map((al) => `
          <a href="asset-detail.html?id=${encodeURIComponent(al.assetId)}" class="list-group-item list-group-item-action px-3 py-3">
            <div class="d-flex justify-content-between align-items-start gap-2 mb-1">
              <span class="fw-semibold small text-dark">${escapeHTML(al.assetName)}</span>
              ${statusBadgeHTML(al.severity)}
            </div>
            <p class="mb-1 text-secondary small">${escapeHTML(al.message)}</p>
            <div class="d-flex justify-content-between text-muted" style="font-size: 0.75rem;">
              <span class="iw-mono">${escapeHTML(al.assetId)}</span>
              <span>${escapeHTML(al.time)}</span>
            </div>
          </a>
        `)
        .join('');
    }

    // Priority assets table (sorted lowest health first)
    const priorityTableBody = document.getElementById('priorityAssetsTable');
    if (priorityTableBody) {
      const sorted = [...assets].sort((a, b) => a.health - b.health).slice(0, 5);
      priorityTableBody.innerHTML = sorted.map(renderAssetTableRow).join('');
    }
  }

  /* --------------------------------------------------------------------------
     Asset Directory Page
     -------------------------------------------------------------------------- */

  function renderAssetTableRow(asset) {
    const barClass = healthBarColor(asset.health);
    return `
      <tr>
        <td><a href="asset-detail.html?id=${encodeURIComponent(asset.id)}" class="iw-mono fw-semibold text-decoration-none">${escapeHTML(asset.id)}</a></td>
        <td>
          <a href="asset-detail.html?id=${encodeURIComponent(asset.id)}" class="fw-semibold text-dark text-decoration-none d-block">${escapeHTML(asset.name)}</a>
          <span class="text-muted small">${escapeHTML(asset.location)}</span>
        </td>
        <td><span class="text-secondary small">${escapeHTML(asset.category)}</span></td>
        <td><span class="text-secondary small">${escapeHTML(asset.zone)}</span></td>
        <td>${statusBadgeHTML(asset.status)}</td>
        <td style="min-width: 140px;">
          <div class="d-flex align-items-center gap-2">
            <div class="iw-progress flex-grow-1">
              <div class="progress-bar ${barClass}" style="width: ${asset.health}%"></div>
            </div>
            <span class="fw-semibold small" style="width: 34px;">${asset.health}%</span>
          </div>
        </td>
        <td class="text-secondary small">${escapeHTML(asset.lastInspection)}</td>
        <td class="text-end">
          <a href="asset-detail.html?id=${encodeURIComponent(asset.id)}" class="btn btn-sm btn-outline-primary">
            Inspect <i class="bi bi-arrow-right-short"></i>
          </a>
        </td>
      </tr>
    `;
  }

  function initAssetsPage() {
    const tableBody = document.getElementById('assetsTableBody');
    const searchInput = document.getElementById('assetSearchInput');
    const categoryFilter = document.getElementById('filterCategory');
    const zoneFilter = document.getElementById('filterZone');
    const statusFilter = document.getElementById('filterStatus');
    const sortSelect = document.getElementById('sortAssets');
    const countLabel = document.getElementById('assetsCountLabel');
    const resetBtn = document.getElementById('resetFiltersBtn');
    const addAssetForm = document.getElementById('addAssetForm');

    if (!tableBody) return;

    // Populate filter dropdowns
    const categories = (window.INFRAWATCH_DATA && window.INFRAWATCH_DATA.categories) || [];
    const zones = (window.INFRAWATCH_DATA && window.INFRAWATCH_DATA.zones) || [];

    if (categoryFilter) {
      categories.forEach((c) => categoryFilter.insertAdjacentHTML('beforeend', `<option value="${escapeHTML(c)}">${escapeHTML(c)}</option>`));
    }
    if (zoneFilter) {
      zones.forEach((z) => zoneFilter.insertAdjacentHTML('beforeend', `<option value="${escapeHTML(z)}">${escapeHTML(z)}</option>`));
    }

    // Populate modal selects too
    const modalCat = document.getElementById('newAssetCategory');
    const modalZone = document.getElementById('newAssetZone');
    if (modalCat) categories.forEach((c) => modalCat.insertAdjacentHTML('beforeend', `<option value="${escapeHTML(c)}">${escapeHTML(c)}</option>`));
    if (modalZone) zones.forEach((z) => modalZone.insertAdjacentHTML('beforeend', `<option value="${escapeHTML(z)}">${escapeHTML(z)}</option>`));

    // Read ?q= if redirected from dashboard search
    const params = new URLSearchParams(window.location.search);
    if (params.get('q') && searchInput) {
      searchInput.value = params.get('q');
    }

    function applyFilters() {
      const q = (searchInput ? searchInput.value : '').trim().toLowerCase();
      const cat = categoryFilter ? categoryFilter.value : '';
      const zone = zoneFilter ? zoneFilter.value : '';
      const status = statusFilter ? statusFilter.value : '';
      const sort = sortSelect ? sortSelect.value : 'health-asc';

      let list = getAssets().filter((a) => {
        const matchesQuery = !q ||
          a.id.toLowerCase().includes(q) ||
          a.name.toLowerCase().includes(q) ||
          a.location.toLowerCase().includes(q) ||
          a.zone.toLowerCase().includes(q);
        const matchesCat = !cat || a.category === cat;
        const matchesZone = !zone || a.zone === zone;
        const matchesStatus = !status || a.status === status;
        return matchesQuery && matchesCat && matchesZone && matchesStatus;
      });

      if (sort === 'health-asc') list.sort((a, b) => a.health - b.health);
      else if (sort === 'health-desc') list.sort((a, b) => b.health - a.health);
      else if (sort === 'name-asc') list.sort((a, b) => a.name.localeCompare(b.name));

      if (countLabel) {
        countLabel.textContent = `Showing ${list.length} asset${list.length === 1 ? '' : 's'}`;
      }

      if (!list.length) {
        tableBody.innerHTML = `
          <tr>
            <td colspan="8" class="text-center py-5 text-muted">
              <i class="bi bi-search fs-3 d-block mb-2"></i>
              No infrastructure assets match the current filters.
            </td>
          </tr>
        `;
        return;
      }

      tableBody.innerHTML = list.map(renderAssetTableRow).join('');
    }

    [searchInput, categoryFilter, zoneFilter, statusFilter, sortSelect].forEach((el) => {
      if (el) el.addEventListener('input', applyFilters);
      if (el) el.addEventListener('change', applyFilters);
    });

    if (resetBtn) {
      resetBtn.addEventListener('click', () => {
        if (searchInput) searchInput.value = '';
        if (categoryFilter) categoryFilter.value = '';
        if (zoneFilter) zoneFilter.value = '';
        if (statusFilter) statusFilter.value = '';
        if (sortSelect) sortSelect.value = 'health-asc';
        applyFilters();
      });
    }

    // Handle Add Asset modal
    if (addAssetForm) {
      addAssetForm.addEventListener('submit', (e) => {
        e.preventDefault();
        if (!addAssetForm.checkValidity()) {
          addAssetForm.classList.add('was-validated');
          return;
        }

        const newId = `AST-${Math.floor(7000 + Math.random() * 2900)}`;
        const healthVal = Math.min(100, Math.max(0, Number(document.getElementById('newAssetHealth').value) || 90));
        const today = new Date().toISOString().slice(0, 10);

        const newAsset = {
          id: newId,
          name: document.getElementById('newAssetName').value.trim(),
          category: modalCat.value,
          zone: modalZone.value,
          location: document.getElementById('newAssetLocation').value.trim(),
          status: document.getElementById('newAssetStatus').value,
          health: healthVal,
          uptime: '99.9%',
          loadPct: 45,
          installedYear: new Date().getFullYear(),
          lastInspection: today,
          nextInspection: '2027-06-01',
          inspector: 'Elena Vance',
          sensors: {
            primaryLabel: 'Telemetry Signal',
            primaryValue: 'Online',
            secondaryLabel: 'Ambient Temp',
            secondaryValue: '21.0 °C',
            tertiaryLabel: 'Load Index',
            tertiaryValue: '45%'
          },
          telemetryTrend: [healthVal, healthVal, healthVal, healthVal, healthVal, healthVal, healthVal],
          inspections: [
            { date: today, inspector: 'Elena Vance', score: healthVal, outcome: 'Commissioned', notes: 'Initial asset onboarding record.' }
          ],
          maintenance: [
            { date: today, title: 'Asset Registered in InfraWatch', tech: 'System Onboarding', type: 'System' }
          ]
        };

        let existing = [];
        try {
          existing = JSON.parse(localStorage.getItem(STORAGE_KEYS.CUSTOM_ASSETS) || '[]');
        } catch (_) {}
        existing.unshift(newAsset);
        localStorage.setItem(STORAGE_KEYS.CUSTOM_ASSETS, JSON.stringify(existing));

        addAssetForm.reset();
        addAssetForm.classList.remove('was-validated');
        const modalEl = document.getElementById('addAssetModal');
        if (modalEl && window.bootstrap) {
          const modal = window.bootstrap.Modal.getInstance(modalEl);
          if (modal) modal.hide();
        }
        applyFilters();
      });
    }

    applyFilters();
  }

  /* --------------------------------------------------------------------------
     Asset Detail Page
     -------------------------------------------------------------------------- */

  function renderTelemetryChartSVG(values) {
    const pts = Array.isArray(values) && values.length ? values : [85, 86, 87, 87, 88, 88, 89];
    const width = 560;
    const height = 180;
    const padX = 28;
    const padY = 20;
    const innerW = width - padX * 2;
    const innerH = height - padY * 2;

    const coords = pts.map((v, idx) => {
      const x = padX + (idx / Math.max(1, pts.length - 1)) * innerW;
      const y = padY + ((100 - Math.min(100, Math.max(0, v))) / 100) * innerH;
      return { x: Number(x.toFixed(1)), y: Number(y.toFixed(1)), v };
    });

    const linePath = coords.map((c, i) => `${i === 0 ? 'M' : 'L'} ${c.x} ${c.y}`).join(' ');
    const areaPath = `${linePath} L ${coords[coords.length - 1].x} ${height - padY} L ${coords[0].x} ${height - padY} Z`;

    const gridLines = [100, 75, 50, 25].map((pct) => {
      const y = padY + ((100 - pct) / 100) * innerH;
      return `
        <line x1="${padX}" y1="${y}" x2="${width - padX}" y2="${y}" stroke="#e2e8f0" stroke-dasharray="4 4" />
        <text x="4" y="${y + 4}" font-size="10" fill="#64748b">${pct}</text>
      `;
    }).join('');

    const dots = coords.map((c, idx) => `
      <circle cx="${c.x}" cy="${c.y}" r="4.5" fill="#1d4ed8" stroke="#ffffff" stroke-width="2">
        <title>Week ${idx + 1}: ${c.v}% Health</title>
      </circle>
    `).join('');

    const labels = ['W-6', 'W-5', 'W-4', 'W-3', 'W-2', 'W-1', 'Now'].map((lbl, idx) => {
      const c = coords[idx] || coords[coords.length - 1];
      return `<text x="${c.x}" y="${height - 3}" text-anchor="middle" font-size="10" fill="#64748b">${lbl}</text>`;
    }).join('');

    return `
      <svg viewBox="0 0 ${width} ${height}" class="w-100" style="max-height: 210px;" role="img" aria-label="7-week asset health trend">
        <defs>
          <linearGradient id="iwTrendGrad" x1="0" y1="0" x2="0" y2="1">
            <stop offset="0%" stop-color="#1d4ed8" stop-opacity="0.22" />
            <stop offset="100%" stop-color="#1d4ed8" stop-opacity="0.01" />
          </linearGradient>
        </defs>
        ${gridLines}
        <path d="${areaPath}" fill="url(#iwTrendGrad)" />
        <path d="${linePath}" fill="none" stroke="#1d4ed8" stroke-width="2.75" stroke-linecap="round" stroke-linejoin="round" />
        ${dots}
        ${labels}
      </svg>
    `;
  }

  function initAssetDetailPage() {
    const assets = getAssets();
    const params = new URLSearchParams(window.location.search);
    const id = params.get('id');
    const asset = assets.find((a) => a.id === id) || assets[0];
    if (!asset) return;

    function renderDetail(current) {
      setText('detailAssetId', current.id);
      setText('detailAssetName', current.name);
      setText('detailBreadcrumbName', current.name);
      setText('detailLocationLine', `${current.zone} • ${current.location}`);

      const badgeHost = document.getElementById('detailStatusBadge');
      if (badgeHost) badgeHost.innerHTML = statusBadgeHTML(current.status);

      setText('detailHealthScore', `${current.health}/100`);
      setText('detailUptime', current.uptime);
      setText('detailLoadPct', `${current.loadPct}%`);
      setText('detailNextInspection', current.nextInspection);

      // Specs
      setText('specCategory', current.category);
      setText('specZone', current.zone);
      setText('specInstalled', current.installedYear);
      setText('specInspector', current.inspector);
      setText('specLastInspection', current.lastInspection);

      // Sensors
      const s = current.sensors || {};
      setText('sensor1Label', s.primaryLabel || 'Primary Sensor');
      setText('sensor1Value', s.primaryValue || 'N/A');
      setText('sensor2Label', s.secondaryLabel || 'Secondary Sensor');
      setText('sensor2Value', s.secondaryValue || 'N/A');
      setText('sensor3Label', s.tertiaryLabel || 'Tertiary Sensor');
      setText('sensor3Value', s.tertiaryValue || 'N/A');

      // Chart
      const chartHost = document.getElementById('detailTrendChart');
      if (chartHost) chartHost.innerHTML = renderTelemetryChartSVG(current.telemetryTrend);

      // Inspection log table
      const inspBody = document.getElementById('detailInspectionsBody');
      if (inspBody) {
        const list = current.inspections || [];
        inspBody.innerHTML = list.length
          ? list.map((item) => `
              <tr>
                <td class="iw-mono">${escapeHTML(item.date)}</td>
                <td>${escapeHTML(item.inspector)}</td>
                <td><span class="fw-semibold">${escapeHTML(item.score)}/100</span></td>
                <td><span class="badge bg-light text-dark border">${escapeHTML(item.outcome)}</span></td>
                <td class="text-secondary small">${escapeHTML(item.notes)}</td>
              </tr>
            `).join('')
          : '<tr><td colspan="5" class="text-center text-muted py-4">No inspection records found.</td></tr>';
      }

      // Maintenance timeline
      const maintHost = document.getElementById('detailMaintenanceTimeline');
      if (maintHost) {
        const mList = current.maintenance || [];
        maintHost.innerHTML = mList.length
          ? mList.map((m) => `
              <div class="iw-timeline-item">
                <span class="iw-timeline-dot"></span>
                <div class="d-flex justify-content-between align-items-center mb-1">
                  <span class="fw-semibold small text-dark">${escapeHTML(m.title)}</span>
                  <span class="badge bg-light text-secondary border">${escapeHTML(m.type)}</span>
                </div>
                <div class="text-muted small">${escapeHTML(m.date)} • ${escapeHTML(m.tech)}</div>
              </div>
            `).join('')
          : '<p class="text-muted small mb-0">No maintenance history logged.</p>';
      }
    }

    // Handle Log Inspection Modal
    const inspForm = document.getElementById('logInspectionForm');
    if (inspForm) {
      inspForm.addEventListener('submit', (e) => {
        e.preventDefault();
        if (!inspForm.checkValidity()) {
          inspForm.classList.add('was-validated');
          return;
        }

        const score = Math.min(100, Math.max(0, Number(document.getElementById('inspScore').value) || 85));
        const outcome = document.getElementById('inspOutcome').value;
        const notes = document.getElementById('inspNotes').value.trim();
        const inspector = document.getElementById('inspInspector').value.trim() || 'Elena Vance';
        const today = new Date().toISOString().slice(0, 10);

        let extra = {};
        try {
          extra = JSON.parse(localStorage.getItem(STORAGE_KEYS.EXTRA_INSPECTIONS) || '{}');
        } catch (_) {}
        if (!extra[asset.id]) extra[asset.id] = [];
        extra[asset.id].unshift({ date: today, inspector, score, outcome, notes });
        localStorage.setItem(STORAGE_KEYS.EXTRA_INSPECTIONS, JSON.stringify(extra));

        const updated = getAssets().find((a) => a.id === asset.id) || asset;
        renderDetail(updated);

        inspForm.reset();
        inspForm.classList.remove('was-validated');
        const modalEl = document.getElementById('logInspectionModal');
        if (modalEl && window.bootstrap) {
          const modal = window.bootstrap.Modal.getInstance(modalEl);
          if (modal) modal.hide();
        }
      });
    }

    renderDetail(asset);
  }

  function setText(id, value) {
    const el = document.getElementById(id);
    if (el) el.textContent = value;
  }

  /* --------------------------------------------------------------------------
     Bootstrap Entrypoint
     -------------------------------------------------------------------------- */

  document.addEventListener('DOMContentLoaded', () => {
    const page = document.body.dataset.page;
    if (page === 'login') {
      initLoginPage();
      return;
    }

    initShell();
    if (page === 'dashboard') initDashboardPage();
    if (page === 'assets') initAssetsPage();
    if (page === 'asset-detail') initAssetDetailPage();
  });
})();
