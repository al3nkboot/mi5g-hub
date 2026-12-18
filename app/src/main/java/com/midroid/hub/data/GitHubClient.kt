package com.midroid.hub.data

import java.io.IOException
import java.util.concurrent.TimeUnit
import okhttp3.*
import org.json.JSONObject

object GitHubClient {
  val client = OkHttpClient.Builder().callTimeout(60, TimeUnit.SECONDS).build()

  data class Cached(val etag: String? = null, val release: ReleaseInfo? = null)

  fun parse(json: String): ReleaseInfo {
    val o = JSONObject(json)
    val arr = o.optJSONArray("assets") ?: org.json.JSONArray()
    val assets =
      (0 until arr.length()).map {
        val a = arr.getJSONObject(it)
        ReleaseAsset(
          a.optString("name").orEmpty(),
          a.optString("browser_download_url").orEmpty(),
          a.optLong("size"),
          a.optString("content_type").orEmpty(),
          a.optString("digest").orEmpty().takeIf { v -> v.startsWith("sha256:") },
        )
      }
    return ReleaseInfo(
      o.optString("tag_name").orEmpty(),
      o.optString("name").orEmpty(),
      o.optString("body").orEmpty(),
      o.optString("html_url").orEmpty(),
      o.optString("published_at").orEmpty(),
      assets,
    )
  }

  fun encode(release: ReleaseInfo): String =
    JSONObject()
      .put("tag", release.tag)
      .put("name", release.name)
      .put("body", release.body)
      .put("url", release.url)
      .put("published", release.publishedAt)
      .put(
        "assets",
        org.json.JSONArray().apply {
          release.assets.forEach {
            put(
              JSONObject()
                .put("name", it.name)
                .put("url", it.url)
                .put("size", it.size)
                .put("type", it.contentType)
                .put("digest", it.digest)
            )
          }
        },
      )
      .toString()

  fun decode(s: String): ReleaseInfo =
    JSONObject(s).let { o ->
      val a = o.getJSONArray("assets")
      ReleaseInfo(
        o.getString("tag"),
        o.optString("name"),
        o.optString("body"),
        o.optString("url"),
        o.optString("published"),
        (0 until a.length()).map {
          val x = a.getJSONObject(it)
          ReleaseAsset(
            x.getString("name"),
            x.getString("url"),
            x.optLong("size"),
            x.optString("type"),
            x.optString("digest").takeIf { v -> v.startsWith("sha256:") },
          )
        },
      )
    }

  fun reset(headers: Headers, nowSec: Long = System.currentTimeMillis() / 1000): Long? =
    headers["X-RateLimit-Reset"]?.toLongOrNull()?.takeIf { it > 0 }
      ?: headers["Retry-After"]?.toLongOrNull()?.takeIf { it > 0 }?.let { nowSec + it }

  fun fetch(
    repo: String,
    cached: Cached,
    blockedUntil: Long?,
    assetPattern: String? = null,
    save: (Cached) -> Unit,
  ): ReleaseResult {
    val now = System.currentTimeMillis() / 1000
    if (blockedUntil != null && now < blockedUntil)
      return cached.release?.let { ReleaseResult.Success(it) }
        ?: ReleaseResult.RateLimited(blockedUntil)
    val request =
      Request.Builder()
        .url("https://api.github.com/repos/$repo/releases/latest")
        .header("Accept", "application/vnd.github+json")
        .header("X-GitHub-Api-Version", "2022-11-28")
        .header("User-Agent", "Mi5G-Hub")
        .apply { cached.etag?.let { header("If-None-Match", it) } }
        .build()
    return try {
      client.newCall(request).execute().use { r ->
        when {
          r.code == 304 ->
            cached.release?.let { ReleaseResult.Success(it) } ?: ReleaseResult.Http(304)
          r.code == 404 -> ReleaseResult.NoRelease
          r.code == 429 || r.code == 403 ->
            ReleaseResult.RateLimited(reset(r.headers))
          !r.isSuccessful -> ReleaseResult.Http(r.code)
          else -> {
            val parsed = parse(r.body?.string().orEmpty())
            save(Cached(r.header("ETag"), parsed))
            if (
              AssetSelector.select(parsed.assets, android.os.Build.SUPPORTED_ABIS.toList(), assetPattern) == null
            )
              if (parsed.assets.none { it.name.endsWith(".apk", true) }) ReleaseResult.NoApkAsset
              else ReleaseResult.NoCompatibleAsset
            else ReleaseResult.Success(parsed)
          }
        }
      }
    } catch (e: IOException) {
      ReleaseResult.Network(e.message.orEmpty())
    }
  }
}
