package com.example.mobdev.ui.components

import android.webkit.ConsoleMessage
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView

@Composable
fun PreviewPane(
    modifier: Modifier = Modifier,
    htmlContent: String?,
    onConsoleMessage: (String) -> Unit
) {
    AndroidView(
        modifier = modifier,
        factory = { context ->
            WebView(context).apply {
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                settings.allowFileAccess = true
                layoutParams = android.view.ViewGroup.LayoutParams(
                    android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                    android.view.ViewGroup.LayoutParams.MATCH_PARENT
                )
                webViewClient = WebViewClient()
                webChromeClient = object : WebChromeClient() {
                    override fun onConsoleMessage(consoleMessage: ConsoleMessage?): Boolean {
                        val message = "${consoleMessage?.message()} (Line ${consoleMessage?.lineNumber()})"
                        onConsoleMessage(message)
                        return true
                    }
                }
            }
        },
        update = { webView ->
            if (htmlContent != null) {
                // If it's a full HTML page (contains <html>), load as data
                // Otherwise, treat as value to show? For now assuming HTML or "Loading..."
                 webView.loadDataWithBaseURL(null, htmlContent, "text/html", "UTF-8", null)
            }
        }
    )
}
