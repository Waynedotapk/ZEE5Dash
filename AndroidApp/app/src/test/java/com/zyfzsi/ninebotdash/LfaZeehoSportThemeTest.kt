// Copyright (c) 2026 ZEE5Dash Contributors (derived from zyfzsi/NinebotDash, GPL-3.0-only)
// SPDX-License-Identifier: GPL-3.0-only

package com.zyfzsi.ninebotdash

import com.zyfzsi.ninebotdash.core.battery.BatterySourceKind
import com.zyfzsi.ninebotdash.core.hottheme.HotThemePackageParser
import com.zyfzsi.ninebotdash.core.telemetry.MediaReading
import com.zyfzsi.ninebotdash.core.telemetry.TelemetrySnapshot
import com.zyfzsi.ninebotdash.core.telemetry.TelemetrySource
import com.zyfzsi.ninebotdash.core.telemetry.VehicleGearReading
import com.zyfzsi.ninebotdash.core.telemetry.ZeehoPowertrainAlert
import com.zyfzsi.ninebotdash.renderer.*
import com.zyfzsi.ninebotdash.renderer.generated.PowerFXState
import com.zyfzsi.ninebotdash.renderer.generated.ReactiveThemeState
import com.zyfzsi.ninebotdash.renderer.hottheme.FluxCompiler
import com.zyfzsi.ninebotdash.renderer.hottheme.FluxRuntime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

private class CapturingTestCanvas(
    override val screen: DashScreenProfile = DashScreenProfile.ZEEHO_SIX_TWO_INCH,
    override val hasCustomWallpaper: Boolean = false
) : DashCanvas {
    val texts = ArrayList<String>()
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
    ) {}
    override fun drawCustomWallpaper(rect: DashRect) {}
}

class LfaZeehoSportThemeTest {

    private fun locateBundledThemeDir(): File {
        var dir = File(System.getProperty("user.dir") ?: ".")
        repeat(5) {
            val direct = File(dir, "src/main/assets/bundled_themes/lfa_zeeho_sport")
            if (direct.isDirectory) return direct
            val nested = File(dir, "app/src/main/assets/bundled_themes/lfa_zeeho_sport")
            if (nested.isDirectory) return nested
            dir = dir.parentFile ?: return direct
        }
        error("Could not locate bundled_themes/lfa_zeeho_sport from ${System.getProperty("user.dir")}")
    }

    @Test
    fun lfaZeehoSportCompilesAndRendersAllThreeGearsAndAlertOverlay() {
        val dir = locateBundledThemeDir()
        val files = dir.listFiles().orEmpty()
            .filter { it.isFile }
            .associate { it.name to it.readBytes() }
        val pkg = HotThemePackageParser.parse(files)
        val manifest = pkg.manifest
        assertEquals("lfa_zeeho_sport", manifest.id)
        assertEquals("Zeeho Gear", manifest.name)
        assertTrue(manifest.resolvedCapabilities.usesGear)

        val prog = FluxCompiler.compile(pkg.swiftSource, manifest.entry, manifest.nitroEntry)
        val inst = FluxRuntime.instantiate(prog)
        val powerFX = PowerFXState()
        val reactiveFX = ReactiveThemeState()

        val baseSnap = TelemetrySnapshot(
            speedKmh = 54.0,
            maxSpeedKmh = 68.0,
            avgSpeedKmh = 38.2,
            tripDistanceKm = 12.4,
            telemetrySource = TelemetrySource.EXTERNAL_CONTROLLER,
            vehiclePowerWatts = 2450.0,
            peakPowerWatts = 5200.0,
            vehicleBatteryPercent = 82,
            vehicleBatteryVoltage = 73.8,
            batterySourceKind = BatterySourceKind.SMART_BMS,
            batteryNominalVoltage = 72,
            vehicleRangeKm = 68.0,
            timestampMs = 1_730_000_000_000L
        )

        // Parked at 0 km/h & 0 W: ONLY circular dial is shown; wings (BATTERY / OUTPUT) stay hidden!
        val cParked = CapturingTestCanvas()
        assertNull(
            FluxRuntime.renderTheme(
                inst, manifest.id, cParked, PowerFXState(), ReactiveThemeState(),
                baseSnap.copy(
                    speedKmh = 0.0,
                    vehiclePowerWatts = 0.0,
                    vehicleGear = VehicleGearReading.fromExternalControllerRaw(3),
                    timestampMs = 1_730_000_000_000L
                )
            )
        )
        assertEquals(0, cParked.saveDepth)
        assertTrue(cParked.texts.any { it == "STREET" })
        assertTrue(cParked.texts.none { it == "BATTERY" || it == "OUTPUT" })

        // Gear 1 -> quiet utility walk gear (ASSIST)
        val c1 = CapturingTestCanvas()
        assertNull(
            FluxRuntime.renderTheme(
                inst, manifest.id, c1, powerFX, reactiveFX,
                baseSnap.copy(vehicleGear = VehicleGearReading.fromExternalControllerRaw(1), timestampMs = 1_730_000_000_000L)
            )
        )
        assertEquals(0, c1.saveDepth)
        assertTrue(c1.texts.any { it == "ASSIST" })
        assertTrue(c1.texts.any { it == "KM/H" })
        assertTrue(c1.texts.any { it == "-1.5" })
        assertTrue(c1.texts.any { it.contains("RNG 68KM") })

        // Gear 2 -> ECO
        val c2 = CapturingTestCanvas()
        assertNull(
            FluxRuntime.renderTheme(
                inst, manifest.id, c2, powerFX, reactiveFX,
                baseSnap.copy(vehicleGear = VehicleGearReading.fromExternalControllerRaw(2), timestampMs = 1_730_000_000_250L)
            )
        )
        assertEquals(0, c2.saveDepth)
        assertTrue(c2.texts.any { it == "ECO" })

        // Gear 3 -> STREET
        val c3 = CapturingTestCanvas()
        assertNull(
            FluxRuntime.renderTheme(
                inst, manifest.id, c3, powerFX, reactiveFX,
                baseSnap.copy(vehicleGear = VehicleGearReading.fromExternalControllerRaw(3), timestampMs = 1_730_000_000_500L)
            )
        )
        assertEquals(0, c3.saveDepth)
        assertTrue(c3.texts.any { it == "STREET" })

        // Shift into Gear 4 -> ZEEHO SPORT cinema (Act 2 at t = 0.50s)
        val c4Anim = CapturingTestCanvas()
        assertNull(
            FluxRuntime.renderTheme(
                inst, manifest.id, c4Anim, powerFX, reactiveFX,
                baseSnap.copy(vehicleGear = VehicleGearReading.fromExternalControllerRaw(4), timestampMs = 1_730_000_001_000L)
            )
        )
        assertEquals(0, c4Anim.saveDepth)
        assertTrue(c4Anim.texts.any { it == "ZEEHO" })
        assertTrue(c4Anim.texts.any { it == "SPORT" })

        // Settled Gear 4 -> Split-Armor Circular ZEEHO SPORT + regen scale + KM/H
        val c4Settled = CapturingTestCanvas()
        assertNull(
            FluxRuntime.renderTheme(
                inst, manifest.id, c4Settled, powerFX, reactiveFX,
                baseSnap.copy(vehicleGear = VehicleGearReading.fromExternalControllerRaw(4), timestampMs = 1_730_000_002_600L)
            )
        )
        assertEquals(0, c4Settled.saveDepth)
        assertTrue(c4Settled.texts.any { it == "ZEEHO" })
        assertTrue(c4Settled.texts.any { it == "SPORT" })
        assertTrue(c4Settled.texts.any { it == "-1.5" })
        assertTrue(c4Settled.texts.any { it == "KM/H" })

        // Scheme B Music Mode while parked at 0 km/h: left music stage stays visible!
        val cMusicParked = CapturingTestCanvas()
        assertNull(
            FluxRuntime.renderTheme(
                inst, manifest.id, cMusicParked, PowerFXState(), ReactiveThemeState(),
                baseSnap.copy(
                    speedKmh = 0.0,
                    vehiclePowerWatts = 0.0,
                    vehicleGear = VehicleGearReading.fromExternalControllerRaw(3),
                    media = MediaReading(
                        isPlaying = true,
                        title = "风吹过空旷的公路尽头",
                        artist = "ZEEHO Original",
                        album = "Night Run",
                        progress = 0.5,
                        durationSec = 214.0,
                        hasAlbumArt = true,
                        artToken = 1
                    ),
                    timestampMs = 1_730_000_003_000L
                )
            )
        )
        assertEquals(0, cMusicParked.saveDepth)
        assertTrue(cMusicParked.texts.any { it == "NOW PLAYING" })
        assertTrue(cMusicParked.texts.any { it.contains("风吹过") })

        // Powertrain redline overlay draws zero ops when null and draws warning pill when active
        val cSilent = CapturingTestCanvas()
        drawPowertrainAlertOverlay(cSilent, null, 1_730_000_002_000L)
        assertTrue(cSilent.texts.isEmpty())

        val cAlert = CapturingTestCanvas()
        drawPowertrainAlertOverlay(cAlert, ZeehoPowertrainAlert("控温 94°C · 压差 115mV", isCritical = true), 1_730_000_002_000L)
        assertEquals(0, cAlert.saveDepth)
        assertTrue(cAlert.texts.any { it.contains("控温 94°C") })
    }
}
