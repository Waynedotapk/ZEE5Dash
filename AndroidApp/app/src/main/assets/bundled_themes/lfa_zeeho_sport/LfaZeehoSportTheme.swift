// Copyright (c) 2026 RideSafe Wayne & ZEE5Dash Contributors
// Custom Lexus LFA Sliding-Bezel 3-Mode Theme v2.0 — ZEEHO AE5i (1024x480)
// Modes: 1 = ECO (Emerald-Mint) / 2 = STREET (Blazing Amber-Gold) / 3 = ZEEHO Sport (F-Sport Crimson)

import Foundation

// @ninebot-theme
// id: lfa_zeeho_sport
// name: LFA 机械滑环 · ZEEHO Sport
// shortTag: ZEEHO Sport
// subtitle: Eco 翡翠青 / Street 炽琥珀 / ZEEHO Sport 血焰红 · 全屏大开大合切换特效
// author: RideSafe Wayne & ZEE5Dash
// appearance: dark
// brands: all
// screens: all
// tags: mechanical, racing, gear
// entry: drawLfaZeehoSportTheme
// nitroEntry: drawLfaZeehoSportNitro
// nitroOpaqueTakeover: false
// reactive: true
// navigation: true
// mapBackdrop: true
// continuousDynamic: false
// usesGear: true
// customWallpaper: true

// MARK: - Constants & Base Palette

private let lzsDegToRad: Double = 0.017453292519943295
private let lzsZeroDeg: Double = 180.0
private let lzsRegenMinDeg: Double = 135.0
private let lzsMaxMainDeg: Double = 375.0
private let lzsMaxOutDeg: Double = 405.0
private let lzsRegenMinKW: Double = -1.5
private let lzsMaxMainKW: Double = 6.0
private let lzsMaxOutKW: Double = 7.2

private let lzsPalette = DashThemePalette(
    isDark: true,
    bgPrimary: rgba(6.0, 8.0, 12.0),
    surfaceFill: rgba(14.0, 18.0, 26.0),
    surfaceStroke: rgba(148.0, 184.0, 218.0, 0.30),
    trackFill: rgba(34.0, 42.0, 56.0),
    textPrimary: rgba(248.0, 250.0, 255.0),
    textSecondary: rgba(190.0, 202.0, 220.0),
    textMuted: rgba(126.0, 140.0, 160.0),
    accentPrimary: rgba(0.0, 240.0, 168.0),
    accentSecondary: rgba(255.0, 176.0, 0.0),
    accentWarn: rgba(255.0, 112.0, 24.0),
    accentDanger: rgba(255.0, 22.0, 56.0),
    accentRegen: rgba(36.0, 232.0, 196.0)
)

// MARK: - 3-Mode Resolution (Eco / Street / ZEEHO Sport — No Gear 4+)

private func lzsResolveGearMode(_ ctx: DashThemeContext) -> Int {
    if !ctx.effectiveGear.hasData {
        return 0
    }
    if let raw = ctx.effectiveGear.rawValue {
        if raw < 0 { return -1 }
        if raw == 0 { return 0 }
        if raw == 1 { return 1 }
        if raw == 2 { return 2 }
        return 3
    }
    let lbl = ctx.effectiveGear.label
    if lbl == "R" { return -1 }
    if lbl == "1" { return 1 }
    if lbl == "2" { return 2 }
    if lbl == "3" || lbl == "S" || lbl == "S+" { return 3 }
    return 0
}

private func lzsGearPrimaryColor(_ gearMode: Int) -> DashColor {
    if gearMode == 1 { return rgba(0.0, 238.0, 168.0) }     // ECO: 极光翡翠青
    if gearMode == 2 { return rgba(255.0, 174.0, 0.0) }     // STREET: 炽金赛道琥珀
    if gearMode == 3 { return rgba(255.0, 20.0, 54.0) }     // ZEEHO Sport: 血焰绯红
    if gearMode == -1 { return rgba(255.0, 108.0, 20.0) }   // R: 警示橙
    return rgba(154.0, 170.0, 194.0)                        // N: 拉丝冷钛银
}

private func lzsGearSecondaryColor(_ gearMode: Int) -> DashColor {
    if gearMode == 1 { return rgba(16.0, 212.0, 248.0) }    // ECO 辅助冰青
    if gearMode == 2 { return rgba(255.0, 104.0, 0.0) }     // STREET 辅助炽橙
    if gearMode == 3 { return rgba(255.0, 74.0, 48.0) }     // ZEEHO Sport 辅助烈焰红
    if gearMode == -1 { return rgba(255.0, 62.0, 24.0) }
    return rgba(110.0, 130.0, 158.0)
}

private func lzsGearHighlightColor(_ gearMode: Int) -> DashColor {
    if gearMode == 1 { return rgba(152.0, 255.0, 224.0) }
    if gearMode == 2 { return rgba(255.0, 232.0, 128.0) }
    if gearMode == 3 { return rgba(255.0, 148.0, 164.0) }
    if gearMode == -1 { return rgba(255.0, 192.0, 126.0) }
    return rgba(220.0, 230.0, 244.0)
}

private func lzsBackdropTopColor(_ gearMode: Int) -> DashColor {
    if gearMode == 1 { return rgba(4.0, 28.0, 24.0) }       // 深邃翡翠青底
    if gearMode == 2 { return rgba(34.0, 21.0, 4.0) }       // 暖琥珀赛道底
    if gearMode == 3 { return rgba(42.0, 5.0, 12.0) }       // 血红战斗座舱底
    if gearMode == -1 { return rgba(32.0, 14.0, 4.0) }
    return rgba(10.0, 13.0, 20.0)
}

private func lzsBackdropMidColor(_ gearMode: Int) -> DashColor {
    if gearMode == 1 { return rgba(3.0, 11.0, 12.0) }
    if gearMode == 2 { return rgba(12.0, 9.0, 4.0) }
    if gearMode == 3 { return rgba(14.0, 3.0, 6.0) }
    if gearMode == -1 { return rgba(12.0, 7.0, 4.0) }
    return rgba(5.0, 7.0, 11.0)
}

private func lzsPowerColor(_ watts: Double, _ gearMode: Int) -> DashColor {
    if watts < -40.0 {
        let rt = dClamp((-watts) / 1500.0, 0.0, 1.0)
        return mixColor(rgba(22.0, 214.0, 204.0), rgba(76.0, 250.0, 238.0), rt)
    }
    let kw = dClamp(watts / 1000.0, 0.0, lzsMaxOutKW)
    let frac = dClamp(kw / 5.4, 0.0, 1.0)
    if gearMode == 1 {
        return mixColor(rgba(0.0, 242.0, 164.0), rgba(44.0, 226.0, 255.0), frac)
    }
    if gearMode == 2 {
        return mixColor(rgba(255.0, 214.0, 48.0), rgba(255.0, 98.0, 0.0), frac)
    }
    if gearMode == 3 {
        return mixColor(rgba(255.0, 52.0, 76.0), rgba(255.0, 0.0, 38.0), frac)
    }
    if gearMode == -1 {
        return mixColor(rgba(255.0, 152.0, 52.0), rgba(255.0, 78.0, 20.0), frac)
    }
    return mixColor(rgba(164.0, 186.0, 214.0), rgba(112.0, 198.0, 255.0), frac)
}

private func lzsWattsToDeg(_ watts: Double) -> Double {
    let kw = dClamp(watts / 1000.0, lzsRegenMinKW, lzsMaxOutKW)
    if kw < 0.0 {
        if kw <= -1.0 { return lzsRegenMinDeg + (kw + 1.5) * 36.0 }
        if kw <= -0.5 { return lzsRegenMinDeg + 18.0 + (kw + 1.0) * 30.0 }
        return lzsRegenMinDeg + 33.0 + (kw + 0.5) * 24.0
    }
    if kw <= 1.0 { return lzsZeroDeg + kw * 36.0 }
    if kw <= 2.0 { return lzsZeroDeg + 36.0 + (kw - 1.0) * 35.0 }
    if kw <= 3.0 { return lzsZeroDeg + 71.0 + (kw - 2.0) * 34.0 }
    if kw <= 4.0 { return lzsZeroDeg + 105.0 + (kw - 3.0) * 33.0 }
    if kw <= 5.0 { return lzsZeroDeg + 138.0 + (kw - 4.0) * 30.0 }
    if kw <= 6.0 { return lzsZeroDeg + 168.0 + (kw - 5.0) * 27.0 }
    return lzsZeroDeg + 195.0 + (kw - 6.0) * 25.0
}

private func lzsDegToKW(_ deg: Double) -> Double {
    if deg <= lzsZeroDeg + 36.0 { return (deg - lzsZeroDeg) / 36.0 }
    if deg <= lzsZeroDeg + 71.0 { return 1.0 + (deg - lzsZeroDeg - 36.0) / 35.0 }
    if deg <= lzsZeroDeg + 105.0 { return 2.0 + (deg - lzsZeroDeg - 71.0) / 34.0 }
    if deg <= lzsZeroDeg + 138.0 { return 3.0 + (deg - lzsZeroDeg - 105.0) / 33.0 }
    if deg <= lzsZeroDeg + 168.0 { return 4.0 + (deg - lzsZeroDeg - 138.0) / 30.0 }
    if deg <= lzsMaxMainDeg { return 5.0 + (deg - lzsZeroDeg - 168.0) / 27.0 }
    return 6.0 + (deg - lzsMaxMainDeg) / 25.0
}

private func lzsGToDeg(_ gVal: Double) -> Double {
    let g = dClamp(gVal, -1.0, 1.0)
    if g < 0.0 { return lzsZeroDeg + g * 45.0 }
    return lzsZeroDeg + g * 225.0
}

private func lzsAngleX(_ cx: Double, _ r: Double, _ deg: Double) -> Double {
    return cx + r * dCos(deg * lzsDegToRad)
}

private func lzsAngleY(_ cy: Double, _ r: Double, _ deg: Double) -> Double {
    return cy + r * dSin(deg * lzsDegToRad)
}

private func lzsNitroPrimaryColor(_ scheme: NitroColorScheme, _ phase: Double) -> DashColor {
    if scheme.isPrism {
        return nitroPrismColor(hueTurn: dRem(phase * 0.28, 1.0), sat: 0.92, bri: 1.0)
    }
    return scheme.speedGlow
}

private func lzsNitroSecondaryColor(_ scheme: NitroColorScheme, _ phase: Double) -> DashColor {
    if scheme.isPrism {
        return nitroPrismColor(hueTurn: dRem(phase * 0.28 + 0.16, 1.0), sat: 0.88, bri: 1.0)
    }
    return scheme.strobeBloomDark
}

// MARK: - Main Theme Entry

public func drawLfaZeehoSportTheme(
    canvas: DashCanvas,
    powerFX: PowerFXState,
    reactiveFX: ReactiveThemeState,
    s: TelemetrySnapshot
) {
    let ctx = beginReactiveThemeFrame(
        themeKey: "lfa_zeeho_sport",
        canvas: canvas,
        state: reactiveFX,
        powerFX: powerFX,
        s: s
    )
    let stage = resolveResponsiveStage(ctx: ctx, policy: UpperLayoutPolicy.expandHeroWhenNoNav)
    let m = ctx.metrics
    let sp = ctx.screen
    let work = stage.workRect

    // 1. Mode & Full-Screen Cinematic Transition Timing
    let gearMode = lzsResolveGearMode(ctx)
    let isSportMode = gearMode == 3
    let gearPrimary = lzsGearPrimaryColor(gearMode)
    let gearSecondary = lzsGearSecondaryColor(gearMode)
    let gearHighlight = lzsGearHighlightColor(gearMode)

    let shiftElapsed = ctx.fx.gearShiftElapsedSec
    let shiftPulse = dClamp(ctx.fx.gearShiftPulse, 0.0, 1.0)
    let isShiftAnim = ctx.effectiveGear.hasData && shiftElapsed >= 0.0 && shiftElapsed < 1.18
    let isSportShiftAnim = isSportMode && isShiftAnim
    let shiftT = isShiftAnim ? dClamp(shiftElapsed / 1.18, 0.0, 1.0) : 1.0

    // 2. Telemetry & Kinematics (Read-Only Host Channels)
    let hasPower = ctx.signals.hasPower
    let rawWatts = s.vehiclePowerWatts ?? ctx.fx.lastValidPowerWatts
    let activeWatts = hasPower ? rawWatts : 0.0
    let rawG = dClamp(s.longitudinalG, -1.2, 1.2)

    let smoothWatts = hasPower
        ? ctx.fx.powerDialWattsSmooth + (activeWatts - ctx.fx.powerDialWattsSmooth) * 0.4
        : 0.0
    let smoothG = dClamp(ctx.fx.powerDialGSmooth + (rawG - ctx.fx.powerDialGSmooth) * 0.35, -1.2, 1.2)

    let easedSpeedKmh = ctx.fx.speedFrac * dMax(25.0, s.maxScaleKmh)
    var awakeMix = dClamp(easedSpeedKmh / 2.5, 0.0, 1.0)
    awakeMix = dMax(awakeMix, dClamp((ctx.fx.loadOutFrac + ctx.fx.loadRegenFrac) * 3.0, 0.0, 1.0))
    awakeMix = dMax(awakeMix, dClamp(ctx.fx.nitroMix, 0.0, 1.0))
    awakeMix = dMax(awakeMix, dClamp(stage.navMixEase, 0.0, 1.0))
    if ctx.effectiveGear.hasData {
        awakeMix = dMax(awakeMix, 0.94)
    }
    if s.wallpaper.dynamicRidingVeil {
        awakeMix = dMax(awakeMix, dClamp(ctx.fx.wallpaperRideMix, 0.0, 1.0))
    }
    let awakeDial = smoothstep(dClamp(awakeMix / 0.45, 0.0, 1.0))
    let awakeLeft = smoothstep(dClamp((awakeMix - 0.10) / 0.55, 0.0, 1.0))
    let awakeRight = smoothstep(dClamp((awakeMix - 0.30) / 0.55, 0.0, 1.0))
    let awakeGuides = smoothstep(dClamp((awakeMix - 0.20) / 0.50, 0.0, 1.0))

    let needleDeg = hasPower ? lzsWattsToDeg(smoothWatts) : lzsGToDeg(smoothG)
    let isRegen = hasPower && smoothWatts < -40.0
    let accentColor = isRegen ? lzsPowerColor(smoothWatts, gearMode) : gearPrimary
    let redlineRatio = isSportMode
        ? dMax(0.62, dClamp((smoothWatts - 3200.0) / 3800.0, 0.0, 1.0))
        : dClamp((smoothWatts - 4800.0) / 2400.0, 0.0, 1.0)

    let nitroMix = dClamp(ctx.fx.nitroMix, 0.0, 1.0)
    let nitroScheme = resolveNitroColorScheme(colorId: s.nitro.colorId)
    let nitroPrimary = lzsNitroPrimaryColor(nitroScheme, ctx.fx.ambientPhase)
    let nitroSecondary = lzsNitroSecondaryColor(nitroScheme, ctx.fx.ambientPhase)

    // 3. Fullscreen Mode-Distinct Atmospheric Backdrop
    let usedWallpaper = drawThemeBackdrop(canvas: canvas, ctx: ctx, fallbackOuterColor: lzsPalette.bgPrimary)
    if !usedWallpaper {
        let topBg = lzsBackdropTopColor(gearMode)
        let midBg = lzsBackdropMidColor(gearMode)
        canvas.fillLinearGradient(
            rect: DashRect(x: 0.0, y: 0.0, width: sp.width, height: sp.height),
            x1: sp.width * 0.5, y1: 0.0, x2: sp.width * 0.5, y2: sp.height,
            colors: [topBg, midBg, topBg],
            locations: [0.0, 0.50, 1.0]
        )
    }

    // 4. AE5i Geometry + Bold Mechanical Bezel Recoil On Gear Switch
    let navEase = smoothstep(stage.navMixEase)
    let hasTPMS = hasPriorityTirePressure(ctx)
    let tpmsReserveH = hasTPMS ? mHy(m, 26.0) : 0.0
    let availH = work.height - tpmsReserveH
    let baseR = dMin(availH * 0.455, work.width * 0.228)
    let navR = baseR * 0.90

    // Dramatic kinetic scale recoil: contracts on impact, overshoots, locks cleanly
    var bezelRecoilScale = 1.0
    if isShiftAnim && shiftElapsed < 0.48 {
        let rt = dClamp(shiftElapsed / 0.48, 0.0, 1.0)
        let kickAmp = isSportMode ? 0.11 : 0.065
        if rt < 0.28 {
            let k = smoothstep(rt / 0.28)
            bezelRecoilScale = 1.0 - kickAmp * k
        } else {
            let k = smoothstep((rt - 0.28) / 0.72)
            let bounce = dSin(k * 3.14159265) * (isSportMode ? 0.042 : 0.022)
            bezelRecoilScale = dLerp(1.0 - kickAmp, 1.0, k) + bounce
        }
    }

    let dialR = dLerp(baseR, navR, navEase) * dLerp(0.955, 1.0, awakeDial) * bezelRecoilScale
    let shiftedCx = work.minX + work.width * 0.605
    let dialCx = dLerp(work.midX, shiftedCx, navEase)
    let dialCy = work.minY + availH * 0.50 + mHy(m, 4.0)

    let navW = dMax(120.0, (shiftedCx - navR) - work.minX - mWx(m, 24.0))
    let customNavRect = DashRect(
        x: work.minX + mWx(m, 12.0),
        y: work.minY + mHy(m, 12.0),
        width: navW,
        height: dMax(80.0, availH - mHy(m, 24.0))
    )

    // 5. Full-Cockpit Mode Lighting Wash (Side Edge Wash + Huge Central Halo)
    let idleBreath = 0.5 + 0.5 * dSin(ctx.fx.ambientPhase * (isSportMode ? 3.2 : 1.9))
    let haloColor = nitroMix > 0.05 ? mixColor(accentColor, nitroPrimary, nitroMix * 0.85) : gearPrimary
    let baseHaloA = isSportMode ? (0.34 + 0.10 * idleBreath) : (gearMode == 2 ? (0.24 + 0.06 * idleBreath) : (0.20 + 0.05 * idleBreath))
    let haloAlpha = dMin(0.56, baseHaloA + 0.22 * shiftPulse)
    canvas.drawRadialGlow(
        cx: dialCx,
        cy: dialCy,
        radius: dialR * 1.72,
        innerColor: withAlpha(haloColor, haloAlpha),
        outerColor: withAlpha(haloColor, 0.0)
    )

    // Strong Left & Right Mode Edge Wash (Makes Eco / Street / ZEEHO Sport unmistakable across 1024px!)
    let edgeW = sp.width * (isSportMode ? 0.26 : 0.19)
    let baseEdgeA = isSportMode ? (0.30 + 0.08 * idleBreath) : (gearMode == 2 ? 0.19 : (gearMode == 1 ? 0.17 : 0.08))
    let edgeA = dMin(0.62, baseEdgeA + (isShiftAnim ? 0.24 * (1.0 - shiftT) : 0.0))
    canvas.fillLinearGradient(
        rect: DashRect(x: 0.0, y: 0.0, width: edgeW, height: sp.height),
        x1: 0.0, y1: sp.height * 0.5, x2: edgeW, y2: sp.height * 0.5,
        colors: [withAlpha(gearPrimary, edgeA), withAlpha(gearSecondary, edgeA * 0.35), withAlpha(gearPrimary, 0.0)],
        locations: [0.0, 0.42, 1.0]
    )
    canvas.fillLinearGradient(
        rect: DashRect(x: sp.width - edgeW, y: 0.0, width: edgeW, height: sp.height),
        x1: sp.width, y1: sp.height * 0.5, x2: sp.width - edgeW, y2: sp.height * 0.5,
        colors: [withAlpha(gearPrimary, edgeA), withAlpha(gearSecondary, edgeA * 0.35), withAlpha(gearPrimary, 0.0)],
        locations: [0.0, 0.42, 1.0]
    )

    // Top & Bottom subtle mode horizon bars (anchors color identity around entire bezel frame)
    let barA = isSportMode ? 0.58 : (gearMode == 2 ? 0.38 : (gearMode == 1 ? 0.34 : 0.14))
    canvas.fillLinearGradient(
        rect: DashRect(x: 0.0, y: 0.0, width: sp.width, height: mLine(m, isSportMode ? 4.0 : 2.6)),
        x1: 0.0, y1: 0.0, x2: sp.width, y2: 0.0,
        colors: [withAlpha(gearPrimary, 0.0), withAlpha(gearPrimary, barA), withAlpha(gearHighlight, barA * 1.1), withAlpha(gearPrimary, barA), withAlpha(gearPrimary, 0.0)],
        locations: [0.0, 0.25, 0.5, 0.75, 1.0]
    )
    canvas.fillLinearGradient(
        rect: DashRect(x: 0.0, y: sp.height - mLine(m, isSportMode ? 4.0 : 2.6), width: sp.width, height: mLine(m, isSportMode ? 4.0 : 2.6)),
        x1: 0.0, y1: 0.0, x2: sp.width, y2: 0.0,
        colors: [withAlpha(gearPrimary, 0.0), withAlpha(gearPrimary, barA), withAlpha(gearHighlight, barA * 1.1), withAlpha(gearPrimary, barA), withAlpha(gearPrimary, 0.0)],
        locations: [0.0, 0.25, 0.5, 0.75, 1.0]
    )

    // 6. FULL-SCREEN CINEMATIC SHIFT CHOREOGRAPHY (Under Text — Zero Readability Loss!)
    if isShiftAnim {
        drawLzsFullScreenShiftFX(
            canvas: canvas,
            sp: sp,
            m: m,
            dialCx: dialCx,
            dialCy: dialCy,
            dialR: dialR,
            gearMode: gearMode,
            primary: gearPrimary,
            secondary: gearSecondary,
            highlight: gearHighlight,
            elapsedSec: shiftElapsed
        )
    }

    if nitroMix > 0.01 {
        drawLzsNitroUnderlay(
            canvas: canvas, sp: sp, m: m,
            dialCx: dialCx, dialCy: dialCy, dialR: dialR,
            mix: nitroMix, phase: ctx.fx.ambientPhase,
            primary: nitroPrimary, secondary: nitroSecondary
        )
    }

    // 7. Clipped HUD & Telemetry Layers
    canvas.save()
    canvas.clipOutKeepouts()

    // 7A. Bold Dual-Rail Wing Guides + Full-Width Mode Slashes
    if awakeGuides > 0.02 {
        drawLzsWingGuides(
            canvas: canvas, work: work, m: m,
            dialCx: dialCx, dialCy: dialCy, dialR: dialR,
            awakeEase: awakeGuides, navEase: navEase,
            gearMode: gearMode, gearColor: gearPrimary, gearHighlight: gearHighlight,
            isShiftAnim: isShiftAnim, shiftElapsed: shiftElapsed,
            nitroMix: nitroMix, nitroPrimary: nitroPrimary
        )
    }

    // 7B. Optional Amap Navigation Viewport
    if navEase > 0.01 {
        let navPlacement = SlotPlacement(rect: customNavRect, alpha: navEase, scale: 1.0)
        drawNavViewportWidget(
            canvas: canvas, slot: navPlacement,
            slideOffsetX: stage.navSlideOffsetX,
            ctx: ctx, pal: lzsPalette,
            frameStyle: NavFrameStyle.seamlessVignette
        )
    }

    // 7C. Left Telemetry Wing
    let leftWingAlpha = awakeLeft * (1.0 - navEase)
    if leftWingAlpha > 0.02 {
        drawLzsLeftWing(
            canvas: canvas, work: work, m: m, ctx: ctx,
            dialCx: dialCx, dialCy: dialCy, dialR: dialR,
            alpha: leftWingAlpha, phase: awakeMix,
            gearMode: gearMode, gearColor: gearPrimary, gearHighlight: gearHighlight,
            tpmsReserveH: tpmsReserveH
        )
    }

    // 7D. Right Telemetry Wing (Clock + Relocated TRIP + Output W + Bus A + PK/MAX)
    if awakeRight > 0.02 {
        drawLzsRightWing(
            canvas: canvas, work: work, m: m, ctx: ctx,
            dialCx: dialCx, dialCy: dialCy, dialR: dialR,
            awakeEase: awakeRight, phase: awakeMix, navEase: navEase,
            hasPower: hasPower, smoothWatts: smoothWatts, smoothG: smoothG,
            accent: accentColor, gearColor: gearPrimary, gearHighlight: gearHighlight,
            tpmsReserveH: tpmsReserveH
        )
    }

    // 7E. Central Lexus LFA Sliding Mechanical Bezel, Full-Scale Calibration Sweep & 6 O'Clock Mode Keystone
    let peakPowerW = dMax(s.peakPowerWatts, powerFX.holdWatts)
    drawLzsCentralDial(
        canvas: canvas, m: m, ctx: ctx,
        cx: dialCx, cy: dialCy, r: dialR,
        hasPower: hasPower, smoothWatts: smoothWatts, smoothG: smoothG,
        peakPowerW: peakPowerW, needleDeg: needleDeg,
        gearMode: gearMode, gearPrimary: gearPrimary, gearSecondary: gearSecondary,
        gearHighlight: gearHighlight, accent: accentColor, redlineRatio: redlineRatio,
        awakeEase: awakeDial, isShiftAnim: isShiftAnim, isSportShiftAnim: isSportShiftAnim,
        shiftElapsed: shiftElapsed, shiftPulse: shiftPulse,
        nitroMix: nitroMix, nitroPrimary: nitroPrimary, idleBreath: idleBreath
    )

    // 7F. Priority TPMS Footer
    if hasTPMS {
        let tpW = dMin(work.width - mWx(m, 32.0), mWx(m, 440.0))
        let tpRect = DashRect(
            x: work.midX - tpW * 0.5,
            y: work.maxY - mHy(m, 25.0),
            width: tpW, height: mHy(m, 24.0)
        )
        drawTirePressureWidget(canvas: canvas, rect: tpRect, ctx: ctx, pal: lzsPalette, showFrame: false)
    }

    canvas.restore()
}

// MARK: - Full-Screen Cinematic Mode-Switch FX (Big Curtain Wipe + Shockwaves + Sport Hyper-Warp)

private func drawLzsFullScreenShiftFX(
    canvas: DashCanvas,
    sp: DashScreenProfile,
    m: DashScaleMetrics,
    dialCx: Double,
    dialCy: Double,
    dialR: Double,
    gearMode: Int,
    primary: DashColor,
    secondary: DashColor,
    highlight: DashColor,
    elapsedSec: Double
) {
    let isSport = gearMode == 3

    // 1. Stage 1 (0.00s .. 0.44s): FULL-SCREEN HORIZONTAL ENERGY CURTAIN WIPE (Center -> Left/Right Edges!)
    if elapsedSec < 0.46 {
        let wt = smoothstep(dClamp(elapsedSec / 0.44, 0.0, 1.0))
        let fade = (1.0 - wt) * (1.0 - wt * 0.35)
        let halfSpan = dMax(dialCx, sp.width - dialCx) * 1.08
        let frontX = halfSpan * wt
        let trailW = sp.width * (isSport ? 0.24 : 0.17)

        // Leftward sweeping curtain
        let lx = dialCx - frontX
        canvas.fillLinearGradient(
            rect: DashRect(x: lx, y: 0.0, width: trailW, height: sp.height),
            x1: lx, y1: sp.height * 0.5, x2: lx + trailW, y2: sp.height * 0.5,
            colors: [withAlpha(highlight, (isSport ? 0.55 : 0.38) * fade), withAlpha(primary, (isSport ? 0.34 : 0.22) * fade), withAlpha(primary, 0.0)],
            locations: [0.0, 0.25, 1.0]
        )
        // Rightward sweeping curtain
        let rx = dialCx + frontX - trailW
        canvas.fillLinearGradient(
            rect: DashRect(x: rx, y: 0.0, width: trailW, height: sp.height),
            x1: rx + trailW, y1: sp.height * 0.5, x2: rx, y2: sp.height * 0.5,
            colors: [withAlpha(highlight, (isSport ? 0.55 : 0.38) * fade), withAlpha(primary, (isSport ? 0.34 : 0.22) * fade), withAlpha(primary, 0.0)],
            locations: [0.0, 0.25, 1.0]
        )
    }

    // 2. Stage 1B (0.00s .. 0.36s): Central Ignition Bloom (Full-screen crimson flash on ZEEHO Sport!)
    if elapsedSec < 0.38 {
        let ft = dClamp(elapsedSec / 0.38, 0.0, 1.0)
        let fa = (1.0 - ft) * (1.0 - ft) * (isSport ? 0.56 : 0.32)
        canvas.drawRadialGlow(
            cx: dialCx, cy: dialCy,
            radius: dMax(sp.width, sp.height) * (isSport ? (0.45 + 0.45 * ft) : (0.32 + 0.28 * ft)),
            innerColor: withAlpha(highlight, fa),
            outerColor: withAlpha(primary, 0.0)
        )
    }

    // 3. Stage 2 (0.02s .. 1.05s): Expanding Full-Screen Shockwave Rings (2 rings for Eco/Street, 3 MASSIVE rings for ZEEHO Sport!)
    let ringCount = isSport ? 3 : 2
    for idx in 0..<ringCount {
        let startAt = 0.02 + toDouble(idx) * 0.12
        let dur = isSport ? 0.82 : 0.64
        if elapsedSec >= startAt && elapsedSec <= startAt + dur {
            let rt = smoothstep(dClamp((elapsedSec - startAt) / dur, 0.0, 1.0))
            let maxExpand = isSport ? 1.55 : 0.92
            let wr = dialR * (1.00 + rt * maxExpand)
            let wa = (1.0 - rt) * (1.0 - rt) * (idx == 0 ? 0.85 : (idx == 1 ? 0.62 : 0.45))
            let col = idx == 0 ? withAlpha(highlight, wa) : withAlpha(primary, wa)
            canvas.drawArc(
                cx: dialCx, cy: dialCy, radius: wr,
                startDeg: 0.0, endDeg: 360.0,
                color: col,
                lineWidth: mLine(m, (isSport ? 4.4 : 3.2) * (1.0 - rt * 0.5)),
                cap: DashLineCap.butt
            )
        }
    }

    // 4. Stage 3 (ZEEHO Sport Exclusive): 36 Full-Screen Hyper-Warp Comet Streaks + Slamming Crimson Side Blades!
    if isSport {
        if elapsedSec >= 0.03 && elapsedSec < 1.02 {
            let st = dClamp((elapsedSec - 0.03) / 0.99, 0.0, 1.0)
            let fade = (1.0 - st) * dMin(1.0, st * 6.0)
            let maxSpan = dMax(sp.width, sp.height) * 0.78
            for i in 0..<36 {
                let h1 = hashUnit(i, 23)
                let h2 = hashUnit(i, 61)
                let deg = toDouble(i) * 10.0 + (h1 - 0.5) * 4.0
                let rStart = dialR * 1.04 + st * (maxSpan - dialR) * (0.58 + h2 * 0.42)
                let len = dialR * (0.28 + h2 * 0.40) * (1.0 - st * 0.35)
                let rEnd = rStart + len
                let xm = lzsAngleX(dialCx, rStart + len * 0.55, deg)
                let ym = lzsAngleY(dialCy, rStart + len * 0.55, deg)
                canvas.drawLine(
                    x1: lzsAngleX(dialCx, rStart, deg), y1: lzsAngleY(dialCy, rStart, deg),
                    x2: xm, y2: ym,
                    color: withAlpha(secondary, 0.42 * fade),
                    width: mLine(m, 1.8), cap: DashLineCap.round
                )
                canvas.drawLine(
                    x1: xm, y1: ym,
                    x2: lzsAngleX(dialCx, rEnd, deg), y2: lzsAngleY(dialCy, rEnd, deg),
                    color: withAlpha(highlight, 0.78 * fade),
                    width: mLine(m, 2.8), cap: DashLineCap.round
                )
            }
        }

        // Slamming Crimson F-Sport Side-Blades at left/right borders (0.04s .. 0.90s)
        if elapsedSec >= 0.04 && elapsedSec < 0.96 {
            let bt = dClamp((elapsedSec - 0.04) / 0.92, 0.0, 1.0)
            let inT = smoothstep(dClamp(bt / 0.24, 0.0, 1.0))
            let outA = bt > 0.48 ? dClamp(1.0 - (bt - 0.48) / 0.44, 0.0, 1.0) : 1.0
            let bladeW = mWx(m, 22.0) * inT
            let skew = mWx(m, 16.0)

            let leftBlade = DashPath()
            leftBlade.moveTo(0.0, sp.height * 0.14)
            leftBlade.lineTo(bladeW + skew, sp.height * 0.24)
            leftBlade.lineTo(bladeW, sp.height * 0.76)
            leftBlade.lineTo(0.0, sp.height * 0.86)
            leftBlade.close()
            canvas.fillPath(path: leftBlade, color: rgba(255.0, 24.0, 56.0, 0.48 * outA))

            let rightBlade = DashPath()
            rightBlade.moveTo(sp.width, sp.height * 0.14)
            rightBlade.lineTo(sp.width - bladeW - skew, sp.height * 0.24)
            rightBlade.lineTo(sp.width - bladeW, sp.height * 0.76)
            rightBlade.lineTo(sp.width, sp.height * 0.86)
            rightBlade.close()
            canvas.fillPath(path: rightBlade, color: rgba(255.0, 24.0, 56.0, 0.48 * outA))
        }
    }
}

// MARK: - Under-Text Nitro Layer

private func drawLzsNitroUnderlay(
    canvas: DashCanvas,
    sp: DashScreenProfile,
    m: DashScaleMetrics,
    dialCx: Double,
    dialCy: Double,
    dialR: Double,
    mix: Double,
    phase: Double,
    primary: DashColor,
    secondary: DashColor
) {
    let edgeW = sp.width * 0.24
    let edgeColorsL: [DashColor] = [
        withAlpha(primary, 0.44 * mix),
        withAlpha(secondary, 0.20 * mix),
        withAlpha(primary, 0.06 * mix),
        withAlpha(primary, 0.0)
    ]
    let edgeLocs: [Double] = [0.0, 0.28, 0.62, 1.0]
    canvas.fillLinearGradient(
        rect: DashRect(x: 0.0, y: 0.0, width: edgeW, height: sp.height),
        x1: 0.0, y1: sp.height * 0.5, x2: edgeW, y2: sp.height * 0.5,
        colors: edgeColorsL, locations: edgeLocs
    )
    canvas.fillLinearGradient(
        rect: DashRect(x: sp.width - edgeW, y: 0.0, width: edgeW, height: sp.height),
        x1: sp.width, y1: sp.height * 0.5, x2: sp.width - edgeW, y2: sp.height * 0.5,
        colors: edgeColorsL, locations: edgeLocs
    )
}

// MARK: - Bold Dual-Rail Wing Guides + Full-Width Shift Laser Slashes

private func drawLzsWingGuides(
    canvas: DashCanvas,
    work: DashRect,
    m: DashScaleMetrics,
    dialCx: Double,
    dialCy: Double,
    dialR: Double,
    awakeEase: Double,
    navEase: Double,
    gearMode: Int,
    gearColor: DashColor,
    gearHighlight: DashColor,
    isShiftAnim: Bool,
    shiftElapsed: Double,
    nitroMix: Double,
    nitroPrimary: DashColor
) {
    let isSport = gearMode == 3
    let railColor = nitroMix > 0.05 ? mixColor(gearColor, nitroPrimary, nitroMix * 0.75) : gearColor
    let lineH = mLine(m, isSport ? 2.6 : 2.0)
    let topY = dialCy - dialR * 0.42
    let botY = dialCy + dialR * 0.54

    let hasBolt = isShiftAnim && shiftElapsed >= 0.06 && shiftElapsed <= 0.84
    let boltT = hasBolt ? smoothstep(dClamp((shiftElapsed - 0.06) / 0.72, 0.0, 1.0)) : 0.0
    let boltAlpha = hasBolt ? (1.0 - boltT) * dMin(1.0, boltT * 6.0) : 0.0

    let leftAlpha = awakeEase * (1.0 - navEase) * (isSport ? 0.76 : 0.58)
    if leftAlpha > 0.01 {
        let lxEnd = dialCx - dialR * 1.09
        let lxStart = work.minX + mWx(m, 18.0)
        if lxEnd > lxStart + 24.0 {
            let span = lxEnd - lxStart
            canvas.fillLinearGradient(
                rect: DashRect(x: lxStart, y: topY, width: span, height: lineH),
                x1: lxStart, y1: topY, x2: lxEnd, y2: topY,
                colors: [withAlpha(railColor, 0.05), withAlpha(railColor, leftAlpha * 0.88), withAlpha(gearHighlight, leftAlpha)],
                locations: [0.0, 0.62, 1.0]
            )
            canvas.fillLinearGradient(
                rect: DashRect(x: lxStart, y: botY, width: span, height: lineH),
                x1: lxStart, y1: botY, x2: lxEnd, y2: botY,
                colors: [withAlpha(railColor, 0.05), withAlpha(railColor, leftAlpha * 0.72), withAlpha(gearHighlight, leftAlpha)],
                locations: [0.0, 0.62, 1.0]
            )
            if boltAlpha > 0.02 {
                let bx = lxEnd - span * boltT
                let bw = dMin(span * 0.55, mWx(m, isSport ? 118.0 : 86.0))
                canvas.drawLine(
                    x1: dMax(lxStart, bx - bw), y1: topY, x2: dMin(lxEnd, bx), y2: topY,
                    color: withAlpha(gearHighlight, boltAlpha),
                    width: mLine(m, isSport ? 5.2 : 3.8), cap: DashLineCap.round
                )
                canvas.drawLine(
                    x1: dMax(lxStart, bx - bw), y1: botY, x2: dMin(lxEnd, bx), y2: botY,
                    color: withAlpha(gearHighlight, boltAlpha * 0.94),
                    width: mLine(m, isSport ? 4.8 : 3.4), cap: DashLineCap.round
                )
            }
        }
    }

    let rightAlpha = awakeEase * (isSport ? 0.78 : 0.60)
    let rxStart = dialCx + dialR * 1.09
    let rxEnd = work.maxX - mWx(m, 18.0)
    if rxEnd > rxStart + 24.0 {
        let span = rxEnd - rxStart
        canvas.fillLinearGradient(
            rect: DashRect(x: rxStart, y: topY, width: span, height: lineH),
            x1: rxStart, y1: topY, x2: rxEnd, y2: topY,
            colors: [withAlpha(gearHighlight, rightAlpha), withAlpha(railColor, rightAlpha * 0.88), withAlpha(railColor, 0.05)],
            locations: [0.0, 0.38, 1.0]
        )
        canvas.fillLinearGradient(
            rect: DashRect(x: rxStart, y: botY, width: span, height: lineH),
            x1: rxStart, y1: botY, x2: rxEnd, y2: botY,
            colors: [withAlpha(gearHighlight, rightAlpha), withAlpha(railColor, rightAlpha * 0.72), withAlpha(railColor, 0.05)],
            locations: [0.0, 0.38, 1.0]
        )
        if boltAlpha > 0.02 {
            let bx = rxStart + span * boltT
            let bw = dMin(span * 0.55, mWx(m, isSport ? 118.0 : 86.0))
            canvas.drawLine(
                x1: dMax(rxStart, bx - bw), y1: topY, x2: dMin(rxEnd, bx), y2: topY,
                color: withAlpha(gearHighlight, boltAlpha),
                width: mLine(m, isSport ? 5.2 : 3.8), cap: DashLineCap.round
            )
            canvas.drawLine(
                x1: dMax(rxStart, bx - bw), y1: botY, x2: dMin(rxEnd, bx), y2: botY,
                color: withAlpha(gearHighlight, boltAlpha * 0.94),
                width: mLine(m, isSport ? 4.8 : 3.4), cap: DashLineCap.round
            )
        }
    }
}

// MARK: - Central Lexus LFA Sliding Mechanical Bezel, Full-Scale Calibration Sweep & 6 O'Clock Keystone

private func drawLzsCentralDial(
    canvas: DashCanvas,
    m: DashScaleMetrics,
    ctx: DashThemeContext,
    cx: Double,
    cy: Double,
    r: Double,
    hasPower: Bool,
    smoothWatts: Double,
    smoothG: Double,
    peakPowerW: Double,
    needleDeg: Double,
    gearMode: Int,
    gearPrimary: DashColor,
    gearSecondary: DashColor,
    gearHighlight: DashColor,
    accent: DashColor,
    redlineRatio: Double,
    awakeEase: Double,
    isShiftAnim: Bool,
    isSportShiftAnim: Bool,
    shiftElapsed: Double,
    shiftPulse: Double,
    nitroMix: Double,
    nitroPrimary: DashColor,
    idleBreath: Double
) {
    let s = ctx.s
    let isSportMode = gearMode == 3

    // 1. Outer Mechanical Sliding Ears (Dramatic outward slam -> clamp-in on EVERY shift!)
    let earKick = isShiftAnim
        ? (isSportMode ? 0.14 : 0.09) * (1.0 - smoothstep(dClamp(shiftElapsed / 0.36, 0.0, 1.0)))
        : 0.0
    let earR = r * (1.068 + earKick)
    let earColor = nitroMix > 0.05 ? mixColor(gearPrimary, nitroPrimary, nitroMix * 0.75) : gearPrimary
    canvas.drawArc(
        cx: cx, cy: cy, radius: earR,
        startDeg: 150.0, endDeg: 210.0,
        color: withAlpha(earColor, dMin(1.0, 0.72 + 0.28 * shiftPulse)),
        lineWidth: mLine(m, isSportMode ? 4.2 : 3.2),
        cap: DashLineCap.round
    )
    canvas.drawArc(
        cx: cx, cy: cy, radius: earR,
        startDeg: 330.0, endDeg: 390.0,
        color: withAlpha(earColor, dMin(1.0, 0.72 + 0.28 * shiftPulse)),
        lineWidth: mLine(m, isSportMode ? 4.2 : 3.2),
        cap: DashLineCap.round
    )

    // Counter-Rotating Outer Halo Whip Arc on Mode Switch (0.02s .. 0.72s)
    if isShiftAnim && shiftElapsed >= 0.02 && shiftElapsed <= 0.74 {
        let wt = smoothstep(dClamp((shiftElapsed - 0.02) / 0.68, 0.0, 1.0))
        let wa = (1.0 - wt) * dMin(1.0, wt * 5.0)
        let whipEnd = 360.0 - wt * 360.0
        canvas.drawArc(
            cx: cx, cy: cy, radius: r * 1.035,
            startDeg: whipEnd - 95.0, endDeg: whipEnd,
            color: withAlpha(gearHighlight, 0.92 * wa),
            lineWidth: mLine(m, isSportMode ? 4.6 : 3.4),
            cap: DashLineCap.round
        )
    }

    // 2. Mode-Tinted Deep Metallic Dial Well
    canvas.fillCircle(cx: cx, cy: cy, radius: r * 0.98, color: rgba(6.0, 8.0, 12.0, 0.96))
    let wellCenter: DashColor
    if gearMode == 1 {
        wellCenter = rgba(8.0, 38.0, 34.0, 0.95)
    } else if gearMode == 2 {
        wellCenter = rgba(42.0, 27.0, 7.0, 0.95)
    } else if gearMode == 3 {
        wellCenter = rgba(58.0, 8.0, 18.0, 0.96)
    } else {
        wellCenter = rgba(18.0, 23.0, 33.0, 0.95)
    }
    canvas.drawRadialGradient(
        cx: cx, cy: cy, radius: r * 0.96,
        colors: [wellCenter, rgba(8.0, 10.0, 15.0, 0.98), rgba(4.0, 5.0, 8.0, 1.0)],
        locations: [0.0, 0.68, 1.0]
    )

    // 3. Mode-Anodized Brushed Titanium Bezel Ring
    let bezelW = dMax(5.0, r * 0.050)
    let bezelBase = mixColor(rgba(130.0, 142.0, 160.0), gearPrimary, isSportMode ? 0.34 : 0.24)
    let bezelSpec = mixColor(rgba(238.0, 244.0, 252.0), gearHighlight, 0.42)
    canvas.drawArc(
        cx: cx, cy: cy, radius: r + bezelW * 0.55,
        startDeg: 0.0, endDeg: 360.0,
        color: rgba(4.0, 5.0, 8.0, 0.95),
        lineWidth: mLine(m, 3.0), cap: DashLineCap.butt
    )
    canvas.drawArc(
        cx: cx, cy: cy, radius: r,
        startDeg: 0.0, endDeg: 360.0,
        color: bezelBase,
        lineWidth: bezelW, cap: DashLineCap.butt
    )
    canvas.drawArc(
        cx: cx, cy: cy, radius: r,
        startDeg: 196.0, endDeg: 292.0,
        color: withAlpha(bezelSpec, 0.90),
        lineWidth: bezelW * 0.72, cap: DashLineCap.round
    )
    canvas.drawArc(
        cx: cx, cy: cy, radius: r,
        startDeg: 24.0, endDeg: 112.0,
        color: withAlpha(bezelSpec, 0.62),
        lineWidth: bezelW * 0.66, cap: DashLineCap.round
    )
    canvas.drawArc(
        cx: cx, cy: cy, radius: r - bezelW * 0.52,
        startDeg: 0.0, endDeg: 360.0,
        color: withAlpha(gearPrimary, isSportMode ? (0.88 + 0.12 * idleBreath) : (0.68 + 0.28 * shiftPulse)),
        lineWidth: mLine(m, isSportMode ? 3.4 : 2.6),
        cap: DashLineCap.butt
    )

    // 4. Scale Track & Mode-Colored Luminous Sweep Arc
    let trackR = r * 0.855
    let trackW = dMax(8.5, r * 0.090)
    let trackStartDeg = hasPower ? lzsRegenMinDeg : 135.0
    let trackEndDeg = hasPower ? lzsMaxOutDeg : 405.0

    canvas.drawArc(
        cx: cx, cy: cy, radius: trackR,
        startDeg: trackStartDeg, endDeg: trackEndDeg,
        color: rgba(24.0, 30.0, 42.0, 0.82),
        lineWidth: trackW, cap: DashLineCap.butt
    )
    // Regen outer rim
    canvas.drawArc(
        cx: cx, cy: cy, radius: trackR + trackW * 0.46,
        startDeg: trackStartDeg, endDeg: lzsZeroDeg,
        color: rgba(30.0, 232.0, 212.0, 0.85),
        lineWidth: mLine(m, 2.6), cap: DashLineCap.butt
    )
    // Redline outer rim
    let redStartDeg = hasPower ? lzsWattsToDeg(4400.0) : 326.25
    canvas.drawArc(
        cx: cx, cy: cy, radius: trackR + trackW * 0.46,
        startDeg: redStartDeg, endDeg: trackEndDeg,
        color: isSportMode ? rgba(255.0, 20.0, 54.0, 1.0) : rgba(255.0, 56.0, 68.0, 0.90),
        lineWidth: mLine(m, isSportMode ? 3.8 : 2.8), cap: DashLineCap.butt
    )

    // Active Power / G Sweep Arc
    if needleDeg > lzsZeroDeg + 0.8 {
        let span = needleDeg - lzsZeroDeg
        let steps = iClamp(roundInt(span / 5.0), 4, 48)
        let stepDeg = span / toDouble(steps)
        for i in 0..<steps {
            let a0 = lzsZeroDeg + toDouble(i) * stepDeg
            let a1 = a0 + stepDeg + 0.4
            let midDeg = (a0 + a1) * 0.5
            let segColor = hasPower ? lzsPowerColor(lzsDegToKW(midDeg) * 1000.0, gearMode) : gearPrimary
            let tailFactor = 0.48 + 0.52 * (toDouble(i + 1) / toDouble(steps))
            canvas.drawArc(
                cx: cx, cy: cy, radius: trackR - trackW * 0.06,
                startDeg: a0, endDeg: a1,
                color: withAlpha(segColor, 0.54 * tailFactor),
                lineWidth: trackW * 0.94, cap: DashLineCap.butt
            )
            canvas.drawArc(
                cx: cx, cy: cy, radius: trackR + trackW * 0.28,
                startDeg: a0, endDeg: a1,
                color: withAlpha(lightenColor(segColor, 0.28), 0.96 * tailFactor),
                lineWidth: mLine(m, 3.4), cap: DashLineCap.butt
            )
        }
    } else if needleDeg < lzsZeroDeg - 0.8 {
        let span = lzsZeroDeg - needleDeg
        let steps = iClamp(roundInt(span / 4.5), 3, 14)
        let stepDeg = span / toDouble(steps)
        for i in 0..<steps {
            let a1 = lzsZeroDeg - toDouble(i) * stepDeg
            let a0 = a1 - stepDeg - 0.4
            let tailFactor = 0.45 + 0.55 * (toDouble(i + 1) / toDouble(steps))
            let regenCol = rgba(32.0, 232.0, 212.0)
            canvas.drawArc(
                cx: cx, cy: cy, radius: trackR - trackW * 0.06,
                startDeg: a0, endDeg: a1,
                color: withAlpha(regenCol, 0.48 * tailFactor),
                lineWidth: trackW * 0.92, cap: DashLineCap.butt
            )
            canvas.drawArc(
                cx: cx, cy: cy, radius: trackR + trackW * 0.28,
                startDeg: a0, endDeg: a1,
                color: withAlpha(lightenColor(regenCol, 0.28), 0.94 * tailFactor),
                lineWidth: mLine(m, 3.2), cap: DashLineCap.butt
            )
        }
    }

    // FULL 270-DEGREE TACH CALIBRATION PLASMA SWEEP ON EVERY MODE SWITCH (0.03s .. 0.78s)!
    if isShiftAnim && shiftElapsed >= 0.03 && shiftElapsed <= 0.80 {
        let st = smoothstep(dClamp((shiftElapsed - 0.03) / 0.64, 0.0, 1.0))
        let fade = shiftElapsed > 0.56 ? dClamp(1.0 - (shiftElapsed - 0.56) / 0.24, 0.0, 1.0) : 1.0
        let headDeg = lzsRegenMinDeg + 270.0 * st
        let trailSpan = isSportMode ? 96.0 : 68.0
        let trailDeg = dMax(lzsRegenMinDeg, headDeg - trailSpan)
        canvas.drawArc(
            cx: cx, cy: cy, radius: trackR,
            startDeg: trailDeg, endDeg: headDeg,
            color: withAlpha(gearPrimary, (isSportMode ? 0.82 : 0.64) * fade),
            lineWidth: trackW * (isSportMode ? 1.38 : 1.18), cap: DashLineCap.round
        )
        canvas.drawArc(
            cx: cx, cy: cy, radius: trackR + trackW * 0.14,
            startDeg: dMax(lzsRegenMinDeg, headDeg - 32.0), endDeg: headDeg,
            color: rgba(255.0, 250.0, 252.0, 0.96 * fade),
            lineWidth: mLine(m, isSportMode ? 4.4 : 3.4), cap: DashLineCap.round
        )
    }

    // 5. Mode-Colored Scale Ticks & Numbers
    let outerTickR = trackR + trackW * 0.48
    let minorInnerR = trackR - trackW * 0.16
    let majorInnerR = trackR - trackW * 0.56
    let labelR = r * 0.695
    let labelPt = dClamp(r * 0.096, 11.5, 20.0)

    if hasPower {
        for ri in 0..<3 {
            let stepIdx = ri + 1
            let rd = lzsWattsToDeg(-toDouble(stepIdx) * 500.0)
            let isEnd = stepIdx == 3
            canvas.drawLine(
                x1: lzsAngleX(cx, isEnd ? majorInnerR : minorInnerR, rd),
                y1: lzsAngleY(cy, isEnd ? majorInnerR : minorInnerR, rd),
                x2: lzsAngleX(cx, outerTickR, rd),
                y2: lzsAngleY(cy, outerTickR, rd),
                color: rgba(46.0, 238.0, 218.0, isEnd ? 0.95 : 0.65),
                width: mLine(m, isEnd ? 2.4 : 1.5), cap: DashLineCap.butt
            )
        }
        canvas.drawText(
            text: "-1.5",
            x: lzsAngleX(cx, labelR * 1.03, lzsRegenMinDeg + 4.0),
            y: lzsAngleY(cy, labelR * 1.03, lzsRegenMinDeg + 4.0) + labelPt * 0.34,
            size: labelPt * 0.82, weight: DashFontWeight.bold,
            color: rgba(56.0, 240.0, 222.0), align: DashTextAlign.center, monoDigits: true
        )
        for step in 0..<37 {
            let kwVal = toDouble(step) * 0.2
            let deg = lzsWattsToDeg(kwVal * 1000.0)
            let isMajor = step % 5 == 0
            let isLongTick = isMajor || step == 36
            let isMid = step % 5 == 2
            let inRed = kwVal >= 4.4
            let tickCol: DashColor
            if step == 0 {
                tickCol = withAlpha(gearHighlight, 0.98)
            } else if inRed || (isSportMode && kwVal >= 3.0) {
                tickCol = withAlpha(isSportMode ? gearPrimary : rgba(255.0, 72.0, 84.0), isLongTick ? 0.98 : 0.62)
            } else {
                tickCol = withAlpha(mixColor(rgba(226.0, 236.0, 248.0), gearHighlight, 0.45), isMajor ? 0.96 : (isMid ? 0.48 : 0.28))
            }
            let rIn = isLongTick ? majorInnerR : minorInnerR
            canvas.drawLine(
                x1: lzsAngleX(cx, rIn, deg), y1: lzsAngleY(cy, rIn, deg),
                x2: lzsAngleX(cx, outerTickR, deg), y2: lzsAngleY(cy, outerTickR, deg),
                color: tickCol, width: mLine(m, isLongTick ? 2.6 : 1.4), cap: DashLineCap.butt
            )
            if isMajor {
                let numInt = step / 5
                let isAccentNum = isSportMode ? (numInt >= 3) : (numInt >= 5)
                let numCol = isAccentNum ? gearPrimary : (numInt == 0 ? gearHighlight : mixColor(lzsPalette.textPrimary, gearHighlight, 0.28))
                let numGlow: DashColor? = isAccentNum ? withAlpha(gearPrimary, 0.55) : nil
                canvas.drawText(
                    text: "\(numInt)",
                    x: lzsAngleX(cx, labelR, deg),
                    y: lzsAngleY(cy, labelR, deg) + labelPt * 0.35,
                    size: labelPt, weight: DashFontWeight.heavy,
                    color: numCol, align: DashTextAlign.center, monoDigits: true, glowColor: numGlow
                )
            }
        }
    } else {
        for gi in 0..<21 {
            let deg = lzsZeroDeg + toDouble(gi) * 11.25
            let isMajor = gi % 4 == 0
            let gVal = toDouble(gi) * 0.05
            let inRed = gVal >= 0.65
            let tickCol = inRed ? rgba(255.0, 62.0, 76.0, isMajor ? 0.96 : 0.55) : withAlpha(gearHighlight, isMajor ? 0.92 : 0.32)
            canvas.drawLine(
                x1: lzsAngleX(cx, isMajor ? majorInnerR : minorInnerR, deg),
                y1: lzsAngleY(cy, isMajor ? majorInnerR : minorInnerR, deg),
                x2: lzsAngleX(cx, outerTickR, deg),
                y2: lzsAngleY(cy, outerTickR, deg),
                color: tickCol, width: mLine(m, isMajor ? 2.5 : 1.4), cap: DashLineCap.butt
            )
            if isMajor {
                let lbl = gi == 0 ? "0" : fmt1(gVal)
                canvas.drawText(
                    text: lbl,
                    x: lzsAngleX(cx, labelR, deg),
                    y: lzsAngleY(cy, labelR, deg) + labelPt * 0.35,
                    size: labelPt * 0.86, weight: DashFontWeight.bold,
                    color: inRed ? rgba(255.0, 84.0, 92.0) : lzsPalette.textPrimary,
                    align: DashTextAlign.center, monoDigits: true
                )
            }
        }
    }

    // 6. Peak-Hold Marker & Blade Needle
    if hasPower && peakPowerW > 220.0 {
        let peakDeg = lzsWattsToDeg(peakPowerW)
        drawLzsPeakMarker(canvas: canvas, cx: cx, cy: cy, outerR: outerTickR + mPx(m, 2.0), deg: peakDeg, size: dMax(6.0, r * 0.036), color: lzsPowerColor(peakPowerW, gearMode))
    }
    drawLzsBladeNeedle(canvas: canvas, m: m, cx: cx, cy: cy, outerR: trackR + trackW * 0.95, innerR: trackR - trackW * 1.15, deg: needleDeg, accent: accent)

    // 7. Inner Precision Ring + DISTINCT MODE-COLORED INNER DIAL BACKLIGHT!
    let innerR = r * 0.565
    let innerFillA: Double
    if isSportMode {
        innerFillA = 0.40 + 0.10 * idleBreath + (isSportShiftAnim ? 0.24 * (1.0 - dClamp(shiftElapsed / 0.8, 0.0, 1.0)) : 0.0)
    } else if gearMode == 2 {
        innerFillA = 0.22 + 0.05 * idleBreath + 0.14 * shiftPulse
    } else if gearMode == 1 {
        innerFillA = 0.18 + 0.04 * idleBreath + 0.14 * shiftPulse
    } else {
        innerFillA = 0.08 + 0.16 * redlineRatio
    }
    canvas.drawRadialGradient(
        cx: cx, cy: cy, radius: innerR,
        colors: [
            withAlpha(gearPrimary, innerFillA * 0.52),
            withAlpha(gearSecondary, innerFillA * 0.34),
            withAlpha(gearPrimary, innerFillA)
        ],
        locations: [0.0, 0.64, 1.0]
    )

    let innerRingCol = nitroMix > 0.05
        ? withAlpha(nitroPrimary, 0.84)
        : withAlpha(gearPrimary, isSportMode ? (0.92 + 0.08 * idleBreath) : (0.76 + 0.22 * shiftPulse))
    canvas.drawArc(
        cx: cx, cy: cy, radius: innerR,
        startDeg: 0.0, endDeg: 360.0,
        color: innerRingCol,
        lineWidth: mLine(m, isSportMode ? 3.0 : 2.2),
        cap: DashLineCap.butt
    )
    canvas.drawArc(
        cx: cx, cy: cy, radius: innerR - mPx(m, 4.5),
        startDeg: 210.0, endDeg: 330.0,
        color: withAlpha(gearHighlight, isSportMode ? 0.78 : 0.48),
        lineWidth: mLine(m, 1.8), cap: DashLineCap.round
    )

    // 8. Center Speed Readout + Top Mode Crest ("ECO · kW" / "STREET · kW" / "ZEEHO SPORT")
    let powerLabelSize = dClamp(r * 0.084, 11.0, 16.5)
    let powerLabelY = cy - innerR * 0.70
    let kmhSize = dClamp(r * 0.10, 12.0, 21.0)
    let kmhY = cy + innerR * 0.84
    let speedText = dashboardSpeedText(s)
    let digitCount = strLen(speedText)
    let baseSpeedPt = digitCount >= 3 ? r * 0.53 : r * 0.80
    let speedPt = dClamp(baseSpeedPt, mSp(m, 64.0), mSp(m, 165.0))
    let speedCenterY = ((powerLabelY + powerLabelSize * 0.355) + (kmhY - kmhSize * 0.355) - speedPt * 0.015) * 0.5
    let speedGlow: DashColor? = nitroMix > 0.05
        ? withAlpha(nitroPrimary, 0.48 * nitroMix)
        : withAlpha(gearPrimary, isSportMode ? 0.52 : (gearMode == 2 ? 0.26 : 0.22))

    let topDialLabel: String
    if gearMode == 3 {
        topDialLabel = "ZEEHO SPORT"
    } else if gearMode == 2 {
        topDialLabel = "STREET · kW"
    } else if gearMode == 1 {
        topDialLabel = "ECO · kW"
    } else if gearMode == -1 {
        topDialLabel = "REVERSE"
    } else {
        topDialLabel = hasPower ? "POWER · kW" : "ACCEL · G"
    }
    canvas.drawText(
        text: topDialLabel,
        x: cx, y: powerLabelY,
        size: powerLabelSize, weight: DashFontWeight.heavy,
        color: gearHighlight, align: DashTextAlign.center,
        kern: isSportMode ? 1.5 : 1.1,
        glowColor: withAlpha(gearPrimary, isSportMode ? 0.75 : 0.42)
    )

    canvas.drawText(
        text: speedText,
        x: cx, y: speedCenterY,
        size: speedPt, weight: DashFontWeight.heavy,
        color: lzsPalette.textPrimary, align: DashTextAlign.center,
        monoDigits: true, glowColor: speedGlow
    )

    canvas.drawText(
        text: "km/h",
        x: cx, y: kmhY,
        size: kmhSize, weight: DashFontWeight.bold,
        color: gearHighlight, align: DashTextAlign.center
    )

    // 9. 6 O'Clock Sculpted Mode Keystone ("ECO" / "STREET" / "ZEEHO Sport")
    drawLzsSixOClockKeystone(
        canvas: canvas, m: m,
        cx: cx, cy: cy + r * 0.77, r: r,
        gearMode: gearMode, gearPrimary: gearPrimary, gearHighlight: gearHighlight,
        isShiftAnim: isShiftAnim, isSportShiftAnim: isSportShiftAnim,
        shiftElapsed: shiftElapsed, shiftPulse: shiftPulse, idleBreath: idleBreath
    )
}

// MARK: - 6 O'Clock Sculpted Mode Keystone (Eco / Street / ZEEHO Sport) with Overshoot Unfold & Dual Specular Glint

private func drawLzsSixOClockKeystone(
    canvas: DashCanvas,
    m: DashScaleMetrics,
    cx: Double,
    cy: Double,
    r: Double,
    gearMode: Int,
    gearPrimary: DashColor,
    gearHighlight: DashColor,
    isShiftAnim: Bool,
    isSportShiftAnim: Bool,
    shiftElapsed: Double,
    shiftPulse: Double,
    idleBreath: Double
) {
    let isSportMode = gearMode == 3
    let badgeH = dClamp(r * (isSportMode ? 0.162 : 0.150), 25.0, 36.0)
    let targetW: Double
    if isSportMode {
        targetW = dClamp(r * 0.84, 148.0, 192.0)
    } else if gearMode == 2 {
        targetW = dClamp(r * 0.62, 108.0, 140.0)
    } else {
        targetW = dClamp(r * 0.54, 94.0, 124.0)
    }

    // Overshoot bounce unfold on mode switch (25% -> 108% -> 100%)
    var unfold = 1.0
    if isShiftAnim && shiftElapsed < 0.50 {
        let ut = smoothstep(dClamp((shiftElapsed - 0.04) / 0.36, 0.0, 1.0))
        let bounce = dSin(ut * 3.14159265) * (isSportMode ? 0.12 : 0.07)
        unfold = dLerp(0.26, 1.0, ut) + bounce
    }
    let w = targetW * unfold
    let halfW = w * 0.5
    let halfH = badgeH * 0.5
    let skew = badgeH * 0.26

    let body = DashPath()
    body.moveTo(cx - halfW + skew, cy - halfH)
    body.lineTo(cx + halfW + skew * 0.45, cy - halfH)
    body.lineTo(cx + halfW - skew, cy + halfH)
    body.lineTo(cx - halfW - skew * 0.45, cy + halfH)
    body.close()

    let fillCol: DashColor
    if gearMode == 3 {
        fillCol = rgba(32.0, 7.0, 14.0, 0.96)
    } else if gearMode == 2 {
        fillCol = rgba(28.0, 18.0, 5.0, 0.95)
    } else if gearMode == 1 {
        fillCol = rgba(5.0, 24.0, 22.0, 0.95)
    } else {
        fillCol = rgba(12.0, 16.0, 24.0, 0.92)
    }
    canvas.fillPath(path: body, color: fillCol)
    canvas.strokePath(
        path: body,
        color: withAlpha(gearPrimary, dMin(1.0, 0.86 + 0.14 * idleBreath)),
        lineWidth: mLine(m, isSportMode ? 2.4 : 1.9),
        cap: DashLineCap.round, join: DashLineJoin.miter
    )

    // Left Solid Mode-Colored Angled Number Block ("1" / "2" / "3" / "R" / "N")
    let blockW = badgeH * 0.96
    let crest = DashPath()
    crest.moveTo(cx - halfW + skew, cy - halfH)
    crest.lineTo(cx - halfW + skew + blockW, cy - halfH)
    crest.lineTo(cx - halfW + blockW - skew * 0.45, cy + halfH)
    crest.lineTo(cx - halfW - skew * 0.45, cy + halfH)
    crest.close()
    canvas.fillPath(path: crest, color: withAlpha(gearPrimary, 0.96))

    let numLabel: String
    let modeLabel: String
    if gearMode == 3 {
        numLabel = "3"
        modeLabel = "ZEEHO Sport"
    } else if gearMode == 2 {
        numLabel = "2"
        modeLabel = "STREET"
    } else if gearMode == 1 {
        numLabel = "1"
        modeLabel = "ECO"
    } else if gearMode == -1 {
        numLabel = "R"
        modeLabel = "REV"
    } else {
        numLabel = "N"
        modeLabel = "READY"
    }

    let numTextCol = (gearMode == 1 || gearMode == 2) ? rgba(8.0, 12.0, 16.0) : rgba(255.0, 255.0, 255.0)
    canvas.drawText(
        text: numLabel,
        x: cx - halfW + blockW * 0.5 + skew * 0.22,
        y: cy + mPx(m, 0.5),
        size: badgeH * 0.58, weight: DashFontWeight.heavy,
        color: numTextCol, align: DashTextAlign.center, monoDigits: true
    )

    let textAlpha = isShiftAnim ? smoothstep(dClamp((shiftElapsed - 0.10) / 0.22, 0.0, 1.0)) : 1.0
    canvas.drawText(
        text: modeLabel,
        x: cx + blockW * 0.46,
        y: cy + mPx(m, 0.5),
        size: badgeH * (isSportMode ? 0.46 : 0.50),
        weight: DashFontWeight.heavy,
        color: withAlpha(isSportMode ? rgba(255.0, 252.0, 254.0) : gearHighlight, textAlpha),
        align: DashTextAlign.center,
        skew: -0.14,
        kern: isSportMode ? 0.6 : 1.2,
        glowColor: withAlpha(gearPrimary, (isSportMode ? 0.65 : 0.35) * textAlpha)
    )

    // Dual White-Hot Specular Glints Sweeping Across Badge on Switch (0.24s .. 0.98s)
    if isShiftAnim && shiftElapsed >= 0.24 && shiftElapsed <= 0.98 {
        let gt = smoothstep(dClamp((shiftElapsed - 0.24) / 0.56, 0.0, 1.0))
        let gx = (cx - halfW) + w * gt
        let gFade = (1.0 - gt) * dMin(1.0, gt * 4.5)
        canvas.drawLine(
            x1: gx - skew * 0.85, y1: cy + halfH - 2.0,
            x2: gx + skew * 1.15, y2: cy - halfH + 2.0,
            color: rgba(255.0, 255.0, 255.0, 0.92 * gFade),
            width: mLine(m, isSportShiftAnim ? 5.2 : 3.8), cap: DashLineCap.round
        )
    }
}

private func drawLzsPeakMarker(
    canvas: DashCanvas,
    cx: Double, cy: Double, outerR: Double, deg: Double, size: Double, color: DashColor
) {
    let tipR = outerR - size * 0.35
    let baseR = outerR + size * 0.85
    let spreadDeg = 2.6
    let p = DashPath()
    p.moveTo(lzsAngleX(cx, tipR, deg), lzsAngleY(cy, tipR, deg))
    p.lineTo(lzsAngleX(cx, baseR, deg - spreadDeg), lzsAngleY(cy, baseR, deg - spreadDeg))
    p.lineTo(lzsAngleX(cx, baseR, deg + spreadDeg), lzsAngleY(cy, baseR, deg + spreadDeg))
    p.close()
    canvas.fillPath(path: p, color: lightenColor(color, 0.25))
    canvas.strokePath(path: p, color: rgba(255.0, 255.0, 255.0, 0.78), lineWidth: 1.4, cap: DashLineCap.round, join: DashLineJoin.miter)
}

private func drawLzsBladeNeedle(
    canvas: DashCanvas,
    m: DashScaleMetrics,
    cx: Double, cy: Double, outerR: Double, innerR: Double, deg: Double, accent: DashColor
) {
    let rad = deg * lzsDegToRad
    let perpX = -dSin(rad)
    let perpY = dCos(rad)
    let tipX = lzsAngleX(cx, outerR, deg)
    let tipY = lzsAngleY(cy, outerR, deg)
    let tailX = lzsAngleX(cx, innerR, deg)
    let tailY = lzsAngleY(cy, innerR, deg)
    let halfBase = dMax(5.0, (outerR - innerR) * 0.22)
    let halfTip = dMax(1.6, halfBase * 0.30)

    let outline = DashPath()
    outline.moveTo(tipX + perpX * halfTip * 1.6, tipY + perpY * halfTip * 1.6)
    outline.lineTo(tailX + perpX * halfBase * 1.45, tailY + perpY * halfBase * 1.45)
    outline.lineTo(tailX - perpX * halfBase * 1.45, tailY - perpY * halfBase * 1.45)
    outline.lineTo(tipX - perpX * halfTip * 1.6, tipY - perpY * halfTip * 1.6)
    outline.close()
    canvas.fillPath(path: outline, color: rgba(2.0, 4.0, 8.0, 0.65))

    canvas.drawLine(
        x1: tailX, y1: tailY, x2: tipX, y2: tipY,
        color: withAlpha(accent, 0.64),
        width: halfBase * 3.6, cap: DashLineCap.round
    )

    let blade = DashPath()
    blade.moveTo(tipX + perpX * halfTip, tipY + perpY * halfTip)
    blade.lineTo(tailX + perpX * halfBase, tailY + perpY * halfBase)
    blade.lineTo(tailX - perpX * halfBase, tailY - perpY * halfBase)
    blade.lineTo(tipX - perpX * halfTip, tipY - perpY * halfTip)
    blade.close()
    canvas.fillPath(path: blade, color: rgba(252.0, 253.0, 255.0))

    canvas.drawLine(
        x1: tailX, y1: tailY, x2: tipX, y2: tipY,
        color: lightenColor(accent, 0.60),
        width: mLine(m, 3.0), cap: DashLineCap.round
    )
    canvas.fillCircle(cx: tipX, cy: tipY, radius: halfTip * 1.8, color: withAlpha(lightenColor(accent, 0.50), 0.94))
    canvas.fillCircle(cx: tipX, cy: tipY, radius: halfTip * 0.85, color: rgba(255.0, 255.0, 255.0, 0.98))
}

// MARK: - Left Telemetry Wing

private func drawLzsLeftWing(
    canvas: DashCanvas,
    work: DashRect,
    m: DashScaleMetrics,
    ctx: DashThemeContext,
    dialCx: Double,
    dialCy: Double,
    dialR: Double,
    alpha: Double,
    phase: Double,
    gearMode: Int,
    gearColor: DashColor,
    gearHighlight: DashColor,
    tpmsReserveH: Double
) {
    let s = ctx.s
    let aSrc = alpha * smoothstep(dClamp((phase - 0.10) / 0.35, 0.0, 1.0))
    let aMain = alpha * smoothstep(dClamp((phase - 0.25) / 0.35, 0.0, 1.0))
    let aFoot = alpha * smoothstep(dClamp((phase - 0.42) / 0.35, 0.0, 1.0))
    let slideDx = (1.0 - alpha) * mWx(m, 34.0)
    let xLeft = work.minX + mWx(m, 26.0) + slideDx
    let maxRight = dialCx - dialR * 1.14
    let colW = dMax(mWx(m, 140.0), maxRight - xLeft)

    let src = sourceIndicator(s: s, darkStyle: true)
    let srcLabel: String
    if s.telemetrySource == TelemetrySource.externalController && s.batterySourceKind == BatterySourceKind.smartBMS {
        srcLabel = "CTRL · BMS"
    } else if s.telemetrySource == TelemetrySource.externalController {
        srcLabel = "CTRL LIVE"
    } else if s.batterySourceKind == BatterySourceKind.smartBMS {
        srcLabel = "BMS LIVE"
    } else {
        srcLabel = src.label
    }
    let topY = work.minY + mHy(m, 26.0)
    canvas.fillCircle(cx: xLeft + mPx(m, 5.0), cy: topY - mPx(m, 4.0), radius: mPx(m, 4.5), color: withAlpha(gearColor, 0.95 * aSrc))
    canvas.drawText(
        text: srcLabel,
        x: xLeft + mPx(m, 16.0), y: topY,
        size: mSp(m, 13.5), weight: DashFontWeight.bold,
        color: withAlpha(gearHighlight, 0.92 * aSrc),
        align: DashTextAlign.left, kern: 0.8
    )

    let blockMidY = dialCy - mHy(m, 8.0)
    if ctx.battery.hasData {
        let pct = ctx.battery.percent ?? 0
        let pctColor: DashColor
        if pct <= 15 {
            pctColor = lzsPalette.accentDanger
        } else if pct <= 30 {
            pctColor = lzsPalette.accentSecondary
        } else {
            pctColor = lzsPalette.accentPrimary
        }

        canvas.drawText(
            text: "BATTERY",
            x: xLeft, y: blockMidY - mHy(m, 56.0),
            size: mSp(m, 13.0), weight: DashFontWeight.bold,
            color: withAlpha(mixColor(lzsPalette.textMuted, gearHighlight, 0.40), 0.95 * aMain),
            align: DashTextAlign.left, kern: 1.2
        )
        canvas.drawText(
            text: ctx.battery.percentText,
            x: xLeft, y: blockMidY - mHy(m, 12.0),
            size: mSp(m, 46.0), weight: DashFontWeight.heavy,
            color: withAlpha(pctColor, aMain),
            align: DashTextAlign.left, monoDigits: true
        )

        let barW = dMin(colW, mWx(m, 186.0))
        let barH = mHy(m, 13.0)
        let barY = blockMidY + mHy(m, 14.0)
        let gap = mWx(m, 4.0)
        let segW = (barW - gap * 9.0) / 10.0
        let skewPx = mWx(m, 3.2)
        let litCount = iClamp(roundInt(toDouble(pct) / 10.0), 0, 10)

        for i in 0..<10 {
            let sx = xLeft + toDouble(i) * (segW + gap)
            let isLit = i < litCount
            let segCol: DashColor
            if !isLit {
                segCol = rgba(42.0, 50.0, 64.0, 0.62 * aMain)
            } else if i < 2 {
                segCol = withAlpha(lzsPalette.accentDanger, aMain)
            } else if i < 4 {
                segCol = withAlpha(lzsPalette.accentSecondary, aMain)
            } else {
                segCol = withAlpha(lzsPalette.accentPrimary, aMain)
            }
            let p = DashPath()
            p.moveTo(sx + skewPx, barY)
            p.lineTo(sx + segW + skewPx, barY)
            p.lineTo(sx + segW, barY + barH)
            p.lineTo(sx, barY + barH)
            p.close()
            canvas.fillPath(path: p, color: segCol)
            if isLit {
                canvas.drawLine(
                    x1: sx + skewPx + 1.0, y1: barY + 1.5,
                    x2: sx + segW + skewPx - 1.0, y2: barY + 1.5,
                    color: rgba(255.0, 255.0, 255.0, 0.34 * aMain),
                    width: 1.5, cap: DashLineCap.butt
                )
            }
        }

        if let vt = ctx.battery.voltageText {
            canvas.drawText(
                text: vt,
                x: xLeft, y: barY + barH + mHy(m, 38.0),
                size: mSp(m, 32.0), weight: DashFontWeight.heavy,
                color: withAlpha(mixColor(rgba(255.0, 200.0, 88.0), gearHighlight, gearMode == 3 ? 0.35 : 0.20), aMain),
                align: DashTextAlign.left, monoDigits: true
            )
        } else if let rng = s.vehicleRangeKm {
            canvas.drawText(
                text: "EST \(fmt0(rng)) km",
                x: xLeft, y: barY + barH + mHy(m, 36.0),
                size: mSp(m, 24.0), weight: DashFontWeight.bold,
                color: withAlpha(gearColor, aMain),
                align: DashTextAlign.left, monoDigits: true
            )
        }
    } else {
        canvas.drawText(
            text: "MAX SPEED",
            x: xLeft, y: blockMidY - mHy(m, 44.0),
            size: mSp(m, 13.0), weight: DashFontWeight.bold,
            color: withAlpha(lzsPalette.textMuted, 0.95 * aMain),
            align: DashTextAlign.left, kern: 1.2
        )
        canvas.drawText(
            text: "\(fmt0(s.maxSpeedKmh)) km/h",
            x: xLeft, y: blockMidY + mHy(m, 2.0),
            size: mSp(m, 34.0), weight: DashFontWeight.heavy,
            color: withAlpha(gearColor, aMain),
            align: DashTextAlign.left, monoDigits: true
        )
    }

    let footY = work.maxY - tpmsReserveH - mHy(m, 18.0)
    let avgText: String
    if let rng = s.vehicleRangeKm, ctx.battery.voltageText != nil {
        avgText = "RNG \(fmt0(rng))km · AVG \(fmt1(s.avgSpeedKmh))"
    } else {
        avgText = "AVG  \(fmt1(s.avgSpeedKmh)) km/h"
    }
    canvas.drawText(
        text: avgText,
        x: xLeft, y: footY,
        size: mSp(m, 17.5), weight: DashFontWeight.bold,
        color: withAlpha(mixColor(lzsPalette.textSecondary, gearHighlight, 0.32), 0.94 * aFoot),
        align: DashTextAlign.left, monoDigits: true
    )
}

// MARK: - Right Telemetry Wing

private func drawLzsRightWing(
    canvas: DashCanvas,
    work: DashRect,
    m: DashScaleMetrics,
    ctx: DashThemeContext,
    dialCx: Double,
    dialCy: Double,
    dialR: Double,
    awakeEase: Double,
    phase: Double,
    navEase: Double,
    hasPower: Bool,
    smoothWatts: Double,
    smoothG: Double,
    accent: DashColor,
    gearColor: DashColor,
    gearHighlight: DashColor,
    tpmsReserveH: Double
) {
    let s = ctx.s
    let aClock = awakeEase * smoothstep(dClamp((phase - 0.35) / 0.35, 0.0, 1.0))
    let aPower = awakeEase * smoothstep(dClamp((phase - 0.48) / 0.35, 0.0, 1.0))
    let aFootScale = smoothstep(dClamp((phase - 0.62) / 0.35, 0.0, 1.0))
    let slideDx = (1.0 - awakeEase) * mWx(m, 34.0)
    let xRight = work.maxX - mWx(m, 26.0) - slideDx
    let minLeft = dialCx + dialR * 1.12
    let colW = dMax(mWx(m, 118.0), xRight - minLeft)

    let topY = work.minY + mHy(m, 30.0)
    canvas.drawText(
        text: snapshotClockText(s),
        x: xRight, y: topY,
        size: mSp(m, 27.0), weight: DashFontWeight.heavy,
        color: withAlpha(lzsPalette.textPrimary, 0.96 * aClock),
        align: DashTextAlign.right, monoDigits: true
    )
    canvas.drawText(
        text: "TRIP \(fmt1(s.displayedTripDistanceKm)) km",
        x: xRight, y: topY + mHy(m, 26.0),
        size: mSp(m, 14.5), weight: DashFontWeight.bold,
        color: withAlpha(gearHighlight, 0.92 * aClock),
        align: DashTextAlign.right, monoDigits: true
    )

    let isCompactNav = navEase > 0.35
    let pwrPt = dLerp(mSp(m, 40.0), mSp(m, 31.0), navEase)
    let unitPt = pwrPt * 0.54
    let curPt = dLerp(mSp(m, 31.0), mSp(m, 25.0), navEase)

    var hasCurrent = false
    var currentAmps = 0.0
    if hasPower {
        if let volts = ctx.battery.voltageVolts {
            if volts >= 10.0 {
                hasCurrent = true
                currentAmps = smoothWatts / volts
            }
        }
    }

    let midY = dialCy - mHy(m, 4.0)
    let headerText: String
    if !hasPower {
        headerText = "LONG-G"
    } else if smoothWatts < -40.0 {
        headerText = "REGEN"
    } else {
        headerText = "OUTPUT"
    }

    let pwrNumY = hasCurrent ? (midY - mHy(m, 14.0)) : (midY + mHy(m, 12.0))
    canvas.drawText(
        text: headerText,
        x: xRight, y: pwrNumY - pwrPt * 1.05,
        size: mSp(m, 13.0), weight: DashFontWeight.bold,
        color: withAlpha(mixColor(lzsPalette.textMuted, gearHighlight, 0.45), 0.95 * aPower),
        align: DashTextAlign.right, kern: 1.2
    )

    let mainNumText = hasPower ? "\(roundInt(smoothWatts))" : fmtSigned2(smoothG)
    let mainUnitText = hasPower ? "W" : "G"
    let unitOffset = mWx(m, isCompactNav ? 24.0 : 30.0)
    let brightMainCol = lightenColor(accent, 0.22)
    canvas.drawText(
        text: mainUnitText,
        x: xRight, y: pwrNumY,
        size: unitPt, weight: DashFontWeight.bold,
        color: withAlpha(accent, 0.88 * aPower),
        align: DashTextAlign.right
    )
    canvas.drawText(
        text: mainNumText,
        x: xRight - unitOffset, y: pwrNumY,
        size: pwrPt, weight: DashFontWeight.heavy,
        color: withAlpha(brightMainCol, aPower),
        align: DashTextAlign.right, monoDigits: true,
        glowColor: withAlpha(accent, 0.36 * aPower)
    )

    if hasCurrent {
        let divY = midY + mHy(m, 6.0)
        let divW = dMin(colW, mWx(m, 176.0))
        canvas.fillLinearGradient(
            rect: DashRect(x: xRight - divW, y: divY, width: divW, height: mLine(m, 1.8)),
            x1: xRight - divW, y1: divY, x2: xRight, y2: divY,
            colors: [withAlpha(accent, 0.0), withAlpha(gearHighlight, 0.72 * aPower), withAlpha(accent, 0.28 * aPower)],
            locations: [0.0, 0.65, 1.0]
        )

        let curCol = mixColor(lzsPalette.textSecondary, accent, 0.58)
        let curY = divY + mHy(m, 38.0)
        canvas.drawText(
            text: "A",
            x: xRight, y: curY,
            size: curPt * 0.60, weight: DashFontWeight.bold,
            color: withAlpha(curCol, 0.85 * aPower),
            align: DashTextAlign.right
        )
        canvas.drawText(
            text: fmt1(currentAmps),
            x: xRight - mWx(m, isCompactNav ? 20.0 : 25.0), y: curY,
            size: curPt, weight: DashFontWeight.bold,
            color: withAlpha(curCol, 0.96 * aPower),
            align: DashTextAlign.right, monoDigits: true
        )
    }

    let footAlpha = awakeEase * aFootScale * (1.0 - navEase * 0.85)
    if footAlpha > 0.04 {
        let footY = work.maxY - tpmsReserveH - mHy(m, 18.0)
        let footText = hasPower
            ? "PK \(roundInt(s.peakPowerWatts))W · MAX \(roundInt(s.maxSpeedKmh))"
            : "AVG \(fmt1(s.avgSpeedKmh)) · MAX \(roundInt(s.maxSpeedKmh))"
        canvas.drawText(
            text: footText,
            x: xRight, y: footY,
            size: mSp(m, 17.0), weight: DashFontWeight.bold,
            color: withAlpha(mixColor(lzsPalette.textSecondary, gearHighlight, 0.30), 0.92 * footAlpha),
            align: DashTextAlign.right, monoDigits: true
        )
    }
}

// MARK: - Dedicated Nitro Entry

public func drawLfaZeehoSportNitro(
    canvas: DashCanvas,
    ctx: NitroEffectContext
) {
    let mix = dClamp(ctx.fx.activeMix, 0.0, 1.0)
    if mix <= 0.01 { return }

    let sp = ctx.screen
    let m = ctx.metrics
    let s = ctx.s
    let primary = lzsNitroPrimaryColor(ctx.scheme, ctx.fx.effectTime)
    let secondary = lzsNitroSecondaryColor(ctx.scheme, ctx.fx.effectTime)

    let flash = dClamp(ctx.fx.ignitionFlash, 0.0, 1.0)
    if flash > 0.02 {
        canvas.drawRadialGlow(
            cx: sp.width * 0.5, cy: sp.height * 0.5,
            radius: dMax(sp.width, sp.height) * 0.65,
            innerColor: withAlpha(lightenColor(primary, 0.55), 0.26 * flash),
            outerColor: withAlpha(primary, 0.0)
        )
    }

    let navEase = smoothstep(ctx.reactiveFX.navMix)
    let workW = sp.width - sp.leftInset - sp.rightInset
    let workH = sp.height - sp.topInset - sp.bottomInset
    let hasTPMS = s.tirePressure.hasSamples
    let tpmsReserveH = hasTPMS ? mHy(m, 26.0) : 0.0
    let baseR = dMin((workH - tpmsReserveH) * 0.455, workW * 0.228)
    let dialR = dLerp(baseR, baseR * 0.90, navEase)
    let dialCx = dLerp(sp.leftInset + workW * 0.5, sp.leftInset + workW * 0.605, navEase)
    let dialCy = sp.topInset + (workH - tpmsReserveH) * 0.50 + mHy(m, 4.0)

    let pulse = 0.65 + 0.35 * dSin(ctx.fx.effectTime * 14.0)
    canvas.drawArc(
        cx: dialCx, cy: dialCy, radius: dialR * 1.022,
        startDeg: 0.0, endDeg: 360.0,
        color: withAlpha(primary, 0.48 * mix * pulse),
        lineWidth: mLine(m, 2.8), cap: DashLineCap.butt
    )

    let tankFrac = dClamp(s.nitro.levelPercent / 100.0, 0.0, 1.0)
    let tankR = dialR * 0.875
    canvas.drawArc(
        cx: dialCx, cy: dialCy, radius: tankR,
        startDeg: 58.0, endDeg: 122.0,
        color: rgba(42.0, 48.0, 62.0, 0.78 * mix),
        lineWidth: mLine(m, 5.2), cap: DashLineCap.round
    )
    if tankFrac > 0.01 {
        let halfSpan = 32.0 * tankFrac
        let a0 = 90.0 - halfSpan
        let a1 = 90.0 + halfSpan
        canvas.drawArc(
            cx: dialCx, cy: dialCy, radius: tankR,
            startDeg: a0, endDeg: a1,
            color: withAlpha(secondary, 0.48 * mix),
            lineWidth: mLine(m, 8.6), cap: DashLineCap.round
        )
        canvas.drawArc(
            cx: dialCx, cy: dialCy, radius: tankR,
            startDeg: a0, endDeg: a1,
            color: withAlpha(lightenColor(primary, 0.42), 0.96 * mix),
            lineWidth: mLine(m, 4.6), cap: DashLineCap.round
        )
    }
}
