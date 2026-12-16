package com.dukaansaathi.data.remote

import com.dukaansaathi.core.i18n.AppLanguage
import com.dukaansaathi.core.i18n.tr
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

    suspend fun put(path: String, body: JSONObject): String = send("PUT", path, body)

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
            throw ApiError("offline", tr("Cannot connect. Check internet and try again.", "कनेक्ट नहीं हो पा रहा। इंटरनेट जाँचकर फिर कोशिश करें।"))
        }
    }

    private fun errorFrom(text: String): ApiError = try {
        val json = JSONObject(text)
        json.getString("code").let { code -> ApiError(code, hindiMessage(code) ?: json.getString("message")) }
    } catch (e: JSONException) {
        ApiError("server", tr("Something went wrong. Try again.", "कुछ गड़बड़ हो गई। फिर कोशिश करें।"))
    }

    /** The server writes English. For the messages a shop meets most, Hindi readers get Hindi. */
    private fun hindiMessage(code: String): String? {
        if (!AppLanguage.hindi) return null
        return when (code) {
            "wrong_pin" -> "नंबर या पिन गलत है"
            "locked" -> "बहुत ज़्यादा गलत पिन। 15 मिनट बाद फिर कोशिश करें।"
            "already_registered" -> "इस नंबर का पिन पहले से बना है। लॉगिन करें।"
            "distributor_number" -> "यह वितरक का नंबर है। लॉगिन के लिए हमसे संपर्क करें।"
            "wrong_reset_code" -> "कोड गलत है या पुराना हो गया। अपने वितरक से नया कोड माँगें।"
            "wrong_join_pin" -> "गलत पिन। अपने वितरक से पूछें।"
            "blocked" -> "इस वितरक ने आपकी दुकान से ऑर्डर बंद कर दिए हैं"
            "not_approved" -> "पहले वितरक को उसके पिन से जोड़ें"
            "empty_order" -> "पहले ऑर्डर में कुछ जोड़ें"
            "signed_out" -> "कृपया फिर से लॉगिन करें"
            "out_of_stock" -> "कुछ सामान अभी स्टॉक में नहीं है"
            "unknown_product" -> "कोई सामान अब नहीं बिकता। कार्ट देखें।"
            "duplicate_item" -> "हर सामान सिर्फ़ एक बार जोड़ा जा सकता है"
            "bad_status" -> "इस ऑर्डर की स्थिति अभी बदली नहीं जा सकती"
            "not_found" -> "यह नहीं मिला"
            "conflict" -> "यह पहले ही सेव हो चुका है। फिर कोशिश करें।"
            // Anything else: still Hindi, never the server's English.
            else -> "कुछ गड़बड़ हो गई। फिर कोशिश करें।"
        }
    }
}
