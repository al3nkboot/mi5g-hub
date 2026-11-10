package com.midroid.hub.data

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import java.io.File
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.isActive
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

class ApkDownloader(private val context: Context) {
  companion object {
    /** One download per app at a time, process-wide (UI, recreated activities, worker). */
    private val locks = ConcurrentHashMap<String, Mutex>()
  }

  suspend fun download(
    entry: AppEntry,
    asset: ReleaseAsset,
    tag: String,
    onProgress: (Int?) -> Unit,
  ): File =
    locks.getOrPut(entry.id) { Mutex() }.withLock {
      withContext(Dispatchers.IO) {
        val dir = File(context.cacheDir, "apks").apply { mkdirs() }
        val safe = tag.replace(Regex("[^A-Za-z0-9._-]"), "_")
        val final = File(dir, "${entry.id}-$safe.apk")
        // Unique temp file: never share or reuse a .part file between attempts.
        dir.listFiles { f -> f.name.startsWith("${entry.id}-") && f.name.endsWith(".part") }
          ?.forEach { it.delete() }
        val temp = File.createTempFile("${entry.id}-$safe-", ".part", dir)
        val ctx = coroutineContext
        var active: okhttp3.Call? = null
        val handle =
          ctx[kotlinx.coroutines.Job]?.invokeOnCompletion { if (it != null) active?.cancel() }
        try {
          DownloadCore.download(
            DownloadCore.client,
            asset.url,
            asset.size,
            asset.digest,
            temp,
            isActive = { ctx.isActive },
            onCall = { active = it },
            onProgress = onProgress,
          )
          val pm = context.packageManager
          val archive =
            if (Build.VERSION.SDK_INT >= 33)
              pm.getPackageArchiveInfo(
                temp.path,
                PackageManager.PackageInfoFlags.of(SigningCerts.flags.toLong()),
              )
            else @Suppress("DEPRECATION") pm.getPackageArchiveInfo(temp.path, SigningCerts.flags)
          check(archive?.packageName == entry.packageName) { "package_mismatch" }
          val certs = SigningCerts.of(archive)
          check(CertCheck.matches(entry.packageName, entry.packageName, entry.certs, certs)) {
            "signature_mismatch"
          }
          final.delete()
          if (!temp.renameTo(final)) error("file_finalize")
          final
        } catch (t: Throwable) {
          temp.delete()
          throw t
        } finally {
          handle?.dispose()
        }
      }
    }
}
