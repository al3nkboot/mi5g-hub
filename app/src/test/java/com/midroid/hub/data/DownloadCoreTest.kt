package com.midroid.hub.data

import java.io.File
import java.io.FileOutputStream
import java.security.MessageDigest
import java.util.Locale
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import kotlin.concurrent.thread
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.SocketPolicy
import okio.Buffer
import org.junit.After
import org.junit.Assert.*
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Test

class DownloadCoreTest {
  private lateinit var server: MockWebServer
  private val payload = ByteArray(3 * 1024 * 1024) { (it * 31 + 7).toByte() }
  private val digest = "sha256:" + Hex.sha256(payload)
  private val dir = createTempDir()

  @Before fun up() { server = MockWebServer().apply { start() } }

  @After fun down() { server.shutdown(); dir.deleteRecursively() }

  private fun url() = server.url("/a.apk").toString()

  @Test
  fun completeDownloadPassesDigest() {
    server.enqueue(MockResponse().setBody(Buffer().write(payload)))
    val f = File(dir, "ok.part")
    val r = DownloadCore.download(DownloadCore.client, url(), payload.size.toLong(), digest, f)
    assertEquals(payload.size.toLong(), r.bytes)
    assertEquals(digest.removePrefix("sha256:"), Hex.sha256(f))
  }

  @Test
  fun followsRedirectLikeGitHub() {
    server.enqueue(MockResponse().setResponseCode(302).setHeader("Location", server.url("/cdn/a.apk")))
    server.enqueue(MockResponse().setBody(Buffer().write(payload)))
    val f = File(dir, "redir.part")
    DownloadCore.download(DownloadCore.client, url(), payload.size.toLong(), digest, f)
    assertEquals(payload.size.toLong(), f.length())
  }

  @Test
  fun truncatedStreamIsIncompleteNotDigestMismatch() {
    // Server announces the full length but drops the connection half way.
    server.enqueue(
      MockResponse()
        .setBody(Buffer().write(payload))
        .setSocketPolicy(SocketPolicy.DISCONNECT_DURING_RESPONSE_BODY)
    )
    val f = File(dir, "trunc.part")
    val e = runCatching {
      DownloadCore.download(DownloadCore.client, url(), payload.size.toLong(), digest, f)
    }.exceptionOrNull()
    assertNotNull(e)
    assertFalse("must not be reported as a digest mismatch", e!!.message.orEmpty().contains("digest_mismatch"))
  }

  @Test
  fun shortBodyWithoutContentLengthIsIncomplete() {
    // Chunked response (no Content-Length) that ends cleanly but early.
    server.enqueue(MockResponse().setChunkedBody(Buffer().write(payload, 0, payload.size / 2), 64 * 1024))
    val f = File(dir, "short.part")
    val e = runCatching {
      DownloadCore.download(DownloadCore.client, url(), payload.size.toLong(), digest, f)
    }.exceptionOrNull() as? DownloadException
    assertEquals("incomplete_download", e?.code)
  }

  @Test
  fun serverLengthDifferentFromReleaseSize() {
    server.enqueue(MockResponse().setBody(Buffer().write(payload, 0, 1000)))
    val e = runCatching {
      DownloadCore.download(DownloadCore.client, url(), payload.size.toLong(), digest, File(dir, "s.part"))
    }.exceptionOrNull() as? DownloadException
    assertEquals("size_mismatch", e?.code)
  }

  @Test
  fun wrongBytesAreDigestMismatch() {
    val other = payload.copyOf().also { it[10] = (it[10] + 1).toByte() }
    server.enqueue(MockResponse().setBody(Buffer().write(other)))
    val e = runCatching {
      DownloadCore.download(DownloadCore.client, url(), payload.size.toLong(), digest, File(dir, "w.part"))
    }.exceptionOrNull() as? DownloadException
    assertEquals("digest_mismatch", e?.code)
  }

  @Test
  fun hexIsLocaleIndependent() {
    val bytes = byteArrayOf(0, 1, 0x0a, 0x7f, -1)
    val saved = Locale.getDefault()
    try {
      for (tag in listOf("ar", "ar-EG", "fa", "hi-IN", "en", "tr")) {
        Locale.setDefault(Locale.forLanguageTag(tag))
        assertEquals("00010a7fff", Hex.encode(bytes))
      }
    } finally {
      Locale.setDefault(saved)
    }
  }

  @Test
  fun downloadClientHasNoCallTimeout() {
    assertEquals(0, DownloadCore.client.callTimeoutMillis)
    assertTrue(DownloadCore.client.readTimeoutMillis > 0)
  }

  /**
   * Reproduces the 1.1.0 failure mode: two downloads of the same app racing on the same fixed
   * `<id>-<tag>.apk.part` path (second tap after onResume re-enabled the Update button, or a
   * recreated activity with a second controller). The first job hashes the second job's
   * half-written file and reports digest_mismatch even though its own bytes were correct.
   */
  @Test
  fun legacySharedPartFileRaceProducesDigestMismatch() {
    val shared = File(dir, "mi5g-dl-v1.2.1.apk.part")
    val firstDone = CountDownLatch(1)
    val secondStarted = CountDownLatch(1)
    var firstResult: String? = null
    val t1 = thread {
      // legacy: temp.delete(); write; then hash by path
      shared.delete()
      FileOutputStream(shared).use { out ->
        out.write(payload, 0, payload.size / 2)
        secondStarted.await(5, TimeUnit.SECONDS)
        out.write(payload, payload.size / 2, payload.size - payload.size / 2)
      }
      firstResult = Hex.sha256(shared)
      firstDone.countDown()
    }
    Thread.sleep(100)
    // second legacy download starts: deletes the .part and begins writing a new one
    shared.delete()
    val second = FileOutputStream(shared)
    second.write(payload, 0, 4096)
    secondStarted.countDown()
    firstDone.await(5, TimeUnit.SECONDS)
    t1.join()
    second.close()
    assertNotEquals(digest.removePrefix("sha256:"), firstResult)
  }

  /** Fixed path: unique temp files + streaming hash; concurrent downloads both verify. */
  @Test
  fun concurrentDownloadsUseSeparateFiles() {
    repeat(2) { server.enqueue(MockResponse().setBody(Buffer().write(payload)).throttleBody(256 * 1024, 20, TimeUnit.MILLISECONDS)) }
    val errors = mutableListOf<Throwable>()
    val threads = (1..2).map {
      thread {
        runCatching {
          val f = File.createTempFile("mi5g-dl-v1.2.1-", ".part", dir)
          DownloadCore.download(DownloadCore.client, url(), payload.size.toLong(), digest, f)
        }.exceptionOrNull()?.let { synchronized(errors) { errors += it } }
      }
    }
    threads.forEach { it.join() }
    assertTrue(errors.toString(), errors.isEmpty())
  }
}

/**
 * Real network: downloads the actual Mi5G DL 1.2.1 asset (155,402,072 bytes) through the same
 * DownloadCore code and the GitHub API digest. Run with MI5G_NETWORK_TEST=1.
 */
class RealGitHubDownloadTest {
  private val url = "https://github.com/al3nkboot/mi5g-dl/releases/download/v1.2.1/Mi5G-Dl-1.2.1-arm64.apk"
  private val size = 155_402_072L
  private val digest = "sha256:c3aaea1f0703408fbc3e4e73ea56cb6c0898966e2a487a4e2b94e7c4238de1d0"

  @Test
  fun realAssetVerifies() {
    assumeTrue(System.getenv("MI5G_NETWORK_TEST") == "1")
    val f = File.createTempFile("mi5g-dl-real-", ".part")
    try {
      val r = DownloadCore.download(DownloadCore.client, url, size, digest, f)
      assertEquals(size, r.bytes)
      assertEquals(digest.removePrefix("sha256:"), r.sha256)
    } finally {
      f.delete()
    }
  }

  /** The exact 1.1.0 client and loop (callTimeout 60 s, "%02x".format) on the real file. */
  @Test
  fun legacyLogicOnRealAsset() {
    assumeTrue(System.getenv("MI5G_NETWORK_TEST") == "1")
    val client = OkHttpClient.Builder().callTimeout(60, TimeUnit.SECONDS).build()
    val f = File.createTempFile("mi5g-dl-legacy-", ".part")
    try {
      client.newCall(Request.Builder().url(url).header("User-Agent", "Mi5G-Hub").build()).execute().use { r ->
        r.body!!.byteStream().use { input -> FileOutputStream(f).use { input.copyTo(it, 64 * 1024) } }
      }
      val md = MessageDigest.getInstance("SHA-256")
      f.inputStream().use { i -> val b = ByteArray(65536); while (true) { val n = i.read(b); if (n < 0) break; md.update(b, 0, n) } }
      val hex = md.digest().joinToString("") { "%02x".format(it) }
      println("legacy bytes=${f.length()} sha=$hex")
      assertEquals(size, f.length())
      assertEquals(digest.removePrefix("sha256:"), hex)
    } finally {
      f.delete()
    }
  }

  /** 1.1.0 client on a link that cannot finish in 60 s: it fails loudly (not a digest error). */
  @Test
  fun legacyCallTimeoutOnSlowLink() {
    val server = MockWebServer()
    server.enqueue(MockResponse().setBody(Buffer().write(ByteArray(2_000_000))).throttleBody(100_000, 1, TimeUnit.SECONDS))
    server.start()
    try {
      val client = OkHttpClient.Builder().callTimeout(2, TimeUnit.SECONDS).build()
      val e = runCatching {
        client.newCall(Request.Builder().url(server.url("/x")).build()).execute().use { r ->
          r.body!!.byteStream().readBytes()
        }
      }.exceptionOrNull()
      assertNotNull("callTimeout must throw, not truncate silently", e)
    } finally {
      server.shutdown()
    }
  }
}
