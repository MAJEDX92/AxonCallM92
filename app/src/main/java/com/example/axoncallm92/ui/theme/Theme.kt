package com.example.axoncallm92.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

/** ثيم واحد = خلفية + بطاقات زجاجية + لون مميز */
data class AxonStyle(
    val id: String,
    val title: String,
    val dark: Boolean,
    val bgTop: Color,
    val bgBottom: Color,
    val glass: Color,
    val glassBorder: Color,
    val accent: Color,
    val danger: Color,
    val text: Color,
    val textDim: Color
)

object AxonStyles {
    val GlassBlack = AxonStyle(
        id = "glass_black", title = "زجاجي أسود", dark = true,
        bgTop = Color(0xFF000000), bgBottom = Color(0xFF0B110E),
        glass = Color(0x12FFFFFF), glassBorder = Color(0x24FFFFFF),
        accent = Color(0xFF2BD67B), danger = Color(0xFFFF5A5F),
        text = Color(0xFFF2F5F3), textDim = Color(0x99F2F5F3)
    )
    val GlassGray = AxonStyle(
        id = "glass_gray", title = "زجاجي رمادي", dark = true,
        bgTop = Color(0xFF1B1D1F), bgBottom = Color(0xFF2B2F33),
        glass = Color(0x16FFFFFF), glassBorder = Color(0x2EFFFFFF),
        accent = Color(0xFF2BD67B), danger = Color(0xFFFF6B6B),
        text = Color(0xFFF4F4F4), textDim = Color(0xA0F4F4F4)
    )
    val Amoled = AxonStyle(
        id = "amoled", title = "أسود صافي", dark = true,
        bgTop = Color(0xFF000000), bgBottom = Color(0xFF000000),
        glass = Color(0xFF0A0A0A), glassBorder = Color(0xFF1C1C1C),
        accent = Color(0xFF2BD67B), danger = Color(0xFFFF4D4D),
        text = Color(0xFFFFFFFF), textDim = Color(0x8CFFFFFF)
    )
    val Neon = AxonStyle(
        id = "neon", title = "نيون عصبي", dark = true,
        bgTop = Color(0xFF02060A), bgBottom = Color(0xFF06261A),
        glass = Color(0x1429FF9A), glassBorder = Color(0x4029FF9A),
        accent = Color(0xFF29FF9A), danger = Color(0xFFFF4F7A),
        text = Color(0xFFE9FFF4), textDim = Color(0x99E9FFF4)
    )
    val Light = AxonStyle(
        id = "light", title = "زجاجي فاتح", dark = false,
        bgTop = Color(0xFFF4F6F5), bgBottom = Color(0xFFE3E9E6),
        glass = Color(0xB3FFFFFF), glassBorder = Color(0x14000000),
        accent = Color(0xFF0E9F55), danger = Color(0xFFD93A3F),
        text = Color(0xFF111413), textDim = Color(0x99111413)
    )

    val all = listOf(GlassBlack, GlassGray, Amoled, Neon, Light)
    fun byId(id: String) = all.firstOrNull { it.id == id } ?: GlassBlack
}

val LocalAxon = staticCompositionLocalOf { AxonStyles.GlassBlack }

@Composable
fun AxonTheme(style: AxonStyle, content: @Composable () -> Unit) {
    val scheme = if (style.dark) darkColorScheme(
        primary = style.accent, onPrimary = Color.Black,
        background = style.bgTop, surface = style.bgBottom,
        onBackground = style.text, onSurface = style.text,
        surfaceVariant = style.glass, onSurfaceVariant = style.textDim,
        error = style.danger
    ) else lightColorScheme(
        primary = style.accent, onPrimary = Color.White,
        background = style.bgTop, surface = style.bgBottom,
        onBackground = style.text, onSurface = style.text,
        surfaceVariant = style.glass, onSurfaceVariant = style.textDim,
        error = style.danger
    )
    CompositionLocalProvider(
        LocalAxon provides style,
        LocalLayoutDirection provides LayoutDirection.Rtl
    ) {
        MaterialTheme(colorScheme = scheme, content = content)
    }
}

/** خلفية التطبيق المتدرجة */
@Composable
fun AxonBackground(content: @Composable BoxScope.() -> Unit) {
    val s = LocalAxon.current
    Box(
        Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(s.bgTop, s.bgBottom))),
        content = content
    )
}

/** بطاقة زجاجية */
@Composable
fun Modifier.glass(radius: Dp = 20.dp, tint: Color? = null): Modifier {
    val s = LocalAxon.current
    val shape: Shape = RoundedCornerShape(radius)
    return this
        .background(tint ?: s.glass, shape)
        .border(1.dp, s.glassBorder, shape)
}
