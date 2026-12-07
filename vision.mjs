for (const u of ['https://www.visiongroup.co.ug/', 'https://visiongroup.co.ug/']) {
  try {
    const r = await fetch(u, { headers: { 'user-agent': 'Mozilla/5.0' }, signal: AbortSignal.timeout(15000) });
    const h = await r.text();
    const imgs = [...h.matchAll(/<img[^>]+(?:src|data-src)=["']([^"']+)["']/gi)].map(m => m[1]);
    console.log('URL', r.url, r.status, 'imgs', imgs.length);
    console.log(imgs.filter(x => /spark|bukedde|logo|brand/i.test(x)).slice(0, 30).join('\n'));
    break;
  } catch (e) { console.log('ERR', u, String(e).slice(0, 80)); }
}
