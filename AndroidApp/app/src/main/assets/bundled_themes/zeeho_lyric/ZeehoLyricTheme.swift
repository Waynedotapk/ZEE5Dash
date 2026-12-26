// Copyright (c) 2026 RideSafe Wayne & ZEE5Dash Contributors
// ZEEHO LYRIC v1.0 — Morror Art-Inspired Floating Lyrics & 4-Gear MoodLyric Cluster for ZEEHO AE5i (1024x480)
// Modes: ASSISTANT / ECO / STREET / ZEEHO SPORT · Pure #050608 Obsidian · Depth Lyrics · Non-Pillar Nitro

import Foundation

// @ninebot-theme
// id: zeeho_lyric
// name: ZEEHO LYRIC
// shortTag: ZEEHO LYRIC
// subtitle: 悬浮歌词主角 · 四档情绪排版 · 纯黑零泛光 · 专属氮气
// author: RideSafe Wayne & ZEE5Dash
// appearance: dark
// brands: all
// screens: all
// tags: minimal, music, gear
// entry: drawZeehoLyricTheme
// nitroEntry: drawZeehoLyricNitro
// nitroOpaqueTakeover: false
// reactive: true
// navigation: false
// mapBackdrop: false
// continuousDynamic: false
// usesGear: true
// customWallpaper: false

private let zlPalette = DashThemePalette(
    isDark: true,
    bgPrimary: rgba(5.0, 6.0, 8.0),
    surfaceFill: rgba(11.0, 14.0, 20.0),
    surfaceStroke: rgba(148.0, 168.0, 194.0, 0.24),
    trackFill: rgba(23.0, 28.0, 36.0),
    textPrimary: rgba(246.0, 249.0, 255.0),
    textSecondary: rgba(188.0, 199.0, 214.0),
    textMuted: rgba(126.0, 138.0, 156.0),
    accentPrimary: rgba(24.0, 230.0, 184.0),
    accentSecondary: rgba(255.0, 176.0, 24.0),
    accentWarn: rgba(255.0, 108.0, 24.0),
    accentDanger: rgba(255.0, 30.0, 60.0),
    accentRegen: rgba(28.0, 232.0, 158.0)
)

// MARK: - 4-Gear Mode Resolution & Per-Mode 5-Tier Power Spectrum

private func zlResolveMode(_ ctx: DashThemeContext) -> Int {
    if !ctx.effectiveGear.hasData { return 3 }
    if let raw = ctx.effectiveGear.rawValue {
        if raw < 0 { return -1 }
        if raw == 0 { return 0 }
        if raw == 1 { return 1 }
        if raw == 2 { return 2 }
        if raw == 3 { return 3 }
        return 4
    }
    let lbl = ctx.effectiveGear.label
    if lbl == "R" { return -1 }
    if lbl == "1" { return 1 }
    if lbl == "2" { return 2 }
    if lbl == "3" { return 3 }
    if lbl == "4" || lbl == "S" || lbl == "S+" { return 4 }
    return 0
}

private func zlModeName(_ mode: Int) -> String {
    if mode == 1 { return "ASSISTANT" }
    if mode == 2 { return "ECO" }
    if mode == 3 { return "STREET" }
    if mode == 4 { return "ZEEHO SPORT" }
    if mode == -1 { return "REVERSE" }
    return "NEUTRAL"
}

private func zlModeAccent(_ mode: Int) -> DashColor {
    if mode == 1 { return rgba(124.0, 196.0, 250.0) }
    if mode == 2 { return rgba(47.0, 214.0, 158.0) }
    if mode == 3 { return rgba(255.0, 176.0, 46.0) }
    if mode == 4 { return rgba(255.0, 42.0, 54.0) }
    if mode == -1 { return rgba(255.0, 112.0, 24.0) }
    return rgba(164.0, 178.0, 198.0)
}

private func zlModePowerColor(_ kw: Double, _ mode: Int) -> DashColor {
    if kw < 0.0 {
        return rgba(47.0, 224.0, 160.0)
    }
    if mode == 1 {
        if kw <= 1.6 { return mixColor(rgba(164.0, 196.0, 220.0), rgba(112.0, 192.0, 248.0), kw / 1.6) }
        if kw <= 3.2 { return mixColor(rgba(112.0, 192.0, 248.0), rgba(62.0, 156.0, 255.0), (kw - 1.6) / 1.6) }
        if kw <= 4.8 { return mixColor(rgba(62.0, 156.0, 255.0), rgba(255.0, 188.0, 62.0), (kw - 3.2) / 1.6) }
        if kw <= 6.4 { return mixColor(rgba(255.0, 188.0, 62.0), rgba(255.0, 96.0, 42.0), (kw - 4.8) / 1.6) }
        return mixColor(rgba(255.0, 96.0, 42.0), rgba(255.0, 36.0, 62.0), dClamp((kw - 6.4) / 1.6, 0.0, 1.0))
    }
    if mode == 2 {
        if kw <= 1.6 { return mixColor(rgba(31.0, 168.0, 122.0), rgba(47.0, 214.0, 158.0), kw / 1.6) }
        if kw <= 3.2 { return mixColor(rgba(47.0, 214.0, 158.0), rgba(88.0, 234.0, 196.0), (kw - 1.6) / 1.6) }
        if kw <= 4.8 { return mixColor(rgba(88.0, 234.0, 196.0), rgba(255.0, 190.0, 52.0), (kw - 3.2) / 1.6) }
        if kw <= 6.4 { return mixColor(rgba(255.0, 190.0, 52.0), rgba(255.0, 96.0, 38.0), (kw - 4.8) / 1.6) }
        return mixColor(rgba(255.0, 96.0, 38.0), rgba(255.0, 30.0, 58.0), dClamp((kw - 6.4) / 1.6, 0.0, 1.0))
    }
    if mode == 4 {
        if kw <= 1.6 { return mixColor(rgba(164.0, 24.0, 36.0), rgba(220.0, 24.0, 42.0), kw / 1.6) }
        if kw <= 3.2 { return mixColor(rgba(220.0, 24.0, 42.0), rgba(255.0, 42.0, 54.0), (kw - 1.6) / 1.6) }
        if kw <= 4.8 { return mixColor(rgba(255.0, 42.0, 54.0), rgba(255.0, 106.0, 74.0), (kw - 3.2) / 1.6) }
        if kw <= 6.4 { return mixColor(rgba(255.0, 106.0, 74.0), rgba(255.0, 192.0, 160.0), (kw - 4.8) / 1.6) }
        return mixColor(rgba(255.0, 192.0, 160.0), rgba(255.0, 244.0, 246.0), dClamp((kw - 6.4) / 1.6, 0.0, 1.0))
    }
    // STREET / default
    if kw <= 1.6 { return mixColor(rgba(154.0, 106.0, 26.0), rgba(216.0, 146.0, 32.0), kw / 1.6) }
    if kw <= 3.2 { return mixColor(rgba(216.0, 146.0, 32.0), rgba(255.0, 176.0, 46.0), (kw - 1.6) / 1.6) }
    if kw <= 4.8 { return mixColor(rgba(255.0, 176.0, 46.0), rgba(255.0, 110.0, 32.0), (kw - 3.2) / 1.6) }
    if kw <= 6.4 { return mixColor(rgba(255.0, 110.0, 32.0), rgba(255.0, 42.0, 58.0), (kw - 4.8) / 1.6) }
    return mixColor(rgba(255.0, 42.0, 58.0), rgba(255.0, 224.0, 200.0), dClamp((kw - 6.4) / 1.6, 0.0, 1.0))
}

private func zlNitroColor(_ scheme: NitroColorScheme, _ phase: Double) -> DashColor {
    if scheme.isPrism {
        return nitroPrismColor(hueTurn: dRem(phase * 0.28, 1.0), sat: 0.90, bri: 1.0)
    }
    return scheme.speedGlow
}

// MARK: - Main Theme Entry

public func drawZeehoLyricTheme(
    canvas: DashCanvas,
    powerFX: PowerFXState,
    reactiveFX: ReactiveThemeState,
    s: TelemetrySnapshot
) {
    let ctx = beginReactiveThemeFrame(
        themeKey: "zeeho_lyric",
        canvas: canvas,
        state: reactiveFX,
        powerFX: powerFX,
        s: s
    )
    let stage = resolveResponsiveStage(ctx: ctx, policy: UpperLayoutPolicy.expandHeroWhenNoNav)
    let m = ctx.metrics
    let sp = ctx.screen
    let work = stage.workRect

    let mode = zlResolveMode(ctx)
    let isSport = mode == 4
    let modeAccent = zlModeAccent(mode)

    let hasPower = ctx.signals.hasPower
    let rawWatts = s.vehiclePowerWatts ?? ctx.fx.lastValidPowerWatts
    let activeWatts = hasPower ? rawWatts : 0.0
    let smoothWatts = hasPower
        ? ctx.fx.powerDialWattsSmooth + (activeWatts - ctx.fx.powerDialWattsSmooth) * 0.4
        : 0.0
    let powerKw = dClamp(smoothWatts / 1000.0, -1.5, 8.0)

    let musicMix = smoothstep(dClamp(ctx.fx.mediaMix, 0.0, 1.0))
    let noMusicMix = 1.0 - musicMix

    // Power bar hides cleanly when parked at 0 km/h (lyrics stay floating if music is playing!)
    let easedSpeedKmh = ctx.fx.speedFrac * dMax(25.0, s.maxScaleKmh)
    var awakePower = dClamp(easedSpeedKmh / 2.2, 0.0, 1.0)
    awakePower = dMax(awakePower, dClamp((ctx.fx.loadOutFrac + ctx.fx.loadRegenFrac) * 3.0, 0.0, 1.0))
    awakePower = dMax(awakePower, dClamp(ctx.fx.nitroMix, 0.0, 1.0))
    let barAlpha = smoothstep(awakePower)

    // Pure pitch-black #050608 obsidian backdrop (zero gradient fog)
    canvas.fillRect(
        rect: DashRect(x: 0.0, y: 0.0, width: sp.width, height: sp.height),
        color: zlPalette.bgPrimary
    )

    canvas.save()
    canvas.setFontDesign(design: DashFontDesign.mecha)
    canvas.clipOutKeepouts()

    // 1. Top Row: Left Album/Track (when playing) + Right Gear & Battery Telemetry
    drawZlTopRow(
        canvas: canvas, work: work, m: m, ctx: ctx,
        mode: mode, modeAccent: modeAccent, musicMix: musicMix
    )

    // 2. Center Hero: Morror Art Floating Depth-Animated Lyrics (when music playing)
    if musicMix > 0.02 {
        drawZlFloatingLyrics(
            canvas: canvas, work: work, m: m, ctx: ctx,
            mode: mode, modeAccent: modeAccent, alpha: musicMix
        )
    }

    // 3. Speed Block: Bottom-left in Lyric mode, smoothly expands to Centered Hero when no music
    drawZlSpeedBlock(
        canvas: canvas, work: work, m: m, s: s,
        modeAccent: modeAccent, isSport: isSport, noMusicMix: noMusicMix
    )

    // 4. Horizontal Power Bar (-1.5 .. 8.0 kW) with 5-tier colors & Sport segmented LEDs
    if barAlpha > 0.02 {
        drawZlPowerBar(
            canvas: canvas, work: work, m: m, ctx: ctx,
            mode: mode, modeAccent: modeAccent, isSport: isSport,
            hasPower: hasPower, smoothWatts: smoothWatts, powerKw: powerKw,
            noMusicMix: noMusicMix, alpha: barAlpha
        )
    }

    // 5. Crisp Gear-Change Vertical Laser Sweep
    let shiftElapsed = ctx.fx.gearShiftElapsedSec
    if ctx.effectiveGear.hasData && shiftElapsed >= 0.0 && shiftElapsed < 0.62 {
        let p = smoothstep(dClamp(shiftElapsed / 0.62, 0.0, 1.0))
        let sweepX = dLerp(work.minX - mWx(m, 20.0), work.maxX + mWx(m, 20.0), p)
        let sweepA = (1.0 - p) * 0.92
        canvas.fillRect(
            rect: DashRect(x: sweepX, y: work.minY, width: mLine(m, 2.2), height: work.height),
            color: withAlpha(modeAccent, sweepA)
        )
    }

    canvas.restore()
}

// MARK: - Top Row (Album + Artist | Gear Name + Battery Strip)

private func drawZlTopRow(
    canvas: DashCanvas,
    work: DashRect,
    m: DashScaleMetrics,
    ctx: DashThemeContext,
    mode: Int,
    modeAccent: DashColor,
    musicMix: Double
) {
    let s = ctx.s
    let padX = mWx(m, 34.0)
    let topY = work.minY + mHy(m, 24.0)

    // Top-left: Album art + Track/Album + Artist
    if musicMix > 0.02 {
        let artSize = mPx(m, 48.0)
        let ax = work.minX + padX
        if s.mediaHasArt {
            canvas.drawImage(
                name: "__media_album_art",
                cx: ax + artSize * 0.5,
                cy: topY + artSize * 0.5,
                width: artSize,
                height: artSize,
                alpha: musicMix
            )
        } else {
            canvas.drawSolidCard(
                rect: DashRect(x: ax, y: topY, width: artSize, height: artSize),
                fill: rgba(18.0, 22.0, 30.0, musicMix),
                stroke: withAlpha(modeAccent, 0.45 * musicMix),
                radius: mPx(m, 9.0)
            )
            canvas.fillCircle(
                cx: ax + artSize * 0.5,
                cy: topY + artSize * 0.5,
                radius: mPx(m, 5.0),
                color: withAlpha(modeAccent, 0.85 * musicMix)
            )
        }

        let tx = ax + artSize + mWx(m, 12.0)
        let trackLabel = strLen(s.mediaAlbum) > 0 ? s.mediaAlbum : (strLen(s.mediaArtist) > 0 ? s.mediaArtist : "NOW PLAYING")
        let artistLabel = strLen(s.mediaAlbum) > 0 && strLen(s.mediaArtist) > 0 ? s.mediaArtist : ""

        canvas.setFontDesign(design: DashFontDesign.standard)
        canvas.drawText(
            text: strWrapLine(trackLabel, 24, 0),
            x: tx, y: topY + mHy(m, 14.0),
            size: mSp(m, 16.5), weight: DashFontWeight.bold,
            color: rgba(242.0, 245.0, 250.0, musicMix),
            align: DashTextAlign.left
        )
        if strLen(artistLabel) > 0 {
            canvas.drawText(
                text: strWrapLine(artistLabel, 28, 0),
                x: tx, y: topY + mHy(m, 36.0),
                size: mSp(m, 12.5), weight: DashFontWeight.medium,
                color: rgba(190.0, 200.0, 214.0, 0.65 * musicMix),
                align: DashTextAlign.left
            )
        }
        canvas.setFontDesign(design: DashFontDesign.mecha)
    } else {
        // When no music, show clean clock on top-left
        canvas.drawText(
            text: snapshotClockText(s),
            x: work.minX + padX, y: topY + mHy(m, 18.0),
            size: mSp(m, 22.0), weight: DashFontWeight.heavy,
            color: rgba(232.0, 238.0, 246.0, 0.88),
            align: DashTextAlign.left, monoDigits: true, kern: 1.2
        )
    }

    // Top-right: Frameless ALL-CAPS Mode Name + Battery/Voltage/Range line
    let rx = work.maxX - padX
    canvas.drawText(
        text: zlModeName(mode),
        x: rx, y: topY + mHy(m, 14.0),
        size: mSp(m, 19.5), weight: DashFontWeight.heavy,
        color: modeAccent,
        align: DashTextAlign.right,
        skew: mode == 4 ? 0.14 : (mode == 3 ? 0.08 : 0.0),
        kern: mode == 1 ? 2.4 : 3.6
    )

    var batLine = ""
    if ctx.battery.hasData {
        batLine = ctx.battery.percentText
        if let vt = ctx.battery.voltageText {
            batLine = "\(batLine)  ·  \(vt)"
        }
        if let rng = s.vehicleRangeKm {
            batLine = "\(batLine)  ·  RNG \(fmt0(rng)) KM"
        }
    } else {
        batLine = "TRIP \(fmt1(s.displayedTripDistanceKm)) KM"
    }
    canvas.drawText(
        text: batLine,
        x: rx, y: topY + mHy(m, 40.0),
        size: mSp(m, 13.5), weight: DashFontWeight.bold,
        color: rgba(206.0, 216.0, 228.0, 0.72),
        align: DashTextAlign.right, monoDigits: true, kern: 0.8
    )
}

// MARK: - Morror Art Floating Lyrics Stage (Depth Approach + Per-Gear MoodLyric)

private func drawZlFloatingLyrics(
    canvas: DashCanvas,
    work: DashRect,
    m: DashScaleMetrics,
    ctx: DashThemeContext,
    mode: Int,
    modeAccent: DashColor,
    alpha: Double
) {
    let curRaw = strLen(ctx.fx.currentMediaTitle) > 0 ? ctx.fx.currentMediaTitle : ctx.s.mediaTitle
    if strLen(curRaw) == 0 { return }

    let prevRaw = ctx.fx.previousMediaTitle
    let lt = dClamp(ctx.fx.mediaLyricElapsedSec, 0.0, 20.0)
    let enterK = smoothstep(dClamp(lt / 0.56, 0.0, 1.0))

    canvas.setFontDesign(design: DashFontDesign.standard)

    // 1. Receding Previous Lyric Line (drifts upward into depth and fades softly)
    if strLen(prevRaw) > 0 {
        let prevY = dLerp(work.minY + work.height * 0.45, work.minY + work.height * 0.29, enterK)
        let prevSize = dLerp(mSp(m, 34.0), mSp(m, 22.0), enterK)
        let prevAlpha = alpha * dLerp(0.42, 0.18, enterK)
        let prevLine = strWrapLine(prevRaw, 32, 0)
        if strLen(prevLine) > 0 && prevAlpha > 0.02 {
            canvas.drawText(
                text: prevLine,
                x: work.midX, y: prevY,
                size: prevSize, weight: DashFontWeight.medium,
                color: rgba(255.0, 255.0, 255.0, prevAlpha),
                align: DashTextAlign.center
            )
        }
    }

    // 2. Current Lyric Line with Per-Gear MoodLyric Typography
    let isSweep = mode == 3 || mode == 4
    let isSport = mode == 4
    let basePt = isSport ? mSp(m, 48.0) : (mode == 3 ? mSp(m, 44.0) : mSp(m, 42.0))
    let curSize = dLerp(basePt * 0.90, basePt, enterK)
    let curA = alpha * dLerp(0.08, 1.0, enterK)
    let curWeight = isSport ? DashFontWeight.heavy : (mode == 3 ? DashFontWeight.bold : (mode == 2 ? DashFontWeight.semibold : DashFontWeight.medium))

    let maxUnits = isSport ? 28 : 30
    let line0 = strWrapLine(curRaw, maxUnits, 0)
    let line1 = strWrapLine(curRaw, maxUnits, 1)
    let hasTwoLines = strLen(line1) > 0
    let baseY = dLerp(work.minY + work.height * 0.51, work.minY + work.height * (hasTwoLines ? 0.43 : 0.48), enterK)
    let lineGap = curSize * 1.28

    if isSweep {
        // STREET (solar amber sweep) & ZEEHO SPORT (horizontal converge + crimson sweep + laser cursor)
        let hiCol = isSport ? rgba(255.0, 52.0, 66.0, curA) : rgba(255.0, 184.0, 54.0, curA)
        let dimCol = rgba(255.0, 255.0, 255.0, 0.36 * curA)
        let spread = isSport ? (0.34 * (1.0 - enterK)) : (0.08 * (1.0 - enterK))
        let len0 = strLen(line0)
        let len1 = strLen(line1)
        let totalChars = iMax(1, len0 + len1)
        let sweepFrac = dClamp((lt - 0.35) / 2.8, 0.0, 1.0)
        let litChars = roundInt(sweepFrac * toDouble(totalChars))

        drawZlSweepLine(
            canvas: canvas, text: line0, cx: work.midX, cy: baseY,
            size: curSize, weight: curWeight, spread: spread,
            litCount: iMin(litChars, len0), totalLitChars: litChars,
            charOffset: 0, hiColor: hiCol, dimColor: dimCol,
            showCursor: isSport && enterK >= 0.95 && litChars < len0,
            m: m
        )
        if hasTwoLines {
            drawZlSweepLine(
                canvas: canvas, text: line1, cx: work.midX, cy: baseY + lineGap,
                size: curSize, weight: curWeight, spread: spread,
                litCount: iMax(0, litChars - len0), totalLitChars: litChars,
                charOffset: len0, hiColor: hiCol, dimColor: dimCol,
                showCursor: isSport && enterK >= 0.95 && litChars >= len0 && litChars < totalChars,
                m: m
            )
        }
    } else {
        // ASSISTANT (airy wide ice-titanium) & ECO (serene ice-jade)
        let textCol = mode == 2 ? mixColor(rgba(255.0, 255.0, 255.0), modeAccent, 0.24) : rgba(242.0, 247.0, 255.0)
        let kernVal = mode == 1 ? 4.5 : 2.6
        if strLen(line0) > 0 {
            canvas.drawText(
                text: line0,
                x: work.midX, y: baseY,
                size: curSize, weight: curWeight,
                color: withAlpha(textCol, curA),
                align: DashTextAlign.center, kern: kernVal
            )
        }
        if hasTwoLines {
            canvas.drawText(
                text: line1,
                x: work.midX, y: baseY + lineGap,
                size: curSize, weight: curWeight,
                color: withAlpha(textCol, curA),
                align: DashTextAlign.center, kern: kernVal
            )
        }
    }

    canvas.setFontDesign(design: DashFontDesign.mecha)

    // Subtle 1.5px lyric progress rail below lyrics
    let progW = dMin(work.width * 0.42, mWx(m, 340.0))
    let progY = work.minY + work.height * 0.65
    let prog = dClamp(ctx.s.mediaProgress, 0.0, 1.0)
    canvas.fillRect(
        rect: DashRect(x: work.midX - progW * 0.5, y: progY, width: progW, height: mLine(m, 1.5)),
        color: rgba(255.0, 255.0, 255.0, 0.10 * alpha)
    )
    if prog > 0.005 {
        canvas.fillRect(
            rect: DashRect(x: work.midX - progW * 0.5, y: progY, width: progW * prog, height: mLine(m, 1.5)),
            color: withAlpha(modeAccent, 0.85 * alpha)
        )
    }
}

private func drawZlSweepLine(
    canvas: DashCanvas,
    text: String,
    cx: Double,
    cy: Double,
    size: Double,
    weight: DashFontWeight,
    spread: Double,
    litCount: Int,
    totalLitChars: Int,
    charOffset: Int,
    hiColor: DashColor,
    dimColor: DashColor,
    showCursor: Bool,
    m: DashScaleMetrics
) {
    let n = strLen(text)
    if n <= 0 { return }
    let step = size * 1.04
    let totalW = toDouble(n) * step
    let startX = -totalW * 0.5 + step * 0.5

    var cursorX = cx + startX
    var hasCursor = false

    for i in 0..<n {
        let ch = strCharAt(text, i)
        let localX = (startX + toDouble(i) * step) * (1.0 + spread)
        let px = cx + localX
        let isLit = i < litCount
        if i == litCount {
            cursorX = px - step * 0.48
            hasCursor = true
        }
        canvas.drawText(
            text: ch,
            x: px, y: cy,
            size: size, weight: weight,
            color: isLit ? hiColor : dimColor,
            align: DashTextAlign.center
        )
    }

    if showCursor && hasCursor {
        canvas.fillRect(
            rect: DashRect(x: cursorX, y: cy - size * 0.52, width: mLine(m, 2.2), height: size * 1.04),
            color: rgba(255.0, 60.0, 72.0, 0.96)
        )
    }
}

// MARK: - Speed Readout (Bottom-Left in Lyric Mode -> Centered Hero when No Music)

private func drawZlSpeedBlock(
    canvas: DashCanvas,
    work: DashRect,
    m: DashScaleMetrics,
    s: TelemetrySnapshot,
    modeAccent: DashColor,
    isSport: Bool,
    noMusicMix: Double
) {
    let speedText = dashboardSpeedText(s)
    let padX = mWx(m, 34.0)
    let sx = dLerp(work.minX + padX, work.midX, noMusicMix)
    let sy = dLerp(work.maxY - mHy(m, 74.0), work.minY + work.height * 0.44, noMusicMix)
    let speedPt = dLerp(mSp(m, 76.0), mSp(m, 148.0), noMusicMix)
    let align = noMusicMix > 0.5 ? DashTextAlign.center : DashTextAlign.left

    canvas.drawGradientText(
        text: speedText,
        x: sx, y: sy,
        size: speedPt,
        colors: [
            rgba(255.0, 255.0, 255.0, 1.0),
            rgba(220.0, 228.0, 238.0, 1.0),
            rgba(138.0, 148.0, 160.0, 1.0)
        ],
        glowColor: rgba(0.0, 0.0, 0.0, 0.0),
        skew: isSport ? 0.14 : 0.0,
        align: align,
        kern: 0.0,
        horizontal: false
    )

    let digits = strLen(speedText)
    let estNumW = toDouble(digits) * speedPt * 0.62
    let kmhX = noMusicMix > 0.5 ? work.midX : (sx + estNumW + mWx(m, 10.0))
    let kmhY = noMusicMix > 0.5 ? (sy + speedPt * 0.56) : (sy + mHy(m, 18.0))
    canvas.drawText(
        text: "KM/H",
        x: kmhX, y: kmhY,
        size: dLerp(mSp(m, 15.0), mSp(m, 19.0), noMusicMix),
        weight: DashFontWeight.bold,
        color: withAlpha(modeAccent, 0.85),
        align: align, kern: 2.8
    )
}

// MARK: - Horizontal Power Bar (-1.5 .. 8.0 kW) with 5-Tier Progressive Colors

private func drawZlPowerBar(
    canvas: DashCanvas,
    work: DashRect,
    m: DashScaleMetrics,
    ctx: DashThemeContext,
    mode: Int,
    modeAccent: DashColor,
    isSport: Bool,
    hasPower: Bool,
    smoothWatts: Double,
    powerKw: Double,
    noMusicMix: Double,
    alpha: Double
) {
    let padX = mWx(m, 34.0)
    let bx = dLerp(work.minX + mWx(m, 272.0), work.minX + mWx(m, 110.0), noMusicMix)
    let bw = dLerp((work.maxX - padX) - (work.minX + mWx(m, 272.0)), work.width - mWx(m, 220.0), noMusicMix)
    let by = work.maxY - mHy(m, 72.0)
    let bh = mHy(m, 14.0)

    // Header: OUTPUT | xxxx W · xx.x A
    let hdr = !hasPower ? "POWER" : (smoothWatts < -40.0 ? "REGEN" : "OUTPUT")
    canvas.drawText(
        text: hdr,
        x: bx, y: by - mHy(m, 22.0),
        size: mSp(m, 11.5), weight: DashFontWeight.bold,
        color: rgba(188.0, 199.0, 214.0, 0.58 * alpha),
        align: DashTextAlign.left, kern: 2.2
    )

    var pwrLabel = "\(roundInt(dAbs(smoothWatts))) W"
    if hasPower {
        if let v = ctx.battery.voltageVolts {
            if v >= 10.0 {
                pwrLabel = "\(pwrLabel)  ·  \(fmt1(smoothWatts / v)) A"
            }
        }
    }
    canvas.drawText(
        text: pwrLabel,
        x: bx + bw, y: by - mHy(m, 22.0),
        size: mSp(m, 15.0), weight: DashFontWeight.bold,
        color: withAlpha(powerKw < -0.04 ? zlPalette.accentRegen : modeAccent, alpha),
        align: DashTextAlign.right, monoDigits: true, kern: 0.8
    )

    // Segmented Power Bar (-1.5 .. 8.0 kW)
    let segCount = isSport ? 42 : 54
    let gap = isSport ? mWx(m, 2.8) : mWx(m, 1.3)
    let cellW = bw / toDouble(segCount)
    let fillW = dMax(1.2, cellW - gap)

    for i in 0..<segCount {
        let segKw = -1.5 + 9.5 * (toDouble(i) + 0.5) / toDouble(segCount)
        let isLit = powerKw >= 0.0 ? (segKw >= 0.0 && segKw <= powerKw) : (segKw < 0.0 && segKw >= powerKw)
        let col = zlModePowerColor(segKw, mode)
        canvas.fillRect(
            rect: DashRect(x: bx + toDouble(i) * cellW, y: by, width: fillW, height: bh),
            color: withAlpha(col, (isLit ? 0.98 : 0.16) * alpha)
        )
    }

    // Scale ticks & labels: -1.5, 0, 2, 4, 6, 8
    let marks: [Double] = [-1.5, 0.0, 2.0, 4.0, 6.0, 8.0]
    for i in 0..<6 {
        let mk = marks[i]
        let mx = bx + bw * ((mk + 1.5) / 9.5)
        let tickCol = mk == 0.0 ? rgba(255.0, 255.0, 255.0, 0.92 * alpha) : rgba(200.0, 210.0, 224.0, 0.42 * alpha)
        canvas.fillRect(
            rect: DashRect(x: mx - 0.6, y: by - mHy(m, 5.0), width: 1.2, height: mHy(m, 5.0)),
            color: tickCol
        )
        let lbl = i == 0 ? "-1.5" : "\(roundInt(mk))"
        let lblCol = i == 0 ? withAlpha(zlPalette.accentRegen, alpha) : (mk == 0.0 ? rgba(255.0, 255.0, 255.0, alpha) : rgba(200.0, 210.0, 224.0, 0.65 * alpha))
        canvas.drawText(
            text: lbl,
            x: mx, y: by + bh + mHy(m, 15.0),
            size: mSp(m, 12.0), weight: DashFontWeight.bold,
            color: lblCol, align: DashTextAlign.center, monoDigits: true
        )
    }
}

// MARK: - Dedicated Non-Pillar Nitro Boost Entry for ZEEHO LYRIC

public func drawZeehoLyricNitro(
    canvas: DashCanvas,
    ctx: NitroEffectContext
) {
    let mix = dClamp(ctx.fx.activeMix, 0.0, 1.0)
    if mix <= 0.01 { return }

    let sp = ctx.screen
    let m = ctx.metrics
    let col = zlNitroColor(ctx.scheme, ctx.fx.effectTime)
    let hi = lightenColor(col, 0.60)

    canvas.save()
    canvas.clipOutKeepouts()

    // 1. Twin Horizontal Mach Framing Rails (top & bottom — zero vertical side pillars!)
    let topRailY = sp.topInset + mHy(m, 86.0)
    let botRailY = sp.height - sp.bottomInset - mHy(m, 114.0)
    let railW = sp.width * 0.88 * mix
    let railX = (sp.width - railW) * 0.5
    canvas.fillRect(rect: DashRect(x: railX, y: topRailY, width: railW, height: mLine(m, 2.0)), color: withAlpha(col, 0.85 * mix))
    canvas.fillRect(rect: DashRect(x: railX, y: botRailY, width: railW, height: mLine(m, 2.0)), color: withAlpha(col, 0.85 * mix))

    // 2. Supersonic Horizontal Velocity Filaments flanking the floating lyric lane
    let spanW = sp.width + 240.0
    for i in 0..<10 {
        let isTop = i % 2 == 0
        let y = isTop
            ? (topRailY + mHy(m, 10.0) + toDouble(i / 2) * mHy(m, 8.0))
            : (botRailY - mHy(m, 10.0) - toDouble(i / 2) * mHy(m, 8.0))
        let spd = 820.0 + toDouble(i % 4) * 240.0
        let xHead = dRem(ctx.fx.effectTime * spd + toDouble(i) * 183.0, spanW) - 120.0
        let len = 56.0 + toDouble(i % 3) * 38.0
        canvas.drawLine(
            x1: xHead - len, y1: y, x2: xHead, y2: y,
            color: i % 3 == 0 ? withAlpha(hi, 0.65 * mix) : withAlpha(col, 0.58 * mix),
            width: mLine(m, 1.5), cap: DashLineCap.butt
        )
    }

    // 3. Slim Top-Center NOS Tank Progress Accent
    let tankFrac = dClamp(ctx.s.nitro.levelPercent / 100.0, 0.0, 1.0)
    let tankW = mWx(m, 180.0)
    let tankX = sp.width * 0.5 - tankW * 0.5
    let tankY = sp.topInset + mHy(m, 16.0)
    canvas.fillRect(rect: DashRect(x: tankX, y: tankY, width: tankW, height: mLine(m, 3.0)), color: rgba(255.0, 255.0, 255.0, 0.16 * mix))
    if tankFrac > 0.01 {
        canvas.fillRect(rect: DashRect(x: tankX, y: tankY, width: tankW * tankFrac, height: mLine(m, 3.0)), color: withAlpha(hi, 0.96 * mix))
    }

    canvas.restore()
}
