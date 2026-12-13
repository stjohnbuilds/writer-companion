package books.companion

import books.companion.speech.*

import java.nio.ByteBuffer
import java.nio.ByteOrder

// Debug build only. Uses a generated test clip, never microphone or stored drafts.
class AudioCheck : android.app.Activity() {
    override fun onCreate(state: android.os.Bundle?) {
        super.onCreate(state)
        Thread {
            val engine = LocalEnglish(applicationContext)
            val samples = ByteBuffer.wrap(assets.open("check.pcm").use { it.readBytes() })
                .order(ByteOrder.LITTLE_ENDIAN).asShortBuffer()
            engine.prepare()
            repeat(2) {
                engine.begin { text -> android.util.Log.i("ClipTest", text) }
                samples.rewind()
                while (samples.hasRemaining()) {
                    val frame = ShortArray(minOf(1600, samples.remaining()))
                    samples.get(frame)
                    engine.accept(frame)
                }
                engine.finish()
            }
            engine.release()
            android.util.Log.i("ClipTest", "Finished")
            finish()
        }.start()
    }
}
