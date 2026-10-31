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
