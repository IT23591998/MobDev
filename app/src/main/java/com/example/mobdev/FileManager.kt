package com.example.mobdev // CHECK THIS!

import android.content.Context
import java.io.File
import java.io.IOException

object FileManager {

    private const val FILE_NAME = "index.html"

    // Save content to internal storage
    fun saveProject(context: Context, content: String): Boolean {
        return try {
            val file = File(context.filesDir, FILE_NAME)
            file.writeText(content)
            true
        } catch (e: IOException) {
            e.printStackTrace()
            false
        }
    }

    // Load content from internal storage
    fun loadProject(context: Context): String {
        val file = File(context.filesDir, FILE_NAME)
        return if (file.exists()) {
            try {
                file.readText()
            } catch (e: IOException) {
                e.printStackTrace()
                ""
            }
        } else {
            // Default "Hello World" if no file exists
            "<!DOCTYPE html>\n<html>\n<body>\n  <h1>Hello World</h1>\n  <p>Start coding...</p>\n</body>\n</html>"
        }
    }

    // Get the actual File object (needed for the Local Server later)
    fun getProjectFile(context: Context): File {
        return File(context.filesDir, FILE_NAME)
    }
}