package com.midroid.hub.data

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class HubRepository(private val context: Context, val store: HubStore = HubStore(context)) {
  suspend fun refresh(): List<AppUi> =
    withContext(Dispatchers.IO) {
      Catalog.apps.map { entry ->
        val installed = installed(entry)
        // Link-only featured apps (no GitHub releases): installed state only.
        if (entry.repo.isEmpty())
          return@map AppUi(entry, installed?.first, null, signatureMismatch = installed?.second == true)
        val key = "release_${entry.id}"
        val cachedRaw = store.read(key)
        val cached = runCatching { cachedRaw?.let { GitHubClient.decode(it) } }.getOrNull()
        val etag = store.read("etag_${entry.id}")
        val reset = store.long("reset_${entry.id}")
        val result =
          GitHubClient.fetch(entry.repo, GitHubClient.Cached(etag, cached), reset, assetPattern = entry.assetPattern) { new ->
            val release = new.release ?: return@fetch
            runCatching {
              kotlinx.coroutines.runBlocking {
                store.write(key, GitHubClient.encode(release))
                new.etag?.let { store.write("etag_${entry.id}", it) }
              }
            }
          }
        if (result is ReleaseResult.RateLimited)
          result.resetEpochSec?.takeIf { it > 0 }?.let { store.writeLong("reset_${entry.id}", it) }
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
              is ReleaseResult.RateLimited ->
                "rate_limit:" + (result.resetEpochSec?.takeIf { it > 0 }?.toString() ?: "")
              is ReleaseResult.Network -> "network"
              is ReleaseResult.Http -> "http:${result.code}"
              else -> null
            },
        )
      }
    }

  private fun ReleaseResult.releaseOrNull() = (this as? ReleaseResult.Success)?.release

  /** Re-reads only the installed version/signature of every app; no network. */
  fun withInstalled(apps: List<AppUi>): List<AppUi> =
    apps.map { app ->
      val installed = installed(app.entry)
      app.copy(installedVersion = installed?.first, signatureMismatch = installed?.second == true)
    }

  /** Installed version name and whether its signature is known NOT to match the catalog. */
  fun installed(entry: AppEntry): Pair<String, Boolean>? {
    return try {
      val pm = context.packageManager
      val info =
        if (Build.VERSION.SDK_INT >= 33)
          pm.getPackageInfo(
            entry.packageName,
            PackageManager.PackageInfoFlags.of(SigningCerts.flags.toLong()),
          )
        else @Suppress("DEPRECATION") pm.getPackageInfo(entry.packageName, SigningCerts.flags)
      val signatures = SigningCerts.of(info)
      val version = info.versionName.orEmpty()
      // Only claim a mismatch when the signatures could actually be read.
      val mismatch =
        signatures.isNotEmpty() &&
          !CertCheck.matches(entry.packageName, entry.packageName, entry.certs, signatures)
      version to mismatch
    } catch (_: PackageManager.NameNotFoundException) {
      null
    }
  }
}
