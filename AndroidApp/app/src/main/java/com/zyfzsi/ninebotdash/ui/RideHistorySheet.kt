// Copyright (c) 2026 ZEE5Dash Contributors (derived from zyfzsi/NinebotDash, GPL-3.0-only)
// SPDX-License-Identifier: GPL-3.0-only

package com.zyfzsi.ninebotdash.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zyfzsi.ninebotdash.core.telemetry.TelemetrySnapshot
import com.zyfzsi.ninebotdash.core.telemetry.ZeehoRideRecord
import com.zyfzsi.ninebotdash.core.telemetry.ZeehoRideStats
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.max

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RideHistorySheet(
    records: List<ZeehoRideRecord>,
    learnedWhPerKm: Double,
    onDeleteRecord: (Long) -> Unit,
    onClearAll: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var confirmClearAll by remember { mutableStateOf(false) }
    var pendingDeleteId by remember { mutableStateOf<Long?>(null) }
    var expandedId by remember { mutableStateOf<Long?>(null) }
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
                        "全部骑行记录",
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
                val pinned = records.first()
                val historyItems = records.drop(1)

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 28.dp)
                ) {
                    // 1. Pinned latest ride card (ONLY card displaying end SOC + est remaining range)
                    item(key = "pinned_${pinned.id}") {
                        PinnedLatestRideCard(
                            record = pinned,
                            onDelete = { pendingDeleteId = pinned.id }
                        )
                    }

                    // 2. Cumulative Stats Bar
                    item(key = "totals") {
                        CumulativeTotalsCard(
                            totalDistanceKm = totals.totalDistanceKm,
                            rideCount = totals.rideCount,
                            weightedAvgWhPerKm = totals.weightedAvgWhPerKm,
                            learnedWhPerKm = learnedWhPerKm
                        )
                    }

                    // 3. Historical Rides (NO remaining range shown on older items)
                    if (historyItems.isNotEmpty()) {
                        item(key = "history_header") {
                            Text(
                                "历史记录",
                                color = DashColors.TextTertiary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(top = 6.dp, start = 4.dp)
                            )
                        }
                        items(items = historyItems, key = { it.id }) { rec ->
                            HistoryRideRowCard(
                                record = rec,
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

@Composable
private fun PinnedLatestRideCard(
    record: ZeehoRideRecord,
    onDelete: () -> Unit
) {
    Surface(
        color = DashColors.CardSurface,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, DashColors.Cyan.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        color = DashColors.Cyan.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            "最近一次",
                            color = DashColors.Cyan,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Text(
                        formatRideDateTime(record.endedAtEpochMs),
                        color = DashColors.TextSecondary,
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace
                    )
                    if (record.endReason.isNotBlank()) {
                        Text(
                            "· ${record.endReason}",
                            color = DashColors.TextTertiary,
                            fontSize = 11.5.sp
                        )
                    }
                }
                IconButton(onClick = onDelete, modifier = Modifier.size(26.dp)) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = "删除记录",
                        tint = DashColors.TextTertiary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            // Prominent End SOC & Estimated Remaining Range (pinned latest ride only)
            if (record.endSocPercent != null || record.endRangeKm != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(DashShapes.Small)
                        .background(DashColors.BgObsidian)
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            Icons.Default.BatteryChargingFull,
                            contentDescription = null,
                            tint = DashColors.Green,
                            modifier = Modifier.size(18.dp)
                        )
                        Column {
                            Text("结束时剩余电量 / 预估续航", color = DashColors.TextTertiary, fontSize = 11.sp)
                            val socText = record.endSocPercent?.let { "$it%" } ?: "--"
                            val rngText = record.endRangeKm?.let { String.format(Locale.US, "约 %.0f km", it) } ?: "--"
                            Text(
                                "$socText  ·  $rngText",
                                color = DashColors.Green,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                RideMetricTile("里程", String.format(Locale.US, "%.1f km", record.distanceKm), DashColors.Cyan, Modifier.weight(1f))
                RideMetricTile("用时", formatRideDuration(record.durationSec), DashColors.TextPrimary, Modifier.weight(1f))
                RideMetricTile("均速", String.format(Locale.US, "%.1f", record.avgSpeedKmh), DashColors.TextPrimary, Modifier.weight(1f))
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                RideMetricTile("极速", String.format(Locale.US, "%.0f km/h", record.maxSpeedKmh), DashColors.TextPrimary, Modifier.weight(1f))
                RideMetricTile("峰值功率", TelemetrySnapshot.formatPower(record.peakPowerWatts, compact = true), DashColors.Amber, Modifier.weight(1f))
                val rateText = record.rideWhPerKm?.let { String.format(Locale.US, "%.1f Wh/km", it) } ?: "--"
                RideMetricTile("电耗", rateText, DashColors.Green, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun CumulativeTotalsCard(
    totalDistanceKm: Double,
    rideCount: Int,
    weightedAvgWhPerKm: Double?,
    learnedWhPerKm: Double
) {
    Surface(
        color = DashColors.CardSurface,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, DashColors.CardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 11.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("累计总里程", color = DashColors.TextTertiary, fontSize = 11.sp)
                Text(
                    String.format(Locale.US, "%.1f km", totalDistanceKm),
                    color = DashColors.TextPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("加权均耗", color = DashColors.TextTertiary, fontSize = 11.sp)
                Text(
                    weightedAvgWhPerKm?.let { String.format(Locale.US, "%.1f Wh/km", it) } ?: "--",
                    color = DashColors.Cyan,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = FontFamily.Monospace
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("记忆基准 ($rideCount 次)", color = DashColors.TextTertiary, fontSize = 11.sp)
                Text(
                    String.format(Locale.US, "%.1f Wh/km", learnedWhPerKm),
                    color = DashColors.Green,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = FontFamily.Monospace
                )
            }
        }
    }
}

@Composable
private fun HistoryRideRowCard(
    record: ZeehoRideRecord,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
    onDelete: () -> Unit
) {
    Surface(
        color = DashColors.CardSurface,
        shape = DashShapes.Small,
        border = BorderStroke(1.dp, DashColors.CardBorder),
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
                    Text(
                        formatRideDateTime(record.endedAtEpochMs),
                        color = DashColors.TextPrimary,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = FontFamily.Monospace
                    )
                    Spacer(Modifier.height(3.dp))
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
                Column(modifier = Modifier.padding(top = 10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        RideMetricTile("极速", String.format(Locale.US, "%.0f km/h", record.maxSpeedKmh), DashColors.TextPrimary, Modifier.weight(1f))
                        RideMetricTile("峰值功率", TelemetrySnapshot.formatPower(record.peakPowerWatts, compact = true), DashColors.Amber, Modifier.weight(1f))
                        RideMetricTile("消耗能量", String.format(Locale.US, "%.0f Wh", record.consumedWh), DashColors.Green, Modifier.weight(1f))
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp),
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
