import fs from 'node:fs';

const picks = {
  'zz_news_en': ['Sky News','GB News','Al Jazeera','France 24','NBC News NOW','CBC News Network','Global News','CTV News','SABC News','Channels TV','KTN NEWS TV','NTV Kenya','K24 TV','News Central','Scripps News','USA Today','Bloomberg TV+','Fox Weather','AccuWeather NOW','Reuters','Ticker News','Cheddar News','TalkTV'],
  'usa': ['Buzzr','Retro TV','Stadium','Heartland',"Rev'n",'Court TV','Newsmax TV'],
  'uk': ['Blaze','True Crime','Talking Pictures TV','Together TV','Pop','Now 70s','Now 80s','Now Rock','Great! Movies','Great! Romance'],
  'canada': ['CHCH','CPAC (EN)','CBC Toronto','CTV Toronto'],
  'australia': ['C31 Melbourne','ABC Kids','ABC Me'],
  'ireland': ['RTÉ One','RTE News','Virgin Media 1'],
  'kenya': ['Citizen TV','KTN Home'],
  'nigeria': ['Silverbird News 24','Soundcity TV'],
};

const out = [];
for (const [file, names] of Object.entries(picks)) {
  const r = await fetch(`https://raw.githubusercontent.com/Free-TV/IPTV/master/playlists/playlist_${file}.m3u8`);
  const text = await r.text();
  const lines = text.split(/\r?\n/);
  for (let i = 0; i < lines.length; i++) {
    if (!lines[i].startsWith('#EXTINF')) continue;
    const name = (lines[i].match(/,(.*)$/) || [])[1]?.trim();
    if (!names.includes(name)) continue;
    let url = '';
    for (let j = i + 1; j < lines.length; j++) {
      if (lines[j].startsWith('#')) continue;
      if (lines[j].trim()) { url = lines[j].trim(); break; }
    }
    const logo = (lines[i].match(/tvg-logo="([^"]*)"/) || [])[1] || '';
    out.push({ file, name, url, logo });
    console.log(file.padEnd(12), name.padEnd(24), url.slice(0, 110), logo ? 'LOGO' : '');
  }
}
fs.writeFileSync('freetv-picks.json', JSON.stringify(out, null, 2));
console.log('total', out.length);
