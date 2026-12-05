package com.example.axoncallm92.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.axoncallm92.core.CallerIdentifier
import com.example.axoncallm92.core.CloudDirectory
import com.example.axoncallm92.core.Store

/** أزرار الإشعار: "نعم، صحيح" و "حظر" */
class ActionReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val number = intent.getStringExtra(EXTRA_NUMBER) ?: return
        val store = Store(context)
        Notifier.cancel(context, number)
        val pending = goAsync()
        Thread {
            try {
                when (intent.action) {
                    ACTION_CONFIRM -> {
                        store.confirm(number)
                        val info = CallerIdentifier.identify(context, number, allowNetwork = false)
                        CloudDirectory.suggest(number, info.name, isOwner = true)
                    }
                    ACTION_BLOCK -> {
                        store.block(number)
                        CloudDirectory.reportSpam(number)
                    }
                }
            } finally {
                pending.finish()
            }
        }.start()
    }

    companion object {
        const val ACTION_CONFIRM = "com.example.axoncallm92.CONFIRM"
        const val ACTION_BLOCK = "com.example.axoncallm92.BLOCK"
        const val EXTRA_NUMBER = "number"
    }
}
