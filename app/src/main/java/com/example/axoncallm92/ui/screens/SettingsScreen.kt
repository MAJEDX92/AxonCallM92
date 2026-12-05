package com.example.axoncallm92.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.axoncallm92.BuildConfig
import com.example.axoncallm92.core.CloudDirectory
import com.example.axoncallm92.core.Directory
import com.example.axoncallm92.core.Integrity
import com.example.axoncallm92.ui.AppState
import com.example.axoncallm92.ui.theme.AxonStyle
import com.example.axoncallm92.ui.theme.AxonStyles
import com.example.axoncallm92.ui.theme.LocalAxon
import com.example.axoncallm92.ui.theme.glass

@Composable
fun SettingsScreen(state: AppState, padding: PaddingValues, roleHeld: Boolean, onSetup: () -> Unit) {
    val s = LocalAxon.current
    var notify by remember { mutableStateOf(state.store.notifyIdentified) }

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 16.dp, end = 16.dp,
            top = padding.calculateTopPadding(),
            bottom = padding.calculateBottomPadding() + 16.dp
        )
    ) {
        item {
            SectionTitle("الثيم")
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AxonStyles.all.take(3).forEach { ThemeSwatch(it, it.id == s.id, Modifier.weight(1f)) { state.setTheme(it.id) } }
            }
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AxonStyles.all.drop(3).forEach { ThemeSwatch(it, it.id == s.id, Modifier.weight(1f)) { state.setTheme(it.id) } }
                Spacer(Modifier.weight(1f))
            }
        }
        item {
            SectionTitle("معرّف المتصل")
            Column(Modifier.fillMaxWidth().glass()) {
                SwitchRow("إظهار اسم المتصل أثناء الرنين", "إشعار صغير مع سؤال: هل هذا صاحب الرقم؟", notify) {
                    notify = it; state.store.notifyIdentified = it
                }
                InfoRow(
                    Icons.Rounded.Shield,
                    if (roleHeld) "AxonCall مفعّل كمعرّف للمتصل" else "غير مفعّل — اضغط للتفعيل",
                    ok = roleHeld,
                    onClick = if (roleHeld) null else onSetup
                )
            }
        }
        item {
            SectionTitle("مصادر الأسماء")
            Column(Modifier.fillMaxWidth().glass()) {
                InfoRow(Icons.Rounded.MenuBook, "الدليل المدمج: ${Directory.size(state.app)} جهة (يعمل بلا إنترنت)", ok = true)
                InfoRow(
                    if (CloudDirectory.enabled) Icons.Rounded.Cloud else Icons.Rounded.CloudOff,
                    if (CloudDirectory.enabled) "قاعدة AxonCall السحابية متصلة" else "القاعدة السحابية غير مربوطة بعد",
                    ok = CloudDirectory.enabled
                )
            }
        }
        item {
            SectionTitle("عن التطبيق")
            Column(Modifier.fillMaxWidth().glass()) {
                InfoRow(Icons.Rounded.Info, "AxonCall M92 — الإصدار ${BuildConfig.VERSION_NAME}", ok = true)
                InfoRow(
                    Icons.Rounded.Verified,
                    if (Integrity.isOfficialBuild) "نسخة رسمية موقّعة من MAJEDX92" else "نسخة مبنية من الكود المفتوح",
                    ok = Integrity.isOfficialBuild
                )
                InfoRow(Icons.Rounded.MenuBook, "رخصة GPL-3.0 — github.com/MAJEDX92/AxonCallM92", ok = true)
            }
        }
    }
}

@Composable
private fun ThemeSwatch(style: AxonStyle, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val s = LocalAxon.current
    Column(
        modifier
            .clip(RoundedCornerShape(18.dp))
            .border(if (selected) 2.dp else 1.dp, if (selected) s.accent else s.glassBorder, RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            Modifier.fillMaxWidth().height(64.dp).clip(RoundedCornerShape(14.dp))
                .background(Brush.verticalGradient(listOf(style.bgTop, style.bgBottom))),
            contentAlignment = Alignment.Center
        ) {
            Box(
                Modifier.fillMaxWidth(0.7f).height(26.dp).clip(RoundedCornerShape(9.dp))
                    .background(style.glass).border(1.dp, style.glassBorder, RoundedCornerShape(9.dp)),
                contentAlignment = Alignment.CenterStart
            ) {
                Box(Modifier.padding(start = 6.dp).size(12.dp).clip(RoundedCornerShape(50)).background(style.accent))
            }
            if (selected) Icon(
                Icons.Rounded.Check, null, tint = style.accent,
                modifier = Modifier.align(Alignment.TopEnd).padding(4.dp).size(16.dp)
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(style.title, color = if (selected) s.accent else s.text, fontSize = 12.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun InfoRow(icon: ImageVector, text: String, ok: Boolean, onClick: (() -> Unit)? = null) {
    val s = LocalAxon.current
    val base = Modifier.fillMaxWidth()
    Row(
        (if (onClick != null) base.clickable(onClick = onClick) else base).padding(horizontal = 16.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = if (ok) s.accent else s.textDim, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(12.dp))
        Text(text, color = s.text, fontSize = 14.sp)
    }
}
