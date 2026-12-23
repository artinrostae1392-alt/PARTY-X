package com.partyx.app

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlin.math.PI
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.exp
import kotlin.concurrent.thread
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Original synthesized PARTY X soundtrack: warm chords, plucked arpeggios
 * and soft percussion. Generated locally with no external recordings.
 */
class PartyXMusic {
    private val running = AtomicBoolean(false)
    @Volatile private var track: AudioTrack? = null
    @Volatile private var volume = 0.20f

    fun setVolume(value: Float) {
        volume = value.coerceIn(0f, 1f)
        runCatching { track?.setVolume(volume) }
    }

    @Synchronized fun start() {
        if (running.get()) return
        val rate = 22050
        val minBytes = AudioTrack.getMinBufferSize(rate, AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT)
        if (minBytes <= 0) return
        val audio = runCatching {
            AudioTrack.Builder()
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
        }.getOrNull() ?: return
        audio.setVolume(volume)
        track = audio
        running.set(true)
        if (runCatching { audio.play() }.isFailure) {
            running.set(false)
            audio.release()
            track = null
            return
        }
        thread(name = "PartyX-Original-Music", isDaemon = true) {
            val melody = intArrayOf(
                76, 79, 83, 79, 81, 79, 76, 74,
                76, 79, 84, 83, 79, 76, 74, 72,
                74, 77, 81, 77, 79, 77, 74, 72,
                74, 77, 83, 81, 77, 74, 72, 71
            )
            val roots = intArrayOf(48, 45, 41, 43)
            val chordIntervals = intArrayOf(0, 4, 7, 11)
            val buffer = ShortArray(1024)
            val beatSamples = rate * 60 / 68
            val noteSamples = beatSamples * 2
            var absoluteSample = 0L
            var noteIndex = 0
            var notePosition = 0
            while (running.get()) {
                for (i in buffer.indices) {
                    if (!running.get()) { buffer[i] = 0; continue }
                    val beat = (absoluteSample / beatSamples).toInt()
                    val beatPosition = (absoluteSample % beatSamples).toInt()
                    val root = roots[(beat / 4) % roots.size]
                    val t = absoluteSample.toDouble() / rate
                    val melodyMidi = melody[noteIndex % melody.size]
                    val melodyHz = 440.0 * 2.0.pow((melodyMidi - 69) / 12.0)
                    val leadPhase = 2.0 * PI * melodyHz * notePosition / rate
                    val attack = (notePosition.toFloat() / (rate * .32f)).coerceIn(0f, 1f)
                    val release = ((noteSamples - notePosition).toFloat() / (rate * .72f)).coerceIn(0f, 1f)
                    val gentleVibrato = sin(2.0 * PI * .22 * t) * .0025
                    val lead = (sin(leadPhase + gentleVibrato) * .42 + sin(leadPhase * 2.0) * .025) * minOf(attack, release)

                    val rootHz = 440.0 * 2.0.pow((root - 69) / 12.0)
                    val padBreath = .92 + .08 * sin(2.0 * PI * .11 * t)
                    val pad = (sin(2.0 * PI * rootHz * 2.0 * t) * .26 +
                        sin(2.0 * PI * rootHz * 2.0 * 1.259921 * t) * .21 +
                        sin(2.0 * PI * rootHz * 2.0 * 1.498307 * t) * .17 +
                        sin(2.0 * PI * rootHz * 2.0 * 1.887749 * t) * .10) * padBreath
                    val bass = sin(2.0 * PI * rootHz * t) * .075

                    val arpStep = (absoluteSample / (rate / 4)).toInt() % 4
                    val arpMidi = root + 12 + chordIntervals[arpStep]
                    val arpHz = 440.0 * 2.0.pow((arpMidi - 69) / 12.0)
                    val arpAge = (absoluteSample % (rate / 4)).toInt()
                    val arp = sin(2.0 * PI * arpHz * arpAge / rate) *
                        exp(-arpAge.toDouble() / (rate * .24)) * .045

                    val softSparkle = sin(2.0 * PI * (rootHz * 4.01) * t) * .012
                    val sample = ((lead * .22 + pad * .66 + bass + arp + softSparkle) * 6100.0)
                        .toInt().coerceIn(-12000, 12000)
                    buffer[i] = sample.toShort()
                    notePosition++
                    absoluteSample++
                    if (notePosition >= noteSamples) {
                        notePosition = 0
                        noteIndex++
                    }
                }
                try { audio.write(buffer, 0, buffer.size, AudioTrack.WRITE_BLOCKING) }
                catch (_: Exception) { break }
            }
            runCatching { audio.pause(); audio.flush(); audio.stop() }
            audio.release()
            if (track === audio) track = null
            running.set(false)
        }
    }

    @Synchronized fun stop() {
        running.set(false)
        runCatching { track?.stop() }
    }

    @Synchronized fun release() {
        stop()
        track = null
    }
}
