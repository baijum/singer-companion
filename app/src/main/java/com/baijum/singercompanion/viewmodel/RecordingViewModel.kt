package com.baijum.singercompanion.viewmodel

import android.app.Application
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaPlayer
import android.media.MediaRecorder
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.baijum.singercompanion.domain.WavWriter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.io.RandomAccessFile
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

data class RecordingInfo(
    val id: String,
    val timestamp: Long,
    val durationSeconds: Int,
    val filePath: String,
    val label: String,
)

data class RecordingUiState(
    val isRecording: Boolean = false,
    val recordings: List<RecordingInfo> = emptyList(),
    val currentRecordingDuration: Int = 0,
    val selectedRecording: RecordingInfo? = null,
    val isPlaying: Boolean = false,
)

class RecordingViewModel(application: Application) : AndroidViewModel(application) {

    companion object {
        private const val SAMPLE_RATE = 44100
        private const val PREFS_NAME = "singer_recordings"
        private const val KEY_RECORDINGS = "recordings_json"
    }

    private val _uiState = MutableStateFlow(RecordingUiState())
    val uiState: StateFlow<RecordingUiState> = _uiState.asStateFlow()

    private var recordJob: Job? = null
    private var timerJob: Job? = null
    private var mediaPlayer: MediaPlayer? = null
    private var currentFile: File? = null
    private var totalSamplesWritten = 0

    init {
        loadRecordings()
    }

    fun startRecording() {
        if (_uiState.value.isRecording) return

        val filesDir = getApplication<Application>().filesDir
        val recordingsDir = File(filesDir, "recordings").also { it.mkdirs() }
        val file = File(recordingsDir, "rec_${System.currentTimeMillis()}.wav")
        currentFile = file
        totalSamplesWritten = 0

        _uiState.update { it.copy(isRecording = true, currentRecordingDuration = 0) }

        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                _uiState.update { it.copy(currentRecordingDuration = it.currentRecordingDuration + 1) }
            }
        }

        recordJob = viewModelScope.launch {
            withContext(Dispatchers.IO) {
                val minBuf = AudioRecord.getMinBufferSize(
                    SAMPLE_RATE,
                    AudioFormat.CHANNEL_IN_MONO,
                    AudioFormat.ENCODING_PCM_16BIT,
                )
                val bufferSize = maxOf(minBuf, SAMPLE_RATE * 2)

                val recorder = try {
                    AudioRecord(
                        MediaRecorder.AudioSource.MIC,
                        SAMPLE_RATE,
                        AudioFormat.CHANNEL_IN_MONO,
                        AudioFormat.ENCODING_PCM_16BIT,
                        bufferSize,
                    )
                } catch (_: SecurityException) {
                    _uiState.update { it.copy(isRecording = false) }
                    return@withContext
                }

                if (recorder.state != AudioRecord.STATE_INITIALIZED) {
                    recorder.release()
                    _uiState.update { it.copy(isRecording = false) }
                    return@withContext
                }

                try {
                    FileOutputStream(file).use { fos ->
                        WavWriter.writeHeader(fos, SAMPLE_RATE, 0)

                        recorder.startRecording()
                        val shortBuf = ShortArray(4096)
                        val floatBuf = FloatArray(4096)

                        while (isActive) {
                            val read = try {
                                recorder.read(shortBuf, 0, shortBuf.size)
                            } catch (_: IllegalStateException) {
                                break
                            }
                            if (read <= 0) continue

                            for (i in 0 until read) {
                                floatBuf[i] = shortBuf[i].toFloat() / Short.MAX_VALUE
                            }
                            WavWriter.writeSamples(fos, floatBuf.copyOf(read))
                            totalSamplesWritten += read
                        }
                    }
                } finally {
                    try {
                        if (recorder.recordingState == AudioRecord.RECORDSTATE_RECORDING) {
                            recorder.stop()
                        }
                    } catch (_: IllegalStateException) { }
                    recorder.release()
                }
            }
        }
    }

    fun stopRecording() {
        if (!_uiState.value.isRecording) return

        recordJob?.cancel()
        recordJob = null
        timerJob?.cancel()
        timerJob = null

        val file = currentFile ?: return
        val duration = _uiState.value.currentRecordingDuration

        viewModelScope.launch(Dispatchers.IO) {
            patchWavHeader(file, totalSamplesWritten)
        }

        val timestamp = System.currentTimeMillis()
        val dateLabel = SimpleDateFormat("MMM d, h:mm a", Locale.getDefault()).format(Date(timestamp))
        val info = RecordingInfo(
            id = UUID.randomUUID().toString(),
            timestamp = timestamp,
            durationSeconds = duration,
            filePath = file.absolutePath,
            label = dateLabel,
        )

        _uiState.update {
            it.copy(
                isRecording = false,
                currentRecordingDuration = 0,
                recordings = listOf(info) + it.recordings,
            )
        }
        saveRecordings()
        currentFile = null
        totalSamplesWritten = 0
    }

    fun playRecording(recording: RecordingInfo) {
        stopPlayback()
        val file = File(recording.filePath)
        if (!file.exists()) return

        _uiState.update { it.copy(selectedRecording = recording, isPlaying = true) }

        mediaPlayer = MediaPlayer().apply {
            setDataSource(file.absolutePath)
            setOnCompletionListener {
                _uiState.update { it.copy(isPlaying = false) }
            }
            prepare()
            start()
        }
    }

    fun stopPlayback() {
        mediaPlayer?.let { player ->
            try {
                if (player.isPlaying) player.stop()
            } catch (_: IllegalStateException) { }
            player.release()
        }
        mediaPlayer = null
        _uiState.update { it.copy(isPlaying = false) }
    }

    fun deleteRecording(id: String) {
        val recording = _uiState.value.recordings.find { it.id == id } ?: return
        if (_uiState.value.selectedRecording?.id == id) {
            stopPlayback()
        }
        File(recording.filePath).delete()
        _uiState.update { state ->
            state.copy(
                recordings = state.recordings.filter { it.id != id },
                selectedRecording = if (state.selectedRecording?.id == id) null else state.selectedRecording,
            )
        }
        saveRecordings()
    }

    fun selectRecording(recording: RecordingInfo?) {
        _uiState.update { it.copy(selectedRecording = recording) }
    }

    override fun onCleared() {
        super.onCleared()
        recordJob?.cancel()
        timerJob?.cancel()
        stopPlayback()
    }

    private fun patchWavHeader(file: File, numSamples: Int) {
        if (!file.exists()) return
        try {
            RandomAccessFile(file, "rw").use { raf ->
                val dataSize = numSamples * 2
                val fileSize = 36 + dataSize
                raf.seek(4)
                raf.write(intToLittleEndian(fileSize))
                raf.seek(40)
                raf.write(intToLittleEndian(dataSize))
            }
        } catch (_: Exception) { }
    }

    private fun intToLittleEndian(value: Int): ByteArray = byteArrayOf(
        (value and 0xFF).toByte(),
        ((value shr 8) and 0xFF).toByte(),
        ((value shr 16) and 0xFF).toByte(),
        ((value shr 24) and 0xFF).toByte(),
    )

    private fun saveRecordings() {
        val prefs = getApplication<Application>().getSharedPreferences(PREFS_NAME, 0)
        val arr = JSONArray()
        for (rec in _uiState.value.recordings) {
            val obj = JSONObject().apply {
                put("id", rec.id)
                put("timestamp", rec.timestamp)
                put("durationSeconds", rec.durationSeconds)
                put("filePath", rec.filePath)
                put("label", rec.label)
            }
            arr.put(obj)
        }
        prefs.edit().putString(KEY_RECORDINGS, arr.toString()).apply()
    }

    private fun loadRecordings() {
        val prefs = getApplication<Application>().getSharedPreferences(PREFS_NAME, 0)
        val json = prefs.getString(KEY_RECORDINGS, null) ?: return
        try {
            val arr = JSONArray(json)
            val list = mutableListOf<RecordingInfo>()
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val filePath = obj.getString("filePath")
                if (!File(filePath).exists()) continue
                list.add(
                    RecordingInfo(
                        id = obj.getString("id"),
                        timestamp = obj.getLong("timestamp"),
                        durationSeconds = obj.getInt("durationSeconds"),
                        filePath = filePath,
                        label = obj.getString("label"),
                    )
                )
            }
            _uiState.update { it.copy(recordings = list) }
        } catch (_: Exception) { }
    }
}
