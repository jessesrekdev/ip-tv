import fs from 'node:fs';

const wanted = {
  uk: ['BBC News','Sky News','GB News','France 24','NHK World Japan','Arirang World','TRT World','Blaze','True Crime','Talking Pictures TV','Together TV','Pop','Great! Movies','Great! Romance','Sky News Weather'],
  usa: ['Buzzr','NASA TV Media','BBC Food','BBC Home','Docurama','Drybar Comedy','Stryk TV','WeatherNation',"America's Voice",'Bloomberg','CNBC','Biz TV'],
  canada: ['CBC Toronto','CTV Toronto','NTV','Global News Saskatoon','Global News Winnipeg','CTV News','Toronto 360 TV'],
  australia: ['10 HD','ABC','SBS','Seven','Nine','10 Peach','10 Bold','SBS Viceland','SBS World Movies','ABC News','Sky News Now (AU)'],
  ireland: ['RTÉ2','TG4','Virgin Media 2','Virgin Media 3','Virgin Media 4','Sky News'],
  kenya: ['Citizen TV','KTN Home','K24 TV','NTV Kenya','KBC','TV47'],
  nigeria: ['Channels TV','Arise News','TVC News','AIT','Silverbird News 24'],
  zz_news_en: ['Sky News','GB News','France 24','BBC News','NHK World Japan','TRT World','Channel News Asia','Sky News Now (AU)','i24 News','Bloomberg Television (US)','Bloomberg Television (Europe)','CNBC Europe','CBC News Network'],
};

const out = [];
for (const [file, names] of Object.entries(wanted)) {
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
    console.log(file.padEnd(10), name.padEnd(24), url.slice(0, 130));
  }
}
fs.writeFileSync('freetv-batch2.json', JSON.stringify(out, null, 2));
console.log('total', out.length);
