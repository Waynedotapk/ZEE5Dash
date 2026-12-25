// Copyright (c) 2026 RideSafe Wayne & ZEE5Dash Contributors
// Custom Lexus LFA Sliding-Bezel Gear-Reactive Showcase Theme — ZEEHO AE5i (1024x480)
// 3-Gear Full-Cluster Color Engine: Gear 1 Ice Cyan / Gear 2 Amber Gold / Gear 3 ZEEHO-Sport Crimson

import Foundation

// @ninebot-theme
// id: lfa_zeeho_sport
// name: LFA 机械滑环 · ZEEHO-Sport
// shortTag: ZEEHO-Sport
// subtitle: 三档全表变色 · 3档 ZEEHO-Sport 狂暴展开特效 · 续航直显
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
    bgPrimary: rgba(7.0, 9.0, 13.0),
    surfaceFill: rgba(15.0, 19.0, 27.0),
    surfaceStroke: rgba(148.0, 184.0, 218.0, 0.30),
    trackFill: rgba(34.0, 42.0, 56.0),
    textPrimary: rgba(246.0, 249.0, 255.0),
    textSecondary: rgba(186.0, 198.0, 216.0),
    textMuted: rgba(118.0, 132.0, 152.0),
    accentPrimary: rgba(56.0, 189.0, 248.0),
    accentSecondary: rgba(255.0, 176.0, 32.0),
    accentWarn: rgba(255.0, 107.0, 26.0),
    accentDanger: rgba(255.0, 42.0, 68.0),
    accentRegen: rgba(36.0, 226.0, 146.0)
)

// MARK: - 3-Gear Resolution & Full-Cluster Color Engine (No Gear 4+)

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
    if gearMode == 1 { return rgba(56.0, 189.0, 248.0) }   // 1档: 冰川电光蓝
    if gearMode == 2 { return rgba(255.0, 176.0, 32.0) }   // 2档: 流光琥珀金
    if gearMode == 3 { return rgba(255.0, 42.0, 68.0) }    // 3档: ZEEHO-Sport 炽焰绯红
    if gearMode == -1 { return rgba(255.0, 107.0, 26.0) }  // R档: 警示琥珀橙
    return rgba(148.0, 163.0, 184.0)                       // N/待命: 拉丝冷钛银
}

private func lzsGearHighlightColor(_ gearMode: Int) -> DashColor {
    if gearMode == 1 { return rgba(154.0, 228.0, 255.0) }
    if gearMode == 2 { return rgba(255.0, 224.0, 118.0) }
    if gearMode == 3 { return rgba(255.0, 128.0, 144.0) }
    if gearMode == -1 { return rgba(255.0, 176.0, 110.0) }
    return rgba(214.0, 224.0, 238.0)
}

private func lzsPowerColor(_ watts: Double, _ gearMode: Int) -> DashColor {
    if watts < -40.0 {
        let rt = dClamp((-watts) / 1500.0, 0.0, 1.0)
        return mixColor(rgba(28.0, 212.0, 136.0), rgba(56.0, 248.0, 174.0), rt)
    }
    let kw = dClamp(watts / 1000.0, 0.0, lzsMaxOutKW)
    let frac = dClamp(kw / 5.4, 0.0, 1.0)
    if gearMode == 1 {
        if kw >= 5.2 {
            return mixColor(rgba(56.0, 189.0, 248.0), rgba(255.0, 62.0, 82.0), dClamp((kw - 5.2) / 2.0, 0.0, 1.0))
        }
        return mixColor(rgba(120.0, 206.0, 255.0), rgba(0.0, 228.0, 248.0), frac)
    }
    if gearMode == 2 {
        if kw >= 5.2 {
            return mixColor(rgba(255.0, 132.0, 24.0), rgba(255.0, 48.0, 66.0), dClamp((kw - 5.2) / 2.0, 0.0, 1.0))
        }
        return mixColor(rgba(255.0, 216.0, 86.0), rgba(255.0, 128.0, 22.0), frac)
    }
    if gearMode == 3 {
        return mixColor(rgba(255.0, 74.0, 88.0), rgba(255.0, 22.0, 56.0), frac)
    }
    if gearMode == -1 {
        return mixColor(rgba(255.0, 148.0, 62.0), rgba(255.0, 86.0, 26.0), frac)
    }
    return mixColor(rgba(162.0, 184.0, 210.0), rgba(112.0, 198.0, 255.0), frac)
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

    // 1. Gear Mode & Multi-Stage ZEEHO-Sport Shift Choreography
    let gearMode = lzsResolveGearMode(ctx)
    let isSportMode = gearMode == 3
    let gearPrimary = lzsGearPrimaryColor(gearMode)
    let gearHighlight = lzsGearHighlightColor(gearMode)

    let shiftElapsed = ctx.fx.gearShiftElapsedSec
    let shiftPulse = dClamp(ctx.fx.gearShiftPulse, 0.0, 1.0)
    let isSportShiftAnim = isSportMode && shiftElapsed >= 0.0 && shiftElapsed < 1.18
    let sportAnimT = isSportShiftAnim ? dClamp(shiftElapsed / 1.18, 0.0, 1.0) : 1.0

    // 2. Telemetry & Smooth Kinematics (Read-Only Host Channels)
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
    // Keep wings awake during Gear 3 ZEEHO-Sport or any active gear display so rider sees full cockpit at rest
    if ctx.effectiveGear.hasData {
        awakeMix = dMax(awakeMix, isSportMode ? 1.0 : 0.88)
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
        ? dMax(0.45, dClamp((smoothWatts - 3600.0) / 3600.0, 0.0, 1.0))
        : dClamp((smoothWatts - 4600.0) / 2600.0, 0.0, 1.0)

    let nitroMix = dClamp(ctx.fx.nitroMix, 0.0, 1.0)
    let nitroScheme = resolveNitroColorScheme(colorId: s.nitro.colorId)
    let nitroPrimary = lzsNitroPrimaryColor(nitroScheme, ctx.fx.ambientPhase)
    let nitroSecondary = lzsNitroSecondaryColor(nitroScheme, ctx.fx.ambientPhase)

    // 3. Fullscreen Backdrop + Subtle Gear-3 Crimson Edge Vignette
    let usedWallpaper = drawThemeBackdrop(canvas: canvas, ctx: ctx, fallbackOuterColor: lzsPalette.bgPrimary)
    if !usedWallpaper {
        let topBg = isSportMode ? rgba(16.0, 8.0, 12.0) : rgba(9.0, 12.0, 18.0)
        canvas.fillLinearGradient(
            rect: DashRect(x: 0.0, y: 0.0, width: sp.width, height: sp.height),
            x1: sp.width * 0.5, y1: 0.0, x2: sp.width * 0.5, y2: sp.height,
            colors: [topBg, rgba(5.0, 7.0, 11.0), topBg],
            locations: [0.0, 0.52, 1.0]
        )
    }

    // 4. AE5i Geometry (1024x480 full-width)
    let navEase = smoothstep(stage.navMixEase)
    let hasTPMS = hasPriorityTirePressure(ctx)
    let tpmsReserveH = hasTPMS ? mHy(m, 26.0) : 0.0
    let availH = work.height - tpmsReserveH
    let baseR = dMin(availH * 0.455, work.width * 0.228)
    let navR = baseR * 0.90
    let dialR = dLerp(baseR, navR, navEase) * dLerp(0.955, 1.0, awakeDial)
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

    // 5. Ambient Cockpit Halo + Gear-3 ZEEHO-Sport Crimson Edge Aura & Shift Shockwaves
    let idleBreath = 0.5 + 0.5 * dSin(ctx.fx.ambientPhase * (isSportMode ? 2.8 : 1.8))
    let haloColor = nitroMix > 0.05 ? mixColor(accentColor, nitroPrimary, nitroMix * 0.85) : gearPrimary
    let baseHaloA = isSportMode ? (0.20 + 0.08 * idleBreath) : (0.12 + 0.05 * idleBreath)
    let haloAlpha = dMin(0.42, baseHaloA + 0.14 * shiftPulse)
    canvas.drawRadialGlow(
        cx: dialCx,
        cy: dialCy,
        radius: dialR * 1.54,
        innerColor: withAlpha(haloColor, haloAlpha),
        outerColor: withAlpha(haloColor, 0.0)
    )

    if isSportMode {
        let edgeW = sp.width * 0.16
        let edgeA = 0.14 + 0.05 * idleBreath + (isSportShiftAnim ? 0.22 * (1.0 - sportAnimT) : 0.0)
        canvas.fillLinearGradient(
            rect: DashRect(x: 0.0, y: 0.0, width: edgeW, height: sp.height),
            x1: 0.0, y1: sp.height * 0.5, x2: edgeW, y2: sp.height * 0.5,
            colors: [rgba(255.0, 28.0, 56.0, edgeA), rgba(255.0, 28.0, 56.0, 0.0)],
            locations: [0.0, 1.0]
        )
        canvas.fillLinearGradient(
            rect: DashRect(x: sp.width - edgeW, y: 0.0, width: edgeW, height: sp.height),
            x1: sp.width, y1: sp.height * 0.5, x2: sp.width - edgeW, y2: sp.height * 0.5,
            colors: [rgba(255.0, 28.0, 56.0, edgeA), rgba(255.0, 28.0, 56.0, 0.0)],
            locations: [0.0, 1.0]
        )
    }

    // Gear-3 ZEEHO-Sport Multi-Stage Entry Shockwaves & Ignition Flash (Under Text!)
    if isSportShiftAnim {
        drawLzsSportShiftUnderlay(
            canvas: canvas,
            sp: sp,
            m: m,
            dialCx: dialCx,
            dialCy: dialCy,
            dialR: dialR,
            elapsedSec: shiftElapsed
        )
    } else if shiftPulse > 0.03 {
        // Refined single-ring color ripple when shifting into Gear 1 / 2 / N / R
        let p = 1.0 - shiftPulse
        let ripR = dialR * (1.03 + p * 0.44)
        canvas.drawArc(
            cx: dialCx, cy: dialCy, radius: ripR,
            startDeg: 0.0, endDeg: 360.0,
            color: withAlpha(gearHighlight, 0.46 * shiftPulse),
            lineWidth: mLine(m, 2.4),
            cap: DashLineCap.butt
        )
    }

    if nitroMix > 0.01 {
        drawLzsNitroUnderlay(
            canvas: canvas,
            sp: sp,
            m: m,
            dialCx: dialCx,
            dialCy: dialCy,
            dialR: dialR,
            mix: nitroMix,
            phase: ctx.fx.ambientPhase,
            primary: nitroPrimary,
            secondary: nitroSecondary
        )
    }

    // 6. Clipped HUD & Telemetry Layers
    canvas.save()
    canvas.clipOutKeepouts()

    // 6A. Mechanical Wing Guides (Color-Synced + Laser Charge Bolts on Gear 3 Entry)
    if awakeGuides > 0.02 {
        drawLzsWingGuides(
            canvas: canvas,
            work: work,
            m: m,
            dialCx: dialCx,
            dialCy: dialCy,
            dialR: dialR,
            awakeEase: awakeGuides,
            navEase: navEase,
            gearColor: gearPrimary,
            gearHighlight: gearHighlight,
            isSportShiftAnim: isSportShiftAnim,
            shiftElapsed: shiftElapsed,
            nitroMix: nitroMix,
            nitroPrimary: nitroPrimary
        )
    }

    // 6B. Optional Amap Navigation Viewport
    if navEase > 0.01 {
        let navPlacement = SlotPlacement(rect: customNavRect, alpha: navEase, scale: 1.0)
        drawNavViewportWidget(
            canvas: canvas,
            slot: navPlacement,
            slideOffsetX: stage.navSlideOffsetX,
            ctx: ctx,
            pal: lzsPalette,
            frameStyle: NavFrameStyle.seamlessVignette
        )
    }

    // 6C. Left Telemetry Wing (Battery + 10-Bar + Voltage + Native Self-Learned RNG/AVG)
    let leftWingAlpha = awakeLeft * (1.0 - navEase)
    if leftWingAlpha > 0.02 {
        drawLzsLeftWing(
            canvas: canvas,
            work: work,
            m: m,
            ctx: ctx,
            dialCx: dialCx,
            dialCy: dialCy,
            dialR: dialR,
            alpha: leftWingAlpha,
            phase: awakeMix,
            gearColor: gearPrimary,
            tpmsReserveH: tpmsReserveH
        )
    }

    // 6D. Right Telemetry Wing (Clock + Relocated TRIP + Output W + Bus A + Peak/Max)
    if awakeRight > 0.02 {
        drawLzsRightWing(
            canvas: canvas,
            work: work,
            m: m,
            ctx: ctx,
            dialCx: dialCx,
            dialCy: dialCy,
            dialR: dialR,
            awakeEase: awakeRight,
            phase: awakeMix,
            navEase: navEase,
            hasPower: hasPower,
            smoothWatts: smoothWatts,
            smoothG: smoothG,
            accent: accentColor,
            gearColor: gearPrimary,
            tpmsReserveH: tpmsReserveH
        )
    }

    // 6E. Central Lexus LFA Sliding Mechanical Bezel, Gear-3 Tach Surge & 6 O'Clock Keystone
    let peakPowerW = dMax(s.peakPowerWatts, powerFX.holdWatts)
    drawLzsCentralDial(
        canvas: canvas,
        m: m,
        ctx: ctx,
        cx: dialCx,
        cy: dialCy,
        r: dialR,
        hasPower: hasPower,
        smoothWatts: smoothWatts,
        smoothG: smoothG,
        peakPowerW: peakPowerW,
        needleDeg: needleDeg,
        gearMode: gearMode,
        gearPrimary: gearPrimary,
        gearHighlight: gearHighlight,
        accent: accentColor,
        redlineRatio: redlineRatio,
        awakeEase: awakeDial,
        awakeMix: awakeMix,
        isSportShiftAnim: isSportShiftAnim,
        shiftElapsed: shiftElapsed,
        shiftPulse: shiftPulse,
        nitroMix: nitroMix,
        nitroPrimary: nitroPrimary,
        idleBreath: idleBreath
    )

    // 6F. Priority TPMS Footer
    if hasTPMS {
        let tpW = dMin(work.width - mWx(m, 32.0), mWx(m, 440.0))
        let tpRect = DashRect(
            x: work.midX - tpW * 0.5,
            y: work.maxY - mHy(m, 25.0),
            width: tpW,
            height: mHy(m, 24.0)
        )
        drawTirePressureWidget(canvas: canvas, rect: tpRect, ctx: ctx, pal: lzsPalette, showFrame: false)
    }

    canvas.restore()
}

// MARK: - Gear-3 ZEEHO-Sport Multi-Stage Entry Shockwaves & Ignition Flash

private func drawLzsSportShiftUnderlay(
    canvas: DashCanvas,
    sp: DashScreenProfile,
    m: DashScaleMetrics,
    dialCx: Double,
    dialCy: Double,
    dialR: Double,
    elapsedSec: Double
) {
    // Stage 1 (0.00s .. 0.32s): Crimson-white ignition bloom behind bezel
    if elapsedSec < 0.34 {
        let flashT = dClamp(elapsedSec / 0.34, 0.0, 1.0)
        let flashA = (1.0 - flashT) * (1.0 - flashT) * 0.38
        canvas.drawRadialGlow(
            cx: dialCx, cy: dialCy, radius: dialR * (1.25 + 0.55 * flashT),
            innerColor: rgba(255.0, 82.0, 96.0, flashA),
            outerColor: rgba(255.0, 28.0, 56.0, 0.0)
        )
    }

    // Stage 2 (0.03s .. 0.96s): Dual expanding F-Sport crimson sonic shockwave rings
    for idx in 0..<2 {
        let startAt = toDouble(idx) * 0.14 + 0.03
        let dur = 0.72
        if elapsedSec >= startAt && elapsedSec <= startAt + dur {
            let wt = smoothstep(dClamp((elapsedSec - startAt) / dur, 0.0, 1.0))
            let wr = dialR * (1.02 + wt * 0.66)
            let wa = (1.0 - wt) * (1.0 - wt) * (idx == 0 ? 0.68 : 0.44)
            let col = idx == 0 ? rgba(255.0, 56.0, 78.0, wa) : rgba(255.0, 152.0, 162.0, wa)
            canvas.drawArc(
                cx: dialCx, cy: dialCy, radius: wr,
                startDeg: 0.0, endDeg: 360.0,
                color: col,
                lineWidth: mLine(m, (idx == 0 ? 3.2 : 2.0) * (1.0 - wt * 0.45)),
                cap: DashLineCap.butt
            )
        }
    }

    // Subtle 18 radial kinetic sparks fanning out from bezel rim during 0.04..0.68s
    if elapsedSec >= 0.04 && elapsedSec < 0.68 {
        let st = dClamp((elapsedSec - 0.04) / 0.64, 0.0, 1.0)
        let fade = (1.0 - st) * dMin(1.0, st * 5.0)
        for i in 0..<18 {
            let deg = toDouble(i) * 20.0 + 10.0
            let r0 = dialR * (1.06 + st * 0.45)
            let r1 = r0 + dialR * (0.14 * (1.0 - st * 0.5))
            canvas.drawLine(
                x1: lzsAngleX(dialCx, r0, deg), y1: lzsAngleY(dialCy, r0, deg),
                x2: lzsAngleX(dialCx, r1, deg), y2: lzsAngleY(dialCy, r1, deg),
                color: rgba(255.0, 92.0, 108.0, 0.42 * fade),
                width: mLine(m, 1.8),
                cap: DashLineCap.round
            )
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
    for waveIdx in 0..<2 {
        let waveT = dRem(phase * 1.15 + toDouble(waveIdx) * 0.5, 1.0)
        let waveR = dialR * (1.04 + waveT * 0.68)
        let waveAlpha = (1.0 - waveT) * (1.0 - waveT) * 0.42 * mix
        if waveAlpha > 0.01 {
            canvas.drawArc(
                cx: dialCx, cy: dialCy, radius: waveR,
                startDeg: 0.0, endDeg: 360.0,
                color: withAlpha(primary, waveAlpha),
                lineWidth: mLine(m, 2.2 - waveT * 1.1),
                cap: DashLineCap.butt
            )
        }
    }
}

// MARK: - Gear-Synced Wing Guides + Stage-3 Laser Rail Charge

private func drawLzsWingGuides(
    canvas: DashCanvas,
    work: DashRect,
    m: DashScaleMetrics,
    dialCx: Double,
    dialCy: Double,
    dialR: Double,
    awakeEase: Double,
    navEase: Double,
    gearColor: DashColor,
    gearHighlight: DashColor,
    isSportShiftAnim: Bool,
    shiftElapsed: Double,
    nitroMix: Double,
    nitroPrimary: DashColor
) {
    let railColor = nitroMix > 0.05 ? mixColor(gearColor, nitroPrimary, nitroMix * 0.75) : gearColor
    let lineH = mLine(m, 1.6)
    let topY = dialCy - dialR * 0.42
    let botY = dialCy + dialR * 0.54

    // Laser bolt progress on Gear 3 entry (0.10s .. 0.78s)
    let hasBolt = isSportShiftAnim && shiftElapsed >= 0.10 && shiftElapsed <= 0.80
    let boltT = hasBolt ? smoothstep(dClamp((shiftElapsed - 0.10) / 0.68, 0.0, 1.0)) : 0.0
    let boltAlpha = hasBolt ? (1.0 - boltT) * dMin(1.0, boltT * 5.0) : 0.0

    let leftAlpha = awakeEase * (1.0 - navEase) * 0.44
    if leftAlpha > 0.01 {
        let lxEnd = dialCx - dialR * 1.09
        let lxStart = work.minX + mWx(m, 22.0)
        if lxEnd > lxStart + 24.0 {
            let span = lxEnd - lxStart
            canvas.fillLinearGradient(
                rect: DashRect(x: lxStart, y: topY, width: span, height: lineH),
                x1: lxStart, y1: topY, x2: lxEnd, y2: topY,
                colors: [withAlpha(railColor, 0.0), withAlpha(railColor, leftAlpha * 0.85), withAlpha(railColor, leftAlpha)],
                locations: [0.0, 0.65, 1.0]
            )
            canvas.fillLinearGradient(
                rect: DashRect(x: lxStart, y: botY, width: span, height: lineH),
                x1: lxStart, y1: botY, x2: lxEnd, y2: botY,
                colors: [withAlpha(railColor, 0.0), withAlpha(railColor, leftAlpha * 0.65), withAlpha(railColor, leftAlpha * 0.95)],
                locations: [0.0, 0.65, 1.0]
            )
            if boltAlpha > 0.02 {
                let bx = lxEnd - span * boltT
                let bw = dMin(span * 0.34, mWx(m, 64.0))
                canvas.drawLine(
                    x1: dMax(lxStart, bx - bw), y1: topY, x2: dMin(lxEnd, bx), y2: topY,
                    color: withAlpha(gearHighlight, 0.95 * boltAlpha),
                    width: mLine(m, 3.0), cap: DashLineCap.round
                )
                canvas.drawLine(
                    x1: dMax(lxStart, bx - bw), y1: botY, x2: dMin(lxEnd, bx), y2: botY,
                    color: withAlpha(gearHighlight, 0.88 * boltAlpha),
                    width: mLine(m, 2.8), cap: DashLineCap.round
                )
            }
        }
    }

    let rightAlpha = awakeEase * 0.46
    let rxStart = dialCx + dialR * 1.09
    let rxEnd = work.maxX - mWx(m, 22.0)
    if rxEnd > rxStart + 24.0 {
        let span = rxEnd - rxStart
        canvas.fillLinearGradient(
            rect: DashRect(x: rxStart, y: topY, width: span, height: lineH),
            x1: rxStart, y1: topY, x2: rxEnd, y2: topY,
            colors: [withAlpha(railColor, rightAlpha), withAlpha(railColor, rightAlpha * 0.85), withAlpha(railColor, 0.0)],
            locations: [0.0, 0.35, 1.0]
        )
        canvas.fillLinearGradient(
            rect: DashRect(x: rxStart, y: botY, width: span, height: lineH),
            x1: rxStart, y1: botY, x2: rxEnd, y2: botY,
            colors: [withAlpha(railColor, rightAlpha * 0.95), withAlpha(railColor, rightAlpha * 0.65), withAlpha(railColor, 0.0)],
            locations: [0.0, 0.35, 1.0]
        )
        if boltAlpha > 0.02 {
            let bx = rxStart + span * boltT
            let bw = dMin(span * 0.34, mWx(m, 64.0))
            canvas.drawLine(
                x1: dMax(rxStart, bx - bw), y1: topY, x2: dMin(rxEnd, bx), y2: topY,
                color: withAlpha(gearHighlight, 0.95 * boltAlpha),
                width: mLine(m, 3.0), cap: DashLineCap.round
            )
            canvas.drawLine(
                x1: dMax(rxStart, bx - bw), y1: botY, x2: dMin(rxEnd, bx), y2: botY,
                color: withAlpha(gearHighlight, 0.88 * boltAlpha),
                width: mLine(m, 2.8), cap: DashLineCap.round
            )
        }
    }
}

// MARK: - Central Lexus LFA Sliding Mechanical Bezel & 6 O'Clock Gear / ZEEHO-Sport Keystone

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
    gearHighlight: DashColor,
    accent: DashColor,
    redlineRatio: Double,
    awakeEase: Double,
    awakeMix: Double,
    isSportShiftAnim: Bool,
    shiftElapsed: Double,
    shiftPulse: Double,
    nitroMix: Double,
    nitroPrimary: DashColor,
    idleBreath: Double
) {
    let s = ctx.s
    let isSportMode = gearMode == 3

    // 1. Outer Mechanical Rail Ears (Snap inward with metallic recoil on Gear 3 entry!)
    let earSnapExtra = isSportShiftAnim
        ? 0.075 * (1.0 - smoothstep(dClamp(shiftElapsed / 0.28, 0.0, 1.0)))
        : 0.0
    let earR = r * (1.065 + earSnapExtra)
    let earAlpha = 0.34 + 0.34 * awakeEase + 0.26 * shiftPulse + 0.24 * nitroMix
    let earColor = nitroMix > 0.05
        ? mixColor(gearPrimary, nitroPrimary, nitroMix * 0.75)
        : mixColor(rgba(176.0, 192.0, 212.0), gearPrimary, isSportMode ? 0.88 : 0.65)
    canvas.drawArc(
        cx: cx, cy: cy, radius: earR,
        startDeg: 156.0, endDeg: 204.0,
        color: withAlpha(earColor, dMin(1.0, earAlpha)),
        lineWidth: mLine(m, isSportMode ? 3.2 : 2.6),
        cap: DashLineCap.round
    )
    canvas.drawArc(
        cx: cx, cy: cy, radius: earR,
        startDeg: 336.0, endDeg: 384.0,
        color: withAlpha(earColor, dMin(1.0, earAlpha)),
        lineWidth: mLine(m, isSportMode ? 3.2 : 2.6),
        cap: DashLineCap.round
    )

    // 2. Deep Metallic Dial Well
    canvas.fillCircle(cx: cx, cy: cy, radius: r * 0.98, color: rgba(8.0, 10.0, 15.0, 0.96))
    let wellInner = isSportMode ? rgba(30.0, 13.0, 19.0, 0.96) : rgba(18.0, 23.0, 33.0, 0.95)
    canvas.drawRadialGradient(
        cx: cx, cy: cy, radius: r * 0.96,
        colors: [wellInner, rgba(9.0, 11.0, 16.0, 0.98), rgba(5.0, 6.0, 9.0, 1.0)],
        locations: [0.0, 0.62, 1.0]
    )

    // 3. Brushed Titanium-Aluminum Bezel Ring
    let bezelW = dMax(4.5, r * 0.048)
    canvas.drawArc(
        cx: cx, cy: cy, radius: r + bezelW * 0.55,
        startDeg: 0.0, endDeg: 360.0,
        color: rgba(4.0, 5.0, 8.0, 0.95),
        lineWidth: mLine(m, 3.0), cap: DashLineCap.butt
    )
    canvas.drawArc(
        cx: cx, cy: cy, radius: r,
        startDeg: 0.0, endDeg: 360.0,
        color: rgba(132.0, 144.0, 162.0),
        lineWidth: bezelW, cap: DashLineCap.butt
    )
    canvas.drawArc(
        cx: cx, cy: cy, radius: r,
        startDeg: 196.0, endDeg: 292.0,
        color: rgba(232.0, 240.0, 250.0, 0.85),
        lineWidth: bezelW * 0.72, cap: DashLineCap.round
    )
    canvas.drawArc(
        cx: cx, cy: cy, radius: r,
        startDeg: 24.0, endDeg: 112.0,
        color: rgba(208.0, 220.0, 236.0, 0.58),
        lineWidth: bezelW * 0.66, cap: DashLineCap.round
    )
    canvas.drawArc(
        cx: cx, cy: cy, radius: r,
        startDeg: 122.0, endDeg: 186.0,
        color: rgba(58.0, 66.0, 80.0, 0.75),
        lineWidth: bezelW * 0.70, cap: DashLineCap.butt
    )
    canvas.drawArc(
        cx: cx, cy: cy, radius: r,
        startDeg: 302.0, endDeg: 366.0,
        color: rgba(62.0, 72.0, 86.0, 0.72),
        lineWidth: bezelW * 0.70, cap: DashLineCap.butt
    )
    canvas.drawArc(
        cx: cx, cy: cy, radius: r - bezelW * 0.55,
        startDeg: 0.0, endDeg: 360.0,
        color: rgba(24.0, 28.0, 36.0),
        lineWidth: mLine(m, 2.2), cap: DashLineCap.butt
    )
    for nIdx in 0..<4 {
        let nd = toDouble(nIdx) * 90.0
        canvas.drawLine(
            x1: lzsAngleX(cx, r - bezelW * 0.52, nd), y1: lzsAngleY(cy, r - bezelW * 0.52, nd),
            x2: lzsAngleX(cx, r + bezelW * 0.52, nd), y2: lzsAngleY(cy, r + bezelW * 0.52, nd),
            color: rgba(22.0, 26.0, 34.0, 0.92),
            width: mLine(m, 2.0), cap: DashLineCap.butt
        )
    }

    // Gear-Colored Bezel Rim Accent (Immediate 360-degree gear color cue!)
    let rimAccentColor = nitroMix > 0.02 ? nitroPrimary : gearPrimary
    let rimAccentAlpha = isSportMode
        ? (0.58 + 0.16 * idleBreath + 0.24 * shiftPulse)
        : (0.34 + 0.14 * awakeEase + 0.30 * shiftPulse)
    canvas.drawArc(
        cx: cx, cy: cy, radius: r - bezelW * 0.46,
        startDeg: 0.0, endDeg: 360.0,
        color: withAlpha(rimAccentColor, dMin(0.95, rimAccentAlpha)),
        lineWidth: mLine(m, isSportMode ? 2.8 : 2.2),
        cap: DashLineCap.butt
    )

    // 4. Scale Track & Gear-Synced Luminous Sweep Arc
    let trackR = r * 0.855
    let trackW = dMax(8.0, r * 0.088)
    let trackStartDeg = hasPower ? lzsRegenMinDeg : 135.0
    let trackEndDeg = hasPower ? lzsMaxOutDeg : 405.0

    canvas.drawArc(
        cx: cx, cy: cy, radius: trackR,
        startDeg: trackStartDeg, endDeg: trackEndDeg,
        color: rgba(28.0, 34.0, 46.0, 0.78),
        lineWidth: trackW, cap: DashLineCap.butt
    )
    // Regen outer rim (Emerald Green)
    canvas.drawArc(
        cx: cx, cy: cy, radius: trackR + trackW * 0.46,
        startDeg: trackStartDeg, endDeg: lzsZeroDeg,
        color: rgba(34.0, 224.0, 142.0, 0.82),
        lineWidth: mLine(m, 2.6), cap: DashLineCap.butt
    )
    // Redline outer rim
    let redStartDeg = hasPower ? lzsWattsToDeg(4400.0) : 326.25
    canvas.drawArc(
        cx: cx, cy: cy, radius: trackR + trackW * 0.46,
        startDeg: redStartDeg, endDeg: trackEndDeg,
        color: rgba(255.0, 48.0, 62.0, 0.94),
        lineWidth: mLine(m, 3.0), cap: DashLineCap.butt
    )

    // Active Power / G Sweep Arc (Colored by Active Gear Family!)
    if needleDeg > lzsZeroDeg + 0.8 {
        let span = needleDeg - lzsZeroDeg
        let steps = iClamp(roundInt(span / 5.0), 4, 48)
        let stepDeg = span / toDouble(steps)
        for i in 0..<steps {
            let a0 = lzsZeroDeg + toDouble(i) * stepDeg
            let a1 = a0 + stepDeg + 0.4
            let midDeg = (a0 + a1) * 0.5
            let segColor = hasPower ? lzsPowerColor(lzsDegToKW(midDeg) * 1000.0, gearMode) : gearPrimary
            let tailFactor = 0.45 + 0.55 * (toDouble(i + 1) / toDouble(steps))
            canvas.drawArc(
                cx: cx, cy: cy, radius: trackR - trackW * 0.06,
                startDeg: a0, endDeg: a1,
                color: withAlpha(segColor, 0.46 * tailFactor),
                lineWidth: trackW * 0.92, cap: DashLineCap.butt
            )
            canvas.drawArc(
                cx: cx, cy: cy, radius: trackR + trackW * 0.28,
                startDeg: a0, endDeg: a1,
                color: withAlpha(lightenColor(segColor, 0.26), 0.94 * tailFactor),
                lineWidth: mLine(m, 3.2), cap: DashLineCap.butt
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
            let regenCol = rgba(36.0, 232.0, 152.0)
            canvas.drawArc(
                cx: cx, cy: cy, radius: trackR - trackW * 0.06,
                startDeg: a0, endDeg: a1,
                color: withAlpha(regenCol, 0.46 * tailFactor),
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

    // Stage 2B (0.04s .. 0.72s): Gear-3 ZEEHO-Sport Full-Scale Tach Plasma Comet Sweep!
    if isSportShiftAnim && shiftElapsed >= 0.04 && shiftElapsed <= 0.76 {
        let st = smoothstep(dClamp((shiftElapsed - 0.04) / 0.62, 0.0, 1.0))
        let fade = shiftElapsed > 0.54 ? dClamp(1.0 - (shiftElapsed - 0.54) / 0.22, 0.0, 1.0) : 1.0
        let headDeg = lzsRegenMinDeg + 270.0 * st
        let trailDeg = dMax(lzsRegenMinDeg, headDeg - 68.0)
        canvas.drawArc(
            cx: cx, cy: cy, radius: trackR,
            startDeg: trailDeg, endDeg: headDeg,
            color: rgba(255.0, 46.0, 72.0, 0.65 * fade),
            lineWidth: trackW * 1.18, cap: DashLineCap.round
        )
        canvas.drawArc(
            cx: cx, cy: cy, radius: trackR + trackW * 0.16,
            startDeg: dMax(lzsRegenMinDeg, headDeg - 26.0), endDeg: headDeg,
            color: rgba(255.0, 236.0, 240.0, 0.95 * fade),
            lineWidth: mLine(m, 3.6), cap: DashLineCap.round
        )
    }

    // 5. Precision Scale Ticks & Labels (-1.5 .. 7.2 kW)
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
                color: rgba(46.0, 236.0, 158.0, isEnd ? 0.95 : 0.65),
                width: mLine(m, isEnd ? 2.4 : 1.5), cap: DashLineCap.butt
            )
        }
        canvas.drawText(
            text: "-1.5",
            x: lzsAngleX(cx, labelR * 1.03, lzsRegenMinDeg + 4.0),
            y: lzsAngleY(cy, labelR * 1.03, lzsRegenMinDeg + 4.0) + labelPt * 0.34,
            size: labelPt * 0.82,
            weight: DashFontWeight.bold,
            color: rgba(52.0, 238.0, 162.0),
            align: DashTextAlign.center,
            monoDigits: true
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
                tickCol = withAlpha(gearHighlight, 0.96)
            } else if inRed {
                tickCol = rgba(255.0, 72.0, 84.0, isLongTick ? 0.98 : 0.58)
            } else {
                tickCol = rgba(226.0, 236.0, 248.0, isMajor ? 0.94 : (isMid ? 0.44 : 0.26))
            }
            let rIn = isLongTick ? majorInnerR : minorInnerR
            canvas.drawLine(
                x1: lzsAngleX(cx, rIn, deg), y1: lzsAngleY(cy, rIn, deg),
                x2: lzsAngleX(cx, outerTickR, deg), y2: lzsAngleY(cy, outerTickR, deg),
                color: tickCol,
                width: mLine(m, isLongTick ? 2.6 : 1.4), cap: DashLineCap.butt
            )
            if isMajor {
                let numInt = step / 5
                let isRedNum = numInt >= 5 || (isSportMode && numInt >= 4)
                let numCol = isRedNum ? rgba(255.0, 84.0, 92.0) : (numInt == 0 ? gearHighlight : lzsPalette.textPrimary)
                let numGlow: DashColor? = isRedNum ? rgba(255.0, 42.0, 56.0, 0.45) : nil
                canvas.drawText(
                    text: "\(numInt)",
                    x: lzsAngleX(cx, labelR, deg),
                    y: lzsAngleY(cy, labelR, deg) + labelPt * 0.35,
                    size: labelPt,
                    weight: DashFontWeight.heavy,
                    color: numCol,
                    align: DashTextAlign.center,
                    monoDigits: true,
                    glowColor: numGlow
                )
            }
        }
    } else {
        for gi in 0..<21 {
            let deg = lzsZeroDeg + toDouble(gi) * 11.25
            let isMajor = gi % 4 == 0
            let gVal = toDouble(gi) * 0.05
            let inRed = gVal >= 0.65
            let tickCol = inRed ? rgba(255.0, 72.0, 84.0, isMajor ? 0.96 : 0.55) : rgba(226.0, 236.0, 248.0, isMajor ? 0.92 : 0.30)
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
                    size: labelPt * 0.86,
                    weight: DashFontWeight.bold,
                    color: inRed ? rgba(255.0, 84.0, 92.0) : lzsPalette.textPrimary,
                    align: DashTextAlign.center,
                    monoDigits: true
                )
            }
        }
    }

    // 6. Outer Peak-Hold Marker
    if hasPower && peakPowerW > 220.0 {
        let peakDeg = lzsWattsToDeg(peakPowerW)
        drawLzsPeakMarker(canvas: canvas, cx: cx, cy: cy, outerR: outerTickR + mPx(m, 2.0), deg: peakDeg, size: dMax(6.0, r * 0.036), color: lzsPowerColor(peakPowerW, gearMode))
    }

    // 7. Outer-Edge Short Blade Needle
    drawLzsBladeNeedle(canvas: canvas, m: m, cx: cx, cy: cy, outerR: trackR + trackW * 0.95, innerR: trackR - trackW * 1.15, deg: needleDeg, accent: accent)

    // 8. Inner Precision Ring + Gear-3 F-Sport Crimson Turbine Backlight
    let innerR = r * 0.565
    if isSportMode {
        let sportGlowA = 0.24 + 0.08 * idleBreath + (isSportShiftAnim ? 0.20 * (1.0 - dClamp(shiftElapsed / 0.8, 0.0, 1.0)) : 0.0)
        canvas.drawRadialGradient(
            cx: cx, cy: cy, radius: innerR,
            colors: [
                rgba(255.0, 32.0, 56.0, sportGlowA * 0.65),
                rgba(190.0, 14.0, 38.0, sportGlowA * 0.42),
                rgba(255.0, 42.0, 68.0, sportGlowA)
            ],
            locations: [0.0, 0.65, 1.0]
        )
    } else if redlineRatio > 0.02 {
        canvas.drawRadialGradient(
            cx: cx, cy: cy, radius: innerR,
            colors: [
                rgba(255.0, 38.0, 52.0, 0.22 * redlineRatio),
                rgba(220.0, 22.0, 42.0, 0.12 * redlineRatio),
                rgba(255.0, 46.0, 59.0, 0.28 * redlineRatio)
            ],
            locations: [0.0, 0.68, 1.0]
        )
    }
    let innerRingCol = nitroMix > 0.05
        ? withAlpha(nitroPrimary, 0.78)
        : withAlpha(gearPrimary, isSportMode ? (0.78 + 0.18 * idleBreath) : (0.58 + 0.22 * shiftPulse))
    canvas.drawArc(
        cx: cx, cy: cy, radius: innerR,
        startDeg: 0.0, endDeg: 360.0,
        color: innerRingCol,
        lineWidth: mLine(m, isSportMode ? 2.4 : 1.8),
        cap: DashLineCap.butt
    )
    canvas.drawArc(
        cx: cx, cy: cy, radius: innerR - mPx(m, 4.0),
        startDeg: 215.0, endDeg: 325.0,
        color: withAlpha(gearHighlight, isSportMode ? 0.58 : 0.36),
        lineWidth: mLine(m, 1.5), cap: DashLineCap.round
    )

    // 9. Center Speed Readout (Untouched giant centered digits + ZEEHO-SPORT top crest in Gear 3)
    let powerLabelSize = dClamp(r * 0.080, 10.5, 16.0)
    let powerLabelY = cy - innerR * 0.70
    let kmhSize = dClamp(r * 0.10, 12.0, 21.0)
    let kmhY = cy + innerR * 0.84
    let speedText = dashboardSpeedText(s)
    let digitCount = strLen(speedText)
    let baseSpeedPt = digitCount >= 3 ? r * 0.53 : r * 0.80
    let speedPt = dClamp(baseSpeedPt, mSp(m, 64.0), mSp(m, 165.0))
    let speedCenterY = ((powerLabelY + powerLabelSize * 0.355) + (kmhY - kmhSize * 0.355) - speedPt * 0.015) * 0.5
    let speedGlow: DashColor? = nitroMix > 0.05
        ? withAlpha(nitroPrimary, 0.42 * nitroMix)
        : (isSportMode ? rgba(255.0, 42.0, 68.0, 0.34) : nil)

    let topDialLabel: String
    if isSportMode {
        topDialLabel = hasPower ? "ZEEHO-SPORT" : "ZEEHO-SPORT"
    } else if hasPower {
        topDialLabel = "POWER · kW"
    } else {
        topDialLabel = "ACCEL · G"
    }
    canvas.drawText(
        text: topDialLabel,
        x: cx,
        y: powerLabelY,
        size: powerLabelSize,
        weight: DashFontWeight.heavy,
        color: isSportMode ? gearHighlight : mixColor(rgba(168.0, 198.0, 228.0), gearPrimary, 0.72),
        align: DashTextAlign.center,
        kern: isSportMode ? 1.4 : 1.0,
        glowColor: isSportMode ? rgba(255.0, 42.0, 68.0, 0.55) : nil
    )

    canvas.drawText(
        text: speedText,
        x: cx,
        y: speedCenterY,
        size: speedPt,
        weight: DashFontWeight.heavy,
        color: lzsPalette.textPrimary,
        align: DashTextAlign.center,
        monoDigits: true,
        glowColor: speedGlow
    )

    canvas.drawText(
        text: "km/h",
        x: cx,
        y: kmhY,
        size: kmhSize,
        weight: DashFontWeight.bold,
        color: mixColor(rgba(168.0, 198.0, 228.0), gearPrimary, 0.68),
        align: DashTextAlign.center
    )

    // 10. 6 O'Clock Mechanical Bezel Keystone — Dedicated Gear / ZEEHO-Sport F-Sport Crest!
    drawLzsSixOClockKeystone(
        canvas: canvas,
        m: m,
        cx: cx,
        cy: cy + r * 0.77,
        r: r,
        gearMode: gearMode,
        gearPrimary: gearPrimary,
        gearHighlight: gearHighlight,
        isSportShiftAnim: isSportShiftAnim,
        shiftElapsed: shiftElapsed,
        shiftPulse: shiftPulse,
        idleBreath: idleBreath
    )
}

// MARK: - 6 O'Clock F-Sport Homage Keystone (Gear 1 / Gear 2 / Gear 3 ZEEHO-Sport / R / N)

private func drawLzsSixOClockKeystone(
    canvas: DashCanvas,
    m: DashScaleMetrics,
    cx: Double,
    cy: Double,
    r: Double,
    gearMode: Int,
    gearPrimary: DashColor,
    gearHighlight: DashColor,
    isSportShiftAnim: Bool,
    shiftElapsed: Double,
    shiftPulse: Double,
    idleBreath: Double
) {
    let isSportMode = gearMode == 3
    let badgeH = dClamp(r * 0.148, 24.0, 34.0)
    let targetW = isSportMode ? dClamp(r * 0.76, 132.0, 174.0) : dClamp(r * 0.48, 86.0, 114.0)
    let unfold = isSportShiftAnim
        ? dLerp(0.42, 1.0, smoothstep(dClamp((shiftElapsed - 0.06) / 0.38, 0.0, 1.0)))
        : 1.0
    let w = targetW * unfold
    let halfW = w * 0.5
    let halfH = badgeH * 0.5
    let skew = badgeH * 0.24

    // Chamfered parallelogram outer body
    let body = DashPath()
    body.moveTo(cx - halfW + skew, cy - halfH)
    body.lineTo(cx + halfW + skew * 0.45, cy - halfH)
    body.lineTo(cx + halfW - skew, cy + halfH)
    body.lineTo(cx - halfW - skew * 0.45, cy + halfH)
    body.close()

    let fillCol = isSportMode ? rgba(24.0, 8.0, 14.0, 0.95) : rgba(12.0, 16.0, 24.0, 0.92)
    let strokeA = isSportMode ? (0.86 + 0.14 * idleBreath) : (0.72 + 0.26 * shiftPulse)
    canvas.fillPath(path: body, color: fillCol)
    canvas.strokePath(
        path: body,
        color: withAlpha(gearPrimary, dMin(1.0, strokeA)),
        lineWidth: mLine(m, isSportMode ? 2.0 : 1.6),
        cap: DashLineCap.round,
        join: DashLineJoin.miter
    )

    if isSportMode {
        // Left Crimson F-Sport Styled Angled Crest Block ("3")
        let blockW = badgeH * 0.96
        let crest = DashPath()
        crest.moveTo(cx - halfW + skew, cy - halfH)
        crest.lineTo(cx - halfW + skew + blockW, cy - halfH)
        crest.lineTo(cx - halfW + blockW - skew * 0.45, cy + halfH)
        crest.lineTo(cx - halfW - skew * 0.45, cy + halfH)
        crest.close()
        canvas.fillPath(path: crest, color: rgba(255.0, 36.0, 64.0, 0.96))

        canvas.drawText(
            text: "3",
            x: cx - halfW + blockW * 0.5 + skew * 0.22,
            y: cy + mPx(m, 0.5),
            size: badgeH * 0.58,
            weight: DashFontWeight.heavy,
            color: rgba(255.0, 255.0, 255.0),
            align: DashTextAlign.center,
            monoDigits: true
        )

        // F-Sport Homage Typography: "ZEEHO-Sport"
        let textAlpha = isSportShiftAnim ? smoothstep(dClamp((shiftElapsed - 0.14) / 0.26, 0.0, 1.0)) : 1.0
        canvas.drawText(
            text: "ZEEHO-Sport",
            x: cx + blockW * 0.48,
            y: cy + mPx(m, 0.5),
            size: badgeH * 0.48,
            weight: DashFontWeight.heavy,
            color: rgba(250.0, 252.0, 255.0, textAlpha),
            align: DashTextAlign.center,
            skew: -0.14,
            kern: 0.7,
            glowColor: rgba(255.0, 42.0, 68.0, 0.48 * textAlpha)
        )

        // Stage 4B (0.30s .. 0.92s): White-Hot Diagonal Specular Glint Sweep Across Badge
        if isSportShiftAnim && shiftElapsed >= 0.30 && shiftElapsed <= 0.92 {
            let gt = smoothstep(dClamp((shiftElapsed - 0.30) / 0.58, 0.0, 1.0))
            let gx = (cx - halfW) + w * gt
            let gFade = (1.0 - gt) * dMin(1.0, gt * 4.0)
            canvas.drawLine(
                x1: gx - skew * 0.8, y1: cy + halfH - 2.0,
                x2: gx + skew * 1.1, y2: cy - halfH + 2.0,
                color: rgba(255.0, 255.0, 255.0, 0.85 * gFade),
                width: mLine(m, 4.2),
                cap: DashLineCap.round
            )
        }
    } else {
        let label: String
        if gearMode == 1 {
            label = "GEAR  1"
        } else if gearMode == 2 {
            label = "GEAR  2"
        } else if gearMode == -1 {
            label = "REV · R"
        } else {
            label = "GEAR  N"
        }
        let revPulse = gearMode == -1 ? (0.68 + 0.32 * idleBreath) : 1.0
        canvas.drawText(
            text: label,
            x: cx,
            y: cy + mPx(m, 0.5),
            size: badgeH * 0.50,
            weight: DashFontWeight.heavy,
            color: withAlpha(gearHighlight, revPulse),
            align: DashTextAlign.center,
            monoDigits: true,
            kern: 1.0
        )
    }
}

private func drawLzsPeakMarker(
    canvas: DashCanvas,
    cx: Double,
    cy: Double,
    outerR: Double,
    deg: Double,
    size: Double,
    color: DashColor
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
    canvas.strokePath(path: p, color: rgba(255.0, 255.0, 255.0, 0.75), lineWidth: 1.4, cap: DashLineCap.round, join: DashLineJoin.miter)
}

private func drawLzsBladeNeedle(
    canvas: DashCanvas,
    m: DashScaleMetrics,
    cx: Double,
    cy: Double,
    outerR: Double,
    innerR: Double,
    deg: Double,
    accent: DashColor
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
    canvas.fillPath(path: outline, color: rgba(2.0, 4.0, 8.0, 0.62))

    canvas.drawLine(
        x1: tailX, y1: tailY, x2: tipX, y2: tipY,
        color: withAlpha(accent, 0.54),
        width: halfBase * 3.4, cap: DashLineCap.round
    )

    let blade = DashPath()
    blade.moveTo(tipX + perpX * halfTip, tipY + perpY * halfTip)
    blade.lineTo(tailX + perpX * halfBase, tailY + perpY * halfBase)
    blade.lineTo(tailX - perpX * halfBase, tailY - perpY * halfBase)
    blade.lineTo(tipX - perpX * halfTip, tipY - perpY * halfTip)
    blade.close()
    canvas.fillPath(path: blade, color: rgba(250.0, 252.0, 255.0))

    canvas.drawLine(
        x1: tailX, y1: tailY, x2: tipX, y2: tipY,
        color: lightenColor(accent, 0.68),
        width: mLine(m, 2.8), cap: DashLineCap.round
    )
    canvas.fillCircle(cx: tipX, cy: tipY, radius: halfTip * 1.7, color: withAlpha(lightenColor(accent, 0.55), 0.9))
    canvas.fillCircle(cx: tipX, cy: tipY, radius: halfTip * 0.85, color: rgba(255.0, 255.0, 255.0, 0.95))
}

// MARK: - Left Telemetry Wing (Battery + 10-Bar + Voltage + Self-Learned RNG/AVG)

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
    gearColor: DashColor,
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
    canvas.fillCircle(cx: xLeft + mPx(m, 5.0), cy: topY - mPx(m, 4.0), radius: mPx(m, 4.5), color: withAlpha(src.color, 0.95 * aSrc))
    canvas.drawText(
        text: srcLabel,
        x: xLeft + mPx(m, 16.0),
        y: topY,
        size: mSp(m, 13.5),
        weight: DashFontWeight.bold,
        color: withAlpha(lzsPalette.textSecondary, 0.92 * aSrc),
        align: DashTextAlign.left,
        kern: 0.8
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
            pctColor = lzsPalette.accentRegen
        }

        canvas.drawText(
            text: "BATTERY",
            x: xLeft,
            y: blockMidY - mHy(m, 56.0),
            size: mSp(m, 13.0),
            weight: DashFontWeight.bold,
            color: withAlpha(lzsPalette.textMuted, 0.95 * aMain),
            align: DashTextAlign.left,
            kern: 1.2
        )
        canvas.drawText(
            text: ctx.battery.percentText,
            x: xLeft,
            y: blockMidY - mHy(m, 12.0),
            size: mSp(m, 46.0),
            weight: DashFontWeight.heavy,
            color: withAlpha(pctColor, aMain),
            align: DashTextAlign.left,
            monoDigits: true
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
                segCol = withAlpha(lzsPalette.accentRegen, aMain)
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
                    color: rgba(255.0, 255.0, 255.0, 0.32 * aMain),
                    width: 1.5, cap: DashLineCap.butt
                )
            }
        }

        if let vt = ctx.battery.voltageText {
            canvas.drawText(
                text: vt,
                x: xLeft,
                y: barY + barH + mHy(m, 38.0),
                size: mSp(m, 32.0),
                weight: DashFontWeight.heavy,
                color: withAlpha(rgba(255.0, 184.0, 54.0), aMain),
                align: DashTextAlign.left,
                monoDigits: true
            )
        } else if let rng = s.vehicleRangeKm {
            canvas.drawText(
                text: "EST \(fmt0(rng)) km",
                x: xLeft,
                y: barY + barH + mHy(m, 36.0),
                size: mSp(m, 24.0),
                weight: DashFontWeight.bold,
                color: withAlpha(gearColor, aMain),
                align: DashTextAlign.left,
                monoDigits: true
            )
        }
    } else {
        canvas.drawText(
            text: "MAX SPEED",
            x: xLeft,
            y: blockMidY - mHy(m, 44.0),
            size: mSp(m, 13.0),
            weight: DashFontWeight.bold,
            color: withAlpha(lzsPalette.textMuted, 0.95 * aMain),
            align: DashTextAlign.left,
            kern: 1.2
        )
        canvas.drawText(
            text: "\(fmt0(s.maxSpeedKmh)) km/h",
            x: xLeft,
            y: blockMidY + mHy(m, 2.0),
            size: mSp(m, 34.0),
            weight: DashFontWeight.heavy,
            color: withAlpha(gearColor, aMain),
            align: DashTextAlign.left,
            monoDigits: true
        )
    }

    // Bottom-Left: Native Self-Learned Remaining Range + AVG Speed
    let footY = work.maxY - tpmsReserveH - mHy(m, 18.0)
    let avgText: String
    if let rng = s.vehicleRangeKm, ctx.battery.voltageText != nil {
        avgText = "RNG \(fmt0(rng))km · AVG \(fmt1(s.avgSpeedKmh))"
    } else {
        avgText = "AVG  \(fmt1(s.avgSpeedKmh)) km/h"
    }
    canvas.drawText(
        text: avgText,
        x: xLeft,
        y: footY,
        size: mSp(m, 17.5),
        weight: DashFontWeight.bold,
        color: withAlpha(lzsPalette.textSecondary, 0.92 * aFoot),
        align: DashTextAlign.left,
        monoDigits: true
    )
}

// MARK: - Right Telemetry Wing (Clock + Relocated TRIP + Output W + Bus Current A + PK/MAX)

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

    // 1. Top-Right Clock + Cleanly Relocated TRIP Distance Right Beneath It
    let topY = work.minY + mHy(m, 30.0)
    canvas.drawText(
        text: snapshotClockText(s),
        x: xRight,
        y: topY,
        size: mSp(m, 27.0),
        weight: DashFontWeight.heavy,
        color: withAlpha(lzsPalette.textPrimary, 0.96 * aClock),
        align: DashTextAlign.right,
        monoDigits: true
    )
    canvas.drawText(
        text: "TRIP \(fmt1(s.displayedTripDistanceKm)) km",
        x: xRight,
        y: topY + mHy(m, 26.0),
        size: mSp(m, 14.5),
        weight: DashFontWeight.bold,
        color: withAlpha(mixColor(lzsPalette.textSecondary, gearColor, 0.38), 0.90 * aClock),
        align: DashTextAlign.right,
        monoDigits: true
    )

    // 2. Output Power (W) + Computed Bus Current (I = P / U)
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
        x: xRight,
        y: pwrNumY - pwrPt * 1.05,
        size: mSp(m, 13.0),
        weight: DashFontWeight.bold,
        color: withAlpha(lzsPalette.textMuted, 0.95 * aPower),
        align: DashTextAlign.right,
        kern: 1.2
    )

    let mainNumText = hasPower ? "\(roundInt(smoothWatts))" : fmtSigned2(smoothG)
    let mainUnitText = hasPower ? "W" : "G"
    let unitOffset = mWx(m, isCompactNav ? 24.0 : 30.0)
    let brightMainCol = lightenColor(accent, 0.18)
    canvas.drawText(
        text: mainUnitText,
        x: xRight,
        y: pwrNumY,
        size: unitPt,
        weight: DashFontWeight.bold,
        color: withAlpha(accent, 0.85 * aPower),
        align: DashTextAlign.right
    )
    canvas.drawText(
        text: mainNumText,
        x: xRight - unitOffset,
        y: pwrNumY,
        size: pwrPt,
        weight: DashFontWeight.heavy,
        color: withAlpha(brightMainCol, aPower),
        align: DashTextAlign.right,
        monoDigits: true
    )

    if hasCurrent {
        let divY = midY + mHy(m, 6.0)
        let divW = dMin(colW, mWx(m, 176.0))
        canvas.fillLinearGradient(
            rect: DashRect(x: xRight - divW, y: divY, width: divW, height: mLine(m, 1.5)),
            x1: xRight - divW, y1: divY, x2: xRight, y2: divY,
            colors: [withAlpha(accent, 0.0), withAlpha(accent, 0.58 * aPower), withAlpha(accent, 0.22 * aPower)],
            locations: [0.0, 0.65, 1.0]
        )

        let curCol = mixColor(lzsPalette.textSecondary, accent, 0.52)
        let curY = divY + mHy(m, 38.0)
        canvas.drawText(
            text: "A",
            x: xRight,
            y: curY,
            size: curPt * 0.60,
            weight: DashFontWeight.bold,
            color: withAlpha(curCol, 0.82 * aPower),
            align: DashTextAlign.right
        )
        canvas.drawText(
            text: fmt1(currentAmps),
            x: xRight - mWx(m, isCompactNav ? 20.0 : 25.0),
            y: curY,
            size: curPt,
            weight: DashFontWeight.bold,
            color: withAlpha(curCol, 0.96 * aPower),
            align: DashTextAlign.right,
            monoDigits: true
        )
    }

    // 3. Bottom-Right Peak Power & Max Speed
    let footAlpha = awakeEase * aFootScale * (1.0 - navEase * 0.85)
    if footAlpha > 0.04 {
        let footY = work.maxY - tpmsReserveH - mHy(m, 18.0)
        let footText = hasPower
            ? "PK \(roundInt(s.peakPowerWatts))W · MAX \(roundInt(s.maxSpeedKmh))"
            : "AVG \(fmt1(s.avgSpeedKmh)) · MAX \(roundInt(s.maxSpeedKmh))"
        canvas.drawText(
            text: footText,
            x: xRight,
            y: footY,
            size: mSp(m, 17.0),
            weight: DashFontWeight.bold,
            color: withAlpha(lzsPalette.textSecondary, 0.90 * footAlpha),
            align: DashTextAlign.right,
            monoDigits: true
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
