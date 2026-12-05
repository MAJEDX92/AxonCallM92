package com.example.axoncallm92.core

import android.content.Context
import org.json.JSONObject

/** تخزين محلي خفيف: المحظورون، الأسماء التي عدّلها المستخدم، ذاكرة السحابة، والإعدادات */
class Store(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences("axon", Context.MODE_PRIVATE)

    // ---------- الحظر ----------
    fun blocked(): Set<String> = prefs.getStringSet(KEY_BLOCKED, emptySet())!!.toSet()

    fun isBlocked(number: String) = number.isNotEmpty() && number in blocked()

    fun block(number: String) {
        if (number.isEmpty()) return
        prefs.edit().putStringSet(KEY_BLOCKED, blocked() + number).apply()
    }

    fun unblock(number: String) {
        prefs.edit().putStringSet(KEY_BLOCKED, blocked() - number).apply()
    }

    var blockHidden: Boolean
        get() = prefs.getBoolean("block_hidden", false)
        set(v) = prefs.edit().putBoolean("block_hidden", v).apply()

    var blockSpam: Boolean
        get() = prefs.getBoolean("block_spam", true)
        set(v) = prefs.edit().putBoolean("block_spam", v).apply()

    var notifyIdentified: Boolean
        get() = prefs.getBoolean("notify_identified", true)
        set(v) = prefs.edit().putBoolean("notify_identified", v).apply()

    // ---------- الأسماء التي كتبها المستخدم بنفسه ----------
    fun userName(number: String): String? = map(KEY_USER_NAMES).optString(number, "").ifBlank { null }

    fun setUserName(number: String, name: String) = putMap(KEY_USER_NAMES) {
        if (name.isBlank()) it.remove(number) else it.put(number, name.trim())
    }

    fun confirm(number: String) = putMap(KEY_CONFIRMED) { it.put(number, true) }
    fun isConfirmed(number: String) = map(KEY_CONFIRMED).optBoolean(number, false)

    // ---------- ذاكرة نتائج السحابة ----------
    fun cachedCloud(number: String): CallerInfo? {
        val o = map(KEY_CLOUD).optJSONObject(number) ?: return null
        if (System.currentTimeMillis() - o.optLong("t") > CLOUD_TTL) return null
        val name = o.optString("n", "").ifBlank { null }
        return CallerInfo(number, name, o.optString("k", "").ifBlank { null }, o.optBoolean("s"), Source.CLOUD)
    }

    fun cacheCloud(info: CallerInfo) = putMap(KEY_CLOUD) { m ->
        m.put(info.number, JSONObject().apply {
            put("n", info.name ?: "")
            put("k", info.type ?: "")
            put("s", info.spam)
            put("t", System.currentTimeMillis())
        })
        // لا نترك الذاكرة تكبر بلا حدود
        if (m.length() > 500) {
            val keys = m.keys().asSequence().toList()
            keys.take(m.length() - 400).forEach { m.remove(it) }
        }
    }

    // ---------- الثيم ----------
    var theme: String
        get() = prefs.getString("theme", "glass_black")!!
        set(v) = prefs.edit().putString("theme", v).apply()

    // ---------- أدوات ----------
    private fun map(key: String): JSONObject =
        runCatching { JSONObject(prefs.getString(key, "{}")!!) }.getOrDefault(JSONObject())

    private inline fun putMap(key: String, block: (JSONObject) -> Unit) {
        val m = map(key)
        block(m)
        prefs.edit().putString(key, m.toString()).apply()
    }

    companion object {
        private const val KEY_BLOCKED = "blocked"
        private const val KEY_USER_NAMES = "user_names"
        private const val KEY_CONFIRMED = "confirmed"
        private const val KEY_CLOUD = "cloud_cache"
        private const val CLOUD_TTL = 3L * 24 * 60 * 60 * 1000
    }
}
