package com.midroid.hub.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.graphics.Color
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

/** Covers up-to-date, update-available, not-installed, signature-mismatch. */
private fun fixture(): HubUiState {
  val apps =
    listOf(
      AppUi(
        Catalog.apps[0],
        installedVersion = "2.1.0",
        release = release("v2.2.0", "Mi5G-TV-v2.2.0.apk", Catalog.apps[0].repo, "2026-11-09"),
        signatureMismatch = false,
        favorite = true,
      ),
      AppUi(
        Catalog.apps[1],
        installedVersion = "1.2.1",
        release = release("v1.2.1", "Mi5G-Dl-1.2.1-arm64.apk", Catalog.apps[1].repo),
      ),
      AppUi(
        Catalog.apps[2],
        installedVersion = null,
        release = release("v1.1.0", "mi5g-check-1.1.0.apk", Catalog.apps[2].repo),
      ),
      AppUi(
        Catalog.apps[3],
        installedVersion = "dev-2.1.0",
        release = release("v2.6.0", "masarifi-v2.6.0.apk", Catalog.apps[3].repo),
        signatureMismatch = true,
      ),
      AppUi(
        Catalog.apps[4],
        installedVersion = "2.0.2",
        release = release("v2.0.3", "Mi5G-prayer-2.0.3.apk", Catalog.apps[4].repo),
        favorite = false,
      ),
    )
  return HubUiState(apps = apps, favorites = setOf("mi5g-tv"))
}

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

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "ar-w411dp-h891dp-night-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ArabicManagerShots {
  @Test
  fun home() {
    captureRoboImage("build/screens/ar_manager_home.png") { preview(fixture()) }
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
@Config(sdk = [35], qualifiers = "ar-w411dp-h891dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class HomePhoneShot {
  @Test
  fun homePhone() {
    captureRoboImage("build/screens/home_phone.png") { preview(fixture()) }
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
