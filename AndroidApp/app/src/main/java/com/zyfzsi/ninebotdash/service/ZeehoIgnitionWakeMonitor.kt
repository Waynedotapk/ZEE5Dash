// Copyright (c) 2026 ZEEHODash Contributors (derived from zyfzsi/NinebotDash, GPL-3.0-only)
// SPDX-License-Identifier: GPL-3.0-only

package com.zyfzsi.ninebotdash.service

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanFilter
import android.bluetooth.le.ScanResult
import android.bluetooth.le.ScanSettings
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.wifi.WifiManager
import android.os.Build
import android.os.Handler
import android.os.ParcelUuid
import android.os.PowerManager
import android.os.SystemClock
import androidx.core.content.ContextCompat
import com.zyfzsi.ninebotdash.ble.AndroidBleTransport
import com.zyfzsi.ninebotdash.stream.NinebotP2pManager
import java.util.Locale
import java.util.UUID

/**
 * Hardware-filtered BLE standby monitor for universal ZEEHO AE5i power-on auto-wake casting.
 *
 * Android 8.1–17 / ColorOS safeguards:
 * - Always passes a non-empty [List] of explicit [ScanFilter]s so the Bluetooth controller chip
 *   keeps delivering matching advertisements while the phone screen is locked in a pocket.
 * - Cycles the scan every 20 minutes to avoid Android's silent 30-minute `BleAppScanStats` cutoff.
 * - Holds ZERO permanent CPU WakeLock while idling; acquires only a short 45-second hand-off
 *   WakeLock at the exact moment ignition is detected so ColorOS cannot freeze the CPU before
 *   Wi-Fi Direct forms the group.
 */
class ZeehoIgnitionWakeMonitor(
    context: Context,
    private val mainHandler: Handler
) {
    companion object {
        private const val SCAN_REFRESH_INTERVAL_MS = 20L * 60L * 1000L
        private const val PERIODIC_TICK_INTERVAL_MS = 5_000L
        private const val BOOT_RETRY_DELAY_MS = 1_200L
        private const val HANDOFF_WAKELOCK_MS = 45_000L
        private val EASYCONN_PARCEL_UUID = ParcelUuid(UUID.fromString(ZeehoIgnitionWakePolicy.EASYCONN_BLE_SERVICE_UUID))
    }

    data class WakeConfig(
        val enabled: Boolean = false,
        val isZeehoP2pMode: Boolean = false,
        val isDemoMode: Boolean = false,
        val savedP2pName: String? = null,
        val savedP2pMac: String? = null,
        val savedHotspotSsid: String? = null,
        val companionAssociated: Boolean = false,
        val controllerAssistEnabled: Boolean = false,
        val controllerEnabled: Boolean = false,
        val controllerKindName: String = "外接控制器",
        val controllerMac: String? = null,
        val bmsEnabled: Boolean = false,
        val bmsKindName: String = "蓝牙 BMS",
        val isStreaming: Boolean = false,
        val isP2pGroupFormed: Boolean = false,
        val isP2pConnecting: Boolean = false,
        val isStreamConnected: Boolean = false,
        val isControllerConnected: Boolean = false,
        val isBmsConnected: Boolean = false
    ) {
        val effectiveControllerWakeEnabled: Boolean
            get() = controllerAssistEnabled && controllerEnabled

        val effectiveBmsWakeEnabled: Boolean
            get() = controllerAssistEnabled && bmsEnabled

        val hasAnyWakeTarget: Boolean
            get() = !savedP2pName.isNullOrBlank() ||
                !savedP2pMac.isNullOrBlank() ||
                !savedHotspotSsid.isNullOrBlank() ||
                companionAssociated ||
                (effectiveControllerWakeEnabled && !controllerMac.isNullOrBlank())

        val shouldKeepStandbyService: Boolean
            get() = enabled && isZeehoP2pMode && !isDemoMode && hasAnyWakeTarget
    }

    private val appContext = context.applicationContext
    private val stateMachine = ZeehoIgnitionWakeStateMachine()

    private var config = WakeConfig()
    private var activeScanCallback: ScanCallback? = null
    private var activeFilterSignature: String? = null
    private var btReceiverRegistered = false
    private var handoffWakeLock: PowerManager.WakeLock? = null
    private var handoffWifiLock: WifiManager.WifiLock? = null

    var onWakeTriggered: ((sourceLabel: String) -> Unit)? = null
    var onBootRetryRequested: ((attempt: Int) -> Unit)? = null
    var onAutoStopToStandby: (() -> Unit)? = null
    var onLog: ((String) -> Unit)? = null

    val isStandbyScanActive: Boolean
        get() = activeScanCallback != null

    @Volatile
    var lastHeadUnitBleSeenMs: Long = 0L
        private set

    private val btStateReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action == BluetoothAdapter.ACTION_STATE_CHANGED) {
                mainHandler.post { syncScannerOnMain(forceRestart = false) }
            }
        }
    }

    private val scanRefreshRunnable = Runnable {
        if (activeScanCallback != null) {
            onLog?.invoke("上电待机 BLE 硬件过滤扫描例行刷新（防止系统 30 分钟超时休眠）")
            syncScannerOnMain(forceRestart = true)
        }
    }

    private val bootRetryRunnable = Runnable {
        val cfg = config
        if (!cfg.shouldKeepStandbyService || cfg.isStreaming || cfg.isP2pGroupFormed) return@Runnable
        acquireHandoffWakeLock()
        onBootRetryRequested?.invoke(stateMachine.bootRetryCount)
    }

    private val periodicTickRunnable = object : Runnable {
        override fun run() {
            val cfg = config
            if (!cfg.shouldKeepStandbyService && !cfg.isStreaming) return
            val action = stateMachine.evaluatePeriodicTick(
                nowMs = SystemClock.elapsedRealtime(),
                isStreaming = cfg.isStreaming,
                isP2pGroupFormed = cfg.isP2pGroupFormed,
                isStreamConnected = cfg.isStreamConnected,
                isControllerConnected = cfg.isControllerConnected,
                autoWakeEnabled = cfg.enabled && cfg.isZeehoP2pMode && !cfg.isDemoMode
            )
            when (action) {
                ZeehoIgnitionWakeStateMachine.TickAction.NONE -> Unit
                ZeehoIgnitionWakeStateMachine.TickAction.REARMED_AFTER_POWER_OFF -> {
                    releaseHandoffWakeLock()
                    onLog?.invoke("检测到车辆已断电静默，上电自动唤醒已重新就绪（等待下次车辆上电）")
                }
                ZeehoIgnitionWakeStateMachine.TickAction.AUTO_STOP_STREAM_TO_STANDBY -> {
                    releaseHandoffWakeLock()
                    onAutoStopToStandby?.invoke()
                }
            }
            mainHandler.postDelayed(this, PERIODIC_TICK_INTERVAL_MS)
        }
    }

    fun updateConfig(next: WakeConfig) {
        mainHandler.post {
            config = next
            if (next.shouldKeepStandbyService) {
                ensureBtReceiverRegistered()
            }
            if (next.isStreamConnected) {
                stateMachine.onStreamConnected(SystemClock.elapsedRealtime())
                releaseHandoffWakeLock()
            }
            syncScannerOnMain(forceRestart = false)
            syncPeriodicTickOnMain()
        }
    }

    fun onExternalWakeSignal(sourceLabel: String) {
        mainHandler.post {
            lastHeadUnitBleSeenMs = SystemClock.elapsedRealtime()
            handleIgnitionSignal(sourceLabel)
        }
    }

    fun onControllerConnected(controllerName: String) {
        mainHandler.post {
            if (!config.effectiveControllerWakeEnabled) return@post
            handleIgnitionSignal("已绑控制器 $controllerName 上线")
        }
    }

    fun onBmsTelemetry(bmsName: String, dischargePowerWatts: Double?) {
        mainHandler.post {
            val cfg = config
            if (ZeehoIgnitionWakePolicy.isBmsDischargeWakeActive(
                    bmsEnabled = cfg.effectiveBmsWakeEnabled,
                    bmsConnected = cfg.isBmsConnected,
                    controllerConnected = cfg.isControllerConnected,
                    dischargePowerWatts = dischargePowerWatts
                )
            ) {
                val watts = dischargePowerWatts?.toInt() ?: 0
                handleIgnitionSignal("$bmsName 放电负载 ${watts}W")
            }
        }
    }

    fun onStreamConnected() {
        mainHandler.post {
            mainHandler.removeCallbacks(bootRetryRunnable)
            val now = SystemClock.elapsedRealtime()
            lastHeadUnitBleSeenMs = now
            stateMachine.onStreamConnected(now)
            releaseHandoffWakeLock()
        }
    }

    fun onManualStop() {
        mainHandler.post {
            mainHandler.removeCallbacks(bootRetryRunnable)
            stateMachine.onManualStop(SystemClock.elapsedRealtime())
            releaseHandoffWakeLock()
        }
    }

    fun onP2pReconnectFailed() {
        mainHandler.post {
            val cfg = config
            val shouldRetry = stateMachine.onP2pReconnectFailed(
                nowMs = SystemClock.elapsedRealtime(),
                canTrigger = cfg.shouldKeepStandbyService,
                isStreaming = cfg.isStreaming
            )
            if (shouldRetry) {
                acquireHandoffWakeLock()
                mainHandler.removeCallbacks(bootRetryRunnable)
                mainHandler.postDelayed(bootRetryRunnable, BOOT_RETRY_DELAY_MS)
            } else {
                releaseHandoffWakeLock()
            }
        }
    }

    fun onHeadUnitDisconnected() {
        mainHandler.post {
            mainHandler.removeCallbacks(bootRetryRunnable)
            stateMachine.onHeadUnitDisconnected(SystemClock.elapsedRealtime())
            releaseHandoffWakeLock()
        }
    }

    fun resetLatch() {
        mainHandler.post {
            mainHandler.removeCallbacks(bootRetryRunnable)
            stateMachine.resetLatch()
        }
    }

    /** Completely shuts down standby scanning, timers, and temporary handoff locks (e.g. when app is swiped away). */
    fun stopCompletely() {
        mainHandler.post {
            config = WakeConfig()
            mainHandler.removeCallbacks(bootRetryRunnable)
            mainHandler.removeCallbacks(periodicTickRunnable)
            stopScanOnMain()
            stateMachine.resetLatch()
            releaseHandoffWakeLock()
        }
    }

    private fun handleIgnitionSignal(sourceLabel: String) {
        val cfg = config
        val triggered = stateMachine.onSignalObserved(
            nowMs = SystemClock.elapsedRealtime(),
            canTrigger = cfg.shouldKeepStandbyService,
            isStreaming = cfg.isStreaming,
            isP2pConnecting = cfg.isP2pConnecting
        )
        if (triggered) {
            acquireHandoffWakeLock()
            onWakeTriggered?.invoke(sourceLabel)
        }
    }

    private fun ensureBtReceiverRegistered() {
        if (btReceiverRegistered) return
        val filter = IntentFilter(BluetoothAdapter.ACTION_STATE_CHANGED)
        runCatching {
            ContextCompat.registerReceiver(appContext, btStateReceiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED)
            btReceiverRegistered = true
        }
    }

    private fun syncPeriodicTickOnMain() {
        mainHandler.removeCallbacks(periodicTickRunnable)
        if (config.shouldKeepStandbyService || config.isStreaming) {
            mainHandler.postDelayed(periodicTickRunnable, PERIODIC_TICK_INTERVAL_MS)
        }
    }

    @SuppressLint("MissingPermission")
    private fun syncScannerOnMain(forceRestart: Boolean) {
        val cfg = config
        val needScan = cfg.shouldKeepStandbyService && (!cfg.isStreaming || !cfg.isP2pGroupFormed)
        if (!needScan) {
            stopScanOnMain()
            return
        }
        if (!AndroidBleTransport.hasPermissions(appContext)) {
            stopScanOnMain()
            return
        }
        val btManager = appContext.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
        val adapter = btManager?.adapter
        if (adapter == null || !adapter.isEnabled) {
            stopScanOnMain()
            return
        }
        val scanner = adapter.bluetoothLeScanner ?: run {
            stopScanOnMain()
            return
        }

        val filters = buildScanFilters(cfg)
        if (filters.isEmpty()) {
            stopScanOnMain()
            return
        }
        // Hardware ScanFilters are non-empty and chip-offloaded; BALANCED keeps CPU asleep
        // while cutting worst-case ignition BLE capture latency from ~5.1s down to <1.0s.
        val scanMode = ScanSettings.SCAN_MODE_BALANCED
        val signature = buildString {
            append(scanMode).append('|')
            append(cfg.savedP2pName.orEmpty()).append('|')
            append(cfg.savedP2pMac.orEmpty()).append('|')
            append(cfg.savedHotspotSsid.orEmpty()).append('|')
            append(cfg.companionAssociated).append('|')
            append(cfg.effectiveControllerWakeEnabled).append('|')
            append(cfg.controllerMac.orEmpty())
        }
        if (!forceRestart && activeScanCallback != null && activeFilterSignature == signature) {
            return
        }

        stopScanOnMain()
        val cb = object : ScanCallback() {
            override fun onScanResult(callbackType: Int, result: ScanResult) {
                mainHandler.post { handleScanResultOnMain(result) }
            }

            override fun onBatchScanResults(results: MutableList<ScanResult>) {
                mainHandler.post { results.forEach { handleScanResultOnMain(it) } }
            }

            override fun onScanFailed(errorCode: Int) {
                mainHandler.post {
                    if (activeScanCallback === this) {
                        activeScanCallback = null
                        activeFilterSignature = null
                        onLog?.invoke("上电待机 BLE 扫描异常 (code=$errorCode)，将在下次状态变化时重试")
                    }
                }
            }
        }
        val settings = ScanSettings.Builder()
            .setScanMode(scanMode)
            .build()
        runCatching {
            scanner.startScan(filters, settings, cb)
            activeScanCallback = cb
            activeFilterSignature = signature
            mainHandler.removeCallbacks(scanRefreshRunnable)
            mainHandler.postDelayed(scanRefreshRunnable, SCAN_REFRESH_INTERVAL_MS)
        }.onFailure {
            activeScanCallback = null
            activeFilterSignature = null
            onLog?.invoke("启动上电待机 BLE 过滤扫描失败：${it.message ?: it.javaClass.simpleName}")
        }
    }

    @SuppressLint("MissingPermission")
    private fun stopScanOnMain() {
        mainHandler.removeCallbacks(scanRefreshRunnable)
        val cb = activeScanCallback ?: return
        activeScanCallback = null
        activeFilterSignature = null
        val btManager = appContext.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
        runCatching { btManager?.adapter?.bluetoothLeScanner?.stopScan(cb) }
    }

    private fun buildScanFilters(cfg: WakeConfig): List<ScanFilter> {
        val out = ArrayList<ScanFilter>(4)
        val p2pName = cfg.savedP2pName?.trim().orEmpty()
        if (p2pName.length >= 4) {
            out.add(ScanFilter.Builder().setDeviceName(p2pName).build())
        }
        val hsSsid = cfg.savedHotspotSsid?.trim().orEmpty()
        if (hsSsid.length >= 4 && !hsSsid.equals(p2pName, ignoreCase = true)) {
            out.add(ScanFilter.Builder().setDeviceName(hsSsid).build())
        }
        if (p2pName.isNotEmpty() || !cfg.savedP2pMac.isNullOrBlank() || hsSsid.isNotEmpty() || cfg.companionAssociated) {
            out.add(ScanFilter.Builder().setServiceUuid(EASYCONN_PARCEL_UUID).build())
        }
        val ctrlMac = cfg.controllerMac?.trim()?.uppercase(Locale.US).orEmpty()
        if (cfg.effectiveControllerWakeEnabled && BluetoothAdapter.checkBluetoothAddress(ctrlMac)) {
            out.add(ScanFilter.Builder().setDeviceAddress(ctrlMac).build())
        }
        return out
    }

    @SuppressLint("MissingPermission")
    private fun handleScanResultOnMain(result: ScanResult) {
        val cfg = config
        if (!cfg.shouldKeepStandbyService) return
        val advMac = result.device?.address
        val advName = result.scanRecord?.deviceName?.takeIf { it.isNotBlank() }
            ?: runCatching { result.device?.name }.getOrNull()
        val uuids = result.scanRecord?.serviceUuids
            ?.map { it.uuid.toString().uppercase(Locale.US) }
            ?.toSet()
            ?: emptySet()
        if (ZeehoIgnitionWakePolicy.matchesHeadUnitBleAdvertisement(
                savedP2pName = cfg.savedP2pName,
                savedP2pMac = cfg.savedP2pMac,
                advName = advName,
                advMac = advMac,
                serviceUuidsUpper = uuids,
                macMatcher = NinebotP2pManager::macMatchesVehicleBle
            )
        ) {
            lastHeadUnitBleSeenMs = SystemClock.elapsedRealtime()
            handleIgnitionSignal("车机仪表 ${advName ?: cfg.savedP2pName ?: "ZEEHO"} 亮屏广播")
            return
        }
        if (ZeehoIgnitionWakePolicy.matchesBoundControllerAdvertisement(
                controllerEnabled = cfg.effectiveControllerWakeEnabled,
                preferredControllerMac = cfg.controllerMac,
                advMac = advMac
            )
        ) {
            handleIgnitionSignal("控制器 ${cfg.controllerKindName} 补充广播")
        }
    }

    private fun acquireHandoffWakeLock() {
        val pm = appContext.getSystemService(Context.POWER_SERVICE) as? PowerManager
        if (pm != null) {
            val wl = handoffWakeLock ?: pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "ZEEHODash::AutoWakeHandOff").apply {
                setReferenceCounted(false)
                handoffWakeLock = this
            }
            runCatching { wl.acquire(HANDOFF_WAKELOCK_MS) }
        }
        val wm = appContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
        if (wm != null) {
            val wfl = handoffWifiLock ?: run {
                val mode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    WifiManager.WIFI_MODE_FULL_LOW_LATENCY
                } else {
                    @Suppress("DEPRECATION")
                    WifiManager.WIFI_MODE_FULL_HIGH_PERF
                }
                wm.createWifiLock(mode, "ZEEHODash::AutoWakeWifiLock").apply {
                    setReferenceCounted(false)
                    handoffWifiLock = this
                }
            }
            if (!wfl.isHeld) {
                runCatching { wfl.acquire() }
            }
        }
    }

    private fun releaseHandoffWakeLock() {
        runCatching { handoffWakeLock?.takeIf { it.isHeld }?.release() }
        runCatching { handoffWifiLock?.takeIf { it.isHeld }?.release() }
    }
}
