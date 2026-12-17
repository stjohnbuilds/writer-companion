package books.companion

import android.app.Application
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.*

internal enum class KeyState(val label: String) {
    Loading("Checking…"), Empty("Not set up"), Saved("Connected"), Unreadable("Needs attention")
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
internal fun rememberModel(): ModelSettings {
    val owner = androidx.activity.compose.LocalActivity.current as androidx.activity.ComponentActivity
    return remember(owner) { androidx.lifecycle.ViewModelProvider(owner)[ModelSettings::class.java] }
}

// Settings > Connections: one row per kind of connection, with its state.
@Composable
internal fun ConnectionsPage(vm: Writer, go: (String) -> Unit, back: () -> Unit) {
    val model = rememberModel()
    val local = vm.route == Route.Local
    val hint = MaterialTheme.typography.bodySmall
    val quiet = MaterialTheme.colorScheme.onSurfaceVariant
    Page("Connect a model", back, padded = false) {
        Text("Choose how the chat reaches a model.", Modifier.padding(16.dp, 8.dp))
        NavigationRow("OpenRouter", if (!local && model.hostedState == KeyState.Saved)
            "Active · " + vm.route.label else model.hostedState.label) { go("settings/connections/openrouter") }
        Text("Online models. You need your own key from openrouter.ai, and OpenRouter charges for what you use.",
            Modifier.padding(16.dp, 0.dp, 16.dp, 16.dp), style = hint, color = quiet)
        Text("Advanced", Modifier.padding(16.dp, 8.dp, 16.dp, 0.dp), style = MaterialTheme.typography.labelLarge, color = quiet)
        NavigationRow("Local", if (local && model.servers.active != null)
            "Active · " + model.servers.active?.name else model.localState.label) { go("settings/connections/local") }
        Text("A model that runs on your own computer, reached over a private address.",
            Modifier.padding(16.dp, 0.dp, 16.dp, 16.dp), style = hint, color = quiet)
    }
}

@Composable
internal fun OpenRouterPage(vm: Writer, back: () -> Unit) = ConnectionDetail(false, rememberModel(), vm, back)

@Composable
internal fun LocalEditPage(vm: Writer, back: () -> Unit) = ConnectionDetail(true, rememberModel(), vm, back)

@Composable
internal fun LocalPage(vm: Writer, go: (String) -> Unit, back: () -> Unit) {
    val model = rememberModel()
    Page("Local", { if (!model.loading) back() }, padded = false) {
        if (model.loading) Text("Checking…", Modifier.padding(16.dp))
        else if (vm.sending) Text("Wait for replies to finish before changing connections.", Modifier.padding(16.dp))
        else LocalList(model, vm) { id -> model.target(id); go("settings/connections/local/edit") }
    }
}

@Composable
private fun ConnectionDetail(local: Boolean, model: ModelSettings, vm: Writer, back: () -> Unit) {
    val title = if (local) model.profile?.name?.takeIf { it.isNotBlank() } ?: "Local connection" else "OpenRouter"
    // While a save is running or a reply is coming, this page owns Back; otherwise the body steps out of an edit first.
    Page(title, { if (!model.loading) back() }, systemBack = model.loading || vm.sending) {
        if (model.loading) Text("Checking…")
        else if (vm.sending) Text("Wait for replies to finish before changing connections.")
        else ConnectionBody(local, model, vm, back)
    }
}

@Composable
private fun ConnectionBody(local: Boolean, model: ModelSettings, vm: Writer, back: () -> Unit) {
    val state = if (!local) model.hostedState else if (model.profile == null) KeyState.Empty else KeyState.Saved
    val selected = if (local) vm.route == Route.Local && model.servers.activeId == model.target else vm.route != Route.Local
    val keyboard = LocalFocusManager.current
    val context = LocalContext.current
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
    SecureWhile(editing)
    if (model.error) Text("Couldn’t save this change. Check your settings.", color = MaterialTheme.colorScheme.error)
    when {
        editing -> {
            if (!local) {
                Text("Paste your key. You can make one at openrouter.ai. OpenRouter charges for what you use.")
                OutlinedAction(onClick = { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://openrouter.ai/keys"))) },
                    modifier = Modifier.fillMaxWidth()) { Text("Open openrouter.ai") }
            }
            if (local) {
                OutlinedTextField(name, { name = it.take(60) }, label = { Text("Connection title") },
                    singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(address, { address = it.trim() }, label = { Text("Server address") },
                    singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                    modifier = Modifier.fillMaxWidth())
                Text("Use a private HTTPS address. Save each network or Tailscale address separately.",
                    style = MaterialTheme.typography.bodySmall)
                if (address.isNotEmpty() && privateBase(address) == null)
                    Text("Use https:// with a private host and optional /v1.", color = MaterialTheme.colorScheme.error)
            }
            OutlinedTextField(entry, { entry = it.trim() },
                label = { Text(if (!local) "Your OpenRouter key" else if (model.keyed) "Re-enter local key" else "Local key (optional)") },
                singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth(),
                trailingIcon = if (local) null else ({
                    TextButton(onClick = {
                        val board = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        board.primaryClip?.takeIf { it.itemCount > 0 }?.getItemAt(0)?.coerceToText(context)?.toString()
                            ?.let { entry = it.trim() }
                    }) { Text("Paste") }
                }))
            if (local) {
                LocalModelField(address, entry, id) { id = it }
                val base = privateBase(address)
                val profile = runCatching { LocalProfile(base.orEmpty(), id, entry, name.trim(), model.target) }.getOrNull()
                if (entry.startsWith("sk-or-")) Text("Use a local server key here.", color = MaterialTheme.colorScheme.error)
                val duplicate = model.servers.profiles.any { it.uid != model.target && it.name.equals(name.trim(), true) }
                if (duplicate) Text("Choose a different connection name.", color = MaterialTheme.colorScheme.error)
                val ready = profile != null && !duplicate && (!model.keyed || entry.isNotBlank())
                if (!ready && !duplicate) Text("To save, fill in the connection title, server address and model ID.",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Button(enabled = ready, onClick = {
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
                if (local) {
                    Fact("Title", model.profile?.name.orEmpty())
                    Fact("Address", model.address.removeSuffix("/v1"))
                    Fact("Model", model.modelId)
                } else Text("Key saved on this phone." + if (selected) " This is the active connection." else "")
                if (selected) { if (local) Text("This is the active connection.") }
                else Button(onClick = {
                    if (local) model.update(model.servers.select(model.target)) { vm.choose(Route.Local); back() }
                    else { vm.choose(vm.hostedRoute); back() }
                }) {
                    Text("Use this connection")
                }
            } else Text("Unable to read this connection. Replace or remove it.")
            OutlinedAction(onClick = { editing = true }) { Text(if (local) "Edit connection" else "Replace key") }
            TextButton(onClick = { removing = true }, contentPadding = PaddingValues(0.dp)) {
                Text(if (local) "Remove connection" else "Remove key", color = MaterialTheme.colorScheme.error)
            }
        }
    }
    if (removing) AlertDialog(onDismissRequest = { removing = false },
        title = { Text(if (local) "Remove this connection?" else "Remove your key?") },
        text = { Text(if (selected) "This is the active connection. Messages stay here. Connect a model again before sending."
            else "This removes it from this phone. Messages stay here.") },
        confirmButton = { TextButton(onClick = {
            removing = false
            if (local) model.update(model.servers.remove(model.target), back) else model.change(false, back) { remove() }
        }) { Text("Remove", color = MaterialTheme.colorScheme.error) } },
        dismissButton = { TextButton(onClick = { removing = false }) { Text("Cancel") } })
}

@Composable
private fun Fact(label: String, value: String) {
    Column {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value)
    }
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
        OutlinedAction(enabled = !checking && base != null && !token.startsWith("sk-or-"), onClick = {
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
        if (base == null) Text("Enter the server address above to find models.", style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (notice.isNotEmpty()) Text(notice)
        if (models.size > 1) models.forEach { item ->
            TextButton(onClick = { select(item) }) { Text(item) }
        }
    }
}

@Composable
private fun LocalList(model: ModelSettings, vm: Writer, edit: (String) -> Unit) {
    val active = model.servers.active
    if (model.localState == KeyState.Unreadable) {
        var confirm by remember { mutableStateOf(false) }
        Text("This phone cannot open the local connections.")
        TextButton(onClick = { if (confirm) model.change(true) { remove() } else confirm = true }) {
            Text(if (confirm) "Confirm removal" else "Remove unreadable settings")
        }
    } else {
        NavigationRow("Add connection") { edit(java.util.UUID.randomUUID().toString()) }
        model.servers.profiles.forEach { item ->
            val current = vm.route == Route.Local && item.uid == active?.uid
            NavigationRow(item.name, (if (current) "Active · " else "") + item.network + " · " + item.model) {
                edit(item.uid)
            }
        }
    }
}
