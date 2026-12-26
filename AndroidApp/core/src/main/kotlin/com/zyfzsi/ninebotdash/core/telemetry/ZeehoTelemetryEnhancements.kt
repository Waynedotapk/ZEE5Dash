// Copyright (c) 2026 ZEE5Dash Contributors (derived from zyfzsi/NinebotDash, GPL-3.0-only)
// SPDX-License-Identifier: GPL-3.0-only

package com.zyfzsi.ninebotdash.core.telemetry

import com.zyfzsi.ninebotdash.core.bms.BMSTelemetry
import com.zyfzsi.ninebotdash.core.controller.ExternalControllerTelemetry
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * User-customizable redline thresholds for the global top-center dashboard micro-alert overlay.
 * During normal operation the overlay draws zero pixels.
 */
data class ZeehoPowertrainAlertConfig(
    val enabled: Boolean = true,
    val controllerTempWarnC: Int = DEFAULT_CONTROLLER_TEMP_C,
    val motorTempWarnC: Int = DEFAULT_MOTOR_TEMP_C,
    val batteryTempWarnC: Int = DEFAULT_BATTERY_TEMP_C,
    val cellDeltaWarnMv: Int = DEFAULT_CELL_DELTA_MV
) {
    fun normalized(): ZeehoPowertrainAlertConfig = copy(
        controllerTempWarnC = controllerTempWarnC.coerceIn(65, 125),
        motorTempWarnC = motorTempWarnC.coerceIn(80, 150),
        batteryTempWarnC = batteryTempWarnC.coerceIn(40, 75),
        cellDeltaWarnMv = cellDeltaWarnMv.coerceIn(30, 250)
    )

    companion object {
        const val DEFAULT_CONTROLLER_TEMP_C = 90
        const val DEFAULT_MOTOR_TEMP_C = 115
        const val DEFAULT_BATTERY_TEMP_C = 55
        const val DEFAULT_CELL_DELTA_MV = 100

        val DEFAULT = ZeehoPowertrainAlertConfig()
    }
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
            val ctrlT = controllerTelemetry.controllerTempC
            if (ctrlT != null && ctrlT in -20..180 && ctrlT >= cfg.controllerTempWarnC) {
                items.add("控温 ${ctrlT}°C")
                if (ctrlT >= cfg.controllerTempWarnC + 12) critical = true
            }
            val motorT = controllerTelemetry.motorTempC
            if (motorT != null && motorT in -20..220 && motorT >= cfg.motorTempWarnC) {
                items.add("电机 ${motorT}°C")
                if (motorT >= cfg.motorTempWarnC + 15) critical = true
            }
        }

        if (bmsConnected) {
            val maxBatT = bmsTelemetry.temperaturesC
                .asSequence()
                .filter { it.isFinite() && it in -20.0..130.0 }
                .maxOrNull()
            if (maxBatT != null && maxBatT >= cfg.batteryTempWarnC.toDouble()) {
                items.add("电池 ${maxBatT.roundToInt()}°C")
                if (maxBatT >= (cfg.batteryTempWarnC + 8).toDouble()) critical = true
            }
            val deltaMv = bmsTelemetry.deltaCellMillivolts
            if (deltaMv != null && deltaMv in 1..2000 && deltaMv >= cfg.cellDeltaWarnMv) {
                items.add("压差 ${deltaMv}mV")
                if (deltaMv >= cfg.cellDeltaWarnMv + 60) critical = true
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
    val endRangeKm: Double? = null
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
            endReason = endReason
        )
    }
}

/**
 * Self-learning BMS remaining-range (`Ah -> km`) estimator & single-ride energy tracker.
 *
 * - Converts live BMS `remainingCapacityAh` (or `socPercent * designCapacityAh`) into usable Wh
 *   using nominal pack voltage so full-throttle voltage sag never causes false range drops.
 * - Blends the persisted historical `learnedWhPerKm` with the active ride's rolling consumption
 *   once >= 0.4 km has been ridden.
 * - Updates `learnedWhPerKm` with a distance-weighted EMA whenever a ride >= 0.8 km finishes.
 */
class ZeehoEnergyAndRideTracker(
    initialLearnedWhPerKm: Double = DEFAULT_WH_PER_KM,
    initialLearnedTotalKm: Double = 0.0
) {
    companion object {
        const val DEFAULT_WH_PER_KM = 28.0
        const val MIN_WH_PER_KM = 14.0
        const val MAX_WH_PER_KM = 75.0
        const val USABLE_ENERGY_FACTOR = 0.94
        const val MIN_SUMMARY_DISTANCE_KM = 0.15
        const val MIN_LEARN_DISTANCE_KM = 0.80
    }

    var learnedWhPerKm: Double = initialLearnedWhPerKm.coerceIn(MIN_WH_PER_KM, MAX_WH_PER_KM)
        private set

    var learnedTotalKm: Double = max(0.0, initialLearnedTotalKm)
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

    val hasEligibleActiveRide: Boolean
        get() = sessionActive && sessionDistanceKm >= MIN_SUMMARY_DISTANCE_KM

    fun resetLearnedBaseline() {
        learnedWhPerKm = DEFAULT_WH_PER_KM
        learnedTotalKm = 0.0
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
        epochMs: Long = 0L
    ): Double? {
        if (isSimulated) return null

        val refVolts = nominalVolts?.takeIf { it in 24..120 }?.toDouble()
            ?: packVolts?.takeIf { it.isFinite() && it in 20.0..130.0 }
            ?: bmsTelemetry.packVoltageVolts?.takeIf { it.isFinite() && it in 20.0..130.0 }

        val remAh = if (bmsConnected) {
            bmsTelemetry.remainingCapacityAh?.takeIf { it.isFinite() && it in 0.01..500.0 }
                ?: if (bmsTelemetry.socPercent != null && bmsTelemetry.designCapacityAh != null &&
                    bmsTelemetry.designCapacityAh.isFinite() && bmsTelemetry.designCapacityAh > 1.0
                ) {
                    (bmsTelemetry.socPercent.coerceIn(0, 100) / 100.0) * bmsTelemetry.designCapacityAh
                } else {
                    null
                }
        } else {
            null
        }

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
        } else {
            val dt = if (lastStepUptimeSec.isFinite()) uptimeSec - lastStepUptimeSec else 0.0
            lastStepUptimeSec = uptimeSec
            val effectivePower = powerWatts
                ?: (if (bmsConnected) bmsTelemetry.dischargePowerWatts else null)
                ?: 0.0
            if (dt in 0.005..3.0 && (speedKmh > 0.3 || abs(effectivePower) > 8.0)) {
                netConsumedWh = max(0.0, netConsumedWh + effectivePower * (dt / 3600.0))
            }
            sessionDistanceKm = max(sessionDistanceKm, max(0.0, tripDistanceKm - startTripKm))
            sessionDurationSec = max(sessionDurationSec, max(0.0, tripDurationSec - startDurationSec))
            sessionMaxSpeedKmh = max(sessionMaxSpeedKmh, speedKmh)
            sessionPeakPowerWatts = max(sessionPeakPowerWatts, effectivePower)
            if (rawRemainingWh != null) {
                if (startRemainingWh == null) startRemainingWh = rawRemainingWh
                lastRemainingWh = rawRemainingWh
            }
        }

        if (rawRemainingWh == null) return null

        val usableWh = rawRemainingWh * USABLE_ENERGY_FACTOR
        val consumedWh = effectiveSessionConsumedWh()
        val effectiveWhPerKm = if (sessionDistanceKm >= 0.4 && consumedWh > 3.0) {
            val sessionRate = (consumedWh / sessionDistanceKm).coerceIn(MIN_WH_PER_KM, MAX_WH_PER_KM)
            val blend = ((sessionDistanceKm - 0.4) / 2.6).coerceIn(0.0, 0.55)
            learnedWhPerKm * (1.0 - blend) + sessionRate * blend
        } else {
            learnedWhPerKm
        }

        val rawKm = (usableWh / effectiveWhPerKm).coerceIn(0.0, 350.0)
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

        var learnedUpdated = false
        if (dist >= MIN_LEARN_DISTANCE_KM && rideRate != null) {
            val alpha = (dist / (dist + 8.0)).coerceIn(0.08, 0.45)
            learnedWhPerKm = (learnedWhPerKm * (1.0 - alpha) + rideRate * alpha)
                .coerceIn(MIN_WH_PER_KM, MAX_WH_PER_KM)
            learnedTotalKm += dist
            learnedUpdated = true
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
            endRangeKm = endRange
        )
        return summary to learnedUpdated
    }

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
    }
}
