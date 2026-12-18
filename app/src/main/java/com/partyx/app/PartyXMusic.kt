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
 * Original, lightweight synthesized menu soundtrack.
 * Layered melody, warm chord pads and a soft pulse; no external recording.
 */
class PartyXMusic {
    private val running = AtomicBoolean(false)
    @Volatile private var track: AudioTrack? = null
    @Volatile private var worker: Thread? = null
    @Volatile private var volume = 0.32f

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
            .setBufferSizeInBytes(maxOf(minBytes, 8192))
            .setTransferMode(AudioTrack.MODE_STREAM)
            .build()
        audio.setVolume(volume)
        track = audio
        running.set(true)
        audio.play()
        worker = thread(name = "PartyX-Original-Music", isDaemon = true) {
            val melody = intArrayOf(
                69, 73, 76, 81, 76, 73, 71, 73,
                67, 71, 74, 79, 74, 71, 69, 71,
                65, 69, 72, 77, 72, 69, 67, 69,
                64, 67, 71, 76, 71, 67, 65, 67
            )
            val roots = intArrayOf(45, 40, 41, 36)
            val samplesPerNote = rate / 3
            val samplesPerBeat = rate / 2
            val buffer = ShortArray(1024)
            var absoluteSample = 0L
            var noteIndex = 0
            var noteSample = 0
            while (running.get()) {
                for (i in buffer.indices) {
                    if (!running.get()) { buffer[i] = 0; continue }
                    val bar = (noteIndex / 8) % roots.size
                    val root = roots[bar]
                    val melodyMidi = melody[noteIndex % melody.size]
                    val melodyHz = 440.0 * 2.0.pow((melodyMidi - 69) / 12.0)
                    val rootHz = 440.0 * 2.0.pow((root - 69) / 12.0)
                    val chord1 = rootHz * 2.0
                    val chord3 = rootHz * 2.0 * 1.259921
                    val chord5 = rootHz * 2.0 * 1.498307
                    val t = absoluteSample.toDouble() / rate
                    val notePhase = 2.0 * PI * melodyHz * noteSample / rate
                    val melodyIn = (noteSample.toFloat() / (rate * 0.035f)).coerceIn(0f, 1f)
                    val melodyOut = ((samplesPerNote - noteSample).toFloat() / (rate * 0.075f)).coerceIn(0f, 1f)
                    val melodyEnvelope = minOf(melodyIn, melodyOut)
                    val lead = (sin(notePhase) * 0.72 + sin(notePhase * 2.0) * 0.13) * melodyEnvelope
                    val pad = (sin(2.0 * PI * chord1 * t) * 0.30 +
                        sin(2.0 * PI * chord3 * t) * 0.22 +
                        sin(2.0 * PI * chord5 * t) * 0.17)
                    val bass = sin(2.0 * PI * rootHz * t) * 0.20
                    val beatPosition = (absoluteSample % samplesPerBeat).toInt()
                    val beatEnvelope = if (beatPosition < rate / 9) 1.0 - beatPosition.toDouble() / (rate / 9) else 0.0
                    val softPulse = sin(2.0 * PI * (72.0 - beatPosition * 0.035) * t) * beatEnvelope * 0.12
                    val sample = ((lead * 0.42 + pad * 0.32 + bass + softPulse) * 7800.0)
                        .toInt().coerceIn(-14000, 14000)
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
        try { track?.stop() } catch (_: Exception) {}
    }

    @Synchronized fun release() {
        stop()
        track = null
    }
}
