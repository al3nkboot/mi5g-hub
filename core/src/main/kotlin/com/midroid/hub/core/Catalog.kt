package com.midroid.hub.core

/**
 * Public Midroid apps that publish an APK on GitHub Releases.
 * prayer-times 1.x is omitted: it is the same package as مواقيتي 2.0 and an older versionCode.
 * Private repos are omitted; a phone cannot read them without a token, and none is stored here.
 */
data class CatalogApp(
    val id: String,
    val title: String,
    val summary: String,
    val packageName: String,
    val owner: String,
    val repo: String,
    val versionFiles: List<String>,
    val forTv: Boolean = false,
)

object Catalog {
    const val OWNER = "al3nkboot"

    val apps: List<CatalogApp> = listOf(
        CatalogApp(
            id = "mi5g-tv",
            title = "Mi5G TV",
            summary = "تنظيف أجهزة Android TV و Google TV و Fire TV",
            packageName = "com.midroid.mi5gtv",
            owner = OWNER,
            repo = "mi5g-tv",
            versionFiles = listOf("app/build.gradle.kts"),
            forTv = true,
        ),
        CatalogApp(
            id = "prayer",
            title = "مواقيتي",
            summary = "مواقيت الصلاة بدون إنترنت",
            packageName = "com.midroid.prayertimes",
            owner = OWNER,
            repo = "Mi5G-prayer-2.0",
            versionFiles = listOf("app/build.gradle.kts"),
        ),
        CatalogApp(
            id = "check",
            title = "فاحص الجوال",
            summary = "فحص العتاد وصحة البطارية",
            packageName = "com.midroid.mi5gcheck",
            owner = OWNER,
            repo = "mi5g-check",
            versionFiles = listOf(
                "androidApp/build.gradle.kts",
                "buildSrc/src/main/java/com/kgurgul/AndroidVersions.kt",
            ),
        ),
        CatalogApp(
            id = "dl",
            title = "Mi5G Dl",
            summary = "تنزيل الوسائط",
            packageName = "com.midroid.mi5gdl",
            owner = OWNER,
            repo = "mi5g-dl",
            versionFiles = listOf("app/build.gradle.kts"),
        ),
        CatalogApp(
            id = "masarifi",
            title = "مصاريفي",
            summary = "المصاريف والميزانية والفواتير",
            packageName = "com.midroid.masarifi",
            owner = OWNER,
            repo = "masarifi",
            versionFiles = listOf("app/build.gradle.kts"),
        ),
    )
}
