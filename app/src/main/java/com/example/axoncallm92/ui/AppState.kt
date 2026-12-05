package com.example.axoncallm92.ui

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.axoncallm92.core.CloudDirectory
import com.example.axoncallm92.core.PhoneNumbers
import com.example.axoncallm92.core.Store
import com.example.axoncallm92.ui.theme.AxonStyles
import kotlin.concurrent.thread

enum class Tab { LOG, SEARCH, BLOCKED, SETTINGS }

/** حالة الواجهة المشتركة بين الشاشات */
class AppState(context: Context) {
    val app: Context = context.applicationContext
    val store = Store(app)

    var style by mutableStateOf(AxonStyles.byId(store.theme))
        private set
    var tab by mutableStateOf(Tab.LOG)

    /** يزيد عند أي تغيير في البيانات حتى تعيد الشاشات التحميل */
    var version by mutableIntStateOf(0)
        private set

    /** الرقم المفتوح في لوحة التفاصيل */
    var sheetNumber by mutableStateOf<String?>(null)

    /** الرقم الذي نعدّل اسمه */
    var editNumber by mutableStateOf<String?>(null)

    fun refresh() { version++ }

    fun setTheme(id: String) {
        store.theme = id
        style = AxonStyles.byId(id)
    }

    fun block(number: String) {
        store.block(number); refresh()
        thread { CloudDirectory.reportSpam(number) }
    }

    fun unblock(number: String) { store.unblock(number); refresh() }

    fun confirmOwner(number: String, name: String?) {
        store.confirm(number); refresh()
        thread { CloudDirectory.suggest(number, name, isOwner = true) }
    }

    fun rename(number: String, name: String) {
        store.setUserName(number, name); refresh()
        if (name.isNotBlank()) thread { CloudDirectory.suggest(number, name.trim(), isOwner = false) }
    }

    fun addBlocked(raw: String): Boolean {
        val n = PhoneNumbers.normalize(raw)
        if (n.length < 3) return false
        store.block(n); refresh()
        return true
    }
}
