package com.midroid.hub.ui

import android.graphics.drawable.Drawable
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.midroid.hub.R
import com.midroid.hub.data.AppEntry
import com.midroid.hub.data.AppUi

/** Play-style large-icon shelf: big icons, two-line names, horizontal scroll. */
@Composable
fun StoreIconShelf(
  title: String,
  apps: List<AppUi>,
  onDetails: (AppEntry) -> Unit,
  modifier: Modifier = Modifier,
) {
  if (apps.isEmpty()) return
  Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
    Text(
      title,
      style = MaterialTheme.typography.titleMedium,
      fontWeight = FontWeight.Bold,
      color = ManagerTeal,
      modifier = Modifier.padding(horizontal = 4.dp),
    )
    Row(
      Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 4.dp),
      horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      apps.forEach { app -> StoreShelfItem(app) { onDetails(app.entry) } }
    }
  }
}

@Composable
private fun StoreShelfItem(app: AppUi, onClick: () -> Unit) {
  val context = LocalContext.current
  val icon = remember(app.entry.packageName, app.installedVersion) { installedIcon(context, app.entry) }
  Column(
    Modifier.width(88.dp).clickable(onClick = onClick),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(4.dp),
  ) {
    AppIcon(icon, appPlaceholderIcon(app.entry.id), size = 68.dp)
    Text(
      displayAppName(app.entry.name),
      style = MaterialTheme.typography.labelMedium,
      textAlign = TextAlign.Center,
      maxLines = 2,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

/** Ordered list rows: icon, name, developer and version/installed facts. */
@Composable
fun StoreOrderedList(
  apps: List<AppUi>,
  onDetails: (AppEntry) -> Unit,
  modifier: Modifier = Modifier,
) {
  if (apps.isEmpty()) return
  Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
    apps.forEach { app -> StoreListRow(app) { onDetails(app.entry) } }
  }
}

@Composable
private fun StoreListRow(app: AppUi, onClick: () -> Unit) {
  val context = LocalContext.current
  val icon = remember(app.entry.packageName, app.installedVersion) { installedIcon(context, app.entry) }
  Surface(
    shape = RoundedCornerShape(14.dp),
    color = ManagerCard,
    modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
  ) {
    Row(
      Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      AppIcon(icon, appPlaceholderIcon(app.entry.id))
      Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
          displayAppName(app.entry.name),
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        if (app.entry.developer.isNotBlank())
          Text(
            app.entry.developer,
            style = MaterialTheme.typography.bodySmall,
            color = ManagerMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        Text(
          stringResource(
            R.string.store_list_facts,
            app.release?.tag?.let(::displayVersion) ?: "—",
            app.installedVersion ?: stringResource(R.string.not_installed),
          ),
          style = MaterialTheme.typography.labelMedium,
          color = ManagerMuted,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}

/** Categories list with an icon per category and optional app counts. */
@Composable
fun StoreCategoryList(
  selected: StoreCategory,
  onSelect: (StoreCategory) -> Unit,
  counts: Map<StoreCategory, Int> = emptyMap(),
  modifier: Modifier = Modifier,
) {
  Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
    StoreCategory.entries.forEach { category ->
      val active = category == selected
      Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (active) Color(0xFF0E7C86) else ManagerCard,
        modifier = Modifier.fillMaxWidth().clickable { onSelect(category) },
      ) {
        Row(
          Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(
            storeCategoryIcon(category),
            contentDescription = null,
            tint = if (active) Color.White else ManagerTeal,
          )
          Text(
            storeCategoryTitle(category),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
            color = if (active) Color.White else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
          )
          counts[category]?.let { count ->
            Text(
              stringResource(R.string.store_category_count, count),
              style = MaterialTheme.typography.labelMedium,
              color = if (active) Color.White else ManagerMuted,
            )
          }
        }
      }
    }
  }
}

fun storeCategoryIcon(category: StoreCategory): ImageVector =
  when (category) {
    StoreCategory.Own -> Icons.AutoMirrored.Filled.List
    StoreCategory.Entertainment -> Icons.Default.PlayArrow
    StoreCategory.Tools -> Icons.Default.Build
    StoreCategory.Tv -> Icons.Default.Home
    StoreCategory.Recent -> Icons.Default.DateRange
    StoreCategory.Computer -> Icons.Default.Settings
  }

enum class StoreMenuItem {
  Own,
  Favorites,
  Settings,
  About,
}

@Composable
private fun StoreMenuItemTitle(item: StoreMenuItem): String =
  stringResource(
    when (item) {
      StoreMenuItem.Own -> R.string.store_menu_own
      StoreMenuItem.Favorites -> R.string.filter_favorites
      StoreMenuItem.Settings -> R.string.settings
      StoreMenuItem.About -> R.string.about
    }
  )

private fun storeMenuItemIcon(item: StoreMenuItem): ImageVector =
  when (item) {
    StoreMenuItem.Own -> Icons.AutoMirrored.Filled.List
    StoreMenuItem.Favorites -> Icons.Default.Star
    StoreMenuItem.Settings -> Icons.Default.Settings
    StoreMenuItem.About -> Icons.Default.Info
  }

/** Menu rows: my apps, favorites, settings and about. */
@Composable
fun StoreMenuItems(onSelect: (StoreMenuItem) -> Unit, modifier: Modifier = Modifier) {
  Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
    StoreMenuItem.entries.forEach { item ->
      Surface(
        shape = RoundedCornerShape(14.dp),
        color = ManagerCard,
        modifier = Modifier.fillMaxWidth().clickable { onSelect(item) },
      ) {
        Row(
          Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(storeMenuItemIcon(item), contentDescription = null, tint = ManagerTeal)
          Text(
            StoreMenuItemTitle(item),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.weight(1f),
          )
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StoreMenuSheet(visible: Boolean, onDismiss: () -> Unit, onSelect: (StoreMenuItem) -> Unit) {
  if (!visible) return
  ModalBottomSheet(onDismissRequest = onDismiss) {
    Text(
      stringResource(R.string.store_menu_title),
      style = MaterialTheme.typography.titleLarge,
      fontWeight = FontWeight.Bold,
      modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
    )
    StoreMenuItems(
      onSelect = { item ->
        onDismiss()
        onSelect(item)
      },
      modifier = Modifier.padding(horizontal = 16.dp).padding(bottom = 24.dp),
    )
  }
}

private fun installedIcon(context: android.content.Context, entry: AppEntry): Drawable? =
  runCatching { context.packageManager.getApplicationIcon(entry.packageName) }.getOrNull()
