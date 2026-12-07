import fs from 'node:fs';
const sel = JSON.parse(fs.readFileSync('C:/Users/Jesse Srek/AppData/Local/Temp/opencode/iptv/selected.json','utf8'));
const idx = [];
for (const c of ['news','movies','music','sports','documentary','kids','entertainment','science','travel','food']) {
  const txt = await (await fetch(`https://iptv-org.github.io/iptv/categories/${c}.m3u`)).text();
  const lines = txt.split(/\r?\n/);
  for (let i=0;i<lines.length;i++){
    if(!lines[i].startsWith('#EXTINF')) continue;
    idx.push({name:lines[i].slice(lines[i].lastIndexOf(',')+1).trim(), logo:(lines[i].match(/tvg-logo="([^"]*)"/)||[])[1]||'', id:(lines[i].match(/tvg-id="([^"]*)"/)||[])[1]||'', url:(lines[i+1]||'').trim()});
  }
}
for (const n of ['NASA TV','NASA','Bloomberg TV','Bloomberg']) {
  console.log('---',n);
  for (const x of idx.filter(x=>x.name.toLowerCase().includes(n.toLowerCase())).slice(0,8)) console.log(JSON.stringify([x.name,x.logo,x.url]));
}
const bad = [];
for (const c of sel) {
  if (!c.logo) { bad.push([c.name,'none']); continue; }
  try {
    const r = await fetch(c.logo, { headers:{'User-Agent':'Mozilla/5.0'}, redirect:'follow' });
    const ct = r.headers.get('content-type')||'';
    if (!r.ok || !ct.startsWith('image')) bad.push([c.name, r.status, ct.slice(0,30), c.logo]);
    else console.log('OK', c.name, ct.split(';')[0]);
  } catch(e) { bad.push([c.name,'ERR',String(e).slice(0,40)]); }
}
console.log('\nBAD', JSON.stringify(bad,null,1));
