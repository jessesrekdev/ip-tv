import fs from 'node:fs';
const root = 'C:/Users/Jesse Srek/AppData/Local/Temp/opencode/iptv';
const rows = JSON.parse(fs.readFileSync(root + '/candidates-big.json', 'utf8'));

const byId = new Map();
for (const r of rows) {
  const cur = byId.get(r.id) || [];
  cur.push(r);
  byId.set(r.id, cur);
}

const picks = [];
const add = (r, group) => picks.push({ ...r, group });

for (const [id, list] of byId) {
  const first = list[0];
  if (first.country === 'UG') {
    list.slice(0, 2).forEach(r => add(r, 'uganda'));
  }
}
for (const [id, list] of byId) {
  const first = list[0];
  const isKids = first.cats.split(',').includes('kids') || /nick|disney|pbs|cartoon|boomerang|toon|kids|junior/i.test(first.name);
  if (!isKids) continue;
  if (['US','GB','CA','AU','IE','KE','NG','SG','ZA'].includes(first.country)) add(list[0], 'kids');
}
for (const [id, list] of byId) {
  if (/m-?net/i.test(list[0].name)) add(list[0], 'mnet');
}
const movieBrand = /starz|hbo|cinemax|showtime|moviesphere|filmrise|hallmark|lifetime|paramount|sony|universal|warner|amc|ifc|syfy|tcm|dust|gravitas|runtime|pluto tv|movies!|retro|western|action|comedy|drama|crime|thriller|horror|romance|sci-fi|classic|movie/i;
for (const [id, list] of byId) {
  const first = list[0];
  if (!['US','GB','CA','AU','IE','ZA'].includes(first.country)) continue;
  if (!first.cats.split(',').includes('movies')) continue;
  if (!movieBrand.test(first.name)) continue;
  add(list[0], 'movies');
}

fs.writeFileSync(root + '/candidates-priority.json', JSON.stringify(picks, null, 2));
const counts = {};
picks.forEach(p => counts[p.group] = (counts[p.group] || 0) + 1);
console.log(picks.length, counts);
picks.forEach(p => console.log(p.group.padEnd(8), p.country, '|', p.name, '|', p.url.slice(0, 100)));
