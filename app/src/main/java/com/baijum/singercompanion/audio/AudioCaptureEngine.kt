package com.baijum.singercompanion.audio

import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

object AudioCaptureEngine {
    const val SAMPLE_RATE = 44100
    const val FRAME_SIZE = 4096
    const val HOP_SIZE = 1024
    private const val SHORT_TO_FLOAT = 1.0f / Short.MAX_VALUE

    private var audioRecord: AudioRecord? = null
    private var captureJob: Job? = null

    val isCapturing: Boolean get() = captureJob?.isActive == true

    fun start(scope: CoroutineScope, onBuffer: (FloatArray) -> Unit) {
        if (isCapturing) return

        val minBuf = AudioRecord.getMinBufferSize(
            SAMPLE_RATE,
            AudioFormat.CHANNEL_IN_MONO,
            AudioFormat.ENCODING_PCM_16BIT,
        )
        val bufferSize = maxOf(minBuf, FRAME_SIZE * 2)

        val recorder = try {
            AudioRecord(
                MediaRecorder.AudioSource.MIC,
                SAMPLE_RATE,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
                bufferSize,
            )
        } catch (_: SecurityException) {
            return
        }

        if (recorder.state != AudioRecord.STATE_INITIALIZED) {
            recorder.release()
            return
        }

        audioRecord = recorder
        recorder.startRecording()

        captureJob = scope.launch {
            try {
                withContext(Dispatchers.Default) {
                    val shortBuf = ShortArray(HOP_SIZE)
                    val ringBuffer = FloatArray(FRAME_SIZE)
                    var writePos = 0
                    val analysisBuf = FloatArray(FRAME_SIZE)
                    var filled = 0

                    while (isActive) {
                        val read = try {
                            recorder.read(shortBuf, 0, HOP_SIZE)
                        } catch (_: IllegalStateException) {
                            break
                        }
                        if (read <= 0) continue

                        for (i in 0 until read) {
                            ringBuffer[writePos] = shortBuf[i] * SHORT_TO_FLOAT
                            writePos = (writePos + 1) % FRAME_SIZE
                        }
                        filled += read

                        if (filled >= FRAME_SIZE) {
                            for (i in 0 until FRAME_SIZE) {
                                analysisBuf[i] = ringBuffer[(writePos + i) % FRAME_SIZE]
                            }
                            onBuffer(analysisBuf)
                            filled -= HOP_SIZE
                        }
                    }
                }
            } finally {
                recorder.release()
            }
        }
    }

    fun stop() {
        audioRecord?.let { rec ->
            try {
                if (rec.recordingState == AudioRecord.RECORDSTATE_RECORDING) {
                    rec.stop()
                }
            } catch (_: IllegalStateException) { }
        }
        captureJob?.cancel()
        captureJob = null
        audioRecord = null
    }
}
