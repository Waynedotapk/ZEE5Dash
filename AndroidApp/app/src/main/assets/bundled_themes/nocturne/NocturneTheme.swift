// Copyright (c) 2026 MUSE & ZEE5Dash Contributors
// NOCTURNE v1.0 — Long-Exposure Light-Trail Cluster for ZEEHO AE5i (1024x480)
// warm black night · five orange/amber light trails + 26 bokeh discs · right-anchored 238px warm numeral
// with 7-layer motion ghosts · music stage (90% numeral stays right) · converging sport cinema · flare nitro

import Foundation

// @ninebot-theme
// id: nocturne
// name: NOCTURNE
// shortTag: NOCTURNE
// subtitle: 长曝光摄影 · 暖橙光轨 · 焦外散景 · 七层拖影数字 · 耀斑氮气
// author: MUSE
// appearance: dark
// brands: all
// screens: all
// tags: photo, night, warm, gear, music
// entry: drawNocturneTheme
// nitroEntry: drawNocturneNitro
// nitroOpaqueTakeover: false
// reactive: true
// navigation: false
// mapBackdrop: false
// continuousDynamic: false
// usesGear: true
// customWallpaper: false


private let noRad: Double = 0.017453292519943295
private let noTau: Double = 6.283185307179586
private let noPi: Double = 3.141592653589793

private let noPalette = DashThemePalette(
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

private func noModeFromGear(_ gear: VehicleGearReading) -> Int {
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

private func noMode(_ ctx: DashThemeContext) -> Int {
    return noModeFromGear(ctx.effectiveGear)
}

private func noAccent(_ mode: Int) -> DashColor {
    if mode == -2 { return rgba(138.0, 174.0, 214.0) }
    if mode == 0 || mode == 5 { return rgba(56.0, 178.0, 255.0) }
    if mode == -1 { return rgba(255.0, 122.0, 28.0) }
    if mode == 1 { return rgba(154.0, 166.0, 182.0) }
    if mode == 2 { return rgba(34.0, 232.0, 188.0) }
    if mode == 4 { return rgba(255.0, 32.0, 62.0) }
    return rgba(255.0, 182.0, 48.0)
}

private func noName(_ mode: Int) -> String {
    if mode == -2 { return "PARK" }
    if mode == 0 { return "HILL HOLD" }
    if mode == 5 { return "NEUTRAL" }
    if mode == -1 { return "REVERSE" }
    if mode == 1 { return "ASSIST" }
    if mode == 2 { return "ECO" }
    if mode == 4 { return "ZEEHO SPORT" }
    return "STREET"
}

private func noRaw(_ mode: Int) -> Int {
    if mode >= 1 && mode <= 4 { return mode }
    return 0
}

private func noLockGlyph(_ mode: Int) -> String {
    if mode == -2 { return "P" }
    if mode == 0 { return "H" }
    return ""
}

private func noLockSub(_ mode: Int) -> String {
    if mode == -2 { return "LOCKED" }
    if mode == 0 { return "HOLD" }
    return ""
}

private func noLetter(_ mode: Int) -> String {
    if mode == -2 { return "P" }
    if mode == 0 { return "H" }
    if mode == 5 { return "N" }
    if mode == -1 { return "R" }
    return ""
}

private func noMd(_ mode: Int) -> DashColor {
    if mode == -2 { return rgba(40.0, 48.0, 62.0) }
    if mode == 0 || mode == 5 { return rgba(38.0, 50.0, 68.0) }
    if mode == 2 { return rgba(42.0, 60.0, 70.0) }
    if mode == 3 { return rgba(62.0, 56.0, 46.0) }
    if mode == 4 { return rgba(40.0, 42.0, 50.0) }
    if mode == -1 { return rgba(66.0, 48.0, 36.0) }
    return rgba(48.0, 53.0, 62.0)
}

private func noMl(_ mode: Int) -> DashColor {
    if mode == -2 { return rgba(168.0, 184.0, 206.0) }
    if mode == 0 || mode == 5 { return rgba(178.0, 202.0, 232.0) }
    if mode == 2 { return rgba(194.0, 222.0, 230.0) }
    if mode == 3 { return rgba(226.0, 212.0, 188.0) }
    if mode == 4 { return rgba(178.0, 184.0, 198.0) }
    if mode == -1 { return rgba(226.0, 196.0, 164.0) }
    return rgba(186.0, 192.0, 204.0)
}

private func noFmtMMSS(_ totalSec: Double) -> String {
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



private func noPill(canvas: DashCanvas, _ x: Double, _ y: Double, _ w: Double, _ h: Double, _ r: Double, _ fill: DashColor) {
    if w <= 0.1 || h <= 0.1 { return }
    canvas.drawPill(rect: DashRect(x: x, y: y, width: w, height: h), fill: fill, stroke: rgba(0.0, 0.0, 0.0, 0.0), radius: r)
}

private func noPill2(canvas: DashCanvas, _ x: Double, _ y: Double, _ w: Double, _ h: Double, _ r: Double, _ fill: DashColor, _ stroke: DashColor) {
    if w <= 0.1 || h <= 0.1 { return }
    canvas.drawPill(rect: DashRect(x: x, y: y, width: w, height: h), fill: fill, stroke: stroke, radius: r)
}

private func noSeg(canvas: DashCanvas, _ x1: Double, _ y1: Double, _ x2: Double, _ y2: Double, _ color: DashColor, _ w: Double) {
    canvas.drawLine(x1: x1, y1: y1, x2: x2, y2: y2, color: color, width: w, cap: DashLineCap.butt)
}

private func noSegR(canvas: DashCanvas, _ x1: Double, _ y1: Double, _ x2: Double, _ y2: Double, _ color: DashColor, _ w: Double) {
    canvas.drawLine(x1: x1, y1: y1, x2: x2, y2: y2, color: color, width: w, cap: DashLineCap.round)
}

private func noDot(canvas: DashCanvas, _ x: Double, _ y: Double, _ r: Double, _ color: DashColor) {
    canvas.fillCircle(cx: x, cy: y, radius: r, color: color)
}

private func noRing(canvas: DashCanvas, _ cx: Double, _ cy: Double, _ r: Double, _ color: DashColor, _ w: Double) {
    canvas.drawArc(cx: cx, cy: cy, radius: r, startDeg: 0.0, endDeg: 360.0, color: color, lineWidth: w, cap: DashLineCap.butt)
}

private func noTri(canvas: DashCanvas, _ x1: Double, _ y1: Double, _ x2: Double, _ y2: Double, _ x3: Double, _ y3: Double, _ fill: DashColor) {
    let path = DashPath()
    path.moveTo(x1, y1)
    path.lineTo(x2, y2)
    path.lineTo(x3, y3)
    path.close()
    canvas.fillPath(path: path, color: fill)
}

private func noQuad(canvas: DashCanvas, _ x1: Double, _ y1: Double, _ x2: Double, _ y2: Double, _ x3: Double, _ y3: Double, _ x4: Double, _ y4: Double, _ fill: DashColor) {
    let path = DashPath()
    path.moveTo(x1, y1)
    path.lineTo(x2, y2)
    path.lineTo(x3, y3)
    path.lineTo(x4, y4)
    path.close()
    canvas.fillPath(path: path, color: fill)
}

private func noQuadS(canvas: DashCanvas, _ x1: Double, _ y1: Double, _ x2: Double, _ y2: Double, _ x3: Double, _ y3: Double, _ x4: Double, _ y4: Double, _ fill: DashColor, _ stroke: DashColor, _ sw: Double) {
    let path = DashPath()
    path.moveTo(x1, y1)
    path.lineTo(x2, y2)
    path.lineTo(x3, y3)
    path.lineTo(x4, y4)
    path.close()
    canvas.fillPath(path: path, color: fill)
    canvas.strokePath(path: path, color: stroke, lineWidth: sw, cap: DashLineCap.butt, join: DashLineJoin.miter)
}

private func noHair(canvas: DashCanvas, _ x: Double, _ y: Double, _ w: Double, _ h: Double, _ color: DashColor) {
    canvas.fillRect(rect: DashRect(x: x, y: y, width: w, height: h), color: color)
}



// 齐平分段条（frac 0..1；halo=1 时带柔光底）
private func noSegBarH(canvas: DashCanvas, _ x: Double, _ y: Double, _ w: Double, _ h: Double, _ n: Int, _ frac: Double, _ col: DashColor, _ alpha: Double, _ gap: Double, _ radius: Double, _ halo: Double) {
    if n <= 0 || w <= 1.0 { return }
    let sw = (w - gap * toDouble(n - 1)) / toDouble(n)
    var i = 0
    while i < n {
        let bx = x + toDouble(i) * (sw + gap)
        noPill(canvas, bx, y, sw, h, radius, rgba(28.0, 35.0, 48.0, 0.95 * alpha))
        let f = dClamp(frac * toDouble(n) - toDouble(i), 0.0, 1.0)
        if f > 0.02 {
            let fw = dMax(sw * 0.18, sw * f)
            if halo > 0.01 {
                noPill(canvas, bx - 1.0, y - 1.5, fw + 2.0, h + 3.0, radius + 1.0, withAlpha(col, 0.20 * alpha * halo))
            }
            noPill2(canvas, bx, y, fw, h, radius, withAlpha(col, 0.95 * alpha), withAlpha(lightenColor(col, 0.25), 0.45 * alpha))
        }
        i = i + 1
    }
}

// 斜切分段条（平行四边形）
private func noSegBarSkew(canvas: DashCanvas, _ x: Double, _ y: Double, _ w: Double, _ h: Double, _ n: Int, _ frac: Double, _ col: DashColor, _ alpha: Double, _ sk: Double, _ gap: Double) {
    if n <= 0 || w <= 1.0 { return }
    let sw = (w - gap * toDouble(n - 1) - sk) / toDouble(n)
    var i = 0
    while i < n {
        let bx = x + toDouble(i) * (sw + gap)
        noQuad(canvas, bx + sk, y, bx + sk + sw, y, bx + sw, y + h, bx, y + h, rgba(28.0, 35.0, 48.0, 0.95 * alpha))
        let f = dClamp(frac * toDouble(n) - toDouble(i), 0.0, 1.0)
        if f > 0.02 {
            let fw = sw * f
            noQuadS(canvas, bx + sk, y, bx + sk + fw, y, bx + fw, y + h, bx, y + h, withAlpha(col, 0.95 * alpha), withAlpha(lightenColor(col, 0.3), 0.4 * alpha), 1.0)
        }
        i = i + 1
    }
}

// 中心零位双极条（kw：负=动能回收，正=输出）
private func noBiBarH(canvas: DashCanvas, _ x: Double, _ y: Double, _ w: Double, _ h: Double, _ n: Int, _ zeroIdx: Int, _ kw: Double, _ alpha: Double, _ posCol: DashColor, _ negCol: DashColor, _ gap: Double, _ halo: Double) {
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
private func noBiBarSkew(canvas: DashCanvas, _ x: Double, _ y: Double, _ w: Double, _ h: Double, _ n: Int, _ zeroIdx: Int, _ kw: Double, _ alpha: Double, _ posCol: DashColor, _ negCol: DashColor) {
    if n <= 0 || w <= 1.0 { return }
    let gap = 2.0
    let sk = 4.0
    let sw = (w - gap * toDouble(n - 1) - sk) / toDouble(n)
    var i = 0
    while i < n {
        let bx = x + toDouble(i) * (sw + gap)
        noQuad(canvas, bx + sk, y, bx + sk + sw, y, bx + sw, y + h, bx, y + h, rgba(26.0, 33.0, 46.0, 0.95 * alpha))
        i = i + 1
    }
    let negN = zeroIdx
    let posN = n - zeroIdx
    if kw < -0.03 {
        let cnt = roundInt(dClamp(-kw / 1.5, 0.0, 1.0) * toDouble(negN))
        var j = 0
        while j < cnt {
            let bx = x + toDouble(zeroIdx - 1 - j) * (sw + gap)
            noQuad(canvas, bx + sk, y, bx + sk + sw, y, bx + sw, y + h, bx, y + h, withAlpha(negCol, 0.95 * alpha))
            j = j + 1
        }
    } else {
        let cnt = roundInt(dClamp(kw / 7.2, 0.0, 1.0) * toDouble(posN))
        var j = 0
        while j < cnt {
            let t = toDouble(j) / toDouble(iMax(1, posN - 1))
            let col = mixColor(posCol, rgba(255.0, 255.0, 255.0), 0.10 + 0.40 * t)
            let bx = x + toDouble(zeroIdx + j) * (sw + gap)
            noQuad(canvas, bx + sk, y, bx + sk + sw, y, bx + sw, y + h, bx, y + h, withAlpha(col, 0.95 * alpha))
            j = j + 1
        }
    }
    let zx = x + w * (toDouble(zeroIdx) / toDouble(n))
    canvas.fillRect(rect: DashRect(x: zx - 0.7, y: y - 4.0, width: 1.4, height: h + 8.0), color: rgba(230.0, 240.0, 252.0, 0.55 * alpha))
}



// ===========================================================================
// 数值右锚家族共享骨架（7 档主/副色、数据行、音乐态左条与中栏、主入口）
// ===========================================================================

private func noC1(_ mode: Int) -> DashColor {
    if mode == -2 { return rgba(150, 160, 190) }
    if (mode == 0 || mode == 5) { return rgba(255, 190, 120) }
    if mode == -1 { return rgba(255, 120, 90) }
    if mode == 1 { return rgba(214, 196, 170) }
    if mode == 2 { return rgba(255, 208, 138) }
    if mode == 3 { return rgba(255, 154, 77) }
    if mode == 4 { return rgba(255, 74, 56) }
    return rgba(255, 154, 77)
}

private func noC2(_ mode: Int) -> DashColor {
    if mode == -2 { return rgba(96, 104, 126) }
    if (mode == 0 || mode == 5) { return rgba(255, 120, 60) }
    if mode == -1 { return rgba(255, 190, 120) }
    if mode == 1 { return rgba(170, 150, 130) }
    if mode == 2 { return rgba(255, 150, 80) }
    if mode == 3 { return rgba(255, 90, 60) }
    if mode == 4 { return rgba(255, 184, 96) }
    return rgba(255, 90, 60)
}

// 主字：正向档显示速度数字，锁止档显示 P / H / N / R
private func noBig(_ s: TelemetrySnapshot, _ mode: Int) -> String {
    if mode == -2 { return "P" }
    if mode == 0 { return "H" }
    if mode == 5 { return "N" }
    if mode == -1 { return "R" }
    return dashboardSpeedText(s)
}

private func noBigCaption(_ mode: Int) -> String {
    if mode == -2 { return "PARK · LOCKED" }
    if mode == 0 { return "HILL HOLD" }
    if mode == 5 { return "NEUTRAL" }
    if mode == -1 { return "REVERSE" }
    return "KM/H"
}

private func noRow(canvas: DashCanvas, _ xl: Double, _ xr: Double, _ y: Double, _ label: String, _ value: String, _ labCol: DashColor, _ valCol: DashColor, _ alpha: Double, _ ls: Double, _ vs: Double, _ kern: Double) {
    canvas.drawText(text: label, x: xl, y: y, size: ls, weight: DashFontWeight.semibold, color: withAlpha(labCol, alpha), align: DashTextAlign.left, kern: kern)
    canvas.drawText(text: value, x: xr, y: y, size: vs, weight: DashFontWeight.bold, color: withAlpha(valCol, alpha), align: DashTextAlign.right)
}

private func noPowerText(_ kw: Double) -> String {
    return "\(fmt1(kw)) kW"
}

private func noRangeText(_ s: TelemetrySnapshot) -> String {
    var out: String = "--"
    if let rk = s.vehicleRangeKm { out = "\(fmt0(rk)) km" }
    return out
}

private func noBattText(_ ctx: DashThemeContext) -> String {
    if !ctx.battery.hasData { return "--" }
    return ctx.battery.percentText
}

// ---------- 音乐态左条（保留 电量% / 续航 / 功率 / 电压 / 行程 / 时钟） ----------
private func noMusicStrip(canvas: DashCanvas, ctx: DashThemeContext, s: TelemetrySnapshot, sx: Double, sy: Double, u: Double, mode: Int, accent: DashColor, gearRaw: Int, kw: Double, isRegen: Bool, alpha: Double, panel: DashColor, stroke: DashColor, ink: DashColor, sub: DashColor) {
    let x0 = 22.0 - (1.0 - alpha) * 22.0
    let y0 = 24.0
    let noCol = rgba(0.0, 0.0, 0.0, 0.0)
    if panel.a > 0.01 {
        canvas.drawSolidCard(rect: DashRect(x: x0, y: y0, width: 214.0, height: 432.0), fill: withAlpha(panel, panel.a * alpha), stroke: withAlpha(stroke, stroke.a * alpha), radius: 12.0)
    }
    canvas.fillRect(rect: DashRect(x: x0 + 18.0, y: y0 + 22.0, width: 4.0, height: 14.0), color: withAlpha(accent, alpha))
    canvas.drawText(text: "NOW PLAYING", x: x0 + 30.0, y: y0 + 29.0, size: 10.0, weight: DashFontWeight.bold, color: withAlpha(accent, alpha), align: DashTextAlign.left, kern: 2.2)
    canvas.setFontDesign(design: DashFontDesign.standard)
    canvas.drawText(text: noName(mode), x: x0 + 18.0, y: y0 + 58.0, size: 22.0, weight: DashFontWeight.bold, color: withAlpha(ink, alpha), align: DashTextAlign.left, kern: 0.8)
    canvas.setFontDesign(design: DashFontDesign.mecha)
    canvas.drawText(text: "GEAR \(fmtInt2(gearRaw)) · LYRIC", x: x0 + 18.0, y: y0 + 84.0, size: 9.5, weight: DashFontWeight.semibold, color: withAlpha(sub, alpha), align: DashTextAlign.left, kern: 1.8)
    canvas.fillRect(rect: DashRect(x: x0 + 18.0, y: y0 + 100.0, width: 178.0, height: 1.0), color: withAlpha(sub, 0.32 * alpha))

    let pct = toDouble(ctx.battery.percent ?? 0.0)
    let low = ctx.battery.hasData && pct <= 15.0
    let pctCol = low ? rgba(255.0, 74.0, 88.0) : ink
    canvas.drawText(text: "BATTERY", x: x0 + 18.0, y: y0 + 120.0, size: 10.0, weight: DashFontWeight.semibold, color: withAlpha(sub, alpha), align: DashTextAlign.left, kern: 1.8)
    canvas.drawText(text: noBattText(ctx), x: x0 + 18.0, y: y0 + 150.0, size: 30.0, weight: DashFontWeight.heavy, color: withAlpha(pctCol, alpha), align: DashTextAlign.left, kern: 0.4)
    canvas.drawPill(rect: DashRect(x: x0 + 18.0, y: y0 + 174.0, width: 178.0, height: 4.0), fill: withAlpha(sub, 0.30 * alpha), stroke: noCol, radius: 2.0)
    if pct > 1.0 {
        let fw = dMax(4.0, 178.0 * dClamp(pct / 100.0, 0.0, 1.0))
        canvas.drawPill(rect: DashRect(x: x0 + 18.0, y: y0 + 174.0, width: fw, height: 4.0), fill: withAlpha(accent, alpha), stroke: noCol, radius: 2.0)
    }

    noRow(canvas, x0 + 18.0, x0 + 196.0, y0 + 208.0, "RANGE", noRangeText(s), sub, ink, alpha, 10.0, 16.0, 1.6)
    noRow(canvas, x0 + 18.0, x0 + 196.0, y0 + 238.0, "POWER", noPowerText(kw), sub, isRegen ? accent : ink, alpha, 10.0, 16.0, 1.6)
    noRow(canvas, x0 + 18.0, x0 + 196.0, y0 + 268.0, "VOLT", ctx.battery.voltageText ?? "--", sub, ink, alpha, 10.0, 16.0, 1.6)
    noRow(canvas, x0 + 18.0, x0 + 196.0, y0 + 298.0, "TRIP", "\(fmt1(s.displayedTripDistanceKm)) km", sub, ink, alpha, 10.0, 16.0, 1.6)

    canvas.fillRect(rect: DashRect(x: x0 + 18.0, y: y0 + 326.0, width: 178.0, height: 1.0), color: withAlpha(sub, 0.32 * alpha))
    canvas.drawText(text: snapshotClockText(s), x: x0 + 18.0, y: y0 + 402.0, size: 20.0, weight: DashFontWeight.heavy, color: withAlpha(ink, alpha), align: DashTextAlign.left, monoDigits: true, kern: 0.8)
}

// ---------- 音乐态中栏（封面 / 歌名 / 大字歌词 / 进度；style 0 无板 1 圆角卡 2 直角板） ----------
private func noMusicStage(canvas: DashCanvas, ctx: DashThemeContext, s: TelemetrySnapshot, sx: Double, sy: Double, u: Double, accent: DashColor, accent2: DashColor, alpha: Double, t: Double, wrapU: Int, ink: DashColor, sub: DashColor, panel: DashColor, stroke: DashColor, style: Int) {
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
    canvas.drawText(text: noFmtMMSS(s.mediaDurationSec * prog), x: px0, y: 170.0, size: 9.5, weight: DashFontWeight.semibold, color: withAlpha(sub, alpha), align: DashTextAlign.left, monoDigits: true, kern: 0.5)
    canvas.drawText(text: noFmtMMSS(s.mediaDurationSec), x: px0 + pwid, y: 170.0, size: 9.5, weight: DashFontWeight.semibold, color: withAlpha(sub, alpha), align: DashTextAlign.right, monoDigits: true, kern: 0.5)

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
public func drawNocturneTheme(
    canvas: DashCanvas,
    powerFX: PowerFXState,
    reactiveFX: ReactiveThemeState,
    s: TelemetrySnapshot
) {
    let ctx = beginReactiveThemeFrame(themeKey: "nocturne", canvas: canvas, state: reactiveFX, powerFX: powerFX, s: s)
    let stage = resolveResponsiveStage(ctx: ctx, policy: UpperLayoutPolicy.expandHeroWhenNoNav)
    let work = stage.workRect
    let sx = work.width / 1024.0
    let sy = work.height / 480.0
    let u = dMin(sx, sy)
    let mode = noMode(ctx)
    let accent = noC1(mode)
    let accent2 = noC2(mode)
    let gearName = noName(mode)
    let gearRaw = noRaw(mode)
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

    noBg(canvas, ctx, s, sx, sy, u, mode, accent, accent2, gearRaw, kw, isRegen, musicMix, t, nm, sFrac)
    noNumeral(canvas, s, mode, accent, accent2, musicMix, t, nm)

    let aR = 1.0 - smoothstep(dClamp(musicMix / 0.55, 0.0, 1.0))
    if aR > 0.01 {
        noLeft(canvas, ctx, s, sx, sy, u, mode, accent, accent2, gearName, gearRaw, kw, isRegen, aR, t)
    }
    let aM = smoothstep(dClamp(musicMix / 0.7, 0.0, 1.0))
    if aM > 0.01 {
        noStrip(canvas, ctx, s, sx, sy, u, mode, accent, gearName, gearRaw, kw, isRegen, aM, t)
        noLyric(canvas, ctx, s, sx, sy, u, mode, accent, accent2, aM, t)
    }

    if mode == 4 && ctx.effectiveGear.hasData && ctx.fx.gearShiftElapsedSec >= 0.0 && ctx.fx.gearShiftElapsedSec < 1.2 {
        noCinema(canvas, ctx.fx.gearShiftElapsedSec)
    }
    canvas.restore()
}

// ---------- 轨道 / 圆弧小工具（指针与弧线共用） ----------
private func noRad2(_ deg: Double) -> Double {
    return deg * 0.017453292519943295
}

private func noPtX(_ cx: Double, _ r: Double, _ deg: Double) -> Double {
    return cx + r * dCos(noRad2(deg))
}

private func noPtY(_ cy: Double, _ r: Double, _ deg: Double) -> Double {
    return cy + r * dSin(noRad2(deg))
}

private func noFrac(_ v: Double) -> Double {
    return v - toDouble(floorInt(v))
}

private func noHash(_ i: Int) -> Double {
    return hashUnit(i, 7)
}

private func noArcLine(canvas: DashCanvas, _ cx: Double, _ cy: Double, _ r: Double, _ a0: Double, _ a1: Double, _ col: DashColor, _ w: Double, _ cap: DashLineCap) {
    canvas.drawArc(cx: cx, cy: cy, radius: r, startDeg: a0, endDeg: a1, color: col, lineWidth: w, cap: cap)
}


// ===========================================================================
// NOCTURNE · 长曝光 — 夜景摄影 / 暖橙光轨 + 焦外散景 + 拖影数字
// 右侧 238px 暖白渐变速度字 + 7 层拖影；左侧细字档位与五行走廊数据
// ===========================================================================


private func noWarm(_ k: Int) -> DashColor {
    if k == 0 { return rgba(255.0, 180.0, 107.0) }
    if k == 1 { return rgba(255.0, 122.0, 77.0) }
    if k == 2 { return rgba(255.0, 217.0, 160.0) }
    if k == 3 { return rgba(255.0, 77.0, 109.0) }
    return rgba(255.0, 192.0, 122.0)
}

private func noTrail(canvas: DashCanvas, _ y0: Double, _ amp: Double, _ lam: Double, _ ph: Double, _ t: Double, _ col: DashColor, _ w: Double, _ a: Double) {
    var x = -40.0
    var px = x
    var py = y0 + amp * dSin(x / lam * 6.283185307 + ph + t)
    while x <= 1080.0 {
        let nx = x + 56.0
        let ny = y0 + amp * dSin(nx / lam * 6.283185307 + ph + t)
        canvas.drawLine(x1: px, y1: py, x2: nx, y2: ny, color: withAlpha(col, a), width: w, cap: DashLineCap.round)
        px = nx
        py = ny
        x = nx
    }
}

private func noBokeh(canvas: DashCanvas, _ t: Double, _ nm: Double, _ dim: Double) {
    var i = 0
    while i < 26 {
        let x = 30.0 + noHash(i * 3 + 1) * 964.0
        let y = 36.0 + noHash(i * 3 + 2) * 420.0
        let r0 = noHash(i * 3 + 3)
        let rr = 5.0 + r0 * r0 * 34.0
        let col = noWarm(i % 5)
        let tw = 0.86 + 0.14 * dSin(t * 0.9 + toDouble(i) * 1.3)
        canvas.fillCircle(cx: x, cy: y, radius: rr * (1.0 + 0.10 * nm), color: withAlpha(col, (0.05 + noHash(i + 5) * 0.11) * dim * tw * (1.0 + 0.5 * nm)))
        if rr > 14.0 {
            canvas.drawArc(cx: x, cy: y, radius: rr * 0.86, startDeg: 0.0, endDeg: 360.0, color: withAlpha(col, 0.16 * dim), lineWidth: 1.2, cap: DashLineCap.butt)
        }
        i = i + 1
    }
}

// ---------- 背景：暖黑 + 散景 + 五条光轨 ----------
private func noBg(canvas: DashCanvas, ctx: DashThemeContext, s: TelemetrySnapshot, sx: Double, sy: Double, u: Double, mode: Int, accent: DashColor, accent2: DashColor, gearRaw: Int, kw: Double, isRegen: Bool, musicMix: Double, t: Double, nm: Double, sFrac: Double) {
    canvas.fillRect(rect: DashRect(x: 0.0, y: 0.0, width: 1024.0, height: 480.0), color: rgba(9.0, 6.0, 8.0))
    canvas.fillLinearGradient(rect: DashRect(x: 0.0, y: 0.0, width: 1024.0, height: 480.0), x1: 0.0, y1: 0.0, x2: 0.0, y2: 480.0, colors: [rgba(7.0, 5.0, 9.0), rgba(13.0, 7.0, 8.0), rgba(22.0, 12.0, 10.0)], locations: [0.0, 0.55, 1.0])
    let dim = 1.0 - 0.5 * musicMix + 0.35 * nm
    noBokeh(canvas, t, nm, dim)

    // 光轨：宽晕 + 中段 + 暖白内芯
    let beat = 0.85 + 0.15 * dSin(t * 2.3)
    let a1 = 0.55 * dim * beat * (1.0 + 0.55 * nm)
    let a2 = 0.45 * dim * beat * (1.0 + 0.55 * nm)
    let a3 = 0.35 * dim * beat * (1.0 + 0.55 * nm)
    let a4 = 0.28 * dim * beat * (1.0 + 0.5 * nm)
    let a5 = 0.18 * dim * beat * (1.0 + 0.5 * nm)
    let ph = t * 0.16
    let c1 = rgba(255.0, 160.0, 82.0)
    let c2 = rgba(255.0, 104.0, 68.0)
    let c3 = rgba(255.0, 204.0, 138.0)
    let c4 = rgba(255.0, 207.0, 143.0)
    let c5 = rgba(255.0, 132.0, 82.0)
    let core = rgba(255.0, 243.0, 220.0)
    // 宽晕（低透明度模拟失焦）
    noTrail(canvas, 352.0, 12.0, 320.0, 0.0, ph, c1, 17.0, a1 * 0.30)
    noTrail(canvas, 398.0, 16.0, 420.0, 1.2, ph, c2, 24.0, a2 * 0.28)
    noTrail(canvas, 430.0, 9.0, 520.0, 2.1, ph, c3, 11.0, a3 * 0.30)
    noTrail(canvas, 300.0, 10.0, 380.0, 0.7, ph, c4, 8.0, a4 * 0.32)
    noTrail(canvas, 224.0, 16.0, 280.0, 1.9, ph, c5, 7.0, a5 * 0.34)
    // 主线
    noTrail(canvas, 352.0, 12.0, 320.0, 0.0, ph, c1, 5.6, a1)
    noTrail(canvas, 398.0, 16.0, 420.0, 1.2, ph, c2, 8.6, a2)
    noTrail(canvas, 430.0, 9.0, 520.0, 2.1, ph, c3, 3.6, a3)
    noTrail(canvas, 300.0, 10.0, 380.0, 0.7, ph, c4, 2.8, a4)
    noTrail(canvas, 224.0, 16.0, 280.0, 1.9, ph, c5, 2.2, a5)
    // 暖白内芯
    noTrail(canvas, 352.0, 12.0, 320.0, 0.0, ph, core, 1.8, a1 * 0.85)
    noTrail(canvas, 398.0, 16.0, 420.0, 1.2, ph, core, 2.8, a2 * 0.85)
    noTrail(canvas, 430.0, 9.0, 520.0, 2.1, ph, core, 1.2, a3 * 0.85)
    noTrail(canvas, 300.0, 10.0, 380.0, 0.7, ph, core, 1.0, a4 * 0.85)
    noTrail(canvas, 224.0, 16.0, 280.0, 1.9, ph, core, 0.8, a5 * 0.8)

    // 右区暖光晕
    canvas.drawRadialGradient(cx: 860.0, cy: 226.0, radius: 330.0, colors: [withAlpha(accent, 0.16 + 0.10 * nm), rgba(10.0, 6.0, 8.0, 0.0)], locations: [0.0, 1.0])
    // 暗角
    canvas.drawRadialGradient(cx: 512.0, cy: 240.0, radius: 560.0, colors: [rgba(0.0, 0.0, 0.0, 0.0), rgba(0.0, 0.0, 0.0, 0.0), rgba(0.0, 0.0, 0.0, 0.62)], locations: [0.0, 0.55, 1.0])
}

// ---------- 巨型速度字（右锚 238px → 214px）+ 7 层拖影 ----------
private func noNumeral(canvas: DashCanvas, s: TelemetrySnapshot, mode: Int, accent: DashColor, accent2: DashColor, musicMix: Double, t: Double, nm: Double) {
    let big = noBig(s, mode)
    let size = 238.0 * dLerp(1.0, 0.9, musicMix)
    let xR = 976.0
    let yC = 210.0
    let ghostA = 0.9 + 0.1 * dSin(t * 3.0)
    let spread = 17.0 * (1.0 + 0.35 * nm)
    // 拖影（曝光的残影）
    var k = 7
    while k >= 1 {
        let off = toDouble(k) * spread
        let a = 0.06 * toDouble(8 - k) / 7.0 * ghostA * (1.0 + 0.8 * nm)
        canvas.drawText(text: big, x: xR - off, y: yC, size: size, weight: DashFontWeight.heavy, color: withAlpha(mixColor(accent, accent2, toDouble(k) / 7.0), a), align: DashTextAlign.right, kern: -3.0)
        k = k - 1
    }
    // 主字：暖白 → 琥珀 → 橙
    canvas.drawGradientText(text: big, x: xR, y: yC, size: size, colors: [rgba(255.0, 250.0, 240.0), rgba(255.0, 224.0, 176.0), rgba(255.0, 158.0, 95.0)], glowColor: withAlpha(mixColor(rgba(255.0, 140.0, 80.0), accent, 0.5), 0.34 + 0.3 * nm), skew: 0.0, align: DashTextAlign.right, kern: -3.0, horizontal: false)

    if mode >= 1 && mode <= 4 {
        canvas.drawText(text: "KM/H", x: 972.0, y: 346.0, size: 17.0, weight: DashFontWeight.medium, color: rgba(255.0, 201.0, 143.0, 0.96), align: DashTextAlign.right, kern: 10.0)
    } else {
        canvas.drawText(text: noBigCaption(mode), x: 972.0, y: 346.0, size: 16.0, weight: DashFontWeight.bold, color: rgba(255.0, 201.0, 143.0, 0.96), align: DashTextAlign.right, kern: 4.0)
    }
    // 曝光参数小字
    canvas.drawText(text: "F1.8 · 1/4 S · ISO 3200", x: 972.0, y: 368.0, size: 9.5, weight: DashFontWeight.semibold, color: rgba(181.0, 134.0, 104.0, 0.85), align: DashTextAlign.right, kern: 2.2)
}

// ---------- 骑行态左栏 ----------
private func noLeft(canvas: DashCanvas, ctx: DashThemeContext, s: TelemetrySnapshot, sx: Double, sy: Double, u: Double, mode: Int, accent: DashColor, accent2: DashColor, gearName: String, gearRaw: Int, kw: Double, isRegen: Bool, alpha: Double, t: Double) {
    let ink = rgba(255.0, 241.0, 226.0, alpha)
    let lab = rgba(176.0, 133.0, 106.0, alpha)
    let dim = rgba(138.0, 106.0, 86.0, alpha)
    let xL = 50.0 - (1.0 - alpha) * 16.0
    canvas.drawText(text: "MUSE · NOCTURNE 07", x: xL, y: 42.0, size: 12.0, weight: DashFontWeight.semibold, color: rgba(185.0, 138.0, 107.0, alpha), align: DashTextAlign.left, kern: 4.4)

    canvas.setFontDesign(design: DashFontDesign.standard)
    let gs = gearName == "ZEEHO SPORT" ? 40.0 : 56.0
    canvas.drawText(text: gearName, x: xL - 4.0, y: 108.0, size: gs * u, weight: DashFontWeight.bold, color: ink, align: DashTextAlign.left, kern: 10.0, glowColor: withAlpha(mixColor(rgba(255.0, 140.0, 80.0), accent, 0.5), 0.22 * alpha))
    canvas.setFontDesign(design: DashFontDesign.mecha)
    canvas.drawLine(x1: xL, y1: 150.0, x2: 420.0, y2: 150.0, color: withAlpha(mixColor(rgba(255.0, 160.0, 90.0), accent, 0.4), 0.55 * alpha), width: 1.2, cap: DashLineCap.round)
    canvas.drawLine(x1: xL, y1: 150.0, x2: xL + 140.0, y2: 150.0, color: withAlpha(mixColor(rgba(255.0, 210.0, 150.0), accent, 0.3), 0.85 * alpha), width: 2.2, cap: DashLineCap.round)

    var i = 0
    while i < 5 {
        let y = 204.0 + toDouble(i) * 31.0
        canvas.fillRect(rect: DashRect(x: 180.0, y: y - 1.0, width: 112.0, height: 1.0), color: withAlpha(mixColor(rgba(255.0, 200.0, 150.0), accent, 0.35), 0.26 * alpha))
        if i == 0 {
            noRow(canvas, xL, 412.0, y, "BATTERY", noBattText(ctx), lab, ink, alpha, 12.5, 20.0, 2.8)
        }
        if i == 1 {
            noRow(canvas, xL, 412.0, y, "RANGE", noRangeText(s), lab, ink, alpha, 12.5, 20.0, 2.8)
        }
        if i == 2 {
            noRow(canvas, xL, 412.0, y, "POWER", noPowerText(kw), lab, ink, alpha, 12.5, 20.0, 2.8)
        }
        if i == 3 {
            noRow(canvas, xL, 412.0, y, "VOLT", ctx.battery.voltageText ?? "--", lab, ink, alpha, 12.5, 20.0, 2.8)
        }
        if i == 4 {
            noRow(canvas, xL, 412.0, y, "TRIP", "\(fmt1(s.displayedTripDistanceKm)) km", lab, ink, alpha, 12.5, 20.0, 2.8)
        }
        i = i + 1
    }
    canvas.drawText(text: "LONG EXPOSURE · 1/4 S · ISO 3200", x: xL, y: 444.0, size: 10.5, weight: DashFontWeight.semibold, color: dim, align: DashTextAlign.left, kern: 3.6)
}

private func noStrip(canvas: DashCanvas, ctx: DashThemeContext, s: TelemetrySnapshot, sx: Double, sy: Double, u: Double, mode: Int, accent: DashColor, gearName: String, gearRaw: Int, kw: Double, isRegen: Bool, alpha: Double, t: Double) {
    noMusicStrip(canvas, ctx, s, sx, sy, u, mode, accent, gearRaw, kw, isRegen, alpha, rgba(20.0, 12.0, 11.0, 0.92), rgba(255.0, 176.0, 110.0, 0.26), rgba(255.0, 241.0, 226.0, 1.0), rgba(176.0, 133.0, 106.0, 1.0))
}

private func noLyric(canvas: DashCanvas, ctx: DashThemeContext, s: TelemetrySnapshot, sx: Double, sy: Double, u: Double, mode: Int, accent: DashColor, accent2: DashColor, alpha: Double, t: Double) {
    noMusicStage(canvas, ctx, s, sx, sy, u, accent, accent2, alpha, t, 18, rgba(255.0, 241.0, 226.0, 1.0), rgba(176.0, 133.0, 106.0, 1.0), rgba(20.0, 12.0, 11.0, 0.94), rgba(255.0, 176.0, 110.0, 0.28), 1)
}

// ---------- SPORT 过场（1.2s）：光轨冲刺 → 拖影收敛成 ZEEHO SPORT → 余辉 ----------
private func noCinema(canvas: DashCanvas, _ el: Double) {
    let bg = rgba(8.0, 5.0, 7.0)
    let orange = rgba(255.0, 154.0, 77.0)
    let red = rgba(255.0, 74.0, 56.0)
    let core = rgba(255.0, 243.0, 220.0)
    let aIn = smoothstep(dClamp(el / 0.14, 0.0, 1.0))
    let aOut = 1.0 - smoothstep(dClamp((el - 1.0) / 0.2, 0.0, 1.0))
    let a = aIn * aOut
    canvas.fillRect(rect: DashRect(x: 0.0, y: 0.0, width: 1024.0, height: 480.0), color: withAlpha(bg, 0.86 * a))
    // 光轨冲刺（几条横贯全屏的亮线）
    let p1 = smoothstep(dClamp(el / 0.3, 0.0, 1.0)) * aOut
    var k = 0
    while k < 5 {
        let y = 96.0 + toDouble(k) * 72.0
        let w = 3.0 + toDouble(k % 3) * 2.4
        let col = k % 2 == 0 ? orange : red
        let x0 = 512.0 - 560.0 * p1 + toDouble(k) * 26.0
        let x1 = 512.0 + 560.0 * p1 - toDouble(k) * 30.0
        if x1 > x0 + 4.0 {
            canvas.drawLine(x1: dMax(0.0, x0), y1: y, x2: dMin(1024.0, x1), y2: y, color: withAlpha(col, 0.55 * aOut), width: w, cap: DashLineCap.round)
        }
        k = k + 1
    }
    // 拖影大字 → 收敛
    let p2 = smoothstep(dClamp((el - 0.16) / 0.3, 0.0, 1.0))
    let spread = (1.0 - p2) * 46.0 + 4.0
    let ty = 196.0
    let sy2 = 300.0
    var g = 6
    while g >= 1 {
        let off = toDouble(g) * spread
        let ga = 0.10 * toDouble(7 - g) / 6.0 * p2 * aOut
        canvas.drawText(text: "ZEEHO", x: 512.0 + off, y: ty, size: 92.0, weight: DashFontWeight.heavy, color: withAlpha(orange, ga), align: DashTextAlign.center, kern: 14.0)
        canvas.drawText(text: "SPORT", x: 512.0 - off, y: sy2, size: 122.0, weight: DashFontWeight.heavy, color: withAlpha(red, ga), align: DashTextAlign.center, kern: 10.0)
        g = g - 1
    }
    canvas.setFontDesign(design: DashFontDesign.standard)
    let ta = smoothstep(dClamp((el - 0.22) / 0.22, 0.0, 1.0)) * aOut
    canvas.drawGradientText(text: "ZEEHO", x: 512.0, y: ty, size: 92.0, colors: [rgba(255.0, 250.0, 240.0, ta), rgba(255.0, 204.0, 138.0, ta), rgba(255.0, 154.0, 77.0, ta)], glowColor: withAlpha(orange, 0.5 * ta), skew: 0.0, align: DashTextAlign.center, kern: 14.0, horizontal: false)
    canvas.drawGradientText(text: "SPORT", x: 512.0, y: sy2, size: 122.0, colors: [rgba(255.0, 240.0, 214.0, ta), rgba(255.0, 150.0, 86.0, ta), rgba(255.0, 70.0, 54.0, ta)], glowColor: withAlpha(red, 0.55 * ta), skew: 0.0, align: DashTextAlign.center, kern: 10.0, horizontal: false)
    canvas.setFontDesign(design: DashFontDesign.mecha)
    let p3 = smoothstep(dClamp((el - 0.26) / 0.22, 0.0, 1.0)) * aOut
    canvas.drawText(text: "GEAR 04 · ZEEHO SPORT · 1/4 S", x: 512.0, y: 394.0, size: 14.0, weight: DashFontWeight.semibold, color: rgba(255.0, 214.0, 170.0, 0.92 * p3), align: DashTextAlign.center, kern: 4.6)
    // 余辉扫光
    let sweep = noFrac((el - 0.1) / 0.7)
    let sxp = -200.0 + sweep * 1420.0
    canvas.drawRadialGradient(cx: sxp, cy: 240.0, radius: 220.0, colors: [withAlpha(core, 0.20 * aOut * dSin(3.14159 * sweep)), rgba(255.0, 150.0, 90.0, 0.0)], locations: [0.0, 1.0])
}

// ---------- 氮气：暖光耀斑 + 光轨加速 + 散景膨胀 + 速度划痕（零灯柱） ----------
public func drawNocturneNitro(canvas: DashCanvas, ctx: NitroEffectContext) {
    let nm = dClamp(ctx.fx.activeMix, 0.0, 1.0)
    if nm <= 0.01 { return }
    let sp = ctx.screen
    let wW = sp.width - sp.leftInset - sp.rightInset
    let wH = sp.height - sp.topInset - sp.bottomInset
    let sx = wW / 1024.0
    let sy = wH / 480.0
    let mode = noModeFromGear(ctx.s.vehicleGear)
    let acc = noC1(mode)
    let acc2 = noC2(mode)
    let nt = ctx.fx.effectTime
    let pi = 3.141592653589793

    canvas.save()
    canvas.clipOutKeepouts()
    canvas.translate(dx: sp.leftInset, dy: sp.topInset)
    canvas.scale(sx: sx, sy: sy)

    // 右区耀斑
    let flare = 0.55 + 0.45 * dSin(nt * 13.0)
    canvas.drawRadialGradient(cx: 890.0, cy: 220.0, radius: 330.0 + 60.0 * nm, colors: [withAlpha(rgba(255.0, 232.0, 196.0), (0.30 + 0.20 * flare) * nm), withAlpha(acc, 0.22 * nm), rgba(255.0, 120.0, 60.0, 0.0)], locations: [0.0, 0.42, 1.0])
    canvas.drawRadialGradient(cx: 890.0, cy: 220.0, radius: 150.0, colors: [withAlpha(rgba(255.0, 250.0, 236.0), 0.34 * nm * flare), rgba(255.0, 190.0, 120.0, 0.0)], locations: [0.0, 1.0])

    // 加速光轨（横向拉丝）
    var i = 0
    while i < 16 {
        let ph = noFrac(nt * (1.6 + noHash(i + 3) * 1.4) + noHash(i + 21))
        let y = 34.0 + toDouble(i) * 27.0 + (noHash(i + 8) - 0.5) * 12.0
        let len = 120.0 + 260.0 * noHash(i + 6)
        let x = -180.0 + ph * 1380.0
        let a = nm * 0.78 * dSin(pi * ph)
        if a > 0.02 {
            let col = i % 3 == 0 ? rgba(255.0, 243.0, 220.0) : (i % 3 == 1 ? acc : acc2)
            canvas.drawLine(x1: x - len, y1: y, x2: x, y2: y, color: withAlpha(col, a), width: i % 5 == 0 ? 3.2 : 1.6, cap: DashLineCap.round)
        }
        i = i + 1
    }
    // 散景膨胀环
    var b = 0
    while b < 7 {
        let ph = noFrac(nt * 0.6 + toDouble(b) * 0.143)
        let r = 40.0 + ph * 420.0
        let bx = 200.0 + noHash(b + 31) * 720.0
        let by = 90.0 + noHash(b + 41) * 320.0
        let ba = nm * (1.0 - ph) * 0.22
        canvas.drawArc(cx: bx, cy: by, radius: r, startDeg: 0.0, endDeg: 360.0, color: withAlpha(noWarm(b % 5), ba), lineWidth: 2.4, cap: DashLineCap.butt)
        b = b + 1
    }
    // 上下暖边
    canvas.fillLinearGradient(rect: DashRect(x: 0.0, y: 0.0, width: 1024.0, height: 26.0), x1: 0.0, y1: 0.0, x2: 0.0, y2: 26.0, colors: [withAlpha(acc, 0.55 * nm), rgba(255.0, 150.0, 90.0, 0.0)], locations: [0.0, 1.0])
    canvas.fillLinearGradient(rect: DashRect(x: 0.0, y: 454.0, width: 1024.0, height: 26.0), x1: 0.0, y1: 454.0, x2: 0.0, y2: 480.0, colors: [rgba(255.0, 150.0, 90.0, 0.0), withAlpha(acc2, 0.55 * nm)], locations: [0.0, 1.0])

    if nt >= 0.0 && nt < 0.16 {
        canvas.fillRect(rect: DashRect(x: 0.0, y: 0.0, width: 1024.0, height: 480.0), color: rgba(255.0, 236.0, 208.0, (1.0 - nt / 0.16) * 0.30))
    }
    canvas.restore()
}
