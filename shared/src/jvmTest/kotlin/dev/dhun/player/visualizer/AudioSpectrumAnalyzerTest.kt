package dev.dhun.player.visualizer

import kotlin.math.PI
import kotlin.math.sin
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class AudioSpectrumAnalyzerTest {

    private fun sineWave(freqHz: Double, sampleRateHz: Int, samples: Int, amplitude: Float = 0.5f): FloatArray =
        FloatArray(samples) { i ->
            (amplitude * sin(2.0 * PI * freqHz * i / sampleRateHz)).toFloat()
        }

    @Test
    fun silenceStaysInactiveWithZeroEnergy() {
        val analyzer = AudioSpectrumAnalyzer().apply { resetFormat(44_100) }
        val snapshot = assertNotNull(analyzer.feedMonoSamples(FloatArray(1024)))
        assertFalse(snapshot.isActive)
        assertEquals(AudioSpectrumSnapshot.BAND_COUNT, snapshot.bands.size)
        assertTrue(snapshot.bands.all { it == 0f })
    }

    @Test
    fun lowFrequencyTonePeaksInLowerBandsAndHighFrequencyPeaksInUpperBands() {
        val lowAnalyzer = AudioSpectrumAnalyzer().apply { resetFormat(44_100) }
        val lowSnapshot = assertNotNull(
            lowAnalyzer.feedMonoSamples(sineWave(freqHz = 120.0, sampleRateHz = 44_100, samples = 2048)),
        )
        assertTrue(lowSnapshot.isActive)
        val lowPeakIndex = lowSnapshot.bands.indices.maxByOrNull { lowSnapshot.bands[it] } ?: -1
        assertTrue(lowPeakIndex in 0..7, "Expected 120 Hz peak in bands 0..7, got $lowPeakIndex (${lowSnapshot.bands})")

        val highAnalyzer = AudioSpectrumAnalyzer().apply { resetFormat(44_100) }
        val highSnapshot = assertNotNull(
            highAnalyzer.feedMonoSamples(sineWave(freqHz = 6_000.0, sampleRateHz = 44_100, samples = 2048)),
        )
        assertTrue(highSnapshot.isActive)
        val highPeakIndex = highSnapshot.bands.indices.maxByOrNull { highSnapshot.bands[it] } ?: -1
        assertTrue(highPeakIndex in 14..23, "Expected 6 kHz peak in bands 14..23, got $highPeakIndex (${highSnapshot.bands})")
        assertTrue(highSnapshot.bands[highPeakIndex] > lowSnapshot.bands[highPeakIndex])
    }

    @Test
    fun sensitivityClampsAndScalesBandLevelsAndResetClearsOutput() {
        val samples = sineWave(freqHz = 440.0, sampleRateHz = 44_100, samples = 2048, amplitude = 0.12f)
        val lowGain = assertNotNull(
            AudioSpectrumAnalyzer().apply {
                resetFormat(44_100)
                setSensitivity(0.1f)
            }.feedMonoSamples(samples),
        )
        val highGain = assertNotNull(
            AudioSpectrumAnalyzer().apply {
                resetFormat(44_100)
                setSensitivity(5.0f)
            }.feedMonoSamples(samples),
        )

        val lowMax = lowGain.bands.max()
        val highMax = highGain.bands.max()
        assertTrue(lowMax > 0f && highMax > lowMax, "Expected 2.0x clamped sensitivity ($highMax) > 0.5x ($lowMax)")

        val resetter = AudioSpectrumAnalyzer().apply { resetFormat(44_100) }
        assertTrue(assertNotNull(resetter.feedMonoSamples(samples)).isActive)
        resetter.reset()
        val cleared = resetter.decayIdle()
        assertFalse(cleared.isActive)
        assertTrue(cleared.bands.all { it == 0f })
    }
}
