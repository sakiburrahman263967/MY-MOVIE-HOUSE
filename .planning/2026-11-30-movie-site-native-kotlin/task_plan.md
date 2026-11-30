# Task Plan: Native Kotlin Android App (NOT Capacitor, NOT React)

## Cancelled
- DISCARD previous plan "movie-site-liquid-glass-capacitor" (Capacitor + React APK). No Capacitor. No React. No web hosting. Previous Capacitor plan not executed; no Capacitor code written.

## Goal
Build a completely NATIVE Android app in Kotlin under a new root folder android-native. Kotlin + Jetpack Compose + MVVM. Apple Vision Pro Liquid Glass Neumorphism. Native video via AndroidX Media3 (ExoPlayer) with FFmpeg extension or VLC for AC3/DTS + HEVC/MKV (no server transcoding). Networking Retrofit/OkHttp to the user Stremio-addon backend (API URL provided later). GitHub Actions builds the APK. PLAN ONLY; no code until user confirms.

## Next Step
Await user confirmation. On confirm, Step 1 create android-native, Step 2 initialize a standard Kotlin Android project inside it, then implement UI/ExoPlayer/API per this plan, then GitHub Actions. Do not write code before confirmation.

## Current Phase
Phase 1

## 1. Architecture: Kotlin + Jetpack Compose + MVVM
- android-native/ new root folder; standard Kotlin Android project: settings.gradle.kts, root build.gradle.kts, app module, gradle, gradlew, app/src/main/AndroidManifest.xml, app/src/main/java/com.sakib.mymoviehouse, app/src/main/res.
- app/build.gradle.kts: namespace; minSdk 26; compileSdk 34; targetSdk 34 (Android 13+); Kotlin + Compose; com.android.application.
- MVVM: ViewModel (androidx.lifecycle.ViewModel + MutableStateFlow/StateFlow exposed as collectAsState); Repository layer over networking; Composable Screens; Navigation-Compose NavHost; UiState sealed (Loading/Success/Error). Single-activity.
- Structure: ui/ (screens, components, theme), viewmodel/, data/repository/, data/remote/ (Retrofit API + DTOs), data/model/, player/.

## 2. UI Theme: Apple Vision Pro Liquid Glass Neumorphism
- Compose theme LiquidGlassTheme; deep blurred gradient background; glass cards (clip rounded 24dp, translucent white alpha 0.05, border white alpha 0.10, top highlight white alpha 0.2, inset + 8dp shadow); blurred backgrounds (RenderEffect blur API 31+ / Modifier.blur / graphicsLayer blurred backdrop); pill buttons rounded 50, glassy gradient + glowing press; rounded 24dp. Apply to top bar, PosterCard, Detail, VideoPlayer, Home. Keep readable.

## 3. Video Player: AndroidX Media3 (ExoPlayer)
- androidx.media3 media3-exoplayer, media3-ui, media3-common, media3-datasource, media3-extractor, media3-decoder; PlayerView or Compose AndroidView.
- Native audio/video WITHOUT server transcoding: add FFmpeg extension (media3-exoplayer-ffmpeg / media3-decoder-ffmpeg, or extensions/ffmpeg; DefaultRenderersFactory EXTENSION_RENDERER_MODE_ON) OR VLC integration (libvlc / org.videolan.android:libvlc-all, VlcPlayer) to support AC3/EAC3/DTS/DTS-HD/TrueHD audio + HEVC/H.265 + MKV. Media3 handles H.264/AAC MP4/HLS; FFmpeg/VLC extension covers the rest.
- DefaultHttpDataSource with custom headers (Emby X-Emby-Token, Authorization, api_key, X-Emby-*, User-Agent, Referer); HLS .m3u8; MediaItem.fromUri. Pass stream url + headers (proxyHeaders) to player; proxied /api/proxy/stream supported.
- iOS-style Media3 controls + custom glass pills; no server transcode dependency.

## 4. Networking: Retrofit / OkHttp -> Stremio addons
- com.squareup.retrofit2 retrofit, converter-moshi or converter-gson, okhttp, okhttp-logging-interceptor, kotlinx-coroutines.
- Base URL = user-provided API URL (Stremio-addon backend); runtime base url; endpoints GET /api/catalogs, GET /api/catalog/..., GET /api/home, GET /api/meta/{type}/{id}, GET /api/streams/{type}/{id} (+/live), GET /api/subtitles/..., GET /api/media/probe, GET /api/addons, POST /api/addons, DELETE /api/addons/{id}.
- Parse JSON streams (Stremio streams, meta, videos, seasons, catalogs; url/externalUrl, infoHash, behaviorHints, name/title, quality, addonName) into Kotlin serializable DTOs; filter/score; pass stream url + headers to Media3.
- AndroidManifest: INTERNET permission, usesCleartextTraffic=true, networkSecurityConfig. (user backend VPS; local FTP/Emby IPs.)

## 5. GitHub Actions: build APK
- .github/workflows/build-apk.yml at repo root; app under android-native.
- on push to main + workflow_dispatch; checkout; setup-java JDK 17; Android SDK (android-actions/setup-android); cd android-native && chmod +x gradlew && ./gradlew assembleDebug (optional assembleRelease); upload-artifact android-native/app/build/outputs/apk/debug/app-debug.apk. (BuildConfig API URL + GitHub secrets for base URL + signing.)

## Phases

### Phase 1: Plan (this)
- [x] Cancel Capacitor/React plan.
- [x] New Kotlin plan (arch/UI/player/network/GHA + folder + init steps).
- **Status:** in_progress

### Phase 2: Scaffold android-native
- [ ] Step 1: mkdir android-native.
- [ ] Step 2: Initialize standard Kotlin Android project inside android-native (app module, Gradle Kotlin DSL, Compose, MVVM).
- [ ] AndroidManifest.xml INTERNET + usesCleartextTraffic + networkSecurityConfig.
- **Status:** pending

### Phase 3: Implement
- [ ] Compose Liquid Glass Neumorphism theme + screens.
- [ ] Media3 ExoPlayer + FFmpeg/VLC + headers + HLS + AC3/DTS/HEVC/MKV.
- [ ] Retrofit/OkHttp + Stremio DTOs + repository + ViewModel.
- **Status:** pending

### Phase 4: GitHub Actions + build
- [ ] build-apk.yml; ./gradlew assembleDebug; artifact.
- [ ] verify ./gradlew build.
- **Status:** pending

### Phase 5: Delivery
- [ ] Summary; user provides API URL + signing secrets.
- **Status:** pending

## Notes
- No code written yet. Awaiting confirmation. No Capacitor, no React, no web hosting. Backend (user VPS / Stremio addons) unchanged.
