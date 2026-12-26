// Copyright (c) 2026 ZEE5Dash Contributors (derived from zyfzsi/NinebotDash, GPL-3.0-only)
// SPDX-License-Identifier: GPL-3.0-only

package com.zyfzsi.ninebotdash.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Bitmap
import android.graphics.BitmapShader
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.os.Handler
import android.os.SystemClock
import androidx.core.content.ContextCompat
import com.zyfzsi.ninebotdash.core.telemetry.MediaReading
import kotlin.math.max

/**
 * Pure JVM arbiter resolving live lyric / track text across 4 concurrent Android channels
 * without letting a stale channel (e.g. a MediaMetadata TITLE frozen on line 1) overwrite
 * newer lyric lines pushed by another channel (`tickerText`, `metachanged` broadcast, or
 * active `MediaController.metadata` polling).
 */
internal class MediaLyricArbiter {
    var displayedTitle: String = ""
        private set
    var activeSourceLabel: String = ""
        private set

    private var lastMetadataTitle: String = ""
    private var lastMetadataDisplayTitle: String = ""
    private var lastTickerText: String = ""
    private var lastBroadcastTrack: String = ""
    private var lastTrackSignature: String = ""

    fun reset() {
        displayedTitle = ""
        activeSourceLabel = ""
        lastMetadataTitle = ""
        lastMetadataDisplayTitle = ""
        lastTickerText = ""
        lastBroadcastTrack = ""
        lastTrackSignature = ""
    }

    /**
     * Ingests a [MediaMetadata] snapshot (either from `onMetadataChanged` or active polling).
     * Returns true if [displayedTitle] changed.
     */
    fun onMetadata(
        metaTitle: String,
        metaDisplayTitle: String,
        artist: String,
        album: String,
        durationMs: Long,
        sourceTag: String
    ): Boolean {
        val cleanTitle = metaTitle.trim()
        val cleanDisplay = metaDisplayTitle.trim()
        val sig = "${artist.trim()}|${album.trim()}|${durationMs / 1000L}"
        val trackChanged = sig != "||0" && lastTrackSignature.isNotEmpty() && sig != lastTrackSignature
        if (sig != "||0") {
            lastTrackSignature = sig
        }
        if (trackChanged) {
            // New song started: clear previous song's ticker/broadcast lines so old lyrics never linger.
            lastTickerText = ""
            lastBroadcastTrack = ""
        }

        var changed = false
        if (cleanTitle.isNotEmpty() && (cleanTitle != lastMetadataTitle || trackChanged || displayedTitle.isEmpty())) {
            lastMetadataTitle = cleanTitle
            if (displayedTitle != cleanTitle) {
                displayedTitle = cleanTitle
                activeSourceLabel = sourceTag
                changed = true
            }
        }
        if (cleanDisplay.isNotEmpty() &&
            cleanDisplay != cleanTitle &&
            (cleanDisplay != lastMetadataDisplayTitle || trackChanged)
        ) {
            lastMetadataDisplayTitle = cleanDisplay
            if (displayedTitle != cleanDisplay) {
                displayedTitle = cleanDisplay
                activeSourceLabel = "$sourceTag-DisplayTitle"
                changed = true
            }
        }
        return changed
    }

    /**
     * Ingests a live lyric update from `Notification.tickerText` (Flyme / ColorOS Fluid Cloud /
     * QQ Music / NetEase / KuGou / Soda Music status-bar lyrics).
     */
    fun onNotificationTicker(tickerText: String): Boolean {
        val clean = tickerText.trim()
        if (clean.isEmpty() || clean == lastTickerText) return false
        lastTickerText = clean
        if (displayedTitle != clean) {
            displayedTitle = clean
            activeSourceLabel = "NotificationTicker"
            return true
        }
        return false
    }

    /**
     * Ingests a legacy car-Bluetooth lyric broadcast (`com.android.music.metachanged`, etc.).
     */
    fun onMusicBroadcast(trackText: String): Boolean {
        val clean = trackText.trim()
        if (clean.isEmpty() || clean == lastBroadcastTrack) return false
        lastBroadcastTrack = clean
        if (displayedTitle != clean) {
            displayedTitle = clean
            activeSourceLabel = "MusicBroadcast"
            return true
        }
        return false
    }
}

/**
 * Multi-channel Android music & Bluetooth lyric monitor combining:
 * 1. `MediaController.Callback` (`onMetadataChanged` + `onPlaybackStateChanged`)
 * 2. Active 350ms `MediaController.metadata` polling + 1.4s session re-discovery (defeats ColorOS
 *    dropped/throttled `onMetadataChanged` binder callbacks & swapped secondary sessions)
 * 3. `NotificationListenerService.onNotificationPosted` (`notification.tickerText` / Flyme-ColorOS
 *    status-bar & Fluid Cloud live lyrics)
 * 4. Legacy car-Bluetooth AVRCP lyric broadcasts (`com.android.music.metachanged`, etc.)
 */
class ZeehoMediaSessionMonitor(
    context: Context,
    private val mainHandler: Handler
) {
    companion object {
        private const val ART_SIZE_PX = 128
        private const val ART_CORNER_RADIUS_PX = 16f
        private const val PAUSE_GRACE_MS = 2_500L
        private const val METADATA_POLL_INTERVAL_MS = 350L
        private const val SESSION_RESCAN_EVERY_N_TICKS = 4 // ~1.4s
    }

    private val appContext = context.applicationContext
    private val mediaSessionManager =
        appContext.getSystemService(Context.MEDIA_SESSION_SERVICE) as? MediaSessionManager

    private val lock = Any()
    private val arbiter = MediaLyricArbiter()
    private var attached = false
    private var broadcastRegistered = false
    private var activeController: MediaController? = null
    private var pollTickCounter = 0

    private var rawPlaying: Boolean = false
    private var pausedAtElapsedMs: Long = 0L
    private var artist: String = ""
    private var album: String = ""
    private var durationMs: Long = 0L
    private var basePositionMs: Long = 0L
    private var basePositionUpdateMs: Long = 0L
    private var playbackSpeed: Float = 1f
    private var cachedArtBitmap: Bitmap? = null
    private var cachedArtSignature: String = ""
    private var artToken: Int = 0
    private var loggedSourceLabel: String = ""

    @Volatile
    private var demoArtBitmap: Bitmap? = null

    var onAlbumArtChanged: ((Bitmap?) -> Unit)? = null
    var onPermissionStateChanged: ((Boolean) -> Unit)? = null
    var onLog: ((String) -> Unit)? = null

    private val sessionsChangedListener = MediaSessionManager.OnActiveSessionsChangedListener { controllers ->
        mainHandler.post { bindBestController(controllers.orEmpty()) }
    }

    private val controllerCallback = object : MediaController.Callback() {
        override fun onMetadataChanged(metadata: MediaMetadata?) {
            updateFromMetadata(metadata, sourceTag = "MediaSessionCallback")
        }

        override fun onPlaybackStateChanged(state: PlaybackState?) {
            updateFromPlaybackState(state)
            // Pull latest metadata on playback state changes in case onMetadataChanged was dropped.
            runCatching { activeController?.metadata }.getOrNull()?.let {
                updateFromMetadata(it, sourceTag = "MediaSessionStatePull")
            }
        }

        override fun onSessionDestroyed() {
            mainHandler.post { refreshSessions() }
        }
    }

    private val musicBroadcastReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent == null) return
            val track = intent.getStringExtra("track")?.trim().orEmpty()
            val bcArtist = intent.getStringExtra("artist")?.trim().orEmpty()
            val bcAlbum = intent.getStringExtra("album")?.trim().orEmpty()
            val hasPlayingExtra = intent.hasExtra("playing")
            val bcPlaying = if (hasPlayingExtra) intent.getBooleanExtra("playing", false) else null

            var logSrc: String? = null
            synchronized(lock) {
                if (bcArtist.isNotEmpty() && artist.isEmpty()) artist = bcArtist
                if (bcAlbum.isNotEmpty() && album.isEmpty()) album = bcAlbum
                if (bcPlaying != null) {
                    val now = SystemClock.elapsedRealtime()
                    if (rawPlaying && !bcPlaying) pausedAtElapsedMs = now else if (bcPlaying) pausedAtElapsedMs = 0L
                    rawPlaying = bcPlaying
                }
                if (track.isNotEmpty() && arbiter.onMusicBroadcast(track)) {
                    if (arbiter.activeSourceLabel != loggedSourceLabel) {
                        loggedSourceLabel = arbiter.activeSourceLabel
                        logSrc = arbiter.activeSourceLabel
                    }
                }
            }
            logSrc?.let { onLog?.invoke("实时歌词通道已接入：$it") }
            // Also refresh active MediaController metadata when a music broadcast fires.
            mainHandler.post {
                runCatching { activeController?.metadata }.getOrNull()?.let {
                    updateFromMetadata(it, sourceTag = "MediaSessionPoll")
                }
            }
        }
    }

    private val metadataPollRunnable = object : Runnable {
        override fun run() {
            if (!attached) return
            pollTickCounter += 1
            val ctrl = activeController
            if (ctrl != null) {
                runCatching { ctrl.playbackState }.getOrNull()?.let { updateFromPlaybackState(it) }
                runCatching { ctrl.metadata }.getOrNull()?.let {
                    updateFromMetadata(it, sourceTag = "MediaSessionPoll")
                }
            }
            if (pollTickCounter % SESSION_RESCAN_EVERY_N_TICKS == 0) {
                rescanActiveSessionsQuietly()
            }
            mainHandler.postDelayed(this, METADATA_POLL_INTERVAL_MS)
        }
    }

    fun start() {
        ZeehoMediaNotificationListener.onListenerStateChanged = { granted ->
            mainHandler.post {
                onPermissionStateChanged?.invoke(granted)
                if (granted) refreshSessions() else detachAll()
            }
        }
        ZeehoMediaNotificationListener.onMediaNotificationPosted = { event ->
            mainHandler.post { handleMediaNotificationOnMain(event) }
        }
        mainHandler.post {
            registerMusicBroadcasts()
            refreshSessions()
        }
    }

    fun refreshSessions() {
        val granted = ZeehoMediaNotificationListener.isPermissionGranted(appContext)
        onPermissionStateChanged?.invoke(granted)
        if (!granted) {
            detachAll()
            return
        }
        val mgr = mediaSessionManager ?: return
        val comp = ZeehoMediaNotificationListener.componentName(appContext)
        runCatching {
            if (!attached) {
                mgr.addOnActiveSessionsChangedListener(sessionsChangedListener, comp, mainHandler)
                attached = true
                startMetadataPoller()
            }
            val list = mgr.getActiveSessions(comp)
            bindBestController(list)
        }.onFailure {
            detachAll()
        }
    }

    fun stop() {
        mainHandler.post {
            unregisterMusicBroadcasts()
            detachAll()
        }
    }

    fun currentReading(nowElapsedMs: Long = SystemClock.elapsedRealtime()): MediaReading {
        synchronized(lock) {
            val curTitle = arbiter.displayedTitle
            val effectivePlaying = rawPlaying ||
                (pausedAtElapsedMs > 0L && (nowElapsedMs - pausedAtElapsedMs) < PAUSE_GRACE_MS && curTitle.isNotEmpty())
            if (!effectivePlaying && curTitle.isEmpty() && artist.isEmpty()) {
                return MediaReading()
            }
            val durSec = if (durationMs > 0L) durationMs / 1000.0 else 0.0
            val posMs = if (rawPlaying && basePositionUpdateMs > 0L) {
                val delta = max(0L, nowElapsedMs - basePositionUpdateMs)
                (basePositionMs + (delta * playbackSpeed).toLong()).coerceAtLeast(0L)
            } else {
                basePositionMs.coerceAtLeast(0L)
            }
            val prog = if (durationMs > 0L) (posMs.toDouble() / durationMs.toDouble()).coerceIn(0.0, 1.0) else 0.0
            return MediaReading(
                isPlaying = effectivePlaying,
                title = curTitle,
                artist = artist,
                album = album,
                progress = prog,
                durationSec = durSec,
                hasAlbumArt = cachedArtBitmap != null,
                artToken = artToken
            )
        }
    }

    fun currentAlbumArtBitmap(): Bitmap? = synchronized(lock) { cachedArtBitmap }

    fun getOrCreateDemoAlbumArt(): Bitmap {
        demoArtBitmap?.takeIf { !it.isRecycled }?.let { return it }
        val bmp = Bitmap.createBitmap(ART_SIZE_PX, ART_SIZE_PX, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val rect = RectF(0f, 0f, ART_SIZE_PX.toFloat(), ART_SIZE_PX.toFloat())
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, ART_SIZE_PX.toFloat(), ART_SIZE_PX.toFloat(),
                intArrayOf(Color.rgb(22, 27, 36), Color.rgb(42, 18, 28), Color.rgb(185, 24, 48)),
                floatArrayOf(0f, 0.55f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        c.drawRoundRect(rect, ART_CORNER_RADIUS_PX, ART_CORNER_RADIUS_PX, bgPaint)
        val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 1.6f
            color = Color.argb(46, 255, 255, 255)
        }
        val cx = ART_SIZE_PX * 0.62f
        val cy = ART_SIZE_PX * 0.62f
        var r = 16f
        while (r < ART_SIZE_PX * 0.85f) {
            c.drawCircle(cx, cy, r, ringPaint)
            r += 11f
        }
        val corePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(220, 6, 8, 12) }
        c.drawCircle(cx, cy, 9f, corePaint)
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 2f
            color = Color.argb(44, 255, 255, 255)
        }
        c.drawRoundRect(RectF(1f, 1f, ART_SIZE_PX - 1f, ART_SIZE_PX - 1f), ART_CORNER_RADIUS_PX, ART_CORNER_RADIUS_PX, borderPaint)
        demoArtBitmap = bmp
        return bmp
    }

    private fun handleMediaNotificationOnMain(event: ZeehoMediaNotificationListener.MediaNotificationEvent) {
        val activePkg = activeController?.packageName
        val hasLyricFlag = (event.flags and ZeehoMediaNotificationListener.FLAG_ALWAYS_SHOW_TICKER) != 0 ||
            (event.flags and ZeehoMediaNotificationListener.FLAG_ONLY_UPDATE_TICKER) != 0
        val matchesActive = activePkg != null && event.packageName.equals(activePkg, ignoreCase = true)

        if (event.tickerText.isNotEmpty() && (hasLyricFlag || matchesActive || event.hasMediaSessionToken || event.isTransportCategory)) {
            var logSrc: String? = null
            synchronized(lock) {
                if (arbiter.onNotificationTicker(event.tickerText)) {
                    if (arbiter.activeSourceLabel != loggedSourceLabel) {
                        loggedSourceLabel = arbiter.activeSourceLabel
                        logSrc = arbiter.activeSourceLabel
                    }
                }
            }
            logSrc?.let { onLog?.invoke("实时歌词通道已接入：$it") }
        }

        // Immediately pull MediaSession metadata on media notification updates too.
        if (matchesActive || event.hasMediaSessionToken) {
            val ctrl = activeController
            if (ctrl != null) {
                runCatching { ctrl.metadata }.getOrNull()?.let {
                    updateFromMetadata(it, sourceTag = "MediaSessionNotifPull")
                }
            } else if (attached) {
                rescanActiveSessionsQuietly()
            }
        }
    }

    private fun rescanActiveSessionsQuietly() {
        val mgr = mediaSessionManager ?: return
        val comp = ZeehoMediaNotificationListener.componentName(appContext)
        runCatching {
            val list = mgr.getActiveSessions(comp)
            bindBestController(list)
        }
    }

    private fun startMetadataPoller() {
        mainHandler.removeCallbacks(metadataPollRunnable)
        pollTickCounter = 0
        mainHandler.postDelayed(metadataPollRunnable, METADATA_POLL_INTERVAL_MS)
    }

    private fun stopMetadataPoller() {
        mainHandler.removeCallbacks(metadataPollRunnable)
    }

    private fun registerMusicBroadcasts() {
        if (broadcastRegistered) return
        val filter = IntentFilter().apply {
            addAction("com.android.music.metachanged")
            addAction("com.android.music.playstatechanged")
            addAction("com.netease.cloudmusic.metachanged")
            addAction("com.tencent.qqmusic.metachanged")
            addAction("com.kugou.android.music.metachanged")
        }
        runCatching {
            ContextCompat.registerReceiver(
                appContext,
                musicBroadcastReceiver,
                filter,
                ContextCompat.RECEIVER_EXPORTED
            )
            broadcastRegistered = true
        }
    }

    private fun unregisterMusicBroadcasts() {
        if (!broadcastRegistered) return
        runCatching { appContext.unregisterReceiver(musicBroadcastReceiver) }
        broadcastRegistered = false
    }

    private fun bindBestController(controllers: List<MediaController>) {
        val chosen = controllers.firstOrNull { isActivelyPlaying(it.playbackState) }
            ?: controllers.firstOrNull { !it.metadata?.getString(MediaMetadata.METADATA_KEY_TITLE).isNullOrBlank() }
            ?: controllers.firstOrNull()

        ZeehoMediaNotificationListener.activeMediaPackageName = chosen?.packageName

        if (chosen?.sessionToken == activeController?.sessionToken) {
            if (chosen != null) {
                updateFromMetadata(chosen.metadata, sourceTag = "MediaSessionPoll")
                updateFromPlaybackState(chosen.playbackState)
            } else {
                clearState()
            }
            return
        }

        activeController?.let { prev ->
            runCatching { prev.unregisterCallback(controllerCallback) }
        }
        activeController = chosen
        if (chosen != null) {
            runCatching { chosen.registerCallback(controllerCallback, mainHandler) }
            updateFromMetadata(chosen.metadata, sourceTag = "MediaSessionBind")
            updateFromPlaybackState(chosen.playbackState)
        } else {
            clearState()
        }
    }

    private fun detachAll() {
        stopMetadataPoller()
        activeController?.let { prev ->
            runCatching { prev.unregisterCallback(controllerCallback) }
        }
        activeController = null
        ZeehoMediaNotificationListener.activeMediaPackageName = null
        if (attached) {
            runCatching { mediaSessionManager?.removeOnActiveSessionsChangedListener(sessionsChangedListener) }
            attached = false
        }
        clearState()
    }

    private fun clearState() {
        val notifyArt: Boolean
        synchronized(lock) {
            rawPlaying = false
            pausedAtElapsedMs = 0L
            arbiter.reset()
            artist = ""
            album = ""
            durationMs = 0L
            basePositionMs = 0L
            basePositionUpdateMs = 0L
            playbackSpeed = 1f
            notifyArt = cachedArtBitmap != null
            cachedArtBitmap = null
            cachedArtSignature = ""
            loggedSourceLabel = ""
            if (notifyArt) artToken += 1
        }
        if (notifyArt) onAlbumArtChanged?.invoke(null)
    }

    private fun isActivelyPlaying(state: PlaybackState?): Boolean {
        val s = state?.state ?: return false
        return s == PlaybackState.STATE_PLAYING || s == PlaybackState.STATE_BUFFERING
    }

    private fun updateFromPlaybackState(state: PlaybackState?) {
        val now = SystemClock.elapsedRealtime()
        val playing = isActivelyPlaying(state)
        synchronized(lock) {
            if (rawPlaying && !playing) {
                pausedAtElapsedMs = now
            } else if (playing) {
                pausedAtElapsedMs = 0L
            }
            rawPlaying = playing
            if (state != null) {
                basePositionMs = max(0L, state.position)
                basePositionUpdateMs = if (state.lastPositionUpdateTime > 0L) state.lastPositionUpdateTime else now
                playbackSpeed = if (state.playbackSpeed.isFinite() && state.playbackSpeed > 0f) state.playbackSpeed else 1f
            }
        }
    }

    private fun updateFromMetadata(metadata: MediaMetadata?, sourceTag: String) {
        if (metadata == null) return
        val nextTitle = metadata.getString(MediaMetadata.METADATA_KEY_TITLE)?.trim().orEmpty()
        val nextDisplayTitle = metadata.getString(MediaMetadata.METADATA_KEY_DISPLAY_TITLE)?.trim().orEmpty()
        val nextArtist = metadata.getString(MediaMetadata.METADATA_KEY_ARTIST)?.trim().orEmpty()
        val nextAlbum = metadata.getString(MediaMetadata.METADATA_KEY_ALBUM)?.trim().orEmpty()
        val nextDur = max(0L, metadata.getLong(MediaMetadata.METADATA_KEY_DURATION))
        val rawArt = metadata.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART)
            ?: metadata.getBitmap(MediaMetadata.METADATA_KEY_ART)
        val artSig = if (rawArt != null && !rawArt.isRecycled) {
            val midPx = runCatching { rawArt.getPixel(rawArt.width / 2, rawArt.height / 2) }.getOrDefault(0)
            val cornerPx = runCatching { rawArt.getPixel(rawArt.width / 4, rawArt.height / 4) }.getOrDefault(0)
            "${rawArt.width}x${rawArt.height}:$midPx:$cornerPx:$nextArtist:$nextAlbum"
        } else {
            ""
        }

        var updatedArtBitmap: Bitmap? = null
        var artDidChange = false
        var logSrc: String? = null
        synchronized(lock) {
            if (nextArtist.isNotEmpty()) artist = nextArtist
            if (nextAlbum.isNotEmpty()) album = nextAlbum
            if (nextDur > 0L) durationMs = nextDur
            if (arbiter.onMetadata(nextTitle, nextDisplayTitle, artist, album, durationMs, sourceTag)) {
                if (arbiter.activeSourceLabel != loggedSourceLabel) {
                    loggedSourceLabel = arbiter.activeSourceLabel
                    logSrc = arbiter.activeSourceLabel
                }
            }
            if (artSig != cachedArtSignature) {
                cachedArtSignature = artSig
                cachedArtBitmap = if (rawArt != null && !rawArt.isRecycled) {
                    renderRoundedSquareArt(rawArt)
                } else {
                    null
                }
                artToken += 1
                updatedArtBitmap = cachedArtBitmap
                artDidChange = true
            }
        }
        logSrc?.let { onLog?.invoke("实时歌词通道已接入：$it") }
        if (artDidChange) {
            onAlbumArtChanged?.invoke(updatedArtBitmap)
        }
    }

    private fun renderRoundedSquareArt(src: Bitmap): Bitmap? = runCatching {
        val w = src.width
        val h = src.height
        if (w <= 0 || h <= 0) return null
        val out = Bitmap.createBitmap(ART_SIZE_PX, ART_SIZE_PX, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(out)
        val shader = BitmapShader(src, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP)
        val scale = max(ART_SIZE_PX.toFloat() / w.toFloat(), ART_SIZE_PX.toFloat() / h.toFloat())
        val dx = (ART_SIZE_PX - w * scale) * 0.5f
        val dy = (ART_SIZE_PX - h * scale) * 0.5f
        val matrix = Matrix().apply {
            setScale(scale, scale)
            postTranslate(dx, dy)
        }
        shader.setLocalMatrix(matrix)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
            this.shader = shader
        }
        val rect = RectF(0f, 0f, ART_SIZE_PX.toFloat(), ART_SIZE_PX.toFloat())
        canvas.drawRoundRect(rect, ART_CORNER_RADIUS_PX, ART_CORNER_RADIUS_PX, paint)
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 1.8f
            color = Color.argb(46, 255, 255, 255)
        }
        canvas.drawRoundRect(
            RectF(1f, 1f, ART_SIZE_PX - 1f, ART_SIZE_PX - 1f),
            ART_CORNER_RADIUS_PX,
            ART_CORNER_RADIUS_PX,
            borderPaint
        )
        out
    }.getOrNull()
}
