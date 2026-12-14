package books.companion

import java.io.BufferedReader
import java.io.IOException
import java.net.URL
import javax.net.ssl.HttpsURLConnection
import kotlinx.coroutines.*
import org.json.JSONArray
import org.json.JSONObject

internal enum class Route(val label: String, val id: String) {
    Qwen("Qwen 4 35B A3B", "qwen/qwen4-35b-a3b"),
    Kimi("Kimi K3", "moonshotai/kimi-k3"),
    Claude("Claude Sonnet 5.5", "anthropic/claude-sonnet-5.5"),
    Local("Local", "local")
}

internal data class Exchange(val question: String, val answer: String, val model: String, val account: String, val seq: Long = 0)

internal fun contextFor(history: List<Exchange>, model: String, account: String): List<Exchange> {
    var remaining = 16000
    return history.asReversed().asSequence().takeWhile { it.model == model && it.account == account }
        .filter { it.answer.isNotBlank() }.take(8).takeWhile {
            remaining -= it.question.length + it.answer.length
            remaining >= 0
        }.toList().reversed()
}

internal class ChatError(val notice: String) : IOException()

internal fun failure(code: Int) = ChatError(when (code) {
    401 -> "Check your OpenRouter key in Settings."
    402 -> "OpenRouter needs more credit or a higher key limit."
    403, 404 -> "Model unavailable. Check the model and provider privacy settings."
    429 -> "OpenRouter is busy. Try again later."
    400, 413 -> "OpenRouter rejected this request. Check the model or try a shorter message."
    else -> "No complete reply. Check your connection before trying again."
})

private fun message(role: String, text: String) = JSONObject().put("role", role).put("content", text)

internal fun requestBody(route: Route, history: List<Exchange>, question: String, selected: String = route.id): JSONObject {
    val messages = JSONArray().put(message("system",
        "You are Writer Manager, a concise writing assistant in a chat. You cannot access or change files. " +
        "Never claim to save or edit a document. Preserve author wording. Never invent prose on the author's behalf. " +
        "Put suggested manuscript wording or notes in square brackets. Ask when an instruction is ambiguous."))
    history.forEach {
        messages.put(message("user", it.question)).put(message("assistant", it.answer))
    }
    messages.put(message("user", question))
    return JSONObject().put("model", selected).put("stream", true).put("messages", messages)
        .put("max_tokens", 4096)
        .apply { if (route != Route.Local) put("provider", JSONObject().put("data_collection", "deny").put("allow_fallbacks", false)) }
        .apply { if (route == Route.Qwen) put("preset", "@preset/writer-companion") }
}

internal fun readReply(reader: BufferedReader, route: Route, expected: String = route.id, publish: (String) -> Unit): String {
    val text = StringBuilder()
    var verified = false
    var finished = false
    var last = 0L
    while (true) {
        val line = reader.readLine() ?: throw failure(0)
        if (!line.startsWith("data:")) continue
        val data = line.substring(5).trim()
        if (data == "[DONE]") break
        val chunk = JSONObject(data)
        if (chunk.has("error")) throw failure(chunk.optJSONObject("error")?.optInt("code") ?: 0)
        if (!chunk.isNull("model")) {
            if (chunk.getString("model") != expected) throw ChatError("Unexpected model. Check Settings before sending again.")
            verified = true
        }
        val choice = chunk.optJSONArray("choices")?.optJSONObject(0) ?: continue
        if (choice.has("error")) throw failure(0)
        val delta = choice.optJSONObject("delta")
        if (delta != null && !delta.isNull("content")) text.append(delta.getString("content"))
        if (text.length > 100000) throw failure(0)
        if (!choice.isNull("finish_reason")) {
            if (choice.getString("finish_reason") != "stop") throw ChatError("Reply cut short. Your message is still here.")
            finished = true
        }
        val now = System.nanoTime()
        if (verified && text.isNotEmpty() && now - last > 70000000L) {
            publish(text.toString())
            last = now
        }
    }
    if (!verified || !finished || text.isBlank()) throw failure(0)
    return text.toString()
}

internal fun interface ChatProvider {
    suspend fun reply(model: Route, history: List<Exchange>, question: String, publish: (String) -> Unit): String
}

internal class ChatTransport(private val hosted: KeyVault, private val local: KeyVault) : ChatProvider {
    override suspend fun reply(model: Route, history: List<Exchange>, question: String,
                               publish: (String) -> Unit): String = withContext(Dispatchers.IO) {
        val profile = if (model == Route.Local) {
            try { local.read()?.let(LocalServers::parse)?.active } catch (_: Exception) { null }
                ?: throw ChatError("Set up Local in Settings → Connections.")
        } else null
        val key = profile?.token ?: (try { hosted.read() } catch (_: Exception) { null }
            ?: throw ChatError("Add your OpenRouter key in Settings → Connections."))
        val selected = profile?.model ?: model.id
        val bytes = requestBody(model, history, question, selected).toString().encodeToByteArray()
        val base = profile?.base ?: "https://openrouter.ai/api/v1"
        val connection = URL("$base/chat/completions").openConnection() as HttpsURLConnection
        connection.apply {
            instanceFollowRedirects = false
            useCaches = false
            connectTimeout = 15000
            readTimeout = 90000
            requestMethod = "POST"
            doOutput = true
            setFixedLengthStreamingMode(bytes.size)
            if (key.isNotEmpty()) setRequestProperty("Authorization", "Bearer $key")
            setRequestProperty("Content-Type", "application/json")
            setRequestProperty("Accept", "text/event-stream")
        }
        val watcher = launch(start = CoroutineStart.UNDISPATCHED) {
            try { awaitCancellation() } finally { connection.disconnect() }
        }
        try {
            ensureActive()
            connection.outputStream.use { it.write(bytes) }
            val code = connection.responseCode
            if (profile != null && code != 200) throw ChatError("Check your local model, address and server key.")
            if (code != 200) throw failure(code)
            connection.inputStream.bufferedReader().use { readReply(it, model, selected) { part ->
                ensureActive()
                publish(part)
            } }
        } finally {
            watcher.cancel()
        }
    }
}
