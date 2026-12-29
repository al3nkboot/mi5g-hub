package com.midroid.hub.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.midroid.hub.R
import com.midroid.hub.data.AppPlatform
import com.midroid.hub.data.AppUi
import com.midroid.hub.data.ComputerApps
import com.midroid.hub.data.UpdateAction
import com.midroid.hub.data.UpdateDecision
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

/**
 * «متجر الواحة» — بنية المعلومات المعتمدة: نموذج تنقّل واحد (شريط سفلي رباعي
 * ثابت)، وتعريف واحد صارم لـ«وصل حديثًا»، ودوال نقية قابلة للاختبار تستهلكها
 * الأرفف والعدّادات معًا فلا يتناقض موضعان أبدًا.
 */

/** The four bottom-bar destinations — the only navigation model in the app. */
enum class HubDest {
  Store,
  Categories,
  Updates,
  Favorites,
}

/** Category pages reachable from the Categories destination. */
enum class StoreCategory {
  Own,
  Entertainment,
  Tools,
  Tv,
  Recent,
  Computer,
}

enum class StoreShelf {
  Recent,
  Picks,
  Tv,
  Entertainment,
  Tools,
  Own,
}

data class StoreSection(val shelf: StoreShelf, val apps: List<AppUi>)

/** True when an installed app has a newer release (or a signature conflict to resolve). */
internal fun needsInstallOrUpdate(app: AppUi): Boolean {
  if (app.signatureMismatch) return true
  if (app.release == null) return false
  return UpdateDecision.decide(app.installedVersion, app.release.tag, true) in
    setOf(UpdateAction.Install, UpdateAction.Update)
}

/** The strict «وصل حديثًا» window: the last 14 days, newest first. */
const val RECENT_WINDOW_DAYS = 13L
const val RECENT_MAX = 10

/**
 * The single «وصل حديثًا» definition for the whole app: apps whose latest
 * release was published within the last 14 days (today included), newest
 * first, at most [RECENT_MAX]. The home shelf and the Categories counter both
 * consume this function, so they can never disagree. An empty window yields
 * an empty list — the shelf hides itself instead of stretching the window.
 */
fun recentApps(apps: List<AppUi>, today: LocalDate): List<AppUi> {
  val from = today.minusDays(RECENT_WINDOW_DAYS)
  return apps
    .filter { app ->
      val date = releaseDate(app) ?: return@filter false
      !date.isBefore(from) && !date.isAfter(today)
    }
    .sortedByDescending { it.release?.publishedAt }
    .take(RECENT_MAX)
}

private fun releaseDate(app: AppUi): LocalDate? {
  val raw = app.release?.publishedAt?.takeIf { it.isNotBlank() } ?: return null
  return runCatching { Instant.parse(raw).atZone(ZoneOffset.UTC).toLocalDate() }.getOrNull()
    ?: runCatching { LocalDate.parse(raw.take(10)) }.getOrNull()
}

/** Apps of one AppUi-backed category page (Recent and Computer are special-cased by callers). */
fun categoryApps(apps: List<AppUi>, category: StoreCategory): List<AppUi> =
  when (category) {
    StoreCategory.Own -> apps.filter { !it.entry.featured }
    StoreCategory.Entertainment ->
      apps.filter { it.entry.featured && it.entry.category == "entertainment" }
    StoreCategory.Tools -> apps.filter { it.entry.featured && it.entry.category == "tools" }
    StoreCategory.Tv -> apps.filter { it.entry.featured && it.entry.platform != AppPlatform.Phone }
    StoreCategory.Recent,
    StoreCategory.Computer -> emptyList()
  }

/** Honest counts for the Categories list — every number comes from the same functions the pages use. */
fun categoryCount(apps: List<AppUi>, category: StoreCategory, today: LocalDate): Int =
  when (category) {
    StoreCategory.Recent -> recentApps(apps, today).size
    StoreCategory.Computer -> ComputerApps.apps.size
    else -> categoryApps(apps, category).size
  }

/** Home discovery shelves in their fixed order; empty shelves drop out. */
fun storeSections(apps: List<AppUi>, today: LocalDate): List<StoreSection> =
  listOf(
      StoreSection(StoreShelf.Recent, recentApps(apps, today)),
      StoreSection(StoreShelf.Picks, categoryApps(apps, StoreCategory.Own)),
      StoreSection(StoreShelf.Tv, categoryApps(apps, StoreCategory.Tv)),
      StoreSection(StoreShelf.Entertainment, categoryApps(apps, StoreCategory.Entertainment)),
      StoreSection(StoreShelf.Tools, categoryApps(apps, StoreCategory.Tools)),
    )
    .filter { it.apps.isNotEmpty() }

/** Search results grouped by catalog section, as before — one row-card form everywhere. */
fun searchSections(apps: List<AppUi>): List<StoreSection> =
  listOf(
      StoreSection(StoreShelf.Own, categoryApps(apps, StoreCategory.Own)),
      StoreSection(StoreShelf.Entertainment, categoryApps(apps, StoreCategory.Entertainment)),
      StoreSection(StoreShelf.Tools, categoryApps(apps, StoreCategory.Tools)),
      StoreSection(StoreShelf.Tv, categoryApps(apps, StoreCategory.Tv)),
    )
    .filter { it.apps.isNotEmpty() }

@Composable
fun storeShelfTitle(shelf: StoreShelf): String =
  stringResource(
    when (shelf) {
      StoreShelf.Recent -> R.string.store_recent
      StoreShelf.Picks -> R.string.store_picks
      StoreShelf.Own -> R.string.section_own
      StoreShelf.Entertainment -> R.string.section_entertainment
      StoreShelf.Tools -> R.string.section_tools
      StoreShelf.Tv -> R.string.store_shelf_tv
    }
  )

@Composable
internal fun storeCategoryTitle(category: StoreCategory): String =
  stringResource(
    when (category) {
      StoreCategory.Own -> R.string.section_own
      StoreCategory.Entertainment -> R.string.section_entertainment
      StoreCategory.Tools -> R.string.section_tools
      StoreCategory.Tv -> R.string.store_shelf_tv
      StoreCategory.Recent -> R.string.store_recent
      StoreCategory.Computer -> R.string.computer_section_title
    }
  )

/** Oasis hero: a two-stop gradient inside the primary family only. Store destination only. */
@Composable
fun StoreHero(appCount: Int) {
  Surface(shape = Oasis.shapeLg, modifier = Modifier.fillMaxWidth()) {
    Column(
      Modifier.background(Brush.horizontalGradient(listOf(OasisPrimary, Color(0xFF0A5A63))))
        .padding(horizontal = Oasis.gapLg, vertical = Oasis.gapLg),
      verticalArrangement = Arrangement.spacedBy(Oasis.gapXs),
    ) {
      Text(
        stringResource(R.string.store_hero_title),
        style = MaterialTheme.typography.headlineSmall,
        fontWeight = FontWeight.Bold,
        color = Color.White,
      )
      Text(
        stringResource(R.string.store_hero_subtitle, appCount),
        style = MaterialTheme.typography.bodyMedium,
        color = Color.White.copy(alpha = 0.88f),
      )
    }
  }
}

/** One designed empty state for every destination, in the Oasis identity. */
@Composable
fun StoreEmptyState(
  title: String = stringResource(R.string.store_empty_title),
  subtitle: String = stringResource(R.string.store_empty_subtitle),
) {
  Surface(
    shape = Oasis.shapeMd,
    color = MaterialTheme.colorScheme.surfaceVariant,
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      Modifier.padding(horizontal = Oasis.gapLg, vertical = Oasis.gapXl),
      verticalArrangement = Arrangement.spacedBy(Oasis.gapXs),
    ) {
      Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
      Text(
        subtitle,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

/**
 * The single navigation model: a fixed Material 3 bottom bar with the four
 * destinations. The Updates badge is the only place the update count appears.
 */
@Composable
fun HubBottomBar(selected: HubDest, updateCount: Int, onSelect: (HubDest) -> Unit) {
  NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
    HubDest.entries.forEach { dest ->
      val label =
        stringResource(
          when (dest) {
            HubDest.Store -> R.string.store_dest_store
            HubDest.Categories -> R.string.store_tab_categories
            HubDest.Updates -> R.string.filter_updates
            HubDest.Favorites -> R.string.filter_favorites
          }
        )
      NavigationBarItem(
        selected = selected == dest,
        onClick = { onSelect(dest) },
        icon = {
          val icon =
            when (dest) {
              HubDest.Store -> Icons.Default.Home
              HubDest.Categories -> Icons.AutoMirrored.Filled.List
              HubDest.Updates -> Icons.Default.Refresh
              HubDest.Favorites -> Icons.Default.Star
            }
          if (dest == HubDest.Updates && updateCount > 0) {
            BadgedBox(badge = { Badge { Text(updateCount.toString()) } }) {
              Icon(icon, contentDescription = label)
            }
          } else {
            Icon(icon, contentDescription = label)
          }
        },
        label = { Text(label) },
      )
    }
  }
}
