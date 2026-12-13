package books.companion.speech

import ai.moonshine.voice.JNI
import ai.moonshine.voice.Transcriber
import ai.moonshine.voice.TranscriptEvent
import android.annotation.SuppressLint
import android.content.Context
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import kotlinx.coroutines.*
import kotlinx.coroutines.channels.Channel
import java.io.File

internal class SpokenLines {
    private val lines = linkedMapOf<Long,String>()
    fun update(id: Long, text: String): String {
        lines[id] = text.trim()
        return lines.values.filter { it.isNotBlank() }.joinToString(" ")
    }
}

internal fun appendSpeech(original: String, speech: String): String {
    if (speech.isBlank()) return original
    return original + (if (original.isEmpty() || original.last().isWhitespace()) "" else " ") + speech
}

internal interface SpeechEngine {
    fun prepare()
    fun begin(onWords: (String) -> Unit)
    fun accept(samples: ShortArray)
    fun finish()
    fun release()
}

internal class LocalEnglish(private val context: Context) : SpeechEngine {
    private var decoder: Transcriber? = null
    override fun prepare() {
        if (decoder != null) return
        // Map files from private storage instead of allocating the model on the Java heap.
        val dir = File(context.noBackupFilesDir, "english-26-11-02")
        dir.mkdirs()
        val assets = context.assets
        val files = requireNotNull(assets.list("english"))
        check(files.size == 8)
        files.forEach { name ->
            val file = File(dir, name)
            if (!file.exists()) {
                val tmp = File(dir, "$name.part")
                assets.open("english/$name").use { input ->
                    tmp.outputStream().use { out -> input.copyTo(out); out.fd.sync() }
                }
                check(tmp.renameTo(file))
            }
        }
        decoder = Transcriber().apply {
            loadFromFiles(dir.absolutePath, JNI.MOONSHINE_MODEL_ARCH_SMALL_STREAMING)
            setUpdateInterval(0.32)
        }
    }
    override fun begin(onWords: (String) -> Unit) {
        val lines = SpokenLines()
        requireNotNull(decoder).apply {
            removeAllListeners()
            addListener { event ->
                val line = when (event) {
                    is TranscriptEvent.LineStarted -> event.line
                    is TranscriptEvent.LineTextChanged -> event.line
                    is TranscriptEvent.LineCompleted -> event.line
                    is TranscriptEvent.Error -> throw IllegalStateException(event.cause)
                    else -> null
                }
                if (line != null) onWords(lines.update(line.id, line.text.orEmpty()))
            }
            start()
        }
    }
    override fun accept(samples: ShortArray) {
        decoder!!.addAudio(FloatArray(samples.size) { samples[it] / 32768f }, 16000)
    }
    override fun finish() { decoder?.stop() }
    override fun release() { decoder?.close(); decoder = null }
}

@SuppressLint("MissingPermission")
internal suspend fun capture(engine: SpeechEngine, requested: () -> Boolean,
                            ready: () -> Unit, level: (Float) -> Unit) = coroutineScope {
    val input = Channel<ShortArray>(250)
    // A separate reader keeps decoding from blocking microphone reads. Never drop frames silently.
    val reader = launch(Dispatchers.IO) {
        val mono = AudioFormat.CHANNEL_IN_MONO
        val pcm = AudioFormat.ENCODING_PCM_16BIT
        val recorder = AudioRecord(MediaRecorder.AudioSource.VOICE_RECOGNITION, 16000, mono,
            pcm, maxOf(32000, AudioRecord.getMinBufferSize(16000, mono, pcm)))
        try {
            if (!requested()) return@launch
            recorder.startRecording()
            check(recorder.recordingState == AudioRecord.RECORDSTATE_RECORDING)
            ready()
            while (isActive && requested()) {
                val block = ShortArray(1600)
                val n = recorder.read(block, 0, block.size)
                check(n > 0 && recorder.activeRecordingConfiguration?.isClientSilenced != true)
                level((block.maxOf { kotlin.math.abs(it.toInt()) } / 8000f).coerceAtMost(1f))
                check(input.trySend(if(n==block.size) block else block.copyOf(n)).isSuccess)
            }
        } finally {
            recorder.release()
            input.close()
        }
    }
    try { for (block in input) engine.accept(block) }
    finally { reader.cancel() }
}
