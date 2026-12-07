const u = 'https://www.tvwest.co.ug/';
const r = await fetch(u, { headers: { 'user-agent': 'Mozilla/5.0' } });
const h = await r.text();
const imgs = [...h.matchAll(/<img[^>]+src=["']([^"']+)["']/gi)].map(m => m[1]);
console.log(imgs.slice(0, 30).join('\n'));
console.log('---css bg---');
const bgs = [...h.matchAll(/url\(([^)]+)\)/gi)].map(m => m[1]);
console.log(bgs.slice(0, 30).join('\n'));
