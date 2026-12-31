// Copyright (c) 2026 Fancy (zyfzsi) <https://github.com/zyfzsi/NinebotDash>
// SPDX-License-Identifier: GPL-3.0-only
// Licensed under the GNU General Public License v3.0 with additional terms under Section 7 (see NOTICE).

package com.zyfzsi.ninebotdash

import com.zyfzsi.ninebotdash.core.battery.BatterySourceKind
import com.zyfzsi.ninebotdash.core.telemetry.DashboardBrand
import com.zyfzsi.ninebotdash.core.telemetry.DashboardScreenSize
import com.zyfzsi.ninebotdash.core.telemetry.DashboardTheme
import com.zyfzsi.ninebotdash.core.telemetry.NitroBoostConfig
import com.zyfzsi.ninebotdash.core.telemetry.NitroReading
import com.zyfzsi.ninebotdash.core.telemetry.TelemetrySnapshot
import com.zyfzsi.ninebotdash.core.telemetry.TelemetrySource
import com.zyfzsi.ninebotdash.core.telemetry.ThemeCompatibility
import com.zyfzsi.ninebotdash.core.telemetry.ThemeStyleTag
import com.zyfzsi.ninebotdash.core.telemetry.ThemeTier
import com.zyfzsi.ninebotdash.core.telemetry.TirePressureReading
import com.zyfzsi.ninebotdash.core.telemetry.VehicleGearReading
import com.zyfzsi.ninebotdash.renderer.*
import com.zyfzsi.ninebotdash.renderer.generated.*
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Verifies cross-platform math parity, single-file auto-registry dispatch, Spec v3.1 priority
 * tire pressure rendering, and mandatory telemetry invariants across all 10 registered themes on JVM.
 */
class DashCanvasMathTest {

    @Test
    fun hashUnitMatches32BitUnsignedDistribution() {
        for (i in 0 until 64) {
            val h1 = hashUnit(i, 11)
            val h2 = hashUnit(i, 11)
            assertEquals(h1, h2, 0.0)
            assertTrue("hashUnit($i, 11)=$h1 out of [0,1)", h1 in 0.0..<1.0)
        }
        val x0 = hashUnit(0, 11)
        val x1 = hashUnit(1, 23)
        assertTrue(x0 != x1)
    }

    @Test
    fun powerFXComputesLevelsAndPeakHold() {
        val state = PowerFXState()
        val snapHigh = TelemetrySnapshot(
            speedKmh = 65.0,
            vehiclePowerWatts = 2400.0,
            peakPowerWatts = 2400.0,
            timestampMs = 10_000L
        )
        val r1 = computePowerReading(state, snapHigh)
        assertEquals(PowerLevel.MAX, r1.level)
        assertTrue(r1.isOutput)
        assertTrue(r1.holdFrac > 0.9)

        val snapRegen = TelemetrySnapshot(
            speedKmh = 45.0,
            vehiclePowerWatts = -350.0,
            peakPowerWatts = 2400.0,
            peakRegenWatts = -350.0,
            timestampMs = 10_500L
        )
        val r2 = computePowerReading(state, snapRegen)
        assertEquals(PowerLevel.REGEN, r2.level)
        assertTrue(r2.isRegen)
        assertTrue(r2.holdFrac > 0.9)

        assertEquals(500.0, adaptivePowerOutputScale(0.0), 0.01)
        assertEquals(800.0, adaptivePowerOutputScale(780.0), 0.01)
        assertEquals(1500.0, adaptivePowerOutputScale(1450.0), 0.01)
        assertEquals(3000.0, adaptivePowerOutputScale(2800.0), 0.01)
        assertEquals(13000.0, adaptivePowerOutputScale(12400.0), 0.01)
        assertEquals(200.0, adaptivePowerRegenScale(160.0), 0.01)
        assertEquals(400.0, adaptivePowerRegenScale(350.0), 0.01)
    }

    @Test
    fun fallbackDispatchAndBatteryPresentationContract() {
        val noBatSnap = TelemetrySnapshot(
            speedKmh = 35.0,
            telemetrySource = TelemetrySource.GPS_IMU,
            vehicleBatteryPercent = null,
            vehicleBatteryVoltage = null,
            batterySourceKind = BatterySourceKind.NONE,
            bleConnected = false,
            batteryLevel = 0.99,
            timestampMs = 60_000L
        )
        val noBatPres = resolveBatteryPresentation(noBatSnap)
        assertFalse(noBatPres.hasData)
        assertNull(noBatPres.percent)
        assertEquals("--", noBatPres.percentText)

        val bmsNativePres = resolveBatteryPresentation(
            TelemetrySnapshot(
                vehicleBatteryPercent = 82,
                vehicleBatteryVoltage = 76.4,
                batterySourceKind = BatterySourceKind.SMART_BMS,
                batteryIsEstimated = false
            )
        )
        assertFalse(bmsNativePres.isEstimated)
        assertEquals("BMS", bmsNativePres.tag)
        assertEquals("82%", bmsNativePres.percentText)
        assertEquals("BMS 82%", bmsNativePres.compactLabel)

        val bmsEstPres = resolveBatteryPresentation(
            TelemetrySnapshot(
                vehicleBatteryPercent = 70,
                vehicleBatteryVoltage = 79.4,
                batterySourceKind = BatterySourceKind.SMART_BMS,
                batteryIsEstimated = true
            )
        )
        assertTrue(bmsEstPres.isEstimated)
        assertEquals("估算", bmsEstPres.tag)
        assertEquals("~70%", bmsEstPres.percentText)
        assertEquals("估 70%", bmsEstPres.compactLabel)

        val texts = mutableListOf<String>()
        val probe = object : DashCanvas {
            override var screen: DashScreenProfile = DashScreenProfile.ZEEHO_SIX_TWO_INCH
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
            override fun drawText(text: String, x: Double, y: Double, size: Double, weight: DashFontWeight, color: DashColor, align: DashTextAlign, monoDigits: Boolean, glowColor: DashColor?, skew: Double, kern: Double, strokeColor: DashColor?, strokeWidthPercent: Double) {
                texts.add(text)
            }
            override fun drawGradientText(text: String, x: Double, y: Double, size: Double, colors: List<DashColor>, glowColor: DashColor, skew: Double, align: DashTextAlign, kern: Double, horizontal: Boolean) {}
            override fun drawImage(name: String, cx: Double, cy: Double, width: Double, height: Double, anchorX: Double, anchorY: Double, rotationDeg: Double, scaleX: Double, scaleY: Double, alpha: Double, additive: Boolean) {}
        }
        val fx = PowerFXState()
        val rfx = ReactiveThemeState()
        dispatchGeneratedTheme(DashboardTheme.CYBER_SPORT, probe, fx, rfx, noBatSnap)
        assertTrue(texts.contains("35"))
        assertTrue(texts.contains("KM/H"))

        probe.screen = DashScreenProfile.TOP_LEFT_KEEPOUT
        val ctxIdle = beginReactiveThemeFrame("blade", probe, ReactiveThemeState(), fx, noBatSnap)
        val stageIdle = resolveResponsiveStage(ctxIdle, UpperLayoutPolicy.EXPAND_HERO_WHEN_NO_NAV)
        assertFalse(stageIdle.navSlot.isVisible)
        assertFalse(stageIdle.navDockedLeft)
        assertTrue(stageIdle.navSlot.rect.minX > 680.0)
        assertEquals(540.0 - 34.0, stageIdle.workRect.maxY, 0.01)
    }

    @Test
    fun nitroStrobeDelayAndImmediateEntryStateMachine() {
        // 0.0s delay -> immediate Pure Nitro takeover on first active frame (zero strobe, zero NaN)
        val fxImm = NitroOverlayFXState()
        val baseMs = 1_700_001_000_000L
        stepNitroOverlayFX(
            fxImm,
            TelemetrySnapshot(
                speedKmh = 56.0,
                vehiclePowerWatts = 2000.0,
                timestampMs = baseMs,
                nitro = NitroReading(strobeDelaySec = 0.0)
            ),
            "cyber"
        )
        assertEquals(0.0, fxImm.takeoverMix, 1e-6)

        stepNitroOverlayFX(
            fxImm,
            TelemetrySnapshot(
                speedKmh = 58.0,
                vehiclePowerWatts = 2100.0,
                timestampMs = baseMs + 67L,
                nitro = NitroReading(
                    isEnabled = true, hasTank = true, isOpen = true, isActive = true,
                    levelPercent = 95.0, intensity = 1.0, strobeDelaySec = 0.0
                )
            ),
            "cyber"
        )
        assertEquals(0.0, fxImm.strobeMix, 1e-6)
        assertEquals(1.0, fxImm.edgeSteadyMix, 1e-6)
        assertEquals(1.0, fxImm.shuttleMix, 1e-6)
        assertEquals(1.0, fxImm.takeoverMix, 1e-6)
        assertFalse(fxImm.strobePhase.isNaN())

        // 0.8s custom delay -> Stage 1 strobe at 0.5s, Stage 2 dissolve at 1.25s
        val fxShort = NitroOverlayFXState()
        val shortBase = 1_700_002_000_000L
        stepNitroOverlayFX(
            fxShort,
            TelemetrySnapshot(speedKmh = 52.0, timestampMs = shortBase, nitro = NitroReading(strobeDelaySec = 0.8)),
            "cyber"
        )
        val activeShort = NitroReading(
            isEnabled = true, hasTank = true, isOpen = true, isActive = true,
            levelPercent = 90.0, intensity = 1.0, strobeDelaySec = 0.8
        )
        for (i in 1..10) {
            stepNitroOverlayFX(
                fxShort,
                TelemetrySnapshot(speedKmh = 52.0, timestampMs = shortBase + i * 50L, nitro = activeShort),
                "cyber"
            )
        }
        assertEquals(1.0, fxShort.strobeMix, 1e-6)
        assertEquals(0.0, fxShort.takeoverMix, 1e-6)

        for (i in 11..25) {
            stepNitroOverlayFX(
                fxShort,
                TelemetrySnapshot(speedKmh = 52.0, timestampMs = shortBase + i * 50L, nitro = activeShort),
                "cyber"
            )
        }
        assertTrue(fxShort.takeoverMix > 0.4)

        // 3.0s max delay -> Stage 1 strobe at 2.5s, locked Stage 3 at 4.0s
        val fxLong = NitroOverlayFXState()
        val longBase = 1_700_003_000_000L
        stepNitroOverlayFX(
            fxLong,
            TelemetrySnapshot(speedKmh = 52.0, timestampMs = longBase, nitro = NitroReading(strobeDelaySec = 3.0)),
            "cyber"
        )
        val activeLong = activeShort.copy(strobeDelaySec = 3.0)
        for (i in 1..50) {
            stepNitroOverlayFX(
                fxLong,
                TelemetrySnapshot(speedKmh = 52.0, timestampMs = longBase + i * 50L, nitro = activeLong),
                "cyber"
            )
        }
        assertEquals(1.0, fxLong.strobeMix, 1e-6)
        assertEquals(0.0, fxLong.takeoverMix, 1e-6)

        for (i in 51..80) {
            stepNitroOverlayFX(
                fxLong,
                TelemetrySnapshot(speedKmh = 52.0, timestampMs = longBase + i * 50L, nitro = activeLong),
                "cyber"
            )
        }
        assertEquals(1.0, fxLong.takeoverMix, 1e-6)
        assertEquals(0.0, fxLong.strobeMix, 1e-6)

        // Infinite strobe delay (Issue #138): stay in Stage 1 dual-edge strobe indefinitely without takeover
        val fxInfinite = NitroOverlayFXState()
        val infBase = 1_700_004_000_000L
        stepNitroOverlayFX(
            fxInfinite,
            TelemetrySnapshot(
                speedKmh = 52.0,
                timestampMs = infBase,
                nitro = NitroReading(strobeDelaySec = NitroBoostConfig.INFINITE_STROBE_DELAY_SEC)
            ),
            "cyber"
        )
        val activeInf = activeShort.copy(strobeDelaySec = NitroBoostConfig.INFINITE_STROBE_DELAY_SEC)
        for (i in 1..240) {
            stepNitroOverlayFX(
                fxInfinite,
                TelemetrySnapshot(speedKmh = 52.0, timestampMs = infBase + i * 50L, nitro = activeInf),
                "cyber"
            )
        }
        assertEquals(1.0, fxInfinite.strobeMix, 1e-6)
        assertEquals(0.0, fxInfinite.takeoverMix, 1e-6)
        assertEquals(0.0, fxInfinite.shuttleMix, 1e-6)
        assertEquals(0.0, fxInfinite.edgeSteadyMix, 1e-6)
        assertFalse(defaultNitroEffectIsFullyOpaque(fxInfinite))

        // Static single-frame snapshot under infinite delay stays in Stage 1 strobe
        val fxInfSnap = NitroOverlayFXState()
        stepNitroOverlayFX(
            fxInfSnap,
            TelemetrySnapshot(speedKmh = 52.0, timestampMs = infBase, nitro = activeInf),
            "cyber"
        )
        assertEquals(1.0, fxInfSnap.strobeMix, 1e-6)
        assertEquals(0.0, fxInfSnap.takeoverMix, 1e-6)
        assertFalse(defaultNitroEffectIsFullyOpaque(fxInfSnap))
    }

    @Test
    fun pluggableNitroEffectDispatchAndActiveMixChannels() {
        val customNitroThemes = setOf(DashboardTheme.FREEDOM, DashboardTheme.OUT_PROUD, DashboardTheme.SIX_STARS)
        for (theme in DashboardTheme.entries) {
            if (theme in customNitroThemes) {
                assertTrue("${theme.rawValue} declares custom nitroEntry", theme.capabilities.hasCustomNitroEffect)
                assertEquals(theme.rawValue, theme == DashboardTheme.FREEDOM, theme.capabilities.nitroOpaqueTakeover)
            } else {
                assertFalse("${theme.rawValue} without nitroEntry must default to built-in Nitro", theme.capabilities.hasCustomNitroEffect)
                assertFalse(theme.capabilities.nitroOpaqueTakeover)
            }
        }

        val fx = NitroOverlayFXState()
        assertFalse(isNitroOverlayFXVisible(fx))
        assertFalse(shouldSkipBaseThemeForNitro(DashboardTheme.CYBER_SPORT, fx))

        val baseMs = 1_700_004_000_000L
        stepNitroOverlayFX(
            fx,
            TelemetrySnapshot(speedKmh = 56.0, vehiclePowerWatts = 2200.0, timestampMs = baseMs),
            "cyber"
        )
        assertTrue(fx.didSnap)
        assertEquals(0.0, fx.activeMix, 1e-6)
        assertFalse(isNitroOverlayFXVisible(fx))

        val activeReading = NitroReading(
            isEnabled = true, hasTank = true, isOpen = true, isActive = true,
            levelPercent = 88.0, intensity = 1.0, colorId = "gold", strobeDelaySec = 2.0
        )
        for (i in 1..6) {
            stepNitroOverlayFX(
                fx,
                TelemetrySnapshot(speedKmh = 58.0, vehiclePowerWatts = 2400.0, timestampMs = baseMs + i * 50L, nitro = activeReading),
                "cyber"
            )
        }
        assertFalse(fx.didSnap)
        assertEquals(0.05, fx.dt, 1e-6)
        assertEquals(1.0, fx.strobeMix, 1e-6)
        assertEquals(0.0, fx.takeoverMix, 1e-6)
        assertTrue("Immediate activeMix must rise promptly during Stage 1", fx.activeMix > 0.85)
        assertEquals(0.30, fx.effectTime, 1e-4)
        assertTrue(isNitroOverlayFXVisible(fx))
        assertFalse(shouldSkipBaseThemeForNitro(DashboardTheme.CYBER_SPORT, fx))

        // Static active snapshot snaps to Stage 3 and skips base theme for default Nitro
        val fxStatic = NitroOverlayFXState()
        val staticSnap = TelemetrySnapshot(speedKmh = 64.0, vehiclePowerWatts = 2600.0, timestampMs = baseMs, nitro = activeReading)
        stepNitroOverlayFX(fxStatic, staticSnap, "cyber")
        assertTrue(fxStatic.didSnap)
        assertEquals(1.0, fxStatic.activeMix, 1e-6)
        assertEquals(1.0, fxStatic.takeoverMix, 1e-6)
        assertTrue(shouldSkipBaseThemeForNitro(DashboardTheme.CYBER_SPORT, fxStatic))
        assertTrue(shouldSkipBaseThemeForNitro(DashboardTheme.FREEDOM, fxStatic))

        // Verify dispatchGeneratedNitroEffect skips drawing when idle and draws default Nitro when active
        var drawOps = 0
        val spyCanvas = object : DashCanvas {
            override var screen: DashScreenProfile = DashScreenProfile.FIVE_INCH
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
            override fun fillRect(rect: DashRect, color: DashColor) { drawOps += 1 }
            override fun fillPath(path: DashPath, color: DashColor) { drawOps += 1 }
            override fun strokePath(path: DashPath, color: DashColor, lineWidth: Double, cap: DashLineCap, join: DashLineJoin, dash: List<Double>?) { drawOps += 1 }
            override fun fillCircle(cx: Double, cy: Double, radius: Double, color: DashColor) { drawOps += 1 }
            override fun drawLine(x1: Double, y1: Double, x2: Double, y2: Double, color: DashColor, width: Double, cap: DashLineCap) { drawOps += 1 }
            override fun drawArc(cx: Double, cy: Double, radius: Double, startDeg: Double, endDeg: Double, color: DashColor, lineWidth: Double, cap: DashLineCap) { drawOps += 1 }
            override fun drawPill(rect: DashRect, fill: DashColor, stroke: DashColor, radius: Double) { drawOps += 1 }
            override fun drawSolidCard(rect: DashRect, fill: DashColor, stroke: DashColor, radius: Double) { drawOps += 1 }
            override fun drawGlassCard(rect: DashRect) { drawOps += 1 }
            override fun fillLinearGradient(rect: DashRect, x1: Double, y1: Double, x2: Double, y2: Double, colors: List<DashColor>, locations: List<Double>?) { drawOps += 1 }
            override fun drawRadialGlow(cx: Double, cy: Double, radius: Double, innerColor: DashColor, outerColor: DashColor) { drawOps += 1 }
            override fun drawRadialGradient(cx: Double, cy: Double, radius: Double, colors: List<DashColor>, locations: List<Double>) { drawOps += 1 }
            override fun drawText(text: String, x: Double, y: Double, size: Double, weight: DashFontWeight, color: DashColor, align: DashTextAlign, monoDigits: Boolean, glowColor: DashColor?, skew: Double, kern: Double, strokeColor: DashColor?, strokeWidthPercent: Double) { drawOps += 1 }
            override fun drawGradientText(text: String, x: Double, y: Double, size: Double, colors: List<DashColor>, glowColor: DashColor, skew: Double, align: DashTextAlign, kern: Double, horizontal: Boolean) { drawOps += 1 }
            override fun drawImage(name: String, cx: Double, cy: Double, width: Double, height: Double, anchorX: Double, anchorY: Double, rotationDeg: Double, scaleX: Double, scaleY: Double, alpha: Double, additive: Boolean) { drawOps += 1 }
        }
        val powerFX = PowerFXState()
        val reactiveFX = ReactiveThemeState()
        val fxIdle = NitroOverlayFXState()
        dispatchGeneratedNitroEffect(DashboardTheme.CYBER_SPORT, spyCanvas, fxIdle, powerFX, reactiveFX, staticSnap)
        assertEquals(0, drawOps)

        dispatchGeneratedNitroEffect(DashboardTheme.CYBER_SPORT, spyCanvas, fxStatic, powerFX, reactiveFX, staticSnap)
        assertTrue("Active default Nitro must emit draw primitives", drawOps > 50)

        // Verify ReactiveThemeState.nitroMix & DashReactiveSignals.isNitroActive
        val ctx = beginReactiveThemeFrame("cyber", spyCanvas, reactiveFX, powerFX, staticSnap)
        assertTrue(ctx.signals.isNitroActive)
        assertEquals(1.0, ctx.fx.nitroMix, 1e-6)
    }

    @Test
    fun testPhoneFullScreenProfileClampingAndParity() {
        val p169 = DashScreenProfile.phoneFullScreen()
        assertEquals("phone_full", p169.id)
        assertEquals(960.0, p169.width, 0.001)
        assertEquals(540.0, p169.height, 0.001)
        assertEquals(KeepoutAnchor.NONE, p169.floatingAnchor)
        assertNull(p169.floatingKeepout)
        assertEquals(12.0, p169.leftInset, 0.001)
        assertEquals(12.0, p169.rightInset, 0.001)
        assertEquals(8.0, p169.topInset, 0.001)
        assertEquals(10.0, p169.bottomInset, 0.001)
        assertEquals(p169, DashScreenProfile.fromKey("phone"))
        assertEquals(p169, DashScreenProfile.fromKey("phone_full"))

        val pNotch = DashScreenProfile.phoneFullScreen(
            aspectRatio = 19.5 / 9.0,
            leftSafeFraction = 0.07,
            rightSafeFraction = 0.02,
            topSafeFraction = 0.0,
            bottomSafeFraction = 0.05
        )
        assertEquals(1170.0, pNotch.width, 0.001)
        assertEquals(540.0, pNotch.height, 0.001)
        assertEquals(0, pNotch.width.toInt() % 2)
        assertEquals(82.0, pNotch.leftInset, 0.001)
        assertEquals(23.0, pNotch.rightInset, 0.001)
        assertEquals(27.0, pNotch.bottomInset, 0.001)
        assertNull(pNotch.floatingKeepout)

        val pClamped = DashScreenProfile.phoneFullScreen(
            aspectRatio = 4.5,
            leftSafeFraction = 0.5,
            rightSafeFraction = Double.NaN,
            topSafeFraction = -1.0,
            bottomSafeFraction = 0.5
        )
        assertEquals(1216.0, pClamped.width, 0.001)
        assertEquals(540.0, pClamped.height, 0.001)
        assertEquals(12.0, pClamped.rightInset, 0.001)
        assertEquals(960.0, DashScreenProfile.phoneFullScreen(aspectRatio = Double.NaN).width, 0.001)

        // Native HiDPI backing scale (Issue #117): preserves 540px logical layout while rasterizing up to 1440px
        assertEquals(1.0, p169.backingScale, 0.0001)
        assertEquals(960, p169.backingPixelWidth)
        assertEquals(540, p169.backingPixelHeight)
        for (castProfile in listOf(
            DashScreenProfile.FOUR_THREE_INCH,
            DashScreenProfile.FIVE_INCH,
            DashScreenProfile.SEVEN_INCH,
            DashScreenProfile.ZEEHO_SIX_TWO_INCH,
            DashScreenProfile.ZEEHO_AE3_FIVE_INCH
        )) {
            assertEquals(1.0, castProfile.backingScale, 0.0001)
            assertEquals(castProfile.width.toInt(), castProfile.backingPixelWidth)
            assertEquals(castProfile.height.toInt(), castProfile.backingPixelHeight)
        }

        val p1080 = DashScreenProfile.phoneFullScreen(
            aspectRatio = 2400.0 / 1080.0,
            targetPixelHeight = 1080.0
        )
        assertEquals(1200.0, p1080.width, 0.001)
        assertEquals(540.0, p1080.height, 0.001)
        assertEquals(2.0, p1080.backingScale, 0.0001)
        assertEquals(2400, p1080.backingPixelWidth)
        assertEquals(1080, p1080.backingPixelHeight)

        val pCapped4K = DashScreenProfile.phoneFullScreen(
            aspectRatio = 16.0 / 9.0,
            targetPixelHeight = 2400.0
        )
        assertEquals(1440, pCapped4K.backingPixelHeight)
        assertEquals(2560, pCapped4K.backingPixelWidth)

        assertEquals(1.0, DashScreenProfile.phoneFullScreen(targetPixelHeight = 320.0).backingScale, 0.0001)
        assertEquals(1.0, DashScreenProfile.phoneFullScreen(targetPixelHeight = Double.NaN).backingScale, 0.0001)
    }

    @Test
    fun testCustomWallpaperDrawRectAndGeneratedThemesBackdropContract() {
        val imageDims = listOf(1600.0 to 900.0, 900.0 to 1600.0, 1000.0 to 1000.0, 480.0 to 272.0)
        val profiles = listOf(
            DashScreenProfile.FOUR_THREE_INCH,
            DashScreenProfile.FIVE_INCH,
            DashScreenProfile.SEVEN_INCH,
            DashScreenProfile.ZEEHO_SIX_TWO_INCH,
            DashScreenProfile.ZEEHO_AE3_FIVE_INCH,
            DashScreenProfile.phoneFullScreen(aspectRatio = 21.0 / 9.0)
        )
        for ((iw, ih) in imageDims) {
            for (sp in profiles) {
                val target = DashRect(0.0, 0.0, sp.width, sp.height)
                for (z in listOf(1.0, 1.75, 4.0)) {
                    for (ox in listOf(-1.0, 0.0, 1.0)) {
                        for (oy in listOf(-1.0, 0.0, 1.0)) {
                            val r = computeWallpaperDrawRect(iw, ih, target, z, ox, oy)
                            assertTrue(r.minX <= target.minX + 1e-6)
                            assertTrue(r.minY <= target.minY + 1e-6)
                            assertTrue(r.maxX >= target.maxX - 1e-6)
                            assertTrue(r.maxY >= target.maxY - 1e-6)
                            assertEquals(iw / ih, r.width / r.height, 1e-4)
                        }
                    }
                }
            }
        }

        // Verify all 9 opted-in generated Kotlin themes invoke drawCustomWallpaper when hasCustomWallpaper == true
        // and advance ReactiveThemeState.wallpaperRideMix smoothly between parked (0 km/h) and riding (48 km/h).
        var customWallpaperCalls = 0
        val probe = object : DashCanvas {
            override var screen: DashScreenProfile = DashScreenProfile.FOUR_THREE_INCH
            override val hasCustomWallpaper: Boolean = true
            override fun drawCustomWallpaper(rect: DashRect) {
                customWallpaperCalls += 1
            }
            override fun save() {}
            override fun restore() {}
            override fun translate(dx: Double, dy: Double) {}
            override fun scale(sx: Double, sy: Double) {}
            override fun clipRect(rect: DashRect) {}
            override fun clipPath(path: DashPath, evenOdd: Boolean) {}
            override fun clipStrokedPath(path: DashPath, lineWidth: Double, cap: DashLineCap, join: DashLineJoin) {}
            override fun clipOutKeepouts() {}
            override fun clipOutNinebotKeepouts() {}
            override fun setShadow(blur: Double, color: DashColor) {}
            override fun clearShadow() {}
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
            override fun drawText(text: String, x: Double, y: Double, size: Double, weight: DashFontWeight, color: DashColor, align: DashTextAlign, monoDigits: Boolean, glowColor: DashColor?, skew: Double, kern: Double, strokeColor: DashColor?, strokeWidthPercent: Double) {}
            override fun drawGradientText(text: String, x: Double, y: Double, size: Double, colors: List<DashColor>, glowColor: DashColor, skew: Double, align: DashTextAlign, kern: Double, horizontal: Boolean) {}
            override fun drawImage(name: String, cx: Double, cy: Double, width: Double, height: Double, anchorX: Double, anchorY: Double, rotationDeg: Double, scaleX: Double, scaleY: Double, alpha: Double, additive: Boolean) {}
        }

        val optedIn = DashboardTheme.entries.filter { it.capabilities.supportsCustomWallpaper }
        assertEquals(9, optedIn.size)
        for (theme in optedIn) {
            customWallpaperCalls = 0
            val pfx = PowerFXState()
            val rfx = ReactiveThemeState()
            val parked = TelemetrySnapshot(
                speedKmh = 0.0,
                timestampMs = 1_760_000_000_000L,
                wallpaper = com.zyfzsi.ninebotdash.core.telemetry.WallpaperPresentation(
                    hasWallpaper = true, dimStrength = 0.55, dynamicRidingVeil = true, imageLuminance = 0.6, revision = 1
                )
            )
            dispatchGeneratedTheme(theme, probe, pfx, rfx, parked)
            assertEquals("Theme ${theme.rawValue} must invoke drawCustomWallpaper once", 1, customWallpaperCalls)
            assertEquals(0.0, rfx.wallpaperRideMix, 1e-4)

            val riding = parked.copy(speedKmh = 25.0, timestampMs = 1_760_000_000_500L)
            dispatchGeneratedTheme(theme, probe, pfx, rfx, riding)
            assertTrue("Riding must increase wallpaperRideMix smoothly", rfx.wallpaperRideMix > 0.5)
        }
    }
}
