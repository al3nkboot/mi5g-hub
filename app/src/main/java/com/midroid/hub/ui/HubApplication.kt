package com.midroid.hub.ui

import android.app.Application
import com.midroid.hub.data.HubStore
import com.midroid.hub.worker.HubNotifier
import com.midroid.hub.worker.UpdateScheduler
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.collect

class HubApplication : Application() {
  val controller: HubController by lazy { HubController(this) }

  override fun attachBaseContext(base: android.content.Context) {
    super.attachBaseContext(AppLanguage.wrap(base))
  }

  override fun onCreate() {
    super.onCreate()
    HubNotifier.ensureChannel(this)
    CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
      HubStore(this@HubApplication).settings.collect { s ->
        UpdateScheduler.configure(this@HubApplication, s.automatic, s.wifiOnly, s.intervalHours)
      }
    }
  }
}
