import fs from 'node:fs';

const cats = ['movies','documentary','kids','entertainment','science','travel','food','news'];
const all = [];
for (const c of cats) {
  const txt = await (await fetch(`https://iptv-org.github.io/iptv/categories/${c}.m3u`)).text();
  const lines = txt.split(/\r?\n/);
  for (let i = 0; i < lines.length; i++) {
    const l = lines[i];
    if (!l.startsWith('#EXTINF')) continue;
    const url = (lines[i + 1] || '').trim();
    if (!/^https:\/\//.test(url) || !url.includes('.m3u8')) continue;
    const name = l.slice(l.lastIndexOf(',') + 1).trim();
    if (/Geo-blocked|Not 24\/7|DRM|\[Not/i.test(name)) continue;
    all.push({
      cat: c,
      name: name.replace(/\s*\(\d+p\)\s*$/, '').trim(),
      quality: (name.match(/\((\d+p)\)/) || [])[1] || '',
      logo: (l.match(/tvg-logo="([^"]*)"/) || [])[1] || '',
      id: (l.match(/tvg-id="([^"]*)"/) || [])[1] || '',
      url,
    });
  }
}
const seen = new Set(); const uniq = [];
for (const c of all) { const k = c.cat + '|' + c.name; if (seen.has(k)) continue; seen.add(k); uniq.push(c); }

const brand = /Pluto|Samsung|Plex|Rakuten|BBC|Bloomberg|Al Jazeera|DW |France 24|Euronews|ABC|CBS|NBC|Fox|NASA|Red Bull|Tastemade|Insight TV|Fashion TV|Vevo|MTV|Stingray|Trace|Now 80s|Now 90s|Smithsonian|PBS|CNBC|NHK|CNA|Africanews|Arirang|TV5|Deutsche Welle|CGTN|Tubi|PGA|FIFA|UFC|NBA|NFL|FilmRise|Gusto|Bon Appetit|Tastemade|Vice|VICE|Real Wild|Love Nature|Nature|History|Crime|Comedy|Dust|Shout|Cine|Movie|Cinema|Documentary|Docu|Kids|Toons|Cartoon|Teen|Travel|Wonder|Science|Explore|Food|Home|House|Garden|Auto|Motor|Music|Dance|Country|Rock|Pop|Jazz|Classic/i;
const scored = uniq.map(c => {
  let s = 0;
  if (brand.test(c.name)) s += 10;
  if (/pluto|jmp2|samsung|plex|rakuten|amagi|akamaized|cloudfront|wurl|fastly|stingray|tubi|amazonaws/i.test(c.url)) s += 5;
  if (c.quality === '1080p') s += 3; else if (c.quality === '720p') s += 2;
  if (c.logo) s += 2;
  if (/\.(us|uk|gb|ca|au)\./.test(c.id)) s += 2;
  if (/[^\x00-\x7F]/.test(c.name)) s -= 8;
  if (/Pluto TV (History|Science|Animals|Food|Explore|Documentari|Dokumentar)/i.test(c.name)) s -= 4;
  return { ...c, score: s };
}).sort((a, b) => b.score - a.score);

const perCat = {}; const cand = [];
for (const c of scored) {
  if ((perCat[c.cat] || 0) >= 70) continue;
  perCat[c.cat] = (perCat[c.cat] || 0) + 1;
  cand.push(c);
}

async function probe(c) {
  const ac = new AbortController();
  const t = setTimeout(() => ac.abort(), 9000);
  try {
    const r = await fetch(c.url, {
      signal: ac.signal,
      headers: { 'User-Agent': 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 Chrome/131 Safari/537.36', 'Accept': '*/*', 'Origin': 'http://localhost:4173' },
    });
    const acao = r.headers.get('access-control-allow-origin');
    let head = '';
    if (r.ok && r.body) {
      const rd = r.body.getReader();
      const { value } = await rd.read();
      head = value ? new TextDecoder().decode(value.slice(0, 500)) : '';
      rd.cancel().catch(() => {});
    }
    return { ...c, status: r.status, acao, hls: head.includes('#EXTM3U') };
  } catch (e) {
    return { ...c, status: 0 };
  } finally { clearTimeout(t); }
}

const results = [];
for (let i = 0; i < cand.length; i += 16) {
  const rs = await Promise.all(cand.slice(i, i + 16).map(probe));
  results.push(...rs);
  console.log('probed', results.length, 'ok', results.filter(r => r.status === 200 && r.hls).length);
}
const good = results.filter(r => r.status === 200 && r.hls && (r.acao === '*' || r.acao === null));
fs.writeFileSync('C:/Users/Jesse Srek/AppData/Local/Temp/opencode/iptv/good2.json', JSON.stringify(results, null, 1));
console.log('GOOD', good.length);
const gcats = {};
for (const g of good) (gcats[g.cat] ||= []).push(g);
for (const [k, v] of Object.entries(gcats)) {
  console.log('\n##', k, v.length);
  for (const c of v) console.log(JSON.stringify([c.name, c.quality, c.logo ? 1 : 0, c.url]));
}
