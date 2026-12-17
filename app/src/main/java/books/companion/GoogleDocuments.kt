package books.companion

import android.app.Application
import androidx.compose.runtime.*
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.auth.api.identity.AuthorizationRequest
import com.google.android.gms.auth.api.identity.AuthorizationResult
import com.google.android.gms.common.api.Scope
import kotlinx.coroutines.*

// Everything the app does with Google Docs is one of these jobs. Each needs Google's permission step first.
internal sealed interface DocJob {
    data object PickDoc : DocJob                       // add an existing Doc to the project, via Google's picker
    data class MakeDoc(val title: String) : DocJob     // make a new Doc in a folder the author browses to and picks
    data object Chapters : DocJob                      // list the chapter tabs of the project's default Doc
    data class Send(val text: String, val tab: String) : DocJob   // add one paragraph to the end of a chapter tab
    data object Undo : DocJob                          // take that paragraph back out
}

internal data class Part(val id: String, val path: String)

// Owns the link between chats, projects and Google Docs.
//   chat -> project (or none) -> that project's Docs, one of them the default.
// A chat in a project writes to the project's default Doc. The Doc picked, made or chosen last is the default.
internal class DocumentAccess(app: Application) : AndroidViewModel(app) {
    private val prefs = app.getSharedPreferences("documents",0)
    private var job: DocJob? = null
    private var chat = ""

    // Step 1 slot: swap this for the real cleaner later. The pass-through returns the dictation unchanged.
    var cleaner: Cleaner = PassThrough

    var busy by mutableStateOf(false); private set
    var notice by mutableStateOf(""); private set
    var problem by mutableStateOf(false); private set                       // the notice reports a failure, not a result
    private var lastSent by mutableStateOf(prefs.getString("sent.last","").orEmpty())  // Doc and text of the latest send
    // True when exactly this text already went to the chosen Doc, so a second tap cannot add it twice.
    fun alreadySent(text: String) = doc != null && lastSent == "${doc?.id}|${text.hashCode()}"
    var projects by mutableStateOf(projectsFromJson(prefs.getString("projects","").orEmpty())); private set
    var projectId by mutableStateOf(""); private set
    var chapterList by mutableStateOf<List<Part>>(emptyList()); private set // loaded on request, not stored
    var chapter by mutableStateOf<Part?>(null); private set                  // the one remembered for the default Doc
    var reversible by mutableStateOf(false); private set                     // a send can still be taken back

    val project: Project? get() = projects.firstOrNull { it.id == projectId }
    val doc: ProjectDoc? get() = project?.defaultDoc()

    init {
        // Older builds kept a single Doc link per chat and a fixed-text sample. Both are retired.
        val old = prefs.all.keys.filter {
            it.startsWith("file.") || it.startsWith("doc.") || it.startsWith("tab.") ||
                (it.startsWith("owner.") && !it.startsWith("owner.project."))
        } + listOf("test","testOwner","tab","revision")
        val clean = prefs.edit()
        old.forEach { clean.remove(it) }
        clean.apply()
        reversible = prefs.contains("undo.doc")
    }

    // ---- which chat, which project, which Doc ----

    fun enter(id: String) {
        if (busy || chat == id) return
        chat = id
        notice = ""
        projectId = prefs.getString("project.$chat","").orEmpty()
        refresh()
    }
    // An empty id takes the chat out of its project.
    fun attach(id: String) {
        if (busy || chat.isEmpty() || (id.isNotEmpty() && projects.none { it.id == id })) return
        val edit = prefs.edit()
        if (id.isEmpty()) edit.remove("project.$chat") else edit.putString("project.$chat",id)
        edit.apply()
        projectId = id
        notice = ""
        refresh()
    }
    fun createProject(name: String): Boolean {
        val clean = cleanProjectName(name) ?: return false
        if (busy || chat.isEmpty() || projects.any { it.name.equals(clean,true) }) return false
        val made = Project(java.util.UUID.randomUUID().toString(), clean)
        saveProjects(projects + made)
        attach(made.id)
        return true
    }
    // The chat's Doc drop-down: choosing a Doc makes it the project's default.
    fun useDoc(id: String) {
        val current = project ?: return
        if (busy) return
        saveProjects(projects.map { if (it.id == current.id) it.withDefault(id) else it })
        notice = ""
        refresh()
    }
    // Takes a Doc out of the project. The Doc itself stays in Drive.
    fun removeDoc(id: String) {
        val current = project ?: return
        if (busy) return
        saveProjects(projects.map { if (it.id == current.id) it.without(id) else it })
        refresh()
    }
    fun chooseChapter(part: Part) {
        val current = doc ?: return
        prefs.edit().putString("chapter.id.${current.id}",part.id).putString("chapter.name.${current.id}",part.path).apply()
        chapter = part
    }
    fun forgetUndo() {
        prefs.edit().remove("undo.doc").remove("undo.tab").remove("undo.owner").remove("undo.revision")
            .remove("undo.from").remove("undo.to").remove("undo.before").apply()
        reversible = false
        notice = ""
    }

    private fun saveProjects(list: List<Project>) {
        prefs.edit().putString("projects",projectsToJson(list)).apply()
        projects = list
    }
    // Re-reads what depends on the chat and its default Doc.
    private fun refresh() {
        chapterList = emptyList()
        chapter = doc?.let { d ->
            prefs.getString("chapter.id.${d.id}",null)?.let { Part(it, prefs.getString("chapter.name.${d.id}","").orEmpty()) }
        }
    }
    // Also called by the screen walk test to give a project its Docs without Google sign-in.
    internal fun addDoc(inProject: String, added: ProjectDoc, owner: String) {
        saveProjects(projects.map { if (it.id == inProject) it.withNewDefault(added) else it })
        prefs.edit().putString("owner.project.$inProject",owner).apply()
        refresh()
    }

    // ---- Google permission step and the work after it ----

    fun begin(next: DocJob): AuthorizationRequest {
        check(!busy && chat.isNotEmpty())
        when (next) {
            DocJob.PickDoc, is DocJob.MakeDoc -> require(project != null)
            DocJob.Chapters -> require(doc != null)
            is DocJob.Send -> require(next.text.isNotBlank() && next.tab.isNotEmpty() && doc != null && !reversible)
            DocJob.Undo -> require(reversible)
        }
        job = next
        busy = true
        notice = ""
        problem = false
        val builder = AuthorizationRequest.builder().setRequestedScopes(listOf(Scope(DOC_SCOPE)))
            .setOptOutIncludingGrantedScopes(true)
        val prompt = AuthorizationRequest.Prompt.CONSENT or AuthorizationRequest.Prompt.SELECT_ACCOUNT
        when (next) {
            DocJob.PickDoc -> builder.setPrompt(prompt)
                .addResourceParameter(AuthorizationRequest.ResourceParameter.PICKER_OAUTH_TRIGGER, "true")
                .addResourceParameter(AuthorizationRequest.ResourceParameter.PICKER_MIMETYPES, DOC_MIME)
            is DocJob.MakeDoc -> builder.setPrompt(prompt)   // Google's picker lets the user browse their folders and pick one
                .addResourceParameter(AuthorizationRequest.ResourceParameter.PICKER_OAUTH_TRIGGER, "true")
                .addResourceParameter(AuthorizationRequest.ResourceParameter.PICKER_MIMETYPES, FOLDER_MIME)
                .addResourceParameter(AuthorizationRequest.ResourceParameter.PICKER_ALLOW_FOLDER_SELECTION, "true")
            is DocJob.Send -> builder.setPrompt(AuthorizationRequest.Prompt.SELECT_ACCOUNT)
            else -> {}
        }
        return builder.build()
    }
    fun abort(text: String) {
        job = null
        busy = false
        notice = text
        problem = text.isNotEmpty()
    }
    // The screen walk uses these two to show states that need a signed-in Google account.
    internal fun walkChapters(parts: List<Part>) { chapterList = parts; notice = ""; problem = false }
    internal fun walkSent(text: String) {
        reversible = true; problem = false; lastSent = "${doc?.id}|${text.hashCode()}"
        notice = "Added to the end of “${chapter?.path ?: "Chapter 2"}”."
    }
    internal fun walkRemoved() { forgetUndo(); lastSent = ""; problem = false; notice = "Sent text removed." }
    internal fun walkBusy(on: Boolean) { busy = on }

    fun finish(result: AuthorizationResult) {
        val task = job ?: return
        job = null
        val token = result.accessToken
        if (token.isNullOrBlank() || DOC_SCOPE !in result.grantedScopes) return abort("Google access wasn’t granted.")
        val picked = result.tokenResponseParams?.getString("picked_file_ids").orEmpty()
        val api = DocsGateway(token)
        val target = doc?.id.orEmpty()
        val inProject = projectId
        viewModelScope.launch {
            try {
                val owner = withContext(Dispatchers.IO) { api.owner() }
                val stored = prefs.getString("owner.project.$inProject",null)
                // Adding the project's first Doc fixes the account. After that only that account is accepted.
                if (task is DocJob.PickDoc || task is DocJob.MakeDoc) {
                    if (stored != null && stored != owner) throw DocsProblem("Use the Google account you used for this project’s other Docs.")
                } else if (task !is DocJob.Undo && stored != owner) throw DocsProblem("Choose the original Google account.")
                when (task) {
                    DocJob.PickDoc -> {
                        val id = runCatching { fileId(picked) }.getOrNull() ?: throw DocsProblem("Select one Google Doc.")
                        val title = withContext(Dispatchers.IO) { api.read(id).getString("title") }
                        addDoc(inProject, ProjectDoc(id,title), owner)
                        notice = "Added “$title” and made it the default."
                    }
                    is DocJob.MakeDoc -> {
                        val folder = runCatching { fileId(picked) }.getOrNull() ?: throw DocsProblem("Choose one Drive folder.")
                        val id = withContext(Dispatchers.IO) { api.createDoc(task.title,folder) }
                        addDoc(inProject, ProjectDoc(id,task.title), owner)
                        notice = "Made “${task.title}” in the folder you chose and set it as the default."
                    }
                    DocJob.Chapters -> {
                        chapterList = withContext(Dispatchers.IO) { chapters(api.read(target)).map { Part(it.id,it.path) } }
                    }
                    is DocJob.Send -> {
                        val pieces = withContext(Dispatchers.IO) { piecesFromCleaned(cleaner.clean(task.text).trim()) }
                        if (pieces.isEmpty()) throw DocsProblem("There is nothing to send.")
                        val sent = withContext(Dispatchers.IO) { api.send(target,task.tab,pieces) }
                        prefs.edit().putString("undo.doc",target).putString("undo.tab",task.tab).putString("undo.owner",owner)
                            .putString("undo.revision",sent.revision).putInt("undo.from",sent.from).putInt("undo.to",sent.to)
                            .putInt("undo.before",sent.before).apply()
                        reversible = true
                        val place = chapterList.firstOrNull { it.id == task.tab }?.path ?: chapter?.path
                        notice = if (place.isNullOrEmpty()) "Added to the end of the Doc." else "Added to the end of “$place”."
                        lastSent = "$target|${task.text.hashCode()}"
                        prefs.edit().putString("sent.last", lastSent).apply()
                    }
                    DocJob.Undo -> {
                        if (owner != prefs.getString("undo.owner",null))
                            throw DocsProblem("Choose the Google account that sent the text.")
                        val sent = DocsGateway.Sent(prefs.getString("undo.revision","").orEmpty(),
                            prefs.getInt("undo.from",0), prefs.getInt("undo.to",0), prefs.getInt("undo.before",0))
                        val inDoc = prefs.getString("undo.doc","").orEmpty()
                        val inTab = prefs.getString("undo.tab","").orEmpty()
                        withContext(Dispatchers.IO) { api.undo(inDoc,inTab,sent) }
                        forgetUndo()
                        lastSent = ""
                        prefs.edit().remove("sent.last").apply()
                        notice = "Sent text removed."
                    }
                }
            } catch (e: CancellationException) { throw e }
            catch (e: DocsProblem) { notice = e.notice; problem = true }
            catch (_: org.json.JSONException) { notice = "Google returned an unexpected document layout. No further changes made."; problem = true }
            catch (_: java.io.IOException) { notice = "Lost contact with Google. Reconnect and try again."; problem = true }
            catch (_: Exception) { notice = "Couldn’t finish this step. Open the file in Drive to check it."; problem = true }
            finally { busy = false }
        }
    }
}
