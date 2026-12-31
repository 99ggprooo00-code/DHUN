package dev.dhun.player.visualizer

import kotlinx.coroutines.flow.StateFlow
import kotlin.math.PI
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.sin

/**
 * Immutable frequency-spectrum frame normalized to `[0f, 1f]` per perceptual band.
 * [isActive] is true only when real decoded audio energy is above the silence floor.
 */
data class AudioSpectrumSnapshot(
    val bands: List<Float>,
    val isActive: Boolean,
) {
    companion object {
        const val BAND_COUNT = 24
        val Empty = AudioSpectrumSnapshot(
            bands = List(BAND_COUNT) { 0f },
            isActive = false,
        )
    }
}

/**
 * Optional platform source supplying live audio spectrum frames from real
 * decoded playback audio. Platforms without safe non-intrusive PCM capture
 * pass `null` so Settings and the player omit visualizer controls honestly.
 */
interface AudioSpectrumProvider {
    val spectrum: StateFlow<AudioSpectrumSnapshot>
    fun setEnabled(enabled: Boolean)
    fun setSensitivity(sensitivity: Float)
    fun reset()
}

/**
 * Pure-Kotlin Radix-2 Cooley-Tukey FFT analyzer turning mono PCM samples into
 * logarithmically spaced frequency bands. Zero allocations per hop after init
 * aside from the emitted [AudioSpectrumSnapshot] when requested.
 */
class AudioSpectrumAnalyzer(
    val bandCount: Int = AudioSpectrumSnapshot.BAND_COUNT,
    val fftSize: Int = DEFAULT_FFT_SIZE,
) {
    init {
        require(bandCount > 0) { "bandCount must be positive" }
        require(fftSize >= 64 && (fftSize and (fftSize - 1)) == 0) {
            "fftSize must be a power of two >= 64"
        }
    }

    private val hopSize = fftSize / 2
    private val halfSize = fftSize / 2
    private val hannWindow = DoubleArray(fftSize) { i ->
        0.5 * (1.0 - cos(2.0 * PI * i / (fftSize - 1)))
    }
    private val bitReverse = IntArray(fftSize).also { table ->
        val bits = fftSize.countTrailingZeroBits()
        for (i in 0 until fftSize) {
            var rev = 0
            var v = i
            for (b in 0 until bits) {
                rev = (rev shl 1) or (v and 1)
                v = v ushr 1
            }
            table[i] = rev
        }
    }

    private val ringBuffer = FloatArray(fftSize)
    private var ringWrite = 0
    private var filled = 0
    private var hopAccum = 0

    private val re = DoubleArray(fftSize)
    private val im = DoubleArray(fftSize)
    private val binMag = DoubleArray(halfSize + 1)
    private val smoothed = FloatArray(bandCount)

    private var sampleRateHz = 44_100
    private var sensitivity = 1.0f

    fun resetFormat(sampleRateHz: Int) {
        this.sampleRateHz = sampleRateHz.coerceIn(8_000, 192_000)
        reset()
    }

    fun setSensitivity(sensitivity: Float) {
        if (sensitivity.isFinite()) {
            this.sensitivity = sensitivity.coerceIn(0.5f, 2.0f)
        }
    }

    fun reset() {
        ringBuffer.fill(0f)
        smoothed.fill(0f)
        ringWrite = 0
        filled = 0
        hopAccum = 0
    }

    /**
     * Appends mono samples in `[-1f, 1f]` and returns a new snapshot whenever a
     * full FFT hop completes, or `null` if more samples are still needed.
     */
    fun feedMonoSamples(samples: FloatArray, count: Int = samples.size): AudioSpectrumSnapshot? {
        val safeCount = count.coerceIn(0, samples.size)
        if (safeCount == 0) return null
        var latest: AudioSpectrumSnapshot? = null
        for (i in 0 until safeCount) {
            val s = samples[i]
            ringBuffer[ringWrite] = if (s.isFinite()) s.coerceIn(-1f, 1f) else 0f
            ringWrite = (ringWrite + 1) and (fftSize - 1)
            if (filled < fftSize) filled++
            hopAccum++
            if (filled == fftSize && hopAccum >= hopSize) {
                hopAccum = 0
                latest = computeFrame()
            }
        }
        return latest
    }

    /** Decays existing peaks smoothly toward silence when playback pauses or stalls. */
    fun decayIdle(): AudioSpectrumSnapshot {
        var anyActive = false
        for (b in 0 until bandCount) {
            val next = smoothed[b] * IDLE_DECAY
            smoothed[b] = if (next < ACTIVE_THRESHOLD) 0f else {
                anyActive = true
                next
            }
        }
        return AudioSpectrumSnapshot(
            bands = smoothed.toList(),
            isActive = anyActive,
        )
    }

    private fun computeFrame(): AudioSpectrumSnapshot {
        // Load circular buffer oldest-first with Hann window + bit-reversal.
        var readIdx = ringWrite
        for (i in 0 until fftSize) {
            val windowed = ringBuffer[readIdx].toDouble() * hannWindow[i]
            val rev = bitReverse[i]
            re[rev] = windowed
            im[rev] = 0.0
            readIdx = (readIdx + 1) and (fftSize - 1)
        }

        // Iterative in-place Cooley-Tukey Radix-2 FFT.
        var len = 2
        while (len <= fftSize) {
            val halfLen = len ushr 1
            val angleStep = -2.0 * PI / len
            val wStepRe = cos(angleStep)
            val wStepIm = sin(angleStep)
            var blockStart = 0
            while (blockStart < fftSize) {
                var wRe = 1.0
                var wIm = 0.0
                for (j in 0 until halfLen) {
                    val even = blockStart + j
                    val odd = even + halfLen
                    val tRe = wRe * re[odd] - wIm * im[odd]
                    val tIm = wRe * im[odd] + wIm * re[odd]
                    re[odd] = re[even] - tRe
                    im[odd] = im[even] - tIm
                    re[even] += tRe
                    im[even] += tIm
                    val nextRe = wRe * wStepRe - wIm * wStepIm
                    wIm = wRe * wStepIm + wIm * wStepRe
                    wRe = nextRe
                }
                blockStart += len
            }
            len = len shl 1
        }

        // Hann coherent gain = 0.5, single-sided scale = 2 / N -> normalize by N * 0.25.
        val scale = 4.0 / fftSize
        for (k in 1..halfSize) {
            binMag[k] = hypot(re[k], im[k]) * scale
        }

        val nyquist = sampleRateHz * 0.5
        val minFreq = 55.0.coerceAtMost(nyquist * 0.2)
        val maxFreq = 14_000.0.coerceAtMost(nyquist * 0.95).coerceAtLeast(minFreq * 2.0)
        val binHz = sampleRateHz.toDouble() / fftSize

        var anyActive = false
        for (b in 0 until bandCount) {
            val fLow = minFreq * (maxFreq / minFreq).pow(b.toDouble() / bandCount)
            val fHigh = minFreq * (maxFreq / minFreq).pow((b + 1).toDouble() / bandCount)
            val startBin = floor(fLow / binHz).toInt().coerceIn(1, halfSize)
            val endBin = ceil(fHigh / binHz).toInt().coerceIn(startBin, halfSize)

            var peak = 0.0
            for (k in startBin..endBin) {
                if (binMag[k] > peak) peak = binMag[k]
            }
            val db = 20.0 * log10(peak.coerceAtLeast(1e-5))
            val norm = ((db - FLOOR_DB) / (CEIL_DB - FLOOR_DB)).toFloat().coerceIn(0f, 1f)
            val target = (norm * sensitivity).coerceIn(0f, 1f)

            val prev = smoothed[b]
            val next = if (target > prev) {
                prev + (target - prev) * ATTACK_FACTOR
            } else {
                prev * RELEASE_FACTOR
            }
            val clamped = if (next < ACTIVE_THRESHOLD) 0f else next.coerceIn(0f, 1f)
            smoothed[b] = clamped
            if (clamped > ACTIVE_THRESHOLD) anyActive = true
        }

        return AudioSpectrumSnapshot(
            bands = smoothed.toList(),
            isActive = anyActive,
        )
    }

    companion object {
        const val DEFAULT_FFT_SIZE = 512
        private const val FLOOR_DB = -56.0
        private const val CEIL_DB = -4.0
        private const val ATTACK_FACTOR = 0.58f
        private const val RELEASE_FACTOR = 0.78f
        private const val IDLE_DECAY = 0.65f
        private const val ACTIVE_THRESHOLD = 0.012f
    }
}
