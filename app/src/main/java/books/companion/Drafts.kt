package books.companion

import android.app.Application
import books.companion.speech.SpeechSession
import books.companion.speech.appendSpeech
import androidx.compose.runtime.*
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import java.util.concurrent.Executors

internal enum class Phase { Idle, Preparing, Listening, Finishing }

internal class Writer(app: Application) : AndroidViewModel(app) {
    private val db = Notebook(app)
    private val disk = Executors.newSingleThreadExecutor().asCoroutineDispatcher()
    private var session: SpeechSession? = null
    private var revision = 0L
    private val pending = mutableMapOf<String,Draft>()
    var drafts by mutableStateOf(listOf<Draft>()); private set
    var active by mutableStateOf(Draft()); private set
    var loaded by mutableStateOf(false); private set
    var saving by mutableStateOf(false); private set
    var failed by mutableStateOf(false); private set
    var message by mutableStateOf<String?>(null)
    var phase by mutableStateOf(Phase.Idle); private set
    var listeningSince = 0L; private set
    val meter = MutableStateFlow(0f)
    var beforeSpeech by mutableStateOf<String?>(null); private set
    val busy get() = phase != Phase.Idle

    init { load() }
    fun load() {
        viewModelScope.launch {
            try {
                drafts = withContext(disk) { db.load() }
                active = drafts.firstOrNull() ?: Draft()
                loaded = true
            } catch (_: Exception) { message = "Couldn’t open drafts. Check device storage and try again." }
        }
    }
    fun select(draft: Draft) {
        if (busy || failed || saving) return
        active = draft
        beforeSpeech = null
        message = null
    }
    fun edit(text: String, typed: Boolean = true) {
        if (typed) beforeSpeech = null
        active = active.copy(text = text, time = System.currentTimeMillis())
        drafts = listOf(active) + drafts.filterNot { it.id == active.id }
        store()
    }
    fun store() {
        val next = active
        val index = ++revision
        saving = true
        pending[next.id] = next
        viewModelScope.launch {
            try {
                withContext(disk) { db.write(next) }
                if (pending[next.id] === next) pending.remove(next.id)
                if (index == revision) failed = pending.isNotEmpty()
            } catch (_: Exception) { failed = true }
            finally { if (index == revision) saving = false }
        }
    }
    fun delete() {
        if (busy || saving || failed) return
        saving = true
        val target = active
        viewModelScope.launch {
            try {
                withContext(disk) { db.delete(target.id) }
                drafts = drafts.filterNot { it.id == target.id }
                active = drafts.firstOrNull() ?: Draft()
                beforeSpeech = null
                message = null
            } catch (_: Exception) { message = "Couldn’t delete this draft." }
            finally { saving = false }
        }
    }
    fun pause() {
        if (!busy || phase == Phase.Finishing) return
        phase = Phase.Finishing
        session?.pause()
    }
    fun record() {
        if (!loaded || busy || failed) return
        val original = active.text
        beforeSpeech = null
        message = null
        phase = Phase.Preparing
        val nextSession = SpeechSession(getApplication(), onReady = {
            listeningSince = android.os.SystemClock.elapsedRealtime()
            phase = Phase.Listening
        }, onLevel = { meter.value = it }, onWords = { words ->
            val next = appendSpeech(original, words)
            if (active.text != next) {
                beforeSpeech = original
                edit(next, false)
            }
        }, onEnd = { error ->
            session = null
            message = error
            meter.value = 0f
            phase = Phase.Idle
        })
        session = nextSession
        nextSession.start()
    }
    override fun onCleared() {
        session?.close()
        disk.executor.execute { db.close() }
        disk.close()
    }
}
