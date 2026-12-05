package com.example.axoncallm92.ui.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.provider.CallLog
import android.text.format.DateUtils
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.CallMade
import androidx.compose.material.icons.rounded.CallMissed
import androidx.compose.material.icons.rounded.CallReceived
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.axoncallm92.core.CallerIdentifier
import com.example.axoncallm92.core.CallerInfo
import com.example.axoncallm92.core.PhoneNumbers
import com.example.axoncallm92.core.Source
import com.example.axoncallm92.ui.AppState
import com.example.axoncallm92.ui.theme.LocalAxon
import com.example.axoncallm92.ui.theme.glass
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class LogEntry(
    val number: String,
    val contactName: String?,
    val date: Long,
    val type: Int,
    val count: Int,
    val info: CallerInfo
)

fun loadCallLog(context: Context): List<LogEntry> {
    if (context.checkSelfPermission(Manifest.permission.READ_CALL_LOG) != PackageManager.PERMISSION_GRANTED) return emptyList()
    val out = LinkedHashMap<String, LogEntry>()
    val proj = arrayOf(CallLog.Calls.NUMBER, CallLog.Calls.CACHED_NAME, CallLog.Calls.DATE, CallLog.Calls.TYPE)
    runCatching {
        context.contentResolver.query(CallLog.Calls.CONTENT_URI, proj, null, null, "${CallLog.Calls.DATE} DESC")?.use { c ->
            val iNum = c.getColumnIndexOrThrow(CallLog.Calls.NUMBER)
            val iName = c.getColumnIndexOrThrow(CallLog.Calls.CACHED_NAME)
            val iDate = c.getColumnIndexOrThrow(CallLog.Calls.DATE)
            val iType = c.getColumnIndexOrThrow(CallLog.Calls.TYPE)
            var scanned = 0
            while (c.moveToNext() && out.size < 120 && scanned < 1500) {
                scanned++
                val number = PhoneNumbers.normalize(c.getString(iNum))
                val key = number.ifEmpty { "hidden" }
                val existing = out[key]
                if (existing != null) {
                    out[key] = existing.copy(count = existing.count + 1)
                    continue
                }
                out[key] = LogEntry(
                    number = number,
                    contactName = c.getString(iName)?.ifBlank { null },
                    date = c.getLong(iDate),
                    type = c.getInt(iType),
                    count = 1,
                    info = CallerIdentifier.identify(context, number, allowNetwork = false)
                )
            }
        }
    }
    return out.values.toList()
}

@Composable
fun LogScreen(state: AppState, padding: PaddingValues, setupNeeded: Boolean, hasLogPermission: Boolean, onSetup: () -> Unit) {
    val s = LocalAxon.current
    var entries by remember { mutableStateOf<List<LogEntry>?>(null) }
    LaunchedEffect(state.version, hasLogPermission) {
        entries = withContext(Dispatchers.IO) { loadCallLog(state.app) }
    }
    val blocked = remember(state.version) { state.store.blocked() }

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 16.dp, end = 16.dp,
            top = padding.calculateTopPadding() + 4.dp,
            bottom = padding.calculateBottomPadding() + 16.dp
        ),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        if (setupNeeded) {
            item {
                Column(Modifier.fillMaxWidth().glass(22.dp, s.accent.copy(alpha = 0.10f)).padding(18.dp)) {
                    Text("فعّل AxonCall", color = s.text, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "اجعل AxonCall تطبيق معرّف المتصل والحماية من الإزعاج، واسمح له بقراءة سجل المكالمات والإشعارات.",
                        color = s.textDim, fontSize = 13.sp
                    )
                    Spacer(Modifier.height(12.dp))
                    PillButton("تفعيل الآن", Icons.Rounded.Shield, filled = true, onClick = onSetup)
                }
                Spacer(Modifier.height(10.dp))
            }
        }

        val list = entries
        when {
            list == null -> Unit
            list.isEmpty() -> item {
                Box(Modifier.fillMaxWidth().padding(top = 60.dp), contentAlignment = Alignment.Center) {
                    Text(
                        if (hasLogPermission) "لا توجد مكالمات بعد" else "اسمح بقراءة سجل المكالمات لعرضه هنا",
                        color = s.textDim, textAlign = TextAlign.Center
                    )
                }
            }
            else -> {
                item { SectionTitle("آخر المكالمات") }
                items(list, key = { it.number.ifEmpty { "hidden" } }) { e ->
                    val isBlocked = e.number in blocked
                    val title = e.contactName ?: e.info.name ?: PhoneNumbers.pretty(e.number).ifEmpty { "رقم مخفي" }
                    val sub = buildList {
                        if (e.contactName != null || e.info.name != null) add(PhoneNumbers.pretty(e.number))
                        if (e.contactName == null && e.info.source != Source.NONE) add(e.info.typeLabel ?: e.info.source.label)
                        if (isBlocked) add("محظور")
                        if (e.count > 1) add("(${e.count})")
                    }.joinToString(" • ").ifEmpty { "غير معروف" }
                    val (icon, color) = when (e.type) {
                        CallLog.Calls.OUTGOING_TYPE -> Icons.Rounded.CallMade to s.textDim
                        CallLog.Calls.MISSED_TYPE -> Icons.Rounded.CallMissed to s.danger
                        CallLog.Calls.BLOCKED_TYPE, CallLog.Calls.REJECTED_TYPE -> Icons.Rounded.Block to s.danger
                        else -> Icons.Rounded.CallReceived to s.accent
                    }
                    CallerRow(
                        title = title,
                        subtitle = sub,
                        trailing = DateUtils.getRelativeTimeSpanString(e.date).toString(),
                        spam = e.info.spam || isBlocked,
                        badge = icon,
                        badgeColor = color
                    ) { if (e.number.isNotEmpty()) state.sheetNumber = e.number }
                }
            }
        }
    }
}
