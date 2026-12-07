import fs from 'node:fs';

const src = JSON.parse(fs.readFileSync('C:/Users/Jesse Srek/AppData/Local/Temp/opencode/iptv/selected.json', 'utf8'));
const extra = [
  ['news','Arirang UN','KR','https://amdlive-ch02-ctnd-com.akamaized.net/arirang_2ch/smil:arirang_2ch.smil/playlist.m3u8'],
  ['movies','MyTime Movie Network UK','GB','https://appletree-mytimeuk-rakuten.amagi.tv/playlist.m3u8'],
  ['movies','MovieSphere UK','GB','https://moviesphereuk-samsunguk.amagi.tv/playlist.m3u8'],
  ['movies','Colors Cineplex','IN','https://raw.githubusercontent.com/amazeyourself/adaptive-streams/refs/heads/main/streams/gb/YuppTV/ColorsCineplexUK.m3u8'],
  ['documentary','CGTN Documentary','CN','https://amg00405-rakutentv-cgtndocumentary-rakuten-0ql8j.amagi.tv/master.m3u8'],
  ['documentary','Law & Crime','US','https://a-cdn.klowdtv.com/live3/law_720p/playlist.m3u8'],
  ['sports','FIFA+ Women','GB','https://cffda8ff.wurl.com/master/f36d25e7e52f1ba8d7e56eb859c636563214f541/U2Ftc3VuZy1nYl9GSUZBUGx1c3dvbWVuX0hMUw/playlist.m3u8'],
  ['kids','Akili Kids!','KE','https://m6.livecdn.io/akilikids.co.ke/akilikids.smil/playlist.m3u8'],
  ['travel','Pocono Television Network','US','https://dfoiz3dv1euv7.cloudfront.net/ptnlive-s3/live1.m3u8'],
  ['travel','MyDestination.TV','US','https://a-cdn.klowdtv.com/live2/mydestinationtv_720p/playlist.m3u8'],
  ['travel','Schladming-Dachstein TV','AT','https://m317.video-stream-hosting.de/gzSoftware-live/_definst_/smil:livestream.smil/playlist.m3u8'],
];
const allGood = [
  ...JSON.parse(fs.readFileSync('C:/Users/Jesse Srek/AppData/Local/Temp/opencode/iptv/good.json', 'utf8')),
  ...JSON.parse(fs.readFileSync('C:/Users/Jesse Srek/AppData/Local/Temp/opencode/iptv/good2.json', 'utf8')),
];
const index = [];
for (const c of ['news','movies','music','sports','documentary','kids','entertainment','science','travel','food']) {
  const txt = await (await fetch(`https://iptv-org.github.io/iptv/categories/${c}.m3u`)).text();
  const lines = txt.split(/\r?\n/);
  for (let i=0;i<lines.length;i++){
    if(!lines[i].startsWith('#EXTINF')) continue;
    index.push({
      name: lines[i].slice(lines[i].lastIndexOf(',')+1).trim(),
      logo: (lines[i].match(/tvg-logo="([^"]*)"/)||[])[1]||'',
      id: (lines[i].match(/tvg-id="([^"]*)"/)||[])[1]||'',
      url: (lines[i+1]||'').trim(),
    });
  }
}
const drop = ['France 24 English','Bloomberg TV','Trace Sport Stars','History Hit','Wonder','NASA TV','NASA TV 2','DUST','MyTime Movie Network East','Bloomberg Originals','Moonbug Kids','Journy','Aruba.TV','Beach TV Key West & Florida Keys'];
let list = src.filter(c => !drop.includes(c.name));
for (const [cat, name, cc, url] of extra) {
  const hit = allGood.find(c => c.name === name);
  const meta = index.find(x => x.url === url) || index.find(x => x.name.toLowerCase().startsWith(name.toLowerCase()));
  list.push({ name, cat, cc, url, quality: hit?.quality || '1080p', logo: hit?.logo || meta?.logo || '', tvgId: meta?.id || '' });
}
// recategorise
for (const c of list) {
  if (c.name === 'NatureTime') c.cat = 'science';
  if (c.name === 'ABC Entertains') c.cat = 'entertainment';
}
const order = ['news','movies','music','sports','documentary','kids','entertainment','science','travel'];
list.sort((a,b) => order.indexOf(a.cat) - order.indexOf(b.cat));

const desc = {
  'ABC News Live 1':'Rolling coverage and breaking-news desk from ABC News.',
  'CBS News':'The CBS News national desk, streaming around the clock.',
  'DW English':'Germany\u2019s international broadcaster, in English.',
  'CNBC UK':'Business, markets and money from CNBC\u2019s UK feed.',
  'Africanews English':'Pan-African news from the Euronews network.',
  'Euronews':'A European take on the day\u2019s headlines.',
  'ABC News (Australia)':'National news and live coverage from the ABC.',
  'LiveNOW from FOX':'Live news and event coverage from Fox\u2019s streaming desk.',
  'Arirang UN':'Korea\u2019s international broadcaster, from Seoul.',
  'MovieSphere':'Feature films, uncut and ad-supported.',
  'Gravitas Movies':'Independent films from Gravitas Ventures.',
  '24 Hour Free Movies':'A round-the-clock selection of free features.',
  'ARTFLIX Movie Classics':'Classic cinema, carefully curated.',
  'Grjngo Western Movies':'Westerns, all day, every day.',
  'Cine Nanar':'Cult and outsider cinema from France.',
  'MyTime Movie Network UK':'Made-for-TV romance and drama for the UK.',
  'MovieSphere UK':'Feature films from the MovieSphere UK feed.',
  'Colors Cineplex':'Bollywood and Indian cinema.',
  'Stingray Everything \'80s':'New wave, pop and rock from the 1980s.',
  'Stingray Classic Rock':'Guitar-led classics, nonstop.',
  'Stingray Hit List':'Current pop hits, back to back.',
  'Stingray DJAZZ':'Jazz performances and festival sets.',
  'Stingray Classica':'Opera, orchestral and chamber music.',
  'Stingray Karaoke':'Sing-along tracks with on-screen lyrics.',
  'Stingray Naturescape':'Ambient nature footage, no commentary.',
  'Qello Concerts by Stingray':'Full-length concert films.',
  'FIFA+':'Football, documentaries and live matches from FIFA\u2019s free service.',
  'Red Bull TV':'Action sports, motorsport and adventure.',
  'PGA Tour':'Golf tournament coverage and highlights.',
  'NBC Sports NOW':'Sports news, analysis and live events.',
  'Fox Sports News':'Australian sports news and updates.',
  'FIFA+ Women':'Women\u2019s football, features and highlights.',
  'BBC Earth US':'Natural history and wildlife from BBC Studios.',
  'DocuBay TV':'Documentary features from around the world.',
  'Crime 360':'True crime and investigations.',
  'Epic Crimes':'Case files and criminal investigations.',
  'CNA Originals':'Documentaries from Singapore\u2019s CNA.',
  'CGTN Documentary':'Documentary films from CGTN.',
  'Law & Crime':'Live trials and legal analysis.',
  'HappyKids':'Cartoons and family shows.',
  'TVOKids':'Educational programming from TVO.',
  'MeTV Toons':'Classic animation, restored.',
  'Epic Kids Digital':'Kids\u2019 cartoons and series.',
  '3ABN Kids':'Faith-based children\u2019s programming.',
  'Cartoon Cartoons':'Retro cartoons around the clock.',
  'Akili Kids!':'Kenyan kids\u2019 channel with learning and play.',
  'NBCLX':'Stories and culture from NBC\u2019s streaming network.',
  'NBC LX Home':'NBCLX\u2019s home and lifestyle feed.',
  'ABC TV Plus':'Comedy, drama and entertainment from the ABC.',
  'Rakuten Viki Poland':'Asian drama and entertainment.',
  'ABC Entertains':'Australian entertainment and lifestyle.',
  'InWonder':'Science and technology for curious minds.',
  'Science & Vie TV':'Science journalism from the French magazine.',
  'Cosmos TV':'Space and science programming.',
  'NatureTime':'Wildlife and nature, around the clock.',
  'INTRAVEL':'Travel and destinations, nonstop.',
  'DroneTV':'Aerial views and drone films.',
  'Travel Mix':'Travel programming from Romania.',
  'Discover Pakistan':'Landscapes and culture across Pakistan.',
  'Palm Beaches TV':'Florida\u2019s Palm Beaches, from the sand up.',
  'Pocono Television Network':'The Pocono Mountains region.',
  'MyDestination.TV':'Destinations and practical travel guides.',
  'Schladming-Dachstein TV':'The Austrian Alps, live from the valley.',
};
const countries = { US:'United States', GB:'United Kingdom', DE:'Germany', FR:'France', AU:'Australia', KR:'South Korea', CA:'Canada', NL:'Netherlands', DK:'Denmark', CH:'Switzerland', AT:'Austria', IN:'India', SG:'Singapore', PL:'Poland', PY:'Paraguay', RO:'Romania', PK:'Pakistan', AW:'Aruba', CN:'China', KE:'Kenya' };
const slug = s => s.toLowerCase().normalize('NFKD').replace(/[\u0300-\u036f]/g,'').replace(/&/g,'and').replace(/[^a-z0-9]+/g,'-').replace(/^-|-$/g,'');
const seen = new Set();
const out = list.map(c => {
  let id = slug(c.name.replace(/ by Stingray/,''));
  if (seen.has(id)) id += '-' + c.cat;
  seen.add(id);
  const cc = c.cc || 'US';
  let host = '';
  try { host = new URL(c.url).hostname; } catch(e){}
  return {
    id, name: c.name.replace(/^ABC News Live 1$/, 'ABC News Live'),
    cat: c.cat, cc, country: countries[cc] || cc,
    quality: c.quality || 'HD',
    logo: c.logo || '',
    url: c.url,
    host,
    desc: desc[c.name] || desc[c.name.replace(/^ABC News Live 1$/, 'ABC News Live')] || '',
  };
});
console.log('count', out.length);
console.log(out.map(c=>`${c.cat.padEnd(13)} ${c.name.padEnd(34)} ${c.country.padEnd(16)} ${c.logo?'logo':'NOLOGO'}`).join('\n'));
fs.writeFileSync('C:/Users/Jesse Srek/AppData/Local/Temp/opencode/iptv/final-channels.json', JSON.stringify(out, null, 1));
