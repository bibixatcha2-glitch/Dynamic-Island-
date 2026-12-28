package com.example.service

import android.app.Notification
import android.content.ComponentName
import android.content.Context
import android.provider.Settings
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.example.data.IslandStateBus
import com.example.model.CapturedNotification
import com.example.model.MonitoredApp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class IslandNotificationListenerService : NotificationListenerService() {
    private val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        if (sbn == null) return
        val pkg = sbn.packageName ?: return
        if (pkg == applicationContext.packageName) return
        if (sbn.isOngoing) return

        val settings = IslandStateBus.settings.value
        if (!settings.smartNotificationsEnabled) return
        if (settings.selectedApps.isNotEmpty() && pkg !in settings.selectedApps &&
            MonitoredApp.entries.any { it.packageName == pkg }
        ) {
            return
        }

        val notification = sbn.notification ?: return
        val category = notification.category
        if (category == Notification.CATEGORY_MESSAGE && !settings.showMessagesInNotif) return
        if (category == Notification.CATEGORY_CALL && !settings.showCallsInNotif) return
        if (category == Notification.CATEGORY_TRANSPORT && !settings.showMediaInNotif) return

        val extras = notification.extras ?: return
        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString()?.trim().orEmpty()
        val text = extras.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString()?.trim()
            ?: extras.getCharSequence(Notification.EXTRA_TEXT)?.toString()?.trim().orEmpty()
        if (title.isEmpty() && text.isEmpty()) return

        val knownApp = MonitoredApp.entries.find { it.packageName == pkg }
        val appLabel = knownApp?.label ?: runCatching {
            val ai = packageManager.getApplicationInfo(pkg, 0)
            packageManager.getApplicationLabel(ai).toString()
        }.getOrDefault(pkg.substringAfterLast('.'))

        IslandStateBus.addNotification(
            CapturedNotification(
                key = sbn.key,
                packageName = pkg,
                appName = appLabel,
                title = title.ifEmpty { appLabel },
                text = text.ifEmpty { "Yangi bildirishnoma" },
                timestamp = sbn.postTime,
                timeLabel = timeFormat.format(Date(sbn.postTime))
            )
        )
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        sbn?.key?.let { IslandStateBus.removeNotification(it) }
    }

    companion object {
        fun isEnabled(context: Context): Boolean {
            val enabledListeners = Settings.Secure.getString(
                context.contentResolver,
                "enabled_notification_listeners"
            ) ?: return false
            val component = ComponentName(context, IslandNotificationListenerService::class.java)
            return enabledListeners.contains(component.flattenToString()) ||
                enabledListeners.contains(component.flattenToShortString())
        }
    }
}
