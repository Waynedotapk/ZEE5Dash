// Copyright (c) 2026 RideSafe Wayne
// Custom 1990s JDM VFD Digidash Theme for NinebotDash — All-Screen Adaptive Edition

import Foundation

// @ninebot-theme
// id: vfd_digidash
// name: JDM 荧光数码管
// shortTag: VFD 90s
// subtitle: 90年代 JDM 荧光数码管 · 全宽功率扫条 · 矢量七段管 · 全尺寸适配
// description: 致敬 Honda S2000 / 300ZX / AE86 90 年代 JDM 真空荧光数码管（VFD）仪表。纯矢量斜切七段管配未点亮暗影残影段，横贯 -1.5~7.2 kW 荧光分段功率扫条（无功率自动切纵向 ±G），左侧立体电池罐与琥珀电压，右侧时钟、整数功率与推算母线电流。全面适配九号 4.3/5/7 寸避让屏、极核 AE5i/AE3、左上/右下异形遮挡镜像、超宽双侧栏、手机横屏及高德导航热插拔，内置专属 VFD 过载氮气特效。
// author: RideSafe Wayne
// authorUrl: https://github.com/Waynedotapk
// appearance: dark
// brands: all
// screens: all
// tags: racing, scifi, navigation
// entry: drawVfdDigidashTheme
// nitroEntry: drawVfdDigidashNitro
// nitroOpaqueTakeover: false
// reactive: true
// navigation: true
// mapBackdrop: true
// continuousDynamic: false
// customWallpaper: true

// MARK: - Palette & Constants

private let vfdRegenMinKW: Double = -1.5
private let vfdMainMaxKW: Double = 5.0
private let vfdAmberMaxKW: Double = 6.0
private let vfdOutMaxKW: Double = 7.2
private let vfdRedlineStartKW: Double = 5.0
private let vfdSkewRatio: Double = 0.16

private let vfdBgPrimary = rgba(5.0, 9.0, 8.0)
private let vfdMint = rgba(44.0, 245.0, 184.0)
private let vfdMintHot = rgba(226.0, 255.0, 246.0)
private let vfdMintGhost = rgba(22.0, 52.0, 44.0, 0.28)
private let vfdRegen = rgba(34.0, 229.0, 136.0)
private let vfdRegenGhost = rgba(18.0, 56.0, 40.0, 0.62)
private let vfdAmber = rgba(255.0, 184.0, 46.0)
private let vfdAmberGhost = rgba(68.0, 44.0, 14.0, 0.26)
private let vfdRed = rgba(255.0, 59.0, 48.0)
private let vfdRedGhost = rgba(70.0, 22.0, 18.0, 0.60)
private let vfdTextMain = rgba(232.0, 252.0, 246.0)
private let vfdTextSub = rgba(164.0, 198.0, 188.0)
private let vfdTextMuted = rgba(108.0, 140.0, 130.0)
private let vfdHairline = rgba(58.0, 128.0, 108.0, 0.36)

private let vfdPalette = DashThemePalette(
    isDark: true,
    bgPrimary: rgba(5.0, 9.0, 8.0),
    surfaceFill: rgba(9.0, 18.0, 15.0),
    surfaceStroke: rgba(44.0, 245.0, 184.0, 0.32),
    trackFill: rgba(18.0, 42.0, 36.0),
    textPrimary: rgba(232.0, 252.0, 246.0),
    textSecondary: rgba(164.0, 198.0, 188.0),
    textMuted: rgba(108.0, 140.0, 130.0),
    accentPrimary: rgba(44.0, 245.0, 184.0),
    accentSecondary: rgba(255.0, 184.0, 46.0),
    accentWarn: rgba(255.0, 184.0, 46.0),
    accentDanger: rgba(255.0, 59.0, 48.0),
    accentRegen: rgba(34.0, 229.0, 136.0)
)

// MARK: - Color Helpers

private func vfdPowerColor(_ watts: Double) -> DashColor {
    if watts < -40.0 {
        let rt = dClamp((-watts) / 1500.0, 0.0, 1.0)
        return mixColor(rgba(26.0, 206.0, 124.0), rgba(62.0, 252.0, 172.0), rt)
    }
    let kw = dMax(0.0, watts / 1000.0)
    if kw <= 5.0 {
        let t = dClamp(kw / 5.0, 0.0, 1.0)
        return mixColor(rgba(36.0, 232.0, 172.0), rgba(86.0, 255.0, 206.0), t)
    }
    if kw <= 6.0 {
        let t = dClamp((kw - 5.0) / 1.0, 0.0, 1.0)
        return mixColor(rgba(255.0, 198.0, 56.0), rgba(255.0, 148.0, 32.0), t)
    }
    let t = dClamp((kw - 6.0) / 1.2, 0.0, 1.0)
    return mixColor(rgba(255.0, 92.0, 42.0), rgba(255.0, 44.0, 46.0), t)
}

private func vfdGForceColor(_ gVal: Double) -> DashColor {
    if gVal < -0.04 {
        return vfdRegen
    }
    let gt = dClamp(gVal / 1.0, 0.0, 1.0)
    if gt <= 0.62 {
        return mixColor(vfdMint, rgba(96.0, 255.0, 212.0), gt / 0.62)
    }
    if gt <= 0.80 {
        return vfdAmber
    }
    return vfdRed
}

private func vfdNitroPrimaryColor(_ scheme: NitroColorScheme, _ phase: Double) -> DashColor {
    if scheme.isPrism {
        return nitroPrismColor(hueTurn: dRem(phase * 0.30, 1.0), sat: 0.92, bri: 1.0)
    }
    return scheme.speedGlow
}

private func vfdNitroSecondaryColor(_ scheme: NitroColorScheme, _ phase: Double) -> DashColor {
    if scheme.isPrism {
        return nitroPrismColor(hueTurn: dRem(phase * 0.30 + 0.18, 1.0), sat: 0.88, bri: 1.0)
    }
    return scheme.strobeBloomDark
}

// MARK: - Subtle VFD Glass Scanlines & Backdrop

private func drawVfdBackdrop(
    canvas: DashCanvas,
    ctx: DashThemeContext,
    glowCx: Double,
    glowCy: Double,
    glowR: Double,
    accent: DashColor,
    redlineRatio: Double,
    nitroMix: Double,
    nitroPrimary: DashColor
) {
    let sp = ctx.screen
    let usedWallpaper = drawThemeBackdrop(canvas: canvas, ctx: ctx, fallbackOuterColor: vfdBgPrimary)
    if !usedWallpaper {
        canvas.fillLinearGradient(
            rect: DashRect(x: 0.0, y: 0.0, width: sp.width, height: sp.height),
            x1: sp.width * 0.5, y1: 0.0, x2: sp.width * 0.5, y2: sp.height,
            colors: [rgba(4.0, 10.0, 9.0), rgba(5.0, 9.0, 8.0), rgba(3.0, 7.0, 6.0)],
            locations: [0.0, 0.52, 1.0]
        )
    }

    // Subtle phosphor ambient glow behind hero speed
    let glowCol = nitroMix > 0.05
        ? mixColor(accent, nitroPrimary, nitroMix * 0.82)
        : (redlineRatio > 0.05 ? mixColor(vfdMint, vfdRed, redlineRatio * 0.65) : vfdMint)
    let glowAlpha = 0.065 + 0.055 * redlineRatio + 0.09 * nitroMix
    canvas.drawRadialGlow(
        cx: glowCx,
        cy: glowCy,
        radius: glowR,
        innerColor: withAlpha(glowCol, glowAlpha),
        outerColor: withAlpha(glowCol, 0.0)
    )

    // Ultra-subtle VFD phosphor scanlines (adaptive step caps line count ~92 across all resolutions)
    let stepY = dMax(4.0, sp.height / 92.0)
    let scanAlpha = usedWallpaper ? 0.09 : 0.14
    let scanColor = rgba(0.0, 0.0, 0.0, scanAlpha)
    var y = 0.0
    while y < sp.height {
        canvas.fillRect(rect: DashRect(x: 0.0, y: y, width: sp.width, height: 1.4), color: scanColor)
        y = y + stepY
    }
}

// MARK: - Main Entry

public func drawVfdDigidashTheme(
    canvas: DashCanvas,
    powerFX: PowerFXState,
    reactiveFX: ReactiveThemeState,
    s: TelemetrySnapshot
) {
    let ctx = beginReactiveThemeFrame(
        themeKey: "vfd_digidash",
        canvas: canvas,
        state: reactiveFX,
        powerFX: powerFX,
        s: s
    )
    let stage = resolveResponsiveStage(ctx: ctx, policy: UpperLayoutPolicy.expandHeroWhenNoNav)
    let m = ctx.metrics
    let sp = ctx.screen
    let work = stage.workRect

    // Read-only host-smoothed telemetry so bar, digits & peak stay strictly synchronized
    let hasPower = ctx.signals.hasPower
    let rawWatts = s.vehiclePowerWatts ?? ctx.fx.lastValidPowerWatts
    let activeWatts = hasPower ? rawWatts : 0.0
    let smoothWatts = hasPower
        ? ctx.fx.powerDialWattsSmooth + (activeWatts - ctx.fx.powerDialWattsSmooth) * 0.42
        : 0.0
    let rawG = dClamp(s.longitudinalG, -1.2, 1.2)
    let smoothG = dClamp(ctx.fx.powerDialGSmooth + (rawG - ctx.fx.powerDialGSmooth) * 0.36, -1.2, 1.2)

    let accentColor = hasPower ? vfdPowerColor(smoothWatts) : vfdGForceColor(smoothG)
    let redlineRatio = hasPower
        ? dClamp((smoothWatts - 4900.0) / 2300.0, 0.0, 1.0)
        : dClamp((smoothG - 0.65) / 0.35, 0.0, 1.0)
    let nitroMix = dClamp(ctx.fx.nitroMix, 0.0, 1.0)
    let nitroScheme = resolveNitroColorScheme(colorId: s.nitro.colorId)
    let nitroPrimary = vfdNitroPrimaryColor(nitroScheme, ctx.fx.ambientPhase)
    let nitroSecondary = vfdNitroSecondaryColor(nitroScheme, ctx.fx.ambientPhase)

    let hasTopKeepout = (sp.floatingAnchor == KeepoutAnchor.topRight || sp.floatingAnchor == KeepoutAnchor.topLeft) && sp.floatingKeepout != nil
    let navEase = smoothstep(stage.navMixEase)
    let peakWatts = dMax(s.peakPowerWatts, powerFX.holdWatts)

    // Hero glow center follows layout mode
    let glowCx: Double
    let glowCy: Double
    let glowR: Double
    if hasTopKeepout {
        glowCx = stage.upperHeroSlot.rect.midX
        glowCy = stage.upperHeroSlot.rect.midY
        glowR = dMax(stage.upperHeroSlot.rect.width, stage.upperHeroSlot.rect.height) * 0.95
    } else {
        glowCx = dLerp(work.midX, work.minX + work.width * 0.56, navEase)
        glowCy = work.minY + work.height * 0.56
        glowR = dMax(work.width * 0.34, work.height * 0.58)
    }

    drawVfdBackdrop(
        canvas: canvas,
        ctx: ctx,
        glowCx: glowCx,
        glowCy: glowCy,
        glowR: glowR,
        accent: accentColor,
        redlineRatio: redlineRatio,
        nitroMix: nitroMix,
        nitroPrimary: nitroPrimary
    )

    // Under-text nitro phosphor edge bands (never obscures numbers)
    if nitroMix > 0.01 {
        drawVfdNitroUnderlay(
            canvas: canvas,
            sp: sp,
            mix: nitroMix,
            phase: ctx.fx.ambientPhase,
            primary: nitroPrimary,
            secondary: nitroSecondary
        )
    }

    // Clip all readable telemetry & widgets strictly outside native keepouts
    canvas.save()
    canvas.clipOutKeepouts()

    if hasTopKeepout {
        drawVfdKeepoutLayout(
            canvas: canvas,
            ctx: ctx,
            stage: stage,
            m: m,
            sp: sp,
            hasPower: hasPower,
            smoothWatts: smoothWatts,
            smoothG: smoothG,
            peakWatts: peakWatts,
            accent: accentColor,
            redlineRatio: redlineRatio,
            nitroMix: nitroMix,
            nitroPrimary: nitroPrimary,
            navEase: navEase
        )
    } else {
        drawVfdFullWidthLayout(
            canvas: canvas,
            ctx: ctx,
            stage: stage,
            m: m,
            sp: sp,
            hasPower: hasPower,
            smoothWatts: smoothWatts,
            smoothG: smoothG,
            peakWatts: peakWatts,
            accent: accentColor,
            redlineRatio: redlineRatio,
            nitroMix: nitroMix,
            nitroPrimary: nitroPrimary,
            navEase: navEase
        )
    }

    canvas.restore()
}

// MARK: - Mode A: Full-Width Layout (AE5i, AE3, clean_full, wide_sidebar, bottom_right_card, phone_full)

private func drawVfdFullWidthLayout(
    canvas: DashCanvas,
    ctx: DashThemeContext,
    stage: ResponsiveStage,
    m: DashScaleMetrics,
    sp: DashScreenProfile,
    hasPower: Bool,
    smoothWatts: Double,
    smoothG: Double,
    peakWatts: Double,
    accent: DashColor,
    redlineRatio: Double,
    nitroMix: Double,
    nitroPrimary: DashColor,
    navEase: Double
) {
    let s = ctx.s
    let work = stage.workRect
    let padX = dClamp(work.width * 0.032, mWx(m, 16.0), mWx(m, 44.0))
    let padTop = dClamp(work.height * 0.038, mHy(m, 10.0), mHy(m, 26.0))

    // 1. Top Sweeping Full-Width VFD Power Bar (-1.5 .. 7.2 kW or -1.0 .. +1.0 G)
    let barAreaH = dClamp(work.height * 0.255, mHy(m, 88.0), mHy(m, 185.0))
    let barRect = DashRect(
        x: work.minX + padX,
        y: work.minY + padTop,
        width: dMax(120.0, work.width - padX * 2.0),
        height: barAreaH
    )
    drawVfdPowerBar(
        canvas: canvas,
        rect: barRect,
        m: m,
        hasPower: hasPower,
        smoothWatts: smoothWatts,
        smoothG: smoothG,
        peakWatts: peakWatts,
        gPeak: ctx.fx.gPeak,
        nitroMix: nitroMix,
        nitroPrimary: nitroPrimary,
        compact: false
    )

    // 2. Vertical Bands Below Bar (with automatic bottomRight keepout & TPMS reservation)
    let footerH = dClamp(work.height * 0.115, mHy(m, 38.0), mHy(m, 64.0))
    let hasTPMS = hasPriorityTirePressure(ctx)
    let tpmsH = hasTPMS ? mHy(m, 26.0) : 0.0
    let footerTopY = work.maxY - footerH
    let midTopY = barRect.maxY + mHy(m, 4.0)
    let midBotY = footerTopY - tpmsH - mHy(m, 4.0)
    let midH = dMax(90.0, midBotY - midTopY)
    let midCy = midTopY + midH * 0.50

    // Detect bottom-right keepout so right wing & footer never collide
    var rightLimitX = work.maxX - padX
    var hasBottomRightKeepout = false
    if sp.floatingAnchor == KeepoutAnchor.bottomRight {
        if let fk = sp.floatingKeepout {
            rightLimitX = dMin(rightLimitX, fk.minX - mWx(m, 14.0))
            hasBottomRightKeepout = true
        }
    }
    let usableX0 = work.minX + padX
    let usableX1 = dMax(usableX0 + 220.0, rightLimitX)
    let usableW = usableX1 - usableX0

    // 3. Hot-Pluggable Navigation Viewport (slides into left wing; left telemetry yields cleanly)
    let navW = dClamp(usableW * 0.305, mWx(m, 190.0), mWx(m, 330.0))
    let customNavRect = DashRect(
        x: usableX0,
        y: midTopY + mHy(m, 6.0),
        width: navW,
        height: dMax(84.0, midH - mHy(m, 12.0))
    )
    if navEase > 0.01 {
        let navPlacement = SlotPlacement(rect: customNavRect, alpha: navEase, scale: 1.0)
        drawNavViewportWidget(
            canvas: canvas,
            slot: navPlacement,
            slideOffsetX: stage.navSlideOffsetX,
            ctx: ctx,
            pal: vfdPalette,
            frameStyle: NavFrameStyle.seamlessVignette
        )
    }

    // 4. Center Hero Speed (7-segment VFD with ghost segments)
    let rightWingW = dLerp(usableW * 0.255, usableW * 0.245, navEase)
    let rightEdgeX = usableX1
    let leftZoneW = usableW * 0.285
    let speedNoNavCx = usableX0 + leftZoneW + (usableW - leftZoneW - rightWingW) * 0.5
    let speedNavCx = (customNavRect.maxX + mWx(m, 14.0)) + ((rightEdgeX - rightWingW) - (customNavRect.maxX + mWx(m, 14.0))) * 0.5
    let speedCx = dLerp(speedNoNavCx, speedNavCx, navEase)
    let speedZoneW = dLerp(usableW - leftZoneW - rightWingW, (rightEdgeX - rightWingW) - customNavRect.maxX - mWx(m, 20.0), navEase)

    let speedInt = iMax(0, roundInt(s.speedKmh))
    let speedDigits = speedInt >= 100 ? 3 : 2
    let speedColor = nitroMix > 0.05
        ? mixColor(vfdMintHot, lightenColor(nitroPrimary, 0.55), nitroMix * 0.72)
        : (redlineRatio > 0.35 ? mixColor(vfdMintHot, rgba(255.0, 214.0, 198.0), redlineRatio * 0.55) : vfdMintHot)
    let speedGlow = nitroMix > 0.05
        ? withAlpha(nitroPrimary, 0.44 * nitroMix)
        : (redlineRatio > 0.25 ? withAlpha(vfdRed, 0.30 * redlineRatio) : withAlpha(vfdMint, 0.28))

    let maxHForSpeed = midH * 0.73
    let maxWForSpeed = speedZoneW * (speedDigits >= 3 ? 0.90 : 0.84)
    let speedDigitHFromW = speedDigits >= 3 ? (maxWForSpeed / 2.02) : (maxWForSpeed / 1.38)
    let speedDigitH = dClamp(dMin(maxHForSpeed, speedDigitHFromW), mHy(m, 70.0), mHy(m, 260.0))
    let kmhPt = dClamp(speedDigitH * 0.195, mSp(m, 16.0), mSp(m, 34.0))
    let speedCenterY = midCy - kmhPt * 0.58

    drawVfdIntNumber(
        canvas: canvas,
        value: speedInt,
        minSlots: speedDigits,
        x: speedCx,
        cy: speedCenterY,
        digitH: speedDigitH,
        color: speedColor,
        ghostColor: vfdMintGhost,
        glowColor: speedGlow,
        align: DashTextAlign.center,
        showLeadingZero: false
    )
    canvas.drawText(
        text: "km/h",
        x: speedCx,
        y: speedCenterY + speedDigitH * 0.50 + kmhPt * 0.72,
        size: kmhPt,
        weight: DashFontWeight.bold,
        color: withAlpha(vfdTextMain, 0.92),
        align: DashTextAlign.center,
        skew: -0.04,
        kern: 1.0
    )

    // 5. Left Wing (Source Status + Battery Canister + 7-Seg % + Amber 7-Seg V)
    let leftAlpha = 1.0 - navEase
    if leftAlpha > 0.02 {
        let slideDx = (1.0 - leftAlpha) * mWx(m, 28.0)
        drawVfdLeftWingFull(
            canvas: canvas,
            ctx: ctx,
            m: m,
            xLeft: usableX0 - slideDx,
            topY: midTopY + mHy(m, 6.0),
            botY: midBotY - mHy(m, 6.0),
            maxW: leftZoneW,
            alpha: leftAlpha
        )
    }

    // 6. Right Wing (Clock + Power 7-Seg W + Current 7-Seg A)
    drawVfdRightWingFull(
        canvas: canvas,
        ctx: ctx,
        m: m,
        xRight: rightEdgeX,
        topY: midTopY + mHy(m, 6.0),
        botY: midBotY - mHy(m, 6.0),
        maxW: rightWingW,
        hasPower: hasPower,
        smoothWatts: smoothWatts,
        smoothG: smoothG,
        accent: accent,
        compact: navEase > 0.45
    )

    // 7. Priority Frameless TPMS Row (0px when no sensors)
    if hasTPMS {
        let tpW = dMin(usableW, mWx(m, 460.0))
        let tpRect = DashRect(
            x: usableX0 + (usableW - tpW) * 0.5,
            y: footerTopY - tpmsH - mHy(m, 2.0),
            width: tpW,
            height: mHy(m, 24.0)
        )
        drawTirePressureWidget(canvas: canvas, rect: tpRect, ctx: ctx, pal: vfdPalette, showFrame: false)
    }

    // 8. Hairline + Bottom Footer Strip
    let footLineW = hasBottomRightKeepout ? usableW : (work.width - padX * 2.0)
    canvas.fillLinearGradient(
        rect: DashRect(x: usableX0, y: footerTopY, width: footLineW, height: mLine(m, 1.5)),
        x1: usableX0, y1: footerTopY, x2: usableX0 + footLineW, y2: footerTopY,
        colors: [withAlpha(vfdHairline, 0.25), rgba(78.0, 178.0, 148.0, 0.55), withAlpha(vfdHairline, 0.25)],
        locations: [0.0, 0.5, 1.0]
    )

    let footY = footerTopY + footerH * 0.54
    let footPt = dClamp(footerH * 0.36, mSp(m, 14.0), mSp(m, 22.0))
    let avgStr: String
    if let rng = s.vehicleRangeKm {
        if ctx.battery.voltageText != nil && !hasBottomRightKeepout {
            avgStr = "RNG \(fmt0(rng)) · AVG \(fmt1(s.avgSpeedKmh))"
        } else {
            avgStr = "AVG \(fmt1(s.avgSpeedKmh)) km/h"
        }
    } else {
        avgStr = "AVG \(fmt1(s.avgSpeedKmh)) km/h"
    }
    canvas.drawText(
        text: avgStr,
        x: usableX0,
        y: footY,
        size: footPt,
        weight: DashFontWeight.bold,
        color: vfdTextSub,
        align: DashTextAlign.left,
        monoDigits: true
    )

    let tripCx = hasBottomRightKeepout ? (usableX0 + usableW * 0.54) : work.midX
    canvas.drawText(
        text: "TRIP \(fmt1(s.displayedTripDistanceKm)) km",
        x: tripCx,
        y: footY,
        size: footPt,
        weight: DashFontWeight.bold,
        color: vfdTextMain,
        align: DashTextAlign.center,
        monoDigits: true
    )

    let rightFootText: String
    if hasPower {
        if hasBottomRightKeepout {
            rightFootText = "PK \(roundInt(s.peakPowerWatts))W"
        } else {
            rightFootText = "PK \(roundInt(s.peakPowerWatts))W  ·  MAX \(roundInt(s.maxSpeedKmh))"
        }
    } else {
        rightFootText = "MAX \(roundInt(s.maxSpeedKmh)) km/h"
    }
    canvas.drawText(
        text: rightFootText,
        x: usableX1,
        y: footY,
        size: footPt,
        weight: DashFontWeight.bold,
        color: vfdTextSub,
        align: DashTextAlign.right,
        monoDigits: true
    )
}

// MARK: - Mode B: Top Floating Keepout Layout (Ninebot 4.3" / 5" / 7" & Mirrored top_left_dock)

private func drawVfdKeepoutLayout(
    canvas: DashCanvas,
    ctx: DashThemeContext,
    stage: ResponsiveStage,
    m: DashScaleMetrics,
    sp: DashScreenProfile,
    hasPower: Bool,
    smoothWatts: Double,
    smoothG: Double,
    peakWatts: Double,
    accent: DashColor,
    redlineRatio: Double,
    nitroMix: Double,
    nitroPrimary: DashColor,
    navEase: Double
) {
    let s = ctx.s
    let work = stage.workRect
    let isCompact = m.isCompactScreen
    let padX = isCompact ? mWx(m, 14.0) : mWx(m, 18.0)

    // 1. Hot-Pluggable Navigation Viewport in stage.navSlot (auto-mirrored when topLeft keepout!)
    if navEase > 0.01 {
        drawNavViewportWidget(
            canvas: canvas,
            slot: stage.navSlot,
            slideOffsetX: stage.navSlideOffsetX,
            ctx: ctx,
            pal: vfdPalette,
            frameStyle: NavFrameStyle.seamlessVignette
        )
    }

    // 2. Upper Free Hero Zone (strictly clear of the native floating card!)
    let heroR = stage.upperHeroSlot.rect
    let topRowY = heroR.minY + (isCompact ? mHy(m, 14.0) : mHy(m, 18.0))
    let statusPt = isCompact ? mSp(m, 10.0) : mSp(m, 13.0)
    let srcLabel = vfdSourceLabel(s: s)
    let srcInfo = sourceIndicator(s: s, darkStyle: true)

    // Tiny status + clock bar tucked neatly above hero speed
    if navEase < 0.75 {
        let topAlpha = dClamp(1.0 - navEase * 1.35, 0.0, 1.0)
        let dotR = isCompact ? mPx(m, 4.0) : mPx(m, 4.5)
        canvas.fillCircle(
            cx: heroR.minX + dotR,
            cy: topRowY,
            radius: dotR,
            color: withAlpha(srcInfo.color, 0.96 * topAlpha)
        )
        canvas.drawText(
            text: srcLabel,
            x: heroR.minX + dotR * 2.0 + mWx(m, 6.0),
            y: topRowY,
            size: statusPt,
            weight: DashFontWeight.bold,
            color: withAlpha(vfdTextSub, 0.92 * topAlpha),
            align: DashTextAlign.left,
            kern: 0.6
        )
        canvas.drawText(
            text: snapshotClockText(s),
            x: heroR.maxX,
            y: topRowY,
            size: isCompact ? mSp(m, 15.0) : mSp(m, 22.0),
            weight: DashFontWeight.heavy,
            color: withAlpha(vfdMintHot, 0.95 * topAlpha),
            align: DashTextAlign.right,
            monoDigits: true,
            glowColor: withAlpha(vfdMint, 0.28 * topAlpha),
            skew: -0.10
        )
    } else {
        // When nav occupies side slot, show compact clock aligned opposite nav
        canvas.drawText(
            text: snapshotClockText(s),
            x: heroR.midX,
            y: topRowY,
            size: isCompact ? mSp(m, 13.5) : mSp(m, 18.0),
            weight: DashFontWeight.heavy,
            color: withAlpha(vfdMintHot, 0.92),
            align: DashTextAlign.center,
            monoDigits: true,
            glowColor: withAlpha(vfdMint, 0.24),
            skew: -0.10
        )
    }

    // Gigantic 7-segment VFD speed inside heroR
    let speedInt = iMax(0, roundInt(s.speedKmh))
    let speedDigits = speedInt >= 100 ? 3 : 2
    let speedColor = nitroMix > 0.05
        ? mixColor(vfdMintHot, lightenColor(nitroPrimary, 0.55), nitroMix * 0.72)
        : (redlineRatio > 0.35 ? mixColor(vfdMintHot, rgba(255.0, 214.0, 198.0), redlineRatio * 0.55) : vfdMintHot)
    let speedGlow = nitroMix > 0.05
        ? withAlpha(nitroPrimary, 0.44 * nitroMix)
        : (redlineRatio > 0.25 ? withAlpha(vfdRed, 0.30 * redlineRatio) : withAlpha(vfdMint, 0.28))

    let availHeroH = dMax(40.0, heroR.maxY - (topRowY + statusPt * 0.65) - mHy(m, 8.0))
    let maxH = availHeroH * 0.76
    let maxW = heroR.width * (speedDigits >= 3 ? 0.90 : 0.80)
    let digitHFromW = speedDigits >= 3 ? (maxW / 2.04) : (maxW / 1.40)
    let speedDigitH = dClamp(dMin(maxH, digitHFromW), isCompact ? 42.0 : 62.0, mHy(m, 178.0))
    let kmhPt = dClamp(speedDigitH * 0.21, isCompact ? 10.5 : 14.0, mSp(m, 26.0))
    let speedCenterY = (topRowY + statusPt * 0.55) + availHeroH * 0.46 - kmhPt * 0.36

    drawVfdIntNumber(
        canvas: canvas,
        value: speedInt,
        minSlots: speedDigits,
        x: heroR.midX,
        cy: speedCenterY,
        digitH: speedDigitH,
        color: speedColor,
        ghostColor: vfdMintGhost,
        glowColor: speedGlow,
        align: DashTextAlign.center,
        showLeadingZero: false
    )
    canvas.drawText(
        text: "km/h",
        x: heroR.midX,
        y: speedCenterY + speedDigitH * 0.50 + kmhPt * 0.66,
        size: kmhPt,
        weight: DashFontWeight.bold,
        color: withAlpha(vfdTextMain, 0.92),
        align: DashTextAlign.center,
        kern: 0.9
    )

    // 3. Full-Width Iconic VFD Sweeping Power Bar RIGHT BELOW the Floating Keepout!
    let midRect = stage.midLoadSlot.rect
    let barRect = DashRect(
        x: work.minX + padX,
        y: midRect.minY + mHy(m, 2.0),
        width: dMax(120.0, work.width - padX * 2.0),
        height: dMax(46.0, midRect.height - mHy(m, 4.0))
    )
    drawVfdPowerBar(
        canvas: canvas,
        rect: barRect,
        m: m,
        hasPower: hasPower,
        smoothWatts: smoothWatts,
        smoothG: smoothG,
        peakWatts: peakWatts,
        gPeak: ctx.fx.gPeak,
        nitroMix: nitroMix,
        nitroPrimary: nitroPrimary,
        compact: isCompact
    )

    // 4. Lower Full-Width Telemetry Deck (Battery | Trip+TPMS | Power+Current)
    let lowTopY = midRect.maxY + mHy(m, 4.0)
    let lowBotY = work.maxY - (isCompact ? mHy(m, 6.0) : mHy(m, 10.0))
    let footLineH = mLine(m, 1.4)
    canvas.fillLinearGradient(
        rect: DashRect(x: work.minX + padX, y: lowTopY, width: work.width - padX * 2.0, height: footLineH),
        x1: work.minX + padX, y1: lowTopY, x2: work.maxX - padX, y2: lowTopY,
        colors: [withAlpha(vfdHairline, 0.20), rgba(78.0, 178.0, 148.0, 0.45), withAlpha(vfdHairline, 0.20)],
        locations: [0.0, 0.5, 1.0]
    )

    let deckTop = lowTopY + mHy(m, 6.0)
    let deckH = dMax(32.0, lowBotY - deckTop)
    let hasTPMS = hasPriorityTirePressure(ctx)
    let footTextPt = isCompact ? mSp(m, 9.8) : mSp(m, 13.5)
    let footY = lowBotY - footTextPt * 0.58

    // Left: compact battery canister + 7-seg % + amber voltage (or GPS MAX fallback)
    let leftX = work.minX + padX
    if ctx.battery.hasData {
        let canH = dClamp(deckH * 0.64, isCompact ? 26.0 : 40.0, mHy(m, 64.0))
        let canW = canH * 0.46
        let pct = ctx.battery.percent ?? 0
        let canY = deckTop + (deckH - footTextPt * 1.1 - canH) * 0.5
        drawVfdBatteryCanister(
            canvas: canvas,
            x: leftX,
            y: dMax(deckTop, canY),
            w: canW,
            h: canH,
            percent: pct,
            alpha: 1.0
        )
        let numX = leftX + canW + (isCompact ? mWx(m, 8.0) : mWx(m, 12.0))
        let pctH = dClamp(canH * 0.44, isCompact ? 13.0 : 20.0, mHy(m, 28.0))
        let pctCy = dMax(deckTop, canY) + pctH * 0.58
        if let pctVal = ctx.battery.percent {
            let pctEndX = drawVfdIntNumber(
                canvas: canvas,
                value: pctVal,
                minSlots: 2,
                x: numX,
                cy: pctCy,
                digitH: pctH,
                color: vfdMintHot,
                ghostColor: vfdMintGhost,
                glowColor: withAlpha(vfdMint, 0.24),
                align: DashTextAlign.left,
                showLeadingZero: false
            )
            canvas.drawText(
                text: "%",
                x: pctEndX + mWx(m, 3.0),
                y: pctCy + pctH * 0.14,
                size: pctH * 0.62,
                weight: DashFontWeight.bold,
                color: vfdTextMain,
                align: DashTextAlign.left
            )
        }
        if let v = ctx.battery.voltageVolts {
            let vH = pctH * 0.78
            let vCy = dMax(deckTop, canY) + canH - vH * 0.45
            let vEndX = drawVfdFixed1Number(
                canvas: canvas,
                value: v,
                minIntSlots: 2,
                x: numX,
                cy: vCy,
                digitH: vH,
                color: vfdAmber,
                ghostColor: vfdAmberGhost,
                glowColor: withAlpha(vfdAmber, 0.28),
                align: DashTextAlign.left
            )
            canvas.drawText(
                text: "V",
                x: vEndX + mWx(m, 3.0),
                y: vCy + vH * 0.12,
                size: vH * 0.66,
                weight: DashFontWeight.bold,
                color: vfdAmber,
                align: DashTextAlign.left
            )
        }
    } else {
        let maxH = dClamp(deckH * 0.34, isCompact ? 15.0 : 22.0, mHy(m, 32.0))
        canvas.drawText(
            text: "MAX",
            x: leftX,
            y: deckTop + mHy(m, 8.0),
            size: isCompact ? mSp(m, 9.5) : mSp(m, 12.0),
            weight: DashFontWeight.bold,
            color: vfdTextMuted,
            align: DashTextAlign.left,
            kern: 0.8
        )
        let mEndX = drawVfdIntNumber(
            canvas: canvas,
            value: iMax(0, roundInt(s.maxSpeedKmh)),
            minSlots: 2,
            x: leftX,
            cy: deckTop + mHy(m, 18.0) + maxH * 0.52,
            digitH: maxH,
            color: vfdMintHot,
            ghostColor: vfdMintGhost,
            glowColor: withAlpha(vfdMint, 0.24),
            align: DashTextAlign.left,
            showLeadingZero: false
        )
        canvas.drawText(
            text: "km/h",
            x: mEndX + mWx(m, 4.0),
            y: deckTop + mHy(m, 18.0) + maxH * 0.66,
            size: maxH * 0.45,
            weight: DashFontWeight.bold,
            color: vfdTextSub,
            align: DashTextAlign.left
        )
    }
    canvas.drawText(
        text: "AVG \(fmt1(s.avgSpeedKmh))",
        x: leftX,
        y: footY,
        size: footTextPt,
        weight: DashFontWeight.bold,
        color: vfdTextSub,
        align: DashTextAlign.left,
        monoDigits: true
    )

    // Center: TRIP + priority TPMS (0px when no sensors)
    let centerW = (work.width - padX * 2.0) * 0.34
    let centerCx = work.midX
    if hasTPMS {
        let tpH = isCompact ? mHy(m, 20.0) : mHy(m, 26.0)
        let tpY = deckTop + (deckH - footTextPt * 1.15 - tpH) * 0.5
        let tpRect = DashRect(x: centerCx - centerW * 0.52, y: tpY, width: centerW * 1.04, height: tpH)
        drawTirePressureWidget(canvas: canvas, rect: tpRect, ctx: ctx, pal: vfdPalette, showFrame: false)
    }
    canvas.drawText(
        text: "TRIP \(fmt1(s.displayedTripDistanceKm)) km",
        x: centerCx,
        y: footY,
        size: footTextPt,
        weight: DashFontWeight.bold,
        color: vfdTextMain,
        align: DashTextAlign.center,
        monoDigits: true
    )

    // Right: Power 7-Seg W + Current 7-Seg A (or LONG-G)
    let rightX = work.maxX - padX
    var hasCur = false
    var curAmps = 0.0
    if hasPower {
        if let v = ctx.battery.voltageVolts {
            if v >= 10.0 {
                hasCur = true
                curAmps = smoothWatts / v
            }
        }
    }
    let pwrH = dClamp(deckH * (hasCur ? 0.30 : 0.42), isCompact ? 13.0 : 19.0, mHy(m, 28.0))
    let pwrCy = deckTop + (hasCur ? (pwrH * 0.72) : ((deckH - footTextPt) * 0.48))
    let pwrCol = lightenColor(accent, 0.20)
    let pwrGhost = hasPower && smoothWatts > 4900.0 ? vfdRedGhost : vfdMintGhost
    if hasPower {
        let unitW = isCompact ? mWx(m, 18.0) : mWx(m, 26.0)
        canvas.drawText(
            text: "W",
            x: rightX,
            y: pwrCy + pwrH * 0.14,
            size: pwrH * 0.68,
            weight: DashFontWeight.bold,
            color: accent,
            align: DashTextAlign.right
        )
        let pVal = roundInt(smoothWatts)
        drawVfdIntNumber(
            canvas: canvas,
            value: pVal,
            minSlots: dAbs(toDouble(pVal)) >= 1000.0 ? 4 : 3,
            x: rightX - unitW,
            cy: pwrCy,
            digitH: pwrH,
            color: pwrCol,
            ghostColor: pwrGhost,
            glowColor: withAlpha(accent, 0.18),
            align: DashTextAlign.right,
            showLeadingZero: false
        )
        if hasCur {
            let curH = pwrH * 0.86
            let curCy = pwrCy + pwrH * 0.50 + mHy(m, 10.0) + curH * 0.45
            canvas.drawText(
                text: "A",
                x: rightX,
                y: curCy + curH * 0.12,
                size: curH * 0.68,
                weight: DashFontWeight.bold,
                color: vfdMint,
                align: DashTextAlign.right
            )
            drawVfdFixed1Number(
                canvas: canvas,
                value: curAmps,
                minIntSlots: 2,
                x: rightX - unitW,
                cy: curCy,
                digitH: curH,
                color: lightenColor(vfdMint, 0.20),
                ghostColor: vfdMintGhost,
                glowColor: withAlpha(vfdMint, 0.16),
                align: DashTextAlign.right
            )
        }
        canvas.drawText(
            text: "PK \(roundInt(s.peakPowerWatts))W",
            x: rightX,
            y: footY,
            size: footTextPt,
            weight: DashFontWeight.bold,
            color: vfdTextSub,
            align: DashTextAlign.right,
            monoDigits: true
        )
    } else {
        let gUnitW = isCompact ? mWx(m, 14.0) : mWx(m, 20.0)
        canvas.drawText(
            text: "G",
            x: rightX,
            y: pwrCy + pwrH * 0.14,
            size: pwrH * 0.68,
            weight: DashFontWeight.bold,
            color: accent,
            align: DashTextAlign.right
        )
        drawVfdFixed1Number(
            canvas: canvas,
            value: smoothG,
            minIntSlots: 1,
            x: rightX - gUnitW,
            cy: pwrCy,
            digitH: pwrH,
            color: pwrCol,
            ghostColor: vfdMintGhost,
            glowColor: withAlpha(accent, 0.28),
            align: DashTextAlign.right
        )
        canvas.drawText(
            text: "MAX \(roundInt(s.maxSpeedKmh))",
            x: rightX,
            y: footY,
            size: footTextPt,
            weight: DashFontWeight.bold,
            color: vfdTextSub,
            align: DashTextAlign.right,
            monoDigits: true
        )
    }
}

// MARK: - Full-Width Wing Helpers (Mode A)

private func drawVfdLeftWingFull(
    canvas: DashCanvas,
    ctx: DashThemeContext,
    m: DashScaleMetrics,
    xLeft: Double,
    topY: Double,
    botY: Double,
    maxW: Double,
    alpha: Double
) {
    let s = ctx.s
    let srcInfo = sourceIndicator(s: s, darkStyle: true)
    let srcLabel = vfdSourceLabel(s: s)
    let spanH = dMax(80.0, botY - topY)

    // 1. Source Link Badge
    let dotR = mPx(m, 5.0)
    let statusY = topY + mHy(m, 12.0)
    canvas.fillCircle(cx: xLeft + dotR, cy: statusY, radius: dotR, color: withAlpha(srcInfo.color, 0.96 * alpha))
    canvas.drawText(
        text: srcLabel,
        x: xLeft + dotR * 2.0 + mWx(m, 10.0),
        y: statusY,
        size: mSp(m, 14.5),
        weight: DashFontWeight.bold,
        color: withAlpha(vfdTextSub, 0.92 * alpha),
        align: DashTextAlign.left,
        kern: 1.0
    )

    // 2. Battery Canister + 7-Seg % + Amber 7-Seg Voltage (or GPS MAX Speed fallback)
    if ctx.battery.hasData {
        let canH = dClamp(spanH * 0.56, mHy(m, 68.0), mHy(m, 140.0))
        let canW = dClamp(canH * 0.44, mWx(m, 30.0), mWx(m, 60.0))
        let canY = botY - canH - mHy(m, 8.0)
        let pct = ctx.battery.percent ?? 0

        drawVfdBatteryCanister(
            canvas: canvas,
            x: xLeft,
            y: canY,
            w: canW,
            h: canH,
            percent: pct,
            alpha: alpha
        )

        let infoX = xLeft + canW + mWx(m, 16.0)
        let availInfoW = dMax(60.0, maxW - canW - mWx(m, 20.0))
        let lblPt = dClamp(canH * 0.145, mSp(m, 12.0), mSp(m, 18.0))
        canvas.drawText(
            text: "BATTERY",
            x: infoX,
            y: canY + lblPt * 0.60,
            size: lblPt,
            weight: DashFontWeight.bold,
            color: withAlpha(vfdTextSub, 0.88 * alpha),
            align: DashTextAlign.left,
            kern: 1.1
        )

        // 7-Seg SOC %
        let pctH = dClamp(dMin(canH * 0.34, availInfoW / 2.25), mHy(m, 24.0), mHy(m, 52.0))
        let pctCy = canY + lblPt + pctH * 0.68
        if let pctVal = ctx.battery.percent {
            let pctEndX = drawVfdIntNumber(
                canvas: canvas,
                value: pctVal,
                minSlots: 2,
                x: infoX,
                cy: pctCy,
                digitH: pctH,
                color: withAlpha(vfdMintHot, alpha),
                ghostColor: withAlpha(vfdMintGhost, alpha),
                glowColor: withAlpha(vfdMint, 0.14 * alpha),
                align: DashTextAlign.left,
                showLeadingZero: false
            )
            canvas.drawText(
                text: "%",
                x: pctEndX + mWx(m, 6.0),
                y: pctCy + pctH * 0.14,
                size: pctH * 0.66,
                weight: DashFontWeight.bold,
                color: withAlpha(vfdTextMain, alpha),
                align: DashTextAlign.left
            )
        } else if let rng = s.vehicleRangeKm {
            canvas.drawText(
                text: "\(fmt0(rng)) km",
                x: infoX,
                y: pctCy,
                size: mSp(m, 24.0),
                weight: DashFontWeight.heavy,
                color: withAlpha(vfdMintHot, alpha),
                align: DashTextAlign.left,
                monoDigits: true
            )
        }

        // Amber 7-Seg Pack Voltage (73.9 V)
        if let v = ctx.battery.voltageVolts {
            let vH = dClamp(dMin(canH * 0.265, availInfoW / 3.15), mHy(m, 20.0), mHy(m, 40.0))
            let vCy = canY + canH - vH * 0.44
            let vEndX = drawVfdFixed1Number(
                canvas: canvas,
                value: v,
                minIntSlots: 2,
                x: infoX,
                cy: vCy,
                digitH: vH,
                color: withAlpha(vfdAmber, alpha),
                ghostColor: withAlpha(vfdAmberGhost, alpha),
                glowColor: withAlpha(vfdAmber, 0.15 * alpha),
                align: DashTextAlign.left
            )
            canvas.drawText(
                text: "V",
                x: vEndX + mWx(m, 6.0),
                y: vCy + vH * 0.12,
                size: vH * 0.72,
                weight: DashFontWeight.bold,
                color: withAlpha(vfdAmber, alpha),
                align: DashTextAlign.left
            )
        }
    } else {
        // Pure GPS Fallback (never leaks phone battery!)
        let maxH = dClamp(spanH * 0.28, mHy(m, 34.0), mHy(m, 58.0))
        let midY = topY + spanH * 0.56
        canvas.drawText(
            text: "MAX SPEED",
            x: xLeft,
            y: midY - maxH * 0.85,
            size: mSp(m, 13.0),
            weight: DashFontWeight.bold,
            color: withAlpha(vfdTextMuted, 0.92 * alpha),
            align: DashTextAlign.left,
            kern: 1.0
        )
        let mEndX = drawVfdIntNumber(
            canvas: canvas,
            value: iMax(0, roundInt(s.maxSpeedKmh)),
            minSlots: 2,
            x: xLeft,
            cy: midY,
            digitH: maxH,
            color: withAlpha(vfdMintHot, alpha),
            ghostColor: withAlpha(vfdMintGhost, alpha),
            glowColor: withAlpha(vfdMint, 0.26 * alpha),
            align: DashTextAlign.left,
            showLeadingZero: false
        )
        canvas.drawText(
            text: "km/h",
            x: mEndX + mWx(m, 6.0),
            y: midY + maxH * 0.22,
            size: mSp(m, 16.0),
            weight: DashFontWeight.bold,
            color: withAlpha(vfdTextSub, alpha),
            align: DashTextAlign.left
        )
    }
}

private func drawVfdRightWingFull(
    canvas: DashCanvas,
    ctx: DashThemeContext,
    m: DashScaleMetrics,
    xRight: Double,
    topY: Double,
    botY: Double,
    maxW: Double,
    hasPower: Bool,
    smoothWatts: Double,
    smoothG: Double,
    accent: DashColor,
    compact: Bool
) {
    let s = ctx.s
    let spanH = dMax(80.0, botY - topY)

    // 1. Top-Right Luminous Clock
    let clkPt = dClamp(spanH * (compact ? 0.14 : 0.17), mSp(m, 22.0), mSp(m, 40.0))
    canvas.drawText(
        text: snapshotClockText(s),
        x: xRight,
        y: topY + clkPt * 0.56,
        size: clkPt,
        weight: DashFontWeight.heavy,
        color: vfdMintHot,
        align: DashTextAlign.right,
        monoDigits: true,
        glowColor: withAlpha(vfdMint, 0.30),
        skew: -0.14
    )

    // 2. Output Power (7-Seg W) + Bus Current (7-Seg A)
    var hasCur = false
    var curAmps = 0.0
    if hasPower {
        if let v = ctx.battery.voltageVolts {
            if v >= 10.0 {
                hasCur = true
                curAmps = smoothWatts / v
            }
        }
    }

    let lblPt = dClamp(spanH * 0.072, mSp(m, 11.5), mSp(m, 16.0))
    let unitW = compact ? mWx(m, 26.0) : mWx(m, 34.0)
    let availNumW = dMax(64.0, maxW - unitW - mWx(m, 10.0))
    let pwrH = dClamp(dMin(spanH * 0.195, availNumW / 3.05), mHy(m, 22.0), mHy(m, 40.0))
    let pwrTitle = hasPower ? (smoothWatts < -40.0 ? "REGEN" : "POWER") : "LONG-G"
    let pwrColor = lightenColor(accent, 0.24)
    let pwrGhost = hasPower && smoothWatts > 4900.0 ? vfdRedGhost : vfdMintGhost

    let pwrCy = hasCur ? (botY - pwrH * 2.32) : (botY - pwrH * 1.15)
    canvas.drawText(
        text: pwrTitle,
        x: xRight,
        y: pwrCy - pwrH * 0.62 - lblPt * 0.60,
        size: lblPt,
        weight: DashFontWeight.bold,
        color: vfdTextSub,
        align: DashTextAlign.right,
        kern: 1.0
    )

    if hasPower {
        let pVal = roundInt(smoothWatts)
        canvas.drawText(
            text: "W",
            x: xRight,
            y: pwrCy + pwrH * 0.15,
            size: pwrH * 0.66,
            weight: DashFontWeight.bold,
            color: accent,
            align: DashTextAlign.right
        )
        drawVfdIntNumber(
            canvas: canvas,
            value: pVal,
            minSlots: dAbs(toDouble(pVal)) >= 1000.0 ? 4 : 3,
            x: xRight - unitW,
            cy: pwrCy,
            digitH: pwrH,
            color: pwrColor,
            ghostColor: pwrGhost,
            glowColor: withAlpha(accent, 0.18),
            align: DashTextAlign.right,
            showLeadingZero: false
        )
    } else {
        canvas.drawText(
            text: "G",
            x: xRight,
            y: pwrCy + pwrH * 0.15,
            size: pwrH * 0.66,
            weight: DashFontWeight.bold,
            color: accent,
            align: DashTextAlign.right
        )
        drawVfdFixed1Number(
            canvas: canvas,
            value: smoothG,
            minIntSlots: 1,
            x: xRight - unitW,
            cy: pwrCy,
            digitH: pwrH,
            color: pwrColor,
            ghostColor: vfdMintGhost,
            glowColor: withAlpha(accent, 0.16),
            align: DashTextAlign.right
        )
    }

    if hasCur {
        let curH = pwrH * 0.96
        let curCy = botY - curH * 0.56
        canvas.drawText(
            text: "CURRENT",
            x: xRight,
            y: curCy - curH * 0.62 - lblPt * 0.60,
            size: lblPt,
            weight: DashFontWeight.bold,
            color: vfdTextSub,
            align: DashTextAlign.right,
            kern: 1.0
        )
        canvas.drawText(
            text: "A",
            x: xRight,
            y: curCy + curH * 0.15,
            size: curH * 0.66,
            weight: DashFontWeight.bold,
            color: vfdMint,
            align: DashTextAlign.right
        )
        drawVfdFixed1Number(
            canvas: canvas,
            value: curAmps,
            minIntSlots: 2,
            x: xRight - unitW,
            cy: curCy,
            digitH: curH,
            color: lightenColor(vfdMint, 0.24),
            ghostColor: vfdMintGhost,
            glowColor: withAlpha(vfdMint, 0.16),
            align: DashTextAlign.right
        )
    }
}

private func vfdSourceLabel(s: TelemetrySnapshot) -> String {
    if s.telemetrySource == TelemetrySource.externalController && s.batterySourceKind == BatterySourceKind.smartBMS {
        return "CTRL · BMS"
    }
    if s.telemetrySource == TelemetrySource.externalController {
        return "CTRL LIVE"
    }
    if s.batterySourceKind == BatterySourceKind.smartBMS {
        return "BMS LIVE"
    }
    return sourceIndicator(s: s, darkStyle: true).label
}

// MARK: - Sweeping Slanted VFD Power / G-Force Bar Graph (-1.5 .. 7.2 kW)

private func drawVfdPowerBar(
    canvas: DashCanvas,
    rect: DashRect,
    m: DashScaleMetrics,
    hasPower: Bool,
    smoothWatts: Double,
    smoothG: Double,
    peakWatts: Double,
    gPeak: Double,
    nitroMix: Double,
    nitroPrimary: DashColor,
    compact: Bool
) {
    let lblPt = dClamp(rect.height * (compact ? 0.22 : 0.185), compact ? 10.0 : 12.0, mSp(m, 22.0))
    let captionPt = dClamp(rect.height * (compact ? 0.19 : 0.155), compact ? 9.5 : 11.5, mSp(m, 18.0))
    let barTop = rect.minY + lblPt * 1.18
    let barBot = rect.maxY - captionPt * 1.32
    let barH = dMax(compact ? 18.0 : 28.0, barBot - barTop)
    let slant = dClamp(barH * 0.20, 4.0, 18.0)

    let x0 = rect.minX + slant
    let barSpanW = dMax(100.0, rect.width - slant * 1.6)

    // Total segment count: 36 (6 regen + 20 for 0..5 + 4 for 5..6 + 6 for 6..7.2)
    // On compact 4.3" screen, fewer wider bars prevent H.264 4:2:0 blurring.
    let nRegen = compact ? 4 : 6
    let nMain = compact ? 15 : 20
    let nAmber = compact ? 3 : 4
    let nRed = compact ? 4 : 6
    let totalSegs = nRegen + nMain + nAmber + nRed
    let zoneGapExtra = compact ? mWx(m, 3.0) : mWx(m, 5.5)
    let totalZoneExtras = zoneGapExtra * 3.0
    let gap = dClamp((barSpanW - totalZoneExtras) * (compact ? 0.011 : 0.0068), compact ? 1.8 : 2.6, 5.2)
    let segW = (barSpanW - totalZoneExtras - gap * toDouble(totalSegs - 1)) / toDouble(totalSegs)

    let curKW = hasPower ? dClamp(smoothWatts / 1000.0, vfdRegenMinKW, vfdOutMaxKW) : dClamp(smoothG * 7.2, -1.5, 7.2)
    let peakKW = hasPower ? dClamp(peakWatts / 1000.0, 0.0, vfdOutMaxKW) : dClamp(gPeak * 7.2, 0.0, 7.2)

    // Track zone X coordinates for dividers, underlines & numeric scale labels
    var cursorX = x0
    var xZero = x0
    var xFive = x0
    var xSix = x0
    let xEnd = x0 + barSpanW

    // Draw scale bars segment by segment
    for i in 0..<totalSegs {
        if i == nRegen {
            xZero = cursorX + zoneGapExtra * 0.5
            cursorX = cursorX + zoneGapExtra
        } else if i == nRegen + nMain {
            xFive = cursorX + zoneGapExtra * 0.5
            cursorX = cursorX + zoneGapExtra
        } else if i == nRegen + nMain + nAmber {
            xSix = cursorX + zoneGapExtra * 0.5
            cursorX = cursorX + zoneGapExtra
        }

        let isRegen = i < nRegen
        let isMain = i >= nRegen && i < nRegen + nMain
        let isAmber = i >= nRegen + nMain && i < nRegen + nMain + nAmber
        let isLastRed = i == totalSegs - 1

        // Map segment index -> kW band
        let bandStartKW: Double
        let bandEndKW: Double
        if isRegen {
            bandStartKW = vfdRegenMinKW + toDouble(i) * (1.5 / toDouble(nRegen))
            bandEndKW = vfdRegenMinKW + toDouble(i + 1) * (1.5 / toDouble(nRegen))
        } else if isMain {
            let k = i - nRegen
            bandStartKW = toDouble(k) * (5.0 / toDouble(nMain))
            bandEndKW = toDouble(k + 1) * (5.0 / toDouble(nMain))
        } else if isAmber {
            let k = i - (nRegen + nMain)
            bandStartKW = 5.0 + toDouble(k) * (1.0 / toDouble(nAmber))
            bandEndKW = 5.0 + toDouble(k + 1) * (1.0 / toDouble(nAmber))
        } else {
            let k = i - (nRegen + nMain + nAmber)
            bandStartKW = 6.0 + toDouble(k) * (1.2 / toDouble(nRed))
            bandEndKW = 6.0 + toDouble(k + 1) * (1.2 / toDouble(nRed))
        }

        var isLit = false
        var isPeakSeg = false
        if isRegen {
            if curKW < -0.04 && bandStartKW >= curKW - 0.12 {
                isLit = true
            }
        } else {
            if curKW > 0.04 && bandStartKW <= curKW {
                isLit = true
            }
            if peakKW > 0.35 && peakKW >= bandStartKW && peakKW < bandEndKW {
                isPeakSeg = true
            }
        }

        let litColor: DashColor
        let ghostColor: DashColor
        if isRegen {
            litColor = vfdRegen
            ghostColor = vfdRegenGhost
        } else if isMain {
            litColor = nitroMix > 0.05 ? mixColor(vfdMint, nitroPrimary, nitroMix * 0.65) : vfdMint
            ghostColor = vfdMintGhost
        } else if isAmber {
            litColor = vfdAmber
            ghostColor = vfdAmberGhost
        } else {
            litColor = vfdRed
            ghostColor = vfdRedGhost
        }

        // Far-right 7.2 end-stop always glows subtly red like classic JDM redline limit block
        let fillCol: DashColor
        let coreHighlight: Bool
        if isLit {
            fillCol = litColor
            coreHighlight = true
        } else if isLastRed {
            fillCol = withAlpha(vfdRed, 0.88)
            coreHighlight = true
        } else if isPeakSeg {
            fillCol = withAlpha(lightenColor(litColor, 0.25), 0.78)
            coreHighlight = false
        } else {
            fillCol = ghostColor
            coreHighlight = false
        }

        let p = DashPath()
        p.moveTo(cursorX + slant, barTop)
        p.lineTo(cursorX + segW + slant, barTop)
        p.lineTo(cursorX + segW, barBot)
        p.lineTo(cursorX, barBot)
        p.close()
        canvas.fillPath(path: p, color: fillCol)

        if coreHighlight {
            // Bright center phosphor bevel inside lit segment for real VFD tube depth
            let inner = DashPath()
            let insetX = segW * 0.22
            let insetY = barH * 0.08
            inner.moveTo(cursorX + slant - insetY * (slant / barH) + insetX, barTop + insetY)
            inner.lineTo(cursorX + segW + slant - insetY * (slant / barH) - insetX, barTop + insetY)
            inner.lineTo(cursorX + segW + insetY * (slant / barH) - insetX, barBot - insetY)
            inner.lineTo(cursorX + insetY * (slant / barH) + insetX, barBot - insetY)
            inner.close()
            canvas.fillPath(path: inner, color: withAlpha(lightenColor(fillCol, 0.45), 0.56))
        }

        cursorX = cursorX + segW + gap
    }

    // Slanted zone divider slashes at 0, 5, 6
    let slashW = mLine(m, compact ? 1.5 : 2.1)
    let slashTopExt = barH * 0.08
    let slashBotExt = barH * 0.14
    canvas.drawLine(
        x1: xZero + slant + slashTopExt * (slant / barH), y1: barTop - slashTopExt,
        x2: xZero - slashBotExt * (slant / barH), y2: barBot + slashBotExt,
        color: vfdMint, width: slashW, cap: DashLineCap.butt
    )
    canvas.drawLine(
        x1: xFive + slant + slashTopExt * (slant / barH), y1: barTop - slashTopExt,
        x2: xFive - slashBotExt * (slant / barH), y2: barBot + slashBotExt,
        color: vfdAmber, width: slashW, cap: DashLineCap.butt
    )
    canvas.drawLine(
        x1: xSix + slant + slashTopExt * (slant / barH), y1: barTop - slashTopExt,
        x2: xSix - slashBotExt * (slant / barH), y2: barBot + slashBotExt,
        color: vfdRed, width: slashW, cap: DashLineCap.butt
    )

    // Colored zone underline rails beneath the bar
    let railY = barBot + mHy(m, compact ? 2.5 : 4.0)
    let railW = mLine(m, compact ? 1.5 : 2.2)
    canvas.drawLine(x1: x0, y1: railY, x2: xZero - gap, y2: railY, color: withAlpha(vfdRegen, 0.65), width: railW, cap: DashLineCap.butt)
    canvas.drawLine(x1: xZero, y1: railY, x2: xFive - gap, y2: railY, color: withAlpha(vfdMint, 0.85), width: railW, cap: DashLineCap.butt)
    canvas.drawLine(x1: xFive, y1: railY, x2: xSix - gap, y2: railY, color: withAlpha(vfdAmber, 0.85), width: railW, cap: DashLineCap.butt)
    canvas.drawLine(x1: xSix, y1: railY, x2: xEnd, y2: railY, color: withAlpha(vfdRed, 0.90), width: railW, cap: DashLineCap.butt)

    // Top numeric scale labels
    let lblY = barTop - lblPt * 0.54
    if hasPower {
        canvas.drawText(text: "-1.5", x: x0 + slant, y: lblY, size: lblPt, weight: DashFontWeight.bold, color: vfdRegen, align: DashTextAlign.left, monoDigits: true)
        canvas.drawText(text: "0", x: xZero + slant, y: lblY, size: lblPt, weight: DashFontWeight.bold, color: vfdMint, align: DashTextAlign.center, monoDigits: true)
        for mIdx in 1..<5 {
            let lx = xZero + (xFive - xZero) * (toDouble(mIdx) / 5.0) + slant
            canvas.drawText(text: "\(mIdx)", x: lx, y: lblY, size: lblPt, weight: DashFontWeight.bold, color: vfdMint, align: DashTextAlign.center, monoDigits: true)
        }
        canvas.drawText(text: "5", x: xFive + slant, y: lblY, size: lblPt, weight: DashFontWeight.bold, color: vfdAmber, align: DashTextAlign.center, monoDigits: true)
        canvas.drawText(text: "6", x: xSix + slant, y: lblY, size: lblPt, weight: DashFontWeight.bold, color: vfdRed, align: DashTextAlign.center, monoDigits: true)
        canvas.drawText(text: "7.2", x: xEnd - segW * 0.5 + slant, y: lblY, size: lblPt, weight: DashFontWeight.bold, color: vfdRed, align: DashTextAlign.center, monoDigits: true)
    } else {
        canvas.drawText(text: "-G", x: x0 + slant, y: lblY, size: lblPt, weight: DashFontWeight.bold, color: vfdRegen, align: DashTextAlign.left)
        canvas.drawText(text: "0", x: xZero + slant, y: lblY, size: lblPt, weight: DashFontWeight.bold, color: vfdMint, align: DashTextAlign.center, monoDigits: true)
        canvas.drawText(text: "0.4", x: xZero + (xFive - xZero) * 0.55 + slant, y: lblY, size: lblPt, weight: DashFontWeight.bold, color: vfdMint, align: DashTextAlign.center, monoDigits: true)
        canvas.drawText(text: "0.7", x: xFive + slant, y: lblY, size: lblPt, weight: DashFontWeight.bold, color: vfdAmber, align: DashTextAlign.center, monoDigits: true)
        canvas.drawText(text: "1.0G", x: xEnd + slant * 0.65, y: lblY, size: lblPt, weight: DashFontWeight.bold, color: vfdRed, align: DashTextAlign.right, monoDigits: true)
    }

    // Centered subtitle below bar
    canvas.drawText(
        text: hasPower ? "POWER · kW" : "ACCEL · G",
        x: rect.midX,
        y: railY + captionPt * 0.88,
        size: captionPt,
        weight: DashFontWeight.bold,
        color: vfdTextSub,
        align: DashTextAlign.center,
        kern: compact ? 0.6 : 1.4
    )
}

// MARK: - Vertical VFD Battery Canister Icon (10 Segmented Horizontal Bars)

private func drawVfdBatteryCanister(
    canvas: DashCanvas,
    x: Double,
    y: Double,
    w: Double,
    h: Double,
    percent: Int,
    alpha: Double
) {
    let capH = dMax(3.0, h * 0.055)
    let capW = w * 0.44
    let bodyY = y + capH
    let bodyH = dMax(16.0, h - capH)
    let r = dClamp(w * 0.14, 3.0, 8.0)

    // Top terminal nub
    let capPath = DashPath()
    capPath.addRoundedRect(DashRect(x: x + (w - capW) * 0.5, y: y, width: capW, height: capH + 1.5), dMin(3.0, capH * 0.5))
    canvas.fillPath(path: capPath, color: withAlpha(rgba(168.0, 192.0, 186.0), 0.90 * alpha))

    // Recessed inner dark glass
    let bodyRect = DashRect(x: x, y: bodyY, width: w, height: bodyH)
    let bodyPath = DashPath()
    bodyPath.addRoundedRect(bodyRect, r)
    canvas.fillPath(path: bodyPath, color: withAlpha(rgba(6.0, 14.0, 12.0), 0.92 * alpha))
    canvas.strokePath(path: bodyPath, color: withAlpha(rgba(156.0, 184.0, 176.0), 0.86 * alpha), lineWidth: dClamp(w * 0.055, 1.5, 2.8), cap: DashLineCap.round, join: DashLineJoin.round)

    // 10 Stacked Horizontal Glowing Segments (bottom to top)
    let padX = dMax(2.5, w * 0.13)
    let padY = dMax(2.5, bodyH * 0.055)
    let segGap = dMax(1.6, bodyH * 0.024)
    let innerH = dMax(8.0, bodyH - padY * 2.0)
    let segH = (innerH - segGap * 9.0) / 10.0
    let segW = dMax(4.0, w - padX * 2.0)
    let litCount = iClamp(roundInt(toDouble(percent) / 10.0), 0, 10)

    let activeCol: DashColor
    if percent <= 15 {
        activeCol = vfdRed
    } else if percent <= 30 {
        activeCol = vfdAmber
    } else {
        activeCol = vfdMint
    }

    for i in 0..<10 {
        let idxFromBottom = i
        let sy = bodyY + bodyH - padY - toDouble(idxFromBottom + 1) * segH - toDouble(idxFromBottom) * segGap
        let isLit = idxFromBottom < litCount
        let col = isLit ? withAlpha(activeCol, 0.95 * alpha) : withAlpha(vfdMintGhost, 0.45 * alpha)
        canvas.fillRect(rect: DashRect(x: x + padX, y: sy, width: segW, height: segH), color: col)
        if isLit {
            canvas.fillRect(
                rect: DashRect(x: x + padX + 1.0, y: sy + segH * 0.25, width: dMax(1.0, segW - 2.0), height: segH * 0.35),
                color: withAlpha(lightenColor(activeCol, 0.45), 0.55 * alpha)
            )
        }
    }
}

// MARK: - Pure Vector Slanted Chamfered 7-Segment VFD Engine (Zero String Indexing!)

private func vfdDigitMask(_ digit: Int, _ seg: Int) -> Bool {
    // Segments: 0=A(top), 1=B(top-right), 2=C(bot-right), 3=D(bot), 4=E(bot-left), 5=F(top-left), 6=G(mid)
    if digit == 0 { return seg != 6 }
    if digit == 1 { return seg == 1 || seg == 2 }
    if digit == 2 { return seg != 2 && seg != 5 }
    if digit == 3 { return seg != 4 && seg != 5 }
    if digit == 4 { return seg == 1 || seg == 2 || seg == 5 || seg == 6 }
    if digit == 5 { return seg != 1 && seg != 4 }
    if digit == 6 { return seg != 1 }
    if digit == 7 { return seg == 0 || seg == 1 || seg == 2 }
    if digit == 8 { return true }
    if digit == 9 { return seg != 4 }
    if digit == -1 { return seg == 6 } // minus sign
    return false
}

private func vfdAddSkewPt(_ p: DashPoint, _ skewBaseY: Double, _ skew: Double) -> DashPoint {
    return DashPoint(x: p.x + (skewBaseY - p.y) * skew, y: p.y)
}

private func drawVfdHSeg(
    canvas: DashCanvas,
    x0: Double,
    x1: Double,
    cy: Double,
    thick: Double,
    skewBaseY: Double,
    skew: Double,
    color: DashColor
) {
    let ht = thick * 0.5
    let tip = dMin(ht * 0.92, (x1 - x0) * 0.24)
    let p0 = vfdAddSkewPt(DashPoint(x: x0, y: cy), skewBaseY, skew)
    let p1 = vfdAddSkewPt(DashPoint(x: x0 + tip, y: cy - ht), skewBaseY, skew)
    let p2 = vfdAddSkewPt(DashPoint(x: x1 - tip, y: cy - ht), skewBaseY, skew)
    let p3 = vfdAddSkewPt(DashPoint(x: x1, y: cy), skewBaseY, skew)
    let p4 = vfdAddSkewPt(DashPoint(x: x1 - tip, y: cy + ht), skewBaseY, skew)
    let p5 = vfdAddSkewPt(DashPoint(x: x0 + tip, y: cy + ht), skewBaseY, skew)
    let path = DashPath()
    path.moveTo(p0.x, p0.y)
    path.lineTo(p1.x, p1.y)
    path.lineTo(p2.x, p2.y)
    path.lineTo(p3.x, p3.y)
    path.lineTo(p4.x, p4.y)
    path.lineTo(p5.x, p5.y)
    path.close()
    canvas.fillPath(path: path, color: color)
}

private func drawVfdVSeg(
    canvas: DashCanvas,
    cx: Double,
    y0: Double,
    y1: Double,
    thick: Double,
    skewBaseY: Double,
    skew: Double,
    color: DashColor
) {
    let ht = thick * 0.5
    let tip = dMin(ht * 0.92, (y1 - y0) * 0.24)
    let p0 = vfdAddSkewPt(DashPoint(x: cx, y: y0), skewBaseY, skew)
    let p1 = vfdAddSkewPt(DashPoint(x: cx + ht, y: y0 + tip), skewBaseY, skew)
    let p2 = vfdAddSkewPt(DashPoint(x: cx + ht, y: y1 - tip), skewBaseY, skew)
    let p3 = vfdAddSkewPt(DashPoint(x: cx, y: y1), skewBaseY, skew)
    let p4 = vfdAddSkewPt(DashPoint(x: cx - ht, y: y1 - tip), skewBaseY, skew)
    let p5 = vfdAddSkewPt(DashPoint(x: cx - ht, y: y0 + tip), skewBaseY, skew)
    let path = DashPath()
    path.moveTo(p0.x, p0.y)
    path.lineTo(p1.x, p1.y)
    path.lineTo(p2.x, p2.y)
    path.lineTo(p3.x, p3.y)
    path.lineTo(p4.x, p4.y)
    path.lineTo(p5.x, p5.y)
    path.close()
    canvas.fillPath(path: path, color: color)
}

private func drawVfdSegPass(
    canvas: DashCanvas,
    x: Double,
    cy: Double,
    w: Double,
    h: Double,
    thick: Double,
    digit: Int,
    color: DashColor,
    onlyLit: Bool,
    onlyGhost: Bool
) {
    let topY = cy - h * 0.5
    let botY = cy + h * 0.5
    let midY = cy
    let ht = thick * 0.5
    let gap = dMax(1.0, thick * 0.22)
    let xL = x + ht
    let xR = x + w - ht
    let skewBaseY = cy

    for seg in 0..<7 {
        let lit = vfdDigitMask(digit, seg)
        if onlyLit && !lit {
            // skip
        } else if onlyGhost && lit {
            // skip
        } else {
            if seg == 0 {
                drawVfdHSeg(canvas: canvas, x0: xL + gap, x1: xR - gap, cy: topY + ht, thick: thick, skewBaseY: skewBaseY, skew: vfdSkewRatio, color: color)
            } else if seg == 1 {
                drawVfdVSeg(canvas: canvas, cx: xR, y0: topY + ht + gap, y1: midY - gap, thick: thick, skewBaseY: skewBaseY, skew: vfdSkewRatio, color: color)
            } else if seg == 2 {
                drawVfdVSeg(canvas: canvas, cx: xR, y0: midY + gap, y1: botY - ht - gap, thick: thick, skewBaseY: skewBaseY, skew: vfdSkewRatio, color: color)
            } else if seg == 3 {
                drawVfdHSeg(canvas: canvas, x0: xL + gap, x1: xR - gap, cy: botY - ht, thick: thick, skewBaseY: skewBaseY, skew: vfdSkewRatio, color: color)
            } else if seg == 4 {
                drawVfdVSeg(canvas: canvas, cx: xL, y0: midY + gap, y1: botY - ht - gap, thick: thick, skewBaseY: skewBaseY, skew: vfdSkewRatio, color: color)
            } else if seg == 5 {
                drawVfdVSeg(canvas: canvas, cx: xL, y0: topY + ht + gap, y1: midY - gap, thick: thick, skewBaseY: skewBaseY, skew: vfdSkewRatio, color: color)
            } else if seg == 6 {
                drawVfdHSeg(canvas: canvas, x0: xL + gap, x1: xR - gap, cy: midY, thick: thick, skewBaseY: skewBaseY, skew: vfdSkewRatio, color: color)
            }
        }
    }
}

private func drawVfdDigit(
    canvas: DashCanvas,
    x: Double,
    cy: Double,
    digitW: Double,
    digitH: Double,
    digit: Int,
    color: DashColor,
    ghostColor: DashColor,
    glowColor: DashColor?
) {
    let thick = dClamp(digitH * 0.125, 1.8, 22.0)
    // 1. Unlit ghost phosphor tube segments (subtle dark silhouette)
    drawVfdSegPass(
        canvas: canvas, x: x, cy: cy, w: digitW, h: digitH, thick: thick,
        digit: digit, color: ghostColor, onlyLit: false, onlyGhost: true
    )
    // 2. Soft tight phosphor bloom behind lit segments (subtle alpha for sharp edges)
    if let gc = glowColor {
        drawVfdSegPass(
            canvas: canvas, x: x, cy: cy, w: digitW, h: digitH, thick: thick * 1.24,
            digit: digit, color: withAlpha(gc, dMin(0.24, gc.a)), onlyLit: true, onlyGhost: false
        )
    }
    // 3. Razor-sharp bright lit segments
    drawVfdSegPass(
        canvas: canvas, x: x, cy: cy, w: digitW, h: digitH, thick: thick,
        digit: digit, color: color, onlyLit: true, onlyGhost: false
    )
}

private func drawVfdDecimalDot(
    canvas: DashCanvas,
    cx: Double,
    cy: Double,
    digitH: Double,
    color: DashColor,
    glowColor: DashColor?
) {
    let dSize = dClamp(digitH * 0.155, 2.4, 16.0)
    if let gc = glowColor {
        canvas.fillCircle(cx: cx, cy: cy, radius: dSize * 0.85, color: gc)
    }
    canvas.fillRect(
        rect: DashRect(x: cx - dSize * 0.5, y: cy - dSize * 0.5, width: dSize, height: dSize),
        color: color
    )
}

private func drawVfdIntNumber(
    canvas: DashCanvas,
    value: Int,
    minSlots: Int,
    x: Double,
    cy: Double,
    digitH: Double,
    color: DashColor,
    ghostColor: DashColor,
    glowColor: DashColor?,
    align: DashTextAlign,
    showLeadingZero: Bool
) -> Double {
    let isNeg = value < 0
    var absVal = isNeg ? -value : value
    if absVal > 99999 { absVal = 99999 }

    // Count actual digits via math (zero String indexing)
    var temp = absVal
    var digitsCount = 0
    if temp == 0 {
        digitsCount = 1
    } else {
        while temp > 0 {
            digitsCount = digitsCount + 1
            temp = temp / 10
        }
    }
    let slots = iMax(minSlots, digitsCount)
    let digitW = digitH * 0.56
    let gap = digitH * 0.125
    let signW = isNeg ? (digitW * 0.68 + gap) : 0.0
    let totalW = signW + toDouble(slots) * digitW + toDouble(slots - 1) * gap

    let startX: Double
    if align == DashTextAlign.center {
        startX = x - totalW * 0.5
    } else if align == DashTextAlign.right {
        startX = x - totalW
    } else {
        startX = x
    }

    var cursorX = startX
    if isNeg {
        drawVfdDigit(
            canvas: canvas, x: cursorX, cy: cy, digitW: digitW * 0.68, digitH: digitH,
            digit: -1, color: color, ghostColor: rgba(0.0, 0.0, 0.0, 0.0), glowColor: glowColor
        )
        cursorX = cursorX + signW
    }

    // Build divisor for highest slot
    var div = 1
    if slots > 1 {
        for pIdx in 0..<(slots - 1) {
            let dummy = pIdx
            div = div * 10 + dummy * 0
        }
    }
    var rem = absVal
    for sIdx in 0..<slots {
        let d = (rem / div) % 10
        let isLeading = sIdx < (slots - digitsCount)
        if isLeading && !showLeadingZero {
            // Draw faint unlit 8 ghost so it looks like a real fixed-slot VFD panel
            drawVfdDigit(
                canvas: canvas, x: cursorX, cy: cy, digitW: digitW, digitH: digitH,
                digit: -2, color: color, ghostColor: ghostColor, glowColor: nil
            )
        } else {
            drawVfdDigit(
                canvas: canvas, x: cursorX, cy: cy, digitW: digitW, digitH: digitH,
                digit: d, color: color, ghostColor: ghostColor, glowColor: glowColor
            )
        }
        cursorX = cursorX + digitW + gap
        rem = rem % div
        if div > 1 { div = div / 10 }
    }
    return startX + totalW
}

private func drawVfdFixed1Number(
    canvas: DashCanvas,
    value: Double,
    minIntSlots: Int,
    x: Double,
    cy: Double,
    digitH: Double,
    color: DashColor,
    ghostColor: DashColor,
    glowColor: DashColor?,
    align: DashTextAlign
) -> Double {
    let isNeg = value < -0.05
    let scaled = iClamp(roundInt(dAbs(value) * 10.0), 0, 99999)
    let intPart = scaled / 10
    let fracDigit = scaled % 10

    var temp = intPart
    var intCount = 0
    if temp == 0 {
        intCount = 1
    } else {
        while temp > 0 {
            intCount = intCount + 1
            temp = temp / 10
        }
    }
    let intSlots = iMax(minIntSlots, intCount)
    let digitW = digitH * 0.56
    let gap = digitH * 0.125
    let dotSpace = digitH * 0.22
    let signW = isNeg ? (digitW * 0.65 + gap) : 0.0
    let totalW = signW + toDouble(intSlots + 1) * digitW + toDouble(intSlots - 1) * gap + dotSpace

    let startX: Double
    if align == DashTextAlign.center {
        startX = x - totalW * 0.5
    } else if align == DashTextAlign.right {
        startX = x - totalW
    } else {
        startX = x
    }

    var cursorX = startX
    if isNeg {
        drawVfdDigit(
            canvas: canvas, x: cursorX, cy: cy, digitW: digitW * 0.65, digitH: digitH,
            digit: -1, color: color, ghostColor: rgba(0.0, 0.0, 0.0, 0.0), glowColor: glowColor
        )
        cursorX = cursorX + signW
    }

    var div = 1
    if intSlots > 1 {
        for pIdx in 0..<(intSlots - 1) {
            let dummy = pIdx
            div = div * 10 + dummy * 0
        }
    }
    var rem = intPart
    for sIdx in 0..<intSlots {
        let d = (rem / div) % 10
        let isLeading = sIdx < (intSlots - intCount)
        if isLeading {
            drawVfdDigit(
                canvas: canvas, x: cursorX, cy: cy, digitW: digitW, digitH: digitH,
                digit: -2, color: color, ghostColor: ghostColor, glowColor: nil
            )
        } else {
            drawVfdDigit(
                canvas: canvas, x: cursorX, cy: cy, digitW: digitW, digitH: digitH,
                digit: d, color: color, ghostColor: ghostColor, glowColor: glowColor
            )
        }
        cursorX = cursorX + digitW + gap
        rem = rem % div
        if div > 1 { div = div / 10 }
    }

    // Decimal dot tucked cleanly at slanted baseline
    let dotCx = cursorX - gap * 0.5 + dotSpace * 0.42 - digitH * 0.5 * vfdSkewRatio * 0.55
    let dotCy = cy + digitH * 0.42
    drawVfdDecimalDot(canvas: canvas, cx: dotCx, cy: dotCy, digitH: digitH, color: color, glowColor: glowColor)

    let fracX = cursorX - gap + dotSpace
    drawVfdDigit(
        canvas: canvas, x: fracX, cy: cy, digitW: digitW, digitH: digitH,
        digit: fracDigit, color: color, ghostColor: ghostColor, glowColor: glowColor
    )
    return startX + totalW
}

// MARK: - Under-Text Nitro Phosphor Overlay (Zero Text Obstruction)

private func drawVfdNitroUnderlay(
    canvas: DashCanvas,
    sp: DashScreenProfile,
    mix: Double,
    phase: Double,
    primary: DashColor,
    secondary: DashColor
) {
    let edgeW = sp.width * 0.22
    let gradCols: [DashColor] = [
        withAlpha(primary, 0.42 * mix),
        withAlpha(secondary, 0.18 * mix),
        withAlpha(primary, 0.0)
    ]
    let locs: [Double] = [0.0, 0.35, 1.0]
    canvas.fillLinearGradient(
        rect: DashRect(x: 0.0, y: 0.0, width: edgeW, height: sp.height),
        x1: 0.0, y1: sp.height * 0.5, x2: edgeW, y2: sp.height * 0.5,
        colors: gradCols, locations: locs
    )
    canvas.fillLinearGradient(
        rect: DashRect(x: sp.width - edgeW, y: 0.0, width: edgeW, height: sp.height),
        x1: sp.width, y1: sp.height * 0.5, x2: sp.width - edgeW, y2: sp.height * 0.5,
        colors: gradCols, locations: locs
    )

    // Horizontal phosphor speed streaks racing outward along screen flanks
    for i in 0..<18 {
        let h1 = hashUnit(i, 31)
        let h2 = hashUnit(i, 73)
        let sy = sp.height * (0.06 + h1 * 0.88)
        let cycle = dRem(phase * (1.8 + h2 * 1.4) + h1, 1.0)
        let len = sp.width * (0.07 + h2 * 0.12)
        let travel = sp.width * 0.20 * cycle
        let alpha = (1.0 - cycle) * dMin(1.0, cycle * 4.0) * 0.42 * mix
        if alpha > 0.02 {
            canvas.fillRect(
                rect: DashRect(x: travel, y: sy, width: len, height: 2.0),
                color: withAlpha(lightenColor(primary, 0.35), alpha)
            )
            canvas.fillRect(
                rect: DashRect(x: sp.width - travel - len, y: sy, width: len, height: 2.0),
                color: withAlpha(lightenColor(primary, 0.35), alpha)
            )
        }
    }
}

// MARK: - Dedicated Nitro Entry (VFD Overdrive Flash + Rim Scan + Tank Bar)

public func drawVfdDigidashNitro(
    canvas: DashCanvas,
    ctx: NitroEffectContext
) {
    let mix = dClamp(ctx.fx.activeMix, 0.0, 1.0)
    if mix <= 0.01 { return }

    let sp = ctx.screen
    let m = ctx.metrics
    let s = ctx.s
    let primary = vfdNitroPrimaryColor(ctx.scheme, ctx.fx.effectTime)
    let secondary = vfdNitroSecondaryColor(ctx.scheme, ctx.fx.effectTime)

    // 1. Brief ignition flash across full physical screen
    let flash = dClamp(ctx.fx.ignitionFlash, 0.0, 1.0)
    if flash > 0.02 {
        canvas.drawRadialGlow(
            cx: sp.width * 0.5,
            cy: sp.height * 0.5,
            radius: dMax(sp.width, sp.height) * 0.68,
            innerColor: withAlpha(lightenColor(primary, 0.62), 0.28 * flash),
            outerColor: withAlpha(primary, 0.0)
        )
    }

    // 2. Pulsing full-perimeter VFD phosphor frame (unclipped full bleed)
    let pulse = 0.60 + 0.40 * dSin(ctx.fx.effectTime * 15.0)
    let borderW = mLine(m, 3.0)
    let framePath = DashPath()
    framePath.addRect(DashRect(x: borderW * 0.5, y: borderW * 0.5, width: sp.width - borderW, height: sp.height - borderW))
    canvas.strokePath(
        path: framePath,
        color: withAlpha(primary, 0.55 * mix * pulse),
        lineWidth: borderW,
        cap: DashLineCap.butt,
        join: DashLineJoin.miter
    )

    // 3. Expanding horizontal top & bottom overdrive shock bars
    let waveT = dRem(ctx.fx.effectTime * 1.4, 1.0)
    let waveAlpha = (1.0 - waveT) * 0.55 * mix
    if waveAlpha > 0.02 {
        let halfW = sp.width * 0.5 * (0.25 + waveT * 0.75)
        canvas.fillRect(
            rect: DashRect(x: sp.width * 0.5 - halfW, y: 0.0, width: halfW * 2.0, height: mLine(m, 3.2)),
            color: withAlpha(lightenColor(primary, 0.45), waveAlpha)
        )
        canvas.fillRect(
            rect: DashRect(x: sp.width * 0.5 - halfW, y: sp.height - mLine(m, 3.2), width: halfW * 2.0, height: mLine(m, 3.2)),
            color: withAlpha(lightenColor(secondary, 0.35), waveAlpha)
        )
    }

    // 4. Segmented VFD Nitro Tank Bar inside keepout-safe bottom edge
    if s.nitro.hasTank {
        canvas.save()
        canvas.clipOutKeepouts()
        let barW = dClamp(sp.width * 0.28, mWx(m, 140.0), mWx(m, 280.0))
        let barH = mHy(m, 7.0)
        let bx = sp.leftInset + (sp.width - sp.leftInset - sp.rightInset - barW) * 0.5
        let by = sp.height - sp.bottomInset - mHy(m, 10.0)
        let tankFrac = dClamp(s.nitro.levelPercent / 100.0, 0.0, 1.0)
        let segs = 12
        let sg = mWx(m, 2.5)
        let sw = (barW - sg * toDouble(segs - 1)) / toDouble(segs)
        let litSegs = iClamp(roundInt(tankFrac * toDouble(segs)), 0, segs)
        for i in 0..<segs {
            let sx = bx + toDouble(i) * (sw + sg)
            let isLit = i < litSegs
            canvas.fillRect(
                rect: DashRect(x: sx, y: by, width: sw, height: barH),
                color: isLit ? withAlpha(lightenColor(primary, 0.35), 0.94 * mix) : withAlpha(rgba(30.0, 48.0, 44.0), 0.55 * mix)
            )
        }
        canvas.restore()
    }
}
