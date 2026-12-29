// Copyright (c) 2026 Fancy (zyfzsi) <https://github.com/zyfzsi/NinebotDash>
// Modified on 2026-12-24 for AE5iDash (unofficial ZEEHO AE5i derivative, GPL-3.0-only).
// SPDX-License-Identifier: GPL-3.0-only
// Licensed under the GNU General Public License v3.0 with additional terms under Section 7 (see NOTICE).

package com.zyfzsi.ninebotdash.ui

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import com.zyfzsi.ninebotdash.core.hottheme.AnyThemeDescriptor
import com.zyfzsi.ninebotdash.core.hottheme.ThemeRegistryEntry
import com.zyfzsi.ninebotdash.core.hottheme.ThemeSelection
import com.zyfzsi.ninebotdash.core.telemetry.ThemeTier
import com.zyfzsi.ninebotdash.service.DashboardRuntime
import kotlinx.coroutines.launch
import com.zyfzsi.ninebotdash.core.battery.BatterySourceKind
import com.zyfzsi.ninebotdash.core.navigation.NavigationHUDState
import com.zyfzsi.ninebotdash.core.navigation.NavigationManeuver
import com.zyfzsi.ninebotdash.core.navigation.NavigationMapPoint
import com.zyfzsi.ninebotdash.core.navigation.NavigationStatus
import com.zyfzsi.ninebotdash.core.navigation.NavigationTravelMode
import com.zyfzsi.ninebotdash.core.stream.NinebotDashboardModel
import com.zyfzsi.ninebotdash.core.telemetry.CustomWallpaperConfig
import com.zyfzsi.ninebotdash.core.telemetry.DashboardTheme
import com.zyfzsi.ninebotdash.core.telemetry.DemoRideSimulator
import com.zyfzsi.ninebotdash.core.telemetry.MediaReading
import com.zyfzsi.ninebotdash.core.telemetry.TelemetrySnapshot
import com.zyfzsi.ninebotdash.core.telemetry.TelemetrySource
import com.zyfzsi.ninebotdash.core.telemetry.ThemeFavorites
import com.zyfzsi.ninebotdash.core.telemetry.ThemeStyleTag
import com.zyfzsi.ninebotdash.core.telemetry.TirePressureReading
import com.zyfzsi.ninebotdash.core.telemetry.VehicleGearReading
import com.zyfzsi.ninebotdash.renderer.AndroidDashboardRenderer
import com.zyfzsi.ninebotdash.renderer.DashScreenProfile
import com.zyfzsi.ninebotdash.renderer.hottheme.AndroidHotThemeStore
import com.zyfzsi.ninebotdash.storage.AndroidCustomWallpaperStore
import java.util.Calendar
import kotlin.math.max
import kotlin.math.roundToInt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

private enum class GalleryCategory(val label: String) {
    ALL("全部"),
    FAVORITES("常用"),
    MECHANICAL("机械圆盘"),
    RETRO_POINTER("复古指针"),
    GRAPHIC("平面先锋"),
    LYRIC("歌词专场"),
    IMPORTED("自导入");

    companion object {
        private val MECHANICAL_SLUGS = setOf(
            "lfa_zeeho_sport", "lfa_cluster", "night_rotor",
            "vanta", "axiom", "ronin", "spectra", "monolith"
        )
        private val RETRO_POINTER_SLUGS = setOf(
            "gt", "muscle", "rocket", "walnut", "mini", "rallye"
        )
        private val GRAPHIC_SLUGS = setOf(
            "transit", "nocturne", "ferro", "asphalt", "telemetry",
            "op", "livery", "topo", "noir", "grid", "tide", "outrun", "comic"
        )
        private val LYRIC_SLUGS = setOf("zeeho_lyric")

        fun slugOf(desc: AnyThemeDescriptor): String =
            desc.id.substringAfterLast('.').lowercase()

        fun familyOf(desc: AnyThemeDescriptor): GalleryCategory {
            if (desc.isHotLoaded && desc.id !in AndroidHotThemeStore.BUNDLED_INSTALL_IDS) {
                return IMPORTED
            }
            val slug = slugOf(desc)
            return when {
                slug in RETRO_POINTER_SLUGS -> RETRO_POINTER
                slug in MECHANICAL_SLUGS -> MECHANICAL
                slug in LYRIC_SLUGS -> LYRIC
                slug in GRAPHIC_SLUGS -> GRAPHIC
                else -> GRAPHIC
            }
        }
    }

    fun filter(all: List<AnyThemeDescriptor>, favoriteIds: Set<String>): List<AnyThemeDescriptor> = when (this) {
        ALL -> all
        FAVORITES -> all.filter { it.id in favoriteIds }
        MECHANICAL -> all.filter { slugOf(it) in MECHANICAL_SLUGS }
        RETRO_POINTER -> all.filter { slugOf(it) in RETRO_POINTER_SLUGS }
        GRAPHIC -> all.filter { slugOf(it) in GRAPHIC_SLUGS }
        LYRIC -> all.filter { slugOf(it) in LYRIC_SLUGS }
        IMPORTED -> all.filter { it.isHotLoaded && it.id !in AndroidHotThemeStore.BUNDLED_INSTALL_IDS }
    }
}

private enum class GalleryAppearanceFilter(val label: String) {
    ALL("全部"),
    DARK("暗色"),
    LIGHT("浅色");

    fun matches(desc: AnyThemeDescriptor): Boolean = when (this) {
        ALL -> true
        DARK -> !desc.isLightAppearance
        LIGHT -> desc.isLightAppearance
    }
}

private fun decodePreviewThumbBitmap(file: java.io.File, targetW: Int, targetH: Int): Bitmap? = runCatching {
    val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeFile(file.absolutePath, opts)
    if (opts.outWidth <= 0 || opts.outHeight <= 0) return null
    var sample = 1
    while (opts.outWidth / (sample * 2) >= targetW && opts.outHeight / (sample * 2) >= targetH) {
        sample *= 2
    }
    val decodeOpts = BitmapFactory.Options().apply {
        inSampleSize = sample
        inPreferredConfig = Bitmap.Config.RGB_565
    }
    BitmapFactory.decodeFile(file.absolutePath, decodeOpts)
}.getOrNull()

private enum class GalleryPreviewScenario(val label: String) {
    BLE_POWER("控制器/BMS 功率"),
    GPS_ONLY("基础遥测");

    fun makeStaticSnapshot(nowMs: Long = System.currentTimeMillis()): TelemetrySnapshot = when (this) {
        BLE_POWER -> TelemetrySnapshot(
            speedKmh = 48.2,
            maxSpeedKmh = 64.5,
            avgSpeedKmh = 36.8,
            tripDistanceKm = 12.64,
            tripDurationSec = 1245.0,
            altitudeMeters = 42.0,
            headingDegrees = 128.0,
            gpsAccuracyMeters = 3.2,
            hasGPSFix = true,
            longitudinalG = 0.34,
            telemetrySource = TelemetrySource.VEHICLE_BLE,
            vehiclePowerWatts = 1480.0,
            peakPowerWatts = 2850.0,
            peakRegenWatts = -720.0,
            vehicleBatteryPercent = 84,
            vehicleBatteryVoltage = 79.4,
            batterySourceKind = BatterySourceKind.VEHICLE_BLE,
            batteryNominalVoltage = 72,
            vehicleRangeKm = 61.2,
            vehicleMainPowerOn = true,
            bleConnected = true,
            batteryLevel = 0.84,
            speedHistory = listOf(12.0, 22.0, 31.0, 38.0, 44.0, 48.0, 52.0, 49.0, 46.0, 48.2),
            timestampMs = nowMs,
            isSimulated = false,
            dashboardConnected = true,
            maxScaleKmh = 80.0,
            tirePressure = TirePressureReading.SAMPLE_PREVIEW,
            vehicleGear = VehicleGearReading.SAMPLE_PREVIEW,
            media = MediaReading(
                isPlaying = true,
                title = "风吹过空旷的公路尽头",
                artist = "ZEEHO Original",
                album = "Night Run",
                progress = 0.42,
                durationSec = 214.0,
                hasAlbumArt = true,
                artToken = 1
            )
        )
        GPS_ONLY -> TelemetrySnapshot(
            speedKmh = 52.4,
            maxSpeedKmh = 61.8,
            avgSpeedKmh = 35.4,
            tripDistanceKm = 8.42,
            tripDurationSec = 856.0,
            altitudeMeters = 118.0,
            headingDegrees = 215.0,
            gpsAccuracyMeters = 4.2,
            hasGPSFix = true,
            longitudinalG = 0.36,
            telemetrySource = TelemetrySource.GPS_IMU,
            vehiclePowerWatts = null,
            peakPowerWatts = 0.0,
            peakRegenWatts = 0.0,
            vehicleBatteryPercent = null,
            vehicleRangeKm = null,
            vehicleMainPowerOn = null,
            bleConnected = false,
            batteryLevel = 0.88,
            speedHistory = listOf(18.0, 26.0, 35.0, 42.0, 49.0, 55.0, 51.0, 52.4),
            timestampMs = nowMs,
            isSimulated = false,
            dashboardConnected = true,
            maxScaleKmh = 80.0
        )
    }

    fun makeSimulatedSnapshot(simulator: DemoRideSimulator, dtSec: Double): TelemetrySnapshot = when (this) {
        BLE_POWER -> simulator.advance(
            dt = dtSec,
            dashboardConnected = true,
            includeNavigation = false,
            includeTirePressure = true
        )
        GPS_ONLY -> simulator.advance(
            dt = dtSec,
            dashboardConnected = true,
            includeNavigation = false,
            includeTirePressure = false
        ).copy(
            telemetrySource = TelemetrySource.GPS_IMU,
            vehiclePowerWatts = null,
            peakPowerWatts = 0.0,
            peakRegenWatts = 0.0,
            vehicleBatteryPercent = null,
            vehicleBatteryVoltage = null,
            batterySourceKind = BatterySourceKind.NONE,
            batteryNominalVoltage = null,
            vehicleRangeKm = null,
            vehicleMainPowerOn = null,
            bleConnected = false
        )
    }
}

private enum class GalleryPreviewScreen(
    val label: String,
    val subtitleLabel: String,
    val profile: DashScreenProfile
) {
    FIVE_INCH("ZEEHO 5\"", "5 寸仪表", DashScreenProfile.FIVE_INCH),
    FOUR_THREE_INCH("ZEEHO 4.3\"", "4.3 寸仪表", DashScreenProfile.FOUR_THREE_INCH),
    SEVEN_INCH("ZEEHO 7\"", "7 寸仪表", DashScreenProfile.SEVEN_INCH),
    ZEEHO_SIX_TWO_INCH("AE5i 6.2\"", "ZEEHO AE5i 6.2 寸", DashScreenProfile.ZEEHO_SIX_TWO_INCH),
    ZEEHO_AE3_FIVE_INCH("ZEEHO AE3", "ZEEHO AE3 5 寸", DashScreenProfile.ZEEHO_AE3_FIVE_INCH),
    ZEEHO_CLEAN("全屏无遮挡", "全屏无遮挡", DashScreenProfile.CLEAN_FULL_SCREEN);

    companion object {
        val ae5iPreviewOptions: List<GalleryPreviewScreen> = listOf(ZEEHO_SIX_TWO_INCH, ZEEHO_CLEAN)

        fun fromModel(model: NinebotDashboardModel): GalleryPreviewScreen = when (model) {
            NinebotDashboardModel.FIVE_INCH -> FIVE_INCH
            NinebotDashboardModel.FOUR_THREE_INCH -> FOUR_THREE_INCH
            NinebotDashboardModel.SEVEN_INCH -> SEVEN_INCH
            NinebotDashboardModel.ZEEHO_SIX_TWO_INCH -> ZEEHO_SIX_TWO_INCH
            NinebotDashboardModel.ZEEHO_AE3_FIVE_INCH -> ZEEHO_AE3_FIVE_INCH
        }
    }
}

private data class GalleryThumbnailKey(
    val themeId: String,
    val screen: GalleryPreviewScreen,
    val scenario: GalleryPreviewScenario,
    val maxScaleKmh: Double
)

/** Thread-safe bounded cache (~200 KB per RGB_565 entry) shared across tab switches and rotations. */
private val SharedGalleryThumbCache = LruCache<GalleryThumbnailKey, Bitmap>(64)

private fun referenceNoonMillis(): Long = Calendar.getInstance().apply {
    set(Calendar.HOUR_OF_DAY, 12)
    set(Calendar.MINUTE, 0)
    set(Calendar.SECOND, 0)
    set(Calendar.MILLISECOND, 0)
}.timeInMillis

/**
 * Top-level embedded Theme Gallery page (Issues #20 & #30).
 *
 * - Pinned top preview stage with preview-local `模拟骑行` (20 FPS `DemoRideSimulator`, never touches live casting).
 * - Two-layer filtering: source/favorites (`全部 / 收藏 / 官方 / 社区`) + visual style tags (`竞速 / 机械 / 科幻 / 极简 / 像素 / 导航`).
 * - 2-column rendered `RGB_565` thumbnail grid (~3 MB total for 15 themes) showing artwork, status, style & author.
 * - Wide windows (tablets, unfolded / landscape) automatically switch to a side-by-side layout.
 */
@Composable
fun ThemeGalleryPage(
    runtime: DashboardRuntime,
    activeSelection: ThemeSelection,
    allDescriptors: List<AnyThemeDescriptor>,
    favoriteThemeIds: Set<String>,
    availableHotThemeUpdates: Map<String, ThemeRegistryEntry>,
    hotThemeChangeCounter: Int,
    currentDashboardModel: NinebotDashboardModel,
    maxScaleKmh: Double,
    wallpaperStore: AndroidCustomWallpaperStore,
    wallpaperThemeIdsWithImage: Set<String>,
    wallpaperConfigsById: Map<String, CustomWallpaperConfig>,
    wallpaperChangeCounter: Int,
    isActiveTab: Boolean = true,
    onApplySelection: (ThemeSelection) -> Unit,
    onToggleFavoriteId: (String) -> Unit,
    onEditWallpaper: (ThemeSelection, DashScreenProfile) -> Unit,
    onOpenUrl: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()

    val liveRenderer = remember(context, runtime) {
        AndroidDashboardRenderer(context.applicationContext, hotThemeStore = runtime.hotThemeStore).apply {
            setDynamicMediaAlbumArt(runtime.demoAlbumArtBitmap())
        }
    }
    val thumbRenderer = remember(context, runtime) {
        AndroidDashboardRenderer(
            context.applicationContext,
            spriteCacheByteLimit = 12 * 1024 * 1024,
            hotThemeStore = runtime.hotThemeStore
        ).apply {
            setDynamicMediaAlbumArt(runtime.demoAlbumArtBitmap())
        }
    }
    val liveMutex = remember { Mutex() }
    val thumbMutex = remember { Mutex() }
    val simulator = remember { DemoRideSimulator() }
    val thumbCache = SharedGalleryThumbCache
    var thumbCacheTick by remember { mutableIntStateOf(0) }
    var lastThumbWallpaperCounter by remember { mutableIntStateOf(wallpaperChangeCounter) }
    var lastHotChangeCounter by remember { mutableIntStateOf(hotThemeChangeCounter) }
    var boundLiveWallpaperKey by remember { mutableStateOf("") }

    fun bindWallpaperLocked(
        renderer: AndroidDashboardRenderer,
        descriptor: AnyThemeDescriptor,
        trackLiveCache: Boolean
    ) {
        if (!descriptor.capabilities.supportsCustomWallpaper || !wallpaperStore.hasImage(descriptor.id, true)) {
            if (!trackLiveCache || boundLiveWallpaperKey.isNotEmpty()) {
                renderer.setCustomWallpaper(null, null, false)
                if (trackLiveCache) boundLiveWallpaperKey = ""
            }
            return
        }
        val cfg = wallpaperStore.configFor(descriptor.id)
        if (!cfg.isEnabled) {
            if (!trackLiveCache || boundLiveWallpaperKey.isNotEmpty()) {
                renderer.setCustomWallpaper(null, null, false)
                if (trackLiveCache) boundLiveWallpaperKey = ""
            }
            return
        }
        val key = "${descriptor.id}|${cfg.revision}"
        if (trackLiveCache && boundLiveWallpaperKey == key) return
        val bmp = wallpaperStore.loadBitmap(descriptor.id, true)
        renderer.setCustomWallpaper(bmp, descriptor.id, true, cfg)
        if (trackLiveCache) {
            boundLiveWallpaperKey = if (bmp != null) key else ""
        }
    }

    var inspectedSelection by remember { mutableStateOf(activeSelection) }
    var selectedCategory by remember { mutableStateOf(GalleryCategory.ALL) }
    var selectedAppearance by remember { mutableStateOf(GalleryAppearanceFilter.ALL) }
    var previewScenario by remember { mutableStateOf(GalleryPreviewScenario.BLE_POWER) }
    var previewScreen by remember { mutableStateOf(GalleryPreviewScreen.fromModel(currentDashboardModel)) }
    var isSimulatingRide by remember { mutableStateOf(false) }
    var showKeepoutGuides by remember { mutableStateOf(false) }
    val galleryMaxScaleKmh = if (maxScaleKmh == 25.0) 25.0 else 80.0
    var previewBitmap by remember(galleryMaxScaleKmh) { mutableStateOf<Bitmap?>(null) }
    var showDetailSheet by remember { mutableStateOf(false) }
    var showMarketSheet by remember { mutableStateOf(false) }
    var isZoomed by remember { mutableStateOf(false) }

    val inspectedDescriptor = remember(allDescriptors, inspectedSelection, activeSelection) {
        allDescriptors.firstOrNull { it.selection == inspectedSelection }
            ?: allDescriptors.firstOrNull { it.selection == activeSelection }
            ?: AnyThemeDescriptor.fromBuiltin(DashboardTheme.PAPAYA_720)
    }

    var isResumed by remember {
        mutableStateOf(lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED))
    }
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, _ ->
            isResumed = lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(currentDashboardModel) {
        previewScreen = GalleryPreviewScreen.fromModel(currentDashboardModel)
    }

    LaunchedEffect(activeSelection) {
        if (!isActiveTab) {
            inspectedSelection = activeSelection
        }
    }

    LaunchedEffect(hotThemeChangeCounter) {
        if (hotThemeChangeCounter != lastHotChangeCounter) {
            lastHotChangeCounter = hotThemeChangeCounter
            val snapshot = thumbCache.snapshot()
            for (k in snapshot.keys) {
                if (k.themeId.startsWith(ThemeSelection.HOT_PREFIX)) {
                    thumbCache.remove(k)
                }
            }
            liveRenderer.clearSpriteCache()
            thumbRenderer.clearSpriteCache()
            if (allDescriptors.none { it.selection == inspectedSelection }) {
                inspectedSelection = activeSelection
            }
            thumbCacheTick++
        }
    }

    // Invalidate thumbnails of wallpaper-capable themes whenever wallpaper config/image changes.
    LaunchedEffect(wallpaperChangeCounter) {
        if (wallpaperChangeCounter != lastThumbWallpaperCounter) {
            lastThumbWallpaperCounter = wallpaperChangeCounter
            val wpCapableIds = allDescriptors.filter { it.capabilities.supportsCustomWallpaper }.map { it.id }.toSet()
            val snapshot = thumbCache.snapshot()
            for (k in snapshot.keys) {
                if (k.themeId in wpCapableIds) {
                    thumbCache.remove(k)
                }
            }
            boundLiveWallpaperKey = ""
            thumbCacheTick++
        }
    }

    // Live / static pinned preview renderer (strictly paused whenever tab is hidden or app paused).
    val shouldAnimate = isActiveTab && isSimulatingRide && isResumed
    LaunchedEffect(inspectedDescriptor, previewScenario, previewScreen, showKeepoutGuides, shouldAnimate, isActiveTab, wallpaperChangeCounter, hotThemeChangeCounter, galleryMaxScaleKmh) {
        if (!isActiveTab) return@LaunchedEffect
        if (shouldAnimate) {
            var lastNs = System.nanoTime()
            while (isActive) {
                val nowNs = System.nanoTime()
                val dt = ((nowNs - lastNs) / 1_000_000_000.0).coerceIn(0.016, 0.12)
                lastNs = nowNs
                val rendered = withContext(Dispatchers.Default) {
                    liveMutex.withLock {
                        bindWallpaperLocked(liveRenderer, inspectedDescriptor, trackLiveCache = true)
                        val snap = previewScenario.makeSimulatedSnapshot(simulator, dt).copy(maxScaleKmh = galleryMaxScaleKmh)
                        liveRenderer.renderStandaloneBitmap(
                            snapshot = snap,
                            selection = inspectedDescriptor.selection,
                            screenProfile = previewScreen.profile,
                            drawKeepoutGuides = showKeepoutGuides
                        )
                    }
                }
                previewBitmap = rendered
                delay(50L)
            }
        } else {
            val snap = previewScenario.makeStaticSnapshot().copy(maxScaleKmh = galleryMaxScaleKmh)
            val rendered = withContext(Dispatchers.Default) {
                liveMutex.withLock {
                    bindWallpaperLocked(liveRenderer, inspectedDescriptor, trackLiveCache = true)
                    liveRenderer.renderStandaloneBitmap(
                        snapshot = snap,
                        selection = inspectedDescriptor.selection,
                        screenProfile = previewScreen.profile,
                        drawKeepoutGuides = showKeepoutGuides
                    )
                }
            }
            previewBitmap = rendered
        }
    }

    // Half-resolution RGB_565 static thumbnail warmer (~200 KB/theme, never re-runs during ride simulation).
    LaunchedEffect(previewScreen, previewScenario, isActiveTab, wallpaperChangeCounter, hotThemeChangeCounter, allDescriptors, galleryMaxScaleKmh) {
        if (!isActiveTab) return@LaunchedEffect
        val screen = previewScreen
        val scenario = previewScenario
        val missing = allDescriptors.filter {
            thumbCache.get(GalleryThumbnailKey(it.id, screen, scenario, galleryMaxScaleKmh)) == null
        }
        if (missing.isEmpty()) return@LaunchedEffect
        val profile = screen.profile
        val thumbW = max(180, (profile.width * 0.5).roundToInt())
        val thumbH = max(100, (profile.height * 0.5).roundToInt())
        val refSnap = scenario.makeStaticSnapshot(nowMs = referenceNoonMillis()).copy(maxScaleKmh = galleryMaxScaleKmh)

        for (desc in missing) {
            if (!isActive) break
            val key = GalleryThumbnailKey(desc.id, screen, scenario, galleryMaxScaleKmh)
            if (thumbCache.get(key) != null) continue
            val bmp = withContext(Dispatchers.Default) {
                // Prefer pre-rendered preview.jpg for instant zero-jank scrolling across 28+ themes.
                val preRendered = if (desc.isHotLoaded && scenario == GalleryPreviewScenario.BLE_POWER) {
                    runtime.hotThemeStore.previewFile(desc.id)?.let { decodePreviewThumbBitmap(it, thumbW, thumbH) }
                } else null
                preRendered ?: thumbMutex.withLock {
                    bindWallpaperLocked(thumbRenderer, desc, trackLiveCache = false)
                    val full = thumbRenderer.renderFrame(
                        snapshot = refSnap,
                        selection = desc.selection,
                        screenProfile = profile,
                        drawKeepoutGuides = false
                    )
                    thumbRenderer.setCustomWallpaper(null, null, false)
                    val scaled = Bitmap.createScaledBitmap(full, thumbW, thumbH, true)
                    val compact = scaled.copy(Bitmap.Config.RGB_565, false)
                    if (scaled !== full && scaled !== compact) {
                        scaled.recycle()
                    }
                    compact ?: scaled
                }
            }
            thumbCache.put(key, bmp)
            thumbCacheTick++
        }
    }

    val visibleCategories = remember(allDescriptors, favoriteThemeIds) {
        GalleryCategory.entries.filter { cat ->
            cat == GalleryCategory.ALL ||
                cat == GalleryCategory.FAVORITES ||
                cat.filter(allDescriptors, favoriteThemeIds).isNotEmpty()
        }
    }
    val categoryCounts = remember(allDescriptors, favoriteThemeIds) {
        GalleryCategory.entries.associateWith { it.filter(allDescriptors, favoriteThemeIds).size }
    }
    val filteredThemes = remember(selectedCategory, selectedAppearance, favoriteThemeIds, allDescriptors) {
        selectedCategory.filter(allDescriptors, favoriteThemeIds)
            .filter { selectedAppearance.matches(it) }
    }
    val inspectedIndex = filteredThemes.indexOfFirst { it.selection == inspectedDescriptor.selection }

    val alignInspection: (List<AnyThemeDescriptor>) -> Unit = { list ->
        if (list.isNotEmpty() && list.none { it.selection == inspectedSelection }) {
            inspectedSelection = list.first().selection
        }
    }
    val stepTheme: (Int) -> Unit = { delta ->
        if (filteredThemes.isNotEmpty()) {
            val base = if (inspectedIndex >= 0) inspectedIndex else 0
            inspectedSelection = filteredThemes[(base + delta).mod(filteredThemes.size)].selection
        }
    }
    val selectCategory: (GalleryCategory) -> Unit = { cat ->
        selectedCategory = cat
        val next = cat.filter(allDescriptors, favoriteThemeIds).filter { selectedAppearance.matches(it) }
        alignInspection(next)
    }
    val selectAppearance: (GalleryAppearanceFilter) -> Unit = { app ->
        selectedAppearance = app
        val next = selectedCategory.filter(allDescriptors, favoriteThemeIds).filter { app.matches(it) }
        alignInspection(next)
    }
    val toggleFavorite: (AnyThemeDescriptor) -> Unit = { desc ->
        onToggleFavoriteId(desc.id)
    }

    val gridState = rememberLazyGridState(initialFirstVisibleItemIndex = inspectedIndex.coerceAtLeast(0))
    LaunchedEffect(inspectedSelection, selectedCategory, selectedAppearance) {
        val idx = filteredThemes.indexOfFirst { it.selection == inspectedDescriptor.selection }
        if (idx < 0) return@LaunchedEffect
        withFrameNanos { }
        val info = gridState.layoutInfo
        val item = info.visibleItemsInfo.firstOrNull { it.index == idx }
        val fullyVisible = item != null &&
            item.offset.y >= info.viewportStartOffset &&
            item.offset.y + item.size.height <= info.viewportEndOffset
        if (!fullyVisible) {
            gridState.animateScrollToItem(idx)
        }
    }

    BackHandler(enabled = isActiveTab && isZoomed) { isZoomed = false }

    val previewAspect = (previewScreen.profile.width / previewScreen.profile.height.coerceAtLeast(1.0)).toFloat()
    val isPreviewCovered = previewScreen.profile.isCoveredBy(inspectedDescriptor.compatibility)
    val installedHotCount = remember(allDescriptors) { allDescriptors.count { it.isHotLoaded } }
    val hotRuntimeError = remember(inspectedDescriptor, hotThemeChangeCounter) {
        if (inspectedDescriptor.isHotLoaded) runtime.hotThemeStore.lastRuntimeError(inspectedDescriptor.id) else null
    }
    var isUpdatingInspected by remember { mutableStateOf(false) }
    var confirmDeleteInspected by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(DashColors.BgObsidian)
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isWide = maxWidth >= 600.dp && maxWidth > maxHeight
            val availableHeight = maxHeight

            val inspectedHasWallpaper = inspectedDescriptor.capabilities.supportsCustomWallpaper &&
                inspectedDescriptor.id in wallpaperThemeIdsWithImage
            val inspectedWallpaperActive = inspectedHasWallpaper &&
                (wallpaperConfigsById[inspectedDescriptor.id]?.isEnabled != false)

            val previewStage: @Composable (Dp) -> Unit = { maxPreviewHeight ->
                GalleryPreviewStage(
                    bitmap = previewBitmap,
                    aspect = previewAspect,
                    maxPreviewHeight = maxPreviewHeight,
                    descriptor = inspectedDescriptor,
                    runtimeError = hotRuntimeError,
                    isUpdatingTheme = isUpdatingInspected,
                    onUpdateHotTheme = {
                        if (!isUpdatingInspected && inspectedDescriptor.hasUpdate) {
                            isUpdatingInspected = true
                            val targetId = inspectedDescriptor.id
                            scope.launch {
                                try {
                                    runtime.updateInstalledHotTheme(targetId)
                                } catch (e: Throwable) {
                                    runtime.showImportedThemeNotice("更新主题失败：${e.message ?: "网络异常"}")
                                } finally {
                                    isUpdatingInspected = false
                                }
                            }
                        }
                    },
                    isActive = inspectedDescriptor.selection == activeSelection,
                    isFavorite = inspectedDescriptor.id in favoriteThemeIds,
                    hasCustomWallpaper = inspectedHasWallpaper,
                    isCustomWallpaperActive = inspectedWallpaperActive,
                    onEditWallpaper = {
                        if (inspectedDescriptor.capabilities.supportsCustomWallpaper) {
                            onEditWallpaper(inspectedDescriptor.selection, previewScreen.profile)
                        }
                    },
                    onToggleFavorite = { toggleFavorite(inspectedDescriptor) },
                    onShowDetails = { showDetailSheet = true },
                    onRequestUninstall = if (inspectedDescriptor.isHotLoaded && inspectedDescriptor.id !in AndroidHotThemeStore.BUNDLED_INSTALL_IDS) {
                        { confirmDeleteInspected = true }
                    } else null,
                    isSimulatingRide = isSimulatingRide,
                    onToggleSimulateRide = { isSimulatingRide = it },
                    screen = previewScreen,
                    isScreenCovered = isPreviewCovered,
                    onSelectScreen = { previewScreen = it },
                    scenario = previewScenario,
                    onSelectScenario = { previewScenario = it },
                    showKeepoutGuides = showKeepoutGuides,
                    onToggleKeepout = { showKeepoutGuides = !showKeepoutGuides },
                    canStep = filteredThemes.size > 1,
                    onPrev = { stepTheme(-1) },
                    onNext = { stepTheme(1) },
                    onZoom = { isZoomed = true }
                )
            }

            val filterBar: @Composable (Dp) -> Unit = { horizontalPadding ->
                GalleryFilterSection(
                    categories = visibleCategories,
                    selectedCategory = selectedCategory,
                    categoryCounts = categoryCounts,
                    selectedAppearance = selectedAppearance,
                    horizontalPadding = horizontalPadding,
                    onSelectCategory = selectCategory,
                    onSelectAppearance = selectAppearance,
                    onOpenImport = { showMarketSheet = true }
                )
            }

            val themeGrid: @Composable (Modifier, PaddingValues) -> Unit = { gridMod, contentPadding ->
                val _tick = thumbCacheTick
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    state = gridState,
                    modifier = gridMod.fillMaxWidth(),
                    contentPadding = contentPadding,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (filteredThemes.isEmpty()) {
                        item(span = { GridItemSpan(2) }) {
                            InstalledHotEmptyCard(onOpenMarket = { showMarketSheet = true })
                        }
                    } else {
                        items(filteredThemes, key = { it.id }) { desc ->
                            val thumb = if (_tick >= 0) {
                                thumbCache.get(GalleryThumbnailKey(desc.id, previewScreen, previewScenario, galleryMaxScaleKmh))
                            } else null
                            GalleryThemeGridCard(
                                descriptor = desc,
                                thumbnail = thumb,
                                aspect = previewAspect,
                                isInspected = desc.selection == inspectedDescriptor.selection,
                                isActive = desc.selection == activeSelection,
                                isFavorite = desc.id in favoriteThemeIds,
                                isCompatible = desc.compatibility.supports(currentDashboardModel),
                                onClick = {
                                    if (desc.selection == inspectedDescriptor.selection && desc.selection != activeSelection) {
                                        // Second tap on an already-previewed card applies immediately!
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onApplySelection(desc.selection)
                                    } else {
                                        inspectedSelection = desc.selection
                                    }
                                },
                                onToggleFavorite = { toggleFavorite(desc) }
                            )
                        }
                    }
                }
            }

            Column(modifier = Modifier.fillMaxSize().padding(top = 4.dp)) {
                if (isWide) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1.1f)
                                .fillMaxHeight()
                                .verticalScroll(rememberScrollState())
                                .padding(bottom = 8.dp)
                        ) {
                            previewStage(availableHeight * 0.56f)
                        }
                        Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
                            filterBar(0.dp)
                            Spacer(Modifier.height(8.dp))
                            themeGrid(Modifier.weight(1f), PaddingValues(top = 2.dp, bottom = 10.dp))
                        }
                    }
                } else {
                    Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                        previewStage(availableHeight * 0.27f)
                    }
                    Spacer(Modifier.height(8.dp))
                    filterBar(16.dp)
                    Spacer(Modifier.height(8.dp))
                    themeGrid(Modifier.weight(1f), PaddingValues(start = 16.dp, end = 16.dp, top = 2.dp, bottom = 12.dp))
                }

                GalleryApplyBar(
                    descriptor = inspectedDescriptor,
                    currentModel = currentDashboardModel,
                    isAlreadyActive = inspectedDescriptor.selection == activeSelection,
                    onApply = {
                        if (inspectedDescriptor.selection != activeSelection) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onApplySelection(inspectedDescriptor.selection)
                        }
                    }
                )
            }
        }

        if (isZoomed) {
            GalleryZoomOverlay(
                bitmap = previewBitmap,
                themeName = inspectedDescriptor.displayName,
                positionLabel = if (inspectedIndex >= 0) "${inspectedIndex + 1} / ${filteredThemes.size}" else "",
                canStep = filteredThemes.size > 1,
                onPrev = { stepTheme(-1) },
                onNext = { stepTheme(1) },
                onClose = { isZoomed = false }
            )
        }
    }

    if (showDetailSheet) {
        val updEntry = if (inspectedDescriptor.isHotLoaded) availableHotThemeUpdates[inspectedDescriptor.id] else null
        ThemeDetailBottomSheet(
            descriptor = inspectedDescriptor,
            currentModel = currentDashboardModel,
            isFavorite = inspectedDescriptor.id in favoriteThemeIds,
            runtimeError = hotRuntimeError,
            updateEntry = updEntry,
            onToggleFavorite = { toggleFavorite(inspectedDescriptor) },
            onUpdateHotTheme = updEntry?.let { entry ->
                {
                    runtime.installHotThemeFromRegistry(entry, activate = false)
                }
            },
            onUninstallHotTheme = if (inspectedDescriptor.isHotLoaded && inspectedDescriptor.id !in AndroidHotThemeStore.BUNDLED_INSTALL_IDS) {
                {
                    val targetId = inspectedDescriptor.id
                    runtime.uninstallHotTheme(targetId)
                    thumbCache.evictAll()
                    thumbCacheTick++
                    inspectedSelection = runtime.uiState.value.activeThemeSelection
                    showDetailSheet = false
                }
            } else null,
            onOpenUrl = onOpenUrl,
            onDismiss = { showDetailSheet = false }
        )
    }

    if (confirmDeleteInspected && inspectedDescriptor.isHotLoaded) {
        val targetDesc = inspectedDescriptor
        AlertDialog(
            onDismissRequest = { confirmDeleteInspected = false },
            containerColor = DashColors.CardSurface,
            title = {
                Text(
                    "确认删除主题「${targetDesc.displayName}」？",
                    color = DashColors.TextPrimary,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    "将从本地删除该主题源码、贴图与缓存；如当前正在使用，会自动切回默认主题。",
                    color = DashColors.TextSecondary,
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmDeleteInspected = false
                        runtime.uninstallHotTheme(targetDesc.id)
                        thumbCache.evictAll()
                        thumbCacheTick++
                        inspectedSelection = runtime.uiState.value.activeThemeSelection
                    }
                ) {
                    Text("删除", color = DashColors.Red, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDeleteInspected = false }) {
                    Text("取消", color = DashColors.TextSecondary)
                }
            }
        )
    }

    if (showMarketSheet) {
        HotThemeMarketSheet(
            runtime = runtime,
            onOpenUrl = onOpenUrl,
            onInstalledAndInspect = { installedSelection ->
                inspectedSelection = installedSelection
            },
            onDismiss = { showMarketSheet = false }
        )
    }
}

/* -------------------------------------------------------------------------- */
/*  Pinned preview stage                                                       */
/* -------------------------------------------------------------------------- */

@Composable
private fun GalleryPreviewStage(
    bitmap: Bitmap?,
    aspect: Float,
    maxPreviewHeight: Dp,
    descriptor: AnyThemeDescriptor,
    runtimeError: String?,
    isUpdatingTheme: Boolean,
    onUpdateHotTheme: () -> Unit,
    isActive: Boolean,
    isFavorite: Boolean,
    hasCustomWallpaper: Boolean,
    isCustomWallpaperActive: Boolean,
    onEditWallpaper: () -> Unit,
    onToggleFavorite: () -> Unit,
    onShowDetails: () -> Unit,
    onRequestUninstall: (() -> Unit)?,
    isSimulatingRide: Boolean,
    onToggleSimulateRide: (Boolean) -> Unit,
    screen: GalleryPreviewScreen,
    isScreenCovered: Boolean,
    onSelectScreen: (GalleryPreviewScreen) -> Unit,
    scenario: GalleryPreviewScenario,
    onSelectScenario: (GalleryPreviewScenario) -> Unit,
    showKeepoutGuides: Boolean,
    onToggleKeepout: () -> Unit,
    canStep: Boolean,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onZoom: () -> Unit
) {
    Surface(
        color = DashColors.CardSurface,
        shape = DashShapes.Card,
        border = BorderStroke(1.dp, DashColors.CardBorder)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Box(
                    modifier = Modifier
                        .heightIn(max = maxPreviewHeight)
                        .aspectRatio(aspect)
                        .clip(DashShapes.Inner)
                        .background(Color.Black)
                        .then(rememberThemeSwipeModifier(enabled = canStep, onPrev = onPrev, onNext = onNext))
                        .clickable(onClick = onZoom),
                    contentAlignment = Alignment.Center
                ) {
                    if (bitmap != null) {
                        Image(
                            bitmap = bitmap.asImageBitmap(),
                            contentDescription = "主题画廊预览",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        CircularProgressIndicator(
                            color = DashColors.Cyan,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    if (!isScreenCovered) {
                        val previewBrand = screen.profile.brand
                        val unsupportedText = if (previewBrand != null && !descriptor.compatibility.supports(previewBrand)) {
                            "不支持${previewBrand.displayName}"
                        } else {
                            "未声明适配此屏"
                        }
                        GalleryOverlayTag(
                            text = unsupportedText,
                            dotColor = DashColors.Amber,
                            modifier = Modifier.align(Alignment.TopStart).padding(8.dp)
                        )
                    }
                    GalleryOverlayTag(
                        text = if (showKeepoutGuides) "避让框：开" else "避让框",
                        dotColor = if (showKeepoutGuides) DashColors.Red else DashColors.TextTertiary,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                            .clip(DashShapes.Pill)
                            .clickable(onClick = onToggleKeepout)
                    )
                    Icon(
                        Icons.Default.Fullscreen,
                        contentDescription = "放大预览",
                        tint = Color.White.copy(alpha = 0.85f),
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(8.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.55f))
                            .padding(4.dp)
                            .size(16.dp)
                    )
                    if (canStep) {
                        GalleryStepButton(
                            icon = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            description = "上一个主题",
                            onClick = onPrev,
                            modifier = Modifier.align(Alignment.CenterStart).padding(start = 6.dp)
                        )
                        GalleryStepButton(
                            icon = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            description = "下一个主题",
                            onClick = onNext,
                            modifier = Modifier.align(Alignment.CenterEnd).padding(end = 6.dp)
                        )
                    }
                }
            }

            // Title + meta + preview-only Ride Simulation switch
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(
                            descriptor.displayName,
                            color = DashColors.TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        val family = GalleryCategory.familyOf(descriptor)
                        Pill(family.label, if (descriptor.isLightAppearance) DashColors.Amber else DashColors.Cyan)
                        if (isActive) {
                            Pill("使用中", DashColors.Green)
                        }
                        GalleryFavoriteButton(
                            isFavorite = isFavorite,
                            themeName = descriptor.displayName,
                            onClick = onToggleFavorite,
                            size = 28.dp
                        )
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .clip(CircleShape)
                                .clickable(onClick = onShowDetails),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Outlined.Info,
                                contentDescription = "查看主题简介与适配详情",
                                tint = DashColors.TextSecondary,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                        if (onRequestUninstall != null) {
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(CircleShape)
                                    .clickable(onClick = onRequestUninstall),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Default.Delete,
                                    contentDescription = "删除此热加载主题",
                                    tint = DashColors.Red,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.clickable(onClick = onShowDetails),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        val badge = if (descriptor.isHotLoaded) (descriptor.sourceKind?.displayName ?: "热加载") else descriptor.tier.shortBadge
                        Text(
                            "${screen.subtitleLabel} · $badge · ${descriptor.author}",
                            color = DashColors.TextSecondary,
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Icon(
                            Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = DashColors.TextTertiary,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        "模拟骑行",
                        color = if (isSimulatingRide) DashColors.Cyan else DashColors.TextSecondary,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Switch(
                        checked = isSimulatingRide,
                        onCheckedChange = onToggleSimulateRide,
                        modifier = Modifier.scale(0.84f),
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = DashColors.OnCyan,
                            checkedTrackColor = DashColors.Cyan,
                            checkedBorderColor = DashColors.Cyan,
                            uncheckedThumbColor = DashColors.TextSecondary,
                            uncheckedTrackColor = DashColors.CardSurfaceHigh,
                            uncheckedBorderColor = Color(0x33FFFFFF)
                        )
                    )
                }
            }

            if (descriptor.hasUpdate) {
                val targetVer = descriptor.availableUpdateVersion ?: "新版本"
                Surface(
                    color = DashColors.Purple.copy(alpha = 0.16f),
                    shape = DashShapes.Small,
                    border = BorderStroke(1.dp, DashColors.Purple.copy(alpha = 0.40f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(DashShapes.Small)
                        .clickable(enabled = !isUpdatingTheme, onClick = onUpdateHotTheme)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 11.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            Icons.Default.Refresh,
                            contentDescription = null,
                            tint = DashColors.Purple,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            if (isUpdatingTheme) "正在更新主题…" else "发现新版本 v$targetVer · 点击立即更新",
                            color = DashColors.Purple,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = DashColors.Purple.copy(alpha = 0.8f),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            if (!runtimeError.isNullOrBlank()) {
                Surface(
                    color = DashColors.Amber.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        "沙盒诊断：$runtimeError",
                        color = DashColors.Amber,
                        fontSize = 11.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            // Compact scenario + screen picker row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                GallerySegmented(
                    options = GalleryPreviewScenario.entries.map { it to it.label },
                    selected = scenario,
                    onSelect = onSelectScenario,
                    modifier = Modifier.weight(1f)
                )
                GalleryScreenPicker(
                    selected = screen,
                    descriptor = descriptor,
                    isCovered = isScreenCovered,
                    onSelect = onSelectScreen
                )
            }

            if (false && descriptor.capabilities.supportsCustomWallpaper) {
                val accent = if (isCustomWallpaperActive) DashColors.Green else DashColors.Cyan
                val label = when {
                    isCustomWallpaperActive -> "已设置专属壁纸 · 调整构图与护读"
                    hasCustomWallpaper -> "专属壁纸已暂停 · 点击管理"
                    else -> "自定义「${descriptor.displayName}」静态壁纸"
                }
                Surface(
                    color = accent.copy(alpha = 0.13f),
                    shape = DashShapes.Small,
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.28f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(DashShapes.Small)
                        .clickable(onClick = onEditWallpaper)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 11.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            Icons.Default.Image,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            label,
                            color = accent,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = accent.copy(alpha = 0.8f),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

/* -------------------------------------------------------------------------- */
/*  Categorized family filter bar + Dark/Light toggle + Import .nd action      */
/* -------------------------------------------------------------------------- */

@Composable
private fun GalleryFilterSection(
    categories: List<GalleryCategory>,
    selectedCategory: GalleryCategory,
    categoryCounts: Map<GalleryCategory, Int>,
    selectedAppearance: GalleryAppearanceFilter,
    horizontalPadding: Dp = 0.dp,
    onSelectCategory: (GalleryCategory) -> Unit,
    onSelectAppearance: (GalleryAppearanceFilter) -> Unit,
    onOpenImport: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Row 1: Style-family category tabs with counts
        LazyRow(
            contentPadding = PaddingValues(horizontal = horizontalPadding),
            horizontalArrangement = Arrangement.spacedBy(7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            items(categories, key = { it.name }) { cat ->
                val selected = cat == selectedCategory
                val count = categoryCounts[cat] ?: 0
                val label = if (cat == GalleryCategory.FAVORITES) "★ ${cat.label} ($count)" else "${cat.label} ($count)"
                Surface(
                    color = if (selected) DashColors.Cyan.copy(alpha = 0.20f) else DashColors.CardSurfaceHigh,
                    shape = DashShapes.Pill,
                    border = BorderStroke(
                        1.dp,
                        if (selected) DashColors.Cyan.copy(alpha = 0.65f) else DashColors.CardBorder
                    ),
                    modifier = Modifier
                        .clip(DashShapes.Pill)
                        .clickable { onSelectCategory(cat) }
                ) {
                    Text(
                        text = label,
                        color = if (selected) DashColors.Cyan else DashColors.TextSecondary,
                        fontSize = 12.5.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                    )
                }
            }
        }

        // Row 2: Compact Dark/Light filter pills + Import .nd button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = horizontalPadding),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                GalleryAppearanceFilter.entries.forEach { app ->
                    val sel = app == selectedAppearance
                    GalleryStyleChip(
                        label = app.label,
                        selected = sel,
                        onClick = { onSelectAppearance(app) }
                    )
                }
            }

            Surface(
                color = DashColors.CardSurfaceHigh,
                shape = DashShapes.Pill,
                border = BorderStroke(1.dp, DashColors.CardBorder),
                modifier = Modifier
                    .clip(DashShapes.Pill)
                    .clickable(onClick = onOpenImport)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        Icons.Default.AddCircle,
                        contentDescription = null,
                        tint = DashColors.Cyan,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        "导入 .nd",
                        color = DashColors.TextPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Suppress("UNUSED_PARAMETER")
@Composable
private fun GalleryUnusedPlaceholder() {}

@Composable
private fun GalleryStyleChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        color = if (selected) DashColors.Cyan.copy(alpha = 0.18f) else DashColors.CardSurfaceHigh,
        shape = DashShapes.Pill,
        border = if (selected) BorderStroke(1.dp, DashColors.Cyan.copy(alpha = 0.48f)) else null,
        modifier = Modifier.clip(DashShapes.Pill).clickable(onClick = onClick)
    ) {
        Text(
            label,
            color = if (selected) DashColors.Cyan else DashColors.TextSecondary,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}

/* -------------------------------------------------------------------------- */
/*  2-column thumbnail grid card                                               */
/* -------------------------------------------------------------------------- */

@Composable
private fun GalleryThemeGridCard(
    descriptor: AnyThemeDescriptor,
    thumbnail: Bitmap?,
    aspect: Float,
    isInspected: Boolean,
    isActive: Boolean,
    isFavorite: Boolean,
    isCompatible: Boolean,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    val borderColor by animateColorAsState(
        when {
            isActive -> DashColors.Green
            isInspected -> DashColors.Cyan
            else -> DashColors.CardBorder
        },
        label = "galleryGridBorder"
    )
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(DashShapes.Inner)
            .background(
                when {
                    isActive -> DashColors.Green.copy(alpha = 0.08f)
                    isInspected -> DashColors.Cyan.copy(alpha = 0.08f)
                    else -> DashColors.CardSurface
                }
            )
            .border(if (isActive || isInspected) 1.8.dp else 1.dp, borderColor, DashShapes.Inner)
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(aspect)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color.Black),
                contentAlignment = Alignment.Center
            ) {
                if (thumbnail != null) {
                    Image(
                        bitmap = thumbnail.asImageBitmap(),
                        contentDescription = descriptor.displayName,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    CircularProgressIndicator(
                        color = DashColors.Cyan,
                        strokeWidth = 1.8.dp,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            val isUserImported = descriptor.isHotLoaded && descriptor.id !in AndroidHotThemeStore.BUNDLED_INSTALL_IDS
            val topLeftBadge: Pair<String, Color>? = when {
                isActive -> "使用中" to DashColors.Green
                descriptor.isLightAppearance -> "浅色" to DashColors.Amber
                isUserImported -> "自导入" to DashColors.Purple
                else -> null
            }
            if (topLeftBadge != null) {
                Surface(
                    color = topLeftBadge.second.copy(alpha = 0.90f),
                    shape = CircleShape,
                    modifier = Modifier.align(Alignment.TopStart).padding(5.dp)
                ) {
                    Text(
                        topLeftBadge.first,
                        color = if (topLeftBadge.second == DashColors.Amber) Color(0xFF14120A) else Color.White,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(5.dp)
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.55f))
                    .clickable(onClick = onToggleFavorite),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    if (isFavorite) Icons.Filled.Star else Icons.Outlined.StarBorder,
                    contentDescription = if (isFavorite) "取消收藏「${descriptor.displayName}」" else "收藏「${descriptor.displayName}」",
                    tint = if (isFavorite) DashColors.Amber else Color.White.copy(alpha = 0.85f),
                    modifier = Modifier.size(14.dp)
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 10.dp, end = 10.dp, top = 2.dp, bottom = 10.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    descriptor.displayName,
                    color = if (isInspected) DashColors.Cyan else DashColors.TextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                when {
                    isActive -> Text(
                        "当前",
                        color = DashColors.Green,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    isInspected -> Text(
                        "再点应用",
                        color = DashColors.Cyan,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    !isCompatible -> Icon(
                        Icons.Default.Warning,
                        contentDescription = "未声明适配当前尺寸",
                        tint = DashColors.Amber,
                        modifier = Modifier.size(13.dp)
                    )
                }
            }

            val familyLabel = GalleryCategory.familyOf(descriptor).label
            Text(
                "$familyLabel · ${descriptor.subtitle}",
                color = DashColors.TextSecondary,
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/* -------------------------------------------------------------------------- */
/*  Bottom CTA & Detail Bottom Sheet                                           */
/* -------------------------------------------------------------------------- */

@Composable
private fun GalleryApplyBar(
    descriptor: AnyThemeDescriptor,
    currentModel: NinebotDashboardModel,
    isAlreadyActive: Boolean,
    onApply: () -> Unit
) {
    val isBlockedByBrand = descriptor.capabilities.requiresNinebotBLE &&
        !descriptor.compatibility.supports(currentModel.brand)
    val isDisabled = isAlreadyActive || isBlockedByBrand
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(DashColors.BgObsidian)
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Button(
            onClick = onApply,
            enabled = !isDisabled,
            modifier = Modifier.fillMaxWidth().height(54.dp),
            shape = RoundedCornerShape(18.dp),
            border = when {
                isBlockedByBrand -> BorderStroke(1.dp, DashColors.Amber.copy(alpha = 0.42f))
                isAlreadyActive -> BorderStroke(1.dp, DashColors.CardBorder)
                else -> null
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = DashColors.Cyan,
                contentColor = DashColors.OnCyan,
                disabledContainerColor = DashColors.CardSurfaceHigh,
                disabledContentColor = if (isBlockedByBrand) DashColors.Amber else DashColors.TextSecondary
            )
        ) {
            if (isBlockedByBrand) {
                Icon(
                    Icons.Default.Warning,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
            } else if (isAlreadyActive) {
                Icon(
                    Icons.Default.CheckCircle,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
            }
            Text(
                when {
                    isBlockedByBrand -> "仅支持ZEEHO蓝牙车型，不支持${currentModel.brand.displayName}"
                    isAlreadyActive -> "当前已使用「${descriptor.displayName}」"
                    else -> "应用「${descriptor.displayName}」"
                },
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun ThemeDetailBottomSheet(
    descriptor: AnyThemeDescriptor,
    currentModel: NinebotDashboardModel,
    isFavorite: Boolean,
    runtimeError: String?,
    updateEntry: ThemeRegistryEntry?,
    onToggleFavorite: () -> Unit,
    onUpdateHotTheme: (suspend () -> Unit)?,
    onUninstallHotTheme: (() -> Unit)?,
    onOpenUrl: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var isUpdating by remember { mutableStateOf(false) }
    var updateMessage by remember { mutableStateOf<String?>(null) }
    var showUninstallDialog by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = DashColors.CardSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    descriptor.displayName,
                    color = DashColors.TextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    modifier = Modifier.weight(1f, fill = false)
                )
                if (descriptor.isHotLoaded) {
                    Pill("热加载 v${descriptor.version ?: "1.0.0"}", DashColors.Purple)
                } else {
                    Pill(descriptor.tier.displayName, if (descriptor.tier == ThemeTier.COMMUNITY) DashColors.Purple else DashColors.Cyan)
                }
                Spacer(Modifier.weight(1f))
                GalleryFavoriteButton(
                    isFavorite = isFavorite,
                    themeName = descriptor.displayName,
                    onClick = onToggleFavorite
                )
            }

            if (!runtimeError.isNullOrBlank()) {
                Surface(
                    color = DashColors.Amber.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        "运行诊断错误：$runtimeError",
                        color = DashColors.Amber,
                        fontSize = 12.sp,
                        modifier = Modifier.fillMaxWidth().padding(10.dp)
                    )
                }
            }

            Text(
                descriptor.galleryDescription,
                color = DashColors.TextPrimary.copy(alpha = 0.92f),
                fontSize = 14.sp,
                lineHeight = 20.sp
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    Icons.Default.Person,
                    contentDescription = null,
                    tint = DashColors.TextSecondary,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    "作者：${descriptor.author}",
                    color = DashColors.TextSecondary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
                val linkUrl = descriptor.authorUrl ?: descriptor.sourceRepoUrl
                if (linkUrl != null && linkUrl.startsWith("https://")) {
                    Row(
                        modifier = Modifier
                            .clip(DashShapes.Pill)
                            .background(DashColors.Cyan.copy(alpha = 0.14f))
                            .clickable { onOpenUrl(linkUrl) }
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(if (descriptor.isHotLoaded) "来源仓库" else "GitHub 主页", color = DashColors.Cyan, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
                        Icon(
                            Icons.AutoMirrored.Filled.OpenInNew,
                            contentDescription = "打开链接",
                            tint = DashColors.Cyan,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(DashShapes.Inner)
                    .background(DashColors.BgObsidian.copy(alpha = 0.72f))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CompatibilityTagRow("视觉风格") {
                    if (descriptor.styleTags.isEmpty()) {
                        Pill(descriptor.shortTag, DashColors.Cyan)
                    } else {
                        descriptor.styleTags.forEach { tag ->
                            Pill(tag.displayName, DashColors.Cyan)
                        }
                    }
                }
                CompatibilityTagRow("适配品牌") {
                    descriptor.compatibility.brands.forEach { brand ->
                        Pill(brand.badgeLabel, if (brand.isCastingSupported) DashColors.Green else DashColors.Blue)
                    }
                    if (descriptor.compatibility.supportsAllBrands) {
                        Pill("全品牌自适应", DashColors.Cyan)
                    }
                }
                CompatibilityTagRow("适配尺寸") {
                    descriptor.compatibility.screens.forEach { sz ->
                        val isCur = sz == currentModel.screenSize
                        Pill(sz.displayName, if (isCur) DashColors.Cyan else DashColors.TextSecondary)
                    }
                    if (descriptor.compatibility.supportsAllScreens) {
                        Pill("全尺寸响应式", DashColors.Green)
                    }
                }
                CompatibilityTagRow("渲染特性") {
                    if (descriptor.isHotLoaded) {
                        Pill("FluxVM 热加载沙盒", DashColors.Purple)
                    }
                    if (descriptor.isLightAppearance) {
                        Pill("强光浅色底", DashColors.Amber)
                    } else {
                        Pill("深色座舱", DashColors.TextSecondary)
                    }
                    if (descriptor.capabilities.isContinuousDynamic) {
                        Pill("常驻动效", DashColors.Purple)
                    }
                    if (false && descriptor.capabilities.supportsCustomWallpaper) {
                        Pill("支持自定义壁纸", DashColors.Green)
                    }
                    if (descriptor.capabilities.hasCustomNitroEffect) {
                        Pill("专属氮气特效", DashColors.Purple)
                    }
                    if (descriptor.capabilities.requiresNinebotBLE) {
                        Pill("需ZEEHO蓝牙凭证", DashColors.Amber)
                    }
                }
            }

            if (descriptor.isHotLoaded) {
                if (updateEntry != null && onUpdateHotTheme != null) {
                    Button(
                        onClick = {
                            scope.launch {
                                isUpdating = true
                                updateMessage = null
                                runCatching { onUpdateHotTheme() }
                                    .onSuccess { updateMessage = "已成功更新至 v${updateEntry.version}" }
                                    .onFailure { updateMessage = "更新失败：${it.message}" }
                                isUpdating = false
                            }
                        },
                        enabled = !isUpdating,
                        colors = ButtonDefaults.buttonColors(containerColor = DashColors.Cyan, contentColor = DashColors.OnCyan),
                        modifier = Modifier.fillMaxWidth().height(44.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(if (isUpdating) "正在更新…" else "更新到 v${updateEntry.version}", fontWeight = FontWeight.Bold)
                    }
                }
                updateMessage?.let { msg ->
                    Text(msg, color = DashColors.Cyan, fontSize = 12.sp)
                }
                if (onUninstallHotTheme != null) {
                    Button(
                        onClick = { showUninstallDialog = true },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = DashColors.Red.copy(alpha = 0.16f),
                            contentColor = DashColors.Red
                        ),
                        modifier = Modifier.fillMaxWidth().height(44.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("卸载该热加载主题", fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            if (!descriptor.compatibility.supports(currentModel)) {
                val mismatchText = if (!descriptor.compatibility.supports(currentModel.brand)) {
                    "当前设置为「${currentModel.displayName}」，该主题仅支持${descriptor.compatibility.compactBrandsSummary}，不支持${currentModel.brand.displayName}。"
                } else {
                    "当前设置为「${currentModel.displayName}」，该主题未声明适配此尺寸，切换后将使用兜底缩放。"
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.Warning,
                        contentDescription = null,
                        tint = DashColors.Amber,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        mismatchText,
                        color = DashColors.Amber,
                        fontSize = 12.sp,
                        lineHeight = 17.sp
                    )
                }
            } else if (descriptor.capabilities.requiresNinebotBLE) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Outlined.Info,
                        contentDescription = null,
                        tint = DashColors.Cyan,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        "此主题需配对ZEEHO原厂蓝牙凭证以读取实时档位，换挡瞬间触发居中巨字与全屏冲击波变色特效（未配对时可在模拟骑行预览）。",
                        color = DashColors.TextSecondary,
                        fontSize = 12.sp,
                        lineHeight = 17.sp
                    )
                }
            }
        }
    }

    if (showUninstallDialog) {
        AlertDialog(
            onDismissRequest = { showUninstallDialog = false },
            containerColor = DashColors.CardSurface,
            title = { Text("确定卸载「${descriptor.displayName}」？", color = DashColors.TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "将从本地删除该主题源码、贴图缓存与编译产物；如正在使用，会自动切回默认主题。",
                    color = DashColors.TextSecondary,
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showUninstallDialog = false
                    onUninstallHotTheme?.invoke()
                }) { Text("卸载主题", color = DashColors.Red, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showUninstallDialog = false }) {
                    Text("取消", color = DashColors.TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun InstalledHotEmptyCard(onOpenMarket: () -> Unit) {
    Surface(
        color = DashColors.CardSurface,
        shape = DashShapes.Card,
        border = BorderStroke(1.dp, DashColors.Cyan.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("尚未安装热加载主题", color = DashColors.TextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Text(
                "可从官方市场一键安装，或直接导入任意 GitHub / Gitee 仓库与 .zip / .ndtheme 离线压缩包。",
                color = DashColors.TextSecondary,
                fontSize = 12.5.sp
            )
            Button(
                onClick = onOpenMarket,
                colors = ButtonDefaults.buttonColors(containerColor = DashColors.Cyan, contentColor = DashColors.OnCyan),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(Icons.Default.AddCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("打开主题市场 / 导入", fontWeight = FontWeight.Bold)
            }
        }
    }
}

/* -------------------------------------------------------------------------- */
/*  Shared gallery controls & empty states                                     */
/* -------------------------------------------------------------------------- */

@Composable
private fun rememberThemeSwipeModifier(
    enabled: Boolean,
    onPrev: () -> Unit,
    onNext: () -> Unit
): Modifier {
    if (!enabled) return Modifier
    val currentPrev by rememberUpdatedState(onPrev)
    val currentNext by rememberUpdatedState(onNext)
    val threshold = with(LocalDensity.current) { 48.dp.toPx() }
    return Modifier.pointerInput(threshold) {
        var total = 0f
        detectHorizontalDragGestures(
            onDragStart = { total = 0f },
            onDragEnd = {
                when {
                    total <= -threshold -> currentNext()
                    total >= threshold -> currentPrev()
                }
                total = 0f
            },
            onDragCancel = { total = 0f }
        ) { change, dragAmount ->
            change.consume()
            total += dragAmount
        }
    }
}

@Composable
private fun GalleryStepButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(34.dp)
            .clip(CircleShape)
            .background(Color.Black.copy(alpha = 0.5f))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = description, tint = Color.White.copy(alpha = 0.92f), modifier = Modifier.size(22.dp))
    }
}

@Composable
private fun GalleryScreenPicker(
    selected: GalleryPreviewScreen,
    descriptor: AnyThemeDescriptor,
    isCovered: Boolean,
    onSelect: (GalleryPreviewScreen) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        Row(
            modifier = Modifier
                .clip(DashShapes.Small)
                .background(DashColors.BgObsidian)
                .border(1.dp, DashColors.CardBorder, DashShapes.Small)
                .clickable { expanded = true }
                .padding(start = 10.dp, end = 4.dp, top = 7.dp, bottom = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Box(
                Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(if (isCovered) DashColors.Green else DashColors.Amber)
            )
            Text(
                selected.label,
                color = DashColors.TextPrimary,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
            Icon(
                Icons.Default.ArrowDropDown,
                contentDescription = "切换预览屏幕",
                tint = DashColors.TextSecondary,
                modifier = Modifier.size(18.dp)
            )
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.background(DashColors.CardSurfaceHigh)
        ) {
            GalleryPreviewScreen.ae5iPreviewOptions.forEach { option ->
                val covered = option.profile.isCoveredBy(descriptor.compatibility)
                DropdownMenuItem(
                    text = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                option.label,
                                color = if (option == selected) DashColors.Cyan else DashColors.TextPrimary,
                                fontSize = 14.sp,
                                fontWeight = if (option == selected) FontWeight.SemiBold else FontWeight.Normal
                            )
                            if (!covered) {
                                Text("未声明适配", color = DashColors.Amber, fontSize = 11.sp)
                            }
                        }
                    },
                    trailingIcon = {
                        if (option == selected) {
                            Icon(Icons.Default.Check, contentDescription = null, tint = DashColors.Cyan, modifier = Modifier.size(18.dp))
                        }
                    },
                    onClick = {
                        expanded = false
                        onSelect(option)
                    }
                )
            }
        }
    }
}

@Composable
private fun <T> GallerySegmented(
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(DashShapes.Small)
            .background(DashColors.BgObsidian)
            .border(1.dp, DashColors.CardBorder, DashShapes.Small)
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        options.forEach { (value, label) ->
            val isSel = value == selected
            val bg by animateColorAsState(if (isSel) DashColors.CardSurfaceHigh else Color.Transparent, label = "gallerySeg")
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(bg)
                    .then(
                        if (isSel) Modifier.border(1.dp, DashColors.Cyan.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
                        else Modifier
                    )
                    .clickable { onSelect(value) }
                    .padding(vertical = 5.dp, horizontal = 2.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    label,
                    color = if (isSel) DashColors.Cyan else DashColors.TextSecondary,
                    fontWeight = if (isSel) FontWeight.SemiBold else FontWeight.Medium,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun GalleryZoomOverlay(
    bitmap: Bitmap?,
    themeName: String,
    positionLabel: String,
    canStep: Boolean,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onClose: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.95f))
            .then(rememberThemeSwipeModifier(enabled = canStep, onPrev = onPrev, onNext = onNext))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClose
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(12.dp),
        contentAlignment = Alignment.Center
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = "主题全尺寸预览",
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize().padding(vertical = 36.dp)
            )
        }
        Row(
            modifier = Modifier.align(Alignment.TopCenter),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(themeName, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            if (positionLabel.isNotEmpty()) {
                Text(positionLabel, color = Color.White.copy(alpha = 0.6f), fontSize = 12.sp, fontFamily = FontFamily.Monospace)
            }
        }
        Text(
            if (canStep) "左右滑动切换主题，轻点任意处返回" else "轻点任意处返回",
            color = Color.White.copy(alpha = 0.55f),
            fontSize = 12.sp,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
        if (canStep) {
            GalleryStepButton(
                icon = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                description = "上一个主题",
                onClick = onPrev,
                modifier = Modifier.align(Alignment.CenterStart)
            )
            GalleryStepButton(
                icon = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                description = "下一个主题",
                onClick = onNext,
                modifier = Modifier.align(Alignment.CenterEnd)
            )
        }
    }
}

@Composable
private fun GalleryFavoriteButton(
    isFavorite: Boolean,
    themeName: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 34.dp
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            if (isFavorite) Icons.Filled.Star else Icons.Outlined.StarBorder,
            contentDescription = if (isFavorite) "取消收藏「$themeName」" else "收藏「$themeName」",
            tint = if (isFavorite) DashColors.Amber else DashColors.TextTertiary,
            modifier = Modifier.size(19.dp)
        )
    }
}

@Composable
private fun FavoritesEmptyCard() {
    Surface(
        color = DashColors.CardSurface,
        shape = DashShapes.Card,
        border = BorderStroke(1.dp, DashColors.Amber.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Outlined.StarBorder, null, tint = DashColors.Amber, modifier = Modifier.size(22.dp))
                Text(
                    "还没有收藏的主题",
                    color = DashColors.TextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }
            Text(
                "点击任意主题卡片右上角的 ☆ 即可收藏。收藏的主题会集中显示在这里，并在「仪表」首页显示快捷切换条。",
                color = DashColors.TextSecondary,
                fontSize = 12.5.sp,
                lineHeight = 18.sp
            )
        }
    }
}

@Composable
private fun FilteredStyleEmptyCard(
    styleLabel: String,
    onResetStyle: () -> Unit
) {
    Surface(
        color = DashColors.CardSurface,
        shape = DashShapes.Card,
        border = BorderStroke(1.dp, DashColors.CardBorder)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                "该分类下暂无「$styleLabel」风格主题",
                color = DashColors.TextPrimary,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp
            )
            Surface(
                color = DashColors.Cyan.copy(alpha = 0.16f),
                shape = DashShapes.Pill,
                modifier = Modifier.clip(DashShapes.Pill).clickable(onClick = onResetStyle)
            ) {
                Text(
                    "查看全部风格",
                    color = DashColors.Cyan,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                )
            }
        }
    }
}

@Composable
private fun CommunityEmptyCard(onOpenUrl: (String) -> Unit) {
    Surface(
        color = DashColors.CardSurface,
        shape = DashShapes.Card,
        border = BorderStroke(1.dp, DashColors.Purple.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                "欢迎共创社区主题",
                color = DashColors.TextPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
            Text(
                "维护自己的 Git 仓库即可上架官方热加载市场，也可提交单文件 Swift 自动同步 iOS / Android 双端。",
                color = DashColors.TextSecondary,
                fontSize = 12.5.sp,
                lineHeight = 18.sp
            )
            Button(
                onClick = { onOpenUrl("https://github.com/zyfzsi/NinebotDash/blob/main/docs/CONTRIBUTING_THEMES.md") },
                modifier = Modifier.fillMaxWidth().height(42.dp),
                shape = DashShapes.Small,
                colors = ButtonDefaults.buttonColors(
                    containerColor = DashColors.Purple.copy(alpha = 0.20f),
                    contentColor = DashColors.Purple
                )
            ) {
                Icon(Icons.AutoMirrored.Filled.OpenInNew, null, modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(6.dp))
                Text("查看主题投稿与热加载规范", fontWeight = FontWeight.SemiBold, fontSize = 13.5.sp)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CompatibilityTagRow(label: String, content: @Composable () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            label,
            color = DashColors.TextTertiary,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.width(56.dp).padding(top = 3.dp)
        )
        FlowRow(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            content()
        }
    }
}

@Composable
private fun GalleryOverlayTag(text: String, dotColor: Color, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .clip(DashShapes.Pill)
            .background(Color.Black.copy(alpha = 0.62f))
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(Modifier.size(6.dp).clip(CircleShape).background(dotColor))
        Text(text, color = Color.White.copy(alpha = 0.92f), fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold)
    }
}

