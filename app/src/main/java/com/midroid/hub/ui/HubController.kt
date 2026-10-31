package com.midroid.hub.ui

import android.content.Context
import android.os.Build
import com.midroid.hub.data.*
import com.midroid.hub.install.InstallEvents
import com.midroid.hub.install.InstallManager
import com.midroid.hub.worker.UpdateScheduler
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

class HubController(private val context: Context) {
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
          it.copy(automatic = s.automatic, wifiOnly = s.wifiOnly, intervalHours = s.intervalHours)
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
      mutable.update { it.copy(apps = states, refreshing = false) }
    }
  }

  fun action(entry: AppEntry, action: String) {
    if (action == "open") {
      val pm = context.packageManager
      val i =
        pm.getLeanbackLaunchIntentForPackage(entry.packageName)
          ?: pm.getLaunchIntentForPackage(entry.packageName)
      i?.let(context::startActivity)
      return
    }
    if (action == "cancel") {
      jobs.remove(entry.id)?.cancel()
      return
    }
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
          throw e
        } catch (e: Exception) {
          mutable.update { s ->
            s.copy(
              apps =
                s.apps.map {
                  if (it.entry.id == entry.id)
                    it.copy(busy = false, progress = null, error = e.message ?: "download_error")
                  else it
                }
            )
          }
        }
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
