package com.midroid.hub.ui

import com.midroid.hub.data.AppEntry
import com.midroid.hub.data.AppPlatform
import com.midroid.hub.data.AppUi
import com.midroid.hub.data.Catalog
import com.midroid.hub.data.ComputerApps
import com.midroid.hub.data.ReleaseInfo
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StoreSectionsTest {
  private fun app(id: String, featured: Boolean = false, category: String = "", fav: Boolean = false, published: String? = null, platform: AppPlatform = AppPlatform.Phone) =
    AppUi(
      AppEntry(id, "o/$id", "pkg.$id", emptyList(), id, "", featured, category, platform = platform),
      release = published?.let { ReleaseInfo("v1", "v1", "", "", it, emptyList()) },
      favorite = fav,
    )

  private val today: LocalDate = LocalDate.of(2026, 12, 29)

  private val apps =
    listOf(
      app("own-a", fav = true, published = "2026-12-01T00:00:00Z"),
      app("own-b", published = "2026-12-20T00:00:00Z"),
      app("fun", featured = true, category = "entertainment"),
      app("tool", featured = true, category = "tools"),
    )

  @Test
  fun homeShelvesFollowTheFixedOrder() {
    // own-a is 28 days old (outside the strict window); own-b is 9 days old (inside).
    val sections = storeSections(apps, today)
    assertEquals(
      listOf(StoreShelf.Recent, StoreShelf.Picks, StoreShelf.Entertainment, StoreShelf.Tools),
      sections.map { it.shelf },
    )
    assertEquals(listOf("own-b"), sections[0].apps.map { it.entry.id })
    assertEquals(listOf("own-a", "own-b"), sections[1].apps.map { it.entry.id })
  }

  @Test
  fun recentIsStrictlyTheLast14Days() {
    val dated =
      listOf(
        app("today", published = "2026-12-29T00:00:00Z"),
        app("edge-in", published = "2026-12-16T00:00:00Z"),
        app("edge-out", published = "2026-12-15T23:59:59Z"),
        app("future", published = "2026-12-30T00:00:00Z"),
        app("no-date"),
        app("blank", published = ""),
      )
    assertEquals(listOf("today", "edge-in"), recentApps(dated, today).map { it.entry.id })
  }

  @Test
  fun recentCapsAtTenNewest() {
    val many =
      (1..12).map { app("a$it", published = "2026-12-${(17 + it).toString().padStart(2, '0')}T00:00:00Z") }
    val recent = recentApps(many, today)
    assertEquals(10, recent.size)
    assertEquals("a12", recent.first().entry.id)
  }

  @Test
  fun recentCountAndShelfNeverDisagree() {
    val sections = storeSections(apps, today)
    val shelfCount = sections.firstOrNull { it.shelf == StoreShelf.Recent }?.apps?.size ?: 0
    assertEquals(shelfCount, categoryCount(apps, StoreCategory.Recent, today))
  }

  @Test
  fun categoryAppsAndCounts() {
    assertEquals(listOf("own-a", "own-b"), categoryApps(apps, StoreCategory.Own).map { it.entry.id })
    assertEquals(listOf("tool"), categoryApps(apps, StoreCategory.Tools).map { it.entry.id })
    assertEquals(2, categoryCount(apps, StoreCategory.Own, today))
    assertEquals(ComputerApps.apps.size, categoryCount(apps, StoreCategory.Computer, today))
    assertTrue(storeSections(emptyList(), today).isEmpty())
  }

  @Test
  fun searchingGroupsWholeCatalog() {
    val sections = searchSections(apps)
    assertEquals(
      listOf(StoreShelf.Own, StoreShelf.Entertainment, StoreShelf.Tools),
      sections.map { it.shelf },
    )
    assertTrue(searchSections(emptyList()).isEmpty())
  }

  @Test
  fun onlyHttpsLinksWithHostAreOpened() {
    assertTrue(isSafeHttpsUrl("https://github.com/al3nkboot/mi5g-hub/releases"))
    assertTrue(isSafeHttpsUrl("HTTPS://example.com/path"))
    assertFalse(isSafeHttpsUrl("http://example.com/path"))
    assertFalse(isSafeHttpsUrl("javascript:alert(1)"))
    assertFalse(isSafeHttpsUrl("intent://example.com/#Intent;end"))
    assertFalse(isSafeHttpsUrl("https:///no-host"))
    assertFalse(isSafeHttpsUrl("not a url"))
    assertFalse(isSafeHttpsUrl(""))
  }

  @Test
  fun releaseNotesStripMarkdownToPlainText() {
    val notes = stripReleaseNotes("## الجديد\n- **ميزة** و `كود` و [رابط](https://example.com) ![صورة](https://example.com/i.png)")
    assertEquals("الجديد\n- ميزة و كود و رابط", notes)
  }

  @Test
  fun releaseNotesStripHtmlWrapper() {
    val notes = stripReleaseNotes("<div dir=\"rtl\">\n\n## الجديد\n- ميزة\n\n</div>")
    assertEquals("الجديد\n- ميزة", notes)
  }

  @Test
  fun tvShelfCollectsTvAndBothCards() {
    val tvApps =
      listOf(
        app("tv-only", featured = true, category = "entertainment", published = "2026-12-03T00:00:00Z", platform = AppPlatform.Tv),
        app("both", featured = true, category = "entertainment", published = "2026-12-02T00:00:00Z", platform = AppPlatform.Both),
        app("phone", featured = true, category = "entertainment", published = "2026-12-01T00:00:00Z", platform = AppPlatform.Phone),
        app("own", fav = true, platform = AppPlatform.Phone),
      )
    val all = storeSections(tvApps, today)
    val tv = all.first { it.shelf == StoreShelf.Tv }
    assertEquals(listOf("tv-only", "both"), tv.apps.map { it.entry.id })
    assertFalse(tv.apps.any { it.entry.id == "phone" || it.entry.id == "own" })
    assertEquals(
      listOf(StoreShelf.Picks, StoreShelf.Tv, StoreShelf.Entertainment),
      all.map { it.shelf },
    )
    val searching = searchSections(tvApps + app("tool", featured = true, category = "tools"))
    assertEquals(
      listOf(StoreShelf.Own, StoreShelf.Entertainment, StoreShelf.Tools, StoreShelf.Tv),
      searching.map { it.shelf },
    )
    assertTrue(storeSections(listOf(app("phone-only", featured = true, category = "entertainment", platform = AppPlatform.Phone)), today).none { it.shelf == StoreShelf.Tv })
    assertTrue(searchSections(listOf(app("phone-only", featured = true, category = "entertainment", platform = AppPlatform.Phone))).none { it.shelf == StoreShelf.Tv })
  }

  @Test
  fun computerAppsAreLinkOnlyAndNotInstallable() {
    assertTrue(Catalog.apps.none { it.id in ComputerApps.apps.map { c -> c.id } })
    assertTrue(ComputerApps.apps.all { it.description.contains(" · ") })
  }
}
