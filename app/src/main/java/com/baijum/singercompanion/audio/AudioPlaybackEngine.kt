package com.baijum.singercompanion.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.audiofx.AcousticEchoCanceler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

object AudioPlaybackEngine {

    const val SAMPLE_RATE = 44100

    private var audioTrack: AudioTrack? = null
    private var playbackJob: Job? = null
    private var echoCanceler: AcousticEchoCanceler? = null

    @Volatile
    var volume: Float = 0.7f
        set(value) {
            field = value.coerceIn(0f, 1f)
            audioTrack?.setVolume(field)
        }

    val isPlaying: Boolean get() = playbackJob?.isActive == true

    fun startLoop(
        scope: CoroutineScope,
        bufferProvider: () -> FloatArray,
    ) {
        if (isPlaying) return

        val bufferSizeBytes = AudioTrack.getMinBufferSize(
            SAMPLE_RATE,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_FLOAT,
        ).coerceAtLeast(SAMPLE_RATE * 4)

        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setSampleRate(SAMPLE_RATE)
                    .setEncoding(AudioFormat.ENCODING_PCM_FLOAT)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setBufferSizeInBytes(bufferSizeBytes)
            .setTransferMode(AudioTrack.MODE_STREAM)
            .build()

        track.setVolume(volume)
        audioTrack = track
        enableEchoCancellation(track.audioSessionId)
        track.play()

        playbackJob = scope.launch {
            withContext(Dispatchers.Default) {
                while (isActive) {
                    val buffer = bufferProvider()
                    track.write(buffer, 0, buffer.size, AudioTrack.WRITE_BLOCKING)
                }
            }
        }
    }

    fun startOneShot(
        scope: CoroutineScope,
        buffer: FloatArray,
    ) {
        if (isPlaying) return

        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setSampleRate(SAMPLE_RATE)
                    .setEncoding(AudioFormat.ENCODING_PCM_FLOAT)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setBufferSizeInBytes(buffer.size * 4)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()

        track.setVolume(volume)
        audioTrack = track
        track.write(buffer, 0, buffer.size, AudioTrack.WRITE_BLOCKING)
        track.play()

        playbackJob = scope.launch {
            withContext(Dispatchers.Default) {
                val durationMs = (buffer.size * 1000L) / SAMPLE_RATE
                kotlinx.coroutines.delay(durationMs + 100)
            }
        }
    }

    fun stop() {
        playbackJob?.cancel()
        playbackJob = null
        echoCanceler?.release()
        echoCanceler = null
        audioTrack?.let { track ->
            try {
                if (track.playState == AudioTrack.PLAYSTATE_PLAYING) {
                    track.stop()
                }
            } catch (_: IllegalStateException) { }
            track.release()
        }
        audioTrack = null
    }

    private fun enableEchoCancellation(audioSessionId: Int) {
        if (AcousticEchoCanceler.isAvailable()) {
            try {
                echoCanceler = AcousticEchoCanceler.create(audioSessionId)?.apply {
                    enabled = true
                }
            } catch (_: Exception) { }
        }
    }
}
