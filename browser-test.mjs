import http from 'node:http';
import fs from 'node:fs';
import path from 'node:path';
import { chromium } from 'playwright';

const root = 'C:/Users/Jesse Srek/AppData/Local/Temp/opencode/iptv';
const channels = JSON.parse(fs.readFileSync(path.join(root, 'selected.json'), 'utf8'));
const types = { '.html': 'text/html', '.js': 'application/javascript', '.json': 'application/json' };
const server = http.createServer((req, res) => {
  const p = path.join(root, decodeURIComponent(req.url.split('?')[0]));
  fs.readFile(p, (err, data) => {
    if (err) { res.writeHead(404); res.end('nope'); return; }
    res.writeHead(200, { 'content-type': types[path.extname(p)] || 'application/octet-stream' });
    res.end(data);
  });
});
await new Promise(r => server.listen(4173, r));

const browser = await chromium.launch({ headless: true });
const results = [];

async function worker(list, id) {
  const page = await browser.newPage();
  page.on('console', m => { if (m.type() === 'error') console.log(`[w${id} console]`, m.text().slice(0, 160)); });
  await page.goto('http://localhost:4173/test.html');
  for (const c of list) {
    let r;
    try { r = await page.evaluate(url => window.runTest(url), c.url); }
    catch (e) { r = { status: 'eval-error', lastErr: String(e).slice(0, 200) }; }
    results.push({ ...c, ...r });
    console.log(`[w${id}] ${r.status.padEnd(9)} ${c.name} ${r.level ? r.level.w + 'x' + r.level.h : ''} ${r.lastErr ? ':: ' + r.lastErr.slice(0, 120) : ''}`);
  }
  await page.close();
}

const half = Math.ceil(channels.length / 3);
await Promise.all([
  worker(channels.slice(0, half), 0),
  worker(channels.slice(half, half * 2), 1),
  worker(channels.slice(half * 2), 2),
]);
fs.writeFileSync(path.join(root, 'stream-test.json'), JSON.stringify(results, null, 1));
console.log('\nSUMMARY', JSON.stringify(results.reduce((a, r) => { a[r.status] = (a[r.status] || 0) + 1; return a; }, {})));
console.log('FAILURES');
for (const r of results.filter(r => r.status !== 'ok')) console.log(r.status.padEnd(10), r.cat.padEnd(14), r.name, '::', r.lastErr);
await browser.close();
server.close();
