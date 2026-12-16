package com.partyx.app

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlin.math.PI
import kotlin.math.sin
import kotlin.math.pow
import kotlin.concurrent.thread
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Original lightweight synthesized lobby loop. No downloaded or copyrighted recording.
 */
class PartyXMusic {
    private val running = AtomicBoolean(false)
    @Volatile private var track: AudioTrack? = null
    @Volatile private var worker: Thread? = null
    @Volatile private var volume = 0.28f

    fun setVolume(value: Float) {
        volume = value.coerceIn(0f, 1f)
        track?.setVolume(volume)
    }

    @Synchronized fun start() {
        if (running.get()) return
        val rate = 22050
        val minBytes = AudioTrack.getMinBufferSize(rate, AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT)
        if (minBytes <= 0) return
        val audio = AudioTrack.Builder()
            .setAudioAttributes(AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                .build())
            .setAudioFormat(AudioFormat.Builder()
                .setSampleRate(rate)
                .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                .build())
            .setBufferSizeInBytes(maxOf(minBytes, 4096))
            .setTransferMode(AudioTrack.MODE_STREAM)
            .build()
        audio.setVolume(volume)
        track = audio
        running.set(true)
        audio.play()
        worker = thread(name = "PartyX-Original-Music", isDaemon = true) {
            val notes = intArrayOf(57,64,69,73, 52,59,64,68, 55,62,67,71, 50,57,62,66)
            val samplesPerNote = rate / 3
            val buffer = ShortArray(1024)
            var absoluteSample = 0L
            var noteIndex = 0
            var noteSample = 0
            while (running.get()) {
                for (i in buffer.indices) {
                    if (!running.get()) { buffer[i] = 0; continue }
                    val midi = notes[noteIndex % notes.size]
                    val frequency = 440.0 * 2.0.pow((midi - 69) / 12.0)
                    val phase = 2.0 * PI * frequency * noteSample / rate
                    val fadeIn = (noteSample / (rate * 0.025f)).coerceIn(0f, 1f)
                    val fadeOut = ((samplesPerNote - noteSample) / (rate * 0.055f)).coerceIn(0f, 1f)
                    val envelope = minOf(fadeIn, fadeOut)
                    val fundamental = sin(phase) * 0.72 + sin(phase * 2.0) * 0.12
                    val sample = (fundamental * envelope * 7200.0).toInt().coerceIn(-12000, 12000)
                    buffer[i] = sample.toShort()
                    noteSample++
                    absoluteSample++
                    if (noteSample >= samplesPerNote) {
                        noteSample = 0
                        noteIndex++
                    }
                }
                try { audio.write(buffer, 0, buffer.size, AudioTrack.WRITE_BLOCKING) }
                catch (_: Exception) { break }
            }
            try { audio.pause(); audio.flush(); audio.stop() } catch (_: Exception) {}
            audio.release()
            if (track === audio) track = null
            running.set(false)
        }
    }

    @Synchronized fun stop() {
        running.set(false)
        try { track?.pause() } catch (_: Exception) {}
    }

    @Synchronized fun release() {
        stop()
        track = null
    }
}
