package books.companion

import org.json.JSONArray
import org.json.JSONObject

// Rule is: this build writes only to Google Docs whose title ends with this text.
// Why: the real manuscript must never be written while the write path is still being proven.
internal const val TEST_SUFFIX = " — app test"

internal fun writableTitle(title: String) = title.endsWith(TEST_SUFFIX) && title.length > TEST_SUFFIX.length

internal data class ProjectDoc(val id: String, val name: String)

internal data class Project(
    val id: String,
    val name: String,
    val docs: List<ProjectDoc> = emptyList(),
    val defaultId: String = ""
)

// The Doc every chat in the project writes to.
internal fun Project.defaultDoc(): ProjectDoc? = docs.firstOrNull { it.id == defaultId } ?: docs.firstOrNull()

// Adds a Doc; the first one added becomes the default. Adding one already there only renames it.
internal fun Project.withDoc(doc: ProjectDoc): Project {
    val next = if (docs.any { it.id == doc.id }) docs.map { if (it.id == doc.id) doc else it } else docs + doc
    return copy(docs = next, defaultId = if (next.none { it.id == defaultId }) doc.id else defaultId)
}

internal fun Project.withDefault(id: String): Project = if (docs.any { it.id == id }) copy(defaultId = id) else this

internal fun Project.without(id: String): Project {
    val next = docs.filter { it.id != id }
    return copy(docs = next, defaultId = if (next.none { it.id == defaultId }) next.firstOrNull()?.id.orEmpty() else defaultId)
}

// Rule is: the Doc picked or made last becomes the project's default.
internal fun Project.withNewDefault(doc: ProjectDoc): Project = withDoc(doc).withDefault(doc.id)

// The final title of a Doc this app makes. This build only writes to titles ending with TEST_SUFFIX,
// so the suffix is added when missing. Null when the name is blank, too long or has control characters.
internal fun newDocTitle(name: String): String? {
    val base = name.trimEnd().removeSuffix(TEST_SUFFIX).trim()
    if (base.isEmpty() || base.length > 150 || base.any(Char::isISOControl)) return null
    return base + TEST_SUFFIX
}

internal fun cleanProjectName(name: String): String? = name.trim().takeIf { it.isNotEmpty() && it.length <= 80 && it.none(Char::isISOControl) }

internal fun projectsToJson(list: List<Project>): String = JSONArray().also { all ->
    for (project in list) all.put(JSONObject().put("id", project.id).put("name", project.name)
        .put("default", project.defaultId)
        .put("docs", JSONArray().also { docs ->
            for (doc in project.docs) docs.put(JSONObject().put("id", doc.id).put("name", doc.name))
        }))
}.toString()

// Anything unreadable is dropped, never guessed. A broken store gives an empty list.
internal fun projectsFromJson(text: String): List<Project> = runCatching {
    val all = JSONArray(text)
    (0 until all.length()).mapNotNull { i ->
        val item = all.getJSONObject(i)
        val id = item.getString("id")
        val name = cleanProjectName(item.getString("name"))
        if (id.isBlank() || name == null) return@mapNotNull null
        val docs = item.getJSONArray("docs").let { list ->
            (0 until list.length()).mapNotNull { j ->
                val doc = list.getJSONObject(j)
                val docId = doc.getString("id")
                if (!Regex("[A-Za-z0-9_-]{8,256}").matches(docId)) null else ProjectDoc(docId, doc.getString("name"))
            }.distinctBy { it.id }
        }
        val wanted = item.optString("default")
        Project(id, name, docs, if (docs.any { it.id == wanted }) wanted else docs.firstOrNull()?.id.orEmpty())
    }.distinctBy { it.id }
}.getOrDefault(emptyList())
