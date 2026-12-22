const state = {
  devices: [],
  firmware: [],
  tickets: [],
  downloadsCount: 0
};

async function loadCatalog() {
  try {
    const [healthRes, catRes] = await Promise.all([
      fetch('/api/health'),
      fetch('/api/catalog')
    ]);
    if (healthRes.ok && catRes.ok) {
      const health = await healthRes.json();
      const cat = await catRes.json();
      state.devices = cat.devices || [];
      state.firmware = cat.firmware || [];
      state.tickets = cat.tickets || [];
      state.downloadsCount = health.downloadsCount ?? cat.downloadsCount ?? 0;
      renderAll();
    }
  } catch {
    document.getElementById('compat-result').innerHTML =
      '<p class="muted">تعذر الاتصال بالخادم المحلي.</p>';
  }
}

function renderAll() {
  document.getElementById('metric-devices').textContent = state.devices.length;
  document.getElementById('metric-firmware').textContent = state.firmware.length;
  document.getElementById('metric-downloads').textContent = state.downloadsCount;

  const devSelect = document.getElementById('compat-device');
  const fwSelect = document.getElementById('compat-firmware');

  devSelect.innerHTML = state.devices
    .map(d => `<option value="${d.id}">${d.brand} ${d.name} (${d.model})</option>`)
    .join('');

  fwSelect.innerHTML = state.firmware
    .map(f => `<option value="${f.id}">${f.deviceName} — ${f.build} (${f.format})</option>`)
    .join('');

  renderFirmwareTable('');
  renderTickets();
}

function renderFirmwareTable(query) {
  const q = query.trim().toLowerCase();
  const tbody = document.getElementById('firmware-tbody');
  const rows = state.firmware.filter(f =>
    !q ||
    f.deviceName.toLowerCase().includes(q) ||
    f.model.toLowerCase().includes(q) ||
    f.build.toLowerCase().includes(q) ||
    f.region.toLowerCase().includes(q)
  );
  tbody.innerHTML = rows.map(f => `
    <tr>
      <td>${f.deviceName}</td>
      <td class="mono">${f.model}</td>
      <td>${f.region}</td>
      <td>${f.android}</td>
      <td class="mono">${f.build}</td>
      <td>${f.format}</td>
      <td class="mono">${f.sha256.slice(0, 14)}...</td>
    </tr>
  `).join('');
}

function renderTickets() {
  const list = document.getElementById('tickets-list');
  list.innerHTML = state.tickets.slice(0, 5).map(t => `
    <li>
      <strong>${t.id} • ${t.device}</strong><br />
      <span class="muted">${t.issue} — (${t.status})</span>
    </li>
  `).join('');
}

document.getElementById('run-compat-btn').addEventListener('click', async () => {
  const deviceId = document.getElementById('compat-device').value;
  const firmwareId = document.getElementById('compat-firmware').value;
  const box = document.getElementById('compat-result');

  const res = await fetch('/api/compatibility/check', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ deviceId, firmwareId })
  });
  const data = await res.json();
  const badgeClass = data.status === 'COMPATIBLE'
    ? 'badge-ok'
    : data.status === 'PARTIAL' ? 'badge-warn' : 'badge-err';

  box.innerHTML = `
    <span class="badge ${badgeClass}">${data.status}</span>
    <p>${data.message}</p>
    <p class="mono" style="font-size:12px;color:var(--text-secondary)">
      Model: ${data.checks?.modelOk ? 'OK' : 'FAIL'} | Codename: ${data.checks?.codenameOk ? 'OK' : 'FAIL'} | Android: ${data.checks?.androidOk ? 'OK' : 'DIFF'}
    </p>
  `;
});

document.getElementById('firmware-search').addEventListener('input', e => {
  renderFirmwareTable(e.target.value);
});

document.getElementById('admin-device-form').addEventListener('submit', async e => {
  e.preventDefault();
  const payload = {
    brand: document.getElementById('dev-brand').value,
    name: document.getElementById('dev-name').value,
    model: document.getElementById('dev-model').value,
    codename: document.getElementById('dev-codename').value,
    chipset: document.getElementById('dev-chipset').value
  };
  const res = await fetch('/api/admin/devices', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(payload)
  });
  if (res.ok) {
    document.getElementById('admin-feedback').textContent = '✓ تمت إضافة الجهاز وحفظه في قاعدة البيانات السحابية.';
    e.target.reset();
    loadCatalog();
  }
});

document.getElementById('ticket-form').addEventListener('submit', async e => {
  e.preventDefault();
  const payload = {
    device: document.getElementById('ticket-device').value,
    issue: document.getElementById('ticket-issue').value
  };
  const res = await fetch('/api/tickets', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(payload)
  });
  if (res.ok) {
    e.target.reset();
    loadCatalog();
  }
});

loadCatalog();
