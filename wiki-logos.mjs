const titles = [
  'Bukedde TV','Spark TV','TV West (Uganda)','Wan Luo TV','Ark TV Uganda','BTV Uganda','Doxa TV','Tooro TV','KTV Uganda','Tayari West TV','KRC TV Uganda','FORT TV Uganda','Dream TV Uganda',
  'NHK World-Japan','Arirang TV','K24 TV','Drybar Comedy','ToonGoggles','KidsFlix','Smurf TV','Baby Shark','Ninja Kidz TV','Super Simple Songs','Camp Spoopy','Skwad','Giggle Mug','Lego Channel','Brat TV','MBC 3','TVS Hi Tops','10 Bold','C31 Melbourne',
  'Al Jazeera English','France 24','I24NEWS','WION','NDTV 24x7','TRT World','GB News','Sky News','CNN International','Reuters','USA Today','AccuWeather','Fox Weather','Newsmax','WeatherNation','Scripps News','NBC News Now','Global News','SABC News'
];
const out = [];
for (let i = 0; i < titles.length; i += 10) {
  const batch = titles.slice(i, i + 10);
  const url = 'https://en.wikipedia.org/w/api.php?action=query&format=json&redirects=1&prop=pageimages&piprop=thumbnail&pithumbsize=400&titles=' + encodeURIComponent(batch.join('|'));
  const r = await fetch(url, { headers: { 'user-agent': 'antenna/1.0' } });
  const j = await r.json();
  const pages = j.query && j.query.pages ? Object.values(j.query.pages) : [];
  for (const p of pages) {
    out.push({ title: p.title, missing: !!p.missing, thumb: p.thumbnail && p.thumbnail.source });
  }
}
for (const t of titles) {
  const hit = out.find(o => o.title.toLowerCase() === t.toLowerCase()) || out.find(o => o.title.toLowerCase().includes(t.toLowerCase().split(' (')[0]));
  console.log((hit && !hit.missing ? (hit.thumb || 'NO-THUMB') : 'MISSING'), '|', t, '|', hit && hit.title);
}
