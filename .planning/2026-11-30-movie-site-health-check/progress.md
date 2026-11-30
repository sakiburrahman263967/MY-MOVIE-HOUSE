# Progress Log

## Session: 2026-11-30

### Actions Taken
- Invoked planning-with-files skill.
- session.move to F:\sakib\movie-site (focus only movie-site).
- pwf_init name=movie-site-health-check -> .planning\2026-11-30-movie-site-health-check (legacy).
- Read backend/server.js, backend/addon-manager.js, VideoPlayer.jsx, Detail.jsx, api.js (key files only).
- Audited 5 issues; checked transcode routes; checked DEFAULT_ADDONS/remove/add; checked series/movie + episode id; checked caches.
- Verified ffmpeg/ffprobe NOT on PATH (not recognized; no ffmpeg.exe in project).
- Wrote findings.md + task_plan.md. No source code modified. No code written.

### Test Results
| Test | Expected | Actual | Status |
|------|----------|--------|--------|
| ffmpeg -version | present | not recognized | FAIL (env) |
| ffprobe -version | present | not recognized | FAIL (env) |
| read key files | readable | read | OK |

### Errors
| Error | Resolution |
|-------|------------|
| none | - |

### Continued session (user: 'okay', continue previous work; browse set up; no code)
- Browse 0.1.5 installed; Chrome connected (browse status: connected). Constraint unchanged: only F:\sakib\movie-site; no source code modified.
- Phase 2 marked complete (user approved scope). Phase 3 remains pending; no code written.

### Phase 3 (user approved; code written)
- Task 1: npm install ffmpeg-static@5.3.0 + ffprobe-static (backend); ESM createRequire; FFMPEG_PATH/FFPROBE_PATH (env override; bundled binary; NOT system PATH); swapped spawn('ffmpeg'/'ffprobe') + execFileSync. isDirectPlayable returns false on unsafe audio (AC3/EAC3/DTS...) even inside MP4; added hasUnsafeAudioCodec.
- Task 2: constructor saved state single source; no DEFAULT_ADDONS re-merge; deleted addons don't return on restart (builtin still protected in remove()).
- Task 3: Detail.jsx episode click stores ep.id; streamTargetId prefers raw episode id; only append :S:E for tt/tmdb ids; don't force :S:E for cs:/mb:/numeric; VideoPlayer id matches.
- Task 4: api.js memoryCache 5-min TTL {data,ts} + evict; streams/live/health excluded; clearCaches() also clears customMetaCache.
- Verified: node --check server.js OK; node --check addon-manager.js OK; frontend npm run build OK; git diff --stat shown. Stopped. Did NOT do Phase 3B.

### Phase 3B (Frontend Player UX + Fallback)
- Task 1: failedStreamUrlsRef=useRef(new Set()); failed URLs added; next-source skips them; no %-length/infinite; stops + clear error + Retry (handleRetryPlayback clears sets/counters); removed old max-3-only.
- Task 2: embed iframe absolute inset-0 w/h 100%; custom controls hidden when isEmbed (existing !isEmbed + MKV !isEmbed); top bar keeps Close + Fullscreen; Embed badge in source lists.
- Task 3: sort Direct(MP4/HLS) first, Embed last, checked first; removed slice(0,24)/slice(0,60); show first 10 + Show more; badges Embed/Direct/Live/Checked (Detail.jsx + StreamModal.jsx).
- Task 4: needsTranscode + requestTranscodeStream -> /api/transcode/stream; auto + manual Fix Audio/Video; spinner Converting Audio/Video for browser...; rescue uses /api/transcode/stream; existing HLS kept.
- Task 5: hasProvidedStreams; only fetch standalone in VideoPlayer when no provided streams; Detail/StreamModal fetch + pass props.
- Backend unchanged this phase; cloudstream-manager.js untouched.
- Verified: frontend npm run build OK; node --check server.js/addon-manager.js OK (backend unchanged); git diff --stat shown. Stopped. Did NOT do Phase 3C.

### Phase 3C (Performance & Caching)
- Task 1 SWR: Home reads/writes localStorage 'mmh_home_catalogs' {ts}; renders cached instantly (no spinner); background refresh + silent update; ContentRow reads/writes 'mmh_row_<addonId>:<type>:<id>' first ~20 + ts; skeleton aspect-[2/3] only when no cache. api.js getHome added.
- Task 2 Lazy: no blocking on api.getCatalogs; TMDB rows first (isTmdbCat); ContentRow IntersectionObserver (rootMargin 400px) for lazy non-TMDB rows; TMDB isPriority.
- Task 3 /api/home: GET returns catalogs + rows(first ~20) in one response; TMDB first; stale fallback; backend getAllCatalogs remote manifest timeout ~2000ms + stale-on-error + allCatalogsCache 5m stale-while-revalidate background refresh (_rebuildAllCatalogs).
- Task 4 headers: Cache-Control public, s-maxage=300, stale-while-revalidate=3600 on /api/catalogs + /api/catalog/* + /api/home; no-store on /api/streams + /api/streams/live + /api/addons + /api/config.
- Task 5 images: MovieCard + Detail poster loading=lazy decoding=async width/height aspect-ratio; Home hero fetchPriority=high; index.html preconnect image.tmdb.org (+/t/p) + www.themoviedb.org.
- Backend scrapers untouched; cloudstream-manager.js untouched.
- Verified: node --check server.js/addon-manager.js OK; frontend npm run build OK; git diff --stat shown. Stopped. Final review next.
