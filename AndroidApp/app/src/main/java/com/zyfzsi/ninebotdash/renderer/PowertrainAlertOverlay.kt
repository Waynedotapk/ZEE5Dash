// Copyright (c) 2026 ZEE5Dash Contributors (derived from zyfzsi/NinebotDash, GPL-3.0-only)
// SPDX-License-Identifier: GPL-3.0-only

package com.zyfzsi.ninebotdash.renderer

import com.zyfzsi.ninebotdash.core.telemetry.ZeehoPowertrainAlert
import kotlin.math.PI
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

/**
 * Global post-render top-center redline micro-alert pill drawn across all built-in & hot themes.
 * Draws zero pixels during normal operation; surfaces only when controller/motor/battery temp or
 * BMS cell delta exceeds the user's custom thresholds.
 */
fun drawPowertrainAlertOverlay(
    canvas: DashCanvas,
    alert: ZeehoPowertrainAlert?,
    timestampMs: Long
) {
    if (alert == null || alert.text.isBlank()) return
    val sp = canvas.screen
    val workW = sp.width - sp.leftInset - sp.rightInset
    if (workW < 180.0) return

    val h = min(34.0, max(26.0, sp.height * 0.072))
    val top = sp.topInset + 6.0
    val label = "⚠ ${alert.text}"
    val estW = (label.length * h * 0.56 + h * 1.9).coerceIn(170.0, workW - 36.0)
    val x = sp.leftInset + (workW - estW) * 0.5

    val freq = if (alert.isCritical) 3.0 else 1.5
    val phase = ((timestampMs % 4000L) / 4000.0) * PI * 2.0 * freq
    val pulse = 0.78 + 0.22 * sin(phase)

    val accent = if (alert.isCritical) {
        DashColor(1.0, 0.18, 0.26, 0.96)
    } else {
        DashColor(1.0, 0.44, 0.14, 0.94)
    }

    canvas.save()
    canvas.clipOutKeepouts()
    canvas.drawPill(
        rect = DashRect(x = x, y = top, width = estW, height = h),
        fill = DashColor(0.055, 0.030, 0.040, 0.91),
        stroke = DashColor(accent.r, accent.g, accent.b, 0.80 * pulse),
        radius = h * 0.5
    )
    canvas.fillCircle(
        cx = x + h * 0.54,
        cy = top + h * 0.5,
        radius = h * 0.14,
        color = DashColor(accent.r, accent.g, accent.b, pulse)
    )
    canvas.drawText(
        text = label,
        x = x + estW * 0.5 + h * 0.16,
        y = top + h * 0.5,
        size = h * 0.46,
        weight = DashFontWeight.BOLD,
        color = DashColor(0.99, 0.96, 0.96, 0.98),
        align = DashTextAlign.CENTER,
        monoDigits = true
    )
    canvas.restore()
}
