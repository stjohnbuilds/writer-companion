package books.companion

import android.app.Application
import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import androidx.compose.runtime.*
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import java.util.UUID
import java.util.concurrent.Executors

internal data class Draft(val id: String = UUID.randomUUID().toString(), val text: String = "",
                          val time: Long = System.currentTimeMillis())

private class Notebook(app: Application) : SQLiteOpenHelper(app, "notebook.db", null, 1) {
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("CREATE TABLE drafts(id TEXT PRIMARY KEY, body TEXT NOT NULL, changed INTEGER NOT NULL)")
    }
    override fun onUpgrade(db: SQLiteDatabase, old: Int, new: Int) = error("Unsupported notebook version")
    fun load(): List<Draft> = readableDatabase.rawQuery(
        "SELECT id,body,changed FROM drafts ORDER BY changed DESC", null
    ).use { cursor ->
        buildList { while(cursor.moveToNext()) add(Draft(cursor.getString(0), cursor.getString(1), cursor.getLong(2))) }
    }
    fun write(draft: Draft) {
        val data = ContentValues().apply {
            put("id", draft.id)
            put("body", draft.text)
            put("changed", draft.time)
        }
        writableDatabase.replaceOrThrow("drafts", null, data)
    }
    fun delete(id: String) { writableDatabase.delete("drafts", "id=?", arrayOf(id)) }
}

internal enum class Phase { Idle, Preparing, Listening, Finishing }

internal class Writer(app: Application) : AndroidViewModel(app) {
    private val db = Notebook(app)
    private val disk = Executors.newSingleThreadExecutor().asCoroutineDispatcher()
    private val engine: SpeechEngine = LocalEnglish(app)
    private var recordingJob: Job? = null
    private val wantsMic = java.util.concurrent.atomic.AtomicBoolean()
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
        if (!busy) return
        wantsMic.set(false)
        phase = Phase.Finishing
    }
    fun record() {
        if (!loaded || busy || failed) return
        val original = active.text
        beforeSpeech = null
        message = null
        phase = Phase.Preparing
        wantsMic.set(true)
        recordingJob = viewModelScope.launch {
            try {
                withContext(Dispatchers.Default) {
                    engine.prepare()
                    if (!wantsMic.get()) return@withContext
                    engine.begin { words ->
                        viewModelScope.launch(Dispatchers.Main.immediate) {
                            val next = appendSpeech(original, words)
                            if (active.text != next) {
                                beforeSpeech = original
                                edit(next, false)
                            }
                        }
                    }
                    try {
                        capture(engine, wantsMic::get, {
                            viewModelScope.launch {
                                if (wantsMic.get()) {
                                    listeningSince = android.os.SystemClock.elapsedRealtime()
                                    phase = Phase.Listening
                                }
                            }
                        }, { meter.value = it })
                    } finally { engine.finish() }
                }
            } catch (e: CancellationException) { throw e }
            catch (_: Exception) { message = "Recording interrupted. Check the last words and microphone access." }
            catch (_: LinkageError) { message = "Speech is unavailable on this device. You can still type." }
            finally {
                wantsMic.set(false)
                meter.value = 0f
                phase = Phase.Idle
            }
        }
    }
    override fun onCleared() {
        wantsMic.set(false)
        val last = recordingJob
        disk.executor.execute {
            runBlocking { last?.join() }
            engine.release()
            db.close()
        }
        disk.close()
    }
}
