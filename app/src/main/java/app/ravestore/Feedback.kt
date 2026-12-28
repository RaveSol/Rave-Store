package app.ravestore

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicInteger
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Short, soft UI sounds synthesized at runtime with AudioTrack —
 * no audio files in the APK. Each sound is a sine tone (or a short
 * two/three-note figure) with a smooth attack and exponential decay,
 * pre-rendered once into a PCM buffer and played at low volume.
 * Can be turned off in Settings; scroll ticks are throttled so fast
 * scrolling stays quiet. Playback happens on a background thread
 * pool, never on the main thread.
 */
object UiSounds {
    private const val SAMPLE_RATE = 44100
    private const val MAX_CONCURRENT = 4

    @Volatile
    var enabled: Boolean = true

    @Volatile
    private var lastScrollAt: Long = 0L

    private val playing = AtomicInteger(0)

    private val executor = Executors.newCachedThreadPool { runnable ->
        Thread(runnable, "rave-ui-sounds").apply { isDaemon = true }
    }

    /** One note: sine gliding from [fromHz] to [toHz] over [millis]. */
    private class Note(val fromHz: Double, val toHz: Double, val millis: Int)

    private class Sound(val notes: List<Note>, val amplitude: Double) {
        val durationMillis: Int = notes.sumOf { it.millis }

        /** Pre-rendered 16-bit mono PCM, rendered lazily on first use. */
        val pcm: ShortArray by lazy { render() }

        private fun render(): ShortArray {
            val totalSamples = SAMPLE_RATE * durationMillis / 1000
            val out = ShortArray(totalSamples)
            var offset = 0
            for (note in notes) {
                val count = SAMPLE_RATE * note.millis / 1000
                val attackSamples = (SAMPLE_RATE * 0.005).toInt().coerceAtLeast(1)
                var phase = 0.0
                for (i in 0 until count) {
                    if (offset + i >= totalSamples) break
                    val t = i.toDouble() / count
                    val freq = note.fromHz + (note.toHz - note.fromHz) * t
                    phase += 2.0 * PI * freq / SAMPLE_RATE
                    // Smooth 5 ms attack, then exponential decay so the
                    // tone ends near silence instead of clicking.
                    val attack = if (i < attackSamples) {
                        val a = i.toDouble() / attackSamples
                        a * a * (3.0 - 2.0 * a)
                    } else 1.0
                    val envelope = attack * exp(-3.0 * t)
                    val sample = sin(phase) * envelope * amplitude
                    out[offset + i] = (sample * Short.MAX_VALUE)
                        .toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                        .toShort()
                }
                offset += count
            }
            return out
        }
    }

    // Same character as the original synthesized WAVs: durations and
    // pitches matched, amplitudes already include the old playback
    // volume so loudness stays as before.
    // Orion-Store-like character: short soft blips, direction-aware
    // scroll glides (pitch rises scrolling up, falls scrolling down).
    private val tapSound = Sound(listOf(Note(760.0, 620.0, 60)), 0.12)
    private val tabSound = Sound(
        listOf(Note(560.0, 560.0, 70), Note(840.0, 840.0, 110)), 0.11
    )
    private val scrollUpSound = Sound(listOf(Note(1050.0, 1500.0, 45)), 0.030)
    private val scrollDownSound = Sound(listOf(Note(1500.0, 1050.0, 45)), 0.030)
    private val favoriteSound = Sound(
        listOf(Note(880.0, 880.0, 130), Note(1318.0, 1318.0, 150)), 0.14
    )
    private val doneSound = Sound(
        listOf(
            Note(784.0, 784.0, 150),
            Note(988.0, 988.0, 150),
            Note(1175.0, 1175.0, 180)
        ), 0.20
    )

    /**
     * Kept for the existing call site; pre-renders the PCM buffers on
     * a background thread so the first tap has no synthesis cost.
     * The context is no longer needed (no resources are loaded).
     */
    fun init(@Suppress("UNUSED_PARAMETER") context: Context) {
        executor.execute {
            listOf(tapSound, tabSound, scrollUpSound, scrollDownSound, favoriteSound, doneSound)
                .forEach { it.pcm }
        }
    }

    private fun play(sound: Sound) {
        if (!enabled) return
        if (playing.incrementAndGet() > MAX_CONCURRENT) {
            playing.decrementAndGet()
            return
        }
        executor.execute {
            var track: AudioTrack? = null
            try {
                val pcm = sound.pcm
                track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(SAMPLE_RATE)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(pcm.size * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
                track.write(pcm, 0, pcm.size)
                track.play()
                Thread.sleep(sound.durationMillis + 60L)
            } catch (_: Exception) {
                // UI sounds are decoration; never crash over them.
            } finally {
                try {
                    track?.stop()
                } catch (_: Exception) {
                }
                track?.release()
                playing.decrementAndGet()
            }
        }
    }

    fun tap() = play(tapSound)
    fun tab() = play(tabSound)
    fun favorite() = play(favoriteSound)
    fun done() = play(doneSound)

    /**
     * Very quiet direction-aware tick while scrolling, throttled to
     * at most ~11 times a second so fast flings stay gentle.
     */
    fun scrollTick(down: Boolean) {
        val now = System.currentTimeMillis()
        if (now - lastScrollAt < 90L) return
        lastScrollAt = now
        play(if (down) scrollDownSound else scrollUpSound)
    }
}

/**
 * One-line feedback messages ("Link copied", "Added to favorites"…)
 * shown as a small popup above the bottom bar. Any screen can post
 * one; the root composable displays them.
 */
object AppMessages {
    data class Message(val id: Long, val text: String)

    private val _messages = MutableStateFlow<Message?>(null)
    val messages: StateFlow<Message?> = _messages.asStateFlow()

    private var nextId = 0L

    fun show(text: String) {
        _messages.value = Message(++nextId, text)
    }

    fun clear(id: Long) {
        if (_messages.value?.id == id) {
            _messages.value = null
        }
    }
}
