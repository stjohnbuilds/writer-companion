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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Warning
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.google.android.gms.auth.api.identity.Identity

// The three screens of the Docs feature. There is no other place to manage projects or Docs.
//   1. DocBar        in the chat: pick which of the project's Docs this chat uses, and send to it.
//   2. SendPage      opened from the bar: choose the chapter and send the composer's words.
//   3. NewProjectPage, DocsPage and AddDocPage, opened from the chat title: make a project, and manage its Docs.
// Every screen after the chat is a full screen (see Pages.kt), not a dialog.

// A standard Material 3 drop-down: a read-only field with an arrow, and a menu under it.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun <T> Dropdown(label: String, value: String, options: List<Pair<String, T>>,
                         enabled: Boolean = true, current: T? = null, footer: Pair<String, () -> Unit>? = null,
                         hint: String? = null, onPick: (T) -> Unit) {
    var open by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(expanded = open && enabled, onExpandedChange = { if (enabled) open = it }) {
        OutlinedTextField(value = value, onValueChange = {}, readOnly = true, singleLine = true, enabled = enabled,
            label = { Text(label) }, supportingText = if (hint != null) ({ Text(hint) }) else null,
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = open && enabled) },
            modifier = Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable).fillMaxWidth()
                .testTag("dropdown:" + label))
        ExposedDropdownMenu(expanded = open && enabled, onDismissRequest = { open = false }) {
            options.forEach { (text, item) ->
                DropdownMenuItem(text = { Text(text) }, onClick = { onPick(item); open = false },
                    leadingIcon = { if (item == current) Icon(Icons.Default.Check, contentDescription = "Current") else Spacer(Modifier.size(24.dp)) })
            }
            footer?.let { (text, action) ->
                if (options.isNotEmpty()) HorizontalDivider()
                DropdownMenuItem(text = { Text(text) }, onClick = { open = false; action() })
            }
        }
    }
}

// Starts a Google job: Android's permission step first, then the work in DocumentAccess.finish.
@Composable
private fun rememberAuthorizer(state: DocumentAccess): (DocJob) -> Unit {
    val activity = LocalActivity.current as ComponentActivity
    val client = remember(activity) { Identity.getAuthorizationClient(activity) }
    val error = "Could not reach Google. Check your connection and try again."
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

@Composable
private fun Working(text: String) {
    LinearProgressIndicator(Modifier.fillMaxWidth(), trackColor = progressTrack())
    Text(text)
}

// Long names keep both ends, so the ending that says which Doc it is stays visible.
private fun middleCut(name: String, limit: Int) =
    if (name.length <= limit) name else name.take(limit * 11 / 20) + "…" + name.takeLast(limit * 8 / 20)

private fun List<ProjectDoc>.defaultFirst(defaultId: String) = sortedBy { if (it.id == defaultId) 0 else 1 }

// A result or a problem from Google: a problem gets a warning icon and the error colour.
@Composable
private fun NoticeLine(state: DocumentAccess) {
    if (state.notice.isEmpty()) return
    val colour = if (state.problem) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Top) {
        Icon(if (state.problem) Icons.Default.Warning else Icons.Default.Check, contentDescription = null,
            tint = if (state.problem) colour else MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
        Text(state.notice, color = colour)
    }
}

// ---- 1. In the chat ----

// Shown above the composer when the chat's project has at least one Doc.
@Composable
internal fun DocBar(vm: Writer, state: DocumentAccess, openSend: () -> Unit, addDoc: () -> Unit) {
    val project = state.project
    if (project != null && project.docs.isNotEmpty()) {
        var menu by remember { mutableStateOf(false) }
        Row(Modifier.fillMaxWidth().padding(bottom = 8.dp), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(Modifier.weight(1f)) {
                OutlinedAction(onClick = { menu = true }, enabled = !state.busy && !state.reversible,
                    modifier = Modifier.fillMaxWidth().testTag("dropdown:Doc")) {
                    Text("Doc: " + middleCut(state.doc?.name.orEmpty(), 30), Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                }
                DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                    project.docs.defaultFirst(project.defaultId).forEach { item ->
                        DropdownMenuItem(text = { Text(item.name, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            leadingIcon = { if (item.id == state.doc?.id) Icon(Icons.Default.Check, contentDescription = "Current Doc") else Spacer(Modifier.size(24.dp)) },
                            onClick = { menu = false; state.useDoc(item.id) })
                    }
                    HorizontalDivider()
                    DropdownMenuItem(text = { Text("Add a Doc…") }, leadingIcon = { Icon(Icons.Default.Add, contentDescription = null) },
                        onClick = { menu = false; addDoc() })
                }
            }
            if (state.alreadySent(vm.active.text) && !state.reversible) {
                Row(Modifier.widthIn(min = 132.dp).height(40.dp), horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Sent")
                }
            } else FilledTonalButton(modifier = Modifier.widthIn(min = 132.dp), onClick = { state.abort(""); openSend() },
                enabled = vm.canSwitch && !state.busy && state.doc != null &&
                    (state.reversible || (!vm.busy && vm.active.text.isNotBlank() && !state.alreadySent(vm.active.text)))) {
                Text(if (state.reversible) "Undo send" else "Send to Doc")
            }
        }
    }
}

// ---- 2. Sending ----

@Composable
internal fun SendPage(vm: Writer, state: DocumentAccess, close: () -> Unit) {
    val activity = LocalActivity.current as ComponentActivity
    val authorize = rememberAuthorizer(state)
    val text = vm.active.text
    val chosen = state.chapter
    // The test build only writes to Docs named for testing, so say so only when a Doc is blocked.
    val blocked = state.doc?.let { !it.name.endsWith(TEST_SUFFIX) } == true
    val composing = !state.busy && !state.reversible
    var removing by remember { mutableStateOf(false) }
    // Leaving the send screen takes its message with it.
    DisposableEffect(Unit) { onDispose { if (!state.busy) state.abort("") } }
    // The chapter list loads by itself the first time, so there is no extra step before Send.
    LaunchedEffect(state.doc?.id) {
        if (composing && !blocked && state.chapterList.isEmpty() && state.chapter == null) authorize(DocJob.Chapters)
    }
    Page("Send to Doc", { if (!state.busy) close() }, bottom = if (composing) ({
        Button(onClick = { chosen?.let { authorize(DocJob.Send(text, it.id)) } },
            enabled = chosen != null && text.isNotBlank() && !blocked && !state.alreadySent(text),
            modifier = Modifier.fillMaxWidth()) { Text("Send") }
    }) else null) {
        Text(state.doc?.name.orEmpty(), style = MaterialTheme.typography.titleMedium)
        if (state.busy) {
            Working("Working in the Google Doc…")
        } else if (state.reversible) {
            // Sent. The words can be taken back until anything else changes in the Doc.
            NoticeLine(state)
            Button(onClick = { state.forgetUndo(); close() }, modifier = Modifier.fillMaxWidth()) { Text("Done") }
            OutlinedAction(onClick = {
                state.doc?.let {
                    activity.startActivity(Intent(Intent.ACTION_VIEW,
                        Uri.parse("https://docs.google.com/document/d/${fileId(it.id)}/edit")))
                }
            }, modifier = Modifier.fillMaxWidth()) { Text("Open in Google Docs") }
            TextButton(onClick = { removing = true }, contentPadding = PaddingValues(0.dp)) {
                Text("Remove sent text", color = MaterialTheme.colorScheme.error)
            }
        } else {
            val failedLoad = state.problem && state.chapterList.isEmpty() && chosen == null
            NoticeLine(state)
            if (failedLoad) RetryLink { authorize(DocJob.Chapters) }
            if (blocked) Text("This build only writes to Docs whose title ends with “$TEST_SUFFIX”.",
                color = MaterialTheme.colorScheme.error)
            Text("What will be sent", style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = MaterialTheme.shapes.medium) {
                Text(text, Modifier.fillMaxWidth().heightIn(max = 150.dp).verticalScroll(rememberScrollState()).padding(12.dp),
                    color = MaterialTheme.colorScheme.onSurface)
            }
            Text("It goes in a new paragraph at the end of the chapter you choose. The chat model does not see it.",
                style = MaterialTheme.typography.bodySmall)
            // One chapter field. Until the list is loaded it holds the remembered chapter, and its menu can load the rest.
            val loaded = state.chapterList.isNotEmpty()
            Dropdown("Chapter", chosen?.path ?: if (loaded || failedLoad) "Choose a chapter" else "Loading chapters…",
                if (loaded) state.chapterList.map { it.path to it.id } else listOfNotNull(chosen?.let { it.path to it.id }),
                current = chosen?.id,
                hint = if (state.chapterList.size > 8) "${state.chapterList.size} chapters. Scroll the list to see them all." else null,
                footer = if (loaded) null else "Load the chapter list" to { authorize(DocJob.Chapters) }) { id ->
                state.chapterList.firstOrNull { it.id == id }?.let(state::chooseChapter)
            }
        }
    }
    if (removing) AlertDialog(onDismissRequest = { removing = false },
        title = { Text("Remove the text you sent?") },
        text = { Text("This takes the words you sent out of " + (chosen?.path?.let { "“$it”" } ?: "the Doc") + ". You can send them again.") },
        confirmButton = { TextButton(onClick = { removing = false; authorize(DocJob.Undo) }) {
            Text("Remove", color = MaterialTheme.colorScheme.error) } },
        dismissButton = { TextButton(onClick = { removing = false }) { Text("Cancel") } })
}

// ---- 3. Projects and their Docs ----
// Switching project is the drop-down in the chat title. These are its three screens.

@Composable
internal fun NewProjectPage(state: DocumentAccess, back: () -> Unit) {
    var name by rememberSaveable { mutableStateOf("") }
    val focus = remember { FocusRequester() }
    val clean = cleanProjectName(name)
    val taken = clean != null && state.projects.any { it.name.equals(clean, true) }
    val focusManager = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    val create = {
        if (clean != null && !taken && state.createProject(name)) {
            focusManager.clearFocus()
            keyboard?.hide()
            back()
        }
    }
    Page("New project", back, bottom = {
        Button(onClick = create, enabled = clean != null && !taken, modifier = Modifier.fillMaxWidth()) {
            Text("Create project")
        }
    }) {
        Text("A project holds the Docs your words are sent to. Each chat uses one project.")
        OutlinedTextField(value = name, onValueChange = { name = it.take(80) }, singleLine = true,
            label = { Text("Project title") }, isError = taken,
            supportingText = if (taken) ({ Text("You already have a project with this name.") }) else null,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { create() }),
            modifier = Modifier.fillMaxWidth().focusRequester(focus))
    }
    LaunchedEffect(Unit) { focus.requestFocus() }
}

// The project's Docs: which one is the default, remove one, or add one.
@Composable
internal fun DocsPage(state: DocumentAccess, go: (String) -> Unit, back: () -> Unit) {
    val project = state.project
    var removing by remember { mutableStateOf<ProjectDoc?>(null) }
    val transparent = ListItemDefaults.colors(containerColor = Color.Transparent)
    Page("Docs", { if (!state.busy) back() }, padded = false,
        bottom = if (project != null && !state.busy) ({
            Button(onClick = { go("docs/add") }, modifier = Modifier.fillMaxWidth()) { Text("Add a Doc") }
        }) else null) {
        if (project == null) {
            Text("Choose a project first.", Modifier.padding(16.dp))
        } else {
            Text("Docs in “" + project.name + "”", Modifier.padding(16.dp, 8.dp), style = MaterialTheme.typography.titleMedium, maxLines = 3)
            if (state.busy) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) { Working("Checking with Google…") }
            } else if (project.docs.isEmpty()) {
                Text("No Docs yet.", Modifier.padding(16.dp))
            } else project.docs.defaultFirst(project.defaultId).forEach { item ->
                var menu by remember { mutableStateOf(false) }
                val isDefault = item.id == project.defaultId
                ListItem(headlineContent = { Text(item.name) }, colors = transparent,
                    supportingContent = if (isDefault) ({ Text("Default") }) else null,
                    trailingContent = {
                        Box {
                            IconButton(onClick = { menu = true }) {
                                Icon(Icons.Default.MoreVert, contentDescription = "Options for " + item.name)
                            }
                            DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                                if (!isDefault) DropdownMenuItem(text = { Text("Make default") },
                                    onClick = { menu = false; state.useDoc(item.id) })
                                DropdownMenuItem(text = { Text("Remove") }, onClick = { menu = false; removing = item })
                            }
                        }
                    })
            }
            // Only results show here; a Google problem belongs to the screen that asked for it.
            if (!state.problem && state.notice.isNotEmpty()) Box(Modifier.padding(16.dp)) { NoticeLine(state) }
        }
    }
    removing?.let { doc ->
        AlertDialog(onDismissRequest = { removing = null },
            title = { Text("Remove this Doc?") },
            text = { Text("“" + doc.name + "” leaves this project. The Google Doc itself is not deleted.") },
            confirmButton = { TextButton(onClick = { state.removeDoc(doc.id); removing = null }) {
                Text("Remove", color = MaterialTheme.colorScheme.error) } },
            dismissButton = { TextButton(onClick = { removing = null }) { Text("Cancel") } })
    }
}

// The one way to add a Doc: pick an existing one, or make a new one in a folder the user browses to.
@Composable
internal fun AddDocPage(state: DocumentAccess, back: () -> Unit) {
    val authorize = rememberAuthorizer(state)
    var name by rememberSaveable { mutableStateOf("") }
    val title = newDocTitle(name)
    // Adding a Doc ends this screen.
    val start = remember { state.project?.docs?.size ?: 0 }
    val size = state.project?.docs?.size ?: 0
    LaunchedEffect(size) { if (size > start) back() }
    Page("Add a Doc", { if (!state.busy) back() }, bottom = if (state.busy) null else ({
        Button(onClick = { title?.let { authorize(DocJob.MakeDoc(it)) } }, enabled = title != null,
            modifier = Modifier.fillMaxWidth()) { Text("Choose folder and make Doc") }
    })) {
        if (state.busy) {
            Working("Checking with Google…")
        } else {
            OutlinedAction(onClick = { authorize(DocJob.PickDoc) }, modifier = Modifier.fillMaxWidth()) { Text("Pick an existing Doc") }
            Text("or make a new one")
            OutlinedTextField(value = name, onValueChange = { name = it.take(150) }, singleLine = true,
                label = { Text("Title of the new Doc") }, modifier = Modifier.fillMaxWidth())
            Text(if (title == null) "Type a title. You then choose the Drive folder it goes in."
                else "It will be called “$title”. Nothing is made until you choose its Drive folder.",
                style = MaterialTheme.typography.bodySmall)
            NoticeLine(state)
        }
    }
}
