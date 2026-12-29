// Copyright (c) 2026 ZEE5Dash Contributors (derived from zyfzsi/NinebotDash, GPL-3.0-only)
// SPDX-License-Identifier: GPL-3.0-only

package com.zyfzsi.ninebotdash.core.telemetry

import com.zyfzsi.ninebotdash.core.bms.BMSTelemetry
import com.zyfzsi.ninebotdash.core.controller.ExternalControllerTelemetry
import java.util.Locale
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Fully user-customizable redline thresholds for the global top-center dashboard micro-alert overlay.
 * A `null` threshold disables monitoring for that individual metric (no forced recommended defaults).
 * During normal operation the overlay draws zero pixels.
 */
data class ZeehoPowertrainAlertConfig(
    val enabled: Boolean = true,
    val controllerTempWarnC: Int? = null,
    val motorTempWarnC: Int? = null,
    val batteryTempWarnC: Int? = null,
    val cellDeltaWarnMv: Int? = null
) {
    fun normalized(): ZeehoPowertrainAlertConfig = copy(
        controllerTempWarnC = controllerTempWarnC?.coerceIn(0, 220),
        motorTempWarnC = motorTempWarnC?.coerceIn(0, 250),
        batteryTempWarnC = batteryTempWarnC?.coerceIn(0, 130),
        cellDeltaWarnMv = cellDeltaWarnMv?.coerceIn(1, 2000)
    )

    val hasAnyThreshold: Boolean
        get() = controllerTempWarnC != null ||
            motorTempWarnC != null ||
            batteryTempWarnC != null ||
            cellDeltaWarnMv != null
}

data class ZeehoPowertrainAlert(
    val text: String,
    val isCritical: Boolean
)

object ZeehoPowertrainAlertEvaluator {
    fun evaluate(
        config: ZeehoPowertrainAlertConfig,
        controllerConnected: Boolean,
        controllerTelemetry: ExternalControllerTelemetry,
        bmsConnected: Boolean,
        bmsTelemetry: BMSTelemetry
    ): ZeehoPowertrainAlert? {
        if (!config.enabled) return null
        val cfg = config.normalized()
        val items = ArrayList<String>(4)
        var critical = false

        if (controllerConnected) {
            val ctrlLimit = cfg.controllerTempWarnC
            val ctrlT = controllerTelemetry.controllerTempC
            if (ctrlLimit != null && ctrlT != null && ctrlT in -20..220 && ctrlT >= ctrlLimit) {
                items.add("控温 ${ctrlT}°C")
                if (ctrlT >= ctrlLimit + 12) critical = true
            }
            val motorLimit = cfg.motorTempWarnC
            val motorT = controllerTelemetry.motorTempC
            if (motorLimit != null && motorT != null && motorT in -20..250 && motorT >= motorLimit) {
                items.add("电机 ${motorT}°C")
                if (motorT >= motorLimit + 15) critical = true
            }
        }

        if (bmsConnected) {
            val batLimit = cfg.batteryTempWarnC
            val maxBatT = bmsTelemetry.temperaturesC
                .asSequence()
                .filter { it.isFinite() && it in -20.0..130.0 }
                .maxOrNull()
            if (batLimit != null && maxBatT != null && maxBatT >= batLimit.toDouble()) {
                items.add("电池 ${maxBatT.roundToInt()}°C")
                if (maxBatT >= (batLimit + 8).toDouble()) critical = true
            }
            val deltaLimit = cfg.cellDeltaWarnMv
            val deltaMv = bmsTelemetry.deltaCellMillivolts
            if (deltaLimit != null && deltaMv != null && deltaMv in 1..2000 && deltaMv >= deltaLimit) {
                items.add("压差 ${deltaMv}mV")
                if (deltaMv >= deltaLimit + 60) critical = true
            }
        }

        if (items.isEmpty()) return null
        return ZeehoPowertrainAlert(
            text = items.joinToString(" · "),
            isCritical = critical
        )
    }
}

/**
 * Post-lock single-ride statistics displayed as an obsidian-titanium summary card on the phone Home screen.
 */
data class ZeehoRideSummary(
    val distanceKm: Double,
    val durationSec: Double,
    val maxSpeedKmh: Double,
    val avgSpeedKmh: Double,
    val peakPowerWatts: Double,
    val consumedWh: Double,
    val rideWhPerKm: Double?,
    val learnedWhPerKm: Double,
    val finishedAtLabel: String,
    val startedAtEpochMs: Long = 0L,
    val endedAtEpochMs: Long = 0L,
    val endSocPercent: Int? = null,
    val endRangeKm: Double? = null,
    val hardAccelCount: Int = 0,
    val hardBrakeCount: Int = 0,
    val peakAccelG: Double? = null
) {
    fun toRecord(endReason: String): ZeehoRideRecord {
        val ts = if (endedAtEpochMs > 0L) endedAtEpochMs else System.currentTimeMillis()
        return ZeehoRideRecord(
            id = ts,
            startedAtEpochMs = startedAtEpochMs,
            endedAtEpochMs = ts,
            distanceKm = distanceKm,
            durationSec = durationSec,
            avgSpeedKmh = avgSpeedKmh,
            maxSpeedKmh = maxSpeedKmh,
            peakPowerWatts = peakPowerWatts,
            consumedWh = consumedWh,
            rideWhPerKm = rideWhPerKm,
            endSocPercent = endSocPercent,
            endRangeKm = endRangeKm,
            endReason = endReason,
            hardAccelCount = hardAccelCount,
            hardBrakeCount = hardBrakeCount,
            peakAccelG = peakAccelG
        )
    }
}

/** Read-only snapshot of one 10% SOC battery stage (`bandIndex = 0` is 0–10%, `9` is 90–100%). */
data class ZeehoSocBandSnapshot(
    val bandIndex: Int,
    val distanceKm: Double,
    val ahUsed: Double,
    val whUsed: Double
) {
    val hasLearnedData: Boolean
        get() = distanceKm >= ZeehoEnergyAndRideTracker.MIN_BAND_DISPLAY_KM && whUsed > 1.0

    val whPerKm: Double?
        get() = if (distanceKm >= ZeehoEnergyAndRideTracker.MIN_BAND_DISPLAY_KM && whUsed > 1.0) {
            (whUsed / distanceKm).coerceIn(
                ZeehoEnergyAndRideTracker.MIN_WH_PER_KM,
                ZeehoEnergyAndRideTracker.MAX_WH_PER_KM
            )
        } else {
            null
        }

    val kmPerAh: Double?
        get() = if (distanceKm >= ZeehoEnergyAndRideTracker.MIN_BAND_DISPLAY_KM && ahUsed > 0.02) {
            (distanceKm / ahUsed).coerceIn(0.3, 18.0)
        } else {
            null
        }
}

/** UI-facing diagnostic summary of the dual-layer range estimator. */
data class ZeehoRangeModelSnapshot(
    val recentWhPerKm: Double = ZeehoEnergyAndRideTracker.DEFAULT_WH_PER_KM,
    val recentWindowKm: Double = 0.0,
    val styleFactor: Double = 1.0,
    val coveredBandCount: Int = 0,
    val totalLearnedKm: Double = 0.0,
    val bands: List<ZeehoSocBandSnapshot> = List(ZeehoEnergyAndRideTracker.SOC_BAND_COUNT) {
        ZeehoSocBandSnapshot(it, 0.0, 0.0, 0.0)
    }
)

/**
 * Dual-layer self-learning BMS remaining-range estimator & single-ride energy tracker.
 *
 * Layer 1 — **10-Stage SOC Battery Profile** (O(1) storage: 10 fixed slots, ~0.5 KB forever):
 *   Splits 0–100% SOC into ten 10% bands (`0–10%` .. `90–100%`) and learns real empirical
 *   `(distanceKm, ahUsed, whUsed)` per stage with a 120 km memory cap per band (4–5 cycles even
 *   on a 72V 100Ah pack). Remaining range integrates band-by-band down to the safety reserve,
 *   capturing high-SOC endurance vs. low-SOC voltage sag / resistance rise.
 *
 * Layer 2 — **Recent 20 km Recency-Weighted Rolling Window** (O(1) storage: <=100 segments, ~3.5 KB):
 *   Commits a micro-segment every 0.2 km (plus trip remainder on finish) and trims oldest entries
 *   beyond 20.0 km. Weights newest distance 1.0 down to 0.5 at 20 km (~58% weight on recent 10 km,
 *   ~42% on 10–20 km) to capture live riding pace, passenger load, wind, and temperature shifts.
 */
class ZeehoEnergyAndRideTracker(
    initialLearnedWhPerKm: Double = DEFAULT_WH_PER_KM,
    initialLearnedTotalKm: Double = 0.0,
    initialSerializedState: String? = null
) {
    companion object {
        const val DEFAULT_WH_PER_KM = 28.0
        const val MIN_WH_PER_KM = 14.0
        const val MAX_WH_PER_KM = 75.0
        const val USABLE_ENERGY_FACTOR = 0.94
        const val MAX_ESTIMATED_RANGE_KM = 600.0

        const val SOC_BAND_COUNT = 10
        const val MAX_BAND_MEMORY_KM = 120.0
        const val BAND_FULL_CONFIDENCE_KM = 4.0
        const val MIN_BAND_DISPLAY_KM = 0.4

        const val ROLLING_WINDOW_KM = 20.0
        const val SEGMENT_COMMIT_KM = 0.20
        const val MIN_FINAL_SEGMENT_KM = 0.05

        const val MIN_SUMMARY_DISTANCE_KM = 0.15
        const val MIN_LEARN_DISTANCE_KM = 0.20

        // Typical Li-ion pack relative voltage curve across 10% SOC bands (0–10% .. 90–100%).
        private val BAND_VOLTAGE_CURVE = doubleArrayOf(
            0.88, 0.92, 0.95, 0.97, 0.99, 1.00, 1.01, 1.03, 1.05, 1.07
        )
    }

    private data class BandAccumulator(
        var distanceKm: Double = 0.0,
        var ahUsed: Double = 0.0,
        var whUsed: Double = 0.0
    ) {
        fun add(km: Double, ah: Double, wh: Double) {
            if (km <= 0.0 || wh <= 0.0) return
            distanceKm += km
            ahUsed += max(0.0, ah)
            whUsed += wh
            if (distanceKm > MAX_BAND_MEMORY_KM) {
                val scale = MAX_BAND_MEMORY_KM / distanceKm
                distanceKm = MAX_BAND_MEMORY_KM
                ahUsed *= scale
                whUsed *= scale
            }
        }

        fun whPerKmOrNull(): Double? =
            if (distanceKm >= MIN_BAND_DISPLAY_KM && whUsed > 1.0) {
                (whUsed / distanceKm).coerceIn(MIN_WH_PER_KM, MAX_WH_PER_KM)
            } else {
                null
            }

        fun kmPerAhOrNull(): Double? =
            if (distanceKm >= MIN_BAND_DISPLAY_KM && ahUsed > 0.02) {
                (distanceKm / ahUsed).coerceIn(0.3, 18.0)
            } else {
                null
            }
    }

    private data class RollingSegment(
        val band: Int,
        var distanceKm: Double,
        var whUsed: Double
    )

    private val bands = Array(SOC_BAND_COUNT) { BandAccumulator() }
    private val rollingWindow = ArrayDeque<RollingSegment>()
    private var rollingWindowKm: Double = 0.0
    private var fallbackPriorWhPerKm: Double = initialLearnedWhPerKm.coerceIn(MIN_WH_PER_KM, MAX_WH_PER_KM)

    var learnedWhPerKm: Double = fallbackPriorWhPerKm
        private set

    var learnedTotalKm: Double = max(0.0, initialLearnedTotalKm)
        private set

    /** True whenever new segments/bands were committed since last persistence check. */
    var persistenceDirty: Boolean = false
        private set

    private var sessionActive: Boolean = false
    private var sessionStartEpochMs: Long = 0L
    private var lastStepUptimeSec: Double = Double.NaN
    private var startTripKm: Double = 0.0
    private var startDurationSec: Double = 0.0
    private var sessionDistanceKm: Double = 0.0
    private var sessionDurationSec: Double = 0.0
    private var sessionMaxSpeedKmh: Double = 0.0
    private var sessionPeakPowerWatts: Double = 0.0
    private var netConsumedWh: Double = 0.0
    private var startRemainingWh: Double? = null
    private var lastRemainingWh: Double? = null
    private var lastSocPercent: Int? = null
    private var smoothedRangeKm: Double? = null

    // Controller-speed-derived riding dynamics (100% accurate even when phone is in pocket)
    private var sessionHardAccelCount: Int = 0
    private var sessionHardBrakeCount: Int = 0
    private var sessionPeakAccelG: Double = 0.0
    private var dynRefUptimeSec: Double = Double.NaN
    private var dynRefSpeedKmh: Double = 0.0
    private var lastHardAccelUptimeSec: Double = Double.NEGATIVE_INFINITY
    private var lastHardBrakeUptimeSec: Double = Double.NEGATIVE_INFINITY

    // Micro-segment accumulator for live 0.2 km commits
    private var segKm: Double = 0.0
    private var segWh: Double = 0.0
    private var segStartRemAh: Double? = null
    private var segLastRemAh: Double? = null
    private var segLastPackVolts: Double? = null
    private var segLastBand: Int? = null

    init {
        if (!initialSerializedState.isNullOrBlank()) {
            restoreSerializedState(initialSerializedState)
        }
        recomputeLearnedBaseline()
    }

    val hasEligibleActiveRide: Boolean
        get() = sessionActive && sessionDistanceKm >= MIN_SUMMARY_DISTANCE_KM

    fun markPersisted() {
        persistenceDirty = false
    }

    fun resetLearnedBaseline() {
        for (b in bands) {
            b.distanceKm = 0.0
            b.ahUsed = 0.0
            b.whUsed = 0.0
        }
        rollingWindow.clear()
        rollingWindowKm = 0.0
        fallbackPriorWhPerKm = DEFAULT_WH_PER_KM
        learnedWhPerKm = DEFAULT_WH_PER_KM
        learnedTotalKm = 0.0
        smoothedRangeKm = null
        resetSegmentBuffer()
        persistenceDirty = true
    }

    /**
     * One-time upgrade bootstrap: seeds the recent 20 km rolling window and learned distance counter
     * from existing archived [ZeehoRideRecord] entries (oldest -> newest), without polluting the
     * fine-grained 10-band SOC `km/Ah` table (which is reserved for live 0.2 km BMS sampling).
     */
    fun bootstrapFromRideHistory(records: List<ZeehoRideRecord>): Boolean {
        if (rollingWindowKm >= MIN_LEARN_DISTANCE_KM || records.isEmpty()) return false
        val valid = records
            .asSequence()
            .filter { it.distanceKm >= MIN_SUMMARY_DISTANCE_KM && (it.consumedWh > 1.0 || (it.rideWhPerKm != null && it.rideWhPerKm > 1.0)) }
            .sortedBy { it.endedAtEpochMs }
            .toList()
        if (valid.isEmpty()) return false

        var totalHistoricalKm = 0.0
        for (r in valid) {
            val km = r.distanceKm.coerceIn(MIN_SUMMARY_DISTANCE_KM, 500.0)
            val rawWh = if (r.consumedWh > 1.0) r.consumedWh else (r.rideWhPerKm!! * km)
            val clampedRate = (rawWh / km).coerceIn(MIN_WH_PER_KM, MAX_WH_PER_KM)
            val sanitizedWh = clampedRate * km
            val band = r.endSocPercent?.let { socToBand(it.toDouble()) } ?: 5

            // Split long rides into <=0.5 km chunks so recency weighting across the 20 km window stays smooth
            val chunks = max(1, kotlin.math.ceil(km / 0.5).toInt())
            val chunkKm = km / chunks
            val chunkWh = sanitizedWh / chunks
            repeat(chunks) {
                appendRollingSegment(band, chunkKm, chunkWh)
            }
            totalHistoricalKm += km
        }
        if (rollingWindowKm < MIN_LEARN_DISTANCE_KM) return false
        learnedTotalKm = max(learnedTotalKm, totalHistoricalKm)
        recomputeLearnedBaseline()
        persistenceDirty = true
        return true
    }

    fun snapshotModel(): ZeehoRangeModelSnapshot {
        val style = computeStyleFactor()
        val bandSnaps = bands.mapIndexed { idx, acc ->
            ZeehoSocBandSnapshot(
                bandIndex = idx,
                distanceKm = acc.distanceKm,
                ahUsed = acc.ahUsed,
                whUsed = acc.whUsed
            )
        }
        return ZeehoRangeModelSnapshot(
            recentWhPerKm = learnedWhPerKm,
            recentWindowKm = rollingWindowKm.coerceIn(0.0, ROLLING_WINDOW_KM),
            styleFactor = style,
            coveredBandCount = bandSnaps.count { it.hasLearnedData },
            totalLearnedKm = learnedTotalKm,
            bands = bandSnaps
        )
    }

    /**
     * Compact, dependency-free O(1) state serialization (~0.5–3.5 KB).
     * Format: `v2|totalKm|priorWh|b0km,b0ah,b0wh;...;b9km,b9ah,b9wh|band,km,wh;...`
     */
    fun exportSerializedState(): String {
        val sb = StringBuilder(1024)
        sb.append("v2|")
        sb.append(fmt3(learnedTotalKm)).append('|')
        sb.append(fmt2(fallbackPriorWhPerKm)).append('|')
        for (i in 0 until SOC_BAND_COUNT) {
            if (i > 0) sb.append(';')
            val b = bands[i]
            sb.append(fmt3(b.distanceKm)).append(',')
                .append(fmt4(b.ahUsed)).append(',')
                .append(fmt2(b.whUsed))
        }
        sb.append('|')
        var first = true
        for (seg in rollingWindow) {
            if (!first) sb.append(';')
            first = false
            sb.append(seg.band).append(',')
                .append(fmt3(seg.distanceKm)).append(',')
                .append(fmt2(seg.whUsed))
        }
        return sb.toString()
    }

    private fun restoreSerializedState(raw: String) {
        val parts = raw.split('|')
        if (parts.size < 5 || parts[0] != "v2") return
        parts[1].toDoubleOrNull()?.takeIf { it.isFinite() && it >= 0.0 }?.let { learnedTotalKm = it }
        parts[2].toDoubleOrNull()?.takeIf { it.isFinite() }?.let {
            fallbackPriorWhPerKm = it.coerceIn(MIN_WH_PER_KM, MAX_WH_PER_KM)
        }
        val bandParts = parts[3].split(';')
        if (bandParts.size == SOC_BAND_COUNT) {
            for (i in 0 until SOC_BAND_COUNT) {
                val f = bandParts[i].split(',')
                if (f.size == 3) {
                    val km = f[0].toDoubleOrNull()?.takeIf { it.isFinite() && it >= 0.0 } ?: 0.0
                    val ah = f[1].toDoubleOrNull()?.takeIf { it.isFinite() && it >= 0.0 } ?: 0.0
                    val wh = f[2].toDoubleOrNull()?.takeIf { it.isFinite() && it >= 0.0 } ?: 0.0
                    bands[i].distanceKm = min(km, MAX_BAND_MEMORY_KM)
                    bands[i].ahUsed = ah
                    bands[i].whUsed = wh
                }
            }
        }
        rollingWindow.clear()
        rollingWindowKm = 0.0
        val segRaw = parts[4]
        if (segRaw.isNotEmpty()) {
            for (entry in segRaw.split(';')) {
                val f = entry.split(',')
                if (f.size == 3) {
                    val band = f[0].toIntOrNull()?.coerceIn(0, SOC_BAND_COUNT - 1) ?: continue
                    val km = f[1].toDoubleOrNull()?.takeIf { it.isFinite() && it > 0.0 } ?: continue
                    val wh = f[2].toDoubleOrNull()?.takeIf { it.isFinite() && it > 0.0 } ?: continue
                    appendRollingSegment(band, km, wh)
                }
            }
        }
    }

    fun step(
        uptimeSec: Double,
        isSimulated: Boolean,
        tripDistanceKm: Double,
        tripDurationSec: Double,
        speedKmh: Double,
        powerWatts: Double?,
        nominalVolts: Int?,
        packVolts: Double?,
        bmsConnected: Boolean,
        bmsTelemetry: BMSTelemetry,
        epochMs: Long = 0L,
        configuredCapacityAh: Double? = null
    ): Double? {
        if (isSimulated) return null

        val refVolts = nominalVolts?.takeIf { it in 24..144 }?.toDouble()
            ?: packVolts?.takeIf { it.isFinite() && it in 20.0..150.0 }
            ?: bmsTelemetry.packVoltageVolts?.takeIf { it.isFinite() && it in 20.0..150.0 }

        val livePackVolts = packVolts?.takeIf { it.isFinite() && it in 20.0..160.0 }
            ?: bmsTelemetry.packVoltageVolts?.takeIf { it.isFinite() && it in 20.0..160.0 }
            ?: refVolts

        val fallbackCapAh = configuredCapacityAh?.takeIf { it.isFinite() && it in 5.0..500.0 }
        val designAh = if (bmsConnected) {
            bmsTelemetry.designCapacityAh?.takeIf { it.isFinite() && it in 1.0..500.0 } ?: fallbackCapAh
        } else {
            fallbackCapAh
        }

        val remAh = if (bmsConnected) {
            bmsTelemetry.remainingCapacityAh?.takeIf { it.isFinite() && it in 0.01..500.0 }
                ?: if (bmsTelemetry.socPercent != null && designAh != null) {
                    (bmsTelemetry.socPercent.coerceIn(0, 100) / 100.0) * designAh
                } else {
                    null
                }
        } else {
            null
        }

        // High-resolution continuous SOC (avoids 1% integer jump on 100Ah packs where 1% ~= 2.5 km)
        val continuousSocPct: Double? = when {
            remAh != null && designAh != null -> ((remAh / designAh) * 100.0).coerceIn(0.0, 100.0)
            bmsConnected && bmsTelemetry.socPercent != null -> bmsTelemetry.socPercent.coerceIn(0, 100).toDouble()
            else -> null
        }

        val currentBand: Int? = continuousSocPct?.let { socToBand(it) }
        val rawRemainingWh = if (remAh != null && refVolts != null) remAh * refVolts else null
        if (bmsConnected && bmsTelemetry.socPercent != null) {
            lastSocPercent = bmsTelemetry.socPercent.coerceIn(0, 100)
        }

        if (!sessionActive || tripDistanceKm < startTripKm - 0.05) {
            sessionActive = true
            sessionStartEpochMs = epochMs
            startTripKm = max(0.0, tripDistanceKm)
            startDurationSec = max(0.0, tripDurationSec)
            sessionDistanceKm = 0.0
            sessionDurationSec = 0.0
            sessionMaxSpeedKmh = max(0.0, speedKmh)
            sessionPeakPowerWatts = max(0.0, powerWatts ?: 0.0)
            netConsumedWh = 0.0
            startRemainingWh = rawRemainingWh
            lastRemainingWh = rawRemainingWh
            lastStepUptimeSec = uptimeSec
            sessionHardAccelCount = 0
            sessionHardBrakeCount = 0
            sessionPeakAccelG = 0.0
            dynRefUptimeSec = uptimeSec
            dynRefSpeedKmh = max(0.0, speedKmh)
            lastHardAccelUptimeSec = Double.NEGATIVE_INFINITY
            lastHardBrakeUptimeSec = Double.NEGATIVE_INFINITY
            resetSegmentBuffer()
            if (remAh != null) {
                segStartRemAh = remAh
                segLastRemAh = remAh
            }
            segLastPackVolts = livePackVolts
            segLastBand = currentBand
        } else {
            val dt = if (lastStepUptimeSec.isFinite()) uptimeSec - lastStepUptimeSec else 0.0
            lastStepUptimeSec = uptimeSec
            val effectivePower = powerWatts
                ?: (if (bmsConnected) bmsTelemetry.dischargePowerWatts else null)
                ?: 0.0
            var dWh = 0.0
            if (dt in 0.005..3.0 && (speedKmh > 0.3 || abs(effectivePower) > 8.0)) {
                dWh = effectivePower * (dt / 3600.0)
                netConsumedWh = max(0.0, netConsumedWh + dWh)
            }
            val nextSessionDist = max(sessionDistanceKm, max(0.0, tripDistanceKm - startTripKm))
            val dKm = max(0.0, nextSessionDist - sessionDistanceKm)
            sessionDistanceKm = nextSessionDist
            sessionDurationSec = max(sessionDurationSec, max(0.0, tripDurationSec - startDurationSec))
            sessionMaxSpeedKmh = max(sessionMaxSpeedKmh, speedKmh)
            sessionPeakPowerWatts = max(sessionPeakPowerWatts, effectivePower)
            if (dynRefUptimeSec.isFinite()) {
                val dynDt = uptimeSec - dynRefUptimeSec
                if (dynDt in 0.45..1.8) {
                    val dvMs = (speedKmh - dynRefSpeedKmh) / 3.6
                    val accelMs2 = dvMs / dynDt
                    if (accelMs2 in 0.2..11.5) {
                        val g = accelMs2 / 9.80665
                        if (g > sessionPeakAccelG && speedKmh >= 6.0) {
                            sessionPeakAccelG = g
                        }
                    }
                    val powerSupportsAccel = (powerWatts == null && !bmsConnected) || effectivePower >= 1800.0
                    if (speedKmh >= 8.0 && accelMs2 >= 2.2 && powerSupportsAccel &&
                        (uptimeSec - lastHardAccelUptimeSec) >= 5.0
                    ) {
                        sessionHardAccelCount++
                        lastHardAccelUptimeSec = uptimeSec
                    } else if (dynRefSpeedKmh >= 12.0 && accelMs2 <= -3.2 &&
                        (uptimeSec - lastHardBrakeUptimeSec) >= 4.0
                    ) {
                        sessionHardBrakeCount++
                        lastHardBrakeUptimeSec = uptimeSec
                    }
                    dynRefUptimeSec = uptimeSec
                    dynRefSpeedKmh = max(0.0, speedKmh)
                } else if (dynDt > 1.8 || dynDt < 0.0) {
                    dynRefUptimeSec = uptimeSec
                    dynRefSpeedKmh = max(0.0, speedKmh)
                }
            } else {
                dynRefUptimeSec = uptimeSec
                dynRefSpeedKmh = max(0.0, speedKmh)
            }
            if (rawRemainingWh != null) {
                if (startRemainingWh == null) startRemainingWh = rawRemainingWh
                lastRemainingWh = rawRemainingWh
            }

            // Accumulate micro-segment for dual-layer learning
            if (dKm > 0.0 && dKm < 0.5) {
                segKm += dKm
            }
            if (dWh != 0.0) {
                segWh = max(0.0, segWh + dWh)
            }
            if (remAh != null) {
                if (segStartRemAh == null) segStartRemAh = remAh
                segLastRemAh = remAh
            }
            if (livePackVolts != null) segLastPackVolts = livePackVolts
            if (currentBand != null) segLastBand = currentBand

            if (segKm >= SEGMENT_COMMIT_KM) {
                commitBufferedSegment(refVolts)
            }
        }

        if (rawRemainingWh == null || remAh == null || refVolts == null) return null

        val rawKm = estimateRemainingRangeKm(
            remAh = remAh,
            designAh = designAh,
            continuousSocPct = continuousSocPct,
            refVolts = refVolts
        ).coerceIn(0.0, MAX_ESTIMATED_RANGE_KM)

        val nextRange = smoothedRangeKm?.let { prev -> prev + (rawKm - prev) * 0.25 } ?: rawKm
        smoothedRangeKm = nextRange
        return nextRange
    }

    fun finishRideSession(
        finishedAtLabel: String,
        endedAtEpochMs: Long = 0L
    ): Pair<ZeehoRideSummary?, Boolean> {
        if (!sessionActive) return null to false
        val startEpoch = sessionStartEpochMs
        val dist = sessionDistanceKm
        val dur = sessionDurationSec
        val maxSpd = sessionMaxSpeedKmh
        val peakW = sessionPeakPowerWatts
        val consumedWh = effectiveSessionConsumedWh()
        val endSoc = lastSocPercent
        val endRange = smoothedRangeKm
        val hardAccels = sessionHardAccelCount
        val hardBrakes = sessionHardBrakeCount
        val peakG = sessionPeakAccelG.takeIf { it >= 0.05 }

        val dirtyBefore = persistenceDirty
        // Commit any trailing micro-segment >= 0.05 km if the trip itself was meaningful
        if (dist >= MIN_SUMMARY_DISTANCE_KM && segKm >= MIN_FINAL_SEGMENT_KM) {
            commitBufferedSegment(segLastPackVolts)
        }

        resetActiveSessionOnly()

        if (dist < MIN_SUMMARY_DISTANCE_KM) {
            return null to false
        }

        val avgSpd = if (dur >= 5.0) {
            (dist / (dur / 3600.0)).coerceIn(0.0, maxSpd.coerceAtLeast(1.0))
        } else {
            0.0
        }
        val rideRate = if (consumedWh > 1.0) {
            (consumedWh / dist).coerceIn(MIN_WH_PER_KM, MAX_WH_PER_KM)
        } else {
            null
        }

        val learnedUpdated = persistenceDirty || (dist >= MIN_LEARN_DISTANCE_KM && rideRate != null)
        if (dist >= MIN_LEARN_DISTANCE_KM && rideRate != null && rollingWindowKm < MIN_LEARN_DISTANCE_KM) {
            // Fallback for rides without BMS SOC telemetry: still record into rolling window
            val band = endSoc?.let { socToBand(it.toDouble()) } ?: 5
            appendRollingSegment(band, dist, consumedWh)
            learnedTotalKm += dist
            recomputeLearnedBaseline()
            persistenceDirty = true
        }

        val summary = ZeehoRideSummary(
            distanceKm = dist,
            durationSec = dur,
            maxSpeedKmh = maxSpd,
            avgSpeedKmh = avgSpd,
            peakPowerWatts = peakW,
            consumedWh = consumedWh,
            rideWhPerKm = rideRate,
            learnedWhPerKm = learnedWhPerKm,
            finishedAtLabel = finishedAtLabel,
            startedAtEpochMs = startEpoch,
            endedAtEpochMs = endedAtEpochMs,
            endSocPercent = endSoc,
            endRangeKm = endRange,
            hardAccelCount = hardAccels,
            hardBrakeCount = hardBrakes,
            peakAccelG = peakG
        )
        return summary to (learnedUpdated || persistenceDirty != dirtyBefore)
    }

    private fun commitBufferedSegment(refVolts: Double?) {
        val km = segKm
        val wh = segWh
        val startAh = segStartRemAh
        val endAh = segLastRemAh
        val volts = segLastPackVolts ?: refVolts
        val band = segLastBand
        resetSegmentBuffer()
        if (endAh != null) {
            segStartRemAh = endAh
            segLastRemAh = endAh
        }
        segLastPackVolts = volts
        segLastBand = band

        if (km < MIN_FINAL_SEGMENT_KM || wh <= 0.2) return
        val clampedRate = (wh / km).coerceIn(MIN_WH_PER_KM, MAX_WH_PER_KM)
        val sanitizedWh = clampedRate * km

        // Derive authentic Ah consumed in this micro-segment:
        // Prefer real ANT BMS remainingCapacityAh delta when sane (no charging jump / reset),
        // fallback to sanitizedWh / livePackVolts (which still encodes low-SOC voltage sag).
        val bmsDeltaAh = if (startAh != null && endAh != null && startAh > endAh) startAh - endAh else null
        val approxAhFromPower = if (volts != null && volts > 20.0) sanitizedWh / volts else 0.0
        val segAh = when {
            bmsDeltaAh != null && approxAhFromPower > 0.001 &&
                bmsDeltaAh in (approxAhFromPower * 0.45)..(approxAhFromPower * 2.2) -> bmsDeltaAh
            bmsDeltaAh != null && bmsDeltaAh in 0.002..2.5 && approxAhFromPower <= 0.001 -> bmsDeltaAh
            else -> approxAhFromPower
        }

        val targetBand = band ?: 5
        if (band != null && segAh > 0.0005) {
            bands[targetBand].add(km = km, ah = segAh, wh = sanitizedWh)
        }
        appendRollingSegment(targetBand, km, sanitizedWh)
        learnedTotalKm += km
        recomputeLearnedBaseline()
        persistenceDirty = true
    }

    private fun appendRollingSegment(band: Int, km: Double, wh: Double) {
        if (km <= 0.0 || wh <= 0.0) return
        rollingWindow.addLast(RollingSegment(band.coerceIn(0, SOC_BAND_COUNT - 1), km, wh))
        rollingWindowKm += km

        while (rollingWindowKm > ROLLING_WINDOW_KM + 1e-6 && rollingWindow.isNotEmpty()) {
            val excess = rollingWindowKm - ROLLING_WINDOW_KM
            val oldest = rollingWindow.first()
            if (oldest.distanceKm <= excess + 1e-6) {
                rollingWindow.removeFirst()
                rollingWindowKm = max(0.0, rollingWindowKm - oldest.distanceKm)
            } else {
                val keepFraction = (oldest.distanceKm - excess) / oldest.distanceKm
                oldest.distanceKm -= excess
                oldest.whUsed *= keepFraction
                rollingWindowKm = ROLLING_WINDOW_KM
                break
            }
        }
    }

    /**
     * Computes recency-weighted Wh/km over the last <=20 km rolling window.
     * Weight decays linearly from 1.0 (newest) to 0.5 (20 km ago): ~58% on recent 10 km, ~42% on 10–20 km.
     */
    private fun computeRecentWeightedWhPerKm(): Double? {
        if (rollingWindow.isEmpty() || rollingWindowKm < MIN_LEARN_DISTANCE_KM) return null
        var distBehind = 0.0
        var sumWKm = 0.0
        var sumWWh = 0.0
        for (i in rollingWindow.lastIndex downTo 0) {
            val seg = rollingWindow[i]
            val midDist = (distBehind + seg.distanceKm * 0.5).coerceIn(0.0, ROLLING_WINDOW_KM)
            val w = 1.0 - 0.5 * (midDist / ROLLING_WINDOW_KM)
            sumWKm += w * seg.distanceKm
            sumWWh += w * seg.whUsed
            distBehind += seg.distanceKm
        }
        if (sumWKm <= 0.05) return null
        return (sumWWh / sumWKm).coerceIn(MIN_WH_PER_KM, MAX_WH_PER_KM)
    }

    private fun computeHistoricalGlobalWhPerKm(): Double? {
        var totalKm = 0.0
        var totalWh = 0.0
        for (b in bands) {
            if (b.distanceKm > 0.0 && b.whUsed > 0.0) {
                totalKm += b.distanceKm
                totalWh += b.whUsed
            }
        }
        if (totalKm < MIN_BAND_DISPLAY_KM || totalWh <= 1.0) return null
        return (totalWh / totalKm).coerceIn(MIN_WH_PER_KM, MAX_WH_PER_KM)
    }

    /**
     * Ratio of recent 20 km actual consumption vs. long-term historical expectation for those exact SOC bands.
     * > 1.0 means riding harder / colder / heavier today; < 1.0 means gentler / warmer today.
     */
    private fun computeStyleFactor(): Double {
        if (rollingWindow.isEmpty() || rollingWindowKm < 0.4) return 1.0
        val globalHistWhPerKm = computeHistoricalGlobalWhPerKm() ?: return 1.0
        var distBehind = 0.0
        var actualWeightedWh = 0.0
        var expectedWeightedWh = 0.0
        for (i in rollingWindow.lastIndex downTo 0) {
            val seg = rollingWindow[i]
            val midDist = (distBehind + seg.distanceKm * 0.5).coerceIn(0.0, ROLLING_WINDOW_KM)
            val w = 1.0 - 0.5 * (midDist / ROLLING_WINDOW_KM)
            val expectedRate = bands[seg.band].whPerKmOrNull() ?: globalHistWhPerKm
            actualWeightedWh += w * seg.whUsed
            expectedWeightedWh += w * seg.distanceKm * expectedRate
            distBehind += seg.distanceKm
        }
        if (expectedWeightedWh <= 1.0) return 1.0
        val raw = (actualWeightedWh / expectedWeightedWh).coerceIn(0.70, 1.45)
        // Smoothly ramp authority in as rolling window builds from 0.4 km -> 3.0 km
        val authority = ((rollingWindowKm - 0.4) / 2.6).coerceIn(0.0, 1.0)
        return 1.0 + (raw - 1.0) * authority
    }

    private fun recomputeLearnedBaseline() {
        val recent = computeRecentWeightedWhPerKm()
        val historical = computeHistoricalGlobalWhPerKm()
        learnedWhPerKm = when {
            recent != null && rollingWindowKm >= 2.0 -> recent
            recent != null -> {
                val prior = historical ?: fallbackPriorWhPerKm
                val blend = (rollingWindowKm / 2.0).coerceIn(0.0, 1.0)
                (prior * (1.0 - blend) + recent * blend).coerceIn(MIN_WH_PER_KM, MAX_WH_PER_KM)
            }
            historical != null -> historical
            else -> fallbackPriorWhPerKm
        }
    }

    /**
     * Integrates remaining range across all remaining 10% SOC bands and applies the recent 20 km style factor.
     */
    private fun estimateRemainingRangeKm(
        remAh: Double,
        designAh: Double?,
        continuousSocPct: Double?,
        refVolts: Double
    ): Double {
        val anyBandLearned = bands.any { it.kmPerAhOrNull() != null }
        val usableRemAh = remAh * USABLE_ENERGY_FACTOR

        // Pure cold start (no SOC band data yet): exact nominal energy / baseline rate
        if (!anyBandLearned || continuousSocPct == null || continuousSocPct <= 0.5) {
            val consumedWh = effectiveSessionConsumedWh()
            val effectiveWhPerKm = if (sessionDistanceKm >= 0.4 && consumedWh > 3.0 && rollingWindowKm < 2.0) {
                val sessionRate = (consumedWh / sessionDistanceKm).coerceIn(MIN_WH_PER_KM, MAX_WH_PER_KM)
                val blend = ((sessionDistanceKm - 0.4) / 2.6).coerceIn(0.0, 0.55)
                learnedWhPerKm * (1.0 - blend) + sessionRate * blend
            } else {
                learnedWhPerKm
            }
            return (usableRemAh * refVolts) / effectiveWhPerKm
        }

        // Compute learned average km/Ah normalized to mid-band (curve = 1.00) for projecting unvisited bands
        var normKmAhSum = 0.0
        var normWeightSum = 0.0
        for (b in 0 until SOC_BAND_COUNT) {
            val measured = bands[b].kmPerAhOrNull() ?: continue
            val w = min(bands[b].distanceKm, 25.0)
            normKmAhSum += (measured / BAND_VOLTAGE_CURVE[b]) * w
            normWeightSum += w
        }
        val baseMidKmPerAh = if (normWeightSum > 0.0) {
            normKmAhSum / normWeightSum
        } else {
            refVolts / learnedWhPerKm
        }

        // Distribute usable remaining Ah across bands from current SOC down to 0%
        val effectiveDesignAh = designAh?.takeIf { it > 1.0 } ?: (remAh / (continuousSocPct / 100.0))
        val usableAhPerPct = (effectiveDesignAh * USABLE_ENERGY_FACTOR) / 100.0

        var remainingSoc = continuousSocPct.coerceIn(0.0, 100.0)
        var integratedKm = 0.0
        val topBand = socToBand(remainingSoc)
        for (b in topBand downTo 0) {
            val bandFloor = b * 10.0
            val pctInBand = (remainingSoc - bandFloor).coerceIn(0.0, 10.0)
            if (pctInBand <= 0.0) continue
            val ahInBand = pctInBand * usableAhPerPct

            val priorBandKmPerAh = baseMidKmPerAh * BAND_VOLTAGE_CURVE[b]
            val measuredBandKmPerAh = bands[b].kmPerAhOrNull()
            val bandKmPerAh = if (measuredBandKmPerAh != null) {
                val conf = (bands[b].distanceKm / BAND_FULL_CONFIDENCE_KM).coerceIn(0.0, 1.0)
                priorBandKmPerAh * (1.0 - conf) + measuredBandKmPerAh * conf
            } else {
                priorBandKmPerAh
            }
            integratedKm += ahInBand * bandKmPerAh
            remainingSoc = bandFloor
        }

        val styleFactor = computeStyleFactor()
        return integratedKm / styleFactor
    }

    private fun socToBand(socPct: Double): Int =
        ((socPct.coerceIn(0.0, 99.999)) / 10.0).toInt().coerceIn(0, SOC_BAND_COUNT - 1)

    private fun effectiveSessionConsumedWh(): Double {
        val startWh = startRemainingWh
        val endWh = lastRemainingWh
        val bmsDeltaWh = if (startWh != null && endWh != null && startWh > endWh) {
            startWh - endWh
        } else {
            0.0
        }
        return if (netConsumedWh < 1.0 && bmsDeltaWh > 5.0) bmsDeltaWh else netConsumedWh
    }

    private fun resetSegmentBuffer() {
        segKm = 0.0
        segWh = 0.0
        segStartRemAh = null
        segLastRemAh = null
        segLastPackVolts = null
        segLastBand = null
    }

    private fun resetActiveSessionOnly() {
        sessionActive = false
        sessionStartEpochMs = 0L
        lastStepUptimeSec = Double.NaN
        startTripKm = 0.0
        startDurationSec = 0.0
        sessionDistanceKm = 0.0
        sessionDurationSec = 0.0
        sessionMaxSpeedKmh = 0.0
        sessionPeakPowerWatts = 0.0
        netConsumedWh = 0.0
        startRemainingWh = null
        lastRemainingWh = null
        sessionHardAccelCount = 0
        sessionHardBrakeCount = 0
        sessionPeakAccelG = 0.0
        dynRefUptimeSec = Double.NaN
        dynRefSpeedKmh = 0.0
        lastHardAccelUptimeSec = Double.NEGATIVE_INFINITY
        lastHardBrakeUptimeSec = Double.NEGATIVE_INFINITY
        resetSegmentBuffer()
    }

    private fun fmt2(v: Double): String = String.format(Locale.US, "%.2f", v)
    private fun fmt3(v: Double): String = String.format(Locale.US, "%.3f", v)
    private fun fmt4(v: Double): String = String.format(Locale.US, "%.4f", v)
}
