import fs from 'node:fs';
import path from 'node:path';
import sharp from 'sharp';
import report from './logo-report.json' with { type: 'json' };

const ok = report.filter(r => r.status === 'ok');
const cols = 8, cellW = 150, cellH = 100, labelH = 20;
const rows = Math.ceil(ok.length / cols);
const W = cols * cellW, H = rows * (cellH + labelH);
const composites = [];
for (const [i, r] of ok.entries()) {
  const file = fs.readdirSync('./logos').find(f => f.startsWith(r.id + '.'));
  if (!file) continue;
  const x = (i % cols) * cellW, y = Math.floor(i / cols) * (cellH + labelH);
  const img = await sharp(path.join('./logos', file)).resize(cellW - 20, cellH - 16, { fit: 'inside', withoutEnlargement: false }).toBuffer();
  composites.push({ input: img, left: x + 10 + Math.round((cellW - 20 - (await sharp(img).metadata()).width) / 2), top: y + 8 });
  const label = Buffer.from(`<svg width="${cellW}" height="${labelH}"><text x="${cellW/2}" y="14" font-family="monospace" font-size="9" fill="#333" text-anchor="middle">${r.id.slice(0, 22)}</text></svg>`);
  composites.push({ input: label, left: x, top: y + cellH });
}
await sharp({ create: { width: W, height: H, channels: 3, background: '#ffffff' } })
  .composite(composites).png().toFile('sheet.png');
console.log('sheet', W, H);
