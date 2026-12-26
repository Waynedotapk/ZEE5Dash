// Copyright (c) 2026 ZEE5Dash Contributors (derived from zyfzsi/NinebotDash, GPL-3.0-only)
// SPDX-License-Identifier: GPL-3.0-only

package com.zyfzsi.ninebotdash.service

import android.content.Context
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
import com.zyfzsi.ninebotdash.core.telemetry.MediaReading
import kotlin.math.max
import kotlin.math.min

/**
 * Observes active Android [MediaController] sessions via [MediaSessionManager] to supply
 * real-time Bluetooth lyrics (`METADATA_KEY_TITLE`), artist/album labels, live interpolated
 * playback progress, and a cached 128×128 rounded album-art [Bitmap] to dashboard themes.
 */
class ZeehoMediaSessionMonitor(
    context: Context,
    private val mainHandler: Handler
) {
    companion object {
        private const val ART_SIZE_PX = 128
        private const val ART_CORNER_RADIUS_PX = 16f
        private const val PAUSE_GRACE_MS = 2_500L
    }

    private val appContext = context.applicationContext
    private val mediaSessionManager =
        appContext.getSystemService(Context.MEDIA_SESSION_SERVICE) as? MediaSessionManager

    private val lock = Any()
    private var attached = false
    private var activeController: MediaController? = null

    private var rawPlaying: Boolean = false
    private var pausedAtElapsedMs: Long = 0L
    private var title: String = ""
    private var artist: String = ""
    private var album: String = ""
    private var durationMs: Long = 0L
    private var basePositionMs: Long = 0L
    private var basePositionUpdateMs: Long = 0L
    private var playbackSpeed: Float = 1f
    private var cachedArtBitmap: Bitmap? = null
    private var cachedArtSignature: String = ""
    private var artToken: Int = 0

    @Volatile
    private var demoArtBitmap: Bitmap? = null

    var onAlbumArtChanged: ((Bitmap?) -> Unit)? = null
    var onPermissionStateChanged: ((Boolean) -> Unit)? = null

    private val sessionsChangedListener = MediaSessionManager.OnActiveSessionsChangedListener { controllers ->
        mainHandler.post { bindBestController(controllers.orEmpty()) }
    }

    private val controllerCallback = object : MediaController.Callback() {
        override fun onMetadataChanged(metadata: MediaMetadata?) {
            updateFromMetadata(metadata)
        }

        override fun onPlaybackStateChanged(state: PlaybackState?) {
            updateFromPlaybackState(state)
        }

        override fun onSessionDestroyed() {
            mainHandler.post { refreshSessions() }
        }
    }

    fun start() {
        ZeehoMediaNotificationListener.onListenerStateChanged = { granted ->
            mainHandler.post {
                onPermissionStateChanged?.invoke(granted)
                if (granted) refreshSessions() else detachAll()
            }
        }
        mainHandler.post { refreshSessions() }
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
            }
            val list = mgr.getActiveSessions(comp)
            bindBestController(list)
        }.onFailure {
            detachAll()
        }
    }

    fun stop() {
        mainHandler.post { detachAll() }
    }

    fun currentReading(nowElapsedMs: Long = SystemClock.elapsedRealtime()): MediaReading {
        synchronized(lock) {
            val effectivePlaying = rawPlaying ||
                (pausedAtElapsedMs > 0L && (nowElapsedMs - pausedAtElapsedMs) < PAUSE_GRACE_MS && title.isNotEmpty())
            if (!effectivePlaying && title.isEmpty() && artist.isEmpty()) {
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
                title = title,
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

    private fun bindBestController(controllers: List<MediaController>) {
        val chosen = controllers.firstOrNull { isActivelyPlaying(it.playbackState) }
            ?: controllers.firstOrNull { !it.metadata?.getString(MediaMetadata.METADATA_KEY_TITLE).isNullOrBlank() }
            ?: controllers.firstOrNull()

        if (chosen?.sessionToken == activeController?.sessionToken) {
            if (chosen != null) {
                updateFromMetadata(chosen.metadata)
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
            updateFromMetadata(chosen.metadata)
            updateFromPlaybackState(chosen.playbackState)
        } else {
            clearState()
        }
    }

    private fun detachAll() {
        activeController?.let { prev ->
            runCatching { prev.unregisterCallback(controllerCallback) }
        }
        activeController = null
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
            title = ""
            artist = ""
            album = ""
            durationMs = 0L
            basePositionMs = 0L
            basePositionUpdateMs = 0L
            playbackSpeed = 1f
            notifyArt = cachedArtBitmap != null
            cachedArtBitmap = null
            cachedArtSignature = ""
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

    private fun updateFromMetadata(metadata: MediaMetadata?) {
        if (metadata == null) return
        val nextTitle = metadata.getString(MediaMetadata.METADATA_KEY_TITLE)?.trim().orEmpty()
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
        synchronized(lock) {
            title = nextTitle
            artist = nextArtist
            album = nextAlbum
            if (nextDur > 0L) durationMs = nextDur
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
