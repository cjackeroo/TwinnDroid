package com.cjackeroo.twinspace.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.platform.LocalContext
import com.cjackeroo.twinspace.data.LabLink

/** What a Get Lab button needs: whether Lab is installed and what to do on tap. */
class LabAccess(val installed: Boolean, val onClick: (packageName: String?) -> Unit)

/**
 * Shared by the three Get Lab buttons. In the offline build Lab is never downloaded in-app:
 * when it's missing the button opens its release page in the browser. [installed] is re-read
 * whenever the app resumes, so the button flips to Open Lab once the user installs it.
 */
@Composable
fun rememberLabAccess(): LabAccess {
    val context = LocalContext.current
    var installed by remember { mutableStateOf(LabLink.installed(context)) }
    val lifecycle = LocalLifecycleOwner.current
    DisposableEffect(lifecycle) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) installed = LabLink.installed(context)
        }
        lifecycle.lifecycle.addObserver(observer)
        onDispose { lifecycle.lifecycle.removeObserver(observer) }
    }
    return LabAccess(installed) { pkg -> LabLink.open(context, pkg) }
}
