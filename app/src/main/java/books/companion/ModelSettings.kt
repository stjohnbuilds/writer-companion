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

internal enum class KeyState { Loading, Empty, Saved, Unreadable }

internal class ModelSettings(app: Application) : AndroidViewModel(app) {
    private val vault = KeyVault(app)
    var state by mutableStateOf(KeyState.Loading)
        private set
    var error by mutableStateOf(false)
        private set
    init { change {} }

    fun change(action: KeyVault.() -> Unit) {
        state = KeyState.Loading
        error = false
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                val failed = try { vault.action(); false } catch (_: Exception) { true }
                val current = try {
                    if (vault.read() == null) KeyState.Empty else KeyState.Saved
                } catch (_: Exception) { KeyState.Unreadable }
                current to failed
            }
            state = result.first
            error = result.second
        }
    }
}

@Composable
internal fun ModelButton(enabled: Boolean) {
    val owner = androidx.activity.compose.LocalActivity.current as androidx.activity.ComponentActivity
    val focus = LocalFocusManager.current
    var open by rememberSaveable { mutableStateOf(false) }
    TextButton(enabled = enabled, onClick = { focus.clearFocus(); open = true }) { Text("Model") }
    if (!open) return
    val model = remember(owner) { androidx.lifecycle.ViewModelProvider(owner)[ModelSettings::class.java] }
    val loading = model.state == KeyState.Loading
    val close = { if (!loading) open = false }
    Dialog(onDismissRequest = close, properties = DialogProperties(
        securePolicy = SecureFlagPolicy.SecureOn, usePlatformDefaultWidth = false,
        dismissOnClickOutside = false
    )) {
        val keyboard = LocalFocusManager.current
        var replace by remember { mutableStateOf(false) }
        var removing by remember { mutableStateOf(false) }
        // Never save field contents into an activity state bundle.
        var entry by remember { mutableStateOf("") }
        val cancel = {
            if (removing || replace) { removing = false; replace = false; entry = "" }
            else close()
        }
        BackHandler(enabled = removing || replace) { cancel() }
        Surface(Modifier.imePadding().padding(12.dp).widthIn(max=420.dp).fillMaxWidth(),
            shape = MaterialTheme.shapes.extraLarge) {
            Column(Modifier.verticalScroll(rememberScrollState()).padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("OpenRouter", style = MaterialTheme.typography.headlineSmall)
                Text("Qwen4 35B A3B", color = MaterialTheme.colorScheme.primary)
                if (model.error) Text("Couldn’t complete that change. Check the key status below.",
                    color = MaterialTheme.colorScheme.error)
                when {
                    loading -> Text("Checking key…")
                    removing -> {
                        Text("Remove the key from this phone? Your OpenRouter account and drafts won’t change.")
                        Button(onClick = { removing = false; model.change { remove() } }) { Text("Remove key") }
                    }
                    model.state == KeyState.Empty || replace -> {
                        Text("Encrypted on this phone. Saving won’t send a message or use credits.")
                        OutlinedTextField(value = entry, onValueChange = { entry = it.trim() },
                            label = { Text("OpenRouter API key") }, singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            visualTransformation = PasswordVisualTransformation(),
                            modifier = Modifier.fillMaxWidth())
                        if (entry.isNotEmpty() && !validKey(entry))
                            Text("Paste the full OpenRouter key, including its prefix.", color=MaterialTheme.colorScheme.error)
                        Button(enabled = validKey(entry), onClick = {
                            keyboard.clearFocus()
                            val value = entry
                            entry = ""
                            replace = false
                            model.change { save(value) }
                        }, modifier = Modifier.fillMaxWidth()) { Text(if (replace) "Save replacement" else "Save key") }
                    }
                    else -> {
                        Text(if (model.state == KeyState.Saved)
                            "Key saved on this phone. Connection not tested."
                            else "This phone can’t read the saved key. Replace it or remove it.")
                        OutlinedButton(onClick = { replace = true }, modifier = Modifier.fillMaxWidth()) { Text("Replace key") }
                        TextButton(onClick = { removing = true }) { Text("Remove key",color=MaterialTheme.colorScheme.error) }
                    }
                }
                if (!loading) TextButton(onClick = cancel) {
                    Text(if (replace || removing || model.state == KeyState.Empty) "Cancel" else "Done")
                }
            }
        }
    }
}
