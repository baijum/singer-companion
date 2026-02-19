package com.baijum.singercompanion.domain

import java.io.OutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder

object WavWriter {

    private const val BITS_PER_SAMPLE = 16
    private const val NUM_CHANNELS = 1
    private const val HEADER_SIZE = 44

    fun writeHeader(out: OutputStream, sampleRate: Int, numSamples: Int) {
        val dataSize = numSamples * NUM_CHANNELS * (BITS_PER_SAMPLE / 8)
        val fileSize = HEADER_SIZE - 8 + dataSize
        val byteRate = sampleRate * NUM_CHANNELS * (BITS_PER_SAMPLE / 8)
        val blockAlign = NUM_CHANNELS * (BITS_PER_SAMPLE / 8)

        val header = ByteBuffer.allocate(HEADER_SIZE).order(ByteOrder.LITTLE_ENDIAN)

        // RIFF chunk
        header.put('R'.code.toByte())
        header.put('I'.code.toByte())
        header.put('F'.code.toByte())
        header.put('F'.code.toByte())
        header.putInt(fileSize)
        header.put('W'.code.toByte())
        header.put('A'.code.toByte())
        header.put('V'.code.toByte())
        header.put('E'.code.toByte())

        // fmt sub-chunk
        header.put('f'.code.toByte())
        header.put('m'.code.toByte())
        header.put('t'.code.toByte())
        header.put(' '.code.toByte())
        header.putInt(16)              // PCM fmt chunk size
        header.putShort(1)             // audio format: PCM
        header.putShort(NUM_CHANNELS.toShort())
        header.putInt(sampleRate)
        header.putInt(byteRate)
        header.putShort(blockAlign.toShort())
        header.putShort(BITS_PER_SAMPLE.toShort())

        // data sub-chunk
        header.put('d'.code.toByte())
        header.put('a'.code.toByte())
        header.put('t'.code.toByte())
        header.put('a'.code.toByte())
        header.putInt(dataSize)

        out.write(header.array())
    }

    fun writeSamples(out: OutputStream, samples: FloatArray) {
        val buf = ByteBuffer.allocate(samples.size * 2).order(ByteOrder.LITTLE_ENDIAN)
        for (sample in samples) {
            val clamped = sample.coerceIn(-1f, 1f)
            val pcm = (clamped * Short.MAX_VALUE).toInt().toShort()
            buf.putShort(pcm)
        }
        out.write(buf.array())
    }
}
