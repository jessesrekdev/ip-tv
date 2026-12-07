const urls = [
  'https://i.imgur.com/BB93NQP.png',
  'https://i.imgur.com/6eQ2nCJ.png',
  'https://i.imgur.com/37K0AZX.png',
  'https://i.imgur.com/UfN6aAi.png',
  'https://i.imgur.com/SjTdhvJ.png',
  'https://i.imgur.com/xk1QOhW.png',
  'https://i.imgur.com/H9q3Q9d.png',
  'https://i.imgur.com/M8wbVYK.png',
  'https://i.imgur.com/z7M0QxV.png',
  'https://i.imgur.com/KxHWpQB.png',
  'https://i.imgur.com/tuP9GW8.png',
  'https://i.imgur.com/PNTYOgg.png',
  'https://i.imgur.com/dXwkFei.png',
  'https://i.imgur.com/qiCCX5X.png',
  'https://i.imgur.com/GWDRR1t.png',
  'https://i.imgur.com/gBh54wY.png',
];
for (const u of urls) {
  try {
    const r = await fetch(u, { headers: { 'user-agent': 'Mozilla/5.0' }, signal: AbortSignal.timeout(15000) });
    const b = await r.arrayBuffer();
    console.log(r.status, r.headers.get('content-type'), String(Math.round(b.byteLength / 1024)) + 'KB', u);
  } catch (e) { console.log('ERR', u, String(e).slice(0, 100)); }
}
