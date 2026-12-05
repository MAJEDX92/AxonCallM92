package com.example.axoncallm92.core

import android.content.Context
import org.json.JSONObject

enum class Source(val label: String) {
    USER("اسم حفظته أنت"),
    DIRECTORY("دليل الشركات والجهات"),
    CLOUD("قاعدة AxonCall"),
    NONE("غير معروف")
}

data class CallerInfo(
    val number: String,
    val name: String?,
    val type: String?,
    val spam: Boolean,
    val source: Source
) {
    val typeLabel: String?
        get() = when (type) {
            "emergency" -> "طوارئ"
            "telecom" -> "اتصالات"
            "government" -> "جهة حكومية"
            "bank" -> "بنك"
            "company" -> "شركة"
            "shop" -> "محل"
            "delivery" -> "توصيل"
            else -> null
        }
}

/** الدليل المدمج داخل التطبيق (assets/directory.json) — يعمل بلا إنترنت */
object Directory {
    @Volatile private var cache: Map<String, Pair<String, String?>>? = null

    private fun load(context: Context): Map<String, Pair<String, String?>> {
        cache?.let { return it }
        val result = HashMap<String, Pair<String, String?>>()
        runCatching {
            val text = context.assets.open("directory.json").bufferedReader().use { it.readText() }
            val arr = JSONObject(text).getJSONArray("entries")
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                val num = PhoneNumbers.normalize(o.getString("number"))
                if (num.isNotEmpty()) result[num] = o.getString("name") to o.optString("type", "").ifBlank { null }
            }
        }
        cache = result
        return result
    }

    fun lookup(context: Context, number: String): Pair<String, String?>? = load(context)[number]

    fun size(context: Context) = load(context).size
}

/** يجمع المصادر بالترتيب: اسمك أنت ← الدليل المدمج ← السحابة */
object CallerIdentifier {

    fun identify(context: Context, number: String, allowNetwork: Boolean): CallerInfo {
        val store = Store(context)
        if (number.isEmpty()) return CallerInfo(number, null, null, false, Source.NONE)

        store.userName(number)?.let { return CallerInfo(number, it, null, false, Source.USER) }

        Directory.lookup(context, number)?.let { (name, type) ->
            return CallerInfo(number, name, type, false, Source.DIRECTORY)
        }

        val cached = store.cachedCloud(number)
        if (cached != null) {
            return if (cached.name != null || cached.spam) cached
            else CallerInfo(number, null, null, false, Source.NONE)
        }

        if (allowNetwork && CloudDirectory.enabled) {
            CloudDirectory.lookup(number)?.let { info ->
                store.cacheCloud(info)
                if (info.name != null || info.spam) return info
            }
        }
        return CallerInfo(number, null, null, false, Source.NONE)
    }
}
