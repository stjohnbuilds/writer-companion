package books.companion

import androidx.compose.foundation.layout.*
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.ui.focus.*
import androidx.compose.ui.input.key.*
import androidx.compose.ui.semantics.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.ui.Alignment
import androidx.compose.ui.semantics.Role
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color

@Composable
internal fun SettingsPage(vm: Writer, go: (String) -> Unit, back: () -> Unit) {
    var clearing by remember { mutableStateOf(false) }
    val model = rememberModel()
    val connected = if (vm.route == Route.Local) model.servers.active != null else model.hostedState == KeyState.Saved
    val checking = model.hostedState == KeyState.Loading || model.localState == KeyState.Loading
    val transparent = ListItemDefaults.colors(containerColor = Color.Transparent)
    Page("Settings", back, padded = false) {
        NavigationRow("Connect a model", if (checking) "" else if (!connected) "Not set up"
            else if (vm.route == Route.Local) "Local · " + model.servers.active?.name.orEmpty() else "OpenRouter") { go("settings/connections") }
        NavigationRow("Updates", "Version " + BuildConfig.VERSION_NAME, enabled = !vm.sending) { go("settings/updates") }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        ListItem(headlineContent = { Text("Dark mode") }, colors = transparent,
            trailingContent = { Switch(checked = vm.darkMode, onCheckedChange = null) },
            modifier = Modifier.fillMaxWidth().toggleable(vm.darkMode, role = Role.Switch, onValueChange = vm::changeTheme))
        if (vm.history.isNotEmpty()) {
            val enabled = vm.canSwitch && !vm.sending
            ListItem(headlineContent = { Text("Clear conversation", color = MaterialTheme.colorScheme.error) },
                colors = transparent,
                modifier = Modifier.fillMaxWidth().alpha(if (enabled) 1f else .38f)
                    .clickable(enabled = enabled, role = Role.Button) { clearing = true })
        }
    }
    if (clearing) AlertDialog(onDismissRequest = { clearing = false },
        title = { Text("Clear this chat?") },
        text = { Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("“" + (vm.recent.firstOrNull { it.id == vm.active.id }?.title?.trim()?.replace('\n', ' ')?.let {
                if (it.length > 40) it.take(40) + "…" else it } ?: "This chat") + "”",
                fontWeight = androidx.compose.ui.text.font.FontWeight.Medium)
            Text("This deletes its messages and replies from this phone. Text you haven’t sent stays.")
        } },
        confirmButton = { TextButton(onClick = { vm.clearHistory(); clearing = false; back() }) {
            Text("Clear", color = MaterialTheme.colorScheme.error) } },
        dismissButton = { TextButton(onClick = { clearing = false }) { Text("Cancel") } })
}

// A standard list row with a chevron. Every row that opens another screen uses this.
@Composable
internal fun NavigationRow(label: String, detail: String = "", enabled: Boolean = true, onClick: () -> Unit) {
    ListItem(
        headlineContent = { Text(label) },
        supportingContent = if (detail.isEmpty()) null else ({ Text(detail) }),
        trailingContent = { Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null) },
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
        modifier = Modifier.fillMaxWidth().alpha(if (enabled) 1f else .38f)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick))
}
