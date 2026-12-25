// Copyright (c) 2026 RideSafe Wayne
// Custom WRC Rally / MoTeC Motorsport Data Acquisition Theme — ZEEHO Exclusive

import Foundation

// @ninebot-theme
// id: motec_rally
// name: WRC 赛车数据台
// shortTag: MoTeC 极核
// subtitle: 极核专属 WRC / MoTeC 数据矩阵 · 14灯负荷条 · 压降估算 · 导航融合
// description: 专为极核全系宽屏（6.2 寸 AE5i 1024×480、AE3 1600×770 及 7 寸全宽预适配）打造的 WRC / MoTeC 纯血数据采集风格仪表。顶部 14 颗圆形换挡/负荷 LED 灯带（绿→黄→红→峰蓝爆闪），左侧 -1.5~7.2 kW 纵向分段负荷条与数据源状态，中左超大高反差车速，右侧 2×2 清晰矩阵直显整数功率、母线电流、电池电压与负载压降估算（EST ΔV）及 SOC 电量，底栏极简汇总里程/时间/峰值/极速；支持高德导航热插拔与专属蓝光过载氮气特效。
// author: RideSafe Wayne
// authorUrl: https://github.com/Waynedotapk
// appearance: dark
// brands: zeeho
// screens: 6.2inch, 7inch
// tags: racing, mechanical, navigation
// entry: drawMotecRallyTheme
// nitroEntry: drawMotecRallyNitro
// nitroOpaqueTakeover: false
// reactive: true
// navigation: true
// mapBackdrop: true
// continuousDynamic: false
// customWallpaper: true

// MARK: - Palette & Constants

private let mrMinKW: Double = -1.5
private let mrMaxKW: Double = 7.2
private let mrEstPackOhm: Double = 0.032

private let mrBg = rgba(7.0, 8.0, 10.0)
private let mrCellBg = rgba(12.0, 14.0, 18.0, 0.90)
private let mrBorder = rgba(52.0, 60.0, 70.0, 0.85)
private let mrDivider = rgba(44.0, 52.0, 62.0, 0.90)
private let mrWhite = rgba(246.0, 248.0, 252.0)
private let mrLabel = rgba(136.0, 148.0, 162.0)
private let mrMuted = rgba(96.0, 108.0, 122.0)
private let mrGreen = rgba(28.0, 232.0, 118.0)
private let mrYellow = rgba(255.0, 210.0, 36.0)
private let mrOrange = rgba(255.0, 84.0, 28.0)
private let mrRed = rgba(255.0, 52.0, 42.0)
private let mrBlue = rgba(56.0, 182.0, 255.0)
private let mrAmber = rgba(255.0, 178.0, 30.0)
private let mrDimBlue = rgba(24.0, 36.0, 54.0)
private let mrDimSeg = rgba(32.0, 38.0, 46.0, 0.88)

private let mrPalette = DashThemePalette(
    isDark: true,
    bgPrimary: rgba(7.0, 8.0, 10.0),
    surfaceFill: rgba(12.0, 14.0, 18.0),
    surfaceStroke: rgba(58.0, 68.0, 80.0, 0.72),
    trackFill: rgba(30.0, 36.0, 44.0),
    textPrimary: rgba(246.0, 248.0, 252.0),
    textSecondary: rgba(176.0, 186.0, 198.0),
    textMuted: rgba(126.0, 138.0, 152.0),
    accentPrimary: rgba(255.0, 84.0, 28.0),
    accentSecondary: rgba(255.0, 178.0, 30.0),
    accentWarn: rgba(255.0, 210.0, 36.0),
    accentDanger: rgba(255.0, 52.0, 42.0),
    accentRegen: rgba(28.0, 232.0, 118.0)
)

// MARK: - Color & Helpers

private func mrPowerColor(_ watts: Double) -> DashColor {
    if watts < -40.0 {
        return mrGreen
    }
    let kw = dMax(0.0, watts / 1000.0)
    if kw <= 2.2 {
        return mrWhite
    }
    if kw <= 3.8 {
        return mixColor(mrYellow, mrAmber, dClamp((kw - 2.2) / 1.6, 0.0, 1.0))
    }
    if kw <= 5.4 {
        return mixColor(mrAmber, mrOrange, dClamp((kw - 3.8) / 1.6, 0.0, 1.0))
    }
    return mixColor(mrOrange, mrRed, dClamp((kw - 5.4) / 1.8, 0.0, 1.0))
}

private func mrGColor(_ gVal: Double) -> DashColor {
    if gVal < -0.04 {
        return mrGreen
    }
    let ag = dClamp(gVal, 0.0, 1.0)
    if ag <= 0.35 {
        return mrWhite
    }
    if ag <= 0.65 {
        return mrYellow
    }
    return mrOrange
}

private func mrSourceLabel(s: TelemetrySnapshot) -> String {
    if s.telemetrySource == TelemetrySource.externalController && s.batterySourceKind == BatterySourceKind.smartBMS {
        return "CTRL·BMS"
    }
    if s.telemetrySource == TelemetrySource.externalController {
        return "CTRL LIVE"
    }
    if s.batterySourceKind == BatterySourceKind.smartBMS {
        return "BMS LIVE"
    }
    return sourceIndicator(s: s, darkStyle: true).label
}

private func mrNitroPrimary(_ scheme: NitroColorScheme, _ phase: Double) -> DashColor {
    if scheme.isPrism {
        return nitroPrismColor(hueTurn: dRem(phase * 0.32, 1.0), sat: 0.92, bri: 1.0)
    }
    return scheme.speedGlow
}

private func mrNitroSecondary(_ scheme: NitroColorScheme, _ phase: Double) -> DashColor {
    if scheme.isPrism {
        return nitroPrismColor(hueTurn: dRem(phase * 0.32 + 0.16, 1.0), sat: 0.88, bri: 1.0)
    }
    return scheme.strobeBloomDark
}

private func mrEstSagVolts(_ currentAmps: Double, _ nomVolts: Int) -> Double {
    // Estimated resistive voltage sag ΔV = -I * R_pack (scaled gently for 48V/60V/72V nominal packs)
    let rScale = toDouble(nomVolts) / 72.0
    let rEff = mrEstPackOhm * dClamp(rScale, 0.65, 1.40)
    return -(currentAmps * rEff)
}

// MARK: - Main Entry

public func drawMotecRallyTheme(
    canvas: DashCanvas,
    powerFX: PowerFXState,
    reactiveFX: ReactiveThemeState,
    s: TelemetrySnapshot
) {
    let ctx = beginReactiveThemeFrame(
        themeKey: "motec_rally",
        canvas: canvas,
        state: reactiveFX,
        powerFX: powerFX,
        s: s
    )
    let stage = resolveResponsiveStage(ctx: ctx, policy: UpperLayoutPolicy.expandHeroWhenNoNav)
    let m = ctx.metrics
    let sp = ctx.screen
    let work = stage.workRect

    // Read-only host-smoothed telemetry channels
    let hasPower = ctx.signals.hasPower
    let rawWatts = s.vehiclePowerWatts ?? ctx.fx.lastValidPowerWatts
    let activeWatts = hasPower ? rawWatts : 0.0
    let smoothWatts = hasPower
        ? ctx.fx.powerDialWattsSmooth + (activeWatts - ctx.fx.powerDialWattsSmooth) * 0.42
        : 0.0
    let rawG = dClamp(s.longitudinalG, -1.2, 1.2)
    let smoothG = dClamp(ctx.fx.powerDialGSmooth + (rawG - ctx.fx.powerDialGSmooth) * 0.36, -1.2, 1.2)
    let peakWatts = dMax(s.peakPowerWatts, powerFX.holdWatts)

    var hasCurrent = false
    var currentAmps = 0.0
    if hasPower {
        if let v = ctx.battery.voltageVolts {
            if v >= 10.0 {
                hasCurrent = true
                currentAmps = smoothWatts / v
            }
        }
    }

    let powerCol = hasPower ? mrPowerColor(smoothWatts) : mrGColor(smoothG)
    let nitroMix = dClamp(ctx.fx.nitroMix, 0.0, 1.0)
    let nitroScheme = resolveNitroColorScheme(colorId: s.nitro.colorId)
    let nitroPrimary = mrNitroPrimary(nitroScheme, ctx.fx.ambientPhase)
    let nitroSecondary = mrNitroSecondary(nitroScheme, ctx.fx.ambientPhase)
    let navEase = smoothstep(stage.navMixEase)

    // 1. Matte Carbon-Black Backdrop (supports custom wallpaper)
    let usedWallpaper = drawThemeBackdrop(canvas: canvas, ctx: ctx, fallbackOuterColor: mrBg)
    if !usedWallpaper {
        canvas.fillLinearGradient(
            rect: DashRect(x: 0.0, y: 0.0, width: sp.width, height: sp.height),
            x1: sp.width * 0.5, y1: 0.0, x2: sp.width * 0.5, y2: sp.height,
            colors: [rgba(10.0, 11.0, 14.0), rgba(6.0, 7.0, 9.0), rgba(8.0, 9.0, 12.0)],
            locations: [0.0, 0.55, 1.0]
        )
    }

    // Subtle under-text nitro edge plasma
    if nitroMix > 0.01 {
        let ew = sp.width * 0.18
        let gCols: [DashColor] = [withAlpha(nitroPrimary, 0.36 * nitroMix), withAlpha(nitroSecondary, 0.14 * nitroMix), withAlpha(nitroPrimary, 0.0)]
        let gLocs: [Double] = [0.0, 0.42, 1.0]
        canvas.fillLinearGradient(
            rect: DashRect(x: 0.0, y: 0.0, width: ew, height: sp.height),
            x1: 0.0, y1: sp.height * 0.5, x2: ew, y2: sp.height * 0.5,
            colors: gCols, locations: gLocs
        )
        canvas.fillLinearGradient(
            rect: DashRect(x: sp.width - ew, y: 0.0, width: ew, height: sp.height),
            x1: sp.width, y1: sp.height * 0.5, x2: sp.width - ew, y2: sp.height * 0.5,
            colors: gCols, locations: gLocs
        )
    }

    // 2. Clip all readable UI strictly inside work area / outside keepouts
    canvas.save()
    canvas.clipOutKeepouts()

    let padX = dClamp(work.width * 0.012, mWx(m, 8.0), mWx(m, 18.0))
    let lineW = mLine(m, 1.6)
    let gap = dClamp(work.height * 0.010, mHy(m, 4.0), mHy(m, 8.0))

    // Vertical band ratios tuned for ZEEHO 6.2" (1024x480 / 848x432), AE3 (1600x770), and clean_full (1024x600)
    let ledBandH = dClamp(work.height * 0.165, mHy(m, 62.0), mHy(m, 118.0))
    let footerH = dClamp(work.height * 0.105, mHy(m, 38.0), mHy(m, 66.0))
    let hasTPMS = hasPriorityTirePressure(ctx)
    let tpmsH = hasTPMS ? mHy(m, 25.0) : 0.0

    let ledRect = DashRect(x: work.minX, y: work.minY, width: work.width, height: ledBandH)
    let deckTopY = ledRect.maxY + mHy(m, 2.0)
    let deckBotY = work.maxY - footerH - tpmsH - mHy(m, 2.0)
    let deckH = dMax(120.0, deckBotY - deckTopY)
    let deckRect = DashRect(x: work.minX + padX, y: deckTopY, width: work.width - padX * 2.0, height: deckH)

    // 3. Top 14-Lamp Shift / Load LED Bar
    drawMotecLedStrip(
        canvas: canvas,
        rect: ledRect,
        m: m,
        hasPower: hasPower,
        smoothWatts: smoothWatts,
        smoothG: smoothG,
        nitroMix: nitroMix,
        nitroPrimary: nitroPrimary,
        phase: ctx.fx.ambientPhase
    )

    // 4. Outer Crisp Deck Border (pure thin line, not a rounded web card)
    let deckFrame = DashPath()
    deckFrame.addRect(deckRect)
    canvas.strokePath(path: deckFrame, color: mrBorder, lineWidth: lineW, cap: DashLineCap.butt, join: DashLineJoin.miter)

    // Horizontal column widths
    let leftStripW = deckRect.width * 0.125
    let speedColW = dLerp(deckRect.width * 0.355, deckRect.width * 0.255, navEase)
    let navColW = deckRect.width * 0.295 * navEase
    let rightMatrixW = deckRect.width - dLerp(leftStripW, navColW, navEase) - speedColW

    let col1X = deckRect.minX
    let col2X = col1X + dLerp(leftStripW, navColW, navEase)
    let col3X = col2X + speedColW
    let midMatrixX = col3X + rightMatrixW * 0.50
    let midMatrixY = deckRect.minY + deckRect.height * 0.50

    // Cell rects with subtle internal seam gap matching MoTeC hardware panels
    let stripRect = DashRect(x: col1X + lineW, y: deckRect.minY + lineW, width: dMax(40.0, leftStripW - lineW * 2.0), height: deckH - lineW * 2.0)
    let speedRect = DashRect(x: col2X, y: deckRect.minY + lineW, width: dMax(80.0, speedColW), height: deckH - lineW * 2.0)
    let cellTL = DashRect(x: col3X + gap, y: deckRect.minY + gap, width: dMax(60.0, rightMatrixW * 0.50 - gap * 1.5), height: dMax(40.0, deckH * 0.50 - gap * 1.5))
    let cellTR = DashRect(x: midMatrixX + gap * 0.5, y: deckRect.minY + gap, width: dMax(60.0, rightMatrixW * 0.50 - gap * 1.5), height: dMax(40.0, deckH * 0.50 - gap * 1.5))
    let cellBL = DashRect(x: col3X + gap, y: midMatrixY + gap * 0.5, width: dMax(60.0, rightMatrixW * 0.50 - gap * 1.5), height: dMax(40.0, deckH * 0.50 - gap * 1.5))
    let cellBR = DashRect(x: midMatrixX + gap * 0.5, y: midMatrixY + gap * 0.5, width: dMax(60.0, rightMatrixW * 0.50 - gap * 1.5), height: dMax(40.0, deckH * 0.50 - gap * 1.5))

    // Subtle recessed flat dark fills for MoTeC panels
    let bgTint = usedWallpaper ? rgba(8.0, 10.0, 14.0, 0.72) : mrCellBg
    canvas.fillRect(rect: speedRect, color: bgTint)
    canvas.fillRect(rect: cellTL, color: bgTint)
    canvas.fillRect(rect: cellTR, color: bgTint)
    canvas.fillRect(rect: cellBL, color: bgTint)
    canvas.fillRect(rect: cellBR, color: bgTint)

    // Crisp hairline panel dividers
    canvas.drawLine(x1: col2X, y1: deckRect.minY, x2: col2X, y2: deckRect.maxY, color: mrDivider, width: lineW, cap: DashLineCap.butt)
    canvas.drawLine(x1: col3X, y1: deckRect.minY, x2: col3X, y2: deckRect.maxY, color: mrDivider, width: lineW, cap: DashLineCap.butt)
    canvas.drawLine(x1: col3X, y1: midMatrixY, x2: deckRect.maxX, y2: midMatrixY, color: mrDivider, width: lineW, cap: DashLineCap.butt)
    canvas.drawLine(x1: midMatrixX, y1: deckRect.minY, x2: midMatrixX, y2: deckRect.maxY, color: mrDivider, width: lineW, cap: DashLineCap.butt)

    // 5. Left Strip OR Hot-Pluggable Amap Navigation Viewport
    if navEase < 0.98 {
        drawMotecLeftStrip(
            canvas: canvas,
            rect: stripRect,
            m: m,
            s: s,
            hasPower: hasPower,
            smoothWatts: smoothWatts,
            smoothG: smoothG,
            peakWatts: peakWatts,
            gPeak: ctx.fx.gPeak,
            alpha: 1.0 - navEase
        )
    }
    if navEase > 0.02 {
        let navRect = DashRect(x: col1X + gap, y: deckRect.minY + gap, width: dMax(80.0, navColW - gap * 2.0), height: dMax(80.0, deckH - gap * 2.0))
        let navPlacement = SlotPlacement(rect: navRect, alpha: navEase, scale: 1.0)
        drawNavViewportWidget(
            canvas: canvas,
            slot: navPlacement,
            slideOffsetX: stage.navSlideOffsetX,
            ctx: ctx,
            pal: mrPalette,
            frameStyle: NavFrameStyle.seamlessVignette
        )
    }

    // 6. Center-Left Hero Speed Cell
    drawMotecSpeedCell(
        canvas: canvas,
        rect: speedRect,
        m: m,
        s: s,
        nitroMix: nitroMix,
        nitroPrimary: nitroPrimary
    )

    // 7. Right 2x2 MoTeC Data Matrix
    // 7A. Top-Left: POWER (W) or LONG-G (G)
    drawMotecPowerCell(
        canvas: canvas,
        rect: cellTL,
        m: m,
        hasPower: hasPower,
        smoothWatts: smoothWatts,
        smoothG: smoothG,
        color: powerCol
    )

    // 7B. Top-Right: CURRENT (A, signed during regen) or PEAK
    drawMotecCurrentCell(
        canvas: canvas,
        rect: cellTR,
        m: m,
        hasPower: hasPower,
        hasCurrent: hasCurrent,
        currentAmps: currentAmps,
        peakWatts: peakWatts,
        s: s
    )

    // 7C. Bottom-Left: VOLTAGE (V) + Estimated Load Sag Badge (EST ΔV)
    drawMotecVoltageCell(
        canvas: canvas,
        rect: cellBL,
        m: m,
        ctx: ctx,
        hasPower: hasPower,
        hasCurrent: hasCurrent,
        currentAmps: currentAmps
    )

    // 7D. Bottom-Right: SOC (%) or GPS MAX fallback (never leaks phone battery!)
    drawMotecSocCell(
        canvas: canvas,
        rect: cellBR,
        m: m,
        ctx: ctx,
        s: s
    )

    // 8. Priority Frameless TPMS Strip (0px when absent)
    if hasTPMS {
        let tpW = dMin(deckRect.width, mWx(m, 460.0))
        let tpRect = DashRect(
            x: deckRect.midX - tpW * 0.5,
            y: deckBotY + mHy(m, 2.0),
            width: tpW,
            height: mHy(m, 23.0)
        )
        drawTirePressureWidget(canvas: canvas, rect: tpRect, ctx: ctx, pal: mrPalette, showFrame: false)
    }

    // 9. Bottom Thin Race Telemetry Footer
    let footTopY = work.maxY - footerH
    canvas.drawLine(x1: work.minX, y1: footTopY, x2: work.maxX, y2: footTopY, color: mrBorder, width: lineW, cap: DashLineCap.butt)
    drawMotecFooter(
        canvas: canvas,
        rect: DashRect(x: work.minX + padX, y: footTopY, width: work.width - padX * 2.0, height: footerH),
        m: m,
        s: s,
        hasPower: hasPower,
        peakWatts: peakWatts,
        lineW: lineW
    )

    canvas.restore()
}

// MARK: - Top 14-Lamp Shift / Load LED Bar

private func drawMotecLedStrip(
    canvas: DashCanvas,
    rect: DashRect,
    m: DashScaleMetrics,
    hasPower: Bool,
    smoothWatts: Double,
    smoothG: Double,
    nitroMix: Double,
    nitroPrimary: DashColor,
    phase: Double
) {
    let lampCount = 14
    let padX = dClamp(rect.width * 0.048, mWx(m, 22.0), mWx(m, 64.0))
    let spanW = dMax(160.0, rect.width - padX * 2.0)
    let spacing = spanW / toDouble(lampCount - 1)
    let lampR = dClamp(dMin(rect.height * 0.24, spacing * 0.26), mPx(m, 8.0), mPx(m, 24.0))
    let lampCy = rect.minY + rect.height * 0.44
    let tickY0 = lampCy + lampR + mHy(m, 6.0)
    let tickY1 = rect.maxY - mHy(m, 6.0)

    // Load fraction mapping: 0..6.0 kW fills 0..12 lamps; 6.0..7.2 kW triggers top 2 electric-blue peak lamps
    let frac: Double
    let isRegen: Bool
    if hasPower {
        isRegen = smoothWatts < -40.0
        frac = isRegen
            ? dClamp((-smoothWatts) / 1500.0, 0.0, 1.0)
            : dClamp(smoothWatts / 7200.0, 0.0, 1.0)
    } else {
        isRegen = smoothG < -0.04
        frac = dClamp(dAbs(smoothG) / 1.0, 0.0, 1.0)
    }

    let litCount: Int
    if isRegen {
        litCount = iClamp(ceilInt(frac * 5.0), 1, 5)
    } else if frac <= 0.015 {
        litCount = 0
    } else {
        litCount = iClamp(roundInt(frac * toDouble(lampCount)), 1, lampCount)
    }
    let blinkPulse = 0.65 + 0.35 * dSin(phase * 18.0)

    // Subtle dark bezel recessed strip behind lamps
    canvas.fillLinearGradient(
        rect: rect,
        x1: rect.midX, y1: rect.minY, x2: rect.midX, y2: rect.maxY,
        colors: [rgba(14.0, 16.0, 20.0, 0.92), rgba(7.0, 8.0, 10.0, 0.96)],
        locations: [0.0, 1.0]
    )

    for i in 0..<lampCount {
        let lx = rect.minX + padX + toDouble(i) * spacing
        let baseCol: DashColor
        let offCol: DashColor
        if i < 5 {
            baseCol = mrGreen
            offCol = rgba(14.0, 38.0, 24.0)
        } else if i < 9 {
            baseCol = mrYellow
            offCol = rgba(46.0, 38.0, 12.0)
        } else if i < 12 {
            baseCol = mrOrange
            offCol = rgba(48.0, 20.0, 14.0)
        } else {
            baseCol = nitroMix > 0.08 ? nitroPrimary : mrBlue
            offCol = mrDimBlue
        }

        let isLit: Bool
        if nitroMix > 0.50 {
            isLit = true
        } else if isRegen {
            isLit = i < litCount
        } else {
            isLit = i < litCount
        }

        // Outer subtle lamp bezel ring
        canvas.fillCircle(cx: lx, cy: lampCy, radius: lampR * 1.18, color: rgba(24.0, 28.0, 34.0))

        if isLit {
            let activeCol = (nitroMix > 0.50 && i >= 12)
                ? lightenColor(nitroPrimary, 0.25)
                : ((i >= 12 && !isRegen) ? mixColor(baseCol, mrWhite, 0.25 * blinkPulse) : baseCol)
            // Tight phosphor bloom
            canvas.drawRadialGlow(
                cx: lx, cy: lampCy, radius: lampR * 2.15,
                innerColor: withAlpha(activeCol, 0.48),
                outerColor: withAlpha(activeCol, 0.0)
            )
            // Bright LED core
            canvas.fillCircle(cx: lx, cy: lampCy, radius: lampR, color: activeCol)
            // Hot inner center lens highlight
            canvas.fillCircle(cx: lx, cy: lampCy - lampR * 0.16, radius: lampR * 0.48, color: withAlpha(lightenColor(activeCol, 0.72), 0.78))
        } else {
            canvas.fillCircle(cx: lx, cy: lampCy, radius: lampR, color: offCol)
            canvas.fillCircle(cx: lx, cy: lampCy - lampR * 0.20, radius: lampR * 0.36, color: rgba(255.0, 255.0, 255.0, 0.06))
        }

        // Short tick mark underneath each lamp
        if tickY1 > tickY0 + 2.0 {
            let tickCol = isLit ? withAlpha(baseCol, 0.65) : rgba(58.0, 66.0, 76.0, 0.75)
            canvas.drawLine(x1: lx, y1: tickY0, x2: lx, y2: tickY1, color: tickCol, width: mLine(m, 1.5), cap: DashLineCap.butt)
        }
    }
}

// MARK: - Left Vertical Load Bar Strip

private func drawMotecLeftStrip(
    canvas: DashCanvas,
    rect: DashRect,
    m: DashScaleMetrics,
    s: TelemetrySnapshot,
    hasPower: Bool,
    smoothWatts: Double,
    smoothG: Double,
    peakWatts: Double,
    gPeak: Double,
    alpha: Double
) {
    let cx = rect.midX
    let padTop = mHy(m, 14.0)
    let padBot = mHy(m, 14.0)

    // 1. Source indicator (CTRL·BMS)
    let srcInfo = sourceIndicator(s: s, darkStyle: true)
    let srcLabel = mrSourceLabel(s: s)
    let dotR = mPx(m, 4.5)
    let lblPt = dClamp(rect.width * 0.118, mSp(m, 10.5), mSp(m, 15.0))
    let srcY = rect.minY + padTop + lblPt * 0.40
    canvas.fillCircle(cx: rect.minX + mWx(m, 8.0) + dotR, cy: srcY, radius: dotR, color: withAlpha(srcInfo.color, 0.96 * alpha))
    canvas.drawText(
        text: srcLabel,
        x: rect.minX + mWx(m, 13.0) + dotR * 2.0,
        y: srcY,
        size: lblPt,
        weight: DashFontWeight.heavy,
        color: withAlpha(mrWhite, 0.94 * alpha),
        align: DashTextAlign.left,
        kern: 0.2
    )

    // 2. Top & Bottom Scale Labels (+7.2 / -1.5 OR +1.0 / -1.0)
    let rangePt = dClamp(rect.width * 0.135, mSp(m, 11.0), mSp(m, 16.0))
    let avgPt = dClamp(rect.width * 0.13, mSp(m, 11.0), mSp(m, 15.0))
    let avgValPt = dClamp(rect.width * 0.17, mSp(m, 14.0), mSp(m, 22.0))
    let avgY = rect.maxY - padBot - avgValPt * 0.36
    let topLblY = srcY + lblPt * 1.45 + rangePt * 0.55
    let botLblY = avgY - avgValPt * 0.95 - rangePt * 0.65

    canvas.drawText(
        text: hasPower ? "+7.2" : "+1.0G",
        x: cx,
        y: topLblY,
        size: rangePt,
        weight: DashFontWeight.heavy,
        color: withAlpha(mrOrange, 0.96 * alpha),
        align: DashTextAlign.center,
        monoDigits: true
    )
    canvas.drawText(
        text: hasPower ? "-1.5" : "-1.0G",
        x: cx,
        y: botLblY,
        size: rangePt,
        weight: DashFontWeight.heavy,
        color: withAlpha(mrGreen, 0.96 * alpha),
        align: DashTextAlign.center,
        monoDigits: true
    )

    // 3. Vertical 22-Segment Stacked Load Bar
    let barTop = topLblY + rangePt * 0.85
    let barBot = botLblY - rangePt * 0.85
    let barH = dMax(56.0, barBot - barTop)
    let barW = dClamp(rect.width * 0.42, mWx(m, 26.0), mWx(m, 60.0))
    let barX = cx - barW * 0.5
    let segs = 22
    let segGap = dMax(2.0, barH * 0.015)
    let segH = (barH - segGap * toDouble(segs - 1)) / toDouble(segs)
    let zeroIdx = 4 // bottom 4 segments = regen (-1.5..0), upper 18 = drive (0..7.2)

    let curKW = hasPower ? dClamp(smoothWatts / 1000.0, mrMinKW, mrMaxKW) : dClamp(smoothG * 7.2, -1.5, 7.2)
    let pkKW = hasPower ? dClamp(peakWatts / 1000.0, 0.0, mrMaxKW) : dClamp(gPeak * 7.2, 0.0, 7.2)

    for i in 0..<segs {
        let sy = barBot - toDouble(i + 1) * segH - toDouble(i) * segGap
        var isLit = false
        var isPeak = false
        var litCol = mrGreen
        if i < zeroIdx {
            let bLow = -1.5 + toDouble(i) * (1.5 / toDouble(zeroIdx))
            if curKW < -0.05 && bLow >= curKW - 0.15 {
                isLit = true
            }
            litCol = mrGreen
        } else {
            let k = i - zeroIdx
            let nPos = segs - zeroIdx
            let bLow = toDouble(k) * (7.2 / toDouble(nPos))
            let bHigh = toDouble(k + 1) * (7.2 / toDouble(nPos))
            if curKW > 0.05 && bLow <= curKW {
                isLit = true
            }
            if pkKW > 0.35 && pkKW >= bLow && pkKW < bHigh {
                isPeak = true
            }
            if bLow >= 5.5 {
                litCol = mrRed
            } else if bLow >= 4.2 {
                litCol = mrOrange
            } else if bLow >= 2.6 {
                litCol = mrYellow
            } else {
                litCol = mrGreen
            }
        }
        let col = isLit
            ? withAlpha(litCol, 0.94 * alpha)
            : (isPeak ? withAlpha(lightenColor(litCol, 0.25), 0.78 * alpha) : withAlpha(mrDimSeg, alpha))
        canvas.fillRect(rect: DashRect(x: barX, y: sy, width: barW, height: segH), color: col)
    }

    // Crisp zero reference horizontal line
    let zeroY = barBot - toDouble(zeroIdx) * (segH + segGap) + segGap * 0.5
    canvas.drawLine(x1: barX - mWx(m, 3.0), y1: zeroY, x2: barX + barW + mWx(m, 3.0), y2: zeroY, color: withAlpha(mrWhite, 0.52 * alpha), width: mLine(m, 1.5), cap: DashLineCap.butt)

    // 4. Bottom AVG readout
    canvas.drawText(
        text: "AVG",
        x: rect.minX + mWx(m, 12.0),
        y: avgY,
        size: avgPt,
        weight: DashFontWeight.bold,
        color: withAlpha(mrLabel, alpha),
        align: DashTextAlign.left
    )
    canvas.drawText(
        text: fmt1(s.avgSpeedKmh),
        x: rect.maxX - mWx(m, 12.0),
        y: avgY,
        size: avgValPt,
        weight: DashFontWeight.heavy,
        color: withAlpha(mrWhite, alpha),
        align: DashTextAlign.right,
        monoDigits: true
    )
}

// MARK: - Center-Left Hero Speed Cell

private func drawMotecSpeedCell(
    canvas: DashCanvas,
    rect: DashRect,
    m: DashScaleMetrics,
    s: TelemetrySnapshot,
    nitroMix: Double,
    nitroPrimary: DashColor
) {
    let lblPt = dClamp(rect.height * 0.056, mSp(m, 13.0), mSp(m, 22.0))
    canvas.drawText(
        text: "SPEED",
        x: rect.minX + mWx(m, 18.0),
        y: rect.minY + mHy(m, 22.0),
        size: lblPt,
        weight: DashFontWeight.bold,
        color: mrLabel,
        align: DashTextAlign.left,
        kern: 1.0
    )

    let speedStr = dashboardSpeedText(s)
    let isThree = strLen(speedStr) >= 3
    let maxH = rect.height * 0.62
    let maxW = rect.width * (isThree ? 0.88 : 0.78)
    let speedPt = dClamp(dMin(maxH, maxW / (isThree ? 1.58 : 1.08)), mSp(m, 76.0), mSp(m, 230.0))
    let unitPt = dClamp(rect.height * 0.088, mSp(m, 18.0), mSp(m, 34.0))
    let speedCy = rect.midY + rect.height * 0.015 - unitPt * 0.32
    let speedCol = nitroMix > 0.08 ? mixColor(mrWhite, lightenColor(nitroPrimary, 0.55), nitroMix * 0.65) : mrWhite
    let speedGlow: DashColor? = nitroMix > 0.08 ? withAlpha(nitroPrimary, 0.40 * nitroMix) : nil

    canvas.drawText(
        text: speedStr,
        x: rect.midX,
        y: speedCy,
        size: speedPt,
        weight: DashFontWeight.heavy,
        color: speedCol,
        align: DashTextAlign.center,
        monoDigits: true,
        glowColor: speedGlow
    )
    canvas.drawText(
        text: "KM/H",
        x: rect.midX,
        y: speedCy + speedPt * 0.46 + unitPt * 0.45,
        size: unitPt,
        weight: DashFontWeight.heavy,
        color: mrLabel,
        align: DashTextAlign.center,
        kern: 1.4
    )
}

// MARK: - Right 2x2 MoTeC Telemetry Cells

private func drawMotecPowerCell(
    canvas: DashCanvas,
    rect: DashRect,
    m: DashScaleMetrics,
    hasPower: Bool,
    smoothWatts: Double,
    smoothG: Double,
    color: DashColor
) {
    let lblPt = dClamp(rect.height * 0.115, mSp(m, 12.0), mSp(m, 20.0))
    let title = hasPower ? (smoothWatts < -40.0 ? "REGEN" : "POWER") : "LONG-G"
    canvas.drawText(
        text: title,
        x: rect.minX + mWx(m, 16.0),
        y: rect.minY + mHy(m, 20.0),
        size: lblPt,
        weight: DashFontWeight.bold,
        color: mrLabel,
        align: DashTextAlign.left,
        kern: 0.9
    )

    let numStr = hasPower ? "\(roundInt(smoothWatts))" : fmtSigned2(smoothG)
    let unitStr = hasPower ? "W" : "G"
    let unitPt = dClamp(rect.height * 0.22, mSp(m, 20.0), mSp(m, 40.0))
    let unitReserve = hasPower ? (unitPt * 0.96) : (unitPt * 0.90)
    let availW = dMax(60.0, rect.width - mWx(m, 30.0) - unitReserve)
    let numChars = toDouble(iMax(3, strLen(numStr)))
    let numPt = dClamp(dMin(rect.height * 0.44, availW / (numChars * 0.56)), mSp(m, 30.0), mSp(m, 82.0))
    let numCy = rect.midY + rect.height * 0.10

    canvas.drawText(
        text: unitStr,
        x: rect.maxX - mWx(m, 14.0),
        y: numCy + numPt * 0.11,
        size: unitPt,
        weight: DashFontWeight.heavy,
        color: color,
        align: DashTextAlign.right
    )
    canvas.drawText(
        text: numStr,
        x: rect.maxX - mWx(m, 16.0) - unitReserve,
        y: numCy,
        size: numPt,
        weight: DashFontWeight.heavy,
        color: color,
        align: DashTextAlign.right,
        monoDigits: true
    )
}

private func drawMotecCurrentCell(
    canvas: DashCanvas,
    rect: DashRect,
    m: DashScaleMetrics,
    hasPower: Bool,
    hasCurrent: Bool,
    currentAmps: Double,
    peakWatts: Double,
    s: TelemetrySnapshot
) {
    let lblPt = dClamp(rect.height * 0.115, mSp(m, 12.0), mSp(m, 20.0))
    let title: String
    let numStr: String
    let unitStr: String
    let valCol: DashColor

    if hasCurrent {
        title = "CURRENT"
        numStr = fmt1(currentAmps)
        unitStr = "A"
        valCol = currentAmps < -0.5 ? mrGreen : mrWhite
    } else if hasPower {
        title = "PEAK"
        numStr = "\(roundInt(peakWatts))"
        unitStr = "W"
        valCol = mrAmber
    } else {
        title = "MAX SPD"
        numStr = "\(roundInt(s.maxSpeedKmh))"
        unitStr = "km/h"
        valCol = mrWhite
    }

    canvas.drawText(
        text: title,
        x: rect.minX + mWx(m, 16.0),
        y: rect.minY + mHy(m, 20.0),
        size: lblPt,
        weight: DashFontWeight.bold,
        color: mrLabel,
        align: DashTextAlign.left,
        kern: 0.9
    )

    let unitPt = dClamp(rect.height * (strLen(unitStr) > 1 ? 0.13 : 0.22), mSp(m, 14.0), mSp(m, 40.0))
    let unitReserve = unitPt * (strLen(unitStr) > 1 ? 2.55 : 0.96)
    let availW = dMax(60.0, rect.width - mWx(m, 30.0) - unitReserve)
    let numChars = toDouble(iMax(3, strLen(numStr)))
    let numPt = dClamp(dMin(rect.height * 0.44, availW / (numChars * 0.56)), mSp(m, 30.0), mSp(m, 82.0))
    let numCy = rect.midY + rect.height * 0.10

    canvas.drawText(
        text: unitStr,
        x: rect.maxX - mWx(m, 14.0),
        y: numCy + numPt * 0.11,
        size: unitPt,
        weight: DashFontWeight.heavy,
        color: mrWhite,
        align: DashTextAlign.right
    )
    canvas.drawText(
        text: numStr,
        x: rect.maxX - mWx(m, 16.0) - unitReserve,
        y: numCy,
        size: numPt,
        weight: DashFontWeight.heavy,
        color: valCol,
        align: DashTextAlign.right,
        monoDigits: true
    )
}

private func drawMotecVoltageCell(
    canvas: DashCanvas,
    rect: DashRect,
    m: DashScaleMetrics,
    ctx: DashThemeContext,
    hasPower: Bool,
    hasCurrent: Bool,
    currentAmps: Double
) {
    let lblPt = dClamp(rect.height * 0.115, mSp(m, 12.0), mSp(m, 20.0))
    canvas.drawText(
        text: "VOLTAGE",
        x: rect.minX + mWx(m, 16.0),
        y: rect.minY + mHy(m, 20.0),
        size: lblPt,
        weight: DashFontWeight.bold,
        color: mrLabel,
        align: DashTextAlign.left,
        kern: 0.9
    )

    if let v = ctx.battery.voltageVolts {
        // Honest load-estimated ΔV sag badge (uses I = P/U * typical pack resistance, labeled EST/Δ)
        if hasPower && hasCurrent && dAbs(currentAmps) >= 2.0 {
            let nom = ctx.s.batteryNominalVoltage ?? 72
            let estSag = mrEstSagVolts(currentAmps, nom)
            let isRegenRise = estSag > 0.05
            let isTightCell = rect.width < mWx(m, 228.0)
            let sagText: String
            if isTightCell {
                sagText = isRegenRise ? "Δ+\(fmt1(estSag))V" : "Δ\(fmt1(estSag))V"
            } else {
                sagText = isRegenRise ? "EST +\(fmt1(estSag))V" : "EST \(fmt1(estSag))V"
            }
            let sagCol = isRegenRise ? mrGreen : (dAbs(estSag) >= 3.0 ? mrRed : mrAmber)
            let badgePt = dClamp(rect.height * (isTightCell ? 0.088 : 0.095), mSp(m, 10.0), mSp(m, 15.5))
            let badgeW = dClamp(toDouble(strLen(sagText)) * badgePt * 0.62 + mWx(m, 12.0), mWx(m, 64.0), dMax(64.0, rect.width - mWx(m, 96.0)))
            let badgeH = badgePt * 1.62
            let bx = rect.maxX - mWx(m, 12.0) - badgeW
            let by = rect.minY + mHy(m, 12.0)
            let bp = DashPath()
            bp.addRoundedRect(DashRect(x: bx, y: by, width: badgeW, height: badgeH), badgeH * 0.45)
            canvas.fillPath(path: bp, color: withAlpha(sagCol, 0.14))
            canvas.strokePath(path: bp, color: withAlpha(sagCol, 0.85), lineWidth: mLine(m, 1.4), cap: DashLineCap.butt, join: DashLineJoin.miter)
            canvas.drawText(
                text: sagText,
                x: bx + badgeW * 0.5,
                y: by + badgeH * 0.52,
                size: badgePt,
                weight: DashFontWeight.heavy,
                color: sagCol,
                align: DashTextAlign.center,
                monoDigits: true
            )
        }

        let numStr = fmt1(v)
        let unitPt = dClamp(rect.height * 0.22, mSp(m, 20.0), mSp(m, 40.0))
        let unitReserve = unitPt * 0.88
        let availW = dMax(60.0, rect.width - mWx(m, 30.0) - unitReserve)
        let numPt = dClamp(dMin(rect.height * 0.44, availW / (toDouble(strLen(numStr)) * 0.56)), mSp(m, 30.0), mSp(m, 82.0))
        let numCy = rect.midY + rect.height * 0.10

        canvas.drawText(
            text: "V",
            x: rect.maxX - mWx(m, 14.0),
            y: numCy + numPt * 0.11,
            size: unitPt,
            weight: DashFontWeight.heavy,
            color: mrAmber,
            align: DashTextAlign.right
        )
        canvas.drawText(
            text: numStr,
            x: rect.maxX - mWx(m, 16.0) - unitReserve,
            y: numCy,
            size: numPt,
            weight: DashFontWeight.heavy,
            color: mrAmber,
            align: DashTextAlign.right,
            monoDigits: true
        )
    } else {
        // Graceful GPS/no-voltage fallback
        let numCy = rect.midY + rect.height * 0.10
        canvas.drawText(
            text: "--.-",
            x: rect.midX,
            y: numCy,
            size: dClamp(rect.height * 0.36, mSp(m, 26.0), mSp(m, 64.0)),
            weight: DashFontWeight.heavy,
            color: mrMuted,
            align: DashTextAlign.center,
            monoDigits: true
        )
    }
}

private func drawMotecSocCell(
    canvas: DashCanvas,
    rect: DashRect,
    m: DashScaleMetrics,
    ctx: DashThemeContext,
    s: TelemetrySnapshot
) {
    let lblPt = dClamp(rect.height * 0.115, mSp(m, 12.0), mSp(m, 20.0))
    if let pct = ctx.battery.percent {
        let socCol = pct <= 15 ? mrRed : (pct <= 30 ? mrAmber : mrGreen)
        canvas.drawText(
            text: "SOC",
            x: rect.minX + mWx(m, 16.0),
            y: rect.minY + mHy(m, 20.0),
            size: lblPt,
            weight: DashFontWeight.bold,
            color: mrLabel,
            align: DashTextAlign.left,
            kern: 0.9
        )
        let numStr = "\(pct)"
        let unitPt = dClamp(rect.height * 0.22, mSp(m, 20.0), mSp(m, 40.0))
        let unitReserve = unitPt * 1.02
        let availW = dMax(56.0, rect.width - mWx(m, 30.0) - unitReserve)
        let numPt = dClamp(dMin(rect.height * 0.44, availW / (toDouble(iMax(2, strLen(numStr))) * 0.58)), mSp(m, 30.0), mSp(m, 82.0))
        let numCy = rect.midY + rect.height * 0.10

        canvas.drawText(
            text: "%",
            x: rect.maxX - mWx(m, 14.0),
            y: numCy + numPt * 0.10,
            size: unitPt,
            weight: DashFontWeight.heavy,
            color: socCol,
            align: DashTextAlign.right
        )
        canvas.drawText(
            text: numStr,
            x: rect.maxX - mWx(m, 16.0) - unitReserve,
            y: numCy,
            size: numPt,
            weight: DashFontWeight.heavy,
            color: socCol,
            align: DashTextAlign.right,
            monoDigits: true
        )
    } else if let rng = s.vehicleRangeKm {
        canvas.drawText(
            text: "RANGE",
            x: rect.minX + mWx(m, 16.0),
            y: rect.minY + mHy(m, 20.0),
            size: lblPt,
            weight: DashFontWeight.bold,
            color: mrLabel,
            align: DashTextAlign.left,
            kern: 0.9
        )
        let numCy = rect.midY + rect.height * 0.10
        canvas.drawText(
            text: "\(fmt0(rng))",
            x: rect.maxX - mWx(m, 52.0),
            y: numCy,
            size: dClamp(rect.height * 0.38, mSp(m, 26.0), mSp(m, 68.0)),
            weight: DashFontWeight.heavy,
            color: mrGreen,
            align: DashTextAlign.right,
            monoDigits: true
        )
        canvas.drawText(
            text: "km",
            x: rect.maxX - mWx(m, 14.0),
            y: numCy + 8.0,
            size: dClamp(rect.height * 0.15, mSp(m, 14.0), mSp(m, 26.0)),
            weight: DashFontWeight.bold,
            color: mrLabel,
            align: DashTextAlign.right
        )
    } else {
        // Pure GPS fallback: show AVG speed instead of leaking phone battery!
        canvas.drawText(
            text: "AVG SPD",
            x: rect.minX + mWx(m, 16.0),
            y: rect.minY + mHy(m, 20.0),
            size: lblPt,
            weight: DashFontWeight.bold,
            color: mrLabel,
            align: DashTextAlign.left,
            kern: 0.9
        )
        let numCy = rect.midY + rect.height * 0.10
        canvas.drawText(
            text: fmt1(s.avgSpeedKmh),
            x: rect.midX,
            y: numCy,
            size: dClamp(rect.height * 0.36, mSp(m, 26.0), mSp(m, 62.0)),
            weight: DashFontWeight.heavy,
            color: mrWhite,
            align: DashTextAlign.center,
            monoDigits: true
        )
    }
}

// MARK: - Bottom Thin Race Telemetry Footer

private func drawMotecFooter(
    canvas: DashCanvas,
    rect: DashRect,
    m: DashScaleMetrics,
    s: TelemetrySnapshot,
    hasPower: Bool,
    peakWatts: Double,
    lineW: Double
) {
    let segW = rect.width * 0.25
    let cy = rect.midY + mHy(m, 1.0)
    let lblPt = dClamp(rect.height * 0.30, mSp(m, 11.5), mSp(m, 18.0))
    let valPt = dClamp(rect.height * 0.42, mSp(m, 15.0), mSp(m, 26.0))

    // 3 thin vertical separator ticks
    let sepPad = rect.height * 0.24
    for k in 1..<4 {
        let sx = rect.minX + segW * toDouble(k)
        canvas.drawLine(x1: sx, y1: rect.minY + sepPad, x2: sx, y2: rect.maxY - sepPad, color: mrDivider, width: lineW, cap: DashLineCap.butt)
    }

    // Slot 0: TRIP
    let x0 = rect.minX + segW * 0.50
    canvas.drawText(text: "TRIP", x: x0 - mWx(m, 44.0), y: cy, size: lblPt, weight: DashFontWeight.bold, color: mrLabel, align: DashTextAlign.right)
    canvas.drawText(text: "\(fmt1(s.displayedTripDistanceKm)) km", x: x0 - mWx(m, 34.0), y: cy, size: valPt, weight: DashFontWeight.heavy, color: mrWhite, align: DashTextAlign.left, monoDigits: true)

    // Slot 1: TIME
    let x1 = rect.minX + segW * 1.50
    canvas.drawText(text: "TIME", x: x1 - mWx(m, 24.0), y: cy, size: lblPt, weight: DashFontWeight.bold, color: mrLabel, align: DashTextAlign.right)
    canvas.drawText(text: snapshotClockText(s), x: x1 - mWx(m, 14.0), y: cy, size: valPt, weight: DashFontWeight.heavy, color: mrWhite, align: DashTextAlign.left, monoDigits: true)

    // Slot 2: PK (or AVG when GPS-only)
    let x2 = rect.minX + segW * 2.50
    if hasPower {
        canvas.drawText(text: "PK", x: x2 - mWx(m, 36.0), y: cy, size: lblPt, weight: DashFontWeight.bold, color: mrLabel, align: DashTextAlign.right)
        canvas.drawText(text: "\(roundInt(peakWatts))W", x: x2 - mWx(m, 26.0), y: cy, size: valPt, weight: DashFontWeight.heavy, color: mrWhite, align: DashTextAlign.left, monoDigits: true)
    } else {
        canvas.drawText(text: "AVG", x: x2 - mWx(m, 32.0), y: cy, size: lblPt, weight: DashFontWeight.bold, color: mrLabel, align: DashTextAlign.right)
        canvas.drawText(text: fmt1(s.avgSpeedKmh), x: x2 - mWx(m, 22.0), y: cy, size: valPt, weight: DashFontWeight.heavy, color: mrWhite, align: DashTextAlign.left, monoDigits: true)
    }

    // Slot 3: MAX
    let x3 = rect.minX + segW * 3.50
    canvas.drawText(text: "MAX", x: x3 - mWx(m, 14.0), y: cy, size: lblPt, weight: DashFontWeight.bold, color: mrLabel, align: DashTextAlign.right)
    canvas.drawText(text: "\(roundInt(s.maxSpeedKmh))", x: x3 - mWx(m, 4.0), y: cy, size: valPt, weight: DashFontWeight.heavy, color: mrWhite, align: DashTextAlign.left, monoDigits: true)
}

// MARK: - Dedicated Nitro Entry (MoTeC Electric-Blue Shift-Light Overdrive)

public func drawMotecRallyNitro(
    canvas: DashCanvas,
    ctx: NitroEffectContext
) {
    let mix = dClamp(ctx.fx.activeMix, 0.0, 1.0)
    if mix <= 0.01 { return }

    let sp = ctx.screen
    let m = ctx.metrics
    let s = ctx.s
    let primary = mrNitroPrimary(ctx.scheme, ctx.fx.effectTime)
    let secondary = mrNitroSecondary(ctx.scheme, ctx.fx.effectTime)

    // 1. Brief Ignition Flash
    let flash = dClamp(ctx.fx.ignitionFlash, 0.0, 1.0)
    if flash > 0.02 {
        canvas.drawRadialGlow(
            cx: sp.width * 0.5, cy: sp.height * 0.5,
            radius: dMax(sp.width, sp.height) * 0.65,
            innerColor: withAlpha(lightenColor(primary, 0.58), 0.28 * flash),
            outerColor: withAlpha(primary, 0.0)
        )
    }

    // 2. Top Shift-Light Overdrive Glow Sweep
    let pulse = 0.62 + 0.38 * dSin(ctx.fx.effectTime * 18.0)
    let topH = sp.height * 0.16
    canvas.fillLinearGradient(
        rect: DashRect(x: 0.0, y: 0.0, width: sp.width, height: topH),
        x1: sp.width * 0.5, y1: 0.0, x2: sp.width * 0.5, y2: topH,
        colors: [withAlpha(primary, 0.40 * mix * pulse), withAlpha(secondary, 0.08 * mix), withAlpha(primary, 0.0)],
        locations: [0.0, 0.58, 1.0]
    )

    // 3. Sharp Racing Perimeter Frame
    let bw = mLine(m, 3.2)
    let fp = DashPath()
    fp.addRect(DashRect(x: bw * 0.5, y: bw * 0.5, width: sp.width - bw, height: sp.height - bw))
    canvas.strokePath(path: fp, color: withAlpha(primary, 0.62 * mix * pulse), lineWidth: bw, cap: DashLineCap.butt, join: DashLineJoin.miter)

    // 4. Bottom-Edge Segmented Nitro Tank Bar (slim 4px strip below footer text, zero overlap)
    if s.nitro.hasTank {
        canvas.save()
        canvas.clipOutKeepouts()
        let barW = dClamp(sp.width * 0.42, mWx(m, 220.0), mWx(m, 460.0))
        let barH = dMax(3.5, mHy(m, 4.0))
        let bx = sp.leftInset + (sp.width - sp.leftInset - sp.rightInset - barW) * 0.5
        let by = sp.height - sp.bottomInset - barH - mHy(m, 1.5)
        let tankFrac = dClamp(s.nitro.levelPercent / 100.0, 0.0, 1.0)
        let segs = 14
        let sg = mWx(m, 2.2)
        let sw = (barW - sg * toDouble(segs - 1)) / toDouble(segs)
        let litSegs = iClamp(roundInt(tankFrac * toDouble(segs)), 0, segs)
        for i in 0..<segs {
            let sx = bx + toDouble(i) * (sw + sg)
            let isLit = i < litSegs
            canvas.fillRect(
                rect: DashRect(x: sx, y: by, width: sw, height: barH),
                color: isLit ? withAlpha(lightenColor(primary, 0.30), 0.96 * mix) : withAlpha(rgba(34.0, 42.0, 52.0), 0.55 * mix)
            )
        }
        canvas.restore()
    }
}
