package books.companion

import android.app.Application
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.*

private enum class Step { Closed, Checking, Current, Offered, Loading, Ready, Failed }

internal class Updates(app: Application) : AndroidViewModel(app) {
    private val source = ReleaseSource(app)
    private var job: Job? = null
    private var release: Release? = null
    private var step by mutableStateOf(Step.Closed)
    private var problem by mutableStateOf("")
    private var percent by mutableIntStateOf(0)

    fun checkLatest() {
        if (job?.isActive == true) return
        step = Step.Checking
        problem = ""
        job = viewModelScope.launch {
            try {
                release = withContext(Dispatchers.IO) { source.latest() }
                step = if (release == null) Step.Current else Step.Offered
            } catch (e: CancellationException) { throw e }
            catch (_: Exception) {
                problem = "Couldn’t check for updates. Check your connection and try again."
                step = Step.Failed
            }
        }
    }

    private fun download() {
        val update = release ?: return
        percent = 0
        step = Step.Loading
        job = viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    source.download(update) { if (isActive) percent = it }
                }
                step = Step.Ready
            } catch (e: CancellationException) { throw e }
            catch (_: Exception) {
                problem = "Couldn’t download or verify this update. Check your connection and free space. Your app hasn’t changed."
                step = Step.Failed
            }
        }
    }

    @Composable
    fun Prompt(activity: ComponentActivity) {
        if (step == Step.Closed) return
        val close = {
            job?.cancel()
            step = Step.Closed
        }
        var launch by remember { mutableStateOf(false) }
        val settings = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            if (activity.packageManager.canRequestPackageInstalls()) launch = true
            else problem = "Android hasn’t allowed installation. You can close this and keep writing."
        }
        LaunchedEffect(step) { if (step == Step.Ready) launch = true }
        LaunchedEffect(launch) {
            if (!launch || step != Step.Ready) return@LaunchedEffect
            launch = false
            try {
                if (!activity.packageManager.canRequestPackageInstalls()) {
                    problem = "Android needs permission for Writer Companion to install this update."
                    settings.launch(Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                        Uri.parse("package:" + activity.packageName)))
                } else {
                    val uri = FileProvider.getUriForFile(activity, activity.packageName + ".updates", source.installer)
                    activity.startActivity(Intent(Intent.ACTION_VIEW)
                        .setDataAndType(uri, "application/vnd.android.package-archive")
                        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION))
                    close()
                }
            } catch (_: Exception) {
                problem = "Android couldn’t open the installer. Check your installation permissions."
            }
        }
        AlertDialog(onDismissRequest = close, title = { Text("Updates") },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(12.dp)) {
                    Text("Installed  ·  ${BuildConfig.VERSION_NAME}")
                    when(step) {
                        Step.Checking -> { Text("Checking for updates…"); LinearProgressIndicator() }
                        Step.Current -> Text("You’re up to date.")
                        Step.Offered -> release?.let { Text("Version ${it.version} is available · ${it.size / 1000000} MB. Android will ask you to confirm installation.") }
                        Step.Loading -> {
                            Text(if (percent == 100) "Verifying update…" else "Downloading · $percent%")
                            LinearProgressIndicator(progress = { percent / 100f })
                        }
                        Step.Ready -> Text("Verified update ready.")
                        else -> Unit
                    }
                    if (problem.isNotEmpty()) Text(problem, color=MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = { TextButton(onClick = close) { Text(if (step == Step.Current) "Done" else "Cancel") } },
            confirmButton = {
                when (step) {
                    Step.Offered -> Button(onClick = ::download) { Text("Update") }
                    Step.Ready -> Button(onClick = { launch = true }) { Text("Install") }
                    Step.Failed -> Button(onClick = ::checkLatest) { Text("Retry") }
                    else -> Unit
                }
            })
    }
}

@Composable
internal fun UpdatesButton(enabled: Boolean) {
    val activity = LocalActivity.current as ComponentActivity
    val model = remember(activity) { ViewModelProvider(activity)[Updates::class.java] }
    val focus = LocalFocusManager.current
    TextButton(enabled = enabled, onClick = { focus.clearFocus(); model.checkLatest() }) { Text("Updates") }
    model.Prompt(activity)
}
