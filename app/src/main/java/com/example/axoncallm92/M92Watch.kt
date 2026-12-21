package com.example.axoncallm92

import android.content.Context
import android.os.Handler
import android.os.HandlerThread
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * يخبر Ghost أن هذا التطبيق حيّ، ويسجّل أي انهيار قبل الإغلاق.
 *
 * يكتب داخل مجلد التطبيق في Android/media — وهو المكان الوحيد الذي يكتب فيه
 * التطبيق بلا صلاحية إضافية، ويستطيع Ghost قراءته بصلاحيته الحالية.
 *
 * الاستعمال: M92Watch.start(this) داخل Application.onCreate
 */
object M92Watch {
    private const val EVERY_MS = 60_000L
    private var started = false

    fun dir(ctx: Context): File? = ctx.externalMediaDirs.firstOrNull()?.also { runCatching { it.mkdirs() } }

    fun start(ctx: Context) {
        if (started) return
        started = true
        val d = dir(ctx) ?: return
        val pkg = ctx.packageName

        val prev = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { t, e ->
            runCatching {
                val ts = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date())
                File(d, "m92_crash.log").appendText(
                    "\n===== $ts =====\napp=$pkg\nthread=${t.name}\n" +
                        android.util.Log.getStackTraceString(e) + "\n"
                )
            }
            prev?.uncaughtException(t, e)
        }

        val th = HandlerThread("m92watch").apply { start() }
        val h = Handler(th.looper)
        h.post(object : Runnable {
            override fun run() {
                runCatching {
                    File(d, "m92_heartbeat.txt").writeText(System.currentTimeMillis().toString())
                }
                h.postDelayed(this, EVERY_MS)
            }
        })
    }
}
