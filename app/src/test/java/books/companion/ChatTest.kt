package books.companion

import org.junit.Assert.*
import org.junit.Test
import java.io.StringReader

class ChatTest {
    private val model = Route.Qwen
    private val sample = Exchange("One", "Two", model.id, "session")
    private fun context(vararg turns: Exchange) = contextFor(turns.toList(), model.id, "session")
    private val start = """data: {"model":"${model.id}","choices":[{"delta":{"content":"Hello"}}]}"""
    private val end = """data: {"choices":[{"delta":{"content":" there"},"finish_reason":"stop"}]}"""
    private fun read(vararg lines: String) = readReply(StringReader(lines.joinToString("\n")).buffered(), model) {}

    @Test fun sameProviderOnly() {
        assertEquals(listOf(sample), context(sample, sample.copy(model = Route.Kimi.id), sample))
        assertTrue(context(sample, sample.copy(account = "another")).isEmpty())
        assertTrue(context(sample.copy(question = "a".repeat(16001))).isEmpty())
        assertEquals(8, contextFor(List(12) { sample }, model.id, "session").size)
    }
    @Test fun incompleteMessagesStayOutOfContext() {
        val pending = sample.copy(question = "Next", answer = "")
        assertEquals(listOf(sample), context(sample, pending))
        assertEquals(emptyList<Exchange>(), context(sample, pending.copy(account = "other")))
        assertEquals(emptyList<Exchange>(), context(sample, pending.copy(model = Route.Kimi.id)))
        assertEquals(listOf(sample, sample), context(sample, pending, sample))
    }
    @Test fun exactTextAndNoFallback() {
        val text = "line\n[idea] 🪶"
        for (route in Route.entries.filterNot { it == Route.Local }) {
            val body = requestBody(route, listOf(sample), text)
            assertEquals(route.id, body.getString("model"))
            assertEquals(route == Route.Qwen, body.has("preset"))
            assertFalse(body.getJSONObject("provider").getBoolean("allow_fallbacks"))
            assertEquals("deny", body.getJSONObject("provider").getString("data_collection"))
            assertEquals(text, body.getJSONArray("messages").getJSONObject(3).getString("content"))
        }
    }
    @Test fun acceptsOnlyCompleteReply() {
        assertEquals("Hello there", read(": keepalive", start, "", end, "data: [DONE]"))
        for (lines in listOf(listOf(start), listOf(start, end), listOf(start, "data: [DONE]"),
            listOf(start.replace(model.id, Route.Kimi.id), end, "data: [DONE]"),
            listOf(start, end.replace("stop", "length"), "data: [DONE]"),
            listOf(start, """data: {"error":{"code":402,"message":"sensitive"}}"""))) {
            val failure = assertThrows(ChatError::class.java) { read(*lines.toTypedArray()) }
            assertFalse(failure.notice.contains("sensitive"))
        }
    }
    @Test fun safeFailures() {
        assertTrue(failure(401).notice.contains("key"))
        assertTrue(failure(402).notice.contains("credit"))
        assertTrue(failure(403).notice.contains("privacy"))
        assertTrue(failure(429).notice.contains("busy"))
    }
}
