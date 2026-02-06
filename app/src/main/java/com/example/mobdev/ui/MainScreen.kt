package com.example.mobdev.ui

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mobdev.MainViewModel
import com.example.mobdev.ExampleProvider
import com.example.mobdev.ui.components.CodeEditor
import com.example.mobdev.ui.components.PreviewPane
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(viewModel: MainViewModel = viewModel()) {
    val context = LocalContext.current
    val code by viewModel.code.collectAsState()
    val language by viewModel.language.collectAsState()
    val serverStatus by viewModel.serverStatus.collectAsState()
    val isServerRunning by viewModel.isServerRunning.collectAsState()
    val consoleLogs by viewModel.consoleLogs.collectAsState()
    val showConsole by viewModel.showConsole.collectAsState()

    // State for Preview Result (HTML or Console Output)
    var previewContent by remember { mutableStateOf<String?>(null) }
    
    // UI State for "Device Mode" simulation (simple toggle for now)
    var isMobileMode by remember { mutableStateOf(false) }

    // Auto-run on startup to populate Preview Pane
    LaunchedEffect(Unit) {
        viewModel.runCode { html ->
            previewContent = html
        }
    }

    // --- Dracula Color Palette ---
    val draculaBg = Color(0xFF282a36)
    val draculaFg = Color(0xFFf8f8f2)
    val draculaSelection = Color(0xFF44475a)
    val draculaComment = Color(0xFF6272a4)
    val draculaPink = Color(0xFFff79c6)
    val draculaPurple = Color(0xFFbd93f9)
    val draculaGreen = Color(0xFF50fa7b)

    Scaffold(
        containerColor = draculaBg,
        topBar = {
            TopAppBar(
                title = { Text("MobDev Studio", style = MaterialTheme.typography.titleMedium, color = draculaFg) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = draculaBg,
                    titleContentColor = draculaFg,
                    actionIconContentColor = draculaPurple
                ),
                actions = {
                    // Language Selection Dropdown
                    var expanded by remember { mutableStateOf(false) }
                    val languages = listOf(
                        "html", "python", "java", "cpp", "c", "csharp",
                        "javascript", "typescript", "go", "rust", "swift",
                        "kotlin", "php", "ruby", "bash", "perl",
                        "lua", "r", "sql", "haskell", "dart"
                    )

                    Box {
                        OutlinedButton(
                            onClick = { expanded = true },
                            border = BorderStroke(1.dp, draculaComment),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = draculaFg)
                        ) {
                            Text(language.uppercase(), style = MaterialTheme.typography.labelLarge)
                        }
                        DropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false },
                            modifier = Modifier.background(draculaSelection)
                        ) {
                            languages.forEach { lang ->
                                DropdownMenuItem(
                                    text = { Text(lang.uppercase(), color = draculaFg) },
                                    onClick = {
                                        viewModel.updateLanguage(lang)
                                        expanded = false
                                    }
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    
                    // Learn Button
                    var showExampleDialog by remember { mutableStateOf(false) }
                    IconButton(onClick = { showExampleDialog = true }) { 
                        Text("\uD83D\uDCD6", fontSize = 20.sp) 
                    }
                    
                    if (showExampleDialog) {
                        AlertDialog(
                            containerColor = draculaSelection,
                            titleContentColor = draculaPurple,
                            textContentColor = draculaFg,
                            onDismissRequest = { showExampleDialog = false },
                            title = { Text("Learn ${language.uppercase()}") },
                            text = {
                                Column {
                                    val examples = ExampleProvider.getExamples(language)
                                    examples.forEach { example ->
                                        Button(
                                            onClick = {
                                                viewModel.updateCode(example.code)
                                                showExampleDialog = false
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = draculaPurple),
                                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                                        ) {
                                            Text(example.title, color = draculaBg)
                                        }
                                    }
                                }
                            },
                            confirmButton = {
                                TextButton(onClick = { showExampleDialog = false }) { Text("Cancel", color = draculaPink) }
                            }
                        )
                    }

                    Spacer(modifier = Modifier.width(4.dp))
                    IconButton(onClick = { viewModel.saveFile() }) { Text("💾", fontSize = 20.sp) }
                }
            )
        },
        bottomBar = {
            // AdView
            AndroidView(
                modifier = Modifier.fillMaxWidth().height(50.dp).background(draculaBg),
                factory = { ctx ->
                    AdView(ctx).apply {
                        setAdSize(AdSize.BANNER)
                        adUnitId = "ca-app-pub-3940256099942544/6300978111"
                        loadAd(AdRequest.Builder().build())
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .background(draculaBg) // Main Background
        ) {
            // Editor Area (Card Style)
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
                color = draculaBg,
                border = BorderStroke(1.dp, draculaSelection)
            ) {
                CodeEditor(
                    modifier = Modifier.fillMaxSize(),
                    initialCode = code,
                    onCodeChanged = { newCode -> viewModel.updateCode(newCode) }
                )
            }

            // MIDDLE TOOLBAR (Floating Style)
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
                color = draculaSelection,
                shadowElevation = 4.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                     // Server Control
                     Button(
                        onClick = { viewModel.toggleServer() },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isServerRunning) draculaGreen else Color.Gray,
                            contentColor = draculaBg
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp),
                        shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp)
                    ) {
                        Text(if (isServerRunning) "STOP" else "GO LIVE", style = MaterialTheme.typography.labelMedium)
                    }

                    // Status Text
                    Text(
                        text = if (isServerRunning) serverStatus else "",
                        color = draculaFg,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 1,
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 12.dp)
                    )

                    // Right Controls
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { viewModel.toggleConsole() }) { Text("🐞", fontSize = 18.sp) }
                        
                        IconButton(onClick = { isMobileMode = !isMobileMode }) {
                             Text(if (isMobileMode) "📱" else "💻", fontSize = 18.sp)
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        // Run Button
                        Button(
                            onClick = {
                                viewModel.runCode { html ->
                                    previewContent = html
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = draculaPink, contentColor = draculaBg),
                            shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp)
                        ) { 
                            Text("RUN ▶") 
                        }
                    }
                }
            }

            // Preview Area (Card Style)
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
                color = Color.White, // Preview needs to be white typically
                shadowElevation = 2.dp
            ) {
                 // Simulate "Mobile Mode" by restricting width
                Box(contentAlignment = Alignment.Center) {
                    val previewModifier = if (isMobileMode) {
                        Modifier
                            .width(360.dp)
                            .fillMaxHeight()
                            .border(2.dp, draculaSelection, androidx.compose.foundation.shape.RoundedCornerShape(8.dp))
                    } else {
                        Modifier.fillMaxSize()
                    }
                    
                    PreviewPane(
                        modifier = previewModifier,
                        htmlContent = previewContent,
                        onConsoleMessage = { log -> viewModel.appendLog(log) }
                    )
                }
            }
        }
        
        if (showConsole) {
            AlertDialog(
                containerColor = draculaSelection,
                titleContentColor = draculaPink,
                textContentColor = draculaFg,
                onDismissRequest = { viewModel.toggleConsole() },
                confirmButton = { 
                    Button(
                        onClick = { viewModel.toggleConsole() },
                        colors = ButtonDefaults.buttonColors(containerColor = draculaComment)
                    ) { Text("Close") } 
                },
                title = { Text("Console Output") },
                text = { Text(if (consoleLogs.isEmpty()) "No logs available." else consoleLogs, fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace) }
            )
        }
    }
}
