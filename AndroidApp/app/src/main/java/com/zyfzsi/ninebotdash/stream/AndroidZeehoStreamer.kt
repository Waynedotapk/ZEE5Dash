// Copyright (c) 2026 Fancy (zyfzsi) <https://github.com/zyfzsi/NinebotDash>
// SPDX-License-Identifier: GPL-3.0-only
// Licensed under the GNU General Public License v3.0 with additional terms under Section 7 (see NOTICE).

package com.zyfzsi.ninebotdash.stream

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.net.Network
import android.net.nsd.NsdManager
import android.net.nsd.NsdServiceInfo
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.util.Base64
import com.zyfzsi.ninebotdash.BuildConfig
import com.zyfzsi.ninebotdash.core.stream.AnnexBHelper
import com.zyfzsi.ninebotdash.core.stream.NinebotDashboardModel
import com.zyfzsi.ninebotdash.core.stream.NinebotStreamStats
import com.zyfzsi.ninebotdash.core.stream.ZeehoFrameSize
import com.zyfzsi.ninebotdash.core.stream.ZeehoPxcDiscovery
import com.zyfzsi.ninebotdash.core.stream.ZeehoPxcPorts
import com.zyfzsi.ninebotdash.core.stream.ZeehoPxcProtocol
import org.json.JSONObject
import java.io.Closeable
import java.io.IOException
import java.net.BindException
import java.net.ConnectException
import java.net.Inet4Address
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.NetworkInterface
import java.net.NoRouteToHostException
import java.net.ServerSocket
import java.net.Socket
import java.net.SocketTimeoutException
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.charset.StandardCharsets
import java.security.KeyFactory
import java.security.KeyPair
import java.security.KeyPairGenerator
import java.security.spec.PKCS8EncodedKeySpec
import java.security.spec.X509EncodedKeySpec
import java.util.Arrays
import java.util.Locale
import java.util.TimeZone
import java.util.UUID
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.CountDownLatch
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicLong
import javax.crypto.Cipher
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

internal class ZeehoPortInUseException(val port: Int, cause: Throwable? = null) :
    IOException("ZEEHO TCP $port 端口被占用，请彻底关闭官方ZEEHO App 后重试", cause)

/** Persistent device-local RSA identity used for Android PXC HUID challenge-response. */
internal data class ZeehoAndroidIdentity(
    val keyPair: KeyPair,
    val phoneId: String
) {
    fun publicKeySpkiBase64(): String =
        Base64.encodeToString(keyPair.public.encoded, Base64.NO_WRAP)

    fun signHuid(huid: String): ByteArray {
        val raw = huid.toByteArray(StandardCharsets.UTF_8)
        if (raw.isEmpty() || raw.size > 117) {
            throw IOException("ZEEHO仪表 HUID 长度异常 (${raw.size}B)")
        }
        val rsa = Cipher.getInstance("RSA/ECB/PKCS1Padding")
        rsa.init(Cipher.ENCRYPT_MODE, keyPair.private)
        return rsa.doFinal(raw)
    }

    fun verifyEchoedSignature(echoed: ByteArray, expectedHuid: String) {
        val rsa = Cipher.getInstance("RSA/ECB/PKCS1Padding")
        rsa.init(Cipher.DECRYPT_MODE, keyPair.public)
        val decrypted = String(rsa.doFinal(echoed), StandardCharsets.UTF_8)
        if (decrypted != expectedHuid) {
            throw IOException("ZEEHO媒体通道身份校验失败")
        }
    }

    companion object {
        private const val PREFS_NAME = "zeeho_pxc_identity"

        @Synchronized
        fun loadOrCreate(context: Context): ZeehoAndroidIdentity {
            val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val pub = prefs.getString("public", null)
            val priv = prefs.getString("private", null)
            val savedId = prefs.getString("phone_id", null)
            if (pub != null && priv != null) {
                runCatching {
                    val factory = KeyFactory.getInstance("RSA")
                    val kp = KeyPair(
                        factory.generatePublic(X509EncodedKeySpec(Base64.decode(pub, Base64.NO_WRAP))),
                        factory.generatePrivate(PKCS8EncodedKeySpec(Base64.decode(priv, Base64.NO_WRAP)))
                    )
                    val id = savedId?.takeIf { it.isNotBlank() } ?: UUID.randomUUID().toString()
                    return ZeehoAndroidIdentity(kp, id)
                }
            }
            val gen = KeyPairGenerator.getInstance("RSA")
            gen.initialize(1024)
            val kp = gen.generateKeyPair()
            val id = savedId?.takeIf { it.isNotBlank() } ?: UUID.randomUUID().toString()
            prefs.edit()
                .putString("public", Base64.encodeToString(kp.public.encoded, Base64.NO_WRAP))
                .putString("private", Base64.encodeToString(kp.private.encoded, Base64.NO_WRAP))
                .putString("phone_id", id)
                .apply()
            return ZeehoAndroidIdentity(kp, id)
        }
    }
}

/**
 * Single Android PXC / MotoPlay reverse-TCP session for ZEEHO dashboards (6.2-inch & AE3 5-inch).
 * Announces `"phoneType": "Android"` on TCP 10930; instrument reverse-connects to 10922/10921/10920
 * (with best-effort alternate listeners on 10711/10710 for AE3 firmware compatibility).
 */
internal class AndroidZeehoPxcConnection(
    private val appContext: Context,
    private val localIp: String,
    private val configuredTargetIp: String,
    private val network: Network?,
    private val ports: ZeehoPxcPorts = ZeehoPxcPorts.ANDROID_AE3_AUTO,
    private val displayWidth: Int = ZeehoFrameSize.STANDARD_62.width,
    private val displayHeight: Int = ZeehoFrameSize.STANDARD_62.height,
    private val autoDiscoverOnSubnet: Boolean = true,
    private val onLog: (String) -> Unit
) : Closeable {

    data class NegotiatedSession(
        val targetIp: String,
        val mediaSize: ZeehoFrameSize,
        val huName: String
    )

    companion object {
        private const val DISCOVERY_PREFS = "ninebotdash_prefs"
        private const val KEY_LAST_ZEEHO_IP = "nd_zeeho_last_discovered_ip"
    }

    private val resources = CopyOnWriteArrayList<Closeable>()
    private val threads: ExecutorService = Executors.newCachedThreadPool { r ->
        Thread(r, "NinebotDash-ZeehoPxc").apply { isDaemon = true }
    }
    private val identified = CountDownLatch(1)
    private val videoArrived = CountDownLatch(1)
    private val mediaStarted = CountDownLatch(1)
    private val reverseControlReady = CountDownLatch(1)

    @Volatile private var closed = false
    @Volatile private var failure: IOException? = null
    @Volatile private var targetIp: String = configuredTargetIp.trim()
    @Volatile private var targetAddress: InetAddress? = null
    @Volatile private var videoSocket: Socket? = null
    @Volatile private var reverseControl: Socket? = null
    @Volatile private var huName: String = ""
    @Volatile private var instrumentHuid: String? = null
    @Volatile private var signedHuid: ByteArray? = null
    @Volatile private var negotiatedSize: ZeehoFrameSize? = null
    private var identity: ZeehoAndroidIdentity? = null
    private var videoPrefixSent = false

    private fun <T : Closeable> track(closeable: T): T {
        resources.add(closeable)
        if (closed) {
            runCatching { closeable.close() }
            throw IOException("ZEEHO投屏会话已停止")
        }
        return closeable
    }

    fun start(): NegotiatedSession {
        identity = ZeehoAndroidIdentity.loadOrCreate(appContext)
        val localAddr = InetAddress.getByName(localIp)

        // 1. Connect TCP 10930 announcement socket (direct first, subnet auto-discovery fallback).
        val (resolvedIp, announcement) = connectAnnouncement(localAddr)
        targetIp = resolvedIp
        targetAddress = InetAddress.getByName(resolvedIp)

        // 2. Bind reverse-connect listeners BEFORE writing 0x70000010.
        // Primary ports (10922/10921/10920) are mandatory; alternate AE3 ports (10711/10710) are best-effort
        // so an unrelated process occupying 10710/10711 never aborts a healthy primary Android session.
        try {
            val listeners = ArrayList<Pair<Int, ServerSocket>>(5)
            for (port in ports.primaryListenPorts()) {
                val server = track(ServerSocket())
                server.reuseAddress = true
                try {
                    server.bind(InetSocketAddress(localAddr, port))
                } catch (e: BindException) {
                    throw ZeehoPortInUseException(port, e)
                }
                listeners.add(port to server)
            }
            for (port in ports.alternateListenPorts()) {
                val server = ServerSocket()
                server.reuseAddress = true
                try {
                    server.bind(InetSocketAddress(localAddr, port))
                    listeners.add(port to track(server))
                } catch (_: BindException) {
                    runCatching { server.close() }
                    onLog("ZEEHO备选 TCP $port 端口被占用，继续使用主端口 ${ports.primaryListenPorts().joinToString("/")}")
                }
            }
            for ((port, server) in listeners) {
                threads.execute { acceptLoop(server, port) }
            }
            val boundDesc = listeners.joinToString("/") { it.first.toString() }
            onLog("ZEEHO TCP 已监听 $localIp:$boundDesc，正在向 $resolvedIp:${ports.announcement} 协商")

            // 3. Announce Android client on TCP 10930.
            announcement.use { sock ->
                sock.soTimeout = 3000
                val reqJson = JSONObject()
                    .put("phoneType", "Android")
                    .put("packageName", appContext.packageName)
                    .toString()
                sock.getOutputStream().write(ZeehoPxcProtocol.encodeControlJson(0x7000_0010, reqJson))
                sock.getOutputStream().flush()
                val reply = ZeehoPxcProtocol.readControl(sock.getInputStream())
                val replyJson = JSONObject(ZeehoPxcProtocol.payloadStringTrimmingNul(reply.payload))
                if (reply.command != 0x7000_0011 || !replyJson.optBoolean("status")) {
                    throw IOException("ZEEHO仪表未接受 Android 投屏连接请求")
                }
            }
        } catch (t: Throwable) {
            runCatching { announcement.close() }
            throw t
        }

        // 4. Wait for control identity + reverse control + auxiliary media start + video channel.
        val deadlineNs = System.nanoTime() + TimeUnit.SECONDS.toNanos(20)
        while (!closed && failure == null && (
                identified.count != 0L ||
                    videoArrived.count != 0L ||
                    mediaStarted.count != 0L ||
                    reverseControlReady.count != 0L
                )
        ) {
            if (System.nanoTime() >= deadlineNs) {
                throw SocketTimeoutException("ZEEHO媒体会话未就绪，请关闭官方ZEEHO App 并在仪表开启投屏后重试")
            }
            Thread.sleep(15)
        }
        checkHealth()
        val size = negotiatedSize ?: throw IOException("ZEEHO仪表已启动媒体但未协商画面尺寸")
        if (!resolvedIp.startsWith("127.")) {
            appContext.getSharedPreferences(DISCOVERY_PREFS, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_LAST_ZEEHO_IP, resolvedIp)
                .apply()
        }
        onLog("ZEEHO PXC 握手完成：仪表=$huName ($resolvedIp)，协商输出 $size，等待逐帧拉流")
        return NegotiatedSession(targetIp = resolvedIp, mediaSize = size, huName = huName)
    }

    fun waitForH264Request(timeoutMs: Int = 5000): Long {
        checkHealth()
        val sock = videoSocket ?: throw IOException("ZEEHO视频通道未连接")
        val startedNs = SystemClock.elapsedRealtimeNanos()
        sock.soTimeout = timeoutMs
        val req = ZeehoPxcProtocol.readAuxiliary(sock.getInputStream())
        if (!ZeehoPxcProtocol.isPullFrameRequest(req)) {
            throw IOException("ZEEHO视频通道收到 0x${Integer.toHexString(req.command)} (${req.payload.size}B)，预期 0x0072")
        }
        return (SystemClock.elapsedRealtimeNanos() - startedNs) / 1_000_000L
    }

    fun sendH264(annexB: ByteArray): Long {
        checkHealth()
        val sock = videoSocket ?: throw IOException("ZEEHO视频通道未连接")
        val packet = ZeehoPxcProtocol.encodeH264Frame(annexB, includePrefix = !videoPrefixSent)
        val startedNs = SystemClock.elapsedRealtimeNanos()
        val out = sock.getOutputStream()
        out.write(packet)
        out.flush()
        videoPrefixSent = true
        return (SystemClock.elapsedRealtimeNanos() - startedNs) / 1_000_000L
    }

    fun checkHealth() {
        failure?.let { throw it }
        if (closed) throw IOException("ZEEHO投屏会话已停止")
    }

    override fun close() {
        if (closed) return
        closed = true
        val ctrl = if (failure == null) reverseControl else null
        if (ctrl != null) {
            runCatching {
                sendControl(ctrl, 0x20590, "{\"control\":0}")
                onLog("ZEEHO已发送停止投屏通知 (0x20590 control=0)")
            }
        }
        for (res in resources) {
            runCatching { res.close() }
        }
        resources.clear()
        threads.shutdownNow()
    }

    // MARK: - Discovery & Outbound Connect

    private fun openOutboundSocket(localAddr: InetAddress, remoteIp: String, port: Int, timeoutMs: Int): Socket {
        val s = track(Socket())
        try {
            if (network != null && !remoteIp.startsWith("127.")) {
                network.bindSocket(s)
            }
            s.bind(InetSocketAddress(localAddr, 0))
            s.tcpNoDelay = true
            s.connect(InetSocketAddress(InetAddress.getByName(remoteIp), port), timeoutMs)
            s.soTimeout = 3000
            return s
        } catch (t: Throwable) {
            runCatching { s.close() }
            throw t
        }
    }

    /**
     * Queries `_EasyConn._tcp` DNS-SD on Android 13+ bound to the P2P/Wi-Fi [Network] (fast 800ms cap)
     * with a strictly serialized [NsdManager.ResolveListener] queue (aligned with `zeeho-dashboard-next`
     * `EasyConnDiscovery.java`) in case the AE5i dashboard shifted its announcement port within `10931..10939`.
     */
    private fun discoverEasyConnPort(host: String): Int {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU || network == null || closed) return 0
        val nsd = appContext.getSystemService(Context.NSD_SERVICE) as? NsdManager ?: return 0
        val done = CountDownLatch(1)
        val open = java.util.concurrent.atomic.AtomicBoolean(true)
        val resolving = java.util.concurrent.atomic.AtomicBoolean(false)
        val foundPort = java.util.concurrent.atomic.AtomicInteger(0)
        val base = ports.announcement
        val maxPort = base + 9

        class SerializedResolver : NsdManager.ResolveListener {
            private val pending = ArrayDeque<NsdServiceInfo>()

            @Synchronized
            fun enqueue(serviceInfo: NsdServiceInfo) {
                if (!open.get() || network != serviceInfo.network || pending.size >= 8) return
                pending.addLast(serviceInfo)
                drainNext()
            }

            private fun drainNext() {
                while (open.get() && foundPort.get() == 0 && !resolving.get() && pending.isNotEmpty()) {
                    val next = pending.removeFirst()
                    try {
                        resolving.set(true)
                        @Suppress("DEPRECATION")
                        nsd.resolveService(next, Runnable::run, this)
                        if (!open.get() && Build.VERSION.SDK_INT >= 34) {
                            runCatching { nsd.stopServiceResolution(this) }
                        }
                    } catch (_: RuntimeException) {
                        resolving.set(false)
                    }
                }
            }

            @Synchronized
            override fun onResolveFailed(serviceInfo: NsdServiceInfo, errorCode: Int) {
                resolving.set(false)
                drainNext()
            }

            @Synchronized
            override fun onServiceResolved(serviceInfo: NsdServiceInfo) {
                resolving.set(false)
                if (open.get() && network == serviceInfo.network) {
                    val p = serviceInfo.port
                    if (p in base..maxPort) {
                        val matched = if (Build.VERSION.SDK_INT >= 34) {
                            serviceInfo.hostAddresses.any { it.hostAddress == host }
                        } else {
                            @Suppress("DEPRECATION")
                            serviceInfo.host?.hostAddress == host
                        }
                        if (matched && foundPort.compareAndSet(0, p)) {
                            done.countDown()
                        }
                    }
                }
                drainNext()
            }
        }

        val resolver = SerializedResolver()
        val discoveryListener = object : NsdManager.DiscoveryListener {
            override fun onDiscoveryStarted(regType: String) = Unit
            override fun onDiscoveryStopped(serviceType: String) { done.countDown() }
            override fun onStartDiscoveryFailed(serviceType: String, errorCode: Int) { done.countDown() }
            override fun onStopDiscoveryFailed(serviceType: String, errorCode: Int) = Unit
            override fun onServiceLost(serviceInfo: NsdServiceInfo) = Unit
            override fun onServiceFound(serviceInfo: NsdServiceInfo) {
                resolver.enqueue(serviceInfo)
            }
        }
        var started = false
        return try {
            nsd.discoverServices("_EasyConn._tcp", NsdManager.PROTOCOL_DNS_SD, network, Runnable::run, discoveryListener)
            started = true
            for (i in 0 until 8) {
                if (closed || done.await(100, TimeUnit.MILLISECONDS)) break
            }
            if (closed) 0 else foundPort.get()
        } catch (_: Throwable) {
            0
        } finally {
            open.set(false)
            if (started) runCatching { nsd.stopServiceDiscovery(discoveryListener) }
            if (Build.VERSION.SDK_INT >= 34 && resolving.get()) {
                runCatching { nsd.stopServiceResolution(resolver) }
            }
        }
    }

    /**
     * Connects to the EasyConn announcement port on [remoteIp]:
     * 1. Fast-path: tries the default port (`10930`) immediately (with 1 transient retry on fresh P2P
     *    [SocketTimeoutException]/[NoRouteToHostException]) so normal handshakes pay 0ms mDNS overhead.
     * 2. Fallback: only if `10930` refuses connection ([ConnectException]), queries `_EasyConn._tcp`
     *    mDNS and scans `10931..10939`.
     */
    private fun connectAnnouncementWithPortFallback(
        localAddr: InetAddress,
        remoteIp: String,
        timeoutMs: Int,
        isLoopback: Boolean
    ): Socket {
        val base = ports.announcement
        if (isLoopback) {
            return openOutboundSocket(localAddr, remoteIp, base, timeoutMs)
        }
        var retriedTransient = false
        var lastError: IOException? = null
        while (!closed) {
            try {
                return openOutboundSocket(localAddr, remoteIp, base, timeoutMs)
            } catch (e: IOException) {
                lastError = e
                if (!retriedTransient && (e is SocketTimeoutException || e is NoRouteToHostException)) {
                    retriedTransient = true
                    continue
                }
                if (e !is ConnectException) throw e
                break
            }
        }

        val orderedPorts = ArrayDeque<Int>()
        val seen = LinkedHashSet<Int>()
        seen.add(base)
        val advertised = discoverEasyConnPort(remoteIp)
        if (advertised in (base + 1)..(base + 9) && seen.add(advertised)) {
            onLog("EasyConn mDNS 发现顺延公告端口：$remoteIp:$advertised")
            orderedPorts.addLast(advertised)
        }
        for (p in (base + 1)..(base + 9)) {
            if (seen.add(p)) orderedPorts.addLast(p)
        }
        while (orderedPorts.isNotEmpty() && !closed) {
            val port = orderedPorts.removeFirst()
            try {
                val s = openOutboundSocket(localAddr, remoteIp, port, timeoutMs)
                onLog("ZEEHO 公告端口顺延命中：$remoteIp:$port")
                return s
            } catch (e: IOException) {
                lastError = e
                if (e !is ConnectException) throw e
            }
        }
        throw lastError ?: IOException("无法连接 ZEEHO 公告端口 $remoteIp:$base..${base + 9}")
    }

    private fun connectAnnouncement(localAddr: InetAddress): Pair<String, Socket> {
        val isLoopback = targetIp.startsWith("127.") || localIp.startsWith("127.")
        val prefixLen = if (isLoopback) 24 else resolvePrefixLength(localIp)

        val previousIp = appContext.getSharedPreferences(DISCOVERY_PREFS, Context.MODE_PRIVATE)
            .getString(KEY_LAST_ZEEHO_IP, null)

        // Fast-path parallel burst: probe targetIp + lastWorkingIp + subnet gateway (.1) concurrently
        if (!isLoopback && autoDiscoverOnSubnet) {
            val fastSeeds = LinkedHashSet<String>()
            fun addIfSameSubnet(ip: String?) {
                if (!ip.isNullOrBlank() && ip != localIp && ZeehoPxcDiscovery.ipv4ToLong(ip) != null &&
                    ZeehoPxcDiscovery.isSameSubnet(localIp, ip, prefixLen)
                ) {
                    fastSeeds.add(ip)
                }
            }
            addIfSameSubnet(previousIp)
            addIfSameSubnet(targetIp)
            val dot = localIp.lastIndexOf('.')
            if (dot > 0) addIfSameSubnet("${localIp.substring(0, dot)}.1")
            if (fastSeeds.isNotEmpty()) {
                val seedList = fastSeeds.toList()
                val latch = CountDownLatch(seedList.size)
                val hits = CopyOnWriteArrayList<Pair<String, Socket>>()
                for (cand in seedList) {
                    threads.execute {
                        try {
                            if (!closed) {
                                val s = connectAnnouncementWithPortFallback(localAddr, cand, 450, false)
                                if (closed) runCatching { s.close() } else hits.add(cand to s)
                            }
                        } catch (_: Throwable) {
                        } finally {
                            latch.countDown()
                        }
                    }
                }
                latch.await(550, TimeUnit.MILLISECONDS)
                if (closed) {
                    hits.forEach { runCatching { it.second.close() } }
                    throw IOException("ZEEHO投屏会话已停止")
                }
                if (hits.isNotEmpty()) {
                    val winner = seedList.firstNotNullOfOrNull { cand -> hits.firstOrNull { it.first == cand } } ?: hits.first()
                    hits.filter { it !== winner }.forEach { runCatching { it.second.close() } }
                    return winner
                }
                onLog("ZEEHO 极速探测 $seedList 未响应，并行扫描当前 Wi-Fi 子网…")
            }
        } else if (targetIp.isNotEmpty() && ZeehoPxcDiscovery.ipv4ToLong(targetIp) != null && (isLoopback || targetIp != localIp)) {
            val s = connectAnnouncementWithPortFallback(localAddr, targetIp, 3000, isLoopback)
            return targetIp to s
        } else if (!autoDiscoverOnSubnet) {
            throw IOException("请填写有效的ZEEHO仪表 IP 地址")
        }

        val candidates = ZeehoPxcDiscovery.candidates(
            localIp = localIp,
            prefixLength = prefixLen,
            preferredIp = targetIp.takeIf { it.isNotEmpty() },
            previousIp = previousIp
        )
        if (candidates.isEmpty()) {
            throw IOException("当前 Wi-Fi 子网无可用扫描地址 ($localIp/$prefixLen)")
        }

        onLog("ZEEHO正在自动查找仪表 IP（本机 $localIp/$prefixLen，扫描 TCP ${ports.announcement}）")
        val batchSize = 32
        var idx = 0
        while (idx < candidates.size) {
            checkHealth()
            val batch = candidates.subList(idx, min(idx + batchSize, candidates.size))
            val latch = CountDownLatch(batch.size)
            val hits = CopyOnWriteArrayList<Pair<String, Socket>>()
            for (cand in batch) {
                threads.execute {
                    try {
                        if (!closed) {
                            val s = openOutboundSocket(localAddr, cand, ports.announcement, 280)
                            if (closed) {
                                runCatching { s.close() }
                            } else {
                                hits.add(cand to s)
                            }
                        }
                    } catch (_: Throwable) {
                        // Unreachable host in batch
                    } finally {
                        latch.countDown()
                    }
                }
            }
            latch.await(650, TimeUnit.MILLISECONDS)
            if (closed) {
                hits.forEach { runCatching { it.second.close() } }
                throw IOException("ZEEHO投屏会话已停止")
            }
            for (cand in batch) {
                val matched = hits.firstOrNull { it.first == cand }
                if (matched != null) {
                    hits.filter { it.first != cand }.forEach { runCatching { it.second.close() } }
                    onLog("ZEEHO自动发现仪表 IP：${matched.first}:${ports.announcement}")
                    return matched
                }
            }
            idx += batchSize
        }
        throw SocketTimeoutException("自动查找未发现ZEEHO仪表（本机 $localIp），请确认已连上ZEEHO Wi-Fi 并开启仪表投屏")
    }

    private fun resolvePrefixLength(ip: String): Int {
        runCatching {
            val ifaces = NetworkInterface.getNetworkInterfaces() ?: return 24
            while (ifaces.hasMoreElements()) {
                val iface = ifaces.nextElement()
                for (ia in iface.interfaceAddresses) {
                    val addr = ia.address
                    if (addr is Inet4Address && addr.hostAddress == ip) {
                        val len = ia.networkPrefixLength.toInt()
                        if (len in 1..30) return len
                    }
                }
            }
        }
        return 24
    }

    // MARK: - Reverse-Connect Accept & Channel Loops

    private fun acceptLoop(server: ServerSocket, port: Int) {
        try {
            while (!closed) {
                val client = track(server.accept())
                val expected = targetAddress
                if (expected != null && expected != client.inetAddress) {
                    runCatching { client.close() }
                    continue
                }
                client.tcpNoDelay = true
                onLog("ZEEHO TCP $port 已回连")
                if (ports.isVideo(port)) {
                    if (videoSocket == null && !closed) {
                        videoSocket = client
                        videoArrived.countDown()
                    } else {
                        runCatching { client.close() }
                    }
                } else {
                    threads.execute {
                        try {
                            if (ports.isAuxiliary(port)) {
                                handleAuxiliary(client)
                            } else {
                                handleControl(client)
                            }
                        } catch (e: Exception) {
                            fail(e)
                        }
                    }
                }
            }
        } catch (e: Exception) {
            fail(e)
        }
    }

    private fun handleControl(socket: Socket) {
        socket.soTimeout = 0
        val input = socket.getInputStream()
        var reverseStarted = false
        while (!closed) {
            val req = ZeehoPxcProtocol.readControl(input)
            var responseJson: String? = null
            var shouldReply = true
            when (req.command) {
                0x10000, 0x20000, 0x10740, 0x10040, 0x7000_0000, 0x10690, 0x10780, 0x103e0 -> Unit
                0x0, 0x20021, 0x20031, 0x204c1, 0x20491, 0x20051, 0x20591, 0x205a1, 0x7000_0001, 0x8000_0010.toInt() -> {
                    shouldReply = false
                }
                0x10010 -> {
                    val info = JSONObject(ZeehoPxcProtocol.payloadStringTrimmingNul(req.payload))
                    val name = info.optString("HUName")
                    val huid = info.optString("HUID")
                    if (name.isEmpty() || name.toByteArray(StandardCharsets.UTF_8).size > 128 || huid.isEmpty()) {
                        throw IOException("ZEEHO仪表设备资料缺少 HUName 或 HUID")
                    }
                    if (name == "TL-DASH-V2") {
                        throw IOException("目标仪表为台铃 TL-DASH-V2，非ZEEHO协议")
                    }
                    val id = identity ?: throw IOException("本机 RSA 身份未初始化")
                    val sig = id.signHuid(huid)
                    huName = name
                    instrumentHuid = huid
                    signedHuid = sig
                    responseJson = JSONObject()
                        .put("pxcVersion", "1.0.2")
                        .put("phoneUUID", id.phoneId)
                        .put("phoneBrand", Build.BRAND ?: "Android")
                        .put("phoneModel", Build.MODEL ?: "Android")
                        .put("phoneOsVersion", Build.VERSION.SDK_INT.toString())
                        .put("phoneOs", "Android")
                        .put("package", appContext.packageName)
                        .put("versionCode", BuildConfig.VERSION_CODE)
                        .put("token", 0)
                        .put("pubkey", id.publicKeySpkiBase64())
                        .put("encryptedHUID", Base64.encodeToString(sig, Base64.NO_WRAP))
                        .put("bluetoothName", "")
                        .put("supportH264IFrame", true)
                        .put("supportFunctionEx", 1073741952)
                        .toString()
                    sendControl(socket, req.command + 1, responseJson, req.identifier)
                    identified.countDown()
                    onLog("ZEEHO仪表报告 HUName=$name，已回应本机 RSA 身份")
                    continue
                }
                0x10450 -> {
                    val nowMs = System.currentTimeMillis()
                    val tz = TimeZone.getDefault()
                    responseJson = JSONObject()
                        .put("time", nowMs)
                        .put("currentTime", nowMs + tz.getOffset(nowMs))
                        .put("currentTimeZone", tz.id)
                        .toString()
                }
                else -> {
                    val extAck = ZeehoPxcProtocol.extensionAckReply(req)
                    if (extAck != null) {
                        writeSynchronized(socket, extAck)
                    }
                    shouldReply = false
                }
            }
            if (shouldReply) {
                sendControl(socket, req.command + 1, responseJson, req.identifier)
            }
            if (req.command == 0x20000 && !reverseStarted) {
                reverseStarted = true
                reverseControl = socket
                // Match iOS ZeehoPXCStreamer: send the full 6-command MotoPlay startup sequence unconditionally
                // (AE3 5-inch requires all six before issuing 0x70 media start, and 6.2-inch accepts them cleanly).
                sendControl(socket, 0x204c0, "{\"state\":0,\"msg\":\"\"}", identifier = 1)
                sendControl(socket, 0x20020, ZeehoPxcProtocol.encodeDisplayJson(displayWidth, displayHeight, mode = 2), identifier = 2)
                sendControl(socket, 0x20030, ZeehoPxcProtocol.encodeDisplayJson(displayWidth, displayHeight, mode = 1), identifier = 3)
                sendControl(socket, 0x20050, null, identifier = 4)
                sendControl(socket, 0x205a0, "{\"isMaskVisible\":false}", identifier = 5)
                sendControl(socket, 0x20590, "{\"control\":1}", identifier = 6)
                reverseControlReady.countDown()
                onLog("ZEEHO已发送开始投屏通知 (0x204c0..0x205a0 + 0x20590 control=1)")
                threads.execute { keepaliveLoop(socket) }
            }
        }
    }

    private fun keepaliveLoop(socket: Socket) {
        try {
            var id = 7
            while (!closed && !socket.isClosed) {
                Thread.sleep(1000)
                if (!closed) {
                    sendControl(socket, 0x7000_0000, null, id++)
                }
            }
        } catch (_: InterruptedException) {
            Thread.currentThread().interrupt()
        } catch (e: IOException) {
            fail(e)
        }
    }

    private fun handleAuxiliary(socket: Socket) {
        socket.soTimeout = 0
        val input = socket.getInputStream()
        val output = socket.getOutputStream()
        var configured = false
        while (!closed) {
            val req = ZeehoPxcProtocol.readAuxiliary(input)
            when (req.command) {
                0x10 -> {
                    if (req.payload.size < 32) {
                        throw IOException("ZEEHO媒体配置载荷不足 32 字节")
                    }
                    val bb = ByteBuffer.wrap(req.payload).order(ByteOrder.LITTLE_ENDIAN)
                    val reportedW = bb.short.toInt() and 0xFFFF
                    val reportedH = bb.short.toInt() and 0xFFFF
                    val reported = ZeehoFrameSize(reportedW, reportedH)
                    val requested = ZeehoFrameSize(displayWidth, displayHeight)
                    val negotiated = ZeehoFrameSize.resolveForRequestedSize(reported, requested)
                        ?: throw IOException("ZEEHO仪表不支持上报尺寸：$reported")
                    if (!identified.await(5, TimeUnit.SECONDS)) {
                        throw IOException("媒体配置早于有效仪表身份")
                    }
                    val expectedSig = signedHuid ?: throw IOException("缺少本机签名")
                    val huid = instrumentHuid ?: throw IOException("缺少仪表 HUID")
                    val id = identity ?: throw IOException("缺少本机 RSA 身份")
                    val echoed = Base64.decode(
                        Arrays.copyOfRange(req.payload, 32, req.payload.size),
                        Base64.DEFAULT
                    )
                    if (!echoed.contentEquals(expectedSig)) {
                        throw IOException("ZEEHO媒体身份回显不匹配")
                    }
                    id.verifyEchoedSignature(echoed, huid)
                    negotiatedSize = negotiated
                    val cfgPayload = ZeehoPxcProtocol.encodeMediaConfiguration(negotiated)
                    output.write(ZeehoPxcProtocol.encodeAuxiliary(0x11, req.token, cfgPayload))
                    output.flush()
                    configured = true
                    onLog("ZEEHO媒体身份校验通过：仪表上报 $reported · App设置 $requested -> 回应 H.264 / $negotiated")
                }
                0x70 -> {
                    if (!configured) throw IOException("仪表在媒体配置完成前请求启动")
                    output.write(ZeehoPxcProtocol.encodeAuxiliary(0x71, req.token))
                    output.flush()
                    mediaStarted.countDown()
                }
                0x40 -> {
                    output.write(ZeehoPxcProtocol.encodeAuxiliary(0x41, req.token))
                    output.flush()
                }
                0x30 -> {
                    val body = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN)
                        .putInt(5002).putInt(1).array()
                    output.write(ZeehoPxcProtocol.encodeAuxiliary(0x31, req.token, body))
                    output.flush()
                }
                0x60 -> {
                    output.write(
                        ZeehoPxcProtocol.encodeAuxiliary(
                            0x61,
                            req.token,
                            "{\"supportFunction\":0}".toByteArray(StandardCharsets.UTF_8)
                        )
                    )
                    output.flush()
                }
                0x20 -> Unit // Ignore screen touch events
                else -> {
                    output.write(ZeehoPxcProtocol.encodeAuxiliary(0x7f02, req.token))
                    output.flush()
                }
            }
        }
    }

    private fun sendControl(socket: Socket, command: Int, json: String?, identifier: Int = 0) {
        writeSynchronized(socket, ZeehoPxcProtocol.encodeControlJson(command, json, identifier))
    }

    private fun writeSynchronized(socket: Socket, bytes: ByteArray) {
        synchronized(socket) {
            val out = socket.getOutputStream()
            out.write(bytes)
            out.flush()
        }
    }

    private fun fail(e: Exception) {
        if (!closed && failure == null) {
            failure = if (e is IOException) e else IOException(e.message ?: e.javaClass.simpleName, e)
            close()
        }
    }
}

/**
 * Pull-mode H.264 streamer for ZEEHO 6.2-inch TFT dashboards on Android over PXC/MotoPlay reverse TCP.
 * Integrated under `AndroidNinebotStreamer` so `DashboardRuntime` works identically across Ninebot & ZEEHO.
 */
class AndroidZeehoStreamer(private val appContext: Context) {

    private val mainHandler = Handler(Looper.getMainLooper())
    private val stateLock = Any()
    private val frameLock = Object()
    private val wakeLock = Object()
    private val generationCounter = AtomicLong(0L)

    private data class PreWarmedEncoderEntry(
        val width: Int,
        val height: Int,
        val fps: Int,
        val bitrate: Int,
        val encoder: AndroidH264Encoder,
        val createdAtMs: Long
    )

    private val preWarmLock = Any()
    @Volatile private var preWarmedEncoder: PreWarmedEncoderEntry? = null
    @Volatile private var preWarmInFlight: Boolean = false
    private val preWarmExpiryRunnable = Runnable { releasePreWarmedEncoder() }

    @Volatile private var active = false
    private var activeModel: NinebotDashboardModel = NinebotDashboardModel.ZEEHO_SIX_TWO_INCH
    private var targetFps: Int = 30
    private var bitrateOverride: Int? = null
    private var encoderNeedsRebuild = false
    private var configuredTargetIp: String = "192.168.0.1"
    private var explicitLocalIp: String? = null
    private var preferP2pInterface: Boolean = false
    private var preferredInterfaceName: String? = null
    private var allowP2pInterfaceFallback: Boolean = true
    private var activeConnection: AndroidZeehoPxcConnection? = null

    private var stagingBitmap: Bitmap? = null
    private var stagingCanvas: Canvas? = null
    private var hasFrame = false
    private var activeFrameOwnerGen: Long = 0L
    private var frameSessionSeq: Long = 0L
    private var activeFrameSessionGen: Long = 0L
    private var latestFrameGen: Long = 0L

    private var currentStats = NinebotStreamStats(dashboardModel = NinebotDashboardModel.ZEEHO_SIX_TWO_INCH)
    @Volatile private var acceptsFrames = false

    var onStats: ((NinebotStreamStats) -> Unit)? = null
    var onLog: ((String) -> Unit)? = null
    var onVideoDemandChanged: ((Boolean) -> Unit)? = null
    var boundNetworkProvider: (() -> Network?)? = null
    var boundLocalIpProvider: (() -> String?)? = null

    val stats: NinebotStreamStats
        get() = synchronized(stateLock) { currentStats }

    val acceptsVideoFrames: Boolean
        get() = acceptsFrames

    fun start(
        targetIP: String,
        localIP: String? = null,
        preferP2pInterface: Boolean = false,
        preferredInterfaceName: String? = null,
        allowP2pInterfaceFallback: Boolean = true,
        model: NinebotDashboardModel = NinebotDashboardModel.ZEEHO_SIX_TWO_INCH,
        fps: Int = 25,
        bitrate: Int? = null
    ) {
        val clampedFps = fps.coerceIn(8, model.maxFps)
        val cleanedIp = targetIP.trim()
        val gen: Long
        val prevConn: AndroidZeehoPxcConnection?
        val demandChanged: Boolean
        synchronized(stateLock) {
            gen = generationCounter.incrementAndGet()
            active = true
            demandChanged = acceptsFrames
            acceptsFrames = false
            activeModel = model
            targetFps = clampedFps
            bitrateOverride = bitrate
            encoderNeedsRebuild = false
            configuredTargetIp = cleanedIp
            explicitLocalIp = localIP
            this.preferP2pInterface = preferP2pInterface
            this.preferredInterfaceName = preferredInterfaceName
            this.allowP2pInterfaceFallback = allowP2pInterfaceFallback
            prevConn = activeConnection
            activeConnection = null
            val initBps = bitrate ?: model.recommendedBitrate(clampedFps)
            currentStats = NinebotStreamStats(
                isRunning = true,
                isConnected = false,
                statusText = "正在连接${model.shortActionTitle}…",
                dashboardModel = model,
                activeBitrateKbps = initBps / 1000,
                targetIP = cleanedIp.ifEmpty { "自动查找" },
                localIP = localIP ?: AndroidNetworkAddress.wifiIPv4() ?: "auto"
            )
        }
        runCatching { prevConn?.close() }
        synchronized(frameLock) {
            if (gen > activeFrameOwnerGen) {
                activeFrameOwnerGen = gen
                activeFrameSessionGen = 0L
                hasFrame = false
                latestFrameGen = 0L
            }
            frameLock.notifyAll()
        }
        wakeAll()
        if (demandChanged) notifyVideoDemand(false)
        publishStats()

        Thread({ runSessionLoop(gen) }, "NinebotDash-Zeeho-$gen").apply {
            isDaemon = true
            start()
        }
    }

    fun updateRoute(
        targetIP: String,
        preferP2pInterface: Boolean,
        preferredInterfaceName: String?,
        allowP2pInterfaceFallback: Boolean = true,
        forceReconnectIfDisconnected: Boolean = false
    ) {
        val cleaned = targetIP.trim()
        val connToRestart: AndroidZeehoPxcConnection? = synchronized(stateLock) {
            if (!active) return
            val unchanged = configuredTargetIp == cleaned &&
                this.preferP2pInterface == preferP2pInterface &&
                this.preferredInterfaceName == preferredInterfaceName &&
                this.allowP2pInterfaceFallback == allowP2pInterfaceFallback
            if (unchanged) {
                if (forceReconnectIfDisconnected && !currentStats.isConnected) {
                    activeConnection
                } else {
                    return
                }
            } else {
                configuredTargetIp = cleaned
                this.preferP2pInterface = preferP2pInterface
                this.preferredInterfaceName = preferredInterfaceName
                this.allowP2pInterfaceFallback = allowP2pInterfaceFallback
                activeConnection
            }
        }
        runCatching { connToRestart?.close() }
        wakeAll()
    }

    fun updateFps(fps: Int, bitrate: Int? = null) {
        val updated: Pair<Int, Int>? = synchronized(stateLock) {
            if (!active) return@synchronized null
            val clamped = fps.coerceIn(8, activeModel.maxFps)
            if (targetFps == clamped && bitrateOverride == bitrate) return@synchronized null
            targetFps = clamped
            bitrateOverride = bitrate
            encoderNeedsRebuild = true
            val bps = bitrate ?: activeModel.recommendedBitrate(clamped)
            currentStats = currentStats.copy(activeBitrateKbps = bps / 1000)
            clamped to bps
        }
        if (updated != null) {
            emitLog("ZEEHO推流参数已实时更新：${updated.first} FPS，目标码率 ${updated.second / 1000} kbps")
            publishStats()
        }
    }

    fun submitFrame(bitmap: Bitmap) {
        val w = bitmap.width
        val h = bitmap.height
        if (w <= 0 || h <= 0) return
        synchronized(frameLock) {
            val sessionGen = activeFrameSessionGen
            if (sessionGen == 0L) return
            val sb = stagingBitmap?.takeIf { it.width == w && it.height == h }
                ?: Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888).also {
                    stagingBitmap = it
                    stagingCanvas = Canvas(it)
                }
            stagingCanvas?.drawBitmap(bitmap, 0f, 0f, null)
            hasFrame = true
            latestFrameGen = sessionGen
            frameLock.notifyAll()
        }
    }

    fun retryNow() {
        val conn = synchronized(stateLock) { activeConnection }
        runCatching { conn?.close() }
        wakeAll()
    }

    fun preWarmEncoder(
        model: NinebotDashboardModel,
        fps: Int,
        bitrate: Int? = null
    ) {
        if (active) return
        val clampedFps = fps.coerceIn(8, model.maxFps)
        val w = model.width
        val h = model.height
        val pixelScale = max(
            1.0,
            (w.toDouble() * h.toDouble()) /
                (ZeehoFrameSize.STANDARD_62.width.toDouble() * ZeehoFrameSize.STANDARD_62.height.toDouble())
        )
        val baseBps = bitrate ?: model.recommendedBitrate(clampedFps)
        val scaledBps = (baseBps * pixelScale).roundToInt().coerceIn(600_000, 24_000_000)

        synchronized(preWarmLock) {
            val cur = preWarmedEncoder
            if (cur != null && cur.width == w && cur.height == h && cur.fps == clampedFps && cur.bitrate == scaledBps) {
                mainHandler.removeCallbacks(preWarmExpiryRunnable)
                mainHandler.postDelayed(preWarmExpiryRunnable, 45_000L)
                return
            }
            if (preWarmInFlight) return
            preWarmInFlight = true
            preWarmedEncoder = null
            cur?.let { runCatching { it.encoder.release() } }
        }

        Thread({
            var built: AndroidH264Encoder? = null
            try {
                if (active) return@Thread
                built = AndroidH264Encoder(
                    width = w,
                    height = h,
                    fps = clampedFps,
                    bitrate = scaledBps,
                    fullRangeColor = true,
                    iFrameIntervalSec = 1,
                    onDiagnostic = { emitLog("ZEEHO预热编码器：$it") }
                )
                val installed = synchronized(preWarmLock) {
                    preWarmInFlight = false
                    if (active) {
                        false
                    } else {
                        preWarmedEncoder?.let { runCatching { it.encoder.release() } }
                        preWarmedEncoder = PreWarmedEncoderEntry(
                            width = w,
                            height = h,
                            fps = clampedFps,
                            bitrate = scaledBps,
                            encoder = built!!,
                            createdAtMs = SystemClock.elapsedRealtime()
                        )
                        true
                    }
                }
                if (installed) {
                    mainHandler.removeCallbacks(preWarmExpiryRunnable)
                    mainHandler.postDelayed(preWarmExpiryRunnable, 45_000L)
                    emitLog("⚡ 已并行预热 ZEEHO H.264 编码器 (${w}×${h} @ ${clampedFps} FPS / ${scaledBps / 1000} kbps)")
                } else {
                    runCatching { built?.release() }
                }
            } catch (_: Throwable) {
                synchronized(preWarmLock) { preWarmInFlight = false }
                runCatching { built?.release() }
            }
        }, "NinebotDash-ZeehoPreWarm").apply {
            isDaemon = true
            start()
        }
    }

    private fun takeMatchingPreWarmedEncoder(
        width: Int,
        height: Int,
        fps: Int,
        bitrate: Int,
        failedCandidates: Set<String>
    ): AndroidH264Encoder? {
        val entry = synchronized(preWarmLock) {
            val cur = preWarmedEncoder
            preWarmedEncoder = null
            cur
        } ?: return null
        mainHandler.removeCallbacks(preWarmExpiryRunnable)
        val ageMs = SystemClock.elapsedRealtime() - entry.createdAtMs
        val candidateKey = entry.encoder.activeCandidateKey
        val matches = ageMs in 0L..50_000L &&
            entry.width == width &&
            entry.height == height &&
            entry.fps == fps &&
            entry.bitrate == bitrate &&
            candidateKey !in failedCandidates
        return if (matches) {
            entry.encoder
        } else {
            runCatching { entry.encoder.release() }
            null
        }
    }

    fun releasePreWarmedEncoder() {
        mainHandler.removeCallbacks(preWarmExpiryRunnable)
        val entry = synchronized(preWarmLock) {
            val cur = preWarmedEncoder
            preWarmedEncoder = null
            cur
        }
        entry?.let { runCatching { it.encoder.release() } }
    }

    fun stop() {
        releasePreWarmedEncoder()
        val stopGen: Long
        val conn: AndroidZeehoPxcConnection?
        val wasActive: Boolean
        val demandChanged: Boolean
        synchronized(stateLock) {
            stopGen = generationCounter.incrementAndGet()
            wasActive = active
            active = false
            demandChanged = acceptsFrames
            acceptsFrames = false
            conn = activeConnection
            activeConnection = null
            currentStats = currentStats.copy(
                isRunning = false,
                isConnected = false,
                currentFps = 0.0,
                currentKbps = 0.0,
                currentRttMs = 0.0,
                portConflictDetected = false,
                portConflictMessage = null,
                statusText = if (currentStats.statusText.startsWith("推流失败")) currentStats.statusText else "已停止"
            )
        }
        synchronized(frameLock) {
            if (stopGen > activeFrameOwnerGen) {
                activeFrameOwnerGen = stopGen
                activeFrameSessionGen = 0L
                hasFrame = false
                latestFrameGen = 0L
            }
            frameLock.notifyAll()
        }
        runCatching { conn?.close() }
        wakeAll()
        if (demandChanged) notifyVideoDemand(false)
        if (wasActive) publishStats()
    }

    // MARK: - Session Loop

    private fun isCurrent(gen: Long): Boolean = active && generationCounter.get() == gen

    private fun wakeAll() {
        synchronized(wakeLock) { wakeLock.notifyAll() }
        synchronized(frameLock) { frameLock.notifyAll() }
    }

    private fun waitRetry(ms: Long, gen: Long) {
        val deadline = SystemClock.elapsedRealtime() + ms
        synchronized(wakeLock) {
            while (isCurrent(gen)) {
                val rem = deadline - SystemClock.elapsedRealtime()
                if (rem <= 0L) break
                runCatching { wakeLock.wait(rem) }
            }
        }
    }

    private fun fastRetryDelayMs(attempt: Int): Long = when {
        attempt <= 1 -> 350L
        attempt == 2 -> 600L
        attempt == 3 -> 1_000L
        else -> 2_000L
    }

    private fun runSessionLoop(gen: Long) {
        var attempt = 0
        val failedCandidates = LinkedHashSet<String>()
        while (isCurrent(gen)) {
            attempt += 1
            val params = synchronized(stateLock) {
                SessionParams(
                    targetIp = configuredTargetIp,
                    localIp = explicitLocalIp,
                    preferP2p = preferP2pInterface,
                    preferredIface = preferredInterfaceName,
                    allowP2pFallback = allowP2pInterfaceFallback,
                    model = activeModel
                )
            }
            val cfgTarget = params.targetIp
            val expLocal = params.localIp
            val preferP2p = params.preferP2p
            val prefIface = params.preferredIface
            val allowP2pFallback = params.allowP2pFallback
            val model = params.model

            val boundNet = if (!cfgTarget.startsWith("127.") && !preferP2p) boundNetworkProvider?.invoke() else null
            val boundIp = if (!cfgTarget.startsWith("127.") && !preferP2p) boundLocalIpProvider?.invoke() else null
            val resolvedLocal = expLocal
                ?: boundIp?.takeIf { it.isNotBlank() }
                ?: resolveLocalIpForZeeho(cfgTarget, preferP2p, prefIface, allowP2pFallback)
            if (resolvedLocal.isNullOrBlank()) {
                updateStatus(
                    gen = gen,
                    isConnected = false,
                    statusText = "未检测到 Wi-Fi 连接 · 等待连上ZEEHO仪表 Wi-Fi…",
                    localIp = "未连接",
                    portConflict = false,
                    portConflictMsg = null
                )
                if (attempt == 1 || attempt % 5 == 0) {
                    emitLog("ZEEHO投屏等待 Wi-Fi 就绪：未找到活跃ZEEHO Wi-Fi/P2P IPv4，请确认手机已连上ZEEHO仪表 Wi-Fi 或直连ZEEHO仪表")
                }
                waitRetry(fastRetryDelayMs(attempt), gen)
                continue
            }

            val localIsP2p = preferP2p || AndroidNetworkAddress.allInterfaceIPv4().any {
                it.ip == resolvedLocal && it.name.startsWith("p2p", ignoreCase = true)
            }
            val network = if (!cfgTarget.startsWith("127.")) {
                boundNet
                    ?: AndroidNetworkAddress.findNetworkForTarget(
                        context = appContext,
                        preferredInterfaceName = prefIface,
                        targetIp = cfgTarget.ifBlank { resolvedLocal },
                        preferP2p = localIsP2p,
                        resolvedLocalIp = resolvedLocal
                    )
                    ?: if (localIsP2p) null else AndroidNetworkAddress.findWifiNetwork(appContext)
            } else {
                null
            }

            updateStatus(
                gen = gen,
                isConnected = false,
                statusText = if (attempt == 1) "正在连接${model.shortActionTitle}…" else "正在重新连接ZEEHO仪表（第 $attempt 次）…",
                localIp = resolvedLocal,
                portConflict = false,
                portConflictMsg = null
            )

            val conn = AndroidZeehoPxcConnection(
                appContext = appContext,
                localIp = resolvedLocal,
                configuredTargetIp = cfgTarget,
                network = network,
                ports = ZeehoPxcPorts.ANDROID_AE3_AUTO,
                displayWidth = model.width,
                displayHeight = model.height,
                autoDiscoverOnSubnet = !cfgTarget.startsWith("127."),
                onLog = { emitLog(it) }
            )
            synchronized(stateLock) {
                if (isCurrent(gen)) activeConnection = conn
            }
            if (!isCurrent(gen)) {
                runCatching { conn.close() }
                return
            }

            try {
                val negotiated = conn.start()
                if (!isCurrent(gen)) {
                    runCatching { conn.close() }
                    return
                }
                attempt = 0
                streamFrames(conn, negotiated, resolvedLocal, model, gen, failedCandidates)
            } catch (t: Throwable) {
                runCatching { conn.close() }
                if (!isCurrent(gen)) return
                val isPortConflict = t is ZeehoPortInUseException || t.cause is BindException
                val msg = t.message ?: t.javaClass.simpleName
                emitLog("ZEEHO投屏会话中断：$msg")
                updateStatus(
                    gen = gen,
                    isConnected = false,
                    statusText = if (isPortConflict) "投屏端口被占用 · 请关闭官方ZEEHO App" else "ZEEHO未就绪：$msg",
                    localIp = resolvedLocal,
                    portConflict = isPortConflict,
                    portConflictMsg = if (isPortConflict) msg else null
                )
                waitRetry(if (isPortConflict) 3000L else fastRetryDelayMs(attempt), gen)
            } finally {
                runCatching { conn.close() }
                synchronized(stateLock) {
                    if (activeConnection === conn) activeConnection = null
                }
            }
        }
    }

    private fun resolveLocalIpForZeeho(
        targetIp: String,
        preferP2p: Boolean,
        preferredIface: String?,
        allowP2pFallback: Boolean
    ): String? {
        if (targetIp.startsWith("127.")) return "127.0.0.1"
        if (!preferP2p && !allowP2pFallback) {
            val nonP2p = AndroidNetworkAddress.allInterfaceIPv4()
                .filterNot { it.name.startsWith("p2p", ignoreCase = true) }
            val matched = AndroidNetworkAddress.selectLocalIPv4(
                interfaces = nonP2p,
                targetIp = targetIp.ifBlank { "192.168.0.1" },
                preferP2p = false,
                preferredInterfaceName = null
            )
            return matched ?: nonP2p.firstOrNull { it.name.startsWith("wlan", ignoreCase = true) }?.ip
        }
        val resolved = AndroidNetworkAddress.resolveLocalIPv4(
            targetIp = targetIp.ifBlank { "192.168.0.1" },
            preferP2p = preferP2p,
            preferredInterfaceName = preferredIface
        )
        if (resolved != null) return resolved
        // Fallback to wlan0 when user switched to Zeeho while Wi-Fi AP is auto-connected.
        return AndroidNetworkAddress.wifiIPv4() ?: if (allowP2pFallback) AndroidNetworkAddress.p2pIPv4() else null
    }

    private fun streamFrames(
        conn: AndroidZeehoPxcConnection,
        negotiated: AndroidZeehoPxcConnection.NegotiatedSession,
        localIp: String,
        model: NinebotDashboardModel,
        gen: Long,
        failedCandidates: LinkedHashSet<String>
    ) {
        val size = negotiated.mediaSize
        val pixelScale = max(
            1.0,
            (size.width.toDouble() * size.height.toDouble()) /
                (ZeehoFrameSize.STANDARD_62.width.toDouble() * ZeehoFrameSize.STANDARD_62.height.toDouble())
        )

        var encoder: AndroidH264Encoder? = null
        val sessionStartNs = SystemClock.elapsedRealtimeNanos()
        var statsWindowStartSec = uptimeSec()
        var windowFrames = 0L
        var windowBytes = 0L
        var windowRttSumMs = 0.0
        var lastSummaryLogSec = statsWindowStartSec
        var lastKeyframeSec = Double.NEGATIVE_INFINITY
        var nextFrameDeadlineNs = sessionStartNs
        var sentFirstFrame = false
        var hasPendingPullRequest = false
        var pendingPullWaitMs = 0L
        val sessionGen = synchronized(frameLock) {
            // Never clear or clobber a newer start()'s frame ingress if this worker is already superseded.
            if (activeFrameOwnerGen != gen) return@synchronized 0L
            frameSessionSeq += 1L
            activeFrameSessionGen = 0L
            hasFrame = false
            latestFrameGen = 0L
            frameSessionSeq
        }
        if (sessionGen == 0L || !isCurrent(gen)) return

        synchronized(stateLock) {
            if (isCurrent(gen)) {
                currentStats = currentStats.copy(
                    isConnected = true,
                    targetIP = negotiated.targetIp,
                    localIP = localIp,
                    portConflictDetected = false,
                    portConflictMessage = null,
                    statusText = "ZEEHO已连接 ($size) · 等待仪表拉帧…"
                )
            }
        }
        publishStats()

        var sessionEncodeBitmap: Bitmap? = null
        var sessionEncodeCanvas: Canvas? = null
        try {
            while (isCurrent(gen)) {
                conn.checkHealth()

                if (sentFirstFrame && !hasPendingPullRequest) {
                    val remNs = nextFrameDeadlineNs - SystemClock.elapsedRealtimeNanos()
                    if (remNs > 500_000L) {
                        val sleepNs = if (remNs > 3_000_000L) min(remNs - 1_000_000L, 25_000_000L) else remNs
                        val sleepMs = sleepNs / 1_000_000L
                        val extraNs = (sleepNs % 1_000_000L).toInt()
                        Thread.sleep(sleepMs, extraNs)
                        continue
                    }
                }

                // Wait for the instrument's 0x0072 frame pull request BEFORE activating upstream rendering,
                // so a dashboard that handshook without entering the projection screen incurs 0 render cost.
                // Preserve a received pull request across waitAndSnapshotLatestBitmap timeouts so a slow
                // wake-up never discards the dashboard's pending 0x0072 request.
                if (!hasPendingPullRequest) {
                    pendingPullWaitMs = conn.waitForH264Request(timeoutMs = 5000)
                    if (!isCurrent(gen)) break
                    hasPendingPullRequest = true
                    synchronized(frameLock) {
                        if (activeFrameOwnerGen == gen && isCurrent(gen)) {
                            activeFrameSessionGen = sessionGen
                        }
                    }
                    val demandActivated = synchronized(stateLock) {
                        if (isCurrent(gen) && !acceptsFrames) {
                            acceptsFrames = true
                            true
                        } else {
                            false
                        }
                    }
                    if (demandActivated) notifyVideoDemand(true)
                }
                val pullWaitMs = pendingPullWaitMs

                val frameBitmap = waitAndSnapshotLatestBitmap(gen, sessionGen, conn, size.width, size.height) { w, h ->
                    val existing = sessionEncodeBitmap
                    if (existing != null && existing.width == w && existing.height == h) {
                        existing to sessionEncodeCanvas!!
                    } else {
                        val created = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
                        val canvas = Canvas(created)
                        sessionEncodeBitmap = created
                        sessionEncodeCanvas = canvas
                        created to canvas
                    }
                } ?: continue
                if (!isCurrent(gen)) break
                val nowNs = SystemClock.elapsedRealtimeNanos()
                val nowSec = uptimeSec()
                val (curFps, curOverride, needsRebuild) = synchronized(stateLock) {
                    val rb = encoderNeedsRebuild
                    encoderNeedsRebuild = false
                    Triple(targetFps, bitrateOverride, rb)
                }
                val intervalNs = (1_000_000_000.0 / max(1, curFps)).toLong().coerceAtLeast(1_000_000L)
                nextFrameDeadlineNs = if (nextFrameDeadlineNs + intervalNs < nowNs - intervalNs) {
                    nowNs + intervalNs
                } else {
                    nextFrameDeadlineNs + intervalNs
                }

                val baseBps = curOverride ?: model.recommendedBitrate(curFps)
                val scaledBps = (baseBps * pixelScale).roundToInt().coerceIn(600_000, 24_000_000)

                if (needsRebuild && encoder != null) {
                    runCatching { encoder?.release() }
                    encoder = null
                }

                // Every consumed 0x0072 pull request MUST receive a matching H.264 frame.
                var encoded: EncodedH264Frame? = null
                val forceIdr = !sentFirstFrame || !lastKeyframeSec.isFinite() || (nowSec - lastKeyframeSec) >= 1.0
                var emptyAttemptsOnCurrentCodec = 0
                for (attempt in 0 until 8) {
                    if (!isCurrent(gen)) break
                    try {
                        if (encoder == null) {
                            val warmed = takeMatchingPreWarmedEncoder(size.width, size.height, curFps, scaledBps, failedCandidates)
                            if (warmed != null) {
                                encoder = warmed
                                emptyAttemptsOnCurrentCodec = 0
                                emitLog("⚡ 命中预热 H.264 编码器：${encoder!!.activeCodecDescription} @ $curFps FPS / ${scaledBps / 1000} kbps（首帧 0ms 推流）")
                            } else {
                                encoder = AndroidH264Encoder(
                                    width = size.width,
                                    height = size.height,
                                    fps = curFps,
                                    bitrate = scaledBps,
                                    fullRangeColor = true,
                                    iFrameIntervalSec = 1,
                                    excludedCandidateKeys = failedCandidates,
                                    onDiagnostic = { emitLog("ZEEHO编码器：$it") }
                                )
                                emptyAttemptsOnCurrentCodec = 0
                                emitLog("ZEEHO H.264 编码器已就绪：${encoder!!.activeCodecDescription} @ $curFps FPS / ${scaledBps / 1000} kbps")
                            }
                            lastKeyframeSec = Double.NEGATIVE_INFINITY
                            synchronized(stateLock) {
                                currentStats = currentStats.copy(activeBitrateKbps = scaledBps / 1000)
                            }
                        }
                        val ptsUs = max(0L, (SystemClock.elapsedRealtimeNanos() - sessionStartNs) / 1000L)
                        val out = encoder!!.encodeBitmap(frameBitmap, ptsUs, forceKeyframe = forceIdr || attempt > 0)
                        if (out != null && out.annexB.size > 4) {
                            encoded = out
                            break
                        }
                        emptyAttemptsOnCurrentCodec += 1
                        if (emptyAttemptsOnCurrentCodec >= 3) {
                            val stalled = encoder
                            val stalledKey = stalled?.activeCandidateKey
                            val stalledDesc = stalled?.activeCodecDescription ?: "H.264"
                            runCatching { stalled?.release() }
                            encoder = null
                            emptyAttemptsOnCurrentCodec = 0
                            lastKeyframeSec = Double.NEGATIVE_INFINITY
                            if (H264CodecSelectionPolicy.shouldExcludeCandidateAfterError(
                                    candidateKey = stalledKey,
                                    failedBeforeFirstFrame = true,
                                    candidateCrashCount = 2
                                )
                            ) {
                                failedCandidates.add(stalledKey!!)
                                emitLog("⚠️ ZEEHO编码器 [$stalledDesc] 连续无输出，已自动排除并切换下一编码方案")
                            } else {
                                failedCandidates.clear()
                                emitLog("⚠️ ZEEHO编码器 [$stalledDesc] 连续无输出，正在重建编码器恢复")
                            }
                        } else {
                            Thread.sleep(10)
                        }
                    } catch (t: Throwable) {
                        val failedKey = encoder?.activeCandidateKey
                        if (H264CodecSelectionPolicy.shouldExcludeCandidateAfterError(
                                candidateKey = failedKey,
                                failedBeforeFirstFrame = true,
                                candidateCrashCount = 2
                            )
                        ) {
                            failedCandidates.add(failedKey!!)
                        } else if ((failedKey == null ||
                                failedKey == "${H264CodecSelectionPolicy.DEFAULT_FALLBACK_CODEC}|${H264CodecSelectionPolicy.InputMode.SURFACE.name}") &&
                            failedCandidates.isNotEmpty()
                        ) {
                            failedCandidates.clear()
                        }
                        runCatching { encoder?.release() }
                        encoder = null
                        emptyAttemptsOnCurrentCodec = 0
                        lastKeyframeSec = Double.NEGATIVE_INFINITY
                        emitLog("ZEEHO H.264 编码恢复：${t.message ?: t.javaClass.simpleName}")
                        Thread.sleep(20)
                    }
                }
                if (!isCurrent(gen)) break
                val frameOut = encoded ?: throw IOException("ZEEHO H.264 编码器未能产出有效帧")

                val writeMs = conn.sendH264(frameOut.annexB)
                if (frameOut.isKeyframe) {
                    lastKeyframeSec = nowSec
                }

                val frameBytes = frameOut.annexB.size.toLong() + if (sentFirstFrame) 4L else 12L
                if (!sentFirstFrame) {
                    sentFirstFrame = true
                    val hasSps = AnnexBHelper.containsNalType(7, frameOut.annexB)
                    val hasPps = AnnexBHelper.containsNalType(8, frameOut.annexB)
                    emitLog("ZEEHO首帧 H.264 已发出：$size @ 目标 $curFps FPS，${scaledBps / 1000} kbps，${frameOut.annexB.size}B (SPS=$hasSps, PPS=$hasPps)")
                }

                windowFrames += 1L
                windowBytes += frameBytes
                windowRttSumMs += (pullWaitMs + writeMs).toDouble()
                hasPendingPullRequest = false
                val elapsed = nowSec - statsWindowStartSec
                val shouldPublish = elapsed >= 1.0 || windowFrames == 1L
                var summaryLine: String? = null

                synchronized(stateLock) {
                    if (isCurrent(gen)) {
                        var next = currentStats.copy(
                            isConnected = true,
                            framesSent = currentStats.framesSent + 1L,
                            packetsSent = currentStats.packetsSent + 1L,
                            bytesSent = currentStats.bytesSent + frameBytes,
                            activeBitrateKbps = scaledBps / 1000,
                            statusText = "ZEEHO $size · 正在推流 ($curFps FPS)"
                        )
                        if (elapsed >= 1.0) {
                            val fpsVal = windowFrames.toDouble() / elapsed
                            val kbpsVal = (windowBytes.toDouble() * 8.0 / 1000.0) / elapsed
                            val rttVal = windowRttSumMs / max(1L, windowFrames).toDouble()
                            next = next.copy(currentFps = fpsVal, currentKbps = kbpsVal, currentRttMs = rttVal)
                            statsWindowStartSec = nowSec
                            windowFrames = 0L
                            windowBytes = 0L
                            windowRttSumMs = 0.0
                            if (nowSec - lastSummaryLogSec >= 30.0) {
                                lastSummaryLogSec = nowSec
                                summaryLine = String.format(
                                    Locale.US,
                                    "推流统计[ZEEHO %s]：%.1f / %d FPS | %.0f kbps (目标%dk) | 拉帧+写入 %.1fms | 累计 %d 帧 (%d KB)",
                                    size.toString(),
                                    fpsVal,
                                    curFps,
                                    kbpsVal,
                                    next.activeBitrateKbps,
                                    rttVal,
                                    next.framesSent,
                                    next.bytesSent / 1024L
                                )
                            }
                        }
                        currentStats = next
                    }
                }
                if (summaryLine != null) emitLog(summaryLine!!)
                if (shouldPublish) publishStats()
            }
        } finally {
            runCatching { encoder?.release() }
            // Atomically close frame ingress and clear buffered frame under frameLock BEFORE
            // clearing acceptsFrames so no late submitFrame can leak across TCP reconnects.
            synchronized(frameLock) {
                if (activeFrameSessionGen == sessionGen) {
                    activeFrameSessionGen = 0L
                }
                if (latestFrameGen == sessionGen) {
                    hasFrame = false
                    latestFrameGen = 0L
                }
                frameLock.notifyAll()
            }
            val demandCleared = synchronized(stateLock) {
                if (generationCounter.get() == gen && acceptsFrames) {
                    acceptsFrames = false
                    true
                } else {
                    false
                }
            }
            if (demandCleared) notifyVideoDemand(false)
        }
    }

    private fun waitAndSnapshotLatestBitmap(
        gen: Long,
        sessionGen: Long,
        conn: AndroidZeehoPxcConnection,
        targetWidth: Int,
        targetHeight: Int,
        acquireSessionBuffer: (width: Int, height: Int) -> Pair<Bitmap, Canvas>
    ): Bitmap? {
        val deadlineMs = SystemClock.elapsedRealtime() + 2_000L
        fun copyIntoTarget(src: Bitmap): Bitmap {
            val (eb, canvas) = acquireSessionBuffer(targetWidth, targetHeight)
            if (src.width == targetWidth && src.height == targetHeight) {
                canvas.drawBitmap(src, 0f, 0f, null)
            } else {
                val srcRect = android.graphics.Rect(0, 0, src.width, src.height)
                val dstRect = android.graphics.Rect(0, 0, targetWidth, targetHeight)
                val paint = android.graphics.Paint(android.graphics.Paint.FILTER_BITMAP_FLAG)
                canvas.drawBitmap(src, srcRect, dstRect, paint)
            }
            return eb
        }
        while (isCurrent(gen) && SystemClock.elapsedRealtime() < deadlineMs) {
            synchronized(frameLock) {
                val sb = stagingBitmap
                if (hasFrame && latestFrameGen == sessionGen && sb != null) {
                    return copyIntoTarget(sb)
                }
                val waitMs = min(200L, max(1L, deadlineMs - SystemClock.elapsedRealtime()))
                runCatching { frameLock.wait(waitMs) }
                val sbAfter = stagingBitmap
                if (isCurrent(gen) && hasFrame && latestFrameGen == sessionGen && sbAfter != null) {
                    return copyIntoTarget(sbAfter)
                }
            }
            runCatching { conn.checkHealth() }.onFailure { return null }
        }
        return null
    }

    private fun updateStatus(
        gen: Long,
        isConnected: Boolean,
        statusText: String,
        localIp: String,
        portConflict: Boolean,
        portConflictMsg: String?
    ) {
        var demandCleared = false
        val changed = synchronized(stateLock) {
            if (!isCurrent(gen)) return@synchronized false
            if (!isConnected && acceptsFrames) {
                acceptsFrames = false
                demandCleared = true
            }
            currentStats = currentStats.copy(
                isConnected = isConnected,
                statusText = statusText,
                localIP = localIp,
                portConflictDetected = portConflict,
                portConflictMessage = portConflictMsg,
                currentFps = if (isConnected) currentStats.currentFps else 0.0,
                currentKbps = if (isConnected) currentStats.currentKbps else 0.0,
                currentRttMs = if (isConnected) currentStats.currentRttMs else 0.0
            )
            true
        }
        if (demandCleared) notifyVideoDemand(false)
        if (changed) publishStats()
    }

    private fun notifyVideoDemand(accepts: Boolean) {
        mainHandler.post { onVideoDemandChanged?.invoke(accepts) }
    }

    private fun publishStats() {
        val snap = stats
        mainHandler.post { onStats?.invoke(snap) }
    }

    private fun emitLog(msg: String) {
        mainHandler.post { onLog?.invoke(msg) }
    }

    private fun uptimeSec(): Double = SystemClock.elapsedRealtimeNanos() / 1_000_000_000.0

    private data class SessionParams(
        val targetIp: String,
        val localIp: String?,
        val preferP2p: Boolean,
        val preferredIface: String?,
        val allowP2pFallback: Boolean,
        val model: NinebotDashboardModel
    )
}
