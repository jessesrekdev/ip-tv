const urls = ['https://nbs.ug/live','https://www.nbs.ug/live','https://sanyukatv.nbs.ug','https://magic1.co.ug','https://www.magic1.co.ug','https://magic1tv.co.ug','https://ubc.go.ug/live'];
for (const u of urls) {
  try {
    const r = await fetch(u, { redirect: 'follow', headers: { 'user-agent': 'Mozilla/5.0' }, signal: AbortSignal.timeout(15000) });
    const t = await r.text();
    console.log('###', u, r.status, r.url, t.length);
    const m = t.match(/https?:\/\/[^"' ]+\.m3u8[^"' ]*/g);
    console.log(m ? m.slice(0,3).join('\n') : 'no m3u8');
    const y = t.match(/youtube\.com\/embed\/[^"'&<]+/g);
    console.log(y ? y.slice(0,2).join('\n') : '');
  } catch (e) { console.log('ERR', u, String(e).slice(0,120)); }
}
