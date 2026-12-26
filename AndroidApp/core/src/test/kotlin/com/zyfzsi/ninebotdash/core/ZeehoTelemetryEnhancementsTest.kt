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
import com.zyfzsi.ninebotdash.core.telemetry.ZeehoRideEndDetector
import com.zyfzsi.ninebotdash.core.telemetry.ZeehoRideRecord
import com.zyfzsi.ninebotdash.core.telemetry.ZeehoRideRecordCodec
import com.zyfzsi.ninebotdash.core.telemetry.ZeehoRideStats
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

        val (summary, learnedUpdated) = tracker.finishRideSession("19:45 锁车归档", endedAtEpochMs = 1_730_000_500_000L)
        assertNotNull(summary)
        assertTrue(learnedUpdated)
        assertEquals(2.0, summary!!.distanceKm, 0.05)
        assertEquals(80.0, summary.consumedWh, 1.0)
        assertEquals(40.0, summary.rideWhPerKm!!, 0.5)
        assertEquals(80, summary.endSocPercent)
        assertNotNull(summary.endRangeKm)
        assertEquals(1_730_000_500_000L, summary.endedAtEpochMs)
        // Idempotent second finish call returns null
        assertNull(tracker.finishRideSession("duplicate", endedAtEpochMs = 1_730_000_501_000L).first)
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

    @Test
    fun rideRecordCodecStatsAndNonStreamingEndDetectorWorkCorrectly() {
        val r1 = ZeehoRideRecord(
            id = 1_730_000_100_000L,
            startedAtEpochMs = 1_730_000_000_000L,
            endedAtEpochMs = 1_730_000_100_000L,
            distanceKm = 5.0,
            durationSec = 600.0,
            avgSpeedKmh = 30.0,
            maxSpeedKmh = 62.0,
            peakPowerWatts = 4100.0,
            consumedWh = 150.0,
            rideWhPerKm = 30.0,
            endSocPercent = 76,
            endRangeKm = 54.0,
            endReason = "锁车归档"
        )
        val encoded = ZeehoRideRecordCodec.encode(r1)
        val decoded = ZeehoRideRecordCodec.decodeOrNull(encoded)
        assertEquals(r1, decoded)
        assertNull(ZeehoRideRecordCodec.decodeOrNull("{corrupted json"))

        val r2 = r1.copy(id = 1_730_000_200_000L, endedAtEpochMs = 1_730_000_200_000L, distanceKm = 15.0, rideWhPerKm = 26.0)
        val totals = ZeehoRideStats.compute(listOf(r2, r1))
        assertEquals(2, totals.rideCount)
        assertEquals(20.0, totals.totalDistanceKm, 0.001)
        assertEquals(27.0, totals.weightedAvgWhPerKm!!, 0.01)

        // Head-unit BLE silence archives non-streaming ride after 25s
        val det = ZeehoRideEndDetector(headUnitSilenceMs = 25_000L, stationaryFallbackMs = 180_000L)
        assertNull(det.evaluate(nowMs = 10_000L, hasEligibleActiveRide = true, isStreaming = false, speedKmh = 25.0, headUnitBleLastSeenMs = 9_500L))
        assertNull(det.evaluate(nowMs = 30_000L, hasEligibleActiveRide = true, isStreaming = false, speedKmh = 0.0, headUnitBleLastSeenMs = 9_500L))
        assertEquals("锁车归档", det.evaluate(nowMs = 35_000L, hasEligibleActiveRide = true, isStreaming = false, speedKmh = 0.0, headUnitBleLastSeenMs = 9_500L))

        // Fallback stationary archive when head-unit BLE was never observed
        assertNull(det.evaluate(nowMs = 100_000L, hasEligibleActiveRide = true, isStreaming = false, speedKmh = 0.0, headUnitBleLastSeenMs = 0L))
        assertEquals("驻车归档", det.evaluate(nowMs = 281_000L, hasEligibleActiveRide = true, isStreaming = false, speedKmh = 0.0, headUnitBleLastSeenMs = 0L))
    }
}
