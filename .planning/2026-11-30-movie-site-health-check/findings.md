# Findings: movie-site comprehensive health check

Scope: ONLY F:\sakib\movie-site. Read key files. No code modified. Analysis + plan only.

## Key files read (Step 1)
- backend/server.js
- backend/addon-manager.js
- My-Movie-House-frontend/src/components/VideoPlayer.jsx
- My-Movie-House-frontend/src/pages/Detail.jsx
- My-Movie-House-frontend/src/api.js

## Architecture (current)
- Frontend React + Vite. Detail.jsx fetches meta (api.getMeta), episodes (api.getSeasonEpisodes -> GET /api/meta/series/:id/season/:n), streams (api.getStreamsLive -> SSE GET /api/streams/:type/:id/live, fallback api.getStreams). VideoPlayer.jsx does HLS (hls.js) or direct <video>, optional server ffmpeg transcode.
- Backend Express server.js + AddonManager (addon-manager.js). Addons = Stremio-style manifests. DEFAULT_ADDONS. Streams from addon /stream/:type/:id.json + CloudStream + MovieBox + BDIX + providers. ffmpeg/ffprobe transcode.
- api.js memoryCache (no TTL) + addon caches.

## Audit results (Step 2)

### 1) Video player volume bug (VideoPlayer.jsx)
- Stream-init useEffect at ~line 746 ends "}, [effectiveUrl, isEmbed, handleVideoError, showOsd]);" (line 1025). volume NOT in dep array.
- handleVideoError useCallback line 635 deps [directUrl, stream, effectiveUrl, allStreams, currentAudioTrack, showOsd, handleSwitchServer, requestHlsTranscode, killCurrentTranscodeJob] - no volume.
- handleSwitchServer line 468 [onSelectStream, showOsd, killCurrentTranscodeJob]. requestHlsTranscode line 497 [showOsd]. isStreamCorsSafe [directUrl, stream?.url, effectiveUrl].
- Volume applied in SEPARATE effect line 1133 "}, [volume, isMuted, isStreamCorsSafe]);" (line 1156); uses volumeRef. init effect applies via volumeRef (lines 739-743, 763-765). Comment line 739 "Keep volume/mute refs in sync so stream init never re-runs on volume changes".
- adjustVolume lines 1359-1365. Keyboard effect re-attaches listener on volume change: "}, [playbackRate, volume, isMuted, showControlPanel, showServerMenu, showColorPopover, onClose]);" (line ~1832) - re-attach only, NOT player re-init.
- CONCLUSION: changing volume does NOT re-initialize the player in current code. No volume in stream-init deps; callbacks feeding it don't depend on volume. NOT reproducible. (Latent risk only via handleVideoError identity when directUrl/allStreams/currentAudioTrack change.) Recommend regression test.

### 2) HEVC / MKV playback + AC3 audio (server.js, addon-manager.js, VideoPlayer.jsx)
- Transcode route EXISTS. GET /api/transcode/stream (server.js line 1116): probeSource (ffprobe), isH264Codec -> -c:v copy else libx264 ultrafast yuv420p; audio -> -c:a aac (+ac surround 6 / -b:a 384k|192k); comment "convert non-safe codecs (EAC3, AC3, DTS, TrueHD) to AAC"; maps selected audio track; -movflags frag_keyframe+empty_moov+default_base_moof; SSRF checks; MAX_CONCURRENT_TRANSCODES=6; 503.
- Background HLS transcoder (server.js line 1293+): POST /transcode + /api/transcode + /api/transcode/hls (lines 1618-1620 transcodeHlsHandler); GET /api/transcode/status/:jobId; DELETE /api/transcode/job/:jobId; static /api/transcode/hls|/transcode/hls|/out; libx264 or h264_qsv (hasQsvEncoder); AAC; HLS_MAX_HEIGHT=720; one-at-a-time; readiness >=2 segments; failed job TTL 2min; auto-delete expired 3h (TRANSCODE_CACHE_HOURS).
- GET /api/media/probe (line ~1024): probeSource; isHevc (hevc/h265/hev1/hvc1); videoSafe=!isHevc; isMkv (matroska); audioTracks safe list [aac,mp3,opus,vorbis,flac]; duration.
- Frontend VideoPlayer: DIRECT PLAY FIRST; requestHlsTranscode POST /api/transcode then /transcode; polls /api/transcode/status; onDirectError/no-canplay-7s/black-screen(videoWidth=0|decodedFrames=0)/HLS error -> requestHlsTranscode; canBrowserPlayHevc Windows=false; isFastH264Stream rejects hevc|h265|x265|10bit|hdr + .mkv; backend isDirectPlayable marks .mkv NOT direct.
- BUT backend addon-manager isDirectPlayable (~line 150): .mp4/.m3u8/... = direct; does NOT inspect AUDIO CODEC. AC3/EAC3/DTS-in-MP4 -> direct-playable -> browser no audio; relies on fallback. MKV not direct.
- CRITICAL ENVIRONMENT GAP: server spawn('ffmpeg'...)/spawn('ffprobe'...); probeSource proc.on('error'); ffmpeg.on('error'); hasQsvEncoder catch. ffmpeg & ffprobe NOT on PATH on this machine (not recognized; no ffmpeg.exe in project; not via ffmpeg-static). aacfix contains aac-fix.user.js + proxy.js, NOT ffmpeg. Transcode would fail (ffmpeg spawn failed / Transcode failed / probe empty).
- CONCLUSION: transcode for AC3 audio + HEVC/MKV video EXISTS in code, but requires ffmpeg + ffprobe binaries on PATH; absent here. Direct play of AC3-in-safe-container not prevented by isDirectPlayable. Black screen/no audio persists without ffmpeg.

### 3) Addon issues (addon-manager.js, server.js, api.js)
- DEFAULT_ADDONS (line 31): tmdb-builtin (builtin:true), cinemeta (builtin:true), sootio, hdhub4u, penguplay, cinefreak, webstreamrmbg. NON-tmdb/cinemeta defaults are NOT builtin.
- remove(id) line ~483 "if (!addon || addon.builtin) return false;". tmdb-builtin/cinemeta cannot be removed. sootio/hdhub4u/penguplay/cinefreak/webstreamrmbg CAN be removed + _persist.
- constructor line ~375: if saved.addons -> base = DEFAULT_ADDONS.map(keep saved enabled : {...d}); custom=saved.filter(!defaultIds); this.addons=[...base,...custom]. A DEFAULT_ADDON missing from saved is RE-ADDED. Deleted (non-builtin) DEFAULT_ADDONS come back after server restart.
- Frontend api.removeAddon also pushes id to localStorage mmh_removed_addons + DELETE; api.getAddons filters removedIds + applies mmh_toggled_addons; api.refreshAddons clears memoryCache + POST /api/addons/refresh; backend re-adds; frontend still filters localStorage. Clearing localStorage or refreshing exposes backend re-added defaults.
- add() line ~467: randomUUID; name from input/manifest/hostname; enabled; builtin:false; manifestCache.set; clearCaches; _persist. server POST /api/addons validates http(s)+manifest.json, getManifest, Invalid Stremio addon manifest, add().
- New addon sources: getStreamsLive -> manifest.baseUrl; addonSupportsStream(manifest,type,streamId) checks resources stream + types + idPrefixes; GET baseUrl/stream/<type>/<streamId>.json; filters torrents/donate; proxyHeaders -> /api/proxy/stream; clearCaches after add.
- getManifest: tmdb-builtin; manifestCache MANIFEST_TTL=6h; fetchWithTimeout 4500; validate resources[]; enrich baseUrl; stale-on-error; throws otherwise.

### 4) Series / Movie mix-up (Detail.jsx, api.js, server.js, addon-manager.js)
- Detail type from useParams; meta.type; activeEpisode {season,episode,name}.
- Series checks: meta.type==='series'||type==='series'||meta.seasons; sources shown if type==='movie'||meta?.type==='movie'||activeEpisode; series needs activeEpisode. getSeasonEpisodes only when series.
- api.getMeta(type,id); api.getStreamsLive(type,...); api.getStreams(type,id); api.getSubtitles(type,id); api.getSeasonEpisodes(id,season) -> /api/meta/series/... (series hardcoded).
- streamTargetId = activeEpisode ? <id>:<activeEpisode.season>:<activeEpisode.episode> : id. activeEpisode.season=ep.seasonNumber||selectedSeason; episode=ep.episodeNumber. ep.id (Stremio episode id) IGNORED. id = route id, NOT meta.id / meta.imdb_id.
- Episode click -> setActiveEpisode + clear streams + effect re-runs (deps [type,id,activeEpisode,meta?.type]) -> getStreamsLive(type, streamTargetId).
- api.getStreamsLive(type, ...) uses ROUTE type, not meta.type. (gated for series, but type used in /stream/:type and addonSupportsStream and getMeta.)
- Backend getStreamsLive(type,id): streamId; seasonNum/episodeNum. :S:E parsed ONLY when streamId.startsWith('tmdb:') (parts.length>=4; parts[1]=baseTmdb; parts[2]=season; parts[3]=episode). tmdb:X:S:E -> resolveImdbId -> streamId=<imdb>:<S>:<E>. tt...:S:E startsWith('tt') -> kept.
- BUG: if !streamId.startsWith('tt'), resolvedImdb=meta.imdb_id||meta.imdbId, then streamId = (seasonNum&&episodeNum) ? resolvedImdb:S:E : resolvedImdb. seasonNum/episodeNum null unless tmdb:. So for numeric (TMDB) ids, 123:S:E, cs:, mb:, dr: etc, resolvedImdb overwrites streamId and DROPS :S:E. Then GET /stream/series/<imdb>.json instead of /stream/series/<imdb>:S:E.json. Episode sources can be series-wide/wrong.
- cloudstreamPromise season/episode: parses tmdb: parts>=4, tt parts>=3, /^d+$/. 123:S:E numeric fails /^d+$/ on full string -> season=1,episode=1. baseTmdb numeric /^d+$/.test(streamId) fails on 123:S:E.
- baseMetaId = tmdb?tmdb:X : split(':')[0]. getMeta(type, baseMetaId).
- type==='movie' stream-size filter; series not.
- getStreams = getStreamsLive. getSeasonEpisodes server filters season videos + TMDB + fallback search; episode.id constructed but frontend ignores.
- getCustomStreams(type,id). getMeta. getCustomMeta. getProviderStreams({type,id,...}). cloudstreamManager.getStreams(meta.name,...,type,{id,tmdbId,imdbId,season,episode}).
- CONCLUSION: Series episode clicks DO re-request with id:S:E, BUT correctness depends on id form. tt.../tmdb:... ids preserve :S:E; numeric/other ids lose :S:E (imdb overwrite) and cloudstream resets season=1 episode=1. ep.id ignored; type route not meta.type. Not a total movie/series swap for tt/tmdb series, but episode mis-fetch risk + series/movie type mismatch.

### 5) Caching (api.js, addon-manager.js, server.js)
- api memoryCache = new Map(). request shouldCache = GET && !path.includes('/api/streams') && !path.includes('/live') && !path.includes('/health'). caches data; NO TTL/expiry. memoryCache.clear() on addAddon/removeAddon/toggleAddon/saveConfig/refreshAddons/cloudstream/iptv/etc. Streams NOT cached. No expiry.
- getSeasonEpisodes/getMeta/getSimilar/getCatalog/getPersonCredits cached indefinitely.
- addon manifestCache MANIFEST_TTL=6h; stale-on-error; clearCaches() clears manifest+catalog+allCatalogs; remove manifestCache.delete; add/toggle clear; refreshAddons clear.
- catalogCache 5min (300000). allCatalogsCache 5min.
- customMetaCache NO TTL; persisted custom-meta-cache.json; clearCaches() does NOT clear customMetaCache.
- _healthCache 60s.
- server ffprobeCache FFPROBE_TTL=10min. HLS HLS_FAILED_TTL_MS=2min; TRANSCODE_CACHE_HOURS=3h cleanup.
- CONCLUSION: api memoryCache + customMetaCache don't expire; others have TTLs.

## Step 3 note
Created planning artifacts in F:\sakib\movie-site\.planning\2026-11-30-movie-site-health-check. No source code modified. No code to be written; plan only.
