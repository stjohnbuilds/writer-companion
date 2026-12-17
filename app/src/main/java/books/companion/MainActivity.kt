package books.companion

import android.Manifest
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import androidx.lifecycle.lifecycleScope
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.*
import androidx.activity.enableEdgeToEdge
import androidx.core.view.WindowCompat
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.*
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.platform.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*

class MainActivity : ComponentActivity() {
    private val state by viewModels<Writer>()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        lifecycleScope.launch(Dispatchers.IO) {
            runCatching { ReleaseSource(applicationContext).cleanInstalledPackage() }
        }
        enableEdgeToEdge()
        setContent {
            val dark = state.darkMode
            SideEffect {
                WindowCompat.getInsetsController(window, window.decorView).apply {
                    isAppearanceLightStatusBars = !dark
                    isAppearanceLightNavigationBars = !dark
                }
            }
            val colors = if (dark) darkColorScheme(
                primary = Color(0xffeadcf6), onPrimary = Color(0xff302437),
                surface = Color(0xff171619), onSurface = Color(0xfff5f2f5),
                surfaceVariant = Color(0xff242326), onSurfaceVariant = Color(0xffd9d2dc), outlineVariant = Color(0xff454347),
                secondaryContainer = Color(0xff302d33), onSecondaryContainer = Color(0xfff5f2f5)
            ) else lightColorScheme(
                primary = Color(0xff503657), surface = Color(0xfffffaf4), onSurface = Color(0xff302437),
                surfaceVariant = Color(0xfff1e8ef), onSurfaceVariant = Color(0xff736775),
                secondaryContainer = Color(0xfff1e8ef), onSecondaryContainer = Color(0xff302437),
                outline = Color(0xff7a6a82), outlineVariant = Color(0xffe1d5df), error = Color(0xff9a354d)
            )
            // The system bars sit on the page colour, with no white strip under the buttons.
            SideEffect {
                window.isNavigationBarContrastEnforced = false
                window.setBackgroundDrawable(android.graphics.drawable.ColorDrawable(colors.surface.toArgb()))
            }
            MaterialTheme(colorScheme = colors) {
                WriterScreen(state)
            }
        }
    }
    override fun onStop() {
        if (!isChangingConfigurations) state.pause()
        super.onStop()
    }
}

@Composable
private fun WriterScreen(vm: Writer) {
    val activity = LocalActivity.current as ComponentActivity
    val documents = remember(activity) { androidx.lifecycle.ViewModelProvider(activity)[DocumentAccess::class.java] }
    val focus = LocalFocusManager.current
    // Which screen shows: an empty path is the chat, anything else is a page (see Pages.kt).
    var where by rememberSaveable { mutableStateOf("") }
    LaunchedEffect(vm.active.id, documents.busy) { documents.enter(vm.active.id) }
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        if (it) vm.record() else scope.launch {
            val answer = snackbar.showSnackbar("Dictation needs the microphone.", actionLabel = "Open settings",
                duration = SnackbarDuration.Long)
            if (answer == SnackbarResult.ActionPerformed) activity.startActivity(
                Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    android.net.Uri.parse("package:" + activity.packageName)))
        }
    }
    DisposableEffect(vm.busy) {
        val flag = WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
        if (vm.busy) activity.window.addFlags(flag)
        onDispose { activity.window.clearFlags(flag) }
    }
    var projectMenu by remember { mutableStateOf(false) }
    val model = rememberModel()
    // With nothing saved for the chosen model, sending opens the key screen instead of asking to confirm.
    // Passing problems appear as a snackbar with one action instead of a text button in the layout.
    val problem = if (vm.failed) "Couldn’t save your message." else vm.message
    LaunchedEffect(problem, vm.loaded, vm.saving) {
        if (problem != null) {
            val action = if (vm.failed || !vm.loaded) "Retry" else "Dismiss"
            val answer = snackbar.showSnackbar(problem, actionLabel = action, duration = SnackbarDuration.Indefinite)
            if (answer == SnackbarResult.ActionPerformed) {
                vm.message = null
                if (vm.failed) vm.store() else if (!vm.loaded) vm.load()
            }
        }
    }
    val keyMissing = if (vm.route == Route.Local) model.localState == KeyState.Empty else model.hostedState == KeyState.Empty
    val drawer = rememberDrawerState(DrawerValue.Closed)
    val stateHolder = androidx.compose.runtime.saveable.rememberSaveableStateHolder()
    val go = { next: String ->
        focus.clearFocus()
        scope.launch { drawer.snapTo(DrawerValue.Closed) }
        where = next
    }
    val pop = { where = if ('/' in where) where.substringBeforeLast('/') else "" }
    val openSettings = { go("settings") }
    val addKey = { go(if (vm.route == Route.Local) "settings/connections/local" else "settings/connections/openrouter") }
    // One way to send: Connect a model first when nothing is set up, otherwise confirm or send.
    val askToConnect = {
        scope.launch {
            val answer = snackbar.showSnackbar("Connect a model first.", actionLabel = "Connect",
                duration = SnackbarDuration.Long)
            if (answer == SnackbarResult.ActionPerformed) addKey()
        }
        Unit
    }
    val trySend = {
        focus.clearFocus()
        if (keyMissing && vm.canSend) askToConnect() else vm.requestSend()
    }
    stateHolder.SaveableStateProvider(where.ifEmpty { "chat" }) {
    if (where.isNotEmpty()) Pages(where, vm, documents, go, pop)
    else ModalNavigationDrawer(drawerState = drawer, gesturesEnabled = drawer.isOpen || vm.canSwitch,
        drawerContent = {
            ChatDrawer(vm, openSettings) { id ->
                focus.clearFocus()
                vm.select(id)
                scope.launch { drawer.close() }
            }
        }) {
        Surface(Modifier.fillMaxSize()) {
            BoxWithConstraints(Modifier.fillMaxSize().safeDrawingPadding().imePadding(),
                contentAlignment = Alignment.TopCenter) {
                val height = maxHeight
                val pane = Modifier.widthIn(max = 760.dp).fillMaxSize().padding(horizontal = 12.dp)
                Column(pane) {
                    if (height >= 200.dp) ChatHeader(vm, documents, projectMenu, { projectMenu = it },
                        openDrawer = { focus.clearFocus(); scope.launch { drawer.open() } }, go = go)
                    Box(Modifier.weight(1f).fillMaxWidth()) {
                        stateHolder.SaveableStateProvider(vm.active.id) {
                            Conversation(vm, Modifier.fillMaxSize(), retry = { question -> if (keyMissing) askToConnect() else { vm.edit(question); trySend() } })
                        }
                        val hasProject = documents.project != null
                        val hasDoc = documents.project?.docs?.isNotEmpty() == true
                        val hasModel = if (vm.route == Route.Local) model.servers.active != null else model.hostedState == KeyState.Saved
                        if (vm.loaded && vm.history.isEmpty() && !(hasProject && hasDoc && hasModel))
                            GetStarted(hasProject, hasDoc, hasModel,
                                chooseProject = { if (documents.projects.isEmpty()) go("newproject") else projectMenu = true },
                                addDoc = { go("docs/add") }, connect = { go("settings/connections") },
                                modifier = Modifier.fillMaxSize())
                        SnackbarHost(snackbar, Modifier.align(Alignment.BottomCenter))
                    }
                    if (vm.currentReply != null) {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text("Writing…", Modifier.padding(start = 6.dp), style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.weight(1f))
                            TextButton(onClick = vm::stopReply, enabled = !vm.committing) { Text("Stop reply") }
                        }
                    }
                    key(vm.active.id) { DocBar(vm, documents, openSend = { go("send") }, addDoc = { go("docs/add") }) }
                    key(vm.active.id) { Composer(vm, height, onRecord = {
                        focus.clearFocus()
                        if (activity.checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED)
                            vm.record() else permission.launch(Manifest.permission.RECORD_AUDIO)
                    }, onSend = { trySend() }) }
                }
            }
        }
    }
    }
    if (vm.confirming) AlertDialog(onDismissRequest = { vm.confirming = false },
        title = { Text("Send to " + vm.route.label + "?") },
        text = { Text(if (vm.route == Route.Local) "Send this message and recent local context to your configured private server?" else "This uses OpenRouter credits. Each send includes your message and up to eight recent exchanges with this model. Audio stays on this phone.") },
        confirmButton = { TextButton(onClick = { vm.confirming = false; vm.approve(); vm.send() }) { Text("Send") } },
        dismissButton = { TextButton(onClick = { vm.confirming = false }) { Text("Cancel") } })
}

@Composable
private fun Conversation(vm: Writer, modifier: Modifier, retry: (String) -> Unit) {
    val list = rememberLazyListState()
    val newest = vm.history.lastOrNull()?.seq
    LaunchedEffect(newest) {
        if (newest != null && (vm.queued(newest) || newest == vm.currentReply)) list.scrollToItem(0)
    }
    LazyColumn(modifier, state = list, reverseLayout = true, contentPadding = PaddingValues(vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.Bottom)) {
        items(vm.history.asReversed(), key = { it.seq }) { turn ->
            val running = turn.seq == vm.currentReply
            val queued = vm.queued(turn.seq)
            val interrupted = !running && !queued && turn.answer.isEmpty()
            val reply = when {
                running -> vm.partial.ifBlank { "Thinking…" }
                queued -> "Waiting…"
                interrupted -> vm.problem(turn.seq)
                else -> turn.answer
            }
            Column {
                Turn(turn.question, reply, interrupted)
                if (interrupted && vm.active.text.isEmpty() && !vm.busy && vm.editable) {
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        if (turn.seq == newest) RetryLink { retry(turn.question) }
                        TextButton(onClick = { vm.edit(turn.question) }, contentPadding = PaddingValues(0.dp)) { Text("Edit message") }
                    }
                }
            }
        }
    }
}

@Composable
private fun Turn(question: String, answer: String, incomplete: Boolean = false) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 6.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (question.isNotEmpty()) Surface(Modifier.align(Alignment.End).padding(start = 24.dp),
            shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.secondaryContainer) {
            SelectionContainer { Text(question, Modifier.padding(14.dp, 10.dp), fontFamily = FontFamily.Serif, lineHeight = 23.sp) }
        }
        SelectionContainer { Text(answer, color = if (incomplete) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface, fontFamily = FontFamily.Serif, lineHeight = 24.sp) }
    }
}
