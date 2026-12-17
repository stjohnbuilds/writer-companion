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
    private val provider: ChatProvider = ChatTransport(KeyVault(app), KeyVault(app, local = true))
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
    var recent by mutableStateOf(emptyList<Recent>()); private set
    var switching by mutableStateOf(false); private set
    var submitting by mutableStateOf(false); private set
    private val waiting = mutableStateListOf<Request>()
    private var running by mutableStateOf<Request?>(null)
    private var job: Job? = null
    private var stopped: Request? = null
    private var interruptedChat: String? = null
    var partial by mutableStateOf(""); private set
    var committing by mutableStateOf(false); private set
    private val problems = mutableStateMapOf<Long,String>()
    private data class Request(val chat: String, val model: Route, val turn: Exchange)
    val sending get() = submitting || running != null || waiting.isNotEmpty()
    val currentReply get() = running?.takeIf { it.chat == active.id && it !== stopped }?.turn?.seq
    fun queued(seq: Long) = waiting.any { it.turn.seq == seq }
    fun problem(seq: Long) = problems[seq] ?: "This reply didn’t arrive. Your question is saved."
    val editable get() = loaded && !switching && !submitting
    val canSwitch get() = editable && !busy && !saving && !failed
    var confirming by mutableStateOf(false)
    private var sendAfterSpeech = false
    private var discard = false
    val canSend get() = editable && !failed && active.text.isNotBlank()
    val hostedRoute get() = Route.entries.firstOrNull {
        it != Route.Local && it.id == preferences.getString("hosted", null)
    } ?: Route.Qwen
    private fun accountFor(model: Route) =
        preferences.getString(if (model == Route.Local) "localAccount" else "account", null).orEmpty()
    fun choose(next: Route) {
        if (sending || busy || next == route) return
        if (route != Route.Local) preferences.edit().putString("hosted",route.id).apply()
        route = next
        preferences.edit().putString("route", next.id).remove("approved").apply()
    }
    val needsApproval get() = preferences.getString("approved", null) != route.id
    fun approve() { preferences.edit().putString("approved", route.id).apply() }
    fun stopReply() {
        val request = running ?: return
        if (committing || request.chat != active.id) return
        stopped = request
        problems[request.turn.seq] = "Reply stopped."
        job?.cancel()
    }
    fun send() {
        if (!canSend || busy || needsApproval) return
        val text = active.text
        if (text.length > 48000) {
            message = "Message too long. Split it before sending."
            return
        }
        val model = route
        val turn = Exchange(text, "", model.id, accountFor(model))
        val empty = active.copy(text = "", time = System.currentTimeMillis())
        interruptedChat = null
        submitting = true
        message = null
        viewModelScope.launch {
            try {
                val saved = withContext(disk) { db.submit(turn, empty) }
                active = empty
                history = (history + saved).takeLast(100)
                if (interruptedChat == empty.id) problems[saved.seq] = "Not sent after the interruption."
                else waiting.add(Request(empty.id, model, saved))
                refreshRecent()
                startNext()
            } catch (_: Exception) {
                message = "Couldn’t save this message. It wasn’t sent."
            } finally { submitting = false }
        }
    }

    private fun startNext() {
        if (running != null || waiting.isEmpty()) return
        val request = waiting.removeAt(0)
        val (chat, model, turn) = request
        running = request
        partial = ""
        job = viewModelScope.launch(start = CoroutineStart.LAZY) {
            var problem: String? = null
            val task = coroutineContext.job
            try {
                val prior = withContext(disk) { db.historyBefore(chat, turn.seq) }
                val context = contextFor(prior, model.id, turn.account)
                check(accountFor(model) == turn.account)
                val answer = withTimeout(240000) {
                    provider.reply(model, context, turn.question) { part ->
                        viewModelScope.launch {
                            if (task.isActive && running === request && !committing) partial = part
                        }
                    }
                }
                ensureActive()
                committing = true
                partial = answer
                withContext(disk) { db.complete(chat, turn.seq, answer) }
                if (active.id == chat) history = history.map { if (it.seq == turn.seq) it.copy(answer = answer) else it }
            } catch (_: TimeoutCancellationException) { problem = "Reply timed out." }
            catch (_: CancellationException) { problem = "Reply stopped." }
            catch (error: ChatError) { problem = error.notice }
            catch (_: Exception) {
                problem = if (committing) "Couldn’t save the reply." else failure(0).notice
            } finally {
                if (stopped === request) {
                    problem = "Reply stopped."
                    stopped = null
                }
                if (problem != null) {
                    if (submitting) interruptedChat = chat
                    problems[turn.seq] = problem
                    waiting.filter { it.chat == chat }.forEach { problems[it.turn.seq] = "Not sent after the interruption." }
                    waiting.removeAll { it.chat == chat }
                }
                running = null
                committing = false
                partial = ""
                if (viewModelScope.isActive) startNext()
            }
        }
        job?.start()
    }
    private fun refreshRecent() {
        viewModelScope.launch {
            try { recent = withContext(disk) { db.recent() } }
            catch (_: Exception) { message = "Couldn’t refresh recent chats." }
        }
    }
    fun rename(id: String, title: String) {
        viewModelScope.launch {
            try {
                withContext(disk) { db.rename(id, title.trim().take(90)) }
                refreshRecent()
            } catch (_: Exception) { message = "Couldn’t rename this chat." }
        }
    }
    // Rule is: deleting a chat removes it and its messages from this phone, so the screen asks first.
    fun delete(id: String) {
        if (sending || !canSwitch) return
        val wasOpen = id == active.id
        switching = true
        viewModelScope.launch {
            try {
                withContext(disk) { db.deleteChat(id) }
                history.takeIf { wasOpen }?.forEach { problems.remove(it.seq) }
                switching = false
                if (wasOpen) open(null) else refreshRecent()
            } catch (_: Exception) {
                switching = false
                message = "Couldn’t delete this chat."
            }
        }
    }
    // The screen walk uses these to show states that need a live microphone or a live model.
    internal fun walkListening(words: String) { phase = Phase.Listening; active = active.copy(text = words); meter.value = .6f }
    internal fun walkIdle() { phase = Phase.Idle; meter.value = 0f }
    internal fun walkArriving(words: String) {
        val last = history.lastOrNull() ?: return
        running = Request(active.id, route, last)
        partial = words
    }
    internal fun walkProblem(text: String) { history.lastOrNull()?.let { problems[it.seq] = text } }
    internal fun walkArrived() { running = null; partial = "" }
    fun clearHistory() {
        if (sending || !canSwitch) return
        val id = active.id
        switching = true
        viewModelScope.launch {
            try {
                withContext(disk) { db.clearHistory(id) }
                history.forEach { problems.remove(it.seq) }
                history = emptyList()
                refreshRecent()
            } catch (_: Exception) { message = "Couldn’t clear conversation." }
            finally { switching = false }
        }
    }
    val meter = MutableStateFlow(0f)
    val busy get() = phase != Phase.Idle

    init { load() }
    fun load() {
        if (switching) return
        open(preferences.getString("chat",null))
    }
    fun select(id: String?) {
        if (canSwitch && id != active.id) open(id ?: Draft().id)
    }
    private fun open(requested: String?) {
        switching = true
        viewModelScope.launch {
            try {
                val (items, input, turns) = withContext(disk) {
                    val items = db.recent()
                    val id = requested ?: items.firstOrNull()?.id ?: Draft().id
                    Triple(items, db.current(id), db.history(id))
                }
                recent = items
                active = input
                history = turns
                preferences.edit().putString("chat",input.id).apply()
                message = null
                loaded = true
            } catch (_: Exception) { message = "Couldn’t open messages. Check device storage and try again." }
            finally { switching = false }
        }
    }
    fun edit(text: String) {
        if (!editable) return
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
                if (index == revision) {
                    failed = pending.isNotEmpty()
                    val title = history.firstOrNull()?.question ?: next.text
                    recent = listOfNotNull(if (title.isBlank()) null else Recent(next.id,title.take(90))) +
                        recent.filterNot { it.id == next.id }
                }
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
        if (!editable || busy || failed) return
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
