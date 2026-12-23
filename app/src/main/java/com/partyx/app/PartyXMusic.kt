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
    @Volatile private var volume = 0.26f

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
                72, 76, 79, 76, 74, 76, 79, 81,
                76, 79, 84, 83, 79, 76, 74, 76,
                72, 76, 79, 81, 79, 76, 74, 72
            )
            val roots = intArrayOf(45, 40, 41, 36)
            val chordIntervals = intArrayOf(0, 4, 7, 11)
            val buffer = ShortArray(1024)
            val beatSamples = rate / 2
            val noteSamples = rate / 4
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
                    val attack = (notePosition.toFloat() / (rate * .018f)).coerceIn(0f, 1f)
                    val release = ((noteSamples - notePosition).toFloat() / (rate * .075f)).coerceIn(0f, 1f)
                    val lead = (sin(leadPhase) * .78 + sin(leadPhase * 2.0) * .12) * minOf(attack, release)

                    val rootHz = 440.0 * 2.0.pow((root - 69) / 12.0)
                    val pad = sin(2.0 * PI * rootHz * 2.0 * t) * .26 +
                        sin(2.0 * PI * rootHz * 2.0 * 1.259921 * t) * .20 +
                        sin(2.0 * PI * rootHz * 2.0 * 1.498307 * t) * .16 +
                        sin(2.0 * PI * rootHz * 2.0 * 1.887749 * t) * .07
                    val bass = sin(2.0 * PI * rootHz * t) * .20

                    val arpStep = (absoluteSample / (rate / 4)).toInt() % 4
                    val arpMidi = root + 12 + chordIntervals[arpStep]
                    val arpHz = 440.0 * 2.0.pow((arpMidi - 69) / 12.0)
                    val arpAge = (absoluteSample % (rate / 4)).toInt()
                    val arp = sin(2.0 * PI * arpHz * arpAge / rate) *
                        exp(-arpAge.toDouble() / (rate * .085)) * .12

                    val kickEnv = exp(-beatPosition.toDouble() / (rate * .075))
                    val kickHz = 48.0 + 34.0 * exp(-beatPosition.toDouble() / (rate * .025))
                    val kick = sin(2.0 * PI * kickHz * beatPosition / rate) * kickEnv * .18
                    val clap = if (beat % 4 == 1 || beat % 4 == 3) {
                        val n = ((absoluteSample * 1103515245L + 12345L) ushr 16).toInt()
                        (n.toDouble() / 32768.0 - 1.0) *
                            exp(-beatPosition.toDouble() / (rate * .035)) * .035
                    } else 0.0

                    val sample = ((lead * .34 + pad * .34 + bass + arp + kick + clap) * 7200.0)
                        .toInt().coerceIn(-15000, 15000)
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
