package books.companion.speech

import android.app.Service
import android.content.Intent
import android.os.*
import kotlinx.coroutines.*
import java.util.concurrent.atomic.AtomicBoolean

class SpeechService : Service() {
    private val requested = AtomicBoolean()
    private val scope = CoroutineScope(Dispatchers.Default + SupervisorJob())
    private var started = false
    private val commands = Messenger(Handler(Looper.getMainLooper()) { msg ->
        when (msg.what) {
            Signal.START -> if (!started) {
                started = true
                requested.set(true)
                val client = msg.replyTo
                scope.launch { record(client) }
            }
            Signal.STOP -> requested.set(false)
        }
        true
    })

    override fun onBind(intent: Intent): IBinder = commands.binder

    private suspend fun record(client: Messenger) {
        fun emit(code: Int, level: Int = 0, words: String? = null) {
            client.send(Message.obtain(null, code, level, 0).apply {
                if (words != null) data = Bundle().apply { putString("words", words) }
            })
        }
        try {
            val engine = LocalEnglish(applicationContext)
            try {
                engine.prepare()
                if (requested.get()) {
                    engine.begin { emit(Signal.WORDS, words = it) }
                    try {
                        capture(engine, requested::get, { emit(Signal.READY) },
                            { emit(Signal.LEVEL, (it * 1000).toInt()) })
                    } finally { engine.finish() }
                }
            } finally { engine.release() }
            emit(Signal.DONE)
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            failure(client)
        } catch (_: LinkageError) {
            failure(client)
        } finally { requested.set(false) }
    }

    private fun failure(client: Messenger) {
        try { client.send(Message.obtain(null, Signal.FAILED)) }
        catch (_: RemoteException) { /* Editor already closed. */ }
    }

    override fun onDestroy() {
        requested.set(false)
        scope.cancel()
        super.onDestroy()
    }
}
