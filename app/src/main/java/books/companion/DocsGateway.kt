package books.companion

import java.net.URL
import javax.net.ssl.HttpsURLConnection
import org.json.JSONArray
import org.json.JSONObject

internal const val DOC_SCOPE = "https://www.googleapis.com/auth/drive.file"
internal const val DOC_MIME = "application/vnd.google-apps.document"
internal const val PROOF_TEXT = "The garden gate opened. "
internal const val PROOF_NOTE = "[Check the timeline.]"

internal fun fileId(id: String): String {
    require(Regex("[A-Za-z0-9_-]{8,256}").matches(id))
    return id
}

internal data class Chapter(val id: String, val path: String, val text: String, val runs: List<JSONObject>)
internal fun chapters(doc: JSONObject): List<Chapter> {
    val result = mutableListOf<Chapter>()
    fun visit(tabs: JSONArray, parent: String) {
        for (i in 0 until tabs.length()) {
            val tab = tabs.getJSONObject(i)
            val properties = tab.getJSONObject("tabProperties")
            val name = parent + properties.getString("title")
            val content = tab.getJSONObject("documentTab").getJSONObject("body").getJSONArray("content")
            val runs = mutableListOf<JSONObject>()
            for (j in 0 until content.length()) {
                val elements = content.getJSONObject(j).optJSONObject("paragraph")?.optJSONArray("elements") ?: continue
                for (k in 0 until elements.length()) {
                    elements.getJSONObject(k).optJSONObject("textRun")?.let { runs.add(it) }
                }
            }
            result.add(Chapter(properties.getString("tabId"), name, runs.joinToString("") { it.optString("content") }, runs))
            tab.optJSONArray("childTabs")?.let { visit(it, "$name / ") }
        }
    }
    visit(doc.getJSONArray("tabs"), "")
    return result
}

private fun span(tab: String, from: Int, to: Int) = JSONObject()
    .put("tabId",tab).put("startIndex",from).put("endIndex",to)

internal fun proofInsert(tab: String): JSONArray {
    val words = PROOF_TEXT + PROOF_NOTE
    fun colour(from: Int, to: Int, channel: String): JSONObject {
        val rgb = JSONObject().put(channel,1.0)
        val foreground = JSONObject().put("color",JSONObject().put("rgbColor",rgb))
        return JSONObject().put("updateTextStyle",JSONObject()
            .put("range",span(tab,from,to))
            .put("textStyle",JSONObject().put("foregroundColor",foreground))
            .put("fields","foregroundColor"))
    }
    val split = 1 + PROOF_TEXT.length
    return JSONArray().put(JSONObject().put("insertText",JSONObject()
        .put("location",JSONObject().put("tabId",tab).put("index",1)).put("text",words)))
        .put(colour(1,split,"blue")).put(colour(split,1 + words.length,"red"))
}

internal fun verifiedSample(chapter: Chapter): Boolean {
    if (chapter.text != PROOF_TEXT + PROOF_NOTE + "\n") return false
    var index = 0
    for (run in chapter.runs) {
        val rgb = run.optJSONObject("textStyle")?.optJSONObject("foregroundColor")
            ?.optJSONObject("color")?.optJSONObject("rgbColor")
        for (c in run.getString("content")) {
            if (c == '\n') break
            val channel = if (index++ < PROOF_TEXT.length) "blue" else "red"
            if (rgb == null || rgb.optDouble(channel,0.0) < .99 ||
                listOf("blue","red","green").any { it != channel && rgb.optDouble(it,0.0) > .01 }) return false
        }
    }
    return index == PROOF_TEXT.length + PROOF_NOTE.length
}

internal class DocsProblem(val notice: String): Exception()
internal const val SAMPLE_TITLE = "Writer Companion · formatting test"

internal fun sampleTarget(doc: JSONObject): Chapter {
    val changed = DocsProblem("The sample file has changed. Writer Companion won’t edit it.")
    if (doc.getString("title") != SAMPLE_TITLE) throw changed
    val chapter = chapters(doc).singleOrNull() ?: throw changed
    if (verifiedSample(chapter)) return chapter
    val content = doc.getJSONArray("tabs").getJSONObject(0).getJSONObject("documentTab")
        .getJSONObject("body").getJSONArray("content")
    if (chapter.text != "\n" || chapter.runs.size != 1 || content.length() != 2 ||
        !content.getJSONObject(0).has("sectionBreak") ||
        content.getJSONObject(1).optJSONObject("paragraph")?.optJSONArray("elements")?.length() != 1)
        throw changed
    return chapter
}

internal class DocsGateway(private val token: String) {
    private val base = "https://docs.googleapis.com/v1/documents"
    private fun call(url: String, body: JSONObject? = null): JSONObject {
        val connection = URL(url).openConnection() as HttpsURLConnection
        try {
            connection.instanceFollowRedirects = false
            connection.useCaches = false
            connection.connectTimeout = 15000
            connection.readTimeout = 45000
            connection.setRequestProperty("Authorization","Bearer $token")
            if (body != null) {
                val bytes = body.toString().encodeToByteArray()
                connection.requestMethod = "POST"
                connection.doOutput = true
                connection.setFixedLengthStreamingMode(bytes.size)
                connection.setRequestProperty("Content-Type","application/json")
                connection.outputStream.use { it.write(bytes) }
            }
            when (connection.responseCode) {
                200,201 -> return JSONObject(connection.inputStream.bufferedReader().use { it.readText() })
                401,403,404 -> throw DocsProblem("Check Google access and the account you selected.")
                400,409,412 -> throw DocsProblem("Google rejected the change. Check the document before continuing.")
                else -> throw DocsProblem("Google didn’t confirm the request. Check Drive before retrying.")
            }
        } finally { connection.disconnect() }
    }
    fun owner(): String = call("https://www.googleapis.com/drive/v3/about?fields=user(permissionId)")
        .getJSONObject("user").getString("permissionId").also { require(it.isNotBlank()) }

    fun read(id: String): JSONObject = call("$base/${fileId(id)}?includeTabsContent=true")
        .also { check(it.getString("documentId") == id) }

    private fun apply(doc: JSONObject, requests: JSONArray): JSONObject {
        val control = JSONObject().put("requiredRevisionId",doc.getString("revisionId"))
        return call("$base/${fileId(doc.getString("documentId"))}:batchUpdate",
            JSONObject().put("writeControl",control).put("requests",requests))
    }

    fun finishSample(id: String): JSONObject {
        val doc = read(id)
        val target = sampleTarget(doc)
        if (verifiedSample(target)) return doc
        apply(doc, proofInsert(target.id))
        val updated = read(id)
        val result = chapters(updated).singleOrNull()
        if (result == null || target.id != result.id || !verifiedSample(result))
            throw DocsProblem("The sample was sent, but its words or colours didn’t match. Open it in Drive to review.")
        return updated
    }
    fun undoSample(id: String, tab: String, revision: String): JSONObject {
        val doc = read(id)
        if (doc.getString("revisionId") != revision || !verifiedSample(chapters(doc).single { it.id == tab }))
            throw DocsProblem("This file has changed. Undo is blocked to protect your edits.")
        val range = span(tab,1,1 + PROOF_TEXT.length + PROOF_NOTE.length)
        apply(doc, JSONArray().put(JSONObject().put("deleteContentRange",JSONObject().put("range",range))))
        return read(id)
    }
}
