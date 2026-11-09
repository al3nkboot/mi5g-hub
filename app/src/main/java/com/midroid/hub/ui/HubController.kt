package com.midroid.hub.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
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
      }
    }
    refresh()
  }

  fun refresh() {
    scope.launch {
      mutable.update { it.copy(refreshing = true) }
      val states = withContext(Dispatchers.IO) { repository.refresh() }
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
        val i =
          pm.getLeanbackLaunchIntentForPackage(entry.packageName)
            ?: pm.getLaunchIntentForPackage(entry.packageName)
        i?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)?.let(context::startActivity)
        return
      }
      "uninstall" -> {
        val intent =
          Intent(Intent.ACTION_DELETE, Uri.parse("package:${entry.packageName}"))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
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
    val asset = AssetSelector.select(release.assets, Build.SUPPORTED_ABIS.toList()) ?: return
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

  fun updateAll() {
    val targets =
      mutable.value.apps.filter { app ->
        !app.signatureMismatch &&
          !app.busy &&
          app.release != null &&
          UpdateDecision.decide(app.installedVersion, app.release.tag, true) in
            setOf(UpdateAction.Install, UpdateAction.Update)
      }
    targets.forEach { app ->
      val kind =
        if (app.installedVersion == null) "install" else "update"
      action(app.entry, kind)
    }
  }

  fun setAuto(value: Boolean) = scope.launch { repository.store.update(autoCheck = value) }

  fun setWifi(value: Boolean) = scope.launch { repository.store.update(wifiOnly = value) }

  fun setInterval(hours: Int) = scope.launch { repository.store.update(hours = hours) }

  fun notificationRefused() {
    mutable.update { it.copy(notificationBanner = true) }
  }

  fun clearNotificationBanner() {
    mutable.update { it.copy(notificationBanner = false) }
  }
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
