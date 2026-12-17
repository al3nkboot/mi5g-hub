package com.midroid.hub

import com.midroid.hub.data.*
import okhttp3.Headers
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class CoreTest {
  @Test
  fun versions() {
    assertTrue(VersionComparator.compare("v1.2.1", "1.2.0") > 0)
    assertTrue(VersionComparator.compare("1.2.1-beta", "1.2.1") < 0)
    assertEquals(0, VersionComparator.compare("1.2.1 (based on VRKA 5.0.2)", "1.2.1"))
  }

  @Test
  fun semverPrereleaseAndBuild() {
    assertEquals(0, VersionComparator.compare("1.2", "1.2.0"))
    assertEquals(0, VersionComparator.compare("1.2.1+5", "1.2.1"))
    assertTrue(VersionComparator.compare("1.2.1-2", "1.2.1-beta") < 0)
    assertTrue(VersionComparator.compare("1.2.1-beta.2", "1.2.1-beta.10") < 0)
    assertTrue(VersionComparator.compare("1.2.1-rc.1", "1.2.1") < 0)
  }

  @Test
  fun decisions() {
    assertEquals(UpdateAction.Install, UpdateDecision.decide(null, "1.0"))
    assertEquals(UpdateAction.Update, UpdateDecision.decide("1.0", "2.0"))
    assertEquals(UpdateAction.UpToDate, UpdateDecision.decide("2.0", "2.0"))
    assertEquals(UpdateAction.SignatureMismatch, UpdateDecision.decide("1.0", "2.0", false))
  }

  @Test
  fun assetSelection() {
    val assets =
      listOf(
        ReleaseAsset("update.json", ""),
        ReleaseAsset("Mi5G-Dl-1.2.1-arm64.apk", ""),
        ReleaseAsset("Mi5G-Dl-x86.apk", ""),
      )
    assertEquals("Mi5G-Dl-1.2.1-arm64.apk", AssetSelector.select(assets, listOf("arm64-v8a"))?.name)
    assertNull(AssetSelector.select(assets, listOf("x86_64")))
    assertNull(AssetSelector.select(listOf(assets.first()), listOf("arm64-v8a")))
  }

  @Test
  fun certificate() {
    assertTrue(CertCheck.matches("p", "p", "AA:bb", setOf("aabb")))
    assertFalse(CertCheck.matches("q", "p", "aabb", setOf("aabb")))
    assertFalse(CertCheck.matches("p", "p", "aabb", setOf("cc")))
  }

  @Test
  fun devBuildIsOlderThanRelease() {
    assertTrue(VersionComparator.compare("dev-2.1.1", "v2.2.0") < 0)
    assertEquals(UpdateAction.Update, UpdateDecision.decide("dev-2.1.1", "v2.2.0"))
    assertEquals(UpdateAction.UpToDate, UpdateDecision.decide("2.6.2", "v2.6.2"))
  }

  @Test
  fun prefersMainApkOverNoSmsVariant() {
    val nosmsFirst =
      listOf(
        ReleaseAsset("masarifi-v2.6.2-nosms.apk", ""),
        ReleaseAsset("masarifi-v2.6.2.apk", ""),
      )
    assertEquals(
      "masarifi-v2.6.2.apk",
      AssetSelector.select(nosmsFirst, listOf("arm64-v8a", "armeabi-v7a"))?.name,
    )
    assertEquals(
      "masarifi-v2.6.2.apk",
      AssetSelector.select(nosmsFirst.reversed(), listOf("arm64-v8a"))?.name,
    )
    // Only a variant is published: still installable.
    assertEquals(
      "masarifi-v2.6.2-nosms.apk",
      AssetSelector.select(nosmsFirst.take(1), listOf("arm64-v8a"))?.name,
    )
  }

  @Test
  fun playIsMatchedAsWholeWordOnly() {
    // "display" contains "play" but is not a play variant: it must not be penalised,
    // so it is preferred over the actual play variant even when listed second.
    val assets =
      listOf(
        ReleaseAsset("Mi5G-1.0.0-play-arm64.apk", ""),
        ReleaseAsset("Mi5G-Display-1.0.0-arm64.apk", ""),
      )
    assertEquals(
      "Mi5G-Display-1.0.0-arm64.apk",
      AssetSelector.select(assets, listOf("arm64-v8a"))?.name,
    )
  }

  @Test
  fun prefersTvApkOverPlayVariant() {
    val assets =
      listOf(
        ReleaseAsset("Mi5G-TV-v2.8.1-play.apk", ""),
        ReleaseAsset("Mi5G-TV-v2.8.1.apk", ""),
        ReleaseAsset("Mi5G-TV.apk", ""),
      )
    assertEquals(
      "Mi5G-TV-v2.8.1.apk",
      AssetSelector.select(assets, listOf("arm64-v8a"))?.name,
    )
    assertNotEquals(
      "Mi5G-TV-v2.8.1-play.apk",
      AssetSelector.select(assets.reversed(), listOf("arm64-v8a"))?.name,
    )
    assertEquals(
      "Mi5G-TV-v2.8.1-play.apk",
      AssetSelector.select(assets.take(1), listOf("arm64-v8a"))?.name,
    )
  }

  @Test
  fun acceptedCertificateList() {
    assertTrue(CertCheck.matches("p", "p", listOf("aa", "BB:CC"), setOf("bbcc")))
    assertFalse(CertCheck.matches("p", "p", listOf("aa"), setOf("bbcc")))
    assertFalse(CertCheck.matches("p", "p", emptyList(), setOf("aa")))
  }

  @Test
  fun catalogCertificatesMatchPublishedReleases() {
    val byId = Catalog.apps.associateBy { it.id }
    // Verified with apksigner against each repo's latest GitHub release (2026-12-15).
    val published =
      mapOf(
        "mi5g-tv" to "c1f317965f154fe5e79fe7483abd5dd5dec7df57d87f3a645a5fd12f39a5480c",
        "mi5g-dl" to "57bc19907eea12cd27df8e83a90fdb2179b877af6ae2f18b64a46acdb420144f",
        "mi5g-check" to "acbcb6660c503b4149fb549cca7c463ca0f0a8319270f9582b64c3def9c47ec6",
        "masarifi" to "533a149fbb08e269502ecd87039360283681f0aa649c777ad5112cdde290ba93",
        "mawaqiti" to "d56f6c06cae83e3805e96534407de18412124fac4e21a7df6ee6798912b40a82",
        "books-world" to "97d2b5349752005d4ef1a07aec4ec156f83575df45bc7ee61e7a74d58b4c7047",
        "mi5g-debloat" to "b79f16fdbaeffd5ca845de40f70592f76bd7ca1205d8e1654b070caed2eb90c8",
        "mawaqiti-tv" to "6047ec01290396ed802c26800cf8670c4031eb76453b30d3015fee5760da1ff1",
        "mi5g-drive" to "bac50f7a796aba87e975ac6487d94d31288cb3ad467609055358fd214307dba9",
        "agentone" to "9d2796e361d35012baece6f6ea5f0f8acb613c0a58556693c932b03b9aab6239",
        "bitchord-mi5g" to "e340dcc78849942d4e86fdc81bf68015752c381f1073f2183c663826f2602d9e",
      )
    assertEquals(published.keys, byId.keys)
    published.forEach { (id, cert) ->
      val e = byId.getValue(id)
      assertTrue(id, CertCheck.matches(e.packageName, e.packageName, e.certs, setOf(cert)))
    }
  }

  @Test
  fun catalogEntriesAreDistinct() {
    // Regression: new catalog apps once all rendered as مواقيتي in the UI.
    assertEquals(Catalog.apps.size, Catalog.apps.map { it.id }.toSet().size)
    assertEquals(Catalog.apps.size, Catalog.apps.map { it.repo }.toSet().size)
    assertEquals(Catalog.apps.size, Catalog.apps.map { it.packageName }.toSet().size)
    assertEquals(Catalog.apps.size, Catalog.apps.map { it.name }.toSet().size)
    assertEquals(Catalog.apps.size, Catalog.apps.map { it.description }.toSet().size)
  }

  @Test
  fun manifestQueriesCoverCatalogPackages() {
    // Regression: apps missing from <queries> are invisible on Android 11+,
    // so installed copies looked not installed.
    val manifest =
      listOf("src/main/AndroidManifest.xml", "app/src/main/AndroidManifest.xml")
        .map { java.io.File(it) }
        .first { it.isFile }
        .readText()
    val queried =
      Regex("""<package android:name="([^"]+)"/>""").findAll(manifest).map { it.groupValues[1] }.toSet()
    assertEquals(Catalog.apps.map { it.packageName }.toSet(), queried)
  }

  @Test
  fun parseFixtureWithDigest() {
    val r =
      GitHubClient.parse(
        """{"tag_name":"v1","name":"One","body":"notes","html_url":"https://github.com","published_at":"now","assets":[{"name":"x.apk","browser_download_url":"https://x","size":42,"content_type":"application/vnd.android.package-archive","digest":"sha256:abc"}]}"""
      )
    assertEquals("sha256:abc", r.assets.single().digest)
  }

  @Test
  fun rateLimitHeaders() {
    val headers = Headers.headersOf("X-RateLimit-Reset", "1700000100")
    assertEquals(1700000100L, GitHubClient.reset(headers))
    val retry = Headers.headersOf("Retry-After", "120")
    assertEquals(1700000120L, GitHubClient.reset(retry, 1700000000L))
  }
}
