package com.example.axoncallm92

import android.app.Application
import com.example.axoncallm92.service.Notifier

class AxonApp : Application() {
    override fun onCreate() {
        super.onCreate()
        Notifier.createChannels(this)
    }
}
