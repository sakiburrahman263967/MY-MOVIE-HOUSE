# My-Movie-House 🎬🥽✨

**My-Movie-House** has **two parts**:

1. **Web Application** — React 18 + Vite + Node.js/Express (`My-Movie-House-frontend` + `backend`), Apple VisionOS / **Liquid Glass** styling, Stremio-addon streaming. 
2. **Native Android App** — **Kotlin + Jetpack Compose + MVVM** (`android-native`), **Apple Vision Pro "Liquid Glass Neumorphism"**, **AndroidX Media3 (ExoPlayer)**, **Retrofit**. (Not Capacitor, not React Native.)

> **Designed & Developed by Sakibur Rahman**

---

## 🌟 Key Features

- **🥽 Apple VisionOS Spatial UI + 💎 Liquid Glass Neumorphism**:
  - Immersive deep gradient backdrop; floating frosted spatial window; squircle curves; grab handle; clean spatial look. 
  - Glass cards (`bg-white/5`, `backdrop-blur-xl`, `border-white/10`, inset highlight + soft shadow, `rounded-3xl`); **pill buttons** `rounded-full`; glowing hover. 
  - **Native Android app:** **Liquid Glass Neumorphism** (`GlassCard`, blurred backgrounds, translucent borders, pill buttons). 
- **🎞️ Hero Section Auto-Slider** (web): auto-rotating trending movies/series; manual prev/next; slide dots; badges. 
- **🌐 100% English Interface**. 
- **⚡ 1-Click Batch Launchers (Windows)**: `START_SERVER.bat`. 
- **🎥 Adaptive Video Player**: Web HLS.js; **Android Media3 ExoPlayer**; ffmpeg transcoding route on backend; FTP/Emby/custom sources. 
- **🔌 Stremio Addon Compatibility**: community + official Stremio catalogs/streams; custom FTP/file servers. 
- **📱 Fully Responsive** web + **native Android 13+**.

---

## 🚀 1-Click Start (Windows) — Web

Double-click:
```bat
START_SERVER.bat
```
(or `cd F:\sakib\movie-site && START_SERVER.bat`)

`START_SERVER.bat` kills ports **3001**, **5173**, **43003**, then starts **`bdix-stremio-addons`**, **`backend`**, **`My-Movie-House-frontend`** with `cmd /k`. 

- Backend API: `http://localhost:3001`
- Frontend: `http://localhost:5173`
- BDIX addon: `http://127.0.0.1:43003`

### Manual Start (Web)

**Backend (port 3001)**
```bash
cd backend
npm install
npm start
```

**Frontend (port 5173)**
```bash
cd My-Movie-House-frontend
npm install
npm run dev
```
Open `http://localhost:5173`. (API base `VITE_API_URL` / `VITE_API_BASE_URL`.)

---

## 📱 How to build the Android APK

Native Kotlin app in **`android-native`**. Builds in the cloud with **GitHub Actions** (no Android Studio required).

**Workflow:** [`.github/workflows/build-apk.yml`](.github/workflows/build-apk.yml)

- **Triggers:** `push` to `main` + `workflow_dispatch`. 
- **CI:** checkout; **JDK 17**; **Android SDK** (`android-actions/setup-android@v3`); `cd android-native && chmod +x gradlew && ./gradlew assembleDebug`. 
- **Artifact:** `app-debug.apk` (`android-native/app/build/outputs/apk/debug/app-debug.apk`). 

**Steps**
1. Push `android-native` + `.github/workflows/build-apk.yml` to `main`. 
2. Open your repo **Actions** tab (e.g. `https://github.com/sakiburrahman263967/MY-MOVIE-HOUSE/actions`). 
3. Choose **Build Android APK** (or **Run workflow**). 
4. When `./gradlew assembleDebug` finishes, **download artifact `app-debug`** (`app-debug.apk`). 

**Backend URL on device:** `android-native/.../data/remote/StremioApi.kt` `BASE_URL` defaults `http://192.168.0.100:3001/` (your PC LAN IP; change to your real backend). `android:usesCleartextTraffic="true"`. Android 13+ (`minSdk 26`, `targetSdk 34`). 

**Local (optional, if you have Android Studio / JDK17 + Android SDK):**
```bash
cd android-native
chmod +x gradlew
./gradlew assembleDebug
```

---

## 🏗️ Tech Stack

**Web**
- **Frontend:** React 18, Vite 5, React Router, Tailwind CSS 3.4, hls.js; **Liquid Glass Neumorphism**. 
- **Backend:** Node.js, Express, `ffmpeg-static`/`ffprobe-static`, node-fetch, cheerio, Supabase; **ffmpeg/ffprobe transcode**. 
- **Stremio addons** + `bdix-stremio-addons`. 

**Native Android (`android-native`)**
- **Kotlin**, **Jetpack Compose**, **MVVM** (`ViewModel` + `StateFlow`), **Navigation-Compose**. 
- **AndroidX Media3 (ExoPlayer)** (`media3-exoplayer`, `media3-ui`) for video/audio. 
- **Retrofit** (+ `converter-gson`, **OkHttp** logging, **Gson**), **Coil** images. 
- **Gradle Kotlin DSL**; **Android 13+** (`minSdk 26`, `compileSdk 34`, `targetSdk 34`, JDK 17). 
- **GitHub Actions** APK build. 

---

## 📁 Project Architecture

```
movie-site/
├── START_SERVER.bat                 # 1-Click launcher (web): kills 3001/5173/43003; starts bdix + backend + frontend
├── .github/workflows/
│   └── build-apk.yml                # GitHub Actions: build native Android APK (assembleDebug -> app-debug.apk)
├── backend/
│   ├── server.js                    # Express API (port 3001): /api/home, /api/catalogs, /api/streams, /api/proxy/stream, /api/transcode/*, ...
│   ├── addon-manager.js             # Stremio addon resolver + caches + custom sources
│   ├── custom-ftp-servers.js        # custom FTP/file directory listings
│   ├── cloudstream-manager.js       # CloudStream (untouched)
│   ├── hls-rewriter.js              # HLS rewrite + Emby propagation
│   └── package.json
├── My-Movie-House-frontend/         # React + Vite web app
│   ├── src/
│   │   ├── components/              # Navbar, Footer, MovieCard, ContentRow, StreamModal, VideoPlayer, ...
│   │   ├── pages/                   # Home, Detail, Search, Settings, LiveTv
│   │   ├── styles/                  # Liquid Glass / Spatial UI (index.css)
│   │   ├── api.js                   # API + memoryCache + localStorage SWR
│   │   ├── App.jsx
│   │   └── main.jsx
│   ├── index.html
│   ├── tailwind.config.js
│   └── vite.config.js
├── bdix-stremio-addons/             # BDIX Stremio addon (port 43003)
├── android-native/                  # ★ Native Kotlin Android app (NOT Capacitor/React)
│   ├── app/
│   │   ├── build.gradle.kts         # Compose + Retrofit + Media3; minSdk26/targetSdk34
│   │   ├── proguard-rules.pro
│   │   └── src/main/
│   │       ├── AndroidManifest.xml  # INTERNET + usesCleartextTraffic
│   │       ├── java/com/sakib/mymoviehouse/
│   │       │   ├── MainActivity.kt           # NavHost (home -> player); LiquidGlassTheme
│   │       │   ├── ui/                        # HomeScreen, VideoPlayerScreen
│   │       │   │   └── theme/                 # Theme.kt, Color.kt, Type.kt, GlassCard.kt
│   │       │   ├── viewmodel/                 # HomeViewModel (StateFlow)
│   │       │   ├── data/
│   │       │   │   ├── remote/                # StremioApi (Retrofit)
│   │       │   │   ├── repository/            # HomeRepository
│   │       │   │   └── model/                 # Stremio DTOs
│   │       │   └── player/                    # (ExoPlayer usage; Media3)
│   │       └── res/                           # strings, themes, network_security_config, drawable
│   ├── gradle/wrapper/                        # gradlew, gradlew.bat, gradle-wrapper.*
│   ├── settings.gradle.kts
│   ├── build.gradle.kts
│   └── gradle.properties
└── README.md
```

---

## 👤 Author & Credits

- **Creator & Developer**: Sakibur Rahman
- **Project**: My-Movie-House
- **Web UI Theme**: Apple VisionOS Spatial Computing + **Liquid Glass Neumorphism**
- **Android UI Theme**: Apple Vision Pro **Liquid Glass Neumorphism** (Jetpack Compose)
