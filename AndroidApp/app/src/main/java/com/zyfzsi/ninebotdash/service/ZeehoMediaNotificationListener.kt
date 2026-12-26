// Copyright (c) 2026 ZEE5Dash Contributors (derived from zyfzsi/NinebotDash, GPL-3.0-only)
// SPDX-License-Identifier: GPL-3.0-only

package com.zyfzsi.ninebotdash.service

import android.app.Notification
import android.content.ComponentName
import android.content.Context
import android.provider.Settings
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification

/**
 * Lightweight system [NotificationListenerService] enabling:
 * 1. `MediaSessionManager.getActiveSessions` access for track metadata, progress, and album art.
 * 2. Real-time interception of music players' live lyric notification updates (`notification.tickerText`
 *    / Flyme-ColorOS status-bar & Fluid Cloud lyric flags / media notification updates).
 *
 * Intentionally ignores regular non-media user notifications.
 */
class ZeehoMediaNotificationListener : NotificationListenerService() {

    data class MediaNotificationEvent(
        val packageName: String,
        val tickerText: String,
        val extraTitle: String,
        val extraText: String,
        val flags: Int,
        val hasMediaSessionToken: Boolean,
        val isTransportCategory: Boolean
    )

    override fun onListenerConnected() {
        super.onListenerConnected()
        onListenerStateChanged?.invoke(true)
    }

    override fun onListenerDisconnected() {
        super.onListenerDisconnected()
        onListenerStateChanged?.invoke(false)
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        if (sbn == null) return
        val n = sbn.notification ?: return
        val extras = n.extras
        val hasMediaToken = extras?.containsKey(Notification.EXTRA_MEDIA_SESSION) == true
        val isTransport = n.category == Notification.CATEGORY_TRANSPORT
        val flags = n.flags
        val hasLyricTickerFlag = (flags and FLAG_ALWAYS_SHOW_TICKER) != 0 ||
            (flags and FLAG_ONLY_UPDATE_TICKER) != 0
        val ticker = n.tickerText?.toString()?.trim().orEmpty()
        val isActivePkg = sbn.packageName.equals(activeMediaPackageName, ignoreCase = true)

        if (!isActivePkg && !hasMediaToken && !isTransport && !hasLyricTickerFlag) {
            return
        }

        val extraTitle = extras?.getCharSequence(Notification.EXTRA_TITLE)?.toString()?.trim().orEmpty()
        val extraText = extras?.getCharSequence(Notification.EXTRA_TEXT)?.toString()?.trim().orEmpty()

        onMediaNotificationPosted?.invoke(
            MediaNotificationEvent(
                packageName = sbn.packageName,
                tickerText = ticker,
                extraTitle = extraTitle,
                extraText = extraText,
                flags = flags,
                hasMediaSessionToken = hasMediaToken,
                isTransportCategory = isTransport
            )
        )
    }

    companion object {
        /** Flyme / ColorOS / HyperOS status-bar & Fluid Cloud live-lyric ticker flags. */
        const val FLAG_ALWAYS_SHOW_TICKER = 0x01000000
        const val FLAG_ONLY_UPDATE_TICKER = 0x02000000

        @Volatile
        var activeMediaPackageName: String? = null

        @Volatile
        var onListenerStateChanged: ((Boolean) -> Unit)? = null

        @Volatile
        var onMediaNotificationPosted: ((MediaNotificationEvent) -> Unit)? = null

        fun componentName(context: Context): ComponentName =
            ComponentName(context.applicationContext, ZeehoMediaNotificationListener::class.java)

        fun isPermissionGranted(context: Context): Boolean {
            val flat = Settings.Secure.getString(
                context.applicationContext.contentResolver,
                "enabled_notification_listeners"
            ) ?: return false
            val target = componentName(context).flattenToString()
            val shortTarget = componentName(context).flattenToShortString()
            return flat.split(':').any { entry ->
                val clean = entry.trim()
                clean.equals(target, ignoreCase = true) || clean.equals(shortTarget, ignoreCase = true)
            }
        }
    }
}
