package books.companion

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager

// The browser owns the authenticated session. Only this constant leaves the app.
private const val latest = "https://github.com/stjohnbuilds/writer-companion/releases/latest"

@Composable
internal fun UpdatesButton(enabled: Boolean) {
    val context = LocalContext.current
    val focus = LocalFocusManager.current
    var open by rememberSaveable { mutableStateOf(false) }
    var failed by rememberSaveable { mutableStateOf(false) }
    TextButton(enabled = enabled, onClick = {
        focus.clearFocus()
        failed = false
        open = true
    }) { Text("Updates") }
    if (!open) return
    val dismiss = { open = false }
    AlertDialog(
        onDismissRequest = dismiss,
        title = { Text("Check for updates") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Text("Installed  ·  ${BuildConfig.VERSION_NAME}\n", style = MaterialTheme.typography.titleMedium)
                Text("Open GitHub to see the latest version. Sign in with the account that has access to this private project.\n")
                Text("If it’s newer, tap Writer-Companion.apk under Assets, then Update. Keep the current app installed.")
                if (failed) Text("\nCouldn’t open GitHub. Enable a browser and try again.",
                    color = MaterialTheme.colorScheme.error)
            }
        },
        dismissButton = { TextButton(onClick = dismiss) { Text("Cancel") } },
        confirmButton = {
            Button(enabled = enabled, onClick = {
                try {
                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(latest)))
                    dismiss()
                } catch (_: ActivityNotFoundException) {
                    failed = true
                } catch (_: SecurityException) {
                    failed = true
                }
            }) { Text("Open GitHub") }
        }
    )
}
