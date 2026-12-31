// Copyright (c) 2026 AE5iDash Contributors (derived from zyfzsi/NinebotDash, GPL-3.0-only)
// Created on 2026-12-24 for AE5iDash (unofficial ZEEHO AE5i derivative, GPL-3.0-only).
// SPDX-License-Identifier: GPL-3.0-only
// Licensed under the GNU General Public License v3.0 with additional terms under Section 7 (see NOTICE).

package com.zyfzsi.ninebotdash.stream

import android.content.Context
import android.net.ConnectivityManager
import android.net.LinkProperties
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.net.wifi.WifiInfo
import android.net.wifi.WifiManager
import android.net.wifi.WifiNetworkSpecifier
import android.net.wifi.WifiNetworkSuggestion
import android.os.Build
import android.os.PatternMatcher
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.net.Inet4Address
import java.net.URLDecoder
import java.util.Locale

data class ZeehoQrProfile(
    val modelId: String,
    val ssid: String,
    val password: String,
    val p2pMac: String,
    val serial: String
)

data class ZeehoHotspotState(
    val savedSsid: String = "",
    val savedPassphrase: String = "",
    val savedP2pMac: String = "",
    val autoCastOnHotspot: Boolean = true,
    val suggestionRegistered: Boolean = false,
    val isRequestingInApp: Boolean = false,
    val isConnectedToZeehoWifi: Boolean = false,
    val isSpecifierBound: Boolean = false,
    val connectedSsid: String? = null,
    val connectedLocalIp: String? = null,
    val statusText: String = "未导入ZEEHO二维码/热点凭据（支持匹配 ZEEHO- 热点）"
)

/**
 * Seamless Android 10+ Wi-Fi hotspot manager for ZEEHO AE5i 6.2-inch dashboards:
 * 1. Registers saved AE5i SSID + passphrase via [WifiNetworkSuggestion] so Android OS can auto-join
 *    the dashboard hotspot in the background whenever the bike powers on.
 * 2. Monitors active Wi-Fi connections via [ConnectivityManager.NetworkCallback] and automatically
 *    triggers casting as soon as a saved or `ZEEHO-` hotspot becomes available.
 * 3. Supports in-app [WifiNetworkSpecifier] binding WITHOUT `NET_CAPABILITY_INTERNET`, letting users
 *    connect inside ZEEHODash in one tap while keeping 4G/5G cellular active for Amap navigation.
 */
class ZeehoHotspotAutoConnector(context: Context) {

    companion object {
        private const val PREFS_NAME = "ninebotdash_prefs"
        private const val LEGACY_PREFS_NAME = "ae5idash_prefs"
        private const val KEY_SSID = "ae5i_hotspot_ssid"
        private const val KEY_PASS = "ae5i_hotspot_passphrase"
        private const val KEY_P2P_MAC = "ae5i_p2p_mac"
        private const val KEY_AUTO_CAST = "ae5i_hotspot_auto_cast"
        private const val KEY_SUGGESTION_OK = "ae5i_hotspot_suggestion_ok"
        private val MAC_REGEX = Regex("^(?:[0-9A-F]{2}:){5}[0-9A-F]{2}$")

        fun normalizeMac(raw: String?): String {
            val norm = raw?.trim()?.replace('-', ':')?.uppercase(Locale.US).orEmpty()
            return if (MAC_REGEX.matches(norm)) norm else ""
        }

        /**
         * Parses ZEEHO MotoPlay casting QR / `wifiAddress` payload (aligned with `lswlc33/zeeho-dashboard-next`
         * `CastProfile.java`), e.g. `?v=1&action=9&modelId=AE5I&ssid=...&pwd=...&mac=...&sn=...`.
         */
        fun parseZeehoQrPayload(raw: String?): ZeehoQrProfile? {
            val trimmed = raw?.trim().orEmpty()
            if (trimmed.isEmpty() || trimmed.length > 4096) return null
            val query = trimmed.indexOf('?').let { idx -> if (idx >= 0) trimmed.substring(idx + 1) else trimmed }
            val map = LinkedHashMap<String, String>()
            for (seg in query.split('&', ';', '\n', '\r')) {
                val eq = seg.indexOf('=')
                if (eq <= 0) continue
                val k = decodeQueryPart(seg.substring(0, eq)).trim().lowercase(Locale.US)
                val v = decodeQueryPart(seg.substring(eq + 1)).trim()
                if (k.isNotEmpty() && v.isNotEmpty()) map[k] = v
            }
            fun pick(vararg keys: String): String = keys.firstNotNullOfOrNull { map[it] }.orEmpty()
            val ssid = normalizeSsid(pick("ssid"))
            val pwd = pick("pwd", "password")
            val mac = normalizeMac(pick("mac", "p2pmac", "p2p_mac"))
            val modelId = pick("modelid", "model_id", "channel")
            val serial = pick("sn", "serial")
            if (ssid.isEmpty() && mac.isEmpty()) return null
            return ZeehoQrProfile(
                modelId = modelId,
                ssid = ssid,
                password = pwd,
                p2pMac = mac,
                serial = serial
            )
        }

        private fun decodeQueryPart(s: String): String =
            runCatching { URLDecoder.decode(s.replace('+', ' '), "UTF-8") }.getOrDefault(s)

        fun normalizeSsid(raw: String?): String {
            val trimmed = raw?.trim().orEmpty()
            val unquoted = if (trimmed.length >= 2 && trimmed.startsWith("\"") && trimmed.endsWith("\"")) {
                trimmed.substring(1, trimmed.length - 1)
            } else {
                trimmed
            }
            return if (unquoted.equals("<unknown ssid>", ignoreCase = true)) "" else unquoted
        }

        fun looksLikeZeehoSsid(ssid: String?): Boolean {
            val u = normalizeSsid(ssid).uppercase()
            if (u.isEmpty()) return false
            return u.startsWith("ZEEHO") ||
                u.contains("ZEEHO") ||
                u.startsWith("AE5") ||
                u.startsWith("CFMOTO") ||
                u.startsWith("MOTOPLAY")
        }

        /**
         * Strictly matches passive Wi-Fi SSIDs (aligned with `zeeho-dashboard-next` `CastP2pLink`):
         * - Unknown / blank SSIDs NEVER match (prevents hijacking unrelated `192.168.0.x` routers).
         * - When [savedSsid] is configured, only that exact SSID matches (case-insensitive).
         * - Otherwise, only explicit ZEEHO/AE5/CFMOTO/MotoPlay prefixes match.
         */
        fun shouldMatchPassiveWifi(savedSsid: String, currentSsid: String?): Boolean {
            val cleanCurrent = normalizeSsid(currentSsid)
            if (cleanCurrent.isEmpty()) return false
            val cleanSaved = normalizeSsid(savedSsid)
            return if (cleanSaved.isNotEmpty()) {
                cleanCurrent.equals(cleanSaved, ignoreCase = true)
            } else {
                looksLikeZeehoSsid(cleanCurrent)
            }
        }
    }

    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val cm = appContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
    private val wifiManager = appContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager

    private val lock = Any()
    @Volatile private var passiveCallback: ConnectivityManager.NetworkCallback? = null
    @Volatile private var specifierCallback: ConnectivityManager.NetworkCallback? = null
    @Volatile private var activeSpecifierNetwork: Network? = null
    @Volatile private var activeMatchedWifiNetwork: Network? = null
    @Volatile private var passiveNotifiedNetwork: Network? = null
    @Volatile private var specifierNotifiedNetwork: Network? = null
    @Volatile private var pendingAutoStartAfterSpecifier: Boolean = false

    private val _state = MutableStateFlow(loadInitialState())
    val state: StateFlow<ZeehoHotspotState> = _state.asStateFlow()

    var onLog: ((String) -> Unit)? = null
    var onZeehoHotspotAvailable: ((network: Network, localIp: String?, ssid: String?, autoStartStream: Boolean, fromExplicitRequest: Boolean) -> Unit)? = null
    var onZeehoHotspotLost: (() -> Unit)? = null

    private fun loadInitialState(): ZeehoHotspotState {
        if (!prefs.contains(KEY_SSID) && !prefs.contains(KEY_P2P_MAC)) {
            val legacy = appContext.getSharedPreferences(LEGACY_PREFS_NAME, Context.MODE_PRIVATE)
            if (legacy.contains(KEY_SSID) || legacy.contains(KEY_P2P_MAC)) {
                prefs.edit()
                    .putString(KEY_SSID, legacy.getString(KEY_SSID, "").orEmpty())
                    .putString(KEY_PASS, legacy.getString(KEY_PASS, "").orEmpty())
                    .putString(KEY_P2P_MAC, legacy.getString(KEY_P2P_MAC, "").orEmpty())
                    .putBoolean(KEY_AUTO_CAST, legacy.getBoolean(KEY_AUTO_CAST, true))
                    .putBoolean(KEY_SUGGESTION_OK, legacy.getBoolean(KEY_SUGGESTION_OK, false))
                    .apply()
            }
        }
        val ssid = prefs.getString(KEY_SSID, "").orEmpty()
        val pass = prefs.getString(KEY_PASS, "").orEmpty()
        val mac = prefs.getString(KEY_P2P_MAC, "").orEmpty()
        val autoCast = prefs.getBoolean(KEY_AUTO_CAST, true)
        val regOk = prefs.getBoolean(KEY_SUGGESTION_OK, false)
        return ZeehoHotspotState(
            savedSsid = ssid,
            savedPassphrase = pass,
            savedP2pMac = mac,
            autoCastOnHotspot = autoCast,
            suggestionRegistered = regOk,
            statusText = buildIdleStatus(ssid, regOk)
        )
    }

    private fun buildIdleStatus(savedSsid: String, suggestionOk: Boolean): String = when {
        savedSsid.isNotBlank() && suggestionOk -> "已注册无感热点：$savedSsid（靠近自动入网）"
        savedSsid.isNotBlank() -> "已保存热点：$savedSsid（点「一键连接」免跳设置直连）"
        else -> "未配置热点（点「一键连接」自动匹配 ZEEHO- 热点）"
    }

    /** Returns the bound AE5i Wi-Fi [Network] (specifier-bound takes priority so 4G/5G stays active). */
    fun activeBoundNetwork(): Network? = activeSpecifierNetwork ?: activeMatchedWifiNetwork

    /** Returns the local IPv4 of the currently bound AE5i Wi-Fi network if available. */
    fun activeBoundLocalIp(): String? {
        val net = activeBoundNetwork() ?: return null
        return extractIpv4(net)
    }

    fun startMonitoring() {
        val manager = cm ?: return
        synchronized(lock) {
            if (passiveCallback != null) return
            val cb = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                object : ConnectivityManager.NetworkCallback(FLAG_INCLUDE_LOCATION_INFO) {
                    override fun onAvailable(network: Network) = handlePassiveWifiUpdate(network, null, null)
                    override fun onCapabilitiesChanged(network: Network, caps: NetworkCapabilities) =
                        handlePassiveWifiUpdate(network, caps, null)
                    override fun onLinkPropertiesChanged(network: Network, linkProperties: LinkProperties) =
                        handlePassiveWifiUpdate(network, null, linkProperties)
                    override fun onLost(network: Network) = handlePassiveWifiLost(network)
                }
            } else {
                object : ConnectivityManager.NetworkCallback() {
                    override fun onAvailable(network: Network) = handlePassiveWifiUpdate(network, null, null)
                    override fun onCapabilitiesChanged(network: Network, caps: NetworkCapabilities) =
                        handlePassiveWifiUpdate(network, caps, null)
                    override fun onLinkPropertiesChanged(network: Network, linkProperties: LinkProperties) =
                        handlePassiveWifiUpdate(network, null, linkProperties)
                    override fun onLost(network: Network) = handlePassiveWifiLost(network)
                }
            }
            val request = NetworkRequest.Builder()
                .addTransportType(NetworkCapabilities.TRANSPORT_WIFI)
                .removeCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                .build()
            runCatching {
                manager.registerNetworkCallback(request, cb)
                passiveCallback = cb
            }.onFailure {
                onLog?.invoke("注册ZEEHO Wi-Fi 监听失败：${it.message}")
            }
        }
        refreshPassiveWifiState()
    }

    fun stopMonitoring() {
        val manager = cm ?: return
        synchronized(lock) {
            passiveCallback?.let { runCatching { manager.unregisterNetworkCallback(it) } }
            passiveCallback = null
        }
        disconnectInAppHotspot()
    }

    fun captureCurrentWifiSsid(): String? {
        val fromCaps = cm?.let { manager ->
            @Suppress("DEPRECATION")
            manager.allNetworks.firstNotNullOfOrNull { net ->
                val caps = manager.getNetworkCapabilities(net)
                if (caps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true) {
                    extractSsid(caps)
                } else {
                    null
                }
            }
        }
        if (!fromCaps.isNullOrBlank()) return fromCaps
        @Suppress("DEPRECATION")
        val legacy = normalizeSsid(wifiManager?.connectionInfo?.ssid)
        return legacy.takeIf { it.isNotBlank() }
    }

    fun setAutoCastOnHotspot(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_AUTO_CAST, enabled).apply()
        _state.update { it.copy(autoCastOnHotspot = enabled) }
    }

    fun saveHotspotProfile(
        ssid: String,
        passphrase: String,
        autoCast: Boolean,
        p2pMac: String = _state.value.savedP2pMac
    ): String {
        val cleanSsid = normalizeSsid(ssid)
        val cleanPass = passphrase.trim()
        val cleanMac = normalizeMac(p2pMac)
        prefs.edit()
            .putString(KEY_SSID, cleanSsid)
            .putString(KEY_PASS, cleanPass)
            .putString(KEY_P2P_MAC, cleanMac)
            .putBoolean(KEY_AUTO_CAST, autoCast)
            .apply()

        var suggestionOk = false
        var feedback = if (cleanSsid.isBlank()) {
            "已清空固定热点，将按 ZEEHO- 前缀自动匹配"
        } else {
            "已保存ZEEHO热点 $cleanSsid"
        }

        val wm = wifiManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && wm != null) {
            runCatching {
                val oldSsid = _state.value.savedSsid
                if (oldSsid.isNotBlank()) {
                    val oldBuilder = WifiNetworkSuggestion.Builder().setSsid(oldSsid)
                    val oldPass = _state.value.savedPassphrase
                    if (oldPass.length >= 8) oldBuilder.setWpa2Passphrase(oldPass)
                    wm.removeNetworkSuggestions(listOf(oldBuilder.build()))
                }
                if (cleanSsid.isNotBlank()) {
                    val builder = WifiNetworkSuggestion.Builder()
                        .setSsid(cleanSsid)
                        .setIsAppInteractionRequired(false)
                        .setPriority(100)
                    if (cleanPass.length >= 8) {
                        builder.setWpa2Passphrase(cleanPass)
                    }
                    val status = wm.addNetworkSuggestions(listOf(builder.build()))
                    if (status == WifiManager.STATUS_NETWORK_SUGGESTIONS_SUCCESS ||
                        status == WifiManager.STATUS_NETWORK_SUGGESTIONS_ERROR_ADD_DUPLICATE
                    ) {
                        suggestionOk = true
                        feedback = "已保存并注册系统无感入网：$cleanSsid（靠近通电的 AE5i 时系统将自动连接）"
                    } else if (status == WifiManager.STATUS_NETWORK_SUGGESTIONS_ERROR_APP_DISALLOWED) {
                        feedback = "已保存热点 $cleanSsid，但系统禁用了本应用 Wi-Fi 建议权限；仍可使用「一键连接」免跳设置直连"
                    } else {
                        feedback = "已保存热点 $cleanSsid（系统建议返回码 $status），可使用「一键连接」直连"
                    }
                }
            }.onFailure {
                feedback = "已保存热点 $cleanSsid（无感建议注册异常：${it.message}）"
            }
        }

        prefs.edit().putBoolean(KEY_SUGGESTION_OK, suggestionOk).apply()
        _state.update { cur ->
            cur.copy(
                savedSsid = cleanSsid,
                savedPassphrase = cleanPass,
                savedP2pMac = cleanMac,
                autoCastOnHotspot = autoCast,
                suggestionRegistered = suggestionOk,
                statusText = if (cur.isConnectedToZeehoWifi) cur.statusText else buildIdleStatus(cleanSsid, suggestionOk)
            )
        }
        onLog?.invoke(feedback)
        refreshPassiveWifiState()
        return feedback
    }

    /**
     * Triggers Android 10+ in-app [WifiNetworkSpecifier] connection to the AE5i dashboard hotspot.
     * Keeps 4G/5G cellular active for Amap navigation while pinning ZEEHODash sockets to the dashboard AP.
     */
    fun requestInAppHotspotConnect(autoStartStream: Boolean = true): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            onLog?.invoke("当前系统低于 Android 10，请先在系统 Wi-Fi 中连接ZEEHO热点后投屏")
            return false
        }
        val manager = cm ?: return false
        val cur = _state.value

        // If already bound via specifier, reuse immediately.
        val existingSpecNet = activeSpecifierNetwork
        if (existingSpecNet != null) {
            val ip = extractIpv4(existingSpecNet)
            onLog?.invoke("已复用当前绑定的ZEEHO热点通道（本机 ${ip ?: "自动"}）")
            if (autoStartStream) {
                onZeehoHotspotAvailable?.invoke(existingSpecNet, ip, cur.connectedSsid, true, true)
            }
            return true
        }

        disconnectInAppHotspot()
        pendingAutoStartAfterSpecifier = autoStartStream

        val specBuilder = WifiNetworkSpecifier.Builder()
        val matchDesc: String
        if (cur.savedSsid.isNotBlank()) {
            specBuilder.setSsid(cur.savedSsid)
            if (cur.savedPassphrase.length >= 8) {
                specBuilder.setWpa2Passphrase(cur.savedPassphrase)
            }
            matchDesc = cur.savedSsid
        } else {
            specBuilder.setSsidPattern(PatternMatcher("ZEEHO-", PatternMatcher.PATTERN_PREFIX))
            if (cur.savedPassphrase.length >= 8) {
                specBuilder.setWpa2Passphrase(cur.savedPassphrase)
            }
            matchDesc = "ZEEHO-*"
        }

        val request = NetworkRequest.Builder()
            .addTransportType(NetworkCapabilities.TRANSPORT_WIFI)
            .removeCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .setNetworkSpecifier(specBuilder.build())
            .build()

        val cb = object : ConnectivityManager.NetworkCallback() {
            private fun notifySpecifierReady(network: Network, lp: LinkProperties?) {
                activeSpecifierNetwork = network
                val ip = lp?.let { extractIpv4FromLinkProperties(it) } ?: extractIpv4(network)
                val ssid = extractSsid(manager.getNetworkCapabilities(network))
                    ?: cur.savedSsid.takeIf { it.isNotBlank() }
                    ?: matchDesc
                if (ip.isNullOrBlank()) {
                    _state.update { s ->
                        s.copy(
                            isRequestingInApp = true,
                            isConnectedToZeehoWifi = true,
                            isSpecifierBound = true,
                            connectedSsid = ssid,
                            statusText = "已连上 $ssid，等待 DHCP 分配 IP…"
                        )
                    }
                    return
                }
                if (specifierNotifiedNetwork == network) return
                specifierNotifiedNetwork = network
                val shouldAutoStart = pendingAutoStartAfterSpecifier
                pendingAutoStartAfterSpecifier = false
                _state.update { s ->
                    s.copy(
                        isRequestingInApp = false,
                        isConnectedToZeehoWifi = true,
                        isSpecifierBound = true,
                        connectedSsid = ssid,
                        connectedLocalIp = ip,
                        statusText = "已应用内直连ZEEHO热点：$ssid（蜂窝导航保持在线）"
                    )
                }
                onLog?.invoke("ZEEHO热点应用内直连成功：$ssid（本机 $ip，4G/5G 保持在线）")
                onZeehoHotspotAvailable?.invoke(network, ip, ssid, shouldAutoStart, true)
            }

            override fun onAvailable(network: Network) = notifySpecifierReady(network, null)

            override fun onLinkPropertiesChanged(network: Network, linkProperties: LinkProperties) =
                notifySpecifierReady(network, linkProperties)

            override fun onUnavailable() {
                pendingAutoStartAfterSpecifier = false
                synchronized(lock) {
                    if (specifierCallback === this) {
                        specifierCallback = null
                        activeSpecifierNetwork = null
                    }
                }
                _state.update { s ->
                    s.copy(
                        isRequestingInApp = false,
                        isSpecifierBound = false,
                        statusText = "未连上ZEEHO热点（请确认 AE5i 已开启投屏热点，或检查热点密码）"
                    )
                }
                onLog?.invoke("应用内连接ZEEHO热点未完成或已取消（$matchDesc）")
            }

            override fun onLost(network: Network) {
                if (activeSpecifierNetwork == network) {
                    activeSpecifierNetwork = null
                    specifierNotifiedNetwork = null
                    _state.update { s ->
                        s.copy(
                            isRequestingInApp = false,
                            isConnectedToZeehoWifi = activeMatchedWifiNetwork != null,
                            isSpecifierBound = false,
                            connectedSsid = if (activeMatchedWifiNetwork != null) s.connectedSsid else null,
                            connectedLocalIp = activeMatchedWifiNetwork?.let { extractIpv4(it) },
                            statusText = buildIdleStatus(s.savedSsid, s.suggestionRegistered)
                        )
                    }
                    onLog?.invoke("ZEEHO热点通道已断开")
                    onZeehoHotspotLost?.invoke()
                }
            }
        }

        synchronized(lock) {
            specifierCallback = cb
        }
        _state.update {
            it.copy(
                isRequestingInApp = true,
                statusText = "正在应用内连接ZEEHO热点 $matchDesc…"
            )
        }
        onLog?.invoke("正在通过系统无感通道连接ZEEHO热点：$matchDesc（无需离开 App，不断 4G/5G）")
        return runCatching {
            manager.requestNetwork(request, cb, 25_000)
            true
        }.getOrElse { e ->
            pendingAutoStartAfterSpecifier = false
            synchronized(lock) { specifierCallback = null }
            _state.update {
                it.copy(
                    isRequestingInApp = false,
                    statusText = "发起热点连接失败：${e.message ?: e.javaClass.simpleName}"
                )
            }
            onLog?.invoke("发起应用内热点连接失败：${e.message}")
            false
        }
    }

    fun disconnectInAppHotspot() {
        val manager = cm ?: return
        val cbToRelease: ConnectivityManager.NetworkCallback?
        synchronized(lock) {
            cbToRelease = specifierCallback
            specifierCallback = null
            activeSpecifierNetwork = null
            specifierNotifiedNetwork = null
            pendingAutoStartAfterSpecifier = false
        }
        if (cbToRelease != null) {
            runCatching { manager.unregisterNetworkCallback(cbToRelease) }
        }
        _state.update { s ->
            if (s.isSpecifierBound || s.isRequestingInApp) {
                s.copy(
                    isRequestingInApp = false,
                    isSpecifierBound = false,
                    isConnectedToZeehoWifi = activeMatchedWifiNetwork != null,
                    statusText = if (activeMatchedWifiNetwork != null) s.statusText else buildIdleStatus(s.savedSsid, s.suggestionRegistered)
                )
            } else {
                s
            }
        }
    }

    fun refreshPassiveWifiState() {
        val manager = cm ?: return
        @Suppress("DEPRECATION")
        val wifiNet = manager.allNetworks.firstOrNull { net ->
            val caps = manager.getNetworkCapabilities(net)
            caps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true &&
                manager.getLinkProperties(net)?.interfaceName?.startsWith("p2p", ignoreCase = true) != true
        }
        if (wifiNet != null) {
            handlePassiveWifiUpdate(wifiNet, manager.getNetworkCapabilities(wifiNet), manager.getLinkProperties(wifiNet))
        }
    }

    private fun handlePassiveWifiUpdate(network: Network, caps: NetworkCapabilities?, lp: LinkProperties?) {
        val manager = cm ?: return
        val resolvedLp = lp ?: manager.getLinkProperties(network)
        val iface = resolvedLp?.interfaceName
        if (iface != null && iface.startsWith("p2p", ignoreCase = true)) return
        if (activeSpecifierNetwork == network) return

        val ssid = extractSsid(caps ?: manager.getNetworkCapabilities(network))
            ?: captureLegacySsid()
        val ip = resolvedLp?.let { extractIpv4FromLinkProperties(it) } ?: extractIpv4(network)
        val cur = _state.value

        if (shouldMatchPassiveWifi(cur.savedSsid, ssid)) {
            activeMatchedWifiNetwork = network
            val displaySsid = normalizeSsid(ssid).ifBlank { cur.savedSsid }
            _state.update { s ->
                s.copy(
                    isConnectedToZeehoWifi = true,
                    connectedSsid = displaySsid,
                    connectedLocalIp = ip ?: s.connectedLocalIp,
                    statusText = if (ip.isNullOrBlank()) {
                        "已连上ZEEHO热点：$displaySsid（等待 DHCP 分配 IP…）"
                    } else {
                        "已连上ZEEHO热点：$displaySsid（本机 $ip）"
                    }
                )
            }
            // Wait until DHCP actually assigns an IPv4 address so PXC handshake succeeds on the very first shot!
            if (!ip.isNullOrBlank() && passiveNotifiedNetwork != network) {
                passiveNotifiedNetwork = network
                onLog?.invoke("检测到ZEEHO热点就绪：$displaySsid（本机 $ip），立即触发秒投")
                onZeehoHotspotAvailable?.invoke(network, ip, displaySsid, cur.autoCastOnHotspot, false)
            }
        }
    }

    private fun handlePassiveWifiLost(network: Network) {
        if (activeMatchedWifiNetwork == network) {
            activeMatchedWifiNetwork = null
            if (passiveNotifiedNetwork == network) passiveNotifiedNetwork = null
            _state.update { s ->
                if (activeSpecifierNetwork != null) {
                    s
                } else {
                    s.copy(
                        isConnectedToZeehoWifi = false,
                        connectedSsid = null,
                        connectedLocalIp = null,
                        statusText = buildIdleStatus(s.savedSsid, s.suggestionRegistered)
                    )
                }
            }
            onZeehoHotspotLost?.invoke()
        }
    }

    private fun extractSsid(caps: NetworkCapabilities?): String? {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val info = caps?.transportInfo as? WifiInfo
            val s = normalizeSsid(info?.ssid)
            if (s.isNotBlank()) return s
        }
        return null
    }

    @Suppress("DEPRECATION")
    private fun captureLegacySsid(): String? {
        val s = normalizeSsid(wifiManager?.connectionInfo?.ssid)
        return s.takeIf { it.isNotBlank() }
    }

    private fun extractIpv4(network: Network): String? {
        val lp = cm?.getLinkProperties(network) ?: return null
        return extractIpv4FromLinkProperties(lp)
    }

    private fun extractIpv4FromLinkProperties(lp: LinkProperties): String? =
        lp.linkAddresses
            .mapNotNull { it.address as? Inet4Address }
            .firstOrNull { !it.isLoopbackAddress && !it.isLinkLocalAddress }
            ?.hostAddress
}

