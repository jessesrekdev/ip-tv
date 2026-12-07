const sites = [
  ['NTV', 'https://www.ntv.co.ug/'],
  ['KBS', 'https://kbstv.co.ug/'],
  ['Bukedde', 'https://www.bukedde.co.ug/'],
  ['Spark', 'https://sparktv.co.ug/'],
  ['TVWest', 'https://tvwest.co.ug/'],
  ['WanLuo', 'https://wanluotv.com/'],
  ['Ark', 'https://arktv.co.ug/'],
  ['NHK', 'https://www3.nhk.or.jp/nhkworld/en/live/'],
  ['Arirang', 'https://www.arirang.com/'],
  ['K24', 'https://www.k24tv.co.ke/'],
];
for (const [name, url] of sites) {
  try {
    const r = await fetch(url, { redirect: 'follow', headers: { 'user-agent': 'Mozilla/5.0 (Windows NT 10.0; Win64; x64)' }, signal: AbortSignal.timeout(20000) });
    const t = await r.text();
    console.log('###', name, r.status, r.url, t.length);
    const og = t.match(/<meta[^>]+property=["']og:image["'][^>]*>/i);
    if (og) console.log('og:', og[0].replace(/\s+/g, ' ').slice(0, 300));
    const icons = [...t.matchAll(/<link[^>]+rel=["'][^"']*(?:apple-touch-icon|icon)[^"']*["'][^>]*>/gi)].slice(0, 4);
    icons.forEach(m => console.log('icon:', m[0].replace(/\s+/g, ' ').slice(0, 240)));
    const imgs = [...t.matchAll(/<img[^>]+>/gi)]
      .map(m => m[0])
      .filter(s => /logo|brand/i.test(s))
      .slice(0, 6);
    imgs.forEach(s => console.log('img:', s.replace(/\s+/g, ' ').slice(0, 260)));
  } catch (e) { console.log('###', name, 'ERR', String(e).slice(0, 160)); }
}
