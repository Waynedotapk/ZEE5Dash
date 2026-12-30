// Copyright (c) 2026 MUSE & ZEE5Dash Contributors
// OUTRUN v1.0 — Synthwave Neon Grid Cluster for ZEEHO AE5i (1024x480)
// striped sunset + magenta perspective grid + cyan neon ridges · giant chrome right-anchored speed numeral
// music stage (90% numeral stays right) · neon-slat sport cinema · sunset-flare nitro

import Foundation

// @ninebot-theme
// id: outrun
// name: OUTRUN
// shortTag: OUTRUN
// subtitle: 合成波霓虹网格 · 条纹夕阳 · 巨型铬字右锚 · 霓虹百叶过场 · 耀斑氮气
// author: MUSE
// appearance: dark
// brands: all
// screens: all
// tags: retro, synthwave, neon, gear, music
// entry: drawOutrunTheme
// nitroEntry: drawOutrunNitro
// nitroOpaqueTakeover: false
// reactive: true
// navigation: false
// mapBackdrop: false
// continuousDynamic: false
// usesGear: true
// customWallpaper: false


private let orRad: Double = 0.017453292519943295
private let orTau: Double = 6.283185307179586
private let orPi: Double = 3.141592653589793

private let orPalette = DashThemePalette(
    isDark: true,
    bgPrimary: rgba(5.0, 6.0, 8.0),
    surfaceFill: rgba(13.0, 16.0, 22.0),
    surfaceStroke: rgba(164.0, 178.0, 198.0, 0.30),
    trackFill: rgba(28.0, 34.0, 46.0),
    textPrimary: rgba(246.0, 249.0, 255.0),
    textSecondary: rgba(192.0, 204.0, 220.0),
    textMuted: rgba(124.0, 138.0, 158.0),
    accentPrimary: rgba(255.0, 32.0, 62.0),
    accentSecondary: rgba(255.0, 182.0, 48.0),
    accentWarn: rgba(255.0, 118.0, 24.0),
    accentDanger: rgba(255.0, 30.0, 60.0),
    accentRegen: rgba(46.0, 232.0, 158.0)
)

// MARK: - 7 档解析（逐项显式判断：-3=P / -2=H / -1=R / 0=N / 1=ASSIST / 2=ECO / 3=STREET / 4=ZEEHO SPORT）
// 返回内部 mode：-2=PARK, 0=HILL HOLD, 5=NEUTRAL, -1=REVERSE, 1..4=正向档

private func orModeFromGear(_ gear: VehicleGearReading) -> Int {
    if !gear.hasData { return 3 }
    if let raw = gear.rawValue {
        if raw == -3 { return -2 }
        if raw == -2 { return 0 }
        if raw == -1 { return -1 }
        if raw == 0 { return 5 }
        if raw == 1 { return 1 }
        if raw == 2 { return 2 }
        if raw == 3 { return 3 }
        if raw == 4 { return 4 }
        return 3
    }
    let lbl = gear.label
    if lbl == "P" { return -2 }
    if lbl == "H" { return 0 }
    if lbl == "R" { return -1 }
    if lbl == "N" { return 5 }
    if lbl == "1" { return 1 }
    if lbl == "2" { return 2 }
    if lbl == "3" { return 3 }
    if lbl == "4" || lbl == "S" || lbl == "S+" { return 4 }
    return 3
}

private func orMode(_ ctx: DashThemeContext) -> Int {
    return orModeFromGear(ctx.effectiveGear)
}

private func orAccent(_ mode: Int) -> DashColor {
    if mode == -2 { return rgba(138.0, 174.0, 214.0) }
    if mode == 0 || mode == 5 { return rgba(56.0, 178.0, 255.0) }
    if mode == -1 { return rgba(255.0, 122.0, 28.0) }
    if mode == 1 { return rgba(154.0, 166.0, 182.0) }
    if mode == 2 { return rgba(34.0, 232.0, 188.0) }
    if mode == 4 { return rgba(255.0, 32.0, 62.0) }
    return rgba(255.0, 182.0, 48.0)
}

private func orName(_ mode: Int) -> String {
    if mode == -2 { return "PARK" }
    if mode == 0 { return "HILL HOLD" }
    if mode == 5 { return "NEUTRAL" }
    if mode == -1 { return "REVERSE" }
    if mode == 1 { return "ASSIST" }
    if mode == 2 { return "ECO" }
    if mode == 4 { return "ZEEHO SPORT" }
    return "STREET"
}

private func orRaw(_ mode: Int) -> Int {
    if mode >= 1 && mode <= 4 { return mode }
    return 0
}

private func orLockGlyph(_ mode: Int) -> String {
    if mode == -2 { return "P" }
    if mode == 0 { return "H" }
    return ""
}

private func orLockSub(_ mode: Int) -> String {
    if mode == -2 { return "LOCKED" }
    if mode == 0 { return "HOLD" }
    return ""
}

private func orLetter(_ mode: Int) -> String {
    if mode == -2 { return "P" }
    if mode == 0 { return "H" }
    if mode == 5 { return "N" }
    if mode == -1 { return "R" }
    return ""
}

private func orMd(_ mode: Int) -> DashColor {
    if mode == -2 { return rgba(40.0, 48.0, 62.0) }
    if mode == 0 || mode == 5 { return rgba(38.0, 50.0, 68.0) }
    if mode == 2 { return rgba(42.0, 60.0, 70.0) }
    if mode == 3 { return rgba(62.0, 56.0, 46.0) }
    if mode == 4 { return rgba(40.0, 42.0, 50.0) }
    if mode == -1 { return rgba(66.0, 48.0, 36.0) }
    return rgba(48.0, 53.0, 62.0)
}

private func orMl(_ mode: Int) -> DashColor {
    if mode == -2 { return rgba(168.0, 184.0, 206.0) }
    if mode == 0 || mode == 5 { return rgba(178.0, 202.0, 232.0) }
    if mode == 2 { return rgba(194.0, 222.0, 230.0) }
    if mode == 3 { return rgba(226.0, 212.0, 188.0) }
    if mode == 4 { return rgba(178.0, 184.0, 198.0) }
    if mode == -1 { return rgba(226.0, 196.0, 164.0) }
    return rgba(186.0, 192.0, 204.0)
}

private func orFmtMMSS(_ totalSec: Double) -> String {
    let sec = iMax(0, roundInt(totalSec))
    let mins = sec / 60
    let rem = sec - mins * 60
    if mins >= 60 {
        let hrs = mins / 60
        let mm = mins - hrs * 60
        return "\(hrs):\(fmtInt2(mm)):\(fmtInt2(rem))"
    }
    return "\(mins):\(fmtInt2(rem))"
}



private func orPill(canvas: DashCanvas, _ x: Double, _ y: Double, _ w: Double, _ h: Double, _ r: Double, _ fill: DashColor) {
    if w <= 0.1 || h <= 0.1 { return }
    canvas.drawPill(rect: DashRect(x: x, y: y, width: w, height: h), fill: fill, stroke: rgba(0.0, 0.0, 0.0, 0.0), radius: r)
}

private func orPill2(canvas: DashCanvas, _ x: Double, _ y: Double, _ w: Double, _ h: Double, _ r: Double, _ fill: DashColor, _ stroke: DashColor) {
    if w <= 0.1 || h <= 0.1 { return }
    canvas.drawPill(rect: DashRect(x: x, y: y, width: w, height: h), fill: fill, stroke: stroke, radius: r)
}

private func orSeg(canvas: DashCanvas, _ x1: Double, _ y1: Double, _ x2: Double, _ y2: Double, _ color: DashColor, _ w: Double) {
    canvas.drawLine(x1: x1, y1: y1, x2: x2, y2: y2, color: color, width: w, cap: DashLineCap.butt)
}

private func orSegR(canvas: DashCanvas, _ x1: Double, _ y1: Double, _ x2: Double, _ y2: Double, _ color: DashColor, _ w: Double) {
    canvas.drawLine(x1: x1, y1: y1, x2: x2, y2: y2, color: color, width: w, cap: DashLineCap.round)
}

private func orDot(canvas: DashCanvas, _ x: Double, _ y: Double, _ r: Double, _ color: DashColor) {
    canvas.fillCircle(cx: x, cy: y, radius: r, color: color)
}

private func orRing(canvas: DashCanvas, _ cx: Double, _ cy: Double, _ r: Double, _ color: DashColor, _ w: Double) {
    canvas.drawArc(cx: cx, cy: cy, radius: r, startDeg: 0.0, endDeg: 360.0, color: color, lineWidth: w, cap: DashLineCap.butt)
}

private func orTri(canvas: DashCanvas, _ x1: Double, _ y1: Double, _ x2: Double, _ y2: Double, _ x3: Double, _ y3: Double, _ fill: DashColor) {
    let path = DashPath()
    path.moveTo(x1, y1)
    path.lineTo(x2, y2)
    path.lineTo(x3, y3)
    path.close()
    canvas.fillPath(path: path, color: fill)
}

private func orQuad(canvas: DashCanvas, _ x1: Double, _ y1: Double, _ x2: Double, _ y2: Double, _ x3: Double, _ y3: Double, _ x4: Double, _ y4: Double, _ fill: DashColor) {
    let path = DashPath()
    path.moveTo(x1, y1)
    path.lineTo(x2, y2)
    path.lineTo(x3, y3)
    path.lineTo(x4, y4)
    path.close()
    canvas.fillPath(path: path, color: fill)
}

private func orQuadS(canvas: DashCanvas, _ x1: Double, _ y1: Double, _ x2: Double, _ y2: Double, _ x3: Double, _ y3: Double, _ x4: Double, _ y4: Double, _ fill: DashColor, _ stroke: DashColor, _ sw: Double) {
    let path = DashPath()
    path.moveTo(x1, y1)
    path.lineTo(x2, y2)
    path.lineTo(x3, y3)
    path.lineTo(x4, y4)
    path.close()
    canvas.fillPath(path: path, color: fill)
    canvas.strokePath(path: path, color: stroke, lineWidth: sw, cap: DashLineCap.butt, join: DashLineJoin.miter)
}

private func orHair(canvas: DashCanvas, _ x: Double, _ y: Double, _ w: Double, _ h: Double, _ color: DashColor) {
    canvas.fillRect(rect: DashRect(x: x, y: y, width: w, height: h), color: color)
}



// 齐平分段条（frac 0..1；halo=1 时带柔光底）
private func orSegBarH(canvas: DashCanvas, _ x: Double, _ y: Double, _ w: Double, _ h: Double, _ n: Int, _ frac: Double, _ col: DashColor, _ alpha: Double, _ gap: Double, _ radius: Double, _ halo: Double) {
    if n <= 0 || w <= 1.0 { return }
    let sw = (w - gap * toDouble(n - 1)) / toDouble(n)
    var i = 0
    while i < n {
        let bx = x + toDouble(i) * (sw + gap)
        orPill(canvas, bx, y, sw, h, radius, rgba(28.0, 35.0, 48.0, 0.95 * alpha))
        let f = dClamp(frac * toDouble(n) - toDouble(i), 0.0, 1.0)
        if f > 0.02 {
            let fw = dMax(sw * 0.18, sw * f)
            if halo > 0.01 {
                orPill(canvas, bx - 1.0, y - 1.5, fw + 2.0, h + 3.0, radius + 1.0, withAlpha(col, 0.20 * alpha * halo))
            }
            orPill2(canvas, bx, y, fw, h, radius, withAlpha(col, 0.95 * alpha), withAlpha(lightenColor(col, 0.25), 0.45 * alpha))
        }
        i = i + 1
    }
}

// 斜切分段条（平行四边形）
private func orSegBarSkew(canvas: DashCanvas, _ x: Double, _ y: Double, _ w: Double, _ h: Double, _ n: Int, _ frac: Double, _ col: DashColor, _ alpha: Double, _ sk: Double, _ gap: Double) {
    if n <= 0 || w <= 1.0 { return }
    let sw = (w - gap * toDouble(n - 1) - sk) / toDouble(n)
    var i = 0
    while i < n {
        let bx = x + toDouble(i) * (sw + gap)
        orQuad(canvas, bx + sk, y, bx + sk + sw, y, bx + sw, y + h, bx, y + h, rgba(28.0, 35.0, 48.0, 0.95 * alpha))
        let f = dClamp(frac * toDouble(n) - toDouble(i), 0.0, 1.0)
        if f > 0.02 {
            let fw = sw * f
            orQuadS(canvas, bx + sk, y, bx + sk + fw, y, bx + fw, y + h, bx, y + h, withAlpha(col, 0.95 * alpha), withAlpha(lightenColor(col, 0.3), 0.4 * alpha), 1.0)
        }
        i = i + 1
    }
}

// 中心零位双极条（kw：负=动能回收，正=输出）
private func orBiBarH(canvas: DashCanvas, _ x: Double, _ y: Double, _ w: Double, _ h: Double, _ n: Int, _ zeroIdx: Int, _ kw: Double, _ alpha: Double, _ posCol: DashColor, _ negCol: DashColor, _ gap: Double, _ halo: Double) {
    if n <= 0 || w <= 1.0 { return }
    let sw = (w - gap * toDouble(n - 1)) / toDouble(n)
    var i = 0
    while i < n {
        canvas.fillRect(rect: DashRect(x: x + toDouble(i) * (sw + gap), y: y, width: sw, height: h), color: rgba(26.0, 33.0, 46.0, 0.95 * alpha))
        i = i + 1
    }
    let negN = zeroIdx
    let posN = n - zeroIdx
    if kw < -0.03 {
        let cnt = roundInt(dClamp(-kw / 1.5, 0.0, 1.0) * toDouble(negN))
        var j = 0
        while j < cnt {
            let bx = x + toDouble(zeroIdx - 1 - j) * (sw + gap)
            if halo > 0.01 {
                canvas.fillRect(rect: DashRect(x: bx - 0.6, y: y - 1.5, width: sw + 1.2, height: h + 3.0), color: withAlpha(negCol, 0.20 * alpha * halo))
            }
            canvas.fillRect(rect: DashRect(x: bx, y: y, width: sw, height: h), color: withAlpha(negCol, 0.95 * alpha))
            j = j + 1
        }
    } else {
        let cnt = roundInt(dClamp(kw / 7.2, 0.0, 1.0) * toDouble(posN))
        var j = 0
        while j < cnt {
            let t = toDouble(j) / toDouble(iMax(1, posN - 1))
            let col = mixColor(posCol, rgba(255.0, 255.0, 255.0), 0.10 + 0.50 * t * t)
            let bx = x + toDouble(zeroIdx + j) * (sw + gap)
            if halo > 0.01 {
                canvas.fillRect(rect: DashRect(x: bx - 0.6, y: y - 1.5, width: sw + 1.2, height: h + 3.0), color: withAlpha(col, 0.18 * alpha * halo))
            }
            canvas.fillRect(rect: DashRect(x: bx, y: y, width: sw, height: h), color: withAlpha(col, 0.95 * alpha))
            j = j + 1
        }
    }
    let zx = x + w * (toDouble(zeroIdx) / toDouble(n))
    canvas.fillRect(rect: DashRect(x: zx - 0.7, y: y - 4.0, width: 1.4, height: h + 8.0), color: rgba(230.0, 240.0, 252.0, 0.55 * alpha))
}

// 斜切双极条
private func orBiBarSkew(canvas: DashCanvas, _ x: Double, _ y: Double, _ w: Double, _ h: Double, _ n: Int, _ zeroIdx: Int, _ kw: Double, _ alpha: Double, _ posCol: DashColor, _ negCol: DashColor) {
    if n <= 0 || w <= 1.0 { return }
    let gap = 2.0
    let sk = 4.0
    let sw = (w - gap * toDouble(n - 1) - sk) / toDouble(n)
    var i = 0
    while i < n {
        let bx = x + toDouble(i) * (sw + gap)
        orQuad(canvas, bx + sk, y, bx + sk + sw, y, bx + sw, y + h, bx, y + h, rgba(26.0, 33.0, 46.0, 0.95 * alpha))
        i = i + 1
    }
    let negN = zeroIdx
    let posN = n - zeroIdx
    if kw < -0.03 {
        let cnt = roundInt(dClamp(-kw / 1.5, 0.0, 1.0) * toDouble(negN))
        var j = 0
        while j < cnt {
            let bx = x + toDouble(zeroIdx - 1 - j) * (sw + gap)
            orQuad(canvas, bx + sk, y, bx + sk + sw, y, bx + sw, y + h, bx, y + h, withAlpha(negCol, 0.95 * alpha))
            j = j + 1
        }
    } else {
        let cnt = roundInt(dClamp(kw / 7.2, 0.0, 1.0) * toDouble(posN))
        var j = 0
        while j < cnt {
            let t = toDouble(j) / toDouble(iMax(1, posN - 1))
            let col = mixColor(posCol, rgba(255.0, 255.0, 255.0), 0.10 + 0.40 * t)
            let bx = x + toDouble(zeroIdx + j) * (sw + gap)
            orQuad(canvas, bx + sk, y, bx + sk + sw, y, bx + sw, y + h, bx, y + h, withAlpha(col, 0.95 * alpha))
            j = j + 1
        }
    }
    let zx = x + w * (toDouble(zeroIdx) / toDouble(n))
    canvas.fillRect(rect: DashRect(x: zx - 0.7, y: y - 4.0, width: 1.4, height: h + 8.0), color: rgba(230.0, 240.0, 252.0, 0.55 * alpha))
}


// ============================================================================
// OUTRUN — 霓虹网格（1980s 合成波 · 条纹夕阳 + 透视网格 · 时速永远右锚）
// 文本 y 一律是字高中心（宿主 drawText: baseline = y + capH * 0.5）
// ============================================================================

private func orHash(_ i: Int) -> Double {
    let v = dSin(toDouble(i) * 12.9898 + 4.1414) * 43758.5453
    return v - toDouble(floorInt(v))
}

private func orFrac(_ x: Double) -> Double {
    return x - toDouble(floorInt(x))
}

private func orSqrt(_ v: Double) -> Double {
    if v <= 0.0 { return 0.0 }
    var x = v > 1.0 ? v : 1.0
    var i = 0
    while i < 8 {
        x = 0.5 * (x + v / x)
        i = i + 1
    }
    return x
}

// 霓虹 7 档主色：P 冰紫 / H·N 青 / R 橙 / ASSIST 银 / ECO 薄荷 / STREET 洋红 / SPORT 炽红
private func orNeon(_ mode: Int) -> DashColor {
    if mode == -2 { return rgba(148.0, 168.0, 192.0) }
    if mode == 0 || mode == 5 { return rgba(95.0, 246.0, 255.0) }
    if mode == -1 { return rgba(255.0, 154.0, 60.0) }
    if mode == 1 { return rgba(196.0, 204.0, 224.0) }
    if mode == 2 { return rgba(60.0, 240.0, 190.0) }
    if mode == 4 { return rgba(255.0, 32.0, 62.0) }
    return rgba(255.0, 45.0, 149.0)
}

private func orTwoLine(_ mode: Int) -> Bool {
    return mode == 4 || mode == 0
}

private func orWord(_ mode: Int, _ which: Int) -> String {
    if mode == 4 { return which == 0 ? "ZEEHO" : "SPORT" }
    if mode == 0 { return which == 0 ? "HILL" : "HOLD" }
    return orName(mode)
}

private func orGearCode(_ mode: Int, _ raw: Int) -> String {
    if mode == -2 { return "GEAR P" }
    if mode == 0 { return "GEAR H" }
    if mode == 5 { return "GEAR N" }
    if mode == -1 { return "GEAR R" }
    return "GEAR 0\(raw)"
}

private func orLockLabel(_ mode: Int) -> String {
    if mode == -2 { return "PARK · LOCKED" }
    if mode == 0 { return "HILL HOLD" }
    if mode == -1 { return "REVERSE" }
    if mode == 5 { return "NEUTRAL" }
    return ""
}

private func orGlyph(_ s: TelemetrySnapshot, _ mode: Int) -> String {
    let l = orLetter(mode)
    if l != "" { return l }
    return dashboardSpeedText(s)
}

private func orRangeText(_ s: TelemetrySnapshot) -> String {
    if let rk = s.vehicleRangeKm { return "\(fmt0(rk)) km" }
    return "-- km"
}

private func orVoltText(_ ctx: DashThemeContext) -> String {
    if let vt = ctx.battery.voltageText { return vt }
    return "--"
}

private func orPowerText(_ kw: Double) -> String {
    let a = dAbs(kw)
    let num = a >= 10.0 ? fmt0(a) : fmt1(a)
    if kw < -0.03 { return "-\(num) kW" }
    return "\(num) kW"
}

// 圆角卡片（DashPath.addRoundedRect）
private func orPanel(canvas: DashCanvas, _ x: Double, _ y: Double, _ w: Double, _ h: Double, _ r: Double, _ fill: DashColor, _ stroke: DashColor, _ sw: Double) {
    let path = DashPath()
    path.addRoundedRect(DashRect(x: x, y: y, width: w, height: h), r)
    canvas.fillPath(path: path, color: fill)
    canvas.strokePath(path: path, color: stroke, lineWidth: sw, cap: DashLineCap.butt, join: DashLineJoin.round)
}

private func orRidge(canvas: DashCanvas, _ x1: Double, _ y1: Double, _ x2: Double, _ y2: Double, _ x3: Double, _ y3: Double, _ fill: DashColor, _ stroke: DashColor, _ lw: Double) {
    let path = DashPath()
    path.moveTo(x1, y1)
    path.lineTo(x2, y2)
    path.lineTo(x3, y3)
    path.close()
    canvas.fillPath(path: path, color: fill)
    canvas.strokePath(path: path, color: stroke, lineWidth: lw, cap: DashLineCap.butt, join: DashLineJoin.round)
}

// 条纹夕阳（只画地平线以上的半圆：48 条水平分带 + 4 道经典切口）
private func orSun(canvas: DashCanvas, _ cx: Double, _ cy: Double, _ r: Double, _ accent: DashColor) {
    let bh = r / 48.0
    var i = 0
    while i < 48 {
        let yy = cy - r + toDouble(i) * bh
        let dy = (yy + bh * 0.5 - cy) / r
        let hw = r * orSqrt(1.0 - dy * dy) * 1.012
        let tt = (yy - (cy - r)) / r
        var col = rgba(255.0, 228.0, 92.0)
        if tt < 0.5 {
            col = mixColor(rgba(255.0, 228.0, 92.0), rgba(255.0, 154.0, 60.0), dClamp(tt / 0.5, 0.0, 1.0))
        } else {
            col = mixColor(rgba(255.0, 154.0, 60.0), rgba(255.0, 45.0, 149.0), dClamp((tt - 0.5) / 0.5, 0.0, 1.0))
        }
        canvas.fillRect(rect: DashRect(x: cx - hw, y: yy, width: hw * 2.0, height: bh + 0.8), color: mixColor(col, accent, 0.45))
        i = i + 1
    }
    var k = 0
    while k < 4 {
        var syF = 0.60
        var shF = 0.060
        if k == 1 {
            syF = 0.70
            shF = 0.082
        } else if k == 2 {
            syF = 0.80
            shF = 0.104
        } else if k == 3 {
            syF = 0.885
            shF = 0.128
        }
        let y0 = cy - r + r * syF
        let sh = r * shF
        let dy2 = (y0 + sh * 0.5 - cy) / r
        let hw2 = r * orSqrt(1.0 - dy2 * dy2) * 1.02
        canvas.fillRect(rect: DashRect(x: cx - hw2, y: y0, width: hw2 * 2.0, height: sh), color: rgba(26.0, 7.0, 46.0))
        k = k + 1
    }
}

// 背景：天空渐变 + 星点 + 夕阳 + 青色山脊 + 透视网格地面 + 视平线
private func orBackground(canvas: DashCanvas, _ t: Double, _ nm: Double, _ sf: Double, _ lean: Double, _ accent: DashColor) {
    canvas.fillLinearGradient(
        rect: DashRect(x: 0.0, y: 0.0, width: 1024.0, height: 248.0),
        x1: 0.0, y1: 0.0, x2: 0.0, y2: 248.0,
        colors: [rgba(6.0, 2.0, 15.0), rgba(27.0, 7.0, 51.0), rgba(58.0, 12.0, 68.0)],
        locations: [0.0, 0.55, 1.0]
    )
    // 星空（40 颗，随 t 闪烁）
    var i = 0
    while i < 40 {
        let sx = orFrac(dSin(toDouble(i) * 3.17 + 1.3) * 43.1) * 1024.0
        let sy = 10.0 + orFrac(dSin(toDouble(i) * 5.31 + 2.1) * 17.7) * 220.0
        let sr = 0.9 + orFrac(dSin(toDouble(i) * 7.73 + 0.4) * 91.3) * 1.3
        let tw = 0.28 + 0.45 * orHash(i) + 0.22 * dSin(t * (0.9 + orHash(i + 9) * 1.8) + toDouble(i) * 1.7)
        canvas.fillCircle(cx: sx, cy: sy, radius: sr, color: rgba(255.0, 240.0, 255.0, dClamp(tw, 0.0, 1.0)))
        i = i + 1
    }
    // 夕阳余晖
    canvas.drawRadialGradient(
        cx: 430.0, cy: 244.0, radius: 250.0,
        colors: [withAlpha(accent, 0.30 + 0.24 * nm), withAlpha(accent, 0.14), withAlpha(accent, 0.0)],
        locations: [0.0, 0.55, 1.0]
    )
    orSun(canvas, 430.0, 248.0, 142.0, accent)
    // 青色霓虹山脊（地平线右侧三座）
    let ridgeFill = rgba(18.0, 4.0, 32.0, 0.97)
    let ridgeStroke = withAlpha(accent, 0.72)
    orRidge(canvas, 560.0, 248.0, 640.0, 162.0, 720.0, 248.0, ridgeFill, ridgeStroke, 1.6)
    orRidge(canvas, 690.0, 248.0, 772.0, 186.0, 854.0, 248.0, ridgeFill, ridgeStroke, 1.6)
    orRidge(canvas, 860.0, 248.0, 912.0, 204.0, 964.0, 248.0, ridgeFill, ridgeStroke, 1.6)
    // 地面
    canvas.fillLinearGradient(
        rect: DashRect(x: 0.0, y: 248.0, width: 1024.0, height: 232.0),
        x1: 0.0, y1: 248.0, x2: 0.0, y2: 480.0,
        colors: [rgba(30.0, 7.0, 48.0), rgba(10.0, 3.0, 20.0)],
        locations: [0.0, 1.0]
    )
    // 横向网格线（随车速 / 氮气滚动加速，向观察者推进）
    let gs = 0.075 + 0.15 * sf + 0.30 * nm
    var j = 0
    while j < 12 {
        let p = orFrac(toDouble(j) / 12.0 + t * gs)
        if p >= 0.03 {
            let pp = p * p * (0.62 + 0.38 * p)
            let yy = 248.0 + 232.0 * pp
            let a = dClamp((0.16 + 0.56 * p) * (0.85 + 0.35 * nm), 0.0, 1.0)
            canvas.fillRect(rect: DashRect(x: 0.0, y: yy, width: 1024.0, height: 0.9 + 1.9 * p), color: withAlpha(accent, a))
        }
        j = j + 1
    }
    // 纵向网格线（消失点随倾角左右偏移 = 压弯时地面轻摆）
    let vpx = 512.0 + lean * 1.0
    var k = 0
    while k <= 12 {
        let xb = 512.0 + (toDouble(k) - 6.0) * 176.0
        canvas.drawLine(x1: vpx, y1: 248.0, x2: xb, y2: 480.0, color: withAlpha(accent, 0.46 + 0.20 * nm), width: 1.5, cap: DashLineCap.butt)
        k = k + 1
    }
    // 视平线光带
    canvas.fillRect(rect: DashRect(x: 0.0, y: 240.0, width: 1024.0, height: 14.0), color: withAlpha(accent, 0.20 + 0.12 * nm))
    canvas.fillRect(rect: DashRect(x: 0.0, y: 246.6, width: 1024.0, height: 2.8), color: withAlpha(accent, 0.95))
    canvas.fillRect(rect: DashRect(x: 0.0, y: 247.4, width: 1024.0, height: 1.0), color: rgba(255.0, 240.0, 255.0, 0.55))
}

// 封面：宿主动态专辑封面优先，否则画一张迷你“夕阳 + 网格”占位
private func orCover(canvas: DashCanvas, _ s: TelemetrySnapshot, _ x: Double, _ y: Double, _ sz: Double, _ alpha: Double, _ accent: DashColor) {
    if s.mediaHasArt {
        canvas.drawImage(name: "__media_album_art", cx: x + sz * 0.5, cy: y + sz * 0.5, width: sz, height: sz, alpha: alpha)
        return
    }
    canvas.fillLinearGradient(
        rect: DashRect(x: x, y: y, width: sz, height: sz),
        x1: 0.0, y1: y, x2: 0.0, y2: y + sz,
        colors: [rgba(26.0, 7.0, 51.0, alpha), rgba(58.0, 12.0, 68.0, alpha)],
        locations: [0.0, 1.0]
    )
    orSun(canvas, x + sz * 0.5, y + sz * 0.72, sz * 0.30, accent)
    canvas.fillRect(rect: DashRect(x: x, y: y + sz * 0.72, width: sz, height: sz * 0.28), color: rgba(18.0, 4.0, 31.0, alpha))
    var k = 0
    while k <= 4 {
        let xb = x + sz * (0.5 + (toDouble(k) - 2.0) * 0.26)
        canvas.drawLine(x1: x + sz * 0.5, y1: y + sz * 0.72, x2: xb, y2: y + sz, color: withAlpha(accent, 0.80 * alpha), width: 1.0, cap: DashLineCap.butt)
        k = k + 1
    }
    canvas.drawLine(x1: x, y1: y + sz * 0.84, x2: x + sz, y2: y + sz * 0.84, color: withAlpha(accent, 0.80 * alpha), width: 1.0, cap: DashLineCap.butt)
    let bc = withAlpha(accent, 0.55 * alpha)
    canvas.drawLine(x1: x, y1: y, x2: x + sz, y2: y, color: bc, width: 1.2, cap: DashLineCap.butt)
    canvas.drawLine(x1: x, y1: y + sz, x2: x + sz, y2: y + sz, color: bc, width: 1.2, cap: DashLineCap.butt)
    canvas.drawLine(x1: x, y1: y, x2: x, y2: y + sz, color: bc, width: 1.2, cap: DashLineCap.butt)
    canvas.drawLine(x1: x + sz, y1: y, x2: x + sz, y2: y + sz, color: bc, width: 1.2, cap: DashLineCap.butt)
}

// 巨型铬金速度数字（右对齐锚定 · 骑行 330 / 音乐 90% = 297）
private func orNumeral(canvas: DashCanvas, _ s: TelemetrySnapshot, _ mode: Int, _ accent: DashColor, _ mx: Double, _ t: Double, _ nm: Double) {
    let glyph = orGlyph(s, mode)
    let lock = glyph == "P" || glyph == "H" || glyph == "R" || glyph == "N"
    var size = 330.0
    if strLen(glyph) >= 3 {
        size = 248.0
    } else if lock {
        size = 356.0
    }
    size = size * dLerp(1.0, 0.9, mx)
    let cy = dLerp(206.0, 204.0, mx)
    let nx = 956.0 + dSin(t * 72.0) * 2.6 * nm
    let lcol = withAlpha(accent, 0.95)
    let lglow = withAlpha(accent, 0.65)
    let label = orLockLabel(mode)
    if label != "" {
        canvas.drawText(text: label, x: 982.0, y: dLerp(354.0, 348.0, mx), size: dLerp(22.0, 20.0, mx), weight: DashFontWeight.bold, color: lcol, align: DashTextAlign.right, glowColor: lglow, kern: dLerp(8.0, 7.0, mx))
    } else {
        canvas.drawText(text: "KM/H", x: 982.0, y: dLerp(354.0, 348.0, mx), size: dLerp(22.0, 20.0, mx), weight: DashFontWeight.bold, color: lcol, align: DashTextAlign.right, glowColor: lglow, kern: dLerp(8.0, 7.0, mx))
    }
    // 氮气：铬字青/品红双色散
    if nm > 0.01 {
        let off = 6.5 * nm
        canvas.drawText(text: glyph, x: nx - off, y: cy, size: size, weight: DashFontWeight.heavy, color: rgba(95.0, 246.0, 255.0, 0.60 * nm), align: DashTextAlign.right, skew: 0.14, kern: -0.015 * size)
        canvas.drawText(text: glyph, x: nx + off, y: cy, size: size, weight: DashFontWeight.heavy, color: rgba(255.0, 45.0, 149.0, 0.60 * nm), align: DashTextAlign.right, skew: 0.14, kern: -0.015 * size)
    }
    canvas.drawGradientText(
        text: glyph, x: nx, y: cy, size: size,
        colors: [rgba(255.0, 255.0, 255.0), mixColor(accent, rgba(255.0, 255.0, 255.0), 0.35), accent, mixColor(accent, rgba(255.0, 210.0, 74.0), 0.30)],
        glowColor: withAlpha(accent, 0.45 + 0.45 * nm),
        skew: 0.14, align: DashTextAlign.right, kern: -0.015 * size, horizontal: false
    )
}

// 骑行态左栏：GEAR 标签 + 斜体档位大字 + 4 格斜切档位条 + 数据卡
private func orRidingLeft(
    canvas: DashCanvas,
    ctx: DashThemeContext,
    s: TelemetrySnapshot,
    mode: Int,
    accent: DashColor,
    gearName: String,
    gearRaw: Int,
    kw: Double,
    isRegen: Bool,
    alpha: Double
) {
    if alpha <= 0.01 { return }
    canvas.setFontDesign(design: DashFontDesign.mecha)
    let x0 = 48.0
    let two = orTwoLine(mode)
    let paper = rgba(245.0, 240.0, 255.0, alpha)
    canvas.drawText(text: orGearCode(mode, gearRaw), x: x0, y: 88.0, size: 18.0, weight: DashFontWeight.bold, color: withAlpha(accent, alpha), align: DashTextAlign.left, glowColor: withAlpha(accent, 0.55 * alpha), kern: 4.0)
    if two {
        canvas.drawText(text: orWord(mode, 0), x: x0 - 2.0, y: 120.0, size: 50.0, weight: DashFontWeight.heavy, color: withAlpha(accent, alpha), align: DashTextAlign.left, glowColor: withAlpha(accent, 0.75 * alpha), skew: 0.16)
        canvas.drawText(text: orWord(mode, 1), x: x0 - 2.0, y: 170.0, size: 50.0, weight: DashFontWeight.heavy, color: withAlpha(accent, alpha), align: DashTextAlign.left, glowColor: withAlpha(accent, 0.75 * alpha), skew: 0.16)
    } else {
        let gl = strLen(gearName)
        let ns = gl >= 7 ? 58.0 : 66.0
        canvas.drawText(text: gearName, x: x0 - 2.0, y: 150.0, size: ns, weight: DashFontWeight.heavy, color: withAlpha(accent, alpha), align: DashTextAlign.left, glowColor: withAlpha(accent, 0.75 * alpha), skew: 0.16)
    }
    // 4 格斜切档位条（正向档点亮当前档）
    let lit = (mode >= 1 && mode <= 4) ? mode - 1 : -1
    var i = 0
    while i < 4 {
        let bx = x0 + toDouble(i) * 78.0
        let by = 204.0
        let bw = 58.0
        let bh = 10.0
        let sk = 3.4
        let bar = DashPath()
        bar.moveTo(bx + sk, by)
        bar.lineTo(bx + bw + sk, by)
        bar.lineTo(bx + bw, by + bh)
        bar.lineTo(bx, by + bh)
        bar.close()
        if i == lit {
            canvas.fillPath(path: bar, color: withAlpha(accent, alpha))
            canvas.fillRect(rect: DashRect(x: bx - 2.0, y: by + bh + 4.0, width: bw + 2.0, height: 2.0), color: withAlpha(accent, 0.35 * alpha))
        } else {
            canvas.fillPath(path: bar, color: rgba(61.0, 34.0, 88.0, 0.95 * alpha))
        }
        i = i + 1
    }
    // 数据卡
    let cx0 = 44.0
    let cy0 = 252.0
    orPanel(canvas, cx0, cy0, 354.0, 186.0, 7.0, rgba(9.0, 3.0, 20.0, 0.80 * alpha), rgba(255.0, 45.0, 149.0, 0.42 * alpha), 1.3)
    canvas.fillRect(rect: DashRect(x: cx0 + 12.0, y: cy0 - 1.5, width: 46.0, height: 3.0), color: withAlpha(accent, 0.95 * alpha))
    let low = ctx.battery.hasData && (ctx.battery.percent ?? 0.0) <= 15.0
    let pct = ctx.battery.hasData ? ctx.battery.percentText : "--"
    let cyan = rgba(95.0, 246.0, 255.0, alpha)
    let red = rgba(255.0, 72.0, 88.0, alpha)
    let grn = rgba(70.0, 238.0, 158.0, alpha)
    let lab = rgba(255.0, 155.0, 233.0, 0.88 * alpha)
    canvas.drawText(text: "BATTERY", x: 62.0, y: 278.0, size: 15.5, weight: DashFontWeight.bold, color: lab, align: DashTextAlign.left, kern: 2.0)
    canvas.drawText(text: pct, x: 382.0, y: 278.0, size: 20.0, weight: DashFontWeight.bold, color: low ? red : cyan, align: DashTextAlign.right)
    canvas.drawText(text: "RANGE", x: 62.0, y: 310.5, size: 15.5, weight: DashFontWeight.bold, color: lab, align: DashTextAlign.left, kern: 2.0)
    canvas.drawText(text: orRangeText(s), x: 382.0, y: 310.5, size: 20.0, weight: DashFontWeight.bold, color: cyan, align: DashTextAlign.right)
    canvas.drawText(text: "POWER", x: 62.0, y: 343.0, size: 15.5, weight: DashFontWeight.bold, color: lab, align: DashTextAlign.left, kern: 2.0)
    canvas.drawText(text: orPowerText(kw), x: 382.0, y: 343.0, size: 20.0, weight: DashFontWeight.bold, color: isRegen ? grn : cyan, align: DashTextAlign.right)
    canvas.drawText(text: "VOLT", x: 62.0, y: 375.5, size: 15.5, weight: DashFontWeight.bold, color: lab, align: DashTextAlign.left, kern: 2.0)
    canvas.drawText(text: orVoltText(ctx), x: 382.0, y: 375.5, size: 20.0, weight: DashFontWeight.bold, color: cyan, align: DashTextAlign.right)
    canvas.drawText(text: "TRIP", x: 62.0, y: 408.0, size: 15.5, weight: DashFontWeight.bold, color: lab, align: DashTextAlign.left, kern: 2.0)
    canvas.drawText(text: "\(fmt1(s.displayedTripDistanceKm)) km", x: 382.0, y: 408.0, size: 20.0, weight: DashFontWeight.bold, color: cyan, align: DashTextAlign.right)
}

// 音乐态左紧凑条：电量% / 续航 km / 功率 / 电压 / 行程 / 信号律动 / 时钟
private func orMusicStrip(
    canvas: DashCanvas,
    ctx: DashThemeContext,
    s: TelemetrySnapshot,
    mode: Int,
    accent: DashColor,
    gearName: String,
    gearRaw: Int,
    kw: Double,
    isRegen: Bool,
    t: Double,
    alpha: Double
) {
    let lx = 32.0
    let ly = 30.0
    let xl = 48.0
    let xr = 214.0
    orPanel(canvas, lx, ly, 196.0, 422.0, 10.0, rgba(8.0, 3.0, 18.0, 0.78 * alpha), rgba(255.0, 45.0, 149.0, 0.32 * alpha), 1.2)
    canvas.fillRect(rect: DashRect(x: lx + 1.0, y: ly, width: 194.0, height: 3.0), color: withAlpha(accent, 0.95 * alpha))
    canvas.setFontDesign(design: DashFontDesign.mecha)
    let paper = rgba(245.0, 240.0, 255.0, alpha)
    let mut = rgba(176.0, 122.0, 184.0, 0.95 * alpha)
    let cyan = rgba(95.0, 246.0, 255.0, 0.92 * alpha)
    let two = orTwoLine(mode)
    let low = ctx.battery.hasData && (ctx.battery.percent ?? 0.0) <= 15.0
    let pct = ctx.battery.hasData ? ctx.battery.percentText : "--"

    canvas.drawText(text: orGearCode(mode, gearRaw), x: xl, y: 58.0, size: 12.0, weight: DashFontWeight.bold, color: withAlpha(accent, alpha), align: DashTextAlign.left, kern: 2.5)
    canvas.drawText(text: gearName, x: xl, y: 82.0, size: two ? 13.5 : 17.0, weight: DashFontWeight.heavy, color: paper, align: DashTextAlign.left, glowColor: withAlpha(accent, 0.55 * alpha), skew: 0.12, kern: two ? 0.4 : 0.0)
    canvas.fillRect(rect: DashRect(x: xl, y: 95.0, width: xr - xl, height: 1.0), color: rgba(120.0, 60.0, 150.0, 0.45 * alpha))
    canvas.drawText(text: "BATTERY", x: xl, y: 113.0, size: 11.5, weight: DashFontWeight.bold, color: mut, align: DashTextAlign.left, kern: 2.0)
    canvas.drawText(text: pct, x: xl - 2.0, y: 148.0, size: 38.0, weight: DashFontWeight.heavy, color: low ? rgba(255.0, 72.0, 88.0, alpha) : paper, align: DashTextAlign.left)
    canvas.setFontDesign(design: DashFontDesign.standard)
    canvas.drawText(text: "续航 \(orRangeText(s))", x: xl, y: 174.0, size: 13.0, weight: DashFontWeight.medium, color: cyan, align: DashTextAlign.left)
    canvas.setFontDesign(design: DashFontDesign.mecha)
    canvas.fillRect(rect: DashRect(x: xl, y: 188.0, width: xr - xl, height: 1.0), color: rgba(120.0, 60.0, 150.0, 0.45 * alpha))
    canvas.drawText(text: "POWER", x: xl, y: 206.0, size: 11.5, weight: DashFontWeight.bold, color: mut, align: DashTextAlign.left, kern: 2.0)
    canvas.drawText(text: orPowerText(kw), x: xl, y: 230.0, size: 20.0, weight: DashFontWeight.bold, color: isRegen ? rgba(70.0, 238.0, 158.0, alpha) : paper, align: DashTextAlign.left)
    canvas.drawText(text: "VOLT", x: xl, y: 254.0, size: 11.5, weight: DashFontWeight.bold, color: mut, align: DashTextAlign.left, kern: 2.0)
    canvas.drawText(text: orVoltText(ctx), x: xl, y: 273.0, size: 14.5, weight: DashFontWeight.bold, color: cyan, align: DashTextAlign.left)
    canvas.drawText(text: "TRIP", x: xl, y: 297.0, size: 11.5, weight: DashFontWeight.bold, color: mut, align: DashTextAlign.left, kern: 2.0)
    canvas.drawText(text: "\(fmt1(s.displayedTripDistanceKm)) km", x: xl, y: 316.0, size: 14.5, weight: DashFontWeight.bold, color: cyan, align: DashTextAlign.left)
    // 信号律动条（6 根）
    canvas.drawText(text: "SIGNAL", x: xl, y: 342.0, size: 11.5, weight: DashFontWeight.bold, color: mut, align: DashTextAlign.left, kern: 2.0)
    var i = 0
    while i < 6 {
        let eh = 6.0 + 24.0 * dAbs(dSin(t * 3.4 + toDouble(i) * 1.1)) * (0.55 + 0.45 * dAbs(dSin(toDouble(i) * 1.7 + 0.4)))
        canvas.fillRect(rect: DashRect(x: xl + toDouble(i) * 13.0, y: 396.0 - eh, width: 8.0, height: eh), color: withAlpha(mixColor(accent, rgba(95.0, 246.0, 255.0), toDouble(i) / 5.0), 0.86 * alpha))
        i = i + 1
    }
    canvas.drawText(text: "OUTRUN 86", x: xl, y: 420.0, size: 11.0, weight: DashFontWeight.bold, color: rgba(255.0, 45.0, 149.0, 0.75 * alpha), align: DashTextAlign.left, kern: 3.0)
    canvas.drawText(text: snapshotClockText(s), x: xl, y: 442.0, size: 18.0, weight: DashFontWeight.bold, color: paper, align: DashTextAlign.left, kern: 1.5)
}

// 音乐态中栏：封面 + 歌名 + 霓虹大字歌词 + 进度
private func orMusicLyric(
    canvas: DashCanvas,
    ctx: DashThemeContext,
    s: TelemetrySnapshot,
    accent: DashColor,
    alpha: Double
) {
    let mx0 = 236.0
    let my0 = 30.0
    orPanel(canvas, mx0, my0, 362.0, 300.0, 10.0, rgba(10.0, 3.0, 24.0, 0.94 * alpha), rgba(95.0, 246.0, 255.0, 0.30 * alpha), 1.2)
    canvas.fillRect(rect: DashRect(x: mx0 + 16.0, y: my0, width: 52.0, height: 3.0), color: rgba(95.0, 246.0, 255.0, 0.85 * alpha))
    let lx0 = 252.0
    let lx1 = 582.0
    orCover(canvas, s, lx0, 46.0, 84.0, alpha, accent)
    canvas.setFontDesign(design: DashFontDesign.mecha)
    canvas.drawText(text: "NOW PLAYING", x: lx0 + 98.0, y: 62.0, size: 10.5, weight: DashFontWeight.bold, color: rgba(255.0, 107.0, 214.0, alpha), align: DashTextAlign.left, kern: 2.5)
    canvas.setFontDesign(design: DashFontDesign.standard)
    let titleRaw = strLen(s.mediaAlbum) > 0 ? s.mediaAlbum : (strLen(s.mediaTitle) > 0 ? s.mediaTitle : s.mediaArtist)
    let titleLine = strWrapLine(titleRaw, 22, 0)
    let artistLine = strWrapLine(s.mediaArtist, 28, 0)
    if strLen(titleLine) > 0 {
        canvas.drawText(text: titleLine, x: lx0 + 98.0, y: 84.0, size: 16.0, weight: DashFontWeight.bold, color: rgba(245.0, 240.0, 255.0, alpha), align: DashTextAlign.left, kern: 0.3)
    }
    if strLen(artistLine) > 0 {
        canvas.drawText(text: artistLine, x: lx0 + 98.0, y: 104.0, size: 11.5, weight: DashFontWeight.medium, color: rgba(186.0, 170.0, 214.0, 0.90 * alpha), align: DashTextAlign.left, kern: 0.3)
    }
    let prev = ctx.fx.previousMediaTitle
    if strLen(prev) > 0 {
        canvas.drawText(text: strWrapLine(prev, 30, 0), x: lx0, y: 158.0, size: 13.5, weight: DashFontWeight.medium, color: rgba(170.0, 150.0, 200.0, 0.55 * alpha), align: DashTextAlign.left, kern: 0.4)
    }
    let lyric = strLen(ctx.fx.currentMediaTitle) > 0 ? ctx.fx.currentMediaTitle : s.mediaTitle
    let fade = smoothstep(dClamp(ctx.fx.mediaLyricElapsedSec / 0.40, 0.0, 1.0))
    let dy = (1.0 - fade) * 12.0
    let la = alpha * (0.2 + 0.8 * fade)
    let line0 = strWrapLine(lyric, 18, 0)
    let line1 = strWrapLine(lyric, 18, 1)
    if strLen(line0) > 0 {
        canvas.drawText(text: line0, x: lx0, y: 206.0 + dy, size: 28.0, weight: DashFontWeight.bold, color: rgba(245.0, 240.0, 255.0, la), align: DashTextAlign.left, kern: 0.5, glowColor: rgba(95.0, 246.0, 255.0, 0.45 * la))
    }
    if strLen(line1) > 0 {
        canvas.drawText(text: line1, x: lx0, y: 244.0 + dy, size: 28.0, weight: DashFontWeight.bold, color: rgba(245.0, 240.0, 255.0, la), align: DashTextAlign.left, kern: 0.5, glowColor: rgba(95.0, 246.0, 255.0, 0.45 * la))
    }
    canvas.setFontDesign(design: DashFontDesign.mecha)
    canvas.fillRect(rect: DashRect(x: lx0, y: 270.0, width: 58.0 * fade, height: 3.0), color: withAlpha(accent, alpha))
    let prog = dClamp(s.mediaProgress, 0.0, 1.0)
    canvas.fillRect(rect: DashRect(x: lx0, y: 290.0, width: lx1 - lx0, height: 2.0), color: rgba(70.0, 40.0, 100.0, 0.9 * alpha))
    if prog > 0.004 {
        canvas.fillRect(rect: DashRect(x: lx0, y: 290.0, width: (lx1 - lx0) * prog, height: 2.0), color: withAlpha(accent, alpha))
    }
    canvas.drawText(text: orFmtMMSS(s.mediaDurationSec * prog), x: lx0, y: 312.0, size: 11.0, weight: DashFontWeight.medium, color: rgba(176.0, 122.0, 184.0, 0.95 * alpha), align: DashTextAlign.left, kern: 0.6)
    canvas.drawText(text: orFmtMMSS(s.mediaDurationSec), x: lx1, y: 312.0, size: 11.0, weight: DashFontWeight.medium, color: rgba(176.0, 122.0, 184.0, 0.95 * alpha), align: DashTextAlign.right, kern: 0.6)
}

// SPORT 切档过场（1.20s：霓虹百叶合拢 → 夕阳下的 ZEEHO SPORT 铬字 + 重影收敛 → 百叶退场）
private func orCinema(canvas: DashCanvas, _ s: Double) {
    let cA = rgba(255.0, 45.0, 149.0)
    let cB = rgba(95.0, 246.0, 255.0)
    canvas.setFontDesign(design: DashFontDesign.mecha)
    if s < 0.26 {
        let p1 = smoothstep(dClamp(s / 0.26, 0.0, 1.0))
        let w = 1024.0 * p1
        var i = 0
        while i < 7 {
            let yy = toDouble(i) * (480.0 / 7.0)
            if i % 2 == 0 {
                canvas.fillRect(rect: DashRect(x: 0.0, y: yy, width: w, height: 480.0 / 7.0 + 0.6), color: cA)
            } else {
                canvas.fillRect(rect: DashRect(x: 1024.0 - w, y: yy, width: w, height: 480.0 / 7.0 + 0.6), color: cB)
            }
            i = i + 1
        }
    } else if s < 0.86 {
        canvas.fillRect(rect: DashRect(x: 0.0, y: 0.0, width: 1024.0, height: 480.0), color: rgba(12.0, 3.0, 26.0))
        let pp = (s - 0.26) / 0.60
        let conv = smoothstep(dClamp(pp / 0.75, 0.0, 1.0))
        canvas.drawRadialGradient(cx: 190.0, cy: 322.0, radius: 240.0, colors: [rgba(255.0, 170.0, 110.0, 0.42), rgba(255.0, 45.0, 149.0, 0.0)], locations: [0.0, 1.0])
        orSun(canvas, 190.0, 322.0, 132.0, rgba(255.0, 32.0, 62.0))
        canvas.fillRect(rect: DashRect(x: 0.0, y: 322.0, width: 1024.0, height: 158.0), color: rgba(18.0, 4.0, 31.0))
        canvas.fillRect(rect: DashRect(x: 0.0, y: 320.5, width: 1024.0, height: 2.6), color: rgba(255.0, 45.0, 149.0, 0.9))
        var j = 0
        while j < 4 {
            let pj = toDouble(j + 1) / 4.0
            let yy = 322.0 + 158.0 * pj * pj
            canvas.fillRect(rect: DashRect(x: 0.0, y: yy, width: 1024.0, height: 1.0 + toDouble(j) * 0.5), color: rgba(255.0, 45.0, 149.0, 0.26 + 0.10 * toDouble(j)))
            j = j + 1
        }
        var k = 0
        while k <= 10 {
            let xb = 512.0 + (toDouble(k) - 5.0) * 150.0
            canvas.drawLine(x1: 512.0, y1: 322.0, x2: xb, y2: 480.0, color: rgba(255.0, 45.0, 149.0, 0.5), width: 1.4, cap: DashLineCap.butt)
            k = k + 1
        }
        let amp = dLerp(30.0, 0.0, conv)
        let jit = dSin(s * 58.0) * amp * 0.22
        let sc = dLerp(1.05, 1.0, smoothstep(dClamp(pp / 0.45, 0.0, 1.0)))
        let ghostA = 0.75 * (1.0 - conv * 0.9)
        canvas.save()
        canvas.translate(dx: 612.0, dy: 240.0)
        canvas.scale(sx: sc, sy: sc)
        canvas.translate(dx: -612.0, dy: -240.0)
        if ghostA > 0.02 {
            canvas.drawText(text: "ZEEHO", x: 612.0 + amp + jit, y: 136.0, size: 106.0, weight: DashFontWeight.heavy, color: rgba(95.0, 246.0, 255.0, ghostA), align: DashTextAlign.center, skew: 0.16)
            canvas.drawText(text: "SPORT", x: 612.0 - amp + jit, y: 244.0, size: 148.0, weight: DashFontWeight.heavy, color: rgba(255.0, 45.0, 149.0, ghostA), align: DashTextAlign.center, skew: 0.16)
        }
        canvas.drawGradientText(
            text: "ZEEHO", x: 612.0, y: 136.0, size: 106.0,
            colors: [rgba(255.0, 255.0, 255.0), rgba(184.0, 246.0, 255.0), rgba(95.0, 246.0, 255.0)],
            glowColor: rgba(95.0, 246.0, 255.0, 0.75), skew: 0.16, align: DashTextAlign.center, kern: -2.0, horizontal: false
        )
        canvas.drawGradientText(
            text: "SPORT", x: 612.0, y: 244.0, size: 148.0,
            colors: [rgba(255.0, 228.0, 92.0), rgba(255.0, 154.0, 60.0), rgba(255.0, 45.0, 149.0), rgba(255.0, 45.0, 149.0)],
            glowColor: rgba(255.0, 45.0, 149.0, 0.85), skew: 0.16, align: DashTextAlign.center, kern: -2.0, horizontal: false
        )
        canvas.restore()
        canvas.drawText(text: "GEAR 04 · ZEEHO SPORT", x: 612.0, y: 442.0, size: 15.0, weight: DashFontWeight.bold, color: rgba(95.0, 246.0, 255.0, 0.95), align: DashTextAlign.center, glowColor: rgba(95.0, 246.0, 255.0, 0.45), kern: 6.0)
        canvas.drawText(text: "OUTRUN · OVERDRIVE", x: 512.0, y: 36.0, size: 12.5, weight: DashFontWeight.bold, color: rgba(255.0, 107.0, 214.0, 0.9), align: DashTextAlign.center, kern: 8.0)
    } else {
        let p3 = smoothstep(dClamp((s - 0.86) / 0.34, 0.0, 1.0))
        let w = 1024.0 * (1.0 - p3)
        var i = 0
        while i < 7 {
            let yy = toDouble(i) * (480.0 / 7.0)
            if i % 2 == 0 {
                canvas.fillRect(rect: DashRect(x: 0.0, y: yy, width: w, height: 480.0 / 7.0 + 0.6), color: cA)
            } else {
                canvas.fillRect(rect: DashRect(x: 1024.0 - w, y: yy, width: w, height: 480.0 / 7.0 + 0.6), color: cB)
            }
            i = i + 1
        }
    }
}

public func drawOutrunTheme(
    canvas: DashCanvas,
    powerFX: PowerFXState,
    reactiveFX: ReactiveThemeState,
    s: TelemetrySnapshot
) {
    let ctx = beginReactiveThemeFrame(themeKey: "outrun", canvas: canvas, state: reactiveFX, powerFX: powerFX, s: s)
    let stage = resolveResponsiveStage(ctx: ctx, policy: UpperLayoutPolicy.expandHeroWhenNoNav)
    let work = stage.workRect
    let mode = orMode(ctx)
    let isSport = mode == 4
    let accent = orNeon(mode)
    let gearName = orName(mode)
    let gearRaw = orRaw(mode)
    let musicMix = smoothstep(dClamp(ctx.fx.mediaMix, 0.0, 1.0))
    let hasPower = ctx.signals.hasPower
    let rawWatts = s.vehiclePowerWatts ?? ctx.fx.lastValidPowerWatts
    let activeWatts = hasPower ? rawWatts : 0.0
    let smoothWatts = hasPower ? ctx.fx.powerDialWattsSmooth + (activeWatts - ctx.fx.powerDialWattsSmooth) * 0.4 : 0.0
    let kw = smoothWatts / 1000.0
    let isRegen = hasPower && kw < -0.03
    let sx = work.width / 1024.0
    let sy = work.height / 480.0
    let t = ctx.now
    let nm = dClamp(ctx.fx.nitroMix, 0.0, 1.0)
    let sf = dClamp(ctx.fx.speedFrac, 0.0, 1.0)
    let lean = dClamp(s.leanAngleDeg, -32.0, 32.0)

    canvas.fillRect(rect: DashRect(x: work.minX, y: work.minY, width: work.width, height: work.height), color: rgba(5.0, 6.0, 8.0))
    canvas.save()
    canvas.setFontDesign(design: DashFontDesign.mecha)
    canvas.clipOutKeepouts()
    canvas.translate(dx: work.minX, dy: work.minY)
    canvas.scale(sx: sx, sy: sy)

    orBackground(canvas, t, nm, sf, lean, accent)

    let hdrA = 1.0 - smoothstep(dClamp(musicMix / 0.45, 0.0, 1.0))
    if hdrA > 0.02 {
        canvas.drawText(text: "MUSE · OUTRUN 86", x: 48.0, y: 44.0, size: 15.0, weight: DashFontWeight.bold, color: rgba(255.0, 107.0, 214.0, hdrA), align: DashTextAlign.left, glowColor: rgba(255.0, 45.0, 149.0, 0.45 * hdrA), kern: 3.0)
    }
    canvas.drawText(text: "ZEEHO AE5i · \(snapshotClockText(s))", x: 976.0, y: 44.0, size: 14.0, weight: DashFontWeight.bold, color: rgba(176.0, 122.0, 184.0, 0.95), align: DashTextAlign.right, kern: 2.0)

    let aR = 1.0 - smoothstep(dClamp(musicMix / 0.55, 0.0, 1.0))
    if aR > 0.01 {
        orRidingLeft(canvas: canvas, ctx: ctx, s: s, mode: mode, accent: accent, gearName: gearName, gearRaw: gearRaw, kw: kw, isRegen: isRegen, alpha: aR)
    }
    orNumeral(canvas, s, mode, accent, musicMix, t, nm)
    let aM = smoothstep(dClamp(musicMix / 0.7, 0.0, 1.0))
    if aM > 0.01 {
        orMusicStrip(canvas: canvas, ctx: ctx, s: s, mode: mode, accent: accent, gearName: gearName, gearRaw: gearRaw, kw: kw, isRegen: isRegen, t: t, alpha: aM)
        orMusicLyric(canvas: canvas, ctx: ctx, s: s, accent: accent, alpha: aM)
    }

    if isSport && ctx.effectiveGear.hasData && ctx.fx.gearShiftElapsedSec >= 0.0 && ctx.fx.gearShiftElapsedSec < 1.2 {
        orCinema(canvas, ctx.fx.gearShiftElapsedSec)
    }
    canvas.restore()
}

// 氮气入口：夕阳耀斑 + 视平线爆亮 + 霓虹速度线 + 上下边线 + 四角括号 + 档位色脉冲（零灯柱）
public func drawOutrunNitro(canvas: DashCanvas, ctx: NitroEffectContext) {
    let nm = dClamp(ctx.fx.activeMix, 0.0, 1.0)
    if nm <= 0.01 { return }
    let sp = ctx.screen
    let wW = sp.width - sp.leftInset - sp.rightInset
    let wH = sp.height - sp.topInset - sp.bottomInset
    let sx = wW / 1024.0
    let sy = wH / 480.0
    let mode = orModeFromGear(ctx.s.vehicleGear)
    let acc = orNeon(mode)
    let nt = ctx.fx.effectTime

    canvas.save()
    canvas.clipOutKeepouts()
    canvas.translate(dx: sp.leftInset, dy: sp.topInset)
    canvas.scale(sx: sx, sy: sy)

    // 起爆闪白
    if nt >= 0.0 && nt < 0.14 {
        canvas.fillRect(rect: DashRect(x: 0.0, y: 0.0, width: 1024.0, height: 480.0), color: rgba(255.0, 240.0, 255.0, (1.0 - nt / 0.14) * 0.30))
    }
    // 夕阳耀斑
    canvas.drawRadialGradient(
        cx: 430.0, cy: 248.0, radius: 250.0,
        colors: [rgba(255.0, 214.0, 120.0, 0.42 * nm), rgba(255.0, 110.0, 120.0, 0.20 * nm), rgba(255.0, 45.0, 149.0, 0.0)],
        locations: [0.0, 0.6, 1.0]
    )
    // 视平线高光
    canvas.fillRect(rect: DashRect(x: 0.0, y: 238.0, width: 1024.0, height: 20.0), color: rgba(95.0, 246.0, 255.0, 0.22 * nm))
    canvas.fillRect(rect: DashRect(x: 0.0, y: 245.0, width: 1024.0, height: 5.0), color: rgba(255.0, 45.0, 149.0, 0.85 * nm))
    canvas.fillRect(rect: DashRect(x: 0.0, y: 246.8, width: 1024.0, height: 2.2), color: rgba(255.0, 255.0, 255.0, 0.85 * nm))
    // 霓虹速度线（18 条，自右向左掠过天空与地面两带）
    var i = 0
    while i < 18 {
        let top = i % 2 == 0
        let yA = top ? 26.0 : 272.0
        let yB = top ? 222.0 : 452.0
        let ph = orFrac(nt * (1.7 + orHash(i + 5) * 1.3) + orHash(i + 21))
        let len = 90.0 + 240.0 * orHash(i + 33)
        let x = 1040.0 - ph * (1024.0 + len)
        let y = yA + (yB - yA) * orHash(i + 41)
        let a = nm * 0.72 * dSin(3.141592653589793 * ph)
        if a > 0.01 {
            let m3 = i % 3
            let col = m3 == 0 ? rgba(245.0, 240.0, 255.0, a) : (m3 == 1 ? rgba(95.0, 246.0, 255.0, a) : rgba(255.0, 45.0, 149.0, a))
            let th = i % 4 == 0 ? 3.4 : 1.8
            canvas.fillRect(rect: DashRect(x: x, y: y, width: len, height: th), color: col)
        }
        i = i + 1
    }
    // 上下霓虹边线
    canvas.fillRect(rect: DashRect(x: 0.0, y: 0.0, width: 1024.0, height: 3.0), color: rgba(95.0, 246.0, 255.0, 0.82 * nm))
    canvas.fillRect(rect: DashRect(x: 0.0, y: 477.0, width: 1024.0, height: 3.0), color: rgba(255.0, 45.0, 149.0, 0.82 * nm))
    // 四角霓虹括号
    let bl = 26.0 + 8.0 * nm
    let ba = 0.85 * nm
    let cy = rgba(95.0, 246.0, 255.0, ba)
    let pk = rgba(255.0, 45.0, 149.0, ba)
    canvas.fillRect(rect: DashRect(x: 14.0, y: 14.0, width: bl, height: 2.4), color: cy)
    canvas.fillRect(rect: DashRect(x: 14.0, y: 14.0, width: 2.4, height: bl), color: cy)
    canvas.fillRect(rect: DashRect(x: 1010.0 - bl, y: 14.0, width: bl, height: 2.4), color: cy)
    canvas.fillRect(rect: DashRect(x: 1007.6, y: 14.0, width: 2.4, height: bl), color: cy)
    canvas.fillRect(rect: DashRect(x: 14.0, y: 463.6, width: bl, height: 2.4), color: pk)
    canvas.fillRect(rect: DashRect(x: 14.0, y: 466.0 - bl, width: 2.4, height: bl), color: pk)
    canvas.fillRect(rect: DashRect(x: 1010.0 - bl, y: 463.6, width: bl, height: 2.4), color: pk)
    canvas.fillRect(rect: DashRect(x: 1007.6, y: 466.0 - bl, width: 2.4, height: bl), color: pk)
    // 底部档位色加速脉冲
    var k = 0
    while k < 3 {
        let w2 = 260.0 * nm * (0.55 + 0.45 * dSin(nt * 9.0 + toDouble(k) * 1.9))
        canvas.fillRect(rect: DashRect(x: 760.0 - w2, y: 448.0 + toDouble(k) * 6.0, width: w2, height: 2.0), color: withAlpha(acc, 0.55 * nm))
        k = k + 1
    }
    canvas.restore()
}
