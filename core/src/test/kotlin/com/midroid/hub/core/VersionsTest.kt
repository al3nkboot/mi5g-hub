package com.midroid.hub.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class VersionsTest {
    @Test
    fun parsesNumericVersionCodeAndIgnoresComments() {
        val gradle = """
            // versionCode = 1
            defaultConfig {
                versionCode = 20
                versionName = "2.0.2"
            }
        """.trimIndent()
        assertEquals(20, Versions.parseVersionCode(listOf(gradle)))
    }

    @Test
    fun parsesVersionCodeReferencedFromAnotherFile() {
        val gradle = "versionCode = AndroidVersions.VERSION_CODE"
        val versions = "const val VERSION_CODE = 17"
        assertEquals(17, Versions.parseVersionCode(listOf(gradle, versions)))
    }

    @Test
    fun missingVersionCodeIsNull() {
        assertNull(Versions.parseVersionCode(listOf("applicationId = \"com.example\"")))
    }

    @Test
    fun decidesWithoutDowngrade() {
        assertEquals(UpdateKind.NOT_INSTALLED, Versions.decide(null, 10).kind)
        assertEquals(UpdateKind.UPDATE, Versions.decide(9, 10).kind)
        assertEquals(UpdateKind.UP_TO_DATE, Versions.decide(10, 10).kind)
        assertEquals(UpdateKind.OLDER_REMOTE, Versions.decide(16, 10).kind)
    }

    @Test
    fun picksSingleReleaseApkAndSkipsDebug() {
        val assets = listOf(
            ReleaseAsset("app-debug.apk", 1, "https://example/debug"),
            ReleaseAsset("Mi5G-TV-v1.6.0.apk", 2, "https://example/tv"),
        )
        assertEquals("Mi5G-TV-v1.6.0.apk", Versions.pickApk(assets, listOf("armeabi-v7a"))?.name)
    }

    @Test
    fun picksAbiMatchingSplit() {
        val assets = listOf(
            ReleaseAsset("app-armeabi-v7a.apk", 10, "https://example/v7"),
            ReleaseAsset("app-arm64-v8a.apk", 12, "https://example/64"),
            ReleaseAsset("app-x86_64.apk", 11, "https://example/x86"),
        )
        assertEquals("app-arm64-v8a.apk", Versions.pickApk(assets, listOf("arm64-v8a", "armeabi-v7a"))?.name)
    }
}
