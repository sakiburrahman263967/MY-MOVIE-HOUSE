# Task Plan: movie-site comprehensive health check

## Goal
Produce a verified health-check report and a step-by-step remediation plan for movie-site covering (1) volume re-init, (2) HEVC/MKV + AC3 playback, (3) addon DEFAULT_ADDONS + new-addon sources, (4) series/movie + episode source correctness, (5) caching expiry. No code changes in this phase.

## Next Step
Phase 3 user-approved + code writing enabled. ffmpeg/ffprobe via ffmpeg-static + ffprobe-static npm (not PATH). Addon reset = saved state single source; do not re-merge DEFAULT_ADDONS. Implementing Tasks 1-4. Stop after `node --check` + frontend build + git diff --stat. Do NOT do Phase 3B yet.

## Current Phase
Phase 3

## Phases

### Phase 1: Requirements & Discovery
- [x] Understand user intent (health check movie-site only; 5 known issues; analyze+plan, no code)
- [x] Identify constraints (focus F:\sakib\movie-site; do not read/modify outside; use planning skill; list errors first; no code)
- [x] Read backend/server.js, backend/addon-manager.js, VideoPlayer.jsx, Detail.jsx, api.js
- [x] Audit issue 1 volume re-init (useEffect deps)
- [x] Audit issue 2 HEVC/MKV + AC3 ffmpeg transcode route
- [x] Audit issue 3 DEFAULT_ADDONS load/delete + new addon sources
- [x] Audit issue 4 series vs movie + episode source correctness
- [x] Audit issue 5 api.memoryCache + addon manifest cache expiry
- [x] Check ffmpeg/ffprobe availability
- [x] Document in findings.md
- **Status:** complete

### Phase 2: Planning & Structure
- [x] Define approach (evidence-based; no code; remediation phases)
- [x] Create project structure (planning artifacts under .planning)
- [x] List errors first, then plan
- [x] Review plan with user; confirm scope before any code (user: 'okay', continue previous work; no code yet)
- **Status:** complete

### Phase 3: Implementation
- [ ] 3A Issue 1: guarantee no stream re-init on volume change (add regression test; keep [effectiveUrl,isEmbed,handleVideoError,showOsd]; stable callbacks; separate volume effect). NOTE currently not reproducible.
- [ ] 3B Issue 2: ensure ffmpeg + ffprobe on PATH (or bundle ffmpeg-static + PATH resolution; surface clear error); verify AC3/EAC3/DTS->AAC + HEVC/MKV->H.264 transcode + /api/transcode/stream + HLS; prevent AC3-in-safe-container direct-play (probe audio); fallback already exists.
- [ ] 3C Issue 3: decide default-addon reset semantics; re-apply removed set; mark non-builtin defaults builtin OR filter removed ids; don't re-add deleted defaults in constructor; clear frontend mmh_removed_addons on backend re-add; verify new-addon manifest + source fetch + clearCaches.
- [ ] 3D Issue 4: normalize type (route vs meta.type); use ep.id for episode sources; pass correct type=series; preserve :S:E for ALL id forms; extract season/episode for numeric ids too; don't overwrite streamId dropping :S:E; cloudstream season/episode parse; verify episode click fetches correct episode sources.
- [ ] 3E Issue 5: add TTL/expiry to api.memoryCache + clear on relevant mutations; add TTL to customMetaCache; clear customMeta in clearCaches; keep streams uncached; keep manifest 6h/catalog 5m/allCatalogs 5m/health 60s/ffprobe 10m.
- [ ] Write to files before executing (planning skill)
- **Status:** in_progress

### Phase 4: Testing & Verification
- [ ] Unit tests: volume no re-init; transcode args AC3/EAC3/DTS->AAC + HEVC->libx264; default-addon not re-added; episode id :S:E; cache TTL.
- [ ] Verify ffmpeg/ffprobe present; sample transcode AC3 MKV + HEVC; probe.
- [ ] Verify no regressions in Detail series/movie; episode sources.
- [ ] Document test results in progress.md
- **Status:** pending

### Phase 5: Delivery
- [ ] Review outputs
- [ ] Deliver to user
- **Status:** pending

## Decisions Made
| Decision | Rationale |
|----------|-----------|
| Scope only F:\sakib\movie-site | user constraint |
| No code yet | user: analyze and plan only |
| Issue 1 not reproducible | stream-init deps exclude volume; separate volume effect; volumeRef |
| Transcode exists but needs ffmpeg/ffprobe | server spawn('ffmpeg'/'ffprobe'); not found on this machine |
| isDirectPlayable ignores audio codec | AC3-in-MP4 direct-plays then no audio; fallback needed |
| Non-builtin DEFAULT_ADDONS re-added | constructor re-merges DEFAULT_ADDONS; remove blocks only builtin |
| :S:E lost for non-tt/non-tmdb ids | only tmdb: parses parts; !startsWith('tt') overwrites resolvedImdb |
| type route used not meta.type | api.getStreamsLive(type,...) |
| api.memoryCache + customMetaCache no TTL | only mutation clears |
| planning-with-files legacy mode | pwf_init default |

## Errors Encountered
| Error | Attempt | Resolution |
|-------|---------|------------|
| none during analysis | - | read-only audit |
