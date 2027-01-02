// Copyright (c) 2026 Fancy (zyfzsi) <https://github.com/zyfzsi/NinebotDash>
// Modified on 2026-12-24 for AE5iDash (unofficial ZEEHO AE5i derivative, GPL-3.0-only).
// SPDX-License-Identifier: GPL-3.0-only
// Licensed under the GNU General Public License v3.0 with additional terms under Section 7 (see NOTICE).

package com.zyfzsi.ninebotdash.ui

import android.content.Intent
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BatteryAlert
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.BatterySaver
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.CropFree
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.PhonelinkLock
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zyfzsi.ninebotdash.core.stream.NinebotDashboardModel
import com.zyfzsi.ninebotdash.core.telemetry.DashboardBrand
import com.zyfzsi.ninebotdash.core.telemetry.NitroBoostConfig
import com.zyfzsi.ninebotdash.core.telemetry.NitroColorPreset
import com.zyfzsi.ninebotdash.core.telemetry.NitroSensitivity
import com.zyfzsi.ninebotdash.core.telemetry.NitroTriggerMode
import com.zyfzsi.ninebotdash.core.telemetry.ZeehoPowertrainAlertConfig
import com.zyfzsi.ninebotdash.core.whatsnew.WhatsNewCatalog
import com.zyfzsi.ninebotdash.service.DashboardUiState
import java.util.Locale
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsSheet(
    state: DashboardUiState,
    onDismiss: () -> Unit,
    onOpenBleSettings: () -> Unit,
    onOpenControllerSettings: () -> Unit,
    onOpenBatterySettings: () -> Unit,
    onOpenWallpaperSettings: () -> Unit,
    onManualTargetIpChange: (String) -> Unit,
    onDashboardModelChange: (NinebotDashboardModel) -> Unit,
    onTargetFpsChange: (Int) -> Unit,
    onKeepAliveChange: (Boolean) -> Unit,
    onPowerSavingChange: (Boolean) -> Unit,
    onAntiPreemptChange: (Boolean) -> Unit,
    onAutoCastOnP2pChange: (Boolean) -> Unit,
    onAutoWakeOnPowerChange: (Boolean) -> Unit,
    onControllerWakeAssistChange: (Boolean) -> Unit = {},
    onBindCompanionDevice: () -> Unit = {},
    onUnbindCompanionDevice: () -> Unit = {},
    onUpdatePowertrainAlertConfig: (ZeehoPowertrainAlertConfig) -> Unit,
    onResetLearnedConsumption: () -> Unit,
    onImuFusionChange: (Boolean) -> Unit,
    onGpsLagChange: (Double) -> Unit,
    onMaxScaleChange: (Double) -> Unit,
    onPreferBleChange: (Boolean) -> Unit,
    onKeepoutGuidesChange: (Boolean) -> Unit,
    onNitroEnabledChange: (Boolean) -> Unit,
    onNitroCinematicBlurChange: (Boolean) -> Unit,
    onNitroModeChange: (NitroTriggerMode) -> Unit,
    onNitroSensitivityChange: (NitroSensitivity) -> Unit,
    onNitroCooldownChange: (Boolean) -> Unit,
    onNitroColorChange: (NitroColorPreset) -> Unit,
    onNitroStrobeDelayChange: (Double) -> Unit,
    onToggleHttpPreview: (Boolean) -> Unit,
    onCopyHttpPreviewUrl: () -> Unit,
    onOpenHttpPreviewLocal: () -> Unit,
    onHttpPortChange: (Int) -> Unit,
    onRestartHttp: () -> Unit,
    onRequestBackgroundLocation: () -> Unit,
    onOpenBatteryOptimization: () -> Unit,
    onCheckForUpdates: () -> Unit,
    onDownloadAndInstallUpdate: () -> Unit = {},
    onOpenReleasesPage: () -> Unit,
    onOpenUpstreamRepo: () -> Unit = {},
    onShowWhatsNew: () -> Unit,
    onShowWelcomeNotice: () -> Unit,
    onExportBackupJson: () -> String = { "" },
    onImportBackupJson: (String) -> Result<com.zyfzsi.ninebotdash.storage.LocalBackupManager.RestoreSummary> = {
        Result.failure(UnsupportedOperationException())
    }
) {
    val context = LocalContext.current
    val exportBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        runCatching {
            val payload = onExportBackupJson()
            context.contentResolver.openOutputStream(uri)?.use { out ->
                out.write(payload.toByteArray(Charsets.UTF_8))
                out.flush()
            } ?: error("无法写入目标文件")
        }.onSuccess {
            Toast.makeText(context, "本地备份已导出保存", Toast.LENGTH_SHORT).show()
        }.onFailure { err ->
            Toast.makeText(context, "导出失败：${err.message ?: "未知错误"}", Toast.LENGTH_SHORT).show()
        }
    }
    val importBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        runCatching {
            val text = context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
                ?: error("无法读取备份文件")
            onImportBackupJson(text).getOrThrow()
        }.onSuccess { summary ->
            Toast.makeText(
                context,
                "已恢复 ${summary.restoredPrefEntries} 项配置，合并 ${summary.mergedRideRecords} 条骑行记录（共 ${summary.totalRideRecords} 条）",
                Toast.LENGTH_LONG
            ).show()
        }.onFailure { err ->
            Toast.makeText(context, "恢复失败：${err.message ?: "格式错误"}", Toast.LENGTH_LONG).show()
        }
    }
    var ipDraft by remember(state.manualTargetIp) { mutableStateOf(state.manualTargetIp) }
    var portDraft by remember(state.httpPort) { mutableStateOf(state.httpPort.toString()) }
    var showDashboardModelPicker by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val isZeeho = state.dashboardModel.brand == DashboardBrand.ZEEHO

    if (showDashboardModelPicker) {
        DashboardModelPickerDialog(
            selected = state.dashboardModel,
            onSelect = { model ->
                showDashboardModelPicker = false
                onDashboardModelChange(model)
            },
            onDismiss = { showDashboardModelPicker = false }
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = DashColors.BgObsidian
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                "设置",
                color = DashColors.TextPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                modifier = Modifier.padding(start = 4.dp, bottom = 4.dp)
            )

            // ── Feature hubs ────────────────────────────────────────────────
            SectionHeader("功能")
            GroupCard {
                ListRow(
                    title = "电量与电压",
                    subtitle = if (state.bleState.isConnected &&
                        state.resolvedBattery.sourceKind == com.zyfzsi.ninebotdash.core.battery.BatterySourceKind.NONE
                    ) {
                        "已连车辆蓝牙，等待电量/电压回传…"
                    } else {
                        state.resolvedBattery.summaryText
                    },
                    icon = Icons.Default.BatteryChargingFull,
                    iconTint = DashColors.Green,
                    onClick = onOpenBatterySettings
                )
                if (!isZeeho) {
                    RowDivider()
                    ListRow(
                        title = "ZEEHO车辆蓝牙",
                        subtitle = if (state.hasValidBleCredentials) "已保存凭证，${state.bleState.statusText}" else "按车上 P 键配对，或导入已有凭证",
                        icon = Icons.Default.Bluetooth,
                        iconTint = DashColors.Blue,
                        onClick = onOpenBleSettings
                    )
                }
                RowDivider()
                ListRow(
                    title = "外接控制器",
                    subtitle = if (state.externalControllerConfig.enabled) {
                        "${state.externalControllerConfig.kind.displayName}，${state.controllerState.statusText}"
                    } else if (isZeeho) {
                        "未启用"
                    } else {
                        "未启用（可与ZEEHO蓝牙同时连接）"
                    },
                    icon = Icons.Default.Memory,
                    iconTint = DashColors.Purple,
                    onClick = onOpenControllerSettings
                )
            }

            // ── Dashboard & streaming ───────────────────────────────────────
            SectionHeader("ZEEHO AE5i 仪表与投屏")
            GroupCard {
                LabeledBlock(
                    label = "投屏分辨率模式",
                    hint = when (state.dashboardModel) {
                        NinebotDashboardModel.ZEEHO_SIX_TWO_FULL ->
                            "当前全屏模式：PXC 握手申报与 H.264 编码均按 1024×600 输出，所有适配主题自动展开全屏视野"
                        else ->
                            "当前标准模式：PXC 握手申报与 H.264 编码均按 1024×480 输出（兼容原厂顶/底栏窗口）"
                    }
                ) {
                    ChipRow(
                        options = listOf(
                            NinebotDashboardModel.ZEEHO_SIX_TWO_INCH to "标准 1024×480",
                            NinebotDashboardModel.ZEEHO_SIX_TWO_FULL to "全屏 1024×600"
                        ),
                        selected = if (state.dashboardModel == NinebotDashboardModel.ZEEHO_SIX_TWO_FULL) {
                            NinebotDashboardModel.ZEEHO_SIX_TWO_FULL
                        } else {
                            NinebotDashboardModel.ZEEHO_SIX_TWO_INCH
                        },
                        onSelect = onDashboardModelChange
                    )
                }
                RowDivider(startInset = 16.dp)
                LabeledBlock(
                    label = if (isZeeho) "ZEEHO仪表地址" else "热点模式仪表地址",
                    hint = if (isZeeho) {
                        "默认 ${state.dashboardModel.defaultIp}，连上ZEEHO Wi-Fi 或直连后支持自动查找，一般无需修改"
                    } else {
                        "默认 ${state.dashboardModel.defaultIp}，一般无需修改"
                    }
                ) {
                    OutlinedTextField(
                        value = ipDraft,
                        onValueChange = {
                            ipDraft = it
                            onManualTargetIpChange(it)
                        },
                        singleLine = true,
                        textStyle = androidx.compose.ui.text.TextStyle(fontFamily = FontFamily.Monospace, fontSize = 15.sp, color = DashColors.TextPrimary),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        shape = DashShapes.Small,
                        colors = dashTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                RowDivider(startInset = 16.dp)
                LabeledBlock(
                    label = "画面帧率",
                    hint = when (state.dashboardModel) {
                        NinebotDashboardModel.FOUR_THREE_INCH -> "4.3 寸仪表最高自动限制为 10 FPS"
                        NinebotDashboardModel.SEVEN_INCH -> "7 寸仪表最高自动限制为 25 FPS"
                        NinebotDashboardModel.FIVE_INCH -> "推荐 15 FPS，延迟最低"
                        NinebotDashboardModel.ZEEHO_SIX_TWO_INCH -> "AE5i 6.2 寸 (1024×480) 默认推荐 30 FPS；可按需切换 60 FPS 高帧率"
                        NinebotDashboardModel.ZEEHO_SIX_TWO_FULL -> "AE5i 全屏 (1024×600) 默认推荐 30 FPS（码率自动按 1.25× 提升）；支持 60 FPS"
                        NinebotDashboardModel.ZEEHO_AE3_FIVE_INCH -> "ZEEHO AE3 支持最高 60 FPS（推荐 30 FPS，1600×770 原生渲染）"
                    }
                ) {
                    ChipRow(
                        options = state.dashboardModel.availableFpsOptions.map { it to "$it" },
                        selected = state.targetFps,
                        onSelect = onTargetFpsChange
                    )
                    if (isZeeho) {
                        if (state.targetFps >= 60) {
                            InlineWarning("已切至 60 FPS 高帧率模式，实际流畅度取决于仪表拉帧上限与 Wi-Fi 稳定性；日常推荐 30 FPS。")
                        }
                    } else if (state.targetFps > 15) {
                        InlineWarning("高于 15 FPS 会明显增加仪表画面与车速显示延迟，建议切回 15。")
                    }
                }
                RowDivider(startInset = 16.dp)
                SwitchRow(
                    title = "锁屏后台保活",
                    subtitle = "息屏装兜骑行时保持仪表画面不断连",
                    icon = Icons.Default.PhonelinkLock,
                    iconTint = DashColors.Cyan,
                    checked = state.keepAliveEnabled,
                    onCheckedChange = onKeepAliveChange
                )
                RowDivider()
                SwitchRow(
                    title = "省电模式",
                    subtitle = "无心跳回应时自动暂停渲染与 H.264 编码，未推流退后台蓝牙自动降频待机（推荐开启）",
                    icon = Icons.Default.BatterySaver,
                    iconTint = DashColors.Green,
                    accent = DashColors.Green,
                    checked = state.powerSavingEnabled,
                    onCheckedChange = onPowerSavingChange
                )
                if (isZeeho || state.hasEverConnectedBle) {
                    RowDivider()
                    SwitchRow(
                        title = "自动连接车辆并投屏",
                        subtitle = if (isZeeho) {
                            "连上 AE5i 车机（Wi-Fi Direct 或车机热点）后立即自动开始投屏，断开车机自动停止并结算行程"
                        } else {
                            "仪表直连模式下，打开 App 自动重连上次仪表并投屏（手动停止后暂停自动触发）"
                        },
                        icon = Icons.Default.PlayCircle,
                        iconTint = DashColors.Green,
                        accent = DashColors.Green,
                        checked = state.autoConnectAndCastOnP2p,
                        onCheckedChange = onAutoCastOnP2pChange
                    )
                    if (isZeeho) {
                        RowDivider()
                        SwitchRow(
                            title = "上电自动唤醒投屏（完全体无感待机）",
                            subtitle = "芯片托管蓝牙扫描 + 车机经典蓝牙秒连 + 编码器并行预热 + P2P/热点双路兜底，断开即停投结算",
                            icon = Icons.Default.PhonelinkLock,
                            iconTint = DashColors.Cyan,
                            checked = state.autoWakeOnPowerEnabled,
                            onCheckedChange = onAutoWakeOnPowerChange
                        )
                        AnimatedVisibility(
                            visible = state.autoWakeOnPowerEnabled,
                            enter = expandVertically() + fadeIn(),
                            exit = shrinkVertically() + fadeOut()
                        ) {
                            Column {
                                if (state.isCompanionSupported) {
                                    RowDivider(startInset = 16.dp)
                                    val bound = !state.companionBoundSummary.isNullOrBlank()
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                if (bound) onUnbindCompanionDevice() else onBindCompanionDevice()
                                            }
                                            .padding(horizontal = 16.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (bound) Icons.Default.Shield else Icons.Default.Bluetooth,
                                            contentDescription = null,
                                            tint = if (bound) DashColors.Green else DashColors.Cyan,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = if (bound) "车机伴侣设备特权（已激活）" else "绑定车机伴侣特权（免开 App 自启）",
                                                color = DashColors.TextPrimary,
                                                fontSize = 13.5.sp,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                            Text(
                                                text = if (bound) {
                                                    "${state.companionBoundSummary} · 清后台/重启无需常驻通知也能自启（点此解绑）"
                                                } else {
                                                    "向系统登记 AE5i 伴侣设备，获 ColorOS/Android 后台直启豁免权（清后台/重启照样上车秒投）"
                                                },
                                                color = DashColors.TextSecondary,
                                                fontSize = 11.5.sp,
                                                lineHeight = 16.sp
                                            )
                                        }
                                        val pillColor = if (bound) DashColors.Green else DashColors.Cyan
                                        Surface(
                                            color = pillColor.copy(alpha = 0.16f),
                                            shape = RoundedCornerShape(999.dp)
                                        ) {
                                            Text(
                                                text = if (bound) "已激活" else "去绑定",
                                                color = pillColor,
                                                fontSize = 11.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                }
                                RowDivider(startInset = 16.dp)
                                SwitchRow(
                                    title = "控制器辅助唤醒（补充信号）",
                                    subtitle = "默认关闭（常电控制器请勿开启）；仅当控制器随电门通断时开启，作为车机信号的补充唤醒源",
                                    icon = Icons.Default.Memory,
                                    iconTint = DashColors.Purple,
                                    accent = DashColors.Cyan,
                                    checked = state.controllerWakeAssistEnabled,
                                    onCheckedChange = onControllerWakeAssistChange
                                )
                            }
                        }
                    }
                }
                if (!isZeeho) {
                    RowDivider()
                    SwitchRow(
                        title = "防官方投屏抢屏",
                        subtitle = "停车时保持画面持续刷新，避免后台「ZEEHO 官方 App」抢回画面",
                        icon = Icons.Default.Shield,
                        iconTint = DashColors.Amber,
                        checked = state.antiPreemptKeepalive,
                        onCheckedChange = onAntiPreemptChange
                    )
                }
                RowDivider()
                val isXiaomiRom = Build.MANUFACTURER.equals("Xiaomi", ignoreCase = true) ||
                    Build.BRAND.equals("Redmi", ignoreCase = true) ||
                    Build.BRAND.equals("POCO", ignoreCase = true)
                ListRow(
                    title = "关闭电池优化",
                    subtitle = if (state.ignoringBatteryOptimizations) {
                        if (isXiaomiRom) {
                            "已开免电池优化；小米/澎湃OS建议点此确认「省电策略」已选「无限制」"
                        } else {
                            "已设为后台「无限制」，防止锁屏装兜骑行时画面被冻结"
                        }
                    } else {
                        "当前受系统后台省电限制，锁屏骑行易被冻结卡住，点此设为「无限制」"
                    },
                    icon = Icons.Default.BatteryAlert,
                    iconTint = if (state.ignoringBatteryOptimizations) DashColors.Green else DashColors.Amber,
                    onClick = onOpenBatteryOptimization,
                    showChevron = false
                ) {
                    Text(
                        text = if (state.ignoringBatteryOptimizations) "已无限制" else "去开启",
                        color = if (state.ignoringBatteryOptimizations) DashColors.Green else DashColors.Amber,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            // ── Data source & gauge ─────────────────────────────────────────
            SectionHeader("表盘与特效")
            GroupCard {
                LabeledBlock(
                    label = "速度表满刻度（km/h）",
                    hint = if (state.maxScaleKmh == 25.0) "25 档下，实时车速、极速和均速最高显示 25 km/h。" else null
                ) {
                    ChipRow(
                        options = listOf(25.0 to "25", 60.0 to "60", 80.0 to "80", 100.0 to "100", 120.0 to "120"),
                        selected = state.maxScaleKmh,
                        onSelect = onMaxScaleChange
                    )
                }
                // Custom wallpaper entry & fine-grained nitro sub-controls are intentionally hidden in ZEE5Dash:
                // Nitro visual styling is delegated directly to each bundled theme (e.g., ZEEHO GEAR / ZEEHO LYRIC).
                RowDivider(startInset = 16.dp)
                SwitchRow(
                    title = "氮气加速特效",
                    subtitle = "开启后由当前仪表主题原生呈现专属氮气爆发特效",
                    icon = Icons.Default.Bolt,
                    iconTint = if (state.nitroEnabled) DashColors.Cyan else DashColors.TextSecondary,
                    accent = DashColors.Cyan,
                    checked = state.nitroEnabled,
                    onCheckedChange = onNitroEnabledChange
                )
                AnimatedVisibility(
                    visible = state.nitroEnabled,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    Column {
                        RowDivider(startInset = 16.dp)
                        SwitchRow(
                            title = "电影级拉镜动态模糊",
                            subtitle = "氮气爆发时镜头推进放大并叠加径向高速残影与跃迁流光（全主题通用 · 60 FPS）",
                            icon = Icons.Default.Bolt,
                            iconTint = if (state.nitroCinematicBlurEnabled) DashColors.Purple else DashColors.TextSecondary,
                            accent = DashColors.Purple,
                            checked = state.nitroCinematicBlurEnabled,
                            onCheckedChange = onNitroCinematicBlurChange
                        )
                    }
                }
                RowDivider(startInset = 16.dp)
                val settingsContext = LocalContext.current
                ListRow(
                    title = "车载音乐与蓝牙歌词",
                    subtitle = if (state.mediaListenerGranted) {
                        "已授权通知使用权 · 在音乐 App 中打开「车载蓝牙歌词」即可在仪表实时显示歌词与封面"
                    } else {
                        "未授权 · 点击开启通知使用权（ColorOS 若提示受限，先在应用详情右上角允许受限设置）"
                    },
                    icon = Icons.Default.MusicNote,
                    iconTint = if (state.mediaListenerGranted) DashColors.Green else DashColors.Cyan,
                    onClick = {
                        runCatching {
                            settingsContext.startActivity(
                                Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            )
                        }
                    }
                )
                RowDivider(startInset = 16.dp)
                SwitchRow(
                    title = "显示遮挡区参考框",
                    subtitle = "用于核对仪表顶部与右上角原生状态栏的避让区域",
                    icon = Icons.Default.CropFree,
                    iconTint = DashColors.TextSecondary,
                    checked = state.drawKeepoutGuides,
                    onCheckedChange = onKeepoutGuidesChange
                )
            }

            // ── Powertrain Redline Micro-Alert & Range Learning ─────────────
            SectionHeader("三电安全告警与续航学习")
            GroupCard {
                val ptCfg = state.powertrainAlertConfig
                SwitchRow(
                    title = "三电超限红线微告警（车机顶层）",
                    subtitle = "平时在仪表上 0 像素完全隐形；留空表示关闭该项监控，填入自定义数值即生效",
                    icon = Icons.Default.Warning,
                    iconTint = if (ptCfg.enabled) DashColors.Red else DashColors.TextSecondary,
                    accent = DashColors.Red,
                    checked = ptCfg.enabled,
                    onCheckedChange = { onUpdatePowertrainAlertConfig(ptCfg.copy(enabled = it)) }
                )
                AnimatedVisibility(
                    visible = ptCfg.enabled,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    Column {
                        RowDivider(startInset = 16.dp)
                        PowertrainThresholdInputRow(
                            label = "控制器温度红线",
                            unit = "°C",
                            value = ptCfg.controllerTempWarnC,
                            maxDigits = 3,
                            maxValue = 220,
                            onValueChange = { v ->
                                onUpdatePowertrainAlertConfig(ptCfg.copy(controllerTempWarnC = v))
                            }
                        )
                        RowDivider(startInset = 16.dp)
                        PowertrainThresholdInputRow(
                            label = "电机温度红线",
                            unit = "°C",
                            value = ptCfg.motorTempWarnC,
                            maxDigits = 3,
                            maxValue = 250,
                            onValueChange = { v ->
                                onUpdatePowertrainAlertConfig(ptCfg.copy(motorTempWarnC = v))
                            }
                        )
                        RowDivider(startInset = 16.dp)
                        PowertrainThresholdInputRow(
                            label = "电池温度红线",
                            unit = "°C",
                            value = ptCfg.batteryTempWarnC,
                            maxDigits = 3,
                            maxValue = 130,
                            onValueChange = { v ->
                                onUpdatePowertrainAlertConfig(ptCfg.copy(batteryTempWarnC = v))
                            }
                        )
                        RowDivider(startInset = 16.dp)
                        PowertrainThresholdInputRow(
                            label = "单体压差红线",
                            unit = "mV",
                            value = ptCfg.cellDeltaWarnMv,
                            maxDigits = 4,
                            maxValue = 2000,
                            onValueChange = { v ->
                                onUpdatePowertrainAlertConfig(ptCfg.copy(cellDeltaWarnMv = v))
                            }
                        )
                    }
                }
                RowDivider()
                val rm = state.rangeModelSnapshot
                val subtitleText = if (rm.recentWindowKm >= 0.2) {
                    String.format(
                        Locale.US,
                        "最近 %.1f km 加权 %.1f Wh/km · 工况 ×%.2f · 电量段 %d/10（累计 %.1f km）",
                        rm.recentWindowKm,
                        rm.recentWhPerKm,
                        rm.styleFactor,
                        rm.coveredBandCount,
                        rm.totalLearnedKm
                    )
                } else {
                    String.format(
                        Locale.US,
                        "待真实骑行积累样本（初始基准 %.1f Wh/km · 10 段电池画像 + 20 km 滚动窗口）",
                        state.learnedWhPerKm
                    )
                }
                ListRow(
                    title = "自学习续航模型（分段画像 + 20 km 窗口）",
                    subtitle = subtitleText,
                    icon = Icons.Default.Bolt,
                    iconTint = DashColors.Cyan,
                    showChevron = false
                ) {
                    PillButton(
                        text = "重置",
                        onClick = onResetLearnedConsumption
                    )
                }
                if (rm.coveredBandCount > 0) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 16.dp, bottom = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.Bottom
                        ) {
                            val maxKmAh = rm.bands.mapNotNull { it.kmPerAh }.maxOrNull()?.coerceAtLeast(1.0) ?: 1.0
                            rm.bands.forEach { band ->
                                val kmAh = band.kmPerAh
                                val barFraction = if (kmAh != null) {
                                    (kmAh / maxKmAh).toFloat().coerceIn(0.28f, 1f)
                                } else {
                                    0.14f
                                }
                                Column(
                                    modifier = Modifier.weight(1f),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(26.dp),
                                        contentAlignment = Alignment.BottomCenter
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height((26f * barFraction).dp)
                                                .clip(RoundedCornerShape(3.dp))
                                                .background(
                                                    if (kmAh != null) {
                                                        DashColors.Cyan.copy(alpha = 0.78f)
                                                    } else {
                                                        Color.White.copy(alpha = 0.08f)
                                                    }
                                                )
                                        )
                                    }
                                    Text(
                                        "${band.bandIndex * 10}",
                                        color = if (kmAh != null) DashColors.TextSecondary else DashColors.TextTertiary,
                                        fontSize = 9.sp,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }
                            }
                        }
                        Text(
                            "每 10% 电量段实测效率分布（0% → 100%，青色为已采到真实骑行样本）",
                            color = DashColors.TextTertiary,
                            fontSize = 11.sp
                        )
                    }
                }
            }

            // ── Local Backup & Restore ─────────────────────────────────────
            SectionHeader("数据备份与恢复")
            GroupCard {
                ListRow(
                    title = "导出本地备份（JSON）",
                    subtitle = "保存全部骑行战报、自学习续航曲线、收藏主题、红线告警与热点配置",
                    icon = Icons.Default.Download,
                    iconTint = DashColors.Cyan,
                    onClick = {
                        val stamp = java.text.SimpleDateFormat("yyyyMMdd-HHmm", Locale.US).format(java.util.Date())
                        exportBackupLauncher.launch("ZEE5Dash-Backup-$stamp.json")
                    }
                )
                RowDivider()
                ListRow(
                    title = "从备份文件恢复",
                    subtitle = "导入 JSON 备份（历史骑行记录自动按 ID 去重合并，不覆盖新记录）",
                    icon = Icons.Default.Upload,
                    iconTint = DashColors.Green,
                    onClick = {
                        importBackupLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                    }
                )
            }

            // ── Web preview ─────────────────────────────────────────────────
            SectionHeader("网页预览服务")
            GroupCard {
                SwitchRow(
                    title = "网页预览",
                    subtitle = if (state.isPreviewServerRunning) {
                        "同一局域网浏览器可查看画面与导出日志"
                    } else {
                        "默认关闭，调试时开启局域网浏览器预览与日志下载"
                    },
                    icon = Icons.Default.Language,
                    iconTint = DashColors.Cyan,
                    checked = state.isPreviewServerRunning,
                    onCheckedChange = onToggleHttpPreview
                )
                AnimatedVisibility(
                    visible = state.isPreviewServerRunning,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    Column {
                        RowDivider()
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                state.httpPreviewUrl,
                                color = DashColors.Cyan,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 13.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(DashShapes.Small)
                                    .background(DashColors.BgObsidian)
                                    .padding(horizontal = 10.dp, vertical = 8.dp)
                            )
                            IconButton(onClick = onCopyHttpPreviewUrl) {
                                Icon(
                                    Icons.Default.ContentCopy,
                                    contentDescription = "复制地址",
                                    tint = DashColors.TextSecondary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            IconButton(onClick = onOpenHttpPreviewLocal) {
                                Icon(
                                    Icons.AutoMirrored.Filled.OpenInNew,
                                    contentDescription = "本机打开",
                                    tint = DashColors.TextSecondary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        RowDivider()
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedTextField(
                                value = portDraft,
                                onValueChange = { portDraft = it.filter { ch -> ch.isDigit() }.take(5) },
                                label = { Text("服务端口") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                shape = DashShapes.Small,
                                colors = dashTextFieldColors(),
                                modifier = Modifier.weight(1f)
                            )
                            PillButton(
                                text = "应用并重启",
                                onClick = {
                                    portDraft.toIntOrNull()?.let { onHttpPortChange(it) }
                                    onRestartHttp()
                                }
                            )
                        }
                    }
                }
            }

            // ── About ───────────────────────────────────────────────────────
            SectionHeader("关于 ZEE5Dash")
            GroupCard {
                val upd = state.updateCheck
                val rel = upd.latestRelease
                Column(modifier = Modifier.fillMaxWidth()) {
                    ListRow(
                        title = "版本与在线更新（${state.appVersionLabel}）",
                        subtitle = upd.errorText ?: if (upd.statusText == "尚未检测") {
                            "ZEEHO AE5i 专属衍生版（4 套内置 + 40 套云端主题 · 480/600 双分辨率）"
                        } else {
                            upd.statusText
                        },
                        icon = Icons.Default.Info,
                        iconTint = if (upd.isUpdateAvailable) DashColors.Cyan else DashColors.TextSecondary,
                        showChevron = false,
                        onClick = {
                            if (upd.isUpdateAvailable && rel != null) {
                                onDownloadAndInstallUpdate()
                            } else if (!upd.isChecking && !upd.isDownloadingApk) {
                                onCheckForUpdates()
                            }
                        }
                    ) {
                        when {
                            upd.isChecking -> {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = DashColors.Cyan)
                            }
                            upd.isDownloadingApk -> {
                                Text(
                                    if (upd.downloadProgress >= 0f) "${(upd.downloadProgress * 100).toInt()}%" else "下载中",
                                    color = DashColors.Cyan,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            upd.isUpdateAvailable && rel != null -> {
                                Surface(
                                    color = DashColors.Cyan,
                                    shape = CircleShape,
                                    modifier = Modifier.clip(CircleShape).clickable { onDownloadAndInstallUpdate() }
                                ) {
                                    Text(
                                        if (upd.downloadedApkPath != null) "立即安装" else "更新 ${rel.tagName}",
                                        color = DashColors.OnCyan,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }
                            else -> {
                                Surface(
                                    color = DashColors.CardSurfaceHigh,
                                    shape = CircleShape,
                                    modifier = Modifier.clip(CircleShape).clickable { onCheckForUpdates() }
                                ) {
                                    Text(
                                        "检查更新",
                                        color = DashColors.Cyan,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }
                    }
                    if (upd.isDownloadingApk) {
                        Box(modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, bottom = 12.dp)) {
                            if (upd.downloadProgress >= 0f) {
                                LinearProgressIndicator(
                                    progress = { upd.downloadProgress.coerceIn(0f, 1f) },
                                    modifier = Modifier.fillMaxWidth().height(4.dp).clip(CircleShape),
                                    color = DashColors.Cyan,
                                    trackColor = DashColors.CardSurfaceHigh
                                )
                            } else {
                                LinearProgressIndicator(
                                    modifier = Modifier.fillMaxWidth().height(4.dp).clip(CircleShape),
                                    color = DashColors.Cyan,
                                    trackColor = DashColors.CardSurfaceHigh
                                )
                            }
                        }
                    }
                }
                RowDivider()
                ListRow(
                    title = "ZEE5Dash 官方仓库与发布页",
                    subtitle = "github.com/Waynedotapk/ZEE5Dash · 仅从此仓库检测与更新",
                    icon = Icons.AutoMirrored.Filled.OpenInNew,
                    iconTint = DashColors.Cyan,
                    onClick = onOpenReleasesPage
                )
                RowDivider()
                ListRow(
                    title = "上游开源致谢（GPL-3.0）",
                    subtitle = "基于 Fancy (zyfzsi) 的 NinebotDash 开源项目改编",
                    icon = Icons.AutoMirrored.Filled.OpenInNew,
                    iconTint = DashColors.TextSecondary,
                    onClick = onOpenUpstreamRepo
                )
                RowDivider()
                ListRow(
                    title = "免费声明与使用步骤",
                    icon = Icons.Default.Lock,
                    iconTint = DashColors.Amber,
                    onClick = onShowWelcomeNotice
                )
                RowDivider()
                ListRow(
                    title = "本机地址",
                    icon = Icons.Default.Sensors,
                    iconTint = DashColors.TextSecondary,
                    showChevron = false
                ) {
                    Text(state.localIp, color = DashColors.TextSecondary, fontFamily = FontFamily.Monospace, fontSize = 13.sp)
                }
            }
            Spacer(Modifier.height(28.dp))
        }
    }
}

@Composable
private fun NitroColorGrid(
    selected: NitroColorPreset,
    onSelect: (NitroColorPreset) -> Unit
) {
    val rainbowBrush = remember {
        Brush.sweepGradient(
            listOf(
                Color(0xFF22D3FF),
                Color(0xFFA855F7),
                Color(0xFFFF3B8B),
                Color(0xFFFFBE24),
                Color(0xFF2EF284),
                Color(0xFF22D3FF)
            )
        )
    }
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        NitroColorPreset.entries.chunked(4).forEach { rowPresets ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                rowPresets.forEach { preset ->
                    val isSel = preset == selected
                    val swatch = Color(preset.swatchArgb)
                    val cellShape = RoundedCornerShape(9.dp)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(cellShape)
                            .background(if (isSel) swatch.copy(alpha = 0.18f) else DashColors.BgObsidian)
                            .border(
                                width = 1.dp,
                                color = if (isSel) swatch.copy(alpha = 0.85f) else DashColors.CardBorder,
                                shape = cellShape
                            )
                            .clickable { onSelect(preset) }
                            .padding(vertical = 8.dp, horizontal = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(9.dp)
                                    .clip(CircleShape)
                                    .then(
                                        if (preset.isRainbow) Modifier.background(rainbowBrush)
                                        else Modifier.background(swatch)
                                    )
                            )
                            Text(
                                text = preset.shortLabel,
                                color = if (isSel) DashColors.TextPrimary else DashColors.TextSecondary,
                                fontWeight = if (isSel) FontWeight.SemiBold else FontWeight.Medium,
                                fontSize = 11.5.sp,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DashboardModelPickerDialog(
    selected: NinebotDashboardModel,
    onSelect: (NinebotDashboardModel) -> Unit,
    onDismiss: () -> Unit
) {
    ModalCardDialog(
        onDismissRequest = onDismiss,
        dismissOnBackPress = true,
        dismissOnClickOutside = true,
        footer = {
            OutlinedButton(
                onClick = onDismiss,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 44.dp),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                border = BorderStroke(1.dp, DashColors.CardBorder)
            ) {
                Text(
                    "关闭",
                    color = DashColors.TextSecondary,
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp
                )
            }
        }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            IconTile(icon = Icons.Default.CropFree, tint = DashColors.Cyan, size = 36.dp)
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    "选择仪表尺寸",
                    color = DashColors.TextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
                Text(
                    "切换后自动匹配对应分辨率与推荐帧率",
                    color = DashColors.TextSecondary,
                    fontSize = 12.sp,
                    lineHeight = 16.sp
                )
            }
            IconButton(
                onClick = onDismiss,
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "关闭",
                    tint = DashColors.TextTertiary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        NinebotDashboardModel.groupedByBrand.forEach { group ->
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = group.brand.displayName,
                    color = DashColors.TextSecondary,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.4.sp,
                    modifier = Modifier.padding(start = 4.dp)
                )
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = DashColors.BgObsidian,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, DashColors.CardBorder)
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        group.models.forEachIndexed { index, model ->
                            val isSelected = model == selected
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        if (isSelected) DashColors.Cyan.copy(alpha = 0.10f)
                                        else Color.Transparent
                                    )
                                    .clickable { onSelect(model) }
                                    .heightIn(min = 56.dp)
                                    .padding(horizontal = 14.dp, vertical = 11.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = model.compactTitle,
                                        color = if (isSelected) DashColors.Cyan else DashColors.TextPrimary,
                                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                        fontSize = 15.sp,
                                        maxLines = 1
                                    )
                                    Text(
                                        text = model.pickerSubtitle,
                                        color = DashColors.TextSecondary,
                                        fontSize = 12.sp,
                                        lineHeight = 16.sp
                                    )
                                }
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = "已选中",
                                        tint = DashColors.Cyan,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            if (index < group.models.lastIndex) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 14.dp)
                                        .height(1.dp)
                                        .background(DashColors.Separator)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/** A titled block inside a [GroupCard] for controls that don't fit a single row. */
@Composable
private fun LabeledBlock(
    label: String,
    hint: String?,
    startPadding: androidx.compose.ui.unit.Dp = 16.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(start = startPadding, end = 16.dp, top = 14.dp, bottom = 14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(label, color = DashColors.TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Medium)
        content()
        if (!hint.isNullOrBlank()) {
            Text(hint, color = DashColors.TextSecondary, fontSize = 12.sp, lineHeight = 16.sp)
        }
    }
}

@Composable
private fun InlineWarning(text: String) {
    Surface(
        color = DashColors.Amber.copy(alpha = 0.12f),
        shape = DashShapes.Small,
        border = BorderStroke(1.dp, DashColors.Amber.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(Icons.Default.Warning, null, tint = DashColors.Amber, modifier = Modifier.size(16.dp))
            Text(text, color = DashColors.Amber, fontSize = 12.sp, lineHeight = 16.sp)
        }
    }
}

@Composable
private fun PowertrainThresholdInputRow(
    label: String,
    unit: String,
    value: Int?,
    maxDigits: Int,
    maxValue: Int,
    onValueChange: (Int?) -> Unit
) {
    var text by remember(value) { mutableStateOf(value?.toString() ?: "") }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            label,
            color = DashColors.TextPrimary,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(1f)
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = text,
                onValueChange = { raw ->
                    val digits = raw.filter { it.isDigit() }.take(maxDigits)
                    text = digits
                    if (digits.isEmpty()) {
                        if (value != null) onValueChange(null)
                    } else {
                        val parsed = digits.toIntOrNull()?.coerceAtMost(maxValue)
                        if (parsed != null && parsed != value) {
                            onValueChange(parsed)
                        }
                    }
                },
                placeholder = {
                    Text(
                        "未设置",
                        color = DashColors.TextTertiary,
                        fontSize = 13.sp,
                        textAlign = TextAlign.End,
                        modifier = Modifier.fillMaxWidth()
                    )
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                textStyle = androidx.compose.ui.text.TextStyle(
                    color = if (text.isNotEmpty()) DashColors.Red else DashColors.TextSecondary,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    textAlign = TextAlign.End
                ),
                colors = dashTextFieldColors(),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.width(104.dp)
            )
            Text(
                unit,
                color = DashColors.TextSecondary,
                fontFamily = FontFamily.Monospace,
                fontSize = 13.sp,
                modifier = Modifier.width(26.dp)
            )
        }
    }
}

@Composable
internal fun dashTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = DashColors.Cyan,
    unfocusedBorderColor = androidx.compose.ui.graphics.Color(0x26FFFFFF),
    focusedContainerColor = DashColors.BgObsidian,
    unfocusedContainerColor = DashColors.BgObsidian,
    cursorColor = DashColors.Cyan,
    focusedLabelColor = DashColors.Cyan,
    unfocusedLabelColor = DashColors.TextSecondary
)

