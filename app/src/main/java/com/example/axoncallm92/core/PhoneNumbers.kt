package com.example.axoncallm92.core

/** توحيد صيغة الأرقام حتى يتطابق 0501234567 و +966501234567 و 00966501234567 */
object PhoneNumbers {

    fun normalize(raw: String?): String {
        if (raw.isNullOrBlank()) return ""
        var d = raw.filter { it.isDigit() }
        if (d.startsWith("00")) d = d.drop(2)
        when {
            // رقم محلي سعودي يبدأ بصفر: جوال 05xxxxxxxx أو ثابت 01xxxxxxx
            d.startsWith("0") && d.length in 9..10 -> d = "966" + d.drop(1)
            // جوال بدون الصفر: 5xxxxxxxx
            d.length == 9 && d.startsWith("5") -> d = "966$d"
        }
        return d
    }

    /** عرض مريح للعين: 966501234567 -> 050 123 4567 */
    fun pretty(number: String): String {
        if (number.startsWith("9665") && number.length == 12) {
            val local = "0" + number.drop(3)
            return "${local.substring(0, 3)} ${local.substring(3, 6)} ${local.substring(6)}"
        }
        if (number.startsWith("966") && number.length in 11..12) {
            return "0" + number.drop(3)
        }
        return if (number.length >= 11) "+$number" else number
    }

    /** صيغة صالحة للاتصال */
    fun dialable(number: String): String =
        if (number.length >= 11) "+$number" else number
}
