// Copyright (c) 2026 AE5iDash Contributors (derived from zyfzsi/NinebotDash, GPL-3.0-only)
// Created on 2026-12-24 for AE5iDash (unofficial ZEEHO AE5i derivative, GPL-3.0-only).
// SPDX-License-Identifier: GPL-3.0-only

package com.zyfzsi.ninebotdash

import com.zyfzsi.ninebotdash.core.hottheme.HotThemePackageParser
import com.zyfzsi.ninebotdash.core.hottheme.HotThemeSourceKind
import com.zyfzsi.ninebotdash.core.telemetry.TelemetrySnapshot
import com.zyfzsi.ninebotdash.core.telemetry.VehicleGearReading
import com.zyfzsi.ninebotdash.renderer.*
import com.zyfzsi.ninebotdash.renderer.generated.PowerFXState
import com.zyfzsi.ninebotdash.renderer.generated.ReactiveThemeState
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
        ) { texts.add(text) }
        override fun drawGradientText(
            text: String, x: Double, y: Double, size: Double, colors: List<DashColor>, glowColor: DashColor,
            skew: Double, align: DashTextAlign, kern: Double, horizontal: Boolean
        ) { texts.add(text) }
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
            assertEquals(28, store.installedThemes().size)

            // Verify all speed-scale dial themes dynamically reflect App maxScaleKmh (60 & 120 km/h)
            val dialSlugs = listOf(
                "gt", "mini", "muscle", "rallye", "rocket", "walnut",
                "night_rotor", "axiom", "monolith", "ronin", "spectra", "vanta", "tide"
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
        } finally {
            tempDir.deleteRecursively()
        }
    }
}
