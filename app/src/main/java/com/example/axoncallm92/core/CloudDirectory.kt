package com.example.axoncallm92.core

import com.example.axoncallm92.BuildConfig
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/**
 * قاعدة الأسماء السحابية عبر Firebase Realtime Database (واجهة REST، بدون مكتبات ثقيلة).
 *
 *  /numbers/{رقم}       -> { "name": "...", "type": "shop", "spam": false }   (قراءة فقط)
 *  /suggestions/{رقم}   -> اقتراحات المستخدمين: تأكيد الاسم أو تصحيحه         (كتابة فقط)
 */
object CloudDirectory {

    private val baseUrl: String = BuildConfig.CLOUD_DB_URL
    val enabled: Boolean get() = baseUrl.startsWith("https://")

    fun lookup(number: String): CallerInfo? {
        if (!enabled || !number.all { it.isDigit() }) return null
        val body = request("GET", "$baseUrl/numbers/$number.json", null) ?: return null
        if (body.isBlank() || body.trim() == "null") return CallerInfo(number, null, null, false, Source.CLOUD)
        return runCatching {
            val o = JSONObject(body)
            CallerInfo(
                number = number,
                name = o.optString("name", "").ifBlank { null },
                type = o.optString("type", "").ifBlank { null },
                spam = o.optBoolean("spam", false),
                source = Source.CLOUD
            )
        }.getOrNull()
    }

    /** المستخدم أكّد الاسم (isOwner=true) أو اقترح اسماً جديداً */
    fun suggest(number: String, name: String?, isOwner: Boolean): Boolean {
        if (!enabled || !number.all { it.isDigit() }) return false
        val payload = JSONObject().apply {
            put("name", name ?: "")
            put("confirm", isOwner)
            put("t", JSONObject(mapOf(".sv" to "timestamp")))
        }
        return request("POST", "$baseUrl/suggestions/$number.json", payload.toString()) != null
    }

    fun reportSpam(number: String): Boolean {
        if (!enabled || !number.all { it.isDigit() }) return false
        val payload = JSONObject().apply {
            put("spam", true)
            put("t", JSONObject(mapOf(".sv" to "timestamp")))
        }
        return request("POST", "$baseUrl/suggestions/$number.json", payload.toString()) != null
    }

    private fun request(method: String, url: String, body: String?): String? = runCatching {
        val c = URL(url).openConnection() as HttpURLConnection
        try {
            c.requestMethod = method
            c.connectTimeout = 1500
            c.readTimeout = 1500
            if (body != null) {
                c.doOutput = true
                c.setRequestProperty("Content-Type", "application/json; charset=utf-8")
                c.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
            }
            if (c.responseCode !in 200..299) null
            else c.inputStream.bufferedReader().use { it.readText() }
        } finally {
            c.disconnect()
        }
    }.getOrNull()
}
