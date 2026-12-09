package com.dukaansaathi.data.remote

import com.dukaansaathi.domain.repository.ApiError
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONException
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

/** Talks JSON to the backend. Every failure comes out as an [ApiError] with words fit to show. */
class ApiClient(private val baseUrl: String, private val token: () -> String) {

    suspend fun get(path: String): String = send("GET", path, null)

    suspend fun post(path: String, body: JSONObject? = null): String = send("POST", path, body)

    suspend fun delete(path: String, body: JSONObject): String = send("DELETE", path, body)

    private suspend fun send(method: String, path: String, body: JSONObject?): String = withContext(Dispatchers.IO) {
        try {
            val connection = URL(baseUrl.trimEnd('/') + path).openConnection() as HttpURLConnection
            try {
                connection.requestMethod = method
                connection.connectTimeout = 10_000
                connection.readTimeout = 15_000
                token().takeIf { it.isNotEmpty() }?.let { connection.setRequestProperty("Authorization", "Bearer $it") }
                if (body != null) {
                    connection.doOutput = true
                    connection.setRequestProperty("Content-Type", "application/json")
                    connection.outputStream.use { it.write(body.toString().toByteArray()) }
                }
                val status = connection.responseCode
                if (status in 200..299) {
                    connection.inputStream.bufferedReader().use { it.readText() }
                } else {
                    throw errorFrom(connection.errorStream?.bufferedReader()?.use { it.readText() }.orEmpty())
                }
            } finally {
                connection.disconnect()
            }
        } catch (e: IOException) {
            throw ApiError("offline", "Cannot connect. Check internet and try again.")
        }
    }

    private fun errorFrom(text: String): ApiError = try {
        val json = JSONObject(text)
        ApiError(json.getString("code"), json.getString("message"))
    } catch (e: JSONException) {
        ApiError("server", "Something went wrong. Try again.")
    }
}
