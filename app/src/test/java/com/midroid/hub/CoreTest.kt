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
  fun selfUpdateEntryUsesExistingMechanism() {
    val self = Catalog.ownApps.first { it.id == "mi5g-manager" }
    assertEquals("al3nkboot/mi5g-hub", self.repo)
    assertEquals("com.midroid.hub", self.packageName)
    assertEquals(UpdateAction.Update, UpdateDecision.decide("1.3.1", "v1.3.2"))
    assertEquals(UpdateAction.UpToDate, UpdateDecision.decide("1.3.2", "v1.3.2"))
    assertTrue(
      CertCheck.matches(
        self.packageName,
        self.packageName,
        self.certs,
        setOf("3fa141d69d90d0354b35116566315ba6a748e438490d8e2b1fc5c4e9c215314e"),
      )
    )
    assertFalse(CertCheck.matches(self.packageName, self.packageName, self.certs, setOf("00")))
    assertEquals(
      "Mi5G-Manager-v1.3.2.apk",
      AssetSelector.select(
        listOf(
          ReleaseAsset("SHA256SUMS", ""),
          ReleaseAsset("Mi5G-Manager-v1.3.2.apk", ""),
        ),
        listOf("arm64-v8a"),
        self.assetPattern,
      )?.name,
    )
  }

  @Test
  fun mi5gTvAssetPatternSkipsBundledLauncher() {
    val tv = Catalog.ownApps.first { it.id == "mi5g-tv" }
    // Actual v2.9.0 asset list: the launcher APK comes first and has another package.
    val assets =
      listOf(
        ReleaseAsset("cleanyourtv-launcher-2.16-mi5g.apk", ""),
        ReleaseAsset("Mi5G-TV-2.9.0.aab", ""),
        ReleaseAsset("Mi5G-TV-v2.9.0.apk", ""),
        ReleaseAsset("Mi5G-TV.apk", ""),
        ReleaseAsset("SHA256SUMS", ""),
      )
    val picked = AssetSelector.select(assets, listOf("arm64-v8a"), tv.assetPattern)?.name
    assertTrue(picked == "Mi5G-TV.apk" || picked == "Mi5G-TV-v2.9.0.apk")
    assertEquals(
      "Mi5G-TV.apk",
      AssetSelector.select(assets.take(1) + assets[3], listOf("arm64-v8a"), tv.assetPattern)?.name,
    )
    assertNull(AssetSelector.select(assets.take(1), listOf("arm64-v8a"), tv.assetPattern))
  }

  @Test
  fun acceptedCertificateList() {
    assertTrue(CertCheck.matches("p", "p", listOf("aa", "BB:CC"), setOf("bbcc")))
    assertFalse(CertCheck.matches("p", "p", listOf("aa"), setOf("bbcc")))
    assertFalse(CertCheck.matches("p", "p", emptyList(), setOf("aa")))
  }

  @Test
  fun catalogCertificatesMatchPublishedReleases() {
    val byId = Catalog.ownApps.associateBy { it.id }
    // Verified with apksigner against each repo's latest GitHub release (2026-12-15).
    val published =
      mapOf(
        "mi5g-manager" to "3fa141d69d90d0354b35116566315ba6a748e438490d8e2b1fc5c4e9c215314e",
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
    // Link-only picks (no GitHub releases) legitimately share the empty repo.
    assertEquals(
      Catalog.apps.count { it.repo.isNotEmpty() },
      Catalog.apps.map { it.repo }.filter { it.isNotEmpty() }.toSet().size,
    )
    // Euthopiar phone and TV share one package name by design (different certificates).
    val notTv = Catalog.apps.filter { it.id != "euthopiar-tv" }
    assertEquals(notTv.size, notTv.map { it.packageName }.toSet().size)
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

  @Test
  fun sharedRateLimitGateBlocksAllAndHidesErrorWithCache() {
    // One shared reset (latest wins, legacy per-app keys included) for every app.
    assertEquals(200L, RateLimitGate.sharedReset(100L, listOf(null, 200L, 50L)))
    assertNull(RateLimitGate.sharedReset(null, listOf(null, 0L)))
    // While blocked, fetch serves cache or reports the limit without a request.
    val future = System.currentTimeMillis() / 1000 + 3600
    val cached = ReleaseInfo("v1", "One", "", "", "", emptyList())
    val served = GitHubClient.fetch("x/y", GitHubClient.Cached(release = cached), future) {}
    assertEquals(cached, (served as ReleaseResult.Success).release)
    val blocked = GitHubClient.fetch("x/y", GitHubClient.Cached(), future) {}
    assertEquals(future, (blocked as ReleaseResult.RateLimited).resetEpochSec)
    // Error banner only when there is no cached release to show.
    assertNull(RateLimitGate.error(future, hasCachedRelease = true))
    assertEquals("rate_limit:$future", RateLimitGate.error(future, hasCachedRelease = false))
  }

  @Test
  fun featuredCertificatesMatchOfficialReleases() {
    // Verified with apksigner against each official APK on 2026-12-18.
    val published =
      mapOf(
        "smarttube" to "109735aa24fe85e2e1623ebb3b1ecc4bf4263f4c6374e4411d646bfa2eda482a",
        "nuvio-mobile" to "1cba06fbdf978d0e3f9ad58de6ba3d69e24a948384adde3aed95451e830e5210",
        "nuvio-tv" to "1cba06fbdf978d0e3f9ad58de6ba3d69e24a948384adde3aed95451e830e5210",
        "stremio" to "7e6a979c968f771e3fbcf2c2e8718ce61e708d87caf91fc13e2d4c19a8022c6b",
        "cloudstream" to "9b4f6c87eeb70b257c7f968e65b15616824bce33e9cc74a07ad3dd26632a1db7",
        "stremio-origin" to "59f97d0bea67465f5e70ddc5b552d0ddb1bc9b8dc02ba53b774221e2bc50de85",
        "stream-goat" to "4bd6323e90096e32d6d7cbd46a111e4e8afe2a45756b6feac2b8e1233d2c3024",
        "localsend" to "3220c353a73cfbd0c2f3052471c445324cf452bcba26de1c473a52fe5c44e1d6",
        "aegis" to "c6db80a8e14e5230c1de8415ef820d13dc901d8fe33cf3acb57b6862d858a823",
        "keepassdx" to "7d55b8af210381aabf960f07e17cf7857b6d2a642ca2da6bf0bdf1b200362f04",
        "breezy-weather" to "29d435f70aa9aec3c1faff7f7ffa6e15785088d87f06ecfcab9c3cc62dc269d8",
        "heliboard" to "5ec0a5313aa43558ee75b20b58ccd8194cdbf066df94a43ba288d933d60b86ce",
        "hail" to "17c2463c1e002b99cb502cdcda067e8352c630ffc4d7af3fd442926e54dd3e78",
        "shizuku" to "268b5590e868fb08bae7e0ac413564cd1ff88f5ccff74af9dbd0dc918e30db30",
        // Verified with apksigner against official APKs on 2026-12-19.
        "aurora-store" to "4c626157ad02bda3401a7263555f68a79663fc3e13a4d4369a12570941aa280f",
        "orion-store" to "8b33662c973523c997703acbe403aaa35bb38e578b70b138eac5d8b3f325c0d5",
        "morphe" to "0b6c9515afb195fac59601696ba0a7907a0b217ccf720b43148427ccf64343e7",
        // Verified with apksigner against official APKs on 2026-12-23 (batch of six).
        "euthopiar" to "bc7bd099b899b6fa30b6b582c2d065b5ffdfda1fee2a8d86596a93d42ae7d589",
        "euthopiar-tv" to "73f67fef3ab5f22e6eced3c55934084495839c3887c63bd86067216555276b08",
        "lumora" to "f4fb005d298737a62e120af6a9cb87ebca0c1e26e7c1de838e54abae61c52693",
        "meetube-tv" to "b2f94a9a0952648553928649b71855c46053941fd02b7275e9920a48aeb4da29",
        "openshelf" to "6565a3f09d5afc1dc30b2bcbab239348e6e597acf9462178d4b3f299ce87fcfb",
        "maglev" to "63e332b8961385b3ec06b5d0a20f5a41ef0adb41099e99c8633b0de2ded4da68",
        "artcraft-launcher" to "418ccf40e98d16cbe60b0066f8debfe7a6a5b969b415f0ba65cde45cc8573f46",
      )
    val byId = Catalog.featuredApps.associateBy { it.id }
    assertEquals(published.keys, byId.keys)
    published.forEach { (id, cert) ->
      val e = byId.getValue(id)
      assertTrue(id, e.featured)
      assertTrue(id, e.developer.isNotBlank())
      assertTrue(id, e.guideAr.isNotBlank() && e.guideEn.isNotBlank())
      assertTrue(id, CertCheck.matches(e.packageName, e.packageName, e.certs, setOf(cert)))
    }
    assertEquals(11, Catalog.featuredApps.count { it.category == "entertainment" })
    assertEquals(13, Catalog.featuredApps.count { it.category == "tools" })
    // Stremio has no GitHub releases: link-only official card.
    val stremio = byId.getValue("stremio")
    assertTrue(stremio.repo.isEmpty())
    assertEquals("https://www.stremio.com/downloads", stremio.officialUrl)
    // Featured picks never mix into the own-apps list.
    assertTrue(Catalog.ownApps.none { it.featured })
    assertEquals(12, Catalog.ownApps.size)
    assertEquals(24, Catalog.featuredApps.size)
    assertEquals(Catalog.ownApps.size + Catalog.featuredApps.size, Catalog.apps.size)
  }

  @Test
  fun featuredAssetPatternsPickTheRightFlavor() {
    fun pick(id: String, names: List<String>, abis: List<String> = listOf("arm64-v8a", "armeabi-v7a")) =
      AssetSelector.select(
        names.map { ReleaseAsset(it, "") },
        abis,
        Catalog.featuredApps.first { it.id == id }.assetPattern,
      )?.name
    assertEquals(
      "LocalSend-1.19.1-android-arm64v8.apk",
      pick(
        "localsend",
        listOf(
          "LocalSend-1.19.1-android-google-play.apk",
          "LocalSend-1.19.1-android-arm32v7.apk",
          "LocalSend-1.19.1-android-arm64v8.apk",
        ),
      ),
    )
    assertEquals(
      "KeePassDX-4.6.2-free.apk",
      pick("keepassdx", listOf("KeePassDX-4.6.2-libre.apk", "KeePassDX-4.6.2-free.apk")),
    )
    assertEquals(
      "stremio-origin-phone-1.2.2-arm64-v8a.apk",
      pick(
        "stremio-origin",
        listOf(
          "stremio-origin-phone-1.2.2-armeabi-v7a.apk",
          "stremio-origin-phone-1.2.2-arm64-v8a.apk",
        ),
      ),
    )
    assertEquals(
      "streamgoat-android-arm64-v8a.apk",
      pick(
        "stream-goat",
        listOf(
          "streamgoat-android-universal.apk",
          "streamgoat-android-x86_64.apk",
          "streamgoat-android-arm64-v8a.apk",
        ),
      ),
    )
    assertEquals(
      "breezy-weather-v6.2.3_standard.apk",
      pick(
        "breezy-weather",
        listOf(
          "breezy-weather-arm64-v8a-v6.2.3_standard.apk",
          "breezy-weather-v6.2.3_freenet.apk",
          "breezy-weather-v6.2.3_standard.apk",
        ),
      ),
    )
    assertEquals(
      "HeliBoard_4.2-release.apk",
      pick(
        "heliboard",
        listOf("HeliBoard_4.2-debug.apk", "HeliBoard_4.2-nouserlib.apk", "HeliBoard_4.2-release.apk"),
      ),
    )
    assertEquals(
      "SmartTube_stable_32.97_universal.apk",
      pick(
        "smarttube",
        listOf("SmartTube_stable_32.97_arm64-v8a.apk", "SmartTube_stable_32.97_universal.apk"),
      ),
    )
    assertEquals(
      "androidApp-full-arm64-v8a-release.apk",
      pick(
        "nuvio-mobile",
        listOf("androidApp-full-armeabi-v7a-release.apk", "androidApp-full-arm64-v8a-release.apk"),
      ),
    )
    assertEquals(
      "app-full-universal-release.apk",
      pick(
        "nuvio-tv",
        listOf("app-full-arm64-v8a-release.apk", "app-full-universal-release.apk"),
      ),
    )
  }
}
