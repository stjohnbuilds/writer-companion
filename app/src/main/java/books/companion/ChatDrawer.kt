package books.companion

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

@Composable
internal fun ChatDrawer(vm: Writer, settings: () -> Unit, select: (String?) -> Unit) {
    ModalDrawerSheet {
        Column(Modifier.fillMaxSize().padding(horizontal = 12.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                TextButton(enabled = vm.canSwitch, onClick = { select(null) }) {
                    Text("+ New chat", style = MaterialTheme.typography.titleMedium)
                }
                Spacer(Modifier.weight(1f))
                Control("Settings", !vm.busy, settings)
            }
            if (vm.recent.isNotEmpty()) {
                Text("Recent chats", Modifier.padding(12.dp, 14.dp),
                    style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                LazyColumn(Modifier.weight(1f)) {
                    items(vm.recent, key = { it.id }) { chat ->
                        NavigationDrawerItem(
                            label = { Text(chat.title.trim().replace('\n',' '), maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            selected = vm.active.id == chat.id,
                            onClick = { if (vm.canSwitch) select(chat.id) })
                    }
                }
            }
        }
    }
}
