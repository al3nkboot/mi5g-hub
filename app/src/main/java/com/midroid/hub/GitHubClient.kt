package com.midroid.hub

import com.midroid.hub.core.ReleaseAsset
import com.midroid.hub.core.RemoteRelease
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

class GitHubClient {
    fun latestRelease(owner: String, repo: String): RemoteRelease {
        val body = get("https://api.github.com/repos/$owner/$repo/releases/latest")
        val json = JSONObject(body)
        val assetsJson = json.getJSONArray("assets")
        val assets = buildList {
            for (i in 0 until assetsJson.length()) {
                val asset = assetsJson.getJSONObject(i)
                add(
                    ReleaseAsset(
                        name = asset.getString("name"),
                        sizeBytes = asset.optLong("size"),
                        downloadUrl = asset.getString("browser_download_url"),
                    ),
                )
            }
        }
        return RemoteRelease(
            tag = json.getString("tag_name"),
            title = json.optString("name").ifBlank { json.getString("tag_name") },
            pageUrl = json.getString("html_url"),
            assets = assets,
        )
    }

    fun text(owner: String, repo: String, ref: String, path: String): String {
        val encodedPath = path.split("/").joinToString("/") { URLEncoder.encode(it, "UTF-8") }
        val encodedRef = URLEncoder.encode(ref, "UTF-8")
        return get("https://raw.githubusercontent.com/$owner/$repo/$encodedRef/$encodedPath")
    }

    private fun get(url: String): String {
        val connection = (URL(url).openConnection() as HttpURLConnection).apply {
            instanceFollowRedirects = true
            connectTimeout = 20_000
            readTimeout = 30_000
            setRequestProperty("User-Agent", "Mi5GHub")
            setRequestProperty("Accept", "application/vnd.github+json")
        }
        try {
            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            val text = stream.bufferedReader().use { it.readText() }
            if (code !in 200..299) error("GitHub $code")
            return text
        } finally {
            connection.disconnect()
        }
    }
}
