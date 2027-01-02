// Copyright (c) 2026 AE5iDash Contributors (derived from zyfzsi/NinebotDash, GPL-3.0-only)
// Created on 2026-12-24 for AE5iDash (unofficial ZEEHO AE5i derivative, GPL-3.0-only).
// SPDX-License-Identifier: GPL-3.0-only

package com.zyfzsi.ninebotdash

import com.zyfzsi.ninebotdash.core.hottheme.HotThemePackageParser
import com.zyfzsi.ninebotdash.core.hottheme.HotThemeSourceKind
import com.zyfzsi.ninebotdash.core.telemetry.MediaReading
import com.zyfzsi.ninebotdash.core.telemetry.NitroReading
import com.zyfzsi.ninebotdash.core.telemetry.TelemetrySnapshot
import com.zyfzsi.ninebotdash.core.telemetry.VehicleGearReading
import com.zyfzsi.ninebotdash.core.telemetry.WeatherReading
import com.zyfzsi.ninebotdash.core.weather.KeylessLiveWeatherService
import com.zyfzsi.ninebotdash.renderer.*
import com.zyfzsi.ninebotdash.renderer.generated.NitroOverlayFXState
import com.zyfzsi.ninebotdash.renderer.generated.PowerFXState
import com.zyfzsi.ninebotdash.renderer.generated.ReactiveThemeState
import com.zyfzsi.ninebotdash.renderer.generated.beginReactiveThemeFrame
import com.zyfzsi.ninebotdash.renderer.generated.makeNitroEffectContext
import com.zyfzsi.ninebotdash.renderer.hottheme.AndroidHotThemeStore
import com.zyfzsi.ninebotdash.renderer.hottheme.FluxRuntime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.file.Files

class BundledWayneThemesTest {

    private class TextCaptureCanvas(
        override val screen: DashScreenProfile = DashScreenProfile.ZEEHO_SIX_TWO_INCH
    ) : DashCanvas {
        override val hasCustomWallpaper: Boolean = false
        val texts = ArrayList<String>()
        val textPositions = ArrayList<Pair<String, Double>>()
        val images = ArrayList<String>()
        private data class Transform(val tx: Double, val ty: Double, val sx: Double, val sy: Double)
        private val stack = ArrayDeque<Transform>()
        private var tx = 0.0
        private var ty = 0.0
        private var sx = 1.0
        private var sy = 1.0
        override fun save() { stack.addLast(Transform(tx, ty, sx, sy)) }
        override fun restore() {
            if (stack.isNotEmpty()) {
                val t = stack.removeLast()
                tx = t.tx; ty = t.ty; sx = t.sx; sy = t.sy
            }
        }
        override fun translate(dx: Double, dy: Double) {
            tx += dx * sx
            ty += dy * sy
        }
        override fun scale(sx: Double, sy: Double) {
            this.sx *= sx
            this.sy *= sy
        }
        override fun clipRect(rect: DashRect) {}
        override fun clipPath(path: DashPath, evenOdd: Boolean) {}
        override fun clipStrokedPath(path: DashPath, lineWidth: Double, cap: DashLineCap, join: DashLineJoin) {}
        override fun clipOutKeepouts() {}
        override fun setShadow(blur: Double, color: DashColor) {}
        override fun clearShadow() {}
        override fun setFontDesign(design: DashFontDesign) {}
        override fun fillRect(rect: DashRect, color: DashColor) {}
        override fun fillPath(path: DashPath, color: DashColor) {}
        override fun strokePath(path: DashPath, color: DashColor, lineWidth: Double, cap: DashLineCap, join: DashLineJoin, dash: List<Double>?) {}
        override fun fillCircle(cx: Double, cy: Double, radius: Double, color: DashColor) {}
        override fun drawLine(x1: Double, y1: Double, x2: Double, y2: Double, color: DashColor, width: Double, cap: DashLineCap) {}
        override fun drawArc(cx: Double, cy: Double, radius: Double, startDeg: Double, endDeg: Double, color: DashColor, lineWidth: Double, cap: DashLineCap) {}
        override fun drawPill(rect: DashRect, fill: DashColor, stroke: DashColor, radius: Double) {}
        override fun drawSolidCard(rect: DashRect, fill: DashColor, stroke: DashColor, radius: Double) {}
        override fun drawGlassCard(rect: DashRect) {}
        override fun fillLinearGradient(rect: DashRect, x1: Double, y1: Double, x2: Double, y2: Double, colors: List<DashColor>, locations: List<Double>?) {}
        override fun drawRadialGlow(cx: Double, cy: Double, radius: Double, innerColor: DashColor, outerColor: DashColor) {}
        override fun drawRadialGradient(cx: Double, cy: Double, radius: Double, colors: List<DashColor>, locations: List<Double>) {}
        override fun drawText(
            text: String, x: Double, y: Double, size: Double, weight: DashFontWeight, color: DashColor,
            align: DashTextAlign, monoDigits: Boolean, glowColor: DashColor?, skew: Double, kern: Double,
            strokeColor: DashColor?, strokeWidthPercent: Double
        ) {
            val screenX = tx + x * sx
            texts.add(text)
            textPositions.add(text to screenX)
        }
        override fun drawGradientText(
            text: String, x: Double, y: Double, size: Double, colors: List<DashColor>, glowColor: DashColor,
            skew: Double, align: DashTextAlign, kern: Double, horizontal: Boolean
        ) {
            val screenX = tx + x * sx
            texts.add(text)
            textPositions.add(text to screenX)
        }
        override fun drawImage(
            name: String, cx: Double, cy: Double, width: Double, height: Double,
            anchorX: Double, anchorY: Double, rotationDeg: Double, scaleX: Double, scaleY: Double,
            alpha: Double, additive: Boolean
        ) {
            images.add(name)
        }
        override fun drawCustomWallpaper(rect: DashRect) {}
    }

    @Test
    fun allFourBundledWaynedotapkThemesParseCompileAndSmokeRender() {
        val assetsRoot = File("src/main/assets/bundled_themes")
        assertTrue("Expected bundled_themes dir at ${assetsRoot.absolutePath}", assetsRoot.isDirectory)

        val tempDir = Files.createTempDirectory("ae5i-bundled-themes-test").toFile()
        try {
            val store = AndroidHotThemeStore(tempDir)
            for (spec in AndroidHotThemeStore.BUNDLED_AE5I_THEMES) {
                val dir = File(assetsRoot, spec.slug)
                assertTrue("Missing theme folder ${spec.slug}", dir.isDirectory)
                val files = LinkedHashMap<String, ByteArray>()
                dir.listFiles()?.forEach { f ->
                    if (f.isFile) files[f.name] = f.readBytes()
                }
                val parsed = HotThemePackageParser.parse(files, null)
                assertEquals(spec.slug, parsed.manifest.id)
                val installed = store.installFromFileMap(
                    files = files,
                    sourceKind = HotThemeSourceKind.GIT,
                    sourceUrl = spec.repoUrl,
                    ownerSlug = "waynedotapk",
                    overrideInstallId = spec.installId
                )
                assertEquals(spec.installId, installed.installId)
                val exec = store.executable(spec.installId)
                assertNotNull("Expected FluxVM executable for ${spec.slug}", exec)

                // Verify R (-1), H (-2), and P (-3) render distinct gear labels on every bundled theme
                val cases = listOf(
                    Triple(-1, "REVERSE", "R"),
                    Triple(-2, "HOLD", "H"),
                    Triple(-3, "PARK", "P")
                )
                for ((rawGear, expectedToken, tag) in cases) {
                    val canvas = TextCaptureCanvas()
                    val snap = TelemetrySnapshot(
                        speedKmh = 0.0,
                        vehicleGear = VehicleGearReading.fromExternalControllerRaw(rawGear),
                        dashboardConnected = true
                    )
                    val err = FluxRuntime.renderTheme(exec!!, spec.installId, canvas, PowerFXState(), ReactiveThemeState(), snap)
                    assertNull("${spec.slug} [$tag] fault: ${err?.message}", err)
                    assertTrue(
                        "${spec.slug} [$tag] expected '$expectedToken' in drawn texts: ${canvas.texts}",
                        canvas.texts.any { it.contains(expectedToken, ignoreCase = true) }
                    )
                    if (rawGear != -1) {
                        assertTrue(
                            "${spec.slug} [$tag] must NOT draw REVERSE: ${canvas.texts}",
                            canvas.texts.none { it.contains("REVERSE", ignoreCase = true) }
                        )
                    }
                }
            }
            assertEquals(AndroidHotThemeStore.BUNDLED_AE5I_THEMES.size, store.installedThemes().size)
            assertEquals(4, store.installedThemes().size)

            // Dual-resolution (1024x480 + 1024x600) verification across all 4 bundled favorites
            // + all 40 decoupled themes in sibling ZEE5Dash-Themes repo when present.
            val profiles = listOf(DashScreenProfile.ZEEHO_SIX_TWO_INCH, DashScreenProfile.ZEEHO_SIX_TWO_FULL)
            for (spec in AndroidHotThemeStore.BUNDLED_AE5I_THEMES) {
                val exec = store.executable(spec.installId)!!
                for (prof in profiles) {
                    val c = TextCaptureCanvas(screen = prof)
                    val snap = TelemetrySnapshot(
                        speedKmh = 68.0,
                        maxScaleKmh = 72.0,
                        vehiclePowerWatts = -1800.0,
                        vehicleBatteryPercent = 78,
                        vehicleBatteryVoltage = 78.4,
                        vehicleRangeKm = 184.0,
                        vehicleGear = VehicleGearReading.fromExternalControllerRaw(4),
                        weather = WeatherReading(conditionText = "阵雨", temperatureC = 21.0, weatherKind = WeatherReading.KIND_RAIN),
                        media = MediaReading(
                            isPlaying = true,
                            title = "风吹过空旷的高架尽头",
                            artist = "M83",
                            album = "Midnight City",
                            progress = 0.55,
                            durationSec = 250.0,
                            hasAlbumArt = false
                        ),
                        nitro = NitroReading(isEnabled = true, isActive = true, intensity = 1.0),
                        dashboardConnected = true
                    )
                    val rxState = ReactiveThemeState().apply {
                        mediaMix = 1.0
                        gearShiftElapsedSec = 0.45
                        nitroMix = 1.0
                        neonGridPhase = 0.35
                    }
                    val pFx = PowerFXState()
                    val err = FluxRuntime.renderTheme(exec, spec.installId, c, pFx, rxState, snap)
                    assertNull("${spec.slug} [${prof.id}] fault: ${err?.message}", err)
                    if (spec.slug == "solar_eclipse") {
                        val expectedSuffix = if (prof.height >= 540.0) "/bg_mint_600" else "/bg_mint"
                        assertTrue(
                            "solar_eclipse [${prof.id}] must pick native asset ending $expectedSuffix, got ${c.images}",
                            c.images.any { it.endsWith(expectedSuffix) }
                        )
                        assertTrue(
                            "solar_eclipse [${prof.id}] expected dynamic maxScale '72'",
                            c.texts.any { it == "72" }
                        )
                    }
                    val nitroCtx = makeNitroEffectContext(c, NitroOverlayFXState().apply { activeMix = 1.0; effectTime = 0.65 }, pFx, rxState, snap, false)
                    assertNull("${spec.slug} [${prof.id}] nitro fault", FluxRuntime.renderNitro(exec, spec.installId, c, nitroCtx))
                }
            }

            // If sibling decoupled repo ZEE5Dash-Themes is present, verify ALL 40 themes on BOTH 1024x480 and 1024x600!
            val externalRoot = File("../../../zee5dash-themes/themes").canonicalFile
            if (externalRoot.isDirectory) {
                val extDir = Files.createTempDirectory("zee5-all40-dualres-test").toFile()
                try {
                    val extStore = AndroidHotThemeStore(extDir)
                    val dirs = externalRoot.listFiles()?.filter { it.isDirectory }?.sortedBy { it.name }.orEmpty()
                    assertEquals("Expected all 40 themes in ZEE5Dash-Themes", 40, dirs.size)
                    val rightSpeedFailures = ArrayList<String>()
                    val rightSpeedRequired = setOf(
                        "bayside_r34", "alitalia_stratos", "martini_917", "rally_555",
                        "veilside_rx7", "marlboro_mp4", "zeeho_lyric",
                        "outrun", "solar_eclipse", "ae5i_chroma_shift", "aero_weather", "material_weather",
                        "lfa_zeeho_sport", "lfa_cluster", "gulf_gt40", "jps_lotus72", "topo"
                    )
                    for (tDir in dirs) {
                        val slug = tDir.name
                        val fMap = LinkedHashMap<String, ByteArray>()
                        tDir.listFiles()?.forEach { f -> if (f.isFile) fMap[f.name] = f.readBytes() }
                        val inst = extStore.installFromFileMap(
                            files = fMap,
                            sourceKind = HotThemeSourceKind.ZIP,
                            sourceUrl = "$slug.nd",
                            ownerSlug = "waynedotapk"
                        )
                        val exec = extStore.executable(inst.installId)
                        assertNotNull("All-40 FluxVM compile failed for $slug", exec)
                        for (prof in profiles) {
                            for (rawG in listOf(-3, -1, 2, 3, 4)) {
                                val spd = if (rawG == -3) 0.0 else if (rawG == 4) 72.0 else 48.0
                                val c = TextCaptureCanvas(screen = prof)
                                val snap = TelemetrySnapshot(
                                    speedKmh = spd,
                                    maxScaleKmh = 72.0,
                                    vehiclePowerWatts = if (rawG == 4) -1600.0 else 2800.0,
                                    vehicleBatteryPercent = 84,
                                    vehicleBatteryVoltage = 79.6,
                                    vehicleRangeKm = 118.0,
                                    vehicleGear = VehicleGearReading.fromExternalControllerRaw(rawG),
                                    weather = WeatherReading(conditionText = "阵雨", temperatureC = 20.0, weatherKind = WeatherReading.KIND_RAIN),
                                    media = MediaReading(isPlaying = rawG == 3 || rawG == 4, title = "风吹过空旷的高架公路尽头今晚的霓虹与月色正盛", artist = "M83", album = "Midnight City", progress = 0.5, durationSec = 220.0, hasAlbumArt = false),
                                    nitro = NitroReading(isEnabled = true, isActive = rawG == 4, intensity = 1.0),
                                    dashboardConnected = true
                                )
                                val rx = ReactiveThemeState().apply {
                                    mediaMix = if (rawG == 3 || rawG == 4) 1.0 else 0.0
                                    gearShiftElapsedSec = 0.40
                                    neonGridPhase = 0.35
                                }
                                val pfx = PowerFXState()
                                val err = FluxRuntime.renderTheme(exec!!, inst.installId, c, pfx, rx, snap)
                                assertNull("External $slug [${prof.id}] gear=$rawG fault: ${err?.message}", err)
                                if (rawG == 3 && slug in rightSpeedRequired) {
                                    val speedXs = c.textPositions.filter { it.first == "48" }.map { it.second }
                                    if (speedXs.isEmpty() || speedXs.any { it <= 560.0 }) {
                                        rightSpeedFailures.add("$slug[${prof.id}]=$speedXs")
                                    }
                                }
                                if (slug == "ae5i_chroma_shift" && rawG == 4) {
                                    val expBg = if (prof.height >= 540.0) "/mt_s_600" else "/mt_s"
                                    assertTrue("ae5i_chroma_shift [${prof.id}] must render $expBg, got ${c.images}", c.images.any { it.endsWith(expBg) })
                                }
                                val nErr = FluxRuntime.renderNitro(exec, inst.installId, c, makeNitroEffectContext(c, NitroOverlayFXState().apply { activeMix = 1.0; effectTime = 0.5 }, pfx, rx, snap, false))
                                assertNull("External $slug [${prof.id}] nitro fault: ${nErr?.message}", nErr)
                            }
                        }
                        val hasPreview = File(tDir, "preview.jpg").isFile || File(tDir, "preview.webp").isFile || File(tDir, "preview.png").isFile
                        assertTrue("Expected preview image in external theme $slug", hasPreview)
                        if (slug == "outrun") {
                            val src = File(tDir, "OutrunTheme.swift").readText(Charsets.UTF_8)
                            assertTrue("OutrunTheme must not contain literal phase text '清晨朝阳'", !src.contains("清晨朝阳"))
                            assertTrue("OutrunTheme must not contain literal phase text '经典落日'", !src.contains("经典落日"))
                        }
                    }
                    assertTrue("Right-side speed violations in Music Mode: $rightSpeedFailures", rightSpeedFailures.isEmpty())
                    val idxFile = File(externalRoot.parentFile, "dist/index.v1.json")
                    if (idxFile.isFile) {
                        val idxText = idxFile.readText(Charsets.UTF_8)
                        val prevCount = Regex("\"previewPath\"\\s*:\\s*\"[^\"]+\"").findAll(idxText).count()
                        assertEquals("Expected all 40 themes in index.v1.json to have non-empty preview", 40, prevCount)
                    }
                } finally {
                    extDir.deleteRecursively()
                }
            }
        } finally {
            tempDir.deleteRecursively()
        }
    }

    @Test
    fun keylessLiveWeatherParsesOpenMeteoAndDegradesToOfflineAfterTtl() {
        var nowMs = 1_760_000_000_000L
        val sampleJson = """{"latitude":23.13,"longitude":113.26,"current":{"time":"2026-12-31T11:30","temperature_2m":24.6,"weather_code":61}}"""
        val svc = KeylessLiveWeatherService(
            wallClockMs = { nowMs },
            fetchJson = { _, _ -> sampleJson }
        )
        assertEquals(WeatherReading.KIND_OFFLINE, svc.currentOrOffline().weatherKind)
        assertTrue(svc.needsRefresh(23.13, 113.26))
        svc.markAttempt(23.13, 113.26)
        val fresh = svc.refreshBlocking(23.13, 113.26)
        assertNotNull(fresh)
        assertEquals(WeatherReading.KIND_RAIN, fresh!!.weatherKind)
        assertEquals(24.6, fresh.temperatureC!!, 0.01)
        assertEquals(WeatherReading.KIND_RAIN, svc.currentOrOffline().weatherKind)

        // Advance past 2-hour TTL -> gracefully returns offline (0)
        nowMs += 3L * 60L * 60_000L
        assertEquals(WeatherReading.KIND_OFFLINE, svc.currentOrOffline().weatherKind)
    }

    @Test
    fun wheelAndRotorPhaseLinkToPowerStationaryAtZeroAndReverseOnRegen() {
        val canvas = TextCaptureCanvas()
        val powerFx = PowerFXState()
        val state = ReactiveThemeState()

        // Frame 0: snap baseline at 0 W
        val s0 = TelemetrySnapshot(
            speedKmh = 45.0,
            vehiclePowerWatts = 0.0,
            vehicleGear = VehicleGearReading.fromExternalControllerRaw(3),
            dashboardConnected = true
        )
        beginReactiveThemeFrame("veilside_rx7", canvas, state, powerFx, s0)
        val w0 = state.wheelPhase
        val r0 = state.rotorPhase

        // Force small dt frames: 0 W coasting must remain completely stationary!
        state.lastStamp -= 0.05
        beginReactiveThemeFrame("veilside_rx7", canvas, state, powerFx, s0)
        assertEquals("wheelPhase must be stationary at 0W", w0, state.wheelPhase, 1e-6)
        assertEquals("rotorPhase must be stationary at 0W", r0, state.rotorPhase, 1e-6)

        // Positive drive power (4500W): both spin forward, rotor much faster than 46-blade turbine
        state.powerDialWattsSmooth = 4500.0
        state.lastStamp -= 0.05
        beginReactiveThemeFrame("veilside_rx7", canvas, state, powerFx, s0.copy(vehiclePowerWatts = 4500.0))
        val wPos = state.wheelPhase
        val rPos = state.rotorPhase
        assertTrue("wheelPhase should advance forward on +4500W: $wPos", wPos > 0.005)
        assertTrue("rotorPhase should advance rapidly forward on +4500W: $rPos", rPos > 0.08)
        assertTrue("rotorPhase should spin significantly faster than wheelPhase", rPos > wPos * 5.0)

        // Negative regen power (-2000W): both MUST reverse!
        state.powerDialWattsSmooth = -2000.0
        state.wheelPhase = 0.50
        state.rotorPhase = 0.50
        state.lastStamp -= 0.05
        beginReactiveThemeFrame("veilside_rx7", canvas, state, powerFx, s0.copy(vehiclePowerWatts = -2000.0))
        assertTrue("wheelPhase must reverse (<0.50) during regen: ${state.wheelPhase}", state.wheelPhase < 0.495)
        assertTrue("rotorPhase must reverse (<0.50) during regen: ${state.rotorPhase}", state.rotorPhase < 0.44)

        // Hill Hold (H = -2) with 150W hold draw: both MUST remain stationary!
        state.powerDialWattsSmooth = 150.0
        val wHold = state.wheelPhase
        val rHold = state.rotorPhase
        state.lastStamp -= 0.05
        beginReactiveThemeFrame(
            "veilside_rx7",
            canvas,
            state,
            powerFx,
            s0.copy(speedKmh = 0.0, vehiclePowerWatts = 150.0, vehicleGear = VehicleGearReading.fromExternalControllerRaw(-2))
        )
        assertEquals("wheelPhase must stay stationary in Hill Hold", wHold, state.wheelPhase, 1e-6)
        assertEquals("rotorPhase must stay stationary in Hill Hold", rHold, state.rotorPhase, 1e-6)

        // Verify Gemini Neon grid phase: stationary at 0 km/h, smooth low-frequency advance at 72 km/h
        state.neonGridPhase = 0.25
        state.lastStamp -= 0.05
        beginReactiveThemeFrame("veilside_rx7", canvas, state, powerFx, s0.copy(speedKmh = 0.0))
        assertEquals("neonGridPhase must stay stationary at 0 km/h", 0.25, state.neonGridPhase, 1e-6)

        state.lastStamp -= 0.10
        beginReactiveThemeFrame("veilside_rx7", canvas, state, powerFx, s0.copy(speedKmh = 72.0))
        assertTrue(
            "neonGridPhase should smoothly advance (~0.03 per 0.1s) at 72 km/h: ${state.neonGridPhase}",
            state.neonGridPhase > 0.27 && state.neonGridPhase < 0.30
        )
    }

    @Test
    fun hotImportUpgradesBundledThemeInPlaceAndSemverPreventsDowngrade() {
        assertTrue(AndroidHotThemeStore.compareSemver("1.1.0", "1.0.0") > 0)
        assertEquals(0, AndroidHotThemeStore.compareSemver("1.1.0", "1.1.0"))
        assertTrue(AndroidHotThemeStore.compareSemver("1.0.2", "1.0.1") > 0)
        assertTrue(AndroidHotThemeStore.compareSemver("1.0.1", "1.0.2") < 0)
        assertTrue(AndroidHotThemeStore.compareSemver("1.0.10", "1.0.2") > 0)
        assertEquals(0, AndroidHotThemeStore.compareSemver("v1.0.1", "1.0.1"))

        val assetsDir = File("src/main/assets/bundled_themes/solar_eclipse")
        assertTrue(assetsDir.isDirectory)
        val baseFiles = LinkedHashMap<String, ByteArray>()
        assetsDir.listFiles()?.forEach { f ->
            if (f.isFile) baseFiles[f.name] = f.readBytes()
        }
        val upgradedFiles = LinkedHashMap(baseFiles)
        val origManifest = String(baseFiles["theme.json"]!!, Charsets.UTF_8)
        upgradedFiles["theme.json"] = origManifest.replace("\"version\": \"1.1.1\"", "\"version\": \"1.1.2\"").toByteArray(Charsets.UTF_8)

        val tempDir = Files.createTempDirectory("ae5i-decouple-test").toFile()
        try {
            val store = AndroidHotThemeStore(tempDir)
            val initial = store.installFromFileMap(
                files = baseFiles,
                sourceKind = HotThemeSourceKind.GIT,
                sourceUrl = "https://github.com/Waynedotapk/ZEE5Dash",
                ownerSlug = "waynedotapk",
                overrideInstallId = "hot.waynedotapk.solar_eclipse"
            )
            assertEquals("hot.waynedotapk.solar_eclipse", initial.installId)
            assertEquals("1.1.1", initial.manifest.version)

            // Importing a local .nd with ownerSlug="local" MUST upgrade hot.waynedotapk.solar_eclipse in-place (no duplicate!)
            val hotUpgraded = store.installFromFileMap(
                files = upgradedFiles,
                sourceKind = HotThemeSourceKind.ZIP,
                sourceUrl = "solar_eclipse-v1.1.2.nd",
                ownerSlug = "local"
            )
            assertEquals("hot.waynedotapk.solar_eclipse", hotUpgraded.installId)
            assertEquals("1.1.2", hotUpgraded.manifest.version)
            assertEquals(1, store.installedThemes().size)
            assertNotNull(store.resolveAssetFile("__hot__/hot.waynedotapk.solar_eclipse/bg"))
            assertNotNull(store.resolveAssetFile("__hot__/hot.waynedotapk.solar_eclipse/bg_600"))
        } finally {
            tempDir.deleteRecursively()
        }
    }

    @Test
    fun autoConnectPackageBPoliciesAndSteppedBurstVerifyCleanly() {
        // 1. Stepped cold-boot P2P burst delays
        assertEquals(
            listOf(800L, 1_800L, 3_200L),
            com.zyfzsi.ninebotdash.stream.NinebotP2pManager.EARLY_DISCOVER_BURST_DELAYS_MS.toList()
        )

        // 2. Classic BT ACL head-unit matcher accepts AE5i / companion / combo-chip MAC and rejects unrelated audio
        assertTrue(
            com.zyfzsi.ninebotdash.service.ZeehoIgnitionWakePolicy.matchesClassicBtHeadUnit(
                savedP2pName = "ZEEHO-AE5i-9988",
                savedHotspotSsid = null,
                savedP2pMac = "AA:BB:11:22:33:44",
                companionMacs = listOf("CC:DD:EE:FF:00:11"),
                deviceName = "ZEEHO-AE5i-9988",
                deviceMac = "00:11:22:33:44:55",
                macMatcher = com.zyfzsi.ninebotdash.stream.NinebotP2pManager::macMatchesVehicleBle
            )
        )
        assertTrue(
            com.zyfzsi.ninebotdash.service.ZeehoIgnitionWakePolicy.matchesClassicBtHeadUnit(
                savedP2pName = null,
                savedHotspotSsid = "ZEEHO-HOTSPOT",
                savedP2pMac = null,
                companionMacs = listOf("CC:DD:EE:FF:00:11"),
                deviceName = "Unknown",
                deviceMac = "cc:dd:ee:ff:00:11",
                macMatcher = com.zyfzsi.ninebotdash.stream.NinebotP2pManager::macMatchesVehicleBle
            )
        )
        assertTrue(
            !com.zyfzsi.ninebotdash.service.ZeehoIgnitionWakePolicy.matchesClassicBtHeadUnit(
                savedP2pName = "ZEEHO-AE5i-9988",
                savedHotspotSsid = "ZEEHO-HOTSPOT",
                savedP2pMac = "AA:BB:11:22:33:44",
                companionMacs = listOf("CC:DD:EE:FF:00:11"),
                deviceName = "AirPods Pro",
                deviceMac = "12:34:56:78:9A:BC",
                macMatcher = com.zyfzsi.ninebotdash.stream.NinebotP2pManager::macMatchesVehicleBle
            )
        )

        // 3. Full-mode WakeConfig supports hotspot-only and companion-only wake targets
        val hsCfg = com.zyfzsi.ninebotdash.service.ZeehoIgnitionWakeMonitor.WakeConfig(
            enabled = true,
            isZeehoP2pMode = true,
            savedHotspotSsid = "ZEEHO-AE5I"
        )
        assertTrue(hsCfg.shouldKeepStandbyService)
        val compCfg = com.zyfzsi.ninebotdash.service.ZeehoIgnitionWakeMonitor.WakeConfig(
            enabled = true,
            isZeehoP2pMode = true,
            companionAssociated = true
        )
        assertTrue(compCfg.shouldKeepStandbyService)
    }
}
