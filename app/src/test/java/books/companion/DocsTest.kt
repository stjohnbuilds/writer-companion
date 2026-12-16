package books.companion

import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test

class DocsTest {
    private fun tab(id: String, text: String): JSONObject {
        val element = JSONObject().put("textRun", JSONObject().put("content", text))
        val paragraph = JSONObject().put("endIndex", 1 + text.length)
            .put("paragraph", JSONObject().put("elements",JSONArray().put(element)))
        val body = JSONObject().put("content", JSONArray().put(JSONObject().put("sectionBreak",JSONObject())).put(paragraph))
        return JSONObject().put("tabProperties",JSONObject().put("tabId",id).put("title","Scene"))
            .put("documentTab",JSONObject().put("body",body))
    }

    // Plays the append requests onto a plain model of the tab, so the builder and the read-back
    // check can be tested together without Google.
    private fun simulate(before: Chapter, ins: Insertion): Chapter {
        val text = before.text.dropLast(1) + ins.text + "\n"
        val styles = Array(text.length) { JSONObject() }
        for (k in 0 until ins.requests.length()) {
            val update = ins.requests.getJSONObject(k).optJSONObject("updateTextStyle") ?: continue
            val range = update.getJSONObject("range")
            val wanted = update.getJSONObject("textStyle")
            for (at in range.getInt("startIndex") - 1 until range.getInt("endIndex") - 1) {
                for (field in update.getString("fields").split(",")) {
                    if (wanted.has(field)) styles[at].put(field, wanted.get(field)) else styles[at].remove(field)
                }
            }
        }
        val runs = mutableListOf<JSONObject>()
        for (at in text.indices) {
            val last = runs.lastOrNull()
            if (last != null && last.getJSONObject("textStyle").toString() == styles[at].toString())
                last.put("content", last.getString("content") + text[at])
            else runs.add(JSONObject().put("content", text[at].toString()).put("textStyle", JSONObject(styles[at].toString())))
        }
        return Chapter(before.id, before.path, text, runs, 1 + text.length, true)
    }

    private fun before() = Chapter("t.1", "Scene", "Old line\n",
        listOf(JSONObject().put("content", "Old line\n")), 10, false)

    private fun recolour(chapter: Chapter, word: String, mark: Mark) = chapter.copy(runs = chapter.runs.map { run ->
        if (!run.getString("content").contains(word)) run else JSONObject(run.toString()).put("textStyle",
            JSONObject().put("foregroundColor", JSONObject().put("color", JSONObject().put("rgbColor",
                JSONObject().put("red", mark.red).put("green", mark.green).put("blue", mark.blue)))))
    })

    @Test fun nestedAndRepeated() {
        val parent = tab("a","\n").put("childTabs",JSONArray().put(tab("b","🌱\n")))
        val items = chapters(JSONObject().put("tabs",JSONArray().put(parent).put(tab("c","\n"))))
        assertEquals(listOf("a","b","c"), items.map { it.id })
        assertEquals("Scene / Scene",items[1].path)
        assertEquals("🌱\n", items[1].text)
        assertEquals(1 + "🌱\n".length, items[1].end)
        assertTrue(items[0].lastEmpty)
        assertFalse(items[1].lastEmpty)
        for (invalid in listOf("onefile,twofiles","../other","", "id?secret"))
            assertTrue(runCatching { fileId(invalid) }.isFailure)
    }

    private fun hex(mark: Mark) = "%02x%02x%02x".format(
        Math.round(mark.red * 255).toInt(), Math.round(mark.green * 255).toInt(), Math.round(mark.blue * 255).toInt())

    @Test fun agreedColours() {
        assertEquals("12338c", hex(Mark.Dictated))
        assertEquals("8e5bd6", hex(Mark.Changed))
        assertEquals("e0559b", hex(Mark.Add))
        assertEquals("f4a6c8", hex(Mark.Cut))
        assertEquals(listOf(Mark.Cut), Mark.entries.filter { it.strike })
    }

    @Test fun step2TagsBecomeColours() {
        assertEquals(listOf(Piece("She ", Mark.Dictated), Piece("dull", Mark.Cut), Piece(" lantern.", Mark.Dictated)),
            piecesFromProofread("She {--dull--} lantern."))
        assertEquals(listOf(Piece("A ", Mark.Dictated), Piece("bright", Mark.Add), Piece(" lantern.", Mark.Dictated)),
            piecesFromProofread("A {++bright++} lantern."))
        // a swap is the old words cut, then the new words added
        assertEquals(listOf(Piece("A ", Mark.Dictated), Piece("dull", Mark.Cut), Piece("bright", Mark.Add), Piece(" lantern.", Mark.Dictated)),
            piecesFromProofread("A {~~dull~>bright~~} lantern."))
        // step 1's brackets pass through; marks that never close stay plain text
        assertEquals(listOf(Piece("[and ran]", Mark.Changed), Piece(" {--open", Mark.Dictated)),
            piecesFromProofread("[and ran] {--open"))
        assertEquals(listOf(Piece("a {--cut--} b", Mark.Dictated)), piecesFromCleaned("a {--cut--} b"))
        assertEquals(listOf(Piece("x", Mark.Cut), Piece("y", Mark.Add)), piecesFromProofread("{--x--}{++y++}"))
    }

    @Test fun newDocIsMadeInOneChosenFolder() {
        val body = createDocBody("Chapter notes$TEST_SUFFIX", "folderId1234")
        assertEquals("Chapter notes$TEST_SUFFIX", body.getString("name"))
        assertEquals(DOC_MIME, body.getString("mimeType"))
        assertEquals(listOf("folderId1234"), (0 until body.getJSONArray("parents").length()).map { body.getJSONArray("parents").getString(it) })
        assertTrue(runCatching { createDocBody("x$TEST_SUFFIX", "") }.isFailure)
        assertTrue(runCatching { createDocBody("x$TEST_SUFFIX", "a,b") }.isFailure)
    }

    @Test fun bracketsBecomeChangedPieces() {
        assertEquals(listOf(Piece("She walked ", Mark.Dictated), Piece("[and ran]", Mark.Changed), Piece(" home.", Mark.Dictated)),
            piecesFromCleaned("She walked [and ran] home."))
        assertEquals(listOf(Piece("a ", Mark.Dictated), Piece("[b]", Mark.Changed), Piece(" c [d", Mark.Dictated)),
            piecesFromCleaned("a [b] c [d"))
        assertEquals(listOf(Piece("[x][y]", Mark.Changed)), piecesFromCleaned("[x][y]"))
        assertTrue(piecesFromCleaned("").isEmpty())
        assertEquals("raw words", PassThrough.clean("raw words"))
    }

    @Test fun appendGoesAtTheEndOfTheTabInOneInsert() {
        val pieces = piecesFromCleaned("She walked [and ran] home.")
        val ins = appendRequests("t.1", 10, false, pieces)
        assertEquals(9, ins.from)
        assertEquals("\nShe walked [and ran] home.\n", ins.text)
        assertEquals(9 + ins.text.length, ins.to)
        val insert = ins.requests.getJSONObject(0).getJSONObject("insertText")
        assertEquals(9, insert.getJSONObject("location").getInt("index"))
        assertEquals("t.1", insert.getJSONObject("location").getString("tabId"))
        assertEquals(ins.text, insert.getString("text"))
        // an empty last paragraph needs no extra line break in front
        val empty = appendRequests("t.1", 3, true, piecesFromCleaned("Hello"))
        assertEquals("Hello\n", empty.text)
        assertEquals(2, empty.from)
        assertTrue(runCatching { appendRequests("t.1", 10, false, emptyList()) }.isFailure)
        assertTrue(runCatching { appendRequests("t.1", 10, false, piecesFromCleaned("a\u0007b")) }.isFailure)
    }

    @Test fun readBackNeedsExactWordsAndEveryColour() {
        val pieces = listOf(Piece("She picked up the ", Mark.Dictated), Piece("dull", Mark.Cut), Piece(" ", Mark.Dictated),
            Piece("bright", Mark.Add), Piece(" [and silent] ", Mark.Changed), Piece("lantern.", Mark.Dictated))
        val ins = appendRequests("t.1", 10, false, pieces)
        val after = simulate(before(), ins)
        assertTrue(verifiedAppend(before(), after, ins, pieces))
        // a changed word, a wrong colour, a lost strike-through, or a stray strike-through each fail
        assertFalse(verifiedAppend(before(), after.copy(text = after.text.replace("bright", "brisk")), ins, pieces))
        assertFalse(verifiedAppend(before(), recolour(after, "[and silent]", Mark.Dictated), ins, pieces))
        assertFalse(verifiedAppend(before(), recolour(after, "bright", Mark.Cut), ins, pieces))
        val noStrike = after.copy(runs = after.runs.map { run ->
            if (run.getString("content") != "dull") run
            else JSONObject(run.toString()).put("textStyle", JSONObject(run.getJSONObject("textStyle").toString()).put("strikethrough", false))
        })
        assertFalse(verifiedAppend(before(), noStrike, ins, pieces))
        val struck = after.copy(runs = after.runs.map { run ->
            if (!run.getString("content").startsWith("She picked")) run
            else JSONObject(run.toString()).put("textStyle", JSONObject(run.getJSONObject("textStyle").toString()).put("strikethrough", true))
        })
        assertFalse(verifiedAppend(before(), struck, ins, pieces))
        // older text must be untouched
        assertFalse(verifiedAppend(before(), after.copy(text = after.text.replace("Old", "Odd")), ins, pieces))
    }

    @Test fun onlyTestCopiesAreWritable() {
        assertTrue(writableTitle("Book Draft$TEST_SUFFIX"))
        assertFalse(writableTitle("Book Draft"))
        assertFalse(writableTitle(TEST_SUFFIX))
        assertFalse(writableTitle("Draft — app test copy"))
    }
}
