// Copyright (c) 2026 ZEE5Dash Contributors (derived from zyfzsi/NinebotDash, GPL-3.0-only)
// SPDX-License-Identifier: GPL-3.0-only

package com.zyfzsi.ninebotdash.core

import com.zyfzsi.ninebotdash.core.ble.VehicleBLETelemetry
import com.zyfzsi.ninebotdash.core.bms.BMSTelemetry
import com.zyfzsi.ninebotdash.core.controller.ExternalControllerTelemetry
import com.zyfzsi.ninebotdash.core.controller.TelemetrySourceArbiter
import com.zyfzsi.ninebotdash.core.telemetry.TelemetrySnapshot
import com.zyfzsi.ninebotdash.core.telemetry.VehicleGearSource
import com.zyfzsi.ninebotdash.core.telemetry.ZeehoEnergyAndRideTracker
import com.zyfzsi.ninebotdash.core.telemetry.ZeehoPowertrainAlertConfig
import com.zyfzsi.ninebotdash.core.telemetry.ZeehoPowertrainAlertEvaluator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ZeehoTelemetryEnhancementsTest {

    @Test
    fun externalControllerGearOptInUnlocksGearWhilePreservingDefaultUpstreamBehavior() {
        val hist = mutableListOf<Double>()
        val ctrl = ExternalControllerTelemetry(gear = 3)

        val defaultRes = TelemetrySourceArbiter.merge(
            baseGpsSnapshot = TelemetrySnapshot(),
            nowUptimeSec = 10.0,
            preferNinebotBLE = true,
            ninebotConnected = false,
            ninebotTelemetry = VehicleBLETelemetry(),
            ninebotSpeedHz = 0.0,
            controllerEnabled = true,
            useControllerSpeed = true,
            controllerConnected = true,
            controllerTelemetry = ctrl,
            controllerSpeedHz = 10.0,
            speedHistory = hist,
            lastHistoryUptimeSec = 0.0
        )
        assertFalse(defaultRes.snapshot.vehicleGear.hasData)

        val zeehoRes = TelemetrySourceArbiter.merge(
            baseGpsSnapshot = TelemetrySnapshot(),
            nowUptimeSec = 10.0,
            preferNinebotBLE = true,
            ninebotConnected = false,
            ninebotTelemetry = VehicleBLETelemetry(),
            ninebotSpeedHz = 0.0,
            controllerEnabled = true,
            useControllerSpeed = true,
            controllerConnected = true,
            controllerTelemetry = ctrl,
            controllerSpeedHz = 10.0,
            speedHistory = hist,
            lastHistoryUptimeSec = 0.0,
            allowExternalControllerGear = true
        )
        assertTrue(zeehoRes.snapshot.vehicleGear.hasData)
        assertEquals("3", zeehoRes.snapshot.vehicleGear.label)
        assertEquals(3, zeehoRes.snapshot.vehicleGear.rawValue)
        assertEquals(VehicleGearSource.EXTERNAL_CONTROLLER, zeehoRes.snapshot.vehicleGear.source)
    }

    @Test
    fun energyTrackerComputesRangeFromBmsAhAndLearnsPersistedWhPerKm() {
        val tracker = ZeehoEnergyAndRideTracker(initialLearnedWhPerKm = 28.0)
        val bms = BMSTelemetry(
            socPercent = 80,
            packVoltageVolts = 74.0,
            remainingCapacityAh = 30.0
        )

        // Cold-start range: 30Ah * 72V * 0.94 / 28.0 Wh/km = 72.51 km
        val range0 = tracker.step(
            uptimeSec = 100.0,
            isSimulated = false,
            tripDistanceKm = 0.0,
            tripDurationSec = 0.0,
            speedKmh = 0.0,
            powerWatts = 0.0,
            nominalVolts = 72,
            packVolts = 74.0,
            bmsConnected = true,
            bmsTelemetry = bms
        )
        assertNotNull(range0)
        assertEquals(72.51, range0!!, 0.25)

        // Simulate a 2.0 km ride at 36 km/h (200 seconds) drawing 1440 W -> 80 Wh consumed -> 40 Wh/km
        var t = 100.0
        var dist = 0.0
        repeat(200) {
            t += 1.0
            dist += 0.01
            tracker.step(
                uptimeSec = t,
                isSimulated = false,
                tripDistanceKm = dist,
                tripDurationSec = t - 100.0,
                speedKmh = 36.0,
                powerWatts = 1440.0,
                nominalVolts = 72,
                packVolts = 73.2,
                bmsConnected = true,
                bmsTelemetry = bms
            )
        }

        val (summary, learnedUpdated) = tracker.finishRideSession("19:45 锁车归档")
        assertNotNull(summary)
        assertTrue(learnedUpdated)
        assertEquals(2.0, summary!!.distanceKm, 0.05)
        assertEquals(80.0, summary.consumedWh, 1.0)
        assertEquals(40.0, summary.rideWhPerKm!!, 0.5)
        // EMA moved upward from 28.0 toward 40.0 (alpha = 2 / 10 = 0.20 -> 30.4 Wh/km)
        assertEquals(30.4, tracker.learnedWhPerKm, 0.2)

        // Micro-trip (<0.15 km) must not overwrite summary or pollute learned baseline
        val before = tracker.learnedWhPerKm
        tracker.step(
            uptimeSec = 400.0,
            isSimulated = false,
            tripDistanceKm = 0.0,
            tripDurationSec = 0.0,
            speedKmh = 10.0,
            powerWatts = 400.0,
            nominalVolts = 72,
            packVolts = 73.0,
            bmsConnected = true,
            bmsTelemetry = bms
        )
        tracker.step(
            uptimeSec = 405.0,
            isSimulated = false,
            tripDistanceKm = 0.05,
            tripDurationSec = 5.0,
            speedKmh = 10.0,
            powerWatts = 400.0,
            nominalVolts = 72,
            packVolts = 73.0,
            bmsConnected = true,
            bmsTelemetry = bms
        )
        val (microSummary, microLearned) = tracker.finishRideSession("20:00 结束投屏")
        assertNull(microSummary)
        assertFalse(microLearned)
        assertEquals(before, tracker.learnedWhPerKm, 0.001)
    }

    @Test
    fun powertrainAlertEvaluatorRespectsCustomThresholdsAndIsSilentWhenNormal() {
        val customCfg = ZeehoPowertrainAlertConfig(
            enabled = true,
            controllerTempWarnC = 80,
            motorTempWarnC = 105,
            batteryTempWarnC = 50,
            cellDeltaWarnMv = 80
        )

        val normalAlert = ZeehoPowertrainAlertEvaluator.evaluate(
            config = customCfg,
            controllerConnected = true,
            controllerTelemetry = ExternalControllerTelemetry(controllerTempC = 72, motorTempC = 90),
            bmsConnected = true,
            bmsTelemetry = BMSTelemetry(temperaturesC = listOf(38.0, 41.0), deltaCellMillivolts = 35)
        )
        assertNull(normalAlert)

        val hotAlert = ZeehoPowertrainAlertEvaluator.evaluate(
            config = customCfg,
            controllerConnected = true,
            controllerTelemetry = ExternalControllerTelemetry(controllerTempC = 94, motorTempC = 98),
            bmsConnected = true,
            bmsTelemetry = BMSTelemetry(temperaturesC = listOf(42.0, 52.0), deltaCellMillivolts = 115)
        )
        assertNotNull(hotAlert)
        assertTrue(hotAlert!!.isCritical)
        assertTrue(hotAlert.text.contains("控温 94°C"))
        assertTrue(hotAlert.text.contains("电池 52°C"))
        assertTrue(hotAlert.text.contains("压差 115mV"))

        val disabledAlert = ZeehoPowertrainAlertEvaluator.evaluate(
            config = customCfg.copy(enabled = false),
            controllerConnected = true,
            controllerTelemetry = ExternalControllerTelemetry(controllerTempC = 110),
            bmsConnected = true,
            bmsTelemetry = BMSTelemetry(deltaCellMillivolts = 200)
        )
        assertNull(disabledAlert)
    }
}
