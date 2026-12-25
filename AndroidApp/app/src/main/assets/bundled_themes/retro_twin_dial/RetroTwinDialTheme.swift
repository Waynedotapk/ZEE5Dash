// Copyright (c) 2026 RideSafe Wayne <https://github.com/Waynedotapk>
// SPDX-License-Identifier: MIT

import Foundation

// @ninebot-theme
// id: retro_twin_dial
// name: 复古双炮筒
// shortTag: 复古双指针
// subtitle: 经典黑盘镀铬双炮筒 · 左速右功机械指针 · 极核 6.2 寸全宽对称
// description: 致敬经典 Café Racer 复古机车双炮筒机械仪表：哑光炭黑盘面配多层拉丝镀铬金属外圈、暖象牙白精密刻度与配重橘红指针。左盘显示实时车速与滚轮里程窗，右盘显示动态量程电机功率与绿色动能回收（无功率自动切纵向 G 值），中控集成复古油表式电量电压条与时钟，原生适配极核 AE5i 6.2 寸全宽屏、九号屏避让与高德导航热插拔。
// author: RideSafe Wayne
// authorUrl: https://github.com/Waynedotapk
// appearance: dark
// brands: all
// screens: all
// tags: mechanical, racing, navigation
// entry: drawRetroTwinDialTheme
// reactive: true
// navigation: true
// mapBackdrop: true
// continuousDynamic: false
// customWallpaper: true

private let retroPi: Double = 3.14159265358979323846
private let retroDegToRad: Double = 3.14159265358979323846 / 180.0

private func makeRetroTwinPalette() -> DashThemePalette {
    return DashThemePalette(
        isDark: true,
        bgPrimary: rgba(7.0, 8.0, 10.0),
        surfaceFill: rgba(16.0, 17.0, 20.0, 0.94),
        surfaceStroke: rgba(196.0, 202.0, 212.0, 0.40),
        trackFill: rgba(255.0, 245.0, 226.0, 0.12),
        textPrimary: rgba(246.0, 240.0, 226.0),
        textSecondary: rgba(208.0, 200.0, 184.0),
        textMuted: rgba(146.0, 140.0, 128.0),
        accentPrimary: rgba(244.0, 76.0, 44.0),
        accentSecondary: rgba(245.0, 178.0, 76.0),
        accentWarn: rgba(245.0, 178.0, 76.0),
        accentDanger: rgba(232.0, 56.0, 44.0),
        accentRegen: rgba(68.0, 216.0, 152.0)
    )
}

private func retroAngleRad(_ deg: Double) -> Double {
    return deg * retroDegToRad
}

// MARK: - Classic Chrome Bezel & Matte Black Dial Face

private func drawRetroDialFace(
    canvas: DashCanvas,
    cx: Double,
    cy: Double,
    radius: Double,
    amberGlow: Double,
    redGlow: Double,
    regenGlow: Double,
    alpha: Double
) {
    if alpha <= 0.01 || radius < 24.0 { return }

    // Soft ambient warm tungsten halo behind the chrome bezel
    let haloColor = regenGlow > 0.15
        ? mixColor(rgba(245.0, 178.0, 76.0), rgba(68.0, 216.0, 152.0), dClamp(regenGlow, 0.0, 1.0))
        : mixColor(rgba(245.0, 178.0, 76.0), rgba(236.0, 62.0, 46.0), dClamp(redGlow, 0.0, 1.0))
    canvas.drawRadialGlow(
        cx: cx,
        cy: cy,
        radius: radius * 1.18,
        innerColor: withAlpha(haloColor, (0.11 + 0.10 * dMax(redGlow, regenGlow)) * alpha),
        outerColor: withAlpha(haloColor, 0.0)
    )

    // Outer dark housing ring
    let bezelW = dMax(4.5, radius * 0.056)
    canvas.fillCircle(cx: cx, cy: cy, radius: radius + bezelW * 0.95, color: rgba(16.0, 18.0, 22.0, 0.98 * alpha))

    // Matte charcoal dial face with subtle warm center lighting
    canvas.drawRadialGradient(
        cx: cx,
        cy: cy - radius * 0.08,
        radius: radius,
        colors: [
            rgba(30.0, 30.0, 32.0, alpha),
            rgba(18.0, 19.0, 22.0, alpha),
            rgba(10.0, 11.0, 13.0, alpha)
        ],
        locations: [0.0, 0.62, 1.0]
    )

    // Subtle warm tungsten glow on the face
    if amberGlow > 0.01 {
        canvas.drawRadialGlow(
            cx: cx,
            cy: cy,
            radius: radius * 0.88,
            innerColor: rgba(255.0, 188.0, 96.0, 0.075 * amberGlow * alpha),
            outerColor: rgba(255.0, 188.0, 96.0, 0.0)
        )
    }

    // Inner recessed bevel shadow
    canvas.drawArc(
        cx: cx, cy: cy,
        radius: radius - bezelW * 0.35,
        startDeg: 0.0, endDeg: 360.0,
        color: rgba(0.0, 0.0, 0.0, 0.65 * alpha),
        lineWidth: bezelW * 0.75,
        cap: DashLineCap.butt
    )

    // Brushed chrome bezel (multi-layered metallic rings)
    canvas.drawArc(
        cx: cx, cy: cy,
        radius: radius + bezelW * 0.28,
        startDeg: 0.0, endDeg: 360.0,
        color: rgba(98.0, 104.0, 114.0, 0.92 * alpha),
        lineWidth: bezelW * 0.95,
        cap: DashLineCap.butt
    )
    canvas.drawArc(
        cx: cx, cy: cy,
        radius: radius + bezelW * 0.14,
        startDeg: 0.0, endDeg: 360.0,
        color: rgba(196.0, 202.0, 212.0, 0.86 * alpha),
        lineWidth: bezelW * 0.42,
        cap: DashLineCap.butt
    )
    // Upper-left metallic specular highlight
    canvas.drawArc(
        cx: cx, cy: cy,
        radius: radius + bezelW * 0.18,
        startDeg: 198.0, endDeg: 332.0,
        color: rgba(255.0, 252.0, 245.0, 0.62 * alpha),
        lineWidth: dMax(1.6, bezelW * 0.24),
        cap: DashLineCap.round
    )
    // Lower-right subtle rim reflection
    canvas.drawArc(
        cx: cx, cy: cy,
        radius: radius + bezelW * 0.20,
        startDeg: 25.0, endDeg: 112.0,
        color: rgba(176.0, 184.0, 198.0, 0.32 * alpha),
        lineWidth: dMax(1.4, bezelW * 0.18),
        cap: DashLineCap.round
    )

    // Classic fine inner brass hairline ring
    canvas.drawArc(
        cx: cx, cy: cy,
        radius: radius * 0.77,
        startDeg: 135.0, endDeg: 405.0,
        color: rgba(218.0, 194.0, 146.0, 0.18 * alpha),
        lineWidth: dMax(1.2, radius * 0.008),
        cap: DashLineCap.butt
    )
}

// MARK: - Tapered Mechanical Needle with Counterweight & Rivet Cap

private func drawRetroNeedle(
    canvas: DashCanvas,
    cx: Double,
    cy: Double,
    radius: Double,
    angleDeg: Double,
    needleColor: DashColor,
    alpha: Double
) {
    if alpha <= 0.01 { return }

    let rad = retroAngleRad(angleDeg)
    let cosA = dCos(rad)
    let sinA = dSin(rad)
    let perpX = -sinA
    let perpY = cosA

    let tipLen = radius * 0.82
    let tailLen = radius * 0.22
    let baseHalfW = dMax(3.2, radius * 0.032)
    let tipHalfW = dMax(0.9, radius * 0.007)
    let tailHalfW = dMax(4.2, radius * 0.042)

    // Pointer body path
    let p = DashPath()
    p.moveTo(cx + cosA * tipLen + perpX * tipHalfW, cy + sinA * tipLen + perpY * tipHalfW)
    p.lineTo(cx + cosA * tipLen - perpX * tipHalfW, cy + sinA * tipLen - perpY * tipHalfW)
    p.lineTo(cx - cosA * (tailLen * 0.45) - perpX * baseHalfW, cy - sinA * (tailLen * 0.45) - perpY * baseHalfW)
    p.lineTo(cx - cosA * tailLen - perpX * tailHalfW, cy - sinA * tailLen - perpY * tailHalfW)
    p.lineTo(cx - cosA * tailLen + perpX * tailHalfW, cy - sinA * tailLen + perpY * tailHalfW)
    p.lineTo(cx - cosA * (tailLen * 0.45) + perpX * baseHalfW, cy - sinA * (tailLen * 0.45) + perpY * baseHalfW)
    p.close()

    canvas.save()
    canvas.setShadow(blur: dMax(4.0, radius * 0.04), color: rgba(0.0, 0.0, 0.0, 0.72 * alpha))
    canvas.fillPath(path: p, color: withAlpha(needleColor, alpha))
    canvas.clearShadow()
    canvas.restore()

    // Crisp bright center spine along the needle
    canvas.drawLine(
        x1: cx + cosA * (radius * 0.14),
        y1: cy + sinA * (radius * 0.14),
        x2: cx + cosA * (tipLen * 0.94),
        y2: cy + sinA * (tipLen * 0.94),
        color: rgba(255.0, 236.0, 218.0, 0.48 * alpha),
        width: dMax(1.2, radius * 0.009),
        cap: DashLineCap.round
    )

    // Dark counterweight cap
    let capR = dMax(10.0, radius * 0.105)
    canvas.fillCircle(cx: cx, cy: cy, radius: capR * 1.18, color: rgba(10.0, 11.0, 13.0, 0.95 * alpha))
    canvas.drawRadialGradient(
        cx: cx - capR * 0.22,
        cy: cy - capR * 0.22,
        radius: capR,
        colors: [
            rgba(182.0, 188.0, 198.0, alpha),
            rgba(74.0, 78.0, 86.0, alpha),
            rgba(24.0, 26.0, 30.0, alpha)
        ],
        locations: [0.0, 0.55, 1.0]
    )
    canvas.drawArc(
        cx: cx, cy: cy,
        radius: capR,
        startDeg: 0.0, endDeg: 360.0,
        color: rgba(215.0, 220.0, 228.0, 0.55 * alpha),
        lineWidth: dMax(1.2, radius * 0.009),
        cap: DashLineCap.butt
    )
    // Center brass rivet dot
    canvas.fillCircle(cx: cx, cy: cy, radius: capR * 0.30, color: rgba(232.0, 198.0, 136.0, 0.85 * alpha))
}

// MARK: - Mechanical Odometer-Style Inset Window (Borderless Dark Recess)

private func drawOdoRecess(
    canvas: DashCanvas,
    rect: DashRect,
    alpha: Double
) {
    let p = DashPath()
    p.addRoundedRect(rect, 5.0)
    canvas.fillPath(path: p, color: rgba(5.0, 6.0, 8.0, 0.92 * alpha))
    // Subtle top shadow line + bottom metallic lip (no harsh web card border)
    canvas.drawLine(
        x1: rect.minX + 5.0, y1: rect.minY + 1.0,
        x2: rect.maxX - 5.0, y2: rect.minY + 1.0,
        color: rgba(0.0, 0.0, 0.0, 0.85 * alpha),
        width: 1.5,
        cap: DashLineCap.butt
    )
    canvas.drawLine(
        x1: rect.minX + 6.0, y1: rect.maxY - 0.8,
        x2: rect.maxX - 6.0, y2: rect.maxY - 0.8,
        color: rgba(210.0, 200.0, 182.0, 0.24 * alpha),
        width: 1.2,
        cap: DashLineCap.butt
    )
}

// MARK: - Left Dial: Classic Speedometer

private func drawSpeedDial(
    canvas: DashCanvas,
    cx: Double,
    cy: Double,
    radius: Double,
    ctx: DashThemeContext,
    pal: DashThemePalette,
    alpha: Double
) {
    if alpha <= 0.01 || radius < 36.0 { return }

    let s = ctx.s
    let maxScale = dMax(25.0, s.maxScaleKmh)
    let speedFrac = dClamp(ctx.fx.speedFrac, 0.0, 1.0)
    let redGlow = dClamp(ctx.fx.redlineGlow, 0.0, 1.0)

    let startDeg = 135.0
    let sweepDeg = 270.0

    drawRetroDialFace(
        canvas: canvas,
        cx: cx, cy: cy, radius: radius,
        amberGlow: 1.0,
        redGlow: redGlow,
        regenGlow: 0.0,
        alpha: alpha
    )

    // Redline warning arc on upper 20%
    let redStartDeg = startDeg + sweepDeg * 0.80
    canvas.drawArc(
        cx: cx, cy: cy,
        radius: radius * 0.875,
        startDeg: redStartDeg,
        endDeg: startDeg + sweepDeg,
        color: withAlpha(pal.accentDanger, 0.72 * alpha),
        lineWidth: dMax(2.2, radius * 0.024),
        cap: DashLineCap.butt
    )

    // Choose clean tick step based on maxScaleKmh
    let majorCount: Int
    if maxScale <= 30.0 {
        majorCount = 5
    } else if maxScale <= 65.0 {
        majorCount = 6
    } else if maxScale <= 85.0 {
        majorCount = 8
    } else if maxScale <= 105.0 {
        majorCount = 5
    } else {
        majorCount = 6
    }
    let subDivs = 4
    let totalTicks = majorCount * subDivs

    let outerR = radius * 0.905
    let labelR = radius * 0.675
    let labelSize = dClamp(radius * 0.112, 10.5, 22.0)

    for i in 0...totalTicks {
        let frac = toDouble(i) / toDouble(totalTicks)
        let deg = startDeg + sweepDeg * frac
        let rad = retroAngleRad(deg)
        let cosA = dCos(rad)
        let sinA = dSin(rad)

        let isMajor = (i % subDivs == 0)
        let isMid = (!isMajor && (i % 2 == 0))
        let inRed = frac >= 0.80

        let tickLen: Double
        let tickW: Double
        let tickCol: DashColor
        if isMajor {
            tickLen = radius * 0.118
            tickW = dMax(2.0, radius * 0.017)
            tickCol = inRed ? withAlpha(pal.accentDanger, 0.95 * alpha) : withAlpha(pal.textPrimary, 0.96 * alpha)
        } else if isMid {
            tickLen = radius * 0.078
            tickW = dMax(1.5, radius * 0.011)
            tickCol = inRed ? withAlpha(pal.accentDanger, 0.78 * alpha) : withAlpha(pal.textSecondary, 0.78 * alpha)
        } else {
            tickLen = radius * 0.048
            tickW = dMax(1.2, radius * 0.008)
            tickCol = inRed ? withAlpha(pal.accentDanger, 0.55 * alpha) : withAlpha(pal.textMuted, 0.52 * alpha)
        }

        let r0 = outerR - tickLen
        canvas.drawLine(
            x1: cx + cosA * r0,
            y1: cy + sinA * r0,
            x2: cx + cosA * outerR,
            y2: cy + sinA * outerR,
            color: tickCol,
            width: tickW,
            cap: DashLineCap.butt
        )

        if isMajor {
            let val = roundInt(maxScale * frac)
            let lx = cx + cosA * labelR
            let ly = cy + sinA * labelR + labelSize * 0.34
            canvas.drawText(
                text: "\(val)",
                x: lx,
                y: ly,
                size: labelSize,
                weight: DashFontWeight.bold,
                color: inRed ? withAlpha(pal.accentDanger, 0.96 * alpha) : withAlpha(pal.textPrimary, 0.92 * alpha),
                align: DashTextAlign.center,
                monoDigits: true
            )
        }
    }

    // Subtle vintage top badge text inside dial
    canvas.drawText(
        text: "KM/H",
        x: cx,
        y: cy - radius * 0.34,
        size: dClamp(radius * 0.075, 10.5, 15.0),
        weight: DashFontWeight.bold,
        color: withAlpha(pal.accentSecondary, 0.85 * alpha),
        align: DashTextAlign.center
    )

    // Inset digital speed + trip odometer window at 6 o'clock (sized cleanly between 135° and 405° labels)
    let winW = radius * 0.60
    let winH = radius * 0.30
    let winRect = DashRect(
        x: cx - winW * 0.5,
        y: cy + radius * 0.32,
        width: winW,
        height: winH
    )
    drawOdoRecess(canvas: canvas, rect: winRect, alpha: alpha)

    let speedStr = dashboardSpeedText(s)
    let speedPt = dClamp(radius * (strLen(speedStr) >= 3 ? 0.25 : 0.29), 24.0, 56.0)
    canvas.drawText(
        text: speedStr,
        x: cx,
        y: winRect.midY + speedPt * 0.34,
        size: speedPt,
        weight: DashFontWeight.heavy,
        color: withAlpha(pal.textPrimary, alpha),
        align: DashTextAlign.center,
        monoDigits: true
    )

    // Classic trip mileage readout just below the speed recess
    let tripStr = "TRIP " + fmt1(s.displayedTripDistanceKm) + " km"
    canvas.drawText(
        text: tripStr,
        x: cx,
        y: winRect.maxY + dClamp(radius * 0.11, 13.0, 21.0),
        size: dClamp(radius * 0.082, 10.5, 16.0),
        weight: DashFontWeight.semibold,
        color: withAlpha(pal.textSecondary, 0.88 * alpha),
        align: DashTextAlign.center,
        monoDigits: true
    )

    // Draw mechanical speedometer needle last so it sweeps over the dial
    let needleDeg = startDeg + sweepDeg * speedFrac
    drawRetroNeedle(
        canvas: canvas,
        cx: cx, cy: cy, radius: radius,
        angleDeg: needleDeg,
        needleColor: pal.accentPrimary,
        alpha: alpha
    )
}

// MARK: - Right Dial: Power & Regen Meter (Auto-fallback to Longitudinal G)

private func drawPowerDial(
    canvas: DashCanvas,
    cx: Double,
    cy: Double,
    radius: Double,
    ctx: DashThemeContext,
    pal: DashThemePalette,
    alpha: Double
) {
    if alpha <= 0.01 || radius < 36.0 { return }

    let s = ctx.s
    let hasPower = (ctx.fx.powerMix >= 0.45)
    let fixedMaxKW = 7.0
    let fixedMaxRegenW = 1500.0
    let smoothOutKW = dClamp(ctx.fx.loadOutFrac, 0.0, 1.0) * dMax(0.5, ctx.fx.scaleKW)
    let smoothHoldKW = dMax(dClamp(ctx.fx.loadHoldFrac, 0.0, 1.0) * dMax(0.5, ctx.fx.scaleKW), s.peakPowerWatts / 1000.0)
    let regenScaleW = adaptivePowerRegenScale(dAbs(s.peakRegenWatts))
    let smoothRegenW = dClamp(ctx.fx.loadRegenFrac, 0.0, 1.0) * regenScaleW
    let outFrac = hasPower ? dClamp(smoothOutKW / fixedMaxKW, 0.0, 1.0) : dClamp(ctx.fx.loadOutFrac, 0.0, 1.0)
    let regFrac = hasPower ? dClamp(smoothRegenW / fixedMaxRegenW, 0.0, 1.0) : dClamp(ctx.fx.loadRegenFrac, 0.0, 1.0)
    let holdFrac = hasPower ? dClamp(smoothHoldKW / fixedMaxKW, 0.0, 1.0) : dClamp(ctx.fx.loadHoldFrac, 0.0, 1.0)

    // Symmetric 270 deg span: 135 -> 180 (45 deg Regen / Brake), 180 -> 405 (225 deg Power 0..7 kW / Accel)
    let startDeg = 135.0
    let zeroDeg = 180.0
    let endDeg = 405.0
    let regenSweep = 45.0
    let outSweep = 225.0
    let redZoneStartFrac = hasPower ? (5.0 / fixedMaxKW) : 0.80

    let highLoadGlow = dClamp((outFrac - redZoneStartFrac) / dMax(0.05, 1.0 - redZoneStartFrac), 0.0, 1.0)
    drawRetroDialFace(
        canvas: canvas,
        cx: cx, cy: cy, radius: radius,
        amberGlow: 1.0,
        redGlow: highLoadGlow,
        regenGlow: regFrac,
        alpha: alpha
    )

    // Green regen arc (135..180)
    canvas.drawArc(
        cx: cx, cy: cy,
        radius: radius * 0.875,
        startDeg: startDeg,
        endDeg: zeroDeg,
        color: withAlpha(pal.accentRegen, (0.45 + 0.45 * regFrac) * alpha),
        lineWidth: dMax(2.2, radius * 0.024),
        cap: DashLineCap.butt
    )

    // Red high-output arc (5..7 kW in power mode, top 20% in G mode)
    let redStartDeg = zeroDeg + outSweep * redZoneStartFrac
    canvas.drawArc(
        cx: cx, cy: cy,
        radius: radius * 0.875,
        startDeg: redStartDeg,
        endDeg: endDeg,
        color: withAlpha(pal.accentDanger, 0.72 * alpha),
        lineWidth: dMax(2.2, radius * 0.024),
        cap: DashLineCap.butt
    )

    let outerR = radius * 0.905
    let labelR = radius * 0.675
    let labelSize = dClamp(radius * 0.105, 10.5, 20.0)

    // Regen ticks: fixed 0..-1.5 kW (3 major intervals x 2 subdivisions = 6 steps, 0.25 kW/tick)
    for j in 0...6 {
        let rf = toDouble(j) / 6.0
        let deg = zeroDeg - regenSweep * rf
        let rad = retroAngleRad(deg)
        let cosA = dCos(rad)
        let sinA = dSin(rad)
        let isMajor = (j % 2 == 0)
        let tickLen = isMajor ? (radius * 0.112) : (radius * 0.062)
        let tickW = isMajor ? dMax(2.0, radius * 0.016) : dMax(1.3, radius * 0.010)
        canvas.drawLine(
            x1: cx + cosA * (outerR - tickLen),
            y1: cy + sinA * (outerR - tickLen),
            x2: cx + cosA * outerR,
            y2: cy + sinA * outerR,
            color: withAlpha(pal.accentRegen, (isMajor ? 0.92 : 0.68) * alpha),
            width: tickW,
            cap: DashLineCap.butt
        )
    }
    // Regen bottom scale label (-1.5 kW) and subtle "CHG" marker
    let chgRad = retroAngleRad(157.0)
    canvas.drawText(
        text: hasPower ? "CHG" : "-G",
        x: cx + dCos(chgRad) * (radius * 0.66),
        y: cy + dSin(chgRad) * (radius * 0.66) + 3.0,
        size: dClamp(radius * 0.068, 10.5, 13.5),
        weight: DashFontWeight.bold,
        color: withAlpha(pal.accentRegen, 0.88 * alpha),
        align: DashTextAlign.center
    )
    if hasPower {
        let endRegRad = retroAngleRad(136.0)
        canvas.drawText(
            text: "-1.5",
            x: cx + dCos(endRegRad) * (radius * 0.67),
            y: cy + dSin(endRegRad) * (radius * 0.67) + 4.0,
            size: dClamp(radius * 0.082, 10.5, 16.0),
            weight: DashFontWeight.bold,
            color: withAlpha(pal.accentRegen, 0.94 * alpha),
            align: DashTextAlign.center,
            monoDigits: true
        )
    }

    // Output ticks: fixed 0..7 kW (7 major intervals x 4 subdivisions = 28 steps, 0.25 kW/tick)
    let majorCount = hasPower ? 7 : 5
    let subDivs = 4
    let totalTicks = majorCount * subDivs

    for i in 0...totalTicks {
        let frac = toDouble(i) / toDouble(totalTicks)
        let deg = zeroDeg + outSweep * frac
        let rad = retroAngleRad(deg)
        let cosA = dCos(rad)
        let sinA = dSin(rad)

        let isMajor = (i % subDivs == 0)
        let isMid = (!isMajor && (i % 2 == 0))
        let inRed = frac >= (redZoneStartFrac - 0.001)

        let tickLen: Double
        let tickW: Double
        let tickCol: DashColor
        if i == 0 {
            tickLen = radius * 0.128
            tickW = dMax(2.4, radius * 0.020)
            tickCol = withAlpha(pal.accentSecondary, 0.98 * alpha)
        } else if isMajor {
            tickLen = radius * 0.118
            tickW = dMax(2.0, radius * 0.017)
            tickCol = inRed ? withAlpha(pal.accentDanger, 0.95 * alpha) : withAlpha(pal.textPrimary, 0.96 * alpha)
        } else if isMid {
            tickLen = radius * 0.078
            tickW = dMax(1.5, radius * 0.011)
            tickCol = inRed ? withAlpha(pal.accentDanger, 0.78 * alpha) : withAlpha(pal.textSecondary, 0.78 * alpha)
        } else {
            tickLen = radius * 0.048
            tickW = dMax(1.2, radius * 0.008)
            tickCol = inRed ? withAlpha(pal.accentDanger, 0.55 * alpha) : withAlpha(pal.textMuted, 0.52 * alpha)
        }

        let r0 = outerR - tickLen
        canvas.drawLine(
            x1: cx + cosA * r0,
            y1: cy + sinA * r0,
            x2: cx + cosA * outerR,
            y2: cy + sinA * outerR,
            color: tickCol,
            width: tickW,
            cap: DashLineCap.butt
        )

        if isMajor {
            let lbl: String
            if i == 0 {
                lbl = "0"
            } else if hasPower {
                lbl = "\(i / subDivs)"
            } else {
                lbl = fmt1(0.65 * frac)
            }
            let lx = cx + cosA * labelR
            let ly = cy + sinA * labelR + labelSize * 0.34
            canvas.drawText(
                text: lbl,
                x: lx,
                y: ly,
                size: labelSize,
                weight: DashFontWeight.bold,
                color: inRed ? withAlpha(pal.accentDanger, 0.96 * alpha) : withAlpha(pal.textPrimary, 0.92 * alpha),
                align: DashTextAlign.center,
                monoDigits: true
            )
        }
    }

    // Peak hold vintage red triangle marker on outer rim
    if holdFrac > 0.04 {
        let holdDeg = zeroDeg + outSweep * holdFrac
        let hRad = retroAngleRad(holdDeg)
        let cosH = dCos(hRad)
        let sinH = dSin(hRad)
        let pX = -sinH
        let pY = cosH
        let tipR = outerR - radius * 0.095
        let baseR = outerR + radius * 0.015
        let triW = dMax(3.6, radius * 0.032)

        let tri = DashPath()
        tri.moveTo(cx + cosH * tipR, cy + sinH * tipR)
        tri.lineTo(cx + cosH * baseR + pX * triW, cy + sinH * baseR + pY * triW)
        tri.lineTo(cx + cosH * baseR - pX * triW, cy + sinH * baseR - pY * triW)
        tri.close()
        canvas.fillPath(path: tri, color: withAlpha(pal.accentWarn, 0.95 * alpha))
    }

    // Top vintage title inside right dial
    canvas.drawText(
        text: hasPower ? "POWER · kW" : "LONG · G",
        x: cx,
        y: cy - radius * 0.34,
        size: dClamp(radius * 0.072, 10.5, 14.5),
        weight: DashFontWeight.bold,
        color: withAlpha(pal.accentSecondary, 0.85 * alpha),
        align: DashTextAlign.center
    )

    // Inset digital power (whole W) / G readout window at 6 o'clock (sized cleanly between 135° and 405° labels)
    let winW = radius * 0.64
    let winH = radius * 0.30
    let winRect = DashRect(
        x: cx - winW * 0.5,
        y: cy + radius * 0.32,
        width: winW,
        height: winH
    )
    drawOdoRecess(canvas: canvas, rect: winRect, alpha: alpha)

    let mainReadout: String
    let mainColor: DashColor
    let subReadout: String

    if hasPower {
        let rawW = s.vehiclePowerWatts ?? ctx.fx.lastValidPowerWatts
        let wInt = roundInt(rawW)
        mainReadout = "\(wInt) W"
        if rawW < -10.0 {
            mainColor = pal.accentRegen
        } else if outFrac >= 0.80 {
            mainColor = pal.accentDanger
        } else if outFrac >= 0.55 {
            mainColor = pal.accentWarn
        } else {
            mainColor = pal.textPrimary
        }

        if let volts = ctx.battery.voltageVolts {
            if volts > 10.0 {
                let amps = rawW / volts
                subReadout = fmt1(amps) + " A  ·  PK " + "\(roundInt(s.peakPowerWatts))W"
            } else {
                subReadout = "PEAK " + "\(roundInt(s.peakPowerWatts)) W"
            }
        } else {
            subReadout = "PEAK " + "\(roundInt(s.peakPowerWatts)) W"
        }
    } else {
        mainReadout = fmtSigned2(s.longitudinalG) + " G"
        mainColor = s.longitudinalG < -0.05 ? pal.accentRegen : pal.textPrimary
        subReadout = "PEAK " + fmt2(ctx.fx.gPeak) + " G"
    }

    let valPt = dClamp(radius * (strLen(mainReadout) >= 7 ? 0.165 : 0.195), 16.0, 34.0)
    canvas.drawText(
        text: mainReadout,
        x: cx,
        y: winRect.midY + valPt * 0.34,
        size: valPt,
        weight: DashFontWeight.heavy,
        color: withAlpha(mainColor, alpha),
        align: DashTextAlign.center,
        monoDigits: true
    )

    canvas.drawText(
        text: subReadout,
        x: cx,
        y: winRect.maxY + dClamp(radius * 0.11, 13.0, 21.0),
        size: dClamp(radius * 0.078, 10.5, 15.0),
        weight: DashFontWeight.semibold,
        color: withAlpha(pal.textSecondary, 0.86 * alpha),
        align: DashTextAlign.center,
        monoDigits: true
    )

    // Compute needle angle: regen sweeps counterclockwise from 180, output sweeps clockwise from 180
    let needleDeg: Double
    let needleCol: DashColor
    if regFrac > outFrac && regFrac > 0.01 {
        needleDeg = zeroDeg - regenSweep * regFrac
        needleCol = pal.accentRegen
    } else {
        needleDeg = zeroDeg + outSweep * outFrac
        needleCol = mixColor(pal.accentPrimary, pal.accentDanger, highLoadGlow)
    }

    drawRetroNeedle(
        canvas: canvas,
        cx: cx, cy: cy, radius: radius,
        angleDeg: needleDeg,
        needleColor: needleCol,
        alpha: alpha
    )
}

// MARK: - Center Vintage Console Strip (Clock, E-F Fuel/Battery Gauge, Voltage, Max Speed, TPMS)

private func drawCenterConsole(
    canvas: DashCanvas,
    rect: DashRect,
    ctx: DashThemeContext,
    pal: DashThemePalette,
    alpha: Double
) {
    if alpha <= 0.01 || rect.width < 68.0 { return }

    let s = ctx.s
    let m = ctx.metrics
    let cx = rect.midX

    // 1. Top Clock
    let clockStr = snapshotClockText(s)
    let clockPt = dClamp(rect.width * 0.21, 18.0, 28.0)
    canvas.drawText(
        text: clockStr,
        x: cx,
        y: rect.minY + mHy(m, 34.0),
        size: clockPt,
        weight: DashFontWeight.bold,
        color: withAlpha(pal.textPrimary, 0.95 * alpha),
        align: DashTextAlign.center,
        monoDigits: true
    )

    // Subtle hairline divider below clock
    canvas.drawLine(
        x1: cx - rect.width * 0.34,
        y1: rect.minY + mHy(m, 48.0),
        x2: cx + rect.width * 0.34,
        y2: rect.minY + mHy(m, 48.0),
        color: withAlpha(pal.accentSecondary, 0.28 * alpha),
        width: 1.4,
        cap: DashLineCap.round
    )

    // 2. Vintage "E ---- F" Battery & Voltage Section
    let batY = rect.midY - mHy(m, 26.0)
    let hasBat = ctx.battery.hasData
    let batFrac = dClamp(ctx.fx.batFrac, 0.0, 1.0)

    if hasBat {
        let batColor = batFrac < 0.20 ? pal.accentDanger : (batFrac < 0.35 ? pal.accentWarn : pal.accentRegen)
        let pctStr = ctx.battery.percentText
        canvas.drawText(
            text: pctStr,
            x: cx,
            y: batY,
            size: dClamp(rect.width * 0.22, 18.0, 30.0),
            weight: DashFontWeight.heavy,
            color: withAlpha(batColor, alpha),
            align: DashTextAlign.center,
            monoDigits: true
        )

        // Retro segmented E -- F gauge bar
        let barW = dMin(rect.width * 0.82, 118.0)
        let barH = mHy(m, 9.0)
        let barX = cx - barW * 0.5
        let barY = batY + mHy(m, 14.0)
        let segs = 10
        let gap = 2.5
        let segW = (barW - gap * toDouble(segs - 1)) / toDouble(segs)

        for k in 0..<segs {
            let sf = (toDouble(k) + 0.5) / toDouble(segs)
            let lit = batFrac >= sf
            let sx = barX + toDouble(k) * (segW + gap)
            let segCol: DashColor
            if !lit {
                segCol = rgba(255.0, 245.0, 226.0, 0.11 * alpha)
            } else if k < 2 {
                segCol = withAlpha(pal.accentDanger, 0.95 * alpha)
            } else if k < 4 {
                segCol = withAlpha(pal.accentWarn, 0.95 * alpha)
            } else {
                segCol = withAlpha(pal.accentRegen, 0.95 * alpha)
            }
            canvas.fillRect(
                rect: DashRect(x: sx, y: barY, width: segW, height: barH),
                color: segCol
            )
        }

        // E and F vintage labels
        let efSize = dClamp(mSp(m, 11.5), 10.5, 13.5)
        canvas.drawText(
            text: "E",
            x: barX,
            y: barY + barH + mHy(m, 14.0),
            size: efSize,
            weight: DashFontWeight.bold,
            color: withAlpha(pal.accentDanger, 0.82 * alpha),
            align: DashTextAlign.left
        )
        canvas.drawText(
            text: "F",
            x: barX + barW,
            y: barY + barH + mHy(m, 14.0),
            size: efSize,
            weight: DashFontWeight.bold,
            color: withAlpha(pal.accentRegen, 0.85 * alpha),
            align: DashTextAlign.right
        )

        // Real-time voltage readout (recommended when available)
        if let vText = ctx.battery.voltageText {
            canvas.drawText(
                text: vText,
                x: cx,
                y: barY + barH + mHy(m, 38.0),
                size: dClamp(rect.width * 0.16, 15.0, 22.0),
                weight: DashFontWeight.bold,
                color: withAlpha(pal.accentSecondary, 0.94 * alpha),
                align: DashTextAlign.center,
                monoDigits: true
            )
        } else if let rangeKm = s.vehicleRangeKm {
            canvas.drawText(
                text: fmt0(rangeKm) + " km",
                x: cx,
                y: barY + barH + mHy(m, 38.0),
                size: dClamp(rect.width * 0.15, 14.5, 20.0),
                weight: DashFontWeight.bold,
                color: withAlpha(pal.textSecondary, 0.90 * alpha),
                align: DashTextAlign.center,
                monoDigits: true
            )
        }
    } else {
        // Pure GPS mode: show AVG speed instead of leaking phone battery
        canvas.drawText(
            text: "AVG",
            x: cx,
            y: batY - mHy(m, 14.0),
            size: mSp(m, 12.0),
            weight: DashFontWeight.bold,
            color: withAlpha(pal.textMuted, 0.85 * alpha),
            align: DashTextAlign.center
        )
        canvas.drawText(
            text: fmt1(s.avgSpeedKmh),
            x: cx,
            y: batY + mHy(m, 14.0),
            size: dClamp(rect.width * 0.21, 18.0, 28.0),
            weight: DashFontWeight.heavy,
            color: withAlpha(pal.textPrimary, 0.92 * alpha),
            align: DashTextAlign.center,
            monoDigits: true
        )
    }

    // 3. Bottom Max Speed + Source Status Indicator Lamp
    let maxY = rect.maxY - mHy(m, 54.0)
    canvas.drawText(
        text: "MAX " + fmt0(s.maxSpeedKmh),
        x: cx,
        y: maxY,
        size: dClamp(rect.width * 0.145, 14.0, 19.0),
        weight: DashFontWeight.bold,
        color: withAlpha(pal.textSecondary, 0.90 * alpha),
        align: DashTextAlign.center,
        monoDigits: true
    )

    // Vintage pilot lamp dot + source text
    let lampY = rect.maxY - mHy(m, 24.0)
    let lampCol = s.bleConnected ? pal.accentRegen : (s.hasGPSFix ? pal.accentSecondary : pal.textMuted)
    let lampText = s.bleConnected ? "BLE" : (s.isSimulated ? "SIM" : "GPS")
    canvas.fillCircle(cx: cx - mWx(m, 22.0), cy: lampY - mHy(m, 4.0), radius: mPx(m, 4.2), color: withAlpha(lampCol, alpha))
    canvas.drawText(
        text: lampText,
        x: cx - mWx(m, 11.0),
        y: lampY,
        size: dClamp(mSp(m, 12.5), 11.0, 15.0),
        weight: DashFontWeight.bold,
        color: withAlpha(pal.textSecondary, 0.85 * alpha),
        align: DashTextAlign.left
    )
}

// MARK: - Main Theme Entry Point

public func drawRetroTwinDialTheme(
    canvas: DashCanvas,
    powerFX: PowerFXState,
    reactiveFX: ReactiveThemeState,
    s: TelemetrySnapshot
) {
    let ctx = beginReactiveThemeFrame(
        themeKey: "retro_twin_dial",
        canvas: canvas,
        state: reactiveFX,
        powerFX: powerFX,
        s: s
    )
    let pal = makeRetroTwinPalette()
    let stage = resolveResponsiveStage(ctx: ctx, policy: UpperLayoutPolicy.expandHeroWhenNoNav)
    let sp = ctx.screen
    let m = ctx.metrics

    // 1. Backdrop (supports user custom static wallpaper when enabled)
    drawThemeBackdrop(canvas: canvas, ctx: ctx, fallbackOuterColor: pal.bgPrimary)

    // Subtle vintage radial cockpit vignette
    if !canvas.hasCustomWallpaper {
        canvas.drawRadialGradient(
            cx: sp.width * 0.5,
            cy: sp.height * 0.5,
            radius: dMax(sp.width, sp.height) * 0.65,
            colors: [
                rgba(22.0, 20.0, 18.0, 0.55),
                rgba(7.0, 8.0, 10.0, 0.96)
            ],
            locations: [0.0, 1.0]
        )
    }

    canvas.save()
    canvas.clipOutKeepouts()

    let work = stage.workRect
    let navEase = stage.navMixEase
    let hasTopRightKeepout = (sp.floatingAnchor == KeepoutAnchor.topRight && sp.floatingKeepout != nil)
    let hasTopLeftKeepout = (sp.floatingAnchor == KeepoutAnchor.topLeft && sp.floatingKeepout != nil)
    let hasTpms = hasPriorityTirePressure(ctx)

    // Reserve compact bottom strip only when TPMS is actually present
    let tpmsBandH = hasTpms ? mHy(m, 28.0) : 0.0
    let usableH = dMax(160.0, work.height - tpmsBandH)
    let usableTop = work.minY

    // Determine horizontal region available for the twin dials
    var areaX0 = work.minX + mWx(m, 12.0)
    var areaX1 = work.maxX - mWx(m, 12.0)

    if hasTopRightKeepout {
        if let fk = sp.floatingKeepout {
            // Keep both dials safely left of the Ninebot right floating card
            areaX1 = dMin(areaX1, fk.minX - mWx(m, 10.0))
        }
    } else if hasTopLeftKeepout {
        if let fk = sp.floatingKeepout {
            areaX0 = dMax(areaX0, fk.maxX + mWx(m, 10.0))
        }
    }

    // Smoothly shift the dial area aside when navigation viewport slides in
    if navEase > 0.01 {
        let navEdge = stage.navDockedLeft
            ? (stage.navSlot.rect.maxX + mWx(m, 10.0))
            : (stage.navSlot.rect.minX - mWx(m, 10.0))
        if stage.navDockedLeft {
            areaX0 = dLerp(areaX0, navEdge, navEase)
        } else {
            areaX1 = dLerp(areaX1, navEdge, navEase)
        }
    }

    let areaW = dMax(140.0, areaX1 - areaX0)
    let areaCy = usableTop + usableH * 0.51

    // Layout mode:
    // - Wide / ZEEHO 6.2" (1024x480) or roomy area: full symmetric twin dials + center console strip!
    // - Compact / Narrowed by Ninebot keepout + active nav: twin dials side-by-side or hero speed dial + power readout.
    let showCenterStrip = (areaW >= mWx(m, 640.0)) && (navEase < 0.25)

    if showCenterStrip {
        // Classic ZEEHO AE5i 1024x480 full-width symmetric twin cannon dials!
        let centerW = dClamp(areaW * 0.165, 118.0, 176.0)
        let dialSlotW = (areaW - centerW) * 0.5
        let dialR = dMin(usableH * 0.435, dialSlotW * 0.465)

        let leftCx = areaX0 + dialSlotW * 0.5
        let rightCx = areaX1 - dialSlotW * 0.5

        drawSpeedDial(
            canvas: canvas,
            cx: leftCx, cy: areaCy, radius: dialR,
            ctx: ctx, pal: pal, alpha: 1.0
        )
        drawPowerDial(
            canvas: canvas,
            cx: rightCx, cy: areaCy, radius: dialR,
            ctx: ctx, pal: pal, alpha: 1.0
        )

        let centerRect = DashRect(
            x: (areaX0 + areaX1) * 0.5 - centerW * 0.5,
            y: usableTop + mHy(m, 12.0),
            width: centerW,
            height: usableH - mHy(m, 24.0)
        )
        drawCenterConsole(
            canvas: canvas,
            rect: centerRect,
            ctx: ctx, pal: pal,
            alpha: dClamp(1.0 - navEase * 4.0, 0.0, 1.0)
        )
    } else if areaW >= mWx(m, 410.0) {
        // Side-by-side twin dials (e.g. ZEEHO 6.2" with active navigation, or Ninebot 5" without navigation)
        let dialGap = mWx(m, 16.0)
        let dialSlotW = (areaW - dialGap) * 0.5
        let topStripH = mHy(m, 26.0)
        let dialAreaH = usableH - topStripH
        let dialR = dMin(dialAreaH * 0.445, dialSlotW * 0.47)
        let dCy = usableTop + topStripH + dialAreaH * 0.50

        let leftCx = areaX0 + dialSlotW * 0.5
        let rightCx = areaX1 - dialSlotW * 0.5

        drawSpeedDial(
            canvas: canvas,
            cx: leftCx, cy: dCy, radius: dialR,
            ctx: ctx, pal: pal, alpha: 1.0
        )
        drawPowerDial(
            canvas: canvas,
            cx: rightCx, cy: dCy, radius: dialR,
            ctx: ctx, pal: pal, alpha: 1.0
        )

        // Compact top status line (clock + battery/voltage + max speed) above the twin dials
        let headerY = usableTop + mHy(m, 20.0)
        let clockStr = snapshotClockText(s)
        var statusMid = clockStr
        if ctx.battery.hasData {
            statusMid = statusMid + "  ·  " + ctx.battery.percentText
            if let vt = ctx.battery.voltageText {
                statusMid = statusMid + " " + vt
            }
        }
        statusMid = statusMid + "  ·  MAX " + fmt0(s.maxSpeedKmh)

        canvas.drawText(
            text: statusMid,
            x: (areaX0 + areaX1) * 0.5,
            y: headerY,
            size: dClamp(mSp(m, 16.0), 13.0, 20.0),
            weight: DashFontWeight.bold,
            color: withAlpha(pal.textSecondary, 0.92),
            align: DashTextAlign.center,
            monoDigits: true
        )
    } else {
        // Very narrow region (e.g. Ninebot 5" with active navigation): focused single speed dial + compact load bar
        let dialR = dMin(usableH * 0.37, areaW * 0.44)
        let dCy = usableTop + dialR + mHy(m, 14.0)
        drawSpeedDial(
            canvas: canvas,
            cx: (areaX0 + areaX1) * 0.5,
            cy: dCy,
            radius: dialR,
            ctx: ctx, pal: pal, alpha: 1.0
        )

        let pwrSlot = SlotPlacement(
            rect: DashRect(
                x: areaX0 + mWx(m, 8.0),
                y: dCy + dialR + mHy(m, 12.0),
                width: dMax(80.0, areaW - mWx(m, 16.0)),
                height: dMax(34.0, usableTop + usableH - (dCy + dialR + mHy(m, 16.0)))
            ),
            alpha: 1.0,
            scale: 1.0
        )
        drawSharedLoadReadoutWidget(
            canvas: canvas,
            slot: pwrSlot,
            ctx: ctx,
            pal: pal,
            skew: 0.0,
            showSubtitle: false
        )
    }

    // Bottom priority TPMS strip (0-pixel collapsed when vehicle has no TPMS)
    if hasTpms {
        let tpRect = DashRect(
            x: work.minX + mWx(m, 20.0),
            y: work.maxY - tpmsBandH - mHy(m, 2.0),
            width: work.width - mWx(m, 40.0),
            height: tpmsBandH
        )
        drawTirePressureWidget(
            canvas: canvas,
            rect: tpRect,
            ctx: ctx,
            pal: pal,
            showFrame: false
        )
    }

    // Hot-pluggable Amap cycling navigation viewport
    drawNavViewportWidget(
        canvas: canvas,
        slot: stage.navSlot,
        slideOffsetX: stage.navSlideOffsetX,
        ctx: ctx,
        pal: pal,
        frameStyle: NavFrameStyle.seamlessVignette
    )

    canvas.restore()
}
