# Music Player Premium — Architecture Document

## 1. Tech Stack

| Technology | Version | Purpose | Justification |
|---|---|---|---|
| **Kotlin** | 2.0+ | Primary language | Null-safety, coroutines, Flow, modern language features, official Android language |
| **Jetpack Compose** | BOM 2024.12+ | UI framework | Declarative, native Material 3, less boilerplate, better performance than XML |
| **Compose Compiler** | Built-in via Kotlin 2.0 | Compile-time Compose processing | No separate compiler version needed, faster builds |
| **AGP** | 8.7+ | Build system | Latest stable, better build cache, non-transitive R classes |
| **Gradle** | 8.9 | Build orchestration | Best performance with configuration cache, Kotlin DSL support |
| **Media3 (ExoPlayer)** | 1.4+ | Audio playback | Official Google media library, gapless, background, format support, extensible |
| **Room** | 2.6+ | Local database | Type-safe SQLite, compile-time queries, Flow support, migration helpers |
| **Hilt** | 2.52+ | Dependency injection | First-class Android support, lifecycle-scoped, ViewModel injection |
| **Coil** | 2.7+ | Image loading | Kotlin-first, coroutines-based, lightweight, Compose integration, disk cache |
| **Navigation Compose** | 2.8+ | Navigation | Type-safe, deep linking, Compose native, back stack management |
| **DataStore** | 1.1+ | Preferences | Coroutines-based, Flow-based, type-safe replacement for SharedPreferences |
| **Jaudiotagger** | 3.0+ | Metadata | ID3v1/v2, FLAC, Vorbis, cover art, BPM — most complete Java tag library |
| **Mobilars FFmpeg** | 5.x | Audio processing | Cut, split, join, convert, extract — full audio toolkit via FFmpeg |
| **Turbine** | 1.1+ | Flow testing | Clean Flow assertion library for ViewModel testing |
| **Truth** | 1.4+ | Assertions | Readable test assertions |
| **MockK** | 1.13+ | Mocking | Kotlin-native mocking, coroutine support |
| **Compose Test** | BOM | UI testing | Official Compose UI testing framework |

### Why this stack?

- **Kotlin + Compose**: Modern Android standard. Compose enables the fluid animations, shared elements, spring physics, and micro-interactions required.
- **Media3 over ExoPlayer**: Media3 is the evolution of ExoPlayer with better lifecycle integration, MediaSession/MediaController built-in, and cleaner API for background playback and lock screen controls.
- **Room over raw SQLite** or other ORMs: Type-safe, compile-time verification, excellent Flow integration for reactive UI.
- **Hilt over Koin** or manual DI: Compile-time safety, better performance than runtime DI, official Google recommendation, ViewModel injection out of the box.
- **Coil over Glide/Picasso**: Kotlin coroutines native, Coil 2 has Compose integration, lighter APK footprint.
- **Jaudiotagger**: The most mature and complete metadata library for Java/Kotlin — handles all ID3 versions, FLAC, Vorbis, APE, and supports embedded cover art.

---

## 2. Architecture Overview

### Clean Architecture + MVVM + Feature Modularization

```
┌─────────────────────────────────────────────────────────────┐
│                     Presentation Layer                       │
│  ┌──────────┐  ┌──────────┐  ┌──────────┐  ┌──────────┐   │
│  │ Feature  │  │ Feature  │  │ Feature  │  │ Feature  │   │
│  │  Player  │  │ Library  │  │ Playlist │  │  Search  │   │
│  └────┬─────┘  └────┬─────┘  └────┬─────┘  └────┬─────┘   │
│       │              │              │              │         │
│  ┌────▼──────────────▼──────────────▼──────────────▼─────┐  │
│  │              Shared UI (core:ui)                      │  │
│  │     Design System, Theme, Common Composables          │  │
│  └───────────────────────────────────────────────────────┘  │
├─────────────────────────────────────────────────────────────┤
│                      Domain Layer                            │
│  ┌───────────────────────────────────────────────────────┐  │
│  │  Domain Models │ Repository Interfaces │ Use Cases    │  │
│  └───────────────────────────────────────────────────────┘  │
├─────────────────────────────────────────────────────────────┤
│                       Data Layer                             │
│  ┌──────────┐  ┌──────────┐  ┌──────────┐  ┌──────────┐   │
│  │   Room   │  │MediaStore│  │DataStore │  │ Metadata │   │
│  │   DAOs   │  │ Scanner  │  │Settings  │  │  Reader   │   │
│  └──────────┘  └──────────┘  └──────────┘  └──────────┘   │
├─────────────────────────────────────────────────────────────┤
│                      Media Layer                             │
│  ┌───────────────────────────────────────────────────────┐  │
│  │    Media3 Player │ Playback Service │ Notification    │  │
│  └───────────────────────────────────────────────────────┘  │
└─────────────────────────────────────────────────────────────┘
```

### Layer Responsibilities

#### Presentation Layer (`feature:*`)
- **ViewModel** per screen — holds UI state via `StateFlow`, processes user intents
- **Compose Screens** — pure UI, stateless, receive state and emit events
- **Navigation** — defined in feature modules, registered in app module
- **Dependencies**: core:ui, core:domain

#### Domain Layer (`core:domain`)
- **Models** — pure Kotlin data classes, no Android dependencies
- **Repository Interfaces** — contracts for data operations
- **Use Cases** — single-responsibility business logic, orchestrate repositories
- **Dependencies**: None (pure Kotlin module)

#### Data Layer (`core:data`)
- **Room DAOs & Entities** — local persistence
- **Repository Implementations** — maps domain ⇄ data models
- **MediaStore Scanner** — reads device music files via SAF/MediaStore APIs
- **DataStore** — user preferences, playback state
- **Dependencies**: core:domain, Room, DataStore

#### Media Layer (`core:media`)
- **Player Interface** — abstraction over Media3
- **Player Implementation** — wraps ExoPlayer/Media3
- **PlaybackService** — Android Service for background playback
- **Notification Manager** — interactive media notification + lock screen
- **Dependencies**: Media3, Hilt

#### UI Layer (`core:ui`)
- **Theme** — colors, typography, shapes (Material 3 + Dynamic Color)
- **Design System** — reusable composables (progress bar, buttons, cards, dialogs)
- **Dependencies**: Compose Material 3, Coil

---

## 3. Module Structure

### Module Dependency Graph

```
:app
 ├── :feature:player
 ├── :feature:library
 ├── :feature:playlist
 ├── :feature:search
 ├── :feature:settings
 ├── :feature:tools
 ├── :feature:backup-ui
 └── :build-logic (included build)

feature:*
 └── :core:ui
      └── :core:domain
           └── (pure Kotlin)

:core:data
 ├── :core:domain
 ├── Room, DataStore, Jaudiotagger

:core:media
 ├── Media3
 └── Hilt

:core:metadata
 ├── Jaudiotagger
 └── Coil (for cover)

:core:audio
 ├── FFmpeg
 └── Coroutines

:core:backup
 ├── :core:domain
 └── ZIP compression + encryption
```

---

## 4. Layer Communication

### Data Flow (Unidirectional)

```
User Action
    │
    ▼
Screen (Composable)
    │  emits event
    ▼
ViewModel
    │  calls use case
    ▼
UseCase (domain)
    │  calls repository interface
    ▼
RepositoryImpl (data)
    │  queries DAO / MediaStore
    ▼
Room / MediaStore
    │  returns Flow<List<Entity>>
    ▼
RepositoryImpl maps Entity → Domain Model → returns Flow<List<Model>>
    │
    ▼
UseCase returns Flow<Result<List<Model>>>
    │
    ▼
ViewModel collects Flow → maps to UiState
    │  stateIn(WhileSubscribed(5000))
    ▼
Screen recomposes on state change
```

Key principles:
- **Unidirectional Data Flow (UDF)**: Screen → Event → ViewModel → UseCase → Repository → Data Source → Flow → ViewModel → State → Screen
- **State hoisting**: Screens are stateless, state is owned by ViewModel
- **Reactive**: All data sources expose `Flow`, ViewModel uses `stateIn` with appropriate sharing strategy
- **Result wrapper**: Use cases return `Result<T>` or `Flow<Result<T>>` for explicit error handling

### Dependency Injection

```kotlin
// ViewModel injected with Hilt
@HiltViewModel
class PlayerViewModel @Inject constructor(
    private val playTrackUseCase: PlayTrackUseCase,
    private val getQueueUseCase: GetQueueUseCase
) : ViewModel() { ... }

// Repository implementations bind via @Binds
@Module
abstract class RepositoryModule {
    @Binds abstract fun bindSongRepository(impl: SongRepositoryImpl): SongRepository
}
```

---

## 5. Domain Models (Core Entities)

```kotlin
data class Song(
    val id: Long,
    val title: String,
    val artist: String,
    val album: String,
    val albumArtist: String?,
    val trackNumber: Int,
    val discNumber: Int,
    val durationMs: Long,
    val genre: String?,
    val year: Int?,
    val composer: String?,
    val comment: String?,
    val lyrics: String?,
    val bpm: Int?,
    val copyright: String?,
    val format: AudioFormat,
    val bitrate: Int?,
    val sampleRate: Int?,
    val filePath: String,
    val fileSize: Long,
    val dateAdded: Long,
    val dateModified: Long,
    val playCount: Int,
    val lastPlayed: Long?,
    val isFavorite: Boolean,
    val coverArtPath: String?
)

data class Album(
    val id: Long,
    val title: String,
    val artist: String,
    val year: Int?,
    val songCount: Int,
    val durationMs: Long,
    val coverArtPath: String?,
    val songs: List<Song>
)

data class Artist(
    val id: Long,
    val name: String,
    val albumCount: Int,
    val songCount: Int,
    val coverArtPath: String?
)

data class Playlist(
    val id: Long,
    val name: String,
    val description: String?,
    val isSmart: Boolean,
    val smartRules: SmartPlaylistRule?,
    val songCount: Int,
    val durationMs: Long,
    val dateCreated: Long,
    val dateModified: Long,
    val songs: List<Song>
)
```

---

## 6. Roadmap — Development Phases

### Phase 0: Foundation (Week 1-2)
- [ ] Project skeleton with Gradle setup (Kotlin DSL, version catalog, convention plugins)
- [ ] Module structure creation (all modules as empty libraries)
- [ ] CI/CD pipeline (GitHub Actions — lint, test, build)
- [ ] Detekt + KtLint configuration
- [ ] Basic Error handling framework (Result, sealed classes)

### Phase 1: Theme & Design System (Week 2-3)
- [ ] Dynamic Color integration with Material 3
- [ ] Dark/Light theme
- [ ] Typography scale
- [ ] Design system components (Cards, Buttons, ProgressBar, Slider, Dialogs)
- [ ] Custom MusicProgressBar component (the spec's signature element)
- [ ] Shared element transition setup

### Phase 2: Media Engine (Week 3-5)
- [ ] Media3 Player integration
- [ ] Player interface + implementation
- [ ] Playback queue management
- [ ] Background playback service
- [ ] Media notification + lock screen controls
- [ ] Audio focus handling
- [ ] Bluetooth/headset event handling

### Phase 3: Data Layer (Week 4-6)
- [ ] Room database setup
- [ ] Entity definitions (Song, Album, Artist, Playlist, PlayHistory, Queue)
- [ ] MediaStore scanner (first-time indexing)
- [ ] Metadata extraction via Jaudiotagger
- [ ] Repository implementations
- [ ] Cover art caching (Coil disk cache)

### Phase 4: Player UI & Library Browsing (Week 5-8)
- [ ] Now Playing screen
- [ ] Mini-player bar (persistent across navigation)
- [ ] Library screen (songs tab)
- [ ] Albums view
- [ ] Artists view
- [ ] Genre / Year / Folder views

### Phase 5: Playlists & Search (Week 7-9)
- [ ] Playlist CRUD
- [ ] Smart playlists (rules engine)
- [ ] Drag-and-drop reordering
- [ ] Search engine (instant, indexed)
- [ ] Multi-selection

### Phase 6: Playback Features (Week 8-10)
- [ ] Equalizer
- [ ] Sleep timer
- [ ] Playback speed / pitch control
- [ ] Crossfade
- [ ] Replay gain
- [ ] Volume normalization

### Phase 7: Audio Tools (Week 10-13)
- [ ] Audio cut/trim
- [ ] Audio split
- [ ] Audio join
- [ ] Fade in/out
- [ ] Format conversion
- [ ] Audio extraction from video

### Phase 8: Metadata Editor (Week 12-14)
- [ ] ID3v1/v2 tag editing
- [ ] FLAC/Vorbis tag editing
- [ ] Cover art management
- [ ] Batch tag editing
- [ ] Auto tag lookup

### Phase 9: Backup System (Week 13-16)
- [ ] Backup engine (local)
- [ ] Compression + encryption
- [ ] Versioning
- [ ] Integrity verification
- [ ] Incremental backup
- [ ] Restore (full + selective)
- [ ] Cloud backup architecture (preparation)

### Phase 10: Polish & Quality (Week 15-18)
- [ ] Shared element / hero animations across all transitions
- [ ] Micro-animations (ripple, spring, scale, morph)
- [ ] Accessibility (WCAG compliance)
- [ ] i18n (English + Portuguese initially)
- [ ] Unit tests (ViewModel + UseCase + Repository)
- [ ] Integration tests
- [ ] UI tests (Compose Test)
- [ ] Performance profiling (baseline profile, startup optimization)
- [ ] Crash reporting (Firebase Crashlytics)
- [ ] Telemetry (optional, opt-in)

---

## 7. Architectural Review — Potential Issues & Mitigations

| # | Potential Issue | Risk | Mitigation |
|---|---|---|---|
| 1 | **Over-modularization** — too many modules increase build time and complexity | Medium | Keep minimum viable modules. Merge `feature:backup-ui` into `feature:settings` if too thin |
| 2 | **MediaStore query on main thread** — 100k songs could block UI | High | Use `Dispatchers.IO` + Flow with `flatMapLatest`. Paginate results with `Paging 3` |
| 3 | **Cover art loading** — 100k covers in memory | High | Coil's disk cache + LRU memory cache. Generate thumbnails (max 512px) on first scan |
| 4 | **Room database size** — metadata for 100k songs is ~50MB | Low | Database is efficient. Use `FTS4` for full-text search on titles and artists |
| 5 | **Playback service killed by system** — Android battery optimization | Medium | Use `ForegroundService` with `startForeground()`. Handle `onStartCommand` `START_STICKY`. Warn user about battery optimization |
| 6 | **Metadata editing inconsistencies** — incomplete tag formats | Low | Always preserve unknown frames. Validate before writing. Create backup before edit |
| 7 | **FFmpeg binary size** — audio processing increases APK size | Medium | Download FFmpeg on first use (optional). Or use `mobilars/ffmpeg` Android build (~8MB) |
| 8 | **Configuration changes** — screen rotation, foldable state changes | Low | ViewModel survives config changes. Use `rememberSaveable` for UI state |
| 9 | **Undo/Redo complexity** — for metadata editing and playlist changes | Medium | Implement Command pattern (Memento). Store limited history (50 operations) |
| 10 | **Dynamic Color on Android 10-11** — not available | Low | Fallback to predefined palette with same structure. Material 3 handles gracefully |

### Optimization Opportunities

1. **Baseline Profile** — Generate baseline profile for AOT compilation of critical paths (player startup, library scrolling)
2. **Paging 3** — Use `PagingData` for library lists with 100k+ items instead of manual virtualisation
3. **App Startup** — Use `App Startup` library to initialize Hilt, Coil, and Room lazily
4. **Incremental MediaStore sync** — Use `ContentObserver` to detect changes instead of full rescan
5. **CompileSdk 35** — Use Android 15 APIs for better performance (AppFunctions, MediaSharedSurface)

---

## 8. Package Conventions

```
com.musicplayer.premium
├── core
│   ├── common       → extensions, constants, sealed classes
│   ├── ui           → theme, components, animations
│   ├── domain       → model/, repository/ (interfaces), usecase/
│   ├── data         → local/ (dao/, entity/), repository/ (impl), mapper/
│   ├── media        → player/ (interface + impl), service/, notification/
│   ├── metadata     → tag reader/writer, cover manager
│   ├── audio        → editor, converter, extractor
│   └── backup       → engine, encryption, compression
├── feature
│   ├── player       → player screen, mini-player, queue
│   ├── library      → songs, albums, artists, genres, folders
│   ├── playlist     → CRUD, smart playlists, drag-drop
│   ├── search       → search UI, recent searches
│   ├── settings     → preferences, about, appearance
│   ├── tools        → audio editor, converter, tag editor
│   └── backup-ui    → backup configuration, restore UI
├── di               → top-level DI modules (app module)
└── navigation       → nav graph, routes (app module)
```
