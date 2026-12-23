package com.partyx.app

import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import java.util.concurrent.atomic.AtomicBoolean

/** Original, lightweight UI and game cues generated locally by Android's tone engine. */
class PartyXSoundEffects {
    @Volatile private var volume: Float = 0.65f
    @Volatile private var generator: ToneGenerator? = null
    private val handler = Handler(Looper.getMainLooper())
    private val released = AtomicBoolean(false)
    @Volatile private var lastUiClickAt = 0L

    @Synchronized fun setVolume(value: Float) {
        volume = value.coerceIn(0f, 1f)
        generator?.release()
        generator = if (!released.get() && volume > 0.01f) {
            runCatching { ToneGenerator(AudioManager.STREAM_MUSIC, (volume * 100f).toInt().coerceIn(1, 100)) }.getOrNull()
        } else null
    }

    fun click() {
        val now = SystemClock.elapsedRealtime()
        if (now - lastUiClickAt < 45L) return
        lastUiClickAt = now
        play(ToneGenerator.TONE_PROP_BEEP, 34)
    }

    fun select() = sequence(ToneGenerator.TONE_DTMF_2 to 48, ToneGenerator.TONE_DTMF_5 to 58, gap = 34)
    fun success() = sequence(ToneGenerator.TONE_PROP_ACK to 75, ToneGenerator.TONE_DTMF_5 to 90, gap = 65)
    fun error() = play(ToneGenerator.TONE_PROP_NACK, 135)
    fun gameStart() = sequence(ToneGenerator.TONE_DTMF_3 to 75, ToneGenerator.TONE_DTMF_6 to 75, ToneGenerator.TONE_DTMF_9 to 120, gap = 58)
    fun countdown() = play(ToneGenerator.TONE_DTMF_1, 70)
    fun win() = sequence(ToneGenerator.TONE_DTMF_3 to 90, ToneGenerator.TONE_DTMF_5 to 90, ToneGenerator.TONE_DTMF_8 to 110, ToneGenerator.TONE_DTMF_9 to 180, gap = 75)
    fun lose() = sequence(ToneGenerator.TONE_DTMF_9 to 100, ToneGenerator.TONE_DTMF_6 to 120, ToneGenerator.TONE_DTMF_3 to 170, gap = 90)
    fun card() = play(ToneGenerator.TONE_DTMF_4, 42)
    fun dice() = sequence(ToneGenerator.TONE_DTMF_2 to 35, ToneGenerator.TONE_DTMF_4 to 35, ToneGenerator.TONE_DTMF_6 to 65, gap = 30)

    private fun sequence(vararg tones: Pair<Int, Int>, gap: Long) {
        if (released.get() || volume <= 0.01f || tones.isEmpty()) return
        val step = tones.maxOf { it.second }.toLong() + gap
        tones.forEachIndexed { index, tone ->
            handler.postDelayed({ play(tone.first, tone.second) }, index * step)
        }
    }

    private fun play(tone: Int, duration: Int) {
        if (released.get() || volume <= 0.01f) return
        runCatching {
            if (generator == null) setVolume(volume)
            generator?.startTone(tone, duration)
        }
    }

    @Synchronized fun release() {
        if (!released.compareAndSet(false, true)) return
        handler.removeCallbacksAndMessages(null)
        generator?.release()
        generator = null
    }
}
