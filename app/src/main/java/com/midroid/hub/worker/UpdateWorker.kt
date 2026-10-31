package com.midroid.hub.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.midroid.hub.data.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class UpdateWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
  override suspend fun doWork(): Result =
    withContext(Dispatchers.IO) {
      if (runAttemptCount >= 5) return@withContext Result.success()
      try {
        val states = HubRepository(applicationContext).refresh()
        val updates =
          states.filter {
            it.installedVersion != null &&
              !it.signatureMismatch &&
              it.release != null &&
              VersionComparator.compare(it.installedVersion, it.release.tag) < 0
          }
        if (updates.isNotEmpty()) HubNotifier(applicationContext).notify(updates)
        if (states.any { it.error == "network" || it.error?.startsWith("rate_limit") == true })
          Result.retry()
        else Result.success()
      } catch (_: Exception) {
        if (runAttemptCount < 5) Result.retry() else Result.success()
      }
    }
}
