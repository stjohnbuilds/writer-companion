package books.companion

import java.net.URL
import javax.net.ssl.HttpsURLConnection
import org.json.JSONArray
import org.json.JSONObject

internal const val DOC_SCOPE = "https://www.googleapis.com/auth/drive.file"
internal const val DOC_MIME = "application/vnd.google-apps.document"
internal const val FOLDER_MIME = "application/vnd.google-apps.folder"

internal fun fileId(id: String): String {
    require(Regex("[A-Za-z0-9_-]{8,256}").matches(id))
    return id
}

internal data class Chapter(val id: String, val path: String, val text: String, val runs: List<JSONObject>,
    val end: Int = 0, val lastEmpty: Boolean = false)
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
            val last = if (content.length() > 0) content.getJSONObject(content.length() - 1) else JSONObject()
            val lastText = last.optJSONObject("paragraph")?.optJSONArray("elements")?.let { items ->
                (0 until items.length()).joinToString("") { items.getJSONObject(it).optJSONObject("textRun")?.optString("content").orEmpty() }
            }
            result.add(Chapter(properties.getString("tabId"), name, runs.joinToString("") { it.optString("content") }, runs,
                last.optInt("endIndex"), lastText == "\n"))
            tab.optJSONArray("childTabs")?.let { visit(it, "$name / ") }
        }
    }
    visit(doc.getJSONArray("tabs"), "")
    return result
}

private fun span(tab: String, from: Int, to: Int) = JSONObject()
    .put("tabId",tab).put("startIndex",from).put("endIndex",to)

internal class DocsProblem(val notice: String): Exception()

// The Drive request that makes an empty Doc inside one folder. A Doc is never made without a folder.
internal fun createDocBody(title: String, folder: String): JSONObject = JSONObject()
    .put("name", title).put("mimeType", DOC_MIME).put("parents", JSONArray().put(fileId(folder)))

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

    // Makes an empty Doc in the chosen folder and returns its id.
    fun createDoc(title: String, folder: String): String =
        call("https://www.googleapis.com/drive/v3/files?fields=id", createDocBody(title, folder)).getString("id")

    fun read(id: String): JSONObject = call("$base/${fileId(id)}?includeTabsContent=true")
        .also { check(it.getString("documentId") == id) }

    private fun apply(doc: JSONObject, requests: JSONArray): JSONObject {
        val control = JSONObject().put("requiredRevisionId",doc.getString("revisionId"))
        return call("$base/${fileId(doc.getString("documentId"))}:batchUpdate",
            JSONObject().put("writeControl",control).put("requests",requests))
    }

    // What a successful write leaves behind, so it can be taken back while nothing else has changed.
    internal data class Sent(val revision: String, val from: Int, val to: Int, val before: Int)

    // Appends one paragraph to a tab. Refuses any Doc whose title does not end with TEST_SUFFIX,
    // writes in one revision-guarded request, then reads it back and checks words and colours.
    fun send(id: String, tab: String, pieces: List<Piece>): Sent {
        val doc = read(id)
        if (!writableTitle(doc.getString("title")))
            throw DocsProblem("This build only writes to test copies. Their titles end with “$TEST_SUFFIX”.")
        val before = chapters(doc).firstOrNull { it.id == tab }
            ?: throw DocsProblem("That chapter tab is gone. Reload the chapters and choose again.")
        if (before.end < 2) throw DocsProblem("Google returned an unexpected document layout. No changes made.")
        val ins = appendRequests(before.id, before.end, before.lastEmpty, pieces)
        apply(doc, ins.requests)
        val updated = read(id)
        val after = chapters(updated).firstOrNull { it.id == tab }
        if (after == null || !verifiedAppend(before, after, ins, pieces))
            throw DocsProblem("The text was sent, but its words or colours didn’t match. Open the Doc to review it.")
        return Sent(updated.getString("revisionId"), ins.from, ins.to, before.text.length)
    }

    // Removes exactly the paragraph that send() added, and only if the Doc has not changed since.
    fun undo(id: String, tab: String, sent: Sent) {
        val doc = read(id)
        if (!writableTitle(doc.getString("title")) || doc.getString("revisionId") != sent.revision)
            throw DocsProblem("This file has changed. Undo is blocked to protect your edits.")
        if (chapters(doc).none { it.id == tab }) throw DocsProblem("That chapter tab is gone. Undo is blocked.")
        val range = span(tab, sent.from, sent.to)
        apply(doc, JSONArray().put(JSONObject().put("deleteContentRange", JSONObject().put("range", range))))
        val after = chapters(read(id)).firstOrNull { it.id == tab }
        if (after == null || after.text.length != sent.before)
            throw DocsProblem("Open the Doc to check whether the text was removed.")
    }
}
