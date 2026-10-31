package com.midroid.hub.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import com.github.takahirom.roborazzi.captureRoboImage
import com.midroid.hub.data.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

private val latest =
  listOf(
    "v1.6.0" to "Mi5G-TV-v1.6.0.apk",
    "v1.2.1" to "Mi5G-Dl-1.2.1-arm64.apk",
    "v1.1.0" to "mi5g-check-1.1.0.apk",
    "v2.0.0" to "masarifi-2.0.0-release.apk",
    "v2.0.2" to "Mi5G-prayer-2.0.2.apk",
  )

private fun fixture(): HubUiState =
  HubUiState(
    apps =
      Catalog.apps.mapIndexed { i, e ->
        val (tag, apk) = latest[i]
        val rel =
          ReleaseInfo(
            tag,
            tag,
            "- تحسينات وإصلاحات\n- دعم أفضل للتلفاز",
            "https://github.com/${e.repo}/releases/tag/$tag",
            "2026-10-01",
            listOf(ReleaseAsset(apk, "https://github.com/${e.repo}/releases/download/$tag/$apk")),
          )
        AppUi(
          e,
          installedVersion =
            when (i) {
              0 -> "1.5.0"
              1 -> null
              2 -> "1.1.0"
              3 -> null
              else -> "2.0.1"
            },
          release = if (i == 3) null else rel,
          error = if (i == 3) "network" else null,
        )
      }
  )

@androidx.compose.runtime.Composable
private fun preview(state: HubUiState) {
  MaterialTheme(colorScheme = lightColorScheme(primary = Color(0xFF0F6E56))) {
    HubScreen(state, {}, { _, _ -> }, {}, {}, {}, {}, onInstallSettings = {})
  }
}

@androidx.compose.runtime.Composable
private fun previewDark(state: HubUiState) {
  MaterialTheme(colorScheme = androidx.compose.material3.darkColorScheme(primary = Color(0xFF70D7B4))) {
    androidx.compose.material3.Surface {
      HubScreen(state, {}, { _, _ -> }, {}, {}, {}, {}, language = "ar", onInstallSettings = {})
    }
  }
}

private fun downloading(): HubUiState =
  fixture().let { s ->
    s.copy(
      apps =
        s.apps.mapIndexed { i, a ->
          when (i) {
            1 -> a.copy(busy = true, progress = 42)
            2 -> a.copy(error = "incomplete_download")
            else -> a
          }
        }
    )
  }

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "ar-w411dp-h891dp-night-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ArabicDarkShots {
  @Test
  fun home() {
    captureRoboImage("build/screens/ar_dark_home.png") { previewDark(downloading()) }
  }

  @Test
  fun settings() {
    captureRoboImage("build/screens/ar_dark_settings.png") {
      previewDark(fixture().copy(screen = "settings"))
    }
  }

  @Test
  fun about() {
    captureRoboImage("build/screens/ar_dark_about.png") {
      previewDark(fixture().copy(screen = "about"))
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
