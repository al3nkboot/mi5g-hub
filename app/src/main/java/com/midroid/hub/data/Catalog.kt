package com.midroid.hub.data

data class AppEntry(
  val id: String,
  val repo: String,
  val packageName: String,
  /** SHA-256 digests of every signing certificate a published release may carry. */
  val certs: List<String>,
  val name: String,
  val description: String,
)

object Catalog {
  val apps =
    listOf(
      AppEntry(
        "mi5g-tv",
        "al3nkboot/mi5g-tv",
        "com.midroid.mi5gtv",
        listOf("c1f317965f154fe5e79fe7483abd5dd5dec7df57d87f3a645a5fd12f39a5480c"),
        "Mi5G TV",
        "إعداد وتنظيف والتحكم بأجهزة Android TV عبر ADB · Set up, clean and control Android TVs over ADB",
      ),
      AppEntry(
        "mi5g-dl",
        "al3nkboot/mi5g-dl",
        "com.midroid.mi5gdl",
        listOf("57bc19907eea12cd27df8e83a90fdb2179b877af6ae2f18b64a46acdb420144f"),
        "Mi5G DL",
        "تنزيل الفيديوهات والملفات · Video and file downloader",
      ),
      AppEntry(
        "mi5g-check",
        "al3nkboot/mi5g-check",
        "com.midroid.mi5gcheck",
        listOf("acbcb6660c503b4149fb549cca7c463ca0f0a8319270f9582b64c3def9c47ec6"),
        "Mi5G Check",
        "فحص معلومات عتاد الجهاز · Device hardware info checker",
      ),
      AppEntry(
        "masarifi",
        "al3nkboot/masarifi",
        "com.midroid.masarifi",
        // Every public masarifi release (v2.5.0 … v2.6.2) is signed with this certificate.
        listOf("d7bcc065cc82c32c7e74752a04e8fa0e472be79a32c2a486fa39065d5e959031"),
        "مصاريفي",
        "تتبع المصروفات · Expense tracker",
      ),
      AppEntry(
        "mawaqiti",
        "al3nkboot/Mi5G-prayer-2.0",
        "com.midroid.prayertimes",
        listOf("d56f6c06cae83e3805e96534407de18412124fac4e21a7df6ee6798912b40a82"),
        "مواقيتي",
        "مواقيت الصلاة بدون إنترنت · Offline prayer times",
      ),
    )
}

data class ReleaseAsset(
  val name: String,
  val url: String,
  val size: Long = 0,
  val contentType: String = "",
  val digest: String? = null,
)

data class ReleaseInfo(
  val tag: String,
  val name: String,
  val body: String,
  val url: String,
  val publishedAt: String,
  val assets: List<ReleaseAsset>,
)

sealed interface ReleaseResult {
  data class Success(val release: ReleaseInfo) : ReleaseResult

  data class RateLimited(val resetEpochSec: Long?) : ReleaseResult

  data object NoRelease : ReleaseResult

  data object NoApkAsset : ReleaseResult

  data object NoCompatibleAsset : ReleaseResult

  data class Network(val message: String) : ReleaseResult

  data class Http(val code: Int) : ReleaseResult
}

object VersionComparator {
  private data class Parsed(val nums: List<Int>, val pre: List<String>?)

  private fun parse(s: String): Parsed {
    val m =
      Regex(
          "^[vV]?([0-9]+(?:\\.[0-9]+)*)(?:-([A-Za-z0-9.-]+))?(?:\\+[A-Za-z0-9.-]+)?"
        )
        .find(s.trim()) ?: return Parsed(listOf(0), listOf(s.trim()))
    val pre = m.groupValues[2].split('.').filter { it.isNotEmpty() }
    return Parsed(
      m.groupValues[1].split('.').map { it.toIntOrNull() ?: 0 },
      pre.ifEmpty { null },
    )
  }

  /** Semver prerelease precedence: numeric identifiers sort before alphanumeric ones. */
  private fun comparePre(a: List<String>, b: List<String>): Int {
    for (i in 0 until minOf(a.size, b.size)) {
      val x = a[i]
      val y = b[i]
      val xn = x.toLongOrNull()
      val yn = y.toLongOrNull()
      val c =
        when {
          xn != null && yn != null -> xn.compareTo(yn)
          xn != null -> -1
          yn != null -> 1
          else -> x.compareTo(y, true)
        }
      if (c != 0) return c
    }
    return a.size.compareTo(b.size)
  }

  fun compare(a: String, b: String): Int {
    val x = parse(a)
    val y = parse(b)
    for (i in 0 until maxOf(x.nums.size, y.nums.size)) {
      val c = (x.nums.getOrElse(i) { 0 }).compareTo(y.nums.getOrElse(i) { 0 })
      if (c != 0) return c
    }
    return when {
      x.pre == null && y.pre != null -> 1
      x.pre != null && y.pre == null -> -1
      x.pre == null -> 0
      else -> comparePre(x.pre ?: emptyList(), y.pre ?: emptyList())
    }
  }
}

enum class UpdateAction {
  Install,
  Update,
  UpToDate,
  SignatureMismatch,
}

object UpdateDecision {
  fun decide(installed: String?, latest: String, signatureMatches: Boolean = true): UpdateAction =
    when {
      !signatureMatches -> UpdateAction.SignatureMismatch
      installed == null -> UpdateAction.Install
      VersionComparator.compare(installed, latest) < 0 -> UpdateAction.Update
      else -> UpdateAction.UpToDate
    }
}

object AssetSelector {
  fun select(assets: List<ReleaseAsset>, abis: List<String>): ReleaseAsset? {
    val apks = assets.filter { it.name.endsWith(".apk", true) }
    if (apks.isEmpty()) return null
    val stable = apks.filterNot { it.name.contains("-debug", true) }.ifEmpty { apks }
    // Among equally ranked assets prefer the main build over variants such as "-nosms".
    fun variantPenalty(a: ReleaseAsset): Int {
      val n = a.name.lowercase()
      return listOf("nosms", "lite", "-debug", "unsigned").count(n::contains)
    }
    fun rank(a: ReleaseAsset): Int {
      val n = a.name.lowercase()
      for ((i, abi) in abis.withIndex()) {
        val match =
          when (abi.lowercase()) {
            "arm64-v8a" -> listOf("arm64", "arm64-v8a", "aarch64").any(n::contains)
            "armeabi-v7a" -> listOf("armeabi-v7a", "armv7", "arm32", "armeabi").any(n::contains)
            "x86_64" -> listOf("x86_64", "x64").any(n::contains)
            "x86" -> n.contains("x86") && !n.contains("x86_64")
            else -> false
          }
        if (match) return i
      }
      return if (
        listOf("arm64", "armv7", "arm32", "armeabi", "x86_64", "x64", "x86").none(n::contains)
      )
        abis.size
      else Int.MAX_VALUE
    }
    return stable
      .map { it to rank(it) }
      .filter { it.second < Int.MAX_VALUE }
      .minWithOrNull(compareBy({ it.second }, { variantPenalty(it.first) }))
      ?.first
  }
}

object CertCheck {
  fun normalize(s: String) = s.replace(":", "").lowercase()

  fun matches(pkg: String, expectedPackage: String, expected: String, actual: Set<String>) =
    matches(pkg, expectedPackage, listOf(expected), actual)

  fun matches(
    pkg: String,
    expectedPackage: String,
    expected: Collection<String>,
    actual: Set<String>,
  ): Boolean {
    if (pkg != expectedPackage) return false
    val accepted = expected.map(::normalize).toSet()
    return actual.any { normalize(it) in accepted }
  }
}
