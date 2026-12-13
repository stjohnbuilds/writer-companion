package books.companion

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.*
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.*

@Composable
internal fun Composer(vm: Writer, height: Dp, onRecord: () -> Unit, onSend: () -> Unit) {
    val compact = height < 690.dp
    val line = if (compact) 21.sp else 23.sp
    val speech = vm.busy
    val lineHeight = with(androidx.compose.ui.platform.LocalDensity.current) { line.toDp() }
    val lines = ((height / 3 - 64.dp) / lineHeight).toInt().coerceIn(1, if (compact) 5 else 6)
    val text = if (vm.sending) "" else vm.active.text
    var value by remember { mutableStateOf(TextFieldValue(text, TextRange(text.length))) }
    if (value.text != text) value = TextFieldValue(text, TextRange(text.length))
    Surface(Modifier.fillMaxWidth().padding(bottom = if (compact) 5.dp else 10.dp),
        color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
        Column(Modifier.padding(horizontal = 6.dp, vertical = 3.dp)) {
            if (!vm.sending) {
                val scroll = rememberScrollState()
                LaunchedEffect(text, speech) {
                    if (speech) {
                        withFrameNanos { }
                        scroll.scrollTo(scroll.maxValue)
                    }
                }
                Box(Modifier.fillMaxWidth().padding(start = 9.dp, end = 9.dp, top = 8.dp)) {
                    if (text.isEmpty()) Text(when (vm.phase) {
                        Phase.Idle -> "Message Writer Manager"
                        Phase.Preparing -> "Starting…"
                        Phase.Listening -> "Listening…"
                        Phase.Finishing -> "Finishing…"
                    }, fontFamily = FontFamily.Serif, color = MaterialTheme.colorScheme.onSurfaceVariant, lineHeight = line,
                        fontSize = if (compact) 15.sp else 17.sp, maxLines = 1)
                    if (speech) {
                        Text(text, Modifier.fillMaxWidth().heightIn(max = lineHeight * lines + 2.dp)
                            .verticalScroll(scroll), fontSize = if (compact) 15.sp else 17.sp,
                            lineHeight = line, fontFamily = FontFamily.Serif, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else BasicTextField(value, {
                        value = it
                        if (it.text != text) vm.edit(it.text)
                    }, readOnly = !vm.loaded, maxLines = lines, textStyle = TextStyle(
                        fontSize = if (compact) 15.sp else 17.sp, lineHeight = line,
                        fontFamily = FontFamily.Serif, color = MaterialTheme.colorScheme.onSurface),
                        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                        modifier = Modifier.fillMaxWidth().semantics { contentDescription = "Message" })
                }
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                if (speech) {
                    Control("Cancel dictation", vm.phase != Phase.Finishing, action = vm::cancelSpeech)
                    val level by vm.meter.collectAsState()
                    val wave = MaterialTheme.colorScheme.primary
                    Canvas(Modifier.weight(1f).height(28.dp)) {
                        val step = 6.dp.toPx()
                        repeat((size.width / step).toInt()) { i ->
                            val x = step * (i + .5f)
                            val h = 2.dp.toPx() + (i * 7 % 11 + 2).dp.toPx() * level.coerceIn(0f, 1f)
                            drawLine(wave, Offset(x, center.y - h), Offset(x, center.y + h),
                                2.6.dp.toPx(), StrokeCap.Round)
                        }
                    }
                    Control("Stop dictation", vm.phase != Phase.Finishing, action = vm::pause)
                } else {
                    Spacer(Modifier.weight(1f))
                    if (!vm.sending) Control("Dictate", vm.loaded && !vm.failed, action = onRecord)
                }
                if (vm.sending) Control("Stop reply", !vm.committing, action = vm::stopReply)
                else Control("Send", vm.canSend && vm.phase != Phase.Finishing, action = onSend)
            }
        }
    }
}

@Composable
internal fun Control(label: String, enabled: Boolean, action: () -> Unit) {
    val filled = label == "Send" || label == "Stop reply"
    val scheme = MaterialTheme.colorScheme
    val color = if (!enabled) scheme.onSurfaceVariant else if (filled) scheme.onPrimary else scheme.primary
    IconButton(onClick = action, enabled = enabled, modifier = Modifier.size(48.dp)
        .semantics { contentDescription = label }) {
        Canvas(Modifier.size(36.dp)) {
            if (filled) drawCircle(if (enabled) scheme.primary else scheme.onSurface.copy(alpha = .10f))
            val unit = size.width / 36f
            fun point(x: Int, y: Int) = Offset(x * unit, y * unit)
            val pen = 2 * unit
            fun line(a: Int, b: Int, c: Int, d: Int) =
                drawLine(color, point(a,b), point(c,d), pen, StrokeCap.Round)
            when (label) {
                "Settings" -> {
                    for ((y,x) in listOf(12 to 14, 24 to 22)) {
                        line(8,y,x-3,y)
                        line(x+3,y,28,y)
                        drawCircle(color, 3*unit, point(x,y), style = Stroke(pen))
                    }
                }
                "Send" -> { line(18,9,18,27); line(10,17,18,9); line(26,17,18,9) }
                "Dictate" -> {
                    drawRoundRect(color, point(14,7), Size(8*unit,14*unit), CornerRadius(4*unit), Stroke(pen))
                    drawArc(color,0f,180f,false,point(10,9), Size(16*unit,16*unit), style = Stroke(pen))
                    line(18,25,18,29)
                }
                "Cancel dictation" -> { line(10,10,26,26); line(10,26,26,10) }
                else -> drawRoundRect(color, point(11,11), Size(14*unit,14*unit), CornerRadius(3*unit))
            }
        }
    }
}
