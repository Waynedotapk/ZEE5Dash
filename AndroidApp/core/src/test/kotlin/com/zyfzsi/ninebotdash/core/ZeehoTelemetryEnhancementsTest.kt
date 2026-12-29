// Copyright (c) 2026 ZEE5Dash Contributors (derived from zyfzsi/NinebotDash, GPL-3.0-only)
// SPDX-License-Identifier: GPL-3.0-only

package com.zyfzsi.ninebotdash.core

import com.zyfzsi.ninebotdash.core.battery.BatteryChemistry
import com.zyfzsi.ninebotdash.core.battery.BatterySettingsConfig
import com.zyfzsi.ninebotdash.core.battery.VoltageBatteryEstimator
import com.zyfzsi.ninebotdash.core.ble.VehicleBLETelemetry
import com.zyfzsi.ninebotdash.core.bms.BMSTelemetry
import com.zyfzsi.ninebotdash.core.controller.ExternalControllerTelemetry
import com.zyfzsi.ninebotdash.core.controller.TelemetrySourceArbiter
import com.zyfzsi.ninebotdash.core.telemetry.TelemetrySnapshot
import com.zyfzsi.ninebotdash.core.telemetry.VehicleGearSource
import com.zyfzsi.ninebotdash.core.telemetry.ZeehoEnergyAndRideTracker
import com.zyfzsi.ninebotdash.core.telemetry.ZeehoPowertrainAlertConfig
import com.zyfzsi.ninebotdash.core.telemetry.ZeehoPowertrainAlertEvaluator
import com.zyfzsi.ninebotdash.core.telemetry.ZeehoRideCommentTone
import com.zyfzsi.ninebotdash.core.telemetry.ZeehoRideEndDetector
import com.zyfzsi.ninebotdash.core.telemetry.ZeehoRideGrader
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
    fun energyTrackerComputesRangeFromBmsAhAndLearns20KmRollingAndSocBands() {
        val tracker = ZeehoEnergyAndRideTracker(initialLearnedWhPerKm = 28.0)
        val bms = BMSTelemetry(
            socPercent = 80,
            packVoltageVolts = 74.0,
            remainingCapacityAh = 30.0,
            designCapacityAh = 37.5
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
        var remAh = 30.0
        repeat(200) {
            t += 1.0
            dist += 0.01
            remAh -= 0.0054 // ~1.08 Ah over 2 km at 74V (~80 Wh)
            tracker.step(
                uptimeSec = t,
                isSimulated = false,
                tripDistanceKm = dist,
                tripDurationSec = t - 100.0,
                speedKmh = 36.0,
                powerWatts = 1440.0,
                nominalVolts = 72,
                packVolts = 74.0,
                bmsConnected = true,
                bmsTelemetry = bms.copy(remainingCapacityAh = remAh)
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
        // Rolling 20 km window now has 2.0 km at 40 Wh/km
        assertEquals(40.0, tracker.learnedWhPerKm, 0.6)

        // Serialization round-trip preserves both SOC bands and rolling window with O(1) bounded size
        val exported = tracker.exportSerializedState()
        assertTrue(exported.length < 4096)
        val restored = ZeehoEnergyAndRideTracker(initialSerializedState = exported)
        assertEquals(tracker.learnedWhPerKm, restored.learnedWhPerKm, 0.2)
        assertEquals(tracker.snapshotModel().coveredBandCount, restored.snapshotModel().coveredBandCount)
        assertEquals(2.0, restored.snapshotModel().recentWindowKm, 0.05)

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
    fun dualLayerModelDistinguishesHighVsLowSocStagesAndCaps20KmWindowFor72V100Ah() {
        val tracker = ZeehoEnergyAndRideTracker()
        // 72V 100Ah pack: ride 15 km in band 9 (90-100%, 80V) at ~26 Wh/km, then 15 km in band 1 (10-20%, 67V) at ~38 Wh/km
        var t = 10.0
        var dist = 0.0
        var remAhHigh = 98.0
        repeat(1500) { // 15 km
            t += 1.0
            dist += 0.01
            remAhHigh -= 0.00325 // ~4.875 Ah over 15 km -> ~3.08 km/Ah
            tracker.step(
                uptimeSec = t,
                isSimulated = false,
                tripDistanceKm = dist,
                tripDurationSec = t - 10.0,
                speedKmh = 36.0,
                powerWatts = 936.0, // 26 Wh/km
                nominalVolts = 72,
                packVolts = 80.0,
                bmsConnected = true,
                bmsTelemetry = BMSTelemetry(
                    socPercent = 95,
                    packVoltageVolts = 80.0,
                    remainingCapacityAh = remAhHigh,
                    designCapacityAh = 100.0
                )
            )
        }
        var remAhLow = 19.0
        repeat(1500) { // another 15 km (total 30 km -> rolling window capped at 20 km!)
            t += 1.0
            dist += 0.01
            remAhLow -= 0.00567 // ~8.5 Ah over 15 km -> ~1.76 km/Ah
            tracker.step(
                uptimeSec = t,
                isSimulated = false,
                tripDistanceKm = dist,
                tripDurationSec = t - 10.0,
                speedKmh = 36.0,
                powerWatts = 1368.0, // 38 Wh/km
                nominalVolts = 72,
                packVolts = 67.0,
                bmsConnected = true,
                bmsTelemetry = BMSTelemetry(
                    socPercent = 15,
                    packVoltageVolts = 67.0,
                    remainingCapacityAh = remAhLow,
                    designCapacityAh = 100.0
                )
            )
        }

        val snap = tracker.snapshotModel()
        assertEquals(20.0, snap.recentWindowKm, 0.25)
        assertTrue(snap.coveredBandCount >= 2)
        val band9KmPerAh = snap.bands[9].kmPerAh
        val band1KmPerAh = snap.bands[1].kmPerAh
        assertNotNull(band9KmPerAh)
        assertNotNull(band1KmPerAh)
        assertTrue("High SOC band should yield more km/Ah than low SOC band", band9KmPerAh!! > band1KmPerAh!! + 0.5)
        // Recency-weighted recent 20 km (15 km newest @ 38 + 5 km older @ 26) must weight 38 Wh/km heavily (>35)
        assertTrue(snap.recentWhPerKm > 35.0)
        // Serialized payload remains compact even after 30 km of micro-segments
        assertTrue(tracker.exportSerializedState().length < 4096)
    }

    @Test
    fun bootstrapFromRideHistorySeeds20KmRollingWindowWithoutPollutingSocBands() {
        val tracker = ZeehoEnergyAndRideTracker()
        val older = ZeehoRideRecord(
            id = 1_730_000_000_000L,
            startedAtEpochMs = 1_729_999_000_000L,
            endedAtEpochMs = 1_730_000_000_000L,
            distanceKm = 18.0,
            durationSec = 1800.0,
            avgSpeedKmh = 36.0,
            maxSpeedKmh = 58.0,
            peakPowerWatts = 3200.0,
            consumedWh = 18.0 * 24.0,
            rideWhPerKm = 24.0,
            endSocPercent = 82,
            endRangeKm = 180.0,
            endReason = "锁车归档"
        )
        val newer = older.copy(
            id = 1_730_000_500_000L,
            endedAtEpochMs = 1_730_000_500_000L,
            distanceKm = 12.0,
            consumedWh = 12.0 * 36.0,
            rideWhPerKm = 36.0,
            endSocPercent = 74
        )

        // Pass newest-first (as stored by RideHistoryRepository); bootstrap sorts chronologically
        assertTrue(tracker.bootstrapFromRideHistory(listOf(newer, older)))
        val snap = tracker.snapshotModel()
        assertEquals(20.0, snap.recentWindowKm, 0.2)
        assertEquals(30.0, snap.totalLearnedKm, 0.1)
        assertEquals(0, snap.coveredBandCount) // SOC bands remain untouched for fine-grained BMS Ah sampling
        // Window contains newest 12 km @ 36 Wh/km + older 8 km @ 24 Wh/km -> recency-weighted rate > 31 Wh/km
        assertTrue(snap.recentWhPerKm > 31.0 && snap.recentWhPerKm < 36.0)

        // Idempotent: second bootstrap call must not duplicate or overwrite
        assertFalse(tracker.bootstrapFromRideHistory(listOf(newer, older)))
    }

    @Test
    fun powertrainAlertEvaluatorRespectsCustomAndNullableThresholds() {
        // Default config has all null thresholds -> completely silent without forced recommended defaults
        val blankCfg = ZeehoPowertrainAlertConfig(enabled = true)
        assertFalse(blankCfg.hasAnyThreshold)
        assertNull(
            ZeehoPowertrainAlertEvaluator.evaluate(
                config = blankCfg,
                controllerConnected = true,
                controllerTelemetry = ExternalControllerTelemetry(controllerTempC = 110, motorTempC = 135),
                bmsConnected = true,
                bmsTelemetry = BMSTelemetry(temperaturesC = listOf(65.0), deltaCellMillivolts = 180)
            )
        )

        // Custom thresholds only trigger on user-populated fields
        val partialCfg = ZeehoPowertrainAlertConfig(
            enabled = true,
            controllerTempWarnC = 80,
            motorTempWarnC = null,
            batteryTempWarnC = 50,
            cellDeltaWarnMv = 80
        )

        val normalAlert = ZeehoPowertrainAlertEvaluator.evaluate(
            config = partialCfg,
            controllerConnected = true,
            controllerTelemetry = ExternalControllerTelemetry(controllerTempC = 72, motorTempC = 140),
            bmsConnected = true,
            bmsTelemetry = BMSTelemetry(temperaturesC = listOf(38.0, 41.0), deltaCellMillivolts = 35)
        )
        assertNull(normalAlert)

        val hotAlert = ZeehoPowertrainAlertEvaluator.evaluate(
            config = partialCfg,
            controllerConnected = true,
            controllerTelemetry = ExternalControllerTelemetry(controllerTempC = 94, motorTempC = 140),
            bmsConnected = true,
            bmsTelemetry = BMSTelemetry(temperaturesC = listOf(42.0, 52.0), deltaCellMillivolts = 115)
        )
        assertNotNull(hotAlert)
        assertTrue(hotAlert!!.isCritical)
        assertTrue(hotAlert.text.contains("控温 94°C"))
        assertFalse(hotAlert.text.contains("电机"))
        assertTrue(hotAlert.text.contains("电池 52°C"))
        assertTrue(hotAlert.text.contains("压差 115mV"))

        val disabledAlert = ZeehoPowertrainAlertEvaluator.evaluate(
            config = partialCfg.copy(enabled = false),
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

    @Test
    fun rideGraderHardAccelBrakeAndCustomBatteryVoltageWorkEndToEnd() {
        // 1. Custom 84V / 96V nominal voltage & packSpecLabel
        val cfg84 = BatterySettingsConfig(
            customNominalVoltage = 84,
            batteryChemistry = BatteryChemistry.TERNARY_LITHIUM,
            batteryCapacityAh = 100.0
        ).normalized()
        assertEquals(84, cfg84.resolvedNominalVoltageOrNull)
        assertEquals("84V 100Ah", cfg84.packSpecLabel)
        val est84 = VoltageBatteryEstimator().update(92.0, 0.0, cfg84, uptimeSec = 10.0)
        assertEquals(84, est84.nominalVoltage)
        assertTrue(est84.percent in 70..100)

        // 2. Hard accel + hard brake detection from controller speed & power
        val tracker = ZeehoEnergyAndRideTracker()
        val bms = BMSTelemetry(socPercent = 85, packVoltageVolts = 79.0, remainingCapacityAh = 85.0)
        tracker.step(10.0, false, 0.0, 0.0, 10.0, 500.0, 72, 79.0, true, bms, configuredCapacityAh = 100.0)
        // Burst +18 km/h in 1.0 s -> +5.0 m/s^2 (~0.51G) @ 4500 W -> 1 hard accel
        tracker.step(11.0, false, 0.25, 1.0, 28.0, 4500.0, 72, 78.2, true, bms, configuredCapacityAh = 100.0)
        // Cruise
        tracker.step(16.0, false, 0.60, 6.0, 48.0, 1800.0, 72, 78.5, true, bms, configuredCapacityAh = 100.0)
        // Hard brake -20 km/h in 1.0 s -> -5.55 m/s^2 -> 1 hard brake
        tracker.step(17.0, false, 0.65, 7.0, 28.0, -700.0, 72, 79.2, true, bms, configuredCapacityAh = 100.0)
        val (summary, _) = tracker.finishRideSession("22:30 锁车归档", endedAtEpochMs = 1_730_000_000_000L)
        assertNotNull(summary)
        assertEquals(1, summary!!.hardAccelCount)
        assertEquals(1, summary.hardBrakeCount)
        assertNotNull(summary.peakAccelG)
        assertTrue(summary.peakAccelG!! > 0.35)

        // Round-trip encode/decode preserves hardAccel/hardBrake/peakAccelG
        val rec = summary.toRecord("锁车归档")
        val decoded = ZeehoRideRecordCodec.decodeOrNull(ZeehoRideRecordCodec.encode(rec))
        assertEquals(rec, decoded)

        // 3. Dual-tone emotional ride grader supports rich interleaved KNIGHT + HUMOR quotes & packSpecLabel
        val ecoGrade = ZeehoRideGrader.evaluate(
            distanceKm = 14.0,
            maxSpeedKmh = 48.0,
            peakPowerWatts = 2100.0,
            rideWhPerKm = 21.0,
            baselineWhPerKm = 28.0,
            hardAccelCount = 0,
            hardBrakeCount = 0,
            packSpecLabel = "72V 100Ah"
        )
        assertTrue(ecoGrade.score in 90..99)
        assertTrue(ecoGrade.quotes.size >= 6)
        assertEquals("黄金右手", ecoGrade.firstByTone(ZeehoRideCommentTone.KNIGHT).title)
        assertEquals("移动省电奇迹", ecoGrade.firstByTone(ZeehoRideCommentTone.HUMOR).title)
        assertTrue(ecoGrade.firstByTone(ZeehoRideCommentTone.HUMOR).comment.contains("72V 100Ah"))

        val speedGrade = ZeehoRideGrader.evaluate(
            distanceKm = 12.0,
            maxSpeedKmh = 72.0,
            peakPowerWatts = 5500.0,
            rideWhPerKm = 32.0,
            baselineWhPerKm = 28.0,
            hardAccelCount = 4,
            hardBrakeCount = 0,
            packSpecLabel = "72V 100Ah"
        )
        assertTrue(speedGrade.quotes.any { it.comment.contains("交警") })
        assertTrue(speedGrade.quotes.any { it.comment.contains("拘留") })
        assertTrue(speedGrade.quotes.any { it.tone == ZeehoRideCommentTone.KNIGHT })
        assertTrue(speedGrade.quotes.any { it.tone == ZeehoRideCommentTone.HUMOR })
    }
}
