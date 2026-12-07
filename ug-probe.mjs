const urls = {
  ntv: 'https://uvotv-aniview.global.ssl.fastly.net/hls/live/2119694/ntvuganda/playlist.m3u8',
  kbs: 'https://kbstv.co.ug/live/abr/master.m3u8',
  bukedde1: 'https://stream.hydeinnovations.com/bukedde1flussonic/index.m3u8',
  bukedde2: 'https://stream.hydeinnovations.com/bukedde2flussonic/index.m3u8',
  nbs: 'https://readymedia.moderntv.cloud:8092/distribute/readymedia/NBSTV_stream_qb/5-20-hls/live.m3u8',
  bbs: 'https://bbstv.ug/hls/ch01/index.m3u8',
  spark: 'https://ams-2629.antmedia.cloud/LiveApp/streams/spark2026_adaptive.m3u8',
  tvwest: 'https://stream.hydeinnovations.com/tvwest-flussonic/index.m3u8',
  wanluo: 'https://stream.hydeinnovations.com/luotv-flussonic/index.m3u8',
  salt: 'https://live.salttelevision.com/app/stream/abr.m3u8',
  galaxy: 'https://stream.castr.com/6463248048d6cd3e143655b2/live_43351ad0f3b411ed81c78fcc31887c54/index.fmp4.m3u8',
  ark: 'https://stream.hydeinnovations.com/arktv-international/index.fmp4.m3u8',
};
for (const [k, u] of Object.entries(urls)) {
  try {
    const r = await fetch(u, { headers: { 'user-agent': 'Mozilla/5.0', origin: 'http://localhost:4173' }, signal: AbortSignal.timeout(20000) });
    const text = await r.text();
    console.log(k, r.status, r.headers.get('content-type'), 'cors=' + r.headers.get('access-control-allow-origin'), 'len=' + text.length);
    console.log(text.split('\n').slice(0, 4).join(' | ').slice(0, 220));
  } catch (e) { console.log(k, 'FAIL', String(e).slice(0, 160)); }
}
