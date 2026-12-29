package com.midroid.hub.ui

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.focus.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.toBitmap
import com.midroid.hub.R
import com.midroid.hub.worker.HubNotifier
import com.midroid.hub.data.*

private val ManagerBg = Color(0xFF121417)
private val ManagerSurface = Color(0xFF1C1F24)
internal val ManagerCard = Color(0xFF23272E)
internal val ManagerTeal = Color(0xFF70D7B4)
private val ManagerBlue = Color(0xFF4C8DFF)
private val ManagerGreen = Color(0xFF3DDC84)
private val ManagerAmber = Color(0xFFF9A825)
private val ManagerAmberBg = Color(0xFF3A2E12)
private val ManagerRed = Color(0xFFFF6B6B)
internal val ManagerMuted = Color(0xFF9AA3AF)

private fun managerDarkScheme() =
  darkColorScheme(
    primary = ManagerTeal,
    onPrimary = Color(0xFF00382A),
    secondary = ManagerBlue,
    onSecondary = Color.White,
    tertiary = ManagerAmber,
    background = ManagerBg,
    surface = ManagerSurface,
    surfaceVariant = ManagerCard,
    onBackground = Color(0xFFE8EAED),
    onSurface = Color(0xFFE8EAED),
    onSurfaceVariant = ManagerMuted,
    error = ManagerRed,
    errorContainer = Color(0xFF4A1C1C),
    onErrorContainer = Color(0xFFFFDAD6),
    secondaryContainer = ManagerAmberBg,
    onSecondaryContainer = ManagerAmber,
  )

class MainActivity : ComponentActivity() {
  private lateinit var controller: HubController
  private val prefs by lazy { getPreferences(0) }
  private var pendingInstall: AppEntry? = null
  private var pendingUpdateAll = false
  private var permissionDialog by mutableStateOf<AppEntry?>(null)
  private var packageReceiverRegistered = false

  private val notificationPrompt =
    registerForActivityResult(ActivityResultContracts.RequestPermission()) {
      updateNotificationState()
    }

  private val unknownSources =
    registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
      val entry = pendingInstall
      val all = pendingUpdateAll
      pendingInstall = null
      pendingUpdateAll = false
      permissionDialog = null
      if (packageManager.canRequestPackageInstalls()) {
        if (all) controller.updateAll() else entry?.let { controller.action(it, "install") }
      }
    }

  /** Refreshes cards when any app is installed, replaced or removed (e.g. after «إزالة»). */
  private val packageReceiver =
    object : BroadcastReceiver() {
      override fun onReceive(context: Context, intent: Intent) {
        controller.refreshInstalled()
      }
    }

  override fun attachBaseContext(newBase: android.content.Context) {
    super.attachBaseContext(AppLanguage.wrap(newBase))
  }

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    controller = (application as HubApplication).controller
    if (Build.VERSION.SDK_INT >= 33 && !prefs.getBoolean(PROMPTED, false)) {
      prefs.edit().putBoolean(PROMPTED, true).apply()
      notificationPrompt.launch(Manifest.permission.POST_NOTIFICATIONS)
    }
    setContent {
      val state by controller.state.collectAsState()
      MaterialTheme(colorScheme = managerDarkScheme()) {
        Surface(color = MaterialTheme.colorScheme.background) {
          HubScreen(
            state,
            controller::refresh,
            { entry, action ->
              when (action) {
                "uninstall" ->
                  if (!uninstall(this@MainActivity, entry)) toast(R.string.uninstall_failed)
                "open",
                "favorite",
                "cancel" -> controller.action(entry, action)
                else -> {
                  if (!packageManager.canRequestPackageInstalls()) {
                    pendingInstall = entry
                    pendingUpdateAll = false
                    permissionDialog = entry
                  } else controller.action(entry, action)
                }
              }
            },
            controller::setAuto,
            controller::setWifi,
            controller::setInterval,
            onDismissBanner = {
              prefs.edit().putBoolean(BANNER_DISMISSED, true).apply()
              updateNotificationState()
            },
            language = AppLanguage.get(this@MainActivity),
            onLanguage = { lang ->
              if (lang != AppLanguage.get(this@MainActivity)) {
                AppLanguage.set(this@MainActivity, lang)
                recreate()
              }
            },
            onUpdateAll = {
              if (!packageManager.canRequestPackageInstalls()) {
                val first = state.apps.firstOrNull { needsInstallOrUpdate(it) }?.entry
                if (first != null) {
                  pendingInstall = first
                  pendingUpdateAll = true
                  permissionDialog = first
                }
              } else controller.updateAll()
            },
            onNotifications = ::onNotificationsTapped,
            onTestNotification = {
              if (HubNotifier(this@MainActivity).test()) toast(R.string.test_notification_sent)
              else onNotificationsTapped()
            },
            onDismissMessage = controller::clearInstallMessage,
          ) { entry ->
            pendingInstall = entry
            openUnknownSources()
          }
        }
      }
      if (permissionDialog != null)
        AlertDialog(
          onDismissRequest = { permissionDialog = null },
          title = { Text(stringResource(R.string.install_permission_title)) },
          text = { Text(stringResource(R.string.install_permission_text)) },
          confirmButton = {
            TextButton(onClick = ::openUnknownSources) {
              Text(stringResource(R.string.continue_action))
            }
          },
          dismissButton = {
            TextButton(
              onClick = {
                permissionDialog = null
                pendingInstall = null
                pendingUpdateAll = false
              }
            ) {
              Text(stringResource(R.string.cancel))
            }
          },
        )
    }
  }

  private fun openUnknownSources() {
    try {
      unknownSources.launch(
        Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:$packageName"))
      )
    } catch (_: ActivityNotFoundException) {
      permissionDialog = null
      toast(R.string.link_failed)
    }
  }

  /** Settings row / banner: request the runtime permission or open the system page. */
  private fun onNotificationsTapped() {
    val granted =
      Build.VERSION.SDK_INT < 33 ||
        ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) ==
          PackageManager.PERMISSION_GRANTED
    if (
      !granted &&
        (!prefs.getBoolean(PROMPTED, false) ||
          shouldShowRequestPermissionRationale(Manifest.permission.POST_NOTIFICATIONS))
    ) {
      prefs.edit().putBoolean(PROMPTED, true).apply()
      notificationPrompt.launch(Manifest.permission.POST_NOTIFICATIONS)
      return
    }
    openNotificationSettings()
  }

  private fun openNotificationSettings() {
    val candidates =
      listOf(
        Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
          .putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
          .putExtra("app_package", packageName)
          .putExtra("app_uid", applicationInfo.uid),
        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$packageName")),
      )
    for (intent in candidates) {
      try {
        startActivity(intent)
        return
      } catch (_: ActivityNotFoundException) {
      } catch (_: SecurityException) {
      }
    }
    toast(R.string.link_failed)
  }

  private fun updateNotificationState() {
    val allowed = HubNotifier.allowed(this)
    if (allowed) prefs.edit().putBoolean(BANNER_DISMISSED, false).apply()
    controller.setNotificationsAllowed(allowed, prefs.getBoolean(BANNER_DISMISSED, false))
  }

  private fun toast(res: Int) = Toast.makeText(this, res, Toast.LENGTH_SHORT).show()

  override fun onStart() {
    super.onStart()
    if (!packageReceiverRegistered) {
      val filter =
        IntentFilter().apply {
          addAction(Intent.ACTION_PACKAGE_ADDED)
          addAction(Intent.ACTION_PACKAGE_REMOVED)
          addAction(Intent.ACTION_PACKAGE_REPLACED)
          addAction(Intent.ACTION_PACKAGE_FULLY_REMOVED)
          addDataScheme("package")
        }
      ContextCompat.registerReceiver(this, packageReceiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED)
      packageReceiverRegistered = true
    }
  }

  override fun onStop() {
    if (packageReceiverRegistered) {
      runCatching { unregisterReceiver(packageReceiver) }
      packageReceiverRegistered = false
    }
    super.onStop()
  }

  override fun onResume() {
    super.onResume()
    if (::controller.isInitialized) {
      updateNotificationState()
      controller.refreshInstalled()
      controller.refresh()
    }
  }

  private companion object {
    const val PROMPTED = "notification_prompted"
    const val BANNER_DISMISSED = "notification_banner_dismissed"
  }
}

/** Only https links with a host may leave the app; release data is external input. */
internal fun isSafeHttpsUrl(url: String): Boolean =
  runCatching {
      val uri = java.net.URI(url.trim())
      uri.scheme.equals("https", ignoreCase = true) && !uri.host.isNullOrBlank()
    }
    .getOrDefault(false)

/** Opens a link in a browser without crashing when no browser is available. */
internal fun openUrl(context: Context, url: String) {
  if (!isSafeHttpsUrl(url)) {
    Toast.makeText(context, R.string.link_failed, Toast.LENGTH_SHORT).show()
    return
  }
  try {
    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url.trim())))
  } catch (_: ActivityNotFoundException) {
    Toast.makeText(context, R.string.link_failed, Toast.LENGTH_SHORT).show()
  }
}

private fun needsInstallOrUpdate(app: AppUi): Boolean {
  if (app.signatureMismatch || app.release == null) return false
  return UpdateDecision.decide(app.installedVersion, app.release.tag, true) in
    setOf(UpdateAction.Install, UpdateAction.Update)
}

enum class AppFilter {
  All,
  Updates,
  Installed,
  NotInstalled,
  Favorites,
}

enum class AppSort {
  Name,
  Status,
  Date,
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
  onUpdateAll: () -> Unit = {},
  onNotifications: () -> Unit = {},
  onTestNotification: () -> Unit = {},
  onDismissMessage: () -> Unit = {},
  onInstallSettings: (AppEntry) -> Unit,
) {
  val context = LocalContext.current
  var page by remember(state.screen) { mutableStateOf(state.screen) }
  var expanded by remember { mutableStateOf("") }
  var showLicense by remember { mutableStateOf(false) }
  var searchOpen by remember { mutableStateOf(false) }
  var query by remember { mutableStateOf("") }
  var filter by remember { mutableStateOf(AppFilter.All) }
  var sort by remember { mutableStateOf(AppSort.Name) }
  var filterMenu by remember { mutableStateOf(false) }
  var detailId by remember { mutableStateOf<String?>(null) }
  var storeTab by remember { mutableStateOf(StoreTab.ForYou) }
  var storeDest by remember { mutableStateOf(StoreDest.Apps) }
  var storeCategory by remember { mutableStateOf(StoreCategory.All) }
  var bottomBarVisible by remember { mutableStateOf(true) }
  var storeMenuOpen by remember { mutableStateOf(false) }
  val hideOnScroll = remember {
    object : NestedScrollConnection {
      override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
        bottomBarVisible = bottomBarTargetVisible(bottomBarVisible, available.y)
        return Offset.Zero
      }
    }
  }
  val detailApp = detailId?.let { id -> state.apps.firstOrNull { it.entry.id == id } }
  // Opening Manager itself would relaunch the already-running singleTop activity
  // and visibly do nothing, so its Open button returns to the store home instead.
  val handleAction: (AppEntry, String) -> Unit = { entry, action ->
    if (action == "open" && entry.packageName == context.packageName) {
      detailId = null
      page = "home"
      searchOpen = false
      query = ""
      filter = AppFilter.All
      storeDest = StoreDest.Apps
      storeTab = StoreTab.ForYou
      storeCategory = StoreCategory.All
    } else onAction(entry, action)
  }

  // System Back closes the details page first, then returns to the home list (and closes search).
  BackHandler(enabled = detailApp != null || page != "home" || searchOpen) {
    if (detailApp != null) detailId = null
    else if (page != "home") page = "home"
    else {
      searchOpen = false
      query = ""
    }
  }

  Scaffold(
    containerColor = MaterialTheme.colorScheme.background,
    bottomBar = {
      AnimatedVisibility(
        visible = bottomBarVisible && page == "home" && detailApp == null,
        enter = slideInVertically { it },
        exit = slideOutVertically { it },
      ) {
        StoreBottomBar(
          selected = storeDest,
          updateCount = state.apps.count { needsInstallOrUpdate(it) },
          onSelect = { dest ->
            storeDest = dest
            when (dest) {
              StoreDest.Apps -> { filter = AppFilter.All; storeCategory = StoreCategory.All; storeTab = StoreTab.ForYou }
              StoreDest.Entertainment -> { filter = AppFilter.All; storeCategory = StoreCategory.Entertainment }
              StoreDest.Updates -> filter = AppFilter.Updates
            }
          },
        )
      }
    },
    floatingActionButton = {
      if (page == "home" && detailApp == null && !searchOpen)
        FloatingActionButton(onClick = { searchOpen = true }) {
          Icon(Icons.Default.Search, stringResource(R.string.search))
        }
    },
    topBar = {
      // Fixed opaque header sized to its content: the two-line title used to
      // overflow the default TopAppBar height and clip over the list.
      Surface(color = MaterialTheme.colorScheme.surface, shadowElevation = 4.dp) {
        Row(
          Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 4.dp, vertical = 6.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          if (detailApp != null)
            IconButton(onClick = { detailId = null }) {
              Icon(Icons.AutoMirrored.Filled.ArrowBack, null)
            }
          else if (page != "home")
            IconButton(onClick = { page = "home" }) {
              Icon(Icons.AutoMirrored.Filled.ArrowBack, null)
            }
          else if (searchOpen)
            IconButton(
              onClick = {
                searchOpen = false
                query = ""
              }
            ) {
              Icon(Icons.Default.Close, stringResource(R.string.cancel))
            }
          Box(Modifier.weight(1f).padding(horizontal = 8.dp)) {
            when {
              detailApp != null ->
                Text(
                  displayAppName(detailApp.entry.name),
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                  style = MaterialTheme.typography.titleLarge,
                )
              page != "home" ->
                Text(
                  when (page) {
                    "settings" -> stringResource(R.string.settings)
                    "about" -> stringResource(R.string.about)
                    else -> stringResource(R.string.app_name)
                  },
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                  style = MaterialTheme.typography.titleLarge,
                )
              searchOpen ->
                TextField(
                  value = query,
                  onValueChange = { query = it },
                  singleLine = true,
                  placeholder = { Text(stringResource(R.string.search_hint), maxLines = 1, overflow = TextOverflow.Ellipsis) },
                  colors =
                    TextFieldDefaults.colors(
                      focusedContainerColor = Color.Transparent,
                      unfocusedContainerColor = Color.Transparent,
                      disabledContainerColor = Color.Transparent,
                      focusedIndicatorColor = Color.Transparent,
                      unfocusedIndicatorColor = Color.Transparent,
                    ),
                  modifier = Modifier.fillMaxWidth(),
                )
              else ->
                Column {
                  Text(
                    stringResource(R.string.app_name),
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.titleLarge,
                  )
                  Text(
                    stringResource(R.string.app_subtitle),
                    style = MaterialTheme.typography.labelMedium,
                    color = ManagerMuted,
                    maxLines = 1,
                  )
                }
            }
          }
          if (page == "home" && detailApp == null && !searchOpen) {
            IconButton(onClick = { storeMenuOpen = true }) {
              Icon(Icons.AutoMirrored.Filled.List, stringResource(R.string.store_menu_title))
            }
            Box {
              IconButton(onClick = { filterMenu = true }) {
                Icon(Icons.Default.MoreVert, stringResource(R.string.filter))
              }
              DropdownMenu(expanded = filterMenu, onDismissRequest = { filterMenu = false }) {
                DropdownMenuItem(
                  text = { Text(stringResource(R.string.filter), fontWeight = FontWeight.Bold) },
                  onClick = {},
                  enabled = false,
                )
                AppFilter.entries.forEach { f ->
                  DropdownMenuItem(
                    text = { Text(filterLabel(f)) },
                    onClick = {
                      filter = f
                      filterMenu = false
                    },
                  )
                }
                HorizontalDivider()
                DropdownMenuItem(
                  text = { Text(stringResource(R.string.sort), fontWeight = FontWeight.Bold) },
                  onClick = {},
                  enabled = false,
                )
                AppSort.entries.forEach { s ->
                  DropdownMenuItem(
                    text = { Text(sortLabel(s)) },
                    onClick = {
                      sort = s
                      filterMenu = false
                    },
                  )
                }
              }
            }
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
        }
      }
    },
  ) { pad ->
    Column(Modifier.padding(pad).fillMaxSize().nestedScroll(hideOnScroll)) {
      if (state.notificationBanner)
        Row(
          Modifier.fillMaxWidth()
            .background(MaterialTheme.colorScheme.secondaryContainer)
            .padding(8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(stringResource(R.string.notifications_off), Modifier.weight(1f))
          TextButton(onClick = onNotifications) {
            Text(stringResource(R.string.open_notification_settings))
          }
          TextButton(onClick = onDismissBanner) { Text(stringResource(R.string.dismiss)) }
        }
      state.installMessage?.let {
        Text(
          installStatus(it),
          Modifier.fillMaxWidth()
            .clickable(onClick = onDismissMessage)
            .background(MaterialTheme.colorScheme.secondaryContainer)
            .padding(10.dp),
        )
      }
      if (detailApp != null) AppDetailsScreen(detailApp, handleAction)
      else when (page) {
        "settings" ->
          SettingsScreen(
            state,
            onAuto,
            onWifi,
            onInterval,
            language,
            onLanguage,
            onNotifications = onNotifications,
            onTestNotification = onTestNotification,
          )
        "about" -> AboutScreen(onLicense = { showLicense = true })
        else -> {
          if (!searchOpen)
            StoreTopTabs(selected = storeTab) { tab ->
              storeTab = tab
              storeDest = StoreDest.Apps
              filter = AppFilter.All
              storeCategory =
                when (tab) {
                  StoreTab.ForYou -> StoreCategory.All
                  StoreTab.Top -> StoreCategory.Recent
                  StoreTab.Categories -> storeCategory
                }
            }
          HomeScreen(
            state,
            handleAction,
            expanded,
            onExpand = { expanded = it },
            query = query,
            filter = filter,
            sort = sort,
            onUpdateAll = onUpdateAll,
            onDetails = { detailId = it.id },
            category = storeCategory,
            onCategory = { storeCategory = it },
            tab = storeTab,
          )
        }
      }
    }
  }
  StoreMenuSheet(visible = storeMenuOpen, onDismiss = { storeMenuOpen = false }) { item ->
    when (item) {
      StoreMenuItem.Own -> { filter = AppFilter.All; storeCategory = StoreCategory.Own; storeTab = StoreTab.Categories }
      StoreMenuItem.Favorites -> { filter = AppFilter.All; storeCategory = StoreCategory.Favorites; storeTab = StoreTab.Categories }
      StoreMenuItem.Settings -> page = "settings"
      StoreMenuItem.About -> page = "about"
    }
  }
  if (showLicense)
    AlertDialog(
      onDismissRequest = { showLicense = false },
      title = { Text(stringResource(R.string.license_dialog)) },
      text = {
        Column {
          IsolatedText(R.string.licenses_apache)
          TextButton(
            onClick = {
              openUrl(context, "https://www.apache.org/licenses/LICENSE-2.0")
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
private fun filterLabel(f: AppFilter): String =
  stringResource(
    when (f) {
      AppFilter.All -> R.string.filter_all
      AppFilter.Updates -> R.string.filter_updates
      AppFilter.Installed -> R.string.filter_installed
      AppFilter.NotInstalled -> R.string.filter_not_installed
      AppFilter.Favorites -> R.string.filter_favorites
    }
  )

@Composable
private fun sortLabel(s: AppSort): String =
  stringResource(
    when (s) {
      AppSort.Name -> R.string.sort_name
      AppSort.Status -> R.string.sort_status
      AppSort.Date -> R.string.sort_date
    }
  )

@Composable
fun HomeScreen(
  state: HubUiState,
  onAction: (AppEntry, String) -> Unit,
  expanded: String = "",
  onExpand: (String) -> Unit = {},
  query: String = "",
  filter: AppFilter = AppFilter.All,
  sort: AppSort = AppSort.Name,
  onUpdateAll: () -> Unit = {},
  onDetails: (AppEntry) -> Unit = {},
  category: StoreCategory = StoreCategory.All,
  onCategory: (StoreCategory) -> Unit = {},
  tab: StoreTab = StoreTab.ForYou,
) {
  val context = LocalContext.current
  val cols = if (LocalConfiguration.current.screenWidthDp >= 840) 2 else 1
  val isTv =
    (LocalConfiguration.current.uiMode and Configuration.UI_MODE_TYPE_MASK) ==
      Configuration.UI_MODE_TYPE_TELEVISION

  val updateCount = state.apps.count { needsInstallOrUpdate(it) }
  val filtered =
    remember(state.apps, query, filter, sort) {
      state.apps
        .filter { app ->
          val name = app.entry.name
          val desc = app.entry.description
          val q = query.trim()
          (q.isEmpty() ||
            name.contains(q, true) ||
            desc.contains(q, true) ||
            app.entry.id.contains(q, true)) &&
            when (filter) {
              AppFilter.All -> true
              AppFilter.Updates -> needsInstallOrUpdate(app) || app.signatureMismatch
              AppFilter.Installed -> app.installedVersion != null
              AppFilter.NotInstalled -> app.installedVersion == null
              AppFilter.Favorites -> app.favorite
            }
        }
        .sortedWith(
          compareByDescending<AppUi> { it.favorite }
            .thenBy {
              when (sort) {
                AppSort.Name -> it.entry.name.lowercase()
                AppSort.Status ->
                  when {
                    it.signatureMismatch -> "0"
                    needsInstallOrUpdate(it) -> "1"
                    it.installedVersion == null -> "2"
                    else -> "3"
                  }
                AppSort.Date -> it.release?.publishedAt.orEmpty()
              }
            }
        )
    }

  // Play-style storefront: hero + category chips + discovery shelves.
  // Searching looks across the whole catalog, grouped by section.
  Column(Modifier.fillMaxSize()) {
    if (query.isBlank()) {
      Column(
        Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        StoreHero(state.apps.size)
        if (tab != StoreTab.Categories) StoreCategoryChips(category, onCategory)
      }
    }
  LazyVerticalGrid(
    columns = GridCells.Fixed(cols),
    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
    modifier = Modifier.weight(1f),
    horizontalArrangement = Arrangement.spacedBy(10.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    if (updateCount > 0) {
      item(span = { GridItemSpan(cols) }) {
        UpdatesBanner(count = updateCount, onUpdateAll = onUpdateAll)
      }
    }
    if (query.isBlank() && tab == StoreTab.Categories) {
      item(span = { GridItemSpan(cols) }, key = "store-categories") {
        StoreCategoryList(
          selected = category,
          onSelect = onCategory,
          counts =
            mapOf(
              StoreCategory.All to state.apps.size,
              StoreCategory.Own to state.apps.count { !it.entry.featured },
              StoreCategory.Entertainment to
                state.apps.count { it.entry.featured && it.entry.category == "entertainment" },
              StoreCategory.Tools to
                state.apps.count { it.entry.featured && it.entry.category == "tools" },
              StoreCategory.Favorites to state.apps.count { it.favorite },
              StoreCategory.Recent to state.apps.count { !it.release?.publishedAt.isNullOrBlank() },
            ),
        )
      }
    }
    val sections = storeSections(filtered, category, query.isNotBlank())
    if (sections.isEmpty()) {
      item(span = { GridItemSpan(cols) }, key = "store-empty") { StoreEmptyState() }
    }
    var cardIndex = 0
    sections.forEach { section ->
      val sectionApps = section.apps
      if (query.isBlank() && tab == StoreTab.ForYou && category == StoreCategory.All &&
          section.shelf == StoreShelf.Recent) {
        item(span = { GridItemSpan(cols) }, key = "shelf-${section.shelf}") {
          StoreIconShelf(storeShelfTitle(section.shelf), sectionApps, onDetails)
        }
        return@forEach
      }
      item(span = { GridItemSpan(cols) }, key = "shelf-${section.shelf}") {
        Text(
          storeShelfTitle(section.shelf),
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
          color = ManagerTeal,
          modifier = Modifier.padding(top = 6.dp),
        )
      }
      if (query.isBlank() && tab == StoreTab.Top) {
        item(span = { GridItemSpan(cols) }, key = "ordered-${section.shelf}") {
          StoreOrderedList(sectionApps, onDetails)
        }
        return@forEach
      }
      itemsIndexed(sectionApps, key = { _, it -> "${section.shelf}-${it.entry.id}" }) { _, app ->
        val index = cardIndex++
        val requester = remember { FocusRequester() }
        LaunchedEffect(isTv, index) {
          if (isTv && index == 0) runCatching { requester.requestFocus() }
        }
        ManagerAppCard(
          app = app,
          expanded = expanded == app.entry.id,
          guideExpanded = expanded == "guide:" + app.entry.id,
          onExpand = { onExpand(if (expanded == app.entry.id) "" else app.entry.id) },
          onGuideExpand = {
            onExpand(if (expanded == "guide:" + app.entry.id) "" else "guide:" + app.entry.id)
          },
          onAction = onAction,
          focusRequester = requester,
          onDetails = { onDetails(app.entry) },
        )
      }
    }
    if (query.isBlank() && category == StoreCategory.All) {
      item(span = { GridItemSpan(cols) }, key = "computer-apps") { ComputerAppsSection() }
    }
    if (query.isBlank() && category in setOf(StoreCategory.All, StoreCategory.Entertainment)) {
      item(span = { GridItemSpan(cols) }, key = "downloader-codes") { DownloaderCodes() }
    }
  }
  }
}

private data class DownloaderCode(val name: String, val code: String, val noteAr: String, val noteEn: String)

// Codes verified 2026-12-18: each resolves to the developer's official source.
private val downloaderCodes =
  listOf(
    DownloaderCode("Stremio Origin TV", "2557412", "نسخة التلفاز من مشروع Stremio Origin", "TV build from the Stremio Origin project"),
    DownloaderCode("Stream Goat TV", "4564305", "نسخة التلفاز من موقع المطوّر", "TV build from the developer's site"),
    DownloaderCode("Stream Goat", "2193283", "النسخة الشاملة من المطوّر", "Universal build from the developer"),
    DownloaderCode("Nuvio TV 32-bit", "2525208", "إصدارات NuvioMedia الرسمية على GitHub", "Official NuvioMedia releases on GitHub"),
    DownloaderCode("Nuvio TV 64-bit", "5693044", "إصدارات NuvioMedia الرسمية على GitHub", "Official NuvioMedia releases on GitHub"),
    DownloaderCode("SmartTube", "28544", "إصدار stable الرسمي على GitHub", "Official stable release on GitHub"),
    DownloaderCode("Kodi", "35625", "صفحة التنزيل الرسمية kodi.tv", "Official kodi.tv download page"),
    DownloaderCode("VLC", "837521", "نسخة ثابتة 3.5.4، قديمة نسبيًا", "Pinned 3.5.4 build, relatively old"),
    DownloaderCode("Projectivy Launcher", "1198422", "نسخة ثابتة 4.71 من مستودع المطوّر", "Pinned 4.71 build from the developer's repo"),
    DownloaderCode("TiviMate", "272483", "الملف الرسمي من tivimate.com", "Official file from tivimate.com"),
  )

@Composable
private fun DownloaderCodes() {
  val context = LocalContext.current
  val clipboard = LocalClipboardManager.current
  val arabic = LocalConfiguration.current.locales[0].language == "ar"
  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    Text(
      stringResource(R.string.downloader_codes),
      style = MaterialTheme.typography.titleMedium,
      fontWeight = FontWeight.Bold,
      color = ManagerTeal,
      modifier = Modifier.padding(top = 10.dp),
    )
    Text(
      stringResource(R.string.downloader_instructions),
      style = MaterialTheme.typography.bodySmall,
      color = ManagerMuted,
    )
    downloaderCodes.forEach { item ->
      Surface(
        shape = RoundedCornerShape(14.dp),
        color = ManagerCard,
        modifier =
          Modifier.fillMaxWidth().clickable {
            clipboard.setText(AnnotatedString(item.code))
            Toast.makeText(context, R.string.code_copied, Toast.LENGTH_SHORT).show()
          },
      ) {
        Row(
          Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Column(Modifier.weight(1f)) {
            Text(item.name, fontWeight = FontWeight.SemiBold)
            Text(
              if (arabic) item.noteAr else item.noteEn,
              style = MaterialTheme.typography.bodySmall,
              color = ManagerMuted,
            )
          }
          Text(
            item.code,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = ManagerTeal,
          )
        }
      }
    }
  }
}

@Composable
private fun UpdatesBanner(count: Int, onUpdateAll: () -> Unit) {
  Surface(
    shape = RoundedCornerShape(14.dp),
    color = ManagerAmberBg,
    border = BorderStroke(1.dp, ManagerAmber.copy(alpha = 0.45f)),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Column(Modifier.weight(1f)) {
        Text(
          stringResource(R.string.updates_banner, count),
          color = ManagerAmber,
          fontWeight = FontWeight.SemiBold,
        )
        Text(
          stringResource(R.string.updates_banner_hint),
          color = ManagerMuted,
          style = MaterialTheme.typography.bodySmall,
        )
      }
      Button(
        onClick = onUpdateAll,
        colors =
          ButtonDefaults.buttonColors(containerColor = ManagerAmber, contentColor = Color.Black),
      ) {
        Text(stringResource(R.string.update_all))
      }
    }
  }
}

internal fun appPlaceholderIcon(id: String): Int =
  when (id) {
    "mi5g-manager" -> R.drawable.ic_app_generic
    "mi5g-tv" -> R.drawable.ic_app_tv
    "mi5g-dl" -> R.drawable.ic_app_dl
    "masarifi" -> R.drawable.ic_app_masarifi
    "mawaqiti" -> R.drawable.ic_app_mawaqiti
    "books-world" -> R.drawable.ic_app_books
    "mi5g-debloat" -> R.drawable.ic_app_debloat
    "bitchord-mi5g" -> R.drawable.ic_app_bitchord
    "smarttube" -> R.drawable.ic_app_smarttube
    "nuvio-mobile" -> R.drawable.ic_app_nuvio_mobile
    "nuvio-tv" -> R.drawable.ic_app_nuvio_tv
    "stremio" -> R.drawable.ic_app_stremio
    "cloudstream" -> R.drawable.ic_app_cloudstream
    "stremio-origin" -> R.drawable.ic_app_stremio_origin
    "stream-goat" -> R.drawable.ic_app_stream_goat
    "localsend" -> R.drawable.ic_app_localsend
    "aegis" -> R.drawable.ic_app_aegis
    "keepassdx" -> R.drawable.ic_app_keepassdx
    "breezy-weather" -> R.drawable.ic_app_breezy
    "heliboard" -> R.drawable.ic_app_heliboard
    "hail" -> R.drawable.ic_app_hail
    "shizuku" -> R.drawable.ic_app_shizuku
    "euthopiar" -> R.drawable.ic_app_euthopiar
    "euthopiar-tv" -> R.drawable.ic_app_euthopiar_tv
    "lumora" -> R.drawable.ic_app_lumora
    "meetube-tv" -> R.drawable.ic_app_meetube_tv
    "aurora-store" -> R.drawable.ic_app_aurora_store
    "orion-store" -> R.drawable.ic_app_orion_store
    "morphe" -> R.drawable.ic_app_morphe
    "openshelf" -> R.drawable.ic_app_openshelf
    "maglev" -> R.drawable.ic_app_maglev
    "artcraft-launcher" -> R.drawable.ic_app_artcraft_launcher
    else -> R.drawable.ic_app_generic
  }

/** Small pill marking cards that only run on Android TV. */
@Composable
private fun TvOnlyBadge(modifier: Modifier = Modifier) {
  Surface(
    shape = RoundedCornerShape(50),
    color = ManagerTeal.copy(alpha = 0.15f),
    modifier = modifier,
  ) {
    Text(
      stringResource(R.string.tv_only_badge),
      Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
      style = MaterialTheme.typography.labelSmall,
      fontWeight = FontWeight.SemiBold,
      color = ManagerTeal,
    )
  }
}

@Composable
private fun ManagerAppCard(
  app: AppUi,
  expanded: Boolean,
  guideExpanded: Boolean = false,
  onExpand: () -> Unit,
  onGuideExpand: () -> Unit = {},
  onAction: (AppEntry, String) -> Unit,
  focusRequester: FocusRequester,
  onDetails: () -> Unit = {},
) {
  val context = LocalContext.current
  var focused by remember { mutableStateOf(false) }
  val action =
    UpdateDecision.decide(app.installedVersion, app.release?.tag.orEmpty(), !app.signatureMismatch)
  // Every catalog id needs its own branch here; the else fallbacks use the
  // entry's own catalog data so a future app never shows as another app.
  val label =
    when (app.entry.id) {
      "mi5g-manager" -> stringResource(R.string.app_manager_name)
      "mi5g-tv" -> stringResource(R.string.app_tv_name)
      "mi5g-dl" -> stringResource(R.string.app_dl_name)
      "masarifi" -> stringResource(R.string.app_masarifi_name)
      "mawaqiti" -> stringResource(R.string.app_mawaqiti_name)
      "books-world" -> stringResource(R.string.app_books_name)
      "mi5g-debloat" -> stringResource(R.string.app_debloat_name)
      "bitchord-mi5g" -> stringResource(R.string.app_bitchord_name)
      "smarttube" -> stringResource(R.string.app_smarttube_name)
      "nuvio-mobile" -> stringResource(R.string.app_nuvio_mobile_name)
      "nuvio-tv" -> stringResource(R.string.app_nuvio_tv_name)
      "stremio" -> stringResource(R.string.app_stremio_name)
      "cloudstream" -> stringResource(R.string.app_cloudstream_name)
      "stremio-origin" -> stringResource(R.string.app_stremio_origin_name)
      "stream-goat" -> stringResource(R.string.app_stream_goat_name)
      "localsend" -> stringResource(R.string.app_localsend_name)
      "aegis" -> stringResource(R.string.app_aegis_name)
      "keepassdx" -> stringResource(R.string.app_keepassdx_name)
      "breezy-weather" -> stringResource(R.string.app_breezy_name)
      "heliboard" -> stringResource(R.string.app_heliboard_name)
      "hail" -> stringResource(R.string.app_hail_name)
      "shizuku" -> stringResource(R.string.app_shizuku_name)
      else -> app.entry.name
    }
  val desc =
    when (app.entry.id) {
      "mi5g-manager" -> stringResource(R.string.app_manager_desc)
      "mi5g-tv" -> stringResource(R.string.app_tv_desc)
      "mi5g-dl" -> stringResource(R.string.app_dl_desc)
      "masarifi" -> stringResource(R.string.app_masarifi_desc)
      "mawaqiti" -> stringResource(R.string.app_mawaqiti_desc)
      "books-world" -> stringResource(R.string.app_books_desc)
      "mi5g-debloat" -> stringResource(R.string.app_debloat_desc)
      "bitchord-mi5g" -> stringResource(R.string.app_bitchord_desc)
      "smarttube" -> stringResource(R.string.app_smarttube_desc)
      "nuvio-mobile" -> stringResource(R.string.app_nuvio_mobile_desc)
      "nuvio-tv" -> stringResource(R.string.app_nuvio_tv_desc)
      "stremio" -> stringResource(R.string.app_stremio_desc)
      "cloudstream" -> stringResource(R.string.app_cloudstream_desc)
      "stremio-origin" -> stringResource(R.string.app_stremio_origin_desc)
      "stream-goat" -> stringResource(R.string.app_stream_goat_desc)
      "localsend" -> stringResource(R.string.app_localsend_desc)
      "aegis" -> stringResource(R.string.app_aegis_desc)
      "keepassdx" -> stringResource(R.string.app_keepassdx_desc)
      "breezy-weather" -> stringResource(R.string.app_breezy_desc)
      "heliboard" -> stringResource(R.string.app_heliboard_desc)
      "hail" -> stringResource(R.string.app_hail_desc)
      "shizuku" -> stringResource(R.string.app_shizuku_desc)
      else -> app.entry.description.substringBefore(" · ")
    }
  val ownPackage = app.entry.packageName == context.packageName
  val placeholder = appPlaceholderIcon(app.entry.id)
  val installedIcon =
    remember(app.entry.packageName, app.installedVersion) {
      runCatching {
          context.packageManager.getApplicationIcon(app.entry.packageName)
        }
        .getOrNull()
    }

  Card(
    modifier =
      Modifier.fillMaxWidth()
        .focusRequester(focusRequester)
        .onFocusChanged { focused = it.isFocused }
        .graphicsLayer {
          val scale = if (focused) 1.02f else 1f
          scaleX = scale
          scaleY = scale
        }
        .focusable(),
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = ManagerCard),
    border =
      BorderStroke(
        if (focused) 2.dp else 0.dp,
        if (focused) ManagerTeal else Color.Transparent,
      ),
  ) {
    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      Row(
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        AppIcon(installedIcon, placeholder)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(
            displayAppName(label),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.clickable(onClick = onDetails),
          )
          if (app.entry.platform == AppPlatform.Tv) TvOnlyBadge()
          Text(
            stringResource(
              R.string.version_line,
              app.installedVersion ?: stringResource(R.string.not_installed_short),
              app.release?.tag?.let(::displayVersion) ?: "—",
            ),
            style = MaterialTheme.typography.bodySmall,
            color = ManagerMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          app.release?.publishedAt?.takeIf { it.isNotBlank() }?.let { published ->
            Text(
              stringResource(R.string.updated_on, published.take(10)),
              style = MaterialTheme.typography.labelSmall,
              color = ManagerMuted,
            )
          }
          Text(
            desc,
            style = MaterialTheme.typography.bodySmall,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
          )
          if (app.entry.featured)
            Text(
              stringResource(R.string.developer_line, app.entry.developer),
              style = MaterialTheme.typography.labelSmall,
              color = ManagerMuted,
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          IconButton(onClick = { onAction(app.entry, "favorite") }) {
            Icon(
              if (app.favorite) Icons.Filled.Star else Icons.Filled.Star,
              stringResource(R.string.favorite),
              tint = if (app.favorite) ManagerAmber else ManagerMuted,
            )
          }
          if (app.installedVersion != null && app.entry.packageName != context.packageName)
            IconButton(onClick = { onAction(app.entry, "uninstall") }) {
              Icon(Icons.Default.Delete, stringResource(R.string.uninstall), tint = ManagerRed)
            }
        }
      }

      if (app.signatureMismatch) {
        Surface(shape = RoundedCornerShape(8.dp), color = MaterialTheme.colorScheme.errorContainer) {
          Text(
            stringResource(R.string.signature_warning),
            Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            color = MaterialTheme.colorScheme.onErrorContainer,
            style = MaterialTheme.typography.labelMedium,
          )
        }
      } else if (app.error != null) {
        Surface(shape = RoundedCornerShape(8.dp), color = MaterialTheme.colorScheme.errorContainer) {
          Text(
            errorText(app.error),
            Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            color = MaterialTheme.colorScheme.onErrorContainer,
            style = MaterialTheme.typography.labelMedium,
          )
        }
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
        TextButton(onClick = { onAction(app.entry, "cancel") }) {
          Text(stringResource(R.string.download_cancel))
        }
      }

      val primaryEnabled = !app.busy && !app.signatureMismatch
      if (app.entry.officialUrl != null && app.release == null) {
        // No GitHub releases (e.g. Stremio): official download page + open if installed.
        Button(
          onClick = { openUrl(context, app.entry.officialUrl) },
          modifier = Modifier.fillMaxWidth(),
          colors =
            ButtonDefaults.buttonColors(containerColor = ManagerBlue, contentColor = Color.White),
        ) {
          Text(stringResource(R.string.official_source))
        }
        if (app.installedVersion != null)
          OutlinedButton(
            onClick = { onAction(app.entry, "open") },
            modifier = Modifier.fillMaxWidth(),
          ) {
            Text(stringResource(if (ownPackage) R.string.back_home else R.string.open))
          }
      } else when (action) {
        UpdateAction.UpToDate ->
          Button(
            onClick = { onAction(app.entry, "open") },
            enabled = app.installedVersion != null,
            modifier = Modifier.fillMaxWidth(),
            colors =
              ButtonDefaults.buttonColors(
                containerColor = ManagerGreen,
                contentColor = Color.Black,
              ),
          ) {
            Text(stringResource(if (ownPackage) R.string.back_home else R.string.open))
          }
        UpdateAction.Update ->
          Button(
            onClick = { onAction(app.entry, "update") },
            enabled = primaryEnabled && app.release != null,
            modifier = Modifier.fillMaxWidth(),
            colors =
              ButtonDefaults.buttonColors(
                containerColor = ManagerBlue,
                contentColor = Color.White,
              ),
          ) {
            Text(stringResource(R.string.update))
          }
        UpdateAction.Install ->
          Button(
            onClick = { onAction(app.entry, "install") },
            enabled = primaryEnabled && app.release != null,
            modifier = Modifier.fillMaxWidth(),
            colors =
              ButtonDefaults.buttonColors(
                containerColor = ManagerBlue,
                contentColor = Color.White,
              ),
          ) {
            Text(stringResource(R.string.install))
          }
        UpdateAction.SignatureMismatch ->
          Button(
            onClick = { onAction(app.entry, "uninstall") },
            modifier = Modifier.fillMaxWidth(),
            colors =
              ButtonDefaults.buttonColors(
                containerColor = ManagerRed,
                contentColor = Color.White,
              ),
          ) {
            Text(stringResource(R.string.uninstall))
          }
      }

      app.release?.let { rel ->
        Row(
          horizontalArrangement = Arrangement.spacedBy(4.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          TextButton(onClick = onExpand) { Text(stringResource(R.string.changes)) }
          TextButton(
            onClick = { openUrl(context, rel.url) }
          ) {
            Text(stringResource(R.string.github))
          }
        }
        if (expanded) Text(stripReleaseNotes(rel.body).take(1800), style = MaterialTheme.typography.bodySmall)
      }

      if (app.entry.featured) {
        TextButton(onClick = onGuideExpand) { Text(stringResource(R.string.guide)) }
        if (guideExpanded)
          Text(
            if (LocalConfiguration.current.locales[0].language == "en") app.entry.guideEn
            else app.entry.guideAr,
            style = MaterialTheme.typography.bodySmall,
          )
      }
    }
  }
}

@Composable
internal fun AppIcon(installed: Drawable?, placeholder: Int, size: Dp = 52.dp) {
  val bitmap =
    remember(installed) {
      installed?.let { runCatching { it.toBitmap(96, 96).asImageBitmap() }.getOrNull() }
    }
  Surface(shape = RoundedCornerShape(12.dp), color = Color(0xFF2A2F38), modifier = Modifier.size(size)) {
    if (bitmap != null)
      Image(bitmap = bitmap, contentDescription = null, modifier = Modifier.fillMaxSize().padding(4.dp))
    else
      Icon(
        painter = painterResource(placeholder),
        contentDescription = null,
        tint = Color.Unspecified,
        modifier = Modifier.fillMaxSize().padding(6.dp),
      )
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
        error.substringAfter(':').toLongOrNull()?.takeIf { it > 0 }?.let {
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
  onNotifications: () -> Unit = {},
  onTestNotification: () -> Unit = {},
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
    Row(verticalAlignment = Alignment.CenterVertically) {
      Column(Modifier.weight(1f)) {
        Text(stringResource(R.string.notifications))
        Text(
          stringResource(
            if (state.notificationsAllowed) R.string.notifications_status_on
            else R.string.notifications_status_off
          ),
          style = MaterialTheme.typography.bodySmall,
          color = if (state.notificationsAllowed) ManagerGreen else ManagerRed,
        )
      }
      OutlinedButton(onClick = onNotifications) {
        Text(
          stringResource(
            if (state.notificationsAllowed) R.string.notifications_manage
            else R.string.notifications_enable
          )
        )
      }
    }
    TextButton(onClick = onTestNotification, enabled = state.notificationsAllowed) {
      Text(stringResource(R.string.test_notification))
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
    IsolatedText(R.string.privacy_note)
    TextButton(
      onClick = {
        openUrl(context, "https://x.com/midroid5G")
      }
    ) {
      Text(
        stringResource(R.string.x_account),
        style = LocalTextStyle.current.copy(textDirection = TextDirection.Ltr),
      )
    }
    TextButton(
      onClick = {
        openUrl(context, "https://paypal.me/Midroid5G")
      }
    ) {
      Text(
        stringResource(R.string.paypal_label),
        style = LocalTextStyle.current.copy(textDirection = TextDirection.Ltr),
      )
    }
    Text(stringResource(R.string.self_update_note))
    TextButton(
      onClick = onLicense,
      shape = RoundedCornerShape(12.dp),
    ) {
      IsolatedText(R.string.licenses)
    }
  }
}

/**
 * Renders each line separately and gives Latin-only lines an explicit LTR direction, so mixed
 * Arabic/RTL layouts never reorder URLs, package names or version numbers.
 */
@Composable
private fun IsolatedText(resId: Int) {
  Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
    stringResource(resId).lineSequence().filter { it.isNotEmpty() }.forEach { line ->
      val hasArabic = line.any { it in '\u0600'..'\u06FF' }
      val hasLatin = line.any { it in 'A'..'Z' || it in 'a'..'z' }
      Text(
        line,
        style =
          LocalTextStyle.current.copy(
            textDirection = if (hasLatin && !hasArabic) TextDirection.Ltr else TextDirection.Rtl
          ),
      )
    }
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

/** Full details page for one app: facts, actions, release notes and the guide. */
@Composable
internal fun AppDetailsScreen(app: AppUi, onAction: (AppEntry, String) -> Unit) {
  val context = LocalContext.current
  val entry = app.entry
  val rel = app.release
  val asset =
    remember(rel, entry.assetPattern) {
      rel?.let { AssetSelector.select(it.assets, Build.SUPPORTED_ABIS.toList(), entry.assetPattern) }
    }
  val installedIcon =
    remember(entry.packageName, app.installedVersion) {
      runCatching { context.packageManager.getApplicationIcon(entry.packageName) }.getOrNull()
    }
  val guide =
    if (LocalConfiguration.current.locales[0].language == "en") entry.guideEn else entry.guideAr
  val action = UpdateDecision.decide(app.installedVersion, rel?.tag.orEmpty(), !app.signatureMismatch)
  val primaryEnabled = !app.busy && !app.signatureMismatch
  val ownPackage = entry.packageName == context.packageName

  Column(
    Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.Top) {
      AppIcon(installedIcon, appPlaceholderIcon(entry.id))
      Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(displayAppName(entry.name), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        if (entry.description.isNotBlank())
          Text(entry.description, style = MaterialTheme.typography.bodyMedium, color = ManagerMuted)
        if (entry.platform == AppPlatform.Tv) TvOnlyBadge()
      }
    }

    OutlinedButton(onClick = { onAction(entry, "favorite") }, modifier = Modifier.fillMaxWidth()) {
      Icon(
        Icons.Filled.Star,
        contentDescription = null,
        tint = if (app.favorite) ManagerAmber else ManagerMuted,
      )
      Spacer(Modifier.width(8.dp))
      Text(
        stringResource(
          if (app.favorite) R.string.details_unfavorite else R.string.details_favorite
        )
      )
    }

    if (app.signatureMismatch) {
      Surface(shape = RoundedCornerShape(8.dp), color = MaterialTheme.colorScheme.errorContainer) {
        Text(
          stringResource(R.string.signature_warning),
          Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
          color = MaterialTheme.colorScheme.onErrorContainer,
          style = MaterialTheme.typography.labelMedium,
        )
      }
    } else if (app.error != null) {
      Surface(shape = RoundedCornerShape(8.dp), color = MaterialTheme.colorScheme.errorContainer) {
        Text(
          errorText(app.error),
          Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
          color = MaterialTheme.colorScheme.onErrorContainer,
          style = MaterialTheme.typography.labelMedium,
        )
      }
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
      TextButton(onClick = { onAction(entry, "cancel") }) {
        Text(stringResource(R.string.download_cancel))
      }
    }

    if (entry.officialUrl != null && rel == null) {
      Button(
        onClick = { openUrl(context, entry.officialUrl) },
        modifier = Modifier.fillMaxWidth(),
        colors = ButtonDefaults.buttonColors(containerColor = ManagerBlue, contentColor = Color.White),
      ) {
        Text(stringResource(R.string.official_source))
      }
      if (app.installedVersion != null)
        OutlinedButton(onClick = { onAction(entry, "open") }, modifier = Modifier.fillMaxWidth()) {
          Text(stringResource(if (ownPackage) R.string.back_home else R.string.open))
        }
    } else
      when (action) {
        UpdateAction.UpToDate ->
          Button(
            onClick = { onAction(entry, "open") },
            enabled = app.installedVersion != null,
            modifier = Modifier.fillMaxWidth(),
            colors =
              ButtonDefaults.buttonColors(containerColor = ManagerGreen, contentColor = Color.Black),
          ) {
            Text(stringResource(if (ownPackage) R.string.back_home else R.string.open))
          }
        UpdateAction.Update ->
          Button(
            onClick = { onAction(entry, "update") },
            enabled = primaryEnabled && rel != null,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = ManagerBlue, contentColor = Color.White),
          ) {
            Text(stringResource(R.string.update))
          }
        UpdateAction.Install ->
          Button(
            onClick = { onAction(entry, "install") },
            enabled = primaryEnabled && rel != null,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = ManagerBlue, contentColor = Color.White),
          ) {
            Text(stringResource(R.string.install))
          }
        UpdateAction.SignatureMismatch ->
          Button(
            onClick = { onAction(entry, "uninstall") },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = ManagerRed, contentColor = Color.White),
          ) {
            Text(stringResource(R.string.uninstall))
          }
      }

    if (app.installedVersion != null && !ownPackage && action != UpdateAction.SignatureMismatch)
      OutlinedButton(onClick = { onAction(entry, "uninstall") }, modifier = Modifier.fillMaxWidth()) {
        Text(stringResource(R.string.uninstall), color = ManagerRed)
      }

    Surface(shape = RoundedCornerShape(14.dp), color = ManagerCard, modifier = Modifier.fillMaxWidth()) {
      Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        FactRow(R.string.details_version, rel?.tag?.let(::displayVersion) ?: "—")
        FactRow(
          R.string.details_installed,
          app.installedVersion ?: stringResource(R.string.not_installed),
        )
        asset?.takeIf { it.size > 0 }?.let { FactRow(R.string.details_size, formatSize(it.size)) }
        rel?.publishedAt?.takeIf { it.isNotBlank() }?.let {
          FactRow(R.string.details_updated, it.take(10))
        }
        if (entry.developer.isNotBlank()) FactRow(R.string.details_developer, entry.developer)
        if (entry.license.isNotBlank()) FactRow(R.string.details_license, entry.license)
        FactRow(R.string.details_package, entry.packageName)
      }
    }

    Text(
      stringResource(R.string.details_screenshots),
      style = MaterialTheme.typography.titleMedium,
      fontWeight = FontWeight.Bold,
      color = ManagerTeal,
    )
    Text(
      stringResource(R.string.details_no_screenshots),
      style = MaterialTheme.typography.bodySmall,
      color = ManagerMuted,
    )

    if (rel != null) {
      Text(
        stringResource(R.string.details_release_notes),
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = ManagerTeal,
      )
      val notes =
        if (rel.body.isBlank()) stringResource(R.string.details_no_notes) else stripReleaseNotes(rel.body)
      Text(notes, style = MaterialTheme.typography.bodySmall)
      TextButton(onClick = { openUrl(context, rel.url) }) {
        Text(stringResource(R.string.github))
      }
    }

    if (entry.featured && guide.isNotBlank()) {
      Text(
        stringResource(R.string.guide),
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = ManagerTeal,
      )
      Text(guide, style = MaterialTheme.typography.bodySmall)
    }
  }
}

@Composable
private fun FactRow(label: Int, value: String) {
  Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
    Text(
      stringResource(label),
      style = MaterialTheme.typography.labelMedium,
      color = ManagerMuted,
      modifier = Modifier.weight(0.38f),
    )
    Text(value, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(0.62f))
  }
}

/** GitHub release notes arrive as markdown; show plain readable text. */
internal fun stripReleaseNotes(md: String): String =
  md.lines()
    .joinToString("\n") { raw ->
      raw
        .replace(Regex("<[^>]+>"), "")
        .trim()
      .replace(Regex("^#{1,6}\\s*"), "")
      .replace(Regex("!\\[[^\\]]*]\\([^)]*\\)"), "")
      .replace(Regex("\\[([^\\]]*)]\\([^)]*\\)"), "$1")
      .replace(Regex("\\*\\*([^*]+)\\*\\*"), "$1")
        .replace(Regex("`([^`]*)`"), "$1")
        .trimEnd()
    }
    .replace(Regex("\n{3,}"), "\n\n")
    .trim()

private fun formatSize(bytes: Long): String =
  if (bytes >= 1024L * 1024L) String.format(java.util.Locale.US, "%.1f MB", bytes / (1024.0 * 1024.0))
  else String.format(java.util.Locale.US, "%.0f KB", bytes / 1024.0)
