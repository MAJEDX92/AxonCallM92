package com.example.axoncallm92.service

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Build
import com.example.axoncallm92.R
import com.example.axoncallm92.core.CallerInfo
import com.example.axoncallm92.core.PhoneNumbers
import com.example.axoncallm92.ui.MainActivity

object Notifier {
    private const val CH_CALLER = "caller_id"
    private const val CH_BLOCKED = "blocked"
    private const val ACCENT = 0xFF2BD67B.toInt()

    fun createChannels(context: Context) {
        val nm = context.getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(
            NotificationChannel(CH_CALLER, "معرّف المتصل", NotificationManager.IMPORTANCE_HIGH).apply {
                description = "اسم المتصل أثناء الرنين"
                enableLights(true)
                lightColor = Color.GREEN
                setSound(null, null)
                enableVibration(false)
            }
        )
        nm.createNotificationChannel(
            NotificationChannel(CH_BLOCKED, "المكالمات المحظورة", NotificationManager.IMPORTANCE_LOW).apply {
                description = "إشعار هادئ عند حظر مكالمة"
            }
        )
    }

    fun notificationId(number: String) = 1000 + (number.hashCode() and 0x0FFFFFFF)

    private fun canPost(context: Context) =
        Build.VERSION.SDK_INT < 33 ||
            context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED

    /** إشعار أثناء الرنين: الاسم + "هل هذا صاحب الرقم؟" */
    fun incoming(context: Context, info: CallerInfo) {
        if (!canPost(context)) return
        val id = notificationId(info.number)
        val pretty = PhoneNumbers.pretty(info.number)
        val title = when {
            info.spam -> "⚠ ${info.name ?: "مزعج محتمل"}"
            info.name != null -> info.name
            else -> "رقم غير معروف"
        }
        val text = buildString {
            append(pretty)
            info.typeLabel?.let { append(" • ").append(it) }
            if (info.name != null) append(" • ").append(info.source.label)
        }

        val builder = Notification.Builder(context, CH_CALLER)
            .setSmallIcon(R.drawable.ic_notify)
            .setColor(ACCENT)
            .setContentTitle(title)
            .setContentText(text)
            .setCategory(Notification.CATEGORY_CALL)
            .setAutoCancel(true)
            .setTimeoutAfter(2 * 60 * 1000L)
            .setContentIntent(openApp(context, info.number, edit = false, req = id))

        if (info.name != null) {
            builder.setSubText("هل هذا صاحب الرقم؟")
            builder.addAction(action(context, "نعم، صحيح", ActionReceiver.ACTION_CONFIRM, info.number, id))
            builder.addAction(Notification.Action.Builder(null, "لا، غيّر الاسم",
                openApp(context, info.number, edit = true, req = id + 1)).build())
        } else {
            builder.addAction(Notification.Action.Builder(null, "أضف اسماً",
                openApp(context, info.number, edit = true, req = id + 1)).build())
        }
        builder.addAction(action(context, "حظر", ActionReceiver.ACTION_BLOCK, info.number, id + 2))

        context.getSystemService(NotificationManager::class.java).notify(id, builder.build())
    }

    fun blocked(context: Context, number: String, reason: String) {
        if (!canPost(context)) return
        val n = Notification.Builder(context, CH_BLOCKED)
            .setSmallIcon(R.drawable.ic_notify)
            .setColor(ACCENT)
            .setContentTitle("تم حظر مكالمة")
            .setContentText("${PhoneNumbers.pretty(number).ifEmpty { "رقم مخفي" }} • $reason")
            .setAutoCancel(true)
            .setContentIntent(openApp(context, number, edit = false, req = 7))
            .build()
        context.getSystemService(NotificationManager::class.java).notify(7, n)
    }

    fun cancel(context: Context, number: String) {
        context.getSystemService(NotificationManager::class.java).cancel(notificationId(number))
    }

    private fun action(context: Context, title: String, act: String, number: String, req: Int): Notification.Action {
        val i = Intent(context, ActionReceiver::class.java).setAction(act).putExtra(ActionReceiver.EXTRA_NUMBER, number)
        val pi = PendingIntent.getBroadcast(context, req, i, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        return Notification.Action.Builder(null, title, pi).build()
    }

    private fun openApp(context: Context, number: String, edit: Boolean, req: Int): PendingIntent {
        val i = Intent(context, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            .putExtra(MainActivity.EXTRA_NUMBER, number)
            .putExtra(MainActivity.EXTRA_EDIT, edit)
        return PendingIntent.getActivity(context, req, i, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
    }
}
