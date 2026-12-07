import fs from 'node:fs';

const good = [
  ...JSON.parse(fs.readFileSync('C:/Users/Jesse Srek/AppData/Local/Temp/opencode/iptv/good.json', 'utf8')),
  ...JSON.parse(fs.readFileSync('C:/Users/Jesse Srek/AppData/Local/Temp/opencode/iptv/good2.json', 'utf8')),
];

// Build an index of all streams from iptv-org for logo lookup, including extras.
const index = [];
for (const c of ['news','movies','music','sports','documentary','kids','entertainment','science','travel','food']) {
  const txt = await (await fetch(`https://iptv-org.github.io/iptv/categories/${c}.m3u`)).text();
  const lines = txt.split(/\r?\n/);
  for (let i = 0; i < lines.length; i++) {
    if (!lines[i].startsWith('#EXTINF')) continue;
    const url = (lines[i + 1] || '').trim();
    index.push({
      name: lines[i].slice(lines[i].lastIndexOf(',') + 1).trim(),
      logo: (lines[i].match(/tvg-logo="([^"]*)"/) || [])[1] || '',
      id: (lines[i].match(/tvg-id="([^"]*)"/) || [])[1] || '',
      url,
    });
  }
}

const pick = [
  // news
  ['news','ABC News Live 1', 'US'],
  ['news','CBS News', 'US', 'https://cbsn-us.cbsnstream.cbsnews.com/out/v1/55a8648e8f134e82a470f83d562deeca/master.m3u8'],
  ['news','France 24 English', 'FR', 'https://static.france24.com/live/F24_EN_LO_HLS/live_web.m3u8'],
  ['news','Bloomberg TV', 'US', 'https://bloomberg.com/media-manifest/streams/us.m3u8'],
  ['news','DW English', 'DE', 'https://dwamdstream102.akamaized.net/hls/live/2015525/dwstream102/master.m3u8'],
  ['news','CNBC UK', 'GB'],
  ['news','Africanews English', 'FR'],
  ['news','Euronews', 'FR'],
  ['news','ABC News (Australia)', 'AU'],
  ['news','LiveNOW from FOX', 'US'],
  // movies
  ['movies','MovieSphere', 'US'],
  ['movies','Gravitas Movies', 'US'],
  ['movies','DUST', 'US'],
  ['movies','24 Hour Free Movies', 'US'],
  ['movies','MyTime Movie Network East', 'US'],
  ['movies','ARTFLIX Movie Classics', 'NL'],
  ['movies','Grjngo Western Movies', 'DK'],
  ['movies','Cine Nanar', 'FR'],
  // music
  ['music',"Stingray Everything '80s", 'CA'],
  ['music','Stingray Classic Rock', 'CA'],
  ['music','Stingray Hit List', 'CA'],
  ['music','Stingray DJAZZ', 'CA'],
  ['music','Stingray Classica', 'CA'],
  ['music','Stingray Karaoke', 'CA'],
  ['music','Stingray Naturescape', 'CA'],
  ['music','Qello Concerts by Stingray', 'CA'],
  // sports
  ['sports','FIFA+', 'CH'],
  ['sports','Red Bull TV', 'AT'],
  ['sports','PGA Tour', 'US'],
  ['sports','NBC Sports NOW', 'US'],
  ['sports','Fox Sports News', 'AU'],
  ['sports','Trace Sport Stars', 'AU'],
  // documentary
  ['documentary','BBC Earth US', 'US'],
  ['documentary','History Hit', 'GB'],
  ['documentary','NatureTime', 'US'],
  ['documentary','DocuBay TV', 'IN'],
  ['documentary','Crime 360', 'US'],
  ['documentary','Epic Crimes', 'US'],
  ['documentary','CNA Originals', 'SG'],
  ['documentary','Bloomberg Originals', 'US'],
  // kids
  ['kids','HappyKids', 'US'],
  ['kids','Moonbug Kids', 'US'],
  ['kids','TVOKids', 'CA'],
  ['kids','MeTV Toons', 'US'],
  ['kids','Epic Kids Digital', 'US'],
  ['kids','3ABN Kids', 'US'],
  ['kids','Cartoon Cartoons', 'US'],
  ['kids','ABC Entertains', 'AU'],
  // entertainment
  ['entertainment','NBCLX', 'US'],
  ['entertainment','NBC LX Home', 'US'],
  ['entertainment','ABC TV Plus', 'AU'],
  ['entertainment','Rakuten Viki Poland', 'PL'],
  // science
  ['science','Wonder', 'US'],
  ['science','InWonder', 'AU'],
  ['science','NASA TV', 'US', 'https://ntv1.akamaized.net/hls/live/2014075/NASA-NTV1-HLS/master.m3u8'],
  ['science','NASA TV 2', 'US', 'https://ntv2.akamaized.net/hls/live/2013923/NASA-NTV2-HLS/master.m3u8'],
  ['science','Science & Vie TV', 'FR'],
  ['science','Cosmos TV', 'PY'],
  // travel
  ['travel','INTRAVEL', 'GB'],
  ['travel','DroneTV', 'US'],
  ['travel','Journy', 'US'],
  ['travel','Travel Mix', 'RO'],
  ['travel','Aruba.TV', 'AW'],
  ['travel','Discover Pakistan', 'PK'],
  ['travel','Palm Beaches TV', 'US'],
  ['travel','Beach TV Key West & Florida Keys', 'US'],
];

const out = [];
for (const [cat, name, cc, override] of pick) {
  let hit = good.find(c => c.cat === cat && c.name === name);
  if (!hit) hit = good.find(c => c.cat === cat && c.name.startsWith(name));
  if (!hit && override) hit = { cat, name, url: override, logo: '', quality: '' };
  if (!hit) { console.log('MISSING', cat, name); continue; }
  const url = override || hit.url;
  // find logo/id by URL first, then exact name
  let meta = index.find(x => x.url === url) || index.find(x => x.name.replace(/\s*\([^)]*\)\s*$/,'').trim() === name);
  if (!meta) meta = index.find(x => x.name.toLowerCase().startsWith(name.toLowerCase()));
  out.push({
    name,
    cat,
    cc,
    url,
    quality: hit.quality || '1080p',
    logo: hit.logo || meta?.logo || '',
    tvgId: meta?.id || '',
    acao: hit.acao || null,
  });
}
console.log('selected', out.length);
for (const c of out) console.log(c.cat.padEnd(14), c.name.padEnd(34), c.logo ? 'logo' : 'NO LOGO');
fs.writeFileSync('C:/Users/Jesse Srek/AppData/Local/Temp/opencode/iptv/selected.json', JSON.stringify(out, null, 1));
