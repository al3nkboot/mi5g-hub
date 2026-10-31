package com.midroid.hub.data

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import java.security.MessageDigest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class HubRepository(private val context: Context, val store: HubStore = HubStore(context)) {
  suspend fun refresh(): List<AppUi> =
    withContext(Dispatchers.IO) {
      Catalog.apps.map { entry ->
        val installed = installed(entry)
        val key = "release_${entry.id}"
        val cachedRaw = store.read(key)
        val cached = runCatching { cachedRaw?.let { GitHubClient.decode(it) } }.getOrNull()
        val etag = store.read("etag_${entry.id}")
        val reset = store.long("reset_${entry.id}")
        val result =
          GitHubClient.fetch(entry.repo, GitHubClient.Cached(etag, cached), reset) { new ->
            runCatching {
              kotlinx.coroutines.runBlocking {
                store.write(key, GitHubClient.encode(new.release!!))
                new.etag?.let { store.write("etag_${entry.id}", it) }
              }
            }
          }
        if (result is ReleaseResult.RateLimited)
          result.resetEpochSec?.let { store.writeLong("reset_${entry.id}", it) }
        if (result is ReleaseResult.Success) store.writeLong("reset_${entry.id}", 0)
        AppUi(
          entry,
          installed?.first,
          result.releaseOrNull() ?: if (result !is ReleaseResult.NoRelease) cached else null,
          signatureMismatch = installed?.second == true,
          error =
            when (result) {
              is ReleaseResult.NoRelease -> "no_release"
              ReleaseResult.NoApkAsset -> "no_apk"
              ReleaseResult.NoCompatibleAsset -> "no_compatible"
              is ReleaseResult.RateLimited -> "rate_limit:${result.resetEpochSec?:0}"
              is ReleaseResult.Network -> "network"
              is ReleaseResult.Http -> "http:${result.code}"
              else -> null
            },
        )
      }
    }

  private fun ReleaseResult.releaseOrNull() = (this as? ReleaseResult.Success)?.release

  fun installed(entry: AppEntry): Pair<String, Boolean>? {
    return try {
      val info =
        if (Build.VERSION.SDK_INT >= 33)
          context.packageManager.getPackageInfo(
            entry.packageName,
            PackageManager.PackageInfoFlags.of(
              (if (Build.VERSION.SDK_INT >= 28) PackageManager.GET_SIGNING_CERTIFICATES
                else PackageManager.GET_SIGNATURES)
                .toLong()
            ),
          )
        else
          @Suppress("DEPRECATION")
          context.packageManager.getPackageInfo(
            entry.packageName,
            if (Build.VERSION.SDK_INT >= 28) PackageManager.GET_SIGNING_CERTIFICATES
            else PackageManager.GET_SIGNATURES,
          )
      val signatures =
        if (Build.VERSION.SDK_INT >= 28)
          info.signingInfo?.apkContentsSigners?.map { sha(it.toByteArray()) }?.toSet().orEmpty()
        else
          @Suppress("DEPRECATION") info.signatures?.map { sha(it.toByteArray()) }?.toSet().orEmpty()
      val version =
        if (Build.VERSION.SDK_INT >= 28) info.versionName.orEmpty()
        else @Suppress("DEPRECATION") info.versionName.orEmpty()
      version to !CertCheck.matches(entry.packageName, entry.packageName, entry.cert, signatures)
    } catch (_: PackageManager.NameNotFoundException) {
      null
    }
  }

  private fun sha(bytes: ByteArray) =
    MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }
}
