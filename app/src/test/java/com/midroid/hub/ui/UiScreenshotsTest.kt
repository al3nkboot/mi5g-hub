package com.midroid.hub.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
  MaterialTheme(
    colorScheme =
      darkColorScheme(
        primary = Color(0xFF70D7B4),
        background = Color(0xFF121417),
        surface = Color(0xFF1C1F24),
      )
  ) {
    Surface(color = Color(0xFF121417)) {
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
  MaterialTheme(
    colorScheme =
      darkColorScheme(
        primary = Color(0xFF70D7B4),
        background = Color(0xFF121417),
        surface = Color(0xFF1C1F24),
      )
  ) {
    Surface(color = Color(0xFF121417)) {
      HomeScreen(
        state,
        onAction = { _, _ -> },
        category = category,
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
    MaterialTheme(
      colorScheme =
        darkColorScheme(
          primary = Color(0xFF70D7B4),
          background = Color(0xFF121417),
          surface = Color(0xFF1C1F24),
        )
    ) {
      Surface(color = Color(0xFF121417)) { AppDetailsScreen(app, { _, _ -> }) }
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
    MaterialTheme(
      colorScheme =
        darkColorScheme(
          primary = Color(0xFF70D7B4),
          background = Color(0xFF121417),
          surface = Color(0xFF1C1F24),
        )
    ) {
      Surface(color = Color(0xFF121417)) {
        androidx.compose.foundation.layout.Column(
          Modifier.padding(12.dp)
            .verticalScroll(rememberScrollState())
        ) {
          val apps = fixture().apps
          StoreIconShelf(
            title = "مختارات Mi5G",
            apps = apps.take(5),
            onDetails = {},
          )
          StoreOrderedList(apps = apps.take(3), onDetails = {})
          StoreCategoryList(
            selected = StoreCategory.Entertainment,
            onSelect = {},
            counts = mapOf(StoreCategory.All to apps.size, StoreCategory.Favorites to 1),
          )
          StoreMenuItems(onSelect = {})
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
        MaterialTheme(
          colorScheme =
            darkColorScheme(
              primary = Color(0xFF70D7B4),
              background = Color(0xFF121417),
              surface = Color(0xFF1C1F24),
            )
        ) {
          Surface(color = Color(0xFF121417)) {
            androidx.compose.foundation.layout.Column(Modifier.padding(12.dp)) { ComputerAppsSection() }
          }
        }
      }
    }
  }
}
