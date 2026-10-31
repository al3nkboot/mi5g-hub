package com.midroid.hub

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import com.midroid.hub.core.Catalog
import com.midroid.hub.core.CatalogApp
import com.midroid.hub.core.ReleaseAsset
import com.midroid.hub.core.RemoteRelease
import com.midroid.hub.core.UpdateKind
import com.midroid.hub.core.Versions

data class AppRow(
    val app: CatalogApp,
    val installedVersionName: String?,
    val installedVersionCode: Long?,
    val remote: RemoteRelease?,
    val remoteVersionCode: Int?,
    val asset: ReleaseAsset?,
    val kind: UpdateKind?,
    val error: String?,
)

class HubRepository(
    private val context: Context,
    private val github: GitHubClient = GitHubClient(),
) {
    fun checkAll(): List<AppRow> = Catalog.apps.map { check(it) }

    fun check(app: CatalogApp): AppRow {
        val installed = installed(app.packageName)
        return try {
            val remote = github.latestRelease(app.owner, app.repo)
            val texts = app.versionFiles.mapNotNull { path ->
                runCatching { github.text(app.owner, app.repo, remote.tag, path) }.getOrNull()
            }
            val versionCode = Versions.parseVersionCode(texts)
                ?: return row(app, installed, remote, null, null, "تعذر قراءة رقم الإصدار من الإصدار ${remote.tag}")
            val asset = Versions.pickApk(remote.assets, deviceAbis())
            val kind = Versions.decide(installed?.versionCode, versionCode).kind
            row(app, installed, remote, versionCode, asset, if (asset == null && kind == UpdateKind.UPDATE) "لا يوجد ملف APK في الإصدار" else null)
                .copy(kind = kind)
        } catch (error: Exception) {
            row(app, installed, null, null, null, "تعذر الوصول إلى GitHub")
        }
    }

    private fun row(
        app: CatalogApp,
        installed: Installed?,
        remote: RemoteRelease?,
        versionCode: Int?,
        asset: ReleaseAsset?,
        error: String?,
    ) = AppRow(
        app = app,
        installedVersionName = installed?.versionName,
        installedVersionCode = installed?.versionCode,
        remote = remote,
        remoteVersionCode = versionCode,
        asset = asset,
        kind = versionCode?.let { Versions.decide(installed?.versionCode, it).kind },
        error = error,
    )

    private fun installed(packageName: String): Installed? {
        val info = try {
            if (Build.VERSION.SDK_INT >= 33) {
                context.packageManager.getPackageInfo(packageName, PackageManager.PackageInfoFlags.of(0))
            } else {
                @Suppress("DEPRECATION")
                context.packageManager.getPackageInfo(packageName, 0)
            }
        } catch (_: PackageManager.NameNotFoundException) {
            return null
        }
        val code = if (Build.VERSION.SDK_INT >= 28) info.longVersionCode else {
            @Suppress("DEPRECATION")
            info.versionCode.toLong()
        }
        return Installed(code, info.versionName)
    }

    private fun deviceAbis(): List<String> = Build.SUPPORTED_ABIS.toList()

    private data class Installed(val versionCode: Long, val versionName: String?)
}
