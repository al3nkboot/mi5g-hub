package com.midroid.hub

import android.content.Context
import android.content.Intent
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.midroid.hub.core.UpdateKind

class UpdateWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val store = HubStore(applicationContext)
        if (!store.autoCheck) return Result.success()
        val rows = runCatching { HubRepository(applicationContext).checkAll() }.getOrElse {
            return Result.retry()
        }
        val updates = rows.filter { it.kind == UpdateKind.UPDATE && it.asset != null }
        if (updates.isEmpty()) return Result.success()
        if (store.autoDownload) {
            updates.forEach { row ->
                Downloads.enqueue(
                    applicationContext,
                    row.asset!!,
                    row.app.packageName,
                    row.app.title,
                )
            }
        } else {
            val titles = updates.joinToString("، ") { it.app.title }
            Notifier.notify(
                applicationContext,
                CHECK_ID,
                "تتوفر تحديثات",
                titles,
                Intent(applicationContext, MainActivity::class.java),
            )
        }
        return Result.success()
    }

    companion object {
        private const val CHECK_ID = 7100
    }
}
