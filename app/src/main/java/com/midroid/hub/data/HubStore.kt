package com.midroid.hub.data

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.hubData by preferencesDataStore("hub_settings")

data class HubSettings(
  val automatic: Boolean = true,
  val wifiOnly: Boolean = false,
  val intervalHours: Int = 24,
  val favorites: Set<String> = emptySet(),
)

class HubStore(private val context: Context) {
  private val auto = booleanPreferencesKey("auto_check")
  private val wifi = booleanPreferencesKey("wifi_only")
  private val interval = intPreferencesKey("interval_hours")
  private val favoritesKey = stringSetPreferencesKey("favorites")
  val settings: Flow<HubSettings> =
    context.hubData.data.map {
      HubSettings(
        it[auto] ?: true,
        it[wifi] ?: false,
        (it[interval] ?: 24).coerceIn(6, 48),
        it[favoritesKey] ?: emptySet(),
      )
    }

  suspend fun update(
    autoCheck: Boolean? = null,
    wifiOnly: Boolean? = null,
    hours: Int? = null,
    favorites: Set<String>? = null,
  ) {
    context.hubData.edit { p ->
      autoCheck?.let { p[auto] = it }
      wifiOnly?.let { p[wifi] = it }
      hours?.let { p[interval] = it.coerceIn(6, 48) }
      favorites?.let { p[favoritesKey] = it }
    }
  }

  suspend fun toggleFavorite(id: String) {
    context.hubData.edit { p ->
      val cur = (p[favoritesKey] ?: emptySet()).toMutableSet()
      if (!cur.add(id)) cur.remove(id)
      p[favoritesKey] = cur
    }
  }

  suspend fun read(key: String) =
    context.hubData.data.map { it[stringPreferencesKey(key)] }.firstValue()

  suspend fun write(key: String, value: String) {
    context.hubData.edit { it[stringPreferencesKey(key)] = value }
  }

  suspend fun long(key: String) =
    context.hubData.data.map { it[longPreferencesKey(key)] }.firstValueLong()

  suspend fun writeLong(key: String, value: Long) {
    context.hubData.edit { it[longPreferencesKey(key)] = value }
  }
}

private suspend fun <T> kotlinx.coroutines.flow.Flow<T>.firstValue(): T = first()

private suspend fun kotlinx.coroutines.flow.Flow<Long?>.firstValueLong(): Long? = first()
