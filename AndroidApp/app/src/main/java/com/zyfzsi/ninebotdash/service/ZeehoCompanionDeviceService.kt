// Copyright (c) 2026-2027 Waynedotapk & ZEE5Dash Contributors (GPL-3.0-only)
// SPDX-License-Identifier: GPL-3.0-only

package com.zyfzsi.ninebotdash.service

import android.companion.AssociationInfo
import android.companion.CompanionDeviceService
import android.os.Build
import androidx.annotation.RequiresApi

/**
 * OS-bound companion service invoked directly by Android's CompanionDeviceManager whenever the
 * associated ZEEHO AE5i head-unit powers on nearby — even if ZEE5Dash was swiped away or the
 * phone just rebooted. Grants full Android 12–16 / ColorOS foreground-service startup exemption.
 */
@RequiresApi(Build.VERSION_CODES.S)
class ZeehoCompanionDeviceService : CompanionDeviceService() {

    @Deprecated("Deprecated in API 33")
    override fun onDeviceAppeared(address: String) {
        super.onDeviceAppeared(address)
        DashboardRuntime.get(applicationContext)
            .onSystemWakeSignal("伴侣设备感知 AE5i 上电 ($address)")
    }

    override fun onDeviceAppeared(associationInfo: AssociationInfo) {
        super.onDeviceAppeared(associationInfo)
        val label = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            associationInfo.displayName?.toString()?.takeIf { it.isNotBlank() }
                ?: associationInfo.deviceMacAddress?.toString()
                ?: "AE5i"
        } else {
            "AE5i"
        }
        DashboardRuntime.get(applicationContext)
            .onSystemWakeSignal("伴侣设备感知 AE5i 上电 ($label)")
    }

    @Deprecated("Deprecated in API 33")
    override fun onDeviceDisappeared(address: String) {
        super.onDeviceDisappeared(address)
        DashboardRuntime.get(applicationContext)
            .appendLog("伴侣设备信号离开 ($address)", "WAKE")
    }

    override fun onDeviceDisappeared(associationInfo: AssociationInfo) {
        super.onDeviceDisappeared(associationInfo)
        val label = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            associationInfo.deviceMacAddress?.toString() ?: "AE5i"
        } else {
            "AE5i"
        }
        DashboardRuntime.get(applicationContext)
            .appendLog("伴侣设备信号离开 ($label)", "WAKE")
    }
}
