package com.example.axoncallm92.core

import android.content.Context
import android.content.pm.PackageManager
import com.example.axoncallm92.BuildConfig
import java.security.MessageDigest

/** حماية من التعديل: النسخة الرسمية موقّعة بمفتاح معروف، وأي APK أُعيد توقيعه بعد تعديله يُرفض */
object Integrity {

    fun signatureSha256(context: Context): String? = runCatching {
        @Suppress("DEPRECATION")
        val info = context.packageManager.getPackageInfo(context.packageName, PackageManager.GET_SIGNING_CERTIFICATES)
        info.signingInfo?.apkContentsSigners?.firstOrNull()?.let { cert ->
            MessageDigest.getInstance("SHA-256").digest(cert.toByteArray())
                .joinToString("") { "%02X".format(it) }
        }
    }.getOrNull()

    /** إذا لم تُحقن البصمة أثناء البناء (بناء شخصي من الكود المفتوح) لا نمنع التشغيل */
    fun isGenuine(context: Context): Boolean {
        val expected = BuildConfig.CERT_SHA256
        if (expected.isBlank()) return true
        return expected.equals(signatureSha256(context), ignoreCase = true)
    }

    val isOfficialBuild: Boolean get() = BuildConfig.CERT_SHA256.isNotBlank()
}
