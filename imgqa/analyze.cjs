const fs = require('fs');
const path = require('path');
const sharp = require('./node_modules/sharp');
const channels = require('../final-channels.json');

const outDir = path.join(__dirname, 'logos');
fs.mkdirSync(outDir, { recursive: true });

(async () => {
  const rows = [];
  for (const [i, c] of channels.entries()) {
    if (!c.logo) { rows.push({ id: c.id, name: c.name, status: 'no-logo' }); continue; }
    let buf;
    try {
      const res = await fetch(c.logo, { redirect: 'follow', headers: { 'user-agent': 'Mozilla/5.0' }, signal: AbortSignal.timeout(20000) });
      if (!res.ok) { rows.push({ id: c.id, name: c.name, status: 'http-' + res.status }); continue; }
      buf = Buffer.from(await res.arrayBuffer());
    } catch (e) {
      rows.push({ id: c.id, name: c.name, status: 'fetch-fail' }); continue;
    }
    try {
      const meta = await sharp(buf).metadata();
      const { data, info } = await sharp(buf)
        .resize(96, 96, { fit: 'inside', withoutEnlargement: true })
        .ensureAlpha().raw().toBuffer({ resolveWithObject: true });
      let opaque = 0, light = 0, lumSum = 0, total = 0;
      let alphaSum = 0;
      for (let p = 0; p < data.length; p += 4) {
        const r = data[p], g = data[p+1], b = data[p+2], a = data[p+3];
        total++;
        alphaSum += a;
        if (a > 32) {
          opaque++;
          const lum = 0.2126*r + 0.7152*g + 0.0722*b;
          lumSum += lum;
          if (lum > 210) light++;
        }
      }
      const coverage = opaque / total;
      const avgLum = opaque ? lumSum / opaque : 0;
      const lightShare = opaque ? light / opaque : 0;
      const meanAlpha = alphaSum / total / 255;
      rows.push({
        id: c.id, name: c.name, status: 'ok', ext: (meta.format || ''), w: meta.width, h: meta.height,
        bytes: buf.length, coverage: +coverage.toFixed(2), avgLum: Math.round(avgLum),
        lightShare: +lightShare.toFixed(2), meanAlpha: +meanAlpha.toFixed(2)
      });
      fs.writeFileSync(path.join(outDir, c.id + '.' + (meta.format === 'svg' ? 'svg' : meta.format === 'jpeg' ? 'jpg' : meta.format)), buf);
    } catch (e) {
      rows.push({ id: c.id, name: c.name, status: 'decode-fail', err: String(e).slice(0, 120) });
    }
  }
  fs.writeFileSync(path.join(__dirname, 'logo-report.json'), JSON.stringify(rows, null, 2));
  for (const r of rows) {
    if (r.status !== 'ok') console.log(`FAIL ${r.id} ${r.status}`);
    else if (r.meanAlpha < 0.5 || r.lightShare > 0.6) console.log(`LIGHT ${r.id} | ${r.name} | cov ${r.coverage} avgLum ${r.avgLum} light ${r.lightShare} alpha ${r.meanAlpha} | ${r.w}x${r.h}`);
  }
  console.log('done', rows.length);
})();
