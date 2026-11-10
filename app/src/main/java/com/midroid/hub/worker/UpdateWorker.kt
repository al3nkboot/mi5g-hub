package com.midroid.hub.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.midroid.hub.data.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class UpdateWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
  companion object {
    const val LAST_NOTIFIED = "last_notified_updates"
  }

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
        // Notify once per new tag; don't repeat the same notification every check.
        val store = HubStore(applicationContext)
        val signature = updates.map { "${it.entry.id}@${it.release!!.tag}" }.sorted().joinToString(",")
        val last = store.read(LAST_NOTIFIED).orEmpty()
        val fresh = updates.filter { "${it.entry.id}@${it.release!!.tag}" !in last.split(',') }
        if (fresh.isNotEmpty() && HubNotifier(applicationContext).notify(updates))
          store.write(LAST_NOTIFIED, signature)
        if (states.any { it.error == "network" || it.error?.startsWith("rate_limit") == true })
          Result.retry()
        else Result.success()
      } catch (_: Exception) {
        if (runAttemptCount < 5) Result.retry() else Result.success()
      }
    }
}
