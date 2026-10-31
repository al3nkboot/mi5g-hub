package com.midroid.hub.worker

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.midroid.hub.R
import com.midroid.hub.data.AppUi

class HubNotifier(private val context: Context) {
  fun notify(apps: List<AppUi>) {
    if (
      Build.VERSION.SDK_INT >= 33 &&
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
          PackageManager.PERMISSION_GRANTED
    )
      return
    if (!NotificationManagerCompat.from(context).areNotificationsEnabled()) return
    val manager = context.getSystemService(NotificationManager::class.java)
    if (Build.VERSION.SDK_INT >= 26)
      manager.createNotificationChannel(
        NotificationChannel(
          "updates",
          context.getString(R.string.updates_channel),
          NotificationManager.IMPORTANCE_DEFAULT,
        )
      )
    val text = apps.joinToString { "${it.entry.name} ${it.release?.tag.orEmpty()}" }
    NotificationManagerCompat.from(context)
      .notify(
        40,
        NotificationCompat.Builder(context, "updates")
          .setSmallIcon(R.drawable.ic_notification)
          .setContentTitle(context.getString(R.string.updates_available))
          .setContentText(text)
          .setStyle(NotificationCompat.BigTextStyle().bigText(text))
          .setAutoCancel(true)
          .build(),
      )
  }
}
