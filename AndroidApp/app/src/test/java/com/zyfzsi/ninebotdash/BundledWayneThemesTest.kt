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

    private class TextCaptureCanvas : DashCanvas {
        override val screen: DashScreenProfile = DashScreenProfile.FIVE_INCH
        override val hasCustomWallpaper: Boolean = false
        val texts = ArrayList<String>()
        val textPositions = ArrayList<Pair<String, Double>>()
        override fun save() {}
        override fun restore() {}
        override fun translate(dx: Double, dy: Double) {}
        override fun scale(sx: Double, sy: Double) {}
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
            texts.add(text)
            textPositions.add(text to x)
        }
        override fun drawGradientText(
            text: String, x: Double, y: Double, size: Double, colors: List<DashColor>, glowColor: DashColor,
            skew: Double, align: DashTextAlign, kern: Double, horizontal: Boolean
        ) {
            texts.add(text)
            textPositions.add(text to x)
        }
        override fun drawImage(
            name: String, cx: Double, cy: Double, width: Double, height: Double,
            anchorX: Double, anchorY: Double, rotationDeg: Double, scaleX: Double, scaleY: Double,
            alpha: Double, additive: Boolean
        ) {}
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
            assertEquals(39, store.installedThemes().size)

            // Verify all speed-scale dial themes dynamically reflect App maxScaleKmh (60 & 120 km/h)
            val dialSlugs = listOf(
                "solar_eclipse",
                "gt", "mini", "muscle", "rallye", "rocket", "walnut",
                "night_rotor", "axiom", "monolith", "ronin", "spectra", "vanta", "tide",
                "gulf_gt40", "martini_917", "alitalia_stratos", "veilside_rx7", "bayside_r34", "rally_555"
            )
            for (slug in dialSlugs) {
                val installId = "hot.waynedotapk.$slug"
                val exec = store.executable(installId)!!
                val c120 = TextCaptureCanvas()
                val snap120 = TelemetrySnapshot(
                    speedKmh = 64.0,
                    maxScaleKmh = 120.0,
                    vehicleGear = VehicleGearReading.fromExternalControllerRaw(3),
                    dashboardConnected = true
                )
                assertNull("$slug [120] fault", FluxRuntime.renderTheme(exec, installId, c120, PowerFXState(), ReactiveThemeState(), snap120))
                assertTrue(
                    "$slug [maxScale=120] expected '120' on dial: ${c120.texts}",
                    c120.texts.any { it.contains("120") }
                )

                val c60 = TextCaptureCanvas()
                val snap60 = snap120.copy(speedKmh = 35.0, maxScaleKmh = 60.0)
                assertNull("$slug [60] fault", FluxRuntime.renderTheme(exec, installId, c60, PowerFXState(), ReactiveThemeState(), snap60))
                assertTrue(
                    "$slug [maxScale=60] expected '60' on dial: ${c60.texts}",
                    c60.texts.any { it == "60" || it == "60 km/h" }
                )
                assertTrue(
                    "$slug [maxScale=60] must not draw '120' on dial: ${c60.texts}",
                    c60.texts.none { it == "120" || it == "120 km/h" }
                )
            }

            // Smoke test all motorsport/livery + Wayne feat. Gemini Neon flagship + weather themes in Music, Sport, Regen, and Nitro modes
            val newSlugs = listOf(
                "solar_eclipse",
                "outrun", "noir", "telemetry", "nocturne", "ferro",
                "aero_weather", "material_weather", "tide", "topo",
                "gulf_gt40", "martini_917", "jps_lotus72", "alitalia_stratos",
                "marlboro_mp4", "veilside_rx7", "bayside_r34", "rally_555"
            )
            val flagshipCollabSlugs = setOf(
                "solar_eclipse",
                "outrun", "noir", "telemetry", "nocturne", "ferro",
                "aero_weather", "material_weather", "topo"
            )
            val forbiddenPhaseLabels = listOf("清晨朝阳", "午后晴空", "经典落日", "深夜霓虹月", "落日余晖")
            val weatherSlugs = setOf("solar_eclipse", "aero_weather", "material_weather")
            for (slug in newSlugs) {
                val installId = "hot.waynedotapk.$slug"
                val exec = store.executable(installId)!!
                val musicSnap = TelemetrySnapshot(
                    speedKmh = 68.0,
                    maxScaleKmh = 100.0,
                    vehiclePowerWatts = -1800.0,
                    vehicleBatteryPercent = 78,
                    vehicleBatteryVoltage = 78.4,
                    vehicleRangeKm = 184.0,
                    vehicleGear = VehicleGearReading.fromExternalControllerRaw(4),
                    weather = WeatherReading(conditionText = "阵雨", temperatureC = 21.0, weatherKind = WeatherReading.KIND_RAIN),
                    media = MediaReading(
                        isPlaying = true,
                        title = "Tokyo Drift",
                        artist = "Teriyaki Boyz",
                        album = "Tokyo Drift",
                        progress = 0.55,
                        durationSec = 250.0,
                        hasAlbumArt = false
                    ),
                    nitro = NitroReading(isEnabled = true, isActive = true, intensity = 1.0),
                    dashboardConnected = true
                )
                val cMus = TextCaptureCanvas()
                val rxState = ReactiveThemeState().apply {
                    mediaMix = 1.0
                    gearShiftElapsedSec = 0.45
                    nitroMix = 1.0
                    rotorPhase = 0.35
                }
                val pFx = PowerFXState()
                val err = FluxRuntime.renderTheme(exec, installId, cMus, pFx, rxState, musicSnap)
                assertNull("$slug [music+sport+regen] fault: ${err?.message}", err)
                if (slug in flagshipCollabSlugs) {
                    assertTrue(
                        "$slug expected 'Wayne feat. Gemini Neon' header: ${cMus.texts}",
                        cMus.texts.any { it == "Wayne feat. Gemini Neon" }
                    )
                }
                for (badLbl in forbiddenPhaseLabels) {
                    assertTrue(
                        "$slug must NOT draw literal time-phase label '$badLbl': ${cMus.texts}",
                        cMus.texts.none { it.contains(badLbl) }
                    )
                }
                if (slug in weatherSlugs) {
                    // Verify right-anchored speed in music mode and all 6 weather states (0=offline..5=storm)
                    val speedPos = cMus.textPositions.firstOrNull { it.first == "68" }
                    assertNotNull("$slug must draw speed '68' in music mode", speedPos)
                    assertTrue("$slug speed '68' must be anchored on the RIGHT (x > 512): ${speedPos!!.second}", speedPos.second > 512.0)
                    for (wk in 0..5) {
                        val cW = TextCaptureCanvas()
                        val wSnap = musicSnap.copy(
                            weather = if (wk == 0) WeatherReading() else WeatherReading(conditionText = "天气$wk", temperatureC = 22.0, weatherKind = wk)
                        )
                        assertNull("$slug [weatherKind=$wk] fault", FluxRuntime.renderTheme(exec, installId, cW, PowerFXState(), ReactiveThemeState(), wSnap))
                    }
                }

                val nitroFx = NitroOverlayFXState().apply {
                    activeMix = 1.0
                    effectTime = 0.65
                }
                val nitroCtx = makeNitroEffectContext(cMus, nitroFx, pFx, rxState, musicSnap, false)
                val nitroErr = FluxRuntime.renderNitro(exec, installId, cMus, nitroCtx)
                assertNull("$slug [nitro] fault: ${nitroErr?.message}", nitroErr)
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
        upgradedFiles["theme.json"] = origManifest.replace("\"version\": \"1.0.1\"", "\"version\": \"1.0.2\"").toByteArray(Charsets.UTF_8)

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
            assertEquals("1.0.1", initial.manifest.version)

            // Importing a local .nd with ownerSlug="local" MUST upgrade hot.waynedotapk.solar_eclipse in-place (no duplicate!)
            val hotUpgraded = store.installFromFileMap(
                files = upgradedFiles,
                sourceKind = HotThemeSourceKind.ZIP,
                sourceUrl = "solar_eclipse-v1.0.2.nd",
                ownerSlug = "local"
            )
            assertEquals("hot.waynedotapk.solar_eclipse", hotUpgraded.installId)
            assertEquals("1.0.2", hotUpgraded.manifest.version)
            assertEquals(1, store.installedThemes().size)
            assertNotNull(store.resolveAssetFile("__hot__/hot.waynedotapk.solar_eclipse/bg"))
            assertNotNull(store.resolveAssetFile("__hot__/hot.waynedotapk.solar_eclipse/bg_cyan"))
        } finally {
            tempDir.deleteRecursively()
        }
    }
}
