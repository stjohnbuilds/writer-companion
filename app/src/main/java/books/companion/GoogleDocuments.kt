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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.SecureFlagPolicy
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

internal enum class DocAction { Pick, Read, Resume, Undo }
internal data class Preview(val title: String, val chapters: List<Pair<String,String>>)

internal class DocumentAccess(app: Application) : AndroidViewModel(app) {
    private val prefs = app.getSharedPreferences("documents",0)
    private var action: DocAction? = null
    private var pendingText = ""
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
    fun begin(next: DocAction, transcript: String): AuthorizationRequest {
        check(!busy && chat.isNotEmpty())
        if (next == DocAction.Resume) {
            require(transcript.isNotBlank() && test.isNotBlank() && !reversible)
            pendingText = transcript
        }
        action = next
        busy = true
        notice = ""
        val builder = AuthorizationRequest.builder().setRequestedScopes(listOf(Scope(DOC_SCOPE)))
            .setOptOutIncludingGrantedScopes(true)
        if (next == DocAction.Pick) {
            builder.setPrompt(AuthorizationRequest.Prompt.CONSENT or AuthorizationRequest.Prompt.SELECT_ACCOUNT)
                .addResourceParameter(AuthorizationRequest.ResourceParameter.PICKER_OAUTH_TRIGGER, "true")
                .addResourceParameter(AuthorizationRequest.ResourceParameter.PICKER_MIMETYPES, DOC_MIME)
        } else if (next == DocAction.Resume) builder.setPrompt(AuthorizationRequest.Prompt.SELECT_ACCOUNT)
        return builder.build()
    }
    fun abort(text: String) {
        action = null
        pendingText = ""
        busy = false
        notice = text
    }
    fun finish(result: AuthorizationResult) {
        val task = action ?: return
        action = null
        val transcript = pendingText
        pendingText = ""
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
                    if (owner != prefs.getString("testOwner",null))
                        throw DocsProblem("Choose the Google account that created the sample.")
                    val id = test
                    check(id.isNotEmpty() && id != linked)
                    if (task == DocAction.Resume) {
                        val doc = withContext(Dispatchers.IO) { api.finishSample(id, transcript) }
                        val tab = chapters(doc).single().id
                        prefs.edit().putString("tab",tab).putString("revision",doc.getString("revisionId")).apply()
                        reversible = true
                        notice = "Saved in Google Docs. Your words and both colours match."
                    } else {
                        val doc = withContext(Dispatchers.IO) {
                            api.undoSample(id,prefs.getString("tab","").orEmpty(),
                                prefs.getString("revision","").orEmpty())
                        }
                        if (chapters(doc).singleOrNull()?.text != "\n")
                            throw DocsProblem("Open the sample in Drive to check whether the text was removed.")
                        forgetTest()
                        notice = "Sample text removed. The empty file stays in Drive."
                    }
                }
            } catch (e: CancellationException) { throw e }
            catch (e: DocsProblem) { notice = e.notice }
            catch (_: org.json.JSONException) { notice = "Google returned an unexpected document layout. No further changes made." }
            catch (_: java.io.IOException) { notice = "Lost contact with Google. Reconnect and try again." }
            catch (_: Exception) { notice = "Couldn’t finish this step. Open the file in Drive to check it." }
            finally { busy = false }
        }
    }
}

@Composable
internal fun SampleSend(vm: Writer, state: DocumentAccess) {
    var review by rememberSaveable { mutableStateOf(false) }
    val text = vm.active.text
    if (state.test.isNotEmpty() && !state.reversible && !vm.busy && text.isNotBlank()) {
        OutlinedButton(onClick = {
            state.enter(vm.active.id)
            state.abort("")
            review = true
        }, enabled = vm.canSwitch && !state.busy) { Text("Send to test Doc") }
    }
    if (review) {
        val close = { if (!state.busy) review = false }
        Dialog(onDismissRequest = close, properties = DialogProperties(
            securePolicy = SecureFlagPolicy.SecureOn, dismissOnClickOutside = false)) {
            Surface(shape = MaterialTheme.shapes.extraLarge) {
                Column(Modifier.verticalScroll(rememberScrollState()).padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Google Docs",style = MaterialTheme.typography.titleLarge)
                    GoogleDocuments(vm.active.id, state, close, text)
                }
            }
        }
    }
}

@Composable
internal fun GoogleDocuments(chat: String, state: DocumentAccess, back: () -> Unit, transcript: String? = null) {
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
            client.authorize(state.begin(action, transcript.orEmpty())).addOnSuccessListener { result ->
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
        Text(if (transcript == null) "Checking with Google…" else "Checking the test document…")
        return
    }
    if (state.notice.isNotEmpty()) Text(state.notice)
    if (transcript != null && state.test.isEmpty()) {
        TextButton(onClick = back) { Text("Close") }
        return
    }
    if (state.reversible) {
        NavigationRow("Open in Google Docs") { open(state.test) }
        TextButton(onClick = { authorize(DocAction.Undo) }) { Text("Remove sample text") }
        TextButton(onClick = { state.forgetTest(); if (transcript != null) back() }) { Text("Done") }
        if (transcript != null) return
        HorizontalDivider()
    } else if (transcript != null) {
        Text("Send these words in blue to the empty formatting test file? A red [Check the timeline.] note will follow. This skips the chat model.")
        Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = MaterialTheme.shapes.medium) {
            Text(transcript, Modifier.heightIn(max = 150.dp).verticalScroll(rememberScrollState()).padding(12.dp))
        }
        Button(onClick = { authorize(DocAction.Resume) }, enabled = transcript.isNotBlank()) { Text("Send to Google Docs") }
        TextButton(onClick = back) { Text("Cancel") }
        return
    }
    Text("Choose a Google Doc to preview in this chat. The model can’t see it.")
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
    TextButton(onClick = back) { Text("Back") }
}
