// Copyright (c) 2026-2027 Waynedotapk & ZEE5Dash Contributors (GPL-3.0-only)
// SPDX-License-Identifier: GPL-3.0-only

package com.zyfzsi.ninebotdash.service

import android.annotation.SuppressLint
import android.app.PendingIntent
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager
import android.bluetooth.le.ScanFilter
import android.bluetooth.le.ScanSettings
import android.companion.AssociationInfo
import android.companion.AssociationRequest
import android.companion.BluetoothLeDeviceFilter
import android.companion.CompanionDeviceManager
import android.content.Context
import android.content.Intent
import android.content.IntentSender
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.ParcelUuid
import androidx.core.content.ContextCompat
import com.zyfzsi.ninebotdash.ble.AndroidBleTransport
import java.util.Locale
import java.util.UUID
import java.util.regex.Pattern

/**
 * Android Companion Device Manager helper granting ZEE5Dash OS-level background wake and
 * foreground-service launch exemptions on Android 8–16 / ColorOS without root or permanent
 * standby notifications.
 */
object ZeehoCompanionHelper {
    private const val PREFS_NAME = "ninebotdash_prefs"
    private const val KEY_COMPANION_MAC = "nd_zeeho_companion_mac"
    private const val KEY_COMPANION_NAME = "nd_zeeho_companion_name"

    fun isSupported(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return false
        return runCatching {
            context.getSystemService(CompanionDeviceManager::class.java) != null
        }.getOrDefault(false)
    }

    fun associatedAddresses(context: Context): List<String> {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return emptyList()
        val cdm = runCatching {
            context.getSystemService(CompanionDeviceManager::class.java)
        }.getOrNull() ?: return emptyList()
        val out = LinkedHashSet<String>()
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                cdm.myAssociations.forEach { info ->
                    val mac = info.deviceMacAddress?.toString()?.trim()?.uppercase(Locale.US)
                    if (!mac.isNullOrBlank()) out.add(mac)
                }
            } else {
                @Suppress("DEPRECATION")
                cdm.associations.forEach { mac ->
                    val clean = mac.trim().uppercase(Locale.US)
                    if (clean.isNotBlank()) out.add(clean)
                }
            }
        }
        return out.toList()
    }

    fun isAssociated(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return false
        val cdm = runCatching {
            context.getSystemService(CompanionDeviceManager::class.java)
        }.getOrNull() ?: return false
        return runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                cdm.myAssociations.isNotEmpty()
            } else {
                @Suppress("DEPRECATION")
                cdm.associations.isNotEmpty()
            }
        }.getOrDefault(false)
    }

    fun boundSummary(context: Context): String? {
        if (!isAssociated(context)) return null
        val addrs = associatedAddresses(context)
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val savedName = prefs.getString(KEY_COMPANION_NAME, null)?.takeIf { it.isNotBlank() }
        val mac = addrs.firstOrNull() ?: prefs.getString(KEY_COMPANION_MAC, null)?.takeIf { it.isNotBlank() }
        return when {
            savedName != null && mac != null -> "$savedName ($mac)"
            mac != null -> mac
            savedName != null -> savedName
            else -> "AE5i 车机已绑定"
        }
    }

    fun recordAssociationMeta(context: Context, mac: String?, name: String?) {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().apply {
            if (!mac.isNullOrBlank()) putString(KEY_COMPANION_MAC, mac.trim().uppercase(Locale.US))
            if (!name.isNullOrBlank()) putString(KEY_COMPANION_NAME, name.trim())
        }.apply()
    }

    fun ensurePresenceObservation(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return
        val cdm = runCatching {
            context.getSystemService(CompanionDeviceManager::class.java)
        }.getOrNull() ?: return
        val addrs = associatedAddresses(context)
        for (mac in addrs) {
            runCatching {
                @Suppress("DEPRECATION")
                cdm.startObservingDevicePresence(mac)
            }
        }
    }

    fun requestAssociation(
        context: Context,
        savedP2pName: String?,
        onIntentSenderReady: (IntentSender) -> Unit,
        onAssociated: (summary: String) -> Unit,
        onError: (String) -> Unit
    ) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            onError("当前 Android 版本低于 8.0，不支持伴侣设备绑定")
            return
        }
        val cdm = runCatching {
            context.getSystemService(CompanionDeviceManager::class.java)
        }.getOrNull()
        if (cdm == null) {
            onError("当前设备未提供 CompanionDeviceManager 系统服务")
            return
        }

        val reqBuilder = AssociationRequest.Builder()
        // Do NOT call setDeviceProfile(...) — automotive/watch profiles require privileged permissions
        // on sideloaded APKs and throw SecurityException. Default unprofiled association works universally.
        val zeehoNameFilter = BluetoothLeDeviceFilter.Builder()
            .setNamePattern(Pattern.compile("(?i).*(ZEEHO|AE5|CFMOTO|MOTOPLAY).*"))
            .build()
        reqBuilder.addDeviceFilter(zeehoNameFilter)

        val easyConnFilter = BluetoothLeDeviceFilter.Builder()
            .setScanFilter(
                ScanFilter.Builder()
                    .setServiceUuid(ParcelUuid(UUID.fromString(ZeehoIgnitionWakePolicy.EASYCONN_BLE_SERVICE_UUID)))
                    .build()
            )
            .build()
        reqBuilder.addDeviceFilter(easyConnFilter)

        val cleanSaved = savedP2pName?.trim().orEmpty()
        if (cleanSaved.length >= 4 && !cleanSaved.contains("ZEEHO", ignoreCase = true) && !cleanSaved.contains("AE5", ignoreCase = true)) {
            val customFilter = BluetoothLeDeviceFilter.Builder()
                .setNamePattern(Pattern.compile(Pattern.quote(cleanSaved), Pattern.CASE_INSENSITIVE))
                .build()
            reqBuilder.addDeviceFilter(customFilter)
        }

        val request = reqBuilder.build()
        val cb = object : CompanionDeviceManager.Callback() {
            @Deprecated("Deprecated in API 33")
            override fun onDeviceFound(chooserLauncher: IntentSender) {
                onIntentSenderReady(chooserLauncher)
            }

            override fun onAssociationPending(intentSender: IntentSender) {
                onIntentSenderReady(intentSender)
            }

            override fun onAssociationCreated(associationInfo: AssociationInfo) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    val mac = associationInfo.deviceMacAddress?.toString()?.uppercase(Locale.US)
                    val disp = associationInfo.displayName?.toString()
                    recordAssociationMeta(context, mac, disp)
                    ensurePresenceObservation(context)
                    onAssociated(boundSummary(context) ?: mac ?: "AE5i 车机")
                }
            }

            override fun onFailure(error: CharSequence?) {
                onError(error?.toString()?.ifBlank { "未发现附近的 AE5i 车机蓝牙，请确认车机已开机亮屏" } ?: "伴侣绑定失败")
            }
        }

        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                cdm.associate(request, ContextCompat.getMainExecutor(context), cb)
            } else {
                @Suppress("DEPRECATION")
                cdm.associate(request, cb, Handler(Looper.getMainLooper()))
            }
        }.onFailure { e ->
            onError(e.message ?: e.javaClass.simpleName)
        }
    }

    fun disassociateAll(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return false
        val cdm = runCatching {
            context.getSystemService(CompanionDeviceManager::class.java)
        }.getOrNull() ?: return false
        var removed = false
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                cdm.myAssociations.forEach { info ->
                    val mac = info.deviceMacAddress?.toString()
                    if (!mac.isNullOrBlank()) {
                        runCatching {
                            @Suppress("DEPRECATION")
                            cdm.stopObservingDevicePresence(mac)
                        }
                    }
                    runCatching { cdm.disassociate(info.id) }
                    removed = true
                }
            } else {
                @Suppress("DEPRECATION")
                cdm.associations.forEach { mac ->
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        runCatching { cdm.stopObservingDevicePresence(mac) }
                    }
                    @Suppress("DEPRECATION")
                    runCatching { cdm.disassociate(mac) }
                    removed = true
                }
            }
        }
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .remove(KEY_COMPANION_MAC)
            .remove(KEY_COMPANION_NAME)
            .apply()
        return removed
    }
}

/**
 * Registers hardware-offloaded BLE [PendingIntent] scans directly with the Android Bluetooth stack
 * so ZEE5Dash wakes automatically when the AE5i head-unit powers on even after process death,
 * recents swipe-away, or phone reboot (0 running process, 0 permanent notification).
 */
object ZeehoSystemBleScanRegistrar {
    const val ACTION_BLE_IGNITION_FOUND = "com.zeehodash.app.action.BLE_IGNITION_FOUND"
    private const val PREFS_NAME = "ninebotdash_prefs"
    private const val P2P_PREFS_NAME = "ninebotdash_p2p"
    private const val PENDING_INTENT_REQ_CODE = 5091
    private val EASYCONN_PARCEL_UUID = ParcelUuid(UUID.fromString(ZeehoIgnitionWakePolicy.EASYCONN_BLE_SERVICE_UUID))

    private fun buildExplicitPendingIntent(context: Context): PendingIntent {
        // Android 14+ (targetSdk 34+) requires explicit ComponentName + package whenever FLAG_MUTABLE is used,
        // and BluetoothLeScanner.startScan(..., PendingIntent) requires FLAG_MUTABLE to attach ScanResults.
        val appCtx = context.applicationContext
        val intent = Intent(appCtx, ZeehoWakeBroadcastReceiver::class.java).apply {
            action = ACTION_BLE_IGNITION_FOUND
            `package` = appCtx.packageName
        }
        val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
        } else {
            PendingIntent.FLAG_UPDATE_CURRENT
        }
        return PendingIntent.getBroadcast(appCtx, PENDING_INTENT_REQ_CODE, intent, flags)
    }

    @SuppressLint("MissingPermission")
    fun syncSystemPendingIntentScan(context: Context): Boolean {
        val appCtx = context.applicationContext
        val prefs = appCtx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val p2pPrefs = appCtx.getSharedPreferences(P2P_PREFS_NAME, Context.MODE_PRIVATE)
        val autoWakeEnabled = prefs.getBoolean("nd_zeeho_auto_wake_power", true)
        val btManager = appCtx.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
        val adapter = btManager?.adapter
        val scanner = adapter?.bluetoothLeScanner
        val pi = buildExplicitPendingIntent(appCtx)

        if (!autoWakeEnabled) {
            if (scanner != null && adapter.isEnabled && AndroidBleTransport.hasPermissions(appCtx)) {
                runCatching { scanner.stopScan(pi) }
            }
            return false
        }
        if (scanner == null || !adapter.isEnabled || !AndroidBleTransport.hasPermissions(appCtx)) {
            return false
        }

        val savedP2pName = p2pPrefs.getString("last_p2p_name", null)?.trim().orEmpty()
        val savedP2pMac = p2pPrefs.getString("last_p2p_mac", null)?.trim().orEmpty()
        val savedHotspotSsid = prefs.getString("ae5i_hotspot_ssid", null)?.trim().orEmpty()
        val ctrlAssist = prefs.getBoolean("nd_zeeho_wake_ctrl_assist", false)
        val ctrlMac = prefs.getString("nd_ext_ctrl_device_id", null)?.trim()?.uppercase(Locale.US).orEmpty()
        val hasCompanion = ZeehoCompanionHelper.isAssociated(appCtx)

        val filters = ArrayList<ScanFilter>(4)
        if (savedP2pName.length >= 4) {
            filters.add(ScanFilter.Builder().setDeviceName(savedP2pName).build())
        }
        if (savedHotspotSsid.length >= 4 && !savedHotspotSsid.equals(savedP2pName, ignoreCase = true)) {
            filters.add(ScanFilter.Builder().setDeviceName(savedHotspotSsid).build())
        }
        if (savedP2pName.isNotEmpty() || savedP2pMac.isNotEmpty() || savedHotspotSsid.isNotEmpty() || hasCompanion) {
            filters.add(ScanFilter.Builder().setServiceUuid(EASYCONN_PARCEL_UUID).build())
        }
        if (ctrlAssist && BluetoothAdapter.checkBluetoothAddress(ctrlMac)) {
            filters.add(ScanFilter.Builder().setDeviceAddress(ctrlMac).build())
        }
        if (filters.isEmpty()) {
            runCatching { scanner.stopScan(pi) }
            return false
        }

        val settings = ScanSettings.Builder()
            .setScanMode(ScanSettings.SCAN_MODE_BALANCED)
            .setCallbackType(ScanSettings.CALLBACK_TYPE_ALL_MATCHES)
            .setMatchMode(ScanSettings.MATCH_MODE_AGGRESSIVE)
            .build()

        return runCatching {
            scanner.stopScan(pi)
            scanner.startScan(filters, settings, pi) == 0
        }.getOrDefault(false)
    }

    @SuppressLint("MissingPermission")
    fun stopSystemPendingIntentScan(context: Context) {
        val appCtx = context.applicationContext
        val btManager = appCtx.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
        val adapter = btManager?.adapter ?: return
        if (!adapter.isEnabled || !AndroidBleTransport.hasPermissions(appCtx)) return
        val scanner = adapter.bluetoothLeScanner ?: return
        runCatching { scanner.stopScan(buildExplicitPendingIntent(appCtx)) }
    }
}
