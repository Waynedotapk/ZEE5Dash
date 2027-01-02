// Copyright (c) 2026 ZEE5Dash Contributors (derived from zyfzsi/NinebotDash, GPL-3.0-only)
// SPDX-License-Identifier: GPL-3.0-only

package com.zyfzsi.ninebotdash

import com.zyfzsi.ninebotdash.core.battery.BatterySourceKind
import com.zyfzsi.ninebotdash.core.hottheme.HotThemePackageParser
import com.zyfzsi.ninebotdash.core.telemetry.MediaReading
import com.zyfzsi.ninebotdash.core.telemetry.NitroReading
import com.zyfzsi.ninebotdash.core.telemetry.TelemetrySnapshot
import com.zyfzsi.ninebotdash.core.telemetry.TelemetrySource
import com.zyfzsi.ninebotdash.core.telemetry.VehicleGearReading
import com.zyfzsi.ninebotdash.renderer.*
import com.zyfzsi.ninebotdash.renderer.generated.NitroOverlayFXState
import com.zyfzsi.ninebotdash.renderer.generated.PowerFXState
import com.zyfzsi.ninebotdash.renderer.generated.ReactiveThemeState
import com.zyfzsi.ninebotdash.renderer.generated.makeNitroEffectContext
import com.zyfzsi.ninebotdash.renderer.generated.stepNitroOverlayFX
import com.zyfzsi.ninebotdash.renderer.hottheme.FluxCompiler
import com.zyfzsi.ninebotdash.renderer.hottheme.FluxRuntime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

private class LyricTestCanvas(
    override val screen: DashScreenProfile = DashScreenProfile.ZEEHO_SIX_TWO_INCH,
    override val hasCustomWallpaper: Boolean = false
) : DashCanvas {
    val texts = ArrayList<String>()
    val images = ArrayList<String>()
    var saveDepth = 0
    override fun save() { saveDepth++ }
    override fun restore() { saveDepth-- }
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
    }
    override fun drawGradientText(
        text: String, x: Double, y: Double, size: Double, colors: List<DashColor>, glowColor: DashColor,
        skew: Double, align: DashTextAlign, kern: Double, horizontal: Boolean
    ) {
        texts.add(text)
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

class ZeehoLyricThemeTest {

    private fun locateBundledThemeDir(): File? {
        var dir = File(System.getProperty("user.dir") ?: ".")
        repeat(6) {
            val direct = File(dir, "src/main/assets/bundled_themes/zeeho_lyric")
            if (direct.isDirectory) return direct
            val nested = File(dir, "app/src/main/assets/bundled_themes/zeeho_lyric")
            if (nested.isDirectory) return nested
            val external = File(dir, "zee5dash-themes/themes/zeeho_lyric")
            if (external.isDirectory) return external
            dir = dir.parentFile ?: return null
        }
        return null
    }

    @Test
    fun zeehoLyricCompilesAndRendersAllFourGearsLyricsFallbackAndNitro() {
        val dir = locateBundledThemeDir()
        org.junit.Assume.assumeNotNull("zeeho_lyric decoupled to ZEE5Dash-Themes", dir)
        val files = dir!!.listFiles().orEmpty().filter { it.isFile }.associate { it.name to it.readBytes() }
        val pkg = HotThemePackageParser.parse(files)
        val manifest = pkg.manifest
        assertEquals("zeeho_lyric", manifest.id)
        assertEquals("Zeeho Lyric", manifest.name)
        assertTrue("Expected 2.x version", manifest.version.startsWith("2."))
        assertTrue(manifest.resolvedCapabilities.usesGear)
        assertTrue(manifest.resolvedCapabilities.hasCustomNitroEffect)

        val prog = FluxCompiler.compile(pkg.swiftSource, manifest.entry, manifest.nitroEntry)
        val inst = FluxRuntime.instantiate(prog)
        val powerFX = PowerFXState()
        val reactiveFX = ReactiveThemeState()

        val media = MediaReading(
            isPlaying = true,
            title = "风吹过空旷的公路尽头",
            artist = "ZEEHO Original",
            album = "Night Run",
            progress = 0.45,
            durationSec = 214.0,
            hasAlbumArt = true,
            artToken = 1
        )
        val baseSnap = TelemetrySnapshot(
            speedKmh = 56.0,
            telemetrySource = TelemetrySource.EXTERNAL_CONTROLLER,
            vehiclePowerWatts = 2800.0,
            vehicleBatteryPercent = 82,
            vehicleBatteryVoltage = 73.9,
            batterySourceKind = BatterySourceKind.SMART_BMS,
            batteryNominalVoltage = 72,
            vehicleRangeKm = 68.0,
            timestampMs = 1_730_000_000_000L,
            media = media
        )

        // Gear 1 quiet walk gear (ASSIST) + Left album art/song info + Right lyrics
        val c1 = LyricTestCanvas()
        assertNull(FluxRuntime.renderTheme(inst, manifest.id, c1, powerFX, reactiveFX, baseSnap.copy(vehicleGear = VehicleGearReading.fromExternalControllerRaw(1))))
        assertEquals(0, c1.saveDepth)
        assertTrue(c1.texts.any { it == "ASSIST" })
        assertTrue(c1.texts.any { it == "56" })
        assertTrue(c1.texts.any { it == "KM/H" })
        assertTrue(c1.texts.any { it.contains("Night Run") })
        assertTrue(c1.texts.any { it.contains("ZEEHO Original") })
        assertTrue(c1.texts.any { it.contains("风吹过") })
        assertTrue(c1.images.contains("__media_album_art"))

        // Gear 2 ECO
        val c2 = LyricTestCanvas()
        assertNull(FluxRuntime.renderTheme(inst, manifest.id, c2, powerFX, reactiveFX, baseSnap.copy(vehicleGear = VehicleGearReading.fromExternalControllerRaw(2), timestampMs = 1_730_000_000_250L)))
        assertEquals(0, c2.saveDepth)
        assertTrue(c2.texts.any { it == "ECO" })

        // Gear 3 STREET (per-char sweep)
        val c3 = LyricTestCanvas()
        assertNull(FluxRuntime.renderTheme(inst, manifest.id, c3, powerFX, reactiveFX, baseSnap.copy(vehicleGear = VehicleGearReading.fromExternalControllerRaw(3), timestampMs = 1_730_000_000_500L)))
        assertEquals(0, c3.saveDepth)
        assertTrue(c3.texts.any { it == "STREET" })

        // Gear 4 ZEEHO SPORT + new lyric triggers depth recede for previous line
        val c4 = LyricTestCanvas()
        assertNull(
            FluxRuntime.renderTheme(
                inst, manifest.id, c4, powerFX, reactiveFX,
                baseSnap.copy(
                    vehicleGear = VehicleGearReading.fromExternalControllerRaw(4),
                    media = media.copy(title = "今晚只想把油门拧到底"),
                    timestampMs = 1_730_000_001_000L
                )
            )
        )
        assertEquals(0, c4.saveDepth)
        assertTrue(c4.texts.any { it == "ZEEHO SPORT" })
        assertTrue(c4.texts.any { it == "-1.5" })

        // No-music fallback: centered speed without lyrics
        val cNoMusic = LyricTestCanvas()
        assertNull(
            FluxRuntime.renderTheme(
                inst, manifest.id, cNoMusic, PowerFXState(), ReactiveThemeState(),
                baseSnap.copy(
                    vehicleGear = VehicleGearReading.fromExternalControllerRaw(3),
                    media = MediaReading()
                )
            )
        )
        assertEquals(0, cNoMusic.saveDepth)
        assertTrue(cNoMusic.texts.any { it == "KM/H" })
        assertTrue(cNoMusic.images.isEmpty())

        // Custom Non-Pillar Nitro
        val nitroFX = NitroOverlayFXState()
        val nitroSnap = baseSnap.copy(
            nitro = NitroReading(isEnabled = true, hasTank = true, isOpen = true, isActive = true, levelPercent = 80.0, intensity = 1.0)
        )
        stepNitroOverlayFX(nitroFX, nitroSnap, manifest.id)
        val cNitro = LyricTestCanvas()
        val nCtx = makeNitroEffectContext(cNitro, nitroFX, powerFX, reactiveFX, nitroSnap, false)
        assertNull(FluxRuntime.renderNitro(inst, manifest.id, cNitro, nCtx))
        assertEquals(0, cNitro.saveDepth)
    }

    @Test
    fun mediaLyricArbiterPreventsStaleMetadataFromOverwritingLiveTickerOrBroadcast() {
        val arbiter = com.zyfzsi.ninebotdash.service.MediaLyricArbiter()
        // Initial line 1 from MediaSession metadata
        assertTrue(arbiter.onMetadata("第一句歌词", "", "周杰伦", "夜曲", 214_000L, "MediaSessionBind"))
        assertEquals("第一句歌词", arbiter.displayedTitle)

        // Line 2 arrives via ColorOS / Flyme Notification.tickerText
        assertTrue(arbiter.onNotificationTicker("第二句歌词来了"))
        assertEquals("第二句歌词来了", arbiter.displayedTitle)

        // Polling the same frozen MediaMetadata line 1 MUST NOT overwrite line 2!
        assertEquals(false, arbiter.onMetadata("第一句歌词", "", "周杰伦", "夜曲", 214_000L, "MediaSessionPoll"))
        assertEquals("第二句歌词来了", arbiter.displayedTitle)

        // Line 3 arrives via car Bluetooth broadcast
        assertTrue(arbiter.onMusicBroadcast("第三句歌词继续"))
        assertEquals("第三句歌词继续", arbiter.displayedTitle)

        // Track changes -> clears stale ticker/broadcast and displays new song's title/line 1
        assertTrue(arbiter.onMetadata("新歌第一句", "", "林俊杰", "江南", 268_000L, "MediaSessionPoll"))
        assertEquals("新歌第一句", arbiter.displayedTitle)
    }

    @Test
    fun lfaMetalV2CompilesAndRendersPerGearMetalsSportCinemaLyricsAndNitro() {
        var dir = File(System.getProperty("user.dir") ?: ".")
        var themeDir: File? = null
        repeat(5) {
            val d1 = File(dir, "src/main/assets/bundled_themes/lfa_cluster")
            val d2 = File(dir, "app/src/main/assets/bundled_themes/lfa_cluster")
            if (d1.isDirectory) themeDir = d1
            else if (d2.isDirectory) themeDir = d2
            dir = dir.parentFile ?: dir
        }
        val files = themeDir!!.listFiles().orEmpty().filter { it.isFile }.associate { it.name to it.readBytes() }
        val pkg = HotThemePackageParser.parse(files)
        assertEquals("lfa_cluster", pkg.manifest.id)
        assertTrue(pkg.manifest.resolvedCapabilities.usesGear)
        assertTrue(pkg.manifest.resolvedCapabilities.hasCustomNitroEffect)

        val prog = FluxCompiler.compile(pkg.swiftSource, pkg.manifest.entry, pkg.manifest.nitroEntry)
        val inst = FluxRuntime.instantiate(prog)
        val powerFX = PowerFXState()
        val reactiveFX = ReactiveThemeState()
        val snap = TelemetrySnapshot(
            speedKmh = 52.0,
            telemetrySource = TelemetrySource.EXTERNAL_CONTROLLER,
            vehiclePowerWatts = 2400.0,
            vehicleBatteryPercent = 82,
            vehicleBatteryVoltage = 73.9,
            batterySourceKind = BatterySourceKind.SMART_BMS,
            batteryNominalVoltage = 72,
            vehicleRangeKm = 68.0,
            timestampMs = 1_730_000_000_000L,
            media = MediaReading(
                isPlaying = true,
                title = "风吹过空旷的公路尽头",
                artist = "ZEEHO Original",
                album = "Night Run",
                progress = 0.45,
                durationSec = 214.0,
                hasAlbumArt = true,
                artToken = 1
            )
        )

        // ECO -> STREET -> SPORT cinema -> Settled SPORT + Music + Nitro
        val cEco = LyricTestCanvas()
        assertNull(FluxRuntime.renderTheme(inst, pkg.manifest.id, cEco, powerFX, reactiveFX, snap.copy(vehicleGear = VehicleGearReading.fromExternalControllerRaw(2))))
        assertEquals(0, cEco.saveDepth)
        assertTrue(cEco.texts.any { it == "ECO" })
        assertTrue(cEco.texts.any { it == "NOW PLAYING" })
        assertTrue(cEco.images.contains("__media_album_art"))

        val cStreet = LyricTestCanvas()
        assertNull(FluxRuntime.renderTheme(inst, pkg.manifest.id, cStreet, powerFX, reactiveFX, snap.copy(vehicleGear = VehicleGearReading.fromExternalControllerRaw(3), timestampMs = 1_730_000_000_400L)))
        assertEquals(0, cStreet.saveDepth)
        assertTrue(cStreet.texts.any { it == "STREET" })

        val cSportCinema = LyricTestCanvas()
        assertNull(FluxRuntime.renderTheme(inst, pkg.manifest.id, cSportCinema, powerFX, reactiveFX, snap.copy(vehicleGear = VehicleGearReading.fromExternalControllerRaw(4), timestampMs = 1_730_000_000_900L)))
        assertEquals(0, cSportCinema.saveDepth)
        assertTrue(cSportCinema.texts.any { it == "ZEEHO" })
        assertTrue(cSportCinema.texts.any { it == "SPORT" })

        // R gear (Reverse -1) & H gear (Hill Hold 0)
        val cRev = LyricTestCanvas()
        assertNull(FluxRuntime.renderTheme(inst, pkg.manifest.id, cRev, powerFX, reactiveFX, snap.copy(speedKmh = 4.0, vehicleGear = VehicleGearReading.fromExternalControllerRaw(-1), timestampMs = 1_730_000_001_400L)))
        assertEquals(0, cRev.saveDepth)
        assertTrue(cRev.texts.any { it == "R · REVERSE" })
        assertTrue(cRev.texts.any { it == "REVERSE · R" })

        val cHold = LyricTestCanvas()
        assertNull(FluxRuntime.renderTheme(inst, pkg.manifest.id, cHold, powerFX, reactiveFX, snap.copy(speedKmh = 0.0, vehicleGear = VehicleGearReading.fromExternalControllerRaw(0), timestampMs = 1_730_000_001_800L)))
        assertEquals(0, cHold.saveDepth)
        assertTrue(cHold.texts.any { it == "H · HOLD" })
        assertTrue(cHold.texts.any { it == "HILL HOLD" })
        assertTrue(cHold.texts.any { it == "LOCKED" })

        val nitroFX = NitroOverlayFXState()
        val nSnap = snap.copy(nitro = NitroReading(isEnabled = true, hasTank = true, isOpen = true, isActive = true, levelPercent = 82.0, intensity = 1.0))
        stepNitroOverlayFX(nitroFX, nSnap, pkg.manifest.id)
        val cNitro = LyricTestCanvas()
        assertNull(FluxRuntime.renderNitro(inst, pkg.manifest.id, cNitro, makeNitroEffectContext(cNitro, nitroFX, powerFX, reactiveFX, nSnap, false)))
        assertEquals(0, cNitro.saveDepth)
        assertTrue(cNitro.texts.any { it == "NITRO" })
    }
}
