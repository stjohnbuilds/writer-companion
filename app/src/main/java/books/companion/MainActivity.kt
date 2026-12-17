package books.companion

import android.Manifest
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import androidx.lifecycle.lifecycleScope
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
                surfaceVariant = Color(0xff242326), outlineVariant = Color(0xff454347),
                secondaryContainer = Color(0xff302d33), onSecondaryContainer = Color(0xfff5f2f5)
            ) else lightColorScheme(
                primary = Color(0xff503657), surface = Color(0xfffffaf4), onSurface = Color(0xff302437),
                surfaceVariant = Color(0xfff1e8ef), onSurfaceVariant = Color(0xff736775),
                secondaryContainer = Color(0xfff1e8ef), onSecondaryContainer = Color(0xff302437),
                outlineVariant = Color(0xffe1d5df), error = Color(0xff9a354d)
            )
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
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        if (it) vm.record() else vm.message = "Allow microphone access in Android settings to dictate."
    }
    DisposableEffect(vm.busy) {
        val flag = WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
        if (vm.busy) activity.window.addFlags(flag)
        onDispose { activity.window.clearFlags(flag) }
    }
    var picking by remember { mutableStateOf(false) }
    val drawer = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val stateHolder = androidx.compose.runtime.saveable.rememberSaveableStateHolder()
    val go = { next: String ->
        focus.clearFocus()
        scope.launch { drawer.snapTo(DrawerValue.Closed) }
        where = next
    }
    val pop = { where = if ('/' in where) where.substringBeforeLast('/') else "" }
    val openSettings = { go("settings") }
    stateHolder.SaveableStateProvider(where.ifEmpty { "chat" }) {
    if (where.isNotEmpty()) Pages(where, vm, documents, go, pop)
    else ModalNavigationDrawer(drawerState = drawer, gesturesEnabled = !picking && (drawer.isOpen || vm.canSwitch),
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
                val compact = height < 690.dp
                val narrow = maxWidth < 350.dp
                val titleSize = when {
                    maxWidth < 315.dp -> 14.sp
                    narrow -> 16.sp
                    compact -> 18.sp
                    else -> 20.sp
                }
                val pane = Modifier.widthIn(max = 760.dp).fillMaxSize().padding(horizontal = 12.dp)
                val header = if (compact) 48.dp else 58.dp
                Column(pane) {
                    if (height >= 200.dp) Row(Modifier.fillMaxWidth().height(header),
                        verticalAlignment = Alignment.CenterVertically) {
                        Control("Chats", vm.canSwitch) {
                            focus.clearFocus()
                            scope.launch { drawer.open() }
                        }
                        if (this@BoxWithConstraints.maxWidth >= 390.dp) Image(painterResource(R.drawable.icon), null,
                            Modifier.size(if (compact) 30.dp else 34.dp).clip(RoundedCornerShape(10.dp)))
                        Text((documents.project?.name ?: "Writer Manager") + "  ▾", fontFamily = FontFamily.Serif,
                            color = MaterialTheme.colorScheme.primary, fontSize = titleSize,
                            fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                                .clickable(enabled = vm.canSwitch && !documents.busy) { go("project") }
                                .padding(start = if (narrow) 0.dp else 8.dp))
                        if (!drawer.isOpen && vm.route != Route.Local && Route.entries.count { it != Route.Local } > 1)
                            Control("Switch model", !vm.sending && !vm.busy) {
                                focus.clearFocus()
                                picking = true
                            }
                        if (!drawer.isOpen) Control("Settings", !vm.busy, openSettings)
                        else Spacer(Modifier.width(48.dp))
                    }
                    stateHolder.SaveableStateProvider(vm.active.id) {
                        Conversation(vm, Modifier.weight(1f).fillMaxWidth())
                    }
                    if (vm.failed || vm.message != null) {
                        TextButton(onClick = {
                            vm.message = null
                            if (vm.failed) vm.store() else if (!vm.loaded) vm.load()
                        }, modifier = Modifier.heightIn(max = 90.dp)) {
                            Text(if (vm.failed) "Save failed · Retry" else vm.message.orEmpty() +
                                if (vm.loaded) "  Dismiss" else "  Retry", color = MaterialTheme.colorScheme.error)
                        }
                    }
                    if (vm.currentReply != null) {
                        TextButton(onClick = vm::stopReply, enabled = !vm.committing) { Text("Stop reply") }
                    }
                    key(vm.active.id) { DocBar(vm, documents) { go("send") } }
                    key(vm.active.id) { Composer(vm, height, onRecord = {
                        focus.clearFocus()
                        if (activity.checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED)
                            vm.record() else permission.launch(Manifest.permission.RECORD_AUDIO)
                    }, onSend = {
                        focus.clearFocus()
                        vm.requestSend()
                    }) }
                }
                if (picking) ModelPicker(vm, pane.padding(top = header, end = 48.dp)) { picking = false }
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
private fun Conversation(vm: Writer, modifier: Modifier) {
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
                    TextButton(onClick = { vm.edit(turn.question) }) { Text("Edit message") }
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
