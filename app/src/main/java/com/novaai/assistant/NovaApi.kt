package com.novaai.assistant

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

object NovaApi {
    private const val UNCONFIGURED = "https://YOUR-NOVA-BACKEND.example"

    suspend fun chat(message: String, language: String = "auto"): String = withContext(Dispatchers.IO) {
        val baseUrl = BuildConfig.NOVA_API_BASE_URL.trim().trimEnd('/')
        require(baseUrl.startsWith("https://")) { "NOVA backend URL सेट नहीं है। HTTPS backend URL को Gradle property NOVA_API_BASE_URL में सेट करें।" }
        require(baseUrl != UNCONFIGURED) { "NOVA backend अभी deploy नहीं हुआ है। पहले backend deploy करके NOVA_API_BASE_URL सेट करें।" }

        val connection = (URL("$baseUrl/api/agent").openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 15000
            readTimeout = 35000
            doOutput = true
            setRequestProperty("Content-Type", "application/json; charset=utf-8")
            setRequestProperty("Accept", "application/json")
        }
        try {
            val payload = JSONObject().put("message", message).put("language", language)
            connection.outputStream.use { it.write(payload.toString().toByteArray(Charsets.UTF_8)) }
            val status = connection.responseCode
            val stream = if (status in 200..299) connection.inputStream else connection.errorStream
            val raw = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
            val json = runCatching { JSONObject(raw) }.getOrElse { JSONObject() }
            if (status !in 200..299) {
                val reason = json.optString("error").ifBlank { "Server error ($status)" }
                throw IllegalStateException(reason)
            }
            json.optString("answer").takeIf { it.isNotBlank() }
                ?: throw IllegalStateException("NOVA server ने खाली जवाब भेजा।")
        } finally {
            connection.disconnect()
        }
    }
}
