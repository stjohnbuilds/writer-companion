package books.companion

import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test

class DocsTest {
    private fun tab(id: String, text: String): JSONObject {
        val element = JSONObject().put("textRun", JSONObject().put("content", text))
        val paragraph = JSONObject().put("paragraph", JSONObject().put("elements",JSONArray().put(element)))
        val body = JSONObject().put("content", JSONArray().put(JSONObject().put("sectionBreak",JSONObject())).put(paragraph))
        return JSONObject().put("tabProperties",JSONObject().put("tabId",id).put("title","Scene"))
            .put("documentTab",JSONObject().put("body",body))
    }

    @Test fun nestedAndRepeated() {
        val parent = tab("a","\n").put("childTabs",JSONArray().put(tab("b","🌱\n")))
        val items = chapters(JSONObject().put("tabs",JSONArray().put(parent).put(tab("c","\n"))))
        assertEquals(listOf("a","b","c"), items.map { it.id })
        assertEquals("Scene / Scene",items[1].path)
        assertEquals("🌱\n", items[1].text)
        for (invalid in listOf("onefile,twofiles","../other","", "id?secret"))
            assertTrue(runCatching { fileId(invalid) }.isFailure)
    }

    @Test fun bothColoursAndExactWordingRequired() {
        val transcript = "Test 🌱\n" + "line ".repeat(2000) + "end"
        val batch = proofInsert("target",transcript)
        val words = batch.getJSONObject(0).getJSONObject("insertText").getString("text")
        val runs = (1..2).map {
            val style = batch.getJSONObject(it).getJSONObject("updateTextStyle")
            val range = style.getJSONObject("range")
            assertEquals("target",range.getString("tabId"))
            val part = words.substring(range.getInt("startIndex")-1,range.getInt("endIndex")-1)
            JSONObject().put("content",part).put("textStyle",style.getJSONObject("textStyle"))
        }
        val sample = Chapter("target","Test",words+"\n",listOf(runs[0],JSONObject().put("content"," "),runs[1],JSONObject().put("content","\n")))
        assertTrue(verifiedSample(sample, transcript))
        assertFalse(verifiedSample(sample.copy(text=words.replace("[","")+"\n"), transcript))
        runs[1].put("textStyle",runs[0].getJSONObject("textStyle"))
        assertFalse(verifiedSample(sample, transcript))
    }

    @Test fun resumeOnlyTheOriginalBlankSample() {
        fun doc(text: String) = JSONObject().put("title",SAMPLE_TITLE)
            .put("tabs",JSONArray().put(tab("t.0",text)))
        assertEquals("t.0",sampleTarget(doc("\n"),"example").id)
        val extra = doc("\n")
        extra.getJSONArray("tabs").put(tab("t.1","\n"))
        val table = doc("\n")
        table.getJSONArray("tabs").getJSONObject(0).getJSONObject("documentTab")
            .getJSONObject("body").getJSONArray("content").put(JSONObject().put("table",JSONObject()))
        for (changed in listOf(extra,table,doc("Edit\n"),doc("\n").put("title","Renamed"))) {
            assertTrue(runCatching { sampleTarget(changed,"example") }.exceptionOrNull() is DocsProblem)
        }
    }
}
