// Copyright (c) 2026 ZEEHODash Contributors (derived from zyfzsi/NinebotDash, GPL-3.0-only)
// SPDX-License-Identifier: GPL-3.0-only

package com.zyfzsi.ninebotdash.service

/**
 * Pure JVM policy & state machine for universal ZEEHO AE5i power-on auto-wake casting.
 *
 * Supports three universal ignition signals without tying the app to any single controller brand:
 * 1. Stock AE5i 6.2" head-unit BLE advertisement (`ZEEHO-XXXXXX` multimedia name or EasyConn
 *    service `9F03B326-...`, strictly excluding the 24/7 always-on `0000B354` inductive T-Box).
 * 2. Any bound external controller BLE advertisement / connection (Suniu, FarDriver, Lingbo,
 *    Votol, Yanxin, APT, AUSI, SPD — all powered by the ignition ACC rail).
 * 3. Any bound Smart BMS active discharge load (`dischargePowerWatts >= 80W`, never charging).
 */
object ZeehoIgnitionWakePolicy {
    const val EASYCONN_BLE_SERVICE_UUID = "9F03B326-5D75-46F1-9A39-B71F144D1D97"
    const val ZEEHO_TBOX_INDUCTIVE_SERVICE_UUID = "0000B354-D6D8-C7EC-BDF0-EAB1BFC6BCBC"

    const val POWER_OFF_SILENCE_MS = 25_000L
    const val STREAM_DISCONNECT_AUTO_SLEEP_MS = 25_000L
    const val POST_DISCONNECT_SETTLE_MS = 5_000L
    const val BOOT_RETRY_WINDOW_MS = 45_000L
    const val MAX_BOOT_RETRIES = 6
    const val BMS_DISCHARGE_WAKE_WATTS = 80.0

    fun matchesHeadUnitBleAdvertisement(
        savedP2pName: String?,
        savedP2pMac: String?,
        advName: String?,
        advMac: String?,
        serviceUuidsUpper: Set<String>,
        macMatcher: (String, String?) -> Boolean
    ): Boolean {
        val cleanSavedName = savedP2pName?.trim().orEmpty()
        val cleanSavedMac = savedP2pMac?.trim().orEmpty()
        if (cleanSavedName.isEmpty() && cleanSavedMac.isEmpty()) return false

        val cleanAdvName = advName?.trim().orEmpty()
        if (cleanSavedName.length >= 4 && cleanAdvName.equals(cleanSavedName, ignoreCase = true)) {
            return true
        }
        if (ZEEHO_TBOX_INDUCTIVE_SERVICE_UUID in serviceUuidsUpper) {
            return false
        }
        if (EASYCONN_BLE_SERVICE_UUID in serviceUuidsUpper) {
            if (cleanAdvName.isNotEmpty() &&
                cleanSavedName.isNotEmpty() &&
                !cleanAdvName.equals(cleanSavedName, ignoreCase = true)
            ) {
                return false
            }
            if (!advMac.isNullOrBlank() && cleanSavedMac.isNotEmpty() && macMatcher(advMac, cleanSavedMac)) {
                return true
            }
            if (cleanAdvName.isEmpty()) {
                return true
            }
        }
        return false
    }

    fun matchesBoundControllerAdvertisement(
        controllerEnabled: Boolean,
        preferredControllerMac: String?,
        advMac: String?
    ): Boolean {
        val target = preferredControllerMac?.trim().orEmpty()
        val seen = advMac?.trim().orEmpty()
        return controllerEnabled && target.isNotEmpty() && seen.isNotEmpty() && target.equals(seen, ignoreCase = true)
    }

    fun isBmsDischargeWakeActive(
        bmsEnabled: Boolean,
        bmsConnected: Boolean,
        controllerConnected: Boolean,
        dischargePowerWatts: Double?
    ): Boolean {
        return bmsEnabled &&
            bmsConnected &&
            !controllerConnected &&
            dischargePowerWatts != null &&
            dischargePowerWatts >= BMS_DISCHARGE_WAKE_WATTS
    }

    /**
     * Matches paired AE5i classic Bluetooth multimedia ACL connections (`ACTION_ACL_CONNECTED`)
     * for zero-scan millisecond ignition wake when the phone connects to the head-unit audio/BT.
     */
    fun matchesClassicBtHeadUnit(
        savedP2pName: String?,
        savedHotspotSsid: String?,
        savedP2pMac: String?,
        companionMacs: List<String>,
        deviceName: String?,
        deviceMac: String?,
        macMatcher: (String, String?) -> Boolean
    ): Boolean {
        val cleanDevName = deviceName?.trim().orEmpty()
        val cleanDevMac = deviceMac?.trim().orEmpty()
        if (cleanDevName.isEmpty() && cleanDevMac.isEmpty()) return false

        val cleanSavedP2p = savedP2pName?.trim().orEmpty()
        val cleanSavedSsid = savedHotspotSsid?.trim().orEmpty()
        if (cleanSavedP2p.length >= 4 && cleanDevName.equals(cleanSavedP2p, ignoreCase = true)) {
            return true
        }
        if (cleanSavedSsid.length >= 4 && cleanDevName.equals(cleanSavedSsid, ignoreCase = true)) {
            return true
        }
        if (cleanDevMac.isNotEmpty() && companionMacs.any { it.equals(cleanDevMac, ignoreCase = true) }) {
            return true
        }
        if (cleanDevMac.isNotEmpty() && !savedP2pMac.isNullOrBlank() && macMatcher(cleanDevMac, savedP2pMac)) {
            return true
        }
        val upper = cleanDevName.uppercase()
        if (upper.startsWith("ZEEHO-") || upper.startsWith("AE5I") || upper.startsWith("AE5-")) {
            return true
        }
        return false
    }
}

class ZeehoIgnitionWakeStateMachine {
    enum class TickAction {
        NONE,
        REARMED_AFTER_POWER_OFF,
        AUTO_STOP_STREAM_TO_STANDBY
    }

    var sessionLatched: Boolean = false
        private set
    var manuallyStoppedInSession: Boolean = false
        private set
    var lastSignalSeenMs: Long = 0L
        private set
    var bootRetryCount: Int = 0
        private set
    private var p2pDisconnectedSinceMs: Long? = null
    private var disconnectCooldownUntilMs: Long = 0L

    fun onSignalObserved(
        nowMs: Long,
        canTrigger: Boolean,
        isStreaming: Boolean,
        isP2pConnecting: Boolean
    ): Boolean {
        lastSignalSeenMs = nowMs
        if (nowMs < disconnectCooldownUntilMs) {
            return false
        }
        if (!canTrigger || isStreaming || isP2pConnecting || sessionLatched || manuallyStoppedInSession) {
            return false
        }
        sessionLatched = true
        bootRetryCount = 0
        return true
    }

    fun onStreamConnected(nowMs: Long) {
        sessionLatched = true
        p2pDisconnectedSinceMs = null
        bootRetryCount = 0
        if (nowMs > lastSignalSeenMs) {
            lastSignalSeenMs = nowMs
        }
    }

    fun onManualStop(nowMs: Long) {
        sessionLatched = true
        manuallyStoppedInSession = true
        p2pDisconnectedSinceMs = null
        bootRetryCount = 0
        if (nowMs > lastSignalSeenMs) {
            lastSignalSeenMs = nowMs
        }
    }

    fun onP2pReconnectFailed(
        nowMs: Long,
        canTrigger: Boolean,
        isStreaming: Boolean
    ): Boolean {
        if (canTrigger &&
            !isStreaming &&
            sessionLatched &&
            !manuallyStoppedInSession &&
            bootRetryCount < ZeehoIgnitionWakePolicy.MAX_BOOT_RETRIES &&
            lastSignalSeenMs > 0L &&
            (nowMs - lastSignalSeenMs) <= ZeehoIgnitionWakePolicy.BOOT_RETRY_WINDOW_MS
        ) {
            bootRetryCount += 1
            return true
        }
        return false
    }

    fun onHeadUnitDisconnected(nowMs: Long) {
        sessionLatched = false
        manuallyStoppedInSession = false
        p2pDisconnectedSinceMs = null
        bootRetryCount = 0
        disconnectCooldownUntilMs = nowMs + ZeehoIgnitionWakePolicy.POST_DISCONNECT_SETTLE_MS
    }

    fun resetLatch() {
        sessionLatched = false
        manuallyStoppedInSession = false
        p2pDisconnectedSinceMs = null
        bootRetryCount = 0
        disconnectCooldownUntilMs = 0L
    }

    fun evaluatePeriodicTick(
        nowMs: Long,
        isStreaming: Boolean,
        isP2pGroupFormed: Boolean,
        isStreamConnected: Boolean,
        isControllerConnected: Boolean,
        autoWakeEnabled: Boolean
    ): TickAction {
        if (isP2pGroupFormed || isStreamConnected) {
            p2pDisconnectedSinceMs = null
            sessionLatched = true
            return TickAction.NONE
        }
        if (isStreaming) {
            if (p2pDisconnectedSinceMs == null) {
                p2pDisconnectedSinceMs = nowMs
            }
        } else {
            p2pDisconnectedSinceMs = null
        }
        // NOTE: External controller BLE (e.g. Suniu) can remain permanently powered after key-off.
        // Never let `isControllerConnected` block head-unit power-off detection or ride archiving.
        val signalSilent = lastSignalSeenMs <= 0L ||
            (nowMs - lastSignalSeenMs) >= ZeehoIgnitionWakePolicy.POWER_OFF_SILENCE_MS
        if (!signalSilent) {
            return TickAction.NONE
        }
        if (isStreaming) {
            val discDuration = nowMs - (p2pDisconnectedSinceMs ?: nowMs)
            if (discDuration >= ZeehoIgnitionWakePolicy.STREAM_DISCONNECT_AUTO_SLEEP_MS) {
                resetLatch()
                return TickAction.AUTO_STOP_STREAM_TO_STANDBY
            }
            return TickAction.NONE
        }
        if (!isStreaming && (sessionLatched || manuallyStoppedInSession)) {
            resetLatch()
            return TickAction.REARMED_AFTER_POWER_OFF
        }
        return TickAction.NONE
    }
}
