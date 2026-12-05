package com.example.axoncallm92.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.axoncallm92.core.CallerIdentifier
import com.example.axoncallm92.core.PhoneNumbers
import com.example.axoncallm92.ui.AppState
import com.example.axoncallm92.ui.theme.LocalAxon
import com.example.axoncallm92.ui.theme.glass

@Composable
fun BlockedScreen(state: AppState, padding: PaddingValues) {
    val s = LocalAxon.current
    var input by remember { mutableStateOf("") }
    val blocked = remember(state.version) { state.store.blocked().sorted() }
    var blockHidden by remember { mutableStateOf(state.store.blockHidden) }
    var blockSpam by remember { mutableStateOf(state.store.blockSpam) }

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 16.dp, end = 16.dp,
            top = padding.calculateTopPadding(),
            bottom = padding.calculateBottomPadding() + 16.dp
        ),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        item {
            SectionTitle("الحماية")
            Column(Modifier.fillMaxWidth().glass()) {
                SwitchRow("حظر المزعجين تلقائياً", "الأرقام المبلّغ عنها في قاعدة AxonCall", blockSpam) {
                    blockSpam = it; state.store.blockSpam = it
                }
                SwitchRow("حظر الأرقام المخفية", "المكالمات بدون رقم ظاهر", blockHidden) {
                    blockHidden = it; state.store.blockHidden = it
                }
            }
        }
        item {
            SectionTitle("إضافة رقم للحظر")
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = input,
                    onValueChange = { v -> input = v.filter { it.isDigit() || it == '+' }.take(16) },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    placeholder = { Text("رقم الجوال") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    colors = axonFieldColors(),
                    shape = RoundedCornerShape(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                PillButton("حظر", Icons.Rounded.Add, color = s.danger, filled = true) {
                    if (state.addBlocked(input)) input = ""
                }
            }
        }
        item { SectionTitle(if (blocked.isEmpty()) "لا توجد أرقام محظورة" else "المحظورون (${blocked.size})") }
        items(blocked, key = { it }) { n ->
            val name = remember(n, state.version) { CallerIdentifier.identify(state.app, n, allowNetwork = false).name }
            Column(Modifier.fillMaxWidth().glass(16.dp)) {
                CallerRow(
                    title = name ?: PhoneNumbers.pretty(n),
                    subtitle = if (name != null) PhoneNumbers.pretty(n) else "اضغط للتفاصيل أو إلغاء الحظر",
                    spam = true
                ) { state.sheetNumber = n }
            }
        }
    }
}
