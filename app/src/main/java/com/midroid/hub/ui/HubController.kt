package com.midroid.hub.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.widget.Toast
import com.midroid.hub.R
import com.midroid.hub.data.*
import com.midroid.hub.install.InstallEvents
import com.midroid.hub.install.InstallManager
import com.midroid.hub.worker.UpdateScheduler
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

class HubController(context: Context) {
  private val context: Context = context.applicationContext

  private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
  private val repository = HubRepository(context)
  private val downloader = ApkDownloader(context)
  private val mutable = MutableStateFlow(HubUiState())
  val state = mutable.asStateFlow()
  private val jobs = mutableMapOf<String, Job>()

  init {
    scope.launch {
      repository.store.settings.collect { s ->
        mutable.update {
          it.copy(
            automatic = s.automatic,
            wifiOnly = s.wifiOnly,
            intervalHours = s.intervalHours,
            favorites = s.favorites,
            apps = it.apps.map { a -> a.copy(favorite = a.entry.id in s.favorites) },
          )
        }
        UpdateScheduler.configure(context, s.automatic, s.wifiOnly, s.intervalHours)
      }
    }
    scope.launch {
      InstallEvents.events.collect { event ->
        mutable.update { s ->
          s.copy(
            installMessage = event,
            apps =
              if (event == "success")
                s.apps.map { a -> if (a.busy) a.copy(busy = false, progress = null) else a }
              else s.apps,
          )
        }
        if (event == "success") refreshInstalled()
        // Transient status line: clear it after a while so it doesn't stay forever.
        if (event != "pending")
          scope.launch {
            delay(8_000)
            mutable.update { if (it.installMessage == event) it.copy(installMessage = null) else it }
          }
      }
    }
    refresh()
  }

  private var refreshJob: Job? = null

  fun refresh() {
    // Collapse overlapping refreshes (onResume + manual taps) into one.
    if (refreshJob?.isActive == true) return
    refreshJob = scope.launch {
      mutable.update { it.copy(refreshing = true) }
      val states =
        try {
          withContext(Dispatchers.IO) { repository.refresh() }
        } catch (e: CancellationException) {
          mutable.update { it.copy(refreshing = false) }
          throw e
        } catch (_: Exception) {
          mutable.update { it.copy(refreshing = false) }
          return@launch
        }
      mutable.update { cur ->
        val favs = cur.favorites
        val merged =
          states.map { fresh ->
            val old = cur.apps.firstOrNull { it.entry.id == fresh.entry.id }
            val withFav = fresh.copy(favorite = fresh.entry.id in favs)
            if (old != null && (old.busy || jobs[fresh.entry.id]?.isActive == true))
              withFav.copy(busy = true, progress = old.progress, error = null)
            else if (old?.error != null && fresh.error == null && old.error.isDownloadError())
              withFav.copy(error = old.error)
            else withFav
          }
        cur.copy(apps = merged, refreshing = false)
      }
    }
  }

  fun action(entry: AppEntry, action: String) {
    when (action) {
      "open" -> {
        val pm = context.packageManager
        val candidates =
          listOfNotNull(
            pm.getLeanbackLaunchIntentForPackage(entry.packageName),
            pm.getLaunchIntentForPackage(entry.packageName),
          ).distinctBy { it.component }
        val opened =
          candidates.any { i ->
            runCatching {
                context.startActivity(i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
              }
              .isSuccess
          }
        if (!opened) Toast.makeText(context, R.string.open_failed, Toast.LENGTH_SHORT).show()
        return
      }
      "uninstall" -> {
        uninstall(context, entry)
        return
      }
      "favorite" -> {
        scope.launch { repository.store.toggleFavorite(entry.id) }
        return
      }
      "cancel" -> {
        jobs.remove(entry.id)?.cancel()
        return
      }
    }
    // Ignore repeated taps while this app is already downloading/verifying.
    if (jobs[entry.id]?.isActive == true) return
    val release = mutable.value.apps.firstOrNull { it.entry.id == entry.id }?.release ?: return
    val asset = AssetSelector.select(release.assets, Build.SUPPORTED_ABIS.toList(), entry.assetPattern) ?: return
    jobs[entry.id] =
      scope.launch {
        mutable.update { s ->
          s.copy(
            apps =
              s.apps.map {
                if (it.entry.id == entry.id) it.copy(busy = true, error = null, progress = 0)
                else it
              }
          )
        }
        try {
          val file =
            downloader.download(entry, asset, release.tag) { p ->
              mutable.update { s ->
                s.copy(
                  apps = s.apps.map { if (it.entry.id == entry.id) it.copy(progress = p) else it }
                )
              }
            }
          val manager = InstallManager(context)
          withContext(Dispatchers.IO) { manager.install(file, entry.packageName) }
          mutable.update { s ->
            s.copy(
              apps =
                s.apps.map {
                  if (it.entry.id == entry.id) it.copy(busy = false, progress = null) else it
                },
              installMessage = "pending",
            )
          }
        } catch (e: CancellationException) {
          mutable.update { s ->
            s.copy(
              apps =
                s.apps.map {
                  if (it.entry.id == entry.id) it.copy(busy = false, progress = null) else it
                }
            )
          }
          throw e
        } catch (e: Exception) {
          mutable.update { s ->
            s.copy(
              apps =
                s.apps.map {
                  if (it.entry.id == entry.id)
                    it.copy(
                      busy = false,
                      progress = null,
                      error = (e as? DownloadException)?.code ?: e.message ?: "download_error",
                    )
                  else it
                }
            )
          }
        }
      }
  }

  private var updateAllJob: Job? = null

  /** Installs/updates every eligible app one after another (skips signature mismatches). */
  fun updateAll() {
    if (updateAllJob?.isActive == true) return
    val targets =
      mutable.value.apps.filter { app ->
        !app.signatureMismatch &&
          !app.busy &&
          app.release != null &&
          UpdateDecision.decide(app.installedVersion, app.release.tag, true) in
            setOf(UpdateAction.Install, UpdateAction.Update)
      }
    if (targets.isEmpty()) return
    updateAllJob =
      scope.launch {
        for (app in targets) {
          action(app.entry, if (app.installedVersion == null) "install" else "update")
          jobs[app.entry.id]?.join()
        }
      }
  }

  /** Re-reads installed versions/signatures (after install, uninstall, package broadcasts). */
  fun refreshInstalled() {
    scope.launch {
      val current = mutable.value.apps
      val fresh = withContext(Dispatchers.IO) { repository.withInstalled(current) }
      mutable.update { s ->
        s.copy(
          apps =
            s.apps.map { a ->
              val f = fresh.firstOrNull { it.entry.id == a.entry.id } ?: return@map a
              a.copy(installedVersion = f.installedVersion, signatureMismatch = f.signatureMismatch)
            }
        )
      }
    }
  }

  fun setNotificationsAllowed(allowed: Boolean, bannerDismissed: Boolean) {
    mutable.update { it.copy(notificationsAllowed = allowed, notificationBanner = !allowed && !bannerDismissed) }
  }

  fun clearInstallMessage() {
    mutable.update { it.copy(installMessage = null) }
  }

  fun setAuto(value: Boolean) = scope.launch { repository.store.update(autoCheck = value) }

  fun setWifi(value: Boolean) = scope.launch { repository.store.update(wifiOnly = value) }

  fun setInterval(hours: Int) = scope.launch { repository.store.update(hours = hours) }

  fun clearNotificationBanner() {
    mutable.update { it.copy(notificationBanner = false) }
  }
}

/** Opens the system uninstall dialog; falls back to the app's system settings page. */
fun uninstall(context: Context, entry: AppEntry): Boolean {
  val flags = if (context is android.app.Activity) 0 else Intent.FLAG_ACTIVITY_NEW_TASK
  val delete =
    Intent(Intent.ACTION_DELETE, Uri.parse("package:${entry.packageName}")).addFlags(flags)
  val details =
    Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${entry.packageName}"))
      .addFlags(flags)
  for (intent in listOf(delete, details)) {
    try {
      context.startActivity(intent)
      return true
    } catch (_: android.content.ActivityNotFoundException) {
    } catch (_: SecurityException) {
    }
  }
  return false
}

private fun String.isDownloadError() =
  this in
    setOf(
      "digest_mismatch",
      "incomplete_download",
      "size_mismatch",
      "encoded_body",
      "download_error",
      "package_mismatch",
      "signature_mismatch",
    ) || startsWith("http")
