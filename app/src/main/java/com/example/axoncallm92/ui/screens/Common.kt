package com.example.axoncallm92.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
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

@Composable
fun SectionTitle(text: String) {
    Text(
        text, color = LocalAxon.current.textDim, fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(start = 6.dp, top = 14.dp, bottom = 8.dp)
    )
}

@Composable
fun Avatar(label: String, spam: Boolean = false, size: Int = 44) {
    val s = LocalAxon.current
    val color = if (spam) s.danger else s.accent
    Box(
        Modifier.size(size.dp).clip(CircleShape).background(color.copy(alpha = 0.16f)),
        contentAlignment = Alignment.Center
    ) {
        if (spam) Icon(Icons.Rounded.Warning, null, tint = color, modifier = Modifier.size((size / 2).dp))
        else Text(label.take(1).ifBlank { "#" }, color = color, fontWeight = FontWeight.Bold, fontSize = (size / 2.4).sp)
    }
}

@Composable
fun PillButton(
    text: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    color: Color = LocalAxon.current.accent,
    filled: Boolean = false,
    onClick: () -> Unit
) {
    val s = LocalAxon.current
    val bg = if (filled) color else color.copy(alpha = 0.12f)
    val fg = if (filled) (if (s.dark) Color.Black else Color.White) else color
    Row(
        modifier
            .clip(RoundedCornerShape(50))
            .background(bg)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(icon, null, tint = fg, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text(text, color = fg, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
    }
}

@Composable
fun SwitchRow(title: String, subtitle: String?, checked: Boolean, onChange: (Boolean) -> Unit) {
    val s = LocalAxon.current
    Row(
        Modifier.fillMaxWidth().clickable { onChange(!checked) }.padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, color = s.text, fontSize = 15.sp)
            if (subtitle != null) Text(subtitle, color = s.textDim, fontSize = 12.sp)
        }
        Switch(
            checked = checked, onCheckedChange = onChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = if (s.dark) Color.Black else Color.White,
                checkedTrackColor = s.accent,
                uncheckedTrackColor = s.glass,
                uncheckedBorderColor = s.glassBorder,
                uncheckedThumbColor = s.textDim
            )
        )
    }
}

@Composable
fun axonFieldColors() = LocalAxon.current.let { s ->
    OutlinedTextFieldDefaults.colors(
        focusedBorderColor = s.accent,
        unfocusedBorderColor = s.glassBorder,
        focusedTextColor = s.text,
        unfocusedTextColor = s.text,
        cursorColor = s.accent,
        focusedLabelColor = s.accent,
        unfocusedLabelColor = s.textDim,
        focusedContainerColor = s.glass,
        unfocusedContainerColor = s.glass
    )
}

/** سطر رقم: صورة رمزية + الاسم + الرقم + المصدر */
@Composable
fun CallerRow(
    title: String,
    subtitle: String,
    trailing: String? = null,
    spam: Boolean = false,
    badge: ImageVector? = null,
    badgeColor: Color = LocalAxon.current.textDim,
    onClick: () -> Unit
) {
    val s = LocalAxon.current
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Avatar(title, spam)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                title, color = if (spam) s.danger else s.text, fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis
            )
            Text(subtitle, color = s.textDim, fontSize = 12.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Column(horizontalAlignment = Alignment.End) {
            if (badge != null) Icon(badge, null, tint = badgeColor, modifier = Modifier.size(18.dp))
            if (trailing != null) Text(trailing, color = s.textDim, fontSize = 11.sp)
        }
    }
}

/** لوحة تفاصيل الرقم: من المتصل؟ هل هذا صاحب الرقم؟ اتصال / حظر */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NumberSheet(state: AppState, number: String) {
    val s = LocalAxon.current
    val context = LocalContext.current
    var info by remember(number) { mutableStateOf<CallerInfo?>(null) }
    LaunchedEffect(number, state.version) {
        info = withContext(Dispatchers.IO) { CallerIdentifier.identify(state.app, number, allowNetwork = true) }
    }
    val blocked = remember(number, state.version) { state.store.isBlocked(number) }
    val confirmed = remember(number, state.version) { state.store.isConfirmed(number) }

    ModalBottomSheet(
        onDismissRequest = { state.sheetNumber = null },
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = if (s.dark) Color(0xFF0E1211) else Color(0xFFF7F9F8),
        contentColor = s.text
    ) {
        val i = info
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 24.dp).navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Avatar(i?.name ?: PhoneNumbers.pretty(number), i?.spam == true, size = 72)
            Spacer(Modifier.height(12.dp))
            Text(
                i?.name ?: if (i == null) "جارِ البحث…" else "رقم غير معروف",
                color = if (i?.spam == true) s.danger else s.text, fontSize = 22.sp, fontWeight = FontWeight.Bold
            )
            Text(PhoneNumbers.pretty(number), color = s.textDim, fontSize = 15.sp)
            if (i != null && i.source != Source.NONE) {
                Spacer(Modifier.height(6.dp))
                Text(
                    listOfNotNull(i.typeLabel, i.source.label).joinToString(" • "),
                    color = s.accent, fontSize = 12.sp,
                    modifier = Modifier.clip(RoundedCornerShape(50)).background(s.accent.copy(alpha = 0.1f))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }

            // سؤال: هل هذا صاحب الرقم؟
            if (i != null && i.name != null && i.source != Source.USER) {
                Spacer(Modifier.height(18.dp))
                Column(Modifier.fillMaxWidth().glass(18.dp).padding(14.dp)) {
                    Text(
                        if (confirmed) "✓ أكّدت أن هذا صاحب الرقم" else "هل هذا فعلاً صاحب الرقم؟",
                        color = s.text, fontWeight = FontWeight.SemiBold
                    )
                    if (!confirmed) {
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            PillButton("نعم", Icons.Rounded.Check, Modifier.weight(1f)) {
                                state.confirmOwner(number, i.name)
                            }
                            PillButton("لا، غيّر الاسم", Icons.Rounded.Edit, Modifier.weight(1f), color = s.textDim) {
                                state.editNumber = number
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(18.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PillButton("اتصال", Icons.Rounded.Call, Modifier.weight(1f), filled = true) {
                    context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + PhoneNumbers.dialable(number))))
                }
                PillButton(
                    if (i?.source == Source.USER) "تعديل الاسم" else "تسمية",
                    Icons.Rounded.Edit, Modifier.weight(1f)
                ) { state.editNumber = number }
            }
            Spacer(Modifier.height(8.dp))
            if (blocked) {
                PillButton("إلغاء الحظر", Icons.Rounded.LockOpen, Modifier.fillMaxWidth(), color = s.accent) {
                    state.unblock(number)
                }
            } else {
                PillButton("حظر وإبلاغ كمزعج", Icons.Rounded.Block, Modifier.fillMaxWidth(), color = s.danger) {
                    state.block(number)
                }
            }
        }
    }
}

/** نافذة تغيير الاسم */
@Composable
fun EditNameDialog(state: AppState, number: String) {
    val s = LocalAxon.current
    val current = remember(number) {
        state.store.userName(number) ?: CallerIdentifier.identify(state.app, number, allowNetwork = false).name ?: ""
    }
    var text by remember(number) { mutableStateOf(current) }
    AlertDialog(
        onDismissRequest = { state.editNumber = null },
        containerColor = if (s.dark) Color(0xFF111614) else Color.White,
        title = { Text("اسم صاحب الرقم", color = s.text) },
        text = {
            Column {
                Text(PhoneNumbers.pretty(number), color = s.textDim, fontSize = 13.sp)
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = text, onValueChange = { text = it.take(60) },
                    singleLine = true, label = { Text("الاسم الصحيح") },
                    colors = axonFieldColors(), shape = RoundedCornerShape(14.dp)
                )
                Spacer(Modifier.height(6.dp))
                Text("يُحفظ عندك فوراً، ويُرسل كاقتراح لتحسين الأسماء للجميع.", color = s.textDim, fontSize = 11.sp)
            }
        },
        confirmButton = {
            TextButton(onClick = { state.rename(number, text); state.editNumber = null }) {
                Text("حفظ", color = s.accent, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = { state.editNumber = null }) { Text("إلغاء", color = s.textDim) }
        }
    )
}
