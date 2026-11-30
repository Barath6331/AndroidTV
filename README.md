# REELORA — Native Android TV Discovery & Streaming Application

**REELORA** (`com.reelora.tv`) is a production-oriented native Android TV movie and television discovery and streaming application built with **Kotlin**, **Jetpack Compose for TV**, **Clean Architecture (MVVM)**, **Hilt**, **Room**, **Retrofit**, **Coil**, and **AndroidX Media3 ExoPlayer**.

---

## Features

- **Cinematic Dark-Mode Branding**: Original REELORA aperture-prism emblem, adaptive launcher icon, Android TV Leanback banner, and enforced Obsidian-Navy / Electric-Violet / Soft-Cyan dark theme.
- **Animated Splash Screen**: Compose-animated rotating aperture emblem, glowing background aura, and smooth transition into Profile Selection.
- **Local Viewing Profiles (Up to 5)**:
  - Profile selection displayed on every app launch — zero account registration, email, or password required.
  - Create, edit, switch, and delete profiles with 8 original vector avatar presets and playback preferences (`Prefer Captions`, `Autoplay Next`).
  - Strict profile data isolation in Room (per-profile Watchlist, Continue Watching, playback position, and recent activity) with cascading cleanup on deletion.
- **Home Discovery Hub**:
  - Collapsible D-pad **TV Navigation Rail** (Home, Movies, TV Shows, Search, My List, Settings + Profile Switcher).
  - **Featured Hero Banner** with multi-item carousel switching, metadata badges, Watch Now, More Info, and Add to My List.
  - **Continue Watching** row showing progress bars and remaining duration.
  - 14 curated sections: *Trending Today*, *Trending This Week*, *Latest Movies*, *Popular Movies*, *Popular TV Shows*, *Ongoing TV Shows*, *Airing Today*, *Upcoming Movies*, *Top Rated Movies*, *Top Rated TV Shows*, *Browse by Genres*, *Recommended Movies*, *Recommended TV Shows*, and *My List*.
- **Movies & TV Discovery + Search**:
  - Dedicated Movies and TV Shows discovery screens with Popular, Trending, Top Rated, Latest categories, TMDB Genre filters, Sort options, and incremental pagination.
  - TV-remote-friendly **Search** supporting Multi-search, Movies, and TV Shows tabs, quick suggestion chips, clear action, loading, empty, and retry states.
- **Movie Details, TV Show Details & Seasons/Episodes**:
  - High-resolution backdrops, posters, ratings, runtime, release dates, genres, original language, cast, crew, production info, and recommendations.
  - Interactive TV season selector fetching live season episodes from TMDB plus an Episode Details modal.
- **Native Video Player (AndroidX Media3 ExoPlayer)**:
  - Fullscreen native video playback using `ExoPlayer` and `PlayerView` (no WebView or HTML player).
  - Configured reference testing stream: `https://samplelib.com/mp4/sample-30s.mp4`.
  - Play/Pause, `-10s` / `+10s` seek, D-pad seek bar, buffering/error overlays with retry, lifecycle-aware release, periodic + exit progress persistence, resume from saved position, completion handling, and Media3 audio/subtitle track inspection.
- **Settings**:
  - Active profile summary, profile switching, clear profile data action, enforced dark-mode theme info, app version, TMDB API status, and TMDB attribution.

---

## Screenshots

Captured from REELORA running on Android Emulator (`Pixel_9a` API 36 configured at `1920x1080` landscape, `320dpi` TV density) using D-pad navigation:

| Screen | Preview / Status |
| --- | --- |
| Splash Screen | Verified visually & via Compose UI test (pending standalone static capture after fade-in) |
| Profile Selection | ![Profile Selection](docs/screenshots/profile_selection.png) |
| Profile Creation | ![Profile Editor](docs/screenshots/profile_editor.png) |
| Home Screen (Hero & Rows) | ![Home Screen](docs/screenshots/home.png) *(shown with missing TMDB key banner until `TMDB_API_KEY` is configured)* |
| Movies Discovery | ![Movies Discovery](docs/screenshots/movies_discovery.png) |
| TV Shows Discovery | ![TV Discovery](docs/screenshots/tv_discovery.png) |
| Search | ![Search](docs/screenshots/search.png) |
| Movie Details | Pending live `TMDB_API_KEY` capture (verified via Compose UI test) |
| TV Show Details & Episodes | Pending live `TMDB_API_KEY` capture |
| My List (Watchlist) | Pending capture (verified via Compose UI & Room DB tests) |
| Native Media3 Video Player | Pending capture (verified playing `sample-30s.mp4` via `Media3PlaybackInstrumentedTest`) |

---

## Technology Stack

- **Language**: Kotlin `2.2.10`
- **UI**: Jetpack Compose (BOM `2026.02.01`), Jetpack Compose for TV (`androidx.tv:tv-material:1.1.0`), Material 3
- **Architecture**: MVVM + Clean Architecture + Repository Pattern + Unidirectional Data Flow (`StateFlow`)
- **Dependency Injection**: Hilt `2.60.1` (with KSP `2.2.10-2.0.2`)
- **Networking**: Retrofit `3.0.0`, OkHttp `5.5.1`, Kotlinx Serialization `1.9.0`
- **Image Loading**: Coil `2.7.0`
- **Video Playback**: AndroidX Media3 ExoPlayer `1.11.1`
- **Local Persistence**: Room `2.8.5` (with schema export & foreign-key cascade rules), DataStore Preferences `1.1.4`
- **Concurrency**: Kotlin Coroutines & Flow `1.10.2`
- **Testing**: JUnit 4, MockK, Turbine, Kotlin Coroutines Test, OkHttp MockWebServer, Robolectric, Room Testing, Compose UI Test
- **CI/CD**: GitHub Actions

---

## Prerequisites

- **Android Studio** (Narwhal / Otter or newer supporting AGP `9.5.3`)
- **JDK**: Java 25 (Temurin / Adoptium 25 for Gradle daemon; Java 17 bytecode target)
- **Android SDK**: `compileSdk = 37`, `targetSdk = 36`, `minSdk = 26`
- **Android TV Emulator** (e.g., Android TV 1080p / 720p system image)
- **TMDB API Credential** from [themoviedb.org](https://www.themoviedb.org/)

---

## Setup Instructions

1. **Clone the repository**:
   ```bash
   git clone https://github.com/<your-username>/reelora-android-tv.git
   cd reelora-android-tv
   ```
2. **Open in Android Studio** (or build via Gradle CLI).
3. **Configure TMDB API credentials** in `local.properties` (see section below).
4. **Sync Gradle** (`./gradlew --version` / Android Studio Gradle Sync).
5. **Build the project**:
   ```bash
   ./gradlew assembleDebug
   ```
6. **Run on Android TV emulator or physical Android TV device**.

---

## TMDB API Configuration

1. Create or sign in to an account at [https://www.themoviedb.org/](https://www.themoviedb.org/).
2. Navigate to **Settings → API** and generate either a v3 API Key or a v4 Read Access Token (see [TMDB API Documentation](https://developer.themoviedb.org/docs)).
3. Add your key to the project's root `local.properties` file (**never commit `local.properties`**; it is listed in `.gitignore`):

   ```properties
   sdk.dir=/path/to/Android/Sdk
   TMDB_API_KEY=YOUR_TMDB_API_KEY
   ```

4. Gradle exposes `TMDB_API_KEY` safely via `BuildConfig.TMDB_API_KEY` (`app/build.gradle.kts`).
   - Both v3 `api_key` query parameters and v4 `Bearer` JWT tokens are automatically supported by `TmdbAuthInterceptor`.
   - If `TMDB_API_KEY` is omitted or empty, REELORA displays a clear developer configuration banner and `AppError.MissingApiKey` notice rather than crashing or prompting end users for keys.

---

## Build, Test & Lint Commands

```bash
# Build debug APK
./gradlew assembleDebug

# Run all unit, MockWebServer integration, and Robolectric Room database tests
./gradlew testDebugUnitTest

# Run Android Lint checks
./gradlew lintDebug

# Run instrumented Room & Compose UI tests (requires running TV emulator/device)
./gradlew connectedDebugAndroidTest
```

Generated debug APK location:
`app/build/outputs/apk/debug/app-debug.apk`

---

## Installation on Android TV

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell monkey -p com.reelora.tv -c android.intent.category.LEANBACK_LAUNCHER 1
```

The manifest declares `LEANBACK_LAUNCHER`, `android:banner="@drawable/tv_banner"`, landscape orientation, and `android.hardware.touchscreen` (`required="false"`) so REELORA is discoverable in the Android TV launcher and fully operable via TV D-pad remotes.

---

## Architecture Overview

```text
app/src/main/java/com/reelora/tv/
├── app/            # MainActivity, ReeloraApplication (Coil & Hilt), ReeloraApp (NavHost)
├── core/
│   ├── common/     # UiResult, AppError, Dispatchers, Formatters, TmdbImageUrlBuilder
│   ├── database/   # ReeloraDatabase (Room v1 + schema export + migrations)
│   ├── datastore/  # ProfileSessionStore (DataStore Preferences)
│   ├── designsystem/ # REELORA dark colors, TV typography, shapes, logo, avatars, TV cards
│   ├── navigation/ # ReeloraRoute, TopLevelDestination, TvNavigationRail
│   ├── network/    # TmdbAuthInterceptor, safeTmdbCall, error mapping
│   └── player/     # ReeloraPlayerController (Media3 ExoPlayer lifecycle & tracks)
├── data/
│   ├── local/      # Room entities & DAOs (profiles, watchlist, watch_progress, recent_activity)
│   ├── mapper/     # Local & remote DTO-to-domain mappers
│   ├── remote/     # TmdbApiService & Kotlinx Serialization DTOs
│   └── repository/implementation/ # ProfileRepositoryImpl, UserLibraryRepositoryImpl, MediaRepositoryImpl
├── di/modules/     # Hilt modules (AppFoundationModule, DatabaseModule, NetworkModule)
├── domain/
│   ├── model/      # Immutable domain models (MediaItem, MovieDetails, TvShowDetails, UserProfile, etc.)
│   └── repository/ # Clean repository interfaces
└── presentation/
    ├── splash/     # Animated REELORA splash screen
    ├── profile/    # ProfileSelectionScreen + ProfileEditorOverlay + ProfileViewModel
    ├── home/       # HomeScreen (Hero + 14 sections + Continue Watching) + HomeViewModel
    ├── discovery/  # DiscoveryScreen (Movies/TV + genres + sort + pagination) + DiscoveryViewModel
    ├── search/     # SearchScreen (Multi/Movie/TV + suggestions) + SearchViewModel
    ├── details/    # MovieDetailsScreen, TvDetailsScreen, EpisodeDetailsModal + ViewModels
    ├── watchlist/  # WatchlistScreen (My List) + WatchlistViewModel
    ├── player/     # Fullscreen Media3 PlayerScreen + PlayerViewModel
    └── settings/   # SettingsScreen + SettingsViewModel
```

---

## Playback Details

- **Engine**: AndroidX Media3 `ExoPlayer` (`1.11.1`) rendered inside `PlayerView` (`useController = false`) with a custom Jetpack Compose TV D-pad control HUD.
- **Reference Stream**: `https://samplelib.com/mp4/sample-30s.mp4` (`BuildConfig.DEFAULT_SAMPLE_VIDEO_URL`).
  - TMDB provides catalogue metadata and artwork only; it does not provide copyrighted movie or episode streams. REELORA clearly labels the sample stream in Details and Player views.
- **Controls**: D-pad Center/OK (Play/Pause), `-10s` / `+10s`, D-pad Left/Right on seek bar (`-5s` / `+5s`), media remote keys (`Play/Pause`, `Rewind`, `FastForward`), and Back navigation.
- **Resume & Completion**: Progress is persisted periodically and on pause/exit per profile in Room (`watch_progress`). Reopening incomplete content seeks to the saved position; reaching completion (`>= 95%` or `STATE_ENDED`) marks the item completed and removes it from unfinished Continue Watching.
- **Audio & Subtitle Track Limitations**: `ReeloraPlayerController` inspects real `player.currentTracks` (`C.TRACK_TYPE_AUDIO` and `C.TRACK_TYPE_TEXT`). Because `sample-30s.mp4` typically embeds only one audio track and no subtitle tracks, the Audio & Subtitles panel reports the exact available tracks (or explicitly notifies the user that no subtitle tracks exist in the stream) without fabricating track options.

---

## Known Limitations

1. **TMDB API Key Requirement**: Live TMDB catalog data requires a valid `TMDB_API_KEY` in `local.properties` (or `TMDB_API_KEY` environment variable in CI). Without a key, TMDB sections display a configuration validation error while local profile and watchlist features remain functional.
2. **Sample Video Stream**: Playback uses the provided reference MP4 (`sample-30s.mp4`) for all movies and episodes since TMDB does not provide streaming video URLs.
3. **Environment Verification Notes**: Check the Final Development Report for exact status of live emulator playback and instrumented UI runs in the local environment.

---

## CI/CD

- **CI Workflow** ([`.github/workflows/android-ci.yml`](.github/workflows/android-ci.yml)): Runs on pushes and pull requests to `main`/`master`/`develop`, executing `./gradlew testDebugUnitTest`, `./gradlew lintDebug`, and `./gradlew assembleDebug`, uploading test reports, lint results, and the debug APK artifact.
- **Release Workflow** ([`.github/workflows/android-release.yml`](.github/workflows/android-release.yml)): Triggered on `v*.*.*` tags or manual dispatch, builds release APK and signs it when repository secrets (`KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`) and `TMDB_API_KEY` are configured.

---

## Attribution

> **This product uses the TMDB API but is not endorsed or certified by TMDB.**

All movie/TV metadata, posters, backdrops, cast photos, and episode stills are fetched from [The Movie Database (TMDB)](https://www.themoviedb.org/).

---

## License

Licensed under the [MIT License](LICENSE).
