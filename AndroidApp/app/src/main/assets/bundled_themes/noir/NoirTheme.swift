// Copyright (c) 2026 MUSE & ZEE5Dash Contributors
// NOIR v1.0 — Film-Noir Light-Shaft Cluster for ZEEHO AE5i (1024x480)
// ink black · 11 slanted venetian light shafts + slanted rain · 256px ivory numeral with blood-red bar
// music stage (90% numeral stays right) · spotlight sport cinema · rain-streak nitro

import Foundation

// @ninebot-theme
// id: noir
// name: NOIR
// shortTag: NOIR
// subtitle: 黑色电影 · 墨黑 + 象牙白 + 血红 · 百叶窗光带与斜雨 · 血红横条
// author: MUSE
// appearance: dark
// brands: all
// screens: all
// tags: noir, cinematic, dark, gear, music
// entry: drawNoirTheme
// nitroEntry: drawNoirNitro
// nitroOpaqueTakeover: false
// reactive: true
// navigation: false
// mapBackdrop: false
// continuousDynamic: false
// usesGear: true
// customWallpaper: false


private let nrRad: Double = 0.017453292519943295
private let nrTau: Double = 6.283185307179586
private let nrPi: Double = 3.141592653589793

private let nrPalette = DashThemePalette(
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

private func nrModeFromGear(_ gear: VehicleGearReading) -> Int {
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

private func nrMode(_ ctx: DashThemeContext) -> Int {
    return nrModeFromGear(ctx.effectiveGear)
}

private func nrAccent(_ mode: Int) -> DashColor {
    if mode == -2 { return rgba(138.0, 174.0, 214.0) }
    if mode == 0 || mode == 5 { return rgba(56.0, 178.0, 255.0) }
    if mode == -1 { return rgba(255.0, 122.0, 28.0) }
    if mode == 1 { return rgba(154.0, 166.0, 182.0) }
    if mode == 2 { return rgba(34.0, 232.0, 188.0) }
    if mode == 4 { return rgba(255.0, 32.0, 62.0) }
    return rgba(255.0, 182.0, 48.0)
}

private func nrName(_ mode: Int) -> String {
    if mode == -2 { return "PARK" }
    if mode == 0 { return "HILL HOLD" }
    if mode == 5 { return "NEUTRAL" }
    if mode == -1 { return "REVERSE" }
    if mode == 1 { return "ASSIST" }
    if mode == 2 { return "ECO" }
    if mode == 4 { return "ZEEHO SPORT" }
    return "STREET"
}

private func nrRaw(_ mode: Int) -> Int {
    if mode >= 1 && mode <= 4 { return mode }
    return 0
}

private func nrLockGlyph(_ mode: Int) -> String {
    if mode == -2 { return "P" }
    if mode == 0 { return "H" }
    return ""
}

private func nrLockSub(_ mode: Int) -> String {
    if mode == -2 { return "LOCKED" }
    if mode == 0 { return "HOLD" }
    return ""
}

private func nrLetter(_ mode: Int) -> String {
    if mode == -2 { return "P" }
    if mode == 0 { return "H" }
    if mode == 5 { return "N" }
    if mode == -1 { return "R" }
    return ""
}

private func nrMd(_ mode: Int) -> DashColor {
    if mode == -2 { return rgba(40.0, 48.0, 62.0) }
    if mode == 0 || mode == 5 { return rgba(38.0, 50.0, 68.0) }
    if mode == 2 { return rgba(42.0, 60.0, 70.0) }
    if mode == 3 { return rgba(62.0, 56.0, 46.0) }
    if mode == 4 { return rgba(40.0, 42.0, 50.0) }
    if mode == -1 { return rgba(66.0, 48.0, 36.0) }
    return rgba(48.0, 53.0, 62.0)
}

private func nrMl(_ mode: Int) -> DashColor {
    if mode == -2 { return rgba(168.0, 184.0, 206.0) }
    if mode == 0 || mode == 5 { return rgba(178.0, 202.0, 232.0) }
    if mode == 2 { return rgba(194.0, 222.0, 230.0) }
    if mode == 3 { return rgba(226.0, 212.0, 188.0) }
    if mode == 4 { return rgba(178.0, 184.0, 198.0) }
    if mode == -1 { return rgba(226.0, 196.0, 164.0) }
    return rgba(186.0, 192.0, 204.0)
}

private func nrFmtMMSS(_ totalSec: Double) -> String {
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



private func nrPill(canvas: DashCanvas, _ x: Double, _ y: Double, _ w: Double, _ h: Double, _ r: Double, _ fill: DashColor) {
    if w <= 0.1 || h <= 0.1 { return }
    canvas.drawPill(rect: DashRect(x: x, y: y, width: w, height: h), fill: fill, stroke: rgba(0.0, 0.0, 0.0, 0.0), radius: r)
}

private func nrPill2(canvas: DashCanvas, _ x: Double, _ y: Double, _ w: Double, _ h: Double, _ r: Double, _ fill: DashColor, _ stroke: DashColor) {
    if w <= 0.1 || h <= 0.1 { return }
    canvas.drawPill(rect: DashRect(x: x, y: y, width: w, height: h), fill: fill, stroke: stroke, radius: r)
}

private func nrSeg(canvas: DashCanvas, _ x1: Double, _ y1: Double, _ x2: Double, _ y2: Double, _ color: DashColor, _ w: Double) {
    canvas.drawLine(x1: x1, y1: y1, x2: x2, y2: y2, color: color, width: w, cap: DashLineCap.butt)
}

private func nrSegR(canvas: DashCanvas, _ x1: Double, _ y1: Double, _ x2: Double, _ y2: Double, _ color: DashColor, _ w: Double) {
    canvas.drawLine(x1: x1, y1: y1, x2: x2, y2: y2, color: color, width: w, cap: DashLineCap.round)
}

private func nrDot(canvas: DashCanvas, _ x: Double, _ y: Double, _ r: Double, _ color: DashColor) {
    canvas.fillCircle(cx: x, cy: y, radius: r, color: color)
}

private func nrRing(canvas: DashCanvas, _ cx: Double, _ cy: Double, _ r: Double, _ color: DashColor, _ w: Double) {
    canvas.drawArc(cx: cx, cy: cy, radius: r, startDeg: 0.0, endDeg: 360.0, color: color, lineWidth: w, cap: DashLineCap.butt)
}

private func nrTri(canvas: DashCanvas, _ x1: Double, _ y1: Double, _ x2: Double, _ y2: Double, _ x3: Double, _ y3: Double, _ fill: DashColor) {
    let path = DashPath()
    path.moveTo(x1, y1)
    path.lineTo(x2, y2)
    path.lineTo(x3, y3)
    path.close()
    canvas.fillPath(path: path, color: fill)
}

private func nrQuad(canvas: DashCanvas, _ x1: Double, _ y1: Double, _ x2: Double, _ y2: Double, _ x3: Double, _ y3: Double, _ x4: Double, _ y4: Double, _ fill: DashColor) {
    let path = DashPath()
    path.moveTo(x1, y1)
    path.lineTo(x2, y2)
    path.lineTo(x3, y3)
    path.lineTo(x4, y4)
    path.close()
    canvas.fillPath(path: path, color: fill)
}

private func nrQuadS(canvas: DashCanvas, _ x1: Double, _ y1: Double, _ x2: Double, _ y2: Double, _ x3: Double, _ y3: Double, _ x4: Double, _ y4: Double, _ fill: DashColor, _ stroke: DashColor, _ sw: Double) {
    let path = DashPath()
    path.moveTo(x1, y1)
    path.lineTo(x2, y2)
    path.lineTo(x3, y3)
    path.lineTo(x4, y4)
    path.close()
    canvas.fillPath(path: path, color: fill)
    canvas.strokePath(path: path, color: stroke, lineWidth: sw, cap: DashLineCap.butt, join: DashLineJoin.miter)
}

private func nrHair(canvas: DashCanvas, _ x: Double, _ y: Double, _ w: Double, _ h: Double, _ color: DashColor) {
    canvas.fillRect(rect: DashRect(x: x, y: y, width: w, height: h), color: color)
}



// 齐平分段条（frac 0..1；halo=1 时带柔光底）
private func nrSegBarH(canvas: DashCanvas, _ x: Double, _ y: Double, _ w: Double, _ h: Double, _ n: Int, _ frac: Double, _ col: DashColor, _ alpha: Double, _ gap: Double, _ radius: Double, _ halo: Double) {
    if n <= 0 || w <= 1.0 { return }
    let sw = (w - gap * toDouble(n - 1)) / toDouble(n)
    var i = 0
    while i < n {
        let bx = x + toDouble(i) * (sw + gap)
        nrPill(canvas, bx, y, sw, h, radius, rgba(28.0, 35.0, 48.0, 0.95 * alpha))
        let f = dClamp(frac * toDouble(n) - toDouble(i), 0.0, 1.0)
        if f > 0.02 {
            let fw = dMax(sw * 0.18, sw * f)
            if halo > 0.01 {
                nrPill(canvas, bx - 1.0, y - 1.5, fw + 2.0, h + 3.0, radius + 1.0, withAlpha(col, 0.20 * alpha * halo))
            }
            nrPill2(canvas, bx, y, fw, h, radius, withAlpha(col, 0.95 * alpha), withAlpha(lightenColor(col, 0.25), 0.45 * alpha))
        }
        i = i + 1
    }
}

// 斜切分段条（平行四边形）
private func nrSegBarSkew(canvas: DashCanvas, _ x: Double, _ y: Double, _ w: Double, _ h: Double, _ n: Int, _ frac: Double, _ col: DashColor, _ alpha: Double, _ sk: Double, _ gap: Double) {
    if n <= 0 || w <= 1.0 { return }
    let sw = (w - gap * toDouble(n - 1) - sk) / toDouble(n)
    var i = 0
    while i < n {
        let bx = x + toDouble(i) * (sw + gap)
        nrQuad(canvas, bx + sk, y, bx + sk + sw, y, bx + sw, y + h, bx, y + h, rgba(28.0, 35.0, 48.0, 0.95 * alpha))
        let f = dClamp(frac * toDouble(n) - toDouble(i), 0.0, 1.0)
        if f > 0.02 {
            let fw = sw * f
            nrQuadS(canvas, bx + sk, y, bx + sk + fw, y, bx + fw, y + h, bx, y + h, withAlpha(col, 0.95 * alpha), withAlpha(lightenColor(col, 0.3), 0.4 * alpha), 1.0)
        }
        i = i + 1
    }
}

// 中心零位双极条（kw：负=动能回收，正=输出）
private func nrBiBarH(canvas: DashCanvas, _ x: Double, _ y: Double, _ w: Double, _ h: Double, _ n: Int, _ zeroIdx: Int, _ kw: Double, _ alpha: Double, _ posCol: DashColor, _ negCol: DashColor, _ gap: Double, _ halo: Double) {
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
private func nrBiBarSkew(canvas: DashCanvas, _ x: Double, _ y: Double, _ w: Double, _ h: Double, _ n: Int, _ zeroIdx: Int, _ kw: Double, _ alpha: Double, _ posCol: DashColor, _ negCol: DashColor) {
    if n <= 0 || w <= 1.0 { return }
    let gap = 2.0
    let sk = 4.0
    let sw = (w - gap * toDouble(n - 1) - sk) / toDouble(n)
    var i = 0
    while i < n {
        let bx = x + toDouble(i) * (sw + gap)
        nrQuad(canvas, bx + sk, y, bx + sk + sw, y, bx + sw, y + h, bx, y + h, rgba(26.0, 33.0, 46.0, 0.95 * alpha))
        i = i + 1
    }
    let negN = zeroIdx
    let posN = n - zeroIdx
    if kw < -0.03 {
        let cnt = roundInt(dClamp(-kw / 1.5, 0.0, 1.0) * toDouble(negN))
        var j = 0
        while j < cnt {
            let bx = x + toDouble(zeroIdx - 1 - j) * (sw + gap)
            nrQuad(canvas, bx + sk, y, bx + sk + sw, y, bx + sw, y + h, bx, y + h, withAlpha(negCol, 0.95 * alpha))
            j = j + 1
        }
    } else {
        let cnt = roundInt(dClamp(kw / 7.2, 0.0, 1.0) * toDouble(posN))
        var j = 0
        while j < cnt {
            let t = toDouble(j) / toDouble(iMax(1, posN - 1))
            let col = mixColor(posCol, rgba(255.0, 255.0, 255.0), 0.10 + 0.40 * t)
            let bx = x + toDouble(zeroIdx + j) * (sw + gap)
            nrQuad(canvas, bx + sk, y, bx + sk + sw, y, bx + sw, y + h, bx, y + h, withAlpha(col, 0.95 * alpha))
            j = j + 1
        }
    }
    let zx = x + w * (toDouble(zeroIdx) / toDouble(n))
    canvas.fillRect(rect: DashRect(x: zx - 0.7, y: y - 4.0, width: 1.4, height: h + 8.0), color: rgba(230.0, 240.0, 252.0, 0.55 * alpha))
}



// ===========================================================================
// 数值右锚家族共享骨架（7 档主/副色、数据行、音乐态左条与中栏、主入口）
// ===========================================================================

private func nrC1(_ mode: Int) -> DashColor {
    if mode == -2 { return rgba(148, 168, 192) }
    if (mode == 0 || mode == 5) { return rgba(56, 178, 255) }
    if mode == -1 { return rgba(255, 122, 28) }
    if mode == 1 { return rgba(154, 166, 182) }
    if mode == 2 { return rgba(34, 232, 188) }
    if mode == 3 { return rgba(255, 182, 48) }
    if mode == 4 { return rgba(255, 32, 62) }
    return rgba(255, 182, 48)
}

private func nrC2(_ mode: Int) -> DashColor {
    if mode == -2 { return rgba(120, 130, 145) }
    if (mode == 0 || mode == 5) { return rgba(150, 215, 255) }
    if mode == -1 { return rgba(255, 175, 95) }
    if mode == 1 { return rgba(185, 192, 202) }
    if mode == 2 { return rgba(125, 240, 205) }
    if mode == 3 { return rgba(255, 215, 130) }
    if mode == 4 { return rgba(255, 120, 135) }
    return rgba(255, 215, 130)
}

// 主字：正向档显示速度数字，锁止档显示 P / H / N / R
private func nrBig(_ s: TelemetrySnapshot, _ mode: Int) -> String {
    if mode == -2 { return "P" }
    if mode == 0 { return "H" }
    if mode == 5 { return "N" }
    if mode == -1 { return "R" }
    return dashboardSpeedText(s)
}

private func nrBigCaption(_ mode: Int) -> String {
    if mode == -2 { return "PARK · LOCKED" }
    if mode == 0 { return "HILL HOLD" }
    if mode == 5 { return "NEUTRAL" }
    if mode == -1 { return "REVERSE" }
    return "KM/H"
}

private func nrRow(canvas: DashCanvas, _ xl: Double, _ xr: Double, _ y: Double, _ label: String, _ value: String, _ labCol: DashColor, _ valCol: DashColor, _ alpha: Double, _ ls: Double, _ vs: Double, _ kern: Double) {
    canvas.drawText(text: label, x: xl, y: y, size: ls, weight: DashFontWeight.semibold, color: withAlpha(labCol, alpha), align: DashTextAlign.left, kern: kern)
    canvas.drawText(text: value, x: xr, y: y, size: vs, weight: DashFontWeight.bold, color: withAlpha(valCol, alpha), align: DashTextAlign.right)
}

private func nrPowerText(_ kw: Double) -> String {
    return "\(fmt1(kw)) kW"
}

private func nrRangeText(_ s: TelemetrySnapshot) -> String {
    var out: String = "--"
    if let rk = s.vehicleRangeKm { out = "\(fmt0(rk)) km" }
    return out
}

private func nrBattText(_ ctx: DashThemeContext) -> String {
    if !ctx.battery.hasData { return "--" }
    return ctx.battery.percentText
}

// ---------- 音乐态左条（保留 电量% / 续航 / 功率 / 电压 / 行程 / 时钟） ----------
private func nrMusicStrip(canvas: DashCanvas, ctx: DashThemeContext, s: TelemetrySnapshot, sx: Double, sy: Double, u: Double, mode: Int, accent: DashColor, gearRaw: Int, kw: Double, isRegen: Bool, alpha: Double, panel: DashColor, stroke: DashColor, ink: DashColor, sub: DashColor) {
    let x0 = 22.0 - (1.0 - alpha) * 22.0
    let y0 = 24.0
    let noCol = rgba(0.0, 0.0, 0.0, 0.0)
    if panel.a > 0.01 {
        canvas.drawSolidCard(rect: DashRect(x: x0, y: y0, width: 214.0, height: 432.0), fill: withAlpha(panel, panel.a * alpha), stroke: withAlpha(stroke, stroke.a * alpha), radius: 12.0)
    }
    canvas.fillRect(rect: DashRect(x: x0 + 18.0, y: y0 + 22.0, width: 4.0, height: 14.0), color: withAlpha(accent, alpha))
    canvas.drawText(text: "NOW PLAYING", x: x0 + 30.0, y: y0 + 29.0, size: 10.0, weight: DashFontWeight.bold, color: withAlpha(accent, alpha), align: DashTextAlign.left, kern: 2.2)
    canvas.setFontDesign(design: DashFontDesign.standard)
    canvas.drawText(text: nrName(mode), x: x0 + 18.0, y: y0 + 58.0, size: 22.0, weight: DashFontWeight.bold, color: withAlpha(ink, alpha), align: DashTextAlign.left, kern: 0.8)
    canvas.setFontDesign(design: DashFontDesign.mecha)
    canvas.drawText(text: "GEAR \(fmtInt2(gearRaw)) · LYRIC", x: x0 + 18.0, y: y0 + 84.0, size: 9.5, weight: DashFontWeight.semibold, color: withAlpha(sub, alpha), align: DashTextAlign.left, kern: 1.8)
    canvas.fillRect(rect: DashRect(x: x0 + 18.0, y: y0 + 100.0, width: 178.0, height: 1.0), color: withAlpha(sub, 0.32 * alpha))

    let pct = toDouble(ctx.battery.percent ?? 0.0)
    let low = ctx.battery.hasData && pct <= 15.0
    let pctCol = low ? rgba(255.0, 74.0, 88.0) : ink
    canvas.drawText(text: "BATTERY", x: x0 + 18.0, y: y0 + 120.0, size: 10.0, weight: DashFontWeight.semibold, color: withAlpha(sub, alpha), align: DashTextAlign.left, kern: 1.8)
    canvas.drawText(text: nrBattText(ctx), x: x0 + 18.0, y: y0 + 150.0, size: 30.0, weight: DashFontWeight.heavy, color: withAlpha(pctCol, alpha), align: DashTextAlign.left, kern: 0.4)
    canvas.drawPill(rect: DashRect(x: x0 + 18.0, y: y0 + 174.0, width: 178.0, height: 4.0), fill: withAlpha(sub, 0.30 * alpha), stroke: noCol, radius: 2.0)
    if pct > 1.0 {
        let fw = dMax(4.0, 178.0 * dClamp(pct / 100.0, 0.0, 1.0))
        canvas.drawPill(rect: DashRect(x: x0 + 18.0, y: y0 + 174.0, width: fw, height: 4.0), fill: withAlpha(accent, alpha), stroke: noCol, radius: 2.0)
    }

    nrRow(canvas, x0 + 18.0, x0 + 196.0, y0 + 208.0, "RANGE", nrRangeText(s), sub, ink, alpha, 10.0, 16.0, 1.6)
    nrRow(canvas, x0 + 18.0, x0 + 196.0, y0 + 238.0, "POWER", nrPowerText(kw), sub, isRegen ? accent : ink, alpha, 10.0, 16.0, 1.6)
    nrRow(canvas, x0 + 18.0, x0 + 196.0, y0 + 268.0, "VOLT", ctx.battery.voltageText ?? "--", sub, ink, alpha, 10.0, 16.0, 1.6)
    nrRow(canvas, x0 + 18.0, x0 + 196.0, y0 + 298.0, "TRIP", "\(fmt1(s.displayedTripDistanceKm)) km", sub, ink, alpha, 10.0, 16.0, 1.6)

    canvas.fillRect(rect: DashRect(x: x0 + 18.0, y: y0 + 326.0, width: 178.0, height: 1.0), color: withAlpha(sub, 0.32 * alpha))
    canvas.drawText(text: snapshotClockText(s), x: x0 + 18.0, y: y0 + 402.0, size: 20.0, weight: DashFontWeight.heavy, color: withAlpha(ink, alpha), align: DashTextAlign.left, monoDigits: true, kern: 0.8)
}

// ---------- 音乐态中栏（封面 / 歌名 / 大字歌词 / 进度；style 0 无板 1 圆角卡 2 直角板） ----------
private func nrMusicStage(canvas: DashCanvas, ctx: DashThemeContext, s: TelemetrySnapshot, sx: Double, sy: Double, u: Double, accent: DashColor, accent2: DashColor, alpha: Double, t: Double, wrapU: Int, ink: DashColor, sub: DashColor, panel: DashColor, stroke: DashColor, style: Int) {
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
    canvas.drawText(text: nrFmtMMSS(s.mediaDurationSec * prog), x: px0, y: 170.0, size: 9.5, weight: DashFontWeight.semibold, color: withAlpha(sub, alpha), align: DashTextAlign.left, monoDigits: true, kern: 0.5)
    canvas.drawText(text: nrFmtMMSS(s.mediaDurationSec), x: px0 + pwid, y: 170.0, size: 9.5, weight: DashFontWeight.semibold, color: withAlpha(sub, alpha), align: DashTextAlign.right, monoDigits: true, kern: 0.5)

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
public func drawNoirTheme(
    canvas: DashCanvas,
    powerFX: PowerFXState,
    reactiveFX: ReactiveThemeState,
    s: TelemetrySnapshot
) {
    let ctx = beginReactiveThemeFrame(themeKey: "noir", canvas: canvas, state: reactiveFX, powerFX: powerFX, s: s)
    let stage = resolveResponsiveStage(ctx: ctx, policy: UpperLayoutPolicy.expandHeroWhenNoNav)
    let work = stage.workRect
    let sx = work.width / 1024.0
    let sy = work.height / 480.0
    let u = dMin(sx, sy)
    let mode = nrMode(ctx)
    let accent = nrC1(mode)
    let accent2 = nrC2(mode)
    let gearName = nrName(mode)
    let gearRaw = nrRaw(mode)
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

    nrBg(canvas, ctx, s, sx, sy, u, mode, accent, accent2, gearRaw, kw, isRegen, musicMix, t, nm, sFrac)
    nrNumeral(canvas, s, mode, accent, accent2, musicMix, t, nm)

    let aR = 1.0 - smoothstep(dClamp(musicMix / 0.55, 0.0, 1.0))
    if aR > 0.01 {
        nrLeft(canvas, ctx, s, sx, sy, u, mode, accent, accent2, gearName, gearRaw, kw, isRegen, aR, t)
    }
    let aM = smoothstep(dClamp(musicMix / 0.7, 0.0, 1.0))
    if aM > 0.01 {
        nrStrip(canvas, ctx, s, sx, sy, u, mode, accent, gearName, gearRaw, kw, isRegen, aM, t)
        nrLyric(canvas, ctx, s, sx, sy, u, mode, accent, accent2, aM, t)
    }

    if mode == 4 && ctx.effectiveGear.hasData && ctx.fx.gearShiftElapsedSec >= 0.0 && ctx.fx.gearShiftElapsedSec < 1.2 {
        nrCinema(canvas, ctx.fx.gearShiftElapsedSec)
    }
    canvas.restore()
}

// ---------- 轨道 / 圆弧小工具（指针与弧线共用） ----------
private func nrRad2(_ deg: Double) -> Double {
    return deg * 0.017453292519943295
}

private func nrPtX(_ cx: Double, _ r: Double, _ deg: Double) -> Double {
    return cx + r * dCos(nrRad2(deg))
}

private func nrPtY(_ cy: Double, _ r: Double, _ deg: Double) -> Double {
    return cy + r * dSin(nrRad2(deg))
}

private func nrFrac(_ v: Double) -> Double {
    return v - toDouble(floorInt(v))
}

private func nrHash(_ i: Int) -> Double {
    return hashUnit(i, 7)
}

private func nrArcLine(canvas: DashCanvas, _ cx: Double, _ cy: Double, _ r: Double, _ a0: Double, _ a1: Double, _ col: DashColor, _ w: Double, _ cap: DashLineCap) {
    canvas.drawArc(cx: cx, cy: cy, radius: r, startDeg: a0, endDeg: a1, color: col, lineWidth: w, cap: cap)
}


// ===========================================================================
// NOIR · 暗夜 — 黑色电影 / 墨黑 + 象牙白 + 血红 + 百叶窗光带
// 右侧 256px 象牙白速度字 + 血红横条；左栏衬线标语；斜雨与百叶光带
// ===========================================================================

private func nHash(_ i: Int, _ salt: Int) -> Double {
    return hashUnit(i, salt)
}

private func nCode(_ mode: Int, _ gearRaw: Int) -> String {
    if gearRaw > 0 { return fmtInt2(gearRaw) }
    return nrLetter(mode)
}

// 斜向平行四边形（方向 u = (0.956, -0.292)，法向 v = (0.292, 0.956)）
private func nBar(canvas: DashCanvas, _ cx: Double, _ cy: Double, _ halfLen: Double, _ halfTh: Double, _ fill: DashColor) {
    let ux = 0.9563
    let uy = -0.2924
    let vx = 0.2924
    let vy = 0.9563
    let ax = cx - halfLen * ux - halfTh * vx
    let ay = cy - halfLen * uy - halfTh * vy
    let bx = cx + halfLen * ux - halfTh * vx
    let by = cy + halfLen * uy - halfTh * vy
    let cx2 = cx + halfLen * ux + halfTh * vx
    let cy2 = cy + halfLen * uy + halfTh * vy
    let dx = cx - halfLen * ux + halfTh * vx
    let dy = cy - halfLen * uy + halfTh * vy
    nrQuad(canvas, ax, ay, bx, by, cx2, cy2, dx, dy, fill)
}

private func nBlinds(canvas: DashCanvas, _ t: Double, _ nm: Double, _ alpha: Double) {
    var i = 0
    while i < 11 {
        let off = (toDouble(i) - 5.0) * 38.0 + 3.0 * dSin(t * 0.25 + toDouble(i) * 0.7)
        let bx = 838.0 + off * 0.2924
        let by = 196.0 + off * 0.9563
        nBar(canvas, bx, by, 330.0, 9.0, rgba(241.0, 232.0, 214.0, (0.085 + 0.05 * nm) * alpha))
        nBar(canvas, bx, by, 330.0, 3.2, rgba(241.0, 232.0, 214.0, (0.055 + 0.05 * nm) * alpha))
        i = i + 1
    }
}

private func nRain(canvas: DashCanvas, _ t: Double, _ nm: Double, _ alpha: Double) {
    var i = 0
    while i < 40 {
        let bx = nHash(i * 11 + 3, 3) * 1080.0 - 20.0
        let sp = 0.32 + nHash(i * 11 + 4, 5) * 0.24 + 0.45 * nm
        let by = nHash(i * 11 + 5, 7) * 540.0
        let yy = by + t * sp * 480.0
        let y = yy - toDouble(floorInt(yy / 540.0)) * 540.0 - 30.0
        let len = 24.0 + nHash(i * 11 + 6, 9) * 42.0
        let a = (0.05 + nHash(i * 11 + 7, 11) * 0.10) * alpha * (1.0 + 0.6 * nm)
        canvas.drawLine(x1: bx, y1: y, x2: bx + len * 0.24, y2: y + len, color: rgba(241.0, 232.0, 214.0, a), width: 1.0, cap: DashLineCap.round)
        i = i + 1
    }
}

private func nrBg(canvas: DashCanvas, ctx: DashThemeContext, s: TelemetrySnapshot, sx: Double, sy: Double, u: Double, mode: Int, accent: DashColor, accent2: DashColor, gearRaw: Int, kw: Double, isRegen: Bool, musicMix: Double, t: Double, nm: Double, sFrac: Double) {
    canvas.fillRect(rect: DashRect(x: 0.0, y: 0.0, width: 1024.0, height: 480.0), color: rgba(10.0, 9.0, 8.0))
    canvas.drawRadialGradient(cx: 737.0, cy: 196.0, radius: 660.0, colors: [rgba(23.0, 20.0, 18.0), rgba(11.0, 10.0, 9.0), rgba(4.0, 4.0, 4.0)], locations: [0.0, 0.55, 1.0])
    // 百叶窗光带 + 柔光
    nBlinds(canvas, t, nm, 1.0 - 0.4 * musicMix)
    canvas.drawRadialGradient(cx: 840.0, cy: 220.0, radius: 260.0, colors: [rgba(241.0, 232.0, 214.0, 0.06 + 0.05 * nm), rgba(241.0, 232.0, 214.0, 0.0)], locations: [0.0, 1.0])
    // 斜雨
    nRain(canvas, t, nm, 1.0 - 0.3 * musicMix)
    // 暗角
    canvas.drawRadialGradient(cx: 512.0, cy: 240.0, radius: 660.0, colors: [rgba(0.0, 0.0, 0.0, 0.0), rgba(0.0, 0.0, 0.0, 0.0), rgba(0.0, 0.0, 0.0, 0.62)], locations: [0.0, 0.52, 1.0])
}

private func nrNumeral(canvas: DashCanvas, s: TelemetrySnapshot, mode: Int, accent: DashColor, accent2: DashColor, musicMix: Double, t: Double, nm: Double) {
    let big = nrBig(s, mode)
    let size = 256.0 * dLerp(1.0, 0.9, musicMix)
    let xR = 982.0
    let yC = 202.0
    let dx = nm * 3.2 * dSin(t * 31.0)
    let ivory = rgba(242.0, 233.0, 216.0)
    // 重影（氮气时出现红色错位）
    if nm > 0.02 {
        canvas.drawText(text: big, x: xR - 6.0 - dx, y: yC, size: size, weight: DashFontWeight.heavy, color: withAlpha(accent, 0.55 * nm), align: DashTextAlign.right, kern: -3.0, glowColor: withAlpha(accent, 0.4 * nm))
    }
    // 硬投影
    canvas.drawText(text: big, x: xR + 6.0 + dx, y: yC + 6.0, size: size, weight: DashFontWeight.heavy, color: rgba(0.0, 0.0, 0.0, 0.72), align: DashTextAlign.right, kern: -3.0)
    // 象牙白主字
    canvas.drawText(text: big, x: xR + dx, y: yC, size: size, weight: DashFontWeight.heavy, color: accent, align: DashTextAlign.right, kern: -3.0, glowColor: withAlpha(accent, 0.35 + 0.30 * nm))
    // 血红横条
    let bw = 216.0 * dLerp(1.0, 0.9, musicMix)
    canvas.fillRect(rect: DashRect(x: xR - 4.0 - bw, y: 330.0, width: bw, height: 7.0), color: withAlpha(accent, 0.98))
    if mode >= 1 && mode <= 4 {
        canvas.drawText(text: "KM/H", x: 978.0, y: 362.0, size: 21.0, weight: DashFontWeight.bold, color: withAlpha(accent, 0.96), align: DashTextAlign.right, kern: 12.0)
    } else {
        canvas.drawText(text: nrBigCaption(mode), x: 978.0, y: 362.0, size: 17.0, weight: DashFontWeight.bold, color: withAlpha(accent, 0.96), align: DashTextAlign.right, kern: 3.4)
    }
}

private func nrLeft(canvas: DashCanvas, ctx: DashThemeContext, s: TelemetrySnapshot, sx: Double, sy: Double, u: Double, mode: Int, accent: DashColor, accent2: DashColor, gearName: String, gearRaw: Int, kw: Double, isRegen: Bool, alpha: Double, t: Double) {
    let ivory = rgba(241.0, 232.0, 214.0, alpha)
    let sub = rgba(142.0, 135.0, 120.0, alpha)
    let cream = rgba(216.0, 207.0, 189.0, alpha)
    let xL = 46.0 - (1.0 - alpha) * 14.0

    canvas.drawText(text: "NOIR · \(nCode(mode, gearRaw))", x: xL, y: 54.0, size: 12.0, weight: DashFontWeight.semibold, color: sub, align: DashTextAlign.left, kern: 4.6)

    let gs = gearName == "ZEEHO SPORT" ? 44.0 : 64.0
    canvas.drawText(text: gearName, x: xL - 4.0, y: 122.0, size: gs * u, weight: DashFontWeight.heavy, color: withAlpha(accent, alpha), align: DashTextAlign.left, kern: 8.0)
    canvas.fillRect(rect: DashRect(x: xL, y: 164.0, width: 92.0, height: 6.0), color: withAlpha(accent, alpha))
    // 斜体衬线标语
    canvas.setFontDesign(design: DashFontDesign.serifOS)
    canvas.drawText(text: "The city never sleeps.", x: xL, y: 192.0, size: 14.5 * u, weight: DashFontWeight.medium, color: rgba(166.0, 158.0, 140.0, alpha), align: DashTextAlign.left, kern: 1.4, skew: 0.20)
    canvas.setFontDesign(design: DashFontDesign.mecha)

    var i = 0
    while i < 5 {
        let y = 224.0 + toDouble(i) * 29.0
        canvas.fillRect(rect: DashRect(x: xL, y: y - 4.0, width: 5.0, height: 5.0), color: withAlpha(accent, alpha))
        canvas.fillRect(rect: DashRect(x: 182.0, y: y, width: 148.0, height: 1.0), color: rgba(241.0, 232.0, 214.0, 0.18 * alpha))
        if i == 0 {
            nrLineRow(canvas, xL + 16.0, 440.0, y, "BATTERY", nrBattText(ctx), sub, ivory, alpha)
        }
        if i == 1 {
            nrLineRow(canvas, xL + 16.0, 440.0, y, "RANGE", nrRangeText(s), sub, ivory, alpha)
        }
        if i == 2 {
            nrLineRow(canvas, xL + 16.0, 440.0, y, "POWER", nrPowerText(kw), sub, isRegen ? rgba(70.0, 230.0, 170.0, alpha) : withAlpha(accent, alpha), alpha)
        }
        if i == 3 {
            nrLineRow(canvas, xL + 16.0, 440.0, y, "VOLT", ctx.battery.voltageText ?? "--", sub, ivory, alpha)
        }
        if i == 4 {
            nrLineRow(canvas, xL + 16.0, 440.0, y, "TRIP", "\(fmt1(s.displayedTripDistanceKm)) km", sub, ivory, alpha)
        }
        i = i + 1
    }
    canvas.drawText(text: "MUSE PICTURES PRESENTS A ZEEHO AE5i PICTURE", x: xL, y: 400.0, size: 9.5, weight: DashFontWeight.semibold, color: rgba(111.0, 105.0, 93.0, alpha), align: DashTextAlign.left, kern: 3.4)
    canvas.drawText(text: "DIRECTED BY THE NIGHT · 53 KM/H · 1024×480", x: xL, y: 418.0, size: 9.5, weight: DashFontWeight.semibold, color: rgba(111.0, 105.0, 93.0, alpha), align: DashTextAlign.left, kern: 2.8)
}

private func nrLineRow(canvas: DashCanvas, _ xl: Double, _ xr: Double, _ y: Double, _ label: String, _ value: String, _ labCol: DashColor, _ valCol: DashColor, _ alpha: Double) {
    canvas.drawText(text: label, x: xl, y: y, size: 12.5, weight: DashFontWeight.semibold, color: labCol, align: DashTextAlign.left, kern: 2.6)
    canvas.drawText(text: value, x: xr, y: y, size: 20.0, weight: DashFontWeight.bold, color: valCol, align: DashTextAlign.right)
}

private func nrStrip(canvas: DashCanvas, ctx: DashThemeContext, s: TelemetrySnapshot, sx: Double, sy: Double, u: Double, mode: Int, accent: DashColor, gearName: String, gearRaw: Int, kw: Double, isRegen: Bool, alpha: Double, t: Double) {
    nrMusicStrip(canvas, ctx, s, sx, sy, u, mode, accent, gearRaw, kw, isRegen, alpha, rgba(18.0, 15.0, 13.0, 0.93), rgba(241.0, 232.0, 214.0, 0.20), rgba(241.0, 232.0, 214.0, 1.0), rgba(142.0, 135.0, 120.0, 1.0))
}

private func nrLyric(canvas: DashCanvas, ctx: DashThemeContext, s: TelemetrySnapshot, sx: Double, sy: Double, u: Double, mode: Int, accent: DashColor, accent2: DashColor, alpha: Double, t: Double) {
    nrMusicStage(canvas, ctx, s, sx, sy, u, accent, accent2, alpha, t, 18, rgba(241.0, 232.0, 214.0, 1.0), rgba(142.0, 135.0, 120.0, 1.0), rgba(18.0, 15.0, 13.0, 0.95), rgba(241.0, 232.0, 214.0, 0.22), 1)
}

// ---------- SPORT 过场（1.2s）：斜光扫过 + 斜雨 → ZEEHO SPORT 片头字幕 → 血红横条合拢 ----------
private func nrCinema(canvas: DashCanvas, _ el: Double) {
    let bg = rgba(7.0, 6.0, 6.0)
    let ivory = rgba(241.0, 232.0, 214.0)
    let red = rgba(224.0, 40.0, 47.0)
    let aIn = smoothstep(dClamp(el / 0.14, 0.0, 1.0))
    let aOut = 1.0 - smoothstep(dClamp((el - 1.0) / 0.2, 0.0, 1.0))
    let a = aIn * aOut
    canvas.fillRect(rect: DashRect(x: 0.0, y: 0.0, width: 1024.0, height: 480.0), color: withAlpha(bg, 0.88 * a))

    // 扫过的大斜光
    let p1 = smoothstep(dClamp(el / 0.7, 0.0, 1.0))
    let lx = -260.0 + p1 * 1640.0
    // 斜光带（近似平行四边形，方向 u）
    var k = 0
    while k < 1 {
        let cx = lx - 120.0 * 0.2924
        let cy = 240.0 - 120.0 * 0.9563 * 0.0 + 240.0
        // 用 nBar 画一条宽 150、长 640 的光带
        nBar(canvas, lx, 240.0, 420.0, 150.0, rgba(241.0, 232.0, 214.0, 0.055 * aOut))
        nBar(canvas, lx + 40.0, 240.0, 420.0, 46.0, rgba(241.0, 232.0, 214.0, 0.05 * aOut))
        k = k + 1
    }
    // 斜雨加密
    nRain(canvas, el * 1.6, 0.8, 1.0)

    // 字幕
    let p2 = smoothstep(dClamp((el - 0.16) / 0.24, 0.0, 1.0)) * aOut
    let ty = (1.0 - p2) * 10.0
    canvas.setFontDesign(design: DashFontDesign.standard)
    canvas.drawText(text: "ZEEHO", x: 512.0, y: 200.0 + ty, size: 82.0, weight: DashFontWeight.heavy, color: rgba(241.0, 232.0, 214.0, p2), align: DashTextAlign.center, kern: 16.0, glowColor: rgba(0.0, 0.0, 0.0, 0.6 * p2))
    canvas.drawText(text: "SPORT", x: 512.0, y: 288.0 - ty, size: 118.0, weight: DashFontWeight.heavy, color: withAlpha(red, p2), align: DashTextAlign.center, kern: 10.0, glowColor: withAlpha(red, 0.42 * p2))
    canvas.setFontDesign(design: DashFontDesign.mecha)
    // 血红横条（从中间向两边展开）
    let bw = 420.0 * smoothstep(dClamp((el - 0.32) / 0.24, 0.0, 1.0)) * aOut
    canvas.fillRect(rect: DashRect(x: 512.0 - bw * 0.5, y: 352.0, width: bw, height: 6.0), color: withAlpha(red, 0.98))
    let p3 = smoothstep(dClamp((el - 0.34) / 0.2, 0.0, 1.0)) * aOut
    canvas.drawText(text: "GEAR 04 · ZEEHO SPORT · THE CITY NEVER SLEEPS", x: 512.0, y: 388.0, size: 12.5, weight: DashFontWeight.semibold, color: rgba(216.0, 207.0, 189.0, 0.92 * p3), align: DashTextAlign.center, kern: 3.6)
}

// ---------- 氮气：斜雨加速 + 红晕 + 百叶闪烁 + 速度雨线（零灯柱） ----------
public func drawNoirNitro(canvas: DashCanvas, ctx: NitroEffectContext) {
    let nm = dClamp(ctx.fx.activeMix, 0.0, 1.0)
    if nm <= 0.01 { return }
    let sp = ctx.screen
    let wW = sp.width - sp.leftInset - sp.rightInset
    let wH = sp.height - sp.topInset - sp.bottomInset
    let sx = wW / 1024.0
    let sy = wH / 480.0
    let mode = nrModeFromGear(ctx.s.vehicleGear)
    let acc = nrC1(mode)
    let nt = ctx.fx.effectTime
    let ivory = rgba(241.0, 232.0, 214.0)
    let red = rgba(224.0, 40.0, 47.0)
    let pi = 3.141592653589793

    canvas.save()
    canvas.clipOutKeepouts()
    canvas.translate(dx: sp.leftInset, dy: sp.topInset)
    canvas.scale(sx: sx, sy: sy)

    // 右区血红晕光
    let pulse = 0.65 + 0.35 * dSin(nt * 12.0)
    canvas.drawRadialGradient(cx: 900.0, cy: 214.0, radius: 320.0, colors: [withAlpha(red, 0.34 * nm * pulse), withAlpha(acc, 0.16 * nm), rgba(224.0, 40.0, 47.0, 0.0)], locations: [0.0, 0.45, 1.0])

    // 百叶窗光带闪动（亮度随 nt）
    var b = 0
    while b < 11 {
        let off = (toDouble(b) - 5.0) * 38.0
        let bx = 838.0 + off * 0.2924
        let by = 196.0 + off * 0.9563
        let fl = 0.5 + 0.5 * dSin(nt * 10.0 + toDouble(b) * 0.8)
        nBar(canvas, bx, by, 330.0, 9.0, rgba(241.0, 232.0, 214.0, 0.10 * nm * fl))
        b = b + 1
    }

    // 速度雨线（斜向高速）
    var i = 0
    while i < 20 {
        let ph = trFR(nt * (1.5 + asH(i + 5, 7) * 1.1) + asH(i + 13, 3))
        let x = -160.0 + ph * 1360.0
        let y = asH(i + 21, 9) * 480.0
        let len = 60.0 + 150.0 * asH(i + 8, 11)
        let a = nm * 0.75 * dSin(pi * ph)
        if a > 0.02 {
            canvas.drawLine(x1: x, y1: y, x2: x + len * 4.2, y2: y + len * 1.6, color: withAlpha(i % 4 == 0 ? red : ivory, a), width: i % 5 == 0 ? 3.0 : 1.6, cap: DashLineCap.round)
        }
        i = i + 1
    }
    // 底部血红横条生长 + 顶部象牙细线
    canvas.fillRect(rect: DashRect(x: 0.0, y: 470.0, width: 1024.0 * nm, height: 5.0), color: withAlpha(red, 0.95 * nm))
    canvas.fillRect(rect: DashRect(x: 1024.0 - 1024.0 * nm, y: 6.0, width: 1024.0 * nm, height: 2.0), color: withAlpha(ivory, 0.75 * nm))
    if nt >= 0.0 && nt < 0.14 {
        canvas.fillRect(rect: DashRect(x: 0.0, y: 0.0, width: 1024.0, height: 480.0), color: rgba(241.0, 232.0, 214.0, (1.0 - nt / 0.14) * 0.26))
    }
    canvas.restore()
}

private func trFR(_ v: Double) -> Double {
    return v - toDouble(floorInt(v))
}

private func asH(_ i: Int, _ salt: Int) -> Double {
    return hashUnit(i, salt)
}
