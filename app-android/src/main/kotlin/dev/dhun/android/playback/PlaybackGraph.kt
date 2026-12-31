package dev.dhun.android.playback

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.annotation.OptIn
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DataSource
import androidx.media3.datasource.DataSpec
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.datasource.FileDataSource
import androidx.media3.datasource.ResolvingDataSource
import androidx.media3.datasource.TransferListener
import androidx.media3.datasource.cache.CacheDataSource
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.audio.AudioSink
import androidx.media3.exoplayer.audio.DefaultAudioSink
import androidx.media3.exoplayer.audio.TeeAudioProcessor
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import dev.dhun.android.visualizer.AndroidAudioSpectrumFeed
import dev.dhun.download.DownloadRepository
import dev.dhun.player.StreamRecoverySignal
import java.io.File
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CopyOnWriteArrayList
import kotlinx.coroutines.runBlocking

/**
 * Single construction point for DHUN's playback engine: ExoPlayer wired to
 * the resolving data source (dhun://track/<id> -> real stream URL) with the
 * 403 mid-stream recovery listener **and** Phase 14 bounded audio-segment
 * cache (Media3 SimpleCache, stable video-id keys, offline replay of
 * cached spans). Used by BOTH the MediaSessionService and the activity's
 * session-less fallback path — identical behavior either way.
 */
object PlaybackGraph {

    /**
     * Pipeline (outer → inner):
     * 1. [ResolvingDataSource] — `dhun://track/<id>` → googlevideo URL;
     *    cache **key** = video id (stable across URL TTL / 403).
     * 2. [CacheDataSource] — LRU segment store ([DhunAudioSegmentCache]).
     * 3. HTTP — real network read when a span is missing.
     *
     * Offline: if resolve fails but the segment cache has bytes for the id,
     * we keep a synthetic URI + the same key so CacheDataSource serves
     * local spans without a network round-trip.
     */
    /**
     * @param audioCache segment cache, or null to stream direct with no
     * caching. The null path exists so a corrupt/unopenable cache dir
     * degrades playback instead of killing the whole engine (see
     * [buildExoPlayer]'s fallback — SimpleCache throws on corrupt state).
     * @param downloads ADR-006 persistent download repo, or null to disable
     * offline-first playback. When a track has a COMPLETED download whose
     * local file is present, playback routes to that file (no network).
     */
    fun resolvingDataSourceFactory(
        streamCache: DhunStreamCache,
        audioCache: DhunAudioSegmentCache?,
        downloads: DownloadRepository? = null,
    ): DataSource.Factory {
        // ADR-005: Map each videoId to its resolving User-Agent so pre-buffering
        // next-track items does not clobber the active stream's User-Agent.
        val userAgentByVideoId = ConcurrentHashMap<String, String>()

        val userAgentHttpFactory = DataSource.Factory {
            UserAgentDataSource(userAgentByVideoId)
        }

        // Outer data source: segment cache when available, plain HTTP when
        // the cache dir is unusable (no offline replay in that mode).
        val networkFactory: DataSource.Factory = if (audioCache != null) {
            CacheDataSource.Factory()
                .setCache(audioCache.cache)
                .setUpstreamDataSourceFactory(userAgentHttpFactory)
                // Prefer cache; on cache read errors fall through to network once.
                .setFlags(CacheDataSource.FLAG_IGNORE_CACHE_ON_ERROR)
                // Key already set on DataSpec in the resolver — do not let the
                // default URI-based key fragment the cache across URL rotations.
                .setCacheKeyFactory { dataSpec ->
                    dataSpec.key?.takeIf { it.isNotBlank() } ?: dataSpec.uri.toString()
                }
        } else {
            userAgentHttpFactory
        }

        // ADR-006 offline-first: a `file://` resolve (a completed download)
        // plays straight from disk via [FileDataSource]; https streams go
        // through the cache/HTTP chain.
        val outerFactory: DataSource.Factory = Factory(networkFactory)

        return ResolvingDataSource.Factory(
            outerFactory,
            ResolvingDataSource.Resolver { dataSpec ->
                val videoId = try {
                    check(dataSpec.uri.scheme == "dhun") { "unexpected uri: ${dataSpec.uri}" }
                    dataSpec.uri.lastPathSegment ?: error("malformed dhun uri")
                } catch (e: IllegalStateException) {
                    throw java.io.IOException("bad media uri: ${dataSpec.uri}", e)
                }
                // ADR-006: a COMPLETED persistent download with its file on
                // disk resolves to that local file — no network round-trip.
                try {
                    val downloaded = downloads?.let { runBlocking { it.getCompleted(videoId) } }
                    if (downloaded != null && downloaded.isCompleted) {
                        val localFile = File(downloaded.localAudioPath)
                        if (localFile.exists() && localFile.length() > 0) {
                            userAgentByVideoId[videoId] = FALLBACK_USER_AGENT
                            android.util.Log.i(
                                "DHUN",
                                "offline playback for $videoId from ${downloaded.localAudioPath} " +
                                    "(${localFile.length()} bytes)",
                            )
                            return@Resolver dataSpec
                                .buildUpon()
                                .setUri(Uri.fromFile(localFile))
                                .setKey(videoId)
                                .build()
                        }
                    }
                } catch (e: Exception) {
                    android.util.Log.w("DHUN", "offline-first check failed for $videoId", e)
                }
                try {
                    val resolved = runBlocking { streamCache.get(videoId) }
                    // googlevideo binds a signed stream URL to the InnerTube
                    // identity that resolved it and answers a byte read from
                    // any other User-Agent with 403 — which ExoPlayer reports
                    // as a playback error, i.e. "no audio". Store the resolving
                    // identity specifically for this videoId.
                    userAgentByVideoId[videoId] = resolved.userAgent ?: FALLBACK_USER_AGENT
                    dataSpec
                        .buildUpon()
                        .setUri(Uri.parse(resolved.url))
                        .setKey(videoId)
                        .build()
                } catch (e: Exception) {
                    userAgentByVideoId[videoId] = FALLBACK_USER_AGENT
                    if (audioCache != null && audioCache.hasContent(videoId)) {
                        android.util.Log.i(
                            "DHUN",
                            "offline/cached replay for $videoId " +
                                "(${audioCache.cachedBytes(videoId)} bytes on disk)",
                        )
                        // Synthetic host — CacheDataSource serves by key; any
                        // uncached hole will fail the upstream open (expected
                        // offline). Fully/mostly played tracks replay cleanly.
                        dataSpec
                            .buildUpon()
                            .setUri(Uri.parse("https://dhun.local/cached/$videoId"))
                            .setKey(videoId)
                            .build()
                    } else {
                        throw java.io.IOException("stream resolve failed: ${e.message}", e)
                    }
                }
            },
        )
    }

    /**
     * Pass `audioCache = null` only as a last resort (corrupt cache dir):
     * playback streams direct with no segment caching or offline replay.
     * Callers must try the cached build first and fall back here on throw.
     */
    @OptIn(UnstableApi::class)
    fun buildExoPlayer(
        context: Context,
        streamCache: DhunStreamCache,
        audioCache: DhunAudioSegmentCache? = DhunAudioSegmentCache.get(context),
        downloads: DownloadRepository? = null,
        spectrumFeed: AndroidAudioSpectrumFeed? = null,
    ): ExoPlayer {
        // Stall-heavy mobile carriers need more per-segment retries than the
        // default before a track is declared dead — throttled/shaped reads
        // otherwise surface as instant errors. Anything still failing
        // after these reaches onPlayerError, where the recovery listener
        // runs invalidate → re-resolve.
        val mediaSourceFactory = DefaultMediaSourceFactory(
            resolvingDataSourceFactory(streamCache, audioCache, downloads),
        ).setLoadErrorHandlingPolicy(
            androidx.media3.exoplayer.upstream.DefaultLoadErrorHandlingPolicy(
                /* minimumLoadableRetryCount = */ SEGMENT_RETRY_COUNT,
            ),
        )

        // Audio-optimized load control: start audio in 500ms (cuts 2.5s video default),
        // keep buffer bounded to 15-50s for music tracks, and retain 10s back-buffer for instant rewind.
        val loadControl = androidx.media3.exoplayer.DefaultLoadControl.Builder()
            .setBufferDurationsMs(
                /* minBufferMs = */ 15_000,
                /* maxBufferMs = */ 50_000,
                /* bufferForPlaybackMs = */ 500,
                /* bufferForPlaybackAfterRebufferMs = */ 1_000,
            )
            .setPrioritizeTimeOverSizeThresholds(true)
            .setBackBuffer(
                /* backBufferDurationMs = */ 10_000,
                /* retainBackBufferFromKeyframe = */ true,
            )
            .build()

        val builder = if (spectrumFeed != null) {
            val renderersFactory = object : DefaultRenderersFactory(context) {
                override fun buildAudioSink(
                    context: Context,
                    enableFloatOutput: Boolean,
                    enableAudioTrackPlaybackParams: Boolean,
                ): AudioSink {
                    return DefaultAudioSink.Builder(context)
                        .setEnableFloatOutput(enableFloatOutput)
                        .setEnableAudioTrackPlaybackParams(enableAudioTrackPlaybackParams)
                        .setAudioProcessors(arrayOf(TeeAudioProcessor(spectrumFeed.bufferSink)))
                        .build()
                }
            }
            ExoPlayer.Builder(context, renderersFactory, mediaSourceFactory)
        } else {
            ExoPlayer.Builder(context, mediaSourceFactory)
        }

        val player = builder
            .setLoadControl(loadControl)
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(C.USAGE_MEDIA)
                    .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
                    .build(),
                /* handleAudioFocus = */ true,
            )
            .setHandleAudioBecomingNoisy(true)
            .setWakeMode(C.WAKE_MODE_LOCAL)
            .build()

        // S4.3: pin the player to a dedicated audio session and publish it for
        // the equalizer engine — the EQ attaches to OUR session only, never
        // the global mix. Set before any media item exists so every audio
        // track the player ever creates belongs to this session. On failure
        // (id generation is best-effort) playback is unaffected; EQ bypasses.
        runCatching {
            val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as android.media.AudioManager
            val sessionId = audioManager.generateAudioSessionId()
            if (sessionId > 0) {
                player.setAudioSessionId(sessionId)
                dev.dhun.android.equalizer.AndroidAudioSession.sessionId = sessionId
            }
        }

        // Pure audio player: disable video and text track parsing/decoding/buffering entirely.
        player.trackSelectionParameters = player.trackSelectionParameters
            .buildUpon()
            .setTrackTypeDisabled(C.TRACK_TYPE_VIDEO, true)
            .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, true)
            .build()

        // One main-thread handler for every recovery re-prepare: listener
        // callbacks may arrive on an ExoPlayer internal thread, and every
        // controller/player call must be marshalled to main (see
        // AndroidDhunPlayer's threading contract).
        val mainHandler = android.os.Handler(android.os.Looper.getMainLooper())
        player.addListener(object : Player.Listener {
            private val retryBudget = StreamRetryBudget()
            private var recoveryPosted = false

            // Which track earns its budget back when [budgetReset] fires —
            // captured at schedule time, never read from the player then, so a
            // skip during the window cannot refund the wrong track.
            private var budgetResetId: String? = null
            private val budgetReset = Runnable {
                budgetResetId?.let(retryBudget::clear)
                budgetResetId = null
            }

            private fun cancelBudgetReset() {
                mainHandler.removeCallbacks(budgetReset)
                budgetResetId = null
            }

            override fun onPlayerError(error: PlaybackException) {
                spectrumFeed?.onPlaybackInactive()
                // A failure inside the window means the track never stayed up:
                // it keeps the failures it already had.
                cancelBudgetReset()
                if (!isRecoverable(error)) {
                    StreamRecoverySignal.end()
                    return
                }
                val id = player.currentMediaItem?.mediaId ?: return
                val attempt = retryBudget.recordFailure(id)
                if (attempt == null) {
                    StreamRecoverySignal.end()
                    return
                }
                // Surface Recovering → "Reconnecting…" while we invalidate
                // the stale/failed URL and re-resolve at the same position.
                // Segment cache is NOT cleared — already-played bytes stay.
                // First retry is immediate; later ones back off so a gated
                // endpoint is not hammered. playWhenReady is restored —
                // after an error ExoPlayer parks it, and without this the
                // re-prepare would land paused (read as "still broken").
                StreamRecoverySignal.begin()
                streamCache.invalidate(id)
                recoveryPosted = true
                val backoffMs = retryBudget.backoffMillisFor(attempt)
                mainHandler.post {
                    recoveryPosted = false
                    // The user may have skipped while this was queued —
                    // never yank a different track to the failed position.
                    if (player.currentMediaItem?.mediaId != id) return@post
                    player.seekTo(player.currentPosition.coerceAtLeast(0))
                    player.playWhenReady = true
                    if (backoffMs <= 0) {
                        player.prepare()
                    } else {
                        mainHandler.postDelayed({
                            if (player.currentMediaItem?.mediaId == id) player.prepare()
                        }, backoffMs)
                    }
                }
            }

            override fun onIsPlayingChanged(isPlaying: Boolean) {
                if (!isPlaying) {
                    spectrumFeed?.onPlaybackInactive()
                    cancelBudgetReset()
                    return
                }
                StreamRecoverySignal.end()
                // Audible again. Refund the retry budget only once it has
                // STAYED audible (see StreamRetryBudget) — an immediate refund
                // would let a flapping track re-resolve forever.
                val id = player.currentMediaItem?.mediaId ?: return
                cancelBudgetReset()
                budgetResetId = id
                mainHandler.postDelayed(budgetReset, StreamRetryBudget.RESET_AFTER_PLAYING_MS)
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                if (playbackState == Player.STATE_ENDED) {
                    spectrumFeed?.onPlaybackInactive()
                    StreamRecoverySignal.end()
                } else if (playbackState == Player.STATE_IDLE && !recoveryPosted) {
                    spectrumFeed?.onPlaybackInactive()
                    // IDLE fires right after onPlayerError too — only stand
                    // down when no recovery re-prepare is still queued.
                    StreamRecoverySignal.end()
                }
            }

            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                spectrumFeed?.reset()
            }
        })
        return player
    }

    fun sessionActivityIntent(context: Context): android.app.PendingIntent =
        android.app.PendingIntent.getActivity(
            context, 0,
            Intent(context, dev.dhun.android.MainActivity::class.java),
            android.app.PendingIntent.FLAG_IMMUTABLE,
        )

    /**
     * Transient failures worth one automatic re-resolve: HTTP errors
     * (403-expired / 429 / 5xx at open or mid-stream), dropped/timeout
     * connections, missing-file opens (rotated URL), and our own
     * "stream resolve failed" wrapper from the ResolvingDataSource.
     * Parse/decoder/drm errors are NOT recoverable by re-resolving — those
     * go straight to the Error state with its manual Retry button.
     */
    private fun isRecoverable(error: PlaybackException): Boolean {
        when (error.errorCode) {
            PlaybackException.ERROR_CODE_IO_BAD_HTTP_STATUS,
            PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_FAILED,
            PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_TIMEOUT,
            PlaybackException.ERROR_CODE_IO_FILE_NOT_FOUND,
            PlaybackException.ERROR_CODE_IO_UNSPECIFIED,
            -> return true
        }
        var cause: Throwable? = error
        while (cause != null) {
            if (cause is java.io.IOException &&
                cause.message?.contains("stream resolve failed") == true
            ) {
                return true
            }
            cause = cause.cause
        }
        return false
    }

    /** Only used when a resolver reports no identity (non-InnerTube engines). */
    const val FALLBACK_USER_AGENT =
        "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 " +
            "(KHTML, like Gecko) Chrome/126.0.0.0 Safari/537.36"

    /** Per-segment load retries before the error reaches onPlayerError. */
    private const val SEGMENT_RETRY_COUNT = 5

    /** DataSource.Factory for [SchemeRoutingDataSource]. */
    class Factory(private val networkFactory: DataSource.Factory) : DataSource.Factory {
        override fun createDataSource(): DataSource =
            SchemeRoutingDataSource(networkFactory)
    }
}

/**
 * Routes `file://` URIs (ADR-006 offline-first downloads) to a
 * [FileDataSource] that reads the local file directly; every other scheme
 * (https streaming) goes through the provided cache/HTTP factory. [open] is
 * the only method that picks the delegate, so a single instance serves both
 * playback modes without re-arming the pipeline.
 */
private class SchemeRoutingDataSource(
    private val networkFactory: DataSource.Factory,
) : DataSource {
    private var delegate: DataSource? = null
    private val listeners = CopyOnWriteArrayList<TransferListener>()

    override fun addTransferListener(transferListener: TransferListener) {
        if (!listeners.contains(transferListener)) {
            listeners.add(transferListener)
        }
        delegate?.addTransferListener(transferListener)
    }

    override fun open(dataSpec: DataSpec): Long {
        val dataSource: DataSource = if (dataSpec.uri.scheme == "file") {
            FileDataSource()
        } else {
            networkFactory.createDataSource()
        }
        listeners.forEach { dataSource.addTransferListener(it) }
        delegate = dataSource
        return dataSource.open(dataSpec)
    }

    override fun read(buffer: ByteArray, offset: Int, length: Int): Int =
        delegate?.read(buffer, offset, length) ?: C.RESULT_END_OF_INPUT

    override fun getUri(): Uri? = delegate?.uri

    override fun getResponseHeaders(): Map<String, List<String>> =
        delegate?.responseHeaders ?: emptyMap()

    override fun close() {
        delegate?.close()
        delegate = null
    }
}

/**
 * Opens each request through an HTTP source built with the User-Agent that
 * resolved the specific video URL (ADR-005 stream isolation).
 */
private class UserAgentDataSource(
    private val userAgentByVideoId: ConcurrentHashMap<String, String>,
) : DataSource {
    private var current: DataSource? = null
    private val listeners = CopyOnWriteArrayList<TransferListener>()

    override fun addTransferListener(transferListener: TransferListener) {
        if (!listeners.contains(transferListener)) {
            listeners.add(transferListener)
        }
        current?.addTransferListener(transferListener)
    }

    override fun open(dataSpec: DataSpec): Long {
        val videoId = dataSpec.key ?: dataSpec.uri.lastPathSegment
        val ua = (videoId?.let { userAgentByVideoId[it] }) ?: PlaybackGraph.FALLBACK_USER_AGENT
        val source = DefaultHttpDataSource.Factory()
            .setUserAgent(ua)
            .setConnectTimeoutMs(15_000)
            .setReadTimeoutMs(25_000)
            .setAllowCrossProtocolRedirects(true)
            .createDataSource()
        listeners.forEach { source.addTransferListener(it) }
        current = source
        return source.open(dataSpec)
    }

    override fun read(buffer: ByteArray, offset: Int, length: Int): Int =
        current?.read(buffer, offset, length) ?: C.RESULT_END_OF_INPUT

    override fun getUri(): Uri? = current?.uri

    override fun getResponseHeaders(): Map<String, List<String>> =
        current?.responseHeaders ?: emptyMap()

    override fun close() {
        current?.close()
        current = null
    }
}
