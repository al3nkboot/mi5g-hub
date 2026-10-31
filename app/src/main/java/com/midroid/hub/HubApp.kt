package com.midroid.hub

import android.app.Application

class HubApp : Application() {
    override fun onCreate() {
        super.onCreate()
        Notifier.ensureChannel(this)
        UpdateSchedule.apply(this, HubStore(this).autoCheck)
    }
}
