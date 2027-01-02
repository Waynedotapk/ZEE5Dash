// Copyright (c) 2026 Fancy (zyfzsi) <https://github.com/zyfzsi/NinebotDash>
// Modified on 2026-12-24 for AE5iDash (unofficial ZEEHO AE5i derivative, GPL-3.0-only).
// SPDX-License-Identifier: GPL-3.0-only
// Licensed under the GNU General Public License v3.0 with additional terms under Section 7 (see NOTICE).

package com.zyfzsi.ninebotdash.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.WifiTethering
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zyfzsi.ninebotdash.BuildConfig
import com.zyfzsi.ninebotdash.R
import com.zyfzsi.ninebotdash.ble.AndroidBleTransport
import com.zyfzsi.ninebotdash.core.battery.BatterySourceKind
import com.zyfzsi.ninebotdash.core.ble.NinebotBLEConnectionState
import com.zyfzsi.ninebotdash.core.controller.ExternalControllerConnectionState
import com.zyfzsi.ninebotdash.core.navigation.NavigationStatus
import com.zyfzsi.ninebotdash.core.stream.NinebotDashboardModel
import com.zyfzsi.ninebotdash.core.telemetry.DashboardBrand
import com.zyfzsi.ninebotdash.core.hottheme.AnyThemeDescriptor
import com.zyfzsi.ninebotdash.core.hottheme.ThemeRegistryEntry
import com.zyfzsi.ninebotdash.core.hottheme.ThemeSelection
import com.zyfzsi.ninebotdash.core.telemetry.DashboardTheme
import com.zyfzsi.ninebotdash.core.telemetry.TelemetrySnapshot
import com.zyfzsi.ninebotdash.core.telemetry.dashboardDisplaySpeedKmh
import com.zyfzsi.ninebotdash.core.telemetry.TelemetrySource
import com.zyfzsi.ninebotdash.core.telemetry.ThemeFavorites
import com.zyfzsi.ninebotdash.core.update.AppReleaseInfo
import com.zyfzsi.ninebotdash.core.telemetry.ZeehoRideSummary
import com.zyfzsi.ninebotdash.core.update.AppUpdateChecker
import com.zyfzsi.ninebotdash.core.whatsnew.WhatsNewCatalog
import com.zyfzsi.ninebotdash.renderer.DashScreenProfile
import com.zyfzsi.ninebotdash.service.DashboardRuntime
import com.zyfzsi.ninebotdash.service.DashboardUiState
import com.zyfzsi.ninebotdash.stream.LinkMode
import com.zyfzsi.ninebotdash.stream.NinebotP2pManager
import java.util.Locale

private enum class MainPrimaryTab(val label: String, val icon: ImageVector) {
    DASHBOARD("座舱", Icons.Default.Speed),
    THEMES("主题", Icons.Default.Palette)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    runtime: DashboardRuntime,
    permissionGrantVersion: Int = 0,
    onRequestP2pPermissions: () -> Unit,
    onRequestBlePermissions: () -> Unit,
    onRequestLocationPermissions: () -> Unit,
    onRequestBackgroundLocation: () -> Unit,
    onCopyText: (String, String) -> Unit,
    onOpenUrl: (String) -> Unit,
    onShareLogsFile: () -> Unit,
    onOpenBatteryOptimization: () -> Unit,
    onBindCompanionDevice: () -> Unit = {},
    onUnbindCompanionDevice: () -> Unit = {}
) {
    val context = LocalContext.current
    val state by runtime.uiState.collectAsState()
    val rideRecords by runtime.rideHistory.records.collectAsState()

    var primaryTab by rememberSaveable { mutableStateOf(MainPrimaryTab.DASHBOARD) }
    var showSettings by remember { mutableStateOf(false) }
    var showRideHistory by remember { mutableStateOf(false) }
    var showBleSettings by remember { mutableStateOf(false) }
    var openBlePairingDirectly by remember { mutableStateOf(false) }
    var showControllerSettings by remember { mutableStateOf(false) }
    var showBatterySettings by remember { mutableStateOf(false) }
    var showWallpaperEditor by remember { mutableStateOf(false) }
    var wallpaperEditorSelection by remember { mutableStateOf<ThemeSelection>(ThemeSelection.Builtin(DashboardTheme.PAPAYA_720)) }
    var wallpaperEditorProfile by remember { mutableStateOf<DashScreenProfile?>(null) }
    var wallpaperEditorAllowSwitch by remember { mutableStateOf(false) }
    var showP2pScanner by remember { mutableStateOf(false) }
    var p2pScannerOpenedForStreamStart by remember { mutableStateOf(false) }
    var showHotspotConfig by remember { mutableStateOf(false) }
    var showLogs by remember { mutableStateOf(false) }
    var confirmResetTrip by remember { mutableStateOf(false) }
    val isZeeho = state.dashboardModel.brand == DashboardBrand.ZEEHO

    BackHandler(enabled = primaryTab == MainPrimaryTab.THEMES) {
        primaryTab = MainPrimaryTab.DASHBOARD
    }

    LaunchedEffect(isZeeho) {
        if (isZeeho) {
            showBleSettings = false
            openBlePairingDirectly = false
        }
    }

    LaunchedEffect(permissionGrantVersion) {
        if (permissionGrantVersion > 0) {
            if (showP2pScanner && NinebotP2pManager.hasPermissions(context)) {
                runtime.startP2pDiscovery()
            }
            if (showBatterySettings && AndroidBleTransport.hasPermissions(context)) {
                runtime.startBmsScan()
            }
            if (showControllerSettings && AndroidBleTransport.hasPermissions(context)) {
                runtime.startExternalControllerScan()
            }
        }
    }

    val onToggleStream: () -> Unit = toggle@{
        if (!state.isStreamingToNinebot && !state.isAutoConnectingP2p) {
            if (state.linkMode == LinkMode.WIFI_DIRECT_P2P && !state.p2pState.isGroupFormed) {
                val missingP2p = !NinebotP2pManager.hasPermissions(context)
                if (state.p2pState.savedDashboard == null) {
                    if (missingP2p) onRequestP2pPermissions()
                    p2pScannerOpenedForStreamStart = true
                    showP2pScanner = true
                    return@toggle
                }
                if (missingP2p) {
                    onRequestP2pPermissions()
                    return@toggle
                }
            }
            onRequestLocationPermissions()
        }
        runtime.toggleNinebotStreaming()
    }

    val onOpenPhoneFullScreen: () -> Unit = {
        runtime.setPhoneDashboardActive(true)
    }

    var galleryInspectedThemeId by remember { mutableStateOf<String?>(null) }
    val ambientThemeId = if (primaryTab == MainPrimaryTab.THEMES && !galleryInspectedThemeId.isNullOrBlank()) {
        galleryInspectedThemeId!!
    } else {
        state.activeThemeDescriptor.id
    }
    val rawAmbient = remember(ambientThemeId) { resolveThemeAmbientPalette(ambientThemeId) }
    val glowPrimary by animateColorAsState(
        targetValue = rawAmbient.primaryGlow,
        animationSpec = tween(durationMillis = 650),
        label = "ambientPrimary"
    )
    val glowSecondary by animateColorAsState(
        targetValue = rawAmbient.secondaryGlow,
        animationSpec = tween(durationMillis = 650),
        label = "ambientSecondary"
    )
    val glowAccent by animateColorAsState(
        targetValue = rawAmbient.accentHighlight,
        animationSpec = tween(durationMillis = 650),
        label = "ambientAccent"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DashColors.BgObsidian)
            .drawBehind {
                val w = size.width
                val h = size.height
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            glowPrimary.copy(alpha = 0.28f),
                            glowSecondary.copy(alpha = 0.13f),
                            Color.Transparent
                        ),
                        center = Offset(w * 0.50f, -h * 0.04f),
                        radius = w * 1.15f
                    )
                )
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            glowSecondary.copy(alpha = 0.12f),
                            Color.Transparent
                        ),
                        center = Offset(w * 0.88f, h * 0.28f),
                        radius = w * 0.72f
                    )
                )
            }
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                MainPrimaryTopBar(
                    state = state,
                    ambientAccent = glowAccent,
                    selectedTab = primaryTab,
                    onSelectTab = { primaryTab = it },
                    onOpenSettings = { showSettings = true }
                )
            },
            bottomBar = {
                if (primaryTab == MainPrimaryTab.DASHBOARD) {
                    StreamActionBar(state = state, onToggleStream = onToggleStream)
                }
            }
        ) { padding ->
            if (primaryTab == MainPrimaryTab.THEMES) {
                ThemeGalleryPage(
                    runtime = runtime,
                    activeSelection = state.activeThemeSelection,
                    allDescriptors = state.allThemeDescriptors,
                    favoriteThemeIds = state.favoriteThemeIds,
                    availableHotThemeUpdates = state.availableHotThemeUpdates,
                    hotThemeChangeCounter = state.hotThemeChangeCounter,
                    currentDashboardModel = state.dashboardModel,
                    maxScaleKmh = state.maxScaleKmh,
                    wallpaperStore = runtime.wallpaperStore,
                    wallpaperThemeIdsWithImage = state.wallpaperThemeIdsWithImage,
                    wallpaperConfigsById = state.wallpaperConfigsById,
                    wallpaperChangeCounter = state.wallpaperChangeCounter,
                    isActiveTab = true,
                    onApplySelection = { runtime.selectThemeSelection(it) },
                    onToggleFavoriteId = { runtime.toggleFavoriteThemeId(it) },
                    onEditWallpaper = { selection, profile ->
                        wallpaperEditorSelection = selection
                        wallpaperEditorProfile = profile
                        wallpaperEditorAllowSwitch = false
                        showWallpaperEditor = true
                    },
                    onOpenUrl = onOpenUrl,
                    onInspectedThemeIdChange = { galleryInspectedThemeId = it },
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                )
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                // Elegant Liquid-Glass App & Theme OTA Update Banners (Waynedotapk/ZEE5Dash & ZEE5Dash-Themes)
                val appUpd = state.updateCheck
                val appRel = appUpd.latestRelease
                AnimatedVisibility(
                    visible = (appUpd.isUpdateAvailable && appRel != null && !appUpd.bannerDismissed) || appUpd.isDownloadingApk,
                    enter = fadeIn(tween(220)) + expandVertically(),
                    exit = fadeOut(tween(180)) + shrinkVertically()
                ) {
                    if (appRel != null) {
                        Surface(
                            color = DashColors.CardSurface.copy(alpha = 0.88f),
                            shape = RoundedCornerShape(18.dp),
                            border = BorderStroke(1.dp, DashColors.Cyan.copy(alpha = 0.42f))
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(DashColors.Cyan.copy(alpha = 0.16f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Default.SystemUpdate, contentDescription = null, tint = DashColors.Cyan, modifier = Modifier.size(18.dp))
                                    }
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            "发现新版本 ZEE5Dash ${appRel.tagName}",
                                            color = DashColors.TextPrimary,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp
                                        )
                                        Text(
                                            appUpd.errorText ?: appUpd.statusText,
                                            color = if (appUpd.errorText != null) DashColors.Amber else DashColors.TextSecondary,
                                            fontSize = 11.5.sp,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    if (!appUpd.isDownloadingApk) {
                                        IconButton(onClick = { runtime.dismissUpdateBanner() }, modifier = Modifier.size(28.dp)) {
                                            Icon(Icons.Default.Close, contentDescription = "收起", tint = DashColors.TextTertiary, modifier = Modifier.size(16.dp))
                                        }
                                    }
                                }
                                if (appUpd.isDownloadingApk) {
                                    if (appUpd.downloadProgress >= 0f) {
                                        LinearProgressIndicator(
                                            progress = { appUpd.downloadProgress.coerceIn(0f, 1f) },
                                            modifier = Modifier.fillMaxWidth().height(5.dp).clip(CircleShape),
                                            color = DashColors.Cyan,
                                            trackColor = DashColors.CardSurfaceHigh
                                        )
                                    } else {
                                        LinearProgressIndicator(
                                            modifier = Modifier.fillMaxWidth().height(5.dp).clip(CircleShape),
                                            color = DashColors.Cyan,
                                            trackColor = DashColors.CardSurfaceHigh
                                        )
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Button(
                                        onClick = { runtime.downloadAndInstallAppUpdate() },
                                        enabled = !appUpd.isDownloadingApk,
                                        shape = CircleShape,
                                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = DashColors.Cyan, contentColor = DashColors.OnCyan)
                                    ) {
                                        val btnLabel = when {
                                            appUpd.isDownloadingApk && appUpd.downloadProgress >= 0f ->
                                                "下载中 ${(appUpd.downloadProgress * 100).toInt()}%"
                                            appUpd.isDownloadingApk -> "加速下载中…"
                                            appUpd.downloadedApkPath != null -> "立即安装"
                                            else -> "一键加速更新"
                                        }
                                        Text(btnLabel, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                    TextButton(
                                        onClick = { onOpenUrl(AppUpdateChecker.sanitizedReleaseUrl(appRel.releaseUrl)) }
                                    ) {
                                        Text("发布页", color = DashColors.TextSecondary, fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    }
                }

                val compatThemeUpdCount = state.availableHotThemeUpdates.values.count {
                    com.zyfzsi.ninebotdash.core.hottheme.ThemeRegistryClient.isAppVersionCompatible(
                        it.minAppVersion,
                        com.zyfzsi.ninebotdash.BuildConfig.VERSION_NAME
                    )
                }
                AnimatedVisibility(
                    visible = (compatThemeUpdCount > 0 && !state.hotThemeUpdateBannerDismissed) || state.isUpdatingHotThemes,
                    enter = fadeIn(tween(220)) + expandVertically(),
                    exit = fadeOut(tween(180)) + shrinkVertically()
                ) {
                    Surface(
                        color = DashColors.CardSurface.copy(alpha = 0.86f),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, DashColors.Purple.copy(alpha = 0.38f))
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Default.Palette, contentDescription = null, tint = DashColors.Purple, modifier = Modifier.size(18.dp))
                            Text(
                                if (state.isUpdatingHotThemes) "正在热更新主题…" else "发现 $compatThemeUpdCount 套主题有新版本",
                                color = DashColors.TextPrimary,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.weight(1f)
                            )
                            if (state.isUpdatingHotThemes) {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = DashColors.Purple)
                            } else {
                                Surface(
                                    color = DashColors.Purple.copy(alpha = 0.22f),
                                    shape = CircleShape,
                                    modifier = Modifier.clip(CircleShape).clickable { runtime.triggerUpdateAllHotThemes() }
                                ) {
                                    Text(
                                        "一键热更",
                                        color = DashColors.Purple,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp)
                                    )
                                }
                                IconButton(onClick = { runtime.dismissHotThemeUpdateBanner() }, modifier = Modifier.size(24.dp)) {
                                    Icon(Icons.Default.Close, contentDescription = "收起", tint = DashColors.TextTertiary, modifier = Modifier.size(14.dp))
                                }
                            }
                        }
                    }
                }

                HeroCard(
                    runtime = runtime,
                    state = state,
                    onOpenThemesTab = { primaryTab = MainPrimaryTab.THEMES },
                    onOpenPhoneFullScreen = onOpenPhoneFullScreen
                )

                StreamAlerts(
                    state = state,
                    onRetryPortRebind = { runtime.retryExclusivePortRebind() },
                    onSwitchSuggestedModel = { runtime.setDashboardModel(it) }
                )

                LatestRideCompactCard(
                    latestRecord = rideRecords.firstOrNull(),
                    fallbackSummary = state.lastRideSummary,
                    totalHistoryCount = rideRecords.size,
                    learnedWhPerKm = state.learnedWhPerKm,
                    packSpecLabel = state.batterySettings.packSpecLabel,
                    onOpenHistory = { showRideHistory = true }
                )

            DashboardLinkCard(
                state = state,
                onSelectLinkMode = { runtime.setLinkMode(it) },
                onOpenP2pScanner = {
                    onRequestP2pPermissions()
                    p2pScannerOpenedForStreamStart = false
                    showP2pScanner = true
                },
                onReconnectLastP2p = {
                    onRequestP2pPermissions()
                    if (NinebotP2pManager.hasPermissions(context)) {
                        runtime.reconnectLastP2p()
                    }
                },
                onDisconnectP2p = { runtime.disconnectP2pGroup() },
                onTrustCurrentP2p = { runtime.trustCurrentP2pGroup() },
                onToggleAutoWakeOnPower = { enabled ->
                    if (enabled) onRequestP2pPermissions()
                    runtime.setAutoWakeOnPowerEnabled(enabled)
                },
                onInAppConnectHotspot = {
                    runtime.requestInAppZeehoHotspotConnect(autoStartStream = true)
                },
                onDisconnectHotspot = { runtime.disconnectInAppZeehoHotspot() },
                onOpenHotspotConfig = { showHotspotConfig = true }
            )

            DualTelemetryCards(
                state = state,
                onOpenController = { showControllerSettings = true },
                onOpenBattery = { showBatterySettings = true }
            )

            PowertrainHealthStrip(state = state)

            GroupCard {
                ListRow(
                    title = "里程清零",
                    subtitle = "重置本次骑行统计",
                    icon = Icons.Default.RestartAlt,
                    iconTint = DashColors.TextSecondary,
                    onClick = { confirmResetTrip = true }
                )
                RowDivider()
                LogsRows(
                    logs = state.logs,
                    redactLogs = state.redactDiagnosticLogs,
                    expanded = showLogs,
                    onToggleExpand = { showLogs = !showLogs },
                    onToggleRedact = { runtime.setRedactDiagnosticLogs(it) },
                    onExportFile = onShareLogsFile,
                    onCopyAll = { onCopyText("完整诊断日志", runtime.exportDiagnosticText()) },
                    onClear = { runtime.clearLogs() }
                )
            }

            Text(
                "ZEE5Dash v${BuildConfig.VERSION_NAME} · ZEEHO AE5i 专属衍生版（GPL-3.0）",
                color = DashColors.TextTertiary,
                fontSize = 11.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 10.dp)
            )
            }
        }
    }
    }

    if (state.isPhoneDashboardActive) {
        PhoneFullScreenDashboard(
            runtime = runtime,
            state = state,
            onExit = { runtime.setPhoneDashboardActive(false) }
        )
    }

    if (confirmResetTrip) {
        AlertDialog(
            onDismissRequest = { confirmResetTrip = false },
            containerColor = DashColors.CardSurfaceHigh,
            title = { Text("清零本次里程？", fontWeight = FontWeight.SemiBold) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    Text("将重置本次骑行的里程、用时等统计数据，此操作无法撤销。")
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    runtime.resetTrip()
                    confirmResetTrip = false
                }) { Text("清零", color = DashColors.Amber, fontWeight = FontWeight.SemiBold) }
            },
            dismissButton = {
                TextButton(onClick = { confirmResetTrip = false }) { Text("取消", color = DashColors.TextSecondary) }
            }
        )
    }

    // Existing unrelated P2P group confirmation dialog (inspired by ninebot_pro)
    val conflict = state.p2pState.pendingGroupConflict
    if (conflict != null) {
        AlertDialog(
            onDismissRequest = { runtime.dismissP2pConflict() },
            title = { Text("检测到已有其他设备直连", fontWeight = FontWeight.Bold) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    Text(
                        "当前手机正连接到「${conflict.existingOwnerName}」。\n\n" +
                            "是否断开旧连接并切换到ZEEHO AE5i 仪表「${conflict.targetPeer.deviceName}」？"
                    )
                }
            },
            confirmButton = {
                Button(onClick = { runtime.connectP2pPeer(conflict.targetPeer, forceReplaceGroup = true) }) {
                    Text("切换连接仪表")
                }
            },
            dismissButton = {
                TextButton(onClick = { runtime.dismissP2pConflict() }) {
                    Text("保留现有连接")
                }
            }
        )
    }

    if (showHotspotConfig) {
        ZeehoHotspotConfigDialog(
            state = state.hotspotState,
            onCaptureCurrentSsid = { runtime.captureCurrentWifiSsid() },
            onParseQr = { runtime.parseZeehoQrPayload(it) },
            onSave = { ssid, pass, p2pMac, autoCast ->
                runtime.saveZeehoHotspotProfile(ssid, pass, autoCast, p2pMac)
                showHotspotConfig = false
            },
            onDismiss = { showHotspotConfig = false }
        )
    }

    if (showP2pScanner) {
        P2pScannerSheet(
            p2pState = state.p2pState,
            onDismiss = {
                runtime.stopP2pDiscovery()
                showP2pScanner = false
            },
            onStartScan = {
                if (!NinebotP2pManager.hasPermissions(context)) {
                    onRequestP2pPermissions()
                } else {
                    runtime.startP2pDiscovery()
                }
            },
            onToggleShowAll = { runtime.setP2pShowAll(it) },
            onSelectPeer = { peer ->
                val startNow = p2pScannerOpenedForStreamStart || state.autoConnectAndCastOnP2p
                p2pScannerOpenedForStreamStart = false
                runtime.connectP2pPeer(peer, startStreamOnReady = startNow)
                showP2pScanner = false
            }
        )
    }

    if (showSettings) {
        SettingsSheet(
            state = state,
            onDismiss = { showSettings = false },
            onOpenBleSettings = {
                showSettings = false
                openBlePairingDirectly = false
                showBleSettings = true
            },
            onOpenControllerSettings = {
                showSettings = false
                showControllerSettings = true
            },
            onOpenBatterySettings = {
                showSettings = false
                showBatterySettings = true
            },
            onOpenWallpaperSettings = {
                showSettings = false
                wallpaperEditorSelection = state.activeThemeSelection
                wallpaperEditorProfile = null
                wallpaperEditorAllowSwitch = true
                showWallpaperEditor = true
            },
            onManualTargetIpChange = { runtime.setManualTargetIp(it) },
            onDashboardModelChange = { runtime.setDashboardModel(it) },
            onTargetFpsChange = { runtime.setTargetFps(it) },
            onKeepAliveChange = { runtime.setKeepAliveEnabled(it) },
            onPowerSavingChange = { runtime.setPowerSavingEnabled(it) },
            onAntiPreemptChange = { runtime.setAntiPreemptKeepalive(it) },
            onAutoCastOnP2pChange = { runtime.setAutoConnectAndCastOnP2p(it) },
            onAutoWakeOnPowerChange = { enabled ->
                if (enabled) onRequestP2pPermissions()
                runtime.setAutoWakeOnPowerEnabled(enabled)
            },
            onControllerWakeAssistChange = { runtime.setControllerWakeAssistEnabled(it) },
            onBindCompanionDevice = onBindCompanionDevice,
            onUnbindCompanionDevice = onUnbindCompanionDevice,
            onUpdatePowertrainAlertConfig = { runtime.updatePowertrainAlertConfig(it) },
            onResetLearnedConsumption = { runtime.resetLearnedWhPerKm() },
            onImuFusionChange = { runtime.setImuFusionEnabled(it) },
            onGpsLagChange = { runtime.setGpsLagCompensation(it) },
            onMaxScaleChange = { runtime.setMaxScaleKmh(it) },
            onPreferBleChange = { runtime.setPreferBleTelemetry(it) },
            onKeepoutGuidesChange = { runtime.setDrawKeepoutGuides(it) },
            onNitroEnabledChange = { runtime.setNitroEnabled(it) },
            onNitroCinematicBlurChange = { runtime.setNitroCinematicBlurEnabled(it) },
            onNitroModeChange = { runtime.setNitroMode(it) },
            onNitroSensitivityChange = { runtime.setNitroSensitivity(it) },
            onNitroCooldownChange = { runtime.setNitroAlgorithmCooldownEnabled(it) },
            onNitroColorChange = { runtime.setNitroColorPreset(it) },
            onNitroStrobeDelayChange = { runtime.setNitroStrobeDelaySec(it) },
            onToggleHttpPreview = { runtime.setPreviewServerEnabled(it) },
            onCopyHttpPreviewUrl = { onCopyText("预览地址", state.httpPreviewUrl) },
            onOpenHttpPreviewLocal = { onOpenUrl("http://127.0.0.1:${state.activeHttpPort}") },
            onHttpPortChange = { runtime.setHttpPort(it) },
            onRestartHttp = { runtime.startPreviewServer() },
            onRequestBackgroundLocation = onRequestBackgroundLocation,
            onOpenBatteryOptimization = onOpenBatteryOptimization,
            onCheckForUpdates = { runtime.checkForUpdates(manual = true) },
            onDownloadAndInstallUpdate = { runtime.downloadAndInstallAppUpdate() },
            onOpenReleasesPage = {
                onOpenUrl(AppUpdateChecker.sanitizedReleaseUrl(state.updateCheck.latestRelease?.releaseUrl))
            },
            onOpenUpstreamRepo = {
                onOpenUrl("https://github.com/zyfzsi/NinebotDash")
            },
            onShowWhatsNew = {
                showSettings = false
                runtime.reopenWhatsNew()
            },
            onShowWelcomeNotice = {
                showSettings = false
                runtime.reopenWelcomeNotice()
            },
            onExportBackupJson = { runtime.exportLocalBackupJson() },
            onImportBackupJson = { runtime.importLocalBackupJson(it) }
        )
    }

    if (showRideHistory) {
        RideHistorySheet(
            records = rideRecords,
            learnedWhPerKm = state.learnedWhPerKm,
            packSpecLabel = state.batterySettings.packSpecLabel,
            onDeleteRecord = { runtime.rideHistory.delete(it) },
            onClearAll = { runtime.rideHistory.clearAll() },
            onDismiss = { showRideHistory = false }
        )
    }

    if (state.showWelcomeNotice) {
        WelcomeNoticeDialog(
            onConfirm = { runtime.dismissWelcomeNotice() }
        )
    }

    if (showBleSettings && !isZeeho) {
        BleSettingsSheet(
            state = state,
            openPairingScannerInitially = openBlePairingDirectly,
            onDismiss = {
                runtime.stopBleScan()
                runtime.cancelBlePairing()
                runtime.setBleGearDiagnosticProbeActive(false)
                openBlePairingDirectly = false
                showBleSettings = false
            },
            onToggleBle = {
                if (!AndroidBleTransport.hasPermissions(context)) {
                    onRequestBlePermissions()
                } else {
                    runtime.toggleBleConnection()
                }
            },
            onStartOneClickPair = { device ->
                if (!AndroidBleTransport.hasPermissions(context)) {
                    onRequestBlePermissions()
                } else {
                    runtime.startOneClickBlePairing(device)
                }
            },
            onRePairSavedVehicle = {
                if (!AndroidBleTransport.hasPermissions(context)) {
                    onRequestBlePermissions()
                } else {
                    runtime.rePairSavedBleVehicle()
                }
            },
            onCancelPairing = { runtime.cancelBlePairing() },
            onPreferBleChange = { runtime.setPreferBleTelemetry(it) },
            onBleProjectionTriggerChange = { runtime.setBleProjectionTriggerEnabled(it) },
            onBleProjectionModeChange = { runtime.setBleProjectionMode(it) },
            onBleTFTNaviThemeModeChange = { runtime.setBleTFTNaviThemeMode(it) },
            onManualTftNaviThemeSync = { runtime.triggerTFTNaviThemeSyncNow() },
            onManualTftStart = { runtime.triggerTFTProjectionStartNow() },
            onManualTftStop = { runtime.triggerTFTProjectionStopNow() },
            onSaveCredentials = { runtime.saveBleCredentials(it) },
            onClearCredentials = { runtime.clearBleCredentials() },
            onClearPairedCredentials = { runtime.clearPairedBleCredentials() },
            onUpdateProfile = { runtime.updateVehicleProfile(it) },
            onStartScan = {
                if (!AndroidBleTransport.hasPermissions(context)) {
                    onRequestBlePermissions()
                } else {
                    runtime.startBleScan()
                }
            },
            onStopScan = { runtime.stopBleScan() },
            onGearDiagnosticProbeChange = { runtime.setBleGearDiagnosticProbeActive(it) }
        )
    }

    if (showWallpaperEditor) {
        CustomWallpaperEditorSheet(
            runtime = runtime,
            initialSelection = wallpaperEditorSelection,
            initialScreenProfile = wallpaperEditorProfile,
            allowThemeSwitching = wallpaperEditorAllowSwitch,
            onDismiss = { showWallpaperEditor = false }
        )
    }

    if (showControllerSettings) {
        ExternalControllerSettingsSheet(
            state = state,
            onDismiss = {
                runtime.stopExternalControllerScan()
                showControllerSettings = false
            },
            onUpdateConfig = { runtime.updateExternalControllerConfig(it) },
            onSelectDevice = { runtime.selectExternalControllerDevice(it) },
            onToggleConnection = {
                if (!AndroidBleTransport.hasPermissions(context)) {
                    onRequestBlePermissions()
                } else {
                    runtime.toggleExternalControllerConnection()
                }
            },
            onDisconnect = { runtime.disconnectExternalController() },
            onRequestReSyncParams = { runtime.requestReSyncControllerParams() },
            onStartScan = {
                if (!AndroidBleTransport.hasPermissions(context)) {
                    onRequestBlePermissions()
                } else {
                    runtime.startExternalControllerScan()
                }
            },
            onStopScan = { runtime.stopExternalControllerScan() }
        )
    }

    if (showBatterySettings) {
        BatterySettingsSheet(
            state = state,
            onDismiss = { showBatterySettings = false },
            onUpdateSettings = { cfg, reset ->
                if (cfg.xiaohaEnabled && !AndroidBleTransport.hasPermissions(context)) {
                    onRequestBlePermissions()
                }
                runtime.updateBatterySettings(cfg, reset)
            },
            onBindXiaoha = { runtime.bindXiaohaBattery(it) },
            onUnbindXiaoha = { runtime.unbindXiaohaBattery() },
            onTriggerXiaohaScanNow = {
                if (!AndroidBleTransport.hasPermissions(context)) {
                    onRequestBlePermissions()
                } else {
                    runtime.triggerXiaohaScanNow()
                }
            },
            onStartScan = {
                if (!AndroidBleTransport.hasPermissions(context)) {
                    onRequestBlePermissions()
                } else {
                    runtime.startBleScan()
                }
            },
            onStopScan = { runtime.stopBleScan() },
            onUpdateBmsConfig = { bmsCfg ->
                if (bmsCfg.enabled && !AndroidBleTransport.hasPermissions(context)) {
                    onRequestBlePermissions()
                }
                runtime.updateBmsConfig(bmsCfg)
            },
            onSelectBmsDevice = { runtime.selectBmsDevice(it) },
            onToggleBmsConnection = {
                if (!state.isBmsActive && !AndroidBleTransport.hasPermissions(context)) {
                    onRequestBlePermissions()
                } else {
                    runtime.toggleBmsConnection()
                }
            },
            onDisconnectBms = { runtime.disconnectBms() },
            onStartBmsScan = {
                if (!AndroidBleTransport.hasPermissions(context)) {
                    onRequestBlePermissions()
                } else {
                    runtime.startBmsScan()
                }
            },
            onStopBmsScan = { runtime.stopBmsScan() }
        )
    }
}

/* -------------------------------------------------------------------------- */
/*  Hero: live preview + streaming status                                      */
/* -------------------------------------------------------------------------- */

private data class StreamStatusUi(val color: Color, val title: String, val detail: String)

private fun streamStatusOf(state: DashboardUiState): StreamStatusUi {
    val isZeeho = state.dashboardModel.brand == com.zyfzsi.ninebotdash.core.telemetry.DashboardBrand.ZEEHO
    val targetLabel = if (state.isStreamingToNinebot && state.streamStats.targetIP.isNotBlank()) {
        state.streamStats.targetIP
    } else if (state.linkMode == LinkMode.WIFI_DIRECT_P2P && state.p2pState.isGroupFormed) {
        state.p2pState.connectedDeviceName ?: "未连接仪表"
    } else if (isZeeho) {
        state.manualTargetIp.ifBlank { "自动查找" }
    } else if (state.linkMode == LinkMode.WIFI_DIRECT_P2P) {
        state.p2pState.connectedDeviceName ?: "未连接仪表"
    } else {
        state.manualTargetIp
    }
    return when {
        state.isStreamingToNinebot -> {
            val s = state.streamStats
            val color = when {
                s.unsupportedDashboardDetected -> DashColors.Red
                s.portConflictDetected -> DashColors.Amber
                s.isConnected -> DashColors.Green
                else -> DashColors.Amber
            }
            StreamStatusUi(color, s.statusText, "目标仪表：$targetLabel")
        }
        state.isAutoConnectingP2p -> StreamStatusUi(DashColors.Amber, "正在连接仪表…", state.p2pState.statusText)
        else -> StreamStatusUi(
            DashColors.TextTertiary,
            "未投屏",
            when {
                isZeeho -> when {
                    state.linkMode == LinkMode.WIFI_DIRECT_P2P && state.p2pState.savedDashboard != null ->
                        "已绑定 ${state.p2pState.savedDashboard.name} · 点下方「开始投屏」即可免密 P2P 直连"
                    state.linkMode == LinkMode.WIFI_DIRECT_P2P ->
                        "仪表进入投屏页后，点下方「开始投屏」即可扫描并免密绑定 ZEEHO 仪表"
                    else ->
                        "热点快连模式 · 点「一键连接」或连上 ZEEHO 热点后点击「开始投屏」"
                }
                state.hasValidBleCredentials && state.bleState !is NinebotBLEConnectionState.KeyInvalid ->
                    "已配置蓝牙凭证，开始投屏时会自动连接车辆"
                else -> "先完成首页「ZEEHO车辆蓝牙」配对，点下方按钮即可自动直连开屏；若连不上请检查或主动连接仪表 Wi-Fi"
            }
        )
    }
}

@Composable
private fun MainPrimaryTopBar(
    state: DashboardUiState,
    ambientAccent: Color,
    selectedTab: MainPrimaryTab,
    onSelectTab: (MainPrimaryTab) -> Unit,
    onOpenSettings: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val streaming = state.isStreamingToNinebot
    val connecting = state.isAutoConnectingP2p || state.hotspotState.isRequestingInApp
    val statusDotColor = when {
        streaming && state.streamStats.isConnected -> DashColors.Green
        streaming || connecting -> DashColors.Amber
        else -> DashColors.TextTertiary
    }
    val dynamicPillLeft = when {
        streaming && state.streamStats.isConnected -> "LIVE · AE5i"
        streaming || connecting -> "连接仪表中…"
        else -> "AE5i · 6.2\""
    }
    val dynamicPillRight = when {
        streaming && state.streamStats.isConnected -> {
            val s = state.streamStats
            if (s.currentRttMs > 0) String.format(Locale.US, "%.0f FPS · %.0fms", s.currentFps, s.currentRttMs)
            else String.format(Locale.US, "%.0f FPS", s.currentFps)
        }
        else -> state.activeThemeDescriptor.displayName
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Dynamic Status Capsule (centered top pill)
        Row(
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .clip(DashShapes.Pill)
                .background(Color.Black.copy(alpha = 0.66f))
                .border(
                    width = 1.dp,
                    brush = Brush.horizontalGradient(
                        listOf(
                            ambientAccent.copy(alpha = if (streaming) 0.55f else 0.22f),
                            Color.White.copy(alpha = 0.14f)
                        )
                    ),
                    shape = DashShapes.Pill
                )
                .padding(horizontal = 12.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(6.5.dp)
                    .clip(CircleShape)
                    .background(statusDotColor)
            )
            Text(
                dynamicPillLeft,
                color = if (streaming) ambientAccent else DashColors.TextSecondary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(10.dp)
                    .background(Color.White.copy(alpha = 0.18f))
            )
            Text(
                dynamicPillRight,
                color = DashColors.TextPrimary.copy(alpha = 0.86f),
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                fontFamily = if (streaming) FontFamily.Monospace else null,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        // Liquid Glass Segmented Tab Bar + Settings Orb
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_launcher_foreground_photo),
                    contentDescription = "ZEE5Dash",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .border(1.2.dp, Color.White.copy(alpha = 0.28f), CircleShape)
                )
                Row(
                    modifier = Modifier
                        .clip(DashShapes.Pill)
                        .background(DashColors.GlassPillFill)
                        .border(1.dp, DashColors.GlassPillBorder, DashShapes.Pill)
                        .padding(3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    MainPrimaryTab.entries.forEach { tab ->
                        val isSelected = tab == selectedTab
                        Box(
                            modifier = Modifier
                                .clip(DashShapes.Pill)
                                .background(if (isSelected) Color.White else Color.Transparent)
                                .clickable(
                                    indication = null,
                                    interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
                                ) {
                                    if (!isSelected) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onSelectTab(tab)
                                    }
                                }
                                .padding(horizontal = 16.dp, vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                tab.label,
                                color = if (isSelected) DashColors.OnCyan else DashColors.TextPrimary.copy(alpha = 0.78f),
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            }

            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(DashColors.GlassPillFill)
                    .border(1.dp, DashColors.GlassPillBorder, CircleShape)
                    .clickable(onClick = onOpenSettings),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.Settings,
                    contentDescription = "设置",
                    tint = DashColors.TextPrimary.copy(alpha = 0.90f),
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HeroCard(
    runtime: DashboardRuntime,
    state: DashboardUiState,
    onOpenThemesTab: () -> Unit,
    onOpenPhoneFullScreen: () -> Unit
) {
    // Only this composable subscribes to the live previewBitmap flow!
    val bmp by runtime.previewBitmap.collectAsState()
    val previewRatio = state.dashboardModel.width.toFloat() / state.dashboardModel.height.toFloat().coerceAtLeast(1f)
    val status = streamStatusOf(state)
    val maxPreviewHeight = (LocalConfiguration.current.screenHeightDp * 0.36f).dp

    val liveBadgeText = when {
        state.isStreamingToNinebot && state.streamStats.isConnected -> {
            val s = state.streamStats
            if (s.currentRttMs > 0) {
                String.format(Locale.US, "LIVE · %.0f FPS · %.0fms", s.currentFps, s.currentRttMs)
            } else {
                String.format(Locale.US, "LIVE · %.0f FPS", s.currentFps)
            }
        }
        state.isStreamingToNinebot -> "连接仪表中…"
        state.isAutoConnectingP2p -> "P2P 直连中…"
        else -> "AE5i · ${state.dashboardModel.resolutionText}"
    }
    val showSourceBadge = state.isDemoMode || (state.activeTelemetrySource == TelemetrySource.EXTERNAL_CONTROLLER && state.controllerState.isConnected)
    val sourceLabel = if (state.isDemoMode) "模拟骑行" else state.externalControllerConfig.kind.shortBadge
    val sourceDot = if (state.isDemoMode) DashColors.Purple else DashColors.Green

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .liquidGlassSurface(RoundedCornerShape(26.dp))
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .heightIn(max = maxPreviewHeight)
                .aspectRatio(previewRatio)
                .clip(RoundedCornerShape(20.dp))
                .background(Color.Black)
                .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(20.dp))
                .clickable(onClick = onOpenPhoneFullScreen),
            contentAlignment = Alignment.Center
        ) {
            val current = bmp
            if (current != null) {
                Image(
                    bitmap = current.asImageBitmap(),
                    contentDescription = "仪表实时预览",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                CircularProgressIndicator(color = DashColors.TextPrimary, strokeWidth = 2.dp, modifier = Modifier.size(24.dp))
            }

            OverlayBadge(
                text = liveBadgeText,
                dotColor = if (state.isStreamingToNinebot || state.isAutoConnectingP2p) status.color else DashColors.TextTertiary,
                modifier = Modifier.align(Alignment.TopStart).padding(10.dp)
            )

            if (showSourceBadge) {
                OverlayBadge(
                    text = sourceLabel,
                    dotColor = sourceDot,
                    modifier = Modifier.align(Alignment.TopEnd).padding(10.dp)
                )
            }

            Row(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(10.dp)
                    .clip(DashShapes.Pill)
                    .background(Color.Black.copy(alpha = 0.58f))
                    .border(0.8.dp, Color.White.copy(alpha = 0.16f), DashShapes.Pill)
                    .clickable(onClick = onOpenPhoneFullScreen)
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    Icons.Default.Fullscreen,
                    contentDescription = "进入手机全屏仪表",
                    tint = Color.White.copy(alpha = 0.92f),
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    "全屏",
                    color = Color.White.copy(alpha = 0.92f),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        if (state.isStreamingToNinebot) {
            val s = state.streamStats
            FlowRow(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Pill(String.format(Locale.US, "%.0f kbps", s.currentKbps), DashColors.TextSecondary, monospace = true)
                Pill("已发 ${s.framesSent} 帧", DashColors.TextSecondary, monospace = true)
                if (s.congestionLevel > 0) Pill("降档排空中", DashColors.Amber)
                if (s.socketRecoveryCount > 0) Pill("自愈 ${s.socketRecoveryCount} 次", DashColors.Amber)
            }
        }
    }
}

@Composable
private fun OverlayBadge(text: String, modifier: Modifier = Modifier, dotColor: Color? = null) {
    Row(
        modifier = modifier
            .clip(DashShapes.Pill)
            .background(Color.Black.copy(alpha = 0.55f))
            .padding(horizontal = 8.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        if (dotColor != null) {
            Box(Modifier.size(6.dp).clip(CircleShape).background(dotColor))
        }
        Text(text, color = Color.White.copy(alpha = 0.92f), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun StreamAlerts(
    state: DashboardUiState,
    onRetryPortRebind: () -> Unit,
    onSwitchSuggestedModel: (NinebotDashboardModel) -> Unit
) {
    if (!state.isStreamingToNinebot) return
    if (state.streamStats.unsupportedDashboardDetected) {
        val suggested = state.streamStats.suggestedDashboardModel
        AlertCard(
            icon = Icons.Default.Warning,
            color = DashColors.Red,
            title = "仪表尺寸不匹配",
            message = state.streamStats.unsupportedDashboardMessage ?: "检测到仪表尺寸设置不匹配，请在设置中切换对应尺寸。",
            actionLabel = suggested?.let { "切换为${it.shortActionTitle}并重连" },
            onAction = suggested?.let { { onSwitchSuggestedModel(it) } },
            actionContentColor = Color.White
        )
    }
    if (state.streamStats.portConflictDetected) {
        AlertCard(
            icon = Icons.Default.Warning,
            color = DashColors.Amber,
            title = "官方 ZEEHO App 仍在占用投屏端口",
            message = state.streamStats.portConflictMessage ?: "提示：请在手机后台关闭官方 ZEEHO App 后点击下方按钮重试连接。",
            actionLabel = "立即重试连接",
            actionIcon = Icons.Default.Refresh,
            onAction = onRetryPortRebind
        )
    }
}

/* -------------------------------------------------------------------------- */
/*  Link mode (Wi-Fi Direct vs hotspot)                                        */
/* -------------------------------------------------------------------------- */

@Composable
private fun DashboardLinkCard(
    state: DashboardUiState,
    onSelectLinkMode: (LinkMode) -> Unit,
    onOpenP2pScanner: () -> Unit,
    onReconnectLastP2p: () -> Unit,
    onDisconnectP2p: () -> Unit,
    onTrustCurrentP2p: () -> Unit,
    onToggleAutoWakeOnPower: (Boolean) -> Unit,
    onInAppConnectHotspot: () -> Unit,
    onDisconnectHotspot: () -> Unit,
    onOpenHotspotConfig: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .liquidGlassSurface(DashShapes.Card)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            if (state.linkMode == LinkMode.WIFI_DIRECT_P2P) {
                val p2p = state.p2pState
                val dotColor = when {
                    p2p.isVerifiedNinebotGo -> DashColors.Green
                    p2p.isGroupFormed || p2p.isConnecting -> DashColors.Amber
                    p2p.savedDashboard != null -> DashColors.Green.copy(alpha = 0.72f)
                    else -> DashColors.TextTertiary
                }
                val title = p2p.connectedDeviceName
                    ?: p2p.savedDashboard?.name
                    ?: "尚未绑定 ZEEHO 仪表"
                val subtitle = when {
                    p2p.isVerifiedNinebotGo -> "隐形 P2P 直连中 · 手机 4G/5G 不受影响"
                    p2p.isConnecting -> p2p.statusText
                    p2p.savedDashboard != null -> "靠近自动直连 · 免密码握手"
                    else -> "点右侧扫描并选 ZEEHO-XXXXXX，免密绑定一次即永久自动连"
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onOpenP2pScanner)
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            StatusDot(dotColor, size = 7.dp)
                            Text(
                                title,
                                color = DashColors.TextPrimary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            Surface(
                                color = Color.White.copy(alpha = 0.06f),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    "P2P",
                                    color = DashColors.TextSecondary,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            subtitle,
                            color = DashColors.TextSecondary,
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(start = 20.dp)
                        )
                    }
                    when {
                        p2p.isGroupFormed -> PillButton("断开", onDisconnectP2p, color = DashColors.Red, filled = false)
                        p2p.savedDashboard != null -> PillButton("重连", onReconnectLastP2p, color = DashColors.TextPrimary, filled = false)
                        else -> PillButton("扫描", onOpenP2pScanner, color = DashColors.TextPrimary, filled = false)
                    }
                }

                if (p2p.isGroupFormed && !p2p.isGroupOwner && !p2p.isVerifiedNinebotGo) {
                    OutlinedButton(
                        onClick = onTrustCurrentP2p,
                        modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
                        shape = DashShapes.Small,
                        border = BorderStroke(1.dp, DashColors.Green.copy(alpha = 0.6f))
                    ) {
                        Text("确认这是 ZEEHO 仪表并保存", color = DashColors.Green, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }
                }

                RowDivider(startInset = 16.dp)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                "上电自动唤醒投屏",
                                color = DashColors.TextPrimary,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Medium
                            )
                            if (state.isAutoWakeStandbyActive && !state.isStreamingToNinebot) {
                                Surface(
                                    color = DashColors.Green.copy(alpha = 0.16f),
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        "待机中",
                                        color = DashColors.Green,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                    )
                                }
                            }
                        }
                        Text(
                            when {
                                p2p.savedDashboard == null -> "首次绑定仪表后生效 · 锁屏揣兜，通电即自动直连"
                                state.autoWakeOnPowerEnabled && state.controllerWakeAssistEnabled -> "零功耗待机 · 车机优先（含控制器补充），连上即投、断开结算"
                                state.autoWakeOnPowerEnabled -> "零功耗待机 · 车机上电连上即投，断开车机自动停投结算"
                                else -> "已关闭后台待机（仅打开 App 时自动直连）"
                            },
                            color = DashColors.TextSecondary,
                            fontSize = 11.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Switch(
                        checked = state.autoWakeOnPowerEnabled,
                        onCheckedChange = onToggleAutoWakeOnPower,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = DashColors.OnCyan,
                            checkedTrackColor = DashColors.Cyan
                        )
                    )
                }

                RowDivider(startInset = 16.dp)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        "扫描切换仪表",
                        color = DashColors.TextSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier
                            .clip(DashShapes.Pill)
                            .clickable(onClick = onOpenP2pScanner)
                            .padding(vertical = 2.dp)
                    )
                    Text(
                        "备用热点模式 ›",
                        color = DashColors.TextTertiary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier
                            .clip(DashShapes.Pill)
                            .clickable { onSelectLinkMode(LinkMode.WIFI_MANUAL_IP) }
                            .padding(vertical = 2.dp)
                    )
                }
            } else {
                val hs = state.hotspotState
                val hsDot = when {
                    hs.isConnectedToZeehoWifi -> DashColors.Green
                    hs.isRequestingInApp -> DashColors.Amber
                    else -> DashColors.TextTertiary
                }
                val hsTitle = when {
                    hs.isConnectedToZeehoWifi -> hs.connectedSsid ?: "ZEEHO 热点已连接"
                    hs.savedSsid.isNotBlank() -> hs.savedSsid
                    else -> "备用热点快连（ZEEHO-*）"
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onOpenHotspotConfig)
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            StatusDot(hsDot, size = 7.dp)
                            Text(
                                hsTitle,
                                color = DashColors.TextPrimary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            Surface(
                                color = Color.White.copy(alpha = 0.06f),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    "热点",
                                    color = DashColors.TextSecondary,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            hs.statusText,
                            color = DashColors.TextSecondary,
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(start = 20.dp)
                        )
                    }
                    when {
                        hs.isSpecifierBound -> PillButton("断开", onDisconnectHotspot, color = DashColors.Red, filled = false)
                        hs.isRequestingInApp -> PillButton("取消", onDisconnectHotspot, color = DashColors.Amber, filled = false)
                        !hs.isConnectedToZeehoWifi -> PillButton("连接", onInAppConnectHotspot, color = DashColors.TextPrimary, filled = false)
                        else -> Pill("已就绪", DashColors.Green)
                    }
                }

                RowDivider(startInset = 16.dp)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        "编辑热点名 / 密码",
                        color = DashColors.TextSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier
                            .clip(DashShapes.Pill)
                            .clickable(onClick = onOpenHotspotConfig)
                            .padding(vertical = 2.dp)
                    )
                    Text(
                        "切回 P2P 免密直连 ›",
                        color = DashColors.TextPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier
                            .clip(DashShapes.Pill)
                            .clickable { onSelectLinkMode(LinkMode.WIFI_DIRECT_P2P) }
                            .padding(vertical = 2.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun DualTelemetryCards(
    state: DashboardUiState,
    onOpenController: () -> Unit,
    onOpenBattery: () -> Unit
) {
    val ctrlCfg = state.externalControllerConfig
    val ctrlConnected = state.controllerState.isConnected
    val ctrlDot = when (state.controllerState) {
        is ExternalControllerConnectionState.Connected -> DashColors.Green
        is ExternalControllerConnectionState.Scanning,
        is ExternalControllerConnectionState.Connecting,
        is ExternalControllerConnectionState.Reconnecting -> DashColors.Amber
        is ExternalControllerConnectionState.Error -> DashColors.Red
        ExternalControllerConnectionState.Disconnected -> DashColors.TextTertiary
    }
    val (ctrlMainVal, ctrlUnit) = if (ctrlConnected) {
        splitPower(state.controllerTelemetry.powerWatts)
    } else {
        "--" to "kW"
    }
    val ctrlFooterLeft = when (state.controllerState) {
        is ExternalControllerConnectionState.Connected -> "已直连"
        is ExternalControllerConnectionState.Connecting,
        is ExternalControllerConnectionState.Reconnecting -> "重连中"
        is ExternalControllerConnectionState.Error -> "连接异常"
        else -> if (ctrlCfg.isDeviceConfigured) "待机" else "未配置"
    }
    val ctrlFooterRight = if (ctrlConnected) {
        state.controllerTelemetry.speedKmh?.let {
            String.format(Locale.US, "%.0f km/h", dashboardDisplaySpeedKmh(it, state.maxScaleKmh))
        } ?: "0 km/h"
    } else {
        "点此设置"
    }

    val battery = state.resolvedBattery
    val bmsConnected = state.bmsState.isConnected || battery.hasAnyData
    val bmsDot = when {
        state.bmsState.isConnected || battery.sourceKind == BatterySourceKind.SMART_BMS -> DashColors.Green
        state.bmsState is com.zyfzsi.ninebotdash.core.bms.BMSConnectionState.Connecting ||
            state.bmsState is com.zyfzsi.ninebotdash.core.bms.BMSConnectionState.Reconnecting -> DashColors.Amber
        state.bmsState is com.zyfzsi.ninebotdash.core.bms.BMSConnectionState.Error -> DashColors.Red
        else -> DashColors.TextTertiary
    }
    val (bmsMainVal, bmsUnit) = when {
        battery.percent != null -> "${if (battery.isEstimated) "~" else ""}${battery.percent}" to "%"
        battery.voltageVolts != null -> String.format(Locale.US, "%.1f", battery.voltageVolts) to "V"
        else -> "--" to "%"
    }
    val bmsFooterLeft = battery.voltageVolts?.let { String.format(Locale.US, "%.1f V", it) }
        ?: if (state.bmsConfig.isDeviceConfigured) "待机" else "未配置"
    val bmsAmps = battery.bmsCurrentAmps ?: state.bmsTelemetry.currentAmps
    val bmsFooterRight = when {
        bmsAmps != null && bmsAmps.isFinite() -> String.format(Locale.US, "%.1f A", kotlin.math.abs(bmsAmps))
        bmsConnected -> "已直连"
        else -> "点此设置"
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SubGaugeCard(
            title = ctrlCfg.kind.displayName,
            dotColor = ctrlDot,
            mainValue = ctrlMainVal,
            unit = ctrlUnit,
            footerLeft = ctrlFooterLeft,
            footerRight = ctrlFooterRight,
            onClick = onOpenController,
            modifier = Modifier.weight(1f)
        )
        SubGaugeCard(
            title = state.bmsConfig.kind.displayName,
            dotColor = bmsDot,
            mainValue = bmsMainVal,
            unit = bmsUnit,
            footerLeft = bmsFooterLeft,
            footerRight = bmsFooterRight,
            onClick = onOpenBattery,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun SubGaugeCard(
    title: String,
    dotColor: Color,
    mainValue: String,
    unit: String,
    footerLeft: String,
    footerRight: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .liquidGlassSurface(DashShapes.Card)
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 15.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    title,
                    color = DashColors.TextSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Box(Modifier.size(7.dp).clip(CircleShape).background(dotColor))
            }
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    mainValue,
                    color = DashColors.TextPrimary,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    maxLines = 1
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    unit,
                    color = DashColors.TextSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
            }
            Box(Modifier.fillMaxWidth().height(1.dp).background(DashColors.Separator))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    footerLeft,
                    color = DashColors.TextSecondary,
                    fontSize = 11.5.sp,
                    fontFamily = FontFamily.Monospace,
                    maxLines = 1
                )
                Text(
                    footerRight,
                    color = DashColors.TextSecondary,
                    fontSize = 11.5.sp,
                    fontFamily = FontFamily.Monospace,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun PowertrainHealthStrip(state: DashboardUiState) {
    var expanded by remember { mutableStateOf(false) }
    val bms = state.bmsTelemetry
    val ctrl = state.controllerTelemetry
    val alerts = state.powertrainAlertConfig

    val maxCellV = bms.maxCellVolts
    val minCellV = bms.minCellVolts
    val deltaMv = bms.deltaCellMillivolts ?: if (maxCellV != null && minCellV != null) {
        ((maxCellV - minCellV) * 1000.0).toInt().coerceAtLeast(0)
    } else null
    val bmsTempC = bms.temperaturesC.filter { it.isFinite() && it in -40.0..140.0 }.maxOrNull()
        ?: bms.mosfetTempC?.takeIf { it.isFinite() && it in -40.0..140.0 }
    val ctrlTempC = ctrl.controllerTempC
    val motorTempC = ctrl.motorTempC

    val hasAnyMetric = maxCellV != null || minCellV != null || deltaMv != null ||
        bmsTempC != null || ctrlTempC != null || motorTempC != null

    val cellDeltaWarn = alerts.cellDeltaWarnMv
    val ctrlTempWarn = alerts.controllerTempWarnC
    val motorTempWarn = alerts.motorTempWarnC
    val batTempWarn = alerts.batteryTempWarnC

    val deltaColor = when {
        deltaMv == null -> DashColors.TextSecondary
        cellDeltaWarn != null && deltaMv >= cellDeltaWarn -> DashColors.Red
        deltaMv >= 80 -> DashColors.Red
        deltaMv >= 35 -> DashColors.Amber
        else -> DashColors.Green
    }
    val ctrlTempColor = when {
        ctrlTempC == null -> DashColors.TextSecondary
        ctrlTempWarn != null && ctrlTempC >= ctrlTempWarn -> DashColors.Red
        ctrlTempC >= 75 -> DashColors.Amber
        else -> DashColors.Cyan
    }
    val motorTempColor = when {
        motorTempC == null -> DashColors.TextSecondary
        motorTempWarn != null && motorTempC >= motorTempWarn -> DashColors.Red
        motorTempC >= 95 -> DashColors.Amber
        else -> DashColors.Cyan
    }
    val batTempColor = when {
        bmsTempC == null -> DashColors.TextSecondary
        batTempWarn != null && bmsTempC >= batTempWarn -> DashColors.Red
        bmsTempC >= 48.0 -> DashColors.Amber
        else -> DashColors.Green
    }

    val hasRedline = (deltaMv != null && cellDeltaWarn != null && deltaMv >= cellDeltaWarn) ||
        (ctrlTempC != null && ctrlTempWarn != null && ctrlTempC >= ctrlTempWarn) ||
        (motorTempC != null && motorTempWarn != null && motorTempC >= motorTempWarn) ||
        (bmsTempC != null && batTempWarn != null && bmsTempC >= batTempWarn)

    val compactSummary = buildList {
        ctrlTempC?.let { add("控 ${it}°") }
        motorTempC?.let { add("机 ${it}°") }
        bmsTempC?.let { add("电 ${it.toInt()}°") }
    }.joinToString(" · ").ifEmpty { if (hasAnyMetric) "点击展开详情" else "连接 BMS / 控制器后显示" }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .liquidGlassSurface(
                shape = DashShapes.Card,
                accentBorder = if (hasRedline) DashColors.Red else null
            )
            .clickable { expanded = !expanded }
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    if (hasRedline) Icons.Default.Warning else Icons.Default.Memory,
                    contentDescription = null,
                    tint = if (hasRedline) DashColors.Red else DashColors.Cyan,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    "三电与电芯健康",
                    color = DashColors.TextPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
                if (deltaMv != null) {
                    Surface(
                        color = deltaColor.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(999.dp)
                    ) {
                        Text(
                            "压差 ${deltaMv}mV",
                            color = deltaColor,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                }
                if (bms.balancingActive == true) {
                    Surface(
                        color = DashColors.Cyan.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(999.dp)
                    ) {
                        Text(
                            "均衡中",
                            color = DashColors.Cyan,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                Spacer(Modifier.weight(1f))
                Text(
                    compactSummary,
                    color = DashColors.TextSecondary,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Icon(
                    if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = if (expanded) "收起" else "展开",
                    tint = DashColors.TextTertiary,
                    modifier = Modifier.size(18.dp)
                )
            }

            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(top = 11.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        HealthMetricTile(
                            label = "单体最高",
                            value = maxCellV?.let { String.format(Locale.US, "%.3f V", it) } ?: "--",
                            accent = DashColors.TextPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        HealthMetricTile(
                            label = "单体最低",
                            value = minCellV?.let { String.format(Locale.US, "%.3f V", it) } ?: "--",
                            accent = DashColors.TextPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        HealthMetricTile(
                            label = "实时压差",
                            value = deltaMv?.let { "$it mV" } ?: "--",
                            accent = deltaColor,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        HealthMetricTile(
                            label = "控制器温度",
                            value = ctrlTempC?.let { "$it °C" } ?: "--",
                            accent = ctrlTempColor,
                            modifier = Modifier.weight(1f)
                        )
                        HealthMetricTile(
                            label = "电机温度",
                            value = motorTempC?.let { "$it °C" } ?: "--",
                            accent = motorTempColor,
                            modifier = Modifier.weight(1f)
                        )
                        HealthMetricTile(
                            label = "电池温度",
                            value = bmsTempC?.let { String.format(Locale.US, "%.0f °C", it) } ?: "--",
                            accent = batTempColor,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    val metaParts = buildList {
                        bms.cellCount?.let { add("${it}串") }
                        bms.remainingCapacityAh?.let { rem ->
                            val full = bms.designCapacityAh
                            if (full != null && full > 0.0) {
                                add(String.format(Locale.US, "余 %.1f/%.0fAh", rem, full))
                            } else {
                                add(String.format(Locale.US, "余 %.1fAh", rem))
                            }
                        }
                        bms.mosfetTempC?.let { add(String.format(Locale.US, "BMS MOS %.0f°C", it)) }
                        bms.cycleCount?.let { add("循环 ${it}次") }
                        ctrl.phaseACurrentAmps?.let { add(String.format(Locale.US, "相流 %.0fA", kotlin.math.abs(it))) }
                    }
                    if (metaParts.isNotEmpty()) {
                        Text(
                            metaParts.joinToString("  ·  "),
                            color = DashColors.TextTertiary,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            modifier = Modifier.padding(top = 2.dp, start = 2.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HealthMetricTile(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(DashShapes.Small)
            .background(DashColors.BgObsidian)
            .padding(horizontal = 9.dp, vertical = 7.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(label, color = DashColors.TextTertiary, fontSize = 10.5.sp, maxLines = 1)
        Text(
            value,
            color = accent,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
            maxLines = 1
        )
    }
}

@Composable
private fun ZeehoHotspotConfigDialog(
    state: com.zyfzsi.ninebotdash.stream.ZeehoHotspotState,
    onCaptureCurrentSsid: () -> String?,
    onParseQr: (String) -> com.zyfzsi.ninebotdash.stream.ZeehoQrProfile?,
    onSave: (ssid: String, passphrase: String, p2pMac: String, autoCast: Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var qrDraft by remember { mutableStateOf("") }
    var ssidDraft by remember(state.savedSsid) { mutableStateOf(state.savedSsid) }
    var passDraft by remember(state.savedPassphrase) { mutableStateOf(state.savedPassphrase) }
    var macDraft by remember(state.savedP2pMac) { mutableStateOf(state.savedP2pMac) }
    var autoCastDraft by remember(state.autoCastOnHotspot) { mutableStateOf(state.autoCastOnHotspot) }
    var tipText by remember { mutableStateOf<String?>(null) }
    var tipIsSuccess by remember { mutableStateOf(false) }

    val applyParsedQr: (String) -> Unit = { rawText ->
        val parsed = onParseQr(rawText)
        if (parsed != null) {
            if (parsed.ssid.isNotBlank()) ssidDraft = parsed.ssid
            if (parsed.password.isNotBlank()) passDraft = parsed.password
            if (parsed.p2pMac.isNotBlank()) macDraft = parsed.p2pMac
            tipIsSuccess = true
            tipText = "解析成功（${parsed.modelId.ifBlank { "AE5i" }}）：MAC=${parsed.p2pMac.ifBlank { "未含" }} · SSID=${parsed.ssid.ifBlank { "未含" }}"
        } else {
            tipIsSuccess = false
            tipText = "未能识别二维码内容，请确认已复制包含 ssid=... 或 mac=... 的完整文本"
        }
    }

    ModalCardDialog(
        onDismissRequest = onDismiss,
        dismissOnBackPress = true,
        dismissOnClickOutside = true,
        footer = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f).heightIn(min = 46.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, DashColors.CardBorder)
                ) {
                    Text("取消", color = DashColors.TextSecondary, fontSize = 14.sp)
                }
                Button(
                    onClick = { onSave(ssidDraft, passDraft, macDraft, autoCastDraft) },
                    modifier = Modifier.weight(1.4f).heightIn(min = 46.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = DashColors.Cyan, contentColor = DashColors.OnCyan)
                ) {
                    Text("保存并启用无感", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }
        }
    ) {
        Text("备用热点凭据（可选）", color = DashColors.TextPrimary, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(DashShapes.Small)
                .background(DashColors.CardSurfaceHigh)
                .border(1.dp, DashColors.CardBorder, DashShapes.Small)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Text("日常推荐使用首页「P2P 免密直连」", color = DashColors.TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 12.5.sp)
            Text("• 给 AE5i 通电后直接点首页扫描选 ZEEHO-XXXXXX 即可免密直连，无需填写密码。", color = DashColors.TextSecondary, fontSize = 11.5.sp, lineHeight = 16.sp)
            Text("• 仅需备用热点快连时，可从几何面板「投屏 → 手动连接」复制 SSID 与密码填在下方，或粘贴 wifiAddress 文本自动解析。", color = DashColors.TextSecondary, fontSize = 11.5.sp, lineHeight = 16.sp)
        }
        Button(
            onClick = {
                val cm = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as? android.content.ClipboardManager
                val clipText = cm?.primaryClip?.takeIf { it.itemCount > 0 }?.getItemAt(0)?.coerceToText(context)?.toString()?.trim().orEmpty()
                if (clipText.isBlank()) {
                    tipIsSuccess = false
                    tipText = "剪贴板为空，请先复制包含 ssid=... 或 mac=... 的 wifiAddress 文本"
                } else {
                    qrDraft = clipText
                    applyParsedQr(clipText)
                }
            },
            modifier = Modifier.fillMaxWidth().heightIn(min = 42.dp),
            shape = DashShapes.Small,
            colors = ButtonDefaults.buttonColors(containerColor = DashColors.CardSurfaceHigh, contentColor = DashColors.TextPrimary)
        ) {
            Text("从剪贴板解析 wifiAddress 文本", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
        }
        OutlinedTextField(
            value = qrDraft,
            onValueChange = { qrDraft = it },
            label = { Text("可选：粘贴 wifiAddress 参数串") },
            maxLines = 2,
            shape = DashShapes.Small,
            colors = dashTextFieldColors(),
            modifier = Modifier.fillMaxWidth()
        )
        if (qrDraft.isNotBlank()) {
            OutlinedButton(
                onClick = { applyParsedQr(qrDraft) },
                modifier = Modifier.fillMaxWidth(),
                shape = DashShapes.Small,
                border = BorderStroke(1.dp, DashColors.CardBorder)
            ) {
                Text("解析输入框内容", color = DashColors.TextPrimary, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
            }
        }
        if (tipText != null) {
            Text(tipText!!, color = if (tipIsSuccess) DashColors.Green else DashColors.Amber, fontSize = 11.5.sp)
        }
        OutlinedTextField(
            value = ssidDraft,
            onValueChange = { ssidDraft = it },
            label = { Text("ZEEHO 热点名称 SSID（如 ZEEHO-20315a）") },
            singleLine = true,
            shape = DashShapes.Small,
            colors = dashTextFieldColors(),
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = passDraft,
            onValueChange = { passDraft = it },
            label = { Text("热点密码（WPA2 至少 8 位）") },
            singleLine = true,
            shape = DashShapes.Small,
            colors = dashTextFieldColors(),
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = macDraft,
            onValueChange = { macDraft = it },
            label = { Text("可选：车机 P2P MAC（如 AA:BB:CC:DD:EE:FF）") },
            singleLine = true,
            shape = DashShapes.Small,
            colors = dashTextFieldColors(),
            modifier = Modifier.fillMaxWidth()
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                Text("自动连接并投屏", color = DashColors.TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                Text("靠近通电仪表后自动连上并开始 30 FPS 投屏", color = DashColors.TextSecondary, fontSize = 11.5.sp)
            }
            Switch(
                checked = autoCastDraft,
                onCheckedChange = { autoCastDraft = it },
                colors = SwitchDefaults.colors(checkedThumbColor = DashColors.OnCyan, checkedTrackColor = DashColors.Cyan)
            )
        }
    }
}

/* -------------------------------------------------------------------------- */
/*  Live telemetry tiles                                                       */
/* -------------------------------------------------------------------------- */

private fun splitPower(watts: Double?): Pair<String, String> {
    if (watts == null || !watts.isFinite()) return "--" to "W"
    val rounded = Math.round(watts)
    return if (kotlin.math.abs(rounded) >= 1000) {
        String.format(Locale.US, "%.1f", rounded / 1000.0) to "kW"
    } else {
        "$rounded" to "W"
    }
}

@Composable
private fun LiveTelemetrySection(state: DashboardUiState) {
    val bleOn = state.bleState.isConnected
    val ctrlOn = state.controllerState.isConnected
    if (!bleOn && !ctrlOn) return

    SectionHeader("实时数据") {
        Pill(if (bleOn) "车辆蓝牙" else state.externalControllerConfig.kind.shortBadge, DashColors.Cyan)
    }
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        if (bleOn) {
            val d = state.bleTelemetry
            val (pv, pu) = splitPower(d.powerWatts)
            val battery = state.resolvedBattery
            val rangeVal = d.preferredRangeKm(state.vehicleProfile.rangeMode)
            val (bv, bu) = when {
                battery.percent != null -> "${if (battery.isEstimated) "~" else ""}${battery.percent}" to "%"
                battery.voltageVolts != null -> String.format(Locale.US, "%.1f", battery.voltageVolts) to "V"
                else -> "--" to "%"
            }
            MetricTile("车速", d.speedKmh?.let { String.format(Locale.US, "%.1f", dashboardDisplaySpeedKmh(it, state.maxScaleKmh)) } ?: "--", Modifier.weight(1f), unit = "km/h", accent = DashColors.Cyan)
            MetricTile("功率", pv, Modifier.weight(1f), unit = pu)
            MetricTile(if (battery.isEstimated) "电量(估)" else "电量", bv, Modifier.weight(1f), unit = bu, accent = DashColors.Green)
            MetricTile("续航", rangeVal?.let { String.format(Locale.US, "%.1f", it) } ?: "--", Modifier.weight(1f), unit = "km")
        } else {
            val t = state.controllerTelemetry
            val (pv, pu) = splitPower(t.powerWatts)
            MetricTile("车速", t.speedKmh?.let { String.format(Locale.US, "%.1f", dashboardDisplaySpeedKmh(it, state.maxScaleKmh)) } ?: "--", Modifier.weight(1f), unit = "km/h", accent = DashColors.Cyan)
            MetricTile("功率", pv, Modifier.weight(1f), unit = pu)
            MetricTile("电压", t.packVoltageVolts?.let { String.format(Locale.US, "%.1f", it) } ?: "--", Modifier.weight(1f), unit = "V", accent = DashColors.Green)
        }
    }
    if (bleOn) {
        val d = state.bleTelemetry
        if (d.tirePressure.hasSamples || d.tripDistanceKm != null || d.tripDurationSec != null) {
            Spacer(Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (d.tirePressure.hasSamples) {
                    val fp = d.tirePressure.frontPressureBar?.let { String.format(Locale.US, "%.1f", it) } ?: "--"
                    val ft = d.tirePressure.frontTemperatureC?.let { String.format(Locale.US, "%.0f℃", it) } ?: ""
                    val rp = d.tirePressure.rearPressureBar?.let { String.format(Locale.US, "%.1f", it) } ?: "--"
                    val rt = d.tirePressure.rearTemperatureC?.let { String.format(Locale.US, "%.0f℃", it) } ?: ""
                    MetricTile("前轮胎压", fp, Modifier.weight(1f), unit = ft, accent = DashColors.Cyan)
                    MetricTile("后轮胎压", rp, Modifier.weight(1f), unit = rt, accent = DashColors.Cyan)
                }
                d.tripDistanceKm?.let { gDist ->
                    MetricTile("原车里程", String.format(Locale.US, "%.1f", gDist), Modifier.weight(1f), unit = "km", accent = DashColors.Green)
                }
                d.tripDurationSec?.let { gDur ->
                    val sec = kotlin.math.max(0, gDur.toInt())
                    val durStr = if (sec >= 3600) {
                        String.format(Locale.US, "%d:%02d:%02d", sec / 3600, (sec % 3600) / 60, sec % 60)
                    } else {
                        String.format(Locale.US, "%02d:%02d", sec / 60, sec % 60)
                    }
                    MetricTile("运行时长", durStr, Modifier.weight(1f), unit = "")
                }
            }
        }
    }
    if (bleOn && state.hasEverConnectedBle && state.bleProjectionTriggerEnabled) {
        Text(
            "自动开屏：${state.tftProjectionState.statusText}",
            color = if (state.tftProjectionState.isActiveOrStarting) DashColors.Green else DashColors.TextSecondary,
            fontSize = 12.sp,
            modifier = Modifier.padding(start = 4.dp)
        )
    }
}

/* -------------------------------------------------------------------------- */
/*  Vehicle & power rows                                                       */
/* -------------------------------------------------------------------------- */

@Composable
private fun BleRow(
    state: DashboardUiState,
    onToggleBle: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val color = when (state.bleState) {
        is NinebotBLEConnectionState.Connected -> DashColors.Green
        is NinebotBLEConnectionState.Connecting,
        is NinebotBLEConnectionState.Authenticating,
        is NinebotBLEConnectionState.Reconnecting -> DashColors.Amber
        is NinebotBLEConnectionState.KeyInvalid,
        is NinebotBLEConnectionState.Error -> DashColors.Red
        NinebotBLEConnectionState.Disconnected -> DashColors.Blue
    }
    val needsSetup = !state.hasValidBleCredentials && !state.isBleActive
    ListRow(
        title = "ZEEHO车辆蓝牙",
        subtitle = if (needsSetup) "与车辆配对后，手机会自动保存蓝牙凭证" else state.bleState.statusText,
        subtitleColor = when (state.bleState) {
            is NinebotBLEConnectionState.Connected -> DashColors.Green
            is NinebotBLEConnectionState.KeyInvalid, is NinebotBLEConnectionState.Error -> DashColors.Red
            else -> DashColors.TextSecondary
        },
        icon = Icons.Default.Bluetooth,
        iconTint = color,
        onClick = onOpenSettings
    ) {
        when {
            needsSetup -> PillButton("配对", onToggleBle)
            state.isBleActive -> PillButton("断开", onToggleBle, color = DashColors.Red, filled = false)
            else -> PillButton("连接", onToggleBle)
        }
    }
}

@Composable
private fun ExternalControllerRow(
    state: DashboardUiState,
    onToggleController: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val cfg = state.externalControllerConfig
    val color = when (state.controllerState) {
        is ExternalControllerConnectionState.Connected -> DashColors.Green
        is ExternalControllerConnectionState.Scanning,
        is ExternalControllerConnectionState.Connecting,
        is ExternalControllerConnectionState.Reconnecting -> DashColors.Amber
        is ExternalControllerConnectionState.Error -> DashColors.Red
        ExternalControllerConnectionState.Disconnected -> DashColors.Purple
    }
    ListRow(
        title = "外接控制器",
        titleBadge = { Pill(cfg.kind.displayName, DashColors.Purple) },
        subtitle = when {
            state.controllerState.isConnected -> state.controllerState.statusText
            !cfg.isDeviceConfigured -> "尚未选择控制器，点此扫描"
            !cfg.lastAutoSyncedSummary.isNullOrEmpty() -> "已同步：${cfg.lastAutoSyncedSummary}"
            else -> state.controllerState.statusText
        },
        subtitleColor = when (state.controllerState) {
            is ExternalControllerConnectionState.Connected -> DashColors.Green
            is ExternalControllerConnectionState.Error -> DashColors.Red
            else -> DashColors.TextSecondary
        },
        icon = Icons.Default.Memory,
        iconTint = color,
        onClick = onOpenSettings
    ) {
        when {
            !cfg.isDeviceConfigured && !state.isControllerActive -> PillButton("配置", onOpenSettings, filled = false)
            state.isControllerActive -> PillButton("断开", onToggleController, color = DashColors.Red, filled = false)
            else -> PillButton("连接", onToggleController)
        }
    }
}

@Composable
private fun BatteryRow(state: DashboardUiState, onOpen: () -> Unit) {
    val battery = state.resolvedBattery
    val (subtitle, color) = when {
        state.bmsConfig.enabled -> if (battery.sourceKind == BatterySourceKind.SMART_BMS) {
            "蓝牙 BMS/计量：${battery.summaryText}" to DashColors.Green
        } else {
            "蓝牙 BMS/计量：${state.bmsState.statusText}" to if (state.bmsState.isConnected) DashColors.Green else DashColors.Amber
        }
        state.batterySettings.xiaohaEnabled -> if (battery.sourceKind == BatterySourceKind.XIAOHA_BLE) {
            "小哈锂电：${battery.summaryText}" to DashColors.Green
        } else {
            "小哈锂电：等待电量广播…" to DashColors.Amber
        }
        state.bleState.isConnected -> if (battery.sourceKind == BatterySourceKind.NONE) {
            "已连车辆蓝牙，等待电量/电压回传…" to DashColors.Amber
        } else {
            battery.summaryText to DashColors.Green
        }
        battery.sourceKind == BatterySourceKind.NONE ->
            (if (state.dashboardModel.brand == DashboardBrand.ZEEHO) {
                "未接入（可连蓝牙 BMS/计量模块或小哈锂电）"
            } else {
                "未接入（可连车辆蓝牙、BMS/计量模块或小哈锂电）"
            }) to DashColors.TextSecondary
        else -> battery.summaryText to DashColors.TextSecondary
    }
    ListRow(
        title = "电量与电压",
        subtitle = subtitle,
        subtitleColor = color,
        titleBadge = if (battery.isEstimated) {
            { Pill("估算", DashColors.Amber) }
        } else {
            null
        },
        icon = Icons.Default.BatteryChargingFull,
        iconTint = DashColors.Green,
        onClick = onOpen
    )
}

/* -------------------------------------------------------------------------- */
/*  Tools                                                                      */
/* -------------------------------------------------------------------------- */

@Composable
private fun LogsRows(
    logs: List<String>,
    redactLogs: Boolean,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
    onToggleRedact: (Boolean) -> Unit,
    onExportFile: () -> Unit,
    onCopyAll: () -> Unit,
    onClear: () -> Unit
) {
    ListRow(
        title = "诊断日志",
        subtitle = "${logs.size} 条记录，${if (redactLogs) "已开启脱敏，可直接导出提交" else "默认未脱敏（完整原始日志，分享前请留意隐私）"}",
        icon = Icons.Default.Description,
        iconTint = DashColors.TextSecondary,
        onClick = onToggleExpand,
        showChevron = false
    ) {
        Icon(
            if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
            contentDescription = if (expanded) "收起" else "展开",
            tint = DashColors.TextTertiary
        )
    }
    AnimatedVisibility(visible = expanded, enter = expandVertically() + fadeIn(), exit = shrinkVertically() + fadeOut()) {
        Column(
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(DashShapes.Small)
                    .background(Color.White.copy(alpha = 0.04f))
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        "隐私脱敏（默认关闭）",
                        color = DashColors.TextPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        if (redactLogs) "已开启：自动隐藏 SN / MAC / 目的地 / IP，方便公开提交反馈"
                        else "默认关闭：保留完整原始报文与 IP 便于自查，公开分享前可开启脱敏",
                        color = if (redactLogs) DashColors.Cyan else DashColors.TextSecondary,
                        fontSize = 11.sp,
                        lineHeight = 14.sp
                    )
                }
                Switch(
                    checked = redactLogs,
                    onCheckedChange = onToggleRedact,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = DashColors.OnCyan,
                        checkedTrackColor = DashColors.Cyan
                    )
                )
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onExportFile,
                    modifier = Modifier.weight(1f).height(40.dp),
                    shape = DashShapes.Small,
                    colors = ButtonDefaults.buttonColors(containerColor = DashColors.Cyan, contentColor = DashColors.OnCyan),
                    contentPadding = PaddingValues(horizontal = 8.dp)
                ) {
                    Icon(Icons.Default.Share, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("导出", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                }
                OutlinedButton(
                    onClick = onCopyAll,
                    modifier = Modifier.weight(1f).height(40.dp),
                    shape = DashShapes.Small,
                    contentPadding = PaddingValues(horizontal = 8.dp)
                ) {
                    Icon(Icons.Default.ContentCopy, null, tint = DashColors.TextPrimary, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("复制", color = DashColors.TextPrimary, fontSize = 13.sp)
                }
                OutlinedButton(
                    onClick = onClear,
                    modifier = Modifier.weight(1f).height(40.dp),
                    shape = DashShapes.Small,
                    contentPadding = PaddingValues(horizontal = 8.dp),
                    border = BorderStroke(1.dp, DashColors.Red.copy(alpha = 0.45f))
                ) {
                    Icon(Icons.Default.Delete, null, tint = DashColors.Red, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("清空", color = DashColors.Red, fontSize = 13.sp)
                }
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .clip(DashShapes.Small)
                    .background(Color(0xFF07090D))
                    .verticalScroll(rememberScrollState())
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                val tail = if (logs.size > 120) logs.takeLast(120) else logs
                if (tail.isEmpty()) {
                    Text("暂无诊断日志", color = DashColors.TextSecondary, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                } else {
                    tail.forEach { line ->
                        Text(line, color = Color(0xDDE2E8F0), fontSize = 11.sp, fontFamily = FontFamily.Monospace, lineHeight = 15.sp)
                    }
                }
            }
        }
    }
}

/* -------------------------------------------------------------------------- */
/*  Bottom primary action (thumb zone)                                         */
/* -------------------------------------------------------------------------- */

@Composable
private fun StreamActionBar(state: DashboardUiState, onToggleStream: () -> Unit) {
    val connecting = (state.isAutoConnectingP2p || state.hotspotState.isRequestingInApp) && !state.isStreamingToNinebot
    val streaming = state.isStreamingToNinebot
    val container by animateColorAsState(
        when {
            streaming -> Color(0xFF231114)
            connecting -> DashColors.Amber
            else -> DashColors.Cyan
        },
        label = "ctaColor"
    )
    val content by animateColorAsState(
        when {
            streaming -> Color(0xFFFCA5A5)
            else -> DashColors.OnCyan
        },
        label = "ctaContent"
    )
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    0f to Color.Transparent,
                    0.45f to DashColors.BgObsidian.copy(alpha = 0.85f),
                    1f to DashColors.BgObsidian
                )
            )
            .navigationBarsPadding()
            .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 12.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .liquidGlassSurface(DashShapes.Pill)
                .padding(5.dp)
        ) {
            Button(
                onClick = onToggleStream,
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = DashShapes.Pill,
                border = if (streaming) BorderStroke(1.dp, DashColors.Red.copy(alpha = 0.52f)) else null,
                colors = ButtonDefaults.buttonColors(containerColor = container, contentColor = content)
            ) {
                if (connecting) {
                    CircularProgressIndicator(color = content, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(10.dp))
                    Text("正在连接仪表…", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Spacer(Modifier.width(8.dp))
                    Text("点击取消", fontSize = 12.sp, color = content.copy(alpha = 0.72f))
                } else {
                    Icon(
                        if (streaming) Icons.Default.Stop else Icons.Default.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(7.dp))
                    Text(
                        if (streaming) "停止投屏" else "开始投屏",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        letterSpacing = 0.4.sp
                    )
                }
            }
        }
    }
}

/* -------------------------------------------------------------------------- */
/*  Banners & dialogs                                                          */
/* -------------------------------------------------------------------------- */

@Composable
private fun UpdateNotificationBanner(
    release: AppReleaseInfo,
    onOpenReleasePage: () -> Unit,
    onDismiss: () -> Unit
) {
    Surface(
        color = DashColors.CardSurface,
        shape = DashShapes.Card,
        border = BorderStroke(1.dp, DashColors.Cyan.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 14.dp, end = 6.dp, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            IconTile(Icons.Default.SystemUpdate, DashColors.Cyan)
            Column(modifier = Modifier.weight(1f)) {
                Text("发现新版本 ${release.tagName}", color = DashColors.TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                Text("当前 v${BuildConfig.VERSION_NAME}", color = DashColors.TextSecondary, fontSize = 12.sp)
            }
            PillButton("更新", onOpenReleasePage)
            IconButton(onClick = onDismiss, modifier = Modifier.size(32.dp)) {
                Icon(Icons.Default.Close, contentDescription = "关闭更新提示", tint = DashColors.TextTertiary, modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
private fun HotThemeUpdateNotificationBanner(
    updates: Map<String, ThemeRegistryEntry>,
    isUpdating: Boolean,
    onUpdateAll: () -> Unit,
    onOpenThemes: () -> Unit,
    onDismiss: () -> Unit
) {
    val sorted = remember(updates) {
        updates.values.sortedBy { it.name.lowercase() }
    }
    val summaryText = remember(sorted) {
        when {
            sorted.isEmpty() -> ""
            sorted.size == 1 -> "${sorted.first().name} → v${sorted.first().version}"
            sorted.size == 2 -> sorted.joinToString("、") { "${it.name} v${it.version}" }
            else -> "${sorted.take(2).joinToString("、") { "${it.name} v${it.version}" }} 等 ${sorted.size} 个主题"
        }
    }
    Surface(
        color = DashColors.CardSurface,
        shape = DashShapes.Card,
        border = BorderStroke(1.dp, DashColors.Purple.copy(alpha = 0.42f))
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 14.dp, end = 6.dp, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            IconTile(Icons.Default.Palette, DashColors.Purple)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clickable(onClick = onOpenThemes)
            ) {
                Text(
                    "发现 ${sorted.size} 个主题有更新",
                    color = DashColors.TextPrimary,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                )
                Text(
                    summaryText,
                    color = DashColors.TextSecondary,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            PillButton(
                text = if (isUpdating) "更新中…" else "一键更新",
                onClick = { if (!isUpdating) onUpdateAll() }
            )
            IconButton(onClick = onDismiss, modifier = Modifier.size(32.dp)) {
                Icon(Icons.Default.Close, contentDescription = "关闭主题更新提示", tint = DashColors.TextTertiary, modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
private fun WelcomeNoticeDialog(
    onConfirm: () -> Unit
) {
    val steps = remember {
        listOf(
            Triple("1", "提醒：投屏前请先关闭官方 ZEEHO App", "官方 ZEEHO App 后台可能占用投屏端口 TCP 10930；如出现端口占用提示，从多任务后台划掉官方 App 再重试即可。"),
            Triple("2", "免扫码：首次扫描绑定一次，之后自动无感直连", "无需登录云账号也无需扫码：靠近通电的 AE5i 仪表点首页「扫描并绑定 ZEEHO 仪表」连接一次后，App 会自动记住车机 P2P MAC，后续打开即自动直连投屏。"),
            Triple("3", "控制器 / BMS 直读 + 30/60 FPS + 480/600 双分辨率", "首次扫描请允许附近设备与前台定位权限（用于 ColorOS Wi-Fi Direct 与蓝牙外设发现），首页可直接连接速牛控制器与蚂蚁保护板直读数据，默认 30 FPS（可选 60 FPS），内置 4 套核心主题，在线主题库支持 40 套原生双分辨率主题按需下载与热更新。")
        )
    }

    ModalCardDialog(
        onDismissRequest = onConfirm,
        dismissOnBackPress = true,
        dismissOnClickOutside = true,
        footer = {
            Button(
                onClick = onConfirm,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 50.dp),
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = DashColors.Cyan,
                    contentColor = DashColors.OnCyan
                )
            ) {
                Text(
                    "我已知晓，开始使用",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    textAlign = TextAlign.Center
                )
            }
        }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            IconTile(Icons.Default.VerifiedUser, DashColors.Cyan, size = 40.dp)
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text("欢迎使用 ZEE5Dash", color = DashColors.TextPrimary, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text("ZEEHO AE5i 6.2 寸专属投屏座舱（非官方 GPL-3.0 衍生版）", color = DashColors.TextSecondary, fontSize = 12.5.sp)
            }
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(DashColors.CardSurfaceHigh)
                    .clickable(role = Role.Button, onClick = onConfirm),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "关闭",
                    tint = DashColors.TextSecondary,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        Surface(
            color = DashColors.Amber.copy(alpha = 0.12f),
            shape = DashShapes.Inner,
            border = BorderStroke(1.dp, DashColors.Amber.copy(alpha = 0.40f))
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(Icons.Default.Warning, null, tint = DashColors.Amber, modifier = Modifier.size(18.dp).padding(top = 1.dp))
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("免费声明，谨防被骗", color = DashColors.Amber, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                    Text(
                        "本软件为基于开源项目 zyfzsi/NinebotDash（GPL-3.0）改编的ZEEHO AE5i 非官方衍生版，完全免费开源！切勿通过付费或倒卖渠道购买。",
                        color = DashColors.TextPrimary.copy(alpha = 0.9f),
                        fontSize = 12.5.sp,
                        lineHeight = 18.sp
                    )
                }
            }
        }

        Text("推荐投屏步骤", color = DashColors.TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            steps.forEach { (num, title, detail) ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        modifier = Modifier
                            .defaultMinSize(minWidth = 24.dp, minHeight = 24.dp)
                            .clip(CircleShape)
                            .background(DashColors.CyanMuted)
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(num, color = DashColors.Cyan, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(title, color = DashColors.TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                        Text(detail, color = DashColors.TextSecondary, fontSize = 12.5.sp, lineHeight = 18.sp)
                    }
                }
            }
        }

        Text(
            "模拟骑行默认关闭，如需在家预览仪表效果，可在首页「工具」中开启。",
            color = DashColors.TextTertiary,
            fontSize = 12.sp,
            lineHeight = 17.sp
        )
    }
}

@Composable
private fun LastRideSummaryCard(
    summary: ZeehoRideSummary,
    totalHistoryCount: Int,
    packSpecLabel: String,
    onOpenHistory: () -> Unit,
    onDismiss: () -> Unit
) {
    val grade = remember(summary, packSpecLabel) {
        com.zyfzsi.ninebotdash.core.telemetry.ZeehoRideGrader.evaluate(summary, packSpecLabel = packSpecLabel)
    }
    GroupCard {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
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
                        Icons.Default.Bolt,
                        contentDescription = null,
                        tint = DashColors.Cyan,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        "最近一次骑行",
                        color = DashColors.TextPrimary,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp
                    )
                    if (summary.finishedAtLabel.isNotBlank()) {
                        Text(
                            summary.finishedAtLabel,
                            color = DashColors.TextTertiary,
                            fontSize = 11.5.sp
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        color = DashColors.Cyan.copy(alpha = 0.14f),
                        shape = DashShapes.Pill,
                        border = BorderStroke(1.dp, DashColors.Cyan.copy(alpha = 0.42f)),
                        modifier = Modifier
                            .height(36.dp)
                            .clip(DashShapes.Pill)
                            .clickable(onClick = onOpenHistory)
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                if (totalHistoryCount > 0) "骑行记录 ($totalHistoryCount)" else "骑行记录",
                                color = DashColors.Cyan,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1
                            )
                        }
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(30.dp)
                    ) {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = "收起骑行战报",
                            tint = DashColors.TextTertiary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            RideGradeBanner(grade = grade)

            if (summary.endSocPercent != null || summary.endRangeKm != null) {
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
                    val socText = summary.endSocPercent?.let { "$it%" } ?: "--"
                    val rngText = summary.endRangeKm?.let { String.format(Locale.US, "约 %.0f km", it) } ?: "--"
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
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                RideSummaryStatCell(
                    label = "本次里程",
                    value = String.format(Locale.US, "%.1f km", summary.distanceKm),
                    accent = DashColors.Cyan,
                    modifier = Modifier.weight(1f)
                )
                RideSummaryStatCell(
                    label = "骑行极速",
                    value = String.format(Locale.US, "%.0f km/h", summary.maxSpeedKmh),
                    accent = DashColors.TextPrimary,
                    modifier = Modifier.weight(1f)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                RideSummaryStatCell(
                    label = "峰值功率",
                    value = TelemetrySnapshot.formatPower(summary.peakPowerWatts),
                    accent = DashColors.Amber,
                    modifier = Modifier.weight(1f)
                )
                RideSummaryStatCell(
                    label = "消耗能量",
                    value = String.format(Locale.US, "%.0f Wh", summary.consumedWh),
                    accent = DashColors.Green,
                    modifier = Modifier.weight(1f)
                )
            }
            if (summary.hardAccelCount > 0 || summary.hardBrakeCount > 0 || summary.peakAccelG != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val accelText = if (summary.peakAccelG != null) {
                        "${summary.hardAccelCount} 次 · ${String.format(Locale.US, "%.2fG", summary.peakAccelG)}"
                    } else {
                        "${summary.hardAccelCount} 次"
                    }
                    RideSummaryStatCell(
                        label = "急加速 / 推背",
                        value = accelText,
                        accent = DashColors.Purple,
                        modifier = Modifier.weight(1f)
                    )
                    RideSummaryStatCell(
                        label = "急刹",
                        value = "${summary.hardBrakeCount} 次",
                        accent = if (summary.hardBrakeCount >= 3) DashColors.Red else DashColors.Green,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            val rideRateText = summary.rideWhPerKm?.let { String.format(Locale.US, "%.1f Wh/km", it) } ?: "--"
            val learnedText = String.format(Locale.US, "%.1f Wh/km", summary.learnedWhPerKm)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(DashShapes.Small)
                    .background(DashColors.BgObsidian)
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Text(
                    "本次电耗 $rideRateText  ·  记忆基准 $learnedText",
                    color = DashColors.TextSecondary,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 12.sp
                )
            }
        }
    }
}

@Composable
private fun RideSummaryStatCell(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(DashShapes.Small)
            .background(DashColors.BgObsidian)
            .padding(horizontal = 12.dp, vertical = 9.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(label, color = DashColors.TextTertiary, fontSize = 11.sp)
        Text(
            value,
            color = accent,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            maxLines = 1
        )
    }
}

