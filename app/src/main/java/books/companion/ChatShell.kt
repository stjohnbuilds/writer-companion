package books.companion

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

// The chat's top bar: menu, the project (a drop-down), the model under it (a drop-down), and Settings.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ChatHeader(vm: Writer, documents: DocumentAccess, projectMenu: Boolean, showProjectMenu: (Boolean) -> Unit,
                        openDrawer: () -> Unit, go: (String) -> Unit) {
    TopAppBar(
        windowInsets = WindowInsets(0),
        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
        navigationIcon = {
            IconButton(onClick = openDrawer, enabled = vm.canSwitch) { Icon(Icons.Default.Menu, contentDescription = "Chats") }
        },
        title = {
            Column {
                ProjectTitle(vm, documents, projectMenu, showProjectMenu, go)
                ModelLine(vm)
            }
        },
        actions = {
            IconButton(onClick = { go("settings") }, enabled = !vm.busy) {
                Icon(Icons.Default.Settings, contentDescription = "Settings")
            }
        })
}

@Composable
private fun ProjectTitle(vm: Writer, documents: DocumentAccess, open: Boolean, show: (Boolean) -> Unit, go: (String) -> Unit) {
    val project = documents.project
    Box {
        Row(Modifier.testTag("project-title").clickable(enabled = vm.canSwitch && !documents.busy) { show(true) },
            verticalAlignment = Alignment.CenterVertically) {
            Text(project?.name ?: "Choose project", Modifier.weight(1f, fill = false), fontFamily = FontFamily.Serif,
                color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold, maxLines = 1,
                overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.titleMedium)
            Icon(Icons.Default.ArrowDropDown, contentDescription = null)
        }
        DropdownMenu(expanded = open, onDismissRequest = { show(false) }) {
            documents.projects.forEach { item ->
                DropdownMenuItem(
                    text = { Text(item.name, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    leadingIcon = { if (item.id == project?.id) Icon(Icons.Default.Check, contentDescription = "Current project") else Spacer(Modifier.size(24.dp)) },
                    onClick = { show(false); documents.attach(item.id) })
            }
            if (project != null) DropdownMenuItem(text = { Text("No project") }, leadingIcon = { Spacer(Modifier.size(24.dp)) },
                onClick = { show(false); documents.attach("") })
            if (documents.projects.isNotEmpty()) HorizontalDivider()
            DropdownMenuItem(text = { Text("New project…") }, leadingIcon = { Icon(Icons.Default.Add, contentDescription = null) },
                onClick = { show(false); go("newproject") })
            if (project != null) DropdownMenuItem(text = { Text("Docs in this project…") },
                leadingIcon = { Icon(Icons.AutoMirrored.Filled.List, contentDescription = null) }, onClick = { show(false); go("docs") })
        }
    }
}

@Composable
private fun ModelLine(vm: Writer) {
    var open by remember { mutableStateOf(false) }
    val hosted = Route.entries.filterNot { it == Route.Local }
    val color = MaterialTheme.colorScheme.onSurfaceVariant
    if (vm.route == Route.Local) {
        Text("Local model", style = MaterialTheme.typography.labelMedium, color = color)
        return
    }
    Box {
        Row(Modifier.testTag("model-title").clickable(enabled = !vm.sending && !vm.busy) { open = true },
            verticalAlignment = Alignment.CenterVertically) {
            Text(vm.route.label, Modifier.weight(1f, fill = false), style = MaterialTheme.typography.labelMedium,
                color = color, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = color, modifier = Modifier.size(18.dp))
        }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            Text("OpenRouter · paid", Modifier.padding(16.dp, 8.dp), style = MaterialTheme.typography.labelMedium, color = color)
            hosted.forEach { route ->
                DropdownMenuItem(text = { Text(route.label) },
                    leadingIcon = { if (route == vm.route) Icon(Icons.Default.Check, contentDescription = "Current model") else Spacer(Modifier.size(24.dp)) },
                    onClick = { vm.choose(route); open = false })
            }
        }
    }
}

// Shown on an empty chat until a project, a Doc and a model are set up.
@Composable
internal fun GetStarted(hasProject: Boolean, hasDoc: Boolean, hasModel: Boolean, chooseProject: () -> Unit,
                        addDoc: () -> Unit, connect: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier.verticalScroll(rememberScrollState()).padding(horizontal = 24.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp, Alignment.CenterVertically)) {
        Text("Get started", style = MaterialTheme.typography.headlineSmall, fontFamily = FontFamily.Serif)
        Step("1", "Pick or make a project for this chat.", "Choose a project", hasProject, true, null, chooseProject)
        Step("2", "Add the Doc your words go into.", "Add a Doc", hasDoc, hasProject, "Choose a project first.", addDoc)
        Step("3", "Connect a model so the chat can answer.", "Connect a model", hasModel, true, null, connect)
    }
}

@Composable
private fun Step(number: String, text: String, action: String, done: Boolean, enabled: Boolean, whyNot: String?, onClick: () -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.Top) {
        // Done and not done use the same circle, so the column of steps stays straight.
        Surface(shape = CircleShape, modifier = Modifier.size(32.dp),
            color = if (done) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondaryContainer) {
            Box(contentAlignment = Alignment.Center) {
                if (done) Icon(Icons.Default.Check, contentDescription = "Done", tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(20.dp))
                else Text(number, style = MaterialTheme.typography.titleSmall)
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(text, Modifier.padding(top = 4.dp), style = MaterialTheme.typography.bodyLarge)
            if (!done) FilledTonalButton(onClick = onClick, enabled = enabled) { Text(action) }
            if (!done && !enabled && whyNot != null) Text(whyNot, style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
