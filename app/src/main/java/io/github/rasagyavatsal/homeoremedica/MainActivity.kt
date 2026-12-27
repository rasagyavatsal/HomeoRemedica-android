package io.github.rasagyavatsal.homeoremedica

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        val darkBars = SystemBarStyle.dark(Color.TRANSPARENT)
        enableEdgeToEdge(statusBarStyle = darkBars, navigationBarStyle = darkBars)
        super.onCreate(savedInstanceState)
        window.setBackgroundDrawable(ColorDrawable(0xFF0F1511.toInt()))

        setContent {
            var copied by remember { mutableStateOf(false) }
            var statusMessage by remember { mutableStateOf<String?>(null) }

            ShutdownScreen(
                copied = copied,
                statusMessage = statusMessage,
                onOpenWeb = {
                    val opened = openUri(ShutdownNotice.WEB_APP_URL)
                    if (!opened) {
                        copyToClipboard(ShutdownNotice.WEB_APP_URL)
                        copied = true
                        statusMessage = "No browser found. Copied ${ShutdownNotice.WEB_APP_URL} to clipboard."
                    } else {
                        statusMessage = null
                    }
                },
                onCopyLink = {
                    copyToClipboard(ShutdownNotice.WEB_APP_URL)
                    copied = true
                    statusMessage = null
                },
                onContactSupport = {
                    val opened = openUri("mailto:${ShutdownNotice.SUPPORT_EMAIL}")
                    if (!opened) {
                        copyToClipboard(ShutdownNotice.SUPPORT_EMAIL)
                        statusMessage = "Copied ${ShutdownNotice.SUPPORT_EMAIL} to clipboard."
                    }
                },
            )
        }
    }

    private fun openUri(url: String): Boolean = try {
        startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        true
    } catch (_: ActivityNotFoundException) {
        false
    }

    private fun copyToClipboard(text: String) {
        val clipboard = getSystemService(ClipboardManager::class.java) ?: return
        clipboard.setPrimaryClip(ClipData.newPlainText(ShutdownNotice.PRODUCT_NAME, text))
    }
}
