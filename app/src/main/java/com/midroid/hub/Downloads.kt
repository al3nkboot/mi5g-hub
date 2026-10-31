package com.midroid.hub

import android.app.DownloadManager
import android.content.Context
import android.net.Uri
import android.os.Environment
import com.midroid.hub.core.ReleaseAsset
import java.io.File

object Downloads {
    fun enqueue(context: Context, asset: ReleaseAsset, packageName: String, title: String): Long {
        val manager = context.getSystemService(DownloadManager::class.java)
        val request = DownloadManager.Request(Uri.parse(asset.downloadUrl))
            .setTitle(title)
            .setDescription("تنزيل التحديث")
            .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
            .setDestinationInExternalFilesDir(context, Environment.DIRECTORY_DOWNLOADS, safeName(asset.name))
            .setAllowedOverMetered(true)
            .setAllowedOverRoaming(false)
        val id = manager.enqueue(request)
        HubStore(context).rememberDownload(id, packageName, title)
        return id
    }

    fun fileFor(context: Context, id: Long): File? {
        val manager = context.getSystemService(DownloadManager::class.java)
        val cursor = manager.query(DownloadManager.Query().setFilterById(id)) ?: return null
        cursor.use {
            if (!it.moveToFirst()) return null
            val status = it.getInt(it.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS))
            if (status != DownloadManager.STATUS_SUCCESSFUL) return null
            val local = it.getString(it.getColumnIndexOrThrow(DownloadManager.COLUMN_LOCAL_URI)) ?: return null
            return File(Uri.parse(local).path ?: return null)
        }
    }

    private fun safeName(name: String): String = name.replace(Regex("[^A-Za-z0-9._-]"), "_")
}
