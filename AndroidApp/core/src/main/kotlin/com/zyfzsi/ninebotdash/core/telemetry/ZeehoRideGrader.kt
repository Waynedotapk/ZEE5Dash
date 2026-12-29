// Copyright (c) 2026 ZEE5Dash Contributors (derived from zyfzsi/NinebotDash, GPL-3.0-only)
// SPDX-License-Identifier: GPL-3.0-only

package com.zyfzsi.ninebotdash.core.telemetry

import java.util.Calendar
import java.util.Locale
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

enum class ZeehoRideCommentTone {
    KNIGHT,
    HUMOR
}

enum class ZeehoRideGradeAccent {
    CYAN,
    PURPLE,
    GREEN,
    SLATE
}

/**
 * Computed emotional-value grade & dual-tone commentary for any ride (zero extra disk storage;
 * works identically on brand-new rides and legacy archived records).
 */
data class ZeehoRideGrade(
    val score: Int,
    val grade: String,
    val accent: ZeehoRideGradeAccent,
    val subTag: String,
    val knightTitle: String,
    val knightComment: String,
    val humorTitle: String,
    val humorComment: String,
    val defaultTone: ZeehoRideCommentTone,
    val perfScore: Int,
    val effScore: Int,
    val smoothScore: Int,
    val enduranceScore: Int
) {
    fun titleFor(tone: ZeehoRideCommentTone): String =
        if (tone == ZeehoRideCommentTone.KNIGHT) knightTitle else humorTitle

    fun commentFor(tone: ZeehoRideCommentTone): String =
        if (tone == ZeehoRideCommentTone.KNIGHT) knightComment else humorComment
}

object ZeehoRideGrader {
    fun evaluate(
        summary: ZeehoRideSummary,
        packSpecLabel: String? = null
    ): ZeehoRideGrade = evaluate(
        distanceKm = summary.distanceKm,
        maxSpeedKmh = summary.maxSpeedKmh,
        peakPowerWatts = summary.peakPowerWatts,
        rideWhPerKm = summary.rideWhPerKm,
        baselineWhPerKm = summary.learnedWhPerKm,
        hardAccelCount = summary.hardAccelCount,
        hardBrakeCount = summary.hardBrakeCount,
        endedAtEpochMs = summary.endedAtEpochMs,
        packSpecLabel = packSpecLabel
    )

    fun evaluate(
        record: ZeehoRideRecord,
        baselineWhPerKm: Double = ZeehoEnergyAndRideTracker.DEFAULT_WH_PER_KM,
        packSpecLabel: String? = null
    ): ZeehoRideGrade = evaluate(
        distanceKm = record.distanceKm,
        maxSpeedKmh = record.maxSpeedKmh,
        peakPowerWatts = record.peakPowerWatts,
        rideWhPerKm = record.rideWhPerKm,
        baselineWhPerKm = baselineWhPerKm,
        hardAccelCount = record.hardAccelCount,
        hardBrakeCount = record.hardBrakeCount,
        endedAtEpochMs = record.endedAtEpochMs,
        packSpecLabel = packSpecLabel
    )

    fun evaluate(
        distanceKm: Double,
        maxSpeedKmh: Double,
        peakPowerWatts: Double,
        rideWhPerKm: Double?,
        baselineWhPerKm: Double = ZeehoEnergyAndRideTracker.DEFAULT_WH_PER_KM,
        hardAccelCount: Int = 0,
        hardBrakeCount: Int = 0,
        endedAtEpochMs: Long = 0L,
        packSpecLabel: String? = null
    ): ZeehoRideGrade {
        val dist = max(0.0, distanceKm)
        val maxSpd = max(0.0, maxSpeedKmh)
        val peakW = max(0.0, peakPowerWatts)
        val baseWh = baselineWhPerKm.coerceIn(
            ZeehoEnergyAndRideTracker.MIN_WH_PER_KM,
            ZeehoEnergyAndRideTracker.MAX_WH_PER_KM
        )
        val actualWh = rideWhPerKm?.takeIf { it.isFinite() && it > 0.0 } ?: baseWh
        val effRatio = actualWh / baseWh
        val accel = max(0, hardAccelCount)
        val brake = max(0, hardBrakeCount)

        val hour = if (endedAtEpochMs > 0L) {
            Calendar.getInstance().apply { timeInMillis = endedAtEpochMs }.get(Calendar.HOUR_OF_DAY)
        } else {
            14
        }
        val isNight = hour >= 22 || hour < 5
        val isDawn = hour in 5..7

        // 4 transparent dimension sub-scores (0..100)
        val perfScore = (
            52.0 +
                min(26.0, max(0.0, (maxSpd - 20.0) * 0.45)) +
                min(16.0, max(0.0, (peakW - 800.0) / 320.0)) +
                min(6.0, accel * 1.2)
            ).roundToInt().coerceIn(50, 100)

        val effScore = (100.0 - (effRatio - 0.72) * 58.0)
            .roundToInt()
            .coerceIn(58, 100)

        val smoothScore = (98.0 - brake * 7.5 - max(0, accel - 4) * 1.5)
            .roundToInt()
            .coerceIn(60, 100)

        val enduranceScore = (62.0 + min(32.0, dist * 1.05) + if (isNight || isDawn) 6.0 else 0.0)
            .roundToInt()
            .coerceIn(60, 100)

        // Style-adaptive composite score: rewards excellence in EITHER performance OR efficiency!
        val peakStyle = max(perfScore, effScore)
        val otherStyle = min(perfScore, effScore)
        val rawScore = (peakStyle * 0.46 + smoothScore * 0.28 + enduranceScore * 0.16 + otherStyle * 0.10).roundToInt()
        val score = rawScore.coerceIn(78, 99)

        val (grade, accent) = when {
            score >= 95 -> "S+" to ZeehoRideGradeAccent.CYAN
            score >= 90 -> "S" to ZeehoRideGradeAccent.PURPLE
            score >= 85 -> "A+" to ZeehoRideGradeAccent.GREEN
            else -> "A" to ZeehoRideGradeAccent.SLATE
        }

        val packTag = packSpecLabel?.takeIf { it.isNotBlank() } ?: "大电池"
        val distText = String.format(Locale.US, "%.1f", dist)
        val spdText = String.format(Locale.US, "%.0f", maxSpd)
        val peakKwText = String.format(Locale.US, "%.1f", peakW / 1000.0)
        val whText = String.format(Locale.US, "%.1f", actualWh)
        val savePct = ((1.0 - effRatio) * 100.0).roundToInt().coerceAtLeast(1)

        val isHotRide = peakW >= 4200.0 || maxSpd >= 64.0 || accel >= 4
        val isEcoRide = rideWhPerKm != null && effRatio <= 0.88 && brake <= 1
        val isLongTour = dist >= 25.0
        val isShort = dist < 2.5

        // Mix both tones naturally across rides while keeping deterministic stability per ride ID
        val seed = (endedAtEpochMs / 60_000L + (dist * 10.0).toLong()).toInt()
        val preferHumor = isShort || (isHotRide && brake >= 3) || (seed and 1) == 1
        val defaultTone = if (preferHumor) ZeehoRideCommentTone.HUMOR else ZeehoRideCommentTone.KNIGHT

        return when {
            isShort -> ZeehoRideGrade(
                score = score,
                grade = grade,
                accent = accent,
                subTag = "短途热身",
                knightTitle = "轻装漫游者",
                knightComment = "${distText} km 轻快收工，哪怕只是下楼兜一圈，AE5i 也要保持优雅的姿态。",
                humorTitle = "散步式遛车",
                humorComment = "才骑了 ${distText} km，电机刚热身你就锁车了，${packTag} 表示连塞牙缝都不够。",
                defaultTone = defaultTone,
                perfScore = perfScore,
                effScore = effScore,
                smoothScore = smoothScore,
                enduranceScore = enduranceScore
            )
            isHotRide && isNight -> ZeehoRideGrade(
                score = score,
                grade = grade,
                accent = accent,
                subTag = "深夜性能",
                knightTitle = "暗夜猎手",
                knightComment = "${hour}:00 的空旷街道只属于你——峰值 ${peakKwText} kW 撕开夜色，极速 ${spdText} km/h，${if (brake == 0) "全程零急刹，快得极有分寸。" else "把电自骑出了电摩的血性。"}",
                humorTitle = "午夜电门狂魔",
                humorComment = "大半夜 ${hour} 点拉出 ${spdText} km/h + ${peakKwText} kW，路灯都没你闪得快，纯纯的暗夜幽灵。",
                defaultTone = ZeehoRideCommentTone.KNIGHT,
                perfScore = perfScore,
                effScore = effScore,
                smoothScore = smoothScore,
                enduranceScore = enduranceScore
            )
            isHotRide && brake >= 3 -> ZeehoRideGrade(
                score = score,
                grade = grade,
                accent = accent,
                subTag = "激进操控",
                knightTitle = "街头格斗家",
                knightComment = "${accel} 次凌厉提速搭配 ${brake} 次果断重刹，峰值 ${peakKwText} kW 爆发拉满，节奏紧凑得像在刷圈速。",
                humorTitle = "刹车片终结者",
                humorComment = "${accel} 次弹射 + ${brake} 次大力重刹，峰值 ${peakKwText} kW 毫不留情——你爽到了，刹车片正在后台申请加薪。",
                defaultTone = ZeehoRideCommentTone.HUMOR,
                perfScore = perfScore,
                effScore = effScore,
                smoothScore = smoothScore,
                enduranceScore = enduranceScore
            )
            isHotRide -> ZeehoRideGrade(
                score = score,
                grade = grade,
                accent = accent,
                subTag = "高能顺滑",
                knightTitle = "贴地飞行",
                knightComment = "峰值 ${peakKwText} kW、极速 ${spdText} km/h，${if (brake == 0) "全程零急刹——又快又稳，这才是高阶骑士的控车水准。" else "仅 ${brake} 次急刹，快慢收放游刃有余。"}",
                humorTitle = "电摩平替侠",
                humorComment = "峰值 ${peakKwText} kW 直接起飞，${if (brake == 0) "居然一次急刹都没踩，这预判水平建议直接考赛道驾照。" else "官方在电自上藏掉的电摩数据，咱自己给它拉满！"}",
                defaultTone = defaultTone,
                perfScore = perfScore,
                effScore = effScore,
                smoothScore = smoothScore,
                enduranceScore = enduranceScore
            )
            isLongTour -> ZeehoRideGrade(
                score = score,
                grade = grade,
                accent = accent,
                subTag = "长途耐力",
                knightTitle = "铁腚远征军",
                knightComment = "一口气推进 ${distText} km，电耗稳在 ${whText} Wh/km，${packTag} 的底气配上你的节奏，远方就在电门下。",
                humorTitle = "跨城续航怪兽",
                humorComment = "连跑 ${distText} km 面不改色，均耗才 ${whText} Wh/km，别人骑一半找充电桩，你还有大半块电。",
                defaultTone = defaultTone,
                perfScore = perfScore,
                effScore = effScore,
                smoothScore = smoothScore,
                enduranceScore = enduranceScore
            )
            isEcoRide -> ZeehoRideGrade(
                score = score,
                grade = grade,
                accent = accent,
                subTag = "极致控电",
                knightTitle = "黄金右手",
                knightComment = "单次电耗低至 ${whText} Wh/km（较基准省 ${savePct}%），${if (brake == 0) "全程零急刹，" else ""}丝滑如教科书般的控电艺术。",
                humorTitle = "移动省电奇迹",
                humorComment = "${whText} Wh/km 是什么概念？${packTag} 在你右手底下能当传家宝，省出来的电费够吃两顿火锅。",
                defaultTone = defaultTone,
                perfScore = perfScore,
                effScore = effScore,
                smoothScore = smoothScore,
                enduranceScore = enduranceScore
            )
            isDawn -> ZeehoRideGrade(
                score = score,
                grade = grade,
                accent = accent,
                subTag = "清晨通勤",
                knightTitle = "晨曦先驱",
                knightComment = "迎着清晨微风完成 ${distText} km，极速 ${spdText} km/h 干脆利落，城市还没全醒，你已抢占先机。",
                humorTitle = "早八破风手",
                humorComment = "清晨 ${hour} 点准时发车 ${distText} km，打工人之光！好在有 AE5i 陪你，早高峰也能骑出一点自由感。",
                defaultTone = defaultTone,
                perfScore = perfScore,
                effScore = effScore,
                smoothScore = smoothScore,
                enduranceScore = enduranceScore
            )
            else -> ZeehoRideGrade(
                score = score,
                grade = grade,
                accent = accent,
                subTag = "均衡稳健",
                knightTitle = "城市巡航官",
                knightComment = "${distText} km 节奏稳健如钟表，极速 ${spdText} km/h、电耗 ${whText} Wh/km，收放自如的都市骑行质感。",
                humorTitle = "丝滑通勤老司机",
                humorComment = "稳得一批！${distText} km 不急不躁，极速 ${spdText} km/h 刚刚好，后视镜里全是被你丝滑甩开的早晚高峰。",
                defaultTone = defaultTone,
                perfScore = perfScore,
                effScore = effScore,
                smoothScore = smoothScore,
                enduranceScore = enduranceScore
            )
        }
    }
}
