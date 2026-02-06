package com.example.mobdev

import android.content.Context
import fi.iki.elonen.NanoHTTPD
import java.io.File
import java.io.FileInputStream

class LocalServer(private val context: Context) : NanoHTTPD(8080) {

    override fun serve(session: IHTTPSession): Response {
        // 1. Get the file we saved earlier
        val file = FileManager.getProjectFile(context)

        return if (file.exists()) {
            // 2. Serve the file to the browser
            val inputStream = FileInputStream(file)
            newChunkedResponse(Response.Status.OK, "text/html", inputStream)
        } else {
            // 3. Error if file is missing
            newFixedLengthResponse("Error: File not found. Click 'Run' in the app first!")
        }
    }
}