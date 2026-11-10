package com.midroid.hub.data

data class AppUi(
  val entry: AppEntry,
  val installedVersion: String? = null,
  val release: ReleaseInfo? = null,
  val busy: Boolean = false,
  val progress: Int? = null,
  val error: String? = null,
  val signatureMismatch: Boolean = false,
  val favorite: Boolean = false,
)

data class HubUiState(
  val apps: List<AppUi> = Catalog.apps.map { AppUi(it) },
  val screen: String = "home",
  val automatic: Boolean = true,
  val wifiOnly: Boolean = false,
  val intervalHours: Int = 24,
  val notificationBanner: Boolean = false,
  /** Whether the app can post notifications right now (permission + system settings). */
  val notificationsAllowed: Boolean = true,
  val refreshing: Boolean = false,
  val installMessage: String? = null,
  val favorites: Set<String> = emptySet(),
)
