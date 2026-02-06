package com.example.mobdev

import android.app.Application
import android.content.Context
import android.net.wifi.WifiManager
import android.text.format.Formatter
import android.widget.Toast
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.json.JSONObject

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val _code = MutableStateFlow("")
    val code: StateFlow<String> = _code.asStateFlow()

    private val _language = MutableStateFlow("html")
    val language: StateFlow<String> = _language.asStateFlow()

    private val _consoleLogs = MutableStateFlow("")
    val consoleLogs: StateFlow<String> = _consoleLogs.asStateFlow()

    private val _serverStatus = MutableStateFlow("Server Stopped")
    val serverStatus: StateFlow<String> = _serverStatus.asStateFlow()

    private val _isServerRunning = MutableStateFlow(false)
    val isServerRunning: StateFlow<Boolean> = _isServerRunning.asStateFlow()

     private val _showConsole = MutableStateFlow(false)
    val showConsole: StateFlow<Boolean> = _showConsole.asStateFlow()

    private var localServer: LocalServer? = null

    init {
        // Set default code for HTML
        _code.value = getDefaultCode("html")
    }

    fun updateCode(newCode: String) {
        _code.value = newCode
    }

    fun updateLanguage(newLanguage: String) {
        _language.value = newLanguage
        _code.value = getDefaultCode(newLanguage)
    }
    
    fun toggleConsole() {
        _showConsole.value = !_showConsole.value
    }
    
    fun clearConsole() {
        _consoleLogs.value = ""
    }

    fun appendLog(log: String) {
        _consoleLogs.value = _consoleLogs.value + log + "\n"
    }

    fun runCode(onHtmlResult: (String) -> Unit) {
        val currentLang = _language.value
        val currentCode = _code.value
        
        clearConsole()

        if (currentLang == "html") {
            val saved = FileManager.saveProject(getApplication(), currentCode)
            if (saved) {
                // For HTML, we let the UI know it should reload the preview
                onHtmlResult(currentCode)
                Toast.makeText(getApplication(), "Running Web...", Toast.LENGTH_SHORT).show()
            }
        } else {
            // Offline Check for Cloud Compiler
            if (!isOnline()) {
                appendLog("Offline Error: Cloud compilation for $currentLang requires internet connection.")
                Toast.makeText(getApplication(), "Internet required for $currentLang", Toast.LENGTH_LONG).show()
                return
            }
            
            // Cloud Compiler
            onHtmlResult("<html><body style='background-color: #282a36; color: #f8f8f2; font-family: monospace; padding: 16px;'><h3>Compiling $currentLang...</h3><div id='output'>Waiting for server...</div></body></html>")
            
            CloudCompiler.runCode(currentLang, currentCode) { result ->
                appendLog(result) // Keep log for history
                
                // Format output for Preview Pane
                val htmlOutput = """
                    <html>
                    <body style='background-color: #282a36; color: #f8f8f2; font-family: monospace; padding: 16px;'>
                        <h3>Output ($currentLang):</h3>
                        <pre style='background-color: #44475a; padding: 10px; border-radius: 8px; white-space: pre-wrap;'>$result</pre>
                    </body>
                    </html>
                """.trimIndent()
                
                onHtmlResult(htmlOutput)
            }
        }
    }

    fun toggleServer() {
        if (_isServerRunning.value) {
            stopServer()
        } else {
            startServer()
        }
    }

    private fun startServer() {
        try {
            localServer = LocalServer(getApplication())
            localServer?.start()
            _isServerRunning.value = true
            val ip = getLocalIpAddress()
            _serverStatus.value = "Live at: http://$ip:8080"
        } catch (e: Exception) {
            e.printStackTrace()
            _serverStatus.value = "Error: ${e.message}"
        }
    }

    private fun stopServer() {
        localServer?.stop()
        _isServerRunning.value = false
        _serverStatus.value = "Server Stopped"
    }

    fun saveFile() {
        val currentCode = _code.value
        val currentLang = _language.value
        val context = getApplication<Application>()

        // Determine File Extension and MIME Type
        val (extension, mimeType) = when (currentLang) {
            "python" -> Pair("py", "text/x-python")
            "java" -> Pair("java", "text/x-java-source")
            "cpp" -> Pair("cpp", "text/x-c++src")
            "c" -> Pair("c", "text/x-csrc")
            "csharp" -> Pair("cs", "text/plain")
            "javascript" -> Pair("js", "text/javascript")
            "typescript" -> Pair("ts", "text/typescript")
            "go" -> Pair("go", "text/plain")
            "rust" -> Pair("rs", "text/plain")
            "swift" -> Pair("swift", "text/plain")
            "kotlin" -> Pair("kt", "text/x-kotlin")
            "php" -> Pair("php", "text/x-php")
            "ruby" -> Pair("rb", "text/x-ruby")
            "bash" -> Pair("sh", "application/x-sh")
            "perl" -> Pair("pl", "text/x-perl")
            "lua" -> Pair("lua", "text/x-lua")
            "r" -> Pair("r", "text/plain")
            "sql" -> Pair("sql", "application/sql")
            "haskell" -> Pair("hs", "text/plain")
            "dart" -> Pair("dart", "text/plain")
            "html" -> Pair("html", "text/html")
            else -> Pair("txt", "text/plain")
        }

        val fileName = "MobDev_Project_$currentLang.$extension"

        try {
            val contentValues = android.content.ContentValues().apply {
                put(android.provider.MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                put(android.provider.MediaStore.MediaColumns.MIME_TYPE, mimeType)
                put(android.provider.MediaStore.MediaColumns.RELATIVE_PATH, android.os.Environment.DIRECTORY_DOCUMENTS + "/MobDev")
            }

            val resolver = context.contentResolver
            val uri = resolver.insert(android.provider.MediaStore.Files.getContentUri("external"), contentValues)

            if (uri != null) {
                resolver.openOutputStream(uri)?.use { outputStream ->
                    outputStream.write(currentCode.toByteArray())
                }
                Toast.makeText(context, "Saved $fileName", Toast.LENGTH_LONG).show()
            }
        } catch (e: Exception) {
            Toast.makeText(context, "Save Failed: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun getLocalIpAddress(): String {
         val wifiManager = getApplication<Application>().getSystemService(Context.WIFI_SERVICE) as WifiManager
        return Formatter.formatIpAddress(wifiManager.connectionInfo.ipAddress)
    }

    private fun isOnline(): Boolean {
        val connectivityManager = getApplication<Application>().getSystemService(Context.CONNECTIVITY_SERVICE) as android.net.ConnectivityManager
        val network = connectivityManager.activeNetwork ?: return false
        val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return false
        return capabilities.hasCapability(android.net.NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    private fun getDefaultCode(lang: String): String {
        return when (lang) {
            "python" -> "print(\"Hello World from Python!\")"
            "java" -> "public class Main {\n  public static void main(String[] args) {\n    System.out.println(\"Hello World\");\n  }\n}"
            "cpp" -> "#include <iostream>\n\nint main() {\n    std::cout << \"Hello World\";\n    return 0;\n}"
            "c" -> "#include <stdio.h>\n\nint main() {\n    printf(\"Hello World\");\n    return 0;\n}"
            "csharp" -> "using System;\nclass Program {\n    static void Main() {\n        Console.WriteLine(\"Hello World\");\n    }\n}"
            "javascript" -> "console.log(\"Hello from JS\");"
            "typescript" -> "console.log(\"Hello from TS\");"
            "go" -> "package main\nimport \"fmt\"\n\nfunc main() {\n    fmt.Println(\"Hello World\")\n}"
            "rust" -> "fn main() {\n    println!(\"Hello World\");\n}"
            "swift" -> "print(\"Hello from Swift!\")"
            "kotlin" -> "fun main() {\n    println(\"Hello from Kotlin\")\n}"
            "php" -> "<?php\necho \"Hello World\";\n?>"
            "ruby" -> "puts \"Hello World\""
            "bash" -> "echo \"Hello World\""
            "perl" -> "print \"Hello World\\n\";"
            "lua" -> "print(\"Hello World\")"
            "r" -> "print(\"Hello World\")"
            "sql" -> "SELECT 'Hello World';"
            "haskell" -> "main = putStrLn \"Hello World\""
            "dart" -> "void main() {\n  print('Hello World');\n}"
            else -> "<html>\n<body>\n  <h1>Hello World</h1>\n</body>\n</html>"
        }
    }
    
    override fun onCleared() {
        super.onCleared()
        localServer?.stop()
    }
}
