package com.example.mobdev

import android.os.Handler
import android.os.Looper
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST

data class ExecutionRequest(val language: String, val version: String, val files: List<CodeFile>)
data class CodeFile(val content: String)
data class ExecutionResponse(val run: RunResult)
data class RunResult(val stdout: String, val stderr: String, val output: String?)

interface PistonApi {
    // --- FIX IS HERE: Added "piston/" to the path ---
    @POST("api/v2/piston/execute")
    fun execute(@Body request: ExecutionRequest): Call<ExecutionResponse>
}

object CloudCompiler {
    // --- Reverted to the standard working domain ---
    private val api = Retrofit.Builder()
        .baseUrl("https://emkc.org/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(PistonApi::class.java)

    fun runCode(language: String, code: String, onResult: (String) -> Unit) {

        val version = "*" // "Any version"

        // Map spinner names to API names
        val apiLanguage = when(language.lowercase()) {
            "cpp" -> "c++"
            "c" -> "c"
            "csharp" -> "csharp"
            "python" -> "python"
            "java" -> "java"
            "javascript" -> "javascript"
            "typescript" -> "typescript"
            "go" -> "go"
            "rust" -> "rust"
            "swift" -> "swift"
            "kotlin" -> "kotlin"
            "php" -> "php"
            "ruby" -> "ruby"
            "bash" -> "bash"
            "perl" -> "perl"
            "lua" -> "lua"
            "r" -> "r"
            "sql" -> "sqlite3"
            "haskell" -> "haskell"
            "dart" -> "dart"
            else -> language
        }

        val request = ExecutionRequest(apiLanguage, version, listOf(CodeFile(code)))

        api.execute(request).enqueue(object : Callback<ExecutionResponse> {
            override fun onResponse(call: Call<ExecutionResponse>, response: Response<ExecutionResponse>) {
                Handler(Looper.getMainLooper()).post {
                    if (response.isSuccessful) {
                        val body = response.body()
                        val output = body?.run?.output ?: body?.run?.stdout ?: ""
                        val error = body?.run?.stderr ?: ""

                        if (error.isNotEmpty()) {
                            onResult("CODE ERROR:\n$error")
                        } else if (output.isNotEmpty()) {
                            onResult(output)
                        } else {
                            onResult("(Program finished with no output)")
                        }
                    } else {
                        val errorRaw = response.errorBody()?.string() ?: "Unknown"
                        onResult("SERVER ERROR (${response.code()}): $errorRaw")
                    }
                }
            }

            override fun onFailure(call: Call<ExecutionResponse>, t: Throwable) {
                Handler(Looper.getMainLooper()).post {
                    onResult("CONNECTION FAILED:\n${t.message}")
                }
            }
        })
    }
}