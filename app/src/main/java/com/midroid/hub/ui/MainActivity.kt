package com.midroid.hub.ui

import android.Manifest
import android.content.Intent
import android.content.res.Configuration
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.focus.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.midroid.hub.R
import com.midroid.hub.data.*

class MainActivity : ComponentActivity() {
  private lateinit var controller: HubController

  override fun attachBaseContext(newBase: android.content.Context) {
    super.attachBaseContext(AppLanguage.wrap(newBase))
  }

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    // Application-scoped: survives activity recreation (rotation, language change) so a running
    // download is never orphaned and restarted in parallel.
    controller = (application as HubApplication).controller
    setContent {
      val state by controller.state.collectAsState()
      var permissionDialog by remember { mutableStateOf<AppEntry?>(null) }
      val notificationPrompt =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
          if (!granted) controller.notificationRefused()
        }
      val unknown =
        rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
          if (packageManager.canRequestPackageInstalls())
            permissionDialog?.let { controller.action(it, "install") }
        }
      LaunchedEffect(Unit) {
        if (
          Build.VERSION.SDK_INT >= 33 &&
            !getPreferences(0).getBoolean("notification_prompted", false)
        ) {
          getPreferences(0).edit().putBoolean("notification_prompted", true).apply()
          notificationPrompt.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
      }
      MaterialTheme(
        colorScheme =
          when {
            Build.VERSION.SDK_INT >= 31 && isSystemInDarkTheme() ->
              dynamicDarkColorScheme(this@MainActivity)
            Build.VERSION.SDK_INT >= 31 -> dynamicLightColorScheme(this@MainActivity)
            isSystemInDarkTheme() -> darkColorScheme(primary = Color(0xFF70D7B4))
            else -> lightColorScheme(primary = Color(0xFF0F6E56))
          }
      ) {
        HubScreen(
          state,
          controller::refresh,
          { entry, action ->
            if (action != "open" && !packageManager.canRequestPackageInstalls()) {
              permissionDialog = entry
            } else controller.action(entry, action)
          },
          controller::setAuto,
          controller::setWifi,
          controller::setInterval,
          controller::clearNotificationBanner,
          language = AppLanguage.get(this@MainActivity),
          onLanguage = { lang ->
            if (lang != AppLanguage.get(this@MainActivity)) {
              AppLanguage.set(this@MainActivity, lang)
              recreate()
            }
          },
        ) { entry ->
          unknown.launch(
            Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:$packageName"))
          )
        }
      }
      if (permissionDialog != null)
        AlertDialog(
          onDismissRequest = { permissionDialog = null },
          title = { Text(stringResource(R.string.install_permission_title)) },
          text = { Text(stringResource(R.string.install_permission_text)) },
          confirmButton = {
            TextButton(
              onClick = {
                unknown.launch(
                  Intent(
                    Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                    Uri.parse("package:$packageName"),
                  )
                )
              }
            ) {
              Text(stringResource(R.string.continue_action))
            }
          },
          dismissButton = {
            TextButton(onClick = { permissionDialog = null }) {
              Text(stringResource(R.string.cancel))
            }
          },
        )
    }
  }

  override fun onResume() {
    super.onResume()
    if (::controller.isInitialized) controller.refresh()
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HubScreen(
  state: HubUiState,
  onRefresh: () -> Unit,
  onAction: (AppEntry, String) -> Unit,
  onAuto: (Boolean) -> Unit,
  onWifi: (Boolean) -> Unit,
  onInterval: (Int) -> Unit,
  onDismissBanner: () -> Unit,
  language: String = AppLanguage.DEFAULT,
  onLanguage: (String) -> Unit = {},
  onInstallSettings: (AppEntry) -> Unit,
) {
  val context = LocalContext.current
  var page by remember(state.screen) { mutableStateOf(state.screen) }
  var expanded by remember { mutableStateOf("") }
  var showLicense by remember { mutableStateOf(false) }
  Scaffold(
    topBar = {
      TopAppBar(
        title = {
          Text(
            when (page) {
              "settings" -> stringResource(R.string.settings)
              "about" -> stringResource(R.string.about)
              else -> stringResource(R.string.app_name)
            }
          )
        },
        navigationIcon = {
          if (page != "home")
            IconButton(onClick = { page = "home" }) {
              Icon(Icons.AutoMirrored.Filled.ArrowBack, null)
            }
        },
        actions = {
          if (page == "home") {
            IconButton(onClick = onRefresh) {
              Icon(Icons.Default.Refresh, stringResource(R.string.refresh))
            }
            IconButton(onClick = { page = "settings" }) {
              Icon(Icons.Default.Settings, stringResource(R.string.settings))
            }
            IconButton(onClick = { page = "about" }) {
              Icon(Icons.Default.Info, stringResource(R.string.about))
            }
          }
        },
      )
    }
  ) { pad ->
    Column(Modifier.padding(pad).fillMaxSize()) {
      if (state.notificationBanner)
        Row(
          Modifier.fillMaxWidth()
            .background(MaterialTheme.colorScheme.secondaryContainer)
            .padding(8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(stringResource(R.string.notifications_off), Modifier.weight(1f))
          TextButton(
            onClick = {
              context.startActivity(
                Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                  .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
              )
            }
          ) {
            Text(stringResource(R.string.open_notification_settings))
          }
          TextButton(onClick = onDismissBanner) { Text(stringResource(R.string.dismiss)) }
        }
      state.installMessage?.let {
        Text(
          installStatus(it),
          Modifier.fillMaxWidth()
            .background(MaterialTheme.colorScheme.secondaryContainer)
            .padding(10.dp),
        )
      }
      when (page) {
        "settings" -> SettingsScreen(state, onAuto, onWifi, onInterval, language, onLanguage)
        "about" -> AboutScreen(onLicense = { showLicense = true })
        else -> HomeScreen(state, onRefresh, onAction, expanded, onExpand = { expanded = it })
      }
    }
  }
  if (showLicense)
    AlertDialog(
      onDismissRequest = { showLicense = false },
      title = { Text(stringResource(R.string.license_dialog)) },
      text = {
        Column {
          Text(stringResource(R.string.licenses_apache))
          TextButton(
            onClick = {
              context.startActivity(
                Intent(Intent.ACTION_VIEW, Uri.parse("https://www.apache.org/licenses/LICENSE-2.0"))
              )
            }
          ) {
            Text(stringResource(R.string.license_link))
          }
        }
      },
      confirmButton = {
        TextButton(onClick = { showLicense = false }) { Text(stringResource(R.string.cancel)) }
      },
    )
}

@Composable
fun HomeScreen(
  state: HubUiState,
  onRefresh: () -> Unit,
  onAction: (AppEntry, String) -> Unit,
  expanded: String = "",
  onExpand: (String) -> Unit = {},
) {
  val context = LocalContext.current
  val cols = if (LocalConfiguration.current.screenWidthDp >= 840) 2 else 1
  val isTv =
    (LocalConfiguration.current.uiMode and Configuration.UI_MODE_TYPE_MASK) ==
      Configuration.UI_MODE_TYPE_TELEVISION
  LazyVerticalGrid(
    columns = GridCells.Fixed(cols),
    contentPadding = PaddingValues(16.dp),
    modifier = Modifier.fillMaxSize(),
    horizontalArrangement = Arrangement.spacedBy(12.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    itemsIndexed(state.apps, key = { _, it -> it.entry.id }) { index, app ->
      val requester = remember { FocusRequester() }
      LaunchedEffect(isTv, index) {
        if (isTv && index == 0) runCatching { requester.requestFocus() }
      }
      var focused by remember { mutableStateOf(false) }
      val action =
        UpdateDecision.decide(
          app.installedVersion,
          app.release?.tag.orEmpty(),
          !app.signatureMismatch,
        )
      val label =
        when (app.entry.id) {
          "mi5g-tv" -> R.string.app_tv_name
          "mi5g-dl" -> R.string.app_dl_name
          "mi5g-check" -> R.string.app_check_name
          "masarifi" -> R.string.app_masarifi_name
          else -> R.string.app_mawaqiti_name
        }
      val desc =
        when (app.entry.id) {
          "mi5g-tv" -> R.string.app_tv_desc
          "mi5g-dl" -> R.string.app_dl_desc
          "mi5g-check" -> R.string.app_check_desc
          "masarifi" -> R.string.app_masarifi_desc
          else -> R.string.app_mawaqiti_desc
        }
      Card(
        modifier =
          Modifier.fillMaxWidth()
            .focusRequester(requester)
            .onFocusChanged { focused = it.isFocused }
            .graphicsLayer {
              val scale = if (focused) 1.025f else 1f
              scaleX = scale
              scaleY = scale
            }
            .focusable(),
        shape = RoundedCornerShape(16.dp),
        border =
          BorderStroke(
            if (focused) 2.dp else 0.dp,
            if (focused) MaterialTheme.colorScheme.primary else Color.Transparent,
          ),
      ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(stringResource(label), style = MaterialTheme.typography.titleLarge)
          Text(stringResource(desc))
          Text(
            app.installedVersion?.let { stringResource(R.string.installed, it) }
              ?: stringResource(R.string.not_installed)
          )
          Text(
            app.release?.let { stringResource(R.string.latest, it.tag) }
              ?: stringResource(R.string.latest_unknown)
          )
          val statusLabel =
            when {
              app.signatureMismatch -> stringResource(R.string.signature_warning)
              app.error != null -> errorText(app.error)
              app.installedVersion == null -> stringResource(R.string.status_install)
              app.release != null &&
                VersionComparator.compare(app.installedVersion, app.release.tag) < 0 ->
                stringResource(R.string.status_update_available)
              app.release != null -> stringResource(R.string.status_ready)
              else -> ""
            }
          if (statusLabel.isNotEmpty())
            Surface(
              shape = RoundedCornerShape(50),
              color =
                if (app.error != null || app.signatureMismatch)
                  MaterialTheme.colorScheme.errorContainer
                else MaterialTheme.colorScheme.secondaryContainer,
            ) {
              Text(
                statusLabel,
                Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                color =
                  if (app.error != null || app.signatureMismatch)
                    MaterialTheme.colorScheme.onErrorContainer
                  else MaterialTheme.colorScheme.onSecondaryContainer,
              )
            }
          if (app.busy) {
            if (app.progress == null) LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            else
              LinearProgressIndicator(
                progress = { app.progress / 100f },
                modifier = Modifier.fillMaxWidth(),
              )
            Text(
              if (app.progress == null || app.progress >= 100) stringResource(R.string.verifying)
              else stringResource(R.string.downloading_pct, app.progress),
              style = MaterialTheme.typography.bodySmall,
            )
          }
          if (app.busy)
            TextButton(onClick = { onAction(app.entry, "cancel") }) {
              Text(stringResource(R.string.download_cancel))
            }
          Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            if (action == UpdateAction.Install || action == UpdateAction.Update)
              Button(
                onClick = {
                  onAction(app.entry, if (action == UpdateAction.Install) "install" else "update")
                },
                enabled = !app.busy && !app.signatureMismatch && app.release != null,
              ) {
                Text(
                  stringResource(
                    if (action == UpdateAction.Install) R.string.install else R.string.update
                  )
                )
              }
            if (app.installedVersion != null)
              OutlinedButton(onClick = { onAction(app.entry, "open") }) {
                Text(stringResource(R.string.open))
              }
          }
          app.release?.let { rel ->
            TextButton(onClick = { onExpand(if (expanded == app.entry.id) "" else app.entry.id) }) {
              Text(stringResource(R.string.changes))
            }
            TextButton(
              onClick = { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(rel.url))) }
            ) {
              Text(stringResource(R.string.github))
            }
            if (expanded == app.entry.id) Text(rel.body.take(1800))
          }
        }
      }
    }
  }
}

@Composable
private fun errorText(error: String?): String =
  when {
    error == null -> ""
    error == "network" -> stringResource(R.string.network_error)
    error == "no_release" -> stringResource(R.string.no_release)
    error == "no_apk" -> stringResource(R.string.no_apk)
    error == "no_compatible" -> stringResource(R.string.no_compatible)
    error.startsWith("rate_limit:") ->
      stringResource(
        R.string.rate_limit,
        error.substringAfter(':').toLongOrNull()?.let {
          java.text.DateFormat.getDateTimeInstance().format(java.util.Date(it * 1000))
        } ?: "—",
      )
    error.startsWith("http:") ->
      stringResource(R.string.http_error, error.substringAfter(':').toIntOrNull() ?: 0)
    error.contains("signature_mismatch") -> stringResource(R.string.verify_signature_failed)
    error.contains("package_mismatch") -> stringResource(R.string.verify_package_failed)
    error.contains("digest_mismatch") -> stringResource(R.string.verify_digest_failed)
    error.contains("incomplete_download") -> stringResource(R.string.verify_incomplete)
    error.contains("size_mismatch") -> stringResource(R.string.verify_size_failed)
    else -> stringResource(R.string.download_error)
  }

@Composable
fun SettingsScreen(
  state: HubUiState,
  onAuto: (Boolean) -> Unit,
  onWifi: (Boolean) -> Unit,
  onInterval: (Int) -> Unit,
  language: String = AppLanguage.DEFAULT,
  onLanguage: (String) -> Unit = {},
) {
  Column(
    Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Text(stringResource(R.string.settings), style = MaterialTheme.typography.headlineMedium)
    Row(verticalAlignment = Alignment.CenterVertically) {
      Text(stringResource(R.string.auto_check), Modifier.weight(1f))
      Switch(state.automatic, onAuto)
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
      Text(stringResource(R.string.wifi_only), Modifier.weight(1f))
      Switch(state.wifiOnly, onWifi)
    }
    Text(stringResource(R.string.interval, state.intervalHours))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      listOf(6, 12, 24, 48).forEach {
        FilterChip(
          selected = state.intervalHours == it,
          onClick = { onInterval(it) },
          label = { Text(stringResource(R.string.interval_choice, it)) },
        )
      }
    }
    Text(stringResource(R.string.language))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      listOf(
          "ar" to R.string.language_ar,
          "en" to R.string.language_en,
          "system" to R.string.language_system,
        )
        .forEach { (code, label) ->
          FilterChip(
            selected = language == code,
            onClick = { onLanguage(code) },
            label = { Text(stringResource(label)) },
          )
        }
    }
    Text(stringResource(R.string.settings_note))
  }
}

@Composable
fun AboutScreen(onLicense: () -> Unit = {}) {
  val context = LocalContext.current
  Column(
    Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Text(stringResource(R.string.about), style = MaterialTheme.typography.headlineMedium)
    Text(stringResource(R.string.about_version_fmt, com.midroid.hub.BuildConfig.VERSION_NAME))
    Text(stringResource(R.string.privacy_note))
    TextButton(
      onClick = {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://x.com/midroid5G")))
      }
    ) {
      Text(stringResource(R.string.x_account))
    }
    TextButton(
      onClick = {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://paypal.me/Midroid5G")))
      }
    ) {
      Text(stringResource(R.string.paypal_label))
    }
    Text(stringResource(R.string.self_update_note))
    TextButton(onClick = onLicense) { Text(stringResource(R.string.licenses)) }
  }
}

@Composable
private fun installStatus(status: String): String =
  when (status) {
    "pending" -> stringResource(R.string.install_pending)
    "success" -> stringResource(R.string.install_success)
    "aborted" -> stringResource(R.string.install_aborted)
    "blocked" -> stringResource(R.string.install_blocked)
    "conflict" -> stringResource(R.string.install_conflict)
    "incompatible" -> stringResource(R.string.install_incompatible)
    "invalid" -> stringResource(R.string.install_invalid)
    "storage" -> stringResource(R.string.install_storage)
    else -> stringResource(R.string.install_failed, status.substringAfter(":", ""))
  }
