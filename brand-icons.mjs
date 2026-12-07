const sites = {
  'LEGO': 'https://www.lego.com',
  'Smurfs': 'https://www.smurf.com',
  'Super Simple Songs': 'https://supersimple.com',
  'ToonGoggles': 'https://www.toongoggles.com',
  'Brat TV': 'https://www.brat.tv',
  'Drybar Comedy': 'https://www.drybarcomedy.com',
  'Ninja Kidz': 'https://www.ninjakidztv.com',
  'Boomerang': 'https://www.boomerang.com',
  'AXN': 'https://www.axn.com',
  'Warner TV': 'https://www.warnertv.com',
  'Classic Cinema': 'https://www.classiccinema.com',
  'American Horrors': 'https://www.americanhorrors.com',
  '30A TV': 'https://30a-tv.com',
  'Giggle Mug': 'https://www.gigglemug.com',
  'Camp Spoopy': 'https://www.campspoopy.com',
};
for (const [name, url] of Object.entries(sites)) {
  try {
    const r = await fetch(url, { headers: { 'user-agent': 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 Chrome/126 Safari/537.36' }, redirect: 'follow', signal: AbortSignal.timeout(15000) });
    const html = await r.text();
    const base = new URL(r.url);
    const pick = (re) => { const m = html.match(re); return m ? new URL(m[1], base).href : null; };
    const icon = pick(/<link[^>]+rel=["'][^"']*(?:apple-touch-icon|icon)[^"']*["'][^>]+href=["']([^"']+)["']/i)
      || pick(/<link[^>]+href=["']([^"']+)["'][^>]+rel=["'][^"']*(?:apple-touch-icon|icon)[^"']*["']/i);
    const og = pick(/<meta[^>]+property=["']og:image["'][^>]+content=["']([^"']+)["']/i)
      || pick(/<meta[^>]+content=["']([^"']+)["'][^>]+property=["']og:image["']/i);
    console.log(name.padEnd(20), r.status, '|', icon || '-', '|', og || '-');
  } catch (e) {
    console.log(name.padEnd(20), 'ERR', String(e).slice(0, 80));
  }
}
