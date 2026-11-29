package dev.dhun.android.di

import dev.dhun.android.download.AndroidDownloadStorage
import dev.dhun.android.playback.DhunAudioSegmentCache
import dev.dhun.android.playback.DhunStreamCache
import dev.dhun.data.DataLayer
import dev.dhun.data.DatabaseDriverFactory
import dev.dhun.data.DatabaseFactory
import dev.dhun.data.SettingsKeys
import dev.dhun.domain.GetHomeFeedUseCase
import dev.dhun.presentation.library.currentUtcOffsetMs
import dev.dhun.domain.GetRecommendationsUseCase
import dev.dhun.domain.RecordPlayUseCase
import dev.dhun.domain.RestoreNowPlayingUseCase
import dev.dhun.domain.SaveNowPlayingUseCase
import dev.dhun.download.DownloadManager
import dev.dhun.download.DownloadRepository
import dev.dhun.download.DownloadStorage
import dev.dhun.download.FileDownloadManager
import dev.dhun.download.KtorStreamDownloader
import dev.dhun.download.createAndroidDownloadHttpClient
import dev.dhun.download.createAndroidMetadataHttpClient
import dev.dhun.extraction.OfflineFirstStreamResolver
import dev.dhun.extraction.OwnClientStreamResolver
import dev.dhun.extraction.StreamResolver
import dev.dhun.innertube.InnerTubeClient
import dev.dhun.player.AudioCacheBudget
import dev.dhun.android.equalizer.AndroidAudioSession
import dev.dhun.android.equalizer.AndroidEqualizerEngine
import dev.dhun.android.visualizer.AndroidAudioSpectrumFeed
import dev.dhun.player.equalizer.EqualizerSession
import dev.dhun.presentation.home.HomeViewModel
import dev.dhun.presentation.search.SearchViewModel
import dev.dhun.lyrics.LrcLibSource
import dev.dhun.lyrics.LyricsRepository
import dev.dhun.lyrics.YouTubeLyricsSource
import dev.dhun.provider.MusicProvider
import dev.dhun.provider.YouTubeMusicProvider
import io.ktor.client.HttpClient
import java.io.File
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.launch
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

/**
 * Android DI graph (Koin). Per ADR-001 (+ 2026-09-02 addendum) the Android
 * stream chain is the own-client resolver only — WEB_REMIX /player, then
 * VISIONOS, then TVHTML5 — no yt-dlp on Android.
 */
val appModule = module {
    // One OkHttp client for metadata (InnerTube + LRCLIB). CIO is the
    // commonMain default and is fine on desktop; on Android it is
    // constructed while DhunPlaybackService.onCreate builds the stream
    // cache — an engine init failure there is process death on API < 31.
    single<HttpClient> { createAndroidMetadataHttpClient() }
    single {
        InnerTubeClient(get()).also { client ->
            get<CoroutineScope>().launch {
                get<DataLayer>().settings.observeString(SettingsKeys.COUNTRY_CODE).collect(client::setCountryCode)
            }
        }
    }
    single<StreamResolver> { OwnClientStreamResolver(get(), get<DataLayer>().settings) }
    // ADR-006: offline-first playback — a COMPLETED persistent download
    // resolves to its local file; otherwise resolve over the network chain.
    // Playback-diagnostics (2026-09-09): wrapped in ResolveObservingMusicProvider
    // so every resolve outcome lands in the process-wide ResolveOutcomeLog —
    // the seam AndroidDhunPlayer uses to fast-fail a terminal (bot-gated)
    // verdict out of the multi-minute buffering retry cascade. Engine
    // contracts (PlaybackGraph/DhunStreamCache) are untouched.
    single<MusicProvider> {
        dev.dhun.android.playback.ResolveObservingMusicProvider(
            YouTubeMusicProvider(
                get(),
                OfflineFirstStreamResolver(
                    downloads = get<DownloadRepository>(),
                    primary = get<StreamResolver>(),
                    fileExists = { path -> runCatching { File(path).exists() }.getOrDefault(false) },
                ),
                get<DataLayer>().settings,
            ),
        )
    }
    single { DhunStreamCache(get()) }
    // Phase 14: connectivity signal for the shared offline banner.
    single<dev.dhun.core.ConnectivityMonitor> {
        dev.dhun.core.AndroidConnectivityMonitor(androidContext())
    }

    // Phase 05 data layer: one SQLite database, repositories + use cases.
    single { DataLayer(DatabaseFactory.create(DatabaseDriverFactory(androidContext()).createDriver())) }
    // ADR-006: persistent offline download store (COMPLETED rows drive
    // offline-first playback in PlaybackGraph and the MusicProvider).
    single<DownloadRepository> { get<DataLayer>().downloads }
    // ADR-006: download manager backed by internal storage; a bounded worker
    // pool over the network chain (never the offline-first wrapper — a
    // not-yet-downloaded file must resolve over the network).
    single<DownloadStorage> { AndroidDownloadStorage(androidContext()) }
    // Concrete FileDownloadManager — preserved as its own singleton so
    // tests and direct callers still see the real engine (the
    // ForegroundServiceDownloadManager below delegates to it). DO NOT
    // remove: the shared engine's contract is this implementation.
    single {
        FileDownloadManager(
            repository = get<DownloadRepository>(),
            resolver = get<StreamResolver>(),
            downloader = KtorStreamDownloader(createAndroidDownloadHttpClient(), get()),
            storage = get(),
            scope = get(),
        )
    }
    // Android-side decorator: kicks off DhunDownloadService on every
    // enqueue so downloads survive app backgrounding / OEM killers.
    // All other operations are pure pass-throughs.
    //
    // IMPORTANT: the delegate MUST be resolved against the concrete
    // `FileDownloadManager` singleton (registered immediately above), not
    // as an unqualified `get()`. The constructor parameter is typed
    // `DownloadManager`, so `get()` would type-infer to `get<DownloadManager>()`
    // — the very singleton being constructed — and recurse at first
    // resolution. CI cannot see this: `:app-android:assembleDebug`
    // is a type-check gate, not a resolution test, and `:app-android`
    // has no test source set today. The :shared:jvmTest
    // `KoinDownloadStackTest` exercises the equivalent pattern and
    // guards against regressions of this bug class.
    single<DownloadManager> {
        dev.dhun.android.download.ForegroundServiceDownloadManager(
            context = androidContext(),
            delegate = get<FileDownloadManager>(),
            controller = get(),
        )
    }
    single { dev.dhun.android.download.DownloadServiceController() }
    single { SaveNowPlayingUseCase(get<DataLayer>().nowPlaying) }
    single { RestoreNowPlayingUseCase(get<DataLayer>().nowPlaying, get<DataLayer>().settings) }
    single { RecordPlayUseCase(get<DataLayer>().history, get<DataLayer>().settings) }
    // Shared endless-radio bookkeeping (PlayerViewModel + ArtistViewModel).
    single { dev.dhun.domain.RadioSession() }
    single { GetHomeFeedUseCase(get(), get<DataLayer>().history, utcOffsetMs = { currentUtcOffsetMs() }) }
    single { GetRecommendationsUseCase(get(), get<DataLayer>().history, get<DataLayer>().library) }

    // Phase 14: bounded audio-segment cache (Media3 SimpleCache LRU).
    // Budget from SettingsKeys.CACHE_SIZE_MB (default 1 GiB). Changing the
    // setting takes effect on next process start (SimpleCache locks dir).
    single {
        val mb = try {
            runBlocking {
                get<DataLayer>().settings.getInt(
                    SettingsKeys.CACHE_SIZE_MB,
                    SettingsKeys.CACHE_SIZE_MB_DEFAULT,
                )
            }
        } catch (_: Throwable) {
            SettingsKeys.CACHE_SIZE_MB_DEFAULT
        }
        DhunAudioSegmentCache.get(
            androidContext(),
            AudioCacheBudget.bytesForMb(mb),
        )
    }

    // Phase 11 lyrics — cache → YTM → LRCLIB
    single { dev.dhun.lyrics.LrcLibAccess(dev.dhun.android.BuildConfig.VERSION_NAME) }
    single { LrcLibSource(get(), access = get()) }
    single { YouTubeLyricsSource(get()) }
    single {
        val data: DataLayer = get()
        LyricsRepository(cache = data.lyricsCache, ytm = get<YouTubeLyricsSource>(), lrcLib = get<LrcLibSource>(),
            settings = data.settings, search = dev.dhun.lyrics.LrcLibSearchSource(get(), access = get()),
            kugou = dev.dhun.lyrics.KuGouLyricsSource(get()))
    }

    single { CoroutineScope(SupervisorJob() + Dispatchers.Main) }

    single {
        HomeViewModel(
            getHomeFeed = get(),
            getRecommendations = get(),
            historyRepository = get<DataLayer>().history,
            libraryRepository = get<DataLayer>().library,
            scope = get(),
            settings = get<DataLayer>().settings,
        )
    }

    single {
        SearchViewModel(
            provider = get(),
            searchRepository = get<DataLayer>().search,
            libraryRepository = get<DataLayer>().library,
            playlistRepository = get<DataLayer>().playlists,
            scope = get(),
        )
    }

    // S4.3: equalizer — the engine binds android.media.audiofx.Equalizer to
    // DHUN's own audio session (published by PlaybackGraph); the session is
    // the shared controller the Settings screen drives. Kept as two singles
    // so the service can release the native effect on destroy.
    single { AndroidEqualizerEngine(sessionId = { AndroidAudioSession.sessionId }) }
    single { EqualizerSession(engine = get<AndroidEqualizerEngine>()) }

    // Real-time decoded PCM spectrum feed via ExoPlayer TeeAudioProcessor (no RECORD_AUDIO).
    single { AndroidAudioSpectrumFeed() }
}
