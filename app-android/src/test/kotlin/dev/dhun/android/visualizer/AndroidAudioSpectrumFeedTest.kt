package dev.dhun.android.visualizer

import androidx.media3.common.C
import dev.dhun.player.visualizer.AudioSpectrumSnapshot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sin

class AndroidAudioSpectrumFeedTest {

    @Test
    fun pcm16StereoBufferProducesActiveSpectrumAndResetClearsIt() {
        val feed = AndroidAudioSpectrumFeed()
        val sampleRate = 44_100
        val channels = 2
        val frames = 1024
        val buf = ByteBuffer.allocate(frames * channels * 2).order(ByteOrder.LITTLE_ENDIAN)
        for (i in 0 until frames) {
            val sample = (16_000.0 * sin(2.0 * PI * 440.0 * i / sampleRate)).roundToInt().toShort()
            buf.putShort(sample)
            buf.putShort(sample)
        }
        buf.flip()

        feed.bufferSink.flush(sampleRate, channels, C.ENCODING_PCM_16BIT)
        feed.bufferSink.handleBuffer(buf)

        val active = feed.spectrum.value
        assertTrue("Expected active spectrum from PCM 16-bit tone", active.isActive)
        assertEquals(AudioSpectrumSnapshot.BAND_COUNT, active.bands.size)
        assertTrue("Expected positive band energy", active.bands.max() > 0f)

        feed.onPlaybackInactive()
        val inactive = feed.spectrum.value
        assertFalse(inactive.isActive)
        assertTrue(inactive.bands.all { it == 0f })
    }

    @Test
    fun pcmFloatAnd24BitAnd8BitEncodingsDecodeCleanly() {
        val sampleRate = 48_000
        val frames = 1024

        // Float PCM
        val floatFeed = AndroidAudioSpectrumFeed()
        val floatBuf = ByteBuffer.allocate(frames * 4).order(ByteOrder.LITTLE_ENDIAN)
        for (i in 0 until frames) {
            floatBuf.putFloat((0.5 * sin(2.0 * PI * 1_000.0 * i / sampleRate)).toFloat())
        }
        floatBuf.flip()
        floatFeed.bufferSink.flush(sampleRate, 1, C.ENCODING_PCM_FLOAT)
        floatFeed.bufferSink.handleBuffer(floatBuf)
        assertTrue(floatFeed.spectrum.value.isActive)

        // 24-bit PCM LE
        val pcm24Feed = AndroidAudioSpectrumFeed()
        val pcm24Buf = ByteBuffer.allocate(frames * 3).order(ByteOrder.LITTLE_ENDIAN)
        for (i in 0 until frames) {
            val s = (4_000_000.0 * sin(2.0 * PI * 1_000.0 * i / sampleRate)).roundToInt()
            pcm24Buf.put((s and 0xFF).toByte())
            pcm24Buf.put(((s ushr 8) and 0xFF).toByte())
            pcm24Buf.put(((s ushr 16) and 0xFF).toByte())
        }
        pcm24Buf.flip()
        pcm24Feed.bufferSink.flush(sampleRate, 1, C.ENCODING_PCM_24BIT)
        pcm24Feed.bufferSink.handleBuffer(pcm24Buf)
        assertTrue(pcm24Feed.spectrum.value.isActive)

        // 8-bit unsigned PCM
        val pcm8Feed = AndroidAudioSpectrumFeed()
        val pcm8Buf = ByteBuffer.allocate(frames)
        for (i in 0 until frames) {
            val s = 128 + (64.0 * sin(2.0 * PI * 1_000.0 * i / sampleRate)).roundToInt()
            pcm8Buf.put(s.coerceIn(0, 255).toByte())
        }
        pcm8Buf.flip()
        pcm8Feed.bufferSink.flush(sampleRate, 1, C.ENCODING_PCM_8BIT)
        pcm8Feed.bufferSink.handleBuffer(pcm8Buf)
        assertTrue(pcm8Feed.spectrum.value.isActive)
    }

    @Test
    fun resetOnTrackChangeClearsPublishedSpectrum() {
        val feed = AndroidAudioSpectrumFeed()
        val buf = ByteBuffer.allocate(1024 * 2).order(ByteOrder.LITTLE_ENDIAN)
        for (i in 0 until 1024) {
            buf.putShort((12_000.0 * sin(2.0 * PI * 500.0 * i / 44_100)).roundToInt().toShort())
        }
        buf.flip()
        feed.bufferSink.flush(44_100, 1, C.ENCODING_PCM_16BIT)
        feed.bufferSink.handleBuffer(buf)
        assertTrue(feed.spectrum.value.isActive)

        feed.reset()
        assertFalse(feed.spectrum.value.isActive)
        assertTrue(feed.spectrum.value.bands.all { it == 0f })
    }
}
