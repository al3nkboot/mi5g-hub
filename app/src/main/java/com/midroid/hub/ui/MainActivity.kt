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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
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

private val ManagerBg = Color(0xFF101614)
private val ManagerSurface = Color(0xFF171D1B)
internal val ManagerCard = Color(0xFF232B29)
internal val ManagerTeal = Color(0xFF5FBAC2)
private val ManagerBlue = Color(0xFF4C8DFF)
private val ManagerGreen = Color(0xFF3DDC84)
private val ManagerAmber = Color(0xFFF9A825)
private val ManagerAmberBg = Color(0xFF3A2E12)
private val ManagerRed = Color(0xFFFF6B6B)
internal val ManagerMuted = Color(0xFFA9B4AC)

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
      // Phase 0 of the Oasis redesign: the new foundation (Oasis schemes +
      // Noto typography) drives the root; screens still consume it through the
      // existing dark palette until their phase reworks them onto the scheme.
      HubTheme(darkTheme = true) {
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

enum class AppSort {
  Name,
  Status,
  Date,
}

/** Sorts a page list the way the old storefront did: favorites first, then the chosen key. */
internal fun applySort(apps: List<AppUi>, sort: AppSort): List<AppUi> =
  apps.sortedWith(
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
  var showLicense by remember { mutableStateOf(false) }
  var searchOpen by remember { mutableStateOf(false) }
  var query by remember { mutableStateOf("") }
  var sort by remember { mutableStateOf(AppSort.Name) }
  var sortMenu by remember { mutableStateOf(false) }
  var detailId by remember { mutableStateOf<String?>(null) }
  var dest by remember { mutableStateOf(HubDest.Store) }
  var categoryPage by remember { mutableStateOf<StoreCategory?>(null) }
  val detailApp = detailId?.let { id -> state.apps.firstOrNull { it.entry.id == id } }
  val updateCount = state.apps.count { needsInstallOrUpdate(it) }
  // Opening Manager itself would relaunch the already-running singleTop activity
  // and visibly do nothing, so its Open button returns to the store home instead.
  val handleAction: (AppEntry, String) -> Unit = { entry, action ->
    if (action == "open" && entry.packageName == context.packageName) {
      detailId = null
      page = "home"
      searchOpen = false
      query = ""
      dest = HubDest.Store
      categoryPage = null
    } else onAction(entry, action)
  }

  // System Back unwinds one layer at a time: details, category page, sub-page, search.
  BackHandler(enabled = detailApp != null || categoryPage != null || page != "home" || searchOpen) {
    when {
      detailApp != null -> detailId = null
      categoryPage != null -> categoryPage = null
      page != "home" -> page = "home"
      else -> {
        searchOpen = false
        query = ""
      }
    }
  }

  Scaffold(
    containerColor = MaterialTheme.colorScheme.background,
    bottomBar = {
      if (page == "home" && detailApp == null && !searchOpen)
        HubBottomBar(
          selected = dest,
          updateCount = updateCount,
          onSelect = {
            dest = it
            categoryPage = null
          },
        )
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
          else if (categoryPage != null)
            IconButton(onClick = { categoryPage = null }) {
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
              categoryPage != null ->
                Text(
                  storeCategoryTitle(categoryPage!!),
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
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                  )
                }
            }
          }
          if (page == "home" && detailApp == null && categoryPage == null && !searchOpen) {
            IconButton(onClick = { searchOpen = true }) {
              Icon(Icons.Default.Search, stringResource(R.string.search))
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
          if (categoryPage != null && categoryPage != StoreCategory.Computer && detailApp == null) {
            Box {
              IconButton(onClick = { sortMenu = true }) {
                Icon(Icons.Default.MoreVert, stringResource(R.string.sort))
              }
              DropdownMenu(expanded = sortMenu, onDismissRequest = { sortMenu = false }) {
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
                      sortMenu = false
                    },
                  )
                }
              }
            }
          }
        }
      }
    },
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
        else ->
          when {
            searchOpen -> SearchScreen(state, query, handleAction, onDetails = { detailId = it.id })
            categoryPage != null ->
              CategoryPageScreen(
                state,
                categoryPage!!,
                sort,
                handleAction,
                onDetails = { detailId = it.id },
              )
            else ->
              when (dest) {
                HubDest.Store ->
                  StoreHomeScreen(state, handleAction, onDetails = { detailId = it.id }) {
                    dest = HubDest.Categories
                    categoryPage = it
                  }
                HubDest.Categories -> CategoriesScreen(state) { categoryPage = it }
                HubDest.Updates ->
                  UpdatesScreen(state, handleAction, onUpdateAll, onDetails = { detailId = it.id })
                HubDest.Favorites ->
                  FavoritesScreen(state, handleAction, onDetails = { detailId = it.id })
              }
          }
      }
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
private fun sortLabel(s: AppSort): String =
  stringResource(
    when (s) {
      AppSort.Name -> R.string.sort_name
      AppSort.Status -> R.string.sort_status
      AppSort.Date -> R.string.sort_date
    }
  )

/** Store destination: the hero (here only) plus the discovery shelves, in fixed order. */
@Composable
fun StoreHomeScreen(
  state: HubUiState,
  onAction: (AppEntry, String) -> Unit,
  onDetails: (AppEntry) -> Unit = {},
  onSeeAll: (StoreCategory) -> Unit = {},
) {
  val isTv =
    (LocalConfiguration.current.uiMode and Configuration.UI_MODE_TYPE_MASK) ==
      Configuration.UI_MODE_TYPE_TELEVISION
  val today = remember { java.time.LocalDate.now() }
  val sections = remember(state.apps, today) { storeSections(state.apps, today) }
  val firstRequester = remember { FocusRequester() }
  LaunchedEffect(isTv) { if (isTv) runCatching { firstRequester.requestFocus() } }
  LazyColumn(
    contentPadding = PaddingValues(horizontal = Oasis.gapMd, vertical = Oasis.gapSm),
    verticalArrangement = Arrangement.spacedBy(Oasis.gapMd),
    modifier = Modifier.fillMaxSize(),
  ) {
    item(key = "hero") { StoreHero(state.apps.size) }
    if (sections.isEmpty()) item(key = "store-empty") { StoreEmptyState() }
    sections.forEachIndexed { sectionIndex, section ->
      item(key = "shelf-${section.shelf}") {
        Column(verticalArrangement = Arrangement.spacedBy(Oasis.gapSm)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
              storeShelfTitle(section.shelf),
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.primary,
              modifier = Modifier.weight(1f),
            )
            val target =
              when (section.shelf) {
                StoreShelf.Picks -> StoreCategory.Own
                StoreShelf.Tv -> StoreCategory.Tv
                StoreShelf.Entertainment -> StoreCategory.Entertainment
                StoreShelf.Tools -> StoreCategory.Tools
                else -> null
              }
            if (target != null)
              TextButton(onClick = { onSeeAll(target) }) {
                Text(stringResource(R.string.store_see_all))
              }
          }
          LazyRow(horizontalArrangement = Arrangement.spacedBy(Oasis.gapSm)) {
            itemsIndexed(section.apps, key = { _, it -> it.entry.id }) { appIndex, app ->
              AppShelfCard(
                app = app,
                onAction = onAction,
                onDetails = { onDetails(app.entry) },
                focusRequester = if (sectionIndex == 0 && appIndex == 0) firstRequester else null,
              )
            }
          }
        }
      }
    }
  }
}

/** Dedicated full-screen search: grouped results in the one row-card form. */
@Composable
fun SearchScreen(
  state: HubUiState,
  query: String,
  onAction: (AppEntry, String) -> Unit,
  onDetails: (AppEntry) -> Unit = {},
) {
  val filtered =
    remember(state.apps, query) {
      val q = query.trim()
      if (q.isEmpty()) state.apps
      else
        state.apps.filter { app ->
          app.entry.name.contains(q, true) ||
            app.entry.description.contains(q, true) ||
            app.entry.id.contains(q, true)
        }
    }
  val sections = remember(filtered) { searchSections(filtered) }
  LazyColumn(
    contentPadding = PaddingValues(horizontal = Oasis.gapMd, vertical = Oasis.gapSm),
    verticalArrangement = Arrangement.spacedBy(Oasis.gapSm),
    modifier = Modifier.fillMaxSize(),
  ) {
    if (sections.isEmpty()) item(key = "search-empty") { StoreEmptyState() }
    sections.forEach { section ->
      item(key = "search-title-${section.shelf}") {
        Text(
          storeShelfTitle(section.shelf),
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.primary,
          modifier = Modifier.padding(top = Oasis.gapXs),
        )
      }
      items(section.apps, key = { "${section.shelf}-${it.entry.id}" }) { app ->
        AppRowCard(app, onAction, onDetails = { onDetails(app.entry) })
      }
    }
  }
}

/** Categories destination: the category list with honest counts from the shared functions. */
@Composable
fun CategoriesScreen(state: HubUiState, onOpen: (StoreCategory) -> Unit) {
  val today = remember { java.time.LocalDate.now() }
  LazyColumn(
    contentPadding = PaddingValues(horizontal = Oasis.gapMd, vertical = Oasis.gapSm),
    verticalArrangement = Arrangement.spacedBy(Oasis.gapSm),
    modifier = Modifier.fillMaxSize(),
  ) {
    items(StoreCategory.entries, key = { it.name }) { category ->
      Surface(
        shape = Oasis.shapeMd,
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier.fillMaxWidth().clickable { onOpen(category) },
      ) {
        Row(
          Modifier.padding(horizontal = Oasis.gapLg, vertical = Oasis.gapMd),
          horizontalArrangement = Arrangement.spacedBy(Oasis.gapMd),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(
            storeCategoryIcon(category),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
          )
          Text(
            storeCategoryTitle(category),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.weight(1f),
          )
          Text(
            stringResource(
              R.string.store_category_count,
              categoryCount(state.apps, category, today),
            ),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }
  }
}

/** One category page. TV also carries the Downloader codes; Computer is its own section. */
@Composable
fun CategoryPageScreen(
  state: HubUiState,
  category: StoreCategory,
  sort: AppSort,
  onAction: (AppEntry, String) -> Unit,
  onDetails: (AppEntry) -> Unit = {},
) {
  if (category == StoreCategory.Computer) {
    Column(
      Modifier.fillMaxSize().verticalScroll(rememberScrollState())
        .padding(horizontal = Oasis.gapMd, vertical = Oasis.gapSm)
    ) {
      ComputerAppsSection()
    }
    return
  }
  val today = remember { java.time.LocalDate.now() }
  val apps =
    remember(state.apps, category, sort, today) {
      if (category == StoreCategory.Recent) recentApps(state.apps, today)
      else applySort(categoryApps(state.apps, category), sort)
    }
  LazyColumn(
    contentPadding = PaddingValues(horizontal = Oasis.gapMd, vertical = Oasis.gapSm),
    verticalArrangement = Arrangement.spacedBy(Oasis.gapSm),
    modifier = Modifier.fillMaxSize(),
  ) {
    if (apps.isEmpty()) item(key = "category-empty") { StoreEmptyState() }
    items(apps, key = { it.entry.id }) { app ->
      AppRowCard(app, onAction, onDetails = { onDetails(app.entry) })
    }
    if (category == StoreCategory.Tv)
      item(key = "downloader-codes") { DownloaderCodes() }
  }
}

/** Updates destination: only what needs action, with the single «update all» at its top. */
@Composable
fun UpdatesScreen(
  state: HubUiState,
  onAction: (AppEntry, String) -> Unit,
  onUpdateAll: () -> Unit = {},
  onDetails: (AppEntry) -> Unit = {},
) {
  val updates = remember(state.apps) { state.apps.filter { needsInstallOrUpdate(it) } }
  LazyColumn(
    contentPadding = PaddingValues(horizontal = Oasis.gapMd, vertical = Oasis.gapSm),
    verticalArrangement = Arrangement.spacedBy(Oasis.gapSm),
    modifier = Modifier.fillMaxSize(),
  ) {
    if (updates.isEmpty()) {
      item(key = "updates-empty") {
        StoreEmptyState(
          title = stringResource(R.string.updates_empty_title),
          subtitle = stringResource(R.string.updates_empty_subtitle),
        )
      }
    } else {
      item(key = "updates-head") {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Text(
            stringResource(R.string.updates_banner, updates.size),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(1f),
          )
          Button(onClick = onUpdateAll) { Text(stringResource(R.string.update_all)) }
        }
      }
      items(updates, key = { it.entry.id }) { app ->
        AppRowCard(app, onAction, onDetails = { onDetails(app.entry) })
      }
    }
  }
}

/** Favorites destination: the starred apps only, in the one row-card form. */
@Composable
fun FavoritesScreen(
  state: HubUiState,
  onAction: (AppEntry, String) -> Unit,
  onDetails: (AppEntry) -> Unit = {},
) {
  val favorites = remember(state.apps) { state.apps.filter { it.favorite } }
  LazyColumn(
    contentPadding = PaddingValues(horizontal = Oasis.gapMd, vertical = Oasis.gapSm),
    verticalArrangement = Arrangement.spacedBy(Oasis.gapSm),
    modifier = Modifier.fillMaxSize(),
  ) {
    if (favorites.isEmpty()) {
      item(key = "favorites-empty") {
        StoreEmptyState(
          title = stringResource(R.string.favorites_empty_title),
          subtitle = stringResource(R.string.favorites_empty_subtitle),
        )
      }
    }
    items(favorites, key = { it.entry.id }) { app ->
      AppRowCard(app, onAction, onDetails = { onDetails(app.entry) })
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
      color = MaterialTheme.colorScheme.primary,
      modifier = Modifier.padding(top = 10.dp),
    )
    Text(
      stringResource(R.string.downloader_instructions),
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    downloaderCodes.forEach { item ->
      Surface(
        shape = Oasis.shapeMd,
        color = MaterialTheme.colorScheme.surfaceVariant,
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
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          Text(
            item.code,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
          )
        }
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
          appErrorText(app.error),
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
