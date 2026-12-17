package books.companion

import android.app.Activity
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
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.SecureFlagPolicy
import com.google.android.gms.auth.api.identity.Identity

// The three screens of the Docs feature. There is no other place to manage projects or Docs.
//   1. DocBar        in the chat: pick which of the project's Docs this chat uses, and send to it.
//   2. SendDialog    opened from the bar: choose the chapter and send the composer's words.
//   3. ProjectDialog opened from the title: choose or make a project, and add or remove its Docs.

// A standard Material 3 drop-down: a read-only field with an arrow, and a menu under it.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun <T> Dropdown(label: String, value: String, options: List<Pair<String, T>>,
                         enabled: Boolean = true, onPick: (T) -> Unit) {
    var open by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(expanded = open && enabled, onExpandedChange = { if (enabled) open = it }) {
        OutlinedTextField(value = value, onValueChange = {}, readOnly = true, singleLine = true, enabled = enabled,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = open && enabled) },
            modifier = Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable).fillMaxWidth()
                .testTag("dropdown:" + label))
        ExposedDropdownMenu(expanded = open && enabled, onDismissRequest = { open = false }) {
            options.forEach { (text, item) ->
                DropdownMenuItem(text = { Text(text) }, onClick = { onPick(item); open = false })
            }
        }
    }
}

// Starts a Google job: Android's permission step first, then the work in DocumentAccess.finish.
@Composable
private fun rememberAuthorizer(state: DocumentAccess): (DocJob) -> Unit {
    val activity = LocalActivity.current as ComponentActivity
    val client = remember(activity) { Identity.getAuthorizationClient(activity) }
    val error = "Google couldn’t connect. Check Play services and your test account."
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) {
        if (it.resultCode != Activity.RESULT_OK) state.abort("Cancelled. No new access.")
        else try { state.finish(client.getAuthorizationResultFromIntent(it.data)) }
        catch (_: Exception) { state.abort(error) }
    }
    return { job ->
        if (!state.busy) try {
            client.authorize(state.begin(job)).addOnSuccessListener { result ->
                try {
                    if (result.hasResolution()) launcher.launch(IntentSenderRequest.Builder(requireNotNull(result.pendingIntent)).build())
                    else state.finish(result)
                } catch (_: Exception) { state.abort(error) }
            }.addOnFailureListener { state.abort(error) }.addOnCanceledListener { state.abort("Cancelled.") }
        } catch (_: Exception) { state.abort(error) }
    }
}

// Rule is: release builds block screenshots of the app's own screens. Debug builds allow them so the build server can photograph every screen.
internal val screenSecurity = if (BuildConfig.DEBUG) SecureFlagPolicy.Inherit else SecureFlagPolicy.SecureOn

private val dialogRules = DialogProperties(securePolicy = screenSecurity, dismissOnClickOutside = false)

@Composable
private fun Working(text: String) {
    LinearProgressIndicator(Modifier.fillMaxWidth())
    Text(text)
}

// ---- 1. In the chat ----

// Shown above the composer when the chat's project has at least one Doc.
@Composable
internal fun DocBar(vm: Writer, state: DocumentAccess) {
    var sending by rememberSaveable { mutableStateOf(false) }
    val project = state.project
    if (project != null && project.docs.isNotEmpty()) {
        Row(Modifier.fillMaxWidth().padding(bottom = 4.dp), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(Modifier.weight(1f)) {
                Dropdown("Doc", state.doc?.name.orEmpty(), project.docs.map { it.name to it.id },
                    enabled = !state.busy && !state.reversible) { state.useDoc(it) }
            }
            Button(onClick = { state.abort(""); sending = true },
                enabled = vm.canSwitch && !state.busy && state.doc != null &&
                    (state.reversible || (!vm.busy && vm.active.text.isNotBlank()))) {
                Text(if (state.reversible) "Undo send" else "Send to Doc")
            }
        }
    }
    if (sending) SendDialog(vm, state) { sending = false }
}

// ---- 2. Sending ----

@Composable
private fun SendDialog(vm: Writer, state: DocumentAccess, close: () -> Unit) {
    val activity = LocalActivity.current as ComponentActivity
    val authorize = rememberAuthorizer(state)
    val text = vm.active.text
    val chosen = state.chapter
    Dialog(onDismissRequest = { if (!state.busy) close() }, properties = dialogRules) {
        Surface(shape = MaterialTheme.shapes.extraLarge) {
            Column(Modifier.verticalScroll(rememberScrollState()).padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Send to “" + state.doc?.name.orEmpty() + "”", style = MaterialTheme.typography.titleLarge)
                if (state.busy) {
                    Working("Working in the Google Doc…")
                } else if (state.reversible) {
                    // Sent. The words can be taken back until anything else changes in the Doc.
                    if (state.notice.isNotEmpty()) Text(state.notice)
                    OutlinedButton(onClick = {
                        state.doc?.let {
                            activity.startActivity(Intent(Intent.ACTION_VIEW,
                                Uri.parse("https://docs.google.com/document/d/${fileId(it.id)}/edit")))
                        }
                    }) { Text("Open in Google Docs") }
                    Button(onClick = { authorize(DocJob.Undo) }) { Text("Remove sent text") }
                    TextButton(onClick = { state.forgetUndo(); close() }) { Text("Done") }
                } else {
                    if (state.notice.isNotEmpty()) Text(state.notice)
                    Text("These words go in a new paragraph at the end of the chapter you choose. The chat model does not see them.")
                    Text("This build only writes to Docs whose title ends with “$TEST_SUFFIX”.",
                        style = MaterialTheme.typography.bodySmall)
                    Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = MaterialTheme.shapes.medium) {
                        Text(text, Modifier.heightIn(max = 150.dp).verticalScroll(rememberScrollState()).padding(12.dp))
                    }
                    if (state.chapterList.isNotEmpty()) {
                        Dropdown("Chapter", chosen?.path ?: "Choose a chapter", state.chapterList.map { it.path to it }) {
                            state.chooseChapter(it)
                        }
                    } else if (chosen != null) {
                        Text("Chapter: " + chosen.path)
                        TextButton(onClick = { authorize(DocJob.Chapters) }) { Text("Change chapter") }
                    } else {
                        OutlinedButton(onClick = { authorize(DocJob.Chapters) }) { Text("Load chapters") }
                    }
                    Button(onClick = { chosen?.let { authorize(DocJob.Send(text, it.id)) } },
                        enabled = chosen != null && text.isNotBlank()) { Text("Send") }
                    TextButton(onClick = close) { Text("Cancel") }
                }
            }
        }
    }
}

// ---- 3. Projects and their Docs ----

@Composable
internal fun ProjectDialog(state: DocumentAccess, close: () -> Unit) {
    val authorize = rememberAuthorizer(state)
    var newProject by rememberSaveable { mutableStateOf("") }
    var adding by rememberSaveable { mutableStateOf(false) }
    var docName by rememberSaveable { mutableStateOf("") }
    val project = state.project
    // Adding or removing a Doc closes the add form.
    LaunchedEffect(project?.docs?.size) { adding = false }
    Dialog(onDismissRequest = { if (!state.busy) close() }, properties = dialogRules) {
        Surface(shape = MaterialTheme.shapes.extraLarge) {
            Column(Modifier.verticalScroll(rememberScrollState()).padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Project", style = MaterialTheme.typography.titleLarge)
                if (state.busy) {
                    Working("Checking with Google…")
                } else {
                    Dropdown("This chat’s project", project?.name ?: "No project",
                        listOf("No project" to "") + state.projects.map { it.name to it.id }) { state.attach(it) }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = newProject, onValueChange = { newProject = it.take(80) }, singleLine = true,
                            label = { Text("New project name") }, modifier = Modifier.weight(1f))
                        Button(onClick = { if (state.createProject(newProject)) newProject = "" },
                            enabled = cleanProjectName(newProject) != null) { Text("Create") }
                    }
                    if (project != null) {
                        HorizontalDivider()
                        Text("Docs in “" + project.name + "”", style = MaterialTheme.typography.titleMedium)
                        if (project.docs.isEmpty()) Text("No Docs yet.")
                        project.docs.forEach { item ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(item.name + if (item.id == project.defaultId) "  · default" else "", Modifier.weight(1f))
                                TextButton(onClick = { state.removeDoc(item.id) }) { Text("Remove") }
                            }
                        }
                        if (!adding) {
                            Button(onClick = { adding = true }) { Text("Add a Doc") }
                        } else {
                            AddDoc(docName, { docName = it }, authorize) { adding = false }
                        }
                    }
                    if (state.notice.isNotEmpty()) Text(state.notice)
                }
                TextButton(onClick = close, enabled = !state.busy) { Text("Close") }
            }
        }
    }
}

// The one way to add a Doc: pick an existing one, or make a new one in a folder she browses to.
@Composable
private fun AddDoc(name: String, onName: (String) -> Unit, authorize: (DocJob) -> Unit, cancel: () -> Unit) {
    val title = newDocTitle(name)
    Text("Add a Doc", style = MaterialTheme.typography.titleMedium)
    Button(onClick = { authorize(DocJob.PickDoc) }) { Text("Pick an existing Doc") }
    Text("or make a new one")
    OutlinedTextField(value = name, onValueChange = { onName(it.take(150)) }, singleLine = true,
        label = { Text("Name of the new Doc") }, modifier = Modifier.fillMaxWidth())
    Text(if (title == null) "Type a name. You then choose the Drive folder it goes in."
        else "It will be called “$title”. Nothing is made until you choose its Drive folder.",
        style = MaterialTheme.typography.bodySmall)
    Button(onClick = { title?.let { authorize(DocJob.MakeDoc(it)) } }, enabled = title != null) {
        Text("Choose folder and make Doc")
    }
    TextButton(onClick = cancel) { Text("Cancel") }
}
