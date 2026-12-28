package com.midroid.hub.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.midroid.hub.R
import com.midroid.hub.data.AppPlatform
import com.midroid.hub.data.AppUi

/** Storefront shelves, Play-style: discovery first, full catalogs by category. */
enum class StoreCategory {
  All,
  Own,
  Entertainment,
  Tools,
  Favorites,
  Recent,
}

enum class StoreShelf {
  Recent,
  Picks,
  Favorites,
  Own,
  Entertainment,
  Tools,
  Tv,
}

data class StoreSection(val shelf: StoreShelf, val apps: List<AppUi>)

/**
 * Pure shelf logic so it is unit-testable without Compose. [apps] is already
 * search/filter/sort applied by the caller; searching shows the full catalogs
 * grouped, browsing shows discovery shelves on All and one shelf per category.
 */
fun storeSections(apps: List<AppUi>, category: StoreCategory, searching: Boolean): List<StoreSection> {
  val own = apps.filter { !it.entry.featured }
  val entertainment = apps.filter { it.entry.featured && it.entry.category == "entertainment" }
  val tools = apps.filter { it.entry.featured && it.entry.category == "tools" }
  val tv = apps.filter { it.entry.featured && it.entry.platform != AppPlatform.Phone }
  val favorites = apps.filter { it.favorite }
  val recent =
    apps
      .filter { !it.release?.publishedAt.isNullOrBlank() }
      .sortedByDescending { it.release?.publishedAt }
      .take(6)
  val sections =
    when {
      searching ->
        listOf(
          StoreSection(StoreShelf.Own, own),
          StoreSection(StoreShelf.Entertainment, entertainment),
          StoreSection(StoreShelf.Tools, tools),
          StoreSection(StoreShelf.Tv, tv),
        )
      category == StoreCategory.All ->
        listOf(
          StoreSection(StoreShelf.Recent, recent),
          StoreSection(StoreShelf.Picks, own),
          StoreSection(StoreShelf.Tv, tv),
          StoreSection(StoreShelf.Favorites, favorites),
        )
      category == StoreCategory.Own -> listOf(StoreSection(StoreShelf.Own, own))
      category == StoreCategory.Entertainment ->
        listOf(StoreSection(StoreShelf.Entertainment, entertainment))
      category == StoreCategory.Tools -> listOf(StoreSection(StoreShelf.Tools, tools))
      category == StoreCategory.Favorites -> listOf(StoreSection(StoreShelf.Favorites, favorites))
      else -> listOf(StoreSection(StoreShelf.Recent, recent))
    }
  return sections.filter { it.apps.isNotEmpty() }
}

@Composable
fun storeShelfTitle(shelf: StoreShelf): String =
  stringResource(
    when (shelf) {
      StoreShelf.Recent -> R.string.store_recent
      StoreShelf.Picks -> R.string.store_picks
      StoreShelf.Favorites -> R.string.filter_favorites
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
      StoreCategory.All -> R.string.filter_all
      StoreCategory.Own -> R.string.section_own
      StoreCategory.Entertainment -> R.string.section_entertainment
      StoreCategory.Tools -> R.string.section_tools
      StoreCategory.Favorites -> R.string.filter_favorites
      StoreCategory.Recent -> R.string.store_recent
    }
  )

/** Oasis-identity hero: deep teal into blue, no copied Play artwork or wording. */
@Composable
fun StoreHero(appCount: Int) {
  Surface(shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
    Column(
      Modifier.background(
          Brush.horizontalGradient(listOf(Color(0xFF0E7C86), Color(0xFF14506E), Color(0xFF1B2A4A)))
        )
        .padding(horizontal = 18.dp, vertical = 16.dp),
      verticalArrangement = Arrangement.spacedBy(4.dp),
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

@Composable
fun StoreCategoryChips(selected: StoreCategory, onSelect: (StoreCategory) -> Unit) {
  Row(
    Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    StoreCategory.entries.forEach { category ->
      val active = category == selected
      Surface(
        shape = RoundedCornerShape(999.dp),
        color = if (active) Color(0xFF0E7C86) else MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier.clickable { onSelect(category) },
      ) {
        Text(
          storeCategoryTitle(category),
          Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
          style = MaterialTheme.typography.labelLarge,
          fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
          color = if (active) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}

@Composable
fun StoreEmptyState() {
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = MaterialTheme.colorScheme.surfaceVariant,
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      Modifier.padding(horizontal = 18.dp, vertical = 22.dp),
      verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Text(
        stringResource(R.string.store_empty_title),
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
      )
      Text(
        stringResource(R.string.store_empty_subtitle),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

/** Aurora-style top tabs from the owner's screenshots: For you / Top charts / Categories. */
enum class StoreTab {
  ForYou,
  Top,
  Categories,
}

/** Aurora-style bottom destinations; Entertainment stands in for Games (no games in catalog). */
enum class StoreDest {
  Apps,
  Entertainment,
  Updates,
}

/**
 * Pure hide-on-scroll logic for the moving bottom bar: scrolling down past a
 * small threshold hides it, scrolling up brings it back, tiny jitter keeps state.
 * [deltaY] follows NestedScrollConnection: negative when content moves up (scroll down).
 */
fun bottomBarTargetVisible(current: Boolean, deltaY: Float): Boolean =
  when {
    deltaY < -12f -> false
    deltaY > 12f -> true
    else -> current
  }

@Composable
fun StoreTopTabs(selected: StoreTab, onSelect: (StoreTab) -> Unit) {
  Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
    StoreTab.entries.forEach { tab ->
      val active = tab == selected
      Column(
        Modifier.clickable { onSelect(tab) }.padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally,
      ) {
        Text(
          stringResource(
            when (tab) {
              StoreTab.ForYou -> R.string.store_tab_for_you
              StoreTab.Top -> R.string.store_tab_top
              StoreTab.Categories -> R.string.store_tab_categories
            }
          ),
          style = MaterialTheme.typography.titleSmall,
          fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
          color =
            if (active) MaterialTheme.colorScheme.onSurface
            else MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Box(
          Modifier.padding(top = 6.dp)
            .size(width = 36.dp, height = 3.dp)
            .background(
              if (active) Color(0xFF0E7C86) else Color.Transparent,
              RoundedCornerShape(999.dp),
            )
        )
      }
    }
  }
}

/** Pill-highlight bottom bar like the screenshots; text destinations, no new icon dependency. */
@Composable
fun StoreBottomBar(selected: StoreDest, updateCount: Int, onSelect: (StoreDest) -> Unit) {
  Surface(color = MaterialTheme.colorScheme.surface, shadowElevation = 8.dp) {
    Row(
      Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 12.dp, vertical = 8.dp),
      horizontalArrangement = Arrangement.SpaceEvenly,
    ) {
      StoreDest.entries.forEach { dest ->
        val active = dest == selected
        Surface(
          shape = RoundedCornerShape(999.dp),
          color = if (active) Color(0xFF0E7C86) else Color.Transparent,
          modifier = Modifier.clickable { onSelect(dest) },
        ) {
          Text(
            stringResource(
              when (dest) {
                StoreDest.Apps -> R.string.store_dest_apps
                StoreDest.Entertainment -> R.string.section_entertainment
                StoreDest.Updates -> R.string.filter_updates
              }
            ) + if (dest == StoreDest.Updates && updateCount > 0) " ($updateCount)" else "",
            Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
            color = if (active) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }
  }
}
