package books.companion

import org.json.JSONArray
import org.json.JSONObject

// The four kinds of text in a manuscript Doc, as plain text colours (never suggested edits).
// The colours are final and are kept here, in one place.
internal enum class Mark(hex: Int, val strike: Boolean = false) {
    Dictated(0x12338c),        // the author's dictated words: dark blue
    Changed(0x8E5BD6),         // step 1's changes and additions, written in [square brackets]: purple
    Cut(0xF4A6C8, true),       // step 2: a suggested cut: faded pink with a line through it
    Add(0xE0559B);             // step 2: a suggested addition or swap: bright pink

    val red = (hex shr 16 and 255) / 255.0
    val green = (hex shr 8 and 255) / 255.0
    val blue = (hex and 255) / 255.0
}

internal data class Piece(val text: String, val mark: Mark)

// Step 1 (the cleaner) takes the raw dictation and returns the story text. Anything it changed
// or added is wrapped in [square brackets]; everything outside brackets is the author's words.
// The slot is empty for now: the pass-through returns the dictation untouched.
internal fun interface Cleaner { fun clean(raw: String): String }
internal val PassThrough = Cleaner { it }

// Step 1 writes only [square brackets]. Step 2 writes tags: {--cut--}, {++add++} and {~~old~>new~~}
// for a swap, and may also pass through step 1's brackets already in the scene.
private val BRACKETS = Regex("\\[[^\\]]*\\]")
private val TAGS = Regex("\\[[^\\]]*\\]|\\{--(.*?)--\\}|\\{\\+\\+(.*?)\\+\\+\\}|\\{~~(.*?)~>(.*?)~~\\}",
    RegexOption.DOT_MATCHES_ALL)

// Splits marked text into coloured pieces. Text outside any mark is the author's own (dark blue).
// A bracket pair becomes a Changed piece, brackets included. A cut becomes a Cut piece, an addition
// an Add piece, and a swap a Cut piece (the old words) followed by an Add piece (the new words).
// A mark with no closing part stays plain text.
private fun scan(text: String, pattern: Regex): List<Piece> {
    val out = mutableListOf<Piece>()
    fun add(part: String, mark: Mark) {
        if (part.isEmpty()) return
        val last = out.lastOrNull()
        if (last != null && last.mark == mark) out[out.size - 1] = Piece(last.text + part, mark) else out.add(Piece(part, mark))
    }
    var at = 0
    for (hit in pattern.findAll(text)) {
        add(text.substring(at, hit.range.first), Mark.Dictated)
        fun group(i: Int) = if (i < hit.groups.size) hit.groups[i]?.value else null
        val cut = group(1)
        val addition = group(2)
        val old = group(3)
        when {
            cut != null -> add(cut, Mark.Cut)
            addition != null -> add(addition, Mark.Add)
            old != null -> { add(old, Mark.Cut); add(group(4).orEmpty(), Mark.Add) }
            else -> add(hit.value, Mark.Changed)
        }
        at = hit.range.last + 1
    }
    add(text.substring(at), Mark.Dictated)
    return out
}

// Step 1's output: brackets only.
internal fun piecesFromCleaned(cleaned: String): List<Piece> = scan(cleaned, BRACKETS)

// Step 2's output: tags and brackets. The app can colour it; applying it to a finished scene is not built.
internal fun piecesFromProofread(tagged: String): List<Piece> = scan(tagged, TAGS)

// Where the new paragraph goes and what it holds. `from` and `to` are Google Docs indexes.
internal data class Insertion(val from: Int, val to: Int, val lead: String, val text: String, val requests: JSONArray)

private fun range(tab: String, from: Int, to: Int) = JSONObject()
    .put("tabId", tab).put("startIndex", from).put("endIndex", to)

private fun colour(mark: Mark) = JSONObject().put("color", JSONObject().put("rgbColor",
    JSONObject().put("red", mark.red).put("green", mark.green).put("blue", mark.blue)))

// Appends one new paragraph at the end of a tab. `end` is the end index of the tab's body and
// `lastEmpty` says whether its last paragraph is already empty. The inserted text always ends with
// its own newline, so the tab's original final newline is never restyled and undo restores it.
internal fun appendRequests(tab: String, end: Int, lastEmpty: Boolean, pieces: List<Piece>): Insertion {
    require(end >= 2 && pieces.isNotEmpty())
    val body = pieces.joinToString("") { it.text }
    require(body.isNotBlank() && body.none { it.isISOControl() && it != '\n' })
    val lead = if (lastEmpty) "" else "\n"
    val text = lead + body + "\n"
    val from = end - 1
    val to = from + text.length
    val requests = JSONArray()
        .put(JSONObject().put("insertText", JSONObject()
            .put("location", JSONObject().put("tabId", tab).put("index", from)).put("text", text)))
        .put(JSONObject().put("updateTextStyle", JSONObject()
            .put("range", range(tab, from, to))
            .put("textStyle", JSONObject().put("strikethrough", false).put("bold", false)
                .put("italic", false).put("underline", false))
            .put("fields", "strikethrough,bold,italic,underline")))
        .put(JSONObject().put("updateParagraphStyle", JSONObject()
            .put("range", range(tab, from, to))
            .put("paragraphStyle", JSONObject().put("namedStyleType", "NORMAL_TEXT"))
            .put("fields", "namedStyleType")))
    var at = from + lead.length
    for (piece in pieces) {
        val style = JSONObject().put("foregroundColor", colour(piece.mark))
        if (piece.mark.strike) style.put("strikethrough", true)
        requests.put(JSONObject().put("updateTextStyle", JSONObject()
            .put("range", range(tab, at, at + piece.text.length))
            .put("textStyle", style)
            .put("fields", if (piece.mark.strike) "foregroundColor,strikethrough" else "foregroundColor")))
        at += piece.text.length
    }
    return Insertion(from, to, lead, text, requests)
}

private fun near(a: Double, b: Double) = kotlin.math.abs(a - b) < 0.02

// Read-back check after a write. `before` is the tab as it was; `after` is the tab as read back.
// Passes only if the text is exactly the old text plus the new paragraph, and every character of the
// new words carries its colour (and strike-through only for Cut) with no bold, italic or underline.
internal fun verifiedAppend(before: Chapter, after: Chapter, ins: Insertion, pieces: List<Piece>): Boolean {
    if (after.id != before.id || before.text.isEmpty()) return false
    val expected = before.text.dropLast(1) + ins.text + "\n"
    if (after.text != expected || after.runs.joinToString("") { it.optString("content") } != after.text) return false
    val expectedMark = ArrayList<Mark?>()
    repeat(ins.lead.length) { expectedMark.add(null) }
    for (piece in pieces) repeat(piece.text.length) { expectedMark.add(piece.mark) }
    expectedMark.add(null)
    val start = before.text.length - 1
    var index = 0
    for (run in after.runs) {
        val style = run.optJSONObject("textStyle") ?: JSONObject()
        val rgb = style.optJSONObject("foregroundColor")?.optJSONObject("color")?.optJSONObject("rgbColor")
        for (c in run.optString("content")) {
            val offset = index++ - start
            if (offset < 0 || offset >= expectedMark.size) continue
            val mark = expectedMark[offset] ?: continue
            if (c == '\n') continue
            if (rgb == null || !near(rgb.optDouble("red", 0.0), mark.red) ||
                !near(rgb.optDouble("green", 0.0), mark.green) || !near(rgb.optDouble("blue", 0.0), mark.blue)) return false
            if (style.optBoolean("strikethrough", false) != mark.strike || style.optBoolean("bold", false) ||
                style.optBoolean("italic", false) || style.optBoolean("underline", false)) return false
        }
    }
    return index == after.text.length
}
