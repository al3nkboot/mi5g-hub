package com.midroid.hub.data

import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.io.InputStream
import java.security.MessageDigest
import java.util.concurrent.TimeUnit
import okhttp3.OkHttpClient
import okhttp3.Request

/** Download failures carry a stable code so the UI can map them to a translated message. */
class DownloadException(val code: String, message: String) : IOException("$code: $message")

/** Locale-independent lowercase hex (String.format uses the default locale). */
object Hex {
  private val DIGITS = "0123456789abcdef".toCharArray()

  fun encode(bytes: ByteArray): String {
    val out = CharArray(bytes.size * 2)
    bytes.forEachIndexed { i, b ->
      val v = b.toInt() and 0xff
      out[i * 2] = DIGITS[v ushr 4]
      out[i * 2 + 1] = DIGITS[v and 0x0f]
    }
    return String(out)
  }

  fun sha256(bytes: ByteArray): String = encode(MessageDigest.getInstance("SHA-256").digest(bytes))

  fun sha256(input: InputStream): String {
    val digest = MessageDigest.getInstance("SHA-256")
    val buf = ByteArray(64 * 1024)
    while (true) {
      val n = input.read(buf)
      if (n < 0) break
      digest.update(buf, 0, n)
    }
    return encode(digest.digest())
  }

  fun sha256(file: File): String = file.inputStream().use(::sha256)
}

/** Pure-JVM download + verification, shared by the app and the unit tests. */
object DownloadCore {
  /**
   * Large APKs (150+ MB) must not be bounded by a total call timeout: a slow but healthy
   * connection is fine. A stalled socket is caught by readTimeout instead.
   */
  val client: OkHttpClient =
    OkHttpClient.Builder()
      .connectTimeout(30, TimeUnit.SECONDS)
      .readTimeout(60, TimeUnit.SECONDS)
      .writeTimeout(30, TimeUnit.SECONDS)
      .callTimeout(0, TimeUnit.MILLISECONDS)
      .followRedirects(true)
      .followSslRedirects(true)
      .retryOnConnectionFailure(true)
      .build()

  data class Result(val bytes: Long, val sha256: String)

  /**
   * Streams [url] into [dest] (a fresh, unique file), hashing while writing so the digest always
   * describes exactly the bytes that were written. Throws [DownloadException] with code
   * "incomplete_download" when fewer/more bytes arrive than Content-Length / [expectedSize], and
   * "digest_mismatch" when the bytes are complete but the SHA-256 differs.
   */
  fun download(
    client: OkHttpClient,
    url: String,
    expectedSize: Long,
    expectedDigest: String?,
    dest: File,
    isActive: () -> Boolean = { true },
    onCall: (okhttp3.Call) -> Unit = {},
    onProgress: (Int?) -> Unit = {},
  ): Result {
    val req =
      Request.Builder()
        .url(url)
        .header("User-Agent", "Mi5G-Hub")
        // Ask for the raw bytes; never let a proxy/CDN hand us a re-encoded body.
        .header("Accept-Encoding", "identity")
        .build()
    val call = client.newCall(req)
    onCall(call)
    val digest = MessageDigest.getInstance("SHA-256")
    var done = 0L
    var contentLength: Long
    call.execute().use { response ->
      if (!response.isSuccessful) throw DownloadException("http", "HTTP ${response.code}")
      val encoding = response.header("Content-Encoding")
      if (encoding != null && !encoding.equals("identity", true))
        throw DownloadException("encoded_body", "unexpected Content-Encoding $encoding")
      val body = response.body ?: throw DownloadException("empty_body", "empty body")
      contentLength = body.contentLength()
      val total = if (expectedSize > 0) expectedSize else contentLength
      if (expectedSize > 0 && contentLength >= 0 && contentLength != expectedSize)
        throw DownloadException(
          "size_mismatch",
          "server sends $contentLength bytes, release lists $expectedSize",
        )
      body.byteStream().use { input ->
        FileOutputStream(dest).use { out ->
          val buf = ByteArray(64 * 1024)
          var lastPct = -1
          while (true) {
            if (!isActive()) {
              call.cancel()
              throw java.util.concurrent.CancellationException("cancelled")
            }
            val n = input.read(buf)
            if (n < 0) break
            out.write(buf, 0, n)
            digest.update(buf, 0, n)
            done += n
            if (total > 0) {
              val pct = (done * 100 / total).toInt().coerceIn(0, 100)
              if (pct != lastPct) {
                lastPct = pct
                onProgress(pct)
              }
            } else onProgress(null)
          }
          out.flush()
          out.fd.sync()
        }
      }
    }
    if (contentLength >= 0 && done != contentLength)
      throw DownloadException("incomplete_download", "got $done of $contentLength bytes")
    if (expectedSize > 0 && done != expectedSize)
      throw DownloadException("incomplete_download", "got $done of $expectedSize bytes")
    if (dest.length() != done)
      throw DownloadException("incomplete_download", "file has ${dest.length()} of $done bytes")
    val actual = Hex.encode(digest.digest())
    val expected = expectedDigest?.removePrefix("sha256:")?.trim()?.lowercase()
    if (!expected.isNullOrEmpty()) {
      if (actual != expected) throw DownloadException("digest_mismatch", "got $actual, want $expected")
      // Re-read from disk: proves the file we will install is the file we hashed.
      val onDisk = Hex.sha256(dest)
      if (onDisk != expected) throw DownloadException("digest_mismatch", "file on disk changed: $onDisk")
    }
    return Result(done, actual)
  }
}
