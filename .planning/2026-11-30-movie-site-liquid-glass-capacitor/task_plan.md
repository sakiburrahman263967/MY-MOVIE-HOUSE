# Task Plan: iOS Liquid Glass Neumorphism + Capacitor Android APK + GitHub Actions

## Goal
Convert My-Movie-House-frontend to an "iOS-style Liquid Glass Neumorphism" (Apple Vision Pro) theme AND package it as an Android 13+ APK via Capacitor (no web hosting; backend on VPS) AND add GitHub Actions to auto-build the APK. This is a PLAN ONLY; no code written until user confirms.

## Next Step
Await user confirmation. On confirm, execute PHASE 1 (UI), then PHASE 2 (Capacitor), then PHASE 3 (GitHub Actions + commit/push). Do not write code before confirmation.

## Current Phase
Phase 1

## Constraints
- Focus only F:\sakib\movie-site\My-Movie-House-frontend (project root for Capacitor + workflow targets; GitHub workflow at repo root F:\sakib\movie-site\.github).
- Backend NOT changed; backend hosted on VPS. Frontend not web-hosted; packaged as APK. VITE_API_URL=https://api.yourdomain.com (user will change to real backend).
- React 18 + Vite 5 + Tailwind 3.4. CSS at src/styles/index.css (not src/index.css). main.jsx uses HashRouter (good for Capacitor file://). 
- Do not break existing behavior. Keep build passing.

## Current UI structure (read My-Movie-House-frontend/src)
- main.jsx: HashRouter; imports src/styles/index.css. App.jsx: SplashScreen; spatial-room; spatial-window; Navbar; Footer; spatial-grab-handle; routes. 
- src/components: ContentRow, Footer, MovieCard, Navbar, StreamingPlatforms, StreamModal, VideoPlayer. src/pages: Detail, Home, LiveTv, Search, Settings. src/styles/index.css. src/api.js (API_BASE=VITE_API_BASE_URL||VITE_API_URL||''). 
- Existing styling: Tailwind + custom @layer components (spatial-card, spatial-window, spatial-bar, spatial-pill, spatial-input, btn-spatial-blue, btn-glass, glass*, chip, spatial-room gradient #080c16->#0b1020->#0a0d18, spatial-grab-handle). Navbar bg-[#0f1422]/70 backdrop-blur-2xl rounded-full pills; MovieCard spatial-card rounded-2xl aspect-[2/3]; classes bg-white/5 backdrop-blur-xl border-white/10 rounded-3xl. 
- Note: current CSS comments say "NO backdrop-filter" for performance; PHASE 1 will re-enable backdrop-filter (backdrop-blur-xl) for Liquid Glass on Android 13.

## Phases

### Phase 1: Liquid Glass Neumorphism UI theme
- [ ] 1.1 Global: in src/styles/index.css add deep blurred gradient background (fixed spatial-room; replace flat #080c16/#0b1020/#0a0d18 with multi-stop deep gradient + subtle radial accents); remove any old background images (Star Wars etc.); clean spatial look. 
- [ ] 1.2 Add Liquid Glass + Neumorphism utility classes/@layer: bg-white/5; backdrop-blur-xl; border border-white/10; shadow-[inset_0_1px_1px_rgba(255,255,255,0.2),0_8px_32px_rgba(0,0,0,0.5)]; rounded-3xl; iOS media-control styling. (Alias onto spatial-* and glass-* for compatibility.) 
- [ ] 1.3 Buttons: pill-shaped rounded-full; glassy gradient; glowing hover states. 
- [ ] 1.4 MovieCard.jsx: Liquid Glass + Neumorphism (keep aspect 2/3, lazy/async, progress; glassy hover; remove old solid bg #101524; pill chip). 
- [ ] 1.5 Home.jsx: apply glass/neumorphic sections/rows; hero; category pills; remove old background images; spatial. 
- [ ] 1.6 Navbar.jsx: translucent blurred sticky bar; rounded-full pills; glass search; glowing active; remove old bg. 
- [ ] 1.7 Detail.jsx: glass panels; backdrop/poster; buttons rounded-full; keep layout + behavior. 
- [ ] 1.8 VideoPlayer.jsx: modern iOS media controls (glassy rounded-full bar, blurred pills, play/seek/volume/fullscreen, existing controls + logic preserved). 
- [ ] 1.9 Verify npm run build passes. 
- **Status:** in_progress

### Phase 2: Capacitor Android setup (Android 13+)
- [ ] 2.1 cd My-Movie-House-frontend; npm install @capacitor/core @capacitor/cli @capacitor/android. 
- [ ] 2.2 Create .env.production: VITE_API_URL=https://api.yourdomain.com (user changes to real backend). Ensure API_BASE picks VITE_API_URL; no web hosting. 
- [ ] 2.3 npm run build. 
- [ ] 2.4 npx cap init "My Movie House" "com.sakib.mymoviehouse" --web-dir=dist. 
- [ ] 2.5 npx cap add android. 
- [ ] 2.6 android/app/src/main/AndroidManifest.xml: <uses-permission android:name="android.permission.INTERNET"/>; android:usesCleartextTraffic="true" (local FTP/Emby IPs). 
- [ ] 2.7 android/variables.gradle (or app/build.gradle): compileSdkVersion 33; targetSdkVersion 33 (Android 13). 
- [ ] 2.8 Keep HashRouter. cap sync android; local APK build (./gradlew assembleDebug) optional check. 
- [ ] 2.9 Verify npm run build + cap sync. 
- **Status:** pending

### Phase 3: GitHub Actions APK build + commit/push
- [ ] 3.1 Create repo-root .github/workflows/build-apk.yml. 
- [ ] 3.2 Trigger on push to main. 
- [ ] 3.3 checkout; setup-node 20; setup-java JDK 17. 
- [ ] 3.4 cd My-Movie-House-frontend && npm install && npm run build. 
- [ ] 3.5 npx cap sync android. 
- [ ] 3.6 cd android && chmod +x gradlew && ./gradlew assembleDebug. 
- [ ] 3.7 upload-artifact android/app/build/outputs/apk/debug/app-debug.apk. 
- [ ] 3.8 git add . && git commit && push to GitHub main so Action runs. 
- **Status:** pending

### Phase 4: Verification
- [ ] npm run build; node checks n/a frontend; confirm Android project generated; workflow YAML valid; artifacts path. 
- **Status:** pending

### Phase 5: Delivery
- [ ] Summarize changes; remind user to replace VITE_API_URL with real VPS backend + GitHub secrets if needed. 
- **Status:** pending

## Notes
- No code written yet. Awaiting confirmation.
