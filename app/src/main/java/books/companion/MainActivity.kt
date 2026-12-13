package books.companion

import android.Manifest
import android.content.*
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.*
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.*
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.*
import androidx.compose.ui.platform.*
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.*
import androidx.compose.ui.text.font.*
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import java.text.SimpleDateFormat
import java.util.*

private val plum = Color(0xff503657)
private val muted = Color(0xff736775)
private val paper = Color(0xfffffaf4)
private val ink = Color(0xff302437)
private val pale = Color(0xfff1e8ef)
private val berry = Color(0xff9a354d)
private val serif = FontFamily.Serif

class MainActivity : ComponentActivity() {
    private val state by viewModels<Writer>()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme(colorScheme = lightColorScheme(primary = plum, surface = paper, onSurface = ink)) {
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
    val context = LocalContext.current
    val focus = LocalFocusManager.current
    val activity = context as ComponentActivity
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        if (it) vm.record() else vm.message = "Microphone access is off. You can type or enable it in Android settings."
    }
    DisposableEffect(vm.busy) {
        val flag = WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
        if (vm.busy) activity.window.addFlags(flag)
        onDispose { activity.window.clearFlags(flag) }
    }
    var library by remember { mutableStateOf(false) }
    var delete by remember { mutableStateOf(false) }
    var copied by remember { mutableStateOf(false) }
    LaunchedEffect(copied) { if(copied) { kotlinx.coroutines.delay(1600); copied = false } }
    val draft = vm.active
    val text = draft.text
    val available = vm.loaded && !vm.busy && !vm.failed && !vm.saving
    val stats = remember(text) { Regex("\\S+").findAll(text).count() }
    val typing = WindowInsets.ime.getBottom(LocalDensity.current) > 0
    BoxWithConstraints(Modifier.fillMaxSize().background(paper).safeDrawingPadding().imePadding(),
        contentAlignment=Alignment.TopCenter) {
        val short = maxHeight < 390.dp
        val tiny = maxHeight < 245.dp
        val narrow = maxWidth < 350.dp
        val headerWidth = maxWidth
        val showTitle = maxWidth >= (if (short) 510.dp else 435.dp)
        val copy: () -> Unit = {
            context.getSystemService(android.content.ClipboardManager::class.java)!!
                .setPrimaryClip(ClipData.newPlainText("Draft", text))
            copied = true
        }
        Column(Modifier.widthIn(max=720.dp).fillMaxSize(), horizontalAlignment=Alignment.CenterHorizontally) {
        if (!tiny) {
        Row(Modifier.fillMaxWidth().padding(horizontal=16.dp, vertical=6.dp),
            verticalAlignment = Alignment.CenterVertically) {
            if (!narrow && (!short || headerWidth >= 400.dp)) Image(painterResource(R.drawable.icon), null, Modifier.size(34.dp).clip(RoundedCornerShape(11.dp)))
            Spacer(Modifier.width(10.dp))
            if (showTitle) Text("Companion", fontFamily=serif, fontSize=21.sp, color=ink,
                maxLines=1, overflow=TextOverflow.Ellipsis, modifier=Modifier.weight(1f))
            else Spacer(Modifier.weight(1f))
            if (short && headerWidth >= 340.dp) TextButton(enabled=available && text.isNotBlank(), onClick={vm.select(Draft())}) { Text("+ New") }
            ModelButton(available)
            UpdatesButton(available)
            TextButton(enabled=available, onClick={focus.clearFocus(); library=true}) { Text("Drafts") }
        }
        HorizontalDivider(color=Color(0xffe9ded8))
        }
        if (!typing && !short) Row(Modifier.fillMaxWidth().padding(horizontal=20.dp), verticalAlignment=Alignment.CenterVertically) {
            Text("DICTATION", fontWeight=FontWeight.SemiBold, color=muted, fontSize=11.sp, letterSpacing=1.8.sp,
                modifier=Modifier.weight(1f))
            TextButton(enabled=available && text.isNotBlank(), onClick={vm.select(Draft())}) { Text("+ New") }
        }
        key(draft.id) {
            var value by remember { mutableStateOf(TextFieldValue(text, TextRange(text.length))) }
            if (value.text != text) value = TextFieldValue(text, TextRange(text.length))
            val scroll = rememberScrollState()
            LaunchedEffect(text, vm.busy) { if (vm.busy) { withFrameNanos { }; scroll.scrollTo(scroll.maxValue) } }
            Box(Modifier.weight(1f).fillMaxWidth().padding(horizontal=20.dp).padding(top=if(typing) 8.dp else 0.dp)) {
                if(text.isEmpty() && !vm.busy) {
                    Column(Modifier.verticalScroll(rememberScrollState())) {
                        Text("What happens next?",
                            fontSize=26.sp, fontFamily=serif, color=plum, lineHeight=34.sp)
                        Spacer(Modifier.height(10.dp))
                        Text("Tap here to type, or use the microphone below.", color=muted, fontSize=16.sp)
                    }
                }
                BasicTextField(value, {
                    value = it
                    if (it.text != text) vm.edit(it.text)
                }, readOnly=vm.busy || !vm.loaded, textStyle=TextStyle(fontFamily=serif, fontSize=20.sp,
                    lineHeight=30.sp, color=ink), cursorBrush=SolidColor(plum),
                    modifier=Modifier.fillMaxSize().verticalScroll(scroll))
            }
        }
        vm.message?.let { note ->
            TextButton(onClick={vm.message=null; if(!vm.loaded) vm.load()}) {
                Text(note + if(vm.loaded) "  Dismiss" else "  Retry", color=berry)
            }
        }
        if (!short) Row(Modifier.fillMaxWidth().padding(horizontal=18.dp), verticalAlignment=Alignment.CenterVertically) {
            Text("$stats " + if(stats==1) "word" else "words", color=muted, fontSize=13.sp,
                modifier=Modifier.weight(1f))
            if (vm.beforeSpeech != null && available) TextButton(onClick={vm.edit(vm.beforeSpeech.orEmpty())}) {Text("Undo voice")}
            TextButton(enabled=text.isNotEmpty(), onClick=copy) { Text(if(copied) "Copied" else "Copy") }
            if (text.isNotEmpty() && vm.beforeSpeech == null && !typing) TextButton(enabled=available, onClick={delete=true}) {Text("Delete",color=berry)}
        }
        Column(Modifier.fillMaxWidth().background(pale, RoundedCornerShape(topStart=24.dp,topEnd=24.dp))
            .padding(horizontal=if(short) 10.dp else 18.dp,vertical=if(short) 5.dp else 12.dp),horizontalAlignment=Alignment.CenterHorizontally) {
            val recording = vm.phase == Phase.Listening
            var seconds by remember { mutableIntStateOf(0) }
            LaunchedEffect(recording) {
                seconds = 0
                val start = vm.listeningSince
                while (recording) {
                    kotlinx.coroutines.delay(500)
                    seconds = ((android.os.SystemClock.elapsedRealtime() - start) / 1000).toInt()
                }
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment=Alignment.CenterVertically) {
            if(short && !narrow) {
                if (vm.beforeSpeech != null && available)
                    TextButton(onClick={vm.edit(vm.beforeSpeech.orEmpty())}) { Text("Undo voice") }
                else if (!typing && text.isNotEmpty())
                    TextButton(enabled=available,onClick={delete=true}) { Text("Delete",color=berry) }
                else Text(if(vm.saving) "Saving…" else "$stats words",fontSize=13.sp,color=muted)
                TextButton(enabled=text.isNotEmpty(),onClick=copy) { Text(if(copied) "Copied" else "Copy") }
            }
            Button(onClick={
                focus.clearFocus()
                if(vm.busy) vm.pause()
                else if(context.checkSelfPermission(Manifest.permission.RECORD_AUDIO)==PackageManager.PERMISSION_GRANTED) vm.record()
                else permission.launch(Manifest.permission.RECORD_AUDIO)
            }, enabled=vm.loaded && (!vm.failed || vm.busy) && vm.phase!=Phase.Finishing,
                colors=ButtonDefaults.buttonColors(containerColor=if(recording) berry else plum),
                modifier=Modifier.height(if(short) 48.dp else 54.dp).weight(1f)) {
                val level by vm.meter.collectAsState()
                Canvas(Modifier.size(24.dp)) {
                    val unit=size.width/24
                    listOf(5,12,19,10,6).forEachIndexed { i, h ->
                        val height=unit*h*(if(recording) 0.45f + level else 1f)
                        val x=(4+4*i)*unit
                        drawLine(Color.White, androidx.compose.ui.geometry.Offset(x,center.y-height/2),
                            androidx.compose.ui.geometry.Offset(x,center.y+height/2),2.3f*unit,StrokeCap.Round)
                    }
                }
                Spacer(Modifier.width(10.dp))
                Text(when(vm.phase) {
                    Phase.Idle -> if(short || narrow) "Dictate" else if(text.isBlank()) "Start dictation" else "Continue dictating"
                    Phase.Preparing -> if(narrow) "Cancel" else "Preparing…  Cancel"
                    Phase.Listening -> "Pause  ·  %02d:%02d".format(seconds/60, seconds%60)
                    Phase.Finishing -> "Finishing…"
                }, fontSize=16.sp)
            }
            }
            if (vm.failed) TextButton(onClick={vm.store()}) { Text("Save failed · Retry",color=berry) }
            else if(!short) {
                Spacer(Modifier.height(8.dp))
                Text(when {
                    !vm.loaded -> "Opening drafts…"
                    vm.saving -> "Saving on this phone…"
                    text.isEmpty() -> "Offline speech · On this phone only"
                    else -> "Saved on this phone only"
                }, color=muted, fontSize=12.sp)
            }
        }
    }
    }
    if(delete) AlertDialog(onDismissRequest={delete=false}, title={Text("Delete this draft?")},
        text={Text("This removes the local copy permanently.")},
        confirmButton={TextButton(onClick={delete=false; vm.delete()}) {Text("Delete",color=berry)}},
        dismissButton={TextButton(onClick={delete=false}) {Text("Keep draft")}})
    if(library) AlertDialog(onDismissRequest={library=false}, title={Text("Drafts",fontFamily=serif)},
        text={
            if(vm.drafts.isEmpty()) Text("Your drafts will appear here as you type or dictate.")
            else LazyColumn(Modifier.heightIn(max=420.dp)) {
                items(vm.drafts,key={it.id}) { d ->
                    Column(Modifier.fillMaxWidth().clickable {vm.select(d);library=false}.padding(vertical=12.dp)) {
                        Text(d.text.ifBlank { "Empty draft" }, maxLines=2, overflow=TextOverflow.Ellipsis, fontFamily=serif,fontSize=17.sp)
                        Text(SimpleDateFormat("MMM d · h:mm a",Locale.getDefault()).format(Date(d.time)),fontSize=12.sp,color=muted)
                    }
                    HorizontalDivider()
                }
            }
        }, confirmButton={TextButton(onClick={library=false}) {Text("Close")}})
}
