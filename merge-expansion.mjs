import fs from 'node:fs';
const root = 'C:/Users/Jesse Srek/AppData/Local/Temp/opencode/iptv';
const file = root + '/final-channels.json';
const existing = JSON.parse(fs.readFileSync(file, 'utf8'));

const TVL = 'https://raw.githubusercontent.com/tv-logo/tv-logos/main/countries/';
const IMG = 'https://i.imgur.com/';

const add = (id, name, cat, cc, country, quality, logo, url, desc) => ({ id, name, cat, cc, country, quality, logo, url, desc, logoDark: false });

const uganda = [
  add('ntv-uganda', 'NTV Uganda', 'uganda', 'UG', 'Uganda', '360p', 'https://ntv.co.ug/wp-content/uploads/2025/07/cropped-ntv_logo_perfect_preview_nobg-180x180.png', 'https://ams-2629.antmedia.cloud/LiveApp/streams/abul2026_adaptive.m3u8', "Uganda's leading news and entertainment network."),
  add('kbs-tv', 'KBS TV', 'uganda', 'UG', 'Uganda', '360p', 'https://kbstv.co.ug/assets/images/kbs-logo.png', 'https://kbstv.co.ug/live/abr/master.m3u8', 'Kampala city broadcaster with music, talk and news.'),
  add('bukedde-tv-1', 'Bukedde TV 1', 'uganda', 'UG', 'Uganda', '240p', '', 'https://stream.hydeinnovations.com/bukedde1flussonic/index.m3u8', 'Luganda news, drama and community programming.'),
  add('bukedde-tv-2', 'Bukedde TV 2', 'uganda', 'UG', 'Uganda', '240p', '', 'https://stream.hydeinnovations.com/bukedde2flussonic/index.m3u8', 'Sister channel for Luganda entertainment and talk.'),
  add('spark-tv', 'Spark TV', 'uganda', 'UG', 'Uganda', '360p', '', 'https://ams-2629.antmedia.cloud/LiveApp/streams/spark2026_adaptive.m3u8', 'Youth music, celebrity and lifestyle television from Kampala.'),
  add('tv-west', 'TV West', 'uganda', 'UG', 'Uganda', '360p', '', 'https://stream.hydeinnovations.com/tvwest-flussonic/index.m3u8', 'Western Uganda news, talk and local programming.'),
  add('wan-luo-tv', 'Wan Luo TV', 'uganda', 'UG', 'Uganda', '360p', '', 'https://stream.hydeinnovations.com/luotv-flussonic/index.m3u8', 'Luo-language news and culture from northern Uganda.'),
  add('ark-tv', 'Ark TV', 'uganda', 'UG', 'Uganda', '1080p', '', 'https://stream.hydeinnovations.com/arktv-international/index.fmp4.m3u8', 'Kampala faith broadcaster with teaching and talk.'),
  add('btv-uganda', 'BTV', 'uganda', 'UG', 'Uganda', 'SD', '', 'https://streamfi-alphadgtl1.zettawiseroutes.com:8181/hls/stream.m3u8', 'Ugandan general entertainment and music.'),
  add('doxa-tv', 'Doxa TV', 'uganda', 'UG', 'Uganda', '720p', '', 'https://streamfi-alphadgtl1.zettawiseroutes.com:8181/hls/stream_hd720.m3u8', 'Christian teaching and worship from Uganda.'),
  add('fort-tv', 'FORT TV', 'uganda', 'UG', 'Uganda', '720p', '', 'https://fort.co-works.org/memfs/87017643-274a-4bc0-a786-7767a0d159c2.m3u8', 'Ugandan entertainment, music and culture.'),
  add('dream-tv', 'Dream TV', 'uganda', 'UG', 'Uganda', 'SD', '', 'https://streamfi-dreamtv1.zettawiseroutes.com:8181/hls/stream.m3u8', 'Faith-based programming and worship.'),
  add('krc-tv', 'KRC TV', 'uganda', 'UG', 'Uganda', 'SD', '', 'https://channels.ad-ug.com/live/ch03/index.m3u8', 'Ugandan general channel with news and shows.'),
  add('tayari-west-tv', 'Tayari West TV', 'uganda', 'UG', 'Uganda', '480p', '', 'https://stream.hydeinnovations.com/tarari-west/index.m3u8', 'Western Uganda community television.'),
  add('ktv-uganda', 'KTV Uganda', 'uganda', 'UG', 'Uganda', '1080p', '', 'https://stream.kingdommediaug.com/ktv/video.m3u8', 'Kampala entertainment and music channel.'),
  add('tooro-tv', 'Tooro TV', 'uganda', 'UG', 'Uganda', '1080p', '', 'https://media.hydeinnovations.com/Tooro_TV-srt/index.m3u8', 'Culture and news from the Tooro kingdom.'),
];

const news = [
  add('al-jazeera-english', 'Al Jazeera English', 'news', 'QA', 'Qatar', '240p', TVL + 'united-kingdom/aljazeera-uk.png', 'https://live-hls-apps-aje-fa.getaj.net/AJE/index.m3u8', 'Global news and analysis from Doha.'),
  add('nbc-news-now', 'NBC News NOW', 'news', 'US', 'United States', '240p', TVL + 'united-states/nbc-news-now-us.png', 'https://d1si3n1st4nkgb.cloudfront.net/10502/88896001/hls/master.m3u8?ads.xumo_channelId=88896001', "NBC's free 24/7 streaming news desk."),
  add('reuters', 'Reuters', 'news', 'GB', 'United Kingdom', '240p', IMG + '6eQ2nCJ.png', 'https://amg00453-reuters-amg00453c1-rakuten-uk-2110.playouts.now.amagi.tv/playlist/amg00453-reuters-reuters-rakutenuk/playlist.m3u8', 'Wire-service headlines and world reports.'),
  add('scripps-news', 'Scripps News', 'news', 'US', 'United States', '360p', TVL + 'united-states/scripps-news-us.png', 'https://content.uplynk.com/channel/4bb4901b934c4e029fd4c1abfc766c37.m3u8', 'US national news, live around the clock.'),
  add('usa-today', 'USA Today', 'news', 'US', 'United States', '240p', IMG + '37K0AZX.png', 'https://cdn-ue1-prod.tsv2.amagi.tv/linear/amg00731-gannettcoinc-usatodaynews-plex/playlist.m3u8', 'Headlines and breaking stories from USA TODAY.'),
  add('global-news', 'Global News', 'news', 'CA', 'Canada', '480p', TVL + 'canada/global-news-ca.png', 'https://live.corusdigitaldev.com/groupd/live/49a91e7f-1023-430f-8d66-561055f3d0f7/live.isml/.m3u8', 'Canadian national and regional news.'),
  add('sabc-news', 'SABC News', 'news', 'ZA', 'South Africa', 'SD', TVL + 'south-africa/sabc-news-za.png', 'https://sabconetanw.cdn.mangomolo.com/news/smil:news.stream.smil/chunklist_b250000_t64MjQwcA==.m3u8', "South Africa's public news channel."),
  add('accuweather-now', 'AccuWeather NOW', 'news', 'US', 'United States', '240p', TVL + 'united-states/accuweather-us.png', 'https://cdn-ue1-prod.tsv2.amagi.tv/linear/amg00684-accuweather-accuweather-plex/playlist.m3u8', 'Forecasts and weather stories on a loop.'),
  add('fox-weather', 'Fox Weather', 'news', 'US', 'United States', '288p', TVL + 'united-states/fox-weather-us.png', 'https://247wlive.foxweather.com/stream/index.m3u8', 'US weather coverage and live forecasts.'),
  add('newsmax-tv', 'Newsmax TV', 'news', 'US', 'United States', '240p', TVL + 'united-states/newsmax-tv-us.png', 'https://nmxlive.akamaized.net/hls/live/529965/Live_1/index.m3u8', 'US conservative news and opinion.'),
  add('bbc-news', 'BBC News', 'news', 'GB', 'United Kingdom', 'SD', TVL + 'united-kingdom/bbc-news-uk.png', 'https://vs-hls-push-ww-live.akamaized.net/x=4/i=urn:bbc:pips:service:bbc_news_channel_hd/t=3840/v=pv14/b=5070016/main.m3u8', 'Rolling world news from the BBC.'),
  add('trt-world', 'TRT World', 'news', 'TR', 'Turkey', 'SD', TVL + 'turkey/trt-world-tr.png', 'https://dash2.antik.sk/live/test_trt_world_atktv/playlist.m3u8', "International news from Turkey's public broadcaster."),
  add('arirang-world', 'Arirang World', 'news', 'KR', 'South Korea', 'SD', '', 'http://amdlive.ctnd.com.edgesuite.net/arirang_1ch/smil:arirang_1ch.smil/chunklist_b2256000_sleng.m3u8', "Korea's English-language culture and news channel."),
  add('k24-tv', 'K24 TV', 'news', 'KE', 'Kenya', '360p', 'https://upload.wikimedia.org/wikipedia/en/5/59/K24_TV_Logo_Variant.jpg', 'https://livecdn.premiumfree.tv/afxpstr/K24Backup/index.m3u8', 'Kenyan news, politics and entertainment.'),
  add('weathernation', 'WeatherNation', 'news', 'US', 'United States', '216p', TVL + 'united-states/weathernation-us.png', 'https://d2ferbiwcx1539.cloudfront.net/v1/master/3722c60a815c199d9c0ef36c5b73da68a62b09d1/cc-8zd06wicndthf-ssai-prd/WNNationalSamsung/WNNationalSamsung.m3u8', 'National weather coverage and local forecasts.'),
  add('cnn-international', 'CNN International', 'news', 'US', 'United States', '360p', TVL + 'united-states/cnn-us.png', 'https://d3bp6dwmpbdajl.cloudfront.net/v1/master/3722c60a815c199d9c0ef36c5b73da68a62b09d1/cc-ury0meh5m4nzm/index.m3u8', 'Global breaking news and analysis.'),
  add('sky-news', 'Sky News', 'news', 'GB', 'United Kingdom', 'SD', TVL + 'united-kingdom/sky-news-uk.png', 'https://dash4.antik.sk/live/test_skynews/playlist.m3u8', 'British rolling news and live events.'),
  add('citynews-toronto', 'CityNews Toronto', 'news', 'CA', 'Canada', '360p', TVL + 'canada/city-tv-ca.png', 'https://citynewsregional.akamaized.net/hls/live/1024052/Regional_Live_7/master.m3u8', "Toronto's local news, traffic and weather."),
  add('citynews-vancouver', 'CityNews Vancouver', 'news', 'CA', 'Canada', '360p', TVL + 'canada/city-tv-ca.png', 'https://citynewsregional.akamaized.net/hls/live/1024054/Regional_Live_9/master.m3u8', 'Vancouver news and live city coverage.'),
  add('wion', 'WION', 'news', 'IN', 'India', 'SD', TVL + 'india/wion-in.png', 'https://d7x8z4yuq42qn.cloudfront.net/index_1.m3u8', "India's global English news network."),
  add('ndtv-24x7', 'NDTV 24x7', 'news', 'IN', 'India', '360p', TVL + 'india/ndtv-24x7-in.png', 'https://ndtv24x7elemarchana.akamaized.net/hls/live/2003678/ndtv24x7/master.m3u8', 'Indian and world news from NDTV.'),
  add('i24news-english', 'i24NEWS English', 'news', 'IL', 'Israel', '240p', TVL + 'israel/i24-news-il.png', 'https://hlspackager.akamaized.net/live/DB/i24_ENGLISH/HLS/i24_ENGLISH.m3u8', 'International news with a Middle East focus.'),
  add('nhk-world-japan', 'NHK World Japan', 'news', 'JP', 'Japan', '720p', 'https://upload.wikimedia.org/wikipedia/commons/thumb/7/7b/NHK_World.svg/500px-NHK_World.svg.png', 'https://masterpl.hls.nhkworld.jp/hls/w/live/smarttv.m3u8', "Japan's English-language news and culture."),
  add('gb-news', 'GB News', 'news', 'GB', 'United Kingdom', '576p', TVL + 'united-kingdom/gb-news-uk.png', 'https://hlspackager.akamaized.net/live/DB/GB_NEWS/HLS/GB_NEWS.m3u8', 'British news, opinion and debate.'),
  add('france-24-english', 'France 24 English', 'news', 'FR', 'France', 'SD', TVL + 'france/france-24-fr.png', 'https://live.france24.com/hls/live/2037218-b/F24_EN_HI_HLS/master_5000.m3u8', 'French global news in English.'),
];

const documentary = [
  add('cnn-originals', 'CNN Originals', 'documentary', 'US', 'United States', '240p', TVL + 'united-states/cnn-us.png', 'https://amg01918-cnnus-amg01918c2-vizio-us-9192.playouts.now.amagi.tv/playlist/amg01918-cnnus-cnnoriginals-vizious/playlist.m3u8', "Documentary strands from CNN's archive."),
  add('bloomberg-originals', 'Bloomberg Originals', 'documentary', 'US', 'United States', '216p', TVL + 'united-states/bloomberg-television-us.png', 'https://e96a7526.wurl.com/master/f36d25e7e52f1ba8d7e56eb859c636563214f541/UmFrdXRlblRWLWV1X0Jsb29tYmVyZ09yaWdpbmFsc19ITFM/playlist.m3u8', 'Business documentaries and profiles.'),
  add('court-tv', 'Court TV', 'documentary', 'US', 'United States', '360p', TVL + 'united-states/court-tv-us.png', 'https://content.uplynk.com/channel/6c0bd0f94b1d4526a98676e9699a10ef.m3u8', 'Live trials and true-crime coverage.'),
];

const music = [
  add('now-70s', 'Now 70s', 'music', 'GB', 'United Kingdom', '360p', TVL + 'united-kingdom/now-70s-uk.png', 'https://lightning-now70s-samsungnz.amagi.tv/playlist.m3u8', 'Nonstop Seventies hits and videos.'),
];

const entertainment = [
  add('10-bold', '10 Bold', 'entertainment', 'AU', 'Australia', '480p', TVL + 'australia/network-10-au.png', 'https://dce3793146fef017.mediapackage.us-west-2.amazonaws.com/out/v1/55cdf73af7894775ba6de8f57482b66a/CMAF_HLS/index.m3u8', 'Australian drama, sport and entertainment.'),
  add('c31-melbourne', 'C31 Melbourne', 'entertainment', 'AU', 'Australia', '240p', TVL + 'australia/c31-au.png', 'https://d1k6kax80wecy5.cloudfront.net/RLnAKY/index.m3u8', 'Melbourne community television.'),
  add('drybar-comedy', 'Drybar Comedy', 'entertainment', 'US', 'United States', '360p', '', 'https://drybar-drybarcomedy-1-us.samsung.wurl.tv/playlist.m3u8', 'Clean stand-up sets from Dry Bar.'),
];

const kids = [
  add('abc-kids', 'ABC Kids', 'kids', 'AU', 'Australia', '288p', TVL + 'australia/abc-kids-au.png', 'https://c.mjh.nz/abc-kids.m3u8', "Australian preschool and kids' shows."),
  add('nicktoons', 'NickToons', 'kids', 'AU', 'Australia', 'SD', TVL + 'united-states/nick-toons-us.png', 'https://i.mjh.nz/.r/10-nicktoons.m3u8', "Nickelodeon's cartoon channel."),
  add('nicktoons-90s', 'NickToons 90s', 'kids', 'AU', 'Australia', 'SD', TVL + 'united-states/nick-toons-us.png', 'https://i.mjh.nz/.r/10-nicktoons-90s.m3u8', 'Classic Nineties Nick cartoons.'),
  add('nick-jr-club', 'Nick Jr. Club', 'kids', 'AU', 'Australia', 'SD', TVL + 'united-states/nick-jr-us.png', 'https://i.mjh.nz/.r/10-nick-jr.m3u8', 'Preschool favourites from Nick Jr.'),
  add('pbs-kids', 'PBS Kids', 'kids', 'US', 'United States', '234p', TVL + 'united-states/pbs-kids-dot-icon-us.png', 'https://livestream.pbskids.org/out/v1/14507d931bbe48a69287e4850e53443c/est.m3u8', 'Educational shows for young children.'),
  add('cartoon-network-asia', 'Cartoon Network Asia', 'kids', 'SG', 'Singapore', '480p', TVL + 'united-states/cartoon-network-us.png', 'https://cdn4.skygo.mn/live/disk1/Cartoon_Network/HLSv3-FTA/Cartoon_Network.m3u8', 'Animation and cartoon favourites.'),
  add('cartoonito-asia', 'Cartoonito Asia', 'kids', 'SG', 'Singapore', '480p', TVL + 'united-states/cartoonito-us.png', 'http://cdn4.skygo.mn/live/disk1/Boomerang/HLSv3-FTA/Boomerang.m3u8', 'Preschool animation from Cartoonito.'),
  add('toongoggles', 'ToonGoggles', 'kids', 'US', 'United States', '360p', '', 'https://amg01329-otterainc-toongoggles-samsungau-ad-4c.amagi.tv/playlist/amg01329-otterainc-toongoggles-samsungau/playlist.m3u8', 'On-demand cartoons for kids.'),
  add('kidsflix', 'KidsFlix', 'kids', 'US', 'United States', '360p', '', 'https://stream-us-east-1.getpublica.com/playlist.m3u8?network_id=50', 'Family films and cartoon series.'),
  add('smurf-tv', 'Smurf TV', 'kids', 'US', 'United States', '360p', '', 'https://stream.ads.ottera.tv/playlist.m3u8?network_id=4065', 'The Smurfs and friends all day.'),
  add('baby-shark-tv', 'Baby Shark TV', 'kids', 'US', 'United States', '360p', '', 'https://c0c65b821b3542c3a4dca92702f59944.mediatailor.us-east-1.amazonaws.com/v1/master/04fd913bb278d8775298c26fdca9d9841f37601f/RakutenTV-eu_BabySharkTV/playlist.m3u8', 'Baby Shark and preschool singalongs.'),
  add('ninja-kidz-tv', 'Ninja Kidz TV', 'kids', 'US', 'United States', '360p', '', 'https://d3868b4ny0rgdf.cloudfront.net/playlist.m3u8', 'Action-packed family challenges.'),
  add('super-simple-songs', 'Super Simple Songs', 'kids', 'US', 'United States', '216p', '', 'https://janson-supersimplesongs-1-us.roku.wurl.tv/playlist.m3u8', 'Nursery songs and animation.'),
  add('camp-spoopy', 'Camp Spoopy', 'kids', 'US', 'United States', '360p', '', 'https://stream.ads.ottera.tv/playlist.m3u8?network_id=269', "Spooky cartoons for older kids."),
  add('skwad-play', 'Skwad Play', 'kids', 'US', 'United States', '360p', '', 'https://stream-us-east-1.getpublica.com/playlist.m3u8?network_id=71', 'Cartoons, gaming and family fun.'),
  add('giggle-mug', 'Giggle Mug', 'kids', 'US', 'United States', '432p', '', 'https://tvsen3.aynaott.com/uYpFg3RV/index.m3u8', "Silly cartoons and kids' comedy."),
  add('lego-channel', 'LEGO Channel', 'kids', 'US', 'United States', '216p', '', 'https://dltiqboxjw21d.cloudfront.net/index.m3u8', 'LEGO builds, stories and animation.'),
  add('tvs-hi-tops', 'TVS Hi Tops', 'kids', 'US', 'United States', '484p', '', 'https://rpn.bozztv.com/gusa/gusa-hitops/index.m3u8', "Classic kids' cartoons."),
  add('mbc-3', 'MBC 3', 'kids', 'US', 'United States', '288p', 'https://upload.wikimedia.org/wikipedia/commons/thumb/b/b0/MBC_3_Logo.svg/500px-MBC_3_Logo.svg.png', 'https://shd-gcp-live.edgenextcdn.net/live/bitmovin-mbc-3-usa/5d58265a862a476dc7f97694addb5ded/index.m3u8', "Arabic kids' channel with cartoons."),
  add('knowledge-network', 'Knowledge Network', 'kids', 'CA', 'Canada', '360p', TVL + 'canada/knowledge-network-ca.png', 'https://d1wal6k3d7ssin.cloudfront.net/out/v1/ea91db0906c847a4931b46a9ec36e77b/index.m3u8', "Canadian learning and kids' programming."),
  add('brat-tv', 'Brat TV', 'kids', 'US', 'United States', '240p', '', 'https://streams2.sofast.tv/v1/master/611d79b11b77e2f571934fd80ca1413453772ac7/04072b68-dc6a-4d5e-98af-f356ba8d5063/playlist.m3u8', 'Teen drama and digital-first series.'),
];

const movies = [
  add('30a-tv-classic-movies', '30A TV Classic Movies', 'movies', 'US', 'United States', '720p', '', 'https://30a-tv.com/feeds/pzaz/30atvmovies.m3u8', 'Classic films from the 30A library.'),
  add('amc-thrillers', 'AMC Thrillers', 'movies', 'US', 'United States', '216p', TVL + 'united-states/amc-us.png', 'https://amc-rushbyamc-1-us.vizio.wurl.tv/playlist.m3u8', 'Suspense and thriller movies.'),
  add('axn-crime', 'AXN Crime', 'movies', 'US', 'United States', 'SD', '', 'http://88.212.7.14/live/viasat_film/index.m3u8', 'Crime dramas and action films.'),
  add('classic-cinema', 'Classic Cinema', 'movies', 'US', 'United States', '240p', '', 'https://rpn.bozztv.com/gusa/gusa-classiccinema/index.m3u8', 'Vintage movies from the golden age.'),
  add('movies-network-us', 'Movies!', 'movies', 'US', 'United States', '480p', TVL + 'united-states/movies-us.png', 'https://2-fss-2.streamhoster.com/pl_120/206858-4412962-1/playlist.m3u8', 'Cult films and fan favourites.'),
  add('moviesphere-gold', 'MovieSphere Gold', 'movies', 'US', 'United States', '240p', TVL + 'united-states/movie-sphere-gold-us.png', 'https://cdn-uw2-prod.tsv2.amagi.tv/linear/amg01438-ewscrippscompan-ionmystery-tablo/playlist.m3u8', 'Premium Lionsgate movie titles.'),
  add('sony-movies', 'Sony Movies', 'movies', 'US', 'United States', '720p', TVL + 'united-states/sony-movies-us.png', 'https://a-cdn.klowdtv.com/live1/smc_720p/playlist.m3u8', "Feature films from Sony's library."),
  add('warner-tv-asia', 'Warner TV Asia', 'movies', 'SG', 'Singapore', '480p', '', 'https://cdn4.skygo.mn/live/disk1/Warner/HLSv3-FTA/Warner.m3u8', 'Warner Bros. series and movies.'),
  add('tvs-drive-in-movie', 'TVS Drive In Movie', 'movies', 'US', 'United States', '360p', '', 'https://rpn.bozztv.com/gusa/gusa-tvsdriveinmovie/index.m3u8', 'Drive-in classics and B movies.'),
  add('hallmark-mystery', 'Hallmark Mystery', 'movies', 'US', 'United States', '720p', TVL + 'united-states/hallmark-mystery-us.png', 'http://41.205.93.154/HALLMARK/index.m3u8', 'Cozy mystery movies and series.'),
  add('american-horrors', 'American Horrors', 'movies', 'US', 'United States', '720p', '', 'http://107.167.7.162:8081/playlist/amhor/playlist.m3u8', 'Independent horror films.'),
  add('cinemax-hits', 'Cinemax Hits', 'movies', 'US', 'United States', '720p', TVL + 'united-states/cinemax-hits-us.png', 'http://23.237.104.106:8080/USA_MOREMAX/index.m3u8', 'Action and blockbuster movies.'),
];

const additions = [...uganda, ...news, ...documentary, ...music, ...entertainment, ...kids, ...movies];
const existingIds = new Set(existing.map(c => c.id));
const existingNames = new Set(existing.map(c => c.name.toLowerCase()));
const fresh = [];
for (const c of additions) {
  if (existingIds.has(c.id)) { console.log('SKIP duplicate id', c.id); continue; }
  if (existingNames.has(c.name.toLowerCase())) { console.log('SKIP duplicate name', c.name); continue; }
  c.host = new URL(c.url).hostname;
  fresh.push(c);
}
const merged = [...existing, ...fresh];
fs.writeFileSync(file, JSON.stringify(merged, null, 2));
fs.writeFileSync(root + '/new-channels.json', JSON.stringify(fresh, null, 2));
console.log('added', fresh.length, 'total', merged.length);
