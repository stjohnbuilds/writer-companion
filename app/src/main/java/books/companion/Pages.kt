package books.companion

import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

// Rule is: every screen past the chat is a real full screen with a top app bar and the system Back button.
// Dialogs are only for confirmations. The place a screen sits in is one saved path such as "settings/connections".

// A full screen with a top bar. The arrow does what system Back does, so both always agree.
// systemBack = false lets a screen handle system Back itself (for example to step out of an edit first).
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun Page(title: String, back: () -> Unit, padded: Boolean = true, systemBack: Boolean = true,
                  bottom: (@Composable ColumnScope.() -> Unit)? = null, content: @Composable ColumnScope.() -> Unit) {
    BackHandler(enabled = systemBack, onBack = back)
    val dispatcher = LocalOnBackPressedDispatcherOwner.current?.onBackPressedDispatcher
    Scaffold(Modifier.fillMaxSize(), containerColor = MaterialTheme.colorScheme.surface, topBar = {
        TopAppBar(
            title = { Text(title, fontFamily = FontFamily.Serif, maxLines = 1, overflow = TextOverflow.Ellipsis) },
            navigationIcon = {
                IconButton(onClick = { dispatcher?.onBackPressed() ?: back() }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface))
    }) { inner ->
        Column(Modifier.padding(inner).consumeWindowInsets(inner).imePadding()) {
            Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())
                .then(if (padded) Modifier.padding(16.dp) else Modifier),
                verticalArrangement = Arrangement.spacedBy(if (padded) 12.dp else 0.dp), content = content)
            // Stays in view above the keyboard.
            if (bottom != null) Column(Modifier.fillMaxWidth().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp), content = bottom)
        }
    }
}

// An outlined button whose outline stays readable when it is disabled.
@Composable
internal fun OutlinedAction(onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true,
                            content: @Composable RowScope.() -> Unit) {
    OutlinedButton(onClick = onClick, modifier = modifier, enabled = enabled,
        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary,
            disabledContentColor = MaterialTheme.colorScheme.onSurface.copy(alpha = .6f)),
        border = BorderStroke(1.dp, if (enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = .6f)),
        content = content)
}

// "Try again" that looks tappable: accent colour, underlined, with a refresh icon.
@Composable
internal fun RetryLink(onClick: () -> Unit) {
    TextButton(onClick = onClick, contentPadding = PaddingValues(0.dp)) {
        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text("Try again", textDecoration = TextDecoration.Underline)
    }
}

// The empty part of a progress bar, dark enough to see on the page colour.
@Composable
internal fun progressTrack() = MaterialTheme.colorScheme.outline.copy(alpha = .35f)

// Rule is: screenshots are blocked only while a key is being typed, and never in debug builds,
// so the build server can photograph every screen.
@Composable
internal fun SecureWhile(on: Boolean) {
    val window = (LocalActivity.current as ComponentActivity).window
    DisposableEffect(on) {
        val apply = on && !BuildConfig.DEBUG
        if (apply) window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        onDispose { if (apply) window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE) }
    }
}

// The router: one saved path decides which screen shows. An empty path is the chat.
@Composable
internal fun Pages(where: String, vm: Writer, documents: DocumentAccess, go: (String) -> Unit, pop: () -> Unit) {
    when (where) {
        "settings" -> SettingsPage(vm, go, pop)
        "settings/connections" -> ConnectionsPage(vm, go, pop)
        "settings/connections/openrouter" -> OpenRouterPage(vm, pop)
        "settings/connections/local" -> LocalPage(vm, go, pop)
        "settings/connections/local/edit" -> LocalEditPage(vm, pop)
        "settings/updates" -> UpdatesPage(pop)
        "newproject" -> NewProjectPage(documents, pop)
        "docs" -> DocsPage(documents, go, pop)
        "docs/add" -> AddDocPage(documents, pop)
        "send" -> SendPage(vm, documents, pop)
        else -> LaunchedEffect(where) { pop() }
    }
}
