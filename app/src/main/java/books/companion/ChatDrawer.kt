package books.companion

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

// The drawer: New chat first, then recent chats, then Settings. Press and hold a chat to rename or delete it.
@Composable
internal fun ChatDrawer(vm: Writer, settings: () -> Unit, select: (String?) -> Unit) {
    // The hint about press and hold goes away for good once a chat menu has been opened.
    val hints = LocalContext.current.getSharedPreferences("hints", 0)
    var hintSeen by remember { mutableStateOf(hints.getBoolean("chatMenu", false)) }
    var renaming by remember { mutableStateOf<Recent?>(null) }
    var deleting by remember { mutableStateOf<Recent?>(null) }
    ModalDrawerSheet {
        Column(Modifier.fillMaxSize().padding(horizontal = 12.dp)) {
            Spacer(Modifier.height(12.dp))
            NavigationDrawerItem(
                label = { Text("New chat", style = MaterialTheme.typography.titleMedium) },
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                selected = false, onClick = { if (vm.canSwitch) select(null) })
            Text("Recent chats", Modifier.padding(16.dp, 14.dp, 16.dp, 4.dp),
                style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (vm.recent.isEmpty()) {
                Text("No chats yet", Modifier.padding(16.dp, 8.dp).weight(1f),
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else {
                if (!hintSeen) Text("Press and hold a chat to rename or delete it.", Modifier.padding(16.dp, 0.dp, 16.dp, 8.dp),
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                LazyColumn(Modifier.weight(1f)) {
                    items(vm.recent, key = { it.id }) { chat ->
                        ChatRow(chat, vm.active.id == chat.id, vm.canSwitch,
                            used = { hints.edit().putBoolean("chatMenu", true).apply(); hintSeen = true },
                            open = { if (vm.canSwitch) select(chat.id) },
                            rename = { renaming = chat }, delete = { deleting = chat })
                    }
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            NavigationDrawerItem(
                label = { Text("Settings") },
                icon = { Icon(Icons.Default.Settings, contentDescription = null) },
                selected = false, onClick = { if (!vm.busy) settings() },
                modifier = Modifier.padding(vertical = 8.dp))
        }
    }
    renaming?.let { chat ->
        var name by rememberSaveable(chat.id) { mutableStateOf(chat.title.trim().replace('\n', ' ')) }
        val focus = remember { FocusRequester() }
        AlertDialog(onDismissRequest = { renaming = null },
            title = { Text("Rename chat") },
            text = {
                OutlinedTextField(name, { name = it.take(90) }, singleLine = true, label = { Text("Chat title") },
                    modifier = Modifier.fillMaxWidth().focusRequester(focus))
                LaunchedEffect(Unit) { focus.requestFocus() }
            },
            confirmButton = { TextButton(onClick = { vm.rename(chat.id, name); renaming = null }) { Text("Save") } },
            dismissButton = { TextButton(onClick = { renaming = null }) { Text("Cancel") } })
    }
    deleting?.let { chat ->
        AlertDialog(onDismissRequest = { deleting = null },
            title = { Text("Delete “" + chat.title.trim().replace('\n', ' ').take(40) + "”?") },
            text = { Text("This removes the chat and its messages from this phone. It can’t be undone.") },
            confirmButton = {
                TextButton(onClick = { vm.delete(chat.id); deleting = null }) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = { TextButton(onClick = { deleting = null }) { Text("Cancel") } })
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ChatRow(chat: Recent, selected: Boolean, enabled: Boolean, used: () -> Unit, open: () -> Unit,
                    rename: () -> Unit, delete: () -> Unit) {
    var menu by remember { mutableStateOf(false) }
    Box {
        Surface(
            color = if (selected) MaterialTheme.colorScheme.secondaryContainer
                else if (menu) MaterialTheme.colorScheme.surfaceVariant else androidx.compose.ui.graphics.Color.Transparent,
            shape = CircleShape,
            modifier = Modifier.fillMaxWidth()
                .combinedClickable(enabled = enabled, onClick = open, onLongClick = { menu = true; used() },
                    onLongClickLabel = "Rename or delete")) {
            Row(Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Text(chat.title.trim().replace('\n', ' '), maxLines = 1, overflow = TextOverflow.Ellipsis,
                    fontFamily = FontFamily.Serif, style = MaterialTheme.typography.bodyLarge)
            }
        }
        DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
            Text(chat.title.trim().replace('\n', ' '), Modifier.widthIn(max = 220.dp).padding(horizontal = 12.dp, vertical = 8.dp),
                maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            HorizontalDivider()
            DropdownMenuItem(text = { Text("Rename") }, onClick = { menu = false; rename() })
            DropdownMenuItem(text = { Text("Delete") }, onClick = { menu = false; delete() })
        }
    }
}
