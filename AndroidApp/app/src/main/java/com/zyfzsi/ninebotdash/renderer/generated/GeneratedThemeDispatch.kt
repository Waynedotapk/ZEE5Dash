// Copyright (c) 2026 ZEE5Dash Contributors (derived from zyfzsi/NinebotDash, GPL-3.0-only)
// SPDX-License-Identifier: GPL-3.0-only

package com.zyfzsi.ninebotdash.renderer.generated

import com.zyfzsi.ninebotdash.core.telemetry.DashboardTheme
import com.zyfzsi.ninebotdash.core.telemetry.TelemetrySnapshot
import com.zyfzsi.ninebotdash.renderer.DashCanvas
import com.zyfzsi.ninebotdash.renderer.DashColor
import com.zyfzsi.ninebotdash.renderer.DashFontWeight
import com.zyfzsi.ninebotdash.renderer.DashRect
import com.zyfzsi.ninebotdash.renderer.DashTextAlign
import kotlin.math.roundToInt

/**
 * Minimal emergency fallback renderer for legacy [DashboardTheme] selections.
 *
 * ZEE5Dash renders all 36 production themes via the bundled FluxVM Swift theme runtime;
 * legacy upstream Ninebot built-in Kotlin theme classes have been pruned to keep APK size
 * and R8 build latency lean.
 */
fun dispatchGeneratedTheme(
    theme: DashboardTheme,
    canvas: DashCanvas,
    powerFX: PowerFXState,
    reactiveFX: ReactiveThemeState,
    s: TelemetrySnapshot
) {
    val ctx = beginReactiveThemeFrame(
        themeKey = theme.rawValue,
        canvas = canvas,
        state = reactiveFX,
        powerFX = powerFX,
        s = s
    )
    canvas.save()
    canvas.clipOutKeepouts()
    val drewBg = drawThemeBackdrop(canvas = canvas, ctx = ctx, fallbackOuterColor = DashColor(0.03, 0.04, 0.07, 1.0))
    if (!drewBg) {
        canvas.fillRect(
            DashRect(0.0, 0.0, canvas.screen.width, canvas.screen.height),
            DashColor(0.03, 0.04, 0.07, 1.0)
        )
    }
    val cx = canvas.screen.width * 0.5
    val cy = canvas.screen.height * 0.46
    val spd = s.speedKmh.coerceAtLeast(0.0).roundToInt().toString()
    canvas.drawText(
        text = spd,
        x = cx,
        y = cy,
        size = (canvas.screen.height * 0.34).coerceIn(84.0, 180.0),
        weight = DashFontWeight.HEAVY,
        color = DashColor(0.95, 0.98, 1.0, 1.0),
        align = DashTextAlign.CENTER,
        monoDigits = true
    )
    canvas.drawText(
        text = "KM/H",
        x = cx,
        y = cy + canvas.screen.height * 0.22,
        size = 20.0,
        weight = DashFontWeight.BOLD,
        color = DashColor(0.32, 0.84, 1.0, 0.88),
        align = DashTextAlign.CENTER
    )
    canvas.restore()
}

fun shouldSkipBaseThemeForNitro(
    theme: DashboardTheme,
    nitroFX: NitroOverlayFXState
): Boolean {
    if (!theme.capabilities.hasCustomNitroEffect) {
        return defaultNitroEffectIsFullyOpaque(nitroFX)
    }
    return theme.capabilities.nitroOpaqueTakeover && defaultNitroEffectIsFullyOpaque(nitroFX)
}

fun dispatchGeneratedNitroEffect(
    theme: DashboardTheme,
    canvas: DashCanvas,
    nitroFX: NitroOverlayFXState,
    powerFX: PowerFXState,
    reactiveFX: ReactiveThemeState,
    s: TelemetrySnapshot
) {
    if (!isNitroOverlayFXVisible(nitroFX)) return
    val ctx = makeNitroEffectContext(
        canvas = canvas,
        nitroFX = nitroFX,
        powerFX = powerFX,
        reactiveFX = reactiveFX,
        s = s,
        isLightTheme = theme.isLightAppearance
    )
    drawDefaultNitroEffect(canvas = canvas, ctx = ctx)
}
