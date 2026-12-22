const http = require('http');
const fs = require('fs');
const path = require('path');

const PORT = process.env.PORT || 3000;
const PUBLIC_DIR = path.join(__dirname, 'public');
const DB_PATH = path.join(__dirname, 'data', 'db.json');

const MIME_TYPES = {
  '.html': 'text/html; charset=utf-8',
  '.css': 'text/css; charset=utf-8',
  '.js': 'application/javascript; charset=utf-8',
  '.json': 'application/json; charset=utf-8',
  '.png': 'image/png',
  '.jpg': 'image/jpeg',
  '.svg': 'image/svg+xml',
  '.apk': 'application/vnd.android.package-archive'
};

function readDb() {
  return JSON.parse(fs.readFileSync(DB_PATH, 'utf8'));
}

function writeDb(data) {
  fs.writeFileSync(DB_PATH, JSON.stringify(data, null, 2), 'utf8');
}

function sendJson(res, status, payload) {
  res.writeHead(status, {
    'Content-Type': 'application/json; charset=utf-8',
    'Access-Control-Allow-Origin': '*'
  });
  res.end(JSON.stringify(payload));
}

function parseBody(req) {
  return new Promise((resolve, reject) => {
    let body = '';
    req.on('data', chunk => {
      body += chunk;
      if (body.length > 1e6) reject(new Error('Payload too large'));
    });
    req.on('end', () => {
      try {
        resolve(body ? JSON.parse(body) : {});
      } catch (e) {
        reject(e);
      }
    });
  });
}

const server = http.createServer(async (req, res) => {
  const urlObj = new URL(req.url, `http://${req.headers.host}`);
  const pathname = urlObj.pathname;

  if (req.method === 'OPTIONS') {
    res.writeHead(204, {
      'Access-Control-Allow-Origin': '*',
      'Access-Control-Allow-Methods': 'GET,POST,OPTIONS',
      'Access-Control-Allow-Headers': 'Content-Type'
    });
    return res.end();
  }

  // API Routes
  if (pathname === '/api/health') {
    const db = readDb();
    return sendJson(res, 200, {
      status: 'ok',
      version: '2.0.0',
      devicesCount: db.devices.length,
      firmwareCount: db.firmware.length,
      downloadsCount: db.downloadsCount
    });
  }

  if (pathname === '/api/catalog' && req.method === 'GET') {
    return sendJson(res, 200, readDb());
  }

  if (pathname === '/api/compatibility/check' && req.method === 'POST') {
    try {
      const { deviceId, firmwareId } = await parseBody(req);
      const db = readDb();
      const dev = db.devices.find(d => d.id === deviceId);
      const fw = db.firmware.find(f => f.id === firmwareId);
      if (!dev || !fw) {
        return sendJson(res, 404, { status: 'UNKNOWN', message: 'الجهاز أو الروم غير موجود' });
      }
      const modelOk = dev.model.toLowerCase() === fw.model.toLowerCase();
      const codenameOk = dev.codename.toLowerCase() === fw.codename.toLowerCase();
      const androidOk = dev.android.toLowerCase() === fw.android.toLowerCase();
      const compatible = modelOk && codenameOk;
      return sendJson(res, 200, {
        status: compatible ? (androidOk ? 'COMPATIBLE' : 'PARTIAL') : 'INCOMPATIBLE',
        allowFlash: compatible,
        checks: { modelOk, codenameOk, androidOk, officialSource: fw.official },
        message: compatible
          ? 'متوافق: رقم الموديل والاسم الرمزي متطابقان ويمكن المتابعة بأمان.'
          : 'غير متوافق: تعارض في رقم الموديل أو الاسم الرمزي — يُمنع التفليش.'
      });
    } catch {
      return sendJson(res, 400, { error: 'Invalid JSON' });
    }
  }

  if (pathname === '/api/admin/devices' && req.method === 'POST') {
    try {
      const item = await parseBody(req);
      if (!item.brand || !item.name || !item.model) {
        return sendJson(res, 400, { error: 'Missing required fields' });
      }
      const db = readDb();
      const newDev = {
        id: `dev_${Date.now()}`,
        brand: item.brand,
        name: item.name,
        model: item.model,
        codename: item.codename || item.model.toLowerCase(),
        chipset: item.chipset || 'Android SoC',
        android: item.android || 'Android 14',
        abSlots: Boolean(item.abSlots),
        formats: ['ZIP', 'IMG']
      };
      db.devices.unshift(newDev);
      writeDb(db);
      return sendJson(res, 201, newDev);
    } catch {
      return sendJson(res, 400, { error: 'Invalid JSON' });
    }
  }

  if (pathname === '/api/tickets' && req.method === 'POST') {
    try {
      const { device, issue } = await parseBody(req);
      if (!device || !issue) return sendJson(res, 400, { error: 'Missing fields' });
      const db = readDb();
      const ticket = {
        id: `TKT-${101 + db.tickets.length}`,
        device,
        issue,
        status: 'قيد المراجعة',
        createdAt: new Date().toISOString().slice(0, 10)
      };
      db.tickets.unshift(ticket);
      writeDb(db);
      return sendJson(res, 201, ticket);
    } catch {
      return sendJson(res, 400, { error: 'Invalid JSON' });
    }
  }

  if (pathname === '/download/rmo-flash-tool.apk') {
    const apkPath = path.join(PUBLIC_DIR, 'downloads', 'RMO-FLASH-TOOL-v2.0.0.apk');
    if (!fs.existsSync(apkPath)) {
      res.writeHead(404);
      return res.end('APK not found');
    }
    const db = readDb();
    db.downloadsCount = (db.downloadsCount || 0) + 1;
    writeDb(db);
    const stat = fs.statSync(apkPath);
    res.writeHead(200, {
      'Content-Type': MIME_TYPES['.apk'],
      'Content-Length': stat.size,
      'Content-Disposition': 'attachment; filename="RMO-FLASH-TOOL-v2.0.0.apk"'
    });
    return fs.createReadStream(apkPath).pipe(res);
  }

  // Static files
  let safePath = pathname === '/' ? '/index.html' : pathname;
  const fullPath = path.join(PUBLIC_DIR, path.normalize(safePath));
  if (!fullPath.startsWith(PUBLIC_DIR) || !fs.existsSync(fullPath) || fs.statSync(fullPath).isDirectory()) {
    const fallback = path.join(PUBLIC_DIR, 'index.html');
    res.writeHead(200, { 'Content-Type': MIME_TYPES['.html'] });
    return fs.createReadStream(fallback).pipe(res);
  }
  const ext = path.extname(fullPath).toLowerCase();
  res.writeHead(200, { 'Content-Type': MIME_TYPES[ext] || 'application/octet-stream' });
  fs.createReadStream(fullPath).pipe(res);
});

server.listen(PORT, '0.0.0.0', () => {
  console.log(`RMO FLASH TOOL Web Platform running at http://0.0.0.0:${PORT}`);
});
