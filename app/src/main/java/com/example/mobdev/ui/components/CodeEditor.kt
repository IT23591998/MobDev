package com.example.mobdev.ui.components

import android.webkit.WebView
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import com.example.mobdev.WebAppInterface

@Composable
fun CodeEditor(
    modifier: Modifier = Modifier.fillMaxSize(),
    initialCode: String,
    onCodeChanged: (String) -> Unit
) {
    AndroidView(
        modifier = modifier,
        factory = { context ->
            val frameLayout = android.widget.FrameLayout(context).apply {
                layoutParams = android.view.ViewGroup.LayoutParams(
                    android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                    android.view.ViewGroup.LayoutParams.MATCH_PARENT
                )
            }
            
            val webView = WebView(context).apply {
                setBackgroundColor(0xFF282a36.toInt()) // Force Dark Background
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                layoutParams = android.widget.FrameLayout.LayoutParams(
                    android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                    android.view.ViewGroup.LayoutParams.MATCH_PARENT
                )
                
                // Load HTML from assets and inject code directly to avoid race conditions
                try {
                    val inputStream = context.assets.open("editor.html")
                    val html = inputStream.bufferedReader().use { it.readText() }
                    
                    // Escape code for JS string
                    val cleanCode = initialCode.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n")
                    
                    // Inject the code initialization script at the end of the body
                    val injectedHtml = html.replace(
                        "</body>", 
                        "<script>if(document.getElementById('editor')) { document.getElementById('editor').value = \"$cleanCode\"; }</script></body>"
                    )
                    
                    loadDataWithBaseURL("file:///android_asset/", injectedHtml, "text/html", "UTF-8", null)
                } catch (e: Exception) {
                    // Fallback if asset loading fails
                    loadUrl("file:///android_asset/editor.html")
                }

                addJavascriptInterface(WebAppInterface(context) { code ->
                    onCodeChanged(code)
                }, "AndroidInterface")
            }
            
            frameLayout.addView(webView)
            frameLayout
        },
        update = { frameLayout ->
            // Access the WebView from the FrameLayout
            val webView = frameLayout.getChildAt(0) as? WebView
            if (webView != null) {
                val cleanCode = initialCode.replace("\n", "\\n").replace("\"", "\\\"")
                webView.evaluateJavascript("javascript:setCodeFromAndroid(\"$cleanCode\");", null)
            }
        }
    )
}
