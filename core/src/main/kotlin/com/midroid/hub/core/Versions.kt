package com.midroid.hub.core

data class ReleaseAsset(
    val name: String,
    val sizeBytes: Long,
    val downloadUrl: String,
)

data class RemoteRelease(
    val tag: String,
    val title: String,
    val pageUrl: String,
    val assets: List<ReleaseAsset>,
)

enum class UpdateKind {
    /** Not on this device. Listed, never downloaded by the automatic job. */
    NOT_INSTALLED,
    UP_TO_DATE,
    UPDATE,
    /** Remote versionCode is older. Never install a downgrade. */
    OLDER_REMOTE,
}

data class UpdateDecision(
    val kind: UpdateKind,
    val remoteVersionCode: Int,
    val installedVersionCode: Long?,
)

object Versions {
    fun parseVersionCode(texts: List<String>): Int? {
        val lines = texts.flatMap { text ->
            text.lineSequence().map { line ->
                line.substringBefore("//").substringBefore("/*").trim()
            }
        }
        val numeric = Regex("""versionCode\s*=\s*(\d+)\b""")
        lines.firstNotNullOfOrNull { numeric.find(it)?.groupValues?.get(1)?.toInt() }?.let { return it }

        val ref = Regex("""versionCode\s*=\s*([A-Za-z_][A-Za-z0-9_.]*)""")
        val names = lines.mapNotNull { ref.find(it)?.groupValues?.get(1)?.substringAfterLast('.') }.distinct()
        val constVal = Regex("""const\s+val\s+([A-Za-z_][A-Za-z0-9_]*)\s*=\s*(\d+)\b""")
        val constants = lines.flatMap { constVal.findAll(it) }
            .associate { it.groupValues[1] to it.groupValues[2].toInt() }
        return names.firstNotNullOfOrNull { constants[it] }
    }

    fun decide(installedVersionCode: Long?, remoteVersionCode: Int): UpdateDecision {
        val kind = when {
            installedVersionCode == null -> UpdateKind.NOT_INSTALLED
            remoteVersionCode > installedVersionCode -> UpdateKind.UPDATE
            remoteVersionCode < installedVersionCode -> UpdateKind.OLDER_REMOTE
            else -> UpdateKind.UP_TO_DATE
        }
        return UpdateDecision(kind, remoteVersionCode, installedVersionCode)
    }

    /**
     * Picks one release APK. Skips debug and unsigned builds.
     * A single APK is used as-is. Several APKs are matched to the device ABIs.
     */
    fun pickApk(assets: List<ReleaseAsset>, deviceAbis: List<String>): ReleaseAsset? {
        val apks = assets.filter { asset ->
            val name = asset.name.lowercase()
            name.endsWith(".apk") &&
                "debug" !in name &&
                "unsigned" !in name &&
                "androidtest" !in name
        }
        if (apks.size <= 1) return apks.firstOrNull()
        fun rank(name: String): Int {
            val lower = name.lowercase()
            deviceAbis.forEachIndexed { index, abi ->
                val compact = abi.lowercase().replace("-", "")
                val dashed = abi.lowercase()
                if (dashed in lower || compact in lower.replace("-", "")) return index
            }
            if ("universal" in lower || "-fat" in lower) return 40
            return 80
        }
        return apks.minWith(compareBy<ReleaseAsset> { rank(it.name) }.thenBy { it.sizeBytes })
    }
}
