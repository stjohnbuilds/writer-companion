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
internal fun ModelPicker(vm: Writer, position: Modifier, close: () -> Unit) {
    // Lay out inside the same pane as the header, even in the right half of split screen.
    val selected = remember { FocusRequester() }
    BackHandler(onBack = close)
    Box(Modifier.fillMaxSize().clickable(interactionSource = remember { MutableInteractionSource() },
        indication = null, onClickLabel = "Close model list", onClick = close))
    Box(position, contentAlignment = Alignment.TopEnd) {
        Surface(shape = MaterialTheme.shapes.medium, shadowElevation = 4.dp,
            color = MaterialTheme.colorScheme.surfaceContainer,
            modifier = Modifier.widthIn(max = 244.dp).width(IntrinsicSize.Max)
                .semantics { paneTitle = "Choose model" }
                .onPreviewKeyEvent {
                    if (it.key == Key.Escape && it.type == KeyEventType.KeyDown) { close(); true } else false
                }) {
            Column(Modifier.verticalScroll(rememberScrollState()).padding(vertical = 6.dp)) {
                Text("OpenRouter · paid", Modifier.padding(16.dp, 8.dp), style = MaterialTheme.typography.labelMedium)
                Route.entries.filterNot { it == Route.Local }.forEach { route ->
                    val current = route == vm.route
                    DropdownMenuItem(text = { Text(route.label + "  $" + if (current) "  ✓" else "") },
                        modifier = (if (current) Modifier.focusRequester(selected) else Modifier)
                            .semantics { this.selected = current },
                        onClick = { vm.choose(route); close() })
                }
            }
        }
    }
    LaunchedEffect(Unit) { selected.requestFocus() }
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
