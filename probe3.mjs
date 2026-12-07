const extra = [
  ['Al Jazeera English', 'https://live-hls-web-aje.getaj.net/AJE/index.m3u8', 'news', 'QA'],
  ['Al Jazeera English 2', 'https://live-hls-web-aje.getaj.net/AJE/01.m3u8', 'news', 'QA'],
  ['France 24 English', 'https://static.france24.com/live/F24_EN_LO_HLS/live_web.m3u8', 'news', 'FR'],
  ['France 24 English HD', 'https://static.france24.com/live/F24_EN_HI_HLS/live_web.m3u8', 'news', 'FR'],
  ['Bloomberg TV', 'https://bloomberg.com/media-manifest/streams/us.m3u8', 'news', 'US'],
  ['Sky News', 'https://linear417-gb-hls1-prd-ak.cdn.skycdp.com/100e/Content/HLS_001_1080p/Live/Channel(SkyNews)/index.m3u8', 'news', 'GB'],
  ['NASA TV', 'https://ntv1.akamaized.net/hls/live/2014075/NASA-NTV1-HLS/master.m3u8', 'science', 'US'],
  ['NASA TV 2', 'https://ntv2.akamaized.net/hls/live/2013923/NASA-NTV2-HLS/master.m3u8', 'science', 'US'],
  ['Deutsche Welle English', 'https://dwamdstream102.akamaized.net/hls/live/2015525/dwstream102/master.m3u8', 'news', 'DE'],
  ['CBS News', 'https://cbsn-us.cbsnstream.cbsnews.com/out/v1/55a8648e8f134e82a470f83d562deeca/master.m3u8', 'news', 'US'],
  ['CBS News 24/7', 'https://cbsn-us.cbsnstream.cbsnews.com/out/v1/55a8648e8f134e82a470f83d562deeca/master.m3u8', 'news', 'US'],
  ['NBC News NOW direct', 'https://d1si3n1st4nkgb.cloudfront.net/10502/88896001/hls/master.m3u8', 'news', 'US'],
  ['PBS NewsHour', 'https://pbs-live.akamaized.net/hls/live/2038642/pbsnewshour/master.m3u8', 'news', 'US'],
  ['NBC LX', 'https://nbculocallive.akamaized.net/hls/live/2037096/lx/use1.m3u8', 'entertainment', 'US'],
  ['Tastemade', 'https://tastemade-4-us.plex.wurl.tv/playlist.m3u8', 'travel', 'US'],
  ['Insight TV', 'https://insighttv-1-us.plex.wurl.tv/playlist.m3u8', 'travel', 'US'],
  ['Fashion TV', 'https://fash1043.cloudycdn.services/slive/_definst_/ftv_ftv_midnite_k1y_27049_midnite_secr_108_hls.smil/playlist.m3u8', 'entertainment', 'FR'],
  ['Red Bull TV direct', 'https://rbmn-live.akamaized.net/hls/live/590964/BoRB-AT/master.m3u8', 'sports', 'AT'],
  ['PGA Tour direct', 'https://d11k1mnrgfposz.cloudfront.net/playlist.m3u8', 'sports', 'US'],
  ['FIFA+ direct', 'https://95cedebd.wurl.com/master/f36d25e7e52f1ba8d7e56eb859c636563214f541/Vml6aW9fRklGQVBsdXNFbmdsaXNoX0hMUw/playlist.m3u8', 'sports', 'CH'],
  ['NBC Sports NOW direct', 'https://d4whmvwm0rdvi.cloudfront.net/10007/99993008/hls/master.m3u8?ads.xumo_channelId=99993008', 'sports', 'US'],
  ['CBS Sports HQ direct', 'https://d3ha1wlie8z6hi.cloudfront.net/ntod8ytp/index.m3u8', 'sports', 'US'],
  ['Smithsonian Channel', 'https://smithsonianchannel-1-us.plex.wurl.tv/playlist.m3u8', 'documentary', 'US'],
  ['PBS Nature', 'https://pbs-nature-1-us.plex.wurl.tv/playlist.m3u8', 'documentary', 'US'],
  ['Tastemade Home', 'https://tastemadehome-1-us.plex.wurl.tv/playlist.m3u8', 'entertainment', 'US'],
  ['Tastemade Travel', 'https://tastemadetravel-1-us.plex.wurl.tv/playlist.m3u8', 'travel', 'US'],
  ['Bloomberg Originals direct', 'https://bloomberg.com/media-manifest/streams/originals.m3u8', 'documentary', 'US'],
];

for (const [name, url, cat, cc] of extra) {
  const ac = new AbortController();
  const t = setTimeout(() => ac.abort(), 12000);
  try {
    const r = await fetch(url, { signal: ac.signal, headers: { Origin: 'http://localhost:4173', 'User-Agent': 'Mozilla/5.0 Chrome/131' } });
    const acao = r.headers.get('access-control-allow-origin');
    let head = '';
    if (r.ok && r.body) {
      const rd = r.body.getReader();
      const { value } = await rd.read();
      head = value ? new TextDecoder().decode(value.slice(0, 400)) : '';
      rd.cancel().catch(() => {});
    }
    console.log(JSON.stringify([cat, name, cc, r.status, acao, head.includes('#EXTM3U'), url]));
  } catch (e) {
    console.log(JSON.stringify([cat, name, cc, 0, String(e).slice(0, 50), false, url]));
  } finally { clearTimeout(t); }
}
