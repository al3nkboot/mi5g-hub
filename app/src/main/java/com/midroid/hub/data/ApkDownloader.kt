package com.midroid.hub.data

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import java.io.File
import java.io.FileOutputStream
import java.security.MessageDigest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import okhttp3.Request

class ApkDownloader(private val context: Context) {
  suspend fun download(
    entry: AppEntry,
    asset: ReleaseAsset,
    tag: String,
    onProgress: (Int?) -> Unit,
  ): File =
    withContext(Dispatchers.IO) {
      val dir = File(context.cacheDir, "apks").apply { mkdirs() }
      val safe = tag.replace(Regex("[^A-Za-z0-9._-]"), "_")
      val final = File(dir, "${entry.id}-$safe.apk")
      val temp = File(dir, "${final.name}.part")
      temp.delete()
      val req = Request.Builder().url(asset.url).header("User-Agent", "Mi5G-Hub").build()
      val call = GitHubClient.client.newCall(req)
      val job = currentCoroutineContext()[kotlinx.coroutines.Job]
      job?.invokeOnCompletion { if (it is kotlinx.coroutines.CancellationException) call.cancel() }
      try {
        call.execute().use { response ->
          if (!response.isSuccessful) error("HTTP ${response.code}")
          val body = response.body ?: error("empty body")
          val total = body.contentLength()
          body.byteStream().use { input ->
            FileOutputStream(temp).use { out ->
              val buf = ByteArray(64 * 1024)
              var done = 0L
              while (true) {
                currentCoroutineContext().ensureActive()
                val n = input.read(buf)
                if (n < 0) break
                out.write(buf, 0, n)
                done += n
                onProgress(if (total > 0) (done * 100 / total).toInt().coerceIn(0, 100) else null)
              }
              out.fd.sync()
            }
          }
        }
        asset.digest?.removePrefix("sha256:")?.let { expected ->
          val actual =
            temp.inputStream().use { input ->
              val digest = MessageDigest.getInstance("SHA-256")
              val buf = ByteArray(64 * 1024)
              while (true) {
                val n = input.read(buf)
                if (n < 0) break
                digest.update(buf, 0, n)
              }
              digest.digest().joinToString("") { "%02x".format(it) }
            }
          check(actual.equals(expected, true)) { "digest_mismatch" }
        }
        val archive =
          if (Build.VERSION.SDK_INT >= 33)
            context.packageManager.getPackageArchiveInfo(
              temp.path,
              PackageManager.PackageInfoFlags.of(
                (if (Build.VERSION.SDK_INT >= 28) PackageManager.GET_SIGNING_CERTIFICATES
                  else PackageManager.GET_SIGNATURES)
                  .toLong()
              ),
            )
          else
            @Suppress("DEPRECATION")
            context.packageManager.getPackageArchiveInfo(
              temp.path,
              if (Build.VERSION.SDK_INT >= 28) PackageManager.GET_SIGNING_CERTIFICATES
              else PackageManager.GET_SIGNATURES,
            )
        check(archive?.packageName == entry.packageName) { "package_mismatch" }
        val certs =
          if (Build.VERSION.SDK_INT >= 28)
            archive.signingInfo
              ?.apkContentsSigners
              ?.map {
                MessageDigest.getInstance("SHA-256").digest(it.toByteArray()).joinToString("") { b
                  ->
                  "%02x".format(b)
                }
              }
              ?.toSet()
              .orEmpty()
          else
            @Suppress("DEPRECATION")
            archive.signatures
              ?.map {
                MessageDigest.getInstance("SHA-256").digest(it.toByteArray()).joinToString("") { b
                  ->
                  "%02x".format(b)
                }
              }
              ?.toSet()
              .orEmpty()
        check(CertCheck.matches(entry.packageName, entry.packageName, entry.cert, certs)) {
          "signature_mismatch"
        }
        if (!temp.renameTo(final)) error("file_finalize")
        final
      } catch (t: Throwable) {
        temp.delete()
        throw t
      }
    }
}
