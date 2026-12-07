import fs from 'node:fs';
import path from 'node:path';
import sharp from 'sharp';

const ids = ['abc-news-australia','moviesphere','gravitas-movies','24-hour-free-movies','artflix-movie-classics','grjngo-western-movies','mytime-movie-network-uk','moviesphere-uk','stingray-naturescape','stingray-karaoke','stingray-classica','qello-concerts','crime-360','pocono-television-network','nbclx','nbc-sports-now','nbc-lx-home','dronetv','intravel','science-and-vie-tv','cgtn-documentary','tvokids'];
const cellW = 210, cellH = 120, labelH = 18, cols = 3;
const rows = ids.length;
const W = cols * cellW, H = rows * (cellH + labelH);
const comps = [];
for (const [ri, id] of ids.entries()) {
  const file = fs.readdirSync('./logos').find(f => f.startsWith(id + '.'));
  if (!file) continue;
  const src = path.join('./logos', file);
  const variants = await Promise.all([
    sharp(src).resize(180, 96, { fit: 'inside', withoutEnlargement: false }).toBuffer(),
    sharp(src).resize(180, 96, { fit: 'inside', withoutEnlargement: false }).linear(0, 0).toBuffer(),
    sharp(src).resize(180, 96, { fit: 'inside', withoutEnlargement: false }).toBuffer()
  ]);
  for (let vi = 0; vi < 3; vi++) {
    const meta = await sharp(variants[vi]).metadata();
    const x = vi * cellW, y = ri * (cellH + labelH);
    comps.push({ input: Buffer.from(`<svg width="${cellW}" height="${cellH}" xmlns="http://www.w3.org/2000/svg"><rect width="100%" height="100%" fill="${vi === 2 ? '#1b1a17' : '#fff'}"/></svg>`), left: x, top: y });
    comps.push({ input: variants[vi], left: x + Math.round((cellW - meta.width) / 2), top: y + Math.round((cellH - meta.height) / 2) });
    comps.push({ input: Buffer.from(`<svg width="${cellW}" height="${labelH}"><text x="6" y="13" font-family="monospace" font-size="9" fill="#555">${id} ${['light','mono','dark'][vi]}</text></svg>`), left: x, top: y + cellH });
  }
}
await sharp({ create: { width: W, height: H, channels: 3, background: '#fff' } }).composite(comps).png().toFile('compare.png');
console.log('ok', W, H);
