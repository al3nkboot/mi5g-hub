package com.midroid.hub

import android.app.DownloadManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class DownloadReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != DownloadManager.ACTION_DOWNLOAD_COMPLETE) return
        val id = intent.getLongExtra(DownloadManager.EXTRA_DOWNLOAD_ID, -1L)
        if (id < 0) return
        val pending = goAsync()
        val appContext = context.applicationContext
        Thread {
            try {
                finishDownload(appContext, id)
            } finally {
                pending.finish()
            }
        }.start()
    }

    private fun finishDownload(context: Context, id: Long) {
        val store = HubStore(context)
        val packageName = store.packageForDownload(id) ?: return
        val title = store.titleForDownload(id)
        val file = Downloads.fileFor(context, id)
        store.forgetDownload(id)
        if (file == null || !file.isFile) {
            Notifier.notify(context, id.toInt(), title, "فشل تنزيل التحديث", openApp(context))
            return
        }
        if (!ApkInstaller.signatureAllows(context, file, packageName)) {
            file.delete()
            Notifier.notify(
                context,
                id.toInt(),
                title,
                "التوقيع مختلف. لن يُستبدل التطبيق المثبت.",
                openApp(context),
            )
            return
        }
        ApkInstaller.commit(context, file)
    }

    private fun openApp(context: Context) = Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
}
