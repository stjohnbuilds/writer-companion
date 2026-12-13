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
    var active by mutableStateOf(Draft()); private set
    var loaded by mutableStateOf(false); private set
    var saving by mutableStateOf(false); private set
    var failed by mutableStateOf(false); private set
    var message by mutableStateOf<String?>(null)
    var phase by mutableStateOf(Phase.Idle); private set
    private val provider: ChatProvider = OpenRouter(KeyVault(app))
    private val preferences = app.getSharedPreferences("chat", 0)
    var darkMode by mutableStateOf(preferences.getBoolean("dark", false))
        private set
    fun changeTheme(dark: Boolean) {
        darkMode = dark
        preferences.edit().putBoolean("dark", dark).apply()
    }
    var route by mutableStateOf(Route.entries.firstOrNull { it.id == preferences.getString("route", null) } ?: Route.Qwen)
        private set
    var history by mutableStateOf(emptyList<Exchange>()); private set
    var partial by mutableStateOf(""); private set
    var sending by mutableStateOf(false); private set
    var committing by mutableStateOf(false); private set
    private var job: Job? = null
    var confirming by mutableStateOf(false)
    private var sendAfterSpeech = false
    private var discard = false
    val canSend get() = loaded && !failed && !sending && active.text.isNotBlank()
    fun choose(next: Route) {
        if (sending || busy || next == route) return
        route = next
        preferences.edit().putString("route", next.id).remove("approved").apply()
    }
    val needsApproval get() = preferences.getString("approved", null) != route.id
    fun approve() { preferences.edit().putString("approved", route.id).apply() }
    fun stopReply() {
        if (!committing) job?.cancel()
    }
    fun send() {
        if (!canSend || busy || needsApproval) return
        val text = active.text
        if (text.length > 48000) {
            message = "Message too long. Split it before sending."
            return
        }
        val model = route
        val account = preferences.getString("account", null).orEmpty()
        val context = contextFor(history, model.id, account)
        sending = true
        message = null
        partial = ""
        job = viewModelScope.launch {
            val request = coroutineContext.job
            try {
                withContext(disk) { db.write(active) }
                if (failed) throw ChatError("Save failed. Retry saving before sending.")
                val answer = withTimeout(240000) {
                    provider.reply(model, context, text) { part ->
                        viewModelScope.launch { if (request.isActive && job === request && !committing) partial = part }
                    }
                }
                ensureActive()
                committing = true
                partial = answer
                val turn = Exchange(text, answer, model.id, account)
                val empty = active.copy(text = "", time = System.currentTimeMillis())
                withContext(disk) { db.complete(turn, empty) }
                active = empty
                history = (history + turn).takeLast(100)
            } catch (_: TimeoutCancellationException) { message = "Reply timed out. Your message is still here." }
            catch (_: CancellationException) { message = "Stopped. Your message is still here." }
            catch (error: ChatError) { message = error.notice }
            catch (_: Exception) {
                message = if (committing) "Couldn’t save the reply. Check device storage." else failure(0).notice
            } finally {
                sending = false
                committing = false
                if (message == null) partial = ""
            }
        }
    }
    fun clearHistory() {
        if (sending || busy || saving) return
        saving = true
        viewModelScope.launch {
            try {
                withContext(disk) { db.clearHistory() }
                history = emptyList()
                partial = ""
            } catch (_: Exception) { message = "Couldn’t clear conversation." }
            finally { saving = false }
        }
    }
    val meter = MutableStateFlow(0f)
    val busy get() = phase != Phase.Idle

    init { load() }
    fun load() {
        viewModelScope.launch {
            try {
                history = withContext(disk) { db.history() }
                active = withContext(disk) { db.current() } ?: Draft()
                loaded = true
            } catch (_: Exception) { message = "Couldn’t open messages. Check device storage and try again." }
        }
    }
    fun edit(text: String) {
        if (sending) return
        active = active.copy(text = text, time = System.currentTimeMillis())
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
    fun cancelSpeech() {
        discard = true
        sendAfterSpeech = false
        pause()
    }
    fun requestSend() {
        if (!canSend) return
        if (busy) {
            sendAfterSpeech = true
            pause()
        } else if (needsApproval) confirming = true
        else send()
    }
    fun pause() {
        if (!busy || phase == Phase.Finishing) return
        phase = Phase.Finishing
        session?.pause()
    }
    fun record() {
        if (!loaded || busy || failed || sending) return
        discard = false
        val original = active.text
        message = null
        phase = Phase.Preparing
        val nextSession = SpeechSession(getApplication(), onReady = {
            phase = Phase.Listening
        }, onLevel = { meter.value = it }, onWords = { words ->
            val next = appendSpeech(original, words)
            if (active.text != next) {
                edit(next)
            }
        }, onEnd = { error ->
            session = null
            message = error
            meter.value = 0f
            phase = Phase.Idle
            val complete = sendAfterSpeech
            sendAfterSpeech = false
            if (discard) edit(original)
            else if (error == null && complete) requestSend()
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
