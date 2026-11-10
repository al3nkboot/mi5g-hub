package com.midroid.hub.worker

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.midroid.hub.R
import com.midroid.hub.data.AppUi
import com.midroid.hub.ui.MainActivity

class HubNotifier(private val context: Context) {
  companion object {
    const val CHANNEL = "updates"
    private const val UPDATES_ID = 40
    private const val TEST_ID = 41

    /** True when the app may post notifications right now (permission + system toggle). */
    fun allowed(context: Context): Boolean {
      if (
        Build.VERSION.SDK_INT >= 33 &&
          ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
      )
        return false
      val compat = NotificationManagerCompat.from(context)
      if (!compat.areNotificationsEnabled()) return false
      if (Build.VERSION.SDK_INT >= 26) {
        val channel = context.getSystemService(NotificationManager::class.java)?.getNotificationChannel(CHANNEL)
        if (channel != null && channel.importance == NotificationManager.IMPORTANCE_NONE) return false
      }
      return true
    }

    fun ensureChannel(context: Context) {
      if (Build.VERSION.SDK_INT < 26) return
      context
        .getSystemService(NotificationManager::class.java)
        ?.createNotificationChannel(
          NotificationChannel(
            CHANNEL,
            context.getString(R.string.updates_channel),
            NotificationManager.IMPORTANCE_DEFAULT,
          )
        )
    }
  }

  private fun openApp(): PendingIntent =
    PendingIntent.getActivity(
      context,
      0,
      Intent(context, MainActivity::class.java)
        .addFlags(
          Intent.FLAG_ACTIVITY_NEW_TASK or
            Intent.FLAG_ACTIVITY_CLEAR_TOP or
            Intent.FLAG_ACTIVITY_SINGLE_TOP
        ),
      PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
    )

  private fun post(id: Int, title: String, text: String): Boolean {
    if (!allowed(context)) return false
    ensureChannel(context)
    return try {
      NotificationManagerCompat.from(context)
        .notify(
          id,
          NotificationCompat.Builder(context, CHANNEL)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setContentIntent(openApp())
            .setAutoCancel(true)
            .build(),
        )
      true
    } catch (_: SecurityException) {
      false
    }
  }

  fun notify(apps: List<AppUi>): Boolean {
    if (apps.isEmpty()) return false
    val text = apps.joinToString { "${it.entry.name} ${it.release?.tag.orEmpty()}" }
    return post(UPDATES_ID, context.getString(R.string.updates_available), text)
  }

  fun test(): Boolean =
    post(
      TEST_ID,
      context.getString(R.string.test_notification_title),
      context.getString(R.string.test_notification_text),
    )
}
