package dev.dhun.android.visualizer

import androidx.annotation.OptIn
import androidx.media3.common.C
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.audio.TeeAudioProcessor
import dev.dhun.player.visualizer.AudioSpectrumAnalyzer
import dev.dhun.player.visualizer.AudioSpectrumProvider
import dev.dhun.player.visualizer.AudioSpectrumSnapshot
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.nio.ByteBuffer
import java.nio.ByteOrder

/**
 * Real-time PCM spectrum bridge for Media3's [TeeAudioProcessor].
 * Receives decoded PCM frames directly from ExoPlayer's audio sink — no
 * `RECORD_AUDIO` permission or system-wide session visualizer is used — and
 * computes 24 frequency bands on [AudioSpectrumAnalyzer] throttled to ~30 fps.
 */
@OptIn(UnstableApi::class)
class AndroidAudioSpectrumFeed(
    private val clockNs: () -> Long = { System.nanoTime() },
) : AudioSpectrumProvider {

    private val lock = Any()
    private val analyzer = AudioSpectrumAnalyzer()

    @Volatile
    private var enabled = true

    private var channelCount = 2
    private var encoding = C.ENCODING_PCM_16BIT
    private var monoScratch = FloatArray(INITIAL_SCRATCH_FRAMES)
    private var lastEmitNs = 0L
    private var hasEmitted = false

    private val _spectrum = MutableStateFlow(AudioSpectrumSnapshot.Empty)
    override val spectrum: StateFlow<AudioSpectrumSnapshot> = _spectrum.asStateFlow()

    val bufferSink: TeeAudioProcessor.AudioBufferSink = object : TeeAudioProcessor.AudioBufferSink {
        override fun flush(sampleRateHz: Int, channelCount: Int, encoding: Int) {
            onFormatChanged(sampleRateHz, channelCount, encoding)
        }

        override fun handleBuffer(buffer: ByteBuffer) {
            ingestBuffer(buffer)
        }
    }

    override fun setEnabled(enabled: Boolean) {
        this.enabled = enabled
        if (!enabled) {
            reset()
        }
    }

    override fun setSensitivity(sensitivity: Float) {
        synchronized(lock) {
            analyzer.setSensitivity(sensitivity)
        }
    }

    fun onPlaybackInactive() {
        reset()
    }

    override fun reset() {
        synchronized(lock) {
            analyzer.reset()
            lastEmitNs = 0L
            hasEmitted = false
        }
        _spectrum.value = AudioSpectrumSnapshot.Empty
    }

    internal fun onFormatChanged(sampleRateHz: Int, channelCount: Int, encoding: Int) {
        synchronized(lock) {
            this.channelCount = channelCount.coerceAtLeast(1)
            this.encoding = encoding
            analyzer.resetFormat(sampleRateHz)
            lastEmitNs = 0L
            hasEmitted = false
        }
        _spectrum.value = AudioSpectrumSnapshot.Empty
    }

    internal fun ingestBuffer(buffer: ByteBuffer) {
        if (!enabled || !buffer.hasRemaining()) return
        val snapshot = synchronized(lock) {
            if (!enabled) return
            val view = buffer.asReadOnlyBuffer()
            val frameCount = decodeMonoLocked(view, channelCount, encoding)
            if (frameCount <= 0) return
            val next = analyzer.feedMonoSamples(monoScratch, frameCount) ?: return
            val nowNs = clockNs()
            if (!hasEmitted || nowNs - lastEmitNs >= MIN_EMIT_INTERVAL_NS) {
                lastEmitNs = nowNs
                hasEmitted = true
                next
            } else {
                null
            }
        }
        if (snapshot != null) {
            _spectrum.value = snapshot
        }
    }

    private fun decodeMonoLocked(
        buffer: ByteBuffer,
        channels: Int,
        pcmEncoding: Int,
    ): Int {
        val bytesPerSample = when (pcmEncoding) {
            C.ENCODING_PCM_8BIT -> 1
            C.ENCODING_PCM_16BIT, C.ENCODING_PCM_16BIT_BIG_ENDIAN -> 2
            C.ENCODING_PCM_24BIT, C.ENCODING_PCM_24BIT_BIG_ENDIAN -> 3
            C.ENCODING_PCM_32BIT, C.ENCODING_PCM_32BIT_BIG_ENDIAN, C.ENCODING_PCM_FLOAT -> 4
            else -> return 0
        }
        val frameStride = bytesPerSample * channels
        val frameCount = buffer.remaining() / frameStride
        if (frameCount <= 0) return 0

        if (monoScratch.size < frameCount) {
            monoScratch = FloatArray(frameCount)
        }

        val isBigEndian = pcmEncoding == C.ENCODING_PCM_16BIT_BIG_ENDIAN ||
            pcmEncoding == C.ENCODING_PCM_24BIT_BIG_ENDIAN ||
            pcmEncoding == C.ENCODING_PCM_32BIT_BIG_ENDIAN
        buffer.order(if (isBigEndian) ByteOrder.BIG_ENDIAN else ByteOrder.LITTLE_ENDIAN)

        val invChannels = 1f / channels
        when (pcmEncoding) {
            C.ENCODING_PCM_16BIT, C.ENCODING_PCM_16BIT_BIG_ENDIAN -> {
                for (f in 0 until frameCount) {
                    var sum = 0f
                    for (c in 0 until channels) {
                        sum += buffer.getShort() / 32768f
                    }
                    monoScratch[f] = sum * invChannels
                }
            }
            C.ENCODING_PCM_FLOAT -> {
                for (f in 0 until frameCount) {
                    var sum = 0f
                    for (c in 0 until channels) {
                        val sample = buffer.getFloat()
                        sum += if (sample.isFinite()) sample.coerceIn(-1f, 1f) else 0f
                    }
                    monoScratch[f] = sum * invChannels
                }
            }
            C.ENCODING_PCM_8BIT -> {
                for (f in 0 until frameCount) {
                    var sum = 0f
                    for (c in 0 until channels) {
                        val unsigned = buffer.get().toInt() and 0xFF
                        sum += (unsigned - 128) / 128f
                    }
                    monoScratch[f] = sum * invChannels
                }
            }
            C.ENCODING_PCM_24BIT -> {
                for (f in 0 until frameCount) {
                    var sum = 0f
                    for (c in 0 until channels) {
                        val b0 = buffer.get().toInt() and 0xFF
                        val b1 = buffer.get().toInt() and 0xFF
                        val b2 = buffer.get().toInt() // sign-extended MSByte
                        val sample24 = (b2 shl 16) or (b1 shl 8) or b0
                        sum += sample24 / 8_388_608f
                    }
                    monoScratch[f] = sum * invChannels
                }
            }
            C.ENCODING_PCM_24BIT_BIG_ENDIAN -> {
                for (f in 0 until frameCount) {
                    var sum = 0f
                    for (c in 0 until channels) {
                        val b0 = buffer.get().toInt() // sign-extended MSByte
                        val b1 = buffer.get().toInt() and 0xFF
                        val b2 = buffer.get().toInt() and 0xFF
                        val sample24 = (b0 shl 16) or (b1 shl 8) or b2
                        sum += sample24 / 8_388_608f
                    }
                    monoScratch[f] = sum * invChannels
                }
            }
            C.ENCODING_PCM_32BIT, C.ENCODING_PCM_32BIT_BIG_ENDIAN -> {
                for (f in 0 until frameCount) {
                    var sum = 0f
                    for (c in 0 until channels) {
                        sum += (buffer.getInt().toDouble() / 2_147_483_648.0).toFloat()
                    }
                    monoScratch[f] = sum * invChannels
                }
            }
        }
        return frameCount
    }

    companion object {
        private const val INITIAL_SCRATCH_FRAMES = 4096
        private const val MIN_EMIT_INTERVAL_NS = 32_000_000L // ~31 fps cap
    }
}
