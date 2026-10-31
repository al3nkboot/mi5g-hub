package com.midroid.hub

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInstaller
import android.os.Build

class InstallResultReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val status = intent.getIntExtra(PackageInstaller.EXTRA_STATUS, PackageInstaller.STATUS_FAILURE)
        val message = intent.getStringExtra(PackageInstaller.EXTRA_STATUS_MESSAGE)
        when (status) {
            PackageInstaller.STATUS_PENDING_USER_ACTION -> {
                val confirm = confirmationIntent(intent) ?: return
                confirm.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                val started = runCatching { context.startActivity(confirm) }.isSuccess
                if (!started) {
                    Notifier.notify(context, CONFIRM_ID, "تثبيت التحديث", "اضغط لتأكيد التثبيت", confirm)
                }
            }
            PackageInstaller.STATUS_SUCCESS -> {
                Notifier.notify(context, CONFIRM_ID, "تم التثبيت", "اكتمل تثبيت التحديث", null)
            }
            else -> {
                Notifier.notify(
                    context,
                    CONFIRM_ID,
                    "تعذر التثبيت",
                    message ?: "رفض النظام التثبيت",
                    Intent(context, MainActivity::class.java),
                )
            }
        }
    }

    private fun confirmationIntent(intent: Intent): Intent? {
        return if (Build.VERSION.SDK_INT >= 33) {
            intent.getParcelableExtra(Intent.EXTRA_INTENT, Intent::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getParcelableExtra(Intent.EXTRA_INTENT)
        }
    }

    companion object {
        private const val CONFIRM_ID = 7001
    }
}
