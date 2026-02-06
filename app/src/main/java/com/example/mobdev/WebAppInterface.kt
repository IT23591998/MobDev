package com.example.mobdev

import android.content.Context
import android.webkit.JavascriptInterface
import android.widget.Toast

// This class allows the JavaScript in the WebView to talk to your Kotlin code
class WebAppInterface(
    private val context: Context,
    private val onCodeReceived: (String) -> Unit
) {

    @JavascriptInterface
    fun sendCode(code: String) {
        // Pass the code from JS back to the Main Activity
        onCodeReceived(code)
    }

    @JavascriptInterface
    fun showToast(message: String) {
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    }
}