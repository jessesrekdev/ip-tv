const sites = {
  'Bukedde': ['https://www.bukedde.co.ug', 'https://bukedde.co.ug'],
  'Spark TV': ['https://www.sparktv.co.ug', 'https://sparktv.co.ug'],
  'TV West': ['https://www.tvwest.co.ug', 'https://tvwest.co.ug'],
  'Wan Luo': ['https://wanluotv.com', 'https://www.wanluotv.com'],
  'Ark TV': ['https://arktv.co.ug', 'https://www.arktv.co.ug'],
  'BTV': ['https://btvuganda.com', 'https://www.btvuganda.com'],
  'Doxa TV': ['https://doxatv.co.ug', 'https://www.doxatv.co.ug'],
  'FORT TV': ['https://forttv.co.ug', 'https://www.forttv.co.ug'],
  'Dream TV': ['https://dreamtv.co.ug', 'https://www.dreamtv.co.ug'],
  'KRC TV': ['https://krctv.co.ug', 'https://www.krctv.co.ug'],
  'Tayari West': ['https://tayariwest.com', 'https://www.tayariwest.com'],
  'KTV': ['https://kingdommediaug.com', 'https://www.kingdommediaug.com'],
  'Tooro TV': ['https://toorotv.co.ug', 'https://www.toorotv.co.ug'],
};
for (const [name, urls] of Object.entries(sites)) {
  let shown = false;
  for (const url of urls) {
    try {
      const r = await fetch(url, { headers: { 'user-agent': 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 Chrome/126 Safari/537.36' }, redirect: 'follow', signal: AbortSignal.timeout(12000) });
      const html = await r.text();
      const base = new URL(r.url);
      const pick = (re) => { const m = html.match(re); return m ? new URL(m[1], base).href : null; };
      const icon = pick(/<link[^>]+rel=["'][^"']*(?:apple-touch-icon|icon)[^"']*["'][^>]+href=["']([^"']+)["']/i)
        || pick(/<link[^>]+href=["']([^"']+)["'][^>]+rel=["'][^"']*(?:apple-touch-icon|icon)[^"']*["']/i);
      const og = pick(/<meta[^>]+property=["']og:image["'][^>]+content=["']([^"']+)["']/i)
        || pick(/<meta[^>]+content=["']([^"']+)["'][^>]+property=["']og:image["']/i);
      const logos = [...html.matchAll(/<img[^>]+src=["']([^"']*logo[^"']*)["']/gi)].slice(0, 3).map(m => new URL(m[1], base).href);
      console.log(name.padEnd(14), r.status, r.url, '|', icon || '-', '|', og || '-', '|', logos.join(' ; ') || '-');
      shown = true;
      break;
    } catch (e) { /* next */ }
  }
  if (!shown) console.log(name.padEnd(14), 'NO SITE');
}
