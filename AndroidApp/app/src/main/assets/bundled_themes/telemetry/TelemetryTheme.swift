// Copyright (c) 2026 MUSE & ZEE5Dash Contributors
// TELEMETRY v1.0 — Race-Engineering Telemetry Cluster for ZEEHO AE5i (1024x480)
// obsidian black + fluorescent lime (#d8ff2e) · 252px white numeral · 60s speed trace + G dial
// music stage (90% numeral stays right) · start-light sport cinema · scan-and-trace nitro

import Foundation

// @ninebot-theme
// id: telemetry
// name: TELEMETRY
// shortTag: TELEMETRY
// subtitle: 赛道遥测 · 曜黑 + 荧光黄绿 · 60 秒速度折线 · G 值圆盘 · 发车灯过场
// author: MUSE
// appearance: dark
// brands: all
// screens: all
// tags: telemetry, racing, data, gear, music
// entry: drawTelemetryTheme
// nitroEntry: drawTelemetryNitro
// nitroOpaqueTakeover: false
// reactive: true
// navigation: false
// mapBackdrop: false
// continuousDynamic: false
// usesGear: true
// customWallpaper: false


private let tlRad: Double = 0.017453292519943295
private let tlTau: Double = 6.283185307179586
private let tlPi: Double = 3.141592653589793

private let tlPalette = DashThemePalette(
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

private func tlModeFromGear(_ gear: VehicleGearReading) -> Int {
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

private func tlMode(_ ctx: DashThemeContext) -> Int {
    return tlModeFromGear(ctx.effectiveGear)
}

private func tlAccent(_ mode: Int) -> DashColor {
    if mode == -2 { return rgba(138.0, 174.0, 214.0) }
    if mode == 0 || mode == 5 { return rgba(56.0, 178.0, 255.0) }
    if mode == -1 { return rgba(255.0, 122.0, 28.0) }
    if mode == 1 { return rgba(154.0, 166.0, 182.0) }
    if mode == 2 { return rgba(34.0, 232.0, 188.0) }
    if mode == 4 { return rgba(255.0, 32.0, 62.0) }
    return rgba(255.0, 182.0, 48.0)
}

private func tlName(_ mode: Int) -> String {
    if mode == -2 { return "PARK" }
    if mode == 0 { return "HILL HOLD" }
    if mode == 5 { return "NEUTRAL" }
    if mode == -1 { return "REVERSE" }
    if mode == 1 { return "ASSIST" }
    if mode == 2 { return "ECO" }
    if mode == 4 { return "ZEEHO SPORT" }
    return "STREET"
}

private func tlRaw(_ mode: Int) -> Int {
    if mode >= 1 && mode <= 4 { return mode }
    return 0
}

private func tlLockGlyph(_ mode: Int) -> String {
    if mode == -2 { return "P" }
    if mode == 0 { return "H" }
    return ""
}

private func tlLockSub(_ mode: Int) -> String {
    if mode == -2 { return "LOCKED" }
    if mode == 0 { return "HOLD" }
    return ""
}

private func tlLetter(_ mode: Int) -> String {
    if mode == -2 { return "P" }
    if mode == 0 { return "H" }
    if mode == 5 { return "N" }
    if mode == -1 { return "R" }
    return ""
}

private func tlMd(_ mode: Int) -> DashColor {
    if mode == -2 { return rgba(40.0, 48.0, 62.0) }
    if mode == 0 || mode == 5 { return rgba(38.0, 50.0, 68.0) }
    if mode == 2 { return rgba(42.0, 60.0, 70.0) }
    if mode == 3 { return rgba(62.0, 56.0, 46.0) }
    if mode == 4 { return rgba(40.0, 42.0, 50.0) }
    if mode == -1 { return rgba(66.0, 48.0, 36.0) }
    return rgba(48.0, 53.0, 62.0)
}

private func tlMl(_ mode: Int) -> DashColor {
    if mode == -2 { return rgba(168.0, 184.0, 206.0) }
    if mode == 0 || mode == 5 { return rgba(178.0, 202.0, 232.0) }
    if mode == 2 { return rgba(194.0, 222.0, 230.0) }
    if mode == 3 { return rgba(226.0, 212.0, 188.0) }
    if mode == 4 { return rgba(178.0, 184.0, 198.0) }
    if mode == -1 { return rgba(226.0, 196.0, 164.0) }
    return rgba(186.0, 192.0, 204.0)
}

private func tlFmtMMSS(_ totalSec: Double) -> String {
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



private func tlPill(canvas: DashCanvas, _ x: Double, _ y: Double, _ w: Double, _ h: Double, _ r: Double, _ fill: DashColor) {
    if w <= 0.1 || h <= 0.1 { return }
    canvas.drawPill(rect: DashRect(x: x, y: y, width: w, height: h), fill: fill, stroke: rgba(0.0, 0.0, 0.0, 0.0), radius: r)
}

private func tlPill2(canvas: DashCanvas, _ x: Double, _ y: Double, _ w: Double, _ h: Double, _ r: Double, _ fill: DashColor, _ stroke: DashColor) {
    if w <= 0.1 || h <= 0.1 { return }
    canvas.drawPill(rect: DashRect(x: x, y: y, width: w, height: h), fill: fill, stroke: stroke, radius: r)
}

private func tlSeg(canvas: DashCanvas, _ x1: Double, _ y1: Double, _ x2: Double, _ y2: Double, _ color: DashColor, _ w: Double) {
    canvas.drawLine(x1: x1, y1: y1, x2: x2, y2: y2, color: color, width: w, cap: DashLineCap.butt)
}

private func tlSegR(canvas: DashCanvas, _ x1: Double, _ y1: Double, _ x2: Double, _ y2: Double, _ color: DashColor, _ w: Double) {
    canvas.drawLine(x1: x1, y1: y1, x2: x2, y2: y2, color: color, width: w, cap: DashLineCap.round)
}

private func tlDot(canvas: DashCanvas, _ x: Double, _ y: Double, _ r: Double, _ color: DashColor) {
    canvas.fillCircle(cx: x, cy: y, radius: r, color: color)
}

private func tlRing(canvas: DashCanvas, _ cx: Double, _ cy: Double, _ r: Double, _ color: DashColor, _ w: Double) {
    canvas.drawArc(cx: cx, cy: cy, radius: r, startDeg: 0.0, endDeg: 360.0, color: color, lineWidth: w, cap: DashLineCap.butt)
}

private func tlTri(canvas: DashCanvas, _ x1: Double, _ y1: Double, _ x2: Double, _ y2: Double, _ x3: Double, _ y3: Double, _ fill: DashColor) {
    let path = DashPath()
    path.moveTo(x1, y1)
    path.lineTo(x2, y2)
    path.lineTo(x3, y3)
    path.close()
    canvas.fillPath(path: path, color: fill)
}

private func tlQuad(canvas: DashCanvas, _ x1: Double, _ y1: Double, _ x2: Double, _ y2: Double, _ x3: Double, _ y3: Double, _ x4: Double, _ y4: Double, _ fill: DashColor) {
    let path = DashPath()
    path.moveTo(x1, y1)
    path.lineTo(x2, y2)
    path.lineTo(x3, y3)
    path.lineTo(x4, y4)
    path.close()
    canvas.fillPath(path: path, color: fill)
}

private func tlQuadS(canvas: DashCanvas, _ x1: Double, _ y1: Double, _ x2: Double, _ y2: Double, _ x3: Double, _ y3: Double, _ x4: Double, _ y4: Double, _ fill: DashColor, _ stroke: DashColor, _ sw: Double) {
    let path = DashPath()
    path.moveTo(x1, y1)
    path.lineTo(x2, y2)
    path.lineTo(x3, y3)
    path.lineTo(x4, y4)
    path.close()
    canvas.fillPath(path: path, color: fill)
    canvas.strokePath(path: path, color: stroke, lineWidth: sw, cap: DashLineCap.butt, join: DashLineJoin.miter)
}

private func tlHair(canvas: DashCanvas, _ x: Double, _ y: Double, _ w: Double, _ h: Double, _ color: DashColor) {
    canvas.fillRect(rect: DashRect(x: x, y: y, width: w, height: h), color: color)
}



// 齐平分段条（frac 0..1；halo=1 时带柔光底）
private func tlSegBarH(canvas: DashCanvas, _ x: Double, _ y: Double, _ w: Double, _ h: Double, _ n: Int, _ frac: Double, _ col: DashColor, _ alpha: Double, _ gap: Double, _ radius: Double, _ halo: Double) {
    if n <= 0 || w <= 1.0 { return }
    let sw = (w - gap * toDouble(n - 1)) / toDouble(n)
    var i = 0
    while i < n {
        let bx = x + toDouble(i) * (sw + gap)
        tlPill(canvas, bx, y, sw, h, radius, rgba(28.0, 35.0, 48.0, 0.95 * alpha))
        let f = dClamp(frac * toDouble(n) - toDouble(i), 0.0, 1.0)
        if f > 0.02 {
            let fw = dMax(sw * 0.18, sw * f)
            if halo > 0.01 {
                tlPill(canvas, bx - 1.0, y - 1.5, fw + 2.0, h + 3.0, radius + 1.0, withAlpha(col, 0.20 * alpha * halo))
            }
            tlPill2(canvas, bx, y, fw, h, radius, withAlpha(col, 0.95 * alpha), withAlpha(lightenColor(col, 0.25), 0.45 * alpha))
        }
        i = i + 1
    }
}

// 斜切分段条（平行四边形）
private func tlSegBarSkew(canvas: DashCanvas, _ x: Double, _ y: Double, _ w: Double, _ h: Double, _ n: Int, _ frac: Double, _ col: DashColor, _ alpha: Double, _ sk: Double, _ gap: Double) {
    if n <= 0 || w <= 1.0 { return }
    let sw = (w - gap * toDouble(n - 1) - sk) / toDouble(n)
    var i = 0
    while i < n {
        let bx = x + toDouble(i) * (sw + gap)
        tlQuad(canvas, bx + sk, y, bx + sk + sw, y, bx + sw, y + h, bx, y + h, rgba(28.0, 35.0, 48.0, 0.95 * alpha))
        let f = dClamp(frac * toDouble(n) - toDouble(i), 0.0, 1.0)
        if f > 0.02 {
            let fw = sw * f
            tlQuadS(canvas, bx + sk, y, bx + sk + fw, y, bx + fw, y + h, bx, y + h, withAlpha(col, 0.95 * alpha), withAlpha(lightenColor(col, 0.3), 0.4 * alpha), 1.0)
        }
        i = i + 1
    }
}

// 中心零位双极条（kw：负=动能回收，正=输出）
private func tlBiBarH(canvas: DashCanvas, _ x: Double, _ y: Double, _ w: Double, _ h: Double, _ n: Int, _ zeroIdx: Int, _ kw: Double, _ alpha: Double, _ posCol: DashColor, _ negCol: DashColor, _ gap: Double, _ halo: Double) {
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
private func tlBiBarSkew(canvas: DashCanvas, _ x: Double, _ y: Double, _ w: Double, _ h: Double, _ n: Int, _ zeroIdx: Int, _ kw: Double, _ alpha: Double, _ posCol: DashColor, _ negCol: DashColor) {
    if n <= 0 || w <= 1.0 { return }
    let gap = 2.0
    let sk = 4.0
    let sw = (w - gap * toDouble(n - 1) - sk) / toDouble(n)
    var i = 0
    while i < n {
        let bx = x + toDouble(i) * (sw + gap)
        tlQuad(canvas, bx + sk, y, bx + sk + sw, y, bx + sw, y + h, bx, y + h, rgba(26.0, 33.0, 46.0, 0.95 * alpha))
        i = i + 1
    }
    let negN = zeroIdx
    let posN = n - zeroIdx
    if kw < -0.03 {
        let cnt = roundInt(dClamp(-kw / 1.5, 0.0, 1.0) * toDouble(negN))
        var j = 0
        while j < cnt {
            let bx = x + toDouble(zeroIdx - 1 - j) * (sw + gap)
            tlQuad(canvas, bx + sk, y, bx + sk + sw, y, bx + sw, y + h, bx, y + h, withAlpha(negCol, 0.95 * alpha))
            j = j + 1
        }
    } else {
        let cnt = roundInt(dClamp(kw / 7.2, 0.0, 1.0) * toDouble(posN))
        var j = 0
        while j < cnt {
            let t = toDouble(j) / toDouble(iMax(1, posN - 1))
            let col = mixColor(posCol, rgba(255.0, 255.0, 255.0), 0.10 + 0.40 * t)
            let bx = x + toDouble(zeroIdx + j) * (sw + gap)
            tlQuad(canvas, bx + sk, y, bx + sk + sw, y, bx + sw, y + h, bx, y + h, withAlpha(col, 0.95 * alpha))
            j = j + 1
        }
    }
    let zx = x + w * (toDouble(zeroIdx) / toDouble(n))
    canvas.fillRect(rect: DashRect(x: zx - 0.7, y: y - 4.0, width: 1.4, height: h + 8.0), color: rgba(230.0, 240.0, 252.0, 0.55 * alpha))
}



// ===========================================================================
// 数值右锚家族共享骨架（7 档主/副色、数据行、音乐态左条与中栏、主入口）
// ===========================================================================

private func tlC1(_ mode: Int) -> DashColor {
    if mode == -2 { return rgba(150, 162, 178) }
    if (mode == 0 || mode == 5) { return rgba(216, 255, 46) }
    if mode == -1 { return rgba(255, 150, 60) }
    if mode == 1 { return rgba(168, 178, 190) }
    if mode == 2 { return rgba(90, 232, 180) }
    if mode == 3 { return rgba(216, 255, 46) }
    if mode == 4 { return rgba(255, 59, 92) }
    return rgba(216, 255, 46)
}

private func tlC2(_ mode: Int) -> DashColor {
    if mode == -2 { return rgba(100, 110, 126) }
    if (mode == 0 || mode == 5) { return rgba(199, 125, 255) }
    if mode == -1 { return rgba(199, 125, 255) }
    if mode == 1 { return rgba(120, 130, 144) }
    if mode == 2 { return rgba(199, 125, 255) }
    if mode == 3 { return rgba(199, 125, 255) }
    if mode == 4 { return rgba(255, 216, 120) }
    return rgba(199, 125, 255)
}

// 主字：正向档显示速度数字，锁止档显示 P / H / N / R
private func tlBig(_ s: TelemetrySnapshot, _ mode: Int) -> String {
    if mode == -2 { return "P" }
    if mode == 0 { return "H" }
    if mode == 5 { return "N" }
    if mode == -1 { return "R" }
    return dashboardSpeedText(s)
}

private func tlBigCaption(_ mode: Int) -> String {
    if mode == -2 { return "PARK · LOCKED" }
    if mode == 0 { return "HILL HOLD" }
    if mode == 5 { return "NEUTRAL" }
    if mode == -1 { return "REVERSE" }
    return "KM/H"
}

private func tlRow(canvas: DashCanvas, _ xl: Double, _ xr: Double, _ y: Double, _ label: String, _ value: String, _ labCol: DashColor, _ valCol: DashColor, _ alpha: Double, _ ls: Double, _ vs: Double, _ kern: Double) {
    canvas.drawText(text: label, x: xl, y: y, size: ls, weight: DashFontWeight.semibold, color: withAlpha(labCol, alpha), align: DashTextAlign.left, kern: kern)
    canvas.drawText(text: value, x: xr, y: y, size: vs, weight: DashFontWeight.bold, color: withAlpha(valCol, alpha), align: DashTextAlign.right)
}

private func tlPowerText(_ kw: Double) -> String {
    return "\(fmt1(kw)) kW"
}

private func tlRangeText(_ s: TelemetrySnapshot) -> String {
    var out: String = "--"
    if let rk = s.vehicleRangeKm { out = "\(fmt0(rk)) km" }
    return out
}

private func tlBattText(_ ctx: DashThemeContext) -> String {
    if !ctx.battery.hasData { return "--" }
    return ctx.battery.percentText
}

// ---------- 音乐态左条（保留 电量% / 续航 / 功率 / 电压 / 行程 / 时钟） ----------
private func tlMusicStrip(canvas: DashCanvas, ctx: DashThemeContext, s: TelemetrySnapshot, sx: Double, sy: Double, u: Double, mode: Int, accent: DashColor, gearRaw: Int, kw: Double, isRegen: Bool, alpha: Double, panel: DashColor, stroke: DashColor, ink: DashColor, sub: DashColor) {
    let x0 = 22.0 - (1.0 - alpha) * 22.0
    let y0 = 24.0
    let noCol = rgba(0.0, 0.0, 0.0, 0.0)
    if panel.a > 0.01 {
        canvas.drawSolidCard(rect: DashRect(x: x0, y: y0, width: 214.0, height: 432.0), fill: withAlpha(panel, panel.a * alpha), stroke: withAlpha(stroke, stroke.a * alpha), radius: 12.0)
    }
    canvas.fillRect(rect: DashRect(x: x0 + 18.0, y: y0 + 22.0, width: 4.0, height: 14.0), color: withAlpha(accent, alpha))
    canvas.drawText(text: "NOW PLAYING", x: x0 + 30.0, y: y0 + 29.0, size: 10.0, weight: DashFontWeight.bold, color: withAlpha(accent, alpha), align: DashTextAlign.left, kern: 2.2)
    canvas.setFontDesign(design: DashFontDesign.standard)
    canvas.drawText(text: tlName(mode), x: x0 + 18.0, y: y0 + 58.0, size: 22.0, weight: DashFontWeight.bold, color: withAlpha(ink, alpha), align: DashTextAlign.left, kern: 0.8)
    canvas.setFontDesign(design: DashFontDesign.mecha)
    canvas.drawText(text: "GEAR \(fmtInt2(gearRaw)) · LYRIC", x: x0 + 18.0, y: y0 + 84.0, size: 9.5, weight: DashFontWeight.semibold, color: withAlpha(sub, alpha), align: DashTextAlign.left, kern: 1.8)
    canvas.fillRect(rect: DashRect(x: x0 + 18.0, y: y0 + 100.0, width: 178.0, height: 1.0), color: withAlpha(sub, 0.32 * alpha))

    let pct = toDouble(ctx.battery.percent ?? 0.0)
    let low = ctx.battery.hasData && pct <= 15.0
    let pctCol = low ? rgba(255.0, 74.0, 88.0) : ink
    canvas.drawText(text: "BATTERY", x: x0 + 18.0, y: y0 + 120.0, size: 10.0, weight: DashFontWeight.semibold, color: withAlpha(sub, alpha), align: DashTextAlign.left, kern: 1.8)
    canvas.drawText(text: tlBattText(ctx), x: x0 + 18.0, y: y0 + 150.0, size: 30.0, weight: DashFontWeight.heavy, color: withAlpha(pctCol, alpha), align: DashTextAlign.left, kern: 0.4)
    canvas.drawPill(rect: DashRect(x: x0 + 18.0, y: y0 + 174.0, width: 178.0, height: 4.0), fill: withAlpha(sub, 0.30 * alpha), stroke: noCol, radius: 2.0)
    if pct > 1.0 {
        let fw = dMax(4.0, 178.0 * dClamp(pct / 100.0, 0.0, 1.0))
        canvas.drawPill(rect: DashRect(x: x0 + 18.0, y: y0 + 174.0, width: fw, height: 4.0), fill: withAlpha(accent, alpha), stroke: noCol, radius: 2.0)
    }

    tlRow(canvas, x0 + 18.0, x0 + 196.0, y0 + 208.0, "RANGE", tlRangeText(s), sub, ink, alpha, 10.0, 16.0, 1.6)
    tlRow(canvas, x0 + 18.0, x0 + 196.0, y0 + 238.0, "POWER", tlPowerText(kw), sub, isRegen ? accent : ink, alpha, 10.0, 16.0, 1.6)
    tlRow(canvas, x0 + 18.0, x0 + 196.0, y0 + 268.0, "VOLT", ctx.battery.voltageText ?? "--", sub, ink, alpha, 10.0, 16.0, 1.6)
    tlRow(canvas, x0 + 18.0, x0 + 196.0, y0 + 298.0, "TRIP", "\(fmt1(s.displayedTripDistanceKm)) km", sub, ink, alpha, 10.0, 16.0, 1.6)

    canvas.fillRect(rect: DashRect(x: x0 + 18.0, y: y0 + 326.0, width: 178.0, height: 1.0), color: withAlpha(sub, 0.32 * alpha))
    canvas.drawText(text: snapshotClockText(s), x: x0 + 18.0, y: y0 + 402.0, size: 20.0, weight: DashFontWeight.heavy, color: withAlpha(ink, alpha), align: DashTextAlign.left, monoDigits: true, kern: 0.8)
}

// ---------- 音乐态中栏（封面 / 歌名 / 大字歌词 / 进度；style 0 无板 1 圆角卡 2 直角板） ----------
private func tlMusicStage(canvas: DashCanvas, ctx: DashThemeContext, s: TelemetrySnapshot, sx: Double, sy: Double, u: Double, accent: DashColor, accent2: DashColor, alpha: Double, t: Double, wrapU: Int, ink: DashColor, sub: DashColor, panel: DashColor, stroke: DashColor, style: Int) {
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
    canvas.drawText(text: tlFmtMMSS(s.mediaDurationSec * prog), x: px0, y: 170.0, size: 9.5, weight: DashFontWeight.semibold, color: withAlpha(sub, alpha), align: DashTextAlign.left, monoDigits: true, kern: 0.5)
    canvas.drawText(text: tlFmtMMSS(s.mediaDurationSec), x: px0 + pwid, y: 170.0, size: 9.5, weight: DashFontWeight.semibold, color: withAlpha(sub, alpha), align: DashTextAlign.right, monoDigits: true, kern: 0.5)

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
public func drawTelemetryTheme(
    canvas: DashCanvas,
    powerFX: PowerFXState,
    reactiveFX: ReactiveThemeState,
    s: TelemetrySnapshot
) {
    let ctx = beginReactiveThemeFrame(themeKey: "telemetry", canvas: canvas, state: reactiveFX, powerFX: powerFX, s: s)
    let stage = resolveResponsiveStage(ctx: ctx, policy: UpperLayoutPolicy.expandHeroWhenNoNav)
    let work = stage.workRect
    let sx = work.width / 1024.0
    let sy = work.height / 480.0
    let u = dMin(sx, sy)
    let mode = tlMode(ctx)
    let accent = tlC1(mode)
    let accent2 = tlC2(mode)
    let gearName = tlName(mode)
    let gearRaw = tlRaw(mode)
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

    tlBg(canvas, ctx, s, sx, sy, u, mode, accent, accent2, gearRaw, kw, isRegen, musicMix, t, nm, sFrac)
    tlNumeral(canvas, s, mode, accent, accent2, musicMix, t, nm)

    let aR = 1.0 - smoothstep(dClamp(musicMix / 0.55, 0.0, 1.0))
    if aR > 0.01 {
        tlLeft(canvas, ctx, s, sx, sy, u, mode, accent, accent2, gearName, gearRaw, kw, isRegen, aR, t)
    }
    let aM = smoothstep(dClamp(musicMix / 0.7, 0.0, 1.0))
    if aM > 0.01 {
        tlStrip(canvas, ctx, s, sx, sy, u, mode, accent, gearName, gearRaw, kw, isRegen, aM, t)
        tlLyric(canvas, ctx, s, sx, sy, u, mode, accent, accent2, aM, t)
    }

    if mode == 4 && ctx.effectiveGear.hasData && ctx.fx.gearShiftElapsedSec >= 0.0 && ctx.fx.gearShiftElapsedSec < 1.2 {
        tlCinema(canvas, ctx.fx.gearShiftElapsedSec)
    }
    canvas.restore()
}

// ---------- 轨道 / 圆弧小工具（指针与弧线共用） ----------
private func tlRad2(_ deg: Double) -> Double {
    return deg * 0.017453292519943295
}

private func tlPtX(_ cx: Double, _ r: Double, _ deg: Double) -> Double {
    return cx + r * dCos(tlRad2(deg))
}

private func tlPtY(_ cy: Double, _ r: Double, _ deg: Double) -> Double {
    return cy + r * dSin(tlRad2(deg))
}

private func tlFrac(_ v: Double) -> Double {
    return v - toDouble(floorInt(v))
}

private func tlHash(_ i: Int) -> Double {
    return hashUnit(i, 7)
}

private func tlArcLine(canvas: DashCanvas, _ cx: Double, _ cy: Double, _ r: Double, _ a0: Double, _ a1: Double, _ col: DashColor, _ w: Double, _ cap: DashLineCap) {
    canvas.drawArc(cx: cx, cy: cy, radius: r, startDeg: a0, endDeg: a1, color: col, lineWidth: w, cap: cap)
}


// ===========================================================================
// TELEMETRY · 遥测 — 赛道数据 / 曜黑 + 荧光黄绿 + 等宽字
// 右侧 252px 白色速度字；左栏 STREET + 五行数据 + 60 秒速度遥测折线 + G 值圆盘
// ===========================================================================

private func tlBg(canvas: DashCanvas, ctx: DashThemeContext, s: TelemetrySnapshot, sx: Double, sy: Double, u: Double, mode: Int, accent: DashColor, accent2: DashColor, gearRaw: Int, kw: Double, isRegen: Bool, musicMix: Double, t: Double, nm: Double, sFrac: Double) {
    canvas.fillRect(rect: DashRect(x: 0.0, y: 0.0, width: 1024.0, height: 480.0), color: rgba(5.0, 6.0, 7.0))
    canvas.drawRadialGradient(cx: 737.0, cy: 216.0, radius: 620.0, colors: [rgba(16.0, 20.0, 23.0), rgba(8.0, 9.0, 11.0), rgba(5.0, 6.0, 7.0)], locations: [0.0, 0.6, 1.0])
    // 垂直时间刻度线（极淡）
    var i = 0
    while i < 24 {
        let x = 46.0 + toDouble(i) * 40.0
        canvas.fillRect(rect: DashRect(x: x, y: 64.0, width: 1.0, height: 392.0), color: rgba(32.0, 37.0, 41.0, 0.42))
        i = i + 1
    }
    // 水平基准线
    canvas.fillRect(rect: DashRect(x: 46.0, y: 64.0, width: 932.0, height: 1.0), color: rgba(32.0, 37.0, 41.0, 0.95))
    canvas.fillRect(rect: DashRect(x: 46.0, y: 64.0, width: 400.0 * (1.0 - 0.4 * musicMix), height: 2.0), color: withAlpha(accent, 0.85))
    // 右上角分段计时条
    canvas.fillRect(rect: DashRect(x: 46.0, y: 56.0, width: 932.0, height: 1.0), color: rgba(32.0, 37.0, 41.0, 0.6))
    // 氮气时出现的速度带（右下）
    if nm > 0.02 {
        canvas.fillLinearGradient(rect: DashRect(x: 620.0, y: 300.0, width: 380.0, height: 90.0), x1: 620.0, y1: 345.0, x2: 1000.0, y2: 345.0, colors: [withAlpha(accent, 0.0), withAlpha(accent, 0.16 * nm)], locations: [0.0, 1.0])
    }
}

private func tlNumeral(canvas: DashCanvas, s: TelemetrySnapshot, mode: Int, accent: DashColor, accent2: DashColor, musicMix: Double, t: Double, nm: Double) {
    let big = tlBig(s, mode)
    let size = 252.0 * dLerp(1.0, 0.9, musicMix)
    let xR = 980.0
    let yC = 204.0
    let dx = nm * 3.0 * dSin(t * 39.0)
    let dy = nm * 2.0 * dSin(t * 31.0)
    canvas.drawText(text: big, x: xR + 5.0 + dx, y: yC + 5.0 + dy, size: size, weight: DashFontWeight.heavy, color: rgba(0.0, 0.0, 0.0, 0.85), align: DashTextAlign.right, kern: -2.0)
    canvas.drawText(text: big, x: xR + dx, y: yC + dy, size: size, weight: DashFontWeight.heavy, color: rgba(247.0, 249.0, 250.0, 1.0), align: DashTextAlign.right, kern: -2.0, glowColor: withAlpha(accent, 0.16 + 0.30 * nm))
    if mode >= 1 && mode <= 4 {
        canvas.drawText(text: "KM/H", x: 976.0, y: 338.0, size: 18.0, weight: DashFontWeight.bold, color: withAlpha(accent, 1.0), align: DashTextAlign.right, kern: 10.0)
        let delta = mode == 4 ? "Δ -1.84 · NEW BEST" : "Δ -0.21 · PERSONAL BEST"
        canvas.drawText(text: delta, x: 978.0, y: 362.0, size: 12.5, weight: DashFontWeight.bold, color: withAlpha(accent, 0.95), align: DashTextAlign.right, kern: 1.4)
    } else {
        canvas.drawText(text: tlBigCaption(mode), x: 978.0, y: 338.0, size: 17.0, weight: DashFontWeight.bold, color: withAlpha(accent, 1.0), align: DashTextAlign.right, kern: 3.4)
    }
}

private func tlChev(canvas: DashCanvas, _ x: Double, _ y: Double, _ col: DashColor) {
    canvas.drawLine(x1: x, y1: y - 9.0, x2: x + 7.0, y2: y, color: col, width: 2.2, cap: DashLineCap.round)
    canvas.drawLine(x1: x + 7.0, y1: y, x2: x, y2: y + 9.0, color: col, width: 2.2, cap: DashLineCap.round)
}

// ---------- 遥测折线（60 秒窗口，随 ctx.now 流动 + 速度幅度） ----------
private func tlTrace(canvas: DashCanvas, _ sFrac: Double, _ t: Double, _ accent: DashColor, _ alpha: Double, _ x0: Double, _ y0: Double, _ w: Double, _ h: Double, _ n: Int) {
    let base = 0.22 + 0.30 * sFrac
    let gain = 0.26 + 0.22 * sFrac
    var px = x0
    var py = y0 + h - (base + gain * 0.4) * h
    var i = 1
    while i <= n {
        let ph = t * 1.4
        let bump = dMax(0.0, 1.0 - dAbs(toDouble(i) - toDouble(n) * 0.82) / 8.0)
        let v = dClamp(base + gain * (0.55 * dSin(toDouble(i) * 0.33 - ph) + 0.30 * dSin(toDouble(i) * 0.9 + 1.2) + 0.30 * bump * bump), 0.05, 0.95)
        let nx = x0 + w * toDouble(i) / toDouble(n)
        let ny = y0 + h - v * h
        canvas.drawLine(x1: px, y1: py, x2: nx, y2: ny, color: withAlpha(accent, alpha), width: 2.2, cap: DashLineCap.round)
        px = nx
        py = ny
        i = i + 1
    }
    canvas.fillCircle(cx: px, cy: py, radius: 4.0, color: withAlpha(accent, alpha))
}

// ---------- 骑行态左栏 ----------
private func tlLeft(canvas: DashCanvas, ctx: DashThemeContext, s: TelemetrySnapshot, sx: Double, sy: Double, u: Double, mode: Int, accent: DashColor, accent2: DashColor, gearName: String, gearRaw: Int, kw: Double, isRegen: Bool, alpha: Double, t: Double) {
    let ink = rgba(244.0, 246.0, 248.0, alpha)
    let sub = rgba(139.0, 145.0, 152.0, alpha)
    let dim = rgba(120.0, 126.0, 134.0, alpha)
    let xL = 46.0 - (1.0 - alpha) * 14.0

    // 头部
    canvas.drawText(text: "TELEMETRY · AE5i", x: xL, y: 40.0, size: 12.0, weight: DashFontWeight.semibold, color: sub, align: DashTextAlign.left, kern: 3.6)
    canvas.drawText(text: "S1 14.21", x: 842.0, y: 40.0, size: 12.0, weight: DashFontWeight.semibold, color: sub, align: DashTextAlign.right, kern: 1.2)
    canvas.drawText(text: "S2 12.08", x: 908.0, y: 40.0, size: 12.0, weight: DashFontWeight.bold, color: rgba(199.0, 125.0, 255.0, alpha), align: DashTextAlign.right, kern: 1.2)
    canvas.drawText(text: "S3 12.11", x: 976.0, y: 40.0, size: 12.0, weight: DashFontWeight.semibold, color: sub, align: DashTextAlign.right, kern: 1.2)

    // 档位名 + 荧光线
    let gs = gearName == "ZEEHO SPORT" ? 44.0 : 60.0
    canvas.drawText(text: gearName, x: xL - 4.0, y: 114.0, size: gs * u, weight: DashFontWeight.heavy, color: ink, align: DashTextAlign.left, kern: 4.6)
    canvas.fillRect(rect: DashRect(x: xL - 2.0, y: 148.0, width: 122.0, height: 6.0), color: withAlpha(accent, alpha))

    // 五行数据
    var i = 0
    while i < 5 {
        let y = 186.0 + toDouble(i) * 31.0
        canvas.fillRect(rect: DashRect(x: xL, y: y + 13.0, width: 402.0, height: 1.0), color: rgba(29.0, 34.0, 38.0, 0.95 * alpha))
        if i == 0 {
            tlLineRow(canvas, xL, 448.0, y, "BATTERY", tlBattText(ctx), sub, ink, alpha)
        }
        if i == 1 {
            tlLineRow(canvas, xL, 448.0, y, "RANGE", tlRangeText(s), sub, ink, alpha)
        }
        if i == 2 {
            tlLineRow(canvas, xL, 448.0, y, "POWER", tlPowerText(kw), sub, isRegen ? accent : ink, alpha)
        }
        if i == 3 {
            tlLineRow(canvas, xL, 448.0, y, "VOLT", ctx.battery.voltageText ?? "--", sub, ink, alpha)
        }
        if i == 4 {
            tlLineRow(canvas, xL, 448.0, y, "TRIP", "\(fmt1(s.displayedTripDistanceKm)) km", sub, ink, alpha)
        }
        i = i + 1
    }

    // 速度遥测折线面板
    canvas.drawPill(rect: DashRect(x: xL - 2.0, y: 340.0, width: 416.0, height: 100.0), fill: rgba(12.0, 15.0, 17.0, 0.95 * alpha), stroke: rgba(29.0, 34.0, 38.0, 0.95 * alpha), radius: 4.0)
    canvas.fillRect(rect: DashRect(x: xL + 8.0, y: 396.0, width: 394.0, height: 1.0), color: rgba(26.0, 31.0, 35.0, alpha))
    canvas.fillRect(rect: DashRect(x: xL + 8.0, y: 364.0, width: 394.0, height: 1.0), color: rgba(22.0, 27.0, 31.0, alpha))
    canvas.drawText(text: "SPEED TRACE · 60S", x: xL + 10.0, y: 352.0, size: 9.5, weight: DashFontWeight.semibold, color: sub, align: DashTextAlign.left, kern: 2.2)
    let sFrac = dClamp(s.speedKmh / dMax(25.0, s.maxScaleKmh), 0.0, 1.0)
    tlTrace(canvas, sFrac, t, accent, alpha, xL + 10.0, 360.0, 388.0, 70.0, 46)

    // G 值圆盘（右下）
    let gx = 930.0
    let gy = 420.0
    let gr = 28.0
    canvas.drawArc(cx: gx, cy: gy, radius: gr, startDeg: 0.0, endDeg: 360.0, color: rgba(36.0, 42.0, 47.0, alpha), lineWidth: 4.0, cap: DashLineCap.butt)
    canvas.drawLine(x1: gx - gr + 2.0, y1: gy, x2: gx + gr - 2.0, y2: gy, color: rgba(36.0, 42.0, 47.0, alpha), width: 1.4, cap: DashLineCap.butt)
    canvas.drawLine(x1: gx, y1: gy - gr + 2.0, x2: gx, y2: gy + gr - 2.0, color: rgba(36.0, 42.0, 47.0, alpha), width: 1.4, cap: DashLineCap.butt)
    let lean = dClamp(s.leanAngleDeg, -40.0, 40.0)
    let dx = gr * dSin(lean * 0.04)
    let dy = -gr * dCos(lean * 0.04)
    canvas.drawLine(x1: gx, y1: gy, x2: gx + dx, y2: gy + dy, color: withAlpha(accent, 0.75 * alpha), width: 2.0, cap: DashLineCap.round)
    canvas.fillCircle(cx: gx + dx, cy: gy + dy, radius: 4.6, color: rgba(255.0, 59.0, 92.0, alpha))
    canvas.drawText(text: "G 0.42", x: 892.0, y: 404.0, size: 13.0, weight: DashFontWeight.bold, color: ink, align: DashTextAlign.right, kern: 0.8)
    canvas.drawText(text: "LEAN \(roundInt(dAbs(lean)))°", x: 892.0, y: 424.0, size: 10.5, weight: DashFontWeight.semibold, color: sub, align: DashTextAlign.right, kern: 1.4)
}

private func tlLineRow(canvas: DashCanvas, _ xl: Double, _ xr: Double, _ y: Double, _ label: String, _ value: String, _ labCol: DashColor, _ valCol: DashColor, _ alpha: Double) {
    canvas.drawText(text: label, x: xl, y: y, size: 12.0, weight: DashFontWeight.semibold, color: labCol, align: DashTextAlign.left, kern: 2.2)
    canvas.drawText(text: value, x: xr, y: y, size: 21.0, weight: DashFontWeight.bold, color: valCol, align: DashTextAlign.right)
}

private func tlStrip(canvas: DashCanvas, ctx: DashThemeContext, s: TelemetrySnapshot, sx: Double, sy: Double, u: Double, mode: Int, accent: DashColor, gearName: String, gearRaw: Int, kw: Double, isRegen: Bool, alpha: Double, t: Double) {
    tlMusicStrip(canvas, ctx, s, sx, sy, u, mode, accent, gearRaw, kw, isRegen, alpha, rgba(10.0, 13.0, 14.0, 0.93), rgba(216.0, 255.0, 46.0, 0.22), rgba(244.0, 246.0, 248.0, 1.0), rgba(139.0, 145.0, 152.0, 1.0))
}

private func tlLyric(canvas: DashCanvas, ctx: DashThemeContext, s: TelemetrySnapshot, sx: Double, sy: Double, u: Double, mode: Int, accent: DashColor, accent2: DashColor, alpha: Double, t: Double) {
    tlMusicStage(canvas, ctx, s, sx, sy, u, accent, accent2, alpha, t, 18, rgba(244.0, 246.0, 248.0, 1.0), rgba(139.0, 145.0, 152.0, 1.0), rgba(10.0, 13.0, 14.0, 0.95), rgba(216.0, 255.0, 46.0, 0.24), 1)
}

// ---------- SPORT 过场（1.2s）：三颗发车灯 → ZEEHO SPORT + 荧光速度带 → 扫描线 ----------
private func tlCinema(canvas: DashCanvas, _ el: Double) {
    let bg = rgba(5.0, 6.0, 7.0)
    let lime = rgba(216.0, 255.0, 46.0)
    let red = rgba(255.0, 59.0, 92.0)
    let white = rgba(247.0, 249.0, 250.0)
    let aIn = smoothstep(dClamp(el / 0.12, 0.0, 1.0))
    let aOut = 1.0 - smoothstep(dClamp((el - 1.0) / 0.2, 0.0, 1.0))
    let a = aIn * aOut
    canvas.fillRect(rect: DashRect(x: 0.0, y: 0.0, width: 1024.0, height: 480.0), color: withAlpha(bg, 0.90 * a))

    // 三颗发车灯：红 红 绿
    var k = 0
    while k < 3 {
        let on = smoothstep(dClamp((el - 0.06 - toDouble(k) * 0.08) / 0.06, 0.0, 1.0))
        let cxk = 448.0 + toDouble(k) * 64.0
        let col = k == 2 ? lime : red
        canvas.drawArc(cx: cxk, cy: 112.0, radius: 18.0, startDeg: 0.0, endDeg: 360.0, color: rgba(58.0, 64.0, 70.0, 0.9 * aOut), lineWidth: 3.0, cap: DashLineCap.butt)
        if on > 0.02 {
            canvas.fillCircle(cx: cxk, cy: 112.0, radius: 16.0 * on, color: withAlpha(col, (0.35 + 0.65 * on) * aOut))
            canvas.drawArc(cx: cxk, cy: 112.0, radius: 26.0 + 8.0 * on, startDeg: 0.0, endDeg: 360.0, color: withAlpha(col, 0.35 * on * aOut), lineWidth: 2.0, cap: DashLineCap.butt)
        }
        k = k + 1
    }

    // 大字
    let p2 = smoothstep(dClamp((el - 0.24) / 0.22, 0.0, 1.0)) * aOut
    let slide = (1.0 - p2) * 30.0
    canvas.setFontDesign(design: DashFontDesign.standard)
    canvas.drawText(text: "ZEEHO", x: 512.0 - slide, y: 214.0, size: 82.0, weight: DashFontWeight.heavy, color: rgba(247.0, 249.0, 250.0, p2), align: DashTextAlign.center, kern: 16.0)
    canvas.setFontDesign(design: DashFontDesign.mecha)
    canvas.drawText(text: "SPORT", x: 512.0 + slide, y: 298.0, size: 122.0, weight: DashFontWeight.heavy, color: withAlpha(lime, p2), align: DashTextAlign.center, kern: 10.0, glowColor: withAlpha(lime, 0.36 * p2))
    let bw = 520.0 * p2
    canvas.fillRect(rect: DashRect(x: 512.0 - bw * 0.5, y: 362.0, width: bw, height: 5.0), color: withAlpha(lime, 0.95 * p2))
    let p3 = smoothstep(dClamp((el - 0.3) / 0.2, 0.0, 1.0)) * aOut
    canvas.drawText(text: "GEAR 04 · ZEEHO SPORT · LAUNCH CONTROL", x: 512.0, y: 392.0, size: 13.0, weight: DashFontWeight.semibold, color: rgba(200.0, 206.0, 212.0, 0.92 * p3), align: DashTextAlign.center, kern: 3.8)

    // 扫描线
    let sc = tlFrac(el * 0.95)
    let sy2 = -30.0 + sc * 540.0
    canvas.fillLinearGradient(rect: DashRect(x: 0.0, y: sy2 - 18.0, width: 1024.0, height: 22.0), x1: 0.0, y1: sy2 - 18.0, x2: 0.0, y2: sy2 + 4.0, colors: [rgba(216.0, 255.0, 46.0, 0.0), rgba(216.0, 255.0, 46.0, 0.20 * aOut)], locations: [0.0, 1.0])
    canvas.fillRect(rect: DashRect(x: 0.0, y: sy2, width: 1024.0, height: 2.0), color: rgba(216.0, 255.0, 46.0, 0.55 * aOut))
}

// ---------- 氮气：折线飙升 + 测量环 + 扫描线 + 四角支架（零灯柱） ----------
public func drawTelemetryNitro(canvas: DashCanvas, ctx: NitroEffectContext) {
    let nm = dClamp(ctx.fx.activeMix, 0.0, 1.0)
    if nm <= 0.01 { return }
    let sp = ctx.screen
    let wW = sp.width - sp.leftInset - sp.rightInset
    let wH = sp.height - sp.topInset - sp.bottomInset
    let sx = wW / 1024.0
    let sy = wH / 480.0
    let mode = tlModeFromGear(ctx.s.vehicleGear)
    let acc = tlC1(mode)
    let nt = ctx.fx.effectTime
    let lime = rgba(216.0, 255.0, 46.0)
    let white = rgba(247.0, 249.0, 250.0)
    let pi = 3.141592653589793

    canvas.save()
    canvas.clipOutKeepouts()
    canvas.translate(dx: sp.leftInset, dy: sp.topInset)
    canvas.scale(sx: sx, sy: sy)

    // 底部飙升折线（全宽）
    var px = 0.0
    var py = 468.0 - 30.0 * nm
    var i = 1
    while i <= 40 {
        let x = toDouble(i) * 25.6
        let v = 0.5 + 0.34 * dSin(toDouble(i) * 0.75 + nt * 9.0) * dSin(toDouble(i) * 0.19 + 1.0) + 0.2 * dSin(nt * 14.0)
        let y = 474.0 - dClamp(v, 0.05, 0.98) * (56.0 + 26.0 * nm)
        canvas.drawLine(x1: px, y1: py, x2: x, y2: y, color: withAlpha(lime, 0.85 * nm), width: 2.2, cap: DashLineCap.round)
        px = x
        py = y
        i = i + 1
    }

    // 右区测量环
    var r = 0
    while r < 3 {
        let rr = 150.0 + toDouble(r) * 54.0 + tlFrac(nt * 0.9) * 40.0
        let ra = nm * (1.0 - toDouble(r) * 0.2) * 0.45
        canvas.drawArc(cx: 892.0, cy: 214.0, radius: rr, startDeg: 0.0, endDeg: 360.0, color: withAlpha(white, ra), lineWidth: 1.8, cap: DashLineCap.butt)
        // 四段打断刻度
        var q = 0
        while q < 4 {
            let a0 = toDouble(q) * 90.0 + nt * 60.0
            canvas.drawArc(cx: 892.0, cy: 214.0, radius: rr, startDeg: a0, endDeg: a0 + 18.0, color: withAlpha(lime, ra * 1.6), lineWidth: 3.0, cap: DashLineCap.butt)
            q = q + 1
        }
        r = r + 1
    }

    // 全屏扫描线
    let scp = tlFrac(nt * 0.7)
    let scx = -40.0 + scp * 1104.0
    canvas.fillLinearGradient(rect: DashRect(x: scx - 40.0, y: 0.0, width: 44.0, height: 480.0), x1: scx - 40.0, y1: 0.0, x2: scx + 4.0, y2: 0.0, colors: [rgba(216.0, 255.0, 46.0, 0.0), rgba(216.0, 255.0, 46.0, 0.22 * nm)], locations: [0.0, 1.0])
    canvas.fillRect(rect: DashRect(x: scx, y: 0.0, width: 2.0, height: 480.0), color: withAlpha(lime, 0.55 * nm))

    // 四角支架
    let cl = 22.0 + 14.0 * nm
    let ca = 0.85 * nm
    canvas.drawLine(x1: 22.0, y1: 22.0, x2: 22.0 + cl, y2: 22.0, color: withAlpha(lime, ca), width: 2.4, cap: DashLineCap.butt)
    canvas.drawLine(x1: 22.0, y1: 22.0, x2: 22.0, y2: 22.0 + cl, color: withAlpha(lime, ca), width: 2.4, cap: DashLineCap.butt)
    canvas.drawLine(x1: 1002.0, y1: 22.0, x2: 1002.0 - cl, y2: 22.0, color: withAlpha(lime, ca), width: 2.4, cap: DashLineCap.butt)
    canvas.drawLine(x1: 1002.0, y1: 22.0, x2: 1002.0, y2: 22.0 + cl, color: withAlpha(lime, ca), width: 2.4, cap: DashLineCap.butt)
    canvas.drawLine(x1: 22.0, y1: 458.0, x2: 22.0 + cl, y2: 458.0, color: withAlpha(lime, ca), width: 2.4, cap: DashLineCap.butt)
    canvas.drawLine(x1: 22.0, y1: 458.0, x2: 22.0, y2: 458.0 - cl, color: withAlpha(lime, ca), width: 2.4, cap: DashLineCap.butt)
    canvas.drawLine(x1: 1002.0, y1: 458.0, x2: 1002.0 - cl, y2: 458.0, color: withAlpha(lime, ca), width: 2.4, cap: DashLineCap.butt)
    canvas.drawLine(x1: 1002.0, y1: 458.0, x2: 1002.0, y2: 458.0 - cl, color: withAlpha(lime, ca), width: 2.4, cap: DashLineCap.butt)

    // 边缘线
    canvas.fillRect(rect: DashRect(x: 0.0, y: 8.0, width: 1024.0 * nm, height: 2.4), color: withAlpha(acc, 0.9 * nm))
    canvas.fillRect(rect: DashRect(x: 1024.0 - 1024.0 * nm, y: 470.0, width: 1024.0 * nm, height: 2.4), color: withAlpha(acc, 0.9 * nm))

    if nt >= 0.0 && nt < 0.14 {
        canvas.fillRect(rect: DashRect(x: 0.0, y: 0.0, width: 1024.0, height: 480.0), color: rgba(247.0, 249.0, 250.0, (1.0 - nt / 0.14) * 0.28))
    }
    canvas.restore()
}
