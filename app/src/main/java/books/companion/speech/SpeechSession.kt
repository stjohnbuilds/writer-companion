package books.companion.speech

import android.content.*
import android.os.*

internal object Signal {
    const val START = 1
    const val STOP = 2
    const val READY = 3
    const val LEVEL = 4
    const val WORDS = 5
    const val DONE = 6
    const val FAILED = 7
}

// One connection and reply address per recording. All editor callbacks run on main.
internal class SpeechSession(
    private val context: Context,
    private val onReady: () -> Unit,
    private val onLevel: (Float) -> Unit,
    private val onWords: (String) -> Unit,
    private val onEnd: (String?) -> Unit
) : ServiceConnection {
    private var remote: Messenger? = null
    private var bound = false
    private var closed = false
    private var stage = "starting"
    private val timeout = Runnable { interrupted() }
    private val handler = Handler(Looper.getMainLooper()) { msg ->
        if (!closed) when (msg.what) {
            Signal.READY -> if (stage == "starting") {
                handlerReady()
                onReady()
            }
            Signal.LEVEL -> onLevel(msg.arg1 / 1000f)
            Signal.WORDS -> onWords(msg.data.getString("words").orEmpty())
            Signal.DONE -> end(null)
            Signal.FAILED -> interrupted()
        }
        true
    }
    private fun handlerReady() {
        stage = "listening"
        handler.removeCallbacks(timeout)
    }
    fun start() {
        val intent = Intent(context, SpeechService::class.java)
        bound = try { context.bindService(intent, this, Context.BIND_AUTO_CREATE) }
                catch (_: SecurityException) { false }
        if (bound) handler.postDelayed(timeout, 60000) else interrupted()
    }
    override fun onServiceConnected(name: ComponentName, binder: IBinder) {
        if (closed) return
        remote = Messenger(binder)
        send(Signal.START)
    }
    private fun send(code: Int) {
        try {
            remote?.send(Message.obtain(null, code).apply { replyTo = Messenger(handler) })
        } catch (_: RemoteException) { interrupted() }
    }
    fun pause() {
        if (closed) return
        if (remote == null) return end(null)
        stage = "finishing"
        handler.removeCallbacks(timeout)
        handler.postDelayed(timeout, 60000)
        send(Signal.STOP)
    }
    override fun onServiceDisconnected(name: ComponentName) = interrupted()
    override fun onBindingDied(name: ComponentName) = interrupted()
    override fun onNullBinding(name: ComponentName) = interrupted()
    private fun interrupted() = end("Speech stopped while $stage. Check the last words and try again.")
    private fun end(error: String?) {
        if (closed) return
        close()
        onEnd(error)
    }
    fun close() {
        if (closed) return
        closed = true
        handler.removeCallbacksAndMessages(null)
        if (bound) context.unbindService(this)
        remote = null
    }
}
