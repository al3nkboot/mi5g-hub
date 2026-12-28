package com.midroid.hub.ui

import com.midroid.hub.data.AppEntry
import com.midroid.hub.data.AppPlatform
import com.midroid.hub.data.AppUi
import com.midroid.hub.data.Catalog
import com.midroid.hub.data.ComputerApps
import com.midroid.hub.data.ReleaseInfo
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

  private val apps =
    listOf(
      app("own-a", fav = true, published = "2026-12-01T00:00:00Z"),
      app("own-b", published = "2026-12-20T00:00:00Z"),
      app("fun", featured = true, category = "entertainment"),
      app("tool", featured = true, category = "tools"),
    )

  @Test
  fun allShowsDiscoveryShelvesRecentFirst() {
    val sections = storeSections(apps, StoreCategory.All, searching = false)
    assertEquals(
      listOf(StoreShelf.Recent, StoreShelf.Picks, StoreShelf.Favorites),
      sections.map { it.shelf },
    )
    assertEquals(listOf("own-b", "own-a"), sections[0].apps.map { it.entry.id })
  }

  @Test
  fun categoryShowsOnlyItsShelf() {
    val sections = storeSections(apps, StoreCategory.Tools, searching = false)
    assertEquals(listOf("tool"), sections.single().apps.map { it.entry.id })
  }

  @Test
  fun searchingGroupsWholeCatalogAndEmptyStaysEmpty() {
    val sections = storeSections(apps, StoreCategory.All, searching = true)
    assertEquals(
      listOf(StoreShelf.Own, StoreShelf.Entertainment, StoreShelf.Tools),
      sections.map { it.shelf },
    )
    assertTrue(storeSections(emptyList(), StoreCategory.Favorites, searching = false).isEmpty())
  }

  @Test
  fun bottomBarHidesScrollingDownAndReturnsScrollingUp() {
    assertEquals(false, bottomBarTargetVisible(current = true, deltaY = -40f))
    assertEquals(true, bottomBarTargetVisible(current = false, deltaY = 40f))
    assertEquals(true, bottomBarTargetVisible(current = true, deltaY = -4f))
    assertEquals(false, bottomBarTargetVisible(current = false, deltaY = 4f))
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
    val all = storeSections(tvApps, StoreCategory.All, searching = false)
    val tv = all.first { it.shelf == StoreShelf.Tv }
    assertEquals(listOf("tv-only", "both"), tv.apps.map { it.entry.id })
    assertFalse(tv.apps.any { it.entry.id == "phone" || it.entry.id == "own" })
    assertEquals(
      listOf(StoreShelf.Recent, StoreShelf.Picks, StoreShelf.Tv, StoreShelf.Favorites),
      all.map { it.shelf },
    )
    val searching = storeSections(tvApps + app("tool", featured = true, category = "tools"), StoreCategory.All, searching = true)
    assertEquals(
      listOf(StoreShelf.Own, StoreShelf.Entertainment, StoreShelf.Tools, StoreShelf.Tv),
      searching.map { it.shelf },
    )
    assertTrue(storeSections(listOf(app("phone-only", featured = true, category = "entertainment", platform = AppPlatform.Phone)), StoreCategory.All, searching = false).none { it.shelf == StoreShelf.Tv })
    assertTrue(storeSections(listOf(app("phone-only", featured = true, category = "entertainment", platform = AppPlatform.Phone)), StoreCategory.All, searching = true).none { it.shelf == StoreShelf.Tv })
  }


  @Test
  fun computerAppsAreLinkOnlyAndNotInstallable() {
    assertTrue(Catalog.apps.none { it.id in ComputerApps.apps.map { c -> c.id } })
    assertTrue(ComputerApps.apps.all { it.description.contains(" · ") })
  }
}
