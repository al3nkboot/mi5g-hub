package com.midroid.hub.ui

import android.content.Context
import android.content.res.Configuration
import java.util.Locale

/** In-app language: "ar" (default), "en" or "system". Applied in attachBaseContext. */
object AppLanguage {
  const val DEFAULT = "ar"
  private const val PREFS = "hub_language"
  private const val KEY = "language"

  fun get(context: Context): String =
    context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, DEFAULT) ?: DEFAULT

  fun set(context: Context, value: String) {
    context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY, value).commit()
  }

  fun localeFor(value: String): Locale? =
    when (value) {
      "ar" -> Locale.forLanguageTag("ar")
      "en" -> Locale.forLanguageTag("en")
      else -> null
    }

  fun wrap(base: Context): Context {
    val locale = localeFor(get(base)) ?: return base
    Locale.setDefault(locale)
    val config = Configuration(base.resources.configuration)
    config.setLocale(locale)
    config.setLayoutDirection(locale)
    return base.createConfigurationContext(config)
  }
}
