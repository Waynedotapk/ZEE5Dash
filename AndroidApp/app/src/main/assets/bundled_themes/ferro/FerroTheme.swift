// Copyright (c) 2026 MUSE & ZEE5Dash Contributors
// FERRO v1.0 — Ferrofluid Spike Cluster for ZEEHO AE5i (1024x480)
// near-black magnetic field · 22-spike ferrofluid crown with iridescent rim + glass highlight · 236px silver numeral
// with cyan/magenta dispersion · music stage (90% numeral stays right) · erupting sport cinema · spike-burst nitro

import Foundation

// @ninebot-theme
// id: ferro
// name: FERRO
// shortTag: FERRO
// subtitle: 磁流体 · 22 根磁刺 · 虹彩油膜 · 银白速度字 · 磁刺爆发氮气
// author: MUSE
// appearance: dark
// brands: all
// screens: all
// tags: material, ferrofluid, dark, gear, music
// entry: drawFerroTheme
// nitroEntry: drawFerroNitro
// nitroOpaqueTakeover: false
// reactive: true
// navigation: false
// mapBackdrop: false
// continuousDynamic: false
// usesGear: true
// customWallpaper: false


private let feRad: Double = 0.017453292519943295
private let feTau: Double = 6.283185307179586
private let fePi: Double = 3.141592653589793

private let fePalette = DashThemePalette(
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

private func feModeFromGear(_ gear: VehicleGearReading) -> Int {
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

private func feMode(_ ctx: DashThemeContext) -> Int {
    return feModeFromGear(ctx.effectiveGear)
}

private func feAccent(_ mode: Int) -> DashColor {
    if mode == -2 { return rgba(138.0, 174.0, 214.0) }
    if mode == 0 || mode == 5 { return rgba(56.0, 178.0, 255.0) }
    if mode == -1 { return rgba(255.0, 122.0, 28.0) }
    if mode == 1 { return rgba(154.0, 166.0, 182.0) }
    if mode == 2 { return rgba(34.0, 232.0, 188.0) }
    if mode == 4 { return rgba(255.0, 32.0, 62.0) }
    return rgba(255.0, 182.0, 48.0)
}

private func feName(_ mode: Int) -> String {
    if mode == -2 { return "PARK" }
    if mode == 0 { return "HILL HOLD" }
    if mode == 5 { return "NEUTRAL" }
    if mode == -1 { return "REVERSE" }
    if mode == 1 { return "ASSIST" }
    if mode == 2 { return "ECO" }
    if mode == 4 { return "ZEEHO SPORT" }
    return "STREET"
}

private func feRaw(_ mode: Int) -> Int {
    if mode >= 1 && mode <= 4 { return mode }
    return 0
}

private func feLockGlyph(_ mode: Int) -> String {
    if mode == -2 { return "P" }
    if mode == 0 { return "H" }
    return ""
}

private func feLockSub(_ mode: Int) -> String {
    if mode == -2 { return "LOCKED" }
    if mode == 0 { return "HOLD" }
    return ""
}

private func feLetter(_ mode: Int) -> String {
    if mode == -2 { return "P" }
    if mode == 0 { return "H" }
    if mode == 5 { return "N" }
    if mode == -1 { return "R" }
    return ""
}

private func feMd(_ mode: Int) -> DashColor {
    if mode == -2 { return rgba(40.0, 48.0, 62.0) }
    if mode == 0 || mode == 5 { return rgba(38.0, 50.0, 68.0) }
    if mode == 2 { return rgba(42.0, 60.0, 70.0) }
    if mode == 3 { return rgba(62.0, 56.0, 46.0) }
    if mode == 4 { return rgba(40.0, 42.0, 50.0) }
    if mode == -1 { return rgba(66.0, 48.0, 36.0) }
    return rgba(48.0, 53.0, 62.0)
}

private func feMl(_ mode: Int) -> DashColor {
    if mode == -2 { return rgba(168.0, 184.0, 206.0) }
    if mode == 0 || mode == 5 { return rgba(178.0, 202.0, 232.0) }
    if mode == 2 { return rgba(194.0, 222.0, 230.0) }
    if mode == 3 { return rgba(226.0, 212.0, 188.0) }
    if mode == 4 { return rgba(178.0, 184.0, 198.0) }
    if mode == -1 { return rgba(226.0, 196.0, 164.0) }
    return rgba(186.0, 192.0, 204.0)
}

private func feFmtMMSS(_ totalSec: Double) -> String {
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



private func fePill(canvas: DashCanvas, _ x: Double, _ y: Double, _ w: Double, _ h: Double, _ r: Double, _ fill: DashColor) {
    if w <= 0.1 || h <= 0.1 { return }
    canvas.drawPill(rect: DashRect(x: x, y: y, width: w, height: h), fill: fill, stroke: rgba(0.0, 0.0, 0.0, 0.0), radius: r)
}

private func fePill2(canvas: DashCanvas, _ x: Double, _ y: Double, _ w: Double, _ h: Double, _ r: Double, _ fill: DashColor, _ stroke: DashColor) {
    if w <= 0.1 || h <= 0.1 { return }
    canvas.drawPill(rect: DashRect(x: x, y: y, width: w, height: h), fill: fill, stroke: stroke, radius: r)
}

private func feSeg(canvas: DashCanvas, _ x1: Double, _ y1: Double, _ x2: Double, _ y2: Double, _ color: DashColor, _ w: Double) {
    canvas.drawLine(x1: x1, y1: y1, x2: x2, y2: y2, color: color, width: w, cap: DashLineCap.butt)
}

private func feSegR(canvas: DashCanvas, _ x1: Double, _ y1: Double, _ x2: Double, _ y2: Double, _ color: DashColor, _ w: Double) {
    canvas.drawLine(x1: x1, y1: y1, x2: x2, y2: y2, color: color, width: w, cap: DashLineCap.round)
}

private func feDot(canvas: DashCanvas, _ x: Double, _ y: Double, _ r: Double, _ color: DashColor) {
    canvas.fillCircle(cx: x, cy: y, radius: r, color: color)
}

private func feRing(canvas: DashCanvas, _ cx: Double, _ cy: Double, _ r: Double, _ color: DashColor, _ w: Double) {
    canvas.drawArc(cx: cx, cy: cy, radius: r, startDeg: 0.0, endDeg: 360.0, color: color, lineWidth: w, cap: DashLineCap.butt)
}

private func feTri(canvas: DashCanvas, _ x1: Double, _ y1: Double, _ x2: Double, _ y2: Double, _ x3: Double, _ y3: Double, _ fill: DashColor) {
    let path = DashPath()
    path.moveTo(x1, y1)
    path.lineTo(x2, y2)
    path.lineTo(x3, y3)
    path.close()
    canvas.fillPath(path: path, color: fill)
}

private func feQuad(canvas: DashCanvas, _ x1: Double, _ y1: Double, _ x2: Double, _ y2: Double, _ x3: Double, _ y3: Double, _ x4: Double, _ y4: Double, _ fill: DashColor) {
    let path = DashPath()
    path.moveTo(x1, y1)
    path.lineTo(x2, y2)
    path.lineTo(x3, y3)
    path.lineTo(x4, y4)
    path.close()
    canvas.fillPath(path: path, color: fill)
}

private func feQuadS(canvas: DashCanvas, _ x1: Double, _ y1: Double, _ x2: Double, _ y2: Double, _ x3: Double, _ y3: Double, _ x4: Double, _ y4: Double, _ fill: DashColor, _ stroke: DashColor, _ sw: Double) {
    let path = DashPath()
    path.moveTo(x1, y1)
    path.lineTo(x2, y2)
    path.lineTo(x3, y3)
    path.lineTo(x4, y4)
    path.close()
    canvas.fillPath(path: path, color: fill)
    canvas.strokePath(path: path, color: stroke, lineWidth: sw, cap: DashLineCap.butt, join: DashLineJoin.miter)
}

private func feHair(canvas: DashCanvas, _ x: Double, _ y: Double, _ w: Double, _ h: Double, _ color: DashColor) {
    canvas.fillRect(rect: DashRect(x: x, y: y, width: w, height: h), color: color)
}



// 齐平分段条（frac 0..1；halo=1 时带柔光底）
private func feSegBarH(canvas: DashCanvas, _ x: Double, _ y: Double, _ w: Double, _ h: Double, _ n: Int, _ frac: Double, _ col: DashColor, _ alpha: Double, _ gap: Double, _ radius: Double, _ halo: Double) {
    if n <= 0 || w <= 1.0 { return }
    let sw = (w - gap * toDouble(n - 1)) / toDouble(n)
    var i = 0
    while i < n {
        let bx = x + toDouble(i) * (sw + gap)
        fePill(canvas, bx, y, sw, h, radius, rgba(28.0, 35.0, 48.0, 0.95 * alpha))
        let f = dClamp(frac * toDouble(n) - toDouble(i), 0.0, 1.0)
        if f > 0.02 {
            let fw = dMax(sw * 0.18, sw * f)
            if halo > 0.01 {
                fePill(canvas, bx - 1.0, y - 1.5, fw + 2.0, h + 3.0, radius + 1.0, withAlpha(col, 0.20 * alpha * halo))
            }
            fePill2(canvas, bx, y, fw, h, radius, withAlpha(col, 0.95 * alpha), withAlpha(lightenColor(col, 0.25), 0.45 * alpha))
        }
        i = i + 1
    }
}

// 斜切分段条（平行四边形）
private func feSegBarSkew(canvas: DashCanvas, _ x: Double, _ y: Double, _ w: Double, _ h: Double, _ n: Int, _ frac: Double, _ col: DashColor, _ alpha: Double, _ sk: Double, _ gap: Double) {
    if n <= 0 || w <= 1.0 { return }
    let sw = (w - gap * toDouble(n - 1) - sk) / toDouble(n)
    var i = 0
    while i < n {
        let bx = x + toDouble(i) * (sw + gap)
        feQuad(canvas, bx + sk, y, bx + sk + sw, y, bx + sw, y + h, bx, y + h, rgba(28.0, 35.0, 48.0, 0.95 * alpha))
        let f = dClamp(frac * toDouble(n) - toDouble(i), 0.0, 1.0)
        if f > 0.02 {
            let fw = sw * f
            feQuadS(canvas, bx + sk, y, bx + sk + fw, y, bx + fw, y + h, bx, y + h, withAlpha(col, 0.95 * alpha), withAlpha(lightenColor(col, 0.3), 0.4 * alpha), 1.0)
        }
        i = i + 1
    }
}

// 中心零位双极条（kw：负=动能回收，正=输出）
private func feBiBarH(canvas: DashCanvas, _ x: Double, _ y: Double, _ w: Double, _ h: Double, _ n: Int, _ zeroIdx: Int, _ kw: Double, _ alpha: Double, _ posCol: DashColor, _ negCol: DashColor, _ gap: Double, _ halo: Double) {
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
private func feBiBarSkew(canvas: DashCanvas, _ x: Double, _ y: Double, _ w: Double, _ h: Double, _ n: Int, _ zeroIdx: Int, _ kw: Double, _ alpha: Double, _ posCol: DashColor, _ negCol: DashColor) {
    if n <= 0 || w <= 1.0 { return }
    let gap = 2.0
    let sk = 4.0
    let sw = (w - gap * toDouble(n - 1) - sk) / toDouble(n)
    var i = 0
    while i < n {
        let bx = x + toDouble(i) * (sw + gap)
        feQuad(canvas, bx + sk, y, bx + sk + sw, y, bx + sw, y + h, bx, y + h, rgba(26.0, 33.0, 46.0, 0.95 * alpha))
        i = i + 1
    }
    let negN = zeroIdx
    let posN = n - zeroIdx
    if kw < -0.03 {
        let cnt = roundInt(dClamp(-kw / 1.5, 0.0, 1.0) * toDouble(negN))
        var j = 0
        while j < cnt {
            let bx = x + toDouble(zeroIdx - 1 - j) * (sw + gap)
            feQuad(canvas, bx + sk, y, bx + sk + sw, y, bx + sw, y + h, bx, y + h, withAlpha(negCol, 0.95 * alpha))
            j = j + 1
        }
    } else {
        let cnt = roundInt(dClamp(kw / 7.2, 0.0, 1.0) * toDouble(posN))
        var j = 0
        while j < cnt {
            let t = toDouble(j) / toDouble(iMax(1, posN - 1))
            let col = mixColor(posCol, rgba(255.0, 255.0, 255.0), 0.10 + 0.40 * t)
            let bx = x + toDouble(zeroIdx + j) * (sw + gap)
            feQuad(canvas, bx + sk, y, bx + sk + sw, y, bx + sw, y + h, bx, y + h, withAlpha(col, 0.95 * alpha))
            j = j + 1
        }
    }
    let zx = x + w * (toDouble(zeroIdx) / toDouble(n))
    canvas.fillRect(rect: DashRect(x: zx - 0.7, y: y - 4.0, width: 1.4, height: h + 8.0), color: rgba(230.0, 240.0, 252.0, 0.55 * alpha))
}



// ===========================================================================
// 数值右锚家族共享骨架（7 档主/副色、数据行、音乐态左条与中栏、主入口）
// ===========================================================================

private func feC1(_ mode: Int) -> DashColor {
    if mode == -2 { return rgba(148, 168, 192) }
    if (mode == 0 || mode == 5) { return rgba(56, 178, 255) }
    if mode == -1 { return rgba(255, 122, 28) }
    if mode == 1 { return rgba(154, 166, 182) }
    if mode == 2 { return rgba(34, 232, 188) }
    if mode == 3 { return rgba(176, 107, 255) }
    if mode == 4 { return rgba(255, 32, 62) }
    return rgba(176, 107, 255)
}

private func feC2(_ mode: Int) -> DashColor {
    if mode == -2 { return rgba(120, 130, 145) }
    if (mode == 0 || mode == 5) { return rgba(150, 215, 255) }
    if mode == -1 { return rgba(255, 175, 95) }
    if mode == 1 { return rgba(195, 202, 212) }
    if mode == 2 { return rgba(125, 240, 205) }
    if mode == 3 { return rgba(205, 165, 255) }
    if mode == 4 { return rgba(255, 120, 135) }
    return rgba(205, 165, 255)
}

// 主字：正向档显示速度数字，锁止档显示 P / H / N / R
private func feBig(_ s: TelemetrySnapshot, _ mode: Int) -> String {
    if mode == -2 { return "P" }
    if mode == 0 { return "H" }
    if mode == 5 { return "N" }
    if mode == -1 { return "R" }
    return dashboardSpeedText(s)
}

private func feBigCaption(_ mode: Int) -> String {
    if mode == -2 { return "PARK · LOCKED" }
    if mode == 0 { return "HILL HOLD" }
    if mode == 5 { return "NEUTRAL" }
    if mode == -1 { return "REVERSE" }
    return "KM/H"
}

private func feRow(canvas: DashCanvas, _ xl: Double, _ xr: Double, _ y: Double, _ label: String, _ value: String, _ labCol: DashColor, _ valCol: DashColor, _ alpha: Double, _ ls: Double, _ vs: Double, _ kern: Double) {
    canvas.drawText(text: label, x: xl, y: y, size: ls, weight: DashFontWeight.semibold, color: withAlpha(labCol, alpha), align: DashTextAlign.left, kern: kern)
    canvas.drawText(text: value, x: xr, y: y, size: vs, weight: DashFontWeight.bold, color: withAlpha(valCol, alpha), align: DashTextAlign.right)
}

private func fePowerText(_ kw: Double) -> String {
    return "\(fmt1(kw)) kW"
}

private func feRangeText(_ s: TelemetrySnapshot) -> String {
    var out: String = "--"
    if let rk = s.vehicleRangeKm { out = "\(fmt0(rk)) km" }
    return out
}

private func feBattText(_ ctx: DashThemeContext) -> String {
    if !ctx.battery.hasData { return "--" }
    return ctx.battery.percentText
}

// ---------- 音乐态左条（保留 电量% / 续航 / 功率 / 电压 / 行程 / 时钟） ----------
private func feMusicStrip(canvas: DashCanvas, ctx: DashThemeContext, s: TelemetrySnapshot, sx: Double, sy: Double, u: Double, mode: Int, accent: DashColor, gearRaw: Int, kw: Double, isRegen: Bool, alpha: Double, panel: DashColor, stroke: DashColor, ink: DashColor, sub: DashColor) {
    let x0 = 22.0 - (1.0 - alpha) * 22.0
    let y0 = 24.0
    let noCol = rgba(0.0, 0.0, 0.0, 0.0)
    if panel.a > 0.01 {
        canvas.drawSolidCard(rect: DashRect(x: x0, y: y0, width: 214.0, height: 432.0), fill: withAlpha(panel, panel.a * alpha), stroke: withAlpha(stroke, stroke.a * alpha), radius: 12.0)
    }
    canvas.fillRect(rect: DashRect(x: x0 + 18.0, y: y0 + 22.0, width: 4.0, height: 14.0), color: withAlpha(accent, alpha))
    canvas.drawText(text: "NOW PLAYING", x: x0 + 30.0, y: y0 + 29.0, size: 10.0, weight: DashFontWeight.bold, color: withAlpha(accent, alpha), align: DashTextAlign.left, kern: 2.2)
    canvas.setFontDesign(design: DashFontDesign.standard)
    canvas.drawText(text: feName(mode), x: x0 + 18.0, y: y0 + 58.0, size: 22.0, weight: DashFontWeight.bold, color: withAlpha(ink, alpha), align: DashTextAlign.left, kern: 0.8)
    canvas.setFontDesign(design: DashFontDesign.mecha)
    canvas.drawText(text: "GEAR \(fmtInt2(gearRaw)) · LYRIC", x: x0 + 18.0, y: y0 + 84.0, size: 9.5, weight: DashFontWeight.semibold, color: withAlpha(sub, alpha), align: DashTextAlign.left, kern: 1.8)
    canvas.fillRect(rect: DashRect(x: x0 + 18.0, y: y0 + 100.0, width: 178.0, height: 1.0), color: withAlpha(sub, 0.32 * alpha))

    let pct = toDouble(ctx.battery.percent ?? 0.0)
    let low = ctx.battery.hasData && pct <= 15.0
    let pctCol = low ? rgba(255.0, 74.0, 88.0) : ink
    canvas.drawText(text: "BATTERY", x: x0 + 18.0, y: y0 + 120.0, size: 10.0, weight: DashFontWeight.semibold, color: withAlpha(sub, alpha), align: DashTextAlign.left, kern: 1.8)
    canvas.drawText(text: feBattText(ctx), x: x0 + 18.0, y: y0 + 150.0, size: 30.0, weight: DashFontWeight.heavy, color: withAlpha(pctCol, alpha), align: DashTextAlign.left, kern: 0.4)
    canvas.drawPill(rect: DashRect(x: x0 + 18.0, y: y0 + 174.0, width: 178.0, height: 4.0), fill: withAlpha(sub, 0.30 * alpha), stroke: noCol, radius: 2.0)
    if pct > 1.0 {
        let fw = dMax(4.0, 178.0 * dClamp(pct / 100.0, 0.0, 1.0))
        canvas.drawPill(rect: DashRect(x: x0 + 18.0, y: y0 + 174.0, width: fw, height: 4.0), fill: withAlpha(accent, alpha), stroke: noCol, radius: 2.0)
    }

    feRow(canvas, x0 + 18.0, x0 + 196.0, y0 + 208.0, "RANGE", feRangeText(s), sub, ink, alpha, 10.0, 16.0, 1.6)
    feRow(canvas, x0 + 18.0, x0 + 196.0, y0 + 238.0, "POWER", fePowerText(kw), sub, isRegen ? accent : ink, alpha, 10.0, 16.0, 1.6)
    feRow(canvas, x0 + 18.0, x0 + 196.0, y0 + 268.0, "VOLT", ctx.battery.voltageText ?? "--", sub, ink, alpha, 10.0, 16.0, 1.6)
    feRow(canvas, x0 + 18.0, x0 + 196.0, y0 + 298.0, "TRIP", "\(fmt1(s.displayedTripDistanceKm)) km", sub, ink, alpha, 10.0, 16.0, 1.6)

    canvas.fillRect(rect: DashRect(x: x0 + 18.0, y: y0 + 326.0, width: 178.0, height: 1.0), color: withAlpha(sub, 0.32 * alpha))
    canvas.drawText(text: snapshotClockText(s), x: x0 + 18.0, y: y0 + 402.0, size: 20.0, weight: DashFontWeight.heavy, color: withAlpha(ink, alpha), align: DashTextAlign.left, monoDigits: true, kern: 0.8)
}

// ---------- 音乐态中栏（封面 / 歌名 / 大字歌词 / 进度；style 0 无板 1 圆角卡 2 直角板） ----------
private func feMusicStage(canvas: DashCanvas, ctx: DashThemeContext, s: TelemetrySnapshot, sx: Double, sy: Double, u: Double, accent: DashColor, accent2: DashColor, alpha: Double, t: Double, wrapU: Int, ink: DashColor, sub: DashColor, panel: DashColor, stroke: DashColor, style: Int) {
    let px = 256.0
    let pw = 462.0
    let x0 = 274.0
    let noCol = rgba(0.0, 0.0, 0.0, 0.0)
    if style != 0 {
        canvas.drawSolidCard(rect: DashRect(x: px, y: 24.0, width: pw, height: 432.0), fill: withAlpha(panel, alpha), stroke: withAlpha(stroke, alpha), radius: style == 1 ? 14.0 : 2.0)
    }
    canvas.fillRect(rect: DashRect(x: x0, y: 42.0, width: 4.0, height: 14.0), color: withAlpha(accent, alpha))
    canvas.drawText(text: "NOW PLAYING", x: x0 + 12.0, y: 49.0, size: 10.0, weight: DashFontWeight.bold, color: withAlpha(accent, alpha), align: DashTextAlign.left, kern: 2.4)
    canvas.drawText(text: "BLUETOOTH · LYRIC", x: x0 + 430.0, y: 49.0, size: 9.5, weight: DashFontWeight.semibold, color: withAlpha(sub, 0.9 * alpha), align: DashTextAlign.right, kern: 1.8)

    // 封面
    let asz = 92.0 * u
    let ax = x0
    let ay = 70.0
    if s.mediaHasArt {
        canvas.drawImage(name: "__media_album_art", cx: ax + asz * 0.5, cy: ay + asz * 0.5, width: asz, height: asz, alpha: alpha)
    } else {
        canvas.drawSolidCard(rect: DashRect(x: ax, y: ay, width: asz, height: asz), fill: withAlpha(mixColor(panel, accent2, 0.24), alpha), stroke: withAlpha(stroke, alpha), radius: 8.0)
        canvas.drawArc(cx: ax + asz * 0.5, cy: ay + asz * 0.5, radius: asz * 0.30, startDeg: 0.0, endDeg: 360.0, color: withAlpha(accent, 0.80 * alpha), lineWidth: 2.0 * u, cap: DashLineCap.butt)
        canvas.drawArc(cx: ax + asz * 0.5, cy: ay + asz * 0.5, radius: asz * 0.19, startDeg: 0.0, endDeg: 360.0, color: withAlpha(ink, 0.30 * alpha), lineWidth: 1.2 * u, cap: DashLineCap.butt)
        canvas.fillCircle(cx: ax + asz * 0.5, cy: ay + asz * 0.5, radius: asz * 0.05, color: withAlpha(accent, alpha))
    }

    // 歌名 / 歌手
    canvas.setFontDesign(design: DashFontDesign.standard)
    let titleRaw = strLen(s.mediaAlbum) > 0 ? s.mediaAlbum : (strLen(s.mediaTitle) > 0 ? s.mediaTitle : s.mediaArtist)
    let titleLine = strWrapLine(titleRaw, 12, 0)
    let artistLine = strWrapLine(s.mediaArtist, 16, 0)
    if strLen(titleLine) > 0 {
        canvas.drawText(text: titleLine, x: x0 + 106.0, y: 96.0, size: 19.0 * u, weight: DashFontWeight.bold, color: withAlpha(ink, alpha), align: DashTextAlign.left)
    }
    if strLen(artistLine) > 0 {
        canvas.drawText(text: artistLine, x: x0 + 106.0, y: 124.0, size: 12.0 * u, weight: DashFontWeight.medium, color: withAlpha(sub, alpha), align: DashTextAlign.left)
    }
    canvas.setFontDesign(design: DashFontDesign.mecha)
    // 律动条
    var ei = 0
    while ei < 5 {
        let eh = 4.0 + 12.0 * dAbs(dSin(t * 3.3 + toDouble(ei) * 1.3))
        canvas.fillRect(rect: DashRect(x: x0 + 388.0 + toDouble(ei) * 7.0, y: 124.0 - eh, width: 3.0, height: eh), color: withAlpha(accent, 0.85 * alpha))
        ei = ei + 1
    }

    // 进度
    let prog = dClamp(s.mediaProgress, 0.0, 1.0)
    let px0 = x0 + 106.0
    let pwid = 322.0
    let py = 150.0
    canvas.drawPill(rect: DashRect(x: px0, y: py, width: pwid, height: 3.0), fill: withAlpha(sub, 0.34 * alpha), stroke: noCol, radius: 1.5)
    if prog > 0.004 {
        canvas.drawPill(rect: DashRect(x: px0, y: py, width: dMax(3.0, pwid * prog), height: 3.0), fill: withAlpha(accent, alpha), stroke: noCol, radius: 1.5)
        canvas.fillCircle(cx: px0 + pwid * prog, cy: py + 1.5, radius: 3.2 * u, color: withAlpha(ink, alpha))
    }
    canvas.drawText(text: feFmtMMSS(s.mediaDurationSec * prog), x: px0, y: 170.0, size: 9.5, weight: DashFontWeight.semibold, color: withAlpha(sub, alpha), align: DashTextAlign.left, monoDigits: true, kern: 0.5)
    canvas.drawText(text: feFmtMMSS(s.mediaDurationSec), x: px0 + pwid, y: 170.0, size: 9.5, weight: DashFontWeight.semibold, color: withAlpha(sub, alpha), align: DashTextAlign.right, monoDigits: true, kern: 0.5)

    canvas.fillRect(rect: DashRect(x: x0, y: 190.0, width: 430.0, height: 1.0), color: withAlpha(sub, 0.28 * alpha))

    // 上一句 + 当前歌词
    let prev = ctx.fx.previousMediaTitle
    let lyric = strLen(ctx.fx.currentMediaTitle) > 0 ? ctx.fx.currentMediaTitle : s.mediaTitle
    let lyricFade = smoothstep(dClamp(ctx.fx.mediaLyricElapsedSec / 0.40, 0.0, 1.0))
    let lyricY = (1.0 - lyricFade) * 10.0
    let lyricA = alpha * (0.25 + 0.75 * lyricFade)
    if strLen(prev) > 0 {
        canvas.drawText(text: strWrapLine(prev, 24, 0), x: x0, y: 214.0, size: 12.5 * u, weight: DashFontWeight.medium, color: withAlpha(sub, 0.62 * alpha), align: DashTextAlign.left)
    }
    let line0 = strWrapLine(lyric, wrapU, 0)
    let line1 = strWrapLine(lyric, wrapU, 1)
    canvas.setFontDesign(design: DashFontDesign.standard)
    if strLen(line0) > 0 {
        canvas.drawText(text: line0, x: x0, y: 278.0 + lyricY, size: 27.0 * u, weight: DashFontWeight.heavy, color: withAlpha(ink, lyricA), align: DashTextAlign.left, glowColor: withAlpha(accent, 0.34 * lyricA))
    }
    if strLen(line1) > 0 {
        canvas.drawText(text: line1, x: x0, y: 320.0 + lyricY, size: 27.0 * u, weight: DashFontWeight.heavy, color: withAlpha(ink, 0.94 * alpha), align: DashTextAlign.left)
    }
    canvas.setFontDesign(design: DashFontDesign.mecha)

    canvas.fillRect(rect: DashRect(x: x0, y: 376.0, width: 430.0, height: 1.0), color: withAlpha(sub, 0.28 * alpha))
    canvas.drawText(text: snapshotClockText(s), x: x0, y: 406.0, size: 20.0 * u, weight: DashFontWeight.heavy, color: withAlpha(ink, alpha), align: DashTextAlign.left, monoDigits: true, kern: 0.8)
    canvas.setFontDesign(design: DashFontDesign.standard)
    canvas.drawText(text: "行程 \(fmt1(s.displayedTripDistanceKm)) km · 均速 \(roundInt(s.avgSpeedKmh)) km/h", x: x0 + 430.0, y: 406.0, size: 12.0 * u, weight: DashFontWeight.medium, color: withAlpha(sub, 0.92 * alpha), align: DashTextAlign.right)
    canvas.setFontDesign(design: DashFontDesign.mecha)
}

// ---------- 主入口 ----------
public func drawFerroTheme(
    canvas: DashCanvas,
    powerFX: PowerFXState,
    reactiveFX: ReactiveThemeState,
    s: TelemetrySnapshot
) {
    let ctx = beginReactiveThemeFrame(themeKey: "ferro", canvas: canvas, state: reactiveFX, powerFX: powerFX, s: s)
    let stage = resolveResponsiveStage(ctx: ctx, policy: UpperLayoutPolicy.expandHeroWhenNoNav)
    let work = stage.workRect
    let sx = work.width / 1024.0
    let sy = work.height / 480.0
    let u = dMin(sx, sy)
    let mode = feMode(ctx)
    let accent = feC1(mode)
    let accent2 = feC2(mode)
    let gearName = feName(mode)
    let gearRaw = feRaw(mode)
    let musicMix = smoothstep(dClamp(ctx.fx.mediaMix, 0.0, 1.0))
    let hasPower = ctx.signals.hasPower
    let rawWatts = s.vehiclePowerWatts ?? ctx.fx.lastValidPowerWatts
    let activeWatts = hasPower ? rawWatts : 0.0
    let smoothWatts = hasPower ? ctx.fx.powerDialWattsSmooth + (activeWatts - ctx.fx.powerDialWattsSmooth) * 0.4 : 0.0
    let kw = smoothWatts / 1000.0
    let isRegen = hasPower && kw < -0.03
    let t = ctx.now
    let nm = dClamp(ctx.fx.nitroMix, 0.0, 1.0)
    let sFrac = dClamp(s.speedKmh / dMax(25.0, s.maxScaleKmh), 0.0, 1.0)

    canvas.fillRect(rect: DashRect(x: work.minX, y: work.minY, width: work.width, height: work.height), color: rgba(5.0, 6.0, 8.0))
    canvas.save()
    canvas.setFontDesign(design: DashFontDesign.mecha)
    canvas.clipOutKeepouts()
    canvas.translate(dx: work.minX, dy: work.minY)
    canvas.scale(sx: sx, sy: sy)

    feBg(canvas, ctx, s, sx, sy, u, mode, accent, accent2, gearRaw, kw, isRegen, musicMix, t, nm, sFrac)
    feNumeral(canvas, s, mode, accent, accent2, musicMix, t, nm)

    let aR = 1.0 - smoothstep(dClamp(musicMix / 0.55, 0.0, 1.0))
    if aR > 0.01 {
        feLeft(canvas, ctx, s, sx, sy, u, mode, accent, accent2, gearName, gearRaw, kw, isRegen, aR, t)
    }
    let aM = smoothstep(dClamp(musicMix / 0.7, 0.0, 1.0))
    if aM > 0.01 {
        feStrip(canvas, ctx, s, sx, sy, u, mode, accent, gearName, gearRaw, kw, isRegen, aM, t)
        feLyric(canvas, ctx, s, sx, sy, u, mode, accent, accent2, aM, t)
    }

    if mode == 4 && ctx.effectiveGear.hasData && ctx.fx.gearShiftElapsedSec >= 0.0 && ctx.fx.gearShiftElapsedSec < 1.2 {
        feCinema(canvas, ctx.fx.gearShiftElapsedSec)
    }
    canvas.restore()
}

// ---------- 轨道 / 圆弧小工具（指针与弧线共用） ----------
private func feRad2(_ deg: Double) -> Double {
    return deg * 0.017453292519943295
}

private func fePtX(_ cx: Double, _ r: Double, _ deg: Double) -> Double {
    return cx + r * dCos(feRad2(deg))
}

private func fePtY(_ cy: Double, _ r: Double, _ deg: Double) -> Double {
    return cy + r * dSin(feRad2(deg))
}

private func feFrac(_ v: Double) -> Double {
    return v - toDouble(floorInt(v))
}

private func feHash(_ i: Int) -> Double {
    return hashUnit(i, 7)
}

private func feArcLine(canvas: DashCanvas, _ cx: Double, _ cy: Double, _ r: Double, _ a0: Double, _ a1: Double, _ col: DashColor, _ w: Double, _ cap: DashLineCap) {
    canvas.drawArc(cx: cx, cy: cy, radius: r, startDeg: a0, endDeg: a1, color: col, lineWidth: w, cap: cap)
}


// ===========================================================================
// FERRO · 磁流体 — 黑色材质 / 22 根磁刺 + 虹彩油膜 + 银字
// 右侧 236px 银白渐变速度字（青/品红色散），背后 22 刺磁流体团围绕；零灯柱氮气
// ===========================================================================


// 磁流体团：22 根尖刺的闭合多边形 + 内盘 + 玻璃高光
private func feBlob(canvas: DashCanvas, _ cx: Double, _ cy: Double, _ rin: Double, _ rout: Double, _ acc: DashColor, _ acc2: DashColor, _ t: Double, _ alpha: Double, _ spin: Double) {
    if rout <= rin + 1.0 || alpha <= 0.01 { return }
    let tips = 22
    let seg = 10
    let n = tips * seg
    let path = DashPath()
    var i = 0
    while i <= n {
        let p = toDouble(i % seg) / toDouble(seg)
        let c0 = dCos(3.141592653589793 * (p - 0.5))
        let sharp = c0 * c0 * dAbs(c0)
        let amp = 0.74 + 0.26 * dAbs(dSin(toDouble(i) * 0.37 + 1.2 + t * 0.6))
        let r = rin + (rout - rin) * sharp * amp
        let th = (-0.5 + toDouble(i) / toDouble(n)) * 6.283185307 + spin
        let px = cx + r * dCos(th)
        let py = cy + r * dSin(th)
        if i == 0 {
            path.moveTo(px, py)
        } else {
            path.lineTo(px, py)
        }
        i = i + 1
    }
    path.close()
    canvas.fillPath(path: path, color: rgba(13.0, 13.0, 20.0, alpha))
    canvas.strokePath(path: path, color: withAlpha(acc, 0.92 * alpha), lineWidth: 2.6, cap: DashLineCap.round, join: DashLineJoin.round)
    canvas.strokePath(path: path, color: withAlpha(acc2, 0.55 * alpha), lineWidth: 1.1, cap: DashLineCap.round, join: DashLineJoin.round)
    // 内盘
    canvas.fillCircle(cx: cx, cy: cy, radius: rin - 7.0, color: rgba(10.0, 10.0, 15.0, alpha))
    canvas.drawArc(cx: cx, cy: cy, radius: rin - 7.0, startDeg: 0.0, endDeg: 360.0, color: withAlpha(acc, 0.85 * alpha), lineWidth: 2.2, cap: DashLineCap.butt)
    canvas.drawArc(cx: cx, cy: cy, radius: rin * 0.86, startDeg: 196.0, endDeg: 248.0, color: rgba(255.0, 255.0, 255.0, 0.30 * alpha), lineWidth: 4.0, cap: DashLineCap.round)
    canvas.drawArc(cx: cx, cy: cy, radius: rin * 0.86, startDeg: 22.0, endDeg: 62.0, color: withAlpha(acc2, 0.36 * alpha), lineWidth: 3.0, cap: DashLineCap.round)
}

private func feBg(canvas: DashCanvas, ctx: DashThemeContext, s: TelemetrySnapshot, sx: Double, sy: Double, u: Double, mode: Int, accent: DashColor, accent2: DashColor, gearRaw: Int, kw: Double, isRegen: Bool, musicMix: Double, t: Double, nm: Double, sFrac: Double) {
    canvas.fillRect(rect: DashRect(x: 0.0, y: 0.0, width: 1024.0, height: 480.0), color: rgba(5.0, 5.0, 8.0, 1.0))
    canvas.drawRadialGradient(cx: 768.0, cy: 230.0, radius: 560.0, colors: [rgba(22.0, 22.0, 34.0), rgba(11.0, 11.0, 17.0), rgba(4.0, 4.0, 6.0)], locations: [0.0, 0.5, 1.0])
    // 磁力线环（椭圆：横向拉伸）
    var k = 0
    while k < 4 {
        let rr = 300.0 + toDouble(k) * 38.0
        let a = (0.11 - toDouble(k) * 0.02) * (1.0 - 0.45 * musicMix)
        canvas.save()
        canvas.translate(dx: 796.0, dy: 238.0)
        canvas.scale(sx: 1.0, sy: 0.82)
        canvas.drawArc(cx: 0.0, cy: 0.0, radius: rr, startDeg: 0.0, endDeg: 360.0, color: withAlpha(rgba(159.0, 180.0, 208.0), a), lineWidth: 1.0, cap: DashLineCap.butt)
        canvas.restore()
        k = k + 1
    }
    let shrink = dLerp(1.0, 0.80, musicMix)
    let cx = dLerp(796.0, 842.0, musicMix)
    canvas.drawRadialGradient(cx: cx, cy: 246.0, radius: 292.0 * shrink, colors: [rgba(0.0, 0.0, 0.0, 0.55), rgba(0.0, 0.0, 0.0, 0.0)], locations: [0.0, 1.0])
    feBlob(canvas, cx, 238.0, 206.0 * shrink, 292.0 * shrink * (1.0 + 0.04 * dSin(t * 2.2)), accent, accent2, t, 1.0, t * 0.07)
    canvas.drawRadialGradient(cx: cx, cy: 238.0, radius: 250.0 * shrink, colors: [withAlpha(accent, 0.10 + 0.10 * nm), rgba(0.0, 0.0, 0.0, 0.0)], locations: [0.0, 1.0])
}

private func feNumeral(canvas: DashCanvas, s: TelemetrySnapshot, mode: Int, accent: DashColor, accent2: DashColor, musicMix: Double, t: Double, nm: Double) {
    let big = feBig(s, mode)
    let size = 236.0 * dLerp(1.0, 0.9, musicMix)
    let xR = 976.0
    let yC = 210.0
    let dx = nm * 3.4 * dSin(t * 23.0)
    // 色散重影（青 / 品红）
    canvas.drawText(text: big, x: xR + 5.0 + 6.0 * nm, y: yC, size: size, weight: DashFontWeight.heavy, color: withAlpha(accent2, 0.42 + 0.3 * nm), align: DashTextAlign.right, kern: -3.0, glowColor: withAlpha(accent2, 0.45))
    canvas.drawText(text: big, x: xR - 5.0 - 6.0 * nm, y: yC, size: size, weight: DashFontWeight.heavy, color: withAlpha(accent, 0.38 + 0.3 * nm), align: DashTextAlign.right, kern: -3.0, glowColor: withAlpha(accent, 0.45))
    // 银白渐变主字
    canvas.drawGradientText(text: big, x: xR + dx, y: yC, size: size, colors: [rgba(255.0, 255.0, 255.0), rgba(219.0, 228.0, 242.0), rgba(147.0, 165.0, 191.0)], glowColor: withAlpha(accent2, 0.34 + 0.26 * nm), skew: 0.0, align: DashTextAlign.right, kern: -3.0, horizontal: false)
    if mode >= 1 && mode <= 4 {
        canvas.drawText(text: "KM/H", x: 974.0, y: 348.0, size: 17.0, weight: DashFontWeight.medium, color: rgba(232.0, 240.0, 251.0, 0.96), align: DashTextAlign.right, kern: 10.0)
    } else {
        canvas.drawText(text: feBigCaption(mode), x: 974.0, y: 348.0, size: 16.0, weight: DashFontWeight.bold, color: rgba(232.0, 240.0, 251.0, 0.96), align: DashTextAlign.right, kern: 4.0)
    }
}

private func feLeft(canvas: DashCanvas, ctx: DashThemeContext, s: TelemetrySnapshot, sx: Double, sy: Double, u: Double, mode: Int, accent: DashColor, accent2: DashColor, gearName: String, gearRaw: Int, kw: Double, isRegen: Bool, alpha: Double, t: Double) {
    let ink = rgba(238.0, 243.0, 251.0, alpha)
    let lab = rgba(140.0, 150.0, 168.0, alpha)
    let dim = rgba(138.0, 148.0, 168.0, alpha)
    let xL = 50.0 - (1.0 - alpha) * 16.0
    // 虹彩圆点 + 标题
    canvas.fillCircle(cx: 57.0, cy: 45.0, radius: 6.0, color: withAlpha(accent, alpha))
    canvas.fillCircle(cx: 55.0, cy: 43.0, radius: 2.4, color: withAlpha(accent2, 0.9 * alpha))
    canvas.drawText(text: "MUSE · FERRO 08", x: 74.0, y: 45.0, size: 12.0, weight: DashFontWeight.semibold, color: rgba(169.0, 182.0, 201.0, alpha), align: DashTextAlign.left, kern: 4.6)

    canvas.setFontDesign(design: DashFontDesign.standard)
    let gs = gearName == "ZEEHO SPORT" ? 40.0 : 56.0
    canvas.drawText(text: gearName, x: xL - 4.0, y: 112.0, size: gs * u, weight: DashFontWeight.bold, color: ink, align: DashTextAlign.left, kern: 9.0)
    canvas.setFontDesign(design: DashFontDesign.mecha)
    canvas.drawLine(x1: 52.0, y1: 164.0, x2: 420.0, y2: 164.0, color: rgba(140.0, 150.0, 170.0, 0.22 * alpha), width: 1.0, cap: DashLineCap.round)
    canvas.drawLine(x1: 52.0, y1: 164.0, x2: 200.0, y2: 164.0, color: withAlpha(accent, 0.92 * alpha), width: 1.6, cap: DashLineCap.round)

    var i = 0
    while i < 5 {
        let y = 210.0 + toDouble(i) * 31.0
        canvas.fillCircle(cx: 55.0, cy: y, radius: 2.8, color: withAlpha(i % 2 == 0 ? accent : accent2, 0.95 * alpha))
        if i == 0 {
            feLineRow(canvas, 70.0, 422.0, y, "BATTERY", feBattText(ctx), lab, ink, alpha)
        }
        if i == 1 {
            feLineRow(canvas, 70.0, 422.0, y, "RANGE", feRangeText(s), lab, ink, alpha)
        }
        if i == 2 {
            feLineRow(canvas, 70.0, 422.0, y, "POWER", fePowerText(kw), lab, isRegen ? accent2 : ink, alpha)
        }
        if i == 3 {
            feLineRow(canvas, 70.0, 422.0, y, "VOLT", ctx.battery.voltageText ?? "--", lab, ink, alpha)
        }
        if i == 4 {
            feLineRow(canvas, 70.0, 422.0, y, "TRIP", "\(fmt1(s.displayedTripDistanceKm)) km", lab, ink, alpha)
        }
        i = i + 1
    }
    canvas.drawText(text: "FERROFLUID · 22 SPIKES · SP 53", x: 52.0, y: 446.0, size: 11.0, weight: DashFontWeight.semibold, color: dim, align: DashTextAlign.left, kern: 3.6)
}

private func feLineRow(canvas: DashCanvas, _ xl: Double, _ xr: Double, _ y: Double, _ label: String, _ value: String, _ labCol: DashColor, _ valCol: DashColor, _ alpha: Double) {
    canvas.drawText(text: label, x: xl, y: y, size: 12.5, weight: DashFontWeight.semibold, color: labCol, align: DashTextAlign.left, kern: 2.6)
    canvas.drawText(text: value, x: xr, y: y, size: 20.0, weight: DashFontWeight.semibold, color: valCol, align: DashTextAlign.right)
}

private func feStrip(canvas: DashCanvas, ctx: DashThemeContext, s: TelemetrySnapshot, sx: Double, sy: Double, u: Double, mode: Int, accent: DashColor, gearName: String, gearRaw: Int, kw: Double, isRegen: Bool, alpha: Double, t: Double) {
    feMusicStrip(canvas, ctx, s, sx, sy, u, mode, accent, gearRaw, kw, isRegen, alpha, rgba(12.0, 12.0, 18.0, 0.92), rgba(160.0, 180.0, 210.0, 0.26), rgba(238.0, 243.0, 251.0, 1.0), rgba(140.0, 150.0, 168.0, 1.0))
}

private func feLyric(canvas: DashCanvas, ctx: DashThemeContext, s: TelemetrySnapshot, sx: Double, sy: Double, u: Double, mode: Int, accent: DashColor, accent2: DashColor, alpha: Double, t: Double) {
    feMusicStage(canvas, ctx, s, sx, sy, u, accent, accent2, alpha, t, 18, rgba(238.0, 243.0, 251.0, 1.0), rgba(140.0, 150.0, 168.0, 1.0), rgba(12.0, 12.0, 18.0, 0.94), rgba(160.0, 180.0, 210.0, 0.28), 1)
}

// ---------- SPORT 过场（1.2s）：中心磁流体爆裂 + ZEEHO SPORT ----------
private func feCinema(canvas: DashCanvas, _ el: Double) {
    let bg = rgba(6.0, 6.0, 10.0)
    let violet = rgba(176.0, 107.0, 255.0)
    let cyan = rgba(77.0, 224.0, 255.0)
    let gold = rgba(255.0, 226.0, 122.0)
    let aIn = smoothstep(dClamp(el / 0.14, 0.0, 1.0))
    let aOut = 1.0 - smoothstep(dClamp((el - 1.0) / 0.2, 0.0, 1.0))
    let a = aIn * aOut
    canvas.fillRect(rect: DashRect(x: 0.0, y: 0.0, width: 1024.0, height: 480.0), color: withAlpha(bg, 0.88 * a))

    let p1 = smoothstep(dClamp((el - 0.02) / 0.3, 0.0, 1.0))
    let settle = 1.0 - 0.35 * smoothstep(dClamp((el - 0.55) / 0.5, 0.0, 1.0))
    let rout = 80.0 + 300.0 * p1 * settle
    if p1 > 0.02 && aOut > 0.01 {
        feBlob(canvas, 512.0, 240.0, 66.0 + 70.0 * p1, rout, violet, cyan, el * 1.4, 0.9 * aOut, el * 0.9)
        // 冲击环
        let ringR = 90.0 + 430.0 * p1 * settle
        canvas.drawArc(cx: 512.0, cy: 240.0, radius: ringR, startDeg: 0.0, endDeg: 360.0, color: withAlpha(gold, 0.5 * (1.0 - p1) * aOut), lineWidth: 2.4, cap: DashLineCap.butt)
    }
    let p2 = smoothstep(dClamp((el - 0.16) / 0.26, 0.0, 1.0)) * aOut
    canvas.setFontDesign(design: DashFontDesign.standard)
    canvas.drawText(text: "ZEEHO", x: 512.0, y: 198.0, size: 88.0, weight: DashFontWeight.heavy, color: rgba(255.0, 255.0, 255.0, p2), align: DashTextAlign.center, kern: 16.0, glowColor: withAlpha(cyan, 0.45 * p2))
    canvas.drawGradientText(text: "SPORT", x: 512.0, y: 294.0, size: 120.0, colors: [rgba(255.0, 255.0, 255.0, p2), rgba(255.0, 226.0, 122.0, p2), rgba(255.0, 107.0, 208.0, p2)], glowColor: withAlpha(violet, 0.55 * p2), skew: 0.0, align: DashTextAlign.center, kern: 12.0, horizontal: false)
    canvas.setFontDesign(design: DashFontDesign.mecha)
    let p3 = smoothstep(dClamp((el - 0.26) / 0.2, 0.0, 1.0)) * aOut
    canvas.drawText(text: "GEAR 04 · ZEEHO SPORT · 22 SPIKES", x: 512.0, y: 394.0, size: 14.0, weight: DashFontWeight.semibold, color: rgba(232.0, 240.0, 251.0, 0.92 * p3), align: DashTextAlign.center, kern: 4.4)
}

// ---------- 氮气：磁刺爆发 + 冲击环 + 油膜边条（零灯柱） ----------
public func drawFerroNitro(canvas: DashCanvas, ctx: NitroEffectContext) {
    let nm = dClamp(ctx.fx.activeMix, 0.0, 1.0)
    if nm <= 0.01 { return }
    let sp = ctx.screen
    let wW = sp.width - sp.leftInset - sp.rightInset
    let wH = sp.height - sp.topInset - sp.bottomInset
    let sx = wW / 1024.0
    let sy = wH / 480.0
    let mode = feModeFromGear(ctx.s.vehicleGear)
    let acc = feC1(mode)
    let acc2 = feC2(mode)
    let nt = ctx.fx.effectTime
    let cyan = rgba(77.0, 224.0, 255.0)
    let violet = rgba(176.0, 107.0, 255.0)
    let gold = rgba(255.0, 226.0, 122.0)
    let pi = 3.141592653589793

    canvas.save()
    canvas.clipOutKeepouts()
    canvas.translate(dx: sp.leftInset, dy: sp.topInset)
    canvas.scale(sx: sx, sy: sy)

    // 从右侧表盘向外爆发的磁刺
    let cx = 880.0
    let cy = 236.0
    let pulse = 0.72 + 0.28 * dSin(nt * 14.0)
    var i = 0
    while i < 22 {
        let th = toDouble(i) * 6.283185307 / 22.0 + nt * 0.25
        let r1 = 150.0 + 30.0 * dSin(nt * 9.0 + toDouble(i))
        let r2 = r1 + (70.0 + 120.0 * feHash(i + 5)) * nm * pulse
        let w = 0.085 + 0.04 * feHash(i + 11)
        let x1 = cx + r1 * dCos(th - w)
        let y1 = cy + r1 * dSin(th - w)
        let x2 = cx + r2 * dCos(th)
        let y2 = cy + r2 * dSin(th)
        let x3 = cx + r1 * dCos(th + w)
        let y3 = cy + r1 * dSin(th + w)
        let col = i % 3 == 0 ? cyan : (i % 3 == 1 ? acc : gold)
        feTri(canvas, cx + r1 * 0.9 * dCos(th - w * 0.4), cy + r1 * 0.9 * dSin(th - w * 0.4), x2, y2, cx + r1 * 0.9 * dCos(th + w * 0.4), cy + r1 * 0.9 * dSin(th + w * 0.4), withAlpha(col, 0.55 * nm))
        canvas.fillCircle(cx: x1, cy: y1, radius: 1.6, color: withAlpha(col, 0.5 * nm))
        canvas.fillCircle(cx: x3, cy: y3, radius: 1.6, color: withAlpha(col, 0.5 * nm))
        i = i + 1
    }
    // 扩散冲击环
    var r = 0
    while r < 3 {
        let rr = 120.0 + toDouble(r) * 46.0 + feFrac(nt * 0.9) * 120.0
        let ra = nm * (1.0 - feFrac(nt * 0.9)) * (0.42 - toDouble(r) * 0.1)
        canvas.drawArc(cx: cx, cy: cy, radius: rr, startDeg: 0.0, endDeg: 360.0, color: withAlpha(violet, ra), lineWidth: 2.0, cap: DashLineCap.butt)
        r = r + 1
    }
    // 油膜边条（上：青→紫→金；下：反向）
    canvas.fillLinearGradient(rect: DashRect(x: 0.0, y: 0.0, width: 1024.0, height: 9.0), x1: 0.0, y1: 0.0, x2: 1024.0, y2: 0.0, colors: [withAlpha(cyan, 0.0), withAlpha(cyan, 0.8 * nm), withAlpha(violet, 0.8 * nm), withAlpha(gold, 0.8 * nm), withAlpha(gold, 0.0)], locations: [0.0, 0.2, 0.5, 0.8, 1.0])
    canvas.fillLinearGradient(rect: DashRect(x: 0.0, y: 471.0, width: 1024.0, height: 9.0), x1: 0.0, y1: 0.0, x2: 1024.0, y2: 0.0, colors: [withAlpha(gold, 0.0), withAlpha(gold, 0.8 * nm), withAlpha(violet, 0.8 * nm), withAlpha(cyan, 0.8 * nm), withAlpha(cyan, 0.0)], locations: [0.0, 0.2, 0.5, 0.8, 1.0])
    // 飞溅光点
    var d = 0
    while d < 14 {
        let ph = feFrac(nt * (0.8 + feHash(d + 20) * 0.7) + feHash(d + 30))
        let th = feHash(d + 40) * 6.283185307
        let rr = 140.0 + ph * 320.0
        let px = cx + rr * dCos(th) * 0.72
        let py = cy + rr * dSin(th) * 0.66
        let a = nm * (1.0 - ph) * 0.7
        if a > 0.02 {
            canvas.drawArc(cx: px, cy: py, radius: 2.4 + 2.8 * feHash(d + 50), startDeg: 0.0, endDeg: 360.0, color: withAlpha(d % 2 == 0 ? cyan : gold, a), lineWidth: 1.6, cap: DashLineCap.butt)
        }
        d = d + 1
    }
    if nt >= 0.0 && nt < 0.14 {
        canvas.fillRect(rect: DashRect(x: 0.0, y: 0.0, width: 1024.0, height: 480.0), color: rgba(226.0, 238.0, 255.0, (1.0 - nt / 0.14) * 0.24))
    }
    canvas.restore()
}
