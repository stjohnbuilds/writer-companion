package books.companion

import android.app.Application
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.SecureFlagPolicy
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.*

internal enum class KeyState(val label: String) {
    Loading("Checking…"), Empty("Set up"), Saved("Saved"), Unreadable("Needs attention")
}

internal class ModelSettings(app: Application) : AndroidViewModel(app) {
    private val hosted = KeyVault(app)
    private val local = KeyVault(app, local = true)
    var hostedState by mutableStateOf(KeyState.Loading); private set
    var localState by mutableStateOf(KeyState.Loading); private set
    var servers by mutableStateOf(LocalServers()); private set
    var target by mutableStateOf(""); private set
    val profile get() = servers.profiles.find { it.uid == target }
    val address get() = profile?.base.orEmpty()
    val modelId get() = profile?.model.orEmpty()
    val keyed get() = !profile?.token.isNullOrEmpty()
    fun target(id: String) { target = id; error = false }
    fun update(next: LocalServers, after: () -> Unit = {}) {
        change(true, after) {
            if (next.profiles.isEmpty()) remove() else save(next.encode())
        }
    }
    var loading by mutableStateOf(false); private set
    var error by mutableStateOf(false); private set
    init { change(false) {} }

    fun change(isLocal: Boolean, after: () -> Unit = {}, action: KeyVault.() -> Unit) {
        if (loading) return
        loading = true
        error = false
        viewModelScope.launch {
            var saved = LocalServers()
            withContext(Dispatchers.IO) {
                val vault = if (isLocal) local else hosted
                error = runCatching { vault.action() }.isFailure
                hostedState = try {
                    if (hosted.read() == null) KeyState.Empty else KeyState.Saved
                } catch (_: Exception) { KeyState.Unreadable }
                localState = try {
                    saved = local.read()?.let(LocalServers::parse) ?: LocalServers()
                    if (saved.profiles.isEmpty()) KeyState.Empty else KeyState.Saved
                } catch (_: Exception) { KeyState.Unreadable }
            }
            servers = saved
            loading = false
            if (!error) after()
        }
    }
}

@Composable
internal fun ConnectionsButton(vm: Writer) {
    val owner = androidx.activity.compose.LocalActivity.current as androidx.activity.ComponentActivity
    val focus = LocalFocusManager.current
    var open by rememberSaveable { mutableStateOf(false) }
    NavigationRow("Connections") { focus.clearFocus(); open = true }
    if (!open) return
    val model = remember(owner) { androidx.lifecycle.ViewModelProvider(owner)[ModelSettings::class.java] }
    val documents = remember(owner) { androidx.lifecycle.ViewModelProvider(owner)[DocumentAccess::class.java] }
    var page by rememberSaveable { mutableStateOf("") }
    val back = {
        if (!model.loading && !documents.busy) {
            if (page.isEmpty()) open = false else page = if (page == "Local connection") "Local" else ""
        }
    }
    Dialog(onDismissRequest = back, properties = DialogProperties(
        securePolicy = SecureFlagPolicy.SecureOn, usePlatformDefaultWidth = false,
        dismissOnClickOutside = false
    )) {
        Surface(Modifier.imePadding().padding(12.dp).widthIn(max=420.dp).fillMaxWidth(),
            shape = MaterialTheme.shapes.extraLarge) {
            key(page) {
                Column(Modifier.verticalScroll(rememberScrollState()).padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(page.ifEmpty { "Connections" }, style = MaterialTheme.typography.headlineSmall)
                    val local = vm.route == Route.Local
                    if (page.isEmpty()) {
                        NavigationRow("OpenRouter", if (!local && model.hostedState == KeyState.Saved)
                            "Active · " + vm.route.label else model.hostedState.label) { page = "OpenRouter" }
                        NavigationRow("Local", if (local && model.servers.active != null)
                            "Active · " + model.servers.active?.name else model.localState.label) { page = "Local" }
                        NavigationRow("Google Docs") { page = "Google Docs" }
                        TextButton(onClick = back) { Text("Done") }
                    } else if (page == "Google Docs") GoogleDocuments(vm.active.id, documents, back)
                    else if (model.loading) Text("Checking…")
                    else if (vm.sending) {
                        Text("Wait for replies to finish before changing connections.")
                        TextButton(onClick = back) { Text("Back") }
                    } else if (page == "Local") {
                        LocalList(model, vm, back) { id -> model.target(id); page = "Local connection" }
                    } else ConnectionDetail(page == "Local connection", model, vm, back)
                }
            }
        }
    }
}

@Composable
private fun ConnectionDetail(local: Boolean, model: ModelSettings, vm: Writer, back: () -> Unit) {
    val state = if (!local) model.hostedState else if (model.profile == null) KeyState.Empty else KeyState.Saved
    val selected = if (local) vm.route == Route.Local && model.servers.activeId == model.target else vm.route != Route.Local
    val keyboard = LocalFocusManager.current
    var editing by remember { mutableStateOf(state == KeyState.Empty) }
    var removing by remember { mutableStateOf(false) }
    var entry by remember { mutableStateOf("") }
    var name by remember { mutableStateOf(model.profile?.name.orEmpty()) }
    var address by remember { mutableStateOf(model.address) }
    var id by remember { mutableStateOf(model.modelId) }
    val cancel = {
        keyboard.clearFocus()
        entry = ""
        name = model.profile?.name.orEmpty()
        address = model.address
        id = model.modelId
        if ((removing || editing) && state != KeyState.Empty) { removing = false; editing = false }
        else back()
    }
    BackHandler(onBack = cancel)
    if (model.error) Text("Couldn’t save this change. Check your settings.", color = MaterialTheme.colorScheme.error)
    when {
        removing -> {
            Text(if (selected) "Remove the active connection? Messages stay here. Select another connection before sending." else "Remove this connection from this phone? Messages will stay.")
            Button(onClick = {
                if (local) model.update(model.servers.remove(model.target), back)
                else model.change(false) { remove() }
            }) { Text("Remove") }
        }
        editing -> {
            if (local) {
                OutlinedTextField(name, { name = it.take(60) }, label = { Text("Connection name") },
                    singleLine = true, modifier = Modifier.fillMaxWidth())
                Text("Use a private HTTPS address. Save each network or Tailscale address separately.")
                OutlinedTextField(address, { address = it.trim() }, label = { Text("Server address") },
                    singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                    modifier = Modifier.fillMaxWidth())
                if (address.isNotEmpty() && privateBase(address) == null)
                    Text("Use https:// with a private host and optional /v1.", color = MaterialTheme.colorScheme.error)
            }
            OutlinedTextField(entry, { entry = it.trim() },
                label = { Text(if (!local) "OpenRouter API key" else if (model.keyed) "Re-enter local key" else "Local key (optional)") },
                singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth())
            if (local) {
                LocalModelField(address, entry, id) { id = it }
                val base = privateBase(address)
                val profile = runCatching { LocalProfile(base.orEmpty(), id, entry, name.trim(), model.target) }.getOrNull()
                if (entry.startsWith("sk-or-")) Text("Use a local server key here.", color = MaterialTheme.colorScheme.error)
                val duplicate = model.servers.profiles.any { it.uid != model.target && it.name.equals(name.trim(), true) }
                if (duplicate) Text("Choose a different connection name.", color = MaterialTheme.colorScheme.error)
                Button(enabled = profile != null && !duplicate && (!model.keyed || entry.isNotBlank()), onClick = {
                    keyboard.clearFocus()
                    val next = model.servers.save(requireNotNull(profile))
                    entry = ""
                    model.update(next) { editing = false }
                }) { Text("Save connection") }
            } else {
                if (entry.isNotEmpty() && !validKey(entry)) Text("Paste the complete OpenRouter key.", color = MaterialTheme.colorScheme.error)
                Button(enabled = validKey(entry), onClick = {
                    keyboard.clearFocus()
                    val value = entry
                    entry = ""
                    model.change(false, { editing = false }) { save(value) }
                }) { Text("Save key") }
            }
        }
        else -> {
            if (state == KeyState.Saved) {
                if (local) Text(model.profile?.name.orEmpty() + "\n" + model.address + "\n" + model.modelId)
                else Text("Key saved on this phone.")
                if (selected) Text("Active connection", color = MaterialTheme.colorScheme.primary)
                else Button(onClick = {
                    if (local) model.update(model.servers.select(model.target)) { vm.choose(Route.Local); back() }
                    else { vm.choose(vm.hostedRoute); back() }
                }) {
                    Text(if (local) "Use Local" else "Use OpenRouter")
                }
                if (!local && selected) {
                    Route.entries.filterNot { it == Route.Local }.forEach { route ->
                        OutlinedButton(onClick = { vm.choose(route) }, modifier = Modifier.fillMaxWidth()) {
                            Text(route.label + "  $" + if (vm.route == route) "  ✓" else "")
                        }
                    }
                }
            } else Text("Unable to read this connection. Replace or remove it.")
            OutlinedButton(onClick = { editing = true }) { Text(if (local) "Edit connection" else "Replace key") }
            TextButton(onClick = { removing = true }) { Text(if (local) "Remove connection" else "Remove key",color=MaterialTheme.colorScheme.error) }
        }
    }
    TextButton(onClick = cancel) { Text(if (editing || removing) "Cancel" else "Back") }
}

@Composable
private fun LocalModelField(address: String, token: String, id: String, select: (String) -> Unit) {
    var checking by remember { mutableStateOf(false) }
    var models by remember { mutableStateOf(emptyList<String>()) }
    var notice by remember { mutableStateOf("") }
    val base = privateBase(address)
    OutlinedTextField(id, { select(it.trim()) }, label = { Text("Model ID") }, singleLine = true,
        modifier = Modifier.fillMaxWidth())
    key(address, token) {
        val checkScope = rememberCoroutineScope()
        LaunchedEffect(Unit) { models = emptyList(); notice = ""; checking = false }
        OutlinedButton(enabled = !checking && base != null && !token.startsWith("sk-or-"), onClick = {
            checking = true
            notice = ""
            checkScope.launch {
                try {
                    models = withContext(Dispatchers.IO) { discoverModels(requireNotNull(base), token) }
                    if (models.size == 1) select(models.first())
                    notice = when (models.size) {
                        0 -> "No models found."
                        1 -> "One model found."
                        else -> "Choose a model."
                    }
                } catch (e: CancellationException) { throw e }
                catch (e: ChatError) { notice = e.notice }
                catch (_: Exception) { notice = "Can’t reach the Mac. Check HTTPS and Tailscale." }
                finally { if (isActive) checking = false }
            }
        }) { Text(if (checking) "Checking…" else "Find models") }
        if (notice.isNotEmpty()) Text(notice)
        if (models.size > 1) models.forEach { item ->
            TextButton(onClick = { select(item) }) { Text(item) }
        }
    }
}

@Composable
private fun LocalList(model: ModelSettings, vm: Writer, back: () -> Unit, edit: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    val active = model.servers.active
    if (model.localState == KeyState.Unreadable) {
        var confirm by remember { mutableStateOf(false) }
        Text("This phone cannot open the local connections.")
        TextButton(onClick = { if (confirm) model.change(true) { remove() } else confirm = true }) {
            Text(if (confirm) "Confirm removal" else "Remove unreadable settings")
        }
    } else {
        if (model.servers.profiles.isNotEmpty()) {
            Box {
                OutlinedButton(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth()) {
                    Text((if (vm.route == Route.Local && active != null) active.name else "Choose connection") + "  ▾")
                }
                DropdownMenu(expanded, { expanded = false }, modifier = Modifier.heightIn(max = 320.dp)) {
                    model.servers.profiles.forEach { item ->
                        DropdownMenuItem(text = { Text(item.name + " · " + item.network) }, onClick = {
                            expanded = false
                            model.update(model.servers.select(item.uid)) { vm.choose(Route.Local) }
                        })
                    }
                }
            }
        }
        NavigationRow("Add connection") { edit(java.util.UUID.randomUUID().toString()) }
        model.servers.profiles.forEach { item ->
            val current = vm.route == Route.Local && item.uid == active?.uid
            NavigationRow(item.name, (if (current) "Active · " else "") + item.network + " · " + item.model) {
                edit(item.uid)
            }
        }
    }
    TextButton(onClick = back) { Text("Back") }
}
