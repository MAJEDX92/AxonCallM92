package com.example.axoncallm92.service

import android.telecom.Call
import android.telecom.CallScreeningService
import com.example.axoncallm92.core.CallerIdentifier
import com.example.axoncallm92.core.Integrity
import com.example.axoncallm92.core.PhoneNumbers
import com.example.axoncallm92.core.Store
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/**
 * يستدعيه النظام لكل مكالمة واردة من رقم ليس في جهات الاتصال.
 * يجب الرد خلال 5 ثوانٍ، لذلك البحث السحابي مقيّد بمهلة قصيرة.
 */
class ScreeningService : CallScreeningService() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onScreenCall(details: Call.Details) {
        if (details.callDirection != Call.Details.DIRECTION_INCOMING || !Integrity.isGenuine(this)) {
            respondToCall(details, allow())
            return
        }
        val store = Store(this)
        val number = PhoneNumbers.normalize(details.handle?.schemeSpecificPart)

        if (number.isEmpty()) {
            if (store.blockHidden) {
                respondToCall(details, reject())
                Notifier.blocked(this, "", "رقم مخفي")
            } else {
                respondToCall(details, allow())
            }
            return
        }

        if (store.isBlocked(number)) {
            respondToCall(details, reject())
            Notifier.blocked(this, number, "في قائمة الحظر")
            return
        }

        scope.launch {
            val info = runCatching { CallerIdentifier.identify(this@ScreeningService, number, allowNetwork = true) }
                .getOrElse { CallerIdentifier.identify(this@ScreeningService, number, allowNetwork = false) }

            if (info.spam && store.blockSpam) {
                respondToCall(details, reject())
                Notifier.blocked(this@ScreeningService, number, "مبلّغ عنه كمزعج")
            } else {
                respondToCall(details, allow())
                if (store.notifyIdentified) Notifier.incoming(this@ScreeningService, info)
            }
        }
    }

    private fun allow() = CallResponse.Builder().build()

    private fun reject() = CallResponse.Builder()
        .setDisallowCall(true)
        .setRejectCall(true)
        .setSkipNotification(true)
        .setSkipCallLog(false)
        .build()

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }
}
