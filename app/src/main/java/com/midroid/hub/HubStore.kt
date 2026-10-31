package com.midroid.hub

import android.content.Context

class HubStore(context: Context) {
    private val prefs = context.getSharedPreferences("hub", Context.MODE_PRIVATE)

    var autoCheck: Boolean
        get() = prefs.getBoolean(KEY_CHECK, true)
        set(value) = prefs.edit().putBoolean(KEY_CHECK, value).apply()

    var autoDownload: Boolean
        get() = prefs.getBoolean(KEY_DOWNLOAD, false)
        set(value) = prefs.edit().putBoolean(KEY_DOWNLOAD, value).apply()

    fun rememberDownload(id: Long, packageName: String, title: String) {
        prefs.edit()
            .putString("dl-$id", packageName)
            .putString("title-$id", title)
            .apply()
    }

    fun packageForDownload(id: Long): String? = prefs.getString("dl-$id", null)

    fun titleForDownload(id: Long): String = prefs.getString("title-$id", null) ?: "تطبيق"

    fun forgetDownload(id: Long) {
        prefs.edit().remove("dl-$id").remove("title-$id").apply()
    }

    companion object {
        private const val KEY_CHECK = "auto_check"
        private const val KEY_DOWNLOAD = "auto_download"
    }
}
