package com.example.axoncallm92.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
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
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun SearchScreen(state: AppState, padding: PaddingValues) {
    val s = LocalAxon.current
    val scope = rememberCoroutineScope()
    var query by remember { mutableStateOf("") }
    var result by remember { mutableStateOf<CallerInfo?>(null) }
    var loading by remember { mutableStateOf(false) }

    fun search() {
        val n = PhoneNumbers.normalize(query)
        if (n.length < 3) return
        loading = true
        scope.launch {
            result = withContext(Dispatchers.IO) { CallerIdentifier.identify(state.app, n, allowNetwork = true) }
            loading = false
        }
    }

    Column(
        Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp)
    ) {
        Spacer(Modifier.height(6.dp))
        Text("من صاحب هذا الرقم؟", color = s.text, fontSize = 20.sp)
        Text("ابحث في دليل الشركات والجهات وقاعدة AxonCall", color = s.textDim, fontSize = 13.sp)
        Spacer(Modifier.height(14.dp))
        OutlinedTextField(
            value = query,
            onValueChange = { v -> query = v.filter { it.isDigit() || it == '+' }.take(16) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            placeholder = { Text("05xxxxxxxx أو رقم شركة") },
            leadingIcon = { Icon(Icons.Rounded.Search, null) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone, imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { search() }),
            colors = axonFieldColors(),
            shape = RoundedCornerShape(18.dp)
        )
        Spacer(Modifier.height(10.dp))
        PillButton("بحث", Icons.Rounded.Search, Modifier.fillMaxWidth(), filled = true) { search() }
        Spacer(Modifier.height(16.dp))

        val r = result
        when {
            loading -> Text("جارِ البحث…", color = s.textDim)
            r != null -> Column(Modifier.fillMaxWidth().glass(20.dp).padding(6.dp)) {
                CallerRow(
                    title = r.name ?: "لا يوجد اسم لهذا الرقم بعد",
                    subtitle = listOfNotNull(
                        PhoneNumbers.pretty(r.number),
                        r.typeLabel,
                        r.source.takeIf { it != Source.NONE }?.label
                    ).joinToString(" • "),
                    spam = r.spam
                ) { state.sheetNumber = r.number }
            }
        }
    }
}
