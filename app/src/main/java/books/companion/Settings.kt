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
    val transparent = ListItemDefaults.colors(containerColor = Color.Transparent)
    Page("Settings", back, padded = false) {
        NavigationRow("Connections") { go("settings/connections") }
        NavigationRow("Updates", enabled = !vm.sending) { go("settings/updates") }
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
        Text("Version " + BuildConfig.VERSION_NAME, Modifier.padding(16.dp),
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
    if (clearing) AlertDialog(onDismissRequest = { clearing = false },
        title = { Text("Clear conversation?") },
        text = { Text("Delete sent messages and replies from this phone? Unsent text will stay.") },
        confirmButton = { TextButton(onClick = { vm.clearHistory(); clearing = false; back() }) { Text("Clear") } },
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
                    DropdownMenuItem(text = { Text(route.label + if (current) "  ✓" else "") },
                        modifier = (if (current) Modifier.focusRequester(selected) else Modifier)
                            .semantics { this.selected = current },
                        onClick = { vm.choose(route); close() })
                }
            }
        }
    }
    LaunchedEffect(Unit) { selected.requestFocus() }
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
