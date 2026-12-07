import fs from 'node:fs';
const root = 'C:/Users/Jesse Srek/AppData/Local/Temp/opencode/iptv';
const streams = JSON.parse(fs.readFileSync(root + '/streams.json', 'utf8'));
const channels = JSON.parse(fs.readFileSync(root + '/channels.json', 'utf8'));
const byId = Object.fromEntries(channels.map(c => [c.id, c]));
const english = new Set(['US','GB','CA','AU','IE','NZ','ZA','KE','NG','SG','IN','UG']);
const brand = /nick|disney|pbs|cartoon|boomerang|adult swim|m-?net|mnets|toon|kids|junior|jr\b/i;

const rows = [];
for (const s of streams) {
  const c = byId[s.channel];
  if (!c) continue;
  const isUg = c.country === 'UG';
  const isKidsBrand = brand.test(c.name) || (c.categories || []).includes('kids');
  const isEnglishKids = isKidsBrand && english.has(c.country);
  const isMnet = /m-?net/i.test(c.name);
  const isMovie = english.has(c.country) && (c.categories || []).includes('movies');
  if (!isUg && !isEnglishKids && !isMnet && !isMovie) continue;
  rows.push({ id: c.id, name: c.name, country: c.country, cats: (c.categories || []).join(','), url: s.url, quality: s.quality });
}
fs.writeFileSync(root + '/candidates-big.json', JSON.stringify(rows, null, 2));
console.log('total', rows.length);
const groups = {};
for (const r of rows) { const k = r.country + ' | ' + r.cats; groups[k] = (groups[k] || 0) + 1; }
console.log(groups);
const seen = new Set();
rows.forEach(r => { if (!seen.has(r.id)) { seen.add(r.id); console.log(r.country, '|', r.id, '|', r.name, '|', r.cats); } });
