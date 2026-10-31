package com.midroid.hub.worker

import android.content.Context
import androidx.work.*
import java.util.concurrent.TimeUnit

object UpdateScheduler {
  const val UNIQUE = "midroid-release-checks"

  fun configure(context: Context, enabled: Boolean, wifiOnly: Boolean, hours: Int) {
    if (!enabled) {
      WorkManager.getInstance(context).cancelUniqueWork(UNIQUE)
      return
    }
    val constraints =
      Constraints.Builder()
        .setRequiredNetworkType(if (wifiOnly) NetworkType.UNMETERED else NetworkType.CONNECTED)
        .build()
    val request =
      PeriodicWorkRequestBuilder<UpdateWorker>(hours.toLong().coerceIn(6, 48), TimeUnit.HOURS)
        .setConstraints(constraints)
        .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.MINUTES)
        .build()
    WorkManager.getInstance(context)
      .enqueueUniquePeriodicWork(UNIQUE, ExistingPeriodicWorkPolicy.UPDATE, request)
  }
}
