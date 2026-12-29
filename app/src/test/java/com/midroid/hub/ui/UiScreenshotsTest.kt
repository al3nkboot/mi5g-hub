package com.midroid.hub.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.github.takahirom.roborazzi.RoborazziComposeOptions
import com.github.takahirom.roborazzi.RoborazziComposeSizeOption
import com.github.takahirom.roborazzi.captureRoboImage
import com.midroid.hub.data.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

private fun release(tag: String, apk: String, repo: String, published: String = "2026-11-01T12:00:00Z") =
  ReleaseInfo(
    tag,
    tag,
    "- تحسينات وإصلاحات\n- دعم أفضل للعربية",
    "https://github.com/$repo/releases/tag/$tag",
    published,
    listOf(ReleaseAsset(apk, "https://github.com/$repo/releases/download/$tag/$apk")),
  )

/** One row per catalog app; covers up-to-date, update-available, not-installed, signature-mismatch. */
private fun fixture(): HubUiState {
  // Parallel to Catalog.apps: installed version, latest release tag, signature mismatch.
  val scenarios =
    listOf(
      Triple("2.8.0", "v2.8.1", false), // update available
      Triple("1.4.1", "v1.4.1", false), // up to date
      Triple<String?, String, Boolean?>(null, "v1.1.1", null), // not installed
      Triple("dev-2.1.0", "v3.2.2", true), // signature mismatch
      Triple("2.0.2", "v2.0.3", false), // update available
      Triple("1.2.1", "v1.2.1", false), // up to date
      Triple<String?, String, Boolean?>(null, "v0.2.2", null), // not installed
      Triple("1.0.2", "v1.1.0-beta1", false), // update available
      Triple<String?, String, Boolean?>(null, "v1.0.0", null), // not installed
      Triple("0.2.4", "v0.2.4", false), // up to date
      Triple("0.2.1", "v0.2.2", false), // update available
    )
  val apps =
    Catalog.apps.mapIndexed { i, entry ->
      val (installed, tag, mismatch) = scenarios[i % scenarios.size]
      AppUi(
        entry,
        installedVersion = installed,
        release = release(tag, "${entry.id}-$tag.apk", entry.repo),
        signatureMismatch = mismatch == true,
        favorite = entry.id == "mi5g-tv",
      )
    }
  return HubUiState(apps = apps, favorites = setOf("mi5g-tv"))
}

/** Fixture with the Voice build-suffixed tag and 1-play's latest release for display checks. */
private fun displayFixState(): HubUiState {
  val base = fixture()
  val apps =
    listOf("oneplay", "voice").map { id ->
      val app = base.apps.first { it.entry.id == id }
      when (id) {
        "oneplay" -> app.copy(release = release("v3.0.8", "oneplay-v3.0.8.apk", app.entry.repo))
        else ->
          app.copy(
            release = release("26.12.5-5449966", "voice-26.12.5-5449966.apk", app.entry.repo)
          )
      }
    }
  return base.copy(apps = apps, favorites = emptySet())
}

/** Roborazzi pins the window to 411x891dp unless a size option is given; the 11-app home needs more. */
private fun tallOptions() = RoborazziComposeOptions.Builder()
  .addOption(RoborazziComposeSizeOption(411, 3500))
  .build()

@androidx.compose.runtime.Composable
private fun preview(state: HubUiState) {
  HubTheme(darkTheme = true) {
    Surface(color = MaterialTheme.colorScheme.background) {
      HubScreen(
        state,
        onRefresh = {},
        onAction = { _, _ -> },
        onAuto = {},
        onWifi = {},
        onInterval = {},
        onDismissBanner = {},
        language = "ar",
        onUpdateAll = {},
        onInstallSettings = {},
      )
    }
  }
}

@androidx.compose.runtime.Composable
private fun storeCategoryPreview(state: HubUiState, category: StoreCategory) {
  HubTheme(darkTheme = true) {
    Surface(color = MaterialTheme.colorScheme.background) {
      CategoryPageScreen(
        state,
        category,
        AppSort.Name,
        onAction = { _, _ -> },
      )
    }
  }
}

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "ar-w411dp-h3500dp-night-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ArabicManagerShots {
  @Test
  fun home() {
    captureRoboImage("build/screens/ar_manager_home.png", roborazziComposeOptions = tallOptions()) { preview(fixture()) }
  }

  @Test
  fun settings() {
    captureRoboImage("build/screens/ar_manager_settings.png") {
      preview(fixture().copy(screen = "settings"))
    }
  }

  @Test
  fun about() {
    captureRoboImage("build/screens/ar_manager_about.png") {
      preview(fixture().copy(screen = "about"))
    }
  }
}

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "ar-w411dp-h3500dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class HomePhoneShot {
  @Test
  fun homePhone() {
    captureRoboImage("build/screens/home_phone.png", roborazziComposeOptions = tallOptions()) { preview(fixture()) }
  }
}

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "ar-w411dp-h891dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class SettingsShot {
  @Test
  fun settings() {
    captureRoboImage("build/screens/settings_phone.png") {
      preview(fixture().copy(screen = "settings"))
    }
  }

  @Test
  fun settingsNotificationsOff() {
    captureRoboImage("build/screens/settings_notifications_off.png") {
      preview(fixture().copy(screen = "settings", notificationsAllowed = false))
    }
  }

  @Test
  fun homeNotificationsBanner() {
    captureRoboImage("build/screens/home_notifications_banner.png") {
      preview(fixture().copy(notificationsAllowed = false, notificationBanner = true))
    }
  }
}

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "ar-w411dp-h891dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class AboutShot {
  @Test
  fun about() {
    captureRoboImage("build/screens/about_phone.png") { preview(fixture().copy(screen = "about")) }
  }
}

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "ar-w960dp-h540dp-land-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class HomeTvShot {
  @Test
  fun homeTv() {
    captureRoboImage("build/screens/home_tv.png") { preview(fixture()) }
  }
}

@androidx.compose.runtime.Composable
private fun detailsPreview(app: AppUi, rtl: Boolean, fontScale: Float) {
  val density = androidx.compose.ui.platform.LocalDensity.current
  androidx.compose.runtime.CompositionLocalProvider(
    androidx.compose.ui.platform.LocalLayoutDirection provides
      if (rtl) androidx.compose.ui.unit.LayoutDirection.Rtl
      else androidx.compose.ui.unit.LayoutDirection.Ltr,
    androidx.compose.ui.platform.LocalDensity provides
      androidx.compose.ui.unit.Density(density.density, fontScale),
  ) {
    HubTheme(darkTheme = true) {
      Surface(color = MaterialTheme.colorScheme.background) { AppDetailsScreen(app, { _, _ -> }) }
    }
  }
}

private fun detailsTallOptions() = RoborazziComposeOptions.Builder()
  .addOption(RoborazziComposeSizeOption(411, 2600))
  .build()

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "ar-w411dp-h2600dp-night-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class DetailsShots {
  @Test
  fun detailsArabicRtl() {
    val app = fixture().apps.first { it.entry.id == "lumora" }
    captureRoboImage("build/screens/ar_manager_details_rtl.png", roborazziComposeOptions = detailsTallOptions()) {
      detailsPreview(app, rtl = true, fontScale = 1f)
    }
  }

  @Test
  fun detailsArabicRtlLargeFont() {
    val app = fixture().apps.first { it.entry.id == "artcraft-launcher" }
    captureRoboImage("build/screens/ar_manager_details_rtl_font200.png", roborazziComposeOptions = detailsTallOptions()) {
      detailsPreview(app, rtl = true, fontScale = 2f)
    }
  }

  @Test
  fun tvDetailsShowsOnlyBadge() {
    val app = fixture().apps.first { it.entry.id == "jellyfin-androidtv" }
    captureRoboImage("build/screens/ar_manager_details_tv.png", roborazziComposeOptions = detailsTallOptions()) {
      detailsPreview(app, rtl = true, fontScale = 1f)
    }
  }
}

@androidx.compose.runtime.Composable
private fun listsPreview(rtl: Boolean, fontScale: Float) {
  val density = androidx.compose.ui.platform.LocalDensity.current
  androidx.compose.runtime.CompositionLocalProvider(
    androidx.compose.ui.platform.LocalLayoutDirection provides
      if (rtl) androidx.compose.ui.unit.LayoutDirection.Rtl
      else androidx.compose.ui.unit.LayoutDirection.Ltr,
    androidx.compose.ui.platform.LocalDensity provides
      androidx.compose.ui.unit.Density(density.density, fontScale),
  ) {
    HubTheme(darkTheme = true) {
      Surface(color = MaterialTheme.colorScheme.background) {
        androidx.compose.foundation.layout.Column(
          Modifier.padding(12.dp)
            .verticalScroll(rememberScrollState()),
          verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp),
        ) {
          Box(Modifier.fillMaxWidth().height(900.dp)) {
            CategoriesScreen(fixture()) {}
          }
          fixture().apps.take(3).forEach { app ->
            AppRowCard(app, onAction = { _, _ -> }, onDetails = {})
          }
        }
      }
    }
  }
}

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "ar-w411dp-h2400dp-night-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class StoreListsShots {
  @Test
  fun storeListsArabicRtl() {
    captureRoboImage("build/screens/ar_manager_store_lists_rtl.png", roborazziComposeOptions = detailsTallOptions()) {
      listsPreview(rtl = true, fontScale = 1f)
    }
  }

  @Test
  fun storeListsArabicRtlLargeFont() {
    captureRoboImage("build/screens/ar_manager_store_lists_rtl_font200.png", roborazziComposeOptions = detailsTallOptions()) {
      listsPreview(rtl = true, fontScale = 2f)
    }
  }
}

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "ar-w411dp-h3500dp-night-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class StoreDisplayFixShots {
  private fun cardOptions() = RoborazziComposeOptions.Builder()
    .addOption(RoborazziComposeSizeOption(411, 1400))
    .build()

  @Test
  fun homeCardsOnePlayAndVoice() {
    captureRoboImage(
      "build/screens/ar_manager_card_1play_voice_fix.png",
      roborazziComposeOptions = cardOptions(),
    ) {
      storeCategoryPreview(displayFixState(), StoreCategory.Entertainment)
    }
  }

  @Test
  fun detailsOnePlay() {
    val app = displayFixState().apps.first { it.entry.id == "oneplay" }
    captureRoboImage(
      "build/screens/ar_manager_details_1play_fix.png",
      roborazziComposeOptions = detailsTallOptions(),
    ) {
      detailsPreview(app, rtl = true, fontScale = 1f)
    }
  }

  @Test
  fun detailsVoice() {
    val app = displayFixState().apps.first { it.entry.id == "voice" }
    captureRoboImage(
      "build/screens/ar_manager_details_voice_fix.png",
      roborazziComposeOptions = detailsTallOptions(),
    ) {
      detailsPreview(app, rtl = true, fontScale = 1f)
    }
  }
}

@androidx.compose.runtime.Composable
private fun lightPreview(state: HubUiState) {
  HubTheme(darkTheme = false) {
    Surface(color = MaterialTheme.colorScheme.background) {
      StoreHomeScreen(state, onAction = { _, _ -> })
    }
  }
}

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "ar-w411dp-h3500dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class HomeLightShot {
  @Test
  fun homeLight() {
    captureRoboImage("build/screens/ar_manager_home_light.png", roborazziComposeOptions = tallOptions()) {
      lightPreview(fixture())
    }
  }
}

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "ar-w411dp-h1400dp-night-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ComputerCardsShot {
  @Test
  fun computerCardsArabicRtl() {
    captureRoboImage("build/screens/ar_manager_computer_cards.png", roborazziComposeOptions = detailsTallOptions()) {
      androidx.compose.runtime.CompositionLocalProvider(
        androidx.compose.ui.platform.LocalLayoutDirection provides androidx.compose.ui.unit.LayoutDirection.Rtl
      ) {
        HubTheme(darkTheme = true) {
          Surface(color = MaterialTheme.colorScheme.background) {
            androidx.compose.foundation.layout.Column(Modifier.padding(12.dp)) { ComputerAppsSection() }
          }
        }
      }
    }
  }
}

// ===== «متجر الواحة» destination shots (redesign phases 1-3) =====

@androidx.compose.runtime.Composable
private fun destPreview(dark: Boolean, fontScale: Float = 1f, content: @androidx.compose.runtime.Composable () -> Unit) {
  val density = androidx.compose.ui.platform.LocalDensity.current
  androidx.compose.runtime.CompositionLocalProvider(
    androidx.compose.ui.platform.LocalDensity provides
      androidx.compose.ui.unit.Density(density.density, fontScale)
  ) {
    HubTheme(darkTheme = dark) {
      Surface(color = MaterialTheme.colorScheme.background) { content() }
    }
  }
}

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "ar-w411dp-h3500dp-night-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class OasisStoreHomeShots {
  @Test
  fun storeHomeArabicDark() {
    captureRoboImage("build/screens/oasis_store_home_ar_dark.png", roborazziComposeOptions = tallOptions()) {
      destPreview(dark = true) { StoreHomeScreen(fixture(), onAction = { _, _ -> }) }
    }
  }

  @Test
  fun storeHomeArabicDarkFont200() {
    captureRoboImage("build/screens/oasis_store_home_ar_dark_font200.png", roborazziComposeOptions = tallOptions()) {
      destPreview(dark = true, fontScale = 2f) { StoreHomeScreen(fixture(), onAction = { _, _ -> }) }
    }
  }
}

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "ar-w411dp-h3500dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class OasisStoreHomeLightShot {
  @Test
  fun storeHomeArabicLight() {
    captureRoboImage("build/screens/oasis_store_home_ar_light.png", roborazziComposeOptions = tallOptions()) {
      destPreview(dark = false) { StoreHomeScreen(fixture(), onAction = { _, _ -> }) }
    }
  }
}

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "en-w411dp-h3500dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class OasisStoreHomeEnglishShot {
  @Test
  fun storeHomeEnglishLight() {
    captureRoboImage("build/screens/oasis_store_home_en_light.png", roborazziComposeOptions = tallOptions()) {
      destPreview(dark = false) { StoreHomeScreen(fixture(), onAction = { _, _ -> }) }
    }
  }
}

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "ar-w411dp-h1400dp-night-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class OasisDestinationsShots {
  @Test
  fun categoriesArabicDark() {
    captureRoboImage("build/screens/oasis_categories_ar_dark.png", roborazziComposeOptions = detailsTallOptions()) {
      destPreview(dark = true) { CategoriesScreen(fixture()) {} }
    }
  }

  @Test
  fun categoriesArabicLight() {
    captureRoboImage("build/screens/oasis_categories_ar_light.png", roborazziComposeOptions = detailsTallOptions()) {
      destPreview(dark = false) { CategoriesScreen(fixture()) {} }
    }
  }

  @Test
  fun updatesArabicDark() {
    captureRoboImage("build/screens/oasis_updates_ar_dark.png", roborazziComposeOptions = detailsTallOptions()) {
      destPreview(dark = true) { UpdatesScreen(fixture(), onAction = { _, _ -> }) }
    }
  }

  @Test
  fun favoritesArabicDark() {
    captureRoboImage("build/screens/oasis_favorites_ar_dark.png", roborazziComposeOptions = detailsTallOptions()) {
      destPreview(dark = true) { FavoritesScreen(fixture(), onAction = { _, _ -> }) }
    }
  }

  @Test
  fun searchArabicDark() {
    captureRoboImage("build/screens/oasis_search_ar_dark.png", roborazziComposeOptions = detailsTallOptions()) {
      destPreview(dark = true) { SearchScreen(fixture(), "play", onAction = { _, _ -> }) }
    }
  }
}

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "ar-w411dp-h2600dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class OasisDetailsLightShot {
  @Test
  fun detailsArabicLight() {
    val app = fixture().apps.first { it.entry.id == "lumora" }
    captureRoboImage("build/screens/oasis_details_ar_light.png", roborazziComposeOptions = detailsTallOptions()) {
      destPreview(dark = false) { AppDetailsScreen(app, { _, _ -> }) }
    }
  }

  @Test
  fun settingsArabicLight() {
    captureRoboImage("build/screens/oasis_settings_ar_light.png", roborazziComposeOptions = detailsTallOptions()) {
      destPreview(dark = false) {
        HubScreen(
          fixture().copy(screen = "settings"),
          onRefresh = {},
          onAction = { _, _ -> },
          onAuto = {},
          onWifi = {},
          onInterval = {},
          onDismissBanner = {},
          language = "ar",
          onUpdateAll = {},
          onInstallSettings = {},
        )
      }
    }
  }
}
