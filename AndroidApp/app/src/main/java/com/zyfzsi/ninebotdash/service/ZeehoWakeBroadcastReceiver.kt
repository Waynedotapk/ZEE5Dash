// Copyright (c) 2026-2027 Waynedotapk & ZEE5Dash Contributors (GPL-3.0-only)
// SPDX-License-Identifier: GPL-3.0-only

package com.zyfzsi.ninebotdash.service

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.le.BluetoothLeScanner
import android.bluetooth.le.ScanResult
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import com.zyfzsi.ninebotdash.stream.NinebotP2pManager
import java.util.Locale

/**
 * System-level wake receiver handling:
 * 1. Phone boot / app update / Bluetooth enable -> re-arms chip-offloaded PendingIntent BLE scan
 *    and CompanionDeviceManager presence observation automatically.
 * 2. Chip-offloaded BLE PendingIntent match (`ACTION_BLE_IGNITION_FOUND`) -> wakes cold/killed process.
 * 3. Paired AE5i classic Bluetooth `ACTION_ACL_CONNECTED` -> zero-scan millisecond ignition wake.
 */
class ZeehoWakeBroadcastReceiver : BroadcastReceiver() {

    companion object {
        private const val PREFS_NAME = "ninebotdash_prefs"
        private const val P2P_PREFS_NAME = "ninebotdash_p2p"
    }

    @SuppressLint("MissingPermission")
    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        val appCtx = context.applicationContext
        val prefs = appCtx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val autoWakeEnabled = prefs.getBoolean("nd_zeeho_auto_wake_power", true)

        when (action) {
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_MY_PACKAGE_REPLACED -> {
                if (autoWakeEnabled) {
                    ZeehoCompanionHelper.ensurePresenceObservation(appCtx)
                    ZeehoSystemBleScanRegistrar.syncSystemPendingIntentScan(appCtx)
                }
            }

            BluetoothAdapter.ACTION_STATE_CHANGED -> {
                val state = intent.getIntExtra(BluetoothAdapter.EXTRA_STATE, BluetoothAdapter.ERROR)
                if (state == BluetoothAdapter.STATE_ON && autoWakeEnabled) {
                    ZeehoCompanionHelper.ensurePresenceObservation(appCtx)
                    ZeehoSystemBleScanRegistrar.syncSystemPendingIntentScan(appCtx)
                }
            }

            BluetoothDevice.ACTION_ACL_CONNECTED -> {
                if (!autoWakeEnabled) return
                val device: BluetoothDevice? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE, BluetoothDevice::class.java)
                } else {
                    @Suppress("DEPRECATION")
                    intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE)
                }
                if (device == null) return
                val devName = runCatching { device.name }.getOrNull()
                val devMac = runCatching { device.address }.getOrNull()
                val p2pPrefs = appCtx.getSharedPreferences(P2P_PREFS_NAME, Context.MODE_PRIVATE)
                val savedP2pName = p2pPrefs.getString("last_p2p_name", null)
                val savedP2pMac = p2pPrefs.getString("last_p2p_mac", null)
                val savedSsid = prefs.getString("ae5i_hotspot_ssid", null)
                val companionMacs = ZeehoCompanionHelper.associatedAddresses(appCtx)
                if (ZeehoIgnitionWakePolicy.matchesClassicBtHeadUnit(
                        savedP2pName = savedP2pName,
                        savedHotspotSsid = savedSsid,
                        savedP2pMac = savedP2pMac,
                        companionMacs = companionMacs,
                        deviceName = devName,
                        deviceMac = devMac,
                        macMatcher = NinebotP2pManager::macMatchesVehicleBle
                    )
                ) {
                    DashboardRuntime.get(appCtx)
                        .onSystemWakeSignal("车机经典蓝牙秒连 (${devName ?: devMac ?: "ZEEHO"})")
                }
            }

            ZeehoSystemBleScanRegistrar.ACTION_BLE_IGNITION_FOUND -> {
                if (!autoWakeEnabled) return
                val results: List<ScanResult> = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    intent.getParcelableArrayListExtra(BluetoothLeScanner.EXTRA_LIST_SCAN_RESULT, ScanResult::class.java)
                } else {
                    @Suppress("DEPRECATION")
                    intent.getParcelableArrayListExtra(BluetoothLeScanner.EXTRA_LIST_SCAN_RESULT)
                }.orEmpty()
                if (results.isEmpty()) return

                val p2pPrefs = appCtx.getSharedPreferences(P2P_PREFS_NAME, Context.MODE_PRIVATE)
                val savedP2pName = p2pPrefs.getString("last_p2p_name", null)
                val savedP2pMac = p2pPrefs.getString("last_p2p_mac", null)
                val savedSsid = prefs.getString("ae5i_hotspot_ssid", null)
                val ctrlAssist = prefs.getBoolean("nd_zeeho_wake_ctrl_assist", false)
                val ctrlMac = prefs.getString("nd_ext_ctrl_device_id", null)

                for (r in results) {
                    val advMac = r.device?.address
                    val advName = r.scanRecord?.deviceName?.takeIf { it.isNotBlank() }
                        ?: runCatching { r.device?.name }.getOrNull()
                    val uuids = r.scanRecord?.serviceUuids
                        ?.map { it.uuid.toString().uppercase(Locale.US) }
                        ?.toSet()
                        ?: emptySet()
                    val headUnitMatch = ZeehoIgnitionWakePolicy.matchesHeadUnitBleAdvertisement(
                        savedP2pName = savedP2pName ?: savedSsid,
                        savedP2pMac = savedP2pMac,
                        advName = advName,
                        advMac = advMac,
                        serviceUuidsUpper = uuids,
                        macMatcher = NinebotP2pManager::macMatchesVehicleBle
                    )
                    if (headUnitMatch) {
                        DashboardRuntime.get(appCtx)
                            .onSystemWakeSignal("系统芯片托管蓝牙唤醒 (${advName ?: savedP2pName ?: "ZEEHO"})")
                        return
                    }
                    if (ZeehoIgnitionWakePolicy.matchesBoundControllerAdvertisement(
                            controllerEnabled = ctrlAssist,
                            preferredControllerMac = ctrlMac,
                            advMac = advMac
                        )
                    ) {
                        DashboardRuntime.get(appCtx)
                            .onSystemWakeSignal("系统芯片托管控制器唤醒")
                        return
                    }
                }
            }
        }
    }
}
