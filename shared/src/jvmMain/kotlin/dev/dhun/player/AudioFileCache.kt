package dev.dhun.player

import java.io.File
import java.io.IOException
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URI
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.locks.ReentrantLock
import kotlin.concurrent.withLock

/**
 * Phase 14 bounded **audio-file** cache for the desktop (vlcj) player with
 * ADR-005 next-track pre-buffering and temporary cache lifecycle.
 *
 * Desktop counterpart of Android's `DhunAudioSegmentCache`. libVLC plays a
 * URL or a file — it has no pluggable data-source layer like Media3 — so the
 * desktop cache stores **whole tracks**, keyed by stable video id:
 *
 * - `<dir>/<videoId>.audio` — complete file, in permanent cache, eligible for
 *   LRU eviction.
 * - `<dir>/<videoId>.temp`  — complete temporary pre-buffered track for the
 *   upcoming queue item; promoted to `.audio` upon playback or deleted if unplayed.
 * - `<dir>/<videoId>.part`  — in-flight download; never served, always
 *   swept on open (crash leftovers).
 * - LRU = file `lastModified`; [touch]ed on every cache hit; oldest evicted
 *   first once the total exceeds [maxBytes] ([AudioCacheBudget] /
 *   `SettingsKeys.CACHE_SIZE_MB`, default 1 GiB).
 * - A single file larger than the whole budget is never stored.
 *
 * The network layer is injectable ([fetch]) so eviction and download
 * semantics are unit-tested without sockets. Thread-safe: one lock guards
 * index mutations; downloads stream outside the lock.
 */
class AudioFileCache(
    val dir: File,
    maxBytes: Long,
    /**
     * Injectable network layer: `fetch(url, userAgent)`. The agent matters —
     * googlevideo rejects a byte read whose User-Agent differs from the
     * InnerTube identity that resolved the URL, so [download] forwards
     * `StreamInfo.userAgent` here. Tests inject a fake and ignore it.
     */
    private val fetch: (url: String, userAgent: String?) -> InputStream = ::openHttp,
) {
    private val lock = ReentrantLock()

    @Volatile
    var maxBytes: Long = maxBytes.coerceAtLeast(0L)
        private set

    init {
        dir.mkdirs()
        // Leftover partial files and stale temp files from a previous crash/run are swept.
        dir.listFiles { f -> f.name.endsWith(PART_SUFFIX) || f.name.endsWith(TEMP_SUFFIX) }?.forEach { it.delete() }
    }

    /** Complete cached file for [videoId], or null. Marks it most-recently-used. */
    fun fileFor(videoId: String): File? {
        val f = completeFile(videoId) ?: return null
        return lock.withLock {
            if (f.isFile && f.length() > 0) f.also { touch(it) } else null
        }
    }

    /** Complete temporary pre-buffered file for [videoId], or null. */
    fun tempFileFor(videoId: String): File? {
        val f = tempFile(videoId) ?: return null
        return lock.withLock {
            if (f.isFile && f.length() > 0) f else null
        }
    }

    /** Returns permanent cached file if present, or valid temporary file if present. */
    fun fileOrTempFor(videoId: String): File? {
        return fileFor(videoId) ?: tempFileFor(videoId)
    }

    fun has(videoId: String): Boolean = completeFile(videoId)?.let { it.isFile && it.length() > 0 } == true

    fun hasTemp(videoId: String): Boolean = tempFile(videoId)?.let { it.isFile && it.length() > 0 } == true

    fun cachedBytes(videoId: String): Long = completeFile(videoId)?.takeIf { it.isFile }?.length() ?: 0L

    /** Sum of all complete files (partials and temp files excluded from permanent budget). */
    fun totalBytes(): Long = completeFiles().sumOf { it.length() }

    /** Cached video ids, most-recently-used first. */
    fun ids(): List<String> = completeFiles()
        .sortedByDescending { it.lastModified() }
        .map { it.name.removeSuffix(AUDIO_SUFFIX) }

    /**
     * Streams [url] into the permanent cache for [videoId]. Returns the complete file,
     * or null when the download was cancelled ([cancel] set), the stream
     * ended short of [expectedBytes], or the file could not fit the budget.
     * Never throws for I/O failures — a cache miss is not a playback error.
     */
    fun download(
        videoId: String,
        url: String,
        expectedBytes: Long? = null,
        cancel: AtomicBoolean = AtomicBoolean(false),
        onProgress: ((bytes: Long) -> Unit)? = null,
        /**
         * User-Agent of the identity that resolved [url]. googlevideo 403s a
         * byte read whose agent differs from the resolving one, so callers
         * must pass `StreamInfo.userAgent` rather than rely on the default.
         */
        userAgent: String? = null,
    ): File? {
        if (!isSafeId(videoId)) return null
        fileFor(videoId)?.let { return it }
        if (expectedBytes != null && expectedBytes > maxBytes) return null

        val part = File(dir, videoId + PART_SUFFIX)
        val target = File(dir, videoId + AUDIO_SUFFIX)
        var written = 0L
        val ok = try {
            copyToPart(url, part, cancel, onProgress, userAgent) { written = it }
        } catch (_: IOException) {
            false
        } catch (_: RuntimeException) {
            false
        }

        if (!ok || written == 0L || (expectedBytes != null && written != expectedBytes)) {
            part.delete()
            return null
        }
        return lock.withLock {
            target.delete()
            if (!part.renameTo(target)) {
                part.delete()
                return@withLock null
            }
            touch(target)
            evictLocked(keep = videoId)
            target
        }
    }

    /**
     * Streams [url] into temporary pre-buffer storage `<videoId>.temp` (ADR-005).
     * Does not touch permanent cache or displace cached items until promoted.
     */
    fun downloadTemp(
        videoId: String,
        url: String,
        expectedBytes: Long? = null,
        cancel: AtomicBoolean = AtomicBoolean(false),
        onProgress: ((bytes: Long) -> Unit)? = null,
        userAgent: String? = null,
    ): File? {
        if (!isSafeId(videoId)) return null
        fileFor(videoId)?.let { return it }
        tempFileFor(videoId)?.let { return it }
        if (expectedBytes != null && expectedBytes > maxBytes) return null

        val part = File(dir, videoId + PART_SUFFIX)
        val target = File(dir, videoId + TEMP_SUFFIX)
        var written = 0L
        val ok = try {
            copyToPart(url, part, cancel, onProgress, userAgent) { written = it }
        } catch (_: IOException) {
            false
        } catch (_: RuntimeException) {
            false
        }

        if (!ok || written == 0L || (expectedBytes != null && written != expectedBytes)) {
            part.delete()
            return null
        }
        return lock.withLock {
            target.delete()
            if (!part.renameTo(target)) {
                part.delete()
                return@withLock null
            }
            target
        }
    }

    /**
     * Promotes `<videoId>.temp` to permanent `<videoId>.audio` (ADR-005).
     * Touches LRU and applies budget eviction.
     */
    fun promoteTempToPermanent(videoId: String): File? {
        if (!isSafeId(videoId)) return null
        val temp = File(dir, videoId + TEMP_SUFFIX)
        val target = File(dir, videoId + AUDIO_SUFFIX)
        return lock.withLock {
            if (!temp.isFile || temp.length() == 0L) {
                return@withLock if (target.isFile && target.length() > 0L) {
                    touch(target)
                    target
                } else null
            }
            target.delete()
            if (!temp.renameTo(target)) {
                temp.delete()
                return@withLock null
            }
            touch(target)
            evictLocked(keep = videoId)
            target
        }
    }

    /**
     * Deletes temporary pre-buffered files (ADR-005 policy: unplayed pre-buffers
     * must never remain in cache), optionally sparing [keepVideoId].
     */
    fun clearTemp(keepVideoId: String? = null) = lock.withLock {
        val keepName = keepVideoId?.let { it + TEMP_SUFFIX }
        dir.listFiles { f -> f.isFile && f.name.endsWith(TEMP_SUFFIX) }?.forEach { f ->
            if (keepName == null || f.name != keepName) {
                f.delete()
            }
        }
        Unit
    }

    /** Deletes the temp file for a specific [videoId] if present. */
    fun deleteTemp(videoId: String): Boolean = lock.withLock {
        if (isSafeId(videoId)) {
            File(dir, videoId + TEMP_SUFFIX).delete()
        } else false
    }

    /** Removes one permanent entry. */
    fun remove(videoId: String): Boolean = lock.withLock {
        completeFile(videoId)?.delete() == true
    }

    /** Deletes everything (complete + temporary + partial). */
    fun clear() = lock.withLock {
        dir.listFiles()?.forEach { it.delete() }
        Unit
    }

    /** Public eviction entry point (e.g. after the budget setting shrinks). */
    fun evictToBudget() = lock.withLock { evictLocked(keep = null) }

    /** Updates the live size budget and immediately evicts older cached files beyond it. */
    fun updateMaxBytes(newMaxBytes: Long) {
        lock.withLock {
            maxBytes = newMaxBytes.coerceAtLeast(0L)
            evictLocked(keep = null)
        }
    }

    /* ---------------- internals ---------------- */

    /** False = cancelled or over budget (caller deletes [part]). Throws on I/O. */
    private fun copyToPart(
        url: String,
        part: File,
        cancel: AtomicBoolean,
        onProgress: ((Long) -> Unit)?,
        userAgent: String?,
        report: (Long) -> Unit,
    ): Boolean {
        var written = 0L
        fetch(url, userAgent).use { input ->
            part.outputStream().buffered().use { out ->
                val buf = ByteArray(64 * 1024)
                while (true) {
                    if (cancel.get()) return false
                    val n = input.read(buf)
                    if (n < 0) break
                    out.write(buf, 0, n)
                    written += n
                    report(written)
                    if (written > maxBytes) return false
                    onProgress?.invoke(written)
                }
            }
        }
        return true
    }

    private fun evictLocked(keep: String?) {
        val files = completeFiles().sortedBy { it.lastModified() } // oldest first
        var total = files.sumOf { it.length() }
        val keepName = keep?.let { it + AUDIO_SUFFIX }
        for (f in files) {
            if (total <= maxBytes) break
            if (f.name == keepName) continue
            val len = f.length()
            if (f.delete()) total -= len
        }
    }

    private fun touch(f: File) {
        // Monotonic within a process even when the fs clock resolution is coarse.
        val now = maxOf(System.currentTimeMillis(), lastTouch + 1)
        lastTouch = now
        f.setLastModified(now)
    }

    @Volatile
    private var lastTouch = 0L

    private fun completeFile(videoId: String): File? =
        if (isSafeId(videoId)) File(dir, videoId + AUDIO_SUFFIX) else null

    private fun tempFile(videoId: String): File? =
        if (isSafeId(videoId)) File(dir, videoId + TEMP_SUFFIX) else null

    private fun completeFiles(): List<File> =
        dir.listFiles { f -> f.isFile && f.name.endsWith(AUDIO_SUFFIX) }?.toList() ?: emptyList()

    companion object {
        const val AUDIO_SUFFIX = ".audio"
        const val TEMP_SUFFIX = ".temp"
        const val PART_SUFFIX = ".part"
        private val SAFE_ID = Regex("^[A-Za-z0-9_-]{1,64}$")

        /** YouTube ids are `[A-Za-z0-9_-]{11}`; anything else is refused as a path. */
        fun isSafeId(id: String): Boolean = SAFE_ID.matches(id)

        private const val USER_AGENT =
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 " +
                "(KHTML, like Gecko) Chrome/126.0.0.0 Safari/537.36"

        private fun openHttp(url: String, userAgent: String?): InputStream {
            val conn = URI(url).toURL().openConnection() as HttpURLConnection
            conn.connectTimeout = 15_000
            conn.readTimeout = 25_000
            conn.instanceFollowRedirects = true
            conn.setRequestProperty("User-Agent", userAgent ?: USER_AGENT)
            val code = conn.responseCode
            if (code !in 200..299) {
                conn.disconnect()
                throw IOException("HTTP $code while caching audio")
            }
            return conn.inputStream
        }

        /** `<per-OS DHUN data dir>/cache/audio`, beside the SQLite file. */
        fun defaultDir(dataDir: File): File = File(dataDir, "cache/audio")
    }
}
