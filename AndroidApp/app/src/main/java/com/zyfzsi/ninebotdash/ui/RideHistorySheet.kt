// Copyright (c) 2026 ZEE5Dash Contributors (derived from zyfzsi/NinebotDash, GPL-3.0-only)
// SPDX-License-Identifier: GPL-3.0-only

package com.zyfzsi.ninebotdash.ui

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.zyfzsi.ninebotdash.core.telemetry.TelemetrySnapshot
import com.zyfzsi.ninebotdash.core.telemetry.ZeehoRideCommentTone
import com.zyfzsi.ninebotdash.core.telemetry.ZeehoRideGrade
import com.zyfzsi.ninebotdash.core.telemetry.ZeehoRideGradeAccent
import com.zyfzsi.ninebotdash.core.telemetry.ZeehoRideGrader
import com.zyfzsi.ninebotdash.core.telemetry.ZeehoRideRecord
import com.zyfzsi.ninebotdash.core.telemetry.ZeehoRideStats
import com.zyfzsi.ninebotdash.core.telemetry.ZeehoRideSummary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.max

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RideHistorySheet(
    records: List<ZeehoRideRecord>,
    learnedWhPerKm: Double,
    packSpecLabel: String = "",
    onDeleteRecord: (Long) -> Unit,
    onClearAll: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var confirmClearAll by remember { mutableStateOf(false) }
    var pendingDeleteId by remember { mutableStateOf<Long?>(null) }
    var expandedId by remember(records.firstOrNull()?.id) { mutableStateOf<Long?>(records.firstOrNull()?.id) }
    val totals = remember(records) { ZeehoRideStats.compute(records) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = DashColors.BgObsidian,
        dragHandle = { BottomSheetDefaults.DragHandle(color = DashColors.CardBorder) }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.86f)
                .padding(horizontal = 16.dp)
        ) {
            // Sheet Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        Icons.Default.History,
                        contentDescription = null,
                        tint = DashColors.Cyan,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        "骑行记录",
                        color = DashColors.TextPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    if (records.isNotEmpty()) {
                        Text(
                            "${records.size} 次",
                            color = DashColors.TextTertiary,
                            fontSize = 13.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
                if (records.isNotEmpty()) {
                    TextButton(onClick = { confirmClearAll = true }) {
                        Icon(
                            Icons.Default.DeleteSweep,
                            contentDescription = null,
                            tint = DashColors.Red,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text("清空", color = DashColors.Red, fontSize = 13.sp)
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            if (records.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            Icons.Default.History,
                            contentDescription = null,
                            tint = DashColors.TextTertiary,
                            modifier = Modifier.size(38.dp)
                        )
                        Text(
                            "还没有骑行记录",
                            color = DashColors.TextSecondary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            "每次骑行结束或车机关机后会自动保存至本地",
                            color = DashColors.TextTertiary,
                            fontSize = 12.sp
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 28.dp)
                ) {
                    // 1. Career Overview Hero right at the top (no duplicate pinned latest card!)
                    item(key = "totals") {
                        CumulativeTotalsCard(
                            totalDistanceKm = totals.totalDistanceKm,
                            totalDurationSec = totals.totalDurationSec,
                            rideCount = totals.rideCount,
                            bestMaxSpeedKmh = totals.bestMaxSpeedKmh,
                            bestPeakPowerWatts = totals.bestPeakPowerWatts,
                            weightedAvgWhPerKm = totals.weightedAvgWhPerKm,
                            learnedWhPerKm = learnedWhPerKm
                        )
                    }

                    // 2. Unified Ride Timeline (latest item marked "最新" & expanded by default)
                    item(key = "timeline_header") {
                        Text(
                            "骑行时间轴（点击展开战报与分享）",
                            color = DashColors.TextTertiary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(top = 6.dp, start = 4.dp)
                        )
                    }
                    itemsIndexed(items = records, key = { _, it -> it.id }) { index, rec ->
                        HistoryRideRowCard(
                            record = rec,
                            isLatest = index == 0,
                            baselineWhPerKm = learnedWhPerKm,
                            packSpecLabel = packSpecLabel,
                            expanded = expandedId == rec.id,
                            onToggleExpand = {
                                expandedId = if (expandedId == rec.id) null else rec.id
                            },
                            onDelete = { pendingDeleteId = rec.id }
                        )
                    }
                }
            }
        }
    }

    if (confirmClearAll) {
        AlertDialog(
            onDismissRequest = { confirmClearAll = false },
            containerColor = DashColors.CardSurface,
            title = { Text("清空全部骑行记录？", color = DashColors.TextPrimary) },
            text = { Text("本地保存的所有骑行历史将被永久删除，无法恢复。", color = DashColors.TextSecondary) },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmClearAll = false
                        onClearAll()
                    }
                ) {
                    Text("确认清空", color = DashColors.Red, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmClearAll = false }) {
                    Text("取消", color = DashColors.TextSecondary)
                }
            }
        )
    }

    pendingDeleteId?.let { targetId ->
        AlertDialog(
            onDismissRequest = { pendingDeleteId = null },
            containerColor = DashColors.CardSurface,
            title = { Text("删除这条骑行记录？", color = DashColors.TextPrimary) },
            text = { Text("删除后无法恢复。", color = DashColors.TextSecondary) },
            confirmButton = {
                TextButton(
                    onClick = {
                        pendingDeleteId = null
                        onDeleteRecord(targetId)
                    }
                ) {
                    Text("删除", color = DashColors.Red, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteId = null }) {
                    Text("取消", color = DashColors.TextSecondary)
                }
            }
        )
    }
}

private fun gradeAccentColor(accent: ZeehoRideGradeAccent): Color = when (accent) {
    ZeehoRideGradeAccent.CYAN -> DashColors.Cyan
    ZeehoRideGradeAccent.PURPLE -> DashColors.Purple
    ZeehoRideGradeAccent.GREEN -> DashColors.Green
    ZeehoRideGradeAccent.SLATE -> DashColors.TextSecondary
}

@Composable
internal fun RideGradeBanner(
    grade: ZeehoRideGrade,
    modifier: Modifier = Modifier,
    quoteIdxOverride: Int? = null,
    onQuoteIdxChange: ((Int) -> Unit)? = null
) {
    var localQuoteIdx by remember(grade) { mutableIntStateOf(grade.defaultQuoteIndex) }
    val quoteIdx = quoteIdxOverride ?: localQuoteIdx
    val quote = grade.quoteAt(quoteIdx)
    val accent = gradeAccentColor(grade.accent)
    val toneColor = if (quote.tone == ZeehoRideCommentTone.HUMOR) DashColors.Amber else accent
    Surface(
        color = accent.copy(alpha = 0.11f),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.38f)),
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable {
                val next = (quoteIdx + 1) % grade.quotes.size.coerceAtLeast(1)
                if (onQuoteIdxChange != null) onQuoteIdxChange(next) else localQuoteIdx = next
            }
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(accent),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        grade.grade,
                        color = Color(0xFF070A0F),
                        fontWeight = FontWeight.Black,
                        fontSize = 15.sp,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        "${grade.score}分",
                        color = Color(0xFF070A0F).copy(alpha = 0.88f),
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.5.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            quote.title,
                            color = DashColors.TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.5.sp
                        )
                        Surface(
                            color = Color.White.copy(alpha = 0.08f),
                            shape = RoundedCornerShape(999.dp)
                        ) {
                            Text(
                                "${grade.subTag} · ${quote.tone.badgeLabel}",
                                color = toneColor,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Text(
                        "爆发 ${grade.perfScore} · 控电 ${grade.effScore} · 从容 ${grade.smoothScore}",
                        color = DashColors.TextSecondary,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
                Text(
                    "换一句",
                    color = accent.copy(alpha = 0.85f),
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Text(
                "“${quote.comment}”",
                color = DashColors.TextPrimary.copy(alpha = 0.92f),
                fontSize = 12.5.sp,
                lineHeight = 18.sp
            )
        }
    }
}

@Composable
internal fun LatestRideCompactCard(
    latestRecord: ZeehoRideRecord?,
    fallbackSummary: ZeehoRideSummary?,
    totalHistoryCount: Int,
    learnedWhPerKm: Double,
    packSpecLabel: String,
    onOpenHistory: () -> Unit
) {
    val record = remember(latestRecord, fallbackSummary) {
        latestRecord ?: fallbackSummary?.let { s ->
            ZeehoRideRecord(
                id = s.endedAtEpochMs.takeIf { it > 0L } ?: System.currentTimeMillis(),
                startedAtEpochMs = (s.endedAtEpochMs - (s.durationSec * 1000.0).toLong()).coerceAtLeast(0L),
                endedAtEpochMs = s.endedAtEpochMs,
                distanceKm = s.distanceKm,
                durationSec = s.durationSec,
                avgSpeedKmh = s.avgSpeedKmh,
                maxSpeedKmh = s.maxSpeedKmh,
                peakPowerWatts = s.peakPowerWatts,
                consumedWh = s.consumedWh,
                rideWhPerKm = s.rideWhPerKm,
                endReason = "",
                endSocPercent = s.endSocPercent,
                endRangeKm = s.endRangeKm,
                hardAccelCount = s.hardAccelCount,
                hardBrakeCount = s.hardBrakeCount,
                peakAccelG = s.peakAccelG
            )
        }
    } ?: return

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val rideGrade = remember(record, learnedWhPerKm, packSpecLabel) {
        ZeehoRideGrader.evaluate(record, baselineWhPerKm = learnedWhPerKm, packSpecLabel = packSpecLabel)
    }
    var quoteIdx by remember(rideGrade) { mutableIntStateOf(rideGrade.defaultQuoteIndex) }
    var busyPoster by remember { mutableStateOf(false) }

    GroupCard {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Icon(
                        Icons.Default.Bolt,
                        contentDescription = null,
                        tint = DashColors.Cyan,
                        modifier = Modifier.size(17.dp)
                    )
                    Text(
                        "最近骑行",
                        color = DashColors.TextPrimary,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp
                    )
                    Text(
                        formatRideDateTime(record.endedAtEpochMs),
                        color = DashColors.TextTertiary,
                        fontSize = 11.5.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
                Surface(
                    color = DashColors.Cyan.copy(alpha = 0.14f),
                    shape = DashShapes.Pill,
                    border = BorderStroke(1.dp, DashColors.Cyan.copy(alpha = 0.42f)),
                    modifier = Modifier
                        .height(32.dp)
                        .clip(DashShapes.Pill)
                        .clickable(onClick = onOpenHistory)
                ) {
                    Row(
                        modifier = Modifier.padding(start = 12.dp, end = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            if (totalHistoryCount > 0) "全部记录 ($totalHistoryCount)" else "全部记录",
                            color = DashColors.Cyan,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                        Icon(
                            Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = DashColors.Cyan,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }

            RideGradeBanner(
                grade = rideGrade,
                quoteIdxOverride = quoteIdx,
                onQuoteIdxChange = { quoteIdx = it }
            )

            // Compact 1-row 4-metric glance bar (Distance · Max Speed · Peak Power · End SOC/Range)
            val socRngVal = when {
                record.endSocPercent != null && record.endRangeKm != null ->
                    "${record.endSocPercent}% · ${String.format(Locale.US, "%.0fkm", record.endRangeKm)}"
                record.endSocPercent != null -> "${record.endSocPercent}%"
                record.endRangeKm != null -> String.format(Locale.US, "%.0f km", record.endRangeKm)
                else -> "--"
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                RideMetricTile("里程", String.format(Locale.US, "%.1f km", record.distanceKm), DashColors.Cyan, Modifier.weight(1f))
                RideMetricTile("极速", String.format(Locale.US, "%.0f", record.maxSpeedKmh) + " km/h", DashColors.TextPrimary, Modifier.weight(1f))
                RideMetricTile("峰值", TelemetrySnapshot.formatPower(record.peakPowerWatts, compact = true), DashColors.Amber, Modifier.weight(1f))
                RideMetricTile("余电/续航", socRngVal, DashColors.Green, Modifier.weight(1.15f))
            }

            RidePosterActionRow(
                enabled = !busyPoster,
                onSaveGallery = {
                    busyPoster = true
                    scope.launch {
                        val res = withContext(Dispatchers.Default) {
                            val bmp = RideReportCardRenderer.renderPosterBitmap(record, rideGrade, quoteIdx, packSpecLabel)
                            try {
                                RideReportCardRenderer.saveToGallery(context, bmp, record)
                            } finally {
                                bmp.recycle()
                            }
                        }
                        busyPoster = false
                        val msg = res.fold(
                            onSuccess = { "战报图已保存到相册（Pictures/ZEE5Dash）" },
                            onFailure = { "保存失败：${it.message ?: "未知错误"}" }
                        )
                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                    }
                },
                onShare = {
                    busyPoster = true
                    scope.launch {
                        val res = withContext(Dispatchers.Default) {
                            val bmp = RideReportCardRenderer.renderPosterBitmap(record, rideGrade, quoteIdx, packSpecLabel)
                            try {
                                RideReportCardRenderer.shareCard(context, bmp, record)
                            } finally {
                                bmp.recycle()
                            }
                        }
                        busyPoster = false
                        res.onFailure {
                            Toast.makeText(context, "分享失败：${it.message ?: "未知错误"}", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            )
        }
    }
}

@Composable
private fun CumulativeTotalsCard(
    totalDistanceKm: Double,
    totalDurationSec: Double,
    rideCount: Int,
    bestMaxSpeedKmh: Double,
    bestPeakPowerWatts: Double,
    weightedAvgWhPerKm: Double?,
    learnedWhPerKm: Double
) {
    Surface(
        color = DashColors.CardSurface,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, DashColors.CardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("累计总里程 ($rideCount 次)", color = DashColors.TextTertiary, fontSize = 11.sp)
                    Text(
                        String.format(Locale.US, "%.1f km", totalDistanceKm),
                        color = DashColors.TextPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }
                Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("累计骑行时长", color = DashColors.TextTertiary, fontSize = 11.sp)
                    Text(
                        formatTotalDuration(totalDurationSec),
                        color = DashColors.TextPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = FontFamily.Monospace
                    )
                }
                Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                    Text("记忆续航基准", color = DashColors.TextTertiary, fontSize = 11.sp)
                    Text(
                        String.format(Locale.US, "%.1f Wh/km", learnedWhPerKm),
                        color = DashColors.Green,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }

            HorizontalDivider(color = DashColors.Separator, thickness = 0.8.dp)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("历史极速", color = DashColors.TextTertiary, fontSize = 11.sp)
                    Text(
                        if (bestMaxSpeedKmh > 0.0) String.format(Locale.US, "%.0f km/h", bestMaxSpeedKmh) else "--",
                        color = DashColors.Amber,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }
                Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("历史峰值功率", color = DashColors.TextTertiary, fontSize = 11.sp)
                    Text(
                        if (bestPeakPowerWatts > 0.0) TelemetrySnapshot.formatPower(bestPeakPowerWatts, compact = true) else "--",
                        color = DashColors.Amber,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = FontFamily.Monospace
                    )
                }
                Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                    Text("全量加权均耗", color = DashColors.TextTertiary, fontSize = 11.sp)
                    Text(
                        weightedAvgWhPerKm?.let { String.format(Locale.US, "%.1f Wh/km", it) } ?: "--",
                        color = DashColors.Cyan,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }
    }
}

@Composable
internal fun RidePosterActionRow(
    enabled: Boolean,
    onSaveGallery: () -> Unit,
    onShare: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        OutlinedButton(
            onClick = onSaveGallery,
            enabled = enabled,
            modifier = Modifier.weight(1f).height(38.dp),
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, DashColors.CardBorder),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = DashColors.BgObsidian,
                contentColor = DashColors.TextPrimary
            ),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp)
        ) {
            Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(15.dp))
            Spacer(Modifier.width(5.dp))
            Text("保存战报图", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        }
        OutlinedButton(
            onClick = onShare,
            enabled = enabled,
            modifier = Modifier.weight(1f).height(38.dp),
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, DashColors.Cyan.copy(alpha = 0.48f)),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = DashColors.Cyan.copy(alpha = 0.10f),
                contentColor = DashColors.Cyan
            ),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp)
        ) {
            Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(15.dp))
            Spacer(Modifier.width(5.dp))
            Text("分享战报图", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun HistoryRideRowCard(
    record: ZeehoRideRecord,
    isLatest: Boolean,
    baselineWhPerKm: Double,
    packSpecLabel: String,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
    onDelete: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val grade = remember(record, baselineWhPerKm, packSpecLabel) {
        ZeehoRideGrader.evaluate(record, baselineWhPerKm = baselineWhPerKm, packSpecLabel = packSpecLabel)
    }
    var quoteIdx by remember(grade) { mutableIntStateOf(grade.defaultQuoteIndex) }
    var busyPoster by remember { mutableStateOf(false) }
    val accent = gradeAccentColor(grade.accent)
    Surface(
        color = DashColors.CardSurface,
        shape = DashShapes.Small,
        border = BorderStroke(1.dp, if (isLatest) DashColors.Cyan.copy(alpha = 0.40f) else DashColors.CardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clip(DashShapes.Small)
            .clickable(onClick = onToggleExpand)
    ) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        if (isLatest) {
                            Surface(
                                color = DashColors.Cyan.copy(alpha = 0.18f),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    "最新",
                                    color = DashColors.Cyan,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.5.dp)
                                )
                            }
                        }
                        Surface(
                            color = accent.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(1.dp, accent.copy(alpha = 0.42f))
                        ) {
                            Text(
                                "${grade.grade} ${grade.score}",
                                color = accent,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.5.dp)
                            )
                        }
                        Text(
                            grade.defaultQuote.title,
                            color = DashColors.TextPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            formatRideDateTime(record.endedAtEpochMs),
                            color = DashColors.TextTertiary,
                            fontSize = 11.5.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    val whRate = record.rideWhPerKm?.let { String.format(Locale.US, "%.1f Wh/km", it) } ?: "--"
                    Text(
                        "${String.format(Locale.US, "%.1f km", record.distanceKm)}  ·  ${formatRideDuration(record.durationSec)}  ·  均速 ${String.format(Locale.US, "%.1f", record.avgSpeedKmh)}  ·  $whRate",
                        color = DashColors.TextSecondary,
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
                Icon(
                    if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = null,
                    tint = DashColors.TextTertiary,
                    modifier = Modifier.size(18.dp)
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier.padding(top = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    RideGradeBanner(
                        grade = grade,
                        quoteIdxOverride = quoteIdx,
                        onQuoteIdxChange = { quoteIdx = it }
                    )
                    if (isLatest && (record.endSocPercent != null || record.endRangeKm != null)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(DashShapes.Small)
                                .background(DashColors.BgObsidian)
                                .padding(horizontal = 12.dp, vertical = 9.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(7.dp)
                            ) {
                                Icon(
                                    Icons.Default.BatteryChargingFull,
                                    contentDescription = null,
                                    tint = DashColors.Green,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    "结束剩余电量 / 预估续航",
                                    color = DashColors.TextTertiary,
                                    fontSize = 11.5.sp
                                )
                            }
                            val socText = record.endSocPercent?.let { "$it%" } ?: "--"
                            val rngText = record.endRangeKm?.let { String.format(Locale.US, "约 %.0f km", it) } ?: "--"
                            Text(
                                "$socText · $rngText",
                                color = DashColors.Green,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        RideMetricTile("极速", String.format(Locale.US, "%.0f km/h", record.maxSpeedKmh), DashColors.TextPrimary, Modifier.weight(1f))
                        RideMetricTile("峰值功率", TelemetrySnapshot.formatPower(record.peakPowerWatts, compact = true), DashColors.Amber, Modifier.weight(1f))
                        RideMetricTile("消耗能量", String.format(Locale.US, "%.0f Wh", record.consumedWh), DashColors.Green, Modifier.weight(1f))
                    }
                    if (record.hardAccelCount > 0 || record.hardBrakeCount > 0 || record.peakAccelG != null) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val accelVal = if (record.peakAccelG != null) {
                                "${record.hardAccelCount} 次 · ${String.format(Locale.US, "%.2fG", record.peakAccelG)}"
                            } else {
                                "${record.hardAccelCount} 次"
                            }
                            RideMetricTile("急加速 / 推背", accelVal, DashColors.Purple, Modifier.weight(1f))
                            RideMetricTile(
                                "急刹",
                                "${record.hardBrakeCount} 次",
                                if (record.hardBrakeCount >= 3) DashColors.Red else DashColors.Green,
                                Modifier.weight(1f)
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            if (record.endReason.isNotBlank()) "归档方式：${record.endReason}" else "",
                            color = DashColors.TextTertiary,
                            fontSize = 11.5.sp
                        )
                        TextButton(onClick = onDelete, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)) {
                            Icon(Icons.Default.Delete, contentDescription = null, tint = DashColors.Red, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("删除此条", color = DashColors.Red, fontSize = 12.sp)
                        }
                    }
                    RidePosterActionRow(
                        enabled = !busyPoster,
                        onSaveGallery = {
                            busyPoster = true
                            scope.launch {
                                val res = withContext(Dispatchers.Default) {
                                    val bmp = RideReportCardRenderer.renderPosterBitmap(record, grade, quoteIdx, packSpecLabel)
                                    try {
                                        RideReportCardRenderer.saveToGallery(context, bmp, record)
                                    } finally {
                                        bmp.recycle()
                                    }
                                }
                                busyPoster = false
                                val msg = res.fold(
                                    onSuccess = { "战报图已保存到相册（Pictures/ZEE5Dash）" },
                                    onFailure = { "保存失败：${it.message ?: "未知错误"}" }
                                )
                                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                            }
                        },
                        onShare = {
                            busyPoster = true
                            scope.launch {
                                val res = withContext(Dispatchers.Default) {
                                    val bmp = RideReportCardRenderer.renderPosterBitmap(record, grade, quoteIdx, packSpecLabel)
                                    try {
                                        RideReportCardRenderer.shareCard(context, bmp, record)
                                    } finally {
                                        bmp.recycle()
                                    }
                                }
                                busyPoster = false
                                res.onFailure {
                                    Toast.makeText(context, "分享失败：${it.message ?: "未知错误"}", Toast.LENGTH_SHORT).show()
                                }
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun RideMetricTile(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(DashShapes.Small)
            .background(DashColors.BgObsidian)
            .padding(horizontal = 10.dp, vertical = 7.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(label, color = DashColors.TextTertiary, fontSize = 10.5.sp)
        Text(
            value,
            color = accent,
            fontSize = 13.5.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace
        )
    }
}

private fun formatRideDateTime(epochMs: Long): String {
    if (epochMs <= 0L) return "--"
    return SimpleDateFormat("MM-dd HH:mm", Locale.getDefault()).format(Date(epochMs))
}

private fun formatRideDuration(durationSec: Double): String {
    val total = max(0, durationSec.toInt())
    val h = total / 3600
    val m = (total % 3600) / 60
    val s = total % 60
    return if (h > 0) String.format(Locale.US, "%d:%02d:%02d", h, m, s)
    else String.format(Locale.US, "%02d:%02d", m, s)
}

private fun formatTotalDuration(durationSec: Double): String {
    val totalMin = max(0, (durationSec / 60.0).toInt())
    val h = totalMin / 60
    val m = totalMin % 60
    return when {
        h > 0 -> "${h}h ${m}m"
        totalMin > 0 -> "${m} 分钟"
        else -> "${max(0, durationSec.toInt())} 秒"
    }
}
