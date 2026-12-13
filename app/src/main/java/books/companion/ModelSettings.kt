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
    var address by mutableStateOf(""); private set
    var modelId by mutableStateOf(""); private set
    var keyed by mutableStateOf(false); private set
    var loading by mutableStateOf(false); private set
    var error by mutableStateOf(false); private set
    init { change(false) {} }

    fun change(isLocal: Boolean, action: KeyVault.() -> Unit) {
        if (loading) return
        loading = true
        error = false
        viewModelScope.launch {
            var profile: LocalProfile? = null
            withContext(Dispatchers.IO) {
                val vault = if (isLocal) local else hosted
                error = runCatching { vault.action() }.isFailure
                hostedState = try {
                    if (hosted.read() == null) KeyState.Empty else KeyState.Saved
                } catch (_: Exception) { KeyState.Unreadable }
                localState = try {
                    profile = local.read()?.let(LocalProfile::parse)
                    if (profile == null) KeyState.Empty else KeyState.Saved
                } catch (_: Exception) { KeyState.Unreadable }
            }
            address = profile?.base.orEmpty()
            modelId = profile?.model.orEmpty()
            keyed = !profile?.token.isNullOrEmpty()
            loading = false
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
    var page by rememberSaveable { mutableStateOf("") }
    val back = {
        if (!model.loading) {
            if (page.isEmpty()) open = false else page = ""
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
                        NavigationRow("Local", if (local && model.localState == KeyState.Saved)
                            "Active · " + model.modelId else model.localState.label) { page = "Local" }
                        TextButton(onClick = back) { Text("Done") }
                    } else if (model.loading) Text("Checking…")
                    else if (vm.sending) {
                        Text("Wait for replies to finish before changing connections.")
                        TextButton(onClick = back) { Text("Back") }
                    } else ConnectionDetail(page == "Local", model, vm, back)
                }
            }
        }
    }
}

@Composable
private fun ConnectionDetail(local: Boolean, model: ModelSettings, vm: Writer, back: () -> Unit) {
    val state = if (local) model.localState else model.hostedState
    val selected = (vm.route == Route.Local) == local
    val keyboard = LocalFocusManager.current
    var editing by remember { mutableStateOf(state == KeyState.Empty) }
    var removing by remember { mutableStateOf(false) }
    var entry by remember { mutableStateOf("") }
    var address by remember { mutableStateOf(model.address) }
    var id by remember { mutableStateOf(model.modelId) }
    val cancel = {
        keyboard.clearFocus()
        entry = ""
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
            Button(onClick = { model.change(local) { remove() } }) { Text("Remove") }
        }
        editing -> {
            if (local) {
                Text("Use your Mac’s private HTTPS address. Tailscale addresses end in .ts.net.")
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
                val profile = runCatching { LocalProfile(base.orEmpty(), id, entry) }.getOrNull()
                if (entry.startsWith("sk-or-")) Text("Use a local server key here.", color = MaterialTheme.colorScheme.error)
                Button(enabled = profile != null && (!model.keyed || entry.isNotBlank()), onClick = {
                    keyboard.clearFocus()
                    val encoded = requireNotNull(profile).encode()
                    entry = ""
                    model.change(true) { save(encoded) }
                }) { Text("Save connection") }
            } else {
                if (entry.isNotEmpty() && !validKey(entry)) Text("Paste the complete OpenRouter key.", color = MaterialTheme.colorScheme.error)
                Button(enabled = validKey(entry), onClick = {
                    keyboard.clearFocus()
                    val value = entry
                    entry = ""
                    model.change(false) { save(value) }
                }) { Text("Save key") }
            }
        }
        else -> {
            if (state == KeyState.Saved) {
                if (local) Text(model.address + "\n" + model.modelId)
                else Text("Key saved on this phone.")
                if (selected) Text("Active connection", color = MaterialTheme.colorScheme.primary)
                else Button(onClick = { vm.choose(if (local) Route.Local else vm.hostedRoute); back() }) {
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
