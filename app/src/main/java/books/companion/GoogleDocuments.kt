package books.companion

import android.app.Activity
import android.app.Application
import android.content.Intent
import android.net.Uri
import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.auth.api.identity.AuthorizationRequest
import com.google.android.gms.auth.api.identity.AuthorizationResult
import com.google.android.gms.auth.api.identity.Identity
import com.google.android.gms.common.api.Scope
import kotlinx.coroutines.*

internal enum class DocAction { Pick, Read, Create, Verify, Undo }
internal data class Preview(val title: String, val chapters: List<Pair<String,String>>)

internal class DocumentAccess(app: Application) : AndroidViewModel(app) {
    private val prefs = app.getSharedPreferences("documents",0)
    private var action: DocAction? = null
    private var chat = ""
    var busy by mutableStateOf(false); private set
    var notice by mutableStateOf(""); private set
    var preview by mutableStateOf<Preview?>(null); private set
    var linked by mutableStateOf(""); private set
    var test by mutableStateOf(prefs.getString("test","").orEmpty()); private set
    var reversible by mutableStateOf(prefs.contains("revision")); private set

    fun enter(id: String) {
        if (busy || chat == id) return
        chat = id
        notice = ""
        preview = null
        linked = prefs.getString("file.$chat","").orEmpty()
    }
    fun unlink() {
        prefs.edit().remove("file.$chat").remove("owner.$chat").apply()
        linked = ""
        notice = ""
        preview = null
    }
    fun forgetTest() {
        prefs.edit().remove("test").remove("testOwner").remove("tab").remove("revision").apply()
        test = ""
        reversible = false
        notice = ""
    }
    fun begin(next: DocAction): AuthorizationRequest {
        check(!busy && chat.isNotEmpty())
        action = next
        busy = true
        notice = ""
        val builder = AuthorizationRequest.builder().setRequestedScopes(listOf(Scope(DOC_SCOPE)))
            .setOptOutIncludingGrantedScopes(true)
        if (next == DocAction.Pick) {
            builder.setPrompt(AuthorizationRequest.Prompt.CONSENT or AuthorizationRequest.Prompt.SELECT_ACCOUNT)
                .addResourceParameter(AuthorizationRequest.ResourceParameter.PICKER_OAUTH_TRIGGER, "true")
                .addResourceParameter(AuthorizationRequest.ResourceParameter.PICKER_MIMETYPES, DOC_MIME)
        } else if (next == DocAction.Create) builder.setPrompt(AuthorizationRequest.Prompt.SELECT_ACCOUNT)
        return builder.build()
    }
    fun abort(text: String) {
        action = null
        busy = false
        notice = text
    }
    fun finish(result: AuthorizationResult) {
        val task = action ?: return
        action = null
        val token = result.accessToken
        if (token.isNullOrBlank() || DOC_SCOPE !in result.grantedScopes) return abort("Google access wasn’t granted.")
        val picked = result.tokenResponseParams?.getString("picked_file_ids").orEmpty()
        val api = DocsGateway(token)
        viewModelScope.launch {
            try {
                val owner = withContext(Dispatchers.IO) { api.owner() }
                if (task == DocAction.Pick || task == DocAction.Read) {
                    val id = if (task == DocAction.Pick) {
                        runCatching { fileId(picked) }.getOrNull() ?: throw DocsProblem("Select one Google Doc.")
                    } else {
                        if (owner != prefs.getString("owner.$chat",null)) throw DocsProblem("Choose the original Google account.")
                        linked
                    }
                    val value = withContext(Dispatchers.IO) {
                        val doc = api.read(id)
                        Preview(doc.getString("title"), chapters(doc).map { it.path to it.text.trim().take(240) })
                    }
                    prefs.edit().putString("file.$chat",id).putString("owner.$chat",owner).apply()
                    linked = id
                    preview = value
                    notice = "Read successfully. Nothing sent to the model."
                } else {
                    val id = if (task == DocAction.Create) {
                        check(test.isEmpty())
                        val created = withContext(Dispatchers.IO) { api.create() }
                        test = created
                        check(withContext(Dispatchers.IO) {
                            prefs.edit().putString("test",created).putString("testOwner",owner)
                                .remove("revision").remove("tab").commit()
                        })
                        created
                    } else {
                        if (owner != prefs.getString("testOwner",null)) throw DocsProblem("Use the account that created this test.")
                        test
                    }
                    val doc = withContext(Dispatchers.IO) {
                        when (task) {
                            DocAction.Create -> api.writeSample(id) { tab ->
                                check(prefs.edit().putString("tab",tab).commit())
                            }
                            DocAction.Undo -> api.undoSample(id, prefs.getString("tab","").orEmpty(),
                                prefs.getString("revision","").orEmpty())
                            else -> api.read(id)
                        }
                    }
                    val tab = prefs.getString("tab","")
                    val list = chapters(doc)
                    val sample = list.singleOrNull { it.id == tab }
                    val verified = list.size == 2 && list.first().text == "\n" && sample != null && verifiedSample(sample)
                    val revision = doc.getString("revisionId")
                    if (verified && task == DocAction.Create) {
                        prefs.edit().putString("revision", revision).apply()
                    }
                    reversible = verified && prefs.getString("revision",null) == revision
                    notice = when {
                        verified -> "Verified blue text and a red bracketed note in Chapter 1."
                        task == DocAction.Undo && sample?.text == "\n" -> "Test text removed and checked."
                        else -> "The sample differs from the expected text. Check the test file."
                    }
                    if (!reversible) prefs.edit().remove("revision").apply()
                }
            } catch (e: CancellationException) { throw e }
            catch (e: DocsProblem) { notice = e.notice }
            catch (_: Exception) { notice = "Unable to confirm the result. Check Google Drive before trying again." }
            finally { busy = false }
        }
    }
}

@Composable
internal fun GoogleDocuments(chat: String, state: DocumentAccess, back: () -> Unit) {
    val activity = LocalActivity.current as ComponentActivity
    LaunchedEffect(chat, state.busy) { state.enter(chat) }
    val client = remember(activity) { Identity.getAuthorizationClient(activity) }
    val error = "Google couldn’t connect. Check Play services and your test account."
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) {
        if (it.resultCode != Activity.RESULT_OK) state.abort("Cancelled. No new access.")
        else try { state.finish(client.getAuthorizationResultFromIntent(it.data)) }
        catch (_: Exception) { state.abort(error) }
    }
    fun authorize(action: DocAction) {
        if (state.busy) return
        try {
            client.authorize(state.begin(action)).addOnSuccessListener { result ->
                try {
                    if (result.hasResolution()) launcher.launch(IntentSenderRequest.Builder(requireNotNull(result.pendingIntent)).build())
                    else state.finish(result)
                } catch (_: Exception) { state.abort(error) }
            }.addOnFailureListener { state.abort(error) }.addOnCanceledListener { state.abort("Cancelled.") }
        } catch (_: Exception) { state.abort(error) }
    }
    fun open(id: String) {
        try { activity.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://docs.google.com/document/d/${fileId(id)}/edit"))) }
        catch (_: Exception) { state.abort("No app could open the document.") }
    }
    if (state.busy) {
        LinearProgressIndicator(Modifier.fillMaxWidth())
        Text("Checking with Google…")
        return
    }
    if (state.notice.isNotEmpty()) Text(state.notice)
    Text("This chat can preview one chosen document. The model can’t see it.")
    NavigationRow(if (state.linked.isEmpty()) "Choose document" else "Change document") { authorize(DocAction.Pick) }
    if (state.linked.isNotEmpty()) {
        state.preview?.let { item ->
            Text(item.title, style = MaterialTheme.typography.titleMedium)
            var selected by remember(item) { mutableIntStateOf(0) }
            var expanded by remember { mutableStateOf(false) }
            item.chapters.getOrNull(selected)?.let { chapter ->
                Box {
                    OutlinedButton(onClick = { expanded = true }) { Text(chapter.first + "  ▾") }
                    DropdownMenu(expanded, { expanded = false }) {
                        item.chapters.forEachIndexed { index, value ->
                            DropdownMenuItem(text = { Text(value.first) }, onClick = { selected = index; expanded = false })
                        }
                    }
                }
                Text(chapter.second.ifEmpty { "No paragraph text" })
            }
        }
        TextButton(onClick = { authorize(DocAction.Read) }) { Text("Refresh preview") }
        TextButton(onClick = { open(state.linked) }) { Text("Open in Google Docs") }
        TextButton(onClick = state::unlink) { Text("Unlink from chat") }
    }
    HorizontalDivider()
    if (state.test.isEmpty()) {
        Text("Create a separate Google Doc to check blue dictation and red notes.")
        NavigationRow("Create test document") { authorize(DocAction.Create) }
    } else {
        TextButton(onClick = { open(state.test) }) { Text("Open test document") }
        TextButton(onClick = { authorize(DocAction.Verify) }) { Text("Check formatting") }
        if (state.reversible) TextButton(onClick = { authorize(DocAction.Undo) }) { Text("Undo test text") }
        TextButton(onClick = state::forgetTest) { Text("Forget test · keep file in Drive") }
    }
    TextButton(onClick = back) { Text("Back") }
}
