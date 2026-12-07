package com.realsa.dungeononline.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import java.util.concurrent.Executors
import kotlin.math.PI
import kotlin.math.sin

enum class GameSoundCue {
    CLICK,
    DICE_ROLL,
    CHECK_SUCCESS,
    CHECK_CRITICAL,
    CHECK_FAILURE,
    SCENE_ADVANCE
}

object SoundWaveGenerator {
    fun notesForCue(cue: GameSoundCue): List<Pair<Double, Int>> = when (cue) {
        GameSoundCue.CLICK -> listOf(520.0 to 35)
        GameSoundCue.DICE_ROLL -> listOf(340.0 to 45, 420.0 to 45, 510.0 to 55, 620.0 to 65)
        GameSoundCue.CHECK_SUCCESS -> listOf(523.25 to 90, 659.25 to 90, 783.99 to 150)
        GameSoundCue.CHECK_CRITICAL -> listOf(523.25 to 80, 659.25 to 80, 783.99 to 80, 1046.50 to 210)
        GameSoundCue.CHECK_FAILURE -> listOf(311.13 to 120, 246.94 to 190)
        GameSoundCue.SCENE_ADVANCE -> listOf(392.00 to 100, 493.88 to 100, 587.33 to 160)
    }

    fun synthesizePcm16(notes: List<Pair<Double, Int>>, sampleRate: Int = 22050): ShortArray {
        val totalSamples = notes.sumOf { (sampleRate * it.second) / 1000 }
        val out = ShortArray(totalSamples)
        var offset = 0
        for ((freq, durationMs) in notes) {
            val count = (sampleRate * durationMs) / 1000
            val fade = (count / 8).coerceAtLeast(1)
            for (i in 0 until count) {
                val env = when {
                    i < fade -> i.toDouble() / fade
                    i > count - fade -> (count - i).toDouble() / fade
                    else -> 1.0
                }
                val angle = 2.0 * PI * freq * i / sampleRate
                val wave = (sin(angle) * 0.75) + (sin(angle * 2.0) * 0.25)
                out[offset + i] = (wave * env * 14000.0)
                    .toInt()
                    .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                    .toShort()
            }
            offset += count
        }
        return out
    }
}

class GameSoundEngine(context: Context) {
    private val prefs = context.getSharedPreferences("dungeon_online_audio", Context.MODE_PRIVATE)
    private val executor = Executors.newSingleThreadExecutor()

    @Volatile
    private var muted: Boolean = prefs.getBoolean("sound_muted", false)

    fun isMuted(): Boolean = muted

    fun setMuted(value: Boolean) {
        muted = value
        prefs.edit().putBoolean("sound_muted", value).apply()
    }

    fun play(cue: GameSoundCue) {
        if (muted) return
        executor.execute {
            runCatching {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    val notes = SoundWaveGenerator.notesForCue(cue)
                    val pcm = SoundWaveGenerator.synthesizePcm16(notes)
                    val byteSize = pcm.size * 2
                    val track = AudioTrack.Builder()
                        .setAudioAttributes(
                            AudioAttributes.Builder()
                                .setUsage(AudioAttributes.USAGE_GAME)
                                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                                .build()
                        )
                        .setAudioFormat(
                            AudioFormat.Builder()
                                .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                                .setSampleRate(22050)
                                .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                                .build()
                        )
                        .setBufferSizeInBytes(byteSize)
                        .setTransferMode(AudioTrack.MODE_STATIC)
                        .build()
                    track.write(pcm, 0, pcm.size)
                    track.play()
                    val durationMs = notes.sumOf { it.second }.toLong()
                    Thread.sleep(durationMs + 30L)
                    track.stop()
                    track.release()
                }
            }
        }
    }

    fun release() {
        executor.shutdownNow()
    }
}
