// Copyright (c) 2026 ZEEHODash Contributors (derived from zyfzsi/NinebotDash, GPL-3.0-only)
// SPDX-License-Identifier: GPL-3.0-only

package com.zyfzsi.ninebotdash

import com.zyfzsi.ninebotdash.service.ZeehoIgnitionWakeMonitor
import com.zyfzsi.ninebotdash.service.ZeehoIgnitionWakePolicy
import com.zyfzsi.ninebotdash.service.ZeehoIgnitionWakeStateMachine
import com.zyfzsi.ninebotdash.service.ZeehoIgnitionWakeStateMachine.TickAction
import com.zyfzsi.ninebotdash.stream.NinebotP2pManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ZeehoIgnitionWakePolicyTest {

    @Test
    fun headUnitBleMatchesBoundNameAndRejectsTboxOrNeighborBike() {
        // Exact bound AE5i 6.2" multimedia head-unit BLE name matches (100% stock bike, no controller needed).
        assertTrue(
            ZeehoIgnitionWakePolicy.matchesHeadUnitBleAdvertisement(
                savedP2pName = "ZEEHO-20315a",
                savedP2pMac = "AA:BB:CC:11:22:33",
                advName = "ZEEHO-20315a",
                advMac = "AA:BB:CC:11:22:34",
                serviceUuidsUpper = emptySet(),
                macMatcher = NinebotP2pManager::macMatchesVehicleBle
            )
        )
        // Always-on 24/7 inductive-unlock T-Box (B354) without matching head-unit name MUST NOT wake!
        assertFalse(
            ZeehoIgnitionWakePolicy.matchesHeadUnitBleAdvertisement(
                savedP2pName = "ZEEHO-20315a",
                savedP2pMac = "AA:BB:CC:11:22:33",
                advName = "CFMOTO-TBOX",
                advMac = "AA:BB:CC:11:22:34",
                serviceUuidsUpper = setOf(
                    ZeehoIgnitionWakePolicy.ZEEHO_TBOX_INDUCTIVE_SERVICE_UUID,
                    ZeehoIgnitionWakePolicy.EASYCONN_BLE_SERVICE_UUID
                ),
                macMatcher = NinebotP2pManager::macMatchesVehicleBle
            )
        )
        // Neighbor's AE5i broadcasting EasyConn UUID with a different name MUST NOT wake!
        assertFalse(
            ZeehoIgnitionWakePolicy.matchesHeadUnitBleAdvertisement(
                savedP2pName = "ZEEHO-20315a",
                savedP2pMac = "AA:BB:CC:11:22:33",
                advName = "ZEEHO-999999",
                advMac = "11:22:33:44:55:66",
                serviceUuidsUpper = setOf(ZeehoIgnitionWakePolicy.EASYCONN_BLE_SERVICE_UUID),
                macMatcher = NinebotP2pManager::macMatchesVehicleBle
            )
        )
    }

    @Test
    fun boundControllerAndBmsDischargeSignalsWorkAcrossAllBrands() {
        assertTrue(
            ZeehoIgnitionWakePolicy.matchesBoundControllerAdvertisement(
                controllerEnabled = true,
                preferredControllerMac = "11:22:33:AA:BB:CC",
                advMac = "11:22:33:aa:bb:cc"
            )
        )
        assertFalse(
            ZeehoIgnitionWakePolicy.matchesBoundControllerAdvertisement(
                controllerEnabled = true,
                preferredControllerMac = "11:22:33:AA:BB:CC",
                advMac = "99:88:77:66:55:44"
            )
        )
        // BMS charging (-350W) or parked idle (5W) never triggers; active discharge >= 80W triggers.
        assertFalse(
            ZeehoIgnitionWakePolicy.isBmsDischargeWakeActive(
                bmsEnabled = true,
                bmsConnected = true,
                controllerConnected = false,
                dischargePowerWatts = -350.0
            )
        )
        assertFalse(
            ZeehoIgnitionWakePolicy.isBmsDischargeWakeActive(
                bmsEnabled = true,
                bmsConnected = true,
                controllerConnected = false,
                dischargePowerWatts = 5.0
            )
        )
        assertTrue(
            ZeehoIgnitionWakePolicy.isBmsDischargeWakeActive(
                bmsEnabled = true,
                bmsConnected = true,
                controllerConnected = false,
                dischargePowerWatts = 120.0
            )
        )
    }

    @Test
    fun stateMachineLatchesPerRideRetriesColdBootAndAutoSleepsOnPowerOff() {
        val sm = ZeehoIgnitionWakeStateMachine()

        // 1. Key ON: controller wakes first, latches session.
        assertTrue(sm.onSignalObserved(nowMs = 1_000L, canTrigger = true, isStreaming = false, isP2pConnecting = false))
        assertFalse(sm.onSignalObserved(nowMs = 2_000L, canTrigger = true, isStreaming = false, isP2pConnecting = false))

        // 2. AE5i screen still booting: allows up to MAX_BOOT_RETRIES (6) boot retries within 45s window.
        for (i in 1..ZeehoIgnitionWakePolicy.MAX_BOOT_RETRIES) {
            assertTrue(sm.onP2pReconnectFailed(nowMs = 1_000L + i * 5_000L, canTrigger = true, isStreaming = false))
        }
        assertFalse(sm.onP2pReconnectFailed(nowMs = 35_000L, canTrigger = true, isStreaming = false))

        // 3. Stream connects, then user manually stops while bike stays ON -> must NOT re-trigger.
        sm.onStreamConnected(nowMs = 40_000L)
        sm.onManualStop(nowMs = 50_000L)
        assertFalse(sm.onSignalObserved(nowMs = 51_000L, canTrigger = true, isStreaming = false, isP2pConnecting = false))

        // 4. Bike powers off for 25s -> re-arms for next ride.
        assertEquals(
            TickAction.REARMED_AFTER_POWER_OFF,
            sm.evaluatePeriodicTick(
                nowMs = 76_000L,
                isStreaming = false,
                isP2pGroupFormed = false,
                isStreamConnected = false,
                isControllerConnected = false,
                autoWakeEnabled = true
            )
        )
        assertTrue(sm.onSignalObserved(nowMs = 80_000L, canTrigger = true, isStreaming = false, isP2pConnecting = false))

        // 5. Riding -> lock bike (even if Suniu controller BLE stays connected 24/7!)
        // After 25s P2P disconnect + 25s head-unit signal silence -> auto-stop to standby!
        sm.onStreamConnected(nowMs = 85_000L)
        assertEquals(
            TickAction.NONE,
            sm.evaluatePeriodicTick(
                nowMs = 90_000L,
                isStreaming = true,
                isP2pGroupFormed = false,
                isStreamConnected = false,
                isControllerConnected = true,
                autoWakeEnabled = true
            )
        )
        assertEquals(
            TickAction.AUTO_STOP_STREAM_TO_STANDBY,
            sm.evaluatePeriodicTick(
                nowMs = 116_000L,
                isStreaming = true,
                isP2pGroupFormed = false,
                isStreamConnected = false,
                isControllerConnected = true,
                autoWakeEnabled = true
            )
        )
        // Re-armed immediately after auto-sleep for the next ride!
        assertTrue(sm.onSignalObserved(nowMs = 200_000L, canTrigger = true, isStreaming = false, isP2pConnecting = false))
    }

    @Test
    fun controllerWakeAssistIsDecoupledByDefaultAndHeadUnitDisconnectSettlesCleanly() {
        val defaultCfg = ZeehoIgnitionWakeMonitor.WakeConfig(
            enabled = true,
            isZeehoP2pMode = true,
            savedP2pName = "ZEEHO-20315a",
            savedP2pMac = "AA:BB:CC:11:22:33",
            controllerEnabled = true,
            controllerMac = "11:22:33:AA:BB:CC",
            bmsEnabled = true
        )
        // Default: controllerAssistEnabled == false -> controller & BMS decoupled from wake!
        assertFalse(defaultCfg.controllerAssistEnabled)
        assertFalse(defaultCfg.effectiveControllerWakeEnabled)
        assertFalse(defaultCfg.effectiveBmsWakeEnabled)
        assertTrue(defaultCfg.shouldKeepStandbyService)

        // Without saved head unit, controller alone does NOT keep standby alive when assist is off.
        val noHeadUnitDefault = defaultCfg.copy(savedP2pName = null, savedP2pMac = null)
        assertFalse(noHeadUnitDefault.shouldKeepStandbyService)

        // Opt-in supplementary controller assist enables controller/BMS wake.
        val assistCfg = defaultCfg.copy(controllerAssistEnabled = true)
        assertTrue(assistCfg.effectiveControllerWakeEnabled)
        assertTrue(assistCfg.effectiveBmsWakeEnabled)
        assertTrue(noHeadUnitDefault.copy(controllerAssistEnabled = true).shouldKeepStandbyService)

        // Head-unit disconnect clears latch, suppresses trailing BLE frames for 5s, then re-arms.
        val sm = ZeehoIgnitionWakeStateMachine()
        assertTrue(sm.onSignalObserved(nowMs = 1_000L, canTrigger = true, isStreaming = false, isP2pConnecting = false))
        sm.onStreamConnected(nowMs = 4_000L)
        sm.onHeadUnitDisconnected(nowMs = 10_000L)
        assertFalse(sm.sessionLatched)
        assertFalse(sm.onSignalObserved(nowMs = 12_000L, canTrigger = true, isStreaming = false, isP2pConnecting = false))
        assertTrue(sm.onSignalObserved(nowMs = 15_100L, canTrigger = true, isStreaming = false, isP2pConnecting = false))
    }
}
