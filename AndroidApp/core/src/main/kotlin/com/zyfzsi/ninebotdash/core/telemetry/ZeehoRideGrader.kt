// Copyright (c) 2026 ZEE5Dash Contributors (derived from zyfzsi/NinebotDash, GPL-3.0-only)
// SPDX-License-Identifier: GPL-3.0-only

package com.zyfzsi.ninebotdash.core.telemetry

import java.util.Calendar
import java.util.Locale
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

enum class ZeehoRideCommentTone(val badgeLabel: String) {
    KNIGHT("热血"),
    HUMOR("整活")
}

enum class ZeehoRideGradeAccent {
    CYAN,
    PURPLE,
    GREEN,
    SLATE
}

data class ZeehoRideQuote(
    val tone: ZeehoRideCommentTone,
    val title: String,
    val comment: String
)

/**
 * Computed emotional-value grade & rich tap-to-cycle dual-tone commentary for any ride
 * (zero extra disk storage; works identically on brand-new rides and legacy archived records).
 */
data class ZeehoRideGrade(
    val score: Int,
    val grade: String,
    val accent: ZeehoRideGradeAccent,
    val subTag: String,
    val quotes: List<ZeehoRideQuote>,
    val defaultQuoteIndex: Int,
    val perfScore: Int,
    val effScore: Int,
    val smoothScore: Int,
    val enduranceScore: Int
) {
    val defaultQuote: ZeehoRideQuote
        get() = quoteAt(defaultQuoteIndex)

    fun quoteAt(index: Int): ZeehoRideQuote {
        if (quotes.isEmpty()) {
            return ZeehoRideQuote(ZeehoRideCommentTone.KNIGHT, "城市巡航官", "又是一趟稳健出发。")
        }
        return quotes[index.mod(quotes.size)]
    }

    fun firstByTone(tone: ZeehoRideCommentTone): ZeehoRideQuote =
        quotes.firstOrNull { it.tone == tone } ?: defaultQuote
}

object ZeehoRideGrader {
    fun evaluate(
        summary: ZeehoRideSummary,
        packSpecLabel: String? = null
    ): ZeehoRideGrade = evaluate(
        distanceKm = summary.distanceKm,
        durationSec = summary.durationSec,
        avgSpeedKmh = summary.avgSpeedKmh,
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
        durationSec = record.durationSec,
        avgSpeedKmh = record.avgSpeedKmh,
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
        durationSec: Double = 0.0,
        avgSpeedKmh: Double = 0.0,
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
        val durMin = max(1, (durationSec / 60.0).roundToInt())
        val maxSpd = max(0.0, maxSpeedKmh)
        val avgSpd = if (avgSpeedKmh > 0.1) avgSpeedKmh else (if (durationSec > 10.0) dist / (durationSec / 3600.0) else maxSpd * 0.62)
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
        val avgSpdText = String.format(Locale.US, "%.1f", avgSpd)
        val peakKwText = String.format(Locale.US, "%.1f", peakW / 1000.0)
        val whText = String.format(Locale.US, "%.1f", actualWh)
        val savePct = ((1.0 - effRatio) * 100.0).roundToInt().coerceAtLeast(1)

        val isShort = dist < 2.5
        val isSpeedDemon = maxSpd >= 66.0 || peakW >= 4800.0
        val isStreetFighter = brake >= 3 && (maxSpd >= 52.0 || peakW >= 3400.0 || accel >= 3)
        val isHotRide = maxSpd >= 58.0 || peakW >= 4000.0 || accel >= 4
        val isLongTour = dist >= 25.0
        val isEcoRide = rideWhPerKm != null && effRatio <= 0.88 && brake <= 1
        val isCalmMaster = accel == 0 && brake == 0 && dist >= 4.0

        val (subTag, knights, humors) = when {
            isShort -> Triple(
                "短途热身",
                listOf(
                    ZeehoRideQuote(ZeehoRideCommentTone.KNIGHT, "轻装漫游者", "${distText} km 轻快收工，哪怕只是短暂出行，也要保持优雅干脆的骑行姿态。"),
                    ZeehoRideQuote(ZeehoRideCommentTone.KNIGHT, "微距穿梭", "短途亦从容，${distText} km 顺滑抵达，每一段出发都值得被认真记录。"),
                    ZeehoRideQuote(ZeehoRideCommentTone.KNIGHT, "灵动快闪", "灵巧穿梭 ${distText} km，城市微出行里最利落的一笔。")
                ),
                listOf(
                    ZeehoRideQuote(ZeehoRideCommentTone.HUMOR, "散步式遛车", "才骑了 ${distText} km，电机刚热身你就锁车了，${packTag} 表示连塞牙缝都不够。"),
                    ZeehoRideQuote(ZeehoRideCommentTone.HUMOR, "能拧把绝不走", "${distText} km 闪电战！下楼买瓶水拿个快递也要骑 AE5i，主打一个腿部节能。"),
                    ZeehoRideQuote(ZeehoRideCommentTone.HUMOR, "小区门口幽灵", "短短 ${distText} km 也要拉到 ${spdText} km/h，门口保安大爷刚抬头你已经没影了。"),
                    ZeehoRideQuote(ZeehoRideCommentTone.HUMOR, "白嫖式兜风", "${distText} km 轻装溜达，电量表几乎纹丝不动，约等于免费吹了趟风。")
                )
            )
            isSpeedDemon && isNight -> Triple(
                "深夜狂飙",
                listOf(
                    ZeehoRideQuote(ZeehoRideCommentTone.KNIGHT, "暗夜猎手", "${hour}:00 的空旷街道只属于你——峰值 ${peakKwText} kW 撕开夜色，极速 ${spdText} km/h，整条直道只剩电流低鸣。"),
                    ZeehoRideQuote(ZeehoRideCommentTone.KNIGHT, "子夜破风", "夜色与霓虹在两侧拉成光轨，${spdText} km/h 的风声里，白天的喧嚣全部清零。"),
                    ZeehoRideQuote(ZeehoRideCommentTone.KNIGHT, "暗夜电摩魂", "峰值 ${peakKwText} kW 咆哮出鞘，${if (brake == 0) "全程零急刹，快得极有分寸。" else "每一次拧把都在唤醒骨子里的电摩血性。"}")
                ),
                listOf(
                    ZeehoRideQuote(ZeehoRideCommentTone.HUMOR, "路口注目礼", "大半夜 ${hour} 点干到 ${spdText} km/h——骑这么快，改什么了，不怕交警逮啊？"),
                    ZeehoRideQuote(ZeehoRideCommentTone.HUMOR, "局里包食宿预警", "${hour}:00 拉出 ${spdText} km/h，交警夜查警灯都没你电门闪得快，再拧当心喜提拘留所单间！"),
                    ZeehoRideQuote(ZeehoRideCommentTone.HUMOR, "午夜电门狂魔", "${hour}:00 拉出 ${peakKwText} kW + ${spdText} km/h，电子眼拍完连夜问系统：“这真是电动自行车？”"),
                    ZeehoRideQuote(ZeehoRideCommentTone.HUMOR, "VIP 车位预定", "深夜 ${hour} 点飙到 ${spdText} km/h，悠着点兄弟，拘留所门口可不给你的 ${packTag} 配充电桩。"),
                    ZeehoRideQuote(ZeehoRideCommentTone.HUMOR, "纯电夜幽灵", "别人深夜 emo，你深夜拧把——${spdText} km/h 治好了所有精神内耗，顺便把新国标甩出了八条街。")
                )
            )
            isSpeedDemon -> Triple(
                "极限性能",
                listOf(
                    ZeehoRideQuote(ZeehoRideCommentTone.KNIGHT, "贴地飞行", "峰值 ${peakKwText} kW 咆哮出鞘，${spdText} km/h 的破风瞬间，把纯电机械美学释放得淋漓尽致。"),
                    ZeehoRideQuote(ZeehoRideCommentTone.KNIGHT, "电门风暴", "将 AE5i 推进至 ${spdText} km/h 且收放自如，${if (brake == 0) "零急刹的从容比速度本身更帅。" else "力量与控车节奏双双在线。"}"),
                    ZeehoRideQuote(ZeehoRideCommentTone.KNIGHT, "直道主宰", "峰值 ${peakKwText} kW、均速 ${avgSpdText} km/h，风阻与电流博弈的每一秒都令人上头。")
                ),
                listOf(
                    ZeehoRideQuote(ZeehoRideCommentTone.HUMOR, "查改警告", "极速都飙到 ${spdText} km/h 了——骑这么快，改什么了，不怕交警逮啊？"),
                    ZeehoRideQuote(ZeehoRideCommentTone.HUMOR, "拘留体验券", "拉到 ${spdText} km/h 还不松手！新国标限速 25，再猛拧就要喜提“银手镯 + 拘留所七日游”了。"),
                    ZeehoRideQuote(ZeehoRideCommentTone.HUMOR, "交警灵魂拷问", "${spdText} km/h 的 AE5i：交警拦下来第一句不是查牌照，是问“兄弟你这控和电池哪家改的？”"),
                    ZeehoRideQuote(ZeehoRideCommentTone.HUMOR, "测速仪罢工", "非机动车道里的 ${peakKwText} kW 猛兽！旁边 25 km/h 的大哥以为自己静止了，交警以为测速仪坏了。"),
                    ZeehoRideQuote(ZeehoRideCommentTone.HUMOR, "控制器喊停", "速牛控制器正在冒热汗：“老板，咱车架上写的是电动自行车，进拘留所了我可替你顶不了罪！”"),
                    ZeehoRideQuote(ZeehoRideCommentTone.HUMOR, "后视镜消失术", "峰值 ${peakKwText} kW 一脚电门拉到 ${spdText} km/h，红绿灯起步三秒，后视镜里的网约车司机还在怀疑人生。")
                )
            )
            isStreetFighter -> Triple(
                "激进操控",
                listOf(
                    ZeehoRideQuote(ZeehoRideCommentTone.KNIGHT, "街头格斗家", "${accel} 次果断提速衔接 ${brake} 次精准重刹，峰值 ${peakKwText} kW 爆发利落，节奏紧凑如赛道刷圈。"),
                    ZeehoRideQuote(ZeehoRideCommentTone.KNIGHT, "硬核节奏控", "复杂路况里的硬核走线：${peakKwText} kW 给足超车底气，${brake} 次重刹守住安全边界。"),
                    ZeehoRideQuote(ZeehoRideCommentTone.KNIGHT, "都市攻弯手", "高频加减速下依然稳住 ${avgSpdText} km/h 均速，每一次进退都带着清晰的控车决断。")
                ),
                listOf(
                    ZeehoRideQuote(ZeehoRideCommentTone.HUMOR, "刹车片终结者", "${accel} 次弹射 + ${brake} 次大力重刹——骑这么猛，交警还没追上，刹车片先在后台报警了！"),
                    ZeehoRideQuote(ZeehoRideCommentTone.HUMOR, "喝茶邀请函", "峰值 ${peakKwText} kW 见缝插针、${brake} 次重刹点头，再演下去交警要发“局里喝茶 + 拘留体验卡”了。"),
                    ZeehoRideQuote(ZeehoRideCommentTone.HUMOR, "金卡纳大师", "一会儿 ${spdText} km/h 贴地飞，一会儿重刹点头，晚高峰的缝隙全被你玩成了金卡纳绕桩。"),
                    ZeehoRideQuote(ZeehoRideCommentTone.HUMOR, "轮胎压力山大", "峰值 ${peakKwText} kW 说拧就拧，${brake} 次重刹说停就停，米其林轮胎都要给你颁个劳模奖。")
                )
            )
            isHotRide -> Triple(
                "高能顺滑",
                listOf(
                    ZeehoRideQuote(ZeehoRideCommentTone.KNIGHT, "疾风行者", "峰值 ${peakKwText} kW、极速 ${spdText} km/h，${if (brake == 0) "全程零急刹——又快又稳，这才是高阶骑士的松弛感。" else "仅 ${brake} 次急刹，快慢收放游刃有余。"}"),
                    ZeehoRideQuote(ZeehoRideCommentTone.KNIGHT, "流线掌控", "提前读懂每一个路口节奏，不靠急刹救场，用 ${spdText} km/h 划出整洁流畅的走线。"),
                    ZeehoRideQuote(ZeehoRideCommentTone.KNIGHT, "收放自如", "力量与克制并存：${peakKwText} kW 随时待命，却只在该爆发的那一秒干净倾泻。")
                ),
                listOf(
                    ZeehoRideQuote(ZeehoRideCommentTone.HUMOR, "低调狠角色", "骑到 ${spdText} km/h 还这么丝滑，改什么了？交警叔叔正拿着小本本在下一个路口等你交代。"),
                    ZeehoRideQuote(ZeehoRideCommentTone.HUMOR, "拘留所无桩警告", "极速 ${spdText} km/h 绝尘而去——悠着点兄弟，拘留所里可没充电桩给你的 ${packTag} 补电！"),
                    ZeehoRideQuote(ZeehoRideCommentTone.HUMOR, "电子眼重点关注", "峰值 ${peakKwText} kW 悄无声息拉到 ${spdText} km/h，虽然零急刹，但路边电子眼已经把你记进小黑本了。"),
                    ZeehoRideQuote(ZeehoRideCommentTone.HUMOR, "电自里的猛兽", "官方在电自上藏掉的电摩数据，咱拿 ${peakKwText} kW 自己给它拉满，还顺带拿了个稳如老狗奖。")
                )
            )
            isLongTour -> Triple(
                "长途耐力",
                listOf(
                    ZeehoRideQuote(ZeehoRideCommentTone.KNIGHT, "铁腚远征军", "单程推进 ${distText} km，电耗稳在 ${whText} Wh/km——${packTag} 的底气配上你的节奏，远方就在电门下。"),
                    ZeehoRideQuote(ZeehoRideCommentTone.KNIGHT, "长距巡航家", "${durMin} 分钟持续巡航 ${distText} km，人与车在长距离里磨合出最舒服的默契，风景都在风里。"),
                    ZeehoRideQuote(ZeehoRideCommentTone.KNIGHT, "耐力勋章", "跨越 ${distText} km、均速 ${avgSpdText} km/h，电量与节奏双双在线，这才是两轮自由的完全体。")
                ),
                listOf(
                    ZeehoRideQuote(ZeehoRideCommentTone.HUMOR, "跨城续航怪兽", "连跑 ${distText} km 面不改色，均耗才 ${whText} Wh/km——别人半路找充电桩，你连表显都没掉几格。"),
                    ZeehoRideQuote(ZeehoRideCommentTone.HUMOR, "大电池凡尔赛", "${packTag} 车主专属凡尔赛：一口气干完 ${distText} km 回家，居然根本懒得插充电器。"),
                    ZeehoRideQuote(ZeehoRideCommentTone.HUMOR, "电自摩旅选手", "骑行 ${durMin} 分钟推进 ${distText} km，导航都快把你当成跨城摩旅车队了。"),
                    ZeehoRideQuote(ZeehoRideCommentTone.HUMOR, "铁腚认证", "${distText} km 铁腚挑战达成！${packTag} 微微一笑：“就这？咱还能再绕城跑两圈。”")
                )
            )
            isEcoRide -> Triple(
                "极致控电",
                listOf(
                    ZeehoRideQuote(ZeehoRideCommentTone.KNIGHT, "黄金右手", "单次电耗低至 ${whText} Wh/km（较基准省 ${savePct}%），${if (brake == 0) "全程零急刹，" else ""}每一瓦时都被转化为干净推进。"),
                    ZeehoRideQuote(ZeehoRideCommentTone.KNIGHT, "效率美学", "以柔克刚的控车哲学：${distText} km 全程顺滑流畅，把控电艺术写进每一次转把。"),
                    ZeehoRideQuote(ZeehoRideCommentTone.KNIGHT, "电池知音", "精准拿捏加速与滑行边界，${whText} Wh/km 的成绩单，是给电池最好的温柔。")
                ),
                listOf(
                    ZeehoRideQuote(ZeehoRideCommentTone.HUMOR, "移动省电奇迹", "${whText} Wh/km 是什么神仙右手？${packTag} 在你手里能当传家宝，省下的电费够吃两顿火锅。"),
                    ZeehoRideQuote(ZeehoRideCommentTone.HUMOR, "复利回收大师", "较基准硬生生省了 ${savePct}% 电耗，动能回收都被你玩出复利了，电池厂想请你当代言人。"),
                    ZeehoRideQuote(ZeehoRideCommentTone.HUMOR, "电门小提琴手", "别人拧电门像在榨汁，你拧电门像在拉小提琴——${whText} Wh/km，电表都不忍心走字。"),
                    ZeehoRideQuote(ZeehoRideCommentTone.HUMOR, "物理外挂疑云", "低至 ${whText} Wh/km 跑完 ${distText} km，实名怀疑你这一路是不是都在顺风下坡滑行。")
                )
            )
            isNight -> Triple(
                "夜色巡航",
                listOf(
                    ZeehoRideQuote(ZeehoRideCommentTone.KNIGHT, "夜色独行者", "${hour}:00 的城市沉入寂静，${distText} km 夜骑巡航，只有仪表微光与清凉晚风作伴。"),
                    ZeehoRideQuote(ZeehoRideCommentTone.KNIGHT, "霓虹漫游", "深夜骑行是成年人最高级的重启键，${distText} km，把一整天的疲惫留在夜风里。"),
                    ZeehoRideQuote(ZeehoRideCommentTone.KNIGHT, "星夜骑士", "${hour}:00 从容收车，均速 ${avgSpdText} km/h，安静而笃定地穿过整座城市的灯火。")
                ),
                listOf(
                    ZeehoRideQuote(ZeehoRideCommentTone.HUMOR, "深夜遛风人", "都 ${hour} 点了还在外面跑 ${distText} km——是晚风太舒服，还是刚换的新主题没看够？"),
                    ZeehoRideQuote(ZeehoRideCommentTone.HUMOR, "夜宵专车", "${hour}:00 准时出动 ${distText} km，说吧，这趟是不是为了巷子口那碗热气腾腾的夜宵？"),
                    ZeehoRideQuote(ZeehoRideCommentTone.HUMOR, "马路VIP包场", "深夜 ${hour} 点享受到 VIP 包场路权，${distText} km 丝滑到家，明天精神状态稳了。")
                )
            )
            isDawn -> Triple(
                "清晨通勤",
                listOf(
                    ZeehoRideQuote(ZeehoRideCommentTone.KNIGHT, "晨曦先驱", "迎着清晨微光完成 ${distText} km，极速 ${spdText} km/h 干脆利落，先人一步唤醒城市。"),
                    ZeehoRideQuote(ZeehoRideCommentTone.KNIGHT, "破晓出发", "${hour}:00 的清爽晨风配上一台安静有力的 AE5i，是一天最提神的开场白。"),
                    ZeehoRideQuote(ZeehoRideCommentTone.KNIGHT, "早起勋章", "早起骑士的专属节奏：${distText} km 干净利落，把清晨的从容握在手心。")
                ),
                listOf(
                    ZeehoRideQuote(ZeehoRideCommentTone.HUMOR, "早八破风手", "清晨 ${hour} 点准时发车 ${distText} km，打工人之光！好在有 AE5i，早高峰也能偷来一点自由。"),
                    ZeehoRideQuote(ZeehoRideCommentTone.HUMOR, "美式平替", "${hour} 点的晨风吹在脸上，${spdText} km/h 一拧把直接吹散起床气，比冰美式还管用。"),
                    ZeehoRideQuote(ZeehoRideCommentTone.HUMOR, "抢跑冠军", "整座城市还在赖床，你已经丝滑骑完 ${distText} km，今天 KPI 先赢一半。")
                )
            )
            isCalmMaster -> Triple(
                "防御性老司机",
                listOf(
                    ZeehoRideQuote(ZeehoRideCommentTone.KNIGHT, "丝滑巡航官", "${distText} km 零急加、零急刹，以顶级预判化解每一次路况变化，这是真正成熟骑士的境界。"),
                    ZeehoRideQuote(ZeehoRideCommentTone.KNIGHT, "行云流水", "均速 ${avgSpdText} km/h 稳健推进，收放之间零突兀加减速，把通勤骑成一段松弛的冥想。"),
                    ZeehoRideQuote(ZeehoRideCommentTone.KNIGHT, "从容之境", "不疾不徐走完 ${distText} km，电耗 ${whText} Wh/km，情绪与车速同样稳健。")
                ),
                listOf(
                    ZeehoRideQuote(ZeehoRideCommentTone.HUMOR, "车把冰美式", "0 急加速 · 0 急刹跑完 ${distText} km，车把上放杯满的冰美式估计一滴都不会洒。"),
                    ZeehoRideQuote(ZeehoRideCommentTone.HUMOR, "情绪稳定天花板", "全程 ${distText} km 急刹挂零——这心态稳定程度，领先早晚高峰路怒症人群一百年。"),
                    ZeehoRideQuote(ZeehoRideCommentTone.HUMOR, "佛系领跑员", "稳得一批！${distText} km 不争不抢，后视镜里全是急吼吼却被下一个红灯拦住的选手。")
                )
            )
            else -> Triple(
                "均衡稳健",
                listOf(
                    ZeehoRideQuote(ZeehoRideCommentTone.KNIGHT, "城市巡航官", "${distText} km 节奏稳健如钟表，极速 ${spdText} km/h、电耗 ${whText} Wh/km，收放自如的都市骑行质感。"),
                    ZeehoRideQuote(ZeehoRideCommentTone.KNIGHT, "光影穿梭", "在车流与光影之间完成 ${distText} km 巡航，快慢有度，松弛而笃定。"),
                    ZeehoRideQuote(ZeehoRideCommentTone.KNIGHT, "日常仪式感", "稳健推进 ${distText} km，均速 ${avgSpdText} km/h，日常通勤也能骑出机械与风的仪式感。")
                ),
                listOf(
                    ZeehoRideQuote(ZeehoRideCommentTone.HUMOR, "四轮羡慕对象", "${distText} km 丝滑落地，极速 ${spdText} km/h 恰到好处——堵车？那是四轮才需要思考的哲学问题。"),
                    ZeehoRideQuote(ZeehoRideCommentTone.HUMOR, "丝滑老司机", "均速 ${avgSpdText} km/h、电耗 ${whText} Wh/km，不卷极速不卷省电，主打一个舒服自在。"),
                    ZeehoRideQuote(ZeehoRideCommentTone.HUMOR, "甩开烦恼专列", "${distText} km 城市穿梭完毕，极速 ${spdText} km/h 刚刚好把所有烦心事甩在红绿灯后面。"),
                    ZeehoRideQuote(ZeehoRideCommentTone.HUMOR, "早到常客", "这趟 ${distText} km 骑得四平八稳，连高德地图都要感慨一句“又比预计早到几分钟”。")
                )
            )
        }

        // Interleave Knight & Humor quotes so every tap alternates tone smoothly with zero repeats
        val interleaved = ArrayList<ZeehoRideQuote>(knights.size + humors.size)
        val maxLen = max(knights.size, humors.size)
        for (i in 0 until maxLen) {
            if (i < knights.size) interleaved.add(knights[i])
            if (i < humors.size) interleaved.add(humors[i])
        }
        val seed = abs(((endedAtEpochMs / 60_000L) * 31L + (dist * 10.0).toLong() + maxSpd.toLong()).toInt())
        val defaultIdx = if (interleaved.isNotEmpty()) seed % interleaved.size else 0

        return ZeehoRideGrade(
            score = score,
            grade = grade,
            accent = accent,
            subTag = subTag,
            quotes = interleaved,
            defaultQuoteIndex = defaultIdx,
            perfScore = perfScore,
            effScore = effScore,
            smoothScore = smoothScore,
            enduranceScore = enduranceScore
        )
    }
}
