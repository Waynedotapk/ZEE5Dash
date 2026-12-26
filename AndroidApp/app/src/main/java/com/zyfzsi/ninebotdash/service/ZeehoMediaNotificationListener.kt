// Copyright (c) 2026 ZEE5Dash Contributors (derived from zyfzsi/NinebotDash, GPL-3.0-only)
// SPDX-License-Identifier: GPL-3.0-only

package com.zyfzsi.ninebotdash.service

import android.content.ComponentName
import android.content.Context
import android.provider.Settings
import android.service.notification.NotificationListenerService

/**
 * Lightweight system [NotificationListenerService] enabling `MediaSessionManager.getActiveSessions`
 * to read live Bluetooth lyrics (`METADATA_KEY_TITLE`), track metadata, playback progress, and
 * album art from music apps (NetEase Cloud Music, QQ Music, Apple Music, Spotify, etc.).
 *
 * Intentionally does NOT read, store, or forward regular user notifications.
 */
class ZeehoMediaNotificationListener : NotificationListenerService() {
    override fun onListenerConnected() {
        super.onListenerConnected()
        onListenerStateChanged?.invoke(true)
    }

    override fun onListenerDisconnected() {
        super.onListenerDisconnected()
        onListenerStateChanged?.invoke(false)
    }

    companion object {
        @Volatile
        var onListenerStateChanged: ((Boolean) -> Unit)? = null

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
