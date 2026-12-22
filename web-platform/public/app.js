const DEFAULT_DATA = {
  devices: [
    { id: 'rmx3630', brand: 'Realme', name: 'Realme 10', model: 'RMX3630', codename: 'RE54E4L1', chipset: 'MediaTek Helio G99 (MT6789)', android: 'Android 14' },
    { id: 's928b', brand: 'Samsung', name: 'Galaxy S24 Ultra', model: 'SM-S928B', codename: 'e3qxxx', chipset: 'Snapdragon 8 Gen 3 (SM8650)', android: 'Android 15' },
    { id: 'xiaomi14', brand: 'Xiaomi', name: 'Xiaomi 14', model: '23127PN0CG', codename: 'houji_global', chipset: 'Snapdragon 8 Gen 3 (SM8650)', android: 'Android 15' },
    { id: 'pixel8pro', brand: 'Google Pixel', name: 'Pixel 8 Pro', model: 'GC3VE', codename: 'husky', chipset: 'Google Tensor G3', android: 'Android 15' },
    { id: 'poco_x6_pro', brand: 'POCO', name: 'POCO X6 Pro 5G', model: '2311DRK48G', codename: 'duchamp_global', chipset: 'Dimensity 8300-Ultra (MT6897)', android: 'Android 14' },
    { id: 'a556e', brand: 'Samsung', name: 'Galaxy A55 5G', model: 'SM-A556E', codename: 'a55xnsxx', chipset: 'Exynos 1480 (S5E8845)', android: 'Android 14' }
  ],
  firmware: [
    { id: 'fw_rmx3630', deviceName: 'Realme 10', model: 'RMX3630', codename: 'RE54E4L1', region: 'EX / Global', android: 'Android 14', build: 'RMX3630_14.0.0.510(EX01)', format: 'OFP', official: true, sha256: 'e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855' },
    { id: 'fw_s928b', deviceName: 'Galaxy S24 Ultra', model: 'SM-S928B', codename: 'e3qxxx', region: 'EGY / OXM', android: 'Android 15', build: 'S928BXXU4AYB1', format: 'TAR.MD5', official: true, sha256: '8f434346648f6b96df89dda901c5176b10a6d83961dd3c1ac88b59b2dc327aa4' },
    { id: 'fw_pixel8pro', deviceName: 'Pixel 8 Pro', model: 'GC3VE', codename: 'husky', region: 'Global', android: 'Android 15', build: 'AP4A.250205.002', format: 'ZIP (Factory)', official: true, sha256: '4b227777d4dd1fc61c6f884f48641d02b4d121d3fd328cb08b5531fcacdabf8a' },
    { id: 'fw_xiaomi14', deviceName: 'Xiaomi 14', model: '23127PN0CG', codename: 'houji_global', region: 'MI Global', android: 'Android 15', build: 'OS2.0.4.0.VNCMIXM', format: 'TGZ', official: true, sha256: '9f86d081884c7d659a2feaa0c55ad015a3bf4f1b2b0b822cd15d6c15b0f00a08' }
  ],
  tickets: [
    { id: 'TKT-101', device: 'Realme RMX3630', issue: 'طلب ملف boot.img نظيف لإصدار 14.0.0.510', status: 'تمت المعالجة' }
  ],
  downloadsCount: 143
};

const state = {
  apiAvailable: false,
  devices: [],
  firmware: [],
  tickets: [],
  downloadsCount: 0
};

function loadLocalStore() {
  try {
    const saved = localStorage.getItem('rmo_cloud_store');
    if (saved) return JSON.parse(saved);
  } catch {}
  return structuredClone(DEFAULT_DATA);
}

function saveLocalStore() {
  try {
    localStorage.setItem('rmo_cloud_store', JSON.stringify({
      devices: state.devices,
      firmware: state.firmware,
      tickets: state.tickets,
      downloadsCount: state.downloadsCount
    }));
  } catch {}
}

async function loadCatalog() {
  try {
    const [healthRes, catRes] = await Promise.all([
      fetch('/api/health'),
      fetch('/api/catalog')
    ]);
    if (healthRes.ok && catRes.ok) {
      const health = await healthRes.json();
      const cat = await catRes.json();
      state.apiAvailable = true;
      state.devices = cat.devices || DEFAULT_DATA.devices;
      state.firmware = cat.firmware || DEFAULT_DATA.firmware;
      state.tickets = cat.tickets || DEFAULT_DATA.tickets;
      state.downloadsCount = health.downloadsCount ?? cat.downloadsCount ?? 143;
      renderAll();
      return;
    }
  } catch {}

  state.apiAvailable = false;
  const local = loadLocalStore();
  state.devices = local.devices;
  state.firmware = local.firmware;
  state.tickets = local.tickets;
  state.downloadsCount = local.downloadsCount;
  renderAll();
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

  let data;
  if (state.apiAvailable) {
    const res = await fetch('/api/compatibility/check', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ deviceId, firmwareId })
    });
    data = await res.json();
  } else {
    const dev = state.devices.find(d => d.id === deviceId);
    const fw = state.firmware.find(f => f.id === firmwareId);
    const modelOk = dev && fw && dev.model.toLowerCase() === fw.model.toLowerCase();
    const codenameOk = dev && fw && dev.codename.toLowerCase() === fw.codename.toLowerCase();
    const androidOk = dev && fw && dev.android.toLowerCase() === fw.android.toLowerCase();
    const compatible = Boolean(modelOk && codenameOk);
    data = {
      status: compatible ? (androidOk ? 'COMPATIBLE' : 'PARTIAL') : 'INCOMPATIBLE',
      checks: { modelOk, codenameOk, androidOk },
      message: compatible
        ? 'متوافق: رقم الموديل والاسم الرمزي متطابقان ويمكن المتابعة بأمان.'
        : 'غير متوافق: تعارض في رقم الموديل أو الاسم الرمزي — يُمنع التفليش.'
    };
  }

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
  if (state.apiAvailable) {
    const res = await fetch('/api/admin/devices', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(payload)
    });
    if (res.ok) {
      document.getElementById('admin-feedback').textContent = '✓ تمت إضافة الجهاز وحفظه في الخادم.';
      e.target.reset();
      loadCatalog();
    }
  } else {
    state.devices.unshift({
      id: `dev_${Date.now()}`,
      brand: payload.brand,
      name: payload.name,
      model: payload.model,
      codename: payload.codename || payload.model.toLowerCase(),
      chipset: payload.chipset || 'Android SoC',
      android: 'Android 14'
    });
    saveLocalStore();
    document.getElementById('admin-feedback').textContent = '✓ تمت إضافة الجهاز (حفظ محلي على المتصفح).';
    e.target.reset();
    renderAll();
  }
});

document.getElementById('ticket-form').addEventListener('submit', async e => {
  e.preventDefault();
  const payload = {
    device: document.getElementById('ticket-device').value,
    issue: document.getElementById('ticket-issue').value
  };
  if (state.apiAvailable) {
    const res = await fetch('/api/tickets', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(payload)
    });
    if (res.ok) {
      e.target.reset();
      loadCatalog();
    }
  } else {
    state.tickets.unshift({
      id: `TKT-${101 + state.tickets.length}`,
      device: payload.device,
      issue: payload.issue,
      status: 'قيد المراجعة'
    });
    saveLocalStore();
    e.target.reset();
    renderTickets();
  }
});

const PREVIEW_TABS = {
  flashing: [
    ['Auto Flasher (Any ROM 1 Click)', 'USB OTG'],
    ['Partition Image Flasher (boot / init_boot)', 'Both Slots ✓'],
    ['GSI Flasher (FastbootD / Super / VBMeta)', 'Safe Mode']
  ],
  partition: [
    ['Flash One Image (.img)', 'Direct Bulk'],
    ['Extract boot / init_boot / dtbo from .zip', 'RMO_Extracted'],
    ['Active Slot Switch (Slot A ↔ Slot B)', 'Fastboot']
  ],
  sideload: [
    ['ADB Sideload (OTA / GApps / Magisk ZIP)', 'Recovery'],
    ['Quick Action: Enter Sideload Mode', 'USB OTG'],
    ['Quick Action: Reboot System', 'ADB / FB']
  ],
  tools: [
    ['Command Runner (...fastboot command)', 'Live Output'],
    ['Root & Unroot Terminal (Magisk / KSU)', 'Boot Check'],
    ['Format Data & Live RMO Log Export', 'TXT / JSON']
  ]
};

function renderPreviewTab(key) {
  const container = document.getElementById('preview-tab-content');
  if (!container) return;
  const rows = PREVIEW_TABS[key] || PREVIEW_TABS.flashing;
  container.innerHTML = rows.map(([title, tag]) => `
    <div class="preview-item">
      <span>${title}</span>
      <span class="preview-tag">${tag}</span>
    </div>
  `).join('');
}

document.querySelectorAll('.ptab').forEach(btn => {
  btn.addEventListener('click', () => {
    document.querySelectorAll('.ptab').forEach(b => b.classList.remove('active'));
    btn.classList.add('active');
    renderPreviewTab(btn.dataset.ptab);
  });
});

renderPreviewTab('flashing');
loadCatalog();
