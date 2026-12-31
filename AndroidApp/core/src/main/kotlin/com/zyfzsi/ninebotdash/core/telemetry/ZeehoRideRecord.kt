// Copyright (c) 2026 ZEE5Dash Contributors (derived from zyfzsi/NinebotDash, GPL-3.0-only)
// SPDX-License-Identifier: GPL-3.0-only

package com.zyfzsi.ninebotdash.core.telemetry

import kotlin.math.max

/**
 * Persisted single-ride telemetry archive entry stored in local JSONL history.
 *
 * Only the latest (pinned) record surfaces [endSocPercent] and [endRangeKm] in UI;
 * older historical records intentionally omit remaining-range estimates.
 */
data class ZeehoRideRecord(
    val id: Long,
    val startedAtEpochMs: Long,
    val endedAtEpochMs: Long,
    val distanceKm: Double,
    val durationSec: Double,
    val avgSpeedKmh: Double,
    val maxSpeedKmh: Double,
    val peakPowerWatts: Double,
    val consumedWh: Double,
    val rideWhPerKm: Double?,
    val endSocPercent: Int?,
    val endRangeKm: Double?,
    val endReason: String,
    val hardAccelCount: Int = 0,
    val hardBrakeCount: Int = 0,
    val peakAccelG: Double? = null
)

data class ZeehoRideTotals(
    val rideCount: Int = 0,
    val totalDistanceKm: Double = 0.0,
    val totalDurationSec: Double = 0.0,
    val weightedAvgWhPerKm: Double? = null,
    val bestMaxSpeedKmh: Double = 0.0,
    val bestPeakPowerWatts: Double = 0.0
)

object ZeehoRideStats {
    fun compute(records: List<ZeehoRideRecord>): ZeehoRideTotals {
        if (records.isEmpty()) return ZeehoRideTotals()
        var dist = 0.0
        var dur = 0.0
        var weightedNum = 0.0
        var weightedDen = 0.0
        var bestSpd = 0.0
        var bestPwr = 0.0
        for (r in records) {
            val d = max(0.0, r.distanceKm)
            dist += d
            dur += max(0.0, r.durationSec)
            if (r.maxSpeedKmh.isFinite()) bestSpd = max(bestSpd, r.maxSpeedKmh)
            if (r.peakPowerWatts.isFinite()) bestPwr = max(bestPwr, r.peakPowerWatts)
            val rate = r.rideWhPerKm
            if (rate != null && rate.isFinite() && rate > 0.0 && d > 0.0) {
                weightedNum += rate * d
                weightedDen += d
            }
        }
        return ZeehoRideTotals(
            rideCount = records.size,
            totalDistanceKm = dist,
            totalDurationSec = dur,
            weightedAvgWhPerKm = if (weightedDen > 0.0) weightedNum / weightedDen else null,
            bestMaxSpeedKmh = bestSpd,
            bestPeakPowerWatts = bestPwr
        )
    }
}

/**
 * Dependency-free single-line JSON codec for [ZeehoRideRecord] JSONL persistence.
 */
object ZeehoRideRecordCodec {
    fun encode(r: ZeehoRideRecord): String {
        val sb = StringBuilder(256)
        sb.append('{')
        sb.append("\"id\":").append(r.id)
        sb.append(",\"startedAtEpochMs\":").append(r.startedAtEpochMs)
        sb.append(",\"endedAtEpochMs\":").append(r.endedAtEpochMs)
        sb.append(",\"distanceKm\":").append(fmtNum(r.distanceKm))
        sb.append(",\"durationSec\":").append(fmtNum(r.durationSec))
        sb.append(",\"avgSpeedKmh\":").append(fmtNum(r.avgSpeedKmh))
        sb.append(",\"maxSpeedKmh\":").append(fmtNum(r.maxSpeedKmh))
        sb.append(",\"peakPowerWatts\":").append(fmtNum(r.peakPowerWatts))
        sb.append(",\"consumedWh\":").append(fmtNum(r.consumedWh))
        if (r.rideWhPerKm != null && r.rideWhPerKm.isFinite()) {
            sb.append(",\"rideWhPerKm\":").append(fmtNum(r.rideWhPerKm))
        }
        if (r.endSocPercent != null) {
            sb.append(",\"endSocPercent\":").append(r.endSocPercent.coerceIn(0, 100))
        }
        if (r.endRangeKm != null && r.endRangeKm.isFinite()) {
            sb.append(",\"endRangeKm\":").append(fmtNum(r.endRangeKm))
        }
        if (r.hardAccelCount > 0) {
            sb.append(",\"hardAccelCount\":").append(r.hardAccelCount)
        }
        if (r.hardBrakeCount > 0) {
            sb.append(",\"hardBrakeCount\":").append(r.hardBrakeCount)
        }
        if (r.peakAccelG != null && r.peakAccelG.isFinite() && r.peakAccelG > 0.0) {
            sb.append(",\"peakAccelG\":").append(fmtNum(r.peakAccelG))
        }
        sb.append(",\"endReason\":\"").append(escapeJson(r.endReason)).append('"')
        sb.append('}')
        return sb.toString()
    }

    fun decodeOrNull(line: String): ZeehoRideRecord? {
        val s = line.trim()
        if (s.length < 2 || !s.startsWith('{') || !s.endsWith('}')) return null
        return runCatching {
            val fields = parseFlatObject(s) ?: return null
            val endedAt = fields["endedAtEpochMs"]?.toLongOrNull() ?: return null
            val id = fields["id"]?.toLongOrNull() ?: endedAt
            val dist = fields["distanceKm"]?.toDoubleOrNull()?.takeIf { it.isFinite() && it >= 0.0 } ?: return null
            ZeehoRideRecord(
                id = id,
                startedAtEpochMs = fields["startedAtEpochMs"]?.toLongOrNull() ?: 0L,
                endedAtEpochMs = endedAt,
                distanceKm = dist,
                durationSec = fields["durationSec"]?.toDoubleOrNull()?.takeIf { it.isFinite() && it >= 0.0 } ?: 0.0,
                avgSpeedKmh = fields["avgSpeedKmh"]?.toDoubleOrNull()?.takeIf { it.isFinite() && it >= 0.0 } ?: 0.0,
                maxSpeedKmh = fields["maxSpeedKmh"]?.toDoubleOrNull()?.takeIf { it.isFinite() && it >= 0.0 } ?: 0.0,
                peakPowerWatts = fields["peakPowerWatts"]?.toDoubleOrNull()?.takeIf { it.isFinite() && it >= 0.0 } ?: 0.0,
                consumedWh = fields["consumedWh"]?.toDoubleOrNull()?.takeIf { it.isFinite() && it >= 0.0 } ?: 0.0,
                rideWhPerKm = fields["rideWhPerKm"]?.toDoubleOrNull()?.takeIf { it.isFinite() && it > 0.0 },
                endSocPercent = fields["endSocPercent"]?.toIntOrNull()?.coerceIn(0, 100),
                endRangeKm = fields["endRangeKm"]?.toDoubleOrNull()?.takeIf { it.isFinite() && it >= 0.0 },
                endReason = fields["endReason"].orEmpty(),
                hardAccelCount = fields["hardAccelCount"]?.toIntOrNull()?.coerceAtLeast(0) ?: 0,
                hardBrakeCount = fields["hardBrakeCount"]?.toIntOrNull()?.coerceAtLeast(0) ?: 0,
                peakAccelG = fields["peakAccelG"]?.toDoubleOrNull()?.takeIf { it.isFinite() && it > 0.0 }
            )
        }.getOrNull()
    }

    private fun fmtNum(v: Double): String = if (v.isFinite()) v.toString() else "0.0"

    private fun escapeJson(s: String): String {
        val out = StringBuilder(s.length + 8)
        for (ch in s) {
            when (ch) {
                '\\' -> out.append("\\\\")
                '"' -> out.append("\\\"")
                '\n' -> out.append("\\n")
                '\r' -> out.append("\\r")
                '\t' -> out.append("\\t")
                else -> out.append(ch)
            }
        }
        return out.toString()
    }

    private fun parseFlatObject(json: String): Map<String, String>? {
        val out = HashMap<String, String>()
        var i = 1
        val n = json.length - 1
        while (i < n) {
            while (i < n && (json[i].isWhitespace() || json[i] == ',')) i++
            if (i >= n) break
            if (json[i] != '"') return null
            val (key, afterKey) = readString(json, i) ?: return null
            i = afterKey
            while (i < n && json[i].isWhitespace()) i++
            if (i >= n || json[i] != ':') return null
            i++
            while (i < n && json[i].isWhitespace()) i++
            if (i >= n) return null
            if (json[i] == '"') {
                val (v, afterVal) = readString(json, i) ?: return null
                out[key] = v
                i = afterVal
            } else {
                val start = i
                while (i < n && json[i] != ',' && json[i] != '}') i++
                val raw = json.substring(start, i).trim()
                if (raw.isEmpty()) return null
                if (raw != "null") out[key] = raw
            }
        }
        return out
    }

    private fun readString(s: String, startQuote: Int): Pair<String, Int>? {
        val sb = StringBuilder()
        var i = startQuote + 1
        while (i < s.length) {
            val ch = s[i]
            if (ch == '\\') {
                if (i + 1 >= s.length) return null
                when (val esc = s[i + 1]) {
                    '"' -> sb.append('"')
                    '\\' -> sb.append('\\')
                    'n' -> sb.append('\n')
                    'r' -> sb.append('\r')
                    't' -> sb.append('\t')
                    else -> sb.append(esc)
                }
                i += 2
            } else if (ch == '"') {
                return sb.toString() to (i + 1)
            } else {
                sb.append(ch)
                i++
            }
        }
        return null
    }
}

/**
 * Pure JVM detector for ending and archiving NON-streaming rides when controller BLE stays
 * permanently powered (e.g. Suniu controller wired to constant battery power).
 *
 * Uses two head-unit / motion signals instead of controller BLE disconnect:
 * 1. Primary: AE5i head-unit multimedia BLE (`ZEEHO-XXXXXX`) was observed during this ride and
 *    subsequently went silent for [headUnitSilenceMs] while stationary.
 * 2. Fallback: Vehicle remains stationary (`speedKmh <= 0.5`) for [stationaryFallbackMs] (3 min).
 */
class ZeehoRideEndDetector(
    private val headUnitSilenceMs: Long = 25_000L,
    private val stationaryFallbackMs: Long = 180_000L
) {
    private var headUnitSeenInRide: Boolean = false
    private var lastHeadUnitSeenMs: Long = 0L
    private var stationarySinceMs: Long? = null

    fun reset() {
        headUnitSeenInRide = false
        lastHeadUnitSeenMs = 0L
        stationarySinceMs = null
    }

    fun evaluate(
        nowMs: Long,
        hasEligibleActiveRide: Boolean,
        isStreaming: Boolean,
        speedKmh: Double,
        headUnitBleLastSeenMs: Long
    ): String? {
        if (!hasEligibleActiveRide) {
            reset()
            return null
        }
        if (headUnitBleLastSeenMs > 0L && headUnitBleLastSeenMs >= lastHeadUnitSeenMs) {
            if ((nowMs - headUnitBleLastSeenMs) < headUnitSilenceMs) {
                headUnitSeenInRide = true
            }
            lastHeadUnitSeenMs = headUnitBleLastSeenMs
        }
        if (isStreaming) {
            stationarySinceMs = null
            return null
        }

        if (headUnitSeenInRide &&
            speedKmh <= 1.0 &&
            lastHeadUnitSeenMs > 0L &&
            (nowMs - lastHeadUnitSeenMs) >= headUnitSilenceMs
        ) {
            reset()
            return "锁车归档"
        }

        if (speedKmh <= 0.5) {
            val since = stationarySinceMs
            if (since == null) {
                stationarySinceMs = nowMs
            } else if ((nowMs - since) >= stationaryFallbackMs) {
                reset()
                return "驻车归档"
            }
        } else {
            stationarySinceMs = null
        }
        return null
    }
}
