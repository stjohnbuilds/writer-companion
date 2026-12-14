package books.companion

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.ui.Alignment
import androidx.compose.ui.semantics.Role
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
internal fun Settings(vm: Writer, close: () -> Unit) {
    var clearing by remember { mutableStateOf(false) }
    AlertDialog(onDismissRequest = close, title = { Text("Settings") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                ConnectionsButton(vm)
                Spacer(Modifier.height(8.dp))
                UpdatesButton(!vm.sending)
                Spacer(Modifier.height(12.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Spacer(Modifier.height(4.dp))
                Row(Modifier.fillMaxWidth().heightIn(min = 56.dp).toggleable(vm.darkMode, role = Role.Switch,
                    onValueChange = vm::changeTheme).padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    Text("Dark mode", Modifier.weight(1f))
                    Switch(checked = vm.darkMode, onCheckedChange = null)
                }
                if (vm.history.isNotEmpty()) {
                    TextButton(onClick = { clearing = true }, enabled = vm.canSwitch && !vm.sending) { Text("Clear conversation") }
                }
            }
        }, dismissButton = {
            Text("Version " + BuildConfig.VERSION_NAME, style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(vertical = 16.dp))
        }, confirmButton = { TextButton(onClick = close) { Text("Done") } })
    if (clearing) AlertDialog(onDismissRequest = { clearing = false },
        title = { Text("Clear conversation?") },
        text = { Text("Delete sent messages and replies from this phone? Unsent text will stay.") },
        confirmButton = { TextButton(onClick = { vm.clearHistory(); clearing = false; close() }) { Text("Clear") } },
        dismissButton = { TextButton(onClick = { clearing = false }) { Text("Cancel") } })
}

@Composable
internal fun ModelPicker(vm: Writer) {
    if (vm.route == Route.Local) return
    val options = Route.entries.filterNot { it == Route.Local }
    if (options.size < 2) return
    var choosing by remember { mutableStateOf(false) }
    Box {
        Control("Switch model", !vm.sending && !vm.busy) { choosing = true }
        DropdownMenu(expanded = choosing, onDismissRequest = { choosing = false }) {
            Text("OpenRouter · paid", Modifier.padding(16.dp, 8.dp), style = MaterialTheme.typography.labelMedium)
            options.forEach { route ->
                DropdownMenuItem(text = { Text(route.label + "  $" + if (route == vm.route) "  ✓" else "") },
                    onClick = { vm.choose(route); choosing = false })
            }
        }
    }
}

@Composable
internal fun NavigationRow(label: String, detail: String = "", enabled: Boolean = true, onClick: () -> Unit) {
    OutlinedButton(onClick = onClick, enabled = enabled, shape = androidx.compose.foundation.shape.RoundedCornerShape(22.dp),
        border = androidx.compose.foundation.BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = if (enabled) .80f else .3f)),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp)) {
        Column(Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.titleMedium)
            if (detail.isNotEmpty()) Text(detail, style = MaterialTheme.typography.bodySmall)
        }
        Text("›", style = MaterialTheme.typography.headlineSmall)
    }
}
